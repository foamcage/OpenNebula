package zip.nebula.client.feature.rift.sungecko;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
public final class SunGeckoArenaMap {

    public static final SunGeckoArenaMap.Companion COMPANION = new SunGeckoArenaMap.Companion(null);

    public final AABB cell;

    public final Map cost;

    public final Map entriesByKey;

    public final Set trackedSet;

    public final Map activeEntriesByKey;


    public static final List ITEMS;

    public static final AABB REGION_BOUNDS = new AABB(0.2, 0.0, 0.2, 0.8, 1.0, 0.8);

    public static final Map ENTRIES_BY_KEY;

    public static final BlockPos resolveBlockPos(BlockPos pos, int idx, int index, int offset) {
        return pos.offset(idx, offset, index);
    }

    private Map buildMapEntriesByKey() {
        HashMap map = new HashMap();
        for (BlockPos pos : ((Iterable<BlockPos>)(this.trackedSet))) {
            for (SunGeckoArenaMap.Edge edge : ((Iterable<SunGeckoArenaMap.Edge>)(this.collectItems(pos)))) {
                Map map2 = map;
                BlockPos cell2 = edge.getCell();
                Object obj = map2.get(cell2);
                Object item;
                if (obj == null) {
                    List list = new ArrayList();
                    map2.put(cell2, list);
                    item = list;
                } else {
                    item = obj;
                }
                ((List) item).add(new SunGeckoArenaMap.Edge(pos, edge.getCost()));
            }
        }
        return map;
    }

    public static final BlockPos resolveBlockPos(BlockPos pos, int idx) {
        return pos.offset(0, idx, 0);
    }

    public final Set getTrackedSet() {
        return this.trackedSet;
    }

    public static final BlockPos resolveBlockPosNow(BlockPos pos, int idx) {
        return pos.offset(0, idx, 0);
    }

    public static final Map getENTRIES_BY_KEY() {
        return ENTRIES_BY_KEY;
    }

    public final Vec3 resolvePosition(BlockPos pos) {
        return new Vec3((double) pos.getX() + 0.5, this.resolveBlockPos(pos), (double) pos.getZ() + 0.5);
    }

    public static final AABB getREGION_BOUNDS() {
        return REGION_BOUNDS;
    }

    public final Map getActiveEntriesByKey() {
        return this.activeEntriesByKey;
    }

    public final double resolveBlockPos(BlockPos pos) {
        return ((Number) MapsKt.getValue(this.cost, pos)).doubleValue();
    }

    private boolean canBlockPos(BlockPos pos, BlockPos pos2) {
        return !this.hasBlockPos(pos, pos2.getX() - pos.getX(), pos2.getZ() - pos.getZ()) && !this.hasBlockPos(pos2, pos.getX() - pos2.getX(), pos.getZ() - pos2.getZ());
    }

    public final boolean canBlockPosNow(BlockPos pos, BlockPos pos2) {
        int idx = Integer.signum(pos2.getX() - pos.getX());
        int index = Integer.signum(pos2.getZ() - pos.getZ());
        if (idx != 0 && index != 0) {
            BlockPos pos3 = pos.offset(idx, 0, 0);
            BlockPos pos4 = pos.offset(0, 0, index);
            return this.canBlockPos(pos, pos3) && this.canBlockPos(pos3, pos2) && this.canBlockPos(pos, pos4) && this.canBlockPos(pos4, pos2);
        } else {
            return this.canBlockPos(pos, pos2);
        }
    }

    public final BlockPos resolveBlockPosAlt(Vec3 vec) {
        return this.resolveBlockPosExtra(vec, 8);
    }

