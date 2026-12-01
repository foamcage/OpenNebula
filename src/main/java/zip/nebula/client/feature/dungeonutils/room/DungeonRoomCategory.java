package zip.nebula.client.feature.dungeonutils.room;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum DungeonRoomCategory {
   BLOOD,
   CHAMPION,
   ENTRANCE,
   FAIRY,
   NORMAL,
   PUZZLE,
   RARE,
   TRAP;

   public static final DungeonRoomCategory.CompanionHandler Companion = new DungeonRoomCategory.CompanionHandler(null);
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final DungeonRoomCategory computeDungeonRoomCategory(int idx) {
         return switch (idx) {
            case 18 -> DungeonRoomCategory.BLOOD;
            case 30 -> DungeonRoomCategory.ENTRANCE;
            case 62 -> DungeonRoomCategory.TRAP;
            case 63, 85 -> DungeonRoomCategory.NORMAL;
            case 66 -> DungeonRoomCategory.PUZZLE;
            case 74 -> DungeonRoomCategory.CHAMPION;
            case 82 -> DungeonRoomCategory.FAIRY;
            default -> null;
         };
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
