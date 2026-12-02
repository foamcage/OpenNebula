package zip.nebula.client.feature.autonucleus.temple;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.text.NebulaChatLogger;

/**
 * Bounded A* digging and bridging pathfinder extracted from {@link DiggingStateTasks}.
 */
final class DiggingPathfinder {
    private static final int SEARCH_PADDING = 20;
    private static final int VIEW_SEARCH_LIMIT = 60_000;
    private static final int TARGET_SEARCH_LIMIT = 400_000;

    private DiggingPathfinder() {
    }

    static List<BlockPos> findDiggingPath(
            DiggingState state,
            BlockPos startPos,
            BlockPos targetPos,
            boolean allowBridges
    ) {
        Set<BlockPos> viewObstacles = collectViewObstacles(state, targetPos);
        List<BlockPos> goals = selectGoalPositions(startPos, targetPos, viewObstacles);
        if (goals.isEmpty()) {
            return null;
        }

        List<BlockPos> anchorPoints = CollectionsKt.plus(goals, startPos);
        SearchBounds bounds = computeSearchBounds(anchorPoints);
        double mineWeight = state.secondaryEnabled ? 0.5 : 3.0;
        double bridgeWeight = state.secondaryEnabled ? 0.5 : 8.0;
        int maxIterations = targetPos == null ? VIEW_SEARCH_LIMIT : TARGET_SEARCH_LIMIT;
        SearchConfig config = new SearchConfig(
                mineWeight,
                bridgeWeight,
                maxIterations,
                allowBridges,
                targetPos,
                goals,
                viewObstacles,
                bounds
        );
        return executeSearch(state, startPos, config);
    }

    private static Set<BlockPos> collectViewObstacles(DiggingState state, BlockPos targetPos) {
        if (targetPos != null) {
            return SetsKt.emptySet();
        }
        Set<BlockPos> obstacles = new HashSet<>();
        for (Object item : state.secondaryEntries) {
            BlockPos pos = (BlockPos) item;
            if (DiggingState.COMPANION.matchesBlockPosAlt(pos)) {
                obstacles.add(pos);
            }
        }
        return obstacles;
    }

    private static List<BlockPos> selectGoalPositions(
            BlockPos startPos,
            BlockPos targetPos,
            Set<BlockPos> viewObstacles
    ) {
        if (targetPos != null) {
            return CollectionsKt.listOf(targetPos);
        }
        List<BlockPos> sorted = CollectionsKt.sortedWith(
                viewObstacles,
                (first, second) -> ComparisonsKt.compareValues(
                        first.distManhattan(startPos),
                        second.distManhattan(startPos)
                )
        );
        return CollectionsKt.take(sorted, 16);
    }

    private static SearchBounds computeSearchBounds(List<BlockPos> points) {
        Iterator<BlockPos> it = points.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        BlockPos first = it.next();
        int minX = first.getX();
        int minY = first.getY();
        int minZ = first.getZ();
        int maxX = minX;
        int maxY = minY;
        int maxZ = minZ;
        while (it.hasNext()) {
            BlockPos current = it.next();
            minX = Math.min(minX, current.getX());
            minY = Math.min(minY, current.getY());
            minZ = Math.min(minZ, current.getZ());
            maxX = Math.max(maxX, current.getX());
            maxY = Math.max(maxY, current.getY());
            maxZ = Math.max(maxZ, current.getZ());
        }
        return new SearchBounds(
                minX - SEARCH_PADDING,
                minY - SEARCH_PADDING,
                minZ - SEARCH_PADDING,
                maxX + SEARCH_PADDING,
                maxY + SEARCH_PADDING,
                maxZ + SEARCH_PADDING
        );
    }

