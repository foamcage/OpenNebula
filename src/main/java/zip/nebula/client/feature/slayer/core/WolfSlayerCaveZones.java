package zip.nebula.client.feature.slayer.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.slayer.RevenantSlayerSettingsFeature;
public final class WolfSlayerCaveZones {

    public static final WolfSlayerCaveZones INSTANCE;

    public static final Map entries;

    public static final List items;

    public static final ArrayList secondaryItems;

    public static final LinkedHashSet orderedSet;

    public static long timestamp;


    private void updateEntry(WolfSlayerCaveZones.StateSnapshot stateSnapshot) {
        WolfSlayerCaveZones.SecondaryStateSnapshot secondaryStateSnapshot = (WolfSlayerCaveZones.SecondaryStateSnapshot) CollectionsKt.first(stateSnapshot.getItems());
        Iterable iterable = items;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            Pair pair = (Pair) item;
            int idx = ((Number) pair.component1()).intValue();
            int index = ((Number) pair.component2()).intValue();
            list.add(TuplesKt.to(secondaryStateSnapshot.getCount() + idx, secondaryStateSnapshot.getSecondaryCount() + index));
        }
        iterable = (List) list;
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
        Map map2 = map;
        for (Object item2 : iterable) {
            Pair pair2 = (Pair) item2;
            int index2 = ((Number) pair2.component1()).intValue();
            int index3 = ((Number) pair2.component2()).intValue();
            Iterable items2 = stateSnapshot.getItems();
            int index4;
            if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                index4 = 0;
            } else {
                int index5 = 0;
                for (Object item3 : items2) {
                    WolfSlayerCaveZones.SecondaryStateSnapshot secondaryStateSnapshot2 = (WolfSlayerCaveZones.SecondaryStateSnapshot) item3;
                    if (secondaryStateSnapshot2.getEntry().getEntries().contains((secondaryStateSnapshot2.getCount() - index2) * (secondaryStateSnapshot2.getCount() - index2) + (secondaryStateSnapshot2.getSecondaryCount() - index3) * (secondaryStateSnapshot2.getSecondaryCount() - index3))) {
                        if (++index5 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index4 = index5;
            }
            Integer intVal = index4;
            map2.put(item2, intVal);
        }
        int index6 = ((Number) CollectionsKt.maxOrThrow((Iterable<Integer>) map2.values())).intValue();
        LinkedHashMap map3 = new LinkedHashMap();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
            int index7 = ((Number) entry.getValue()).intValue();
            if (index7 == index6) {
                map3.put(entry.getKey(), entry.getValue());
            }
        }
        Iterable keys = map3.keySet();
        Collection list2 = new ArrayList();
        for (Object item4 : keys) {
            Pair pair3 = (Pair) item4;
            int index8 = ((Number) pair3.component1()).intValue();
            int index9 = ((Number) pair3.component2()).intValue();
            Iterable iterable2 = items;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item5 : iterable2) {
                Pair pair4 = (Pair) item5;
                int index10 = ((Number) pair4.component1()).intValue();
                int index11 = ((Number) pair4.component2()).intValue();
                list3.add(ChunkPos.pack(index8 + index10, index9 + index11));
            }
            Iterable iterable3 = (List) list3;
            CollectionsKt.addAll(list2, iterable3);
        }
        stateSnapshot.setEntries(CollectionsKt.toSet((List) list2));
    }

    public final void clearState() {
        secondaryItems.clear();
        orderedSet.clear();
    }

    private void pruneSecondaryItems() {
        final kotlin.jvm.functions.Function1 captured1 = stateSnapshot -> WolfSlayerCaveZones.shouldTimestamp((WolfSlayerCaveZones.StateSnapshot) stateSnapshot);
        secondaryItems.removeIf(((java.util.function.Predicate) arg -> WolfSlayerCaveZones.canHandleHandlerSecondary(captured1, arg)));
        final kotlin.jvm.functions.Function1 captured2 = stateSnapshot -> WolfSlayerCaveZones.matchesSecondaryItems((WolfSlayerCaveZones.StateSnapshot) stateSnapshot);
        orderedSet.removeIf(((java.util.function.Predicate) arg -> WolfSlayerCaveZones.canHandleHandler(captured2, arg)));
        Iterable iterable = orderedSet;
        for (Object item : iterable) {
            WolfSlayerCaveZones.StateSnapshot stateSnapshot2 = (WolfSlayerCaveZones.StateSnapshot) item;
            this.updateEntry(stateSnapshot2);
        }
        orderedSet.clear();
    }

    public static final boolean canHandleHandler(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final long getTimestamp() {
        return timestamp;
    }


    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        boolean flag = false;
        if (RevenantSlayerSettingsFeature.INSTANCE.isSettingsReady()) {
            Object innerKind = entries.get(changed.getNewState().getBlock());
            if (innerKind != null) {
                WolfSlayerCaveZones.InnerKind innerKind2 = ((WolfSlayerCaveZones.InnerKind) innerKind);
                if (!(WorldUtils.centerOf(changed.getPos()).distanceTo(MinecraftAccessor.getPlayer().position()) > 16.0)) {
                    WolfSlayerCaveZones.SecondaryStateSnapshot secondaryStateSnapshot = new WolfSlayerCaveZones.SecondaryStateSnapshot(changed.getPos().getX(), changed.getPos().getZ(), innerKind2);
                    Iterable iterable = secondaryItems;
                    Iterator it = iterable.iterator();
                    innerKind = null;
                    while (it.hasNext()) {
                        Object obj;
                        label73: {
                            obj = it.next();
                            WolfSlayerCaveZones.StateSnapshot stateSnapshot = (WolfSlayerCaveZones.StateSnapshot) obj;
                            if (timestamp - stateSnapshot.getTimestamp() <= 2L) {
                                Iterable items2 = stateSnapshot.getItems();
                                boolean matched;
                                if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                                    matched = false;
                                } else {
                                    Iterator it2 = items2.iterator();
                                    matched = false;
                                    while (it2.hasNext()) {
                                        Object item = it2.next();
                                        WolfSlayerCaveZones.SecondaryStateSnapshot secondaryStateSnapshot2 = (WolfSlayerCaveZones.SecondaryStateSnapshot) item;
                                        if (Math.abs(secondaryStateSnapshot2.getCount() - secondaryStateSnapshot.getCount()) <= 4 && Math.abs(secondaryStateSnapshot2.getSecondaryCount() - secondaryStateSnapshot.getSecondaryCount()) <= 4) {
                                            matched = true;
                                            break;
                                        }
                                    }
                                }
                                if (matched) {
                                    flag = true;
                                    break label73;
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            innerKind = obj;
                            break;
                        }
                    }
                    Object stateSnapshot2 = (innerKind);
                    if ((WolfSlayerCaveZones.StateSnapshot)(innerKind) == null) {
                        WolfSlayerCaveZones.StateSnapshot stateSnapshot3 = new WolfSlayerCaveZones.StateSnapshot(timestamp);
                        secondaryItems.add(stateSnapshot3);
                        stateSnapshot2 = stateSnapshot3;
                    }
                    WolfSlayerCaveZones.StateSnapshot stateSnapshot4 = ((WolfSlayerCaveZones.StateSnapshot) stateSnapshot2);
                    stateSnapshot4.getItems().add(secondaryStateSnapshot);
                    orderedSet.add(stateSnapshot4);
                }
            }
        }
    }

    @Subscribe(priority = 6000)
    public final void onStart(ClientTickEvent.Start start) {
        int idx = ((int)(timestamp++));
        this.pruneSecondaryItems();
    }

    public final boolean shouldSecondaryItems(AABB bounds, long longVal) {
        Iterable iterable = secondaryItems;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            for (Object item : iterable) {
                WolfSlayerCaveZones.StateSnapshot stateSnapshot = (WolfSlayerCaveZones.StateSnapshot) item;
                long val = longVal - stateSnapshot.getTimestamp();
                if (((22L <= val) && (val < 36L)) && INSTANCE.canHandleEntry(stateSnapshot, bounds)) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }

    public static final boolean shouldTimestamp(WolfSlayerCaveZones.StateSnapshot stateSnapshot) {
        return timestamp - stateSnapshot.getTimestamp() > 35L;
    }

    static {
        if (isDisabled()) {
        }
        INSTANCE = new WolfSlayerCaveZones();
        Pair[] pairs = new Pair[] { TuplesKt.to(Blocks.DYED_TERRACOTTA.red(), WolfSlayerCaveZones.InnerKind.INNER), TuplesKt.to(Blocks.ACACIA_SLAB, WolfSlayerCaveZones.InnerKind.INNER), TuplesKt.to(Blocks.ACACIA_STAIRS, WolfSlayerCaveZones.InnerKind.INNER), TuplesKt.to(Blocks.DYED_TERRACOTTA.white(), WolfSlayerCaveZones.InnerKind.MIDDLE), TuplesKt.to(Blocks.DYED_TERRACOTTA.lightGray(), WolfSlayerCaveZones.InnerKind.OUTER), TuplesKt.to(Blocks.QUARTZ_SLAB, WolfSlayerCaveZones.InnerKind.QUARTZ), TuplesKt.to(Blocks.QUARTZ_STAIRS, WolfSlayerCaveZones.InnerKind.QUARTZ) };
        entries = MapsKt.mapOf(pairs);
        Iterable intRange = new IntRange(-2, 2);
        Collection list = new ArrayList();
        Iterator it = intRange.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            int index = idx;
            Iterable intRange2 = new IntRange(-2, 2);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
            Iterator it2 = intRange2.iterator();
            while (it2.hasNext()) {
                int offset = ((IntIterator) it2).nextInt();
                list2.add(TuplesKt.to(index, offset));
            }
            Iterable iterable = (List) list2;
            CollectionsKt.addAll(list, iterable);
        }
        Iterable iterable2 = (List) list;
        list = new ArrayList();
        for (Object item : iterable2) {
            Pair pair = (Pair) item;
            int step = ((Number) pair.component1()).intValue();
            int cursor = ((Number) pair.component2()).intValue();
            if (step * step + cursor * cursor <= 5) {
                list.add(item);
            }
        }
        items = (List) list;
        secondaryItems = new ArrayList();
        orderedSet = new LinkedHashSet();
    }

    public static final boolean matchesSecondaryItems(WolfSlayerCaveZones.StateSnapshot stateSnapshot) {
        return !secondaryItems.contains(stateSnapshot);
    }

    public final Long resolveSecondaryItems(AABB bounds) {
        Iterable iterable = secondaryItems;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            WolfSlayerCaveZones.StateSnapshot stateSnapshot = (WolfSlayerCaveZones.StateSnapshot) item;
            if (timestamp - stateSnapshot.getTimestamp() <= 35L && INSTANCE.canHandleEntry(stateSnapshot, bounds)) {
                list.add(item);
            }
        }
        Iterator it = ((List) list).iterator();
        Comparable comparable;
        if (!it.hasNext()) {
            comparable = null;
        } else {
            WolfSlayerCaveZones.StateSnapshot stateSnapshot2 = (WolfSlayerCaveZones.StateSnapshot) it.next();
            Comparable timestamp2 = stateSnapshot2.getTimestamp();
            while (it.hasNext()) {
                WolfSlayerCaveZones.StateSnapshot stateSnapshot3 = (WolfSlayerCaveZones.StateSnapshot) it.next();
                Comparable timestamp3 = stateSnapshot3.getTimestamp();
                if (timestamp2.compareTo(timestamp3) < 0) {
                    timestamp2 = timestamp3;
                }
            }
            comparable = timestamp2;
        }
        return (Long) comparable;
    }

    private boolean canHandleEntry(WolfSlayerCaveZones.StateSnapshot stateSnapshot, AABB bounds) {
        int idx = (int) Math.floor(bounds.minX);
        int index = (int) Math.floor(bounds.maxX - 1.0E-6);
        for (; idx <= index; idx++) {
                int index2 = (int) Math.floor(bounds.minZ);
                int index3 = (int) Math.floor(bounds.maxZ - 1.0E-6);
                for (; index2 <= index3; index2++) {
                        if (stateSnapshot.getEntries().contains(ChunkPos.pack(idx, index2))) {
                            return true;
                        }
                }
        }
        return false;
    }

    public final boolean shouldSecondaryItemsSecondary(AABB bounds, long longVal) {
        Iterable iterable = secondaryItems;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                WolfSlayerCaveZones.StateSnapshot stateSnapshot = (WolfSlayerCaveZones.StateSnapshot) obj;
                if (stateSnapshot.getTimestamp() + (long) 35 >= longVal && INSTANCE.canHandleEntry(stateSnapshot, bounds)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public static final boolean canHandleHandlerSecondary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static boolean isDisabled() {
        return false;
    }


    public static final class StateSnapshot {

        public final long timestamp;

        public final ArrayList items;

        public Set entries;

        public StateSnapshot(long timestamp2) {
            this.timestamp = timestamp2;
            this.items = new ArrayList();
            this.entries = SetsKt.emptySet();
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final ArrayList getItems() {
            return this.items;
        }

        public final Set getEntries() {
            return this.entries;
        }

        public final void setEntries(Set entries2) {
            this.entries = entries2;
        }
    }

    public static enum InnerKind {

        INNER(SetsKt.setOf(new Integer[]{Integer.valueOf(0), Integer.valueOf(1)})), MIDDLE(SetsKt.setOf(new Integer[]{Integer.valueOf(2), Integer.valueOf(4)})), OUTER(SetsKt.setOf(Integer.valueOf(5))), QUARTZ(SetsKt.setOf(new Integer[]{Integer.valueOf(2), Integer.valueOf(4), Integer.valueOf(5)}));

        public final Set entries;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


        private InnerKind(Set entries2) {
            this.entries = entries2;
        }


        public final Set getEntries() {
            return this.entries;
        }
    }

    public static final class SecondaryStateSnapshot {

        public final int count;

        public final int secondaryCount;

        public final WolfSlayerCaveZones.InnerKind entry;

        public SecondaryStateSnapshot(int count2, int secondaryCount2, WolfSlayerCaveZones.InnerKind entry2) {
            this.count = count2;
            this.secondaryCount = secondaryCount2;
            this.entry = entry2;
        }

        public final int getCount() {
            return this.count;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }

        public final WolfSlayerCaveZones.InnerKind getEntry() {
            return this.entry;
        }
    }
}
