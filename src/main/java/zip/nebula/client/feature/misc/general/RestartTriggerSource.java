package zip.nebula.client.feature.misc.general;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum RestartTriggerSource {
   MANUAL(true),
   REMOTE(false),
   AUTOMATION(false);

   public final boolean active;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private RestartTriggerSource(boolean active2) {
      this.active = active2;
   }

   public final boolean isActive() {
      return this.active;
   }

}
