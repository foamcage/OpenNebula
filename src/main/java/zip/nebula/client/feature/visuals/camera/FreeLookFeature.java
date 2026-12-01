package zip.nebula.client.feature.visuals.camera;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.InputEvents.KeyPressedEvent;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class FreeLookFeature implements FeatureBase {
   public static final FreeLookFeature INSTANCE = new FreeLookFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory freeLookCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Free Look", null, 2, null);
   public static final KeybindSetting toggleFreelookSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle FreeLook", null, ((kotlin.jvm.functions.Function1) boolVal -> FreeLookFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final DropdownSetting keybindModeDelegate;
   public static boolean ENABLED;
   public static Rotation rotation = Rotation.COMPANION.getRotationSecondary();
   public static CameraType cameraType = CameraType.FIRST_PERSON;
   public static double distance = 4.0;
   public static double distancePrimary = 4.0;
   public static double distanceSecondary = 4.0;
   public static boolean enabled;


   public final Rotation getRotation() {
      return rotation;
   }




   @Subscribe
   private void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
      if (ENABLED) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            AttributeMap attributes = player.getAttributes();
            if (attributes != null) {
               AttributeInstance instance = attributes.getInstance(Attributes.CAMERA_DISTANCE);
               if (instance != null) {
                  instance.setBaseValue(this.getDistance());
               }
            }
         }
      }
   }

   private void updateState() {
      if (ENABLED) {
         ENABLED = false;
         rotation = Rotation.COMPANION.getRotationSecondary();
         MinecraftAccessor.getInstance().options.setCameraType(cameraType);
         if (cameraType.isFirstPerson()) {
            MinecraftAccessor.getInstance().gameRenderer.checkEntityPostEffect(MinecraftAccessor.getInstance().getCameraEntity());
         }

         MinecraftAccessor.getInstance().levelRenderer.sectionOcclusionGraph().invalidate();
         if (enabled && MacroLifecycleManager.INSTANCE.hasState()) {
            MouseUngrabController.INSTANCE.requestUngrab();
         }

         enabled = false;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            AttributeMap attributes = player.getAttributes();
            if (attributes != null) {
               AttributeInstance instance = attributes.getInstance(Attributes.CAMERA_DISTANCE);
               if (instance != null) {
                  instance.setBaseValue(distance);
               }
            }
         }

         NebulaChatLogger.processTextSecondary("Free Look", "Disabled");
      }
   }

   private int getKeybindMode() {
      return ((Number)keybindModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   public static final Unit onEnabled(boolean flag) {
      switch (INSTANCE.getKeybindMode()) {
         case 0:
            if (flag) {
               if (!ENABLED) {
                  INSTANCE.updateStatePrimary();
               } else {
                  INSTANCE.updateState();
               }
            }
            break;
         case 1:
            if (flag) {
               INSTANCE.updateStatePrimary();
            } else {
               INSTANCE.updateState();
            }
      }

      return Unit.INSTANCE;
   }

   private void updateStatePrimary() {
      if (!ENABLED && MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         ENABLED = true;
         rotation = Rotation.COMPANION.getRotationSecondary();
         cameraType = MinecraftAccessor.getInstance().options.getCameraType();
         distancePrimary = 4.0;
         distanceSecondary = 4.0;
         distance = MinecraftAccessor.getPlayer().getAttributes().getInstance(Attributes.CAMERA_DISTANCE).getBaseValue();
         InputController.INSTANCE.setClickCount(MinecraftAccessor.getInstance().options.keyTogglePerspective, 0);
         MinecraftAccessor.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
         if (cameraType.isFirstPerson()) {
            MinecraftAccessor.getInstance().gameRenderer.checkEntityPostEffect(null);
         }

         MinecraftAccessor.getInstance().levelRenderer.sectionOcclusionGraph().invalidate();
         enabled = MouseUngrabController.INSTANCE.isMouseUngrabbed();
         if (enabled) {
            MouseUngrabController.INSTANCE.requestRegrab();
         }

         NebulaChatLogger.processTextAlternate("Free Look", "Enabled");
      }
   }

   public final void applyDistance(double doubleVal) {
      distancePrimary = Math.clamp(distancePrimary - doubleVal, 1.0, 32.0);
   }

   public final void applyDistance(double doubleVal, double doubleVal2) {
      float amount = (float)doubleVal2 * 0.15F;
      float amount2 = (float)doubleVal * 0.15F;
      rotation = rotation.copy(amount2, amount).getRotation();
   }

   public final double getDistance() {
      distanceSecondary = distanceSecondary + (distancePrimary - distanceSecondary) * 0.2;
      return distanceSecondary;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return freeLookCategory;
   }











   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateState();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(
            FreeLookFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(FreeLookFeature.class, "keybindMode", "getKeybindMode()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Toggle", "Hold"};
      keybindModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Keybind Mode", null, strs, null, null, 52, null);
   }

   @Subscribe
   private void onKeyPressedEvent(KeyPressedEvent keyPressedEvent) {
      if (ENABLED
         && Objects.equals(keyPressedEvent.getKey(), InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyTogglePerspective))) {
         keyPressedEvent.cancel();
      }
   }

   public final boolean isENABLED() {
      return ENABLED;
   }

}
