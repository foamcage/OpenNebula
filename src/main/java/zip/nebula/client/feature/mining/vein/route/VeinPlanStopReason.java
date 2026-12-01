package zip.nebula.client.feature.mining.vein.route;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum VeinPlanStopReason {
   COVERED,
   PICK_CAP,
   CHECK_CAP,
   NO_OPTION,
   TAIL;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
