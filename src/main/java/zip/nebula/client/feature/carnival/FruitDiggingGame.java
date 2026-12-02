package zip.nebula.client.feature.carnival;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;

public final class FruitDiggingGame implements CarnivalMinigame {
    public static final FruitDiggingGame INSTANCE = new FruitDiggingGame();
    public static final String GAME_NAME = "Fruit Digging";
    public static final String NPC_NAME = "Carnival Pirateman";
    public static final Vec3 NPC_POSITION = new Vec3(-107.0, 73.0, 28.0);
    public static final String DIALOGUE_ACCEPT = "[Aye sure do!]";
    public static final String SHOVEL_ITEM_ID = "CARNIVAL_SHOVEL";
    public static final AABB BOARD_BOUNDS = new AABB(-112.0, 72.0, 19.0, -105.0, 76.0, 26.0);
    public static final Vec3 BOARD_CENTER = new Vec3(-108.5, 73.0, 22.5);
    public static final Regex MINES_CLUE_REGEX = new Regex("^MINES! There (?:is|are) (\\d+) bombs? hidden nearby\\.$");
    public static final Regex TREASURE_CLUE_REGEX = new Regex("^TREASURE! There is an? (.+) nearby\\.$");
    public static final Regex NO_FRUITS_CLUE_REGEX = new Regex("^(?:TREASURE|ANCHOR)! There are no fruits nearby!$");
    public static final Regex REVEAL_LABEL_REGEX = new Regex("^([A-Za-z ]+?)(?: \\(\\+([\\d,]+)\\))?$");

    public static FruitDiggingBoardTracker.BoardCell[] boardCells;
    public static final HashSet<Integer> seenLabelEntityIds;
    public static BlockPos lastDugPos;
    public static int digCount;
    public static int totalScore;
    public static FruitDiggingRecommendation recommendedMove;
    public static BlockPos activeDigPos;
    public static RotationHandle activeRotation;
    public static boolean walkingToBoard;
    public static boolean solverOnlyMode;
    public static TimeMark lastDigCompletedAt;
    public static boolean awaitingDigFeedback;
    public static TimeMark lastClueReceivedAt;
    public static boolean coconutShieldActive;
    public static boolean dowsingEnabled;
    public static TimeMark digStartedAt;
    public static Job solverJob;
    public static int gameGeneration;
    public static int boardVersion;
    public static int solvedBoardVersion;
    public static final HashMap<Integer, Integer> headEntityToCellIndex;
    public static FruitDiggingTileType currentShovelMode;
    public static TimeMark lastShovelToggleAt;
    public static ItemStack lastMainHandStack;
    public static long mainHandChangedAt;
    public static TimeMark gameStartedAt;

    static {
        boardCells = FruitDiggingBoardTracker.createEmptyBoard();
        seenLabelEntityIds = new HashSet<>();
        dowsingEnabled = true;
        solvedBoardVersion = -1;
        headEntityToCellIndex = new HashMap<>();
        currentShovelMode = FruitDiggingTileType.MINES;
        mainHandChangedAt = KotlinStdlib.monotonicMarkNow();
    }

    @Override
    public String getGameName() {
        return GAME_NAME;
    }

    @Override
    public Vec3 getStartPosition() {
        return NPC_POSITION;
    }

    @Override
    public String getNpcName() {
        return NPC_NAME;
    }

    @Override
    public String getStartChatTrigger() {
        return SHOVEL_ITEM_ID;
    }

    @Override
    public String getEndChatTrigger() {
        return DIALOGUE_ACCEPT;
    }

