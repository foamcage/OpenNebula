package zip.nebula.client.feature.mining.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Reflection;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningHudComposables;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.MithrilGourmandHandler;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.MiningVeinController;
import zip.nebula.client.feature.mining.vein.solver.SiteMiningSession;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.ui.hud.core.HudComposeLocals;

public final class MiningMacroSettingsInit {

    public static final String[] MINING_TARGET_OPTIONS = new String[] {
        "Custom",
        "Mithril (Lowest to Highest)",
        "Mithril (Highest to Lowest)",
        "Mithril (Titanium)",
        "Mithril (Titanium, Highest to Lowest)",
        "Pure Ores",
        "Gemstones",
        "Glacite",
        "Umber",
        "Umber (Only High)",
        "Tungsten",
        "Tungsten (Only High)",
        "Umber & Tungsten",
        "Umber & Tungsten (Only High)"
    };

    public static final String[] ANCHOR_BLOCK_MODES = new String[] {
        "None", "Blacklist", "Whitelist", "First Priority", "Last Priority"
    };

    public static final String[] FUEL_TYPE_OPTIONS = new String[] {
        "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel"
    };

    public static final String[] GEMSTONE_PRICING_TIERS = new String[] {
        "Flawed", "Fine", "Flawless", "Perfect"
    };

    public static final String[] MINING_TOOL_KEYWORDS = new String[] {
        "Drill", "Pickaxe", "Pickonimbus", "Bingonimbus", "Gemstone Gauntlet", "Shovel", "Stonk"
    };

    public static final String[] GLACITE_ZONE_NAMES = new String[] {
        "Dwarven Base Camp", "Glacite Tunnels", "Fossil Research Center", "Great Glacite Lake"
    };

    public DropdownSetting miningTargetDelegate;
    public StringListSetting customTargetsDelegate;
    public OrderableMultiSelectSetting pureOresSelectorDelegate;
    public OrderableMultiSelectSetting gemstonesSelectorDelegate;
    public ToggleSetting killGoblinsDelegate;
    public SliderSetting reachDelegate;
    public SliderSetting rotationDurationMultiplierDelegate;
    public ToggleSetting movementDelegate;
    public ToggleSetting sneakDelegate;
    public ToggleSetting packetMiningDelegate;
    public SliderSetting rotationDistanceThresholdDelegate;
    public ToggleSetting preselectNextTargetDelegate;
    public ToggleSetting optimizeMiningSpreadDelegate;
    public ToggleSetting miningSpreadHeatmapDelegate;
    public ToggleSetting selectClosestRotationsDelegate;
    public ToggleSetting msbOnTopazDelegate;
    public SettingCategory coldManagement;
    public ToggleSetting coldManagementDelegate;
    public SliderSetting coldThresholdDelegate;
    public ToggleSetting useCampfireDelegate;
    public SettingCategory heatManagement;
    public ToggleSetting heatManagementDelegate;
    public SliderSetting heatTriggerDelegate;
    public SliderSetting heatBottleCountDelegate;
    public ToggleSetting routeModeDelegate;
    public ToggleSetting dynamicModeDelegate;
    public ToggleSetting stayOnSameYDelegate;
    public SliderSetting skipMinedVeinsDelegate;
    public RouteOptionSetting selectedMiningRouteDelegate;
    public ToggleSetting renderRouteDelegate;
    public ToggleSetting dontMineOnItemPlaceWaypointDelegate;
    public DropdownSetting anchorBlocksModeDelegate;
    public ToggleSetting skipWaypointsWithoutAnchorsDelegate;
    public SliderSetting etherwarpRotationDurationMultiplierDelegate;
    public SliderSetting itemPlaceRotationDurationMultiplierDelegate;
    public ToggleSetting useWalkingRotationsDelegate;
    public RouteOptionSetting configuredReturnBackRouteDelegate;
    public String noReturnReason;
    public SettingCategory autoRefuel;
    public ToggleSetting autoRefuelDelegate;
    public SliderSetting fuelThresholdDelegate;
    public DropdownSetting fuelTypeDelegate;
    public ToggleSetting autoBuyFuelDelegate;
    public MithrilGourmandHandler.MithrilGourmandEntry gourmandEntry;
    public SettingCategory autoHotmCategory;
    public ToggleSetting autoHotmUpgraderDelegate;
    public SliderSetting hotmMinUpgradesDelegate;
    public CustomPlanSetting hotmPlanner;
    public SettingCategory pickaxeAbility;
    public ToggleSetting usePickaxeAbilityDelegate;
    public ToggleSetting blueCheeseSwapDelegate;
    public SliderSetting minPickobulusBlocksDelegate;
    public SliderSetting minManaPercentDelegate;
    public ToggleSetting placeDeployableDelegate;
    public SettingCategory profitTracker;
    public SliderSetting pristine;
    public DropdownSetting gemstoneTypeDelegate;
    public ToggleSetting forceNPCDelegate;
    public ToggleSetting showHudDelegate;
    public List<?> hudSettings;

