package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.ranges.RangesKt;
import zip.nebula.client.network.telemetry.ServerPingTracker;

public final class RotationTimingCalculator {
   public static final RotationTimingCalculator INSTANCE = new RotationTimingCalculator();

   private static final double resolveDistance(double doubleVal, double doubleVal2) {
      return RotationController.invokeWithDefaultsAlt(RotationController.INSTANCE, doubleVal2, doubleVal, 0.0, 4, null) * 1000.0 / 50.0;
   }


   public final float getFactor() {
      return (float)(this.getDistance() / 50.0);
   }

   public final float computeFactor(int idx) {
      return (float)Math.max((double)idx / 50.0, 1.0);
   }



   public final int computeCount() {
      return (int)Math.ceil((double)this.getFactor()) + 1;
   }

   static {
   }

   private double resolveDistance() {
      Double distancePrimary = ServerPingTracker.INSTANCE.getDistancePrimary();
      double value = distancePrimary.doubleValue();
      return (value > 0.0 ? distancePrimary : null) != null ? value > 0.0 ? distancePrimary : null : 100.0;
   }

   public final RotationTimingCalculator.StateData resolveDistance(double doubleVal) {
      double value = RangesKt.coerceAtLeast((resolveDistance(doubleVal, 90.0) - resolveDistance(doubleVal, 15.0)) / 75.0, 0.0);
      return new RotationTimingCalculator.StateData((float)resolveDistance(doubleVal, 45.0), (float)value);
   }

   public final double getDistance() {
      return this.resolveDistance() + 50.0;
   }

   public static final class StateData {
      public final float factor;
      public final float primaryFactor;

      public StateData(float factor2, float primaryFactor2) {
         this.factor = factor2;
         this.primaryFactor = primaryFactor2;
      }

      public final float getFactor() {
         return this.factor;
      }

      public final float getPrimaryFactor() {
         return this.primaryFactor;
      }
   }
}
