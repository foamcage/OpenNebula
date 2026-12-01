package zip.nebula.client.feature.mining.mineshaft.core;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
public enum MineshaftCrystalType {
   JASPER("JASP", "Jasper", true),
   RUBY("RUBY", "Ruby", true),
   AMBER("AMBE", "Amber", true),
   AMETHYST("AMET", "Amethyst", true),
   JADE("JADE", "Jade", true),
   SAPPHIRE("SAPP", "Sapphire", true),
   TOPAZ("TOPA", "Topaz", true),
   OPAL("OPAL", "Opal", true),
   ONYX("ONYX", "Onyx", true),
   AQUAMARINE("AQUA", "Aquamarine", true),
   CITRINE("CITR", "Citrine", true),
   PERIDOT("PERI", "Peridot", true),
   TITANIUM("TITA", "Titanium", false, 4, null),
   UMBER("UMBE", "Umber", false, 4, null),
   TUNGSTEN("TUNG", "Tungsten", false, 4, null),
   VANGUARD("FAIR", "Vanguard", false, 4, null),
   LITTLEFOOT("LITT", "Littlefoot's Den", false, 4, null);

   public static final MineshaftCrystalType.CompanionHandler Companion = new MineshaftCrystalType.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public final String labelSecondary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   private MineshaftCrystalType(String label2, String labelPrimary2, boolean flag) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      String labelPrimary3 = this.labelPrimary;
      this.labelSecondary = flag ? labelPrimary3 : null;
   }

   MineshaftCrystalType(String str, String str2, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      this(str, str2, flag);
   }


   public final String getLabel() {
      return this.label;
   }

   public final String getLabelSecondary() {
      return this.labelSecondary;
   }

   public static final class CompanionHandler {
      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }

      public final MineshaftCrystalType computeMineshaftCrystalType(String str) {
         Iterable entries = MineshaftCrystalType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               MineshaftCrystalType mineshaftCrystalType = (MineshaftCrystalType)item;
               if (!Objects.equals(mineshaftCrystalType.getLabel(), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (MineshaftCrystalType)obj;
      }
   }
}
