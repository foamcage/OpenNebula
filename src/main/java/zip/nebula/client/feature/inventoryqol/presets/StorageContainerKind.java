package zip.nebula.client.feature.inventoryqol.presets;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum StorageContainerKind {
   ENDER_CHEST("Ender Chest", "enderchest", "ec"),
   BACKPACK("Backpack", "backpack", "bp");

   public final String label;
   public final String labelPrimary;
   public final String labelSecondary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getLabel() {
      return this.label;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }


   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   private StorageContainerKind(String label2, String labelPrimary2, String labelSecondary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.labelSecondary = labelSecondary2;
   }

   public final String getLabelSecondary() {
      return this.labelSecondary;
   }
}
