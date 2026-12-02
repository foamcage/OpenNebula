package zip.nebula.client.feature.rift.sungecko;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.ClosedFloatingPointRange;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class SunGeckoArenaNavigator {

    public static final SunGeckoArenaNavigator INSTANCE = new SunGeckoArenaNavigator();

    public static List currentPath = CollectionsKt.emptyList();

    public static Vec3 currentMoveTarget;

    public static int remainingSteps;

    public static Vec3 pendingLeechDirection;

    public static SunGeckoArenaNavigator.LeechStep plannedLeechStep;

    public static SunGeckoArenaNavigator.LeechStep committedLeechStep;

    public static SunGeckoArenaNavigator.PlanKey lastPlanKey;

    public static Vec3 lastGoalPos = Vec3.ZERO;

    public static int replanCooldownTicks;

    public static SunGeckoArenaNavigator.CostsKey lastCostsKey;

    public static int costsCacheAgeTicks;

    public static Map cachedCostsMap = MapsKt.emptyMap();

    public static SunGeckoArenaNavigator.ExitsKey lastExitsKey;

    public static Map cachedExitDistances = MapsKt.emptyMap();

    public static final double LEECH_VIEW_COS_THRESHOLD = Math.cos(Math.toRadians(35.0));

    public static final List LEECH_YAW_OFFSETS;

    public static final List LEECH_HEIGHT_STEPS;

    static {
        LEECH_YAW_OFFSETS = CollectionsKt.listOf(new Float[] { -10.0F, 0.0F, 10.0F });
        LEECH_HEIGHT_STEPS = CollectionsKt.listOf(new Integer[] { 0, 1, 2, 3, 4 });
    }

    public static Map getReachableCostsDefault(
        SunGeckoArenaNavigator navigator,
        SunGeckoArenaNavigator.RouteMode routeMode,
        int mask,
        Object marker
    ) {
        if ((mask & 1) != 0) {
            routeMode = SunGeckoArenaNavigator.RouteMode.SAFE;
        }
        return navigator.getReachableCosts(routeMode);
    }

    public static final Double scoreCandidateTile(
        BlockPos playerPos,
        Function2 scorer,
        Vec3 goalVec,
        ClosedFloatingPointRange range,
        BlockPos candidatePos
    ) {
        if (!INSTANCE.isCandidateTileUsable(candidatePos, playerPos)) {
            return null;
        }
        double penalty = SunGeckoPathSolver.computeRangePenalty(INSTANCE.getArenaNavGraph(), candidatePos, goalVec, range);
        return (Double) scorer.invoke(candidatePos, penalty);
    }

    public static final Double scoreClearEscapeTile(BlockPos pos) {
        return INSTANCE.isTileCompletelyClear(pos) ? 0.0 : null;
    }

    public static boolean isTileDangerousDefault(
        SunGeckoArenaNavigator navigator,
        BlockPos pos,
        int marginTicks,
        int mask,
        Object marker
    ) {
        if ((mask & 2) != 0) {
            marginTicks = 0;
        }
        return navigator.isTileDangerous(pos, marginTicks);
    }

    public static final BlockPos lookupParentNode(SunGeckoArenaNavigator.SearchResult searchResult, BlockPos pos) {
        return (BlockPos) searchResult.getParents().get(pos);
    }

    public static final List resolveFilteredNeighbors(
        BlockPos origin,
        List extraLeechEdges,
        boolean escapeMode,
        SunGeckoArenaNavigator.RouteMode routeMode,
        BlockPos currentPos
    ) {
        return SunGeckoPathSolver.filterNeighborEdges(
            INSTANCE,
            INSTANCE.getArenaNavGraph(),
            origin,
            extraLeechEdges,
            escapeMode,
            routeMode,
            currentPos
        );
    }

    public static void moveToTargetRangeDefault(
        SunGeckoArenaNavigator navigator,
        Vec3 targetVec,
        ClosedFloatingPointRange range,
        SunGeckoArenaNavigator.RouteMode routeMode,
        boolean sprint,
        Function2 scorer,
        int mask,
        Object marker
    ) {
        if ((mask & 4) != 0) {
            routeMode = SunGeckoArenaNavigator.RouteMode.SAFE;
        }
        if ((mask & 8) != 0) {
            sprint = false;
        }
        if ((mask & 16) != 0) {
            scorer = (pos, number) -> SunGeckoArenaNavigator.identityTileScore((BlockPos) pos, KotlinReflectBridge.unboxDouble(number));
        }
        navigator.moveToTargetRange(targetVec, range, routeMode, sprint, scorer);
    }

    public static final double identityTileScore(BlockPos pos, double baseScore) {
        return baseScore;
    }

    public static final List getReverseGraphNeighbors(BlockPos pos) {
        List neighbors = (List) INSTANCE.getArenaNavGraph().getActiveEntriesByKey().get(pos);
        return neighbors != null ? neighbors : CollectionsKt.emptyList();
    }

    public static void stopMovementDefault(SunGeckoArenaNavigator navigator, boolean jump, Vec3 leechDirection, int mask, Object marker) {
        if ((mask & 1) != 0) {
            jump = false;
        }
        if ((mask & 2) != 0) {
            leechDirection = null;
        }
        navigator.stopMovement(jump, leechDirection);
    }

    public final boolean hasWalkableLineOfSight(Vec3 from, Vec3 to, SunGeckoArenaNavigator.RouteMode routeMode) {
        return SunGeckoPathSolver.hasWalkableLineOfSight(this, this.getArenaNavGraph(), from, to, routeMode);
    }

    public final int getRemainingSteps() {
        return remainingSteps;
    }

    public final Vec3 getCurrentMoveTarget() {
        return currentMoveTarget;
    }

    public final Vec3 getPendingLeechDirection() {
        return pendingLeechDirection;
    }

    public final List getCurrentPath() {
        return currentPath;
    }

    public final BlockPos getPlayerArenaNode() {
        return this.getArenaNavGraph().resolveBlockPosNow(MinecraftAccessor.getPlayer().position());
    }

    public final Integer findAspectOfTheLeechSlot() {
        return SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_LEECH" });
    }

    public final boolean canUseAspectOfTheLeech() {
        return ActionBarStatsParser.INSTANCE.getFallbackCount() >= 80 && this.findAspectOfTheLeechSlot() != null;
    }

    public final boolean isTileCompletelyClear(BlockPos pos) {
        return this.getHazardsAtTile(pos).isEmpty() && !SunGeckoHelperFeature.INSTANCE.hasBlockPos(pos);
    }

    public final boolean isTileSafeWithMargin(BlockPos pos) {
        return !this.isTileDangerous(pos, 30);
    }

    public final boolean isTileDangerous(BlockPos pos, int marginTicks) {
        return SunGeckoHelperFeature.INSTANCE.hasBlockPos(pos) || this.willHazardExpireSoon(pos, marginTicks);
    }

    public final boolean isHazardImminent(BlockPos pos) {
        return this.willHazardExpireSoon(pos, 30);
    }

    public final void clearCommittedLeech() {
        committedLeechStep = null;
        replanCooldownTicks = 0;
    }

    public final void resetNavigationState() {
        this.clearActivePath();
        lastPlanKey = null;
        lastGoalPos = Vec3.ZERO;
        replanCooldownTicks = 0;
        lastCostsKey = null;
        lastExitsKey = null;
        MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
    }

    public final void stopMovement(boolean jump, Vec3 leechDirection) {
        this.clearActivePath();
        pendingLeechDirection = leechDirection;
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, false, false, false, false, jump, null, false, 32, null
        );
    }

    public final void holdForwardMovement(boolean jump, boolean sprint) {
        this.clearActivePath();
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, true, false, false, false, jump, null, sprint, 32, null
        );
    }

    public final void moveToTargetRange(
        Vec3 targetVec,
        ClosedFloatingPointRange range,
        SunGeckoArenaNavigator.RouteMode routeMode,
        boolean sprint,
        Function2 scorer
    ) {
        BlockPos playerNode = this.getPlayerArenaNode();
        this.navigateTowards(
            targetVec,
            routeMode,
            sprint,
            pos -> SunGeckoArenaNavigator.scoreCandidateTile(playerNode, scorer, targetVec, range, (BlockPos) pos)
        );
    }

    public final void escapeToClearTile(BlockPos currentNode) {
        this.navigateTowards(
            this.getArenaNavGraph().resolvePosition(currentNode),
            SunGeckoArenaNavigator.RouteMode.ESCAPE,
            true,
            pos -> SunGeckoArenaNavigator.scoreClearEscapeTile((BlockPos) pos)
        );
    }

    public final Map getReachableCosts(SunGeckoArenaNavigator.RouteMode routeMode) {
        BlockPos playerNode = this.getPlayerArenaNode();
        if (playerNode == null) {
            return MapsKt.emptyMap();
        }
        SunGeckoArenaNavigator.CostsKey costsKey = new SunGeckoArenaNavigator.CostsKey(playerNode, routeMode, this.getActiveHazardZones());
        if (Objects.equals(costsKey, lastCostsKey)) {
            costsCacheAgeTicks++;
            if (costsCacheAgeTicks <= 10) {
                return cachedCostsMap;
            }
        }
        lastCostsKey = costsKey;
        costsCacheAgeTicks = 0;
        cachedCostsMap = this.searchFromTile(playerNode, routeMode, CollectionsKt.emptyList()).getDistances();
        return cachedCostsMap;
    }

    boolean isTileBlockedForMode(BlockPos pos, SunGeckoArenaNavigator.RouteMode routeMode) {
        return switch (routeMode) {
            case SAFE -> isTileDangerousDefault(this, pos, 0, 2, null);
            case CLEAR -> !this.isTileCompletelyClear(pos);
            case ESCAPE -> SunGeckoHelperFeature.INSTANCE.hasBlockPos(pos);
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    private void navigateTowards(Vec3 goalVec, SunGeckoArenaNavigator.RouteMode routeMode, boolean sprint, Function1 goalScorer) {
        BlockPos playerNode = this.getPlayerArenaNode();
        if (playerNode == null) {
            stopMovementDefault(this, false, null, 3, null);
            return;
        }
        this.refreshPathIfNeeded(playerNode, routeMode, goalVec, goalScorer);
        int currentIndex = currentPath.indexOf(playerNode);
        List lookaheadSlice = currentPath.subList(currentIndex + 1, Math.min(currentPath.size(), currentIndex + 9));
        BlockPos immediateNext = (BlockPos) CollectionsKt.firstOrNull(lookaheadSlice);
        if (immediateNext == null) {
            stopMovementDefault(this, false, null, 3, null);
            return;
        }
        pendingLeechDirection = currentIndex == 0 && plannedLeechStep != null ? plannedLeechStep.getDirection() : null;
        this.applyPathMovement(currentIndex, immediateNext, lookaheadSlice, routeMode, sprint);
    }

    private void refreshPathIfNeeded(
        BlockPos playerNode,
        SunGeckoArenaNavigator.RouteMode routeMode,
        Vec3 goalVec,
        Function1 goalScorer
    ) {
        SunGeckoArenaNavigator.PlanKey planKey = new SunGeckoArenaNavigator.PlanKey(
            routeMode,
            this.getActiveHazardZones(),
            this.canUseAspectOfTheLeech()
        );
        replanCooldownTicks--;
        if (replanCooldownTicks <= 0 || !currentPath.contains(playerNode) || !Objects.equals(planKey, lastPlanKey) || lastGoalPos.distanceTo(goalVec) > 1.5) {
            replanCooldownTicks = 10;
            lastPlanKey = planKey;
            lastGoalPos = goalVec;
            this.recomputePath(playerNode, routeMode, goalVec, goalScorer);
        }
    }

    private void applyPathMovement(
        int currentIndex,
        BlockPos immediateNext,
        List lookaheadSlice,
        SunGeckoArenaNavigator.RouteMode routeMode,
        boolean sprint
    ) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        SunGeckoArenaMap navGraph = this.getArenaNavGraph();
        BlockPos smoothTarget = this.findFurthestVisibleStep(playerPos, lookaheadSlice, routeMode);
        BlockPos targetNode = smoothTarget != null ? smoothTarget : immediateNext;
        Vec3 targetVec = navGraph.resolvePosition(targetNode);
        currentMoveTarget = targetVec;
        remainingSteps = currentPath.size() - currentIndex - 1;
        boolean shouldJump = MinecraftAccessor.getPlayer().onGround()
            && navGraph.resolveBlockPos(immediateNext) - playerPos.y > 0.6
            && WorldUtils.horizontalDistance(playerPos, navGraph.resolvePosition(immediateNext)) < 1.3;
        float yaw = Rotation.COMPANION.resolveRotationSecondary(targetVec, playerPos).getYaw();
        MovementController.moveAlongYawDefault(
            MovementController.INSTANCE,
            yaw,
            MinecraftAccessor.getPlayer().getYRot(),
            shouldJump,
            false,
            sprint || currentPath.size() - currentIndex > 5,
            8,
            null
        );
    }

    private BlockPos findFurthestVisibleStep(Vec3 playerPos, List lookaheadSlice, SunGeckoArenaNavigator.RouteMode routeMode) {
        SunGeckoArenaMap navGraph = this.getArenaNavGraph();
        ListIterator iterator = lookaheadSlice.listIterator(lookaheadSlice.size());
        while (iterator.hasPrevious()) {
            BlockPos step = (BlockPos) iterator.previous();
            if (this.hasWalkableLineOfSight(playerPos, navGraph.resolvePosition(step), routeMode)) {
                return step;
            }
        }
        return null;
    }

    private void recomputePath(
        BlockPos playerNode,
        SunGeckoArenaNavigator.RouteMode routeMode,
        Vec3 goalVec,
        Function1 goalScorer
    ) {
        SunGeckoArenaNavigator.PathPlan walkPlan = SunGeckoPathSolver.selectBestPath(
            this.searchFromTile(playerNode, routeMode, CollectionsKt.emptyList()),
            playerNode,
            goalScorer
        );
        List leechCandidates = this.canUseAspectOfTheLeech() && walkPlan.getTotalCost() >= 10.0
            ? SunGeckoPathSolver.findCandidateLeechSteps(
                this,
                this.getArenaNavGraph(),
                playerNode,
                routeMode,
                goalVec,
                walkPlan.getNodes(),
                committedLeechStep
            )
            : CollectionsKt.emptyList();
        SunGeckoArenaNavigator.PathPlan chosenPlan = walkPlan;
        if (!leechCandidates.isEmpty()) {
            SunGeckoArenaNavigator.PathPlan leechPlan = SunGeckoPathSolver.selectBestPath(
                this.searchFromTile(playerNode, routeMode, leechCandidates),
                playerNode,
                goalScorer
            );
            if (leechPlan.getTotalCost() < walkPlan.getTotalCost()) {
                chosenPlan = leechPlan;
            }
        }
        currentPath = chosenPlan.getNodes();
        plannedLeechStep = findMatchingLeechStep(leechCandidates, (BlockPos) CollectionsKt.getOrNull(currentPath, 1));
        committedLeechStep = plannedLeechStep;
    }

    private static SunGeckoArenaNavigator.LeechStep findMatchingLeechStep(List candidates, BlockPos firstStepNode) {
        if (firstStepNode == null) {
            return null;
        }
        for (Object item : candidates) {
            SunGeckoArenaNavigator.LeechStep step = (SunGeckoArenaNavigator.LeechStep) item;
            if (Objects.equals(step.getLandingPos(), firstStepNode)) {
                return step;
            }
        }
        return null;
    }

    private SunGeckoArenaNavigator.SearchResult searchFromTile(
        BlockPos origin,
        SunGeckoArenaNavigator.RouteMode routeMode,
        List leechCandidates
    ) {
        boolean escapeMode = routeMode == SunGeckoArenaNavigator.RouteMode.ESCAPE;
        Collection extraEdges = new ArrayList(CollectionsKt.collectionSizeOrDefault(leechCandidates, 10));
        for (Object item : leechCandidates) {
            SunGeckoArenaNavigator.LeechStep step = (SunGeckoArenaNavigator.LeechStep) item;
            extraEdges.add(new SunGeckoArenaMap.Edge(step.getLandingPos(), 2.0));
        }
        List leechEdgeList = (List) extraEdges;
        return SunGeckoPathSolver.runDijkstraSearch(
            CollectionsKt.listOf(origin),
            pos -> SunGeckoArenaNavigator.resolveFilteredNeighbors(origin, leechEdgeList, escapeMode, routeMode, (BlockPos) pos)
        );
    }

    private boolean willHazardExpireSoon(BlockPos pos, int marginTicks) {
        List hazards = this.getHazardsAtTile(pos);
        if (hazards.isEmpty()) {
            return false;
        }
        long gameTime = MinecraftAccessor.getLevel().getGameTime();
        double requiredTicks = this.estimateEscapeTicks(pos) + 25.0 + (double) marginTicks;
        for (Object item : hazards) {
            SunGeckoHelperFeature.HazardZoneBox box = (SunGeckoHelperFeature.HazardZoneBox) item;
            if ((double) (box.getLastTimestamp() - gameTime) <= requiredTicks) {
                return true;
            }
        }
        return false;
    }

    private double estimateEscapeTicks(BlockPos pos) {
        SunGeckoArenaMap navGraph = this.getArenaNavGraph();
        SunGeckoArenaNavigator.ExitsKey exitsKey = new SunGeckoArenaNavigator.ExitsKey(navGraph, this.getActiveHazardZones());
        if (!Objects.equals(exitsKey, lastExitsKey)) {
            lastExitsKey = exitsKey;
            List clearTiles = new ArrayList();
            for (Object item : navGraph.getTrackedSet()) {
                BlockPos cell = (BlockPos) item;
                if (this.isTileCompletelyClear(cell)) {
                    clearTiles.add(cell);
                }
            }
            cachedExitDistances = SunGeckoPathSolver.runDijkstraSearch(
                clearTiles,
                node -> SunGeckoArenaNavigator.getReverseGraphNeighbors((BlockPos) node)
            ).getDistances();
        }
        Double distance = (Double) cachedExitDistances.get(pos);
        return distance != null ? distance / 0.2 : Double.MAX_VALUE;
    }

    private boolean isCandidateTileUsable(BlockPos candidatePos, BlockPos playerPos) {
        if (Objects.equals(candidatePos, playerPos)) {
            return !isTileDangerousDefault(this, candidatePos, 0, 2, null);
        }
        return this.isTileSafeWithMargin(candidatePos);
    }

    private List getActiveHazardZones() {
        return SunGeckoCombatController.INSTANCE.hasGeckoCombat()
            ? CollectionsKt.emptyList()
            : SunGeckoHelperFeature.INSTANCE.getActiveItems();
    }

    private List getHazardsAtTile(BlockPos pos) {
        return SunGeckoCombatController.INSTANCE.hasGeckoCombat()
            ? CollectionsKt.emptyList()
            : SunGeckoHelperFeature.INSTANCE.collectItems(pos);
    }

    private void clearActivePath() {
        currentPath = CollectionsKt.emptyList();
        currentMoveTarget = null;
        remainingSteps = 0;
        pendingLeechDirection = null;
        plannedLeechStep = null;
        committedLeechStep = null;
    }

    private SunGeckoArenaMap getArenaNavGraph() {
        return SunGeckoHelperFeature.INSTANCE.getSunGeckoArenaMap();
    }

    public record PlanKey(SunGeckoArenaNavigator.RouteMode route, List zones, boolean canLeech) {
        public SunGeckoArenaNavigator.RouteMode getRoute() {
            return this.route;
        }

        public List getZones() {
            return this.zones;
        }

        public boolean isCanLeech() {
            return this.canLeech;
        }
    }

    public record LeechStep(Vec3 direction, BlockPos landingPos, int heightStep) {
        public Vec3 getDirection() {
            return this.direction;
        }

        public BlockPos getLandingPos() {
            return this.landingPos;
        }

        public int getHeightStep() {
            return this.heightStep;
        }
    }

    public record PathPlan(List nodes, double totalCost) {
        public List getNodes() {
            return this.nodes;
        }

        public double getTotalCost() {
            return this.totalCost;
        }
    }

    public enum RouteMode {
        SAFE,
        CLEAR,
        ESCAPE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record CostsKey(BlockPos from, SunGeckoArenaNavigator.RouteMode route, List zones) {
        public BlockPos getFrom() {
            return this.from;
        }

        public SunGeckoArenaNavigator.RouteMode getRoute() {
            return this.route;
        }

        public List getZones() {
            return this.zones;
        }
    }

    public record ExitsKey(SunGeckoArenaMap room, List zones) {
        public SunGeckoArenaMap getRoom() {
            return this.room;
        }

        public List getZones() {
            return this.zones;
        }
    }

    public record SearchResult(List visitedNodes, Map distances, Map parents) {
        public List getVisitedNodes() {
            return this.visitedNodes;
        }

        public Map getDistances() {
            return this.distances;
        }

        public Map getParents() {
            return this.parents;
        }
    }
}
