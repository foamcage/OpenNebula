package zip.nebula.client.feature.farming.visitor;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum VisitorOfferState {
   NEW,
   HAS_ITEMS,
   ACCEPTED,
   REFUSED,
   IGNORED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
