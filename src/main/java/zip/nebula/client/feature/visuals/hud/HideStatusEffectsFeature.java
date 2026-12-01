package zip.nebula.client.feature.visuals.hud;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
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
import zip.nebula.client.module.general.VisualsModule;

public final class HideStatusEffectsFeature implements FeatureBase {
   public static final HideStatusEffectsFeature INSTANCE = new HideStatusEffectsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory hideStatusEffectsCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Hide Status Effects", null, 2, null);
   public static final ToggleSetting hidePotionEffectsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Hide Potion Effects", "Hides active potion effect icons from the in-game HUD.", null, null, 24, null
   );
   public static final ToggleSetting hideInventoryPotionEffectsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Hide Inventory Potion Effects", "Hides active potion effects from inventory screens.", null, null, 24, null
   );

   public final boolean getHidePotionEffects() {
      return (Boolean)hidePotionEffectsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }





   public final boolean getHideInventoryPotionEffects() {
      return (Boolean)hideInventoryPotionEffectsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return hideStatusEffectsCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(HideStatusEffectsFeature.class, "hidePotionEffects", "getHidePotionEffects()Z", 0),
         new PropertyReference1Impl(HideStatusEffectsFeature.class, "hideInventoryPotionEffects", "getHideInventoryPotionEffects()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

}
