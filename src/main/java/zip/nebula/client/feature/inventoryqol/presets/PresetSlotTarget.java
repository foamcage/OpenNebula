package zip.nebula.client.feature.inventoryqol.presets;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
public final class PresetSlotTarget {
   public final ItemStackKey itemKey;
   public final int desiredCount;

   public PresetSlotTarget(ItemStackKey itemKey2, int desiredCount2) {
      this.itemKey = itemKey2;
      this.desiredCount = desiredCount2;
   }

   public final ItemStackKey getItemKey() {
      return this.itemKey;
   }

   public final int getDesiredCount() {
      return this.desiredCount;
   }
}
