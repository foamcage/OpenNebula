package zip.nebula.client.feature.rift.mining;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.feature.rift.TimiteMacroFeature;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BlockBoundsUtil.BlockBounds;
import zip.nebula.client.util.math.BlockBoundsUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class TimiteVeinScanner {
    public static final List<BlockPos> VEIN_SEEDS = List.of(
        new BlockPos(17, 123, 40),
        new BlockPos(4, 117, 17),
        new BlockPos(-2, 117, 24),
        new BlockPos(10, 116, 35),
        new BlockPos(-2, 114, 50),
        new BlockPos(4, 114, 56),
        new BlockPos(15, 112, 44),
        new BlockPos(15, 109, 59),
        new BlockPos(15, 107, 47),
        new BlockPos(31, 104, 37),
        new BlockPos(19, 106, 38),
        new BlockPos(17, 104, 32),
        new BlockPos(28, 103, 28),
        new BlockPos(13, 101, 21),
        new BlockPos(23, 95, 7),
        new BlockPos(25, 95, 14)
    );

    public static final Set<BlockPos> IGNORED_POSITIONS = Set.of(
        new BlockPos(24, 98, 14),
        new BlockPos(24, 99, 14),
        new BlockPos(16, 105, 30),
        new BlockPos(11, 118, 37),
        new BlockPos(20, 103, 37)
    );

    public static final Set<KClass<?>> NON_STANDABLE_BLOCK_CLASSES = Set.of(
        Reflection.getOrCreateKotlinClass(FenceBlock.class),
        Reflection.getOrCreateKotlinClass(WallBlock.class),
        Reflection.getOrCreateKotlinClass(StainedGlassPaneBlock.class)
    );

    private static final int MAX_VEIN_BLOCKS = 32;
    private static final double MAX_SEED_DISTANCE = 16.0;
    private static final double INTERACTION_RANGE = 4.5;

    private TimiteVeinScanner() {
    }

    public static List<TimiteMacroFeature.Vein> createInitialVeins() {
        List<TimiteMacroFeature.Vein> veins = new ArrayList<>(VEIN_SEEDS.size());
        for (BlockPos seed : VEIN_SEEDS) {
            veins.add(new TimiteMacroFeature.Vein(seed));
        }
        return veins;
    }

    @SuppressWarnings("unchecked")
    public static List<BlockPos> collectTargetableBlocks(
        TimiteMacroFeature.Vein vein,
        DyeColor targetColor,
        Cache<BlockPos, Unit> ignoredBlocksCache
    ) {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos pos : (Set<BlockPos>) vein.getBlocks()) {
            if (ignoredBlocksCache.getIfPresent(pos) != null) {
                continue;
            }
            Block block = WorldUtils.getBlockStateOrCached(pos).getBlock();
            DyeColor paneColor = TimiteCraftingHelper.resolvePaneColor(block);
            if (paneColor != null && TimiteCraftingHelper.canAgeFromTo(paneColor, targetColor)) {
                result.add(pos);
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public static void expandVein(TimiteMacroFeature.Vein vein) {
        ArrayDeque<BlockPos> queue = seedFloodQueue(vein);
        if (queue.isEmpty()) {
            BlockPos fallbackSeed = findNearestPaneAroundSeed(vein.getSeed());
            if (fallbackSeed != null) {
                queue.add(fallbackSeed);
            }
        }
        Set<BlockPos> discovered = floodFillPanes(vein.getSeed(), queue);
        Set<BlockPos> veinBlocks = (Set<BlockPos>) vein.getBlocks();
        for (BlockPos pos : discovered) {
            if (!IGNORED_POSITIONS.contains(pos)) {
                veinBlocks.add(pos);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static ArrayDeque<BlockPos> seedFloodQueue(TimiteMacroFeature.Vein vein) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos pos : (Set<BlockPos>) vein.getBlocks()) {
            if (!IGNORED_POSITIONS.contains(pos) && isGlassPane(pos)) {
                queue.add(pos);
            }
        }
        if (isGlassPane(vein.getSeed())) {
            queue.add(vein.getSeed());
        }
        return queue;
    }

    private static BlockPos findNearestPaneAroundSeed(BlockPos seed) {
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        double[] bestDist = {Double.MAX_VALUE};
        BlockPos[] bestPos = {null};
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            seed.getX() - 3,
            seed.getY() - 3,
            seed.getZ() - 3,
            seed.getX() + 3,
            seed.getY() + 3,
            seed.getZ() + 3,
            entry -> {
                if (IGNORED_POSITIONS.contains(entry.pos)) {
                    return;
                }
                if (!(entry.state.getBlock() instanceof StainedGlassPaneBlock)) {
                    return;
                }
                double dist = WorldUtils.blockDistance(entry.pos, seed);
                if (dist < bestDist[0]) {
                    bestDist[0] = dist;
                    bestPos[0] = entry.toImmutablePos();
                }
            }
        );
        return bestPos[0];
    }

    private static Set<BlockPos> floodFillPanes(BlockPos seed, ArrayDeque<BlockPos> queue) {
        Set<BlockPos> visited = new LinkedHashSet<>();
        while (!queue.isEmpty() && visited.size() < MAX_VEIN_BLOCKS) {
            BlockPos current = queue.removeFirst();
            if (!visited.add(current)) {
                continue;
            }
            if (WorldUtils.blockDistance(current, seed) > MAX_SEED_DISTANCE || !isGlassPane(current)) {
                continue;
            }
            enqueueNeighborPanes(current, visited, queue);
        }
        return visited;
    }

    private static void enqueueNeighborPanes(BlockPos center, Set<BlockPos> visited, ArrayDeque<BlockPos> queue) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    BlockPos neighbor = center.offset(dx, dy, dz);
                    if (!visited.contains(neighbor) && isGlassPane(neighbor)) {
                        queue.add(neighbor);
                    }
                }
            }
        }
    }

    private static boolean isGlassPane(BlockPos pos) {
        return WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof StainedGlassPaneBlock;
    }

    @SuppressWarnings("unchecked")
    public static TimiteMacroFeature.Vein selectBestVein(
        List<TimiteMacroFeature.Vein> veins,
        DyeColor targetColor,
        Cache<BlockPos, Unit> ignoredBlocksCache,
        Cache<BlockPos, Unit> cooldownSeedsCache
    ) {
        for (TimiteMacroFeature.Vein candidate : veins) {
            expandVein(candidate);
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        TimiteMacroFeature.Vein bestVein = null;
        double bestScore = Double.MAX_VALUE;
        for (TimiteMacroFeature.Vein candidate : veins) {
            if (cooldownSeedsCache.getIfPresent(candidate.getSeed()) != null) {
                continue;
            }
            List<BlockPos> targetable = collectTargetableBlocks(candidate, targetColor, ignoredBlocksCache);
            if (targetable.isEmpty()) {
                continue;
            }
            if (VeinContestTracker.findEarliestClaimOnBlocksDefault(VeinContestTracker.INSTANCE, candidate.getBlocks(), null, 2, null) != null) {
                continue;
            }
            double score = minDistanceToBlocks(playerPos, targetable) - targetable.size();
            if (score < bestScore) {
                bestScore = score;
                bestVein = candidate;
            }
        }
        return bestVein;
    }

    private static double minDistanceToBlocks(Vec3 origin, List<BlockPos> blocks) {
        double minDistance = Double.MAX_VALUE;
        for (BlockPos pos : blocks) {
            double dist = WorldUtils.centerOf(pos).distanceTo(origin);
            if (dist < minDistance) {
                minDistance = dist;
            }
        }
        return minDistance;
    }

    public static BlockPos findBestStandSpot(List<BlockPos> targetBlocks, Cache<BlockPos, Unit> rejectedStandSpots) {
        BlockBounds bounds = BlockBoundsUtil.enclosing(targetBlocks, 0);
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        double[] bestScore = {Double.MAX_VALUE};
        BlockPos[] bestStandPos = {null};
        BlockQueryUtil.forEachBlockInBox(
            accessor,
            bounds.minX() - 5,
            bounds.minY() - 5,
            bounds.minZ() - 5,
            bounds.maxX() + 5,
            bounds.maxY() + 1,
            bounds.maxZ() + 5,
            entry -> {
                if (!isEligibleStandBlock(entry.pos, entry.state, rejectedStandSpots)) {
                    return;
                }
                double score = scoreStandCandidate(entry.pos, entry.state, targetBlocks);
                if (score < bestScore[0]) {
                    bestScore[0] = score;
                    bestStandPos[0] = entry.toImmutablePos();
                }
            }
        );
        return bestStandPos[0];
    }

    private static boolean isEligibleStandBlock(
        BlockPos pos,
        BlockState state,
        Cache<BlockPos, Unit> rejectedStandSpots
    ) {
        if (rejectedStandSpots.getIfPresent(pos) != null) {
            return false;
        }
        KClass<?> blockKClass = Reflection.getOrCreateKotlinClass(state.getBlock().getClass());
        if (NON_STANDABLE_BLOCK_CLASSES.contains(blockKClass)) {
            return false;
        }
        return PlayerSpatialUtil.isStandableBlockState(pos, state);
    }

    private static double scoreStandCandidate(BlockPos standPos, BlockState state, List<BlockPos> targetBlocks) {
        double topY = standPos.getY() + state.getCollisionShape(MinecraftAccessor.getLevel(), standPos).max(Axis.Y);
        Vec3 feetPos = new Vec3(standPos.getX() + 0.5, topY, standPos.getZ() + 0.5);
        Vec3 eyePos = feetPos.add(0.0, MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
        int visibleCount = countVisibleTargetsFromEye(eyePos, targetBlocks);
        if (visibleCount == 0) {
            return Double.MAX_VALUE;
        }
        double minEyeDist = minDistanceToBlocks(eyePos, targetBlocks);
        double totalDeviation = 0.0;
        for (BlockPos target : targetBlocks) {
            totalDeviation += Math.abs(eyePos.distanceTo(WorldUtils.centerOf(target)) - 2.0);
        }
        double avgDeviation = totalDeviation / targetBlocks.size();
        double walkDist = feetPos.distanceTo(MinecraftAccessor.getPlayer().position());
        return walkDist - visibleCount * 4.0 + avgDeviation * 2.0 + Math.max(2.0 - minEyeDist, 0.0);
    }

    private static int countVisibleTargetsFromEye(Vec3 eyePos, List<BlockPos> targetBlocks) {
        int visible = 0;
        for (BlockPos target : targetBlocks) {
            Rotation aim = Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION,
                target,
                INTERACTION_RANGE,
                eyePos,
                true,
                false,
                false,
                false,
                false,
                false,
                false,
                null,
                1968,
                null
            );
            if (aim != null) {
                visible++;
            }
        }
        return visible;
    }

    public static List<BlockPos> filterReachableTargets(List<BlockPos> candidates) {
        List<BlockPos> reachable = new ArrayList<>();
        for (BlockPos pos : candidates) {
            Rotation aim = Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION,
                pos,
                INTERACTION_RANGE,
                null,
                true,
                false,
                false,
                false,
                false,
                false,
                false,
                null,
                2020,
                null
            );
            if (aim != null) {
                reachable.add(pos);
            }
        }
        return reachable;
    }

    public static BlockPos findClosestByRotation(List<BlockPos> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        BlockPos bestPos = null;
        float bestAngularDist = Float.MAX_VALUE;
        for (BlockPos pos : candidates) {
            Rotation targetRot = Rotation.Companion.invokeWithDefaultsSecondary(
                Rotation.COMPANION,
                WorldUtils.centerOf(pos),
                null,
                2,
                null
            );
            float dist = targetRot.computeDistance(currentRot);
            if (Float.compare(dist, bestAngularDist) < 0) {
                bestAngularDist = dist;
                bestPos = pos;
            }
        }
        return bestPos;
    }

    public static RemotePlayer findBlockingRemotePlayer() {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        BlockHitResult blockHit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            eyePos,
            Rotation.COMPANION.getRotationSecondary(),
            INTERACTION_RANGE,
            false,
            false,
            false,
            false,
            null,
            248,
            null
        );
        EntityHitResult entityHit = RaycastUtil.raycastEntityDefault(
            RaycastUtil.INSTANCE,
            eyePos,
            blockHit.getLocation(),
            null,
            4,
            null
        );
        Entity hitEntity = entityHit != null ? entityHit.getEntity() : null;
        if (hitEntity instanceof RemotePlayer remotePlayer && MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer)) {
            return remotePlayer;
        }
        return null;
    }
}
