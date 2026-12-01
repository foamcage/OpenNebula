package zip.nebula.client.feature.mining.mineshaft.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftEntryOutcome {
   ENTERED,
   NOT_ENTERED,
   STAYED,
   LEFT_TUNNELS,
   HOST_RETURNING;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
