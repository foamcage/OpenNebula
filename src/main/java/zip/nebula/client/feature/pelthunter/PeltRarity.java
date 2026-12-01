package zip.nebula.client.feature.pelthunter;

import java.awt.Color;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

public enum PeltRarity {
   TRACKABLE(100, Color.WHITE, "\u00a7f"),
   UNTRACKABLE(500, new Color(85, 255, 85), "\u00a7a"),
   UNDETECTED(1000, new Color(85, 85, 255), "\u00a79"),
   ENDANGERED(5000, new Color(170, 0, 170), "\u00a75"),
   ELUSIVE(10000, new Color(255, 170, 0), "\u00a76");

   public final int counter;
   public final Color color;
   public final String label;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());



   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final int getCounter() {
      return this.counter;
   }

   private PeltRarity(int counter2, Color color2, String label2) {
      this.counter = counter2;
      this.color = color2;
      this.label = label2;
   }

   static {
      if (resolvePeltRarity() != 0) {
      }
   }


   public static int resolvePeltRarity() {
      return 0;
   }

   public final String getLabel() {
      return this.label;
   }

   public final Color getColor() {
      return this.color;
   }
}
