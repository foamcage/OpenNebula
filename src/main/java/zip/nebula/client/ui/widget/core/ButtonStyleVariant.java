package zip.nebula.client.ui.widget.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum ButtonStyleVariant {
   Primary,
   Secondary,
   Ghost,
   Danger;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
