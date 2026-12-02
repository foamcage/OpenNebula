package zip.nebula.client.feature.mining.vein.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MiningAimCandidate;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.route.VeinPlanStopReason;
import zip.nebula.client.feature.mining.vein.solver.anchor.SelectorBlockCandidate;
import zip.nebula.client.feature.mining.vein.solver.anchor.SelectorStandCandidate;
import zip.nebula.client.feature.mining.vein.solver.anchor.VeinAimEvaluator;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.world.WorldUtils;

public final class VeinBlockSelector {

    public static final VeinBlockSelector INSTANCE = new VeinBlockSelector();

    private static final int MAX_PICK_SAMPLES = 16;
    private static final int MAX_AIM_PROBES = 400;

    public final VeinTargetPlan computeVeinTargetPlan(
        MiningNavigationGrid grid,
        List candidateBlocks,
        double eyeHeight,
        double reach,
        double spreadFactor,
        Vec3 initialLook,
        BlockPos excludedBlock,
        List obstacles,
        Set ignoredBlocks,
        Function1 blockCostFn,
        double movementSpeed,
        MouseGcdGrid mouseGcdGrid,
        VeinLineOfSightCache losCache,
        Double maxTailHorizontalDist,
        BlockPos anchorHint,
        Vec3 preferredSweep,
        boolean gentleInitialStep
    ) {
        long startNanos = System.nanoTime();
        double effectiveReach = reach - 0.3;
        List<BlockPos> exposedBlocks = collectExposedBlocks(candidateBlocks, excludedBlock, ignoredBlocks);
        List<SelectorStandCandidate> standSpots = buildStandCandidates(grid, exposedBlocks, eyeHeight, effectiveReach);
        Set<BlockPos> reachableSet = collectReachableSet(standSpots);
        List<BlockPos> unreachableExposed = filterUnreachable(exposedBlocks, reachableSet);
        Map<BlockPos, List<Direction>> exposedFacesMap = buildExposedFacesMap(reachableSet, ignoredBlocks);
        Map<BlockPos, Integer> validStandCounts = countValidAngleStands(standSpots, exposedFacesMap);
        List<VeinBlockCandidate> rejectedBlocks = pruneNonAimableBlocks(reachableSet, validStandCounts);

        if (reachableSet.isEmpty()) {
            return new VeinTargetPlan(
                CollectionsKt.emptyList(),
                VeinPlanStopReason.COVERED,
                rejectedBlocks,
                unreachableExposed,
                preferredSweep,
                0,
                0,
                0,
                System.nanoTime() - startNanos
            );
        }

        PlanSearchState state = new PlanSearchState(
            grid, standSpots, reachableSet, exposedFacesMap, validStandCounts, rejectedBlocks,
            initialLook, excludedBlock, obstacles, ignoredBlocks, blockCostFn, spreadFactor,
            effectiveReach, reach, movementSpeed, mouseGcdGrid, losCache, maxTailHorizontalDist,
            anchorHint, preferredSweep, gentleInitialStep
        );
        runGreedyPlanLoop(state);

        Vec3 nextSweep = !state.relaxedSweep ? state.sweepDir : null;
        return new VeinTargetPlan(
            state.samples,
            state.stopReason,
            state.rejectedBlocks,
            unreachableExposed,
            nextSweep,
            state.aimProbes,
            state.fallbackCount.element,
            state.raycastCount.element,
            System.nanoTime() - startNanos
        );
    }

    private List<BlockPos> collectExposedBlocks(List<?> candidates, BlockPos excludedBlock, Set<?> ignoredBlocks) {
        List<BlockPos> exposed = new ArrayList<>();
        for (Object raw : candidates) {
            BlockPos pos = (BlockPos) raw;
            if (!Objects.equals(pos, excludedBlock) && VeinMiningPlanner.INSTANCE.isBlockExposed(pos, ignoredBlocks)) {
                exposed.add(pos);
            }
        }
        return exposed;
    }

