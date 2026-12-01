package zip.nebula.client.feature.farming.visitor;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum VisitorRarityTier {
   UNCOMMON,
   RARE,
   LEGENDARY,
   MYTHIC,
   SPECIAL;

   public static final VisitorRarityTier.CompanionHandler Companion = new VisitorRarityTier.CompanionHandler(null);
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final VisitorRarityTier computeVisitorRarityTier(Integer intVal) {
         if (intVal == null) {
            return null;
         } else {
            return switch (intVal) {
               case 5592575 -> VisitorRarityTier.RARE;
               case 5635925 -> VisitorRarityTier.UNCOMMON;
               case 16733525 -> VisitorRarityTier.SPECIAL;
               case 16733695 -> VisitorRarityTier.MYTHIC;
               case 16755200 -> VisitorRarityTier.LEGENDARY;
               default -> null;
            };
         }
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
