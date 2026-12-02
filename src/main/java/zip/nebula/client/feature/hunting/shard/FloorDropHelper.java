package zip.nebula.client.feature.hunting.shard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class FloorDropHelper {

    private FloorDropHelper() {
    }

    public static boolean isInIcyBiome(BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        return -155 <= x && x < -56 && 0 <= y && y < 121 && -115 <= z && z < -7;
    }

    public static Rotation resolveDirectRotation(BlockPos pos) {
        Vec3 aimPoint = WorldUtils.topCenterOf(pos).add(0.0, -0.01, 0.0);
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        if (eyePos.distanceTo(aimPoint) > MinecraftAccessor.getPlayer().blockInteractionRange()) {
            return null;
        }
        BlockHitResult hitResult = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            eyePos,
            aimPoint,
            false,
            false,
            false,
            false,
            null,
            124,
            null
        );
        if (hitResult.getType() != Type.BLOCK || !Objects.equals(hitResult.getBlockPos(), pos)) {
            return null;
        }
        return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, aimPoint, null, 2, null);
    }

    public static BlockPos selectBestDropTarget(Set<BlockPos> candidates) {
        boolean avoidIcy = !isInIcyBiome(MinecraftAccessor.getPlayer().blockPosition());
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Comparator<BlockPos> candidateComparator = (first, second) -> {
            int regionCmp = ComparisonsKt.compareValues(
                avoidIcy && isInIcyBiome(first),
                avoidIcy && isInIcyBiome(second)
            );
            if (regionCmp != 0) {
                return regionCmp;
            }
            return ComparisonsKt.compareValues(
                first.distToCenterSqr(playerPos),
                second.distToCenterSqr(playerPos)
            );
        };
        List<BlockPos> nearestFive = CollectionsKt.take(
            CollectionsKt.sortedWith(candidates, candidateComparator),
            5
        );
        Vec3 snappedStart = PathGeometryHelper.INSTANCE.getSnappedStartPos();
        List<Pair<BlockPos, Double>> scored = scoreCandidates(nearestFive, snappedStart);
        Comparator<Pair<BlockPos, Double>> scoredComparator = (first, second) -> {
            int regionCmp = ComparisonsKt.compareValues(
                avoidIcy && isInIcyBiome(first.getFirst()),
                avoidIcy && isInIcyBiome(second.getFirst())
            );
            if (regionCmp != 0) {
                return regionCmp;
            }
            return ComparisonsKt.compareValues(first.getSecond(), second.getSecond());
        };
        Pair<BlockPos, Double> best = CollectionsKt.minWithOrNull(scored, scoredComparator);
        return best != null ? best.getFirst() : null;
    }

    private static List<Pair<BlockPos, Double>> scoreCandidates(
        List<BlockPos> candidates,
        Vec3 snappedStart
    ) {
        List<Pair<BlockPos, Double>> scored = new ArrayList<>();
        for (BlockPos pos : candidates) {
            Double cost = computeCandidateCost(pos, snappedStart);
            if (cost != null) {
                scored.add(TuplesKt.to(pos, cost));
            }
        }
        return scored;
    }

    private static Double computeCandidateCost(BlockPos pos, Vec3 snappedStart) {
        if (resolveDirectRotation(pos) != null) {
            return 0.0;
        }
        PathResult pathResult = PathfindingEngine.resolveWalkRoute(
            PathfindingEngine.INSTANCE,
            snappedStart,
            WorldUtils.topCenterOf(pos),
            DurationKt.toDuration(50, DurationUnit.MILLISECONDS),
            null,
            null,
            false,
            false,
            88,
            null
        );
        if (pathResult == null) {
            return null;
        }
        List<KeyNode> keynodes = pathResult.getKeynodes();
        if (keynodes == null) {
            return null;
        }
        double totalDistance = 0.0;
        for (int index = 0; index + 1 < keynodes.size(); index++) {
            Vec3 from = keynodes.get(index).createPosition();
            Vec3 to = keynodes.get(index + 1).createPosition();
            totalDistance += from.distanceTo(to);
        }
        return totalDistance;
    }
}
