package zip.nebula.client.feature.miningqol.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum TriStateAnswer {
   YES,
   NO,
   UNKNOWN;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
