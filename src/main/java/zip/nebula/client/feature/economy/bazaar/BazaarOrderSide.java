package zip.nebula.client.feature.economy.bazaar;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum BazaarOrderSide {
   BUY,
   SELL;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
