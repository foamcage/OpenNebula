package zip.nebula.client.network.proxy;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public interface ProxyProbeState {
   public static final class Reachable implements ProxyProbeState {
      public final long ping;

      public Reachable(long ping2) {
         this.ping = ping2;
      }

      public final long getPing() {
         return this.ping;
      }

      @Override
      public String toString() {
         return "Reachable(ping=" + this.ping + ")";
      }

      @Override
      public int hashCode() {
         return Long.hashCode(this.ping);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ProxyProbeState.Reachable)) {
            return false;
         } else {
            ProxyProbeState.Reachable reachable = (ProxyProbeState.Reachable)other;
            return this.ping == reachable.ping;
         }
      }
   }

   public static final class Unknown implements ProxyProbeState {
      public static final ProxyProbeState.Unknown INSTANCE = new ProxyProbeState.Unknown();

      @Override
      public String toString() {
         return "Unknown";
      }

      @Override
      public int hashCode() {
         return 271307362;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof ProxyProbeState.Unknown);
      }
   }

   public static final class Unreachable implements ProxyProbeState {
      public final String reason;

      public Unreachable(String reason2) {
         this.reason = reason2;
      }

      public final String getReason() {
         return this.reason;
      }

      @Override
      public String toString() {
         return "Unreachable(reason=" + this.reason + ")";
      }

      @Override
      public int hashCode() {
         return this.reason.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ProxyProbeState.Unreachable)) {
            return false;
         } else {
            ProxyProbeState.Unreachable unreachable = (ProxyProbeState.Unreachable)other;
            return Objects.equals(this.reason, unreachable.reason);
         }
      }
   }

   public static final class Testing implements ProxyProbeState {
      public static final ProxyProbeState.Testing INSTANCE = new ProxyProbeState.Testing();

      @Override
      public String toString() {
         return "Testing";
      }

      @Override
      public int hashCode() {
         return -866297816;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof ProxyProbeState.Testing);
      }
   }
}
