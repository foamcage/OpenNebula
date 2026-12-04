package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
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
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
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
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.combat.weapons.EntityCombatTarget;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.powder.PowderChestGeometry;
import zip.nebula.client.feature.mining.powder.PowderMacroController;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.mining.powder.PowderTunnelScanner;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.mining.PowderModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.PowderMacroHudCard;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.human.RotationSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class PowderMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final PowderMacroFeature INSTANCE = new PowderMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(PowderMacroFeature.class, "selectedArea", "getSelectedArea()I", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "drillSlot", "getDrillSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "boundaryMargin", "getBoundaryMargin()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "leaveMagmaFields", "getLeaveMagmaFields()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "nuker", "getNuker()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "nukerSpeed", "getNukerSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "nukerFov", "getNukerFov()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "nukerHeight", "getNukerHeight()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "shouldCrouch", "getShouldCrouch()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "strafe", "getStrafe()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "tunnelWidthSetting", "getTunnelWidthSetting()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "standDistance", "getStandDistance()Lzip/nebula/client/config/setting/MinMaxValue;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "sweepTime", "getSweepTime()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "pitchFollowsYaw", "getPitchFollowsYaw()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "upperPitch", "getUpperPitch()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "lowerPitch", "getLowerPitch()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "openChests", "getOpenChests()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "maxedGreatExplorer", "getMaxedGreatExplorer()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "chestReactionDelay", "getChestReactionDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "chestRotation", "getChestRotation()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "chestRotationMultiplier", "getChestRotationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "jasperSwap", "getJasperSwap()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "jasperSlot", "getJasperSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "fuelType", "getFuelType()I", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0),
        new PropertyReference1Impl(PowderMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final MacroStatsTracker.NamedEntry CHESTS_STAT_COUNTER = INSTANCE.getSessionStats().getText("Chests");
    public static final AreaRequirement OVERLAY_HUD = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS);
    public static final SettingCategory miningCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Mining", null, 2, null);
    public static final SettingCategory treasureChestsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Treasure Chests", null, 2, null);
    public static final SettingCategory autoRefuelCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Refuel", null, 2, null);
    public static final SettingCategory autoHotmUpgraderCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto HOTM Upgrader", null, 2, null);
    public static final KeybindSetting togglePowderMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Powder Macro", null, (Function1) boolVal -> PowderMacroFeature.onToggleKeyPressed(((Boolean) boolVal).booleanValue()), null, null, 52, null);

    public static final DropdownSetting selectedAreaDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Mining Area", "Quarter to mine. Used when starting in or returning through the Nucleus.", PowderMacroController.collectRegionLabels(), null, null, 48, null);
    public static final SliderSetting drillSlotDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1, "Drill Slot", null, 1, 8, 0, null, null, null, 452, null);
    public static final SliderSetting weaponSlotDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 2, "Weapon Slot", null, 1, 8, 0, null, null, null, 452, null);
    public static final SliderSetting boundaryMarginDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 6, "Edge Margin", "Turns around this many blocks before the edge of the mining area.", 2, 48, 0, null, null, null, 448, null);
    public static final ToggleSetting leaveMagmaFieldsDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Leave Magma Fields", "Warps to your island and travels back once the mining reaches the Magma Fields.", null, null, 24, null);
    public static final ToggleSetting showHudDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
    public static final List EVENT_SUBSCRIBERS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Powder Stats", null, () -> INSTANCE.getShowHud(), null, ComposeOverlaySlot.INSTANCE.getOverlayContent(), 10, null));
    public static final ToggleSetting nukerDelegate = SettingCategory.invokeWithDefaults(miningCategory, false, "Nuker (RISKY)", "Breaks the hardstone and ores around you without looking at them.", null, null, 24, null);
    public static final SliderSetting nukerSpeedDelegate = SettingCategory.invokeWithDefaults(miningCategory, 20, "Nuker Speed", "Blocks per second.", 1, 20, 0, null, () -> !INSTANCE.getNuker(), null, 320, null);
    public static final SliderSetting nukerFovDelegate = SettingCategory.invokeWithDefaults(miningCategory, 360, "Nuker FOV", "Degrees around where you look, side to side.", 30, 360, 0, null, () -> !INSTANCE.getNuker(), null, 320, null);
    public static final SliderSetting nukerHeightDelegate = SettingCategory.invokeWithDefaults(miningCategory, 3, "Nuker Height", "Rows of blocks from the feet up.", 2, 5, 0, null, () -> !INSTANCE.getNuker(), null, 320, null);
    public static final ToggleSetting shouldCrouchDelegate = SettingCategory.invokeWithDefaults(miningCategory, true, "Crouch", null, null, null, 28, null);
    public static final ToggleSetting strafeDelegate = SettingCategory.invokeWithDefaults(miningCategory, false, "Strafe", "Strafe from side to side across the tunnel.", () -> INSTANCE.getNuker() || !INSTANCE.getShouldCrouch(), null, 16, null);
    public static final SliderSetting tunnelWidthSettingDelegate = SettingCategory.invokeWithDefaults(miningCategory, 3, "Tunnel Width", null, 1, 7, 0, null, () -> INSTANCE.getNuker() || !INSTANCE.getShouldCrouch() || !INSTANCE.getStrafe(), null, 324, null);
    public static final RangeSliderSetting standDistanceDelegate = SettingCategory.invokeWithDefaultsAlt(miningCategory, 2.5, 3.5, "Face Distance", "How far to stand from the blocks being mined. Stops at the lower value, walks on past the higher one.", 1.0, 4.0, 1, null, null, 384, null);
    public static final SliderSetting sweepTimeDelegate = SettingCategory.invokeWithDefaults(miningCategory, 1.0, "Sweep Time", "Seconds for one sweep from side to side and back, not counting the waits for the strafe.", 0.2, 3.0, 1, null, () -> INSTANCE.getNuker(), null, 320, null);
    public static final ToggleSetting pitchFollowsYawDelegate = SettingCategory.invokeWithDefaults(miningCategory, true, "Pitch Follows Yaw", "Sweep along the bottom going right and along the top going left. Off, the head moves up and down on its own.", () -> INSTANCE.getNuker(), null, 16, null);
    public static final SliderSetting upperPitchDelegate = SettingCategory.invokeWithDefaults(miningCategory, -18.0, "Top Pitch", "Highest the sweep looks. Negative is up.", -90.0, 90.0, 1, null, () -> INSTANCE.getNuker(), null, 320, null);
    public static final SliderSetting lowerPitchDelegate = SettingCategory.invokeWithDefaults(miningCategory, 20.0, "Bottom Pitch", "Lowest the sweep looks. Positive is down.", -90.0, 90.0, 1, null, () -> INSTANCE.getNuker(), null, 320, null);
    public static final ToggleSetting openChestsDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, true, "Open Chests", "Opens the treasure chests that turn up.", null, null, 24, null);
    public static final ToggleSetting maxedGreatExplorerDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, false, "Maxed Great Explorer", null, () -> !INSTANCE.getOpenChests(), null, 20, null);
    public static final RangeSliderSetting chestReactionDelayDelegate = SettingCategory.invokeWithDefaultsAlt(treasureChestsCategory, 150, 350, "Reaction Delay", "Milliseconds before reacting to a new chest.", 0, 2000, 0, () -> !INSTANCE.getOpenChests(), null, 320, null);
    public static final ToggleSetting chestRotationDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, true, "Chest Rotation", "Turns to a chest to open it. Off, it is clicked without looking at it. Picking locks still turns to them.", () -> !INSTANCE.getOpenChests(), null, 16, null);
    public static final SliderSetting chestRotationMultiplierDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, () -> !INSTANCE.getOpenChests(), null, 324, null);
    public static final ToggleSetting jasperSwapDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, false, "Jasper Swap", "Open chests with your jasper drill.", () -> !INSTANCE.getOpenChests(), null, 16, null);
    public static final SliderSetting jasperSlotDelegate = SettingCategory.invokeWithDefaults(treasureChestsCategory, 1, "Jasper Slot", null, 1, 8, 0, null, () -> !INSTANCE.getOpenChests() || !INSTANCE.getJasperSwap(), null, 324, null);
    public static final ToggleSetting autoRefuelDelegate = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Enable Auto Refuel", null, null, null, 28, null);
    public static final SliderSetting fuelThresholdDelegate = SettingCategory.invokeWithDefaults(autoRefuelCategory, 50.0, "Fuel Threshold (%)", null, 1.0, 100.0, 0, null, null, null, 452, null);
    public static final DropdownSetting fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoRefuelCategory, 0, "Fuel Type", null, new String[] { "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel" }, null, null, 52, null);
    public static final ToggleSetting autoBuyFuelDelegate = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Auto Buy from Bazaar", null, null, null, 28, null);
    public static final ToggleSetting autoHotmUpgraderDelegate = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);
    public static final SliderSetting hotmMinUpgradesDelegate = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, () -> !INSTANCE.getAutoHotmUpgrader(), null, 352, null);
    public static final CustomPlanSetting HOTM_PLAN_SETTING = SettingCategory.invokeWithDefaultsAlt(autoHotmUpgraderCategory, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", () -> !INSTANCE.getAutoHotmUpgrader(), null, 16, null);

    public static final Set SOLID_MINABLE_BLOCKS = SetsKt.setOf(new PowderMacroState[] { PowderMacroState.NONE, PowderMacroState.MINING, PowderMacroState.DIGGING, PowderMacroState.ESCAPING });
    public static final long ACTION_BASE_DELAY = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);
    public static final double CHEST_REACH_RADIUS = 5.5;
    public static final long STEP_COOLDOWN_DURATION = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
    public static final long TURN_COOLDOWN_DURATION = DurationKt.toDuration(400, DurationUnit.MILLISECONDS);
    public static final long STRAFE_COOLDOWN_DURATION = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);
    public static final long CHEST_OPEN_TIMEOUT = DurationKt.toDuration(2.5, DurationUnit.SECONDS);
    public static final long STUCK_RECOVERY_TIMEOUT = DurationKt.toDuration(2.5, DurationUnit.SECONDS);
    public static final Regex MOB_NAMETAG_REGEX = new Regex("\\[Lv\\d+] [A-Za-z ]+");
    public static final long POST_ACTION_HOLD_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
    public static final MutableState MACRO_STATE_HOLDER = ComposeStateUtils.mutableStateOf(PowderMacroState.NONE);
    public static final KeyMovementController MOVEMENT_CONTROLLER = new KeyMovementController();
    public static final CooldownTimer TICK_JITTER_COOLDOWN = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);
    public static CrystalHollowsRegion currentBiomeArea;
    public static final CooldownTimer ACTION_STEP_COOLDOWN = new CooldownTimer(ACTION_BASE_DELAY);
    public static double tunnelHeadingYaw;
    public static double swayPhaseRadians;
    public static double swayTargetYawOffset;
    public static long lastRotationUpdateNs = Long.MIN_VALUE;
    public static double currentLookYaw;
    public static double currentLookPitch;
    public static double tunnelCeilingPitch = 4.5;
    public static double tunnelFloorPitch = 4.5;
    public static double pitchSwayAmplitude;
    public static boolean isStrafingRight;
    public static double swaySpeedFactor = 1.0;
    public static long lastSwayAdvanceMs;
    public static double yawNoiseOffset;
    public static double pitchNoiseOffset;
    public static long lastNoiseUpdateMs;
    public static Rotation smoothedRotationDelta = new Rotation(0.0F, 0.0F);
    public static Rotation targetRotationDelta = new Rotation(0.0F, 0.0F);
    public static double desiredYawVelocity;
    public static double desiredPitchVelocity;
    public static Vec3 lastSampledPlayerPos;
    public static long lastPositionSampleMs;
    public static double activeSwayOmega;
    public static boolean isMiningTunnelActive;
    public static Vec3 headingAnchorPos;
    public static final CooldownTimer HEADING_ANCHOR_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
    public static final CooldownTimer ATTACK_PAUSE_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
    public static int consecutiveObstructions;
    public static BlockPos lastObstacleBlockPos;
    public static BlockPos plannedTurnTargetPos;
    public static double plannedTurnYaw;
    public static final CooldownTimer TURN_CHECK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    public static boolean hasQueuedTurn;
    public static BlockPos currentStandingBlock;
    public static boolean isCrouchingForTunnel;
    public static Vec3 lastMotionVector;
    public static Vec3 tunnelOriginPos = Vec3.ZERO;
    public static double lateralDriftOffset;
    public static double minTunnelClearance = 2.5;
    public static double maxTunnelClearance = 3.5;
    public static Double measuredMiningReach;
    public static final CooldownTimer DIRECTION_SWITCH_COOLDOWN = new CooldownTimer(TURN_COOLDOWN_DURATION);
    public static double forwardSpeedScale = 1.0;
    public static double strafeSpeedScale = 1.0;
    public static double rotationGainScale = 1.0;
    public static final CooldownTimer STRAFE_RECHECK_COOLDOWN = new CooldownTimer(STRAFE_COOLDOWN_DURATION);
    public static BlockPos lastMinedBlockPos;
    public static final CooldownTimer BLOCK_PROGRESS_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
    public static final HashMap VISITED_TUNNEL_CELLS = new HashMap();
    public static final ArrayList RECENT_TURN_HEADINGS = new ArrayList();
    public static final HashMap FAILED_ESCAPE_SPOTS = new HashMap();
    public static final CooldownTimer STUCK_CHECK_COOLDOWN = new CooldownTimer(STUCK_RECOVERY_TIMEOUT);
    public static final CooldownTimer OBSTACLE_RECOVERY_COOLDOWN = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
    public static boolean needsWallTurn;
    public static final CooldownTimer WALL_SCAN_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
    public static double lookAheadHeadingYaw;
    public static final HashSet EXPLORED_SECTOR_KEYS = new HashSet();
    public static Double anchorBaseY;
    public static Double lastStepY;
    public static final CooldownTimer ELEVATION_DRIFT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
    public static final Cache DISCOVERED_CHESTS_CACHE = Caffeine.newBuilder().expireAfterWrite(1L, TimeUnit.MINUTES).build();
    public static final Cache COMPLETED_CHESTS_CACHE = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build();
    public static final Cache RECENT_CHEST_LOCKS_CACHE = Caffeine.newBuilder().expireAfterWrite(1L, TimeUnit.SECONDS).build();
    public static BlockPos activeChestPos;
    public static final CooldownTimer CHEST_APPROACH_COOLDOWN = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));
    public static BlockPos pendingLockpickChestPos;
    public static final CooldownTimer CHEST_CLICK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(750, DurationUnit.MILLISECONDS));
    public static boolean hasActiveLockParticle;
    public static Pair activeLockParticlePos;
    public static final CooldownTimer LOCK_AIM_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1200, DurationUnit.MILLISECONDS));
    public static final HashMap ABANDONED_CHEST_TIMES = new HashMap();
    public static final HashMap CHEST_DISCOVERY_TIMES = new HashMap();
    public static final HashMap CHEST_RETRY_COUNTS = new HashMap();
    public static long chestOpenStartTimeMs;
    public static Long lastChestLockTimeMs;
    public static BlockPos walkingToChestPos;
    public static BlockPos obstructionBlockPos;
    public static Vec3 obstructionAimPoint;
    public static final CooldownTimer OBSTRUCTION_CLEAR_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
    public static Vec3 currentChestAimPoint;
    public static BlockPos lastOpenedChestPos;
    public static BlockPos lockedChestBlockPos;
    public static RotationHandle activeRotationHandle;
    public static final CooldownTimer CHEST_RETARGET_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
    public static final CooldownTimer LOCKPICK_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(15, DurationUnit.SECONDS));
    public static BlockPos lastChestStandPos;
    public static final MeleeCombatStrategy COMBAT_HANDLER = new MeleeCombatStrategy(null, 1, null);
    public static EntityCombatTarget activeMobTarget;
    public static final CooldownTimer COMBAT_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(20, DurationUnit.SECONDS));
    public static boolean isCombatEngaged;
    public static int warpRetryCount;
    public static final CooldownTimer BIOME_RECHECK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    public static Double pendingTurnAngle;
    public static Double pendingTurnFallbackAngle;
    public static boolean needsInitialHeading = true;
    public static PowderTunnelScanner.MiningSpot activeEscapeSpot;
    public static int escapeAttemptCount;
    public static final CooldownTimer HOTM_UPGRADE_COOLDOWN = new CooldownTimer(DurationKt.toDuration(45, DurationUnit.SECONDS));
    public static Long lastAbilityTriggerMs;
    public static final CooldownTimer REFUEL_CHECK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
    public static int stalledTicksCount;
    public static String lastDebugSummary;
    public static boolean isAwaitingHotmMenu;
    public static long lastHotmCheckMs;
    public static final RotationSampler ROTATION_SAMPLER = partialTicks -> INSTANCE.sampleTunnelRotation(partialTicks);
    public static boolean isRotationSamplerActive;
    public static Rotation lastSampledRotation;
    public static boolean isBreakingObstruction;
    public static final long EXTENDED_HOLD_DURATION = KotlinStdlib.durationPlus(POST_ACTION_HOLD_DURATION, DurationKt.toDuration(3000L, DurationUnit.MILLISECONDS));
    public static double lastHorizontalSpeed;
    public static final HashMap PENDING_BREAK_BLOCKS = new HashMap();
    public static final HashMap RECENT_PARTICLE_HITS = new HashMap();
    public static Pair lastKnownChestLine;
    public static BlockPos lastEvaluatedBlock;
    public static final WarpRoute DEFAULT_RETURN_ROUTE = new WarpRoute("Powder Return (Crystal Hollows)", "ch", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS, CollectionsKt.emptyList());

    public PowderMacroFeature() {
        super("Powder Macro", PowderModule.INSTANCE, null, 0L, 12, null);
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) { PowderMacroHelpers.onPre(this, pre); }

    @Subscribe
    public final void onPost(HandleKeybindsEvent.Post post) { PowderMacroHelpers.onPost(this, post); }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) { PowderMacroSolver.onStart(this, start); }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) { PowderMacroSolver.onReceive(this, receive); }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) { PowderMacroSolver.onReceiveAlt(this, receive); }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) { PowderMacroHelpers.onChanged(this, changed); }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        AutoHotmUpgrader.INSTANCE.processTargetSecondary();
        return true;
    }

    @Override
    public void onDisable() { this.resetTransientState(); }

    @Override
    public void onFullPause() { this.resetTransientState(); }

    @Override
    public boolean onFailsafeResume() { this.resetTransientState(); return true; }

    @Override
    public void onSchedulerBreakStart() { this.resetTransientState(); }

    @Override
    public void resetTransientState() { PowderMacroHelpers.resetTransientState(this); }

    @Override
    public void clearRuntimeState() { PowderMacroHelpers.clearRuntimeState(this); }

    @Override
    public MacroTravelTask createReturnRoute() { return new CrystalHollowsTravelTask(); }

    @Override
    public AreaRequirement getOverlayHud() { return OVERLAY_HUD; }

    @Override
    public KeybindSetting getToggleKeybind() { return togglePowderMacroSetting; }

    @Override
    public SettingCategory getSettingCategory() { return mainCategory; }

    @Override
    public List getFeatureSettings() { return EVENT_SUBSCRIBERS; }

    public final MacroStatsTracker.NamedEntry getCHESTS_STAT_COUNTER() { return CHESTS_STAT_COUNTER; }
    public final String getStatusSubtitle() { return PowderMacroTasks.getStatusSubtitle(this); }
    public static final WarpRoute getDEFAULT_RETURN_ROUTE() { return DEFAULT_RETURN_ROUTE; }
    public static final HashSet getEXPLORED_SECTOR_KEYS() { return EXPLORED_SECTOR_KEYS; }
    public static final HashMap getFAILED_ESCAPE_SPOTS() { return FAILED_ESCAPE_SPOTS; }
    public static final boolean isCombatEngaged() { return isCombatEngaged; }
    public static final void setIsCombatEngaged(boolean flag) { isCombatEngaged = flag; }
    public static final void setLockedChestBlockPos(BlockPos pos) { lockedChestBlockPos = pos; }

    public int getSelectedArea() { return ((Number) selectedAreaDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue(); }
    public Number getDrillSlot() { return (Number) drillSlotDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    public Number getWeaponSlot() { return (Number) weaponSlotDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    public Number getBoundaryMargin() { return (Number) boundaryMarginDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    public boolean getLeaveMagmaFields() { return (Boolean) leaveMagmaFieldsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    public boolean getShowHud() { return (Boolean) showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    public boolean getNuker() { return (Boolean) nukerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    public Number getNukerSpeed() { return (Number) nukerSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
    public Number getNukerFov() { return (Number) nukerFovDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
    public Number getNukerHeight() { return (Number) nukerHeightDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
    public boolean getShouldCrouch() { return (Boolean) shouldCrouchDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
    public boolean getStrafe() { return (Boolean) strafeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]); }
    public Number getTunnelWidthSetting() { return (Number) tunnelWidthSettingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    public MinMaxValue getStandDistance() { return (MinMaxValue) standDistanceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]); }
    public Number getSweepTime() { return (Number) sweepTimeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    public boolean getPitchFollowsYaw() { return (Boolean) pitchFollowsYawDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]); }
    public Number getUpperPitch() { return (Number) upperPitchDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]); }
    public Number getLowerPitch() { return (Number) lowerPitchDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]); }
    public boolean getOpenChests() { return (Boolean) openChestsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]); }
    public boolean getMaxedGreatExplorer() { return (Boolean) maxedGreatExplorerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]); }
    public MinMaxValue getChestReactionDelay() { return (MinMaxValue) chestReactionDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]); }
    public boolean getChestRotation() { return (Boolean) chestRotationDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]); }
    public Number getChestRotationMultiplier() { return (Number) chestRotationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]); }
    public boolean getJasperSwap() { return (Boolean) jasperSwapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]); }
    public Number getJasperSlot() { return (Number) jasperSlotDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]); }
    public boolean getAutoRefuel() { return (Boolean) autoRefuelDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]); }
    public Number getFuelThreshold() { return (Number) fuelThresholdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[26]); }
    public int getFuelType() { return ((Number) fuelTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27])).intValue(); }
    public boolean getAutoBuyFuel() { return (Boolean) autoBuyFuelDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[28]); }
    public boolean getAutoHotmUpgrader() { return (Boolean) autoHotmUpgraderDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[29]); }
    public Number getHotmMinUpgrades() { return (Number) hotmMinUpgradesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30]); }

    public static final Unit onToggleKeyPressed(boolean flag) {
        if (flag) { MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null); }
        return Unit.INSTANCE;
    }

    public static final boolean isHostileCrystalMob(Player player, LivingEntity entity) { return PowderMacroController.isHostileCrystalMob(player, entity); }
    public static final boolean isBlockWithinTunnelLane(Vec3 vec, BlockPos pos) { return PowderMacroController.isBlockWithinTunnelLane(vec, pos); }
    public static final boolean isSpotInsideBiomeForTurn(Vec3 vec) { return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null); }
    public static final boolean isSpotInsideBiomeForChest(Vec3 vec) { return isPointInBiomeWithDefaults(INSTANCE, vec, 0.0, 2, null); }
    public static final boolean isVisitedTunnelCell(BlockPos pos) { return VISITED_TUNNEL_CELLS.containsKey(pos); }
    public static final boolean isAbandonedChestExpired(long cutoffMs, Long expiresAtMs) { return expiresAtMs < cutoffMs; }
    public static final boolean isEscapeSpotExpired(long cutoffMs, Long expiresAtMs) { return expiresAtMs < cutoffMs; }
    public static final boolean isPendingBreakExpired(long nowMs, Long recordedAtMs) { return recordedAtMs < nowMs - 2000L; }
    public static final boolean isDiscoveryTimeExpired(long cutoffMs, Long discoveredAtMs) { return discoveredAtMs < cutoffMs; }
    public static final boolean isRecentHeadingExpired(long nowMs, Pair pair) { return ((Number) pair.getSecond()).longValue() < nowMs; }

    public static final boolean testAbandonedPredicate(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    public static final boolean testPendingBreakPredicate(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    public static final boolean testEscapePredicate(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    public static final boolean testDiscoveryPredicate(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    public static final boolean testHistoryPredicate(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    public static final boolean invokeIsEscapeSpotValid(PowderMacroFeature self, BlockPos pos) { return self.isEscapeSpotAvailable(pos); }

    public static final Comparable distanceSqToBlockCenterKey(Vec3 vec, BlockPos pos) { return vec.distanceToSqr(WorldUtils.centerOf(pos)); }
    public static final Comparable chestSightPriorityKey(Vec3 vec, BlockPos pos) { return !PowderTunnelScanner.INSTANCE.isBlockInForwardCorridor(pos, vec); }
    public static final int getSelectedToolSlot(PowderMacroFeature self) { return self.getSelectedArea(); }
    public static final WarpRoute invokeCreateAreaReturnRoute(PowderMacroFeature self, CrystalHollowsRegion region) { return self.createAreaReturnRoute(region); }

    public static final String formatAlreadyClickedChestLog(BlockPos pos) { return "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " already clicked, its locks are being picked, not clicking again"; }
    public static final String formatMovementDebugState(String str, boolean flag) { return PowderMacroSolver.formatMovementDebugState(str, flag); }
    public static final String formatObstructionAimLog(BlockPos obstructionPos, BlockPos supportPos) { return "Aim at the obstruction " + PowderMacroLogger.INSTANCE.resolveVarGetY(obstructionPos) + " rests on " + PowderMacroLogger.INSTANCE.resolveTextEntry(supportPos) + ", mining that first"; }
    public static final String formatChestDistanceLog(BlockPos pos, Double dist) { return PowderMacroSolver.formatChestDistanceLog(pos, dist); }
    public static final String formatBlockedWalkChestLog(BlockPos pos) { return "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " in the walk with no room on either side, leaving it to the stuck check"; }
    public static final String formatStepDownAheadLog() { return "Step down ahead along " + PowderMacroLogger.INSTANCE.resolveTextAlt(tunnelHeadingYaw); }
    public static final CharSequence formatKeyPairLabel(Pair pair) { return (CharSequence) pair.getFirst(); }
    public static final CharSequence formatChestPosShort(BlockPos pos) { return PowderMacroLogger.INSTANCE.resolveVarGetY(pos); }
    public static final CharSequence formatObstaclePosShort(BlockPos pos) { return PowderMacroLogger.INSTANCE.resolveVarGetY(pos); }

    public static final void reclickLockedChest(BlockPos pos) { NebulaChatLogger.logText(INSTANCE.getMacroName(), "Chest at " + pos + " is still locked, clicking it again"); }
    public static final void onPlayerHurtPacket(ClientboundHurtAnimationPacket packet) { PowderMacroHelpers.onPlayerHurtPacket(packet); }
    public static final void resumeEscapeAfterReturn() { if (INSTANCE.getCurrentState() == PowderMacroState.RETURNING) { startEscapeWithDefaults(INSTANCE, INSTANCE.findNearestEscapeSpot(), null, false, 6, null); } }
    public static final void onChestAimReached(BlockPos pos) { PowderMacroHelpers.onChestAimReached(pos); }
    public static final void onRefuelFinished() { if (INSTANCE.getCurrentState() == PowderMacroState.REFUELING) { INSTANCE.setMacroState(PowderMacroState.NONE); } }
    public static final void finishCombatAndResume() { INSTANCE.exitCombatAndResume(); }
    public static final void onDigObstructionAimReached(BlockPos pos) { PowderMacroSolver.onDigObstructionAimReached(pos); }
    public static final void onChestClickedCallback(BlockPos pos) { INSTANCE.onChestInteractionStarted(pos); }
    public static final void onCombatTargetLost() { INSTANCE.exitCombatAndResume(); }
    public static final void onChestLocksUnreachable(BlockPos pos) { INSTANCE.abandonTreasureChest("no reachable spot to see its locks from", pos); }
    public static final void onLockAimReached(BlockPos pos) { PowderMacroHelpers.onLockAimReached(pos); }
    public static final void onCombatMobKilled() { INSTANCE.exitCombatAndResume(); }
    public static final void onCombatTimedOut() { INSTANCE.exitCombatAndResume(); }
    public static final void onWalkToChestReached(BlockPos pos) { PowderMacroHelpers.onWalkToChestReached(pos); }
    public static final void onEscapeWalkCompleted(PowderTunnelScanner.MiningSpot spot) { PowderMacroSolver.onEscapeWalkCompleted(spot); }
    public static final void runIfReturning(Function0 action) { if (INSTANCE.getCurrentState() == PowderMacroState.RETURNING) { action.invoke(); } }
    public static final Unit onEscapeWalkFailed(PowderTunnelScanner.MiningSpot spot, String str) { return PowderMacroHelpers.onEscapeWalkFailed(spot, str); }
    public static final Unit onAreaWarpFailed(CrystalHollowsRegion region) { return PowderMacroSolver.onAreaWarpFailed(region); }
    public static final Unit onHotmUpgradeComplete() { if (INSTANCE.getCurrentState() == PowderMacroState.UPGRADING_HOTM) { INSTANCE.setMacroState(PowderMacroState.NONE); } return Unit.INSTANCE; }
    public static final Unit onWalkToChestFailed(BlockPos pos, String str) { return PowderMacroController.onWalkToChestFailed(pos); }

    public static void resumeMiningWithDefaults(PowderMacroFeature self, boolean flag, int mask, Object marker) { PowderMacroSolver.resumeMiningWithDefaults(self, flag, mask, marker); }
    public static void recordTurnHeadingWithDefaults(PowderMacroFeature self, double headingYaw, long nowMs, long ttlMs, int mask, Object marker) { PowderMacroSolver.recordTurnHeadingWithDefaults(self, headingYaw, nowMs, ttlMs, mask, marker); }
    public static boolean isPointInBiomeWithDefaults(PowderMacroFeature self, Vec3 vec, double margin, int mask, Object marker) { return PowderMacroSolver.isPointInBiomeWithDefaults(self, vec, margin, mask, marker); }
    public static void startEscapeWithDefaults(PowderMacroFeature self, PowderTunnelScanner.MiningSpot spot, Double yaw, boolean flag, int mask, Object marker) { PowderMacroSolver.startEscapeWithDefaults(self, spot, yaw, flag, mask, marker); }
    public static void startTunnelHeadingWithDefaults(PowderMacroFeature self, double yaw, int dir, boolean resetTimers, boolean preservePitch, int mask, Object marker) { PowderMacroSolver.startTunnelHeadingWithDefaults(self, yaw, dir, resetTimers, preservePitch, mask, marker); }
    public static void incrementChestRetryWithDefaults(PowderMacroFeature self, BlockPos pos, boolean flag, int mask, Object marker) { PowderMacroSolver.incrementChestRetryWithDefaults(self, pos, flag, mask, marker); }
    public static PowderTunnelScanner.TunnelCandidate findBestTurnWithDefaults(PowderMacroFeature self, BlockPos pos, Double yaw, int mask, Object marker) { return PowderMacroSolver.findBestTurnWithDefaults(self, pos, yaw, mask, marker); }
    public static void resetTunnelStateWithDefaults(PowderMacroFeature self, boolean flag, int mask, Object marker) { PowderMacroSolver.resetTunnelStateWithDefaults(self, flag, mask, marker); }
    public static double computeLateralOffsetWithDefaults(PowderMacroFeature self, float partialTicks, int mask, Object marker) { return PowderMacroSolver.computeLateralOffsetWithDefaults(self, partialTicks, mask, marker); }
    public static void rotateToBlockWithDefaults(PowderMacroFeature self, BlockPos pos, double mult, Runnable task, int mask, Object marker) { PowderMacroSolver.rotateToBlockWithDefaults(self, pos, mult, task, mask, marker); }
    public static void stopTunnelMiningWithDefaults(PowderMacroFeature self, boolean flag, int mask, Object marker) { PowderMacroSolver.stopTunnelMiningWithDefaults(self, flag, mask, marker); }
    public static Rotation computeTunnelAnglesWithDefaults(PowderMacroFeature self, double yaw, double pitchOffset, int mask, Object marker) { return PowderMacroSolver.computeTunnelAnglesWithDefaults(self, yaw, pitchOffset, mask, marker); }

    public PowderMacroState getCurrentState() { return this.readStateHolder(); }
    public PowderMacroState readStateHolder() { State state = MACRO_STATE_HOLDER; return (PowderMacroState) state.getValue(); }
    public void updateStateHolder(PowderMacroState stateVal) { setMutableMacroState(MACRO_STATE_HOLDER, stateVal); }
    private static void setMutableMacroState(MutableState state, Object val) { state.setValue(val); }
    public void setMacroState(PowderMacroState stateVal) { PowderMacroTasks.setMacroState(this, stateVal); }

    public final void handleMacroError(String str) {
        PowderMacroState state = this.getCurrentState();
        long nowMs = System.currentTimeMillis();
        BlockPos refusedPos = null;
        if (state == PowderMacroState.OPENING && lastKnownChestLine != null && lastKnownChestLine.getFirst() instanceof BlockPos bp) {
            refusedPos = bp;
        } else {
            BlockPos crosshair = this.getCrosshairBlockPos();
            refusedPos = crosshair != null ? crosshair : MinecraftAccessor.getPlayer().blockPosition();
        }
        if (refusedPos != null) {
            FAILED_ESCAPE_SPOTS.put(refusedPos, nowMs + 60000L);
            PowderTunnelScanner.INSTANCE.markServerRefusedBlock(refusedPos);
        }
        if (state == PowderMacroState.DIGGING || !OBSTACLE_RECOVERY_COOLDOWN.hasElapsed(true)) {
            return;
        }
        switch (state) {
            case MINING -> {
                recordTurnHeadingWithDefaults(this, tunnelHeadingYaw, nowMs, 0L, 4, null);
                stopTunnelMiningWithDefaults(this, false, 1, null);
            }
            case OPENING -> {
                if (activeChestPos != null) {
                    this.abandonTreasureChest("protected area", activeChestPos);
                }
            }
            case ESCAPING -> {
                activeEscapeSpot = null;
                this.setMacroState(PowderMacroState.NONE);
            }
            default -> { }
        }
    }

    public final void stopTunnelMining(boolean flag) {
        this.releaseAttackAndClearLock();
        this.clearPlannedTurn();
        RotationController.INSTANCE.stopIfRunning();
        if (flag) {
            OBSTACLE_RECOVERY_COOLDOWN.reset();
            return;
        }
        long nowMs = System.currentTimeMillis();
        RECENT_TURN_HEADINGS.removeIf(entry -> isRecentHeadingExpired(nowMs, (Pair) entry));
        List<Double> recentYaws = new ArrayList<>(RECENT_TURN_HEADINGS.size());
        for (Object item : RECENT_TURN_HEADINGS) {
            recentYaws.add(((Number) ((Pair) item).getFirst()).doubleValue());
        }
        PowderTunnelScanner.TunnelCandidate candidate = PowderTunnelScanner.INSTANCE.scanBestTunnelHeading(
            lookAheadHeadingYaw,
            recentYaws,
            (Function1) yaw -> Double.valueOf(this.evaluateDirectionClearance(((Number) yaw).doubleValue())),
            (Function1) vec -> PowderMacroFeature.isSpotInsideBiomeForTurn((Vec3) vec)
        );
        if (candidate != null) {
            startTunnelHeadingWithDefaults(this, candidate.getYaw(), candidate.getGap(), false, false, 12, null);
            OBSTACLE_RECOVERY_COOLDOWN.reset();
        } else {
            OBSTACLE_RECOVERY_COOLDOWN.reset();
            this.beginEscapeToOpenStone();
        }
    }

    public final void startTunnelHeading(double headingYaw, int strafeDirection, boolean resetTimers, boolean preservePitch) {
        tunnelHeadingYaw = Mth.wrapDegrees(headingYaw);
        lookAheadHeadingYaw = tunnelHeadingYaw;
        pendingTurnAngle = null;
        lastObstacleBlockPos = null;
        lastMinedBlockPos = null;
        this.clearPlannedTurn();
        needsWallTurn = false;
        lastMotionVector = null;
        consecutiveObstructions = 0;
        ACTION_STEP_COOLDOWN.reset();
        if (resetTimers) {
            ACTION_STEP_COOLDOWN.rewindByDuration(KotlinStdlib.durationPlus(ACTION_BASE_DELAY, DurationKt.toDuration(250L, DurationUnit.MILLISECONDS)));
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        tunnelOriginPos = playerPos;
        currentLookYaw = tunnelHeadingYaw;
        isCrouchingForTunnel = false;
        minTunnelClearance = this.getStandDistance().getMin();
        maxTunnelClearance = this.getStandDistance().getMax();
        lastSampledPlayerPos = null;
        STUCK_CHECK_COOLDOWN.reset();

        Vec3 forwardDir = PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(tunnelHeadingYaw);
        List faceBlocks = PowderTunnelScanner.INSTANCE.collectTunnelFaceBlocks(forwardDir, this.getEffectiveTunnelWidth(), tunnelOriginPos);
        PowderTunnelScanner.FaceBlock firstFace = (PowderTunnelScanner.FaceBlock) CollectionsKt.firstOrNull(faceBlocks);
        measuredMiningReach = firstFace != null ? firstFace.getAlong() : null;

        double halfSpan = this.computeHalfTunnelOffset();
        tunnelCeilingPitch = halfSpan;
        tunnelFloorPitch = halfSpan;
        double effectiveDist = measuredMiningReach != null ? RangesKt.coerceAtLeast(measuredMiningReach.doubleValue(), 1.5) : 3.0;
        double maxYawRad = Math.atan2(halfSpan, effectiveDist);
        swayTargetYawOffset = Math.toDegrees(maxYawRad);
        double playerYaw = MinecraftAccessor.getPlayer().getYRot();
        double relYaw = Mth.wrapDegrees(playerYaw - tunnelHeadingYaw);
        double cosArg = swayTargetYawOffset > 1e-4 ? RangesKt.coerceIn(relYaw / swayTargetYawOffset, -1.0, 1.0) : 0.0;
        swayPhaseRadians = Math.acos(cosArg);
        if (!preservePitch) {
            currentLookPitch = this.computeMidPitchAngle();
        }
        lastRotationUpdateNs = System.nanoTime();
        smoothedRotationDelta = new Rotation(0.0F, 0.0F);
        targetRotationDelta = new Rotation(0.0F, 0.0F);
        desiredYawVelocity = 0.0;
        desiredPitchVelocity = 0.0;
        isStrafingRight = false;
        RotationController.INSTANCE.stopIfRunning();
        isRotationSamplerActive = false;
        lastSampledRotation = null;
        Rotation targetRot = computeTunnelAnglesWithDefaults(this, 0.0, 0.0, 2, null);
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        smoothedRotationDelta = new Rotation(
            Rotation.COMPANION.resolveFactorAlt(targetRot.getYaw() - currentRot.getYaw()),
            targetRot.getPitch() - currentRot.getPitch()
        );
    }

    public final boolean shouldRefuelDrill() {
        if (!WALL_SCAN_COOLDOWN.hasElapsed(true)) {
            return false;
        }
        double probeYaw = pendingTurnAngle != null ? pendingTurnAngle : tunnelHeadingYaw;
        PowderTunnelScanner.TunnelProbe probe = PowderTunnelScanner.INSTANCE.probeTunnelAhead(
            probeYaw, (Function1) vec -> PowderMacroFeature.isSpotInsideBiomeForTurn((Vec3) vec)
        );
        if (probe.isClear()) {
            return false;
        }
        if (probe.getStopDistance() != null && probe.getStopDistance() > 5 && !probe.isHitStructure() && !probe.isHitVoid()) {
            return false;
        }
        long nowMs = System.currentTimeMillis();
        recordTurnHeadingWithDefaults(this, probeYaw, nowMs, 0L, 4, null);
        stopTunnelMiningWithDefaults(this, false, 1, null);
        return true;
    }

    public final void tickPowderMacro() {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        String areaName = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        if (Objects.equals(areaName, "Crystal Nucleus")) {
            this.checkWorldCacheSync();
            return;
        }
        this.resetElevationBaseline();
        currentBiomeArea = CrystalHollowsRegion.Companion.computeCrystalHollowsRegion(playerPos);
        if (currentBiomeArea == null) {
            this.checkWorldCacheSync();
            return;
        }
        PowderTunnelScanner.TunnelCandidate best = findBestTurnWithDefaults(this, null, null, 3, null);
        double startYaw = best != null ? best.getYaw() : MinecraftAccessor.getPlayer().getYRot();
        this.setMacroState(PowderMacroState.MINING);
        startTunnelHeadingWithDefaults(this, startYaw, best != null ? best.getGap() : 0, false, false, 12, null);
        this.selectMiningToolSlot();
    }

    public final boolean isSafeToMine() {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        double density = PowderTunnelScanner.INSTANCE.measureLocalMineableDensity(
            pos, (Function1) vec -> PowderMacroFeature.isSpotInsideBiomeForChest((Vec3) vec)
        );
        return density >= 0.15;
    }

    public void recordChestOpened() { PowderMacroTasks.recordChestOpened(this); }
    public void resumeMiningOrOpenNextChest(boolean flag) { PowderMacroSolver.resumeMiningOrOpenNextChest(this, flag); }
    public double computeHalfTunnelOffset() { return RangesKt.coerceAtLeast(this.getEffectiveTunnelWidth() / 2.0 - 0.5, 0.0); }
    public boolean isLookingAtBlock(BlockPos pos) { return PowderMacroController.isLookingAtBlock(pos); }
    public boolean hasActiveRotationDelta() { return smoothedRotationDelta.getYaw() != 0.0F || smoothedRotationDelta.getPitch() != 0.0F; }
    public void beginOpeningChest(BlockPos pos) { PowderMacroSolver.beginOpeningChest(this, pos); }
    public void recordExploredSector() { PowderMacroHelpers.recordExploredSector(this); }
    public LivingEntity findNearbyThreatMob(Player player) { return PowderMacroHelpers.findNearbyThreatMob(this, player); }
    public void applyPendingTurnAngle() { PowderMacroTasks.applyPendingTurnAngle(this); }
    public void onEscapeSpotReached(PowderTunnelScanner.MiningSpot spot) { PowderMacroSolver.onEscapeSpotReached(this, spot); }
    public void handleHazardAhead(PowderTunnelScanner.ForwardHazard hazard) { PowderMacroController.handleHazardAhead(this, hazard); }
    public Rotation sampleTunnelRotation(float partialTicks) { return PowderMacroTasks.sampleTunnelRotation(this, partialTicks); }
    public double exponentialLerp(double start, double target, double timeConstant, double deltaTime) { return start + (target - start) * (1.0 - Math.exp(-deltaTime / timeConstant)); }
    public void dumpBedrockDiagnostics() { PowderMacroSolver.dumpBedrockDiagnostics(this); }
    public boolean isMiningOrDigging() { PowderMacroState s = this.getCurrentState(); return s == PowderMacroState.MINING || s == PowderMacroState.DIGGING || s == PowderMacroState.ESCAPING; }
    public void shiftAllCooldowns(long delta) { PowderMacroController.shiftAllCooldowns(delta); }
    public boolean isCrosshairOnSolidBlock() { return PowderMacroSolver.isCrosshairOnSolidBlock(this); }
    public boolean isHoldingMiningTool() { return PowderMacroHelpers.isHoldingMiningTool(this); }
    public boolean isAttackPauseActive() { return !CooldownTimer.hasElapsedWithDefaults(ATTACK_PAUSE_COOLDOWN, false, 1, null); }
    public void tickCombatEngagement() { PowderMacroSolver.tickCombatEngagement(this); }
    public void tickChestSearch() { PowderMacroTasks.tickChestSearch(this); }
    public void updateTunnelMovement() { PowderMacroTasks.updateTunnelMovement(this); }
    public BlockPos findNearestReachableStand(BlockPos pos) { return PowderMacroTasks.findNearestReachableStand(this, pos); }
    public void releaseMiningControls(boolean flag) { PowderMacroSolver.releaseMiningControls(this, flag); }
    public PowderTunnelScanner.TunnelCandidate findBestTunnelTurn(BlockPos pos, Double yaw) { return PowderMacroHelpers.findBestTunnelTurn(this, pos, yaw); }
    public boolean isPlayerGroundedInTunnel() { return PowderMacroController.isPlayerGroundedInTunnel(); }
    public void recordTurnHeading(double headingYaw, long nowMs, long ttlMs) { PowderMacroController.recordTurnHeading(headingYaw, nowMs, ttlMs); }
    public boolean isStrafeMiningActive() { return this.getStrafe() && this.getShouldCrouch() && !this.getNuker(); }
    public BlockPos selectNextChestToOpen() { return PowderMacroHelpers.selectNextChestToOpen(this); }
    public double computeMidPitchAngle() { return (this.getUpperPitch().doubleValue() + this.getLowerPitch().doubleValue()) / 2.0; }
    public boolean hasMobLevelNametag(LivingEntity entity) { return PowderMacroHelpers.hasMobLevelNametag(this, entity); }
    public void aimAtChestPoint(BlockPos pos, Vec3 vec) { PowderMacroSolver.aimAtChestPoint(this, pos, vec); }
    public void rotateToBlock(BlockPos pos, double mult, Runnable task) { PowderMacroController.rotateToBlock(pos, mult, task); }
    public WarpRoute createAreaReturnRoute(CrystalHollowsRegion region) { return PowderMacroSolver.createAreaReturnRoute(this, region); }
    public void initializeTunnelDirection(Double yaw) { PowderMacroHelpers.initializeTunnelDirection(this, yaw); }
    public void onTrackedBlockChanged(BlockUpdateEvent.Changed changed) { PowderMacroHelpers.onTrackedBlockChanged(this, changed); }
    public void abandonTreasureChest(String reason, BlockPos pos) { PowderMacroController.abandonTreasureChest(this, reason, pos); }
    public boolean isPointWithinTargetBiome(Vec3 vec, double margin) { return PowderMacroSolver.isPointWithinTargetBiome(this, vec, margin); }
    public double computeSwaySmoothing() { return PowderMacroController.computeSwaySmoothing(this); }
    public Pair computeSwayOscillation() { return PowderMacroController.computeSwayOscillation(this); }
    public void runReturnRoute(NamedSettingOption option, boolean flag, Function0 action) { PowderMacroSolver.runReturnRoute(this, option, flag, action); }
    public void onChestInteractionStarted(BlockPos pos) { PowderMacroHelpers.onChestInteractionStarted(this, pos); }
    public void updateHeadingAnchor(Vec3 vec) { headingAnchorPos = vec; HEADING_ANCHOR_COOLDOWN.reset(); }
    public void tickWalkToChest(BlockPos pos) { PowderMacroTasks.tickWalkToChest(this, pos); }
    public double computeRotationSpeed() { return PowderMacroSolver.computeRotationSpeed(this); }
    public void tickTunnelMining() { PowderMacroTasks.tickTunnelMining(this); }
    public int evaluateDirectionClearance(double yaw) { return PowderMacroHelpers.evaluateDirectionClearance(this, yaw); }
    public boolean isChestBlockEligible(BlockPos pos) { return this.getMaxedGreatExplorer() || PowderChestGeometry.isWithinChestSightRangeDefault(PowderChestGeometry.INSTANCE, pos, null, 2, null); }
    public long packSectorKey(BlockPos pos) { return BlockPos.asLong(Math.floorDiv(pos.getX(), 4), Math.floorDiv(pos.getY(), 8), Math.floorDiv(pos.getZ(), 4)); }
    public boolean shouldUseSimpleTunnelAim() { return PowderMacroSolver.shouldUseSimpleTunnelAim(this); }
    public void beginEscapeToOpenStone() { PowderMacroTasks.beginEscapeToOpenStone(this); }
    public boolean isGreatExplorerChestMode() { return this.getJasperSwap() && HotbarSwapManager.INSTANCE.isState(); }
    public boolean isRotationDeltaLarge() { return Math.hypot((double) smoothedRotationDelta.getYaw(), (double) smoothedRotationDelta.getPitch()) > 25.0; }
    public boolean isHandlingMenuScreen() { return PowderMacroController.isHandlingMenuScreen(this); }
    public void resetMovementController() { KeyMovementController.applyKeyStatesDefault(MOVEMENT_CONTROLLER, null, null, null, null, null, this.getShouldCrouch(), null, 95, null); }
    public boolean hasExcessActionCooldown() { return KotlinStdlib.durationCompare(ACTION_STEP_COOLDOWN.getRemainingDuration(), EXTENDED_HOLD_DURATION) > 0; }
    public void exitCombatAndResume() { PowderMacroSolver.exitCombatAndResume(this); }
    public double computeLateralLaneOffset(float partialTicks) { return PowderMacroSolver.computeLateralLaneOffset(this, partialTicks); }
    public String getCrosshairBlockLabel() { return PowderMacroHelpers.getCrosshairBlockLabel(this); }
    public void selectMiningToolSlot() { PowderMacroSolver.selectMiningToolSlot(this); }
    public void startWalkToPoint(Vec3 vec, double tolerance, PathfindingEngine.Settings settings) { PowderMacroSolver.startWalkToPoint(this, vec, tolerance, settings); }
    public Double distanceFromHeadingAnchor() { return PowderMacroSolver.distanceFromHeadingAnchor(this); }
    public void warpOutOfMagmaFields() { PowderMacroController.warpOutOfMagmaFields(this); }
    public void scanClearDirections() { PowderMacroHelpers.scanClearDirections(this); }
    public void releaseAttackAndClearLock() { PowderMacroSolver.releaseAttackAndClearLock(this); }
    public void capActionCooldown() { if (this.hasExcessActionCooldown()) { ACTION_STEP_COOLDOWN.rewindByDuration(EXTENDED_HOLD_DURATION); } }
    public Rotation advanceSwayRotation(Rotation rotation) { return PowderMacroSolver.advanceSwayRotation(this, rotation); }
    public void checkWorldCacheSync() { PowderMacroSolver.checkWorldCacheSync(this); }
    public void resetElevationBaseline() { PowderMacroSolver.resetElevationBaseline(this); }
    public boolean isChestReachableFromEye(BlockPos pos, Vec3 vec) { return PowderMacroHelpers.isChestReachableFromEye(this, pos, vec); }
    public BlockHitResult raycastTargetedBlock() { return PowderMacroTasks.raycastTargetedBlock(this); }
    public PowderTunnelScanner.MiningSpot findNearestEscapeSpot() { return PowderMacroController.findNearestEscapeSpot(this); }
    public void incrementChestRetry(BlockPos pos, boolean flag) { PowderMacroHelpers.incrementChestRetry(this, pos, flag); }
    public boolean isChestOpenTimedOut() { return this.getCurrentState() == PowderMacroState.OPENING && System.currentTimeMillis() - chestOpenStartTimeMs < 50L; }
    public double computeHalfPitchSpan() { return (this.getLowerPitch().doubleValue() - this.getUpperPitch().doubleValue()) / 2.0; }
    public void interactWithBlockHit(BlockHitResult hitResult) { PowderMacroHelpers.interactWithBlockHit(this, hitResult); }
    public BlockPos getCrosshairBlockPos() { return PowderMacroHelpers.getCrosshairBlockPos(this); }
    public boolean isPendingTurnReady() { return PowderMacroHelpers.isPendingTurnReady(this); }
    public boolean shouldReverseStrafe(double offset, long nowMs) { return PowderMacroSolver.shouldReverseStrafe(this, offset, nowMs); }
    public double computeSignedStrafeEdge() { return this.computeMaxStrafeAmplitude() * Math.signum(Math.cos(swayPhaseRadians)); }
    public void clearPlannedTurn() { plannedTurnTargetPos = null; hasQueuedTurn = false; }
    public Double evaluateChestApproachHeading(BlockPos chestPos, Vec3 playerPos, double maxRange) { return PowderMacroTasks.evaluateChestApproachHeading(this, chestPos, playerPos, maxRange); }
    public void selectCombatWeaponSlot() { PowderMacroSolver.selectCombatWeaponSlot(this); }
    public void updateRotationSamplerRegistration() { PowderMacroHelpers.updateRotationSamplerRegistration(this); }
    public String formatPressedKeys() { return PowderMacroHelpers.formatPressedKeys(this); }
    public void tryStartPendingLockpick() { PowderMacroHelpers.tryStartPendingLockpick(this); }
    public Double findTurnAngleAroundObstacle(Vec3 vec) { return PowderMacroTasks.findTurnAngleAroundObstacle(this, vec); }
    public void tickChestOpening() { PowderMacroSolver.tickChestOpening(this); }
    public void handleGreatExplorerChest(BlockPos pos) { PowderMacroHelpers.handleGreatExplorerChest(this, pos); }
    public double computeLateralDistanceFromLane(double blockX, double blockZ, Vec3 laneDirection) { return (blockX - tunnelOriginPos.x) * -laneDirection.z + (blockZ - tunnelOriginPos.z) * laneDirection.x; }
    public void registerDiscoveredChest(BlockPos pos, String str) { PowderMacroHelpers.registerDiscoveredChest(this, pos, str); }
    public boolean shouldEscapeMagmaFields() { return PowderMacroController.shouldEscapeMagmaFields(this); }
    public void setAttackKeyHeld(boolean flag) { PowderMacroSolver.setAttackKeyHeld(this, flag); }
    public void clearChestObstruction(BlockPos pos, Vec3 vec) { PowderMacroHelpers.clearChestObstruction(this, pos, vec); }
    public Double findFallbackHeadingYaw() { return PowderMacroTasks.findFallbackHeadingYaw(this); }
    public void resetAttackPauseCooldown() { ATTACK_PAUSE_COOLDOWN.reset(); }
    public void processCandidateBlocks(List primaryBlocks, List secondaryBlocks, boolean prioritizeAhead, Vec3 playerPos, long nowMs) { PowderMacroTasks.processCandidateBlocks(this, primaryBlocks, secondaryBlocks, prioritizeAhead, playerPos, nowMs); }
    public BlockHitResult raycastChestBlock(BlockPos pos, Vec3 vec, boolean flag) { return PowderMacroHelpers.raycastChestBlock(this, pos, vec, flag); }
    public boolean checkBlockStillMinable(BlockPos pos) { return PowderMacroHelpers.checkBlockStillMinable(this, pos); }
    public void navigateToEscapeSpot(PowderTunnelScanner.MiningSpot spot, Double yaw, boolean flag) { PowderMacroHelpers.navigateToEscapeSpot(this, spot, yaw, flag); }
    public void pruneChestCaches() { PowderMacroHelpers.pruneChestCaches(this); }
    public double getEffectiveTunnelWidth() { return this.isStrafeMiningActive() ? this.getTunnelWidthSetting().doubleValue() : 3.0; }
    public void checkLockpickTimeout() { PowderMacroHelpers.checkLockpickTimeout(this); }
    public void stopAllMovementAndMining() { PowderMacroController.stopAllMovementAndMining(this); }
    public double getEffectiveMiningReach() { return PowderMacroController.getEffectiveMiningReach(this); }
    public Rotation computeTunnelAngles(double yaw, double pitchOffset) { return PowderMacroHelpers.computeTunnelAngles(this, yaw, pitchOffset); }
    public void walkToEscapeSpot(PowderTunnelScanner.MiningSpot spot) { PowderMacroController.walkToEscapeSpot(this, spot); }
    public void cancelActiveRotation() { PowderMacroController.cancelActiveRotation(); }
    public void resetTunnelMiningState(boolean flag) { PowderMacroHelpers.resetTunnelMiningState(this, flag); }
    public void checkStalledMiningProgress() { PowderMacroHelpers.checkStalledMiningProgress(this); }
    public boolean isEscapeSpotAvailable(BlockPos pos) { return PowderMacroHelpers.isEscapeSpotAvailable(this, pos); }
    public boolean shouldAimAtLockParticle(BlockPos pos, List list) { return PowderMacroTasks.shouldAimAtLockParticle(this, pos, list); }
    public boolean tryStartHotmUpgrade() { return PowderMacroHelpers.tryStartHotmUpgrade(this); }
    public boolean isBlockWithinMiningBand(BlockPos pos, Vec3 vec) { return PowderMacroHelpers.isBlockWithinMiningBand(this, pos, vec); }
    public String formatPercent(double val) { return MathKt.roundToInt(val * 100.0) + "%"; }
    public double computeMaxStrafeAmplitude() { return RangesKt.coerceAtLeast(this.getEffectiveTunnelWidth() / 2.0 - 0.8, 0.0); }
    public void clearAttackPauseCooldown() { ATTACK_PAUSE_COOLDOWN.rewindByDuration(KotlinStdlib.durationZero()); }

    public static final class BlockEntityPredicate implements Function1 {

        public static final BlockEntityPredicate INSTANCE = new BlockEntityPredicate();

        public final Boolean isLivingEntity(Object obj) { return obj instanceof LivingEntity; }

        @Override
        public Object invoke(Object obj) { return this.isLivingEntity(obj); }
    }

    public static final class WorldChangeResetListener {

        public static final WorldChangeResetListener INSTANCE = new WorldChangeResetListener();

        @Subscribe
        public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
            PowderMacroFeature.getEXPLORED_SECTOR_KEYS().clear();
            PowderMacroFeature.getFAILED_ESCAPE_SPOTS().clear();
            PowderTunnelScanner.INSTANCE.clearRefusedCells();
        }
    }

    public static final class CrystalHollowsTravelTask implements MacroTravelTask {

        public boolean cancelled;

        @Override
        public void start(Function0 action, Function1 callback) {
            PowderMacroController.startTravelTask(this, action, callback);
        }

        @Override
        public void cancel() {
            PowderMacroController.cancelTravelTask(this);
        }

        @Subscribe
        public final void onReceive(ChatEvent.Receive receive) {
            PowderMacroController.onTravelChatReceive(receive);
        }
    }

    public enum PowderMacroState {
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

    public static final class ComposeOverlaySlot {

        public static final ComposeOverlaySlot INSTANCE = new ComposeOverlaySlot();
        public static Function2 overlayContent = ComposableLambdaKt.composableLambdaInstance(
            1318119953,
            false,
            (Function2) (composer, number) -> ComposeOverlaySlot.renderOverlay((Composer) composer, ((Number) number).intValue())
        );

        public static final Unit renderOverlay(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                PowderMacroHudCard.renderPowderMacroCard(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getOverlayContent() {
            return overlayContent;
        }
    }
}
