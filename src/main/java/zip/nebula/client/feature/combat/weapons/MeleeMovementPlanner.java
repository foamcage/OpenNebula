package zip.nebula.client.feature.combat.weapons;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import kotlin.Pair;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.melee.MeleeCandidateSimulator;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.Candidate;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.ScheduledCandidate;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.ScoredCandidate;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.SearchSession;
import zip.nebula.client.feature.combat.weapons.melee.MeleeMovementModels.SimulationResult;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeMovementPlanner {

    public static final MeleeMovementPlanner.Companion COMPANION = new MeleeMovementPlanner.Companion(null);
    public static final int STABLE_MASK = 8;
    public static final Map DIRECTION_LABELS = MapsKt.toMap(
        CollectionsKt.zip(
            SlayerFootworkController.COMPANION.getItems(),
            CollectionsKt.listOf(new String[] { "W", "WA", "A", "SA", "S", "SD", "D", "WD" })
        )
    );
    public static final List<Float> YAW_PERTURBATIONS = CollectionsKt.listOf(new Float[] { 7.0F, -7.0F });
    public static final List<Integer> PULSE_DURATIONS = CollectionsKt.listOf(new Integer[] { 2, 4 });
    public static final float YAW_SMOOTH_ALPHA = 1.0F - (float) Math.exp(-0.125F);

    public final Function1 positionAllowedPredicate;
    public final Function0 sneakHoldTicksSupplier;
    public long currentTick;
    public ScheduledCandidate activePlan;
    public final ArrayDeque<ScheduledCandidate> scheduledPlans;
    public SearchSession pendingSearch;
    public Candidate lastSelectedCandidate;
    public int lastStrafeDirection;
    public long lastStrafeFlipTick;
    public long sneakHoldUntilTick;
    public MeleeMovementPlanner.StepDirection requestedStepDirection;
    public double bestApproachDistance;
    public String lastLoggedPlanSummary;
    public boolean brakeLogged;
    public int stalledTicks;
    public boolean forwardBlocked;

    public MeleeMovementPlanner(Function1 positionAllowedPredicate2, Function0 sneakHoldTicksSupplier2) {
        this.positionAllowedPredicate = positionAllowedPredicate2;
        this.sneakHoldTicksSupplier = sneakHoldTicksSupplier2;
        this.scheduledPlans = new ArrayDeque<>();
        this.lastStrafeFlipTick = -4611686018427387904L;
        this.bestApproachDistance = Double.MAX_VALUE;
    }

    public static final MeleeMovementPlanner.Companion getCOMPANION() {
        return COMPANION;
    }

    public static final Map getDIRECTION_LABELS() {
        return DIRECTION_LABELS;
    }

    public static final CharSequence formatRejectionCount(Map.Entry entry) {
        return entry.getKey() + " " + entry.getValue();
    }

    public final boolean isForwardBlocked() {
        return this.forwardBlocked;
    }

    public final int getStalledTicks() {
        return this.stalledTicks;
    }

    public final void reset() {
        this.currentTick = 0L;
        this.activePlan = null;
        this.scheduledPlans.clear();
        this.pendingSearch = null;
        this.lastSelectedCandidate = null;
        this.lastStrafeDirection = 0;
        this.lastStrafeFlipTick = -4611686018427387904L;
        this.sneakHoldUntilTick = 0L;
        this.requestedStepDirection = null;
        this.bestApproachDistance = Double.MAX_VALUE;
        this.stalledTicks = 0;
        this.forwardBlocked = false;
        this.lastLoggedPlanSummary = null;
        this.brakeLogged = false;
    }

    public final WalkPathExecutor.Controls tick(MeleeMovementPlanner.PlanRequest planRequest) {
        long startNanos = System.nanoTime();
        this.currentTick++;
        PlayerPhysicsSimulator currentPose = SlayerFootworkController.COMPANION.getPosition();
        updateStallTracker(planRequest, currentPose);

        if (this.activePlan == null && this.scheduledPlans.isEmpty() && this.pendingSearch == null) {
            seedInitialApproach(planRequest, currentPose);
        }

        promoteDuePlans();
        SearchSession session = obtainActiveOrNewSession(planRequest, currentPose);
        advanceSearchBudget(session, startNanos);
        return sampleInputAtTick(this.currentTick, planRequest);
    }

    private SearchSession obtainActiveOrNewSession(
        MeleeMovementPlanner.PlanRequest planRequest,
        PlayerPhysicsSimulator currentPose
    ) {
        if (this.pendingSearch != null && this.currentTick <= this.pendingSearch.getCommitTick() + 2L) {
            return this.pendingSearch;
        }
        return startSearchSession(planRequest, currentPose);
    }

    private SearchSession startSearchSession(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator startPose) {
        List<WalkPathExecutor.Controls> committedInputs = new ArrayList<>(2);
        for (int offset = 0; offset < 2; offset++) {
            committedInputs.add(sampleInputAtTick(this.currentTick + (long) offset, planRequest));
        }

        List<Vec3> predictedPositions = predictTargetPositions(planRequest);
        boolean needsBrake = MeleeCandidateSimulator.shouldBrakeBeforeTarget(
            this, planRequest, startPose, committedInputs, predictedPositions
        );
        double radiusOffset = Math.max(0.0, (double) planRequest.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
        double surfaceDist = WorldUtils.horizontalDistance(startPose.getPosition(), predictedPositions.get(0)) - radiusOffset;
        if (surfaceDist > planRequest.getDistanceBand().getMaxDistance() + 1.5) {
            this.sneakHoldUntilTick = 0L;
        }

        boolean holdSneak = !planRequest.isForceSneak() && (planRequest.isPreferSneak() || this.currentTick < this.sneakHoldUntilTick);
        boolean insideMinBand = surfaceDist < planRequest.getDistanceBand().getMinDistance();
        SearchSession session = new SearchSession(
            planRequest, startPose, committedInputs, this.currentTick, predictedPositions, needsBrake, holdSneak, this.requestedStepDirection
        );
        this.requestedStepDirection = null;

        boolean finePulse = needsBrake || needsFinePulseControl(planRequest, startPose, predictedPositions.get(0));
        session.getPendingCandidates().addAll(
            MeleeCandidateSimulator.generateCandidates(planRequest, finePulse, needsBrake, holdSneak, insideMinBand, PULSE_DURATIONS)
        );
        this.pendingSearch = session;
        return session;
    }

    private List<Vec3> predictTargetPositions(MeleeMovementPlanner.PlanRequest planRequest) {
        Vec3 baseTargetPos = planRequest.getTarget().getPosition();
        List<Vec3> positions = new ArrayList<>(13);
        for (int tick = 0; tick < 13; tick++) {
            positions.add(planRequest.isPredictTargetMotion() ? planRequest.getTarget().predictPosition((double) tick) : baseTargetPos);
        }
        return positions;
    }

    private void advanceSearchBudget(SearchSession session, long tickStartNanos) {
        long batchStartNanos = System.nanoTime();
        int initialSimTicks = session.getSimulatedTickCount();
        boolean completed = false;

        while (!completed
            && System.nanoTime() - tickStartNanos < 1_500_000L
            && session.getSimulatedTickCount() - initialSimTicks < 300) {
            completed = stepSearchOnce(session);
        }

        session.setElapsedNanos(session.getElapsedNanos() + (System.nanoTime() - batchStartNanos));
        if (completed) {
            commitSearchResult(session);
        }
    }

    private boolean stepSearchOnce(SearchSession session) {
        Candidate nextCandidate = session.getPendingCandidates().removeFirstOrNull();
        if (nextCandidate != null) {
            SimulationResult simResult = MeleeCandidateSimulator.simulateCandidate(this, session, nextCandidate, 0.0F);
            session.setSimulatedTickCount(session.getSimulatedTickCount() + simResult.getSimulatedTicks());
            if (simResult.getRejectionReason() == null) {
                double score = MeleeCandidateSimulator.scoreSimulation(this, session, simResult);
                session.getScoredCandidates().add(new ScoredCandidate(simResult, score));
            } else {
                session.getRejectedSimulations().add(simResult);
            }
            return false;
        }

        if (session.getScoredCandidates().isEmpty() && !session.isFallbackQueued()) {
            session.setFallbackQueued(true);
            boolean forceSneak = session.getRequest().isForceSneak();
            if (!forceSneak) {
                session.getPendingCandidates().add(new Candidate(0, 0, false, true, 0));
            }
            session.getPendingCandidates().add(new Candidate(-1, 0, false, true, 0));
            session.getPendingCandidates().add(new Candidate(-1, 0, false, forceSneak, 4));
            return false;
        }

        int certIndex = session.getCertificationIndex();
        ScoredCandidate toCertify = certIndex < 3
            ? CollectionsKt.getOrNull(session.getSortedCandidates(), certIndex)
            : null;
        if (toCertify != null) {
            session.setCertificationIndex(certIndex + 1);
            if (MeleeCandidateSimulator.certifyCandidate(this, session, toCertify.getSimulation(), YAW_PERTURBATIONS)) {
                session.setCertifiedCandidate(toCertify);
            }
            return session.getCertifiedCandidate() != null;
        }
        return true;
    }

    private void commitSearchResult(SearchSession session) {
        ScoredCandidate certified = session.getCertifiedCandidate();
        Candidate certifiedCandidate = certified != null && certified.getSimulation() != null
            ? certified.getSimulation().getCandidate()
            : null;
        Candidate fallbackCandidate = new Candidate(
            0,
            0,
            false,
            session.getRequest().isForceSneak() || this.currentTick < this.sneakHoldUntilTick,
            0
        );
        Candidate chosen = certifiedCandidate != null ? certifiedCandidate : fallbackCandidate;

        this.lastSelectedCandidate = certifiedCandidate;
        this.pendingSearch = null;
        this.forwardBlocked = MeleeCandidateSimulator.detectForwardBlockage(session);

        if (chosen.getStrafe() != 0) {
            if (this.lastStrafeDirection != 0 && chosen.getStrafe() != this.lastStrafeDirection) {
                this.lastStrafeFlipTick = this.currentTick;
            }
            this.lastStrafeDirection = chosen.getStrafe();
        }
        if (chosen.getForward() < 0 && !chosen.isSneak()) {
            this.sneakHoldUntilTick = 0L;
        }
        if (chosen.isSneak()
            && session.isNeedsBrake()
            && !session.getRequest().isForceSneak()
            && !session.getRequest().isPreferSneak()
            && this.currentTick >= this.sneakHoldUntilTick) {
            this.sneakHoldUntilTick = this.currentTick + KotlinReflectBridge.unboxLong(this.sneakHoldTicksSupplier.invoke());
        }

        this.scheduledPlans.addLast(new ScheduledCandidate(chosen, session.getCommitTick()));
        MeleeCandidateSimulator.logPlanSummary(this, session, chosen);
    }

    private WalkPathExecutor.Controls sampleInputAtTick(long tick, MeleeMovementPlanner.PlanRequest planRequest) {
        ScheduledCandidate matchingPlan = null;
        ListIterator<ScheduledCandidate> iterator = this.scheduledPlans.listIterator(this.scheduledPlans.size());
        while (iterator.hasPrevious()) {
            ScheduledCandidate candidate = iterator.previous();
            if (tick >= candidate.getStartTick()) {
                matchingPlan = candidate;
                break;
            }
        }
        if (matchingPlan == null) {
            matchingPlan = this.activePlan;
        }
        if (matchingPlan != null) {
            WalkPathExecutor.Controls controls = matchingPlan.inputAtAbsoluteTick(tick);
            if (controls != null) {
                return controls;
            }
        }
        return new WalkPathExecutor.Controls(planRequest.isForceSneak());
    }

    private void promoteDuePlans() {
        while (true) {
            ScheduledCandidate head = this.scheduledPlans.firstOrNull();
            if (head == null || this.currentTick < head.getStartTick()) {
                return;
            }
            this.activePlan = this.scheduledPlans.removeFirst();
        }
    }

    private void seedInitialApproach(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator startPose) {
        if (planRequest.isSpacingOnly() || !startPose.isEnabled()) {
            return;
        }
        Vec3 goalPos = planRequest.getWaypointOverride() != null
            ? planRequest.getWaypointOverride()
            : planRequest.getTarget().getPosition();
        Pair pair = SlayerFootworkController.COMPANION.resolvePair(
            startPose.getFactorAlt(),
            goalPos.x - startPose.getDistanceSecondary(),
            goalPos.z - startPose.getDistanceInternal(),
            new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
        );
        int forward = ((Number) pair.component1()).intValue();
        int strafe = ((Number) pair.component2()).intValue();
        if (forward >= 0 || planRequest.isAllowBackward()) {
            Candidate seed = new Candidate(
                forward,
                strafe,
                forward > 0 && !planRequest.isForceSneak(),
                planRequest.isForceSneak(),
                4
            );
            if (!MeleeCandidateSimulator.wouldOvershootTarget(planRequest, startPose, seed)) {
                this.activePlan = new ScheduledCandidate(seed, this.currentTick);
            }
        }
    }

    private void updateStallTracker(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator startPose) {
        Vec3 goalPos = planRequest.getWaypointOverride() != null
            ? planRequest.getWaypointOverride()
            : planRequest.getTarget().getPosition();
        double dist = WorldUtils.horizontalDistance(startPose.getPosition(), goalPos);

        if (planRequest.isSpacingOnly()) {
            this.stalledTicks = 0;
            this.bestApproachDistance = Double.MAX_VALUE;
        } else if (dist < this.bestApproachDistance - 0.2) {
            this.stalledTicks = 0;
            this.bestApproachDistance = dist;
        } else {
            this.stalledTicks++;
            if (dist > this.bestApproachDistance) {
                this.bestApproachDistance = dist;
            }
        }
    }

    private boolean needsFinePulseControl(
        MeleeMovementPlanner.PlanRequest planRequest,
        PlayerPhysicsSimulator startPose,
        Vec3 targetPos
    ) {
        double speedScale = (double) ActionBarStatsParser.INSTANCE.getCount() / 65.0 * 0.25;
        return speedScale > 0.5 * planRequest.getDistanceBand().getBandWidth()
            && startPose.getSecondaryPosition().horizontalDistance() > 0.05
            && WorldUtils.horizontalDistance(startPose.getPosition(), targetPos)
                <= planRequest.getDistanceBand().getMaxDistance() + speedScale + 1.0;
    }

    public record PlanRequest(
        MobMotionTracker target,
        double attackReach,
        MeleeMovementPlanner.DistanceBand distanceBand,
        Vec3 waypointOverride,
        boolean spacingOnly,
        boolean predictTargetMotion,
        boolean allowBackward,
        boolean allowBrakeSneak,
        boolean forceSneak,
        boolean preferSneak,
        boolean allowShallowWater,
        double inputPenaltyWeight,
        double goalErrorWeight,
        Function1 lineOfSightFilter
    ) {

        @JvmField
        public static final int STABLE_MASK = 8;

        public MobMotionTracker getTarget() {
            return this.target;
        }

        public double getAttackReach() {
            return this.attackReach;
        }

        public MeleeMovementPlanner.DistanceBand getDistanceBand() {
            return this.distanceBand;
        }

        public Vec3 getWaypointOverride() {
            return this.waypointOverride;
        }

        public boolean isSpacingOnly() {
            return this.spacingOnly;
        }

        public boolean isPredictTargetMotion() {
            return this.predictTargetMotion;
        }

        public boolean isAllowBackward() {
            return this.allowBackward;
        }

        public boolean isAllowBrakeSneak() {
            return this.allowBrakeSneak;
        }

        public boolean isForceSneak() {
            return this.forceSneak;
        }

        public boolean isPreferSneak() {
            return this.preferSneak;
        }

        public boolean isAllowShallowWater() {
            return this.allowShallowWater;
        }

        public double getInputPenaltyWeight() {
            return this.inputPenaltyWeight;
        }

        public double getGoalErrorWeight() {
            return this.goalErrorWeight;
        }

        public Function1 getLineOfSightFilter() {
            return this.lineOfSightFilter;
        }
    }

    public record DistanceBand(
        double minDistance,
        double maxDistance,
        double idealDistance,
        double hardMinDistance
    ) {

        public double getMinDistance() {
            return this.minDistance;
        }

        public double getMaxDistance() {
            return this.maxDistance;
        }

        public double getIdealDistance() {
            return this.idealDistance;
        }

        public double getHardMinDistance() {
            return this.hardMinDistance;
        }

        public double getBandWidth() {
            return this.maxDistance - this.minDistance;
        }
    }

    public enum StepDirection {
        BACK,
        LEFT,
        RIGHT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final Map getDirectionLabels() {
            return MeleeMovementPlanner.getDIRECTION_LABELS();
        }
    }
}
