package zip.nebula.client.feature.slayer.inferno;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.slayer.BlazeSlayerInfernoSkipper;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
import zip.nebula.client.feature.slayer.InfernoMover;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.MovePriority;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.SpotGoal;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapBatch;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TapCandidate;
import zip.nebula.client.feature.slayer.inferno.InfernoMoveModels.TimedInput;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.world.WorldUtils;

public final class InfernoTapPlanner {

    private InfernoTapPlanner() {
    }

    public static List<TimedInput> buildTimedInputs(
        List<WalkPathExecutor.Controls> controlsList,
        IntRange tickRange,
        boolean groupByTicksFirst
    ) {
        List<TimedInput> result = new ArrayList<>();
        if (groupByTicksFirst) {
            IntIterator it = tickRange.iterator();
            while (it.hasNext()) {
                int ticks = it.nextInt();
                for (WalkPathExecutor.Controls controls : controlsList) {
                    result.add(new TimedInput(controls, ticks));
                }
            }
            return result;
        }
        for (WalkPathExecutor.Controls controls : controlsList) {
            IntIterator it = tickRange.iterator();
            while (it.hasNext()) {
                result.add(new TimedInput(controls, it.nextInt()));
            }
        }
        return result;
    }

    public static TapBatch evaluateTapBatch(
        InfernoMover mover,
        MovePriority priority,
        List<TimedInput> inputs
    ) {
        List<TapCandidate> candidates = new ArrayList<>();
        List<String> failures = new ArrayList<>();
        boolean allowBeamTank = mover.allowsBeamTanking(priority);
        for (TimedInput timedInput : inputs) {
            InfernoMovementSimulator.TapSimulationResult result = InfernoMovementSimulator.INSTANCE.simulateInputTap(
                timedInput.getInput(),
                timedInput.getTicks(),
                priority.isAllowEdge(),
                allowBeamTank
            );
            String failure = result.getOutcome().getFailureReason();
            if (failure == null) {
                candidates.add(new TapCandidate(timedInput, result.getEndPosition(), result.getOutcome().isCrossedBeam()));
            } else {
                failures.add(failure);
            }
        }
        return new TapBatch(candidates, failures);
    }

    public static TapBatch mergeTapBatches(TapBatch first, TapBatch second) {
        return new TapBatch(
            CollectionsKt.plus(first.getCandidates(), second.getCandidates()),
            CollectionsKt.plus(first.getFailures(), second.getFailures())
        );
    }

    public static TapCandidate selectBestCandidate(
        TapBatch batch,
        Function1<TapCandidate, Boolean> filter,
        Function1<TapCandidate, ? extends Comparable<?>> primaryScore,
        Function1<TapCandidate, ? extends Comparable<?>> secondaryScore
    ) {
        List<TapCandidate> matching = new ArrayList<>();
        for (TapCandidate candidate : batch.getCandidates()) {
            if (Boolean.TRUE.equals(filter.invoke(candidate))) {
                matching.add(candidate);
            }
        }
        Comparator<TapCandidate> comparator = (left, right) -> {
            int cmp = Boolean.compare(left.isCrossedBeam(), right.isCrossedBeam());
            if (cmp != 0) {
                return cmp;
            }
            cmp = ComparisonsKt.compareValues(primaryScore.invoke(left), primaryScore.invoke(right));
            if (cmp != 0) {
                return cmp;
            }
            return ComparisonsKt.compareValues(secondaryScore.invoke(left), secondaryScore.invoke(right));
        };
        return CollectionsKt.minWithOrNull(matching, comparator);
    }

