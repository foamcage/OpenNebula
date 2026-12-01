package zip.nebula.client.feature.fishing;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.ChatEvents.ReceiveMessageEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.module.skills.FishingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.mechanics.FishingCastSimulator;
import zip.nebula.client.feature.fishing.mechanics.FishingSpotFinder;
import zip.nebula.client.feature.fishing.mechanics.WaterSubmergeRecoveryTask;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.fishing.tasks.FishingMacroHudOverlay;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
public final class FishingMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final FishingMacroFeature INSTANCE = new FishingMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final SettingCategory pondScanningCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Pond Scanning", null, 2, null);

    public static final SettingCategory returnBackCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Return Back", null, 2, null);

    public static final SettingCategory barnFishingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Barn Fishing", null, 2, null);

    public static final SettingCategory trophyFishingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Trophy Fishing", null, 2, null);

    public static final SettingCategory wormFishingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Worm Fishing", null, 2, null);

    public static final SettingCategory stridersurferFishingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Stridersurfer Fishing", null, 2, null);

    public static final SettingCategory combatCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Combat", null, 2, null);

    public static final SettingCategory combatConditionsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Combat Conditions", null, 2, null);

    public static final SettingCategory movementConditionsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Movement Conditions", null, 2, null);

    public static final SettingCategory setupSwapperCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Setup Swapper", null, 2, null);

    public static final SettingCategory notificationsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Notifications", null, 2, null);

    public static final SettingCategory autoBaitCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Bait", null, 2, null);

    public static final SettingCategory autoRainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Rain", null, 2, null);

    public static final SettingCategory autoEaterCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Eater", null, 2, null);

    public static final SettingCategory heatManagementCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Heat Management", null, 2, null);

    public static final SettingCategory visualsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Visuals", null, 2, null);

    public static final SettingCategory miscCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Misc", null, 2, null);

    public static final KeybindSetting toggleFishingMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Fishing Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> FishingMacroFeature.onToggleKeybindPressed(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final DropdownSetting fishingTypeDelegate;

    public static final ToggleSetting sneakWhileFishingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Sneak While Fishing", null, null, null, 28, null);

    public static final ToggleSetting swimUpForAirSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Swim Up For Air", "Swims to a clear surface when one oxygen bubble remains", null, null, 24, null);

    public static final ToggleSetting teleportOutOfPoolSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Teleport Out Of Pool", "Uses an AOTV/AOTE to escape a lava pool toward the current target", null, null, 24, null);

    public static final ToggleSetting useBlackHoleSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Use Black Hole", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroSixth), null, 20, null);

    public static final SliderSetting useAxeOnMobsBelowHpSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 100000.0, "Use Axe On Mobs Below HP", null, 1000.0, 1000000.0, -3, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroMu), null, 324, null);

    public static final StringListSetting excludedBlackHoleMobsSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.emptyList(), "Excluded Black Hole Mobs", "Exact mob names that should not be hunted with Black Hole", 0, 0, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroKappa), null, 88, null);

    public static final DropdownSetting hotspotChangerTargetDelegate;

    public static final DropdownSetting hotspotChangerPositionDelegate;

    public static final RangeSliderSetting hotspotChangeDelaySetting = FeatureBase.minMaxSettingWithDefaults(INSTANCE, 0.0, 0.0, "Hotspot Change Delay", "Seconds to wait before moving on once the current hotspot or wormhole is gone.", 0.0, 30.0, 1, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroOmicron), null, 256, null);

    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);

    public static final ToggleSetting catchGoldenFishSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Catch Golden Fish", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroTenth), null, 20, null);

    public static final SliderSetting goldenFishPredictionDistanceSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.8, "Golden Fish Prediction Distance", "Distance between the predicted Golden Fish position and the hook", 0.0, 2.0, 1, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroHelper), null, 320, null);

    public static final ToggleSetting trashRemovalSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Trash Removal", "Requires locations added via /nebula fishing addtrash", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroZeta), null, 16, null);

    public static final StringListSetting customTrashItemsSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.listOf("Cobblestone"), "Custom Trash Items", "Item display names to consider as trash", 0, 0, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroFirst), null, 88, null);

    public static final StringListSetting dropTrashEnchantedBooksDelegate;

    public static final ToggleSetting trophyJumpOnReelSetting = SettingCategory.invokeWithDefaults(trophyFishingCategory, false, "Jump On Reel", "Reels in and jumps immediately after catching a trophy fish (useful for catching Leap Frogs)", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroNext), null, 16, null);

    public static final RouteOptionSetting configuredReturnBackRouteSetting = SettingCategory.invokeWithDefaultsSecondary(returnBackCategory, null, "Custom Return Route", "Route to follow when returning back. Leave empty to warp to the island and travel to the fishing spot with the Travel Modes.", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), null, null, 48, null);

    public static final String SELECT_A_CUSTOM = "Select a Custom Return Route in the " + INSTANCE.getMacroName() + " settings.";

    public static final ActionSetting setBarnLandingPositionSetting = SettingCategory.invokeWithDefaultsAlt(barnFishingCategory, ((kotlin.jvm.functions.Function0) FishingMacroFeature::recordBarnLandingPosition), "Set Barn Landing Position", "Sets the position where the macro lands before attacking sea creatures", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroFast), null, 40, null);

    public static final DropdownSetting barnFishingAttackConditionsDelegate;

    public static final SliderSetting barnFishingScThresholdSetting = SettingCategory.invokeWithDefaults(barnFishingCategory, 10.0, "SC Threshold", null, 2.0, 10.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroFull), null, 324, null);

    public static final SliderSetting notEnoughManaRetryDelayDelegate;

    public static final SliderSetting trophyMinimumWaitTimeDelegate;

    public static final DropdownSetting wormFishingAttackConditionsDelegate;

    public static final SliderSetting wormFishingScThresholdSetting = SettingCategory.invokeWithDefaults(wormFishingCategory, 10.0, "SC Threshold", null, 2.0, 10.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroFinal), null, 324, null);

    public static final DropdownSetting lootShareModeDelegate;

    public static final DropdownSetting stridersurferFishingAttackConditionsDelegate;

    public static final SliderSetting stridersurferFishingScThresholdSetting = SettingCategory.invokeWithDefaults(stridersurferFishingCategory, 10.0, "SC Threshold", null, 2.0, 10.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroActive), null, 324, null);

    public static final DropdownSetting weaponTypeDelegate;

    public static final SliderSetting forceFlayOnMobsHPAboveSetting = SettingCategory.invokeWithDefaults(combatCategory, 0.0, "Force Flay/Soul Whip On Mobs With Max HP Above", "Forces using Flaming Flay/Soul Whip against mobs with HP above this value (0 to disable)", 0.0, 4.0E7, -4, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::isFishingMacroSafe), null, 320, null);

    public static final SliderSetting switchFromFlayBelowHPSetting = SettingCategory.invokeWithDefaults(combatCategory, 0.0, "Switch From Flay/Soul Whip Below HP", "Switches to your weapon once a forced Flaming Flay/Soul Whip target drops below this HP", 0.0, 4.0E7, -4, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::isFishingMacroNow), null, 320, null);

    public static final SliderSetting weaponSlotSetting = SettingCategory.invokeWithDefaults(combatCategory, 2.0, "Weapon Slot", null, 1.0, 8.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::isFishingMacroDirect), null, 324, null);

    public static final SliderSetting attackDelaySetting = SettingCategory.invokeWithDefaults(combatCategory, 0.0, "Attack Delay", "Additional delay between a target spawning and combat (ms)", 0.0, 1000.0, 0, null, null, null, 448, null);

    public static final SliderSetting combatRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(combatCategory, 0.8, "Combat Rotation Duration Multiplier", "Default: 0.8", 0.5, 1.5, 1, null, null, null, 448, null);

    public static final ToggleSetting useRodForAttackingSetting = SettingCategory.invokeWithDefaults(combatCategory, true, "Use Rod For Attacking", "Attempts to one-tap the target with the fishing rod first", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroLambda), null, 16, null);

    public static final ToggleSetting attackSquidsSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "Attack Squids", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroBeta), null, 20, null);

    public static final ToggleSetting pullBlazesWithGrappleshotSetting = SettingCategory.invokeWithDefaults(combatCategory, true, "Pull Blazes With Grappleshot", "Pulls Blazes your weapon can't reach in with a Moody Grappleshot from the hotbar", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroOnce), null, 16, null);

    public static final ToggleSetting useEtherwarpForDodgingThunderSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "Use Etherwarp For Dodging Thunder", "Uses Etherwarp to dodge Thunder rings", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroGamma), null, 16, null);

    public static final String[] TEXT_ARRAY;

    public static final OrderableMultiSelectSetting forceAttackSeaCreaturesDelegate;

    public static final HealingSettings healingSettings = new HealingSettings(combatCategory, true, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroDirect));

    public static final ToggleSetting ignoreTargetsInLavaSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, true, "Ignore Targets In Lava", null, null, null, 28, null);

    public static final ToggleSetting dontAttackAfterReelingInSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, false, "Don't Attack After Reeling In", null, null, null, 28, null);

    public static final ToggleSetting dontAttackAfterTakingDamageSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, false, "Don't Attack After Taking Damage", null, null, null, 28, null);

    public static final SliderSetting dontAttackMobsWithLowerHPSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, 0.0, "Don't Attack Mobs With Lower HP", "Targets below this maximum HP are ignored (0 to disable)", 0.0, 1000000.0, -4, null, null, null, 448, null);

    public static final ToggleSetting waitForReeledInTargetToLandSetting = SettingCategory.invokeWithDefaults(movementConditionsCategory, true, "Wait for Reeled-In Target to Land", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroEta), null, 20, null);

    public static final SliderSetting dontMoveAfterReelingInForSetting = SettingCategory.invokeWithDefaults(movementConditionsCategory, 1.3, "Don't Move After Reeling In For", "Seconds to wait before moving after reeling in (0 to disable)", 0.0, 10.0, 2, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroInternal), null, 320, null);

    public static final ToggleSetting avoidMovementWhileTargetIsReachableSetting = SettingCategory.invokeWithDefaults(movementConditionsCategory, false, "Avoid Movement While Target Is Reachable (EXPERIMENTAL)", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroInitial), null, 20, null);

    public static final String[] ACTIVE_TEXT_ARRAY;

    public static final OrderableMultiSelectSetting loadoutSwapsDelegate;

    public static final SliderSetting wardrobeSlotFishingSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Slot To Switch Back", "0 disables all setup swapping", 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroFifth), null, 320, null);

    public static final SliderSetting wardrobeSlotThunderSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Thunder Spawn Slot", null, 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroPass), null, 324, null);

    public static final SliderSetting wardrobeSlotVanquisherSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Vanquisher Spawn Slot", null, 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroNow), null, 324, null);

    public static final SliderSetting wardrobeSlotLordJawbusSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Lord Jawbus Spawn Slot", null, 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroRelaxed), null, 324, null);

    public static final SliderSetting wardrobeSlotTitanoboaSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Titanoboa Spawn Slot", null, 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroDelta), null, 324, null);

    public static final SliderSetting wardrobeSlotWikiTikiSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Wiki Tiki Spawn Slot", null, 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroCached), null, 324, null);

    public static final SliderSetting wardrobeSlotReindrakeSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Reindrake Spawn Slot", null, 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroNinth), null, 324, null);

    public static final SliderSetting wardrobeSlotNessieSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Nessie Spawn Slot", null, 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacro), null, 324, null);

    public static final SliderSetting setupSlotWormAttackSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Worm Attack Slot", "Used once worm cap is reached", 0.0, 27.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::isFishingMacroFast), null, 320, null);

    public static final TextSetting petOnReelSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, "", "Pet To Equip Before Reel", "Exact pet name; leave empty to disable. Requires fishing timer to be visible above the hook to work properly.", 0, null, null, 56, null);

    public static final String[] CURRENT_TEXT_ARRAY;

    public static final OrderableMultiSelectSetting notifyOnSpawnDelegate;

    public static final ToggleSetting altTabOnNotificationSetting = SettingCategory.invokeWithDefaults(notificationsCategory, false, "Alt-Tab On Notification", "Automatically alt-tabs when a sea creature spawns (only if the game is not focused)", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroEarly), null, 16, null);

    public static final ToggleSetting autoBaitSetting = SettingCategory.invokeWithDefaults(autoBaitCategory, false, "Auto Buy Bait", "Requires Cookie Buff, 1M+ coins and a Bait Sack in your Sack of Sacks", null, null, 24, null);

    public static final BannerSetting excludeBaitFromAutoSellSetting = SettingCategory.invokeWithDefaultsEntry(autoBaitCategory, "Exclude Bait From Auto Sell", "Bought baits are stored in your Bait Sack, so Auto Sell's Bazaar Sacks option can sell them. Lock the selected bait from selling in the Bazaar menu to keep it from being sold.", BannerSetting.BannerLevel.WARNING, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroCustom), null, 40, null);

    public static String[] textArray;

    public static final DropdownSetting baitTypeDelegate;

    public static final ToggleSetting autoRainSetting = SettingCategory.invokeWithDefaults(autoRainCategory, false, "Auto Rain", "Automatically buys rain from Vanessa NPC", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroLocal), null, 16, null);

    public static final SliderSetting rainPurchaseAmountSetting = SettingCategory.invokeWithDefaults(autoRainCategory, 10.0, "Rain Purchase Amount", null, 4.0, 15.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroRho), null, 324, null);

    public static final ToggleSetting autoEaterSetting = SettingCategory.invokeWithDefaults(autoEaterCategory, false, "Auto Eater", "Automatically offers Frogcoins to the Lotus Eater while fishing at Lotus Atoll", null, null, 24, null);

    public static final ToggleSetting heatManagementSetting = SettingCategory.invokeWithDefaults(heatManagementCategory, false, "Enable Heat Management", "Drinks Water Bottles bought from the Alchemist when Heat gets high. Requires an Abiphone with the Alchemist contact", null, null, 24, null);

    public static final SliderSetting heatTriggerSetting = SettingCategory.invokeWithDefaults(heatManagementCategory, 80.0, "Heat Trigger", null, 50.0, 100.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroStep), null, 324, null);

    public static final SliderSetting heatBottleCountSetting = SettingCategory.invokeWithDefaults(heatManagementCategory, 3.0, "Bottle Count", null, 1.0, 5.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroLate), null, 324, null);

    public static final DropdownSetting pondSelectionDelegate;

    public static final SliderSetting pondEdgeThresholdSetting = SettingCategory.invokeWithDefaults(pondScanningCategory, 2.0, "Pond Edge Threshold", null, 0.0, 5.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroPending), null, 324, null);

    public static final SliderSetting maximumRotationDistanceAllowedSetting = SettingCategory.invokeWithDefaults(pondScanningCategory, 10.0, "Maximum Rotation Distance", "Maximum rotation distance allowed before rotating back to the pond", 5.0, 20.0, 0, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroSecondary), null, 320, null);

    public static final ToggleSetting randomizeAimSetting = SettingCategory.invokeWithDefaults(pondScanningCategory, true, "Randomize Aim", "Disabling this is not recommended unless necessary", null, null, 24, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List FISHING_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Fishing Stats", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroTheta), null, FishingMacroFeature.FishingHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final ToggleSetting highlightCurrentTargetSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight Current Target", null, null, null, 28, null);

    public static final ToggleSetting highlightAllTargetsSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight All Targets", null, null, null, 28, null);

    public static final ToggleSetting fishingRodPredictionSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Show Fishing Rod Prediction", null, null, null, 28, null);

    public static final ColorSetting fishingRodPredictionTracerColorSetting = SettingCategory.invokeWithDefaultsExtra(visualsCategory, new Color(13369497), "Rod Prediction Tracer Color", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroFallback), null, 20, null);

    public static final ColorSetting fishingRodPredictionHitColorSetting = SettingCategory.invokeWithDefaultsExtra(visualsCategory, new Color(13369446), "Rod Prediction Hit Color", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroAlt), null, 20, null);

    public static final ToggleSetting highlightHotspotRingsSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight Hotspot Rings", null, null, null, 28, null);

    public static final ToggleSetting highlightThunderRingsSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight Thunder Rings", null, null, null, 28, null);

    public static final BannerSetting itemUsageSetting = SettingCategory.invokeWithDefaultsEntry(miscCategory, "Item Usage", "You can put Totem of Corruption, Flare, Umberella, Power Orb and Black Hole in the hotbar and the macro will use them automatically based on your settings and the situation", null, null, null, null, 60, null);

    public static final ToggleSetting disablePowerOrbAfterReelingInSetting = SettingCategory.invokeWithDefaults(miscCategory, false, "Disable Power Orb After Reeling In", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroDetail), null, 20, null);

    public static final SliderSetting dontPutPowerOrbIfMobHasLowerHPSetting = SettingCategory.invokeWithDefaults(miscCategory, 100000.0, "Power Orb HP Threshold", "Does not use a Power Orb when the target's HP is below this value", 0.0, 1000000.0, -4, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroQuick), null, 320, null);

    public static final ToggleSetting disablePowerOrbOnBossSpawnSetting = SettingCategory.invokeWithDefaults(miscCategory, false, "Disable Power Orb On Boss Spawn", null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroSecond), null, 20, null);

    public static final SliderSetting antiStuckDelayDelegate;

    public static final ToggleSetting antiAfkSetting = SettingCategory.invokeWithDefaults(miscCategory, true, "Anti-AFK", "Disabling this is not recommended unless necessary", null, null, 24, null);

    public static final SliderSetting recastDelaySetting = SettingCategory.invokeWithDefaults(miscCategory, 150.0, "Recast Delay", "Delay before recasting the fishing rod (ms)", 0.0, 1000.0, 0, null, null, null, 448, null);

    public static final ActionSetting resetProfitCalculatorSetting = SettingCategory.invokeWithDefaultsAlt(miscCategory, ((kotlin.jvm.functions.Function0) FishingMacroFeature::updateProfit), "Reset Profit Calculator", null, null, null, null, 60, null);

    public static final ToggleSetting lavaWormFinderSetting = SettingCategory.invokeWithDefaults(miscCategory, false, "Lava Worm Spot Finder", "Scans Crystal Hollows for lava blocks and highlights them", ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroSeventh), null, 16, null);

    public static final ToggleSetting galateaEntityHiderSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Sawyer NPC and Booster Info at South Reaches", "Hides entities interrupting combat with Stridersurfer. Requires reentering the world to disable it.", null, null, 24, null);

    public static final SliderSetting fallDownPosXSetting = SettingCategory.invokeWithDefaults(miscCategory, 0.0, "Fall Down Pos X", null, -1000.0, 1000.0, 1, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroNu), null, 324, null);

    public static final SliderSetting fallDownPosYSetting = SettingCategory.invokeWithDefaults(miscCategory, 0.0, "Fall Down Pos Y", null, -1000.0, 1000.0, 1, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroPrimary), null, 324, null);

    public static final SliderSetting fallDownPosZSetting = SettingCategory.invokeWithDefaults(miscCategory, 0.0, "Fall Down Pos Z", null, -1000.0, 1000.0, 1, null, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroAgain), null, 324, null);

    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(FishingMacroFeature.MacroState.STARTING);

    public static BlockPos targetPos;

    public static BlockPos activeTargetPos;

    public static Rotation rotation;

    public static Vec3 targetPosition;

    public static Vec3 activeTargetPosition;

    public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static Instant currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static int counter;

    public static int activeCounter;

    public static boolean active;

    public static Set trackedSet = new LinkedHashSet();

    public static final MacroStatsTracker.NamedEntry seaCreaturesKilledStat = INSTANCE.getSessionStats().getText("Sea Creatures Killed");

    public static final MacroStatsTracker.NamedEntry trophiesCaughtStat = INSTANCE.getSessionStats().getText("Trophies Caught");

    public static boolean currentActive;

    public static boolean primaryActive;

    public static int currentCounter;

    public static Instant primaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static IdleLookHandle component;

    public static RotationHandle rotationHandle;

    public static Instant secondaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static SkyBlockProfileTracker.Stage conditionPredicate = SkyBlockProfileTracker.Stage.UNKNOWN;

    public static boolean secondaryActive;

    public static boolean cachedActive;

    public static boolean nextActive;

    public static final List ITEMS;

    public static int primaryCounter;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(750, DurationUnit.MILLISECONDS));

    public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

    public static final MutableState activeMutableState = ComposeStateUtils.mutableStateOf(0L);

    public static final MutableState currentMutableState = ComposeStateUtils.mutableStateOf(0L);

    public static final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(null, 1, null);

    public static final BowWeaponHandler activeComponent = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings(((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroXi), ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroCurrent)));

    public static final StraightLineWeaponHandler activeCombatHelper = new StraightLineWeaponHandler(new StraightLineWeaponHandler.StraightLineWeaponSettings(15.0, 0.0, true, false));

    public static final StrafeCombatStrategy strafeCombatStrategy = new StrafeCombatStrategy(null, 1, null);

    public static final MoodyGrappleshotController fishingGrappleshot = new MoodyGrappleshotController("fishing-grappleshot", 4.0, ((kotlin.jvm.functions.Function0) FishingMacroFeature::resolveFishingMacro));

    public static final Set TRACKED_SET;

    public final Number getFallDownPosX() {
        return (Number) fallDownPosXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[87]);
    }

    public final BlockPos getBlockPos() { return Intrinsics.areEqual(this.getFallDownPosX(), Double.valueOf(0.0)) && Intrinsics.areEqual(this.getFallDownPosY(), Double.valueOf(0.0)) && Intrinsics.areEqual(this.getFallDownPosZ(), Double.valueOf(0.0)) ? null : BlockPos.containing(this.getFallDownPosX().doubleValue(), this.getFallDownPosY().doubleValue(), this.getFallDownPosZ().doubleValue()); }
    public final Number getTrophyMinimumWaitTime() { return (Number) trophyMinimumWaitTimeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]); }
    public final boolean getAltTabOnNotification() {
        return (Boolean) altTabOnNotificationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[57]);
    }

    public static final Unit handleText(String str) { return FishingMacroHelpers.handleText(str); }
    public final boolean isActive() {
        return active;
    }

    public static final boolean shouldFishingMacro() { return FishingMacroHelpers.shouldFishingMacro(); }
    void updateFishingMacro() { FishingMacroTasks.updateFishingMacro(this); }
    public final void setWeaponType(int idx) { weaponTypeDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[27], Integer.valueOf(idx)); }
    public static final boolean shouldFishingMacroNow() { return FishingMacroHelpers.shouldFishingMacroNow(); }
    public final int getBaitType() {
        return ((Number) baitTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[59])).intValue();
    }

    public final boolean shouldFishingMacroSafe() { return this.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "South Reaches"); }
    public static final boolean shouldFishingMacroDirect() { return INSTANCE.hasRequiredRole(); }
    public static final boolean shouldFishingMacroFast() {
        return INSTANCE.getFishingType() != 1;
    }

    public static final void handleLivingEntity(LivingEntity livingEntity) { FishingMacroHelpers.handleLivingEntity(livingEntity); }
    public final Number getWormFishingScThreshold() {
        return (Number) wormFishingScThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
    }

    public final int getWormFishingAttackConditions() {
        return ((Number) wormFishingAttackConditionsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22])).intValue();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code IlllIlIllIlIlIlIIIIlIIllIIIlIllllIllIlIlIIIlIIIllIIlllIIlllIIllI}
    */
    final native void executeFishingMacroNative(PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket);

    public final void setFallDownPosY(Number number) { fallDownPosYSetting.setValueDelegate(this, DELEGATED_PROPERTIES[88], number); }
    public static final void handleClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) { FishingMacroTasks.handleClientboundLevelParticlesPacket(clientboundLevelParticlesPacket); }
    public final MinMaxValue getHotspotChangeDelay() {
        return (MinMaxValue) hotspotChangeDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public static final boolean shouldFishingMacroCached() { return FishingMacroHelpers.shouldFishingMacroCached(); }
    public final int getStridersurferFishingAttackConditions() {
        return ((Number) stridersurferFishingAttackConditionsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25])).intValue();
    }

    public final boolean isFishingMacro() { return FishingMacroTasks.isFishingMacro(this); }
    public final String getText() { return this.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) ? "Hotspot/Wormhole" : NebulaRuntime.resolveTextAlt(((FishingMacroFeature.FishingMode) FishingMacroFeature.FishingMode.getEntries().get(this.getFishingType())).name()); }
    public final boolean getAttackSquids() {
        return (Boolean) attackSquidsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
    }

    public static final boolean shouldFishingMacroActive() {
        return INSTANCE.getFishingType() != 4;
    }

    @Override
    public void onFullPause() { this.resetTransientState(); }
    public final void setFallDownPosZ(Number number) { fallDownPosZSetting.setValueDelegate(this, DELEGATED_PROPERTIES[89], number); }
    public final void setAutoBait(boolean flag) { autoBaitSetting.setValueDelegate(this, DELEGATED_PROPERTIES[58], Boolean.valueOf(flag)); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code lIlIIIlIIIlIlIIIIIIlIIlIllIIllIIlIllIIlIIlIIlIIIlllIlIllIlIIlIll}
    */
    @Override
    public native boolean onFailsafeResume();

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code lIIIlIlllIlllIIlIllIlIlllIIlllIIIIllIIIllIlIIlIIlllllIlIllIllIll}
    */
    @Override
    public native void resetTransientState();

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code llIIIlIlIIIllllllIIIIlIIIIIIIIIllllIIlIlIllIlIIIIIIIlIlllIIlllIl}
    */
    final native void executeFishingMacroNative(FishingHotspotPredictor.PredictionResult.Found found, PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket);

    @Override
    public AreaRequirement getOverlayHud() { return FishingMacroTasks.getOverlayHud(this); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code llllllllIllIIIIIIIlIIllIIIIIIllIlllIlllIlIllllIllIllIIlIIIIllIlI}
    */
    @Override
    public native boolean isBusy();

    public final void setCounter(int idx) {
        counter = idx;
    }

    public final Number getBarnFishingScThreshold() {
        return (Number) barnFishingScThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public static final boolean shouldFishingMacroNext() {
        return INSTANCE.getFishingType() != 2;
    }

    @Override
    public boolean onWarp() {
        return true;
    }

    public final boolean getHighlightHotspotRings() {
        return (Boolean) highlightHotspotRingsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[76]);
    }

    public static final void updateFishingMacroNow() { INSTANCE.setText("Pond aim failed, retrying"); }
    public final Number getGoldenFishPredictionDistance() {
        return (Number) goldenFishPredictionDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public final Number getWeaponSlot() {
        return (Number) weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
    }

    public static final boolean shouldFishingMacroFallback() {
        return !INSTANCE.getFishingRodPrediction();
    }

    public static final CharSequence formatCharSequence(String str) { return FishingMacroTasks.formatCharSequence(str); }
    public static final boolean shouldFishingMacroInternal() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public final int getHotspotChangerTarget() {
        return ((Number) hotspotChangerTargetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
    }

    public static final boolean isFishingMacroNow() {
        return INSTANCE.getWeaponType() == 4 || INSTANCE.getFishingType() == 4 || INSTANCE.getForceFlayOnMobsHPAbove().doubleValue() == 0.0;
    }

    @Subscribe
    void onRender3DEvent(Render3DEvent render3DEvent) { FishingMacroTasks.onRender3DEvent(this, render3DEvent); }
    public final Vec3 getTargetPosition() {
        return targetPosition;
    }

    public final String[] getTextArray() {
        return textArray;
    }

    public final Number getForceFlayOnMobsHPAbove() {
        return (Number) forceFlayOnMobsHPAboveSetting.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
    }

    public final boolean getUseBlackHole() {
        return (Boolean) useBlackHoleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final boolean shouldFishingMacroLocal() {
        return INSTANCE.getFishingType() != 0;
    }

    public final Number getWardrobeSlotWikiTiki() {
        return (Number) wardrobeSlotWikiTikiSetting.getValueDelegate(this, DELEGATED_PROPERTIES[51]);
    }

    public final int getBarnFishingAttackConditions() {
        return ((Number) barnFishingAttackConditionsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18])).intValue();
    }

    void updateFishingMacroSafe() { FishingMacroHelpers.updateFishingMacroSafe(this); }


    public static final void updateFishingMacroDirect() {
        if (INSTANCE.getMacroState() == FishingMacroFeature.MacroState.COME_BACK) { INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L); }
    }

    public final boolean getAvoidMovementWhileTargetIsReachable() {
        return (Boolean) avoidMovementWhileTargetIsReachableSetting.getValueDelegate(this, DELEGATED_PROPERTIES[44]);
    }

    public static final boolean shouldFishingMacroHelper() { return FishingMacroHelpers.shouldFishingMacroHelper(); }
    public final Number getWardrobeSlotFishing() {
        return (Number) wardrobeSlotFishingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[46]);
    }

    public final Number getWardrobeSlotNessie() {
        return (Number) wardrobeSlotNessieSetting.getValueDelegate(this, DELEGATED_PROPERTIES[53]);
    }

    public static final void updateFishingMacroFast() { FishingMacroHelpers.updateFishingMacroFast(); }
    void updateFishingMacroCached() { FishingMacroTasks.updateFishingMacroCached(this); }
    public final int getHotspotChangerPosition() {
        return ((Number) hotspotChangerPositionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue();
    }

    public final boolean getGalateaEntityHider() {
        return (Boolean) galateaEntityHiderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[86]);
    }

    public static final Unit handleTextNow(String str) { return FishingMacroHelpers.handleTextNow(str); }
    public static final boolean shouldFishingMacroStep() {
        return !INSTANCE.getHeatManagement();
    }

    public final int[] getForceAttackSeaCreatures() {
        return (int[]) forceAttackSeaCreaturesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[37]);
    }

    void updateFishingMacroActive() { FishingMacroTasks.updateFishingMacroActive(this); }
    public final Number getRainPurchaseAmount() {
        return (Number) rainPurchaseAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[61]);
    }

    public static void handleFishingMacroFeature(FishingMacroFeature fishingMacroFeature, FishingMacroFeature.MacroState macroState, Long longVal, int idx, Object obj) { FishingMacroHelpers.handleFishingMacroFeature(fishingMacroFeature, macroState, longVal, idx, obj); }
    public static final boolean shouldFishingMacroPass() { return FishingMacroHelpers.shouldFishingMacroPass(); }
    void handleFishingMacro(long longVal) {
        MutableState state = activeMutableState;
        Long val = longVal;
        state.setValue(val);
    }

    public final void setUseBlackHole(boolean flag) { useBlackHoleSetting.setValueDelegate(this, DELEGATED_PROPERTIES[4], Boolean.valueOf(flag)); }
    public final Number getAntiStuckDelay() { return (Number) antiStuckDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[81]); }
    public final void setFishingMacro(int idx) { trophiesCaughtStat.applyDistance((double) idx); }
    public final boolean getRandomizeAim() {
        return (Boolean) randomizeAimSetting.getValueDelegate(this, DELEGATED_PROPERTIES[69]);
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();


    public final boolean getHighlightCurrentTarget() {
        return (Boolean) highlightCurrentTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[71]);
    }


    @Override
    public String getNoReturnReason() {
        return SELECT_A_CUSTOM;
    }

    public final Number getFallDownPosZ() {
        return (Number) fallDownPosZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[89]);
    }

    public static final void updateFishingMacroNext() {
        if (INSTANCE.getMacroState() == FishingMacroFeature.MacroState.TAPPING_WITH_ROD) {
            handleFishingMacroFeature(INSTANCE, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
        }
    }

    public final Number getWardrobeSlotReindrake() {
        return (Number) wardrobeSlotReindrakeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[52]);
    }

    public static final boolean shouldFishingMacroDetail() {
        return INSTANCE.getFishingType() != 0;
    }

    public static final Unit recordBarnLandingPosition() {
        FishingTargetScanner.INSTANCE.processTarget();
        return Unit.INSTANCE;
    }

    public static final Unit updateProfit() { return FishingMacroHelpers.updateProfit(); }
    public static final boolean shouldFishingMacroCore() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public final boolean getFishingRodPrediction() {
        return (Boolean) fishingRodPredictionSetting.getValueDelegate(this, DELEGATED_PROPERTIES[73]);
    }

    public static final Unit onToggleKeybindPressed(boolean pressed) {
        if (pressed) { MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null); }
        return Unit.INSTANCE;
    }

    public final Rotation getRotation() {
        return rotation;
    }

    public final void setActiveTargetPos(BlockPos pos) {
        activeTargetPos = pos;
    }

    public static final Unit updateFishingMacroInternal() { return FishingMacroTasks.updateFishingMacroInternal(); }
    public final int getCounter() {
        return counter;
    }

    public final void setTargetPosition(Vec3 vec) {
        targetPosition = vec;
    }

    public final boolean isFishingMode(FishingMacroFeature.FishingMode fishingMode) { return this.getFishingType() == fishingMode.ordinal(); }

    static final Unit updateFishingMacroLocal() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        return Unit.INSTANCE;
    }

    boolean shouldFishingMacroMain() { return FishingMacroHelpers.shouldFishingMacroMain(this); }
    public static final boolean shouldFishingMacroPrimary() {
        return true;
    }

    public final void setRotation(Rotation targetRotation) {
        rotation = targetRotation;
    }

    public static final boolean shouldFishingMacroSecondary() {
        return INSTANCE.getPondSelection() != 0;
    }

    int[] getNotifyOnSpawn() {
        return (int[]) notifyOnSpawnDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[56]);
    }

    void updateFishingMacroHelper() { FishingMacroTasks.updateFishingMacroHelper(this); }
    public final boolean getTrophyJumpOnReel() {
        return (Boolean) trophyJumpOnReelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    @Override
    public boolean shouldReturnBack() { return this.getMacroState() == FishingMacroFeature.MacroState.AWAITING && !AutoBaitTask.INSTANCE.isRunning() && !AutoRainTask.INSTANCE.isRunning(); }

    @Override
    public boolean onDisconnect() {
        return true;
    }

    public static final boolean shouldFishingMacroAlt() {
        return !INSTANCE.getFishingRodPrediction();
    }

    public static final boolean shouldFishingMacroCustom() {
        return !INSTANCE.getAutoBait();
    }

    public static final void handleArrivedAt(boolean flag) { FishingMacroHelpers.handleArrivedAt(flag); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code llIIIIIlIlIllllIIIIIIIllIIIlllllIIlIlIIIlIIlIIIlIIllIIIlIIIlIlIl}
    */
    @Override
    public native void onReturned();

    public final void setFishingMacroAlt(long longVal) {
        cooldownTimer.setBaseDuration(DurationKt.toDuration(longVal, DurationUnit.MILLISECONDS));
        cooldownTimer.reset();
    }

    public static final Unit updateFishingMacroStep() {
        CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.FLAY, true);
        return Unit.INSTANCE;
    }

    void updateFishingMacroPass() { FishingMacroHelpers.updateFishingMacroPass(this); }
    public static final boolean shouldFishingMacroStrict() {
        int fishingType = INSTANCE.getFishingType();
        return (!(0 <= fishingType) || (fishingType >= 4)) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleFishingMacroSetting;
    }

    public static final boolean isFishingMacroSafe() {
        return INSTANCE.getWeaponType() == 4 || INSTANCE.getFishingType() == 4;
    }

    public final Number getWardrobeSlotTitanoboa() {
        return (Number) wardrobeSlotTitanoboaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[50]);
    }

    public final Number getFallDownPosY() {
        return (Number) fallDownPosYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[88]);
    }

    boolean canFishingMacro(int creatureCount, int requiredCount) { return FishingMacroTasks.canFishingMacro(this, creatureCount, requiredCount); }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    public final boolean getIgnoreTargetsInLava() {
        return (Boolean) ignoreTargetsInLavaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[38]);
    }

    @Subscribe
    void onSend(PacketEvent.Send send) { FishingMacroTasks.onSend(this, send); }
    public final Number getAttackDelay() {
        return (Number) attackDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
    }

    public static final boolean shouldFishingMacroRelaxed() { return FishingMacroHelpers.shouldFishingMacroRelaxed(); }
    public final void setPondSelection(int idx) { pondSelectionDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[66], Integer.valueOf(idx)); }
    public static final boolean shouldFishingMacroFull() {
        return INSTANCE.getFishingType() != 1;
    }

    public static final boolean isFishingMacroDirect() { return INSTANCE.getWeaponType() == 1 || INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER); }
    void updateFishingMacroDetail() { FishingMacroTasks.updateFishingMacroDetail(this); }
    public final int getFishingType() {
        return ((Number) fishingTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code lIllIlllIIIllIlIlIIlIllllIIIlllIllIIIIIllIIlllllllIllllIIlIIIIIl}
    */
    @Subscribe
    final native void onReceiveMessageEvent(ReceiveMessageEvent receiveMessageEvent);

    public final Number getPondEdgeThreshold() {
        return (Number) pondEdgeThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[67]);
    }

    static final CharSequence formatCharSequenceAlt(LivingEntity livingEntity) { return livingEntity.getId() + "@" + NebulaRuntime.resolveTextEntry(livingEntity.position()); }

    @Override
    public NamedSettingOption getTargetLocation() { return FishingMacroTasks.getTargetLocation(this); }
    public static final boolean shouldFishingMacroQuick() {
        return INSTANCE.getDisablePowerOrbAfterReelingIn() || INSTANCE.getFishingType() != 0;
    }

    public final boolean getWaitForReeledInTargetToLand() {
        return (Boolean) waitForReeledInTargetToLandSetting.getValueDelegate(this, DELEGATED_PROPERTIES[42]);
    }

    @Subscribe
    void onReceive(ChatEvent.Receive receive) { FishingMacroTasks.onReceive(this, receive); }
    public final boolean getSwimUpForAir() {
        return (Boolean) swimUpForAirSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }


    public final boolean getCatchGoldenFish() {
        return (Boolean) catchGoldenFishSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final Set getTrackedSet() {
        return trackedSet;
    }

    int[] getLoadoutSwaps() {
        return (int[]) loadoutSwapsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[45]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code IIIIIIllIlIlIIIllllllIIlIIlIllIIIIIlIlllllIIIlllllllllIIIllIIlll}
    */
    final native void executeFishingMacroNative();

    public final Number getWardrobeSlotThunder() {
        return (Number) wardrobeSlotThunderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[47]);
    }

    public final List getExcludedBlackHoleMobs() {
        return (List) excludedBlackHoleMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final boolean getUseEtherwarpForDodgingThunder() {
        return (Boolean) useEtherwarpForDodgingThunderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[36]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    public static final boolean shouldFishingMacroOnce() {
        int weaponType = INSTANCE.getWeaponType();
        return (!(0 <= weaponType) || (weaponType >= 2)) || INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER);
    }

    public final void setText(String str) { NebulaChatLogger.logText(this.getMacroName(), str); }
    public final Number getStridersurferFishingScThreshold() {
        return (Number) stridersurferFishingScThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
    }

    public final double getFishingMacro() { return trophiesCaughtStat.getDistancePrimary(); }
    void updateFishingMacroCore() {
        if (component != null) { component.stop(); }
        component = null;
    }

    @Subscribe
    void onStart(ClientTickEvent.Start start) { FishingMacroTasks.onStart(this, start); }
    public static final boolean shouldFishingMacroAgain() {
        return true;
    }

    public final String getTextNow() { return FishingMacroHelpers.getTextNow(this); }
    public static final void handleRotation(Rotation aimRotation, BlockPos targetPos) { FishingMacroHelpers.handleRotation(aimRotation, targetPos); }
    public final Color getFishingRodPredictionHitColor() {
        return (Color) fishingRodPredictionHitColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[75]);
    }

    public final boolean getDisablePowerOrbOnBossSpawn() {
        return (Boolean) disablePowerOrbOnBossSpawnSetting.getValueDelegate(this, DELEGATED_PROPERTIES[80]);
    }

    @Subscribe
    void onReceiveAlt(PacketEvent.Receive receive) { FishingMacroHelpers.onReceiveAlt(this, receive); }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    /** @jniSymbol {@code llIlIlIllIlIIlIllIlIIllllIIlIIlIIlIlllIlIIIIIIlllIllllIIlIlIIIlI} */
    @Subscribe(priority = 100)
    final native /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     */
    void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent playerDeathFailsafeEvent);


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code IIIIIIlllIIlIlIllIlllIlllIIIIIlIllIllIlIIIIllllIlIlIIIllllllIIII}
    */
    public final native void executeFishingMacroNativeAlt(FishingMacroFeature.MacroState macroState, Long longVal);








    public static final boolean shouldFishingMacroEarly() {
        int fishingType = INSTANCE.getFishingType();
        return (3 <= fishingType) && (fishingType < 5);
    }

    public final Number getSetupSlotWormAttack() {
        return (Number) setupSlotWormAttackSetting.getValueDelegate(this, DELEGATED_PROPERTIES[54]);
    }



    public final Number getHeatBottleCount() {
        return (Number) heatBottleCountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[65]);
    }

    @Override
    public boolean isInCriticalAction() {
        FishingMacroFeature.MacroState[] macroStates = new FishingMacroFeature.MacroState[] { FishingMacroFeature.MacroState.STARTING, FishingMacroFeature.MacroState.AWAITING, FishingMacroFeature.MacroState.WAITING_FOR_ENTITY, FishingMacroFeature.MacroState.TAPPING_WITH_ROD };
        return SetsKt.setOf(macroStates).contains(this.getMacroState()) && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.BACKWATER_BAYOU && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.LOTUS_ATOLL && !this.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && !AutoBaitTask.INSTANCE.isRunning() && !AutoLotusEaterTask.INSTANCE.isRunning() && !AutoRainTask.INSTANCE.isRunning() && !FishingTrashDropTask.INSTANCE.isRunning() && !PetSwapperTask.INSTANCE.isRunning() && !WaterSubmergeRecoveryTask.INSTANCE.isRunning();
    }

    @Override
    public List getFeatureSettings() {
        return FISHING_STATS;
    }

    NamedSettingOption getConfiguredReturnBackRoute() {
        return (NamedSettingOption) configuredReturnBackRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public static final boolean shouldFishingMacroLate() {
        return !INSTANCE.getHeatManagement();
    }

    public final boolean getTrashRemoval() {
        return (Boolean) trashRemovalSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public static final boolean shouldFishingMacroFinal() {
        return INSTANCE.getFishingType() != 3;
    }

    public static final boolean shouldFishingMacroInitial() { return INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM); }
    public final boolean getDisablePowerOrbAfterReelingIn() {
        return (Boolean) disablePowerOrbAfterReelingInSetting.getValueDelegate(this, DELEGATED_PROPERTIES[78]);
    }

    public static final boolean shouldFishingMacroPending() {
        return INSTANCE.getPondSelection() != 0;
    }

    public final Instant getCurrentLastTriggeredAt() {
        return currentLastTriggeredAt;
    }

    public final boolean getPullBlazesWithGrappleshot() {
        return (Boolean) pullBlazesWithGrappleshotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[35]);
    }

    public final boolean getDontAttackAfterReelingIn() {
        return (Boolean) dontAttackAfterReelingInSetting.getValueDelegate(this, DELEGATED_PROPERTIES[39]);
    }

    public final Number getNotEnoughManaRetryDelay() { return (Number) notEnoughManaRetryDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]); }
    public FishingMacroFeature() {
        super("Fishing Macro", FishingModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new MutablePropertyReference1Impl(FishingMacroFeature.class, "fishingType", "getFishingType()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "sneakWhileFishing", "getSneakWhileFishing()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "swimUpForAir", "getSwimUpForAir()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "teleportOutOfPool", "getTeleportOutOfPool()Z", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "useBlackHole", "getUseBlackHole()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "useAxeOnMobsBelowHp", "getUseAxeOnMobsBelowHp()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "excludedBlackHoleMobs", "getExcludedBlackHoleMobs()Ljava/util/List;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "hotspotChangerTarget", "getHotspotChangerTarget()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "hotspotChangerPosition", "getHotspotChangerPosition()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "hotspotChangeDelay", "getHotspotChangeDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "catchGoldenFish", "getCatchGoldenFish()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "goldenFishPredictionDistance", "getGoldenFishPredictionDistance()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "trashRemoval", "getTrashRemoval()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "customTrashItems", "getCustomTrashItems()Ljava/util/List;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dropTrashEnchantedBooks", "getDropTrashEnchantedBooks()Ljava/util/List;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "trophyJumpOnReel", "getTrophyJumpOnReel()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "configuredReturnBackRoute", "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "setFallDownPosition", "getSetFallDownPosition()Lkotlin/jvm/functions/Function0;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "barnFishingAttackConditions", "getBarnFishingAttackConditions()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "barnFishingScThreshold", "getBarnFishingScThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "notEnoughManaRetryDelay", "getNotEnoughManaRetryDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "trophyMinimumWaitTime", "getTrophyMinimumWaitTime()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wormFishingAttackConditions", "getWormFishingAttackConditions()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wormFishingScThreshold", "getWormFishingScThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "lootShareMode", "getLootShareMode()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "stridersurferFishingAttackConditions", "getStridersurferFishingAttackConditions()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "stridersurferFishingScThreshold", "getStridersurferFishingScThreshold()Ljava/lang/Number;", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "weaponType", "getWeaponType()I", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "forceFlayOnMobsHPAbove", "getForceFlayOnMobsHPAbove()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "switchFromFlayBelowHP", "getSwitchFromFlayBelowHP()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "attackDelay", "getAttackDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "combatRotationDurationMultiplier", "getCombatRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "useRodForAttacking", "getUseRodForAttacking()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "attackSquids", "getAttackSquids()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "pullBlazesWithGrappleshot", "getPullBlazesWithGrappleshot()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "useEtherwarpForDodgingThunder", "getUseEtherwarpForDodgingThunder()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "forceAttackSeaCreatures", "getForceAttackSeaCreatures()[I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "ignoreTargetsInLava", "getIgnoreTargetsInLava()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontAttackAfterReelingIn", "getDontAttackAfterReelingIn()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontAttackAfterTakingDamage", "getDontAttackAfterTakingDamage()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontAttackMobsWithLowerHP", "getDontAttackMobsWithLowerHP()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "waitForReeledInTargetToLand", "getWaitForReeledInTargetToLand()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontMoveAfterReelingInFor", "getDontMoveAfterReelingInFor()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "avoidMovementWhileTargetIsReachable", "getAvoidMovementWhileTargetIsReachable()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "loadoutSwaps", "getLoadoutSwaps()[I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotFishing", "getWardrobeSlotFishing()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotThunder", "getWardrobeSlotThunder()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotVanquisher", "getWardrobeSlotVanquisher()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotLordJawbus", "getWardrobeSlotLordJawbus()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotTitanoboa", "getWardrobeSlotTitanoboa()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotWikiTiki", "getWardrobeSlotWikiTiki()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotReindrake", "getWardrobeSlotReindrake()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotNessie", "getWardrobeSlotNessie()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "setupSlotWormAttack", "getSetupSlotWormAttack()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "petOnReel", "getPetOnReel()Ljava/lang/String;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "notifyOnSpawn", "getNotifyOnSpawn()[I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "altTabOnNotification", "getAltTabOnNotification()Z", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "autoBait", "getAutoBait()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "baitType", "getBaitType()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "autoRain", "getAutoRain()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "rainPurchaseAmount", "getRainPurchaseAmount()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "autoEater", "getAutoEater()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "heatManagement", "getHeatManagement()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "heatTrigger", "getHeatTrigger()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "heatBottleCount", "getHeatBottleCount()Ljava/lang/Number;", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "pondSelection", "getPondSelection()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "pondEdgeThreshold", "getPondEdgeThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "maximumRotationDistanceAllowed", "getMaximumRotationDistanceAllowed()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "randomizeAim", "getRandomizeAim()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "highlightCurrentTarget", "getHighlightCurrentTarget()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "highlightAllTargets", "getHighlightAllTargets()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "fishingRodPrediction", "getFishingRodPrediction()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "fishingRodPredictionTracerColor", "getFishingRodPredictionTracerColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "fishingRodPredictionHitColor", "getFishingRodPredictionHitColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "highlightHotspotRings", "getHighlightHotspotRings()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "highlightThunderRings", "getHighlightThunderRings()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "disablePowerOrbAfterReelingIn", "getDisablePowerOrbAfterReelingIn()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontPutPowerOrbIfMobHasLowerHP", "getDontPutPowerOrbIfMobHasLowerHP()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "disablePowerOrbOnBossSpawn", "getDisablePowerOrbOnBossSpawn()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "antiStuckDelay", "getAntiStuckDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "antiAfk", "getAntiAfk()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "recastDelay", "getRecastDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "resetProfitCalculator", "getResetProfitCalculator()Lkotlin/jvm/functions/Function0;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "lavaWormFinder", "getLavaWormFinder()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "galateaEntityHider", "getGalateaEntityHider()Z", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "fallDownPosX", "getFallDownPosX()Ljava/lang/Number;", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "fallDownPosY", "getFallDownPosY()Ljava/lang/Number;", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "fallDownPosZ", "getFallDownPosZ()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        String[] fishingTypeOptions = new String[] { "Normal", "Barn", "Trophy", "Worm", "Stridersurfer", "Hotspot/Wormhole" };
        fishingTypeDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Fishing Type", null, fishingTypeOptions, null, null, 52, null);
        String[] hotspotTargetOptions = new String[] { "Hotspots", "Wormholes" };
        hotspotChangerTargetDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Hotspot Changer Target", null, hotspotTargetOptions, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroEpsilon), null, 36, null);
        String[] hotspotPositionOptions = new String[] { "On the surface", "Under the water" };
        hotspotChangerPositionDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Hotspot Changer Position", null, hotspotPositionOptions, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroCore), null, 36, null);
        String[] trashBookNames = new String[] { "Charm", "Corruption", "Frail", "Magnet", "Spiked Hook" };
        dropTrashEnchantedBooksDelegate = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.listOf(trashBookNames), "Drop Trash Enchanted Books", "Item display names to consider as trash", 0, 0, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroTau), null, 88, null);
        String[] attackConditionOptions = new String[] { "Before Despawn", "Threshold Reached", "Despawn OR Threshold", "Despawn AND Threshold" };
        barnFishingAttackConditionsDelegate = SettingCategory.invokeWithDefaultsExtra(barnFishingCategory, 0, "Attack Conditions", "Sea creatures despawn after 5 minutes. The threshold is the sea creature count.", attackConditionOptions, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroAlpha), null, 32, null);
        notEnoughManaRetryDelayDelegate = SettingCategory.invokeWithDefaults(barnFishingCategory, 5.0, "Not Enough Mana Retry Delay", "How long to wait before retrying after running out of mana while teleporting back to the fishing spot", 1.0, 10.0, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroSigma), null, 256, null);
        trophyMinimumWaitTimeDelegate = SettingCategory.invokeWithDefaults(trophyFishingCategory, 0.0, "Minimum Wait Time", "How long to wait before reeling in a trophy fish (useful for catching Slugfish)", 0.0, 21.0, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroPi), null, 256, null);
        wormFishingAttackConditionsDelegate = SettingCategory.invokeWithDefaultsExtra(wormFishingCategory, 0, "Attack Conditions", null, attackConditionOptions, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroEighth), null, 36, null);
        String[] lootShareModes = new String[] { "None", "Killer", "Share" };
        lootShareModeDelegate = SettingCategory.invokeWithDefaultsExtra(wormFishingCategory, 0, "Loot Share Mode", "The macro will only attack once using the weapon of your choice\nA low damage weapon with the highest Cleave enchant level is recommended", lootShareModes, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroIota), null, 32, null);
        stridersurferFishingAttackConditionsDelegate = SettingCategory.invokeWithDefaultsExtra(stridersurferFishingCategory, 1, "Attack Conditions", null, attackConditionOptions, ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroFourth), null, 36, null);
        String[] weaponTypeOptions = new String[] { "Melee", "Wither Impact", "Ability", "Bow", "Flaming Flay/Soul Whip" };
        weaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(combatCategory, 0, "Weapon Type", null, weaponTypeOptions, null, null, 52, null);
        TEXT_ARRAY = new String[] { "Wiki Tiki", "Lord Jawbus", "Titanoboa", "Thunder", "Vanquisher", "The Loch Emperor" };
        forceAttackSeaCreaturesDelegate = SettingCategory.invokeWithDefaultsAlt(combatCategory, new int[0], "Force Attack Sea Creatures", "Select sea creatures you want to attack every time they spawn", TEXT_ARRAY, CollectionsKt.listOf(new IconSource("fishing")), null, null, 96, null);
        ACTIVE_TEXT_ARRAY = new String[] { "Switch Back", "Thunder", "Vanquisher", "Lord Jawbus", "Titanoboa", "Wiki Tiki", "Reindrake", "Nessie", "Worm Attack" };
        loadoutSwapsDelegate = SettingCategory.invokeWithDefaultsAlt(setupSwapperCategory, new int[0], "Use Loadout For", "Selected entries use loadouts (slots 1-27); unselected entries use wardrobe slots (1-18).", ACTIVE_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("fishing")), ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroStrict), null, 64, null);
        CURRENT_TEXT_ARRAY = new String[] { "Vanquisher", "Lord Jawbus", "Thunder", "Titanoboa", "Wiki Tiki", "Reindrake", "Nessie" };
        notifyOnSpawnDelegate = SettingCategory.invokeWithDefaultsAlt(notificationsCategory, CollectionsKt.toIntArray(CollectionsKt.toList(ArraysKt.getIndices(CURRENT_TEXT_ARRAY))), "Notify On Spawn", null, CURRENT_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("fishing")), ((kotlin.jvm.functions.Function0) FishingMacroFeature::shouldFishingMacroThird), null, 68, null);
        textArray = new String[] { "Fish Bait", "Blessed Bait", "Carrot Bait", "Corrupted Bait", "Dark Bait", "Frozen Bait", "Glowy Chum Bait", "Golden Bait", "Hot Bait", "Hotspot Bait", "Ice Bait", "Light Bait", "Minnow Bait", "Shark Bait", "Spiked Bait", "Spooky Bait", "Treasure Bait", "Whale Bait", "Wooden Bait", "Worm Bait" };
        baitTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoBaitCategory, 0, "Bait Type", null, textArray, null, null, 52, null);
        String[] pondSelectionOptions = new String[] { "Automatic", "Player's rotation", "Looking point" };
        pondSelectionDelegate = SettingCategory.invokeWithDefaultsExtra(pondScanningCategory, 0, "Pond Selection", "Controls where the macro looks when casting", pondSelectionOptions, null, null, 48, null);
        antiStuckDelayDelegate = SettingCategory.invokeWithDefaults(miscCategory, 30.0, "Anti-Stuck Delay", "How long before recasting a stuck fishing rod", 4.0, 60.0, 0, DurationUnit.SECONDS, null, null, 384, null);
        String[] ignoredNpcNames = new String[] { "Boosters", "Sawyer", "Backwater Bayou" };
        ITEMS = CollectionsKt.listOf(ignoredNpcNames);
        FishingMacroFeature.MacroState[] macroStates = new FishingMacroFeature.MacroState[] { FishingMacroFeature.MacroState.POSITION_CENTER, FishingMacroFeature.MacroState.STARTING, FishingMacroFeature.MacroState.AWAITING, FishingMacroFeature.MacroState.WAITING_FOR_ENTITY, FishingMacroFeature.MacroState.TAPPING_WITH_ROD };
        TRACKED_SET = SetsKt.setOf(macroStates);
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfb6bb0}
     * JNI Export: {@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa}
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     */
    private static native void $obliqa();

    public static final boolean shouldFishingMacroCurrent() {
        return false;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    @Override
    public HealingPolicy getActiveRoute() {
        HealingPolicy healingPolicy = healingSettings.getHealingPolicy();
        return INSTANCE.getMacroState() == FishingMacroFeature.MacroState.ATTACKING && !FishingFlarePlacerTask.INSTANCE.isRunning() ? healingPolicy : null;
    }

    public static final boolean shouldFishingMacroFirst() { return INSTANCE.getFishingType() != 0 || !INSTANCE.getTrashRemoval(); }
    public static final boolean shouldFishingMacroSecond() {
        int fishingType = INSTANCE.getFishingType();
        return (!(0 <= fishingType) || (fishingType >= 2)) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public static final boolean shouldFishingMacroThird() {
        int fishingType = INSTANCE.getFishingType();
        return (3 <= fishingType) && (fishingType < 5);
    }

    public final boolean getTeleportOutOfPool() {
        return (Boolean) teleportOutOfPoolSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    void handleBlockPos(BlockPos pos, PathfindingEngine.Settings settings) {
        if (FishingSpotFinder.INSTANCE.isSpotFinder()) { PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), null, settings, null, 10, null); } else { PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), this.getTravelConfig(), settings, null, 8, null); }
    }

    public static final boolean shouldFishingMacroFourth() {
        return INSTANCE.getFishingType() != 4;
    }

    void updateFishingMacroMain() { FishingMacroTasks.updateFishingMacroMain(this); }
    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[70]);
    }

    public final int getActiveCounter() {
        return activeCounter;
    }

    public final Number getWardrobeSlotVanquisher() {
        return (Number) wardrobeSlotVanquisherSetting.getValueDelegate(this, DELEGATED_PROPERTIES[48]);
    }

    @Override
    public boolean onDeath() {
        return !this.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public static final boolean shouldFishingMacroFifth() {
        int fishingType = INSTANCE.getFishingType();
        return (!(0 <= fishingType) || (fishingType >= 4)) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public static final boolean shouldFishingMacroSixth() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL);
    }

    public static final double resolveFishingMacro() { return INSTANCE.getCombatRotationDurationMultiplier().doubleValue(); }

    static final Unit updateFishingMacroPrimary() { return FishingMacroHelpers.updateFishingMacroPrimary(); }
    public static final void handleLivingEntityNow(LivingEntity livingEntity) {
        SeaCreatureCombatManager.INSTANCE.setLivingEntity(livingEntity);
    }

    WarpRoute resolveWarpRoute() { return FishingMacroHelpers.resolveWarpRoute(this); }
    public final String getWormhole() {
        return this.getHotspotChangerTarget() == 1 ? "wormhole" : "hotspot";
    }

    public static final boolean shouldFishingMacroSeventh() {
        return INSTANCE.getFishingType() != 3;
    }

    public final Number getDontMoveAfterReelingInFor() {
        return (Number) dontMoveAfterReelingInForSetting.getValueDelegate(this, DELEGATED_PROPERTIES[43]);
    }

    public final FishingMacroFeature.MacroState getMacroState() {
        State state = mutableState;
        return (FishingMacroFeature.MacroState) state.getValue();
    }

    void updateFishingMacroSecondary() { FishingMacroTasks.updateFishingMacroSecondary(this); }
    public final void setLastTriggeredAt(Instant instant) {
        lastTriggeredAt = instant;
    }

    public final void setCurrentLastTriggeredAt(Instant instant) {
        currentLastTriggeredAt = instant;
    }

    public final boolean getHighlightAllTargets() {
        return (Boolean) highlightAllTargetsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[72]);
    }

    public final boolean getAutoBait() {
        return (Boolean) autoBaitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[58]);
    }

    public final BlockPos getTargetPos() {
        return targetPos;
    }

    public final boolean getUseRodForAttacking() {
        return (Boolean) useRodForAttackingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[33]);
    }

    public final boolean getAutoEater() {
        return (Boolean) autoEaterSetting.getValueDelegate(this, DELEGATED_PROPERTIES[62]);
    }

    public final void setFallDownPosX(Number number) { fallDownPosXSetting.setValueDelegate(this, DELEGATED_PROPERTIES[87], number); }
    public static final boolean shouldFishingMacroEighth() {
        return INSTANCE.getFishingType() != 3 || INSTANCE.getLootShareMode() != 0;
    }

    public final Number getDontPutPowerOrbIfMobHasLowerHP() {
        return (Number) dontPutPowerOrbIfMobHasLowerHPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[79]);
    }

    public final BlockPos getActiveTargetPos() {
        return activeTargetPos;
    }

    public static final boolean shouldFishingMacroNinth() { return FishingMacroHelpers.shouldFishingMacroNinth(); }
    public final Number getSwitchFromFlayBelowHP() {
        return (Number) switchFromFlayBelowHPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[29]);
    }

    public static final boolean shouldFishingMacroTenth() {
        int fishingType = INSTANCE.getFishingType();
        return (!(0 <= fishingType) || (fishingType >= 3)) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRIMSON_ISLE;
    }

    public final Number getCombatRotationDurationMultiplier() {
        return (Number) combatRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
    }

    public final Number getDontAttackMobsWithLowerHP() {
        return (Number) dontAttackMobsWithLowerHPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[41]);
    }

    public final Instant getLastTriggeredAt() {
        return lastTriggeredAt;
    }

    void handleFishingMacroNow(long longVal) {
        MutableState state = currentMutableState;
        Long val = longVal;
        state.setValue(val);
    }

    public final String getPetOnReel() {
        return (String) petOnReelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[55]);
    }

    public static final boolean shouldFishingMacroAlpha() {
        return INSTANCE.getFishingType() != 1;
    }

    public static final void updateFishingMacroAlt() { FishingMacroHelpers.updateFishingMacroAlt(); }

    @Subscribe
    void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) { FishingMacroHelpers.onFailsafeAlertEvent(this, failsafeAlertEvent); }
    public static final boolean shouldFishingMacroBeta() {
        int fishingType = INSTANCE.getFishingType();
        return (!(0 <= fishingType) || (fishingType >= 2)) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public final boolean getAutoRain() {
        return (Boolean) autoRainSetting.getValueDelegate(this, DELEGATED_PROPERTIES[60]);
    }

    public static final boolean shouldFishingMacroGamma() {
        int fishingType = INSTANCE.getFishingType();
        return (!(0 <= fishingType) || (fishingType >= 3)) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public final boolean getHighlightThunderRings() {
        return (Boolean) highlightThunderRingsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[77]);
    }

    public final Number getHeatTrigger() {
        return (Number) heatTriggerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[64]);
    }

    void updateFishingMacroCustom() { FishingMacroTasks.updateFishingMacroCustom(this); }
    void updateFishingMacroStrict() { FishingMacroHelpers.updateFishingMacroStrict(this); }
    public static final boolean shouldFishingMacroDelta() { return FishingMacroHelpers.shouldFishingMacroDelta(); }
    public final boolean getDontAttackAfterTakingDamage() {
        return (Boolean) dontAttackAfterTakingDamageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[40]);
    }

    public static final boolean shouldFishingMacroEpsilon() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public static final boolean shouldFishingMacroZeta() {
        return INSTANCE.getFishingType() != 0;
    }

    public static final void handleLivingEntity(boolean useAbility, boolean lootShare, boolean returnToSpot, LivingEntity livingEntity) { FishingMacroHelpers.handleLivingEntity(useAbility, lootShare, returnToSpot, livingEntity); }
    public final boolean getHeatManagement() {
        return (Boolean) heatManagementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[63]);
    }

    public static final boolean shouldFishingMacroEta() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public final double getFishingMacroNow() { return seaCreaturesKilledStat.getDistancePrimary(); }
    public final Number getMaximumRotationDistanceAllowed() {
        return (Number) maximumRotationDistanceAllowedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[68]);
    }

    public final Vec3 getActiveTargetPosition() {
        return activeTargetPosition;
    }

    public final String[] getTEXT_ARRAY() {
        return TEXT_ARRAY;
    }

    public final boolean getAntiAfk() {
        return (Boolean) antiAfkSetting.getValueDelegate(this, DELEGATED_PROPERTIES[82]);
    }

    void updateFishingMacroRelaxed() { FishingMacroTasks.updateFishingMacroRelaxed(this); }
    public final Number getUseAxeOnMobsBelowHp() {
        return (Number) useAxeOnMobsBelowHpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final void setActiveCounter(int idx) {
        activeCounter = idx;
    }

    public static boolean canFishingMacroFeature(FishingMacroFeature fishingMacroFeature, Vec3 vec, boolean flag, int idx, Object obj) { return FishingMacroHelpers.canFishingMacroFeature(fishingMacroFeature, vec, flag, idx, obj); }
    void handleMacroState(FishingMacroFeature.MacroState macroState) {
        MutableState state = mutableState;
        state.setValue(macroState);
    }

    public final List getCustomTrashItems() {
        return (List) customTrashItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public static final boolean shouldFishingMacroTheta() { return INSTANCE.getShowHud(); }
    public static final boolean shouldFishingMacroIota() {
        return INSTANCE.getFishingType() != 3;
    }

    public static final boolean shouldFishingMacroKappa() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) || !INSTANCE.getUseBlackHole();
    }

    public static final boolean shouldFishingMacroLambda() {
        int fishingType = INSTANCE.getFishingType();
        return (!(0 <= fishingType) || (fishingType >= 2)) && !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public final int getPondSelection() {
        return ((Number) pondSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[66])).intValue();
    }

    public static final boolean shouldFishingMacroMu() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) || !INSTANCE.getUseBlackHole();
    }

    public final boolean getSneakWhileFishing() {
        return (Boolean) sneakWhileFishingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final boolean shouldFishingMacroNu() {
        return true;
    }

    public final void setActive(boolean flag) {
        active = flag;
    }

    public final Number getRecastDelay() {
        return (Number) recastDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[83]);
    }

    public final Instant getActiveLastTriggeredAt() {
        return activeLastTriggeredAt;
    }

    public static final boolean shouldFishingMacroXi() {
        return true;
    }

    public final boolean isLivingEntity(LivingEntity livingEntity, CombatStrategy combatStrategy) { return FishingMacroHelpers.isLivingEntity(this, livingEntity, combatStrategy); }
    public final Color getFishingRodPredictionTracerColor() {
        return (Color) fishingRodPredictionTracerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[74]);
    }

    public final void matchesText(String str, int idx) { FishingMacroTasks.matchesText(this, str, idx); }
    public static final boolean shouldFishingMacroOmicron() {
        return !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    void updateFishingMacroFull() {
        if (rotationHandle != null) { rotationHandle.processTarget(); }
        rotationHandle = null;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code llllIlIlIIIlllIIIlIlIllIlIIIlIlIlllIllllllIIIIIlIIlIIIIIIIlIIIIl}
    */
    final native void executeFishingMacroNativeNow();

    public static final boolean shouldFishingMacroPi() {
        return INSTANCE.getFishingType() != 2;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code llIIIlIIllIllIIllIIIIlIIIIlIIlIIllllIllIIlIlIIlIlIlIIlIllIIlIlII}
    */
    public final native void executeFishingMacroNativeSafe();

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb6bb0} ({@code Java_zip_nebula_client_lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIIlIlIIlIlllIlllIllIlIlllIlIIIlIlIIIlIlIIIIIllIlIlIllIllllIlIlI}
     * @jniSymbol {@code lllIIIIlIlIlIIIlIlllIllIIlllIIIllllllIllIlIIllIIIllIllIlllIlIllI}
    */
    public final native boolean checkFishingMacroNative(Vec3 vec, boolean flag);

    public final int getWeaponType() {
        return ((Number) weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27])).intValue();
    }

    public final Number getWardrobeSlotLordJawbus() {
        return (Number) wardrobeSlotLordJawbusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[49]);
    }

    void updateFishingMacroQuick() { FishingMacroHelpers.updateFishingMacroQuick(this); }


    public static final Unit updateFishingMacroOnce() {
        nextActive = false;
        return Unit.INSTANCE;
    }

    public final boolean getLavaWormFinder() {
        return (Boolean) lavaWormFinderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[85]);
    }

    public static final boolean isFishingMacroFast() { return INSTANCE.getWardrobeSlotFishing().intValue() == 0 || !INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM); }
    public final int getLootShareMode() {
        return ((Number) lootShareModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24])).intValue();
    }

    boolean isFishingMacroCached() { return FishingMacroTasks.isFishingMacroCached(this); }
    public final int getFishingMacroSafe() {
        return (int) seaCreaturesKilledStat.getDistance();
    }

    public final void setFishingMacroNow(int idx) { seaCreaturesKilledStat.applyDistance((double) idx); }
    public final void setFishingType(int idx) { fishingTypeDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[0], Integer.valueOf(idx)); }
    public final List getDropTrashEnchantedBooks() { return (List) dropTrashEnchantedBooksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    void updateFishingMacroAgain() { FishingMacroHelpers.updateFishingMacroAgain(this); }
    public static final boolean shouldFishingMacroRho() {
        return !INSTANCE.getAutoRain() || INSTANCE.getFishingType() != 0;
    }

    public static final boolean shouldFishingMacroSigma() {
        return INSTANCE.getFishingType() != 1;
    }

    public static final boolean shouldFishingMacroTau() { return INSTANCE.getFishingType() != 0 || !INSTANCE.getTrashRemoval(); }
    public static final class ConditionPredicate implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) { return this.computeEntity((Entity) obj); }
    }

    public static enum MacroState {

        FINDING_HOTSPOT,
        POSITION_CENTER,
        STARTING,
        AWAITING,
        WAITING_FOR_ENTITY,
        TAPPING_WITH_ROD,
        USING_WITHER_IMPACT,
        USING_FLAY_WITH_AXE,
        ATTACKING,
        DODGING_THUNDER,
        CHANGING_ARMOR,
        RETURNING_TO_SOUTH_REACHES_SPOT,
        FALL_DOWN,
        COME_BACK;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());



        static {
        }


    }

    public static enum FishingGearSlot {

        ROD,
        WEAPON,
        AOTVE,
        AXE,
        FLAY,
        FISHING_NET,
        TOTEM,
        UMBERELLA,
        POWER_ORB,
        FLARE,
        RADAR,
        BLACK_HOLE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class PlayerFilter implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public PlayerFilter(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) { return this.computeEntity((Entity) obj); }
    }

    public static final class ActivePlayerFilter implements Function1 {

        public static final FishingMacroFeature.ActivePlayerFilter INSTANCE = new FishingMacroFeature.ActivePlayerFilter();

        public final Boolean canPlayerFilter(Object obj) {
            return obj instanceof Player;
        }

        @Override
        public Object invoke(Object obj) { return this.canPlayerFilter(obj); }
    }

    public static enum FishingMode {

        NORMAL,
        BARN,
        TROPHY,
        WORM,
        STRIDERSURFER,
        HOTSPOT_WORMHOLE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }

    

    public static final class ArmorStandFilter implements Function1 {

        public static final FishingMacroFeature.ArmorStandFilter INSTANCE = new FishingMacroFeature.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) { return this.canStandFilter(obj); }
    }

   public final static class AbiphoneHeatGuard {
      public static final FishingMacroFeature.AbiphoneHeatGuard INSTANCE = new FishingMacroFeature.AbiphoneHeatGuard();

      public final boolean shouldHeatGuard() {
         if (!FishingMacroFeature.INSTANCE.getHeatManagement() || HeatManagementTask.INSTANCE.getCountPrimary() < 0) {
            return true;
         } else if (SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) > 0) {
            return true;
         } else {
            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Heat Management needs an Abiphone in your inventory!");
            return false;
         }
      }

      public final boolean shouldHeatGuardNow() {
         if (FishingMacroFeature.INSTANCE.getHeatManagement() && !SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatFast()) {
            int idx = FishingMacroFeature.INSTANCE.getHeatTrigger().intValue();
            if (!HeatManagementTask.INSTANCE.canHandleCount(idx)) {
               return false;
            } else {
               HeatManagementTask.INSTANCE
                  .executeNativeUnit(
                     Unit.INSTANCE, new HeatManagementTask.Settings(idx, FishingMacroFeature.INSTANCE.getHeatBottleCount().intValue())
                  );
               return HeatManagementTask.INSTANCE.isRunning();
            }
         } else {
            return false;
         }
      }
   }

   public final static class FishingRodCastGuard {
      public static final FishingMacroFeature.FishingRodCastGuard INSTANCE = new FishingMacroFeature.FishingRodCastGuard();
      public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS), DurationKt.toDuration(1, DurationUnit.SECONDS));
      public static boolean active;
      public static Boolean flag;

      public final void updateCastGuard() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null && CombatWeaponHelper.INSTANCE.isWeaponReadySecondary() && timeoutTimer.hasElapsed(true)) {
            boolean strafeLeft;
            if (!active && PlayerSpatialUtil.isLeftClear(player.position(), 0.3, player.getYRot())) {
               strafeLeft = true;
            } else if (active && PlayerSpatialUtil.isRightClear(player.position(), 0.3, player.getYRot())) {
               strafeLeft = false;
            } else if (PlayerSpatialUtil.isLeftClear(player.position(), 0.08, player.getYRot())) {
               strafeLeft = true;
            } else {
               if (!PlayerSpatialUtil.isRightClear(player.position(), 0.08, player.getYRot())) {
                  return;
               }

               strafeLeft = false;
            }

            active = strafeLeft;
            flag = strafeLeft;
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, strafeLeft, !strafeLeft, null, null, null, 115, null);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(2, ((kotlin.jvm.functions.Function0) FishingMacroFeature.FishingRodCastGuard::onStrafePhaseElapsed));
         }
      }

      public final void updateCastGuardNow() {
         timeoutTimer.reset();
         this.clearStrafeOverride();
      }

      private void clearStrafeOverride() {
         if (flag != null) {
            boolean strafeLeft = flag;
            if (Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft(), strafeLeft)
               && Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isRight(), !strafeLeft)) {
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 115, null);
            }

            flag = null;
         }
      }

      private void reverseStrafeOverride() {
         if (flag != null) {
            boolean strafeLeft = flag;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft(), strafeLeft)
               && Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isRight(), !strafeLeft)
               && player != null
               && (
                  strafeLeft
                     ? PlayerSpatialUtil.isRightClear(player.position(), 0.3, player.getYRot())
                     : PlayerSpatialUtil.isLeftClear(player.position(), 0.3, player.getYRot())
               )) {
               flag = !strafeLeft;
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, !strafeLeft, strafeLeft, null, null, null, 115, null);
               TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(2, ((kotlin.jvm.functions.Function0) FishingMacroFeature.FishingRodCastGuard::onReturnStrafeElapsed));
            } else { this.clearStrafeOverride(); }
         }
      }

      public static final Unit onStrafePhaseElapsed() {
         INSTANCE.reverseStrafeOverride();
         return Unit.INSTANCE;
      }

      public static final Unit onReturnStrafeElapsed() {
         INSTANCE.clearStrafeOverride();
         return Unit.INSTANCE;
      }
   }

   public final static class FishingHudSingletons {
      public static final FishingMacroFeature.FishingHudSingletons INSTANCE = new FishingMacroFeature.FishingHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-348468390, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FishingMacroFeature.FishingHudSingletons.renderFishingHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderFishingHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) { FishingMacroHudOverlay.renderFishingMacro(composer, 0); } else { composer.skipToGroupEnd(); }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

   public final static class GoldenFishTracker {
      public static final FishingMacroFeature.GoldenFishTracker INSTANCE = new FishingMacroFeature.GoldenFishTracker();
      public static final List ITEMS;

      private Rotation resolveRotation(Rotation baseRotation) {
         return new Rotation(
            baseRotation.getYaw() + Random.Default.nextFloat() * (float)4 - (float)2,
            RangesKt.coerceIn(baseRotation.getPitch() + Random.Default.nextFloat() * (float)4 - (float)2, -90.0F, 90.0F)
         );
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfba690} ({@code Java_zip_nebula_client_lIIllIllIlIIlIllIlIlIllllIlllIIlllllllIIllIIlllIIlIllIlIIlIIIIlI__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIIllIllIlIIlIllIlIlIllllIlllIIlllllllIIllIIlllIIlIllIlIIlIIIIlI}
       * @jniSymbol {@code IllllIIllIllIlllIlIlllIllIlIIIlIIIlIlllllllIllIlllllIIlIIIlIllIl}
       */
      public final native Rotation computeRotationNative();

      public final Rotation getRotation() {
         if (!FishingMacroFeature.INSTANCE.getCatchGoldenFish()) {
            return null;
         } else {
            ArmorStand goldenFishStand = FishingEntityHelper.INSTANCE.findNearestGoldenFishStand();
            if (goldenFishStand == null) {
               return null;
            } else {
               FishingMacroFeature.INSTANCE.setText("Found golden fish");
               Vec3 aimTarget = goldenFishStand.position().add(0.0, 1.725, 0.0);
               return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, aimTarget, null, 2, null)
                        .computeDistance(Rotation.COMPANION.getRotationSecondary())
                     < 60.0F
                  ? FishingCastSimulator.INSTANCE.findRotationToEntity(FishingEntityHelper.INSTANCE.predictGoldenFishAimPoint(goldenFishStand), goldenFishStand)
                  : null;
            }
         }
      }

      private boolean shouldGoldenFish() {
         if (!FishingMacroFeature.INSTANCE.getRandomizeAim()) {
            return false;
         } else {
            int nextCounter = FishingMacroFeature.INSTANCE.getActiveCounter() + 1;
            FishingMacroFeature.INSTANCE.setActiveCounter(nextCounter);
            boolean shouldRandomize = Random.Default.nextInt(9) < FishingMacroFeature.INSTANCE.getActiveCounter();
            if (shouldRandomize) {
               FishingMacroFeature.INSTANCE.setActiveCounter(0);
            }

            return shouldRandomize;
         }
      }

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
         BlockPos[] posArr = new BlockPos[]{
            new BlockPos(0, 0, 1),
            new BlockPos(0, 1, 1),
            new BlockPos(0, 2, 1),
            new BlockPos(-1, 0, 0),
            new BlockPos(-1, 1, 0),
            new BlockPos(-1, 2, 0),
            new BlockPos(1, 0, 0),
            new BlockPos(1, 1, 0),
            new BlockPos(1, 2, 0),
            new BlockPos(0, 0, -1),
            new BlockPos(0, 1, -1),
            new BlockPos(0, 2, -1)
         };
         ITEMS = CollectionsKt.listOf(posArr);
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfba690}
       * JNI Export: {@code Java_zip_nebula_client_lIIllIllIlIIlIllIlIlIllllIlllIIlllllllIIllIIlllIIlIllIlIIlIIIIlI__00024obliqa}
       * Original Class: {@code zip/nebula/client/lIIllIllIlIIlIllIlIlIllllIlllIIlllllllIIllIIlllIIlIllIlIIlIIIIlI}
       */
      private static native void $obliqa();
   }
}
