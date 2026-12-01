package zip.nebula.client.feature.inventoryqol.pets;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum PetSortMode {
   RARITY("Rarity"),
   LEVEL("Level"),
   NAME("A to Z"),
   SKILL("Skill");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getLabel() {
      return this.label;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   private PetSortMode(String label2) {
      this.label = label2;
   }
}
