package zip.nebula.client.feature.dungeonsolvers.terminal.solver;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowBallisticsSolver;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;

public final class ShootTargetsTrajectoryHelper {
    public static final List<Integer> ROW_YS = CollectionsKt.listOf(new Integer[]{130, 128, 126});
    public static final List<BlockPos> TARGET_POSITIONS = buildTargetPositions();

    private ShootTargetsTrajectoryHelper() {
    }

    private static List<BlockPos> buildTargetPositions() {
        List<BlockPos> positions = new ArrayList<>(9);
        int[] xs = new int[]{68, 66, 64};
        for (int rowY : ROW_YS) {
            for (int x : xs) {
                positions.add(new BlockPos(x, rowY, 50));
            }
        }
        return positions;
    }

    public static boolean isOnPlatform(Vec3 pos) {
        return Math.abs(pos.y - 127.0) < 0.5
            && pos.x >= 62.0 && pos.x <= 65.0
            && pos.z >= 34.0 && pos.z <= 37.0;
    }

    public static float computeWallViewDistance(ShootTargetsWallDirection wallDir) {
        Vec3 center = new Vec3(wallDir.getGapX() + 0.5, ROW_YS.get(1) + 0.5, 50.0);
        return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, center, null, 2, null)
            .computeDistance(Rotation.COMPANION.getRotationSecondary());
    }

    public static int findNearestRow(ShootTargetsWallDirection wallDir, List<Integer> candidateRows) {
        if (candidateRows.isEmpty()) {
            throw new NoSuchElementException("No candidate rows available");
        }
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        int bestRow = candidateRows.get(0);
        float bestDistance = Float.MAX_VALUE;
        for (int rowY : candidateRows) {
            Vec3 targetVec = new Vec3(wallDir.getGapX() + 0.5, rowY + 0.5, 50.0);
            float dist = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, targetVec, null, 2, null)
                .computeDistance(currentRot);
            if (Float.compare(dist, bestDistance) < 0) {
                bestDistance = dist;
                bestRow = rowY;
            }
        }
        return bestRow;
    }

    public static BlockPos findNearestLitTarget(List<BlockPos> positions) {
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        BlockPos bestPos = null;
        float bestDistance = Float.MAX_VALUE;
        for (BlockPos pos : positions) {
            if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)) {
                continue;
            }
            float dist = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, Vec3.atCenterOf(pos), null, 2, null)
                .computeDistance(currentRot);
            if (bestPos == null || Float.compare(dist, bestDistance) < 0) {
                bestPos = pos;
                bestDistance = dist;
            }
        }
        return bestPos;
    }

    public static BlockPos findHitLitTarget(Vec3 eyePos, Rotation shotRotation, BowStats bowStats, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)
                && canHitSingleTarget(eyePos, shotRotation, pos, bowStats)) {
                return pos;
            }
        }
        return null;
    }

    public static boolean canHitSingleTarget(Vec3 eyePos, Rotation rotation, BlockPos targetPos, BowStats bowStats) {
        BowTrajectorySolver.MultiTargetHit hit = ShortbowBallisticsSolver.INSTANCE.resolveBallisticsQuery(
            eyePos,
            rotation,
            bowStats,
            CollectionsKt.emptyList(),
            20,
            (Function1) vec -> Boolean.TRUE
        );
        return hit != null && Objects.equals(hit.getHitBlock(), targetPos);
    }

    public static boolean canHitAllTargets(Vec3 eyePos, Rotation rotation, List<BlockPos> targets, BowStats bowStats) {
        Iterable hits = ShortbowBallisticsSolver.INSTANCE.collectItems(
            eyePos,
            rotation,
            bowStats,
            CollectionsKt.emptyList(),
            20,
            (Function1) vec -> Boolean.TRUE
        );
        Set<BlockPos> hitBlocks = new HashSet<>();
        for (Object item : hits) {
            BowTrajectorySolver.MultiTargetHit multiHit = (BowTrajectorySolver.MultiTargetHit) item;
            if (multiHit != null && multiHit.getHitBlock() != null) {
                hitBlocks.add(multiHit.getHitBlock());
            }
        }
        for (BlockPos target : targets) {
            if (!hitBlocks.contains(target)) {
                return false;
            }
        }
        return true;
    }

    public static Rotation resolveSingleTargetRotation(Vec3 eyePos, BlockPos targetPos, BowStats bowStats) {
        ShortbowBallisticsSolver.BallisticsQuery query = new ShortbowBallisticsSolver.BallisticsQuery(
            CollectionsKt.emptyList(),
            (Function1) vec -> Boolean.TRUE,
            (Function1) hit -> Objects.equals(((BowTrajectorySolver.MultiTargetHit) hit).getHitBlock(), targetPos),
            (Function1) hit -> Boolean.FALSE
        );
        return ShortbowBallisticsSolver.INSTANCE.resolveRotation(
            eyePos,
            CollectionsKt.listOf(Vec3.atCenterOf(targetPos)),
            bowStats,
            query
        );
    }

    public static Rotation resolveCachedTerminatorRotation(
        Map<ShootTargetsRowKey, Rotation> cache,
        Vec3 eyePos,
        ShootTargetsWallDirection wallDir,
        int rowY,
        List<BlockPos> openTargets,
        BowStats bowStats
    ) {
        Vec3i quantizedEye = new Vec3i(
            MathKt.roundToInt(eyePos.x * 4.0),
            MathKt.roundToInt(eyePos.y * 4.0),
            MathKt.roundToInt(eyePos.z * 4.0)
        );
        ShootTargetsRowKey key = new ShootTargetsRowKey(quantizedEye, wallDir, rowY, openTargets);
        Rotation cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        Rotation computed = computeTerminatorRotation(eyePos, wallDir, rowY, openTargets, bowStats);
        cache.put(key, computed);
        return computed;
    }

    private static Rotation computeTerminatorRotation(
        Vec3 eyePos,
        ShootTargetsWallDirection wallDir,
        int rowY,
        List<BlockPos> openTargets,
        BowStats bowStats
    ) {
        BowStats.SideArrows sideArrows = bowStats.getSideArrows();
        if (sideArrows == null) {
            return null;
        }

        Vec3 aimPoint = new Vec3(wallDir.getGapX() + 0.5, rowY + 0.5 + sideArrows.getDrop(), 50.0);
        BowTrajectorySolver.AimSolution aimSolution = BowTrajectorySolver.INSTANCE.solveLeadingAim(
            BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(eyePos),
            bowStats.getSpeed(),
            (Function1) time -> aimPoint
        );
        if (aimSolution == null || aimSolution.getRotation() == null) {
            return null;
        }

        Rotation baseRotation = aimSolution.getRotation();
        Set<Long> validSteps = collectValidGridSteps(eyePos, baseRotation, openTargets, bowStats);
        Long bestStep = selectMostStableGridStep(validSteps);
        if (bestStep == null) {
            return null;
        }

        Rotation candidate = baseRotation.copy(
            MouseGcdGrid.COMPANION.unpackYawStep(bestStep) * 0.25F,
            MouseGcdGrid.COMPANION.unpackPitchStep(bestStep) * 0.25F
        );
        MouseGcdGrid gcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
        if (gcdGrid != null) {
            Rotation snapped = MouseGcdGrid.findNearestValidStepDefault(
                gcdGrid,
                candidate,
                0,
                (Function1) rot -> canHitAllTargets(eyePos, (Rotation) rot, openTargets, bowStats),
                2,
                null
            );
            if (snapped != null) {
                return snapped;
            }
        }
        return candidate;
    }

    private static Set<Long> collectValidGridSteps(
        Vec3 eyePos,
        Rotation baseRotation,
        List<BlockPos> openTargets,
        BowStats bowStats
    ) {
        int radius = MathKt.roundToInt(12.0F);
        Set<Long> validSteps = new HashSet<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                if (canHitAllTargets(eyePos, baseRotation.copy(dx * 0.25F, dy * 0.25F), openTargets, bowStats)) {
                    validSteps.add(MouseGcdGrid.COMPANION.packStep(dx, dy));
                }
            }
        }
        return validSteps;
    }

    private static Long selectMostStableGridStep(Set<Long> validSteps) {
        Long bestStep = null;
        int bestNeighbors = -1;
        for (Long packed : validSteps) {
            int yawStep = MouseGcdGrid.COMPANION.unpackYawStep(packed);
            int pitchStep = MouseGcdGrid.COMPANION.unpackPitchStep(packed);
            int neighbors = countValidNeighbors(validSteps, yawStep, pitchStep);
            if (bestStep == null || neighbors > bestNeighbors) {
                bestStep = packed;
                bestNeighbors = neighbors;
            }
        }
        return bestStep;
    }

    private static int countValidNeighbors(Set<Long> validSteps, int yawStep, int pitchStep) {
        int count = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                if (validSteps.contains(MouseGcdGrid.COMPANION.packStep(yawStep + dx, pitchStep + dy))) {
                    count++;
                }
            }
        }
        return count;
    }
}
