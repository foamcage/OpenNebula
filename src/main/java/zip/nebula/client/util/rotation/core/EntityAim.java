package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Objects;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
public final class EntityAim implements RotationTarget {
   public final Entity entity;
   public final Double height;
   public final double reach;
   public final Function1 clears;
   public final Function0 lead;
   public final Function2 blockFilter;
   public Vec3 cachedLocalOffset;
   public double lockedPitch;
   public boolean usedClearedCandidate;
   public final Entity occlusionCheckEntity;
   public double nextRepickTimeSec;
   public Vec3 blendStartOffset;
   public double blendStartTimeSec;
   public boolean hasVisiblePoint;
   public Vec3 lastAimPoint;

   public EntityAim(Entity entity2, Double height2, double reach2, Function1 clears2, Function0 lead2, Function2 blockFilter2) {
      this.entity = entity2;
      this.height = height2;
      this.reach = reach2;
      this.clears = clears2;
      this.lead = lead2;
      this.blockFilter = blockFilter2;
      Entity entity3 = this.entity;
      boolean flag = this.clears != null;
      this.occlusionCheckEntity = flag ? entity3 : null;
      this.hasVisiblePoint = true;
   }

   public EntityAim(Entity entity2, Double doubleVal, double doubleVal2, Function1 callback, Function0 action, Function2 block, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         doubleVal = null;
      }

      if ((idx & 4) != 0) {
         doubleVal2 = 6.0;
      }

      if ((idx & 8) != 0) {
         callback = null;
      }

      if ((idx & 16) != 0) {
         action = null;
      }

      if ((idx & 32) != 0) {
         block = null;
      }

