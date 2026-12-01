package zip.nebula.client.feature.mining.mineshaft.combat;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftEmergencyReason {
   COLD,
   LEAVE_FAILED,
   LITTLEFOOT,
   LEAVE_AT,
   EXPOSED,
   LOW_HEALTH,
   NO_ROPE;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
