package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.commissions.GlaciteCommissionsController;
import zip.nebula.client.feature.mining.commissions.GlaciteCommissionsHud;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.mining.GlaciteCommissionsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class GlaciteCommissionsMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final GlaciteCommissionsMacroFeature INSTANCE = new GlaciteCommissionsMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "coldThreshold", "getColdThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "disableOnMineshaft", "getDisableOnMineshaft()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoRodSwap", "getAutoRodSwap()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "rodSwapDelay", "getRodSwapDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoDrillSwap", "getAutoDrillSwap()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "fuelType", "getFuelType()I", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "usePickaxeAbility", "getUsePickaxeAbility()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "blueCheeseSwap", "getBlueCheeseSwap()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "minPickobulusBlocks", "getMinPickobulusBlocks()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "minManaPercent", "getMinManaPercent()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "routesMode", "getRoutesMode()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useGlaciteRoute", "getUseGlaciteRoute()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "glaciteRoute", "getGlaciteRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useTungstenRoute", "getUseTungstenRoute()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "tungstenRoute", "getTungstenRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useUmberRoute", "getUseUmberRoute()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "umberRoute", "getUmberRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useGemstoneRoutes", "getUseGemstoneRoutes()Z", 0),
        new PropertyReference1Impl(GlaciteCommissionsMacroFeature.class, "useGemstoneReturnRoutes", "getUseGemstoneReturnRoutes()Z", 0)
    };

    public static final List rotationDistanceThresholdSetting;
    public static final Map preSelectNextSetting;
    public static final List optimizeMiningSpreadSetting;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final KeybindSetting toggleGlaciteCommissionsMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Glacite Commissions Macro", "Assign a key to toggle the Glacite Commissions Macro", (Function1) boolVal -> GlaciteCommissionsMacroFeature.resolveEnabled(((Boolean) boolVal).booleanValue()), null, null, 48, null);
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
    public static final List anchorBlocksModeSetting = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Glacite Commissions Stats", null, () -> INSTANCE.getShowHud(), null, HudComposable.INSTANCE.getComposableLambda(), 10, null));
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
    public static final MacroTravelSettings primaryAnchorBlocksModeSetting = new MacroTravelSettings(INSTANCE);
    public static final SliderSetting coldThresholdSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 50.0, "Cold Threshold", null, 0.0, 100.0, 0, null, null, null, 484, null);
    public static final ToggleSetting disableOnMineshaftSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Disable on Mineshaft Spawn", null, null, null, 28, null);
    public static final ToggleSetting autoRodSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Rod Swap before Commission Claim", null, null, null, 28, null);
    public static final SliderSetting rodSwapDelaySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 5, "Rod Swap Delay (ticks)", "Delay between casting the rod and opening the commissions menu. Raise it on high ping if the menu closes instantly.", 0, 40, 0, null, () -> !INSTANCE.getAutoRodSwap(), null, 320, null);
    public static final ToggleSetting autoDrillSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Drill Swap before Commission Claim", null, null, null, 28, null);

    public static final SettingCategory autoRefuelCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Refuel", null, 2, null);
    public static final ToggleSetting autoRefuelSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Enable Auto Refuel", null, null, null, 28, null);
    public static final SliderSetting fuelThresholdSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, 50.0, "Fuel Threshold (%)", null, 1.0, 100.0, 0, null, null, null, 452, null);
    public static final DropdownSetting fuelTypeDelegate;
    public static final ToggleSetting autoBuyFuelSetting = SettingCategory.invokeWithDefaults(autoRefuelCategory, false, "Auto Buy from Bazaar", null, null, null, 28, null);

    public static final SettingCategory autoHotmUpgraderCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto HOTM Upgrader", null, 2, null);
    public static final ToggleSetting autoHotmUpgraderSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);
    public static final SliderSetting hotmMinUpgradesSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, () -> !INSTANCE.getAutoHotmUpgrader(), null, 352, null);
    public static final CustomPlanSetting hotmPlannerSetting = SettingCategory.invokeWithDefaultsAlt(autoHotmUpgraderCategory, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", () -> !INSTANCE.getAutoHotmUpgrader(), null, 16, null);

    public static final SettingCategory pickaxeAbilityCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Pickaxe Ability", null, 2, null);
    public static final ToggleSetting usePickaxeAbilitySetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, false, "Use Pickaxe Ability", null, null, null, 28, null);
    public static final ToggleSetting blueCheeseSwapSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, false, "Blue Cheese Swap", null, () -> !INSTANCE.getUsePickaxeAbility(), null, 20, null);
    public static final SliderSetting minPickobulusBlocksSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, 30.0, "Min Pickobulus Blocks", null, 5.0, 64.0, 0, null, () -> !INSTANCE.getUsePickaxeAbility(), null, 324, null);
    public static final SliderSetting minManaPercentSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, 90.0, "Min Mana % (For Maniac Miner)", null, 0.0, 100.0, 0, null, () -> !INSTANCE.getUsePickaxeAbility(), null, 324, null);

    public static final SettingCategory routesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Routes", null, 2, null);
    public static final ToggleSetting routesModeSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Routes Mode", null, null, null, 28, null);
    public static final ToggleSetting useGlaciteRouteSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Glacite Route", null, () -> !INSTANCE.getRoutesMode(), null, 20, null);
    public static final RouteOptionSetting glaciteRouteSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, "Glacite Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), () -> !INSTANCE.getRoutesMode() || !INSTANCE.getUseGlaciteRoute(), null, 36, null);
    public static final ToggleSetting useTungstenRouteSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Tungsten Route", null, () -> !INSTANCE.getRoutesMode(), null, 20, null);
    public static final RouteOptionSetting tungstenRouteSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, "Tungsten Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), () -> !INSTANCE.getRoutesMode() || !INSTANCE.getUseTungstenRoute(), null, 36, null);
    public static final ToggleSetting useUmberRouteSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Umber Route", null, () -> !INSTANCE.getRoutesMode(), null, 20, null);
    public static final RouteOptionSetting umberRouteSetting = SettingCategory.invokeWithDefaultsSecondary(routesCategory, null, "Umber Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), () -> !INSTANCE.getRoutesMode() || !INSTANCE.getUseUmberRoute(), null, 36, null);
    public static final ToggleSetting useGemstoneRoutesSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Gemstone Routes", null, () -> !INSTANCE.getRoutesMode(), null, 20, null);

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

    static {
        rotationDistanceThresholdSetting = GlaciteCommissionsController.createCommissionRegexes();
        preSelectNextSetting = GlaciteCommissionsController.createGemstoneWaypoints();
        optimizeMiningSpreadSetting = CollectionsKt.listOf(new String[] { "Drill", "Pickaxe", "Pickonimbus", "Bingonimbus", "Gemstone Gauntlet" });
        fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoRefuelCategory, 0, "Fuel Type", null, new String[] { "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel" }, null, null, 52, null);
        lookupMap = GlaciteCommissionsController.createGemstoneRouteMap(routesCategory, preSelectNextSetting.keySet(), " Gemstone Route", () -> !INSTANCE.getRoutesMode() || !INSTANCE.getUseGemstoneRoutes());
        useGemstoneReturnRoutesDelegate = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Gemstone Return to Area Routes", null, () -> !INSTANCE.getRoutesMode(), null, 20, null);
        primaryLookupMap = GlaciteCommissionsController.createGemstoneRouteMap(routesCategory, preSelectNextSetting.keySet(), " Gemstone Area Route", () -> !INSTANCE.getRoutesMode() || !INSTANCE.getUseGemstoneReturnRoutes());
        clientClass = new WarpRoute("Glacite Commissions Return Back", "camp", SkyBlockProfileTracker.Stage.DWARVEN_MINES, CollectionsKt.emptyList());
        primaryClientClass = new AreaRequirement("Glacite Tunnels", (Function0) GlaciteCommissionsController::isInGlaciteTunnelsProfile);
        nestedState = INSTANCE.getSessionStats().getText("Commissions");
        primaryNestedState = INSTANCE.getSessionStats().getText("HOTM XP");
        uiState = ComposeStateUtils.mutableStateOf("");
        primaryUiState = ComposeStateUtils.mutableStateOf(0.0F);
        secondaryUiState = ComposeStateUtils.mutableStateOf(Mode.Start);
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
        primaryCount = -1;
        currentGemstoneType = "";
        alternateCount = -1;
        currentRouteDisplayName = "";
        itemSet = SetsKt.emptySet();
        primaryItems = CollectionsKt.emptyList();
        entryCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        seenSet = new HashSet();
        alternateClientClass = new VeinClaimCache((Function1) blockState -> GlaciteCommissionsMacroFeature.hasBlockState((BlockState) blockState));
        fallbackClientClass = new VeinClaimCache((Function1) blockState -> GlaciteCommissionsMacroFeature.isBlockState((BlockState) blockState));
        primaryItemSet = SetsKt.emptySet();
        primaryEntryCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
        itBelongsToAnotherPlayer = new GoldenGoblinCombatTask(INSTANCE.getMacroName());
        alternateItems = CollectionsKt.emptyList();
    }

    public GlaciteCommissionsMacroFeature() {
        super("Glacite Commissions Macro", GlaciteCommissionsModule.INSTANCE, null, 0L, 12, null);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        GlaciteCommissionsController.dispatchClientTick(this);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        GlaciteCommissionsMacroTasks.onRender3DEvent(this, render3DEvent);
    }

    @Subscribe(priority = 169)
    public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (enabled) {
            warpOutFailsafeEvent.cancel();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        GlaciteCommissionsController.onChatReceiveCommissionComplete(this, receive);
    }

    @Subscribe
    public final void onReceiveAlt(ChatEvent.Receive receive) {
        GlaciteCommissionsController.onChatReceiveCampfireReset(receive);
    }

    @Subscribe
    public final void onReceiveExtra(ChatEvent.Receive receive) {
        GlaciteCommissionsMacroTasks.onReceiveExtra(this, receive);
    }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        AutoHotmUpgrader.INSTANCE.processTargetSecondary();
        if (!this.isHoldingValidMiningTool()) {
            return false;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, count, "glacitecommissions-pickaxe", null, 4, null);
        internalEnabled = true;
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
        return true;
    }

    @Override
    public void resetTransientState() {
        GlaciteCommissionsMacroTasks.resetTransientState(this);
    }

    @Override
    public void clearRuntimeState() {
        GlaciteCommissionsMacroTasks.clearRuntimeState(this);
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public boolean shouldReturnBack() {
        Mode mode = this.resolveTargetDetailed();
        return mode == Mode.GoToCommission
            || (mode == Mode.DoCommission && !secondaryEnabled && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && !MiningStatsFetcher.INSTANCE.isEnabledAux());
    }

    @Override
    public boolean isInCriticalAction() {
        return this.resolveTargetDetailed() == Mode.DoCommission;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return primaryClientClass;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleGlaciteCommissionsMacroSetting;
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
        return anchorBlocksModeSetting;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return primaryAnchorBlocksModeSetting;
    }

    public WarpRoute getClientClass() {
        return clientClass;
    }

    public final MacroStatsTracker.NamedEntry getNestedState() {
        return nestedState;
    }

    public final MacroStatsTracker.NamedEntry getPrimaryNestedState() {
        return primaryNestedState;
    }

    public final String getText() {
        return GlaciteCommissionsMacroTasks.getText(this);
    }

    public final String getTextPrimary() {
        State state = uiState;
        return (String) state.getValue();
    }

    public final float getFactor() {
        State state = primaryUiState;
        return ((Number) state.getValue()).floatValue();
    }

    public Mode resolveTargetDetailed() {
        State state = secondaryUiState;
        return (Mode) state.getValue();
    }

    public void updateState(Mode mode) {
        uiStateSet(secondaryUiState, mode);
    }

    public void updateText(String str) {
        uiStateSet(uiState, str);
    }

    public void processFactor(float floatVal) {
        uiStateSet(primaryUiState, Float.valueOf(floatVal));
    }

    private static void uiStateSet(MutableState state, Object val) {
        state.setValue(val);
    }

    public boolean getShowHud() { return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
    public Number getRotationDurationMultiplier() { return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    public Number getColdThreshold() { return (Number) coldThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    public boolean getDisableOnMineshaft() { return (Boolean) disableOnMineshaftSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    public boolean getAutoRodSwap() { return (Boolean) autoRodSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    public Number getRodSwapDelay() { return (Number) rodSwapDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    public boolean getAutoDrillSwap() { return (Boolean) autoDrillSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    public boolean getAutoRefuel() { return (Boolean) autoRefuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
    public Number getFuelThreshold() { return (Number) fuelThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
    public int getFuelType() { return ((Number) fuelTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue(); }
    public boolean getAutoBuyFuel() { return (Boolean) autoBuyFuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
    public boolean getAutoHotmUpgrader() { return (Boolean) autoHotmUpgraderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]); }
    public Number getHotmMinUpgrades() { return (Number) hotmMinUpgradesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    public boolean getUsePickaxeAbility() { return (Boolean) usePickaxeAbilitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]); }
    public boolean getBlueCheeseSwap() { return (Boolean) blueCheeseSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    public Number getMinPickobulusBlocks() { return (Number) minPickobulusBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]); }
    public Number getMinManaPercent() { return (Number) minManaPercentSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]); }
    public boolean getRoutesMode() { return (Boolean) routesModeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]); }
    public boolean getUseGlaciteRoute() { return (Boolean) useGlaciteRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]); }
    public NamedSettingOption getGlaciteRoute() { return (NamedSettingOption) glaciteRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]); }
    public boolean getUseTungstenRoute() { return (Boolean) useTungstenRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]); }
    public NamedSettingOption getTungstenRoute() { return (NamedSettingOption) tungstenRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]); }
    public boolean getUseUmberRoute() { return (Boolean) useUmberRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]); }
    public NamedSettingOption getUmberRoute() { return (NamedSettingOption) umberRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]); }
    public boolean getUseGemstoneRoutes() { return (Boolean) useGemstoneRoutesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[24]); }
    public boolean getUseGemstoneReturnRoutes() { return (Boolean) useGemstoneReturnRoutesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]); }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final void processTarget() { GlaciteCommissionsController.processTarget(); }
    public static final void processTargetPrimary() { INSTANCE.updateState(Mode.DoCommission); }
    public static final void processTargetFallback() { GlaciteCommissionsController.stopMiningAndClearTargets(); }
    public static final void processTargetExtended() { INSTANCE.updateState(Mode.DoCommission); }
    public static final void openTarget() { INSTANCE.updateState(Mode.OpenCommissions); }
    public static final Unit resolveTargetPrimary() { INSTANCE.updateState(Mode.OpenCommissions); return Unit.INSTANCE; }
    public static final Unit resolveTargetChecked() { INSTANCE.updateState(Mode.OpenCommissions); return Unit.INSTANCE; }
    public static final Unit resolveTargetCompact() { INSTANCE.updateState(Mode.GoToCommission); return Unit.INSTANCE; }
    public static final Unit resolveTargetFallback() { return GlaciteCommissionsMacroTasks.resolveTargetFallback(); }
    public static final Unit resolveTargetExtended() { return GlaciteCommissionsMacroTasks.resolveTargetExtended(); }
    static final Unit resolveTarget() { MiningStatsFetcher.INSTANCE.applyTask(GlaciteCommissionsMacroFeature::tryStartHotmUpgrade); return Unit.INSTANCE; }
    static final Unit resolveTargetSecondary() { INSTANCE.updateState(Mode.Start); return Unit.INSTANCE; }
    static final int resolveCountPrimary() { return MiningStatsFetcher.INSTANCE.getCountSecondary(); }
    static final List resolveItems() { return GlaciteCommissionsController.resolveActiveWaypointItems(); }
    public static final void tryStartHotmUpgrade() { GlaciteCommissionsController.tryStartInitialHotmUpgrade(INSTANCE); }

    public static final boolean hasBlockState(BlockState blockState) { return secondaryClientClass != null && secondaryClientClass.matchesBlockState(blockState); }
    public static final boolean isBlockState(BlockState blockState) { return GlaciteCommissionsMacroTasks.isBlockState(blockState); }
    public static final boolean isBlockStatePrimary(BlockState blockState) { return GlaciteCommissionsMacroTasks.isBlockStatePrimary(blockState); }
    public static final Unit resolveBlockPos(BlockPos pos) { entryCache.put(pos, Unit.INSTANCE); return Unit.INSTANCE; }
    public static final BlockPos resolveBlockPos(GlaciteCommissionsMacroFeature self, BlockPos pos, Vec3 vec, BrokenBlockTracker tracker) { return self.resolveBlockPos(pos, vec, tracker); }
    public static final Object resolveGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature self, Continuation continuation) { return GlaciteCommissionsController.solveGeneralVeinRoute(self, continuation); }
    public static final Object resolveGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature self, BlockPos pos, Continuation continuation) { return GlaciteCommissionsController.solveVeinRouteToBlock(self, pos, continuation); }
    public static final boolean isGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature self, BlockPos pos, BlockState blockState) { return self.isBlockPos(pos, blockState); }
    public static final boolean isGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature self, BlockPos pos) { return self.isGlacite(pos); }
    public static final boolean isTargetBlockValid(GlaciteCommissionsMacroFeature self, BlockPos pos, BlockState blockState) { return self.isBlockPosSecondary(pos, blockState); }
    public static final boolean isBlockReachableFromEye(GlaciteCommissionsMacroFeature self, BlockPos pos, Vec3 vec) { return GlaciteCommissionsController.isBlockReachable(pos, vec); }
    public static final void processGlaciteCommissionsMacroFeature(GlaciteCommissionsMacroFeature self) { self.resetState(); }
    public static final Iterable resolveIterable(MiningTargetController controller) { return GlaciteCommissionsMacroTasks.resolveIterable(controller); }

    public static final Job getActiveJob() { return activeJob; }
    public static final void setActiveJob(Job job) { activeJob = job; }
    public static final BlockPos getBlockPos() { return blockPos; }
    public static final void setBlockPos(BlockPos pos) { blockPos = pos; }
    public static final BlockPos getPrimaryBlockPos() { return primaryBlockPos; }
    public static final void setPrimaryBlockPos(BlockPos pos) { primaryBlockPos = pos; }
    public static final ConfigurableBlockSelector getSecondaryClientClass() { return secondaryClientClass; }

    public static final void logFailedExecute() { GlaciteCommissionsMacroTasks.logFailedExecute(); }
    public static final void logFailedTo() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to execute commission route");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    public static final void logSettingState(Mode mode) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Setting state back to " + mode);
        INSTANCE.updateState(mode);
    }

    public static final Unit findFailedTo(String str) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to pathfind closer");
        INSTANCE.updateState(Mode.DoCommission);
        return Unit.INSTANCE;
    }

    public static Vec3 valueWithDefaults(GlaciteCommissionsMacroFeature self, LivingEntity entity, Vec3 vec, double range, int mask, Object marker) {
        Vec3 effectiveVec = (mask & 2) != 0 ? MinecraftAccessor.getPlayer().getEyePosition() : vec;
        double effectiveRange = (mask & 4) != 0 ? MinecraftAccessor.getPlayer().entityInteractionRange() : range;
        return self.resolvePosition(entity, effectiveVec, effectiveRange);
    }

    public int resolveCount() { return primaryCount == 0 ? Companion.INSTANCE.getAnchorBlocksMode() : GlaciteUmber.INSTANCE.getAnchorBlocksMode(); }
    public Vec3 resolvePosition(LivingEntity entity, Vec3 vec, double range) { return GlaciteCommissionsMacroTasks.resolvePosition(this, entity, vec, range); }
    public Vec3 resolvePosition() { return GlaciteCommissionsController.resolveWaypointAnchorCenter(this); }
    public boolean isBlockPos(BlockPos pos, BlockState blockState) { return GlaciteCommissionsMacroTasks.isBlockPos(this, pos, blockState); }
    public boolean isBlockPos(BlockPos pos) { return GlaciteCommissionsController.isWalkableTarget(pos); }
    public boolean isBlockPos(BlockPos targetPos, BlockPos standPos, BlockState blockState) { return GlaciteCommissionsController.canReachTargetFromStand(targetPos, standPos, blockState); }
    public boolean isBlockPosPrimary(BlockPos pos, BlockState blockState) { return GlaciteCommissionsController.isStandableSnowBlock(pos, blockState); }
    public boolean isBlockPosPrimary(BlockPos pos) { return !(this.getRoutesMode() && routeData instanceof MiningRoute) || (this.resolveCount() != 1 || !itemSet.contains(pos)); }
    public boolean isBlockPosSecondary(BlockPos pos, BlockState blockState) { return GlaciteCommissionsMacroTasks.isBlockPosSecondary(this, pos, blockState); }
    public boolean isBlockPosAlt(BlockPos pos, Vec3 vec) { return GlaciteCommissionsController.isBlockReachable(pos, vec); }
    public boolean isGlacite(BlockPos pos) { return GlaciteCommissionsController.isGlaciteCandidate(pos); }
    public boolean isHiddenInRoutesMode() { return GlaciteCommissionsController.isPlayerIntersectingBlocks(); }
    public boolean isTargetEntity(LivingEntity entity, Vec3 vec, double range) { return GlaciteCommissionsController.isValidGoblinEntity(entity, vec, range); }
    public boolean hasStatePrimary() { return GlaciteCommissionsController.tryInterruptForHotmUpgrade(this); }
    public boolean hasAvailableGlaciteRoute() { return GlaciteCommissionsMacroTasks.hasAvailableGlaciteRoute(this); }
    public boolean isHoldingValidMiningTool() { return GlaciteCommissionsMacroTasks.isHoldingValidMiningTool(this); }
    public boolean hasPendingCorpseOrCommission() { return GlaciteCommissionsMacroTasks.hasPendingCorpseOrCommission(this); }
    public boolean hasValidTargetEntity() { return GlaciteCommissionsMacroTasks.hasValidTargetEntity(this); }
    public boolean needsAutoDrillRefuel() { return GlaciteCommissionsMacroTasks.needsAutoDrillRefuel(this); }
    public LivingEntity resolveTargetEntity() { return GlaciteCommissionsMacroTasks.resolveTargetEntity(this); }
    public Pair resolvePair(String str) { return GlaciteCommissionsMacroTasks.resolvePair(this, str); }
    public List resolveItemsPrimary() { return GlaciteCommissionsMacroTasks.resolveItemsPrimary(this); }
    public BlockPos resolveBlockPos(BlockPos pos, Vec3 vec, BrokenBlockTracker tracker) { return GlaciteCommissionsMacroTasks.resolveBlockPos(this, pos, vec, tracker); }
    public PathfindingEngine.SneakPolicy resolveTargetNormalized() { return GlaciteCommissionsController.resolveSneakPolicy(); }
    public String resolveGemstoneCollector() { return GlaciteCommissionsController.resolveCollectorName(); }

    public void resetState() { GlaciteCommissionsController.startDynamicStandWalk(this); }
    public void resetStatePrimary() { GlaciteCommissionsMacroTasks.resetStatePrimary(this); }
    public void resetStateSecondary() { GlaciteCommissionsMacroTasks.resetStateSecondary(this); }
    public void processBlockPos(BlockPos pos) { GlaciteCommissionsController.checkVeinContested(this, pos); }
    public void processTargetSecondary() { GlaciteCommissionsMacroTasks.processTargetSecondary(this); }
    public void processTargetAlternate() { GlaciteCommissionsMacroTasks.processTargetAlternate(this); }
    public void processTargetInternal() { GlaciteCommissionsMacroTasks.processTargetInternal(this); }
    public void processTargetChecked() { GlaciteCommissionsMacroTasks.processTargetChecked(this); }
    public void processTargetFiltered() { GlaciteCommissionsController.clearCombatTargetState(); }
    public void processTargetBounded() { GlaciteCommissionsController.launchCloserVeinSearchIfNeeded(); }
    public void processTargetCompact() { GlaciteCommissionsController.checkHotmUpgradeBeforeCommission(this); }
    public void processActionCallbackPrimary(Function0 action) { GlaciteCommissionsController.scheduleWarpToCamp(this, action); }
    public void logTarget() { GlaciteCommissionsController.stopDynamicWalk(this); }

    public static BlockMiningController.MiningSettings buildActiveMiningSettings() {
        if (primaryCount == 0) {
            Companion c = Companion.INSTANCE;
            return new BlockMiningController.MiningSettings(
                c.getReach().doubleValue(),
                c.getMovement(),
                c.getSneak(),
                c.getPacketMining(),
                c.getRotationDistanceThreshold().floatValue(),
                c.getSelectClosestRotations(),
                c.getMinerRotationDurationMultiplier().doubleValue()
            );
        }
        GlaciteUmber g = GlaciteUmber.INSTANCE;
        return new BlockMiningController.MiningSettings(
            g.getReach().doubleValue(),
            g.getMovement(),
            g.getSneak(),
            g.getPacketMining(),
            g.getRotationDistanceThreshold().floatValue(),
            g.getSelectClosestRotations(),
            g.getMinerRotationDurationMultiplier().doubleValue()
        );
    }

    public void processTargetDirect() {
        if (goblinTarget != null) {
            MiningTargetController controller = goblinTarget;
            primaryItems = controller.pollRespawnedBlocks(primaryCount == 1 && GlaciteUmber.INSTANCE.getMiningSpreadHeatmap(), () -> resolveIterable(controller));
        }
    }

    public static final class Companion {

        public static final Companion INSTANCE = new Companion();
        public static final KProperty[] DELEGATED_PROPERTIES;
        public static final SettingCategory gemstonesMinerCategory = ConfigManager.getOrCreateCategoryWithDefaults(GlaciteCommissionsMacroFeature.INSTANCE.getParentModule().getConfigManager(), "Gemstones Miner", null, 2, null);
        public static final SliderSetting reachSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);
        public static final SliderSetting minerRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
        public static final ToggleSetting movementSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Movement", null, null, null, 28, null);
        public static final ToggleSetting sneakSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Sneak While Mining", null, null, null, 28, null);
        public static final ToggleSetting packetMiningSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Packet Mining", null, null, null, 28, null);
        public static final SliderSetting rotationDistanceThresholdSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, (Function0) Companion::isState, null, 356, null);
        public static final ToggleSetting preselectNextTargetSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Pre Select Next Target", null, null, null, 28, null);
        public static final ToggleSetting selectClosestRotationsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Select Closest Rotations", null, null, null, 28, null);
        public static final ToggleSetting killGoblinsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Kill Golden/Diamond Goblins", "Target goblins in reach while mining if they spawn.", null, null, 24, null);
        public static final ToggleSetting dontMineOnItemPlaceWaypointSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Don't Mine on Item Place Waypoint", null, null, null, 28, null);
        public static final ToggleSetting useWalkingRotationsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, true, "Use Walking Rotations during Route", null, null, null, 28, null);
        public static final DropdownSetting anchorBlocksModeDelegate;
        public static final ToggleSetting skipWaypointsWithoutAnchorsSetting = SettingCategory.invokeWithDefaults(gemstonesMinerCategory, false, "Skip Waypoints without Anchors", null, (Function0) Companion::isAnchorBlocksEnabled, null, 20, null);

        static {
            DELEGATED_PROPERTIES = new KProperty[] {
                new PropertyReference1Impl(Companion.class, "reach", "getReach()Ljava/lang/Number;", 0),
                new PropertyReference1Impl(Companion.class, "minerRotationDurationMultiplier", "getMinerRotationDurationMultiplier()Ljava/lang/Number;", 0),
                new PropertyReference1Impl(Companion.class, "movement", "getMovement()Z", 0),
                new PropertyReference1Impl(Companion.class, "sneak", "getSneak()Z", 0),
                new PropertyReference1Impl(Companion.class, "packetMining", "getPacketMining()Z", 0),
                new PropertyReference1Impl(Companion.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0),
                new PropertyReference1Impl(Companion.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0),
                new PropertyReference1Impl(Companion.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0),
                new PropertyReference1Impl(Companion.class, "killGoblins", "getKillGoblins()Z", 0),
                new PropertyReference1Impl(Companion.class, "dontMineOnItemPlaceWaypoint", "getDontMineOnItemPlaceWaypoint()Z", 0),
                new PropertyReference1Impl(Companion.class, "useWalkingRotations", "getUseWalkingRotations()Z", 0),
                new PropertyReference1Impl(Companion.class, "anchorBlocksMode", "getAnchorBlocksMode()I", 0),
                new PropertyReference1Impl(Companion.class, "skipWaypointsWithoutAnchors", "getSkipWaypointsWithoutAnchors()Z", 0)
            };
            String[] anchorModes = new String[] { "None", "Blacklist", "Whitelist", "First Priority", "Last Priority" };
            anchorBlocksModeDelegate = SettingCategory.invokeWithDefaultsExtra(gemstonesMinerCategory, 0, "Anchor Blocks Mode", null, anchorModes, null, null, 52, null);
        }

        public static final boolean isState() { return !INSTANCE.getPacketMining(); }
        public static final boolean isAnchorBlocksEnabled() { int mode = INSTANCE.getAnchorBlocksMode(); return mode >= 0 && mode < 2; }
        public final Number getReach() { return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
        public final Number getMinerRotationDurationMultiplier() { return (Number) minerRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
        public final boolean getMovement() { return (Boolean) movementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
        public final boolean getSneak() { return (Boolean) sneakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
        public final boolean getPacketMining() { return (Boolean) packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
        public final Number getRotationDistanceThreshold() { return (Number) rotationDistanceThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
        public final boolean getPreselectNextTarget() { return (Boolean) preselectNextTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
        public final boolean getSelectClosestRotations() { return (Boolean) selectClosestRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
        public final boolean getKillGoblins() { return (Boolean) killGoblinsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
        public final boolean getDontMineOnItemPlaceWaypoint() { return (Boolean) dontMineOnItemPlaceWaypointSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
        public final boolean getUseWalkingRotations() { return (Boolean) useWalkingRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
        public final int getAnchorBlocksMode() { return ((Number) anchorBlocksModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue(); }
        public final boolean getSkipWaypointsWithoutAnchors() { return (Boolean) skipWaypointsWithoutAnchorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    }

    public static final class GlaciteUmber {

        public static final GlaciteUmber INSTANCE = new GlaciteUmber();
        public static final KProperty[] DELEGATED_PROPERTIES;
        public static final SettingCategory glaciteUmberTungstenMinerCategory = ConfigManager.getOrCreateCategoryWithDefaults(GlaciteCommissionsMacroFeature.INSTANCE.getParentModule().getConfigManager(), "Glacite/Umber/Tungsten Miner", null, 2, null);
        public static final SliderSetting reachSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);
        public static final SliderSetting minerRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);
        public static final ToggleSetting movementSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Movement", null, null, null, 28, null);
        public static final ToggleSetting sneakSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Sneak While Mining", null, null, null, 28, null);
        public static final ToggleSetting packetMiningSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Packet Mining", null, null, null, 28, null);
        public static final SliderSetting rotationDistanceThresholdSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, (Function0) GlaciteUmber::isPacketMiningDisabled, null, 356, null);
        public static final ToggleSetting preselectNextTargetSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Pre Select Next Target", null, null, null, 28, null);
        public static final ToggleSetting optimizeMiningSpreadSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, true, "Optimize Mining Spread", null, null, null, 28, null);
        public static final ToggleSetting miningSpreadHeatmapSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Mining Spread Heatmap", null, (Function0) GlaciteUmber::isState, null, 20, null);
        public static final ToggleSetting selectClosestRotationsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Select Closest Rotations", null, null, null, 28, null);
        public static final ToggleSetting killGoblinsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Kill Golden/Diamond Goblins", "Target goblins in reach while mining if they spawn.", null, null, 24, null);
        public static final ToggleSetting dontMineOnItemPlaceWaypointSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Don't Mine on Item Place Waypoint", null, null, null, 28, null);
        public static final ToggleSetting useWalkingRotationsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, true, "Use Walking Rotations during Route", null, null, null, 28, null);
        public static final DropdownSetting anchorBlocksModeDelegate;
        public static final ToggleSetting skipWaypointsWithoutAnchorsSetting = SettingCategory.invokeWithDefaults(glaciteUmberTungstenMinerCategory, false, "Skip Waypoints without Anchors", null, (Function0) GlaciteUmber::isHiddenInRoutesMode, null, 20, null);

        static {
            DELEGATED_PROPERTIES = new KProperty[] {
                new PropertyReference1Impl(GlaciteUmber.class, "reach", "getReach()Ljava/lang/Number;", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "minerRotationDurationMultiplier", "getMinerRotationDurationMultiplier()Ljava/lang/Number;", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "movement", "getMovement()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "sneak", "getSneak()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "packetMining", "getPacketMining()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "optimizeMiningSpread", "getOptimizeMiningSpread()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "miningSpreadHeatmap", "getMiningSpreadHeatmap()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "killGoblins", "getKillGoblins()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "dontMineOnItemPlaceWaypoint", "getDontMineOnItemPlaceWaypoint()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "useWalkingRotations", "getUseWalkingRotations()Z", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "anchorBlocksMode", "getAnchorBlocksMode()I", 0),
                new PropertyReference1Impl(GlaciteUmber.class, "skipWaypointsWithoutAnchors", "getSkipWaypointsWithoutAnchors()Z", 0)
            };
            String[] anchorModes = new String[] { "None", "Blacklist", "Whitelist", "First Priority", "Last Priority" };
            anchorBlocksModeDelegate = SettingCategory.invokeWithDefaultsExtra(glaciteUmberTungstenMinerCategory, 0, "Anchor Blocks Mode", null, anchorModes, null, null, 52, null);
        }

        public static final boolean isState() { return !INSTANCE.getOptimizeMiningSpread(); }
        public static final boolean isPacketMiningDisabled() { return !INSTANCE.getPacketMining(); }
        public static final boolean isHiddenInRoutesMode() { int mode = INSTANCE.getAnchorBlocksMode(); return mode >= 0 && mode < 2; }
        public final Number getReach() { return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
        public final Number getMinerRotationDurationMultiplier() { return (Number) minerRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
        public final boolean getMovement() { return (Boolean) movementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
        public final boolean getSneak() { return (Boolean) sneakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
        public final boolean getPacketMining() { return (Boolean) packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
        public final Number getRotationDistanceThreshold() { return (Number) rotationDistanceThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
        public final boolean getPreselectNextTarget() { return (Boolean) preselectNextTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
        public final boolean getOptimizeMiningSpread() { return (Boolean) optimizeMiningSpreadSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
        public final boolean getMiningSpreadHeatmap() { return (Boolean) miningSpreadHeatmapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
        public final boolean getSelectClosestRotations() { return (Boolean) selectClosestRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
        public final boolean getKillGoblins() { return (Boolean) killGoblinsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
        public final boolean getDontMineOnItemPlaceWaypoint() { return (Boolean) dontMineOnItemPlaceWaypointSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]); }
        public final boolean getUseWalkingRotations() { return (Boolean) useWalkingRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
        public final int getAnchorBlocksMode() { return ((Number) anchorBlocksModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13])).intValue(); }
        public final boolean getSkipWaypointsWithoutAnchors() { return (Boolean) skipWaypointsWithoutAnchorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    }

    public enum Mode {
        Start,
        OpenCommissions,
        CheckOutCommissions,
        UpgradeHotm,
        GoToCommission,
        DoCommission,
        Idle;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class HudComposable {

        public static final HudComposable INSTANCE = new HudComposable();
        public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(
            -2130750069,
            false,
            (Function2) (composer, number) -> HudComposable.renderContent((Composer) composer, ((Number) number).intValue())
        );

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
