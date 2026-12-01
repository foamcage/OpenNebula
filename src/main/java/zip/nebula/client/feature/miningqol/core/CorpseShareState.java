package zip.nebula.client.feature.miningqol.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum CorpseShareState {
   NONE,
   SENDING,
   KICKED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
