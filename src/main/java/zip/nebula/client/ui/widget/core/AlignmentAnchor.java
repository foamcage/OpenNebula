package zip.nebula.client.ui.widget.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum AlignmentAnchor {
   Start,
   Center,
   End;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
