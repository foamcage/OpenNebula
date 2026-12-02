package zip.nebula.client.util.pathfinding.search;

import java.util.ArrayList;
import java.util.List;
import kotlin.Pair;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftPathEvaluator;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftPathScore;
import zip.nebula.client.feature.mining.vein.solver.VeinDistanceGraph;
import zip.nebula.client.util.pathfinding.engine.LeapSettings;

public final class LeapRoutePlanner {
    public static final List ROBUST_TICK_OFFSETS = CollectionsKt.listOf(new Integer[]{-1, 2});

    public final VeinDistanceGraph distanceField;
    public final MineshaftPathEvaluator simulator;
    public final ShaftPoint startPosition;
    public final ShaftPoint goalPosition;
    public final LeapSettings config;
    public final Function1 landingValidator;
    public final Function1 finalVerifier;
    public LeapRoutePlanner.SearchStage stage;
    public final ArrayDeque pendingJobs;
    public final ArrayList firstHopResults;
    public final ArrayList chainedFirstHops;
    public final ArrayList secondHopResultsByParent;
    public List rankedPlans;
    public int nextPlanIndex;
    public LeapRoutePlanner.RobustnessCheck activeRobustnessCheck;
    public int verifiedAttempts;
    public final double walkSpeed;
    public int simulationCount;
    public int launchPointCount;
    public LeapPlan selectedPlan;
    public LeapPlan fastestPlan;
    public Double baselineWalkSeconds;

    public LeapRoutePlanner(
        VeinDistanceGraph distanceField,
        MineshaftPathEvaluator simulator,
        ShaftPoint startPosition,
        ShaftPoint goalPosition,
        LeapSettings config,
        Function1 landingValidator,
        Function1 finalVerifier,
        Double explicitBaselineSeconds
    ) {
        this.distanceField = distanceField;
        this.simulator = simulator;
        this.startPosition = startPosition;
        this.goalPosition = goalPosition;
        this.config = config;
        this.landingValidator = landingValidator;
        this.finalVerifier = finalVerifier;
        this.stage = LeapRoutePlanner.SearchStage.CELLS;
        this.pendingJobs = new ArrayDeque();
        this.firstHopResults = new ArrayList();
        this.chainedFirstHops = new ArrayList();
        this.secondHopResultsByParent = new ArrayList();
        this.rankedPlans = CollectionsKt.emptyList();
        this.walkSpeed = RangesKt.coerceAtLeast(this.config.getPace(), 1.0);
        this.baselineWalkSeconds = resolveBaselineWalkSeconds(explicitBaselineSeconds);
    }

    private Double resolveBaselineWalkSeconds(Double explicitBaselineSeconds) {
        if (explicitBaselineSeconds != null) {
            return explicitBaselineSeconds;
        }
        Double maxReachable = this.distanceField.getMaxReachableDistance();
        return maxReachable != null ? maxReachable.doubleValue() / this.walkSpeed : null;
    }

    public final int getSimulationCount() {
        return this.simulationCount;
    }

    public final int getLaunchPointCount() {
        return this.launchPointCount;
    }

    public final LeapPlan getSelectedPlan() {
        return this.selectedPlan;
    }

    public final LeapPlan getFastestPlan() {
        return this.fastestPlan;
    }

    public final Double getBaselineWalkSeconds() {
        return this.baselineWalkSeconds;
    }

    public final boolean stepBudgeted(long budgetNanos) {
        long startNanos = System.nanoTime();
        while (this.stage != LeapRoutePlanner.SearchStage.DONE) {
            if (System.nanoTime() - startNanos >= budgetNanos) {
                return false;
            }

            LeapRoutePlanner.TrajectoryJob job = (LeapRoutePlanner.TrajectoryJob) this.pendingJobs.removeFirstOrNull();
            if (job != null) {
                LeapRouteSearchHelpers.simulateTrajectoryJob(this, job);
                continue;
            }

            if (!advanceCurrentStage()) {
                return false;
            }
        }
        return true;
    }

