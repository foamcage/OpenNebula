package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;

public final class LookPoint {
   public double x;
   public double y;
   public double z;
   public int keynodeIndex;

   public LookPoint(double x2, double y2, double z2, int keynodeIndex2) {
      this.x = x2;
      this.y = y2;
      this.z = z2;
      this.keynodeIndex = keynodeIndex2;
   }

   public final int getKeynodeIndex() {
      return this.keynodeIndex;
   }

   public final Vec3 getX() {
      return new Vec3(this.x, this.y, this.z);
   }

   public final LookPoint copy(double doubleVal, double doubleVal2, double doubleVal3, int idx) {
      return new LookPoint(doubleVal, doubleVal2, doubleVal3, idx);
   }

   public static LookPoint copyWithDefaults(LookPoint lookPoint, double doubleVal, double doubleVal2, double doubleVal3, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         doubleVal = lookPoint.x;
      }

      if ((index & 2) != 0) {
         doubleVal2 = lookPoint.y;
      }

      if ((index & 4) != 0) {
         doubleVal3 = lookPoint.z;
      }

      if ((index & 8) != 0) {
         idx = lookPoint.keynodeIndex;
      }

      return lookPoint.copy(doubleVal, doubleVal2, doubleVal3, idx);
   }

   @Override
   public String toString() {
      int keynodeIndex2 = this.keynodeIndex;
      double z2 = this.z;
      double y2 = this.y;
      double x2 = this.x;
      return "LookPoint(x=" + x2 + ", y=" + y2 + ", z=" + z2 + ", keynodeIndex=" + keynodeIndex2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.x);
      idx = idx * 31 + Double.hashCode(this.y);
      idx = idx * 31 + Double.hashCode(this.z);
      return idx * 31 + Integer.hashCode(this.keynodeIndex);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LookPoint)) {
         return false;
      } else {
         LookPoint lookPoint = (LookPoint)other;
         if (Double.compare(this.x, lookPoint.x) != 0) {
            return false;
         } else if (Double.compare(this.y, lookPoint.y) != 0) {
            return false;
         } else {
            return !(Double.compare(this.z, lookPoint.z) != 0) && (this.keynodeIndex == lookPoint.keynodeIndex);
         }
      }
   }

}
