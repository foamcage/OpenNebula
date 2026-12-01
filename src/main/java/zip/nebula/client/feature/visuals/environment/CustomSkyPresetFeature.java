package zip.nebula.client.feature.visuals.environment;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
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

import net.minecraft.world.level.dimension.DimensionType;
public final class CustomSkyPresetFeature implements FeatureBase {
   public static final KProperty[] DELEGATED_PROPERTIES;
   public final Skybox skybox;
   public final int count;
   public final int countPrimary;
   public final boolean enabled;
   public final boolean enabledPrimary;
   public final SettingCategory execute;
   public final SliderSetting starDensityDelegate;
   public final SliderSetting featureDelegate;
   public final SliderSetting effectDelegate;
   public final SliderSetting cloudsDelegate;
   public final SliderSetting motionSpeedDelegate;
   public final SliderSetting hazeDelegate;
   public final SliderSetting flashDelegate;
   public final ColorSetting color1Delegate;
   public final ColorSetting color2Delegate;
   public final ColorSetting color3Delegate;
   public final ColorSetting color4Delegate;
   public final ColorSetting color5Delegate;
   public final ColorSetting color6Delegate;
   public final ColorSetting color7Delegate;
   public static final int COLOR_ARGB = ColorSetting.STABILITY_FLAGS
      | ColorSetting.STABILITY_FLAGS
      | ColorSetting.STABILITY_FLAGS
      | ColorSetting.STABILITY_FLAGS
      | ColorSetting.STABILITY_FLAGS
      | ColorSetting.STABILITY_FLAGS
      | ColorSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SettingCategory.STABILITY_FLAGS;

   public static final boolean matchesLabelArray(String[] strs) {
      return strs[6] == null;
   }


   public final boolean isEnabled() {
      return this.enabled;
   }

