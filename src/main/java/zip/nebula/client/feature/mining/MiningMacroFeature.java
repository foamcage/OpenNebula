package zip.nebula.client.feature.mining;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.SkyBlockEvents.PickaxeAbilityEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.module.mining.MiningModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.CoroutineUtils;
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
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockTargetFilter;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
import zip.nebula.client.feature.mining.commissions.GlaciteLanternPlacer;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.AbstractHeldItemAction;
import zip.nebula.client.feature.mining.core.MiningSessionController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.core.PristineDropTracker;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftCampfireTask;
import zip.nebula.client.feature.mining.vein.solver.MiningVeinController;
import zip.nebula.client.feature.mining.vein.solver.SiteMiningSession;
import zip.nebula.client.feature.mining.vein.solver.VeinBreakBatch;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
public final class MiningMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final MiningMacroFeature INSTANCE = new MiningMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final SettingCategory minerCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Miner", null, 2, null);

    public static final SettingCategory routeCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Route", null, 2, null);

    public static final SettingCategory returnBackCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Return Back", null, 2, null);

    public static final KeybindSetting toggleMiningMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Mining Macro", "Assign a key to toggle the Mining Macro", ((kotlin.jvm.functions.Function1) boolVal -> MiningMacroFeature.onEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue())), null, null, 48, null);

    public static final DropdownSetting miningTargetDelegate;

    public static final StringListSetting customTargetsDelegate;

    public static final KeybindSetting addBlockIdSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputConstants.UNKNOWN, "Add Block ID", null, ((kotlin.jvm.functions.Function1) boolVal -> MiningMacroFeature.onEnabledPrimary(((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadySecondary), null, 36, null);

    public static final OrderableMultiSelectSetting pureOresSelectorDelegate;

    public static final OrderableMultiSelectSetting gemstonesSelectorDelegate;

    public static final ToggleSetting killGoblinsDelegate;

    public static final SliderSetting reachDelegate;

    public static final SliderSetting rotationDurationMultiplierDelegate;

    public static final ToggleSetting movementDelegate;

    public static final ToggleSetting sneakDelegate;

    public static final MacroTravelSettings macroTravel;

    public static final ToggleSetting packetMiningDelegate;

    public static final SliderSetting rotationDistanceThresholdDelegate;

    public static final ToggleSetting preselectNextTargetDelegate;

    public static final ToggleSetting optimizeMiningSpreadDelegate;

    public static final ToggleSetting miningSpreadHeatmapDelegate;

    public static final ToggleSetting selectClosestRotationsDelegate;

    public static final ToggleSetting msbOnTopazDelegate;

    public static final SettingCategory coldManagement;

    public static final ToggleSetting coldManagementDelegate;

    public static final SliderSetting coldThresholdDelegate;

    public static final ToggleSetting useCampfireDelegate;

    public static final SettingCategory heatManagement;

    public static final ToggleSetting heatManagementDelegate;

    public static final SliderSetting heatTriggerDelegate;

    public static final SliderSetting heatBottleCountDelegate;

    public static final ToggleSetting routeModeDelegate;

    public static final ToggleSetting dynamicModeDelegate;

    public static final ToggleSetting stayOnSameYDelegate;

    public static final SliderSetting skipMinedVeinsDelegate;

    public static final RouteOptionSetting selectedMiningRouteDelegate;

    public static final ToggleSetting renderRouteDelegate;

    public static final ToggleSetting dontMineOnItemPlaceWaypointDelegate;

    public static final DropdownSetting anchorBlocksModeDelegate;

    public static final ToggleSetting skipWaypointsWithoutAnchorsDelegate;

    public static final SliderSetting etherwarpRotationDurationMultiplierDelegate;

    public static final SliderSetting itemPlaceRotationDurationMultiplierDelegate;

    public static final ToggleSetting useWalkingRotationsDelegate;

    public static final RouteOptionSetting configuredReturnBackRouteDelegate;

    public static final String LABEL;

    public static final SettingCategory autoRefuel;

    public static final ToggleSetting autoRefuelDelegate;

    public static final SliderSetting fuelThresholdDelegate;

    public static final DropdownSetting fuelTypeDelegate;

    public static final ToggleSetting autoBuyFuelDelegate;

    public static final MithrilGourmandHandler.MithrilGourmandEntry context;

    public static final SettingCategory autoHOTMUpgrader;

    public static final ToggleSetting autoHotmUpgraderDelegate;

    public static final SliderSetting hotmMinUpgradesDelegate;

    public static final CustomPlanSetting hOTMPlanner;

    public static final SettingCategory pickaxeAbility;

    public static final ToggleSetting usePickaxeAbilityDelegate;

    public static final ToggleSetting blueCheeseSwapDelegate;

    public static final SliderSetting minPickobulusBlocksDelegate;

    public static final SliderSetting minManaPercentDelegate;

    public static final ToggleSetting placeDeployableDelegate;

    public static final SettingCategory profitTracker;

    public static final SliderSetting pristine;

    public static final DropdownSetting gemstoneTypeDelegate;

    public static final ToggleSetting forceNPCDelegate;

    public static final ToggleSetting showHudDelegate;

    public static final List miningStats;

    public static Integer index;

    public static MiningRoute miningRoute;

    public static RouteBase contextPrimary;

    public static BlockTargetFilter contextSecondary;

    public static BlockMiningController.MiningSettings contextFallback;

    public static Set itemSet;

    public static SkyBlockProfileTracker.Stage contextExtra;

    public static boolean enabled;

    public static boolean ENABLED;

    public static boolean enabledPrimary;

    public static boolean ENABLED_PRIMARY;

    public static LivingEntity entity;

    public static boolean enabledSecondary;

    public static RotationHandle contextAux;

    public static Double score;

    public static final GoldenGoblinCombatTask itBelongsToAnotherPlayer;

    public static boolean ENABLED_SECONDARY;

    public static BlockPos BLOCK_POS;

    public static BlockPos BLOCK_POS_PRIMARY;

    public static Job activeJob;

    public static final MiningVeinController miningVeinController;

    public static final SiteMiningSession siteMiningSession;

    public static int count;

    public static final List items;

    public static VeinBreakBatch contextNext;

    public static RotationHandle contextAlt;

    public static int tickCounter;

    public static TimeMark timeMark;

    public static Integer indexPrimary;

    public static GlaciteLanternPlacer.MiningDeployableEntry contextActive;

    public static MineshaftCampfireTask mineshaftCampfireTask;

    public static MiningTargetController contextCached;

    public static Double scorePrimary;

    public static List itemsPrimary;

    public static boolean ENABLED_FALLBACK;

    public static boolean ENABLED_EXTRA;

    public static boolean enabledFallback;

    public static final Cache cache;

    public static final HashSet seenSet;

    public static final VeinClaimCache contextPending;

    public static volatile Set itemSetPrimary;

    public static BlockPos blockPos;

    public static final Cache cachePrimary;

    public static final List itemsSecondary;

    public static final Set itemSetSecondary;

    public static final Unit onBlockPos(BlockPos pos) {
        cache.put(pos, Unit.INSTANCE);
        return Unit.INSTANCE;
    }

    public static PathfindingEngine.SneakPolicy computeContext(MiningMacroFeature miningMacroFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = miningMacroFeature.getSneak();
        }
        return miningMacroFeature.resolveContextForEnabled(flag);
    }

    @Subscribe
    void onReceive(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!this.getAutoRefuel() && !MineshaftHostBridgeFeature.INSTANCE.isEntry() && AutoDrillRefuelTask.INSTANCE.canHandleLabel(str)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            itBelongsToAnotherPlayer.applyText(str);
            if (ENABLED_FALLBACK && !ENABLED_EXTRA) {
                if (Objects.equals(str, "The warmth of the campfire reduced your \u2744 Cold to 0!")) {
                    ENABLED_EXTRA = true;
                }
            }
        }
    }

    boolean isReady() {
        int miningTarget = this.getMiningTarget();
        if (!(1 <= miningTarget) || (miningTarget >= 6)) {
            miningTarget = this.getMiningTarget();
            if (!(7 <= miningTarget) || (miningTarget >= 14)) {
                return false;
            }
        }
        return true;
    }

    public static final Unit onFunction(Function0 action) {
        ENABLED_FALLBACK = false;
        ENABLED_EXTRA = false;
        action.invoke();
        return Unit.INSTANCE;
    }

    NamedSettingOption getConfiguredReturnBackRoute() {
        return (NamedSettingOption) configuredReturnBackRouteDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[35]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd1be0} ({@code Java_zip_nebula_client_lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI}
     * @jniSymbol {@code IlIllIlllIllllIIlIIIIlllIllIlIlllllIlllIllIIllllIIlllIIlIIIIllIl}
    */
    final native boolean evaluateNativeState();

    public static final Unit onEnabled(boolean shouldWarpCamp, boolean waitForColdReset, Function0 action) {
        if (shouldWarpCamp) {
            NebulaChatLogger.valueWithDefaults("/warp camp", false, 2, null);
        }
        TickSchedulerUtils.waitUntil(TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyPrimary), DurationKt.toDuration(3, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.onEnabled(waitForColdReset, action)), ((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.onEnabledPrimary(waitForColdReset, action)));
        return Unit.INSTANCE;
    }

    public static final boolean isReadyPrimary() {
        return Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), new BlockPos(0, 127, 200)) && PathfindingMapCache.INSTANCE.isActive();
    }

    public static final void updateState() {
        MiningMacroTasks.updateState();
    }

    Number getReach() {
        return (Number) reachDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    void applyMineshaftCampfireTask(MineshaftCampfireTask campfireTask) {
        MiningMacroTasks.applyMineshaftCampfireTask(this, campfireTask);
    }

    public static final double resolveDistanceForVec(Vec3 vec, BlockPos pos, BlockState blockState) {
        return WorldUtils.distanceFromBlockCenter(pos, vec) + Math.abs((double) pos.getY() - vec.y) * (double) 2;
    }

    Number getMinPickobulusBlocks() {
        return (Number) minPickobulusBlocksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[44]);
    }

    Number getSkipMinedVeins() {
        return (Number) skipMinedVeinsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
    }

    boolean getMiningSpreadHeatmap() {
        return (Boolean) miningSpreadHeatmapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public final boolean getBlueCheeseSwap() {
        return (Boolean) blueCheeseSwapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[43]);
    }

    void applyEnabled(boolean shouldWarpCamp, boolean waitForColdReset, Function0 action) {
        ENABLED_FALLBACK = true;
        ENABLED_EXTRA = false;
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, ((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.onEnabled(shouldWarpCamp, waitForColdReset, action)));
    }

    public static final boolean isInactive() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    public static final boolean isReadySecondary() {
        return INSTANCE.getMiningTarget() != 0;
    }

    boolean canHandleBlockPos(BlockPos pos) {
        if (scorePrimary != null) {
            double value = scorePrimary;
            return pos.getY() > this.resolveCountForDistance(value);
        } else {
            return true;
        }
    }

    boolean canHandleBlockState(BlockState blockState) {
        return (contextSecondary != null) && (contextSecondary.matchesBlockState(blockState));
    }

    public static final void setActiveJob(Job job) {
        activeJob = job;
    }

    public static final boolean matchesBlockPos(BlockPos pos, BlockState blockState) {
        return INSTANCE.canHandleBlockPosSecondary(pos);
    }

    int[] getGemstonesSelector() {
        return (int[]) gemstonesSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final double resolveDistanceForBlockState(BlockState blockState) {
        int miningTarget = INSTANCE.getMiningTarget();
        return ((1 <= miningTarget) && (miningTarget < 5)) ? MiningTargetProfiles.INSTANCE.scoreMithrilState(blockState, INSTANCE.getMiningTarget() == 2 || INSTANCE.getMiningTarget() == 4, INSTANCE.getMiningTarget() >= 3) : 0.0;
    }

    Number getEtherwarpRotationDurationMultiplier() {
        return (Number) etherwarpRotationDurationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
    }

    public static final BlockPos getBLOCK_POS_PRIMARY() {
        return BLOCK_POS_PRIMARY;
    }

    @Override
    public List getEventSubscribers() {
        return items;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    public static final Unit onBlockPos(BlockPos standPos, BlockPos targetBlockPos, String reason) {
        if (Objects.equals(BLOCK_POS, standPos) && Objects.equals(BLOCK_POS_PRIMARY, targetBlockPos)) {
            seenSet.add(standPos);
            BLOCK_POS = null;
            BLOCK_POS_PRIMARY = null;
        }
        return Unit.INSTANCE;
    }

    public static final boolean matchesMiningMacroFeature(MiningMacroFeature miningMacroFeature, BlockPos pos, BlockState blockState) {
        return miningMacroFeature.canHandleBlockPosSecondary(pos, blockState);
    }

    LivingEntity getEntity() {
        return MiningMacroTasks.getEntity(this);
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        RouteExecutor.INSTANCE.processTarget();
        cache.invalidateAll();
        seenSet.clear();
        cachePrimary.invalidateAll();
        itBelongsToAnotherPlayer.resetState();
    }

    public static final void processEnabled(boolean flag) {
        if (flag) {
            MineshaftHostBridgeFeature.INSTANCE.setSecondaryEntry(INSTANCE);
        } else if (INSTANCE.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hOTMPlanner.getValue()).getHotmPlan(), INSTANCE.getHotmMinUpgrades().intValue())) {
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hOTMPlanner.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) MiningMacroFeature::onHotmUpgradeFinished));
        } else {
            ENABLED = true;
        }
    }

    public static final Unit runCallback() {
        ENABLED = true;
        return Unit.INSTANCE;
    }

    public static final boolean isReadyFallback() {
        return INSTANCE.getMiningTarget() != 6;
    }

    @Subscribe
    void onStart(ClientTickEvent.Start start) {
        MiningMacroTasks.onStart(this, start);
    }

    public static final Unit onColdResetChecked(Function0 action) {
        if (MiningStatsFetcher.INSTANCE.getCountPrimary() == 0) {
            NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Could not detect cold reset text message!");
            ENABLED_FALLBACK = false;
            ENABLED_EXTRA = false;
            action.invoke();
        } else {
            NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Something went wrong while trying to reset cold!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        }
        return Unit.INSTANCE;
    }

    static final int getCount() {
        return MiningStatsFetcher.INSTANCE.getCountSecondary();
    }

    boolean getStayOnSameY() {
        return (Boolean) stayOnSameYDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
    }

    void setCustomTargets(List list) {
        customTargetsDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[1], list);
    }

    public static final BlockPos computeBlockPos(MiningMacroFeature miningMacroFeature, BlockPos pos, Vec3 vec, BrokenBlockTracker brokenBlockTracker) {
        return miningMacroFeature.transformBlockPos(pos, vec, brokenBlockTracker);
    }

    Number getItemPlaceRotationDurationMultiplier() {
        return (Number) itemPlaceRotationDurationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[33]);
    }

    Number getColdThreshold() {
        return (Number) coldThresholdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    Number getHeatTrigger() {
        return (Number) heatTriggerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
    }

    boolean isReadyExtra() {
        return MiningMacroTasks.isReadyExtra(this);
    }

    public static final boolean isReadyAux() {
        return INSTANCE.isReadySnapshot();
    }

    public static final void updateStatePrimary() {
        MiningMacroTasks.updateStatePrimary();
    }

    boolean getPreselectNextTarget() {
        return (Boolean) preselectNextTargetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }


    public static AutoDrillRefuelTask.Settings computeContextAlt(MiningMacroFeature miningMacroFeature, Runnable task, int idx, Object obj) {
        if ((idx & 1) != 0) {
            task = null;
        }
        return miningMacroFeature.resolveContextForTask(task);
    }

    public static final Object executeAsync(MiningMacroFeature miningMacroFeature, Continuation continuation) {
        return miningMacroFeature.executeAsync(continuation);
    }

    public final String getLabel() {
        if (!this.getRouteMode() && !this.getDynamicMode()) {
            return "it mines in place (no Route Mode, no Dynamically Scan Nearby Veins)";
        } else {
            RouteExecutor.INSTANCE.stopTask();
            RouteExecutor.INSTANCE.processTarget();
            ENABLED_PRIMARY = false;
            this.applyEnabled(false, false, ((kotlin.jvm.functions.Function0) MiningMacroFeature::runCallbackSecondary));
            return null;
        }
    }

    public static final boolean matchesBlockState(BlockState blockState) {
        return (contextSecondary != null) && (contextSecondary.matchesBlockState(blockState));
    }

    boolean canHandleBlockPos(BlockPos pos, BlockState blockState) {
        if (scorePrimary == null) {
            return true;
        } else {
            VoxelShape collisionShape = blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos);
            return this.canHandleDistance((double) pos.getY() + (collisionShape.isEmpty() ? 0.0 : collisionShape.max(Axis.Y)));
        }
    }

    void updateStateSecondary() {
        entity = null;
        enabledSecondary = false;
        if (contextAux != null) {
            contextAux.processTarget();
        }
        contextAux = null;
        score = null;
    }

    boolean getRenderRoute() {
        return (Boolean) renderRouteDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
    }

    public static final void setBLOCK_POS(BlockPos pos) {
        BLOCK_POS = pos;
    }

    public final int getMiningTarget() {
        return ((Number) miningTargetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    public static final double getDistance() {
        return INSTANCE.getSkipMinedVeins().doubleValue();
    }

    public static final void updateStateFallback() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
    }

    public static final boolean matchesMiningMacroFeature(MiningMacroFeature miningMacroFeature, BlockPos pos) {
        return miningMacroFeature.canHandleBlockPosSecondary(pos);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[50]);
    }

    public static final void processBlockPos(BlockPos standPos, BlockPos targetBlockPos) {
        if (Objects.equals(BLOCK_POS, standPos) && Objects.equals(BLOCK_POS_PRIMARY, targetBlockPos)) {
            if (contextCached.getBlockSelector().selectBestTarget() == null) {
                NebulaChatLogger.logText(INSTANCE.getMacroName(), "Nothing to mine from dynamic spot " + standPos + ", ignoring it");
                seenSet.add(standPos);
            }
            ENABLED_SECONDARY = false;
            BLOCK_POS = null;
            BLOCK_POS_PRIMARY = null;
        }
    }

    boolean getHeatManagement() {
        return (Boolean) heatManagementDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
    }

    boolean getSelectClosestRotations() {
        return (Boolean) selectClosestRotationsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    public static final boolean isInactivePrimary() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    Object executeAsyncAlt(BlockPos targetPos, Continuation continuation) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        double maxDistance = WorldUtils.distanceFromBlockCenter(targetPos, eyePosition) - (double) 6;
        return MiningVeinRouteSolver.solveVeinRouteAsync(eyePosition, CollectionsKt.listOf(Double.valueOf(12.0)), contextSecondary, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningMacroFeature.matchesBlockPos(targetPos, eyePosition, maxDistance, (BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningMacroFeature.resolveDistanceForVecPrimary(eyePosition, (BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function3) (_a0, _a1, _a2) -> MiningMacroFeature.computeBlockPos((MiningMacroFeature) (this), ((BlockPos) _a0), ((Vec3) _a1), ((zip.nebula.client.feature.mining.block.BrokenBlockTracker) _a2))), continuation);
    }

    public static final boolean matchesRotation(Rotation rotation) {
        return !INSTANCE.getContextSecondaryAlt().isAimedAtTarget(rotation);
    }

    Object executeAsync(Continuation continuation) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        return MiningVeinRouteSolver.solveVeinRouteAsync(eyePosition, MiningVeinRouteSolver.getItems(), contextSecondary, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningMacroFeature.matchesBlockPos((BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningMacroFeature.resolveDistanceForVec(eyePosition, (BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function3) (_a0, _a1, _a2) -> MiningMacroFeature.computeBlockPos((MiningMacroFeature) (this), ((BlockPos) _a0), ((Vec3) _a1), ((zip.nebula.client.feature.mining.block.BrokenBlockTracker) _a2))), continuation);
    }

    public final String getLabelPrimary() {
        return contextExtra != SkyBlockProfileTracker.Stage.DWARVEN_MINES ? "not mining in the Dwarven Mines" : (ENABLED_FALLBACK ? "warping to the camp" : (!ENABLED ? "a service is running" : (PickaxeAbilityManager.INSTANCE.isStateSecondary() ? "using the pickaxe ability" : (MithrilGourmandHandler.INSTANCE.isRunning() ? "Auto Gourmand" : (AutoHotmUpgrader.INSTANCE.isRunning() ? "upgrading HOTM" : (MinecraftAccessor.getInstance().gui.screen() != null ? "a screen is open" : null))))));
    }

    boolean canHandleEntity(LivingEntity livingEntity, Vec3 vec, double doubleVal) {
        return this.canHandleEntity(livingEntity) && livingEntity.getBoundingBox().distanceToSqr(vec) <= doubleVal * doubleVal;
    }

    boolean canHandleBlockPosPrimary(BlockPos pos, BlockState blockState) {
        return MiningMacroTasks.canHandleBlockPosPrimary(this, pos, blockState);
    }

    public static final boolean isReadyNext() {
        return INSTANCE.isReadySnapshot() || !INSTANCE.isReady();
    }

    boolean canHandleDistance(double doubleVal) {
        if (scorePrimary != null) {
            double value = scorePrimary;
            return Math.abs(doubleVal - value) < 0.5;
        } else {
            return true;
        }
    }


    boolean getMsbOnTopaz() {
        return (Boolean) msbOnTopazDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd1be0} ({@code Java_zip_nebula_client_lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();

    @Subscribe
    void onRender3DEvent(Render3DEvent render3DEvent) {
        MiningMacroTasks.onRender3DEvent(this, render3DEvent);
    }



    @Override
    public String getNoReturnReason() {
        return LABEL;
    }

    @Override
    public void clearRuntimeState() {
        MiningMacroTasks.clearRuntimeState(this);
    }

    List getCustomTargets() {
        return (List) customTargetsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe(priority = 169)
    void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (ENABLED_FALLBACK) {
            warpOutFailsafeEvent.cancel();
        }
    }

    boolean isReadyAlt() {
        return MiningMacroTasks.isReadyAlt(this);
    }

    public static final boolean isReadyActive() {
        return INSTANCE.isReadySnapshot() || !INSTANCE.getOptimizeMiningSpread() || !INSTANCE.isReady();
    }

    Vec3 resolveVecForEntity(LivingEntity livingEntity, Vec3 vec, double doubleVal) {
        return MiningMacroTasks.resolveVecForEntity(this, livingEntity, vec, doubleVal);
    }

    public static final boolean isReadyCached() {
        return INSTANCE.getMiningTarget() != 6;
    }

    Number getHotmMinUpgrades() {
        return (Number) hotmMinUpgradesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[41]);
    }

    int resolveCountForDistance(double doubleVal) {
        return (int) Math.floor(doubleVal - 0.001);
    }

    public static final boolean isReadyPending() {
        int miningTarget = INSTANCE.getMiningTarget();
        return !(6 <= miningTarget) || (miningTarget >= 14);
    }

    public static final boolean matchesMiningMacroFeatureAlt(MiningMacroFeature miningMacroFeature, BlockPos pos, Vec3 vec) {
        return miningMacroFeature.canHandleBlockPosAlt(pos, vec);
    }

    boolean getUsePickaxeAbility() {
        return (Boolean) usePickaxeAbilityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[42]);
    }

    void updateStateExtra() {
        itBelongsToAnotherPlayer.processTarget();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopTask();
        RouteExecutor.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.resetState();
        this.getContextSecondaryAlt().cancelActiveRotation();
    }

    public static final boolean matchesMiningMacroFeaturePrimary(MiningMacroFeature miningMacroFeature, BlockPos pos, BlockState blockState) {
        return miningMacroFeature.canHandleBlockPosFallback(pos, blockState);
    }

    public static final double scoreMiningBlockState(BlockState blockState) {
        int miningTarget = INSTANCE.getMiningTarget();
        return ((1 <= miningTarget) && (miningTarget < 5)) ? MiningTargetProfiles.INSTANCE.scoreMithrilState(blockState, INSTANCE.getMiningTarget() == 2 || INSTANCE.getMiningTarget() == 4, INSTANCE.getMiningTarget() >= 3) : 0.0;
    }

    boolean isReadyCurrent() {
        if (this.getAutoHotmUpgrader() && (contextCached != null ? contextCached.getCurrentTarget() : null) == null && !BlockMiningController.INSTANCE.isRunning() && !BlockMiningController.INSTANCE.isReadyPrimary() && !enabledPrimary && !ENABLED_SECONDARY && !this.getContextSecondaryAlt().isActivelyMining() && !RouteExecutor.INSTANCE.isRunning() && !PathfindingEngine.INSTANCE.hasPathfindingEngine() && !EtherwarpExecutorTask.INSTANCE.isRunning() && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && MinecraftAccessor.getInstance().gui.screen() == null && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hOTMPlanner.getValue()).getHotmPlan(), this.getHotmMinUpgrades().intValue())) {
            ENABLED = false;
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            InputController.INSTANCE.releaseAllInputs();
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hOTMPlanner.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) MiningMacroFeature::runCallback));
            return true;
        } else {
            return false;
        }
    }

    public static final boolean isInactiveSecondary() {
        return !INSTANCE.getRouteMode();
    }

    public static Vec3 computeVec(MiningMacroFeature miningMacroFeature, LivingEntity livingEntity, Vec3 vec, double doubleVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            vec = MinecraftAccessor.getPlayer().getEyePosition();
        }
        if ((idx & 4) != 0) {
            doubleVal = MinecraftAccessor.getPlayer().entityInteractionRange();
        }
        return miningMacroFeature.resolveVecForEntity(livingEntity, vec, doubleVal);
    }

    public static final void resetMiningAndRouteControllers() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.applyEnabled(!INSTANCE.getSneak() && !INSTANCE.isReadySnapshot());
        BlockMiningController.INSTANCE.stopTask();
        RouteExecutor.INSTANCE.stopTask();
    }

    boolean getAutoHotmUpgrader() {
        return (Boolean) autoHotmUpgraderDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[40]);
    }

    Number getFuelThreshold() {
        return (Number) fuelThresholdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[37]);
    }

    public static final boolean isReadyInitial() {
        if (INSTANCE.getColdManagement()) {
            int miningTarget = INSTANCE.getMiningTarget();
            if ((6 <= miningTarget) && (miningTarget < 14)) {
                return false;
            }
        }
        return true;
    }

    boolean getAutoBuyFuel() {
        return (Boolean) autoBuyFuelDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[39]);
    }

    @Override
    public boolean shouldReturnBack() {
        return !(MineshaftHostBridgeFeature.INSTANCE.isEntry()) && ((MithrilGourmandHandler.INSTANCE.isRunning() ? MithrilGourmandHandler.INSTANCE.isReadyPrimary() : ENABLED && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && !MiningStatsFetcher.INSTANCE.isEnabledAux() && !enabledPrimary));
    }

    boolean getRouteMode() {
        return (Boolean) routeModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
    }

    Number getRotationDistanceThreshold() {
        return (Number) rotationDistanceThresholdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    boolean canHandleBlockPosPrimary(BlockPos pos) {
        BlockPathTarget blockPathTarget = SpatialTargetFactory.fromBlockPos(pos);
        Pair pair = PathGeometryHelper.INSTANCE.snapToWalkableSurface(blockPathTarget.getTargetPosition());
        Vec3 snappedPos = (Vec3) pair.component1();
        Vec3 supportNormal = (Vec3) pair.component2();
        PathResult pathResult = PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, PathGeometryHelper.INSTANCE.getSnappedStartPos(), snappedPos, DurationKt.toDuration(50, DurationUnit.MILLISECONDS), null, supportNormal, false, false, 72, null);
        return pathResult != null;
    }

    public static final Job getActiveJob() {
        return activeJob;
    }

    @Override
    public void onReturned() {
        this.updateStateDerived();
    }

    void updateStateNext() {
        if (BLOCK_POS != null) {
            BlockPos standPos = BLOCK_POS;
            if (BLOCK_POS_PRIMARY != null) {
                BlockPos targetBlockPos = BLOCK_POS_PRIMARY;
                Vec3 targetCenter = WorldUtils.centerOf(targetBlockPos);
                WalkSettings walkSettings = new WalkSettings(computeContext(this, false, 1, null));
                Runnable task = () -> MiningMacroFeature.processBlockPos(standPos, targetBlockPos);
                PathfindingEngine.Settings settings = new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MiningMacroFeature.onBlockPos(standPos, targetBlockPos, (java.lang.String) str)), 1.0, targetCenter, walkSettings);
                PathfindingEngine.INSTANCE.handlePathOptions(SpatialTargetFactory.fromBlockPos(standPos), this.getTravelConfig(), settings);
            }
        }
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleMiningMacroSetting;
    }

    public static final boolean isReadyFinal() {
        return INSTANCE.isReadySnapshot();
    }

    public static final Unit onHotmUpgradeFinished() {
        ENABLED = true;
        return Unit.INSTANCE;
    }

    public static final boolean isInactiveFallback() {
        return !INSTANCE.getRouteMode();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd1be0} ({@code Java_zip_nebula_client_lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    public static final boolean isReadyLocal() {
        return INSTANCE.isReadySnapshot() && !INSTANCE.getKillGoblins();
    }

    boolean isReadyShared() {
        return MiningMacroTasks.isReadyShared(this);
    }

    boolean getUseCampfire() {
        return (Boolean) useCampfireDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public static final boolean isReadyScoped() {
        return INSTANCE.getShowHud();
    }

    public final Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public final void updateStateAlt() {
        this.clearRuntimeState();
        ENABLED = false;
        enabledFallback = true;
    }

    public final boolean canHandleDistance(double doubleVal, Function1 callback) {
        return this.getUsePickaxeAbility() && PickaxeAbilityManager.INSTANCE.isCount(this.getMinPickobulusBlocks().intValue(), this.getMinManaPercent().doubleValue() / 100.0, doubleVal, callback);
    }

    public static final boolean isInactiveExtra() {
        return !INSTANCE.getRouteMode();
    }

    int[] getPureOresSelector() {
        return (int[]) pureOresSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static final boolean isInactiveAux() {
        return !INSTANCE.getUsePickaxeAbility();
    }

    public static final Unit onEnabled(boolean flag, Function0 action) {
        NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Failed to warp to camp, retrying...");
        INSTANCE.applyEnabled(true, flag, action);
        return Unit.INSTANCE;
    }

    Number getHeatBottleCount() {
        return (Number) heatBottleCountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
    }

    public static final boolean isReadyDeferred() {
        if (!INSTANCE.getRouteMode() && INSTANCE.getDynamicMode()) {
            int miningTarget = INSTANCE.getMiningTarget();
            if ((6 <= miningTarget) && (miningTarget < 14)) {
                return false;
            }
        }
        return true;
    }

    public static final boolean isReadyDerived() {
        if (INSTANCE.isReadySnapshot()) {
            int miningTarget = INSTANCE.getMiningTarget();
            if ((8 <= miningTarget) && (miningTarget < 14)) {
                return false;
            }
        }
        return true;
    }

    public static final Unit onEnabledPrimary(boolean flag, Function0 action) {
        if (!flag) {
            ENABLED_FALLBACK = false;
            action.invoke();
        } else {
            TickSchedulerUtils.waitUntil(TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) MiningMacroFeature::isENABLED_EXTRA), DurationKt.toDuration(5, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.onColdResetChecked(action)), ((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.onFunction(action)));
        }
        return Unit.INSTANCE;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getConfiguredReturnBackRoute();
    }

    boolean isReadyResolved() {
        return MiningMacroTasks.isReadyResolved(this);
    }

    int getAnchorBlocksMode() {
        return ((Number) anchorBlocksModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30])).intValue();
    }


    public static final boolean isReadyTracked() {
        return INSTANCE.getMiningTarget() != 6;
    }

    boolean canHandleBlockPosAlt(BlockPos pos, Vec3 vec) {
        return WorldUtils.distanceFromBlockCenter(pos, vec) <= 12.0 && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 12.0, vec, false, false, false, false, true, false, false, null, 1912, null) != null;
    }

    void updateStateActive() {
        NebulaChatLogger.logText(this.getMacroName(), "Mining target found, stopping dynamic walk");
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        activeJob = null;
        BLOCK_POS = null;
        BLOCK_POS_PRIMARY = null;
        ENABLED_SECONDARY = false;
    }

    boolean getAutoRefuel() {
        return (Boolean) autoRefuelDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[36]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfd1be0} ({@code Java_zip_nebula_client_lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    public static final Unit onEnabled(boolean flag) {
        MiningStatsFetcher.INSTANCE.applyTask(((Runnable) () -> MiningMacroFeature.processEnabled(flag)));
        return Unit.INSTANCE;
    }

    public static final boolean isReadyMapped() {
        return INSTANCE.getMiningTarget() != 0;
    }

    public static final boolean isInactiveNext() {
        return !INSTANCE.getRouteMode();
    }

    public final int getGemstoneType() {
        return ((Number) gemstoneTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[48])).intValue();
    }

    public static final Unit onEnabledPrimary(boolean flag) {
        return MiningMacroTasks.onEnabledPrimary(flag);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    boolean getMovement() {
        return (Boolean) movementDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }


    public static final BlockMiningController.MiningSettings getContext() {
        BlockMiningController.MiningSettings miningSettings = contextFallback;
        boolean sneak = INSTANCE.getSneak();
        return BlockMiningController.MiningSettings.copyWithDefaults(miningSettings, false, 0.0, false, sneak, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16243, null);
    }









    public static final boolean isReadyIndexed() {
        return INSTANCE.getRouteMode();
    }

    boolean getPlaceDeployable() {
        return (Boolean) placeDeployableDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[46]);
    }


    @Override
    public boolean isInCriticalAction() {
        return ENABLED && !MithrilGourmandHandler.INSTANCE.isRunning() && !MineshaftHostBridgeFeature.INSTANCE.isEntry();
    }

    @Override
    public List getFeatureSettings() {
        return miningStats;
    }

    public final String resolveCustom() {
        return MiningMacroTasks.resolveCustom(this);
    }

    boolean getColdManagement() {
        return (Boolean) coldManagementDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    boolean getSkipWaypointsWithoutAnchors() {
        return (Boolean) skipWaypointsWithoutAnchorsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
    }

    boolean isReadyFiltered() {
        return MiningMacroTasks.isReadyFiltered(this);
    }

    public static final Unit onEnabledSecondary(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public MiningMacroFeature() {
        super("Mining Macro", MiningModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(MiningMacroFeature.class, "miningTarget", "getMiningTarget()I", 0), new MutablePropertyReference1Impl(MiningMacroFeature.class, "customTargets", "getCustomTargets()Ljava/util/List;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "addBlockId", "getAddBlockId()Lzip/nebula/client/config/setting/Keybind;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "pureOresSelector", "getPureOresSelector()[I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "gemstonesSelector", "getGemstonesSelector()[I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "killGoblins", "getKillGoblins()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "reach", "getReach()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "movement", "getMovement()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "sneak", "getSneak()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "packetMining", "getPacketMining()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "optimizeMiningSpread", "getOptimizeMiningSpread()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "miningSpreadHeatmap", "getMiningSpreadHeatmap()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "msbOnTopaz", "getMsbOnTopaz()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "coldManagement", "getColdManagement()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "coldThreshold", "getColdThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "useCampfire", "getUseCampfire()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "heatManagement", "getHeatManagement()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "heatTrigger", "getHeatTrigger()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "heatBottleCount", "getHeatBottleCount()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "routeMode", "getRouteMode()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "dynamicMode", "getDynamicMode()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "stayOnSameY", "getStayOnSameY()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "skipMinedVeins", "getSkipMinedVeins()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "selectedMiningRoute", "getSelectedMiningRoute()Lzip/nebula/client/feature/routes/MiningRoute;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "renderRoute", "getRenderRoute()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "dontMineOnItemPlaceWaypoint", "getDontMineOnItemPlaceWaypoint()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "anchorBlocksMode", "getAnchorBlocksMode()I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "skipWaypointsWithoutAnchors", "getSkipWaypointsWithoutAnchors()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "etherwarpRotationDurationMultiplier", "getEtherwarpRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "itemPlaceRotationDurationMultiplier", "getItemPlaceRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "useWalkingRotations", "getUseWalkingRotations()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "configuredReturnBackRoute", "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "fuelType", "getFuelType()I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "usePickaxeAbility", "getUsePickaxeAbility()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "blueCheeseSwap", "getBlueCheeseSwap()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "minPickobulusBlocks", "getMinPickobulusBlocks()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "minManaPercent", "getMinManaPercent()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "placeDeployable", "getPlaceDeployable()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "pristineLevel", "getPristineLevel()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "gemstoneType", "getGemstoneType()I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "forceNPC", "getForceNPC()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "showHud", "getShowHud()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        String[] miningTargetOptions = new String[] { "Custom", "Mithril (Lowest to Highest)", "Mithril (Highest to Lowest)", "Mithril (Titanium)", "Mithril (Titanium, Highest to Lowest)", "Pure Ores", "Gemstones", "Glacite", "Umber", "Umber (Only High)", "Tungsten", "Tungsten (Only High)", "Umber & Tungsten", "Umber & Tungsten (Only High)" };
        miningTargetDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 1, "Mining Target", null, miningTargetOptions, null, null, 52, null);
        String[] defaultCustomTargets = new String[] { "prismarine_bricks", "cyan_terracotta" };
        customTargetsDelegate = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.listOf(defaultCustomTargets), "Custom Targets", "Block registry IDs to target. Use the Add Block ID keybind to add a block while looking at it, or type IDs manually (e.g. diamond_ore, stone).", 0, 0, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyMapped), null, 88, null);
        Iterable pureOrePresets = MiningBlockPresets.PureCoal.INSTANCE.getAquamarinePreset();
        List pureOreNames = new ArrayList(CollectionsKt.collectionSizeOrDefault(pureOrePresets, 10));
        for (Object item : pureOrePresets) {
            MiningBlock miningBlock = (MiningBlock) item;
            pureOreNames.add(miningBlock.getName());
        }
        pureOresSelectorDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Pure Ores Selector", null, (String[]) pureOreNames.toArray(new String[0]), CollectionsKt.listOf(new IconSource("mining", true)), ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyBound), null, 68, null);
        Iterable gemstonePresets = MiningBlockPresets.Ruby.INSTANCE.getItemSet();
        List gemstoneNames = new ArrayList(CollectionsKt.collectionSizeOrDefault(gemstonePresets, 10));
        for (Object presetEntry : gemstonePresets) {
            MiningBlock gemstoneBlock = (MiningBlock) presetEntry;
            gemstoneNames.add(gemstoneBlock.getName());
        }
        gemstonesSelectorDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Gemstones Selector", null, (String[]) gemstoneNames.toArray(new String[0]), CollectionsKt.listOf(new IconSource("mining", true)), ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyDecoded), null, 68, null);
        killGoblinsDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Kill Golden/Diamond Goblins", "Target goblins in reach while mining if they spawn.", null, null, 24, null);
        reachDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);
        rotationDurationMultiplierDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
        movementDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Movement", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyLocal), null, 20, null);
        sneakDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Sneak While Mining", null, null, null, 28, null);
        macroTravel = new MacroTravelSettings(INSTANCE);
        packetMiningDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Packet Mining", null, null, null, 28, null);
        rotationDistanceThresholdDelegate = SettingCategory.invokeWithDefaults(minerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveAlt), null, 356, null);
        preselectNextTargetDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Pre Select Next Target", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyAux), null, 20, null);
        optimizeMiningSpreadDelegate = SettingCategory.invokeWithDefaults(minerCategory, true, "Optimize Mining Spread", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyNext), null, 20, null);
        miningSpreadHeatmapDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Mining Spread Heatmap", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyActive), null, 20, null);
        selectClosestRotationsDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Select Closest Rotations", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyFinal), null, 20, null);
        msbOnTopazDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "MSB on Topaz", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyExtended), null, 20, null);
        coldManagement = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Cold Management", null, 2, null);
        coldManagementDelegate = SettingCategory.invokeWithDefaults(coldManagement, false, "Enable Cold Management", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyPending), null, 20, null);
        coldThresholdDelegate = SettingCategory.invokeWithDefaults(coldManagement, 50.0, "Cold Threshold", null, 0.0, 100.0, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyNode), null, 356, null);
        useCampfireDelegate = SettingCategory.invokeWithDefaults(coldManagement, false, "Use Portable Campfire", "Warms up at a Portable Campfire from your hotbar instead of warping to the camp.", ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyInitial), null, 16, null);
        heatManagement = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Heat Management", null, 2, null);
        heatManagementDelegate = SettingCategory.invokeWithDefaults(heatManagement, false, "Enable Heat Management", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyFallback), null, 20, null);
        heatTriggerDelegate = SettingCategory.invokeWithDefaults(heatManagement, 80.0, "Heat Trigger", null, 50.0, 100.0, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyEntry), null, 324, null);
        heatBottleCountDelegate = SettingCategory.invokeWithDefaults(heatManagement, 3.0, "Bottle Count", null, 1.0, 5.0, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyCached), null, 324, null);
        routeModeDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Route Mode", null, null, null, 28, null);
        dynamicModeDelegate = SettingCategory.invokeWithDefaults(routeCategory, true, "Dynamically Scan Nearby Veins", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyIndexed), null, 20, null);
        stayOnSameYDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Stay on Same Y Level", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyEncoded), null, 20, null);
        skipMinedVeinsDelegate = SettingCategory.invokeWithDefaults(routeCategory, 100.0, "Skip Veins Mined Over (%)", null, 10.0, 100.0, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyDerived), null, 324, null);
        selectedMiningRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(routeCategory, null, "Route Name", null, Reflection.getOrCreateKotlinClass(MiningRoute.class), ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveNext), null, 36, null);
        renderRouteDelegate = routeCategory.createEnabled(true, "Render Route", "Show the mining route while the macro runs.", ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveExtra), ((kotlin.jvm.functions.Function1) boolVal -> MiningMacroFeature.onEnabledFallback(((java.lang.Boolean) boolVal).booleanValue())));
        dontMineOnItemPlaceWaypointDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Don't Mine on Item Place Waypoint", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactivePending), null, 20, null);
        String[] anchorBlockModes = new String[] { "None", "Blacklist", "Whitelist", "First Priority", "Last Priority" };
        anchorBlocksModeDelegate = SettingCategory.invokeWithDefaultsExtra(routeCategory, 0, "Anchor Blocks Mode", null, anchorBlockModes, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveCached), null, 36, null);
        skipWaypointsWithoutAnchorsDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Skip Waypoints without Anchors", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadySorted), null, 20, null);
        etherwarpRotationDurationMultiplierDelegate = SettingCategory.invokeWithDefaults(routeCategory, 1.0, "Etherwarp Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveInitial), null, 324, null);
        itemPlaceRotationDurationMultiplierDelegate = SettingCategory.invokeWithDefaults(routeCategory, 0.5, "Item Place Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveFallback), null, 324, null);
        useWalkingRotationsDelegate = SettingCategory.invokeWithDefaults(routeCategory, true, "Use Walking Rotations", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveSecondary), null, 20, null);
        configuredReturnBackRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(returnBackCategory, null, "Return Back Route", "Route to follow when returning to your original position after death or when the scheduler stops. Leave empty to not return.", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), null, null, 48, null);
        LABEL = "Select a Return Back Route in the " + INSTANCE.getMacroName() + " settings.";
        autoRefuel = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Refuel", null, 2, null);
        autoRefuelDelegate = SettingCategory.invokeWithDefaults(autoRefuel, false, "Enable Auto Refuel", null, null, null, 28, null);
        fuelThresholdDelegate = SettingCategory.invokeWithDefaults(autoRefuel, 50.0, "Fuel Threshold (%)", null, 1.0, 100.0, 0, null, null, null, 452, null);
        String[] fuelTypeOptions = new String[] { "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel" };
        fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoRefuel, 0, "Fuel Type", null, fuelTypeOptions, null, null, 52, null);
        autoBuyFuelDelegate = SettingCategory.invokeWithDefaults(autoRefuel, false, "Auto Buy from Bazaar", null, null, null, 28, null);
        context = new MithrilGourmandHandler.MithrilGourmandEntry(INSTANCE, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyCompact));
        autoHOTMUpgrader = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto HOTM Upgrader", null, 2, null);
        autoHotmUpgraderDelegate = SettingCategory.invokeWithDefaults(autoHOTMUpgrader, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);
        hotmMinUpgradesDelegate = SettingCategory.invokeWithDefaults(autoHOTMUpgrader, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactivePrimary), null, 352, null);
        hOTMPlanner = SettingCategory.invokeWithDefaultsAlt(autoHOTMUpgrader, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactive), null, 16, null);
        pickaxeAbility = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Pickaxe Ability", null, 2, null);
        usePickaxeAbilityDelegate = SettingCategory.invokeWithDefaults(pickaxeAbility, false, "Use Pickaxe Ability", null, null, null, 28, null);
        blueCheeseSwapDelegate = SettingCategory.invokeWithDefaults(pickaxeAbility, false, "Blue Cheese Swap", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveAux), null, 20, null);
        minPickobulusBlocksDelegate = SettingCategory.invokeWithDefaults(pickaxeAbility, 30.0, "Min Pickobulus Blocks", null, 5.0, 64.0, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveActive), null, 324, null);
        minManaPercentDelegate = SettingCategory.invokeWithDefaults(pickaxeAbility, 90.0, "Min Mana % (For Maniac Miner)", null, 0.0, 100.0, 0, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isInactiveCurrent), null, 324, null);
        placeDeployableDelegate = SettingCategory.invokeWithDefaults(pickaxeAbility, false, "Place Deployable", "Needs a Will-o'-wisp or Glacite Lantern on your hotbar.", ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyDeferred), null, 16, null);
        profitTracker = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Profit Tracker", null, 2, null);
        pristine = SettingCategory.invokeWithDefaults(profitTracker, 5.0, "Pristine", null, 1.0, 21.0, 1, null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyMerged), null, 324, null);
        String[] gemstonePricingTiers = new String[] { "Flawed", "Fine", "Flawless", "Perfect" };
        gemstoneTypeDelegate = SettingCategory.invokeWithDefaultsExtra(profitTracker, 2, "Gemstone Pricing Tier", null, gemstonePricingTiers, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyTracked), null, 36, null);
        forceNPCDelegate = SettingCategory.invokeWithDefaults(profitTracker, false, "Force NPC Prices", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyValidated), null, 20, null);
        showHudDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
        miningStats = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Mining Stats", null, ((kotlin.jvm.functions.Function0) MiningMacroFeature::isReadyScoped), null, MiningHudComposables.INSTANCE.getFunction(), 10, null));
        itemSet = SetsKt.emptySet();
        contextExtra = SkyBlockProfileTracker.Stage.UNKNOWN;
        itBelongsToAnotherPlayer = new GoldenGoblinCombatTask(INSTANCE.getMacroName());
        miningVeinController = new MiningVeinController(INSTANCE.getMacroName(), INSTANCE.getTravelConfig(), false, DurationKt.toDuration(30, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> MiningMacroFeature.matchesMiningMacroFeaturePrimary((MiningMacroFeature) (INSTANCE), ((BlockPos) _a0), ((BlockState) _a1))), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> MiningMacroFeature.matchesMiningMacroFeatureSecondary((MiningMacroFeature) (INSTANCE), ((BlockPos) _a0), ((BlockState) _a1))), ((kotlin.jvm.functions.Function1) blockState -> MiningMacroFeature.scoreMiningBlockState((BlockState) blockState)), ((kotlin.jvm.functions.Function0) MiningMacroFeature::getContextPrimary));
        siteMiningSession = new SiteMiningSession(INSTANCE.getMacroName(), INSTANCE.getTravelConfig(), false, DurationKt.toDuration(30, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> MiningMacroFeature.matchesMiningMacroFeaturePrimary((MiningMacroFeature) (INSTANCE), ((BlockPos) _a0), ((BlockState) _a1))), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> MiningMacroFeature.matchesMiningMacroFeatureSecondary((MiningMacroFeature) (INSTANCE), ((BlockPos) _a0), ((BlockState) _a1))), ((kotlin.jvm.functions.Function1) blockState -> MiningMacroFeature.resolveDistanceForBlockState((BlockState) blockState)), ((kotlin.jvm.functions.Function0) MiningMacroFeature::getContext), ((kotlin.jvm.functions.Function1) (_a0) -> MiningMacroFeature.matchesMiningMacroFeatureAlt((MiningMacroFeature) (INSTANCE), ((BlockState) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> MiningMacroFeature.matchesMiningMacroFeature((MiningMacroFeature) (INSTANCE), ((BlockPos) _a0))), ((kotlin.jvm.functions.Function0) MiningMacroFeature::getDistance), null);
        count = INSTANCE.getMiningTarget();
        items = CollectionsKt.plus(CollectionsKt.plus(INSTANCE.getEventSubscribers(), miningVeinController.getMovementState()), siteMiningSession.getMovementState());
        itemsPrimary = CollectionsKt.emptyList();
        cache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        seenSet = new HashSet();
        contextPending = new VeinClaimCache(((kotlin.jvm.functions.Function1) blockState -> MiningMacroFeature.matchesBlockState((BlockState) blockState)));
        itemSetPrimary = SetsKt.emptySet();
        cachePrimary = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        String[] miningToolKeywords = new String[] { "Drill", "Pickaxe", "Pickonimbus", "Bingonimbus", "Gemstone Gauntlet", "Shovel", "Stonk" };
        itemsSecondary = CollectionsKt.listOf(miningToolKeywords);
        String[] glaciteZoneNames = new String[] { "Dwarven Base Camp", "Glacite Tunnels", "Fossil Research Center", "Great Glacite Lake" };
        itemSetSecondary = SetsKt.setOf(glaciteZoneNames);
    }

    public static final void clearCachedTargets() {
        contextCached.clearTargets();
    }

    public static final boolean isReadySorted() {
        if (INSTANCE.getRouteMode()) {
            int anchorBlocksMode = INSTANCE.getAnchorBlocksMode();
            if (!(0 <= anchorBlocksMode) || (anchorBlocksMode >= 2)) {
                return false;
            }
        }
        return true;
    }

    public static final Unit onEnabledFallback(boolean flag) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)) {
            if (miningRoute != null) {
                MiningRoute activeRoute = miningRoute;
                RouteRenderingFeature.INSTANCE.setRouteData(flag ? activeRoute : null);
            }
        }
        return Unit.INSTANCE;
    }

    BlockPos transformBlockPos(BlockPos pos, Vec3 vec, BrokenBlockTracker brokenBlockTracker) {
        return MiningMacroTasks.transformBlockPos(this, pos, vec, brokenBlockTracker);
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfd1be0}
     * JNI Export: {@code Java_zip_nebula_client_lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI__00024obliqa}
     * Original Class: {@code zip/nebula/client/lllIIIllIIIllIIIlIIllIlIIlIIIllllIIlIlIlllllIlIIlllllllllIIllllI}
     */
    private static native void $obliqa();

    boolean isReadyGrouped() {
        return MiningMacroTasks.isReadyGrouped(this);
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    void updateStatePending() {
        ENABLED = false;
        this.updateStateExtra();
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        this.getContextSecondaryAlt().onBlockBrokenTick();
        this.applyFunction(((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.onVec(vec)));
    }

    @Override
    public HealingPolicy getActiveRoute() {
        return MineshaftCoordinatorFeature.INSTANCE.getHealingPolicy();
    }

    public static final boolean matchesMiningMacroFeatureSecondary(MiningMacroFeature miningMacroFeature, BlockPos pos, BlockState blockState) {
        return miningMacroFeature.canHandleBlockPos(pos, blockState);
    }

    void updateStateCurrent() {
        MiningMacroTasks.updateStateCurrent(this);
    }

    @Subscribe
    void onStarted(MacroLifecycleEvent.Started started) {
        PristineDropTracker.INSTANCE.updateStatePrimary();
    }

    boolean canHandleBlockPosSecondary(BlockPos pos, BlockState blockState) {
        if (cache.getIfPresent(pos) == null) {
            double value = (double) pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
            if (((-4.0 <= value) && (value <= 3.0)) && (this.getRouteMode() && this.getAnchorBlocksMode() == 2 || Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, this.getReach().doubleValue(), null, false, false, false, false, false, false, false, null, 2044, null) != null) && (!this.getRouteMode() || this.getAnchorBlocksMode() != 1 || !itemSet.contains(pos)) && this.canHandleBlockPosExtra(pos, this.getReach().doubleValue()) && this.canHandleBlockPos(pos) && !itemSetPrimary.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    public static final boolean matchesMiningMacroFeatureAlt(MiningMacroFeature miningMacroFeature, BlockState blockState) {
        return miningMacroFeature.canHandleBlockState(blockState);
    }

    public static final BlockMiningController.MiningSettings getContextPrimary() {
        BlockMiningController.MiningSettings miningSettings = contextFallback;
        boolean sneak = INSTANCE.getSneak();
        return BlockMiningController.MiningSettings.copyWithDefaults(miningSettings, false, 0.0, false, sneak, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16243, null);
    }

    public static final boolean isReadyBound() {
        return INSTANCE.getMiningTarget() != 5;
    }

    public static final boolean isReadyMerged() {
        return INSTANCE.getMiningTarget() != 6;
    }

    void resetState() {
        this.updateStateDeferred();
        tickCounter = 0;
        timeMark = null;
        indexPrimary = null;
    }

    AutoDrillRefuelTask.Settings resolveContextForTask(Runnable task) {
        return new AutoDrillRefuelTask.Settings(this.getFuelType() == 0 ? "" : AutoDrillRefuelTask.INSTANCE.getLabelArray()[this.getFuelType() - 1], this.getAutoBuyFuel(), index, task);
    }

    public static final BlockPos getBLOCK_POS() {
        return BLOCK_POS;
    }

    public static final Iterable resolveIterableForContext(MiningTargetController miningTargetController) {
        return MiningMacroTasks.resolveIterableForContext(miningTargetController);
    }

    static final List getItems() {
        return miningRoute.resolveItems(RouteExecutor.INSTANCE.getPrimaryCount());
    }

    public static final void processMiningMacroFeature(MiningMacroFeature miningMacroFeature) {
        miningMacroFeature.updateStateNext();
    }

    boolean isReadyParsed() {
        if (!MithrilGourmandHandler.INSTANCE.canHandleMithrilGourmandEntry(context)) {
            return false;
        } else {
            this.clearRuntimeState();
            MithrilGourmandHandler.INSTANCE.executeNativeUnit(Unit.INSTANCE, new MithrilGourmandHandler.Settings(context, index, contextFallback, this.getTravelConfig(), this.getUsePickaxeAbility() ? new MithrilGourmandHandler.Ability(this.getBlueCheeseSwap(), this.getMinPickobulusBlocks().intValue(), this.getMinManaPercent().doubleValue() / 100.0) : null, this.getAutoRefuel() ? new MithrilGourmandHandler.Refuel(this.getFuelThreshold().intValue(), computeContextAlt(this, null, 1, null)) : null, true));
            return true;
        }
    }

    void updateStateInitial() {
        if (!enabledPrimary) {
            BlockMiningController.INSTANCE.applyEnabled(!this.getSneak());
            BlockMiningController.INSTANCE.updateState();
        }
        enabledPrimary = true;
        cachePrimary.invalidateAll();
        NamedSettingOption namedSettingOption = miningRoute;
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(this.getVec(), false, new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null), false, computeContext(this, false, 1, null), false, false, !this.getUseWalkingRotations(), null, null, false, 0.0, null, 2010, null));
        RotationSettings rotationSettings = new RotationSettings(this.getEtherwarpRotationDurationMultiplier().doubleValue());
        int anchorBlocksMode = this.getAnchorBlocksMode();
        RouteExecutor.INSTANCE.processTargetPrimary(namedSettingOption, new RouteExecutor.RouteExecutorSettings(true, true, true, true, settings, new EtherwarpExecutorTask.EtherwarpSettings(rotationSettings, this.getSneak(), ((0 <= anchorBlocksMode) && (anchorBlocksMode < 2)) || !this.getSkipWaypointsWithoutAnchors() || !miningRoute.resolveItems(RouteExecutor.INSTANCE.getCount()).isEmpty(), false, false, null, false, null, null, null, null, null, null, null, null, 32760, null), this.getItemPlaceRotationDurationMultiplier().doubleValue(), ((Runnable) MiningMacroFeature::updateStatePrimary), ((Runnable) MiningMacroFeature::updateState)));
    }

    boolean isReadyFormatted() {
        return MiningMacroTasks.isReadyFormatted(this);
    }

    boolean canHandleBlockPosSecondary(BlockPos pos) {
        int miningTarget = this.getMiningTarget();
        if (((!(6 <= miningTarget) || (miningTarget >= 14)) || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32) && (this.getMiningTarget() != 7 || !MiningTargetProfiles.INSTANCE.isInDwarvenBaseCampExclusion(pos)) && cache.getIfPresent(pos) == null && this.canHandleBlockPos(pos)) {
            Double value = scorePrimary;
            if ((value == null || pos.getY() <= INSTANCE.resolveCountForDistance(value) + 4) && !itemSetPrimary.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    public static final boolean isReadyEncoded() {
        return INSTANCE.getRouteMode() || !INSTANCE.getDynamicMode();
    }

    public static final void updateStateFinal() {
        ENABLED = true;
    }

    public static final boolean isReadyDecoded() {
        return INSTANCE.getMiningTarget() != 6;
    }

    public static final boolean isInactiveAlt() {
        return !INSTANCE.getPacketMining();
    }

    public static final boolean isInactiveActive() {
        return !INSTANCE.getUsePickaxeAbility();
    }

    public final Integer getIndex() {
        return NebulaRuntime.valueWithDefaultsAlt(NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getInventory().getSelectedItem().getHoverName().getString()), itemsSecondary, false, 2, null) ? MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() : SkyBlockMenuHelper.INSTANCE.findCountSecondary(itemsSecondary);
    }

    boolean isReadyVerified() {
        List list = this.getRouteMode() && this.getAnchorBlocksMode() == 2 ? miningRoute.resolveItems(RouteExecutor.INSTANCE.getPrimaryCount()) : null;
        if (contextCached.acquireTarget(this.getPreselectNextTarget(), list) != null) {
            return true;
        } else {
            NebulaChatLogger.logText(this.getMacroName(), "No block target found");
            return false;
        }
    }

    Number getMinManaPercent() {
        return (Number) minManaPercentDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[45]);
    }

    boolean canHandleEntity(LivingEntity livingEntity) {
        return livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity) && Objects.equals(livingEntity.getName().getString(), "Goblin ");
    }

    public static final boolean isENABLED_EXTRA() {
        return ENABLED_EXTRA;
    }

    public static final BlockTargetFilter getContextSecondary() {
        return contextSecondary;
    }

    public static final void setBLOCK_POS_PRIMARY(BlockPos pos) {
        BLOCK_POS_PRIMARY = pos;
    }

    public static final Object executeAsync(MiningMacroFeature miningMacroFeature, BlockPos pos, Continuation continuation) {
        return miningMacroFeature.executeAsyncAlt(pos, continuation);
    }

    public static final boolean isReadyValidated() {
        return INSTANCE.getMiningTarget() != 6;
    }

    boolean getOptimizeMiningSpread() {
        return (Boolean) optimizeMiningSpreadDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    void updateStateLocal() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && MovementPathExecutor.INSTANCE.isRunning() && activeJob == null) {
            if (BLOCK_POS != null) {
                BlockPos standPos = BLOCK_POS;
                if (BLOCK_POS_PRIMARY != null) {
                    BlockPos targetBlockPos = BLOCK_POS_PRIMARY;
                    if (!(WorldUtils.distanceToBlockCenter(MinecraftAccessor.getPlayer().getEyePosition(), targetBlockPos) < 7.0)) {
                        activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new BlockPosTask(targetBlockPos, standPos, null));
                    }
                }
            }
        }
    }

    public static final void updateStateShared() {
        ENABLED = true;
    }

    MiningRoute getSelectedMiningRoute() {
        return (MiningRoute) selectedMiningRouteDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27]);
    }

    @Subscribe
    void onCountHolderSecondary(PickaxeAbilityEvent.CountHolderSecondary countHolderSecondary) {
        if (this.getContextSecondaryAlt() == siteMiningSession) {
            siteMiningSession.updateStateFallback();
        }
    }

    void applyFunction(Function0 action) {
        this.applyEnabled(true, true, action);
    }

    public static final boolean isReadyCompact() {
        int miningTarget = INSTANCE.getMiningTarget();
        return (6 <= miningTarget) && (miningTarget < 14);
    }

    void updateStateScoped() {
        MiningMacroTasks.updateStateScoped(this);
    }

    void updateStateDeferred() {
        if (contextAlt != null) {
            contextAlt.processTarget();
        }
        contextAlt = null;
        contextNext = null;
    }

    boolean getDontMineOnItemPlaceWaypoint() {
        return (Boolean) dontMineOnItemPlaceWaypointDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[29]);
    }

    public static final boolean isReadyExtended() {
        return INSTANCE.getMiningTarget() != 6;
    }

    public final MiningSessionController getContextSecondaryAlt() {
        int idx = count;
        return ((8 <= idx) && (idx < 14)) ? siteMiningSession : miningVeinController;
    }

    public static final boolean isInactiveCached() {
        return !INSTANCE.getRouteMode();
    }

    public static final Unit onVec(Vec3 vec) {
        if (INSTANCE.isReadySnapshot()) {
            INSTANCE.getContextSecondaryAlt().returnToAnchor(BlockPos.containing(vec.x, vec.y - 0.01, vec.z));
        }
        ENABLED = true;
        return Unit.INSTANCE;
    }

    public final boolean getForceNPC() {
        return (Boolean) forceNPCDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[49]);
    }

    boolean isReadyDetailed() {
        if (!this.getUsePickaxeAbility() || index == null || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != index || !PickaxeAbilityManager.INSTANCE.isCount(this.getMinPickobulusBlocks().intValue(), this.getMinManaPercent().doubleValue() / 100.0, this.getReach().doubleValue(), ((kotlin.jvm.functions.Function1) (_a0) -> MiningMacroFeature.matchesMiningMacroFeatureAlt((MiningMacroFeature) (this), ((BlockState) _a0))))) {
            return false;
        } else if (this.getMiningTarget() == 6 && BlockMiningController.INSTANCE.isReadyPrimary()) {
            return true;
        } else {
            PickaxeAbilityManager.INSTANCE.processEnabled(this.getBlueCheeseSwap(), ((Runnable) MiningMacroFeature::resetMiningAndRouteControllers), ((Runnable) MiningMacroFeature::clearCachedTargets));
            return true;
        }
    }

    void applyContext(GlaciteLanternPlacer.MiningDeployableEntry miningDeployableEntry) {
        this.getContextSecondaryAlt().tickMining();
        AbstractHeldItemAction.ActionResult actionResult = miningDeployableEntry.stepAction();
        if (!Objects.equals(actionResult, AbstractHeldItemAction.ActionResult.Working.INSTANCE)) {
            contextActive = null;
            if (actionResult instanceof AbstractHeldItemAction.ActionResult.Failed) {
                NebulaChatLogger.logText(this.getMacroName(), "Deployable not placed: " + ((AbstractHeldItemAction.ActionResult.Failed) actionResult).getWhy());
            }
        }
    }

    boolean canHandleBlockPosExtra(BlockPos pos, double maxReach) {
        if (!this.getMovement()) {
            return true;
        } else {
            boolean anchorWhitelistMode = INSTANCE.getRouteMode() && INSTANCE.getAnchorBlocksMode() == 2;
            return MiningBlockScorer.isBlockReachableCached(pos, anchorWhitelistMode ? null : maxReach, cachePrimary);
        }
    }

    boolean isReadySummary() {
        return MiningMacroTasks.isReadySummary(this);
    }

    public static final Unit runCallbackSecondary() {
        INSTANCE.updateStateDerived();
        return Unit.INSTANCE;
    }

    public final List getItemsSecondary() {
        return itemsSecondary;
    }


    PathfindingEngine.SneakPolicy resolveContextForEnabled(boolean flag) {
        if (!flag) {
            return PathfindingEngine.SneakPolicy.NEVER;
        } else {
            RouteWaypoint waypointNodePrimary = RouteExecutor.INSTANCE.getWaypointNodePrimary();
            return waypointNodePrimary != null && waypointNodePrimary.getPos().getY() < MinecraftAccessor.getPlayer().getBlockY() - 1 ? PathfindingEngine.SneakPolicy.NEVER : PathfindingEngine.SneakPolicy.ALWAYS;
        }
    }

    public static final double resolveDistanceForVecPrimary(Vec3 vec, BlockPos pos, BlockState blockState) {
        return WorldUtils.distanceFromBlockCenter(pos, vec);
    }

    boolean canHandleBlockPosFallback(BlockPos pos, BlockState blockState) {
        return contextSecondary.matchesBlockState(blockState) && this.canHandleBlockPosSecondary(pos) && (this.getMiningTarget() != 6 || !this.getMsbOnTopaz() || MiningStatsFetcher.INSTANCE.isEnabledAux() || !MiningBlockPresets.Ruby.INSTANCE.getPureEmeraldPreset().matchesState(blockState));
    }

    Vec3 getVec() {
        if (this.getRouteMode() && this.getAnchorBlocksMode() == 2) {
            BlockPos pos = (BlockPos) CollectionsKt.firstOrNull(miningRoute.resolveItems(RouteExecutor.INSTANCE.getCount()));
            return pos != null ? WorldUtils.centerOf(pos) : null;
        } else {
            return null;
        }
    }

    public final void updateStateDerived() {
        if (enabledFallback) {
            enabledFallback = false;
            if (index != null) {
                int idx = index.intValue();
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "mining-pickaxe", null, 4, null);
            }
            ENABLED = true;
        }
    }

    int getFuelType() {
        return ((Number) fuelTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[38])).intValue();
    }

    void updateStateResolved() {
        if (contextCached != null) {
            MiningTargetController miningTargetController = contextCached;
            itemsPrimary = miningTargetController.pollRespawnedBlocks(this.getMiningSpreadHeatmap(), ((kotlin.jvm.functions.Function0) () -> MiningMacroFeature.resolveIterableForContext(miningTargetController)));
        }
    }

    public static final boolean isInactivePending() {
        return !INSTANCE.getRouteMode();
    }

    boolean canHandleBlockPos(BlockPos targetPos, BlockPos standPos, BlockState blockState) {
        double standTopY = blockState.getCollisionShape(MinecraftAccessor.getLevel(), standPos).max(Axis.Y);
        Vec3 eyeFromStand = WorldUtils.offsetFromCorner(standPos, 0.5, standTopY + MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y - MinecraftAccessor.getPlayer().getY(), 0.5);
        double effectiveReach = contextFallback.isMovement() ? Math.min(contextFallback.getReach(), 4.5) : contextFallback.getReach();
        double verticalDelta = (double) targetPos.getY() - eyeFromStand.y;
        return ((-4.0 <= verticalDelta) && (verticalDelta <= 3.0)) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, targetPos, effectiveReach, eyeFromStand, false, false, false, false, true, false, false, null, 1912, null) != null;
    }

    boolean getUseWalkingRotations() {
        return (Boolean) useWalkingRotationsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
    }

    boolean isReadySnapshot() {
        if (!this.getRouteMode() && this.getDynamicMode()) {
            int miningTarget = this.getMiningTarget();
            if ((1 <= miningTarget) && (miningTarget < 5)) {
                return true;
            }
            miningTarget = this.getMiningTarget();
            if (((7 <= miningTarget) && (miningTarget < 14)) || this.getMiningTarget() == 6 && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
                return true;
            }
        }
        return false;
    }

    public static final boolean isReadyEntry() {
        return INSTANCE.getMiningTarget() != 6;
    }

    boolean getPacketMining() {
        return (Boolean) packetMiningDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    static final boolean isReadyItem() {
        return INSTANCE.getOptimizeMiningSpread();
    }

    void updateStateTracked() {
        MiningMacroTasks.updateStateTracked(this);
    }

    public static final boolean isInactiveCurrent() {
        return !INSTANCE.getUsePickaxeAbility();
    }


    public static final boolean matchesBlockPos(BlockPos excludedPos, Vec3 eyePos, double maxDistance, BlockPos candidatePos, BlockState blockState) {
        return !Objects.equals(candidatePos, excludedPos) && WorldUtils.distanceFromBlockCenter(candidatePos, eyePos) < maxDistance && INSTANCE.canHandleBlockPosSecondary(candidatePos) && INSTANCE.canHandleBlockPosAlt(candidatePos, eyePos);
    }

    public static final boolean isReadyNode() {
        int miningTarget = INSTANCE.getMiningTarget();
        return !(6 <= miningTarget) || (miningTarget >= 14);
    }

    public final boolean getSneak() {
        return (Boolean) sneakDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public static final boolean isInactiveInitial() {
        return !INSTANCE.getRouteMode();
    }

    boolean getKillGoblins() {
        return (Boolean) killGoblinsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    boolean getDynamicMode() {
        return (Boolean) dynamicModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
    }





























}
