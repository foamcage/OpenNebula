package zip.nebula.client.feature.routes.waypoint;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
public abstract class EtherwarpPlanResult {
   public static final int COMPOSE_STABILITY;


   public EtherwarpPlanResult() {
   }

   public EtherwarpPlanResult(DefaultConstructorMarker defaultMarker) {
      this();
   }

   static {

      COMPOSE_STABILITY = 8;
   }



   public static final class Impossible extends EtherwarpPlanResult {
      public static final EtherwarpPlanResult.Impossible INSTANCE = new EtherwarpPlanResult.Impossible();

      public Impossible() {
         super(null);
      }

      @Override
      public String toString() {
         return "Impossible";
      }

      @Override
      public int hashCode() {
         return 1520037926;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof EtherwarpPlanResult.Impossible);
      }
   }

   public static final class Success extends EtherwarpPlanResult {
      public final List waypoints;

      public Success(List waypoints2) {
         super(null);
         this.waypoints = waypoints2;
      }

      public final List getWaypoints() {
         return this.waypoints;
      }

      @Override
      public String toString() {
         return "Success(waypoints=" + this.waypoints + ")";
      }

      @Override
      public int hashCode() {
         return this.waypoints.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EtherwarpPlanResult.Success)) {
            return false;
         } else {
            EtherwarpPlanResult.Success success = (EtherwarpPlanResult.Success)other;
            return Objects.equals(this.waypoints, success.waypoints);
         }
      }
   }

   public static final class Failed extends EtherwarpPlanResult {
      public final String reason;

      public Failed(String reason2) {
         super(null);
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
         } else if (!(other instanceof EtherwarpPlanResult.Failed)) {
            return false;
         } else {
            EtherwarpPlanResult.Failed failed = (EtherwarpPlanResult.Failed)other;
            return Objects.equals(this.reason, failed.reason);
         }
      }
   }

   public static final class Partial extends EtherwarpPlanResult {
      public final List waypoints;
      public final String reason;

      public Partial(List waypoints2, String reason2) {
         super(null);
         this.waypoints = waypoints2;
         this.reason = reason2;
      }

      public final List getWaypoints() {
         return this.waypoints;
      }

      public final String getReason() {
         return this.reason;
      }

      @Override
      public String toString() {
         return "Partial(waypoints=" + this.waypoints + ", reason=" + this.reason + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.waypoints.hashCode();
         return idx * 31 + this.reason.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EtherwarpPlanResult.Partial)) {
            return false;
         } else {
            EtherwarpPlanResult.Partial partial = (EtherwarpPlanResult.Partial)other;
            return (Objects.equals(this.waypoints, partial.waypoints)) && (Objects.equals(this.reason, partial.reason));
         }
      }
   }
}
