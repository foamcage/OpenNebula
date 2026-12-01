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
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
public final class FreeCamFeature implements FeatureBase {
   public static final FreeCamFeature INSTANCE = new FreeCamFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory freeCamCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Free Cam", null, 2, null);
   public static final KeybindSetting toggleFreecamSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle FreeCam", null, ((kotlin.jvm.functions.Function1) boolVal -> FreeCamFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final SliderSetting horizontalSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 50.0, "Horizontal Speed", null, 1, 100, 0, null, null, null, 484, null
   );
   public static final SliderSetting verticalSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 50.0, "Vertical Speed", null, 1, 100, 0, null, null, null, 484, null
   );
   public static final ToggleSetting rightClickToSpectateSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Right Click Player to Spectate", "Enables POV view of target player", null, null, 24, null
   );
   public static boolean ENABLED;
   public static Vec3 vec = Vec3.ZERO;
   public static Vec3 vecPrimary = Vec3.ZERO;
   public static Rotation rotation = Rotation.COMPANION.getRotationSecondary();
   public static RemotePlayer remotePlayer;
   public static MovementController.OverrideClientInput.OverridesSnapshot context;
   public static boolean enabled;
   public static boolean enabledPrimary;


   private void updateState() {
      if (ENABLED) {
         ENABLED = false;
         vec = Vec3.ZERO;
         vecPrimary = Vec3.ZERO;
         rotation = Rotation.COMPANION.getRotationSecondary();
         if (remotePlayer != null) {
            MinecraftAccessor.getInstance().setCameraEntity(null);
         }

         remotePlayer = null;
         if (enabledPrimary && MacroLifecycleManager.INSTANCE.hasState()) {
            MouseUngrabController.INSTANCE.requestUngrab();
         }

         enabledPrimary = false;
         if (context != null) {
            if (enabled && !MacroLifecycleManager.INSTANCE.hasState()) {
               MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            } else {
               MovementController.OverrideClientInput.Overrides.INSTANCE.releaseMatchingSnapshot(context);
            }

            context = null;
         }

         enabled = false;
         NebulaChatLogger.processTextSecondary("Free Cam", "Disabled");
      }
   }

   public final boolean isReady() {
      return ENABLED && remotePlayer == null;
   }

   public final Rotation getRotation() {
      return rotation;
   }

   public final Vec3 resolveVecForRatio(float floatVal) {
      return vecPrimary.lerp(vec, (double)floatVal);
   }


   public final boolean isENABLED() {
      return ENABLED;
   }



   private void updateStatePrimary() {
      if (!ENABLED && MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         vec = MinecraftAccessor.getPlayer().getEyePosition();
         vecPrimary = MinecraftAccessor.getPlayer().getEyePosition();
         rotation = Rotation.COMPANION.getRotationSecondary();
         remotePlayer = null;
         enabledPrimary = MouseUngrabController.INSTANCE.isMouseUngrabbed();
         if (enabledPrimary) {
            MouseUngrabController.INSTANCE.requestRegrab();
         }

         context = MovementController.OverrideClientInput.Overrides.INSTANCE.captureSnapshot();
         enabled = MacroLifecycleManager.INSTANCE.hasState();
         MovementController.OverrideClientInput.setInputStatesDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, false, false, 127, null);
         ENABLED = true;
         NebulaChatLogger.processTextAlternate("Free Cam", "Enabled");
      }
   }

   private Number getVerticalSpeed() {
      return (Number)verticalSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean matchesEntity(Entity entity) {
      return entity instanceof RemotePlayer && MobHeadTextureUtil.matchesPlayerPrimary((Player)entity);
   }

   private boolean getRightClickToSpectate() {
      return (Boolean)rightClickToSpectateSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (ENABLED) {
         MovementController.OverrideClientInput.setInputStatesDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, false, false, 127, null);
         if (remotePlayer != null) {
            if (InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyShift)) {
               vec = remotePlayer.getEyePosition();
               vecPrimary = vec;
               rotation = Rotation.COMPANION.resolveRotationAlt(remotePlayer);
               remotePlayer = null;
            }

            if (!Objects.equals(MinecraftAccessor.getInstance().getCameraEntity(), remotePlayer)) {
               MinecraftAccessor.getInstance().setCameraEntity(remotePlayer);
            }
         } else {
            double value = 0.0;
            double value2 = 0.0;
            double value3 = 0.0;
            if (MinecraftAccessor.getInstance().gui.screen() == null) {
               if (InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyUp)) {
                  value3++;
               }

               if (InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyDown)) {
                  value3 += -1.0;
               }

               if (InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyLeft)) {
                  value++;
               }

               if (InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyRight)) {
                  value += -1.0;
               }

               if (InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyJump)) {
                  value2 += this.getVerticalSpeed().doubleValue() / (double)50;
               }

               if (InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyShift)) {
                  value2 -= this.getVerticalSpeed().doubleValue() / (double)50;
               }
            }

            value *= this.getHorizontalSpeed().doubleValue() / (double)50;
            value3 *= this.getHorizontalSpeed().doubleValue() / (double)50;
            double value4 = Math.toRadians((double)rotation.getYaw());
            double value5 = Math.sin(value4);
            double value6 = Math.cos(value4);
            double value7 = value * value6 - value3 * value5;
            double value8 = value3 * value6 + value * value5;
            vecPrimary = vec;
            vec = vec.add(new Vec3(value7, value2, value8));
         }
      }
   }

   private Number getHorizontalSpeed() {
      return (Number)horizontalSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (ENABLED && this.getRightClickToSpectate() && remotePlayer == null && !MacroLifecycleManager.INSTANCE.hasState()) {
         startUseItem.cancel();
         EntityHitResult entityHitResult = RaycastUtil.INSTANCE.raycastEntityByRotation(vec, rotation, 5.0, ((java.util.function.Predicate) entity -> FreeCamFeature.matchesEntity((Entity) entity)));
         if (entityHitResult != null && entityHitResult.getEntity() instanceof RemotePlayer) {
            remotePlayer = (RemotePlayer)entityHitResult.getEntity();
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (ENABLED) {
         this.updateState();
      }
   }

   public final void applyDistance(double doubleVal, double doubleVal2) {
      if (remotePlayer == null) {
         float amount = (float)doubleVal2 * 0.15F;
         float amount2 = (float)doubleVal * 0.15F;
         rotation = rotation.copy(amount2, amount).getRotation();
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return freeCamCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(
            FreeCamFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(FreeCamFeature.class, "horizontalSpeed", "getHorizontalSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(FreeCamFeature.class, "verticalSpeed", "getVerticalSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(FreeCamFeature.class, "rightClickToSpectate", "getRightClickToSpectate()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final Unit onEnabled(boolean flag) {
      if (flag) {
         if (!ENABLED) {
            INSTANCE.updateStatePrimary();
         } else {
            INSTANCE.updateState();
         }
      }

      return Unit.INSTANCE;
   }

}