    private List<SelectorStandCandidate> buildStandCandidates(
        MiningNavigationGrid grid,
        List<BlockPos> exposedBlocks,
        double eyeHeight,
        double effectiveReach
    ) {
        double reachSq = effectiveReach * effectiveReach;
        List<SelectorStandCandidate> result = new ArrayList<>();
        for (Object rawEntry : grid.getStandPositions().entrySet()) {
            @SuppressWarnings("unchecked")
            Map.Entry<Long, Vec3> entry = (Map.Entry<Long, Vec3>) rawEntry;
            long cellKey = entry.getKey();
            Vec3 feetPos = entry.getValue();
            Vec3 eyePos = feetPos.add(0.0, eyeHeight, 0.0);
            List<BlockPos> withinReach = new ArrayList<>();
            for (BlockPos pos : exposedBlocks) {
                if (new AABB(pos).distanceToSqr(eyePos) <= reachSq) {
                    withinReach.add(pos);
                }
            }
            if (!withinReach.isEmpty()) {
                double clearance = ((Number) MapsKt.getValue(grid.getClearanceScores(), cellKey)).doubleValue();
                double wallPenalty = VeinMiningPlanner.INSTANCE.wallProximityPenalty(clearance);
                result.add(new SelectorStandCandidate(cellKey, feetPos, eyePos, withinReach, wallPenalty));
            }
        }
        return result;
    }

    private Set<BlockPos> collectReachableSet(List<SelectorStandCandidate> standSpots) {
        Set<BlockPos> set = new HashSet<>();
        for (SelectorStandCandidate spot : standSpots) {
            set.addAll(spot.reachableBlocks());
        }
        return set;
    }

    private List<BlockPos> filterUnreachable(List<BlockPos> exposedBlocks, Set<BlockPos> reachableSet) {
        List<BlockPos> unreachable = new ArrayList<>();
        for (BlockPos pos : exposedBlocks) {
            if (!reachableSet.contains(pos)) {
                unreachable.add(pos);
            }
        }
        return unreachable;
    }

    private Map<BlockPos, List<Direction>> buildExposedFacesMap(Set<BlockPos> blocks, Set<?> ignoredBlocks) {
        Map<BlockPos, List<Direction>> map = new LinkedHashMap<>();
        for (BlockPos pos : blocks) {
            List<Direction> faces = new ArrayList<>();
            for (Direction dir : VeinAimEvaluator.DIRECTION_ENTRIES) {
                BlockPos adj = pos.relative(dir);
                if (ignoredBlocks.contains(adj) || !VeinMiningPlanner.INSTANCE.isFullBlock(adj)) {
                    faces.add(dir);
                }
            }
            map.put(pos, faces);
        }
        return map;
    }

    private Map<BlockPos, Integer> countValidAngleStands(
        List<SelectorStandCandidate> standSpots,
        Map<BlockPos, List<Direction>> exposedFacesMap
    ) {
        Map<BlockPos, Integer> counts = new HashMap<>();
        for (SelectorStandCandidate spot : standSpots) {
            for (BlockPos pos : spot.reachableBlocks()) {
                if (VeinAimEvaluator.resolveCenterDirection(pos, spot.eyePos()).y <= 0.866
                    && VeinAimEvaluator.resolveBestFaceAngle(pos, exposedFacesMap.get(pos), spot.eyePos()) != null) {
                    counts.merge(pos, 1, Integer::sum);
                }
            }
        }
        return counts;
    }

    private List<VeinBlockCandidate> pruneNonAimableBlocks(
        Set<BlockPos> reachableSet,
        Map<BlockPos, Integer> validStandCounts
    ) {
        List<BlockPos> invalid = new ArrayList<>();
        for (BlockPos pos : reachableSet) {
            if (!validStandCounts.containsKey(pos)) {
                invalid.add(pos);
            }
        }
        List<VeinBlockCandidate> rejected = new ArrayList<>();
        for (BlockPos pos : invalid) {
            reachableSet.remove(pos);
            rejected.add(new VeinBlockCandidate(pos, false, false));
        }
        return rejected;
    }

    private void runGreedyPlanLoop(PlanSearchState state) {
        while (!state.remainingBlocks.isEmpty()) {
            if (state.samples.size() >= MAX_PICK_SAMPLES) {
                state.stopReason = VeinPlanStopReason.PICK_CAP;
                return;
            }
            if (state.aimProbes >= MAX_AIM_PROBES) {
                state.stopReason = VeinPlanStopReason.CHECK_CAP;
                return;
            }
            PriorityQueue<SelectorBlockCandidate> queue = buildStepCandidateQueue(state);
            if (queue.isEmpty()) {
                if (state.relaxedSweep || !state.samples.isEmpty()) {
                    state.stopReason = VeinPlanStopReason.NO_OPTION;
                    return;
                }
                state.relaxedSweep = true;
                continue;
            }
            SelectorBlockCandidate chosen = pollVerifiedCandidate(state, queue);
            if (chosen == null) {
                if (!state.prunedDuringPass && state.aimProbes < MAX_AIM_PROBES) {
                    state.stopReason = VeinPlanStopReason.NO_OPTION;
                    return;
                }
                continue;
            }
            if (!commitSelectedBreak(state, chosen)) {
                return;
            }
        }
    }

