package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.mining.GlaciteCommissionsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.commissions.GlaciteCommissionsHud;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
public final class GlaciteCommissionsMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final GlaciteCommissionsMacroFeature INSTANCE = new GlaciteCommissionsMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final List rotationDistanceThresholdSetting;

    public static final Map preSelectNextSetting;

    public static final List optimizeMiningSpreadSetting;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final KeybindSetting toggleGlaciteCommissionsMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Glacite Commissions Macro", "Assign a key to toggle the Glacite Commissions Macro", ((kotlin.jvm.functions.Function1) boolVal -> GlaciteCommissionsMacroFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 48, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List anchorBlocksModeSetting = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Glacite Commissions Stats", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isOptimizeSpreadEnabled), null, GlaciteCommissionsMacroFeature.HudComposable.INSTANCE.getComposableLambda(), 10, null));

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

    public static final MacroTravelSettings primaryAnchorBlocksModeSetting = new MacroTravelSettings(INSTANCE);

    public static final SliderSetting coldThresholdSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 50.0, "Cold Threshold", null, 0.0, 100.0, 0, null, null, null, 484, null);

    public static final ToggleSetting disableOnMineshaftSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Disable on Mineshaft Spawn", null, null, null, 28, null);

    public static final ToggleSetting autoRodSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Rod Swap before Commission Claim", null, null, null, 28, null);

    public static final SliderSetting rodSwapDelaySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 5, "Rod Swap Delay (ticks)", "Delay between casting the rod and opening the commissions menu. Raise it on high ping if the menu closes instantly.", 0, 40, 0, null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isRoutesModeEnabled), null, 320, null);

    public static final ToggleSetting autoDrillSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Drill Swap before Commission Claim", null, null, null, 28, null);

    public static final SettingCategory autoRefuelCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Refuel", null, 2, null);

    public static final ToggleSetting autoRefuelSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Enable Auto Refuel", null, null, null, 28, null);

    public static final SliderSetting fuelThresholdSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, 50.0, "Fuel Threshold (%)", null, 1.0, 100.0, 0, null, null, null, 452, null);

    public static final DropdownSetting fuelTypeDelegate;

    public static final ToggleSetting autoBuyFuelSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Auto Buy from Bazaar", null, null, null, 28, null);

    public static final SettingCategory autoHotmUpgraderCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto HOTM Upgrader", null, 2, null);

    public static final ToggleSetting autoHotmUpgraderSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);

    public static final SliderSetting hotmMinUpgradesSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessPacketMining), null, 352, null);

    public static final CustomPlanSetting hotmPlannerSetting = SettingCategory.invokeWithDefaultsAlt(autoHotmUpgraderCategory, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessUseGlaciteRoute), null, 16, null);

    public static final SettingCategory pickaxeAbilityCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Pickaxe Ability", null, 2, null);

    public static final ToggleSetting usePickaxeAbilitySetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, false, "Use Pickaxe Ability", null, null, null, 28, null);

    public static final ToggleSetting blueCheeseSwapSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, false, "Blue Cheese Swap", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessPickaxeAbility), null, 20, null);

    public static final SliderSetting minPickobulusBlocksSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, 30.0, "Min Pickobulus Blocks", null, 5.0, 64.0, 0, null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessPickaxeAbilityAlt), null, 324, null);

    public static final SliderSetting minManaPercentSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, 90.0, "Min Mana % (For Maniac Miner)", null, 0.0, 100.0, 0, null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessOptimizeSpread), null, 324, null);

    public static final SettingCategory routesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Routes", null, 2, null);

    public static final ToggleSetting routesModeSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Routes Mode", null, null, null, 28, null);

    public static final ToggleSetting useGlaciteRouteSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Glacite Route", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isRoutesModeDisabled), null, 20, null);

    public static final RouteOptionSetting glaciteRouteSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, "Glacite Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessAutoRefuel), null, 36, null);

    public static final ToggleSetting useTungstenRouteSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Tungsten Route", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenInRoutesModeExtra), null, 20, null);

    public static final RouteOptionSetting tungstenRouteSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, "Tungsten Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isState), null, 36, null);

    public static final ToggleSetting useUmberRouteSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Umber Route", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessCampfireEnabled), null, 20, null);

    public static final RouteOptionSetting umberRouteSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, "Umber Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessUmberRoutesMode), null, 36, null);

    public static final ToggleSetting useGemstoneRoutesSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Gemstone Routes", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessUseUmberRoute), null, 20, null);

    public static final Map lookupMap;

    public static final ToggleSetting useGemstoneReturnRoutesDelegate;

    public static final Map primaryLookupMap;

    public static final WarpRoute clientClass;

    public static final AreaRequirement primaryClientClass;

    public static final MacroStatsTracker.NamedEntry nestedState;

    public static final MacroStatsTracker.NamedEntry primaryNestedState;

    public static final MutableState uiState;

    public static final MutableState primaryUiState;

    public static final MutableState secondaryUiState;

    public static int count;

    public static Integer index;

    public static Integer primaryIndex;

    public static Integer secondaryIndex;

    public static boolean enabled;

    public static boolean primaryEnabled;

    public static final CooldownTimer cooldownTimer;

    public static int primaryCount;

    public static String currentGemstoneType;

    public static int secondaryCount;

    public static List items;

    public static int alternateCount;

    public static String currentRouteDisplayName;

    public static int fallbackCount;

    public static ConfigurableBlockSelector secondaryClientClass;

    public static BlockMiningController.MiningSettings secondaryNestedState;

    public static RouteBase routeData;

    public static Set itemSet;

    public static MiningTargetController goblinTarget;

    public static List primaryItems;

    public static boolean secondaryEnabled;

    public static boolean alternateEnabled;

    public static LivingEntity targetEntity;

    public static boolean fallbackEnabled;

    public static RotationHandle rotationHandle;

    public static Double value;

    public static boolean extendedEnabled;

    public static BlockPos blockPos;

    public static BlockPos primaryBlockPos;

    public static Job activeJob;

    public static final Cache entryCache;

    public static final HashSet seenSet;

    public static final VeinClaimCache alternateClientClass;

    public static final VeinClaimCache fallbackClientClass;

    public static volatile Set primaryItemSet;

    public static BlockPos secondaryBlockPos;

    public static final Cache primaryEntryCache;

    public static int extendedCount;

    public static final GoldenGoblinCombatTask itBelongsToAnotherPlayer;

    public static boolean internalEnabled;

    public static List secondaryItems;

    public static List alternateItems;

    public static final void processTarget() {
        boolean flag = primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSkipWaypointsWithoutAnchors() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSkipWaypointsWithoutAnchors();
        boolean matched = primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getDontMineOnItemPlaceWaypoint() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getDontMineOnItemPlaceWaypoint();
        int idx = INSTANCE.resolveCount();
        if ((((0 <= idx) && (idx < 2)) || !flag || !(routeData instanceof MiningRoute) || !((MiningRoute) routeData).resolveItems(RouteExecutor.INSTANCE.getPrimaryCount()).isEmpty()) && (!matched || !(routeData instanceof MiningRoute) || !(CollectionsKt.getOrNull(((MiningRoute) routeData).getWaypoints(), RouteExecutor.INSTANCE.getCount()) instanceof ItemPlaceWaypoint))) {
            secondaryEnabled = false;
        }
        alternateEnabled = false;
        entryCache.invalidateAll();
        goblinTarget.clearTargets();
    }

    Vec3 resolvePosition(LivingEntity livingEntity, Vec3 vec, double doubleVal) {
        return GlaciteCommissionsMacroTasks.resolvePosition(this, livingEntity, vec, doubleVal);
    }

    boolean isBlockPos(BlockPos pos, BlockState blockState) {
        return GlaciteCommissionsMacroTasks.isBlockPos(this, pos, blockState);
    }

    Object resolveBlockPos(BlockPos targetPos, Continuation continuation) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        double maxDistance = WorldUtils.distanceFromBlockCenter(targetPos, eyePosition) - (double) 6;
        return MiningVeinRouteSolver.solveVeinRouteAsync(eyePosition, CollectionsKt.listOf(Double.valueOf(12.0)), secondaryClientClass, ((kotlin.jvm.functions.Function2) (pos, blockState) -> GlaciteCommissionsMacroFeature.isBlockPos(targetPos, eyePosition, maxDistance, (BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function2) (pos, blockState) -> GlaciteCommissionsMacroFeature.resolveDistance(eyePosition, (BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function3) (_a0, _a1, _a2) -> GlaciteCommissionsMacroFeature.resolveBlockPos((GlaciteCommissionsMacroFeature) (this), ((BlockPos) _a0), ((Vec3) _a1), ((zip.nebula.client.feature.mining.block.BrokenBlockTracker) _a2))), continuation);
    }

    static final Unit resolveTarget() {
        MiningStatsFetcher.INSTANCE.applyTask(((Runnable) GlaciteCommissionsMacroFeature::tryStartHotmUpgrade));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary() {
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
        return Unit.INSTANCE;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf947a0} ({@code Java_zip_nebula_client_IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl}
     * @jniSymbol {@code IlIIlIIllllIIIlllIllIIlIllIIIIlIIlIlIIlllIIIIlIIlIIIIllIlllllIIl}
    */
    final native void tickGlaciteCommissionState();

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean isGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, BlockPos pos, BlockState blockState) {
        return glaciteCommissionsMacroFeature.isBlockPos(pos, blockState);
    }

    public final MacroStatsTracker.NamedEntry getNestedState() {
        return nestedState;
    }

    public static final boolean isPrimaryEnabled() {
        return primaryEnabled;
    }

    boolean isBlockPos(BlockPos pos) {
        BlockPathTarget blockPathTarget = SpatialTargetFactory.fromBlockPos(pos);
        Pair pair = PathGeometryHelper.INSTANCE.snapToWalkableSurface(blockPathTarget.getTargetPosition());
        Vec3 snappedPos = (Vec3) pair.component1();
        Vec3 supportNormal = (Vec3) pair.component2();
        PathResult pathResult = PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, PathGeometryHelper.INSTANCE.getSnappedStartPos(), snappedPos, DurationKt.toDuration(50, DurationUnit.MILLISECONDS), null, supportNormal, false, false, 72, null);
        return pathResult != null;
    }

    public static final void processTargetPrimary() {
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.DoCommission);
    }

    Number getHotmMinUpgrades() {
        return (Number) hotmMinUpgradesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public static final boolean isBlockReachableFromEye(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, BlockPos pos, Vec3 vec) {
        return glaciteCommissionsMacroFeature.isBlockPosAlt(pos, vec);
    }

    NamedSettingOption getGlaciteRoute() {
        return (NamedSettingOption) glaciteRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public static final Unit resolveFailedTo(Function0 action) {
        NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Failed to warp to camp, retrying...");
        INSTANCE.processActionCallbackPrimary(action);
        return Unit.INSTANCE;
    }

    public static final boolean isState() {
        return !INSTANCE.getRoutesMode() || !INSTANCE.getUseTungstenRoute();
    }

    void resetState() {
        if (blockPos != null) {
            BlockPos standPos = blockPos;
            if (primaryBlockPos != null) {
                BlockPos targetBlockPos = primaryBlockPos;
                Vec3 targetCenter = WorldUtils.centerOf(targetBlockPos);
                Runnable task = () -> GlaciteCommissionsMacroFeature.processBlockPos(standPos, targetBlockPos);
                PathfindingEngine.Settings settings = new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> GlaciteCommissionsMacroFeature.resolveBlockPosAlt(standPos, targetBlockPos, (java.lang.String) str)), 1.0, targetCenter);
                PathfindingEngine.INSTANCE.handlePathOptions(SpatialTargetFactory.fromBlockPos(standPos), this.getTravelConfig(), settings);
            }
        }
    }

    Number getMinManaPercent() {
        return (Number) minManaPercentSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public static final boolean hasState() {
        return MinecraftAccessor.getInstance().gui.screen() != null;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    int getFuelType() {
        return ((Number) fuelTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        GlaciteCommissionsMacroTasks.resetTransientState(this);
    }

    public static final BlockPos resolveBlockPos(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, BlockPos pos, Vec3 vec, BrokenBlockTracker brokenBlockTracker) {
        return glaciteCommissionsMacroFeature.resolveBlockPos(pos, vec, brokenBlockTracker);
    }

    public static final Object resolveGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, Continuation continuation) {
        return glaciteCommissionsMacroFeature.resolveContinuation(continuation);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return primaryClientClass;
    }

    boolean isBlockPosAlt(BlockPos pos, Vec3 vec) {
        return WorldUtils.distanceFromBlockCenter(pos, vec) <= 12.0 && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 12.0, vec, false, false, false, false, false, false, false, null, 2040, null) != null;
    }

    public static final boolean isRoutesModeDisabled() {
        return !INSTANCE.getRoutesMode();
    }

    boolean hasStatePrimary() {
        if (this.getAutoHotmUpgrader() && (goblinTarget != null ? goblinTarget.getCurrentTarget() : null) == null && !BlockMiningController.INSTANCE.isRunning() && !BlockMiningController.INSTANCE.isReadyPrimary() && !secondaryEnabled && !extendedEnabled && !RouteExecutor.INSTANCE.isRunning() && !PathfindingEngine.INSTANCE.hasPathfindingEngine() && !EtherwarpExecutorTask.INSTANCE.isRunning() && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && MinecraftAccessor.getInstance().gui.screen() == null && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), this.getHotmMinUpgrades().intValue())) {
            this.updateState(GlaciteCommissionsMacroFeature.Mode.UpgradeHotm);
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            InputController.INSTANCE.releaseAllInputs();
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetCached));
            return true;
        } else {
            return false;
        }
    }

    static final Unit resolveTargetSecondary() {
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.Start);
        return Unit.INSTANCE;
    }

    void resetStatePrimary() {
        GlaciteCommissionsMacroTasks.resetStatePrimary(this);
    }

    public static Vec3 valueWithDefaults(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, LivingEntity livingEntity, Vec3 vec, double doubleVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            vec = MinecraftAccessor.getPlayer().getEyePosition();
        }
        if ((idx & 4) != 0) {
            doubleVal = MinecraftAccessor.getPlayer().entityInteractionRange();
        }
        return glaciteCommissionsMacroFeature.resolvePosition(livingEntity, vec, doubleVal);
    }

    public static final boolean hasBlockState(BlockState blockState) {
        return (secondaryClientClass != null) && (secondaryClientClass.matchesBlockState(blockState));
    }

    boolean getAutoBuyFuel() {
        return (Boolean) autoBuyFuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final String getText() {
        return GlaciteCommissionsMacroTasks.getText(this);
    }

    boolean isGlacite(BlockPos pos) {
        return (pos.getZ() > 250 || pos.getX() < -32) && (!Objects.equals(currentGemstoneType, "Glacite") || !MiningTargetProfiles.INSTANCE.isInDwarvenBaseCampExclusion(pos)) && entryCache.getIfPresent(pos) == null && !primaryItemSet.contains(pos);
    }

    public static final double computeDistance(Vec3 vec, BlockPos pos, BlockState blockState) {
        return WorldUtils.distanceFromBlockCenter(pos, vec) + Math.abs((double) pos.getY() - vec.y) * (double) 2;
    }

    public static final void setPrimaryBlockPos(BlockPos pos) {
        primaryBlockPos = pos;
    }


    boolean getUseTungstenRoute() {
        return (Boolean) useTungstenRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
    }

    boolean isHiddenInRoutesMode() {
        for (int i = -1; i < 2; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = -1; k < 2; k++) {
                    BlockPos pos = MinecraftAccessor.getPlayer().blockPosition().offset(i, j, k);
                    VoxelShape collisionShape = WorldUtils.getBlockStateOrCached(pos).getCollisionShape(MinecraftAccessor.getLevel(), pos);
                    if (!collisionShape.isEmpty() && MinecraftAccessor.getPlayer().getBoundingBox().intersects(collisionShape.bounds().move(pos))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static final boolean isHiddenUnlessOptimizeSpread() {
        return !INSTANCE.getUsePickaxeAbility();
    }

    public static final Unit resolveTargetAlternate() {
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
        return Unit.INSTANCE;
    }

    public static final double resolveDistance(Vec3 vec, BlockPos pos, BlockState blockState) {
        return WorldUtils.distanceFromBlockCenter(pos, vec);
    }

    public static final void processGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature) {
        glaciteCommissionsMacroFeature.resetState();
    }

    public static final Job getActiveJob() {
        return activeJob;
    }

    public static final void openTarget() {
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
    }

    void processActionCallback(Function0 action) {
        if (index != null) {
            int rodSlot = index;
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, rodSlot, false, ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.onRodSwapRightClick(action)), 2, null);
        } else {
            action.invoke();
        }
    }

    NamedSettingOption getUmberRoute() {
        return (NamedSettingOption) umberRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
    }

    boolean isBlockPosPrimary(BlockPos pos, BlockState blockState) {
        Block block = blockState.getBlock();
        Block[] blocks = new Block[] { Blocks.SNOW, Blocks.SNOW_BLOCK };
        return NebulaRuntime.isPayloadAlt(block, blocks) && !blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty() && WorldUtils.getBlockStateOrCached(pos.above()).getCollisionShape(MinecraftAccessor.getLevel(), pos.above()).isEmpty() && WorldUtils.getBlockStateOrCached(pos.above(2)).getCollisionShape(MinecraftAccessor.getLevel(), pos.above(2)).isEmpty() && WorldUtils.getBlockStateOrCached(pos.above(3)).getCollisionShape(MinecraftAccessor.getLevel(), pos.above(3)).isEmpty();
    }

    void updateText(String str) {
        MutableState state = uiState;
        state.setValue(str);
    }

    void processBlockPos(BlockPos pos) {
        VeinContestTracker.VeinClaim earliestClaimNearBlockDefault = VeinClaimCache.getEarliestClaimNearBlockDefault(fallbackClientClass, pos, 0.0, 2, null);
        if (earliestClaimNearBlockDefault != null) {
            VeinContestTracker.VeinClaim veinClaim = earliestClaimNearBlockDefault;
            NebulaChatLogger.processTextPrimary(this.getMacroName(), veinClaim.getPlayerName() + " is mining at this spot, going to a different one...");
            int idx = alternateCount++;
        }
    }

    void processTargetSecondary() {
        GlaciteCommissionsMacroTasks.processTargetSecondary(this);
    }


    @Subscribe
    void onStart(ClientTickEvent.Start start) {
        this.processTargetSecondary();
        switch(this.resolveTargetDetailed()) {
            case Start:
                this.resetGlaciteCommissionState();
                break;
            case OpenCommissions:
                this.processTargetCached();
                break;
            case CheckOutCommissions:
                this.tickGlaciteCommissionState();
            case UpgradeHotm:
            case Idle:
                break;
            case GoToCommission:
                this.processTargetResolved();
                break;
            case DoCommission:
                this.resetStatePrimary();
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    void processTargetAlternate() {
        GlaciteCommissionsMacroTasks.processTargetAlternate(this);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf947a0} ({@code Java_zip_nebula_client_IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();


    static final List resolveItems() {
        RouteBase routeBase = routeData;
        return routeBase instanceof MiningRoute ? (routeBase instanceof MiningRoute ? (MiningRoute) routeBase : null).resolveItems(RouteExecutor.INSTANCE.getPrimaryCount()) : null;
    }

    public static final boolean isHiddenUnlessAutoHotm() {
        return !INSTANCE.getRoutesMode() || !INSTANCE.getUseGemstoneReturnRoutes();
    }


    boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public void clearRuntimeState() {
        GlaciteCommissionsMacroTasks.clearRuntimeState(this);
    }

    public static final Unit resolveBlockPos(BlockPos pos) {
        entryCache.put(pos, Unit.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final void processTargetFallback() {
        BlockMiningController.INSTANCE.updateState();
        boolean flag = primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
        BlockMiningController.INSTANCE.applyEnabled(!flag);
        BlockMiningController.INSTANCE.stopTask();
        RouteExecutor.INSTANCE.stopTask();
        goblinTarget.clearTargets();
    }

    boolean getRoutesMode() {
        return (Boolean) routesModeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    boolean getDisableOnMineshaft() {
        return (Boolean) disableOnMineshaftSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    int resolveCount() {
        return primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getAnchorBlocksMode() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getAnchorBlocksMode();
    }

    boolean hasAvailableGlaciteRoute() {
        return GlaciteCommissionsMacroTasks.hasAvailableGlaciteRoute(this);
    }

    LivingEntity resolveTargetEntity() {
        return GlaciteCommissionsMacroTasks.resolveTargetEntity(this);
    }

    public static final void processTargetExtended() {
        INSTANCE.refreshGlaciteCommissionTarget();
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.DoCommission);
    }

    public static final boolean isRoutesModeEnabled() {
        return !INSTANCE.getAutoRodSwap();
    }

    boolean isHoldingValidMiningTool() {
        return GlaciteCommissionsMacroTasks.isHoldingValidMiningTool(this);
    }

    @Override
    public boolean shouldReturnBack() {
        return this.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.GoToCommission || this.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.DoCommission && !secondaryEnabled && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && !MiningStatsFetcher.INSTANCE.isEnabledAux();
    }

    Number getColdThreshold() {
        return (Number) coldThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final Unit resolveTargetFallback() {
        return GlaciteCommissionsMacroTasks.resolveTargetFallback();
    }

    void processTargetInternal() {
        GlaciteCommissionsMacroTasks.processTargetInternal(this);
    }

    public static final void setActiveJob(Job job) {
        activeJob = job;
    }

    public static final boolean isHiddenUnlessPacketMining() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleGlaciteCommissionsMacroSetting;
    }

    boolean getUseGlaciteRoute() {
        return (Boolean) useGlaciteRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    public static final Unit resolveTargetExtended() {
        return GlaciteCommissionsMacroTasks.resolveTargetExtended();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf947a0} ({@code Java_zip_nebula_client_IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    Pair resolvePair(String str) {
        return GlaciteCommissionsMacroTasks.resolvePair(this, str);
    }

    public final MacroStatsTracker.NamedEntry getPrimaryNestedState() {
        return primaryNestedState;
    }

    @Subscribe
    void onRender3DEvent(Render3DEvent render3DEvent) {
        GlaciteCommissionsMacroTasks.onRender3DEvent(this, render3DEvent);
    }

    void processTargetDirect() {
        if (goblinTarget != null) {
            MiningTargetController miningTargetController = goblinTarget;
            primaryItems = miningTargetController.pollRespawnedBlocks(primaryCount == 1 && GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getMiningSpreadHeatmap(), ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.resolveIterable(miningTargetController)));
        }
    }

    void updateState(GlaciteCommissionsMacroFeature.Mode mode) {
        MutableState state = secondaryUiState;
        state.setValue(mode);
    }

    public static final boolean isHiddenUnlessUseUmberRoute() {
        return !INSTANCE.getRoutesMode();
    }

    public static final boolean isHiddenUnlessUseTungstenRoute() {
        return !INSTANCE.getRoutesMode() || !INSTANCE.getUseGemstoneRoutes();
    }

    boolean getAutoDrillSwap() {
        return (Boolean) autoDrillSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    boolean hasPendingCorpseOrCommission() {
        return GlaciteCommissionsMacroTasks.hasPendingCorpseOrCommission(this);
    }

    @Subscribe(priority = 169)
    void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (enabled) {
            warpOutFailsafeEvent.cancel();
        }
    }

    boolean getUseGemstoneReturnRoutes() {
        return (Boolean) useGemstoneReturnRoutesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
    }

    boolean isBlockPosPrimary(BlockPos pos) {
        return !(this.getRoutesMode() && routeData instanceof MiningRoute) || (this.resolveCount() != 1 || !itemSet.contains(pos));
    }

    Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final Unit resolveActionCallback(Function0 action) {
        TickSchedulerUtils.waitUntil(TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isPrimaryEnabled), DurationKt.toDuration(5, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.onColdResetChecked(action)), ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.resolveActionCallbackPrimary(action)));
        return Unit.INSTANCE;
    }

    void resetStateSecondary() {
        GlaciteCommissionsMacroTasks.resetStateSecondary(this);
    }

    public static final Unit resolveGlacitecommissionsPigeon(Function0 action) {
        HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "glacitecommissions-pigeon", ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.onEmissaryInteractComplete(action)));
        return Unit.INSTANCE;
    }

    Number getMinPickobulusBlocks() {
        return (Number) minPickobulusBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getClientClass();
    }

    void processTargetCached() {
        this.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
        if (MinecraftAccessor.getInstance().hitResult != null && MinecraftAccessor.getInstance().hitResult.getType() == Type.ENTITY) {
            RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(new Rotation(Rotation.COMPANION.getRotationSecondary().getYaw(), 88.0F), 2.0F), new AimSettings(false, ((Runnable) GlaciteCommissionsMacroFeature::openTarget), ((Runnable) GlaciteCommissionsMacroFeature::interactWithCommissionEmissary)), false, 4, null);
        } else {
            Function0 action = GlaciteCommissionsMacroFeature::resolveTargetInternal;
            this.processActionCallback(((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.resolveGlacitecommissionsPigeon(action)));
        }
    }


    static final int resolveCountPrimary() {
        return MiningStatsFetcher.INSTANCE.getCountSecondary();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf947a0} ({@code Java_zip_nebula_client_IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    public static final boolean isBlockState(BlockState blockState) {
        return GlaciteCommissionsMacroTasks.isBlockState(blockState);
    }

    public static final Unit resolveActionCallbackPrimary(Function0 action) {
        enabled = false;
        primaryEnabled = false;
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit resolveGlacitecommissionsDrill() {
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, primaryIndex, "glacitecommissions-drill", null, 4, null);
        return Unit.INSTANCE;
    }

    public static final void logFailedTo() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to execute commission route");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }


    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }











    void processTargetResolved() {
        if (primaryCount != 1 && this.getRoutesMode() && this.getUseGemstoneReturnRoutes()) {
            this.processTargetChecked();
        } else {
            this.refreshGlaciteCommissionTarget();
            this.updateState(GlaciteCommissionsMacroFeature.Mode.DoCommission);
        }
    }

    @Override
    public boolean isInCriticalAction() {
        return this.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.DoCommission;
    }

    @Override
    public List getFeatureSettings() {
        return anchorBlocksModeSetting;
    }

    @Subscribe
    void onReceive(ChatEvent.Receive receive) {
        if (this.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.DoCommission) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (str.endsWith("Commission Complete! Visit the King to claim your rewards!") && !str.contains(":")) {
                TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetExtended));
            }
        }
    }

    public static final boolean isGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, BlockPos pos) {
        return glaciteCommissionsMacroFeature.isGlacite(pos);
    }

    public static final Unit resolveGlacitecommissionsPigeon() {
        HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "glacitecommissions-pigeon");
        HotbarSwapManager.INSTANCE.processCount(primaryIndex, true, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveGlacitecommissionsDrill));
        return Unit.INSTANCE;
    }

    public static final Unit resolveWarpCamp(Function0 action) {
        NebulaChatLogger.valueWithDefaults("/warp camp", false, 2, null);
        TickSchedulerUtils.waitUntil(TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isNearGlaciteCampfire), DurationKt.toDuration(3, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.resolveFailedTo(action)), ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.resolveActionCallback(action)));
        return Unit.INSTANCE;
    }

    void processTargetChecked() {
        GlaciteCommissionsMacroTasks.processTargetChecked(this);
    }

    boolean getAutoRefuel() {
        return (Boolean) autoRefuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    List resolveItemsPrimary() {
        return GlaciteCommissionsMacroTasks.resolveItemsPrimary(this);
    }

    public static final void logFailedExecute() {
        GlaciteCommissionsMacroTasks.logFailedExecute();
    }

    public static final boolean isHiddenUnlessUseGlaciteRoute() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    void processTargetFiltered() {
        targetEntity = null;
        fallbackEnabled = false;
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        value = null;
    }

    public static final boolean isOptimizeSpreadEnabled() {
        return INSTANCE.getShowHud();
    }

    public GlaciteCommissionsMacroFeature() {
        super("Glacite Commissions Macro", GlaciteCommissionsModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "coldThreshold", "getColdThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "disableOnMineshaft", "getDisableOnMineshaft()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoRodSwap", "getAutoRodSwap()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "rodSwapDelay", "getRodSwapDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoDrillSwap", "getAutoDrillSwap()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "fuelType", "getFuelType()I", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "usePickaxeAbility", "getUsePickaxeAbility()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "blueCheeseSwap", "getBlueCheeseSwap()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "minPickobulusBlocks", "getMinPickobulusBlocks()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "minManaPercent", "getMinManaPercent()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "routesMode", "getRoutesMode()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useGlaciteRoute", "getUseGlaciteRoute()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "glaciteRoute", "getGlaciteRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useTungstenRoute", "getUseTungstenRoute()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "tungstenRoute", "getTungstenRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useUmberRoute", "getUseUmberRoute()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "umberRoute", "getUmberRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useGemstoneRoutes", "getUseGemstoneRoutes()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useGemstoneReturnRoutes", "getUseGemstoneReturnRoutes()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Regex[] regexs = new Regex[] { new Regex("([\\w\\s']+) Gemstone Collector"), new Regex("(Glacite|Tungsten|Umber) Collector") };
        rotationDistanceThresholdSetting = CollectionsKt.listOf(regexs);
        Pair[] pairs = new Pair[4];
        BlockPos[] posArr = new BlockPos[] { new BlockPos(-2, 138, 437), new BlockPos(-68, 129, 407), new BlockPos(76, 121, 411) };
        pairs[0] = TuplesKt.to("Onyx", CollectionsKt.listOf(posArr));
        posArr = new BlockPos[] { new BlockPos(51, 116, 302), new BlockPos(-17, 133, 394), new BlockPos(11, 136, 366), new BlockPos(23, 127, 386), new BlockPos(9, 133, 412) };
        pairs[1] = TuplesKt.to("Aquamarine", CollectionsKt.listOf(posArr));
        posArr = new BlockPos[] { new BlockPos(-76, 119, 282), new BlockPos(91, 121, 397), new BlockPos(-62, 146, 300), new BlockPos(-74, 121, 458), new BlockPos(68, 143, 285), new BlockPos(95, 153, 287) };
        pairs[2] = TuplesKt.to("Peridot", CollectionsKt.listOf(posArr));
        posArr = new BlockPos[] { new BlockPos(-95, 144, 259), new BlockPos(-58, 143, 421), new BlockPos(37, 118, 386), new BlockPos(-47, 126, 411), new BlockPos(74, 150, 388), new BlockPos(94, 150, 327) };
        pairs[3] = TuplesKt.to("Citrine", CollectionsKt.listOf(posArr));
        preSelectNextSetting = MapsKt.mapOf(pairs);
        String[] miningToolNames = new String[] { "Drill", "Pickaxe", "Pickonimbus", "Bingonimbus", "Gemstone Gauntlet" };
        optimizeMiningSpreadSetting = CollectionsKt.listOf(miningToolNames);
        String[] fuelTypeNames = new String[] { "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel" };
        fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoRefuelCategory, 0, "Fuel Type", null, fuelTypeNames, null, null, 52, null);
        Iterable gemstoneTypes = preSelectNextSetting.keySet();
        Map gemstoneRoutes = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(gemstoneTypes, 10)), 16));
        for (Object gemstoneKey : gemstoneTypes) {
            String gemstoneName = (String) gemstoneKey;
            RouteOptionSetting routeOptionSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, gemstoneName + " Gemstone Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessUseTungstenRoute), null, 36, null);
            gemstoneRoutes.put(gemstoneKey, routeOptionSetting);
        }
        lookupMap = gemstoneRoutes;
        useGemstoneReturnRoutesDelegate = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Gemstone Return to Area Routes", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenInRoutesModeAlt), null, 20, null);
        Map gemstoneAreaRoutes = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(gemstoneTypes, 10)), 16));
        for (Object gemstoneKey : gemstoneTypes) {
            String gemstoneName = (String) gemstoneKey;
            RouteOptionSetting areaRouteSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, gemstoneName + " Gemstone Area Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isHiddenUnlessAutoHotm), null, 36, null);
            gemstoneAreaRoutes.put(gemstoneKey, areaRouteSetting);
        }
        primaryLookupMap = gemstoneAreaRoutes;
        clientClass = new WarpRoute("Glacite Commissions Return Back", "camp", SkyBlockProfileTracker.Stage.DWARVEN_MINES, CollectionsKt.emptyList());
        primaryClientClass = new AreaRequirement("Glacite Tunnels", ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::isInGlaciteTunnelsProfile));
        nestedState = INSTANCE.getSessionStats().getText("Commissions");
        primaryNestedState = INSTANCE.getSessionStats().getText("HOTM XP");
        uiState = ComposeStateUtils.mutableStateOf("");
        primaryUiState = ComposeStateUtils.mutableStateOf(0.0F);
        secondaryUiState = ComposeStateUtils.mutableStateOf(GlaciteCommissionsMacroFeature.Mode.Start);
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
        primaryCount = -1;
        currentGemstoneType = "";
        alternateCount = -1;
        currentRouteDisplayName = "";
        itemSet = SetsKt.emptySet();
        primaryItems = CollectionsKt.emptyList();
        entryCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        seenSet = new HashSet();
        alternateClientClass = new VeinClaimCache(((kotlin.jvm.functions.Function1) blockState -> GlaciteCommissionsMacroFeature.hasBlockState((BlockState) blockState)));
        fallbackClientClass = new VeinClaimCache(((kotlin.jvm.functions.Function1) blockState -> GlaciteCommissionsMacroFeature.isBlockState((BlockState) blockState)));
        primaryItemSet = SetsKt.emptySet();
        primaryEntryCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        itBelongsToAnotherPlayer = new GoldenGoblinCombatTask(INSTANCE.getMacroName());
        alternateItems = CollectionsKt.emptyList();
    }

    Number getRodSwapDelay() {
        return (Number) rodSwapDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public static final boolean isBlockStatePrimary(BlockState blockState) {
        return GlaciteCommissionsMacroTasks.isBlockStatePrimary(blockState);
    }

    public static final BlockPos getBlockPos() {
        return blockPos;
    }

    public static final Unit resolveTargetInternal() {
        TickSchedulerUtils.waitUntil(TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::hasState), DurationKt.toDuration(1, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetAlternate), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetFallback));
        return Unit.INSTANCE;
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xf947a0}
     * JNI Export: {@code Java_zip_nebula_client_IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl__00024obliqa}
     * Original Class: {@code zip/nebula/client/IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl}
     */
    private static native void $obliqa();

    public static final void interactWithCommissionEmissary() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if ((hitResult != null ? hitResult.getType() : null) != Type.ENTITY) {
            INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
        } else {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, true, null, null, null, null, null, null, 126, null);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetDirect));
        }
    }

    public static final boolean isHiddenUnlessAutoRefuel() {
        return !INSTANCE.getRoutesMode() || !INSTANCE.getUseGlaciteRoute();
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return primaryAnchorBlocksModeSetting;
    }

    public static final Unit onColdResetChecked(Function0 action) {
        if (MiningStatsFetcher.INSTANCE.getCountPrimary() == 0) {
            NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Could not detect cold reset text message!");
            enabled = false;
            primaryEnabled = false;
            action.invoke();
        } else {
            NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Something went wrong while trying to reset cold!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        }
        return Unit.INSTANCE;
    }

    boolean hasValidTargetEntity() {
        return GlaciteCommissionsMacroTasks.hasValidTargetEntity(this);
    }

    void logTarget() {
        NebulaChatLogger.logText(this.getMacroName(), "Mining target found, stopping dynamic walk");
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        activeJob = null;
        blockPos = null;
        primaryBlockPos = null;
        extendedEnabled = false;
    }

    BlockPos resolveBlockPos(BlockPos pos, Vec3 vec, BrokenBlockTracker brokenBlockTracker) {
        return GlaciteCommissionsMacroTasks.resolveBlockPos(this, pos, vec, brokenBlockTracker);
    }

    public static final boolean isHiddenUnlessCampfireEnabled() {
        return !INSTANCE.getRoutesMode();
    }

    public static final Unit resolveTargetDirect() {
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 126, null);
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
        return Unit.INSTANCE;
    }

    public static final boolean isBlockPos(BlockPos excludedPos, Vec3 eyePos, double maxDistance, BlockPos candidatePos, BlockState blockState) {
        return !Objects.equals(candidatePos, excludedPos) && WorldUtils.distanceFromBlockCenter(candidatePos, eyePos) < maxDistance && INSTANCE.isGlacite(candidatePos) && INSTANCE.isBlockPosAlt(candidatePos, eyePos);
    }

    boolean getUseUmberRoute() {
        return (Boolean) useUmberRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
    }

    boolean getAutoRodSwap() {
        return (Boolean) autoRodSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Subscribe
    void onReceiveAlt(ChatEvent.Receive receive) {
        if (enabled && !primaryEnabled) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (Objects.equals(str, "The warmth of the campfire reduced your \u2744 Cold to 0!")) {
                primaryEnabled = true;
            }
        }
    }

    boolean isBlockPosSecondary(BlockPos pos, BlockState blockState) {
        return GlaciteCommissionsMacroTasks.isBlockPosSecondary(this, pos, blockState);
    }

    public final String getTextPrimary() {
        State state = uiState;
        return (String) state.getValue();
    }

    public static final boolean isHiddenUnlessPickaxeAbility() {
        return !INSTANCE.getUsePickaxeAbility();
    }

    public static final Object resolveGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, BlockPos pos, Continuation continuation) {
        return glaciteCommissionsMacroFeature.resolveBlockPos(pos, continuation);
    }

    public static final Unit resolveTargetCached() {
        if (INSTANCE.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
            INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.DoCommission);
        }
        return Unit.INSTANCE;
    }

    public static final boolean isHiddenUnlessUmberRoutesMode() {
        return !INSTANCE.getRoutesMode() || !INSTANCE.getUseUmberRoute();
    }

    public static final void processBlockPos(BlockPos standPos, BlockPos targetBlockPos) {
        if (Objects.equals(blockPos, standPos) && Objects.equals(primaryBlockPos, targetBlockPos)) {
            if (goblinTarget.getBlockSelector().selectBestTarget() == null) {
                NebulaChatLogger.logText(INSTANCE.getMacroName(), "Nothing to mine from dynamic spot " + standPos + ", ignoring it");
                seenSet.add(standPos);
            }
            extendedEnabled = false;
            blockPos = null;
            primaryBlockPos = null;
        }
    }

    public static final boolean isGlaciteBlock(BlockPos pos, BlockState blockState) {
        return INSTANCE.isGlacite(pos);
    }

    public static final void setBlockPos(BlockPos pos) {
        blockPos = pos;
    }

    boolean getBlueCheeseSwap() {
        return (Boolean) blueCheeseSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    void processFactor(float floatVal) {
        MutableState state = primaryUiState;
        Float amount = floatVal;
        state.setValue(amount);
    }

    Number getFuelThreshold() {
        return (Number) fuelThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    void processActionCallbackPrimary(Function0 action) {
        enabled = true;
        primaryEnabled = false;
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, ((kotlin.jvm.functions.Function0) () -> GlaciteCommissionsMacroFeature.resolveWarpCamp(action)));
    }

    public static final boolean isInGlaciteTunnelsProfile() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
            String[] strs = new String[] { "Dwarven Base Camp", "Glacite Tunnels", "Fossil Research Center", "Great Glacite Lake" };
            if (SetsKt.setOf(strs).contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT())) {
                return true;
            }
        }
        return false;
    }

    public static final Unit resolveTargetResolved() {
        if (INSTANCE.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
            internalEnabled = false;
            INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.Start);
        }
        return Unit.INSTANCE;
    }

    public static final void logSettingState(GlaciteCommissionsMacroFeature.Mode mode) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Setting state back to " + mode);
        INSTANCE.updateState(mode);
    }

    public static final Unit resolveTargetChecked() {
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
        return Unit.INSTANCE;
    }

    public static final boolean isHiddenInRoutesModeAlt() {
        return !INSTANCE.getRoutesMode();
    }

    public static final BlockPos getPrimaryBlockPos() {
        return primaryBlockPos;
    }

    public static final Unit resolveTargetFiltered() {
        if (INSTANCE.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
            INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.GoToCommission);
        }
        return Unit.INSTANCE;
    }

    public static final ConfigurableBlockSelector getSecondaryClientClass() {
        return secondaryClientClass;
    }

    public static final boolean isNearGlaciteCampfire() {
        return Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), new BlockPos(0, 127, 200)) && PathfindingMapCache.INSTANCE.isActive();
    }

    boolean getAutoHotmUpgrader() {
        return (Boolean) autoHotmUpgraderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public static final Unit findFailedTo(String str) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to pathfind closer");
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.DoCommission);
        return Unit.INSTANCE;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf947a0} ({@code Java_zip_nebula_client_IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl}
     * @jniSymbol {@code IIIllllllIlllIIlIIlIlIIIIlllllIIIIlIllIllIIllIlllIllIIllIIlIlllI}
    */
    final native void refreshGlaciteCommissionTarget();

    NamedSettingOption getTungstenRoute() {
        return (NamedSettingOption) tungstenRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
    }

    public WarpRoute getClientClass() {
        return clientClass;
    }

    Vec3 resolvePosition() {
        if (this.getRoutesMode() && this.resolveCount() == 2 && routeData instanceof MiningRoute) {
            BlockPos pos = (BlockPos) CollectionsKt.firstOrNull(((MiningRoute) routeData).resolveItems(RouteExecutor.INSTANCE.getCount()));
            return pos != null ? WorldUtils.centerOf(pos) : null;
        } else {
            return null;
        }
    }

    public static final boolean isTargetBlockValid(GlaciteCommissionsMacroFeature glaciteCommissionsMacroFeature, BlockPos pos, BlockState blockState) {
        return glaciteCommissionsMacroFeature.isBlockPosSecondary(pos, blockState);
    }

    PathfindingEngine.SneakPolicy resolveTargetNormalized() {
        boolean flag = primaryCount == 0 ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak() : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
        if (!flag) {
            return PathfindingEngine.SneakPolicy.NEVER;
        } else {
            RouteWaypoint waypointNodePrimary = RouteExecutor.INSTANCE.getWaypointNodePrimary();
            return waypointNodePrimary != null && waypointNodePrimary.getPos().getY() < MinecraftAccessor.getPlayer().getBlockY() - 1 ? PathfindingEngine.SneakPolicy.NEVER : PathfindingEngine.SneakPolicy.ALWAYS;
        }
    }

    void processTargetBounded() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && MovementPathExecutor.INSTANCE.isRunning() && activeJob == null) {
            if (blockPos != null) {
                BlockPos standPos = blockPos;
                if (primaryBlockPos != null) {
                    BlockPos targetBlockPos = primaryBlockPos;
                    if (!(WorldUtils.distanceToBlockCenter(MinecraftAccessor.getPlayer().getEyePosition(), targetBlockPos) < 7.0)) {
                        activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new GlaciteCommissionsMacroAsyncTask(targetBlockPos, standPos, null));
                    }
                }
            }
        }
    }

    public static final Unit onEmissaryInteractComplete(Function0 action) {
        InputController.INSTANCE.rightClick();
        if (primaryIndex != null) {
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(1, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveGlacitecommissionsPigeon));
        }
        action.invoke();
        return Unit.INSTANCE;
    }

    @Subscribe
    void onReceiveExtra(ChatEvent.Receive receive) {
        GlaciteCommissionsMacroTasks.onReceiveExtra(this, receive);
    }

    void processTargetCompact() {
        if (this.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), this.getHotmMinUpgrades().intValue())) {
            this.updateState(GlaciteCommissionsMacroFeature.Mode.UpgradeHotm);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetBounded));
        } else {
            this.updateState(GlaciteCommissionsMacroFeature.Mode.GoToCommission);
        }
    }

    public static final Unit resolveTargetBounded() {
        if (INSTANCE.resolveTargetDetailed() != GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
            return Unit.INSTANCE;
        } else {
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetFiltered));
            return Unit.INSTANCE;
        }
    }

    boolean getUsePickaxeAbility() {
        return (Boolean) usePickaxeAbilitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public final float getFactor() {
        State state = primaryUiState;
        return ((Number) state.getValue()).floatValue();
    }

    boolean needsAutoDrillRefuel() {
        return GlaciteCommissionsMacroTasks.needsAutoDrillRefuel(this);
    }

    boolean isBlockPos(BlockPos targetPos, BlockPos standPos, BlockState blockState) {
        double standTopY = blockState.getCollisionShape(MinecraftAccessor.getLevel(), standPos).max(Axis.Y);
        Vec3 eyeFromStand = WorldUtils.offsetFromCorner(standPos, 0.5, standTopY + MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y - MinecraftAccessor.getPlayer().getY(), 0.5);
        double effectiveReach = secondaryNestedState.isMovement() ? Math.min(secondaryNestedState.getReach(), 4.5) : secondaryNestedState.getReach();
        double verticalDelta = (double) targetPos.getY() - eyeFromStand.y;
        return ((-4.0 <= verticalDelta) && (verticalDelta <= 3.0)) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, targetPos, effectiveReach, eyeFromStand, false, false, false, false, true, false, false, null, 1912, null) != null;
    }

    String resolveGemstoneCollector() {
        return switch(primaryCount) {
            case 0 ->
                currentGemstoneType + " Gemstone Collector";
            case 1 ->
                currentGemstoneType + " Collector";
            default ->
                "Unknown";
        };
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf947a0} ({@code Java_zip_nebula_client_IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIllllIllIIlllIIlIlIIIIllllIIIIIllIIIIlIllIIlIllIIIIllIIllllIIIl}
     * @jniSymbol {@code IIIIlIIlIlIIllllIlIIllIllllIIlIlIIIIllllllIlIIlIlIIlIIllIIIllIII}
    */
    final native void resetGlaciteCommissionState();

    Object resolveContinuation(Continuation continuation) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        return MiningVeinRouteSolver.solveVeinRouteAsync(eyePosition, MiningVeinRouteSolver.getItems(), secondaryClientClass, ((kotlin.jvm.functions.Function2) (pos, blockState) -> GlaciteCommissionsMacroFeature.isGlaciteBlock((BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function2) (pos, blockState) -> GlaciteCommissionsMacroFeature.computeDistance(eyePosition, (BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function3) (_a0, _a1, _a2) -> GlaciteCommissionsMacroFeature.resolveBlockPos((GlaciteCommissionsMacroFeature) (this), ((BlockPos) _a0), ((Vec3) _a1), ((zip.nebula.client.feature.mining.block.BrokenBlockTracker) _a2))), continuation);
    }


    public static final void tryStartHotmUpgrade() {
        if (INSTANCE.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), INSTANCE.getHotmMinUpgrades().intValue())) {
            INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.UpgradeHotm);
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature::resolveTargetResolved));
        } else {
            internalEnabled = false;
            INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.Start);
        }
    }

    boolean isTargetEntity(LivingEntity livingEntity, Vec3 vec, double doubleVal) {
        return livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity) && Objects.equals(livingEntity.getName().getString(), "Goblin ") && livingEntity.getBoundingBox().distanceToSqr(vec) <= doubleVal * doubleVal;
    }

    public static final Unit resolveTargetCompact() {
        INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.GoToCommission);
        return Unit.INSTANCE;
    }

    public static final Unit onRodSwapRightClick(Function0 action) {
        InputController.INSTANCE.rightClick();
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(INSTANCE.getRodSwapDelay().intValue(), action);
        return Unit.INSTANCE;
    }

    static final boolean isUmberOptimizeSpreadEnabled() {
        return GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getOptimizeMiningSpread();
    }

    public static final boolean isHiddenUnlessPickaxeAbilityAlt() {
        return !INSTANCE.getUsePickaxeAbility();
    }

    public static final Iterable resolveIterable(MiningTargetController miningTargetController) {
        return GlaciteCommissionsMacroTasks.resolveIterable(miningTargetController);
    }

    boolean getUseGemstoneRoutes() {
        return (Boolean) useGemstoneRoutesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
    }

    GlaciteCommissionsMacroFeature.Mode resolveTargetDetailed() {
        State state = secondaryUiState;
        return (GlaciteCommissionsMacroFeature.Mode) state.getValue();
    }

    public static final Unit resolveBlockPosAlt(BlockPos standPos, BlockPos targetBlockPos, String reason) {
        if (Objects.equals(blockPos, standPos) && Objects.equals(primaryBlockPos, targetBlockPos)) {
            seenSet.add(standPos);
            blockPos = null;
            primaryBlockPos = null;
        }
        return Unit.INSTANCE;
    }

    public static final boolean isHiddenInRoutesModeExtra() {
        return !INSTANCE.getRoutesMode();
    }


    public static final class Companion {

        public static final GlaciteCommissionsMacroFeature.Companion INSTANCE = new GlaciteCommissionsMacroFeature.Companion();

        public static final KProperty[] DELEGATED_PROPERTIES;

        public static final SettingCategory gemstonesMinerCategory = ConfigManager.getOrCreateCategoryWithDefaults(GlaciteCommissionsMacroFeature.INSTANCE.getParentModule().getConfigManager(), "Gemstones Miner", null, 2, null);

        public static final SliderSetting reachSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);

        public static final SliderSetting minerRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

        public static final ToggleSetting movementSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Movement", null, null, null, 28, null);

        public static final ToggleSetting sneakSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Sneak While Mining", null, null, null, 28, null);

        public static final ToggleSetting packetMiningSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Packet Mining", null, null, null, 28, null);

        public static final SliderSetting rotationDistanceThresholdSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature.Companion::isState), null, 356, null);

        public static final ToggleSetting preselectNextTargetSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Pre Select Next Target", null, null, null, 28, null);

        public static final ToggleSetting selectClosestRotationsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Select Closest Rotations", null, null, null, 28, null);

        public static final ToggleSetting killGoblinsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Kill Golden/Diamond Goblins", "Target goblins in reach while mining if they spawn.", null, null, 24, null);

        public static final ToggleSetting dontMineOnItemPlaceWaypointSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Don't Mine on Item Place Waypoint", null, null, null, 28, null);

        public static final ToggleSetting useWalkingRotationsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, true, "Use Walking Rotations during Route", null, null, null, 28, null);

        public static final DropdownSetting anchorBlocksModeDelegate;

        public static final ToggleSetting skipWaypointsWithoutAnchorsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Skip Waypoints without Anchors", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature.Companion::isAnchorBlocksEnabled), null, 20, null);

        public final boolean getUseWalkingRotations() {
            return (Boolean) useWalkingRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
        }

        public final boolean getDontMineOnItemPlaceWaypoint() {
            return (Boolean) dontMineOnItemPlaceWaypointSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
        }

        public final boolean getSkipWaypointsWithoutAnchors() {
            return (Boolean) skipWaypointsWithoutAnchorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
        }

        public static final boolean isState() {
            return !INSTANCE.getPacketMining();
        }

        public static final boolean isAnchorBlocksEnabled() {
            int anchorBlocksMode = INSTANCE.getAnchorBlocksMode();
            return (0 <= anchorBlocksMode) && (anchorBlocksMode < 2);
        }

        public final int getAnchorBlocksMode() {
            return ((Number) anchorBlocksModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue();
        }

        public final boolean getPreselectNextTarget() {
            return (Boolean) preselectNextTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
        }

        public final boolean getKillGoblins() {
            return (Boolean) killGoblinsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
        }

        public final boolean getPacketMining() {
            return (Boolean) packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
        }

        public final boolean getSneak() {
            return (Boolean) sneakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
        }

        static {
            KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "reach", "getReach()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "minerRotationDurationMultiplier", "getMinerRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "movement", "getMovement()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "sneak", "getSneak()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "packetMining", "getPacketMining()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "killGoblins", "getKillGoblins()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "dontMineOnItemPlaceWaypoint", "getDontMineOnItemPlaceWaypoint()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "useWalkingRotations", "getUseWalkingRotations()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "anchorBlocksMode", "getAnchorBlocksMode()I", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.Companion.class, "skipWaypointsWithoutAnchors", "getSkipWaypointsWithoutAnchors()Z", 0) };
            DELEGATED_PROPERTIES = kPropertys;
            SettingCategory settingCategory = gemstonesMinerCategory;
            String[] strs = new String[] { "None", "Blacklist", "Whitelist", "First Priority", "Last Priority" };
            anchorBlocksModeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Anchor Blocks Mode", null, strs, null, null, 52, null);
        }

        public final Number getReach() {
            return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
        }

        public final boolean getSelectClosestRotations() {
            return (Boolean) selectClosestRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
        }

        public final Number getMinerRotationDurationMultiplier() {
            return (Number) minerRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
        }

        public final Number getRotationDistanceThreshold() {
            return (Number) rotationDistanceThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
        }

        public final boolean getMovement() {
            return (Boolean) movementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
        }
    }

    

    public static final class GlaciteUmber {

        public static final GlaciteCommissionsMacroFeature.GlaciteUmber INSTANCE = new GlaciteCommissionsMacroFeature.GlaciteUmber();

        public static final KProperty[] DELEGATED_PROPERTIES;

        public static final SettingCategory glaciteUmberTungstenMinerCategory = ConfigManager.getOrCreateCategoryWithDefaults(GlaciteCommissionsMacroFeature.INSTANCE.getParentModule().getConfigManager(), "Glacite/Umber/Tungsten Miner", null, 2, null);

        public static final SliderSetting reachSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);

        public static final SliderSetting minerRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

        public static final ToggleSetting movementSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Movement", null, null, null, 28, null);

        public static final ToggleSetting sneakSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Sneak While Mining", null, null, null, 28, null);

        public static final ToggleSetting packetMiningSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Packet Mining", null, null, null, 28, null);

        public static final SliderSetting rotationDistanceThresholdSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature.GlaciteUmber::isPacketMiningDisabled), null, 356, null);

        public static final ToggleSetting preselectNextTargetSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Pre Select Next Target", null, null, null, 28, null);

        public static final ToggleSetting optimizeMiningSpreadSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, true, "Optimize Mining Spread", null, null, null, 28, null);

        public static final ToggleSetting miningSpreadHeatmapSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Mining Spread Heatmap", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature.GlaciteUmber::isState), null, 20, null);

        public static final ToggleSetting selectClosestRotationsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Select Closest Rotations", null, null, null, 28, null);

        public static final ToggleSetting killGoblinsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Kill Golden/Diamond Goblins", "Target goblins in reach while mining if they spawn.", null, null, 24, null);

        public static final ToggleSetting dontMineOnItemPlaceWaypointSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Don't Mine on Item Place Waypoint", null, null, null, 28, null);

        public static final ToggleSetting useWalkingRotationsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, true, "Use Walking Rotations during Route", null, null, null, 28, null);

        public static final DropdownSetting anchorBlocksModeDelegate;

        public static final ToggleSetting skipWaypointsWithoutAnchorsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Skip Waypoints without Anchors", null, ((kotlin.jvm.functions.Function0) GlaciteCommissionsMacroFeature.GlaciteUmber::isHiddenInRoutesMode), null, 20, null);

        public static final boolean isState() {
            return !INSTANCE.getOptimizeMiningSpread();
        }

        public final boolean getMiningSpreadHeatmap() {
            return (Boolean) miningSpreadHeatmapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
        }

        public final boolean getDontMineOnItemPlaceWaypoint() {
            return (Boolean) dontMineOnItemPlaceWaypointSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
        }

        public final boolean getSneak() {
            return (Boolean) sneakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
        }

        public static final boolean isPacketMiningDisabled() {
            return !INSTANCE.getPacketMining();
        }

        public final boolean getPreselectNextTarget() {
            return (Boolean) preselectNextTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
        }

        public final int getAnchorBlocksMode() {
            return ((Number) anchorBlocksModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13])).intValue();
        }

        public final boolean getUseWalkingRotations() {
            return (Boolean) useWalkingRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
        }

        public final Number getMinerRotationDurationMultiplier() {
            return (Number) minerRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
        }

        public final Number getRotationDistanceThreshold() {
            return (Number) rotationDistanceThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
        }

        public final boolean getMovement() {
            return (Boolean) movementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
        }

        public final boolean getSkipWaypointsWithoutAnchors() {
            return (Boolean) skipWaypointsWithoutAnchorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
        }

        public static final boolean isHiddenInRoutesMode() {
            int anchorBlocksMode = INSTANCE.getAnchorBlocksMode();
            return (0 <= anchorBlocksMode) && (anchorBlocksMode < 2);
        }

        public final boolean getPacketMining() {
            return (Boolean) packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
        }

        public final boolean getKillGoblins() {
            return (Boolean) killGoblinsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
        }

        static {
            KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "reach", "getReach()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "minerRotationDurationMultiplier", "getMinerRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "movement", "getMovement()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "sneak", "getSneak()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "packetMining", "getPacketMining()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "optimizeMiningSpread", "getOptimizeMiningSpread()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "miningSpreadHeatmap", "getMiningSpreadHeatmap()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "killGoblins", "getKillGoblins()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "dontMineOnItemPlaceWaypoint", "getDontMineOnItemPlaceWaypoint()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "useWalkingRotations", "getUseWalkingRotations()Z", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "anchorBlocksMode", "getAnchorBlocksMode()I", 0), new PropertyReference1Impl(GlaciteCommissionsMacroFeature.GlaciteUmber.class, "skipWaypointsWithoutAnchors", "getSkipWaypointsWithoutAnchors()Z", 0) };
            DELEGATED_PROPERTIES = kPropertys;
            SettingCategory settingCategory = glaciteUmberTungstenMinerCategory;
            String[] strs = new String[] { "None", "Blacklist", "Whitelist", "First Priority", "Last Priority" };
            anchorBlocksModeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Anchor Blocks Mode", null, strs, null, null, 52, null);
        }

        public final boolean getSelectClosestRotations() {
            return (Boolean) selectClosestRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
        }

        public final boolean getOptimizeMiningSpread() {
            return (Boolean) optimizeMiningSpreadSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
        }

        public final Number getReach() {
            return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
        }
    }


    public static enum Mode {

        Start,
        OpenCommissions,
        CheckOutCommissions,
        UpgradeHotm,
        GoToCommission,
        DoCommission,
        Idle;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }








   public final static class HudComposable {
      public static final GlaciteCommissionsMacroFeature.HudComposable INSTANCE = new GlaciteCommissionsMacroFeature.HudComposable();
      public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(-2130750069, false, ((kotlin.jvm.functions.Function2) (composer, number) -> GlaciteCommissionsMacroFeature.HudComposable.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableLambda() {
         return composableLambda;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            GlaciteCommissionsHud.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
