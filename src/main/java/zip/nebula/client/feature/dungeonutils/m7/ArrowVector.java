package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.internal.StabilityInferred;

public final class ArrowVector {
   public final double x;
   public final double y;
   public final double z;

   public ArrowVector(double x2, double y2, double z2) {
      this.x = x2;
      this.y = y2;
      this.z = z2;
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

   public final double computeDistance() {
      return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
   }

   public final boolean isX() {
      return Math.abs(this.x) <= Double.MAX_VALUE && Math.abs(this.y) <= Double.MAX_VALUE && Math.abs(this.z) <= Double.MAX_VALUE;
   }

   public final ArrowVector copy(double doubleVal, double doubleVal2, double doubleVal3) {
      return new ArrowVector(doubleVal, doubleVal2, doubleVal3);
   }

   public static ArrowVector copyWithDefaults(ArrowVector arrowVector, double doubleVal, double doubleVal2, double doubleVal3, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = arrowVector.x;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = arrowVector.y;
      }

      if ((idx & 4) != 0) {
         doubleVal3 = arrowVector.z;
      }

      return arrowVector.copy(doubleVal, doubleVal2, doubleVal3);
   }

   @Override
   public String toString() {
      double z2 = this.z;
      double y2 = this.y;
      double x2 = this.x;
      return "ArrowVector(x=" + x2 + ", y=" + y2 + ", z=" + z2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.x);
      idx = idx * 31 + Double.hashCode(this.y);
      return idx * 31 + Double.hashCode(this.z);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ArrowVector)) {
         return false;
      } else {
         ArrowVector arrowVector = (ArrowVector)other;
         if (Double.compare(this.x, arrowVector.x) != 0) {
            return false;
         } else {
            return !(Double.compare(this.y, arrowVector.y) != 0) && (Double.compare(this.z, arrowVector.z) == 0);
         }
      }
   }
}
