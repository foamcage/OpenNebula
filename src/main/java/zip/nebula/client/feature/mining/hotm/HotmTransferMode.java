package zip.nebula.client.feature.mining.hotm;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum HotmTransferMode {
   EXPORT,
   IMPORT;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
