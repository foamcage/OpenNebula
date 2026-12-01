package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.config.setting.NamedSettingOption;
public final class MultiRoute implements NamedSettingOption {
   public final String name;
   public final List routes;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public MultiRoute(String name2, List routes2) {
      this.name = name2;
      this.routes = routes2;
   }

   @Override
   public String getDisplayName() {
      return this.name;
   }

   public final List getRoutes() {
      return this.routes;
   }

   public final MultiRoute copy(String str, List list) {
      return new MultiRoute(str, list);
   }

   public static MultiRoute copyWithDefaults(MultiRoute multiRoute, String str, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = multiRoute.name;
      }

      if ((idx & 2) != 0) {
         list = multiRoute.routes;
      }

      return multiRoute.copy(str, list);
   }

   @Override
   public String toString() {
      return "MultiRoute(name=" + this.name + ", routes=" + this.routes + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      return idx * 31 + this.routes.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MultiRoute)) {
         return false;
      } else {
         MultiRoute multiRoute = (MultiRoute)other;
         return (Objects.equals(this.name, multiRoute.name)) && (Objects.equals(this.routes, multiRoute.routes));
      }
   }
}
