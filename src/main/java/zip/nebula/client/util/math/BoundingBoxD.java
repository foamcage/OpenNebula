package zip.nebula.client.util.math;

import androidx.compose.runtime.internal.StabilityInferred;

public final class BoundingBoxD {
   public final double minX;
   public final double minY;
   public final double minZ;
   public final double maxX;
   public final double maxY;
   public final double maxZ;

   public BoundingBoxD(double minX2, double minY2, double minZ2, double maxX2, double maxY2, double maxZ2) {
      this.minX = minX2;
      this.minY = minY2;
      this.minZ = minZ2;
      this.maxX = maxX2;
      this.maxY = maxY2;
      this.maxZ = maxZ2;
   }

   public final double getMinX() {
      return this.minX;
   }

   public final double getMinY() {
      return this.minY;
   }

   public final double getMinZ() {
      return this.minZ;
   }

   public final double getMaxX() {
      return this.maxX;
   }

   public final double getMaxY() {
      return this.maxY;
   }

   public final double getMaxZ() {
      return this.maxZ;
   }

   public final BoundingBoxD copy(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6) {
      return new BoundingBoxD(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6);
   }

   public static BoundingBoxD copyWithDefaults(
      BoundingBoxD boundingBoxD, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         doubleVal = boundingBoxD.minX;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = boundingBoxD.minY;
      }

      if ((idx & 4) != 0) {
         doubleVal3 = boundingBoxD.minZ;
      }

      if ((idx & 8) != 0) {
         doubleVal4 = boundingBoxD.maxX;
      }

      if ((idx & 16) != 0) {
         doubleVal5 = boundingBoxD.maxY;
      }

      if ((idx & 32) != 0) {
         doubleVal6 = boundingBoxD.maxZ;
      }

      return boundingBoxD.copy(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6);
   }

   @Override
   public String toString() {
      double maxZ2 = this.maxZ;
      double maxY2 = this.maxY;
      double maxX2 = this.maxX;
      double minZ2 = this.minZ;
      double minY2 = this.minY;
      double minX2 = this.minX;
      return "Box(minX=" + minX2 + ", minY=" + minY2 + ", minZ=" + minZ2 + ", maxX=" + maxX2 + ", maxY=" + maxY2 + ", maxZ=" + maxZ2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.minX);
      idx = idx * 31 + Double.hashCode(this.minY);
      idx = idx * 31 + Double.hashCode(this.minZ);
      idx = idx * 31 + Double.hashCode(this.maxX);
      idx = idx * 31 + Double.hashCode(this.maxY);
      return idx * 31 + Double.hashCode(this.maxZ);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BoundingBoxD)) {
         return false;
      } else {
         BoundingBoxD boundingBoxD = (BoundingBoxD)other;
         if (Double.compare(this.minX, boundingBoxD.minX) != 0) {
            return false;
         } else if (Double.compare(this.minY, boundingBoxD.minY) != 0) {
            return false;
         } else if (Double.compare(this.minZ, boundingBoxD.minZ) != 0) {
            return false;
         } else if (Double.compare(this.maxX, boundingBoxD.maxX) != 0) {
            return false;
         } else {
            return !(Double.compare(this.maxY, boundingBoxD.maxY) != 0) && (Double.compare(this.maxZ, boundingBoxD.maxZ) == 0);
         }
      }
   }
}
