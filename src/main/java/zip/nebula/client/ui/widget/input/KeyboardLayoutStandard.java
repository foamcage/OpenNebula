package zip.nebula.client.ui.widget.input;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum KeyboardLayoutStandard {
   ANSI,
   ISO;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
