package zip.nebula.client.feature.combat.core;

import zip.nebula.client.api.PriorityOrdered;

public final class HotbarShield implements PriorityOrdered {
   public final int slot;
   public final int manaCost;

   public final int getManaCost() {
      return this.manaCost;
   }

   public HotbarShield(int slot2, int manaCost2) {
      this.slot = slot2;
      this.manaCost = manaCost2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotbarShield)) {
         return false;
      } else {
         HotbarShield hotbarShield = (HotbarShield)other;
         return !(this.slot != hotbarShield.slot) && (this.manaCost == hotbarShield.manaCost);
      }
   }

   @Override
   public String toString() {
      return "HotbarShield(slot=" + this.slot + ", manaCost=" + this.manaCost + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.slot);
      return idx * 31 + Integer.hashCode(this.manaCost);
   }

   @Override
   public int getPriority() {
      return this.slot;
   }
}
