package zip.nebula.client.feature.visuals.environment;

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

public final class CustomRainWeatherFeature implements FeatureBase {
   public static final KProperty[] DELEGATED_PROPERTIES;
   public final SettingCategory execute;
   public final SliderSetting amountDelegate;
   public final SliderSetting dropVisibilityDelegate;
   public final SliderSetting windDelegate;
   public final SliderSetting wetGroundDelegate;
   public final SliderSetting puddlesDelegate;
   public final SliderSetting reflectionsDelegate;
   public final SliderSetting splashesDelegate;
   public final ToggleSetting soundsDelegate;
   public final SliderSetting volumeDelegate;
   public static final int COUNT = SliderSetting.STABILITY_FLAGS
      | ToggleSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SettingCategory.STABILITY_FLAGS;





   public static final boolean matchesRainAmountFeature(CustomRainWeatherFeature rainAmountFeature) {
      return !rainAmountFeature.getSounds();
   }

   public static final boolean matchesFunction(Function0 action) {
      return !(Boolean)action.invoke();
   }

   public final Number getVolume() {
      return (Number)this.volumeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public final Number getAmount() {
      return (Number)this.amountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final Number getWind() {
      return (Number)this.windDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final Number getReflections() {
      return (Number)this.reflectionsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final Number getSplashes() {
      return (Number)this.splashesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final Number getWetGround() {
      return (Number)this.wetGroundDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final Number getPuddles() {
      return (Number)this.puddlesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return this.execute;
   }










   public final boolean getSounds() {
      return (Boolean)this.soundsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }


   public final Number getDropVisibility() {
      return (Number)this.dropVisibilityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public CustomRainWeatherFeature(Function0 action) {
      this.execute = VisualsModule.INSTANCE.getConfigManager().getOrCreateCategory("Custom Weather: Rain", ((kotlin.jvm.functions.Function0) () -> CustomRainWeatherFeature.matchesFunction(action)));
      this.amountDelegate = FeatureBase.numberSettingWithDefaults(this, 0.6, "Rain Amount", "How many drops fall", 0.05, 1.0, 2, null, null, null, 448, null);
      this.dropVisibilityDelegate = FeatureBase.numberSettingWithDefaults(this, 0.6, "Drop Visibility", "How visible the falling drops are", 0.0, 1.0, 2, null, null, null, 448, null);
      this.windDelegate = FeatureBase.numberSettingWithDefaults(this, 0.25, "Wind", "How much the rain slants and drifts", 0.0, 1.0, 2, null, null, null, 448, null);
      this.wetGroundDelegate = FeatureBase.numberSettingWithDefaults(this, 0.8, "Wet Ground", "How dark and glossy open ground gets", 0.0, 1.0, 2, null, null, null, 448, null);
      this.puddlesDelegate = FeatureBase.numberSettingWithDefaults(
         this, 0.45, "Puddles", "How much of the open ground is covered by puddles", 0.0, 1.0, 2, null, null, null, 448, null
      );
      this.reflectionsDelegate = FeatureBase.numberSettingWithDefaults(
         this, 0.8, "Reflections", "Strength of the reflections in puddles and on wet ground", 0.0, 1.0, 2, null, null, null, 448, null
      );
      this.splashesDelegate = FeatureBase.numberSettingWithDefaults(
         this, 0.6, "Splashes", "Small splashes where drops land. At 0 there are none", 0.0, 1.0, 2, null, null, null, 448, null
      );
      this.soundsDelegate = FeatureBase.booleanSettingWithDefaults(this, true, "Rain Sounds", "Plays the rain ambience, muffled under roofs", null, null, 24, null);
      this.volumeDelegate = FeatureBase.numberSettingWithDefaults(
         this, 0.7, "Rain Volume", null, 0.0, 1.0, 2, null, ((kotlin.jvm.functions.Function0) () -> CustomRainWeatherFeature.matchesRainAmountFeature(this)), null, 324, null
      );
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "amount", "getAmount()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "dropVisibility", "getDropVisibility()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "wind", "getWind()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "wetGround", "getWetGround()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "puddles", "getPuddles()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "reflections", "getReflections()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "splashes", "getSplashes()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "sounds", "getSounds()Z", 0),
         new PropertyReference1Impl(CustomRainWeatherFeature.class, "volume", "getVolume()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

}
