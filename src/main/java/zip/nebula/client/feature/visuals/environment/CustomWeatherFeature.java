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
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap.Types;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;

import net.minecraft.world.level.levelgen.Heightmap;
public final class CustomWeatherFeature implements FeatureBase {
   public static final CustomWeatherFeature INSTANCE = new CustomWeatherFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory customWeatherCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Custom Weather", null, 2, null);
   public static final DropdownSetting modeDelegate;
   public static final SliderSetting overcastSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      0.3,
      "Overcast",
      "How much the sky, fog and light dim while the weather is on",
      0.0,
      1.0,
      2,
      null,
      ((kotlin.jvm.functions.Function0) CustomWeatherFeature::isReadySecondary),
      null,
      320,
      null
   );
   public static final DropdownSetting qualityDelegate;
   public static final CustomRainWeatherFeature rainAmountFeature = new CustomRainWeatherFeature(((kotlin.jvm.functions.Function0) CustomWeatherFeature::isReadyFallback));
   public static final CustomSnowWeatherFeature snowAmountFeature = new CustomSnowWeatherFeature(((kotlin.jvm.functions.Function0) CustomWeatherFeature::isReady));
   public static final RandomSource randomSource = RandomSource.create();
   public static int tickCounter;

   public static final boolean isReady() {
      return INSTANCE.getMode() == 2;
   }


   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   public final boolean isReadyPrimary() {
      return this.getMode() != 0 && !this.hasRequiredRole();
   }

   public final float getRatio() {
      return this.getOvercast().floatValue();
   }




   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      WeatherSurfaceMapRenderer.INSTANCE.updateState();
   }

   @Subscribe
   private void onUnload(ChunkEvent.Unload unload) {
      if (this.isReadyPrimary()) {
         WeatherSurfaceMapRenderer.INSTANCE.applyCountFallback(unload.getChunk().getPos().x(), unload.getChunk().getPos().z());
      }
   }

   public static final boolean isReadySecondary() {
      return INSTANCE.getMode() == 0;
   }

   @Subscribe
   private void onPost(MinecraftTickEvent.Post post) {
      if (this.isReadyPrimary() && this.getMode() == 1 && rainAmountFeature.getSounds()) {
         Minecraft instance = Minecraft.getInstance();
         if (instance.level != null) {
            ClientLevel level = instance.level;
            if (!instance.isPaused()) {
               BlockPos pos = BlockPos.containing(instance.gameRenderer.mainCamera().position());
               BlockPos pos2 = null;
               byte sizeDp = 8;

               for (int i = 0; i < sizeDp; i++) {
                  int idx = pos.getX() + randomSource.nextInt(21) - 10;
                  int index = pos.getZ() + randomSource.nextInt(21) - 10;
                  int height = level.getHeight(Types.MOTION_BLOCKING, idx, index);
                  if (height > level.getMinY()) {
                     int index2 = pos.getY() - 10;
                     if ((height <= pos.getY() + 10) && (index2 <= height)) {
                        pos2 = new BlockPos(idx, height - 1, index);
                     }
                  }
               }

               if (pos2 != null) {
                  int index3 = randomSource.nextInt(3);
                  int index4 = tickCounter++;
                  if (index3 < index4) {
                     tickCounter = 0;
                     float amount = rainAmountFeature.getVolume().floatValue();
                     boolean flag = level.getHeight(Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) > Mth.floor(instance.gameRenderer.mainCamera().position().y);
                     if (pos2.getY() > pos.getY() + 1 && flag) {
                        level.playLocalSound(pos2, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F * amount, 0.5F, false);
                     } else {
                        level.playLocalSound(pos2, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F * amount, 1.0F, false);
                     }
                  }
               }
            }
         }
      }
   }

   public static final boolean isReadyFallback() {
      return INSTANCE.getMode() == 1;
   }

   private int getQuality() {
      return ((Number)qualityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public static final boolean isReadyExtra() {
      return INSTANCE.getMode() == 0;
   }


   public final CustomWeatherStyle getCustomWeatherStyle() {
      return !this.isReadyPrimary()
         ? null
         : new CustomWeatherStyle(
            this.getMode() == 2,
            this.getQuality(),
            (this.getMode() == 2 ? snowAmountFeature.getAmount() : rainAmountFeature.getAmount()).floatValue(),
            (this.getMode() == 2 ? snowAmountFeature.getWind() : rainAmountFeature.getWind()).floatValue(),
            rainAmountFeature.getDropVisibility().floatValue(),
            rainAmountFeature.getWetGround().floatValue(),
            rainAmountFeature.getPuddles().floatValue(),
            rainAmountFeature.getReflections().floatValue(),
            rainAmountFeature.getSplashes().floatValue(),
            snowAmountFeature.getFallSpeed().floatValue(),
            snowAmountFeature.getFlakeSize().floatValue(),
            snowAmountFeature.getCoverAmount().floatValue(),
            snowAmountFeature.getGroundCover() == 1,
            snowAmountFeature.getThickness().floatValue(),
            snowAmountFeature.getSparkle().floatValue()
         );
   }

   @Override
   public SettingCategory getSettingCategory() {
      return customWeatherCategory;
   }







   private Number getOvercast() {
      return (Number)overcastSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }





   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomWeatherFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(CustomWeatherFeature.class, "overcast", "getOvercast()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomWeatherFeature.class, "quality", "getQuality()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Off", "Rain", "Snow"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         0,
         "Mode",
         "Shows this weather everywhere under open sky, no matter the real weather. Real weather is hidden while it's on.",
         strs,
         null,
         null,
         48,
         null
      );
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Low", "Medium", "High"};
      qualityDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         1,
         "Weather Quality",
         "Amount of particles, reflection detail and the 3D snow distance",
         strs2,
         ((kotlin.jvm.functions.Function0) CustomWeatherFeature::isReadyExtra),
         null,
         32,
         null
      );
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (this.isReadyPrimary()) {
         WeatherSurfaceMapRenderer.INSTANCE.applyCountExtra(changed.getPos().getX(), changed.getPos().getZ());
      }
   }

}
