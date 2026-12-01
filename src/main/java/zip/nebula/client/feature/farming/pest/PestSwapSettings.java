package zip.nebula.client.feature.farming.pest;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;

import zip.nebula.client.feature.farming.FarmingMacroFeature;
public final class PestSwapSettings {
   public static final PestSwapSettings INSTANCE = new PestSwapSettings();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory execute = FarmingMacroFeature.INSTANCE.getPestsCategory();
   public static final DropdownSetting pestSetupTypeDelegate;
   public static final SliderSetting pestSetupSlotSetting = SettingCategory.invokeWithDefaults(
      execute, 0, "Pest Setup Slot", "Slot to equip before full pest cleanup", 0, 27, 0, null, ((kotlin.jvm.functions.Function0) PestSwapSettings::isReadyExtra), null, 320, null
   );
   public static final SliderSetting farmingSetupSlotSetting = SettingCategory.invokeWithDefaults(
      execute, 0, "Farming Setup Slot", "Slot to restore after /warp garden", 0, 27, 0, null, ((kotlin.jvm.functions.Function0) PestSwapSettings::isReady), null, 320, null
   );
   public static final TextSetting pestPetSetting = SettingCategory.invokeWithDefaults(
      execute, "", "Pest Cleanup Pet", "Exact pet name; empty disables the swap", 0, ((kotlin.jvm.functions.Function0) PestSwapSettings::isReadySecondary), null, 40, null
   );
   public static final TextSetting farmingPetSetting = SettingCategory.invokeWithDefaults(
      execute,
      "",
      "Farming Pet",
      "Exact pet name to restore after /warp garden; empty disables the swap",
      0,
      ((kotlin.jvm.functions.Function0) PestSwapSettings::isReadyFallback),
      null,
      40,
      null
   );

   public static final boolean isReady() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests() || INSTANCE.getPestSetupType() == 0;
   }

   public static final boolean isReadyPrimary() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests();
   }

   public final void updateState() {
      PetSwapperTask.INSTANCE.stopIfRunning();
      WardrobeSwapperTask.INSTANCE.stopIfRunning();
      LoadoutSwapperTask.INSTANCE.stopIfRunning();
   }

   public final void applyFunction(Function0 action, Function1 callback) {
      this.applyCount(this.getPestSetupSlot().intValue(), callback, ((kotlin.jvm.functions.Function0) () -> PestSwapSettings.onFunctionPrimary(action, callback)));
   }

   private String getPestPet() {
      return (String)pestPetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final Unit onFunction(Function1 callback) {
      callback.invoke("Failed to equip pest cleanup pet!");
      return Unit.INSTANCE;
   }

   private Number getPestSetupSlot() {
      return (Number)pestSetupSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final String getLabel() {
      return FarmingMacroFeature.INSTANCE.getHandlePests()
            && this.getPestSetupType() != 0
            && (
               this.getPestSetupSlot().intValue() == 0
                  || this.getFarmingSetupSlot().intValue() == 0
                  || this.getPestSetupType() == 1 && (this.getPestSetupSlot().intValue() > 18 || this.getFarmingSetupSlot().intValue() > 18)
            )
         ? "Set both " + (this.getPestSetupType() == 1 ? "wardrobe (1-18)" : "loadout (1-27)") + " slots for pest and farming setups!"
         : null;
   }

   public static final Unit onFunction(Function1 callback, int idx) {
      callback.invoke("Failed to switch wardrobe slot " + idx + "!");
      return Unit.INSTANCE;
   }

   public static final Unit onFunctionAlt(Function0 action, Function1 callback) {
      if (!StringsKt.isBlank(INSTANCE.getFarmingPet())
         && !StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getText(), StringsKt.trim(INSTANCE.getFarmingPet()).toString(), true)) {
         PetSwapperTask.INSTANCE.processTextPrimary(INSTANCE.getFarmingPet(), new PetSwapperTask.PetSettings(action, ((kotlin.jvm.functions.Function0) () -> PestSwapSettings.onFunctionPrimary(callback))));
      } else {
         action.invoke();
      }

      return Unit.INSTANCE;
   }

   public final void applyFunctionPrimary(Function0 action, Function1 callback) {
      this.applyCount(this.getFarmingSetupSlot().intValue(), callback, ((kotlin.jvm.functions.Function0) () -> PestSwapSettings.onFunctionAlt(action, callback)));
   }

   public static final Unit onFunctionPrimary(Function1 callback) {
      callback.invoke("Failed to restore farming pet!");
      return Unit.INSTANCE;
   }

   public static final boolean isReadySecondary() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(PestSwapSettings.class, "pestSetupType", "getPestSetupType()I", 0),
         new PropertyReference1Impl(PestSwapSettings.class, "pestSetupSlot", "getPestSetupSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PestSwapSettings.class, "farmingSetupSlot", "getFarmingSetupSlot()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PestSwapSettings.class, "pestPet", "getPestPet()Ljava/lang/String;", 0),
         new PropertyReference1Impl(PestSwapSettings.class, "farmingPet", "getFarmingPet()Ljava/lang/String;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      SettingCategory settingCategory = execute;
      String[] strs = new String[]{"Disabled", "Wardrobe", "Loadout"};
      pestSetupTypeDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory, 0, "Pest Setup Swap", "Used for full pest cleanup only", strs, ((kotlin.jvm.functions.Function0) PestSwapSettings::isReadyPrimary), null, 32, null
      );
   }

   public static final Unit onFunctionPrimary(Function0 action, Function1 callback) {
      if (!StringsKt.isBlank(INSTANCE.getPestPet())
         && !StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getText(), StringsKt.trim(INSTANCE.getPestPet()).toString(), true)) {
         PetSwapperTask.INSTANCE.processTextPrimary(INSTANCE.getPestPet(), new PetSwapperTask.PetSettings(action, ((kotlin.jvm.functions.Function0) () -> PestSwapSettings.onFunction(callback))));
      } else {
         action.invoke();
      }

      return Unit.INSTANCE;
   }

   private String getFarmingPet() {
      return (String)farmingPetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private void applyCount(int idx, Function1 callback, Function0 action) {
      if (this.getPestSetupType() == 0) {
         action.invoke();
      } else if (((1 <= idx) && (idx < 28)) && (this.getPestSetupType() != 1 || idx <= 18)) {
         if (this.getPestSetupType() == 1) {
            WardrobeSwapperTask.INSTANCE.applyCountPrimary(idx, new WardrobeSwapperTask.WardrobeSettings(action, ((kotlin.jvm.functions.Function0) () -> PestSwapSettings.onFunction(callback, idx))));
         } else {
            LoadoutSwapperTask.INSTANCE.applyCount(idx, new LoadoutSwapperTask.LoadoutSettings(action, ((kotlin.jvm.functions.Function0) () -> PestSwapSettings.onFunctionPrimaryAlt(callback, idx))));
         }
      } else {
         callback.invoke("Invalid pest setup slot " + idx + "!");
      }
   }

   public static final Unit onFunctionPrimaryAlt(Function1 callback, int idx) {
      callback.invoke("Failed to switch loadout slot " + idx + "!");
      return Unit.INSTANCE;
   }

   public static final boolean isReadyFallback() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests();
   }

   private int getPestSetupType() {
      return ((Number)pestSetupTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   public static final boolean isReadyExtra() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests() || INSTANCE.getPestSetupType() == 0;
   }

   private Number getFarmingSetupSlot() {
      return (Number)farmingSetupSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }
}
