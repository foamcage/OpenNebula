package zip.nebula.client.skyblock.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
public final class CraftingRecipe {
   public final String resultName;
   public final List grid;
   public static final int STABILITY_FLAGS = 8;

   public final Map getLookupMap() {
      Map map = new LinkedHashMap();

      for (CraftingIngredient craftingIngredient : ((Iterable<CraftingIngredient>)(CollectionsKt.filterNotNull(this.grid)))) {
         String str = craftingIngredient.component22();
         int count = craftingIngredient.getCount();
         Integer intVal = (Integer)map.get(str);
         Integer intVal2 = (intVal != null ? intVal : 0) + count;
         map.put(str, intVal2);
      }

      return map;
   }

   public final String getResultName() {
      return this.resultName;
   }

   public final Map getLookupMapPrimary() {
      Iterable iterable = CollectionsKt.withIndex(this.grid);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         IndexedValue indexed = (IndexedValue)item;
         if (indexed.getValue() != null) {
            list.add(item);
         }
      }

      iterable = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         IndexedValue indexed2 = (IndexedValue)item2;
         list.add(new IndexedValue(indexed2.getIndex(), indexed2.getValue()));
      }

      iterable = (List)list;
      Map map = new LinkedHashMap();

      for (Object item3 : iterable) {
         IndexedValue indexed3 = (IndexedValue)item3;
         String itemName = ((CraftingIngredient)indexed3.getValue()).getItemName();
         Object obj = map.get(itemName);
         Object item4;
         if (obj == null) {
            List list2 = new ArrayList();
            map.put(itemName, list2);
            item4 = list2;
         } else {
            item4 = obj;
         }

         List list3 = (List)item4;
         list3.add(item3);
      }

      return map;
   }

   public CraftingRecipe(String resultName2, List grid2) {
      this.resultName = resultName2;
      this.grid = grid2;
      if (this.grid.size() != 9) {
         String str = "Recipe grid must have exactly 9 slots";
         throw new IllegalArgumentException(str.toString());
      }
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CraftingRecipe)) {
         return false;
      } else {
         CraftingRecipe craftingRecipe = (CraftingRecipe)other;
         return (Objects.equals(this.resultName, craftingRecipe.resultName)) && (Objects.equals(this.grid, craftingRecipe.grid));
      }
   }

   @Override
   public String toString() {
      return "CraftingRecipe(resultName=" + this.resultName + ", grid=" + this.grid + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.resultName.hashCode();
      return idx * 31 + this.grid.hashCode();
   }
}
