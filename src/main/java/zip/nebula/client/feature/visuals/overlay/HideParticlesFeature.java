package zip.nebula.client.feature.visuals.overlay;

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

public final class HideParticlesFeature implements FeatureBase {
   public static final HideParticlesFeature INSTANCE = new HideParticlesFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory hideParticlesCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Hide Particles", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Hide Particles", "Stops all particles from rendering.", null, null, 24, null
   );


   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }





   @Override
   public SettingCategory getSettingCategory() {
      return hideParticlesCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(HideParticlesFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

}
