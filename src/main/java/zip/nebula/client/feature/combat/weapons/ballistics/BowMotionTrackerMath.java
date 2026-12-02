package zip.nebula.client.feature.combat.weapons.ballistics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;

public final class BowMotionTrackerMath {

    public static final double[] JUMP_ARC_HEIGHTS = buildJumpArcHeights();
    public static final int JUMP_ARC_PEAK_TICK = computePeakTick(JUMP_ARC_HEIGHTS);

    private BowMotionTrackerMath() {
    }

    private static double[] buildJumpArcHeights() {
        List<Double> heights = CollectionsKt.createListBuilder();
        double currentHeight = 0.0;
        double verticalVelocity = 0.42;
        heights.add(currentHeight);
        while (currentHeight > 0.0 || heights.size() == 1) {
            currentHeight = Math.max(currentHeight + verticalVelocity, 0.0);
            verticalVelocity = (verticalVelocity - 0.08) * 0.98;
            heights.add(currentHeight);
        }
        return CollectionsKt.toDoubleArray(CollectionsKt.build(heights));
    }

    private static int computePeakTick(double[] heights) {
        IntIterator iterator = ArraysKt.getIndices(heights).iterator();
        if (!iterator.hasNext()) {
            throw new NoSuchElementException();
        }
        int bestIndex = iterator.nextInt();
        double bestHeight = heights[bestIndex];
        while (iterator.hasNext()) {
            int idx = iterator.nextInt();
            double height = heights[idx];
            if (Double.compare(bestHeight, height) < 0) {
                bestIndex = idx;
                bestHeight = height;
            }
        }
        return bestIndex;
    }

    public static Double findJumpArcTick(double deltaY, boolean ascending) {
        IntRange searchRange = ascending
            ? RangesKt.until(0, JUMP_ARC_PEAK_TICK)
            : RangesKt.until(JUMP_ARC_PEAK_TICK, JUMP_ARC_HEIGHTS.length - 1);
        int start = searchRange.getFirst();
        int end = searchRange.getLast();
        for (int i = start; i <= end; i++) {
            double h0 = JUMP_ARC_HEIGHTS[i];
            double h1 = JUMP_ARC_HEIGHTS[i + 1];
            if (deltaY >= Math.min(h0, h1) && deltaY <= Math.max(h0, h1)) {
                double fraction = h1 == h0 ? 0.0 : (deltaY - h0) / (h1 - h0);
                return (double) i + fraction;
            }
        }
        return null;
    }

    public static double sampleJumpArcHeight(double tick) {
        if (tick <= 0.0 || tick >= (double) (JUMP_ARC_HEIGHTS.length - 1)) {
            return 0.0;
        }
        int baseTick = (int) tick;
        double nextDelta = JUMP_ARC_HEIGHTS[baseTick + 1] - JUMP_ARC_HEIGHTS[baseTick];
        return JUMP_ARC_HEIGHTS[baseTick] + nextDelta * (tick - (double) baseTick);
    }

    public static void updateTracker(BowWeaponHandler.TargetMotionTracker tracker, int tick) {
        if (tick == tracker.lastUpdateTick) {
            return;
        }
        tracker.lastUpdateTick = tick;

        Vec3 interpolatedPos = tracker.getInterpolatedPos();
        Pair latestEntry = (Pair) tracker.positionHistory.firstOrNull();
        Vec3 previousPos = latestEntry != null ? (Vec3) latestEntry.getSecond() : null;

        if (!Objects.equals(interpolatedPos, previousPos)) {
            recordMovedSample(tracker, tick, interpolatedPos, previousPos);
        } else {
            tracker.ticksSinceMove++;
        }

        if (tracker.entity.onGround()) {
            tracker.airborneTicks = 0;
            tracker.lastGroundY = interpolatedPos.y;
        } else {
            tracker.airborneTicks++;
        }

        tracker.estimatedVelocity = tracker.disableLead ? Vec3.ZERO : computeVelocity(tracker);
    }