    public MiningMacroSettingsInit(
        MiningMacroFeature owner,
        SettingCategory minerCategory,
        SettingCategory routeCategory,
        SettingCategory returnBackCategory
    ) {
        initCoreAndMinerSettings(owner, minerCategory);
        initThermalSettings(owner);
        initRouteAndReturnSettings(owner, routeCategory, returnBackCategory);
        initServiceAndProfitSettings(owner);
    }

    private void initCoreAndMinerSettings(MiningMacroFeature owner, SettingCategory minerCategory) {
        this.miningTargetDelegate = FeatureBase.selectorSettingWithDefaults(owner, 1, "Mining Target", null, MINING_TARGET_OPTIONS, null, null, 52, null);
        this.customTargetsDelegate = createCustomTargets(owner);
        this.pureOresSelectorDelegate = createPresetMultiSelect(owner, "Pure Ores Selector", MiningBlockPresets.PureCoal.INSTANCE.getAquamarinePreset(), 5);
        this.gemstonesSelectorDelegate = createPresetMultiSelect(owner, "Gemstones Selector", MiningBlockPresets.Ruby.INSTANCE.getItemSet(), 6);
        this.killGoblinsDelegate = FeatureBase.booleanSettingWithDefaults(owner, false, "Kill Golden/Diamond Goblins", "Target goblins in reach while mining if they spawn.", null, null, 24, null);
        this.reachDelegate = FeatureBase.numberSettingWithDefaults(owner, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);
        this.rotationDurationMultiplierDelegate = FeatureBase.numberSettingWithDefaults(owner, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
        this.movementDelegate = FeatureBase.booleanSettingWithDefaults(owner, false, "Movement", null, () -> owner.isReadySnapshot() && !owner.getKillGoblins(), null, 20, null);
        this.sneakDelegate = FeatureBase.booleanSettingWithDefaults(owner, false, "Sneak While Mining", null, null, null, 28, null);
        this.packetMiningDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Packet Mining", null, null, null, 28, null);
        this.rotationDistanceThresholdDelegate = SettingCategory.invokeWithDefaults(minerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, () -> !getPacketMining(owner), null, 356, null);
        this.preselectNextTargetDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Pre Select Next Target", null, owner::isReadySnapshot, null, 20, null);
        this.optimizeMiningSpreadDelegate = SettingCategory.invokeWithDefaults(minerCategory, true, "Optimize Mining Spread", null, () -> owner.isReadySnapshot() || !isSpreadSupportedTarget(owner), null, 20, null);
        this.miningSpreadHeatmapDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Mining Spread Heatmap", null, () -> owner.isReadySnapshot() || !getOptimizeMiningSpread(owner) || !isSpreadSupportedTarget(owner), null, 20, null);
        this.selectClosestRotationsDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "Select Closest Rotations", null, owner::isReadySnapshot, null, 20, null);
        this.msbOnTopazDelegate = SettingCategory.invokeWithDefaults(minerCategory, false, "MSB on Topaz", null, () -> owner.getMiningTarget() != 6, null, 20, null);
    }

