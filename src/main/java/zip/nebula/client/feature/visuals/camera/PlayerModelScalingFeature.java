package zip.nebula.client.feature.visuals.camera;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.event.RenderEvents.LivingEntityScaleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;

public final class PlayerModelScalingFeature implements FeatureBase {
   public static final PlayerModelScalingFeature INSTANCE = new PlayerModelScalingFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory modelScalingCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Model Scaling", null, 2, null);
   public static final ToggleSetting scaleOwnPlayerSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Scale Own Player Model", null, null, null, 28, null);
   public static final SliderSetting ownPlayerScaleXSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Own Player Scale X", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactivePrimary), null, 324, null
   );
   public static final SliderSetting ownPlayerScaleYSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Own Player Scale Y", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactiveFallback), null, 324, null
   );
   public static final SliderSetting ownPlayerScaleZSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Own Player Scale Z", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactive), null, 324, null
   );
   public static final ToggleSetting scaleOtherPlayersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Scale Other Player Models", null, null, null, 28, null
   );
   public static final SliderSetting otherPlayerScaleXSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Other Player Scale X", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactiveSecondary), null, 324, null
   );
   public static final SliderSetting otherPlayerScaleYSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Other Player Scale Y", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactiveExtra), null, 324, null
   );
   public static final SliderSetting otherPlayerScaleZSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Other Player Scale Z", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactiveActive), null, 324, null
   );
   public static final ToggleSetting scaleMobsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Scale Mob Models", null, null, null, 28, null);
   public static final SliderSetting mobScaleXSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Mob Scale X", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactiveAux), null, 324, null
   );
   public static final SliderSetting mobScaleYSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Mob Scale Y", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactiveNext), null, 324, null
   );
   public static final SliderSetting mobScaleZSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Mob Scale Z", null, 0.1, 2.0, 2, null, ((kotlin.jvm.functions.Function0) PlayerModelScalingFeature::isInactiveAlt), null, 324, null
   );

   private Number getMobScaleX() {
      return (Number)mobScaleXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }





   public static final boolean isInactive() {
      return !INSTANCE.getScaleOwnPlayer();
   }

   private Number getOwnPlayerScaleX() {
      return (Number)ownPlayerScaleXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Number getOtherPlayerScaleX() {
      return (Number)otherPlayerScaleXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Number getOwnPlayerScaleY() {
      return (Number)ownPlayerScaleYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private boolean getScaleMobs() {
      return (Boolean)scaleMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private Number getOtherPlayerScaleZ() {
      return (Number)otherPlayerScaleZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean getScaleOwnPlayer() {
      return (Boolean)scaleOwnPlayerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Number getMobScaleY() {
      return (Number)mobScaleYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   private Number getOwnPlayerScaleZ() {
      return (Number)ownPlayerScaleZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getScaleOwnPlayer();
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getScaleOtherPlayers();
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getScaleOwnPlayer();
   }


   public static final boolean isInactiveExtra() {
      return !INSTANCE.getScaleOtherPlayers();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return modelScalingCategory;
   }











   private boolean getScaleOtherPlayers() {
      return (Boolean)scaleOtherPlayersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getScaleMobs();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "scaleOwnPlayer", "getScaleOwnPlayer()Z", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "ownPlayerScaleX", "getOwnPlayerScaleX()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "ownPlayerScaleY", "getOwnPlayerScaleY()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "ownPlayerScaleZ", "getOwnPlayerScaleZ()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "scaleOtherPlayers", "getScaleOtherPlayers()Z", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "otherPlayerScaleX", "getOtherPlayerScaleX()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "otherPlayerScaleY", "getOtherPlayerScaleY()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "otherPlayerScaleZ", "getOtherPlayerScaleZ()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "scaleMobs", "getScaleMobs()Z", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "mobScaleX", "getMobScaleX()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "mobScaleY", "getMobScaleY()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(PlayerModelScalingFeature.class, "mobScaleZ", "getMobScaleZ()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private Number getOtherPlayerScaleY() {
      return (Number)otherPlayerScaleYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private Number getMobScaleZ() {
      return (Number)mobScaleZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final boolean isInactiveNext() {
      return !INSTANCE.getScaleMobs();
   }

   @Subscribe
   private void onLivingEntityScaleEvent(LivingEntityScaleEvent livingEntityScaleEvent) {
      switch (livingEntityScaleEvent.getNoneOption()) {
         case OWN_PLAYER:
            if (!this.getScaleOwnPlayer()) {
               return;
            }

            livingEntityScaleEvent.applyRatio(this.getOwnPlayerScaleX().floatValue(), this.getOwnPlayerScaleY().floatValue(), this.getOwnPlayerScaleZ().floatValue());
            break;
         case OTHER_PLAYER:
            if (!this.getScaleOtherPlayers()) {
               return;
            }

            livingEntityScaleEvent.applyRatio(this.getOtherPlayerScaleX().floatValue(), this.getOtherPlayerScaleY().floatValue(), this.getOtherPlayerScaleZ().floatValue());
            break;
         case MOB:
            if (!this.getScaleMobs()) {
               return;
            }

            livingEntityScaleEvent.applyRatio(this.getMobScaleX().floatValue(), this.getMobScaleY().floatValue(), this.getMobScaleZ().floatValue());
            break;
         case NONE:
            return;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getScaleMobs();
   }

   public static final boolean isInactiveActive() {
      return !INSTANCE.getScaleOtherPlayers();
   }


   
}
