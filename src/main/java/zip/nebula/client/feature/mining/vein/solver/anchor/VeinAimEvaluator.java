package zip.nebula.client.feature.mining.vein.solver.anchor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MiningAimCandidate;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.solver.VeinMiningPlanner;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class VeinAimEvaluator {

    public static final EnumEntries<Direction> DIRECTION_ENTRIES = EnumEntriesKt.enumEntries(Direction.values());
    public static final List<Pair<Double, Double>> EYE_CLUSTER_OFFSETS;
    public static final List<Double> FACE_GRID_OFFSETS;

    static {
        @SuppressWarnings("unchecked")
        Pair<Double, Double>[] eyePairs = new Pair[] {
            TuplesKt.to(0.2, 0.0),
            TuplesKt.to(-0.2, 0.0),
            TuplesKt.to(0.0, 0.2),
            TuplesKt.to(0.0, -0.2)
        };
        EYE_CLUSTER_OFFSETS = CollectionsKt.listOf(eyePairs);
        FACE_GRID_OFFSETS = CollectionsKt.listOf(0.2, 0.35, 0.5, 0.65, 0.8);
    }

    private VeinAimEvaluator() {
    }

    public static Vec3 resolveCenterDirection(BlockPos pos, Vec3 eyePos) {
        return WorldUtils.centerOf(pos).subtract(eyePos).normalize();
    }

    public static Double resolveBestFaceAngle(BlockPos pos, List<Direction> exposedFaces, Vec3 eyePos) {
        Vec3 clampedOnBox = new Vec3(
            RangesKt.coerceIn(eyePos.x, (double) pos.getX(), (double) pos.getX() + 1.0),
            RangesKt.coerceIn(eyePos.y, (double) pos.getY(), (double) pos.getY() + 1.0),
            RangesKt.coerceIn(eyePos.z, (double) pos.getZ(), (double) pos.getZ() + 1.0)
        );
        Double bestAngle = null;
        for (Direction direction : exposedFaces) {
            Vec3 normal = new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
            Vec3 toEye = eyePos.subtract(WorldUtils.centerOf(pos).add(normal.scale(0.5)));
            if (toEye.dot(normal) <= 0.0 || computeAngleDegrees(eyePos, clampedOnBox, normal) > 70.0) {
                continue;
            }
            double angle = Math.toDegrees(Math.acos(RangesKt.coerceIn(toEye.normalize().dot(normal), -1.0, 1.0)));
            bestAngle = bestAngle != null ? Math.min(bestAngle, angle) : angle;
        }
        return bestAngle;
    }

    public static List<Vec3> sampleVisibleFacePoints(BlockPos pos, Vec3 eyePos) {
        List<Vec3> points = new ArrayList<>();
        for (Direction direction : DIRECTION_ENTRIES) {
            Vec3 normal = new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
            Vec3 faceCenter = WorldUtils.centerOf(pos).add(normal.scale(0.5));
            if (eyePos.subtract(faceCenter).dot(normal) <= 0.0) {
                continue;
            }
            appendFaceGridPoints(pos, direction, faceCenter, points);
        }
        return points;
    }

    private static void appendFaceGridPoints(BlockPos pos, Direction direction, Vec3 faceCenter, List<Vec3> points) {
        for (double u : FACE_GRID_OFFSETS) {
            for (double v : FACE_GRID_OFFSETS) {
                Vec3 sample = switch (direction.getAxis()) {
                    case X -> new Vec3(faceCenter.x, (double) pos.getY() + u, (double) pos.getZ() + v);
                    case Y -> new Vec3((double) pos.getX() + u, faceCenter.y, (double) pos.getZ() + v);
                    default -> new Vec3((double) pos.getX() + u, (double) pos.getY() + v, faceCenter.z);
                };
                points.add(sample);
            }
        }
    }

    public static double computeFaceEdgeMargin(BlockHitResult hit, BlockPos pos) {
        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        Pair<Double, Double> uv = switch (hit.getDirection().getAxis()) {
            case X -> TuplesKt.to(local.y, local.z);
            case Y -> TuplesKt.to(local.x, local.z);
            default -> TuplesKt.to(local.x, local.y);
        };
        double u = uv.component1();
        double v = uv.component2();
        return ComparisonsKt.minOf(u, new double[] { 1.0 - u, v, 1.0 - v });
    }

    public static Vec3 resolveApproachFaceNormal(BlockPos pos, Vec3 hitPoint, Vec3 eyePos) {
        Vec3 localHit = hitPoint.subtract(pos.getX(), pos.getY(), pos.getZ());
        Direction bestDir = null;
        double bestDelta = Double.MAX_VALUE;

        for (Direction dir : DIRECTION_ENTRIES) {
            double planeOffset = dir.getAxisDirection() == AxisDirection.POSITIVE ? 1.0 : 0.0;
            double eyeOffset = dir.getAxis().choose(eyePos.x, eyePos.y, eyePos.z)
                - dir.getAxis().choose((double) pos.getX(), (double) pos.getY(), (double) pos.getZ());
            boolean facingEye = planeOffset == 1.0 ? eyeOffset > 1.0 : eyeOffset < 0.0;
            if (!facingEye) {
                continue;
            }
            double delta = Math.abs(dir.getAxis().choose(localHit.x, localHit.y, localHit.z) - planeOffset);
            if (bestDir == null || Double.compare(bestDelta, delta) > 0) {
                bestDir = dir;
                bestDelta = delta;
            }
        }
        Direction chosen = bestDir != null ? bestDir : Direction.UP;
        return new Vec3(chosen.getStepX(), chosen.getStepY(), chosen.getStepZ());
    }

    public static double resolveDistanceForBlockPos(BlockPos pos, Vec3 hitPoint, Vec3 eyePos) {
        return computeAngleDegrees(eyePos, hitPoint, resolveApproachFaceNormal(pos, hitPoint, eyePos));
    }

    public static double computeDirectionAngleDegrees(Vec3 eyePos, Vec3 hitPoint, Direction direction) {
        Vec3 normal = new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
        return computeAngleDegrees(eyePos, hitPoint, normal);
    }

    public static double computeAngleDegrees(Vec3 eyePos, Vec3 hitPoint, Vec3 normal) {
        double dot = RangesKt.coerceIn(eyePos.subtract(hitPoint).normalize().dot(normal), -1.0, 1.0);
        return Math.toDegrees(Math.acos(dot));
    }

    public static double computeHorizontalRangePenalty(Vec3 feetPos, BlockPos blockPos) {
        double horizDist = Math.hypot((double) blockPos.getX() + 0.5 - feetPos.x, (double) blockPos.getZ() + 0.5 - feetPos.z);
        return 200.0 * RangesKt.coerceAtLeast(3.0 - horizDist, 0.0)
            + 150.0 * RangesKt.coerceAtLeast(2.5 - horizDist, 0.0)
            + 200.0 * RangesKt.coerceAtLeast(horizDist - 4.5, 0.0);
    }

    public static double computeExcessAnglePenalty(double angleDegrees) {
        return 2.5 * RangesKt.coerceAtLeast(angleDegrees - 30.0, 0.0);
    }

    public static Vec3 computeHorizontalUnitStep(Vec3 fromFeet, BlockPos toBlock) {
        double dx = (double) toBlock.getX() + 0.5 - fromFeet.x;
        double dz = (double) toBlock.getZ() + 0.5 - fromFeet.z;
        double norm = Math.hypot(dx, dz);
        return norm < 1.0E-6 ? Vec3.ZERO : new Vec3(dx / norm, 0.0, dz / norm);
    }

    public static double computeHorizontalPathLength(
        MiningNavigationGrid grid,
        VeinMiningPlanner.ShortestPathTree tree,
        long targetCell
    ) {
        double total = 0.0;
        long cell = targetCell;
        while (cell != tree.getSourceCell()) {
            long prev = ((Number) MapsKt.getValue(tree.getPredecessors(), cell)).longValue();
            Vec3 curVec = (Vec3) MapsKt.getValue(grid.getStandPositions(), cell);
            Vec3 prevVec = (Vec3) MapsKt.getValue(grid.getStandPositions(), prev);
            total += curVec.subtract(prevVec).horizontalDistance();
            cell = prev;
        }
        return total;
    }

    public static boolean intersectsInflatedObstacle(Vec3 from, Vec3 to, List<?> obstacles) {
        for (Object raw : obstacles) {
            AABB inflated = ((AABB) raw).inflate(0.2);
            if (inflated.contains(from) || inflated.clip(from, to).isPresent()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isEyeClusterClear(Vec3 eyePos, Vec3 hitPoint, List<?> obstacles) {
        if (!isRayClearOfBoxes(eyePos, hitPoint, obstacles)) {
            return false;
        }
        for (Pair<Double, Double> offset : EYE_CLUSTER_OFFSETS) {
            Vec3 sampleEye = eyePos.add(offset.component1(), 0.0, offset.component2());
            if (!isRayClearOfBoxes(sampleEye, hitPoint, obstacles)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isRayClearOfBoxes(Vec3 from, Vec3 to, List<?> obstacles) {
        for (Object raw : obstacles) {
            AABB bounds = (AABB) raw;
            if (bounds.contains(from) || bounds.clip(from, to).isPresent()) {
                return false;
            }
        }
        return true;
    }

    public static MiningAimCandidate resolveAimCandidate(
        Vec3 currentLookDir,
        MouseGcdGrid mouseGcdGrid,
        Set<BlockPos> saturatedSet,
        IntRef fallbackCount,
        double reach,
        List<?> obstacles,
        Set<?> ignoredBlocks,
        Set<BlockPos> obstructedSet,
        IntRef raycastCount,
        double effectiveReach,
        Function2<BlockPos, BlockState, Boolean> ignoreFilter,
        BlockPos targetPos,
        Vec3 eyePos
    ) {
        ObjectRef<BlockHitResult> hitResultRef = new ObjectRef<>();
        IntRef localGridChecks = new IntRef();
        Function1<Rotation, Boolean> rotationProbe = rot -> testGridRotation(
            localGridChecks, raycastCount, eyePos, effectiveReach, ignoreFilter,
            targetPos, obstacles, obstructedSet, reach, ignoredBlocks, hitResultRef, rot
        );

        Rotation seedRotation = Rotation.COMPANION.resolveRotationSecondary(eyePos.add(currentLookDir), eyePos);
        if (mouseGcdGrid != null) {
            MouseGcdGrid.searchBoxGridDefault(
                mouseGcdGrid, new AABB(targetPos), eyePos, seedRotation, new HashSet<>(), 0, rotationProbe, 16, null
            );
        }
        if (hitResultRef.element == null && localGridChecks.element >= 64) {
            saturatedSet.add(targetPos);
        }
        if (hitResultRef.element == null && localGridChecks.element == 0) {
            probeFallbackFaceGrid(targetPos, eyePos, currentLookDir, mouseGcdGrid, rotationProbe);
        }

        BlockHitResult hit = hitResultRef.element;
        if (hit != null) {
            double angle = computeDirectionAngleDegrees(eyePos, hit.getLocation(), hit.getDirection());
            return new MiningAimCandidate(hit.getLocation(), false, angle);
        }
        return tryFallbackDirectAim(
            targetPos, eyePos, reach, obstacles, ignoredBlocks, obstructedSet, fallbackCount
        );
    }

    private static void probeFallbackFaceGrid(
        BlockPos targetPos,
        Vec3 eyePos,
        Vec3 currentLookDir,
        MouseGcdGrid mouseGcdGrid,
        Function1<Rotation, Boolean> rotationProbe
    ) {
        Comparator<Vec3> byAlignment = (a, b) -> ComparisonsKt.compareValues(
            -a.subtract(eyePos).normalize().dot(currentLookDir),
            -b.subtract(eyePos).normalize().dot(currentLookDir)
        );
        List<Vec3> sortedSamples = CollectionsKt.sortedWith(sampleVisibleFacePoints(targetPos, eyePos), byAlignment);
        for (Vec3 samplePoint : sortedSamples) {
            Rotation rawRot = Rotation.COMPANION.resolveRotationSecondary(samplePoint, eyePos);
            Rotation snapped = mouseGcdGrid != null ? mouseGcdGrid.snapRotation(rawRot) : null;
            Rotation probeRot = snapped != null ? snapped : rawRot;
            if (Boolean.TRUE.equals(rotationProbe.invoke(probeRot))) {
                break;
            }
        }
    }

    private static MiningAimCandidate tryFallbackDirectAim(
        BlockPos targetPos,
        Vec3 eyePos,
        double reach,
        List<?> obstacles,
        Set<?> ignoredBlocks,
        Set<BlockPos> obstructedSet,
        IntRef fallbackCount
    ) {
        fallbackCount.element++;
        Vec3 aimPoint = VeinMiningPlanner.INSTANCE.findValidAimPoint(targetPos, eyePos, reach, obstacles, ignoredBlocks);
        if (aimPoint != null && aimPoint.subtract(eyePos).normalize().y <= 0.866) {
            double angle = resolveDistanceForBlockPos(targetPos, aimPoint, eyePos);
            return new MiningAimCandidate(aimPoint, true, angle);
        }
        if (intersectsInflatedObstacle(eyePos, WorldUtils.centerOf(targetPos), obstacles)) {
            obstructedSet.add(targetPos);
        }
        return null;
    }

    public static boolean testGridRotation(
        IntRef localGridChecks,
        IntRef totalRayChecks,
        Vec3 eyePos,
        double effectiveReach,
        Function2<BlockPos, BlockState, Boolean> ignoreFilter,
        BlockPos targetPos,
        List<?> obstacles,
        Set<BlockPos> obstructedSet,
        double reach,
        Set<?> ignoredBlocks,
        ObjectRef<BlockHitResult> hitOut,
        Rotation rotation
    ) {
        localGridChecks.element++;
        totalRayChecks.element++;
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, eyePos, rotation, effectiveReach,
            false, false, false, true, ignoreFilter, 56, null
        );
        if (!RaycastUtil.INSTANCE.didHitBlock(hit, targetPos)
            || computeFaceEdgeMargin(hit, targetPos) < 0.2
            || hit.getLocation().subtract(eyePos).normalize().y > 0.866
            || computeDirectionAngleDegrees(eyePos, hit.getLocation(), hit.getDirection()) > 70.0) {
            return false;
        }
        if (intersectsInflatedObstacle(eyePos, hit.getLocation(), obstacles)) {
            obstructedSet.add(targetPos);
        }
        totalRayChecks.element += 5;
        boolean verified = VeinMiningPlanner.INSTANCE.verifyAimPoint(
            targetPos, eyePos, rotation, reach, obstacles, ignoredBlocks
        ) != null;
        if (verified) {
            hitOut.element = hit;
        }
        return verified;
    }
}
