package zip.nebula.client.skyblock.wardrobe;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;

public final class WardrobeSlot {
   public static final WardrobeSlot.Companion COMPANION;
   public final int slotNumber;
   public final WardrobeSlotStatus status;
   public final List armorItems;
   public static final int COMPOSE_STABILITY;

   public final List getArmorItems() {
      return this.armorItems;
   }


   public final int getSlotNumber() {
      return this.slotNumber;
   }


   public final boolean matchesContents(WardrobeSlot wardrobeSlot) {
      if (wardrobeSlot != null && wardrobeSlot.status == this.status) {
         Iterable indices = CollectionsKt.getIndices(this.armorItems);
         boolean flag;
         if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
            flag = true;
         } else {
            Iterator it = indices.iterator();

            flag = true;
            while (it.hasNext()) {

               int idx = ((IntIterator)it).nextInt();
               if (!ItemStack.matches((ItemStack)this.armorItems.get(idx), (ItemStack)wardrobeSlot.armorItems.get(idx))) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public final WardrobeSlotStatus getStatus() {
      return this.status;
   }

   public final boolean hasAnyArmor() {
      Iterable armorItems2 = this.armorItems;
      boolean flag;
      if (armorItems2 instanceof Collection && ((Collection)armorItems2).isEmpty()) {
         flag = false;
      } else {
         for (Object item : armorItems2) {
            ItemStack stack = (ItemStack)item;
            if (!stack.isEmpty()) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }

   public WardrobeSlot(int slotNumber2, WardrobeSlotStatus status2, List armorItems2) {
      this.slotNumber = slotNumber2;
      this.status = status2;
      this.armorItems = armorItems2;
   }

   static {

      COMPANION = new WardrobeSlot.Companion(null);
      COMPOSE_STABILITY = 8;
   }

   public final int getPage() {
      return COMPANION.pageForSlot(this.slotNumber);
   }

   public final WardrobeSlot withStatus(WardrobeSlotStatus wardrobeSlotStatus) {
      return new WardrobeSlot(this.slotNumber, wardrobeSlotStatus, this.armorItems);
   }

   public static final class Companion {
      public final int pageForSlot(int idx) {
         return (idx - 1) / 9 + 1;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
