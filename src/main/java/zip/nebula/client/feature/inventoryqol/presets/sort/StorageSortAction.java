package zip.nebula.client.feature.inventoryqol.presets.sort;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum StorageSortAction {
   NONE("None"),
   AUTO_SORT("Auto Sort"),
   STASH("Stash");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public final String getLabel() {
      return this.label;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   private StorageSortAction(String label2) {
      this.label = label2;
   }
}
