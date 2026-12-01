package zip.nebula.client.skyblock.menu;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StorageCacheStore;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.util.inventory.StoragePageNbtCodec;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class StoragePresetStore {

    public static final StoragePresetStore.Companion COMPANION = new StoragePresetStore.Companion(null);

    public final SnapshotStateMap observableMap = SnapshotStateKt.mutableStateMapOf();

    public final SnapshotStateMap primaryObservableMap = SnapshotStateKt.mutableStateMapOf();

    public final SnapshotStateList observableList = SnapshotStateKt.mutableStateListOf();

    public final SnapshotStateMap secondaryObservableMap = SnapshotStateKt.mutableStateMapOf();

    public final SnapshotStateMap alternateObservableMap = SnapshotStateKt.mutableStateMapOf();

    public final SnapshotStateList primaryObservableList = SnapshotStateKt.mutableStateListOf();

    public final SnapshotStateList secondaryObservableList = SnapshotStateKt.mutableStateListOf();

    public String text;

    public final MutableState uiState = ComposeStateUtils.mutableStateOf(null);

    public final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(null);

    public final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(false);

    public final SnapshotStateMap fallbackObservableMap = SnapshotStateKt.mutableStateMapOf();

    public final HashMap entryMap = new HashMap();

    public boolean enabled;


    private void processEnabled(boolean flag) {
        MutableState secondaryUiState2 = this.secondaryUiState;
        Boolean boolVal = flag;
        secondaryUiState2.setValue(boolVal);
    }

    private void updateText(String str) {
        MutableState primaryUiState2 = this.primaryUiState;
        primaryUiState2.setValue(str);
    }

    public final SnapshotStateMap getObservableMap() {
        return this.observableMap;
    }

    public static final void assignText(StoragePresetStore storagePresetStore, String str) {
        storagePresetStore.text = str;
    }

    public static void invokeWithDefaults(StoragePresetStore storagePresetStore, InventoryPreset inventoryPreset, String str, int idx, Object obj) {
        if ((idx & 2) != 0) {
            str = null;
        }
        storagePresetStore.processTarget(inventoryPreset, str);
    }

    public final void registerStoragePage(StoragePageKey storagePageKey, ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            this.primaryObservableMap.put(storagePageKey, stack.copyWithCount(1));
        } else {
            this.primaryObservableMap.remove(storagePageKey);
        }
        this.enabled = true;
    }

    public final PresetCategory resolveText(String str) {
        Iterable secondaryObservableList2 = this.secondaryObservableList;
        Iterator it = secondaryObservableList2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                PresetCategory presetCategory = (PresetCategory) item;
                if (!Objects.equals(presetCategory.getId(), str)) {
                    continue;
                }
                obj = item;
                break;
            }
        return (PresetCategory) obj;
    }

    public static final void processStoragePresetStore(StoragePresetStore storagePresetStore, String str) {
        storagePresetStore.updateText(str);
    }

    public final void processStoragePage(StoragePageKey storagePageKey, int idx, int index) {
        List list = (List) this.alternateObservableMap.get(storagePageKey);
        if (list != null) {
            List list2 = list;
            if (idx >= 0 && index >= 0) {
                List list3 = CollectionsKt.toMutableList(list2);
                while (list3.size() <= Math.max(idx, index)) {
                    list3.add(null);
                }
                PresetItemMatcher presetItemMatcher = (PresetItemMatcher) list3.get(idx);
                list3.set(idx, list3.get(index));
                list3.set(index, presetItemMatcher);
                this.alternateObservableMap.put(storagePageKey, list3);
                this.enabled = true;
            }
        }
    }

    public final void processKeybind(Keybind keybind, Function1 callback) {
        Iterator it = this.primaryObservableList.iterator();
        int idx = 0;
        while (it.hasNext()) {
            int index = idx++;
            InventoryPreset inventoryPreset = (InventoryPreset) it.next();
            Keybind key = inventoryPreset.getKey();
            if (((key != null) && (key.isKeybind(keybind))) && !(Boolean) callback.invoke(inventoryPreset)) {
                this.primaryObservableList.set(index, InventoryPreset.copyWithDefaults(inventoryPreset, null, null, null, null, null, false, null, 119, null));
            }
        }
        it = this.secondaryObservableList.iterator();
        idx = 0;
        while (it.hasNext()) {
            int index2 = idx++;
            PresetCategory presetCategory = (PresetCategory) it.next();
            Keybind key2 = presetCategory.getKey();
            if (((key2 != null) && (key2.isKeybind(keybind))) && !(Boolean) callback.invoke(presetCategory)) {
                this.secondaryObservableList.set(index2, PresetCategory.copyWithDefaults(presetCategory, null, null, null, false, 11, null));
            }
        }
        this.enabled = true;
    }

    public final String getText() {
        return this.text;
    }

    public final CompoundTag getCompoundTag() {
        CompoundTag compoundTag = new CompoundTag();
        CompoundTag compoundTag2 = new CompoundTag();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(this.observableMap.entrySet()))) {
            StoragePageKey key = (StoragePageKey) entry.getKey();
            String value = (String) entry.getValue();
            compoundTag2.putString(key.getShortCode(), value);
        }
        compoundTag.put("names", compoundTag2);
        CompoundTag compoundTag3 = new CompoundTag();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(this.primaryObservableMap.entrySet()))) {
            StoragePageKey key2 = (StoragePageKey) entry2.getKey();
            ItemStack value2 = (ItemStack) entry2.getValue();
            compoundTag3.put(key2.getShortCode(), StorageCacheStore.INSTANCE.resolveTagForItemStack(value2));
        }
        compoundTag.put("icons", compoundTag3);
        compoundTag.put("collapsed", StoragePageNbtCodec.encodePages(this.observableList));
        CompoundTag compoundTag4 = new CompoundTag();
        for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(this.secondaryObservableMap.entrySet()))) {
            StoragePageKey key3 = (StoragePageKey) entry3.getKey();
            StorageSortAction value3 = (StorageSortAction) entry3.getValue();
            compoundTag4.putString(key3.getShortCode(), value3.name());
        }
        compoundTag.put("modes", compoundTag4);
        CompoundTag compoundTag5 = new CompoundTag();
        for (Entry entry4 : ((Iterable<java.util.Map.Entry>)(this.alternateObservableMap.entrySet()))) {
            StoragePageKey key4 = (StoragePageKey) entry4.getKey();
            List value4 = (List) entry4.getValue();
            ListTag listTag = new ListTag();
            for (PresetItemMatcher presetItemMatcher : ((Iterable<PresetItemMatcher>)(value4))) {
                CompoundTag compoundTag6 = new CompoundTag();
                if (presetItemMatcher != null) {
                    compoundTag6.putString("mode", presetItemMatcher.getMatchMode().name());
                    compoundTag6.putString("value", presetItemMatcher.getMatchValue());
                    compoundTag6.put("display", StorageCacheStore.INSTANCE.resolveTagForItemStack(presetItemMatcher.getPreviewStack()));
                }
                listTag.add(compoundTag6);
            }
            compoundTag5.put(key4.getShortCode(), listTag);
        }
        compoundTag.put("layouts", compoundTag5);
        ListTag listTag2 = new ListTag();
        for (InventoryPreset inventoryPreset : ((Iterable<InventoryPreset>)(this.primaryObservableList))) {
            listTag2.add(InventoryPreset.COMPANION.toNbt(inventoryPreset));
        }
        compoundTag.put("presets", listTag2);
        CompoundTag compoundTag7 = new CompoundTag();
        for (Entry entry5 : ((Iterable<java.util.Map.Entry>)(this.fallbackObservableMap.entrySet()))) {
            String key5 = (String) entry5.getKey();
            StoragePageSpot value5 = (StoragePageSpot) entry5.getValue();
            CompoundTag compoundTag8 = new CompoundTag();
            compoundTag8.putString("page", value5.getKey().getShortCode());
            compoundTag8.putInt("index", value5.getIndex());
            compoundTag7.put(key5, compoundTag8);
        }
        compoundTag.put("origins", compoundTag7);
        ListTag listTag3 = new ListTag();
        for (Entry entry6 : ((Iterable<java.util.Map.Entry>)(this.entryMap.entrySet()))) {
            int idx = ((Number) entry6.getKey()).intValue();
            ItemStack value6 = (ItemStack) entry6.getValue();
            CompoundTag compoundTag9 = new CompoundTag();
            compoundTag9.putInt("slot", idx);
            compoundTag9.put("item", StorageCacheStore.INSTANCE.resolveTagForItemStack(value6));
            listTag3.add(compoundTag9);
        }
        compoundTag.put("leftovers", listTag3);
        compoundTag.putBoolean("pinCollapsed", this.isState());
        ListTag listTag4 = new ListTag();
        for (PresetCategory presetCategory : ((Iterable<PresetCategory>)(this.secondaryObservableList))) {
            listTag4.add(PresetCategory.COMPANION.toNbt(presetCategory));
        }
        compoundTag.put("categories", listTag4);
        if (this.text != null) {
            String text2 = this.text;
            compoundTag.putString("lastApplied", text2);
        }
        String textPrimary = this.getTextPrimary();
        if (textPrimary != null) {
            String str = textPrimary;
            compoundTag.putString("openCategory", str);
        }
        textPrimary = this.getTextAlt();
        if (textPrimary != null) {
            String text3 = textPrimary;
            compoundTag.putString("openPinCategory", text3);
        }
        return compoundTag;
    }

    public final String getTextAlt() {
        androidx.compose.runtime.State primaryUiState2 = this.primaryUiState;
        return (String) primaryUiState2.getValue();
    }

    public final StorageSortAction getNONEEnum(StoragePageKey storagePageKey) {
        StorageSortAction storageSortAction = (StorageSortAction) this.secondaryObservableMap.get(storagePageKey);
        if (storageSortAction == null) {
            storageSortAction = StorageSortAction.NONE;
        }
        return storageSortAction;
    }

    public final void applyText(String str) {
        this.updateText(str);
        this.enabled = true;
    }

    public final void processTarget() {
        this.processEnabled(!this.isState());
        this.enabled = true;
    }

    public final boolean isState() {
        androidx.compose.runtime.State secondaryUiState2 = this.secondaryUiState;
        return (Boolean) secondaryUiState2.getValue();
    }

    public final SnapshotStateMap getFallbackObservableMap() {
        return this.fallbackObservableMap;
    }

    public final SnapshotStateList getPrimaryObservableList() {
        return this.primaryObservableList;
    }

    public static final boolean isText(String str, InventoryPreset inventoryPreset) {
        return Objects.equals(inventoryPreset.getId(), str);
    }

    public final void applyItems(List list) {
        Iterable secondaryObservableList2 = this.secondaryObservableList;
        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(secondaryObservableList2, 10)), 16);
        Map map = new LinkedHashMap(idx);
        for (Object item : secondaryObservableList2) {
            PresetCategory presetCategory = (PresetCategory) item;
            map.put(presetCategory.getId(), item);
        }
        Map map2 = map;
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item2 : iterable) {
            String str = (String) item2;
            PresetCategory presetCategory2 = (PresetCategory) map2.get(str);
            if (presetCategory2 != null) {
                PresetCategory presetCategory3 = presetCategory2;
                list2.add(presetCategory3);
            }
        }
        List list3 = (List) list2;
        if (list3.size() == this.secondaryObservableList.size()) {
            this.secondaryObservableList.clear();
            CollectionsKt.addAll(this.secondaryObservableList, list3);
            this.enabled = true;
        }
    }

    public static final void processStoragePresetStoreAlt(StoragePresetStore storagePresetStore, boolean flag) {
        storagePresetStore.processEnabled(flag);
    }

    public final String getText(StoragePageKey storagePageKey) {
        String str = (String) this.observableMap.get(storagePageKey);
        if (str != null) {
            String text2 = str;
            str = !StringsKt.isBlank(text2) ? text2 : null;
            if (str != null) {
                return str;
            }
        }
        return storagePageKey.getDisplayName();
    }

    public final void processStoragePage(StoragePageKey storagePageKey, int idx) {
        List list = (List) this.alternateObservableMap.get(storagePageKey);
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        List list2 = list;
        if (!this.alternateObservableMap.containsKey(storagePageKey) || list2.size() < idx) {
            Map alternateObservableMap2 = this.alternateObservableMap;
            Collection collection = list2;
            int index = idx - list2.size();
            Collection collection2 = collection;
            ArrayList list3 = new ArrayList(index);
            for (int i = 0; i < index; i++) {
                list3.add(null);
            }
            List list4 = CollectionsKt.plus(collection2, list3);
            alternateObservableMap2.put(storagePageKey, list4);
            this.enabled = true;
        }
    }

    public final void setEnabled(boolean enabled2) {
        this.enabled = enabled2;
    }

    public final void applyTextPrimary(String str) {
        if (!Objects.equals(this.text, str)) {
            this.text = str;
            this.enabled = true;
        }
    }

    private void updateTextPrimary(String str) {
        MutableState uiState2 = this.uiState;
        uiState2.setValue(str);
    }

    public final void registerStoragePageAlt(StoragePageKey storagePageKey, String str) {
        if (StringsKt.isBlank(str)) {
            this.observableMap.remove(storagePageKey);
        } else {
            this.observableMap.put(storagePageKey, str);
        }
        this.enabled = true;
    }

    public final SnapshotStateMap getAlternateObservableMap() {
        return this.alternateObservableMap;
    }

    public final void registerTarget(PresetCategory presetCategory) {
        this.secondaryObservableList.add(presetCategory);
        this.enabled = true;
    }

    public final SnapshotStateList getSecondaryObservableList() {
        return this.secondaryObservableList;
    }

    public final void registerStoragePage(StoragePageKey storagePageKey, StorageSortAction storageSortAction, List list) {
        if (storageSortAction == StorageSortAction.NONE) {
            this.secondaryObservableMap.remove(storagePageKey);
        } else {
            this.secondaryObservableMap.put(storagePageKey, storageSortAction);
        }
        if (storageSortAction == StorageSortAction.AUTO_SORT && list != null) {
            this.processStoragePageAlt(storagePageKey, list);
        }
        this.enabled = true;
    }

    public final void registerStoragePage(StoragePageKey storagePageKey) {
        if (this.observableList.contains(storagePageKey)) {
            this.observableList.remove(storagePageKey);
        } else {
            this.observableList.add(storagePageKey);
        }
        this.enabled = true;
    }

    public final InventoryPreset resolveTextPrimary(String str) {
        Iterable primaryObservableList2 = this.primaryObservableList;
        Iterator it = primaryObservableList2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                InventoryPreset inventoryPreset = (InventoryPreset) item;
                if (!Objects.equals(inventoryPreset.getId(), str)) {
                    continue;
                }
                obj = item;
                break;
            }
        return (InventoryPreset) obj;
    }

    public final HashMap getEntryMap() {
        return this.entryMap;
    }

    public final void processStoragePageAlt(StoragePageKey storagePageKey, int idx, PresetItemMatcher presetItemMatcher) {
        List list = (List) this.alternateObservableMap.get(storagePageKey);
        if (list != null) {
            List list2 = list;
            if (idx >= 0) {
                List list3 = CollectionsKt.toMutableList(list2);
                while (list3.size() <= idx) {
                    list3.add(null);
                }
                list3.set(idx, presetItemMatcher);
                this.alternateObservableMap.put(storagePageKey, list3);
                this.enabled = true;
            }
        }
    }

    public final void resetState() {
        if (!this.entryMap.isEmpty()) {
            this.entryMap.clear();
            this.enabled = true;
        }
    }

    public final void processStoragePageAlt(StoragePageKey storagePageKey, List list) {
        Map alternateObservableMap2 = this.alternateObservableMap;
        Iterable iterable = list;
        PresetItemMatcher.Companion COMPANION2 = PresetItemMatcher.COMPANION;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            ItemStack stack = (ItemStack) item;
            list2.add(COMPANION2.fromBestKey(stack));
        }
        List list3 = (List) list2;
        alternateObservableMap2.put(storagePageKey, list3);
        this.enabled = true;
    }

    public final SnapshotStateList getObservableList() {
        return this.observableList;
    }

    public final void registerText(String str, StoragePageSpot storagePageSpot) {
        if (str.length() != 0 && !Objects.equals(this.fallbackObservableMap.get(str), storagePageSpot)) {
            this.fallbackObservableMap.put(str, storagePageSpot);
            this.enabled = true;
        }
    }

    public final void applyItemsPrimary(List list) {
        Iterable iterable = CollectionsKt.withIndex(this.primaryObservableList);
        Collection list2 = new ArrayList();
        int idx = 0;
        for (Object item : iterable) {
            IndexedValue indexed = (IndexedValue) item;
            if (list.contains(((InventoryPreset) indexed.getValue()).getId())) {
                list2.add(item);
            }
        }
        iterable = (List) list2;
        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        idx = 0;
        for (Object item2 : iterable) {
            IndexedValue indexed2 = (IndexedValue) item2;
            list2.add(indexed2.getIndex());
        }
        List list3 = (List) list2;
        Iterable primaryObservableList2 = this.primaryObservableList;
        int index = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(primaryObservableList2, 10)), 16);
        Map map = new LinkedHashMap(index);
        for (Object item3 : primaryObservableList2) {
            InventoryPreset inventoryPreset = (InventoryPreset) item3;
            map.put(inventoryPreset.getId(), item3);
        }
        Map map2 = map;
        Iterable iterable2 = list;
        Collection list4 = new ArrayList();
        for (Object item4 : iterable2) {
            String str = (String) item4;
            InventoryPreset inventoryPreset2 = (InventoryPreset) map2.get(str);
            if (inventoryPreset2 != null) {
                InventoryPreset inventoryPreset3 = inventoryPreset2;
                list4.add(inventoryPreset3);
            }
        }
        List list5 = (List) list4;
        if (list5.size() == list3.size()) {
            for (Pair pair : ((Iterable<kotlin.Pair>)(CollectionsKt.zip(list3, list5)))) {
                idx = ((Number) pair.component1()).intValue();
                InventoryPreset inventoryPreset4 = (InventoryPreset) pair.component2();
                this.primaryObservableList.set(idx, inventoryPreset4);
            }
            this.enabled = true;
        }
    }

    public final void processText(String str, Function1 callback) {
        List primaryObservableList2 = this.primaryObservableList;
        int idx = 0;
        Iterator it = primaryObservableList2.iterator();
        int index;
        index = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            InventoryPreset inventoryPreset = (InventoryPreset) obj;
            if (Objects.equals(inventoryPreset.getId(), str)) {
                index = idx;
                break;
            }
            idx++;
        }
        int index2 = index;
        if (index2 >= 0) {
            this.primaryObservableList.set(index2, callback.invoke(this.primaryObservableList.get(index2)));
            this.enabled = true;
        }
    }

    public final void applyTextSecondary(String str) {
        if (CollectionsKt.removeAll(this.secondaryObservableList, ((kotlin.jvm.functions.Function1) presetCategory -> StoragePresetStore.isTextAlt(str, (PresetCategory) presetCategory)))) {
            Iterator it = this.primaryObservableList.iterator();
            int idx = 0;
            while (it.hasNext()) {
                int index = idx++;
                InventoryPreset inventoryPreset = (InventoryPreset) it.next();
                if (Objects.equals(inventoryPreset.getCategory(), str)) {
                    this.primaryObservableList.set(index, InventoryPreset.copyWithDefaults(inventoryPreset, null, null, null, null, null, false, null, 63, null));
                }
            }
            if (Objects.equals(this.getTextPrimary(), str)) {
                this.updateTextPrimary(null);
            }
            if (Objects.equals(this.getTextAlt(), str)) {
                this.updateText(null);
            }
            this.enabled = true;
        }
    }

    public final String getTextPrimary() {
        androidx.compose.runtime.State uiState2 = this.uiState;
        return (String) uiState2.getValue();
    }

    public final void applyTextAlternate(String str) {
        if (CollectionsKt.removeAll(this.primaryObservableList, ((kotlin.jvm.functions.Function1) inventoryPreset -> StoragePresetStore.isText(str, (InventoryPreset) inventoryPreset)))) {
            this.enabled = true;
        }
    }

    public final void applyTextFallback(String str) {
        this.updateTextPrimary(str);
        this.enabled = true;
    }

    public final void applyLookupMap(Map map) {
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            int idx = ((Number) entry.getKey()).intValue();
            ItemStack value = (ItemStack) entry.getValue();
            this.entryMap.put(idx, value.copy());
        }
        this.enabled = true;
    }

    public final SnapshotStateMap getSecondaryObservableMap() {
        return this.secondaryObservableMap;
    }

    public final void processTarget(InventoryPreset inventoryPreset, String str) {
        List primaryObservableList2 = this.primaryObservableList;
        int idx = 0;
        Iterator it = primaryObservableList2.iterator();
        int index;
        index = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            InventoryPreset inventoryPreset2 = (InventoryPreset) obj;
            if (Objects.equals(inventoryPreset2.getId(), str)) {
                index = idx;
                break;
            }
            idx++;
        }
        int index2 = index;
        if (index2 < 0) {
            this.primaryObservableList.add(inventoryPreset);
        } else {
            this.primaryObservableList.add(index2 + 1, inventoryPreset);
        }
        this.enabled = true;
    }

    public final List resolveItems(String str) {
        Iterable primaryObservableList2 = this.primaryObservableList;
        Collection list = new ArrayList();
        for (Object item : primaryObservableList2) {
            InventoryPreset inventoryPreset = (InventoryPreset) item;
            if (Objects.equals(inventoryPreset.getCategory(), str)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    public final void processTextPrimary(String str, Function1 callback) {
        List secondaryObservableList2 = this.secondaryObservableList;
        int idx = 0;
        Iterator it = secondaryObservableList2.iterator();
        int index;
        index = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            PresetCategory presetCategory = (PresetCategory) obj;
            if (Objects.equals(presetCategory.getId(), str)) {
                index = idx;
                break;
            }
            idx++;
        }
        int index2 = index;
        if (index2 >= 0) {
            this.secondaryObservableList.set(index2, callback.invoke(this.secondaryObservableList.get(index2)));
            this.enabled = true;
        }
    }

    public static final boolean isTextAlt(String str, PresetCategory presetCategory) {
        return Objects.equals(presetCategory.getId(), str);
    }

    public final boolean isEnabled() {
        return this.enabled;
    }

    public static final void processStoragePresetStorePrimary(StoragePresetStore storagePresetStore, String str) {
        storagePresetStore.updateTextPrimary(str);
    }

    public final SnapshotStateMap getPrimaryObservableMap() {
        return this.primaryObservableMap;
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final StoragePresetStore resolveNames(CompoundTag compoundTag) {
            StoragePresetStore storagePresetStore = new StoragePresetStore();
            Object orNull = OptionalsKt.getOrNull(compoundTag.getCompound("names"));
            if (orNull != null) {
                CompoundTag compoundTag2 = ((CompoundTag) orNull);
                for (String key : compoundTag2.keySet()) {
                    StoragePageKey storagePageKey = StoragePageKey.COMPANION.parse(key);
                    if (storagePageKey != null) {
                        StoragePageKey storagePageKey2 = storagePageKey;
                        String orNull2 = (String) OptionalsKt.getOrNull(compoundTag2.getString(key));
                        if (orNull2 != null) {
                            String str = orNull2;
                            storagePresetStore.getObservableMap().put(storagePageKey2, str);
                        }
                    }
                }
            }
            orNull = OptionalsKt.getOrNull(compoundTag.getCompound("icons"));
            if (orNull != null) {
                CompoundTag compoundTag3 = ((CompoundTag) orNull);
                for (String key2 : compoundTag3.keySet()) {
                    StoragePageKey storagePageKey3 = StoragePageKey.COMPANION.parse(key2);
                    if (storagePageKey3 != null) {
                        StoragePageKey storagePageKey4 = storagePageKey3;
                        ItemStack stack = StorageCacheStore.INSTANCE.resolveItemStackForTag(compoundTag3.get(key2));
                        if (!stack.isEmpty()) {
                            storagePresetStore.getPrimaryObservableMap().put(storagePageKey4, stack);
                        }
                    }
                }
            }
            Iterable iterable = StoragePageNbtCodec.decodePages(compoundTag, "collapsed");
            for (Object item : iterable) {
                StoragePageKey storagePageKey5 = (StoragePageKey) item;
                if (!storagePresetStore.getObservableList().contains(storagePageKey5)) {
                    storagePresetStore.getObservableList().add(storagePageKey5);
                }
            }
            orNull = OptionalsKt.getOrNull(compoundTag.getCompound("modes"));
            if (orNull != null) {
                CompoundTag compoundTag4 = ((CompoundTag) orNull);
                for (String key3 : compoundTag4.keySet()) {
                    StoragePageKey storagePageKey6 = StoragePageKey.COMPANION.parse(key3);
                    if (storagePageKey6 != null) {
                        StoragePageKey storagePageKey7 = storagePageKey6;
                        String orNull3 = (String) OptionalsKt.getOrNull(compoundTag4.getString(key3));
                        if (orNull3 != null) {
                            String text2 = orNull3;
                            Iterable entries = StorageSortAction.getEntries();
                            Iterator it = entries.iterator();
                            orNull = null;
                            while (it.hasNext()) {
                                Object obj = it.next();
                                StorageSortAction storageSortAction = (StorageSortAction) obj;
                                if (Objects.equals(storageSortAction.name(), text2)) {
                                    orNull = obj;
                                    break;
                                }
                            }
                            Object storageSortAction2 = (orNull);
                            if ((StorageSortAction)(orNull) != null) {
                                StorageSortAction storageSortAction3 = ((StorageSortAction) storageSortAction2);
                                if (storageSortAction3 != StorageSortAction.NONE) {
                                    storagePresetStore.getSecondaryObservableMap().put(storagePageKey7, storageSortAction3);
                                }
                            }
                        }
                    }
                }
            }
            orNull = OptionalsKt.getOrNull(compoundTag.getCompound("layouts"));
            if (orNull != null) {
                CompoundTag compoundTag5 = ((CompoundTag) orNull);
                for (String key4 : compoundTag5.keySet()) {
                    StoragePageKey storagePageKey8 = StoragePageKey.COMPANION.parse(key4);
                    if (storagePageKey8 != null) {
                        StoragePageKey storagePageKey9 = storagePageKey8;
                        Map alternateObservableMap2 = storagePresetStore.getAlternateObservableMap();
                        Iterable listOrEmpty = compoundTag5.getListOrEmpty(key4);
                        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(listOrEmpty, 10));
                        for (Object item2 : listOrEmpty) {
                            Tag tag = (Tag) item2;
                            orNull = tag instanceof CompoundTag ? tag : null;
                            PresetItemMatcher presetItemMatcher;
                            if (!(tag instanceof CompoundTag)) {
                                presetItemMatcher = null;
                            } else {
                                label339: {
                                    CompoundTag compoundTag6 = ((CompoundTag) orNull);
                                    String orNull4 = (String) OptionalsKt.getOrNull(compoundTag6.getString("mode"));
                                    if (orNull4 != null) {
                                        String text3 = orNull4;
                                        Iterable entries2 = ItemIdentifierType.getEntries();
                                        Iterator it2 = entries2.iterator();
                                        orNull = null;
                                        while (it2.hasNext()) {
                                            Object item3 = it2.next();
                                            ItemIdentifierType itemIdentifierType = (ItemIdentifierType) item3;
                                            if (Objects.equals(itemIdentifierType.name(), text3)) {
                                                orNull = item3;
                                                break;
                                            }
                                        }
                                        Object itemIdentifierType2 = (orNull);
                                        if ((ItemIdentifierType)(orNull) != null) {
                                            ItemIdentifierType itemIdentifierType3 = ((ItemIdentifierType) itemIdentifierType2);
                                            String orNull5 = (String) OptionalsKt.getOrNull(compoundTag6.getString("value"));
                                            if (orNull5 == null) {
                                                presetItemMatcher = null;
                                            } else {
                                                String text4 = orNull5;
                                                presetItemMatcher = new PresetItemMatcher(itemIdentifierType3, text4, StorageCacheStore.INSTANCE.resolveItemStackForTag(compoundTag6.get("display")));
                                            }
                                            break label339;
                                        }
                                    }
                                    presetItemMatcher = null;
                                }
                            }
                            list.add(presetItemMatcher);
                        }
                        List list2 = (List) list;
                        alternateObservableMap2.put(storagePageKey9, list2);
                    }
                }
            }
            for (Tag tag2 : compoundTag.getListOrEmpty("presets")) {
                orNull = tag2 instanceof CompoundTag ? tag2 : null;
                if (tag2 instanceof CompoundTag) {
                    CompoundTag compoundTag7 = ((CompoundTag) orNull);
                    InventoryPreset.Companion COMPANION2 = InventoryPreset.COMPANION;
                    InventoryPreset inventoryPreset = COMPANION2.fromNbt(compoundTag7);
                    if (inventoryPreset != null) {
                        InventoryPreset inventoryPreset2 = inventoryPreset;
                        Iterable primaryObservableList2 = storagePresetStore.getPrimaryObservableList();
                        boolean matched;
                        if (primaryObservableList2 instanceof Collection && ((Collection) primaryObservableList2).isEmpty()) {
                            matched = true;
                        } else {
                            Iterator it3 = primaryObservableList2.iterator();
                            matched = true;
                            while (it3.hasNext()) {
                                Object item4 = it3.next();
                                InventoryPreset inventoryPreset3 = (InventoryPreset) item4;
                                if (Objects.equals(inventoryPreset3.getId(), inventoryPreset2.getId())) {
                                    matched = false;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            storagePresetStore.getPrimaryObservableList().add(inventoryPreset2);
                        }
                    }
                }
            }
            StoragePresetStore.processStoragePresetStoreAlt(storagePresetStore, compoundTag.getBooleanOr("pinCollapsed", false));
            for (Tag tag3 : compoundTag.getListOrEmpty("categories")) {
                orNull = tag3 instanceof CompoundTag ? tag3 : null;
                if (tag3 instanceof CompoundTag) {
                    CompoundTag compoundTag8 = ((CompoundTag) orNull);
                    PresetCategory.Companion COMPANION3 = PresetCategory.COMPANION;
                    PresetCategory presetCategory = COMPANION3.fromNbt(compoundTag8);
                    if (presetCategory != null) {
                        PresetCategory presetCategory2 = presetCategory;
                        Iterable secondaryObservableList2 = storagePresetStore.getSecondaryObservableList();
                        boolean matched2;
                        if (secondaryObservableList2 instanceof Collection && ((Collection) secondaryObservableList2).isEmpty()) {
                            matched2 = true;
                        } else {
                            Iterator it4 = secondaryObservableList2.iterator();
                            matched2 = true;
                            while (it4.hasNext()) {
                                Object item5 = it4.next();
                                PresetCategory presetCategory3 = (PresetCategory) item5;
                                if (Objects.equals(presetCategory3.getId(), presetCategory2.getId())) {
                                    matched2 = false;
                                    break;
                                }
                            }
                        }
                        if (matched2) {
                            storagePresetStore.getSecondaryObservableList().add(presetCategory2);
                        }
                    }
                }
            }
            StoragePresetStore.assignText(storagePresetStore, (String) OptionalsKt.getOrNull(compoundTag.getString("lastApplied")));
            StoragePresetStore storagePresetStore2 = storagePresetStore;
            String orNull6 = (String) OptionalsKt.getOrNull(compoundTag.getString("openCategory"));
            if (orNull6 != null) {
                String text5 = orNull6;
                String text6 = text5;
                Iterable secondaryObservableList3 = storagePresetStore.getSecondaryObservableList();
                boolean matched3;
                if (secondaryObservableList3 instanceof Collection && ((Collection) secondaryObservableList3).isEmpty()) {
                    matched3 = false;
                } else {
                    Iterator it5 = secondaryObservableList3.iterator();
                    matched3 = false;
                    while (it5.hasNext()) {
                        Object item6 = it5.next();
                        PresetCategory presetCategory4 = (PresetCategory) item6;
                        if (Objects.equals(presetCategory4.getId(), text6)) {
                            matched3 = true;
                            break;
                        }
                    }
                }
                boolean matched4 = matched3;
                storagePresetStore2 = storagePresetStore;
                orNull6 = matched4 ? text5 : null;
            } else {
                orNull6 = null;
            }
            StoragePresetStore.processStoragePresetStorePrimary(storagePresetStore2, orNull6);
            StoragePresetStore storagePresetStore3 = storagePresetStore;
            orNull6 = (String) OptionalsKt.getOrNull(compoundTag.getString("openPinCategory"));
            if (orNull6 != null) {
                String text7 = orNull6;
                String text8 = text7;
                Iterable secondaryObservableList4 = storagePresetStore.getSecondaryObservableList();
                boolean matched5;
                if (secondaryObservableList4 instanceof Collection && ((Collection) secondaryObservableList4).isEmpty()) {
                    matched5 = false;
                } else {
                    Iterator it6 = secondaryObservableList4.iterator();
                    matched5 = false;
                    while (it6.hasNext()) {
                        Object item7 = it6.next();
                        PresetCategory presetCategory5 = (PresetCategory) item7;
                        if (Objects.equals(presetCategory5.getId(), text8)) {
                            matched5 = true;
                            break;
                        }
                    }
                }
                boolean matched6 = matched5;
                storagePresetStore3 = storagePresetStore;
                orNull6 = matched6 ? text7 : null;
            } else {
                orNull6 = null;
            }
            StoragePresetStore.processStoragePresetStore(storagePresetStore3, orNull6);
            orNull = OptionalsKt.getOrNull(compoundTag.getCompound("origins"));
            if (orNull != null) {
                CompoundTag compoundTag9 = ((CompoundTag) orNull);
                for (String key5 : compoundTag9.keySet()) {
                    orNull = OptionalsKt.getOrNull(compoundTag9.getCompound(key5));
                    if (orNull != null) {
                        CompoundTag compoundTag10 = ((CompoundTag) orNull);
                        String orNull7 = (String) OptionalsKt.getOrNull(compoundTag10.getString("page"));
                        if (orNull7 != null) {
                            String text9 = orNull7;
                            StoragePageKey.Companion COMPANION4 = StoragePageKey.COMPANION;
                            StoragePageKey storagePageKey10 = COMPANION4.parse(text9);
                            if (storagePageKey10 != null) {
                                StoragePageKey storagePageKey11 = storagePageKey10;
                                storagePresetStore.getFallbackObservableMap().put(key5, new StoragePageSpot(storagePageKey11, compoundTag10.getIntOr("index", 0)));
                            }
                        }
                    }
                }
            }
            for (Tag tag4 : compoundTag.getListOrEmpty("leftovers")) {
                orNull = tag4 instanceof CompoundTag ? tag4 : null;
                if (tag4 instanceof CompoundTag) {
                    CompoundTag compoundTag11 = ((CompoundTag) orNull);
                    int intOr = compoundTag11.getIntOr("slot", -1);
                    ItemStack stack2 = StorageCacheStore.INSTANCE.resolveItemStackForTag(compoundTag11.get("item"));
                    if (((0 <= intOr) && (intOr < 36)) && !stack2.isEmpty()) {
                        storagePresetStore.getEntryMap().put(intOr, stack2);
                    }
                }
            }
            return storagePresetStore;
        }
    }
}
