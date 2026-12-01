package zip.nebula.client.feature.combat.healing;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;

public final class HealingSettings {
   public static final KProperty[] DELEGATED_PROPERTIES;
   public final ToggleSetting enabledDelegate;
   public final SliderSetting healBelowDelegate;
   public final SliderSetting emergencyBelowDelegate;
   public final DropdownSetting selectSetting;
   public static final int count = DropdownSetting.COUNT
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | ToggleSetting.STABILITY_FLAGS;

   public static final boolean canHandleCallback(Function0 action, HealingSettings healingSettings) {
      return (Boolean)action.invoke() || !healingSettings.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)this.enabledDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Number getEmergencyBelow() {
      return (Number)this.emergencyBelowDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public HealingSettings(SettingCategory settingCategory, boolean flag, String str, String str2, boolean flag2, Function0 action) {
      this.enabledDelegate = SettingCategory.invokeWithDefaults(settingCategory, flag, str, str2, action, null, 16, null);
      this.healBelowDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         70,
         "Heal Below",
         "Health percentage under which a heal is used while it's calm, preferring wands and keeping vitality for an emergency.",
         1,
         null,
         0,
         null,
         ((kotlin.jvm.functions.Function0) () -> HealingSettings.canHandleCallbackSecondary(action, this)),
         null,
         368,
         null
      );
      this.emergencyBelowDelegate = SettingCategory.invokeWithDefaults(
         settingCategory,
         40,
         "Emergency Below",
         "Health percentage under which the instant heal that best covers the missing health is used right away.",
         1,
         null,
         0,
         null,
         ((kotlin.jvm.functions.Function0) () -> HealingSettings.canHandleCallbackAlt(action, this)),
         null,
         368,
         null
      );
      DropdownSetting dropdownSetting;
      if (flag2) {
         String[] strs = new String[]{"Off", "Emergency", "Always"};
         dropdownSetting = SettingCategory.invokeWithDefaultsExtra(
            settingCategory,
            0,
            "Wither Shield",
            "Casts Wither Impact in fights for its absorption shield: below Emergency Below, or whenever the shield is down. The view looks down for a moment to cast it, and every cast costs mana.",
            strs,
            ((kotlin.jvm.functions.Function0) () -> HealingSettings.canHandleCallback(action, this)),
            null,
            32,
            null
         );
      } else {
         dropdownSetting = null;
      }

      this.selectSetting = dropdownSetting;
   }

   public HealingSettings(SettingCategory settingCategory, boolean flag, String str, String str2, boolean flag2, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         str = "Use Healing";
      }

      if ((idx & 8) != 0) {
         str2 = "Automatically use the healing items in your hotbar when health is low.";
      }

      if ((idx & 16) != 0) {
         flag2 = true;
      }

      this(settingCategory, flag, str, str2, flag2, action);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(HealingSettings.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(HealingSettings.class, "healBelow", "getHealBelow()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HealingSettings.class, "emergencyBelow", "getEmergencyBelow()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean canHandleCallbackSecondary(Function0 action, HealingSettings healingSettings) {
      return (Boolean)action.invoke() || !healingSettings.getEnabled();
   }

   public final HealingPolicy getHealingPolicy() {
      return this.getEnabled()
         ? new HealingPolicy(this.getHealBelow().doubleValue() / 100.0, this.getEmergencyBelow().doubleValue() / 100.0, (AutoHealPolicy)AutoHealPolicy.getEntries().get(this.selectSetting != null ? ((Number)this.selectSetting.getValue()).intValue() : 0))
         : null;
   }

   public static final boolean canHandleCallbackAlt(Function0 action, HealingSettings healingSettings) {
      return (Boolean)action.invoke() || !healingSettings.getEnabled();
   }

   private Number getHealBelow() {
      return (Number)this.healBelowDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public HealingSettings(SettingCategory settingCategory, boolean flag, kotlin.jvm.functions.Function0 action) {
      this(settingCategory, flag, (String) null, (String) null, false, action, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HealingSettings(SettingCategory settingCategory, boolean flag, boolean flag2, kotlin.jvm.functions.Function0 action) {
      this(settingCategory, flag, (String) null, (String) null, flag2, action, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
