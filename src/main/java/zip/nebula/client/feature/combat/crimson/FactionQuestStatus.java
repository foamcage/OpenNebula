package zip.nebula.client.feature.combat.crimson;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum FactionQuestStatus {
   ACTIVE(false, 1, null),
   MISSING_ITEMS(false, 1, null),
   DELIVERABLE(true),
   CLAIMABLE(true),
   COLLECTED(false, 1, null);

   public final boolean enabled;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private FactionQuestStatus(boolean enabled2) {
      this.enabled = enabled2;
   }

   FactionQuestStatus(boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      this(flag);
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

}
