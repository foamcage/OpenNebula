package zip.nebula.client.feature.mining.vein.solver.plan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.vein.solver.MiningVeinSiteEvaluator;
import zip.nebula.client.feature.mining.vein.solver.VeinMiningPlanner;

public final class VeinNavigationGridBuilder {

    private static final double CARDINAL_STEP_COST = 0.5;
    private static final double DIAGONAL_STEP_COST = 0.707;
    private static final double MAX_GRID_RAW_DISTANCE = 10.0;
    private static final double MAX_STEP_HEIGHT_DELTA = 0.6;

    private VeinNavigationGridBuilder() {
    }

    public static MiningNavigationGrid buildStandGrid(Vec3 originPos, Function2 oreFilter, Function2 standFilter) {
        long originCell = VeinMiningPlanner.INSTANCE.packGridCell(originPos);
        GridBuildState state = new GridBuildState(originCell, oreFilter, standFilter);
        seedOriginCell(state, originPos);

        while (!state.queue.isEmpty()) {
            Pair<Double, Long> current = state.queue.poll();
            double currentCost = current.component1();
            long currentCell = current.component2();
            if (currentCost <= state.weightedCosts.get(currentCell)) {
                expandGridNeighbors(state, currentCell, currentCost);
            }
        }

        return new MiningNavigationGrid(
            originCell,
            state.standPositions,
            state.supportBlocks,
            state.clearanceScores,
            state.discoveredSupportBlocks
        );
    }

    private static void seedOriginCell(GridBuildState state, Vec3 originPos) {
        Pair<BlockPos, Vec3> resolved = resolveStandCell(
            state.surfaceCache,
            state.oreFilter,
            state.standFilter,
            state.discoveredSupportBlocks,
            VeinMiningPlanner.unpackGridX(state.originCell),
            VeinMiningPlanner.unpackGridZ(state.originCell),
            originPos.y
        );
        Vec3 originFeet = resolved != null && resolved.getSecond() != null ? resolved.getSecond() : originPos;
        BlockPos originSupport = resolved != null && resolved.getFirst() != null
            ? resolved.getFirst()
            : BlockPos.containing(originPos.x, originPos.y - 0.01, originPos.z);

        state.standPositions.put(state.originCell, originFeet);
        state.supportBlocks.put(state.originCell, originSupport);
        state.weightedCosts.put(state.originCell, 0.0);
        state.rawDistances.put(state.originCell, 0.0);
        state.clearanceScores.put(state.originCell, measureWallClearance(originFeet, state.isFullBlock));
        state.queue.add(TuplesKt.to(0.0, state.originCell));
    }

    private static void expandGridNeighbors(GridBuildState state, long currentCell, double currentCost) {
        double currentY = state.standPositions.get(currentCell).y;
        int cellX = VeinMiningPlanner.unpackGridX(currentCell);
        int cellZ = VeinMiningPlanner.unpackGridZ(currentCell);

        Map<Pair<Integer, Integer>, Pair<BlockPos, Vec3>> cardinalResolved = new LinkedHashMap<>();
        List<NeighborStep> steps = new ArrayList<>();

        for (Object rawOffset : VeinMiningPlanner.CARDINAL_OFFSETS) {
            @SuppressWarnings("unchecked")
            Pair<Integer, Integer> offset = (Pair<Integer, Integer>) rawOffset;
            Pair<BlockPos, Vec3> resolved = resolveStandCell(
                state.surfaceCache,
                state.oreFilter,
                state.standFilter,
                state.discoveredSupportBlocks,
                cellX + offset.component1(),
                cellZ + offset.component2(),
                currentY
            );
            cardinalResolved.put(offset, resolved);
            if (resolved != null) {
                steps.add(new NeighborStep(offset, resolved, CARDINAL_STEP_COST));
            }
        }

        collectDiagonalSteps(state, cellX, cellZ, currentY, cardinalResolved, steps);
        double baseRawDist = state.rawDistances.get(currentCell);
        for (NeighborStep step : steps) {
            relaxGridNeighbor(state, cellX, cellZ, currentCost, baseRawDist, step);
        }
    }

    private static void collectDiagonalSteps(
        GridBuildState state,
        int cellX,
        int cellZ,
        double currentY,
        Map<Pair<Integer, Integer>, Pair<BlockPos, Vec3>> cardinalResolved,
        List<NeighborStep> steps
    ) {
        for (Object rawOffset : VeinMiningPlanner.DIAGONAL_OFFSETS) {
            @SuppressWarnings("unchecked")
            Pair<Integer, Integer> offset = (Pair<Integer, Integer>) rawOffset;
            int dx = offset.component1();
            int dz = offset.component2();
            if (cardinalResolved.get(TuplesKt.to(dx, 0)) == null || cardinalResolved.get(TuplesKt.to(0, dz)) == null) {
                continue;
            }
            Pair<BlockPos, Vec3> resolved = resolveStandCell(
                state.surfaceCache,
                state.oreFilter,
                state.standFilter,
                state.discoveredSupportBlocks,
                cellX + dx,
                cellZ + dz,
                currentY
            );
            if (resolved != null) {
                steps.add(new NeighborStep(offset, resolved, DIAGONAL_STEP_COST));
            }
        }
    }

