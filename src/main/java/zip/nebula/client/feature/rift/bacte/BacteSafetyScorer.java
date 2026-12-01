package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;

public final class BacteSafetyScorer {
   public final Vec3 targetPosition;
   public final double threshold;
   public final double activeThreshold;
   public final double currentThreshold;
   public final double primaryThreshold;
   public final double secondaryThreshold;
   public final double cachedThreshold;
   public final double nextThreshold;
   public final double pendingThreshold;
   public final double targetThreshold;
   public final double latestThreshold;
   public final double previousThreshold;

   public BacteSafetyScorer(Vec3 targetPosition2, double threshold2, double activeThreshold2, double currentThreshold2, double primaryThreshold2, double secondaryThreshold2, double cachedThreshold2) {
      this.targetPosition = targetPosition2;
      this.threshold = threshold2;
      this.activeThreshold = activeThreshold2;
      this.currentThreshold = currentThreshold2;
      this.primaryThreshold = primaryThreshold2;
      this.secondaryThreshold = secondaryThreshold2;
      this.cachedThreshold = cachedThreshold2;
      this.nextThreshold = this.targetPosition.x - this.threshold / (double)2;
      this.pendingThreshold = this.targetPosition.x + this.threshold / (double)2;
      this.targetThreshold = this.targetPosition.z - this.threshold / (double)2;
      this.latestThreshold = this.targetPosition.z + this.threshold / (double)2;
      this.previousThreshold = this.targetPosition.y + this.activeThreshold;
   }

   public BacteSafetyScorer(Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 32) != 0) {
         doubleVal5 = 1.0;
      }

      if ((idx & 64) != 0) {
         doubleVal6 = 1.0;
      }

      this(vec, doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6);
   }

   public final Vec3 getTargetPosition() {
      return this.targetPosition;
   }

   public final double resolvePosition(Vec3 vec) {
      double value = Math.max(this.nextThreshold - vec.x, Math.max(vec.x - this.pendingThreshold, 0.0));
      double value2 = Math.max(this.targetPosition.y - vec.y, Math.max(vec.y - this.previousThreshold, 0.0));
      double value3 = Math.max(this.targetThreshold - vec.z, Math.max(vec.z - this.latestThreshold, 0.0));
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public final double resolveSafetyScorer(double doubleVal) {
      double value = doubleVal < this.currentThreshold ? this.currentThreshold - doubleVal : (doubleVal > this.primaryThreshold ? doubleVal - this.primaryThreshold : 0.0);
      return this.secondaryThreshold * (doubleVal > this.primaryThreshold ? this.cachedThreshold : 1.0) * value * value;
   }

   public BacteSafetyScorer(Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      this(vec, doubleVal, doubleVal2, doubleVal3, doubleVal4, 0.0, doubleVal5, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
