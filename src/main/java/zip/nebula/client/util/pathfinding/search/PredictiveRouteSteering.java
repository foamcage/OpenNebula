package zip.nebula.client.util.pathfinding.search;

import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

/** Package-private ground steering, lookahead, and water-route steering helpers for {@link PredictiveRoute}. */
final class PredictiveRouteSteering {
    private PredictiveRouteSteering() {
    }

    static Vec3 projectPointAlongSegment(PredictiveRoute route, Vec3 pos, int idx, double speed) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        Vec3 segEnd = (Vec3) route.waypoints.get(clampedIdx);
        Vec3 segStart = route.segmentStartAt(clampedIdx);
        Vec3 horizSeg = PredictiveRouteGeometry.flattenHorizontal(segEnd.subtract(segStart));
        double segLen = horizSeg.length();
        if (segLen < 1.0E-6) {
            return segEnd;
        }

        double along = RangesKt.coerceIn(
            PredictiveRouteGeometry.flattenHorizontal(pos.subtract(segStart)).dot(horizSeg) / segLen,
            0.0,
            segLen
        );
        double targetAlong = along + Math.max(1.5, speed * 3.0);
        if (targetAlong < segLen) {
            return segStart.lerp(segEnd, targetAlong / segLen);
        }
        if (!Objects.equals(route.evaluatedTurns.get(clampedIdx), Boolean.TRUE)) {
            return segEnd;
        }

