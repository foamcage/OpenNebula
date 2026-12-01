package zip.nebula.client.feature.inventoryqol.presets.sort;


import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotTarget;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
public final class StorageSortPlanner {

    public static final StorageSortPlanner INSTANCE = new StorageSortPlanner();

    public final StoragePlanStep computeStoragePlanStep(StorageSortSnapshot storageSortSnapshot, StoragePageSpot storagePageSpot2) {
        boolean flag = false;
        List itemsPrimary = storageSortSnapshot.getItemsPrimary();
        HashMap map = new HashMap();
        HashSet set = new HashSet();
        HashMap map2 = new HashMap();
        LinkedHashMap map3 = new LinkedHashMap();
        HashMap map4 = new HashMap();
        Iterator it = storageSortSnapshot.getItems().iterator();
        int idx = 0;
        while (it.hasNext()) {
            int index = idx++;
            Pair pair = (Pair) it.next();
            StoragePageKey storagePageKey = (StoragePageKey) pair.component1();
            List list = (List) pair.component2();
            map4.put(storagePageKey, index);
            List list2 = storageSortSnapshot.getLookupMap().get(storagePageKey) == StorageSortAction.AUTO_SORT ? (List) storageSortSnapshot.getLookupMapPrimary().get(storagePageKey) : null;
            Iterator it2 = list.iterator();
            int index2 = 0;
            while (it2.hasNext()) {
                int index3 = index2++;
                ItemStack stack = (ItemStack) it2.next();
                StoragePageSpot storagePageSpot3 = new StoragePageSpot(storagePageKey, index3);
                map2.put(storagePageSpot3, stack);
                if (list2 != null) {
                    PresetItemMatcher orNull = (PresetItemMatcher) CollectionsKt.getOrNull(list2, index3);
                    if (orNull != null) {
                        PresetItemMatcher presetItemMatcher = orNull;
                        map3.put(storagePageSpot3, presetItemMatcher);
                    }
                }
            }
        }
        Iterable iterable = RangesKt.until(9, 36);
        Iterable iterable2 = RangesKt.until(0, 9);
        Iterable iterable3 = iterable;
        Collection list3 = new ArrayList();
        for (Object item : iterable2) {
            int index4 = ((Number) item).intValue();
            if (index4 != 8) {
                list3.add(item);
            }
        }
        List list4 = CollectionsKt.plus(iterable3, (List) list3);
        Iterable items = storageSortSnapshot.getItems();
        boolean matched = false;
        Collection list5 = new ArrayList();
        int index5 = 0;
        for (Object item2 : items) {
            Pair pair2 = (Pair) item2;
            if (storageSortSnapshot.getLookupMap().get(pair2.getFirst()) == StorageSortAction.STASH) {
                list5.add(item2);
            }
        }
        Iterable iterable4 = (List) list5;
        matched = false;
        Collection list6 = new ArrayList();
        index5 = 0;
        for (Object item3 : iterable4) {
            Pair pair3 = (Pair) item3;
            StoragePageKey storagePageKey2 = (StoragePageKey) pair3.component1();
            List list7 = (List) pair3.component2();
            Iterable indices = CollectionsKt.getIndices(list7);
            Collection list8 = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));
            Iterator it3 = indices.iterator();
            while (it3.hasNext()) {
                int index6 = ((IntIterator) it3).nextInt();
                list8.add(new StoragePageSpot(storagePageKey2, index6));
            }
            Iterable iterable5 = (List) list8;
            CollectionsKt.addAll(list6, iterable5);
        }
        List list9 = (List) list6;
        List list10;
        if (storagePageSpot2 != null) {
            list10 = CollectionsKt.listOfNotNull(map3.containsKey(storagePageSpot2) ? storagePageSpot2 : null);
        } else {
            iterable = map3.keySet();
            Function1[] callbacks = new Function1[] { ((kotlin.jvm.functions.Function1) storagePageSpot -> StorageSortPlanner.computeComparable(map3, (StoragePageSpot) storagePageSpot)), ((kotlin.jvm.functions.Function1) storagePageSpot -> StorageSortPlanner.resolveComparableForCacheMap(map4, (StoragePageSpot) storagePageSpot)), ((kotlin.jvm.functions.Function1) storagePageSpot -> StorageSortPlanner.resolveComparableForPageSpot((StoragePageSpot) storagePageSpot)) };
            list10 = CollectionsKt.sortedWith(iterable, ComparisonsKt.compareBy(callbacks));
        }
        List list11 = list10;
        matched = false;
        for (StoragePageSpot storagePageSpot4 : ((Iterable<StoragePageSpot>)(list11))) {
            if (!set.contains(storagePageSpot4)) {
                PresetItemMatcher presetItemMatcher2 = (PresetItemMatcher) map3.get(storagePageSpot4);
                ItemStack stack2 = resolveItemStackForCacheMap(map2, itemsPrimary, storagePageSpot4);
                boolean matched2 = presetItemMatcher2.matches(stack2);
                ItemStackKey itemStackKey = matched2 ? ItemStackKey.COMPANION.of(stack2) : null;
                if (itemStackKey == null || stack2.getCount() < itemStackKey.getMaxStackSize()) {
                    int index7 = matched2 ? stack2.getCount() : 0;
                    ArrayList list12 = new ArrayList();
                    Iterator it4 = list4.iterator();
                    while (it4.hasNext()) {
                        int index8 = ((Number) it4.next()).intValue();
                        if (!set.contains(new InvSpot(index8))) {
                            ItemStack orNull2 = (ItemStack) CollectionsKt.getOrNull(itemsPrimary, index8);
                            if (orNull2 != null) {
                                ItemStack stack3 = orNull2;
                                if (presetItemMatcher2.matches(stack3)) {
                                    ItemStackKey itemStackKey2 = ItemStackKey.COMPANION.of(stack3);
                                    if ((itemStackKey == null || Objects.equals(itemStackKey2, itemStackKey)) && index7 + stack3.getCount() <= itemStackKey2.getMaxStackSize()) {
                                        itemStackKey = itemStackKey2;
                                        index7 += stack3.getCount();
                                        list12.add(index8);
                                        if (index7 >= itemStackKey2.getMaxStackSize()) {
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Integer intVal = (Integer) CollectionsKt.firstOrNull(list12);
                    InvSpot invSpot;
                    if (intVal != null) {
                        int index9 = intVal.intValue();
                        invSpot = new InvSpot(index9);
                    } else {
                        invSpot = null;
                    }
                    StorageOverlayEntry storageOverlayEntry = invSpot;
                    if (list12.isEmpty() && storagePageSpot2 != null && !matched2) {
                        Iterable keys = map2.keySet();
                        Collection list13 = new ArrayList();
                        for (Object item4 : keys) {
                            label283: {
                                StoragePageSpot storagePageSpot5 = (StoragePageSpot) item4;
                                ItemStack stack4 = (ItemStack) map2.get(storagePageSpot5);
                                if (!Objects.equals(storagePageSpot5, storagePageSpot4) && !set.contains(storagePageSpot5) && presetItemMatcher2.matches(stack4)) {
                                    PresetItemMatcher presetItemMatcher3 = (PresetItemMatcher) map3.get(storagePageSpot5);
                                    if (!(presetItemMatcher3 != null) || (!presetItemMatcher3.matches(stack4))) {
                                        flag = true;
                                        break label283;
                                    }
                                }
                                flag = false;
                            }
                            if (flag) {
                                list13.add(item4);
                            }
                        }
                        iterable = (List) list13;
                        Function1[] callbacks2 = new Function1[] { ((kotlin.jvm.functions.Function1) storagePageSpot -> StorageSortPlanner.resolveComparableForPageSpot(storagePageSpot4, (StoragePageSpot) storagePageSpot)), ((kotlin.jvm.functions.Function1) storagePageSpot -> StorageSortPlanner.computeComparableAlt(storageSortSnapshot, (StoragePageSpot) storagePageSpot)), ((kotlin.jvm.functions.Function1) storagePageSpot -> StorageSortPlanner.resolveComparableForCacheMapPrimary(map4, (StoragePageSpot) storagePageSpot)), ((kotlin.jvm.functions.Function1) storagePageSpot -> StorageSortPlanner.resolveComparableForPageSpotPrimary((StoragePageSpot) storagePageSpot)) };
                        StoragePageSpot storagePageSpot6 = (StoragePageSpot) CollectionsKt.minWithOrNull(iterable, ComparisonsKt.compareBy(callbacks2));
                        if (storagePageSpot6 == null) {
                            matched = true;
                            continue;
                        }
                        ItemStack stack5 = (ItemStack) map2.get(storagePageSpot6);
                        itemStackKey = ItemStackKey.COMPANION.of(stack5);
                        index7 = stack5.getCount();
                        map.put(storagePageSpot6, new PresetSlotTarget(null, 0));
                        set.add(storagePageSpot6);
                        storageOverlayEntry = storagePageSpot6;
                    }
                    if (itemStackKey != null && storageOverlayEntry != null) {
                        Iterator it5 = list12.iterator();
                        while (it5.hasNext()) {
                            int index10 = ((Number) it5.next()).intValue();
                            map.put(new InvSpot(index10), new PresetSlotTarget(null, 0));
                            set.add(new InvSpot(index10));
                        }
                        set.add(storagePageSpot4);
                        map.put(storagePageSpot4, new PresetSlotTarget(itemStackKey, index7));
                        if (!stack2.isEmpty() && !matched2) {
                            StoragePageSpot storagePageSpot7 = resolvePageSpotForOrderedMap(map3, set, map, map2, itemsPrimary, stack2);
                            StorageOverlayEntry storageOverlayEntry2;
                            if (storagePageSpot7 != null) {
                                storageOverlayEntry2 = storagePageSpot7;
                            } else {
                                StoragePageSpot storagePageSpot8 = resolvePageSpotForItems(list9, set, map2, itemsPrimary, map, stack2);
                                storageOverlayEntry2 = storagePageSpot8 != null ? storagePageSpot8 : storageOverlayEntry;
                            }
                            StorageOverlayEntry storageOverlayEntry3 = storageOverlayEntry2;
                            processSeenSet(set, map, map2, itemsPrimary, storageOverlayEntry3, stack2);
                        }
                    }
                }
            }
        }
        int index11 = 0;
        Iterator it6 = storageSortSnapshot.getItemSet().iterator();
        while (it6.hasNext()) {
            index5 = ((Number) it6.next()).intValue();
            InvSpot invSpot2 = new InvSpot(index5);
            ItemStack orNull3 = (ItemStack) CollectionsKt.getOrNull(itemsPrimary, index5);
            if (orNull3 != null) {
                ItemStack stack6 = orNull3;
                if (!stack6.isEmpty() && !set.contains(invSpot2)) {
                    StoragePageSpot storagePageSpot9 = resolvePageSpotForOrderedMap(map3, set, map, map2, itemsPrimary, stack6);
                    if (storagePageSpot9 == null) {
                        storagePageSpot9 = resolvePageSpotForItems(list9, set, map2, itemsPrimary, map, stack6);
                    }
                    StoragePageSpot storagePageSpot10 = storagePageSpot9;
                    if (storagePageSpot10 == null) {
                        index11 += stack6.getCount();
                    } else {
                        processSeenSet(set, map, map2, itemsPrimary, storagePageSpot10, stack6);
                        map.put(invSpot2, new PresetSlotTarget(null, 0));
                        set.add(invSpot2);
                    }
                }
            }
        }
        if (storagePageSpot2 == null) {
            Iterator it7 = list4.iterator();
            while (it7.hasNext()) {
                index5 = ((Number) it7.next()).intValue();
                ItemStack orNull4 = (ItemStack) CollectionsKt.getOrNull(itemsPrimary, index5);
                if (orNull4 != null) {
                    ItemStack stack7 = orNull4;
                    if (!storageSortSnapshot.getItemSet().contains(index5) && !set.contains(new InvSpot(index5))) {
                        Iterable values = map3.values();
                        boolean matched3;
                        if (((Collection) values).isEmpty()) {
                            matched3 = false;
                        } else {
                            Iterator it8 = values.iterator();
                            matched3 = false;
                            while (it8.hasNext()) {
                                Object obj = it8.next();
                                PresetItemMatcher presetItemMatcher4 = (PresetItemMatcher) obj;
                                if (presetItemMatcher4.matches(stack7)) {
                                    matched3 = true;
                                    break;
                                }
                            }
                        }
                        if (matched3) {
                            index11 += stack7.getCount();
                        }
                    }
                }
            }
        }
        return new StoragePlanStep(new PresetDiffPlan(map, false, index11), index11, matched);
    }

    private int computeCount(StorageSortAction storageSortAction) {
        return switch(storageSortAction) {
            case STASH ->
                0;
            case AUTO_SORT ->
                2;
            case null, default ->
                1;
        };
    }

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    private static final ItemStack resolveItemStackForCacheMap(HashMap map, List list, StorageOverlayEntry storageOverlayEntry) {
        return switch ((Object) (storageOverlayEntry)) {
         case zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot _ -> {
                    ItemStack _it0 = (ItemStack) map.get(storageOverlayEntry);
                    yield _it0 != null ? _it0 : ItemStack.EMPTY;
                }
         case zip.nebula.client.feature.inventoryqol.custom.InvSpot _ -> {
                    ItemStack _it1 = (ItemStack) CollectionsKt.getOrNull(list, ((InvSpot) storageOverlayEntry).getSlot());
                    yield _it1 != null ? _it1 : ItemStack.EMPTY;
                }
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    private static final StoragePageSpot resolvePageSpotForOrderedMap(LinkedHashMap map, HashSet set, HashMap map2, HashMap map3, List list, ItemStack stack) {
        Iterable entries = map.entrySet();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item = it.next();
            Entry entry = (Entry) item;
            StoragePageSpot key = (StoragePageSpot) entry.getKey();
            PresetItemMatcher value = (PresetItemMatcher) entry.getValue();
            if (!set.contains(key) && !map2.containsKey(key) && resolveItemStackForCacheMap(map3, list, key).isEmpty() && value.matches(stack)) {
                obj = item;
                break;
            }
        }
        Entry entry2 = (Entry) obj;
        return entry2 != null ? (StoragePageSpot) entry2.getKey() : null;
    }

    private static final StoragePageSpot resolvePageSpotForItems(List list, HashSet set, HashMap map, List list2, HashMap map2, ItemStack stack) {
        Object obj = null;
        boolean flag = false;
        ItemStackKey itemStackKey = ItemStackKey.COMPANION.of(stack);
        Iterable iterable = list;
        Iterator it = iterable.iterator();
        Object item;
        item = null;
        while (it.hasNext()) {
            Object item2 = it.next();
            StoragePageSpot storagePageSpot = (StoragePageSpot) item2;
            ItemStack stack2 = resolveItemStackForCacheMap(map, list2, storagePageSpot);
            if (!set.contains(storagePageSpot) && !stack2.isEmpty() && Objects.equals(ItemStackKey.COMPANION.of(stack2), itemStackKey) && stack2.getCount() + stack.getCount() <= itemStackKey.getMaxStackSize()) {
                item = item2;
                break;
            }
        }
        StoragePageSpot storagePageSpot2 = (StoragePageSpot) item;
        if (storagePageSpot2 != null) {
            return storagePageSpot2;
        } else {
            Iterable iterable2 = list;
            Iterator it2 = iterable2.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    item = null;
                    break;
                }
                label54: {
                    obj = it2.next();
                    StoragePageSpot storagePageSpot3 = (StoragePageSpot) obj;
                    if (!set.contains(storagePageSpot3) && resolveItemStackForCacheMap(map, list2, storagePageSpot3).isEmpty()) {
                        item = (PresetSlotTarget) map2.get(storagePageSpot3);
                        if ((item != null ? ((PresetSlotTarget) item).getItemKey() : null) == null) {
                            flag = true;
                            break label54;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    item = obj;
                    break;
                }
            }
            return (StoragePageSpot) item;
        }
    }

    private static final void processSeenSet(HashSet set, HashMap map, HashMap map2, List list, StorageOverlayEntry storageOverlayEntry, ItemStack stack) {
        set.add(storageOverlayEntry);
        ItemStack stack2 = resolveItemStackForCacheMap(map2, list, storageOverlayEntry);
        ItemStackKey itemStackKey = ItemStackKey.COMPANION.of(stack);
        map.put(storageOverlayEntry, new PresetSlotTarget(itemStackKey, !stack2.isEmpty() && Objects.equals(ItemStackKey.COMPANION.of(stack2), itemStackKey) ? stack2.getCount() + stack.getCount() : stack.getCount()));
    }

    public static final Comparable computeComparable(LinkedHashMap map, StoragePageSpot storagePageSpot) {
        return ((PresetItemMatcher) map.get(storagePageSpot)).getMatchMode().ordinal();
    }

    public static final Comparable resolveComparableForCacheMap(HashMap map, StoragePageSpot storagePageSpot) {
        Integer intVal = (Integer) map.get(storagePageSpot.getKey());
        return intVal != null ? intVal : 0;
    }

    public static final Comparable resolveComparableForPageSpot(StoragePageSpot storagePageSpot) {
        return storagePageSpot.getIndex();
    }

    public static final Comparable resolveComparableForPageSpot(StoragePageSpot storagePageSpot, StoragePageSpot storagePageSpot2) {
        return Objects.equals(storagePageSpot2.getKey(), storagePageSpot.getKey()) ? 0 : 1;
    }

    public static final Comparable computeComparableAlt(StorageSortSnapshot storageSortSnapshot, StoragePageSpot storagePageSpot) {
        return INSTANCE.computeCount((StorageSortAction) storageSortSnapshot.getLookupMap().get(storagePageSpot.getKey()));
    }

    public static final Comparable resolveComparableForCacheMapPrimary(HashMap map, StoragePageSpot storagePageSpot) {
        Integer intVal = (Integer) map.get(storagePageSpot.getKey());
        return intVal != null ? intVal : 0;
    }

    public static final Comparable resolveComparableForPageSpotPrimary(StoragePageSpot storagePageSpot) {
        return storagePageSpot.getIndex();
    }

    
}
