package zip.nebula.client.feature.mining.mineshaft.core;

import java.util.Arrays;
import java.util.Locale;

public final class ShaftPoint {
   public final double x;
   public final double y;
   public final double z;
   public static final int STABILITY_FLAGS = 0;

   public final double getX() {
      return this.x;
   }

   public final double distanceTo(ShaftPoint shaftPoint) {
      double value = this.x - shaftPoint.x;
      double value2 = this.y - shaftPoint.y;
      double value3 = this.z - shaftPoint.z;
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public final double getY() {
      return this.y;
   }

   public ShaftPoint(double x2, double y2, double z2) {
      this.x = x2;
      this.y = y2;
      this.z = z2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ShaftPoint)) {
         return false;
      } else {
         ShaftPoint shaftPoint = (ShaftPoint)other;
         if (Double.compare(this.x, shaftPoint.x) != 0) {
            return false;
         } else {
            return !(Double.compare(this.y, shaftPoint.y) != 0) && (Double.compare(this.z, shaftPoint.z) == 0);
         }
      }
   }

   @Override
   public String toString() {
      String str = "%.1f,%.1f,%.1f";
      Locale ROOT = Locale.ROOT;
      Object[] objs = new Object[]{this.x, this.y, this.z};
      return String.format(ROOT, str, objs);
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.x);
      idx = idx * 31 + Double.hashCode(this.y);
      return idx * 31 + Double.hashCode(this.z);
   }

   public final double horizontalDistanceTo(ShaftPoint shaftPoint) {
      return Math.hypot(this.x - shaftPoint.x, this.z - shaftPoint.z);
   }

   public final double getZ() {
      return this.z;
   }
}
