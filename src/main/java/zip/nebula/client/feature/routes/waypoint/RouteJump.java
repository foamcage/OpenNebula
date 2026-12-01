package zip.nebula.client.feature.routes.waypoint;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
public final class RouteJump {
   public final ParkourJump jump;
   public final int launch;
   public final int landing;

   public RouteJump(ParkourJump jump2, int launch2, int landing2) {
      this.jump = jump2;
      this.launch = launch2;
      this.landing = landing2;
   }

   public final ParkourJump getJump() {
      return this.jump;
   }

   public final int getLaunch() {
      return this.launch;
   }

   public final int getLanding() {
      return this.landing;
   }

   public final RouteJump copy(ParkourJump parkourJump, int idx, int index) {
      return new RouteJump(parkourJump, idx, index);
   }

   public static RouteJump copyWithDefaults(RouteJump routeJump, ParkourJump parkourJump, int idx, int index, int offset, Object obj) {
      if ((offset & 1) != 0) {
         parkourJump = routeJump.jump;
      }

      if ((offset & 2) != 0) {
         idx = routeJump.launch;
      }

      if ((offset & 4) != 0) {
         index = routeJump.landing;
      }

      return routeJump.copy(parkourJump, idx, index);
   }

   @Override
   public String toString() {
      int landing2 = this.landing;
      int launch2 = this.launch;
      ParkourJump jump2 = this.jump;
      return "RouteJump(jump=" + jump2 + ", launch=" + launch2 + ", landing=" + landing2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.jump.hashCode();
      idx = idx * 31 + Integer.hashCode(this.launch);
      return idx * 31 + Integer.hashCode(this.landing);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RouteJump)) {
         return false;
      } else {
         RouteJump routeJump = (RouteJump)other;
         if (!Objects.equals(this.jump, routeJump.jump)) {
            return false;
         } else {
            return !(this.launch != routeJump.launch) && (this.landing == routeJump.landing);
         }
      }
   }
}
