package zip.nebula.client.feature.mining.hotm;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum HotmSummaryCategory {
   UNLOCKS("Unlocks", null, 2, null),
   MITHRIL("Mithril", HotmPowderType.MITHRIL),
   GEMSTONE("Gemstone", HotmPowderType.GEMSTONE),
   GLACITE("Glacite", HotmPowderType.GLACITE);

   public final String label;
   public final HotmPowderType hotmPowderType;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final HotmPowderType getHotmPowderType() {
      return this.hotmPowderType;
   }

   HotmSummaryCategory(String str, HotmPowderType hotmPowderType2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         hotmPowderType2 = null;
      }

      this(str, hotmPowderType2);
   }

   private HotmSummaryCategory(String label2, HotmPowderType hotmPowderType2) {
      this.label = label2;
      this.hotmPowderType = hotmPowderType2;
   }

   public final String getLabel() {
      return this.label;
   }
}
