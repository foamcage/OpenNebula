package zip.nebula.client.feature.foraging;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.foraging.harvester.FigTreeSelectorHelper;
import zip.nebula.client.feature.foraging.harvester.TreeChopperClusterHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.WorldUtils;

final class FigTreeHarvesterTasks {
    private FigTreeHarvesterTasks() {
    }

    static void resetState(FigTreeHarvester self) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster == null || self.matchesTreeArea("JUMP_MINE")) {
            return;
        }
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        if (self.internalCount >= 20) {
            self.processText("JUMP_MINE: 20 jumps without progress");
            return;
        }
        clearCompletedJumpTarget(self, cluster);
        if (cluster.getBlockPos() == null && self.getTargetClusterLogs().isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: tree complete, all blocks mined");
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            self.clearActiveTreeLogs();
            return;
        }
        if (cluster.getBlockPos() == null && !acquireJumpMineTarget(self)) {
            return;
        }
        BlockPos activePos = cluster.getBlockPos();
        if (activePos != null) {
            executeJumpMineTick(self, cluster, activePos);
        }
    }

    private static void clearCompletedJumpTarget(FigTreeHarvester self, ForagingTreeCluster cluster) {
        BlockPos targetPos = cluster.getBlockPos();
        if (targetPos == null || ForagingMacroFeature.INSTANCE.canHandleBlockPos(targetPos)) {
            return;
        }
        int airCount = 0;
        List<BlockPos> destroyedSweep = new ArrayList<>();
        ForagingBlock foragingBlock = ForagingMacroFeature.INSTANCE.getForagingBlock();
        for (Object item : cluster.getPrimaryItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (WorldUtils.getLoadedBlockState(pos).isAir()) {
                airCount++;
            }
            if (!foragingBlock.matchesState(WorldUtils.getLoadedBlockState(pos))) {
                destroyedSweep.add(pos);
            }
        }
        ForagingMacroFeature.INSTANCE.applyLabel(
            "JUMP_MINE: target " + targetPos + " mined/cleared, " + airCount + "/" + cluster.getPrimaryItemSet().size() + " sweep blocks destroyed"
        );
        ForagingMacroFeature.INSTANCE.getCache().put(targetPos, Unit.INSTANCE);
        ForagingMacroFeature.INSTANCE.applyIterablePrimary(destroyedSweep);
        cluster.setBlockPos(null);
        cluster.getPrimaryItemSet().clear();
        self.internalCount = 0;
        self.items = CollectionsKt.emptyList();
        self.primaryNestedState = null;
        self.extendedCount = 0;
    }

    private static boolean acquireJumpMineTarget(FigTreeHarvester self) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        self.resetStatePrimary();
        List<BlockPos> candidates = self.resolveItems();
        if (MinecraftAccessor.getPlayer().onGround()) {
            return acquireGroundJumpTarget(self, candidates);
        }
        return acquireMidAirJumpTarget(self, candidates);
    }

    private static boolean acquireGroundJumpTarget(FigTreeHarvester self, List<BlockPos> candidates) {
        BlockPos target = self.resolveBlockPos(candidates);
        if (target != null) {
            Object attempts = self.lookupMap.getOrDefault(target, 0);
            ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: new target " + target + " (Y=" + target.getY() + ", attempts=" + attempts + ")");
            self.processBlockPos(target);
            self.items = CollectionsKt.emptyList();
            self.primaryNestedState = null;
            self.extendedCount = 0;
            return false;
        }
        List<?> remainingLogs = self.getTargetClusterLogs();
        int ignoredCount = 0;
        int tooFarCount = 0;
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        for (Object item : remainingLogs) {
            BlockPos pos = (BlockPos) item;
            if (((Number) self.lookupMap.getOrDefault(pos, 0)).intValue() >= 4) {
                ignoredCount++;
            }
            if (WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), playerPos) > 4.0) {
                tooFarCount++;
            }
        }
        self.processText(
            "JUMP_MINE: no jump from here reaches the " + remainingLogs.size()
                + " blocks left (candidates=" + candidates.size()
                + ", ignored=" + ignoredCount
                + ", tooFarH=" + tooFarCount
                + ", totalJumps=" + self.internalCount + ")"
        );
        return false;
    }

    private static boolean acquireMidAirJumpTarget(FigTreeHarvester self, List<BlockPos> candidates) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        List<BlockPos> sorted = CollectionsKt.sortedWith(
            candidates,
            (a, b) -> ComparisonsKt.compareValues(
                Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(a), null, 2, null)
                    .computeDistance(Rotation.COMPANION.getRotationSecondary()),
                Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(b), null, 2, null)
                    .computeDistance(Rotation.COMPANION.getRotationSecondary())
            )
        );
        ForagingAxeManager.HitPlan midAirPlan = null;
        for (BlockPos pos : sorted) {
            Vec3 aimPoint = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, pos, eyePos, 4.4, null, 8, null);
            if (aimPoint != null) {
                midAirPlan = new ForagingAxeManager.HitPlan(pos, aimPoint);
                break;
            }
        }
        if (midAirPlan == null) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            return false;
        }
        BlockPos block = midAirPlan.getBlock();
        Object attempts = self.lookupMap.getOrDefault(block, 0);
        ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: new target " + block + " (Y=" + block.getY() + ", attempts=" + attempts + ", seen mid-air)");
        self.processBlockPos(block);
        self.items = CollectionsKt.emptyList();
        self.primaryNestedState = midAirPlan;
        self.extendedCount = 0;
        return true;
    }

    private static void executeJumpMineTick(FigTreeHarvester self, ForagingTreeCluster cluster, BlockPos targetPos) {
        AABB box = MinecraftAccessor.getPlayer().getBoundingBox();
        AABB headroom = new AABB(box.minX, box.maxY, box.minZ, box.maxX, box.maxY + 2.0, box.maxZ);
        boolean hasHeadroom = MinecraftAccessor.getLevel().noBlockCollision(MinecraftAccessor.getPlayer(), headroom);
        if (MinecraftAccessor.getPlayer().onGround()) {
            if (!prepareJumpFromGround(self, cluster, targetPos, hasHeadroom)) {
                return;
            }
        } else {
            self.extendedCount++;
            if (hasHeadroom) {
                InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
            } else {
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
            }
        }
        if (!MinecraftAccessor.getPlayer().onGround()) {
            handleAirborneJumpAttack(self, cluster);
        }
        BlockPos aimBlock = cluster.getBlockPos();
        Vec3 aimPoint = (self.primaryNestedState != null && Objects.equals(self.primaryNestedState.getBlock(), aimBlock))
            ? self.primaryNestedState.getPoint()
            : null;
        self.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(aimBlock, aimPoint, 0.0, null, false, false, 60, null),
            new AimSettings(ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
            false, 4, null
        );
    }

    private static boolean prepareJumpFromGround(
        FigTreeHarvester self,
        ForagingTreeCluster cluster,
        BlockPos targetPos,
        boolean hasHeadroom
    ) {
        self.items = ForagingAxeManager.INSTANCE.resolveItems(MinecraftAccessor.getPlayer().position(), false);
        self.extendedCount = 0;
        int attempts = ((Number) self.lookupMap.getOrDefault(targetPos, 0)).intValue();
        if (attempts >= 4) {
            ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: skipping " + targetPos + " after " + attempts + " jump attempts");
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            cluster.setBlockPos(null);
            cluster.getPrimaryItemSet().clear();
            return false;
        }
        self.lookupMap.put(targetPos, attempts + 1);
        self.internalCount++;
        ForagingAxeManager.HitPlan hitPlan = ForagingAxeManager.INSTANCE.resolveItemsPrimary(self.items, self.resolveItems(), 4.4);
        if (hitPlan == null) {
            self.primaryNestedState = null;
            ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: no reachable hit plan for " + targetPos + " from current jump arc, skipping jump");
            self.lookupMap.put(targetPos, 4);
            cluster.setBlockPos(null);
            cluster.getPrimaryItemSet().clear();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            return false;
        }
        self.primaryNestedState = hitPlan;
        if (!Objects.equals(hitPlan.getBlock(), targetPos)) {
            ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: hit plan switched target " + targetPos + " -> " + hitPlan.getBlock());
            self.processBlockPos(hitPlan.getBlock());
            Integer prev = (Integer) self.lookupMap.get(hitPlan.getBlock());
            self.lookupMap.put(hitPlan.getBlock(), (prev != null ? prev : 0) + 1);
        }
        if (!hasHeadroom) {
            cluster.setBlockPos(null);
            cluster.getPrimaryItemSet().clear();
            self.processText("JUMP_MINE: no headroom above the player");
            return false;
        }
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
        return true;
    }

    private static void handleAirborneJumpAttack(FigTreeHarvester self, ForagingTreeCluster cluster) {
        int attempts = ((Number) self.lookupMap.getOrDefault(cluster.getBlockPos(), 0)).intValue();
        BlockPos lookedLog = resolveLookedIntactTreeLog(cluster);
        if (attempts >= 2) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            InputController.INSTANCE.rightClick();
        } else if (lookedLog != null) {
            cluster.processBlockPos(lookedLog, ForagingMacroFeature.INSTANCE.getForagingBlock());
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    private static BlockPos resolveLookedIntactTreeLog(ForagingTreeCluster cluster) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult bhr)) {
            return null;
        }
        BlockPos hitPos = bhr.getBlockPos();
        if (hitPos == null || !cluster.getItemSet().contains(hitPos)) {
            return null;
        }
        return ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(hitPos))
            ? hitPos
            : null;
    }

    static void onTreeFinished(FigTreeHarvester self, ForagingTreeCluster cluster) {
        ForagingAxeManager.INSTANCE.hasState();
        self.count = TreeChopperClusterHelper.findMinY(cluster.getItemSet());
        BlockPos rootTarget = FigTreeSelectorHelper.selectBestRootMiningTarget(self);
        if (rootTarget == null) {
            rootTarget = FigTreeSelectorHelper.findLowestHandleableLog(cluster.getItemSet());
        }
        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        String treeName = targetCluster != null ? targetCluster.getBlockName() : null;
        if (rootTarget == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("No valid target in tree " + treeName);
            self.skipCurrentTree("it has no reachable logs left");
            self.clearActiveTreeLogs();
            return;
        }
        self.processBlockPos(rootTarget);
        int maxY = Integer.MIN_VALUE;
        for (Object item : cluster.getItemSet()) {
            int y = ((BlockPos) item).getY();
            if (y > maxY) {
                maxY = y;
            }
        }
        self.processFigPhase(FigTreeHarvester.Mode.APPROACH_ROOTS);
        Integer groundCount = (targetCluster != null && targetCluster.getGroundPositions() != null)
            ? targetCluster.getGroundPositions().size()
            : null;
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Tree " + treeName + " found -> APPROACH_ROOTS, blocks: " + cluster.getItemSet().size()
                + ", groundPositions: " + groundCount
                + ", minY=" + self.count + ", maxY=" + maxY + ", target=" + cluster.getBlockPos()
        );
    }

    static BlockPos findNextReachableLog(FigTreeHarvester self) {
        return FigTreeSelectorHelper.findFigTreeCenter(self);
    }

    static FigTreeHarvester.PrimaryPositionEntry selectFigStandPosition(FigTreeHarvester self) {
        return FigTreeSelectorHelper.selectRepositionStand(self);
    }

    static BlockPos findBestRootBreakPos(FigTreeHarvester self) {
        return FigTreeSelectorHelper.findBestEtherwarpSpot(self);
    }

    static boolean hasRemainingFigTargets(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        ForagingTreeScanner.MappedTree currentCluster = self.getTargetCluster();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (activeTree == null || currentCluster == null || player == null) {
            return false;
        }
        List<?> candidateClusters = self.findCandidateClusters();
        if (candidateClusters == null || candidateClusters.isEmpty()) {
            return false;
        }
        Vec3 playerPos = player.position();
        ForagingTreeScanner.MappedTree closestOther = null;
        double closestDist = Double.MAX_VALUE;
        for (Object item : candidateClusters) {
            ForagingTreeScanner.MappedTree cluster = (ForagingTreeScanner.MappedTree) item;
            if (Objects.equals(cluster, currentCluster)) {
                continue;
            }
            double dist = self.computeDistanceToCluster(cluster, playerPos);
            if (closestOther == null || dist < closestDist) {
                closestDist = dist;
                closestOther = cluster;
            }
        }
        if (closestOther == null || self.hasValidStandSpot(closestOther)) {
            return false;
        }
        double currentDist = self.computeDistanceToCluster(currentCluster, playerPos);
        if (closestDist >= currentDist * 0.4 && (closestDist >= 10.0 || currentDist <= 25.0)) {
            return false;
        }
        switchToCloserFigTree(self, activeTree, closestOther, currentDist, closestDist);
        return true;
    }

    private static void switchToCloserFigTree(
        FigTreeHarvester self,
        ForagingTreeCluster activeTree,
        ForagingTreeScanner.MappedTree closestCluster,
        double currentDist,
        double closestDist
    ) {
        ForagingMacroFeature.INSTANCE.applyLabel(
            "APPROACH_ROOTS: switching tree, currentDist=" + String.format("%.1f", currentDist)
                + ", newDist=" + String.format("%.1f", closestDist)
        );
        ForagingMacroFeature.INSTANCE.applyIterable(activeTree.getItemSet());
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.primaryBlockPos = null;
        self.primaryCount = 0;
        self.secondaryCount = 0;
        self.alternateCount = 0;
        ForagingTreeCluster nextTree = self.selectTreeFromCluster(closestCluster);
        self.ensureWalkStarted();
        Set<?> nextItems = nextTree.getItemSet();
        if (nextItems.isEmpty()) {
            self.clearActiveTreeLogs();
            return;
        }
        self.count = TreeChopperClusterHelper.findMinY(nextItems);
        BlockPos nextRoot = FigTreeSelectorHelper.selectBestRootMiningTarget(self);
        if (nextRoot != null) {
            self.processBlockPos(nextRoot);
        } else {
            self.clearActiveTreeLogs();
        }
    }
}
