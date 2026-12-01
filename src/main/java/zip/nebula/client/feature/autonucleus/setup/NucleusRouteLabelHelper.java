package zip.nebula.client.feature.autonucleus.setup;

import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
public final class NucleusRouteLabelHelper {
   public static final String resolveText(NucleusRouteSource nucleusRouteSource) {
      String str;
      if (Objects.equals(nucleusRouteSource, NucleusRouteSource.Auto.INSTANCE)) {
         str = "Auto";
      } else {
         if (!(nucleusRouteSource instanceof NucleusRouteSource.Recorded)) {
            throw new NoWhenBranchMatchedException();
         }

         str = "Route: "
            + KotlinStringUtils.substringAfterLast(((NucleusRouteSource.Recorded)nucleusRouteSource).getRoute().getDisplayName(), '/');
      }

      return str;
   }
}
