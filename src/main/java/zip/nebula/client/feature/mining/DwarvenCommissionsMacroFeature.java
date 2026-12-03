package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.CombatTargetFinder;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.commissions.DwarvenCommissionsController;
import zip.nebula.client.feature.mining.commissions.DwarvenCommissionsHud;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.mining.DwarvenCommissionsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DwarvenCommissionsMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final DwarvenCommissionsMacroFeature INSTANCE = new DwarvenCommissionsMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "reachedMilestone", "getReachedMilestone()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoRodSwap", "getAutoRodSwap()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "rodSwapDelay", "getRodSwapDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoDrillSwap", "getAutoDrillSwap()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "pickTitaniumSpot", "getPickTitaniumSpot()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "titaniumCountRadius", "getTitaniumCountRadius()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "minerRotationDurationMultiplier", "getMinerRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "movement", "getMovement()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "sneak", "getSneak()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "packetMining", "getPacketMining()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "optimizeMiningSpread", "getOptimizeMiningSpread()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "miningSpreadHeatmap", "getMiningSpreadHeatmap()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "killGoblins", "getKillGoblins()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "oneTapMode", "getOneTapMode()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "combatRotationDurationMultiplier", "getCombatRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "useAotvAbility", "getUseAotvAbility()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "fuelType", "getFuelType()I", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "usePickaxeAbility", "getUsePickaxeAbility()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "blueCheeseSwap", "getBlueCheeseSwap()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "minPickobulusBlocks", "getMinPickobulusBlocks()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "routesMode", "getRoutesMode()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "useGlobalEmissary", "getUseGlobalEmissary()Z", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "globalEmissaryName", "getGlobalEmissaryName()I", 0),
        new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "globalEmissaryRoute", "getGlobalEmissaryRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0)
    };

    public static final Map lookupMap;
    public static final Map primaryLookupMap;
    public static final List items;
    public static final List primaryItems;
    public static final Regex MATCH_PATTERN = new Regex("\\s*(-?\\d{1,8})\\s*,\\s*(-?\\d{1,8})\\s*,\\s*(-?\\d{1,8})\\s*");
    public static final List secondaryItems;
    public static final AABB boundingBox = new AABB(-50.0, 124.0, 141.0, 69.0, 145.0, 180.0);
    public static final AABB primaryBoundingBox = new AABB(-47.0, 110.0, 185.0, -213.0, 153.0, 95.0);

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final KeybindSetting toggleDwarvenCommissionsMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Dwarven Commissions Macro", "Assign a key to toggle the Dwarven Commissions Macro", (Function1) boolVal -> DwarvenCommissionsMacroFeature.resolveEnabled(((Boolean) boolVal).booleanValue()), null, null, 48, null);
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
    public static final List alternateItems = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Commissions Stats", null, () -> INSTANCE.getShowHud(), null, HudComposable.INSTANCE.getComposableLambda(), 10, null));
    public static final ToggleSetting reachedMilestoneSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Reached Commission Milestone 1", "Unlocks emissaries other than King", null, null, 24, null);
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
    public static final ToggleSetting autoRodSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Rod Swap before Commission Claim", null, null, null, 28, null);
    public static final SliderSetting rodSwapDelaySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 5, "Rod Swap Delay (ticks)", "Delay between casting the rod and opening the commissions menu. Raise it on high ping if the menu closes instantly.", 0, 40, 0, null, () -> !INSTANCE.getAutoRodSwap(), null, 320, null);
    public static final ToggleSetting autoDrillSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Drill Swap before Commission Claim", null, null, null, 28, null);
    public static final ToggleSetting pickTitaniumSpotSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Pick Spot With Most Titanium", "On Titanium commissions, go to the spot with the most titanium around it.", () -> INSTANCE.getRoutesMode(), null, 16, null);
    public static final SliderSetting titaniumCountRadiusSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 8, "Titanium Count Radius", "Titanium within this many blocks of a spot is counted", 3, 16, 0, null, () -> INSTANCE.getRoutesMode() || !INSTANCE.getPickTitaniumSpot(), null, 320, null);
    public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);

    public static final SettingCategory minerCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Miner", null, 2, null);
    public static final SliderSetting reachSetting = SettingCategory.invokeWithDefaults(minerCategory, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);
    public static final SliderSetting minerRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(minerCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
    public static final ToggleSetting movementSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Movement", null, null, null, 28, null);
    public static final ToggleSetting sneakSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Sneak While Mining", null, null, null, 28, null);
    public static final ToggleSetting packetMiningSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Packet Mining", null, null, null, 28, null);
    public static final SliderSetting rotationDistanceThresholdSetting = SettingCategory.invokeWithDefaults(minerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, () -> !INSTANCE.getPacketMining(), null, 356, null);
    public static final ToggleSetting preselectNextTargetSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Pre Select Next Target", null, null, null, 28, null);
    public static final ToggleSetting optimizeMiningSpreadSetting = SettingCategory.invokeWithDefaults(minerCategory, true, "Optimize Mining Spread", null, null, null, 28, null);
    public static final ToggleSetting miningSpreadHeatmapSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Mining Spread Heatmap", null, () -> !INSTANCE.getOptimizeMiningSpread(), null, 20, null);
    public static final ToggleSetting selectClosestRotationsSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Select Closest Rotations", null, null, null, 28, null);
    public static final ToggleSetting killGoblinsSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Kill Golden/Diamond Goblins", "Target goblins in reach while mining if they spawn.", null, null, 24, null);

    public static final SettingCategory combatCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Combat", null, 2, null);
    public static final SliderSetting weaponSlotSetting = SettingCategory.invokeWithDefaults(combatCategory, 1, "Weapon Slot", null, 1, 8, 0, null, null, null, 484, null);
    public static final ToggleSetting oneTapModeSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "One Tap Mode", "Move to the next target after a single hit, without waiting to kill the current one", null, null, 24, null);
    public static final SliderSetting combatRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(combatCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
    public static final ToggleSetting useAotvAbilitySetting = SettingCategory.invokeWithDefaults(combatCategory, true, "Use Teleport Ability", "Teleport to targets using Aspect of the End or Aspect of the Void", null, null, 24, null);

    public static final SettingCategory autoRefuelCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Refuel", null, 2, null);
    public static final ToggleSetting autoRefuelSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Enable Auto Refuel", null, null, null, 28, null);
    public static final SliderSetting fuelThresholdSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, 50.0, "Fuel Threshold (%)", null, 1.0, 100.0, 0, null, null, null, 452, null);
    public static final DropdownSetting fuelTypeDelegate;
    public static final ToggleSetting autoBuyFuelSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Auto Buy from Bazaar", null, null, null, 28, null);
    public static final MithrilGourmandHandler.MithrilGourmandEntry nestedState = new MithrilGourmandHandler.MithrilGourmandEntry(INSTANCE);

    public static final SettingCategory pickaxeAbilityCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Pickaxe Ability", null, 2, null);
    public static final ToggleSetting usePickaxeAbilitySetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, false, "Use Pickaxe Ability", null, null, null, 28, null);
    public static final ToggleSetting blueCheeseSwapSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, false, "Blue Cheese Swap", null, () -> !INSTANCE.getUsePickaxeAbility(), null, 20, null);
    public static final SliderSetting minPickobulusBlocksSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, 30.0, "Min Pickobulus Blocks", null, 5.0, 64.0, 0, null, () -> !INSTANCE.getUsePickaxeAbility(), null, 324, null);

    public static final SettingCategory autoHotmUpgraderCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto HOTM Upgrader", null, 2, null);
    public static final ToggleSetting autoHotmUpgraderSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);
    public static final SliderSetting hotmMinUpgradesSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, () -> !INSTANCE.getAutoHotmUpgrader(), null, 352, null);
    public static final CustomPlanSetting hotmPlannerSetting = SettingCategory.invokeWithDefaultsAlt(autoHotmUpgraderCategory, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", () -> !INSTANCE.getAutoHotmUpgrader(), null, 16, null);

    public static final SettingCategory customSpotsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Custom Spots", null, 2, null);
    public static final Map secondaryLookupMap;
    public static final SettingCategory settingCategory;
    public static final ToggleSetting routesModeDelegate;
    public static final Map alternateLookupMap;
    public static final List fallbackItems;
    public static final ToggleSetting useGlobalEmissaryDelegate;
    public static final DropdownSetting globalEmissaryNameDelegate;
    public static final RouteOptionSetting globalEmissaryRouteDelegate;
    public static final Map fallbackLookupMap;
    public static final List extendedItems;
    public static final WarpRoute clientClass;
    public static final AreaRequirement primaryClientClass;
    public static final MacroStatsTracker.NamedEntry primaryNestedState;
    public static final MacroStatsTracker.NamedEntry secondaryNestedState;
    public static final MutableState uiState;
    public static final MutableState primaryUiState;
    public static final MutableState secondaryUiState;

    public static int count;
    public static Integer index;
    public static Integer primaryIndex;
    public static Integer secondaryIndex;
    public static final CooldownTimer cooldownTimer;
    public static int primaryCount;
    public static String currentMiningArea;
    public static List internalItems;
    public static boolean enabled;
    public static int secondaryCount;
    public static int alternateCount;
    public static BlockPos blockPos;
    public static final VeinClaimCache secondaryClientClass;
    public static List directItems;
    public static List cachedItems;
    public static int fallbackCount;
    public static boolean primaryEnabled;
    public static final CooldownTimer primaryCooldownTimer;
    public static String selectedEmissaryName;
    public static boolean secondaryEnabled;
    public static int extendedCount;
    public static NamedSettingOption clientInterface;
    public static boolean alternateEnabled;
    public static int internalCount;
    public static ConfigurableBlockSelector alternateClientClass;
    public static BlockMiningController.MiningSettings alternateNestedState;
    public static MiningTargetController goblinTarget;
    public static List resolvedItems;
    public static final Cache entryCache;
    public static final Cache primaryEntryCache;
    public static final GoldenGoblinCombatTask itBelongsToAnotherPlayer;
    public static CombatTargetFinder primaryClientInterface;
    public static CombatStrategy gbERSb;
    public static FireVeilController.CombatSettings fallbackNestedState;
    public static LivingEntity targetEntity;
    public static CombatTarget jFXB;
    public static final HashMap entryMap;
    public static final HashMap primaryEntryMap;
    public static final ArrayDeque pendingQueue;
    public static LivingEntity primaryTargetEntity;
    public static RotationHandle rotationHandle;
    public static boolean fallbackEnabled;
    public static List checkedItems;
    public static List filteredItems;

    static {
        lookupMap = DwarvenCommissionsController.createEmissaryBlockPositions();
        primaryLookupMap = DwarvenCommissionsController.createEmissaryStandPositions();
        items = DwarvenCommissionsController.createCommissionRegexes();
        primaryItems = DwarvenCommissionsController.createDefaultSpotAnchors();
        secondaryItems = CollectionsKt.listOf(new String[] { "Drill", "Pickaxe", "Pickonimbus", "Bingonimbus", "Gemstone Gauntlet" });
        fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoRefuelCategory, 0, "Fuel Type", null, new String[] { "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel" }, null, null, 52, null);
        secondaryLookupMap = DwarvenCommissionsController.createCustomAreaSpots(customSpotsCategory);
        settingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Routes", null, 2, null);
        routesModeDelegate = SettingCategory.invokeWithDefaults(settingCategory, false, "Use Routes Mode", null, null, null, 28, null);
        alternateLookupMap = DwarvenCommissionsController.createAreaRouteSettings(settingCategory);
        fallbackItems = DwarvenCommissionsController.createSlayerAreaRoutes(settingCategory);
        useGlobalEmissaryDelegate = SettingCategory.invokeWithDefaults(settingCategory, false, "Use Global Emissary Route", null, (Function0) DwarvenCommissionsMacroFeature::isHiddenInRoutesMode, null, 20, null);
        String[] emissaryNames = (String[]) lookupMap.keySet().toArray(new String[0]);
        globalEmissaryNameDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Global Emissary Name", null, emissaryNames, (Function0) DwarvenCommissionsMacroFeature::isHiddenWhenRoutesAndGlobalEmissary, null, 36, null);
        globalEmissaryRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(settingCategory, null, "Global Emissary Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), (Function0) DwarvenCommissionsMacroFeature::isState, null, 36, null);
        fallbackLookupMap = DwarvenCommissionsController.createAreaEmissaryRoutes(settingCategory, emissaryNames);
        extendedItems = DwarvenCommissionsController.createSlayerEmissaryRoutes(settingCategory, emissaryNames);
        clientClass = new WarpRoute("Dwarven Commissions Return Back", "forge", SkyBlockProfileTracker.Stage.DWARVEN_MINES, CollectionsKt.emptyList());
        primaryClientClass = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.DWARVEN_MINES);
        primaryNestedState = INSTANCE.getSessionStats().getText("Commissions");
        secondaryNestedState = INSTANCE.getSessionStats().getText("HOTM XP");
        uiState = ComposeStateUtils.mutableStateOf("");
        primaryUiState = ComposeStateUtils.mutableStateOf(0.0F);
        secondaryUiState = ComposeStateUtils.mutableStateOf(Mode.Start);
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
        primaryCount = -1;
        currentMiningArea = "";
        internalItems = CollectionsKt.emptyList();
        alternateCount = -1;
        secondaryClientClass = new VeinClaimCache((Function1) blockState -> DwarvenCommissionsMacroFeature.isBlockState((BlockState) blockState));
        cachedItems = CollectionsKt.emptyList();
        fallbackCount = -1;
        primaryCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
        resolvedItems = CollectionsKt.emptyList();
        entryCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        primaryEntryCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        itBelongsToAnotherPlayer = new GoldenGoblinCombatTask(INSTANCE.getMacroName());
        entryMap = new HashMap();
        primaryEntryMap = new HashMap();
        pendingQueue = new ArrayDeque();
        filteredItems = CollectionsKt.emptyList();
    }

    public DwarvenCommissionsMacroFeature() {
        super("Dwarven Commissions Macro", DwarvenCommissionsModule.INSTANCE, null, 0L, 12, null);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        DwarvenCommissionsMacroHelpers.onStart(this, start);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        DwarvenCommissionsMacroTasks.onReceive(this, receive);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        DwarvenCommissionsMacroTasks.onRender3DEvent(this, render3DEvent);
    }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        AutoHotmUpgrader.INSTANCE.processTargetSecondary();
        if (!this.hasPendingCommissionTarget()) {
            return false;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, count, "dwarvencommissions-pickaxe", null, 4, null);
        fallbackEnabled = true;
        return true;
    }

    @Override
    public void onDisable() {
        AutoHotmUpgrader.INSTANCE.stopTask();
        HotbarSlotStack.INSTANCE.resetState();
        this.resetTransientState();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        if (count >= 0 && count < 9) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, count, "dwarvencommissions-pickaxe", null, 4, null);
        }
        return true;
    }

    @Override
    public void resetTransientState() {
        DwarvenCommissionsMacroTasks.resetTransientState(this);
    }

    @Override
    public void clearRuntimeState() {
        DwarvenCommissionsMacroTasks.clearRuntimeState(this);
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public boolean shouldReturnBack() {
        return DwarvenCommissionsMacroTasks.shouldReturnBack(this);
    }

    @Override
    public boolean isInCriticalAction() {
        return this.resolveTargetExtended() == Mode.DoCommission;
    }

    @Override
    public boolean isBusy() {
        return DwarvenCommissionsController.validateAreaWaypoints(this);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return primaryClientClass;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleDwarvenCommissionsMacroSetting;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getClientClass();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return alternateItems;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    public WarpRoute getClientClass() { return clientClass; }
    public final MacroStatsTracker.NamedEntry getPrimaryNestedState() { return primaryNestedState; }
    public final MacroStatsTracker.NamedEntry getSecondaryNestedState() { return secondaryNestedState; }

    public final String getText() {
        State state = uiState;
        return (String) state.getValue();
    }

    public final String getTextPrimary() {
        return DwarvenCommissionsMacroTasks.getTextPrimary(this);
    }

    public final float getFactor() {
        State state = primaryUiState;
        return ((Number) state.getValue()).floatValue();
    }

    public Mode resolveTargetExtended() {
        State state = secondaryUiState;
        return (Mode) state.getValue();
    }

    public void updateState(Mode mode) { setMutableState(secondaryUiState, mode); }
    public void updateText(String str) { setMutableState(uiState, str); }
    public void processFactor(float floatVal) { setMutableState(primaryUiState, Float.valueOf(floatVal)); }

    private static void setMutableState(MutableState state, Object val) {
        state.setValue(val);
    }

    public boolean getShowHud() { return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
    public boolean getReachedMilestone() { return (Boolean) reachedMilestoneSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    public Number getRotationDurationMultiplier() { return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    public boolean getAutoRodSwap() { return (Boolean) autoRodSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    public Number getRodSwapDelay() { return (Number) rodSwapDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    public boolean getAutoDrillSwap() { return (Boolean) autoDrillSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    public boolean getPickTitaniumSpot() { return (Boolean) pickTitaniumSpotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    public Number getTitaniumCountRadius() { return (Number) titaniumCountRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
    public Number getReach() { return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
    public Number getMinerRotationDurationMultiplier() { return (Number) minerRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
    public boolean getMovement() { return (Boolean) movementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
    public boolean getSneak() { return (Boolean) sneakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]); }
    public boolean getPacketMining() { return (Boolean) packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    public Number getRotationDistanceThreshold() { return (Number) rotationDistanceThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]); }
    public boolean getPreselectNextTarget() { return (Boolean) preselectNextTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    public boolean getOptimizeMiningSpread() { return (Boolean) optimizeMiningSpreadSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]); }
    public boolean getMiningSpreadHeatmap() { return (Boolean) miningSpreadHeatmapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]); }
    public boolean getSelectClosestRotations() { return (Boolean) selectClosestRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]); }
    public boolean getKillGoblins() { return (Boolean) killGoblinsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]); }
    public Number getWeaponSlot() { return (Number) weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]); }
    public boolean getOneTapMode() { return (Boolean) oneTapModeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]); }
    public Number getCombatRotationDurationMultiplier() { return (Number) combatRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]); }
    public boolean getUseAotvAbility() { return (Boolean) useAotvAbilitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]); }
    public boolean getAutoRefuel() { return (Boolean) autoRefuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]); }
    public Number getFuelThreshold() { return (Number) fuelThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[24]); }
    public int getFuelType() { return ((Number) fuelTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25])).intValue(); }
    public boolean getAutoBuyFuel() { return (Boolean) autoBuyFuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]); }
    public boolean getUsePickaxeAbility() { return (Boolean) usePickaxeAbilitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[27]); }
    public boolean getBlueCheeseSwap() { return (Boolean) blueCheeseSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[28]); }
    public Number getMinPickobulusBlocks() { return (Number) minPickobulusBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[29]); }
    public boolean getAutoHotmUpgrader() { return (Boolean) autoHotmUpgraderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[30]); }
    public Number getHotmMinUpgrades() { return (Number) hotmMinUpgradesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[31]); }
    public boolean getRoutesMode() { return (Boolean) routesModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[32]); }
    public boolean getUseGlobalEmissary() { return (Boolean) useGlobalEmissaryDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[33]); }
    public int getGlobalEmissaryName() { return ((Number) globalEmissaryNameDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[34])).intValue(); }
    public NamedSettingOption getGlobalEmissaryRoute() { return (NamedSettingOption) globalEmissaryRouteDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[35]); }

    public static final boolean isRoutesModeEnabled() { return INSTANCE.getRoutesMode(); }
    public static final boolean isHiddenInRoutesMode() { return !INSTANCE.getRoutesMode(); }
    public static final boolean isHiddenInRoutesModeAlt() { return !INSTANCE.getRoutesMode(); }
    public static final boolean isHiddenInRoutesModeExtra() { return !INSTANCE.getRoutesMode(); }
    public static final boolean isState() { return !INSTANCE.getRoutesMode() || !INSTANCE.getUseGlobalEmissary(); }
    public static final boolean isState(ToggleSetting toggleSetting) { return INSTANCE.getRoutesMode() || !(Boolean) toggleSetting.getValue(); }
    public static final boolean isState(ConfigurableBlockSelector selector, BlockState blockState) { return DwarvenCommissionsMacroTasks.isState(selector, blockState); }
    public static final boolean isHiddenWhenRoutesAndGlobalEmissary() { return !INSTANCE.getRoutesMode() || !INSTANCE.getUseGlobalEmissary(); }
    public static final boolean isHiddenForGlobalEmissaryRoute() { return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary(); }
    public static final boolean isHiddenUnlessRoutesGlobalEmissary() { return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary(); }
    public static final boolean isHiddenUnlessRoutesEmissaryFinal() { return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary(); }
    public static final boolean isHiddenUnlessRoutesEmissaryNext() { return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary(); }
    public static final boolean hasStatePrimary() { return MinecraftAccessor.getInstance().gui.screen() != null; }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final int getExtendedCount() { return extendedCount; }
    public static final String getPrimaryFlowSentinel() { return selectedEmissaryName; }
    public static final void setSecondaryEnabled(boolean flag) { secondaryEnabled = flag; }
    public static final void setSelectedEmissaryName(String str) { selectedEmissaryName = str; }

    public static final void openTarget() { INSTANCE.updateState(Mode.OpenCommissions); }
    public static final void processTargetCompact() { alternateEnabled = true; }
    public static final void processTargetTarget() { alternateEnabled = true; }
    public static final void processTargetCached() { INSTANCE.tickDwarvenCommissionState(); INSTANCE.updateState(Mode.DoCommission); }
    public static final void processTargetFallback() { INSTANCE.tickDwarvenCommissionState(); INSTANCE.updateState(Mode.DoCommission); }
    public static final void processTargetEntityPrimary(LivingEntity entity) { DwarvenCommissionsMacroTasks.processTargetEntityPrimary(entity); }
    public static final void interactWithCommissionEmissary() { DwarvenCommissionsController.interactWithEmissary(); }
    public static final void tryStartHotmUpgrade() { DwarvenCommissionsController.tryStartInitialHotmUpgrade(INSTANCE); }

    public static final void processTargetActive() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
        goblinTarget.clearTargets();
    }

    public static final void processFailedTo() {
        NebulaChatLogger.processTextPrimary("Failed to pathfind to target!");
        INSTANCE.clearRuntimeState();
        INSTANCE.updateState(Mode.GoToCommission);
    }

    public static final void registerTargetEntity(LivingEntity entity) {
        primaryEntryMap.put(entity, entity.position());
        INSTANCE.clearRuntimeState();
    }

    public static final void registerFailedTo(LivingEntity entity) {
        NebulaChatLogger.processTextPrimary("Failed to pathfind to target!");
        primaryEntryMap.put(entity, entity.position());
        INSTANCE.clearRuntimeState();
    }

    public static final void logFailedTo() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to execute commission route");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    public static final void logFailedToPrimary() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to route to " + selectedEmissaryName);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    public static final void logSettingState(Mode mode) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Setting state back to " + mode);
        INSTANCE.updateState(mode);
    }

    public static final Unit findText(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to pathfind to commission spot " + alternateCount + " of area " + currentMiningArea);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final Unit findFailedTo(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to pathfind to " + selectedEmissaryName);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final Unit resolveBlockPos(BlockPos pos) { entryCache.put(pos, Unit.INSTANCE); return Unit.INSTANCE; }
    public static final Unit resolveDwarvencommissionsDrill() { HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, primaryIndex, "dwarvencommissions-drill", null, 4, null); return Unit.INSTANCE; }
    public static final Unit resolveDwarvencommissionsDrill(Function0 action) {
        if (primaryIndex != null) { HotbarSlotStack.INSTANCE.processCount(primaryIndex, "dwarvencommissions-drill", action); } else { action.invoke(); }
        return Unit.INSTANCE;
    }
    public static final Unit resolveDwarvencommissionsPigeon() { HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "dwarvencommissions-pigeon"); return Unit.INSTANCE; }
    public static final Unit resolveDwarvencommissionsPigeonPrimary() { HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "dwarvencommissions-pigeon", DwarvenCommissionsMacroFeature::resolveTarget); return Unit.INSTANCE; }
    public static final Unit resolveDwarvencommissionsPigeonSecondary() {
        HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "dwarvencommissions-pigeon");
        HotbarSwapManager.INSTANCE.processCount(primaryIndex, true, DwarvenCommissionsMacroFeature::resolveDwarvencommissionsDrill);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() { return DwarvenCommissionsController.onPigeonEquippedInteract(); }
    public static final Unit resolveTargetPrimary() {
        if (INSTANCE.resolveTargetExtended() == Mode.UpgradeHotm) {
            HotmPlannerConfig config = (HotmPlannerConfig) hotmPlannerSetting.getValue();
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(config.getHotmPlan(), DwarvenCommissionsMacroFeature::resolveTargetFallback);
        }
        return Unit.INSTANCE;
    }
    public static final Unit resolveTargetSecondary() { RouteExecutor.INSTANCE.stopTask(); INSTANCE.resetState(); return Unit.INSTANCE; }
    public static final Unit resolveTargetAlternate() {
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 126, null);
        INSTANCE.updateState(Mode.OpenCommissions);
        return Unit.INSTANCE;
    }
    public static final Unit resolveTargetFallback() { if (INSTANCE.resolveTargetExtended() == Mode.UpgradeHotm) { INSTANCE.updateState(Mode.GoToCommission); } return Unit.INSTANCE; }
    public static final Unit resolveTargetInternal() { if (INSTANCE.resolveTargetExtended() == Mode.UpgradeHotm) { fallbackEnabled = false; INSTANCE.updateState(Mode.Start); } return Unit.INSTANCE; }
    static final Unit resolveTargetDirect() { MiningStatsFetcher.INSTANCE.applyTask(DwarvenCommissionsMacroFeature::tryStartHotmUpgrade); return Unit.INSTANCE; }
    public static final Unit resolveTargetCached() { PathfindingEngine.INSTANCE.updatePathfindingEngineNow(); INSTANCE.resetState(); return Unit.INSTANCE; }
    public static final Unit resolveTargetResolved() { selectedEmissaryName = null; clientInterface = null; alternateEnabled = false; return Unit.INSTANCE; }
    public static final Unit resolveTargetChecked() { INSTANCE.updateState(Mode.OpenCommissions); return Unit.INSTANCE; }
    public static final Unit resolveTargetFiltered() { selectedEmissaryName = null; alternateEnabled = false; return Unit.INSTANCE; }
    public static final Unit resolveTargetNormalized() { if (INSTANCE.resolveTargetExtended() == Mode.UpgradeHotm) { INSTANCE.updateState(Mode.DoCommission); } return Unit.INSTANCE; }
    public static final Unit resolveTargetBounded() {
        if (INSTANCE.resolveTargetExtended() == Mode.DoCommission && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null) && INSTANCE.isStateRemote()) {
            INSTANCE.processCommissionComplete();
        }
        return Unit.INSTANCE;
    }
    public static final Unit resolveActionCallback(Function0 action) { InputController.INSTANCE.rightClick(); TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(INSTANCE.getRodSwapDelay().intValue(), action); return Unit.INSTANCE; }
    public static final Unit resolveActionCallback(Function0 onLeftClick, Function0 onComplete) { InputController.INSTANCE.leftClick(); onLeftClick.invoke(); INSTANCE.processActionCallback(onComplete); return Unit.INSTANCE; }
    public static final Unit resolveActionCallbackPrimary(Function0 action) { return DwarvenCommissionsMacroTasks.resolveActionCallbackPrimary(action); }

    public static final boolean isBlockState(BlockState blockState) { return DwarvenCommissionsMacroTasks.isBlockState(blockState); }
    public static final boolean isDwarvenCommissionsMacroFeature(DwarvenCommissionsMacroFeature self, BlockPos pos, BlockState blockState) { return self.isBlockPos(pos, blockState); }
    public static final boolean isEntry(Entry entry) { return DwarvenCommissionsController.isExpiredEntityCooldown(entry); }
    public static final boolean isEntryPrimary(Entry entry) { return DwarvenCommissionsController.isMovedEntityPosition(entry); }
    public static final boolean isTransformCallback(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    public static final boolean isTransformCallbackPrimary(Function1 callback, Object obj) { return (Boolean) callback.invoke(obj); }
    static final boolean matchesTargetEntity(LivingEntity entity) { return boundingBox.contains(entity.position()) && (double) entity.getHealth() > 1.0; }
    static final boolean matchesTransformCallback(Function1 callback, LivingEntity entity) { return DwarvenCommissionsController.matchesEligibleMob(callback, entity); }
    static final boolean isTargetEntity(LivingEntity entity) { return true; }
    static final boolean isTargetEntityPrimary(LivingEntity entity) { return entity.position().x >= -154.0 || entity.position().z <= 152.0 || entity.position().y >= 143.0; }
    static final int resolveCount() { return MiningStatsFetcher.INSTANCE.getCountSecondary(); }
    public static final List resolveItems(DwarvenCommissionsMacroFeature self, String str) { return self.getItems(str); }
    public static final Iterable resolveIterable(MiningTargetController controller) { return DwarvenCommissionsMacroTasks.resolveIterable(controller); }

    public static AutoDrillRefuelTask.Settings invokeWithDefaults(DwarvenCommissionsMacroFeature self, Runnable task, int mask, Object marker) {
        return self.createCompletionCallback((mask & 1) != 0 ? null : task);
    }

    public static void invokeWithDefaultsAlt(DwarvenCommissionsMacroFeature self, Function0 action, int mask, Object marker) {
        self.processActionCallback((mask & 1) != 0 ? null : action);
    }

    public AutoDrillRefuelTask.Settings createCompletionCallback(Runnable task) { return DwarvenCommissionsController.createRefuelSettings(this, task); }
    public boolean hasState() { return DwarvenCommissionsController.tryInterruptForHotmUpgrade(this); }
    public boolean hasStateSecondary() { return DwarvenCommissionsMacroTasks.hasStateSecondary(this); }
    public boolean hasPendingCommissionTarget() { return DwarvenCommissionsMacroTasks.hasPendingCommissionTarget(this); }
    public boolean hasActiveMiningCommission() { return DwarvenCommissionsMacroTasks.hasActiveMiningCommission(this); }
    public boolean isCommissionReadyForClaim() { return DwarvenCommissionsMacroTasks.isCommissionReadyForClaim(this); }
    public boolean canRunCommissionCycle() { return DwarvenCommissionsMacroTasks.canRunCommissionCycle(this); }
    public boolean isStateRemote() { return DwarvenCommissionsMacroTasks.isStateRemote(this); }
    public boolean isParentScreen(Screen screen) { return DwarvenCommissionsController.isCommissionsContainerScreen(screen); }
    public boolean isBlockPos(BlockPos pos, BlockState blockState) { return DwarvenCommissionsController.isMineableCandidateReachable(this, pos); }
    public boolean needsEmissaryNpcTravel() { return DwarvenCommissionsController.needsEmissaryNpcTravel(this); }
    public boolean shouldSwitchToGoblinWeapon() { return DwarvenCommissionsController.checkGoblinCombat(this); }
    public final boolean matchDwarvenCommissionSlot(int idx, String str) { return DwarvenCommissionsMacroHelpers.matchDwarvenCommissionSlot(idx, str); }

    public String getText(String str) { return DwarvenCommissionsMacroTasks.getText(this, str); }
    public String resolveMithril(int idx, String str) { return DwarvenCommissionsMacroTasks.resolveMithril(this, idx, str); }
    public Pair resolvePair(String str) { return DwarvenCommissionsMacroTasks.resolvePair(this, str); }
    public Integer resolveIndex(BlockPos pos) { return DwarvenCommissionsMacroTasks.resolveIndex(this, pos); }
    public BlockPos resolveBlockPosAlt(String str) { return DwarvenCommissionsController.parseCustomSpotCoords(str); }
    public List getItems(String str) { return DwarvenCommissionsMacroTasks.getItems(this, str); }
    public List resolveItems() { return DwarvenCommissionsController.collectAllAreaWaypoints(this); }
    public List resolveItems(List list) { return DwarvenCommissionsMacroTasks.resolveItems(this, list); }
    public List resolveItemsPrimary() { return DwarvenCommissionsMacroTasks.resolveItemsPrimary(this); }
    public List resolveItemsPrimary(List list) { return this.getPickTitaniumSpot() && enabled ? this.resolveItems(list) : list; }

    public final void parseDwarvenCommissionList(List list) { DwarvenCommissionsMacroHelpers.parseDwarvenCommissionList(this, list); }
    public final void tickDwarvenCommissionState() { DwarvenCommissionsMacroHelpers.tickDwarvenCommissionState(this); }
    public final void resetDwarvenCommissionState() { DwarvenCommissionsMacroHelpers.resetDwarvenCommissionState(this); }

    public void resetState() { if (rotationHandle != null) { rotationHandle.processTarget(); } rotationHandle = null; }
    public void processTarget() { DwarvenCommissionsMacroTasks.processTarget(this); }
    public void processTargetPrimary() { DwarvenCommissionsController.startMithrilGourmand(this); }
    public void processTargetSecondary() {
        if (goblinTarget != null) {
            MiningTargetController controller = goblinTarget;
            resolvedItems = controller.pollRespawnedBlocks(this.getMiningSpreadHeatmap(), () -> resolveIterable(controller));
        }
    }
    public void processTargetAlternate() { DwarvenCommissionsMacroHelpers.processTargetAlternate(this); }
    public void processTargetExtended() { DwarvenCommissionsMacroTasks.processTargetExtended(this); }
    public void processTargetInternal() { DwarvenCommissionsController.tickKillSentry(this); }
    public void processTargetDirect() { if (secondaryIndex != null) { this.processTargetFiltered(); } else { this.processTargetNormalized(); } }
    public void processTargetResolved() { DwarvenCommissionsMacroTasks.processTargetResolved(this); }
    public void processTargetChecked() { DwarvenCommissionsMacroTasks.processTargetChecked(this); }
    public void processTargetFiltered() { DwarvenCommissionsController.openCommissionsWithPigeon(this); }
    public void processTargetNormalized() { if (this.getRoutesMode() && !this.needsEmissaryNpcTravel()) { this.processTargetChecked(); } else { this.processTargetBounded(); } }
    public void processTargetBounded() { DwarvenCommissionsMacroTasks.processTargetBounded(this); }
    public void processTargetPending() { DwarvenCommissionsMacroTasks.processTargetPending(this); }
    public void processTargetCurrent() { DwarvenCommissionsController.stepGoToCommission(this); }
    public void processTargetPrevious() { DwarvenCommissionsMacroHelpers.processTargetPrevious(this); }
    public void processTargetInitial() { DwarvenCommissionsMacroTasks.processTargetInitial(this); }
    public void processTargetFinal() { DwarvenCommissionsMacroTasks.processTargetFinal(this); }
    public void processTargetSource() { DwarvenCommissionsController.checkHotmUpgradeBeforeGoTo(this); }
    public void processCommissionComplete() { DwarvenCommissionsController.onCommissionComplete(this); }
    public void processBlockPos(BlockPos pos) { DwarvenCommissionsController.checkVeinContested(this, pos); }
    public void processTargetEntity(LivingEntity entity) { DwarvenCommissionsController.aimAtEntity(entity); }
    public void processTargetEntitySecondary(LivingEntity entity) { targetEntity = entity; jFXB = entity != null ? CombatTargetExtensions.asCombatTarget(entity) : null; }
    public void processActionCallback(Function0 action) { DwarvenCommissionsController.waitScreenOpen(action); }
    public void processActionCallback(Function0 onLeftClick, Function0 onComplete) {
        this.updateState(Mode.Idle);
        Function0 drillSwapCallback = () -> resolveActionCallback(onLeftClick, onComplete);
        this.processActionCallbackPrimary(() -> resolveDwarvencommissionsDrill(drillSwapCallback));
    }
    public void processActionCallbackPrimary(Function0 action) { DwarvenCommissionsController.performRodSwapIfConfigured(this, action); }

    public enum Mode {
        Start,
        OpenCommissions,
        CheckOutCommissions,
        UpgradeHotm,
        GoToCommission,
        DoCommission,
        KillSentry,
        Idle;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class EntryComparator implements Comparator {

        public final Map lookupMap;

        public EntryComparator(Map lookupMap) {
            this.lookupMap = lookupMap;
        }

        @Override
        public final int compare(Object first, Object second) {
            int firstPriority = DwarvenCommissionsController.computeEntryPriority((Integer) this.lookupMap.get((BlockPos) first));
            int secondPriority = DwarvenCommissionsController.computeEntryPriority((Integer) this.lookupMap.get((BlockPos) second));
            return ComparisonsKt.compareValues(firstPriority, secondPriority);
        }
    }

    public static final class HudComposable {

        public static final HudComposable INSTANCE = new HudComposable();
        public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(
            11587555,
            false,
            (Function2) (composer, number) -> HudComposable.renderContent((Composer) composer, ((Number) number).intValue())
        );

        public final Function2 getComposableLambda() {
            return composableLambda;
        }

        public static final Unit renderContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                DwarvenCommissionsHud.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
