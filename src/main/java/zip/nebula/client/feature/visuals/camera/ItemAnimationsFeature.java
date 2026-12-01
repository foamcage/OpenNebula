package zip.nebula.client.feature.visuals.camera;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import net.minecraft.world.InteractionHand;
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

public final class ItemAnimationsFeature implements FeatureBase {
   public static final ItemAnimationsFeature INSTANCE = new ItemAnimationsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory itemAnimationsCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Item Animations", null, 2, null);
   public static final ToggleSetting enabledScalingSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Item Scaling", "Negative values mirror the held item on given axis", null, null, 24, null
   );
   public static final SliderSetting itemScaleXSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Item Scale X", null, -3.0, 3.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveAux), null, 324, null
   );
   public static final SliderSetting itemScaleYSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Item Scale Y", null, -3.0, 3.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveCurrent), null, 324, null
   );
   public static final SliderSetting itemScaleZSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Item Scale Z", null, -3.0, 3.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactive), null, 324, null
   );
   public static final ToggleSetting enabledPositioningSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Item Positioning", null, null, null, 28, null);
   public static final SliderSetting itemPositionXSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Item Position X", null, -2.0, 2.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactivePrimary), null, 324, null
   );
   public static final SliderSetting itemPositionYSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Item Position Y", null, -2.0, 2.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveCached), null, 324, null
   );
   public static final SliderSetting itemPositionZSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Item Position Z", null, -2.0, 2.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveFallback), null, 324, null
   );
   public static final ToggleSetting enabledRotationSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Item Rotation", null, null, null, 28, null);
   public static final SliderSetting itemYawRotationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Item Yaw Rotation", null, -180.0, 180.0, 1, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveFinal), null, 324, null
   );
   public static final SliderSetting itemPitchRotationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Item Pitch Rotation", null, -180.0, 180.0, 1, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveInitial), null, 324, null
   );
   public static final SliderSetting itemRollRotationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Item Roll Rotation", null, -180.0, 180.0, 1, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveShared), null, 324, null
   );
   public static final ToggleSetting enableSwingModifierSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable adjustment of animation/swing speed of items", null, null, null, 28, null
   );
   public static final ToggleSetting disableEquipAnimationSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Disable equip animation",
      "Disables the equip animation when your held item changes",
      ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveExtra),
      null,
      16,
      null
   );
   public static final ToggleSetting disableSwingAnimationSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Disable swing animation", "Disables the held item swing animation", ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveAlt), null, 16, null
   );
   public static final SliderSetting swingXSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Swing X", null, 0.0, 2.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveNext), null, 324, null
   );
   public static final SliderSetting swingYSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Swing Y", null, 0.0, 2.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveScoped), null, 324, null
   );
   public static final SliderSetting swingZSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Swing Z", null, 0.0, 2.0, 2, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveActive), null, 324, null
   );
   public static final ToggleSetting ignoreMiningEffectsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Ignore mining effects when adjusting animation/swing speed of items", null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactivePending), null, 20, null
   );
   public static final ToggleSetting disableSwingAnimationBobbingSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Disable swing animation bobbing effect",
      "Get the 1.8 swing animation when enabled",
      ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveSecondary),
      null,
      16,
      null
   );
   public static final SliderSetting itemAnimationSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Item Animation Speed", "Speed the held item moves at", 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) ItemAnimationsFeature::isInactiveLocal), null, 320, null
   );

   @JvmStatic
   public static final void processPoseStack(PoseStack poseStack, InteractionHand interactionHand) {
      if (INSTANCE.getEnabledPositioning()) {
         if (!Intrinsics.areEqual(INSTANCE.getItemPositionX(), Double.valueOf(0.0))
            || !Intrinsics.areEqual(INSTANCE.getItemPositionY(), Double.valueOf(0.0))
            || !Intrinsics.areEqual(INSTANCE.getItemPositionZ(), Double.valueOf(0.0))) {
            double value = interactionHand == InteractionHand.MAIN_HAND ? 1.0 : -1.0;
            poseStack.translate(INSTANCE.getItemPositionX().doubleValue() * value, INSTANCE.getItemPositionY().doubleValue(), INSTANCE.getItemPositionZ().doubleValue());
         }
      }
   }

   public final boolean isReady() {
      return this.getEnableSwingModifier() && this.getIgnoreMiningEffects();
   }

   public final double getDistance() {
      return this.getItemAnimationSpeed().doubleValue();
   }

   private boolean getEnabledScaling() {
      return (Boolean)enabledScalingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public final boolean isReadyPrimary() {
      return this.getEnableSwingModifier() && this.getDisableSwingAnimation();
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabledScaling();
   }

   @JvmStatic
   public static final void processPoseStack(PoseStack poseStack) {
      if (INSTANCE.getEnabledRotation()) {
         if (!Intrinsics.areEqual(INSTANCE.getItemPitchRotation(), Double.valueOf(0.0))) {
            poseStack.mulPose(Axis.XP.rotationDegrees(INSTANCE.getItemPitchRotation().floatValue()));
         }

         if (!Intrinsics.areEqual(INSTANCE.getItemYawRotation(), Double.valueOf(0.0))) {
            poseStack.mulPose(Axis.YP.rotationDegrees(INSTANCE.getItemYawRotation().floatValue()));
         }

         if (!Intrinsics.areEqual(INSTANCE.getItemRollRotation(), Double.valueOf(0.0))) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(INSTANCE.getItemRollRotation().floatValue()));
         }
      }

      if (INSTANCE.getEnabledScaling()) {
         float amount = INSTANCE.getItemScaleX().floatValue();
         float amount2 = INSTANCE.getItemScaleY().floatValue();
         float amount3 = INSTANCE.getItemScaleZ().floatValue();
         if (amount != 1.0F || amount2 != 1.0F || amount3 != 1.0F) {
            poseStack.scale(amount, amount2, amount3);
         }
      }
   }

   public final boolean isReadySecondary() {
      return this.getEnableSwingModifier();
   }

   private boolean getDisableSwingAnimationBobbing() {
      return (Boolean)disableSwingAnimationBobbingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }

   public final float getRatio() {
      return this.getEnableSwingModifier() ? this.getSwingZ().floatValue() : 1.0F;
   }

   public final float getRatioPrimary() {
      return this.getEnableSwingModifier() ? this.getSwingX().floatValue() : 1.0F;
   }

   public final boolean isReadyFallback() {
      return this.getEnableSwingModifier() && this.getDisableSwingAnimationBobbing();
   }

   public final float getRatioSecondary() {
      return this.getEnableSwingModifier() ? this.getSwingY().floatValue() : 1.0F;
   }

   public final boolean isReadyExtra() {
      return this.getEnableSwingModifier() && this.getDisableEquipAnimation();
   }




   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabledPositioning();
   }

   private Number getItemYawRotation() {
      return (Number)itemYawRotationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnableSwingModifier();
   }

   private boolean getEnableSwingModifier() {
      return (Boolean)enableSwingModifierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   private boolean getDisableSwingAnimation() {
      return (Boolean)disableSwingAnimationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   private boolean getIgnoreMiningEffects() {
      return (Boolean)ignoreMiningEffectsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabledPositioning();
   }

   private Number getSwingX() {
      return (Number)swingXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getEnableSwingModifier();
   }

   private Number getSwingY() {
      return (Number)swingYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getEnabledScaling();
   }

   public static final boolean isInactiveNext() {
      return !INSTANCE.getEnableSwingModifier() || INSTANCE.getDisableSwingAnimation();
   }

   private Number getItemRollRotation() {
      return (Number)itemRollRotationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getEnableSwingModifier();
   }

   public static final boolean isInactiveActive() {
      return !INSTANCE.getEnableSwingModifier() || INSTANCE.getDisableSwingAnimation();
   }

   private Number getItemAnimationSpeed() {
      return (Number)itemAnimationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
   }

   private Number getItemPositionX() {
      return (Number)itemPositionXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Number getItemPositionY() {
      return (Number)itemPositionYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private Number getItemScaleY() {
      return (Number)itemScaleYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private Number getItemPitchRotation() {
      return (Number)itemPitchRotationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   private boolean getEnabledPositioning() {
      return (Boolean)enabledPositioningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean isInactiveCached() {
      return !INSTANCE.getEnabledPositioning();
   }

   public static final boolean isInactivePending() {
      return !INSTANCE.getEnableSwingModifier();
   }

   private Number getSwingZ() {
      return (Number)swingZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   public static final boolean isInactiveCurrent() {
      return !INSTANCE.getEnabledScaling();
   }

   public static final boolean isInactiveInitial() {
      return !INSTANCE.getEnabledRotation();
   }


   public static final boolean isInactiveFinal() {
      return !INSTANCE.getEnabledRotation();
   }

   private Number getItemPositionZ() {
      return (Number)itemPositionZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return itemAnimationsCategory;
   }


   public static final boolean isInactiveLocal() {
      return !INSTANCE.getEnableSwingModifier();
   }

   private Number getItemScaleZ() {
      return (Number)itemScaleZSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }










   public static final boolean isInactiveShared() {
      return !INSTANCE.getEnabledRotation();
   }

   private boolean getDisableEquipAnimation() {
      return (Boolean)disableEquipAnimationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ItemAnimationsFeature.class, "enabledScaling", "getEnabledScaling()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemScaleX", "getItemScaleX()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemScaleY", "getItemScaleY()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemScaleZ", "getItemScaleZ()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "enabledPositioning", "getEnabledPositioning()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemPositionX", "getItemPositionX()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemPositionY", "getItemPositionY()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemPositionZ", "getItemPositionZ()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "enabledRotation", "getEnabledRotation()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemYawRotation", "getItemYawRotation()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemPitchRotation", "getItemPitchRotation()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemRollRotation", "getItemRollRotation()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "enableSwingModifier", "getEnableSwingModifier()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "disableEquipAnimation", "getDisableEquipAnimation()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "disableSwingAnimation", "getDisableSwingAnimation()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "swingX", "getSwingX()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "swingY", "getSwingY()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "swingZ", "getSwingZ()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "ignoreMiningEffects", "getIgnoreMiningEffects()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "disableSwingAnimationBobbing", "getDisableSwingAnimationBobbing()Z", 0),
         new PropertyReference1Impl(ItemAnimationsFeature.class, "itemAnimationSpeed", "getItemAnimationSpeed()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private Number getItemScaleX() {
      return (Number)itemScaleXSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean getEnabledRotation() {
      return (Boolean)enabledRotationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean isInactiveScoped() {
      return !INSTANCE.getEnableSwingModifier() || INSTANCE.getDisableSwingAnimation();
   }

}
