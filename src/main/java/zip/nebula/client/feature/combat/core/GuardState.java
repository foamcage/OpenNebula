package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import net.minecraft.world.phys.Vec3;

public final class GuardState {
   public final double x;
   public final double y;
   public final double z;
   public final float yaw;

   public GuardState(double x2, double y2, double z2, float yaw2) {
      this.x = x2;
      this.y = y2;
      this.z = z2;
      this.yaw = yaw2;
   }

   public final double getX() {
      return this.x;
   }

   public final double getY() {
      return this.y;
   }

   public final double getZ() {
      return this.z;
   }

   public final float getYaw() {
      return this.yaw;
   }

   public final Vec3 getPosition() {
      return new Vec3(this.x, this.y, this.z);
   }

   @Override
   public String toString() {
      float yaw2 = this.yaw;
      double z2 = this.z;
      double y2 = this.y;
      double x2 = this.x;
      return "GuardState(x=" + x2 + ", y=" + y2 + ", z=" + z2 + ", yaw=" + yaw2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.x);
      idx = idx * 31 + Double.hashCode(this.y);
      idx = idx * 31 + Double.hashCode(this.z);
      return idx * 31 + Float.hashCode(this.yaw);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GuardState)) {
         return false;
      } else {
         GuardState guardState = (GuardState)other;
         if (Double.compare(this.x, guardState.x) != 0) {
            return false;
         } else if (Double.compare(this.y, guardState.y) != 0) {
            return false;
         } else {
            return !(Double.compare(this.z, guardState.z) != 0) && (Float.compare(this.yaw, guardState.yaw) == 0);
         }
      }
   }
}