    private void initThermalSettings(MiningMacroFeature owner) {
        ConfigManager configManager = owner.getParentModule().getConfigManager();
        this.coldManagement = ConfigManager.getOrCreateCategoryWithDefaults(configManager, "Cold Management", null, 2, null);
        this.coldManagementDelegate = SettingCategory.invokeWithDefaults(this.coldManagement, false, "Enable Cold Management", null, () -> !isGlaciteTargetRange(owner.getMiningTarget()), null, 20, null);
        this.coldThresholdDelegate = SettingCategory.invokeWithDefaults(this.coldManagement, 50.0, "Cold Threshold", null, 0.0, 100.0, 0, null, () -> !isGlaciteTargetRange(owner.getMiningTarget()), null, 356, null);
        this.useCampfireDelegate = SettingCategory.invokeWithDefaults(this.coldManagement, false, "Use Portable Campfire", "Warms up at a Portable Campfire from your hotbar instead of warping to the camp.", () -> !(owner.getColdManagement() && isGlaciteTargetRange(owner.getMiningTarget())), null, 16, null);
        this.heatManagement = ConfigManager.getOrCreateCategoryWithDefaults(configManager, "Heat Management", null, 2, null);
        this.heatManagementDelegate = SettingCategory.invokeWithDefaults(this.heatManagement, false, "Enable Heat Management", null, () -> owner.getMiningTarget() != 6, null, 20, null);
        this.heatTriggerDelegate = SettingCategory.invokeWithDefaults(this.heatManagement, 80.0, "Heat Trigger", null, 50.0, 100.0, 0, null, () -> owner.getMiningTarget() != 6, null, 324, null);
        this.heatBottleCountDelegate = SettingCategory.invokeWithDefaults(this.heatManagement, 3.0, "Bottle Count", null, 1.0, 5.0, 0, null, () -> owner.getMiningTarget() != 6, null, 324, null);
    }