    @Override
    public void onGameStart() {
        solverOnlyMode = false;
        FruitDiggingRecommendation move = this.updateAndSelectMove(true);
        if (move == null) {
            return;
        }

        LocalPlayer player = MinecraftAccessor.getPlayer();
        BlockPos targetPos = FruitDiggingBoardTracker.gridCoordsToBlockPos(move.getRow(), move.getCol());
        this.aimAtTargetBlock(player, targetPos);

        boolean lastDig = digCount == 14;
        boolean shovelReady = activeDigPos != null || !dowsingEnabled || lastDig || this.ensureShovelMode(move.getDowsingMode());

        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        boolean lookingAtTarget = hitResult instanceof BlockHitResult blockHit
            && Objects.equals(blockHit.getBlockPos(), targetPos)
            && MinecraftAccessor.getInstance().gui.screen() == null;

        if (lookingAtTarget && shovelReady) {
            if (activeDigPos == null) {
                digStartedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            }
            activeDigPos = targetPos;
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    private void aimAtTargetBlock(LocalPlayer player, BlockPos targetPos) {
        if (activeRotation != null
                && activeRotation.isStateSecondary()
                && activeRotation.getClientInterface() instanceof BlockAim aim
                && Objects.equals(aim.getPos(), targetPos)) {
            return;
        }
        activeRotation = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(targetPos, player.blockInteractionRange()),
            new AimSettings(CarnivalMacroFeature.INSTANCE.getRotationSpeed().doubleValue()),
            false,
            4,
            null
        );
    }

    public final void tickSolverOnly() {
        solverOnlyMode = true;
        this.updateAndSelectMove(false);
    }

    @Override
    public void onBlockUpdate(BlockUpdateEvent.Changed changed) {
        if (Objects.equals(changed.getPos(), activeDigPos) && Objects.equals(changed.getNewState().getBlock(), Blocks.SANDSTONE)) {
            this.onDigBlockCompleted(changed.getPos());
        }
    }

    private FruitDiggingRecommendation updateAndSelectMove(boolean allowWalk) {
        this.initializeShovelModeIfNeeded();
        FruitDiggingBoardTracker.scanRevealedLabels(BOARD_BOUNDS, boardCells, seenLabelEntityIds, REVEAL_LABEL_REGEX);

        if (digCount >= 15) {
            this.stopDiggingAndRotation();
            return null;
        }
        if (allowWalk && MinecraftAccessor.getPlayer().position().distanceToSqr(BOARD_CENTER) > 0.25) {
            this.walkToBoardCenter();
            return null;
        }

        walkingToBoard = false;
        FruitDiggingBoardTracker.expirePendingTnt(boardCells);

        if (awaitingDigFeedback) {
            if (!FruitDiggingBoardTracker.isDigFeedbackReady(boardCells)) {
                return null;
            }
            awaitingDigFeedback = false;
            FruitDiggingBoardTracker.logBombDetonation(boardCells);
        }

        if (recommendedMove == null) {
            if (solverJob == null) {
                this.launchSolverAsync();
            }
            return null;
        }
        return this.validateRecommendedMove(recommendedMove);
    }

    private void initializeShovelModeIfNeeded() {
        if (gameStartedAt != null) {
            return;
        }
        gameStartedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        FruitDiggingTileType detected = FruitDiggingBoardTracker.readShovelDowsingMode(MinecraftAccessor.getPlayer().getMainHandItem());
        currentShovelMode = detected != null ? detected : FruitDiggingTileType.MINES;
        lastShovelToggleAt = null;
    }

    private void walkToBoardCenter() {
        if (!walkingToBoard || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            this.stopDiggingAndRotation();
            walkingToBoard = true;
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(BOARD_CENTER), null, new PathfindingEngine.Settings(0.3), null, 10, null
            );
        }
    }

    private FruitDiggingRecommendation validateRecommendedMove(FruitDiggingRecommendation move) {
        if (solvedBoardVersion != boardVersion && solverJob == null) {
            this.launchSolverAsync();
        }
        BlockPos pos = FruitDiggingBoardTracker.gridCoordsToBlockPos(move.getRow(), move.getCol());
        Block block = MinecraftAccessor.getLevel().getBlockState(pos).getBlock();
        Integer cellIdx = FruitDiggingBoardTracker.blockPosToCellIndex(pos);

        if (Objects.equals(block, Blocks.SAND) && cellIdx != null && !boardCells[cellIdx].isTntPending()) {
            return move;
        }

        this.releaseAttackKey();
        if (Objects.equals(pos, activeDigPos) && Objects.equals(block, Blocks.SANDSTONE)) {
            this.onDigBlockCompleted(pos);
        } else if (!Objects.equals(pos, activeDigPos)
                || !Objects.equals(block, Blocks.AIR)
                || KotlinStdlib.durationCompare(
                    KotlinStdlib.timeMarkElapsedNow(digStartedAt), DurationKt.toDuration(3000, DurationUnit.MILLISECONDS)
                ) >= 0) {
            if (Objects.equals(pos, activeDigPos) && cellIdx != null) {
                FruitDiggingBoardTracker.logDebug("No answer to the dig at " + FruitDiggingBoardTracker.formatCellIndex(cellIdx) + ", choosing again");
            }
            activeDigPos = null;
            recommendedMove = null;
        }
        return null;
    }

