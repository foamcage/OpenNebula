package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public final class HotmMenuNode {
   public final HotmPerkId perk;
   public final boolean unlocked;
   public final boolean unlockAvailable;
   public final int level;
   public final HotmPowderCost nextUpgrade;

   public HotmMenuNode(HotmPerkId perk2, boolean unlocked2, boolean unlockAvailable2, int level2, HotmPowderCost nextUpgrade2) {
      this.perk = perk2;
      this.unlocked = unlocked2;
      this.unlockAvailable = unlockAvailable2;
      this.level = level2;
      this.nextUpgrade = nextUpgrade2;
   }

   public final HotmPerkId getPerk() {
      return this.perk;
   }

   public final boolean isUnlocked() {
      return this.unlocked;
   }

   public final boolean isUnlockAvailable() {
      return this.unlockAvailable;
   }

   public final int getLevel() {
      return this.level;
   }

   public final HotmPowderCost getNextUpgrade() {
      return this.nextUpgrade;
   }

   @Override
   public String toString() {
      HotmPowderCost nextUpgrade2 = this.nextUpgrade;
      int level2 = this.level;
      boolean unlockAvailable2 = this.unlockAvailable;
      boolean unlocked2 = this.unlocked;
      HotmPerkId perk2 = this.perk;
      return "HotmMenuNode(perk=" + perk2 + ", unlocked=" + unlocked2 + ", unlockAvailable=" + unlockAvailable2 + ", level=" + level2 + ", nextUpgrade=" + nextUpgrade2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.perk.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.unlocked);
      idx = idx * 31 + Boolean.hashCode(this.unlockAvailable);
      idx = idx * 31 + Integer.hashCode(this.level);
      return idx * 31 + (this.nextUpgrade == null ? 0 : this.nextUpgrade.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmMenuNode)) {
         return false;
      } else {
         HotmMenuNode hotmMenuNode = (HotmMenuNode)other;
         if (this.perk != hotmMenuNode.perk) {
            return false;
         } else if (this.unlocked != hotmMenuNode.unlocked) {
            return false;
         } else if (this.unlockAvailable != hotmMenuNode.unlockAvailable) {
            return false;
         } else {
            return !(this.level != hotmMenuNode.level) && (Objects.equals(this.nextUpgrade, hotmMenuNode.nextUpgrade));
         }
      }
   }
}
