package zip.nebula.client.util.pathfinding.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathNode;

/** Package-private corridor, projection, floor, and segment-geometry helpers for {@link PredictiveRoute}. */
final class PredictiveRouteGeometry {
    private PredictiveRouteGeometry() {
    }

    static Double resolveDefaultAnchorFloorY(Double anchorFloorY, int mask) {
        return (mask & 64) != 0 ? null : anchorFloorY;
    }

    static double[] resolveDefaultRemainingDistances(List waypoints, double[] remainingDistances, int mask) {
        return (mask & 128) != 0 ? buildRemainingDistances(waypoints) : remainingDistances;
    }

    static double[] buildRemainingDistances(List waypoints) {
        double[] distances = new double[waypoints.size()];
        for (int i = CollectionsKt.getLastIndex(waypoints) - 1; i >= 0; i--) {
            Vec3 current = (Vec3) waypoints.get(i);
            Vec3 next = (Vec3) waypoints.get(i + 1);
            distances[i] = distances[i + 1] + current.distanceTo(next);
        }
        return distances;
    }

    static List<Vec3> buildWaypoints(List nodes, Vec3 goalPosition) {
        ArrayList<Vec3> waypoints = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(nodes, 10));
        int lastIdx = CollectionsKt.getLastIndex(nodes);
        int idx = 0;
        for (Object item : nodes) {
            int currentIdx = idx++;
            if (currentIdx < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            KeyNode keyNode = (KeyNode) item;
            waypoints.add(currentIdx == lastIdx ? goalPosition : keyNode.createPosition());
        }
        return waypoints;
    }

    static boolean startsOnFirstPathNode(List nodes, List pathNodes) {
        if (nodes.size() <= 1) {
            return false;
        }
        PathNode firstPathNode = (PathNode) CollectionsKt.firstOrNull(pathNodes);
        Object firstPathKey = firstPathNode != null ? firstPathNode.getKey() : null;
        return Objects.equals(firstPathKey, ((KeyNode) nodes.get(0)).getKey());
    }

    static double[] computeSegmentFloorYs(List nodes, List pathNodes, Vec3 origin) {
        double[] floorYs = new double[nodes.size()];
        Arrays.fill(floorYs, Double.POSITIVE_INFINITY);

        int pathCursor = 0;
        for (int nodeIdx = 0; nodeIdx < nodes.size(); nodeIdx++) {
            KeyNode keyNode = (KeyNode) nodes.get(nodeIdx);
            int matchedPathIdx = findMatchingPathNodeIndex(pathNodes, pathCursor, keyNode);
            if (matchedPathIdx == pathNodes.size()) {
                break;
            }

            Integer scanStart = nodeIdx == 0
                ? findUniqueOriginColumnIndex(pathNodes, pathCursor, matchedPathIdx, origin)
                : Integer.valueOf(pathCursor);
            if (scanStart != null && canComputeDryFloorForSegment(nodes, nodeIdx, keyNode)) {
                floorYs[nodeIdx] = computeMinDryTopBound(pathNodes, scanStart.intValue(), matchedPathIdx);
            }
            pathCursor = matchedPathIdx;
        }
        return floorYs;
    }

    private static int findMatchingPathNodeIndex(List pathNodes, int startIdx, KeyNode keyNode) {
        int index = startIdx;
        while (index < pathNodes.size() && !Objects.equals(((PathNode) pathNodes.get(index)).getKey(), keyNode.getKey())) {
            index++;
        }
        return index;
    }

    private static Integer findUniqueOriginColumnIndex(List pathNodes, int fromIdx, int toIdx, Vec3 origin) {
        int originBlockX = (int) Math.floor(origin.x);
        int originBlockZ = (int) Math.floor(origin.z);
        Integer foundIndex = null;

        for (int idx = fromIdx; idx <= toIdx; idx++) {
            PathNode pathNode = (PathNode) pathNodes.get(idx);
            int nodeX = ((Number) pathNode.getKey().get(0)).intValue();
            int nodeZ = ((Number) pathNode.getKey().get(2)).intValue();
            if (nodeX != originBlockX || nodeZ != originBlockZ) {
                continue;
            }
            if (foundIndex != null) {
                return null;
            }
            foundIndex = Integer.valueOf(idx);
        }
        return foundIndex;
    }