    private PriorityQueue<SelectorBlockCandidate> buildStepCandidateQueue(PlanSearchState state) {
        Comparator<SelectorBlockCandidate> byCost = (a, b) -> ComparisonsKt.compareValues(a.getCost(), b.getCost());
        PriorityQueue<SelectorBlockCandidate> queue = new PriorityQueue<>(byCost);
        int remainingAtCurrent = countRemainingInSpot(state.currentSpot, state.remainingBlocks);
        double leavePenalty = 6.0 * (double) Math.min(3, remainingAtCurrent);
        Vec3 anchorAxis = state.anchorPos != null
            ? VeinAimEvaluator.computeHorizontalUnitStep(state.currentFeet, state.anchorPos)
            : null;
        BlockPos prevBrokenPos = state.samples.isEmpty()
            ? state.excludedBlock
            : state.samples.get(state.samples.size() - 1).getBlockPos();

        for (SelectorStandCandidate spot : state.standSpots) {
            Double distObj = (Double) state.pathTree.getDistances().get(spot.cellKey());
            if (distObj == null) {
                continue;
            }
            List<BlockPos> activeInSpot = filterRemainingBlocks(spot.reachableBlocks(), state.remainingBlocks);
            if (!activeInSpot.isEmpty()) {
                enqueueCandidatesForSpot(state, spot, distObj, activeInSpot, leavePenalty, anchorAxis, prevBrokenPos, queue);
            }
        }
        return queue;
    }

    private void enqueueCandidatesForSpot(
        PlanSearchState state,
        SelectorStandCandidate spot,
        double pathDist,
        List<BlockPos> activeInSpot,
        double leavePenalty,
        Vec3 anchorAxis,
        BlockPos prevBrokenPos,
        PriorityQueue<SelectorBlockCandidate> queue
    ) {
        boolean movingCells = spot.cellKey() != state.pathTree.getSourceCell();
        double moveCost = computeSpotTravelCost(state, movingCells, pathDist, leavePenalty);
        double axisDriftCost = movingCells && anchorAxis != null
            ? 40.0 * Math.abs((spot.feetPos().x - state.currentFeet.x) * anchorAxis.x + (spot.feetPos().z - state.currentFeet.z) * anchorAxis.z)
            : 0.0;
        double spotBaseCost = moveCost + axisDriftCost + spot.wallPenalty()
            - state.clusterBonus * (double) Math.min(6, activeInSpot.size() - 1);

        for (BlockPos blockPos : activeInSpot) {
            if (!isCandidateEligible(state, spot, blockPos, movingCells, prevBrokenPos)) {
                continue;
            }
            Vec3 aimDir = VeinAimEvaluator.resolveCenterDirection(blockPos, spot.eyePos());
            if (aimDir.y > 0.866) {
                continue;
            }
            Double bestFaceAngle = VeinAimEvaluator.resolveBestFaceAngle(
                blockPos, state.exposedFacesMap.get(blockPos), spot.eyePos()
            );
            if (bestFaceAngle == null) {
                continue;
            }
            double turnDeg = Math.toDegrees(Math.acos(RangesKt.coerceIn(aimDir.dot(state.lookRef.element), -1.0, 1.0)));
            double turnCost = 1.36 * MathKt.log2(turnDeg / 4.0 + 1.0);
            double anglePenalty = VeinAimEvaluator.computeExcessAnglePenalty(bestFaceAngle);
            double anchorAlignCost = computeAnchorAlignmentCost(blockPos, state.anchorPos, anchorAxis);
            double rangePenalty = VeinAimEvaluator.computeHorizontalRangePenalty(spot.feetPos(), blockPos);
            double totalCost = spotBaseCost + turnCost + anchorAlignCost
                + state.blockPriorities.get(blockPos) + rangePenalty + anglePenalty;
            queue.add(new SelectorBlockCandidate(blockPos, spot, totalCost, anglePenalty));
        }
    }

    private double computeSpotTravelCost(
        PlanSearchState state,
        boolean movingCells,
        double pathDist,
        double leavePenalty
    ) {
        if (!movingCells) {
            return 0.0;
        }
        if (state.gentleInitialStep && state.samples.isEmpty()) {
            return pathDist * state.speedFactor * 0.3;
        }
        return 5.0 + leavePenalty + pathDist * state.speedFactor * 3.0;
    }

