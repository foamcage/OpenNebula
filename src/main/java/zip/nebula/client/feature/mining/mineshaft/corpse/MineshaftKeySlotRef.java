package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;

public final class MineshaftKeySlotRef {
   public final StoragePageKey entry;
   public final FrozenCorpseTier lapis;
   public final int count;
   @JvmField
   public static final int secondaryCount = StoragePageKey.COMPOSE_STABILITY;

   public MineshaftKeySlotRef(StoragePageKey entry2, FrozenCorpseTier lapis2, int count2) {
      this.entry = entry2;
      this.lapis = lapis2;
      this.count = count2;
   }

   public final StoragePageKey getEntry() {
      return this.entry;
   }

   public final FrozenCorpseTier getLapis() {
      return this.lapis;
   }

   public final int getCount() {
      return this.count;
   }
}
