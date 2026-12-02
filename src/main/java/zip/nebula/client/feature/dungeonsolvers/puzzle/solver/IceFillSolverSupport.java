package zip.nebula.client.feature.dungeonsolvers.puzzle.solver;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Dispatchers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IceBoardGraph;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IceFillSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IceFillSolverFeature.Board;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IceFillSolverFeature.IceGridCoord;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;

public final class IceFillSolverSupport {
    private IceFillSolverSupport() {
    }

    public static boolean areRoomChunksLoaded(DungeonRoom room) {
        int gx = room.getGridX();
        int gz = room.getGridZ();
        return DungeonRoomCatalog.INSTANCE.canHandleCount(gx - 12, gz - 12)
            && DungeonRoomCatalog.INSTANCE.canHandleCount(gx - 12, gz + 12)
            && DungeonRoomCatalog.INSTANCE.canHandleCount(gx + 12, gz - 12)
            && DungeonRoomCatalog.INSTANCE.canHandleCount(gx + 12, gz + 12);
    }

    public static Board scanBoard(IceGridCoord grid, RoomTransform transform) {
        Set<BlockPos> spaces = new HashSet<>();
        Set<BlockPos> filled = new HashSet<>();
        for (int x = grid.getActiveCounter(); x <= grid.getCurrentCounter(); x++) {
            for (int z = grid.getPrimaryCounter(); z <= grid.getSecondaryCounter(); z++) {
                BlockPos pos = transform.localToWorldPos(new BlockPos(x, grid.getCounter(), z));
                if (!WorldUtils.getLoadedBlockState(pos.above()).isAir()) {
                    continue;
                }
                Block block = WorldUtils.getLoadedBlockState(pos).getBlock();
                if (!Objects.equals(block, Blocks.ICE) && !Objects.equals(block, Blocks.PACKED_ICE)) {
                    return null;
                }
                spaces.add(pos);
                if (Objects.equals(block, Blocks.PACKED_ICE)) {
                    filled.add(pos);
                }
            }
        }
        BlockPos start = transform.localToWorldPos(new BlockPos(15, grid.getCounter(), grid.getPrimaryCounter()));
        BlockPos end = transform.localToWorldPos(new BlockPos(15, grid.getCounter(), grid.getSecondaryCounter() + 1));
        if (!spaces.contains(start)
            || WorldUtils.getLoadedBlockState(end).isAir()
            || !WorldUtils.getLoadedBlockState(end.above()).isAir()) {
            return null;
        }
        spaces.add(end);
        return new Board(spaces, filled, start, end);
    }

