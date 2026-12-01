package zip.nebula.client.feature.miningqol.forge;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum ForgeCategory {
   REFINING("Refining", 11),
   FORGING("Forging", 13),
   TOOLS("Tools", 15),
   GEAR("Gear", 20),
   REFORGE_STONES("Reforge Stones", 22),
   DRILL_PARTS("Drill Parts", 24),
   PERFECT_GEMSTONES("Perfect Gemstones", 29),
   PETS("Pets", 31),
   OTHER("Other", 33);

   public final String label;
   public final int counter;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public final String getLabel() {
      return this.label;
   }

   public final int getCounter() {
      return this.counter;
   }

   private ForgeCategory(String label2, int counter2) {
      this.label = label2;
      this.counter = counter2;
   }
}
