package zip.nebula.client.util.rotation.core;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
public final class PositionAim implements RotationTarget {
   public final Vec3 position;
   public final double radius;
   public final Float pitch;

   @Override
   public ResolvedAimTarget resolveAimPoint(Vec3 vec, float floatVal) {
      Vec3 vec2 = this.resolveAimPoint(vec);
      float amount = AimPointSampler.angularDiameter(this.radius * 2.0, vec.distanceTo(vec2));
      return new ResolvedAimTarget(Rotation.COMPANION.resolveRotationSecondary(vec2, vec), amount, amount / 2.0F, vec2);
   }

   @Override
   public boolean isSameTargetType(RotationTarget rotationTarget) {
      return rotationTarget instanceof PositionAim;
   }


   @Override
   public boolean isAimWithinTolerance(Vec3 vec, Rotation rotation) {
      Vec3 vec2 = this.resolveAimPoint(vec);
      Vec3 position2 = rotation.getPosition();
      double value = vec2.subtract(vec).dot(position2);
      return !(value <= 0.0) && (vec.add(position2.scale(value)).distanceTo(vec2) <= this.radius);
   }

   public PositionAim(Vec3 position2, double radius2, Float pitch2) {
      this.position = position2;
      this.radius = radius2;
      this.pitch = pitch2;
   }

   public PositionAim(Vec3 vec, double doubleVal, Float floatVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         doubleVal = 0.2;
      }

      if ((idx & 4) != 0) {
         floatVal = null;
      }

      this(vec, doubleVal, floatVal);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PositionAim)) {
         return false;
      } else {
         PositionAim positionAim = (PositionAim)other;
         if (!Objects.equals(this.position, positionAim.position)) {
            return false;
         } else {
            return !(Double.compare(this.radius, positionAim.radius) != 0) && (Intrinsics.areEqual(this.pitch, positionAim.pitch));
         }
      }
   }

   @Override
   public String toString() {
      Float pitch2 = this.pitch;
      double radius2 = this.radius;
      Vec3 position2 = this.position;
      return "PositionAim(position=" + position2 + ", radius=" + radius2 + ", pitch=" + pitch2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.position.hashCode();
      idx = idx * 31 + Double.hashCode(this.radius);
      return idx * 31 + (this.pitch == null ? 0 : this.pitch.hashCode());
   }

   public final Vec3 getPosition() {
      return this.position;
   }

   private Vec3 resolveAimPoint(Vec3 vec) {
      Vec3 vec2;
      if (this.pitch != null) {
         float amount = this.pitch.floatValue();
         vec2 = new Vec3(this.position.x, AimPointSampler.heightAtPitch(vec, this.position.x, this.position.z, (double)amount), this.position.z);
      } else {
         vec2 = this.position;
      }

      return vec2;
   }

   public PositionAim(Vec3 vec, double doubleVal) {
      this(vec, doubleVal, (Float) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public PositionAim(Vec3 vec) {
      this(vec, 0.0, (Float) null, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
