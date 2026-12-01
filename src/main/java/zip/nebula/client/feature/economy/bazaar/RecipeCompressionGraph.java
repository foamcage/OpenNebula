package zip.nebula.client.feature.economy.bazaar;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
public final class RecipeCompressionGraph {
   public final Map productToIngredient;
   public final Map ingredientToProducts;
   public final HashMap familyCache;
   public final int recipeCount;

   public static final String getDirectIngredient(RecipeCompressionGraph recipeCompressionGraph, String str) {
      Pair pair = (Pair)recipeCompressionGraph.productToIngredient.get(str);
      return pair != null ? (String)pair.getFirst() : null;
   }

   public final List collectFamilyMembers(String str) {
      List list = new ArrayList();
      ArrayDeque arrayDeque = new ArrayDeque(CollectionsKt.listOf(str));
      String[] strs = new String[]{str};
      HashSet set = SetsKt.hashSetOf(strs);

      while (!arrayDeque.isEmpty()) {
         String text = (String)arrayDeque.removeFirst();
         list.add(text);
         List list2 = (List)this.ingredientToProducts.get(text);
         if (list2 == null) {
            list2 = CollectionsKt.emptyList();
         }

         Iterable iterable = list2;
         Collection list3 = new ArrayList();

         for (Object item : iterable) {
            String text2 = (String)item;
            if (set.add(text2)) {
               list3.add(item);
            }
         }

         iterable = (List)list3;

         for (Object item2 : iterable) {
            String text3 = (String)item2;
            arrayDeque.addLast(text3);
         }
      }

      return list;
   }

   public final double evaluateUnitPrice(String str2, PriceBasisMode priceBasisMode, Function1 callback) {
      List list = this.collectFamilyMembers(this.resolveFamily(str2).getRoot());

      Double value = switch (priceBasisMode) {
         case ITEM -> computeNormalizedPrice(callback, this, str2);
         case BEST_TIER -> {
            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               String text = (String)item;
               Double value2 = computeNormalizedPrice(callback, this, text);
               if (value2 != null) {
                  Double value3 = value2;
                  list2.add(value3);
               }
            }

            yield CollectionsKt.maxOrNull((Iterable<Double>)((List)list2));
         }
         case TOP_TIER -> {
            Iterable iterable2 = list;
            Collection list3 = new ArrayList();

            for (Object item2 : iterable2) {
               String text2 = (String)item2;
               Collection collection = (Collection)this.ingredientToProducts.get(text2);
               if (collection == null || collection.isEmpty()) {
                  list3.add(item2);
               }
            }

            iterable2 = (List)list3;
            list3 = new ArrayList();

            for (Object item3 : iterable2) {
               String text3 = (String)item3;
               Iterator it = SequencesKt.take(SequencesKt.generateSequence(text3, ((kotlin.jvm.functions.Function1) str -> RecipeCompressionGraph.getDirectIngredient(this, (java.lang.String) str))), 16).iterator();

               Double value4;
               value4 = null;
               while (it.hasNext()) {

                  String text4 = (String)it.next();
                  Double value5 = computeNormalizedPrice(callback, this, text4);
                  if (value5 != null) {
                     value4 = value5;
                     break;
                  }
               }

               if (value4 != null) {
                  Double value6 = value4;
                  list3.add(value6);
               }
            }

            yield CollectionsKt.maxOrNull((Iterable<Double>)((List)list3));
         }
         default -> throw new NoWhenBranchMatchedException();
      };
      return value != null ? value : 0.0;
   }

   public final int getRecipeCount() {
      return this.recipeCount;
   }

   public RecipeCompressionGraph(List list) {
      Iterable iterable = list;
      int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
      Map map = new LinkedHashMap(idx);

      for (Object item : iterable) {
         CompressionRecipe compressionRecipe = (CompressionRecipe)item;
         Pair pair = TuplesKt.to(compressionRecipe.getProduct(), TuplesKt.to(compressionRecipe.getIngredient(), (long)compressionRecipe.getAmount()));
         map.put(pair.getFirst(), pair.getSecond());
      }

      this.productToIngredient = map;
      iterable = list;
      Map map2 = new LinkedHashMap();

      for (Object item2 : iterable) {
         CompressionRecipe compressionRecipe2 = (CompressionRecipe)item2;
         String ingredient = compressionRecipe2.getIngredient();
         Object obj = map2.get(ingredient);
         Object item3;
         if (obj == null) {
            List list2 = new ArrayList();
            map2.put(ingredient, list2);
            item3 = list2;
         } else {
            item3 = obj;
         }

         List list3 = (List)item3;
         CompressionRecipe compressionRecipe3 = (CompressionRecipe)item2;
         list3.add(compressionRecipe3.getProduct());
      }

      this.ingredientToProducts = map2;
      this.familyCache = new HashMap();
      this.recipeCount = this.productToIngredient.size();
   }

   public final RecipeCompressionGraph.Family resolveFamily(String str) {
      Map familyCache2 = this.familyCache;
      Object obj = familyCache2.get(str);
      Object item;
      if (obj == null) {
         String text = str;
         long val = 1L;
         String[] strs = new String[]{str};
         HashSet set = SetsKt.hashSetOf(strs);

         while (true) {
            item = (Pair)this.productToIngredient.get(text);
            if (item == null) {
               break;
            }

            Pair pair = (Pair)item;
            String text2 = (String)pair.component1();
            long val2 = ((Number)pair.component2()).longValue();
            if (!set.add(text2)) {
               break;
            }

            text = text2;
            val *= val2;
         }

         RecipeCompressionGraph.Family family = new RecipeCompressionGraph.Family(text, val);
         familyCache2.put(str, family);
         item = family;
      } else {
         item = obj;
      }

      return (RecipeCompressionGraph.Family)item;
   }

   private static final Double computeNormalizedPrice(Function1 callback, RecipeCompressionGraph recipeCompressionGraph, String str) {
      Double value = (Double)callback.invoke(str);
      if (value != null) {
         double value2 = value.doubleValue();
         value = value2 / (double)recipeCompressionGraph.resolveFamily(str).getFactor();
      } else {
         value = null;
      }

      return value;
   }


   public static final class Family {
      public final String root;
      public final long factor;

      public Family(String root2, long factor2) {
         this.root = root2;
         this.factor = factor2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RecipeCompressionGraph.Family)) {
            return false;
         } else {
            RecipeCompressionGraph.Family family = (RecipeCompressionGraph.Family)other;
            return (Objects.equals(this.root, family.root)) && (this.factor == family.factor);
         }
      }

      @Override
      public String toString() {
         long factor2 = this.factor;
         String root2 = this.root;
         return "Family(root=" + root2 + ", factor=" + factor2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.root.hashCode();
         return idx * 31 + Long.hashCode(this.factor);
      }

      public final long getFactor() {
         return this.factor;
      }

      public final String getRoot() {
         return this.root;
      }
   }

   
}