    private void initRouteAndReturnSettings(
        MiningMacroFeature owner,
        SettingCategory routeCategory,
        SettingCategory returnBackCategory
    ) {
        this.routeModeDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Route Mode", null, null, null, 28, null);
        this.dynamicModeDelegate = SettingCategory.invokeWithDefaults(routeCategory, true, "Dynamically Scan Nearby Veins", null, owner::getRouteMode, null, 20, null);
        this.stayOnSameYDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Stay on Same Y Level", null, () -> owner.getRouteMode() || !owner.getDynamicMode(), null, 20, null);
        this.skipMinedVeinsDelegate = SettingCategory.invokeWithDefaults(routeCategory, 100.0, "Skip Veins Mined Over (%)", null, 10.0, 100.0, 0, null, () -> isSkipMinedVeinsHidden(owner), null, 324, null);
        this.selectedMiningRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(routeCategory, null, "Route Name", null, Reflection.getOrCreateKotlinClass(MiningRoute.class), () -> !owner.getRouteMode(), null, 36, null);
        this.renderRouteDelegate = routeCategory.createEnabled(true, "Render Route", "Show the mining route while the macro runs.", () -> !owner.getRouteMode(), boolVal -> onRenderRouteChanged(owner, ((Boolean) boolVal).booleanValue()));
        this.dontMineOnItemPlaceWaypointDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Don't Mine on Item Place Waypoint", null, () -> !owner.getRouteMode(), null, 20, null);
        this.anchorBlocksModeDelegate = SettingCategory.invokeWithDefaultsExtra(routeCategory, 0, "Anchor Blocks Mode", null, ANCHOR_BLOCK_MODES, () -> !owner.getRouteMode(), null, 36, null);
        this.skipWaypointsWithoutAnchorsDelegate = SettingCategory.invokeWithDefaults(routeCategory, false, "Skip Waypoints without Anchors", null, () -> isSkipWithoutAnchorsHidden(owner), null, 20, null);
        this.etherwarpRotationDurationMultiplierDelegate = SettingCategory.invokeWithDefaults(routeCategory, 1.0, "Etherwarp Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, () -> !owner.getRouteMode(), null, 324, null);
        this.itemPlaceRotationDurationMultiplierDelegate = SettingCategory.invokeWithDefaults(routeCategory, 0.5, "Item Place Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, () -> !owner.getRouteMode(), null, 324, null);
        this.useWalkingRotationsDelegate = SettingCategory.invokeWithDefaults(routeCategory, true, "Use Walking Rotations", null, () -> !owner.getRouteMode(), null, 20, null);
        this.configuredReturnBackRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(returnBackCategory, null, "Return Back Route", "Route to follow when returning to your original position after death or when the scheduler stops. Leave empty to not return.", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), null, null, 48, null);
        this.noReturnReason = "Select a Return Back Route in the " + owner.getMacroName() + " settings.";
    }

    private void initServiceAndProfitSettings(MiningMacroFeature owner) {
        ConfigManager configManager = owner.getParentModule().getConfigManager();
        this.autoRefuel = ConfigManager.getOrCreateCategoryWithDefaults(configManager, "Auto Refuel", null, 2, null);
        this.autoRefuelDelegate = SettingCategory.invokeWithDefaults(this.autoRefuel, false, "Enable Auto Refuel", null, null, null, 28, null);
        this.fuelThresholdDelegate = SettingCategory.invokeWithDefaults(this.autoRefuel, 50.0, "Fuel Threshold (%)", null, 1.0, 100.0, 0, null, null, null, 452, null);
        this.fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(this.autoRefuel, 0, "Fuel Type", null, FUEL_TYPE_OPTIONS, null, null, 52, null);
        this.autoBuyFuelDelegate = SettingCategory.invokeWithDefaults(this.autoRefuel, false, "Auto Buy from Bazaar", null, null, null, 28, null);
        this.gourmandEntry = new MithrilGourmandHandler.MithrilGourmandEntry(owner, () -> isGlaciteTargetRange(owner.getMiningTarget()));

        this.autoHotmCategory = ConfigManager.getOrCreateCategoryWithDefaults(configManager, "Auto HOTM Upgrader", null, 2, null);
        this.autoHotmUpgraderDelegate = SettingCategory.invokeWithDefaults(this.autoHotmCategory, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);
        this.hotmMinUpgradesDelegate = SettingCategory.invokeWithDefaults(this.autoHotmCategory, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, () -> !getAutoHotmUpgrader(owner), null, 352, null);
        this.hotmPlanner = SettingCategory.invokeWithDefaultsAlt(this.autoHotmCategory, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", () -> !getAutoHotmUpgrader(owner), null, 16, null);

        this.pickaxeAbility = ConfigManager.getOrCreateCategoryWithDefaults(configManager, "Pickaxe Ability", null, 2, null);
        this.usePickaxeAbilityDelegate = SettingCategory.invokeWithDefaults(this.pickaxeAbility, false, "Use Pickaxe Ability", null, null, null, 28, null);
        this.blueCheeseSwapDelegate = SettingCategory.invokeWithDefaults(this.pickaxeAbility, false, "Blue Cheese Swap", null, () -> !owner.getUsePickaxeAbility(), null, 20, null);
        this.minPickobulusBlocksDelegate = SettingCategory.invokeWithDefaults(this.pickaxeAbility, 30.0, "Min Pickobulus Blocks", null, 5.0, 64.0, 0, null, () -> !owner.getUsePickaxeAbility(), null, 324, null);
        this.minManaPercentDelegate = SettingCategory.invokeWithDefaults(this.pickaxeAbility, 90.0, "Min Mana % (For Maniac Miner)", null, 0.0, 100.0, 0, null, () -> !owner.getUsePickaxeAbility(), null, 324, null);
        this.placeDeployableDelegate = SettingCategory.invokeWithDefaults(this.pickaxeAbility, false, "Place Deployable", "Needs a Will-o'-wisp or Glacite Lantern on your hotbar.", () -> !(!owner.getRouteMode() && owner.getDynamicMode() && isGlaciteTargetRange(owner.getMiningTarget())), null, 16, null);

        this.profitTracker = ConfigManager.getOrCreateCategoryWithDefaults(configManager, "Profit Tracker", null, 2, null);
        this.pristine = SettingCategory.invokeWithDefaults(this.profitTracker, 5.0, "Pristine", null, 1.0, 21.0, 1, null, () -> owner.getMiningTarget() != 6, null, 324, null);
        this.gemstoneTypeDelegate = SettingCategory.invokeWithDefaultsExtra(this.profitTracker, 2, "Gemstone Pricing Tier", null, GEMSTONE_PRICING_TIERS, () -> owner.getMiningTarget() != 6, null, 36, null);
        this.forceNPCDelegate = SettingCategory.invokeWithDefaults(this.profitTracker, false, "Force NPC Prices", null, () -> owner.getMiningTarget() != 6, null, 20, null);
        this.showHudDelegate = FeatureBase.booleanSettingWithDefaults(owner, true, "Show Stats HUD", null, null, null, 28, null);
        this.hudSettings = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(owner, "Mining Stats", null, owner::getShowHud, null, MiningHudComposables.INSTANCE.getFunction(), 10, null));
    }

    private static StringListSetting createCustomTargets(MiningMacroFeature owner) {
        List<String> defaults = CollectionsKt.listOf(new String[] { "prismarine_bricks", "cyan_terracotta" });
        return FeatureBase.listSettingWithDefaults(
            owner,
            defaults,
            "Custom Targets",
            "Block registry IDs to target. Use the Add Block ID keybind to add a block while looking at it, or type IDs manually (e.g. diamond_ore, stone).",
            0,
            0,
            () -> owner.getMiningTarget() != 0,
            null,
            88,
            null
        );
    }

    private static OrderableMultiSelectSetting createPresetMultiSelect(
        MiningMacroFeature owner,
        String label,
        Iterable<?> presets,
        int visibleTargetId
    ) {
        List<String> names = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(presets, 10));
        for (Object item : presets) {
            names.add(((MiningBlock) item).getName());
        }
        return FeatureBase.multiSelectorSettingWithDefaults(
            owner,
            new int[0],
            label,
            null,
            names.toArray(new String[0]),
            CollectionsKt.listOf(new IconSource("mining", true)),
            () -> owner.getMiningTarget() != visibleTargetId,
            null,
            68,
            null
        );
    }