    private void releaseAttackKey() {
        if (!solverOnlyMode) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    private void stopDiggingAndRotation() {
        if (activeDigPos != null) {
            this.releaseAttackKey();
        }
        activeDigPos = null;
        if (activeRotation != null) {
            activeRotation.processTarget();
        }
        activeRotation = null;
    }

    @Override
    public void onGameStop() {
        if (digCount > 0) {
            FruitDiggingBoardTracker.logDebug("Game over after " + digCount + " digs, " + totalScore + " points counted");
        }
        boardCells = FruitDiggingBoardTracker.createEmptyBoard();
        seenLabelEntityIds.clear();
        lastDugPos = null;
        digCount = 0;
        totalScore = 0;
        recommendedMove = null;
        lastDigCompletedAt = null;
        awaitingDigFeedback = false;
        lastClueReceivedAt = null;
        if (solverJob != null) {
            KotlinStdlib.cancelJob(solverJob, null, 1);
            solverJob = null;
        }
        gameGeneration++;
        boardVersion = 0;
        solvedBoardVersion = -1;
        headEntityToCellIndex.clear();
        lastShovelToggleAt = null;
        gameStartedAt = null;
        this.stopDiggingAndRotation();
        if (walkingToBoard) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            walkingToBoard = false;
        }
    }

    private void onDigBlockCompleted(BlockPos pos) {
        this.releaseAttackKey();
        activeDigPos = null;
        recommendedMove = null;
        boardVersion++;

        long elapsed = KotlinStdlib.timeMarkElapsedNow(digStartedAt);
        String coordText = FruitDiggingBoardTracker.formatCellIndex(FruitDiggingBoardTracker.blockPosToCellIndex(pos));
        if (KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(900, DurationUnit.MILLISECONDS)) < 0) {
            FruitDiggingBoardTracker.logDebug(coordText + " was blown up " + KotlinStdlib.durationInWholeMillis(elapsed) + " ms into its dig");
            return;
        }

