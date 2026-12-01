package zip.nebula.client.util.pathfinding.engine;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum PlayerPostureState {
   STANDING(0),
   FLYING(1),
   FALLING(2);

   public final int count;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private PlayerPostureState(int count2) {
      this.count = count2;
   }

   public final int getCount() {
      return this.count;
   }

}