    public static int findStandingStartBoardIndex(List<IceGridCoord> grids, BlockPos standingBelow) {
        for (int i = 0; i < grids.size(); i++) {
            Board board = grids.get(i).getBoard();
            if (board != null && Objects.equals(standingBelow, board.getStart()) && hasUnfilledTile(board)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean hasUnfilledTile(Board board) {
        for (Object item : board.getSpaces()) {
            BlockPos pos = (BlockPos) item;
            if (!Objects.equals(pos, board.getEnd()) && !board.getFilled().contains(pos)) {
                return true;
            }
        }
        return false;
    }

    public static void syncGridBoard(
        IceGridCoord grid,
        Board board,
        DungeonRoom currentRoom,
        RoomTransform currentTransform
    ) {
        Set<BlockPos> remaining = SetsKt.minus(board.getSpaces(), board.getFilled());
        if (Objects.equals(remaining, SetsKt.setOf(board.getEnd()))) {
            grid.updateGridCoord();
            grid.setBoard(board);
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        BlockPos solverStart = resolveCurrentStartTile(grid, board, player);
        Set<BlockPos> requiredSet = solverStart == null ? remaining : SetsKt.plus(remaining, solverStart);
        List<BlockPos> trimmedExisting = trimCompletedPrefix(grid.getItems(), board, solverStart);
        if (isPathStillValid(trimmedExisting, requiredSet, solverStart, board.getEnd())) {
            grid.setItems(trimmedExisting);
            grid.setBoard(board);
            return;
        }
        if (Objects.equals(grid.getBoard(), board) && Objects.equals(grid.getTargetPos(), solverStart)) {
            return;
        }
        grid.updateGridCoord();
        grid.setBoard(board);
        grid.setTargetPos(solverStart);
        if (solverStart != null) {
            long stamp = grid.getLastTimestamp();
            ClientLevel level = MinecraftAccessor.getLevel();
            grid.setJob(CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                Dispatchers.getDefault(),
                new AsyncFetchCoroutine(board, requiredSet, solverStart, grid, stamp, level, currentRoom, currentTransform, null)
            ));
        }
    }

    private static BlockPos resolveCurrentStartTile(IceGridCoord grid, Board board, LocalPlayer player) {
        if (board.getFilled().isEmpty()) {
            return board.getStart();
        }
        BlockPos below = player.blockPosition().below();
        if (!board.getSpaces().contains(below) || Objects.equals(below, board.getEnd())) {
            return null;
        }
        double heightDelta = player.getY() - (double) (grid.getCounter() + 1);
        return (heightDelta >= 0.0 && heightDelta <= 0.1) ? below : null;
    }

    private static List<BlockPos> trimCompletedPrefix(List<?> existingItems, Board board, BlockPos solverStart) {
        List<BlockPos> result = new ArrayList<>();
        boolean started = false;
        for (Object item : existingItems) {
            BlockPos pos = (BlockPos) item;
            if (started) {
                result.add(pos);
            } else if (!board.getFilled().contains(pos) || Objects.equals(pos, solverStart)) {
                result.add(pos);
                started = true;
            }
        }
        return result;
    }

    private static boolean isPathStillValid(
        List<BlockPos> path,
        Set<BlockPos> requiredSet,
        BlockPos solverStart,
        BlockPos endPos
    ) {
        return !path.isEmpty()
            && Objects.equals(CollectionsKt.toSet(path), requiredSet)
            && (solverStart == null || Objects.equals(CollectionsKt.first(path), solverStart))
            && Objects.equals(CollectionsKt.last(path), endPos);
    }

    public static void renderBoards(
        Render3DEvent event,
        List<IceGridCoord> grids,
        Color pathColor,
        Color startColor,
        Color endColor,
        double lineWidth,
        boolean throughWalls
    ) {
        boolean depthTest = !throughWalls;
        for (IceGridCoord grid : grids) {
            List<?> path = grid.getItems();
            if (path.isEmpty()) {
                continue;
            }
            List<Vec3> linePoints = new ArrayList<>(path.size());
            for (Object item : path) {
                BlockPos pos = (BlockPos) item;
                linePoints.add(new Vec3((double) pos.getX() + 0.5, (double) pos.getY() + 1.15, (double) pos.getZ() + 0.5));
            }
            WorldRender3D.INSTANCE.handleRenderDEventAlt(event, linePoints, pathColor, lineWidth, depthTest);
            BlockPos firstPos = (BlockPos) CollectionsKt.first(path);
            WorldRender3D.INSTANCE.handleRenderDEvent(
                event, new AABB(firstPos), ColorUtil.withAlpha(startColor, 110), startColor, lineWidth, depthTest, depthTest
            );
            if (path.size() > 1) {
                BlockPos lastPos = (BlockPos) CollectionsKt.last(path);
                WorldRender3D.INSTANCE.handleRenderDEvent(
                    event, new AABB(lastPos), ColorUtil.withAlpha(endColor, 110), endColor, lineWidth, depthTest, depthTest
                );
            }
        }
    }

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public Object receiver;
        public final Board board;
        public final Set trackedSet;
        public final BlockPos targetPos;
        public final IceGridCoord iceGridCoord;
        public final long lastTimestamp;
        public final ClientLevel clientLevel;
        public final DungeonRoom aimState;
        public final RoomTransform roomTransform;

        public AsyncFetchCoroutine(
            Board board,
            Set trackedSet,
            BlockPos targetPos,
            IceGridCoord iceGridCoord,
            long lastTimestamp,
            ClientLevel clientLevel,
            DungeonRoom aimState,
            RoomTransform roomTransform,
            Continuation continuation
        ) {
            super(2, continuation);
            this.board = board;
            this.trackedSet = trackedSet;
            this.targetPos = targetPos;
            this.iceGridCoord = iceGridCoord;
            this.lastTimestamp = lastTimestamp;
            this.clientLevel = clientLevel;
            this.aimState = aimState;
            this.roomTransform = roomTransform;
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(resultObj);
            List solvedPath = new IceBoardGraph(this.board.getSpaces(), this.trackedSet, this.targetPos, this.board.getEnd())
                .collectItems(() -> ensureScopeActive(scope));
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> applySolvedPath(this.iceGridCoord, this.lastTimestamp, this.clientLevel, this.aimState, this.roomTransform, solvedPath)
            );
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object receiverObj, Continuation continuation) {
            AsyncFetchCoroutine coroutine = new AsyncFetchCoroutine(
                this.board,
                this.trackedSet,
                this.targetPos,
                this.iceGridCoord,
                this.lastTimestamp,
                this.clientLevel,
                this.aimState,
                this.roomTransform,
                continuation
            );
            coroutine.receiver = receiverObj;
            return coroutine;
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return ((AsyncFetchCoroutine) this.create(scope, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }

        private static Unit ensureScopeActive(CoroutineScope scope) {
            CoroutineScopeKt.ensureActive(scope);
            return Unit.INSTANCE;
        }

        private static void applySolvedPath(
            IceGridCoord grid,
            long expectedTimestamp,
            ClientLevel expectedLevel,
            DungeonRoom expectedRoom,
            RoomTransform expectedTransform,
            List solvedPath
        ) {
            if (grid.getLastTimestamp() != expectedTimestamp
                || MinecraftAccessor.getLevel() != expectedLevel
                || IceFillSolverFeature.resolveAimState(IceFillSolverFeature.INSTANCE) != expectedRoom) {
                return;
            }
            DungeonRoomNameUtil nameInfo = expectedRoom != null ? expectedRoom.getUnknown() : null;
            RoomTransform currentTransform = nameInfo != null ? nameInfo.getRoomTransform() : null;
            if (Objects.equals(currentTransform, expectedTransform)) {
                grid.setItems(solvedPath);
            }
        }
    }
}
