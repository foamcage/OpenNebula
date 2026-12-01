package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.internal.DefaultConstructorMarker;

public interface HotmPerkAction {
   HotmPerkId getStatType();

   public static final class Unlock implements HotmPerkAction {
      public final HotmPerkId perk;
      public final int oldTokens;

      public Unlock(HotmPerkId perk2, int oldTokens2) {
         this.perk = perk2;
         this.oldTokens = oldTokens2;
      }

      @Override
      public HotmPerkId getStatType() {
         return this.perk;
      }

      public final int getOldTokens() {
         return this.oldTokens;
      }

      public final int getRemainingTokens() {
         return this.oldTokens - this.getStatType().getCountFallback() + (this.getStatType() == HotmPerkId.CORE_OF_THE_MOUNTAIN ? 1 : 0);
      }

      @Override
      public String toString() {
         return "Unlock(perk=" + this.perk + ", oldTokens=" + this.oldTokens + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.perk.hashCode();
         return idx * 31 + Integer.hashCode(this.oldTokens);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HotmPerkAction.Unlock)) {
            return false;
         } else {
            HotmPerkAction.Unlock unlock = (HotmPerkAction.Unlock)other;
            return !(this.perk != unlock.perk) && (this.oldTokens == unlock.oldTokens);
         }
      }
   }

   public static final class Upgrade implements HotmPerkAction {
      public final HotmPerkId perk;
      public final int oldLevel;
      public final int levelsToBuy;
      public final long cost;
      public final HotmPowderType powder;

      public Upgrade(HotmPerkId perk2, int oldLevel2, int levelsToBuy2, long cost2, HotmPowderType powder2) {
         this.perk = perk2;
         this.oldLevel = oldLevel2;
         this.levelsToBuy = levelsToBuy2;
         this.cost = cost2;
         this.powder = powder2;
      }

      public Upgrade(HotmPerkId hotmPerkId, int idx, int index, long longVal, HotmPowderType hotmPowderType, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 16) != 0) {
            HotmPowderType hotmPowderType2 = hotmPerkId.getHotmPowderType();
            if (hotmPowderType2 == null) {
               String str = "Required value was null.";
               throw new IllegalArgumentException(str.toString());
            }

            hotmPowderType = hotmPowderType2;
         }

         this(hotmPerkId, idx, index, longVal, hotmPowderType);
      }

      @Override
      public HotmPerkId getStatType() {
         return this.perk;
      }

      public final int getOldLevel() {
         return this.oldLevel;
      }

      public final int getLevelsToBuy() {
         return this.levelsToBuy;
      }

      public final long getCost() {
         return this.cost;
      }

      public final HotmPowderType getPowder() {
         return this.powder;
      }

      @Override
      public String toString() {
         HotmPowderType powder2 = this.powder;
         long cost2 = this.cost;
         int levelsToBuy2 = this.levelsToBuy;
         int oldLevel2 = this.oldLevel;
         HotmPerkId perk2 = this.perk;
         return "Upgrade(perk=" + perk2 + ", oldLevel=" + oldLevel2 + ", levelsToBuy=" + levelsToBuy2 + ", cost=" + cost2 + ", powder=" + powder2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.perk.hashCode();
         idx = idx * 31 + Integer.hashCode(this.oldLevel);
         idx = idx * 31 + Integer.hashCode(this.levelsToBuy);
         idx = idx * 31 + Long.hashCode(this.cost);
         return idx * 31 + this.powder.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HotmPerkAction.Upgrade)) {
            return false;
         } else {
            HotmPerkAction.Upgrade upgrade = (HotmPerkAction.Upgrade)other;
            if (this.perk != upgrade.perk) {
               return false;
            } else if (this.oldLevel != upgrade.oldLevel) {
               return false;
            } else if (this.levelsToBuy != upgrade.levelsToBuy) {
               return false;
            } else {
               return !(this.cost != upgrade.cost) && (this.powder == upgrade.powder);
            }
         }
      }
   }
}
