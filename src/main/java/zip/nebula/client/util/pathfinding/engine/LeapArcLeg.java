package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftPathScore;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;

public final class LeapArcLeg {
   public final ShaftPoint launchPos;
   public final double walkDistance;
   public final double yaw;
   public final double launchVerticalVelocity;
   public final boolean jumpBeforeLeap;
   public final MineshaftPathScore simulatedArc;
   public final Double remainingWalkDistance;
   public final double launchPitch;

   public LeapArcLeg(ShaftPoint launchPos2, double walkDistance2, double yaw2, double launchVerticalVelocity2, boolean jumpBeforeLeap2, MineshaftPathScore simulatedArc2, Double remainingWalkDistance2) {
      this.launchPos = launchPos2;
      this.walkDistance = walkDistance2;
      this.yaw = yaw2;
      this.launchVerticalVelocity = launchVerticalVelocity2;
      this.jumpBeforeLeap = jumpBeforeLeap2;
      this.simulatedArc = simulatedArc2;
      this.remainingWalkDistance = remainingWalkDistance2;
      this.launchPitch = MineshaftGeometryHelper.INSTANCE.computeDistancePrimary(this.launchVerticalVelocity);
   }

   public final ShaftPoint getLaunchPos() {
      return this.launchPos;
   }

   public final double getWalkDistance() {
      return this.walkDistance;
   }

   public final double getYaw() {
      return this.yaw;
   }

   public final double getLaunchVerticalVelocity() {
      return this.launchVerticalVelocity;
   }

   public final boolean isJumpBeforeLeap() {
      return this.jumpBeforeLeap;
   }

   public final MineshaftPathScore getSimulatedArc() {
      return this.simulatedArc;
   }

   public final Double getRemainingWalkDistance() {
      return this.remainingWalkDistance;
   }

   public final double getLaunchPitch() {
      return this.launchPitch;
   }
}
