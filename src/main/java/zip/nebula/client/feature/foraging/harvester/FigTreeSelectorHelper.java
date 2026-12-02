package zip.nebula.client.feature.foraging.harvester;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.foraging.FigTreeHarvester;
import zip.nebula.client.feature.foraging.FigTreeHarvester.PrimaryPositionEntry;
import zip.nebula.client.feature.foraging.FigTreeHarvester.SecondaryPositionEntry;
import zip.nebula.client.feature.foraging.ForagingAxeManager;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingTreeCluster;
import zip.nebula.client.feature.foraging.ForagingTreeScanner;
import zip.nebula.client.feature.foraging.TreeLogClusterScanner;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class FigTreeSelectorHelper {
    private FigTreeSelectorHelper() {
    }

    public static BlockPos findFigTreeCenter(FigTreeHarvester self) {
        List<BlockPos> blocks = collectKnownTreeBlocks(self);
        if (blocks.isEmpty()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            BlockPos fallback = player != null ? player.blockPosition() : BlockPos.ZERO;
            ForagingMacroFeature.INSTANCE.applyLabel("Fig center: " + fallback + " via player_fallback (no blocks)");
            return fallback;
        }
        Vec3 searchOrigin = BlockCentroidUtil.resolveVecForCollection(blocks);
        ArmorStand stand = findNearestFigArmorStand(searchOrigin);
        int baseX;
        int baseZ;
        String source;
        if (stand != null) {
            BlockPos standPos = BlockPos.containing(stand.getX(), stand.getY(), stand.getZ());
            baseX = standPos.getX();
            baseZ = standPos.getZ();
            source = "armor stand";
        } else {
            int[] trunkAvg = computeTrunkAverageXZ(blocks, self.count);
            baseX = trunkAvg[0];
            baseZ = trunkAvg[1];
            source = "trunk average";
        }
        int groundSearchY = self.count - 1;
        BlockPos bestPos = findLowestStandableAroundBase(baseX, baseZ, self.count);
        if (bestPos == null) {
            bestPos = new BlockPos(baseX, groundSearchY, baseZ);
        }
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Fig center: " + bestPos + " via " + source + " (groundSearch from Y=" + groundSearchY + ")"
        );
        return bestPos;
    }

    private static List<BlockPos> collectKnownTreeBlocks(FigTreeHarvester self) {
        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        if (targetCluster != null) {
            return targetCluster.getBlocks();
        }
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        if (activeTree != null) {
            return CollectionsKt.toList(activeTree.getItemSet());
        }
        return CollectionsKt.emptyList();
    }

    private static ArmorStand findNearestFigArmorStand(Vec3 searchOrigin) {
        AABB bounds = new AABB(
            searchOrigin.x - 16.0, searchOrigin.y - 16.0, searchOrigin.z - 16.0,
            searchOrigin.x + 16.0, searchOrigin.y + 16.0, searchOrigin.z + 16.0
        );
        Sequence<?> seq = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        seq = SequencesKt.filter(seq, FigTreeHarvester.Holder.INSTANCE);
        seq = SequencesKt.filter(seq, new FigTreeHarvester.PositionEntry(searchOrigin, 15.0));
        seq = SequencesKt.filter(seq, e -> ((ArmorStand) e).isInvisible());
        String label = ForagingMacroFeature.INSTANCE.getForagingBlock().getText();
        seq = SequencesKt.filter(seq, e -> StringsKt.contains(((ArmorStand) e).getDisplayName().getString(), label, true));
        ArmorStand best = null;
        double bestDistSq = Double.MAX_VALUE;
        Iterator<?> it = seq.iterator();
        while (it.hasNext()) {
            ArmorStand stand = (ArmorStand) it.next();
            double distSq = stand.position().distanceToSqr(searchOrigin);
            if (best == null || distSq < bestDistSq) {
                best = stand;
                bestDistSq = distSq;
            }
        }
        return best;
    }

    private static int[] computeTrunkAverageXZ(List<BlockPos> blocks, int minY) {
        List<BlockPos> trunkLogs = new ArrayList<>();
        for (BlockPos pos : blocks) {
            if (minY + 4 <= pos.getY() && pos.getY() <= minY + 6) {
                trunkLogs.add(pos);
            }
        }
        List<BlockPos> sample = trunkLogs.isEmpty() ? blocks : trunkLogs;
        List<Integer> xs = new ArrayList<>(sample.size());
        List<Integer> zs = new ArrayList<>(sample.size());
        for (BlockPos pos : sample) {
            xs.add(pos.getX());
            zs.add(pos.getZ());
        }
        return new int[]{(int) CollectionsKt.averageOfInt(xs), (int) CollectionsKt.averageOfInt(zs)};
    }

    private static BlockPos findLowestStandableAroundBase(int baseX, int baseZ, int minY) {
        BlockPos bestPos = null;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int y = minY - 6; y <= minY + 2; y++) {
                    BlockPos candidate = new BlockPos(baseX + dx, y, baseZ + dz);
                    if (PlayerSpatialUtil.isStandableBlock(candidate)) {
                        if (bestPos == null || candidate.getY() < bestPos.getY()) {
                            bestPos = candidate;
                        }
                        break;
                    }
                }
            }
        }
        return bestPos;
    }

    public static PrimaryPositionEntry selectRepositionStand(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        BlockPos center = self.blockPos;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Level level = MinecraftAccessor.getLevel();
        if (activeTree == null || center == null || player == null || level == null) {
            return null;
        }
        List<BlockPos> remainingLogs = collectHandleableLogs(activeTree.getItemSet());
        if (remainingLogs.isEmpty()) {
            return null;
        }
        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        Set<?> treeBlocks = targetCluster != null ? CollectionsKt.toHashSet(targetCluster.getBlocks()) : SetsKt.emptySet();
        double eyeHeight = MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player);
        List<SecondaryPositionEntry> candidates = scanStandCandidates(self, center, level, treeBlocks, remainingLogs, eyeHeight);
        if (candidates.isEmpty()) {
            return null;
        }
        Vec3 playerPos = player.position();
        List<SecondaryPositionEntry> topFive = CollectionsKt.take(
            CollectionsKt.sortedWith(candidates, createSecondaryEntryComparator(playerPos)), 5
        );
        List<PrimaryPositionEntry> evaluated = evaluateTopStandCandidates(topFive);
        PrimaryPositionEntry best = CollectionsKt.maxWithOrNull(evaluated, createPrimaryEntryComparator(playerPos));
        if (best != null) {
            ForagingMacroFeature.INSTANCE.applyLabel(
                "REPOSITION: " + best.getCount() + " blocks reachable from " + best.getBlockPos()
                    + ", first hit at " + NebulaRuntime.resolveTextEntry(best.getPosition())
                    + " (" + candidates.size() + " spots with blocks around)"
            );
        }
        return best;
    }

    private static List<BlockPos> collectHandleableLogs(Set<?> source) {
        List<BlockPos> list = new ArrayList<>();
        for (Object item : source) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)) {
                list.add(pos);
            }
        }
        return list;
    }

    private static List<SecondaryPositionEntry> scanStandCandidates(
        FigTreeHarvester self,
        BlockPos center,
        Level level,
        Set<?> treeBlocks,
        List<BlockPos> remainingLogs,
        double eyeHeight
    ) {
        List<SecondaryPositionEntry> candidates = new ArrayList<>();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (dx * dx + dz * dz > 25) {
                    continue;
                }
                for (int dy = -3; dy <= 3; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (isValidRepositionBlock(self, pos, treeBlocks)) {
                        Vec3 feetPos = computeBlockStandFeetPos(level, pos);
                        List<BlockPos> nearby = filterLogsNearStandBand(remainingLogs, eyeHeight, feetPos);
                        if (!nearby.isEmpty()) {
                            candidates.add(new SecondaryPositionEntry(pos, feetPos, nearby));
                        }
                    }
                }
            }
        }
        return candidates;
    }

    private static boolean isValidRepositionBlock(FigTreeHarvester self, BlockPos pos, Set<?> treeBlocks) {
        return !self.itemSet.contains(pos)
            && !treeBlocks.contains(pos)
            && PlayerSpatialUtil.isStandableBlock(pos)
            && PathGeometryHelper.INSTANCE.findAdjacentDropOffs(pos).isEmpty();
    }

    private static Vec3 computeBlockStandFeetPos(Level level, BlockPos pos) {
        VoxelShape shape = WorldUtils.getBlockStateOrCached(pos).getCollisionShape(level, pos);
        double shapeTop = shape.max(Direction.Axis.Y);
        if (Double.isInfinite(shapeTop) || Double.isNaN(shapeTop) || shapeTop <= 0.0) {
            shapeTop = 1.0;
        }
        return new Vec3(pos.getX() + 0.5, pos.getY() + shapeTop, pos.getZ() + 0.5);
    }

    public static List<BlockPos> filterLogsNearStandBand(List<?> logs, double eyeHeight, Vec3 feetPos) {
        List<BlockPos> result = new ArrayList<>();
        for (Object item : logs) {
            BlockPos pos = (BlockPos) item;
            Vec3 center = WorldUtils.centerOf(pos);
            double clampedY = RangesKt.coerceIn(center.y, feetPos.y + eyeHeight, feetPos.y + eyeHeight + 1.25);
            if (center.distanceToSqr(feetPos.x, clampedY, feetPos.z) <= 24.010000000000005) {
                result.add(pos);
            }
        }
        return result;
    }

    private static List<PrimaryPositionEntry> evaluateTopStandCandidates(List<SecondaryPositionEntry> topCandidates) {
        List<PrimaryPositionEntry> evaluated = new ArrayList<>();
        for (SecondaryPositionEntry candidate : topCandidates) {
            List<?> trajectory = ForagingAxeManager.valueWithDefaults(
                ForagingAxeManager.INSTANCE, candidate.getPosition(), false, 2, null
            );
            if (trajectory.isEmpty()) {
                continue;
            }
            Vec3 standingEye = ((ForagingAxeManager.TrajectoryPoint) CollectionsKt.first(trajectory)).getEyePos();
            List<?> hitPlans = ForagingAxeManager.INSTANCE.resolveItems(trajectory, candidate.getItems(), 4.4);
            HashSet<BlockPos> jumpReachable = new HashSet<>();
            for (Object item : hitPlans) {
                jumpReachable.add(((ForagingAxeManager.HitPlan) item).getBlock());
            }
            List<Pair<BlockPos, Vec3>> standingHits = new ArrayList<>();
            List<BlockPos> standingBlocks = new ArrayList<>();
            for (Object item : candidate.getItems()) {
                BlockPos logPos = (BlockPos) item;
                Vec3 aimVec = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, logPos, standingEye, 4.4, null, 8, null);
                if (aimVec != null) {
                    standingHits.add(TuplesKt.to(logPos, aimVec));
                    standingBlocks.add(logPos);
                }
            }
            int totalReachable = SetsKt.plus(jumpReachable, standingBlocks).size();
            if (totalReachable > 0) {
                Vec3 firstHitVec = selectFirstHitVector(standingHits, hitPlans, candidate.getItems());
                evaluated.add(new PrimaryPositionEntry(candidate.getBlockPos(), totalReachable, firstHitVec));
            }
        }
        return evaluated;
    }

    private static Vec3 selectFirstHitVector(
        List<Pair<BlockPos, Vec3>> standingHits,
        List<?> hitPlans,
        List<?> fallbackLogs
    ) {
        if (!standingHits.isEmpty()) {
            return standingHits.get(0).getSecond();
        }
        if (!hitPlans.isEmpty()) {
            return ((ForagingAxeManager.HitPlan) hitPlans.get(0)).getPoint();
        }
        return WorldUtils.centerOf((BlockPos) fallbackLogs.get(0));
    }

    private static Comparator<SecondaryPositionEntry> createSecondaryEntryComparator(Vec3 playerPos) {
        return (a, b) -> {
            int cmp = ComparisonsKt.compareValues(b.getItems().size(), a.getItems().size());
            return cmp != 0 ? cmp : ComparisonsKt.compareValues(a.getPosition().distanceToSqr(playerPos), b.getPosition().distanceToSqr(playerPos));
        };
    }

    private static Comparator<PrimaryPositionEntry> createPrimaryEntryComparator(Vec3 playerPos) {
        return (a, b) -> {
            int cmp = ComparisonsKt.compareValues(a.getCount(), b.getCount());
            return cmp != 0 ? cmp : ComparisonsKt.compareValues(
                WorldUtils.centerOf(b.getBlockPos()).distanceToSqr(playerPos),
                WorldUtils.centerOf(a.getBlockPos()).distanceToSqr(playerPos)
            );
        };
    }

    public static BlockPos findBestEtherwarpSpot(FigTreeHarvester self) {
        List<?> targetLogs = self.getTargetClusterLogs();
        BlockPos centerPos = self.blockPos;
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        if (targetLogs == null || centerPos == null || activeTree == null || activeTree.getItemSet() == null || activeTree.getItemSet().isEmpty()) {
            return null;
        }
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (Object item : activeTree.getItemSet()) {
            int y = ((BlockPos) item).getY();
            if (y < minY) minY = y;
            if (y > maxY) maxY = y;
        }
        int clearanceDepth = (maxY - minY) + 10;
        BlockPos bestPos = null;
        double bestScore = Double.MAX_VALUE;
        for (Object item : targetLogs) {
            BlockPos pos = (BlockPos) item;
            if (!isViableEtherwarpLog(self, pos, clearanceDepth)) {
                continue;
            }
            double score = scoreEtherwarpTarget(pos, centerPos);
            if (bestPos == null || score < bestScore) {
                bestScore = score;
                bestPos = pos;
            }
        }
        return bestPos;
    }

    private static boolean isViableEtherwarpLog(FigTreeHarvester self, BlockPos pos, int clearanceDepth) {
        return RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos)
            && ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos) == null
            && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, null, false, 0.0, 0.0F, 30, null) != null
            && self.hasVerticalClearance(pos, clearanceDepth);
    }

    private static double scoreEtherwarpTarget(BlockPos pos, BlockPos centerPos) {
        double horizDist = WorldUtils.horizontalBlockDistance(pos, centerPos);
        float rotDist = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null)
            .computeDistance(Rotation.COMPANION.getRotationSecondary());
        return (double) rotDist * 0.5 + horizDist * 2.0 + (double) pos.getY();
    }

    public static BlockPos selectBestRootMiningTarget(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        if (activeTree == null) {
            return null;
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.5;
        BlockPos playerBlock = MinecraftAccessor.getPlayer().blockPosition();
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (Object item : activeTree.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) || pos.getY() > self.count + 3) {
                continue;
            }
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) == null) {
                continue;
            }
            float rotDelta = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null)
                .computeDistance(Rotation.COMPANION.getRotationSecondary());
            double score = (double) (rotDelta + (float) ((pos.getY() - self.count) * 5))
                + WorldUtils.horizontalBlockDistance(pos, playerBlock) * 3.0;
            if (best == null || score < bestScore) {
                bestScore = score;
                best = pos;
            }
        }
        return best;
    }

    public static BlockPos selectBestStandingMiningTarget(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        if (activeTree == null) {
            return null;
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        BlockPos best = null;
        float bestRot = Float.MAX_VALUE;
        for (Object item : activeTree.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) || WorldUtils.getLoadedBlockState(pos).isAir()) {
                continue;
            }
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) == null) {
                continue;
            }
            float rotDelta = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null)
                .computeDistance(Rotation.COMPANION.getRotationSecondary());
            if (best == null || rotDelta < bestRot) {
                bestRot = rotDelta;
                best = pos;
            }
        }
        return best;
    }

    public static BlockPos selectBestEtherwarpMiningTarget(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        BlockPos standSpot = self.secondaryBlockPos;
        if (activeTree == null || standSpot == null) {
            return null;
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        List<BlockPos> reachable = new ArrayList<>();
        for (Object item : activeTree.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)
                && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                reachable.add(pos);
            }
        }
        if (reachable.isEmpty()) {
            return null;
        }
        List<?> connectedToStand = TreeLogClusterScanner.computeItems(
            TreeLogClusterScanner.INSTANCE, standSpot, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null
        );
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (BlockPos pos : reachable) {
            double standPenalty = connectedToStand.contains(pos) ? 100.0 : 0.0;
            float rotDelta = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null)
                .computeDistance(Rotation.COMPANION.getRotationSecondary());
            double score = standPenalty + (double) rotDelta * 3.0 - playerPos.distanceTo(WorldUtils.centerOf(pos));
            if (best == null || score < bestScore) {
                bestScore = score;
                best = pos;
            }
        }
        return best;
    }

    public static boolean tryAcquireNearbyRouteTree(FigTreeHarvester self) {
        ForagingMacroFeature.INSTANCE.updateStateAux();
        List<?> candidates = self.findCandidateClusters();
        if (candidates.isEmpty()) {
            return false;
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List<ForagingTreeScanner.MappedTree> nearbyEligible = new ArrayList<>();
        for (Object item : candidates) {
            ForagingTreeScanner.MappedTree tree = (ForagingTreeScanner.MappedTree) item;
            if (isRouteTreeImmediatelyReachable(self, tree, reach, playerPos)) {
                nearbyEligible.add(tree);
            }
        }
        if (nearbyEligible.isEmpty()) {
            return false;
        }
        ForagingTreeScanner.MappedTree chosen = TreeChopperClusterHelper.selectNearestCandidateCluster(self, nearbyEligible);
        if (chosen == null) {
            return false;
        }
        ForagingTreeCluster cluster = self.selectTreeFromCluster(chosen);
        self.ensureWalkStarted();
        ForagingAxeManager.INSTANCE.hasState();
        self.count = TreeChopperClusterHelper.findMinY(cluster.getItemSet());
        BlockPos firstRoot = selectBestRootMiningTarget(self);
        if (firstRoot == null) {
            firstRoot = findLowestHandleableLog(cluster.getItemSet());
        }
        if (firstRoot == null) {
            self.clearActiveTreeLogs();
            return false;
        }
        self.processBlockPos(firstRoot);
        self.blockPos = findFigTreeCenter(self);
        self.processFigPhase(FigTreeHarvester.Mode.MINE_ROOTS);
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Route: found nearby tree " + chosen.getBlockName()
                + ", blocks=" + cluster.getItemSet().size()
                + ", center=" + self.blockPos + " -> MINE_ROOTS"
        );
        return true;
    }

    private static boolean isRouteTreeImmediatelyReachable(
        FigTreeHarvester self,
        ForagingTreeScanner.MappedTree tree,
        double reach,
        Vec3 playerPos
    ) {
        if (self.hasValidStandSpot(tree)) {
            return false;
        }
        int minY = TreeChopperClusterHelper.findMinY(tree.getBlocks());
        List<BlockPos> roots = new ArrayList<>();
        for (Object item : tree.getBlocks()) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && pos.getY() <= minY + 3) {
                roots.add(pos);
            }
        }
        if (roots.isEmpty()) {
            return false;
        }
        for (BlockPos pos : roots) {
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                return true;
            }
            if (WorldUtils.horizontalDistance(playerPos, WorldUtils.centerOf(pos)) <= 3.0
                && Math.abs((double) pos.getY() - playerPos.y) <= 6.0) {
                return true;
            }
        }
        return false;
    }

    public static BlockPos findLowestHandleableLog(Iterable<?> blocks) {
        BlockPos best = null;
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && (best == null || pos.getY() < best.getY())) {
                best = pos;
            }
        }
        return best;
    }
}
