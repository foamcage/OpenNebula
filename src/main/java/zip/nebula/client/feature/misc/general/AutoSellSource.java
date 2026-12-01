package zip.nebula.client.feature.misc.general;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum AutoSellSource {
   INVENTORY,
   SACKS;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
