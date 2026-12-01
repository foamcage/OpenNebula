package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;

public final class MineshaftKeyInventorySnapshot {
   public final Map entries;
   public final Set secondaryEntries;
   public final Map altEntries;
   public final String text;
   public final Map fallbackEntries;

   public MineshaftKeyInventorySnapshot(Map entries2, Set secondaryEntries2, Map altEntries2, String text2) {
      super();
      this.entries = entries2;
      this.secondaryEntries = secondaryEntries2;
      this.altEntries = altEntries2;
      this.text = text2;
      Map altEntries3 = this.altEntries;
      LinkedHashMap map = new LinkedHashMap();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(altEntries3.entrySet()))) {
         FrozenCorpseTier key = (FrozenCorpseTier)entry.getKey();
         if (this.secondaryEntries.contains(key)) {
            map.put(entry.getKey(), entry.getValue());
         }
      }

      Iterable entries3 = map.entrySet();
      Map map2 = new LinkedHashMap();

      for (Object item : entries3) {
         Entry entry2 = (Entry)item;
         Integer intVal = ((Number)entry2.getValue()).intValue();
         Object obj = map2.get(intVal);
         Object item3;
         if (obj == null) {
            List list = new ArrayList();
            map2.put(intVal, list);
            item3 = list;
         } else {
            item3 = obj;
         }

         List list2 = (List)item3;
         Entry entry3 = (Entry)item;
         list2.add((FrozenCorpseTier)entry3.getKey());
      }

      Map map3 = new LinkedHashMap(MapsKt.mapCapacity(map2.size()));
      Iterable entries4 = map2.entrySet();
      Map map4 = map3;

      for (Object item2 : entries4) {
         Entry entry4 = (Entry)item2;
         Object key2 = entry4.getKey();
         Entry entry5 = (Entry)item2;
         Object item4 = key2;
         Set set = CollectionsKt.toSet((Iterable)entry5.getValue());
         map4.put(item4, set);
      }

      this.fallbackEntries = map4;
   }

   public final Map getEntries() {
      return this.entries;
   }

   public final Set getSecondaryEntries() {
      return this.secondaryEntries;
   }

   public final String getText() {
      return this.text;
   }

   public final Map getFallbackEntries() {
      return this.fallbackEntries;
   }
}
