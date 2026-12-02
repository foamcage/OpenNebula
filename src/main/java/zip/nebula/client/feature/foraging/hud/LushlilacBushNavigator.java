package zip.nebula.client.feature.foraging.hud;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.foraging.ForagingAxeManager;
import zip.nebula.client.feature.foraging.LushlilacFeature;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class LushlilacBushNavigator {
    private LushlilacBushNavigator() {
    }

    public static Set<BlockPos> decodeBushTable(String payload) {
        if (payload == null) {
            return null;
        }
        LushlilacFeature.LazyValueArrayHolder decoded;
        try {
            decoded = (LushlilacFeature.LazyValueArrayHolder) NebulaRuntime.getJSON().decodeFromString(
                LushlilacFeature.LazyValueArrayHolder.COMPANION.getKSerializer(),
                payload
            );
        } catch (IllegalArgumentException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode Lushlilac bush table payload", ex);
            return null;
        }
        if (decoded == null || decoded.getBushes().isEmpty()) {
            return null;
        }
        Set<BlockPos> parsedBushes = new HashSet<>();
        for (Object item : decoded.getBushes()) {
            List<?> coords = (List<?>) item;
            parsedBushes.add(
                new BlockPos(
                    ((Number) coords.get(0)).intValue(),
                    ((Number) coords.get(1)).intValue(),
                    ((Number) coords.get(2)).intValue()
                )
            );
        }
        return parsedBushes;
    }

    public static boolean isLoadedFloweringAzalea(BlockPos pos) {
        return MinecraftAccessor.getLevel().isLoaded(pos)
            && WorldUtils.getBlockStateOrCached(pos).is(Blocks.FLOWERING_AZALEA);
    }

    public static BlockPos selectNearestAvailableBush(
        Set<?> bushPositions,
        Cache<Object, Object> skippedCache
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        List<RemotePlayer> remotePlayers = collectValidRemotePlayers();
        BlockPos bestBush = null;
        double bestScore = Double.MAX_VALUE;
        for (Object item : bushPositions) {
            BlockPos pos = (BlockPos) item;
            if (!isBushCandidateAvailable(pos, skippedCache, remotePlayers)) {
                continue;
            }
            double score = computeBushSelectionCost(player, pos);
            if (score < bestScore) {
                bestScore = score;
                bestBush = pos;
            }
        }
        return bestBush;
    }

    private static List<RemotePlayer> collectValidRemotePlayers() {
        Sequence<?> entities = MobHeadTextureUtil.getSequence();
        Sequence<?> remotes = SequencesKt.filter(entities, LushlilacFeature.ConsumerCallback.INSTANCE);
        return (List<RemotePlayer>) (List<?>) SequencesKt.toList(
            SequencesKt.filter(remotes, remote -> LushlilacFeature.matchesRemotePlayer((RemotePlayer) remote))
        );
    }

    private static boolean isBushCandidateAvailable(
        BlockPos pos,
        Cache<Object, Object> skippedCache,
        List<RemotePlayer> remotePlayers
    ) {
        if (!isLoadedFloweringAzalea(pos) || skippedCache.getIfPresent(pos) != null) {
            return false;
        }
        Vec3 center = Vec3.atCenterOf(pos);
        for (RemotePlayer remote : remotePlayers) {
            if (remote.distanceToSqr(center) < 9.0) {
                return false;
            }
        }
        return true;
    }

    private static double computeBushSelectionCost(LocalPlayer player, BlockPos pos) {
        return player.position().distanceTo(Vec3.atCenterOf(pos))
            + Math.abs((double) pos.getY() - player.getY()) * 1.5;
    }

    public static BlockPos findWalkableStandSpot(
        BlockPos bushPos,
        Set<?> allBushes,
        Set<?> triedStandSpots
    ) {
        HashSet<BlockPos> excluded = new HashSet<>((Set<BlockPos>) SetsKt.plus((Set) allBushes, (Iterable) triedStandSpots));
        Sequence<BlockPos> candidates = SequencesKt.take(
            SequencesKt.generateSequence((Function0<BlockPos>) () -> nextStandCandidate(bushPos, excluded)),
            3
        );
        Iterator<BlockPos> iterator = candidates.iterator();
        while (iterator.hasNext()) {
            BlockPos candidate = iterator.next();
            if (hasEscapeWalkPath(WorldUtils.topCenterOf(candidate)) && hasClearBushLineOfSight(candidate, bushPos)) {
                return candidate;
            }
        }
        return null;
    }

    private static BlockPos nextStandCandidate(BlockPos bushPos, HashSet<BlockPos> excluded) {
        BlockPos candidate = ForagingAxeManager.invokeWithDefaults(
            ForagingAxeManager.INSTANCE,
            bushPos,
            3.75,
            excluded,
            SetsKt.emptySet(),
            null,
            16,
            null
        );
        if (candidate != null) {
            excluded.add(candidate);
        }
        return candidate;
    }

    public static boolean hasEscapeWalkPath(Vec3 origin) {
        List<Vec3> exitPoints = new ArrayList<>(8);
        for (int idx = 0; idx < 8; idx++) {
            double angle = (double) idx * Math.PI / 4.0;
            Vec3 ground = PathGeometryHelper.INSTANCE.findGroundBelow(
                origin.add(Math.cos(angle) * 4.0, 1.0, Math.sin(angle) * 4.0),
                3
            );
            if (ground != null) {
                exitPoints.add(ground);
            }
        }
        return !exitPoints.isEmpty()
            && PathfindingEngine.resolveWalkPath(
                PathfindingEngine.INSTANCE,
                origin,
                exitPoints,
                0.0F,
                4000,
                false,
                false,
                52,
                null
            ).isEnabled();
    }

    public static boolean hasClearBushLineOfSight(BlockPos standPos, BlockPos bushPos) {
        Vec3 eyeFromStand = WorldUtils.topCenterOf(standPos)
            .add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        return RaycastUtil.raycastEntityDefault(
            RaycastUtil.INSTANCE,
            eyeFromStand,
            WorldUtils.centerOf(bushPos),
            null,
            4,
            null
        ) == null;
    }

    public static void startBushWalkPath(
        BlockPos standPos,
        BlockPos bushPos,
        MacroTravelSettings travelSettings,
        Runnable onComplete,
        Function1<String, Unit> onFailure
    ) {
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(standPos),
            travelSettings,
            new PathfindingEngine.Settings(
                onComplete,
                onFailure,
                null,
                0.0,
                WorldUtils.centerOf(bushPos),
                null,
                0.0,
                false,
                0L,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                131052,
                null
            ),
            null,
            8,
            null
        );
    }
}
