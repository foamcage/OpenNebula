package zip.nebula.client.network.telemetry;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum WebhookFieldSection {
   NONE,
   CONTENT,
   TITLE,
   DESCRIPTION,
   FOOTER,
   AUTHOR;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