    private boolean advanceCurrentStage() {
        return switch (this.stage) {
            case CELLS -> {
                LeapRouteSearchHelpers.seedLaunchJobs(this);
                yield false;
            }
            case FIRST -> {
                LeapRouteSearchHelpers.expandSecondHopCandidates(this);
                yield true;
            }
            case SECOND -> {
                LeapRouteSearchHelpers.rankCandidatePlans(this);
                yield true;
            }
            case ROBUST -> {
                LeapRouteSearchHelpers.stepRobustnessCheck(this);
                yield true;
            }
            case DONE -> true;
        };
    }

    public static void enqueueAngleSweepDefault(
        LeapRoutePlanner planner,
        ShaftPoint launchPos,
        double walkDist,
        int parentHopIndex,
        List pitchAngles,
        boolean allowNonJumpVariant,
        int mask,
        Object marker
    ) {
        List resolvedPitches = (mask & 8) != 0 ? planner.config.getVerticals() : pitchAngles;
        boolean resolvedAllowNonJump = (mask & 16) == 0 && allowNonJumpVariant;
        LeapRouteSearchHelpers.enqueueAngleSweep(
            planner,
            launchPos,
            walkDist,
            parentHopIndex,
            resolvedPitches,
            resolvedAllowNonJump
        );
    }

    private double estimateSingleHopSeconds(LeapRoutePlanner.SimulatedHop hop, double remainingWalkDist, double pace) {
        int flightTicks = MineshaftGeometryHelper.INSTANCE.resolveCount(
            hop.getSimulationResult(),
            hop.isJumpBeforeLeap(),
            LeapRouteSearchHelpers.usesApproachMomentum(this, hop),
            true
        );
        return hop.getApproachDistance() / pace + (double) flightTicks / 20.0 + remainingWalkDist / pace;
    }

    public static double estimateSingleHopSecondsDefault(
        LeapRoutePlanner planner,
        LeapRoutePlanner.SimulatedHop hop,
        double remainingWalkDist,
        double pace,
        int mask,
        Object marker
    ) {
        double resolvedPace = (mask & 4) != 0 ? planner.walkSpeed : pace;
        return planner.estimateSingleHopSeconds(hop, remainingWalkDist, resolvedPace);
    }

    public static final double accessEstimateSingleHopSeconds(
        LeapRoutePlanner planner,
        LeapRoutePlanner.SimulatedHop hop,
        double remainingWalkDist,
        double pace
    ) {
        return planner.estimateSingleHopSeconds(hop, remainingWalkDist, pace);
    }

    public static final ShaftPoint accessGoalPosition(LeapRoutePlanner planner) {
        return planner.goalPosition;
    }

    public static int compareGoalProximityEntries(LeapRoutePlanner planner, Object firstObj, Object secondObj) {
        LeapRoutePlanner.SimulatedHop firstHop = (LeapRoutePlanner.SimulatedHop) firstObj;
        LeapRoutePlanner.SimulatedHop secondHop = (LeapRoutePlanner.SimulatedHop) secondObj;
        ShaftPoint goal = accessGoalPosition(planner);
        double firstDist = firstHop.getSimulationResult().getTargetPoint().distanceTo(goal);
        double secondDist = secondHop.getSimulationResult().getTargetPoint().distanceTo(goal);
        return ComparisonsKt.compareValues(firstDist, secondDist);
    }

    public static int compareSpeedCostEntries(LeapRoutePlanner planner, double pace, Object firstObj, Object secondObj) {
        Pair firstPair = (Pair) firstObj;
        Pair secondPair = (Pair) secondObj;
        LeapRoutePlanner.SimulatedHop firstHop = (LeapRoutePlanner.SimulatedHop) firstPair.component1();
        double firstRemaining = ((Number) firstPair.component2()).doubleValue();
        LeapRoutePlanner.SimulatedHop secondHop = (LeapRoutePlanner.SimulatedHop) secondPair.component1();
        double secondRemaining = ((Number) secondPair.component2()).doubleValue();
        double firstSeconds = accessEstimateSingleHopSeconds(planner, firstHop, firstRemaining, pace);
        double secondSeconds = accessEstimateSingleHopSeconds(planner, secondHop, secondRemaining, pace);
        return ComparisonsKt.compareValues(firstSeconds, secondSeconds);
    }

