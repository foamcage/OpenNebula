package zip.nebula.client.ui.screen.core;

import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.runtime.NavGraph;

public final class NavigationRouteBuilder {
   public final Map routes = new LinkedHashMap();

   public final void registerRoute(String str, Function2 block) {
      this.routes.put(str, block);
   }

   public final NavGraph buildGraph() {
      return new NavGraph(this.routes);
   }
}
