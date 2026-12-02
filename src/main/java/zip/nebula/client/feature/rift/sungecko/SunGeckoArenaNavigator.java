package zip.nebula.client.feature.rift.sungecko;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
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


    private void navigateTowards(Vec3 vec, SunGeckoArenaNavigator.RouteMode routeMode, boolean flag, Function1 callback) {
        Object obj = null;
        BlockPos playerArenaNode = this.getPlayerArenaNode();
        if (playerArenaNode == null) {
            stopMovementDefault(this, false, null, 3, null);
        } else {
            BlockPos pos = playerArenaNode;
            SunGeckoArenaNavigator.PlanKey planKey = new SunGeckoArenaNavigator.PlanKey(routeMode, this.getActiveHazardZones(), this.canUseAspectOfTheLeech());
            replanCooldownTicks += -1;
            if (replanCooldownTicks <= 0 || !currentPath.contains(pos) || !Objects.equals(planKey, lastPlanKey) || lastGoalPos.distanceTo(vec) > 1.5) {
                replanCooldownTicks = 10;
                lastPlanKey = planKey;
                lastGoalPos = vec;
                this.recomputePath(pos, routeMode, vec, callback);
            }
            int idx = currentPath.indexOf(pos);
            List list = currentPath.subList(idx + 1, Math.min(currentPath.size(), idx + 1 + 8));
            playerArenaNode = (BlockPos) CollectionsKt.firstOrNull(list);
            if (playerArenaNode == null) {
                stopMovementDefault(this, false, null, 3, null);
            } else {
                BlockPos pos2;
                label92: {
                    pos2 = playerArenaNode;
                    if (plannedLeechStep != null) {
                        SunGeckoArenaNavigator.LeechStep leechStep = plannedLeechStep;
                        SunGeckoArenaNavigator.LeechStep leechStep2 = idx == 0 ? leechStep : null;
                        if ((idx == 0 ? leechStep : null) != null) {
                            obj = leechStep2.getDirection();
                            break label92;
                        }
                    }
                    obj = null;
                }
                pendingLeechDirection = ((Vec3)(obj));
                Vec3 vec2 = MinecraftAccessor.getPlayer().position();
                SunGeckoArenaMap arenaNavGraph = this.getArenaNavGraph();
                ListIterator listIterator = list.listIterator(list.size());
                while (true) {
                    if (listIterator.hasPrevious()) {
                        Object item = listIterator.previous();
                        BlockPos pos3 = (BlockPos) item;
                        if (!INSTANCE.hasWalkableLineOfSight(vec2, INSTANCE.getArenaNavGraph().resolvePosition(pos3), routeMode)) {
                            continue;
                        }
                        playerArenaNode = (BlockPos) item;
                        break;
                    }
                    playerArenaNode = null;
                    break;
                }
                BlockPos pos4 = playerArenaNode;
                if (playerArenaNode == null) {
                    pos4 = pos2;
                }
                Vec3 vec3 = arenaNavGraph.resolvePosition(pos4);
                currentMoveTarget = vec3;
                remainingSteps = currentPath.size() - idx - 1;
                boolean matched = MinecraftAccessor.getPlayer().onGround() && this.getArenaNavGraph().resolveBlockPos(pos2) - vec2.y > 0.6 && WorldUtils.horizontalDistance(vec2, this.getArenaNavGraph().resolvePosition(pos2)) < 1.3;
                float yaw = Rotation.COMPANION.resolveRotationSecondary(vec3, vec2).getYaw();
                MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw, MinecraftAccessor.getPlayer().getYRot(), matched, false, flag || currentPath.size() - idx > 5, 8, null);
            }
        }
    }

    public final boolean hasWalkableLineOfSight(Vec3 vec, Vec3 vec2, SunGeckoArenaNavigator.RouteMode routeMode) {
        double horizDist = WorldUtils.horizontalDistance(vec, vec2);
        if (horizDist < 0.001) {
            return true;
        } else {
            Vec3 vec3 = new Vec3((vec.z - vec2.z) / horizDist * 0.3, 0.0, (vec2.x - vec.x) / horizDist * 0.3);
            double value = 0.0;
            BlockPos pos = this.getArenaNavGraph().resolveBlockPosNow(vec);
            if (pos == null) {
                return false;
            } else {
                BlockPos pos2 = pos;
                SunGeckoArenaMap arenaNavGraph = this.getArenaNavGraph();
                value = arenaNavGraph.resolveBlockPos(pos2);
                Iterable iterable = this.expandLateralSamplePoints(vec, vec3);
                int idx = 0;
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    Vec3 vec4 = (Vec3) item;
                    list.add(INSTANCE.getArenaNavGraph().resolveBlockPosAlt(vec4, value));
                }
                List list2 = (List) list;
                int index = RangesKt.coerceAtLeast((int) (horizDist / 0.35), 1);
                idx = 1;
                for (; idx <= index; idx++) {
                        Iterable iterable2 = this.expandLateralSamplePoints(vec.lerp(vec2, (double) idx / (double) index), vec3);
                        Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                        for (Object item2 : iterable2) {
                            Vec3 vec5 = (Vec3) item2;
                            pos = INSTANCE.getArenaNavGraph().resolveBlockPosAlt(vec5, value);
                            if (pos == null) {
                                return false;
                            }
                            list3.add(pos);
                        }
                        List list4 = (List) list3;
                        Iterable iterable3 = list4;
                        boolean matched;
                        if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                            matched = false;
                        } else {
                            Iterator it = iterable3.iterator();
                            matched = false;
                            while (it.hasNext()) {
                                Object obj = it.next();
                                BlockPos pos3 = (BlockPos) obj;
                                if (Math.abs(INSTANCE.getArenaNavGraph().resolveBlockPos(pos3) - value) > 0.55 || INSTANCE.isTileBlockedForMode(pos3, routeMode)) {
                                    matched = true;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            return false;
                        }
                        Iterable iterable4 = CollectionsKt.zip(list4, list2);
                        boolean matched2;
                        if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                            matched2 = false;
                        } else {
                            Iterator it2 = iterable4.iterator();
                            matched2 = false;
                            while (it2.hasNext()) {
                                Object item3 = it2.next();
                                Pair pair = (Pair) item3;
                                BlockPos pos4 = (BlockPos) pair.component1();
                                BlockPos pos5 = (BlockPos) pair.component2();
                                if (pos5 != null && !INSTANCE.getArenaNavGraph().canBlockPosNow(pos5, pos4)) {
                                    matched2 = true;
                                    break;
                                }
                            }
                        }
                        if (matched2) {
                            return false;
                        }
                        list2 = list4;
                        value = this.getArenaNavGraph().resolveBlockPos((BlockPos) CollectionsKt.first(list4));
                                        }
                return true;
            }
        }
    }

    private List getActiveHazardZones() {
        return SunGeckoCombatController.INSTANCE.hasGeckoCombat() ? CollectionsKt.emptyList() : SunGeckoHelperFeature.INSTANCE.getActiveItems();
    }

    public final int getRemainingSteps() {
        return remainingSteps;
    }

    public static Map getReachableCostsDefault(SunGeckoArenaNavigator sunGeckoArenaNavigator, SunGeckoArenaNavigator.RouteMode routeMode, int idx, Object obj) {
        if ((idx & 1) != 0) {
            routeMode = SunGeckoArenaNavigator.RouteMode.SAFE;
        }
        return sunGeckoArenaNavigator.getReachableCosts(routeMode);
    }

    public static final Double scoreCandidateTile(BlockPos pos, Function2 block, Vec3 vec, ClosedFloatingPointRange closedFloatingPointRange, BlockPos pos2) {
        return INSTANCE.isCandidateTileUsable(pos2, pos) ? (Double) block.invoke(pos2, INSTANCE.computeRangePenalty(pos2, vec, closedFloatingPointRange)) : null;
    }


    public final Integer findAspectOfTheLeechSlot() {
        String[] strs = new String[] { "ASPECT_OF_THE_LEECH" };
        return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
    }

    public static final Double scoreClearEscapeTile(BlockPos pos) {
        return INSTANCE.isTileCompletelyClear(pos) ? 0.0 : null;
    }

    private boolean willHazardExpireSoon(BlockPos pos, int idx) {
        List hazardsAtTile = this.getHazardsAtTile(pos);
        if (hazardsAtTile.isEmpty()) {
            return false;
        } else {
            long gameTime = MinecraftAccessor.getLevel().getGameTime();
            double value = this.estimateEscapeTicks(pos) + (double) 25 + (double) idx;
            Iterable iterable = hazardsAtTile;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                for (Object item : iterable) {
                    SunGeckoHelperFeature.HazardZoneBox hazardZoneBox = (SunGeckoHelperFeature.HazardZoneBox) item;
                    if ((double) (hazardZoneBox.getLastTimestamp() - gameTime) <= value) {
                        return true;
                    }
                }
                flag = false;
            }
            return flag;
        }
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

    private SunGeckoArenaNavigator.PathPlan selectBestPath(SunGeckoArenaNavigator.SearchResult searchResult, BlockPos pos2, Function1 callback) {
        BlockPos pos3 = pos2;
        double MAX_VALUE = Double.MAX_VALUE;
        for (BlockPos pos4 : ((Iterable<BlockPos>)(searchResult.getVisitedNodes()))) {
            double value = ((Number) MapsKt.getValue(searchResult.getDistances(), pos4)).doubleValue();
            Double value2 = (Double) callback.invoke(pos4);
            if (value2 != null) {
                double value3 = value + value2;
                if (value3 < MAX_VALUE) {
                    MAX_VALUE = value3;
                    pos3 = pos4;
                }
            }
        }
        return new SunGeckoArenaNavigator.PathPlan(CollectionsKt.asReversed(SequencesKt.toList(SequencesKt.generateSequence(pos3, ((kotlin.jvm.functions.Function1) pos -> SunGeckoArenaNavigator.lookupParentNode(searchResult, (BlockPos) pos))))), MAX_VALUE);
    }

    public final Vec3 getCurrentMoveTarget() {
        return currentMoveTarget;
    }

    public final boolean isTileCompletelyClear(BlockPos pos) {
        return this.getHazardsAtTile(pos).isEmpty() && !SunGeckoHelperFeature.INSTANCE.hasBlockPos(pos);
    }

    public final Vec3 getPendingLeechDirection() {
        return pendingLeechDirection;
    }

    public final Map getReachableCosts(SunGeckoArenaNavigator.RouteMode routeMode) {
        BlockPos playerArenaNode = this.getPlayerArenaNode();
        if (playerArenaNode == null) {
            return MapsKt.emptyMap();
        } else {
            BlockPos pos = playerArenaNode;
            SunGeckoArenaNavigator.CostsKey costsKey = new SunGeckoArenaNavigator.CostsKey(pos, routeMode, this.getActiveHazardZones());
            if (Objects.equals(costsKey, lastCostsKey)) {
                costsCacheAgeTicks++;
                if (costsCacheAgeTicks <= 10) {
                    return cachedCostsMap;
                }
            }
            lastCostsKey = costsKey;
            costsCacheAgeTicks = 0;
            cachedCostsMap = this.searchFromTile(pos, routeMode, CollectionsKt.emptyList()).getDistances();
            return cachedCostsMap;
        }
    }

    private boolean isTileBlockedForMode(BlockPos pos, SunGeckoArenaNavigator.RouteMode routeMode) {
        return switch(routeMode) {
            case SAFE ->
                isTileDangerousDefault(this, pos, 0, 2, null);
            case CLEAR ->
                !this.isTileCompletelyClear(pos);
            case ESCAPE ->
                SunGeckoHelperFeature.INSTANCE.hasBlockPos(pos);
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public static boolean isTileDangerousDefault(SunGeckoArenaNavigator sunGeckoArenaNavigator, BlockPos pos, int idx, int index, Object obj) {
        if ((index & 2) != 0) {
            idx = 0;
        }
        return sunGeckoArenaNavigator.isTileDangerous(pos, idx);
    }

    public final boolean isTileSafeWithMargin(BlockPos pos) {
        return !this.isTileDangerous(pos, 30);
    }

    private List expandLateralSamplePoints(Vec3 vec, Vec3 vec2) {
        Vec3[] vecs = new Vec3[] { vec, vec.add(vec2), vec.subtract(vec2) };
        return CollectionsKt.listOf(vecs);
    }

    private SunGeckoArenaNavigator.SearchResult runDijkstraSearch(Collection collection, Function1 callback) {
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        List list = new ArrayList();
        PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SunGeckoArenaMap.Edge cmpEdge = (SunGeckoArenaMap.Edge)_cmpA1;
         Comparable cmpCost = cmpEdge.getCost();
         cmpEdge = (SunGeckoArenaMap.Edge)_cmpB1;
         Comparable cmpComparable = cmpCost;
         return ComparisonsKt.compareValues(cmpComparable, cmpEdge.getCost());
      }));
        for (BlockPos pos : ((Iterable<BlockPos>)(collection))) {
            map.put(pos, 0.0);
            priorityQueue.add(new SunGeckoArenaMap.Edge(pos, 0.0));
        }
        while (!priorityQueue.isEmpty()) {
            SunGeckoArenaMap.Edge edge = (SunGeckoArenaMap.Edge) priorityQueue.poll();
            BlockPos cellComponent = edge.getCellComponent();
            double costComponent = edge.getCostComponent();
            if (!(costComponent > ((Number) MapsKt.getValue(map, cellComponent)).doubleValue())) {
                list.add(cellComponent);
                for (SunGeckoArenaMap.Edge edge2 : ((Iterable<SunGeckoArenaMap.Edge>)((List) callback.invoke(cellComponent)))) {
                    BlockPos cellComponent2 = edge2.getCellComponent();
                    double costComponent2 = edge2.getCostComponent();
                    double value = costComponent + costComponent2;
                    Double value2 = (Double) map.get(cellComponent2);
                    if (!(value >= (value2 != null ? value2 : Double.MAX_VALUE))) {
                        map.put(cellComponent2, value);
                        map2.put(cellComponent2, cellComponent);
                        priorityQueue.add(new SunGeckoArenaMap.Edge(cellComponent2, value));
                    }
                }
            }
        }
        return new SunGeckoArenaNavigator.SearchResult(list, map, map2);
    }

    private boolean isCandidateTileUsable(BlockPos pos, BlockPos pos2) {
        return Objects.equals(pos, pos2) ? !isTileDangerousDefault(this, pos, 0, 2, null) : this.isTileSafeWithMargin(pos);
    }

    public static final BlockPos lookupParentNode(SunGeckoArenaNavigator.SearchResult searchResult, BlockPos pos) {
        return (BlockPos) searchResult.getParents().get(pos);
    }

    private List findCandidateLeechSteps(BlockPos pos, SunGeckoArenaNavigator.RouteMode routeMode, Vec3 vec, List list) {
        if (committedLeechStep != null) {
            SunGeckoArenaNavigator.LeechStep leechStep = committedLeechStep;
            SunGeckoArenaNavigator.LeechStep leechStep2 = INSTANCE.evaluateLeechCandidate(pos, routeMode, leechStep.getDirection(), leechStep.getHeightStep());
            if (leechStep2 != null) {
                SunGeckoArenaNavigator.LeechStep leechStep3 = leechStep2;
                return CollectionsKt.listOf(leechStep3);
            }
        }
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        Vec3 viewVector = MinecraftAccessor.getPlayer().getViewVector(1.0F);
        BlockPos orNull = (BlockPos) CollectionsKt.getOrNull(list, RangesKt.coerceAtMost(5, list.size() - 1));
        Vec3 vec3;
        if (orNull != null) {
            BlockPos pos2 = orNull;
            SunGeckoArenaMap arenaNavGraph = this.getArenaNavGraph();
            vec3 = arenaNavGraph.resolvePosition(pos2);
        } else {
            vec3 = null;
        }
        Vec3 vec4 = vec3;
        Vec3[] vecs = new Vec3[] { vec4, vec };
        Iterable iterable = CollectionsKt.listOfNotNull(vecs);
        Collection list2 = new ArrayList();
        int idx = 0;
        for (Object item : iterable) {
            Vec3 vec5 = (Vec3) item;
            if (WorldUtils.horizontalDistance(vec5, vec2) > 1.0) {
                list2.add(item);
            }
        }
        Iterable iterable2 = (List) list2;
        list2 = new ArrayList();
        idx = 0;
        for (Object item2 : iterable2) {
            Vec3 vec6 = (Vec3) item2;
            Iterable iterable3 = LEECH_YAW_OFFSETS;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
            for (Object item3 : iterable3) {
                float amount = ((Number) item3).floatValue();
                list3.add(Rotation.COMPANION.resolveRotationSecondary(vec6, vec2).getYaw() + amount);
            }
            Iterable iterable4 = (List) list3;
            CollectionsKt.addAll(list2, iterable4);
        }
        List list4 = (List) list2;
        List list5 = new ArrayList();
        Iterator it = list4.iterator();
        while (it.hasNext()) {
            float amount2 = ((Number) it.next()).floatValue();
            Iterator it2 = LEECH_HEIGHT_STEPS.iterator();
            while (it2.hasNext()) {
                idx = ((Number) it2.next()).intValue();
                float amount3 = idx == 0 ? 0.0F : -((float) Math.toDegrees(Math.asin(((double) idx + 0.5) / 5.0)));
                Vec3 vec7 = Vec3.directionFromRotation(amount3, amount2);
                if (!(vec7.dot(viewVector) < LEECH_VIEW_COS_THRESHOLD)) {
                    SunGeckoArenaNavigator.LeechStep leechStep4 = this.evaluateLeechCandidate(pos, routeMode, vec7, idx);
                    if (leechStep4 != null) {
                        SunGeckoArenaNavigator.LeechStep leechStep5 = leechStep4;
                        Iterable iterable5 = list5;
                        boolean matched;
                        if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                            matched = true;
                        } else {
                            Iterator it3 = iterable5.iterator();
                            matched = true;
                            while (it3.hasNext()) {
                                Object obj = it3.next();
                                SunGeckoArenaNavigator.LeechStep leechStep6 = (SunGeckoArenaNavigator.LeechStep) obj;
                                if (Objects.equals(leechStep6.getLandingPos(), leechStep5.getLandingPos())) {
                                    matched = false;
                                    break;
                                }
                            }
                        }
                        if (matched) {
                            list5.add(leechStep5);
                        }
                    }
                }
            }
        }
        return list5;
    }

    public final void clearCommittedLeech() {
        committedLeechStep = null;
        replanCooldownTicks = 0;
    }

    private double estimateEscapeTicks(BlockPos pos2) {
        SunGeckoArenaNavigator.ExitsKey exitsKey = new SunGeckoArenaNavigator.ExitsKey(this.getArenaNavGraph(), this.getActiveHazardZones());
        if (!Objects.equals(exitsKey, lastExitsKey)) {
            lastExitsKey = exitsKey;
            Iterable trackedSet = this.getArenaNavGraph().getTrackedSet();
            Collection list = new ArrayList();
            for (Object item : trackedSet) {
                BlockPos pos3 = (BlockPos) item;
                if (this.isTileCompletelyClear(pos3)) {
                    list.add(item);
                }
            }
            cachedExitDistances = this.runDijkstraSearch((List) list, ((kotlin.jvm.functions.Function1) pos -> SunGeckoArenaNavigator.getReverseGraphNeighbors((BlockPos) pos))).getDistances();
        }
        Double value = (Double) cachedExitDistances.get(pos2);
        return value != null ? value / 0.2 : Double.MAX_VALUE;
    }

    public final boolean isTileDangerous(BlockPos pos, int idx) {
        return SunGeckoHelperFeature.INSTANCE.hasBlockPos(pos) || this.willHazardExpireSoon(pos, idx);
    }

    private List getHazardsAtTile(BlockPos pos) {
        return SunGeckoCombatController.INSTANCE.hasGeckoCombat() ? CollectionsKt.emptyList() : SunGeckoHelperFeature.INSTANCE.collectItems(pos);
    }

    private double computeRangePenalty(BlockPos pos, Vec3 vec, ClosedFloatingPointRange closedFloatingPointRange) {
        double horizDist = WorldUtils.horizontalDistance(new Vec3((double) pos.getX() + 0.5, vec.y, (double) pos.getZ() + 0.5), vec);
        double value = Math.abs(this.getArenaNavGraph().resolveBlockPos(pos) - vec.y);
        double value2 = RangesKt.coerceAtLeast(horizDist - ((Number) closedFloatingPointRange.getEndInclusive()).doubleValue(), 0.0) + RangesKt.coerceAtLeast(((Number) closedFloatingPointRange.getStart()).doubleValue() - horizDist, 0.0);
        return 4.0 * value2 + 3.0 * value;
    }

    private SunGeckoArenaNavigator.LeechStep evaluateLeechCandidate(BlockPos pos, SunGeckoArenaNavigator.RouteMode routeMode, Vec3 vec, int idx) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, eyePosition.add(vec.scale(5.0)), true, false, false, false, null, 120, null);
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            return null;
        } else if (RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, eyePosition, eyePosition.add(vec), 0.0, 0.0, null, false, false, null, 252, null) instanceof EntityHitResult) {
            return null;
        } else {
            Vec3 vec2 = MinecraftAccessor.getPlayer().position();
            Vec3 vec3 = vec2.add(vec.scale(5.0));
            BlockPos pos2 = this.getArenaNavGraph().resolveBlockPosAlt(new Vec3(Math.floor(vec3.x) + 0.5, vec3.y + 1.0, Math.floor(vec3.z) + 0.5));
            if (pos2 == null) {
                return null;
            } else {
                BlockPos pos3 = pos2;
                if (!(WorldUtils.horizontalDistance(this.getArenaNavGraph().resolvePosition(pos3), vec2) < 3.0) && !this.isTileBlockedForMode(pos3, routeMode)) {
                    return idx > 0 && this.getArenaNavGraph().resolveBlockPos(pos3) - this.getArenaNavGraph().resolveBlockPos(pos) < (double) idx - 0.5 ? null : new SunGeckoArenaNavigator.LeechStep(vec, pos3, idx);
                } else {
                    return null;
                }
            }
        }
    }

    private void recomputePath(BlockPos pos, SunGeckoArenaNavigator.RouteMode routeMode, Vec3 vec, Function1 callback) {
        SunGeckoArenaNavigator.PathPlan pathPlan = this.selectBestPath(this.searchFromTile(pos, routeMode, CollectionsKt.emptyList()), pos, callback);
        List list = this.canUseAspectOfTheLeech() && pathPlan.getTotalCost() >= 10.0 ? this.findCandidateLeechSteps(pos, routeMode, vec, pathPlan.getNodes()) : CollectionsKt.emptyList();
        Object pathPlan2;
        if (list.isEmpty()) {
            pathPlan2 = pathPlan;
        } else {
            SunGeckoArenaNavigator.PathPlan pathPlan3 = this.selectBestPath(this.searchFromTile(pos, routeMode, list), pos, callback);
            pathPlan2 = pathPlan3.getTotalCost() < pathPlan.getTotalCost() ? pathPlan3 : null;
            if (pathPlan2 == null) {
                pathPlan2 = pathPlan;
            }
        }
        SunGeckoArenaNavigator.PathPlan pathPlan4 = ((SunGeckoArenaNavigator.PathPlan) pathPlan2);
        currentPath = pathPlan4.getNodes();
        BlockPos orNull = (BlockPos) CollectionsKt.getOrNull(currentPath, 1);
        Object leechStep;
        if (orNull != null) {
            BlockPos pos2 = orNull;
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            pathPlan2 = null;
            while (it.hasNext()) {
                Object obj = it.next();
                SunGeckoArenaNavigator.LeechStep leechStep2 = (SunGeckoArenaNavigator.LeechStep) obj;
                if (Objects.equals(leechStep2.getLandingPos(), pos2)) {
                    pathPlan2 = obj;
                    break;
                }
            }
            leechStep = (pathPlan2);
        } else {
            leechStep = null;
        }
        plannedLeechStep = ((SunGeckoArenaNavigator.LeechStep) leechStep);
        committedLeechStep = plannedLeechStep;
    }

    public final void stopMovement(boolean flag, Vec3 vec) {
        this.clearActivePath();
        pendingLeechDirection = vec;
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, flag, null, false, 32, null);
    }

    static {
        Float[] floatVals = new Float[] { -10.0F, 0.0F, 10.0F };
        LEECH_YAW_OFFSETS = CollectionsKt.listOf(floatVals);
        Integer[] intVals = new Integer[] { 0, 1, 2, 3, 4 };
        LEECH_HEIGHT_STEPS = CollectionsKt.listOf(intVals);
    }



    public final void moveToTargetRange(Vec3 vec, ClosedFloatingPointRange closedFloatingPointRange, SunGeckoArenaNavigator.RouteMode routeMode, boolean flag, Function2 block) {
        BlockPos playerArenaNode = this.getPlayerArenaNode();
        this.navigateTowards(vec, routeMode, flag, ((kotlin.jvm.functions.Function1) pos -> SunGeckoArenaNavigator.scoreCandidateTile(playerArenaNode, block, vec, closedFloatingPointRange, (BlockPos) pos)));
    }

    public final boolean isHazardImminent(BlockPos pos) {
        return this.willHazardExpireSoon(pos, 30);
    }

    private SunGeckoArenaNavigator.SearchResult searchFromTile(BlockPos pos2, SunGeckoArenaNavigator.RouteMode routeMode, List list) {
        boolean flag = routeMode == SunGeckoArenaNavigator.RouteMode.ESCAPE;
        Iterable iterable = list;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            SunGeckoArenaNavigator.LeechStep leechStep = (SunGeckoArenaNavigator.LeechStep) item;
            list2.add(new SunGeckoArenaMap.Edge(leechStep.getLandingPos(), 2.0));
        }
        List list3 = (List) list2;
        return this.runDijkstraSearch(CollectionsKt.listOf(pos2), ((kotlin.jvm.functions.Function1) pos -> SunGeckoArenaNavigator.resolveFilteredNeighbors(pos2, list3, flag, routeMode, (BlockPos) pos)));
    }

    public final List getCurrentPath() {
        return currentPath;
    }

    public static final List resolveFilteredNeighbors(BlockPos pos, List list, boolean flag, SunGeckoArenaNavigator.RouteMode routeMode, BlockPos pos2) {
        List list2 = Objects.equals(pos2, pos) ? CollectionsKt.plus(INSTANCE.getArenaNavGraph().collectItems(pos2), list) : INSTANCE.getArenaNavGraph().collectItems(pos2);
        Iterable iterable = list2;
        Collection list3 = new ArrayList();
        for (Object item : iterable) {
            SunGeckoArenaMap.Edge edge = (SunGeckoArenaMap.Edge) item;
            SunGeckoArenaMap.Edge edge2 = flag && SunGeckoHelperFeature.INSTANCE.hasBlockPos(edge.getCell()) ? new SunGeckoArenaMap.Edge(edge.getCell(), edge.getCost() + 20.0) : (!flag && INSTANCE.isTileBlockedForMode(edge.getCell(), routeMode) ? null : edge);
            if (edge2 != null) {
                SunGeckoArenaMap.Edge edge3 = edge2;
                list3.add(edge3);
            }
        }
        return (List) list3;
    }

    public final void escapeToClearTile(BlockPos pos2) {
        this.navigateTowards(this.getArenaNavGraph().resolvePosition(pos2), SunGeckoArenaNavigator.RouteMode.ESCAPE, true, ((kotlin.jvm.functions.Function1) pos -> SunGeckoArenaNavigator.scoreClearEscapeTile((BlockPos) pos)));
    }

    public static void moveToTargetRangeDefault(SunGeckoArenaNavigator sunGeckoArenaNavigator, Vec3 vec, ClosedFloatingPointRange closedFloatingPointRange, SunGeckoArenaNavigator.RouteMode routeMode, boolean flag, Function2 block, int idx, Object obj) {
        if ((idx & 4) != 0) {
            routeMode = SunGeckoArenaNavigator.RouteMode.SAFE;
        }
        if ((idx & 8) != 0) {
            flag = false;
        }
        if ((idx & 16) != 0) {
            block = ((kotlin.jvm.functions.Function2) (pos, number) -> SunGeckoArenaNavigator.identityTileScore((BlockPos) pos, KotlinReflectBridge.unboxDouble(number)));
        }
        sunGeckoArenaNavigator.moveToTargetRange(vec, closedFloatingPointRange, routeMode, flag, block);
    }

    public static final double identityTileScore(BlockPos pos, double doubleVal) {
        return doubleVal;
    }

    public static final List getReverseGraphNeighbors(BlockPos pos) {
        List list = (List) INSTANCE.getArenaNavGraph().getActiveEntriesByKey().get(pos);
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        return list;
    }

    private void clearActivePath() {
        currentPath = CollectionsKt.emptyList();
        currentMoveTarget = null;
        remainingSteps = 0;
        pendingLeechDirection = null;
        plannedLeechStep = null;
        committedLeechStep = null;
    }

    public final BlockPos getPlayerArenaNode() {
        return this.getArenaNavGraph().resolveBlockPosNow(MinecraftAccessor.getPlayer().position());
    }

    public final void holdForwardMovement(boolean flag, boolean flag2) {
        this.clearActivePath();
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, true, false, false, false, flag, null, flag2, 32, null);
    }

    public static void stopMovementDefault(SunGeckoArenaNavigator sunGeckoArenaNavigator, boolean flag, Vec3 vec, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = false;
        }
        if ((idx & 2) != 0) {
            vec = null;
        }
        sunGeckoArenaNavigator.stopMovement(flag, vec);
    }

    public final boolean canUseAspectOfTheLeech() {
        return ActionBarStatsParser.INSTANCE.getFallbackCount() >= 80 && this.findAspectOfTheLeechSlot() != null;
    }

    private SunGeckoArenaMap getArenaNavGraph() {
        return SunGeckoHelperFeature.INSTANCE.getSunGeckoArenaMap();
    }

    public static final class PlanKey {

        public final SunGeckoArenaNavigator.RouteMode route;

        public final List zones;

        public final boolean canLeech;

        public PlanKey(SunGeckoArenaNavigator.RouteMode route2, List zones2, boolean canLeech2) {
            this.route = route2;
            this.zones = zones2;
            this.canLeech = canLeech2;
        }

        @Override
        public String toString() {
            boolean canLeech2 = this.canLeech;
            List zones2 = this.zones;
            SunGeckoArenaNavigator.RouteMode route2 = this.route;
            return "PlanKey(route=" + route2 + ", zones=" + zones2 + ", canLeech=" + canLeech2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.route.hashCode();
            idx = idx * 31 + this.zones.hashCode();
            return idx * 31 + Boolean.hashCode(this.canLeech);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof SunGeckoArenaNavigator.PlanKey)) {
                return false;
            } else {
                SunGeckoArenaNavigator.PlanKey planKey = (SunGeckoArenaNavigator.PlanKey) other;
                if (this.route != planKey.route) {
                    return false;
                } else {
                    return (Objects.equals(this.zones, planKey.zones)) && (this.canLeech == planKey.canLeech);
                }
            }
        }
    }

    public static final class LeechStep {

        public final Vec3 direction;

        public final BlockPos landingPos;

        public final int heightStep;

        public LeechStep(Vec3 direction2, BlockPos landingPos2, int heightStep2) {
            this.direction = direction2;
            this.landingPos = landingPos2;
            this.heightStep = heightStep2;
        }

        public final Vec3 getDirection() {
            return this.direction;
        }

        public final BlockPos getLandingPos() {
            return this.landingPos;
        }

        public final int getHeightStep() {
            return this.heightStep;
        }
    }

    public static final class PathPlan {

        public final List nodes;

        public final double totalCost;

        public PathPlan(List nodes2, double totalCost2) {
            this.nodes = nodes2;
            this.totalCost = totalCost2;
        }

        public final List getNodes() {
            return this.nodes;
        }

        public final double getTotalCost() {
            return this.totalCost;
        }
    }

    public static enum RouteMode {

        SAFE, CLEAR, ESCAPE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    

    public static final class CostsKey {

        public final BlockPos from;

        public final SunGeckoArenaNavigator.RouteMode route;

        public final List zones;

        public CostsKey(BlockPos from2, SunGeckoArenaNavigator.RouteMode route2, List zones2) {
            this.from = from2;
            this.route = route2;
            this.zones = zones2;
        }

        @Override
        public String toString() {
            List zones2 = this.zones;
            SunGeckoArenaNavigator.RouteMode route2 = this.route;
            BlockPos from2 = this.from;
            return "CostsKey(from=" + from2 + ", route=" + route2 + ", zones=" + zones2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.from.hashCode();
            idx = idx * 31 + this.route.hashCode();
            return idx * 31 + this.zones.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof SunGeckoArenaNavigator.CostsKey)) {
                return false;
            } else {
                SunGeckoArenaNavigator.CostsKey costsKey = (SunGeckoArenaNavigator.CostsKey) other;
                if (!Objects.equals(this.from, costsKey.from)) {
                    return false;
                } else {
                    return !(this.route != costsKey.route) && (Objects.equals(this.zones, costsKey.zones));
                }
            }
        }
    }

    public static final class ExitsKey {

        public final SunGeckoArenaMap room;

        public final List zones;

        public ExitsKey(SunGeckoArenaMap room2, List zones2) {
            this.room = room2;
            this.zones = zones2;
        }

        @Override
        public String toString() {
            return "ExitsKey(room=" + this.room + ", zones=" + this.zones + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.room.hashCode();
            return idx * 31 + this.zones.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof SunGeckoArenaNavigator.ExitsKey)) {
                return false;
            } else {
                SunGeckoArenaNavigator.ExitsKey exitsKey = (SunGeckoArenaNavigator.ExitsKey) other;
                return (Objects.equals(this.room, exitsKey.room)) && (Objects.equals(this.zones, exitsKey.zones));
            }
        }
    }

    public static final class SearchResult {

        public final List visitedNodes;

        public final Map distances;

        public final Map parents;

        public SearchResult(List visitedNodes2, Map distances2, Map parents2) {
            this.visitedNodes = visitedNodes2;
            this.distances = distances2;
            this.parents = parents2;
        }

        public final List getVisitedNodes() {
            return this.visitedNodes;
        }

        public final Map getDistances() {
            return this.distances;
        }

        public final Map getParents() {
            return this.parents;
        }
    }

}
