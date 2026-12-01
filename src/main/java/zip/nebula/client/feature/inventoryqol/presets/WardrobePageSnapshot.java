package zip.nebula.client.feature.inventoryqol.presets;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;

public final class WardrobePageSnapshot {
   public final int count;
   public final int countPrimary;
   public final List items;

   public WardrobePageSnapshot(int count2, int countPrimary2, List items2) {
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.items = items2;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final List getItems() {
      return this.items;
   }
}
