package zip.nebula.client.feature.mining.mineshaft.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum MineshaftBuffItemType {
   POTATO("Potato"),
   POTION("Potion");

   public final String text;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private MineshaftBuffItemType(String text2) {
      this.text = text2;
   }

   public final String getText() {
      return this.text;
   }

}
