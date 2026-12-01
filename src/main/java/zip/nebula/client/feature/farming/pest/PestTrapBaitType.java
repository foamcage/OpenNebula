package zip.nebula.client.feature.farming.pest;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import zip.nebula.client.core.NebulaRuntime;

public enum PestTrapBaitType {
   COMPOST("COMPOST"),
   PLANT_MATTER("PLANT_MATTER"),
   DUNG("DUNG"),
   HONEY_JAR("HONEY_JAR"),
   TASTY_CHEESE("CHEESE_FUEL"),
   JELLY("JELLY");

   public final String label;
   public final String labelPrimary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final String getLabel() {
      return this.label;
   }

   private PestTrapBaitType(String label2) {
      this.label = label2;
      this.labelPrimary = NebulaRuntime.resolveTextAlt(this.name());
   }


   public static EnumEntries getEntries() {
      return ENTRIES;
   }
}