        Vec3 nextSeg = PredictiveRouteGeometry.flattenHorizontal(((Vec3) route.waypoints.get(clampedIdx + 1)).subtract(segEnd));
        double nextLen = nextSeg.length();
        double overshoot = Math.min(Math.min(targetAlong - segLen, 1.0), nextLen);
        return segEnd.add(nextSeg.scale(overshoot / nextLen));
    }

    static Vec3 findUpcomingStepTarget(PredictiveRoute route, Vec3 pos, int idx, double speed) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        int dropIdx;
        if (isDryGroundNode(route, clampedIdx)) {
            dropIdx = clampedIdx;
        } else {
            boolean nextIsNearbyDryDrop = clampedIdx < CollectionsKt.getLastIndex(route.waypoints)
                && isDryGroundNode(route, clampedIdx + 1)
                && PredictiveRouteGeometry.flattenHorizontal(pos.subtract((Vec3) route.waypoints.get(clampedIdx))).length() <= 0.65;
            if (!nextIsNearbyDryDrop) {
                return null;
            }
            dropIdx = clampedIdx + 1;
        }

        if (dropIdx >= CollectionsKt.getLastIndex(route.waypoints)
            || ((KeyNode) route.nodes.get(dropIdx + 1)).isLiquidlike()) {
            return null;
        }
        return route.projectPointAlongSegment(pos, dropIdx + 1, speed);
    }

    static boolean isDryGroundNode(PredictiveRoute route, int idx) {
        KeyNode node = (KeyNode) route.nodes.get(idx);
        if (node.isClimbable() || node.isLiquidlike()) {
            return false;
        }
        Vec3 segStart = route.segmentStartAt(idx);
        Vec3 segEnd = (Vec3) route.waypoints.get(idx);
        return segEnd.y < segStart.y && route.isSteepVerticalDelta(segStart, segEnd);
    }

    static Vec3 sampleLookaheadPoint(
        PredictiveRoute route,
        int idx,
        boolean ignoreCornersAndHeight,
        double maxDistance,
        Function1 pointFilter
    ) {
        int currentIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        double referenceY = ((Vec3) route.waypoints.get(currentIdx)).y;
        double traversed = 0.0;

        while (currentIdx < CollectionsKt.getLastIndex(route.waypoints)) {
            int nextIdx = currentIdx + 1;
            if (!canSampleIntoSegment(route, currentIdx, nextIdx, referenceY, ignoreCornersAndHeight)) {
                break;
            }

            Vec3 currPos = (Vec3) route.waypoints.get(currentIdx);
            Vec3 nextPos = (Vec3) route.waypoints.get(nextIdx);
            double segLen = PredictiveRouteGeometry.flattenHorizontal(nextPos.subtract(currPos)).length();
            Vec3 stopPoint = sampleStepsAlongSegment(currPos, nextPos, segLen, traversed, maxDistance, pointFilter);
            if (stopPoint != null) {
                return stopPoint;
            }

            traversed += segLen;
            currentIdx = nextIdx;
        }
        return (Vec3) route.waypoints.get(currentIdx);
    }

    private static boolean canSampleIntoSegment(
        PredictiveRoute route,
        int currentIdx,
        int nextIdx,
        double referenceY,
        boolean ignoreCornersAndHeight
    ) {
        KeyNode nextNode = (KeyNode) route.nodes.get(nextIdx);
        if (nextNode.isLiquidlike() || nextNode.isClimbable()) {
            return false;
        }
        Vec3 currWaypoint = (Vec3) route.waypoints.get(currentIdx);
        Vec3 nextWaypoint = (Vec3) route.waypoints.get(nextIdx);
        if (!ignoreCornersAndHeight && Math.abs(nextWaypoint.y - referenceY) > 0.65) {
            return false;
        }
        Vec3 prevDir = PredictiveRouteGeometry.flattenHorizontal(currWaypoint.subtract(route.segmentStartAt(currentIdx)));
        Vec3 nextDir = PredictiveRouteGeometry.flattenHorizontal(nextWaypoint.subtract(currWaypoint));
        return ignoreCornersAndHeight
            || prevDir.lengthSqr() <= 1.0E-12
            || nextDir.lengthSqr() <= 1.0E-12
            || prevDir.normalize().dot(nextDir.normalize()) >= 0.866;
    }

    private static Vec3 sampleStepsAlongSegment(
        Vec3 currPos,
        Vec3 nextPos,
        double segLen,
        double traversed,
        double maxDistance,
        Function1 pointFilter
    ) {
        int steps = (int) Math.ceil(segLen / 0.25);
        for (int step = 1; step <= steps; step++) {
            double fraction = (double) step / (double) steps;
            Vec3 sampled = currPos.lerp(nextPos, fraction);
            if (!((Boolean) pointFilter.invoke(sampled)).booleanValue()) {
                return currPos.lerp(nextPos, (double) (step - 1) / (double) steps);
            }
            if (traversed + segLen * fraction >= maxDistance) {
                return sampled;
            }
        }
        return null;
    }

    static Vec3 computeGroundSteeringTarget(
        PredictiveRoute route,
        Vec3 pos,
        PredictiveRoute.GroundProjection projection,
        double lookaheadDist,
        Float currentYawDegrees
    ) {
        double[] cumDist = route.getCumulativeDistances();
        double cursorDist = projection.getDistance();
        double targetDist = cursorDist + RangesKt.coerceAtLeast(lookaheadDist, 0.0);
        int idx = route.findSegmentIndexForDistance(RangesKt.coerceAtMost(cursorDist, ArraysKt.last(cumDist)));

        double unwrappedYaw = Double.NaN;
        double weightedYawSum = 0.0;
        double totalWeight = 0.0;
        int lastWaypointIdx = CollectionsKt.getLastIndex(route.waypoints);

        for (; idx <= lastWaypointIdx && cursorDist < targetDist; idx++) {
            Vec3 horizSeg = PredictiveRouteGeometry.flattenHorizontal(
                ((Vec3) route.waypoints.get(idx)).subtract(route.segmentStartAt(idx))
            );
            if (horizSeg.lengthSqr() > 1.0E-12) {
                double segYaw = Math.atan2(-horizSeg.x, horizSeg.z);
                unwrappedYaw = Double.isNaN(unwrappedYaw)
                    ? segYaw
                    : unwrappedYaw + computeUnwrappedYawDelta(unwrappedYaw, segYaw, currentYawDegrees);
                double nextCursor = RangesKt.coerceAtLeast(Math.min(targetDist, cumDist[idx + 1]), cursorDist);
                double span = nextCursor - cursorDist;
                weightedYawSum += unwrappedYaw * span;
                totalWeight += span;
                cursorDist = nextCursor;
            }
        }

        if (Double.isNaN(unwrappedYaw)) {
            return Vec3.ZERO;
        }
        weightedYawSum += unwrappedYaw * (targetDist - cursorDist);
        totalWeight += targetDist - cursorDist;
        if (totalWeight < 1.0E-8) {
            return Vec3.ZERO;
        }

        double meanYaw = weightedYawSum / totalWeight;
        Vec3 forwardVec = new Vec3(-Math.sin(meanYaw), 0.0, Math.cos(meanYaw));
        Vec3 crossTrack = PredictiveRouteGeometry.flattenHorizontal(projection.getPoint().subtract(pos));
        double maxCorrection = lookaheadDist * 0.25;
        Vec3 clampedCorrection = crossTrack.length() > maxCorrection
            ? crossTrack.normalize().scale(maxCorrection)
            : crossTrack;
        return forwardVec.scale(RangesKt.coerceAtLeast(lookaheadDist, 1.0)).add(clampedCorrection);
    }

    private static double computeUnwrappedYawDelta(double baseYaw, double nextYaw, Float currentYawDegrees) {
        double delta = Math.atan2(Math.sin(nextYaw - baseYaw), Math.cos(nextYaw - baseYaw));
        if (Math.abs(Math.abs(delta) - Math.PI) < 1.0E-8) {
            double turnBias = currentYawDegrees != null
                ? Math.sin(Math.toRadians((double) currentYawDegrees.floatValue()) - baseYaw)
                : 0.0;
            return turnBias < -1.0E-8 ? -Math.PI : Math.PI;
        }
        return delta;
    }

    static PredictiveRoute.GroundFocus computeGroundFocus(
        PredictiveRoute route,
        PredictiveRoute.GroundProjection projection,
        double lookaheadDist,
        Double floorOverride
    ) {
        double[] cumDist = route.getCumulativeDistances();
        double focusDist = Math.min(projection.getDistance() + lookaheadDist, ArraysKt.last(cumDist));
        int lastIdx = CollectionsKt.getLastIndex(route.waypoints);
        for (int index = projection.getIndex(); index <= lastIdx; index++) {
            double segEndDist = cumDist[index + 1];
            if (segEndDist > focusDist) {
                break;
            }
            if (((KeyNode) route.nodes.get(index)).isEdge() && segEndDist > projection.getDistance() + 1.0E-6) {
                focusDist = segEndDist;
                break;
            }
        }
        return new PredictiveRoute.GroundFocus(focusDist, route.pointAtDistance(focusDist, floorOverride));
    }

    static boolean requiresWaterAscent(PredictiveRoute route, PlayerPhysicsSimulator simulator, int idx) {
        if (!simulator.isStateAlternate()) {
            return false;
        }
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        boolean nearClimbable = ((KeyNode) route.nodes.get(clampedIdx)).isClimbable()
            || (clampedIdx > 0 && ((KeyNode) route.nodes.get(clampedIdx - 1)).isClimbable());
        if (nearClimbable) {
            return true;
        }
        return ((Vec3) route.waypoints.get(clampedIdx)).y > simulator.getDistanceAlternate() + 0.1
            && !route.isFlatHorizontalSegment(clampedIdx);
    }

    static Vec3 computeLedgeApproachPoint(PredictiveRoute route, Vec3 pos, int idx) {
        if (!route.isDryLedgeStep(idx) || pos.y >= ((Vec3) route.waypoints.get(idx)).y) {
            return null;
        }
        Vec3 ledgeBase = (Vec3) route.waypoints.get(idx - 1);
        if (PredictiveRouteGeometry.flattenHorizontal(pos.subtract(ledgeBase)).lengthSqr() > 1.0) {
            return null;
        }
        Vec3 stepDir = PredictiveRouteGeometry.flattenHorizontal(((Vec3) route.waypoints.get(idx)).subtract(ledgeBase));
        return stepDir.lengthSqr() < 1.0E-12 ? ledgeBase : ledgeBase.add(stepDir.normalize().scale(0.15));
    }

    static Vec3 computeAirControlTarget(PredictiveRoute route, Vec3 pos, int idx, double speed) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        KeyNode node = (KeyNode) route.nodes.get(clampedIdx);
        if (clampedIdx == CollectionsKt.getLastIndex(route.waypoints) || !node.isLiquid() || node.isClimbable()) {
            return null;
        }
        Vec3 segStart = route.segmentStartAt(clampedIdx);
        Vec3 segEnd = (Vec3) route.waypoints.get(clampedIdx);
        if (segEnd.y < segStart.y && route.isSteepVerticalDelta(segStart, segEnd)) {
            return null;
        }
        return route.computeDirectLookahead(pos, clampedIdx, Math.max(1.5, speed * 3.0));
    }

    static Vec3 computeDirectLookahead(PredictiveRoute route, Vec3 pos, int idx, double lookaheadDist) {
        if (idx >= CollectionsKt.getLastIndex(route.waypoints)) {
            return (Vec3) CollectionsKt.last(route.waypoints);
        }

        int startIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        PredictiveRoute.WaterProgress progress =
            PredictiveRoute.projectOntoWaterRouteDefault(route, pos, startIdx, false, 4, null);
        int cursorIdx = progress.getIndex();
        Vec3 fromPoint = progress.getPoint();
        Vec3 toPoint = (Vec3) route.waypoints.get(cursorIdx);
        double remaining = RangesKt.coerceAtLeast(lookaheadDist, 0.0);

        for (int step = 0; step < 32; step++) {
            double segDist = fromPoint.distanceTo(toPoint);
            if (segDist > 1.0E-6 && remaining <= segDist) {
                return fromPoint.add(toPoint.subtract(fromPoint).scale(remaining / segDist));
            }

            remaining -= segDist;
            if (shouldStopDirectLookahead(route, pos, cursorIdx, toPoint)) {
                return toPoint;
            }
            if (PredictiveRoute.canCutCornerAtDefault(route, cursorIdx, true, false, 4, null)) {
                remaining = Math.min(remaining, 0.35);
            }
            fromPoint = toPoint;
            toPoint = (Vec3) route.waypoints.get(++cursorIdx);
        }
        return toPoint;
    }

    private static boolean shouldStopDirectLookahead(PredictiveRoute route, Vec3 pos, int cursorIdx, Vec3 toPoint) {
        if (cursorIdx == CollectionsKt.getLastIndex(route.waypoints)) {
            return true;
        }
        KeyNode node = (KeyNode) route.nodes.get(cursorIdx);
        if (!node.isLiquid() || node.isClimbable()) {
            return true;
        }
        return route.hasUpcomingAscent(cursorIdx) && pos.y < toPoint.y - 0.8;
    }

    static Vec3 computeWaterSteeringTarget(PredictiveRoute route, Vec3 pos, int idx, double lookaheadDist) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        PredictiveRoute.WaterProgress progress = route.projectOntoWaterRoute(pos, clampedIdx, false);
        int cursorIdx = progress.getIndex();
        Vec3 cursorPoint = progress.getPoint();
        double remaining = Math.max(3.0, lookaheadDist);
        double unwrappedYaw = Double.NaN;
        double weightedYawSum = 0.0;
        double totalWeight = 0.0;

        for (int step = 0; step < 16 && remaining > 1.0E-6; step++) {
            Vec3 waypoint = (Vec3) route.waypoints.get(cursorIdx);
            Vec3 segVec = waypoint.subtract(cursorPoint);
            double segLen = segVec.length();
            double consumed = segLen > 1.0E-6 ? Math.min(remaining, segLen) : 0.0;
            remaining -= consumed;
            double horizLen = segLen > 1.0E-6 ? PredictiveRouteGeometry.flattenHorizontal(segVec).length() : 0.0;
            if (horizLen >= Math.abs(segVec.y) && horizLen > 0.001) {
                unwrappedYaw = unwrapWaterSegmentYaw(unwrappedYaw, segVec);
                double weight = consumed * horizLen / segLen;
                weightedYawSum += unwrappedYaw * weight;
                totalWeight += weight;
            }

            KeyNode node = (KeyNode) route.nodes.get(cursorIdx);
            if (cursorIdx == CollectionsKt.getLastIndex(route.waypoints) || !node.isLiquid() || node.isClimbable()) {
                break;
            }
            cursorPoint = waypoint;
            cursorIdx++;
        }

        if (totalWeight < 1.0E-6) {
            return Vec3.ZERO;
        }
        double meanYaw = weightedYawSum / totalWeight;
        double reach = RangesKt.coerceAtLeast(lookaheadDist, 2.0);
        Vec3 drift = PredictiveRouteGeometry.flattenHorizontal(pos.subtract(progress.getPoint()));
        Vec3 clampedDrift = drift.length() > reach * 0.5 ? drift.normalize().scale(reach * 0.5) : drift;
        return new Vec3(-Math.sin(meanYaw), 0.0, Math.cos(meanYaw)).scale(reach).subtract(clampedDrift);
    }

    private static double unwrapWaterSegmentYaw(double unwrappedYaw, Vec3 segVec) {
        double segYaw = Math.atan2(-segVec.x, segVec.z);
        if (Double.isNaN(unwrappedYaw)) {
            return segYaw;
        }
        return unwrappedYaw + Math.atan2(Math.sin(segYaw - unwrappedYaw), Math.cos(segYaw - unwrappedYaw));
    }

    static Integer findNextWaterExitIndex(PredictiveRoute route, int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        int lastIdx = CollectionsKt.getLastIndex(route.waypoints);
        Integer firstSwimIdx = findFirstSwimNodeInWindow(route, clampedIdx, Math.min(clampedIdx + 3, lastIdx));
        if (firstSwimIdx == null) {
            return null;
        }

        int exitIdx = firstSwimIdx.intValue();
        while (exitIdx < lastIdx) {
            KeyNode nextNode = (KeyNode) route.nodes.get(exitIdx + 1);
            if (!nextNode.isLiquid() || nextNode.isClimbable()) {
                break;
            }
            exitIdx++;
        }
        return exitIdx == lastIdx ? null : Integer.valueOf(exitIdx);
    }

    private static Integer findFirstSwimNodeInWindow(PredictiveRoute route, int fromIdx, int toIdx) {
        for (int cursor = fromIdx; cursor <= toIdx; cursor++) {
            KeyNode node = (KeyNode) route.nodes.get(cursor);
            if (node.isLiquid() && !node.isClimbable()) {
                return Integer.valueOf(cursor);
            }
        }
        return null;
    }

    static PredictiveRoute.WaterProgress projectOntoWaterRoute(
        PredictiveRoute route,
        Vec3 pos,
        int idx,
        boolean capErrorThreshold
    ) {
        int cursorIdx = idx;
        PredictiveRoute.WaterProgress best = projectOntoWaterSegment(route, pos, idx);

        for (int step = 0; step < 8; step++) {
            if (!canAdvanceWaterProjection(route, pos, cursorIdx)) {
                return best;
            }

            PredictiveRoute.WaterProgress candidate = projectOntoWaterSegment(route, pos, ++cursorIdx);
            double baseError = waterProjectionError(pos, best);
            double rawLimit = PredictiveRoute.canCutCornerAtDefault(route, cursorIdx - 1, true, false, 4, null)
                ? baseError + 0.05
                : Math.max(baseError + 0.35, 0.6);
            double allowedError = capErrorThreshold ? Math.min(rawLimit, 0.65) : rawLimit;
            if (waterProjectionError(pos, candidate) <= allowedError && candidate.getPoint().y - pos.y <= 2.5) {
                best = candidate;
            }
        }
        return best;
    }

    private static boolean canAdvanceWaterProjection(PredictiveRoute route, Vec3 pos, int cursorIdx) {
        if (cursorIdx == CollectionsKt.getLastIndex(route.waypoints)) {
            return false;
        }
        KeyNode curr = (KeyNode) route.nodes.get(cursorIdx);
        KeyNode next = (KeyNode) route.nodes.get(cursorIdx + 1);
        if (!curr.isLiquid() || !next.isLiquid() || curr.isClimbable() || next.isClimbable()) {
            return false;
        }
        Vec3 currWaypoint = (Vec3) route.waypoints.get(cursorIdx);
        Vec3 segVec = currWaypoint.subtract(route.segmentStartAt(cursorIdx));
        return segVec.lengthSqr() <= 1.0E-12 || pos.subtract(currWaypoint).dot(segVec) >= 0.0;
    }

    static PredictiveRoute.WaterProgress projectOntoWaterSegment(PredictiveRoute route, Vec3 pos, int idx) {
        Vec3 segStart = route.segmentStartAt(idx);
        Vec3 segVec = ((Vec3) route.waypoints.get(idx)).subtract(segStart);
        double lenSqr = segVec.lengthSqr();
        double t = lenSqr < 1.0E-12 ? 0.0 : RangesKt.coerceIn(pos.subtract(segStart).dot(segVec) / lenSqr, 0.0, 1.0);
        Vec3 closest = segStart.add(segVec.scale(t));
        return new PredictiveRoute.WaterProgress(idx, closest, pos.distanceTo(closest));
    }

    static double waterProjectionError(Vec3 pos, PredictiveRoute.WaterProgress progress) {
        Vec3 delta = pos.subtract(progress.getPoint());
        return Math.hypot(PredictiveRouteGeometry.flattenHorizontal(delta).length(), Math.max(0.0, delta.y));
    }

    static Vec3 computeLookaheadTarget(
        PredictiveRoute route,
        Vec3 pos,
        int idx,
        double lookaheadDist,
        boolean stopAtSharpCorners,
        boolean extrapolatePastEnd
    ) {
        int cursorIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        Vec3 segStart = route.segmentStartAt(cursorIdx);
        Vec3 segEnd = (Vec3) route.waypoints.get(cursorIdx);
        Vec3 lastHorizDir = PredictiveRouteGeometry.flattenHorizontal(segEnd.subtract(segStart));
        double startT = lastHorizDir.lengthSqr() < 1.0E-12
            ? 0.0
            : RangesKt.coerceIn(
                PredictiveRouteGeometry.flattenHorizontal(pos.subtract(segStart)).dot(lastHorizDir) / lastHorizDir.lengthSqr(),
                0.0,
                1.0
            );
        Vec3 cursorPos = segStart.add(segEnd.subtract(segStart).scale(startT));
        double remaining = RangesKt.coerceAtLeast(lookaheadDist, 0.0);

        for (int step = 0; step < 32; step++) {
            Vec3 segDelta = segEnd.subtract(cursorPos);
            double horizDist = segDelta.horizontalDistance();
            if (horizDist > 1.0E-6) {
                lastHorizDir = PredictiveRouteGeometry.flattenHorizontal(segDelta);
            }
            if (horizDist > 1.0E-6 && remaining <= horizDist) {
                return cursorPos.add(segDelta.scale(remaining / horizDist));
            }

            remaining -= horizDist;
            if (cursorIdx == CollectionsKt.getLastIndex(route.waypoints)) {
                return extrapolatePastEnd
                    ? extrapolateFinalTarget(pos, segEnd, lastHorizDir, remaining, lookaheadDist)
                    : segEnd;
            }
            if (stopAtSharpCorners
                && PredictiveRoute.canCutCornerAtDefault(route, cursorIdx, false, false, 6, null)
                && PredictiveRouteGeometry.flattenHorizontal(segEnd.subtract(pos)).dot(lastHorizDir) > 0.0) {
                return segEnd;
            }
            cursorPos = segEnd;
            segEnd = (Vec3) route.waypoints.get(++cursorIdx);
        }
        return segEnd;
    }

    private static Vec3 extrapolateFinalTarget(
        Vec3 pos,
        Vec3 finalWaypoint,
        Vec3 lastHorizDir,
        double remaining,
        double lookaheadDist
    ) {
        if (lastHorizDir.lengthSqr() < 1.0E-12) {
            return finalWaypoint;
        }
        Vec3 unitDir = lastHorizDir.normalize();
        double pastDot = PredictiveRouteGeometry.flattenHorizontal(pos.subtract(finalWaypoint)).dot(unitDir);
        return finalWaypoint.add(unitDir.scale(RangesKt.coerceAtLeast(remaining, pastDot + lookaheadDist)));
    }

    static Vec3 computeDropTarget(PredictiveRoute route, Vec3 pos, int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        if (isDryDropSegment(route, clampedIdx)) {
            return ((KeyNode) route.nodes.get(clampedIdx)).createPosition();
        }
        int nextIdx = clampedIdx + 1;
        if (nextIdx > CollectionsKt.getLastIndex(route.waypoints) || !isDryDropSegment(route, nextIdx)) {
            return null;
        }

        Vec3 currWaypoint = (Vec3) route.waypoints.get(clampedIdx);
        Vec3 nextSeg = PredictiveRouteGeometry.flattenHorizontal(((Vec3) route.waypoints.get(nextIdx)).subtract(currWaypoint));
        Vec3 currSeg = PredictiveRouteGeometry.flattenHorizontal(currWaypoint.subtract(route.segmentStartAt(clampedIdx)));
        boolean closeToCorner = PredictiveRouteGeometry.flattenHorizontal(pos.subtract(currWaypoint)).lengthSqr() <= 0.25;
        boolean aligned = closeToCorner
            || nextSeg.lengthSqr() < 1.0E-6
            || currSeg.lengthSqr() < 1.0E-6
            || nextSeg.dot(currSeg) >= 0.866 * nextSeg.length() * currSeg.length();
        return aligned && nextSeg.length() <= 1.5 ? ((KeyNode) route.nodes.get(nextIdx)).createPosition() : null;
    }

    static boolean isDryDropSegment(PredictiveRoute route, int idx) {
        if (((KeyNode) route.nodes.get(idx)).isClimbable()) {
            return false;
        }
        Vec3 segStart = route.segmentStartAt(idx);
        Vec3 segEnd = (Vec3) route.waypoints.get(idx);
        return segEnd.y < segStart.y && route.isSteepVerticalDelta(segStart, segEnd);
    }

    static Integer findIndexWithinRemainingDistance(PredictiveRoute route, Vec3 pos, int idx, double maxDelta) {
        int startIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        double currentRemaining = route.remainingDistanceFrom(pos, startIdx);
        int lastIdx = CollectionsKt.getLastIndex(route.waypoints);
        for (int cursor = startIdx; cursor < lastIdx; cursor++) {
            if (currentRemaining - route.remainingDistances[cursor] > maxDelta) {
                return null;
            }
            if (route.isWaterClimbTransition(cursor)) {
                return Integer.valueOf(cursor);
            }
        }
        return null;
    }

    static double remainingDistanceFrom(PredictiveRoute route, Vec3 pos, int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        if (clampedIdx == CollectionsKt.getLastIndex(route.waypoints)) {
            return pos.distanceTo((Vec3) CollectionsKt.last(route.waypoints));
        }
        if (((KeyNode) route.nodes.get(clampedIdx)).isLiquid()) {
            PredictiveRoute.WaterProgress progress = route.projectOntoWaterRoute(pos, clampedIdx, false);
            int waterIdx = progress.getIndex();
            return progress.getPoint().distanceTo((Vec3) route.waypoints.get(waterIdx))
                + route.remainingDistances[waterIdx]
                + progress.getCrossTrack();
        }
        return pos.distanceTo((Vec3) route.waypoints.get(clampedIdx)) + route.remainingDistances[clampedIdx];
    }

    static double horizontalDistanceToNode(PredictiveRoute route, Vec3 pos, int idx) {
        int clampedIdx = RangesKt.coerceIn(idx, CollectionsKt.getIndices(route.waypoints));
        if (((KeyNode) route.nodes.get(clampedIdx)).isLiquid()) {
            return route.projectOntoWaterRoute(pos, clampedIdx, false).getCrossTrack();
        }
        Vec3 segStart = route.segmentStartAt(clampedIdx);
        Vec3 segEnd = (Vec3) route.waypoints.get(clampedIdx);
        boolean checkNextDryDrop = clampedIdx < CollectionsKt.getLastIndex(route.waypoints)
            && !((KeyNode) route.nodes.get(clampedIdx + 1)).isLiquid()
            && segEnd.y < segStart.y
            && route.isSteepVerticalDelta(segStart, segEnd);
        return checkNextDryDrop
            ? Math.min(nodeArrivalRadius(route, pos, clampedIdx), nodeArrivalRadius(route, pos, clampedIdx + 1))
            : nodeArrivalRadius(route, pos, clampedIdx);
    }

    static double nodeArrivalRadius(PredictiveRoute route, Vec3 pos, int idx) {
        boolean threeDimensional = isLiquidAdjacentNode(route, idx);
        Vec3 segStart = route.segmentStartAt(idx);
        Vec3 segEnd = (Vec3) route.waypoints.get(idx);
        Vec3 segVec = threeDimensional
            ? segEnd.subtract(segStart)
            : PredictiveRouteGeometry.flattenHorizontal(segEnd.subtract(segStart));
        Vec3 relPos = threeDimensional
            ? pos.subtract(segStart)
            : PredictiveRouteGeometry.flattenHorizontal(pos.subtract(segStart));
        double lenSqr = segVec.lengthSqr();
        double t = lenSqr < 1.0E-12 ? 0.0 : RangesKt.coerceIn(relPos.dot(segVec) / lenSqr, 0.0, 1.0);
        return relPos.subtract(segVec.scale(t)).length();
    }

    private static boolean isLiquidAdjacentNode(PredictiveRoute route, int idx) {
        if (((KeyNode) route.nodes.get(idx)).isLiquidlike()) {
            return true;
        }
        KeyNode prev = (KeyNode) CollectionsKt.getOrNull(route.nodes, idx - 1);
        return prev != null && prev.isLiquidlike();
    }
}
