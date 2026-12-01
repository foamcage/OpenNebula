package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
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
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.slayer.AbstractSlayerMacro;
import zip.nebula.client.feature.slayer.BloodfiendSlayerFeature;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.RevenantSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.SvenSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.TarantulaSlayerFeature;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.hud.SlayerHudRenderer;
public final class SlayerMainFeature implements FeatureBase, SettingsOwner {
   public static final SlayerMainFeature INSTANCE = new SlayerMainFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Main", null, 2, null);
   public static final KeybindSetting toggleSlayerMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Toggle Slayer Macro",
      "Assign a key to toggle the Slayer Macro",
      ((kotlin.jvm.functions.Function1) boolVal -> SlayerMainFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final SettingCategory swapperCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Swapper", null, 2, null);
   public static final SettingCategory combatCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Combat", null, 2, null);
   public static final SettingCategory healingCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Healing", null, 2, null);
   public static final SettingCategory otherCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Other", null, 2, null);
   public static final MacroTravelSettings travelMode = new MacroTravelSettings(INSTANCE, ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Travel", null, 2, null));
   public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(
      otherCategory, true, "Show Stats HUD", "Show a HUD with Slayer session stats while the macro is running.", null, null, 24, null
   );
   public static final List ITEMS = CollectionsKt.listOf(
      new HudPanelEntry("Slayer Stats", ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyDetailed), ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadySecondary), SlayerMainFeature.HudContentHolder.INSTANCE.getBiHandler())
   );
   public static final ToggleSetting autoRefillArrowsSetting = SettingCategory.invokeWithDefaults(
      otherCategory, false, "Auto Refill Arrows", "Automatically refill arrows via Jax when arrow count drops below 64.", null, null, 24, null
   );
   public static final DropdownSetting arrowTypeSetting = SettingCategory.invokeWithDefaultsExtra(
      otherCategory,
      0,
      "Arrow Type",
      "Arrow type to refill via Jax.",
      ArrowQuiverRefillTask.INSTANCE.getLabelArray(),
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyDeferred),
      null,
      32,
      null
   );
   public static final ToggleSetting arrowMaterialsFromSacksSetting = SettingCategory.invokeWithDefaults(
      otherCategory,
      false,
      "Use Items From Sacks",
      "Skip buying materials on the Bazaar and fill the quiver at Jax straight from your sacks.",
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyExtended),
      null,
      16,
      null
   );
   public static final DropdownSetting changeSetupDelegate;
   public static final SliderSetting setupSlotForSpawningSetting = SettingCategory.invokeWithDefaults(
      swapperCategory, 0, "Slot for Killing Mobs", "", 0, 27, 0, null, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReady), null, 352, null
   );
   public static final SliderSetting setupSlotForKillingBossSetting = SettingCategory.invokeWithDefaults(
      swapperCategory, 0, "Slot for Killing Boss", "", 0, 27, 0, null, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyOuter), null, 352, null
   );
   public static final SliderSetting swapSetupIfHealthUnderSetting = SettingCategory.invokeWithDefaults(
      swapperCategory,
      0,
      "Swap if Health Under",
      "Swap to the specified wardrobe slot if boss' health is under the specified percentage. Set to 0 to disable.",
      0,
      100,
      0,
      null,
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyRemote),
      null,
      352,
      null
   );
   public static final SliderSetting setupSlotIfHealthUnderSetting = SettingCategory.invokeWithDefaults(
      swapperCategory, 0, "Slot if Health Under", "", 0, 27, 0, null, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyFallback), null, 352, null
   );
   public static final BannerSetting entry = SettingCategory.invokeWithDefaultsEntry(
      combatCategory, "Mobs Weapon", "Weapon used to kill regular mobs while spawning the boss.", null, null, null, null, 60, null
   );
   public static final SliderSetting killingMobsWeaponSlotSetting = SettingCategory.invokeWithDefaults(
      combatCategory, 1, "Weapon Slot for Killing Mobs", "", 1, 8, 0, null, null, null, 448, null
   );
   public static final DropdownSetting killingMobsWeaponTypeDelegate;
   public static final SliderSetting killingMobsOutOfManaWeaponSlotSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      0,
      "Mobs Out of Mana Weapon Slot",
      "Hotbar slot to swap to when out of mana for Wither Impact while killing mobs (0 = stay on Wither Impact slot).",
      0,
      8,
      0,
      null,
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyNext),
      null,
      320,
      null
   );
   public static final BannerSetting secondaryEntry = SettingCategory.invokeWithDefaultsEntry(
      combatCategory,
      "Mini Boss Weapon",
      "Weapon used to kill mini bosses. Set Mini Boss slot to 0 to fall back to the Mobs weapon.",
      null,
      null,
      null,
      null,
      60,
      null
   );
   public static final SliderSetting killingMiniBossWeaponSlotSetting = SettingCategory.invokeWithDefaults(
      combatCategory, 0, "Weapon Slot for Killing Mini Bosses", "Hotbar slot for killing mini bosses (0 = use mobs slot)", 0, 8, 0, null, null, null, 448, null
   );
   public static final DropdownSetting killingMiniBossWeaponTypeDelegate;
   public static final SliderSetting killingMiniBossOutOfManaWeaponSlotSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      0,
      "Mini Boss Out of Mana Weapon Slot",
      "Hotbar slot to swap to when out of mana for Wither Impact while killing mini bosses (0 = stay on Wither Impact slot).",
      0,
      8,
      0,
      null,
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyPending),
      null,
      320,
      null
   );
   public static final ToggleSetting targetInstantlyMiniBossesSetting = SettingCategory.invokeWithDefaults(
      combatCategory, false, "Instantly Target Mini Bosses", null, null, null, 28, null
   );
   public static final ToggleSetting killVanquishersSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      true,
      "Kill Vanquishers",
      "Fights a Vanquisher that spawns on the Crimson Isle before any other mob, for its Nether Star. Never during a boss fight: one still alive is fought once the boss is dead.",
      null,
      null,
      24,
      null
   );
   public static final BannerSetting weaponUsedToKillTheSlayerBossSetting = SettingCategory.invokeWithDefaultsEntry(
      combatCategory, "Boss Weapon", "Weapon used to kill the slayer boss.", null, null, null, null, 60, null
   );
   public static final SliderSetting killingBossWeaponSlotSetting = SettingCategory.invokeWithDefaults(
      combatCategory, 1, "Weapon Slot for Killing Boss", "", 1, 8, 0, null, null, null, 448, null
   );
   public static final DropdownSetting killingBossWeaponTypeDelegate;
   public static final SliderSetting killingBossOutOfManaWeaponSlotSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      0,
      "Boss Out of Mana Weapon Slot",
      "Hotbar slot to swap to when out of mana for Wither Impact while killing the boss (0 = stay on Wither Impact slot).",
      0,
      8,
      0,
      null,
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyCustom),
      null,
      320,
      null
   );
   public static final ToggleSetting useShurikenSetting = SettingCategory.invokeWithDefaults(
      combatCategory, false, "Use Shuriken", "Throws an Extremely Real Shuriken at your boss.", null, null, 24, null
   );
   public static final ToggleSetting autoBuyShurikensSetting = SettingCategory.invokeWithDefaults(
      combatCategory, false, "Auto Buy Shurikens", "Needs a Booster Cookie.", ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyExtra), null, 16, null
   );
   public static final SliderSetting shurikenMaxPriceSetting = SettingCategory.invokeWithDefaults(
      combatCategory, 75000, "Shuriken Max Price", null, 10000, 500000, -3, null, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyLatest), null, 324, null
   );
   public static final ToggleSetting autoTapSetting = SettingCategory.invokeWithDefaults(
      combatCategory, false, "Auto TAP", "Keeps your boss poisoned with Twilight Arrow Poison. Needs a shortbow in the hotbar.", null, null, 24, null
   );
   public static final ToggleSetting explosiveTapSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      false,
      "TAP With Explosive Arrows",
      "Shoots the ground under the boss, for a shortbow whose arrows explode: the blast poisons it.",
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyPrevious),
      null,
      16,
      null
   );
   public static final ToggleSetting tapAfterFirstHitSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      false,
      "TAP After First Hit",
      "Lets the fight hit the boss once before the poison, instead of opening with it.",
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyAlt),
      null,
      16,
      null
   );
   public static final SliderSetting reapplyTapAboveSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      50,
      "Reapply TAP Above",
      "Poisons the boss again only while it has more than this much health left. 100 never reapplies.",
      0,
      100,
      0,
      null,
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyPrimary),
      null,
      320,
      null
   );
   public static final ToggleSetting autoBuyTapSetting = SettingCategory.invokeWithDefaults(
      combatCategory, false, "Auto Buy TAP", "Needs a Booster Cookie and the Sack of Sacks.", ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyBackup), null, 16, null
   );
   public static final SliderSetting tapMaxPriceSetting = SettingCategory.invokeWithDefaults(
      combatCategory, 3000, "TAP Max Price", null, 500, 50000, -2, null, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyCached), null, 324, null
   );
   public static final BannerSetting altEntry = SettingCategory.invokeWithDefaultsEntry(
      combatCategory, "Magic Find Weapon", "Optional weapon swap at low boss health for extra Magic Find.", null, null, null, null, 60, null
   );
   public static final SliderSetting magicFindWeaponSlotSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      0,
      "Magic Find Weapon Slot",
      "Automatically swaps to weapon with Magic Find to kill the boss at certain health threshold. Set 0 to disable.",
      0,
      8,
      0,
      null,
      null,
      null,
      448,
      null
   );
   public static final SliderSetting magicFindHealthThresholdSetting = SettingCategory.invokeWithDefaults(
      combatCategory,
      20,
      "Magic Find Health Threshold",
      "Health percentage to swap to Magic Find weapon. Only works if Magic Find Weapon Slot is set to a non-zero value.",
      0,
      100,
      0,
      null,
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyLocal),
      null,
      320,
      null
   );
   public static final BannerSetting fallbackEntry = SettingCategory.invokeWithDefaultsEntry(
      combatCategory, "General Combat", "Shared combat behavior across mobs, mini bosses and the boss.", null, null, null, null, 60, null
   );
   public static final ToggleSetting oneTapModeSetting = SettingCategory.invokeWithDefaults(
      combatCategory, false, "One Tap Mode", "Move to the next target after a single hit, without waiting to kill the current one", null, null, 24, null
   );
   public static final SliderSetting rotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(
      combatCategory, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null
   );
   public static final ToggleSetting useAotvAbilitySetting = SettingCategory.invokeWithDefaults(
      combatCategory, true, "Use Teleport Ability", "Teleport to targets using Aspect of the End or Aspect of the Void", null, null, 24, null
   );
   public static final ToggleSetting fireVeilUsageSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "Use Fire Veil Ability", null, null, null, 28, null);
   public static final ToggleSetting fireVeilNearMobsSetting = SettingCategory.invokeWithDefaults(
      combatCategory, false, "Use Fire Veil Only Near Mobs", null, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyCompact), null, 20, null
   );
   public static final HealingSettings healingSettings = new HealingSettings(healingCategory, true, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyInner));
   public static final ToggleSetting healsFromInventorySetting = SettingCategory.invokeWithDefaults(
      healingCategory,
      true,
      "Heals From Inventory",
      "Lets your heal items wait in the inventory: once the items used as your boss spawns (power orbs, flares, tubas) are used, each is swapped for a heal item from your inventory, and swapped back as soon as the boss dies.",
      ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyAuxiliary),
      null,
      16,
      null
   );

   public final boolean getFireVeilNearMobs() {
      return (Boolean)fireVeilNearMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[40]);
   }

   public static final boolean shouldMainReady() {
      return INSTANCE.getChangeSetup() == 0;
   }

   public static final boolean shouldMainReadySecondary() {
      return MacroLifecycleManager.INSTANCE.getActiveMacro() instanceof AbstractSlayerMacro;
   }

   public static final boolean shouldMainReadyAlt() {
      return !INSTANCE.getAutoTap();
   }

   public final MacroTravelSettings getTravelMode() {
      return travelMode;
   }

   public static final boolean shouldMainReadyFallback() {
      return INSTANCE.getChangeSetup() == 0 || INSTANCE.getSwapSetupIfHealthUnder().intValue() == 0;
   }

   public final Number getSetupSlotIfHealthUnder() {
      return (Number)setupSlotIfHealthUnderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public final boolean getOneTapMode() {
      return (Boolean)oneTapModeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[36]);
   }

   public final Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[37]);
   }

   public final int getKillingBossWeaponType() {
      return ((Number)killingBossWeaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21])).intValue();
   }

   public final boolean getAutoRefillArrows() {
      return (Boolean)autoRefillArrowsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final Number getReapplyTapAbove() {
      return (Number)reapplyTapAboveSetting.getValueDelegate(this, DELEGATED_PROPERTIES[29]);
   }

   public static final boolean shouldMainReadyExtra() {
      return !INSTANCE.getUseShuriken();
   }

   public final Number getSetupSlotForSpawning() {
      return (Number)setupSlotForSpawningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final boolean getKillVanquishers() {
      return (Boolean)killVanquishersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }

   public final Number getMagicFindWeaponSlot() {
      return (Number)magicFindWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[33]);
   }

   public final boolean getFireVeilUsage() {
      return (Boolean)fireVeilUsageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[39]);
   }

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final boolean getArrowMaterialsFromSacks() {
      return (Boolean)arrowMaterialsFromSacksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean shouldMainReadyAuxiliary() {
      return INSTANCE.hasRequiredRole();
   }

   public final boolean getTargetInstantlyMiniBosses() {
      return (Boolean)targetInstantlyMiniBossesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   public final int getChangeSetup() {
      return ((Number)changeSetupDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
   }

   public static final boolean shouldMainReadyExtended() {
      return !INSTANCE.getAutoRefillArrows() || ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(INSTANCE.getArrowType()).getIngredient() == null;
   }

   public final boolean getTapAfterFirstHit() {
      return (Boolean)tapAfterFirstHitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
   }

   public final Number getSetupSlotForKillingBoss() {
      return (Number)setupSlotForKillingBossSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final Number getTapMaxPrice() {
      return (Number)tapMaxPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
   }


   public final boolean getAutoBuyTap() {
      return (Boolean)autoBuyTapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
   }

   public static final boolean shouldMainReadyDeferred() {
      return !INSTANCE.getAutoRefillArrows();
   }

   public static final boolean shouldMainReadyPending() {
      return INSTANCE.getKillingMiniBossWeaponSlot().intValue() == 0 || INSTANCE.getKillingMiniBossWeaponType() != 2;
   }


   public final boolean getAutoTap() {
      return (Boolean)autoTapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
   }



   public static final boolean shouldMainReadyCached() {
      return !INSTANCE.getAutoTap() || !INSTANCE.getAutoBuyTap();
   }

   public static final boolean shouldMainReadyLatest() {
      return !INSTANCE.getUseShuriken() || !INSTANCE.getAutoBuyShurikens();
   }

   public static final boolean shouldMainReadyPrevious() {
      return !INSTANCE.getAutoTap();
   }

   public final int getArrowType() {
      return ((Number)arrowTypeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public final Number getKillingBossOutOfManaWeaponSlot() {
      return (Number)killingBossOutOfManaWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
   }

   public final Number getKillingMiniBossWeaponSlot() {
      return (Number)killingMiniBossWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   public final Number getMagicFindHealthThreshold() {
      return (Number)magicFindHealthThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
   }

   public final boolean getExplosiveTap() {
      return (Boolean)explosiveTapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[27]);
   }

   public static final boolean shouldMainReadyNext() {
      return INSTANCE.getKillingMobsWeaponType() != 2;
   }


   public static final boolean shouldMainReadyPrimary() {
      return !INSTANCE.getAutoTap();
   }

   public static final boolean shouldMainReadyBackup() {
      return !INSTANCE.getAutoTap();
   }

   public static final boolean shouldMainReadyCustom() {
      return INSTANCE.getKillingBossWeaponType() != 2;
   }

   public final int getKillingMiniBossWeaponType() {
      return ((Number)killingMiniBossWeaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15])).intValue();
   }

   public final Number getKillingMobsOutOfManaWeaponSlot() {
      return (Number)killingMobsOutOfManaWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }


   public final Number getSwapSetupIfHealthUnder() {
      return (Number)swapSetupIfHealthUnderSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final boolean shouldMainReadyLocal() {
      return INSTANCE.getMagicFindWeaponSlot().intValue() == 0;
   }








   public static final boolean shouldMainReadyRemote() {
      return INSTANCE.getChangeSetup() == 0;
   }



   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public final int getKillingMobsWeaponType() {
      return ((Number)killingMobsWeaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue();
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         if (SlayerQuestTracker.INSTANCE.getRevenantHorror() == null) {
            NebulaChatLogger.processTextSecondary(
               SlayerModule.INSTANCE.getModuleName(),
               "You don't have an active Slayer quest. Please start a Slayer quest or kill mob if you've started the quest."
            );
            return Unit.INSTANCE;
         }

         SlayerBossType revenantHorror = SlayerQuestTracker.INSTANCE.getRevenantHorror();
         AbstractSlayerMacro abstractSlayerMacro;
         switch (revenantHorror) {
            case RevenantHorror:
               abstractSlayerMacro = RevenantSlayerSettingsFeature.INSTANCE;
               break;
            case TarantulaBroodfather:
               abstractSlayerMacro = TarantulaSlayerFeature.INSTANCE;
               break;
            case SvenPackmaster:
               abstractSlayerMacro = SvenSlayerSettingsFeature.INSTANCE;
               break;
            case VoidgloomSeraph:
               abstractSlayerMacro = VoidgloomSlayerMacroFeature.INSTANCE;
               break;
            case InfernoDemonlord:
               abstractSlayerMacro = InfernoSlayerFeature.INSTANCE;
               break;
            case RiftstalkerBloodfiend:
               abstractSlayerMacro = BloodfiendSlayerFeature.INSTANCE;
               break;
            case null:
            default:
               NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Your current Slayer boss is not supported by the macro (yet).");
               return Unit.INSTANCE;
         }

         AbstractSlayerMacro abstractSlayerMacro2 = abstractSlayerMacro;
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, abstractSlayerMacro2, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public final Number getShurikenMaxPrice() {
      return (Number)shurikenMaxPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
   }

   public final Number getKillingBossWeaponSlot() {
      return (Number)killingBossWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SlayerMainFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "autoRefillArrows", "getAutoRefillArrows()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "arrowType", "getArrowType()I", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "arrowMaterialsFromSacks", "getArrowMaterialsFromSacks()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "changeSetup", "getChangeSetup()I", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "setupSlotForSpawning", "getSetupSlotForSpawning()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "setupSlotForKillingBoss", "getSetupSlotForKillingBoss()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "swapSetupIfHealthUnder", "getSwapSetupIfHealthUnder()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "setupSlotIfHealthUnder", "getSetupSlotIfHealthUnder()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "mobsWeaponHeader", "getMobsWeaponHeader()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingMobsWeaponSlot", "getKillingMobsWeaponSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingMobsWeaponType", "getKillingMobsWeaponType()I", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingMobsOutOfManaWeaponSlot", "getKillingMobsOutOfManaWeaponSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "miniBossWeaponHeader", "getMiniBossWeaponHeader()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingMiniBossWeaponSlot", "getKillingMiniBossWeaponSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingMiniBossWeaponType", "getKillingMiniBossWeaponType()I", 0),
         new PropertyReference1Impl(
            SlayerMainFeature.class, "killingMiniBossOutOfManaWeaponSlot", "getKillingMiniBossOutOfManaWeaponSlot()Ljava/lang/Number;", 0
         ),
         new PropertyReference1Impl(SlayerMainFeature.class, "targetInstantlyMiniBosses", "getTargetInstantlyMiniBosses()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killVanquishers", "getKillVanquishers()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "bossWeaponHeader", "getBossWeaponHeader()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingBossWeaponSlot", "getKillingBossWeaponSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingBossWeaponType", "getKillingBossWeaponType()I", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "killingBossOutOfManaWeaponSlot", "getKillingBossOutOfManaWeaponSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "useShuriken", "getUseShuriken()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "autoBuyShurikens", "getAutoBuyShurikens()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "shurikenMaxPrice", "getShurikenMaxPrice()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "autoTap", "getAutoTap()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "explosiveTap", "getExplosiveTap()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "tapAfterFirstHit", "getTapAfterFirstHit()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "reapplyTapAbove", "getReapplyTapAbove()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "autoBuyTap", "getAutoBuyTap()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "tapMaxPrice", "getTapMaxPrice()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "magicFindHeader", "getMagicFindHeader()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "magicFindWeaponSlot", "getMagicFindWeaponSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "magicFindHealthThreshold", "getMagicFindHealthThreshold()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "generalCombatHeader", "getGeneralCombatHeader()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "oneTapMode", "getOneTapMode()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "useAotvAbility", "getUseAotvAbility()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "fireVeilUsage", "getFireVeilUsage()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "fireVeilNearMobs", "getFireVeilNearMobs()Z", 0),
         new PropertyReference1Impl(SlayerMainFeature.class, "healsFromInventory", "getHealsFromInventory()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      SettingCategory settingCategory = swapperCategory;
      String[] strs = new String[]{"None", "Wardrobe", "Loadout"};
      changeSetupDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory, 0, "Change Setup", "Automatically change your setup before and after boss.", strs, null, null, 48, null
      );
      settingCategory = combatCategory;
      String[] strs2 = new String[]{"Melee", "Bow", "Wither Impact"};
      killingMobsWeaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Weapon Type for Killing Mobs", "", strs2, null, null, 48, null);
      settingCategory = combatCategory;
      String[] strs3 = new String[]{"Melee", "Bow", "Wither Impact"};
      killingMiniBossWeaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory, 0, "Weapon Type for Killing Mini Bosses", "", strs3, ((kotlin.jvm.functions.Function0) SlayerMainFeature::shouldMainReadyFiltered), null, 32, null
      );
      settingCategory = combatCategory;
      String[] strs4 = new String[]{"Melee", "Bow", "Wither Impact"};
      killingBossWeaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Weapon Type for Killing Boss", "", strs4, null, null, 48, null);
   }

   public static final boolean shouldMainReadyInner() {
      return INSTANCE.hasRequiredRole();
   }

   public final boolean getAutoBuyShurikens() {
      return (Boolean)autoBuyShurikensSetting.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
   }

   public final Number getKillingMobsWeaponSlot() {
      return (Number)killingMobsWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public final Number getKillingMiniBossOutOfManaWeaponSlot() {
      return (Number)killingMiniBossOutOfManaWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public static final boolean shouldMainReadyOuter() {
      return INSTANCE.getChangeSetup() == 0;
   }

   public static final boolean shouldMainReadyDetailed() {
      return INSTANCE.getShowHud();
   }

   public static final boolean shouldMainReadyCompact() {
      return !INSTANCE.getFireVeilUsage();
   }

   public static final boolean shouldMainReadyFiltered() {
      return INSTANCE.getKillingMiniBossWeaponSlot().intValue() == 0;
   }

   public final KeybindSetting getToggleSlayerMacro() {
      return toggleSlayerMacroSetting;
   }

   public final HealingSettings getHealingSettings() {
      return healingSettings;
   }

   public final boolean getUseShuriken() {
      return (Boolean)useShurikenSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
   }

   public final boolean getHealsFromInventory() {
      return (Boolean)healsFromInventorySetting.getValueDelegate(this, DELEGATED_PROPERTIES[41]);
   }


   public final boolean getUseAotvAbility() {
      return (Boolean)useAotvAbilitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[38]);
   }

   

   public final static class HudContentHolder {
      public static final SlayerMainFeature.HudContentHolder INSTANCE;
      public static Function2 biHandler;


      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SlayerHudRenderer.renderPanel(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }


      public final Function2 getBiHandler() {
         return biHandler;
      }

      static {

         INSTANCE = new SlayerMainFeature.HudContentHolder();
         biHandler = ComposableLambdaKt.composableLambdaInstance(668406927, false, ((kotlin.jvm.functions.Function2) (composer, number) -> SlayerMainFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }
}
