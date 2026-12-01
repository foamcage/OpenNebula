package zip.nebula.client.skyblock.menu;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum TradeFailureReason {
   COOKIE_INACTIVE,
   NO_ITEMS,
   DIFFERENT_INVENTORY,
   SERVER_ERROR,
   UNKNOWN;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
