package zip.nebula.client.feature.combat.healing;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum AutoHealPolicy {
   OFF,
   EMERGENCY,
   ALWAYS;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
