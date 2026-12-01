package zip.nebula.client.ui.widget.input;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum VirtualKeyShape {
   Key,
   IsoEnter,
   MouseLeft,
   MouseRight,
   Pill;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
