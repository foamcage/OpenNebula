package zip.nebula.client.util.pathfinding.walk;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum WalkTaskStatus {
   Running,
   Reached,
   TimedOut;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
