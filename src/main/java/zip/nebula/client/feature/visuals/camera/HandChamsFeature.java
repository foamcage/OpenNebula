package zip.nebula.client.feature.visuals.camera;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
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

public final class HandChamsFeature implements FeatureBase {
   public static final HandChamsFeature INSTANCE = new HandChamsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory handChamsCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Hand Chams", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Hand Chams", "Paints your first-person hand and held items with an animated space shader", null, null, 24, null
   );
   public static final DropdownSetting presetDelegate;
   public static final DropdownSetting patternSpaceDelegate;
   public static final SliderSetting fillOpacitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      0.95,
      "Fill Opacity",
      "Opacity of the shader fill over the item. At 0 only the item and its outline are drawn",
      0.0,
      1.0,
      2,
      null,
      ((kotlin.jvm.functions.Function0) HandChamsFeature::isInactivePrimary),
      null,
      320,
      null
   );
   public static final SliderSetting outlineOpacitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Outline Opacity", "Opacity of the outline and its glow", 0.0, 1.0, 2, null, ((kotlin.jvm.functions.Function0) HandChamsFeature::isInactiveSecondary), null, 320, null
   );
   public static final SliderSetting modelDetailSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      0.25,
      "Model Detail",
      "How visible the item's own texture is under the fill. With this and Fill Opacity both at 0, only the outline is left",
      0.0,
      1.0,
      2,
      null,
      ((kotlin.jvm.functions.Function0) HandChamsFeature::isInactiveExtra),
      null,
      320,
      null
   );
   public static final SliderSetting speedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Speed", "Animation speed of the pattern", 0.0, 3.0, 2, null, ((kotlin.jvm.functions.Function0) HandChamsFeature::isInactiveAux), null, 320, null
   );
   public static final List items;



   private Number getModelDetail() {
      return (Number)modelDetailSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }



   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   private int getPreset() {
      return ((Number)presetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   private int getPatternSpace() {
      return ((Number)patternSpaceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   private Number getFillOpacity() {
      return (Number)fillOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Number getOutlineOpacity() {
      return (Number)outlineOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Number getSpeed() {
      return (Number)speedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final HandChamsStyle getHandChamsStyle() {
      if (this.getEnabled() && !this.hasRequiredRole()) {
         int idx = RangesKt.coerceIn(this.getPreset(), CollectionsKt.getIndices(items));
         HandChamsPresetFeature intensityFeature = (HandChamsPresetFeature)items.get(idx);
         return new HandChamsStyle(
            idx,
            this.getPatternSpace(),
            this.getFillOpacity().floatValue(),
            intensityFeature.getIntensity().floatValue(),
            this.getSpeed().floatValue(),
            intensityFeature.getScale().floatValue(),
            intensityFeature.getStarDensity().floatValue(),
            this.getModelDetail().floatValue(),
            intensityFeature.getInnerRim().floatValue(),
            intensityFeature.getEffect().floatValue(),
            intensityFeature.getThickness().floatValue(),
            this.getOutlineOpacity().floatValue(),
            intensityFeature.getSoftness().floatValue(),
            intensityFeature.getGlowSize().floatValue(),
            intensityFeature.getGlowStrength().floatValue(),
            intensityFeature.getColorFlow().floatValue(),
            intensityFeature.getColorA().getRGB(),
            intensityFeature.getColorB().getRGB(),
            intensityFeature.getDeepColor().getRGB(),
            intensityFeature.getOutlineColor().getRGB(),
            intensityFeature.getOutlineColor2().getRGB()
         );
      } else {
         return null;
      }
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isReady() {
      return INSTANCE.getEnabled() && INSTANCE.getPreset() == 0;
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isReadyPrimary() {
      return INSTANCE.getEnabled() && INSTANCE.getPreset() == 2;
   }

   public static final boolean isReadySecondary() {
      return INSTANCE.getEnabled() && INSTANCE.getPreset() == 1;
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getEnabled();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return handChamsCategory;
   }











   public static final boolean isInactiveAux() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(HandChamsFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(HandChamsFeature.class, "preset", "getPreset()I", 0),
         new PropertyReference1Impl(HandChamsFeature.class, "patternSpace", "getPatternSpace()I", 0),
         new PropertyReference1Impl(HandChamsFeature.class, "fillOpacity", "getFillOpacity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsFeature.class, "outlineOpacity", "getOutlineOpacity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsFeature.class, "modelDetail", "getModelDetail()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(HandChamsFeature.class, "speed", "getSpeed()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Nebula", "Deep Space", "Prism"};
      presetDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Preset", null, strs, ((kotlin.jvm.functions.Function0) HandChamsFeature::isInactive), null, 36, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Screen", "Follows Hand", "World"};
      patternSpaceDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         0,
         "Pattern Space",
         "Screen keeps the pattern still while the hand moves through it. Follows Hand moves it with the hand. World fixes it in the world, so turning the camera moves the pattern across the hand.",
         strs2,
         ((kotlin.jvm.functions.Function0) HandChamsFeature::isInactiveFallback),
         null,
         32,
         null
      );
      HandChamsPresetFeature[] intensityFeatures = new HandChamsPresetFeature[]{
         new HandChamsPresetFeature(
            "Nebula",
            "Cloud Warp",
            "How strongly the gas clouds swirl into each other",
            ((kotlin.jvm.functions.Function0) HandChamsFeature::isReady),
            1.1,
            1.2,
            0.5,
            0.35,
            0.6,
            2.5,
            0.8,
            14.0,
            0.6,
            0.6,
            new Color(9063935),
            new Color(3120127),
            new Color(656416),
            new Color(14268671),
            new Color(8368895)
         ),
         new HandChamsPresetFeature(
            "Deep Space",
            "Star Drift",
            "How fast the star layers drift past each other",
            ((kotlin.jvm.functions.Function0) HandChamsFeature::isReadySecondary),
            1.0,
            1.0,
            0.85,
            0.2,
            0.5,
            1.5,
            0.6,
            8.0,
            0.35,
            0.0,
            new Color(3877514),
            new Color(1789856),
            new Color(131852),
            new Color(16777215),
            new Color(10476799)
         ),
         new HandChamsPresetFeature(
            "Prism",
            "Color Swirl",
            "How much the colors swirl instead of running in straight bands",
            ((kotlin.jvm.functions.Function0) HandChamsFeature::isReadyPrimary),
            1.05,
            1.0,
            0.4,
            0.3,
            0.5,
            3.5,
            0.7,
            10.0,
            0.4,
            null,
            new Color(7000575),
            new Color(13134847),
            new Color(1181744),
            new Color(16777215),
            new Color(16756976)
         )
      };
      items = CollectionsKt.listOf(intensityFeatures);
   }

}
