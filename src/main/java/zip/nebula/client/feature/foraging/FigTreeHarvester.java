package zip.nebula.client.feature.foraging;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.foraging.harvester.FigTreePhaseExecutor;
import zip.nebula.client.feature.foraging.harvester.FigTreeSelectorHelper;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class FigTreeHarvester extends AbstractTreeChopper {
    public Mode nestedState = Mode.APPROACH_ROOTS;
    public BlockPos blockPos;
    public int count;
    public final Cache entryCache = Caffeine.newBuilder().maximumSize(40L).expireAfterWrite(5L, TimeUnit.MINUTES).build();
    public BlockPos primaryBlockPos;
    public int primaryCount;
    public int secondaryCount;
    public int alternateCount;
    public int fallbackCount;
    public List items = CollectionsKt.emptyList();
    public ForagingAxeManager.HitPlan primaryNestedState;
    public int extendedCount;
    public Map lookupMap = new LinkedHashMap();
    public int internalCount;
    public RotationHandle rotationHandle;
    public PrimaryPositionEntry secondaryNestedState;
    public final Set itemSet = new LinkedHashSet();
    public int directCount;
    public BlockPos secondaryBlockPos;
    public BlockPos alternateBlockPos;
    public boolean enabled;
    public int cachedCount;
    public PrimaryMode alternateNestedState = PrimaryMode.ETHERWARP;

    public static final Set primaryItemSet;

    static {
        Set builder = SetsKt.createSetBuilder();
        for (int x = -606; x < -595; x++) {
            for (int y = 106; y < 112; y++) {
                for (int z = 8; z < 18; z++) {
                    builder.add(new BlockPos(x, y, z));
                }
            }
        }
        primaryItemSet = SetsKt.build(builder);
    }

    @Override
    public boolean needsNewTreeTarget() {
        return this.getActiveTreeTarget() == null || this.nestedState == Mode.APPROACH_ROOTS;
    }

    @Override
    public boolean shouldUsePathfinder() {
        return this.nestedState == Mode.APPROACH_ROOTS;
    }

    @Override
    public String getStrategyStatusText() {
        return NebulaRuntime.resolveTextAlt(this.nestedState.name());
    }

    public void processFigPhase(Mode mode) {
        if (this.nestedState != mode) {
            ForagingMacroFeature.INSTANCE.applyLabel("Fig phase: " + this.nestedState + " -> " + mode);
            this.nestedState = mode;
        }
    }

    @Override
    public int getMaxSearchRadius() {
        return ForagingMacroFeature.INSTANCE.getCountPrimary();
    }

    @Override
    public void onTreeFinished(ForagingTreeCluster foragingTreeCluster) {
        FigTreeHarvesterTasks.onTreeFinished(this, foragingTreeCluster);
    }

    @Override
    public void tickStrategy() {
        if (this.isBlockedByPlayer()) {
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && this.getTargetClusterLogs().isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel(this.nestedState + ": tree is gone, stopping the walk");
            if (this.nestedState != Mode.APPROACH_ROOTS) {
                ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            }
            this.clearActiveTreeLogs();
            return;
        }
        switch (this.nestedState) {
            case APPROACH_ROOTS -> FigTreePhaseExecutor.tickApproachRoots(this, primaryItemSet);
            case MINE_ROOTS -> tickMineRoots();
            case CENTER_ON_TREE -> tickCenterOnTree();
            case MINE_ABOVE_STANDING -> tickMineAboveStanding();
            case JUMP_MINE -> FigTreeHarvesterTasks.resetState(this);
            case REPOSITION -> tickReposition();
            case FINISH_REMAINING -> tickFinishRemaining();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Override
    public void onStrategyStop() {
        ForagingTreeCluster activeTree = this.getActiveTreeTarget();
        if (activeTree == null) {
            return;
        }
        activeTree.setBlockPos(null);
        activeTree.getPrimaryItemSet().clear();
        BlockMiningController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        if (this.nestedState == Mode.FINISH_REMAINING) {
            this.alternateBlockPos = null;
        }
        this.resetStatePrimary();
    }

    @Override
    public void onStrategyStart() {
        this.processFigPhase(Mode.APPROACH_ROOTS);
        this.blockPos = null;
        this.count = 0;
        this.primaryBlockPos = null;
        this.primaryCount = 0;
        this.secondaryCount = 0;
        this.alternateCount = 0;
        this.fallbackCount = 0;
        this.items = CollectionsKt.emptyList();
        this.primaryNestedState = null;
        this.extendedCount = 0;
        this.lookupMap.clear();
        this.internalCount = 0;
        this.resetStatePrimary();
        this.secondaryNestedState = null;
        this.itemSet.clear();
        this.directCount = 0;
        this.secondaryBlockPos = null;
        this.alternateBlockPos = null;
        this.enabled = false;
        this.cachedCount = 0;
        this.alternateNestedState = PrimaryMode.ETHERWARP;
        EtherwarpExecutorTask.INSTANCE.stopIfRunning();
        this.setActiveWalkHandle(null);
        this.getActionTimer().reset();
        this.getBlacklistCache().invalidateAll();
        this.entryCache.invalidateAll();
    }

    @Override
    public void resetTreeState() {
        if (this.nestedState == Mode.JUMP_MINE || this.nestedState == Mode.FINISH_REMAINING) {
            ForagingMacroFeature.INSTANCE.applyLabel("Sweep sound in " + this.nestedState + ", clearing jump state");
        }
        super.resetTreeState();
        this.items = CollectionsKt.emptyList();
        this.primaryNestedState = null;
        this.extendedCount = 0;
    }

    @Override
    public void renderTreeOverlay(Render3DEvent render3DEvent) {
        super.renderTreeOverlay(render3DEvent);
        Color standColor = new Color(144, 238, 144);
        for (Object item : this.entryCache.asMap().keySet()) {
            BlockPos pos = (BlockPos) item;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), standColor, standColor, 0.0, false, false, 8, null);
        }
    }

    public void processTarget(Mode nextMode) {
        switch (this.nestedState) {
            case APPROACH_ROOTS -> {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.primaryBlockPos = null;
                this.primaryCount = 0;
                this.secondaryCount = 0;
            }
            case MINE_ROOTS, MINE_ABOVE_STANDING -> {
                BlockMiningController.INSTANCE.stopTask();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                ForagingTreeCluster activeTree = this.getActiveTreeTarget();
                if (activeTree != null) {
                    activeTree.setBlockPos(null);
                    activeTree.getPrimaryItemSet().clear();
                }
            }
            case CENTER_ON_TREE -> {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.fallbackCount = 0;
            }
            case JUMP_MINE -> {
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.items = CollectionsKt.emptyList();
                this.primaryNestedState = null;
                this.extendedCount = 0;
                this.lookupMap.clear();
                this.internalCount = 0;
                this.resetStatePrimary();
            }
            case REPOSITION -> {
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                }
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.secondaryNestedState = null;
            }
            case FINISH_REMAINING -> {
                EtherwarpExecutorTask.INSTANCE.stopIfRunning();
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                }
                BlockMiningController.INSTANCE.stopTask();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.secondaryBlockPos = null;
                this.alternateBlockPos = null;
                this.enabled = false;
                this.cachedCount = 0;
                this.alternateNestedState = PrimaryMode.ETHERWARP;
            }
            default -> throw new NoWhenBranchMatchedException();
        }
        this.processFigPhase(nextMode);
    }

    private void tickMineRoots() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        List<BlockPos> roots = FigTreePhaseExecutor.collectRemainingRootLogs(cluster, this.count);
        if (roots.isEmpty()) {
            this.blockPos = this.findNextReachableLog();
            this.processTarget(Mode.CENTER_ON_TREE);
            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> CENTER_ON_TREE, all roots mined");
            return;
        }
        if (cluster.getBlockPos() == null || !ForagingMacroFeature.INSTANCE.canHandleBlockPos(cluster.getBlockPos())) {
            BlockPos nextRoot = FigTreeSelectorHelper.selectBestRootMiningTarget(this);
            if (nextRoot == null) {
                if (this.alternateCount >= 3) {
                    this.blockPos = this.findNextReachableLog();
                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> CENTER_ON_TREE (gave up re-approaching after " + this.alternateCount + " attempts)");
                    this.processTarget(Mode.CENTER_ON_TREE);
                } else {
                    this.alternateCount++;
                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> APPROACH_ROOTS (re-approach #" + this.alternateCount + ", " + roots.size() + " invisible roots)");
                    this.processTarget(Mode.APPROACH_ROOTS);
                }
                return;
            }
            this.processBlockPos(nextRoot);
        }
        BlockMiningController.INSTANCE.applyBlockPos(cluster.getBlockPos(), this.getActiveWalkHandle());
    }

    private void tickCenterOnTree() {
        if (this.blockPos == null) {
            this.blockPos = this.findNextReachableLog();
        }
        if (this.blockPos == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, no center found");
            this.processTarget(Mode.MINE_ABOVE_STANDING);
            return;
        }
        if (this.matchesTreeArea("CENTER_ON_TREE")) {
            return;
        }
        Vec3 centerVec = WorldUtils.centerOf(this.blockPos);
        double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), centerVec);
        if (horizDist <= 0.5) {
            ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, dist=" + String.format("%.2f", horizDist));
            this.processTarget(Mode.MINE_ABOVE_STANDING);
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            this.processTargetInternal();
            return;
        }
        BlockPos standPos = this.resolveStandPosition(this.blockPos);
        if (standPos == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, no walkable block near center");
            this.processTarget(Mode.MINE_ABOVE_STANDING);
            return;
        }
        this.entryCache.put(standPos, Unit.INSTANCE);
        Vec3 lookTarget = new Vec3(centerVec.x, (double) standPos.getY() + 4.0, centerVec.z);
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(standPos),
            new PathTravelModes(false, false, false, false, false, false, 63, null),
            new PathfindingEngine.Settings(
                () -> processFigTreeHarvesterPrimary(this),
                (Function1) err -> resolveFigTreeHarvester(this, centerVec, (String) err),
                0.8, lookTarget, false,
                DurationKt.toDuration(5, DurationUnit.SECONDS),
                new WalkSettings(this.count + 6)
            ),
            null, 8, null
        );
    }

    private void tickMineAboveStanding() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null || this.matchesTreeArea("MINE_ABOVE_STANDING")) {
            return;
        }
        if (cluster.getBlockPos() != null && ForagingMacroFeature.INSTANCE.canHandleBlockPos(cluster.getBlockPos())) {
            BlockMiningController.MiningSettings handle = this.getActiveWalkHandle();
            double reach = handle != null ? handle.getReach() : 4.2;
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, cluster.getBlockPos(), reach, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                BlockMiningController.INSTANCE.applyBlockPos(cluster.getBlockPos(), handle);
                return;
            }
            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ABOVE_STANDING: target " + cluster.getBlockPos() + " no longer visible from ground, clearing");
            cluster.setBlockPos(null);
            cluster.getPrimaryItemSet().clear();
        }
        BlockPos target = FigTreeSelectorHelper.selectBestStandingMiningTarget(this);
        if (target != null) {
            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ABOVE_STANDING: mining " + target + " (Y=" + target.getY() + ")");
            this.processBlockPos(target);
            BlockMiningController.INSTANCE.applyBlockPos(target, this.getActiveWalkHandle());
            return;
        }
        int remaining = 0;
        for (Object item : cluster.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && !WorldUtils.getLoadedBlockState(pos).isAir()) {
                remaining++;
            }
        }
        ForagingMacroFeature.INSTANCE.applyLabel("MINE_ABOVE_STANDING -> JUMP_MINE, no ground-reachable blocks (" + remaining + " blocks remain in tree)");
        this.processTarget(Mode.JUMP_MINE);
    }

    private void tickReposition() {
        if (this.matchesTreeArea("REPOSITION")) {
            return;
        }
        if (this.secondaryNestedState == null) {
            this.processText("REPOSITION: spot not reached");
            return;
        }
        BlockPos standPos = this.secondaryNestedState.getBlockPos();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            this.processTargetInternal();
            return;
        }
        this.entryCache.put(standPos, Unit.INSTANCE);
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(standPos);
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            new PathTravelModes(false, false, false, false, false, false, 63, null),
            new PathfindingEngine.Settings(
                () -> processBlockPos(standPos, this),
                (Function1) err -> resolveREPOSITIONPath(standPos, this, (String) err),
                0.8,
                this.secondaryNestedState.getPosition(),
                false,
                DurationKt.toDuration(5, DurationUnit.SECONDS),
                new WalkSettings(this.count + 6)
            ),
            null, 8, null
        );
    }

    private void tickFinishRemaining() {
        List remaining = this.getTargetClusterLogs();
        if (remaining.isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: tree complete");
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            this.clearActiveTreeLogs();
            return;
        }
        if (this.matchesTreeArea("FINISH_REMAINING")) {
            return;
        }
        switch (this.alternateNestedState) {
            case ETHERWARP -> {
                if (!ForagingMacroFeature.INSTANCE.isReady()) {
                    ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: etherwarp disabled, trying axe throw");
                    ForagingAxeManager.INSTANCE.hasState();
                    this.alternateNestedState = PrimaryMode.AXE_THROW;
                    return;
                }
                FigTreePhaseExecutor.tickEtherwarpPhase(this);
            }
            case AXE_THROW -> {
                if (!this.isState()) {
                    handleAxeThrowThresholdNotMet(remaining.size());
                    return;
                }
                this.releaseAttackKeys();
            }
            case GIVE_UP -> {
                ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: " + remaining.size() + " blocks unreachable, abandoning");
                this.skipCurrentTree("the remaining " + remaining.size() + " blocks could not be reached");
                this.clearActiveTreeLogs();
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void handleAxeThrowThresholdNotMet(int remainingCount) {
        ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
        int total = (targetCluster != null && targetCluster.getBlocks() != null) ? targetCluster.getBlocks().size() : 0;
        int choppedPct = total > 0 ? (int) ((double) (total - remainingCount) / (double) total * 100.0) : 0;
        int threshold = ForagingMacroFeature.INSTANCE.getFigAxeThrowThreshold().intValue();
        ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: axe throw not allowed (chopped " + choppedPct + "%, threshold " + threshold + "%)");
        NebulaChatLogger.processTextPrimary(
            ForagingMacroFeature.INSTANCE.getMacroName(),
            "Waiting to throw the axe until " + threshold + "% is chopped. This tree is at " + choppedPct + "%, so the last blocks may be skipped."
        );
        this.alternateNestedState = PrimaryMode.GIVE_UP;
    }

    public void resetStatePrimary() {
        if (this.rotationHandle != null) {
            this.rotationHandle.processTarget();
            this.rotationHandle = null;
        }
    }

    public void processText(String reason) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        this.resetStatePrimary();
        CollectionsKt.addAll(this.itemSet, MobHeadTextureUtil.resolveItemsForEntity(MinecraftAccessor.getPlayer()));
        PrimaryPositionEntry stand = this.directCount < 8 ? this.selectFigStandPosition() : null;
        if (stand == null) {
            ForagingMacroFeature.INSTANCE.applyLabel(reason + " -> FINISH_REMAINING, no other spot reaches the remaining blocks (repositions=" + this.directCount + ")");
            this.processTarget(Mode.FINISH_REMAINING);
            return;
        }
        this.directCount++;
        this.itemSet.add(stand.getBlockPos());
        this.processTarget(Mode.REPOSITION);
        this.secondaryNestedState = stand;
        ForagingMacroFeature.INSTANCE.applyLabel(reason + " -> REPOSITION to " + stand.getBlockPos() + " (" + this.directCount + "/8)");
    }

    public final BlockPos findNextReachableLog() {
        return FigTreeHarvesterTasks.findNextReachableLog(this);
    }

    public final PrimaryPositionEntry selectFigStandPosition() {
        return FigTreeHarvesterTasks.selectFigStandPosition(this);
    }

    public final BlockPos findBestRootBreakPos() {
        return FigTreeHarvesterTasks.findBestRootBreakPos(this);
    }

    public final boolean hasRemainingFigTargets() {
        return FigTreeHarvesterTasks.hasRemainingFigTargets(this);
    }

    public List<BlockPos> resolveItems() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return CollectionsKt.emptyList();
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List<BlockPos> candidates = new ArrayList<>();
        for (Object item : cluster.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)
                && !WorldUtils.getLoadedBlockState(pos).isAir()
                && WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), playerPos) <= 4.0
                && ((Number) this.lookupMap.getOrDefault(pos, 0)).intValue() < 4) {
                candidates.add(pos);
            }
        }
        return candidates;
    }

    public BlockPos resolveBlockPos(List list) {
        if (list.isEmpty()) {
            return null;
        }
        if (this.items.isEmpty()) {
            this.items = ForagingAxeManager.INSTANCE.resolveItems(MinecraftAccessor.getPlayer().position(), false);
        }
        ForagingAxeManager.HitPlan hitPlan = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, this.items, list, 0.0, 4, null);
        if (hitPlan != null) {
            return hitPlan.getBlock();
        }
        ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: no blocks reachable by simulated jump arc (candidates=" + list.size() + ")");
        return null;
    }

    @Override
    public boolean hasAlternativeTree() {
        return FigTreeSelectorHelper.tryAcquireNearbyRouteTree(this);
    }

    public void processBlockPos(BlockPos pos) {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster != null) {
            cluster.setBlockPos(pos);
            cluster.getPrimaryItemSet().clear();
            cluster.getPrimaryItemSet().addAll(
                TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null)
            );
        }
    }

    public void processTargetInternal() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        BlockPos lookedBlock = (hitResult instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK)
            ? bhr.getBlockPos()
            : null;
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        Set treeLogs = (cluster != null && cluster.getItemSet() != null) ? cluster.getItemSet() : SetsKt.emptySet();
        if (CollectionsKt.contains(treeLogs, lookedBlock)) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    public boolean isState() {
        int threshold = ForagingMacroFeature.INSTANCE.getFigAxeThrowThreshold().intValue();
        if (threshold >= 100) {
            return false;
        }
        ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
        if (targetCluster == null || targetCluster.getBlocks().isEmpty()) {
            return false;
        }
        int total = targetCluster.getBlocks().size();
        int remaining = this.getTargetClusterLogs().size();
        int choppedPct = (int) ((double) (total - remaining) / (double) total * 100.0);
        return choppedPct >= threshold;
    }

    static final List resolveItems(List list, double eyeHeight, Vec3 feetPos) {
        return FigTreeSelectorHelper.filterLogsNearStandBand(list, eyeHeight, feetPos);
    }

    static final boolean isArmorStand(ArmorStand armorStand) {
        return armorStand.isInvisible();
    }

    static final boolean matchesArmorStand(ArmorStand armorStand) {
        return StringsKt.contains(armorStand.getDisplayName().getString(), ForagingMacroFeature.INSTANCE.getForagingBlock().getText(), true);
    }

    public static final void processFigTreeHarvester(FigTreeHarvester self) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.primaryBlockPos = null;
        self.primaryCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: arrived at walk target (" + self.primaryCount + "/4)");
    }

    public static final Unit resolveFigTreeHarvester(FigTreeHarvester self, String err) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.primaryBlockPos = null;
        self.primaryCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: pathfinding failed (" + self.primaryCount + "/4)");
        return Unit.INSTANCE;
    }

    public static final void processFigTreeHarvesterPrimary(FigTreeHarvester self) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (!self.matchesTreeArea("CENTER_ON_TREE")) {
            ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING via pathfinding");
            self.processTarget(Mode.MINE_ABOVE_STANDING);
        }
    }

    public static final Unit resolveFigTreeHarvester(FigTreeHarvester self, Vec3 centerVec, String err) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.fallbackCount++;
        if (self.fallbackCount >= 5) {
            double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), centerVec);
            if (horizDist > 6.0) {
                ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE: pathfinding failed " + self.fallbackCount + " times far from center, abandoning");
                self.skipCurrentTree("it could not walk close enough to the center");
                self.clearActiveTreeLogs();
            } else {
                ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, pathfinding failed " + self.fallbackCount + " times, proceeding");
                self.processTarget(Mode.MINE_ABOVE_STANDING);
            }
        }
        return Unit.INSTANCE;
    }

    public static final void processBlockPos(BlockPos pos, FigTreeHarvester self) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        ForagingMacroFeature.INSTANCE.applyLabel("REPOSITION -> MINE_ABOVE_STANDING, reached " + pos);
        self.processTarget(Mode.MINE_ABOVE_STANDING);
    }

    public static final Unit resolveREPOSITIONPath(BlockPos pos, FigTreeHarvester self, String err) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        ForagingMacroFeature.INSTANCE.applyLabel("REPOSITION: path to " + pos + " failed: " + err);
        self.secondaryNestedState = null;
        return Unit.INSTANCE;
    }

    public static final void processFigTreeHarvesterSecondary(FigTreeHarvester self) {
        EtherwarpExecutorTask.INSTANCE.stopTask();
        self.enabled = true;
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: landed on " + self.secondaryBlockPos + ", re-equipped axe");
    }

    public static final void processFigTreeHarvesterAlternate(FigTreeHarvester self) {
        EtherwarpExecutorTask.INSTANCE.stopTask();
        self.cachedCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: failed to reach " + self.secondaryBlockPos + ", attempt " + self.cachedCount + "/5");
        if (self.secondaryBlockPos != null) {
            ForagingMacroFeature.INSTANCE.getCache().put(self.secondaryBlockPos, Unit.INSTANCE);
        }
        self.secondaryBlockPos = null;
        self.enabled = false;
        if (self.cachedCount >= 5) {
            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP -> AXE_THROW, too many failed attempts");
            NebulaChatLogger.processTextPrimary(
                ForagingMacroFeature.INSTANCE.getMacroName(),
                "Could not etherwarp to this tree after several tries. Trying axe throw instead."
            );
            ForagingAxeManager.INSTANCE.hasState();
            self.alternateNestedState = PrimaryMode.AXE_THROW;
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

    public static final class Holder implements Function1 {
        public static final Holder INSTANCE = new Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public enum Mode {
        APPROACH_ROOTS,
        MINE_ROOTS,
        CENTER_ON_TREE,
        MINE_ABOVE_STANDING,
        JUMP_MINE,
        REPOSITION,
        FINISH_REMAINING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record PrimaryPositionEntry(BlockPos blockPos, int count, Vec3 position) {
        public BlockPos getBlockPos() { return this.blockPos; }
        public int getCount() { return this.count; }
        public Vec3 getPosition() { return this.position; }
    }

    public record SecondaryPositionEntry(BlockPos blockPos, Vec3 position, List items) {
        public BlockPos getBlockPos() { return this.blockPos; }
        public Vec3 getPosition() { return this.position; }
        public List getItems() { return this.items; }
    }

    public enum PrimaryMode {
        ETHERWARP, AXE_THROW, GIVE_UP;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
