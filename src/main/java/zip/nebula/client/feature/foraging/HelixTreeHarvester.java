package zip.nebula.client.feature.foraging;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.foraging.harvester.HelixTreeTargetHelper;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;

public final class HelixTreeHarvester extends AbstractTreeChopper {
    public final SkyBlockProfileTracker.Stage nestedState = SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
    public boolean enabled = true;
    public boolean primaryEnabled;
    public boolean secondaryEnabled = true;
    public boolean alternateEnabled;
    public Set itemSet = SetsKt.emptySet();
    public Set primaryItemSet = SetsKt.emptySet();
    public final Set secondaryItemSet = new LinkedHashSet();
    public final Set alternateItemSet = new LinkedHashSet();
    public final Set fallbackItemSet = new LinkedHashSet();
    public final Set extendedItemSet = new LinkedHashSet();
    public BlockPos blockPos;
    public RotationHandle rotationHandle;
    public Vec3 position;
    public boolean fallbackEnabled;
    public int count;
    public final Map lookupMap = new LinkedHashMap();
    public BlockPos primaryBlockPos;
    public final Comparator entryComparator;

    public HelixTreeHarvester() {
        Comparator birchFirst = (a, b) -> ComparisonsKt.compareValues(
            !accessItemSet(this).contains((BlockPos) a),
            !accessItemSet(this).contains((BlockPos) b)
        );
        this.entryComparator = (a, b) -> {
            int cmp = birchFirst.compare(a, b);
            return cmp != 0 ? cmp : ComparisonsKt.compareValues(((BlockPos) a).getY(), ((BlockPos) b).getY());
        };
    }

    @Override
    public boolean needsNewTreeTarget() {
        return this.getActiveTreeTarget() == null
            || (this.secondaryEnabled && PathfindingEngine.INSTANCE.hasPathfindingEngine());
    }

    @Override
    public boolean shouldUsePathfinder() {
        return this.secondaryEnabled;
    }

    @Override
    public String getStrategyStatusText() {
        if (this.getActiveTreeTarget() == null) {
            return "Finding";
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return "Walking";
        }
        return this.blockPos != null ? "Jumping" : "Breaking";
    }

    @Override
    public SkyBlockProfileTracker.Stage getCurrentTreeState() {
        return this.nestedState;
    }

    private ForagingBlock resolveCurrentStageBlock() {
        return this.enabled
            ? ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_BIRCH()
            : ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE();
    }

    public ForagingBlock resolveBlockTypeForPos(BlockPos pos) {
        return this.itemSet.contains(pos)
            ? ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_BIRCH()
            : ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE();
    }

