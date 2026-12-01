package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.Grouping;

public final class MineshaftStorageKeyPlan {
   public final List items;
   public final int count;
   public final int secondaryCount;
   public final boolean enabled;
   public final Map entries;

   public MineshaftStorageKeyPlan(List items2, int count2, int secondaryCount2, boolean enabled2) {
      super();
      this.items = items2;
      this.count = count2;
      this.secondaryCount = secondaryCount2;
      this.enabled = enabled2;
      Iterable items3 = this.items;
      Grouping entry = new MineshaftStorageKeyPlan.Entry(items3);
      Integer intVal = 0;
      Grouping grouping = entry;
      Map map = new LinkedHashMap();
      Iterator it = entry.sourceIterator();

      while (it.hasNext()) {
         Object obj = it.next();
         Object item = grouping.keyOf(obj);
         Object item2 = map.get(item);
         boolean flag = item2 == null && !map.containsKey(item);
         Object item3 = flag ? intVal : item2;
         MineshaftKeySlotRef mineshaftKeySlotRef = (MineshaftKeySlotRef)obj;
         int idx = ((Number)item3).intValue();
         Integer intVal2 = idx + mineshaftKeySlotRef.getCount();
         map.put(item, intVal2);
      }

      this.entries = map;
   }

   public final List getItems() {
      return this.items;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getSecondaryCount() {
      return this.secondaryCount;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final Map getEntries() {
      return this.entries;
   }

   public static final class Entry implements Grouping {
      public final Iterable items;

      public Entry(Iterable items2) {
         this.items = items2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.items.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         MineshaftKeySlotRef mineshaftKeySlotRef = (MineshaftKeySlotRef)obj;
         return mineshaftKeySlotRef.getLapis();
      }
   }
}
