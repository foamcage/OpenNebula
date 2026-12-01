package zip.nebula.client.feature.miningqol.core;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;

public enum FrozenCorpseTier {
   LAPIS("Lapis", "LAPIS_ARMOR"),
   UMBER("Umber", "ARMOR_OF_YOG"),
   TUNGSTEN("Tungsten", "MINERAL_"),
   VANGUARD("Vanguard", "VANGUARD_");

   public static final FrozenCorpseTier.CompanionHandler Companion = new FrozenCorpseTier.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }


   private FrozenCorpseTier(String label2, String labelPrimary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
   }

   public final String getLabel() {
      return this.label;
   }

   public static final class CompanionHandler {
      public final FrozenCorpseTier computeFrozenCorpseTier(String str) {
         Iterable entries = FrozenCorpseTier.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier)item;
               if (!StringsKt.equals(frozenCorpseTier.getLabel(), str, true)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (FrozenCorpseTier)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }

      public final FrozenCorpseTier computeFrozenCorpseTierPrimary(String str) {
         Iterable entries = FrozenCorpseTier.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               FrozenCorpseTier frozenCorpseTier = (FrozenCorpseTier)item;
               if (!str.startsWith(frozenCorpseTier.getLabelPrimary())) {
                  continue;
               }

               obj = item;
               break;
            }

         return (FrozenCorpseTier)obj;
      }
   }
}
