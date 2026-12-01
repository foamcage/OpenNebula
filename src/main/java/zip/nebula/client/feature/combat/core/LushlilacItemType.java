package zip.nebula.client.feature.combat.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;

public enum LushlilacItemType {
   LUSHLILAC("Lushlilac", DurationKt.toDuration(8, DurationUnit.HOURS)),
   LUSHLILAC_BONBON("Lushlilac Bonbon", DurationKt.toDuration(12, DurationUnit.HOURS)),
   PRIME_LUSHLILAC_BONBON("Prime Lushlilac Bonbon", DurationKt.toDuration(18, DurationUnit.HOURS)),
   EXALTED_LUSHLILAC_BONBON("Exalted Lushlilac Bonbon", DurationKt.toDuration(24, DurationUnit.HOURS));

   public final String text;
   public final long timestamp;
   public final String secondaryText;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final String getSecondaryText() {
      return this.secondaryText;
   }

   public final String getText() {
      return this.text;
   }

   private LushlilacItemType(String text2, long timestamp2) {
      this.text = text2;
      this.timestamp = timestamp2;
      this.secondaryText = this.name();
   }


   public static EnumEntries getEntries() {
      return ENTRIES;
   }
}
