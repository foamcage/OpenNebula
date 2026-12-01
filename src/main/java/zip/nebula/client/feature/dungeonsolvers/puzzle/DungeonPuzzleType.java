package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;

public enum DungeonPuzzleType {
   BOMB_DEFUSE("Bomb Defuse", null, 2, null),
   BOULDER("Boulder", null, 2, null),
   CREEPER_BEAMS("Creeper Beams", null, 2, null),
   HIGHER_BLAZE("Higher Blaze", "Higher Or Lower"),
   ICE_FILL("Ice Fill", null, 2, null),
   ICE_PATH("Ice Path", null, 2, null),
   LOWER_BLAZE("Lower Blaze", "Higher Or Lower"),
   QUIZ("Quiz", null, 2, null),
   TELEPORT_MAZE("Teleport Maze", null, 2, null),
   THREE_WEIRDOS("Three Weirdos", null, 2, null),
   TIC_TAC_TOE("Tic Tac Toe", null, 2, null),
   WATER_BOARD("Water Board", null, 2, null);

   public static final DungeonPuzzleType.CompanionHandler Companion = new DungeonPuzzleType.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private DungeonPuzzleType(String label2, String labelPrimary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
   }

   DungeonPuzzleType(String str, String str2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         str2 = str;
      }

      this(str, str2);
   }

   public final String getLabel() {
      return this.label;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final DungeonPuzzleType computeDungeonPuzzleType(String str) {
         Iterable entries = DungeonPuzzleType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               DungeonPuzzleType dungeonPuzzleType = (DungeonPuzzleType)item;
               String[] strs = new String[]{dungeonPuzzleType.getLabel(), dungeonPuzzleType.getLabelPrimary()};
               if (!NebulaRuntime.isPayloadAlt(str, strs)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (DungeonPuzzleType)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
