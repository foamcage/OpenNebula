package zip.nebula.client.feature.inventoryqol.wardrobe;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum WardrobeSlotStatus {
   EQUIPPED,
   READY,
   EMPTY,
   LOCKED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