    @Override
    public void onTreeFinished(ForagingTreeCluster cluster) {
        ForagingAxeManager.INSTANCE.hasState();
        cluster.setBlockPos(null);
        this.enabled = true;
        this.primaryEnabled = false;
        this.secondaryEnabled = true;
        this.alternateEnabled = false;
        Set<BlockPos> birchLogs = new LinkedHashSet<>();
        Set<BlockPos> mangroveLogs = new LinkedHashSet<>();
        ForagingBlock birchType = ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_BIRCH();
        ForagingBlock mangroveType = ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE();
        for (Object item : cluster.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (birchType.matchesState(WorldUtils.getLoadedBlockState(pos))) {
                birchLogs.add(pos);
            }
            if (mangroveType.matchesState(WorldUtils.getLoadedBlockState(pos))) {
                mangroveLogs.add(pos);
            }
        }
        this.itemSet = birchLogs;
        this.primaryItemSet = mangroveLogs;
        this.secondaryItemSet.clear();
        this.alternateItemSet.clear();
        this.fallbackItemSet.clear();
        this.extendedItemSet.clear();
        ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Helix tree " + (targetCluster != null ? targetCluster.getBlockName() : null) + " found, blocks=" + cluster.getItemSet().size()
        );
    }

    @Override
    public int getMaxSearchRadius() {
        return ForagingMacroFeature.INSTANCE.getCount();
    }

    @Override
    public List findCandidateClusters() {
        List<ForagingTreeScanner.MappedTree> withGround = new ArrayList<>();
        for (Object item : super.findCandidateClusters()) {
            ForagingTreeScanner.MappedTree tree = (ForagingTreeScanner.MappedTree) item;
            if (!tree.getGroundPositions().isEmpty()) {
                withGround.add(tree);
            }
        }
        return withGround;
    }

    @Override
    public void tickStrategy() {
        if (HelixTreeTargetHelper.isBlockedByCreaking()) {
            ForagingMacroFeature.INSTANCE.applyLabel("Helix: Creaking blocked the player, skipping");
            this.skipCurrentTree("a Creaking is blocking you");
            this.clearActiveTreeLogs();
            return;
        }
        if (this.isBlockedByPlayer()) {
            return;
        }
        if (!this.secondaryEnabled && this.matchesTreeArea("HELIX")) {
            return;
        }
        if (!this.secondaryEnabled && HelixTreeTargetHelper.areAllHelixLogsCleared(this)) {
            ForagingMacroFeature.INSTANCE.applyLabel("Helix: tree complete, nothing left standing");
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            this.clearActiveTreeLogs();
            return;
        }
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine() && HelixTreeTargetHelper.isAboveGroundLevel(this)) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null
            );
        }
        if (EtherwarpExecutorTask.INSTANCE.isRunning()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            return;
        }
        if (this.blockPos != null) {
            HelixTreeTargetHelper.tickJumpBreak(this);
            return;
        }
        List<BlockPos> remainingLogs = collectRemainingStageLogs();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            tickActivePathing(remainingLogs);
            return;
        }
        if (this.primaryEnabled) {
            tickSecondaryFallbackMode(remainingLogs);
            return;
        }
        tickPrimaryMode(remainingLogs);
    }

    private void tickPrimaryMode(List<BlockPos> remainingLogs) {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        if (remainingLogs.isEmpty()) {
            advanceHelixStage();
            return;
        }
        if (cluster.getBlockPos() != null && !remainingLogs.contains(cluster.getBlockPos())) {
            this.onStrategyStop();
        }
        if (!HelixTreeTargetHelper.executePrimaryTargetStep(this, remainingLogs)) {
            advanceHelixStage();
        }
    }

    private void tickActivePathing(List<BlockPos> remainingLogs) {
        if (remainingLogs.isEmpty()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            advanceHelixStage();
            return;
        }
        HelixTreeTargetHelper.updatePathLookTargetIfBroken(this, remainingLogs);
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null || cluster.getPrimaryBlockPos() == null) {
            PathfindingEngine.Settings settings = MovementPathExecutor.INSTANCE.getComponent();
            if (settings != null) {
                ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
                settings.setTargetPosition(targetCluster != null ? this.computeClusterCenter(targetCluster) : null);
            }
        }
        if (!this.primaryEnabled && isLookingAtActiveStageLog()) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    private boolean isLookingAtActiveStageLog() {
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        if (!(hit instanceof BlockHitResult bhr) || bhr.getBlockPos() == null) {
            return false;
        }
        return matchesActiveStageLog(bhr.getBlockPos());
    }

    private List<BlockPos> collectRemainingStageLogs() {
        List<BlockPos> logs = new ArrayList<>();
        for (Object item : this.itemSet) {
            BlockPos pos = (BlockPos) item;
            if (isIntactHandleableLog(pos)) {
                logs.add(pos);
            }
        }
        if (this.enabled) {
            return logs;
        }
        for (Object item : this.primaryItemSet) {
            BlockPos pos = (BlockPos) item;
            if (isIntactHandleableLog(pos)) {
                logs.add(pos);
            }
        }
        return logs;
    }

    public boolean isIntactHandleableLog(BlockPos pos) {
        return this.resolveBlockTypeForPos(pos).matchesState(WorldUtils.getLoadedBlockState(pos))
            && ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos);
    }

    public boolean matchesActiveStageLog(BlockPos pos) {
        return (this.itemSet.contains(pos) || (!this.enabled && this.primaryItemSet.contains(pos)))
            && isIntactHandleableLog(pos);
    }

    public static boolean valueWithDefaults(HelixTreeHarvester self, BlockPos pos, Vec3 eyePos, int mask, Object marker) {
        if ((mask & 2) != 0) {
            eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        }
        return HelixTreeTargetHelper.canThrowReachLog(self, pos, eyePos);
    }

    public void startWalkToPair(Pair pair) {
        HelixTreeTargetHelper.startWalkToPair(this, pair);
    }

    public void startEtherwarpToBranch(Pair pair) {
        HelixTreeTargetHelper.startEtherwarpToBranch(this, pair);
    }

    public void startJumpPlan(ForagingAxeManager.HitPlan hitPlan) {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        BlockPos block = hitPlan.getBlock();
        this.secondaryEnabled = false;
        this.onStrategyStop();
        cluster.setBlockPos(block);
        cluster.getPrimaryItemSet().addAll(
            TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, block, this.resolveBlockTypeForPos(block), false, false, null, 24, null)
        );
        this.blockPos = block;
        this.position = hitPlan.getPoint();
        this.fallbackEnabled = false;
        this.count = 0;
    }

    public void mineLogDirect(BlockPos pos) {
        if (HotbarSwapManager.INSTANCE.isState() || !HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()) {
            return;
        }
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        this.secondaryEnabled = false;
        cluster.setPrimaryBlockPos(null);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        cluster.setBlockPos(pos);
        cluster.getPrimaryItemSet().clear();
        cluster.getPrimaryItemSet().addAll(
            TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, this.resolveBlockTypeForPos(pos), false, false, null, 24, null)
        );
        BlockMiningController.INSTANCE.applyBlockPos(
            pos,
            BlockMiningController.MiningSettings.copyWithDefaults(
                this.getActiveWalkHandle(),
                false, 0.0, false, HelixTreeTargetHelper.isAboveGroundLevel(this),
                false, 0.0F, false, false, 0.0, null, null, false, null, null, 16375, null
            )
        );
    }

    public void throwAxeAtLog(BlockPos pos) {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        this.secondaryEnabled = false;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockMiningController.INSTANCE.stopTask();
        this.markLogBroken(cluster, pos, this.resolveBlockTypeForPos(pos));
        switch (ForagingAxeManager.INSTANCE.resolveBlockPosAlt(pos, this.getActionTimer(), this.getBlacklistCache(), 2, false)) {
            case OBSTRUCTED -> {
                this.extendedItemSet.add(pos);
                cluster.setBlockPos(null);
            }
            case MAX_ATTEMPTS -> {
                ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
                cluster.setBlockPos(null);
            }
            default -> {
            }
        }
    }

    private void advanceHelixStage() {
        if (!this.primaryEnabled) {
            this.primaryEnabled = true;
            ForagingMacroFeature.INSTANCE.applyLabel(
                "Helix: " + resolveCurrentStageBlock().getText() + " reachable blocks exhausted -> "
                    + (this.enabled ? "branch etherwarp" : "axe throw")
            );
        } else if (!this.enabled) {
            if (HelixTreeTargetHelper.areAllHelixLogsCleared(this)) {
                ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            } else {
                this.skipCurrentTree("the remaining blocks could not be reached or thrown at");
            }
            this.clearActiveTreeLogs();
            return;
        } else {
            this.enabled = false;
            this.primaryEnabled = false;
            this.fallbackItemSet.clear();
            ForagingMacroFeature.INSTANCE.applyLabel("Helix: birch exhausted -> mangrove");
        }
        this.secondaryItemSet.clear();
        this.alternateItemSet.clear();
        this.extendedItemSet.clear();
        this.onStrategyStop();
        this.getBlacklistCache().invalidateAll();
    }

    private void tickSecondaryFallbackMode(List<BlockPos> remainingLogs) {
        if (BlockMiningController.INSTANCE.isRunning() || RotationController.INSTANCE.isRunning()) {
            return;
        }
        if (remainingLogs.isEmpty()) {
            advanceHelixStage();
            return;
        }
        List<BlockPos> birchCandidates = new ArrayList<>();
        for (BlockPos pos : remainingLogs) {
            if (this.itemSet.contains(pos) && !this.fallbackItemSet.contains(pos)) {
                birchCandidates.add(pos);
            }
        }
        BlockPos directBirch = HelixTreeTargetHelper.selectDirectMiningTarget(this, birchCandidates);
        if (directBirch != null) {
            mineLogDirect(directBirch);
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()
            || !MinecraftAccessor.getPlayer().onGround()
            || MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() > 0.05) {
            return;
        }
        Pair<BlockPos, Integer> branch = this.enabled ? HelixTreeTargetHelper.selectOptimalRedBranch(this, remainingLogs) : null;
        if (HelixTreeTargetHelper.evaluateJumpApproach(this, remainingLogs, branch != null ? 25 : null)) {
            return;
        }
        if (branch != null) {
            startEtherwarpToBranch(branch);
            return;
        }
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        BlockPos activePos = cluster != null ? cluster.getBlockPos() : null;
        if (activePos != null
            && !BlockMiningController.INSTANCE.isRunning()
            && remainingLogs.contains(activePos)
            && !this.extendedItemSet.contains(activePos)
            && valueWithDefaults(this, activePos, null, 2, null)) {
            throwAxeAtLog(activePos);
            return;
        }
        if (!HelixTreeTargetHelper.tryFallbackThrowOrReposition(this, remainingLogs)) {
            if (this.enabled) {
                advanceHelixStage();
            } else {
                this.skipCurrentTree("the remaining blocks could not be reached or thrown at");
                this.clearActiveTreeLogs();
            }
        }
    }

    @Override
    public void resetTreeState() {
        super.resetTreeState();
        this.secondaryItemSet.clear();
        this.fallbackItemSet.clear();
        this.extendedItemSet.clear();
    }

    @Override
    public void onStrategyStop() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster != null) {
            cluster.setBlockPos(null);
            if (cluster.getPrimaryItemSet() != null) {
                cluster.getPrimaryItemSet().clear();
            }
        }
        BlockMiningController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
    }

    @Override
    public void ensureWalkStarted() {
        if (this.getActiveWalkHandle() == null) {
            this.setActiveWalkHandle(ForagingMacroFeature.INSTANCE.computeConsumerCallback(
                () -> processHelixTreeHarvesterPrimary(this),
                () -> processHelixTreeHarvesterSecondary(this)
            ));
        }
    }

    @Override
    public void onStrategyStart() {
        this.enabled = true;
        this.primaryEnabled = false;
        this.secondaryEnabled = true;
        this.alternateEnabled = false;
        this.itemSet = SetsKt.emptySet();
        this.primaryItemSet = SetsKt.emptySet();
        this.secondaryItemSet.clear();
        this.alternateItemSet.clear();
        this.fallbackItemSet.clear();
        this.extendedItemSet.clear();
        HelixTreeTargetHelper.clearJumpState(this);
        this.lookupMap.clear();
        this.primaryBlockPos = null;
        this.setActiveWalkHandle(null);
        this.getActionTimer().reset();
        this.getBlacklistCache().invalidateAll();
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null
        );
    }

    @Override
    public boolean hasAlternativeTree() {
        ForagingMacroFeature.INSTANCE.updateStateAux();
        BlockPos routeCenter = ForagingMacroFeature.INSTANCE.getBlockPos();
        Vec3 refOrigin = routeCenter != null ? WorldUtils.centerOf(routeCenter) : MinecraftAccessor.getPlayer().position();
        ForagingTreeScanner.MappedTree best = null;
        double bestDist = Double.MAX_VALUE;
        for (Object item : this.findCandidateClusters()) {
            ForagingTreeScanner.MappedTree tree = (ForagingTreeScanner.MappedTree) item;
            if (this.hasValidStandSpot(tree)) {
                continue;
            }
            if (this.isClusterReachable(tree)) {
                ForagingMacroFeature.INSTANCE.applyIterablePrimary(tree.getBlocks());
                continue;
            }
            if (routeCenter != null && WorldUtils.horizontalDistance(this.computeClusterCenter(tree), WorldUtils.centerOf(routeCenter)) >= 8.0) {
                continue;
            }
            double dist = this.computeDistanceToCluster(tree, refOrigin);
            if (best == null || dist < bestDist) {
                bestDist = dist;
                best = tree;
            }
        }
        if (best == null) {
            return false;
        }
        this.onTreeFinished(this.selectTreeFromCluster(best));
        this.ensureWalkStarted();
        return true;
    }

    public static final void processHelixTreeHarvester(HelixTreeHarvester self) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster != null) {
            cluster.setPrimaryBlockPos(null);
        }
        self.fallbackItemSet.clear();
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix: reached a position with a reachable " + self.resolveCurrentStageBlock().getText() + " target");
    }

    public static final Unit resolveHelixTreeHarvester(HelixTreeHarvester self, Pair pair, String err) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster != null) {
            cluster.setPrimaryBlockPos(null);
        }
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix: failed to reach approach position " + pair.getFirst() + ": " + err);
        return Unit.INSTANCE;
    }

    public static final void resetHelixTreeHarvester(HelixTreeHarvester self, Pair pair) {
        self.alternateEnabled = true;
        self.alternateItemSet.add(pair.getFirst());
        self.fallbackItemSet.clear();
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix birch: landed on red branch " + pair.getFirst());
    }

    public static final Unit resolveHelixTreeHarvesterPrimary(HelixTreeHarvester self, Pair pair, String err) {
        self.alternateItemSet.add(pair.getFirst());
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix birch: failed to etherwarp to red branch " + pair.getFirst());
        return Unit.INSTANCE;
    }

    public static final void processHelixTreeHarvesterPrimary(HelixTreeHarvester self) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        if (cluster.getBlockPos() != null) {
            ForagingMacroFeature.INSTANCE.getCache().put(cluster.getBlockPos(), Unit.INSTANCE);
        }
        ForagingMacroFeature.INSTANCE.applyCollection(cluster.getPrimaryItemSet());
        self.secondaryItemSet.clear();
        self.fallbackItemSet.clear();
        self.extendedItemSet.clear();
        self.onStrategyStop();
    }

    public static final void processHelixTreeHarvesterSecondary(HelixTreeHarvester self) {
        ForagingTreeCluster cluster = self.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        if (cluster.getBlockPos() != null) {
            self.fallbackItemSet.add(cluster.getBlockPos());
        }
        self.onStrategyStop();
        cluster.setPrimaryBlockPos(null);
    }

    public static final Set accessItemSet(HelixTreeHarvester self) {
        return self.itemSet;
    }

    public static final class Holder implements Function1 {
        public static final Holder INSTANCE = new Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof Creaking;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class PositionEntry implements Function1 {
        public final Vec3 position;
        public final double distance;

        public PositionEntry(Vec3 position, double distance) {
            this.position = position;
            this.distance = distance;
        }

        public final Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }
}
