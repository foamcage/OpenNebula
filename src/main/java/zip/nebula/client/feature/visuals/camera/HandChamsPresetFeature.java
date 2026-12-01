package zip.nebula.client.feature.visuals.camera;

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

public final class HandChamsPresetFeature implements FeatureBase {
   public static final KProperty[] DELEGATED_PROPERTIES;
   public final SettingCategory execute;
   public final SliderSetting intensityDelegate;
   public final SliderSetting scaleDelegate;
   public final SliderSetting starDensityDelegate;
   public final SliderSetting innerRimDelegate;
   public final SliderSetting effectDelegate;
   public final SliderSetting thicknessDelegate;
   public final SliderSetting softnessDelegate;
   public final SliderSetting glowSizeDelegate;
   public final SliderSetting glowStrengthDelegate;
   public final SliderSetting colorFlowDelegate;
   public final ColorSetting colorADelegate;
   public final ColorSetting colorBDelegate;
   public final ColorSetting deepColorDelegate;
   public final ColorSetting outlineColorDelegate;
   public final ColorSetting outlineColor2Delegate;
   public static final int COLOR_ARGB = ColorSetting.STABILITY_FLAGS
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
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SliderSetting.STABILITY_FLAGS
      | SettingCategory.STABILITY_FLAGS;



   public final Number getScale() {
      return (Number)this.scaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }



   public final Color getOutlineColor2() {
      return (Color)this.outlineColor2Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   public final Number getStarDensity() {
      return (Number)this.starDensityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean matchesScore(Double doubleVal) {
      return doubleVal == null;
   }

   public final Number getGlowStrength() {
      return (Number)this.glowStrengthDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public final Number getIntensity() {
      return (Number)this.intensityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean matchesFunction(Function0 action) {
      return !(Boolean)action.invoke();
   }

   public final Color getColorA() {
      return (Color)this.colorADelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public final Number getSoftness() {
      return (Number)this.softnessDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final Color getDeepColor() {
      return (Color)this.deepColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public final Color getColorB() {
      return (Color)this.colorBDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public final Color getOutlineColor() {
      return (Color)this.outlineColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public final Number getColorFlow() {
      return (Number)this.colorFlowDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public final Number getEffect() {
      return (Number)this.effectDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }


   public final Number getInnerRim() {
      return (Number)this.innerRimDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return this.execute;
   }











   public final Number getThickness() {
      return (Number)this.thicknessDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final Number getGlowSize() {
      return (Number)this.glowSizeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public HandChamsPresetFeature(
      String str,
      String str2,
      String str3,
      Function0 action,
      double doubleVal,
      double doubleVal2,
      double doubleVal3,
      double doubleVal4,
      double doubleVal5,
      double doubleVal6,
      double doubleVal7,
      double doubleVal8,
      double doubleVal9,
      Double doubleVal10,
      Color color,
      Color color2,
      Color color3,
      Color color4,
      Color color5
   ) {
      this.execute = VisualsModule.INSTANCE.getConfigManager().getOrCreateCategory("Hand Chams: " + str, ((kotlin.jvm.functions.Function0) () -> HandChamsPresetFeature.matchesFunction(action)));
      this.intensityDelegate = FeatureBase.numberSettingWithDefaults(this, doubleVal, "Intensity", "Brightness of the fill", 0.0, 2.0, 2, null, null, null, 448, null);
      this.scaleDelegate = FeatureBase.numberSettingWithDefaults(
         this, doubleVal2, "Pattern Scale", "Higher values make the pattern smaller and denser", 0.2, 4.0, 2, null, null, null, 448, null
      );
      this.starDensityDelegate = FeatureBase.numberSettingWithDefaults(this, doubleVal3, "Star Density", null, 0.0, 1.0, 2, null, null, null, 452, null);
      this.innerRimDelegate = FeatureBase.numberSettingWithDefaults(
         this, doubleVal4, "Inner Rim Glow", "Light along the inside of the edge", 0.0, 1.5, 2, null, null, null, 448, null
      );
      this.effectDelegate = FeatureBase.numberSettingWithDefaults(this, doubleVal5, str2, str3, 0.0, 1.0, 2, null, null, null, 448, null);
      this.thicknessDelegate = FeatureBase.numberSettingWithDefaults(this, doubleVal6, "Outline Thickness", null, 0.0, 12.0, 1, null, null, null, 452, null);
      this.softnessDelegate = FeatureBase.numberSettingWithDefaults(this, doubleVal7, "Outline Softness", null, 0.0, 4.0, 2, null, null, null, 452, null);
      this.glowSizeDelegate = FeatureBase.numberSettingWithDefaults(this, doubleVal8, "Glow Size", null, 0.0, 40.0, 1, null, null, null, 452, null);
      this.glowStrengthDelegate = FeatureBase.numberSettingWithDefaults(this, doubleVal9, "Glow Strength", null, 0.0, 1.5, 2, null, null, null, 452, null);
      this.colorFlowDelegate = FeatureBase.numberSettingWithDefaults(
         this,
         doubleVal10 != null ? doubleVal10 : 0.0,
         "Color Flow",
         "How fast the outline colors move along the edge",
         0.0,
         3.0,
         2,
         null,
         ((kotlin.jvm.functions.Function0) () -> HandChamsPresetFeature.matchesScore(doubleVal10)),
         null,
         320,
         null
      );
      this.colorADelegate = FeatureBase.colorSettingWithDefaults(this, color, "Color A", null, null, null, 28, null);
      this.colorBDelegate = FeatureBase.colorSettingWithDefaults(this, color2, "Color B", null, null, null, 28, null);
      this.deepColorDelegate = FeatureBase.colorSettingWithDefaults(this, color3, "Deep Color", "The darkest color of the fill", null, null, 24, null);
      this.outlineColorDelegate = FeatureBase.colorSettingWithDefaults(this, color4, "Outline Color", null, null, null, 28, null);
      this.outlineColor2Delegate = FeatureBase.colorSettingWithDefaults(this, color5, "Outline Color 2", null, null, null, 28, null);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(HandChamsPresetFeature.class, "intensity", "getIntensity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "scale", "getScale()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "starDensity", "getStarDensity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "innerRim", "getInnerRim()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "effect", "getEffect()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "thickness", "getThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "softness", "getSoftness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "glowSize", "getGlowSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "glowStrength", "getGlowStrength()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "colorFlow", "getColorFlow()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "colorA", "getColorA()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "colorB", "getColorB()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "deepColor", "getDeepColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "outlineColor", "getOutlineColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(HandChamsPresetFeature.class, "outlineColor2", "getOutlineColor2()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

}
