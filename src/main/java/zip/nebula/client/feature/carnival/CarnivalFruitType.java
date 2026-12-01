package zip.nebula.client.feature.carnival;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;

public enum CarnivalFruitType {
   BOMB("Bomb", 0, 10, "1e29791f", false),
   RUM("Rum", 0, 5, "bba57aaa", false),
   MANGO("Mango", 300, 10, "68ad4998", false, 16, null),
   APPLE("Apple", 100, 8, "d6776c9b", false, 16, null),
   WATERMELON("Watermelon", 100, 4, "51769a48", false, 16, null),
   POMEGRANATE("Pomegranate", 200, 4, "3eedb7d2", false, 16, null),
   COCONUT("Coconut", 200, 3, "0502c085", false, 16, null),
   CHERRY("Cherry", 200, 2, "8490889d", false, 16, null),
   DURIAN("Durian", 800, 2, "c6b3066c", false, 16, null),
   DRAGONFRUIT("Dragonfruit", 1200, 1, "ea29f49d", false, 16, null);

   public static final CarnivalFruitType.CompanionHandler Companion = new CarnivalFruitType.CompanionHandler(null);
   public final String label;
   public final int count;
   public final int countPrimary;
   public final String labelPrimary;
   public final boolean enabled;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CarnivalFruitType(String label2, int count2, int countPrimary2, String labelPrimary2, boolean enabled2) {
      this.label = label2;
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.labelPrimary = labelPrimary2;
      this.enabled = enabled2;
   }

   CarnivalFruitType(String str, int idx, int index, String str2, boolean flag, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 16) != 0) {
         flag = true;
      }

      this(str, idx, index, str2, flag);
   }

   public final String getLabel() {
      return this.label;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   static {
   }



   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final CarnivalFruitType computeCarnivalFruitType(String str) {
         Iterable entries = CarnivalFruitType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CarnivalFruitType carnivalFruitType = (CarnivalFruitType)item;
               if (!StringsKt.equals(carnivalFruitType.getLabel(), str, true)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CarnivalFruitType)obj;
      }

      public final CarnivalFruitType computeCarnivalFruitTypePrimary(String str) {
         Iterable entries = CarnivalFruitType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CarnivalFruitType carnivalFruitType = (CarnivalFruitType)item;
               if (!str.startsWith(carnivalFruitType.getLabelPrimary())) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CarnivalFruitType)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
