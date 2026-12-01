package zip.nebula.client.feature.routes.engine;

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
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsProfileTracker;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;

public final class PathfindingSettingsFeature implements FeatureBase {
   public static final PathfindingSettingsFeature INSTANCE = new PathfindingSettingsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(PathfindingModule.INSTANCE.getConfigManager(), "General", null, 2, null);
   public static final ToggleSetting advancedSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Show Advanced Settings", null, null, null, 28, null);
   public static final ToggleSetting parkourSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Parkour", "Jumps gaps while walking. Paths take longer to calculate.", null, null, 24, null
   );
   public static final SliderSetting predictionBudgetSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      2.0,
      "Prediction Budget",
      "Planning time budget per tick in milliseconds.",
      0.5,
      5.0,
      1,
      null,
      ((kotlin.jvm.functions.Function0) PathfindingSettingsFeature::shouldAdvancedNow),
      null,
      320,
      null
   );
   public static final ToggleSetting pathSmoothingSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Path Smoothing", "Disable to render and execute every raw A* node", ((kotlin.jvm.functions.Function0) PathfindingSettingsFeature::shouldAdvanced), null, 16, null
   );
   public static final ToggleSetting performanceLoggingSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Performance Logging", "Enable this only if you experience stuttering and you're about to send a bug report.", null, null, 24, null
   );

   public final boolean getPathSmoothing() {
      return (Boolean)pathSmoothingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final boolean getParkour() {
      return (Boolean)parkourSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final WalkCosts resolvePhysicsProfile(boolean flag) {
      return PlayerPhysicsProfileTracker.INSTANCE.resolvePhysicsProfile(flag);
   }

   public static final boolean shouldAdvanced() {
      return !INSTANCE.getAdvanced() || !NebulaClient.INSTANCE.isDevUser();
   }






   public final boolean getAdvanced() {
      return (Boolean)advancedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return generalCategory;
   }











   public static final boolean shouldAdvancedNow() {
      return !INSTANCE.getAdvanced();
   }

   public final Number getPredictionBudget() {
      return (Number)predictionBudgetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(PathfindingSettingsFeature.class, "advanced", "getAdvanced()Z", 0),
         new PropertyReference1Impl(PathfindingSettingsFeature.class, "parkour", "getParkour()Z", 0),
         new PropertyReference1Impl(PathfindingSettingsFeature.class, "predictionBudget", "getPredictionBudget()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PathfindingSettingsFeature.class, "pathSmoothing", "getPathSmoothing()Z", 0),
         new PropertyReference1Impl(PathfindingSettingsFeature.class, "performanceLogging", "getPerformanceLogging()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final boolean getPerformanceLogging() {
      return (Boolean)performanceLoggingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

}
