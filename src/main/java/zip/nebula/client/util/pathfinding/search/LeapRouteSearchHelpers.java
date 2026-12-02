package zip.nebula.client.util.pathfinding.search;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftPathScore;
import zip.nebula.client.util.pathfinding.engine.LeapArcLeg;

/** Package-private search, candidate expansion, ranking, and robustness helpers for {@link LeapRoutePlanner}. */
final class LeapRouteSearchHelpers {
    private LeapRouteSearchHelpers() {
    }

    static void seedLaunchJobs(LeapRoutePlanner self) {
        List<LeapRoutePlanner.LaunchPoint> launchPoints = collectLaunchPoints(self);
        for (LeapRoutePlanner.LaunchPoint launchPoint : launchPoints) {
            enqueueAngleSweep(
                self,
                launchPoint.getPosition(),
                launchPoint.getWalkDistance(),
                -1,
                launchPoint.getPitchAngles(),
                launchPoint.isAllowNonJumpVariant()
            );
        }

        List<ShaftPoint> positions = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(self.pendingJobs, 10));
        for (Object item : self.pendingJobs) {
            LeapRoutePlanner.TrajectoryJob job = (LeapRoutePlanner.TrajectoryJob) item;
            positions.add(job.getLaunchPos());
        }

        self.launchPointCount = CollectionsKt.distinct(positions).size();
        self.stage = LeapRoutePlanner.SearchStage.FIRST;
    }

    static List<LeapRoutePlanner.LaunchPoint> collectLaunchPoints(LeapRoutePlanner self) {
        ArrayList<LeapRoutePlanner.LaunchPoint> launchPoints = new ArrayList<>();
        if (self.config.getMinAhead() <= 0.0) {
            launchPoints.add(
                new LeapRoutePlanner.LaunchPoint(
                    self.startPosition,
                    0.0,
                    self.config.getNearVerticals(),
                    self.config.isNearStanding()
                )
            );
        }

        List candidateNodes = self.distanceField.getCandidateNodes();
        if (!candidateNodes.isEmpty()) {
            appendPathCellLaunchPoints(self, candidateNodes, launchPoints);
        }

        if (self.config.getNear() > 0) {
            appendNearLaunchPoints(self, launchPoints);
        }

        return launchPoints;
    }

    private static void appendPathCellLaunchPoints(
        LeapRoutePlanner self,
        List candidateNodes,
        List<LeapRoutePlanner.LaunchPoint> launchPoints
    ) {
        Pair lastNode = (Pair) CollectionsKt.last(candidateNodes);
        double maxDist = ((Number) lastNode.getSecond()).doubleValue();
        List<Double> targetDistances = sampleTargetDistances(self, maxDist);

        for (double targetDist : targetDistances) {
            Pair closest = findClosestCandidateNode(candidateNodes, targetDist);
            ShaftPoint pos = (ShaftPoint) closest.component1();
            double walkDist = ((Number) closest.component2()).doubleValue();
            launchPoints.add(new LeapRoutePlanner.LaunchPoint(pos, walkDist, self.config.getVerticals(), false));
        }
    }

    private static List<Double> sampleTargetDistances(LeapRoutePlanner self, double maxDist) {
        ArrayList<Double> rawDistances = new ArrayList<>();
        double upperLimit = Math.floor(0.75 * maxDist);
        for (double dist = 4.0; dist <= upperLimit; dist += 4.0) {
            if (dist >= self.config.getMinAhead()) {
                rawDistances.add(dist);
            }
        }

        int maxCells = self.config.getPathCells();
        if (rawDistances.size() <= maxCells) {
            return rawDistances;
        }

        ArrayList<Double> sampled = new ArrayList<>(maxCells);
        for (int i = 0; i < maxCells; i++) {
            sampled.add(rawDistances.get(i * rawDistances.size() / maxCells));
        }
        return sampled;
    }

    private static Pair findClosestCandidateNode(List candidateNodes, double targetDist) {
        Iterator iterator = candidateNodes.iterator();
        if (!iterator.hasNext()) {
            throw new NoSuchElementException();
        }

        Pair best = (Pair) iterator.next();
        double bestDelta = Math.abs(((Number) best.getSecond()).doubleValue() - targetDist);
        while (iterator.hasNext()) {
            Pair candidate = (Pair) iterator.next();
            double candidateDelta = Math.abs(((Number) candidate.getSecond()).doubleValue() - targetDist);
            if (Double.compare(bestDelta, candidateDelta) > 0) {
                best = candidate;
                bestDelta = candidateDelta;
            }
        }
        return best;
    }

    private static void appendNearLaunchPoints(LeapRoutePlanner self, List<LeapRoutePlanner.LaunchPoint> launchPoints) {
        Iterable nearest = CollectionsKt.take(self.distanceField.getNearestNodes(8), self.config.getNear());
        for (Object item : nearest) {
            Pair pair = (Pair) item;
            ShaftPoint point = (ShaftPoint) pair.component1();
            double walkDist = ((Number) pair.component2()).doubleValue();
            if (isSeparatedFromExisting(launchPoints, point)) {
                launchPoints.add(
                    new LeapRoutePlanner.LaunchPoint(
                        point,
                        walkDist,
                        self.config.getNearVerticals(),
                        self.config.isNearStanding()
                    )
                );
            }
        }
    }

    private static boolean isSeparatedFromExisting(List<LeapRoutePlanner.LaunchPoint> existing, ShaftPoint candidate) {
        for (LeapRoutePlanner.LaunchPoint launchPoint : existing) {
            if (!(launchPoint.getPosition().distanceTo(candidate) > 2.0)) {
                return false;
            }
        }
        return true;
    }

    static void enqueueAngleSweep(
        LeapRoutePlanner self,
        ShaftPoint launchPos,
        double walkDist,
        int parentHopIndex,
        List pitchAngles,
        boolean allowNonJumpVariant
    ) {
        double baseYaw = MineshaftGeometryHelper.INSTANCE.computeDistance(launchPos, self.goalPosition);
        boolean jumpFirst = self.config.isJumpFirst() && self.distanceField.isReachable(launchPos);
        List<Boolean> jumpModes = jumpFirst && allowNonJumpVariant
            ? CollectionsKt.listOf(Boolean.TRUE, Boolean.FALSE)
            : CollectionsKt.listOf(Boolean.valueOf(jumpFirst));

        IntRange yawSteps = buildYawStepRange(self);
        int firstStep = yawSteps.getFirst();
        int lastStep = yawSteps.getLast();
        for (int step = firstStep; step <= lastStep; step++) {
            double yaw = baseYaw + (double) step * self.config.getYawStep();
            enqueuePitchJobsForYaw(self, launchPos, walkDist, yaw, parentHopIndex, pitchAngles, jumpModes);
        }
    }

    private static IntRange buildYawStepRange(LeapRoutePlanner self) {
        if (self.config.getYawSpread() >= 180.0) {
            return RangesKt.until(0, (int) (360.0 / self.config.getYawStep()));
        }
        int halfSteps = (int) (self.config.getYawSpread() / self.config.getYawStep());
        return new IntRange(-halfSteps, halfSteps);
    }

    private static void enqueuePitchJobsForYaw(
        LeapRoutePlanner self,
        ShaftPoint launchPos,
        double walkDist,
        double yaw,
        int parentHopIndex,
        List pitchAngles,
        List<Boolean> jumpModes
    ) {
        for (Object pitchObj : pitchAngles) {
            double pitch = ((Number) pitchObj).doubleValue();
            for (Boolean jumpBeforeLeap : jumpModes) {
                self.pendingJobs.add(
                    new LeapRoutePlanner.TrajectoryJob(
                        launchPos,
                        walkDist,
                        yaw,
                        pitch,
                        jumpBeforeLeap.booleanValue(),
                        parentHopIndex
                    )
                );
            }
        }
    }

    static void simulateTrajectoryJob(LeapRoutePlanner self, LeapRoutePlanner.TrajectoryJob job) {
        self.simulationCount++;
        MineshaftPathScore rawScore = self.simulator.evaluatePath(
            job.getLaunchPos(),
            job.getYawDegrees(),
            job.getPitchDegrees(),
            job.isJumpBeforeLeap(),
            3
        );
        MineshaftPathScore validScore = isValidLandingScore(self, rawScore) ? rawScore : null;
        LeapRoutePlanner.SimulatedHop hop = new LeapRoutePlanner.SimulatedHop(
            job.getLaunchPos(),
            job.getApproachDistance(),
            job.getYawDegrees(),
            job.getPitchDegrees(),
            job.isJumpBeforeLeap(),
            validScore
        );

        if (job.getParentHopIndex() < 0) {
            self.firstHopResults.add(hop);
        } else {
            ((Collection) self.secondHopResultsByParent.get(job.getParentHopIndex())).add(hop);
        }
    }

    private static boolean isValidLandingScore(LeapRoutePlanner self, MineshaftPathScore score) {
        if (score == null) {
            return false;
        }
        if (score.getTotalDistance() > self.config.getMaxFall()) {
            return false;
        }
        return ((Boolean) self.landingValidator.invoke(score.getTargetPoint())).booleanValue();
    }

    static void expandSecondHopCandidates(LeapRoutePlanner self) {
        self.stage = LeapRoutePlanner.SearchStage.SECOND;
        if (!self.config.isSecond()) {
            return;
        }

        List<Pair> reachablePairs = collectReachableFirstHopPairs(self);
        ArrayList<LeapRoutePlanner.SimulatedHop> selectedParents = new ArrayList<>();
        appendPaceSeededHops(self, reachablePairs, selectedParents);
        appendUnreachableProximityHops(self, selectedParents);

        for (LeapRoutePlanner.SimulatedHop candidate : selectedParents) {
            if (!hasNearbyChainedParent(self.chainedFirstHops, candidate)) {
                self.chainedFirstHops.add(candidate);
                self.secondHopResultsByParent.add(new ArrayList());
                LeapRoutePlanner.enqueueAngleSweepDefault(
                    self,
                    candidate.getSimulationResult().getTargetPoint(),
                    0.0,
                    self.chainedFirstHops.size() - 1,
                    null,
                    false,
                    24,
                    null
                );
            }
        }
    }

    private static List<Pair> collectReachableFirstHopPairs(LeapRoutePlanner self) {
        ArrayList<Pair> pairs = new ArrayList<>();
        for (Object item : self.firstHopResults) {
            LeapRoutePlanner.SimulatedHop hop = (LeapRoutePlanner.SimulatedHop) item;
            if (hop.getSimulationResult() == null) {
                continue;
            }
            Double dist = self.distanceField.getDistanceTo(hop.getSimulationResult().getTargetPoint());
            if (dist != null) {
                pairs.add(TuplesKt.to(hop, dist.doubleValue()));
            }
        }
        return pairs;
    }

    private static void appendPaceSeededHops(
        LeapRoutePlanner self,
        List<Pair> reachablePairs,
        Collection<LeapRoutePlanner.SimulatedHop> target
    ) {
        Collection seedPaces = self.config.getSeedPaces();
        List paces = seedPaces.isEmpty()
            ? CollectionsKt.listOf(Double.valueOf(self.walkSpeed))
            : (List) seedPaces;

        for (Object paceObj : paces) {
            double pace = ((Number) paceObj).doubleValue();
            Comparator<Object> comparator = (first, second) ->
                LeapRoutePlanner.compareSpeedCostEntries(self, pace, first, second);
            Iterable topPairs = CollectionsKt.take(CollectionsKt.sortedWith(reachablePairs, comparator), 3);
            for (Object pairObj : topPairs) {
                Pair pair = (Pair) pairObj;
                target.add((LeapRoutePlanner.SimulatedHop) pair.getFirst());
            }
        }
    }

    private static void appendUnreachableProximityHops(
        LeapRoutePlanner self,
        Collection<LeapRoutePlanner.SimulatedHop> target
    ) {
        ArrayList<LeapRoutePlanner.SimulatedHop> unreachable = new ArrayList<>();
        for (Object item : self.firstHopResults) {
            LeapRoutePlanner.SimulatedHop hop = (LeapRoutePlanner.SimulatedHop) item;
            if (hop.getSimulationResult() != null
                && self.distanceField.getDistanceTo(hop.getSimulationResult().getTargetPoint()) == null) {
                unreachable.add(hop);
            }
        }

        Comparator<Object> comparator = (first, second) ->
            LeapRoutePlanner.compareGoalProximityEntries(self, first, second);
        CollectionsKt.addAll(target, CollectionsKt.take(CollectionsKt.sortedWith(unreachable, comparator), 3));
    }

    private static boolean hasNearbyChainedParent(List chainedFirstHops, LeapRoutePlanner.SimulatedHop candidate) {
        ShaftPoint candidateTarget = candidate.getSimulationResult().getTargetPoint();
        for (Object item : chainedFirstHops) {
            LeapRoutePlanner.SimulatedHop existing = (LeapRoutePlanner.SimulatedHop) item;
            if (existing.getSimulationResult().getTargetPoint().distanceTo(candidateTarget) <= 1.0) {
                return true;
            }
        }
        return false;
    }

    static void rankCandidatePlans(LeapRoutePlanner self) {
        ArrayList<LeapPlan> candidates = new ArrayList<>();
        collectSingleHopPlans(self, candidates);
        collectChainedPlans(self, candidates);

        Comparator<LeapPlan> planComparator = (first, second) ->
            ComparisonsKt.compareValues(first.getTotalSeconds(), second.getTotalSeconds());
        self.rankedPlans = CollectionsKt.sortedWith(candidates, planComparator);
        self.fastestPlan = (LeapPlan) CollectionsKt.firstOrNull(self.rankedPlans);

        if (self.config.isRobust()) {
            self.stage = LeapRoutePlanner.SearchStage.ROBUST;
            return;
        }

        self.stage = LeapRoutePlanner.SearchStage.DONE;
        LeapPlan fastest = self.fastestPlan;
        self.selectedPlan = fastest != null && meetsSavingsThreshold(self, fastest) ? fastest : null;
    }

    private static void collectSingleHopPlans(LeapRoutePlanner self, List<LeapPlan> outPlans) {
        for (Object item : self.firstHopResults) {
            LeapRoutePlanner.SimulatedHop hop = (LeapRoutePlanner.SimulatedHop) item;
            MineshaftPathScore result = hop.getSimulationResult();
            if (result == null) {
                continue;
            }
            Double remainingDist = self.distanceField.getDistanceTo(result.getTargetPoint());
            if (remainingDist == null) {
                continue;
            }
            double distVal = remainingDist.doubleValue();
            double totalSeconds = LeapRoutePlanner.estimateSingleHopSecondsDefault(self, hop, distVal, 0.0, 4, null);
            outPlans.add(new LeapPlan(CollectionsKt.listOf(toPlannedHop(hop, distVal)), totalSeconds, self.baselineWalkSeconds));
        }
    }

    private static void collectChainedPlans(LeapRoutePlanner self, List<LeapPlan> outPlans) {
        for (int index = 0; index < self.chainedFirstHops.size(); index++) {
            LeapRoutePlanner.SimulatedHop firstHop = (LeapRoutePlanner.SimulatedHop) self.chainedFirstHops.get(index);
            double firstLegSeconds = firstHop.getApproachDistance() / self.walkSpeed
                + (double) MineshaftGeometryHelper.INSTANCE.resolveCount(
                    firstHop.getSimulationResult(),
                    firstHop.isJumpBeforeLeap(),
                    usesApproachMomentum(self, firstHop),
                    false
                ) / 20.0;
            Double firstRemainingDist = self.distanceField.getDistanceTo(firstHop.getSimulationResult().getTargetPoint());
            List secondHops = (List) self.secondHopResultsByParent.get(index);
            appendSecondHopPlansForParent(self, firstHop, firstLegSeconds, firstRemainingDist, secondHops, outPlans);
        }
    }

    private static void appendSecondHopPlansForParent(
        LeapRoutePlanner self,
        LeapRoutePlanner.SimulatedHop firstHop,
        double firstLegSeconds,
        Double firstRemainingDist,
        List secondHops,
        List<LeapPlan> outPlans
    ) {
        for (Object item : secondHops) {
            LeapRoutePlanner.SimulatedHop secondHop = (LeapRoutePlanner.SimulatedHop) item;
            MineshaftPathScore secondScore = secondHop.getSimulationResult();
            if (secondScore == null) {
                continue;
            }
            Double remainingDist = self.distanceField.getDistanceTo(secondScore.getTargetPoint());
            if (remainingDist == null) {
                continue;
            }
            double distVal = remainingDist.doubleValue();
            double cooldownWait = computeSecondHopCooldownSeconds(self, firstHop, secondHop);
            double secondFlight = (double) MineshaftGeometryHelper.INSTANCE.resolveCount(
                secondScore, secondHop.isJumpBeforeLeap(), false, true
            ) / 20.0;
            double totalSeconds = firstLegSeconds + cooldownWait + secondFlight + distVal / self.walkSpeed;
            LeapArcLeg[] legs = new LeapArcLeg[]{toPlannedHop(firstHop, firstRemainingDist), toPlannedHop(secondHop, distVal)};
            outPlans.add(new LeapPlan(CollectionsKt.listOf(legs), totalSeconds, self.baselineWalkSeconds));
        }
    }

    private static double computeSecondHopCooldownSeconds(
        LeapRoutePlanner self,
        LeapRoutePlanner.SimulatedHop firstHop,
        LeapRoutePlanner.SimulatedHop secondHop
    ) {
        int elapsedTicks = MineshaftGeometryHelper.INSTANCE.resolveCount(
            firstHop.getSimulationResult().getFallbackTicks(),
            secondHop.isJumpBeforeLeap()
        );
        return (double) Math.max(0L, self.config.getCooldownTicks() - (long) elapsedTicks) / 20.0;
    }

    static boolean usesApproachMomentum(LeapRoutePlanner self, LeapRoutePlanner.SimulatedHop hop) {
        return self.config.isWalking() || hop.getApproachDistance() > 0.0;
    }

    private static LeapArcLeg toPlannedHop(LeapRoutePlanner.SimulatedHop hop, Double remainingWalkDistance) {
        return new LeapArcLeg(
            hop.getLaunchPos(),
            hop.getApproachDistance(),
            hop.getYawDegrees(),
            hop.getPitchDegrees(),
            hop.isJumpBeforeLeap(),
            hop.getSimulationResult(),
            remainingWalkDistance
        );
    }

    static boolean meetsSavingsThreshold(LeapRoutePlanner self, LeapPlan plan) {
        if (self.baselineWalkSeconds == null) {
            return true;
        }
        double baseline = self.baselineWalkSeconds.doubleValue();
        double requiredSaving = Math.max(self.config.getMinSaving(), self.config.getMinShare() * baseline);
        return plan.getTotalSeconds() <= baseline - requiredSaving;
    }

    static void stepRobustnessCheck(LeapRoutePlanner self) {
        if (self.activeRobustnessCheck == null) {
            startNextRobustnessCheck(self);
            return;
        }

        LeapRoutePlanner.RobustnessCheck check = self.activeRobustnessCheck;
        LeapRoutePlanner.PerturbationProbe probe =
            (LeapRoutePlanner.PerturbationProbe) check.getPendingProbes().removeFirstOrNull();
        if (probe != null) {
            handlePerturbationProbe(self, check, probe);
            return;
        }

        finalizeRobustnessCheck(self, check);
    }

    private static void startNextRobustnessCheck(LeapRoutePlanner self) {
        int planIdx = self.nextPlanIndex++;
        LeapPlan candidate = (LeapPlan) CollectionsKt.getOrNull(self.rankedPlans, planIdx);
        if (candidate == null || !meetsSavingsThreshold(self, candidate) || self.nextPlanIndex > self.config.getRobustTries()) {
            self.stage = LeapRoutePlanner.SearchStage.DONE;
            return;
        }

        ArrayDeque probes = new ArrayDeque();
        List hops = candidate.getHops();
        for (int hopIdx = 0; hopIdx < hops.size(); hopIdx++) {
            LeapArcLeg leg = (LeapArcLeg) hops.get(hopIdx);
            if (!leg.isJumpBeforeLeap()) {
                continue;
            }
            for (Object offsetObj : LeapRoutePlanner.ROBUST_TICK_OFFSETS) {
                probes.add(new LeapRoutePlanner.PerturbationProbe(hopIdx, ((Number) offsetObj).intValue()));
            }
        }
        self.activeRobustnessCheck = new LeapRoutePlanner.RobustnessCheck(candidate, probes);
    }

    private static void handlePerturbationProbe(
        LeapRoutePlanner self,
        LeapRoutePlanner.RobustnessCheck check,
        LeapRoutePlanner.PerturbationProbe probe
    ) {
        List hops = check.getPlan().getHops();
        LeapArcLeg leg = (LeapArcLeg) hops.get(probe.getHopIndex());
        boolean isFinalHop = probe.getHopIndex() == CollectionsKt.getLastIndex(hops);
        LeapRoutePlanner.RobustnessOutcome outcome = evaluatePerturbation(self, leg, isFinalHop, probe.getTickOffset());

        switch (outcome) {
            case HOLDS -> {
            }
            case OFF -> recordOffTargetProbe(self, check);
            case HAZARD -> self.activeRobustnessCheck = null;
        }
    }

    private static void recordOffTargetProbe(LeapRoutePlanner self, LeapRoutePlanner.RobustnessCheck check) {
        check.setOffTargetCount(check.getOffTargetCount() + 1);
        if (check.getOffTargetCount() > maxAllowedOffProbes(self, check.getPlan())) {
            self.activeRobustnessCheck = null;
        }
    }

    private static void finalizeRobustnessCheck(LeapRoutePlanner self, LeapRoutePlanner.RobustnessCheck check) {
        self.activeRobustnessCheck = null;
        if (self.verifiedAttempts >= 3) {
            self.stage = LeapRoutePlanner.SearchStage.DONE;
            return;
        }

        self.verifiedAttempts++;
        LeapArcLeg finalLeg = (LeapArcLeg) CollectionsKt.last(check.getPlan().getHops());
        ShaftPoint landingTarget = finalLeg.getSimulatedArc().getTargetPoint();
        if (((Boolean) self.finalVerifier.invoke(landingTarget)).booleanValue()) {
            self.selectedPlan = check.getPlan();
            self.stage = LeapRoutePlanner.SearchStage.DONE;
        }
    }

    private static int maxAllowedOffProbes(LeapRoutePlanner self, LeapPlan plan) {
        return plan.getBaselineWalkSeconds() == null
            ? self.config.getLeapOnlyMisses()
            : self.config.getShortcutMisses();
    }

    private static LeapRoutePlanner.RobustnessOutcome evaluatePerturbation(
        LeapRoutePlanner self,
        LeapArcLeg leg,
        boolean isFinalHop,
        int tickOffset
    ) {
        self.simulationCount++;
        MineshaftPathScore score = self.simulator.evaluatePath(
            leg.getLaunchPos(),
            leg.getYaw(),
            leg.getLaunchVerticalVelocity(),
            leg.isJumpBeforeLeap(),
            3 + tickOffset
        );
        if (!isValidLandingScore(self, score)) {
            return LeapRoutePlanner.RobustnessOutcome.HAZARD;
        }
        if (isFinalHop) {
            return evaluateFinalHopPerturbation(self, leg, score);
        }
        ShaftPoint expectedTarget = leg.getSimulatedArc().getTargetPoint();
        boolean closeEnough = score.getTargetPoint().horizontalDistanceTo(expectedTarget) <= 1.0
            && Math.abs(score.getTargetPoint().getY() - expectedTarget.getY()) <= 0.6;
        return closeEnough ? LeapRoutePlanner.RobustnessOutcome.HOLDS : LeapRoutePlanner.RobustnessOutcome.OFF;
    }

    private static LeapRoutePlanner.RobustnessOutcome evaluateFinalHopPerturbation(
        LeapRoutePlanner self,
        LeapArcLeg leg,
        MineshaftPathScore score
    ) {
        Double perturbedWalkDist = self.distanceField.getDistanceTo(score.getTargetPoint());
        if (perturbedWalkDist == null) {
            return LeapRoutePlanner.RobustnessOutcome.OFF;
        }
        double distVal = perturbedWalkDist.doubleValue();
        double flightDeltaSeconds = (double) (score.getEffectiveTicks() - leg.getSimulatedArc().getEffectiveTicks()) / 20.0;
        Double baselineLegWalk = leg.getRemainingWalkDistance();
        double referenceDist = baselineLegWalk != null ? baselineLegWalk.doubleValue() : distVal;
        boolean holds = flightDeltaSeconds + (distVal - referenceDist) / self.walkSpeed <= 1.0;
        return holds ? LeapRoutePlanner.RobustnessOutcome.HOLDS : LeapRoutePlanner.RobustnessOutcome.OFF;
    }
}
