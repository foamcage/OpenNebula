package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
public final class ExactAim implements RotationTarget {
   public final Rotation rotation;
   public final float width;

   public ExactAim(Rotation rotation2, float width2) {
      this.rotation = rotation2;
      this.width = width2;
   }

   public ExactAim(Rotation rotation2, float floatVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         floatVal = 2.0F;
      }

      this(rotation2, floatVal);
   }

   public final Rotation getRotation() {
      return this.rotation;
   }

   @Override
   public ResolvedAimTarget resolveAimPoint(Vec3 vec, float floatVal) {
      return new ResolvedAimTarget(this.rotation, this.width, 0.0F, true);
   }

   @Override
   public boolean isAimWithinTolerance(Vec3 vec, Rotation rotation2) {
      double value = MouseGcdGrid.COMPANION.getDegreesPerStep() * 0.5 + 0.001;
      return (double)Math.abs(Rotation.COMPANION.resolveFactorAlt(rotation2.getYaw() - this.rotation.getYaw())) <= value
         && (double)Math.abs(rotation2.getPitch() - this.rotation.getPitch()) <= value;
   }

   @Override
   public boolean isSameTargetType(RotationTarget rotationTarget) {
      return rotationTarget instanceof ExactAim;
   }

   @Override
   public String toString() {
      return "ExactAim(rotation=" + this.rotation + ", width=" + this.width + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.rotation.hashCode();
      return idx * 31 + Float.hashCode(this.width);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ExactAim)) {
         return false;
      } else {
         ExactAim exactAim = (ExactAim)other;
         return (Objects.equals(this.rotation, exactAim.rotation)) && (Float.compare(this.width, exactAim.width) == 0);
      }
   }


   public ExactAim(Rotation rotation2) {
      this(rotation2, 0.0F, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