    public enum RobustnessOutcome {
        HOLDS,
        OFF,
        HAZARD;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum SearchStage {
        CELLS,
        FIRST,
        SECOND,
        ROBUST,
        DONE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class TrajectoryJob {
        public final ShaftPoint launchPos;
        public final double approachDistance;
        public final double yawDegrees;
        public final double pitchDegrees;
        public final boolean jumpBeforeLeap;
        public final int parentHopIndex;

        public TrajectoryJob(
            ShaftPoint launchPos,
            double approachDistance,
            double yawDegrees,
            double pitchDegrees,
            boolean jumpBeforeLeap,
            int parentHopIndex
        ) {
            this.launchPos = launchPos;
            this.approachDistance = approachDistance;
            this.yawDegrees = yawDegrees;
            this.pitchDegrees = pitchDegrees;
            this.jumpBeforeLeap = jumpBeforeLeap;
            this.parentHopIndex = parentHopIndex;
        }

        public final ShaftPoint getLaunchPos() {
            return this.launchPos;
        }

        public final double getApproachDistance() {
            return this.approachDistance;
        }

        public final double getYawDegrees() {
            return this.yawDegrees;
        }

        public final double getPitchDegrees() {
            return this.pitchDegrees;
        }

        public final boolean isJumpBeforeLeap() {
            return this.jumpBeforeLeap;
        }

        public final int getParentHopIndex() {
            return this.parentHopIndex;
        }
    }

    public static final class RobustnessCheck {
        public final LeapPlan plan;
        public final ArrayDeque pendingProbes;
        public int offTargetCount;

        public RobustnessCheck(LeapPlan plan, ArrayDeque pendingProbes) {
            this.plan = plan;
            this.pendingProbes = pendingProbes;
        }

        public final LeapPlan getPlan() {
            return this.plan;
        }

        public final ArrayDeque getPendingProbes() {
            return this.pendingProbes;
        }

        public final int getOffTargetCount() {
            return this.offTargetCount;
        }

        public final void setOffTargetCount(int offTargetCount) {
            this.offTargetCount = offTargetCount;
        }
    }

    public static final class LaunchPoint {
        public final ShaftPoint position;
        public final double walkDistance;
        public final List pitchAngles;
        public final boolean allowNonJumpVariant;

        public LaunchPoint(ShaftPoint position, double walkDistance, List pitchAngles, boolean allowNonJumpVariant) {
            this.position = position;
            this.walkDistance = walkDistance;
            this.pitchAngles = pitchAngles;
            this.allowNonJumpVariant = allowNonJumpVariant;
        }

        public final ShaftPoint getPosition() {
            return this.position;
        }

        public final double getWalkDistance() {
            return this.walkDistance;
        }

        public final List getPitchAngles() {
            return this.pitchAngles;
        }

        public final boolean isAllowNonJumpVariant() {
            return this.allowNonJumpVariant;
        }
    }

    public static final class SimulatedHop {
        public final ShaftPoint launchPos;
        public final double approachDistance;
        public final double yawDegrees;
        public final double pitchDegrees;
        public final boolean jumpBeforeLeap;
        public final MineshaftPathScore simulationResult;

        public SimulatedHop(
            ShaftPoint launchPos,
            double approachDistance,
            double yawDegrees,
            double pitchDegrees,
            boolean jumpBeforeLeap,
            MineshaftPathScore simulationResult
        ) {
            this.launchPos = launchPos;
            this.approachDistance = approachDistance;
            this.yawDegrees = yawDegrees;
            this.pitchDegrees = pitchDegrees;
            this.jumpBeforeLeap = jumpBeforeLeap;
            this.simulationResult = simulationResult;
        }

        public final ShaftPoint getLaunchPos() {
            return this.launchPos;
        }

        public final double getApproachDistance() {
            return this.approachDistance;
        }

        public final double getYawDegrees() {
            return this.yawDegrees;
        }

        public final double getPitchDegrees() {
            return this.pitchDegrees;
        }

        public final boolean isJumpBeforeLeap() {
            return this.jumpBeforeLeap;
        }

        public final MineshaftPathScore getSimulationResult() {
            return this.simulationResult;
        }
    }

    public static final class PerturbationProbe {
        public final int hopIndex;
        public final int tickOffset;

        public PerturbationProbe(int hopIndex, int tickOffset) {
            this.hopIndex = hopIndex;
            this.tickOffset = tickOffset;
        }

        public final int getHopIndex() {
            return this.hopIndex;
        }

        public final int getTickOffset() {
            return this.tickOffset;
        }
    }
}