        lastDugPos = pos;
        digCount++;
        lastDigCompletedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        awaitingDigFeedback = true;
        lastClueReceivedAt = null;
        FruitDiggingBoardTracker.logDebug("Dig " + digCount + " at " + coordText + " done " + KotlinStdlib.durationInWholeMillis(elapsed) + " ms after it began");
    }

    @Override
    public void onPacketReceive(PacketProcessEvent.Pre pre) {
        switch (pre.getPacket()) {
            case ClientboundAddEntityPacket addPacket ->
                FruitDiggingBoardTracker.handleAddEntityPacket(addPacket, boardCells, headEntityToCellIndex);
            case ClientboundSetEntityDataPacket dataPacket ->
                FruitDiggingBoardTracker.handleEntityDataPacket(dataPacket, boardCells, headEntityToCellIndex);
            case null, default -> {
            }
        }
    }

    private void launchSolverAsync() {
        ArrayList<FruitDiggingSolver.FruitDiggingCell> observations = FruitDiggingBoardTracker.buildSolverObservations(boardCells);
        List<CarnivalFruitType> lastFruits = FruitDiggingBoardTracker.getFruitsRevealedOnLastDig(boardCells, digCount);
        DoubleRef scoreMultiplier = new DoubleRef();
        scoreMultiplier.element = 1.0;
        for (CarnivalFruitType fruit : lastFruits) {
            if (fruit == CarnivalFruitType.POMEGRANATE) {
                scoreMultiplier.element *= 1.5;
            }
            if (fruit == CarnivalFruitType.DURIAN) {
                scoreMultiplier.element *= 0.5;
            }
        }

        boolean hasCoconutShield = lastFruits.contains(CarnivalFruitType.COCONUT);
        boolean dowsingActive = !lastFruits.contains(CarnivalFruitType.RUM);
        FruitDiggingRecommendation currentRec = recommendedMove;
        Integer preferredCell = currentRec != null ? currentRec.getRow() * 7 + currentRec.getCol() : null;
        String summary = FruitDiggingBoardTracker.formatBoardSummary(boardCells);

        solverJob = CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            Dispatchers.getDefault(),
            new SolverTask(
                KotlinStdlib.monotonicMarkNow(), observations, digCount, scoreMultiplier, hasCoconutShield,
                preferredCell, ++gameGeneration, boardVersion, dowsingActive, summary, null
            )
        );
    }

    private boolean ensureShovelMode(FruitDiggingTileType desiredMode) {
        ItemStack mainHandItem = MinecraftAccessor.getPlayer().getMainHandItem();
        if (mainHandItem != lastMainHandStack) {
            lastMainHandStack = mainHandItem;
            mainHandChangedAt = KotlinStdlib.monotonicMarkNow();
        }

        TimeMark toggleMark = lastShovelToggleAt;
        FruitDiggingTileType nbtMode = FruitDiggingBoardTracker.readShovelDowsingMode(mainHandItem);
        boolean settledAfterPing = toggleMark == null
            || KotlinStdlib.durationCompare(
                KotlinStdlib.durationMinus(KotlinStdlib.timeMarkElapsedNow(toggleMark), KotlinStdlib.valueTimeMarkElapsedNow(mainHandChangedAt)),
                DurationKt.toDuration(ServerPingTracker.INSTANCE.getDistancePrimary() + 50.0, DurationUnit.MILLISECONDS)
            ) > 0;

        if (nbtMode != null && nbtMode != currentShovelMode && settledAfterPing) {
            FruitDiggingBoardTracker.logDebug("Shovel shows " + nbtMode + ", the uses sent made it " + currentShovelMode);
            currentShovelMode = nbtMode;
        }
        if (currentShovelMode == desiredMode) {
            return true;
        }
        if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(gameStartedAt), DurationKt.toDuration(450, DurationUnit.MILLISECONDS)) < 0) {
            return false;
        }
        if (toggleMark != null
                && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(toggleMark), DurationKt.toDuration(150, DurationUnit.MILLISECONDS)) < 0) {
            return false;
        }
        InputController.INSTANCE.rightClick();
        return false;
    }

    @Override
    public void onClientTick(PacketEvent.Send send) {
        Packet<?> packet = send.getPacket();
        if (solverOnlyMode
                && packet instanceof ServerboundPlayerActionPacket actionPacket
                && actionPacket.getAction() == Action.START_DESTROY_BLOCK
                && FruitDiggingBoardTracker.blockPosToCellIndex(actionPacket.getPos()) != null) {
            activeDigPos = actionPacket.getPos();
            digStartedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }

        if (packet instanceof ServerboundUseItemPacket usePacket
                && gameStartedAt != null
                && usePacket.getHand() == InteractionHand.MAIN_HAND
                && Objects.equals(resolveHeldItemId(), this.getStartChatTrigger())) {
            int nextIndex = (currentShovelMode.ordinal() + 1) % FruitDiggingTileType.getEntries().size();
            currentShovelMode = (FruitDiggingTileType) FruitDiggingTileType.getEntries().get(nextIndex);
            lastShovelToggleAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
    }

    private static String resolveHeldItemId() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack heldStack = player != null ? player.getMainHandItem() : null;
        return heldStack != null ? SkyBlockItemUtils.resolveText(heldStack) : null;
    }

    @Override
    public void onRenderWorld(Render3DEvent render3DEvent) {
        FruitDiggingBoardTracker.renderBoardWorld(render3DEvent, boardCells, recommendedMove, solverOnlyMode, dowsingEnabled);
    }

    @Override
    public void onChatMessage(ChatEvent.Receive receive) {
        String text = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        FruitDiggingBoardTracker.handleClueChatMessage(text, boardCells, MINES_CLUE_REGEX, TREASURE_CLUE_REGEX, NO_FRUITS_CLUE_REGEX);
    }

    public static final void setCoconutShieldActive(boolean flag) {
        coconutShieldActive = flag;
    }

    public static final BlockPos getActiveDigPos() {
        return activeDigPos;
    }

    public static final void setActiveDigPos(BlockPos pos) {
        activeDigPos = pos;
    }

    public static final void setSolvedBoardVersion(int version) {
        solvedBoardVersion = version;
    }

    public static final FruitDiggingRecommendation getRecommendedMove() {
        return recommendedMove;
    }

    public static final void setRecommendedMove(FruitDiggingRecommendation move) {
        recommendedMove = move;
    }

    public static final void setSolverJob(Job job) {
        solverJob = job;
    }

    public static final void setDowsingEnabled(boolean flag) {
        dowsingEnabled = flag;
    }

    public static final int getGameGeneration() {
        return gameGeneration;
    }

    public static final CharSequence formatCellCoordForLog(int idx) {
        return FruitDiggingBoardTracker.formatCellIndex(idx);
    }

    public static final CharSequence formatNeighborCoord(int idx) {
        return FruitDiggingBoardTracker.formatCellIndex(idx);
    }

    public static final CharSequence formatBombCellCoord(int idx) {
        return FruitDiggingBoardTracker.formatCellIndex(idx);
    }

    public static final String formatCellIndexBridge(FruitDiggingGame game, int idx) {
        return FruitDiggingBoardTracker.formatCellIndex(idx);
    }

    public static final void logDebugBridge(FruitDiggingGame game, String message) {
        FruitDiggingBoardTracker.logDebug(message);
    }

    public static final class SolverTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public Object receiver;
        public final long startedAtMark;
        public final List cellObservations;
        public final int completedDigs;
        public final DoubleRef scoreMultiplier;
        public final boolean hasCoconutShield;
        public final Integer preferredCell;
        public final int snapshotGeneration;
        public final int snapshotVersion;
        public final boolean dowsingActive;
        public final String boardSummary;

        public SolverTask(
            long startedAtMark, List cellObservations, int completedDigs, DoubleRef scoreMultiplier,
            boolean hasCoconutShield, Integer preferredCell, int snapshotGeneration, int snapshotVersion,
            boolean dowsingActive, String boardSummary, Continuation continuation
        ) {
            super(2, continuation);
            this.startedAtMark = startedAtMark;
            this.cellObservations = cellObservations;
            this.completedDigs = completedDigs;
            this.scoreMultiplier = scoreMultiplier;
            this.hasCoconutShield = hasCoconutShield;
            this.preferredCell = preferredCell;
            this.snapshotGeneration = snapshotGeneration;
            this.snapshotVersion = snapshotVersion;
            this.dowsingActive = dowsingActive;
            this.boardSummary = boardSummary;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ArrayList<String> logs = new ArrayList<>();
                    Object outcome;
                    try {
                        outcome = KotlinResultUtils.of(
                            FruitDiggingSolver.INSTANCE.recommendNextDig(
                                this.cellObservations, this.completedDigs, this.scoreMultiplier.element,
                                this.hasCoconutShield, this.preferredCell,
                                (Function1) str -> SolverTask.collectSolverLog(logs, (String) str)
                            )
                        );
                    } catch (Throwable throwable) {
                        outcome = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
                    if (failure != null) {
                        logs.add("The solver failed: " + failure);
                    }
                    FruitDiggingRecommendation recommendation = (FruitDiggingRecommendation) (KotlinResultUtils.isFailure(outcome) ? null : outcome);
                    long elapsedMs = KotlinStdlib.durationInWholeMillis(KotlinStdlib.valueTimeMarkElapsedNow(this.startedAtMark));
                    NebulaRuntime.processCompletionCallbackSecondary(
                        () -> SolverTask.applySolverResult(
                            this.snapshotGeneration, logs, recommendation, this.snapshotVersion,
                            this.hasCoconutShield, this.dowsingActive, this.completedDigs,
                            this.scoreMultiplier, elapsedMs, this.boardSummary
                        )
                    );
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            SolverTask task = new SolverTask(
                this.startedAtMark, this.cellObservations, this.completedDigs, this.scoreMultiplier,
                this.hasCoconutShield, this.preferredCell, this.snapshotGeneration, this.snapshotVersion,
                this.dowsingActive, this.boardSummary, continuation
            );
            task.receiver = obj;
            return task;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SolverTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final Unit collectSolverLog(ArrayList list, String str) {
            list.add(str);
            return Unit.INSTANCE;
        }

        public static final void applySolverResult(
            int generation, ArrayList logs, FruitDiggingRecommendation recommendation, int version,
            boolean shieldActive, boolean dowsingActive, int completedDigs, DoubleRef multiplierRef,
            long elapsedMs, String summary
        ) {
            if (generation != FruitDiggingGame.getGameGeneration()) {
                return;
            }
            FruitDiggingGame.setSolverJob(null);
            for (Object entry : logs) {
                FruitDiggingGame.logDebugBridge(FruitDiggingGame.INSTANCE, (String) entry);
            }
            if (recommendation == null) {
                return;
            }

            FruitDiggingGame.setSolvedBoardVersion(version);
            FruitDiggingGame.setCoconutShieldActive(shieldActive);
            FruitDiggingGame.setDowsingEnabled(dowsingActive);
            FruitDiggingRecommendation previousMove = FruitDiggingGame.getRecommendedMove();
            FruitDiggingGame.setRecommendedMove(recommendation);

            if (previousMove != null
                    && previousMove.getRow() == recommendation.getRow()
                    && previousMove.getCol() == recommendation.getCol()) {
                return;
            }
            if (previousMove != null) {
                if (FruitDiggingGame.getActiveDigPos() != null) {
                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                }
                FruitDiggingGame.setActiveDigPos(null);
                String prevCoord = FruitDiggingBoardTracker.formatCellIndex(previousMove.getRow() * 7 + previousMove.getCol());
                FruitDiggingGame.logDebugBridge(FruitDiggingGame.INSTANCE, "Left " + prevCoord + " for a better cell");
            }
            FruitDiggingBoardTracker.logSolverSelection(
                recommendation, dowsingActive, shieldActive, completedDigs, multiplierRef.element, elapsedMs, summary
            );
        }
    }
}