    private static void relaxGridNeighbor(
        GridBuildState state,
        int cellX,
        int cellZ,
        double currentCost,
        double baseRawDist,
        NeighborStep step
    ) {
        double nextRawDist = baseRawDist + step.stepDistance();
        if (nextRawDist > MAX_GRID_RAW_DISTANCE) {
            return;
        }
        long neighborCell = VeinMiningPlanner.packGridCoords(
            cellX + step.offset().getFirst(),
            cellZ + step.offset().getSecond()
        );
        Vec3 standVec = step.resolved().component2();
        double clearance = measureWallClearance(standVec, state.isFullBlock);
        double nextCost = currentCost + step.stepDistance() * (1.0 + RangesKt.coerceAtLeast(1.0 - clearance, 0.0));
        if (nextCost >= state.weightedCosts.getOrDefault(neighborCell, Double.MAX_VALUE)) {
            return;
        }
        state.weightedCosts.put(neighborCell, nextCost);
        state.rawDistances.put(neighborCell, nextRawDist);
        state.standPositions.put(neighborCell, standVec);
        state.supportBlocks.put(neighborCell, step.resolved().component1());
        state.clearanceScores.put(neighborCell, clearance);
        state.queue.add(TuplesKt.to(nextCost, neighborCell));
    }

    public static double measureWallClearance(Vec3 feetPos, Function1<BlockPos, Boolean> isFullBlock) {
        double minClearance = 2.0;
        Set<Integer> checkYs = new LinkedHashSet<>();
        checkYs.add((int) Math.floor(feetPos.y + 0.2));
        checkYs.add((int) Math.floor(feetPos.y + 1.0));
        int minX = (int) Math.floor(feetPos.x) - 2;
        int maxX = (int) Math.floor(feetPos.x) + 2;
        int minZ = (int) Math.floor(feetPos.z) - 2;
        int maxZ = (int) Math.floor(feetPos.z) + 2;

        for (int checkY : checkYs) {
            minClearance = scanLayerWallClearance(feetPos, checkY, minX, maxX, minZ, maxZ, isFullBlock, minClearance);
        }
        return minClearance;
    }

    private static double scanLayerWallClearance(
        Vec3 feetPos,
        int checkY,
        int minX,
        int maxX,
        int minZ,
        int maxZ,
        Function1<BlockPos, Boolean> isFullBlock,
        double currentMin
    ) {
        double best = currentMin;
        for (int bx = minX; bx <= maxX; bx++) {
            for (int bz = minZ; bz <= maxZ; bz++) {
                if (!Boolean.TRUE.equals(isFullBlock.invoke(new BlockPos(bx, checkY, bz)))) {
                    continue;
                }
                double dx = Math.max((double) bx - feetPos.x, Math.max(0.0, feetPos.x - (double) (bx + 1)));
                double dz = Math.max((double) bz - feetPos.z, Math.max(0.0, feetPos.z - (double) (bz + 1)));
                best = Math.min(best, Math.hypot(dx, dz));
            }
        }
        return best;
    }

    public static Double cachedStandSurfaceY(Map<BlockPos, Double> cache, Function2 oreFilter, Function2 standFilter, BlockPos pos) {
        if (cache.containsKey(pos)) {
            return cache.get(pos);
        }
        Vec3 standFoot = MiningVeinSiteEvaluator.INSTANCE.resolveStandFootPosition(pos, oreFilter, standFilter);
        Double surfaceY = standFoot != null ? standFoot.y : null;
        cache.put(pos, surfaceY);
        return surfaceY;
    }

    public static Pair<BlockPos, Double> findStandableColumnY(
        Function1<BlockPos, Double> surfaceLookup,
        Set<BlockPos> discoveredSupportBlocks,
        int blockX,
        int blockZ,
        double refY
    ) {
        int baseY = (int) Math.floor(refY);
        int[] candidateYs = new int[] { baseY, baseY - 1, baseY + 1 };
        for (int candidateY : candidateYs) {
            BlockPos pos = new BlockPos(blockX, candidateY, blockZ);
            Double surfaceY = surfaceLookup.invoke(pos);
            if (surfaceY != null && Math.abs(surfaceY - refY) <= MAX_STEP_HEIGHT_DELTA) {
                discoveredSupportBlocks.add(pos);
                return TuplesKt.to(pos, surfaceY);
            }
        }
        return null;
    }

