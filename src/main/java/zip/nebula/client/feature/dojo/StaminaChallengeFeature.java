package zip.nebula.client.feature.dojo;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dojo.stamina.StaminaArenaNavigator;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolder;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolderPrimary;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.DataHolderSecondary;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Hole;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Launch;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Opening;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Pass;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.TimestampHolder;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Trial;
import zip.nebula.client.feature.dojo.stamina.StaminaModels.Window;
import zip.nebula.client.feature.dojo.stamina.StaminaWallSolver;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class StaminaChallengeFeature implements FeatureBase {
    public static final StaminaChallengeFeature INSTANCE = new StaminaChallengeFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(StaminaChallengeFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(StaminaChallengeFeature.class, "showPlan", "getShowPlan()Z", 0)
    };
    public static final SettingCategory staminaChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DojoModule.INSTANCE.getConfigManager(), "Stamina Challenge", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Wall Dodge", "Moves through the holes in the Stamina challenge's walls.", null, null, 24, null
    );
    public static final ToggleSetting showPlanSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Plan",
        "Marks the hole to go through in each wall coming, the other holes, and where to wait for it, with or without Wall Dodge.",
        null,
        null,
        24,
        null
    );
    public static final List items = CollectionsKt.listOf(new Double[]{0.92, 1.06});
    public static final Color TINT_COLOR = new Color(60, 255, 120, 70);
    public static final Color TINT_COLOR_PRIMARY = new Color(60, 255, 120);
    public static final Color TINT_COLOR_SECONDARY = new Color(255, 200, 0, 25);
    public static final Color TINT_COLOR_FALLBACK = new Color(255, 200, 0, 140);
    public static final Color TINT_COLOR_EXTRA = new Color(0, 200, 255, 90);
    public static final Color TINT_COLOR_AUX = new Color(0, 200, 255);
    public static final Set itemSet = SetsKt.setOf(new String[]{"CHALLENGE COMPLETED", "CHALLENGE FAILED"});
    public static final MutableBlockPos mutableBlockPos = new MutableBlockPos();
    public static final HashSet seenSet = new HashSet();
    public static final ArrayList entries = new ArrayList();
    public static final HashMap cacheMap = new HashMap();
    public static DataHolderSecondary dataHolderSecondary;
    public static List itemsPrimary = CollectionsKt.emptyList();
    public static final HashMap cacheMapPrimary = new HashMap();
    public static final HashMap cacheMapSecondary = new HashMap();
    public static boolean enabled;
    public static boolean enabledPrimary;
    public static boolean enabledSecondary;
    public static boolean enabledFallback;
    public static BlockPos blockPos;
    public static int count;
    public static IntRange intRange = new IntRange(0, 0);
    public static IntRange intRangePrimary = new IntRange(0, 0);
    public static int tickCounter = 1;
    public static long timestamp;
    public static double distance = 10.0;
    public static Float factor;
    public static Rotation rotation;
    public static long timestampPrimary = Long.MIN_VALUE;
    public static List itemsSecondary = CollectionsKt.emptyList();
    public static double distancePrimary;
    public static DataHolderPrimary dataHolderPrimary;
    public static boolean enabledExtra;
    public static Launch launch;
    public static long timestampSecondary;
    public static int countPrimary = -1;
    public static int countSecondary;
    public static int countFallback = -1;
    public static int countExtra = -1;
    public static int tickCounterPrimary;
    public static int tickCounterSecondary;
    public static final ArrayDeque queue = new ArrayDeque();

    @Override
    public SettingCategory getSettingCategory() {
        return staminaChallengeCategory;
    }

    public boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public boolean getShowPlan() {
        return (Boolean) showPlanSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null
            || !DojoArenaState.INSTANCE.isEnabled()
            || DojoArenaState.INSTANCE.getDojoChallengeType() != DojoChallengeType.Stamina) {
            if (enabled) {
                this.applyLabel("the scoreboard dropped the test");
            }
            enabledPrimary = false;
            return;
        }
        if (enabledPrimary) {
            return;
        }
        if (!enabled) {
            this.handleDojoStamina();
        }
        timestamp++;
        if (blockPos == null && !this.checkNativePlayer(player)) {
            return;
        }
        BlockPos pos = blockPos;
        if (Math.hypot(player.getX() - (double) pos.getX() - 0.5, player.getZ() - (double) pos.getZ() - 0.5) > 18.0) {
            this.applyLabelPrimary("teleported out of the arena");
            return;
        }
        this.tickStaminaArena(player);
    }

    private void tickStaminaArena(LocalPlayer player) {
        String groundSuffix = player.onGround() ? "" : " air";
        queue.addLast(
            timestamp + " " + this.resolveLabelForDistance(player.getX())
                + "," + this.resolveLabelForDistance(player.getY() - (double) count)
                + "," + this.resolveLabelForDistance(player.getZ()) + groundSuffix
        );
        if (queue.size() > 20) {
            queue.removeFirst();
        }
        this.applyPlayer(player);
        this.applyPlayerSecondary(player);
        if (DojoArenaState.INSTANCE.isReady()) {
            this.updateStatePrimary();
            return;
        }
        DataHolderSecondary plan = !this.getEnabled() && !this.getShowPlan() ? null : this.computeDataHolderSecondary(player);
        dataHolderSecondary = plan;
        if (this.getShowPlan()) {
            itemsPrimary = this.resolveItemsForPlayer(player);
        }
        if (this.getEnabled() && plan != null && MinecraftAccessor.getInstance().gui.screen() == null) {
            this.applyPlayer(player, plan);
        } else {
            this.updateState();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(str, "Test of Stamina OBJECTIVES")) {
            enabledPrimary = false;
        }
        if (enabled && itemSet.contains(str)) {
            this.applyLabelPrimary(str.toLowerCase(Locale.ROOT));
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (enabled) {
            this.applyLabelPrimary("the world changed");
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        StaminaChallengeTasks.onRender3DEvent(this, render3DEvent);
    }

    public final boolean checkNativePlayer(LocalPlayer player) {
        return StaminaArenaNavigator.detectArena(this, player);
    }

    public void applyBlockPos(BlockPos pos) {
        StaminaArenaNavigator.floodFillPlatform(this, pos);
    }

    public void handleDojoStamina() {
        enabled = true;
        timestamp = 0L;
        NebulaChatLogger.logText(
            "Dojo Stamina",
            "Stamina started, ping " + MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistancePrimary())
                + " ms \u00b1 " + MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistance())
        );
    }

    public void updateState() {
        if (enabledFallback) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            enabledFallback = false;
        }
    }

    public void updateStatePrimary() {
        if (!enabledSecondary) {
            enabledSecondary = true;
            NebulaChatLogger.logText(
                "Dojo Stamina",
                DojoArenaState.INSTANCE.getCount() + " points reach " + DojoArenaState.INSTANCE.getIndex()
                    + " on tick " + timestamp + ", standing still for a wall to end the test"
            );
        }
        dataHolderSecondary = null;
        itemsPrimary = CollectionsKt.emptyList();
        this.updateState();
    }

    public double getDistance() {
        return ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0;
    }

    public double getDistancePrimary() {
        return ServerPingTracker.INSTANCE.getDistance() / 50.0 + 1.0;
    }

    public long resolveTimestampForCount(int x, int z) {
        return (long) x << 32 | (long) z & 0xFFFFFFFFL;
    }

    public int resolveCountForTimestampPrimary(long packed) {
        return (int) (packed >> 32);
    }

    public int resolveCountForTimestamp(long packed) {
        return (int) packed;
    }

    public String resolveLabelForDistance(double doubleVal) {
        return String.format(Locale.ROOT, "%.2f", doubleVal);
    }

    public boolean canHandleCount(int x, int y, int z) {
        BlockState blockState = MinecraftAccessor.getLevel().getBlockState(mutableBlockPos.set(x, y, z));
        return !blockState.isAir() && blockState.getFluidState().isEmpty();
    }

    public boolean canHandleCount(int x, int z) {
        return this.canHandleCount(x, count - 1, z);
    }

    public boolean canHandleDataHolderFallback(DataHolderFallback wall, int col, int row) {
        if (wall.getOption() == Option.X) {
            return this.canHandleCount(wall.getCountPrimary(), count + row, col);
        }
        return this.canHandleCount(col, count + row, wall.getCountPrimary());
    }

    public boolean canHandleDataHolderFallbackPrimary(DataHolderFallback wall, int col, int row) {
        return StaminaWallSolver.isWallCellSolid(this, wall, col, row);
    }

    public String computeLabel(DataHolderFallback wall, int col, int row) {
        if (!this.canHandleDataHolderFallback(wall, col, row)) {
            return null;
        }
        return BuiltInRegistries.BLOCK.getKey(MinecraftAccessor.getLevel().getBlockState(mutableBlockPos).getBlock()).getPath();
    }

    public IntRange resolveIntRangeForOption(Option option) {
        BlockPos pos = blockPos;
        int center = option == Option.X ? pos.getZ() : pos.getX();
        return new IntRange(center - 15, center + 15);
    }

    public int computeCount(DataHolderFallback wall) {
        if (wall.getCountSecondary() != 0) {
            return wall.getCountSecondary();
        }
        BlockPos pos = blockPos;
        int centerCoord = wall.getOption() == Option.X ? pos.getX() : pos.getZ();
        return MathKt.getSign(centerCoord - wall.getCountPrimary());
    }

    public int computeCount(DataHolderFallback wall, double tickValue, double ticksPerBlock) {
        if (tickValue < (double) wall.getTimestamp() + ticksPerBlock) {
            return 0;
        }
        return (int) Math.floor((tickValue - (double) wall.getTimestamp()) / ticksPerBlock);
    }

    public double resolveDistanceForCount(int wallBlock, int dir) {
        return dir < 0 ? (double) wallBlock : -((double) (wallBlock + 1));
    }

    public double computeDistance(DataHolderFallback wall, int dir, double tickValue, double ticksPerBlock) {
        return this.resolveDistanceForCount(wall.getCountPrimary() + dir * this.computeCount(wall, tickValue, ticksPerBlock), dir);
    }

    public double resolveDistanceForPlayer(LocalPlayer player, Option option) {
        return option == Option.X ? player.getZ() : player.getX();
    }

    public double resolveDistanceForPlayerPrimary(LocalPlayer player, Option option) {
        return option == Option.X ? player.getDeltaMovement().z : player.getDeltaMovement().x;
    }

    public double resolveDistanceForPlayerSecondary(LocalPlayer player, Option option) {
        return option == Option.X ? player.getX() : player.getZ();
    }

    public double resolveDistanceForPlayer(LocalPlayer player, Option option, double targetCoord) {
        return StaminaChallengeTasks.resolveDistanceForPlayer(this, player, option, targetCoord);
    }

    public double resolveDistanceForPlayer(LocalPlayer player, Option option, double targetCoord, double speed) {
        double travelTicks = Math.abs(targetCoord - this.resolveDistanceForPlayerSecondary(player, option)) / speed;
        TimestampHolder blocking = this.computeTimestampHolder(player, option, targetCoord);
        if (blocking == null) {
            return travelTicks;
        }
        double waitTicks = RangesKt.coerceAtLeast((double) (blocking.getTimestamp() - timestamp), 0.0);
        return blocking.isEnabled() ? waitTicks + travelTicks : Math.max(waitTicks, travelTicks);
    }

    public Pair resolvePairForPlayer(LocalPlayer player, Pair pair) {
        return TuplesKt.to(
            this.resolveDistanceForPlayer(player, Option.X, ((Number) pair.getFirst()).doubleValue()),
            this.resolveDistanceForPlayer(player, Option.Z, ((Number) pair.getSecond()).doubleValue())
        );
    }

    public boolean canHandlePlayerAlt(LocalPlayer player, Option option, int col) {
        int alongBlock = Mth.floor(this.resolveDistanceForPlayerSecondary(player, option));
        long packed = option == Option.X
            ? this.resolveTimestampForCount(alongBlock, col)
            : this.resolveTimestampForCount(col, alongBlock);
        return seenSet.contains(packed);
    }

    public boolean canHandleOption(Option option, int dir, double orientedAlong, double across) {
        int acrossBlock = Mth.floor(across);
        double[] samples = new double[]{orientedAlong, orientedAlong + 1.0};
        for (double sample : samples) {
            int alongBlock = Mth.floor((double) (-dir) * sample);
            long packed = option == Option.X
                ? this.resolveTimestampForCount(alongBlock, acrossBlock)
                : this.resolveTimestampForCount(acrossBlock, alongBlock);
            if (!seenSet.contains(packed)) {
                return false;
            }
        }
        return true;
    }

    public int resolveCountForDistance(double target, double current, double velocity, double tolerance) {
        double diff = target - current;
        if (Math.abs(diff) <= tolerance) {
            return 0;
        }
        double stoppingDist = velocity * diff > 0.0 ? Math.abs(velocity) / 0.45399999999999996 : 0.0;
        return stoppingDist >= Math.abs(diff) - tolerance / 2.0 ? 0 : (int) Math.signum(diff);
    }

    public void applyEnabled(boolean jump, boolean sneak, boolean sprint) {
        MovementController.OverrideClientInput.INSTANCE.setOverrides(true, false, false, false, jump, sneak, sprint);
    }

    public void applyPlayer(LocalPlayer player, int stepX, int stepZ, boolean sneak) {
        StaminaArenaNavigator.movePlayerByStep(player, stepX, stepZ, sneak);
    }

    public void applyPlayer(LocalPlayer player, double targetX, double targetZ, boolean tightX, boolean tightZ) {
        StaminaArenaNavigator.movePlayerToTarget(this, player, targetX, targetZ, tightX, tightZ);
    }

    public boolean canHandlePlayer(LocalPlayer player, Rotation desiredRot) {
        return StaminaArenaNavigator.aimTowardsRotation(this, player, desiredRot);
    }

    public boolean canHandlePlayerAlt(LocalPlayer player, float desiredYaw) {
        return StaminaArenaNavigator.aimTowardsYaw(this, player, desiredYaw);
    }

    public boolean canHandlePlayerExtra(LocalPlayer player, double targetX, double targetZ) {
        return StaminaArenaNavigator.sprintTowardsFarTarget(this, player, targetX, targetZ);
    }

    public Rotation resolveRotationForPlayer(LocalPlayer player, Pass pass, int dir, Opening opening) {
        return StaminaArenaNavigator.computeWallAimRotation(player, pass, dir, opening);
    }

    public void applyDataHolderFallback(DataHolderFallback wall, int dir, boolean jumpNow, boolean crouchInAir) {
        enabledFallback = true;
        enabledExtra = !jumpNow;
        this.applyEnabled(jumpNow, false, true);
        if (jumpNow) {
            dataHolderPrimary = new DataHolderPrimary(wall, dir, crouchInAir, timestamp);
        }
    }

    public String resolveLabelForPlayerPrimary(LocalPlayer player, DataHolderFallback wall) {
        return StaminaArenaNavigator.describeTouchedBox(this, player, wall);
    }

    public Window computeWindow(DataHolderFallback wall, double playerPos) {
        return StaminaWallSolver.computeWindow(this, wall, playerPos);
    }

    public Window resolveWindowForPlayer(LocalPlayer player, DataHolderFallback wall) {
        return this.computeWindow(wall, this.resolveDistanceForPlayerSecondary(player, wall.getOption()));
    }

    public List computeItems(DataHolderFallback wall, int col) {
        return StaminaWallSolver.computeOpenRowRanges(this, wall, col);
    }

    public void applyDataHolderFallbackPrimary(DataHolderFallback wall) {
        StaminaWallSolver.cacheWallColumns(this, wall);
    }

    public Opening computeOpening(DataHolderFallback wall, int col) {
        return StaminaWallSolver.computeOpening(this, wall, col);
    }

    public boolean canHandleDataHolderFallback(DataHolderFallback wall, int col) {
        return StaminaWallSolver.canPassColumn(this, wall, col);
    }

    public List resolveItemsForPlayer(LocalPlayer player, DataHolderFallback wall) {
        return StaminaWallSolver.extractWallHoles(this, player, wall);
    }

    public AABB computeBounds(DataHolderFallback wall, Hole hole) {
        return StaminaWallSolver.computeHoleBounds(this, wall, hole);
    }

    public final Pass computeNativePlayer(LocalPlayer player, DataHolderFallback wall, Window window, DataHolderFallback nextWall) {
        return StaminaWallSolver.selectBestPass(this, player, wall, window, nextWall);
    }

    public Pass resolvePassForPlayer(LocalPlayer player, Option option) {
        return StaminaWallSolver.resolvePassForOption(this, player, option);
    }

    public Trial resolveTrialForPlayer(
        LocalPlayer player,
        Pass pass,
        Opening opening,
        int jumpTick,
        boolean crouchAfterJump,
        double speedMultiplier,
        double tickShift
    ) {
        return StaminaChallengeTasks.resolveTrialForPlayer(
            this, player, pass, opening, jumpTick, crouchAfterJump, speedMultiplier, tickShift
        );
    }

    public static Trial computeTrial(
        StaminaChallengeFeature self,
        LocalPlayer player,
        Pass pass,
        Opening opening,
        int jumpTick,
        boolean crouchAfterJump,
        double speedMultiplier,
        double tickShift,
        int mask,
        Object marker
    ) {
        if ((mask & 64) != 0) {
            tickShift = 0.0;
        }
        return self.resolveTrialForPlayer(player, pass, opening, jumpTick, crouchAfterJump, speedMultiplier, tickShift);
    }

    public boolean canHandlePlayer(LocalPlayer player, Pass pass, Opening opening, int jumpTick, boolean crouchAfterJump) {
        return StaminaChallengeTasks.canHandlePlayer(this, player, pass, opening, jumpTick, crouchAfterJump);
    }

    public DataHolder resolveDataHolderForPlayer(LocalPlayer player, Pass pass, Opening opening) {
        return StaminaChallengeTasks.resolveDataHolderForPlayer(this, player, pass, opening);
    }

    public boolean canHandlePlayer(LocalPlayer player, DataHolderFallback wall, double targetCoord) {
        return StaminaChallengeTasks.canHandlePlayer(this, player, wall, targetCoord);
    }

    public TimestampHolder computeTimestampHolder(LocalPlayer player, Option option, double targetCoord) {
        return StaminaChallengeTasks.computeTimestampHolder(this, player, option, targetCoord);
    }

    public Pair resolvePairForPlayer(LocalPlayer player, Pass pass, int dir) {
        return StaminaChallengeTasks.resolvePairForPlayer(this, player, pass, dir);
    }

    public DataHolderSecondary computeDataHolderSecondary(LocalPlayer player) {
        return StaminaChallengeTasks.computeDataHolderSecondary(this, player);
    }

    public List resolveItemsForPlayer(LocalPlayer player) {
        return StaminaChallengeTasks.resolveItemsForPlayer(this, player);
    }

    public void applyPlayer(LocalPlayer player) {
        StaminaChallengeTasks.applyPlayer(this, player);
    }

    public void applyPlayerPrimary(LocalPlayer player) {
        StaminaChallengeTasks.applyPlayerPrimary(this, player);
    }

    public void applyPlayerSecondary(LocalPlayer player) {
        StaminaChallengeTasks.applyPlayerSecondary(this, player);
    }

    public void applyPlayer(LocalPlayer player, DataHolderSecondary plan) {
        StaminaChallengeTasks.applyPlayer(this, player, plan);
    }

    public void applyPlayer(LocalPlayer player, Pass pass, Pair pair) {
        StaminaChallengeTasks.applyPlayer(this, player, pass, pair);
    }

    public void applyPlayerAlt(LocalPlayer player, DataHolderPrimary jumpState) {
        StaminaChallengeTasks.applyPlayerAlt(this, player, jumpState);
    }

    public void applyOption(Option option) {
        StaminaChallengeTasks.applyOption(this, option);
    }

    public void applyOption(Option option, Set set) {
        StaminaChallengeTasks.applyOption(this, option, set);
    }

    public Integer computeIndex(DataHolderFallback wall, Set set) {
        return StaminaChallengeTasks.computeIndex(this, wall, set);
    }

    public void applyDataHolderFallback(DataHolderFallback wall, int newPos) {
        StaminaChallengeTasks.applyDataHolderFallback(this, wall, newPos);
    }

    public void applyDataHolderFallback(DataHolderFallback wall) {
        StaminaChallengeTasks.applyDataHolderFallback(this, wall);
    }

    public void applyDataHolderFallbackSecondary(DataHolderFallback wall) {
        StaminaChallengeTasks.applyDataHolderFallbackSecondary(this, wall);
    }

    public String resolveLabelForPlayer(LocalPlayer player, DataHolderFallback wall) {
        return StaminaChallengeTasks.resolveLabelForPlayer(this, player, wall);
    }

    public void applyLabel(String reason) {
        StaminaChallengeTasks.applyLabel(this, reason);
    }

    public void applyLabelPrimary(String reason) {
        this.applyLabel(reason);
        enabledPrimary = true;
    }

    public static final boolean matchesDataHolderFallback(DataHolderFallback wall, Pass pass) {
        return pass.getWall() == wall;
    }

    public static final boolean matchesDataHolderFallbackPrimary(DataHolderFallback wall, Pass pass) {
        return pass.getWall() == wall;
    }

    public static final boolean matchesOption(Option option, DataHolderFallback wall) {
        return wall.getOption() == option && INSTANCE.computeCount(wall) != 0 && !wall.isEnabledPrimary();
    }

    public static final boolean matchesOption(Option option, LocalPlayer player, double targetCoord, DataHolderFallback wall) {
        return wall.getOption() == option
            && !wall.isEnabledPrimary()
            && INSTANCE.computeCount(wall) != 0
            && INSTANCE.canHandlePlayer(player, wall, targetCoord);
    }

    public static final TimestampHolder computeTimestampHolder(int moveDir, LocalPlayer player, double targetCoord, DataHolderFallback wall) {
        int wallDir = INSTANCE.computeCount(wall);
        if (wallDir != moveDir) {
            Window window = INSTANCE.resolveWindowForPlayer(player, wall);
            return window != null ? new TimestampHolder(window.getLeave(), true) : null;
        }
        double edge = wallDir > 0 ? (double) wall.getCountPrimary() : (double) wall.getCountPrimary() + 1.0;
        int steps = RangesKt.coerceAtLeast(Mth.ceil((double) wallDir * (targetCoord - edge) + 0.3), 0);
        Double score = wall.getScore();
        double speed = score != null ? score : distance;
        return new TimestampHolder(wall.getTimestamp() + MathKt.roundToLong((double) steps * speed), false);
    }

    public static final CharSequence computeText(DataHolderFallback wall, int row, int col) {
        return INSTANCE.canHandleDataHolderFallbackPrimary(wall, col, row) ? "#" : ".";
    }

    public static final CharSequence resolveTextForIntRange(IntRange colRange, DataHolderFallback wall, int row) {
        return KotlinStringUtils.joinToString(
            colRange, "", number -> computeText(wall, row, KotlinReflectBridge.unboxInt(number))
        );
    }

    public static enum Option {
        X("x", "z"),
        Z("z", "x");

        public final String label;
        public final String labelPrimary;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private Option(String label2, String labelPrimary2) {
            this.label = label2;
            this.labelPrimary = labelPrimary2;
        }

        public final String getLabel() {
            return this.label;
        }

        public final String getLabelPrimary() {
            return this.labelPrimary;
        }

        public final Option getOption() {
            return this == X ? Z : X;
        }
    }
}