    private boolean isCandidateEligible(
        PlanSearchState state,
        SelectorStandCandidate spot,
        BlockPos blockPos,
        boolean movingCells,
        BlockPos prevBrokenPos
    ) {
        if (!state.relaxedSweep && movingCells
            && VeinMiningPlanner.INSTANCE.projectAlongDirection(blockPos, state.currentFeet, state.sweepDir) < -2.5) {
            return false;
        }
        if (state.spreadFactor > 0.0 && prevBrokenPos != null && blockPos.distChessboard(prevBrokenPos) <= 1) {
            return false;
        }
        return !state.failedCellBlockPairs.contains(TuplesKt.to(spot.cellKey(), blockPos));
    }

    private double computeAnchorAlignmentCost(BlockPos blockPos, BlockPos anchorPos, Vec3 anchorAxis) {
        if (anchorPos == null) {
            return 0.0;
        }
        double horizontalAlign = anchorAxis != null
            ? 40.0 * Math.abs((double) (blockPos.getX() - anchorPos.getX()) * anchorAxis.x + (double) (blockPos.getZ() - anchorPos.getZ()) * anchorAxis.z)
            : 0.0;
        return horizontalAlign + 10.0 * (double) Math.abs(blockPos.getY() - anchorPos.getY());
    }

    private SelectorBlockCandidate pollVerifiedCandidate(
        PlanSearchState state,
        PriorityQueue<SelectorBlockCandidate> queue
    ) {
        state.prunedDuringPass = false;
        while (!queue.isEmpty()) {
            SelectorBlockCandidate candidate = queue.poll();
            BlockPos blockPos = candidate.getBlockPos();
            if (!state.remainingBlocks.contains(blockPos)) {
                continue;
            }
            if (candidate.getAimCandidate() != null) {
                return candidate;
            }
            MiningAimCandidate resolvedAim = resolveOrLookupAim(state, candidate);
            if (resolvedAim == null && state.aimProbes >= MAX_AIM_PROBES && !state.lastProbeExecuted) {
                continue;
            }
            if (resolvedAim != null && resolvedAim.getScore() <= 70.0) {
                double actualPenalty = VeinAimEvaluator.computeExcessAnglePenalty(resolvedAim.getScore());
                double fallbackPenalty = resolvedAim.isFallback() ? 60.0 : 0.0;
                candidate.setAimCandidate(resolvedAim);
                candidate.setCost(candidate.getCost() + actualPenalty - candidate.getEstimatedAnglePenalty() + fallbackPenalty);
                queue.add(candidate);
            } else {
                recordFailedAimAttempt(state, candidate);
            }
        }
        return null;
    }

    private MiningAimCandidate resolveOrLookupAim(PlanSearchState state, SelectorBlockCandidate candidate) {
        state.lastProbeExecuted = false;
        BlockPos blockPos = candidate.getBlockPos();
        Vec3 eyePos = candidate.getStandSpot().eyePos();
        MiningAimCandidate cached = state.losCache.resolveContextForVec(eyePos, blockPos);
        if (cached != null && VeinAimEvaluator.isEyeClusterClear(eyePos, cached.getHitPoint(), state.obstacles)) {
            state.lastProbeExecuted = true;
            return cached;
        }
        if (state.aimProbes >= MAX_AIM_PROBES) {
            return null;
        }
        state.aimProbes++;
        state.lastProbeExecuted = true;
        MiningAimCandidate computed = VeinAimEvaluator.resolveAimCandidate(
            state.lookRef.element, state.mouseGcdGrid, state.saturatedBlocks, state.fallbackCount,
            state.reach, state.obstacles, state.ignoredBlocks, state.obstructedBlocks, state.raycastCount,
            state.effectiveReach, state.ignoreFilter, blockPos, eyePos
        );
        if (computed != null && Boolean.TRUE.equals(state.standableOreMap.get(blockPos))) {
            state.losCache.applyVec(eyePos, blockPos, computed);
        }
        return computed;
    }

