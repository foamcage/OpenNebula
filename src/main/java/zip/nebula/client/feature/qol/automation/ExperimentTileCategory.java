package zip.nebula.client.feature.qol.automation;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum ExperimentTileCategory {
   FILLER,
   FOCUS,
   LEVEL_BOTTLE,
   VALUABLE,
   SPECIAL;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
