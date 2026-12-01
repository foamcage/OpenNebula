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
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.zombie.Zombie;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
public final class CraftingRoomFeature implements FeatureBase {
   public static final CraftingRoomFeature INSTANCE = new CraftingRoomFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory craftingRoomCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Crafting Room", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Crafting Room ESP", "Renders mirrored entity positions in the Mirrorverse Crafting Room", null, null, 24, null
   );
   public static final AABB REGION_BOUNDS = new AABB(-117.0, 51.0, -128.0, -108.0, 58.0, -106.0);

   public static final boolean canLivingEntity(LivingEntity livingEntity) {
      return livingEntity.isAlive() && livingEntity.getHealth() > 0.0F;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled()) {
         if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
            if (StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mirrorverse", true)) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  LocalPlayer player2 = player;
                  Vec3 vec = player2.position();
                  double value = 30.0;
                  AABB bounds = new AABB(
                     vec.x - value - (double)1,
                     vec.y - value - (double)1,
                     vec.z - value - (double)1,
                     vec.x + value + (double)1,
                     vec.y + value + (double)1,
                     vec.z + value + (double)1
                  );
                  Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);

                  for (LivingEntity livingEntity2 : ((Iterable<LivingEntity>)(KotlinResultUtils.iterable(SequencesKt.filter(
                     SequencesKt.filter(
                        SequencesKt.filter(SequencesKt.filter(sequence, CraftingRoomFeature.LivingEntityFilter.INSTANCE), new CraftingRoomFeature.ConditionPredicate(vec, value)),
                        ((kotlin.jvm.functions.Function1) livingEntity -> CraftingRoomFeature.canLivingEntityNow((LivingEntity) livingEntity))
                     ),
                     ((kotlin.jvm.functions.Function1) livingEntity -> CraftingRoomFeature.canLivingEntity((LivingEntity) livingEntity))
                  ))))) {
                     Vec3 vec2 = new Vec3(livingEntity2.getX(), livingEntity2.getY(), livingEntity2.getZ());
                     if (this.canPosition(vec2)) {
                        AABB bounds2 = MobHeadTextureUtil.resolveBoundsForEntity(livingEntity2, render3DEvent.getTickDelta());
                        double value2 = -233.0 - bounds2.maxZ;
                        double value3 = -233.0 - bounds2.minZ;
                        AABB bounds3 = new AABB(bounds2.minX, bounds2.minY, value2, bounds2.maxX, bounds2.maxY, value3);
                        Color color = livingEntity2 instanceof CaveSpider ? new Color(0, 0, 255, 60) : new Color(0, 255, 0, 60);
                        Color color2 = new Color(color.getRed(), color.getGreen(), color.getBlue());
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds3, color, color2, 0.0, false, false, 56, null);
                     }
                  }
               }
            }
         }
      }
   }





   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return craftingRoomCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(CraftingRoomFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean canPosition(Vec3 vec) {
      return vec.x >= REGION_BOUNDS.minX
         && vec.x <= REGION_BOUNDS.maxX
         && vec.y >= REGION_BOUNDS.minY
         && vec.y <= REGION_BOUNDS.maxY
         && vec.z >= REGION_BOUNDS.minZ
         && vec.z <= REGION_BOUNDS.maxZ;
   }

   public static final boolean canLivingEntityNow(LivingEntity livingEntity) {
      return livingEntity instanceof Zombie || livingEntity instanceof Slime || livingEntity instanceof CaveSpider;
   }


   public static final class LivingEntityFilter implements Function1 {
      public static final CraftingRoomFeature.LivingEntityFilter INSTANCE = new CraftingRoomFeature.LivingEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   public static final class ConditionPredicate implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }
}
