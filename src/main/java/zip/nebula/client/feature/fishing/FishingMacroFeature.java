package zip.nebula.client.feature.fishing;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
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
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.ReceiveMessageEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.fishing.mechanics.FishingCastAndAimHelper;
import zip.nebula.client.feature.fishing.mechanics.FishingSettingsPredicates;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.module.skills.FishingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FishingMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final FishingMacroFeature INSTANCE = new FishingMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new MutablePropertyReference1Impl(FishingMacroFeature.class, "fishingType", "getFishingType()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "sneakWhileFishing", "getSneakWhileFishing()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "swimUpForAir", "getSwimUpForAir()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "teleportOutOfPool", "getTeleportOutOfPool()Z", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "useBlackHole", "getUseBlackHole()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "useAxeOnMobsBelowHp", "getUseAxeOnMobsBelowHp()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "excludedBlackHoleMobs", "getExcludedBlackHoleMobs()Ljava/util/List;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "hotspotChangerTarget", "getHotspotChangerTarget()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "hotspotChangerPosition", "getHotspotChangerPosition()I", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "hotspotChangeDelay", "getHotspotChangeDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "catchGoldenFish", "getCatchGoldenFish()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "goldenFishPredictionDistance", "getGoldenFishPredictionDistance()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "trashRemoval", "getTrashRemoval()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "customTrashItems", "getCustomTrashItems()Ljava/util/List;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dropTrashEnchantedBooks", "getDropTrashEnchantedBooks()Ljava/util/List;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "trophyJumpOnReel", "getTrophyJumpOnReel()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "configuredReturnBackRoute", "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "setFallDownPosition", "getSetFallDownPosition()Lkotlin/jvm/functions/Function0;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "barnFishingAttackConditions", "getBarnFishingAttackConditions()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "barnFishingScThreshold", "getBarnFishingScThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "notEnoughManaRetryDelay", "getNotEnoughManaRetryDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "trophyMinimumWaitTime", "getTrophyMinimumWaitTime()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wormFishingAttackConditions", "getWormFishingAttackConditions()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wormFishingScThreshold", "getWormFishingScThreshold()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "lootShareMode", "getLootShareMode()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "stridersurferFishingAttackConditions", "getStridersurferFishingAttackConditions()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "stridersurferFishingScThreshold", "getStridersurferFishingScThreshold()Ljava/lang/Number;", 0),
        new MutablePropertyReference1Impl(FishingMacroFeature.class, "weaponType", "getWeaponType()I", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "forceFlayOnMobsHPAbove", "getForceFlayOnMobsHPAbove()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "switchFromFlayBelowHP", "getSwitchFromFlayBelowHP()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "attackDelay", "getAttackDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "combatRotationDurationMultiplier", "getCombatRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "useRodForAttacking", "getUseRodForAttacking()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "attackSquids", "getAttackSquids()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "pullBlazesWithGrappleshot", "getPullBlazesWithGrappleshot()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "useEtherwarpForDodgingThunder", "getUseEtherwarpForDodgingThunder()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "forceAttackSeaCreatures", "getForceAttackSeaCreatures()[I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "ignoreTargetsInLava", "getIgnoreTargetsInLava()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "dontAttackAfterReelingIn", "getDontAttackAfterReelingIn()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontAttackAfterTakingDamage", "getDontAttackAfterTakingDamage()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontAttackMobsWithLowerHP", "getDontAttackMobsWithLowerHP()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "waitForReeledInTargetToLand", "getWaitForReeledInTargetToLand()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontMoveAfterReelingInFor", "getDontMoveAfterReelingInFor()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "avoidMovementWhileTargetIsReachable", "getAvoidMovementWhileTargetIsReachable()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "loadoutSwaps", "getLoadoutSwaps()[I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotFishing", "getWardrobeSlotFishing()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotThunder", "getWardrobeSlotThunder()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotVanquisher", "getWardrobeSlotVanquisher()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotLordJawbus", "getWardrobeSlotLordJawbus()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotTitanoboa", "getWardrobeSlotTitanoboa()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotWikiTiki", "getWardrobeSlotWikiTiki()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotReindrake", "getWardrobeSlotReindrake()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "wardrobeSlotNessie", "getWardrobeSlotNessie()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "setupSlotWormAttack", "getSetupSlotWormAttack()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "petOnReel", "getPetOnReel()Ljava/lang/String;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "notifyOnSpawn", "getNotifyOnSpawn()[I", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "altTabOnNotification", "getAltTabOnNotification()Z", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "autoBait", "getAutoBait()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "baitType", "getBaitType()I", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "autoRain", "getAutoRain()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "rainPurchaseAmount", "getRainPurchaseAmount()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "autoEater", "getAutoEater()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "heatManagement", "getHeatManagement()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "heatTrigger", "getHeatTrigger()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "heatBottleCount", "getHeatBottleCount()Ljava/lang/Number;", 0),
        new MutablePropertyReference1Impl(FishingMacroFeature.class, "pondSelection", "getPondSelection()I", 0), new PropertyReference1Impl(FishingMacroFeature.class, "pondEdgeThreshold", "getPondEdgeThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "maximumRotationDistanceAllowed", "getMaximumRotationDistanceAllowed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "randomizeAim", "getRandomizeAim()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "highlightCurrentTarget", "getHighlightCurrentTarget()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "highlightAllTargets", "getHighlightAllTargets()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "fishingRodPrediction", "getFishingRodPrediction()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "fishingRodPredictionTracerColor", "getFishingRodPredictionTracerColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "fishingRodPredictionHitColor", "getFishingRodPredictionHitColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "highlightHotspotRings", "getHighlightHotspotRings()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "highlightThunderRings", "getHighlightThunderRings()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "disablePowerOrbAfterReelingIn", "getDisablePowerOrbAfterReelingIn()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "dontPutPowerOrbIfMobHasLowerHP", "getDontPutPowerOrbIfMobHasLowerHP()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "disablePowerOrbOnBossSpawn", "getDisablePowerOrbOnBossSpawn()Z", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "antiStuckDelay", "getAntiStuckDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "antiAfk", "getAntiAfk()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "recastDelay", "getRecastDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(FishingMacroFeature.class, "resetProfitCalculator", "getResetProfitCalculator()Lkotlin/jvm/functions/Function0;", 0), new PropertyReference1Impl(FishingMacroFeature.class, "lavaWormFinder", "getLavaWormFinder()Z", 0), new PropertyReference1Impl(FishingMacroFeature.class, "galateaEntityHider", "getGalateaEntityHider()Z", 0),
        new MutablePropertyReference1Impl(FishingMacroFeature.class, "fallDownPosX", "getFallDownPosX()Ljava/lang/Number;", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "fallDownPosY", "getFallDownPosY()Ljava/lang/Number;", 0), new MutablePropertyReference1Impl(FishingMacroFeature.class, "fallDownPosZ", "getFallDownPosZ()Ljava/lang/Number;", 0)
    };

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

    public static final KeybindSetting toggleFishingMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Fishing Macro", null, (Function1) boolVal -> FishingSettingsPredicates.onToggleKeybindPressed((Boolean) boolVal), null, null, 52, null);
    public static final DropdownSetting fishingTypeDelegate;
    public static final ToggleSetting sneakWhileFishingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Sneak While Fishing", null, null, null, 28, null);
    public static final ToggleSetting swimUpForAirSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Swim Up For Air", "Swims to a clear surface when one oxygen bubble remains", null, null, 24, null);
    public static final ToggleSetting teleportOutOfPoolSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Teleport Out Of Pool", "Uses an AOTV/AOTE to escape a lava pool toward the current target", null, null, 24, null);
    public static final ToggleSetting useBlackHoleSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Use Black Hole", null, (Function0) FishingSettingsPredicates::hideUseBlackHole, null, 20, null);
    public static final SliderSetting useAxeOnMobsBelowHpSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 100000.0, "Use Axe On Mobs Below HP", null, 1000.0, 1000000.0, -3, null, (Function0) FishingSettingsPredicates::hideBlackHoleSubSettings, null, 324, null);
    public static final StringListSetting excludedBlackHoleMobsSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.emptyList(), "Excluded Black Hole Mobs", "Exact mob names that should not be hunted with Black Hole", 0, 0, (Function0) FishingSettingsPredicates::hideBlackHoleSubSettings, null, 88, null);
    public static final DropdownSetting hotspotChangerTargetDelegate;
    public static final DropdownSetting hotspotChangerPositionDelegate;
    public static final RangeSliderSetting hotspotChangeDelaySetting = FeatureBase.minMaxSettingWithDefaults(INSTANCE, 0.0, 0.0, "Hotspot Change Delay", "Seconds to wait before moving on once the current hotspot or wormhole is gone.", 0.0, 30.0, 1, (Function0) FishingSettingsPredicates::hideHotspotChanger, null, 256, null);
    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);
    public static final ToggleSetting catchGoldenFishSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Catch Golden Fish", null, (Function0) FishingSettingsPredicates::hideGoldenFish, null, 20, null);
    public static final SliderSetting goldenFishPredictionDistanceSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.8, "Golden Fish Prediction Distance", "Distance between the predicted Golden Fish position and the hook", 0.0, 2.0, 1, null, (Function0) FishingSettingsPredicates::hideGoldenFishDistance, null, 320, null);
    public static final ToggleSetting trashRemovalSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Trash Removal", "Requires locations added via /nebula fishing addtrash", (Function0) FishingSettingsPredicates::hideNormalFishingOnly, null, 16, null);
    public static final StringListSetting customTrashItemsSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.listOf("Cobblestone"), "Custom Trash Items", "Item display names to consider as trash", 0, 0, (Function0) FishingSettingsPredicates::hideTrashSubSettings, null, 88, null);
    public static final StringListSetting dropTrashEnchantedBooksDelegate;
    public static final ToggleSetting trophyJumpOnReelSetting = SettingCategory.invokeWithDefaults(trophyFishingCategory, false, "Jump On Reel", "Reels in and jumps immediately after catching a trophy fish (useful for catching Leap Frogs)", (Function0) FishingSettingsPredicates::hideTrophySubSettings, null, 16, null);
    public static final RouteOptionSetting configuredReturnBackRouteSetting = SettingCategory.invokeWithDefaultsSecondary(returnBackCategory, null, "Custom Return Route", "Route to follow when returning back. Leave empty to warp to the island and travel to the fishing spot with the Travel Modes.", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), null, null, 48, null);
    public static final String SELECT_A_CUSTOM = "Select a Custom Return Route in the " + INSTANCE.getMacroName() + " settings.";
    public static final ActionSetting setBarnLandingPositionSetting = SettingCategory.invokeWithDefaultsAlt(barnFishingCategory, (Function0) FishingSettingsPredicates::recordBarnLandingPosition, "Set Barn Landing Position", "Sets the position where the macro lands before attacking sea creatures", null, (Function0) FishingSettingsPredicates::hideBarnSubSettings, null, 40, null);
    public static final DropdownSetting barnFishingAttackConditionsDelegate;
    public static final SliderSetting barnFishingScThresholdSetting = SettingCategory.invokeWithDefaults(barnFishingCategory, 10.0, "SC Threshold", null, 2.0, 10.0, 0, null, (Function0) FishingSettingsPredicates::hideBarnSubSettings, null, 324, null);
    public static final SliderSetting notEnoughManaRetryDelayDelegate;
    public static final SliderSetting trophyMinimumWaitTimeDelegate;
    public static final DropdownSetting wormFishingAttackConditionsDelegate;
    public static final SliderSetting wormFishingScThresholdSetting = SettingCategory.invokeWithDefaults(wormFishingCategory, 10.0, "SC Threshold", null, 2.0, 10.0, 0, null, (Function0) FishingSettingsPredicates::hideWormSubSettings, null, 324, null);
    public static final DropdownSetting lootShareModeDelegate;
    public static final DropdownSetting stridersurferFishingAttackConditionsDelegate;
    public static final SliderSetting stridersurferFishingScThresholdSetting = SettingCategory.invokeWithDefaults(stridersurferFishingCategory, 10.0, "SC Threshold", null, 2.0, 10.0, 0, null, (Function0) FishingSettingsPredicates::hideStridersurferSubSettings, null, 324, null);
    public static final DropdownSetting weaponTypeDelegate;
    public static final SliderSetting forceFlayOnMobsHPAboveSetting = SettingCategory.invokeWithDefaults(combatCategory, 0.0, "Force Flay/Soul Whip On Mobs With Max HP Above", "Forces using Flaming Flay/Soul Whip against mobs with HP above this value (0 to disable)", 0.0, 4.0E7, -4, null, (Function0) FishingSettingsPredicates::hideForceFlay, null, 320, null);
    public static final SliderSetting switchFromFlayBelowHPSetting = SettingCategory.invokeWithDefaults(combatCategory, 0.0, "Switch From Flay/Soul Whip Below HP", "Switches to your weapon once a forced Flaming Flay/Soul Whip target drops below this HP", 0.0, 4.0E7, -4, null, (Function0) FishingSettingsPredicates::hideSwitchFromFlay, null, 320, null);
    public static final SliderSetting weaponSlotSetting = SettingCategory.invokeWithDefaults(combatCategory, 2.0, "Weapon Slot", null, 1.0, 8.0, 0, null, (Function0) FishingSettingsPredicates::hideWeaponSlot, null, 324, null);
    public static final SliderSetting attackDelaySetting = SettingCategory.invokeWithDefaults(combatCategory, 0.0, "Attack Delay", "Additional delay between a target spawning and combat (ms)", 0.0, 1000.0, 0, null, null, null, 448, null);
    public static final SliderSetting combatRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(combatCategory, 0.8, "Combat Rotation Duration Multiplier", "Default: 0.8", 0.5, 1.5, 1, null, null, null, 448, null);
    public static final ToggleSetting useRodForAttackingSetting = SettingCategory.invokeWithDefaults(combatCategory, true, "Use Rod For Attacking", "Attempts to one-tap the target with the fishing rod first", (Function0) FishingSettingsPredicates::hideNormalBarnHotspotCombatSetting, null, 16, null);
    public static final ToggleSetting attackSquidsSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "Attack Squids", null, (Function0) FishingSettingsPredicates::hideNormalBarnHotspotCombatSetting, null, 20, null);
    public static final ToggleSetting pullBlazesWithGrappleshotSetting = SettingCategory.invokeWithDefaults(combatCategory, true, "Pull Blazes With Grappleshot", "Pulls Blazes your weapon can't reach in with a Moody Grappleshot from the hotbar", (Function0) FishingSettingsPredicates::hidePullBlazes, null, 16, null);
    public static final ToggleSetting useEtherwarpForDodgingThunderSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "Use Etherwarp For Dodging Thunder", "Uses Etherwarp to dodge Thunder rings", (Function0) FishingSettingsPredicates::hideEtherwarpDodge, null, 16, null);
    public static final String[] TEXT_ARRAY;
    public static final OrderableMultiSelectSetting forceAttackSeaCreaturesDelegate;
    public static final HealingSettings healingSettings = new HealingSettings(combatCategory, true, (Function0) FishingSettingsPredicates::hasRequiredHealingRole);
    public static final ToggleSetting ignoreTargetsInLavaSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, true, "Ignore Targets In Lava", null, null, null, 28, null);
    public static final ToggleSetting dontAttackAfterReelingInSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, false, "Don't Attack After Reeling In", null, null, null, 28, null);
    public static final ToggleSetting dontAttackAfterTakingDamageSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, false, "Don't Attack After Taking Damage", null, null, null, 28, null);
    public static final SliderSetting dontAttackMobsWithLowerHPSetting = SettingCategory.invokeWithDefaults(combatConditionsCategory, 0.0, "Don't Attack Mobs With Lower HP", "Targets below this maximum HP are ignored (0 to disable)", 0.0, 1000000.0, -4, null, null, null, 448, null);
    public static final ToggleSetting waitForReeledInTargetToLandSetting = SettingCategory.invokeWithDefaults(movementConditionsCategory, true, "Wait for Reeled-In Target to Land", null, (Function0) FishingSettingsPredicates::hideMovementConditions, null, 20, null);
    public static final SliderSetting dontMoveAfterReelingInForSetting = SettingCategory.invokeWithDefaults(movementConditionsCategory, 1.3, "Don't Move After Reeling In For", "Seconds to wait before moving after reeling in (0 to disable)", 0.0, 10.0, 2, null, (Function0) FishingSettingsPredicates::hideMovementConditions, null, 320, null);
    public static final ToggleSetting avoidMovementWhileTargetIsReachableSetting = SettingCategory.invokeWithDefaults(movementConditionsCategory, false, "Avoid Movement While Target Is Reachable (EXPERIMENTAL)", null, (Function0) FishingSettingsPredicates::hideAvoidMovement, null, 20, null);
    public static final String[] ACTIVE_TEXT_ARRAY;
    public static final OrderableMultiSelectSetting loadoutSwapsDelegate;
    public static final SliderSetting wardrobeSlotFishingSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Slot To Switch Back", "0 disables all setup swapping", 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeFishing, null, 320, null);
    public static final SliderSetting wardrobeSlotThunderSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Thunder Spawn Slot", null, 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeBossSlot, null, 324, null);
    public static final SliderSetting wardrobeSlotVanquisherSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Vanquisher Spawn Slot", null, 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeBossSlot, null, 324, null);
    public static final SliderSetting wardrobeSlotLordJawbusSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Lord Jawbus Spawn Slot", null, 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeBossSlot, null, 324, null);
    public static final SliderSetting wardrobeSlotTitanoboaSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Titanoboa Spawn Slot", null, 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeBossSlot, null, 324, null);
    public static final SliderSetting wardrobeSlotWikiTikiSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Wiki Tiki Spawn Slot", null, 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeBossSlot, null, 324, null);
    public static final SliderSetting wardrobeSlotReindrakeSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Reindrake Spawn Slot", null, 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeBossSlot, null, 324, null);
    public static final SliderSetting wardrobeSlotNessieSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Nessie Spawn Slot", null, 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWardrobeBossSlot, null, 324, null);
    public static final SliderSetting setupSlotWormAttackSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0.0, "Worm Attack Slot", "Used once worm cap is reached", 0.0, 27.0, 0, null, (Function0) FishingSettingsPredicates::hideWormAttackSlot, null, 320, null);
    public static final TextSetting petOnReelSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, "", "Pet To Equip Before Reel", "Exact pet name; leave empty to disable. Requires fishing timer to be visible above the hook to work properly.", 0, null, null, 56, null);
    public static final String[] CURRENT_TEXT_ARRAY;
    public static final OrderableMultiSelectSetting notifyOnSpawnDelegate;
    public static final ToggleSetting altTabOnNotificationSetting = SettingCategory.invokeWithDefaults(notificationsCategory, false, "Alt-Tab On Notification", "Automatically alt-tabs when a sea creature spawns (only if the game is not focused)", (Function0) FishingSettingsPredicates::hideNotifyOnSpawn, null, 16, null);
    public static final ToggleSetting autoBaitSetting = SettingCategory.invokeWithDefaults(autoBaitCategory, false, "Auto Buy Bait", "Requires Cookie Buff, 1M+ coins and a Bait Sack in your Sack of Sacks", null, null, 24, null);
    public static final BannerSetting excludeBaitFromAutoSellSetting = SettingCategory.invokeWithDefaultsEntry(autoBaitCategory, "Exclude Bait From Auto Sell", "Bought baits are stored in your Bait Sack, so Auto Sell's Bazaar Sacks option can sell them. Lock the selected bait from selling in the Bazaar menu to keep it from being sold.", BannerSetting.BannerLevel.WARNING, null, (Function0) FishingSettingsPredicates::hideAutoBaitBanner, null, 40, null);
    public static String[] textArray;
    public static final DropdownSetting baitTypeDelegate;
    public static final ToggleSetting autoRainSetting = SettingCategory.invokeWithDefaults(autoRainCategory, false, "Auto Rain", "Automatically buys rain from Vanessa NPC", (Function0) FishingSettingsPredicates::hideNormalFishingOnly, null, 16, null);
    public static final SliderSetting rainPurchaseAmountSetting = SettingCategory.invokeWithDefaults(autoRainCategory, 10.0, "Rain Purchase Amount", null, 4.0, 15.0, 0, null, (Function0) FishingSettingsPredicates::hideRainAmount, null, 324, null);
    public static final ToggleSetting autoEaterSetting = SettingCategory.invokeWithDefaults(autoEaterCategory, false, "Auto Eater", "Automatically offers Frogcoins to the Lotus Eater while fishing at Lotus Atoll", null, null, 24, null);
    public static final ToggleSetting heatManagementSetting = SettingCategory.invokeWithDefaults(heatManagementCategory, false, "Enable Heat Management", "Drinks Water Bottles bought from the Alchemist when Heat gets high. Requires an Abiphone with the Alchemist contact", null, null, 24, null);
    public static final SliderSetting heatTriggerSetting = SettingCategory.invokeWithDefaults(heatManagementCategory, 80.0, "Heat Trigger", null, 50.0, 100.0, 0, null, (Function0) FishingSettingsPredicates::hideHeatSubSettings, null, 324, null);
    public static final SliderSetting heatBottleCountSetting = SettingCategory.invokeWithDefaults(heatManagementCategory, 3.0, "Bottle Count", null, 1.0, 5.0, 0, null, (Function0) FishingSettingsPredicates::hideHeatSubSettings, null, 324, null);
    public static final DropdownSetting pondSelectionDelegate;
    public static final SliderSetting pondEdgeThresholdSetting = SettingCategory.invokeWithDefaults(pondScanningCategory, 2.0, "Pond Edge Threshold", null, 0.0, 5.0, 0, null, (Function0) FishingSettingsPredicates::hidePondSubSettings, null, 324, null);
    public static final SliderSetting maximumRotationDistanceAllowedSetting = SettingCategory.invokeWithDefaults(pondScanningCategory, 10.0, "Maximum Rotation Distance", "Maximum rotation distance allowed before rotating back to the pond", 5.0, 20.0, 0, null, (Function0) FishingSettingsPredicates::hidePondSubSettings, null, 320, null);
    public static final ToggleSetting randomizeAimSetting = SettingCategory.invokeWithDefaults(pondScanningCategory, true, "Randomize Aim", "Disabling this is not recommended unless necessary", null, null, 24, null);
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
    public static final List FISHING_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Fishing Stats", null, (Function0) FishingSettingsPredicates::isShowHudEnabled, null, FishingSettingsPredicates.HUD_COMPOSABLE_CONTENT, 10, null));
    public static final ToggleSetting highlightCurrentTargetSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight Current Target", null, null, null, 28, null);
    public static final ToggleSetting highlightAllTargetsSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight All Targets", null, null, null, 28, null);
    public static final ToggleSetting fishingRodPredictionSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Show Fishing Rod Prediction", null, null, null, 28, null);
    public static final ColorSetting fishingRodPredictionTracerColorSetting = SettingCategory.invokeWithDefaultsExtra(visualsCategory, new Color(13369497), "Rod Prediction Tracer Color", null, (Function0) FishingSettingsPredicates::hideRodPredictionColors, null, 20, null);
    public static final ColorSetting fishingRodPredictionHitColorSetting = SettingCategory.invokeWithDefaultsExtra(visualsCategory, new Color(13369446), "Rod Prediction Hit Color", null, (Function0) FishingSettingsPredicates::hideRodPredictionColors, null, 20, null);
    public static final ToggleSetting highlightHotspotRingsSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight Hotspot Rings", null, null, null, 28, null);
    public static final ToggleSetting highlightThunderRingsSetting = SettingCategory.invokeWithDefaults(visualsCategory, true, "Highlight Thunder Rings", null, null, null, 28, null);
    public static final BannerSetting itemUsageSetting = SettingCategory.invokeWithDefaultsEntry(miscCategory, "Item Usage", "You can put Totem of Corruption, Flare, Umberella, Power Orb and Black Hole in the hotbar and the macro will use them automatically based on your settings and the situation", null, null, null, null, 60, null);
    public static final ToggleSetting disablePowerOrbAfterReelingInSetting = SettingCategory.invokeWithDefaults(miscCategory, false, "Disable Power Orb After Reeling In", null, (Function0) FishingSettingsPredicates::hideNormalFishingOnly, null, 20, null);
    public static final SliderSetting dontPutPowerOrbIfMobHasLowerHPSetting = SettingCategory.invokeWithDefaults(miscCategory, 100000.0, "Power Orb HP Threshold", "Does not use a Power Orb when the target's HP is below this value", 0.0, 1000000.0, -4, null, (Function0) FishingSettingsPredicates::hidePowerOrbHpThreshold, null, 320, null);
    public static final ToggleSetting disablePowerOrbOnBossSpawnSetting = SettingCategory.invokeWithDefaults(miscCategory, false, "Disable Power Orb On Boss Spawn", null, (Function0) FishingSettingsPredicates::hideNormalBarnHotspotCombatSetting, null, 20, null);
    public static final SliderSetting antiStuckDelayDelegate;
    public static final ToggleSetting antiAfkSetting = SettingCategory.invokeWithDefaults(miscCategory, true, "Anti-AFK", "Disabling this is not recommended unless necessary", null, null, 24, null);
    public static final SliderSetting recastDelaySetting = SettingCategory.invokeWithDefaults(miscCategory, 150.0, "Recast Delay", "Delay before recasting the fishing rod (ms)", 0.0, 1000.0, 0, null, null, null, 448, null);
    public static final ActionSetting resetProfitCalculatorSetting = SettingCategory.invokeWithDefaultsAlt(miscCategory, (Function0) FishingSettingsPredicates::updateProfit, "Reset Profit Calculator", null, null, null, null, 60, null);
    public static final ToggleSetting lavaWormFinderSetting = SettingCategory.invokeWithDefaults(miscCategory, false, "Lava Worm Spot Finder", "Scans Crystal Hollows for lava blocks and highlights them", (Function0) FishingSettingsPredicates::hideWormSubSettings, null, 16, null);
    public static final ToggleSetting galateaEntityHiderSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Sawyer NPC and Booster Info at South Reaches", "Hides entities interrupting combat with Stridersurfer. Requires reentering the world to disable it.", null, null, 24, null);
    public static final SliderSetting fallDownPosXSetting = SettingCategory.invokeWithDefaults(miscCategory, 0.0, "Fall Down Pos X", null, -1000.0, 1000.0, 1, null, (Function0) FishingSettingsPredicates::alwaysTrue, null, 324, null);
    public static final SliderSetting fallDownPosYSetting = SettingCategory.invokeWithDefaults(miscCategory, 0.0, "Fall Down Pos Y", null, -1000.0, 1000.0, 1, null, (Function0) FishingSettingsPredicates::alwaysTrue, null, 324, null);
    public static final SliderSetting fallDownPosZSetting = SettingCategory.invokeWithDefaults(miscCategory, 0.0, "Fall Down Pos Z", null, -1000.0, 1000.0, 1, null, (Function0) FishingSettingsPredicates::alwaysTrue, null, 324, null);

    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(MacroState.STARTING);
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
    public static final BowWeaponHandler activeComponent = new BowWeaponHandler(new BowWeaponHandler.BowWeaponSettings((Function0) FishingSettingsPredicates::alwaysTrue, (Function0) FishingSettingsPredicates::alwaysFalse));
    public static final StraightLineWeaponHandler activeCombatHelper = new StraightLineWeaponHandler(new StraightLineWeaponHandler.StraightLineWeaponSettings(15.0, 0.0, true, false));
    public static final StrafeCombatStrategy strafeCombatStrategy = new StrafeCombatStrategy(null, 1, null);
    public static final MoodyGrappleshotController fishingGrappleshot = new MoodyGrappleshotController("fishing-grappleshot", 4.0, (Function0) FishingMacroFeature::resolveFishingMacro);
    public static final Set TRACKED_SET;

    static {
        String[] fishingTypeOptions = new String[]{"Normal", "Barn", "Trophy", "Worm", "Stridersurfer", "Hotspot/Wormhole"};
        fishingTypeDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Fishing Type", null, fishingTypeOptions, null, null, 52, null);
        String[] hotspotTargetOptions = new String[]{"Hotspots", "Wormholes"};
        hotspotChangerTargetDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Hotspot Changer Target", null, hotspotTargetOptions, (Function0) FishingSettingsPredicates::hideHotspotChanger, null, 36, null);
        String[] hotspotPositionOptions = new String[]{"On the surface", "Under the water"};
        hotspotChangerPositionDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Hotspot Changer Position", null, hotspotPositionOptions, (Function0) FishingSettingsPredicates::hideHotspotChanger, null, 36, null);
        String[] trashBookNames = new String[]{"Charm", "Corruption", "Frail", "Magnet", "Spiked Hook"};
        dropTrashEnchantedBooksDelegate = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.listOf(trashBookNames), "Drop Trash Enchanted Books", "Item display names to consider as trash", 0, 0, (Function0) FishingSettingsPredicates::hideTrashSubSettings, null, 88, null);
        String[] attackConditionOptions = new String[]{"Before Despawn", "Threshold Reached", "Despawn OR Threshold", "Despawn AND Threshold"};
        barnFishingAttackConditionsDelegate = SettingCategory.invokeWithDefaultsExtra(barnFishingCategory, 0, "Attack Conditions", "Sea creatures despawn after 5 minutes. The threshold is the sea creature count.", attackConditionOptions, (Function0) FishingSettingsPredicates::hideBarnSubSettings, null, 32, null);
        notEnoughManaRetryDelayDelegate = SettingCategory.invokeWithDefaults(barnFishingCategory, 5.0, "Not Enough Mana Retry Delay", "How long to wait before retrying after running out of mana while teleporting back to the fishing spot", 1.0, 10.0, 0, DurationUnit.SECONDS, (Function0) FishingSettingsPredicates::hideBarnSubSettings, null, 256, null);
        trophyMinimumWaitTimeDelegate = SettingCategory.invokeWithDefaults(trophyFishingCategory, 0.0, "Minimum Wait Time", "How long to wait before reeling in a trophy fish (useful for catching Slugfish)", 0.0, 21.0, 0, DurationUnit.SECONDS, (Function0) FishingSettingsPredicates::hideTrophySubSettings, null, 256, null);
        wormFishingAttackConditionsDelegate = SettingCategory.invokeWithDefaultsExtra(wormFishingCategory, 0, "Attack Conditions", null, attackConditionOptions, (Function0) FishingSettingsPredicates::hideWormAttackConditions, null, 36, null);
        String[] lootShareModes = new String[]{"None", "Killer", "Share"};
        lootShareModeDelegate = SettingCategory.invokeWithDefaultsExtra(wormFishingCategory, 0, "Loot Share Mode", "The macro will only attack once using the weapon of your choice\nA low damage weapon with the highest Cleave enchant level is recommended", lootShareModes, (Function0) FishingSettingsPredicates::hideWormSubSettings, null, 32, null);
        stridersurferFishingAttackConditionsDelegate = SettingCategory.invokeWithDefaultsExtra(stridersurferFishingCategory, 1, "Attack Conditions", null, attackConditionOptions, (Function0) FishingSettingsPredicates::hideStridersurferSubSettings, null, 36, null);
        String[] weaponTypeOptions = new String[]{"Melee", "Wither Impact", "Ability", "Bow", "Flaming Flay/Soul Whip"};
        weaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(combatCategory, 0, "Weapon Type", null, weaponTypeOptions, null, null, 52, null);
        TEXT_ARRAY = new String[]{"Wiki Tiki", "Lord Jawbus", "Titanoboa", "Thunder", "Vanquisher", "The Loch Emperor"};
        forceAttackSeaCreaturesDelegate = SettingCategory.invokeWithDefaultsAlt(combatCategory, new int[0], "Force Attack Sea Creatures", "Select sea creatures you want to attack every time they spawn", TEXT_ARRAY, CollectionsKt.listOf(new IconSource("fishing")), null, null, 96, null);
        ACTIVE_TEXT_ARRAY = new String[]{"Switch Back", "Thunder", "Vanquisher", "Lord Jawbus", "Titanoboa", "Wiki Tiki", "Reindrake", "Nessie", "Worm Attack"};
        loadoutSwapsDelegate = SettingCategory.invokeWithDefaultsAlt(setupSwapperCategory, new int[0], "Use Loadout For", "Selected entries use loadouts (slots 1-27); unselected entries use wardrobe slots (1-18).", ACTIVE_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("fishing")), (Function0) FishingSettingsPredicates::hideWardrobeFishing, null, 64, null);
        CURRENT_TEXT_ARRAY = new String[]{"Vanquisher", "Lord Jawbus", "Thunder", "Titanoboa", "Wiki Tiki", "Reindrake", "Nessie"};
        notifyOnSpawnDelegate = SettingCategory.invokeWithDefaultsAlt(notificationsCategory, CollectionsKt.toIntArray(CollectionsKt.toList(ArraysKt.getIndices(CURRENT_TEXT_ARRAY))), "Notify On Spawn", null, CURRENT_TEXT_ARRAY, CollectionsKt.listOf(new IconSource("fishing")), (Function0) FishingSettingsPredicates::hideNotifyOnSpawn, null, 68, null);
        textArray = new String[]{"Fish Bait", "Blessed Bait", "Carrot Bait", "Corrupted Bait", "Dark Bait", "Frozen Bait", "Glowy Chum Bait", "Golden Bait", "Hot Bait", "Hotspot Bait", "Ice Bait", "Light Bait", "Minnow Bait", "Shark Bait", "Spiked Bait", "Spooky Bait", "Treasure Bait", "Whale Bait", "Wooden Bait", "Worm Bait"};
        baitTypeDelegate = SettingCategory.invokeWithDefaultsExtra(autoBaitCategory, 0, "Bait Type", null, textArray, null, null, 52, null);
        String[] pondSelectionOptions = new String[]{"Automatic", "Player's rotation", "Looking point"};
        pondSelectionDelegate = SettingCategory.invokeWithDefaultsExtra(pondScanningCategory, 0, "Pond Selection", "Controls where the macro looks when casting", pondSelectionOptions, null, null, 48, null);
        antiStuckDelayDelegate = SettingCategory.invokeWithDefaults(miscCategory, 30.0, "Anti-Stuck Delay", "How long before recasting a stuck fishing rod", 4.0, 60.0, 0, DurationUnit.SECONDS, null, null, 384, null);
        ITEMS = CollectionsKt.listOf("Boosters", "Sawyer", "Backwater Bayou");
        TRACKED_SET = SetsKt.setOf(MacroState.POSITION_CENTER, MacroState.STARTING, MacroState.AWAITING, MacroState.WAITING_FOR_ENTITY, MacroState.TAPPING_WITH_ROD);
    }

    public FishingMacroFeature() { super("Fishing Macro", FishingModule.INSTANCE, null, 0L, 12, null); }

    public final int getFishingType() { return ((Number) fishingTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue(); }
    public final void setFishingType(int idx) { fishingTypeDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[0], idx); }
    public final boolean getSneakWhileFishing() { return (Boolean) sneakWhileFishingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }
    public final boolean getSwimUpForAir() { return (Boolean) swimUpForAirSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    public final boolean getTeleportOutOfPool() { return (Boolean) teleportOutOfPoolSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    public final boolean getUseBlackHole() { return (Boolean) useBlackHoleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    public final void setUseBlackHole(boolean flag) { useBlackHoleSetting.setValueDelegate(this, DELEGATED_PROPERTIES[4], flag); }
    public final Number getUseAxeOnMobsBelowHp() { return (Number) useAxeOnMobsBelowHpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    public final List getExcludedBlackHoleMobs() { return (List) excludedBlackHoleMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    public final int getHotspotChangerTarget() { return ((Number) hotspotChangerTargetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue(); }
    public final int getHotspotChangerPosition() { return ((Number) hotspotChangerPositionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue(); }
    public final MinMaxValue getHotspotChangeDelay() { return (MinMaxValue) hotspotChangeDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
    public final boolean getCatchGoldenFish() { return (Boolean) catchGoldenFishSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]); }
    public final Number getGoldenFishPredictionDistance() { return (Number) goldenFishPredictionDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]); }
    public final boolean getTrashRemoval() { return (Boolean) trashRemovalSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    public final List getCustomTrashItems() { return (List) customTrashItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]); }
    public final List getDropTrashEnchantedBooks() { return (List) dropTrashEnchantedBooksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }
    public final boolean getTrophyJumpOnReel() { return (Boolean) trophyJumpOnReelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]); }
    NamedSettingOption getConfiguredReturnBackRoute() { return (NamedSettingOption) configuredReturnBackRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]); }
    public final int getBarnFishingAttackConditions() { return ((Number) barnFishingAttackConditionsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18])).intValue(); }
    public final Number getBarnFishingScThreshold() { return (Number) barnFishingScThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]); }
    public final Number getNotEnoughManaRetryDelay() { return (Number) notEnoughManaRetryDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]); }
    public final Number getTrophyMinimumWaitTime() { return (Number) trophyMinimumWaitTimeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]); }
    public final int getWormFishingAttackConditions() { return ((Number) wormFishingAttackConditionsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22])).intValue(); }
    public final Number getWormFishingScThreshold() { return (Number) wormFishingScThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]); }
    public final int getLootShareMode() { return ((Number) lootShareModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24])).intValue(); }
    public final int getStridersurferFishingAttackConditions() { return ((Number) stridersurferFishingAttackConditionsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25])).intValue(); }
    public final Number getStridersurferFishingScThreshold() { return (Number) stridersurferFishingScThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]); }
    public final int getWeaponType() { return ((Number) weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27])).intValue(); }
    public final void setWeaponType(int idx) { weaponTypeDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[27], idx); }
    public final Number getForceFlayOnMobsHPAbove() { return (Number) forceFlayOnMobsHPAboveSetting.getValueDelegate(this, DELEGATED_PROPERTIES[28]); }
    public final Number getSwitchFromFlayBelowHP() { return (Number) switchFromFlayBelowHPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[29]); }
    public final Number getWeaponSlot() { return (Number) weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[30]); }
    public final Number getAttackDelay() { return (Number) attackDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[31]); }
    public final Number getCombatRotationDurationMultiplier() { return (Number) combatRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[32]); }
    public final boolean getUseRodForAttacking() { return (Boolean) useRodForAttackingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[33]); }
    public final boolean getAttackSquids() { return (Boolean) attackSquidsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[34]); }
    public final boolean getPullBlazesWithGrappleshot() { return (Boolean) pullBlazesWithGrappleshotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[35]); }
    public final boolean getUseEtherwarpForDodgingThunder() { return (Boolean) useEtherwarpForDodgingThunderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[36]); }
    public final int[] getForceAttackSeaCreatures() { return (int[]) forceAttackSeaCreaturesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[37]); }
    public final boolean getIgnoreTargetsInLava() { return (Boolean) ignoreTargetsInLavaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[38]); }
    public final boolean getDontAttackAfterReelingIn() { return (Boolean) dontAttackAfterReelingInSetting.getValueDelegate(this, DELEGATED_PROPERTIES[39]); }
    public final boolean getDontAttackAfterTakingDamage() { return (Boolean) dontAttackAfterTakingDamageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[40]); }
    public final Number getDontAttackMobsWithLowerHP() { return (Number) dontAttackMobsWithLowerHPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[41]); }
    public final boolean getWaitForReeledInTargetToLand() { return (Boolean) waitForReeledInTargetToLandSetting.getValueDelegate(this, DELEGATED_PROPERTIES[42]); }
    public final Number getDontMoveAfterReelingInFor() { return (Number) dontMoveAfterReelingInForSetting.getValueDelegate(this, DELEGATED_PROPERTIES[43]); }
    public final boolean getAvoidMovementWhileTargetIsReachable() { return (Boolean) avoidMovementWhileTargetIsReachableSetting.getValueDelegate(this, DELEGATED_PROPERTIES[44]); }
    int[] getLoadoutSwaps() { return (int[]) loadoutSwapsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[45]); }
    public final Number getWardrobeSlotFishing() { return (Number) wardrobeSlotFishingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[46]); }
    public final Number getWardrobeSlotThunder() { return (Number) wardrobeSlotThunderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[47]); }
    public final Number getWardrobeSlotVanquisher() { return (Number) wardrobeSlotVanquisherSetting.getValueDelegate(this, DELEGATED_PROPERTIES[48]); }
    public final Number getWardrobeSlotLordJawbus() { return (Number) wardrobeSlotLordJawbusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[49]); }
    public final Number getWardrobeSlotTitanoboa() { return (Number) wardrobeSlotTitanoboaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[50]); }
    public final Number getWardrobeSlotWikiTiki() { return (Number) wardrobeSlotWikiTikiSetting.getValueDelegate(this, DELEGATED_PROPERTIES[51]); }
    public final Number getWardrobeSlotReindrake() { return (Number) wardrobeSlotReindrakeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[52]); }
    public final Number getWardrobeSlotNessie() { return (Number) wardrobeSlotNessieSetting.getValueDelegate(this, DELEGATED_PROPERTIES[53]); }
    public final Number getSetupSlotWormAttack() { return (Number) setupSlotWormAttackSetting.getValueDelegate(this, DELEGATED_PROPERTIES[54]); }
    public final String getPetOnReel() { return (String) petOnReelSetting.getValueDelegate(this, DELEGATED_PROPERTIES[55]); }
    int[] getNotifyOnSpawn() { return (int[]) notifyOnSpawnDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[56]); }
    public final boolean getAltTabOnNotification() { return (Boolean) altTabOnNotificationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[57]); }
    public final boolean getAutoBait() { return (Boolean) autoBaitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[58]); }
    public final void setAutoBait(boolean flag) { autoBaitSetting.setValueDelegate(this, DELEGATED_PROPERTIES[58], flag); }
    public final int getBaitType() { return ((Number) baitTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[59])).intValue(); }
    public final boolean getAutoRain() { return (Boolean) autoRainSetting.getValueDelegate(this, DELEGATED_PROPERTIES[60]); }
    public final Number getRainPurchaseAmount() { return (Number) rainPurchaseAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[61]); }
    public final boolean getAutoEater() { return (Boolean) autoEaterSetting.getValueDelegate(this, DELEGATED_PROPERTIES[62]); }
    public final boolean getHeatManagement() { return (Boolean) heatManagementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[63]); }
    public final Number getHeatTrigger() { return (Number) heatTriggerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[64]); }
    public final Number getHeatBottleCount() { return (Number) heatBottleCountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[65]); }
    public final int getPondSelection() { return ((Number) pondSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[66])).intValue(); }
    public final void setPondSelection(int idx) { pondSelectionDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[66], idx); }
    public final Number getPondEdgeThreshold() { return (Number) pondEdgeThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[67]); }
    public final Number getMaximumRotationDistanceAllowed() { return (Number) maximumRotationDistanceAllowedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[68]); }
    public final boolean getRandomizeAim() { return (Boolean) randomizeAimSetting.getValueDelegate(this, DELEGATED_PROPERTIES[69]); }
    public final boolean getShowHud() { return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[70]); }
    public final boolean getHighlightCurrentTarget() { return (Boolean) highlightCurrentTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[71]); }
    public final boolean getHighlightAllTargets() { return (Boolean) highlightAllTargetsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[72]); }
    public final boolean getFishingRodPrediction() { return (Boolean) fishingRodPredictionSetting.getValueDelegate(this, DELEGATED_PROPERTIES[73]); }
    public final Color getFishingRodPredictionTracerColor() { return (Color) fishingRodPredictionTracerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[74]); }
    public final Color getFishingRodPredictionHitColor() { return (Color) fishingRodPredictionHitColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[75]); }
    public final boolean getHighlightHotspotRings() { return (Boolean) highlightHotspotRingsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[76]); }
    public final boolean getHighlightThunderRings() { return (Boolean) highlightThunderRingsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[77]); }
    public final boolean getDisablePowerOrbAfterReelingIn() { return (Boolean) disablePowerOrbAfterReelingInSetting.getValueDelegate(this, DELEGATED_PROPERTIES[78]); }
    public final Number getDontPutPowerOrbIfMobHasLowerHP() { return (Number) dontPutPowerOrbIfMobHasLowerHPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[79]); }
    public final boolean getDisablePowerOrbOnBossSpawn() { return (Boolean) disablePowerOrbOnBossSpawnSetting.getValueDelegate(this, DELEGATED_PROPERTIES[80]); }
    public final Number getAntiStuckDelay() { return (Number) antiStuckDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[81]); }
    public final boolean getAntiAfk() { return (Boolean) antiAfkSetting.getValueDelegate(this, DELEGATED_PROPERTIES[82]); }
    public final Number getRecastDelay() { return (Number) recastDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[83]); }
    public final boolean getLavaWormFinder() { return (Boolean) lavaWormFinderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[85]); }
    public final boolean getGalateaEntityHider() { return (Boolean) galateaEntityHiderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[86]); }
    public final Number getFallDownPosX() { return (Number) fallDownPosXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[87]); }
    public final void setFallDownPosX(Number number) { fallDownPosXSetting.setValueDelegate(this, DELEGATED_PROPERTIES[87], number); }
    public final Number getFallDownPosY() { return (Number) fallDownPosYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[88]); }
    public final void setFallDownPosY(Number number) { fallDownPosYSetting.setValueDelegate(this, DELEGATED_PROPERTIES[88], number); }
    public final Number getFallDownPosZ() { return (Number) fallDownPosZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[89]); }
    public final void setFallDownPosZ(Number number) { fallDownPosZSetting.setValueDelegate(this, DELEGATED_PROPERTIES[89], number); }

    public final MacroState getMacroState() { return (MacroState) ((State) mutableState).getValue(); }
    public final void setMacroStateValue(MacroState state) { mutableState.setValue(state); }
    void handleMacroState(MacroState state) { mutableState.setValue(state); }
    public final BlockPos getTargetPos() { return targetPos; }
    public final BlockPos getActiveTargetPos() { return activeTargetPos; }
    public final void setActiveTargetPos(BlockPos pos) { activeTargetPos = pos; }
    public final Rotation getRotation() { return rotation; }
    public final void setRotation(Rotation targetRotation) { rotation = targetRotation; }
    public final Vec3 getTargetPosition() { return targetPosition; }
    public final void setTargetPosition(Vec3 vec) { targetPosition = vec; }
    public final Vec3 getActiveTargetPosition() { return activeTargetPosition; }
    public final Instant getLastTriggeredAt() { return lastTriggeredAt; }
    public final void setLastTriggeredAt(Instant instant) { lastTriggeredAt = instant; }
    public final Instant getActiveLastTriggeredAt() { return activeLastTriggeredAt; }
    public final Instant getCurrentLastTriggeredAt() { return currentLastTriggeredAt; }
    public final void setCurrentLastTriggeredAt(Instant instant) { currentLastTriggeredAt = instant; }
    public final int getCounter() { return counter; }
    public final void setCounter(int idx) { counter = idx; }
    public final int getActiveCounter() { return activeCounter; }
    public final void setActiveCounter(int idx) { activeCounter = idx; }
    public final boolean isActive() { return active; }
    public final void setActive(boolean flag) { active = flag; }
    public final Set getTrackedSet() { return trackedSet; }
    public final String[] getTEXT_ARRAY() { return TEXT_ARRAY; }
    public final String[] getTextArray() { return textArray; }
    public final double getFishingMacro() { return trophiesCaughtStat.getDistancePrimary(); }
    public final void setFishingMacro(int idx) { trophiesCaughtStat.applyDistance((double) idx); }
    public final double getFishingMacroNow() { return seaCreaturesKilledStat.getDistancePrimary(); }
    public final int getFishingMacroSafe() { return (int) seaCreaturesKilledStat.getDistance(); }
    public final void setFishingMacroNow(int idx) { seaCreaturesKilledStat.applyDistance((double) idx); }
    public final void setText(String str) { NebulaChatLogger.logText(this.getMacroName(), str); }
    public final boolean isFishingMode(FishingMode mode) { return this.getFishingType() == mode.ordinal(); }
    public final String getWormhole() { return this.getHotspotChangerTarget() == 1 ? "wormhole" : "hotspot"; }
    public static final double resolveFishingMacro() { return INSTANCE.getCombatRotationDurationMultiplier().doubleValue(); }
    public final BlockPos getBlockPos() { return FishingMacroHelpers.getFallDownBlockPos(this); }
    public final String getText() { return FishingMacroHelpers.getModeDisplayName(this); }
    public final boolean shouldFishingMacroSafe() { return this.isFishingMode(FishingMode.STRIDERSURFER) && Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "South Reaches"); }
    public final void setFishingMacroAlt(long delayMs) { cooldownTimer.setBaseDuration(DurationKt.toDuration(delayMs, DurationUnit.MILLISECONDS)); cooldownTimer.reset(); }
    void handleFishingMacro(long val) { activeMutableState.setValue(val); }
    void handleFishingMacroNow(long val) { currentMutableState.setValue(val); }

    public final void stopIdleLookHandle() {
        if (component != null) {
            component.stop();
            component = null;
        }
    }

    void updateFishingMacroCore() { this.stopIdleLookHandle(); }

    public final void stopActiveRotationHandle() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
            rotationHandle = null;
        }
    }

    void updateFishingMacroFull() { this.stopActiveRotationHandle(); }
    public final void adjustActiveTargetBelowAir() { FishingMacroHelpers.updateFishingMacroStrict(this); }
    void updateFishingMacroStrict() { FishingMacroHelpers.updateFishingMacroStrict(this); }
    public final void onHotspotMismatch() { FishingMacroHelpers.executeFishingMacroNative(this); }
    final void executeFishingMacroNative() { FishingMacroHelpers.executeFishingMacroNative(this); }
    final void executeFishingMacroNative(PredictedHotspotOverlay.RadarSignalPacket signal) { FishingMacroHelpers.executeFishingMacroNative(this, signal); }
    final void executeFishingMacroNative(FishingHotspotPredictor.PredictionResult.Found found, PredictedHotspotOverlay.RadarSignalPacket signal) { FishingMacroHelpers.executeFishingMacroNative(this, found, signal); }
    final void executeFishingMacroNativeNow() { FishingMacroHelpers.executeFishingMacroNativeNow(this); }
    public final void executeFishingMacroNativeSafe() { FishingMacroHelpers.executeFishingMacroNativeSafe(this); }
    public final void executeFishingMacroNativeAlt(MacroState macroState, Long delayMs) { FishingMacroHelpers.executeFishingMacroNativeAlt(this, macroState, delayMs); }
    public final boolean checkFishingMacroNative(Vec3 vec, boolean resetFroggles) { return FishingMacroHelpers.checkFishingMacroNative(this, vec, resetFroggles); }
    public final boolean triggerRightClickIfReady() { return FishingMacroHelpers.shouldFishingMacroMain(this); }
    boolean shouldFishingMacroMain() { return FishingMacroHelpers.shouldFishingMacroMain(this); }
    void handleBlockPos(BlockPos pos, PathfindingEngine.Settings settings) { FishingMacroHelpers.handleBlockPos(this, pos, settings); }
    boolean canFishingMacro(int creatureCount, int requiredCount) { return FishingMacroTasks.canFishingMacro(this, creatureCount, requiredCount); }
    public final boolean isFishingMacro() { return FishingMacroTasks.isFishingMacro(this); }
    boolean isFishingMacroCached() { return FishingMacroTasks.isFishingMacroCached(this); }
    public final boolean isLivingEntity(LivingEntity target, CombatStrategy strategy) { return FishingMacroHelpers.isLivingEntity(this, target, strategy); }
    public final void matchesText(String str, int idx) { FishingMacroTasks.matchesText(this, str, idx); }
    public final String getTextNow() { return FishingMacroHelpers.getTextNow(this); }
    WarpRoute resolveWarpRoute() { return FishingMacroHelpers.resolveWarpRoute(this); }
    void updateFishingMacro() { FishingMacroTasks.updateFishingMacro(this); }
    void updateFishingMacroMain() { FishingMacroTasks.updateFishingMacroMain(this); }
    void updateFishingMacroSecondary() { FishingMacroTasks.updateFishingMacroSecondary(this); }
    void updateFishingMacroDetail() { FishingMacroTasks.updateFishingMacroDetail(this); }
    void updateFishingMacroCustom() { FishingMacroTasks.updateFishingMacroCustom(this); }
    void updateFishingMacroRelaxed() { FishingMacroTasks.updateFishingMacroRelaxed(this); }
    void updateFishingMacroCached() { FishingMacroTasks.updateFishingMacroCached(this); }
    void updateFishingMacroActive() { FishingMacroTasks.updateFishingMacroActive(this); }
    void updateFishingMacroHelper() { FishingMacroTasks.updateFishingMacroHelper(this); }
    void updateFishingMacroSafe() { FishingMacroHelpers.updateFishingMacroSafe(this); }
    void updateFishingMacroPass() { FishingMacroHelpers.updateFishingMacroPass(this); }
    void updateFishingMacroQuick() { FishingMacroHelpers.updateFishingMacroQuick(this); }
    void updateFishingMacroAgain() { FishingMacroHelpers.updateFishingMacroAgain(this); }

    public static final CharSequence formatCharSequence(String str) { return FishingMacroTasks.formatCharSequence(str); }
    public static final CharSequence formatCharSequenceAlt(LivingEntity entity) { return entity.getId() + "@" + NebulaRuntime.resolveTextEntry(entity.position()); }
    public static final Unit handleText(String str) { return FishingMacroHelpers.handleText(str); }
    public static final Unit handleTextNow(String str) { return FishingMacroHelpers.handleTextNow(str); }
    public static final void handleLivingEntity(LivingEntity entity) { FishingMacroHelpers.handleLivingEntity(entity); }
    public static final void handleLivingEntity(boolean useAbility, boolean lootShare, boolean returnToSpot, LivingEntity entity) { FishingMacroHelpers.handleLivingEntity(useAbility, lootShare, returnToSpot, entity); }
    public static final void handleLivingEntityNow(LivingEntity entity) { SeaCreatureCombatManager.INSTANCE.setLivingEntity(entity); }
    public static final void handleClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket packet) { FishingMacroTasks.handleClientboundLevelParticlesPacket(packet); }
    public static final void handleRotation(Rotation aimRotation, BlockPos pos) { FishingMacroHelpers.handleRotation(aimRotation, pos); }
    public static final void handleArrivedAt(boolean flag) { FishingMacroHelpers.handleArrivedAt(flag); }
    public static void handleFishingMacroFeature(FishingMacroFeature macro, MacroState state, Long delayMs, int mask, Object marker) { FishingMacroHelpers.handleFishingMacroFeature(macro, state, delayMs, mask, marker); }
    public static boolean canFishingMacroFeature(FishingMacroFeature macro, Vec3 vec, boolean resetFroggles, int mask, Object marker) { return FishingMacroHelpers.canFishingMacroFeature(macro, vec, resetFroggles, mask, marker); }
    public static final void updateFishingMacroNow() { INSTANCE.setText("Pond aim failed, retrying"); }
    public static final void updateFishingMacroFast() { FishingMacroHelpers.updateFishingMacroFast(); }
    public static final void updateFishingMacroAlt() { FishingMacroHelpers.updateFishingMacroAlt(); }
    public static final Unit updateFishingMacroInternal() { return FishingMacroTasks.updateFishingMacroInternal(); }
    public static final Unit updateProfit() { return FishingSettingsPredicates.updateProfit(); }
    static final Unit updateFishingMacroPrimary() { return FishingMacroHelpers.updateFishingMacroPrimary(); }
    static final Unit updateFishingMacroLocal() { return FishingCastAndAimHelper.releaseJumpKey(); }
    public static final void updateFishingMacroDirect() { if (INSTANCE.getMacroState() == MacroState.COME_BACK) { INSTANCE.executeFishingMacroNativeAlt(MacroState.POSITION_CENTER, 250L); } }
    public static final void updateFishingMacroNext() { if (INSTANCE.getMacroState() == MacroState.TAPPING_WITH_ROD) { handleFishingMacroFeature(INSTANCE, MacroState.ATTACKING, null, 2, null); } }
    public static final Unit updateFishingMacroOnce() { nextActive = false; return Unit.INSTANCE; }
    public static final Unit updateFishingMacroStep() { CombatWeaponHelper.INSTANCE.canHandleEntry(FishingGearSlot.FLAY, true); return Unit.INSTANCE; }

    @Override public SettingCategory getSettingCategory() { return mainCategory; }
    @Override public List getFeatureSettings() { return FISHING_STATS; }
    @Override public KeybindSetting getToggleKeybind() { return toggleFishingMacroSetting; }
    @Override public MacroTravelSettings getTravelConfig() { return travelController; }
    @Override public String getNoReturnReason() { return SELECT_A_CUSTOM; }
    @Override public AreaRequirement getOverlayHud() { return FishingMacroTasks.getOverlayHud(this); }
    @Override public NamedSettingOption getTargetLocation() { return FishingMacroTasks.getTargetLocation(this); }
    @Override public HealingPolicy getActiveRoute() { return this.getMacroState() == MacroState.ATTACKING && !FishingFlarePlacerTask.INSTANCE.isRunning() ? healingSettings.getHealingPolicy() : null; }
    @Override public boolean onEnable() { return FishingMacroHelpers.onEnable(this); }
    @Override public void onDisable() { FishingMacroHelpers.onDisable(this); }
    @Override public void onSchedulerBreakStart() { this.onDisable(); }
    @Override public void onFullPause() { this.resetTransientState(); }
    @Override public void resetTransientState() { FishingMacroHelpers.resetTransientState(this); }
    @Override public boolean onFailsafeResume() { return FishingMacroHelpers.onFailsafeResume(this); }
    @Override public boolean isBusy() { return FishingMacroHelpers.isBusy(this); }
    @Override public boolean onWarp() { return true; }
    @Override public boolean onDisconnect() { return true; }
    @Override public boolean onDeath() { return !this.isFishingMode(FishingMode.HOTSPOT_WORMHOLE); }
    @Override public void onReturned() { FishingMacroHelpers.onReturned(this); }
    @Override public boolean shouldReturnBack() { return this.getMacroState() == MacroState.AWAITING && !AutoBaitTask.INSTANCE.isRunning() && !AutoRainTask.INSTANCE.isRunning(); }
    @Override public boolean isInCriticalAction() { return FishingMacroHelpers.isInCriticalAction(this); }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) { FishingMacroTasks.onStart(this, start); }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) { FishingMacroTasks.onRender3DEvent(this, render3DEvent); }

    @Subscribe
    public final void onSend(PacketEvent.Send send) { FishingMacroTasks.onSend(this, send); }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) { FishingMacroTasks.onReceive(this, receive); }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) { FishingMacroHelpers.onReceiveAlt(this, receive); }

    @Subscribe
    public final void onReceiveMessageEvent(ReceiveMessageEvent receiveMessageEvent) { FishingMacroHelpers.onReceiveMessageEvent(this, receiveMessageEvent); }

    @Subscribe(priority = 100)
    public final void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent playerDeathFailsafeEvent) { FishingMacroHelpers.onPlayerDeathFailsafeEvent(this, playerDeathFailsafeEvent); }

    @Subscribe
    public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) { FishingMacroHelpers.onFailsafeAlertEvent(this, failsafeAlertEvent); }

    public static final class ConditionPredicate implements Function1 {
        public final Vec3 targetPosition;
        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) { return entity.position().distanceTo(this.targetPosition) < this.threshold; }

        @Override
        public Object invoke(Object obj) { return this.computeEntity((Entity) obj); }
    }

    public enum MacroState {
        FINDING_HOTSPOT, POSITION_CENTER, STARTING, AWAITING, WAITING_FOR_ENTITY,
        TAPPING_WITH_ROD, USING_WITHER_IMPACT, USING_FLAY_WITH_AXE, ATTACKING, DODGING_THUNDER,
        CHANGING_ARMOR, RETURNING_TO_SOUTH_REACHES_SPOT, FALL_DOWN, COME_BACK;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum FishingGearSlot {
        ROD, WEAPON, AOTVE, AXE, FLAY, FISHING_NET,
        TOTEM, UMBERELLA, POWER_ORB, FLARE, RADAR, BLACK_HOLE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum FishingMode {
        NORMAL, BARN, TROPHY, WORM, STRIDERSURFER, HOTSPOT_WORMHOLE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries getEntries() { return ENTRIES; }
    }

    public static final class PlayerFilter implements Function1 {
        public final Vec3 targetPosition;
        public final double threshold;

        public PlayerFilter(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) { return entity.position().distanceTo(this.targetPosition) < this.threshold; }

        @Override
        public Object invoke(Object obj) { return this.computeEntity((Entity) obj); }
    }

    public static final class ActivePlayerFilter implements Function1 {
        public static final ActivePlayerFilter INSTANCE = new ActivePlayerFilter();

        public final Boolean canPlayerFilter(Object obj) { return obj instanceof Player; }

        @Override
        public Object invoke(Object obj) { return this.canPlayerFilter(obj); }
    }

    public static final class ArmorStandFilter implements Function1 {
        public static final ArmorStandFilter INSTANCE = new ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) { return obj instanceof ArmorStand; }

        @Override
        public Object invoke(Object obj) { return this.canStandFilter(obj); }
    }

    public static final class AbiphoneHeatGuard {
        public static final AbiphoneHeatGuard INSTANCE = new AbiphoneHeatGuard();

        public final boolean shouldHeatGuard() { return FishingCastAndAimHelper.checkHeatGuardOnEnable(); }

        public final boolean shouldHeatGuardNow() { return FishingCastAndAimHelper.tickHeatGuard(); }
    }

    public static final class FishingRodCastGuard {
        public static final FishingRodCastGuard INSTANCE = new FishingRodCastGuard();
        public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS), DurationKt.toDuration(1, DurationUnit.SECONDS));
        public static boolean active;
        public static Boolean flag;

        public final void updateCastGuard() { FishingCastAndAimHelper.tickCastStrafe(timeoutTimer); }

        public final void updateCastGuardNow() { timeoutTimer.reset(); FishingCastAndAimHelper.clearStrafeOverride(); }

        public static final Unit onStrafePhaseElapsed() { FishingCastAndAimHelper.reverseStrafeOverride(); return Unit.INSTANCE; }

        public static final Unit onReturnStrafeElapsed() { FishingCastAndAimHelper.clearStrafeOverride(); return Unit.INSTANCE; }
    }

    public static final class GoldenFishTracker {
        public static final GoldenFishTracker INSTANCE = new GoldenFishTracker();
        public static final List ITEMS = FishingCastAndAimHelper.WORM_LAVA_CHECK_OFFSETS;

        Rotation resolveRotation(Rotation baseRotation) { return FishingCastAndAimHelper.randomizeAimJitter(baseRotation); }

        public final Rotation computeRotationNative() { return FishingCastAndAimHelper.computePondOrGoldenFishRotation(this); }

        public final Rotation getRotation() { return FishingCastAndAimHelper.findGoldenFishRotation(); }

        boolean shouldGoldenFish() { return FishingCastAndAimHelper.shouldRandomizeAimNow(); }
    }
}
