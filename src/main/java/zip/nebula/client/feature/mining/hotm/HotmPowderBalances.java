package zip.nebula.client.feature.mining.hotm;

import kotlin.NoWhenBranchMatchedException;
import kotlin.ranges.RangesKt;

public final class HotmPowderBalances {
   public final long mithril;
   public final long gemstone;
   public final long glacite;

   public final HotmPowderBalances copy(long longVal, long longVal2, long longVal3) {
      return new HotmPowderBalances(longVal, longVal2, longVal3);
   }

   public HotmPowderBalances(long mithril2, long gemstone2, long glacite2) {
      this.mithril = mithril2;
      this.gemstone = gemstone2;
      this.glacite = glacite2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmPowderBalances)) {
         return false;
      } else {
         HotmPowderBalances hotmPowderBalances = (HotmPowderBalances)other;
         if (this.mithril != hotmPowderBalances.mithril) {
            return false;
         } else {
            return !(this.gemstone != hotmPowderBalances.gemstone) && (this.glacite == hotmPowderBalances.glacite);
         }
      }
   }

   @Override
   public String toString() {
      long glacite2 = this.glacite;
      long gemstone2 = this.gemstone;
      long mithril2 = this.mithril;
      return "HotmPowderBalances(mithril=" + mithril2 + ", gemstone=" + gemstone2 + ", glacite=" + glacite2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Long.hashCode(this.mithril);
      idx = idx * 31 + Long.hashCode(this.gemstone);
      return idx * 31 + Long.hashCode(this.glacite);
   }

   public static HotmPowderBalances copyWithDefaults(HotmPowderBalances hotmPowderBalances, long longVal, long longVal2, long longVal3, int idx, Object obj) {
      if ((idx & 1) != 0) {
         longVal = hotmPowderBalances.mithril;
      }

      if ((idx & 2) != 0) {
         longVal2 = hotmPowderBalances.gemstone;
      }

      if ((idx & 4) != 0) {
         longVal3 = hotmPowderBalances.glacite;
      }

      return hotmPowderBalances.copy(longVal, longVal2, longVal3);
   }

   public final long computeTimestamp(HotmPowderType hotmPowderType) {
      return switch (hotmPowderType) {
         case MITHRIL -> this.mithril;
         case GEMSTONE -> this.gemstone;
         case GLACITE -> this.glacite;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final HotmPowderBalances computeHotmPowderBalances(HotmPowderType hotmPowderType, long longVal) {
      return switch (hotmPowderType) {
         case MITHRIL -> copyWithDefaults(this, RangesKt.coerceAtLeast(this.mithril - longVal, 0L), 0L, 0L, 6, null);
         case GEMSTONE -> copyWithDefaults(this, 0L, RangesKt.coerceAtLeast(this.gemstone - longVal, 0L), 0L, 5, null);
         case GLACITE -> copyWithDefaults(this, 0L, 0L, RangesKt.coerceAtLeast(this.glacite - longVal, 0L), 3, null);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   
}
