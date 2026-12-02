package zip.nebula.client.feature.mining.vein.solver;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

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
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.mining.block.PlannedBlockBreak;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.route.MiningRoutePlan;
public final class VeinMiningPlanner {

    public static final VeinMiningPlanner INSTANCE = new VeinMiningPlanner();

    public static final List CARDINAL_OFFSETS;

    public static final List DIAGONAL_OFFSETS;

    public static final List AIM_SAMPLE_OFFSETS;

    public final long packGridCell(Vec3 vec) {
        return this.packGridCoords(MathKt.roundToInt(vec.x / 0.5), MathKt.roundToInt(vec.z / 0.5));
    }

    private long packGridCoords(int idx, int index) {
        return (long) idx << 32 | (long) index & 4294967295L;
    }

    private int unpackGridX(long longVal) {
        return (int) (longVal >> 32);
    }

    private int unpackGridZ(long longVal) {
        return (int) longVal;
    }

    public final MiningNavigationGrid buildStandGrid(Vec3 vec2, Function2 block, Function2 block2) {
        BlockPos pos2 = null;
        HashSet set;
        Function3 content;
        Function1 callback;
        long val;
        HashMap map;
        HashMap map2;
        HashMap map3;
        HashMap map4;
        HashMap map5;
        PriorityQueue priorityQueue;
        Pair pair;
        Map map6;
        Long val2;
        Vec3 vec3;
        label131: {
            HashMap map7 = new HashMap();
            HashMap map8 = new HashMap();
            set = new HashSet();
            Function1 callback2 = pos -> VeinMiningPlanner.cachedStandSurfaceY(map7, block, block2, (BlockPos) pos);
            final java.util.HashSet captured1 = set;
            Function3 content2 = (number, number2, number3) -> VeinMiningPlanner.findStandableColumnY(callback2, captured1, KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2), KotlinReflectBridge.unboxDouble(number3));
            content = ((kotlin.jvm.functions.Function3) (number, number2, number3) -> VeinMiningPlanner.resolveStandCell(content2, KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2), KotlinReflectBridge.unboxDouble(number3)));
            Function1 callback3 = pos -> VeinMiningPlanner.cachedIsFullBlock(map8, (BlockPos) pos);
            callback = ((kotlin.jvm.functions.Function1) vec -> VeinMiningPlanner.measureWallClearanceWithCache(callback3, (Vec3) vec));
            val = this.packGridCell(vec2);
            map = new HashMap();
            map2 = new HashMap();
            map3 = new HashMap();
            map4 = new HashMap();
            map5 = new HashMap();
            priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpFirst = (Comparable)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getFirst());
      }));
            pair = (Pair) content.invoke(this.unpackGridX(val), this.unpackGridZ(val), vec2.y);
            map6 = map;
            val2 = val;
            if (pair != null) {
                vec3 = (Vec3) pair.getSecond();
                if (vec3 != null) {
                    break label131;
                }
            }
            vec3 = vec2;
        }
        label126: {
            Vec3 vec4 = vec3;
            map6.put(val2, vec4);
            map6 = map2;
            val2 = val;
            if (pair != null) {
                pos2 = (BlockPos) pair.getFirst();
                if (pos2 != null) {
                    break label126;
                }
            }
            pos2 = BlockPos.containing(vec2.x, vec2.y - 0.01, vec2.z);
        }
        BlockPos pos3 = pos2;
        map6.put(val2, pos3);
        map3.put(val, 0.0);
        map4.put(val, 0.0);
        map5.put(val, callback.invoke(MapsKt.getValue(map, Long.valueOf(val))));
        priorityQueue.add(TuplesKt.to(0.0, val));
        while (!priorityQueue.isEmpty()) {
            Pair pair2 = (Pair) priorityQueue.poll();
            double value2 = ((Number) pair2.component1()).doubleValue();
            long val3 = ((Number) pair2.component2()).longValue();
            if (!(value2 > ((Number) MapsKt.getValue(map3, Long.valueOf(val3))).doubleValue())) {
                double y = ((Vec3) MapsKt.getValue(map, Long.valueOf(val3))).y;
                Iterable iterable = CARDINAL_OFFSETS;
                LinkedHashMap map9 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
                Map map10 = map9;
                for (Object item : iterable) {
                    Pair pair3 = (Pair) item;
                    int idx = ((Number) pair3.component1()).intValue();
                    int index = ((Number) pair3.component2()).intValue();
                    Pair pair4 = (Pair) content.invoke(INSTANCE.unpackGridX(val3) + idx, INSTANCE.unpackGridZ(val3) + index, y);
                    map10.put(item, pair4);
                }
                Map map11 = map10;
                Iterable entries = map10.entrySet();
                Collection list = new ArrayList();
                for (Object item2 : entries) {
                    Entry entry = (Entry) item2;
                    Pair key = (Pair) entry.getKey();
                    Pair value = (Pair) entry.getValue();
                    Triple triple;
                    if (value != null) {
                        triple = new Triple(key, value, 0.5);
                    } else {
                        triple = null;
                    }
                    if (triple != null) {
                        Triple triple2 = triple;
                        list.add(triple2);
                    }
                }
                Collection collection = (List) list;
                Iterable iterable2 = DIAGONAL_OFFSETS;
                Collection collection2 = collection;
                Collection list2 = new ArrayList();
                for (Object item3 : iterable2) {
                    Pair pair5 = (Pair) item3;
                    int index2 = ((Number) pair5.component1()).intValue();
                    int index3 = ((Number) pair5.component2()).intValue();
                    if (map11.get(TuplesKt.to(index2, 0)) != null && map11.get(TuplesKt.to(0, index3)) != null) {
                        list2.add(item3);
                    }
                }
                Iterable iterable3 = (List) list2;
                Collection list3 = new ArrayList();
                for (Object item4 : iterable3) {
                    Pair pair6 = (Pair) item4;
                    Pair pair7 = (Pair) content.invoke(INSTANCE.unpackGridX(val3) + ((Number) pair6.getFirst()).intValue(), INSTANCE.unpackGridZ(val3) + ((Number) pair6.getSecond()).intValue(), y);
                    Triple triple3;
                    if (pair7 != null) {
                        Pair pair8 = pair7;
                        triple3 = new Triple(pair6, pair8, 0.707);
                    } else {
                        triple3 = null;
                    }
                    if (triple3 != null) {
                        Triple triple4 = triple3;
                        list3.add(triple4);
                    }
                }
                for (Triple triple5 : ((Iterable<kotlin.Triple>)(CollectionsKt.plus(collection2, (List) list3)))) {
                    Pair pair9 = (Pair) triple5.component1();
                    Pair pair10 = (Pair) triple5.component2();
                    double value3 = ((Number) triple5.component3()).doubleValue();
                    BlockPos pos4 = (BlockPos) pair10.component1();
                    Vec3 vec5 = (Vec3) pair10.component2();
                    long val4 = this.packGridCoords(this.unpackGridX(val3) + ((Number) pair9.getFirst()).intValue(), this.unpackGridZ(val3) + ((Number) pair9.getSecond()).intValue());
                    double value4 = ((Number) MapsKt.getValue(map4, Long.valueOf(val3))).doubleValue() + value3;
                    if (!(value4 > 10.0)) {
                        double value5 = ((Number) callback.invoke(vec5)).doubleValue();
                        double value6 = value2 + value3 * (1.0 + 1.0 * RangesKt.coerceAtLeast(1.0 - value5, 0.0));
                        Double value7 = (Double) map3.get(val4);
                        if (!(value6 >= (value7 != null ? value7 : Double.MAX_VALUE))) {
                            map3.put(val4, value6);
                            map4.put(val4, value4);
                            map.put(val4, vec5);
                            map2.put(val4, pos4);
                            map5.put(val4, value5);
                            priorityQueue.add(TuplesKt.to(value6, val4));
                        }
                    }
                }
            }
        }
        return new MiningNavigationGrid(val, map, map2, map5, set);
    }

    public final boolean isFullBlock(BlockPos pos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        boolean flag;
        if (level != null) {
            ClientLevel level2 = level;
            flag = Block.isShapeFullBlock(WorldUtils.getBlockStateOrCached(pos).getCollisionShape(level2, pos));
        } else {
            flag = false;
        }
        return flag;
    }

    public final double wallProximityPenalty(double doubleVal) {
        return 20.0 * RangesKt.coerceAtLeast(1.8 - doubleVal, 0.0);
    }

    private double measureWallClearance(Vec3 vec, Function1 callback) {
        double value = 2.0;
        Integer[] intVals = new Integer[] { (int) Math.floor(vec.y + 0.2), (int) Math.floor(vec.y + 1.0) };
        Iterator it = SetsKt.setOf(intVals).iterator();
        while (it.hasNext()) {
            int idx = ((Number) it.next()).intValue();
            int index = (int) Math.floor(vec.x) - 2;
            int index2 = (int) Math.floor(vec.x) + 2;
            for (; index <= index2; index++) {
                    int index3 = (int) Math.floor(vec.z) - 2;
                    int index4 = (int) Math.floor(vec.z) + 2;
                    for (; index3 <= index4; index3++) {
                            if ((Boolean) callback.invoke(new BlockPos(index, idx, index3))) {
                                double value2 = Math.max((double) index - vec.x, Math.max(0.0, vec.x - (double) (index + 1)));
                                double value3 = Math.max((double) index3 - vec.z, Math.max(0.0, vec.z - (double) (index3 + 1)));
                                value = Math.min(value, Math.hypot(value2, value3));
                            }
                    }
            }
        }
        return value;
    }

    public final double computeWallPenaltyAt(Vec3 vec) {
        return this.wallProximityPenalty(this.measureWallClearance(vec, ((kotlin.jvm.functions.Function1) (_a0) -> ((VeinMiningPlanner) (this)).isFullBlock(((BlockPos) _a0)))));
    }

    public final VeinMiningPlanner.ShortestPathTree computeShortestPaths(MiningNavigationGrid miningNavigationGrid, long longVal) {
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Pair cmpPair = (Pair)_cmpA2;
         Comparable cmpFirst = (Comparable)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB2;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getFirst());
      }));
        Function3 content = (number, number2, number3) -> VeinMiningPlanner.resolveNeighborCell(miningNavigationGrid, KotlinReflectBridge.unboxLong(number), KotlinReflectBridge.unboxInt(number2), KotlinReflectBridge.unboxInt(number3));
        map.put(longVal, 0.0);
        priorityQueue.add(TuplesKt.to(0.0, longVal));
        while (!priorityQueue.isEmpty()) {
            Pair pair = (Pair) priorityQueue.poll();
            double value = ((Number) pair.component1()).doubleValue();
            long val = ((Number) pair.component2()).longValue();
            if (!(value > ((Number) MapsKt.getValue(map, Long.valueOf(val))).doubleValue())) {
                Iterable iterable = CARDINAL_OFFSETS;
                LinkedHashMap map3 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
                Map map4 = map3;
                for (Object item : iterable) {
                    Pair pair2 = (Pair) item;
                    int idx = ((Number) pair2.component1()).intValue();
                    int index = ((Number) pair2.component2()).intValue();
                    Long val2 = (Long) content.invoke(val, idx, index);
                    map4.put(item, val2);
                }
                Map map5 = map4;
                Iterable iterable2 = CollectionsKt.filterNotNull(map4.values());
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item2 : iterable2) {
                    long val3 = ((Number) item2).longValue();
                    list.add(TuplesKt.to(val3, 0.5));
                }
                Collection collection = (List) list;
                Iterable iterable3 = DIAGONAL_OFFSETS;
                Collection collection2 = collection;
                Collection list2 = new ArrayList();
                for (Object item3 : iterable3) {
                    Pair pair3 = (Pair) item3;
                    int index2 = ((Number) pair3.component1()).intValue();
                    int index3 = ((Number) pair3.component2()).intValue();
                    if (map5.get(TuplesKt.to(index2, 0)) != null && map5.get(TuplesKt.to(0, index3)) != null) {
                        list2.add(item3);
                    }
                }
                Iterable iterable4 = (List) list2;
                Collection list3 = new ArrayList();
                for (Object item4 : iterable4) {
                    Pair pair4 = (Pair) item4;
                    int index4 = ((Number) pair4.component1()).intValue();
                    int index5 = ((Number) pair4.component2()).intValue();
                    Long val4 = (Long) content.invoke(val, index4, index5);
                    Pair pair5;
                    if (val4 != null) {
                        long val5 = val4.longValue();
                        pair5 = TuplesKt.to(val5, 0.707);
                    } else {
                        pair5 = null;
                    }
                    if (pair5 != null) {
                        Pair pair6 = pair5;
                        list3.add(pair6);
                    }
                }
                for (Pair pair7 : ((Iterable<kotlin.Pair>)(CollectionsKt.plus(collection2, (List) list3)))) {
                    long val6 = ((Number) pair7.component1()).longValue();
                    double value2 = ((Number) pair7.component2()).doubleValue();
                    double value3 = value + value2 * (1.0 + 1.0 * RangesKt.coerceAtLeast(1.0 - ((Number) MapsKt.getValue(miningNavigationGrid.getClearanceScores(), Long.valueOf(val6))).doubleValue(), 0.0));
                    Double value4 = (Double) map.get(val6);
                    if (!(value3 >= (value4 != null ? value4 : Double.MAX_VALUE))) {
                        map.put(val6, value3);
                        map2.put(val6, val);
                        priorityQueue.add(TuplesKt.to(value3, val6));
                    }
                }
            }
        }
        return new VeinMiningPlanner.ShortestPathTree(longVal, map, map2);
    }

    public final List reconstructSmoothedPath(MiningNavigationGrid miningNavigationGrid, VeinMiningPlanner.ShortestPathTree shortestPathTree, long longVal) {
        List list = CollectionsKt.asReversed(SequencesKt.toList(SequencesKt.generateSequence(Long.valueOf(longVal), ((kotlin.jvm.functions.Function1) number -> VeinMiningPlanner.previousPathCell(shortestPathTree, KotlinReflectBridge.unboxLong(number))))));
        ArrayList list2 = new ArrayList();
        int idx = 0;
        while (idx < CollectionsKt.getLastIndex(list)) {
            int index = 0;
            index = idx + 1;
            List list3 = CollectionsKt.listOf(MapsKt.getValue(miningNavigationGrid.getStandPositions(), list.get(index)));
            while (index < CollectionsKt.getLastIndex(list)) {
                List list4 = this.tryStraightenSegment(miningNavigationGrid, list.subList(idx, index + 2));
                if (list4 == null) {
                    break;
                }
                List list5 = list4;
                index++;
                list3 = list5;
            }
            CollectionsKt.addAll(list2, list3);
            idx = index;
        }
        return list2;
    }

    public final List tryStraightenSegment(MiningNavigationGrid miningNavigationGrid, List list) {
        Vec3 value = (Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), CollectionsKt.first(list));
        Vec3 value2 = (Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), CollectionsKt.last(list));
        Iterator it = list.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            long val = ((Number) it.next()).longValue();
            int idx = 0;
            double value3 = ((Number) MapsKt.getValue(miningNavigationGrid.getClearanceScores(), Long.valueOf(val))).doubleValue();
            while (it.hasNext()) {
                long val2 = ((Number) it.next()).longValue();
                double value4 = ((Number) MapsKt.getValue(miningNavigationGrid.getClearanceScores(), Long.valueOf(val2))).doubleValue();
                value3 = Math.min(value3, value4);
            }
            double value5 = value3;
            IntRef intRef = new IntRef();
            intRef.element = this.unpackGridX(((Number) CollectionsKt.first(list)).longValue());
            IntRef intRef2 = new IntRef();
            intRef2.element = this.unpackGridZ(((Number) CollectionsKt.first(list)).longValue());
            int index = Math.abs(this.unpackGridX(((Number) CollectionsKt.last(list)).longValue()) - intRef.element);
            int index2 = Math.abs(this.unpackGridZ(((Number) CollectionsKt.last(list)).longValue()) - intRef2.element);
            idx = MathKt.getSign(this.unpackGridX(((Number) CollectionsKt.last(list)).longValue()) - intRef.element);
            int sign = MathKt.getSign(this.unpackGridZ(((Number) CollectionsKt.last(list)).longValue()) - intRef2.element);
            DoubleRef doubleRef = new DoubleRef();
            doubleRef.element = value.y;
            double value6 = value2.x - value.x;
            double value7 = value2.z - value.z;
            ArrayList list2 = new ArrayList();
            int index3 = 0;
            int index4 = 0;
            while (index3 < index || index4 < index2) {
                int index5 = (1 + 2 * index3) * index2 - (1 + 2 * index4) * index;
                if (index5 == 0 && (sampleStepCell(intRef, intRef2, miningNavigationGrid, doubleRef, value5, idx, 0) == null || sampleStepCell(intRef, intRef2, miningNavigationGrid, doubleRef, value5, 0, sign) == null)) {
                    return null;
                }
                if (index5 <= 0) {
                    intRef.element += idx;
                    index3++;
                }
                if (index5 >= 0) {
                    intRef2.element += sign;
                    index4++;
                }
                Vec3 vec = sampleStepCell(intRef, intRef2, miningNavigationGrid, doubleRef, value5, 0, 0);
                if (vec == null) {
                    return null;
                }
                Vec3 vec2 = vec;
                doubleRef.element = vec2.y;
                double value8 = RangesKt.coerceIn(((vec2.x - value.x) * value6 + (vec2.z - value.z) * value7) / (value6 * value6 + value7 * value7), 0.0, 1.0);
                list2.add(new Vec3(value.x + value6 * value8, vec2.y, value.z + value7 * value8));
            }
            return list2;
        }
    }

    private Function2 createIgnoredBlockFilter(Set set) {
        Set set2 = !set.isEmpty() ? set : null;
        Function2 block;
        if (set2 != null) {
            Set set3 = set2;
            block = ((kotlin.jvm.functions.Function2) (pos, blockState) -> VeinMiningPlanner.isBlockNotIgnored(set3, (BlockPos) pos, (BlockState) blockState));
        } else {
            block = null;
        }
        return block;
    }

    private boolean hitsTargetBlock(BlockPos pos, Vec3 vec, Vec3 vec2, double doubleVal, Function2 block) {
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec2, Rotation.COMPANION.resolveRotationSecondary(vec, vec2), doubleVal, false, false, false, true, block, 56, null);
        return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
    }

    private boolean isClearOfObstacles(Vec3 vec, Vec3 vec2, List list) {
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            Iterator it = iterable.iterator();
            flag = true;
            while (it.hasNext()) {
                Object obj = it.next();
                AABB bounds = (AABB) obj;
                if (bounds.contains(vec) || bounds.clip(vec, vec2).isPresent()) {
                    flag = false;
                    break;
                }
            }
        }
        return flag;
    }

    public final Vec3 verifyAimPoint(BlockPos pos, Vec3 vec, Rotation rotation, double doubleVal, List list, Set set) {
        Function2 block = this.createIgnoredBlockFilter(set);
        double value = doubleVal - 0.3;
        Vec3 location = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation, value, false, false, false, true, block, 56, null).getLocation();
        Vec3 vec2 = location;
        if (INSTANCE.isClearOfObstacles(vec, location, list)) {
            Iterable iterable = AIM_SAMPLE_OFFSETS;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = true;
            } else {
                Iterator it = iterable.iterator();
                flag = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Pair pair = (Pair) obj;
                    double value2 = ((Number) pair.component1()).doubleValue();
                    double value3 = ((Number) pair.component2()).doubleValue();
                    Vec3 vec3 = vec.add(value2, 0.0, value3);
                    if (!INSTANCE.hitsTargetBlock(pos, vec2, vec3, value + 0.2, block) || !INSTANCE.isClearOfObstacles(vec3, vec2, list)) {
                        flag = false;
                        break;
                    }
                }
            }
            if (flag) {
                return true ? location : null;
            }
        }
        return false ? location : null;
    }

    public final Vec3 findValidAimPoint(BlockPos pos, Vec3 vec, double doubleVal, List list, Set set) {
        Function2 block = this.createIgnoredBlockFilter(set);
        double value = doubleVal - 0.3;
        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, value, vec, false, false, false, false, true, false, false, block, 888, null);
        if (rotation != null) {
            Rotation rotation2 = rotation;
            Vec3 vec2 = INSTANCE.verifyAimPoint(pos, vec, rotation2, doubleVal, list, set);
            if (vec2 != null) {
                Vec3 vec3 = vec2;
                rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, value, vec, false, false, false, false, true, true, false, block, 632, null);
                if (rotation != null) {
                    rotation2 = rotation;
                    Vec3 vec4 = INSTANCE.verifyAimPoint(pos, vec, rotation2, doubleVal, list, set);
                    if (vec4 != null) {
                        return vec4;
                    }
                }
                return vec3;
            }
        }
        return null;
    }

    public static Vec3 findValidAimPointDefault(VeinMiningPlanner veinMiningPlanner, BlockPos pos, Vec3 vec, double doubleVal, List list, Set set, int idx, Object obj) {
        if ((idx & 16) != 0) {
            set = SetsKt.emptySet();
        }
        return veinMiningPlanner.findValidAimPoint(pos, vec, doubleVal, list, set);
    }

    public final double projectAlongDirection(BlockPos pos, Vec3 vec, Vec3 vec2) {
        return ((double) pos.getX() + 0.5 - vec.x) * vec2.x + ((double) pos.getZ() + 0.5 - vec.z) * vec2.z;
    }

    public final Vec3 resolveSweepDirection(Collection collection, Vec3 vec, Vec3 vec2) {
        if (vec2 != null) {
            Iterable iterable = collection;
            boolean flag;
            if (((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                label89: {
                    for (Object item : iterable) {
                        BlockPos pos = (BlockPos) item;
                        if (INSTANCE.projectAlongDirection(pos, vec, vec2) >= -2.5) {
                            flag = true;
                            break label89;
                        }
                    }
                    flag = false;
                }
            }
            if (flag) {
                return vec2;
            }
        }
        Iterable iterable2 = collection;
        double value = 0.0;
        for (Object item2 : iterable2) {
            BlockPos pos2 = (BlockPos) item2;
            double value2 = (double) pos2.getX() + 0.5;
            value += value2;
        }
        double value3 = value / (double) collection.size();
        Iterable iterable3 = collection;
        double value4 = 0.0;
        for (Object item3 : iterable3) {
            BlockPos pos3 = (BlockPos) item3;
            double value5 = (double) pos3.getZ() + 0.5;
            value4 += value5;
        }
        double value6 = value4 / (double) collection.size();
        Iterable iterable4 = collection;
        double value7 = 0.0;
        for (Object item4 : iterable4) {
            BlockPos pos4 = (BlockPos) item4;
            double value8 = ((double) pos4.getX() + 0.5 - value3) * ((double) pos4.getX() + 0.5 - value3);
            value7 += value8;
        }
        Iterable iterable5 = collection;
        double value9 = 0.0;
        for (Object item5 : iterable5) {
            BlockPos pos5 = (BlockPos) item5;
            double value10 = ((double) pos5.getZ() + 0.5 - value6) * ((double) pos5.getZ() + 0.5 - value6);
            value9 += value10;
        }
        Iterable iterable6 = collection;
        double value11 = 0.0;
        for (Object item6 : iterable6) {
            BlockPos pos6 = (BlockPos) item6;
            double value12 = ((double) pos6.getX() + 0.5 - value3) * ((double) pos6.getZ() + 0.5 - value6);
            value11 += value12;
        }
        double value13 = 0.5 * Math.atan2((double) 2 * value11, value7 - value9);
        Vec3 vec3 = new Vec3(Math.cos(value13), 0.0, Math.sin(value13));
        return (value3 - vec.x) * vec3.x + (value6 - vec.z) * vec3.z < 0.0 ? vec3.scale(-1.0) : vec3;
    }

    public final MiningRoutePlan planVeinSequence(MiningNavigationGrid miningNavigationGrid, List list, double doubleVal, double doubleVal2, double doubleVal3, Vec3 vec, Vec3 vec2, double doubleVal4, boolean flag, int idx, double doubleVal5, Set set, List list2, Function1 callback) {
        double value3 = 0.0;
        double value4 = (doubleVal2 - 0.3) * (doubleVal2 - 0.3);
        Iterable iterable = list;
        Collection list3 = new ArrayList();
        boolean matched = false;
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            if (INSTANCE.isBlockExposed(pos, set)) {
                list3.add(item);
            }
        }
        List list4 = (List) list3;
        Map standPositions = miningNavigationGrid.getStandPositions();
        Collection list5 = new ArrayList();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(standPositions.entrySet()))) {
            long val = ((Number) entry.getKey()).longValue();
            Vec3 value = (Vec3) entry.getValue();
            Vec3 vec3 = value.add(0.0, doubleVal, 0.0);
            Iterable iterable2 = list4;
            Collection list6 = new ArrayList();
            for (Object item2 : iterable2) {
                BlockPos pos2 = (BlockPos) item2;
                if (new AABB(pos2).distanceToSqr(vec3) <= value4) {
                    list6.add(item2);
                }
            }
            List list7 = (List) list6;
            VeinMiningPlanner.StandSpot standSpot = list7.isEmpty() ? null : new VeinMiningPlanner.StandSpot(val, value, vec3, list7, INSTANCE.wallProximityPenalty(((Number) MapsKt.getValue(miningNavigationGrid.getClearanceScores(), Long.valueOf(val))).doubleValue()));
            if (standSpot != null) {
                VeinMiningPlanner.StandSpot standSpot2 = standSpot;
                list5.add(standSpot2);
            }
        }
        List list8 = (List) list5;
        Iterable iterable3 = list8;
        list3 = new HashSet();
        matched = false;
        for (Object item3 : iterable3) {
            VeinMiningPlanner.StandSpot standSpot3 = (VeinMiningPlanner.StandSpot) item3;
            Iterable reachableBlocks = standSpot3.getReachableBlocks();
            CollectionsKt.addAll(list3, reachableBlocks);
        }
        HashSet set2 = (HashSet) list3;
        if (set2.isEmpty()) {
            return new MiningRoutePlan(CollectionsKt.emptyList(), vec2);
        } else {
            Vec3 value2 = (Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(miningNavigationGrid.getOriginCellKey()));
            Vec3 vec4 = this.resolveSweepDirection(set2, value2, vec2);
            matched = false;
            Iterable iterable4 = set2;
            LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable4, 10)), 16));
            Map map2 = map;
            for (Object item4 : iterable4) {
                BlockPos pos3 = (BlockPos) item4;
                Double value5 = ((Number) callback.invoke(WorldUtils.getBlockStateOrCached(pos3))).doubleValue() - 1.5 * MiningVeinSiteEvaluator.INSTANCE.estimateSpreadYield(pos3, doubleVal3) - (MiningVeinSiteEvaluator.INSTANCE.getBlockWeight(pos3) == 1.0 ? 20.0 : 0.0);
                map2.put(item4, value5);
            }
            Map map3 = map2;
            HashMap map4 = new HashMap();
            ArrayList list9 = new ArrayList();
            map = null;
            VeinMiningPlanner.ShortestPathTree shortestPathTree = this.computeShortestPaths(miningNavigationGrid, miningNavigationGrid.getOriginCellKey());
            Iterable iterable5 = list8;
            Iterator it = iterable5.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item8 = it.next();
                    VeinMiningPlanner.StandSpot standSpot4 = (VeinMiningPlanner.StandSpot) item8;
                    if (standSpot4.getCellKey() != shortestPathTree.getSourceCell()) {
                        continue;
                    }
                    obj = (Double) item8;
                    break;
                }
            VeinMiningPlanner.StandSpot standSpot5 = (VeinMiningPlanner.StandSpot) obj;
            Vec3 vec5 = vec;
            double value6 = 1.0 / (doubleVal5 * 2.159);
            double value7 = doubleVal4 > 0.0 ? value6 / 0.3 : value6;
            double value8 = doubleVal4 > 0.0 ? 2.0 * value7 : 0.0;
            double value9 = 5.0 + 0.5 * value7;
            IntRef intRef = new IntRef();
            Function2 block = (blockTargetCandidate, boolVal) -> VeinMiningPlanner.tryResolveCandidateAim(intRef, doubleVal4, doubleVal2, list2, set, (VeinMiningPlanner.BlockTargetCandidate) blockTargetCandidate, ((java.lang.Boolean) boolVal).booleanValue());
            while (!set2.isEmpty() && list9.size() < 16 && intRef.element < 400) {
                ArrayList list10;
                byte sizeDp;
                int index;
                label446: {
                    list10 = new ArrayList();
                    value3 = 6.0;
                    sizeDp = 3;
                    if (standSpot5 != null) {
                        List reachableBlocks2 = standSpot5.getReachableBlocks();
                        if (reachableBlocks2 != null) {
                            Iterable iterable6 = reachableBlocks2;
                            double value10 = 6.0;
                            int index2;
                            if (iterable6 instanceof Collection && ((Collection) iterable6).isEmpty()) {
                                index2 = 0;
                            } else {
                                int index3 = 0;
                                for (Object item5 : iterable6) {
                                    BlockPos pos4 = (BlockPos) item5;
                                    if (set2.contains(pos4)) {
                                        if (++index3 < 0) {
                                            CollectionsKt.throwCountOverflow();
                                        }
                                    }
                                }
                                index2 = index3;
                            }
                            int index4 = index2;
                            value3 = value10;
                            index = index4;
                            break label446;
                        }
                    }
                    index = 0;
                }
                int index5 = index;
                double value11 = value3 * (double) Math.min(sizeDp, index5);
                for (VeinMiningPlanner.StandSpot standSpot6 : ((Iterable<VeinMiningPlanner.StandSpot>)(list8))) {
                    obj = (Double) shortestPathTree.getDistances().get(standSpot6.getCellKey());
                    if (obj != null) {
                        double value12 = ((Number)(obj)).doubleValue();
                        Iterable reachableBlocks3 = standSpot6.getReachableBlocks();
                        boolean matched2 = false;
                        Collection list11 = new ArrayList();
                        for (Object item6 : reachableBlocks3) {
                            BlockPos pos5 = (BlockPos) item6;
                            if (set2.contains(pos5)) {
                                list11.add(item6);
                            }
                        }
                        List list12 = (List) list11;
                        if (!list12.isEmpty()) {
                            boolean matched3 = standSpot6.getCellKey() != shortestPathTree.getSourceCell();
                            matched2 = matched3 && value12 > 2.0;
                            double value13 = !matched3 ? 0.0 : 5.0 + value11 + (matched2 ? value12 * value6 + value8 : value12 * value7);
                            double value14 = value13 + standSpot6.getWallPenalty() - value9 * (double) Math.min(6, list12.size() - 1);
                            for (BlockPos pos6 : ((Iterable<BlockPos>)(list12))) {
                                if (matched || !matched3 || !(this.projectAlongDirection(pos6, value2, vec4) < -2.5)) {
                                    Vec3 vec6 = WorldUtils.centerOf(pos6).subtract(standSpot6.getEyePos()).normalize();
                                    if (!(vec6.y > 0.866)) {
                                        list10.add(new VeinMiningPlanner.BlockTargetCandidate(pos6, standSpot6, vec6, value14 + 1.36 * MathKt.log2(Math.toDegrees(Math.acos(RangesKt.coerceIn(vec6.dot(vec5), -1.0, 1.0))) / 4.0 + 1.0) + ((Number) MapsKt.getValue(map3, pos6)).doubleValue(), matched3 ? value12 : 0.0));
                                    }
                                }
                            }
                        }
                    }
                }
                if (list10.isEmpty()) {
                    if (matched || !list9.isEmpty()) {
                        break;
                    }
                    matched = true;
                } else {
                    VeinMiningPlanner.BlockTargetCandidate blockTargetCandidate2 = null;
                    boolean matched4 = false;
                    Iterable iterable7 = list10;
                    for (VeinMiningPlanner.BlockTargetCandidate blockTargetCandidate3 : ((Iterable<VeinMiningPlanner.BlockTargetCandidate>)(CollectionsKt.sortedWith(iterable7, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         VeinMiningPlanner.BlockTargetCandidate cmpBlockTargetCandidate = (VeinMiningPlanner.BlockTargetCandidate)_cmpA3;
         Comparable cmpCost = cmpBlockTargetCandidate.getCost();
         cmpBlockTargetCandidate = (VeinMiningPlanner.BlockTargetCandidate)_cmpB3;
         Comparable cmpComparable = cmpCost;
         return ComparisonsKt.compareValues(cmpComparable, cmpBlockTargetCandidate.getCost());
      }))))) {
                        if (intRef.element >= 400) {
                            break;
                        }
                        if (set2.contains(blockTargetCandidate3.getBlockPos())) {
                            if ((Boolean) block.invoke(blockTargetCandidate3, false) || doubleVal4 > 0.0 && (Boolean) block.invoke(blockTargetCandidate3, true)) {
                                blockTargetCandidate2 = blockTargetCandidate3;
                                break;
                            }
                            if (KotlinReflectBridge.unboxInt(map4.merge(blockTargetCandidate3.getBlockPos(), 1, ((java.util.function.BiFunction) (arg, obj3) -> VeinMiningPlanner.applyMergeFunction(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj3)))) > 20) {
                                set2.remove(blockTargetCandidate3.getBlockPos());
                                matched4 = true;
                            }
                        }
                    }
                    if (blockTargetCandidate2 == null) {
                        if (matched4) {
                            continue;
                        }
                        break;
                    } else {
                        VeinMiningPlanner.StandSpot standSpot7 = blockTargetCandidate2.getStandSpot();
                        list9.add(new Triple(blockTargetCandidate2, shortestPathTree.getSourceCell(), this.reconstructSmoothedPath(miningNavigationGrid, shortestPathTree, standSpot7.getCellKey())));
                        set2.remove(blockTargetCandidate2.getBlockPos());
                        if (standSpot7.getCellKey() != shortestPathTree.getSourceCell()) {
                            shortestPathTree = this.computeShortestPaths(miningNavigationGrid, standSpot7.getCellKey());
                        }
                        standSpot5 = standSpot7;
                        vec5 = blockTargetCandidate2.getAimDirection();
                        value2 = standSpot7.getFeetPos();
                    }
                }
            }
            ArrayList list13 = new ArrayList();
            int index6 = 0;
            while (index6 < list9.size()) {
                int index7 = index6 + 1;
                while (index7 < list9.size() && ((VeinMiningPlanner.BlockTargetCandidate) ((Triple) list9.get(index7)).getFirst()).getTravelDistance() <= 2.0) {
                    index7++;
                }
                boolean matched5 = index6 == 0 && ((VeinMiningPlanner.BlockTargetCandidate) ((Triple) list9.get(0)).getFirst()).getTravelDistance() <= 2.0;
                int index8 = index7 - index6 + (matched5 ? idx : 0);
                boolean matched6 = doubleVal4 == 0.0 || (matched5 && idx > 0 ? !flag : index8 < 3);
                Iterable iterable8 = list9.subList(index6, index7);
                ArrayList list14 = new ArrayList();
                ArrayList list15 = new ArrayList();
                for (Object item7 : iterable8) {
                    Triple triple = (Triple) item7;
                    VeinMiningPlanner.BlockTargetCandidate blockTargetCandidate4 = (VeinMiningPlanner.BlockTargetCandidate) triple.component1();
                    Vec3 aimPoint = blockTargetCandidate4.getAimPoint();
                    boolean isCrouched = blockTargetCandidate4.isCrouched();
                    boolean matched7 = doubleVal4 == 0.0 || isCrouched == matched6 || (Boolean) block.invoke(blockTargetCandidate4, matched6);
                    if (!matched7) {
                        blockTargetCandidate4.setAimPoint(aimPoint);
                        blockTargetCandidate4.setCrouched(isCrouched);
                    }
                    if (matched7) {
                        list14.add(item7);
                    } else {
                        list15.add(item7);
                    }
                }
                Pair pair = new Pair(list14, list15);
                List list16 = (List) pair.component1();
                List list17 = (List) pair.component2();
                for (Triple triple2 : ((Iterable<kotlin.Triple>)(CollectionsKt.plus(list16, list17)))) {
                    VeinMiningPlanner.BlockTargetCandidate blockTargetCandidate5 = (VeinMiningPlanner.BlockTargetCandidate) triple2.component1();
                    long val2 = ((Number) triple2.component2()).longValue();
                    List list18 = (List) triple2.component3();
                    VeinMiningPlanner.StandSpot standSpot8 = blockTargetCandidate5.getStandSpot();
                    Collection collection = list13;
                    BlockPos blockPos = blockTargetCandidate5.getBlockPos();
                    Vec3 aimPoint2 = blockTargetCandidate5.getAimPoint();
                    boolean isCrouched2 = blockTargetCandidate5.isCrouched();
                    BlockPos pos7 = BlockPos.containing(standSpot8.getFeetPos().x, standSpot8.getFeetPos().y - 0.01, standSpot8.getFeetPos().z);
                    Vec3 vec7 = blockTargetCandidate5.isCrouched() ? standSpot8.getEyePos().add(0.0, doubleVal4, 0.0) : standSpot8.getEyePos();
                    collection.add(new PlannedBlockBreak(blockPos, aimPoint2, isCrouched2, pos7, standSpot8.getFeetPos(), vec7, standSpot8.getCellKey(), val2, list18, index8, doubleVal4 > 0.0 && blockTargetCandidate5.isCrouched() != matched6));
                }
                index6 = index7;
            }
            List list19 = list13;
            Vec3 vec8 = !matched ? vec4 : null;
            return new MiningRoutePlan(list19, vec8);
        }
    }

    public final List findPathFromPosition(MiningNavigationGrid miningNavigationGrid, Vec3 vec, long longVal) {
        int idx = MathKt.roundToInt(vec.x / 0.5);
        int index = MathKt.roundToInt(vec.z / 0.5);
        Iterable intRange = new IntRange(-2, 2);
        Collection list = new ArrayList();
        Iterator it = intRange.iterator();
        while (it.hasNext()) {
            int index2 = ((IntIterator) it).nextInt();
            int index3 = index2;
            Iterable intRange2 = new IntRange(-2, 2);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
            Iterator it2 = intRange2.iterator();
            while (it2.hasNext()) {
                int index4 = ((IntIterator) it2).nextInt();
                list2.add(INSTANCE.packGridCoords(idx + index3, index + index4));
            }
            Iterable iterable = (List) list2;
            CollectionsKt.addAll(list, iterable);
        }
        intRange = (List) list;
        list = new ArrayList();
        for (Object item : intRange) {
            long val = ((Number) item).longValue();
            Vec3 vec2 = (Vec3) miningNavigationGrid.getStandPositions().get(val);
            boolean matched;
            if (vec2 != null) {
                Vec3 vec3 = vec2;
                matched = Math.abs(vec3.y - vec.y) <= 1.0;
            } else {
                matched = false;
            }
            if (matched) {
                list.add(item);
            }
        }
        intRange = (List) list;
        Iterator it3 = intRange.iterator();
        Object obj;
        if (!it3.hasNext()) {
            obj = null;
        } else {
            list = (Collection) it3.next();
            if (!it3.hasNext()) {
                obj = list;
            } else {
                long val2 = ((Number) list).longValue();
                double distSq = ((Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(val2))).distanceToSqr(vec);
                do {
                    Object item2 = it3.next();
                    long val3 = ((Number) item2).longValue();
                    double distSq2 = ((Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(val3))).distanceToSqr(vec);
                    if (Double.compare(distSq, distSq2) > 0) {
                        list = (Collection) item2;
                        distSq = distSq2;
                    }
                } while (it3.hasNext());
                obj = list;
            }
        }
        if (obj != null) {
            long val4 = ((Number)(obj)).longValue();
            VeinMiningPlanner.ShortestPathTree shortestPathTree = this.computeShortestPaths(miningNavigationGrid, val4);
            return !shortestPathTree.getDistances().containsKey(longVal) ? null : CollectionsKt.plus(CollectionsKt.listOf(MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(val4))), this.reconstructSmoothedPath(miningNavigationGrid, shortestPathTree, longVal));
        } else {
            return null;
        }
    }

    public final boolean isBlockExposed(BlockPos pos, Set set) {
        Iterable DIRECTION_ENTRIES = VeinMiningPlanner.DirectionEntriesHolder.DIRECTION_ENTRIES;
        boolean flag;
        if (DIRECTION_ENTRIES instanceof Collection && ((Collection) DIRECTION_ENTRIES).isEmpty()) {
            flag = false;
        } else {
            Iterator it = DIRECTION_ENTRIES.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                Direction direction = (Direction) obj;
                BlockPos pos2 = pos.relative(direction);
                if (set.contains(pos2) || !INSTANCE.isFullBlock(pos2)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    private static final Vec3 sampleStepCell(IntRef intRef, IntRef intRef2, MiningNavigationGrid miningNavigationGrid, DoubleRef doubleRef, double doubleVal, int idx, int index) {
        long val = INSTANCE.packGridCoords(intRef.element + idx, intRef2.element + index);
        Vec3 vec = (Vec3) miningNavigationGrid.getStandPositions().get(val);
        if (vec != null) {
            Vec3 vec2 = vec;
            vec = Math.abs(vec2.y - doubleRef.element) <= 0.6 && ((Number) MapsKt.getValue(miningNavigationGrid.getClearanceScores(), Long.valueOf(val))).doubleValue() >= doubleVal ? vec2 : null;
        } else {
            vec = null;
        }
        return vec;
    }

    public static final Double cachedStandSurfaceY(HashMap map, Function2 block, Function2 block2, BlockPos pos) {
        Double value;
        if (map.containsKey(pos)) {
            value = (Double) map.get(pos);
        } else {
            Vec3 vec = MiningVeinSiteEvaluator.INSTANCE.resolveStandFootPosition(pos, block, block2);
            Double value2 = vec != null ? vec.y : null;
            map.put(pos, value2);
            value = value2;
        }
        return value;
    }

    public static final Pair findStandableColumnY(Function1 callback, HashSet set, int idx, int offset, double doubleVal) {
        int index = (int) Math.floor(doubleVal);
        Integer[] intVals = new Integer[] { index, index - 1, index + 1 };
        Iterator it = CollectionsKt.listOf(intVals).iterator();
        Pair pair;
        while (true) {
            if (!it.hasNext()) {
                pair = null;
                break;
            }
            label37: {
                int index2 = ((Number) it.next()).intValue();
                BlockPos pos = new BlockPos(idx, index2, offset);
                Double value = (Double) callback.invoke(pos);
                if (value != null) {
                    Double value2 = value;
                    double value3 = value2.doubleValue();
                    Double value4 = Math.abs(value3 - doubleVal) <= 0.6 ? value2 : null;
                    if (value4 != null) {
                        value3 = value4.doubleValue();
                        pair = TuplesKt.to(pos, value3);
                        break label37;
                    }
                }
                pair = null;
            }
            Pair pair2 = pair;
            if (pair2 != null) {
                pair = pair2;
                break;
            }
        }
        if (pair != null) {
            Pair pair3 = pair;
            set.add(pair3.getFirst());
            pair = pair3;
        } else {
            pair = null;
        }
        return pair;
    }

    public static final Pair resolveStandCell(Function3 content, int idx, int offset, double doubleVal) {
        double value = (double) idx * 0.5;
        double value2 = (double) offset * 0.5;
        Integer[] intVals = new Integer[2];
        intVals[0] = (int) Math.floor(value - 0.3);
        intVals[1] = (int) Math.floor(value + 0.3);
        Iterable iterable = SetsKt.setOf(intVals);
        Collection list = new ArrayList();
        for (Object item : iterable) {
            int index = ((Number) item).intValue();
            Integer[] intVals2 = new Integer[] { (int) Math.floor(value2 - 0.3), (int) Math.floor(value2 + 0.3) };
            Iterable iterable2 = SetsKt.setOf(intVals2);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item2 : iterable2) {
                int index2 = ((Number) item2).intValue();
                list2.add((Pair) content.invoke(index, index2, doubleVal));
            }
            Iterable iterable3 = (List) list2;
            CollectionsKt.addAll(list, iterable3);
        }
        List list3 = (List) list;
        Iterable iterable4 = CollectionsKt.asReversed(list3);
        Iterator it = iterable4.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
                obj = item3;
            } else {
                Pair pair = (Pair) item3;
                double value3 = pair != null ? ((Number) pair.getSecond()).doubleValue() : Double.NEGATIVE_INFINITY;
                do {
                    Object item4 = it.next();
                    Pair pair2 = (Pair) item4;
                    double value4 = pair2 != null ? ((Number) pair2.getSecond()).doubleValue() : Double.NEGATIVE_INFINITY;
                    if (Double.compare(value3, value4) < 0) {
                        item3 = item4;
                        value3 = value4;
                    }
                } while (it.hasNext());
                obj = item3;
            }
        }
        Pair pair3 = (Pair) obj;
        if (pair3 != null) {
            Iterable iterable5 = list3;
            boolean matched;
            if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                matched = false;
            } else {
                Iterator it2 = iterable5.iterator();
                matched = false;
                while (it2.hasNext()) {
                    Object item5 = it2.next();
                    Pair pair4 = (Pair) item5;
                    if (pair4 == null || ((Number) pair3.getSecond()).doubleValue() - ((Number) pair4.getSecond()).doubleValue() > 0.6) {
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched && !(Math.abs(((Number) pair3.getSecond()).doubleValue() - doubleVal) > 0.6)) {
                return TuplesKt.to(pair3.getFirst(), new Vec3(value, ((Number) pair3.getSecond()).doubleValue(), value2));
            }
        }
        return null;
    }

    public static final boolean cachedIsFullBlock(HashMap map, BlockPos pos) {
        Map map2 = map;
        Object obj = map2.get(pos);
        Object item;
        if (obj == null) {
            Boolean isFullBlock = INSTANCE.isFullBlock(pos);
            map2.put(pos, isFullBlock);
            item = isFullBlock;
        } else {
            item = obj;
        }
        return (Boolean) item;
    }

    public static final double measureWallClearanceWithCache(Function1 callback, Vec3 vec) {
        return INSTANCE.measureWallClearance(vec, callback);
    }

    public static final Long resolveNeighborCell(MiningNavigationGrid miningNavigationGrid, long longVal, int idx, int index) {
        Long val = INSTANCE.packGridCoords(INSTANCE.unpackGridX(longVal) + idx, INSTANCE.unpackGridZ(longVal) + index);
        long val2 = val.longValue();
        Vec3 vec = (Vec3) miningNavigationGrid.getStandPositions().get(val2);
        boolean flag;
        if (vec != null) {
            Vec3 vec2 = vec;
            flag = Math.abs(vec2.y - ((Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(longVal))).y) <= 0.6;
        } else {
            flag = false;
        }
        return flag ? val : null;
    }

    public static final Long previousPathCell(VeinMiningPlanner.ShortestPathTree shortestPathTree, long longVal) {
        return longVal == shortestPathTree.getSourceCell() ? null : (Long) MapsKt.getValue(shortestPathTree.getPredecessors(), Long.valueOf(longVal));
    }

    public static final boolean isBlockNotIgnored(Set set, BlockPos pos, BlockState blockState) {
        return !set.contains(pos);
    }

    public static final boolean tryResolveCandidateAim(IntRef intRef, double doubleVal, double doubleVal2, List list, Set set, VeinMiningPlanner.BlockTargetCandidate blockTargetCandidate, boolean flag) {
        int idx = intRef.element++;
        blockTargetCandidate.setCrouched(flag);
        Vec3 vec = flag ? blockTargetCandidate.getStandSpot().getEyePos().add(0.0, doubleVal, 0.0) : blockTargetCandidate.getStandSpot().getEyePos();
        blockTargetCandidate.setAimPoint(INSTANCE.findValidAimPoint(blockTargetCandidate.getBlockPos(), vec, doubleVal2, list, set));
        return blockTargetCandidate.getAimPoint() != null;
    }

    public static final Integer applyMergeFunction(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1) };
        CARDINAL_OFFSETS = CollectionsKt.listOf(pairs);
        pairs = new Pair[] { TuplesKt.to(1, 1), TuplesKt.to(1, -1), TuplesKt.to(-1, 1), TuplesKt.to(-1, -1) };
        DIAGONAL_OFFSETS = CollectionsKt.listOf(pairs);
        pairs = new Pair[] { TuplesKt.to(0.2, 0.0), TuplesKt.to(-0.2, 0.0), TuplesKt.to(0.0, 0.2), TuplesKt.to(0.0, -0.2) };
        AIM_SAMPLE_OFFSETS = CollectionsKt.listOf(pairs);
    }


    public static final class BlockTargetCandidate {

        public final BlockPos blockPos;

        public final VeinMiningPlanner.StandSpot standSpot;

        public final Vec3 aimDirection;

        public final double cost;

        public final double travelDistance;

        public Vec3 aimPoint;

        public boolean crouched;

        public BlockTargetCandidate(BlockPos blockPos2, VeinMiningPlanner.StandSpot standSpot2, Vec3 aimDirection2, double cost2, double travelDistance2) {
            this.blockPos = blockPos2;
            this.standSpot = standSpot2;
            this.aimDirection = aimDirection2;
            this.cost = cost2;
            this.travelDistance = travelDistance2;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final VeinMiningPlanner.StandSpot getStandSpot() {
            return this.standSpot;
        }

        public final Vec3 getAimDirection() {
            return this.aimDirection;
        }

        public final double getCost() {
            return this.cost;
        }

        public final double getTravelDistance() {
            return this.travelDistance;
        }

        public final Vec3 getAimPoint() {
            return this.aimPoint;
        }

        public final void setAimPoint(Vec3 aimPoint2) {
            this.aimPoint = aimPoint2;
        }

        public final boolean isCrouched() {
            return this.crouched;
        }

        public final void setCrouched(boolean crouched2) {
            this.crouched = crouched2;
        }
    }


    public static final class DirectionEntriesHolder {

        public static final EnumEntries DIRECTION_ENTRIES = EnumEntriesKt.enumEntries(Direction.values());
    }

    public static final class ShortestPathTree {

        public final long sourceCell;

        public final Map distances;

        public final Map predecessors;

        public ShortestPathTree(long sourceCell2, Map distances2, Map predecessors2) {
            this.sourceCell = sourceCell2;
            this.distances = distances2;
            this.predecessors = predecessors2;
        }

        public final long getSourceCell() {
            return this.sourceCell;
        }

        public final Map getDistances() {
            return this.distances;
        }

        public final Map getPredecessors() {
            return this.predecessors;
        }
    }

    public static final class StandSpot {

        public final long cellKey;

        public final Vec3 feetPos;

        public final Vec3 eyePos;

        public final List reachableBlocks;

        public final double wallPenalty;

        public StandSpot(long cellKey2, Vec3 feetPos2, Vec3 eyePos2, List reachableBlocks2, double wallPenalty2) {
            this.cellKey = cellKey2;
            this.feetPos = feetPos2;
            this.eyePos = eyePos2;
            this.reachableBlocks = reachableBlocks2;
            this.wallPenalty = wallPenalty2;
        }

        public final long getCellKey() {
            return this.cellKey;
        }

        public final Vec3 getFeetPos() {
            return this.feetPos;
        }

        public final Vec3 getEyePos() {
            return this.eyePos;
        }

        public final List getReachableBlocks() {
            return this.reachableBlocks;
        }

        public final double getWallPenalty() {
            return this.wallPenalty;
        }
    }



}
