package zip.nebula.client.feature.inventoryqol.presets;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;


import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
public final class PresetApplyPlanner {

    public static final PresetApplyPlanner INSTANCE = new PresetApplyPlanner();

    public final PresetApplyPlan computePresetApplyPlan(InventoryPreset inventoryPreset, PresetApplySnapshot presetApplySnapshot) {
        List itemsPrimary = presetApplySnapshot.getItemsPrimary();
        HashMap map = new HashMap();
        HashSet set = new HashSet();
        HashMap map2 = new HashMap();
        for (Pair pair : ((Iterable<kotlin.Pair>)(presetApplySnapshot.getItems()))) {
            StoragePageKey storagePageKey = (StoragePageKey) pair.component1();
            List list = (List) pair.component2();
            Iterator it = list.iterator();
            int idx = 0;
            while (it.hasNext()) {
                int index = idx++;
                ItemStack stack = (ItemStack) it.next();
                map2.put(new StoragePageSpot(storagePageKey, index), stack);
            }
        }
        Iterable iterable = RangesKt.until(0, 36);
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            int index2 = ((Number) item).intValue();
            if (index2 != 8) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        Iterable iterable2 = list3;
        Collection list4 = new ArrayList();
        int index3 = 0;
        for (Object item2 : iterable2) {
            int index4 = ((Number) item2).intValue();
            if (inventoryPreset.getSlotOrAny(index4).getRule() == PresetSlotMatchMode.ITEM && inventoryPreset.getSlotOrAny(index4).getItem() != null) {
                list4.add(item2);
            }
        }
        Iterable iterable3 = (List) list4;
        List list5 = CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            int cmpIdx = ((Number) _cmpA1).intValue();
            Comparable cmpComparable = (inventoryPreset).getSlotOrAny(cmpIdx).getItem().getMatchMode().ordinal();
            cmpIdx = ((Number) _cmpB1).intValue();
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, (inventoryPreset).getSlotOrAny(cmpIdx).getItem().getMatchMode().ordinal());
        }));
        HashSet set2 = new HashSet();
        Iterator it2 = list5.iterator();
        while (it2.hasNext()) {
            int index5 = ((Number) it2.next()).intValue();
            ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(itemsPrimary, index5);
            if (orNull != null) {
                ItemStack stack2 = orNull;
                if (!presetApplySnapshot.getItemSet().contains(index5) && inventoryPreset.getSlotOrAny(index5).getItem().matches(stack2)) {
                    set2.add(index5);
                    set.add(new InvSpot(index5));
                    map.put(new InvSpot(index5), new PresetSlotTarget(ItemStackKey.COMPANION.of(stack2), stack2.getCount()));
                }
            }
        }
        HashMap map3 = new HashMap();
        Iterable iterable4 = list5;
        index3 = 0;
        Collection list6 = new ArrayList();
        int index6 = 0;
        for (Object item3 : iterable4) {
            int index7 = ((Number) item3).intValue();
            if (!set2.contains(index7)) {
                list6.add(item3);
            }
        }
        List list7 = (List) list6;
        Iterator it3 = list7.iterator();
        while (it3.hasNext()) {
            index3 = ((Number) it3.next()).intValue();
            PresetItemMatcher itemStack = inventoryPreset.getSlotOrAny(index3).getItem();
            Iterable iterable5 = list3;
            Collection list8 = new ArrayList();
            int index8 = 0;
            for (Object item4 : iterable5) {
                boolean matched;
                label439: {
                    int index9 = ((Number) item4).intValue();
                    if (index9 != index3 && !set.contains(new InvSpot(index9))) {
                        ItemStack orNull2 = (ItemStack) CollectionsKt.getOrNull(itemsPrimary, index9);
                        if (orNull2 == null) {
                            orNull2 = ItemStack.EMPTY;
                        }
                        if (itemStack.matches(orNull2)) {
                            matched = true;
                            break label439;
                        }
                    }
                    matched = false;
                }
                if (matched) {
                    list8.add(item4);
                }
            }
            iterable5 = (List) list8;
            Iterator it4 = iterable5.iterator();
            Object obj;
            if (!it4.hasNext()) {
                obj = null;
            } else {
                Object item7 = it4.next();
                if (!it4.hasNext()) {
                    obj = (Integer) item7;
                } else {
                    index8 = ((Number) item7).intValue();
                    index8 = !presetApplySnapshot.getItemSet().contains(index8) && inventoryPreset.getSlotOrAny(index8).getRule() != PresetSlotMatchMode.EMPTY ? (inventoryPreset.getSlotOrAny(index8).getRule() == PresetSlotMatchMode.ANY ? 1 : 2) : 0;
                    do {
                        Object item8 = it4.next();
                        int index10 = ((Number) item8).intValue();
                        index10 = !presetApplySnapshot.getItemSet().contains(index10) && inventoryPreset.getSlotOrAny(index10).getRule() != PresetSlotMatchMode.EMPTY ? (inventoryPreset.getSlotOrAny(index10).getRule() == PresetSlotMatchMode.ANY ? 1 : 2) : 0;
                        if (index8 > index10) {
                            item7 = item8;
                            index8 = index10;
                        }
                    } while (it4.hasNext());
                    obj = (Integer) item7;
                }
            }
            if (obj != null) {
                int index11 = ((Number)(obj)).intValue();
                map3.put(index3, new InvSpot(index11));
                set.add(new InvSpot(index11));
            }
        }
        ArrayList list9 = new ArrayList();
        Iterator it5 = list7.iterator();
        while (it5.hasNext()) {
            int index12 = ((Number) it5.next()).intValue();
            if (!map3.containsKey(index12)) {
                PresetItemMatcher itemStack2 = inventoryPreset.getSlotOrAny(index12).getItem();
                Object keys = map2.keySet();
                Comparator presetMoveOrderComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         StoragePageSpot cmpStoragePageSpot = (StoragePageSpot)_cmpA2;
         Comparable cmpKey = cmpStoragePageSpot.getKey();
         cmpStoragePageSpot = (StoragePageSpot)_cmpB2;
         Comparable cmpComparable3 = cmpKey;
         return ComparisonsKt.compareValues(cmpComparable3, cmpStoragePageSpot.getKey());
      });
                Iterable iterable6 = CollectionsKt.sortedWith(((Iterable) keys), ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            int cmpIdx2 = (presetMoveOrderComparator).compare(_cmpA3, _cmpB3);
            int cmpIdx22;
            if (cmpIdx2 != 0) {
                cmpIdx22 = cmpIdx2;
            } else {
                StoragePageSpot cmpStoragePageSpot2 = (StoragePageSpot) _cmpA3;
                Comparable cmpIndex = cmpStoragePageSpot2.getIndex();
                cmpStoragePageSpot2 = (StoragePageSpot) _cmpB3;
                Comparable cmpComparable4 = cmpIndex;
                cmpIdx22 = ComparisonsKt.compareValues(cmpComparable4, cmpStoragePageSpot2.getIndex());
            }
            return cmpIdx22;
        }));
                Iterator it6 = iterable6.iterator();
                keys = null;
                while (it6.hasNext()) {
                    Object item9 = it6.next();
                    StoragePageSpot storagePageSpot = (StoragePageSpot) item9;
                    if (!set.contains(storagePageSpot) && itemStack2.matches((ItemStack) map2.get(storagePageSpot))) {
                        keys = item9;
                        break;
                    }
                }
                Object storagePageSpot2 = (keys);
                if (storagePageSpot2 == null) {
                    list9.add(itemStack2);
                } else {
                    map3.put(index12, ((StoragePageSpot) storagePageSpot2));
                    set.add(((StoragePageSpot) storagePageSpot2));
                }
            }
        }
        Iterable iterable7 = list3;
        boolean matched2;
        if (iterable7 instanceof Collection && ((Collection) iterable7).isEmpty()) {
            matched2 = false;
        } else {
            Iterator it7 = iterable7.iterator();
            while (true) {
                if (!it7.hasNext()) {
                    matched2 = false;
                    break;
                }
                label398: {
                    Object item10 = it7.next();
                    int index13 = ((Number) item10).intValue();
                    if (inventoryPreset.getSlotOrAny(index13).getRule() == PresetSlotMatchMode.EMPTY) {
                        ItemStack orNull3 = (ItemStack) CollectionsKt.getOrNull(itemsPrimary, index13);
                        if (orNull3 == null) {
                            orNull3 = ItemStack.EMPTY;
                        }
                        if (!orNull3.isEmpty()) {
                            matched2 = true;
                            break label398;
                        }
                    }
                    matched2 = false;
                }
                if (matched2) {
                    matched2 = true;
                    break;
                }
            }
        }
        label545: {
            boolean matched3 = matched2;
            if (!presetApplySnapshot.getItems().isEmpty()) {
                Iterable values = map3.values();
                index6 = 0;
                if (((Collection) values).isEmpty()) {
                    matched2 = false;
                } else {
                    Iterator it8 = values.iterator();
                    matched2 = false;
                    while (it8.hasNext()) {
                        Object item11 = it8.next();
                        StorageOverlayEntry storageOverlayEntry = (StorageOverlayEntry) item11;
                        if (storageOverlayEntry instanceof StoragePageSpot) {
                            matched2 = true;
                            break;
                        }
                    }
                }
                if (matched2 || matched3 || !presetApplySnapshot.getItemSet().isEmpty()) {
                    matched2 = true;
                    break label545;
                }
            }
            matched2 = false;
        }
        boolean matched4 = matched2;
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
            int index14 = ((Number) entry.getKey()).intValue();
            StorageOverlayEntry value = (StorageOverlayEntry) entry.getValue();
            ItemStack stack3 = resolveItemStackForCacheMap(map2, itemsPrimary, value);
            map.put(new InvSpot(index14), new PresetSlotTarget(ItemStackKey.COMPANION.of(stack3), stack3.getCount()));
            map.putIfAbsent(value, new PresetSlotTarget(null, 0));
        }
        Iterable items = presetApplySnapshot.getItems();
        Collection list10 = new ArrayList();
        for (Object item5 : items) {
            Pair pair2 = (Pair) item5;
            if (presetApplySnapshot.getLookupMap().get(pair2.getFirst()) == StorageSortAction.STASH) {
                list10.add(item5);
            }
        }
        Iterable iterable8 = (List) list10;
        list10 = new ArrayList();
        for (Object item6 : iterable8) {
            Pair pair3 = (Pair) item6;
            StoragePageKey storagePageKey2 = (StoragePageKey) pair3.component1();
            List list11 = (List) pair3.component2();
            Iterable indices = CollectionsKt.getIndices(list11);
            Collection list12 = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));
            Iterator it9 = indices.iterator();
            while (it9.hasNext()) {
                int index15 = ((IntIterator) it9).nextInt();
                list12.add(new StoragePageSpot(storagePageKey2, index15));
            }
            Iterable iterable9 = (List) list12;
            CollectionsKt.addAll(list10, iterable9);
        }
        List list13 = (List) list10;
        index6 = 0;
        Iterator it10 = list3.iterator();
        while (it10.hasNext()) {
            int index16 = ((Number) it10.next()).intValue();
            ItemStack orNull4 = (ItemStack) CollectionsKt.getOrNull(itemsPrimary, index16);
            if (orNull4 != null) {
                ItemStack stack4 = orNull4;
                if (!stack4.isEmpty()) {
                    InvSpot invSpot = new InvSpot(index16);
                    PresetSlotMatchMode rule = inventoryPreset.getSlotOrAny(index16).getRule();
                    boolean matched5 = rule == PresetSlotMatchMode.ITEM && map3.containsKey(index16);
                    boolean matched6 = presetApplySnapshot.getItemSet().contains(index16);
                    if ((matched5 || matched6 || rule == PresetSlotMatchMode.EMPTY) && !map3.values().contains(invSpot)) {
                        StorageOverlayEntry storageOverlayEntry2;
                        if (matched5) {
                            StorageOverlayEntry storageOverlayEntry3 = resolveContextForCacheMap(map3, index16);
                            if (matched4) {
                                StoragePageSpot storagePageSpot3 = resolvePageSpotForEnabled(matched4, presetApplySnapshot, set, map, stack4);
                                if (storagePageSpot3 != null) {
                                    storageOverlayEntry2 = storagePageSpot3;
                                } else {
                                    InvSpot invSpot2 = resolveInvSpotForPreset(inventoryPreset, presetApplySnapshot, list3, set, itemsPrimary, storageOverlayEntry3);
                                    if (invSpot2 != null) {
                                        storageOverlayEntry2 = invSpot2;
                                    } else {
                                        StoragePageSpot storagePageSpot4 = resolvePageSpotForEnabled(matched4, list13, set, map2, itemsPrimary, map, stack4);
                                        storageOverlayEntry2 = storagePageSpot4 != null ? storagePageSpot4 : storageOverlayEntry3;
                                    }
                                }
                            } else {
                                InvSpot invSpot3 = resolveInvSpotForPreset(inventoryPreset, presetApplySnapshot, list3, set, itemsPrimary, storageOverlayEntry3);
                                storageOverlayEntry2 = invSpot3 != null ? invSpot3 : storageOverlayEntry3;
                            }
                        } else {
                            StoragePageSpot storagePageSpot5 = resolvePageSpotForEnabled(matched4, presetApplySnapshot, set, map, stack4);
                            if (storagePageSpot5 == null) {
                                label324: {
                                    String str = SkyBlockItemUtils.resolveTextSecondary(stack4);
                                    String text = str.length() > 0 ? str : null;
                                    if (text != null) {
                                        String text2 = text;
                                        StoragePageSpot storagePageSpot6 = (StoragePageSpot) presetApplySnapshot.getLookupMapSecondary().get(text2);
                                        if (storagePageSpot6 != null) {
                                            StoragePageSpot storagePageSpot7 = storagePageSpot6;
                                            storagePageSpot5 = matched4 && !set.contains(storagePageSpot7) && resolveItemStackForCacheMap(map2, itemsPrimary, storagePageSpot7).isEmpty() ? storagePageSpot7 : null;
                                            break label324;
                                        }
                                    }
                                    storagePageSpot5 = null;
                                }
                                if (storagePageSpot5 == null) {
                                    storagePageSpot5 = resolvePageSpotForEnabled(matched4, list13, set, map2, itemsPrimary, map, stack4);
                                }
                            }
                            storageOverlayEntry2 = storagePageSpot5;
                        }
                        StorageOverlayEntry storageOverlayEntry4 = storageOverlayEntry2;
                        if (storageOverlayEntry4 == null) {
                            index6 += stack4.getCount();
                            if (!matched5) {
                                map.remove(invSpot);
                            }
                        } else {
                            set.add(storageOverlayEntry4);
                            ItemStack stack5 = resolveItemStackForCacheMap(map2, itemsPrimary, storageOverlayEntry4);
                            map.put(storageOverlayEntry4, new PresetSlotTarget(ItemStackKey.COMPANION.of(stack4), !stack5.isEmpty() && Objects.equals(ItemStackKey.COMPANION.of(stack5), ItemStackKey.COMPANION.of(stack4)) ? stack5.getCount() + stack4.getCount() : stack4.getCount()));
                            if (!matched5) {
                                map.put(invSpot, new PresetSlotTarget(null, 0));
                            }
                        }
                    }
                }
            }
        }
        return new PresetApplyPlan(new PresetDiffPlan(map, false, index6), list9, index6, matched4);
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

    private static final StoragePageSpot resolvePageSpotForEnabled(boolean flag, PresetApplySnapshot presetApplySnapshot, HashSet set, HashMap map, ItemStack stack) {
        if (!flag) {
            return null;
        } else {
            for (Pair pair : ((Iterable<kotlin.Pair>)(presetApplySnapshot.getItems()))) {
                StoragePageKey storagePageKey = (StoragePageKey) pair.component1();
                List list = (List) pair.component2();
                if (presetApplySnapshot.getLookupMap().get(storagePageKey) == StorageSortAction.AUTO_SORT) {
                    List list2 = (List) presetApplySnapshot.getLookupMapPrimary().get(storagePageKey);
                    if (list2 != null) {
                        List list3 = list2;
                        int idx = 0;
                        for (int i = list.size(); idx < i; idx++) {
                            StoragePageSpot storagePageSpot = new StoragePageSpot(storagePageKey, idx);
                            if (!set.contains(storagePageSpot)) {
                                PresetItemMatcher orNull = (PresetItemMatcher) CollectionsKt.getOrNull(list3, idx);
                                if ((orNull != null) && (orNull.matches(stack))) {
                                    if (((ItemStack) list.get(idx)).isEmpty()) {
                                        return storagePageSpot;
                                    }
                                    PresetSlotTarget presetSlotTarget = (PresetSlotTarget) map.get(storagePageSpot);
                                    if ((presetSlotTarget != null ? presetSlotTarget.getItemKey() : null) == null && map.containsKey(storagePageSpot)) {
                                        return storagePageSpot;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return null;
        }
    }

    private static final StoragePageSpot resolvePageSpotForEnabled(boolean flag, List list, HashSet set, HashMap map, List list2, HashMap map2, ItemStack stack) {
        Object obj = null;
        boolean matched = false;
        if (!flag) {
            return null;
        } else {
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
                    label65: {
                        label64: {
                            obj = it2.next();
                            StoragePageSpot storagePageSpot3 = (StoragePageSpot) obj;
                            if (!set.contains(storagePageSpot3)) {
                                if (resolveItemStackForCacheMap(map, list2, storagePageSpot3).isEmpty()) {
                                    break label64;
                                }
                                item = (PresetSlotTarget) map2.get(storagePageSpot3);
                                if ((item != null ? ((PresetSlotTarget) item).getItemKey() : null) == null && map2.containsKey(storagePageSpot3)) {
                                    break label64;
                                }
                            }
                            matched = false;
                            break label65;
                        }
                        matched = true;
                    }
                    if (matched) {
                        item = obj;
                        break;
                    }
                }
                return (StoragePageSpot) item;
            }
        }
    }

    private static final InvSpot resolveInvSpotForPreset(InventoryPreset inventoryPreset, PresetApplySnapshot presetApplySnapshot, List list, HashSet set, List list2, StorageOverlayEntry storageOverlayEntry) {
        Object obj = null;
        boolean flag = false;
        if (storageOverlayEntry instanceof InvSpot && inventoryPreset.getSlotOrAny(((InvSpot) storageOverlayEntry).getSlot()).getRule() == PresetSlotMatchMode.ANY && !presetApplySnapshot.getItemSet().contains(((InvSpot) storageOverlayEntry).getSlot())) {
            return (InvSpot) storageOverlayEntry;
        } else {
            Iterable iterable = list;
            int idx = 0;
            Collection list3 = new ArrayList();
            int index = 0;
            for (Object item : iterable) {
                int index2 = ((Number) item).intValue();
                if (index2 >= 9) {
                    list3.add(item);
                }
            }
            Object collection = (List) list3;
            iterable = list;
            Collection collection2 = ((Collection) collection);
            idx = 0;
            list3 = new ArrayList();
            index = 0;
            for (Object item2 : iterable) {
                int index3 = ((Number) item2).intValue();
                if (index3 < 9) {
                    list3.add(item2);
                }
            }
            iterable = CollectionsKt.plus(collection2, (List) list3);
            idx = 0;
            Iterator it = iterable.iterator();
            collection = null;
            while (it.hasNext()) {
                label75: {
                    obj = it.next();
                    index = ((Number) obj).intValue();
                    if (!presetApplySnapshot.getItemSet().contains(index) && inventoryPreset.getSlotOrAny(index).getRule() == PresetSlotMatchMode.ANY && !set.contains(new InvSpot(index))) {
                        ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(list2, index);
                        if (orNull == null) {
                            orNull = ItemStack.EMPTY;
                        }
                        if (orNull.isEmpty()) {
                            flag = true;
                            break label75;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    collection = obj;
                    break;
                }
            }
            Object intVal = (collection);
            InvSpot invSpot;
            if (intVal != null) {
                idx = KotlinReflectBridge.unboxInt(intVal);
                invSpot = new InvSpot(idx);
            } else {
                invSpot = null;
            }
            return invSpot;
        }
    }

    private static final StorageOverlayEntry resolveContextForCacheMap(HashMap map, int idx) {
        StorageOverlayEntry storageOverlayEntry = (StorageOverlayEntry) map.get(idx);
        while (storageOverlayEntry instanceof InvSpot) {
            StorageOverlayEntry storageOverlayEntry2 = (StorageOverlayEntry) map.get(((InvSpot) storageOverlayEntry).getSlot());
            if (storageOverlayEntry2 == null) {
                break;
            }
            storageOverlayEntry = storageOverlayEntry2;
        }
        return storageOverlayEntry;
    }



}