    public static TapCandidate planAroundObstacle(
        InfernoMover mover,
        Function1<Vec3, Boolean> goalPredicate,
        Function1<Vec3, Boolean> stepSafetyPredicate,
        Function0<TapBatch> batchSupplier
    ) {
        Vec3 waypoint = InfernoHazardPathfinder.INSTANCE.resolvePosition(mover.getReferenceGroundY(), goalPredicate);
        if (waypoint == null) {
            return null;
        }
        double currentDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), waypoint);
        return selectBestCandidate(
            batchSupplier.invoke(),
            candidate -> Boolean.TRUE.equals(stepSafetyPredicate.invoke(candidate.getEndPosition()))
                && WorldUtils.horizontalDistance(candidate.getEndPosition(), waypoint) < currentDist - 0.5,
            candidate -> 0.0,
            candidate -> WorldUtils.horizontalDistance(candidate.getEndPosition(), waypoint)
        );
    }

    public static List<Vec3> sortEscapeSpots(
        InfernoMover mover,
        List<Vec3> spots,
        Function1<Vec3, ? extends Comparable<?>> tierSelector
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 refPos = mover.getPrimaryReferencePosition();
        LivingEntity focus = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
        double halfWidth = focus != null ? (double) focus.getBbWidth() / 2.0 : 0.3;
        double maxTargetDist = halfWidth + 2.4;

        Comparator<Vec3> comparator = (left, right) -> {
            int leftInRange = WorldUtils.horizontalDistance(left, refPos) <= maxTargetDist ? 0 : 1;
            int rightInRange = WorldUtils.horizontalDistance(right, refPos) <= maxTargetDist ? 0 : 1;
            int cmp = Integer.compare(leftInRange, rightInRange);
            if (cmp != 0) {
                return cmp;
            }
            cmp = ComparisonsKt.compareValues(tierSelector.invoke(left), tierSelector.invoke(right));
            if (cmp != 0) {
                return cmp;
            }
            double leftPlayerDist = WorldUtils.horizontalDistance(left, player.position());
            double rightPlayerDist = WorldUtils.horizontalDistance(right, player.position());
            cmp = Integer.compare(MathKt.roundToInt(leftPlayerDist / 0.5), MathKt.roundToInt(rightPlayerDist / 0.5));
            if (cmp != 0) {
                return cmp;
            }
            cmp = Double.compare(
                PowerOrbAreaTracker.INSTANCE.resolveDistance(left),
                PowerOrbAreaTracker.INSTANCE.resolveDistance(right)
            );
            if (cmp != 0) {
                return cmp;
            }
            return Double.compare(leftPlayerDist, rightPlayerDist);
        };
        return CollectionsKt.sortedWith(spots, comparator);
    }

    public static List<Vec3> collectBurnEscapeSpots(InfernoMover mover) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double upwardBias = player.isInLava() ? 1.0 : 0.0;
        List<Vec3> spots = new ArrayList<>();
        for (Double radius : InfernoMover.BURN_ESCAPE_RADII) {
            spots.addAll(sampleRingSpots(mover, player.position(), radius, upwardBias));
        }
        return spots;
    }

    public static List<Vec3> sampleRingSpots(InfernoMover mover, Vec3 center, double radius, double yOffset) {
        List<Vec3> spots = new ArrayList<>();
        for (int step = 0; step < 8; step++) {
            double radians = Math.toRadians((double) step * 45.0);
            Vec3 resolved = InfernoPlanExecutor.resolveSpotAt(
                mover,
                center.x + Math.cos(radians) * radius,
                center.z + Math.sin(radians) * radius,
                yOffset
            );
            if (resolved != null) {
                spots.add(resolved);
            }
        }
        return spots;
    }

    public static List<Vec3> collectPitEscapeSpots(InfernoMover mover) {
        BlockPos hitBlock = InfernoHazardTracker.INSTANCE.resolveBlockPos(MinecraftAccessor.getPlayer().getBoundingBox());
        if (hitBlock == null) {
            return CollectionsKt.emptyList();
        }
        BlockPos pitCenter = InfernoHazardTracker.INSTANCE.resolveBlockPos(hitBlock.getX(), hitBlock.getZ());
        if (pitCenter == null) {
            pitCenter = hitBlock;
        }
        double centerX = (double) pitCenter.getX() + 0.5;
        double centerZ = (double) pitCenter.getZ() + 0.5;
        List<Pair<Double, Double>> offsets = buildPitOffsets();
        List<Vec3> resolvedSpots = new ArrayList<>();
        for (Pair<Double, Double> offset : offsets) {
            Vec3 spot = InfernoPlanExecutor.resolveSpotAt(
                mover,
                centerX + offset.component1(),
                centerZ + offset.component2(),
                0.0
            );
            if (spot != null) {
                resolvedSpots.add(spot);
            }
        }
        SpotGoal spotGoal = computeNativeSpotGoal(mover, false);
        return sortEscapeSpots(mover, resolvedSpots, vec -> scorePitEscapeTier(spotGoal, centerX, centerZ, vec));
    }

    private static List<Pair<Double, Double>> buildPitOffsets() {
        List<Pair<Double, Double>> offsets = new ArrayList<>();
        for (Double radius : InfernoMover.PIT_CARDINAL_RADII) {
            offsets.add(TuplesKt.to(radius, 0.0));
            offsets.add(TuplesKt.to(-radius, 0.0));
            offsets.add(TuplesKt.to(0.0, radius));
            offsets.add(TuplesKt.to(0.0, -radius));
        }
        offsets.addAll(InfernoMover.PIT_DIAGONAL_OFFSETS);
        return offsets;
    }

    public static int scorePitEscapeTier(SpotGoal spotGoal, double pitX, double pitZ, Vec3 vec) {
        int goalPenalty = (spotGoal != null && spotGoal.holds(vec)) ? 0 : 2;
        double primaryRadius = InfernoMover.PIT_CARDINAL_RADII.get(0);
        int innerPenalty = Math.hypot(vec.x - pitX, vec.z - pitZ) < primaryRadius ? 1 : 0;
        return goalPenalty + innerPenalty;
    }

    public static SpotGoal computeNativeSpotGoal(InfernoMover mover, boolean requireReadyTimer) {
        if (BlazeSlayerInfernoSkipper.INSTANCE.hasVecHolder()) {
            return computeSkipGrappleGoal(mover);
        }
        Map<InfernoBossController.QuaziiKind, Vec3> predictions = InfernoBossController.INSTANCE.getSecondaryEntries();
        InfernoBossController.QuaziiKind targetKind = InfernoBossController.INSTANCE.getSecondaryCount();
        Vec3 targetPos = predictions.get(targetKind);
        Vec3 quaziiPos = predictions.get(InfernoBossController.QuaziiKind.QUAZII);
        Vec3 typhoeusPos = predictions.get(InfernoBossController.QuaziiKind.TYPHOEUS);
        if (targetPos == null || quaziiPos == null || typhoeusPos == null) {
            return null;
        }
        if (requireReadyTimer && !mover.isSpotReady()) {
            return null;
        }
        Double floorY = findDemonFloorY(targetKind, targetPos);
        if (floorY == null) {
            return null;
        }
        AABB hitbox = buildDemonHitbox(targetPos, floorY, targetKind);
        return buildDemonSplitSpotGoal(mover, targetKind, targetPos, quaziiPos, typhoeusPos, hitbox);
    }

    private static SpotGoal buildDemonSplitSpotGoal(
        InfernoMover mover,
        InfernoBossController.QuaziiKind targetKind,
        Vec3 targetPos,
        Vec3 quaziiPos,
        Vec3 typhoeusPos,
        AABB hitbox
    ) {
        Collection<?> walledKinds = InfernoBossController.INSTANCE.getAltEntries();
        if (targetKind != InfernoBossController.QuaziiKind.QUAZII && !walledKinds.contains(targetKind)) {
            Vec3 splitSpot = InfernoBossController.INSTANCE.getSecondaryPosition();
            if (splitSpot == null) {
                return null;
            }
            Vec3 dir = new Vec3(typhoeusPos.x - splitSpot.x, 0.0, typhoeusPos.z - splitSpot.z).normalize();
            return new SpotGoal(
                vec -> distanceOutsideForwardBand(splitSpot, dir, vec),
                vec -> mover.checkDemonSpotSafety(vec, hitbox, quaziiPos),
                "split 2 axis"
            );
        }
        String label = walledKinds.contains(targetKind)
            ? "around the split spot, " + targetKind + " in a wall"
            : "split 1";
        return new SpotGoal(
            vec -> distanceOutsideDemonRing(targetPos, vec),
            vec -> mover.checkDemonSpotSafety(vec, hitbox, quaziiPos),
            label
        );
    }

    public static SpotGoal computeSkipGrappleGoal(InfernoMover mover) {
        Function1<Vec3, Boolean> safeFromRed = InfernoTapPlanner::isSafeFromRedZone;
        Vec3 skipSpot = BlazeSlayerInfernoSkipper.INSTANCE.getVecPrimary();
        if (skipSpot != null) {
            return new SpotGoal(
                vec -> RangesKt.coerceAtLeast(WorldUtils.horizontalDistance(vec, skipSpot) - 0.5, 0.0),
                safeFromRed,
                "demon skip spot"
            );
        }
        LivingEntity frozenBlaze = BlazeSlayerInfernoSkipper.INSTANCE.getEntity();
        if (frozenBlaze == null) {
            return null;
        }
        return new SpotGoal(
            vec -> RangesKt.coerceAtLeast(mover.distanceToEntityBox(frozenBlaze, vec.add(0.0, 1.62, 0.0)) - 3.0, 0.0),
            vec -> Boolean.TRUE.equals(safeFromRed.invoke(vec)) && hasDirectSightToFrozenBlaze(frozenBlaze, vec),
            "in reach and in sight of the frozen blaze"
        );
    }

    public static boolean isSafeFromRedZone(Vec3 vec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        AABB bounds = player.getBoundingBox().move(vec.subtract(player.position()));
        double timestamp = (double) InfernoBossController.INSTANCE.getTimestamp();
        return !InfernoHazardTracker.invokeWithDefaults(
            InfernoHazardTracker.INSTANCE, bounds, bounds, timestamp, timestamp + 60.0, null, 16, null
        );
    }

    public static boolean hasDirectSightToFrozenBlaze(LivingEntity frozenBlaze, Vec3 vec) {
        Vec3 eyePos = vec.add(0.0, 1.62, 0.0);
        AABB box = frozenBlaze.getBoundingBox();
        Vec3 dir = box.getCenter().subtract(eyePos).normalize();
        return AimPointSampler.findBestVisiblePointDefault(box, eyePos, 4.5, dir, frozenBlaze, null, 32, null) != null;
    }

    public static Double findDemonFloorY(InfernoBossController.QuaziiKind kind, Vec3 pos) {
        LivingEntity demon = (LivingEntity) InfernoBossController.INSTANCE.getEntries().get(kind);
        double refY = demon != null ? demon.getY() : pos.y + 3.0;
        return InfernoMovementSimulator.INSTANCE.findStandableFloorY(pos.x, pos.z, refY, 7.0);
    }

    public static AABB buildDemonHitbox(Vec3 pos, double floorY, InfernoBossController.QuaziiKind kind) {
        Pair<Double, Double> size = MapsKt.getValue(InfernoMover.DEMON_HITBOX_SIZES, kind);
        double halfW = size.component1() / 2.0;
        double height = size.component2();
        return new AABB(pos.x - halfW, floorY, pos.z - halfW, pos.x + halfW, floorY + height, pos.z + halfW);
    }

    public static double distanceOutsideDemonRing(Vec3 center, Vec3 vec) {
        double horizDist = WorldUtils.horizontalDistance(vec, center);
        double min = InfernoMover.DEMON_RING_RANGE.getStart().doubleValue();
        double max = InfernoMover.DEMON_RING_RANGE.getEndInclusive().doubleValue();
        return RangesKt.coerceAtLeast(Math.max(min - horizDist, horizDist - max), 0.0);
    }

    public static double distanceOutsideForwardBand(Vec3 origin, Vec3 axisDir, Vec3 point) {
        double forward = (point.x - origin.x) * axisDir.x + (point.z - origin.z) * axisDir.z;
        double lateral = (point.z - origin.z) * axisDir.x - (point.x - origin.x) * axisDir.z;
        double minFwd = InfernoMover.FORWARD_BAND_RANGE.getStart().doubleValue();
        double maxFwd = InfernoMover.FORWARD_BAND_RANGE.getEndInclusive().doubleValue();
        double fwdErr = RangesKt.coerceAtLeast(Math.max(minFwd - forward, forward - maxFwd), 0.0);
        double latErr = RangesKt.coerceAtLeast(Math.abs(lateral) - 1.2, 0.0);
        return Math.hypot(fwdErr, latErr);
    }

    public static String summarizeCounts(Collection<String> reasons) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String reason : reasons) {
            counts.merge(reason, 1, Integer::sum);
        }
        return KotlinStdlib.joinToString(
            counts.entrySet(),
            null,
            null,
            null,
            0,
            null,
            entry -> entry.getKey() + " " + entry.getValue(),
            31
        );
    }
}
