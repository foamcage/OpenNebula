package zip.nebula.client.feature.mining.vein.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class VeinAnchorCluster {

    public final int count;
    public final int countPrimary;
    public final List items;
    public final double distance;
    public final double distancePrimary;
    public final Function2 function;
    public final Function2 functionPrimary;
    public final long timestamp;

    public VeinAnchorCluster(
        int count,
        int countPrimary,
        List items,
        double distance,
        double distancePrimary,
        Function2 function,
        Function2 functionPrimary,
        long timestamp
    ) {
        this.count = count;
        this.countPrimary = countPrimary;
        this.items = items;
        this.distance = distance;
        this.distancePrimary = distancePrimary;
        this.function = function;
        this.functionPrimary = functionPrimary;
        this.timestamp = timestamp;
    }

    public final int getCount() {
        return this.count;
    }

    public final int getCountPrimary() {
        return this.countPrimary;
    }

    public final double getDistance() {
        return this.distance;
    }

    public final double getDistancePrimary() {
        return this.distancePrimary;
    }

    public final long getTimestamp() {
        return this.timestamp;
    }

    public final List getItems() {
        HashMap<BlockPos, Vec3> footPosCache = new HashMap<>();
        LinkedHashMap<BlockPos, List<BlockPos>> reachableByStand = collectReachableByStand(footPosCache);
        HashMap<Long, List<BlockPos>> standsByColumn = groupStandsByColumn(reachableByStand.keySet());

        Set<BlockPos> visited = new HashSet<>();
        List<MiningSite> sites = new ArrayList<>();
        for (BlockPos rootStand : reachableByStand.keySet()) {
            if (!visited.add(rootStand)) {
                continue;
            }
            List<BlockPos> clusterStands = floodFillCluster(rootStand, visited, footPosCache, standsByColumn);
            sites.add(buildMiningSite(clusterStands, footPosCache, reachableByStand));
        }

        Comparator<MiningSite> byDescendingBlocks = (a, b) -> ComparisonsKt.compareValues(
            b.getBlockPositions().size(),
            a.getBlockPositions().size()
        );
        return CollectionsKt.sortedWith(sites, byDescendingBlocks);
    }

    private LinkedHashMap<BlockPos, List<BlockPos>> collectReachableByStand(HashMap<BlockPos, Vec3> footPosCache) {
        double effectiveReach = this.distancePrimary - 0.3;
        double maxReachSq = effectiveReach * effectiveReach;
        int horizRadius = (int) Math.ceil(effectiveReach + 0.5);
        int minDy = (int) Math.floor(-effectiveReach - 1.0 - this.distance);
        int maxDy = (int) Math.ceil(1.0 + effectiveReach - this.distance);

        LinkedHashMap<BlockPos, List<BlockPos>> reachableByStand = new LinkedHashMap<>();
        for (Object rawOre : this.items) {
            BlockPos orePos = (BlockPos) rawOre;
            scanStandNeighborhood(orePos, horizRadius, minDy, maxDy, maxReachSq, footPosCache, reachableByStand);
        }
        return reachableByStand;
    }

    private void scanStandNeighborhood(
        BlockPos orePos,
        int horizRadius,
        int minDy,
        int maxDy,
        double maxReachSq,
        HashMap<BlockPos, Vec3> footPosCache,
        LinkedHashMap<BlockPos, List<BlockPos>> reachableByStand
    ) {
        AABB oreBounds = new AABB(orePos);
        for (int dx = -horizRadius; dx <= horizRadius; dx++) {
            for (int dz = -horizRadius; dz <= horizRadius; dz++) {
                for (int dy = minDy; dy <= maxDy; dy++) {
                    BlockPos standPos = orePos.offset(dx, dy, dz);
                    Vec3 footPos = lookupOrComputeFootPos(standPos, footPosCache);
                    if (footPos != null && oreBounds.distanceToSqr(footPos.add(0.0, this.distance, 0.0)) <= maxReachSq) {
                        reachableByStand.computeIfAbsent(standPos, k -> new ArrayList<>()).add(orePos);
                    }
                }
            }
        }
    }

    private Vec3 lookupOrComputeFootPos(BlockPos standPos, HashMap<BlockPos, Vec3> footPosCache) {
        if (footPosCache.containsKey(standPos)) {
            return footPosCache.get(standPos);
        }
        Vec3 computed = MiningVeinSiteEvaluator.INSTANCE.resolveStandFootPosition(standPos, this.function, this.functionPrimary);
        footPosCache.put(standPos, computed);
        return computed;
    }

    private HashMap<Long, List<BlockPos>> groupStandsByColumn(Set<BlockPos> standPositions) {
        HashMap<Long, List<BlockPos>> byColumn = new HashMap<>();
        for (BlockPos pos : standPositions) {
            long columnKey = this.packColumnCoords(pos.getX(), pos.getZ());
            byColumn.computeIfAbsent(columnKey, k -> new ArrayList<>()).add(pos);
        }
        return byColumn;
    }

    private List<BlockPos> floodFillCluster(
        BlockPos rootStand,
        Set<BlockPos> visited,
        HashMap<BlockPos, Vec3> footPosCache,
        HashMap<Long, List<BlockPos>> standsByColumn
    ) {
        List<BlockPos> cluster = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(CollectionsKt.listOf(rootStand));
        while (!queue.isEmpty()) {
            BlockPos current = queue.removeFirst();
            cluster.add(current);
            Vec3 currentFoot = (Vec3) MapsKt.getValue(footPosCache, current);
            enqueueAdjacentStands(current, currentFoot, visited, footPosCache, standsByColumn, queue);
        }
        return cluster;
    }

    private void enqueueAdjacentStands(
        BlockPos current,
        Vec3 currentFoot,
        Set<BlockPos> visited,
        HashMap<BlockPos, Vec3> footPosCache,
        HashMap<Long, List<BlockPos>> standsByColumn,
        ArrayDeque<BlockPos> queue
    ) {
        for (int dx = -1; dx < 2; dx++) {
            for (int dz = -1; dz < 2; dz++) {
                if (!canStepOffset(current, currentFoot, dx, dz, footPosCache, standsByColumn)) {
                    continue;
                }
                List<?> neighbors = resolveItemsForCacheMap(standsByColumn, this, footPosCache, current, currentFoot, dx, dz);
                for (Object rawNeighbor : neighbors) {
                    BlockPos neighbor = (BlockPos) rawNeighbor;
                    if (visited.add(neighbor)) {
                        queue.add(neighbor);
                    }
                }
            }
        }
    }

    private boolean canStepOffset(
        BlockPos current,
        Vec3 currentFoot,
        int dx,
        int dz,
        HashMap<BlockPos, Vec3> footPosCache,
        HashMap<Long, List<BlockPos>> standsByColumn
    ) {
        if (dx == 0 && dz == 0) {
            return false;
        }
        if (dx == 0 || dz == 0) {
            return true;
        }
        return !resolveItemsForCacheMap(standsByColumn, this, footPosCache, current, currentFoot, dx, 0).isEmpty()
            && !resolveItemsForCacheMap(standsByColumn, this, footPosCache, current, currentFoot, 0, dz).isEmpty();
    }

    private MiningSite buildMiningSite(
        List<BlockPos> clusterStands,
        HashMap<BlockPos, Vec3> footPosCache,
        LinkedHashMap<BlockPos, List<BlockPos>> reachableByStand
    ) {
        List<VeinStandSpot> spots = new ArrayList<>(clusterStands.size());
        Set<BlockPos> oreSet = new LinkedHashSet<>();
        List<AABB> boxes = new ArrayList<>();

        for (BlockPos standPos : clusterStands) {
            Vec3 footPos = (Vec3) MapsKt.getValue(footPosCache, standPos);
            List<BlockPos> ores = (List<BlockPos>) MapsKt.getValue(reachableByStand, standPos);
            spots.add(new VeinStandSpot(standPos, footPos, ores));
            oreSet.addAll(ores);
            boxes.add(new AABB(
                standPos.getX(),
                standPos.getY(),
                standPos.getZ(),
                (double) standPos.getX() + 1.0,
                (double) standPos.getY() + 3.0,
                (double) standPos.getZ() + 1.0
            ));
        }

        List<BlockPos> blockPositions = CollectionsKt.toList(oreSet);
        for (BlockPos orePos : blockPositions) {
            boxes.add(new AABB(orePos));
        }
        Iterator<AABB> it = boxes.iterator();
        if (!it.hasNext()) {
            throw new UnsupportedOperationException("Empty collection can't be reduced.");
        }
        AABB combined = it.next();
        while (it.hasNext()) {
            combined = combined.minmax(it.next());
        }
        return new MiningSite(this.count, spots, blockPositions, combined);
    }

    private long packColumnCoords(int x, int z) {
        return ((long) x << 32) | ((long) z & 0xFFFFFFFFL);
    }

    public static final List resolveItemsForCacheMap(
        HashMap columnMap,
        VeinAnchorCluster cluster,
        HashMap footPosMap,
        BlockPos origin,
        Vec3 originFoot,
        int dx,
        int dz
    ) {
        List<?> candidates = (List<?>) columnMap.get(cluster.packColumnCoords(origin.getX() + dx, origin.getZ() + dz));
        if (candidates == null) {
            return CollectionsKt.emptyList();
        }
        List<BlockPos> valid = new ArrayList<>();
        for (Object raw : candidates) {
            BlockPos pos = (BlockPos) raw;
            Vec3 foot = (Vec3) MapsKt.getValue(footPosMap, pos);
            if (Math.abs(foot.y - originFoot.y) <= 0.6) {
                valid.add(pos);
            }
        }
        return valid;
    }
}
