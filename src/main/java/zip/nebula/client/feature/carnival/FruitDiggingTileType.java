package zip.nebula.client.feature.carnival;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum FruitDiggingTileType {
   MINES("Mines"),
   ANCHOR("Anchor"),
   TREASURE("Treasure");

   public final String displayName;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getDisplayName() {
      return this.displayName;
   }

   private FruitDiggingTileType(String displayName2) {
      this.displayName = displayName2;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
