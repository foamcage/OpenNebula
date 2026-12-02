package zip.nebula.client.feature.foraging.harvester;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.foraging.AbstractTreeChopper;
import zip.nebula.client.feature.foraging.ForagingBlock;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingTreeCluster;
import zip.nebula.client.feature.foraging.ForagingTreeScanner;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class TreeChopperClusterHelper {
    private TreeChopperClusterHelper() {
    }

    public static List<ForagingTreeScanner.MappedTree> findCandidateClusters(AbstractTreeChopper chopper) {
        ForagingBlock foragingBlock = ForagingMacroFeature.INSTANCE.getForagingBlock();
        List<?> allTrees = ForagingTreeScanner.INSTANCE.resolveItems(foragingBlock);
        if (allTrees.isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("No trees found for " + foragingBlock.getText());
            return CollectionsKt.emptyList();
        }
        List<ForagingTreeScanner.MappedTree> candidates = new ArrayList<>();
        for (Object item : allTrees) {
            ForagingTreeScanner.MappedTree tree = (ForagingTreeScanner.MappedTree) item;
            if (isCandidateClusterValid(chopper, foragingBlock, tree)) {
                candidates.add(tree);
            }
        }
        return candidates;
    }

    private static boolean isCandidateClusterValid(
        AbstractTreeChopper chopper,
        ForagingBlock foragingBlock,
        ForagingTreeScanner.MappedTree tree
    ) {
        List<?> blocks = tree.getBlocks();
        if (blocks.isEmpty() || blocks.size() > chopper.getMaxSearchRadius() || !chopper.isClusterWithinBound(tree)) {
            return false;
        }
        List<BlockPos> intactLogs = new ArrayList<>();
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            if (foragingBlock.matchesState(WorldUtils.getLoadedBlockState(pos))) {
                intactLogs.add(pos);
            }
        }
        if (intactLogs.size() < (int) ((double) blocks.size() * 0.85)) {
            return false;
        }
        return hasAnyUnignoredBlock(intactLogs);
    }

    private static boolean hasAnyUnignoredBlock(Iterable<?> blocks) {
        for (Object item : blocks) {
            if (ForagingMacroFeature.INSTANCE.getCache().getIfPresent(item) == null) {
                return true;
            }
        }
        return false;
    }

    public static ForagingTreeScanner.MappedTree selectNearestCandidateCluster(
        AbstractTreeChopper chopper,
        List<?> candidates
    ) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        ForagingTreeScanner.MappedTree best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (Object item : candidates) {
            ForagingTreeScanner.MappedTree tree = (ForagingTreeScanner.MappedTree) item;
            double distSq = computeClusterDistSqr(chopper, tree, playerPos);
            if (best == null || distSq < bestDistSq) {
                bestDistSq = distSq;
                best = tree;
            }
        }
        return best;
    }

    private static double computeClusterDistSqr(
        AbstractTreeChopper chopper,
        ForagingTreeScanner.MappedTree tree,
        Vec3 playerPos
    ) {
        if (tree.getGroundPositions().isEmpty()) {
            return playerPos.distanceToSqr(chopper.computeClusterCenter(tree));
        }
        double bestSq = Double.MAX_VALUE;
        for (Object item : tree.getGroundPositions()) {
            double sq = playerPos.distanceToSqr(WorldUtils.centerOf((BlockPos) item));
            if (sq < bestSq) {
                bestSq = sq;
            }
        }
        return bestSq;
    }

    public static void travelToNearestUnloadedTree(AbstractTreeChopper chopper) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List<?> allTrees = ForagingTreeScanner.INSTANCE.resolveItems(ForagingMacroFeature.INSTANCE.getForagingBlock());
        ForagingTreeScanner.MappedTree nearestUnloaded = null;
        double bestDist = Double.MAX_VALUE;
        for (Object item : allTrees) {
            ForagingTreeScanner.MappedTree tree = (ForagingTreeScanner.MappedTree) item;
            if (!isEligibleUnloadedTree(chopper, tree)) {
                continue;
            }
            double dist = chopper.computeDistanceToCluster(tree, playerPos);
            if (nearestUnloaded == null || dist < bestDist) {
                bestDist = dist;
                nearestUnloaded = tree;
            }
        }
        if (nearestUnloaded == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("No valid trees in world");
            return;
        }
        BlockPos targetGround = findClosestGroundPosition(nearestUnloaded.getGroundPositions(), playerPos);
        ForagingTreeScanner.MappedTree chosenTree = nearestUnloaded;
        ForagingMacroFeature.INSTANCE.applyLabel(
            "No valid tree loaded, travelling toward the unloaded " + chosenTree.getBlockName() + " tree at " + targetGround
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(targetGround),
            ForagingMacroFeature.INSTANCE.getTravelConfig(),
            new PathfindingEngine.Settings(
                (Function1) err -> AbstractTreeChopper.onUnloadedTreePathFailed(chosenTree, targetGround, (String) err)
            ),
            null, 8, null
        );
    }

    private static boolean isEligibleUnloadedTree(AbstractTreeChopper chopper, ForagingTreeScanner.MappedTree tree) {
        if (tree.getGroundPositions().isEmpty()
            || tree.getBlocks().size() > chopper.getMaxSearchRadius()
            || !chopper.isClusterWithinBound(tree)) {
            return false;
        }
        return hasUnloadedChunk(tree.getBlocks()) && hasAnyUnignoredBlock(tree.getBlocks());
    }

    private static boolean hasUnloadedChunk(Iterable<?> blocks) {
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            if (!MinecraftAccessor.getLevel().getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                return true;
            }
        }
        return false;
    }

    public static BlockPos findClosestGroundPosition(Iterable<?> positions, Vec3 origin) {
        Iterator<?> it = positions.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        BlockPos best = (BlockPos) it.next();
        double bestSq = origin.distanceToSqr(WorldUtils.centerOf(best));
        while (it.hasNext()) {
            BlockPos pos = (BlockPos) it.next();
            double sq = origin.distanceToSqr(WorldUtils.centerOf(pos));
            if (sq < bestSq) {
                bestSq = sq;
                best = pos;
            }
        }
        return best;
    }

    public static BlockPos findGalateaTreeCenter(AbstractTreeChopper chopper) {
        ForagingTreeCluster activeTree = chopper.getActiveTreeTarget();
        if (activeTree == null) {
            BlockPos fallback = currentPlayerBlockOrZero();
            ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + fallback + " via player_fallback (no tree)");
            return fallback;
        }
        ForagingTreeScanner.MappedTree mapped = chopper.getTargetCluster();
        List<?> blocks = mapped != null ? mapped.getBlocks() : CollectionsKt.toList(activeTree.getItemSet());
        Vec3 searchOrigin = blocks.isEmpty()
            ? MinecraftAccessor.getPlayer().position()
            : BlockCentroidUtil.resolveVecForCollection((Collection<BlockPos>) blocks);
        ArmorStand stand = findNearestMatchingTreeArmorStand(searchOrigin);
        if (stand != null) {
            return resolveCenterFromArmorStand(stand, blocks);
        }
        if (blocks.isEmpty()) {
            BlockPos fallback = currentPlayerBlockOrZero();
            ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + fallback + " via player_fallback (empty tree)");
            return fallback;
        }
        return resolveCenterFromTrunkAverage(blocks);
    }

    private static BlockPos currentPlayerBlockOrZero() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player != null ? player.blockPosition() : BlockPos.ZERO;
    }

    private static ArmorStand findNearestMatchingTreeArmorStand(Vec3 searchOrigin) {
        AABB searchBounds = new AABB(
            searchOrigin.x - 16.0, searchOrigin.y - 16.0, searchOrigin.z - 16.0,
            searchOrigin.x + 16.0, searchOrigin.y + 16.0, searchOrigin.z + 16.0
        );
        Sequence<?> stands = MobHeadTextureUtil.resolveSequenceForBounds(searchBounds);
        stands = SequencesKt.filter(stands, AbstractTreeChopper.ArmorStandTypeFilter.INSTANCE);
        stands = SequencesKt.filter(stands, new AbstractTreeChopper.ArmorStandRangeFilter(searchOrigin, 15.0));
        stands = SequencesKt.filter(stands, entity -> ((ArmorStand) entity).isInvisible());
        String treeLabel = ForagingMacroFeature.INSTANCE.getForagingBlock().getText();
        stands = SequencesKt.filter(stands, entity -> StringsKt.contains(((ArmorStand) entity).getDisplayName().getString(), treeLabel, true));
        ArmorStand best = null;
        double bestDistSq = Double.MAX_VALUE;
        Iterator<?> it = stands.iterator();
        while (it.hasNext()) {
            ArmorStand candidate = (ArmorStand) it.next();
            double distSq = candidate.position().distanceToSqr(searchOrigin);
            if (best == null || distSq < bestDistSq) {
                best = candidate;
                bestDistSq = distSq;
            }
        }
        return best;
    }

    private static BlockPos resolveCenterFromArmorStand(ArmorStand stand, List<?> blocks) {
        BlockPos standBlock = BlockPos.containing(stand.getX(), stand.getY(), stand.getZ());
        int baseX = standBlock.getX();
        int baseZ = standBlock.getZ();
        int minY = blocks.isEmpty() ? standBlock.getY() : findMinY(blocks);
        BlockPos bestPos = null;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos colPos = findHighestStandableInColumn(baseX + dx, baseZ + dz, minY);
                if (colPos != null && (bestPos == null || colPos.getY() > bestPos.getY())) {
                    bestPos = colPos;
                }
            }
        }
        if (bestPos == null) {
            bestPos = new BlockPos(baseX, minY - 1, baseZ);
        }
        ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + bestPos + " via armor_stand");
        return bestPos;
    }

    private static BlockPos resolveCenterFromTrunkAverage(List<?> blocks) {
        int minY = findMinY(blocks);
        List<BlockPos> trunkLogs = new ArrayList<>();
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            if (minY + 4 <= pos.getY() && pos.getY() <= minY + 6) {
                trunkLogs.add(pos);
            }
        }
        List<?> sample = trunkLogs.isEmpty() ? blocks : trunkLogs;
        long sumX = 0L;
        long sumZ = 0L;
        for (Object item : sample) {
            BlockPos pos = (BlockPos) item;
            sumX += pos.getX();
            sumZ += pos.getZ();
        }
        int avgX = (int) ((double) sumX / (double) sample.size());
        int avgZ = (int) ((double) sumZ / (double) sample.size());
        BlockPos centerPos = findHighestStandableInColumn(avgX, avgZ, minY);
        if (centerPos == null) {
            centerPos = new BlockPos(avgX, minY - 1, avgZ);
        }
        ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + centerPos + " via trunk_average");
        return centerPos;
    }

    private static BlockPos findHighestStandableInColumn(int x, int z, int minY) {
        for (int y = minY + 4; y >= minY - 6; y--) {
            BlockPos candidate = new BlockPos(x, y, z);
            if (PlayerSpatialUtil.isStandableBlock(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    public static int findMinY(Iterable<?> blocks) {
        Iterator<?> it = blocks.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int minY = ((BlockPos) it.next()).getY();
        while (it.hasNext()) {
            int y = ((BlockPos) it.next()).getY();
            if (y < minY) {
                minY = y;
            }
        }
        return minY;
    }

    public static Vec3 computeClusterCenter(ForagingTreeScanner.MappedTree mappedTree) {
        List<?> blocks = mappedTree.getBlocks();
        int minY = findMinY(blocks);
        List<Integer> xs = new ArrayList<>(blocks.size());
        List<Integer> zs = new ArrayList<>(blocks.size());
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            xs.add(pos.getX());
            zs.add(pos.getZ());
        }
        return new Vec3(CollectionsKt.averageOfInt(xs) + 0.5, (double) minY, CollectionsKt.averageOfInt(zs) + 0.5);
    }

    public static boolean hasHoneyNearCenter(AbstractTreeChopper chopper, ForagingTreeScanner.MappedTree tree) {
        if (tree.getBlocks().isEmpty()) {
            return false;
        }
        BlockPos center = BlockPos.containing(chopper.computeClusterCenter(tree));
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, -4, -4), center.offset(4, 4, 4))) {
            if (pos.distSqr(center) <= 16.0) {
                Object block = WorldUtils.getBlockStateOrCached(pos).getBlock();
                if (Objects.equals(block, Blocks.HONEY_BLOCK) || Objects.equals(block, Blocks.HONEYCOMB_BLOCK)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isMiningBlockedByEntity(AbstractTreeChopper chopper) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof EntityHitResult entityHit)) {
            return false;
        }
        Entity blockingEntity = entityHit.getEntity();
        if (blockingEntity == null || !BlockMiningController.INSTANCE.isRunning() || RotationController.INSTANCE.isRunning()) {
            return false;
        }
        ForagingTreeCluster activeTree = chopper.getActiveTreeTarget();
        BlockPos targetPos = activeTree != null ? activeTree.getBlockPos() : null;
        if (targetPos == null) {
            return false;
        }
        BlockMiningController.MiningSettings config = chopper.getActiveWalkHandle();
        double reach = config != null ? config.getReach() : 4.2;
        Rotation clearRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, targetPos, reach, null,
            false, false, false, false, false, false, false, null, 2044, null
        );
        if (clearRot != null && !(RaycastUtil.raycastCombinedByRotationDefault(
            RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(),
            clearRot, reach, reach, null, false, false, null, 240, null
        ) instanceof EntityHitResult)) {
            if (blockingEntity instanceof LivingEntity living
                && HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, living, null, 1, null)) {
                RotationController.invokeWithDefaults(
                    RotationController.INSTANCE,
                    new BlockAim(targetPos, reach),
                    new AimSettings(config.getRotationDurationModifier()),
                    false, 4, null
                );
                return true;
            }
            return false;
        }
        ForagingMacroFeature.INSTANCE.applyLabel(blockingEntity.getName().getString() + " blocks mining target " + targetPos + ", trying another");
        if (config != null && config.getFailCallback() != null) {
            config.getFailCallback().run();
        }
        return true;
    }

    public static BlockPos resolveStandPositionNearCenter(BlockPos center) {
        BlockPos routeCenter = ForagingMacroFeature.INSTANCE.getBlockPos();
        if (routeCenter != null) {
            ForagingMacroFeature.INSTANCE.applyLabel("Fig center: " + routeCenter + " via foraging_route");
            return routeCenter;
        }
        if (isSafeStandable(center)) {
            return center;
        }
        for (int ring = 1; ring < 4; ring++) {
            BlockPos bestInRing = findBestSafeStandInRing(center, ring);
            if (bestInRing != null) {
                return bestInRing;
            }
        }
        return null;
    }

    private static BlockPos findBestSafeStandInRing(BlockPos center, int ring) {
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int dx = -ring; dx <= ring; dx++) {
            for (int dz = -ring; dz <= ring; dz++) {
                if (Math.abs(dx) != ring && Math.abs(dz) != ring) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos candidate = new BlockPos(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (isSafeStandable(candidate)) {
                        double distSq = WorldUtils.centerOf(candidate).distanceToSqr(WorldUtils.centerOf(center));
                        if (distSq < bestDistSq) {
                            bestDistSq = distSq;
                            best = candidate;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static boolean isSafeStandable(BlockPos pos) {
        return PlayerSpatialUtil.isStandableBlock(pos)
            && PathGeometryHelper.INSTANCE.findAdjacentDropOffs(pos).isEmpty();
    }
}
