package zip.nebula.client.feature.mining.mineshaft.combat;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftCombatRole {
   DEFEND,
   LITTLEFOOT;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
