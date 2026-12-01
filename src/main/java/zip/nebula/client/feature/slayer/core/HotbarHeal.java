package zip.nebula.client.feature.slayer.core;

import zip.nebula.client.api.PriorityOrdered;
import zip.nebula.client.feature.combat.healing.HealingItemType;
import zip.nebula.client.feature.combat.healing.HealingPolicy;

public final class HotbarHeal implements PriorityOrdered {
   public final int slot;
   public final HealingItemType item;
   public final int cost;
   public final int total;
   public final boolean instant;
   public static final int STABLE_MASK = 0;

   public final int getCost() {
      return this.cost;
   }

   public final int getTotal() {
      return this.total;
   }

   public final HealingItemType getItem() {
      return this.item;
   }

   public HotbarHeal(int slot2, HealingItemType item2, int cost2, int total2) {
      this.slot = slot2;
      this.item = item2;
      this.cost = cost2;
      this.total = total2;
      this.instant = this.item.getCountPrimary() == 0;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotbarHeal)) {
         return false;
      } else {
         HotbarHeal hotbarHeal = (HotbarHeal)other;
         if (this.slot != hotbarHeal.slot) {
            return false;
         } else if (this.item != hotbarHeal.item) {
            return false;
         } else {
            return !(this.cost != hotbarHeal.cost) && (this.total == hotbarHeal.total);
         }
      }
   }

   @Override
   public String toString() {
      int total2 = this.total;
      int cost2 = this.cost;
      HealingItemType item2 = this.item;
      int slot2 = this.slot;
      return "HotbarHeal(slot=" + slot2 + ", item=" + item2 + ", cost=" + cost2 + ", total=" + total2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.slot);
      idx = idx * 31 + this.item.hashCode();
      idx = idx * 31 + Integer.hashCode(this.cost);
      return idx * 31 + Integer.hashCode(this.total);
   }

   public final boolean isInstant() {
      return this.instant;
   }

   @Override
   public int getPriority() {
      return this.slot;
   }
}