    public static Pair<BlockPos, Vec3> resolveStandCell(
        Map<BlockPos, Double> surfaceCache,
        Function2 oreFilter,
        Function2 standFilter,
        Set<BlockPos> discoveredSupportBlocks,
        int gridX,
        int gridZ,
        double refY
    ) {
        Function1<BlockPos, Double> surfaceLookup = pos -> cachedStandSurfaceY(surfaceCache, oreFilter, standFilter, pos);
        return resolveStandCellWithColumnLookup(
            (bx, bz, y) -> findStandableColumnY(surfaceLookup, discoveredSupportBlocks, bx, bz, y),
            gridX,
            gridZ,
            refY
        );
    }

    public static Pair<BlockPos, Vec3> resolveStandCellWithColumnLookup(
        ColumnLookup columnLookup,
        int gridX,
        int gridZ,
        double refY
    ) {
        double worldX = (double) gridX * 0.5;
        double worldZ = (double) gridZ * 0.5;
        Set<Integer> sampleXs = uniqueBlockPair(worldX);
        Set<Integer> sampleZs = uniqueBlockPair(worldZ);

        List<Pair<BlockPos, Double>> samples = new ArrayList<>(4);
        for (int bx : sampleXs) {
            for (int bz : sampleZs) {
                samples.add(columnLookup.lookup(bx, bz, refY));
            }
        }

        Pair<BlockPos, Double> highest = findHighestSampleReversed(samples);
        if (highest == null) {
            return null;
        }
        double highestY = highest.getSecond();
        if (Math.abs(highestY - refY) > MAX_STEP_HEIGHT_DELTA || hasExcessiveDropOrGap(samples, highestY)) {
            return null;
        }
        return TuplesKt.to(highest.getFirst(), new Vec3(worldX, highestY, worldZ));
    }

    private static Set<Integer> uniqueBlockPair(double coord) {
        Set<Integer> result = new LinkedHashSet<>(2);
        result.add((int) Math.floor(coord - 0.3));
        result.add((int) Math.floor(coord + 0.3));
        return result;
    }

    private static Pair<BlockPos, Double> findHighestSampleReversed(List<Pair<BlockPos, Double>> samples) {
        Pair<BlockPos, Double> best = null;
        double bestY = Double.NEGATIVE_INFINITY;
        for (int i = samples.size() - 1; i >= 0; i--) {
            Pair<BlockPos, Double> sample = samples.get(i);
            double sampleY = sample != null ? sample.getSecond() : Double.NEGATIVE_INFINITY;
            if (best == null && i == samples.size() - 1) {
                best = sample;
                bestY = sampleY;
            } else if (Double.compare(bestY, sampleY) < 0) {
                best = sample;
                bestY = sampleY;
            }
        }
        return best;
    }

    private static boolean hasExcessiveDropOrGap(List<Pair<BlockPos, Double>> samples, double highestY) {
        for (Pair<BlockPos, Double> sample : samples) {
            if (sample == null || highestY - sample.getSecond() > MAX_STEP_HEIGHT_DELTA) {
                return true;
            }
        }
        return false;
    }

    public static boolean cachedIsFullBlock(Map<BlockPos, Boolean> cache, BlockPos pos) {
        Boolean existing = cache.get(pos);
        if (existing != null) {
            return existing;
        }
        boolean full = VeinMiningPlanner.INSTANCE.isFullBlock(pos);
        cache.put(pos, full);
        return full;
    }

    public static Comparator<Pair<Double, Long>> compareCellCost() {
        return (a, b) -> ComparisonsKt.compareValues(a.getFirst(), b.getFirst());
    }

    @FunctionalInterface
    public interface ColumnLookup {
        Pair<BlockPos, Double> lookup(int blockX, int blockZ, double refY);
    }

    private static final class GridBuildState {
        final long originCell;
        final Function2 oreFilter;
        final Function2 standFilter;
        final Map<BlockPos, Double> surfaceCache = new HashMap<>();
        final Map<BlockPos, Boolean> fullBlockCache = new HashMap<>();
        final Set<BlockPos> discoveredSupportBlocks = new HashSet<>();
        final Function1<BlockPos, Boolean> isFullBlock;
        final Map<Long, Vec3> standPositions = new HashMap<>();
        final Map<Long, BlockPos> supportBlocks = new HashMap<>();
        final Map<Long, Double> weightedCosts = new HashMap<>();
        final Map<Long, Double> rawDistances = new HashMap<>();
        final Map<Long, Double> clearanceScores = new HashMap<>();
        final PriorityQueue<Pair<Double, Long>> queue = new PriorityQueue<>(compareCellCost());

        GridBuildState(long originCell, Function2 oreFilter, Function2 standFilter) {
            this.originCell = originCell;
            this.oreFilter = oreFilter;
            this.standFilter = standFilter;
            this.isFullBlock = pos -> cachedIsFullBlock(this.fullBlockCache, pos);
        }
    }

    private record NeighborStep(Pair<Integer, Integer> offset, Pair<BlockPos, Vec3> resolved, double stepDistance) {
    }
}
