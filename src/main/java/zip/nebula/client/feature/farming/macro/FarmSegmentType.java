package zip.nebula.client.feature.farming.macro;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum FarmSegmentType {
   LANE,
   DROPDOWN,
   REWARP;

   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

}
