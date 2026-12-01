package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public final class MineshaftPathScore {
   public final ShaftPoint targetPoint;
   public final int walkTicks;
   public final double totalDistance;
   public final int fallbackTicks;
   public final boolean reachable;
   public final ShaftPoint nearestPoint;

   public MineshaftPathScore(ShaftPoint targetPoint2, int walkTicks2, double totalDistance2, int fallbackTicks2, boolean reachable2, ShaftPoint nearestPoint2) {
      this.targetPoint = targetPoint2;
      this.walkTicks = walkTicks2;
      this.totalDistance = totalDistance2;
      this.fallbackTicks = fallbackTicks2;
      this.reachable = reachable2;
      this.nearestPoint = nearestPoint2;
   }

   public final ShaftPoint getTargetPoint() {
      return this.targetPoint;
   }

   public final int getWalkTicks() {
      return this.walkTicks;
   }

   public final double getTotalDistance() {
      return this.totalDistance;
   }

   public final int getFallbackTicks() {
      return this.fallbackTicks;
   }

   public final boolean isReachable() {
      return this.reachable;
   }

   public final ShaftPoint getNearestPoint() {
      return this.nearestPoint;
   }

   public final int getEffectiveTicks() {
      return this.reachable ? this.walkTicks : this.fallbackTicks;
   }
}
