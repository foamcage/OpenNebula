package zip.nebula.client.feature.inventoryqol.presets.sort;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class StorageSortContext {
   public final List items;
   public final Map lookupMap;
   public final Set itemSet;
   public final List itemsPrimary;
   public final Set itemSetPrimary;
   public final boolean enabled;

   public StorageSortContext(List items2, Map lookupMap2, Set itemSet2, List itemsPrimary2, Set itemSetPrimary2, boolean enabled2) {
      this.items = items2;
      this.lookupMap = lookupMap2;
      this.itemSet = itemSet2;
      this.itemsPrimary = itemsPrimary2;
      this.itemSetPrimary = itemSetPrimary2;
      this.enabled = enabled2;
   }

   public final List getItems() {
      return this.items;
   }

   public final Map getLookupMap() {
      return this.lookupMap;
   }

   public final Set getItemSet() {
      return this.itemSet;
   }

   public final List getItemsPrimary() {
      return this.itemsPrimary;
   }

   public final Set getItemSetPrimary() {
      return this.itemSetPrimary;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }
}
