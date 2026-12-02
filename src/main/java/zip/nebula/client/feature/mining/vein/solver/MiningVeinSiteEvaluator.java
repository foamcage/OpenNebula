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
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.block.ActiveBlockAimTarget;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.core.OreKind;
public final class MiningVeinSiteEvaluator {

    public static final MiningVeinSiteEvaluator INSTANCE = new MiningVeinSiteEvaluator();

    public static final Set LOW_VALUE_ORES;

    public static final List ORE_GROUP_SETS;

    public static final List ALL_ORE_TYPES;

    public static final List STANDABLE_ORE_TYPES;

    private MiningBlock matchOreType(BlockState blockState) {
        Iterable iterable = ALL_ORE_TYPES;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                MiningBlock miningBlock = (MiningBlock) item;
                if (!miningBlock.matchesState(blockState)) {
                    continue;
                }
                obj = item;
                break;
            }
        return (MiningBlock) obj;
    }

    private double getOreWeight(MiningBlock miningBlock) {
        return CollectionsKt.contains(LOW_VALUE_ORES, miningBlock) ? 0.45 : 1.0;
    }

    public final double getBlockWeight(BlockPos pos) {
        return this.getOreWeight(this.matchOreType(WorldUtils.getBlockStateOrCached(pos)));
    }

    public final boolean isStandableOre(BlockState blockState) {
        return CollectionsKt.contains(STANDABLE_ORE_TYPES, this.matchOreType(blockState));
    }

    public final OreKind classifyOreBlock(BlockState blockState) {
        int idx = 0;
        MiningBlock miningBlock = this.matchOreType(blockState);
        if (miningBlock == null) {
            return null;
        } else {
            MiningBlock miningBlock2 = miningBlock;
            List list = ORE_GROUP_SETS;
            int index = 0;
            Iterator it = list.iterator();
            idx = -1;
            while (it.hasNext()) {
                Object obj = it.next();
                Set set = (Set) obj;
                if (set.contains(miningBlock2)) {
                    idx = index;
                    break;
                }
                index++;
            }
            double oreWeight = this.getOreWeight(miningBlock2);
            boolean flag = STANDABLE_ORE_TYPES.contains(miningBlock2);
            double value = oreWeight;
            int index2 = idx;
            return new OreKind(index2, value, flag);
        }
    }

    private long packDensityCellKey(BlockPos pos, int idx, int index, int offset) {
        return BlockPos.asLong(Math.floorDiv(pos.getX(), 6) + idx, Math.floorDiv(pos.getY(), 6) + index, Math.floorDiv(pos.getZ(), 6) + offset);
    }

    public static long packDensityCellKeyDefault(MiningVeinSiteEvaluator miningVeinSiteEvaluator, BlockPos pos, int idx, int index, int offset, int step, Object obj) {
        if ((step & 2) != 0) {
            idx = 0;
        }
        if ((step & 4) != 0) {
            index = 0;
        }
        if ((step & 8) != 0) {
            offset = 0;
        }
        return miningVeinSiteEvaluator.packDensityCellKey(pos, idx, index, offset);
    }

    private Map buildDensityGrid(List list) {
        HashMap map = new HashMap();
        for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
            map.merge(packDensityCellKeyDefault(this, pos, 0, 0, 0, 14, null), this.getBlockWeight(pos), ((java.util.function.BiFunction) (arg, obj) -> MiningVeinSiteEvaluator.invokeMergeCombiner(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxDouble(objVal)) + (KotlinReflectBridge.unboxDouble(obj2))), arg, obj)));
        }
        return map;
    }

    private double sampleNeighborhoodDensity(Map map, BlockPos pos) {
        double value = 0.0;
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                for (int k = -1; k < 2; k++) {
                    Double value2 = (Double) map.get(this.packDensityCellKey(pos, i, j, k));
                    value += value2 != null ? value2 : 0.0;
                }
            }
        }
        return value;
    }

    private List findAdjacentSameGroupOres(BlockPos pos) {
        Iterable iterable = ORE_GROUP_SETS;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item2 = it.next();
                Set set = (Set) item2;
                if (!CollectionsKt.contains(set, INSTANCE.matchOreType(WorldUtils.getBlockStateOrCached(pos)))) {
                    continue;
                }
                obj = item2;
                break;
            }
        obj = (Set) obj;
        if ((Set) obj == null) {
            return CollectionsKt.emptyList();
        } else {
            Set set2 = (Set) obj;
            Iterable iterable2 = BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1));
            Collection list = new ArrayList();
            for (Object item : iterable2) {
                BlockPos pos2 = (BlockPos) item;
                if (Objects.equals(pos2, pos)) {
                    obj = null;
                } else {
                    obj = INSTANCE.matchOreType(WorldUtils.getBlockStateOrCached(pos2));
                    if (obj != null) {
                        MiningBlock miningBlock = (MiningBlock) obj;
                        obj = set2.contains(miningBlock) ? miningBlock : null;
                    } else {
                        obj = null;
                    }
                }
                if (obj != null) {
                    MiningBlock miningBlock2 = (MiningBlock) obj;
                    list.add(miningBlock2);
                }
            }
            return (List) list;
        }
    }

    public final double estimateSpreadYield(BlockPos pos, double doubleVal) {
        MiningBlock miningBlock = this.matchOreType(WorldUtils.getBlockStateOrCached(pos));
        if (miningBlock == null) {
            return 1.0;
        } else {
            MiningBlock miningBlock2 = miningBlock;
            List list = this.findAdjacentSameGroupOres(pos);
            double value;
            if (list.isEmpty()) {
                value = this.getOreWeight(miningBlock2);
            } else {
                double oreWeight = this.getOreWeight(miningBlock2);
                double value2 = Math.min(doubleVal, (double) list.size());
                Iterable iterable = list;
                double value3 = value2;
                double value4 = oreWeight;
                double value5 = 0.0;
                for (Object item : iterable) {
                    MiningBlock miningBlock3 = (MiningBlock) item;
                    double oreWeight2 = INSTANCE.getOreWeight(miningBlock3);
                    value5 += oreWeight2;
                }
                value = value4 + value3 * value5 / (double) list.size();
            }
            return value;
        }
    }

    public final boolean meetsSpreadThreshold(BlockPos pos, double doubleVal) {
        return this.getBlockWeight(pos) == 1.0 || (double) this.findAdjacentSameGroupOres(pos).size() >= RangesKt.coerceAtLeast(doubleVal, 1.0);
    }

    public final ActiveBlockAimTarget findBestStandSiteInRadius(Vec3 vec, Vec3 vec2, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, Set set, Function2 block, Function2 block2, List list, Function1 callback, Function1 callback2) {
        if (MinecraftAccessor.getLevel() == null) {
            return null;
        } else {
            List list2 = new ArrayList();
            Vec3 vec3 = vec;
            int idx = (int) doubleVal2 + 1;
            int x = (int) vec.x;
            int y = (int) vec.y;
            int z = (int) vec.z;
            double value = doubleVal2 * doubleVal2;
            int index = x - idx;
            int index2 = y - idx;
            int index3 = z - idx;
            int index4 = x + idx;
            int index5 = y + idx;
            int index6 = z + idx;
            CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                BlockState blockState = mutableBlockEntry.state;
                BlockPos pos = mutableBlockEntry.pos;
                double value2 = (double) pos.getX() + 0.5 - vec3.x;
                double value3 = (double) pos.getY() + 0.5 - vec3.y;
                double value4 = (double) pos.getZ() + 0.5 - vec3.z;
                if (value2 * value2 + value3 * value3 + value4 * value4 <= value && (Boolean) block.invoke(pos, blockState)) {
                    list2.add(mutableBlockEntry.toImmutablePos());
                }
            });
            return this.evaluateStandCandidates(list2, vec2, doubleVal, doubleVal3, doubleVal4, set, block, block2, list, callback, callback2);
        }
    }

    public final ActiveBlockAimTarget findBestDenseClusterSite(Vec3 vec, Vec3 vec2, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, Set set, Function2 block, Function2 block2, List list, Function1 callback, Function1 callback2) {
        if (MinecraftAccessor.getLevel() == null) {
            return null;
        } else {
            List list2 = new ArrayList();
            Vec3 vec3 = vec;
            int idx = (int) doubleVal2 + 1;
            int x = (int) vec.x;
            int y = (int) vec.y;
            int z = (int) vec.z;
            double value = doubleVal2 * doubleVal2;
            int index = x - idx;
            int index2 = y - idx;
            int index3 = z - idx;
            int index4 = x + idx;
            int index5 = y + idx;
            int index6 = z + idx;
            CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                BlockState blockState = mutableBlockEntry.state;
                BlockPos pos = mutableBlockEntry.pos;
                double value2 = (double) pos.getX() + 0.5 - vec3.x;
                double value3 = (double) pos.getY() + 0.5 - vec3.y;
                double value4 = (double) pos.getZ() + 0.5 - vec3.z;
                if (value2 * value2 + value3 * value3 + value4 * value4 <= value && (Boolean) block.invoke(pos, blockState)) {
                    list2.add(mutableBlockEntry.toImmutablePos());
                }
            });
            Map map = this.buildDensityGrid(list2);
            Iterable iterable = list2;
            Iterator it = iterable.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item2 = it.next();
                if (!it.hasNext()) {
                    obj = item2;
                } else {
                    BlockPos pos2 = (BlockPos) item2;
                    double value5 = INSTANCE.sampleNeighborhoodDensity(map, pos2) / (WorldUtils.centerOf(pos2).distanceTo(vec) * 1.3 + 25.0);
                    do {
                        Object item3 = it.next();
                        BlockPos pos3 = (BlockPos) item3;
                        double value6 = INSTANCE.sampleNeighborhoodDensity(map, pos3) / (WorldUtils.centerOf(pos3).distanceTo(vec) * 1.3 + 25.0);
                        if (Double.compare(value5, value6) < 0) {
                            item2 = item3;
                            value5 = value6;
                        }
                    } while (it.hasNext());
                    obj = item2;
                }
            }
            obj = (BlockPos) obj;
            if ((BlockPos) obj == null) {
                return null;
            } else {
                BlockPos pos4 = (BlockPos) obj;
                Iterable iterable2 = list2;
                Collection list3 = new ArrayList();
                for (Object item : iterable2) {
                    BlockPos pos5 = (BlockPos) item;
                    if (pos5.distSqr(pos4) <= 196.0) {
                        list3.add(item);
                    }
                }
                return this.evaluateStandCandidates((List) list3, vec2, doubleVal, doubleVal3, doubleVal4, set, block, block2, list, callback, callback2);
            }
        }
    }

    private ActiveBlockAimTarget evaluateStandCandidates(List list2, Vec3 vec, double doubleVal, double doubleVal2, double doubleVal3, Set set, Function2 block, Function2 block2, List list3, Function1 callback, Function1 callback2) {
        if (list2.isEmpty()) {
            return null;
        } else {
            double value3 = (doubleVal2 - 0.3) * (doubleVal2 - 0.3);
            Iterable iterable = list2;
            LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
            Map map2 = map;
            for (Object item : iterable) {
                BlockPos pos = (BlockPos) item;
                Double value4 = INSTANCE.estimateSpreadYield(pos, doubleVal3);
                map2.put(item, value4);
            }
            Iterable iterable2 = list2;
            LinkedHashMap map3 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16));
            Map map4 = map3;
            for (Object item2 : iterable2) {
                BlockPos pos2 = (BlockPos) item2;
                Double blockWeight = this.getBlockWeight(pos2);
                map4.put(item2, blockWeight);
            }
            Map map5 = this.buildDensityGrid(list2);
            HashSet set2 = new HashSet();
            HashMap map6 = new HashMap();
            HashMap map7 = new HashMap();
            for (BlockPos pos3 : ((Iterable<BlockPos>)(list2))) {
                for (BlockPos pos4 : BlockPos.betweenClosed(pos3.offset(-4, -6, -4), pos3.offset(4, 1, 4))) {
                    if (!set2.contains(pos4)) {
                        BlockPos pos5 = pos4.immutable();
                        Object vec2 = map6.get(pos5);
                        if (vec2 == null) {
                            vec2 = this.resolveStandFootPosition(pos5, block, block2);
                            if (vec2 != null) {
                                Vec3 vec3 = ((Vec3) vec2);
                                map6.put(pos5, vec3);
                                vec2 = vec3;
                            } else {
                                vec2 = null;
                            }
                        }
                        Vec3 vec4 = ((Vec3) vec2);
                        if (vec4 == null || set.contains(pos5) || vec4.subtract(vec).horizontalDistance() < 4.0) {
                            set2.add(pos5);
                        } else if (new AABB(pos3).distanceToSqr(vec4.add(0.0, doubleVal, 0.0)) <= value3) {
                            Map map8 = map7;
                            Object obj = map8.get(pos5);
                            if (obj == null) {
                                Object list4 = new ArrayList();
                                map8.put(pos5, ((List) list4));
                                vec2 = ((list4));
                            } else {
                                vec2 = obj;
                            }
                            ((Collection) vec2).add(pos3);
                        }
                    }
                }
            }
            Function1 callback3 = list -> MiningVeinSiteEvaluator.filterHighestWeightOres(map4, (java.util.List) list);
            Function2 block3 = (standCandidate, list) -> MiningVeinSiteEvaluator.computeYieldPenalty(map2, (MiningVeinSiteEvaluator.StandCandidate) standCandidate, (java.util.List) list);
            Function2 block4 = (standCandidate, list) -> MiningVeinSiteEvaluator.computeBestTierYieldPenalty(block3, callback3, (MiningVeinSiteEvaluator.StandCandidate) standCandidate, (java.util.List) list);
            Map map9 = map7;
            Collection list5 = new ArrayList(map9.size());
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map9.entrySet()))) {
                BlockPos key = (BlockPos) entry.getKey();
                List value = (List) entry.getValue();
                Vec3 value2 = (Vec3) MapsKt.getValue(map6, key);
                list5.add(new MiningVeinSiteEvaluator.StandCandidate(key, value2, value2.add(0.0, doubleVal, 0.0), value, value2.distanceTo(vec) * 1.3, INSTANCE.sampleNeighborhoodDensity(map5, key)));
            }
            List list6 = (List) list5;
            ActiveBlockAimTarget activeBlockAimTarget = null;
            double MAX_VALUE = Double.MAX_VALUE;
            ArrayList list7 = new ArrayList();
            Iterable iterable3 = list6;
            LinkedHashMap map10 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable3, 10)), 16));
            Map map11 = map10;
            for (Object item3 : iterable3) {
                MiningVeinSiteEvaluator.StandCandidate standCandidate2 = (MiningVeinSiteEvaluator.StandCandidate) item3;
                Double value5 = standCandidate2.getTravelPenalty() + 4.0 * Math.abs(standCandidate2.getFootPos().y - vec.y) + ((Number) block4.invoke(standCandidate2, standCandidate2.getReachableOres())).doubleValue();
                map11.put(item3, value5);
            }
            Iterable iterable4 = list6;
            for (MiningVeinSiteEvaluator.StandCandidate standCandidate3 : ((Iterable<MiningVeinSiteEvaluator.StandCandidate>)(CollectionsKt.sortedWith(iterable4, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            MiningVeinSiteEvaluator.StandCandidate cmpStandCandidate = (MiningVeinSiteEvaluator.StandCandidate) _cmpA1;
            Comparable cmpComparable = ((Number) MapsKt.getValue((map11), cmpStandCandidate)).doubleValue();
            cmpStandCandidate = (MiningVeinSiteEvaluator.StandCandidate) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, ((Number) MapsKt.getValue((map11), cmpStandCandidate)).doubleValue());
        }))))) {
                if (!(standCandidate3.getTravelPenalty() + ((Number) block3.invoke(standCandidate3, standCandidate3.getReachableOres())).doubleValue() >= MAX_VALUE)) {
                    Iterable reachableOres = standCandidate3.getReachableOres();
                    Collection list8 = new ArrayList();
                    for (Object item4 : reachableOres) {
                        BlockPos pos6 = (BlockPos) item4;
                        if (WorldUtils.centerOf(pos6).subtract(standCandidate3.getEyePos()).normalize().y <= 0.866 && VeinMiningPlanner.findValidAimPointDefault(VeinMiningPlanner.INSTANCE, pos6, standCandidate3.getEyePos(), doubleVal2, list3, null, 16, null) != null) {
                            list8.add(item4);
                        }
                    }
                    List list9 = (List) list8;
                    if (!list9.isEmpty() && !(standCandidate3.getTravelPenalty() + ((Number) block4.invoke(standCandidate3, list9)).doubleValue() >= MAX_VALUE)) {
                        Iterable iterable5 = list7;
                        Object item6;
                        label133: {
                            for (Object item5 : iterable5) {
                                Pair pair = (Pair) item5;
                                if (((BlockPos) pair.getFirst()).distSqr(standCandidate3.getBlockPos()) <= 36.0) {
                                    item6 = (Double) item5;
                                    break label133;
                                }
                            }
                            item6 = null;
                        }
                        Pair pair2 = (Pair) item6;
                        if (pair2 != null || list7.size() < 12) {
                            if (pair2 != null) {
                                item6 = (Double) pair2.getSecond();
                            } else {
                                Object item7 = callback.invoke(standCandidate3.getBlockPos());
                                Double value6 = (Double) item7;
                                list7.add(TuplesKt.to(standCandidate3.getBlockPos(), value6));
                                item6 = (Double) item7;
                            }
                            if (item6 != null) {
                                double value7 = ((Number)(item6)).doubleValue();
                                double value8 = value7 + VeinMiningPlanner.INSTANCE.computeWallPenaltyAt(standCandidate3.getFootPos()) + ((Number) block4.invoke(standCandidate3, list9)).doubleValue();
                                double value9 = value8 + ((Number) callback2.invoke(standCandidate3.getFootPos())).doubleValue();
                                if (!(value9 >= MAX_VALUE)) {
                                    activeBlockAimTarget = new ActiveBlockAimTarget(standCandidate3.getBlockPos(), standCandidate3.getFootPos(), standCandidate3.getEyePos(), (List) callback3.invoke(list9), value7, value8);
                                    MAX_VALUE = value9;
                                }
                            }
                        }
                    }
                }
            }
            return activeBlockAimTarget;
        }
    }

    public final Vec3 resolveStandFootPosition(BlockPos pos, Function2 block, Function2 block2) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = level;
            BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
            VoxelShape collisionShape = blockStateOrCached.getCollisionShape(level2, pos);
            if (!collisionShape.isEmpty() && (Block.isShapeFullBlock(collisionShape) || blockStateOrCached.getBlock() instanceof SnowLayerBlock)) {
                if (!WorldUtils.getBlockStateOrCached(pos.above()).getCollisionShape(level2, pos.above()).isEmpty() || !WorldUtils.getBlockStateOrCached(pos.above(2)).getCollisionShape(level2, pos.above(2)).isEmpty()) {
                    return null;
                } else {
                    return !(blockStateOrCached.getBlock().getFriction() > 0.6F) && ((!((Boolean)(block.invoke(pos, blockStateOrCached))).booleanValue()) || CollectionsKt.contains(STANDABLE_ORE_TYPES, this.matchOreType(blockStateOrCached))) && ((Boolean)(block2.invoke(pos, blockStateOrCached))).booleanValue() ? new Vec3((double) pos.getX() + 0.5, (double) pos.getY() + collisionShape.max(Axis.Y), (double) pos.getZ() + 0.5) : null;
                }
            } else {
                return null;
            }
        }
    }

    public static final Double invokeMergeCombiner(Function2 block, Object obj, Object obj2) {
        return (Double) block.invoke(obj, obj2);
    }

    public static final List filterHighestWeightOres(Map map, List list) {
        Iterator it = list.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            BlockPos pos = (BlockPos) it.next();
            double value = ((Number) MapsKt.getValue(map, pos)).doubleValue();
            while (it.hasNext()) {
                BlockPos pos2 = (BlockPos) it.next();
                double value2 = ((Number) MapsKt.getValue(map, pos2)).doubleValue();
                value = Math.max(value, value2);
            }
            double value3 = value;
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                BlockPos pos3 = (BlockPos) item;
                if (((Number) MapsKt.getValue(map, pos3)).doubleValue() == value3) {
                    list2.add(item);
                }
            }
            return (List) list2;
        }
    }

    public static final double computeYieldPenalty(Map map, MiningVeinSiteEvaluator.StandCandidate standCandidate, List list) {
        Iterable iterable = list;
        double value = 1.0;
        double value2 = 240.0;
        double value3 = 0.0;
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            double value4 = ((Number) MapsKt.getValue(map, pos)).doubleValue();
            value3 += value4;
        }
        double localDensity = standCandidate.getLocalDensity();
        return value2 * RangesKt.coerceAtLeast(value - Math.min(value3, localDensity) / 8.0, 0.0);
    }

    public static final double computeBestTierYieldPenalty(Function2 block, Function1 callback, MiningVeinSiteEvaluator.StandCandidate standCandidate, List list) {
        return ((Number) block.invoke(standCandidate, callback.invoke(list))).doubleValue();
    }

    static {
        MiningBlock[] miningBlocks = new MiningBlock[] { MiningBlockPresets.Glacite.INSTANCE.getTitaniumPreset(), MiningBlockPresets.Glacite.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING() };
        LOW_VALUE_ORES = SetsKt.setOf(miningBlocks);
        Set[] sets = new Set[5];
        MiningBlock[] miningBlocks2 = new MiningBlock[] { MiningBlockPresets.Glacite.INSTANCE.getTitaniumPreset(), MiningBlockPresets.Glacite.INSTANCE.getPURE_REDSTONE_PRESET_SETTING() };
        sets[0] = SetsKt.setOf(miningBlocks2);
        miningBlocks2 = new MiningBlock[] { MiningBlockPresets.Glacite.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING(), MiningBlockPresets.Glacite.INSTANCE.getHighMithrilPreset() };
        sets[1] = SetsKt.setOf(miningBlocks2);
        sets[2] = SetsKt.setOf(MiningBlockPresets.Glacite.INSTANCE.getLOW_MITHRIL_PRESET_SETTING());
        miningBlocks2 = new MiningBlock[] { MiningBlockPresets.HighMithril.INSTANCE.getLOW_MITHRIL_PRESET_SETTING(), MiningBlockPresets.HighMithril.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING(), MiningBlockPresets.HighMithril.INSTANCE.getHighMithrilPreset() };
        sets[3] = SetsKt.setOf(miningBlocks2);
        sets[4] = SetsKt.setOf(MiningBlockPresets.HighMithril.INSTANCE.getTitaniumPreset());
        ORE_GROUP_SETS = CollectionsKt.listOf(sets);
        ALL_ORE_TYPES = CollectionsKt.flatten(ORE_GROUP_SETS);
        STANDABLE_ORE_TYPES = CollectionsKt.minus(ALL_ORE_TYPES, MiningBlockPresets.Glacite.INSTANCE.getLOW_MITHRIL_PRESET_SETTING());
    }


    public static final class StandCandidate {

        public final BlockPos blockPos;

        public final Vec3 footPos;

        public final Vec3 eyePos;

        public final List reachableOres;

        public final double travelPenalty;

        public final double localDensity;

        public StandCandidate(BlockPos blockPos2, Vec3 footPos2, Vec3 eyePos2, List reachableOres2, double travelPenalty2, double localDensity2) {
            this.blockPos = blockPos2;
            this.footPos = footPos2;
            this.eyePos = eyePos2;
            this.reachableOres = reachableOres2;
            this.travelPenalty = travelPenalty2;
            this.localDensity = localDensity2;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final Vec3 getFootPos() {
            return this.footPos;
        }

        public final Vec3 getEyePos() {
            return this.eyePos;
        }

        public final List getReachableOres() {
            return this.reachableOres;
        }

        public final double getTravelPenalty() {
            return this.travelPenalty;
        }

        public final double getLocalDensity() {
            return this.localDensity;
        }
    }

}
