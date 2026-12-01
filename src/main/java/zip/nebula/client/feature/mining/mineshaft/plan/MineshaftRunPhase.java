package zip.nebula.client.feature.mining.mineshaft.plan;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftRunPhase {
   TRIAGE,
   RUNNING,
   LEAVING,
   STOPPED,
   ENDED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