    private static boolean canComputeDryFloorForSegment(List nodes, int nodeIdx, KeyNode keyNode) {
        if (keyNode.isLiquidlike() || keyNode.isClimbable()) {
            return false;
        }
        KeyNode previous = (KeyNode) CollectionsKt.getOrNull(nodes, nodeIdx - 1);
        return previous == null || !previous.isLiquidlike();
    }

    private static double computeMinDryTopBound(List pathNodes, int startIdx, int endIdx) {
        double minTopBound = Double.POSITIVE_INFINITY;
        for (int idx = startIdx; idx <= endIdx; idx++) {
            PathNode pathNode = (PathNode) pathNodes.get(idx);
            if (pathNode.isLiquid() || pathNode.isClimbable()) {
                return Double.POSITIVE_INFINITY;
            }
            minTopBound = Math.min(minTopBound, pathNode.getTopBound());
        }
        return minTopBound;
    }

    static Vec3 flattenHorizontal(Vec3 vec) {
        return new Vec3(vec.x, 0.0, vec.z);
    }

    static void evaluateTurnCorner(PredictiveRoute route, int idx, Function2 cornerValidator) {
        if (idx < 0 || idx >= CollectionsKt.getLastIndex(route.waypoints) || route.evaluatedTurns.containsKey(idx)) {
            return;
        }

        Vec3 cornerPos = (Vec3) route.waypoints.get(idx);
        Vec3 prevPos = route.segmentStartAt(idx);
        Vec3 nextPos = (Vec3) route.waypoints.get(idx + 1);
        Vec3 incoming = flattenHorizontal(cornerPos.subtract(prevPos));
        Vec3 outgoing = flattenHorizontal(nextPos.subtract(cornerPos));
        double inLen = incoming.length();
        double outLen = outgoing.length();

        boolean geometryEligible = isTurnCornerEligible(route, idx, prevPos, cornerPos, nextPos, incoming, outgoing, inLen, outLen);
        boolean canCut = geometryEligible && ((Boolean) cornerValidator.invoke(
            cornerPos.subtract(incoming.scale(Math.min(inLen, 4.5) / inLen)),
            cornerPos.add(outgoing.scale(Math.min(1.0, outLen) / outLen))
        )).booleanValue();
        route.evaluatedTurns.put(Integer.valueOf(idx), Boolean.valueOf(canCut));
    }

    private static boolean isTurnCornerEligible(
        PredictiveRoute route,
        int idx,
        Vec3 prevPos,
        Vec3 cornerPos,
        Vec3 nextPos,
        Vec3 incoming,
        Vec3 outgoing,
        double inLen,
        double outLen
    ) {
        KeyNode node = (KeyNode) route.nodes.get(idx);
        KeyNode nextNode = (KeyNode) route.nodes.get(idx + 1);
        if (node.isLiquidlike() || node.isEdge() || node.isClimbable() || nextNode.isLiquidlike() || nextNode.isClimbable()) {
            return false;
        }
        if (inLen <= 1.0E-6 || outLen <= 1.0E-6) {
            return false;
        }
        if (route.isSteepVerticalDelta(prevPos, cornerPos) || route.isSteepVerticalDelta(cornerPos, nextPos)) {
            return false;
        }
        return incoming.dot(outgoing) >= -0.5 * inLen * outLen;
    }

    static PredictiveRoute splicePrefixWith(PredictiveRoute route, List newNodes, Vec3 goalPos, List pathNodes, int idx) {
        if (idx < 0 || idx >= CollectionsKt.getLastIndex(newNodes) || idx >= CollectionsKt.getLastIndex(route.nodes)) {
            return null;
        }
        boolean currentMatches = Objects.equals(((KeyNode) newNodes.get(idx)).getKey(), ((KeyNode) route.nodes.get(idx)).getKey());
        boolean prevMatches = idx <= 0
            || Objects.equals(((KeyNode) newNodes.get(idx - 1)).getKey(), ((KeyNode) route.nodes.get(idx - 1)).getKey());
        if (!currentMatches || !prevMatches) {
            return null;
        }
        PredictiveRoute spliced = new PredictiveRoute(newNodes, route.origin, goalPos, pathNodes);
        return idx == route.anchorIndex ? spliced.withAnchor(route.anchorPosition, idx, route.anchorFloorY) : spliced;
    }

