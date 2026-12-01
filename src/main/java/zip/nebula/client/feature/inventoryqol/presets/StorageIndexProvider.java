package zip.nebula.client.feature.inventoryqol.presets;

import androidx.compose.runtime.internal.StabilityInferred;

public final class StorageIndexProvider implements NamedStorageEntry {
   public static final StorageIndexProvider INSTANCE = new StorageIndexProvider();
   public static final String STORAGE = "storage";

   @Override
   public String getDisplayTitle() {
      return STORAGE;
   }

   @Override
   public String toString() {
      return "StorageIndex";
   }

   @Override
   public int hashCode() {
      return -1346701915;
   }

   @Override
   public boolean equals(Object other) {
      return (this == other) || (other instanceof StorageIndexProvider);
   }
}
