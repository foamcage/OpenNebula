package zip.nebula.client.feature.inventoryqol.presets;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PresetApplySnapshot {
   public final List items;
   public final Map lookupMap;
   public final Map lookupMapPrimary;
   public final Map lookupMapSecondary;
   public final List itemsPrimary;
   public final Set itemSet;

   public PresetApplySnapshot(List items2, Map lookupMap2, Map lookupMapPrimary2, Map lookupMapSecondary2, List itemsPrimary2, Set itemSet2) {
      this.items = items2;
      this.lookupMap = lookupMap2;
      this.lookupMapPrimary = lookupMapPrimary2;
      this.lookupMapSecondary = lookupMapSecondary2;
      this.itemsPrimary = itemsPrimary2;
      this.itemSet = itemSet2;
   }

   public final List getItems() {
      return this.items;
   }

   public final Map getLookupMap() {
      return this.lookupMap;
   }

   public final Map getLookupMapPrimary() {
      return this.lookupMapPrimary;
   }

   public final Map getLookupMapSecondary() {
      return this.lookupMapSecondary;
   }

   public final List getItemsPrimary() {
      return this.itemsPrimary;
   }

   public final Set getItemSet() {
      return this.itemSet;
   }
}
