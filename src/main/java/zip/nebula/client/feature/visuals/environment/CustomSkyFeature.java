package zip.nebula.client.feature.visuals.environment;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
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

import net.minecraft.world.level.dimension.DimensionType;
public final class CustomSkyFeature implements FeatureBase {
   public static final CustomSkyFeature INSTANCE = new CustomSkyFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory customSkyCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Custom Sky", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Custom Sky", "Replaces the sky with animated shader skies", null, null, 24, null
   );
   public static final DropdownSetting overworldSkyDelegate;
   public static final DropdownSetting endSkyDelegate;
   public static final DropdownSetting netherSkyDelegate;
   public static final DropdownSetting sunAndMoonDelegate;
   public static final DropdownSetting qualityDelegate;
   public static final SliderSetting brightnessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Brightness", null, 0.0, 2.0, 2, null, ((kotlin.jvm.functions.Function0) CustomSkyFeature::isInactiveSecondary), null, 324, null
   );
   public static final SliderSetting saturationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Saturation", null, 0.0, 1.5, 2, null, ((kotlin.jvm.functions.Function0) CustomSkyFeature::isInactiveAux), null, 324, null
   );
   public static final String[] labelArray;
   public static final String[] labelArrayPrimary;
   public static final String[] labelArraySecondary;
   public static final List items;


   private int getSunAndMoon() {
      return ((Number)sunAndMoonDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
   }

   public static final boolean isReady() {
      return INSTANCE.canHandleSkybox(Skybox.NONE, 4);
   }

   public static final boolean isReadyPrimary() {
      return INSTANCE.canHandleSkybox(Skybox.NONE, 1);
   }

   private int getEndSky() {
      return ((Number)endSkyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }




   public static final boolean isReadySecondary() {
      return INSTANCE.canHandleSkybox(Skybox.NONE, 3);
   }

   private int getNetherSky() {
      return ((Number)netherSkyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean isReadyFallback() {
      return INSTANCE.canHandleSkybox(Skybox.OVERWORLD, 3);
   }

   private List resolveItemsForCountArray(int... idxs) {
      int[] idxs2 = idxs;
      Collection list = new ArrayList(idxs.length);
      int idx = 0;

      for (int i = idxs.length; idx < i; idx++) {
         int index = idxs2[idx];
         list.add(new Color(index));
      }

      return (List)list;
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled();
   }

   private Number getBrightness() {
      return (Number)brightnessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private boolean canHandleSkybox(Skybox skybox, int idx) {
      return this.getEnabled() && this.resolveCountForSkybox(skybox) == idx;
   }

   private int resolveCountForSkybox(Skybox skybox) {
      return switch (skybox) {
         case OVERWORLD -> this.getOverworldSky();
         case END -> this.getEndSky();
         case NONE -> this.getNetherSky();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private Number getSaturation() {
      return (Number)saturationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public final CustomSkyStyle computeCustomSkyStyle(Skybox skybox) {
      if (this.getEnabled() && !this.hasRequiredRole()) {
         int idx = this.resolveCountForSkybox(skybox);
         if (idx == 0) {
            return null;
         } else {
            Iterable iterable = items;
            Iterator it = iterable.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {

               Object item = it.next();
               CustomSkyPresetFeature starDensityFeature = (CustomSkyPresetFeature)item;
               if (starDensityFeature.getSkybox() == skybox && starDensityFeature.getCount() == idx) {
                  obj = item;
                  break;
               }
            }

            obj = (CustomSkyPresetFeature)obj;
            if ((CustomSkyPresetFeature)obj == null) {
               return null;
            } else {
               CustomSkyPresetFeature starDensityFeature2 = (CustomSkyPresetFeature)obj;
               int countPrimary = starDensityFeature2.getCountPrimary();
               boolean isEnabledPrimary = starDensityFeature2.isEnabledPrimary();
               int sunAndMoon = this.getSunAndMoon();
               int quality = this.getQuality();
               float amount = this.getBrightness().floatValue();
               float amount2 = this.getSaturation().floatValue();
               float amount3 = starDensityFeature2.getMotionSpeed().floatValue();
               float amount4 = starDensityFeature2.isEnabled() ? starDensityFeature2.getStarDensity().floatValue() : 0.0F;
               Integer[] intVals = new Integer[]{
                  starDensityFeature2.getColor1().getRGB(),
                  starDensityFeature2.getColor2().getRGB(),
                  starDensityFeature2.getColor3().getRGB(),
                  starDensityFeature2.getColor4().getRGB(),
                  starDensityFeature2.getColor5().getRGB(),
                  starDensityFeature2.getColor6().getRGB(),
                  starDensityFeature2.getColor7().getRGB()
               };
               return new CustomSkyStyle(
                  skybox,
                  countPrimary,
                  isEnabledPrimary,
                  sunAndMoon,
                  quality,
                  amount,
                  amount2,
                  amount3,
                  amount4,
                  starDensityFeature2.getFeature().floatValue(),
                  starDensityFeature2.getEffect().floatValue(),
                  starDensityFeature2.getClouds().floatValue(),
                  starDensityFeature2.getHaze().floatValue(),
                  starDensityFeature2.getFlash().floatValue(),
                  CollectionsKt.listOf(intVals)
               );
            }
         }
      } else {
         return null;
      }
   }

   public static final boolean isReadyExtra() {
      return INSTANCE.canHandleSkybox(Skybox.NONE, 2);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isReadyAux() {
      return INSTANCE.canHandleSkybox(Skybox.OVERWORLD, 4);
   }

   public static final boolean isReadyNext() {
      return INSTANCE.canHandleSkybox(Skybox.END, 2);
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isReadyAlt() {
      return INSTANCE.canHandleSkybox(Skybox.OVERWORLD, 2);
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isReadyActive() {
      return INSTANCE.canHandleSkybox(Skybox.END, 1);
   }

   public static final boolean isReadyCached() {
      return INSTANCE.canHandleSkybox(Skybox.END, 3);
   }

   private int getOverworldSky() {
      return ((Number)overworldSkyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isReadyPending() {
      return INSTANCE.canHandleSkybox(Skybox.OVERWORLD, 1);
   }


   public static final boolean isInactiveNext() {
      return !INSTANCE.getEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return customSkyCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomSkyFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CustomSkyFeature.class, "overworldSky", "getOverworldSky()I", 0),
         new PropertyReference1Impl(CustomSkyFeature.class, "endSky", "getEndSky()I", 0),
         new PropertyReference1Impl(CustomSkyFeature.class, "netherSky", "getNetherSky()I", 0),
         new PropertyReference1Impl(CustomSkyFeature.class, "sunAndMoon", "getSunAndMoon()I", 0),
         new PropertyReference1Impl(CustomSkyFeature.class, "quality", "getQuality()I", 0),
         new PropertyReference1Impl(CustomSkyFeature.class, "brightness", "getBrightness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomSkyFeature.class, "saturation", "getSaturation()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Vanilla", "Soft Nebula", "Milky Way", "Cosmic Clouds", "Comet"};
      overworldSkyDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Overworld Sky", null, strs, ((kotlin.jvm.functions.Function0) CustomSkyFeature::isInactive), null, 36, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Vanilla", "Void Nebula", "Rift Tears", "Astral Sea"};
      endSkyDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 1, "End Sky", "Used on The End and in the Rift", strs2, ((kotlin.jvm.functions.Function0) CustomSkyFeature::isInactiveNext), null, 32, null
      );
      featureBase = INSTANCE;
      String[] strs3 = new String[]{"Vanilla", "Ember Haze", "Crimson Nebula", "Ash Storm", "Infernal Eclipse"};
      netherSkyDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 1, "Nether Sky", "Used on the Crimson Isle and in Kuudra's Hollow", strs3, ((kotlin.jvm.functions.Function0) CustomSkyFeature::isInactivePrimary), null, 32, null
      );
      featureBase = INSTANCE;
      String[] strs4 = new String[]{"Vanilla", "Custom", "Hidden"};
      sunAndMoonDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Sun & Moon", "How the sun and moon are drawn over an Overworld custom sky", strs4, ((kotlin.jvm.functions.Function0) CustomSkyFeature::isInactiveFallback), null, 32, null
      );
      featureBase = INSTANCE;
      String[] strs5 = new String[]{"Low", "Medium", "High"};
      qualityDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 1, "Sky Quality", "Resolution and refresh rate of the cached sky", strs5, ((kotlin.jvm.functions.Function0) CustomSkyFeature::isInactiveExtra), null, 32, null
      );
      String[] strs6 = new String[]{"Day Zenith", "Day Horizon", "Night Zenith", "Night Horizon", "Sunset", "Accent A", "Accent B"};
      labelArray = strs6;
      String[] strs7 = new String[]{"Zenith", "Horizon", "Void", null, "Glow", "Accent A", "Accent B"};
      labelArrayPrimary = strs7;
      String[] strs8 = new String[]{"Zenith", "Horizon", "Below", null, "Glow", "Accent A", "Accent B"};
      labelArraySecondary = strs8;
      CustomSkyPresetFeature[] starDensityFeatures = new CustomSkyPresetFeature[11];
      Skybox OVERWORLD = Skybox.OVERWORLD;
      Function0 action = CustomSkyFeature::isReadyPending;
      int[] idxs = new int[]{8031424, 12830430, 526360, 1907768, 12881562, 8219576, 5077416};
      starDensityFeatures[0] = new CustomSkyPresetFeature(OVERWORLD, 1, 0, "Soft Nebula", action, "Nebula", "Cloud Warp", "Day Wisps", labelArray, INSTANCE.resolveItemsForCountArray(idxs));
      Skybox OVERWORLD2 = Skybox.OVERWORLD;
      String[] strs9 = labelArray;
      int[] idxs2 = new int[]{7179709, 12110044, 329487, 1383212, 13212280, 14207920, 9347784};
      List list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[1] = new CustomSkyPresetFeature(OVERWORLD2, 2, 1, "Milky Way", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyAlt), "Milky Way", "Band Width", "Day Wisps", strs9, list, 0.7);
      Skybox OVERWORLD3 = Skybox.OVERWORLD;
      strs9 = labelArray;
      idxs2 = new int[]{7377088, 12634843, 461078, 1711155, 12882570, 8021680, 4878240};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[2] = new CustomSkyPresetFeature(OVERWORLD3, 3, 2, "Cosmic Clouds", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyFallback), "Nebula Behind", "Cloud Thickness", "Cloud Cover", strs9, list, 0.55, true);
      OVERWORLD = Skybox.OVERWORLD;
      action = ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyAux);
      idxs = new int[]{7311295, 12372699, 395539, 1449006, 13079932, 14731424, 8959200};
      starDensityFeatures[3] = new CustomSkyPresetFeature(OVERWORLD, 4, 3, "Comet", action, "Comet", "Tail Length", "Day Wisps", labelArray, INSTANCE.resolveItemsForCountArray(idxs));
      Skybox END = Skybox.END;
      strs9 = labelArrayPrimary;
      idxs2 = new int[]{460045, 1708582, 197125, 0, 9067716, 8015784, 4018058};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[4] = new CustomSkyPresetFeature(END, 1, 10, "Void Nebula", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyActive), "Nebula", "Cloud Warp", "End Flashes", strs9, list, 0.4, 0.6);
      Skybox END2 = Skybox.END;
      strs9 = labelArrayPrimary;
      idxs2 = new int[]{525839, 1840166, 197125, 0, 13667032, 12610512, 5214128};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[5] = new CustomSkyPresetFeature(END2, 2, 12, "Rift Tears", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyNext), "Cracks", "Crack Width", "End Flashes", strs9, list, 0.4, 0.6);
      Skybox END3 = Skybox.END;
      strs9 = labelArrayPrimary;
      idxs2 = new int[]{395282, 1382956, 197384, 0, 10124240, 11832032, 5208240};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[6] = new CustomSkyPresetFeature(END3, 3, 13, "Astral Sea", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyCached), "Ribbons", "Wave Density", "End Flashes", strs9, list, 0.4, 0.6);
      Skybox NONE = Skybox.NONE;
      strs9 = labelArraySecondary;
      idxs2 = new int[]{1312262, 3806224, 656131, 0, 12603434, 9058858, 3807774};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[7] = new CustomSkyPresetFeature(NONE, 1, 20, "Ember Haze", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyPrimary), "Smoke", "Smoke Warp", "Embers", strs9, list, false);
      Skybox NONE2 = Skybox.NONE;
      strs9 = labelArraySecondary;
      idxs2 = new int[]{787464, 2756116, 393731, 0, 11550800, 11024974, 4857920};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[8] = new CustomSkyPresetFeature(NONE2, 2, 21, "Crimson Nebula", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadyExtra), "Nebula", "Cloud Warp", strs9, list, 0.3);
      Skybox NONE3 = Skybox.NONE;
      strs9 = labelArraySecondary;
      idxs2 = new int[]{1181704, 3347471, 525059, 0, 13658672, 16756848, 3810852};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[9] = new CustomSkyPresetFeature(NONE3, 3, 22, "Ash Storm", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReadySecondary), "Clouds", "Cloud Thickness", "Cloud Cover", "Lightning", strs9, list, 0.6, 0.7, false, true);
      Skybox NONE4 = Skybox.NONE;
      strs9 = labelArraySecondary;
      idxs2 = new int[]{853255, 3018768, 393731, 0, 12601898, 15769712, 4857896};
      list = INSTANCE.resolveItemsForCountArray(idxs2);
      starDensityFeatures[10] = new CustomSkyPresetFeature(NONE4, 4, 23, "Infernal Eclipse", ((kotlin.jvm.functions.Function0) CustomSkyFeature::isReady), "Eclipse", "Size", strs9, list, false);
      items = CollectionsKt.listOf(starDensityFeatures);
   }

   private int getQuality() {
      return ((Number)qualityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
   }


   
}