    private void recordFailedAimAttempt(PlanSearchState state, SelectorBlockCandidate candidate) {
        BlockPos blockPos = candidate.getBlockPos();
        state.failedCellBlockPairs.add(TuplesKt.to(candidate.getStandSpot().cellKey(), blockPos));
        int failCount = state.blockFailCounts.merge(blockPos, 1, Integer::sum);
        if (failCount >= state.validStandCounts.get(blockPos) || failCount > 20) {
            if (failCount > 20) {
                state.saturatedBlocks.add(blockPos);
            }
            state.remainingBlocks.remove(blockPos);
            state.rejectedBlocks.add(new VeinBlockCandidate(
                blockPos,
                state.obstructedBlocks.contains(blockPos),
                state.saturatedBlocks.contains(blockPos)
            ));
            state.prunedDuringPass = true;
        }
    }

    private boolean commitSelectedBreak(PlanSearchState state, SelectorBlockCandidate chosen) {
        SelectorStandCandidate spot = chosen.getStandSpot();
        if (state.maxTailHorizontalDist != null
            && spot.cellKey() != state.pathTree.getSourceCell()
            && VeinAimEvaluator.computeHorizontalPathLength(state.grid, state.pathTree, spot.cellKey()) > state.maxTailHorizontalDist) {
            state.stopReason = VeinPlanStopReason.TAIL;
            return false;
        }
        MiningAimCandidate aim = chosen.getAimCandidate();
        BlockPos supportBlock = (BlockPos) MapsKt.getValue(state.grid.getSupportBlocks(), spot.cellKey());
        List<?> smoothedPath = VeinMiningPlanner.INSTANCE.reconstructSmoothedPath(
            state.grid, state.pathTree, spot.cellKey()
        );
        state.samples.add(new VeinBreakSample(
            chosen.getBlockPos(),
            aim.getHitPoint(),
            supportBlock,
            spot.feetPos(),
            spot.eyePos(),
            spot.cellKey(),
            state.pathTree.getSourceCell(),
            smoothedPath,
            aim.isFallback()
        ));
        state.remainingBlocks.remove(chosen.getBlockPos());
        if (spot.cellKey() != state.pathTree.getSourceCell()) {
            state.pathTree = VeinMiningPlanner.INSTANCE.computeShortestPaths(state.grid, spot.cellKey());
        }
        state.currentSpot = spot;
        state.lookRef.element = aim.getHitPoint().subtract(spot.eyePos()).normalize();
        state.currentFeet = spot.feetPos();
        state.anchorPos = chosen.getBlockPos();
        return true;
    }

    private int countRemainingInSpot(SelectorStandCandidate spot, Set<BlockPos> remaining) {
        if (spot == null || spot.reachableBlocks() == null) {
            return 0;
        }
        int count = 0;
        for (BlockPos pos : spot.reachableBlocks()) {
            if (remaining.contains(pos)) {
                count++;
            }
        }
        return count;
    }

    private List<BlockPos> filterRemainingBlocks(List<BlockPos> blocks, Set<BlockPos> remaining) {
        List<BlockPos> filtered = new ArrayList<>();
        for (BlockPos pos : blocks) {
            if (remaining.contains(pos)) {
                filtered.add(pos);
            }
        }
        return filtered;
    }

    public final double transformDistance(double movementSpeed) {
        return 4.6 + 13.0 / this.transformDistancePrimary(movementSpeed);
    }

    public final double transformDistancePrimary(double movementSpeed) {
        return 1.0 / (movementSpeed * 2.159) / 0.3;
    }

    public final double resolveDistanceForBlockPos(BlockPos pos, Vec3 hitPoint, Vec3 eyePos) {
        return VeinAimEvaluator.resolveDistanceForBlockPos(pos, hitPoint, eyePos);
    }

    public static final boolean matchesItemSet(Set ignoredBlocks, BlockPos pos, BlockState state) {
        return !ignoredBlocks.contains(pos);
    }

