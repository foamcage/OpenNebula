package zip.nebula.client.feature.foraging;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.text.CharsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.foraging.harvester.ForagingMacroHelper;
import zip.nebula.client.feature.foraging.hud.ForagingEventSupport;
import zip.nebula.client.feature.foraging.hud.ForagingHudRenderer;
import zip.nebula.client.feature.foraging.hud.ForagingTargetScorer;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class ForagingMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final ForagingMacroFeature INSTANCE = new ForagingMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(ForagingMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "showSweepOverlay", "getShowSweepOverlay()Z", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "treeSelector", "getTreeSelector()I", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "instaMineBlocks", "getInstaMineBlocks()Z", 0),
        new MutablePropertyReference1Impl(ForagingMacroFeature.class, "useEtherwarpToTopBranches", "getUseEtherwarpToTopBranches()Z", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "etherwarpRotationDurationMultiplier", "getEtherwarpRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "maxFigTreeSize", "getMaxFigTreeSize()I", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "maxHelixTreeSize", "getMaxHelixTreeSize()I", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "figAxeThrowThreshold", "getFigAxeThrowThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "figTreeTimeout", "getFigTreeTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "mangroveTreeTimeout", "getMangroveTreeTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "helixTreeTimeout", "getHelixTreeTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "approachingTreeTimeout", "getApproachingTreeTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "routeMode", "getRouteMode()Z", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "configuredRoute", "getConfiguredRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "skipWaypointsWithoutTreeCenter", "getSkipWaypointsWithoutTreeCenter()Z", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "jungleWarpUnlocked", "getJungleWarpUnlocked()Z", 0),
        new PropertyReference1Impl(ForagingMacroFeature.class, "configuredReturnBackRoute", "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0)
    };

    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "General", null, 2, null);
    public static final SettingCategory treeSelectionCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Tree Selection", null, 2, null);
    public static final SettingCategory miningCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Mining", null, 2, null);
    public static final SettingCategory movementCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Movement", null, 2, null);
    public static final SettingCategory figTreesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Fig Trees", null, 2, null);
    public static final SettingCategory helixTreesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Helix Trees", null, 2, null);
    public static final SettingCategory timeoutsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Timeouts", null, 2, null);
    public static final SettingCategory routesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Routes", null, 2, null);
    public static final SettingCategory returningCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Returning", null, 2, null);

    public static final MacroStatsTracker.NamedEntry treesChopped = INSTANCE.getSessionStats().getText("Trees Chopped");
    public static final MacroStatsTracker.NamedEntry whispers = INSTANCE.getSessionStats().getText("Whispers");
    public static final MacroStatsTracker.NamedEntry hOTFXP = INSTANCE.getSessionStats().getText("HOTF XP");

    public static final KeybindSetting toggleForagingMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Foraging Macro", "Press this key to start or stop the foraging macro.",
        (Function1) boolVal -> ForagingMacroFeature.onEnabled(((Boolean) boolVal).booleanValue()), null, null, 48, null
    );
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", "Shows trees chopped, rates, and foraging progress while the macro is running.", null, null, 24, null);
    public static final List foragingStats = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Foraging Stats", null, (Function0) ForagingMacroFeature::isReadyExtra, null, ForagingHudComposables.INSTANCE.getFunction(), 10, null)
    );
    public static final ToggleSetting showSweepOverlaySetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Show Sweep Overlay", "Highlights the logs that your axe sweep can break from the block you are looking at.", null, null, 24, null);
    public static final DropdownSetting treeSelectorDelegate;
    public static final SliderSetting rotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(miningCategory, 0.7, "Rotation Duration Multiplier", "Controls how quickly the macro turns toward blocks. Lower is faster; higher is smoother and slower.", 0.1, 2.0, 1, null, null, null, 448, null);
    public static final ToggleSetting instaMineBlocksSetting = SettingCategory.invokeWithDefaults(miningCategory, false, "Insta Mine", "Starts the next block sooner instead of waiting to confirm that the last block broke. Only enable this if blocks are breaking reliably.", (Function0) ForagingMacroFeature::isReadyAlt, null, 16, null);
    public static final MacroTravelSettings travel = new MacroTravelSettings(INSTANCE, ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Travel", null, 2, null));
    public static final SettingCategory beaconSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Beacon Solver", null, 2, null);
    public static final SettingCategory signalEnhancerSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Signal Enhancer Solver", null, 2, null);
    public static final ToggleSetting useEtherwarpToTopBranchesSetting = SettingCategory.invokeWithDefaults(movementCategory, true, "Etherwarp to Top Branches", "Uses AOTV etherwarp to reach upper branches on Galatea trees.", (Function0) ForagingMacroFeature::isInactiveAux, null, 16, null);
    public static final SliderSetting etherwarpRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(movementCategory, 0.7, "Etherwarp Rotation Duration Multiplier", "Controls how quickly the macro aims before etherwarping. Lower is faster; higher is smoother and slower.", 0.0, 2.0, 1, null, (Function0) ForagingMacroFeature::isInactivePrimary, null, 320, null);
    public static final DropdownSetting maxFigTreeSizeDelegate;
    public static final DropdownSetting maxHelixTreeSizeDelegate;
    public static final SliderSetting figAxeThrowThresholdSetting = SettingCategory.invokeWithDefaults(figTreesCategory, 70, "Use Axe Throw After", "Use axe throw after this percent of a fig tree has been chopped. Set to 100 to disable it.", 10, 100, 0, null, (Function0) ForagingMacroFeature::isReadyInitial, null, 352, null);
    public static final SliderSetting figTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 30, "Fig Tree Timeout", "Skip a fig tree if chopping it takes longer than this.", 20, 90, 0, DurationUnit.SECONDS, (Function0) ForagingMacroFeature::isReadyCurrent, null, 288, null);
    public static final SliderSetting mangroveTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 50, "Mangrove Tree Timeout", "Skip a mangrove tree if chopping it takes longer than this.", 20, 90, 0, DurationUnit.SECONDS, (Function0) ForagingMacroFeature::isReadyPending, null, 288, null);
    public static final SliderSetting helixTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 50, "Helix Tree Timeout", "Skip a helix tree if chopping it takes longer than this.", 20, 90, 0, DurationUnit.SECONDS, (Function0) ForagingMacroFeature::isReadyPrimary, null, 288, null);
    public static final SliderSetting approachingTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 60, "Approach Timeout", "Skip a tree if the macro cannot get close to it within this time.", 20, 120, 0, DurationUnit.SECONDS, (Function0) ForagingMacroFeature::isInactiveFallback, null, 288, null);
    public static final ToggleSetting routeModeSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Custom Route", "Follow a route between trees instead of picking the nearest tree.", (Function0) ForagingMacroFeature::isInactiveExtra, null, 16, null);
    public static final RouteOptionSetting configuredRouteSetting = SettingCategory.invokeWithDefaultsExtra(routesCategory, null, "Route Name", "Route to follow.", Reflection.getOrCreateKotlinClass(ForagingRoute.class), true, (Function0) ForagingMacroFeature::isInactive, null, 64, null);
    public static final ToggleSetting skipWaypointsWithoutTreeCenterSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Skip Route Stops Without Trees", "Ignore route stops that are not linked to a tree.", (Function0) ForagingMacroFeature::isInactiveSecondary, null, 16, null);
    public static final ToggleSetting jungleWarpUnlockedSetting = SettingCategory.invokeWithDefaults(returningCategory, false, "Use Jungle Warp", "Warp directly to Jungle Island when returning there. Turn this off if the warp is not unlocked.", (Function0) ForagingMacroFeature::isJungleIsland, null, 16, null);
    public static final RouteOptionSetting configuredReturnBackRouteSetting = SettingCategory.invokeWithDefaultsSecondary(returningCategory, null, "Custom Return Route", "Optional route to use when returning. Leave empty to use the built-in route.", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), null, null, 48, null);

    public static final String LABEL = "There's no built-in route to this area, select a Custom Return Route in the " + INSTANCE.getMacroName() + " settings.";
    public static Phase currentPhase = Phase.IDLE;
    public static ForagingTreeStrategy foragingTreeStrategy;
    public static ConfigurableBlockSelector context;
    public static boolean enabled;
    public static boolean ENABLED;
    public static NamedSettingOption contextPrimary;
    public static RouteBase contextSecondary;
    public static List items = CollectionsKt.emptyList();
    public static final Cache cache = Caffeine.newBuilder().expireAfterWrite(30L, TimeUnit.SECONDS).build();
    public static final Cache cachePrimary = Caffeine.newBuilder().expireAfterWrite(1L, TimeUnit.SECONDS).build();
    public static final Cache cacheSecondary = Caffeine.newBuilder().expireAfterWrite(3L, TimeUnit.SECONDS).build();
    public static boolean enabledPrimary;
    public static List itemsPrimary;

    static {
        String[] treeTypes = new String[]{
            "Hub (Oak)", "The Park (Birch)", "The Park (Spruce)", "The Park (Dark Oak)",
            "The Park (Acacia)", "The Park (Jungle)", "Galatea (Fig)", "Galatea (Mangrove)", "Torrhus Canyon (Helix)"
        };
        treeSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(treeSelectionCategory, 0, "Tree Type", "Choose which island and wood type the macro should farm.", treeTypes, null, null, 48, null);
        String[] sizeLabels = new String[]{"Small Only", "Medium & Small", "All (Not recommended)"};
        maxFigTreeSizeDelegate = SettingCategory.invokeWithDefaultsExtra(figTreesCategory, 1, "Allowed Fig Tree Size", "Skip fig trees larger than this.", sizeLabels, (Function0) ForagingMacroFeature::isReadyAux, null, 32, null);
        maxHelixTreeSizeDelegate = SettingCategory.invokeWithDefaultsExtra(helixTreesCategory, 1, "Allowed Helix Tree Size", "Skip helix trees larger than this.", sizeLabels, (Function0) ForagingMacroFeature::isReadyFallback, null, 32, null);
    }

    public ForagingMacroFeature() {
        super("Foraging Macro", ForagingModule.INSTANCE, null, 0L, 12, null);
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        ForagingEventSupport.handleSoundPacket(receive);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (foragingTreeStrategy != null) {
            foragingTreeStrategy.renderTreeOverlay(render3DEvent);
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        ForagingEventSupport.handleBlockUpdatePre(this, pre);
    }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) {
        ForagingEventSupport.handleScrapeParticlePacket(receive);
    }

    @Subscribe
    public final void onReceiveExtra(ChatEvent.Receive receive) {
        ForagingEventSupport.handleChatMessage(this, receive);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (enabledPrimary) {
            ForagingMacroHelper.tickStartupScan(this);
            return;
        }
        if (currentPhase == Phase.FETCHING_SWEEP || !this.isReadyNext() || currentPhase != Phase.FORAGING) {
            return;
        }
        ForagingMacroHelper.tickActiveForaging(this);
    }

    public static final Unit onEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean isJungleIsland() { return !Objects.equals(INSTANCE.resolveForest(), "Jungle Island"); }
    public static final boolean isReadyPrimary() { return INSTANCE.getTreeSelector() != 8; }
    public static final boolean isReadyFallback() { return INSTANCE.getTreeSelector() != 8; }
    public static final boolean isReadyAux() { return INSTANCE.getTreeSelector() != 6; }
    public static final boolean isReadyPending() { return INSTANCE.getTreeSelector() != 7; }
    public static final boolean isReadyCurrent() { return INSTANCE.getTreeSelector() != 6; }
    public static final boolean isReadyInitial() { return INSTANCE.getTreeSelector() != 6; }
    public static final boolean isReadyExtra() { return INSTANCE.getShowHud(); }
    public static final boolean isInactive() { return !INSTANCE.getRouteMode() || !INSTANCE.isReadyActive(); }
    public static final boolean isInactivePrimary() { return !INSTANCE.isReadyActive(); }
    public static final boolean isInactiveSecondary() { return !INSTANCE.getRouteMode() || !INSTANCE.isReadyActive(); }
    public static final boolean isInactiveFallback() { return !INSTANCE.isReadyActive(); }
    public static final boolean isInactiveExtra() { return !INSTANCE.isReadyActive(); }
    public static final boolean isInactiveAux() { return !INSTANCE.isReadyActive() || INSTANCE.getTreeSelector() == 8; }

    public static final boolean isReadyAlt() {
        int selector = INSTANCE.getTreeSelector();
        return selector >= 7 && selector < 9;
    }

    public static final boolean isReadySecondary() {
        return ForagingTargetScorer.isMatchingForagingSubArea(INSTANCE.getConsumerCallback(), INSTANCE.resolveForest());
    }

    public final boolean isReady() {
        int selector = this.getTreeSelector();
        if (selector >= 7 && selector < 9) {
            return true;
        }
        return selector == 6 && this.getUseEtherwarpToTopBranches() && !this.isReadyFinal();
    }

    public final boolean isReadyActive() { return this.getTreeSelector() >= 6; }
    private boolean isReadyFinal() { return this.getTreeSelector() == 6 && this.getMaxFigTreeSize() == 0; }
    public final boolean isReadyCached() { return this.getRouteMode() && this.isReadyActive(); }
    public final boolean isForaging() { return currentPhase == Phase.FORAGING; }
    public final int getTreeSelectorIndex() { return this.getTreeSelector(); }

    public final boolean isReadyNext() {
        if (ForagingMacroHelper.checkIslandAndAreaReady(this, this.getConsumerCallback())) {
            return true;
        }
        if (MinecraftAccessor.getPlayer() != null
            && !MinecraftAccessor.getPlayer().isPassenger()
            && !(Boolean) this.getOverlayHud().getPredicate().invoke()
            && (SkyBlockProfileTracker.INSTANCE.getEntry() != this.getConsumerCallback()
                || (SkyBlockProfileTracker.INSTANCE.isAltActive()
                    && SkyBlockProfileTracker.INSTANCE.isFallbackActive()
                    && PathfindingMapCache.INSTANCE.isActive()))) {
            this.returnOrStop("Left the foraging area.");
        }
        return false;
    }

    @Override
    public boolean onEnable() {
        return ForagingMacroHelper.handleEnable(
            this,
            this.getConfiguredRoute(),
            () -> createStrategyForSelector(this.getTreeSelector()),
            () -> this.setUseEtherwarpToTopBranches(false)
        );
    }

    private static ForagingTreeStrategy createStrategyForSelector(int selector) {
        return switch (selector) {
            case 6 -> new FigTreeHarvester();
            case 7 -> new MangroveTreeHarvester();
            case 8 -> new HelixTreeHarvester();
            default -> new HubParkForagingStrategy();
        };
    }

    @Override
    public void onDisable() {
        ForagingMacroHelper.handleDisable(this);
    }

    @Override
    public void onFullPause() { this.resetTransientState(); }

    @Override
    public void onSchedulerBreakStart() { this.resetTransientState(); }

    @Override
    public void resetTransientState() {
        ForagingMacroHelper.resetTransientState();
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getTargetLocation() != null ? new FailedNavigateEntry() : null;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        String areaName = this.resolveForest();
        if (areaName == null) {
            areaName = this.getConsumerCallback().getSecondaryText();
        }
        return new AreaRequirement(areaName, (Function0) ForagingMacroFeature::isReadySecondary);
    }

    @Override
    public String getNoReturnReason() { return LABEL; }

    @Override
    public boolean shouldReturnBack() {
        return enabled || foragingTreeStrategy == null || foragingTreeStrategy.needsNewTreeTarget();
    }

    @Override
    public KeybindSetting getToggleKeybind() { return toggleForagingMacroSetting; }

    @Override
    public NamedSettingOption getTargetLocation() {
        NamedSettingOption route = this.getConfiguredReturnBackRoute();
        return route != null ? route : ForagingAxeManager.INSTANCE.resolveTarget(this.getConsumerCallback(), this.resolveForest());
    }

    @Override
    public SettingCategory getSettingCategory() { return generalCategory; }

    @Override
    public List getFeatureSettings() { return foragingStats; }

    @Override
    public MacroTravelSettings getTravelConfig() { return travel; }

    public static final void updateStatePrimary() {
        ForagingMacroHelper.onRouteWaypointReached(INSTANCE.getSkipWaypointsWithoutTreeCenter());
    }

    public static final void updateStateSecondary() {
        if (ENABLED) {
            ForagingMacroHelper.failRouteExecution(INSTANCE);
            return;
        }
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Route failure, retrying");
        cachePrimary.invalidateAll();
        ENABLED = true;
        enabled = false;
    }

    public static final void updateStateFallback() { currentPhase = Phase.FORAGING; }

    public final void updateStateAux() {
        items = ForagingTargetScorer.scanNearbyOtherPlayers();
    }

    public static final Unit onLabel(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public final void applyIterable(Iterable iterable) {
        for (Object item : iterable) {
            cachePrimary.put((BlockPos) item, Unit.INSTANCE);
        }
    }

    public final void applyIterablePrimary(Iterable iterable) {
        for (Object item : iterable) {
            cache.put((BlockPos) item, Unit.INSTANCE);
        }
    }

    public final void applyCollection(Collection collection) {
        ForagingMacroHelper.recordBrokenSweepCollection(collection);
    }

    public static final Iterable resolveIterableForBlockPos(BlockPos pos) {
        return ForagingEventSupport.collectNeighborCube(pos);
    }

    public static final boolean matchesSeenSet(HashSet set, BlockPos pos) {
        return !set.contains(pos) && INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos));
    }

    public static final Unit onItems(List list, Set set) {
        return ForagingEventSupport.reportSweepAudit(INSTANCE, list, set);
    }

    public static final void processDistance(double x, double y, double z) {
        ForagingEventSupport.processSweepSound(INSTANCE, x, y, z);
    }

    public static final void processDistancePrimary(double x, double y, double z) {
        ForagingEventSupport.processScrapeParticle(INSTANCE, x, y, z);
    }

    public final boolean canHandleBlockPos(BlockPos pos, BlockState blockState) {
        return ForagingTargetScorer.canSelectBlock(this.getForagingBlock(), cache, pos);
    }

    public final boolean canHandleBlockPos(BlockPos pos) {
        return cache.getIfPresent(pos) == null
            && cachePrimary.getIfPresent(pos) == null
            && cacheSecondary.getIfPresent(pos) == null
            && this.getForagingBlock().matchesState(WorldUtils.getBlockStateOrCached(pos));
    }

    public static final double computeDistance(ForagingMacroFeature macro, BlockPos fromPos, BlockPos toPos, BlockState state) {
        return ForagingTargetScorer.scoreTransitionTarget(macro, fromPos, toPos, items);
    }

    public static final double computeDistance(ForagingMacroFeature macro, BlockPos pos, BlockState state) {
        return ForagingTargetScorer.scoreInitialTarget(macro, pos, items);
    }

    public final double resolveDistanceForBlockPos(BlockPos pos) {
        return ForagingTargetScorer.scoreInitialTarget(this, pos, items);
    }

    public final double resolveDistanceForBlockPos(BlockPos pos, float rotationAngle) {
        return ForagingTargetScorer.computeVerticalAndAnglePenalty(this.getForagingBlock(), pos, rotationAngle);
    }

    public final Pair getPair() {
        return ForagingTargetScorer.selectBestTreeClusterPair(this, context);
    }

    public final BlockPos getBlockPos() {
        return contextPrimary instanceof ForagingRoute route
            ? route.resolveBlockPos(RouteExecutor.INSTANCE.getPrimaryCount())
            : null;
    }

    public final BlockMiningController.MiningSettings computeConsumerCallback(Runnable onBroken, Runnable onFailed) {
        int selector = this.getTreeSelector();
        boolean instaMine = this.getInstaMineBlocks() && (selector < 7 || selector >= 9);
        return new BlockMiningController.MiningSettings(instaMine, 4.2, this.getRotationDurationMultiplier().doubleValue(), onBroken, onFailed);
    }

    public static final boolean matchesPlayer(Player player) {
        return !Objects.equals(player, MinecraftAccessor.getPlayer());
    }

    public final void applyLabel(String str) {
        if (NebulaClient.INSTANCE.hasRole(Role.Alpha)) {
            NebulaChatLogger.logText(this.getMacroName(), str);
        }
    }

    public static final CharSequence resolveTextForLabel(String str) {
        return !str.isEmpty() ? CharsKt.titlecase(str.charAt(0)) + str.substring(1) : str;
    }

    public final String getLabel() {
        return ForagingMacroHelper.formatStatusLabel();
    }

    private String resolveForest() {
        return ForagingMacroHelper.resolveForest(this.getTreeSelector());
    }

    private SkyBlockProfileTracker.Stage getConsumerCallback() {
        return ForagingMacroHelper.resolveTargetStage(this.getTreeSelector());
    }

    public static final SkyBlockProfileTracker.Stage computeConsumerCallback(ForagingMacroFeature macro) {
        return macro.getConsumerCallback();
    }

    public final ForagingBlock getForagingBlock() {
        return ForagingMacroHelper.resolveForagingBlock(this.getTreeSelector());
    }

    public final int getCount() {
        return switch (this.getMaxHelixTreeSize()) {
            case 0 -> 80;
            case 1 -> 180;
            default -> 250;
        };
    }

    public final int getCountPrimary() {
        return switch (this.getMaxFigTreeSize()) {
            case 0 -> 120;
            case 1 -> 210;
            default -> 400;
        };
    }

    public final long getTimestamp() {
        return DurationKt.toDuration(this.getApproachingTreeTimeout().longValue(), DurationUnit.SECONDS);
    }

    public final long getTimestampPrimary() {
        long seconds = switch (this.getTreeSelector()) {
            case 6 -> this.getFigTreeTimeout().longValue();
            case 7 -> this.getMangroveTreeTimeout().longValue();
            case 8 -> this.getHelixTreeTimeout().longValue();
            default -> 30L;
        };
        return DurationKt.toDuration(seconds, DurationUnit.SECONDS);
    }

    public final boolean getShowHud() { return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
    public final boolean getShowSweepOverlay() { return (Boolean) showSweepOverlaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    private int getTreeSelector() { return ((Number) treeSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue(); }
    public final Number getRotationDurationMultiplier() { return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    public final boolean getInstaMineBlocks() { return (Boolean) instaMineBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    private boolean getUseEtherwarpToTopBranches() { return (Boolean) useEtherwarpToTopBranchesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    private void setUseEtherwarpToTopBranches(boolean flag) { useEtherwarpToTopBranchesSetting.setValueDelegate(this, DELEGATED_PROPERTIES[5], flag); }
    public final Number getEtherwarpRotationDurationMultiplier() { return (Number) etherwarpRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    public final int getMaxFigTreeSize() { return ((Number) maxFigTreeSizeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue(); }
    public final int getMaxHelixTreeSize() { return ((Number) maxHelixTreeSizeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue(); }
    public final Number getFigAxeThrowThreshold() { return (Number) figAxeThrowThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
    private Number getFigTreeTimeout() { return (Number) figTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
    private Number getMangroveTreeTimeout() { return (Number) mangroveTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]); }
    private Number getHelixTreeTimeout() { return (Number) helixTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    private Number getApproachingTreeTimeout() { return (Number) approachingTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]); }
    private boolean getRouteMode() { return (Boolean) routeModeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    private NamedSettingOption getConfiguredRoute() { return (NamedSettingOption) configuredRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]); }
    private boolean getSkipWaypointsWithoutTreeCenter() { return (Boolean) skipWaypointsWithoutTreeCenterSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]); }
    public final boolean getJungleWarpUnlocked() { return (Boolean) jungleWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]); }
    private NamedSettingOption getConfiguredReturnBackRoute() { return (NamedSettingOption) configuredReturnBackRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]); }

    public final SettingCategory getBeaconSolverCategory() { return beaconSolverCategory; }
    public final SettingCategory getSignalEnhancerSolverCategory() { return signalEnhancerSolverCategory; }
    public final MacroStatsTracker.NamedEntry getTreesChopped() { return treesChopped; }
    public final MacroStatsTracker.NamedEntry getWhispers() { return whispers; }
    public final MacroStatsTracker.NamedEntry getHOTFXP() { return hOTFXP; }
    public final Cache getCache() { return cache; }
    public final Cache getCachePrimary() { return cachePrimary; }
    public final Cache getCacheSecondary() { return cacheSecondary; }
    public final List getItems() { return items; }
    public final ConfigurableBlockSelector getContextAlt() { return context; }
    public final ForagingTreeStrategy getForagingTreeStrategy() { return foragingTreeStrategy; }

    public static final class ConsumerCallback implements Function1 {
        public final Vec3 vec;
        public final double distance;

        public ConsumerCallback(Vec3 vec, double distance) {
            this.vec = vec;
            this.distance = distance;
        }

        public final Boolean resolveFlagForEntity(Entity entity) {
            return ForagingTargetScorer.isEntityWithinDistance(entity, this.vec, this.distance);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForEntity((Entity) obj);
        }
    }

    public static final class FailedNavigateEntry implements MacroTravelTask {
        public boolean enabled;
        public Function0 function;

        @Override
        public void start(Function0 action, Function1 callback) {
            if (this.enabled) {
                return;
            }
            if (this.function == null) {
                ClientEventBus.processPayloadPrimary(this);
            }
            this.function = action;
            ForagingMacroHelper.startReturnNavigation(this, action, callback, this::updateState);
        }

        @Override
        public void cancel() {
            this.enabled = true;
            this.updateState();
            RouteExecutor.INSTANCE.stopTask();
        }

        private void updateState() {
            this.function = null;
            ClientEventBus.processPayload(this);
        }

        @Subscribe
        public final void onStart(ClientTickEvent.Start start) {
            Function0 activeAction = this.function;
            if (activeAction != null
                && SkyBlockProfileTracker.INSTANCE.isAltActive()
                && SkyBlockProfileTracker.INSTANCE.isFallbackActive()
                && PathfindingMapCache.INSTANCE.isActive()
                && (Boolean) ForagingMacroFeature.INSTANCE.getOverlayHud().getPredicate().invoke()) {
                this.cancel();
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                activeAction.invoke();
            }
        }

        public static final void processFailedNavigateEntry(FailedNavigateEntry entry, Function0 action) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            entry.updateState();
            action.invoke();
        }

        public static final Unit onFailedNavigateEntry(FailedNavigateEntry entry, Function0 action, Function1 callback) {
            entry.start(action, callback);
            return Unit.INSTANCE;
        }

        public static final void processFailedNavigateEntry(FailedNavigateEntry entry, Function1 callback, Function0 action) {
            ForagingMacroHelper.handleReturnRetry(entry, callback, action, entry::updateState);
        }
    }

    public enum Phase {
        IDLE, FETCHING_SWEEP, FORAGING;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class ConsumerCallbackPrimary implements Function1 {
        public static final ConsumerCallbackPrimary INSTANCE = new ConsumerCallbackPrimary();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof Player;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }

    public static final class ForagingHudComposables {
        public static final ForagingHudComposables INSTANCE = new ForagingHudComposables();
        public static Function2 function = ComposableLambdaKt.composableLambdaInstance(
            1864902409,
            false,
            (Function2) (composer, number) -> composeContent((Composer) composer, ((Number) number).intValue())
        );

        public static final Unit composeContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                ForagingMacroHudView.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getFunction() {
            return function;
        }

        public static final class ForagingMacroHudView {
            @Composable
            @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
            public static final void renderSection(Composer composer, int idx) {
                ForagingHudRenderer.renderForagingSection(
                    composer,
                    idx,
                    ForagingMacroHudView::getRatio,
                    ForagingStatsSection.INSTANCE.getFunction(),
                    (c, changed) -> composeContent(idx, (Composer) c, ((Number) changed).intValue())
                );
            }

            public static final float getRatio() {
                return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Foraging);
            }

            public static final Unit composeContent(int idx, Composer composer, int changed) {
                renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                return Unit.INSTANCE;
            }

            public static final class ForagingStatsSection {
                public static final ForagingStatsSection INSTANCE = new ForagingStatsSection();
                public static Function3 function = ComposableLambdaKt.composableLambdaInstance(
                    -962183360,
                    false,
                    (Function3) (col, composer, number) ->
                        composeContent((ColumnScope) col, (Composer) composer, ((Number) number).intValue())
                );

                public final Function3 getFunction() {
                    return function;
                }

                @Composable
                @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
                public static final Unit composeContent(ColumnScope columnScope, Composer composer, int idx) {
                    return ForagingHudRenderer.renderForagingStatsContent(
                        columnScope,
                        composer,
                        idx,
                        HotfSessionTracker.INSTANCE.getUiState()
                    );
                }

                public static final class HotfSessionTracker {
                    public static final HotfSessionTracker INSTANCE = new HotfSessionTracker();
                    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(0L);
                    public static boolean enabled;

                    @Subscribe
                    public final void onReceive(ChatEvent.Receive receive) {
                        ForagingHudRenderer.handleRewardChatEvent(receive);
                    }

                    @Subscribe
                    public final void onStart(ClientTickEvent.Start start) {
                        if (!ForagingHudRenderer.isOnWhisperIsland()) {
                            enabled = false;
                        } else if (!enabled) {
                            enabled = true;
                            long initialTotal = ForagingHudRenderer.scanInitialTabWhispers();
                            if (initialTotal > 0L) {
                                uiState.setValue(initialTotal);
                            }
                        }
                    }

                    @Subscribe
                    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
                        if (ForagingHudRenderer.isOnWhisperIsland()) {
                            long updated = ForagingHudRenderer.scanUpdatedTabWhispers(tabListUpdateEvent);
                            if (updated > 0L) {
                                uiState.setValue(updated);
                            }
                        }
                    }

                    public final long getUiState() {
                        State state = uiState;
                        return ((Number) state.getValue()).longValue();
                    }
                }
            }
        }
    }
}
