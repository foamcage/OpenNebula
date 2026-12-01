package zip.nebula.client.feature.economy.bazaar;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum BazaarFailureReason {
   INSUFFICIENT_COINS,
   INSUFFICIENT_SPACE,
   PRICE_LIMIT,
   COOKIE_INACTIVE,
   SERVER_ERROR,
   NO_SELL_OFFERS,
   CLOSED,
   UNKNOWN;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