    public static boolean isSpreadSupportedTarget(MiningMacroFeature owner) {
        int target = owner.getMiningTarget();
        return (target >= 1 && target < 6) || (target >= 7 && target < 14);
    }

    private static boolean isSkipMinedVeinsHidden(MiningMacroFeature owner) {
        if (!owner.isReadySnapshot()) {
            return true;
        }
        int target = owner.getMiningTarget();
        return target < 8 || target >= 14;
    }

    private static boolean isSkipWithoutAnchorsHidden(MiningMacroFeature owner) {
        if (!owner.getRouteMode()) {
            return true;
        }
        int anchorMode = owner.getAnchorBlocksMode();
        return anchorMode >= 0 && anchorMode < 2;
    }

    private static Unit onRenderRouteChanged(MiningMacroFeature owner, boolean showRoute) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), owner) && MiningMacroFeature.miningRoute != null) {
            MiningRoute activeRoute = MiningMacroFeature.miningRoute;
            RouteRenderingFeature.INSTANCE.setRouteData(showRoute ? activeRoute : null);
        }
        return Unit.INSTANCE;
    }

    public Number getReach(MiningMacroFeature owner) {
        return (Number) this.reachDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[6]);
    }

    public boolean getPacketMining(MiningMacroFeature owner) {
        return (Boolean) this.packetMiningDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[10]);
    }

    public Number getRotationDistanceThreshold(MiningMacroFeature owner) {
        return (Number) this.rotationDistanceThresholdDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[11]);
    }

    public boolean getPreselectNextTarget(MiningMacroFeature owner) {
        return (Boolean) this.preselectNextTargetDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[12]);
    }

    public boolean getOptimizeMiningSpread(MiningMacroFeature owner) {
        return (Boolean) this.optimizeMiningSpreadDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[13]);
    }

    public boolean getSelectClosestRotations(MiningMacroFeature owner) {
        return (Boolean) this.selectClosestRotationsDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[15]);
    }

    public boolean getMsbOnTopaz(MiningMacroFeature owner) {
        return (Boolean) this.msbOnTopazDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[16]);
    }

    public Number getSkipMinedVeins(MiningMacroFeature owner) {
        return (Number) this.skipMinedVeinsDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[26]);
    }

    public MiningRoute getSelectedMiningRoute(MiningMacroFeature owner) {
        return (MiningRoute) this.selectedMiningRouteDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[27]);
    }

    public boolean getRenderRoute(MiningMacroFeature owner) {
        return (Boolean) this.renderRouteDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[28]);
    }

    public Number getEtherwarpRotationDurationMultiplier(MiningMacroFeature owner) {
        return (Number) this.etherwarpRotationDurationMultiplierDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[32]);
    }

    public Number getItemPlaceRotationDurationMultiplier(MiningMacroFeature owner) {
        return (Number) this.itemPlaceRotationDurationMultiplierDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[33]);
    }

    public boolean getUseWalkingRotations(MiningMacroFeature owner) {
        return (Boolean) this.useWalkingRotationsDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[34]);
    }

    public NamedSettingOption getConfiguredReturnBackRoute(MiningMacroFeature owner) {
        return (NamedSettingOption) this.configuredReturnBackRouteDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[35]);
    }

    public int getFuelType(MiningMacroFeature owner) {
        return ((Number) this.fuelTypeDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[38])).intValue();
    }

    public boolean getAutoBuyFuel(MiningMacroFeature owner) {
        return (Boolean) this.autoBuyFuelDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[39]);
    }

    public boolean getAutoHotmUpgrader(MiningMacroFeature owner) {
        return (Boolean) this.autoHotmUpgraderDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[40]);
    }

    public Number getHotmMinUpgrades(MiningMacroFeature owner) {
        return (Number) this.hotmMinUpgradesDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[41]);
    }

    public Number getMinManaPercent(MiningMacroFeature owner) {
        return (Number) this.minManaPercentDelegate.getValueDelegate(owner, MiningMacroFeature.DELEGATED_PROPERTIES[45]);
    }

    public static MiningVeinController createVeinController(MiningMacroFeature owner) {
        return new MiningVeinController(
            owner.getMacroName(),
            owner.getTravelConfig(),
            false,
            DurationKt.toDuration(30, DurationUnit.SECONDS),
            (pos, state) -> MiningMacroTargetEvaluator.matchesVeinBlockCandidate(owner, (BlockPos) pos, (BlockState) state),
            (pos, state) -> owner.canHandleBlockPos((BlockPos) pos, (BlockState) state),
            state -> scoreMithrilBlock(owner, (BlockState) state),
            () -> copySneakMiningSettings(owner)
        );
    }

    public static SiteMiningSession createSiteSession(MiningMacroFeature owner) {
        return new SiteMiningSession(
            owner.getMacroName(),
            owner.getTravelConfig(),
            false,
            DurationKt.toDuration(30, DurationUnit.SECONDS),
            (pos, state) -> MiningMacroTargetEvaluator.matchesVeinBlockCandidate(owner, (BlockPos) pos, (BlockState) state),
            (pos, state) -> owner.canHandleBlockPos((BlockPos) pos, (BlockState) state),
            state -> scoreMithrilBlock(owner, (BlockState) state),
            () -> copySneakMiningSettings(owner),
            state -> MiningMacroTargetEvaluator.matchesCurrentTargetState((BlockState) state),
            pos -> owner.canHandleBlockPosSecondary((BlockPos) pos),
            () -> MiningMacroFeature.SETTINGS.getSkipMinedVeins(owner).doubleValue(),
            null
        );
    }

    public static VeinClaimCache createClaimCache() {
        return new VeinClaimCache(state -> MiningMacroTargetEvaluator.matchesCurrentTargetState((BlockState) state));
    }

    public static double scoreMithrilBlock(MiningMacroFeature owner, BlockState blockState) {
        int target = owner.getMiningTarget();
        if (target < 1 || target >= 5) {
            return 0.0;
        }
        boolean preferHigh = target == 2 || target == 4;
        boolean includeTitanium = target >= 3;
        return MiningTargetProfiles.INSTANCE.scoreMithrilState(blockState, preferHigh, includeTitanium);
    }

    public static BlockMiningController.MiningSettings copySneakMiningSettings(MiningMacroFeature owner) {
        BlockMiningController.MiningSettings base = MiningMacroFeature.contextFallback;
        if (base == null) {
            base = MiningMacroCoordinator.buildMiningSettings(owner);
            MiningMacroFeature.contextFallback = base;
        }
        return BlockMiningController.MiningSettings.copyWithDefaults(
            base,
            false,
            0.0,
            false,
            owner.getSneak(),
            false,
            0.0F,
            false,
            false,
            0.0,
            null,
            null,
            false,
            null,
            null,
            16243,
            null
        );
    }

    public static boolean isGlaciteTargetRange(int miningTarget) {
        return miningTarget >= 6 && miningTarget < 14;
    }
}
