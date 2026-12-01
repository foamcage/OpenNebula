package zip.nebula.client.feature.dungeonutils.room;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum DungeonPlayerDisplayMode {
   CLASS,
   NAME,
   ODIN,
   CUSTOM,
   NONE;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
