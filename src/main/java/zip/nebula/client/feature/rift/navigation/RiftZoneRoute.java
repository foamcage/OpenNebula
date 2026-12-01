package zip.nebula.client.feature.rift.navigation;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public interface RiftZoneRoute {
   default String getEntryWaypointName() {
      return null;
   }

   default String getExitWaypointName() {
      return null;
   }

   default boolean needsPortalTransition() {
      return false;
   }

   boolean isInTargetZone();

   boolean isReadyToOperate();

   RiftZoneRoute.TransitionStatus tickTransition(boolean flag, boolean flag2);

   void resetTransition();

   public interface TransitionStatus {
      public static final class Failed implements RiftZoneRoute.TransitionStatus {
         public final String reason;

         public Failed(String reason2) {
            this.reason = reason2;
         }

         public final String getReason() {
            return this.reason;
         }

         @Override
         public String toString() {
            return "Failed(reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            return this.reason.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof RiftZoneRoute.TransitionStatus.Failed)) {
               return false;
            } else {
               RiftZoneRoute.TransitionStatus.Failed failed = (RiftZoneRoute.TransitionStatus.Failed)other;
               return Objects.equals(this.reason, failed.reason);
            }
         }
      }

      public static final class Complete implements RiftZoneRoute.TransitionStatus {
         public static final RiftZoneRoute.TransitionStatus.Complete INSTANCE = new RiftZoneRoute.TransitionStatus.Complete();

         @Override
         public String toString() {
            return "Complete";
         }

         @Override
         public int hashCode() {
            return 1408571441;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof RiftZoneRoute.TransitionStatus.Complete);
         }
      }

      public static final class Running implements RiftZoneRoute.TransitionStatus {
         public static final RiftZoneRoute.TransitionStatus.Running INSTANCE = new RiftZoneRoute.TransitionStatus.Running();

         @Override
         public String toString() {
            return "Running";
         }

         @Override
         public int hashCode() {
            return -601198649;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof RiftZoneRoute.TransitionStatus.Running);
         }

         static {
         }



      }
   }
}