    private final class PlanSearchState {
        final MiningNavigationGrid grid;
        final List<SelectorStandCandidate> standSpots;
        final Set<BlockPos> remainingBlocks;
        final Map<BlockPos, List<Direction>> exposedFacesMap;
        final Map<BlockPos, Integer> validStandCounts;
        final List<VeinBlockCandidate> rejectedBlocks;
        final Map<BlockPos, Double> blockPriorities = new LinkedHashMap<>();
        final Map<BlockPos, Boolean> standableOreMap = new LinkedHashMap<>();
        final Function2<BlockPos, BlockState, Boolean> ignoreFilter;
        final Map<BlockPos, Integer> blockFailCounts = new HashMap<>();
        final Set<Pair<Long, BlockPos>> failedCellBlockPairs = new HashSet<>();
        final Set<BlockPos> obstructedBlocks = new HashSet<>();
        final Set<BlockPos> saturatedBlocks = new HashSet<>();
        final List<VeinBreakSample> samples = new ArrayList<>();
        final ObjectRef<Vec3> lookRef = new ObjectRef<>();
        final IntRef fallbackCount = new IntRef();
        final IntRef raycastCount = new IntRef();
        final BlockPos excludedBlock;
        final List<?> obstacles;
        final Set<?> ignoredBlocks;
        final double spreadFactor;
        final double effectiveReach;
        final double reach;
        final double speedFactor;
        final double clusterBonus;
        final MouseGcdGrid mouseGcdGrid;
        final VeinLineOfSightCache losCache;
        final Double maxTailHorizontalDist;
        final boolean gentleInitialStep;
        final Vec3 sweepDir;
        VeinMiningPlanner.ShortestPathTree pathTree;
        SelectorStandCandidate currentSpot;
        Vec3 currentFeet;
        BlockPos anchorPos;
        int aimProbes;
        boolean relaxedSweep;
        boolean prunedDuringPass;
        boolean lastProbeExecuted;
        VeinPlanStopReason stopReason = VeinPlanStopReason.COVERED;

        PlanSearchState(
            MiningNavigationGrid grid,
            List<SelectorStandCandidate> standSpots,
            Set<BlockPos> remainingBlocks,
            Map<BlockPos, List<Direction>> exposedFacesMap,
            Map<BlockPos, Integer> validStandCounts,
            List<VeinBlockCandidate> rejectedBlocks,
            Vec3 initialLook,
            BlockPos excludedBlock,
            List<?> obstacles,
            Set<?> ignoredBlocks,
            Function1 blockCostFn,
            double spreadFactor,
            double effectiveReach,
            double reach,
            double movementSpeed,
            MouseGcdGrid mouseGcdGrid,
            VeinLineOfSightCache losCache,
            Double maxTailHorizontalDist,
            BlockPos anchorHint,
            Vec3 preferredSweep,
            boolean gentleInitialStep
        ) {
            this.grid = grid;
            this.standSpots = standSpots;
            this.remainingBlocks = remainingBlocks;
            this.exposedFacesMap = exposedFacesMap;
            this.validStandCounts = validStandCounts;
            this.rejectedBlocks = rejectedBlocks;
            this.excludedBlock = excludedBlock;
            this.obstacles = obstacles;
            this.ignoredBlocks = ignoredBlocks;
            this.spreadFactor = spreadFactor;
            this.effectiveReach = effectiveReach;
            this.reach = reach;
            this.speedFactor = transformDistancePrimary(movementSpeed);
            this.clusterBonus = 5.0 + 0.5 * this.speedFactor;
            this.mouseGcdGrid = mouseGcdGrid;
            this.losCache = losCache;
            this.maxTailHorizontalDist = maxTailHorizontalDist;
            this.gentleInitialStep = gentleInitialStep;
            this.currentFeet = (Vec3) MapsKt.getValue(grid.getStandPositions(), grid.getOriginCellKey());
            this.sweepDir = VeinMiningPlanner.INSTANCE.resolveSweepDirection(remainingBlocks, this.currentFeet, preferredSweep);
            this.ignoreFilter = ignoredBlocks.isEmpty() ? null : (pos, st) -> !ignoredBlocks.contains(pos);
            this.pathTree = VeinMiningPlanner.INSTANCE.computeShortestPaths(grid, grid.getOriginCellKey());
            this.lookRef.element = initialLook.normalize();
            this.anchorPos = anchorHint;

            for (BlockPos pos : remainingBlocks) {
                BlockState state = WorldUtils.getBlockStateOrCached(pos);
                double cost = ((Number) blockCostFn.invoke(state)).doubleValue()
                    - 1.5 * MiningVeinSiteEvaluator.INSTANCE.estimateSpreadYield(pos, spreadFactor)
                    - (MiningVeinSiteEvaluator.INSTANCE.getBlockWeight(pos) == 1.0 ? 10.0 : 0.0);
                this.blockPriorities.put(pos, cost);
                this.standableOreMap.put(pos, MiningVeinSiteEvaluator.INSTANCE.isStandableOre(state));
            }
            for (SelectorStandCandidate spot : standSpots) {
                if (spot.cellKey() == this.pathTree.getSourceCell()) {
                    this.currentSpot = spot;
                    break;
                }
            }
        }
    }
}
