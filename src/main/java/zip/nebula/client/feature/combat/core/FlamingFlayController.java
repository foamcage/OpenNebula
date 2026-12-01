package zip.nebula.client.feature.combat.core;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.combat.CombatMacroFeature;
public final class FlamingFlayController {
   public static final FlamingFlayController INSTANCE = new FlamingFlayController();
   public static final Function2 biHandler = (pos, blockState) -> FlamingFlayController.matchesBlockPos((BlockPos) pos, (BlockState) blockState);
   public static final Color color = new Color(255, 85, 85);

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (CombatMacroFeature.INSTANCE.getShowFlayBeam()) {
            String str = SkyBlockItemUtils.resolveText(player2.getMainHandItem());
            if (Objects.equals(str, "FLAMING_FLAY") || Objects.equals(str, "SOUL_WHIP")) {
               Vec3 eyePosition = player2.getEyePosition(render3DEvent.getTickDelta());
               Rotation rotation = Rotation.COMPANION.resolveRotationAlt(player2);
               List list = this.resolveItemsSecondary(eyePosition, rotation, biHandler);
               if (list.size() > 1) {
                  WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list, FishingMacroFeature.INSTANCE.getFishingRodPredictionTracerColor(), 3.0, false);
                  Vec3 vec = (Vec3)CollectionsKt.last(list);
                  AABB bounds = new AABB(vec.x - 0.1, vec.y - 0.1, vec.z - 0.1, vec.x + 0.1, vec.y + 0.1, vec.z + 0.1);
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     bounds,
                     ColorUtil.withAlpha(FishingMacroFeature.INSTANCE.getFishingRodPredictionHitColor(), 128),
                     FishingMacroFeature.INSTANCE.getFishingRodPredictionHitColor(),
                     0.0,
                     false,
                     false,
                     8,
                     null
                  );
               }

