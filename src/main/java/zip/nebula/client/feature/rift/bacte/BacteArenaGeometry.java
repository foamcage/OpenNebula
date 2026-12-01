package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.AABB;

public final class BacteArenaGeometry {
   public static final BacteArenaGeometry INSTANCE = new BacteArenaGeometry();
   public static final double SCALE_FACTOR = Math.sqrt(2.0);

   public final double computeBounds(AABB bounds, double doubleVal, double doubleVal2) {
      return Math.hypot(Math.max(0.0, Math.max(bounds.minX - doubleVal, doubleVal - bounds.maxX)), Math.max(0.0, Math.max(bounds.minZ - doubleVal2, doubleVal2 - bounds.maxZ)));
   }

   public final double resolveBounds(AABB bounds, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      double value = Math.max(doubleVal - bounds.maxX, bounds.minX - doubleVal3);
      double value2 = Math.max(doubleVal2 - bounds.maxZ, bounds.minZ - doubleVal4);
      return value <= 0.0 && value2 <= 0.0 ? Math.max(value, value2) : Math.hypot(Math.max(value, 0.0), Math.max(value2, 0.0));
   }

   public final double resolveBounds(AABB bounds, double doubleVal, double doubleVal2, double doubleVal3) {
      double x = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x;
      double z = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z;
      double value = 25.32;
      double value2 = 26.32;
      double value3 = this.resolveArenaGeometry(doubleVal, doubleVal2) + doubleVal3;
      Double value4 = this.resolveBounds(bounds, x, z, doubleVal, doubleVal2, value3);
      if (value4 != null) {
         double value5 = value4.doubleValue();
         return value5;
      } else {
         double value6 = this.resolveBoundsNow(bounds, x, z, doubleVal, doubleVal2, value);
         double value7 = this.resolveBoundsNow(bounds, x, z, doubleVal + 180.0, doubleVal2 + 180.0, value2);
         return Math.min(value6, value7) - value3;
      }
   }

   private Double resolveBounds(AABB bounds, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      double value = (bounds.minX + bounds.maxX) / 2.0 - doubleVal;
      double value2 = (bounds.minZ + bounds.maxZ) / 2.0 - doubleVal2;
      double value3 = Math.hypot(value, value2);
      double value4 = Math.hypot(bounds.maxX - bounds.minX, bounds.maxZ - bounds.minZ) / 2.0;
      if (value3 < value4 + doubleVal5 + 2.0) {
         return null;
      } else {
         double value5 = Math.toDegrees(Math.atan2(value2, value));
         double value6 = Math.min(this.resolveArenaGeometry(value5, doubleVal3, doubleVal4), this.resolveArenaGeometry(value5, doubleVal3 + 180.0, doubleVal4 + 180.0));
         if (value6 >= 90.0) {
            return value3 - value4 - doubleVal5;
         } else {
            double value7 = value3 * Math.sin(Math.toRadians(value6)) - value4 - doubleVal5;
            Double value8 = value7;
            double value9 = value8.doubleValue();
            return value9 > 2.0 ? value8 : null;
         }
      }
   }

   private double resolveArenaGeometry(double doubleVal, double doubleVal2, double doubleVal3) {
      double value = doubleVal3 - doubleVal2;
      if (value >= 360.0) {
         return 0.0;
      } else {
         double value2 = ((doubleVal - doubleVal2) % 360.0 + 360.0) % 360.0;
         return value2 <= value ? 0.0 : Math.min(value2 - value, 360.0 - value2);
      }
   }

   public final double resolveArenaGeometry(double doubleVal, double doubleVal2) {
      double value = Math.ceil((doubleVal - 45.0) / 90.0) * 90.0 + 45.0;
      return value <= doubleVal2 ? 1.82 * SCALE_FACTOR : Math.max(this.resolveArenaGeometry(doubleVal), this.resolveArenaGeometry(doubleVal2));
   }

   private double resolveArenaGeometry(double doubleVal) {
      double value = Math.toRadians(doubleVal);
      return 1.82 * (Math.abs(Math.cos(value)) + Math.abs(Math.sin(value)));
   }

