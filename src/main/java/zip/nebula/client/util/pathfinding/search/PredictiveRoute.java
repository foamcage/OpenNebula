package zip.nebula.client.util.pathfinding.search;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

public final class PredictiveRoute {
    public static final PredictiveRoute.Companion COMPANION = new PredictiveRoute.Companion(null);

    public final List nodes;
    public final Vec3 origin;
    public final List waypoints;
    public final int anchorIndex;
    public final Vec3 anchorPosition;
    public final double[] segmentFloorYs;
    public final Double anchorFloorY;
    public final double[] remainingDistances;
    public final boolean startsOnFirstNode;
    public final Lazy cumulativeDistancesLazy;
    public final ConcurrentHashMap evaluatedTurns;

    public PredictiveRoute(
        List nodes,
        Vec3 origin,
        List waypoints,
        int anchorIndex,
        Vec3 anchorPosition,
        double[] segmentFloorYs,
        Double anchorFloorY,
        double[] remainingDistances,
        boolean startsOnFirstNode
    ) {
        this.nodes = nodes;
        this.origin = origin;
        this.waypoints = waypoints;
        this.anchorIndex = anchorIndex;
        this.anchorPosition = anchorPosition;
        this.segmentFloorYs = segmentFloorYs;
        this.anchorFloorY = anchorFloorY;
        this.remainingDistances = remainingDistances;
        this.startsOnFirstNode = startsOnFirstNode;
        this.cumulativeDistancesLazy = LazyKt.lazy((Function0) () -> PredictiveRoute.buildCumulativeDistances(this));
        this.evaluatedTurns = new ConcurrentHashMap();
        if (this.nodes.isEmpty()) {
            throw new IllegalArgumentException("A predictive route needs at least one node");
        }
    }

    public PredictiveRoute(
        List nodes, Vec3 origin, List waypoints, int anchorIndex, Vec3 anchorPosition,
        double[] segmentFloorYs, Double anchorFloorY, double[] remainingDistances,
        boolean startsOnFirstNode, int mask, DefaultConstructorMarker defaultMarker
    ) {
        this(
            nodes, origin, waypoints, anchorIndex, anchorPosition, segmentFloorYs,
            PredictiveRouteGeometry.resolveDefaultAnchorFloorY(anchorFloorY, mask),
            PredictiveRouteGeometry.resolveDefaultRemainingDistances(waypoints, remainingDistances, mask),
            (mask & 256) == 0 && startsOnFirstNode
        );
    }

    public PredictiveRoute(List nodes, Vec3 origin, Vec3 goalPosition, List pathNodes) {
        this(
            nodes, origin, PredictiveRouteGeometry.buildWaypoints(nodes, goalPosition), -1, origin,
            PredictiveRoute.Companion.computeSegmentFloorYsBridge(COMPANION, nodes, pathNodes, origin),
            null, null, PredictiveRouteGeometry.startsOnFirstPathNode(nodes, pathNodes), 192, null
        );
    }

    double[] getCumulativeDistances() {
        return (double[]) this.cumulativeDistancesLazy.getValue();
    }

