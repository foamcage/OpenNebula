package zip.nebula.client.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum BehaviorTreeStatus {
   SUCCESS,
   FAILURE,
   RUNNING;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
