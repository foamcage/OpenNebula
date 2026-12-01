package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.jvm.internal.Reflection;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.CombatTargetFinder;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.DwarvenCommissionsModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
import zip.nebula.client.feature.mining.commissions.DwarvenCommissionsHud;
import zip.nebula.client.feature.mining.commissions.DwarvenMineLocations;
import zip.nebula.client.feature.mining.commissions.GoldenGoblinCombatTask;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
public final class DwarvenCommissionsMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final DwarvenCommissionsMacroFeature INSTANCE = new DwarvenCommissionsMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final Map lookupMap;

    public static final Map primaryLookupMap;

    public static final List items;

    public static final List primaryItems;

    public static final Regex MATCH_PATTERN = new Regex("\\s*(-?\\d{1,8})\\s*,\\s*(-?\\d{1,8})\\s*,\\s*(-?\\d{1,8})\\s*");

    public static final List secondaryItems;

    public static final AABB boundingBox = new AABB(-50.0, 124.0, 141.0, 69.0, 145.0, 180.0);

    public static final AABB primaryBoundingBox = new AABB(-47.0, 110.0, 185.0, -213.0, 153.0, 95.0);

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final KeybindSetting toggleDwarvenCommissionsMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Dwarven Commissions Macro", "Assign a key to toggle the Dwarven Commissions Macro", ((kotlin.jvm.functions.Function1) boolVal -> DwarvenCommissionsMacroFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 48, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List alternateItems = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Commissions Stats", null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHudShown), null, DwarvenCommissionsMacroFeature.HudComposable.INSTANCE.getComposableLambda(), 10, null));

    public static final ToggleSetting reachedMilestoneSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Reached Commission Milestone 1", "Unlocks emissaries other than King", null, null, 24, null);

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

    public static final ToggleSetting autoRodSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Rod Swap before Commission Claim", null, null, null, 28, null);

    public static final SliderSetting rodSwapDelaySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 5, "Rod Swap Delay (ticks)", "Delay between casting the rod and opening the commissions menu. Raise it on high ping if the menu closes instantly.", 0, 40, 0, null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessAutoRodSwap), null, 320, null);

    public static final ToggleSetting autoDrillSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Drill Swap before Commission Claim", null, null, null, 28, null);

    public static final ToggleSetting pickTitaniumSpotSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Pick Spot With Most Titanium", "On Titanium commissions, go to the spot with the most titanium around it.", ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isRoutesModeActive), null, 16, null);

    public static final SliderSetting titaniumCountRadiusSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 8, "Titanium Count Radius", "Titanium within this many blocks of a spot is counted", 3, 16, 0, null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenForTitaniumSpot), null, 320, null);

    public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);

    public static final SettingCategory minerCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Miner", null, 2, null);

    public static final SliderSetting reachSetting = SettingCategory.invokeWithDefaults(minerCategory, 4.5, "Block Reach", null, 2.0, 10.0, 1, null, null, null, 452, null);

    public static final SliderSetting minerRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(minerCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

    public static final ToggleSetting movementSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Movement", null, null, null, 28, null);

    public static final ToggleSetting sneakSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Sneak While Mining", null, null, null, 28, null);

    public static final ToggleSetting packetMiningSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Packet Mining", null, null, null, 28, null);

    public static final SliderSetting rotationDistanceThresholdSetting = SettingCategory.invokeWithDefaults(minerCategory, 10.0F, "Rotation Distance Threshold", null, 1.0F, 180.0F, 0, null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessPacketMining), null, 356, null);

    public static final ToggleSetting preselectNextTargetSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Pre Select Next Target", null, null, null, 28, null);

    public static final ToggleSetting optimizeMiningSpreadSetting = SettingCategory.invokeWithDefaults(minerCategory, true, "Optimize Mining Spread", null, null, null, 28, null);

    public static final ToggleSetting miningSpreadHeatmapSetting = SettingCategory.invokeWithDefaults(minerCategory, false, "Mining Spread Heatmap", null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessOptimizeSpread), null, 20, null);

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

    public static final ToggleSetting blueCheeseSwapSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, false, "Blue Cheese Swap", null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessPickaxeAbility), null, 20, null);

    public static final SliderSetting minPickobulusBlocksSetting = SettingCategory.invokeWithDefaults(pickaxeAbilityCategory, 30.0, "Min Pickobulus Blocks", null, 5.0, 64.0, 0, null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessPickaxeAbilityAlt), null, 324, null);

    public static final SettingCategory autoHotmUpgraderCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto HOTM Upgrader", null, 2, null);

    public static final ToggleSetting autoHotmUpgraderSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, false, "Enable Auto HOTM Upgrader", "Spend powder whenever the macro can safely yield using the selected HOTM plan.", null, null, 24, null);

    public static final SliderSetting hotmMinUpgradesSetting = SettingCategory.invokeWithDefaults(autoHotmUpgraderCategory, 5.0, "Min Upgrade Levels", "Wait until this many powder levels are affordable before opening the HOTM menu. Unlocks and Core of the Mountain are bought right away.", 1.0, 50.0, 0, null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessAutoHotm), null, 352, null);

    public static final CustomPlanSetting hotmPlannerSetting = SettingCategory.invokeWithDefaultsAlt(autoHotmUpgraderCategory, new HotmPlannerConfig(0, null, null, null, null, null, 63, null), "HOTM Planner", "Choose or edit a HOTM plan.", ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessAutoHotmAlt), null, 16, null);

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

    public static final Unit findText(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to pathfind to commission spot " + alternateCount + " of area " + currentMiningArea);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final Unit resolveDwarvencommissionsDrill() {
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, primaryIndex, "dwarvencommissions-drill", null, 4, null);
        return Unit.INSTANCE;
    }

    void processTarget() {
        DwarvenCommissionsMacroTasks.processTarget(this);
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    void processActionCallback(Function0 action) {
        TickSchedulerUtils.waitUntil(TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::hasStatePrimary), DurationKt.toDuration(1, DurationUnit.SECONDS), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetChecked), ((kotlin.jvm.functions.Function0) () -> DwarvenCommissionsMacroFeature.resolveActionCallbackPrimary(action)));
    }

    Number getTitaniumCountRadius() {
        return (Number) titaniumCountRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public static final boolean isState() {
        return !INSTANCE.getRoutesMode() || !INSTANCE.getUseGlobalEmissary();
    }

    public static final Unit resolveDwarvencommissionsDrill(Function0 action) {
        if (primaryIndex != null) {
            HotbarSlotStack.INSTANCE.processCount(primaryIndex, "dwarvencommissions-drill", action);
        } else {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    boolean hasState() {
        if (this.getAutoHotmUpgrader() && (goblinTarget != null ? goblinTarget.getCurrentTarget() : null) == null && !BlockMiningController.INSTANCE.isRunning() && !BlockMiningController.INSTANCE.isReadyPrimary() && !PickaxeAbilityManager.INSTANCE.isStateSecondary() && MinecraftAccessor.getInstance().gui.screen() == null && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), this.getHotmMinUpgrades().intValue())) {
            this.updateState(DwarvenCommissionsMacroFeature.Mode.UpgradeHotm);
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            InputController.INSTANCE.releaseAllInputs();
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetNormalized));
            return true;
        } else {
            return false;
        }
    }

    public static final boolean isHiddenUnlessRoutesGlobalEmissary() {
        return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary();
    }

    public static final boolean isHiddenInRoutesMode() {
        return !INSTANCE.getRoutesMode();
    }

    boolean getUsePickaxeAbility() {
        return (Boolean) usePickaxeAbilitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[27]);
    }

    List resolveItems(List list) {
        return DwarvenCommissionsMacroTasks.resolveItems(this, list);
    }

    void processTargetPrimary() {
        this.clearRuntimeState();
        HotbarSlotStack.INSTANCE.processCount(this.getWeaponSlot().intValue() - 1, "dwarvencommissions-weapon");
        alternateCount = -1;
        this.updateState(DwarvenCommissionsMacroFeature.Mode.Start);
        MithrilGourmandHandler.INSTANCE.executeNativeUnit(Unit.INSTANCE, new MithrilGourmandHandler.Settings(nestedState, count, alternateNestedState, this.getTravelConfig(), this.getUsePickaxeAbility() ? new MithrilGourmandHandler.Ability(this.getBlueCheeseSwap(), this.getMinPickobulusBlocks().intValue(), 0.0, 4, null) : null, this.getAutoRefuel() ? new MithrilGourmandHandler.Refuel(this.getFuelThreshold().intValue(), invokeWithDefaults(this, null, 1, null)) : null, ((kotlin.jvm.functions.Function1) (_a0) -> DwarvenCommissionsMacroFeature.resolveItems((DwarvenCommissionsMacroFeature) (this), ((java.lang.String) _a0)))));
    }

    boolean getSneak() {
        return (Boolean) sneakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public static AutoDrillRefuelTask.Settings invokeWithDefaults(DwarvenCommissionsMacroFeature dwarvenCommissionsMacroFeature, Runnable task, int idx, Object obj) {
        if ((idx & 1) != 0) {
            task = null;
        }
        return dwarvenCommissionsMacroFeature.createCompletionCallback(task);
    }

    Number getCombatRotationDurationMultiplier() {
        return (Number) combatRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
    }

    Number getFuelThreshold() {
        return (Number) fuelThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
    }

    String getText(String str) {
        return DwarvenCommissionsMacroTasks.getText(this, str);
    }

    public final MacroStatsTracker.NamedEntry getPrimaryNestedState() {
        return primaryNestedState;
    }

    boolean getPreselectNextTarget() {
        return (Boolean) preselectNextTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public static final boolean isHiddenUnlessOptimizeSpread() {
        return !INSTANCE.getOptimizeMiningSpread();
    }

    void processTargetSecondary() {
        if (goblinTarget != null) {
            MiningTargetController miningTargetController = goblinTarget;
            resolvedItems = miningTargetController.pollRespawnedBlocks(this.getMiningSpreadHeatmap(), ((kotlin.jvm.functions.Function0) () -> DwarvenCommissionsMacroFeature.resolveIterable(miningTargetController)));
        }
    }

    boolean getAutoRodSwap() {
        return (Boolean) autoRodSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    static final boolean matchesTargetEntity(LivingEntity livingEntity) {
        return boundingBox.contains(livingEntity.position()) && (double) livingEntity.getHealth() > 1.0;
    }

    public static final boolean isEntry(Entry entry) {
        LivingEntity key = (LivingEntity) entry.getKey();
        CooldownTimer value = (CooldownTimer) entry.getValue();
        return !MobHeadTextureUtil.matchesEntityAlt(key) || CooldownTimer.hasElapsedWithDefaults(value, false, 1, null);
    }

    void processTargetAlternate() {
        DwarvenCommissionsMacroHelpers.processTargetAlternate(this);
    }

    public static final Unit resolveTarget() {
        InputController.INSTANCE.rightClick();
        if (primaryIndex != null) {
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(1, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveDwarvencommissionsPigeonSecondary));
            invokeWithDefaultsAlt(INSTANCE, null, 1, null);
        } else {
            INSTANCE.processActionCallback(((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveDwarvencommissionsPigeon));
        }
        return Unit.INSTANCE;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    public static final boolean isState(ConfigurableBlockSelector configurableBlockSelector, BlockState blockState) {
        return DwarvenCommissionsMacroTasks.isState(configurableBlockSelector, blockState);
    }

    boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final Unit resolveTargetPrimary() {
        if (INSTANCE.resolveTargetExtended() != DwarvenCommissionsMacroFeature.Mode.UpgradeHotm) {
            return Unit.INSTANCE;
        } else {
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetFallback));
            return Unit.INSTANCE;
        }
    }

    public static final void processTargetFallback() {
        INSTANCE.tickDwarvenCommissionState();
        INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.DoCommission);
    }

    public static final void setSelectedEmissaryName(String str) {
        selectedEmissaryName = str;
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        DwarvenCommissionsMacroTasks.resetTransientState(this);
    }

    void processTargetExtended() {
        DwarvenCommissionsMacroTasks.processTargetExtended(this);
    }

    boolean hasPendingCommissionTarget() {
        return DwarvenCommissionsMacroTasks.hasPendingCommissionTarget(this);
    }

    public static final void openTarget() {
        INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return primaryClientClass;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code llllllllIllIIIIIIIlIIllIIIIIIllIlllIlllIlIllllIllIllIIlIIIIllIlI}
    */
    @Override
    public native boolean isBusy();

    void processTargetEntity(LivingEntity livingEntity) {
        rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(livingEntity, 0.85, MinecraftAccessor.getPlayer().entityInteractionRange()), null, false, 6, null);
    }

    void resetState() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    public static final boolean hasStatePrimary() {
        return MinecraftAccessor.getInstance().gui.screen() != null;
    }

    public final float getFactor() {
        State state = primaryUiState;
        return ((Number) state.getValue()).floatValue();
    }

    public final String getText() {
        State state = uiState;
        return (String) state.getValue();
    }

    void processTargetInternal() {
        if (primaryTargetEntity == null || !primaryTargetEntity.isAlive() || Math.abs(primaryTargetEntity.getY() - MinecraftAccessor.getPlayer().getY()) > 2.5) {
            this.clearRuntimeState();
            if (!this.hasActiveMiningCommission()) {
                this.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
                return;
            }
        }
        FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(primaryTargetEntity), new FireVeilController.CombatSettings(gbERSb, new RotationSettings(this.getCombatRotationDurationMultiplier().doubleValue(), true, false, null, null, null, null, 124, null), ((Runnable) DwarvenCommissionsMacroFeature::processFailedTo)));
    }

    Number getMinerRotationDurationMultiplier() {
        return (Number) minerRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public static final boolean isHiddenInRoutesModeAlt() {
        return !INSTANCE.getRoutesMode();
    }

    int getGlobalEmissaryName() {
        return ((Number) globalEmissaryNameDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[34])).intValue();
    }

    boolean getAutoHotmUpgrader() {
        return (Boolean) autoHotmUpgraderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
    }

    public static final void setSecondaryEnabled(boolean flag) {
        secondaryEnabled = flag;
    }


    public static final boolean isBlockState(BlockState blockState) {
        return DwarvenCommissionsMacroTasks.isBlockState(blockState);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code IlllllIllIIIIIlllllIlIlllllIllIIllIlIlIllIIIlIllIIIlIIIIllIIIIlI}
    */
    final native void parseDwarvenCommissionList(List list);

    public static final Unit resolveBlockPos(BlockPos pos) {
        entryCache.put(pos, Unit.INSTANCE);
        return Unit.INSTANCE;
    }

    void processTargetDirect() {
        if (secondaryIndex != null) {
            this.processTargetFiltered();
        } else {
            this.processTargetNormalized();
        }
    }

    public static final boolean isEntryPrimary(Entry entry) {
        LivingEntity key = (LivingEntity) entry.getKey();
        Vec3 value = (Vec3) entry.getValue();
        return !MobHeadTextureUtil.matchesEntityAlt(key) || key.position().distanceTo(value) > 5.0;
    }

    boolean getMovement() {
        return (Boolean) movementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    boolean getAutoBuyFuel() {
        return (Boolean) autoBuyFuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
    }

    int getFuelType() {
        return ((Number) fuelTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25])).intValue();
    }

    Pair resolvePair(String str) {
        return DwarvenCommissionsMacroTasks.resolvePair(this, str);
    }

    public static final boolean isDwarvenCommissionsMacroFeature(DwarvenCommissionsMacroFeature dwarvenCommissionsMacroFeature, BlockPos pos, BlockState blockState) {
        return dwarvenCommissionsMacroFeature.isBlockPos(pos, blockState);
    }

    static final boolean matchesTransformCallback(Function1 callback, LivingEntity livingEntity) {
        return !entryMap.containsKey(livingEntity) && !primaryEntryMap.containsKey(livingEntity) && (Boolean) callback.invoke(livingEntity) && !Objects.equals(livingEntity.getItemBySlot(EquipmentSlot.CHEST).getItem(), Items.GOLDEN_CHESTPLATE);
    }

    void processCommissionComplete() {
        NebulaChatLogger.processTextInternal("Commission complete!");
        this.clearRuntimeState();
        cooldownTimer.reset();
        alternateCount = -1;
        int idx = primaryCount;
        if ((3 <= idx) && (idx < 5)) {
            HotbarSlotStack.INSTANCE.processCount(this.getWeaponSlot().intValue() - 1, "dwarvencommissions-weapon");
        }
        this.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
    }

    public static final Unit resolveTargetSecondary() {
        RouteExecutor.INSTANCE.stopTask();
        INSTANCE.resetState();
        return Unit.INSTANCE;
    }

    public static final boolean isHiddenInRoutesModeExtra() {
        return !INSTANCE.getRoutesMode();
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();

    public static final List resolveItems(DwarvenCommissionsMacroFeature dwarvenCommissionsMacroFeature, String str) {
        return dwarvenCommissionsMacroFeature.getItems(str);
    }



    void processFactor(float floatVal) {
        MutableState state = primaryUiState;
        Float amount = floatVal;
        state.setValue(amount);
    }

    public static final void processTargetCached() {
        INSTANCE.tickDwarvenCommissionState();
        INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.DoCommission);
    }

    @Override
    public void clearRuntimeState() {
        DwarvenCommissionsMacroTasks.clearRuntimeState(this);
    }

    void processTargetResolved() {
        DwarvenCommissionsMacroTasks.processTargetResolved(this);
    }

    public static final void logFailedTo() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to execute commission route");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    public static final Unit resolveTargetAlternate() {
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 126, null);
        INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
        return Unit.INSTANCE;
    }

    boolean getOneTapMode() {
        return (Boolean) oneTapModeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
    }

    void updateText(String str) {
        MutableState state = uiState;
        state.setValue(str);
    }

    public static final boolean isTransformCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    void processTargetChecked() {
        DwarvenCommissionsMacroTasks.processTargetChecked(this);
    }

    public static final void registerTargetEntity(LivingEntity livingEntity) {
        primaryEntryMap.put(livingEntity, livingEntity.position());
        INSTANCE.clearRuntimeState();
    }

    boolean isCommissionReadyForClaim() {
        return DwarvenCommissionsMacroTasks.isCommissionReadyForClaim(this);
    }

    void processTargetFiltered() {
        this.updateState(DwarvenCommissionsMacroFeature.Mode.Idle);
        if (MinecraftAccessor.getInstance().hitResult != null && MinecraftAccessor.getInstance().hitResult.getType() == Type.ENTITY) {
            RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(new Rotation(Rotation.COMPANION.getRotationSecondary().getYaw(), 88.0F), 2.0F), new AimSettings(false, ((Runnable) DwarvenCommissionsMacroFeature::openTarget), ((Runnable) DwarvenCommissionsMacroFeature::interactWithCommissionEmissary)), false, 4, null);
        } else {
            this.processActionCallbackPrimary(((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveDwarvencommissionsPigeonPrimary));
        }
    }

    void processTargetNormalized() {
        if (this.getRoutesMode() && !this.needsEmissaryNpcTravel()) {
            this.processTargetChecked();
        } else {
            this.processTargetBounded();
        }
    }

    public static final Unit resolveTargetFallback() {
        if (INSTANCE.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.UpgradeHotm) {
            INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
        }
        return Unit.INSTANCE;
    }

    boolean hasStateSecondary() {
        return DwarvenCommissionsMacroTasks.hasStateSecondary(this);
    }

    @Override
    public boolean shouldReturnBack() {
        return DwarvenCommissionsMacroTasks.shouldReturnBack(this);
    }

    public static final boolean isRoutesModeEnabled() {
        return INSTANCE.getRoutesMode();
    }

    List resolveItems() {
        Iterable areaNames = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
        Collection allWaypoints = new ArrayList();
        for (Object areaEntry : areaNames) {
            String areaName = (String) areaEntry;
            List areaWaypoints = INSTANCE.getItems(areaName);
            if (areaWaypoints == null) {
                return null;
            }
            CollectionsKt.addAll(allWaypoints, areaWaypoints);
        }
        return (List) allWaypoints;
    }

    public static final Unit resolveActionCallback(Function0 action) {
        InputController.INSTANCE.rightClick();
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(INSTANCE.getRodSwapDelay().intValue(), action);
        return Unit.INSTANCE;
    }

    public final MacroStatsTracker.NamedEntry getSecondaryNestedState() {
        return secondaryNestedState;
    }

    boolean getAutoDrillSwap() {
        return (Boolean) autoDrillSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleDwarvenCommissionsMacroSetting;
    }

    Number getRotationDistanceThreshold() {
        return (Number) rotationDistanceThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    boolean isParentScreen(Screen screen) {
        return screen instanceof ContainerScreen && Objects.equals(NebulaRuntime.parseTextSecondary(((ContainerScreen) screen).getTitle().getString()), "Commissions");
    }

    public static final Unit resolveDwarvencommissionsPigeon() {
        HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "dwarvencommissions-pigeon");
        return Unit.INSTANCE;
    }

    void processTargetBounded() {
        DwarvenCommissionsMacroTasks.processTargetBounded(this);
    }

    public static final void processTargetCompact() {
        alternateEnabled = true;
    }

    Number getReach() {
        return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public static final boolean isHiddenUnlessAutoRodSwap() {
        return !INSTANCE.getAutoRodSwap();
    }

    List resolveItemsPrimary(List list) {
        return this.getPickTitaniumSpot() && enabled ? this.resolveItems(list) : list;
    }

    boolean getAutoRefuel() {
        return (Boolean) autoRefuelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
    }

    public static final boolean isHiddenForTitaniumSpot() {
        return INSTANCE.getRoutesMode() || !INSTANCE.getPickTitaniumSpot();
    }

    public static final void processTargetEntityPrimary(LivingEntity livingEntity) {
        DwarvenCommissionsMacroTasks.processTargetEntityPrimary(livingEntity);
    }

    AutoDrillRefuelTask.Settings createCompletionCallback(Runnable task) {
        return new AutoDrillRefuelTask.Settings(this.getFuelType() == 0 ? "" : AutoDrillRefuelTask.INSTANCE.getLabelArray()[this.getFuelType() - 1], this.getAutoBuyFuel(), count, task);
    }

    public static final void processFailedTo() {
        NebulaChatLogger.processTextPrimary("Failed to pathfind to target!");
        INSTANCE.clearRuntimeState();
        INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
    }

    void updateState(DwarvenCommissionsMacroFeature.Mode mode) {
        MutableState state = secondaryUiState;
        state.setValue(mode);
    }

    public static final boolean isRoutesModeActive() {
        return INSTANCE.getRoutesMode();
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getClientClass();
    }

    boolean getUseGlobalEmissary() {
        return (Boolean) useGlobalEmissaryDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[33]);
    }

    DwarvenCommissionsMacroFeature.Mode resolveTargetExtended() {
        State state = secondaryUiState;
        return (DwarvenCommissionsMacroFeature.Mode) state.getValue();
    }


    public static final void interactWithCommissionEmissary() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if ((hitResult != null ? hitResult.getType() : null) != Type.ENTITY) {
            INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
        } else {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, true, null, null, null, null, null, null, 126, null);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetAlternate));
        }
    }

    List getItems(String str) {
        return DwarvenCommissionsMacroTasks.getItems(this, str);
    }

    boolean hasActiveMiningCommission() {
        return DwarvenCommissionsMacroTasks.hasActiveMiningCommission(this);
    }

    boolean getUseAotvAbility() {
        return (Boolean) useAotvAbilitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
    }

    boolean getKillGoblins() {
        return (Boolean) killGoblinsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    boolean getOptimizeMiningSpread() {
        return (Boolean) optimizeMiningSpreadSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    public static final Unit resolveDwarvencommissionsPigeonPrimary() {
        HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "dwarvencommissions-pigeon", ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTarget));
        return Unit.INSTANCE;
    }

    static final boolean isOptimizeSpreadEnabled() {
        return INSTANCE.getOptimizeMiningSpread();
    }

    boolean canRunCommissionCycle() {
        return DwarvenCommissionsMacroTasks.canRunCommissionCycle(this);
    }

    public static final void processTargetActive() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
        goblinTarget.clearTargets();
    }

    boolean getPacketMining() {
        return (Boolean) packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    void processTargetPending() {
        DwarvenCommissionsMacroTasks.processTargetPending(this);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    public WarpRoute getClientClass() {
        return clientClass;
    }

    public static final boolean isHiddenForGlobalEmissaryRoute() {
        return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary();
    }


    boolean getReachedMilestone() {
        return (Boolean) reachedMilestoneSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }






    boolean getMiningSpreadHeatmap() {
        return (Boolean) miningSpreadHeatmapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }





    public static final Unit resolveTargetInternal() {
        if (INSTANCE.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.UpgradeHotm) {
            fallbackEnabled = false;
            INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.Start);
        }
        return Unit.INSTANCE;
    }

    @Override
    public boolean isInCriticalAction() {
        return this.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.DoCommission;
    }

    @Override
    public List getFeatureSettings() {
        return alternateItems;
    }

    public static final boolean isHiddenUnlessPacketMining() {
        return !INSTANCE.getPacketMining();
    }

    public static final boolean isHiddenUnlessAutoHotm() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    static final boolean isTargetEntity(LivingEntity livingEntity) {
        return true;
    }

    void processTargetEntitySecondary(LivingEntity livingEntity) {
        targetEntity = livingEntity;
        jFXB = livingEntity != null ? CombatTargetExtensions.asCombatTarget(livingEntity) : null;
    }

    @Subscribe
    void onReceive(ChatEvent.Receive receive) {
        DwarvenCommissionsMacroTasks.onReceive(this, receive);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code llIIIIlIIIlIllIlllIIIlIIIllllIlIlIIllIllIIllIIIllIIlIIlIIIIlIIlI}
    */
    final native boolean matchDwarvenCommissionSlot(int idx, String str);

    List resolveItemsPrimary() {
        return DwarvenCommissionsMacroTasks.resolveItemsPrimary(this);
    }

    void processActionCallback(Function0 onLeftClick, Function0 onComplete) {
        this.updateState(DwarvenCommissionsMacroFeature.Mode.Idle);
        Function0 drillSwapCallback = () -> DwarvenCommissionsMacroFeature.resolveActionCallback(onLeftClick, onComplete);
        this.processActionCallbackPrimary(((kotlin.jvm.functions.Function0) () -> DwarvenCommissionsMacroFeature.resolveDwarvencommissionsDrill(drillSwapCallback)));
    }

    static final Unit resolveTargetDirect() {
        MiningStatsFetcher.INSTANCE.applyTask(((Runnable) DwarvenCommissionsMacroFeature::tryStartHotmUpgrade));
        return Unit.INSTANCE;
    }

    public static final boolean isHiddenUnlessAutoHotmAlt() {
        return !INSTANCE.getAutoHotmUpgrader();
    }

    public static final Unit resolveDwarvencommissionsPigeonSecondary() {
        HotbarSlotStack.INSTANCE.processCount(secondaryIndex, "dwarvencommissions-pigeon");
        HotbarSwapManager.INSTANCE.processCount(primaryIndex, true, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveDwarvencommissionsDrill));
        return Unit.INSTANCE;
    }

    public DwarvenCommissionsMacroFeature() {
        super("Dwarven Commissions Macro", DwarvenCommissionsModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "reachedMilestone", "getReachedMilestone()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoRodSwap", "getAutoRodSwap()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "rodSwapDelay", "getRodSwapDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoDrillSwap", "getAutoDrillSwap()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "pickTitaniumSpot", "getPickTitaniumSpot()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "titaniumCountRadius", "getTitaniumCountRadius()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "reach", "getReach()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "minerRotationDurationMultiplier", "getMinerRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "movement", "getMovement()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "sneak", "getSneak()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "packetMining", "getPacketMining()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "rotationDistanceThreshold", "getRotationDistanceThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "preselectNextTarget", "getPreselectNextTarget()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "optimizeMiningSpread", "getOptimizeMiningSpread()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "miningSpreadHeatmap", "getMiningSpreadHeatmap()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "selectClosestRotations", "getSelectClosestRotations()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "killGoblins", "getKillGoblins()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "oneTapMode", "getOneTapMode()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "combatRotationDurationMultiplier", "getCombatRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "useAotvAbility", "getUseAotvAbility()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoRefuel", "getAutoRefuel()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "fuelThreshold", "getFuelThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "fuelType", "getFuelType()I", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoBuyFuel", "getAutoBuyFuel()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "usePickaxeAbility", "getUsePickaxeAbility()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "blueCheeseSwap", "getBlueCheeseSwap()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "minPickobulusBlocks", "getMinPickobulusBlocks()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "autoHotmUpgrader", "getAutoHotmUpgrader()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "hotmMinUpgrades", "getHotmMinUpgrades()Ljava/lang/Number;", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "routesMode", "getRoutesMode()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "useGlobalEmissary", "getUseGlobalEmissary()Z", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "globalEmissaryName", "getGlobalEmissaryName()I", 0), new PropertyReference1Impl(DwarvenCommissionsMacroFeature.class, "globalEmissaryRoute", "getGlobalEmissaryRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Pair[] emissaryBlockPositions = new Pair[] { TuplesKt.to("King", new BlockPos(129, 195, 196)), TuplesKt.to("Emissary Ceanna", new BlockPos(42, 134, 22)), TuplesKt.to("Emissary Carlton", new BlockPos(-73, 152, -11)), TuplesKt.to("Emissary Wilson", new BlockPos(171, 149, 31)), TuplesKt.to("Emissary Lilith", new BlockPos(58, 197, -9)), TuplesKt.to("Emissary Fraiser", new BlockPos(-133, 173, -51)), TuplesKt.to("Emissary Eliza", new BlockPos(-38, 199, -132)) };
        lookupMap = MapsKt.mapOf(emissaryBlockPositions);
        Pair[] emissaryStandPositions = new Pair[] { TuplesKt.to("King", new BlockPos(129, 194, 194)), TuplesKt.to("Emissary Ceanna", new BlockPos(43, 134, 22)), TuplesKt.to("Emissary Carlton", new BlockPos(-74, 152, -11)), TuplesKt.to("Emissary Wilson", new BlockPos(170, 149, 32)), TuplesKt.to("Emissary Lilith", new BlockPos(58, 197, -10)), TuplesKt.to("Emissary Fraiser", new BlockPos(-132, 173, -51)), TuplesKt.to("Emissary Eliza", new BlockPos(-38, 199, -131)) };
        primaryLookupMap = MapsKt.mapOf(emissaryStandPositions);
        Regex[] commissionRegexes = new Regex[] { new Regex("([\\w\\s']+) Mithril"), new Regex("([\\w\\s']+) Titanium"), new Regex("Glacite Walker Slayer"), new Regex("Goblin Slayer"), new Regex("Treasure Hoarder Puncher"), new Regex("Mines Slayer"), new Regex("Mithril Miner"), new Regex("Titanium Miner"), new Regex("Goblin Raid"), new Regex("Goblin Raid Slayer"), new Regex("Golden Goblin Slayer"), new Regex("Raffle"), new Regex("Lucky Raffle"), new Regex("Star Sentry Puncher"), new Regex("2x Mithril Powder Collector"), new Regex("First Event") };
        items = CollectionsKt.listOf(commissionRegexes);
        BlockPos[] defaultSpotAnchors = new BlockPos[] { new BlockPos(0, 127, 160), new BlockPos(-80, 138, 151), new BlockPos(-110, 205, -56) };
        primaryItems = CollectionsKt.listOf(defaultSpotAnchors);
        String[] miningToolKeywords = new String[] { "Drill", "Pickaxe", "Pickonimbus", "Bingonimbus", "Gemstone Gauntlet" };
        secondaryItems = CollectionsKt.listOf(miningToolKeywords);
        String[] fuelTypeOptions = new String[] { "Automatic", "Volta", "Oil Barrel", "Goblin Egg", "Biofuel" };
        fuelTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoRefuelCategory, 0, "Fuel Type", null, fuelTypeOptions, null, null, 52, null);
        Iterable dwarvenAreaKeys = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
        Map customAreaSpots = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(dwarvenAreaKeys, 10)), 16));
        for (Object areaKey : dwarvenAreaKeys) {
            String areaName = (String) areaKey;
            ToggleSetting toggleSetting = SettingCategory.invokeWithDefaults(customSpotsCategory, false, "Custom " + areaName + " Spots", "Mine at your own spots instead of the built-in ones", ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isRoutesModeEnabled), null, 16, null);
            Pair spotSettingPair = TuplesKt.to(toggleSetting, SettingCategory.invokeWithDefaults(customSpotsCategory, CollectionsKt.emptyList(), areaName + " Spots", "One spot per entry: X, Y, Z. Spots are tried in order, the next one is used when players are nearby.", 32, 48, ((kotlin.jvm.functions.Function0) () -> DwarvenCommissionsMacroFeature.isState(toggleSetting)), null, 64, null));
            customAreaSpots.put(areaKey, spotSettingPair);
        }
        secondaryLookupMap = customAreaSpots;
        settingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Routes", null, 2, null);
        routesModeDelegate = SettingCategory.invokeWithDefaults(settingCategory, false, "Use Routes Mode", null, null, null, 28, null);
        Map areaRouteSettings = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(dwarvenAreaKeys, 10)), 16));
        for (Object areaKey : dwarvenAreaKeys) {
            String areaName = (String) areaKey;
            RouteOptionSetting routeOptionSetting = SettingCategory.invokeWithDefaultsSecondary(settingCategory, null, areaName + " Area Route", "Use Multi Route for multiple spots", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenInRoutesModeExtra), null, 32, null);
            areaRouteSettings.put(areaKey, routeOptionSetting);
        }
        alternateLookupMap = areaRouteSettings;
        String[] slayerAreaNames = new String[] { "Glacite Walkers", "Goblins", "Treasure Hoarders" };
        List slayerAreaList = CollectionsKt.listOf(slayerAreaNames);
        List slayerAreaRouteList = new ArrayList(CollectionsKt.collectionSizeOrDefault(slayerAreaList, 10));
        for (Object areaEntry : slayerAreaList) {
            String slayerArea = (String) areaEntry;
            slayerAreaRouteList.add(SettingCategory.invokeWithDefaultsSecondary(settingCategory, null, slayerArea + " Area Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenInRoutesModeAlt), null, 36, null));
        }
        fallbackItems = slayerAreaRouteList;
        useGlobalEmissaryDelegate = SettingCategory.invokeWithDefaults(settingCategory, false, "Use Global Emissary Route", null, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenInRoutesMode), null, 20, null);
        Collection emissaryNames = lookupMap.keySet();
        globalEmissaryNameDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Global Emissary Name", null, (String[]) emissaryNames.toArray(new String[0]), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenWhenRoutesAndGlobalEmissary), null, 36, null);
        globalEmissaryRouteDelegate = SettingCategory.invokeWithDefaultsSecondary(settingCategory, null, "Global Emissary Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isState), null, 36, null);
        Map areaEmissaryRoutes = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(dwarvenAreaKeys, 10)), 16));
        for (Object areaKey : dwarvenAreaKeys) {
            String areaName = (String) areaKey;
            Pair emissaryPair = TuplesKt.to(SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, areaName + " Area Emissary Name", null, (String[]) emissaryNames.toArray(new String[0]), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenForGlobalEmissaryRoute), null, 36, null), SettingCategory.invokeWithDefaultsSecondary(settingCategory, null, areaName + " Area Emissary Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessRoutesGlobalEmissary), null, 36, null));
            areaEmissaryRoutes.put(areaKey, emissaryPair);
        }
        fallbackLookupMap = areaEmissaryRoutes;
        List slayerEmissaryRoutes = new ArrayList(CollectionsKt.collectionSizeOrDefault(slayerAreaList, 10));
        for (Object areaEntry : slayerAreaList) {
            String slayerArea = (String) areaEntry;
            slayerEmissaryRoutes.add(TuplesKt.to(SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, slayerArea + " Area Emissary Name", null, (String[]) emissaryNames.toArray(new String[0]), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessRoutesEmissaryFinal), null, 36, null), SettingCategory.invokeWithDefaultsSecondary(settingCategory, null, slayerArea + " Area Emissary Route", null, Reflection.getOrCreateKotlinClass(NamedSettingOption.class), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::isHiddenUnlessRoutesEmissaryNext), null, 36, null)));
        }
        extendedItems = slayerEmissaryRoutes;
        clientClass = new WarpRoute("Dwarven Commissions Return Back", "forge", SkyBlockProfileTracker.Stage.DWARVEN_MINES, CollectionsKt.emptyList());
        primaryClientClass = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.DWARVEN_MINES);
        primaryNestedState = INSTANCE.getSessionStats().getText("Commissions");
        secondaryNestedState = INSTANCE.getSessionStats().getText("HOTM XP");
        uiState = ComposeStateUtils.mutableStateOf("");
        primaryUiState = ComposeStateUtils.mutableStateOf(0.0F);
        secondaryUiState = ComposeStateUtils.mutableStateOf(DwarvenCommissionsMacroFeature.Mode.Start);
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
        primaryCount = -1;
        currentMiningArea = "";
        internalItems = CollectionsKt.emptyList();
        alternateCount = -1;
        secondaryClientClass = new VeinClaimCache(((kotlin.jvm.functions.Function1) blockState -> DwarvenCommissionsMacroFeature.isBlockState((BlockState) blockState)));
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

    public static final int getExtendedCount() {
        return extendedCount;
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfbc5a0}
     * JNI Export: {@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa}
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     */
    private static native void $obliqa();

    void processBlockPos(BlockPos pos) {
        int idx = primaryCount;
        if (!(2 <= idx) || (idx >= 6)) {
            VeinContestTracker.VeinClaim earliestClaimNearBlockDefault = VeinClaimCache.getEarliestClaimNearBlockDefault(secondaryClientClass, pos, 0.0, 2, null);
            if (earliestClaimNearBlockDefault != null) {
                VeinContestTracker.VeinClaim veinClaim = earliestClaimNearBlockDefault;
                NebulaChatLogger.processTextPrimary(this.getMacroName(), veinClaim.getPlayerName() + " is mining at this spot, going to a different one...");
                alternateCount++;
            }
        }
    }

    void processTargetCurrent() {
        if (this.isParentScreen(MinecraftAccessor.getInstance().gui.screen())) {
            MinecraftAccessor.getPlayer().closeContainer();
        } else {
            if (!this.getRoutesMode()) {
                this.processTargetPrevious();
            } else {
                this.processTarget();
            }
        }
    }

    public static final boolean isHiddenUnlessRoutesEmissaryNext() {
        return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary();
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    boolean getSelectClosestRotations() {
        return (Boolean) selectClosestRotationsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    boolean shouldSwitchToGoblinWeapon() {
        if (this.getKillGoblins() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == count) {
            return itBelongsToAnotherPlayer.hasGoblinTarget(goblinTarget, this.getMovement(), this.getSneak(), this.getMinerRotationDurationMultiplier().doubleValue());
        } else {
            itBelongsToAnotherPlayer.processTarget();
            return false;
        }
    }

    public static final void logFailedToPrimary() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to route to " + selectedEmissaryName);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    public static final Unit resolveTargetCached() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        INSTANCE.resetState();
        return Unit.INSTANCE;
    }

    public static final void tryStartHotmUpgrade() {
        if (INSTANCE.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), INSTANCE.getHotmMinUpgrades().intValue())) {
            INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.UpgradeHotm);
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetInternal));
        } else {
            fallbackEnabled = false;
            INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.Start);
        }
    }

    public static final Unit resolveTargetResolved() {
        selectedEmissaryName = null;
        clientInterface = null;
        alternateEnabled = false;
        return Unit.INSTANCE;
    }

    boolean getPickTitaniumSpot() {
        return (Boolean) pickTitaniumSpotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final boolean isHiddenUnlessPickaxeAbility() {
        return !INSTANCE.getUsePickaxeAbility();
    }

    public static final Unit resolveTargetChecked() {
        INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.OpenCommissions);
        return Unit.INSTANCE;
    }

    Number getRodSwapDelay() {
        return (Number) rodSwapDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final Unit findFailedTo(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to pathfind to " + selectedEmissaryName);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final boolean isHiddenUnlessRoutesEmissaryFinal() {
        return !INSTANCE.getRoutesMode() || INSTANCE.getUseGlobalEmissary();
    }

    Integer resolveIndex(BlockPos pos) {
        return DwarvenCommissionsMacroTasks.resolveIndex(this, pos);
    }

    boolean needsEmissaryNpcTravel() {
        if (!this.getUseGlobalEmissary()) {
            int idx = primaryCount;
            if ((!(2 <= idx) || (idx >= 6)) && currentMiningArea.length() == 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code lIIlIIlllllIIIllIIlIIIlIlIIIllIllllllIlIllIIlllIIIIIllIIIlIlIIll}
    */
    final native void tickDwarvenCommissionState();

    public static final String getPrimaryFlowSentinel() {
        return selectedEmissaryName;
    }

    String resolveMithril(int idx, String str) {
        return DwarvenCommissionsMacroTasks.resolveMithril(this, idx, str);
    }

    public static final boolean isHiddenWhenRoutesAndGlobalEmissary() {
        return !INSTANCE.getRoutesMode() || !INSTANCE.getUseGlobalEmissary();
    }

    Number getHotmMinUpgrades() {
        return (Number) hotmMinUpgradesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
    }

    Number getWeaponSlot() {
        return (Number) weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public static final boolean isHiddenUnlessPickaxeAbilityAlt() {
        return !INSTANCE.getUsePickaxeAbility();
    }

    void processActionCallbackPrimary(Function0 action) {
        if (index != null) {
            int idx = index;
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) () -> DwarvenCommissionsMacroFeature.resolveActionCallback(action)), 2, null);
        } else {
            action.invoke();
        }
    }

    void processTargetPrevious() {
        DwarvenCommissionsMacroHelpers.processTargetPrevious(this);
    }

    void processTargetInitial() {
        DwarvenCommissionsMacroTasks.processTargetInitial(this);
    }

    public static final Iterable resolveIterable(MiningTargetController miningTargetController) {
        return DwarvenCommissionsMacroTasks.resolveIterable(miningTargetController);
    }

    public static final Unit resolveTargetFiltered() {
        selectedEmissaryName = null;
        alternateEnabled = false;
        return Unit.INSTANCE;
    }

    @Subscribe
    void onRender3DEvent(Render3DEvent render3DEvent) {
        DwarvenCommissionsMacroTasks.onRender3DEvent(this, render3DEvent);
    }

    NamedSettingOption getGlobalEmissaryRoute() {
        return (NamedSettingOption) globalEmissaryRouteDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[35]);
    }

    BlockPos resolveBlockPosAlt(String str) {
        MatchResult match = MATCH_PATTERN.matchEntire(str);
        if (match != null) {
            Destructured destructured = match.getDestructured();
            if (destructured != null) {
                List groupValues = destructured.getMatch().getGroupValues();
                String xText = (String) groupValues.get(1);
                String yText = (String) groupValues.get(2);
                String zText = (String) groupValues.get(3);
                return new BlockPos(Integer.parseInt(xText), Integer.parseInt(yText), Integer.parseInt(zText));
            }
        }
        return null;
    }

    boolean getRoutesMode() {
        return (Boolean) routesModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
    }

    void processTargetFinal() {
        DwarvenCommissionsMacroTasks.processTargetFinal(this);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbc5a0} ({@code Java_zip_nebula_client_lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIIIlllIIllIIIlllllllIIIIIIlllIllIlIIIllIlIlIIlllIIIIlIII}
     * @jniSymbol {@code IlIllllIlIlllIllllllIlIlIIlIllIlllIllIlIlllIllIIIlIlIIlllIlIIIII}
    */
    final native void resetDwarvenCommissionState();

    Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final void processTargetTarget() {
        alternateEnabled = true;
    }

    void processTargetSource() {
        if (this.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) hotmPlannerSetting.getValue()).getHotmPlan(), this.getHotmMinUpgrades().intValue())) {
            this.updateState(DwarvenCommissionsMacroFeature.Mode.UpgradeHotm);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) DwarvenCommissionsMacroFeature::resolveTargetPrimary));
        } else {
            this.updateState(DwarvenCommissionsMacroFeature.Mode.GoToCommission);
        }
    }

    boolean isBlockPos(BlockPos pos, BlockState blockState) {
        if (entryCache.getIfPresent(pos) == null) {
            double value = (double) pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
            if (((-4.0 <= value) && (value <= 3.0)) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, this.getReach().doubleValue(), null, false, false, false, false, false, false, false, null, 2044, null) != null && (!this.getMovement() || MiningBlockScorer.isBlockReachableCached(pos, this.getReach().doubleValue(), primaryEntryCache))) {
                return true;
            }
        }
        return false;
    }

    boolean isStateRemote() {
        return DwarvenCommissionsMacroTasks.isStateRemote(this);
    }

    public static final Unit resolveTargetNormalized() {
        if (INSTANCE.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.UpgradeHotm) {
            INSTANCE.updateState(DwarvenCommissionsMacroFeature.Mode.DoCommission);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveActionCallbackPrimary(Function0 action) {
        return DwarvenCommissionsMacroTasks.resolveActionCallbackPrimary(action);
    }

    public static final Unit resolveActionCallback(Function0 onLeftClick, Function0 onComplete) {
        InputController.INSTANCE.leftClick();
        onLeftClick.invoke();
        INSTANCE.processActionCallback(onComplete);
        return Unit.INSTANCE;
    }

    public static final boolean isHudShown() {
        return INSTANCE.getShowHud();
    }

    static final int resolveCount() {
        return MiningStatsFetcher.INSTANCE.getCountSecondary();
    }

    static final boolean isTargetEntityPrimary(LivingEntity livingEntity) {
        return !(livingEntity.position().x < -154.0) || !(livingEntity.position().z > 152.0) || !(livingEntity.position().y < 143.0);
    }

    public static void invokeWithDefaultsAlt(DwarvenCommissionsMacroFeature dwarvenCommissionsMacroFeature, Function0 action, int idx, Object obj) {
        if ((idx & 1) != 0) {
            action = null;
        }
        dwarvenCommissionsMacroFeature.processActionCallback(action);
    }

    public static final boolean isState(ToggleSetting toggleSetting) {
        return INSTANCE.getRoutesMode() || !(Boolean) toggleSetting.getValue();
    }

    public final String getTextPrimary() {
        return DwarvenCommissionsMacroTasks.getTextPrimary(this);
    }

    public static final boolean isTransformCallbackPrimary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final Unit resolveTargetBounded() {
        if (INSTANCE.resolveTargetExtended() == DwarvenCommissionsMacroFeature.Mode.DoCommission && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null) && INSTANCE.isStateRemote()) {
            INSTANCE.processCommissionComplete();
            return Unit.INSTANCE;
        } else {
            return Unit.INSTANCE;
        }
    }


    @Subscribe
    void onStart(ClientTickEvent.Start start) {
        DwarvenCommissionsMacroHelpers.onStart(this, start);
    }

    static final boolean isEnabled() {
        return enabled;
    }

    boolean getBlueCheeseSwap() {
        return (Boolean) blueCheeseSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
    }

    public static final void logSettingState(DwarvenCommissionsMacroFeature.Mode mode) {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Setting state back to " + mode);
        INSTANCE.updateState(mode);
    }

    Number getMinPickobulusBlocks() {
        return (Number) minPickobulusBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[29]);
    }

    public static final void registerFailedTo(LivingEntity livingEntity) {
        NebulaChatLogger.processTextPrimary("Failed to pathfind to target!");
        primaryEntryMap.put(livingEntity, livingEntity.position());
        INSTANCE.clearRuntimeState();
    }


    public static enum Mode {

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
            Integer firstCount = (Integer) this.lookupMap.get((BlockPos) first);
            int firstPriority = firstCount != null ? (firstCount > 0 ? -firstCount : 1) : 0;
            Integer secondCount = (Integer) this.lookupMap.get((BlockPos) second);
            int secondPriority = secondCount != null ? (secondCount > 0 ? -secondCount : 1) : 0;
            return ComparisonsKt.compareValues(firstPriority, secondPriority);
        }



        static {
        }
    }

   public final static class HudComposable {
      public static final DwarvenCommissionsMacroFeature.HudComposable INSTANCE = new DwarvenCommissionsMacroFeature.HudComposable();
      public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(11587555, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DwarvenCommissionsMacroFeature.HudComposable.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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
