package zip.nebula.client.util.text;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MarkdownSpanStyle {
   LINK,
   BOLD,
   CODE,
   STRIKE,
   ITALIC;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
