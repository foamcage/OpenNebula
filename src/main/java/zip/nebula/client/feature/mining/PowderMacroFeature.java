package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.combat.weapons.EntityCombatTarget;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.mining.PowderModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.PowderMacroHudCard;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.human.RotationSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.powder.PowderChestGeometry;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.mining.powder.PowderTunnelScanner;
public final class PowderMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final PowderMacroFeature INSTANCE = new PowderMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final MacroStatsTracker.NamedEntry CHESTS_STAT_COUNTER = INSTANCE.getSessionStats().getText("Chests");

    public static final AreaRequirement OVERLAY_HUD = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS);

    public static final SettingCategory miningCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Mining", null, 2, null);

    public static final SettingCategory treasureChestsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Treasure Chests", null, 2, null);

    public static final SettingCategory autoRefuelCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Refuel", null, 2, null);

    public static final SettingCategory autoHotmUpgraderCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto HOTM Upgrader", null, 2, null);

    public static final KeybindSetting togglePowderMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Powder Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> PowderMacroFeature.onToggleKeyPressed(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final DropdownSetting selectedAreaDelegate;

    public static final SliderSetting drillSlotDelegate;

    public static final SliderSetting weaponSlotDelegate;

    public static final SliderSetting boundaryMarginDelegate;

    public static final ToggleSetting leaveMagmaFieldsDelegate;

    public static final ToggleSetting showHudDelegate;

    public static final List EVENT_SUBSCRIBERS;

    public static final ToggleSetting nukerDelegate;

    public static final SliderSetting nukerSpeedDelegate;

    public static final SliderSetting nukerFovDelegate;

    public static final SliderSetting nukerHeightDelegate;

    public static final ToggleSetting shouldCrouchDelegate;

    public static final ToggleSetting strafeDelegate;

    public static final SliderSetting tunnelWidthSettingDelegate;

    public static final RangeSliderSetting standDistanceDelegate;

    public static final SliderSetting sweepTimeDelegate;

    public static final ToggleSetting pitchFollowsYawDelegate;

    public static final SliderSetting upperPitchDelegate;

    public static final SliderSetting lowerPitchDelegate;

    public static final ToggleSetting openChestsDelegate;

    public static final ToggleSetting maxedGreatExplorerDelegate;

    public static final RangeSliderSetting chestReactionDelayDelegate;

    public static final ToggleSetting chestRotationDelegate;

    public static final SliderSetting chestRotationMultiplierDelegate;

    public static final ToggleSetting jasperSwapDelegate;

    public static final SliderSetting jasperSlotDelegate;

    public static final ToggleSetting autoRefuelDelegate;

    public static final SliderSetting fuelThresholdDelegate;

    public static final DropdownSetting fuelTypeDelegate;

    public static final ToggleSetting autoBuyFuelDelegate;

    public static final ToggleSetting autoHotmUpgraderDelegate;

    public static final SliderSetting hotmMinUpgradesDelegate;

    public static final CustomPlanSetting HOTM_PLAN_SETTING;

    public static final Set SOLID_MINABLE_BLOCKS;

    public static final long ACTION_BASE_DELAY;

    public static final double CHEST_REACH_RADIUS;

    public static final long STEP_COOLDOWN_DURATION;

    public static final long TURN_COOLDOWN_DURATION;

    public static final long STRAFE_COOLDOWN_DURATION;

    public static final long CHEST_OPEN_TIMEOUT;

    public static final long STUCK_RECOVERY_TIMEOUT;

    public static final Regex MOB_NAMETAG_REGEX;

    public static final long POST_ACTION_HOLD_DURATION;

    public static final MutableState MACRO_STATE_HOLDER;

    public static final KeyMovementController MOVEMENT_CONTROLLER;

    public static final CooldownTimer TICK_JITTER_COOLDOWN;

    public static CrystalHollowsRegion currentBiomeArea;

    public static final CooldownTimer ACTION_STEP_COOLDOWN;

    public static double tunnelHeadingYaw;

    public static double swayPhaseRadians;

    public static double swayTargetYawOffset;

    public static long lastRotationUpdateNs;

    public static double currentLookYaw;

    public static double currentLookPitch;

    public static double tunnelCeilingPitch;

    public static double tunnelFloorPitch;

    public static double pitchSwayAmplitude;

    public static boolean isStrafingRight;

    public static double swaySpeedFactor;

    public static long lastSwayAdvanceMs;

    public static double yawNoiseOffset;

    public static double pitchNoiseOffset;

    public static long lastNoiseUpdateMs;

    public static Rotation smoothedRotationDelta;

    public static Rotation targetRotationDelta;

    public static double desiredYawVelocity;

    public static double desiredPitchVelocity;

    public static Vec3 lastSampledPlayerPos;

    public static long lastPositionSampleMs;

    public static double activeSwayOmega;

    public static boolean isMiningTunnelActive;

    public static Vec3 headingAnchorPos;

    public static final CooldownTimer HEADING_ANCHOR_COOLDOWN;

    public static final CooldownTimer ATTACK_PAUSE_COOLDOWN;

    public static int consecutiveObstructions;

    public static BlockPos lastObstacleBlockPos;

    public static BlockPos plannedTurnTargetPos;

    public static double plannedTurnYaw;

    public static final CooldownTimer TURN_CHECK_COOLDOWN;

    public static boolean hasQueuedTurn;

    public static BlockPos currentStandingBlock;

    public static boolean isCrouchingForTunnel;

    public static Vec3 lastMotionVector;

    public static Vec3 tunnelOriginPos;

    public static double lateralDriftOffset;

    public static double minTunnelClearance;

    public static double maxTunnelClearance;

    public static Double measuredMiningReach;

    public static final CooldownTimer DIRECTION_SWITCH_COOLDOWN;

    public static double forwardSpeedScale;

    public static double strafeSpeedScale;

    public static double rotationGainScale;

    public static final CooldownTimer STRAFE_RECHECK_COOLDOWN;

    public static BlockPos lastMinedBlockPos;

    public static final CooldownTimer BLOCK_PROGRESS_COOLDOWN;

    public static final HashMap VISITED_TUNNEL_CELLS;

    public static final ArrayList RECENT_TURN_HEADINGS;

    public static final HashMap FAILED_ESCAPE_SPOTS;

    public static final CooldownTimer STUCK_CHECK_COOLDOWN;

    public static final CooldownTimer OBSTACLE_RECOVERY_COOLDOWN;

    public static boolean needsWallTurn;

    public static final CooldownTimer WALL_SCAN_COOLDOWN;

    public static double lookAheadHeadingYaw;

    public static final HashSet EXPLORED_SECTOR_KEYS;

    public static Double anchorBaseY;

    public static Double lastStepY;

    public static final CooldownTimer ELEVATION_DRIFT_COOLDOWN;

    public static final Cache DISCOVERED_CHESTS_CACHE;

    public static final Cache COMPLETED_CHESTS_CACHE;

    public static final Cache RECENT_CHEST_LOCKS_CACHE;

    public static BlockPos activeChestPos;

    public static final CooldownTimer CHEST_APPROACH_COOLDOWN;

    public static BlockPos pendingLockpickChestPos;

    public static final CooldownTimer CHEST_CLICK_COOLDOWN;

    public static boolean hasActiveLockParticle;

    public static Pair activeLockParticlePos;

    public static final CooldownTimer LOCK_AIM_COOLDOWN;

    public static final HashMap ABANDONED_CHEST_TIMES;

    public static final HashMap CHEST_DISCOVERY_TIMES;

    public static final HashMap CHEST_RETRY_COUNTS;

    public static long chestOpenStartTimeMs;

    public static Long lastChestLockTimeMs;

    public static BlockPos walkingToChestPos;

    public static BlockPos obstructionBlockPos;

    public static Vec3 obstructionAimPoint;

    public static final CooldownTimer OBSTRUCTION_CLEAR_COOLDOWN;

    public static Vec3 currentChestAimPoint;

    public static BlockPos lastOpenedChestPos;

    public static BlockPos lockedChestBlockPos;

    public static RotationHandle activeRotationHandle;

    public static final CooldownTimer CHEST_RETARGET_COOLDOWN;

    public static final CooldownTimer LOCKPICK_TIMEOUT_COOLDOWN;

    public static BlockPos lastChestStandPos;

    public static final MeleeCombatStrategy COMBAT_HANDLER;

    public static EntityCombatTarget activeMobTarget;

    public static final CooldownTimer COMBAT_TIMEOUT_COOLDOWN;

    public static boolean isCombatEngaged;

    public static int warpRetryCount;

    public static final CooldownTimer BIOME_RECHECK_COOLDOWN;

    public static Double pendingTurnAngle;

    public static Double pendingTurnFallbackAngle;

    public static boolean needsInitialHeading;

    public static PowderTunnelScanner.MiningSpot activeEscapeSpot;

    public static int escapeAttemptCount;

    public static final CooldownTimer HOTM_UPGRADE_COOLDOWN;

    public static Long lastAbilityTriggerMs;

    public static final CooldownTimer REFUEL_CHECK_COOLDOWN;

    public static int stalledTicksCount;

    public static String lastDebugSummary;

    public static boolean isAwaitingHotmMenu;

    public static long lastHotmCheckMs;

    public static final RotationSampler ROTATION_SAMPLER;

    public static boolean isRotationSamplerActive;

    public static Rotation lastSampledRotation;

    public static boolean isBreakingObstruction;

    public static final long EXTENDED_HOLD_DURATION;

    public static double lastHorizontalSpeed;

    public static final HashMap PENDING_BREAK_BLOCKS;

    public static final HashMap RECENT_PARTICLE_HITS;

    public static Pair lastKnownChestLine;

    public static BlockPos lastEvaluatedBlock;

    public static final WarpRoute DEFAULT_RETURN_ROUTE;

    void recordChestOpened() { PowderMacroTasks.recordChestOpened(this); }
    public static void resumeMiningWithDefaults(PowderMacroFeature powderMacroFeature, boolean flag, int idx, Object obj) { PowderMacroSolver.resumeMiningWithDefaults(powderMacroFeature, flag, idx, obj); }
    public static final boolean isHostileCrystalMob(Player player, LivingEntity livingEntity) {
        return !Objects.equals(livingEntity, player) && livingEntity.isAlive() && !(livingEntity instanceof ArmorStand) && !(livingEntity instanceof Animal) && (!(livingEntity instanceof Player) || !MobHeadTextureUtil.matchesPlayerPrimary((Player) livingEntity)) && !INSTANCE.hasMobLevelNametag(livingEntity);
    }

    void resumeMiningOrOpenNextChest(boolean flag) { PowderMacroSolver.resumeMiningOrOpenNextChest(this, flag); }
    public static void recordTurnHeadingWithDefaults(PowderMacroFeature feature, double headingYaw, long nowMs, long ttlMs, int defaultMask, Object marker) { PowderMacroSolver.recordTurnHeadingWithDefaults(feature, headingYaw, nowMs, ttlMs, defaultMask, marker); }
    double computeHalfTunnelOffset() { return RangesKt.coerceAtLeast(this.getEffectiveTunnelWidth() / 2.0 - 0.5, 0.0); }
    boolean isLookingAtBlock(BlockPos pos) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        return (hitResult instanceof BlockHitResult) && (RaycastUtil.INSTANCE.didHitBlock(hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null, pos));
    }

    static final boolean testTurnPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    static final boolean isSpotInsideBiomeForScan(Vec3 vec) {
        return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null);
    }

    int getFuelType() {
        return ((Number) fuelTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27])).intValue();
    }

    public static final WarpRoute getDEFAULT_RETURN_ROUTE() {
        return DEFAULT_RETURN_ROUTE;
    }

    public static final boolean isGreatExplorerEnabled() { return INSTANCE.getShowHud(); }
    boolean hasActiveRotationDelta() {
        return smoothedRotationDelta.getYaw() != 0.0F || smoothedRotationDelta.getPitch() != 0.0F;
    }

    public static boolean isPointInBiomeWithDefaults(PowderMacroFeature powderMacroFeature, Vec3 vec, double doubleVal, int idx, Object obj) { return PowderMacroSolver.isPointInBiomeWithDefaults(powderMacroFeature, vec, doubleVal, idx, obj); }
    public static final Unit onToggleKeyPressed(boolean flag) {
        if (flag) { MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null); }
        return Unit.INSTANCE;
    }

    public static final boolean isChestOpeningDisabled() {
        return !INSTANCE.getOpenChests();
    }

    boolean getAutoRefuel() { return (Boolean) autoRefuelDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]); }
    void beginOpeningChest(BlockPos pos) { PowderMacroSolver.beginOpeningChest(this, pos); }
    void recordExploredSector() { PowderMacroHelpers.recordExploredSector(this); }
    LivingEntity findNearbyThreatMob(Player player) { return PowderMacroHelpers.findNearbyThreatMob(this, player); }

    @Subscribe
    void onPre(HandleKeybindsEvent.Pre pre) { PowderMacroHelpers.onPre(this, pre); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code IlIllllIlIllIllIIlIlIlIllllIllIIIIIlllllIlIIlllIIIIllIllIlIlIIIl}
    */
    final native void handleMacroError(String str);

    static final String formatBlockedAheadLog(PowderTunnelScanner.TunnelProbe tunnelProbe, double doubleVal) {
        return tunnelProbe.getStopReason() + " along " + PowderMacroLogger.INSTANCE.resolveTextAlt(doubleVal) + " and no turn within 90\u00b0 is clear, carrying on until it is reached";
    }

    void applyPendingTurnAngle() { PowderMacroTasks.applyPendingTurnAngle(this); }
    public static final String formatAlreadyClickedChestLog(BlockPos pos) {
        return "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " already clicked, its locks are being picked, not clicking again";
    }

    public static void startEscapeWithDefaults(PowderMacroFeature powderMacroFeature, PowderTunnelScanner.MiningSpot miningSpot, Double doubleVal, boolean flag, int idx, Object obj) { PowderMacroSolver.startEscapeWithDefaults(powderMacroFeature, miningSpot, doubleVal, flag, idx, obj); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code llIIllIIlIIllIIIIllIIIIllllIlIIIIllIlIIIIlIIllIIlllIIIIIlIIIllIl}
    */
    final native void stopTunnelMining(boolean flag);

    public static final CharSequence formatKeyPairLabel(Pair pair) {
        return (CharSequence) pair.getFirst();
    }

    public static final void reclickLockedChest(BlockPos pos) { NebulaChatLogger.logText(INSTANCE.getMacroName(), "Chest at " + pos + " is still locked, clicking it again"); }
    void onEscapeSpotReached(PowderTunnelScanner.MiningSpot miningSpot) { PowderMacroSolver.onEscapeSpotReached(this, miningSpot); }
    void handleHazardAhead(PowderTunnelScanner.ForwardHazard forwardHazard) {
        NebulaChatLogger.logText(this.getMacroName(), forwardHazard + " ahead, looking for stone to turn into");
        stopTunnelMiningWithDefaults(this, false, 1, null);
    }

    public static final void onPlayerHurtPacket(ClientboundHurtAnimationPacket clientboundHurtAnimationPacket) { PowderMacroHelpers.onPlayerHurtPacket(clientboundHurtAnimationPacket); }
    Rotation sampleTunnelRotation(float floatVal) { return PowderMacroTasks.sampleTunnelRotation(this, floatVal); }
    double exponentialLerp(double start, double target, double timeConstant, double deltaTime) {
        return start + (target - start) * (1.0 - Math.exp(-deltaTime / timeConstant));
    }

    public static final String formatMovementDebugState(String str, boolean flag) { return PowderMacroSolver.formatMovementDebugState(str, flag); }

    @Override
    public void onFullPause() { this.resetTransientState(); }
    public static final boolean isBlockWithinTunnelLane(Vec3 vec, BlockPos pos) { return Math.abs(INSTANCE.computeLateralDistanceFromLane((double) pos.getX() + 0.5, (double) pos.getZ() + 0.5, vec)) <= INSTANCE.getEffectiveTunnelWidth() / 2.0 && !VISITED_TUNNEL_CELLS.containsKey(pos) && !PowderTunnelScanner.INSTANCE.isRefusedBlock(pos); }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() { PowderMacroHelpers.resetTransientState(this); }

    @Override
    public MacroTravelTask createReturnRoute() {
        return new PowderMacroFeature.CrystalHollowsTravelTask();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return OVERLAY_HUD;
    }

    void dumpBedrockDiagnostics() { PowderMacroSolver.dumpBedrockDiagnostics(this); }
    boolean isMiningOrDigging() {
        return this.getCurrentState() == PowderMacroFeature.PowderMacroState.MINING || this.getCurrentState() == PowderMacroFeature.PowderMacroState.DIGGING || this.getCurrentState() == PowderMacroFeature.PowderMacroState.ESCAPING;
    }

    void shiftAllCooldowns(long longVal) {
        CooldownTimer[] cooldownTimers = new CooldownTimer[] { ACTION_STEP_COOLDOWN, HEADING_ANCHOR_COOLDOWN, ELEVATION_DRIFT_COOLDOWN, HOTM_UPGRADE_COOLDOWN };
        for (CooldownTimer cooldownTimer : CollectionsKt.listOf(cooldownTimers)) { cooldownTimer.shiftMarkForward(longVal); }
    }

    boolean getJasperSwap() { return (Boolean) jasperSwapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]); }
    boolean isCrosshairOnSolidBlock() { return PowderMacroSolver.isCrosshairOnSolidBlock(this); }
    boolean isHoldingMiningTool() { return PowderMacroHelpers.isHoldingMiningTool(this); }
    public static final void resumeEscapeAfterReturn() {
        if (INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.RETURNING) {
            startEscapeWithDefaults(INSTANCE, INSTANCE.findNearestEscapeSpot(), null, false, 6, null);
        }
    }

    boolean isAttackPauseActive() {
        return !CooldownTimer.hasElapsedWithDefaults(ATTACK_PAUSE_COOLDOWN, false, 1, null);
    }

    void tickCombatEngagement() { PowderMacroSolver.tickCombatEngagement(this); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code lllIIIllIlIllIIIIIllllIlIllIlllIlllIlIlIlIlIlIllIlIlIIIIllIIllIl}
    */
    final native void startTunnelHeading(double headingYaw, int strafeDirection, boolean resetTimers, boolean preservePitch);

    void tickChestSearch() { PowderMacroTasks.tickChestSearch(this); }
    public static final boolean isFixedPitchMode() { return INSTANCE.getNuker(); }
    void updateTunnelMovement() { PowderMacroTasks.updateTunnelMovement(this); }
    boolean getAutoBuyFuel() { return (Boolean) autoBuyFuelDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[28]); }
    BlockPos findNearestReachableStand(BlockPos pos) { return PowderMacroTasks.findNearestReachableStand(this, pos); }
    Number getJasperSlot() { return (Number) jasperSlotDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]); }
    public static final void onChestAimReached(BlockPos pos) { PowderMacroHelpers.onChestAimReached(pos); }

    static final CharSequence formatBlockCoordShort(BlockPos pos) {
        return PowderMacroLogger.INSTANCE.resolveTextEntry(pos);
    }

    void releaseMiningControls(boolean flag) { PowderMacroSolver.releaseMiningControls(this, flag); }
    public static final boolean isSpotInsideBiomeForTurn(Vec3 vec) {
        return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null);
    }

    public static final Comparable distanceSqToBlockCenterKey(Vec3 vec, BlockPos pos) { return vec.distanceToSqr(WorldUtils.centerOf(pos)); }

    static final boolean isSpotInsideBiomeForEscape(Vec3 vec) {
        return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null);
    }


    boolean getLeaveMagmaFields() { return (Boolean) leaveMagmaFieldsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    PowderTunnelScanner.TunnelCandidate findBestTunnelTurn(BlockPos pos, Double doubleVal) { return PowderMacroHelpers.findBestTunnelTurn(this, pos, doubleVal); }
    public static final boolean isAbandonedChestExpired(long cutoffMs, Long expiresAtMs) {
        return expiresAtMs < cutoffMs;
    }

    MinMaxValue getStandDistance() { return (MinMaxValue) standDistanceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]); }
    public static final boolean isFixedPitchModeForPitch() { return INSTANCE.getNuker(); }
    public static final boolean isChestSettingHidden() {
        return !INSTANCE.getOpenChests();
    }

    public static final void onRefuelFinished() {
        if (INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.REFUELING) { INSTANCE.setMacroState(PowderMacroFeature.PowderMacroState.NONE); }
    }

    boolean getStrafe() { return (Boolean) strafeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]); }
    boolean isPlayerGroundedInTunnel() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player.onGround() && !MinecraftAccessor.getLevel().noCollision(player, player.getBoundingBox().move(0.0, -0.05, 0.0));
    }

    public static final boolean isHotmUpgradeHidden() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    void recordTurnHeading(double headingYaw, long nowMs, long ttlMs) {
        final kotlin.jvm.functions.Function1 expirationCheck = pair -> PowderMacroFeature.isRecentHeadingExpired(nowMs, (kotlin.Pair) pair);
        RECENT_TURN_HEADINGS.removeIf(((java.util.function.Predicate) arg -> PowderMacroFeature.testPendingBreakPredicate(expirationCheck, arg)));
        RECENT_TURN_HEADINGS.add(TuplesKt.to(headingYaw, nowMs + ttlMs));
    }

    boolean isStrafeMiningActive() { return this.getStrafe() && this.getShouldCrouch() && !this.getNuker(); }
    public static final boolean isEscapeSpotExpired(long cutoffMs, Long expiresAtMs) {
        return expiresAtMs < cutoffMs;
    }

    public static final HashSet getEXPLORED_SECTOR_KEYS() {
        return EXPLORED_SECTOR_KEYS;
    }

    BlockPos selectNextChestToOpen() { return PowderMacroHelpers.selectNextChestToOpen(this); }
    double computeMidPitchAngle() {
        return (this.getUpperPitch().doubleValue() + this.getLowerPitch().doubleValue()) / 2.0;
    }

    boolean getShowHud() { return (Boolean) showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    boolean hasMobLevelNametag(LivingEntity livingEntity) { return PowderMacroHelpers.hasMobLevelNametag(this, livingEntity); }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    @Override
    public void clearRuntimeState() { PowderMacroHelpers.clearRuntimeState(this); }
    boolean getShouldCrouch() { return (Boolean) shouldCrouchDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
    Number getDrillSlot() { return (Number) drillSlotDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    void aimAtChestPoint(BlockPos pos, Vec3 vec) { PowderMacroSolver.aimAtChestPoint(this, pos, vec); }
    void rotateToBlock(BlockPos pos, double doubleVal, Runnable task) {
        activeRotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos), new AimSettings(doubleVal, task), false, 4, null);
    }

    public static void startTunnelHeadingWithDefaults(PowderMacroFeature feature, double headingYaw, int strafeDirection, boolean resetTimers, boolean preservePitch, int defaultMask, Object marker) { PowderMacroSolver.startTunnelHeadingWithDefaults(feature, headingYaw, strafeDirection, resetTimers, preservePitch, defaultMask, marker); }
    public static final boolean isHotmPlanHidden() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    public static final boolean isSpotInsideBiomeForChest(Vec3 vec) {
        return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null);
    }

    WarpRoute createAreaReturnRoute(CrystalHollowsRegion crystalHollowsRegion) { return PowderMacroSolver.createAreaReturnRoute(this, crystalHollowsRegion); }
    public static final void finishCombatAndResume() { INSTANCE.exitCombatAndResume(); }
    void initializeTunnelDirection(Double doubleVal) { PowderMacroHelpers.initializeTunnelDirection(this, doubleVal); }
    public static final Rotation invokeSampleTunnelRotation(float floatVal) { return INSTANCE.sampleTunnelRotation(floatVal); }
    public static final HashMap getFAILED_ESCAPE_SPOTS() {
        return FAILED_ESCAPE_SPOTS;
    }

    public static final boolean testAbandonedPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    boolean getAutoHotmUpgrader() { return (Boolean) autoHotmUpgraderDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[29]); }
    public static final boolean isLockpickSettingHidden() {
        return !INSTANCE.getOpenChests();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code IIllIIIllllIIlIIIIIIIIlIllllIlIIllIIIIlIIIIIIlllIIIlIllIIllIllIl}
    */
    final native boolean shouldRefuelDrill();

    void onTrackedBlockChanged(BlockUpdateEvent.Changed changed) { PowderMacroHelpers.onTrackedBlockChanged(this, changed); }

    @Subscribe
    void onStart(ClientTickEvent.Start start) { PowderMacroSolver.onStart(this, start); }
    void abandonTreasureChest(String str, BlockPos pos) {
        NebulaChatLogger.logText(this.getMacroName(), "Chest at " + pos + " is a dead end (" + str + "), abandoning it");
        this.onChestInteractionStarted(pos);
    }

    public static final boolean isPitchSwayHidden() {
        return !INSTANCE.getNuker();
    }

    public final MacroStatsTracker.NamedEntry getCHESTS_STAT_COUNTER() {
        return CHESTS_STAT_COUNTER;
    }

    public static final boolean isPendingBreakExpired(long nowMs, Long recordedAtMs) {
        return recordedAtMs < nowMs - 2000L;
    }

    static final boolean isTurnHistoryExpired(long cutoffMs, Pair pair) {
        return ((Number) pair.getSecond()).longValue() < cutoffMs;
    }

    void setMacroState(PowderMacroFeature.PowderMacroState powderMacroState) { PowderMacroTasks.setMacroState(this, powderMacroState); }
    boolean isPointWithinTargetBiome(Vec3 vec, double margin) { return PowderMacroSolver.isPointWithinTargetBiome(this, vec, margin); }
    public static final String formatObstructionAimLog(BlockPos obstructionPos, BlockPos supportPos) {
        return "Aim at the obstruction " + PowderMacroLogger.INSTANCE.resolveVarGetY(obstructionPos) + " rests on " + PowderMacroLogger.INSTANCE.resolveTextEntry(supportPos) + ", mining that first";
    }

    Number getFuelThreshold() { return (Number) fuelThresholdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[26]); }
    double computeSwaySmoothing() {
        double value = Math.min(0.3, (this.getStandDistance().getMax() - this.getStandDistance().getMin()) / 4.0);
        return value > 0.0 ? Random.Default.nextDouble(-value, value) : 0.0;
    }

    public static final Unit onEscapeWalkFailed(PowderTunnelScanner.MiningSpot miningSpot, String str) { return PowderMacroHelpers.onEscapeWalkFailed(miningSpot, str); }
    public static final void onDigObstructionAimReached(BlockPos pos) { PowderMacroSolver.onDigObstructionAimReached(pos); }
    public static final void onChestClickedCallback(BlockPos pos) { INSTANCE.onChestInteractionStarted(pos); }

    @Override
    public KeybindSetting getToggleKeybind() {
        return togglePowderMacroSetting;
    }

    Pair computeSwayOscillation() {
        double value = (Math.PI * 2) / RangesKt.coerceAtLeast(this.getSweepTime().doubleValue(), 0.1);
        double effectiveMiningReach = this.getEffectiveMiningReach();
        return TuplesKt.to(RangesKt.coerceAtLeast(effectiveMiningReach * value, 120.0), RangesKt.coerceAtLeast(effectiveMiningReach * value * value * 0.5, 600.0));
    }

    public static final Unit onAreaWarpFailed(CrystalHollowsRegion crystalHollowsRegion) { return PowderMacroSolver.onAreaWarpFailed(crystalHollowsRegion); }
    void runReturnRoute(NamedSettingOption namedSettingOption, boolean flag, Function0 action) { PowderMacroSolver.runReturnRoute(this, namedSettingOption, flag, action); }
    void onChestInteractionStarted(BlockPos pos) { PowderMacroHelpers.onChestInteractionStarted(this, pos); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    void updateHeadingAnchor(Vec3 vec) {
        headingAnchorPos = vec;
        HEADING_ANCHOR_COOLDOWN.reset();
    }

    void tickWalkToChest(BlockPos pos) { PowderMacroTasks.tickWalkToChest(this, pos); }
    double computeRotationSpeed() { return PowderMacroSolver.computeRotationSpeed(this); }
    public static final boolean isYawSwayHidden() {
        return !INSTANCE.getNuker();
    }

    public static final boolean isCombatEngaged() {
        return isCombatEngaged;
    }

    void tickTunnelMining() { PowderMacroTasks.tickTunnelMining(this); }
    Number getNukerHeight() { return (Number) nukerHeightDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
    public static void incrementChestRetryWithDefaults(PowderMacroFeature powderMacroFeature, BlockPos pos, boolean flag, int idx, Object obj) { PowderMacroSolver.incrementChestRetryWithDefaults(powderMacroFeature, pos, flag, idx, obj); }
    int evaluateDirectionClearance(double doubleVal) { return PowderMacroHelpers.evaluateDirectionClearance(this, doubleVal); }
    boolean isChestBlockEligible(BlockPos pos) { return this.getMaxedGreatExplorer() || PowderChestGeometry.isWithinChestSightRangeDefault(PowderChestGeometry.INSTANCE, pos, null, 2, null); }
    long packSectorKey(BlockPos pos) { return BlockPos.asLong(Math.floorDiv(pos.getX(), 4), Math.floorDiv(pos.getY(), 8), Math.floorDiv(pos.getZ(), 4)); }
    boolean shouldUseSimpleTunnelAim() { return PowderMacroSolver.shouldUseSimpleTunnelAim(this); }
    boolean getNuker() { return (Boolean) nukerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    void beginEscapeToOpenStone() { PowderMacroTasks.beginEscapeToOpenStone(this); }

    @Subscribe
    void onReceive(ChatEvent.Receive receive) { PowderMacroSolver.onReceive(this, receive); }


    boolean isGreatExplorerChestMode() { return this.getJasperSwap() && HotbarSwapManager.INSTANCE.isState(); }
    boolean isRotationDeltaLarge() {
        return Math.hypot((double) smoothedRotationDelta.getYaw(), (double) smoothedRotationDelta.getPitch()) > 25.0;
    }

    PowderMacroFeature.PowderMacroState getCurrentState() { return this.readStateHolder(); }
    public static final boolean testPendingBreakPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final String formatChestDistanceLog(BlockPos pos, Double doubleVal) { return PowderMacroSolver.formatChestDistanceLog(pos, doubleVal); }
    boolean isHandlingMenuScreen() { return MinecraftAccessor.getInstance().gui.screen() != null && (this.getCurrentState() == PowderMacroFeature.PowderMacroState.MINING || this.getCurrentState() == PowderMacroFeature.PowderMacroState.DIGGING || this.getCurrentState() == PowderMacroFeature.PowderMacroState.ESCAPING) || this.getCurrentState() == PowderMacroFeature.PowderMacroState.MINING && RotationController.INSTANCE.isStateSecondary(); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    void resetMovementController() { KeyMovementController.applyKeyStatesDefault(MOVEMENT_CONTROLLER, null, null, null, null, null, this.getShouldCrouch(), null, 95, null); }
    boolean hasExcessActionCooldown() {
        return KotlinStdlib.durationCompare(ACTION_STEP_COOLDOWN.getRemainingDuration(), EXTENDED_HOLD_DURATION) > 0;
    }

    void exitCombatAndResume() { PowderMacroSolver.exitCombatAndResume(this); }

    static final String formatLookAheadLog(PowderTunnelScanner.TunnelProbe tunnelProbe) {
        return "Look-ahead " + tunnelProbe + ", travelling " + PowderMacroLogger.INSTANCE.resolveTextAlt(lookAheadHeadingYaw);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    boolean getChestRotation() { return (Boolean) chestRotationDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]); }


    Number getUpperPitch() { return (Number) upperPitchDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]); }

    @Subscribe
    void onChanged(BlockUpdateEvent.Changed changed) { PowderMacroHelpers.onChanged(this, changed); }
    public static final boolean isPitchRangeHidden() {
        return !INSTANCE.getNuker();
    }





    public static final String formatBlockedWalkChestLog(BlockPos pos) {
        return "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " in the walk with no room on either side, leaving it to the stuck check";
    }


    public static final void onCombatTargetLost() { INSTANCE.exitCombatAndResume(); }



    double computeLateralLaneOffset(float floatVal) { return PowderMacroSolver.computeLateralLaneOffset(this, floatVal); }


    String getCrosshairBlockLabel() { return PowderMacroHelpers.getCrosshairBlockLabel(this); }


    @Override
    public List getFeatureSettings() {
        return EVENT_SUBSCRIBERS;
    }

    void selectMiningToolSlot() { PowderMacroSolver.selectMiningToolSlot(this); }
    void startWalkToPoint(Vec3 vec, double doubleVal, PathfindingEngine.Settings settings) { PowderMacroSolver.startWalkToPoint(this, vec, doubleVal, settings); }
    public static final boolean isTunnelWidthHidden() { return INSTANCE.getNuker() || !INSTANCE.getShouldCrouch(); }
    Double distanceFromHeadingAnchor() { return PowderMacroSolver.distanceFromHeadingAnchor(this); }
    public static final void onChestLocksUnreachable(BlockPos pos) { INSTANCE.abandonTreasureChest("no reachable spot to see its locks from", pos); }
    void warpOutOfMagmaFields() {
        NebulaChatLogger.processText(this.getMacroName(), "Reached the Magma Fields, warping out");
        SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
    }

    public final String getStatusSubtitle() { return PowderMacroTasks.getStatusSubtitle(this); }
    Number getHotmMinUpgrades() { return (Number) hotmMinUpgradesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30]); }
    public static PowderTunnelScanner.TunnelCandidate findBestTurnWithDefaults(PowderMacroFeature powderMacroFeature, BlockPos pos, Double doubleVal, int idx, Object obj) { return PowderMacroSolver.findBestTurnWithDefaults(powderMacroFeature, pos, doubleVal, idx, obj); }
    public static void resetTunnelStateWithDefaults(PowderMacroFeature powderMacroFeature, boolean flag, int idx, Object obj) { PowderMacroSolver.resetTunnelStateWithDefaults(powderMacroFeature, flag, idx, obj); }
    void scanClearDirections() { PowderMacroHelpers.scanClearDirections(this); }
    void releaseAttackAndClearLock() { PowderMacroSolver.releaseAttackAndClearLock(this); }
    void capActionCooldown() {
        if (this.hasExcessActionCooldown()) { ACTION_STEP_COOLDOWN.rewindByDuration(EXTENDED_HOLD_DURATION); }
    }

    public PowderMacroFeature() {
        super("Powder Macro", PowderModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(PowderMacroFeature.class, "selectedArea", "getSelectedArea()I", 0), new PropertyReference1Impl(PowderMacroFeature.class, "drillSlot", "getDrillSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "boundaryMargin", "getBoundaryMargin()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "leaveMagmaFields", "getLeaveMagmaFields()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "nuker", "getNuker()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "nukerSpeed", "getNukerSpeed()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "nukerFov", "getNukerFov()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "nukerHeight", "getNukerHeight()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "shouldCrouch", "getShouldCrouch()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "strafe", "getStrafe()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "tunnelWidthSetting", "getTunnelWidthSetting()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "standDistance", "getStandDistance()Lzip/nebula/client/config/setting/MinMaxValue;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "sweepTime", "getSweepTime()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "pitchFollowsYaw", "getPitchFollowsYaw()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "upperPitch", "getUpperPitch()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "lowerPitch", "getLowerPitch()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "openChests", "getOpenChests()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "maxedGreatExplorer", "getMaxedGreatExplorer()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "chestReactionDelay", "getChestReactionDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "chestRotation", "getChestRotation()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "chestRotationMultiplier", "getChestRotationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "jasperSwap", "getJasperSwap()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "jasperSlot", "getJasperSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(PowderMacroFeature.class, "fuelType", "getFuelType()I", 0), new PropertyReference1Impl(PowderMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0), new PropertyReference1Impl(PowderMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Iterable entries = CrystalHollowsRegion.getEntries();
        List regionLabels = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item : entries) {
            CrystalHollowsRegion crystalHollowsRegion = (CrystalHollowsRegion) item;
            regionLabels.add(crystalHollowsRegion.getLabel());
        }
        selectedAreaDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Mining Area", "Quarter to mine. Used when starting in or returning through the Nucleus.", (String[]) regionLabels.toArray(new String[0]), null, null, 48, null);
        drillSlotDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1, "Drill Slot", null, 1, 8, 0, null, null, null, 452, null);
        weaponSlotDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 2, "Weapon Slot", null, 1, 8, 0, null, null, null, 452, null);
        boundaryMarginDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 6, "Edge Margin", "Turns around this many blocks before the edge of the mining area.", 2, 48, 0, null, null, null, 448, null);
        leaveMagmaFieldsDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Leave Magma Fields", "Warps to your island and travels back once the mining reaches the Magma Fields.", null, null, 24, null);
        showHudDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
        EVENT_SUBSCRIBERS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Powder Stats", null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isGreatExplorerEnabled), null, PowderMacroFeature.ComposeOverlaySlot.INSTANCE.getOverlayContent(), 10, null));
        nukerDelegate = SettingCategory.invokeWithDefaults(miningCategory, false, "Nuker (RISKY)", "Breaks the hardstone and ores around you without looking at them.", null, null, 24, null);
        nukerSpeedDelegate = SettingCategory.invokeWithDefaults(miningCategory, 20, "Nuker Speed", "Blocks per second.", 1, 20, 0, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isPitchRangeHidden), null, 320, null);
        nukerFovDelegate = SettingCategory.invokeWithDefaults(miningCategory, 360, "Nuker FOV", "Degrees around where you look, side to side.", 30, 360, 0, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isPitchSwayHidden), null, 320, null);
        nukerHeightDelegate = SettingCategory.invokeWithDefaults(miningCategory, 3, "Nuker Height", "Rows of blocks from the feet up.", 2, 5, 0, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isYawSwayHidden), null, 320, null);
        shouldCrouchDelegate = SettingCategory.invokeWithDefaults(miningCategory, true, "Crouch", null, null, null, 28, null);
        strafeDelegate = SettingCategory.invokeWithDefaults(miningCategory, false, "Strafe", "Strafe from side to side across the tunnel.", ((kotlin.jvm.functions.Function0) PowderMacroFeature::isTunnelWidthHidden), null, 16, null);
        tunnelWidthSettingDelegate = SettingCategory.invokeWithDefaults(miningCategory, 3, "Tunnel Width", null, 1, 7, 0, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isStrafeWidthHidden), null, 324, null);
        standDistanceDelegate = SettingCategory.invokeWithDefaultsAlt(miningCategory, 2.5, 3.5, "Face Distance", "How far to stand from the blocks being mined. Stops at the lower value, walks on past the higher one.", 1.0, 4.0, 1, null, null, 384, null);
        sweepTimeDelegate = SettingCategory.invokeWithDefaults(miningCategory, 1.0, "Sweep Time", "Seconds for one sweep from side to side and back, not counting the waits for the strafe.", 0.2, 3.0, 1, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isFixedPitchModeForPitch), null, 320, null);
        pitchFollowsYawDelegate = SettingCategory.invokeWithDefaults(miningCategory, true, "Pitch Follows Yaw", "Sweep along the bottom going right and along the top going left. Off, the head moves up and down on its own.", ((kotlin.jvm.functions.Function0) PowderMacroFeature::isSwayPeriodHidden), null, 16, null);
        upperPitchDelegate = SettingCategory.invokeWithDefaults(miningCategory, -18.0, "Top Pitch", "Highest the sweep looks. Negative is up.", -90.0, 90.0, 1, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isFixedPitchMode), null, 320, null);
        lowerPitchDelegate = SettingCategory.invokeWithDefaults(miningCategory, 20.0, "Bottom Pitch", "Lowest the sweep looks. Positive is down.", -90.0, 90.0, 1, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isSwaySmoothHidden), null, 320, null);
        openChestsDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, true, "Open Chests", "Opens the treasure chests that turn up.", null, null, 24, null);
        maxedGreatExplorerDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, false, "Maxed Great Explorer", null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isChestRadiusHidden), null, 20, null);
        chestReactionDelayDelegate = SettingCategory.invokeWithDefaultsAlt(treasureChestsCategory, 150, 350, "Reaction Delay", "Milliseconds before reacting to a new chest.", 0, 2000, 0, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isChestOpeningDisabled), null, 320, null);
        chestRotationDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, true, "Chest Rotation", "Turns to a chest to open it. Off, it is clicked without looking at it. Picking locks still turns to them.", ((kotlin.jvm.functions.Function0) PowderMacroFeature::isLockpickSettingHidden), null, 16, null);
        chestRotationMultiplierDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isChestSettingHidden), null, 324, null);
        jasperSwapDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, false, "Jasper Swap", "Open chests with your jasper drill.", ((kotlin.jvm.functions.Function0) PowderMacroFeature::isChestLockSettingHidden), null, 16, null);
        jasperSlotDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, 1, "Jasper Slot", null, 1, 8, 0, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isGreatExplorerSettingHidden), null, 324, null);
        autoRefuelDelegate = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Enable Auto Refuel", null, null, null, 28, null);
        fuelThresholdDelegate = SettingCategory.invokeWithDefaults(autoRefuelCategory, 50.0, "Fuel Threshold (%)", null, 1.0, 100.0, 0, null, null, null, 452, null);
        SettingCategory settingCategory = autoRefuelCategory;
        String[] strs = new String[] { "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel" };
        fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Fuel Type", null, strs, null, null, 52, null);
        autoBuyFuelDelegate = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Auto Buy from Bazaar", null, null, null, 28, null);
        autoHotmUpgraderDelegate = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);
        hotmMinUpgradesDelegate = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, ((kotlin.jvm.functions.Function0) PowderMacroFeature::isHotmUpgradeHidden), null, 352, null);
        HOTM_PLAN_SETTING = SettingCategory.invokeWithDefaultsAlt(autoHotmUpgraderCategory, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", ((kotlin.jvm.functions.Function0) PowderMacroFeature::isHotmPlanHidden), null, 16, null);
        PowderMacroFeature.PowderMacroState[] powderMacroStates = new PowderMacroFeature.PowderMacroState[] { PowderMacroFeature.PowderMacroState.NONE, PowderMacroFeature.PowderMacroState.MINING, PowderMacroFeature.PowderMacroState.DIGGING, PowderMacroFeature.PowderMacroState.ESCAPING };
        SOLID_MINABLE_BLOCKS = SetsKt.setOf(powderMacroStates);
        ACTION_BASE_DELAY = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);
        CHEST_REACH_RADIUS = 5.5;
        STEP_COOLDOWN_DURATION = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
        TURN_COOLDOWN_DURATION = DurationKt.toDuration(400, DurationUnit.MILLISECONDS);
        STRAFE_COOLDOWN_DURATION = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);
        CHEST_OPEN_TIMEOUT = DurationKt.toDuration(2.5, DurationUnit.SECONDS);
        STUCK_RECOVERY_TIMEOUT = DurationKt.toDuration(2.5, DurationUnit.SECONDS);
        MOB_NAMETAG_REGEX = new Regex("\\[Lv\\d+] [A-Za-z ]+");
        POST_ACTION_HOLD_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
        MACRO_STATE_HOLDER = ComposeStateUtils.mutableStateOf(PowderMacroFeature.PowderMacroState.NONE);
        MOVEMENT_CONTROLLER = new KeyMovementController();
        TICK_JITTER_COOLDOWN = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);
        ACTION_STEP_COOLDOWN = new CooldownTimer(ACTION_BASE_DELAY);
        lastRotationUpdateNs = Long.MIN_VALUE;
        tunnelCeilingPitch = 4.5;
        tunnelFloorPitch = 4.5;
        swaySpeedFactor = 1.0;
        smoothedRotationDelta = new Rotation(0.0F, 0.0F);
        targetRotationDelta = new Rotation(0.0F, 0.0F);
        HEADING_ANCHOR_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
        ATTACK_PAUSE_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
        TURN_CHECK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
        tunnelOriginPos = Vec3.ZERO;
        minTunnelClearance = 2.5;
        maxTunnelClearance = 3.5;
        DIRECTION_SWITCH_COOLDOWN = new CooldownTimer(TURN_COOLDOWN_DURATION);
        forwardSpeedScale = 1.0;
        strafeSpeedScale = 1.0;
        rotationGainScale = 1.0;
        STRAFE_RECHECK_COOLDOWN = new CooldownTimer(STRAFE_COOLDOWN_DURATION);
        BLOCK_PROGRESS_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
        VISITED_TUNNEL_CELLS = new HashMap();
        RECENT_TURN_HEADINGS = new ArrayList();
        FAILED_ESCAPE_SPOTS = new HashMap();
        STUCK_CHECK_COOLDOWN = new CooldownTimer(STUCK_RECOVERY_TIMEOUT);
        OBSTACLE_RECOVERY_COOLDOWN = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
        WALL_SCAN_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
        EXPLORED_SECTOR_KEYS = new HashSet();
        ELEVATION_DRIFT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
        DISCOVERED_CHESTS_CACHE = Caffeine.newBuilder().expireAfterWrite(1L, TimeUnit.MINUTES).build();
        COMPLETED_CHESTS_CACHE = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build();
        RECENT_CHEST_LOCKS_CACHE = Caffeine.newBuilder().expireAfterWrite(1L, TimeUnit.SECONDS).build();
        CHEST_APPROACH_COOLDOWN = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));
        CHEST_CLICK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(750, DurationUnit.MILLISECONDS));
        LOCK_AIM_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1200, DurationUnit.MILLISECONDS));
        ABANDONED_CHEST_TIMES = new HashMap();
        CHEST_DISCOVERY_TIMES = new HashMap();
        CHEST_RETRY_COUNTS = new HashMap();
        OBSTRUCTION_CLEAR_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
        CHEST_RETARGET_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
        LOCKPICK_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(15, DurationUnit.SECONDS));
        COMBAT_HANDLER = new MeleeCombatStrategy(null, 1, null);
        COMBAT_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(20, DurationUnit.SECONDS));
        BIOME_RECHECK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
        needsInitialHeading = true;
        HOTM_UPGRADE_COOLDOWN = new CooldownTimer(DurationKt.toDuration(45, DurationUnit.SECONDS));
        REFUEL_CHECK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
        ROTATION_SAMPLER = ((RotationSampler) PowderMacroFeature::invokeSampleTunnelRotation);
        EXTENDED_HOLD_DURATION = KotlinStdlib.durationPlus(POST_ACTION_HOLD_DURATION, DurationKt.toDuration(3000L, DurationUnit.MILLISECONDS));
        PENDING_BREAK_BLOCKS = new HashMap();
        RECENT_PARTICLE_HITS = new HashMap();
        DEFAULT_RETURN_ROUTE = new WarpRoute("Powder Return (Crystal Hollows)", "ch", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS, CollectionsKt.emptyList());
    }

    public static final Unit onHotmUpgradeComplete() {
        if (INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.UPGRADING_HOTM) { INSTANCE.setMacroState(PowderMacroFeature.PowderMacroState.NONE); }
        return Unit.INSTANCE;
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xf97230}
     * JNI Export: {@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa}
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     */
    private static native void $obliqa();

    static final double scoreCandidateHeading(double doubleVal) {
        return 2.0 * (double) INSTANCE.evaluateDirectionClearance(doubleVal);
    }

    Rotation advanceSwayRotation(Rotation rotation) { return PowderMacroSolver.advanceSwayRotation(this, rotation); }
    void checkWorldCacheSync() { PowderMacroSolver.checkWorldCacheSync(this); }
    MinMaxValue getChestReactionDelay() { return (MinMaxValue) chestReactionDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]); }
    boolean getPitchFollowsYaw() { return (Boolean) pitchFollowsYawDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]); }
    void resetElevationBaseline() { PowderMacroSolver.resetElevationBaseline(this); }
    boolean isChestReachableFromEye(BlockPos pos, Vec3 vec) { return PowderMacroHelpers.isChestReachableFromEye(this, pos, vec); }
    Number getNukerSpeed() { return (Number) nukerSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
    public static final boolean isChestRadiusHidden() {
        return !INSTANCE.getOpenChests();
    }

    public static final void setIsCombatEngaged(boolean flag) {
        isCombatEngaged = flag;
    }

    public static final void runIfReturning(Function0 action) {
        if (INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.RETURNING) { action.invoke(); }
    }

    BlockHitResult raycastTargetedBlock() { return PowderMacroTasks.raycastTargetedBlock(this); }
    public static final boolean isStrafeWidthHidden() { return INSTANCE.getNuker() || !INSTANCE.getShouldCrouch() || !INSTANCE.getStrafe(); }
    PowderTunnelScanner.MiningSpot findNearestEscapeSpot() {
        return PowderTunnelScanner.INSTANCE.findNearestMiningSpot(MinecraftAccessor.getPlayer().blockPosition(), ((kotlin.jvm.functions.Function1) (_a0) -> PowderMacroFeature.invokeIsEscapeSpotValid((PowderMacroFeature) (this), ((BlockPos) _a0))), ((kotlin.jvm.functions.Function1) vec -> PowderMacroFeature.isSpotInsideBiomeForTurn((Vec3) vec)));
    }

    static final boolean isSpotInsideBiomeForWalk(Vec3 vec) {
        return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null);
    }

    void incrementChestRetry(BlockPos pos, boolean flag) { PowderMacroHelpers.incrementChestRetry(this, pos, flag); }
    boolean isChestOpenTimedOut() {
        return this.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING && System.currentTimeMillis() - chestOpenStartTimeMs < 50L;
    }

    static final boolean isSpotInsideBiomeForDig(Vec3 vec) {
        return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null);
    }

    double computeHalfPitchSpan() {
        return (this.getLowerPitch().doubleValue() - this.getUpperPitch().doubleValue()) / 2.0;
    }

    Number getLowerPitch() { return (Number) lowerPitchDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]); }
    void interactWithBlockHit(BlockHitResult blockHitResult) { PowderMacroHelpers.interactWithBlockHit(this, blockHitResult); }
    public static final boolean testEscapePredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    BlockPos getCrosshairBlockPos() { return PowderMacroHelpers.getCrosshairBlockPos(this); }
    boolean isPendingTurnReady() { return PowderMacroHelpers.isPendingTurnReady(this); }
    public static final Comparable chestSightPriorityKey(Vec3 vec, BlockPos pos) {
        return !PowderTunnelScanner.INSTANCE.isBlockInForwardCorridor(pos, vec);
    }

    boolean shouldReverseStrafe(double doubleVal, long longVal) { return PowderMacroSolver.shouldReverseStrafe(this, doubleVal, longVal); }
    double computeSignedStrafeEdge() { return this.computeMaxStrafeAmplitude() * Math.signum(Math.cos(swayPhaseRadians)); }
    void clearPlannedTurn() {
        plannedTurnTargetPos = null;
        hasQueuedTurn = false;
    }

    @Subscribe
    void onPost(HandleKeybindsEvent.Post post) { PowderMacroHelpers.onPost(this, post); }
    Double evaluateChestApproachHeading(BlockPos chestPos, Vec3 playerPos, double maxRange) { return PowderMacroTasks.evaluateChestApproachHeading(this, chestPos, playerPos, maxRange); }
    public static double computeLateralOffsetWithDefaults(PowderMacroFeature powderMacroFeature, float floatVal, int idx, Object obj) { return PowderMacroSolver.computeLateralOffsetWithDefaults(powderMacroFeature, floatVal, idx, obj); }
    Number getSweepTime() { return (Number) sweepTimeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    Number getNukerFov() { return (Number) nukerFovDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
    public static final Unit onWalkToChestFailed(BlockPos pos, String str) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to reach treasure chest, giving it up");
        INSTANCE.onChestInteractionStarted(pos);
        return Unit.INSTANCE;
    }

    boolean getOpenChests() { return (Boolean) openChestsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]); }
    void selectCombatWeaponSlot() { PowderMacroSolver.selectCombatWeaponSlot(this); }
    void updateRotationSamplerRegistration() { PowderMacroHelpers.updateRotationSamplerRegistration(this); }
    public static final boolean isDiscoveryTimeExpired(long cutoffMs, Long discoveredAtMs) {
        return discoveredAtMs < cutoffMs;
    }

    public static final WarpRoute invokeCreateAreaReturnRoute(PowderMacroFeature powderMacroFeature, CrystalHollowsRegion crystalHollowsRegion) { return powderMacroFeature.createAreaReturnRoute(crystalHollowsRegion); }
    public static final void onLockAimReached(BlockPos pos) { PowderMacroHelpers.onLockAimReached(pos); }
    public static final void onCombatMobKilled() { INSTANCE.exitCombatAndResume(); }
    String formatPressedKeys() { return PowderMacroHelpers.formatPressedKeys(this); }
    void tryStartPendingLockpick() { PowderMacroHelpers.tryStartPendingLockpick(this); }
    public static final boolean testDiscoveryPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static void rotateToBlockWithDefaults(PowderMacroFeature powderMacroFeature, BlockPos pos, double doubleVal, Runnable task, int idx, Object obj) { PowderMacroSolver.rotateToBlockWithDefaults(powderMacroFeature, pos, doubleVal, task, idx, obj); }
    Number getBoundaryMargin() { return (Number) boundaryMarginDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    public static final boolean isRecentHeadingExpired(long longVal, Pair pair) {
        return ((Number) pair.getSecond()).longValue() < longVal;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code lIIIlIlllIIIIllIlIIIlIlIIIllllIllIlIIIlllllIllIlIlllIlIlIIIlllll}
    */
    final native void tickPowderMacro();

    public static final boolean isVisitedTunnelCell(BlockPos pos) { return VISITED_TUNNEL_CELLS.containsKey(pos); }
    Double findTurnAngleAroundObstacle(Vec3 vec) { return PowderMacroTasks.findTurnAngleAroundObstacle(this, vec); }
    Number getWeaponSlot() { return (Number) weaponSlotDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    void tickChestOpening() { PowderMacroSolver.tickChestOpening(this); }
    boolean getMaxedGreatExplorer() { return (Boolean) maxedGreatExplorerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]); }
    public static final String formatStepDownAheadLog() {
        return "Step down ahead along " + PowderMacroLogger.INSTANCE.resolveTextAlt(tunnelHeadingYaw);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf97230} ({@code Java_zip_nebula_client_IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIIlllIIIlIIIlIlIIIIIlIIllIlIlIlIlIlIIIIlIllllIlIIIIIIlIllI}
     * @jniSymbol {@code lIIllIIllIlIIlIIlIlIlIIIIIllIIlIIIllIlIlllIIlIIlIlIIIllIIlllllII}
    */
    final native boolean isSafeToMine();

    static final boolean isSpotInsideBiomeForPath(Vec3 vec) {
        return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null);
    }

    void handleGreatExplorerChest(BlockPos pos) { PowderMacroHelpers.handleGreatExplorerChest(this, pos); }
    public static final boolean isGreatExplorerSettingHidden() {
        return !INSTANCE.getOpenChests() || !INSTANCE.getJasperSwap();
    }

    double computeLateralDistanceFromLane(double blockX, double blockZ, Vec3 laneDirection) {
        return (blockX - tunnelOriginPos.x) * -laneDirection.z + (blockZ - tunnelOriginPos.z) * laneDirection.x;
    }

    void registerDiscoveredChest(BlockPos pos, String str) { PowderMacroHelpers.registerDiscoveredChest(this, pos, str); }
    boolean shouldEscapeMagmaFields() { return this.getLeaveMagmaFields() && Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Magma Fields") && SOLID_MINABLE_BLOCKS.contains(this.getCurrentState()); }
    Number getTunnelWidthSetting() { return (Number) tunnelWidthSettingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    void setAttackKeyHeld(boolean flag) { PowderMacroSolver.setAttackKeyHeld(this, flag); }
    public static final void setLockedChestBlockPos(BlockPos pos) {
        lockedChestBlockPos = pos;
    }

    public static void stopTunnelMiningWithDefaults(PowderMacroFeature powderMacroFeature, boolean flag, int idx, Object obj) { PowderMacroSolver.stopTunnelMiningWithDefaults(powderMacroFeature, flag, idx, obj); }
    void clearChestObstruction(BlockPos pos, Vec3 vec) { PowderMacroHelpers.clearChestObstruction(this, pos, vec); }
    Double findFallbackHeadingYaw() { return PowderMacroTasks.findFallbackHeadingYaw(this); }
    void resetAttackPauseCooldown() { ATTACK_PAUSE_COOLDOWN.reset(); }
    void processCandidateBlocks(List primaryBlocks, List secondaryBlocks, boolean prioritizeAhead, Vec3 playerPos, long nowMs) { PowderMacroTasks.processCandidateBlocks(this, primaryBlocks, secondaryBlocks, prioritizeAhead, playerPos, nowMs); }
    BlockHitResult raycastChestBlock(BlockPos pos, Vec3 vec, boolean flag) { return PowderMacroHelpers.raycastChestBlock(this, pos, vec, flag); }
    boolean checkBlockStillMinable(BlockPos pos) { return PowderMacroHelpers.checkBlockStillMinable(this, pos); }
    public static final void onCombatTimedOut() { INSTANCE.exitCombatAndResume(); }
    void navigateToEscapeSpot(PowderTunnelScanner.MiningSpot miningSpot, Double doubleVal, boolean flag) { PowderMacroHelpers.navigateToEscapeSpot(this, miningSpot, doubleVal, flag); }
    public static final CharSequence formatChestPosShort(BlockPos pos) {
        return PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
    }

    public static final boolean isSwayPeriodHidden() { return INSTANCE.getNuker(); }
    public static final boolean invokeIsEscapeSpotValid(PowderMacroFeature powderMacroFeature, BlockPos pos) { return powderMacroFeature.isEscapeSpotAvailable(pos); }
    public static final boolean isSwaySmoothHidden() { return INSTANCE.getNuker(); }
    public static final int getSelectedToolSlot(PowderMacroFeature powderMacroFeature) { return powderMacroFeature.getSelectedArea(); }
    void pruneChestCaches() { PowderMacroHelpers.pruneChestCaches(this); }
    public static Rotation computeTunnelAnglesWithDefaults(PowderMacroFeature feature, double yaw, double pitchOffset, int defaultMask, Object marker) { return PowderMacroSolver.computeTunnelAnglesWithDefaults(feature, yaw, pitchOffset, defaultMask, marker); }
    double getEffectiveTunnelWidth() {
        return this.isStrafeMiningActive() ? this.getTunnelWidthSetting().doubleValue() : 3.0;
    }

    void checkLockpickTimeout() { PowderMacroHelpers.checkLockpickTimeout(this); }
    void stopAllMovementAndMining() {
        this.resetMovementController();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
    }

    double getEffectiveMiningReach() {
        double value = RangesKt.coerceAtLeast(measuredMiningReach != null ? measuredMiningReach : 4.5, 1.0);
        return Math.min(70.0, Math.toDegrees(Math.atan(this.getEffectiveTunnelWidth() / 2.0 / value)));
    }

    void updateStateHolder(PowderMacroFeature.PowderMacroState powderMacroState) {
        MutableState state = MACRO_STATE_HOLDER;
        state.setValue(powderMacroState);
    }

    Rotation computeTunnelAngles(double yaw, double pitchOffset) { return PowderMacroHelpers.computeTunnelAngles(this, yaw, pitchOffset); }
    public static final boolean isChestLockSettingHidden() {
        return !INSTANCE.getOpenChests();
    }

    void walkToEscapeSpot(PowderTunnelScanner.MiningSpot miningSpot) {
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) { this.startWalkToPoint(WorldUtils.bottomCenterOf(miningSpot.getFeet()), 5.0, new PathfindingEngine.Settings(((Runnable) () -> PowderMacroFeature.onEscapeWalkCompleted(miningSpot)), ((kotlin.jvm.functions.Function1) str -> PowderMacroFeature.onEscapeWalkFailed(miningSpot, (java.lang.String) str)))); }
    }

    int getSelectedArea() {
        return ((Number) selectedAreaDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    @Subscribe
    void onReceiveAlt(PacketEvent.Receive receive) { PowderMacroSolver.onReceiveAlt(this, receive); }
    public static final void onWalkToChestReached(BlockPos pos) { PowderMacroHelpers.onWalkToChestReached(pos); }
    PowderMacroFeature.PowderMacroState readStateHolder() {
        State state = MACRO_STATE_HOLDER;
        return (PowderMacroFeature.PowderMacroState) state.getValue();
    }

    void cancelActiveRotation() {
        if (activeRotationHandle != null) { activeRotationHandle.processTarget(); }
        activeRotationHandle = null;
        lockedChestBlockPos = null;
    }

    void resetTunnelMiningState(boolean flag) { PowderMacroHelpers.resetTunnelMiningState(this, flag); }
    void checkStalledMiningProgress() { PowderMacroHelpers.checkStalledMiningProgress(this); }
    public static final CharSequence formatObstaclePosShort(BlockPos pos) {
        return PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
    }

    boolean isEscapeSpotAvailable(BlockPos pos) { return PowderMacroHelpers.isEscapeSpotAvailable(this, pos); }
    public static final boolean testHistoryPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }


    Number getChestRotationMultiplier() { return (Number) chestRotationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]); }
    boolean shouldAimAtLockParticle(BlockPos pos, List list) { return PowderMacroTasks.shouldAimAtLockParticle(this, pos, list); }
    boolean tryStartHotmUpgrade() { return PowderMacroHelpers.tryStartHotmUpgrade(this); }
    public static final void onEscapeWalkCompleted(PowderTunnelScanner.MiningSpot miningSpot) { PowderMacroSolver.onEscapeWalkCompleted(miningSpot); }
    boolean isBlockWithinMiningBand(BlockPos pos, Vec3 vec) { return PowderMacroHelpers.isBlockWithinMiningBand(this, pos, vec); }
    String formatPercent(double doubleVal) {
        return MathKt.roundToInt(doubleVal * (double) 100) + "%";
    }

    double computeMaxStrafeAmplitude() { return RangesKt.coerceAtLeast(this.getEffectiveTunnelWidth() / 2.0 - 0.8, 0.0); }
    void clearAttackPauseCooldown() { ATTACK_PAUSE_COOLDOWN.rewindByDuration(KotlinStdlib.durationZero()); }

    static final CharSequence formatHeadingPair(Pair pair) {
        return PowderMacroLogger.INSTANCE.resolveTextAlt(((Number) pair.getFirst()).doubleValue());
    }

    public static final class BlockEntityPredicate implements Function1 {

        public static final PowderMacroFeature.BlockEntityPredicate INSTANCE = new PowderMacroFeature.BlockEntityPredicate();

        public final Boolean isLivingEntity(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) { return this.isLivingEntity(obj); }
    }

    public static final class WorldChangeResetListener {

        public static final PowderMacroFeature.WorldChangeResetListener INSTANCE;



        static {
            INSTANCE = new PowderMacroFeature.WorldChangeResetListener();
        }


        @Subscribe
        private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
            PowderMacroFeature.getEXPLORED_SECTOR_KEYS().clear();
            PowderMacroFeature.getFAILED_ESCAPE_SPOTS().clear();
            PowderTunnelScanner.INSTANCE.clearRefusedCells();
        }
    }


    public static final class CrystalHollowsTravelTask implements MacroTravelTask {

        public boolean cancelled;

        @Override
        public void start(Function0 action, Function1 callback) {
            if (PowderMacroFeature.isCombatEngaged()) {
                NebulaChatLogger.processText(PowderMacroFeature.INSTANCE.getMacroName(), "Travelling with /warp ch");
                this.executeTravelRoute(PowderMacroFeature.getDEFAULT_RETURN_ROUTE(), action, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.CrystalHollowsTravelTask.onNucleusWarpFailed(callback)));
            } else {
                CrystalHollowsRegion crystalHollowsRegion = (CrystalHollowsRegion) CrystalHollowsRegion.getEntries().get(PowderMacroFeature.getSelectedToolSlot(PowderMacroFeature.INSTANCE));
                NebulaChatLogger.processText(PowderMacroFeature.INSTANCE.getMacroName(), "Travelling to " + crystalHollowsRegion + " through the Nucleus");
                ClientEventBus.processPayloadPrimary(this);
                this.executeTravelRoute(PowderMacroFeature.invokeCreateAreaReturnRoute(PowderMacroFeature.INSTANCE, crystalHollowsRegion), action, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.CrystalHollowsTravelTask.onNucleusRouteFailed(this, action, callback)));
            }
        }

        private void executeTravelRoute(NamedSettingOption routeOption, Function0 onSuccess, Function0 onFailure) {
            RouteExecutor.INSTANCE.processTarget();
            Runnable successRunnable = () -> PowderMacroFeature.CrystalHollowsTravelTask.onTravelSuccess(this, onSuccess);
            Runnable failureRunnable = () -> PowderMacroFeature.CrystalHollowsTravelTask.scheduleUnregisterAndInvoke(onFailure, this);
            RouteExecutor.INSTANCE.processTarget(routeOption, new RouteExecutor.RouteExecutorSettings(false, true, successRunnable, failureRunnable));
        }

        @Override
        public void cancel() {
            this.cancelled = true;
            ClientEventBus.processPayload(this);
            RouteExecutor.INSTANCE.stopTask();
        }

        @Subscribe
        private void onReceive(ChatEvent.Receive receive) {
            if (StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString().startsWith("You haven't unlocked this fast travel destination")) { PowderMacroFeature.setIsCombatEngaged(true); }
        }

        public static final Unit onNucleusWarpFailed(Function1 callback) {
            callback.invoke("Failed to warp to the Crystal Hollows");
            return Unit.INSTANCE;
        }

        public static final Unit onDirectWarpFailed(Function1 callback) {
            callback.invoke("Failed to warp to the Crystal Hollows");
            return Unit.INSTANCE;
        }

        public static final Unit onAreaRouteStart(PowderMacroFeature.CrystalHollowsTravelTask crystalHollowsTravelTask, Function0 action, Function1 callback) {
            if (!crystalHollowsTravelTask.cancelled) { crystalHollowsTravelTask.executeTravelRoute(PowderMacroFeature.getDEFAULT_RETURN_ROUTE(), action, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.CrystalHollowsTravelTask.onDirectWarpFailed(callback))); }
            return Unit.INSTANCE;
        }

        public static final Unit onNucleusRouteFailed(PowderMacroFeature.CrystalHollowsTravelTask crystalHollowsTravelTask, Function0 action, Function1 callback) {
            NebulaChatLogger.processTextPrimary(PowderMacroFeature.INSTANCE.getMacroName(), "Nucleus travel failed, using /warp ch instead");
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.CrystalHollowsTravelTask.onAreaRouteStart(crystalHollowsTravelTask, action, callback)));
            return Unit.INSTANCE;
        }

        public static final void onTravelSuccess(PowderMacroFeature.CrystalHollowsTravelTask crystalHollowsTravelTask, Function0 action) {
            ClientEventBus.processPayload(crystalHollowsTravelTask);
            action.invoke();
        }

        public static final Unit unregisterTravelListener(PowderMacroFeature.CrystalHollowsTravelTask crystalHollowsTravelTask) {
            ClientEventBus.processPayload(crystalHollowsTravelTask);
            return Unit.INSTANCE;
        }

        public static final void scheduleUnregisterAndInvoke(Function0 action, PowderMacroFeature.CrystalHollowsTravelTask crystalHollowsTravelTask) {
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.CrystalHollowsTravelTask.unregisterTravelListener(crystalHollowsTravelTask)));
            action.invoke();
        }
    }

    public static enum PowderMacroState {

        NONE,
        MINING,
        DIGGING,
        ESCAPING,
        OPENING,
        KILLING,
        RETURNING,
        REFUELING,
        UPGRADING_HOTM;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class NearbyMobRadiusPredicate implements Function1 {

        public final Vec3 center;

        public final double maxDistance;

        public NearbyMobRadiusPredicate(Vec3 center, double maxDistance) {
            this.center = center;
            this.maxDistance = maxDistance;
        }

        public final Boolean isWithinRadius(Entity entity) {
            return entity.position().distanceTo(this.center) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) { return this.isWithinRadius((Entity) obj); }
    }



   public final static class ComposeOverlaySlot {
      public static final PowderMacroFeature.ComposeOverlaySlot INSTANCE = new PowderMacroFeature.ComposeOverlaySlot();
      public static Function2 overlayContent = ComposableLambdaKt.composableLambdaInstance(1318119953, false, ((kotlin.jvm.functions.Function2) (composer, number) -> PowderMacroFeature.ComposeOverlaySlot.renderOverlay((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderOverlay(Composer composer, int changed) {
         if (composer.shouldExecute((changed & 3) != 2, changed & 1)) { PowderMacroHudCard.renderPowderMacroCard(composer, 0); } else { composer.skipToGroupEnd(); }

         return Unit.INSTANCE;
      }

      public final Function2 getOverlayContent() {
         return overlayContent;
      }
   }
}