    private static void recordMovedSample(
        BowWeaponHandler.TargetMotionTracker tracker,
        int tick,
        Vec3 interpolatedPos,
        Vec3 previousPos
    ) {
        ArrayDeque history = tracker.positionHistory;
        if (previousPos != null && previousPos.distanceToSqr(interpolatedPos) > 16.0) {
            history.clear();
        }
        if (previousPos != null && interpolatedPos.y != previousPos.y) {
            tracker.ascending = interpolatedPos.y > previousPos.y;
        }

        history.addFirst(TuplesKt.to(tick, interpolatedPos));
        while (history.size() > 6) {
            history.removeLast();
        }

        tracker.ticksSinceMove = 0;
        if (history.size() >= 3) {
            tracker.updateIntervalTicks = computeMedianInterval(history);
        }
    }

    private static int computeMedianInterval(ArrayDeque history) {
        Iterator iterator = history.iterator();
        if (!iterator.hasNext()) {
            return 3;
        }
        List<Integer> intervals = new ArrayList<>();
        Pair newer = (Pair) iterator.next();
        while (iterator.hasNext()) {
            Pair older = (Pair) iterator.next();
            intervals.add(((Number) newer.getFirst()).intValue() - ((Number) older.getFirst()).intValue());
            newer = older;
        }
        List<Integer> sorted = CollectionsKt.sorted(intervals);
        int median = sorted.get(sorted.size() / 2);
        return RangesKt.coerceIn(median, 1, 10);
    }

    public static Vec3 computeVelocity(BowWeaponHandler.TargetMotionTracker tracker) {
        tracker.velocityJitter = 0.0;
        ArrayDeque history = tracker.positionHistory;
        if (history.size() < 2 || tracker.ticksSinceMove > tracker.updateIntervalTicks + 1) {
            return Vec3.ZERO;
        }

        Pair newest = (Pair) history.get(0);
        Pair previous = (Pair) history.get(1);
        double invInterval = 1.0 / (double) tracker.updateIntervalTicks;
        Vec3 recentVelocity = filterVertical(
            tracker,
            ((Vec3) newest.getSecond()).subtract((Vec3) previous.getSecond()).scale(invInterval)
        );

        int recentGap = ((Number) newest.getFirst()).intValue() - ((Number) previous.getFirst()).intValue();
        if (history.size() < 3 || recentGap > 2 * tracker.updateIntervalTicks) {
            tracker.velocityJitter = recentVelocity.horizontalDistance();
            return recentVelocity;
        }

        Pair third = (Pair) history.get(2);
        Vec3 olderVelocity = filterVertical(
            tracker,
            ((Vec3) previous.getSecond()).subtract((Vec3) third.getSecond()).scale(invInterval)
        );
        Vec3 blended = recentVelocity.add(olderVelocity).scale(0.5);
        double horizDiff = recentVelocity.subtract(olderVelocity).horizontalDistance();
        if (horizDiff <= Math.max(blended.horizontalDistance() * 0.7, 0.08)) {
            return blended;
        }
        tracker.velocityJitter = horizDiff;
        return recentVelocity;
    }

    private static Vec3 filterVertical(BowWeaponHandler.TargetMotionTracker tracker, Vec3 velocity) {
        return tracker.isFlyingOrNoGravity() ? velocity : new Vec3(velocity.x, 0.0, velocity.z);
    }

    public static Vec3 predictPosition(BowWeaponHandler.TargetMotionTracker tracker, double ticksAhead) {
        Vec3 interpolatedPos = tracker.getInterpolatedPos();
        if (tracker.disableLead) {
            return interpolatedPos;
        }

        Vec3 velocity = tracker.estimatedVelocity;
        double predictedY = predictVerticalCoordinate(tracker, interpolatedPos, velocity, ticksAhead);
        return new Vec3(
            interpolatedPos.x + velocity.x * ticksAhead,
            predictedY,
            interpolatedPos.z + velocity.z * ticksAhead
        );
    }

    private static double predictVerticalCoordinate(
        BowWeaponHandler.TargetMotionTracker tracker,
        Vec3 interpolatedPos,
        Vec3 velocity,
        double ticksAhead
    ) {
        if (tracker.isFlyingOrNoGravity()) {
            return interpolatedPos.y + velocity.y * ticksAhead;
        }
        if (tracker.airborneTicks > 0) {
            Double arcTick = findJumpArcTick(interpolatedPos.y - tracker.lastGroundY, tracker.ascending);
            if (arcTick != null) {
                return tracker.lastGroundY + sampleJumpArcHeight(arcTick + ticksAhead);
            }
        }
        return interpolatedPos.y;
    }
}
