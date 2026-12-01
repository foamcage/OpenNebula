package zip.nebula.client.feature.inventoryqol.presets;

import java.util.Objects;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
public final class StoragePageSpot implements StorageOverlayEntry {
   public final StoragePageKey key;
   public final int index;

   public final StoragePageKey getKey() {
      return this.key;
   }

   public StoragePageSpot(StoragePageKey key2, int index2) {
      this.key = key2;
      this.index = index2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof StoragePageSpot)) {
         return false;
      } else {
         StoragePageSpot storagePageSpot = (StoragePageSpot)other;
         return (Objects.equals(this.key, storagePageSpot.key)) && (this.index == storagePageSpot.index);
      }
   }

   @Override
   public String toString() {
      return "PageSpot(key=" + this.key + ", index=" + this.index + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.key.hashCode();
      return idx * 31 + Integer.hashCode(this.index);
   }

   public final int getIndex() {
      return this.index;
   }
}
