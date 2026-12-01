package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;

public final class MineshaftStopPlan {
   public final List items;
   public final List secondaryItems;
   public final List altItems;
   public final double amount;

   public MineshaftStopPlan(List items2, List secondaryItems2, List altItems2) {
      this.items = items2;
      this.secondaryItems = secondaryItems2;
      this.altItems = altItems2;
      Iterable secondaryItems3 = this.secondaryItems;
      Collection list = new ArrayList();

      for (Object item : secondaryItems3) {
         double value = ((Number)item).doubleValue();
         if (value < 1.0E9) {
            list.add(item);
         }
      }

      this.amount = CollectionsKt.sumOfDouble((List)list);
   }

   public final List getItems() {
      return this.items;
   }

   public final List getSecondaryItems() {
      return this.secondaryItems;
   }

   public final List getAltItems() {
      return this.altItems;
   }

   public final double getAmount() {
      return this.amount;
   }
}
