package zip.nebula.client.skyblock.item;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum ItemIdentifierType {
   UUID("U", "UUID"),
   ID("I", "SkyBlock ID"),
   NAME("N", "Name");

   public final String label;
   public final String labelPrimary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }


   public final String getLabel() {
      return this.label;
   }

   private ItemIdentifierType(String label2, String labelPrimary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
   }
}
