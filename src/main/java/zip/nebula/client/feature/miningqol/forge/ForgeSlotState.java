package zip.nebula.client.feature.miningqol.forge;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum ForgeSlotState {
   IDLE,
   UNAVAILABLE,
   RUNNING,
   FINISHED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
