package zip.nebula.client.feature.inventoryqol.presets.sort;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;


import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotTarget;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemCategoryClassifier;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
public final class StorageAutoSorter {
   public static final StorageAutoSorter INSTANCE = new StorageAutoSorter();

   public final PresetDiffPlan computeContext(StorageSortContext storageSortContext) {
      Iterable items = storageSortContext.getItems();
      Collection list = new ArrayList();

      for (Object item : items) {
         Pair pair = (Pair)item;
         if (!storageSortContext.getItemSet().contains(pair.getFirst())) {
            list.add(item);
         }
      }

      items = (List)list;
      list = new ArrayList();

      for (Object item2 : items) {
         Pair pair2 = (Pair)item2;
         StoragePageKey storagePageKey = (StoragePageKey)pair2.component1();
         List list2 = (List)pair2.component2();
         Iterable indices = CollectionsKt.getIndices(list2);
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));
         Iterator it = indices.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list3.add(new StoragePageSpot(storagePageKey, idx));
         }

         Iterable iterable = (List)list3;
         CollectionsKt.addAll(list, iterable);
      }

      List list4 = (List)list;
      return this.computeContext(storageSortContext, list4, true);
   }

   public final PresetDiffPlan resolveContextForPageKey(StoragePageKey storagePageKey, List list, boolean flag, List list2) {
      StorageSortContext storageSortContext = new StorageSortContext(
         CollectionsKt.listOf(TuplesKt.to(storagePageKey, list)),
         list2 != null ? MapsKt.mapOf(TuplesKt.to(storagePageKey, list2)) : MapsKt.emptyMap(),
         flag ? SetsKt.setOf(storagePageKey) : SetsKt.emptySet(),
         CollectionsKt.emptyList(),
         SetsKt.emptySet(),
         false
      );
      if (!flag) {
         return this.computeContext(storageSortContext);
      } else {
         Iterable indices = CollectionsKt.getIndices(list);
         Collection list3 = new ArrayList();

         for (Object item : indices) {
            int idx = ((Number)item).intValue();
            if ((list2 != null ? (PresetItemMatcher)CollectionsKt.getOrNull(list2, idx) : null) == null) {
               list3.add(item);
            }
         }

         indices = (List)list3;
         list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));

         for (Object item2 : indices) {
            int index = ((Number)item2).intValue();
            list3.add(new StoragePageSpot(storagePageKey, index));
         }

         List list4 = (List)list3;
         return this.computeContext(storageSortContext, list4, false);
      }
   }

   private PresetDiffPlan computeContext(StorageSortContext storageSortContext, List list, boolean flag) {
      HashMap map = new HashMap();
      HashMap map2 = new HashMap();
      ArrayList list2 = new ArrayList();

      for (Pair pair : ((Iterable<kotlin.Pair>)(storageSortContext.getItems()))) {
         StoragePageKey storagePageKey = (StoragePageKey)pair.component1();
         List list3 = (List)pair.component2();
         Iterator it = list3.iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            ItemStack stack = (ItemStack)it.next();
            StoragePageSpot storagePageSpot = new StoragePageSpot(storagePageKey, index);
            map2.put(storagePageSpot, stack);
            if (!stack.isEmpty() && !this.canHandleItemStack(stack)) {
               list2.add(new StorageAutoSorter.DataHolder(storagePageSpot, stack, ItemStackKey.COMPANION.of(stack)));
            }
         }
      }

      Iterator it2 = storageSortContext.getItemSetPrimary().iterator();

      while (it2.hasNext()) {
         int index2 = ((Number)it2.next()).intValue();
         ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(storageSortContext.getItemsPrimary(), index2);
         if (orNull != null) {
            ItemStack stack2 = orNull;
            if (!stack2.isEmpty() && !this.canHandleItemStack(stack2)) {
               list2.add(new StorageAutoSorter.DataHolder(new InvSpot(index2), stack2, ItemStackKey.COMPANION.of(stack2)));
            }
         }
      }

      Iterable iterable = list;
      Collection list4 = new ArrayList();

      for (Object item : iterable) {
         StoragePageSpot storagePageSpot2 = (StoragePageSpot)item;
         if (!INSTANCE.canHandleItemStack((ItemStack)map2.get(storagePageSpot2))) {
            list4.add(item);
         }
      }

      List list5 = (List)list4;
      LinkedHashMap map3 = new LinkedHashMap();

      for (StorageAutoSorter.DataHolder dataHolder : ((Iterable<StorageAutoSorter.DataHolder>)(list2))) {
         map3.merge(
            dataHolder.getContextPrimary(), Integer.valueOf(dataHolder.getItemStack().getCount()), ((java.util.function.BiFunction) (arg, obj) -> StorageAutoSorter.resolveIndexForFunction(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj))
         );
      }

      Iterable items = storageSortContext.getItems();
      Collection list6 = new ArrayList();

      for (Object item2 : items) {
         Pair pair2 = (Pair)item2;
         if (storageSortContext.getItemSet().contains(pair2.getFirst())) {
            list6.add(item2);
         }
      }

      items = (List)list6;
      list6 = new ArrayList();

      for (Object item3 : items) {
         Pair pair3 = (Pair)item3;
         StoragePageKey storagePageKey2 = (StoragePageKey)pair3.component1();
         List list7 = (List)pair3.component2();
         List list8 = (List)storageSortContext.getLookupMap().get(storagePageKey2);
         if (list8 == null) {
            list8 = CollectionsKt.emptyList();
         }

         Iterable iterable2 = list8;
         Collection list9 = new ArrayList();
         int index3 = 0;

         for (Object item4 : iterable2) {
            int index4 = index3++;
            if (index4 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            PresetItemMatcher presetItemMatcher = (PresetItemMatcher)item4;
            StorageAutoSorter.PageSpotHolder pageSpotHolder = presetItemMatcher != null && index4 < list7.size() && !INSTANCE.canHandleItemStack((ItemStack)list7.get(index4))
               ? new StorageAutoSorter.PageSpotHolder(new StoragePageSpot(storagePageKey2, index4), presetItemMatcher)
               : null;
            if (pageSpotHolder != null) {
               StorageAutoSorter.PageSpotHolder pageSpotHolder2 = pageSpotHolder;
               list9.add(pageSpotHolder2);
            }
         }

         Iterable iterable3 = (List)list9;
         CollectionsKt.addAll(list6, iterable3);
      }

      items = (List)list6;
      List list10 = CollectionsKt.sortedWith(items, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         StorageAutoSorter.PageSpotHolder cmpPageSpotHolder = (StorageAutoSorter.PageSpotHolder)_cmpA1;
         Comparable cmpComparable = cmpPageSpotHolder.getContext().getMatchMode().ordinal();
         cmpPageSpotHolder = (StorageAutoSorter.PageSpotHolder)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpPageSpotHolder.getContext().getMatchMode().ordinal());
      }));
      HashMap map4 = new HashMap();

      for (StorageAutoSorter.PageSpotHolder pageSpotHolder3 : ((Iterable<StorageAutoSorter.PageSpotHolder>)(list10))) {
         ItemStack stack3 = (ItemStack)map2.get(pageSpotHolder3.getPageSpot());
         if (stack3 != null) {
            ItemStack stack4 = stack3;
            if (pageSpotHolder3.getContext().matches(stack4)) {
               processOrderedMap(map3, map4, pageSpotHolder3, ItemStackKey.COMPANION.of(stack4));
            }
         }
      }

      HashSet set = new HashSet();

      for (StorageAutoSorter.PageSpotHolder pageSpotHolder4 : ((Iterable<StorageAutoSorter.PageSpotHolder>)(list10))) {
         if (!map4.containsKey(pageSpotHolder4.getPageSpot())) {
            Iterable iterable4 = list2;
            Collection list11 = new ArrayList();

            for (Object item5 : iterable4) {
               StorageAutoSorter.DataHolder dataHolder2 = (StorageAutoSorter.DataHolder)item5;
               StorageOverlayEntry context = dataHolder2.getContext();
               if (Objects.equals(
                  context instanceof StoragePageSpot
                     ? (context instanceof StoragePageSpot ? (StoragePageSpot)context : null).getKey()
                     : null,
                  pageSpotHolder4.getPageSpot().getKey()
               )) {
                  list11.add(item5);
               }
            }

            iterable4 = CollectionsKt.plus((List)list11, list2);

            Object item8;
            label427: {
               for (Object item6 : iterable4) {
                  StorageAutoSorter.DataHolder dataHolder3 = (StorageAutoSorter.DataHolder)item6;
                  item8 = (Integer)map3.get(dataHolder3.getContextPrimary());
                  if (((Number)((item8 != null ? item8 : 0))).intValue() > 0 && pageSpotHolder4.getContext().matches(dataHolder3.getItemStack())) {
                     item8 = item6;
                     break label427;
                  }
               }

               item8 = null;
            }

            StorageAutoSorter.DataHolder dataHolder4 = (StorageAutoSorter.DataHolder)item8;
            ItemStackKey itemStackKey = dataHolder4 != null ? dataHolder4.getContextPrimary() : null;
            if (itemStackKey != null) {
               processOrderedMap(map3, map4, pageSpotHolder4, itemStackKey);
            } else if (storageSortContext.isEnabled()) {
               int index5 = 0;
               ItemStackKey itemStackKey2 = null;
               Iterator it3 = storageSortContext.getItemsPrimary().iterator();
               int index6 = 0;

               while (true) {
                  if (it3.hasNext()) {
                     int index7 = index6++;
                     ItemStack stack5 = (ItemStack)it3.next();
                     if (stack5.isEmpty()
                        || this.canHandleItemStack(stack5)
                        || index7 == 8
                        || storageSortContext.getItemSetPrimary().contains(index7)
                        || set.contains(index7)
                        || !pageSpotHolder4.getContext().matches(stack5)) {
                        continue;
                     }

                     ItemStackKey itemStackKey3 = ItemStackKey.COMPANION.of(stack5);
                     if (itemStackKey2 != null && !Objects.equals(itemStackKey3, itemStackKey2) || index5 + stack5.getCount() > itemStackKey3.getMaxStackSize()) {
                        continue;
                     }

                     itemStackKey2 = itemStackKey3;
                     index5 += stack5.getCount();
                     set.add(index7);
                     map.put(new InvSpot(index7), new PresetSlotTarget(null, 0));
                     if (index5 < itemStackKey3.getMaxStackSize()) {
                        continue;
                     }
                  }

                  if (itemStackKey2 != null) {
                     map4.put(pageSpotHolder4.getPageSpot(), new PresetSlotTarget(itemStackKey2, index5));
                  }
                  break;
               }
            }
         }
      }

      HashSet set2 = CollectionsKt.toHashSet(list5);
      HashMap map5 = new HashMap();

      for (StorageAutoSorter.DataHolder dataHolder5 : ((Iterable<StorageAutoSorter.DataHolder>)(list2))) {
         if (CollectionsKt.contains(set2, dataHolder5.getContext())) {
            map5.merge(dataHolder5.getContextPrimary(), dataHolder5.getItemStack().getCount(), ((java.util.function.BiFunction) (arg, obj3) -> StorageAutoSorter.resolveIndexForFunctionPrimary(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj3)));
         }
      }

      ArrayList list12 = new ArrayList();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
         ItemStackKey key = (ItemStackKey)entry.getKey();
         int index8 = ((Number)entry.getValue()).intValue();
         int index9 = index8;

         while (index9 > 0) {
            int index10 = Math.min(key.getMaxStackSize(), index9);
            list12.add(new StorageAutoSorter.DataHolderPrimary(key, index10));
            index9 -= index10;
         }
      }

      HashSet set3 = new HashSet();
      boolean matched = false;
      int index11 = 0;
      if (flag && list12.size() <= list5.size()) {
         List list13 = list12;
         Comparator comparatorPrimary = ItemCategoryClassifier.INSTANCE.getComparatorPrimary();
         CollectionsKt.sortWith(list13, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         StorageAutoSorter.DataHolderPrimary cmpDataHolderPrimary = (StorageAutoSorter.DataHolderPrimary)_cmpA2;
         Comparator cmpComparator2 = (comparatorPrimary);
         ItemStack cmpTemplateStack = cmpDataHolderPrimary.getContext().getTemplateStack();
         cmpDataHolderPrimary = (StorageAutoSorter.DataHolderPrimary)_cmpB2;
         ItemStack cmpStack = cmpTemplateStack;
         ItemStack cmpTemplateStack2 = cmpDataHolderPrimary.getContext().getTemplateStack();
         return cmpComparator2.compare(cmpStack, cmpTemplateStack2);
      }));
         Iterator it4 = list5.iterator();
         int index12 = 0;

         while (it4.hasNext()) {
            int index13 = index12++;
            StoragePageSpot storagePageSpot3 = (StoragePageSpot)it4.next();
            Map map6 = map;
            StorageAutoSorter.DataHolderPrimary orNull2 = (StorageAutoSorter.DataHolderPrimary)CollectionsKt.getOrNull(list12, index13);
            PresetSlotTarget presetSlotTarget;
            if (orNull2 != null) {
               StorageAutoSorter.DataHolderPrimary dataHolderPrimary = orNull2;
               presetSlotTarget = new PresetSlotTarget(dataHolderPrimary.getContext(), dataHolderPrimary.getCount());
            } else {
               presetSlotTarget = new PresetSlotTarget(null, 0);
            }

            PresetSlotTarget presetSlotTarget2 = presetSlotTarget;
            map6.put(storagePageSpot3, presetSlotTarget2);
         }
      } else {
         matched = flag;
         HashMap map7 = new HashMap();

         for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map5.entrySet()))) {
            ItemStackKey key2 = (ItemStackKey)entry2.getKey();
            int index14 = ((Number)entry2.getValue()).intValue();
            Integer intVal = (Integer)map3.get(key2);
            int index15 = index14 - (intVal != null ? intVal : 0);
            if (index15 > 0) {
               map7.put(key2, index15);
            }
         }

         ArrayList list14 = new ArrayList();

         for (StoragePageSpot storagePageSpot4 : ((Iterable<StoragePageSpot>)(list5))) {
            ItemStack stack6 = (ItemStack)map2.get(storagePageSpot4);
            if (stack6 == null) {
               stack6 = ItemStack.EMPTY;
            }

            ItemStack stack7 = stack6;
            if (stack7.isEmpty()) {
               list14.add(storagePageSpot4);
            } else {
               ItemStackKey itemStackKey4 = ItemStackKey.COMPANION.of(stack7);
               Integer intVal2 = (Integer)map7.get(itemStackKey4);
               int index16 = intVal2 != null ? intVal2 : 0;
               if (index16 >= stack7.getCount()) {
                  map7.put(itemStackKey4, index16 - stack7.getCount());
                  map.put(storagePageSpot4, new PresetSlotTarget(null, 0));
                  list14.add(storagePageSpot4);
               } else {
                  map.put(storagePageSpot4, new PresetSlotTarget(itemStackKey4, stack7.getCount()));
               }
            }
         }

         ArrayList list15 = new ArrayList();

         for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
            ItemStackKey key3 = (ItemStackKey)entry3.getKey();
            int index17 = ((Number)entry3.getValue()).intValue();
            Integer intVal3 = (Integer)map5.get(key3);
            int index18 = index17 - (intVal3 != null ? intVal3 : 0);

            while (index18 > 0) {
               int index19 = Math.min(key3.getMaxStackSize(), index18);
               list15.add(new StorageAutoSorter.DataHolderPrimary(key3, index19));
               index18 -= index19;
            }
         }

         List list16 = list15;
         Comparator comparatorPrimary2 = ItemCategoryClassifier.INSTANCE.getComparatorPrimary();
         CollectionsKt.sortWith(list16, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         StorageAutoSorter.DataHolderPrimary cmpDataHolderPrimary2 = (StorageAutoSorter.DataHolderPrimary)_cmpA3;
         Comparator cmpComparator22 = (comparatorPrimary2);
         ItemStack cmpTemplateStack3 = cmpDataHolderPrimary2.getContext().getTemplateStack();
         cmpDataHolderPrimary2 = (StorageAutoSorter.DataHolderPrimary)_cmpB3;
         ItemStack cmpStack2 = cmpTemplateStack3;
         ItemStack cmpTemplateStack22 = cmpDataHolderPrimary2.getContext().getTemplateStack();
         return cmpComparator22.compare(cmpStack2, cmpTemplateStack22);
      }));
         Iterator it5 = list14.iterator();
         int index20 = 0;

         while (it5.hasNext()) {
            int index21 = index20++;
            StoragePageSpot storagePageSpot5 = (StoragePageSpot)it5.next();
            Map map8 = map;
            StorageAutoSorter.DataHolderPrimary orNull3 = (StorageAutoSorter.DataHolderPrimary)CollectionsKt.getOrNull(list15, index21);
            PresetSlotTarget presetSlotTarget3;
            if (orNull3 != null) {
               StorageAutoSorter.DataHolderPrimary dataHolderPrimary2 = orNull3;
               presetSlotTarget3 = new PresetSlotTarget(dataHolderPrimary2.getContext(), dataHolderPrimary2.getCount());
            } else {
               presetSlotTarget3 = new PresetSlotTarget(null, 0);
            }

            PresetSlotTarget presetSlotTarget4 = presetSlotTarget3;
            map8.put(storagePageSpot5, presetSlotTarget4);
         }

         HashMap map9 = new HashMap();

         for (StorageAutoSorter.DataHolderPrimary dataHolderPrimary3 : ((Iterable<StorageAutoSorter.DataHolderPrimary>)(CollectionsKt.drop(list15, list14.size())))) {
            map9.merge(dataHolderPrimary3.getContext(), dataHolderPrimary3.getCount(), ((java.util.function.BiFunction) (arg, obj4) -> StorageAutoSorter.resolveIndexForFunctionSecondary(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj4)));
         }

         Iterable iterable5 = list2;
         Collection list17 = new ArrayList();

         for (Object item7 : iterable5) {
            StorageAutoSorter.DataHolder dataHolder6 = (StorageAutoSorter.DataHolder)item7;
            if (!CollectionsKt.contains(set2, dataHolder6.getContext())) {
               list17.add(item7);
            }
         }

         iterable5 = (List)list17;

         for (StorageAutoSorter.DataHolder dataHolder7 : ((Iterable<StorageAutoSorter.DataHolder>)(CollectionsKt.sortedWith(iterable5, ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         StorageAutoSorter.DataHolder cmpDataHolder = (StorageAutoSorter.DataHolder)_cmpA4;
         Comparable cmpComparable3 = cmpDataHolder.getContext() instanceof StoragePageSpot && (map4).containsKey(cmpDataHolder.getContext()) ? 1 : 0;
         cmpDataHolder = (StorageAutoSorter.DataHolder)_cmpB4;
         Comparable cmpComparable22 = cmpComparable3;
         return ComparisonsKt.compareValues(cmpComparable22, cmpDataHolder.getContext() instanceof StoragePageSpot && (map4).containsKey(cmpDataHolder.getContext()) ? 1 : 0);
      }))))) {
            Integer intVal4 = (Integer)map9.get(dataHolder7.getContextPrimary());
            int index22 = intVal4 != null ? intVal4 : 0;
            if (index22 > 0) {
               set3.add(dataHolder7.getContext());
               index11 += dataHolder7.getItemStack().getCount();
               map9.put(dataHolder7.getContextPrimary(), index22 - dataHolder7.getItemStack().getCount());
            }
         }
      }

      for (Pair pair4 : ((Iterable<kotlin.Pair>)(storageSortContext.getItems()))) {
         StoragePageKey storagePageKey3 = (StoragePageKey)pair4.component1();
         List list18 = (List)pair4.component2();
         if (storageSortContext.getItemSet().contains(storagePageKey3)) {
            int index23 = 0;

            for (int i = list18.size(); index23 < i; index23++) {
               StoragePageSpot storagePageSpot6 = new StoragePageSpot(storagePageKey3, index23);
               if (!set2.contains(storagePageSpot6) && !this.canHandleItemStack((ItemStack)list18.get(index23))) {
                  if (set3.contains(storagePageSpot6)) {
                     map.remove(storagePageSpot6);
                  } else {
                     Map map10 = map;
                     PresetSlotTarget presetSlotTarget5 = (PresetSlotTarget)map4.get(storagePageSpot6);
                     if (presetSlotTarget5 == null) {
                        presetSlotTarget5 = new PresetSlotTarget(null, 0);
                     }

                     PresetSlotTarget presetSlotTarget6 = presetSlotTarget5;
                     map10.put(storagePageSpot6, presetSlotTarget6);
                  }
               }
            }
         }
      }

      Iterator it6 = storageSortContext.getItemSetPrimary().iterator();

      while (it6.hasNext()) {
         int index24 = ((Number)it6.next()).intValue();
         InvSpot invSpot = new InvSpot(index24);
         if (!this.canHandleItemStack((ItemStack)CollectionsKt.getOrNull(storageSortContext.getItemsPrimary(), index24))) {
            if (set3.contains(invSpot)) {
               map.remove(invSpot);
            } else {
               map.put(invSpot, new PresetSlotTarget(null, 0));
            }
         }
      }

      return new PresetDiffPlan(map, matched, index11);
   }

   public final boolean canHandleItemStack(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
         return path.endsWith("_stained_glass")
            || path.endsWith("_stained_glass_pane");
      } else {
         return false;
      }
   }

   private static final void processOrderedMap(LinkedHashMap map, HashMap map2, StorageAutoSorter.PageSpotHolder pageSpotHolder, ItemStackKey itemStackKey) {
      int maxStackSize = itemStackKey.getMaxStackSize();
      Integer intVal = (Integer)map.get(itemStackKey);
      int idx = intVal != null ? intVal : 0;
      int index = Math.min(maxStackSize, idx);
      if (index > 0) {
         map2.put(pageSpotHolder.getPageSpot(), new PresetSlotTarget(itemStackKey, index));
         Map map3 = map;
         intVal = (Integer)map.get(itemStackKey);
         Integer intVal2 = (intVal != null ? intVal : 0) - index;
         map3.put(itemStackKey, intVal2);
      }
   }

   public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public static final Integer resolveIndexForFunctionPrimary(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public static final Integer resolveIndexForFunctionSecondary(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public static final class DataHolder {
      public final StorageOverlayEntry context;
      public final ItemStack itemStack;
      public final ItemStackKey contextPrimary;

      public DataHolder(StorageOverlayEntry context2, ItemStack itemStack2, ItemStackKey contextPrimary2) {
         this.context = context2;
         this.itemStack = itemStack2;
         this.contextPrimary = contextPrimary2;
      }

      public final StorageOverlayEntry getContext() {
         return this.context;
      }

      public final ItemStack getItemStack() {
         return this.itemStack;
      }

      public final ItemStackKey getContextPrimary() {
         return this.contextPrimary;
      }
   }

   public static final class PageSpotHolder {
      public final StoragePageSpot pageSpot;
      public final PresetItemMatcher context;

      public PageSpotHolder(StoragePageSpot pageSpot2, PresetItemMatcher context2) {
         this.pageSpot = pageSpot2;
         this.context = context2;
      }

      public final StoragePageSpot getPageSpot() {
         return this.pageSpot;
      }

      public final PresetItemMatcher getContext() {
         return this.context;
      }
   }




   public static final class DataHolderPrimary {
      public final ItemStackKey context;
      public final int count;

      public DataHolderPrimary(ItemStackKey context2, int count2) {
         this.context = context2;
         this.count = count2;
      }

      public final ItemStackKey getContext() {
         return this.context;
      }

      public final int getCount() {
         return this.count;
      }
   }




}
