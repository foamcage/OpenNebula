package zip.nebula.client.util.rotation.human;

import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.RaycastUtil;

import zip.nebula.client.util.rotation.core.Angles;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTolerance;
public final class AimPointSampler {
   public static final List HITBOX_SAMPLE_OFFSETS;
   public static final double CONE_SPREAD_TAN;

   private static final Vec3 computeNaturalPitchPoint(AABB bounds, Vec3 vec) {
      Vec3 center = bounds.getCenter();
      double value = Math.hypot(center.x - vec.x, center.z - vec.z);
      double value2 = Math.toDegrees(Math.atan2(vec.y - center.y, value));
      double value3 = (10.0 + value2) / 3.0;
      double value4 = vec.y - value * Math.tan(Math.toRadians(value3));
      return new Vec3(center.x, RangesKt.coerceIn(value4, bounds.minY, bounds.maxY), center.z);
   }

   private static final double computeHeightAtPitch(Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3) {
      return vec.y - Math.hypot(doubleVal - vec.x, doubleVal2 - vec.z) * Math.tan(Math.toRadians(doubleVal3));
   }

   private static final double computePitchDegrees(Vec3 vec, Vec3 vec2) {
      return Math.toDegrees(Math.atan2(vec.y - vec2.y, Math.hypot(vec2.x - vec.x, vec2.z - vec.z)));
   }

   private static final Vec3 jitterPointInBox(Vec3 vec, AABB bounds) {
      double value = Math.min(bounds.getYsize() * 0.1, 0.15);
      return new Vec3(
         RangesKt.coerceIn(vec.x + bounds.getXsize() * 0.15 * Random.Default.nextDouble(-1.0, 1.0), bounds.minX, bounds.maxX),
         RangesKt.coerceIn(vec.y + value * Random.Default.nextDouble(-1.0, 1.0), bounds.minY, bounds.maxY),
         RangesKt.coerceIn(vec.z + bounds.getZsize() * 0.15 * Random.Default.nextDouble(-1.0, 1.0), bounds.minZ, bounds.maxZ)
      );
   }

   private static final RotationTolerance computeAngularBounds(AABB bounds, Vec3 vec, Rotation rotation) {
      if (bounds.contains(vec)) {
         return RotationTolerance.COMPANION.getUnbounded();
      } else {
         double value = 0.09999999999999998;
         AABB bounds2 = bounds.deflate(bounds.getXsize() * value, bounds.getYsize() * value, bounds.getZsize() * value);
         Angles angles = new Angles((double)rotation.getYaw(), (double)rotation.getPitch());
         Angles zero = Angles.COMPANION.getZero();
         Angles zero2 = Angles.COMPANION.getZero();
         double[] doubleVals = new double[]{bounds2.minX, bounds2.maxX};
         double[] doubleVals2 = doubleVals;
         int idx = 0;

         for (int i = doubleVals.length; idx < i; idx++) {
            double value2 = doubleVals2[idx];
            double[] doubleVals3 = new double[]{bounds2.minY, bounds2.maxY};
            double[] doubleVals4 = doubleVals3;
            int index = 0;

            for (int j = doubleVals3.length; index < j; index++) {
               double value3 = doubleVals4[index];
               double[] doubleVals5 = new double[]{bounds2.minZ, bounds2.maxZ};
               double[] doubleVals6 = doubleVals5;
               int index2 = 0;

               for (int k = doubleVals5.length; index2 < k; index2++) {
                  double value4 = doubleVals6[index2];
                  Rotation rotation2 = Rotation.COMPANION.resolveRotationSecondary(new Vec3(value2, value3, value4), vec);
                  Angles angles2 = RotationTolerance.COMPANION
                     .angularOffset(angles, new Angles((double)rotation2.getYaw(), (double)rotation2.getPitch()));
                  if (angles2 == null) {
                     return new RotationTolerance(new Angles(-8.0, -8.0), new Angles(8.0, 8.0));
                  }

                  Angles angles3 = angles2;
                  zero = new Angles(Math.min(zero.getYaw(), angles3.getYaw()), Math.min(zero.getPitch(), angles3.getPitch()));
                  zero2 = new Angles(Math.max(zero2.getYaw(), angles3.getYaw()), Math.max(zero2.getPitch(), angles3.getPitch()));
               }
            }
         }

         Angles angles4 = new Angles(Math.max(zero.getYaw(), -8.0), Math.max(zero.getPitch(), -8.0));
         Angles angles5 = new Angles(Math.min(zero2.getYaw(), 8.0), Math.min(zero2.getPitch(), 8.0));
         return new RotationTolerance(angles4, angles5);
      }
   }

