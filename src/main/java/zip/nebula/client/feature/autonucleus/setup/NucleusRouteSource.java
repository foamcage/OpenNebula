package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.routes.engine.RouteBase;
public interface NucleusRouteSource {
   public static final class Auto implements NucleusRouteSource {
      public static final NucleusRouteSource.Auto INSTANCE = new NucleusRouteSource.Auto();

      @Override
      public String toString() {
         return "Auto";
      }

      @Override
      public int hashCode() {
         return 1173461718;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof NucleusRouteSource.Auto);
      }
   }

   public static final class Recorded implements NucleusRouteSource {
      public final RouteBase route;

      public Recorded(RouteBase route2) {
         this.route = route2;
      }

      public final RouteBase getRoute() {
         return this.route;
      }

      @Override
      public String toString() {
         return "Recorded(route=" + this.route + ")";
      }

      @Override
      public int hashCode() {
         return this.route.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof NucleusRouteSource.Recorded)) {
            return false;
         } else {
            NucleusRouteSource.Recorded recorded = (NucleusRouteSource.Recorded)other;
            return Objects.equals(this.route, recorded.route);
         }
      }
   }
}
