package zip.nebula.client.feature.hunting.shard;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.hunting.MudwormEspFeature;
import zip.nebula.client.feature.hunting.MudwormShardFeature;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class MudwormShardHelper {

    private MudwormShardHelper() {
    }

    public static Set<BlockPos> collectValidTargets(
        SkyBlockProfileTracker.Stage targetIsland,
        Cache<BlockPos, Unit> recentSkippedCache,
        Cache<BlockPos, Unit> occupiedCache
    ) {
        WorldCachingHudFeature.ChunkBounds chunkBounds =
            (WorldCachingHudFeature.ChunkBounds) WorldCachingHudFeature.INSTANCE
                .getENTRIES_BY_KEY()
                .get(targetIsland);
        Set<BlockPos> excluded = SetsKt.plus(
            recentSkippedCache.asMap().keySet(),
            occupiedCache.asMap().keySet()
        );
        Iterable<BlockPos> rawCandidates = MudwormEspFeature.INSTANCE.collectTrackedSet(excluded);
        List<BlockPos> inBounds = filterInBounds(rawCandidates, targetIsland, chunkBounds);
        List<BlockPos> unoccupied = filterUnoccupied(inBounds, occupiedCache);
        return CollectionsKt.toSet(unoccupied);
    }

    private static List<BlockPos> filterInBounds(
        Iterable<BlockPos> candidates,
        SkyBlockProfileTracker.Stage targetIsland,
        WorldCachingHudFeature.ChunkBounds chunkBounds
    ) {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos pos : candidates) {
            boolean validElevation = targetIsland != SkyBlockProfileTracker.Stage.GALATEA || pos.getY() >= 79;
            boolean insideBounds = chunkBounds == null || chunkBounds.canBlockPos(pos);
            if (validElevation && insideBounds) {
                result.add(pos);
            }
        }
        return result;
    }

    private static List<BlockPos> filterUnoccupied(
        List<BlockPos> candidates,
        Cache<BlockPos, Unit> occupiedCache
    ) {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos pos : candidates) {
            if (hasBlockingEntityAbove(pos)) {
                occupiedCache.put(pos, Unit.INSTANCE);
            } else {
                result.add(pos);
            }
        }
        return result;
    }

    private static boolean hasBlockingEntityAbove(BlockPos pos) {
        AABB bounds = new AABB(pos.above()).inflate(0.3, 1.0, 0.3);
        Sequence entities = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(bounds),
            MudwormShardFeature.LivingEntityFilter.INSTANCE
        );
        Iterator iterator = entities.iterator();
        while (iterator.hasNext()) {
            LivingEntity entity = (LivingEntity) iterator.next();
            if (!(entity instanceof ArmorStand)
                && !Objects.equals(entity, MinecraftAccessor.getPlayer())
                && Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(entity), pos)) {
                return true;
            }
        }
        return false;
    }

    public static BlockPos findClosestTarget(Set<BlockPos> candidates, Vec3 origin) {
        BlockPos bestPos = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (BlockPos candidate : candidates) {
            double distSq = candidate.distToCenterSqr(origin);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                bestPos = candidate;
            }
        }
        return bestPos;
    }

    public static int findClosestWaypointIndex(List<BlockPos> waypoints, Vec3 origin) {
        int bestIndex = 0;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (int index = 0; index < waypoints.size(); index++) {
            double distSq = waypoints.get(index).distToCenterSqr(origin);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                bestIndex = index;
            }
        }
        return bestIndex;
    }
}
