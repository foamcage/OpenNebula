package zip.nebula.client.feature.foraging;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.foraging.harvester.TreeChopperClusterHelper;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;

public abstract class AbstractTreeChopper implements ForagingTreeStrategy {
    public ForagingTreeCluster activeTreeTask;
    public ForagingTreeScanner.MappedTree activeTreeNode;
    public final CooldownTimer chopTimeoutTimer = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));
    public final CooldownTimer approachTimeoutTimer = new CooldownTimer(DurationKt.toDuration(60, DurationUnit.SECONDS));
    public BlockMiningController.MiningSettings blockBreakerConfig;
    public final CooldownTimer axeThrowCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
    public final Cache axeThrowAttemptCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public boolean approachingTree;
    public final SkyBlockProfileTracker.Stage targetIsland = SkyBlockProfileTracker.Stage.GALATEA;
    public final int maxTreeBlockCount = Integer.MAX_VALUE;

    @JvmField
    public static final int COMPOSE_STABILITY = 8;

    @Override
    public abstract boolean needsNewTreeTarget();

    public abstract void tickStrategy();

    public abstract void onStrategyStart();

    public abstract void onStrategyStop();

    public abstract void onTreeFinished(ForagingTreeCluster foragingTreeCluster);

    @Override
    public ForagingTreeCluster getActiveTreeTarget() { return this.activeTreeTask; }

    public void setActiveTree(ForagingTreeCluster activeTreeTask) { this.activeTreeTask = activeTreeTask; }

    public final ForagingTreeScanner.MappedTree getTargetCluster() { return this.activeTreeNode; }

    public final BlockMiningController.MiningSettings getActiveWalkHandle() { return this.blockBreakerConfig; }

    public final void setActiveWalkHandle(BlockMiningController.MiningSettings blockBreakerConfig) { this.blockBreakerConfig = blockBreakerConfig; }

    public final CooldownTimer getActionTimer() { return this.axeThrowCooldownTimer; }

    public final Cache getBlacklistCache() { return this.axeThrowAttemptCache; }

    public boolean shouldUsePathfinder() { return this.approachingTree; }

    public SkyBlockProfileTracker.Stage getCurrentTreeState() { return this.targetIsland; }

    public int getMaxSearchRadius() { return this.maxTreeBlockCount; }

    public boolean hasAlternativeTree() { return false; }

    @Override
    public void tickTreeMovement() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !MovementPathExecutor.INSTANCE.isRunning()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            return;
        }
        if (checkActiveTreeHazardsAndClaims() || checkActiveTreeTimeouts()) {
            return;
        }
        if (this.getActiveTreeTarget() == null) {
            if (!ForagingMacroFeature.INSTANCE.isReadyCached()) {
                this.refreshCandidateTrees();
            }
        } else {
            this.tickStrategy();
        }
    }

    private boolean checkActiveTreeHazardsAndClaims() {
        ForagingTreeScanner.MappedTree node = this.activeTreeNode;
        if (node == null) {
            return false;
        }
        if (this.isClusterReachable(node)) {
            ForagingMacroFeature.INSTANCE.applyLabel(node.getBlockName() + " tree has a honey block near its center, skipping");
            this.clearActiveTreeLogs();
            return true;
        }
        VeinContestTracker.VeinClaim claim = this.findBestStandSpot(node);
        if (claim != null && claim.isConfirmed()) {
            ForagingMacroFeature.INSTANCE.applyLabel(node.getBlockName() + " tree is claimed by another player, skipping");
            this.skipCurrentTree("another player is chopping it");
            this.clearActiveTreeLogs();
            return true;
        }
        return false;
    }

    private boolean checkActiveTreeTimeouts() {
        if (this.getActiveTreeTarget() == null) {
            return false;
        }
        if (this.shouldUsePathfinder()) {
            this.chopTimeoutTimer.reset();
            this.approachTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestamp());
            if (CooldownTimer.hasElapsedWithDefaults(this.approachTimeoutTimer, false, 1, null)) {
                long secs = KotlinStdlib.durationInWholeSeconds(this.approachTimeoutTimer.getBaseDuration());
                ForagingMacroFeature.INSTANCE.applyLabel("Tree approach timed out after " + secs + "s, skipping");
                this.skipCurrentTree("it could not get close enough in time");
                this.clearActiveTreeLogs();
                return true;
            }
            return false;
        }
        this.approachTimeoutTimer.reset();
        this.chopTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestampPrimary());
        if (CooldownTimer.hasElapsedWithDefaults(this.chopTimeoutTimer, false, 1, null)) {
            long secs = KotlinStdlib.durationInWholeSeconds(this.chopTimeoutTimer.getBaseDuration());
            ForagingMacroFeature.INSTANCE.applyLabel("Tree timed out after " + secs + "s, skipping");
            this.skipCurrentTree("it took too long to chop");
            this.clearActiveTreeLogs();
            return true;
        }
        return false;
    }

    public final void refreshCandidateTrees() {
        ForagingMacroFeature.INSTANCE.updateStateAux();
        List candidates = this.findCandidateClusters();
        if (candidates.isEmpty()) {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                TreeChopperClusterHelper.travelToNearestUnloadedTree(this);
            }
            return;
        }
        ForagingTreeScanner.MappedTree chosen = TreeChopperClusterHelper.selectNearestCandidateCluster(this, candidates);
        if (chosen == null) {
            return;
        }
        if (this.hasValidStandSpot(chosen)) {
            ForagingMacroFeature.INSTANCE.applyLabel("Tree " + chosen.getBlockName() + " is claimed by another player, skipping");
            this.skipCurrentTree("another player is chopping it");
            ForagingMacroFeature.INSTANCE.applyIterablePrimary(chosen.getBlocks());
        } else if (this.isClusterReachable(chosen)) {
            ForagingMacroFeature.INSTANCE.applyLabel("Tree " + chosen.getBlockName() + " has a honey block near its center, skipping");
            ForagingMacroFeature.INSTANCE.applyIterablePrimary(chosen.getBlocks());
        } else {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            ForagingTreeCluster cluster = this.selectTreeFromCluster(chosen);
            this.ensureWalkStarted();
            this.onTreeFinished(cluster);
        }
    }

    public List findCandidateClusters() {
        return TreeChopperClusterHelper.findCandidateClusters(this);
    }

    public final boolean isClusterWithinBound(ForagingTreeScanner.MappedTree mappedTree) {
        WorldCachingHudFeature.ChunkBounds bounds = (WorldCachingHudFeature.ChunkBounds)
            WorldCachingHudFeature.INSTANCE.getENTRIES_BY_KEY().get(this.getCurrentTreeState());
        return bounds == null || bounds.canBlockPos(BlockPos.containing(this.computeClusterCenter(mappedTree)));
    }

    public final VeinContestTracker.VeinClaim findBestStandSpot(ForagingTreeScanner.MappedTree mappedTree) {
        if (MinecraftAccessor.getPlayer().isInWater() || mappedTree.getBlocks().isEmpty()) {
            return null;
        }
        int intactCount = 0;
        ForagingBlock foragingBlock = ForagingMacroFeature.INSTANCE.getForagingBlock();
        for (Object item : mappedTree.getBlocks()) {
            if (foragingBlock.matchesState(WorldUtils.getLoadedBlockState((BlockPos) item))) {
                intactCount++;
            }
        }
        if (intactCount * 10 <= mappedTree.getBlocks().size()) {
            return null;
        }
        return VeinContestTracker.findEarliestClaimOnBlocksDefault(VeinContestTracker.INSTANCE, mappedTree.getBlocks(), null, 2, null);
    }

    public final boolean hasValidStandSpot(ForagingTreeScanner.MappedTree mappedTree) {
        return this.findBestStandSpot(mappedTree) != null;
    }

    public final boolean isClusterReachable(ForagingTreeScanner.MappedTree mappedTree) {
        return TreeChopperClusterHelper.hasHoneyNearCenter(this, mappedTree);
    }

    public final ForagingTreeCluster selectTreeFromCluster(ForagingTreeScanner.MappedTree mappedTree) {
        this.activeTreeNode = mappedTree;
        List<BlockPos> intactLogs = new ArrayList<>();
        ForagingBlock foragingBlock = ForagingMacroFeature.INSTANCE.getForagingBlock();
        for (Object item : mappedTree.getBlocks()) {
            BlockPos pos = (BlockPos) item;
            if (foragingBlock.matchesState(WorldUtils.getLoadedBlockState(pos))) {
                intactLogs.add(pos);
            }
        }
        ForagingTreeCluster cluster = new ForagingTreeCluster(null, CollectionsKt.toMutableSet(intactLogs));
        this.setActiveTree(cluster);
        this.chopTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestampPrimary());
        this.chopTimeoutTimer.reset();
        this.approachTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestamp());
        this.approachTimeoutTimer.reset();
        return cluster;
    }

    public final BlockPos findNextLogTarget() {
        return TreeChopperClusterHelper.findGalateaTreeCenter(this);
    }

    public final Vec3 computeClusterCenter(ForagingTreeScanner.MappedTree mappedTree) {
        return TreeChopperClusterHelper.computeClusterCenter(mappedTree);
    }

    public final double computeDistanceToCluster(ForagingTreeScanner.MappedTree mappedTree, Vec3 origin) {
        if (mappedTree.getGroundPositions().isEmpty()) {
            return origin.distanceTo(this.computeClusterCenter(mappedTree));
        }
        BlockPos closest = TreeChopperClusterHelper.findClosestGroundPosition(mappedTree.getGroundPositions(), origin);
        return origin.distanceTo(WorldUtils.centerOf(closest));
    }

    public final List getActiveTreeLogs() {
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree == null || activeTree.getItemSet() == null) {
            return CollectionsKt.emptyList();
        }
        Set<?> treeSet = activeTree.getItemSet();
        List<?> groundList = this.activeTreeNode != null ? this.activeTreeNode.getGroundPositions() : CollectionsKt.emptyList();
        if (groundList == null) {
            return CollectionsKt.emptyList();
        }
        List<BlockPos> standable = new ArrayList<>();
        for (Object item : groundList) {
            BlockPos pos = (BlockPos) item;
            if (!treeSet.contains(pos) && PlayerSpatialUtil.isStandableBlock(pos)) {
                standable.add(pos);
            }
        }
        return standable;
    }

    public final void clearActiveTreeLogs() {
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree == null) {
            return;
        }
        InputController.INSTANCE.releaseAllInputs();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
        ForagingMacroFeature.INSTANCE.applyIterablePrimary(activeTree.getItemSet());
        this.setActiveTree(null);
        this.activeTreeNode = null;
        this.onStrategyStart();
    }

    public final boolean isBlockedByPlayer() {
        return TreeChopperClusterHelper.isMiningBlockedByEntity(this);
    }

    public final void skipCurrentTree(String reason) {
        NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Skipping this tree because " + reason + ".");
    }

    public void ensureWalkStarted() {
        if (this.blockBreakerConfig == null) {
            this.blockBreakerConfig = ForagingMacroFeature.INSTANCE.computeConsumerCallback(
                () -> AbstractTreeChopper.onTreeBlockBroken(this),
                () -> AbstractTreeChopper.onTreeBlockBreakFailed(this)
            );
        }
    }

    public final List getTargetClusterLogs() {
        if (this.activeTreeNode == null) {
            return CollectionsKt.emptyList();
        }
        ForagingMacroFeature macro = ForagingMacroFeature.INSTANCE;
        ForagingBlock foragingBlock = macro.getForagingBlock();
        List<BlockPos> remaining = new ArrayList<>();
        for (Object item : this.activeTreeNode.getBlocks()) {
            BlockPos pos = (BlockPos) item;
            if (foragingBlock.matchesState(WorldUtils.getLoadedBlockState(pos))
                && macro.getCache().getIfPresent(pos) == null
                && macro.getCachePrimary().getIfPresent(pos) == null
                && macro.getCacheSecondary().getIfPresent(pos) == null) {
                remaining.add(pos);
            }
        }
        return remaining;
    }

    public final void releaseAttackKeys() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        List remainingLogs = this.getTargetClusterLogs();
        if (remainingLogs.isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("AXE_THROW -> tree complete, no remaining blocks");
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            this.clearActiveTreeLogs();
            return;
        }
        if (this.matchesTreeArea("AXE_THROW")) {
            return;
        }
        BlockPos nearestLog = TreeChopperClusterHelper.findClosestGroundPosition(
            remainingLogs, MinecraftAccessor.getPlayer().position()
        );
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree == null) {
            return;
        }
        this.markLogBroken(activeTree, nearestLog, ForagingMacroFeature.INSTANCE.getForagingBlock());
        ForagingAxeManager.Mode mode = ForagingAxeManager.invokeWithDefaultsAlt(
            ForagingAxeManager.INSTANCE, nearestLog, this.axeThrowCooldownTimer, this.axeThrowAttemptCache, 2, false, 16, null
        );
        if (mode == ForagingAxeManager.Mode.MAX_ATTEMPTS) {
            ForagingMacroFeature.INSTANCE.applyLabel("AXE_THROW: too many attempts on " + nearestLog + ", skipping block");
            ForagingMacroFeature.INSTANCE.getCache().put(nearestLog, Unit.INSTANCE);
            if (this.getActiveTreeTarget() != null) {
                this.getActiveTreeTarget().setBlockPos(null);
            }
        }
    }

    public final void markLogBroken(ForagingTreeCluster cluster, BlockPos pos, ForagingBlock foragingBlock) {
        cluster.setBlockPos(pos);
        cluster.getPrimaryItemSet().clear();
        cluster.getPrimaryItemSet().addAll(
            TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, foragingBlock, true, false, null, 24, null)
        );
    }

    public final BlockPos resolveStandPosition(BlockPos pos) {
        return TreeChopperClusterHelper.resolveStandPositionNearCenter(pos);
    }

    public final boolean hasVerticalClearance(BlockPos pos, int depth) {
        for (int offset = 1; offset <= depth; offset++) {
            if (!WorldUtils.getBlockStateOrCached(pos.below(offset)).isAir()) {
                return false;
            }
        }
        return true;
    }

    public final boolean matchesTreeArea(String stageLabel) {
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree == null || activeTree.getItemSet() == null) {
            return false;
        }
        int minY = TreeChopperClusterHelper.findMinY(activeTree.getItemSet());
        int playerY = MinecraftAccessor.getPlayer().blockPosition().getY();
        if (playerY > minY - 5) {
            return false;
        }
        ForagingMacroFeature.INSTANCE.applyLabel(
            stageLabel + " -> abandon, player fell below tree (playerY=" + playerY + ", treeMinY=" + minY + ")"
        );
        this.skipCurrentTree("you fell too far below it");
        this.clearActiveTreeLogs();
        return true;
    }

    @Override
    public void resetTreeState() {
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree != null) {
            activeTree.setBlockPos(null);
        }
    }

    @Override
    public void tickTreeChopping() {
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree == null) {
            return;
        }
        Collection<?> toIgnore = (this.activeTreeNode != null && this.activeTreeNode.getBlocks() != null)
            ? this.activeTreeNode.getBlocks()
            : activeTree.getItemSet();
        ForagingMacroFeature.INSTANCE.applyIterablePrimary(toIgnore);
        stopTreeStrategy();
    }

    @Override
    public void stopTreeStrategy() {
        InputController.INSTANCE.releaseAllInputs();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        this.setActiveTree(null);
        this.activeTreeNode = null;
        this.onStrategyStart();
    }

    @Override
    public void renderTreeOverlay(Render3DEvent render3DEvent) {
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree == null) {
            return;
        }
        BlockPos activePos = activeTree.getBlockPos();
        if (activePos != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, new AABB(activePos),
                ColorUtil.withAlpha(Color.BLUE, 100), ColorUtil.withAlpha(Color.BLUE, 160),
                0.0, false, false, 56, null
            );
        }
        for (Object item : activeTree.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            Color fill = WorldUtils.getBlockStateOrCached(pos).isAir()
                ? ColorUtil.withAlpha(Color.ORANGE, 20)
                : ColorUtil.withAlpha(Color.ORANGE, 80);
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, new AABB(pos),
                fill, ColorUtil.withAlpha(fill, fill.getAlpha() + 40),
                0.0, false, false, 56, null
            );
        }
    }

    public static final Unit onUnloadedTreePathFailed(ForagingTreeScanner.MappedTree mappedTree, BlockPos pos, String err) {
        ForagingMacroFeature.INSTANCE.applyIterablePrimary(mappedTree.getBlocks());
        ForagingMacroFeature.INSTANCE.applyLabel("Failed to reach the unloaded tree at " + pos + ": " + err);
        return Unit.INSTANCE;
    }

    public static final void onTreeBlockBroken(AbstractTreeChopper chopper) {
        ForagingTreeCluster activeTree = chopper.getActiveTreeTarget();
        if (activeTree != null) {
            ForagingMacroFeature.INSTANCE.applyCollection(activeTree.getPrimaryItemSet());
            chopper.onStrategyStop();
        }
    }

    public static final void onTreeBlockBreakFailed(AbstractTreeChopper chopper) {
        ForagingTreeCluster activeTree = chopper.getActiveTreeTarget();
        if (activeTree == null) {
            return;
        }
        BlockPos pos = activeTree.getBlockPos();
        if (pos != null) {
            ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
        }
        chopper.onStrategyStop();
        activeTree.setPrimaryBlockPos(null);
    }

    public static final class ArmorStandTypeFilter implements Function1 {
        public static final ArmorStandTypeFilter INSTANCE = new ArmorStandTypeFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class ArmorStandRangeFilter implements Function1 {
        public final Vec3 origin;
        public final double maxDistance;

        public ArmorStandRangeFilter(Vec3 origin, double maxDistance) {
            this.origin = origin;
            this.maxDistance = maxDistance;
        }

        public final Boolean testDistance(Entity entity) {
            return entity.position().distanceTo(this.origin) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.testDistance((Entity) obj);
        }
    }
}
