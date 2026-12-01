package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import zip.nebula.client.util.pathfinding.walk.WalkTaskRunner;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
public final class SnakeMinerStrategy implements LivingSnakeStrategy {


    public final String label = LivingMetalSnakeMacroFeature.INSTANCE.getMacroName();

    public SnakeMinerStrategy.MinerState minerState = SnakeMinerStrategy.MinerState.Follow;

    public LivingMetalSnakeTracker livingSnake;

    public boolean active;

    public boolean currentActive;

    public boolean primaryActive;

    public final SnakeBlockBreaker snakeBlockBreaker = new SnakeBlockBreaker(this.label);

    public final WalkTaskRunner walkGoalTracker = new WalkTaskRunner(this.label);

    public final SnakeWalkController snakeWalkController = new SnakeWalkController(this.label);

    public final LivingCaveFloorNavigator livingCaveHelper = new LivingCaveFloorNavigator(this.label);

    public BlockPos targetPos;

    public TimeMark lastMarkedAt;


    public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);

    private void handleMinerState(SnakeMinerStrategy.MinerState minerState2) {
        if (this.minerState != minerState2) {
            NebulaChatLogger.logText(this.label, "Miner: " + this.minerState + " -> " + minerState2);
        }
        this.minerState = minerState2;
    }

    @Override
    public LivingMetalSnakeTracker getActiveSnake() {
        return this.livingSnake;
    }

    public final boolean isCurrentActive() {
        return this.currentActive;
    }

    public final BlockPos getBlockPos() {
        BlockPos pos;
        if (this.targetPos != null) {
            BlockPos targetPos2 = this.targetPos;
            boolean flag;
            if (this.lastMarkedAt != null) {
                TimeMark lastMarkedAt2 = this.lastMarkedAt;
                flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(lastMarkedAt2), TIMEOUT_DURATION) < 0;
            } else {
                flag = false;
            }
            pos = flag ? targetPos2 : null;
        } else {
            pos = null;
        }
        return pos;
    }

    public final BlockPos getBlockPosNow() {
        BlockPos blockPos = this.walkGoalTracker.getBlockPos();
        if (blockPos != null) {
            blockPos = blockPos.above();
            if (blockPos != null) {
                return blockPos;
            }
        }
        return MinecraftAccessor.getPlayer().blockPosition();
    }

    @Override
    public boolean isEngaged() {
        return this.minerState == SnakeMinerStrategy.MinerState.Mine || this.livingCaveHelper.hasState();
    }

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public String getStatusText() {
        return switch(this.minerState) {
            case Follow ->
                "Waiting for the Sleeper";
            case Approach ->
                {
                    String _s = this.livingCaveHelper.getText();
                    yield _s != null ? _s : "Walking to the snake";
                }
            case Mine ->
                {
                    LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
                    yield ((activeSnake != null) && (activeSnake.isStatePrimary())) ? "Mining the snake" : "Waiting for the snake to calm";
                }
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    @Override
    public void tick() {
        this.updateMinerStrategy();
        LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
        if (activeSnake != null) {
            LivingMetalSnakeTracker livingMetalSnakeTracker = activeSnake;
            livingMetalSnakeTracker.processTarget();
            if (livingMetalSnakeTracker.isStateSecondary()) {
                handleIsGone(this, livingMetalSnakeTracker, null, 2, null);
            } else {
                switch(this.minerState) {
                    case Follow:
                    case Approach:
                        this.handleLivingMetalSnakeTracker(livingMetalSnakeTracker);
                        break;
                    case Mine:
                        this.handleLivingMetalSnakeTrackerSafe(livingMetalSnakeTracker);
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
    }

    private void updateMinerStrategy() {
        SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
        List list = uiState != null ? uiState.getItems() : null;
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        List list2 = list;
        if (!list2.isEmpty()) {
            BlockPos blockPos = this.getBlockPos();
            boolean flag;
            if (blockPos != null) {
                BlockPos pos = blockPos;
                flag = list2.contains(pos);
            } else {
                flag = false;
            }
            if (!flag) {
                LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
                if (activeSnake != null && activeSnake.isItems(list2)) {
                    return;
                }
                Iterable iterable = list2;
                Collection list3 = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos2 = (BlockPos) item;
                    if (SnakePositioningSolver.INSTANCE.isSnakeBlock(pos2)) {
                        list3.add(item);
                    }
                }
                LivingMetalSnake livingMetalSnake = LivingCaveSnakesFeature.INSTANCE.resolveComponent((List) list3);
                if (livingMetalSnake == null) {
                    return;
                }
                LivingMetalSnake livingMetalSnake2 = livingMetalSnake;
                if (activeSnake != null) {
                    NebulaChatLogger.logText(this.label, "Miner: the Sleeper moved on from the snake at " + activeSnake.getBlockPos().toShortString());
                    handleIsGone(this, activeSnake, null, 2, null);
                }
                LivingMetalSnakeTracker livingMetalSnakeTracker = new LivingMetalSnakeTracker(livingMetalSnake2);
                this.livingSnake = livingMetalSnakeTracker;
                NebulaChatLogger.logText(this.label, "Miner follows " + SnakePositioningSolver.INSTANCE.formatSnakeSummary(livingMetalSnakeTracker.getItems()) + " " + livingMetalSnakeTracker.getText());
                this.handleMinerState(SnakeMinerStrategy.MinerState.Approach);
                return;
            }
        }
    }

    private void handleLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker) {
        switch(this.livingCaveHelper.resolveCAVEEnum(livingMetalSnakeTracker.getCAVE())) {
            case THERE:
                BlockPos blockPosPrimary = livingMetalSnakeTracker.getBlockPosPrimary();
                if (livingMetalSnakeTracker.isStatePrimary() && SnakePositioningSolver.canMineBlockFromDefault(SnakePositioningSolver.INSTANCE, blockPosPrimary, null, 0.0, 6, null)) {
                    this.walkGoalTracker.resetState();
                    this.handleMinerState(SnakeMinerStrategy.MinerState.Mine);
                    this.handleLivingMetalSnakeTrackerSafe(livingMetalSnakeTracker);
                    return;
                } else {
                    if (!livingMetalSnakeTracker.isStatePrimary()) {
                        this.handleLivingMetalSnakeTrackerNow(livingMetalSnakeTracker);
                        return;
                    }
                    this.currentActive = false;
                    List list = CollectionsKt.take(CollectionsKt.asReversed(CollectionsKt.dropLast(livingMetalSnakeTracker.getItems(), 1)), 6);
                    boolean flag = WalkTaskRunner.matchesWalkTaskRunner(this.walkGoalTracker, blockPosPrimary, WorldUtils.centerOf(blockPosPrimary), false, ((kotlin.jvm.functions.Function1) callback -> SnakeMinerStrategy.resolveBlockPos(blockPosPrimary, list, (kotlin.jvm.functions.Function1) callback)), 4, null);
                    if (!flag && !this.primaryActive) {
                        this.primaryActive = true;
                        NebulaChatLogger.logText(this.label, "Miner: no spot reaches the tail " + blockPosPrimary.toShortString() + " yet");
                    }
                    if (flag) {
                        this.primaryActive = false;
                    }
                    return;
                }
            case GOING:
                this.walkGoalTracker.resetState();
                this.currentActive = false;
                return;
            case FAILED:
                this.handleMinerLeaves(livingMetalSnakeTracker, "can't get to the " + livingMetalSnakeTracker.getCAVE().getLabel() + " floor");
                return;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    private void handleLivingMetalSnakeTrackerNow(LivingMetalSnakeTracker livingMetalSnakeTracker) {
        int idx = SnakePositioningSolver.countReachableBlocksDefault(SnakePositioningSolver.INSTANCE, livingMetalSnakeTracker.getItems(), null, 0.0, 6, null);
        boolean flag = idx == livingMetalSnakeTracker.getCount();
        if (flag != this.currentActive) {
            String label2 = this.label;
            String str = flag ? "in" : "out of";
            int count = livingMetalSnakeTracker.getCount();
            String text = str;
            NebulaChatLogger.logText(label2, "Miner: " + text + " reach of the snake (" + idx + " of " + count + " blocks)");
        }
        this.currentActive = flag;
        if (flag) {
            this.walkGoalTracker.resetState();
        } else {
            BlockPos pos = (BlockPos) livingMetalSnakeTracker.getItems().get(livingMetalSnakeTracker.getCount() / 2);
            WalkTaskRunner.matchesWalkTaskRunner(this.walkGoalTracker, pos, null, false, ((kotlin.jvm.functions.Function1) callback -> SnakeMinerStrategy.resolveBlockPos(livingMetalSnakeTracker, (kotlin.jvm.functions.Function1) callback)), 6, null);
        }
    }

    private void handleLivingMetalSnakeTrackerSafe(LivingMetalSnakeTracker livingMetalSnakeTracker) {
        this.currentActive = true;
        BlockPos blockPosPrimary = livingMetalSnakeTracker.getBlockPosPrimary();
        if (!this.snakeBlockBreaker.hasBlockBreaker() && !SnakePositioningSolver.canMineBlockFromDefault(SnakePositioningSolver.INSTANCE, blockPosPrimary, null, 0.0, 6, null)) {
            this.snakeBlockBreaker.updateBlockBreaker();
            this.snakeWalkController.updateSnakeWalk();
            this.handleMinerState(SnakeMinerStrategy.MinerState.Approach);
        } else if (!livingMetalSnakeTracker.isStatePrimary()) {
            this.snakeBlockBreaker.updateBlockBreaker();
            this.snakeWalkController.updateSnakeWalk();
        } else {
            Integer snakeToolsNow = LivingSnakeTools.INSTANCE.getSnakeToolsNow();
            if (snakeToolsNow != null) {
                int idx = snakeToolsNow;
                if (!LivingSnakeTools.INSTANCE.isSnakeTools(idx)) {
                    this.snakeBlockBreaker.setBlockPos(blockPosPrimary);
                } else {
                    if (this.snakeBlockBreaker.getTargetPos() != null) {
                        this.snakeWalkController.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, blockPosPrimary);
                    } else {
                        this.snakeWalkController.updateSnakeWalk();
                    }
                    switch(this.snakeBlockBreaker.resolveBreakStatus(blockPosPrimary)) {
                        case BROKEN:
                            this.active = true;
                            NebulaChatLogger.logText(this.label, "Miner: " + (livingMetalSnakeTracker.getCount() - 1) + " blocks left");
                            break;
                        case FAILED:
                            this.handleMinerState(SnakeMinerStrategy.MinerState.Approach);
                        case WORKING:
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
            } else {
                LivingMetalSnakeMacroFeature.INSTANCE.setNo("Rift pickaxe");
            }
        }
    }

    @Override
    public void onBlockBroken() {
        LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
        if (activeSnake != null) {
            LivingMetalSnakeTracker livingMetalSnakeTracker = activeSnake;
            BlockPos blockPos = this.snakeBlockBreaker.getBlockPos();
            if (blockPos != null) {
                BlockPos pos = blockPos;
                this.snakeBlockBreaker.updateBlockBreaker();
                if (livingMetalSnakeTracker.isBlockPos(pos)) {
                    NebulaChatLogger.logText(this.label, "Miner: " + pos.toShortString() + " isn't the tail, trying " + livingMetalSnakeTracker.getBlockPosPrimary().toShortString());
                    this.handleMinerState(SnakeMinerStrategy.MinerState.Approach);
                } else {
                    this.handleMinerLeaves(livingMetalSnakeTracker, "can't find its tail");
                }
            }
        }
    }

    private void handleMinerLeaves(LivingMetalSnakeTracker livingMetalSnakeTracker, String str) {
        NebulaChatLogger.logText(this.label, "Miner leaves the snake at " + livingMetalSnakeTracker.getBlockPos().toShortString() + ": " + str);
        this.targetPos = livingMetalSnakeTracker.getBlockPos();
        this.lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        this.reset();
    }

    private void handleLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker, String str) {
        NebulaChatLogger.logText(this.label, "Miner: the snake at " + livingMetalSnakeTracker.getBlockPos().toShortString() + " " + str);
        if (this.active) {
            LivingMetalSnakeMacroFeature.INSTANCE.updateSnakeMacroSafe();
        }
        this.reset();
    }

    public static void handleIsGone(SnakeMinerStrategy snakeMinerStrategy, LivingMetalSnakeTracker livingMetalSnakeTracker, String str, int idx, Object obj) {
        if ((idx & 2) != 0) {
            str = "is gone";
        }
        snakeMinerStrategy.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, str);
    }

    @Override
    public void onMetalHeartCollected() {
        LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
        if (activeSnake != null) {
            LivingMetalSnakeTracker livingMetalSnakeTracker = activeSnake;
            LivingCaveSnakesFeature.INSTANCE.removeComponent(livingMetalSnakeTracker.getSnakeHistory());
            this.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, "broke, a heart came in");
        }
    }

    @Override
    public void reset() {
        this.snakeBlockBreaker.updateBlockBreaker();
        this.walkGoalTracker.resetState();
        this.snakeWalkController.updateSnakeWalk();
        this.livingCaveHelper.processTarget();
        this.livingSnake = null;
        this.active = false;
        this.currentActive = false;
        this.primaryActive = false;
        this.handleMinerState(SnakeMinerStrategy.MinerState.Follow);
    }


    public static final BlockPos resolveBlockPos(BlockPos pos, List list, Function1 callback) {
        return SnakePositioningSolver.findSpotForTargetBlockDefault(SnakePositioningSolver.INSTANCE, pos, list, null, callback, 0.0, 20, null);
    }

    public static final BlockPos resolveBlockPos(LivingMetalSnakeTracker livingMetalSnakeTracker, Function1 callback) {
        SnakePositioningSolver.StandingSpot standingSpot = SnakePositioningSolver.findBestStandingSpotDefault(SnakePositioningSolver.INSTANCE, livingMetalSnakeTracker.getItems(), null, callback, 2, null);
        return standingSpot != null ? standingSpot.getPosition() : null;
    }

    public static enum MinerState {

        Follow, Approach, Mine;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }


}