    private static List<BlockPos> executeSearch(DiggingState state, BlockPos startPos, SearchConfig config) {
        HashMap<Long, Double> gScores = new HashMap<>();
        HashMap<Long, Long> parentLinks = new HashMap<>();
        PriorityQueue<Pair<BlockPos, Double>> openQueue = new PriorityQueue<>(
                (first, second) -> ComparisonsKt.compareValues(first.getSecond(), second.getSecond())
        );
        Function1<BlockPos, Integer> distanceFn = pos -> DiggingState.resolveCount(config.goals(), pos);
        Function1<BlockPos, Double> heuristicFn = pos -> DiggingState.resolveAmount(distanceFn, config.targetPos(), pos);

        gScores.put(startPos.asLong(), 0.0);
        openQueue.add(TuplesKt.to(startPos, heuristicFn.invoke(startPos)));
        int iterations = 0;
        BlockPos closestPos = startPos;

        while (!openQueue.isEmpty() && iterations++ < config.maxIterations()) {
            Pair<BlockPos, Double> entry = openQueue.poll();
            BlockPos currentPos = entry.component1();
            double queuedScore = entry.component2();
            double currentG = ((Number) MapsKt.getValue(gScores, currentPos.asLong())).doubleValue();
            if (queuedScore > currentG + heuristicFn.invoke(currentPos) + 1.0E-6) {
                continue;
            }
            if (distanceFn.invoke(currentPos) < distanceFn.invoke(closestPos)) {
                closestPos = currentPos;
            }
            if (isGoalReached(currentPos, config.targetPos(), config.viewObstacles())) {
                return reconstructPath(parentLinks, currentPos);
            }
            expandNeighbors(state, currentPos, currentG, config, gScores, parentLinks, openQueue, heuristicFn);
        }

        logNoWayFound(state, config.allowBridges(), iterations, closestPos, distanceFn.invoke(closestPos), config.targetPos());
        return null;
    }

