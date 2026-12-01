package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
public final class NucleusRunSettings {
   public final int bowSlot;
   public final int balLoadout;
   public final int mainLoadout;
   public final int placingLoadout;
   public final Double maxSupplyPrice;
   public final int supplyAmount;
   public final boolean huntTools;
   public final boolean witherCloak;
   public final ArrowQuiverRefillTask.Settings arrows;
   public final boolean templeSkip;
   @JvmField
   public static final int count = ArrowQuiverRefillTask.Settings.COUNT;

   public NucleusRunSettings(int bowSlot2, int balLoadout2, int mainLoadout2, int placingLoadout2, Double maxSupplyPrice2, int supplyAmount2, boolean huntTools2, boolean witherCloak2, ArrowQuiverRefillTask.Settings arrows2, boolean templeSkip2) {
      this.bowSlot = bowSlot2;
      this.balLoadout = balLoadout2;
      this.mainLoadout = mainLoadout2;
      this.placingLoadout = placingLoadout2;
      this.maxSupplyPrice = maxSupplyPrice2;
      this.supplyAmount = supplyAmount2;
      this.huntTools = huntTools2;
      this.witherCloak = witherCloak2;
      this.arrows = arrows2;
      this.templeSkip = templeSkip2;
   }

   public final int getBowSlot() {
      return this.bowSlot;
   }

   public final int getBalLoadout() {
      return this.balLoadout;
   }

   public final int getMainLoadout() {
      return this.mainLoadout;
   }

   public final int getPlacingLoadout() {
      return this.placingLoadout;
   }

   public final Double getMaxSupplyPrice() {
      return this.maxSupplyPrice;
   }

   public final int getSupplyAmount() {
      return this.supplyAmount;
   }

   public final boolean isHuntTools() {
      return this.huntTools;
   }

   public final boolean isWitherCloak() {
      return this.witherCloak;
   }

   public final ArrowQuiverRefillTask.Settings getArrows() {
      return this.arrows;
   }

   public final boolean isTempleSkip() {
      return this.templeSkip;
   }

   @Override
   public String toString() {
      boolean templeSkip2 = this.templeSkip;
      ArrowQuiverRefillTask.Settings arrows2 = this.arrows;
      boolean witherCloak2 = this.witherCloak;
      boolean huntTools2 = this.huntTools;
      int supplyAmount2 = this.supplyAmount;
      Double maxSupplyPrice2 = this.maxSupplyPrice;
      int placingLoadout2 = this.placingLoadout;
      int mainLoadout2 = this.mainLoadout;
      int balLoadout2 = this.balLoadout;
      int bowSlot2 = this.bowSlot;
      return "RunSettings(bowSlot="
         + bowSlot2
         + ", balLoadout="
         + balLoadout2
         + ", mainLoadout="
         + mainLoadout2
         + ", placingLoadout="
         + placingLoadout2
         + ", maxSupplyPrice="
         + maxSupplyPrice2
         + ", supplyAmount="
         + supplyAmount2
         + ", huntTools="
         + huntTools2
         + ", witherCloak="
         + witherCloak2
         + ", arrows="
         + arrows2
         + ", templeSkip="
         + templeSkip2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.bowSlot);
      idx = idx * 31 + Integer.hashCode(this.balLoadout);
      idx = idx * 31 + Integer.hashCode(this.mainLoadout);
      idx = idx * 31 + Integer.hashCode(this.placingLoadout);
      idx = idx * 31 + (this.maxSupplyPrice == null ? 0 : this.maxSupplyPrice.hashCode());
      idx = idx * 31 + Integer.hashCode(this.supplyAmount);
      idx = idx * 31 + Boolean.hashCode(this.huntTools);
      idx = idx * 31 + Boolean.hashCode(this.witherCloak);
      idx = idx * 31 + (this.arrows == null ? 0 : this.arrows.hashCode());
      return idx * 31 + Boolean.hashCode(this.templeSkip);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof NucleusRunSettings)) {
         return false;
      } else {
         NucleusRunSettings nucleusRunSettings = (NucleusRunSettings)other;
         if (this.bowSlot != nucleusRunSettings.bowSlot) {
            return false;
         } else if (this.balLoadout != nucleusRunSettings.balLoadout) {
            return false;
         } else if (this.mainLoadout != nucleusRunSettings.mainLoadout) {
            return false;
         } else if (this.placingLoadout != nucleusRunSettings.placingLoadout) {
            return false;
         } else if (!Intrinsics.areEqual(this.maxSupplyPrice, nucleusRunSettings.maxSupplyPrice)) {
            return false;
         } else if (this.supplyAmount != nucleusRunSettings.supplyAmount) {
            return false;
         } else if (this.huntTools != nucleusRunSettings.huntTools) {
            return false;
         } else if (this.witherCloak != nucleusRunSettings.witherCloak) {
            return false;
         } else {
            return (Objects.equals(this.arrows, nucleusRunSettings.arrows)) && (this.templeSkip == nucleusRunSettings.templeSkip);
         }
      }
   }
}
