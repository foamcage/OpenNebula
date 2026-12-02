package zip.nebula.client.util.pathfinding.physics;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class PathLookController {
    @JvmField
    public static final int COMPOSE_STABILITY = 8;

    public final List nodes;
    public final PredictiveRoute spline;
    public final Set ignoredIndices;
    public int currentNodeIndex;
    public PredictiveRoute.GroundProjection lastSplineProjection;
    public Double airborneReferenceY;
    public double smoothedLookAhead;
    public double minLookAhead;
    public double maxLookAhead;
    public double speedLookAheadFactor;
    public double eyeHeightBias;
    public double halfFovDegrees;
    public boolean airborne;
    public PredictiveRoute.GroundFocus airborneLandingTarget;
    public Double lastGroundY;
    public boolean surfaceSwimming;
    public Flight activeFlight;
    public Double lastGroundedArcLength;
    public Double smoothedPitch;
    public int groundedTicks;
    public double smoothedSpeed;
    public MovementInputDriver.Intent lastLookTarget;
    public int lockedYawNodeIndex;
    public float lockedYawDegrees;
    public Vec3 lastOverrideFocus;
    public Vec3 currentOverrideFocus;
    public long focusSequenceId;

    public PathLookController(List nodes, PredictiveRoute spline, Set ignoredIndices) {
        this.nodes = nodes;
        this.spline = spline;
        this.ignoredIndices = ignoredIndices;
        this.currentNodeIndex = -1;
        this.minLookAhead = 3.0;
        this.maxLookAhead = 25.0;
        this.speedLookAheadFactor = 10.0;
        this.eyeHeightBias = 1.27;
        this.halfFovDegrees = 35.0;
        this.lockedYawNodeIndex = -1;
    }

    public final Flight getActiveFlight() {
        return this.activeFlight;
    }

    public final void setActiveFlight(Flight flight) {
        Flight current = this.activeFlight;
        boolean allowUpdate = !this.airborne
                || current == null
                || (flight != null && !(flight.getTouchdown().y > current.getTouchdown().y + 1.0));
        this.activeFlight = allowUpdate ? flight : current;
    }

    public final PathLookController transferToPath(
            PredictiveRoute nextSpline,
            List nextNodes,
            PlayerPhysicsSimulator simulator,
            Set nextIgnoredIndices
    ) {
        PathLookController copy = new PathLookController(nextNodes, nextSpline, nextIgnoredIndices);
        boolean samePath = nextSpline == this.spline && nextNodes == this.nodes;
        if (samePath) {
            copy.currentNodeIndex = this.currentNodeIndex;
            copy.lastSplineProjection = this.lastSplineProjection;
            copy.airborneReferenceY = this.airborneReferenceY;
            copy.airborneLandingTarget = this.airborneLandingTarget;
            copy.lastGroundedArcLength = this.lastGroundedArcLength;
            copy.lockedYawNodeIndex = this.lockedYawNodeIndex;
            copy.lockedYawDegrees = this.lockedYawDegrees;
        } else if (this.isAirborneForTransfer(simulator)) {
            copy.airborneReferenceY = this.resolveTransferAirborneReferenceY(simulator);
        }

        copy.smoothedLookAhead = this.smoothedLookAhead;
        copy.minLookAhead = this.minLookAhead;
        copy.maxLookAhead = this.maxLookAhead;
        copy.speedLookAheadFactor = this.speedLookAheadFactor;
        copy.eyeHeightBias = this.eyeHeightBias;
        copy.airborne = this.airborne;
        copy.lastGroundY = this.lastGroundY;
        copy.surfaceSwimming = this.surfaceSwimming;
        copy.activeFlight = this.activeFlight;
        copy.smoothedPitch = this.smoothedPitch;
        copy.groundedTicks = this.groundedTicks;
        copy.smoothedSpeed = this.smoothedSpeed;
        copy.halfFovDegrees = this.halfFovDegrees;
        copy.lastLookTarget = this.lastLookTarget;
        copy.lastOverrideFocus = this.lastOverrideFocus;
        copy.focusSequenceId = this.focusSequenceId + (samePath ? 0L : 1L);
        return copy;
    }

    private boolean isAirborneForTransfer(PlayerPhysicsSimulator simulator) {
        if (simulator == null) {
            return this.airborne;
        }
        int projectionIndex = this.resolveFallbackProjectionIndex();
        return !simulator.isEnabled()
                && !simulator.isStatePrimary()
                && !this.spline.requiresWaterAscent(simulator, projectionIndex);
    }

    private Double resolveTransferAirborneReferenceY(PlayerPhysicsSimulator simulator) {
        if (simulator != null) {
            int projectionIndex = this.resolveFallbackProjectionIndex();
            return this.spline.projectOntoGroundRoute(
                    simulator.getPosition(),
                    projectionIndex,
                    this.lastSplineProjection,
                    this.airborneReferenceY
            ).getPoint().y;
        }
        if (this.lastSplineProjection != null && this.lastSplineProjection.getPoint() != null) {
            return this.lastSplineProjection.getPoint().y;
        }
        return this.airborneReferenceY;
    }

    private int resolveFallbackProjectionIndex() {
        return this.lastSplineProjection != null
                ? this.lastSplineProjection.getIndex()
                : RangesKt.coerceAtLeast(this.currentNodeIndex, 0);
    }

    public static PathLookController copyWithDefaults(
            PathLookController controller,
            PredictiveRoute spline,
            List nodes,
            PlayerPhysicsSimulator simulator,
            Set ignoredIndices,
            int mask,
            Object marker
    ) {
        PredictiveRoute resolvedSpline = (mask & 1) != 0 ? controller.spline : spline;
        List resolvedNodes = (mask & 2) != 0 ? controller.nodes : nodes;
        PlayerPhysicsSimulator resolvedSimulator = (mask & 4) != 0 ? null : simulator;
        Set resolvedIgnored = (mask & 8) != 0 ? controller.ignoredIndices : ignoredIndices;
        return controller.transferToPath(resolvedSpline, resolvedNodes, resolvedSimulator, resolvedIgnored);
    }

    public final boolean matchesState(PathLookController other) {
        return this.spline == other.spline
                && this.nodes == other.nodes
                && this.currentNodeIndex == other.currentNodeIndex
                && Objects.equals(this.lastSplineProjection, other.lastSplineProjection)
                && Intrinsics.areEqual(this.airborneReferenceY, other.airborneReferenceY)
                && this.smoothedLookAhead == other.smoothedLookAhead
                && this.minLookAhead == other.minLookAhead
                && this.maxLookAhead == other.maxLookAhead
                && this.speedLookAheadFactor == other.speedLookAheadFactor
                && this.eyeHeightBias == other.eyeHeightBias
                && this.halfFovDegrees == other.halfFovDegrees
                && this.airborne == other.airborne
                && Objects.equals(this.airborneLandingTarget, other.airborneLandingTarget)
                && Intrinsics.areEqual(this.lastGroundY, other.lastGroundY)
                && this.surfaceSwimming == other.surfaceSwimming
                && Objects.equals(this.activeFlight, other.activeFlight)
                && Intrinsics.areEqual(this.lastGroundedArcLength, other.lastGroundedArcLength)
                && Intrinsics.areEqual(this.smoothedPitch, other.smoothedPitch)
                && this.groundedTicks == other.groundedTicks
                && this.smoothedSpeed == other.smoothedSpeed
                && Objects.equals(this.lastLookTarget, other.lastLookTarget)
                && Objects.equals(this.lastOverrideFocus, other.lastOverrideFocus)
                && this.focusSequenceId == other.focusSequenceId
                && Objects.equals(this.ignoredIndices, other.ignoredIndices)
                && this.lockedYawNodeIndex == other.lockedYawNodeIndex
                && this.lockedYawDegrees == other.lockedYawDegrees;
    }

    public final void reset() {
        this.currentNodeIndex = -1;
        this.lastSplineProjection = null;
        this.airborneReferenceY = null;
        this.smoothedLookAhead = 0.0;
        this.airborneLandingTarget = null;
        this.airborne = false;
        this.lastGroundY = null;
        this.surfaceSwimming = false;
        this.activeFlight = null;
        this.lastGroundedArcLength = null;
        this.smoothedPitch = null;
        this.lockedYawNodeIndex = -1;
        this.groundedTicks = 0;
        this.smoothedSpeed = 0.0;
        this.lastLookTarget = null;
        this.lastOverrideFocus = null;
    }

    private void updateSmoothedLookAhead() {
        double targetLookAhead = RangesKt.coerceIn(
                this.minLookAhead + this.smoothedSpeed * 0.546 * this.speedLookAheadFactor,
                this.minLookAhead,
                this.maxLookAhead
        );
        if (this.smoothedLookAhead <= 0.0) {
            this.smoothedLookAhead = targetLookAhead;
            return;
        }
        this.smoothedLookAhead += RangesKt.coerceIn(targetLookAhead - this.smoothedLookAhead, -0.5, 0.5);
    }

    private void updateMotionState(PlayerPhysicsSimulator simulator, int nodeIndex) {
        this.surfaceSwimming = simulator.getActiveEnabledComponent()
                && !simulator.isPendingEnabled()
                && (!simulator.isInternalEnabled() || !simulator.isStateInternal())
                && (this.surfaceSwimming || simulator.isEnabled() || this.airborne);
        this.groundedTicks = simulator.isEnabled() ? RangesKt.coerceAtMost(this.groundedTicks + 1, 2) : 0;

        double moveSpeed = PredictiveRoute.COMPANION.estimateMoveSpeed(simulator);
        boolean preserveMomentumSpeed = (!simulator.isEnabled() || this.groundedTicks < 2)
                && !simulator.isStatePrimary()
                && !this.spline.requiresWaterAscent(simulator, nodeIndex);
        this.smoothedSpeed = preserveMomentumSpeed
                ? Math.max(moveSpeed, this.smoothedSpeed)
                : Math.max(moveSpeed, this.smoothedSpeed * 0.85);
        this.updateSmoothedLookAhead();

        boolean groundedOrBuoyant = simulator.isEnabled()
                || this.spline.requiresWaterAscent(simulator, nodeIndex)
                || (simulator.isStatePrimary() && simulator.getSecondaryPosition().y > -0.3);
        if (groundedOrBuoyant) {
            if (this.airborne) {
                this.activeFlight = null;
            }
            this.airborne = false;
            this.airborneLandingTarget = null;
            this.lastGroundY = simulator.getDistanceAlternate();
        } else if (!this.airborne) {
            this.airborne = true;
            if (this.lastGroundY == null) {
                this.lastGroundY = simulator.getDistanceAlternate();
            }
            this.activeFlight = this.activeFlight != null
                    ? Flight.copyWithDefaults(this.activeFlight, null, null, 0.0, 6, null)
                    : null;
        }

        if (simulator.isStatePrimary() && !this.surfaceSwimming) {
            this.lastSplineProjection = null;
        }
    }

    public final void lockYawForNode(int nodeIndex, float yawDegrees) {
        this.lockedYawNodeIndex = nodeIndex;
        this.lockedYawDegrees = yawDegrees;
    }

    public final Float getLockedYawForNode(int nodeIndex) {
        return this.lockedYawNodeIndex == nodeIndex ? this.lockedYawDegrees : null;
    }

    public final void configureForNode(
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            PathfindingEngine.Settings settings
    ) {
        if (simulator.isStatePrimary() && !this.surfaceSwimming) {
            this.currentNodeIndex = -1;
            return;
        }
        this.currentNodeIndex = nodeIndex;
        PathRotationSettings rotationSettings = settings.getWalk().getRotationSettings();
        if (rotationSettings == null) {
            rotationSettings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null);
        }
        this.minLookAhead = RangesKt.coerceAtLeast(rotationSettings.getMinLookAhead(), 2.0);
        this.maxLookAhead = RangesKt.coerceAtLeast(rotationSettings.getMaxLookAhead(), this.minLookAhead);
        this.speedLookAheadFactor = rotationSettings.getLookAheadSpeedScale();
        this.eyeHeightBias = RangesKt.coerceIn(rotationSettings.getHeightOffset() - 0.35, 0.7, 1.8);
        this.halfFovDegrees = (double) MinecraftAccessor.getInstance().gameRenderer.mainCamera().getFov() / 2.0;
    }

    public final MovementInputDriver.Intent computeLookTarget(
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            Vec3 focusOverride,
            boolean forceDivePitch,
            Float pitchOverride,
            Vec3 swimTargetOverride,
            boolean directSwim
    ) {
        MovementInputDriver.Intent rawTarget = this.computeRawLookTarget(
                simulator,
                nodeIndex,
                focusOverride,
                swimTargetOverride,
                directSwim,
                forceDivePitch
        );
        Vec3 activeOverride = this.currentOverrideFocus;
        MovementInputDriver.Intent adjusted = (activeOverride == null
                && simulator.getActiveEnabledComponent()
                && !forceDivePitch
                && pitchOverride != null)
                ? MovementInputDriver.Intent.copyWithDefaults(
                        rawTarget, 0.0F, pitchOverride, 0.0F, 0.0F, 0.0F, null, 0.0F, 0L, false, 509, null
                )
                : rawTarget;

        MovementInputDriver.Intent previousTarget = this.lastLookTarget;
        if (activeOverride == null && previousTarget != null && forceDivePitch && simulator.getActiveEnabledComponent()) {
            adjusted = this.applyDivePitchOverride(simulator, nodeIndex, adjusted, previousTarget);
        }

        if (this.shouldIncrementFocusSequence(previousTarget, adjusted, activeOverride)) {
            this.focusSequenceId++;
        }
        this.lastOverrideFocus = activeOverride;

        MovementInputDriver.Intent finalIntent = MovementInputDriver.Intent.copyWithDefaults(
                adjusted,
                0.0F,
                0.0F,
                0.0F,
                0.0F,
                0.0F,
                null,
                0.0F,
                this.focusSequenceId,
                activeOverride == null,
                127,
                null
        );
        this.lastLookTarget = finalIntent;
        return finalIntent;
    }

    private MovementInputDriver.Intent applyDivePitchOverride(
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            MovementInputDriver.Intent baseIntent,
            MovementInputDriver.Intent previousTarget
    ) {
        Vec3 waypoint = this.spline.waypointAt(nodeIndex);
        double verticalDelta = waypoint.y - simulator.getDistanceAlternate();
        double horizDist = Math.max(4.0, waypoint.subtract(simulator.getPosition()).horizontalDistance());
        float divePitch = (float) Math.toDegrees(-Math.atan2(verticalDelta, horizDist));
        return MovementInputDriver.Intent.copyWithDefaults(
                baseIntent, previousTarget.getYaw(), divePitch, 8.0F, 5.0F, 1.0F, null, 12.0F, 0L, false, 416, null
        );
    }

    private boolean shouldIncrementFocusSequence(
            MovementInputDriver.Intent previousTarget,
            MovementInputDriver.Intent nextTarget,
            Vec3 activeOverride
    ) {
        if (previousTarget == null) {
            return true;
        }
        boolean airborneTransition = previousTarget.getContext() != MovementInputDriver.Mode.SWIM
                && nextTarget.getContext() != MovementInputDriver.Mode.SWIM
                && activeOverride == null
                && ((previousTarget.getContext() == MovementInputDriver.Mode.AIRBORNE)
                != (nextTarget.getContext() == MovementInputDriver.Mode.AIRBORNE));
        Vec3 prevOverride = this.lastOverrideFocus;
        boolean overrideChanged = ((activeOverride == null) != (prevOverride == null))
                || (activeOverride != null && prevOverride != null && activeOverride.distanceToSqr(prevOverride) > 1.0);
        return airborneTransition
                || overrideChanged
                || Math.abs(Mth.wrapDegrees(nextTarget.getYaw() - previousTarget.getYaw())) > 35.0F
                || Math.abs(nextTarget.getPitch() - previousTarget.getPitch()) > 20.0F;
    }

    private MovementInputDriver.Intent computeRawLookTarget(
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            Vec3 focusOverride,
            Vec3 swimTargetOverride,
            boolean directSwim,
            boolean forceDivePitch
    ) {
        this.updateMotionState(simulator, nodeIndex);
        boolean verticalAscent = !simulator.isStatePrimary()
                && (this.spline.requiresWaterAscent(simulator, nodeIndex)
                || ((KeyNode) this.nodes.get(nodeIndex)).isClimbable());
        PredictiveRoute.GroundProjection groundProjection = this.updateGroundProjection(simulator, nodeIndex, verticalAscent);
        this.currentOverrideFocus = null;

        boolean useGroundOrAirControl = !simulator.isStatePrimary()
                || groundProjection != null
                || (focusOverride != null && (forceDivePitch || !simulator.getActiveEnabledComponent()));
        if (!useGroundOrAirControl) {
            return PathLookMathHelper.computeSwimLookTarget(
                    this,
                    simulator,
                    nodeIndex,
                    swimTargetOverride,
                    directSwim
            );
        }
        return PathLookMathHelper.computeGroundOrAirLookTarget(
                this,
                simulator,
                nodeIndex,
                focusOverride,
                verticalAscent,
                groundProjection
        );
    }

    private PredictiveRoute.GroundProjection updateGroundProjection(
            PlayerPhysicsSimulator simulator,
            int nodeIndex,
            boolean verticalAscent
    ) {
        PredictiveRoute.GroundProjection projection = null;
        if ((!simulator.isStatePrimary() || this.surfaceSwimming) && !verticalAscent) {
            projection = this.spline.projectOntoGroundRoute(
                    simulator.getPosition(),
                    nodeIndex,
                    this.lastSplineProjection,
                    this.airborneReferenceY
            );
            this.lastSplineProjection = projection;
        }
        if (!this.airborne && projection != null) {
            this.lastGroundedArcLength = projection.getDistance();
        }
        if (this.airborne && projection != null) {
            if (this.airborneLandingTarget == null) {
                this.airborneLandingTarget = this.spline.computeGroundFocus(projection, 6.0, this.airborneReferenceY);
            }
            if (projection.getDistance() > this.airborneLandingTarget.getDistance()) {
                this.airborneLandingTarget = new PredictiveRoute.GroundFocus(projection.getDistance(), projection.getPoint());
            }
        }
        return projection;
    }

    public static Float resolveClimbFacingYawDefault(
            PathLookController controller,
            PlayerPhysicsSimulator simulator,
            Vec3 position,
            int mask,
            Object marker
    ) {
        Vec3 resolvedPos = (mask & 2) != 0 ? simulator.getPosition() : position;
        return PathLookMathHelper.resolveClimbFacingYaw(controller, simulator, resolvedPos);
    }

    public static final Unit accumulateMaxPitchDelta(
            double referenceGroundY,
            double baselineAngle,
            DoubleRef maxPitchDelta,
            double sampleDist,
            Vec3 samplePoint,
            double sampleWeight
    ) {
        double heightDelta = 1.62 - 0.25 * (samplePoint.y - referenceGroundY);
        double clampedDist = RangesKt.coerceIn(sampleDist, 4.8, 20.0);
        double weightedDelta = sampleWeight * (Math.toDegrees(Math.atan2(heightDelta, clampedDist)) - baselineAngle);
        if (Math.abs(weightedDelta) > Math.abs(maxPitchDelta.element)) {
            maxPitchDelta.element = weightedDelta;
        }
        return Unit.INSTANCE;
    }

    public static final class Flight {
        public final Vec3 takeoff;
        public final Vec3 touchdown;
        public final double liftoff;

        public Flight(Vec3 takeoff, Vec3 touchdown, double liftoff) {
            this.takeoff = takeoff;
            this.touchdown = touchdown;
            this.liftoff = liftoff;
        }

        public final Vec3 getTakeoff() {
            return this.takeoff;
        }

        public final Vec3 getTouchdown() {
            return this.touchdown;
        }

        public final Flight copy(Vec3 takeoff, Vec3 touchdown, double liftoff) {
            return new Flight(takeoff, touchdown, liftoff);
        }

        public static Flight copyWithDefaults(
                Flight flight,
                Vec3 takeoff,
                Vec3 touchdown,
                double liftoff,
                int mask,
                Object marker
        ) {
            Vec3 resolvedTakeoff = (mask & 1) != 0 ? flight.takeoff : takeoff;
            Vec3 resolvedTouchdown = (mask & 2) != 0 ? flight.touchdown : touchdown;
            double resolvedLiftoff = (mask & 4) != 0 ? flight.liftoff : liftoff;
            return flight.copy(resolvedTakeoff, resolvedTouchdown, resolvedLiftoff);
        }

        @Override
        public String toString() {
            return "Flight(takeoff=" + this.takeoff + ", touchdown=" + this.touchdown + ", liftoff=" + this.liftoff + ")";
        }

        @Override
        public int hashCode() {
            int hash = this.takeoff == null ? 0 : this.takeoff.hashCode();
            hash = hash * 31 + this.touchdown.hashCode();
            return hash * 31 + Double.hashCode(this.liftoff);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Flight that)) {
                return false;
            }
            return Objects.equals(this.takeoff, that.takeoff)
                    && Objects.equals(this.touchdown, that.touchdown)
                    && Double.compare(this.liftoff, that.liftoff) == 0;
        }
    }

    public static final class PitchView {
        public final double pitch;
        public final boolean attending;

        public PitchView(double pitch, boolean attending) {
            this.pitch = pitch;
            this.attending = attending;
        }

        public final double getPitch() {
            return this.pitch;
        }

        public final boolean isAttending() {
            return this.attending;
        }

        @Override
        public String toString() {
            return "View(pitch=" + this.pitch + ", attending=" + this.attending + ")";
        }

        @Override
        public int hashCode() {
            return Double.hashCode(this.pitch) * 31 + Boolean.hashCode(this.attending);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PitchView that)) {
                return false;
            }
            return Double.compare(this.pitch, that.pitch) == 0 && this.attending == that.attending;
        }
    }
}