               for (LivingEntity livingEntity : ((Iterable<LivingEntity>)(this.resolveItems(eyePosition, rotation, biHandler)))) {
                  AABB bounds2 = MobHeadTextureUtil.resolveBoundsForEntity(livingEntity, render3DEvent.getTickDelta());
                  if (this.canHandlePosition(eyePosition, rotation, bounds2, biHandler, bounds2)) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        bounds2,
                        ColorUtil.withAlpha(color, 60),
                        color,
                        0.0,
                        false,
                        false,
                        56,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   public final Function2 getBiHandler() {
      return biHandler;
   }

   private double resolveAmount(double doubleVal) {
      return 0.9 * doubleVal + 0.025 * doubleVal * doubleVal - doubleVal * doubleVal * doubleVal / 720.0;
   }

   public final double resolveAmountSecondary(double doubleVal) {
      return 0.375 * doubleVal - 0.03125 * doubleVal * doubleVal;
   }

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public final List resolveItems(Vec3 vec, Rotation rotation, Function2 block) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return CollectionsKt.emptyList();
      } else {
         ClientLevel level2 = level;
         List list = this.resolveItemsSecondary(vec, rotation, block);
         Iterable iterable = list;
         Class<LivingEntity> classVal = LivingEntity.class;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Vec3 vec2 = (Vec3)it.next();
            double x = vec2.x;

            while (it.hasNext()) {
               Vec3 vec3 = (Vec3)it.next();
               double x2 = vec3.x;
               x = Math.min(x, x2);
            }

            iterable = list;
            it = iterable.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               vec2 = (Vec3)it.next();
               x = vec2.y;

               while (it.hasNext()) {
                  Vec3 vec4 = (Vec3)it.next();
                  double y = vec4.y;
                  x = Math.min(x, y);
               }

               iterable = list;
               it = iterable.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  vec2 = (Vec3)it.next();
                  x = vec2.z;

                  while (it.hasNext()) {
                     Vec3 vec5 = (Vec3)it.next();
                     double z = vec5.z;
                     x = Math.min(x, z);
                  }

                  iterable = list;
                  it = iterable.iterator();
                  if (!it.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     vec2 = (Vec3)it.next();
                     x = vec2.x;

                     while (it.hasNext()) {
                        Vec3 vec6 = (Vec3)it.next();
                        double x3 = vec6.x;
                        x = Math.max(x, x3);
                     }

                     iterable = list;
                     it = iterable.iterator();
                     if (!it.hasNext()) {
                        throw new NoSuchElementException();
                     } else {
                        vec2 = (Vec3)it.next();
                        x = vec2.y;

                        while (it.hasNext()) {
                           Vec3 vec7 = (Vec3)it.next();
                           double y2 = vec7.y;
                           x = Math.max(x, y2);
                        }

                        iterable = list;
                        it = iterable.iterator();
                        if (!it.hasNext()) {
                           throw new NoSuchElementException();
                        } else {
                           vec2 = (Vec3)it.next();
                           x = vec2.z;

                           while (it.hasNext()) {
                              Vec3 vec8 = (Vec3)it.next();
                              double z2 = vec8.z;
                              x = Math.max(x, z2);
                           }

                           final kotlin.jvm.functions.Function1 captured1 = livingEntity -> FlamingFlayController.canHandleItems(list, (LivingEntity) livingEntity);
                           return level2.getEntitiesOfClass(
                              classVal,
                              new AABB(x, x, x, x, x, x).inflate(1.5),
                              ((java.util.function.Predicate) arg -> FlamingFlayController.canHandleHandler(captured1, arg))
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final Vec3 resolvePosition(LivingEntity livingEntity, Vec3 vec) {
      AABB boundingBox = livingEntity.getBoundingBox();
      double eyeHeight = (double)livingEntity.getEyeHeight();
      double value = (boundingBox.minX + boundingBox.maxX) / 2.0;
      double value2 = (boundingBox.minZ + boundingBox.maxZ) / 2.0;
      double horizDist = WorldUtils.horizontalDistance(vec, livingEntity.position());
      double value3 = ((0.0 <= horizDist) && (horizDist <= 13.0)) ? this.resolveAmountSecondary(horizDist) : 0.0;
      Vec3[] vecs = new Vec3[]{
         new Vec3(value, livingEntity.position().y + eyeHeight * 0.55 - value3, value2),
         new Vec3(value, livingEntity.position().y + eyeHeight * 0.85 - value3, value2),
         new Vec3(value, livingEntity.position().y + eyeHeight * 0.25 - value3, value2),
         new Vec3(boundingBox.minX + 0.1, livingEntity.position().y + eyeHeight * 0.55 - value3, value2),
         new Vec3(boundingBox.maxX - 0.1, livingEntity.position().y + eyeHeight * 0.55 - value3, value2),
         new Vec3(value, livingEntity.position().y + eyeHeight * 0.55 - value3, boundingBox.minZ + 0.1),
         new Vec3(value, livingEntity.position().y + eyeHeight * 0.55 - value3, boundingBox.maxZ - 0.1)
      };
      Vec3[] vecs2 = vecs;
      Vec3 vec2 = vecs[0];
      Vec3 vec3 = null;
      double MAX_VALUE = Double.MAX_VALUE;
      int idx = 0;

      for (int i = vecs.length; idx < i; idx++) {
         Vec3 vec4 = vecs2[idx];
         Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec4, vec);
         if (invokeWithDefaults(this, vec, rotation, boundingBox, null, null, 24, null)) {
            double distSq = vec4.distanceToSqr(vec2);
            if (distSq < MAX_VALUE) {
               MAX_VALUE = distSq;
               vec3 = vec4;
            }
         }
      }

      Vec3 vec5 = vec3;
      if (vec3 == null) {
         vec5 = new Vec3(value, livingEntity.position().y + eyeHeight * 0.55 - value3, value2);
      }

      return vec5;
   }

   public final boolean canHandlePosition(Vec3 vec, Rotation rotation, AABB bounds, Function2 block, AABB bounds2) {
      List list = this.resolveItemsSecondary(vec, rotation, block);
      AABB bounds3 = bounds.inflate(0.5);

      for (Vec3 vec2 : ((Iterable<Vec3>)(list))) {
         if (bounds3.contains(vec2) && (bounds2 == null || this.canHandlePosition(vec2, bounds2, block))) {
            return true;
         }
      }

      return false;
   }

   public static boolean invokeWithDefaults(FlamingFlayController flamingFlayController, Vec3 vec, Rotation rotation, AABB bounds, Function2 block, AABB bounds2, int idx, Object obj) {
      if ((idx & 8) != 0) {
         block = null;
      }

      if ((idx & 16) != 0) {
         bounds2 = null;
      }

      return flamingFlayController.canHandlePosition(vec, rotation, bounds, block, bounds2);
   }

   public final List resolveItemsSecondary(Vec3 vec, Rotation rotation, Function2 block) {
      double value = Math.toRadians((double)rotation.getYaw());
      double value2 = Math.toRadians((double)rotation.getPitch());
      double value3 = -Math.sin(value) * Math.cos(value2);
      double value4 = -Math.sin(value2);
      double value5 = Math.cos(value) * Math.cos(value2);
      Vec3 vec2 = new Vec3(value3, value4, value5);
      ArrayList list = new ArrayList(132);

      for (int i = 0; i < 132; i++) {
         double value6 = (double)i / 10.0;
         Vec3 vec3 = vec.add(vec2.scale(this.resolveAmount(value6)));
         double value7 = this.resolveAmountSecondary(value6);
         Vec3 vec4 = new Vec3(vec3.x, vec3.y + value7, vec3.z);
         if (block != null && !list.isEmpty()) {
            BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
               RaycastUtil.INSTANCE, (Vec3)CollectionsKt.last(list), vec4, false, false, true, false, block, 44, null
            );
            if (!RaycastUtil.INSTANCE.isMiss(blockHitResult)) {
               return list;
            }
         }

         list.add(vec4);
      }

      return list;
   }

   public static final boolean matchesBlockPos(BlockPos pos, BlockState blockState) {
      return !(blockState.getBlock() instanceof WebBlock);
   }

   private boolean canHandlePosition(Vec3 vec, AABB bounds, Function2 block) {
      Vec3 vec2 = new Vec3(
         RangesKt.coerceIn(vec.x, bounds.minX, bounds.maxX), RangesKt.coerceIn(vec.y, bounds.minY, bounds.maxY), RangesKt.coerceIn(vec.z, bounds.minZ, bounds.maxZ)
      );
      return vec2.distanceToSqr(vec) < 1.0E-6
         || RaycastUtil.INSTANCE
            .isMiss(RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, false, false, true, false, block, 44, null));
   }

   public static final boolean canHandleItems(List list, LivingEntity livingEntity) {
      if (!Objects.equals(livingEntity, MinecraftAccessor.getPlayer())
         && !(livingEntity instanceof ArmorStand)
         && (!(livingEntity instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player)livingEntity))
         && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)
         && !livingEntity.isInvisible()) {
         AABB bounds = livingEntity.getBoundingBox().inflate(0.5);
         Iterable iterable = list;
         AABB bounds2 = bounds;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               Vec3 vec = (Vec3)obj;
               if (bounds2.contains(vec)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }
}