   private static final Sequence sampleBoxPoints(AABB bounds) {
      return SequencesKt.map(CollectionsKt.asSequence(HITBOX_SAMPLE_OFFSETS), ((kotlin.jvm.functions.Function1) triple -> AimPointSampler.interpolateBoxOffset(bounds, (kotlin.Triple) triple)));
   }

   private static final AABB shrinkHitbox(AABB bounds) {
      double value = Math.min(0.1, bounds.getXsize() * 0.25);
      double value2 = Math.min(0.1, bounds.getYsize() * 0.25);
      return bounds.inflate(-value, -value2, -value);
   }

   public static final Vec3 closestPointAlongRay(AABB bounds, Vec3 vec, Vec3 vec2) {
      AABB bounds2 = shrinkHitbox(bounds);
      Vec3 vec3 = vec.add(vec2.scale(Math.max(vec2.dot(bounds2.getCenter().subtract(vec)), 0.0)));
      return new Vec3(
         RangesKt.coerceIn(vec3.x, bounds2.minX, bounds2.maxX), RangesKt.coerceIn(vec3.y, bounds2.minY, bounds2.maxY), RangesKt.coerceIn(vec3.z, bounds2.minZ, bounds2.maxZ)
      );
   }

   public static final Vec3 findBestVisiblePoint(AABB bounds, Vec3 vec, double doubleVal, Vec3 vec2, Entity entity, Function1 callback) {
      Sequence sequence = SequencesKt.sequenceOf(closestPointAlongRay(bounds, vec, vec2));
      Sequence sequence2 = sampleBoxPoints(shrinkHitbox(bounds));
      Sequence sequence3 = SequencesKt.plus(sequence, SequencesKt.sortedWith(sequence2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec = (Vec3)_cmpB1;
         Comparable cmpComparable = (vec2).dot(cmpVec.subtract((vec)).normalize());
         cmpVec = (Vec3)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, (vec2).dot(cmpVec.subtract((vec)).normalize()));
      })));
      Iterator it = sequence3.iterator();

      sequence = null;
      while (it.hasNext()) {
            Object obj = it.next();
            Vec3 vec3 = (Vec3)obj;
            if (!hasClearAimConeDefault(vec, bounds, vec3, doubleVal, entity, null, null, 96, null)) {
               continue;
            }

            sequence = (Sequence)obj;
            break;
         }

      Vec3 vec4 = (Vec3)sequence;
      if (vec4 == null && entity != null && callback != null) {
         it = sequence3.iterator();

         sequence = null;
         while (it.hasNext()) {
               Object item = it.next();
               Vec3 vec5 = (Vec3)item;
               if (!hasClearAimConeDefault(vec, bounds, vec5, doubleVal, entity, callback, null, 64, null)) {
                  continue;
               }

               sequence = (Sequence)item;
               break;
            }

         return (Vec3)sequence;
      } else {
         return vec4;
      }
   }

   public static Vec3 findBestVisiblePointDefault(AABB bounds, Vec3 vec, double doubleVal, Vec3 vec2, Entity entity, Function1 callback, int idx, Object obj) {
      if ((idx & 16) != 0) {
         entity = null;
      }

      if ((idx & 32) != 0) {
         callback = null;
      }

      return findBestVisiblePoint(bounds, vec, doubleVal, vec2, entity, callback);
   }

   private static final boolean hasClearAimCone(Vec3 vec, AABB bounds, Vec3 vec2, double doubleVal, Entity entity, Function1 callback, Function2 block) {
      if (!canReachAimPoint(vec, bounds, vec2, doubleVal, entity, callback, block)) {
         return false;
      } else if (bounds.contains(vec)) {
         return true;
      } else {
         Vec3 vec3 = vec2.subtract(vec);
         Vec3 vec4 = vec3.cross(new Vec3(0.0, 1.0, 0.0)).normalize().scale(vec3.length() * CONE_SPREAD_TAN);
         Vec3 vec5 = vec4.cross(vec3).normalize().scale(vec3.length() * CONE_SPREAD_TAN);
         Vec3[] vecs = new Vec3[]{vec4, vec4.reverse(), vec5, vec5.reverse()};
         Iterable iterable = CollectionsKt.listOf(vecs);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               Vec3 vec6 = (Vec3)obj;
               if (!canReachAimPoint(vec, bounds, vec2.add(vec6), doubleVal, entity, callback, block)) {
                  flag = false;
                  break;
               }
            }
         }

         return flag;
      }
   }

   public static boolean hasClearAimConeDefault(Vec3 vec, AABB bounds, Vec3 vec2, double doubleVal, Entity entity, Function1 callback, Function2 block, int idx, Object obj) {
      if ((idx & 32) != 0) {
         callback = null;
      }

      if ((idx & 64) != 0) {
         block = null;
      }

      return hasClearAimCone(vec, bounds, vec2, doubleVal, entity, callback, block);
   }

   public static final boolean canReachAimPoint(Vec3 vec, AABB bounds, Vec3 vec2, double doubleVal, Entity entity, Function1 callback, Function2 block) {
      if (bounds.contains(vec)) {
         return true;
      } else {
         Vec3 vec3 = (Vec3)bounds.clip(vec, vec2).orElse(vec2);
         return (!(vec.distanceTo(vec3) > doubleVal) && hasClearBlockLine(vec, vec3, block)) && (entity == null || findObstructingEntity(vec, vec3, entity, callback) == null);
      }
   }

   public static boolean canReachAimPointDefault(Vec3 vec, AABB bounds, Vec3 vec2, double doubleVal, Entity entity, Function1 callback, Function2 block, int idx, Object obj) {
      if ((idx & 16) != 0) {
         entity = null;
      }

      if ((idx & 32) != 0) {
         callback = null;
      }

      if ((idx & 64) != 0) {
         block = null;
      }

      return canReachAimPoint(vec, bounds, vec2, doubleVal, entity, callback, block);
   }

   public static final Entity findObstructingEntity(Vec3 vec, Vec3 vec2, Entity entity2, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         LivingEntity livingEntity = entity2 instanceof LivingEntity ? (LivingEntity)entity2 : null;
         EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(
            player2, vec, vec2, new AABB(vec, vec2).inflate(1.0), ((java.util.function.Predicate) entity -> AimPointSampler.isBlockingCandidate(entity2, livingEntity, callback, (Entity) entity)), vec.distanceToSqr(vec2)
         );
         return entityHitResult != null ? entityHitResult.getEntity() : null;
      }
   }

   public static Entity findObstructingEntityDefault(Vec3 vec, Vec3 vec2, Entity entity, Function1 callback, int idx, Object obj) {
      if ((idx & 8) != 0) {
         callback = null;
      }

      return findObstructingEntity(vec, vec2, entity, callback);
   }

   private static final boolean hasClearBlockLine(Vec3 vec, Vec3 vec2, Function2 block) {
      return RaycastUtil.INSTANCE
         .isMiss(RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, false, false, false, false, block, 60, null));
   }

   private static final float computeAngularDiameter(double doubleVal, double doubleVal2) {
      return (float)Math.toDegrees(2.0 * Math.atan2(doubleVal / 2.0, Math.max(doubleVal2, 0.1)));
   }

   public static final Vec3 interpolateBoxOffset(AABB bounds, Triple triple) {
      double value = ((Number)triple.component1()).doubleValue();
      double value2 = ((Number)triple.component2()).doubleValue();
      double value3 = ((Number)triple.component3()).doubleValue();
      return new Vec3(bounds.minX + bounds.getXsize() * value, bounds.minY + bounds.getYsize() * value2, bounds.minZ + bounds.getZsize() * value3);
   }

   public static final boolean isBlockingCandidate(Entity entity, LivingEntity livingEntity, Function1 callback, Entity entity2) {
      return EntitySelector.CAN_BE_PICKED.test(entity2)
         && entity2 != entity
         && (!(livingEntity != null) || (!MobHeadTextureUtil.matchesEntityAlt(livingEntity, entity2)))
         && (!(callback != null) || (!(Boolean)callback.invoke(entity2)));
   }

   public static final float angularDiameter(double doubleVal, double doubleVal2) {
      return computeAngularDiameter(doubleVal, doubleVal2);
   }

   public static final double heightAtPitch(Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3) {
      return computeHeightAtPitch(vec, doubleVal, doubleVal2, doubleVal3);
   }

   public static final RotationTolerance angularBounds(AABB bounds, Vec3 vec, Rotation rotation) {
      return computeAngularBounds(bounds, vec, rotation);
   }

   public static final boolean clearBlockLine(Vec3 vec, Vec3 vec2, Function2 block) {
      return hasClearBlockLine(vec, vec2, block);
   }

   public static final double pitchDegrees(Vec3 vec, Vec3 vec2) {
      return computePitchDegrees(vec, vec2);
   }

   public static final AABB deflatedHitbox(AABB bounds) {
      return shrinkHitbox(bounds);
   }

   public static final Vec3 naturalPitchPoint(AABB bounds, Vec3 vec) {
      return computeNaturalPitchPoint(bounds, vec);
   }

   public static final Vec3 jitteredPoint(Vec3 vec, AABB bounds) {
      return jitterPointInBox(vec, bounds);
   }

   public static final Sequence boxSamplePoints(AABB bounds) {
      return sampleBoxPoints(bounds);
   }

   public static final boolean clearAimCone(Vec3 vec, AABB bounds, Vec3 vec2, double doubleVal, Entity entity, Function1 callback, Function2 block) {
      return hasClearAimCone(vec, bounds, vec2, doubleVal, entity, callback, block);
   }

   static {
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      Double[] doubleVals = new Double[]{0.0, 0.5, 1.0};
      Iterator it = CollectionsKt.listOf(doubleVals).iterator();

      while (it.hasNext()) {
         double doubleVal = ((Number)it.next()).doubleValue();
         Double[] doubleVals2 = new Double[]{0.0, 0.25, 0.5, 0.75, 1.0};
         Iterator it2 = CollectionsKt.listOf(doubleVals2).iterator();

         while (it2.hasNext()) {
            double doubleVal2 = ((Number)it2.next()).doubleValue();
            Double[] doubleVals3 = new Double[]{0.0, 0.5, 1.0};
            Iterator it3 = CollectionsKt.listOf(doubleVals3).iterator();

            while (it3.hasNext()) {
               double doubleVal3 = ((Number)it3.next()).doubleValue();
               list.add(new Triple(doubleVal, doubleVal2, doubleVal3));
            }
         }
      }

      HITBOX_SAMPLE_OFFSETS = CollectionsKt.build(listBuilder);
      CONE_SPREAD_TAN = Math.tan(Math.toRadians(0.4));
   }

}
