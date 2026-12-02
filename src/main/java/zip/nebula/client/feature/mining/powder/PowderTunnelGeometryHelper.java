package zip.nebula.client.feature.mining.powder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class PowderTunnelGeometryHelper {

    private PowderTunnelGeometryHelper() {
    }

    public static List<Pair<Integer, Integer>> buildSearchRingOffsets() {
        List<Pair<Integer, Integer>> offsets = new ArrayList<>();
        for (int dx = -24; dx <= 24; dx += 2) {
            for (int dz = -24; dz <= 24; dz += 2) {
                if (dx * dx + dz * dz <= 576) {
                    offsets.add(TuplesKt.to(dx, dz));
                }
            }
        }
        Comparator<Pair<Integer, Integer>> byDistanceSq = (first, second) -> {
            int distA = first.component1() * first.component1() + first.component2() * first.component2();
            int distB = second.component1() * second.component1() + second.component2() * second.component2();
            return ComparisonsKt.compareValues(distA, distB);
        };
        return CollectionsKt.sortedWith(offsets, byDistanceSq);
    }

    public static Double distanceToFirstObstacleAhead(PowderTunnelScanner scanner, Vec3 forwardDir, Function1 isBlockedCallback) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        Vec3 playerPos = player.position();
        int baseY = player.blockPosition().getY();
        Double minDistance = null;
        int radius = 5;
        int minX = (int) Math.floor(playerPos.x) - radius;
        int maxX = (int) Math.floor(playerPos.x) + radius;
        int minZ = (int) Math.floor(playerPos.z) - radius;
        int maxZ = (int) Math.floor(playerPos.z) + radius;

        for (int bx = minX; bx <= maxX; bx++) {
            for (int bz = minZ; bz <= maxZ; bz++) {
                double along = ((double) bx + 0.5 - playerPos.x) * forwardDir.x
                    + ((double) bz + 0.5 - playerPos.z) * forwardDir.z;
                if (isCloserBlockingColumn(scanner, bx, bz, along, minDistance, forwardDir)
                    && hasBlockingObstacleInColumn(scanner, level, bx, baseY, bz, isBlockedCallback)) {
                    minDistance = along;
                }
            }
        }
        return minDistance;
    }

    private static boolean isCloserBlockingColumn(
        PowderTunnelScanner scanner,
        int bx,
        int bz,
        double along,
        Double currentMin,
        Vec3 forwardDir
    ) {
        if (along <= 0.0 || along > 4.5) {
            return false;
        }
        if (currentMin != null && along >= currentMin) {
            return false;
        }
        return isColumnBlockingForwardPath(bx, bz, forwardDir);
    }

    private static boolean hasBlockingObstacleInColumn(
        PowderTunnelScanner scanner,
        ClientLevel level,
        int bx,
        int baseY,
        int bz,
        Function1 isBlockedCallback
    ) {
        for (int by = baseY; by < baseY + 2; by++) {
            BlockPos pos = new BlockPos(bx, by, bz);
            BlockState state = WorldUtils.getBlockStateOrCached(pos);
            boolean solidOrWeb = !state.getCollisionShape(level, pos).isEmpty()
                || Objects.equals(state.getBlock(), Blocks.COBWEB);
            if (!PowderBlockClassifier.isOpenOrWater(state)
                && !(state.getBlock() instanceof ChestBlock)
                && solidOrWeb
                && (!scanner.isMineableBlock(state) || (Boolean) isBlockedCallback.invoke(pos) || scanner.isRefusedBlock(pos))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isColumnBlockingForwardPath(int bx, int bz, Vec3 forwardDir) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double dx = (double) bx + 0.5 - player.getX();
        double dz = (double) bz + 0.5 - player.getZ();
        if (Math.abs(-dx * forwardDir.z + dz * forwardDir.x) > 0.8) {
            return false;
        }
        double halfExtent = 0.5 + (double) player.getBbWidth() / 2.0;
        Double entryX = axisEntryTime(dx, forwardDir.x, halfExtent);
        Double entryZ = axisEntryTime(dz, forwardDir.z, halfExtent);
        if (entryX == null || entryZ == null) {
            return false;
        }
        double perpSq = entryX >= entryZ ? forwardDir.z * forwardDir.z : forwardDir.x * forwardDir.x;
        return perpSq < 0.7;
    }

    public static Double axisEntryTime(double delta, double dirComponent, double halfExtent) {
        if (Math.abs(delta) < halfExtent) {
            return 0.0;
        }
        if (delta * dirComponent <= 0.0) {
            return null;
        }
        return (Math.abs(delta) - halfExtent) / Math.abs(dirComponent);
    }

    public static boolean isStructureBlock(PowderTunnelScanner scanner, BlockState blockState) {
        if (PowderBlockClassifier.isOpenOrWater(blockState)) {
            return false;
        }
        Map<Block, Boolean> cache = PowderTunnelScanner.structureBlockCache;
        Block block = blockState.getBlock();
        Boolean cached = cache.get(block);
        if (cached != null) {
            return cached;
        }
        String blockPath = scanner.getBlockPath(block);
        boolean matches = containsAnyKeyword(blockPath, PowderTunnelScanner.STRUCTURE_BLOCK_KEYWORDS);
        cache.put(block, matches);
        return matches;
    }

    public static boolean isHardstoneOrOre(PowderTunnelScanner scanner, BlockState blockState) {
        if (PowderBlockClassifier.isOpenOrWater(blockState)
            || PowderBlockClassifier.isLava(blockState)
            || blockState.getBlock() instanceof ChestBlock) {
            return false;
        }
        Map<Block, Boolean> cache = PowderTunnelScanner.hardstoneOnlyCache;
        Block block = blockState.getBlock();
        Boolean cached = cache.get(block);
        if (cached != null) {
            return cached;
        }
        String blockPath = scanner.getBlockPath(block);
        boolean allowedType = PowderTunnelScanner.HARDSTONE_ONLY_PATHS.contains(blockPath) || blockPath.endsWith("_ore");
        boolean mineable = allowedType
            && (PowderTunnelScanner.EXPLICIT_MINEABLE_PATHS.contains(blockPath)
                || !containsAnyKeyword(blockPath, PowderTunnelScanner.NON_MINEABLE_KEYWORDS));
        cache.put(block, mineable);
        return mineable;
    }

    public static boolean isMineableBlock(PowderTunnelScanner scanner, BlockState blockState) {
        if (PowderBlockClassifier.isOpenOrWater(blockState)
            || PowderBlockClassifier.isLava(blockState)
            || blockState.getBlock() instanceof ChestBlock) {
            return false;
        }
        Map<Block, Boolean> cache = PowderTunnelScanner.mineableBlockCache;
        Block block = blockState.getBlock();
        Boolean cached = cache.get(block);
        if (cached == null) {
            String blockPath = scanner.getBlockPath(block);
            cached = PowderTunnelScanner.EXPLICIT_MINEABLE_PATHS.contains(blockPath)
                || !containsAnyKeyword(blockPath, PowderTunnelScanner.NON_MINEABLE_KEYWORDS);
            cache.put(block, cached);
        }
        return cached && (!PowderTunnelScanner.hardstoneOnlyMode || scanner.isHardstoneOrOre(blockState));
    }

    private static boolean containsAnyKeyword(String path, Iterable<String> keywords) {
        for (String keyword : keywords) {
            if (path.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public static List<PowderTunnelScanner.FaceBlock> collectTunnelFaceBlocks(
        PowderTunnelScanner scanner,
        Vec3 forwardDir,
        double tunnelWidth,
        Vec3 laneOrigin
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        Vec3 playerPos = player.position();
        int baseY = player.blockPosition().getY();
        double halfWidth = tunnelWidth / 2.0;
        double bound = 4.5 + halfWidth + 1.0;
        ArrayList<PowderTunnelScanner.FaceBlock> faceBlocks = new ArrayList<>();
        int minX = (int) Math.floor(playerPos.x - bound);
        int maxX = (int) Math.floor(playerPos.x + bound);
        int minZ = (int) Math.floor(playerPos.z - bound);
        int maxZ = (int) Math.floor(playerPos.z + bound);

        for (int bx = minX; bx <= maxX; bx++) {
            for (int bz = minZ; bz <= maxZ; bz++) {
                collectColumnFaceBlocks(scanner, accessor, playerPos, laneOrigin, forwardDir, halfWidth, bx, baseY, bz, faceBlocks);
            }
        }
        if (faceBlocks.size() > 1) {
            CollectionsKt.sortWith(faceBlocks, (first, second) -> ComparisonsKt.compareValues(first.getAlong(), second.getAlong()));
        }
        return faceBlocks;
    }

    private static void collectColumnFaceBlocks(
        PowderTunnelScanner scanner,
        CachedBlockAccessor accessor,
        Vec3 playerPos,
        Vec3 laneOrigin,
        Vec3 forwardDir,
        double halfWidth,
        int bx,
        int baseY,
        int bz,
        List<PowderTunnelScanner.FaceBlock> out
    ) {
        double dx = (double) bx + 0.5 - playerPos.x;
        double dz = (double) bz + 0.5 - playerPos.z;
        double along = dx * forwardDir.x + dz * forwardDir.z;
        if (along <= 0.0 || along > 4.5) {
            return;
        }
        double lateralFromOrigin = ((double) bx + 0.5 - laneOrigin.x) * -forwardDir.z
            + ((double) bz + 0.5 - laneOrigin.z) * forwardDir.x;
        if (Math.abs(lateralFromOrigin) > halfWidth) {
            return;
        }
        if (along < 1.0 && Math.abs(dx * -forwardDir.z + dz * forwardDir.x) > 0.8) {
            return;
        }
        for (int by = baseY; by < baseY + 3; by++) {
            if (scanner.isMineableBlock(accessor.getBlockState(bx, by, bz))) {
                out.add(new PowderTunnelScanner.FaceBlock(new BlockPos(bx, by, bz), along));
            }
        }
    }

    public static boolean isStandableMiningSpot(CachedBlockAccessor accessor, BlockPos pos) {
        BlockState floorState = accessor.getBlockState(pos.getX(), pos.getY() - 1, pos.getZ());
        if (!PowderBlockClassifier.isSolidNonWeb(floorState) || PowderBlockClassifier.isLava(floorState)) {
            return false;
        }
        VoxelShape shape = floorState.getCollisionShape(MinecraftAccessor.getLevel(), pos.below());
        if (shape.isEmpty() || shape.max(Axis.Y) < 1.0) {
            return false;
        }
        return PowderBlockClassifier.isOpenOrWater(accessor.getBlockState(pos.getX(), pos.getY(), pos.getZ()))
            && PowderBlockClassifier.isOpenOrWater(accessor.getBlockState(pos.getX(), pos.getY() + 1, pos.getZ()));
    }

    public static double measureLocalMineableDensity(PowderTunnelScanner scanner, BlockPos origin, Function1 inBiomeCheck) {
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        int mineableCount = 0;
        int totalChecked = 0;
        for (int dx = -8; dx < 9; dx++) {
            for (int dz = -8; dz < 9; dz++) {
                if (dx * dx + dz * dz <= 64) {
                    int bx = origin.getX() + dx;
                    int bz = origin.getZ() + dz;
                    if ((Boolean) inBiomeCheck.invoke(new Vec3((double) bx + 0.5, (double) origin.getY(), (double) bz + 0.5))) {
                        totalChecked += 2;
                        mineableCount += countMineablePair(scanner, accessor, bx, origin.getY(), bz);
                    }
                }
            }
        }
        return totalChecked == 0 ? 0.0 : (double) mineableCount / (double) totalChecked;
    }

    private static int countMineablePair(PowderTunnelScanner scanner, CachedBlockAccessor accessor, int bx, int baseY, int bz) {
        int count = 0;
        for (int dy = 0; dy < 2; dy++) {
            int by = baseY + dy;
            if (scanner.isMineableBlock(accessor.getBlockState(bx, by, bz)) && !scanner.isInRefusedCell(bx, by, bz)) {
                count++;
            }
        }
        return count;
    }

    public static List<BlockPos> findIntersectingBodyObstacles(PowderTunnelScanner scanner, Vec3 moveDir) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        AABB bounds = player.getBoundingBox().expandTowards(moveDir.x * 0.5, 0.0, moveDir.z * 0.5);
        int baseY = player.blockPosition().getY();
        Vec3 eyePos = player.getEyePosition();
        Iterable<BlockPos> candidates = BlockPos.betweenClosed(
            (int) Math.floor(bounds.minX), baseY, (int) Math.floor(bounds.minZ),
            (int) Math.floor(bounds.maxX - 1.0E-7), baseY + 1, (int) Math.floor(bounds.maxZ - 1.0E-7)
        );
        Collection<BlockPos> colliding = new ArrayList<>();
        for (BlockPos pos : candidates) {
            BlockPos immutable = pos.immutable();
            if (collidesWithBox(WorldUtils.getBlockStateOrCached(immutable), level, immutable, bounds)) {
                colliding.add(immutable);
            }
        }
        return CollectionsKt.sortedWith(colliding, (first, second) ->
            ComparisonsKt.compareValues(
                WorldUtils.centerOf(first).distanceToSqr(eyePos),
                WorldUtils.centerOf(second).distanceToSqr(eyePos)
            )
        );
    }

    public static boolean collidesWithBox(BlockState blockState, Level level, BlockPos pos, AABB bounds) {
        if (PowderBlockClassifier.isOpenOrWater(blockState)) {
            return false;
        }
        if (Objects.equals(blockState.getBlock(), Blocks.COBWEB)) {
            return true;
        }
        VoxelShape shape = blockState.getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            return false;
        }
        for (AABB box : shape.toAabbs()) {
            if (box.move(pos).intersects(bounds)) {
                return true;
            }
        }
        return false;
    }

    public static BlockPos findDigDownTarget(PowderTunnelScanner scanner, CachedBlockAccessor accessor, BlockPos pos) {
        int topY = pos.getY() - 1;
        int bottomY = pos.getY() - 6;
        if (!scanner.isMineableBlock(accessor.getBlockState(pos.getX(), topY, pos.getZ()))
            || scanner.isInRefusedCell(pos.getX(), topY, pos.getZ())) {
            return null;
        }
        for (int by = topY - 1; by >= bottomY; by--) {
            BlockState state = accessor.getBlockState(pos.getX(), by, pos.getZ());
            if (!PowderBlockClassifier.isSolidNonWeb(state) || PowderBlockClassifier.isLava(state)) {
                return null;
            }
        }
        return hasRefusedCellNearby(pos.getX(), pos.getZ(), bottomY, topY) ? null : pos.below(5);
    }

    public static boolean hasRefusedCellNearby(int bx, int bz, int minY, int maxY) {
        if (PowderTunnelScanner.refusedChunkCells.isEmpty()) {
            return false;
        }
        int minCellX = Math.floorDiv(bx - 8, 4);
        int maxCellX = Math.floorDiv(bx + 8, 4);
        int minCellY = Math.floorDiv(minY, 4);
        int maxCellY = Math.floorDiv(maxY, 4);
        int minCellZ = Math.floorDiv(bz - 8, 4);
        int maxCellZ = Math.floorDiv(bz + 8, 4);

        for (int cx = minCellX; cx <= maxCellX; cx++) {
            if (hasRefusedInPlane(cx, minCellY, maxCellY, minCellZ, maxCellZ)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasRefusedInPlane(int cx, int minCellY, int maxCellY, int minCellZ, int maxCellZ) {
        for (int cy = minCellY; cy <= maxCellY; cy++) {
            for (int cz = minCellZ; cz <= maxCellZ; cz++) {
                if (PowderTunnelScanner.refusedChunkCells.contains(BlockPos.asLong(cx, cy, cz))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static BlockPos findNearestChestAhead(PowderTunnelScanner scanner, Vec3 forwardDir, double maxRange) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        Vec3 playerPos = player.position();
        int baseY = player.blockPosition().getY();
        int searchRadius = (int) Math.ceil(maxRange) + 1;
        BlockPos bestPos = null;
        double bestAlong = maxRange;
        int minX = (int) Math.floor(playerPos.x) - searchRadius;
        int maxX = (int) Math.floor(playerPos.x) + searchRadius;
        int minZ = (int) Math.floor(playerPos.z) - searchRadius;
        int maxZ = (int) Math.floor(playerPos.z) + searchRadius;

        for (int bx = minX; bx <= maxX; bx++) {
            for (int bz = minZ; bz <= maxZ; bz++) {
                double along = ((double) bx + 0.5 - playerPos.x) * forwardDir.x
                    + ((double) bz + 0.5 - playerPos.z) * forwardDir.z;
                if (along > 0.0 && along <= bestAlong && scanner.isColumnBlockingForwardPath(bx, bz, forwardDir)) {
                    BlockPos chestPos = findChestInColumn(level, bx, baseY, bz);
                    if (chestPos != null) {
                        bestPos = chestPos;
                        bestAlong = along;
                    }
                }
            }
        }
        return bestPos;
    }

    private static BlockPos findChestInColumn(ClientLevel level, int bx, int baseY, int bz) {
        for (int by = baseY; by < baseY + 2; by++) {
            BlockPos pos = new BlockPos(bx, by, bz);
            if (level.getBlockState(pos).getBlock() instanceof ChestBlock) {
                return pos;
            }
        }
        return null;
    }

    public static boolean isVoidDropColumn(CachedBlockAccessor accessor, int bx, int baseY, int bz) {
        for (int dy = 0; dy < 2; dy++) {
            if (!PowderBlockClassifier.isOpenOrWater(accessor.getBlockState(bx, baseY + dy, bz))) {
                return false;
            }
        }
        for (int drop = 1; drop <= 4; drop++) {
            if (!accessor.getBlockState(bx, baseY - drop, bz).isAir()) {
                return false;
            }
        }
        return true;
    }

    public static boolean isColumnTraversable(PowderTunnelScanner scanner, int bx, int baseY, int bz, Function1 canMine) {
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        for (int dy = 0; dy < 2; dy++) {
            BlockState state = accessor.getBlockState(bx, baseY + dy, bz);
            if (PowderBlockClassifier.isLava(state)) {
                return false;
            }
            if (!PowderBlockClassifier.isOpenOrWater(state)
                && (!scanner.isMineableBlock(state) || !(Boolean) canMine.invoke(new BlockPos(bx, baseY + dy, bz)))) {
                return false;
            }
        }
        for (int below = 1; below <= 2; below++) {
            BlockState floorCandidate = accessor.getBlockState(bx, baseY - below, bz);
            if (!PowderBlockClassifier.isOpenOrWater(floorCandidate)) {
                return !PowderBlockClassifier.isLava(floorCandidate);
            }
        }
        return false;
    }
}
