package zip.nebula.client.feature.mining.vein.solver.plan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.solver.VeinMiningPlanner;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class VeinGridPathfinder {

    private static final double CARDINAL_STEP_COST = 0.5;
    private static final double DIAGONAL_STEP_COST = 0.707;
    private static final double MAX_STEP_HEIGHT_DELTA = 0.6;

    private VeinGridPathfinder() {
    }

    public static VeinMiningPlanner.ShortestPathTree computeShortestPaths(MiningNavigationGrid grid, long sourceCell) {
        Map<Long, Double> distances = new HashMap<>();
        Map<Long, Long> predecessors = new HashMap<>();
        PriorityQueue<Pair<Double, Long>> queue = new PriorityQueue<>(VeinNavigationGridBuilder.compareCellCost());

        distances.put(sourceCell, 0.0);
        queue.add(TuplesKt.to(0.0, sourceCell));

        while (!queue.isEmpty()) {
            Pair<Double, Long> entry = queue.poll();
            double currentDist = entry.component1();
            long currentCell = entry.component2();
            if (currentDist > distances.get(currentCell)) {
                continue;
            }
            expandShortestPathNeighbors(grid, currentCell, currentDist, distances, predecessors, queue);
        }

        return new VeinMiningPlanner.ShortestPathTree(sourceCell, distances, predecessors);
    }

    private static void expandShortestPathNeighbors(
        MiningNavigationGrid grid,
        long currentCell,
        double currentDist,
        Map<Long, Double> distances,
        Map<Long, Long> predecessors,
        PriorityQueue<Pair<Double, Long>> queue
    ) {
        Map<Pair<Integer, Integer>, Long> cardinalCells = new LinkedHashMap<>();
        List<Pair<Long, Double>> neighbors = new ArrayList<>();

        for (Object rawOffset : VeinMiningPlanner.CARDINAL_OFFSETS) {
            @SuppressWarnings("unchecked")
            Pair<Integer, Integer> offset = (Pair<Integer, Integer>) rawOffset;
            Long neighbor = resolveNeighborCell(grid, currentCell, offset.component1(), offset.component2());
            cardinalCells.put(offset, neighbor);
            if (neighbor != null) {
                neighbors.add(TuplesKt.to(neighbor, CARDINAL_STEP_COST));
            }
        }

        for (Object rawOffset : VeinMiningPlanner.DIAGONAL_OFFSETS) {
            @SuppressWarnings("unchecked")
            Pair<Integer, Integer> offset = (Pair<Integer, Integer>) rawOffset;
            int dx = offset.component1();
            int dz = offset.component2();
            if (cardinalCells.get(TuplesKt.to(dx, 0)) == null || cardinalCells.get(TuplesKt.to(0, dz)) == null) {
                continue;
            }
            Long neighbor = resolveNeighborCell(grid, currentCell, dx, dz);
            if (neighbor != null) {
                neighbors.add(TuplesKt.to(neighbor, DIAGONAL_STEP_COST));
            }
        }

        for (Pair<Long, Double> step : neighbors) {
            long neighborCell = step.component1();
            double stepDist = step.component2();
            double clearance = ((Number) MapsKt.getValue(grid.getClearanceScores(), neighborCell)).doubleValue();
            double nextDist = currentDist + stepDist * (1.0 + RangesKt.coerceAtLeast(1.0 - clearance, 0.0));
            double existing = distances.getOrDefault(neighborCell, Double.MAX_VALUE);
            if (nextDist < existing) {
                distances.put(neighborCell, nextDist);
                predecessors.put(neighborCell, currentCell);
                queue.add(TuplesKt.to(nextDist, neighborCell));
            }
        }
    }

    public static Long resolveNeighborCell(MiningNavigationGrid grid, long cellKey, int dx, int dz) {
        long neighborKey = VeinMiningPlanner.packGridCoords(
            VeinMiningPlanner.unpackGridX(cellKey) + dx,
            VeinMiningPlanner.unpackGridZ(cellKey) + dz
        );
        Vec3 neighborPos = (Vec3) grid.getStandPositions().get(neighborKey);
        if (neighborPos == null) {
            return null;
        }
        Vec3 currentPos = (Vec3) MapsKt.getValue(grid.getStandPositions(), cellKey);
        return Math.abs(neighborPos.y - currentPos.y) <= MAX_STEP_HEIGHT_DELTA ? neighborKey : null;
    }

    public static List<Vec3> reconstructSmoothedPath(
        MiningNavigationGrid grid,
        VeinMiningPlanner.ShortestPathTree tree,
        long targetCell
    ) {
        List<Long> cells = CollectionsKt.asReversed(
            SequencesKt.toList(
                SequencesKt.generateSequence(
                    targetCell,
                    cell -> previousPathCell(tree, KotlinReflectBridge.unboxLong(cell))
                )
            )
        );

        List<Vec3> smoothed = new ArrayList<>();
        int startIdx = 0;
        int lastIdx = CollectionsKt.getLastIndex(cells);
        while (startIdx < lastIdx) {
            int endIdx = startIdx + 1;
            @SuppressWarnings("unchecked")
            List<Vec3> bestSegment = CollectionsKt.listOf((Vec3) MapsKt.getValue(grid.getStandPositions(), cells.get(endIdx)));
            while (endIdx < lastIdx) {
                List<Vec3> candidate = tryStraightenSegment(grid, cells.subList(startIdx, endIdx + 2));
                if (candidate == null) {
                    break;
                }
                endIdx++;
                bestSegment = candidate;
            }
            smoothed.addAll(bestSegment);
            startIdx = endIdx;
        }
        return smoothed;
    }

    public static Long previousPathCell(VeinMiningPlanner.ShortestPathTree tree, long cellKey) {
        if (cellKey == tree.getSourceCell()) {
            return null;
        }
        return (Long) MapsKt.getValue(tree.getPredecessors(), cellKey);
    }

    public static List<Vec3> tryStraightenSegment(MiningNavigationGrid grid, List<?> rawSegmentCells) {
        if (rawSegmentCells.isEmpty()) {
            throw new NoSuchElementException();
        }
        long firstCell = ((Number) CollectionsKt.first(rawSegmentCells)).longValue();
        long lastCell = ((Number) CollectionsKt.last(rawSegmentCells)).longValue();
        Vec3 startVec = (Vec3) MapsKt.getValue(grid.getStandPositions(), firstCell);
        Vec3 endVec = (Vec3) MapsKt.getValue(grid.getStandPositions(), lastCell);
        double minClearance = computeMinimumSegmentClearance(grid, rawSegmentCells);

        int startX = VeinMiningPlanner.unpackGridX(firstCell);
        int startZ = VeinMiningPlanner.unpackGridZ(firstCell);
        int endX = VeinMiningPlanner.unpackGridX(lastCell);
        int endZ = VeinMiningPlanner.unpackGridZ(lastCell);
        return traceSupercoverLine(grid, startVec, endVec, startX, startZ, endX, endZ, minClearance);
    }

    private static double computeMinimumSegmentClearance(MiningNavigationGrid grid, List<?> segmentCells) {
        Iterator<?> it = segmentCells.iterator();
        long first = ((Number) it.next()).longValue();
        double minClearance = ((Number) MapsKt.getValue(grid.getClearanceScores(), first)).doubleValue();
        while (it.hasNext()) {
            long cell = ((Number) it.next()).longValue();
            double clearance = ((Number) MapsKt.getValue(grid.getClearanceScores(), cell)).doubleValue();
            minClearance = Math.min(minClearance, clearance);
        }
        return minClearance;
    }

    private static List<Vec3> traceSupercoverLine(
        MiningNavigationGrid grid,
        Vec3 startVec,
        Vec3 endVec,
        int startX,
        int startZ,
        int endX,
        int endZ,
        double minClearance
    ) {
        int curX = startX;
        int curZ = startZ;
        int totalX = Math.abs(endX - startX);
        int totalZ = Math.abs(endZ - startZ);
        int signX = MathKt.getSign(endX - startX);
        int signZ = MathKt.getSign(endZ - startZ);
        double prevY = startVec.y;
        double spanX = endVec.x - startVec.x;
        double spanZ = endVec.z - startVec.z;
        double spanLenSq = spanX * spanX + spanZ * spanZ;

        List<Vec3> points = new ArrayList<>();
        int stepX = 0;
        int stepZ = 0;
        while (stepX < totalX || stepZ < totalZ) {
            int cross = (1 + 2 * stepX) * totalZ - (1 + 2 * stepZ) * totalX;
            if (cross == 0 && !areDiagonalCornersClear(grid, curX, curZ, signX, signZ, prevY, minClearance)) {
                return null;
            }
            if (cross <= 0) {
                curX += signX;
                stepX++;
            }
            if (cross >= 0) {
                curZ += signZ;
                stepZ++;
            }
            Vec3 stepped = sampleStepCell(grid, curX, curZ, prevY, minClearance);
            if (stepped == null) {
                return null;
            }
            prevY = stepped.y;
            double proj = RangesKt.coerceIn(((stepped.x - startVec.x) * spanX + (stepped.z - startVec.z) * spanZ) / spanLenSq, 0.0, 1.0);
            points.add(new Vec3(startVec.x + spanX * proj, stepped.y, startVec.z + spanZ * proj));
        }
        return points;
    }

    private static boolean areDiagonalCornersClear(
        MiningNavigationGrid grid,
        int curX,
        int curZ,
        int signX,
        int signZ,
        double prevY,
        double minClearance
    ) {
        return sampleStepCell(grid, curX + signX, curZ, prevY, minClearance) != null
            && sampleStepCell(grid, curX, curZ + signZ, prevY, minClearance) != null;
    }

    public static Vec3 sampleStepCell(MiningNavigationGrid grid, int gridX, int gridZ, double prevY, double minClearance) {
        long cellKey = VeinMiningPlanner.packGridCoords(gridX, gridZ);
        Vec3 standPos = (Vec3) grid.getStandPositions().get(cellKey);
        if (standPos == null || Math.abs(standPos.y - prevY) > MAX_STEP_HEIGHT_DELTA) {
            return null;
        }
        double clearance = ((Number) MapsKt.getValue(grid.getClearanceScores(), cellKey)).doubleValue();
        return clearance >= minClearance ? standPos : null;
    }

    public static List<Vec3> findPathFromPosition(MiningNavigationGrid grid, Vec3 currentPos, long targetCell) {
        Long nearestCell = findNearestStandCell(grid, currentPos);
        if (nearestCell == null) {
            return null;
        }
        VeinMiningPlanner.ShortestPathTree tree = computeShortestPaths(grid, nearestCell);
        if (!tree.getDistances().containsKey(targetCell)) {
            return null;
        }
        Vec3 startStand = (Vec3) MapsKt.getValue(grid.getStandPositions(), nearestCell);
        return CollectionsKt.plus(CollectionsKt.listOf(startStand), reconstructSmoothedPath(grid, tree, targetCell));
    }

    private static Long findNearestStandCell(MiningNavigationGrid grid, Vec3 currentPos) {
        int baseX = MathKt.roundToInt(currentPos.x / 0.5);
        int baseZ = MathKt.roundToInt(currentPos.z / 0.5);
        Long bestCell = null;
        double bestDistSq = Double.MAX_VALUE;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                long candidateCell = VeinMiningPlanner.packGridCoords(baseX + dx, baseZ + dz);
                Vec3 standPos = (Vec3) grid.getStandPositions().get(candidateCell);
                if (standPos == null || Math.abs(standPos.y - currentPos.y) > 1.0) {
                    continue;
                }
                double distSq = standPos.distanceToSqr(currentPos);
                if (bestCell == null || Double.compare(bestDistSq, distSq) > 0) {
                    bestCell = candidateCell;
                    bestDistSq = distSq;
                }
            }
        }
        return bestCell;
    }
}
