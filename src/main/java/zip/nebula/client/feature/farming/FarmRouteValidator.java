package zip.nebula.client.feature.farming;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.farming.macro.FarmSegmentType;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRotation;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.feature.farming.route.GardenBoundsUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class FarmRouteValidator {
    public static final FarmRouteValidator INSTANCE = new FarmRouteValidator();

    @SuppressWarnings({"rawtypes", "unchecked"})
    public final List resolveItemsForFarmSetup(FarmSetup farmSetup, FarmingNode farmingNode, Integer intVal) {
        List errors = new ArrayList();
        int nodeCount = farmSetup.getNodes().size();
        int idx = intVal != null ? intVal - 1 : nodeCount;
        this.handleNode(idx + 1, farmingNode, errors, true);
        if (idx < 0 || idx > nodeCount) {
            errors.add("Node position must be between 1 and " + (nodeCount + 1) + ".");
            return errors;
        }

        FarmingNode prevNode = (FarmingNode) CollectionsKt.getOrNull(farmSetup.getNodes(), idx - 1);
        if (prevNode != null) {
            addIfNotNull(errors, this.computeNativeCount(idx, prevNode, farmingNode));
        }

        FarmingNode nextNode = (FarmingNode) CollectionsKt.getOrNull(farmSetup.getNodes(), idx);
        if (nextNode != null) {
            addIfNotNull(errors, this.computeNativeCount(idx + 1, farmingNode, nextNode));
        }

        if (idx == nodeCount && farmSetup.getRewarp() != null) {
            FarmingNode rewarpNode = this.transformFarmingNode(farmingNode, farmSetup.getRewarp());
            addIfNotNull(errors, this.computeNativeCount(idx + 1, farmingNode, rewarpNode));
        }
        return errors;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public final List resolveItemsForFarmSetupAlt(FarmSetup farmSetup, int idx, FarmingNode farmingNode) {
        List remainingNodes = new ArrayList();
        int index = 0;
        for (Object item : farmSetup.getNodes()) {
            if (index != idx) {
                remainingNodes.add(item);
            }
            index++;
        }
        FarmSetup updatedSetup = FarmSetup.copyWithDefaults(farmSetup, null, null, remainingNodes, null, false, 27, null);
        return this.resolveItemsForFarmSetup(updatedSetup, farmingNode, idx + 1);
    }

    @SuppressWarnings("rawtypes")
    public final List resolveItemsForFarmSetup(FarmSetup farmSetup, FarmingPosition farmingPosition) {
        FarmingNode lastNode = (FarmingNode) CollectionsKt.lastOrNull(farmSetup.getNodes());
        if (lastNode == null) {
            return CollectionsKt.emptyList();
        }
        String error = this.computeNativeCount(
            farmSetup.getNodes().size(),
            lastNode,
            this.transformFarmingNode(lastNode, farmingPosition)
        );
        return error != null ? CollectionsKt.listOf(error) : CollectionsKt.emptyList();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public final FarmingRouteSnapshot computeFarmingRouteSnapshot(FarmSetup farmSetup) {
        List errors = new ArrayList();
        if (farmSetup.getFarmType() == null) {
            errors.add("Pick the crop this farm grows.");
        }
        List nodes = farmSetup.getNodes();
        if (nodes.size() < 2) {
            errors.add("Add at least 2 nodes: the start and the first lane change.");
        }

        int index = 0;
        for (Object item : nodes) {
            this.handleNode(index + 1, (FarmingNode) item, errors, false);
            index++;
        }

        if (nodes.size() >= 2 && farmSetup.getRewarp() == null) {
            FarmingNode firstNode = (FarmingNode) CollectionsKt.first(nodes);
            FarmingNode lastNode = (FarmingNode) CollectionsKt.last(nodes);
            if (!Objects.equals(lastNode.getPos(), firstNode.getPos())) {
                errors.add("The route isn't finished. Close the loop on node 1, or set a warp point where the farm ends.");
            }
        }

        List lanes = errors.isEmpty() ? this.computeNativeFarmSetup(farmSetup, errors) : CollectionsKt.emptyList();
        return new FarmingRouteSnapshot(farmSetup, lanes, errors);
    }

    public final FarmingRouteLane computeFarmingRouteLane(FarmingRouteSnapshot farmingRouteSnapshot, Vec3 vec) {
        List<?> lanes = farmingRouteSnapshot.getLanes();
        FarmingRouteLane secondaryMatch = findClosestSecondaryLane(lanes, vec, 1.35);
        if (secondaryMatch != null) {
            return secondaryMatch;
        }

        BlockPos feetPos = BlockPos.containing(vec.x, vec.y - 0.05, vec.z);
        FarmingRouteLane footprintMatch = findClosestLaneContainingBlock(lanes, feetPos, vec);
        if (footprintMatch != null) {
            return footprintMatch;
        }

        return findClosestPrimaryLane(lanes, vec, 0.87);
    }

    private static FarmingRouteLane findClosestSecondaryLane(List<?> lanes, Vec3 vec, double maxDistance) {
        FarmingRouteLane bestLane = null;
        double bestDistance = Double.MAX_VALUE;
        for (Object item : lanes) {
            FarmingRouteLane lane = (FarmingRouteLane) item;
            double distance = lane.resolveDistanceForVecSecondary(vec);
            if (distance <= maxDistance && (bestLane == null || Double.compare(bestDistance, distance) > 0)) {
                bestLane = lane;
                bestDistance = distance;
            }
        }
        return bestLane;
    }

    private static FarmingRouteLane findClosestLaneContainingBlock(List<?> lanes, BlockPos pos, Vec3 vec) {
        FarmingRouteLane bestLane = null;
        double bestDistance = Double.MAX_VALUE;
        for (Object item : lanes) {
            FarmingRouteLane lane = (FarmingRouteLane) item;
            if (!lane.getLaneBlocks().contains(pos)) {
                continue;
            }
            double distance = lane.resolveDistanceForVecPrimary(vec);
            if (bestLane == null || Double.compare(bestDistance, distance) > 0) {
                bestLane = lane;
                bestDistance = distance;
            }
        }
        return bestLane;
    }

    private static FarmingRouteLane findClosestPrimaryLane(List<?> lanes, Vec3 vec, double maxDistance) {
        FarmingRouteLane bestLane = null;
        double bestDistance = Double.MAX_VALUE;
        for (Object item : lanes) {
            FarmingRouteLane lane = (FarmingRouteLane) item;
            double distance = lane.resolveDistanceForVecPrimary(vec);
            if (distance <= maxDistance && (bestLane == null || Double.compare(bestDistance, distance) > 0)) {
                bestLane = lane;
                bestDistance = distance;
            }
        }
        return bestLane;
    }

    public final double computeDistance(FarmingRouteSnapshot farmingRouteSnapshot, Vec3 vec) {
        List<?> lanes = farmingRouteSnapshot.getLanes();
        if (lanes.isEmpty()) {
            return Double.MAX_VALUE;
        }
        double minDistance = Double.MAX_VALUE;
        for (Object item : lanes) {
            FarmingRouteLane lane = (FarmingRouteLane) item;
            minDistance = Math.min(minDistance, lane.resolveDistanceForVecSecondary(vec));
        }
        return minDistance;
    }

    public final boolean canHandleFarmingRouteSnapshot(FarmingRouteSnapshot farmingRouteSnapshot, Vec3 vec, double doubleVal) {
        return this.computeDistance(farmingRouteSnapshot, vec) <= doubleVal;
    }

    public static boolean matchesFarmRouteValidator(
        FarmRouteValidator farmRouteValidator,
        FarmingRouteSnapshot farmingRouteSnapshot,
        Vec3 vec,
        double doubleVal,
        int idx,
        Object obj
    ) {
        double threshold = (idx & 4) != 0 ? 2.0 : doubleVal;
        return farmRouteValidator.canHandleFarmingRouteSnapshot(farmingRouteSnapshot, vec, threshold);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private final List computeNativeFarmSetup(FarmSetup farmSetup, List errors) {
        List nodes = normalizeNodeRotations(farmSetup);
        Iterable pairs = CollectionsKt.zipWithNext(nodes);
        List lanes = new ArrayList(CollectionsKt.collectionSizeOrDefault(pairs, 10));
        int idx = 0;
        for (Object item : pairs) {
            Pair pair = (Pair) item;
            lanes.add(
                computeFarmingRouteLane(
                    INSTANCE,
                    idx + 1,
                    (FarmingNode) pair.component1(),
                    (FarmingNode) pair.component2(),
                    errors,
                    null,
                    16,
                    null
                )
            );
            idx++;
        }

        FarmingPosition rewarp = farmSetup.getRewarp();
        FarmingRouteLane rewarpLane = null;
        if (rewarp != null && !nodes.isEmpty()) {
            FarmingNode lastNode = (FarmingNode) CollectionsKt.last(nodes);
            if (!Objects.equals(lastNode.getPos(), rewarp)) {
                rewarpLane = this.computeFarmingRouteLane(
                    nodes.size(),
                    lastNode,
                    this.transformFarmingNode(lastNode, rewarp),
                    errors,
                    FarmSegmentType.REWARP
                );
            }
        }
        return CollectionsKt.plus(lanes, CollectionsKt.listOfNotNull(rewarpLane));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List normalizeNodeRotations(FarmSetup farmSetup) {
        if (!farmSetup.isSameRotation()) {
            return farmSetup.getNodes();
        }
        FarmingRotation firstRotation = ((FarmingNode) CollectionsKt.first(farmSetup.getNodes())).getRotation();
        List mappedNodes = new ArrayList(farmSetup.getNodes().size());
        for (Object item : farmSetup.getNodes()) {
            mappedNodes.add(FarmingNode.copyWithDefaults((FarmingNode) item, null, firstRotation, null, 5, null));
        }
        return mappedNodes;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private FarmingRouteLane computeFarmingRouteLane(
        int idx,
        FarmingNode farmingNode,
        FarmingNode farmingNode2,
        List list,
        FarmSegmentType farmSegmentType
    ) {
        addIfNotNull(list, this.computeNativeCount(idx, farmingNode, farmingNode2));
        Vec3 startVec = WorldUtils.topCenterOf(farmingNode.getPos().getBlockPos());
        Vec3 endVec = WorldUtils.topCenterOf(farmingNode2.getPos().getBlockPos());
        return new FarmingRouteLane(
            idx,
            farmingNode,
            farmingNode2,
            startVec,
            endVec,
            farmSegmentType,
            FarmRouteUtils.sampleFootprintBlocks(startVec, endVec, 0.42)
        );
    }

    @SuppressWarnings("rawtypes")
    public static FarmingRouteLane computeFarmingRouteLane(
        FarmRouteValidator farmRouteValidator,
        int idx,
        FarmingNode farmingNode,
        FarmingNode farmingNode2,
        List list,
        FarmSegmentType farmSegmentType,
        int index,
        Object obj
    ) {
        FarmSegmentType resolvedType = (index & 16) != 0
            ? FarmRouteUtils.classifySegment(farmingNode, farmingNode2)
            : farmSegmentType;
        return farmRouteValidator.computeFarmingRouteLane(idx, farmingNode, farmingNode2, list, resolvedType);
    }

    private FarmingNode transformFarmingNode(FarmingNode farmingNode, FarmingPosition farmingPosition) {
        return new FarmingNode(farmingPosition, farmingNode.getRotation(), farmingNode.getInput());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void handleNode(int idx, FarmingNode farmingNode, List list, boolean checkStandable) {
        if (!farmingNode.getRotation().isRotationReady()) {
            list.add("Node " + idx + " has an invalid rotation.");
        }
        if (!farmingNode.getInput().isInputReadySecondary()) {
            list.add("Node " + idx + " needs at least one key, without opposite keys (" + farmingNode.getInput().getText() + ").");
        }
        if (checkStandable && MinecraftAccessor.getLevel() != null && !GardenBoundsUtil.matchesBlockPos(farmingNode.getPos().getBlockPos())) {
            FarmingPosition pos = farmingNode.getPos();
            list.add("You can't stand on node " + idx + " at " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ".");
        }
    }

    private final String computeNativeCount(int idx, FarmingNode farmingNode, FarmingNode farmingNode2) {
        FarmingPosition pos1 = farmingNode.getPos();
        FarmingPosition pos2 = farmingNode2.getPos();
        if (Objects.equals(pos1, pos2)) {
            return "Lane " + idx + " starts and ends on the same block.";
        }
        if (pos2.getY() > pos1.getY()) {
            return "Lane " + idx + " goes up. Lanes can only stay level or drop down.";
        }
        boolean diagonal = pos1.getX() != pos2.getX() && pos1.getZ() != pos2.getZ();
        if (pos2.getY() < pos1.getY()) {
            return diagonal ? "Lane " + idx + " drops down diagonally. Keep the same X or Z while dropping." : null;
        }
        return diagonal ? "Lane " + idx + " is diagonal. Add a lane change at the corner." : null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addIfNotNull(List target, String message) {
        if (message != null) {
            target.add(message);
        }
    }
}
