package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.walk.WalkTaskRunner;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
import zip.nebula.client.feature.rift.bacte.AutonullCombatHandler;
public final class SnakeSleeperStrategy implements LivingSnakeStrategy {


    public final String label = LivingMetalSnakeMacroFeature.INSTANCE.getMacroName();

    public SnakeSleeperStrategy.SleeperState sleeperState = SnakeSleeperStrategy.SleeperState.Pick;

    public LivingMetalSnakeTracker livingSnake;

    public boolean active;

    public boolean currentActive;

    public int counter;

    public TimeMark lastMarkedAt;

    public boolean primaryActive;

    public final SnakeCalmController snakeCalmController = new SnakeCalmController();

    public final WalkTaskRunner walkGoalTracker = new WalkTaskRunner(this.label);

    public final LivingCaveFloorNavigator livingCaveHelper = new LivingCaveFloorNavigator(this.label);

    public final com.github.benmanes.caffeine.cache.Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(30L, TimeUnit.SECONDS).build();


    public static final long TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);

    private void handleSleeperState(SnakeSleeperStrategy.SleeperState sleeperState2) {
        if (this.sleeperState != sleeperState2) {
            NebulaChatLogger.logText(this.label, "Sleeper: " + this.sleeperState + " -> " + sleeperState2);
        }
        this.sleeperState = sleeperState2;
    }

    @Override
    public LivingMetalSnakeTracker getActiveSnake() {
        return this.livingSnake;
    }

    public final boolean isActive() {
        return this.active;
    }

    @Override
    public boolean isEngaged() {
        return this.sleeperState == SnakeSleeperStrategy.SleeperState.Hold || this.livingCaveHelper.hasState();
    }

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public String getStatusText() {
        return switch(this.sleeperState) {
            case Pick ->
                "Looking for a snake";
            case Approach ->
                {
                    String _s = this.livingCaveHelper.getText();
                    yield _s != null ? _s : "Walking to a snake";
                }
            case Hold ->
                this.primaryActive ? "Waiting for the Miner" : (this.active ? "Calming the snake" : "Aiming the Pungi");
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    @Override
    public void tick() {
        LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
        if (activeSnake != null) {
            activeSnake.processTarget();
            if (activeSnake.isStateSecondary()) {
                handleIsGone(this, activeSnake, null, 2, null);
                return;
            }
            boolean flag;
            label50: {
                SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
                if (uiState != null) {
                    BlockPos blockPosSecondary = uiState.getBlockPosSecondary();
                    if (blockPosSecondary != null) {
                        BlockPos pos = blockPosSecondary;
                        flag = activeSnake.getItems().contains(pos);
                        break label50;
                    }
                }
                flag = false;
            }
            if (flag) {
                this.handleLivingMetalSnakeTracker(activeSnake, "the Miner can't find its tail");
                return;
            }
        }
        switch(this.sleeperState) {
            case Pick:
                this.updateSleeperStrategy();
                break;
            case Approach:
                if (activeSnake == null) {
                    this.updateSleeperStrategy();
                    return;
                }
                this.handleLivingMetalSnakeTracker(activeSnake);
                break;
            case Hold:
                if (activeSnake == null) {
                    this.updateSleeperStrategy();
                    return;
                }
                this.handleLivingMetalSnakeTrackerNow(activeSnake);
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    private void updateSleeperStrategy() {
        Player player = LivingMetalSnakeMacroFeature.INSTANCE.getPlayer();
        LivingMetalSnake livingMetalSnake2 = SnakePositioningSolver.INSTANCE.selectBestSnake(player != null ? player.position() : null, SnakeDuoLinkClient.INSTANCE.getUuidSerializer(), ((kotlin.jvm.functions.Function1) livingMetalSnake -> SnakeSleeperStrategy.hasSnakeSleeperStrategy(this, (LivingMetalSnake) livingMetalSnake)));
        if (livingMetalSnake2 != null) {
            LivingMetalSnake livingMetalSnake3 = livingMetalSnake2;
            LivingMetalSnakeTracker livingMetalSnakeTracker = new LivingMetalSnakeTracker(livingMetalSnake3);
            this.livingSnake = livingMetalSnakeTracker;
            NebulaChatLogger.logText(this.label, "Sleeper picked " + SnakePositioningSolver.INSTANCE.formatSnakeSummary(livingMetalSnakeTracker.getItems()) + " " + livingMetalSnakeTracker.getText());
            this.handleSleeperState(SnakeSleeperStrategy.SleeperState.Approach);
        }
    }

    private void handleLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker) {
        switch(this.livingCaveHelper.resolveCAVEEnum(livingMetalSnakeTracker.getCAVE())) {
            case THERE:
                AutonullCombatHandler.NearbyPlayerThreat nearbyPlayerThreat = AutonullCombatHandler.INSTANCE.resolveNearbyPlayerThreat(livingMetalSnakeTracker.getItems());
                if (nearbyPlayerThreat != null) {
                    this.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, nearbyPlayerThreat.formatText());
                    return;
                } else {
                    BlockPos blockPos = livingMetalSnakeTracker.getBlockPos();
                    if (SnakePositioningSolver.canMineBlockFromDefault(SnakePositioningSolver.INSTANCE, blockPos, null, 6.0, 2, null)) {
                        this.walkGoalTracker.resetState();
                        this.handleSleeperState(SnakeSleeperStrategy.SleeperState.Hold);
                        this.handleLivingMetalSnakeTrackerNow(livingMetalSnakeTracker);
                        return;
                    }
                    boolean flag = WalkTaskRunner.matchesWalkTaskRunner(this.walkGoalTracker, blockPos, null, false, ((kotlin.jvm.functions.Function1) callback -> SnakeSleeperStrategy.resolveBlockPos(blockPos, this, (kotlin.jvm.functions.Function1) callback)), 6, null);
                    if (!flag) {
                        this.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, "no spot to calm its head from");
                    }
                    return;
                }
            case GOING:
                this.walkGoalTracker.resetState();
                this.snakeCalmController.updateSnakeCalmNow();
                return;
            case FAILED:
                this.handleLivingMetalSnakeTracker(livingMetalSnakeTracker, "can't get to the " + livingMetalSnakeTracker.getCAVE().getLabel() + " floor");
                return;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    private boolean hasPosition(Vec3 vec) {
        SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
        if (uiState != null) {
            BlockPos blockPos = uiState.getBlockPos();
            if (blockPos != null) {
                BlockPos pos = blockPos;
                Vec3 vec2 = Vec3.atBottomCenterOf(pos);
                if (vec.distanceTo(vec2) < 1.5) {
                    return true;
                }
                LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
                if (activeSnake != null) {
                    BlockPos blockPosPrimary = activeSnake.getBlockPosPrimary();
                    if (blockPosPrimary != null) {
                        BlockPos pos2 = blockPosPrimary;
                        Vec3 vec3 = vec.add(0.0, 0.9, 0.0);
                        return SnakePositioningSolver.INSTANCE.distancePointToSegment(vec3, vec2.add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0), WorldUtils.centerOf(pos2)) < 0.75;
                    }
                }
                return false;
            }
        }
        return false;
    }

    private void handleLivingMetalSnakeTrackerNow(LivingMetalSnakeTracker livingMetalSnakeTracker) {
        Integer snakeTools = LivingSnakeTools.INSTANCE.getSnakeTools();
        if (snakeTools == null) {
            LivingMetalSnakeMacroFeature.INSTANCE.setNo("Frozen Water Pungi");
        } else {
            int idx = snakeTools;
            if (LivingSnakeTools.INSTANCE.isSnakeTools(idx)) {
                BlockPos blockPos = livingMetalSnakeTracker.getBlockPos();
                if (!SnakePositioningSolver.canMineBlockFromDefault(SnakePositioningSolver.INSTANCE, blockPos, null, 6.0, 2, null)) {
                    this.snakeCalmController.updateSnakeCalm();
                    this.active = false;
                    this.counter++;
                    if (this.counter >= 10) {
                        this.counter = 0;
                        this.handleSleeperState(SnakeSleeperStrategy.SleeperState.Approach);
                    }
                } else {
                    this.counter = 0;
                    this.primaryActive = !livingMetalSnakeTracker.isStatePrimary() && !this.hasSleeperStrategy();
                    if (this.primaryActive) {
                        this.snakeCalmController.setBlockPos(blockPos);
                        this.active = false;
                    } else {
                        BooleanRef booleanRef = new BooleanRef();
                        boolean active2 = this.active;
                        this.active = this.snakeCalmController.canBlockPos(blockPos, ((kotlin.jvm.functions.Function1) pos -> SnakeSleeperStrategy.canBooleanRef(booleanRef, blockPos, livingMetalSnakeTracker, (BlockPos) pos)));
                        if (this.active && !active2) {
                            String label2 = this.label;
                            String str = "%.2f";
                            Object[] objs = new Object[] { MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(blockPos)) };
                            NebulaChatLogger.logText(label2, "Pungi on the snake from " + String.format(str, objs) + " blocks");
                        }
                        if (booleanRef.element && !this.currentActive) {
                            this.currentActive = true;
                            NebulaChatLogger.logText(this.label, "Pungi on the head " + blockPos.toShortString());
                        }
                    }
                }
            }
        }
    }

    private boolean hasSleeperStrategy() {
        SnakeMessage uiState = SnakeDuoLinkClient.INSTANCE.getUiState();
        if ((uiState != null) && (uiState.isInPlace())) {
            return true;
        } else {
            TimeMark lastMarkedAt2 = this.lastMarkedAt;
            if (this.lastMarkedAt == null) {
                ValueTimeMark valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
                this.lastMarkedAt = KotlinStdlib.valueTimeMarkBox(val);
                lastMarkedAt2 = valueTimeMark;
            }
            TimeMark timeMark = lastMarkedAt2;
            if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) < 0) {
                return false;
            } else {
                NebulaChatLogger.logText(this.label, "Sleeper: the Miner isn't in reach after " + KotlinStdlib.durationInWholeSeconds(TIMEOUT_DURATION) + " s, calming anyway");
                return true;
            }
        }
    }

    private void handleLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker, String str) {
        NebulaChatLogger.logText(this.label, "Sleeper leaves the snake at " + livingMetalSnakeTracker.getBlockPos().toShortString() + ": " + str);
        this.lookupCache.put(livingMetalSnakeTracker.getSnakeHistory(), Unit.INSTANCE);
        this.reset();
    }

    private void handleLivingMetalSnakeTrackerNow(LivingMetalSnakeTracker livingMetalSnakeTracker, String str) {
        NebulaChatLogger.logText(this.label, "Sleeper: the snake at " + livingMetalSnakeTracker.getBlockPos().toShortString() + " " + str);
        if (this.currentActive) {
            LivingMetalSnakeMacroFeature.INSTANCE.updateSnakeMacroSafe();
        }
        this.reset();
    }

    public static void handleIsGone(SnakeSleeperStrategy snakeSleeperStrategy, LivingMetalSnakeTracker livingMetalSnakeTracker, String str, int idx, Object obj) {
        if ((idx & 2) != 0) {
            str = "is gone";
        }
        snakeSleeperStrategy.handleLivingMetalSnakeTrackerNow(livingMetalSnakeTracker, str);
    }

    @Override
    public void onMetalHeartCollected() {
        LivingMetalSnakeTracker activeSnake = this.getActiveSnake();
        if (activeSnake != null) {
            LivingMetalSnakeTracker livingMetalSnakeTracker = activeSnake;
            LivingCaveSnakesFeature.INSTANCE.removeComponent(livingMetalSnakeTracker.getSnakeHistory());
            this.handleLivingMetalSnakeTrackerNow(livingMetalSnakeTracker, "broke, a heart came in");
        }
    }

    @Override
    public void reset() {
        this.snakeCalmController.updateSnakeCalmNow();
        this.walkGoalTracker.resetState();
        this.livingCaveHelper.processTarget();
        this.livingSnake = null;
        this.active = false;
        this.currentActive = false;
        this.counter = 0;
        this.lastMarkedAt = null;
        this.primaryActive = false;
        this.handleSleeperState(SnakeSleeperStrategy.SleeperState.Pick);
    }



    public static final boolean hasSnakeSleeperStrategy(SnakeSleeperStrategy snakeSleeperStrategy, LivingMetalSnake livingMetalSnake) {
        return snakeSleeperStrategy.lookupCache.getIfPresent(livingMetalSnake) != null;
    }

    public static final BlockPos resolveBlockPos(BlockPos pos, SnakeSleeperStrategy snakeSleeperStrategy, Function1 callback) {
        return SnakePositioningSolver.findSpotForTargetBlockDefault(SnakePositioningSolver.INSTANCE, pos, null, ((kotlin.jvm.functions.Function1) (_a0) -> SnakeSleeperStrategy.canSnakeSleeperStrategy((SnakeSleeperStrategy) (snakeSleeperStrategy), ((Vec3) _a0))), callback, 6.0, 2, null);
    }

    public static final boolean canBooleanRef(BooleanRef booleanRef, BlockPos pos, LivingMetalSnakeTracker livingMetalSnakeTracker, BlockPos pos2) {
        booleanRef.element = Objects.equals(pos2, pos);
        return livingMetalSnakeTracker.getItems().contains(pos2) && SnakePositioningSolver.INSTANCE.isSnakeBlock(pos2);
    }

    public static final boolean canSnakeSleeperStrategy(SnakeSleeperStrategy snakeSleeperStrategy, Vec3 vec) {
        return snakeSleeperStrategy.hasPosition(vec);
    }




    public static enum SleeperState {

        Pick, Approach, Hold;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
