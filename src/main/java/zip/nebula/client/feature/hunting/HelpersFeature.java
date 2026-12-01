package zip.nebula.client.feature.hunting;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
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
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
public final class HelpersFeature implements FeatureBase {
   public static final HelpersFeature INSTANCE = new HelpersFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(HuntingModule.INSTANCE.getConfigManager(), "Helpers", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Critter Capsule Prediction", null, null, null, 28, null
   );
   public static final ColorSetting colorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(13369497), "Capsule Prediction Color", null, ((kotlin.jvm.functions.Function0) HelpersFeature::shouldHelpers), null, 20, null
   );

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (this.getEnabled()
            && SkyBlockItemUtils.resolveText(player2.getMainHandItem()).endsWith("CRITTER_CAPSULE")) {
            Vec3[] vecs = new Vec3[]{player2.getEyePosition(render3DEvent.getTickDelta())};
            List list = CollectionsKt.mutableListOf(vecs);
            Vec3 position = Rotation.COMPANION.resolveRotationAlt(player2).getPosition();

            for (int i = 1; i < 101; i++) {
               Vec3 vec = HelpersFeature.LassoTrajectoryHelper.collectPosition((Vec3)CollectionsKt.first(list), position, i);
               BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
                  RaycastUtil.INSTANCE, (Vec3)CollectionsKt.last(list), vec, true, false, false, false, null, 120, null
               );
               list.add(RaycastUtil.INSTANCE.isMiss(blockHitResult) ? vec : blockHitResult.getLocation());
               if (!RaycastUtil.INSTANCE.isMiss(blockHitResult)) {
                  break;
               }
            }

            WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list, this.getColor(), 3.0, false);
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB((Vec3)CollectionsKt.last(list), (Vec3)CollectionsKt.last(list)).inflate(0.1),
               ColorUtil.withAlpha(this.getColor(), 128),
               this.getColor(),
               0.0,
               false,
               false,
               8,
               null
            );
            Sequence sequence = MobHeadTextureUtil.getSequence();
            sequence = SequencesKt.filter(
               SequencesKt.map(
                  SequencesKt.filter(SequencesKt.filter(sequence, HelpersFeature.MobFilter.INSTANCE), ((kotlin.jvm.functions.Function1) mob -> HelpersFeature.canMob((Mob) mob))),
                  ((kotlin.jvm.functions.Function1) mob -> HelpersFeature.resolveBounds(render3DEvent, (Mob) mob))
               ),
               ((kotlin.jvm.functions.Function1) bounds -> HelpersFeature.canItems(list, (AABB) bounds))
            );

            for (Object item : KotlinResultUtils.iterable(sequence)) {
               AABB bounds2 = (AABB)item;
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  bounds2,
                  ColorUtil.withAlpha(INSTANCE.getColor(), 128),
                  INSTANCE.getColor(),
                  0.0,
                  false,
                  false,
                  8,
                  null
               );
            }
         }
      }
   }

   public static final AABB resolveBounds(Render3DEvent render3DEvent, Mob mob) {
      return MobHeadTextureUtil.resolveBoundsForEntity(mob, render3DEvent.getTickDelta());
   }

   public static final boolean canItems(List list, AABB bounds) {
      return HelpersFeature.LassoTrajectoryHelper.canBounds(bounds, list);
   }






   public static final boolean canMob(Mob mob) {
      return mob.isAlive();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return helpersCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(HelpersFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(HelpersFeature.class, "color", "getColor()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean shouldHelpers() {
      return !INSTANCE.getEnabled();
   }

   private Color getColor() {
      return (Color)colorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   public static final class MobFilter implements Function1 {
      public static final HelpersFeature.MobFilter INSTANCE = new HelpersFeature.MobFilter();

      public final Boolean canMobFilter(Object obj) {
         return obj instanceof Mob;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canMobFilter(obj);
      }
   }

   public final static class LassoTrajectoryHelper {
      public static final Vec3 collectPosition(Vec3 vec, Vec3 vec2, int idx) {
         return vec.add(vec2.scale(0.85 * (double)idx)).add(0.0, -0.01 * (double)idx * (double)(idx - 1), 0.0);
      }

      public static final boolean canBounds(AABB bounds, List list) {
         AABB bounds2 = bounds.inflate(0.5);
         Sequence sequence = SequencesKt.zipWithNext(CollectionsKt.asSequence(list));
         Iterator it = sequence.iterator();

         boolean flag;
         flag = false;
         while (it.hasNext()) {
               Object obj = it.next();
               Pair pair = (Pair)obj;
               Vec3 vec = (Vec3)pair.component1();
               Vec3 vec2 = (Vec3)pair.component2();
               if (!bounds2.clip(vec, vec2).isPresent()) {
                  continue;
               }

               flag = true;
               break;
            }

         return flag;
      }
   }
}
