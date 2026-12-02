package zip.nebula.client.feature.foraging.harvester;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.foraging.FigTreeHarvester;
import zip.nebula.client.feature.foraging.ForagingAxeManager;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingTreeCluster;
import zip.nebula.client.feature.foraging.ForagingTreeScanner;
import zip.nebula.client.feature.foraging.TreeLogClusterScanner;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class FigTreePhaseExecutor {
    private FigTreePhaseExecutor() {
    }

    public static List<BlockPos> collectRemainingRootLogs(ForagingTreeCluster cluster, int minY) {
        List<BlockPos> roots = new ArrayList<>();
        for (Object item : cluster.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && pos.getY() <= minY + 3) {
                roots.add(pos);
            }
        }
        return roots;
    }

    public static void tickApproachRoots(FigTreeHarvester self, Set<?> excludedApproachZone) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        List<BlockPos> roots = collectRemainingRootLogs(cluster, self.count);
        self.processTargetInternal();
        if (roots.isEmpty()) {
            self.blockPos = FigTreeSelectorHelper.findFigTreeCenter(self);
            self.processTarget(FigTreeHarvester.Mode.CENTER_ON_TREE);
            return;
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        if (canProceedToMineRoots(roots, reach, self.alternateCount == 0)) {
            self.processTarget(FigTreeHarvester.Mode.MINE_ROOTS);
            return;
        }
        if (self.primaryCount > 4) {
            handleExhaustedRootApproach(self, roots, reach);
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            tickOngoingRootWalk(self);
            return;
        }
        startWalkTowardNearestRoot(self, roots, excludedApproachZone);
    }

    private static boolean canProceedToMineRoots(List<BlockPos> roots, double reach, boolean initialApproach) {
        for (BlockPos pos : roots) {
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                return true;
            }
        }
        if (!initialApproach) {
            return false;
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        for (BlockPos pos : roots) {
            if (WorldUtils.horizontalDistance(playerPos, WorldUtils.centerOf(pos)) <= 3.0) {
                return true;
            }
        }
        return false;
    }

    private static void handleExhaustedRootApproach(FigTreeHarvester self, List<BlockPos> roots, double reach) {
        if (self.alternateCount > 0) {
            int ignored = 0;
            for (BlockPos pos : roots) {
                if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, reach, null, false, false, false, false, false, false, false, null, 2044, null) == null) {
                    ForagingMacroFeature.INSTANCE.getCachePrimary().put(pos, Unit.INSTANCE);
                    ignored++;
                }
            }
            ForagingMacroFeature.INSTANCE.applyLabel(
                "APPROACH_ROOTS -> MINE_ROOTS, attempts exhausted during re-approach #" + self.alternateCount + ", temp-ignored " + ignored + " roots"
            );
            self.processTarget(FigTreeHarvester.Mode.MINE_ROOTS);
        } else {
            ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS -> abandoned, approach attempts exhausted");
            self.skipCurrentTree("it could not find a place to stand near the roots");
            self.clearActiveTreeLogs();
        }
    }

    private static void tickOngoingRootWalk(FigTreeHarvester self) {
        self.secondaryCount++;
        if (self.secondaryCount < 5) {
            return;
        }
        self.secondaryCount = 0;
        ForagingMacroFeature.INSTANCE.updateStateAux();
        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        if (targetCluster != null) {
            if (self.hasValidStandSpot(targetCluster)) {
                ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: tree claimed by another player, abandoning");
                self.skipCurrentTree("another player is chopping it");
                self.clearActiveTreeLogs();
                return;
            }
            if (self.alternateCount == 0 && abortIfTreeDepleted(self, targetCluster)) {
                return;
            }
        }
        self.hasRemainingFigTargets();
    }

    private static boolean abortIfTreeDepleted(FigTreeHarvester self, ForagingTreeScanner.MappedTree targetCluster) {
        int totalBlocks = targetCluster.getBlocks().size();
        int nonAir = 0;
        for (Object item : targetCluster.getBlocks()) {
            if (!WorldUtils.getLoadedBlockState((BlockPos) item).isAir()) {
                nonAir++;
            }
        }
        if (nonAir >= (int) ((double) totalBlocks * 0.85)) {
            return false;
        }
        int pct = totalBlocks > 0 ? nonAir * 100 / totalBlocks : 0;
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: tree depleted (" + nonAir + "/" + totalBlocks + "), abandoning");
        self.skipCurrentTree("too much of it is already gone (" + pct + "% of the tree is still there, required at least 85%).");
        self.clearActiveTreeLogs();
        return true;
    }

    private static void startWalkTowardNearestRoot(
        FigTreeHarvester self,
        List<BlockPos> roots,
        Set<?> excludedApproachZone
    ) {
        self.secondaryCount = 0;
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        BlockPos nearestRoot = TreeChopperClusterHelper.findClosestGroundPosition(roots, playerPos);
        if (self.primaryBlockPos == null) {
            self.primaryBlockPos = chooseRootWalkStandSpot(self, nearestRoot, playerPos, excludedApproachZone);
            if (self.primaryBlockPos == null) {
                ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: no valid walk position near root " + nearestRoot);
                self.primaryCount++;
                return;
            }
        }
        self.entryCache.put(self.primaryBlockPos, Unit.INSTANCE);
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(self.primaryBlockPos);
        MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
        double tolerance = self.primaryCount < 2 ? 1.0 : 0.5;
        long timeout = DurationKt.toDuration(3, DurationUnit.SECONDS);
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            new PathfindingEngine.Settings(
                () -> FigTreeHarvester.processFigTreeHarvester(self),
                (Function1) err -> FigTreeHarvester.resolveFigTreeHarvester(self, (String) err),
                tolerance,
                WorldUtils.centerOf(nearestRoot),
                false,
                timeout
            ),
            null, 8, null
        );
    }

    private static BlockPos chooseRootWalkStandSpot(
        FigTreeHarvester self,
        BlockPos nearestRoot,
        Vec3 playerPos,
        Set<?> excludedApproachZone
    ) {
        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        if (targetCluster != null && !targetCluster.getGroundPositions().isEmpty()) {
            List<BlockPos> filtered = new ArrayList<>();
            for (Object item : targetCluster.getGroundPositions()) {
                BlockPos pos = (BlockPos) item;
                if (self.primaryCount == 0 || pos.distSqr(nearestRoot) < 4.0) {
                    filtered.add(pos);
                }
            }
            List<BlockPos> sorted = CollectionsKt.sortedWith(
                filtered,
                (a, b) -> ComparisonsKt.compareValues(
                    WorldUtils.centerOf(a).distanceToSqr(playerPos),
                    WorldUtils.centerOf(b).distanceToSqr(playerPos)
                )
            );
            if (!sorted.isEmpty()) {
                return sorted.get(RangesKt.coerceAtMost(self.primaryCount, CollectionsKt.getLastIndex(sorted)));
            }
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = (handle != null ? handle.getReach() : 4.5) - 1.0;
        return ForagingAxeManager.invokeWithDefaults(
            ForagingAxeManager.INSTANCE,
            nearestRoot,
            reach,
            excludedApproachZone,
            ForagingMacroFeature.INSTANCE.getCache().asMap().keySet(),
            null, 16, null
        );
    }

    public static void tickEtherwarpPhase(FigTreeHarvester self) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        if (EtherwarpExecutorTask.INSTANCE.isRunning()
            || HotbarSwapManager.INSTANCE.isState()
            || !HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()) {
            return;
        }
        if (self.enabled && self.secondaryBlockPos != null
            && MinecraftAccessor.getPlayer().blockPosition().getY() < self.secondaryBlockPos.getY()) {
            handleFellOffEtherwarpSpot(self);
            return;
        }
        if (self.enabled && self.alternateBlockPos != null) {
            mineCurrentEtherwarpTarget(self);
            return;
        }
        if (self.enabled && acquireNextLogFromEtherwarpStand(self, cluster)) {
            return;
        }
        launchEtherwarpToNextBranch(self);
    }

    private static void handleFellOffEtherwarpSpot(FigTreeHarvester self) {
        int playerY = MinecraftAccessor.getPlayer().blockPosition().getY();
        int targetY = self.secondaryBlockPos.getY();
        ForagingMacroFeature.INSTANCE.applyLabel(
            "ETHERWARP: fell after landing (playerY=" + playerY + ", targetY=" + targetY + "), attempt " + (self.cachedCount + 1) + "/5"
        );
        BlockMiningController.INSTANCE.stopTask();
        self.enabled = false;
        self.alternateBlockPos = null;
        ForagingMacroFeature.INSTANCE.getCache().put(self.secondaryBlockPos, Unit.INSTANCE);
        self.secondaryBlockPos = null;
        self.cachedCount++;
        if (self.cachedCount >= 5) {
            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP -> AXE_THROW, too many failed attempts");
            NebulaChatLogger.processTextPrimary(
                ForagingMacroFeature.INSTANCE.getMacroName(),
                "Could not stay on the etherwarp spot after several tries. Trying axe throw instead."
            );
            ForagingAxeManager.INSTANCE.hasState();
            self.alternateNestedState = FigTreeHarvester.PrimaryMode.AXE_THROW;
        }
    }

    private static void mineCurrentEtherwarpTarget(FigTreeHarvester self) {
        if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(self.alternateBlockPos)) {
            self.alternateBlockPos = null;
            return;
        }
        BlockMiningController.MiningSettings handle = self.getActiveWalkHandle();
        double reach = handle != null ? handle.getReach() : 4.2;
        if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, self.alternateBlockPos, reach, null, false, false, false, false, false, false, false, null, 2044, null) == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: no rotation for " + self.alternateBlockPos + " (reach=" + reach + "), skipping");
            ForagingMacroFeature.INSTANCE.getCache().put(self.alternateBlockPos, Unit.INSTANCE);
            self.alternateBlockPos = null;
        } else {
            BlockMiningController.INSTANCE.applyBlockPos(self.alternateBlockPos, handle);
        }
    }

    private static boolean acquireNextLogFromEtherwarpStand(FigTreeHarvester self, ForagingTreeCluster cluster) {
        self.alternateBlockPos = FigTreeSelectorHelper.selectBestEtherwarpMiningTarget(self);
        if (self.alternateBlockPos != null) {
            ForagingMacroFeature.INSTANCE.applyLabel(
                "ETHERWARP: found mining target " + self.alternateBlockPos + " from standing on " + self.secondaryBlockPos
            );
            cluster.getPrimaryItemSet().clear();
            cluster.getPrimaryItemSet().addAll(
                TreeLogClusterScanner.computeItems(
                    TreeLogClusterScanner.INSTANCE, self.alternateBlockPos, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null
                )
            );
            return true;
        }
        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: no mining targets from " + self.secondaryBlockPos + ", finding next etherwarp spot");
        self.enabled = false;
        self.secondaryBlockPos = null;
        return false;
    }

    private static void launchEtherwarpToNextBranch(FigTreeHarvester self) {
        if (self.secondaryBlockPos == null) {
            self.secondaryBlockPos = FigTreeSelectorHelper.findBestEtherwarpSpot(self);
            if (self.secondaryBlockPos == null) {
                ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP -> AXE_THROW, no viable etherwarp targets remaining");
                NebulaChatLogger.processTextPrimary(
                    ForagingMacroFeature.INSTANCE.getMacroName(),
                    "Could not find a safe etherwarp spot for this tree. Trying axe throw instead."
                );
                ForagingAxeManager.INSTANCE.hasState();
                self.alternateNestedState = FigTreeHarvester.PrimaryMode.AXE_THROW;
                return;
            }
            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: next target = " + self.secondaryBlockPos);
        }
        self.ensureWalkStarted();
        self.entryCache.put(self.secondaryBlockPos, Unit.INSTANCE);
        RotationSettings rotSettings = new RotationSettings(
            ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(),
            false, false, null, null, null, null, 126, null
        );
        EtherwarpExecutorTask.INSTANCE.handleBlockPosNow(
            self.secondaryBlockPos,
            new EtherwarpExecutorTask.EtherwarpSettings(
                rotSettings,
                true,
                () -> FigTreeHarvester.processFigTreeHarvesterSecondary(self),
                () -> FigTreeHarvester.processFigTreeHarvesterAlternate(self)
            )
        );
    }
}
