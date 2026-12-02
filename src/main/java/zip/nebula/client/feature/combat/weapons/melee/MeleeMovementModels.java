package zip.nebula.client.feature.combat.weapons.melee;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.comparisons.ComparisonsKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.MeleeMovementPlanner;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeMovementModels {

    private static final Comparator<ScoredCandidate> SCORE_ASCENDING = (left, right) ->
        ComparisonsKt.compareValues(left.getScore(), right.getScore());

    private MeleeMovementModels() {
    }

    public record TargetAxisFrame(double initialDistance, double unitX, double unitZ) {

        public TargetAxisFrame(Vec3 origin, Vec3 target) {
            this(
                WorldUtils.horizontalDistance(origin, target),
                computeUnitComponent(origin.x, target.x, WorldUtils.horizontalDistance(origin, target)),
                computeUnitComponent(origin.z, target.z, WorldUtils.horizontalDistance(origin, target))
            );
        }

        private static double computeUnitComponent(double from, double to, double dist) {
            return dist > 0.5 ? (to - from) / dist : 0.0;
        }

        public double signedSeparation(Vec3 currentPos, Vec3 targetPos) {
            if (this.initialDistance > 0.5) {
                return (targetPos.x - currentPos.x) * this.unitX + (targetPos.z - currentPos.z) * this.unitZ;
            }
            return WorldUtils.horizontalDistance(currentPos, targetPos);
        }

        public boolean isPastTarget(Vec3 currentPos, Vec3 targetPos) {
            return signedSeparation(currentPos, targetPos) <= 0.0;
        }

        public double projectDelta(Vec3 fromPos, Vec3 toPos) {
            return (toPos.x - fromPos.x) * this.unitX + (toPos.z - fromPos.z) * this.unitZ;
        }
    }

    public static final class Candidate {

        public final int forward;
        public final int strafe;
        public final boolean sprint;
        public final boolean sneak;
        public final int pulse;
        public final boolean moving;
        public final String label;

        public Candidate(int forward, int strafe, boolean sprint, boolean sneak, int pulse) {
            this.forward = forward;
            this.strafe = strafe;
            this.sprint = sprint;
            this.sneak = sneak;
            this.pulse = pulse;
            this.moving = forward != 0 || strafe != 0;
            this.label = buildLabel(forward, strafe, sprint, sneak, pulse, this.moving);
        }

        private static String buildLabel(
            int forward,
            int strafe,
            boolean sprint,
            boolean sneak,
            int pulse,
            boolean moving
        ) {
            String dir = (String) MeleeMovementPlanner.getDIRECTION_LABELS().get(TuplesKt.to(forward, strafe));
            if (dir == null) {
                dir = ".";
            }
            String pulsePart = pulse > 0 ? "~" + pulse : "";
            String walkPart = moving && !sprint && !sneak && forward > 0 ? " walk" : "";
            String sneakPart = sneak ? " sneak" : "";
            return dir + pulsePart + walkPart + sneakPart;
        }

        public final int getForward() {
            return this.forward;
        }

        public final int getStrafe() {
            return this.strafe;
        }

        public final boolean isSprint() {
            return this.sprint;
        }

        public final boolean isSneak() {
            return this.sneak;
        }

        public final int getPulse() {
            return this.pulse;
        }

        public final boolean isMoving() {
            return this.moving;
        }

        public final String getLabel() {
            return this.label;
        }

        public final WalkPathExecutor.Controls inputAtTick(int tick) {
            if (this.moving && (this.pulse < 1 || this.pulse > tick)) {
                return new WalkPathExecutor.Controls(this.forward, this.strafe, false, this.sneak, this.sprint, false, 36, null);
            }
            return new WalkPathExecutor.Controls(this.sneak);
        }

        @Override
        public String toString() {
            return "Candidate(forward=" + this.forward
                + ", strafe=" + this.strafe
                + ", sprint=" + this.sprint
                + ", sneak=" + this.sneak
                + ", pulse=" + this.pulse + ")";
        }

        @Override
        public int hashCode() {
            int hash = Integer.hashCode(this.forward);
            hash = hash * 31 + Integer.hashCode(this.strafe);
            hash = hash * 31 + Boolean.hashCode(this.sprint);
            hash = hash * 31 + Boolean.hashCode(this.sneak);
            return hash * 31 + Integer.hashCode(this.pulse);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Candidate that)) {
                return false;
            }
            return this.forward == that.forward
                && this.strafe == that.strafe
                && this.sprint == that.sprint
                && this.sneak == that.sneak
                && this.pulse == that.pulse;
        }
    }

    public static final class SimulationResult {

        public final Candidate candidate;
        public final double[] surfaceDistances = new double[10];
        public final double[] goalErrors = new double[10];
        public int outOfReachTicks;
        public int wallCollisionTicks;
        public int activeInputTicks;
        public int occludedChecks;
        public boolean passedThroughTarget;
        public int simulatedTicks;
        public String rejectionReason;
        public PlayerPhysicsSimulator finalPose;

        public SimulationResult(Candidate candidate) {
            this.candidate = candidate;
        }

        public final Candidate getCandidate() {
            return this.candidate;
        }

        public final double[] getSurfaceDistances() {
            return this.surfaceDistances;
        }

        public final double[] getGoalErrors() {
            return this.goalErrors;
        }

        public final int getOutOfReachTicks() {
            return this.outOfReachTicks;
        }

        public final void setOutOfReachTicks(int outOfReachTicks) {
            this.outOfReachTicks = outOfReachTicks;
        }

        public final int getWallCollisionTicks() {
            return this.wallCollisionTicks;
        }

        public final void setWallCollisionTicks(int wallCollisionTicks) {
            this.wallCollisionTicks = wallCollisionTicks;
        }

        public final int getActiveInputTicks() {
            return this.activeInputTicks;
        }

        public final void setActiveInputTicks(int activeInputTicks) {
            this.activeInputTicks = activeInputTicks;
        }

        public final int getOccludedChecks() {
            return this.occludedChecks;
        }

        public final void setOccludedChecks(int occludedChecks) {
            this.occludedChecks = occludedChecks;
        }

        public final boolean isPassedThroughTarget() {
            return this.passedThroughTarget;
        }

        public final void setPassedThroughTarget(boolean passedThroughTarget) {
            this.passedThroughTarget = passedThroughTarget;
        }

        public final int getSimulatedTicks() {
            return this.simulatedTicks;
        }

        public final void setSimulatedTicks(int simulatedTicks) {
            this.simulatedTicks = simulatedTicks;
        }

        public final String getRejectionReason() {
            return this.rejectionReason;
        }

        public final void setRejectionReason(String rejectionReason) {
            this.rejectionReason = rejectionReason;
        }

        public final PlayerPhysicsSimulator getFinalPose() {
            return this.finalPose;
        }

        public final void setFinalPose(PlayerPhysicsSimulator finalPose) {
            this.finalPose = finalPose;
        }
    }

    public record ScoredCandidate(SimulationResult simulation, double score) {

        public SimulationResult getSimulation() {
            return this.simulation;
        }

        public double getScore() {
            return this.score;
        }
    }

    public record ScheduledCandidate(Candidate candidate, long startTick) {

        public long getStartTick() {
            return this.startTick;
        }

        public WalkPathExecutor.Controls inputAtAbsoluteTick(long tick) {
            int offset = (int) (tick - this.startTick);
            return offset >= 10 ? new WalkPathExecutor.Controls(this.candidate.isSneak()) : this.candidate.inputAtTick(offset);
        }
    }

    public record RejectionReasonGrouping(Iterable<SimulationResult> simulations) implements Grouping {

        @Override
        public Iterator sourceIterator() {
            return this.simulations.iterator();
        }

        @Override
        public Object keyOf(Object element) {
            return ((SimulationResult) element).getRejectionReason();
        }
    }

    public static final class SearchSession {

        public final MeleeMovementPlanner.PlanRequest request;
        public final PlayerPhysicsSimulator startPose;
        public final List<WalkPathExecutor.Controls> committedInputs;
        public final long startTick;
        public final List<Vec3> predictedTargetPositions;
        public final boolean needsBrake;
        public final boolean holdSneak;
        public final MeleeMovementPlanner.StepDirection stepBias;
        public final long commitTick;
        public final double referenceGroundY;
        public final double maxAllowedDrop;
        public final boolean avoidHazards;
        public final boolean startedInFluid;
        public final double targetRadiusOffset;
        public final double initialSurfaceDistance;
        public final TargetAxisFrame targetAxis;
        public final ArrayDeque<Candidate> pendingCandidates;
        public final ArrayList<ScoredCandidate> scoredCandidates;
        public final ArrayList<SimulationResult> rejectedSimulations;
        public final Lazy sortedCandidatesLazy;
        public int certificationIndex;
        public ScoredCandidate certifiedCandidate;
        public int simulatedTickCount;
        public long elapsedNanos;
        public boolean fallbackQueued;

        public SearchSession(
            MeleeMovementPlanner.PlanRequest request,
            PlayerPhysicsSimulator startPose,
            List<WalkPathExecutor.Controls> committedInputs,
            long startTick,
            List<Vec3> predictedTargetPositions,
            boolean needsBrake,
            boolean holdSneak,
            MeleeMovementPlanner.StepDirection stepBias
        ) {
            this.request = request;
            this.startPose = startPose;
            this.committedInputs = committedInputs;
            this.startTick = startTick;
            this.predictedTargetPositions = predictedTargetPositions;
            this.needsBrake = needsBrake;
            this.holdSneak = holdSneak;
            this.stepBias = stepBias;
            this.commitTick = startTick + 2L;
            this.referenceGroundY = computeReferenceGroundY(startPose);
            Vec3 initialTarget = predictedTargetPositions.get(0);
            this.maxAllowedDrop = initialTarget.y < this.referenceGroundY - 1.0 ? 3.0 : 1.5;
            this.avoidHazards = !JumpTrajectorySimulator.INSTANCE.isWorldLevel(
                MinecraftAccessor.getLevel(),
                startPose.getBoundingBox()
            );
            this.startedInFluid = startPose.isStatePrimary();
            this.targetRadiusOffset = Math.max(0.0, (double) request.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
            this.initialSurfaceDistance = WorldUtils.horizontalDistance(startPose.getPosition(), initialTarget) - this.targetRadiusOffset;
            this.targetAxis = new TargetAxisFrame(startPose.getPosition(), initialTarget);
            this.pendingCandidates = new ArrayDeque<>();
            this.scoredCandidates = new ArrayList<>();
            this.rejectedSimulations = new ArrayList<>();
            this.sortedCandidatesLazy = LazyKt.lazy(() -> CollectionsKt.sortedWith(this.scoredCandidates, SCORE_ASCENDING));
        }

        private static double computeReferenceGroundY(PlayerPhysicsSimulator startPose) {
            if (startPose.isEnabled()) {
                return startPose.getDistanceAlternate();
            }
            Vec3 groundPos = startPose.getPositionAlt();
            return groundPos != null ? groundPos.y : startPose.getDistanceAlternate();
        }

        public final MeleeMovementPlanner.PlanRequest getRequest() {
            return this.request;
        }

        public final PlayerPhysicsSimulator getStartPose() {
            return this.startPose;
        }

        public final List<WalkPathExecutor.Controls> getCommittedInputs() {
            return this.committedInputs;
        }

        public final long getStartTick() {
            return this.startTick;
        }

        public final List<Vec3> getPredictedTargetPositions() {
            return this.predictedTargetPositions;
        }

        public final boolean isNeedsBrake() {
            return this.needsBrake;
        }

        public final boolean isHoldSneak() {
            return this.holdSneak;
        }

        public final MeleeMovementPlanner.StepDirection getStepBias() {
            return this.stepBias;
        }

        public final long getCommitTick() {
            return this.commitTick;
        }

        public final double getReferenceGroundY() {
            return this.referenceGroundY;
        }

        public final double getMaxAllowedDrop() {
            return this.maxAllowedDrop;
        }

        public final boolean isAvoidHazards() {
            return this.avoidHazards;
        }

        public final boolean isStartedInFluid() {
            return this.startedInFluid;
        }

        public final double getTargetRadiusOffset() {
            return this.targetRadiusOffset;
        }

        public final double getInitialSurfaceDistance() {
            return this.initialSurfaceDistance;
        }

        public final TargetAxisFrame getTargetAxis() {
            return this.targetAxis;
        }

        public final ArrayDeque<Candidate> getPendingCandidates() {
            return this.pendingCandidates;
        }

        public final ArrayList<ScoredCandidate> getScoredCandidates() {
            return this.scoredCandidates;
        }

        public final ArrayList<SimulationResult> getRejectedSimulations() {
            return this.rejectedSimulations;
        }

        @SuppressWarnings("unchecked")
        public final List<ScoredCandidate> getSortedCandidates() {
            return (List<ScoredCandidate>) this.sortedCandidatesLazy.getValue();
        }

        public final int getCertificationIndex() {
            return this.certificationIndex;
        }

        public final void setCertificationIndex(int certificationIndex) {
            this.certificationIndex = certificationIndex;
        }

        public final ScoredCandidate getCertifiedCandidate() {
            return this.certifiedCandidate;
        }

        public final void setCertifiedCandidate(ScoredCandidate certifiedCandidate) {
            this.certifiedCandidate = certifiedCandidate;
        }

        public final int getSimulatedTickCount() {
            return this.simulatedTickCount;
        }

        public final void setSimulatedTickCount(int simulatedTickCount) {
            this.simulatedTickCount = simulatedTickCount;
        }

        public final long getElapsedNanos() {
            return this.elapsedNanos;
        }

        public final void setElapsedNanos(long elapsedNanos) {
            this.elapsedNanos = elapsedNanos;
        }

        public final boolean isFallbackQueued() {
            return this.fallbackQueued;
        }

        public final void setFallbackQueued(boolean fallbackQueued) {
            this.fallbackQueued = fallbackQueued;
        }

        public final boolean passedThroughTarget(Vec3 currentPos, Vec3 targetPos) {
            return this.targetAxis.isPastTarget(currentPos, targetPos)
                && this.targetAxis.projectDelta(this.startPose.getPosition(), currentPos) > 0.3;
        }
    }
}