    public final Vec3 waypointAt(int idx) {
        return (Vec3) this.waypoints.get(RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints)));
    }

    public final Vec3 projectPointAlongSegment(Vec3 pos, int idx, double speed) {
        return PredictiveRouteSteering.projectPointAlongSegment(this, pos, idx, speed);
    }

    public final int getEvaluatedTurnCount() {
        return this.evaluatedTurns.size();
    }

    public final void evaluateTurnCorner(int idx, Function2 cornerValidator) {
        PredictiveRouteGeometry.evaluateTurnCorner(this, idx, cornerValidator);
    }

    public final Vec3 findUpcomingStepTarget(Vec3 pos, int idx, double speed) {
        return PredictiveRouteSteering.findUpcomingStepTarget(this, pos, idx, speed);
    }

    public final PredictiveRoute splicePrefixWith(List newNodes, Vec3 goalPos, List pathNodes, int idx) {
        return PredictiveRouteGeometry.splicePrefixWith(this, newNodes, goalPos, pathNodes, idx);
    }

    public final PredictiveRoute withAnchor(Vec3 anchorPos, int idx, Double floorY) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
        return new PredictiveRoute(
            this.nodes, this.origin, this.waypoints, clampedIdx, anchorPos,
            this.segmentFloorYs, floorY, this.remainingDistances, this.startsOnFirstNode
        );
    }

    public static PredictiveRoute withAnchorDefault(
        PredictiveRoute route, Vec3 anchorPos, int idx, Double floorY, int mask, Object marker
    ) {
        return route.withAnchor(anchorPos, idx, (mask & 4) != 0 ? null : floorY);
    }

    public final int findWalkableRunEnd(int idx, Vec3 originVec, double maxRadius, Function1 stopPredicate) {
        return PredictiveRouteGeometry.findWalkableRunEnd(this, idx, originVec, maxRadius, stopPredicate);
    }

    public final int findSprintChainEnd(
        int idx, boolean enabled, boolean includeFinalDryNode, int maxIndex, Function2 validator
    ) {
        return PredictiveRouteGeometry.findSprintChainEnd(this, idx, enabled, includeFinalDryNode, maxIndex, validator);
    }

    public final double segmentFloorY(int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
        double endpointFloor = Math.min(this.segmentStartAt(clampedIdx).y, this.waypointAt(clampedIdx).y);
        double segmentFloor;
        if (clampedIdx == this.anchorIndex) {
            segmentFloor = this.anchorFloorY != null ? this.anchorFloorY.doubleValue() : endpointFloor;
        } else {
            segmentFloor = this.segmentFloorYs[clampedIdx];
        }
        return Math.min(endpointFloor, segmentFloor);
    }

    public final double heightAboveSegmentFloor(Vec3 pos, int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
        double floor = this.segmentFloorY(clampedIdx);
        return clampedIdx < CollectionsKt.getLastIndex(this.waypoints) && this.isBeyondSegmentEnd(pos, clampedIdx)
            ? Math.min(floor, this.segmentFloorY(clampedIdx + 1))
            : floor;
    }

    public final boolean isBeyondSegmentEnd(Vec3 pos, int idx) {
        return PredictiveRouteGeometry.isBeyondSegmentEnd(this, pos, idx);
    }

    public final PredictiveRoute.GroundProjection projectOntoGroundRoute(
        Vec3 pos, int idx, PredictiveRoute.GroundProjection previousProjection, Double floorOverride
    ) {
        return PredictiveRouteGeometry.projectOntoGroundRoute(this, pos, idx, previousProjection, floorOverride);
    }

    public final Vec3 sampleLookaheadPoint(
        int idx, boolean ignoreCornersAndHeight, double maxDistance, Function1 pointFilter
    ) {
        return PredictiveRouteSteering.sampleLookaheadPoint(this, idx, ignoreCornersAndHeight, maxDistance, pointFilter);
    }

    public static Vec3 sampleLookaheadPointDefault(
        PredictiveRoute route, int idx, boolean ignoreCornersAndHeight, double maxDistance,
        Function1 pointFilter, int mask, Object marker
    ) {
        boolean resolvedFlag = (mask & 2) == 0 && ignoreCornersAndHeight;
        double resolvedMaxDist = (mask & 4) != 0 ? Double.POSITIVE_INFINITY : maxDistance;
        Function1 resolvedFilter = (mask & 8) != 0 ? vec -> PredictiveRoute.acceptAllPoints((Vec3) vec) : pointFilter;
        return route.sampleLookaheadPoint(idx, resolvedFlag, resolvedMaxDist, resolvedFilter);
    }

    public final Vec3 horizontalSegmentDirection(int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
        Vec3 horiz = PredictiveRoute.Companion.flattenHorizontalBridge(
            COMPANION,
            ((Vec3) this.waypoints.get(clampedIdx)).subtract(this.segmentStartAt(clampedIdx))
        );
        return horiz.lengthSqr() < 1.0E-12 ? null : horiz;
    }

    public final double lateralDeviationAt(Vec3 pos, int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
        Vec3 dir = this.horizontalSegmentDirection(clampedIdx);
        if (dir == null) {
            return 0.0;
        }
        Vec3 toWaypoint = PredictiveRoute.Companion.flattenHorizontalBridge(
            COMPANION,
            ((Vec3) this.waypoints.get(clampedIdx)).subtract(pos)
        );
        return toWaypoint.dot(dir) / dir.length();
    }

    public final boolean isWithinRouteCorridor(Vec3 pos, int startIdx, int endIdx, boolean allowClimbable) {
        return PredictiveRouteGeometry.isWithinRouteCorridor(this, pos, startIdx, endIdx, allowClimbable);
    }

    public final Vec3 pointAtDistance(double distance, Double floorOverride) {
        return PredictiveRouteTasks.pointAtDistance(this, distance, floorOverride);
    }

    public static Vec3 pointAtDistanceDefault(
        PredictiveRoute route, double distance, Double floorOverride, int mask, Object marker
    ) {
        return route.pointAtDistance(distance, (mask & 2) != 0 ? null : floorOverride);
    }

    Vec3 segmentStartWithFloorOverride(int idx, Double floorOverride) {
        Vec3 start = this.segmentStartAt(idx);
        return floorOverride != null && idx == RangesKt.coerceAtLeast(this.anchorIndex, 0)
            ? new Vec3(start.x, floorOverride.doubleValue(), start.z)
            : start;
    }

    int findSegmentIndexForDistance(double targetDistance) {
        return PredictiveRouteGeometry.findSegmentIndexForDistance(this, targetDistance);
    }

    public final Vec3 computeGroundSteeringTarget(
        Vec3 pos, PredictiveRoute.GroundProjection projection, double lookaheadDist, Float currentYawDegrees
    ) {
        return PredictiveRouteSteering.computeGroundSteeringTarget(this, pos, projection, lookaheadDist, currentYawDegrees);
    }

    public final PredictiveRoute.GroundFocus computeGroundFocus(
        PredictiveRoute.GroundProjection projection, double lookaheadDist, Double floorOverride
    ) {
        return PredictiveRouteSteering.computeGroundFocus(this, projection, lookaheadDist, floorOverride);
    }

    boolean isSteepVerticalDelta(Vec3 from, Vec3 to) {
        double vertical = Math.abs(to.y - from.y);
        return vertical > 1.25
            && vertical > PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, to.subtract(from)).length();
    }

    public final double measureCurvatureAhead(
        PredictiveRoute.GroundProjection projection, double lookaheadDist, Double floorOverride
    ) {
        return PredictiveRouteGeometry.measureCurvatureAhead(this, projection, lookaheadDist, floorOverride);
    }

    public final void forEachSampledSegment(
        PredictiveRoute.GroundProjection projection, double minDistance, double lookaheadSpan,
        Set highlightedIndices, Double floorOverride, Function3 consumer
    ) {
        PredictiveRouteGeometry.forEachSampledSegment(
            this, projection, minDistance, lookaheadSpan, highlightedIndices, floorOverride, consumer
        );
    }

    double smoothStep(double rawValue) {
        double clamped = RangesKt.coerceIn(rawValue, 0.0, 1.0);
        return clamped * clamped * (3.0 - 2.0 * clamped);
    }

    public final Integer findBestRecoveryNode(Vec3 pos, int idx, Function2 validator) {
        return PredictiveRouteTasks.findBestRecoveryNode(this, pos, idx, validator);
    }

    public final boolean requiresWaterAscent(PlayerPhysicsSimulator simulator, int idx) {
        return PredictiveRouteSteering.requiresWaterAscent(this, simulator, idx);
    }

    public final boolean isWaterClimbTransition(int idx) {
        if (idx < 0 || idx >= CollectionsKt.getLastIndex(this.waypoints)) {
            return false;
        }
        return ((KeyNode) this.nodes.get(idx)).isClimbable()
            && ((KeyNode) this.nodes.get(idx + 1)).isClimbable()
            && ((Vec3) this.waypoints.get(idx + 1)).y > ((Vec3) this.waypoints.get(idx)).y + 0.1;
    }

    public final boolean isWaterVerticalTransition(int idx) {
        if (idx < 0 || idx >= CollectionsKt.getLastIndex(this.waypoints)) {
            return false;
        }
        return ((KeyNode) this.nodes.get(idx)).isClimbable()
            && ((KeyNode) this.nodes.get(idx + 1)).isClimbable()
            && Math.abs(((Vec3) this.waypoints.get(idx + 1)).y - ((Vec3) this.waypoints.get(idx)).y) > 0.1;
    }

    public final boolean areNodesUniformlyWalkable(int startIdx, int span) {
        return PredictiveRouteGeometry.areNodesUniformlyWalkable(this, startIdx, span);
    }

    public final Integer findIndexWithinRemainingDistance(Vec3 pos, int idx, double maxDelta) {
        return PredictiveRouteSteering.findIndexWithinRemainingDistance(this, pos, idx, maxDelta);
    }

    public final boolean isStepUpTransition(int idx) {
        return PredictiveRouteGeometry.isStepUpTransition(this, idx);
    }

    boolean hasUpcomingAscent(int idx) {
        Vec3 segStart = this.segmentStartAt(idx);
        Vec3 segEnd = (Vec3) this.waypoints.get(idx);
        return this.isStepUpTransition(idx + 1)
            || (segEnd.y > segStart.y && this.isSteepVerticalDelta(segStart, segEnd));
    }

    public final boolean isDryLedgeStep(int idx) {
        return PredictiveRouteGeometry.isDryLedgeStep(this, idx);
    }

    public final Vec3 computeLedgeApproachPoint(Vec3 pos, int idx) {
        return PredictiveRouteSteering.computeLedgeApproachPoint(this, pos, idx);
    }

    public final boolean hasPassedFinalWaypoint(Vec3 pos) {
        Vec3 finalWaypoint = (Vec3) CollectionsKt.last(this.waypoints);
        Vec3 finalStart = this.segmentStartAt(CollectionsKt.getLastIndex(this.waypoints));
        return pos.subtract(finalWaypoint).dot(finalWaypoint.subtract(finalStart)) > 0.0;
    }

    public final double remainingDistanceFrom(Vec3 pos, int idx) {
        return PredictiveRouteSteering.remainingDistanceFrom(this, pos, idx);
    }

    public final int advanceNodeIndex(PlayerPhysicsSimulator simulator, int idx, double tolerance) {
        boolean waterAscent = this.requiresWaterAscent(simulator, idx);
        return this.advanceNodeIndexCore(
            simulator.getPosition(), idx, tolerance,
            simulator.isEnabled() || waterAscent, simulator.isStatePrimary(), simulator.getPrimaryPosition(),
            simulator.isEnabled() && !waterAscent && !simulator.isStatePrimary(), (double) simulator.getFactorPrimary()
        );
    }

    int advanceNodeIndexCore(
        Vec3 pos, int idx, double tolerance, boolean flag, boolean flag2, Vec3 prevPos, boolean flag3, double factorPrimary
    ) {
        return PredictiveRouteTasks.advanceNodeIndexCore(this, pos, idx, tolerance, flag, flag2, prevPos, flag3, factorPrimary);
    }

    boolean isWithinSegmentTolerance(Vec3 pos, int idx, double tolerance) {
        return PredictiveRouteGeometry.isWithinSegmentTolerance(this, pos, idx, tolerance);
    }

    boolean isAlignedWithDirection(Vec3 offset, Vec3 unitCurrentSeg, Vec3 nextSeg) {
        return PredictiveRouteGeometry.isAlignedWithDirection(offset, unitCurrentSeg, nextSeg);
    }

    boolean shouldSkipNode(
        Vec3 prevPos, Vec3 currPos, int idx, double horizRadius,
        double maxAbove, boolean threeDimensional, boolean strictFloorTolerance, double maxBelow
    ) {
        return PredictiveRouteGeometry.shouldSkipNode(
            this, prevPos, currPos, idx, horizRadius, maxAbove, threeDimensional, strictFloorTolerance, maxBelow
        );
    }

    public final double horizontalDistanceToNode(Vec3 pos, int idx) {
        return PredictiveRouteSteering.horizontalDistanceToNode(this, pos, idx);
    }

    double nodeArrivalRadius(Vec3 pos, int idx) {
        return PredictiveRouteSteering.nodeArrivalRadius(this, pos, idx);
    }

    public final Vec3 computeAirControlTarget(Vec3 pos, int idx, double speed) {
        return PredictiveRouteSteering.computeAirControlTarget(this, pos, idx, speed);
    }

    public final Vec3 computeDirectLookahead(Vec3 pos, int idx, double lookaheadDist) {
        return PredictiveRouteSteering.computeDirectLookahead(this, pos, idx, lookaheadDist);
    }

    public final Vec3 computeWaterSteeringTarget(Vec3 pos, int idx, double lookaheadDist) {
        return PredictiveRouteSteering.computeWaterSteeringTarget(this, pos, idx, lookaheadDist);
    }

    public final Integer findNextWaterExitIndex(int idx) {
        return PredictiveRouteSteering.findNextWaterExitIndex(this, idx);
    }

    PredictiveRoute.WaterProgress projectOntoWaterRoute(Vec3 pos, int idx, boolean capErrorThreshold) {
        return PredictiveRouteSteering.projectOntoWaterRoute(this, pos, idx, capErrorThreshold);
    }

    public static PredictiveRoute.WaterProgress projectOntoWaterRouteDefault(
        PredictiveRoute route, Vec3 pos, int idx, boolean capErrorThreshold, int mask, Object marker
    ) {
        return route.projectOntoWaterRoute(pos, idx, (mask & 4) != 0 || capErrorThreshold);
    }

    public final Vec3 computeLookaheadTarget(
        Vec3 pos, int idx, double lookaheadDist, boolean stopAtSharpCorners, boolean extrapolatePastEnd
    ) {
        return PredictiveRouteSteering.computeLookaheadTarget(
            this, pos, idx, lookaheadDist, stopAtSharpCorners, extrapolatePastEnd
        );
    }

    public static Vec3 computeLookaheadTargetDefault(
        PredictiveRoute route, Vec3 pos, int idx, double lookaheadDist,
        boolean stopAtSharpCorners, boolean extrapolatePastEnd, int mask, Object marker
    ) {
        return route.computeLookaheadTarget(
            pos, idx, lookaheadDist, (mask & 8) != 0 || stopAtSharpCorners, (mask & 16) != 0 || extrapolatePastEnd
        );
    }

    Vec3 segmentStartAt(int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
        if (clampedIdx == this.anchorIndex) {
            return this.anchorPosition;
        }
        Vec3 previous = (Vec3) CollectionsKt.getOrNull(this.waypoints, clampedIdx - 1);
        return previous != null ? previous : this.origin;
    }

    public final Vec3 computeDropTarget(Vec3 pos, int idx) {
        return PredictiveRouteSteering.computeDropTarget(this, pos, idx);
    }

    boolean isFlatHorizontalSegment(int idx) {
        return PredictiveRouteGeometry.isFlatHorizontalSegment(this, idx);
    }

    boolean isSharpCornerAt(int idx) {
        return PredictiveRouteGeometry.isSharpCornerAt(this, idx);
    }

    boolean canCutCornerAt(int idx, boolean forceThreeDimensional, boolean forceHorizontal) {
        return PredictiveRouteGeometry.canCutCornerAt(this, idx, forceThreeDimensional, forceHorizontal);
    }

    public static boolean canCutCornerAtDefault(
        PredictiveRoute route,
        int idx,
        boolean forceThreeDimensional,
        boolean forceHorizontal,
        int mask,
        Object marker
    ) {
        boolean resolvedThreeDim = (mask & 2) == 0 && forceThreeDimensional;
        boolean resolvedHoriz = (mask & 4) == 0 && forceHorizontal;
        return route.canCutCornerAt(idx, resolvedThreeDim, resolvedHoriz);
    }

    static final boolean isDryGroundNode(PredictiveRoute route, int idx) {
        return PredictiveRouteSteering.isDryGroundNode(route, idx);
    }

    static final boolean matchesWalkablePredicate(PredictiveRoute route, Function1 callback, int idx) {
        return PredictiveRouteGeometry.matchesWalkablePredicate(route, callback, idx);
    }

    static final PredictiveRoute.GroundProjection projectOntoGroundSegment(
        PredictiveRoute route,
        Double floorOverride,
        Vec3 pos,
        int idx
    ) {
        return PredictiveRouteGeometry.projectOntoGroundSegment(route, floorOverride, pos, idx);
    }

    static final PredictiveRoute.WaterProgress projectOntoWaterSegment(PredictiveRoute route, Vec3 pos, int idx) {
        return PredictiveRouteSteering.projectOntoWaterSegment(route, pos, idx);
    }

    static final double waterProjectionError(Vec3 pos, PredictiveRoute.WaterProgress progress) {
        return PredictiveRouteSteering.waterProjectionError(pos, progress);
    }

    static final boolean isDryDropSegment(PredictiveRoute route, int idx) {
        return PredictiveRouteSteering.isDryDropSegment(route, idx);
    }

    public static final double[] buildCumulativeDistances(PredictiveRoute route) {
        double[] distances = new double[route.nodes.size() + 1];
        for (int idx = 0; idx < route.waypoints.size(); idx++) {
            Vec3 end = (Vec3) route.waypoints.get(idx);
            distances[idx + 1] = distances[idx] + end.subtract(route.segmentStartAt(idx)).horizontalDistance();
        }
        return distances;
    }

    public static final boolean acceptAllPoints(Vec3 vec) {
        return true;
    }

    public static final class GroundFocus {
        public final double distance;
        public final Vec3 point;

        public GroundFocus(double distance, Vec3 point) {
            this.distance = distance;
            this.point = point;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final Vec3 getPoint() {
            return this.point;
        }

        @Override
        public String toString() {
            return "GroundFocus(distance=" + this.distance + ", point=" + this.point + ")";
        }

        @Override
        public int hashCode() {
            return Double.hashCode(this.distance) * 31 + this.point.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PredictiveRoute.GroundFocus that)) {
                return false;
            }
            return Double.compare(this.distance, that.distance) == 0 && Objects.equals(this.point, that.point);
        }
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final double estimateMoveSpeed(PlayerPhysicsSimulator simulator) {
            double frictionDivisor = simulator.isEnabled() ? 0.546 : 0.91;
            return simulator.getSecondaryPosition().horizontalDistance() / frictionDivisor;
        }

        private double computeStoppingDistance(double initialSpeed) {
            double total = 0.0;
            for (double speed = initialSpeed; speed > 0.0; speed = (speed - 0.08) * 0.98) {
                total += speed;
            }
            return total;
        }

        private Vec3 flattenHorizontal(Vec3 vec) {
            return PredictiveRouteGeometry.flattenHorizontal(vec);
        }

        private double[] computeSegmentFloorYs(List nodes, List pathNodes, Vec3 origin) {
            return PredictiveRouteGeometry.computeSegmentFloorYs(nodes, pathNodes, origin);
        }

        public static final double[] computeSegmentFloorYsBridge(
            PredictiveRoute.Companion companion,
            List nodes,
            List pathNodes,
            Vec3 origin
        ) {
            return companion.computeSegmentFloorYs(nodes, pathNodes, origin);
        }

        public static final Vec3 flattenHorizontalBridge(PredictiveRoute.Companion companion, Vec3 vec) {
            return companion.flattenHorizontal(vec);
        }

        public static final double computeStoppingDistanceBridge(
            PredictiveRoute.Companion companion,
            double initialSpeed
        ) {
            return companion.computeStoppingDistance(initialSpeed);
        }
    }

    public static final class GroundProjection {
        public final int index;
        public final double distance;
        public final Vec3 point;

        public GroundProjection(int index, double distance, Vec3 point) {
            this.index = index;
            this.distance = distance;
            this.point = point;
        }

        public final int getIndex() {
            return this.index;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final Vec3 getPoint() {
            return this.point;
        }

        @Override
        public String toString() {
            return "GroundProjection(index=" + this.index + ", distance=" + this.distance + ", point=" + this.point + ")";
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(this.index);
            result = result * 31 + Double.hashCode(this.distance);
            return result * 31 + this.point.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PredictiveRoute.GroundProjection that)) {
                return false;
            }
            return this.index == that.index
                && Double.compare(this.distance, that.distance) == 0
                && Objects.equals(this.point, that.point);
        }
    }

    public static final class WaterProgress {
        public final int index;
        public final Vec3 point;
        public final double crossTrack;

        public WaterProgress(int index, Vec3 point, double crossTrack) {
            this.index = index;
            this.point = point;
            this.crossTrack = crossTrack;
        }

        public final int getIndex() {
            return this.index;
        }

        public final Vec3 getPoint() {
            return this.point;
        }

        public final double getCrossTrack() {
            return this.crossTrack;
        }

        @Override
        public String toString() {
            return "WaterProgress(index=" + this.index + ", point=" + this.point + ", crossTrack=" + this.crossTrack + ")";
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(this.index);
            result = result * 31 + this.point.hashCode();
            return result * 31 + Double.hashCode(this.crossTrack);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PredictiveRoute.WaterProgress that)) {
                return false;
            }
            return this.index == that.index
                && Objects.equals(this.point, that.point)
                && Double.compare(this.crossTrack, that.crossTrack) == 0;
        }
    }
}
