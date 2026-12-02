package zip.nebula.client.feature.miningqol.metaldetector;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;
import zip.nebula.client.feature.miningqol.MetalDetectorMacroFeature;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

final class MetalDetectorPositionPlanner {

    private static final int[] PROBE_RADII = new int[] { 3, 5, 7, 9 };
    private static final int[] COLUMN_OFFSETS = new int[] { 0, 1, -1, 2, -2 };
    private static final int PROBE_ANGLES = 16;

    private MetalDetectorPositionPlanner() {
    }

    static Vec3 findBestAmbiguityProbePosition() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || player.position() == null) {
            return null;
        }
        Vec3 origin = player.position();
        List<?> candidates = MetalDetectorSolver.triangulationEstimate.getItems();
        if (candidates.size() < 2) {
            return null;
        }
        MetalDetectorTriangulator.SearchBounds bounds = DivanChestRepository.INSTANCE.getChestOffsets();
        Vec3 bestPoint = null;
        double bestSpreadScore = scoreCandidateDistanceSeparation(origin, candidates);
        double bestTravelDist = 0.0;
        int originY = (int) Math.floor(origin.y);
        for (int radius : PROBE_RADII) {
            for (int angleStep = 0; angleStep < PROBE_ANGLES; angleStep++) {
                double radians = (double) angleStep * Math.PI / 8.0;
                int probeX = (int) Math.floor(origin.x + Math.cos(radians) * (double) radius);
                int probeZ = (int) Math.floor(origin.z + Math.sin(radians) * (double) radius);
                if (!isWithinHorizontalBounds(probeX, probeZ, bounds)) {
                    continue;
                }
                Vec3 standable = resolveStandableInColumn(probeX, originY, probeZ);
                if (standable == null) {
                    continue;
                }
                double spreadScore = scoreCandidateDistanceSeparation(standable, candidates);
                double travelDist = standable.distanceTo(origin);
                boolean strictlyBetter = spreadScore > bestSpreadScore + 1.0E-9;
                boolean tieCloser = bestPoint != null
                    && spreadScore >= bestSpreadScore - 1.0E-9
                    && travelDist < bestTravelDist;
                if (strictlyBetter || tieCloser) {
                    bestPoint = standable;
                    bestSpreadScore = spreadScore;
                    bestTravelDist = travelDist;
                }
            }
        }
        return bestPoint;
    }

    private static boolean isWithinHorizontalBounds(int x, int z, MetalDetectorTriangulator.SearchBounds bounds) {
        return x >= bounds.getCurrentCounter()
            && x <= bounds.getPrimaryCounter()
            && z >= bounds.getSecondaryCounter()
            && z <= bounds.getCachedCounter();
    }

    static double scoreCandidateDistanceSeparation(Vec3 standPos, List<?> candidates) {
        List<Double> distances = new ArrayList<>(candidates.size());
        for (Object rawPos : candidates) {
            distances.add(MetalDetectorSample.COMPANION.distanceToCandidate(standPos, (BlockPos) rawPos));
        }
        int separatedPairs = 0;
        int totalPairs = 0;
        for (int i = 0; i < distances.size(); i++) {
            for (int j = i + 1; j < distances.size(); j++) {
                totalPairs++;
                if (Math.abs(distances.get(i) - distances.get(j)) > 0.15) {
                    separatedPairs++;
                }
            }
        }
        return totalPairs == 0 ? 0.0 : (double) separatedPairs / (double) totalPairs;
    }

    static Vec3 resolveStandableInColumn(int x, int baseY, int z) {
        for (int dy : COLUMN_OFFSETS) {
            Vec3 standable = resolveStandableAtBlock(new BlockPos(x, baseY + dy, z));
            if (standable != null) {
                return standable;
            }
        }
        return null;
    }

    static Vec3 resolveStandableAtBlock(BlockPos pos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null || !level.isLoaded(pos)) {
            return null;
        }
        BlockState stateAtPos = level.getBlockState(pos);
        VoxelShape shapeAtPos = stateAtPos.getCollisionShape(level, pos);
        Vec3 candidateFeet;
        if (!shapeAtPos.isEmpty()) {
            if (stateAtPos.getBlock() instanceof ChestBlock) {
                return null;
            }
            double topY = (double) pos.getY() + shapeAtPos.max(Axis.Y);
            if (topY - (double) pos.getY() > 0.5) {
                return null;
            }
            candidateFeet = new Vec3((double) pos.getX() + 0.5, topY, (double) pos.getZ() + 0.5);
        } else {
            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            VoxelShape belowShape = belowState.getCollisionShape(level, belowPos);
            if (belowShape.isEmpty() || belowState.getBlock() instanceof ChestBlock) {
                return null;
            }
            double topY = (double) (pos.getY() - 1) + belowShape.max(Axis.Y);
            if (topY < (double) pos.getY()) {
                return null;
            }
            candidateFeet = new Vec3((double) pos.getX() + 0.5, topY, (double) pos.getZ() + 0.5);
        }
        return PathGeometryHelper.INSTANCE.hasStandingClearance(candidateFeet) ? candidateFeet : null;
    }

    static List<Vec3> collectRecentMovementPositions(ArrayDeque<MetalDetectorSolver.DistanceSample> sampleQueue) {
        Double rawPingMs = ServerPingTracker.INSTANCE.getDistancePrimary();
        double pingMs = rawPingMs != null && rawPingMs > 0.0 ? rawPingMs : 150.0;
        long cutoffNanos = System.nanoTime() - (long) ((pingMs + 1200.0) * 1000000.0);
        List<Vec3> windowPositions;
        synchronized (sampleQueue) {
            MetalDetectorSolver.DistanceSample anchorBeforeCutoff = findLatestBeforeCutoff(sampleQueue, cutoffNanos);
            List<Vec3> collected = new ArrayList<>();
            if (anchorBeforeCutoff != null) {
                collected.add(anchorBeforeCutoff.getTargetPosition());
            }
            for (MetalDetectorSolver.DistanceSample sample : sampleQueue) {
                if (sample.getLastTimestamp() > cutoffNanos) {
                    collected.add(sample.getTargetPosition());
                }
            }
            windowPositions = collected;
        }
        if (windowPositions.isEmpty()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            windowPositions = CollectionsKt.listOfNotNull(player != null ? player.position() : null);
        }
        return deduplicatePositions(windowPositions);
    }

    private static MetalDetectorSolver.DistanceSample findLatestBeforeCutoff(
        List<MetalDetectorSolver.DistanceSample> samples,
        long cutoffNanos
    ) {
        ListIterator<MetalDetectorSolver.DistanceSample> it = samples.listIterator(samples.size());
        while (it.hasPrevious()) {
            MetalDetectorSolver.DistanceSample sample = it.previous();
            if (sample.getLastTimestamp() <= cutoffNanos) {
                return sample;
            }
        }
        return null;
    }

    private static List<Vec3> deduplicatePositions(List<Vec3> positions) {
        List<Vec3> unique = new ArrayList<>();
        for (Vec3 candidate : positions) {
            if (!containsNearIdentical(unique, candidate)) {
                unique.add(candidate);
            }
        }
        return unique;
    }

    private static boolean containsNearIdentical(List<Vec3> existing, Vec3 candidate) {
        for (Vec3 point : existing) {
            if (point.distanceToSqr(candidate) < 1.0E-6) {
                return true;
            }
        }
        return false;
    }

    static BlockPos resolveClaimedChestPosition() {
        MetalDetectorSolver.TriangulationEstimate estimate = MetalDetectorSolver.triangulationEstimate;
        if (estimate.isTriangulationEstimate() && estimate.getTargetPos() != null) {
            return estimate.getTargetPos();
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 playerPos = player != null ? player.position() : null;
        BlockPos closestChest = null;
        double bestDistSqr = Double.MAX_VALUE;
        for (BlockPos chestPos : MetalDetectorSolver.orderedSet) {
            double distSqr = playerPos != null ? playerPos.distanceToSqr(WorldUtils.centerOf(chestPos)) : 0.0;
            if (distSqr < bestDistSqr) {
                bestDistSqr = distSqr;
                closestChest = chestPos;
            }
        }
        return closestChest;
    }

    static void renderTreasureHighlight(Render3DEvent event) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        MetalDetectorSolver.TriangulationEstimate estimate = MetalDetectorSolver.triangulationEstimate;
        BlockPos chestPos = estimate.getTargetPos();
        if (!estimate.isTriangulationEstimate() || chestPos == null) {
            return;
        }
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            event,
            new AABB(chestPos),
            ColorUtil.withAlpha(MetalDetectorSolver.HIGHLIGHT_COLOR, 80),
            ColorUtil.withAlpha(MetalDetectorSolver.HIGHLIGHT_COLOR, 190),
            0.0,
            false,
            false,
            8,
            null
        );
        Vec3 center = WorldUtils.centerOf(chestPos);
        if (MetalDetectorMacroFeature.INSTANCE.getShowTracer()) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                center,
                MetalDetectorSolver.HIGHLIGHT_COLOR,
                0.0,
                false,
                12,
                null
            );
        }
        double meters = NebulaRuntime.computeDistance(center.distanceTo(player.position()), 1);
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            event,
            center.add(0.0, 1.5, 0.0),
            NebulaChatLogger.resolveLabelComponent("Treasure \u00a7f" + meters + "m"),
            MetalDetectorSolver.HIGHLIGHT_COLOR,
            false,
            0.0,
            false,
            0.0F,
            null,
            240,
            null
        );
    }
}
