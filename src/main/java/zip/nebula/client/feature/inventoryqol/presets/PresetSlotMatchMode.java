package zip.nebula.client.feature.inventoryqol.presets;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum PresetSlotMatchMode {
   ANY,
   EMPTY,
   ITEM;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public static EnumEntries getEntries() {
      return ENTRIES;
   }
}