   public final double resolveBoundsNow(AABB bounds, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      double value = doubleVal4 - doubleVal3;
      if (value >= 360.0) {
         return Math.max(0.0, this.computeBounds(bounds, doubleVal, doubleVal2) - doubleVal5);
      } else {
         double value2 = this.computeArenaGeometry(bounds.minX - doubleVal, bounds.minZ - doubleVal2, doubleVal3, value, doubleVal5);
         double[] doubleVals = new double[]{
            this.computeArenaGeometry(bounds.minX - doubleVal, bounds.maxZ - doubleVal2, doubleVal3, value, doubleVal5),
            this.computeArenaGeometry(bounds.maxX - doubleVal, bounds.minZ - doubleVal2, doubleVal3, value, doubleVal5),
            this.computeArenaGeometry(bounds.maxX - doubleVal, bounds.maxZ - doubleVal2, doubleVal3, value, doubleVal5)
         };
         double value3 = ComparisonsKt.minOf(value2, doubleVals);
         double value4 = doubleVal + doubleVal5 * Math.cos(Math.toRadians(doubleVal3));
         double value5 = doubleVal2 + doubleVal5 * Math.sin(Math.toRadians(doubleVal3));
         double value6 = doubleVal + doubleVal5 * Math.cos(Math.toRadians(doubleVal4));
         double value7 = doubleVal2 + doubleVal5 * Math.sin(Math.toRadians(doubleVal4));
         if (value3 != 0.0 && !this.canBounds(bounds, doubleVal, doubleVal2, value4, value5) && !this.canBounds(bounds, doubleVal, doubleVal2, value6, value7)) {
            double[] doubleVals2 = new double[]{this.computeBounds(bounds, doubleVal, doubleVal2), this.computeBounds(bounds, value4, value5), this.computeBounds(bounds, value6, value7)};
            return ComparisonsKt.minOf(value3, doubleVals2);
         } else {
            return 0.0;
         }
      }
   }

   public final boolean canBounds(AABB bounds, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      double value = doubleVal3 - doubleVal;
      double value2 = doubleVal4 - doubleVal2;
      double[] doubleVals = new double[]{0.0, 1.0};
      return this.isFactorArray(-value, doubleVal - bounds.minX, doubleVals)
         && this.isFactorArray(value, bounds.maxX - doubleVal, doubleVals)
         && this.isFactorArray(-value2, doubleVal2 - bounds.minZ, doubleVals)
         && this.isFactorArray(value2, bounds.maxZ - doubleVal2, doubleVals);
   }

   private boolean isFactorArray(double doubleVal, double doubleVal2, double[] doubleVals) {
      if (doubleVal == 0.0) {
         return doubleVal2 >= 0.0;
      } else {
         double value = doubleVal2 / doubleVal;
         if (doubleVal < 0.0) {
            doubleVals[0] = Math.max(doubleVals[0], value);
         } else {
            doubleVals[1] = Math.min(doubleVals[1], value);
         }

         return doubleVals[0] <= doubleVals[1];
      }
   }

   private double computeArenaGeometry(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      double value = Math.toDegrees(Math.atan2(doubleVal2, doubleVal));
      return ((value - doubleVal3) % 360.0 + 360.0) % 360.0 <= doubleVal4
         ? Math.max(0.0, Math.hypot(doubleVal, doubleVal2) - doubleVal5)
         : Math.min(this.resolveArenaGeometry(doubleVal, doubleVal2, doubleVal3, doubleVal5), this.resolveArenaGeometry(doubleVal, doubleVal2, doubleVal3 + doubleVal4, doubleVal5));
   }

   private double resolveArenaGeometry(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      double value = Math.cos(Math.toRadians(doubleVal3));
      double value2 = Math.sin(Math.toRadians(doubleVal3));
      double value3 = RangesKt.coerceIn(doubleVal * value + doubleVal2 * value2, 0.0, doubleVal4);
      return Math.hypot(doubleVal - value3 * value, doubleVal2 - value3 * value2);
   }
}
