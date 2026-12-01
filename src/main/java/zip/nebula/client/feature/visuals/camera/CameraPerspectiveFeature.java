package zip.nebula.client.feature.visuals.camera;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.CameraType;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class CameraPerspectiveFeature implements FeatureBase {
   public static final CameraPerspectiveFeature INSTANCE = new CameraPerspectiveFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory cameraCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Camera", null, 2, null);
   public static final KeybindSetting perspectiveKeybindSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Perspective Keybind",
      "Switches to third person.",
      ((kotlin.jvm.functions.Function1) (_a0) -> { CameraPerspectiveFeature.processPerspectiveKeybindFeature((CameraPerspectiveFeature)(INSTANCE), ((Boolean) _a0).booleanValue()); return kotlin.Unit.INSTANCE; }),
      null,
      null,
      48,
      null
   );
   public static final DropdownSetting keybindModeDelegate;
   public static final DropdownSetting perspectiveDelegate;
   public static final ToggleSetting noFrontViewSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "No Front View", "The vanilla perspective key only cycles first person and back third person.", null, null, 24, null
   );
   public static final ToggleSetting customDistanceSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Custom Distance", "Changes how far the third person camera sits from the player.", null, null, 24, null
   );
   public static final SliderSetting distanceSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 4.0, "Distance", null, 1.0, 32.0, 1, null, ((kotlin.jvm.functions.Function0) CameraPerspectiveFeature::isInactive), null, 324, null
   );
   public static final ToggleSetting scrollZoomSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Scroll Zoom", "In third person the scroll wheel zooms.", ((kotlin.jvm.functions.Function0) CameraPerspectiveFeature::isInactivePrimary), null, 16, null
   );
   public static final ToggleSetting clipThroughBlocksSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Clip Through Blocks", "The third person camera passes through blocks instead of moving closer to the player.", null, null, 24, null
   );
   public static final ToggleSetting thirdPersonCrosshairSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Third Person Crosshair", "Shows the crosshair in back third person, which vanilla hides.", null, null, 24, null
   );
   public static double distance;
   public static double distancePrimary = 4.0;
   public static long timestamp;


   public final boolean isReady() {
      return this.getClipThroughBlocks();
   }

   public final float transformRatio(float floatVal) {
      if (!this.isReadySecondary()) {
         return floatVal;
      } else {
         long nowNanos = System.nanoTime();
         double value = (double)(nowNanos - timestamp) / 1.0E9;
         timestamp = nowNanos;
         distancePrimary = distancePrimary + (this.getDistancePrimary() - distancePrimary) * (1.0 - Math.exp(-value * 12.0));
         return (float)distancePrimary;
      }
   }


   private boolean getScrollZoom() {
      return (Boolean)scrollZoomSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private void applyEnabled(boolean flag) {
      if (MinecraftAccessor.getPlayer() != null && !FreeLookFeature.INSTANCE.isENABLED() && !FreeCamFeature.INSTANCE.isENABLED()) {
         switch (this.getKeybindMode()) {
            case 0:
               if (flag) {
                  this.applyCameraType(
                     MinecraftAccessor.getInstance().options.getCameraType() == this.getCameraType() ? CameraType.FIRST_PERSON : this.getCameraType()
                  );
               }
               break;
            case 1:
               this.applyCameraType(flag ? this.getCameraType() : CameraType.FIRST_PERSON);
         }
      }
   }



   public final boolean isReadyPrimary() {
      return this.getThirdPersonCrosshair() && MinecraftAccessor.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
   }

   private boolean getThirdPersonCrosshair() {
      return (Boolean)thirdPersonCrosshairSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean getCustomDistance() {
      return (Boolean)customDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final void processPerspectiveKeybindFeature(CameraPerspectiveFeature perspectiveKeybindFeature, boolean flag) {
      perspectiveKeybindFeature.applyEnabled(flag);
   }

   private CameraType getCameraType() {
      return this.getPerspective() == 0 ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT;
   }

   private boolean getClipThroughBlocks() {
      return (Boolean)clipThroughBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private void applyCameraType(CameraType cameraType) {
      CameraType cameraType2 = MinecraftAccessor.getInstance().options.getCameraType();
      if (cameraType2 != cameraType) {
         MinecraftAccessor.getInstance().options.setCameraType(cameraType);
         if (cameraType2.isFirstPerson() != cameraType.isFirstPerson()) {
            MinecraftAccessor.getInstance()
               .gameRenderer
               .checkEntityPostEffect(cameraType.isFirstPerson() ? MinecraftAccessor.getInstance().getCameraEntity() : null);
         }
      }
   }

   private Number getDistance() {
      return (Number)distanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private int getKeybindMode() {
      return ((Number)keybindModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   private boolean isReadySecondary() {
      return this.getCustomDistance() && !FreeLookFeature.INSTANCE.isENABLED();
   }

   private boolean isReadyFallback() {
      return this.isReadySecondary()
         && this.getScrollZoom()
         && !FreeCamFeature.INSTANCE.isENABLED()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && !MinecraftAccessor.getInstance().options.getCameraType().isFirstPerson();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.getScrollZoom() || MinecraftAccessor.getInstance().options.getCameraType().isFirstPerson()) {
         distance = 0.0;
      }
   }

   public static final boolean isInactive() {
      return !INSTANCE.getCustomDistance();
   }

   public final CameraType transformCameraType(CameraType cameraType) {
      return this.getNoFrontView() && cameraType == CameraType.THIRD_PERSON_FRONT ? CameraType.FIRST_PERSON : cameraType;
   }

   public final boolean canHandleDistance(double doubleVal) {
      if (!this.isReadyFallback()) {
         return false;
      } else {
         double value = this.getDistance().doubleValue();
         distance = Math.clamp(value + distance - doubleVal, 1.0, 32.0) - value;
         return true;
      }
   }


   private boolean getNoFrontView() {
      return (Boolean)noFrontViewSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return cameraCategory;
   }



   public static final boolean isInactivePrimary() {
      return !INSTANCE.getCustomDistance();
   }









   private double getDistancePrimary() {
      return Math.clamp(this.getDistance().doubleValue() + distance, 1.0, 32.0);
   }

   private int getPerspective() {
      return ((Number)perspectiveDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(
            CameraPerspectiveFeature.class,
            "perspectiveKeybind",
            "getPerspectiveKeybind()Lzip/nebula/client/config/setting/Keybind;",
            0
         ),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "keybindMode", "getKeybindMode()I", 0),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "perspective", "getPerspective()I", 0),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "noFrontView", "getNoFrontView()Z", 0),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "customDistance", "getCustomDistance()Z", 0),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "distance", "getDistance()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "scrollZoom", "getScrollZoom()Z", 0),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "clipThroughBlocks", "getClipThroughBlocks()Z", 0),
         new PropertyReference1Impl(CameraPerspectiveFeature.class, "thirdPersonCrosshair", "getThirdPersonCrosshair()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Toggle", "Hold"};
      keybindModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Keybind Mode", null, strs, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Back", "Front"};
      perspectiveDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Perspective", "The view the keybind switches to.", strs2, null, null, 48, null);
   }


}
