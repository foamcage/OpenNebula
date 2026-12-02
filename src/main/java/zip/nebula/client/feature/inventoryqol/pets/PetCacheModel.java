package zip.nebula.client.feature.inventoryqol.pets;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.IntRange;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.pet.PetMenuParser;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class PetCacheModel {

    public static final PetCacheModel.Companion COMPANION = new PetCacheModel.Companion(null);

    public final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();

    public final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);

    public final SnapshotStateList stateList = SnapshotStateKt.mutableStateListOf();

    public final MutableState uiState = ComposeStateUtils.mutableStateOf(false);

    public final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(false);

    public final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf(null);

    public final MutableState uiStateFallback = ComposeStateUtils.mutableStateOf(null);

    public boolean enabled;

    public static final int COUNT = 8;

    public final SkyBlockPet resolveContextForLabel(String str) {
        Object obj = null;
        SkyBlockPet skyBlockPet;
        if (str == null) {
            skyBlockPet = null;
        } else {
            Iterator it = this.snapshotStateMap.values().iterator();
            skyBlockPet = null;
            while (it.hasNext()) {
                List list = (List) it.next();
                Iterable iterable = list;
                Iterator it2 = iterable.iterator();
                obj = null;
                while (it2.hasNext()) {
                    Object item = it2.next();
                    SkyBlockPet skyBlockPet2 = (SkyBlockPet) item;
                    if (Objects.equals(skyBlockPet2.getUniqueId(), str)) {
                        obj = item;
                        break;
                    }
                }
                SkyBlockPet skyBlockPet3 = (SkyBlockPet) obj;
                if (skyBlockPet3 != null) {
                    skyBlockPet = skyBlockPet3;
                    break;
                }
            }
        }
        return skyBlockPet;
    }

    public final int getCountState() {
        IntState countState2 = this.countState;
        return countState2.getIntValue();
    }

    public static final boolean matchesCount(int idx, int index) {
        return index == idx;
    }

    private void updateState() {
        if (!this.isUiState() && this.isReady() && this.getUiStateFallback() != null) {
            this.setUiState(true);
            this.enabled = true;
        }
    }

    private boolean canHandlePetCacheStatus(PetCacheStatus petCacheStatus, PetCacheStatus petCacheStatus2) {
        if (petCacheStatus.isEnabled() == petCacheStatus2.isEnabled() && Objects.equals(petCacheStatus.getLabel(), petCacheStatus2.getLabel())) {
            SkyBlockPet context = petCacheStatus.getContext();
            String str = context != null ? context.getUniqueId() : null;
            SkyBlockPet context2 = petCacheStatus2.getContext();
            if (Objects.equals(str, context2 != null ? context2.getUniqueId() : null)) {
                return true;
            }
        }
        return false;
    }

    public final boolean isUiStatePrimary() {
        androidx.compose.runtime.State uiStatePrimary2 = this.uiStatePrimary;
        return (Boolean) uiStatePrimary2.getValue();
    }

    public final boolean isReady() {
        if (this.getCountState() > 0) {
            Iterable intRange = new IntRange(1, this.getCountState());
            boolean flag;
            if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                flag = true;
            } else {
                Iterator it = intRange.iterator();
                flag = true;
                while (it.hasNext()) {
                    int idx = ((IntIterator) it).nextInt();
                    if (!this.stateList.contains(idx)) {
                        flag = false;
                        break;
                    }
                }
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public final void setUiStatePrimary(boolean flag) {
        MutableState uiStatePrimary2 = this.uiStatePrimary;
        Boolean boolVal = flag;
        uiStatePrimary2.setValue(boolVal);
    }

    public final List getUiStateFallback() {
        androidx.compose.runtime.State uiStateFallback2 = this.uiStateFallback;
        return (List) uiStateFallback2.getValue();
    }

    public final void applyItems(List list) {
        label34: {
            List uiStateFallback2 = this.getUiStateFallback();
            if (uiStateFallback2 != null) {
                Iterable indices = CollectionsKt.getIndices(uiStateFallback2);
                boolean flag;
                if (indices instanceof Collection && ((Collection) indices).isEmpty()) {
                    flag = true;
                } else {
                    Iterator it = indices.iterator();
                    flag = true;
                    while (it.hasNext()) {
                        int idx = ((IntIterator) it).nextInt();
                        if (!this.canHandlePetCacheStatus((PetCacheStatus) uiStateFallback2.get(idx), (PetCacheStatus) list.get(idx))) {
                            flag = false;
                            break;
                        }
                    }
                }
                if (flag) {
                    break label34;
                }
            }
            this.setUiStateFallback(list);
            this.enabled = true;
        }
        this.updateState();
    }

    public final boolean isEnabled() {
        return this.enabled;
    }

    public final CompoundTag getCompoundTag() {
        RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("pages", this.getCountState());
        compoundTag.putIntArray("seen", CollectionsKt.toIntArray(this.stateList));
        compoundTag.putBoolean("complete", this.isUiState());
        String uiStateSecondary2 = this.getUiStateSecondary();
        if (uiStateSecondary2 != null) {
            String str = uiStateSecondary2;
            compoundTag.putString("active", str);
        }
        ListTag listTag = new ListTag();
        Iterator it = CollectionsKt.sorted(this.snapshotStateMap.keySet()).iterator();
        while (it.hasNext()) {
            int idx = ((Number) it.next()).intValue();
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.putInt("page", idx);
            ListTag listTag2 = new ListTag();
            List list = (List) this.snapshotStateMap.get(idx);
            if (list == null) {
                list = CollectionsKt.emptyList();
            }
            for (SkyBlockPet skyBlockPet : ((Iterable<SkyBlockPet>)(list))) {
                listTag2.add(resolveTagForRegistryOps(registryOps, skyBlockPet.getItemStack()));
            }
            compoundTag2.put("pets", listTag2);
            listTag.add(compoundTag2);
        }
        compoundTag.put("pageList", listTag);
        List uiStateFallback2 = this.getUiStateFallback();
        if (uiStateFallback2 != null) {
            List list2 = uiStateFallback2;
            ListTag listTag3 = new ListTag();
            for (PetCacheStatus petCacheStatus : ((Iterable<PetCacheStatus>)(list2))) {
                CompoundTag compoundTag3 = new CompoundTag();
                compoundTag3.putBoolean("active", petCacheStatus.isEnabled());
                compoundTag3.putString("percent", petCacheStatus.getLabel());
                SkyBlockPet context = petCacheStatus.getContext();
                if (context != null) {
                    SkyBlockPet skyBlockPet2 = context;
                    compoundTag3.put("pet", resolveTagForRegistryOps(registryOps, skyBlockPet2.getItemStack()));
                }
                listTag3.add(compoundTag3);
            }
            compoundTag.put("shares", listTag3);
        }
        return compoundTag;
    }

    public final void setUiStateSecondary(String str) {
        MutableState uiStateSecondary2 = this.uiStateSecondary;
        uiStateSecondary2.setValue(str);
    }

    public final String getUiStateSecondary() {
        androidx.compose.runtime.State uiStateSecondary2 = this.uiStateSecondary;
        return (String) uiStateSecondary2.getValue();
    }

    public final SnapshotStateList getStateList() {
        return this.stateList;
    }

    public final SnapshotStateMap getSnapshotStateMap() {
        return this.snapshotStateMap;
    }

    public final void setEnabled(boolean enabled2) {
        this.enabled = enabled2;
    }

    public final void setUiState(boolean flag) {
        MutableState uiState2 = this.uiState;
        Boolean boolVal = flag;
        uiState2.setValue(boolVal);
    }

    public final void applyLabel(String str) {
        if (!Objects.equals(this.getUiStateSecondary(), str)) {
            this.setUiStateSecondary(str);
            this.setUiStatePrimary(false);
            this.enabled = true;
        }
    }

    public final List getItems() {
        Iterable iterable = CollectionsKt.sorted(this.snapshotStateMap.keySet());
        Collection list = new ArrayList();
        for (Object item : iterable) {
            int idx = ((Number) item).intValue();
            List list2 = (List) this.snapshotStateMap.get(idx);
            if (list2 == null) {
                list2 = CollectionsKt.emptyList();
            }
            Iterable iterable2 = list2;
            CollectionsKt.addAll(list, iterable2);
        }
        return (List) list;
    }

    public final boolean isUiState() {
        androidx.compose.runtime.State uiState2 = this.uiState;
        return (Boolean) uiState2.getValue();
    }

    public final Integer resolveIndexForLabel(String str) {
        Iterable entries = this.snapshotStateMap.entrySet();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item = it.next();
            Entry entry = (Entry) item;
            List value = (List) entry.getValue();
            Iterable iterable = value;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it2 = iterable.iterator();
                flag = false;
                while (it2.hasNext()) {
                    Object item2 = it2.next();
                    SkyBlockPet skyBlockPet = (SkyBlockPet) item2;
                    if (Objects.equals(skyBlockPet.getUniqueId(), str)) {
                        flag = true;
                        break;
                    }
                }
            }
            if (flag) {
                obj = item;
                break;
            }
        }
        return (Entry) obj != null ? (Integer) ((Entry) obj).getKey() : null;
    }

    public final void applyCount(int idx, int offset, List list) {
        List list2 = (List) this.snapshotStateMap.get(idx);
        if (this.getCountState() != offset) {
            this.enabled = true;
        }
        this.setCountState(offset);
        if (list2 != null) {
            Iterable iterable = list2;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                SkyBlockPet skyBlockPet = (SkyBlockPet) item;
                list3.add(skyBlockPet.getUniqueId());
            }
            List list4 = (List) list3;
            iterable = list;
            List list5 = list4;
            list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item2 : iterable) {
                SkyBlockPet skyBlockPet2 = (SkyBlockPet) item2;
                list3.add(skyBlockPet2.getUniqueId());
            }
            if (!Objects.equals(list5, (List) list3)) {
                CollectionsKt.retainAll(this.stateList, ((kotlin.jvm.functions.Function1) number -> PetCacheModel.matchesCount(idx, KotlinReflectBridge.unboxInt(number))));
            }
        }
        Iterable iterable2 = list;
        Collection set = new HashSet();
        int index = 0;
        for (Object item3 : iterable2) {
            SkyBlockPet skyBlockPet3 = (SkyBlockPet) item3;
            set.add(skyBlockPet3.getUniqueId());
        }
        HashSet set2 = (HashSet) set;
        for (Pair pair : ((Iterable<kotlin.Pair>)(MapsKt.toList(this.snapshotStateMap)))) {
            index = ((Number) pair.component1()).intValue();
            List list6 = (List) pair.component2();
            if (index != idx) {
                Iterable iterable3 = list6;
                boolean matched;
                if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it = iterable3.iterator();
                    matched = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        SkyBlockPet skyBlockPet4 = (SkyBlockPet) obj;
                        if (set2.contains(skyBlockPet4.getUniqueId())) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    Map snapshotStateMap2 = this.snapshotStateMap;
                    Integer intVal = index;
                    Iterable iterable4 = list6;
                    Collection list7 = new ArrayList();
                    for (Object item4 : iterable4) {
                        SkyBlockPet skyBlockPet5 = (SkyBlockPet) item4;
                        if (!set2.contains(skyBlockPet5.getUniqueId())) {
                            list7.add(item4);
                        }
                    }
                    List list8 = (List) list7;
                    snapshotStateMap2.put(intVal, list8);
                }
            }
        }
        label151: {
            if (list2 != null && list2.size() == list.size()) {
                iterable2 = CollectionsKt.getIndices(list2);
                boolean matched2;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    matched2 = false;
                } else {
                    label215: {
                        Iterator it2 = iterable2.iterator();
                        while (it2.hasNext()) {
                            int index2 = ((IntIterator) it2).nextInt();
                            if (!((SkyBlockPet) list2.get(index2)).hasSameStateAs((SkyBlockPet) list.get(index2))) {
                                matched2 = true;
                                break label215;
                            }
                        }
                        matched2 = false;
                    }
                }
                if (!matched2) {
                    break label151;
                }
            }
            this.snapshotStateMap.put(idx, list);
            this.enabled = true;
        }
        if (!this.stateList.contains(idx)) {
            this.stateList.add(idx);
        }
        Iterable iterable5 = list;
        Iterator it3 = iterable5.iterator();
        Object item7;
        item7 = null;
        while (it3.hasNext()) {
                Object item8 = it3.next();
                SkyBlockPet skyBlockPet6 = (SkyBlockPet) item8;
                if (!skyBlockPet6.isActive()) {
                    continue;
                }
                item7 = item8;
                break;
            }
        SkyBlockPet skyBlockPet7 = (SkyBlockPet) item7;
        if (skyBlockPet7 != null) {
            this.applyLabel(skyBlockPet7.getUniqueId());
        } else if (this.getUiStateSecondary() != null && CollectionsKt.contains(set2, this.getUiStateSecondary())) {
            this.applyLabel(null);
        }
        Iterable keys = this.snapshotStateMap.keySet();
        Collection list9 = new ArrayList();
        int index3 = 0;
        for (Object item5 : keys) {
            int index4 = ((Number) item5).intValue();
            if (index4 > offset) {
                list9.add(item5);
            }
        }
        Iterable iterable6 = (List) list9;
        for (Object item6 : iterable6) {
            index3 = ((Number) item6).intValue();
            this.snapshotStateMap.remove(index3);
        }
        CollectionsKt.removeAll(this.stateList, ((kotlin.jvm.functions.Function1) number -> PetCacheModel.matchesCountPrimary(offset, KotlinReflectBridge.unboxInt(number))));
        this.updateState();
    }

    public static final boolean matchesCountPrimary(int idx, int index) {
        return index > idx;
    }

    private static final Tag resolveTagForRegistryOps(RegistryOps registryOps, ItemStack stack) {
        Tag orNull = (Tag) OptionalsKt.getOrNull(ItemStack.CODEC.encodeStart(registryOps, stack).result());
        if (orNull == null) {
            orNull = new CompoundTag();
        }
        return orNull;
    }

    public final void setCountState(int idx) {
        MutableIntState countState2 = this.countState;
        countState2.setIntValue(idx);
    }

    public final void setUiStateFallback(List list) {
        MutableState uiStateFallback2 = this.uiStateFallback;
        uiStateFallback2.setValue(list);
    }

    public static final class Companion {

        public final PetCacheModel computePetCacheModel(CompoundTag compoundTag) {
            RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
            PetCacheModel petCacheModel = new PetCacheModel();
            petCacheModel.setCountState(compoundTag.getIntOr("pages", 0));
            int[] orNull = (int[]) OptionalsKt.getOrNull(compoundTag.getIntArray("seen"));
            if (orNull != null) {
                List list = ArraysKt.distinct(orNull);
                if (list != null) {
                    Iterable iterable = list;
                    for (Object item : iterable) {
                        int idx = ((Number) item).intValue();
                        petCacheModel.getStateList().add(idx);
                    }
                }
            }
            petCacheModel.setUiStateSecondary((String) OptionalsKt.getOrNull(compoundTag.getString("active")));
            for (Tag tag : compoundTag.getListOrEmpty("pageList")) {
                CompoundTag compoundTag2 = tag instanceof CompoundTag ? (CompoundTag) tag : null;
                if (tag instanceof CompoundTag) {
                    CompoundTag compoundTag3 = compoundTag2;
                    Map snapshotStateMap2 = petCacheModel.getSnapshotStateMap();
                    Integer intOr = compoundTag3.getIntOr("page", 0);
                    Iterable listOrEmpty = compoundTag3.getListOrEmpty("pets");
                    Collection list2 = new ArrayList();
                    for (Object item2 : listOrEmpty) {
                        Tag tag2 = (Tag) item2;
                        SkyBlockPet skyBlockPet = resolveContextForRegistryOps(registryOps, tag2 instanceof CompoundTag ? (CompoundTag) tag2 : null);
                        if (skyBlockPet != null) {
                            SkyBlockPet skyBlockPet2 = skyBlockPet;
                            list2.add(skyBlockPet2);
                        }
                    }
                    List list3 = (List) list2;
                    snapshotStateMap2.put(intOr, list3);
                }
            }
            if (compoundTag.contains("shares")) {
                Iterable listOrEmpty2 = compoundTag.getListOrEmpty("shares");
                Collection list4 = new ArrayList();
                for (Object item3 : listOrEmpty2) {
                    Tag tag3 = (Tag) item3;
                    CompoundTag compoundTag4 = tag3 instanceof CompoundTag ? (CompoundTag) tag3 : null;
                    PetCacheStatus petCacheStatus;
                    if (!(tag3 instanceof CompoundTag)) {
                        petCacheStatus = null;
                    } else {
                        CompoundTag compoundTag5 = compoundTag4;
                        petCacheStatus = new PetCacheStatus(compoundTag5.getBooleanOr("active", false), compoundTag5.getStringOr("percent", ""), resolveContextForRegistryOps(registryOps, (CompoundTag) OptionalsKt.getOrNull(compoundTag5.getCompound("pet"))));
                    }
                    if (petCacheStatus != null) {
                        PetCacheStatus petCacheStatus2 = petCacheStatus;
                        list4.add(petCacheStatus2);
                    }
                }
                List list5 = (List) list4;
                boolean flag = list5.size() == 3;
                petCacheModel.setUiStateFallback(flag ? list5 : null);
            }
            petCacheModel.setUiState(compoundTag.getBooleanOr("complete", petCacheModel.isReady() && petCacheModel.getUiStateFallback() != null));
            return petCacheModel;
        }

        private static final SkyBlockPet resolveContextForRegistryOps(RegistryOps registryOps, CompoundTag compoundTag) {
            if (compoundTag != null && !compoundTag.isEmpty()) {
                ItemStack orNull = (ItemStack) OptionalsKt.getOrNull(ItemStack.CODEC.parse(registryOps, compoundTag).result());
                SkyBlockPet skyBlockPet;
                if (orNull != null) {
                    ItemStack stack = orNull;
                    skyBlockPet = PetMenuParser.INSTANCE.parsePetItem(stack);
                } else {
                    skyBlockPet = null;
                }
                return skyBlockPet;
            } else {
                return null;
            }
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public Companion() {
        }
    }
}
