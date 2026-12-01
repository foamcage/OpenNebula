package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class ViewAim implements RotationTarget {
   public final Rotation rotation;
   public final float tolerance;
   public final float width;
   public final Function1 accepts;

   public ViewAim(Rotation rotation2, float tolerance2, float width2, Function1 accepts2) {
      this.rotation = rotation2;
      this.tolerance = tolerance2;
      this.width = width2;
      this.accepts = accepts2;
   }

   public ViewAim(Rotation rotation2, float floatVal, float floatVal2, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         floatVal = 1.5F;
      }

      if ((idx & 4) != 0) {
         floatVal2 = 3.0F;
      }

      if ((idx & 8) != 0) {
         callback = null;
      }

      this(rotation2, floatVal, floatVal2, callback);
   }

   public final Rotation getRotation() {
      return this.rotation;
   }

   @Override
   public ResolvedAimTarget resolveAimPoint(Vec3 vec, float floatVal) {
      return new ResolvedAimTarget(this.rotation, this.width, this.tolerance);
   }

   @Override
   public boolean isAimWithinTolerance(Vec3 vec, Rotation rotation2) {
      return rotation2.computeDistance(this.rotation) <= this.tolerance && (this.accepts != null ? (Boolean)this.accepts.invoke(rotation2) : true);
   }

   @Override
   public boolean isSameTargetType(RotationTarget rotationTarget) {
      return rotationTarget instanceof ViewAim;
   }

   @Override
   public String toString() {
      boolean flag = this.accepts != null;
      float width2 = this.width;
      float tolerance2 = this.tolerance;
      Rotation rotation2 = this.rotation;
      return "ViewAim(rotation=" + rotation2 + ", tolerance=" + tolerance2 + ", width=" + width2 + ", accepts=" + flag + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.rotation.hashCode();
      idx = idx * 31 + Float.hashCode(this.tolerance);
      idx = idx * 31 + Float.hashCode(this.width);
      return idx * 31 + (this.accepts == null ? 0 : this.accepts.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ViewAim)) {
         return false;
      } else {
         ViewAim viewAim = (ViewAim)other;
         if (!Objects.equals(this.rotation, viewAim.rotation)) {
            return false;
         } else if (Float.compare(this.tolerance, viewAim.tolerance) != 0) {
            return false;
         } else {
            return !(Float.compare(this.width, viewAim.width) != 0) && (Objects.equals(this.accepts, viewAim.accepts));
         }
      }
   }


   public ViewAim(Rotation rotation2, float floatVal) {
      this(rotation2, floatVal, 0.0F, (kotlin.jvm.functions.Function1) null, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ViewAim(Rotation rotation2) {
      this(rotation2, 0.0F, 0.0F, (kotlin.jvm.functions.Function1) null, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ViewAim(Rotation rotation2, float floatVal, float floatVal2) {
      this(rotation2, floatVal, floatVal2, (kotlin.jvm.functions.Function1) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ViewAim(Rotation rotation2, kotlin.jvm.functions.Function1 callback) {
      this(rotation2, 0.0F, 0.0F, callback, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ViewAim(Rotation rotation2, float floatVal, kotlin.jvm.functions.Function1 callback) {
      this(rotation2, floatVal, 0.0F, callback, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
