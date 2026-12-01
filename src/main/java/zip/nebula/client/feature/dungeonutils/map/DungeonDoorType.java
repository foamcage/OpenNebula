package zip.nebula.client.feature.dungeonutils.map;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum DungeonDoorType {
   BLOOD,
   ENTRANCE,
   NORMAL,
   WITHER;

   public static final DungeonDoorType.CompanionHandler Companion = new DungeonDoorType.CompanionHandler(null);
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final DungeonDoorType computeDungeonDoorType(int idx) {
         return switch (idx) {
            case 18 -> DungeonDoorType.BLOOD;
            case 30 -> DungeonDoorType.ENTRANCE;
            case 62, 63, 66, 74, 82, 85 -> DungeonDoorType.NORMAL;
            case 119 -> DungeonDoorType.WITHER;
            default -> null;
         };
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
