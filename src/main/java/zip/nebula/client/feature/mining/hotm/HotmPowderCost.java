package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.internal.StabilityInferred;

public final class HotmPowderCost {
   public final HotmPowderType powder;
   public final long amount;

   public HotmPowderCost(HotmPowderType powder2, long amount2) {
      this.powder = powder2;
      this.amount = amount2;
   }

   public final HotmPowderType getPowder() {
      return this.powder;
   }

   public final long getAmount() {
      return this.amount;
   }

   @Override
   public String toString() {
      long amount2 = this.amount;
      HotmPowderType powder2 = this.powder;
      return "HotmPowderCost(powder=" + powder2 + ", amount=" + amount2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.powder.hashCode();
      return idx * 31 + Long.hashCode(this.amount);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmPowderCost)) {
         return false;
      } else {
         HotmPowderCost hotmPowderCost = (HotmPowderCost)other;
         return !(this.powder != hotmPowderCost.powder) && (this.amount == hotmPowderCost.amount);
      }
   }
}
