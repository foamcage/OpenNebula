package zip.nebula.client.feature.combat.healing;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.reflect.KClass;
import kotlin.time.DurationUnit;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.CombatModule;

public final class AutoHealFeature implements FeatureBase {
   public static final AutoHealFeature INSTANCE = new AutoHealFeature();
   public static final SettingCategory autoHealCategory = ConfigManager.getOrCreateCategoryWithDefaults(CombatModule.INSTANCE.getConfigManager(), "Auto Heal", null, 2, null);
   public static final HealingSettings healingSettings = new HealingSettings(
      INSTANCE.getSettingCategory(),
      false,
      "Enable Auto Heal",
      "Uses the healing items in your hotbar while you play without a macro. Macros use their own healing settings.",
      false,
      ((kotlin.jvm.functions.Function0) AutoHealFeature::shouldHealReady)
   );





   public static final boolean shouldHealReady() {
      return INSTANCE.hasRequiredRole();
   }

   public final HealingSettings getHealingSettings() {
      return healingSettings;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return autoHealCategory;
   }











}
