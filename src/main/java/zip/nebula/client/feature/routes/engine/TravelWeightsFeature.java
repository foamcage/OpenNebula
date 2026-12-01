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
import zip.nebula.client.util.pathfinding.engine.ModeWeights;

public final class TravelWeightsFeature implements FeatureBase {
   public static final TravelWeightsFeature INSTANCE = new TravelWeightsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory travelWeightsCategory = ConfigManager.getOrCreateCategoryWithDefaults(PathfindingModule.INSTANCE.getConfigManager(), "Travel Weights", null, 2, null);
   public static final BannerSetting component = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE, "Weights far from 1.0 can make paths take longer to calculate.", null, BannerSetting.BannerLevel.WARNING, null, null, null, 58, null
   );
   public static final SliderSetting walkSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Walk Weight",
      "How much paths favor walking over the other travel modes. At 2.0 they walk where walking takes up to twice as long.",
      0.25,
      4.0,
      2,
      null,
      null,
      null,
      448,
      null
   );
   public static final SliderSetting aotvSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "AOTV Weight",
      "How much paths favor AOTV teleports over the other travel modes. At 2.0 they teleport where AOTV takes up to twice as long.",
      0.25,
      4.0,
      2,
      null,
      null,
      null,
      448,
      null
   );
   public static final SliderSetting etherwarpSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Etherwarp Weight",
      "How much paths favor etherwarps over the other travel modes. At 0.5 they only warp where warping is at least twice as fast.",
      0.25,
      4.0,
      2,
      null,
      null,
      null,
      448,
      null
   );
   public static final SliderSetting shortcutSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Etherwarp Shortcut Weight",
      "How much paths favor the Etherwarp Shortcut, the last warp onto the destination when Etherwarp isn't a travel mode.",
      0.25,
      4.0,
      2,
      null,
      null,
      null,
      448,
      null
   );
   public static final SliderSetting flySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Fly Weight",
      "How much paths favor flying over the other travel modes. Only used in the Garden.",
      0.25,
      4.0,
      2,
      null,
      null,
      null,
      448,
      null
   );





   private Number getEtherwarp() {
      return (Number)etherwarpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final ModeWeights getModeWeights() {
      return new ModeWeights(
         this.getWalk().floatValue(),
         this.getFly().floatValue(),
         this.getEtherwarp().floatValue(),
         this.getAotv().floatValue(),
         this.getShortcut().floatValue()
      );
   }


   @Override
   public SettingCategory getSettingCategory() {
      return travelWeightsCategory;
   }











   private Number getWalk() {
      return (Number)walkSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TravelWeightsFeature.class, "warning", "getWarning()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(TravelWeightsFeature.class, "walk", "getWalk()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TravelWeightsFeature.class, "aotv", "getAotv()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TravelWeightsFeature.class, "etherwarp", "getEtherwarp()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TravelWeightsFeature.class, "shortcut", "getShortcut()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TravelWeightsFeature.class, "fly", "getFly()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private Number getAotv() {
      return (Number)aotvSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private Number getShortcut() {
      return (Number)shortcutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private Number getFly() {
      return (Number)flySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

}
