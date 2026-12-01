package zip.nebula.client.feature.visuals.camera;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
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

public final class MotionBlurFeature implements FeatureBase {
   public static final MotionBlurFeature INSTANCE = new MotionBlurFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory motionBlurCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Motion Blur", null, 2, null);
   public static final int[] countArray;
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Motion Blur",
      "Blurs the world along the camera's motion like a camera shutter. Your hand and the HUD stay sharp",
      null,
      null,
      24,
      null
   );
   public static final SliderSetting shutterSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      8.3,
      "Shutter Speed",
      "How long each frame is exposed. Longer exposures leave longer trails. The same motion blurs the same at any FPS",
      1.0,
      33.0,
      1,
      DurationUnit.MILLISECONDS,
      ((kotlin.jvm.functions.Function0) MotionBlurFeature::isInactive),
      null,
      256,
      null
   );
   public static final DropdownSetting qualityDelegate;





   private Number getShutterSpeed() {
      return (Number)shutterSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   private int getQuality() {
      return ((Number)qualityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final MotionBlurStyle getMotionBlurStyle() {
      return this.getEnabled() && !this.hasRequiredRole()
         ? new MotionBlurStyle(
            (long)(this.getShutterSpeed().doubleValue() * 1000000.0), countArray[RangesKt.coerceIn(this.getQuality(), ArraysKt.getIndices(countArray))]
         )
         : null;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return motionBlurCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MotionBlurFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(MotionBlurFeature.class, "shutterSpeed", "getShutterSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(MotionBlurFeature.class, "quality", "getQuality()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      int[] idxs = new int[]{8, 16, 24};
      countArray = idxs;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Low", "Medium", "High"};
      qualityDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         1,
         "Quality",
         "Samples per pixel. Higher gives smoother trails on fast turns but costs more GPU time",
         strs,
         ((kotlin.jvm.functions.Function0) MotionBlurFeature::isInactivePrimary),
         null,
         32,
         null
      );
   }

}
