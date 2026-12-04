package zip.nebula.client.feature.mining;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.TimeMark;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.SkyBlockEvents.PickaxeAbilityEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.MiningMacroCoordinator;
import zip.nebula.client.feature.mining.block.MiningMacroSettingsInit;
import zip.nebula.client.feature.mining.block.MiningMacroTargetEvaluator;
import zip.nebula.client.feature.mining.commissions.GlaciteLanternPlacer;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.MiningSessionController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.core.PristineDropTracker;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftCampfireTask;
import zip.nebula.client.feature.mining.vein.solver.MiningVeinController;
import zip.nebula.client.feature.mining.vein.solver.SiteMiningSession;
import zip.nebula.client.feature.mining.vein.solver.VeinBlockCandidateStrategy;
import zip.nebula.client.feature.mining.vein.solver.VeinBreakBatch;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.module.mining.MiningModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockCandidateStrategy;
import zip.nebula.client.util.world.BlockTargetFilter;

public final class MiningMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final MiningMacroFeature INSTANCE = new MiningMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(MiningMacroFeature.class, "miningTarget", "getMiningTarget()I", 0), new MutablePropertyReference1Impl(MiningMacroFeature.class, "customTargets", "getCustomTargets()Ljava/util/List;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "addBlockId", "getAddBlockId()Lzip/nebula/client/config/setting/Keybind;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "pureOresSelector", "getPureOresSelector()[I", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "gemstonesSelector", "getGemstonesSelector()[I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "killGoblins", "getKillGoblins()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "reach", "getReach()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "movement", "getMovement()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "sneak", "getSneak()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "packetMining", "getPacketMining()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "optimizeMiningSpread", "getOptimizeMiningSpread()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "miningSpreadHeatmap", "getMiningSpreadHeatmap()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "msbOnTopaz", "getMsbOnTopaz()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "coldManagement", "getColdManagement()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "coldThreshold", "getColdThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "useCampfire", "getUseCampfire()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "heatManagement", "getHeatManagement()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "heatTrigger", "getHeatTrigger()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "heatBottleCount", "getHeatBottleCount()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "routeMode", "getRouteMode()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "dynamicMode", "getDynamicMode()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "stayOnSameY", "getStayOnSameY()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "skipMinedVeins", "getSkipMinedVeins()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "selectedMiningRoute", "getSelectedMiningRoute()Lzip/nebula/client/feature/routes/MiningRoute;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "renderRoute", "getRenderRoute()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "dontMineOnItemPlaceWaypoint", "getDontMineOnItemPlaceWaypoint()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "anchorBlocksMode", "getAnchorBlocksMode()I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "skipWaypointsWithoutAnchors", "getSkipWaypointsWithoutAnchors()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "etherwarpRotationDurationMultiplier", "getEtherwarpRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "itemPlaceRotationDurationMultiplier", "getItemPlaceRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "useWalkingRotations", "getUseWalkingRotations()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "configuredReturnBackRoute", "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "fuelType", "getFuelType()I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "usePickaxeAbility", "getUsePickaxeAbility()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "blueCheeseSwap", "getBlueCheeseSwap()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "minPickobulusBlocks", "getMinPickobulusBlocks()Ljava/lang/Number;", 0), new PropertyReference1Impl(MiningMacroFeature.class, "minManaPercent", "getMinManaPercent()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "placeDeployable", "getPlaceDeployable()Z", 0), new PropertyReference1Impl(MiningMacroFeature.class, "pristineLevel", "getPristineLevel()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "gemstoneType", "getGemstoneType()I", 0), new PropertyReference1Impl(MiningMacroFeature.class, "forceNPC", "getForceNPC()Z", 0),
        new PropertyReference1Impl(MiningMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final SettingCategory minerCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Miner", null, 2, null);
    public static final SettingCategory routeCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Route", null, 2, null);
    public static final SettingCategory returnBackCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Return Back", null, 2, null);
    public static final KeybindSetting toggleMiningMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Mining Macro", "Assign a key to toggle the Mining Macro", boolVal -> MiningMacroFeature.onEnabledSecondary(((Boolean) boolVal).booleanValue()), null, null, 48, null);
    public static final KeybindSetting addBlockIdSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputConstants.UNKNOWN, "Add Block ID", null, boolVal -> MiningMacroTasks.onEnabledPrimary(((Boolean) boolVal).booleanValue()), () -> INSTANCE.getMiningTarget() != 0, null, 36, null);
    public static final MiningMacroSettingsInit SETTINGS = new MiningMacroSettingsInit(INSTANCE, minerCategory, routeCategory, returnBackCategory);
    public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);

    public static Integer index;
    public static MiningRoute miningRoute;
    public static RouteBase contextPrimary;
    public static BlockTargetFilter contextSecondary;
    public static BlockMiningController.MiningSettings contextFallback;
    public static Set itemSet = SetsKt.emptySet();
    public static SkyBlockProfileTracker.Stage contextExtra = SkyBlockProfileTracker.Stage.UNKNOWN;
    public static boolean enabled;
    public static boolean ENABLED;
    public static boolean enabledPrimary;
    public static boolean ENABLED_PRIMARY;
    public static LivingEntity entity;
    public static boolean enabledSecondary;
    public static RotationHandle contextAux;
    public static Double score;
    public static final GoldenGoblinCombatTask itBelongsToAnotherPlayer = new GoldenGoblinCombatTask(INSTANCE.getMacroName());
    public static boolean ENABLED_SECONDARY;
    public static BlockPos BLOCK_POS;
    public static BlockPos BLOCK_POS_PRIMARY;
    public static Job activeJob;
    public static final MiningVeinController miningVeinController = MiningMacroSettingsInit.createVeinController(INSTANCE);
    public static final SiteMiningSession siteMiningSession = MiningMacroSettingsInit.createSiteSession(INSTANCE);
    public static int count = INSTANCE.getMiningTarget();
    public static final List items = CollectionsKt.plus(CollectionsKt.plus(INSTANCE.getBaseEventSubscribers(), miningVeinController.getMovementState()), siteMiningSession.getMovementState());
    public static VeinBreakBatch contextNext;
    public static RotationHandle contextAlt;
    public static int tickCounter;
    public static TimeMark timeMark;
    public static Integer indexPrimary;
    public static GlaciteLanternPlacer.MiningDeployableEntry contextActive;
    public static MineshaftCampfireTask mineshaftCampfireTask;
    public static MiningTargetController contextCached;
    public static Double scorePrimary;
    public static List itemsPrimary = CollectionsKt.emptyList();
    public static boolean ENABLED_FALLBACK;
    public static boolean ENABLED_EXTRA;
    public static boolean enabledFallback;
    public static final Cache cache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public static final HashSet seenSet = new HashSet();
    public static final VeinClaimCache contextPending = MiningMacroSettingsInit.createClaimCache();
    public static volatile Set itemSetPrimary = SetsKt.emptySet();
    public static BlockPos blockPos;
    public static final Cache cachePrimary = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public static final List itemsSecondary = CollectionsKt.listOf(MiningMacroSettingsInit.MINING_TOOL_KEYWORDS);
    public static final Set itemSetSecondary = SetsKt.setOf(MiningMacroSettingsInit.GLACITE_ZONE_NAMES);

    public MiningMacroFeature() {
        super("Mining Macro", MiningModule.INSTANCE, null, 0L, 12, null);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        MiningMacroCoordinator.onReceiveChat(this, receive);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        MiningMacroTasks.onStart(this, start);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        MiningMacroTasks.onRender3DEvent(this, render3DEvent);
    }

    @Subscribe(priority = 169)
    public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (ENABLED_FALLBACK) {
            warpOutFailsafeEvent.cancel();
        }
    }

    @Subscribe
    public final void onStarted(MacroLifecycleEvent.Started started) {
        PristineDropTracker.INSTANCE.updateStatePrimary();
    }

    @Subscribe
    public final void onCountHolderSecondary(PickaxeAbilityEvent.CountHolderSecondary countHolderSecondary) {
        if (this.getContextSecondaryAlt() == siteMiningSession) {
            siteMiningSession.updateStateFallback();
        }
    }

    @Override
    public List getEventSubscribers() {
        return items;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return SETTINGS.hudSettings;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleMiningMacroSetting;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    @Override
    public HealingPolicy getActiveRoute() {
        return MineshaftCoordinatorFeature.INSTANCE.getHealingPolicy();
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return SETTINGS.getConfiguredReturnBackRoute(this);
    }

    @Override
    public String getNoReturnReason() {
        return SETTINGS.noReturnReason;
    }

    @Override
    public boolean shouldReturnBack() {
        return MiningMacroCoordinator.shouldReturnBack();
    }

    @Override
    public boolean isInCriticalAction() {
        return ENABLED && !MithrilGourmandHandler.INSTANCE.isRunning() && !MineshaftHostBridgeFeature.INSTANCE.isEntry();
    }

    @Override
    public void onReturned() {
        this.updateStateDerived();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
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

    @Override
    public void clearRuntimeState() {
        MiningMacroTasks.clearRuntimeState(this);
    }

    @Override
    public boolean onEnable() {
        return MiningMacroCoordinator.onEnableMacro(this, this.evaluateNativeState());
    }

    @Override
    public void onDisable() {
        MiningMacroCoordinator.onDisableMacro(this);
    }

    final boolean evaluateNativeState() {
        index = this.getIndex();
        if (index == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No valid mining tool found in your hotbar!");
            return false;
        }
        boolean routeMode = this.getRouteMode();
        if (routeMode) {
            miningRoute = this.getSelectedMiningRoute();
            if (miningRoute == null) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "No mining route selected!");
                return false;
            }
            itemSet = miningRoute.getEntries();
        } else {
            miningRoute = null;
            itemSet = SetsKt.emptySet();
        }
        int anchorMode = this.getAnchorBlocksMode();
        Function0<List> anchorSupplier = (routeMode && anchorMode >= 2) ? MiningMacroFeature::getItems : null;
        boolean anchorWhitelist = anchorMode == 2;
        Function2<BlockPos, BlockState, Boolean> candidatePredicate = (pos, state) ->
            MiningMacroFeature.matchesMiningMacroFeaturePrimary(this, pos, state);

        int target = this.getMiningTarget();
        double reach = this.getReach().doubleValue();
        boolean useSpread = target != 6 && this.getOptimizeMiningSpread();
        VeinTargetSelector veinSelector = useSpread
            ? new VeinTargetSelector(MiningMacroFeature::isReadyItem, MiningMacroFeature::getCount)
            : null;
        BlockCandidateStrategy candidateStrategy = useSpread
            ? new VeinBlockCandidateStrategy(veinSelector)
            : BlockCandidateStrategy.Neutral.INSTANCE;

        ConfigurableBlockSelector selector;
        switch (target) {
            case 0 -> {
                List rawTargets = this.getCustomTargets();
                Set<Block> customBlocks = new LinkedHashSet<>();
                if (rawTargets != null) {
                    for (Object rawObj : rawTargets) {
                        if (rawObj == null) {
                            continue;
                        }
                        String id = rawObj.toString().trim().toLowerCase();
                        if (id.isEmpty()) {
                            continue;
                        }
                        String targetPath = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
                        for (Block block : BuiltInRegistries.BLOCK) {
                            if (Objects.equals(BuiltInRegistries.BLOCK.getKey(block).getPath(), targetPath)) {
                                customBlocks.add(block);
                                break;
                            }
                        }
                    }
                }
                if (customBlocks.isEmpty()) {
                    NebulaChatLogger.processTextSecondary(this.getMacroName(), "No valid custom target blocks configured!");
                    return false;
                }
                MiningBlock customBlock = new MiningBlock("Custom", 0, customBlocks, state -> true);
                selector = MiningTargetProfiles.INSTANCE.createAngleOnlyProfile(
                    SetsKt.setOf(customBlock), reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
                );
            }
            case 1 -> selector = MiningTargetProfiles.createMithrilFastestProfileDefault(
                MiningTargetProfiles.INSTANCE, reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy, null, 32, null
            );
            case 2 -> selector = MiningTargetProfiles.INSTANCE.createMithrilHighestTierProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 3 -> selector = MiningTargetProfiles.INSTANCE.createMithrilFastestWithTitaniumProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 4 -> selector = MiningTargetProfiles.INSTANCE.createMithrilHighestTierWithTitaniumProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 5 -> {
                List<MiningBlock> allPureOres = new ArrayList<>(MiningBlockPresets.PureCoal.INSTANCE.getAquamarinePreset());
                int[] selected = this.getPureOresSelector();
                Set<MiningBlock> chosen = new LinkedHashSet<>();
                if (selected != null) {
                    for (int selIdx : selected) {
                        if (selIdx >= 0 && selIdx < allPureOres.size()) {
                            chosen.add(allPureOres.get(selIdx));
                        }
                    }
                }
                if (chosen.isEmpty()) {
                    chosen.addAll(allPureOres);
                }
                selector = MiningTargetProfiles.INSTANCE.createAngleOnlyProfile(
                    chosen, reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
                );
            }
            case 6 -> {
                List<MiningBlock> allGems = new ArrayList<>(MiningBlockPresets.Ruby.INSTANCE.getItemSet());
                int[] selected = this.getGemstonesSelector();
                Set<MiningBlock> chosen = new LinkedHashSet<>();
                if (selected != null) {
                    for (int selIdx : selected) {
                        if (selIdx >= 0 && selIdx < allGems.size()) {
                            chosen.add(allGems.get(selIdx));
                        }
                    }
                }
                if (chosen.isEmpty()) {
                    chosen.addAll(allGems);
                }
                selector = MiningTargetProfiles.INSTANCE.createGemstoneRouteProfile(
                    chosen, SETTINGS.getMsbOnTopaz(this), reach, anchorSupplier, candidatePredicate, anchorWhitelist
                );
            }
            case 7 -> selector = MiningTargetProfiles.INSTANCE.createGlaciteProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 8 -> selector = MiningTargetProfiles.INSTANCE.createAllUmberProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 9 -> selector = MiningTargetProfiles.INSTANCE.createHighUmberProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 10 -> selector = MiningTargetProfiles.INSTANCE.createAllTungstenProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 11 -> selector = MiningTargetProfiles.INSTANCE.createHighTungstenProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 12 -> selector = MiningTargetProfiles.INSTANCE.createAllUmberAndTungstenProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            case 13 -> selector = MiningTargetProfiles.INSTANCE.createHighUmberAndTungstenProfile(
                reach, anchorSupplier, candidatePredicate, anchorWhitelist, candidateStrategy
            );
            default -> {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "Unknown mining target: " + target);
                return false;
            }
        }
        contextSecondary = selector;
        contextCached = new MiningTargetController(selector, veinSelector);
        return true;
    }

    public final int getMiningTarget() { return ((Number) SETTINGS.miningTargetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue(); }
    public List getCustomTargets() { return (List) SETTINGS.customTargetsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    public void setCustomTargets(List list) { SETTINGS.customTargetsDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[1], list); }
    int[] getPureOresSelector() { return (int[]) SETTINGS.pureOresSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    int[] getGemstonesSelector() { return (int[]) SETTINGS.gemstonesSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    public boolean getKillGoblins() { return (Boolean) SETTINGS.killGoblinsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    Number getReach() { return SETTINGS.getReach(this); }
    public final Number getRotationDurationMultiplier() { return (Number) SETTINGS.rotationDurationMultiplierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
    public boolean getMovement() { return (Boolean) SETTINGS.movementDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
    public final boolean getSneak() { return (Boolean) SETTINGS.sneakDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
    boolean getPacketMining() { return SETTINGS.getPacketMining(this); }
    Number getRotationDistanceThreshold() { return SETTINGS.getRotationDistanceThreshold(this); }
    boolean getOptimizeMiningSpread() { return SETTINGS.getOptimizeMiningSpread(this); }
    public boolean getMiningSpreadHeatmap() { return (Boolean) SETTINGS.miningSpreadHeatmapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    boolean getSelectClosestRotations() { return SETTINGS.getSelectClosestRotations(this); }
    public boolean getColdManagement() { return (Boolean) SETTINGS.coldManagementDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]); }
    public Number getColdThreshold() { return (Number) SETTINGS.coldThresholdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]); }
    public boolean getUseCampfire() { return (Boolean) SETTINGS.useCampfireDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]); }
    public boolean getHeatManagement() { return (Boolean) SETTINGS.heatManagementDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]); }
    public Number getHeatTrigger() { return (Number) SETTINGS.heatTriggerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]); }
    public Number getHeatBottleCount() { return (Number) SETTINGS.heatBottleCountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]); }
    public boolean getRouteMode() { return (Boolean) SETTINGS.routeModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]); }
    public boolean getDynamicMode() { return (Boolean) SETTINGS.dynamicModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]); }
    public boolean getStayOnSameY() { return (Boolean) SETTINGS.stayOnSameYDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]); }
    MiningRoute getSelectedMiningRoute() { return SETTINGS.getSelectedMiningRoute(this); }
    public boolean getDontMineOnItemPlaceWaypoint() { return (Boolean) SETTINGS.dontMineOnItemPlaceWaypointDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[29]); }
    public int getAnchorBlocksMode() { return ((Number) SETTINGS.anchorBlocksModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30])).intValue(); }
    public boolean getSkipWaypointsWithoutAnchors() { return (Boolean) SETTINGS.skipWaypointsWithoutAnchorsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[31]); }
    public boolean getAutoRefuel() { return (Boolean) SETTINGS.autoRefuelDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[36]); }
    public Number getFuelThreshold() { return (Number) SETTINGS.fuelThresholdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[37]); }
    public boolean getUsePickaxeAbility() { return (Boolean) SETTINGS.usePickaxeAbilityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[42]); }
    public final boolean getBlueCheeseSwap() { return (Boolean) SETTINGS.blueCheeseSwapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[43]); }
    public Number getMinPickobulusBlocks() { return (Number) SETTINGS.minPickobulusBlocksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[44]); }
    public boolean getPlaceDeployable() { return (Boolean) SETTINGS.placeDeployableDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[46]); }
    public final int getGemstoneType() { return ((Number) SETTINGS.gemstoneTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[48])).intValue(); }
    public final boolean getForceNPC() { return (Boolean) SETTINGS.forceNPCDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[49]); }
    public final boolean getShowHud() { return (Boolean) SETTINGS.showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[50]); }

    public final String getLabel() { return MiningMacroCoordinator.getNoShaftSupportReason(this); }
    public final String getLabelPrimary() { return MiningMacroCoordinator.getMineshaftUnavailableReason(); }
    public final Integer getIndex() { return MiningMacroTargetEvaluator.findMiningToolHotbarSlot(); }
    public final List getItemsSecondary() { return itemsSecondary; }
    public final MiningSessionController getContextSecondaryAlt() { return count >= 8 && count < 14 ? siteMiningSession : miningVeinController; }
    public final String resolveCustom() { return MiningMacroTasks.resolveCustom(this); }

    public final boolean canHandleDistance(double reach, Function1 callback) {
        return this.getUsePickaxeAbility() && PickaxeAbilityManager.INSTANCE.isCount(
            this.getMinPickobulusBlocks().intValue(),
            SETTINGS.getMinManaPercent(this).doubleValue() / 100.0,
            reach,
            callback
        );
    }

    public final void updateStateAlt() {
        this.clearRuntimeState();
        ENABLED = false;
        enabledFallback = true;
    }

    public final void updateStateDerived() {
        if (!enabledFallback) {
            return;
        }
        enabledFallback = false;
        if (index != null) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, index.intValue(), "mining-pickaxe", null, 4, null);
        }
        ENABLED = true;
    }

    public boolean isReadySnapshot() { return MiningMacroTargetEvaluator.isDynamicVeinModeActive(this); }
    public boolean isReadyCurrent() { return MiningMacroCoordinator.tryStartHotmUpgradeIfIdle(this); }
    public boolean isReadyParsed() { return MiningMacroCoordinator.tryStartGourmand(this); }
    public boolean isReadyDetailed() { return MiningMacroCoordinator.tryActivatePickaxeAbility(this); }
    public boolean isReadyVerified() { return MiningMacroTargetEvaluator.acquireNextTarget(this); }
    public boolean isReadyExtra() { return MiningMacroTasks.isReadyExtra(this); }
    public boolean isReadyAlt() { return MiningMacroTasks.isReadyAlt(this); }
    public boolean isReadyShared() { return MiningMacroTasks.isReadyShared(this); }
    public boolean isReadyResolved() { return MiningMacroTasks.isReadyResolved(this); }
    public boolean isReadyFiltered() { return MiningMacroTasks.isReadyFiltered(this); }
    public boolean isReadyGrouped() { return MiningMacroTasks.isReadyGrouped(this); }
    public boolean isReadyFormatted() { return MiningMacroTasks.isReadyFormatted(this); }
    public boolean isReadySummary() { return MiningMacroTasks.isReadySummary(this); }
    static final boolean isReadyItem() { return SETTINGS.getOptimizeMiningSpread(INSTANCE); }
    static final int getCount() { return MiningStatsFetcher.INSTANCE.getCountSecondary(); }
    static final List getItems() { return miningRoute.resolveItems(RouteExecutor.INSTANCE.getPrimaryCount()); }

    public int resolveCountForDistance(double value) {
        return (int) Math.floor(value - 0.001);
    }

    public boolean canHandleBlockPos(BlockPos pos) {
        return scorePrimary == null || pos.getY() > this.resolveCountForDistance(scorePrimary);
    }

    public boolean canHandleBlockPos(BlockPos pos, BlockState state) {
        return MiningMacroTargetEvaluator.canBlockMatchSameY(pos, state);
    }

    public boolean canHandleBlockPos(BlockPos targetPos, BlockPos standPos, BlockState standState) {
        return MiningMacroTargetEvaluator.canAimFromStandPos(targetPos, standPos, standState);
    }

    public boolean canHandleBlockPosPrimary(BlockPos pos) {
        return MiningMacroTargetEvaluator.canWalkToBlockPos(pos);
    }

    public boolean canHandleBlockPosPrimary(BlockPos pos, BlockState state) {
        return MiningMacroTasks.canHandleBlockPosPrimary(this, pos, state);
    }

    public boolean canHandleBlockPosSecondary(BlockPos pos) {
        return MiningMacroTargetEvaluator.isDynamicBlockAllowed(this, pos);
    }

    public boolean canHandleBlockPosSecondary(BlockPos pos, BlockState state) {
        return MiningMacroTargetEvaluator.isBlockCandidateValid(this, pos, state);
    }

    public boolean canHandleEntity(LivingEntity livingEntity) {
        return livingEntity.isAlive()
            && MobHeadTextureUtil.matchesEntityAlt(livingEntity)
            && Objects.equals(livingEntity.getName().getString(), "Goblin ");
    }

    public boolean canHandleEntity(LivingEntity livingEntity, Vec3 eyePos, double range) {
        return this.canHandleEntity(livingEntity) && livingEntity.getBoundingBox().distanceToSqr(eyePos) <= range * range;
    }

    public LivingEntity getEntity() {
        return MiningMacroTasks.getEntity(this);
    }

    public BlockPos transformBlockPos(BlockPos pos, Vec3 vec, BrokenBlockTracker tracker) {
        return MiningMacroTasks.transformBlockPos(this, pos, vec, tracker);
    }

    public static Vec3 computeVec(MiningMacroFeature feature, LivingEntity entity, Vec3 eyePos, double range, int mask, Object marker) {
        Vec3 resolvedEye = (mask & 2) != 0 ? MinecraftAccessor.getPlayer().getEyePosition() : eyePos;
        double resolvedRange = (mask & 4) != 0 ? MinecraftAccessor.getPlayer().entityInteractionRange() : range;
        return MiningMacroTasks.resolveVecForEntity(feature, entity, resolvedEye, resolvedRange);
    }

    public AutoDrillRefuelTask.Settings resolveContextForTask(Runnable task) {
        int fuelType = SETTINGS.getFuelType(this);
        String fuelName = fuelType == 0 ? "" : AutoDrillRefuelTask.INSTANCE.getLabelArray()[fuelType - 1];
        return new AutoDrillRefuelTask.Settings(fuelName, SETTINGS.getAutoBuyFuel(this), index, task);
    }

    public void applyContext(GlaciteLanternPlacer.MiningDeployableEntry entry) {
        MiningMacroCoordinator.tickDeployablePlacement(this, entry);
    }

    public void applyMineshaftCampfireTask(MineshaftCampfireTask campfireTask) {
        MiningMacroTasks.applyMineshaftCampfireTask(this, campfireTask);
    }

    void applyEnabled(boolean shouldWarpCamp, boolean waitForColdReset, Function0 action) {
        MiningMacroCoordinator.scheduleCampWarp(this, shouldWarpCamp, waitForColdReset, action);
    }

    void applyFunction(Function0 action) {
        this.applyEnabled(true, true, action);
    }

    public void resetState() {
        this.updateStateDeferred();
        tickCounter = 0;
        timeMark = null;
        indexPrimary = null;
    }

    public static final void updateState() { MiningMacroTasks.updateState(); }
    public static final void updateStatePrimary() { MiningMacroTasks.updateStatePrimary(); }

    public void updateStateSecondary() {
        entity = null;
        enabledSecondary = false;
        if (contextAux != null) {
            contextAux.processTarget();
        }
        contextAux = null;
        score = null;
    }

    public static final void updateStateFallback() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
    }

    public void updateStateExtra() {
        itBelongsToAnotherPlayer.processTarget();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopTask();
        RouteExecutor.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.resetState();
        this.getContextSecondaryAlt().cancelActiveRotation();
    }

    public void updateStateNext() { MiningMacroTargetEvaluator.startDynamicSpotWalk(this); }
    public void updateStateActive() { MiningMacroTargetEvaluator.stopDynamicWalk(this); }
    public void updateStateCurrent() { MiningMacroTasks.updateStateCurrent(this); }

    public void updateStatePending() {
        ENABLED = false;
        this.updateStateExtra();
        Vec3 returnVec = MinecraftAccessor.getPlayer().position();
        this.getContextSecondaryAlt().onBlockBrokenTick();
        this.applyFunction(() -> onVec(returnVec));
    }

    public void updateStateInitial() { MiningMacroCoordinator.startRouteExecution(this); }
    public static final void updateStateFinal() { ENABLED = true; }
    public void updateStateLocal() { MiningMacroTargetEvaluator.pollMidWalkDynamicScan(); }
    public static final void updateStateShared() { ENABLED = true; }
    public void updateStateScoped() { MiningMacroTasks.updateStateScoped(this); }

    public void updateStateDeferred() {
        if (contextAlt != null) {
            contextAlt.processTarget();
        }
        contextAlt = null;
        contextNext = null;
    }

    public void updateStateResolved() {
        if (contextCached != null) {
            MiningTargetController controller = contextCached;
            itemsPrimary = controller.pollRespawnedBlocks(
                this.getMiningSpreadHeatmap(),
                () -> MiningMacroTasks.resolveIterableForContext(controller)
            );
        }
    }

    public void updateStateTracked() { MiningMacroTasks.updateStateTracked(this); }

    public static final Unit onVec(Vec3 vec) {
        if (INSTANCE.isReadySnapshot()) {
            INSTANCE.getContextSecondaryAlt().returnToAnchor(BlockPos.containing(vec.x, vec.y - 0.01, vec.z));
        }
        ENABLED = true;
        return Unit.INSTANCE;
    }

    public static final Unit onBlockPos(BlockPos pos) {
        cache.put(pos, Unit.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final Unit onEnabled(boolean registerMineshaftBridge) {
        MiningStatsFetcher.INSTANCE.applyTask(() -> MiningMacroCoordinator.handlePostStatsFetch(INSTANCE, registerMineshaftBridge));
        return Unit.INSTANCE;
    }

    public static final Unit onEnabledSecondary(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean matchesRotation(Rotation rotation) { return !INSTANCE.getContextSecondaryAlt().isAimedAtTarget(rotation); }
    public static final boolean matchesMiningMacroFeaturePrimary(MiningMacroFeature feature, BlockPos pos, BlockState state) { return MiningMacroTargetEvaluator.matchesVeinBlockCandidate(feature, pos, state); }
    public static final boolean matchesMiningMacroFeatureAlt(MiningMacroFeature feature, BlockState state) { return MiningMacroTargetEvaluator.matchesCurrentTargetState(state); }
    public static final boolean matchesMiningMacroFeatureAlt(MiningMacroFeature feature, BlockPos pos, Vec3 vec) { return MiningMacroTargetEvaluator.canAimWithinTwelveBlocks(pos, vec); }
    public static final Object executeAsync(MiningMacroFeature feature, Continuation continuation) { return MiningMacroTargetEvaluator.solvePrimaryVeinRoute(feature, continuation); }
    public static final Object executeAsync(MiningMacroFeature feature, BlockPos pos, Continuation continuation) { return MiningMacroTargetEvaluator.solveCloserVeinRoute(feature, pos, continuation); }

    public static final Job getActiveJob() { return activeJob; }
    public static final void setActiveJob(Job job) { activeJob = job; }
    public static final BlockPos getBLOCK_POS() { return BLOCK_POS; }
    public static final void setBLOCK_POS(BlockPos pos) { BLOCK_POS = pos; }
    public static final BlockPos getBLOCK_POS_PRIMARY() { return BLOCK_POS_PRIMARY; }
    public static final void setBLOCK_POS_PRIMARY(BlockPos pos) { BLOCK_POS_PRIMARY = pos; }
}
