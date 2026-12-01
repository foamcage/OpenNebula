package zip.nebula.client.feature.economy.bazaar;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum PriceBasisMode {
   ITEM,
   BEST_TIER,
   TOP_TIER;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