    public SunGeckoArenaMap(AABB cell2, Map cost2, Map entriesByKey2) {
        this.cell = cell2;
        this.cost = cost2;
        this.entriesByKey = entriesByKey2;
        this.trackedSet = this.cost.keySet();
        this.activeEntriesByKey = this.buildMapEntriesByKey();
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1), TuplesKt.to(1, 1), TuplesKt.to(1, -1), TuplesKt.to(-1, 1), TuplesKt.to(-1, -1) };
        ITEMS = CollectionsKt.listOf(pairs);
        pairs = new Pair[] { TuplesKt.to(Direction.NORTH, new AABB(0.2, 0.0, 0.0, 0.8, 1.0, 0.2)), TuplesKt.to(Direction.SOUTH, new AABB(0.2, 0.0, 0.8, 0.8, 1.0, 1.0)), TuplesKt.to(Direction.WEST, new AABB(0.0, 0.0, 0.2, 0.2, 1.0, 0.8)), TuplesKt.to(Direction.EAST, new AABB(0.8, 0.0, 0.2, 1.0, 1.0, 0.8)) };
        ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
    }

    public final BlockPos resolveBlockPosAlt(Vec3 vec, double doubleVal) {
        BlockPos pos = BlockPos.containing(vec.x, doubleVal + 0.01, vec.z);
        Sequence sequence = SequencesKt.map(CollectionsKt.asSequence(RangesKt.downTo(1, -1)), ((kotlin.jvm.functions.Function1) number -> SunGeckoArenaMap.resolveBlockPos(pos, KotlinReflectBridge.unboxInt(number))));
        Iterator it = sequence.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                BlockPos pos2 = (BlockPos) item;
                if (!this.canBlockPos(pos2)) {
                    continue;
                }
                obj = item;
                break;
            }
        return (BlockPos) obj;
    }

    public final List collectItems(BlockPos pos) {
        boolean flag = false;
        double value = this.resolveBlockPos(pos);
        Iterable iterable = ITEMS;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            Object edge;
            Pair pair = (Pair) item;
            int idx = ((Number) pair.component1()).intValue();
            int index = ((Number) pair.component2()).intValue();
            boolean matched = idx != 0 && index != 0;
            label99: if (!matched || this.canBlockPos(pos.offset(idx, 0, 0)) && this.canBlockPos(pos.offset(0, 0, index))) {
                Sequence sequence = SequencesKt.map(CollectionsKt.asSequence(RangesKt.downTo(1, -3)), ((kotlin.jvm.functions.Function1) number -> SunGeckoArenaMap.resolveBlockPos(pos, idx, index, KotlinReflectBridge.unboxInt(number))));
                Iterator it = sequence.iterator();
                edge = null;
                while (it.hasNext()) {
                    Object obj;
                    label88: {
                        obj = it.next();
                        BlockPos pos2 = (BlockPos) obj;
                        if (this.canBlockPos(pos2)) {
                            double value2 = this.resolveBlockPos(pos2) - value;
                            if ((-3.0 <= value2) && (value2 <= 1.0)) {
                                flag = true;
                                break label88;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        edge = obj;
                        break;
                    }
                }
                Object pos3 = (edge);
                if (pos3 != null) {
                    BlockPos pos4 = this.canBlockPosNow(pos, ((BlockPos) pos3)) ? ((BlockPos) pos3) : null;
                    if (pos4 != null) {
                        edge = new SunGeckoArenaMap.Edge(pos4, (matched ? Math.sqrt(2.0) : 1.0) + (this.resolveBlockPos(pos4) - value > 0.6 ? 1.0 : 0.0));
                        break label99;
                    }
                }
                edge = null;
            } else {
                edge = null;
            }
            if (edge != null) {
                SunGeckoArenaMap.Edge edge2 = ((SunGeckoArenaMap.Edge) edge);
                list.add(edge2);
            }
        }
        return (List) list;
    }

    public final boolean canBlockPos(BlockPos pos) {
        return this.cost.containsKey(pos);
    }

    public final BlockPos resolveBlockPosNow(Vec3 vec) {
        return this.resolveBlockPosExtra(vec, 3);
    }

    private boolean hasBlockPos(BlockPos pos, int idx, int index) {
        Set set = (Set) this.entriesByKey.get(pos);
        boolean flag;
        if (set != null) {
            Iterable iterable = set;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = false;
            } else {
                Iterator it = iterable.iterator();
                matched = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Direction direction = (Direction) obj;
                    if (idx != 0 && direction.getStepX() == idx || index != 0 && direction.getStepZ() == index) {
                        matched = true;
                        break;
                    }
                }
            }
            flag = matched;
        } else {
            flag = false;
        }
        return flag;
    }

    public final AABB getCell() {
        return this.cell;
    }

    private BlockPos resolveBlockPosExtra(Vec3 vec, int idx) {
        BlockPos pos = BlockPos.containing(vec.x, vec.y + 0.01, vec.z);
        Sequence sequence = SequencesKt.map(CollectionsKt.asSequence(RangesKt.downTo(1, -idx)), ((kotlin.jvm.functions.Function1) number -> SunGeckoArenaMap.resolveBlockPosNow(pos, KotlinReflectBridge.unboxInt(number))));
        Iterator it = sequence.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item = it.next();
            BlockPos pos2 = (BlockPos) item;
            if (this.canBlockPos(pos2) && this.resolveBlockPos(pos2) <= vec.y + 0.6) {
                obj = item;
                break;
            }
        }
        return (BlockPos) obj;
    }

    public static final class Edge {

        public final BlockPos cell;

        public final double cost;


        public Edge(BlockPos cell2, double cost2) {
            this.cell = cell2;
            this.cost = cost2;
        }

        public final BlockPos getCell() {
            return this.cell;
        }

        public final double getCost() {
            return this.cost;
        }

        public final BlockPos getCellComponent() {
            return this.cell;
        }

        public final double getCostComponent() {
            return this.cost;
        }

        @Override
        public String toString() {
            double cost2 = this.cost;
            BlockPos cell2 = this.cell;
            return "Edge(cell=" + cell2 + ", cost=" + cost2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.cell.hashCode();
            return idx * 31 + Double.hashCode(this.cost);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof SunGeckoArenaMap.Edge)) {
                return false;
            } else {
                SunGeckoArenaMap.Edge edge = (SunGeckoArenaMap.Edge) other;
                return (Objects.equals(this.cell, edge.cell)) && (Double.compare(this.cost, edge.cost) == 0);
            }
        }
    }

    public static final class Companion {

        public Companion() {
        }

        public final SunGeckoArenaMap resolveSunGeckoArenaMap(ClientLevel level, Entity entity) {
            BlockPos[] posArr = new BlockPos[] { BlockPos.containing(entity.getEyePosition()), entity.blockPosition() };
            Iterable iterable = CollectionsKt.listOf(posArr);
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item2 = it.next();
                BlockPos pos = (BlockPos) item2;
                if (level.isLoaded(pos) && SunGeckoArenaMap.COMPANION.canClientLevel(level, pos)) {
                    obj = item2;
                    break;
                }
            }
            obj = (BlockPos) obj;
            if ((BlockPos) obj == null) {
                return null;
            } else {
                BlockPos pos2 = (BlockPos) obj;
                obj = this.resolveLongOpenHashSet(level, pos2);
                if (obj == null) {
                    return null;
                } else {
                    LongOpenHashSet longOpenHashSet = (LongOpenHashSet) obj;
                    Iterable iterable2 = longOpenHashSet;
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                    for (Object item : iterable2) {
                        Long val = (Long) item;
                        list.add(BlockPos.of(val));
                    }
                    List list2 = (List) list;
                    Map map = this.buildMapEntriesByKey(level, longOpenHashSet, list2);
                    return new SunGeckoArenaMap(AABB.of((BoundingBox) BoundingBox.encapsulatingPositions(list2).get()), map, this.buildMapEntriesByKey(level, map.keySet()));
                }
            }
        }

        private LongOpenHashSet resolveLongOpenHashSet(ClientLevel level, BlockPos pos) {
            LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
            LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet();
            LongArrayFIFOQueue longArrayFIFOQueue = new LongArrayFIFOQueue();
            MutableBlockPos mutableBlockPos = new MutableBlockPos();
            longOpenHashSet.add(pos.asLong());
            longArrayFIFOQueue.enqueue(pos.asLong());
            while (!longArrayFIFOQueue.isEmpty()) {
                long val = longArrayFIFOQueue.dequeueLong();
                int x = BlockPos.getX(val);
                int y = BlockPos.getY(val);
                int z = BlockPos.getZ(val);
                for (Direction direction : ((Iterable<Direction>)(SunGeckoArenaMap.Companion.DirectionEntriesCache.ENUM_ENTRIES))) {
                    int idx = x + direction.getStepX();
                    int index = y + direction.getStepY();
                    int index2 = z + direction.getStepZ();
                    if (Math.abs(idx - pos.getX()) <= 48 && Math.abs(index2 - pos.getZ()) <= 48 && Math.abs(index - pos.getY()) <= 32) {
                        long val2 = BlockPos.asLong(idx, index, index2);
                        if (!longOpenHashSet.contains(val2) && !longOpenHashSet2.contains(val2)) {
                            mutableBlockPos.set(idx, index, index2);
                            if (!level.isLoaded(mutableBlockPos)) {
                                return null;
                            }
                            VoxelShape collisionShape = level.getBlockState(mutableBlockPos).getCollisionShape(level, mutableBlockPos);
                            if (!collisionShape.isEmpty()) {
                                Iterable iterable = collisionShape.toAabbs();
                                boolean flag;
                                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                    flag = true;
                                } else {
                                    Iterator it = iterable.iterator();
                                    flag = true;
                                    while (it.hasNext()) {
                                        Object obj = it.next();
                                        AABB bounds = (AABB) obj;
                                        if (bounds.intersects(SunGeckoArenaMap.getREGION_BOUNDS())) {
                                            flag = false;
                                            break;
                                        }
                                    }
                                }
                                if (flag) {
                                    longOpenHashSet2.add(val2);
                                }
                            } else {
                                longOpenHashSet.add(val2);
                                if (longOpenHashSet.size() > 150000) {
                                    return null;
                                }
                                longArrayFIFOQueue.enqueue(val2);
                            }
                        }
                    }
                }
            }
            longOpenHashSet.addAll(longOpenHashSet2);
            return longOpenHashSet;
        }

        private Map buildMapEntriesByKey(ClientLevel level, LongOpenHashSet longOpenHashSet, List list) {
            HashMap map = new HashMap();
            for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
                BlockPos pos2 = pos.below();
                if (!longOpenHashSet.contains(pos2.asLong()) && longOpenHashSet.contains(pos.above().asLong())) {
                    VoxelShape collisionShape = level.getBlockState(pos2).getCollisionShape(level, pos2);
                    if (!collisionShape.isEmpty()) {
                        map.put(pos, (double) pos2.getY() + collisionShape.max(Axis.Y));
                    }
                }
            }
            return map;
        }

        private Map buildMapEntriesByKey(ClientLevel level, Set set) {
            Iterable iterable = set;
            LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
            Map map2 = map;
            for (Object item : iterable) {
                BlockPos pos = (BlockPos) item;
                BlockPos[] posArr = new BlockPos[] { pos, pos.above() };
                Iterable iterable2 = CollectionsKt.listOf(posArr);
                Collection list = new ArrayList();
                for (Object item2 : iterable2) {
                    BlockPos pos2 = (BlockPos) item2;
                    Iterable iterable3 = level.getBlockState(pos2).getCollisionShape(level, pos2).toAabbs();
                    CollectionsKt.addAll(list, iterable3);
                }
                List list2 = (List) list;
                Map entries_by_key = SunGeckoArenaMap.getENTRIES_BY_KEY();
                LinkedHashMap map3 = new LinkedHashMap();
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(entries_by_key.entrySet()))) {
                    AABB value = (AABB) entry.getValue();
                    Iterable iterable4 = list2;
                    boolean matched;
                    if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                        matched = false;
                    } else {
                        Iterator it = iterable4.iterator();
                        matched = false;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            AABB bounds = (AABB) obj;
                            if (bounds.intersects(value)) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    if (matched) {
                        map3.put(entry.getKey(), entry.getValue());
                    }
                }
                Set keys = map3.keySet();
                map2.put(item, keys);
            }
            map = new LinkedHashMap();
            for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                Set value2 = (Set) entry2.getValue();
                if (!value2.isEmpty()) {
                    map.put(entry2.getKey(), entry2.getValue());
                }
            }
            return map;
        }

        private boolean canClientLevel(ClientLevel level, BlockPos pos) {
            return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public static final class DirectionEntriesCache {

            public static final EnumEntries ENUM_ENTRIES = EnumEntriesKt.enumEntries(Direction.values());
        }
    }
}