      this(entity2, doubleVal, doubleVal2, callback, action, block);
   }

   public final Entity getEntity() {
      return this.entity;
   }

   public final Vec3 getLastAimPoint() {
      return this.lastAimPoint;
   }

   @Override
   public ResolvedAimTarget resolveAimPoint(Vec3 vec, float floatVal) {
      if (this.entity.isRemoved()) {
         return null;
      } else {
         Vec3 vec2 = this.entity.getPosition(floatVal).add(this.resolveLeadOffset());
         Vec3 vec3 = this.height != null ? vec2.add(0.0, (double)this.entity.getBbHeight() * this.height, 0.0) : this.selectBlendedAimPoint(vec, vec2);
         this.lastAimPoint = vec3;
         double distance = vec.distanceTo(vec3);
         if (!this.entity.isPickable()) {
            float amount = AimPointSampler.angularDiameter(0.5, distance);
            return new ResolvedAimTarget(Rotation.COMPANION.resolveRotationSecondary(vec3, vec), amount, amount / 2.0F);
         } else {
            float amount2 = AimPointSampler.angularDiameter(Math.min((double)this.entity.getBbWidth(), (double)this.entity.getBbHeight()), distance);
            Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec3, vec);
            AABB bounds = this.entity.getBoundingBox().move(vec2.subtract(this.entity.position())).inflate((double)this.entity.getPickRadius());
            RotationTolerance rotationTolerance = this.hasVisiblePoint && !this.usedClearedCandidate ? AimPointSampler.angularBounds(bounds, vec, rotation) : null;
            Vec3 vec4 = new Vec3(this.entity.getX() - this.entity.xo, this.entity.getY() - this.entity.yo, this.entity.getZ() - this.entity.zo)
               .scale(20.0);
            return new ResolvedAimTarget(rotation, amount2, amount2 * 0.4F, rotationTolerance, vec3, vec4);
         }
      }
   }

   @Override
   public boolean isAimWithinTolerance(Vec3 vec, Rotation rotation) {
      if (this.entity.isRemoved()) {
         return false;
      } else {
         Vec3 vec2 = this.resolveLeadOffset();
         if (!this.entity.isPickable()) {
            Vec3 vec3 = this.entity.position().add(vec2).add(0.0, (double)this.entity.getBbHeight() * (this.height != null ? this.height : 0.0), 0.0);
            Vec3 position = rotation.getPosition();
            double value = vec3.subtract(vec).dot(position);
            return value > 0.0 && value <= this.reach && vec.add(position.scale(value)).distanceTo(vec3) <= 0.25;
         } else {
            AABB bounds = this.entity.getBoundingBox().move(vec2).inflate((double)this.entity.getPickRadius());
            if (bounds.contains(vec)) {
               return true;
            } else {
               Vec3 vec4 = vec.add(rotation.getPosition().scale(this.reach));
               Vec3 vec5 = (Vec3)bounds.clip(vec, vec4).orElse(null);
               if (vec5 == null) {
                  return false;
               } else {
                  Vec3 vec6 = vec5;
                  if (!(vec.distanceTo(vec6) <= this.reach) || !AimPointSampler.clearBlockLine(vec, vec6, this.blockFilter)) {
                     this.invalidateOccludedOffset(vec, bounds);
                     return false;
                  } else if (this.occlusionCheckEntity == null) {
                     return true;
                  } else {
                     Entity occlusionCheckEntity2 = this.occlusionCheckEntity;
                     if (AimPointSampler.findObstructingEntityDefault(vec, vec6, occlusionCheckEntity2, null, 8, null) == null) {
                        return true;
                     } else {
                        this.invalidateOccludedOffset(vec, bounds);
                        return AimPointSampler.findObstructingEntity(vec, vec6, occlusionCheckEntity2, this.clears) == null;
                     }
                  }
               }
            }
         }
      }
   }

   private void invalidateOccludedOffset(Vec3 vec, AABB bounds) {
      if (this.cachedLocalOffset != null) {
         Vec3 cachedLocalOffset2 = this.cachedLocalOffset;
         Vec3 vec2 = this.projectOffsetToHitbox(vec, this.entity.position().add(this.resolveLeadOffset()), bounds, cachedLocalOffset2);
         Function1 clears2 = this.clears;
         Entity occlusionCheckEntity2 = this.occlusionCheckEntity;
         double reach2 = this.reach;
         Vec3 vec3 = vec2;
         boolean usedClearedCandidate2 = this.usedClearedCandidate;
         if (!AimPointSampler.canReachAimPoint(vec, bounds, vec3, reach2, occlusionCheckEntity2, usedClearedCandidate2 ? clears2 : null, this.blockFilter)) {
            this.cachedLocalOffset = null;
         }
      }
   }

   @Override
   public boolean isInstantSnap() {
      if (this.height == null && this.cachedLocalOffset != null) {
         this.cachedLocalOffset = null;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isSameTargetType(RotationTarget rotationTarget) {
      return rotationTarget instanceof EntityAim && ((EntityAim)rotationTarget).entity == this.entity;
   }

   @Override
   public String toString() {
      boolean flag = this.clears != null;
      boolean matched = this.lead != null;
      boolean matched2 = flag;
      double reach2 = this.reach;
      Double height2 = this.height;
      Entity entity2 = this.entity;
      return "EntityAim(entity=" + entity2 + ", height=" + height2 + ", reach=" + reach2 + ", clears=" + matched2 + ", lead=" + matched + ")";
   }

   private Vec3 resolveLeadOffset() {
      if (this.lead != null) {
         Vec3 vec = (Vec3)this.lead.invoke();
         if (vec != null) {
            return vec;
         }
      }

      return Vec3.ZERO;
   }

   private Vec3 selectBlendedAimPoint(Vec3 vec, Vec3 vec2) {
      double value = (double)System.nanoTime() * 1.0E-9;
      AABB bounds = this.entity.getBoundingBox().move(vec2.subtract(this.entity.position())).inflate((double)this.entity.getPickRadius());
      Vec3 cachedLocalOffset2 = this.cachedLocalOffset;
      Vec3 vec3;
      if (cachedLocalOffset2 == null) {
         this.blendStartOffset = null;
         vec3 = this.pickVisibleHitboxOffset(vec, vec2, bounds, value);
      } else if (value >= this.nextRepickTimeSec) {
         this.blendStartOffset = this.applySmoothstepBlend(cachedLocalOffset2, value);
         this.blendStartTimeSec = value;
         vec3 = this.applySmoothstepBlend(this.pickVisibleHitboxOffset(vec, vec2, bounds, value), value);
      } else {
         vec3 = this.applySmoothstepBlend(cachedLocalOffset2, value);
      }

      Vec3 vec4 = vec3;
      Vec3 vec5 = this.projectOffsetToHitbox(vec, vec2, bounds, vec4);
      this.lockedPitch = AimPointSampler.pitchDegrees(vec, vec5);
      return vec5;
   }

   private Vec3 projectOffsetToHitbox(Vec3 vec, Vec3 vec2, AABB bounds, Vec3 vec3) {
      AABB bounds2 = AimPointSampler.deflatedHitbox(bounds);
      double value = vec2.x + vec3.x;
      double value2 = vec2.z + vec3.z;
      return new Vec3(value, RangesKt.coerceIn(AimPointSampler.heightAtPitch(vec, value, value2, this.lockedPitch), bounds2.minY, bounds2.maxY), value2);
   }

   private Vec3 applySmoothstepBlend(Vec3 vec, double doubleVal) {
      if (this.blendStartOffset == null) {
         return vec;
      } else {
         Vec3 blendStartOffset2 = this.blendStartOffset;
         double value = (doubleVal - this.blendStartTimeSec) / 0.35;
         if (value >= 1.0) {
            this.blendStartOffset = null;
            return vec;
         } else {
            return blendStartOffset2.add(vec.subtract(blendStartOffset2).scale(value * value * (3.0 - 2.0 * value)));
         }
      }
   }

   private Vec3 pickVisibleHitboxOffset(Vec3 vec, Vec3 vec2, AABB bounds, double doubleVal) {
      Vec3 vec3 = null;
      boolean flag = false;
      AABB bounds2 = AimPointSampler.deflatedHitbox(bounds);
      Vec3 vec4 = AimPointSampler.naturalPitchPoint(bounds2, vec);
      Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec4, vec);
      Vec3[] vecs = new Vec3[]{AimPointSampler.jitteredPoint(vec4, bounds2), vec4};
      Sequence sequence = SequencesKt.sequenceOf(vecs);
      Sequence sequence2 = AimPointSampler.boxSamplePoints(bounds2);
      Sequence sequence3 = SequencesKt.plus(sequence, SequencesKt.sortedWith(sequence2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec = (Vec3)_cmpA1;
         Comparable cmpComparable = Rotation.COMPANION.resolveRotationSecondary(cmpVec, (vec)).computeDistance((rotation));
         cmpVec = (Vec3)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, Rotation.COMPANION.resolveRotationSecondary(cmpVec, (vec)).computeDistance((rotation)));
      })));
      Iterator it = sequence3.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            Vec3 vec5 = (Vec3)item;
            if (!AimPointSampler.hasClearAimConeDefault(vec, bounds, vec5, this.reach, this.occlusionCheckEntity, null, this.blockFilter, 32, null)) {
               continue;
            }

            obj = item;
            break;
         }

      Vec3 vec6 = (Vec3)obj;
      if (vec6 == null && this.clears != null) {
         Iterator it2 = sequence3.iterator();

         obj = null;
         while (it2.hasNext()) {

            Object item2 = it2.next();
            Vec3 vec7 = (Vec3)item2;
            if (AimPointSampler.clearAimCone(vec, bounds, vec7, this.reach, this.occlusionCheckEntity, this.clears, this.blockFilter)) {
               obj = item2;
               break;
            }
         }

         obj = (Vec3)obj;
      } else {
         obj = null;
      }

      Vec3 vec8 = (Vec3)obj;
      obj = vec6;
      if (vec6 == null) {
         obj = vec8;
      }

      Vec3 vec9 = (Vec3)obj;
      this.usedClearedCandidate = vec8 != null;
      this.nextRepickTimeSec = doubleVal + (this.usedClearedCandidate ? Random.Default.nextDouble(0.3, 0.6) : Random.Default.nextDouble(1.5, 4.0));
      this.hasVisiblePoint = vec9 != null;
      obj = vec9;
      if (vec9 == null) {
         obj = AimPointSampler.closestPointAlongRay(bounds, vec, Rotation.COMPANION.getRotationSecondary().getPosition());
      }

      double value;
      label75: {
         vec3 = (Vec3)obj;
         value = (double)Rotation.COMPANION.getRotationSecondary().getPitch();
         Vec3 vec10 = new Vec3(vec3.x, AimPointSampler.heightAtPitch(vec, vec3.x, vec3.z, value), vec3.z);
         if (vec9 != null) {
            double minY = bounds2.minY;
            double maxY = bounds2.maxY;
            double y = vec10.y;
            if ((minY <= y) && (y <= maxY)) {
               Function1 clears2 = this.clears;
               Entity occlusionCheckEntity2 = this.occlusionCheckEntity;
               double reach2 = this.reach;
               boolean usedClearedCandidate2 = this.usedClearedCandidate;
               if (AimPointSampler.clearAimCone(vec, bounds, vec10, reach2, occlusionCheckEntity2, usedClearedCandidate2 ? clears2 : null, this.blockFilter)) {
                  flag = true;
                  break label75;
               }
            }
         }

         flag = false;
      }

      boolean matched = flag;
      this.lockedPitch = matched ? value : AimPointSampler.pitchDegrees(vec, vec3);
      Vec3 vec11 = new Vec3(vec3.x - vec2.x, 0.0, vec3.z - vec2.z);
      this.cachedLocalOffset = vec11;
      return vec11;
   }

   @Override
   public int hashCode() {
      int idx = this.entity.hashCode();
      idx = idx * 31 + (this.height == null ? 0 : this.height.hashCode());
      idx = idx * 31 + Double.hashCode(this.reach);
      idx = idx * 31 + (this.clears == null ? 0 : this.clears.hashCode());
      idx = idx * 31 + (this.lead == null ? 0 : this.lead.hashCode());
      return idx * 31 + (this.blockFilter == null ? 0 : this.blockFilter.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EntityAim)) {
         return false;
      } else {
         EntityAim entityAim = (EntityAim)other;
         if (!Objects.equals(this.entity, entityAim.entity)) {
            return false;
         } else if (!Intrinsics.areEqual(this.height, entityAim.height)) {
            return false;
         } else if (Double.compare(this.reach, entityAim.reach) != 0) {
            return false;
         } else if (!Objects.equals(this.clears, entityAim.clears)) {
            return false;
         } else {
            return (Objects.equals(this.lead, entityAim.lead)) && (Objects.equals(this.blockFilter, entityAim.blockFilter));
         }
      }
   }


   public EntityAim(Entity entity2, double doubleVal, kotlin.jvm.functions.Function1 callback) {
      this(entity2, (Double) null, doubleVal, callback, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function2) null, 50, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EntityAim(Entity entity2, double doubleVal) {
      this(entity2, (Double) null, doubleVal, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function2) null, 58, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EntityAim(Entity entity2, Double doubleVal, double doubleVal2) {
      this(entity2, doubleVal, doubleVal2, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function2) null, 56, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EntityAim(Entity entity2, Double doubleVal) {
      this(entity2, doubleVal, 0.0, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function2) null, 60, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EntityAim(Entity entity2) {
      this(entity2, (Double) null, 0.0, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function2) null, 62, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EntityAim(Entity entity2, Double doubleVal, double doubleVal2, kotlin.jvm.functions.Function1 callback) {
      this(entity2, doubleVal, doubleVal2, callback, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function2) null, 48, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EntityAim(Entity entity2, double doubleVal, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function2 block) {
      this(entity2, (Double) null, doubleVal, (kotlin.jvm.functions.Function1) null, action, block, 10, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public EntityAim(Entity entity2, kotlin.jvm.functions.Function1 callback) {
      this(entity2, (Double) null, 0.0, callback, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function2) null, 54, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
