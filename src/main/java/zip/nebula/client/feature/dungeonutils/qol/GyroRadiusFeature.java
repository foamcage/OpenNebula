package zip.nebula.client.feature.dungeonutils.qol;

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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class GyroRadiusFeature implements FeatureBase {
   public static final GyroRadiusFeature INSTANCE = new GyroRadiusFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory gyroRadiusCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Gyro Radius", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Gyro Radius", null, null, null, 28, null);
   public static final ToggleSetting onlyInDungeonsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Only in Dungeons", null, ((kotlin.jvm.functions.Function0) GyroRadiusFeature::shouldRadiusReadySecondary), null, 20, null
   );
   public static final ToggleSetting onlyInThirdPersonSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Only in Third Person", null, ((kotlin.jvm.functions.Function0) GyroRadiusFeature::shouldRadiusReady), null, 20, null
   );

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }





   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (this.getEnabled()) {
            if (!this.getOnlyInDungeons() || DungeonBossPhaseTracker.INSTANCE.isActive()) {
               if (!this.getOnlyInThirdPerson() || !MinecraftAccessor.getInstance().options.getCameraType().isFirstPerson()) {
                  if (Objects.equals(SkyBlockItemUtils.resolveText(player2.getMainHandItem()), "GYROKINETIC_WAND")) {
                     BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
                        RaycastUtil.INSTANCE,
                        player2.getEyePosition(),
                        Rotation.COMPANION.getRotationSecondary(),
                        25.0,
                        true,
                        false,
                        true,
                        false,
                        null,
                        208,
                        null
                     );
                     if (blockHitResult.getType() == Type.BLOCK) {
                        WorldRender3D.handleWorldRender(
                           WorldRender3D.INSTANCE,
                           render3DEvent,
                           new AABB(blockHitResult.getBlockPos()),
                           ColorUtil.withAlpha(Color.RED, 110),
                           Color.RED,
                           0.0,
                           true,
                           false,
                           8,
                           null
                        );
                        WorldRender3D.handleWorldRenderAlt(
                           WorldRender3D.INSTANCE,
                           render3DEvent,
                           WorldUtils.centerOf(blockHitResult.getBlockPos().above()),
                           10.0,
                           0.2,
                           Color.RED,
                           false,
                           64,
                           16,
                           null
                        );
                     }
                  }
               }
            }
         }
      }
   }


   private boolean getOnlyInDungeons() {
      return (Boolean)onlyInDungeonsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return gyroRadiusCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(GyroRadiusFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(GyroRadiusFeature.class, "onlyInDungeons", "getOnlyInDungeons()Z", 0),
         new PropertyReference1Impl(GyroRadiusFeature.class, "onlyInThirdPerson", "getOnlyInThirdPerson()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getOnlyInThirdPerson() {
      return (Boolean)onlyInThirdPersonSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldRadiusReady() {
      return !INSTANCE.getEnabled();
   }


   public static final boolean shouldRadiusReadySecondary() {
      return !INSTANCE.getEnabled();
   }
}