   public final Number getFeature() {
      return (Number)this.featureDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public final Number getFlash() {
      return (Number)this.flashDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }



   public final Color getColor4() {
      return (Color)this.color4Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public final int getCount() {
      return this.count;
   }

   public final Skybox getSkybox() {
      return this.skybox;
   }

   public final boolean isEnabledPrimary() {
      return this.enabledPrimary;
   }

   public final Number getClouds() {
      return (Number)this.cloudsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final Number getMotionSpeed() {
      return (Number)this.motionSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final Color getColor7() {
      return (Color)this.color7Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public final Color getColor2() {
      return (Color)this.color2Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public final Number getStarDensity() {
      return (Number)this.starDensityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final Number getHaze() {
      return (Number)this.hazeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final Color getColor6() {
      return (Color)this.color6Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public final Number getEffect() {
      return (Number)this.effectDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean matchesStarDensityFeature(CustomSkyPresetFeature starDensityFeature) {
      return !starDensityFeature.enabled;
   }

   public static final boolean matchesLabel(String str) {
      return str == null;
   }

   public static final boolean matchesLabelArrayPrimary(String[] strs) {
      return strs[4] == null;
   }

   public static final boolean matchesLabelPrimary(String str) {
      return str == null;
   }

   public static final boolean matchesLabelArraySecondary(String[] strs) {
      return strs[3] == null;
   }

   public static final boolean matchesFunction(Function0 action) {
      return !(Boolean)action.invoke();
   }

   public final Color getColor3() {
      return (Color)this.color3Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }


   public static final boolean matchesLabelArrayFallback(String[] strs) {
      return strs[5] == null;
   }

   public final Color getColor5() {
      return (Color)this.color5Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return this.execute;
   }











   public static final boolean matchesLabelArrayExtra(String[] strs) {
      return strs[0] == null;
   }

   public static final boolean matchesLabelArrayAux(String[] strs) {
      return strs[2] == null;
   }

   public CustomSkyPresetFeature(
      Skybox skybox2,
      int idx,
      int index,
      String str,
      Function0 action,
      String str2,
      String str3,
      String str4,
      String str5,
      String[] strs,
      List list,
      double doubleVal,
      double doubleVal2,
      double doubleVal3,
      boolean flag,
      boolean flag2,
      int offset,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((offset & 128) != 0) {
         str4 = null;
      }

      if ((offset & 256) != 0) {
         str5 = null;
      }

      if ((offset & 2048) != 0) {
         doubleVal = 0.6;
      }

      if ((offset & 4096) != 0) {
         doubleVal2 = 0.5;
      }

      if ((offset & 8192) != 0) {
         doubleVal3 = 0.0;
      }

      if ((offset & 16384) != 0) {
         flag = true;
      }

      if ((offset & 32768) != 0) {
         flag2 = false;
      }

      this(skybox2, idx, index, str, action, str2, str3, str4, str5, strs, list, doubleVal, doubleVal2, doubleVal3, flag, flag2);
   }

   public CustomSkyPresetFeature(
      Skybox skybox2,
      int count2,
      int countPrimary2,
      String str,
      Function0 action,
      String str2,
      String str3,
      String str4,
      String str5,
      String[] strs,
      List list,
      double doubleVal,
      double doubleVal2,
      double doubleVal3,
      boolean enabled2,
      boolean enabledPrimary2
   ) {
      super();
      this.skybox = skybox2;
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.enabled = enabled2;
      this.enabledPrimary = enabledPrimary2;
      this.execute = VisualsModule.INSTANCE.getConfigManager().getOrCreateCategory("Custom Sky: " + str, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesFunction(action)));
      this.starDensityDelegate = FeatureBase.numberSettingWithDefaults(
         this, doubleVal, "Star Density", null, 0.0, 1.0, 2, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesStarDensityFeature(this)), null, 324, null
      );
      this.featureDelegate = FeatureBase.numberSettingWithDefaults(this, 1.0, str2, "Strength of the preset's main feature", 0.0, 2.0, 2, null, null, null, 448, null);
      this.effectDelegate = FeatureBase.numberSettingWithDefaults(this, 0.5, str3, null, 0.0, 1.0, 2, null, null, null, 452, null);
      FeatureBase featureBase = this;
      Number number = doubleVal2;
      String text = str4;
      if (str4 == null) {
         text = "Clouds";
      }

      this.cloudsDelegate = FeatureBase.numberSettingWithDefaults(
         featureBase, number, text, null, 0.0, 1.0, 2, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabel(str4)), null, 324, null
      );
      this.motionSpeedDelegate = FeatureBase.numberSettingWithDefaults(
         this, 1.0, "Motion Speed", "Speed of drifting clouds, gas and particles", 0.0, 3.0, 2, null, null, null, 448, null
      );
      this.hazeDelegate = FeatureBase.numberSettingWithDefaults(
         this, 0.5, "Horizon Haze", "How much the horizon fades into its haze color", 0.0, 1.0, 2, null, null, null, 448, null
      );
      featureBase = this;
      number = doubleVal3;
      text = str5;
      if (str5 == null) {
         text = "Flashes";
      }

      this.flashDelegate = FeatureBase.numberSettingWithDefaults(
         featureBase, number, text, null, 0.0, 1.0, 2, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelPrimary(str5)), null, 324, null
      );
      featureBase = this;
      Color color = (Color)list.get(0);
      text = strs[0];
      if (strs[0] == null) {
         text = "Color 1";
      }

      this.color1Delegate = FeatureBase.colorSettingWithDefaults(featureBase, color, text, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelArrayExtra(strs)), null, 20, null);
      featureBase = this;
      Color color2 = (Color)list.get(1);
      text = strs[1];
      if (strs[1] == null) {
         text = "Color 2";
      }

      this.color2Delegate = FeatureBase.colorSettingWithDefaults(featureBase, color2, text, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelArrayNext(strs)), null, 20, null);
      featureBase = this;
      Color color3 = (Color)list.get(2);
      text = strs[2];
      if (strs[2] == null) {
         text = "Color 3";
      }

      this.color3Delegate = FeatureBase.colorSettingWithDefaults(featureBase, color3, text, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelArrayAux(strs)), null, 20, null);
      featureBase = this;
      Color color4 = (Color)list.get(3);
      text = strs[3];
      if (strs[3] == null) {
         text = "Color 4";
      }

      this.color4Delegate = FeatureBase.colorSettingWithDefaults(featureBase, color4, text, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelArraySecondary(strs)), null, 20, null);
      featureBase = this;
      Color color5 = (Color)list.get(4);
      text = strs[4];
      if (strs[4] == null) {
         text = "Color 5";
      }

      this.color5Delegate = FeatureBase.colorSettingWithDefaults(featureBase, color5, text, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelArrayPrimary(strs)), null, 20, null);
      featureBase = this;
      Color color6 = (Color)list.get(5);
      text = strs[5];
      if (strs[5] == null) {
         text = "Color 6";
      }

      this.color6Delegate = FeatureBase.colorSettingWithDefaults(featureBase, color6, text, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelArrayFallback(strs)), null, 20, null);
      featureBase = this;
      Color color7 = (Color)list.get(6);
      text = strs[6];
      if (strs[6] == null) {
         text = "Color 7";
      }

      this.color7Delegate = FeatureBase.colorSettingWithDefaults(featureBase, color7, text, null, ((kotlin.jvm.functions.Function0) () -> CustomSkyPresetFeature.matchesLabelArray(strs)), null, 20, null);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "starDensity", "getStarDensity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "feature", "getFeature()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "effect", "getEffect()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "clouds", "getClouds()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "motionSpeed", "getMotionSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "haze", "getHaze()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "flash", "getFlash()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "color1", "getColor1()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "color2", "getColor2()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "color3", "getColor3()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "color4", "getColor4()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "color5", "getColor5()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "color6", "getColor6()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomSkyPresetFeature.class, "color7", "getColor7()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final Color getColor1() {
      return (Color)this.color1Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final boolean matchesLabelArrayNext(String[] strs) {
      return strs[1] == null;
   }


   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String str4, String[] strs, java.util.List list) {
      this(skybox2, idx, index, str, action, str2, str3, str4, (String) null, strs, list, 0.0, 0.0, 0.0, false, false, 63744, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String str4, String[] strs, java.util.List list, double doubleVal) {
      this(skybox2, idx, index, str, action, str2, str3, str4, (String) null, strs, list, doubleVal, 0.0, 0.0, false, false, 61696, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String str4, String[] strs, java.util.List list, double doubleVal, boolean flag) {
      this(skybox2, idx, index, str, action, str2, str3, str4, (String) null, strs, list, 0.0, doubleVal, 0.0, false, flag, 26880, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String str4, String[] strs, java.util.List list, double doubleVal, double doubleVal2) {
      this(skybox2, idx, index, str, action, str2, str3, (String) null, str4, strs, list, doubleVal, 0.0, doubleVal2, false, false, 53376, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String str4, String[] strs, java.util.List list, boolean flag) {
      this(skybox2, idx, index, str, action, str2, str3, str4, (String) null, strs, list, 0.0, 0.0, 0.0, flag, false, 47360, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String[] strs, java.util.List list, double doubleVal) {
      this(skybox2, idx, index, str, action, str2, str3, (String) null, (String) null, strs, list, doubleVal, 0.0, 0.0, false, false, 61824, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String str4, String str5, String[] strs, java.util.List list, double doubleVal, double doubleVal2, boolean flag, boolean flag2) {
      this(skybox2, idx, index, str, action, str2, str3, str4, str5, strs, list, 0.0, doubleVal, doubleVal2, flag, flag2, 2048, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public CustomSkyPresetFeature(DimensionType.Skybox skybox2, int idx, int index, String str, kotlin.jvm.functions.Function0 action, String str2, String str3, String[] strs, java.util.List list, boolean flag) {
      this(skybox2, idx, index, str, action, str2, str3, (String) null, (String) null, strs, list, 0.0, 0.0, 0.0, flag, false, 47488, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
