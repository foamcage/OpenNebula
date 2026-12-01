package zip.nebula.client.model;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum StatusColorTier {
   Green(2500),
   Yellow(500),
   Red(0);

   public final int count;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   private StatusColorTier(int count2) {
      this.count = count2;
   }

   public final int getCount() {
      return this.count;
   }
}
