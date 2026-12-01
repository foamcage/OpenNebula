package zip.nebula.client.config.setting;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum KeybindContext {
   OUTSIDE_GUI,
   INSIDE_GUI,
   EVERYWHERE;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
