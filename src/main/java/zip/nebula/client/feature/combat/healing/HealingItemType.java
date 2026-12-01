package zip.nebula.client.feature.combat.healing;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
public enum HealingItemType {
   ZOMBIE_SWORD(320, 0, 25),
   ORNATE_ZOMBIE_SWORD(420, 0, 25),
   FLORID_ZOMBIE_SWORD(500, 0, 25),
   GLOOMLOCK_GRIMOIRE(1000, 0, 45),
   WAND_OF_HEALING(60, 5, 25),
   WAND_OF_MENDING(80, 5, 25),
   WAND_OF_RESTORATION(100, 6, 25),
   WAND_OF_ATONEMENT(120, 6, 25);

   public static final HealingItemType.CompanionHandler Companion = new HealingItemType.CompanionHandler(null);
   public final int count;
   public final int countPrimary;
   public final int countSecondary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private HealingItemType(int count2, int countPrimary2, int countSecondary2) {
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.countSecondary = countSecondary2;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final int getCountSecondary() {
      return this.countSecondary;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final HealingItemType computeHealingItemType(String str) {
         Iterable entries = HealingItemType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               HealingItemType healingItemType = (HealingItemType)item;
               if (!Objects.equals(healingItemType.name(), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (HealingItemType)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
