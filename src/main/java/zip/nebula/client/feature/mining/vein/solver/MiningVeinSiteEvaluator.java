package zip.nebula.client.feature.mining.vein.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.mining.block.ActiveBlockAimTarget;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.core.OreKind;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class MiningVeinSiteEvaluator {

    public static final MiningVeinSiteEvaluator INSTANCE = new MiningVeinSiteEvaluator();

    public static final Set LOW_VALUE_ORES;
    public static final List ORE_GROUP_SETS;
    public static final List ALL_ORE_TYPES;
    public static final List STANDABLE_ORE_TYPES;

    private MiningBlock matchOreType(BlockState blockState) {
        for (Object raw : ALL_ORE_TYPES) {
            MiningBlock miningBlock = (MiningBlock) raw;
            if (miningBlock.matchesState(blockState)) {
                return miningBlock;
            }
        }
        return null;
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
        MiningBlock matched = this.matchOreType(blockState);
        if (matched == null) {
            return null;
        }
        int groupIdx = -1;
        for (int i = 0; i < ORE_GROUP_SETS.size(); i++) {
            Set<?> group = (Set<?>) ORE_GROUP_SETS.get(i);
            if (group.contains(matched)) {
                groupIdx = i;
                break;
            }
        }
        return new OreKind(groupIdx, this.getOreWeight(matched), STANDABLE_ORE_TYPES.contains(matched));
    }

    private long packDensityCellKey(BlockPos pos, int dx, int dy, int dz) {
        return BlockPos.asLong(
            Math.floorDiv(pos.getX(), 6) + dx,
            Math.floorDiv(pos.getY(), 6) + dy,
            Math.floorDiv(pos.getZ(), 6) + dz
        );
    }

    public static long packDensityCellKeyDefault(
        MiningVeinSiteEvaluator evaluator,
        BlockPos pos,
        int dx,
        int dy,
        int dz,
        int mask,
        Object marker
    ) {
        int effX = (mask & 2) != 0 ? 0 : dx;
        int effY = (mask & 4) != 0 ? 0 : dy;
        int effZ = (mask & 8) != 0 ? 0 : dz;
        return evaluator.packDensityCellKey(pos, effX, effY, effZ);
    }

    private Map<Long, Double> buildDensityGrid(List<BlockPos> blocks) {
        Map<Long, Double> grid = new HashMap<>();
        for (BlockPos pos : blocks) {
            grid.merge(this.packDensityCellKey(pos, 0, 0, 0), this.getBlockWeight(pos), Double::sum);
        }
        return grid;
    }

    private double sampleNeighborhoodDensity(Map<Long, Double> densityGrid, BlockPos pos) {
        double sum = 0.0;
        for (int dx = -1; dx < 2; dx++) {
            for (int dy = -1; dy < 2; dy++) {
                for (int dz = -1; dz < 2; dz++) {
                    Double cellVal = densityGrid.get(this.packDensityCellKey(pos, dx, dy, dz));
                    sum += cellVal != null ? cellVal : 0.0;
                }
            }
        }
        return sum;
    }

    private List<MiningBlock> findAdjacentSameGroupOres(BlockPos pos) {
        MiningBlock centerType = this.matchOreType(WorldUtils.getBlockStateOrCached(pos));
        Set<?> matchedGroup = findGroupForOre(centerType);
        if (matchedGroup == null) {
            return CollectionsKt.emptyList();
        }
        List<MiningBlock> neighbors = new ArrayList<>();
        for (BlockPos neighborPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (Objects.equals(neighborPos, pos)) {
                continue;
            }
            MiningBlock neighborOre = this.matchOreType(WorldUtils.getBlockStateOrCached(neighborPos));
            if (neighborOre != null && matchedGroup.contains(neighborOre)) {
                neighbors.add(neighborOre);
            }
        }
        return neighbors;
    }

    private Set<?> findGroupForOre(MiningBlock oreType) {
        for (Object rawGroup : ORE_GROUP_SETS) {
            Set<?> group = (Set<?>) rawGroup;
            if (CollectionsKt.contains(group, oreType)) {
                return group;
            }
        }
        return null;
    }

    public final double estimateSpreadYield(BlockPos pos, double spreadFactor) {
        MiningBlock matched = this.matchOreType(WorldUtils.getBlockStateOrCached(pos));
        if (matched == null) {
            return 1.0;
        }
        double baseWeight = this.getOreWeight(matched);
        List<MiningBlock> neighbors = this.findAdjacentSameGroupOres(pos);
        if (neighbors.isEmpty()) {
            return baseWeight;
        }
        double totalNeighborWeight = 0.0;
        for (MiningBlock neighbor : neighbors) {
            totalNeighborWeight += this.getOreWeight(neighbor);
        }
        double cappedCount = Math.min(spreadFactor, (double) neighbors.size());
        return baseWeight + cappedCount * totalNeighborWeight / (double) neighbors.size();
    }

    public final boolean meetsSpreadThreshold(BlockPos pos, double minSpread) {
        if (this.getBlockWeight(pos) == 1.0) {
            return true;
        }
        return (double) this.findAdjacentSameGroupOres(pos).size() >= RangesKt.coerceAtLeast(minSpread, 1.0);
    }

    public final ActiveBlockAimTarget findBestStandSiteInRadius(
        Vec3 searchCenter,
        Vec3 playerOrigin,
        double eyeHeight,
        double searchRadius,
        double reach,
        double spreadFactor,
        Set excludedStandBlocks,
        Function2 oreFilter,
        Function2 standFilter,
        List obstacles,
        Function1 routeCostFn,
        Function1 extraPenaltyFn
    ) {
        List<BlockPos> matchingOres = collectMatchingOresInSphere(searchCenter, searchRadius, oreFilter);
        if (matchingOres == null) {
            return null;
        }
        return this.evaluateStandCandidates(
            matchingOres, playerOrigin, eyeHeight, reach, spreadFactor,
            excludedStandBlocks, oreFilter, standFilter, obstacles, routeCostFn, extraPenaltyFn
        );
    }

    public final ActiveBlockAimTarget findBestDenseClusterSite(
        Vec3 searchCenter,
        Vec3 playerOrigin,
        double eyeHeight,
        double searchRadius,
        double reach,
        double spreadFactor,
        Set excludedStandBlocks,
        Function2 oreFilter,
        Function2 standFilter,
        List obstacles,
        Function1 routeCostFn,
        Function1 extraPenaltyFn
    ) {
        List<BlockPos> matchingOres = collectMatchingOresInSphere(searchCenter, searchRadius, oreFilter);
        if (matchingOres == null) {
            return null;
        }
        Map<Long, Double> densityGrid = this.buildDensityGrid(matchingOres);
        BlockPos bestCenter = pickHighestDensityCenter(matchingOres, densityGrid, searchCenter);
        if (bestCenter == null) {
            return null;
        }
        List<BlockPos> clusterOres = new ArrayList<>();
        for (BlockPos pos : matchingOres) {
            if (pos.distSqr(bestCenter) <= 196.0) {
                clusterOres.add(pos);
            }
        }
        return this.evaluateStandCandidates(
            clusterOres, playerOrigin, eyeHeight, reach, spreadFactor,
            excludedStandBlocks, oreFilter, standFilter, obstacles, routeCostFn, extraPenaltyFn
        );
    }

    private List<BlockPos> collectMatchingOresInSphere(Vec3 center, double radius, Function2 oreFilter) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        }
        List<BlockPos> found = new ArrayList<>();
        int bound = (int) radius + 1;
        int cx = (int) center.x;
        int cy = (int) center.y;
        int cz = (int) center.z;
        double radiusSq = radius * radius;
        CachedBlockAccessor accessor = new CachedBlockAccessor(level);

        BlockQueryUtil.forEachBlockInBox(
            accessor, cx - bound, cy - bound, cz - bound, cx + bound, cy + bound, cz + bound,
            entry -> {
                BlockPos pos = entry.pos;
                double dx = (double) pos.getX() + 0.5 - center.x;
                double dy = (double) pos.getY() + 0.5 - center.y;
                double dz = (double) pos.getZ() + 0.5 - center.z;
                if (dx * dx + dy * dy + dz * dz <= radiusSq && Boolean.TRUE.equals(oreFilter.invoke(pos, entry.state))) {
                    found.add(entry.toImmutablePos());
                }
            }
        );
        return found;
    }

    private BlockPos pickHighestDensityCenter(List<BlockPos> ores, Map<Long, Double> densityGrid, Vec3 referencePos) {
        BlockPos best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (BlockPos pos : ores) {
            double score = this.sampleNeighborhoodDensity(densityGrid, pos)
                / (WorldUtils.centerOf(pos).distanceTo(referencePos) * 1.3 + 25.0);
            if (best == null || Double.compare(bestScore, score) < 0) {
                best = pos;
                bestScore = score;
            }
        }
        return best;
    }

    private ActiveBlockAimTarget evaluateStandCandidates(
        List<BlockPos> ores,
        Vec3 playerOrigin,
        double eyeHeight,
        double reach,
        double spreadFactor,
        Set<?> excludedStandBlocks,
        Function2 oreFilter,
        Function2 standFilter,
        List<?> obstacles,
        Function1 routeCostFn,
        Function1 extraPenaltyFn
    ) {
        if (ores.isEmpty()) {
            return null;
        }
        Map<BlockPos, Double> spreadYieldMap = new LinkedHashMap<>();
        Map<BlockPos, Double> weightMap = new LinkedHashMap<>();
        for (BlockPos pos : ores) {
            spreadYieldMap.put(pos, this.estimateSpreadYield(pos, spreadFactor));
            weightMap.put(pos, this.getBlockWeight(pos));
        }

        List<StandCandidate> candidates = collectStandCandidates(
            ores, playerOrigin, eyeHeight, reach, excludedStandBlocks, oreFilter, standFilter
        );
        List<StandCandidate> sorted = sortCandidatesByHeuristic(candidates, playerOrigin, spreadYieldMap, weightMap);
        return selectBestAimableTarget(
            sorted, reach, obstacles, spreadYieldMap, weightMap, routeCostFn, extraPenaltyFn
        );
    }

    private List<StandCandidate> collectStandCandidates(
        List<BlockPos> ores,
        Vec3 playerOrigin,
        double eyeHeight,
        double reach,
        Set<?> excludedStandBlocks,
        Function2 oreFilter,
        Function2 standFilter
    ) {
        double maxReachSq = (reach - 0.3) * (reach - 0.3);
        Map<Long, Double> densityGrid = this.buildDensityGrid(ores);
        Set<BlockPos> rejectedStands = new HashSet<>();
        Map<BlockPos, Vec3> footPosCache = new HashMap<>();
        Map<BlockPos, List<BlockPos>> reachableByStand = new HashMap<>();

        for (BlockPos orePos : ores) {
            for (BlockPos rawStand : BlockPos.betweenClosed(orePos.offset(-4, -6, -4), orePos.offset(4, 1, 4))) {
                if (rejectedStands.contains(rawStand)) {
                    continue;
                }
                BlockPos standPos = rawStand.immutable();
                Vec3 footPos = resolveCachedFootPos(standPos, footPosCache, oreFilter, standFilter);
                if (footPos == null
                    || excludedStandBlocks.contains(standPos)
                    || footPos.subtract(playerOrigin).horizontalDistance() < 4.0) {
                    rejectedStands.add(standPos);
                } else if (new AABB(orePos).distanceToSqr(footPos.add(0.0, eyeHeight, 0.0)) <= maxReachSq) {
                    reachableByStand.computeIfAbsent(standPos, k -> new ArrayList<>()).add(orePos);
                }
            }
        }

        List<StandCandidate> candidates = new ArrayList<>(reachableByStand.size());
        for (Map.Entry<BlockPos, List<BlockPos>> entry : reachableByStand.entrySet()) {
            BlockPos standPos = entry.getKey();
            Vec3 footPos = footPosCache.get(standPos);
            candidates.add(new StandCandidate(
                standPos,
                footPos,
                footPos.add(0.0, eyeHeight, 0.0),
                entry.getValue(),
                footPos.distanceTo(playerOrigin) * 1.3,
                this.sampleNeighborhoodDensity(densityGrid, standPos)
            ));
        }
        return candidates;
    }

    private Vec3 resolveCachedFootPos(
        BlockPos standPos,
        Map<BlockPos, Vec3> cache,
        Function2 oreFilter,
        Function2 standFilter
    ) {
        Vec3 cached = cache.get(standPos);
        if (cached != null) {
            return cached;
        }
        Vec3 computed = this.resolveStandFootPosition(standPos, oreFilter, standFilter);
        if (computed != null) {
            cache.put(standPos, computed);
        }
        return computed;
    }

    private List<StandCandidate> sortCandidatesByHeuristic(
        List<StandCandidate> candidates,
        Vec3 playerOrigin,
        Map<BlockPos, Double> spreadYieldMap,
        Map<BlockPos, Double> weightMap
    ) {
        Map<StandCandidate, Double> heuristicMap = new LinkedHashMap<>();
        for (StandCandidate candidate : candidates) {
            List<?> bestTier = filterHighestWeightOres(weightMap, candidate.getReachableOres());
            double penalty = computeYieldPenalty(spreadYieldMap, candidate, bestTier);
            double score = candidate.getTravelPenalty()
                + 4.0 * Math.abs(candidate.getFootPos().y - playerOrigin.y)
                + penalty;
            heuristicMap.put(candidate, score);
        }
        Comparator<StandCandidate> comparator = (a, b) -> ComparisonsKt.compareValues(
            heuristicMap.get(a), heuristicMap.get(b)
        );
        return CollectionsKt.sortedWith(candidates, comparator);
    }

    private ActiveBlockAimTarget selectBestAimableTarget(
        List<StandCandidate> sortedCandidates,
        double reach,
        List<?> obstacles,
        Map<BlockPos, Double> spreadYieldMap,
        Map<BlockPos, Double> weightMap,
        Function1 routeCostFn,
        Function1 extraPenaltyFn
    ) {
        ActiveBlockAimTarget bestTarget = null;
        double bestTotalCost = Double.MAX_VALUE;
        List<Pair<BlockPos, Double>> routeCostCache = new ArrayList<>();

        for (StandCandidate candidate : sortedCandidates) {
            double lowerBound = candidate.getTravelPenalty()
                + computeYieldPenalty(spreadYieldMap, candidate, candidate.getReachableOres());
            if (lowerBound >= bestTotalCost) {
                continue;
            }
            List<BlockPos> aimableOres = filterAimableOres(candidate, reach, obstacles);
            if (aimableOres.isEmpty()) {
                continue;
            }
            List<?> topTierOres = filterHighestWeightOres(weightMap, aimableOres);
            double tierPenalty = computeYieldPenalty(spreadYieldMap, candidate, topTierOres);
            if (candidate.getTravelPenalty() + tierPenalty >= bestTotalCost) {
                continue;
            }
            Double routeCost = lookupOrComputeRouteCost(candidate.getBlockPos(), routeCostCache, routeCostFn);
            if (routeCost == null) {
                continue;
            }
            double siteScore = routeCost + VeinMiningPlanner.INSTANCE.computeWallPenaltyAt(candidate.getFootPos()) + tierPenalty;
            double totalScore = siteScore + ((Number) extraPenaltyFn.invoke(candidate.getFootPos())).doubleValue();
            if (totalScore < bestTotalCost) {
                bestTarget = new ActiveBlockAimTarget(
                    candidate.getBlockPos(),
                    candidate.getFootPos(),
                    candidate.getEyePos(),
                    topTierOres,
                    routeCost,
                    siteScore
                );
                bestTotalCost = totalScore;
            }
        }
        return bestTarget;
    }

    private List<BlockPos> filterAimableOres(StandCandidate candidate, double reach, List<?> obstacles) {
        List<BlockPos> aimable = new ArrayList<>();
        for (Object raw : candidate.getReachableOres()) {
            BlockPos orePos = (BlockPos) raw;
            if (WorldUtils.centerOf(orePos).subtract(candidate.getEyePos()).normalize().y <= 0.866
                && VeinMiningPlanner.findValidAimPointDefault(
                    VeinMiningPlanner.INSTANCE, orePos, candidate.getEyePos(), reach, obstacles, null, 16, null
                ) != null) {
                aimable.add(orePos);
            }
        }
        return aimable;
    }

    private Double lookupOrComputeRouteCost(
        BlockPos standPos,
        List<Pair<BlockPos, Double>> cache,
        Function1 routeCostFn
    ) {
        for (Pair<BlockPos, Double> entry : cache) {
            if (entry.getFirst().distSqr(standPos) <= 36.0) {
                return entry.getSecond();
            }
        }
        if (cache.size() >= 12) {
            return null;
        }
        Double computed = (Double) routeCostFn.invoke(standPos);
        cache.add(TuplesKt.to(standPos, computed));
        return computed;
    }

    public final Vec3 resolveStandFootPosition(BlockPos pos, Function2 oreFilter, Function2 standFilter) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        }
        BlockState state = WorldUtils.getBlockStateOrCached(pos);
        VoxelShape shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty() || (!Block.isShapeFullBlock(shape) && !(state.getBlock() instanceof SnowLayerBlock))) {
            return null;
        }
        if (!WorldUtils.getBlockStateOrCached(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
            || !WorldUtils.getBlockStateOrCached(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty()) {
            return null;
        }
        if (state.getBlock().getFriction() > 0.6F) {
            return null;
        }
        boolean isTargetOre = Boolean.TRUE.equals(oreFilter.invoke(pos, state));
        if (isTargetOre && !CollectionsKt.contains(STANDABLE_ORE_TYPES, this.matchOreType(state))) {
            return null;
        }
        if (!Boolean.TRUE.equals(standFilter.invoke(pos, state))) {
            return null;
        }
        return new Vec3((double) pos.getX() + 0.5, (double) pos.getY() + shape.max(Axis.Y), (double) pos.getZ() + 0.5);
    }

    public static final Double invokeMergeCombiner(Function2 block, Object a, Object b) {
        return (Double) block.invoke(a, b);
    }

    public static final List filterHighestWeightOres(Map weightMap, List ores) {
        Iterator<?> it = ores.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        BlockPos first = (BlockPos) it.next();
        double maxWeight = ((Number) MapsKt.getValue(weightMap, first)).doubleValue();
        while (it.hasNext()) {
            BlockPos next = (BlockPos) it.next();
            maxWeight = Math.max(maxWeight, ((Number) MapsKt.getValue(weightMap, next)).doubleValue());
        }
        List<BlockPos> result = new ArrayList<>();
        for (Object raw : ores) {
            BlockPos pos = (BlockPos) raw;
            if (((Number) MapsKt.getValue(weightMap, pos)).doubleValue() == maxWeight) {
                result.add(pos);
            }
        }
        return result;
    }

    public static final double computeYieldPenalty(Map yieldMap, StandCandidate candidate, List ores) {
        double sumYield = 0.0;
        for (Object raw : ores) {
            BlockPos pos = (BlockPos) raw;
            sumYield += ((Number) MapsKt.getValue(yieldMap, pos)).doubleValue();
        }
        double effective = Math.min(sumYield, candidate.getLocalDensity()) / 8.0;
        return 240.0 * RangesKt.coerceAtLeast(1.0 - effective, 0.0);
    }

    public static final double computeBestTierYieldPenalty(
        Function2 yieldPenaltyFn,
        Function1 topTierFilter,
        StandCandidate candidate,
        List ores
    ) {
        return ((Number) yieldPenaltyFn.invoke(candidate, topTierFilter.invoke(ores))).doubleValue();
    }

    static {
        MiningBlock[] lowValue = new MiningBlock[] {
            MiningBlockPresets.Glacite.INSTANCE.getTitaniumPreset(),
            MiningBlockPresets.Glacite.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING()
        };
        LOW_VALUE_ORES = SetsKt.setOf(lowValue);

        Set[] groups = new Set[5];
        groups[0] = SetsKt.setOf(new MiningBlock[] {
            MiningBlockPresets.Glacite.INSTANCE.getTitaniumPreset(),
            MiningBlockPresets.Glacite.INSTANCE.getPURE_REDSTONE_PRESET_SETTING()
        });
        groups[1] = SetsKt.setOf(new MiningBlock[] {
            MiningBlockPresets.Glacite.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING(),
            MiningBlockPresets.Glacite.INSTANCE.getHighMithrilPreset()
        });
        groups[2] = SetsKt.setOf(MiningBlockPresets.Glacite.INSTANCE.getLOW_MITHRIL_PRESET_SETTING());
        groups[3] = SetsKt.setOf(new MiningBlock[] {
            MiningBlockPresets.HighMithril.INSTANCE.getLOW_MITHRIL_PRESET_SETTING(),
            MiningBlockPresets.HighMithril.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING(),
            MiningBlockPresets.HighMithril.INSTANCE.getHighMithrilPreset()
        });
        groups[4] = SetsKt.setOf(MiningBlockPresets.HighMithril.INSTANCE.getTitaniumPreset());
        ORE_GROUP_SETS = CollectionsKt.listOf(groups);
        ALL_ORE_TYPES = CollectionsKt.flatten(ORE_GROUP_SETS);
        STANDABLE_ORE_TYPES = CollectionsKt.minus(
            ALL_ORE_TYPES,
            MiningBlockPresets.Glacite.INSTANCE.getLOW_MITHRIL_PRESET_SETTING()
        );
    }

    public record StandCandidate(
        BlockPos blockPos,
        Vec3 footPos,
        Vec3 eyePos,
        List reachableOres,
        double travelPenalty,
        double localDensity
    ) {
        public BlockPos getBlockPos() {
            return this.blockPos;
        }

        public Vec3 getFootPos() {
            return this.footPos;
        }

        public Vec3 getEyePos() {
            return this.eyePos;
        }

        public List getReachableOres() {
            return this.reachableOres;
        }

        public double getTravelPenalty() {
            return this.travelPenalty;
        }

        public double getLocalDensity() {
            return this.localDensity;
        }
    }
}
