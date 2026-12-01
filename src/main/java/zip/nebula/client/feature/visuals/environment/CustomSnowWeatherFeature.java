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

public final class CustomSnowWeatherFeature implements FeatureBase {
   public static final KProperty[] DELEGATED_PROPERTIES;
   public final SettingCategory execute;
   public final SliderSetting amountDelegate;
   public final SliderSetting fallSpeedDelegate;
   public final SliderSetting windDelegate;
   public final SliderSetting flakeSizeDelegate;
   public final DropdownSetting groundCoverDelegate;
   public final SliderSetting coverAmountDelegate;
   public final SliderSetting thicknessDelegate;
   public final SliderSetting sparkleDelegate;
   public static final int COUNT = SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | DropdownSetting.COUNT
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SettingCategory.STABILITY_FLAGS;


   public final Number getAmount() {
      return (Number)this.amountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }




   public static final boolean matchesSnowAmountFeature(CustomSnowWeatherFeature snowAmountFeature) {
      return snowAmountFeature.getGroundCover() != 1;
   }

   public final Number getSparkle() {
      return (Number)this.sparkleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public final Number getFallSpeed() {
      return (Number)this.fallSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final Number getCoverAmount() {
      return (Number)this.coverAmountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final Number getWind() {
      return (Number)this.windDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final Number getThickness() {
      return (Number)this.thicknessDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final Number getFlakeSize() {
      return (Number)this.flakeSizeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }


   public final int getGroundCover() {
      return ((Number)this.groundCoverDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
   }

   public static final boolean matchesFunction(Function0 action) {
      return !(Boolean)action.invoke();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return this.execute;
   }











   public CustomSnowWeatherFeature(Function0 action) {
      this.execute = VisualsModule.INSTANCE.getConfigManager().getOrCreateCategory("Custom Weather: Snow", ((kotlin.jvm.functions.Function0) () -> CustomSnowWeatherFeature.matchesFunction(action)));
      this.amountDelegate = FeatureBase.numberSettingWithDefaults(this, 0.6, "Snow Amount", "How many flakes fall", 0.05, 1.0, 2, null, null, null, 448, null);
      this.fallSpeedDelegate = FeatureBase.numberSettingWithDefaults(this, 1.0, "Fall Speed", null, 0.25, 2.0, 2, null, null, null, 452, null);
      this.windDelegate = FeatureBase.numberSettingWithDefaults(this, 0.2, "Wind", "How much the flakes drift sideways", 0.0, 1.0, 2, null, null, null, 448, null);
      this.flakeSizeDelegate = FeatureBase.numberSettingWithDefaults(this, 1.0, "Flake Size", null, 0.5, 2.0, 2, null, null, null, 452, null);
      FeatureBase featureBase = this;
      String[] strs = new String[]{"Flat", "3D"};
      this.groundCoverDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         1,
         "Ground Cover",
         "Flat whitens the tops of blocks. 3D lays a real layer of snow on them near you and uses the flat cover further away",
         strs,
         null,
         null,
         48,
         null
      );
      this.coverAmountDelegate = FeatureBase.numberSettingWithDefaults(
         this, 0.85, "Cover Amount", "How much of the open ground is covered. At 0 there is no snow on the ground", 0.0, 1.0, 2, null, null, null, 448, null
      );
      this.thicknessDelegate = FeatureBase.numberSettingWithDefaults(
         this, 0.18, "Snow Thickness", "Height of the 3D snow layer in blocks", 0.05, 0.5, 2, null, ((kotlin.jvm.functions.Function0) () -> CustomSnowWeatherFeature.matchesSnowAmountFeature(this)), null, 320, null
      );
      this.sparkleDelegate = FeatureBase.numberSettingWithDefaults(this, 0.5, "Sparkle", "Glints on the snow cover", 0.0, 1.0, 2, null, null, null, 448, null);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "amount", "getAmount()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "fallSpeed", "getFallSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "wind", "getWind()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "flakeSize", "getFlakeSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "groundCover", "getGroundCover()I", 0),
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "coverAmount", "getCoverAmount()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "thickness", "getThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSnowWeatherFeature.class, "sparkle", "getSparkle()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

}
