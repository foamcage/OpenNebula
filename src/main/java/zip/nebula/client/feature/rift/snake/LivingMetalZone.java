package zip.nebula.client.feature.rift.snake;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum LivingMetalZone {
   CAVE("Living Cave"),
   STILLNESS("Living Stillness");

   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private LivingMetalZone(String label2) {
      this.label = label2;
   }

   public final String getLabel() {
      return this.label;
   }

   public final LivingMetalZone getLivingMetalZone() {
      return this == CAVE ? STILLNESS : CAVE;
   }

}
