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
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.core.MiningAimCandidate;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.route.VeinPlanStopReason;
public final class VeinBlockSelector {

    public static final VeinBlockSelector INSTANCE = new VeinBlockSelector();

    public final VeinTargetPlan computeVeinTargetPlan(MiningNavigationGrid miningNavigationGrid, List list, double doubleVal, double doubleVal2, double doubleVal3, Vec3 vec, BlockPos pos2, List list2, Set set, Function1 callback, double doubleVal4, MouseGcdGrid mouseGcdGrid, VeinLineOfSightCache veinLineOfSightCache, Double doubleVal5, BlockPos pos3, Vec3 vec2, boolean flag) {
        double value2 = 0.0;
        long nowNanos = System.nanoTime();
        double value3 = doubleVal2 - 0.3;
        Iterable iterable = list;
        Collection list3 = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos4 = (BlockPos) item;
            if (!Objects.equals(pos4, pos2) && VeinMiningPlanner.INSTANCE.isBlockExposed(pos4, set)) {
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
                BlockPos pos5 = (BlockPos) item2;
                if (new AABB(pos5).distanceToSqr(vec3) <= value3 * value3) {
                    list6.add(item2);
                }
            }
            List list7 = (List) list6;
            VeinBlockSelector.TimestampHolder timestampHolder = list7.isEmpty() ? null : new VeinBlockSelector.TimestampHolder(val, value, vec3, list7, VeinMiningPlanner.INSTANCE.wallProximityPenalty(((Number) MapsKt.getValue(miningNavigationGrid.getClearanceScores(), Long.valueOf(val))).doubleValue()));
            if (timestampHolder != null) {
                VeinBlockSelector.TimestampHolder timestampHolder2 = timestampHolder;
                list5.add(timestampHolder2);
            }
        }
        List list8 = (List) list5;
        Iterable iterable3 = list8;
        list3 = new HashSet();
        for (Object item3 : iterable3) {
            VeinBlockSelector.TimestampHolder timestampHolder3 = (VeinBlockSelector.TimestampHolder) item3;
            Iterable items = timestampHolder3.getItems();
            CollectionsKt.addAll(list3, items);
        }
        HashSet set2 = (HashSet) list3;
        Iterable iterable4 = list4;
        Collection list9 = new ArrayList();
        for (Object item4 : iterable4) {
            BlockPos pos6 = (BlockPos) item4;
            if (!set2.contains(pos6)) {
                list9.add(item4);
            }
        }
        List list10 = (List) list9;
        Iterable iterable5 = set2;
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable5, 10)), 16));
        Map map2 = map;
        for (Object item5 : iterable5) {
            BlockPos pos7 = (BlockPos) item5;
            Iterable entries = VeinBlockSelector.EntriesHolder.entries;
            Collection list11 = new ArrayList();
            for (Object item6 : entries) {
                Direction direction = (Direction) item6;
                BlockPos pos8 = pos7.relative(direction);
                if (set.contains(pos8) || !VeinMiningPlanner.INSTANCE.isFullBlock(pos8)) {
                    list11.add(item6);
                }
            }
            List list12 = (List) list11;
            map2.put(item5, list12);
        }
        Map map3 = map2;
        HashMap map4 = new HashMap();
        for (VeinBlockSelector.TimestampHolder timestampHolder4 : ((Iterable<VeinBlockSelector.TimestampHolder>)(list8))) {
            for (BlockPos pos9 : ((Iterable<BlockPos>)(timestampHolder4.getItems()))) {
                if (this.resolveVecForBlockPos(pos9, timestampHolder4.getVecPrimary()).y <= 0.866 && this.resolveScoreForBlockPos(pos9, (List) MapsKt.getValue(map3, pos9), timestampHolder4.getVecPrimary()) != null) {
                    map4.merge(pos9, 1, ((java.util.function.BiFunction) (arg, obj) -> VeinBlockSelector.resolveIndexForFunction(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
                }
            }
        }
        ArrayList list13 = new ArrayList();
        Iterable iterable6 = set2;
        Collection list14 = new ArrayList();
        for (Object item7 : iterable6) {
            BlockPos pos10 = (BlockPos) item7;
            if (!map4.containsKey(pos10)) {
                list14.add(item7);
            }
        }
        for (BlockPos pos11 : ((Iterable<BlockPos>)((List) list14))) {
            set2.remove(pos11);
            list13.add(new VeinBlockCandidate(pos11, false, false));
        }
        if (set2.isEmpty()) {
            return new VeinTargetPlan(CollectionsKt.emptyList(), VeinPlanStopReason.COVERED, list13, list10, vec2, 0, 0, 0, System.nanoTime() - nowNanos);
        } else {
            Object item12 = null;
            item12 = MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(miningNavigationGrid.getOriginCellKey()));
            Vec3 vec4 = VeinMiningPlanner.INSTANCE.resolveSweepDirection(set2, (Vec3) item12, vec2);
            boolean matched = false;
            Iterable iterable7 = set2;
            LinkedHashMap map5 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable7, 10)), 16));
            Map map6 = map5;
            for (Object item8 : iterable7) {
                BlockPos pos12 = (BlockPos) item8;
                Double value4 = ((Number) callback.invoke(WorldUtils.getBlockStateOrCached(pos12))).doubleValue() - 1.5 * MiningVeinSiteEvaluator.INSTANCE.estimateSpreadYield(pos12, doubleVal3) - (MiningVeinSiteEvaluator.INSTANCE.getBlockWeight(pos12) == 1.0 ? 10.0 : 0.0);
                map6.put(item8, value4);
            }
            Map map7 = map6;
            Iterable iterable8 = set2;
            LinkedHashMap map8 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable8, 10)), 16));
            Map map9 = map8;
            for (Object item9 : iterable8) {
                BlockPos pos13 = (BlockPos) item9;
                Boolean isStandableOre = MiningVeinSiteEvaluator.INSTANCE.isStandableOre(WorldUtils.getBlockStateOrCached(pos13));
                map9.put(item9, isStandableOre);
            }
            Map map10 = map9;
            Function2 block = set.isEmpty() ? null : ((kotlin.jvm.functions.Function2) (pos, blockState) -> VeinBlockSelector.matchesItemSet(set, (BlockPos) pos, (BlockState) blockState));
            HashMap map11 = new HashMap();
            HashSet set3 = new HashSet();
            HashSet set4 = new HashSet();
            HashSet set5 = new HashSet();
            ArrayList list15 = new ArrayList();
            VeinMiningPlanner.ShortestPathTree shortestPathTree = null;
            shortestPathTree = VeinMiningPlanner.INSTANCE.computeShortestPaths(miningNavigationGrid, miningNavigationGrid.getOriginCellKey());
            Iterable iterable9 = list8;
            Iterator it = iterable9.iterator();
            Object item13;
            item13 = null;
            while (it.hasNext()) {
                    Object item14 = it.next();
                    VeinBlockSelector.TimestampHolder timestampHolder5 = (VeinBlockSelector.TimestampHolder) item14;
                    if (timestampHolder5.getTimestamp() != shortestPathTree.getSourceCell()) {
                        continue;
                    }
                    item13 = (Double) item14;
                    break;
                }
            VeinBlockSelector.TimestampHolder timestampHolder6 = (VeinBlockSelector.TimestampHolder) item13;
            ObjectRef objectRef = new ObjectRef();
            objectRef.element = vec.normalize();
            BlockPos pos14 = pos3;
            double value5 = this.transformDistancePrimary(doubleVal4);
            double value6 = 5.0 + 0.5 * value5;
            int idx = 0;
            IntRef intRef = new IntRef();
            IntRef intRef2 = new IntRef();
            VeinPlanStopReason COVERED = VeinPlanStopReason.COVERED;
            while (!set2.isEmpty()) {
                if (list15.size() >= 16) {
                    COVERED = VeinPlanStopReason.PICK_CAP;
                    break;
                }
                if (idx >= 400) {
                    COVERED = VeinPlanStopReason.CHECK_CAP;
                    break;
                }
                byte sizeDp;
                PriorityQueue priorityQueue;
                int index;
                label447: {
                    priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         VeinBlockSelector.BlockPosHolder cmpBlockPosHolder = (VeinBlockSelector.BlockPosHolder)_cmpA1;
         Comparable cmpDistance = cmpBlockPosHolder.getDistance();
         cmpBlockPosHolder = (VeinBlockSelector.BlockPosHolder)_cmpB1;
         Comparable cmpComparable = cmpDistance;
         return ComparisonsKt.compareValues(cmpComparable, cmpBlockPosHolder.getDistance());
      }));
                    value2 = 6.0;
                    sizeDp = 3;
                    if (timestampHolder6 != null) {
                        List items2 = timestampHolder6.getItems();
                        if (items2 != null) {
                            Iterable iterable10 = items2;
                            double value7 = 6.0;
                            int index2;
                            if (iterable10 instanceof Collection && ((Collection) iterable10).isEmpty()) {
                                index2 = 0;
                            } else {
                                int index3 = 0;
                                for (Object item10 : iterable10) {
                                    BlockPos pos15 = (BlockPos) item10;
                                    if (set2.contains(pos15)) {
                                        if (++index3 < 0) {
                                            CollectionsKt.throwCountOverflow();
                                        }
                                    }
                                }
                                index2 = index3;
                            }
                            int index4 = index2;
                            value2 = value7;
                            index = index4;
                            break label447;
                        }
                    }
                    index = 0;
                }
                int index5 = index;
                double value8 = value2 * (double) Math.min(sizeDp, index5);
                if (pos14 != null) {
                    item13 = INSTANCE.transformVec((Vec3) item12, pos14);
                } else {
                    item13 = null;
                }
                Vec3 vec5 = (Vec3) item13;
                BlockPos pos16 = list15.isEmpty() ? pos2 : ((VeinBreakSample) CollectionsKt.last(list15)).getBlockPos();
                for (VeinBlockSelector.TimestampHolder timestampHolder7 : ((Iterable<VeinBlockSelector.TimestampHolder>)(list8))) {
                    item13 = (Double) shortestPathTree.getDistances().get(timestampHolder7.getTimestamp());
                    if (item13 != null) {
                        double value9 = ((Number)(item13)).doubleValue();
                        Iterable items3 = timestampHolder7.getItems();
                        Collection list16 = new ArrayList();
                        for (Object item11 : items3) {
                            BlockPos pos17 = (BlockPos) item11;
                            if (set2.contains(pos17)) {
                                list16.add(item11);
                            }
                        }
                        List list17 = (List) list16;
                        if (!list17.isEmpty()) {
                            boolean matched2 = timestampHolder7.getTimestamp() != shortestPathTree.getSourceCell();
                            double value10 = !matched2 ? 0.0 : (flag && list15.isEmpty() ? value9 * value5 * 0.3 : 5.0 + value8 + value9 * value5 * 3.0);
                            double value11 = matched2 && vec5 != null ? 40.0 * Math.abs((timestampHolder7.getVec().x - ((Vec3) item12).x) * vec5.x + (timestampHolder7.getVec().z - ((Vec3) item12).z) * vec5.z) : 0.0;
                            double value12 = value10 + value11 + timestampHolder7.getDistance() - value6 * (double) Math.min(6, list17.size() - 1);
                            for (BlockPos pos18 : ((Iterable<BlockPos>)(list17))) {
                                if ((matched || !matched2 || !(VeinMiningPlanner.INSTANCE.projectAlongDirection(pos18, (Vec3) item12, vec4) < -2.5)) && (!(doubleVal3 > 0.0) || pos16 == null || pos18.distChessboard(pos16) > 1) && !set3.contains(TuplesKt.to(timestampHolder7.getTimestamp(), pos18))) {
                                    Vec3 vec6 = this.resolveVecForBlockPos(pos18, timestampHolder7.getVecPrimary());
                                    if (!(vec6.y > 0.866)) {
                                        item13 = this.resolveScoreForBlockPos(pos18, (List) MapsKt.getValue(map3, pos18), timestampHolder7.getVecPrimary());
                                        if (item13 != null) {
                                            double value13 = ((Number)(item13)).doubleValue();
                                            double value14 = 1.36 * MathKt.log2(Math.toDegrees(Math.acos(RangesKt.coerceIn(vec6.dot((Vec3) objectRef.element), -1.0, 1.0))) / 4.0 + 1.0);
                                            double value15 = this.transformDistanceSecondary(value13);
                                            double value16;
                                            if (pos14 != null) {
                                                if (vec5 != null) {
                                                    value16 = 40.0 * Math.abs((double) (pos18.getX() - pos14.getX()) * vec5.x + (double) (pos18.getZ() - pos14.getZ()) * vec5.z);
                                                } else {
                                                    value16 = 0.0;
                                                }
                                                double value17 = value16;
                                                value16 = value17 + 10.0 * (double) Math.abs(pos18.getY() - pos14.getY());
                                            } else {
                                                value16 = 0.0;
                                            }
                                            double value18 = value16;
                                            priorityQueue.add(new VeinBlockSelector.BlockPosHolder(pos18, timestampHolder7, value12 + value14 + value18 + ((Number) MapsKt.getValue(map7, pos18)).doubleValue() + this.resolveDistanceForVec(timestampHolder7.getVec(), pos18) + value15, value15));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (priorityQueue.isEmpty()) {
                    if (matched || !list15.isEmpty()) {
                        COVERED = VeinPlanStopReason.NO_OPTION;
                        break;
                    }
                    matched = true;
                } else {
                    VeinBlockSelector.BlockPosHolder blockPosHolder = null;
                    boolean matched3 = false;
                    while (!priorityQueue.isEmpty()) {
                        VeinBlockSelector.BlockPosHolder blockPosHolder2 = (VeinBlockSelector.BlockPosHolder) priorityQueue.poll();
                        BlockPos blockPos = blockPosHolder2.getBlockPos();
                        if (set2.contains(blockPos)) {
                            if (blockPosHolder2.getContext() != null) {
                                blockPosHolder = blockPosHolder2;
                                break;
                            }
                            Vec3 vecPrimary = blockPosHolder2.getTimestampHolder().getVecPrimary();
                            MiningAimCandidate miningAimCandidate = veinLineOfSightCache.resolveContextForVec(vecPrimary, blockPos);
                            MiningAimCandidate miningAimCandidate2;
                            if (miningAimCandidate != null) {
                                MiningAimCandidate miningAimCandidate3 = miningAimCandidate;
                                miningAimCandidate2 = INSTANCE.canHandleVecPrimary(vecPrimary, miningAimCandidate3.getHitPoint(), list2) ? miningAimCandidate3 : null;
                            } else {
                                miningAimCandidate2 = null;
                            }
                            MiningAimCandidate miningAimCandidate4 = miningAimCandidate2;
                            if (miningAimCandidate4 == null) {
                                if (idx >= 400) {
                                    continue;
                                }
                                idx++;
                                miningAimCandidate4 = resolveContextForObjectRef(objectRef, mouseGcdGrid, set5, intRef, doubleVal2, list2, set, set4, intRef2, value3, block, blockPos, vecPrimary);
                                if (miningAimCandidate4 != null && (Boolean) MapsKt.getValue(map10, blockPos)) {
                                    veinLineOfSightCache.applyVec(vecPrimary, blockPos, miningAimCandidate4);
                                }
                            }
                            if (miningAimCandidate4 != null && !(miningAimCandidate4.getScore() > 70.0)) {
                                blockPosHolder2.setContext(miningAimCandidate4);
                                blockPosHolder2.setDistance(blockPosHolder2.getDistance() + this.transformDistanceSecondary(miningAimCandidate4.getScore()) - blockPosHolder2.getDistancePrimary() + (miningAimCandidate4.isFallback() ? 60.0 : 0.0));
                                priorityQueue.add(blockPosHolder2);
                            } else {
                                set3.add(TuplesKt.to(blockPosHolder2.getTimestampHolder().getTimestamp(), blockPos));
                                int index6 = KotlinReflectBridge.unboxInt(map11.merge(blockPos, 1, ((java.util.function.BiFunction) (arg, obj5) -> VeinBlockSelector.resolveIndexForFunctionPrimary(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj5))));
                                if (index6 >= ((Number) MapsKt.getValue(map4, blockPos)).intValue() || index6 > 20) {
                                    if (index6 > 20) {
                                        set5.add(blockPos);
                                    }
                                    set2.remove(blockPos);
                                    list13.add(new VeinBlockCandidate(blockPos, set4.contains(blockPos), set5.contains(blockPos)));
                                    matched3 = true;
                                }
                            }
                        }
                    }
                    if (blockPosHolder == null) {
                        if (!matched3 && idx < 400) {
                            COVERED = VeinPlanStopReason.NO_OPTION;
                            break;
                        }
                    } else {
                        VeinBlockSelector.TimestampHolder timestampHolder8 = blockPosHolder.getTimestampHolder();
                        if (doubleVal5 != null && timestampHolder8.getTimestamp() != shortestPathTree.getSourceCell() && this.resolveDistanceForContext(miningNavigationGrid, shortestPathTree, timestampHolder8.getTimestamp()) > doubleVal5) {
                            COVERED = VeinPlanStopReason.TAIL;
                            break;
                        }
                        MiningAimCandidate context = blockPosHolder.getContext();
                        list15.add(new VeinBreakSample(blockPosHolder.getBlockPos(), context.getHitPoint(), (BlockPos) MapsKt.getValue(miningNavigationGrid.getSupportBlocks(), Long.valueOf(timestampHolder8.getTimestamp())), timestampHolder8.getVec(), timestampHolder8.getVecPrimary(), timestampHolder8.getTimestamp(), shortestPathTree.getSourceCell(), VeinMiningPlanner.INSTANCE.reconstructSmoothedPath(miningNavigationGrid, shortestPathTree, timestampHolder8.getTimestamp()), context.isFallback()));
                        set2.remove(blockPosHolder.getBlockPos());
                        if (timestampHolder8.getTimestamp() != shortestPathTree.getSourceCell()) {
                            shortestPathTree = VeinMiningPlanner.INSTANCE.computeShortestPaths(miningNavigationGrid, timestampHolder8.getTimestamp());
                        }
                        timestampHolder6 = timestampHolder8;
                        objectRef.element = context.getHitPoint().subtract(timestampHolder8.getVecPrimary()).normalize();
                        item12 = timestampHolder8.getVec();
                        pos14 = blockPosHolder.getBlockPos();
                    }
                }
            }
            List list18 = list15;
            List list19 = list13;
            List list20 = list18;
            Vec3 vec7 = !matched ? vec4 : null;
            int element = intRef.element;
            int element2 = intRef2.element;
            long val2 = System.nanoTime() - nowNanos;
            int index7 = element2;
            int index8 = element;
            Vec3 vec8 = vec7;
            return new VeinTargetPlan(list20, COVERED, list19, list10, vec8, idx, index8, index7, val2);
        }
    }

    public final double transformDistance(double doubleVal) {
        return 4.6 + 13.0 / this.transformDistancePrimary(doubleVal);
    }

    public final double transformDistancePrimary(double doubleVal) {
        return 1.0 / (doubleVal * 2.159) / 0.3;
    }

    private Vec3 resolveVecForBlockPos(BlockPos pos, Vec3 vec) {
        return WorldUtils.centerOf(pos).subtract(vec).normalize();
    }

    private Double resolveScoreForBlockPos(BlockPos pos, List list, Vec3 vec) {
        Vec3 vec2 = new Vec3(RangesKt.coerceIn(vec.x, (double) pos.getX(), (double) pos.getX() + 1.0), RangesKt.coerceIn(vec.y, (double) pos.getY(), (double) pos.getY() + 1.0), RangesKt.coerceIn(vec.z, (double) pos.getZ(), (double) pos.getZ() + 1.0));
        Double value = null;
        for (Direction direction : ((Iterable<Direction>)(list))) {
            Vec3 vec3 = new Vec3((double) direction.getStepX(), (double) direction.getStepY(), (double) direction.getStepZ());
            Vec3 vec4 = vec.subtract(WorldUtils.centerOf(pos).add(vec3.scale(0.5)));
            if (!(vec4.dot(vec3) <= 0.0) && !(this.resolveDistanceForVecAlt(vec, vec2, vec3) > 70.0)) {
                double value2 = Math.toDegrees(Math.acos(RangesKt.coerceIn(vec4.normalize().dot(vec3), -1.0, 1.0)));
                value = Math.min(value != null ? value : value2, value2);
            }
        }
        return value;
    }

    private List resolveItemsForBlockPos(BlockPos pos, Vec3 vec) {
        ArrayList list = new ArrayList();
        for (Direction direction : ((Iterable<Direction>)(VeinBlockSelector.EntriesHolder.entries))) {
            Vec3 vec2 = new Vec3((double) direction.getStepX(), (double) direction.getStepY(), (double) direction.getStepZ());
            Vec3 vec3 = WorldUtils.centerOf(pos).add(vec2.scale(0.5));
            if (!(vec.subtract(vec3).dot(vec2) <= 0.0)) {
                Iterator it = VeinBlockSelector.BlockFaceOffsets.getItemsPrimary().iterator();
                while (it.hasNext()) {
                    double value = ((Number) it.next()).doubleValue();
                    Iterator it2 = VeinBlockSelector.BlockFaceOffsets.getItemsPrimary().iterator();
                    while (it2.hasNext()) {
                        double value2 = ((Number) it2.next()).doubleValue();
                        Collection collection = list;
                        Vec3 vec4 = switch(direction.getAxis()) {
                            case X ->
                                new Vec3(vec3.x, (double) pos.getY() + value, (double) pos.getZ() + value2);
                            case Y ->
                                new Vec3((double) pos.getX() + value, vec3.y, (double) pos.getZ() + value2);
                            default ->
                                new Vec3((double) pos.getX() + value, (double) pos.getY() + value2, vec3.z);
                        };
                        collection.add(vec4);
                    }
                }
            }
        }
        return list;
    }

    private double computeDistance(BlockHitResult blockHitResult, BlockPos pos) {
        Vec3 vec = blockHitResult.getLocation().subtract((double) pos.getX(), (double) pos.getY(), (double) pos.getZ());
        Pair pair = switch(blockHitResult.getDirection().getAxis()) {
            case X ->
                TuplesKt.to(vec.y, vec.z);
            case Y ->
                TuplesKt.to(vec.x, vec.z);
            default ->
                TuplesKt.to(vec.x, vec.y);
        };
        double value = ((Number) pair.component1()).doubleValue();
        double value2 = ((Number) pair.component2()).doubleValue();
        double[] doubleVals = new double[] { 1.0 - value, value2, 1.0 - value2 };
        return ComparisonsKt.minOf(value, doubleVals);
    }

    private Vec3 resolveVecForBlockPos(BlockPos pos, Vec3 vec, Vec3 vec2) {
        Vec3 vec3 = vec.subtract((double) pos.getX(), (double) pos.getY(), (double) pos.getZ());
        Iterable entries = VeinBlockSelector.EntriesHolder.entries;
        Collection list = new ArrayList();
        for (Object item : entries) {
            Direction direction = (Direction) item;
            double value = direction.getAxisDirection() == AxisDirection.POSITIVE ? 1.0 : 0.0;
            double value2 = direction.getAxis().choose(vec2.x, vec2.y, vec2.z) - direction.getAxis().choose((double) pos.getX(), (double) pos.getY(), (double) pos.getZ());
            if (value == 1.0 ? value2 > 1.0 : value2 < 0.0) {
                list.add(item);
            }
        }
        entries = (List) list;
        Iterator it = entries.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                Direction direction2 = (Direction) item2;
                double value3 = direction2.getAxisDirection() == AxisDirection.POSITIVE ? 1.0 : 0.0;
                double value4 = Math.abs(direction2.getAxis().choose(vec3.x, vec3.y, vec3.z) - value3);
                do {
                    Object item3 = it.next();
                    Direction direction3 = (Direction) item3;
                    double value5 = direction3.getAxisDirection() == AxisDirection.POSITIVE ? 1.0 : 0.0;
                    double value6 = Math.abs(direction3.getAxis().choose(vec3.x, vec3.y, vec3.z) - value5);
                    if (Double.compare(value4, value6) > 0) {
                        item2 = item3;
                        value4 = value6;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        obj = (Direction) obj;
        if ((Direction) obj == null) {
            obj = Direction.UP;
        }
        Direction direction4 = (Direction) obj;
        return new Vec3((double) direction4.getStepX(), (double) direction4.getStepY(), (double) direction4.getStepZ());
    }

    public final double resolveDistanceForBlockPos(BlockPos pos, Vec3 vec, Vec3 vec2) {
        return this.resolveDistanceForVecAlt(vec2, vec, this.resolveVecForBlockPos(pos, vec, vec2));
    }

    private double resolveDistanceForVec(Vec3 vec, Vec3 vec2, Direction direction) {
        return this.resolveDistanceForVecAlt(vec, vec2, new Vec3((double) direction.getStepX(), (double) direction.getStepY(), (double) direction.getStepZ()));
    }

    private double resolveDistanceForVecAlt(Vec3 vec, Vec3 vec2, Vec3 vec3) {
        return Math.toDegrees(Math.acos(RangesKt.coerceIn(vec.subtract(vec2).normalize().dot(vec3), -1.0, 1.0)));
    }

    private double resolveDistanceForVec(Vec3 vec, BlockPos pos) {
        double value = Math.hypot((double) pos.getX() + 0.5 - vec.x, (double) pos.getZ() + 0.5 - vec.z);
        return 200.0 * RangesKt.coerceAtLeast(3.0 - value, 0.0) + 150.0 * RangesKt.coerceAtLeast(2.5 - value, 0.0) + 200.0 * RangesKt.coerceAtLeast(value - 4.5, 0.0);
    }

    private double transformDistanceSecondary(double doubleVal) {
        return 2.5 * RangesKt.coerceAtLeast(doubleVal - 30.0, 0.0);
    }

    private Vec3 transformVec(Vec3 vec, BlockPos pos) {
        double value = (double) pos.getX() + 0.5 - vec.x;
        double value2 = (double) pos.getZ() + 0.5 - vec.z;
        double value3 = Math.hypot(value, value2);
        return value3 < 1.0E-6 ? Vec3.ZERO : new Vec3(value / value3, 0.0, value2 / value3);
    }

    private double resolveDistanceForContext(MiningNavigationGrid miningNavigationGrid, VeinMiningPlanner.ShortestPathTree shortestPathTree, long longVal) {
        double value = 0.0;
        long val = longVal;
        while (val != shortestPathTree.getSourceCell()) {
            long val2 = ((Number) MapsKt.getValue(shortestPathTree.getPredecessors(), Long.valueOf(val))).longValue();
            value += ((Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(val))).subtract((Vec3) MapsKt.getValue(miningNavigationGrid.getStandPositions(), Long.valueOf(val2))).horizontalDistance();
            val = val2;
        }
        return value;
    }

    private boolean canHandleVec(Vec3 vec, Vec3 vec2, List list) {
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                AABB bounds = (AABB) obj;
                AABB bounds2 = bounds.inflate(0.2);
                if (bounds2.contains(vec) || bounds2.clip(vec, vec2).isPresent()) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    private boolean canHandleVecPrimary(Vec3 vec, Vec3 vec2, List list) {
        Collection collection = CollectionsKt.listOf(vec);
        Iterable items = VeinBlockSelector.BlockFaceOffsets.getItems();
        Collection collection2 = collection;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            Pair pair = (Pair) item;
            double value = ((Number) pair.component1()).doubleValue();
            double value2 = ((Number) pair.component2()).doubleValue();
            list2.add(vec.add(value, 0.0, value2));
        }
        items = CollectionsKt.plus(collection2, (List) list2);
        boolean matched;
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            matched = true;
        } else {
            Iterator it = items.iterator();
            while (true) {
                if (!it.hasNext()) {
                    matched = true;
                    break;
                }
                Object obj = it.next();
                Vec3 vec3 = (Vec3) obj;
                Iterable iterable = list;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched = true;
                } else {
                    Iterator it2 = iterable.iterator();
                    matched = true;
                    while (it2.hasNext()) {
                        Object item2 = it2.next();
                        AABB bounds = (AABB) item2;
                        if (bounds.contains(vec3) || bounds.clip(vec3, vec2).isPresent()) {
                            matched = false;
                            break;
                        }
                    }
                }
                if (!matched) {
                    matched = false;
                    break;
                }
            }
        }
        return matched;
    }

    private static final MiningAimCandidate resolveContextForObjectRef(ObjectRef objectRef, MouseGcdGrid mouseGcdGrid, HashSet set, IntRef intRef, double doubleVal, List list, Set set2, HashSet set3, IntRef intRef2, double doubleVal2, Function2 block, BlockPos pos, Vec3 vec) {
        ObjectRef objectRef2 = new ObjectRef();
        IntRef intRef3 = new IntRef();
        Function1 callback = rotation -> VeinBlockSelector.matchesIntRef(intRef3, intRef2, vec, doubleVal2, block, pos, list, set3, doubleVal, set2, objectRef2, (Rotation) rotation);
        Rotation rotation2 = Rotation.COMPANION.resolveRotationSecondary(vec.add((Vec3) objectRef.element), vec);
        if (mouseGcdGrid != null) {
            MouseGcdGrid.searchBoxGridDefault(mouseGcdGrid, new AABB(pos), vec, rotation2, new HashSet(), 0, callback, 16, null);
        }
        if (objectRef2.element == null && intRef3.element >= 64) {
            set.add(pos);
        }
        if (objectRef2.element == null && intRef3.element == 0) {
            Iterable iterable = INSTANCE.resolveItemsForBlockPos(pos, vec);
            for (Vec3 vec2 : ((Iterable<Vec3>)(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            Vec3 cmpVec2 = (Vec3) _cmpA2;
            Comparable cmpComparable = -cmpVec2.subtract((vec)).normalize().dot((Vec3) (objectRef).element);
            cmpVec2 = (Vec3) _cmpB2;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, -cmpVec2.subtract((vec)).normalize().dot((Vec3) (objectRef).element));
        }))))) {
                Rotation rotation3;
                label64: {
                    Rotation rotation4 = Rotation.COMPANION.resolveRotationSecondary(vec2, vec);
                    if (mouseGcdGrid != null) {
                        rotation3 = mouseGcdGrid.snapRotation(rotation4);
                        if (rotation3 != null) {
                            break label64;
                        }
                    }
                    rotation3 = rotation4;
                }
                Rotation rotation5 = rotation3;
                if ((Boolean) callback.invoke(rotation5)) {
                    break;
                }
            }
        }
        BlockHitResult element = (BlockHitResult) objectRef2.element;
        if (element != null) {
            return new MiningAimCandidate(element.getLocation(), false, INSTANCE.resolveDistanceForVec(vec, element.getLocation(), element.getDirection()));
        } else {
            int idx = intRef.element++;
            Vec3 vec3 = VeinMiningPlanner.INSTANCE.findValidAimPoint(pos, vec, doubleVal, list, set2);
            if (vec3 != null && !(vec3.subtract(vec).normalize().y > 0.866)) {
                return new MiningAimCandidate(vec3, true, INSTANCE.resolveDistanceForVecAlt(vec, vec3, INSTANCE.resolveVecForBlockPos(pos, vec3, vec)));
            } else {
                if (INSTANCE.canHandleVec(vec, WorldUtils.centerOf(pos), list)) {
                    set3.add(pos);
                }
                return null;
            }
        }
    }

    public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final boolean matchesItemSet(Set set, BlockPos pos, BlockState blockState) {
        return !set.contains(pos);
    }

    public static final Integer resolveIndexForFunctionPrimary(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final boolean matchesIntRef(IntRef intRef, IntRef intRef2, Vec3 vec, double doubleVal, Function2 block, BlockPos pos, List list, HashSet set, double doubleVal2, Set set2, ObjectRef objectRef, Rotation rotation) {
        int idx = intRef.element++;
        idx = intRef2.element++;
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation, doubleVal, false, false, false, true, block, 56, null);
        boolean flag;
        if (RaycastUtil.INSTANCE.didHitBlock(blockHitResult, pos) && !(INSTANCE.computeDistance(blockHitResult, pos) < 0.2) && !(blockHitResult.getLocation().subtract(vec).normalize().y > 0.866) && !(INSTANCE.resolveDistanceForVec(vec, blockHitResult.getLocation(), blockHitResult.getDirection()) > 70.0)) {
            if (INSTANCE.canHandleVec(vec, blockHitResult.getLocation(), list)) {
                set.add(pos);
            }
            intRef2.element += 5;
            boolean matched = VeinMiningPlanner.INSTANCE.verifyAimPoint(pos, vec, rotation, doubleVal2, list, set2) != null;
            if (matched) {
                objectRef.element = blockHitResult;
            }
            flag = matched;
        } else {
            flag = false;
        }
        return flag;
    }

    public static final class EntriesHolder {

        public static final EnumEntries entries = EnumEntriesKt.enumEntries(Direction.values());
    }

    public static final class BlockPosHolder {

        public final BlockPos blockPos;

        public final VeinBlockSelector.TimestampHolder timestampHolder;

        public double distance;

        public final double distancePrimary;

        public MiningAimCandidate context;

        public BlockPosHolder(BlockPos blockPos2, VeinBlockSelector.TimestampHolder timestampHolder2, double distance2, double distancePrimary2) {
            this.blockPos = blockPos2;
            this.timestampHolder = timestampHolder2;
            this.distance = distance2;
            this.distancePrimary = distancePrimary2;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final VeinBlockSelector.TimestampHolder getTimestampHolder() {
            return this.timestampHolder;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final void setDistance(double distance2) {
            this.distance = distance2;
        }

        public final double getDistancePrimary() {
            return this.distancePrimary;
        }

        public final MiningAimCandidate getContext() {
            return this.context;
        }

        public final void setContext(MiningAimCandidate context2) {
            this.context = context2;
        }
    }


    public static final class TimestampHolder {

        public final long timestamp;

        public final Vec3 vec;

        public final Vec3 vecPrimary;

        public final List items;

        public final double distance;

        public TimestampHolder(long timestamp2, Vec3 vec2, Vec3 vecPrimary2, List items2, double distance2) {
            this.timestamp = timestamp2;
            this.vec = vec2;
            this.vecPrimary = vecPrimary2;
            this.items = items2;
            this.distance = distance2;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final Vec3 getVec() {
            return this.vec;
        }

        public final Vec3 getVecPrimary() {
            return this.vecPrimary;
        }

        public final List getItems() {
            return this.items;
        }

        public final double getDistance() {
            return this.distance;
        }
    }


    



   public final static class BlockFaceOffsets {
      public static final List items;
      public static final List itemsPrimary;

      public static final List getItemsPrimary() {
         return itemsPrimary;
      }

      public static final List getItems() {
         return items;
      }

      static {
         Pair[] pairs = new Pair[]{TuplesKt.to(0.2, 0.0), TuplesKt.to(-0.2, 0.0), TuplesKt.to(0.0, 0.2), TuplesKt.to(0.0, -0.2)};
         items = CollectionsKt.listOf(pairs);
         Double[] doubleVals = new Double[]{0.2, 0.35, 0.5, 0.65, 0.8};
         itemsPrimary = CollectionsKt.listOf(doubleVals);
      }
   }
}
