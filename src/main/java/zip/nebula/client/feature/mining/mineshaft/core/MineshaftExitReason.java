package zip.nebula.client.feature.mining.mineshaft.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftExitReason {
   ROPE,
   WARP,
   DEATH,
   KICKED,
   STOPPED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
