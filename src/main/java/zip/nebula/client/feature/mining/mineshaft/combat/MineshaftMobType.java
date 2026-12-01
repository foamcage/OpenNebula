package zip.nebula.client.feature.mining.mineshaft.combat;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftMobType {
   BOWMAN("Glacite Bowman"),
   CAVER("Glacite Caver"),
   MUTT("Glacite Mutt"),
   MAGE("Glacite Mage"),
   LITTLEFOOT("Littlefoot"),
   UNKNOWN("Glacite mob");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   private MineshaftMobType(String label2) {
      this.label = label2;
   }

   public final String getLabel() {
      return this.label;
   }

}