    static int findWalkableRunEnd(PredictiveRoute route, int idx, Vec3 originVec, double maxRadius, Function1 stopPredicate) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        if (!matchesWalkablePredicate(route, stopPredicate, clampedIdx)
            || route.isSteepVerticalDelta(route.segmentStartAt(clampedIdx), (Vec3) route.waypoints.get(clampedIdx))) {
            return clampedIdx;
        }

        int runEnd = clampedIdx;
        int lastIndex = CollectionsKt.getLastIndex(route.waypoints);
        for (int cursor = clampedIdx + 1; cursor <= lastIndex; cursor++) {
            Vec3 prev = (Vec3) route.waypoints.get(cursor - 1);
            Vec3 curr = (Vec3) route.waypoints.get(cursor);
            if (!matchesWalkablePredicate(route, stopPredicate, cursor)
                || route.isSteepVerticalDelta(prev, curr)
                || flattenHorizontal(curr.subtract(originVec)).length() > maxRadius) {
                break;
            }
            runEnd = cursor;
        }
        return runEnd;
    }

    static boolean matchesWalkablePredicate(PredictiveRoute route, Function1 stopPredicate, int idx) {
        KeyNode node = (KeyNode) route.nodes.get(idx);
        return !node.isClimbable()
            && !node.isLiquidlike()
            && !node.isSneak()
            && !node.isEdge()
            && !((Boolean) stopPredicate.invoke(idx)).booleanValue();
    }

    static int findSprintChainEnd(
        PredictiveRoute route,
        int idx,
        boolean enabled,
        boolean includeFinalDryNode,
        int maxIndex,
        Function2 validator
    ) {
        int startIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        KeyNode startNode = (KeyNode) route.nodes.get(startIdx);
        if (!enabled || !startNode.isLiquid() || startNode.isClimbable()) {
            return startIdx;
        }

        int chainLimit = findLiquidChainLimit(route, startIdx, maxIndex, includeFinalDryNode);
        for (int candidate = chainLimit; candidate >= startIdx + 1; candidate--) {
            if (((Boolean) validator.invoke(candidate, route.waypoints.get(candidate))).booleanValue()) {
                return candidate;
            }
        }
        return startIdx;
    }

    private static int findLiquidChainLimit(
        PredictiveRoute route,
        int startIdx,
        int maxIndex,
        boolean includeFinalDryNode
    ) {
        int furthest = startIdx;
        int lastWaypointIdx = CollectionsKt.getLastIndex(route.waypoints);
        int upperBound = RangesKt.coerceAtMost(maxIndex, lastWaypointIdx);
        for (int cursor = startIdx + 1; cursor <= upperBound; cursor++) {
            KeyNode node = (KeyNode) route.nodes.get(cursor);
            if (node.isClimbable()) {
                break;
            }
            if (!node.isLiquid()) {
                return cursor == lastWaypointIdx && includeFinalDryNode ? cursor : furthest;
            }
            furthest = cursor;
        }
        return furthest;
    }

    static boolean isBeyondSegmentEnd(PredictiveRoute route, Vec3 pos, int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        Vec3 nextWaypoint = (Vec3) CollectionsKt.getOrNull(route.waypoints, clampedIdx + 1);
        if (nextWaypoint == null) {
            return false;
        }
        KeyNode currentNode = (KeyNode) route.nodes.get(clampedIdx);
        KeyNode nextNode = (KeyNode) route.nodes.get(clampedIdx + 1);
        if (currentNode.isLiquidlike() || nextNode.isLiquidlike() || currentNode.isClimbable() || nextNode.isClimbable()) {
            return false;
        }
        Vec3 currentWaypoint = (Vec3) route.waypoints.get(clampedIdx);
        if (!(nextWaypoint.y < currentWaypoint.y)) {
            return false;
        }
        Vec3 fromEnd = flattenHorizontal(pos.subtract(currentWaypoint));
        Vec3 segmentDir = flattenHorizontal(currentWaypoint.subtract(route.segmentStartAt(clampedIdx)));
        return fromEnd.dot(segmentDir) > 0.0;
    }

    static PredictiveRoute.GroundProjection projectOntoGroundRoute(
        PredictiveRoute route,
        Vec3 pos,
        int idx,
        PredictiveRoute.GroundProjection previousProjection,
        Double floorOverride
    ) {
        int minIndex = RangesKt.coerceAtLeast(route.anchorIndex, 0);
        boolean canReusePreviousNear = previousProjection != null
            && previousProjection.getIndex() >= idx - 1
            && flattenHorizontal(pos.subtract(previousProjection.getPoint())).lengthSqr() <= 4.0;
        int startIndex = RangesKt.coerceIn(
            canReusePreviousNear ? previousProjection.getIndex() : idx - 1,
            minIndex,
            CollectionsKt.getLastIndex(route.waypoints)
        );

        PredictiveRoute.GroundProjection best = projectOntoGroundSegment(route, floorOverride, pos, startIndex);
        double[] cumDist = route.getCumulativeDistances();
        for (int segIdx = startIndex; segIdx < CollectionsKt.getLastIndex(route.waypoints); segIdx++) {
            PredictiveRoute.GroundProjection next = projectOntoGroundSegment(route, floorOverride, pos, segIdx + 1);
            double currErrSqr = flattenHorizontal(pos.subtract(best.getPoint())).lengthSqr();
            double nextErrSqr = flattenHorizontal(pos.subtract(next.getPoint())).lengthSqr();
            boolean shouldStop = nextErrSqr > currErrSqr + 1.0E-8
                || (best.getDistance() < cumDist[segIdx + 1]
                    && (nextErrSqr >= currErrSqr - 1.0E-8 || next.getDistance() <= cumDist[segIdx + 1]));
            if (shouldStop) {
                break;
            }
            best = next;
        }

        PredictiveRoute.GroundProjection monotonicGuard =
            previousProjection != null && previousProjection.getIndex() >= idx - 1 ? previousProjection : null;
        return monotonicGuard != null && best.getDistance() < monotonicGuard.getDistance() ? monotonicGuard : best;
    }

    static PredictiveRoute.GroundProjection projectOntoGroundSegment(
        PredictiveRoute route,
        Double floorOverride,
        Vec3 pos,
        int idx
    ) {
        Vec3 segStart = route.segmentStartWithFloorOverride(idx, floorOverride);
        Vec3 segEnd = (Vec3) route.waypoints.get(idx);
        Vec3 horizSeg = flattenHorizontal(segEnd.subtract(segStart));
        double lenSqr = horizSeg.lengthSqr();
        double t = lenSqr < 1.0E-12
            ? 1.0
            : RangesKt.coerceIn(flattenHorizontal(pos.subtract(segStart)).dot(horizSeg) / lenSqr, 0.0, 1.0);
        double distance = route.getCumulativeDistances()[idx] + horizSeg.length() * t;
        return new PredictiveRoute.GroundProjection(idx, distance, segStart.lerp(segEnd, t));
    }

    static boolean isWithinRouteCorridor(PredictiveRoute route, Vec3 pos, int startIdx, int endIdx, boolean allowClimbable) {
        int from = RangesKt.coerceAtLeast(startIdx - 1, 0);
        int to = RangesKt.coerceAtMost(endIdx + 1, CollectionsKt.getLastIndex(route.waypoints));
        for (int idx = from; idx <= to; idx++) {
            if (isWithinCorridorSegment(route, pos, idx, allowClimbable)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWithinCorridorSegment(PredictiveRoute route, Vec3 pos, int idx, boolean allowClimbable) {
        KeyNode node = (KeyNode) route.nodes.get(idx);
        boolean climbable = node.isClimbable();
        if ((climbable && !allowClimbable) || (!climbable && node.isLiquidlike())) {
            return false;
        }

        Vec3 segStart = route.segmentStartAt(idx);
        Vec3 segEnd = (Vec3) route.waypoints.get(idx);
        Vec3 horizSeg = flattenHorizontal(segEnd.subtract(segStart));
        double lenSqr = horizSeg.lengthSqr();
        double t = lenSqr < 1.0E-12
            ? 1.0
            : RangesKt.coerceIn(flattenHorizontal(pos.subtract(segStart)).dot(horizSeg) / lenSqr, 0.0, 1.0);
        if (flattenHorizontal(pos.subtract(segStart.lerp(segEnd, t))).lengthSqr() > 2.25) {
            return false;
        }

        double floorY = idx == route.anchorIndex ? Double.POSITIVE_INFINITY : route.segmentFloorYs[idx];
        if (route.isSteepVerticalDelta(segStart, segEnd) && !climbable) {
            return Math.abs(pos.y - segStart.y) <= 0.3 || Math.abs(pos.y - node.getY()) <= 0.3;
        }
        return pos.y >= Math.min(Math.min(segStart.y, segEnd.y), floorY) - 0.65
            && pos.y <= Math.max(segStart.y, segEnd.y) + 0.65;
    }

    static int findSegmentIndexForDistance(PredictiveRoute route, double targetDistance) {
        double[] cumDist = route.getCumulativeDistances();
        int low = RangesKt.coerceAtLeast(route.anchorIndex, 0) + 1;
        int high = ArraysKt.getLastIndex(cumDist);
        while (low < high) {
            int mid = (low + high) >>> 1;
            if (cumDist[mid] < targetDistance) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        int index = low - 1;
        int lastWaypointIdx = CollectionsKt.getLastIndex(route.waypoints);
        while (index <= lastWaypointIdx && cumDist[index + 1] - cumDist[index] <= 1.0E-12) {
            index++;
        }
        return index;
    }

    static double measureCurvatureAhead(
        PredictiveRoute route,
        PredictiveRoute.GroundProjection projection,
        double lookaheadDist,
        Double floorOverride
    ) {
        double limitDistance = projection.getDistance() + lookaheadDist;
        double accumulatedSlopeDelta = 0.0;
        double[] cumDist = route.getCumulativeDistances();
        int lastWaypointIdx = CollectionsKt.getLastIndex(route.waypoints);
        double cursorDistance = projection.getDistance();

        for (int index = projection.getIndex(); index <= lastWaypointIdx && cursorDistance < limitDistance; index++) {
            double segLength = cumDist[index + 1] - cumDist[index];
            double segEndDist = Math.min(limitDistance, cumDist[index + 1]);
            Vec3 segStart = route.segmentStartWithFloorOverride(index, floorOverride);
            Vec3 segEnd = (Vec3) route.waypoints.get(index);
            if (segLength > 1.0E-9 && segEndDist > cursorDistance && !route.isSteepVerticalDelta(segStart, segEnd)) {
                accumulatedSlopeDelta += (segEnd.y - segStart.y) * (segEndDist - cursorDistance) / segLength;
            }
            cursorDistance = Math.max(cursorDistance, segEndDist);
        }
        return accumulatedSlopeDelta;
    }

    static void forEachSampledSegment(
        PredictiveRoute route,
        PredictiveRoute.GroundProjection projection,
        double minDistance,
        double lookaheadSpan,
        Set highlightedIndices,
        Double floorOverride,
        Function3 consumer
    ) {
        double[] cumDist = route.getCumulativeDistances();
        int anchorFloorIdx = RangesKt.coerceAtLeast(route.anchorIndex, 0);
        int index = RangesKt.coerceIn(projection.getIndex(), anchorFloorIdx, CollectionsKt.getLastIndex(route.waypoints));
        while (index > anchorFloorIdx && cumDist[index] >= minDistance - 1.0E-6) {
            index--;
        }

        int lastIdx = CollectionsKt.getLastIndex(route.waypoints);
        double maxDist = projection.getDistance() + lookaheadSpan;
        for (; index <= lastIdx && cumDist[index] <= maxDist; index++) {
            if (cumDist[index + 1] < minDistance - 1.0E-6) {
                continue;
            }
            double weight = computeSampledSegmentWeight(route, index, highlightedIndices, floorOverride);
            if (weight > 0.0) {
                consumer.invoke(cumDist[index] - projection.getDistance(), route.waypoints.get(index), weight);
            }
        }
    }

    private static double computeSampledSegmentWeight(
        PredictiveRoute route,
        int index,
        Set highlightedIndices,
        Double floorOverride
    ) {
        if (highlightedIndices.contains(index)) {
            return 1.0;
        }
        KeyNode currentNode = (KeyNode) route.nodes.get(index);
        if (currentNode.isClimbable() || currentNode.isLiquidlike()) {
            return 0.0;
        }
        KeyNode prevNode = (KeyNode) CollectionsKt.getOrNull(route.nodes, index - 1);
        if (prevNode != null && prevNode.isClimbable()) {
            return 0.0;
        }
        Vec3 segStart = route.segmentStartWithFloorOverride(index, floorOverride);
        Vec3 segEnd = (Vec3) route.waypoints.get(index);
        if (!route.isSteepVerticalDelta(segStart, segEnd)) {
            return 0.0;
        }
        return route.smoothStep((Math.abs(segEnd.y - segStart.y) - 1.0) / 2.0);
    }

    static boolean areNodesUniformlyWalkable(PredictiveRoute route, int startIdx, int span) {
        if (startIdx < 0 || startIdx + span > CollectionsKt.getLastIndex(route.waypoints)) {
            return false;
        }
        for (int idx = startIdx; idx <= startIdx + span; idx++) {
            if (!((KeyNode) route.nodes.get(idx)).isClimbable()) {
                return false;
            }
        }
        return true;
    }

    static boolean isStepUpTransition(PredictiveRoute route, int idx) {
        if (idx < 1 || idx > CollectionsKt.getLastIndex(route.waypoints)) {
            return false;
        }
        KeyNode prevNode = (KeyNode) route.nodes.get(idx - 1);
        KeyNode currNode = (KeyNode) route.nodes.get(idx);
        return prevNode.isLiquid()
            && !prevNode.isClimbable()
            && !currNode.isLiquidlike()
            && ((Number) currNode.getKey().get(1)).intValue() > ((Number) prevNode.getKey().get(1)).intValue();
    }

    static boolean isDryLedgeStep(PredictiveRoute route, int idx) {
        if (idx < 1 || idx > CollectionsKt.getLastIndex(route.waypoints)) {
            return false;
        }
        KeyNode currNode = (KeyNode) route.nodes.get(idx);
        KeyNode prevNode = (KeyNode) route.nodes.get(idx - 1);
        if (currNode.isClimbable() || currNode.isLiquidlike() || prevNode.isClimbable() || prevNode.isLiquidlike()) {
            return false;
        }
        Vec3 segStart = route.segmentStartAt(idx);
        Vec3 segEnd = (Vec3) route.waypoints.get(idx);
        return segEnd.y > segStart.y && route.isSteepVerticalDelta(segStart, segEnd);
    }

    static boolean isWithinSegmentTolerance(PredictiveRoute route, Vec3 pos, int idx, double tolerance) {
        if (idx < 0 || idx >= route.waypoints.size()) {
            return false;
        }
        Vec3 segStart = route.segmentStartAt(idx);
        Vec3 horizSeg = flattenHorizontal(((Vec3) route.waypoints.get(idx)).subtract(segStart));
        double lenSqr = horizSeg.lengthSqr();
        if (lenSqr < 1.0E-12) {
            return false;
        }
        double t = flattenHorizontal(pos.subtract(segStart)).dot(horizSeg) / lenSqr;
        if (t < 0.0 || t > 1.0) {
            return false;
        }
        return flattenHorizontal(pos.subtract(segStart.add(horizSeg.scale(t)))).lengthSqr() <= tolerance * tolerance;
    }

    static boolean isAlignedWithDirection(Vec3 offset, Vec3 unitCurrentSeg, Vec3 nextSeg) {
        if (offset.dot(unitCurrentSeg) >= 0.0) {
            return true;
        }
        double nextLen = nextSeg.length();
        if (nextLen < 1.0E-6) {
            return false;
        }
        Vec3 unitNextSeg = nextSeg.scale(1.0 / nextLen);
        return unitCurrentSeg.dot(unitNextSeg) >= 0.0 && offset.dot(unitCurrentSeg.add(unitNextSeg)) >= 0.0;
    }

    static boolean shouldSkipNode(
        PredictiveRoute route,
        Vec3 prevPos,
        Vec3 currPos,
        int idx,
        double horizRadius,
        double maxAbove,
        boolean threeDimensional,
        boolean strictFloorTolerance,
        double maxBelow
    ) {
        Vec3 target = (Vec3) route.waypoints.get(idx);
        Vec3 axis = resolveSkipAxis(route, idx, target, threeDimensional);
        if (axis == null) {
            return false;
        }

        double beforeDot = prevPos.subtract(target).dot(axis);
        double afterDot = currPos.subtract(target).dot(axis);
        if (beforeDot > 0.0 || afterDot < 0.0 || afterDot <= beforeDot) {
            return false;
        }

        Vec3 motion = currPos.subtract(prevPos);
        Vec3 projMotion = threeDimensional ? motion : flattenHorizontal(motion);
        double motionLenSqr = projMotion.lengthSqr();
        if (motionLenSqr < 1.0E-12) {
            return false;
        }

        double t = RangesKt.coerceIn(target.subtract(prevPos).dot(projMotion) / motionLenSqr, 0.0, 1.0);
        Vec3 closestPoint = prevPos.add(motion.scale(t));
        if (!matchesSkipVerticalWindow(closestPoint.y, target.y, maxAbove, maxBelow, threeDimensional, strictFloorTolerance)) {
            return false;
        }
        return flattenHorizontal(closestPoint.subtract(target)).lengthSqr() <= horizRadius * horizRadius;
    }

    private static Vec3 resolveSkipAxis(PredictiveRoute route, int idx, Vec3 target, boolean threeDimensional) {
        Vec3 rawAxis = target.subtract(route.segmentStartAt(idx));
        if (rawAxis.lengthSqr() < 1.0E-12) {
            rawAxis = ((Vec3) route.waypoints.get(idx + 1)).subtract(target);
        }
        Vec3 axis = threeDimensional ? rawAxis : flattenHorizontal(rawAxis);
        return axis.lengthSqr() < 1.0E-12 ? null : axis;
    }

    private static boolean matchesSkipVerticalWindow(
        double closestY,
        double targetY,
        double maxAbove,
        double maxBelow,
        boolean threeDimensional,
        boolean strictFloorTolerance
    ) {
        if (threeDimensional) {
            double deltaY = closestY - targetY;
            return -maxBelow <= deltaY && deltaY <= maxAbove;
        }
        double allowedDrop = strictFloorTolerance ? 0.1 : maxAbove;
        return closestY >= targetY - allowedDrop;
    }

    static boolean isFlatHorizontalSegment(PredictiveRoute route, int idx) {
        Vec3 curr = (Vec3) route.waypoints.get(idx);
        Vec3 next = (Vec3) CollectionsKt.getOrNull(route.waypoints, idx + 1);
        if (next == null) {
            return false;
        }
        if (next.y < curr.y && route.isSteepVerticalDelta(curr, next)) {
            return true;
        }
        Vec3 afterNext = (Vec3) CollectionsKt.getOrNull(route.waypoints, idx + 2);
        if (afterNext == null) {
            return false;
        }
        return Math.abs(next.y - curr.y) <= 1.25
            && flattenHorizontal(next.subtract(curr)).length() <= 1.5
            && afterNext.y < next.y
            && route.isSteepVerticalDelta(next, afterNext);
    }

    static boolean isSharpCornerAt(PredictiveRoute route, int idx) {
        Vec3 curr = (Vec3) route.waypoints.get(idx);
        Vec3 next = (Vec3) route.waypoints.get(idx + 1);
        Vec3 referenceNext;
        if (next.y < curr.y && route.isSteepVerticalDelta(curr, next)) {
            referenceNext = next;
        } else {
            Vec3 twoAhead = (Vec3) CollectionsKt.getOrNull(route.waypoints, idx + 2);
            referenceNext = twoAhead != null ? twoAhead : next;
        }
        Vec3 incoming = flattenHorizontal(curr.subtract(route.segmentStartAt(idx)));
        Vec3 outgoing = flattenHorizontal(referenceNext.subtract(curr));
        return incoming.lengthSqr() < 1.0E-12 || outgoing.lengthSqr() < 1.0E-12 || incoming.dot(outgoing) >= 0.0;
    }

    static boolean canCutCornerAt(PredictiveRoute route, int idx, boolean forceThreeDimensional, boolean forceHorizontal) {
        Vec3 next = (Vec3) CollectionsKt.getOrNull(route.waypoints, idx + 1);
        if (next == null) {
            return false;
        }
        boolean useThreeDimensional = forceThreeDimensional
            || (!forceHorizontal
                && (((KeyNode) route.nodes.get(idx)).isLiquidlike() || ((KeyNode) route.nodes.get(idx + 1)).isLiquidlike()));
        Vec3 curr = (Vec3) route.waypoints.get(idx);
        Vec3 rawIn = curr.subtract(route.segmentStartAt(idx));
        Vec3 rawOut = next.subtract(curr);
        Vec3 inVec = useThreeDimensional ? rawIn : flattenHorizontal(rawIn);
        Vec3 outVec = useThreeDimensional ? rawOut : flattenHorizontal(rawOut);
        double productLenSqr = inVec.lengthSqr() * outVec.lengthSqr();
        return productLenSqr > 1.0E-12 && inVec.dot(outVec) < 0.5 * Math.sqrt(productLenSqr);
    }
}
