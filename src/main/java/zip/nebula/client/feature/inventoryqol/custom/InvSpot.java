package zip.nebula.client.feature.inventoryqol.custom;

import androidx.compose.runtime.internal.StabilityInferred;

import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
public final class InvSpot implements StorageOverlayEntry {
   public final int slot;

   public InvSpot(int slot2) {
      this.slot = slot2;
   }

   public final int getSlot() {
      return this.slot;
   }

   @Override
   public String toString() {
      return "InvSpot(slot=" + this.slot + ")";
   }

   @Override
   public int hashCode() {
      return Integer.hashCode(this.slot);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof InvSpot)) {
         return false;
      } else {
         InvSpot invSpot = (InvSpot)other;
         return this.slot == invSpot.slot;
      }
   }
}