    private static boolean isGoalReached(BlockPos currentPos, BlockPos targetPos, Set<BlockPos> viewObstacles) {
        if (targetPos != null) {
            return Objects.equals(currentPos, targetPos);
        }
        for (Object item : DiggingState.COMPANION.resolveItems(currentPos)) {
            if (viewObstacles.contains((BlockPos) item)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static List<BlockPos> reconstructPath(HashMap<Long, Long> parentLinks, BlockPos goalPos) {
        return CollectionsKt.reversed(
                SequencesKt.toList(
                        SequencesKt.map(
                                SequencesKt.generateSequence(
                                        goalPos.asLong(),
                                        number -> DiggingState.resolveTimestamp(
                                                parentLinks,
                                                KotlinReflectBridge.unboxLong(number)
                                        )
                                ),
                                DiggingState.OfRef.INSTANCE
                        )
                )
        );
    }

    @SuppressWarnings("unchecked")
    private static void expandNeighbors(
            DiggingState state,
            BlockPos currentPos,
            double currentG,
            SearchConfig config,
            HashMap<Long, Double> gScores,
            HashMap<Long, Long> parentLinks,
            PriorityQueue<Pair<BlockPos, Double>> openQueue,
            Function1<BlockPos, Double> heuristicFn
    ) {
        for (Vec3i cardinal : (Iterable<Vec3i>) DiggingState.altItems) {
            for (int dy = 1; dy > -4; dy--) {
                BlockPos nextPos = currentPos.offset(cardinal.getX(), dy, cardinal.getZ());
                tryRelaxNeighbor(
                        state, currentPos, nextPos, dy, currentG,
                        config, gScores, parentLinks, openQueue, heuristicFn
                );
            }
        }
    }

    private static void tryRelaxNeighbor(
            DiggingState state,
            BlockPos currentPos,
            BlockPos nextPos,
            int dy,
            double currentG,
            SearchConfig config,
            HashMap<Long, Double> gScores,
            HashMap<Long, Long> parentLinks,
            PriorityQueue<Pair<BlockPos, Double>> openQueue,
            Function1<BlockPos, Double> heuristicFn
    ) {
        if (!config.bounds().contains(nextPos)
                || state.secondaryTrackedSet.contains(nextPos)
                || state.secondaryEntries.contains(nextPos.below())) {
            return;
        }
        int bridgesNeeded = resolveBridgesNeeded(state, nextPos.below(), dy, config.allowBridges());
        if (bridgesNeeded < 0) {
            return;
        }
        List<?> clearance = DiggingState.COMPANION.resolveItems(currentPos, nextPos);
        if (hasUnbreakableBlock(clearance)) {
            return;
        }
        int extraMines = countNonViewMineableBlocks(state, clearance);
        double stepCost = 1.0
                + (double) Math.abs(dy) * 0.5
                + (double) extraMines * config.mineWeight()
                + (double) bridgesNeeded * config.bridgeWeight();
        double tentativeG = currentG + stepCost;
        Double previousBest = gScores.get(nextPos.asLong());
        double threshold = previousBest != null ? previousBest : Double.MAX_VALUE;
        if (tentativeG < threshold) {
            gScores.put(nextPos.asLong(), tentativeG);
            parentLinks.put(nextPos.asLong(), currentPos.asLong());
            openQueue.add(TuplesKt.to(nextPos, tentativeG + heuristicFn.invoke(nextPos)));
        }
    }

    private static int resolveBridgesNeeded(
            DiggingState state,
            BlockPos supportPos,
            int dy,
            boolean allowBridges
    ) {
        if (BlockStateTableSerializer.INSTANCE.isSolidStandable(DiggingState.COMPANION.resolveBlockState(supportPos))) {
            return 0;
        }
        if (!allowBridges || dy < 0 || !DiggingState.COMPANION.matchesBlockPosFallback(supportPos)) {
            return -1;
        }
        if (dy != 0 && DiggingState.COMPANION.matchesBlockPosExtra(supportPos)) {
            BlockPos lowerSupport = supportPos.below();
            boolean canPillar = DiggingState.COMPANION.matchesBlockPosFallback(lowerSupport)
                    && !state.secondaryEntries.contains(lowerSupport);
            return canPillar ? 2 : -1;
        }
        return 1;
    }

    private static boolean hasUnbreakableBlock(List<?> clearance) {
        for (Object item : clearance) {
            BlockPos pos = (BlockPos) item;
            if (!DiggingState.COMPANION.matchesBlockPos(pos) && !DiggingState.COMPANION.matchesBlockPosAlt(pos)) {
                return true;
            }
        }
        return false;
    }

    private static int countNonViewMineableBlocks(DiggingState state, List<?> clearance) {
        int count = 0;
        for (Object item : clearance) {
            BlockPos pos = (BlockPos) item;
            if (DiggingState.COMPANION.matchesBlockPosAlt(pos) && !state.secondaryEntries.contains(pos)) {
                count++;
            }
        }
        return count;
    }

    private static void logNoWayFound(
            DiggingState state,
            boolean allowBridges,
            int exploredCount,
            BlockPos closestPos,
            int remainingDistance,
            BlockPos targetPos
    ) {
        String bridgeSuffix = allowBridges ? "" : " without bridges";
        String closestText = PowderMacroLogger.INSTANCE.resolveVarGetY(closestPos);
        String targetText = resolveTargetDescription(targetPos);
        NebulaChatLogger.logText(
                state.getStepName(),
                "No way" + bridgeSuffix + ": looked at " + exploredCount + " spots, the closest at "
                        + closestText + ", " + remainingDistance + " blocks short of " + targetText
        );
    }

    private static String resolveTargetDescription(BlockPos targetPos) {
        if (targetPos != null) {
            String formatted = PowderMacroLogger.INSTANCE.resolveVarGetY(targetPos);
            if (formatted != null) {
                return formatted;
            }
        }
        return "the etherwarp's view";
    }

    private record SearchBounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        boolean contains(BlockPos pos) {
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            return x >= this.minX && x <= this.maxX
                    && y >= this.minY && y <= this.maxY
                    && z >= this.minZ && z <= this.maxZ;
        }
    }

    private record SearchConfig(
            double mineWeight,
            double bridgeWeight,
            int maxIterations,
            boolean allowBridges,
            BlockPos targetPos,
            List<BlockPos> goals,
            Set<BlockPos> viewObstacles,
            SearchBounds bounds
    ) {
    }
}
