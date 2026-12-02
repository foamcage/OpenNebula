package zip.nebula.client.feature.mining.vein.solver.plan;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.block.PlannedBlockBreak;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.route.MiningRoutePlan;
import zip.nebula.client.feature.mining.vein.solver.MiningVeinSiteEvaluator;
import zip.nebula.client.feature.mining.vein.solver.VeinMiningPlanner;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class VeinSequencePlanner {

    private static final int MAX_SEQUENCE_PICKS = 16;
    private static final int MAX_AIM_CHECKS = 400;
    private static final double MAX_UPWARD_AIM_SIN = 0.866;

    private VeinSequencePlanner() {
    }

    public static Vec3 verifyAimPoint(
        BlockPos targetPos,
        Vec3 eyePos,
        Rotation rotation,
        double reach,
        List<?> obstacles,
        Set<?> ignoredBlocks
    ) {
        Function2<BlockPos, BlockState, Boolean> ignoreFilter = createIgnoredBlockFilter(ignoredBlocks);
        double effectiveReach = reach - 0.3;
        Vec3 hitLoc = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            eyePos,
            rotation,
            effectiveReach,
            false,
            false,
            false,
            true,
            ignoreFilter,
            56,
            null
        ).getLocation();

        if (!isClearOfObstacles(eyePos, hitLoc, obstacles)) {
            return null;
        }
        for (Object rawOffset : VeinMiningPlanner.AIM_SAMPLE_OFFSETS) {
            @SuppressWarnings("unchecked")
            Pair<Double, Double> offset = (Pair<Double, Double>) rawOffset;
            Vec3 shiftedEye = eyePos.add(offset.component1(), 0.0, offset.component2());
            if (!hitsTargetBlock(targetPos, hitLoc, shiftedEye, effectiveReach + 0.2, ignoreFilter)
                || !isClearOfObstacles(shiftedEye, hitLoc, obstacles)) {
                return null;
            }
        }
        return hitLoc;
    }

    public static Vec3 findValidAimPoint(
        BlockPos targetPos,
        Vec3 eyePos,
        double reach,
        List<?> obstacles,
        Set<?> ignoredBlocks
    ) {
        Function2<BlockPos, BlockState, Boolean> ignoreFilter = createIgnoredBlockFilter(ignoredBlocks);
        double effectiveReach = reach - 0.3;
        Rotation primaryRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, targetPos, effectiveReach, eyePos,
            false, false, false, false, true, false, false, ignoreFilter, 888, null
        );
        if (primaryRot == null) {
            return null;
        }
        Vec3 primaryAim = verifyAimPoint(targetPos, eyePos, primaryRot, reach, obstacles, ignoredBlocks);
        if (primaryAim == null) {
            return null;
        }
        Rotation centeredRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, targetPos, effectiveReach, eyePos,
            false, false, false, false, true, true, false, ignoreFilter, 632, null
        );
        if (centeredRot != null) {
            Vec3 centeredAim = verifyAimPoint(targetPos, eyePos, centeredRot, reach, obstacles, ignoredBlocks);
            if (centeredAim != null) {
                return centeredAim;
            }
        }
        return primaryAim;
    }

    public static Function2<BlockPos, BlockState, Boolean> createIgnoredBlockFilter(Set<?> ignoredBlocks) {
        if (ignoredBlocks == null || ignoredBlocks.isEmpty()) {
            return null;
        }
        return (pos, state) -> !ignoredBlocks.contains(pos);
    }

    private static boolean hitsTargetBlock(
        BlockPos targetPos,
        Vec3 aimPoint,
        Vec3 sampleEye,
        double maxDistance,
        Function2<BlockPos, BlockState, Boolean> ignoreFilter
    ) {
        Rotation rot = Rotation.COMPANION.resolveRotationSecondary(aimPoint, sampleEye);
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, sampleEye, rot, maxDistance,
            false, false, false, true, ignoreFilter, 56, null
        );
        return hit.getType() == HitResult.Type.BLOCK && Objects.equals(hit.getBlockPos(), targetPos);
    }

    public static boolean isClearOfObstacles(Vec3 from, Vec3 to, List<?> obstacles) {
        for (Object rawBox : obstacles) {
            AABB bounds = (AABB) rawBox;
            if (bounds.contains(from) || bounds.clip(from, to).isPresent()) {
                return false;
            }
        }
        return true;
    }

    public static Vec3 resolveSweepDirection(Collection<?> blocks, Vec3 originFeet, Vec3 preferredDir) {
        if (preferredDir != null && hasForwardBlock(blocks, originFeet, preferredDir)) {
            return preferredDir;
        }
        double meanX = computeMeanCoord(blocks, true);
        double meanZ = computeMeanCoord(blocks, false);
        double varX = 0.0;
        double varZ = 0.0;
        double covXZ = 0.0;
        for (Object rawPos : blocks) {
            BlockPos pos = (BlockPos) rawPos;
            double dx = (double) pos.getX() + 0.5 - meanX;
            double dz = (double) pos.getZ() + 0.5 - meanZ;
            varX += dx * dx;
            varZ += dz * dz;
            covXZ += dx * dz;
        }
        double angle = 0.5 * Math.atan2(2.0 * covXZ, varX - varZ);
        Vec3 axis = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
        double towardCentroid = (meanX - originFeet.x) * axis.x + (meanZ - originFeet.z) * axis.z;
        return towardCentroid < 0.0 ? axis.scale(-1.0) : axis;
    }

    private static boolean hasForwardBlock(Collection<?> blocks, Vec3 originFeet, Vec3 direction) {
        for (Object rawPos : blocks) {
            BlockPos pos = (BlockPos) rawPos;
            if (VeinMiningPlanner.INSTANCE.projectAlongDirection(pos, originFeet, direction) >= -2.5) {
                return true;
            }
        }
        return false;
    }

    private static double computeMeanCoord(Collection<?> blocks, boolean xAxis) {
        double sum = 0.0;
        for (Object rawPos : blocks) {
            BlockPos pos = (BlockPos) rawPos;
            sum += (double) (xAxis ? pos.getX() : pos.getZ()) + 0.5;
        }
        return sum / (double) blocks.size();
    }

    public static MiningRoutePlan planVeinSequence(
        MiningNavigationGrid grid,
        List<?> candidateBlocks,
        double eyeHeight,
        double reach,
        double spreadFactor,
        Vec3 initialLookDir,
        Vec3 preferredSweepDir,
        double crouchEyeOffset,
        boolean currentlyCrouched,
        int currentStandStreak,
        double speedMultiplier,
        Set<?> ignoredBlocks,
        List<?> obstacles,
        Function1 blockCostFn
    ) {
        List<BlockPos> exposedBlocks = collectExposedBlocks(candidateBlocks, ignoredBlocks);
        List<VeinMiningPlanner.StandSpot> standSpots = buildStandSpots(grid, exposedBlocks, eyeHeight, reach);
        Set<BlockPos> remainingBlocks = collectReachableSet(standSpots);
        if (remainingBlocks.isEmpty()) {
            return new MiningRoutePlan(CollectionsKt.emptyList(), preferredSweepDir);
        }

        Vec3 currentFeet = (Vec3) MapsKt.getValue(grid.getStandPositions(), grid.getOriginCellKey());
        Vec3 sweepDir = resolveSweepDirection(remainingBlocks, currentFeet, preferredSweepDir);
        Map<BlockPos, Double> blockBaseCosts = computeBlockBaseCosts(remainingBlocks, spreadFactor, blockCostFn);

        SequenceContext ctx = new SequenceContext(
            grid, standSpots, remainingBlocks, blockBaseCosts, sweepDir,
            crouchEyeOffset, reach, speedMultiplier, ignoredBlocks, obstacles
        );
        List<PlannedSelection> selections = selectGreedySequence(ctx, currentFeet, initialLookDir);
        List<PlannedBlockBreak> breaks = buildPlannedBreaks(
            selections, crouchEyeOffset, currentlyCrouched, currentStandStreak, ctx
        );
        Vec3 nextSweep = !ctx.relaxedSweep ? sweepDir : null;
        return new MiningRoutePlan(breaks, nextSweep);
    }

    private static List<BlockPos> collectExposedBlocks(List<?> candidateBlocks, Set<?> ignoredBlocks) {
        List<BlockPos> exposed = new ArrayList<>();
        for (Object raw : candidateBlocks) {
            BlockPos pos = (BlockPos) raw;
            if (VeinMiningPlanner.INSTANCE.isBlockExposed(pos, ignoredBlocks)) {
                exposed.add(pos);
            }
        }
        return exposed;
    }

    private static List<VeinMiningPlanner.StandSpot> buildStandSpots(
        MiningNavigationGrid grid,
        List<BlockPos> exposedBlocks,
        double eyeHeight,
        double reach
    ) {
        double maxReachSq = (reach - 0.3) * (reach - 0.3);
        List<VeinMiningPlanner.StandSpot> spots = new ArrayList<>();
        for (Object rawEntry : grid.getStandPositions().entrySet()) {
            @SuppressWarnings("unchecked")
            Map.Entry<Long, Vec3> entry = (Map.Entry<Long, Vec3>) rawEntry;
            long cellKey = entry.getKey();
            Vec3 feetPos = entry.getValue();
            Vec3 eyePos = feetPos.add(0.0, eyeHeight, 0.0);
            List<BlockPos> reachable = filterBlocksWithinReach(exposedBlocks, eyePos, maxReachSq);
            if (!reachable.isEmpty()) {
                double clearance = ((Number) MapsKt.getValue(grid.getClearanceScores(), cellKey)).doubleValue();
                double wallPenalty = VeinMiningPlanner.INSTANCE.wallProximityPenalty(clearance);
                spots.add(new VeinMiningPlanner.StandSpot(cellKey, feetPos, eyePos, reachable, wallPenalty));
            }
        }
        return spots;
    }

    private static List<BlockPos> filterBlocksWithinReach(List<BlockPos> blocks, Vec3 eyePos, double maxReachSq) {
        List<BlockPos> reachable = new ArrayList<>();
        for (BlockPos pos : blocks) {
            if (new AABB(pos).distanceToSqr(eyePos) <= maxReachSq) {
                reachable.add(pos);
            }
        }
        return reachable;
    }

    private static Set<BlockPos> collectReachableSet(List<VeinMiningPlanner.StandSpot> standSpots) {
        Set<BlockPos> result = new HashSet<>();
        for (VeinMiningPlanner.StandSpot spot : standSpots) {
            for (Object raw : spot.getReachableBlocks()) {
                result.add((BlockPos) raw);
            }
        }
        return result;
    }

    private static Map<BlockPos, Double> computeBlockBaseCosts(
        Set<BlockPos> blocks,
        double spreadFactor,
        Function1 blockCostFn
    ) {
        Map<BlockPos, Double> costs = new LinkedHashMap<>();
        for (BlockPos pos : blocks) {
            double stateCost = ((Number) blockCostFn.invoke(WorldUtils.getBlockStateOrCached(pos))).doubleValue();
            double spreadBonus = 1.5 * MiningVeinSiteEvaluator.INSTANCE.estimateSpreadYield(pos, spreadFactor);
            double highTierBonus = MiningVeinSiteEvaluator.INSTANCE.getBlockWeight(pos) == 1.0 ? 20.0 : 0.0;
            costs.put(pos, stateCost - spreadBonus - highTierBonus);
        }
        return costs;
    }

    private static List<PlannedSelection> selectGreedySequence(SequenceContext ctx, Vec3 startFeet, Vec3 initialLookDir) {
        VeinMiningPlanner.ShortestPathTree pathTree = VeinGridPathfinder.computeShortestPaths(
            ctx.grid, ctx.grid.getOriginCellKey()
        );
        VeinMiningPlanner.StandSpot currentSpot = findSpotByCell(ctx.standSpots, pathTree.getSourceCell());
        Vec3 currentLook = initialLookDir;
        Vec3 currentFeet = startFeet;
        Map<BlockPos, Integer> failCounts = new HashMap<>();
        List<PlannedSelection> selections = new ArrayList<>();

        while (!ctx.remainingBlocks.isEmpty() && selections.size() < MAX_SEQUENCE_PICKS && ctx.aimChecks.element < MAX_AIM_CHECKS) {
            List<VeinMiningPlanner.BlockTargetCandidate> candidates = gatherPassCandidates(
                ctx, pathTree, currentSpot, currentFeet, currentLook
            );
            if (candidates.isEmpty()) {
                if (ctx.relaxedSweep || !selections.isEmpty()) {
                    break;
                }
                ctx.relaxedSweep = true;
                continue;
            }
            PickAttemptResult attempt = pickFirstAimableCandidate(ctx, candidates, failCounts);
            if (attempt.picked() == null) {
                if (attempt.prunedBlock()) {
                    continue;
                }
                break;
            }
            VeinMiningPlanner.BlockTargetCandidate chosen = attempt.picked();
            VeinMiningPlanner.StandSpot nextSpot = chosen.getStandSpot();
            List<Vec3> path = VeinGridPathfinder.reconstructSmoothedPath(ctx.grid, pathTree, nextSpot.getCellKey());
            selections.add(new PlannedSelection(chosen, pathTree.getSourceCell(), path));
            ctx.remainingBlocks.remove(chosen.getBlockPos());
            if (nextSpot.getCellKey() != pathTree.getSourceCell()) {
                pathTree = VeinGridPathfinder.computeShortestPaths(ctx.grid, nextSpot.getCellKey());
            }
            currentSpot = nextSpot;
            currentLook = chosen.getAimDirection();
            currentFeet = nextSpot.getFeetPos();
        }
        return selections;
    }

    private static VeinMiningPlanner.StandSpot findSpotByCell(List<VeinMiningPlanner.StandSpot> spots, long cellKey) {
        for (VeinMiningPlanner.StandSpot spot : spots) {
            if (spot.getCellKey() == cellKey) {
                return spot;
            }
        }
        return null;
    }

    private static List<VeinMiningPlanner.BlockTargetCandidate> gatherPassCandidates(
        SequenceContext ctx,
        VeinMiningPlanner.ShortestPathTree pathTree,
        VeinMiningPlanner.StandSpot currentSpot,
        Vec3 currentFeet,
        Vec3 currentLook
    ) {
        int remainingAtCurrent = countRemainingAtSpot(currentSpot, ctx.remainingBlocks);
        double leaveSpotPenalty = 6.0 * (double) Math.min(3, remainingAtCurrent);
        List<VeinMiningPlanner.BlockTargetCandidate> candidates = new ArrayList<>();

        for (VeinMiningPlanner.StandSpot spot : ctx.standSpots) {
            Double distObj = (Double) pathTree.getDistances().get(spot.getCellKey());
            if (distObj == null) {
                continue;
            }
            List<BlockPos> activeInSpot = filterRemainingInSpot(spot, ctx.remainingBlocks);
            if (activeInSpot.isEmpty()) {
                continue;
            }
            appendCandidatesForSpot(
                ctx, pathTree, spot, distObj, activeInSpot, leaveSpotPenalty, currentFeet, currentLook, candidates
            );
        }
        return candidates;
    }

    private static void appendCandidatesForSpot(
        SequenceContext ctx,
        VeinMiningPlanner.ShortestPathTree pathTree,
        VeinMiningPlanner.StandSpot spot,
        double pathDistance,
        List<BlockPos> activeInSpot,
        double leaveSpotPenalty,
        Vec3 currentFeet,
        Vec3 currentLook,
        List<VeinMiningPlanner.BlockTargetCandidate> out
    ) {
        boolean movingCells = spot.getCellKey() != pathTree.getSourceCell();
        double moveCost = computeSpotMoveCost(ctx, movingCells, pathDistance, leaveSpotPenalty);
        double spotBaseCost = moveCost + spot.getWallPenalty() - ctx.clusterBonusScale * (double) Math.min(6, activeInSpot.size() - 1);
        double travelDist = movingCells ? pathDistance : 0.0;

        for (BlockPos blockPos : activeInSpot) {
            if (!ctx.relaxedSweep && movingCells
                && VeinMiningPlanner.INSTANCE.projectAlongDirection(blockPos, currentFeet, ctx.sweepDir) < -2.5) {
                continue;
            }
            Vec3 aimDir = WorldUtils.centerOf(blockPos).subtract(spot.getEyePos()).normalize();
            if (aimDir.y > MAX_UPWARD_AIM_SIN) {
                continue;
            }
            double turnDegrees = Math.toDegrees(Math.acos(RangesKt.coerceIn(aimDir.dot(currentLook), -1.0, 1.0)));
            double turnCost = 1.36 * MathKt.log2(turnDegrees / 4.0 + 1.0);
            double totalCost = spotBaseCost + turnCost + ctx.blockBaseCosts.get(blockPos);
            out.add(new VeinMiningPlanner.BlockTargetCandidate(blockPos, spot, aimDir, totalCost, travelDist));
        }
    }

    private static double computeSpotMoveCost(
        SequenceContext ctx,
        boolean movingCells,
        double pathDistance,
        double leaveSpotPenalty
    ) {
        if (!movingCells) {
            return 0.0;
        }
        double travelTerm = pathDistance > 2.0
            ? pathDistance * ctx.sprintPace + ctx.crouchTransitionPenalty
            : pathDistance * ctx.shortStepPace;
        return 5.0 + leaveSpotPenalty + travelTerm;
    }

    private static int countRemainingAtSpot(VeinMiningPlanner.StandSpot spot, Set<BlockPos> remaining) {
        if (spot == null || spot.getReachableBlocks() == null) {
            return 0;
        }
        int count = 0;
        for (Object raw : spot.getReachableBlocks()) {
            if (remaining.contains((BlockPos) raw)) {
                count++;
            }
        }
        return count;
    }

    private static List<BlockPos> filterRemainingInSpot(VeinMiningPlanner.StandSpot spot, Set<BlockPos> remaining) {
        List<BlockPos> active = new ArrayList<>();
        for (Object raw : spot.getReachableBlocks()) {
            BlockPos pos = (BlockPos) raw;
            if (remaining.contains(pos)) {
                active.add(pos);
            }
        }
        return active;
    }

    private static PickAttemptResult pickFirstAimableCandidate(
        SequenceContext ctx,
        List<VeinMiningPlanner.BlockTargetCandidate> candidates,
        Map<BlockPos, Integer> failCounts
    ) {
        Comparator<VeinMiningPlanner.BlockTargetCandidate> byCost = (a, b) -> ComparisonsKt.compareValues(a.getCost(), b.getCost());
        List<VeinMiningPlanner.BlockTargetCandidate> sorted = CollectionsKt.sortedWith(candidates, byCost);
        boolean pruned = false;

        for (VeinMiningPlanner.BlockTargetCandidate candidate : sorted) {
            if (ctx.aimChecks.element >= MAX_AIM_CHECKS) {
                break;
            }
            BlockPos pos = candidate.getBlockPos();
            if (!ctx.remainingBlocks.contains(pos)) {
                continue;
            }
            VeinMiningPlanner.BlockTargetCandidate aimed = resolveStandingOrCrouchedAim(ctx, candidate);
            if (aimed != null) {
                return new PickAttemptResult(aimed, pruned);
            }
            int failures = failCounts.merge(pos, 1, Integer::sum);
            if (failures > 20) {
                ctx.remainingBlocks.remove(pos);
                pruned = true;
            }
        }
        return new PickAttemptResult(null, pruned);
    }

    private static VeinMiningPlanner.BlockTargetCandidate resolveStandingOrCrouchedAim(
        SequenceContext ctx,
        VeinMiningPlanner.BlockTargetCandidate candidate
    ) {
        Vec3 standingAim = tryCandidateAim(ctx, candidate, false);
        if (standingAim != null) {
            return candidate.withAim(standingAim, false);
        }
        if (ctx.crouchEyeOffset > 0.0) {
            Vec3 crouchedAim = tryCandidateAim(ctx, candidate, true);
            if (crouchedAim != null) {
                return candidate.withAim(crouchedAim, true);
            }
        }
        return null;
    }

    public static Vec3 tryCandidateAim(
        SequenceContext ctx,
        VeinMiningPlanner.BlockTargetCandidate candidate,
        boolean crouched
    ) {
        ctx.aimChecks.element++;
        Vec3 baseEye = candidate.getStandSpot().getEyePos();
        Vec3 eyePos = crouched ? baseEye.add(0.0, ctx.crouchEyeOffset, 0.0) : baseEye;
        return findValidAimPoint(candidate.getBlockPos(), eyePos, ctx.reach, ctx.obstacles, ctx.ignoredBlocks);
    }

    private static List<PlannedBlockBreak> buildPlannedBreaks(
        List<PlannedSelection> selections,
        double crouchEyeOffset,
        boolean currentlyCrouched,
        int currentStandStreak,
        SequenceContext ctx
    ) {
        List<PlannedBlockBreak> output = new ArrayList<>();
        int start = 0;
        while (start < selections.size()) {
            int end = start + 1;
            while (end < selections.size() && selections.get(end).candidate().getTravelDistance() <= 2.0) {
                end++;
            }
            boolean continuesCurrentSpot = start == 0 && selections.get(0).candidate().getTravelDistance() <= 2.0;
            int groupStreak = end - start + (continuesCurrentSpot ? currentStandStreak : 0);
            boolean desiredCrouch = computeDesiredCrouch(
                crouchEyeOffset, continuesCurrentSpot, currentStandStreak, currentlyCrouched, groupStreak
            );
            emitGroupBreaks(selections.subList(start, end), crouchEyeOffset, groupStreak, desiredCrouch, ctx, output);
            start = end;
        }
        return output;
    }

    private static boolean computeDesiredCrouch(
        double crouchEyeOffset,
        boolean continuesCurrentSpot,
        int currentStandStreak,
        boolean currentlyCrouched,
        int groupStreak
    ) {
        if (crouchEyeOffset == 0.0) {
            return true;
        }
        if (continuesCurrentSpot && currentStandStreak > 0) {
            return !currentlyCrouched;
        }
        return groupStreak < 3;
    }

    private static void emitGroupBreaks(
        List<PlannedSelection> group,
        double crouchEyeOffset,
        int groupStreak,
        boolean desiredCrouch,
        SequenceContext ctx,
        List<PlannedBlockBreak> output
    ) {
        List<PlannedSelection> aligned = new ArrayList<>();
        List<PlannedSelection> fallback = new ArrayList<>();

        for (PlannedSelection entry : group) {
            VeinMiningPlanner.BlockTargetCandidate cand = entry.candidate();
            if (crouchEyeOffset == 0.0 || cand.isCrouched() == desiredCrouch) {
                aligned.add(entry);
                continue;
            }
            Vec3 reAimed = tryCandidateAim(ctx, cand, desiredCrouch);
            if (reAimed != null) {
                aligned.add(new PlannedSelection(cand.withAim(reAimed, desiredCrouch), entry.fromCell(), entry.path()));
            } else {
                fallback.add(entry);
            }
        }

        for (PlannedSelection entry : CollectionsKt.plus(aligned, fallback)) {
            output.add(toPlannedBlockBreak(entry, crouchEyeOffset, groupStreak, desiredCrouch));
        }
    }

    private static PlannedBlockBreak toPlannedBlockBreak(
        PlannedSelection entry,
        double crouchEyeOffset,
        int groupStreak,
        boolean desiredCrouch
    ) {
        VeinMiningPlanner.BlockTargetCandidate cand = entry.candidate();
        VeinMiningPlanner.StandSpot spot = cand.getStandSpot();
        Vec3 feetPos = spot.getFeetPos();
        BlockPos supportPos = BlockPos.containing(feetPos.x, feetPos.y - 0.01, feetPos.z);
        Vec3 effectiveEye = cand.isCrouched() ? spot.getEyePos().add(0.0, crouchEyeOffset, 0.0) : spot.getEyePos();
        boolean postureMismatch = crouchEyeOffset > 0.0 && cand.isCrouched() != desiredCrouch;
        return new PlannedBlockBreak(
            cand.getBlockPos(),
            cand.getAimPoint(),
            cand.isCrouched(),
            supportPos,
            feetPos,
            effectiveEye,
            spot.getCellKey(),
            entry.fromCell(),
            entry.path(),
            groupStreak,
            postureMismatch
        );
    }

    public static final class SequenceContext {
        final MiningNavigationGrid grid;
        final List<VeinMiningPlanner.StandSpot> standSpots;
        final Set<BlockPos> remainingBlocks;
        final Map<BlockPos, Double> blockBaseCosts;
        final Vec3 sweepDir;
        final double crouchEyeOffset;
        final double reach;
        final double sprintPace;
        final double shortStepPace;
        final double crouchTransitionPenalty;
        final double clusterBonusScale;
        final Set<?> ignoredBlocks;
        final List<?> obstacles;
        final IntRef aimChecks = new IntRef();
        boolean relaxedSweep;

        SequenceContext(
            MiningNavigationGrid grid,
            List<VeinMiningPlanner.StandSpot> standSpots,
            Set<BlockPos> remainingBlocks,
            Map<BlockPos, Double> blockBaseCosts,
            Vec3 sweepDir,
            double crouchEyeOffset,
            double reach,
            double speedMultiplier,
            Set<?> ignoredBlocks,
            List<?> obstacles
        ) {
            this.grid = grid;
            this.standSpots = standSpots;
            this.remainingBlocks = remainingBlocks;
            this.blockBaseCosts = blockBaseCosts;
            this.sweepDir = sweepDir;
            this.crouchEyeOffset = crouchEyeOffset;
            this.reach = reach;
            this.sprintPace = 1.0 / (speedMultiplier * 2.159);
            this.shortStepPace = crouchEyeOffset > 0.0 ? this.sprintPace / 0.3 : this.sprintPace;
            this.crouchTransitionPenalty = crouchEyeOffset > 0.0 ? 2.0 * this.shortStepPace : 0.0;
            this.clusterBonusScale = 5.0 + 0.5 * this.shortStepPace;
            this.ignoredBlocks = ignoredBlocks;
            this.obstacles = obstacles;
        }
    }

    private record PlannedSelection(VeinMiningPlanner.BlockTargetCandidate candidate, long fromCell, List<Vec3> path) {
    }

    private record PickAttemptResult(VeinMiningPlanner.BlockTargetCandidate picked, boolean prunedBlock) {
    }
}
