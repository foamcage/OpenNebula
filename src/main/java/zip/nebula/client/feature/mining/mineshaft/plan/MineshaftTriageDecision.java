package zip.nebula.client.feature.mining.mineshaft.plan;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftTriageDecision {
   STAY,
   LEAVE,
   EMERGENCY;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
