package zip.nebula.client.feature.mining.mineshaft.step;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftStepOutcome {
   RUNNING,
   DONE,
   SKIPPED,
   FAILED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
