package zip.nebula.client.ui.compose.runtime;

import java.util.Map;
import kotlin.jvm.functions.Function2;

public final class NavGraph {
   public final Map destinations;
   public static final int STABLE_MASK = 8;

   public NavGraph(Map destinations2) {
      this.destinations = destinations2;
   }

   public final Function2 getDestination(String str) {
      return (Function2)this.destinations.get(str);
   }
}
