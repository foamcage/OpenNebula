package zip.nebula.client.feature.mining.hotm;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum HotmValidationSeverity {
   BLOCKED,
   WARNING;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
