package zip.nebula.client.feature.rift.sungecko;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class SunGeckoPathSolver {

    private SunGeckoPathSolver() {
    }

    public static boolean hasWalkableLineOfSight(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaMap navGraph,
        Vec3 from,
        Vec3 to,
        SunGeckoArenaNavigator.RouteMode routeMode
    ) {
        double horizDist = WorldUtils.horizontalDistance(from, to);
        if (horizDist < 0.001) {
            return true;
        }
        BlockPos startCell = navGraph.resolveBlockPosNow(from);
        if (startCell == null) {
            return false;
        }
        Vec3 lateralOffset = new Vec3((from.z - to.z) / horizDist * 0.3, 0.0, (to.x - from.x) / horizDist * 0.3);
        double currentHeight = navGraph.resolveBlockPos(startCell);
        List previousCells = sampleCellsAtPoint(navGraph, from, lateralOffset, currentHeight, false);
        int steps = RangesKt.coerceAtLeast((int) (horizDist / 0.35), 1);
        for (int step = 1; step <= steps; step++) {
            Vec3 sampleCenter = from.lerp(to, (double) step / (double) steps);
            List currentCells = sampleCellsAtPoint(navGraph, sampleCenter, lateralOffset, currentHeight, true);
            if (currentCells == null || !isStepWalkable(navigator, navGraph, previousCells, currentCells, currentHeight, routeMode)) {
                return false;
            }
            previousCells = currentCells;
            currentHeight = navGraph.resolveBlockPos((BlockPos) CollectionsKt.first(currentCells));
        }
        return true;
    }

    private static List sampleCellsAtPoint(
        SunGeckoArenaMap navGraph,
        Vec3 center,
        Vec3 lateralOffset,
        double referenceY,
        boolean failOnNull
    ) {
        Vec3[] samples = new Vec3[] { center, center.add(lateralOffset), center.subtract(lateralOffset) };
        List cells = new ArrayList(3);
        for (Vec3 sample : samples) {
            BlockPos resolved = navGraph.resolveBlockPosAlt(sample, referenceY);
            if (resolved == null && failOnNull) {
                return null;
            }
            cells.add(resolved);
        }
        return cells;
    }

    private static boolean isStepWalkable(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaMap navGraph,
        List previousCells,
        List currentCells,
        double previousHeight,
        SunGeckoArenaNavigator.RouteMode routeMode
    ) {
        for (Object item : currentCells) {
            BlockPos cell = (BlockPos) item;
            if (Math.abs(navGraph.resolveBlockPos(cell) - previousHeight) > 0.55 || navigator.isTileBlockedForMode(cell, routeMode)) {
                return false;
            }
        }
        for (Object rawPair : CollectionsKt.zip(currentCells, previousCells)) {
            Pair pair = (Pair) rawPair;
            BlockPos curr = (BlockPos) pair.component1();
            BlockPos prev = (BlockPos) pair.component2();
            if (prev != null && !navGraph.canBlockPosNow(prev, curr)) {
                return false;
            }
        }
        return true;
    }

    public static SunGeckoArenaNavigator.SearchResult runDijkstraSearch(Collection startNodes, Function1 neighborProvider) {
        HashMap distances = new HashMap();
        HashMap parents = new HashMap();
        List visitedNodes = new ArrayList();
        PriorityQueue queue = new PriorityQueue((Comparator) (left, right) -> ComparisonsKt.compareValues(
            ((SunGeckoArenaMap.Edge) left).getCost(),
            ((SunGeckoArenaMap.Edge) right).getCost()
        ));
        for (Object rawPos : startNodes) {
            BlockPos startPos = (BlockPos) rawPos;
            distances.put(startPos, 0.0);
            queue.add(new SunGeckoArenaMap.Edge(startPos, 0.0));
        }
        while (!queue.isEmpty()) {
            SunGeckoArenaMap.Edge current = (SunGeckoArenaMap.Edge) queue.poll();
            BlockPos cell = current.getCellComponent();
            double cost = current.getCostComponent();
            if (cost > ((Number) MapsKt.getValue(distances, cell)).doubleValue()) {
                continue;
            }
            visitedNodes.add(cell);
            relaxNeighbors(cell, cost, (List) neighborProvider.invoke(cell), distances, parents, queue);
        }
        return new SunGeckoArenaNavigator.SearchResult(visitedNodes, distances, parents);
    }

    private static void relaxNeighbors(
        BlockPos fromCell,
        double fromCost,
        List neighborEdges,
        Map distances,
        Map parents,
        PriorityQueue queue
    ) {
        for (Object rawEdge : neighborEdges) {
            SunGeckoArenaMap.Edge edge = (SunGeckoArenaMap.Edge) rawEdge;
            BlockPos nextCell = edge.getCellComponent();
            double candidateCost = fromCost + edge.getCostComponent();
            Double existingCost = (Double) distances.get(nextCell);
            double threshold = existingCost != null ? existingCost : Double.MAX_VALUE;
            if (candidateCost < threshold) {
                distances.put(nextCell, candidateCost);
                parents.put(nextCell, fromCell);
                queue.add(new SunGeckoArenaMap.Edge(nextCell, candidateCost));
            }
        }
    }

    public static SunGeckoArenaNavigator.PathPlan selectBestPath(
        SunGeckoArenaNavigator.SearchResult searchResult,
        BlockPos fallbackPos,
        Function1 goalScorer
    ) {
        BlockPos bestNode = fallbackPos;
        double bestTotalCost = Double.MAX_VALUE;
        for (Object rawNode : searchResult.getVisitedNodes()) {
            BlockPos node = (BlockPos) rawNode;
            double pathCost = ((Number) MapsKt.getValue(searchResult.getDistances(), node)).doubleValue();
            Double goalPenalty = (Double) goalScorer.invoke(node);
            if (goalPenalty != null && pathCost + goalPenalty < bestTotalCost) {
                bestTotalCost = pathCost + goalPenalty;
                bestNode = node;
            }
        }
        List reversedChain = SequencesKt.toList(
            SequencesKt.generateSequence(bestNode, (Function1) pos -> SunGeckoArenaNavigator.lookupParentNode(searchResult, (BlockPos) pos))
        );
        return new SunGeckoArenaNavigator.PathPlan(CollectionsKt.asReversed(reversedChain), bestTotalCost);
    }

    public static List filterNeighborEdges(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaMap navGraph,
        BlockPos origin,
        List extraLeechEdges,
        boolean escapeMode,
        SunGeckoArenaNavigator.RouteMode routeMode,
        BlockPos currentPos
    ) {
        List rawEdges = Objects.equals(currentPos, origin)
            ? CollectionsKt.plus(navGraph.collectItems(currentPos), extraLeechEdges)
            : navGraph.collectItems(currentPos);
        List filtered = new ArrayList();
        for (Object item : rawEdges) {
            SunGeckoArenaMap.Edge adjusted = adjustNeighborEdge(navigator, (SunGeckoArenaMap.Edge) item, escapeMode, routeMode);
            if (adjusted != null) {
                filtered.add(adjusted);
            }
        }
        return filtered;
    }

    private static SunGeckoArenaMap.Edge adjustNeighborEdge(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaMap.Edge edge,
        boolean escapeMode,
        SunGeckoArenaNavigator.RouteMode routeMode
    ) {
        if (escapeMode) {
            if (SunGeckoHelperFeature.INSTANCE.hasBlockPos(edge.getCell())) {
                return new SunGeckoArenaMap.Edge(edge.getCell(), edge.getCost() + 20.0);
            }
            return edge;
        }
        if (navigator.isTileBlockedForMode(edge.getCell(), routeMode)) {
            return null;
        }
        return edge;
    }

    public static List findCandidateLeechSteps(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaMap navGraph,
        BlockPos origin,
        SunGeckoArenaNavigator.RouteMode routeMode,
        Vec3 goalVec,
        List pathNodes,
        SunGeckoArenaNavigator.LeechStep committedStep
    ) {
        if (committedStep != null) {
            SunGeckoArenaNavigator.LeechStep revalidated = evaluateLeechCandidate(
                navigator,
                navGraph,
                origin,
                routeMode,
                committedStep.getDirection(),
                committedStep.getHeightStep()
            );
            if (revalidated != null) {
                return CollectionsKt.listOf(revalidated);
            }
        }
        List candidateYaws = buildCandidateLeechYaws(navGraph, goalVec, pathNodes);
        Vec3 viewVector = MinecraftAccessor.getPlayer().getViewVector(1.0F);
        List acceptedSteps = new ArrayList();
        for (Object rawYaw : candidateYaws) {
            float yaw = ((Number) rawYaw).floatValue();
            appendLeechStepsForYaw(navigator, navGraph, origin, routeMode, yaw, viewVector, acceptedSteps);
        }
        return acceptedSteps;
    }

    private static List buildCandidateLeechYaws(SunGeckoArenaMap navGraph, Vec3 goalVec, List pathNodes) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos lookaheadNode = (BlockPos) CollectionsKt.getOrNull(pathNodes, RangesKt.coerceAtMost(5, pathNodes.size() - 1));
        Vec3 lookaheadVec = lookaheadNode != null ? navGraph.resolvePosition(lookaheadNode) : null;
        List anchorTargets = CollectionsKt.listOfNotNull(new Vec3[] { lookaheadVec, goalVec });
        List yaws = new ArrayList();
        for (Object rawTarget : anchorTargets) {
            Vec3 target = (Vec3) rawTarget;
            if (WorldUtils.horizontalDistance(target, playerPos) <= 1.0) {
                continue;
            }
            float baseYaw = Rotation.COMPANION.resolveRotationSecondary(target, playerPos).getYaw();
            for (Object rawOffset : SunGeckoArenaNavigator.LEECH_YAW_OFFSETS) {
                yaws.add(baseYaw + ((Number) rawOffset).floatValue());
            }
        }
        return yaws;
    }

    private static void appendLeechStepsForYaw(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaMap navGraph,
        BlockPos origin,
        SunGeckoArenaNavigator.RouteMode routeMode,
        float yaw,
        Vec3 viewVector,
        List acceptedSteps
    ) {
        for (Object rawStep : SunGeckoArenaNavigator.LEECH_HEIGHT_STEPS) {
            int heightStep = ((Number) rawStep).intValue();
            float pitch = heightStep == 0 ? 0.0F : -((float) Math.toDegrees(Math.asin(((double) heightStep + 0.5) / 5.0)));
            Vec3 direction = Vec3.directionFromRotation(pitch, yaw);
            if (direction.dot(viewVector) < SunGeckoArenaNavigator.LEECH_VIEW_COS_THRESHOLD) {
                continue;
            }
            SunGeckoArenaNavigator.LeechStep candidate = evaluateLeechCandidate(navigator, navGraph, origin, routeMode, direction, heightStep);
            if (candidate != null && !containsLandingPos(acceptedSteps, candidate.getLandingPos())) {
                acceptedSteps.add(candidate);
            }
        }
    }

    private static boolean containsLandingPos(List steps, BlockPos landingPos) {
        for (Object item : steps) {
            SunGeckoArenaNavigator.LeechStep existing = (SunGeckoArenaNavigator.LeechStep) item;
            if (Objects.equals(existing.getLandingPos(), landingPos)) {
                return true;
            }
        }
        return false;
    }

    public static SunGeckoArenaNavigator.LeechStep evaluateLeechCandidate(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaMap navGraph,
        BlockPos origin,
        SunGeckoArenaNavigator.RouteMode routeMode,
        Vec3 direction,
        int heightStep
    ) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        BlockHitResult blockHit = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE, eyePos, eyePos.add(direction.scale(5.0)), true, false, false, false, null, 120, null
        );
        if (blockHit.getType() != HitResult.Type.MISS) {
            return null;
        }
        HitResult nearHit = RaycastUtil.raycastCombinedDefault(
            RaycastUtil.INSTANCE, eyePos, eyePos.add(direction), 0.0, 0.0, null, false, false, null, 252, null
        );
        if (nearHit instanceof EntityHitResult) {
            return null;
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Vec3 rawLanding = playerPos.add(direction.scale(5.0));
        BlockPos landingNode = navGraph.resolveBlockPosAlt(new Vec3(Math.floor(rawLanding.x) + 0.5, rawLanding.y + 1.0, Math.floor(rawLanding.z) + 0.5));
        if (landingNode == null) {
            return null;
        }
        if (WorldUtils.horizontalDistance(navGraph.resolvePosition(landingNode), playerPos) < 3.0 || navigator.isTileBlockedForMode(landingNode, routeMode)) {
            return null;
        }
        if (heightStep > 0 && navGraph.resolveBlockPos(landingNode) - navGraph.resolveBlockPos(origin) < (double) heightStep - 0.5) {
            return null;
        }
        return new SunGeckoArenaNavigator.LeechStep(direction, landingNode, heightStep);
    }

    public static double computeRangePenalty(
        SunGeckoArenaMap navGraph,
        BlockPos pos,
        Vec3 goalVec,
        ClosedFloatingPointRange range
    ) {
        double horizDist = WorldUtils.horizontalDistance(new Vec3((double) pos.getX() + 0.5, goalVec.y, (double) pos.getZ() + 0.5), goalVec);
        double verticalDelta = Math.abs(navGraph.resolveBlockPos(pos) - goalVec.y);
        double maxBound = ((Number) range.getEndInclusive()).doubleValue();
        double minBound = ((Number) range.getStart()).doubleValue();
        double rangeExcess = RangesKt.coerceAtLeast(horizDist - maxBound, 0.0) + RangesKt.coerceAtLeast(minBound - horizDist, 0.0);
        return 4.0 * rangeExcess + 3.0 * verticalDelta;
    }
}
