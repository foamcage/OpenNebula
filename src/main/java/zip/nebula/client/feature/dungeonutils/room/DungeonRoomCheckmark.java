package zip.nebula.client.feature.dungeonutils.room;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum DungeonRoomCheckmark {
   GREEN,
   CLEARED,
   FAILED,
   DISCOVERED,
   UNOPENED,
   UNDISCOVERED;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
