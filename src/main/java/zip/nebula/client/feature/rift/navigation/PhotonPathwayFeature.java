package zip.nebula.client.feature.rift.navigation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
public final class PhotonPathwayFeature implements FeatureBase {
   public static final PhotonPathwayFeature INSTANCE = new PhotonPathwayFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory photonPathwayCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Photon Pathway", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Laser Helper", "Jumps over or sneaks below incoming guardian lasers.", null, null, 24, null
   );
   public static final ToggleSetting highlightLasersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Highlight Lasers", null, null, null, 28, null);
   public static final AABB REGION_BOUNDS = new AABB(45.0, 63.0, -105.0, 143.0, 72.0, -25.0);
   public static final SliderSetting predictionTicksSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 13, "Prediction Ticks", "Adjust this if lasers are not being dodged in time.", 1, 20, 0, null, null, null, 480, null
   );
   public static boolean active;

   private void updatePhotonPathway() {
      if (active) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 79, null);
         active = false;
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled()
         && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
         && REGION_BOUNDS.contains(MinecraftAccessor.getPlayer().position())
         && MinecraftAccessor.getPlayer().onGround()) {
         Boolean boolVal = this.canBounds(MinecraftAccessor.getPlayer().getBoundingBox());
         if (boolVal == null) {
            this.updatePhotonPathway();
         } else {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, !boolVal, boolVal, null, 79, null);
            active = true;
         }
      } else {
         this.updatePhotonPathway();
      }
   }

   private Number getPredictionTicks() {
      return (Number)predictionTicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }




   private Boolean canBounds(AABB bounds) {
      AABB bounds2 = new AABB(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.minY + 1.8, bounds.maxZ).inflate(0.2, 0.05, 0.2);
      AABB bounds3 = new AABB(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.minY + 1.0, bounds.maxZ).inflate(0.2, 0.05, 0.2);
      Boolean boolVal = null;
      int idx = this.getPredictionTicks().intValue();
      AABB bounds4 = REGION_BOUNDS;
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds4);

      for (Guardian guardian : ((Iterable<Guardian>)(KotlinResultUtils.iterable(SequencesKt.filter(sequence, PhotonPathwayFeature.GuardianFilter.INSTANCE))))) {
         LivingEntity activeAttackTarget = guardian.getActiveAttackTarget();
         if (activeAttackTarget != null) {
            LivingEntity livingEntity = activeAttackTarget;
            Vec3 vec = guardian.position().subtract(new Vec3(guardian.xo, guardian.yo, guardian.zo));
            Vec3 vec2 = livingEntity.position().subtract(new Vec3(livingEntity.xo, livingEntity.yo, livingEntity.zo));
            int index = 0;
            for (; index <= idx; index++) {
                  Vec3 vec3 = guardian.position().add(vec.scale((double)index));
                  Vec3 vec4 = livingEntity.position().add(vec2.scale((double)index));
                  if (bounds2.clip(vec3, vec4).isPresent()) {
                     if (bounds3.clip(vec3, vec4).isPresent()) {
                        return false;
                     }

                     boolVal = true;
                     break;
                  }

                              }
         }
      }

      return boolVal;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return photonPathwayCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(PhotonPathwayFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(PhotonPathwayFeature.class, "highlightLasers", "getHighlightLasers()Z", 0),
         new PropertyReference1Impl(PhotonPathwayFeature.class, "predictionTicks", "getPredictionTicks()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getHighlightLasers() {
      return (Boolean)highlightLasersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (this.getEnabled()
         && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
         && player != null
         && this.getHighlightLasers()
         && REGION_BOUNDS.contains(player.position())) {
         AABB bounds = REGION_BOUNDS;
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(sequence, PhotonPathwayFeature.ActiveGuardianFilter.INSTANCE);

         for (Object item : KotlinResultUtils.iterable(sequence2)) {
            Guardian guardian = (Guardian)item;
            Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(guardian, render3DEvent.getTickDelta());
            LivingEntity activeAttackTarget = guardian.getActiveAttackTarget();
            if (activeAttackTarget != null) {
               Vec3 vec2 = MobHeadTextureUtil.resolveVecForEntity(activeAttackTarget, render3DEvent.getTickDelta());
               if (vec2 != null) {
                  WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, vec, vec2, Color.RED, 4.0, false);
               }
            }
         }
      }
   }


   public static final class GuardianFilter implements Function1 {
      public static final PhotonPathwayFeature.GuardianFilter INSTANCE = new PhotonPathwayFeature.GuardianFilter();

      public final Boolean canGuardianFilter(Object obj) {
         return obj instanceof Guardian;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canGuardianFilter(obj);
      }
   }

   public static final class ActiveGuardianFilter implements Function1 {
      public static final PhotonPathwayFeature.ActiveGuardianFilter INSTANCE;
      public static int counter;

      public static int resolveGuardianFilter() {
         return 120;
      }

      public final Boolean canGuardianFilter(Object obj) {
         return obj instanceof Guardian;
      }

      public static void setCounter(int idx) {
         counter = idx;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canGuardianFilter(obj);
      }

      static {
         if (resolveGuardianFilter() == 0) {
            setCounter(33);
         }

         INSTANCE = new PhotonPathwayFeature.ActiveGuardianFilter();
      }

      public static int getCounter() {
         return counter;
      }
   }
}
