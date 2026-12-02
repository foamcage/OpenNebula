package zip.nebula.client.feature.foraging;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class HubParkForagingStrategy implements ForagingTreeStrategy {
    public final AABB bounds = AABB.encapsulatingFullBlocks(new BlockPos(-75, 70, 0), new BlockPos(-121, 87, 63));
    public ForagingTreeCluster context;
    public Phase currentPhase = Phase.FINDING;
    public final Cache cache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public BlockMiningController.MiningSettings phase;
    public int tickCounter;
    public boolean enabled;

    @Override
    public boolean needsNewTreeTarget() {
        return this.currentPhase != Phase.BREAKING;
    }

    @Override
    public String getStrategyStatusText() {
        return NebulaRuntime.resolveTextAlt(this.currentPhase.name());
    }

    @Override
    public ForagingTreeCluster getActiveTreeTarget() {
        return this.context;
    }

    private void applyPhase(Phase nextPhase) {
        if (this.currentPhase != nextPhase) {
            ForagingMacroFeature.INSTANCE.applyLabel("Hub/Park phase: " + this.currentPhase + " -> " + nextPhase);
            this.currentPhase = nextPhase;
        }
    }

    @Override
    public void tickTreeMovement() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !MovementPathExecutor.INSTANCE.isRunning()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            return;
        }
        switch (this.currentPhase) {
            case FINDING -> tickFindingPhase();
            case WALKING -> tickWalkingPhase();
            case BREAKING -> tickBreakingPhase();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickFindingPhase() {
        BlockPos targetLog = selectBestRemainingLogInCluster(this.getActiveTreeTarget());
        if (targetLog != null) {
            this.getActiveTreeTarget().setBlockPos(targetLog);
        } else {
            targetLog = acquireNewTreeTarget();
            if (targetLog == null) {
                return;
            }
        }
        ForagingTreeCluster activeCluster = this.getActiveTreeTarget();
        if (evictIfPlayerTooClose(activeCluster)) {
            return;
        }
        activeCluster.getPrimaryItemSet().clear();
        activeCluster.getPrimaryItemSet().addAll(
            TreeLogClusterScanner.computeItems(
                TreeLogClusterScanner.INSTANCE, targetLog, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null
            )
        );
        ensureMiningSettingsInitialized();
        Rotation directRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, targetLog, this.phase.getReach() - 0.5, null,
            false, false, false, false, false, false, false, null, 2044, null
        );
        if (directRot != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.applyPhase(Phase.BREAKING);
        } else {
            this.applyPhase(Phase.WALKING);
        }
    }

    private BlockPos selectBestRemainingLogInCluster(ForagingTreeCluster cluster) {
        if (cluster == null) {
            return null;
        }
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (Object item : cluster.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)) {
                continue;
            }
            double score = ForagingMacroFeature.INSTANCE.resolveDistanceForBlockPos(pos, 0.0F);
            if (best == null || score < bestScore) {
                bestScore = score;
                best = pos;
            }
        }
        return best;
    }

    private BlockPos acquireNewTreeTarget() {
        ForagingTreeCluster finishedCluster = this.getActiveTreeTarget();
        if (finishedCluster != null && this.enabled) {
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            this.enabled = false;
        }
        Pair pair = ForagingMacroFeature.INSTANCE.getPair();
        if (pair == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("No valid tree target found #1");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            abandonActiveCluster();
            return null;
        }
        BlockPos targetLog = (BlockPos) pair.component1();
        Set clusterSet = (Set) pair.component2();
        if (isHubRestrictedZone(clusterSet)) {
            return null;
        }
        if (targetLog == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("No valid tree target found #2");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            clearClusterTargetSelection();
            this.context = null;
            this.enabled = false;
            this.applyPhase(Phase.FINDING);
            return null;
        }
        this.context = new ForagingTreeCluster(targetLog, clusterSet);
        this.enabled = false;
        return targetLog;
    }

    private void tickWalkingPhase() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        BlockPos targetLog = cluster != null ? cluster.getBlockPos() : null;
        if (targetLog == null) {
            this.applyPhase(Phase.FINDING);
            return;
        }
        ForagingMacroFeature.INSTANCE.updateStateAux();
        if (evictIfPlayerTooClose(cluster)) {
            return;
        }
        if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(targetLog)) {
            ForagingMacroFeature.INSTANCE.applyLabel("Target no longer valid");
            ForagingMacroFeature.INSTANCE.getCache().put(targetLog, Unit.INSTANCE);
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            clearClusterTargetSelection();
            this.applyPhase(Phase.FINDING);
            return;
        }
        if (!ensureWalkDestinationSelected(cluster, targetLog)) {
            return;
        }
        Rotation reachRot = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, targetLog, 4.0, null,
            false, false, false, false, false, false, false, null, 2044, null
        );
        if (reachRot != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.tickCounter = 0;
            this.applyPhase(Phase.BREAKING);
        } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            tickWhilePathingToTree(cluster, targetLog);
        } else {
            startWalkPathToTree(cluster, targetLog);
        }
    }

    private boolean ensureWalkDestinationSelected(ForagingTreeCluster cluster, BlockPos targetLog) {
        if (cluster.getPrimaryBlockPos() != null) {
            return true;
        }
        BlockPos standSpot = ForagingAxeManager.invokeWithDefaults(
            ForagingAxeManager.INSTANCE,
            targetLog,
            this.phase.getReach() - 1.0,
            this.cache.asMap().keySet(),
            ForagingMacroFeature.INSTANCE.getCache().asMap().keySet(),
            null, 16, null
        );
        cluster.setPrimaryBlockPos(standSpot);
        if (standSpot == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("No walkable position or tree too far");
            abandonActiveCluster();
            return false;
        }
        return true;
    }

    private void tickWhilePathingToTree(ForagingTreeCluster cluster, BlockPos targetLog) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        BlockPos lookedBlock = hitResult instanceof BlockHitResult bhr ? bhr.getBlockPos() : null;
        if (lookedBlock != null && cluster.getItemSet().contains(lookedBlock)) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
        this.tickCounter++;
        if (this.tickCounter >= 10) {
            this.tickCounter = 0;
            trySwitchToCloserTree(cluster, targetLog);
        }
    }

    private void startWalkPathToTree(ForagingTreeCluster cluster, BlockPos targetLog) {
        this.tickCounter = 0;
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(cluster.getPrimaryBlockPos());
        MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
        double lookDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), WorldUtils.centerOf(targetLog)) < 10.0
            ? 50.0
            : 8.0;
        double rotDuration = ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.9;
        WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, rotDuration, lookDist, true, 15, null));
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            new PathfindingEngine.Settings(
                () -> processHubParkForagingStrategy(this),
                (Function1) err -> onHubParkForagingStrategy(this, cluster, (String) err),
                WorldUtils.centerOf(targetLog),
                false,
                walkSettings
            ),
            null, 8, null
        );
    }

    private void tickBreakingPhase() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        BlockPos targetLog = cluster != null ? cluster.getBlockPos() : null;
        if (targetLog == null) {
            this.applyPhase(Phase.FINDING);
            return;
        }
        ForagingMacroFeature.INSTANCE.updateStateAux();
        if (evictIfPlayerTooClose(cluster)) {
            return;
        }
        if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(targetLog)) {
            ForagingMacroFeature.INSTANCE.applyLabel("Target no longer valid");
            this.enabled = true;
            ForagingMacroFeature.INSTANCE.getCache().put(targetLog, Unit.INSTANCE);
            cluster.setBlockPos(null);
            cluster.setPrimaryBlockPos(null);
            this.applyPhase(Phase.FINDING);
            return;
        }
        if (ForagingMacroFeature.INSTANCE.getContextAlt().acceptsBlock(targetLog, WorldUtils.getBlockStateOrCached(targetLog))) {
            if (areAllClusterLogsClearedOrIgnored(cluster)) {
                ForagingMacroFeature.INSTANCE.applyIterablePrimary(cluster.getPrimaryItemSet());
            }
            BlockMiningController.INSTANCE.applyBlockPos(targetLog, this.phase);
        }
    }

    private static boolean areAllClusterLogsClearedOrIgnored(ForagingTreeCluster cluster) {
        ForagingMacroFeature macro = ForagingMacroFeature.INSTANCE;
        for (Object item : cluster.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (macro.getCache().getIfPresent(pos) == null
                && !WorldUtils.getBlockStateOrCached(pos).isAir()
                && macro.getCachePrimary().getIfPresent(pos) == null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void resetTreeState() {
        this.enabled = true;
        BlockMiningController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        clearClusterTargetSelection();
        this.applyPhase(Phase.FINDING);
    }

    @Override
    public void tickTreeChopping() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        ForagingMacroFeature.INSTANCE.applyIterablePrimary(cluster.getItemSet());
        BlockMiningController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        this.context = null;
        this.enabled = false;
        this.applyPhase(Phase.FINDING);
    }

    @Override
    public void stopTreeStrategy() {
        BlockMiningController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        this.context = null;
        this.applyPhase(Phase.FINDING);
        this.cache.invalidateAll();
        this.tickCounter = 0;
        this.enabled = false;
    }

    @Override
    public void renderTreeOverlay(Render3DEvent render3DEvent) {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        if (cluster.getBlockPos() != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, new AABB(cluster.getBlockPos()),
                ColorUtil.withAlpha(Color.BLUE, 100), ColorUtil.withAlpha(Color.BLUE, 160),
                0.0, false, false, 56, null
            );
        }
        if (cluster.getPrimaryBlockPos() != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, new AABB(cluster.getPrimaryBlockPos()),
                ColorUtil.withAlpha(Color.MAGENTA, 100), ColorUtil.withAlpha(Color.MAGENTA, 160),
                0.0, false, false, 56, null
            );
        }
        for (Object item : cluster.getItemSet()) {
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

    private boolean trySwitchToCloserTree(ForagingTreeCluster currentCluster, BlockPos currentTarget) {
        double currentScore = ForagingMacroFeature.INSTANCE.resolveDistanceForBlockPos(currentTarget);
        Pair pair = ForagingMacroFeature.INSTANCE.getPair();
        if (pair == null) {
            return false;
        }
        BlockPos candidatePos = (BlockPos) pair.component1();
        Set candidateSet = (Set) pair.component2();
        if (isHubRestrictedZone(candidateSet) || currentCluster.getItemSet().contains(candidatePos)) {
            return false;
        }
        double candidateScore = ForagingMacroFeature.INSTANCE.resolveDistanceForBlockPos(candidatePos);
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double candidateDist = playerPos.distanceTo(WorldUtils.centerOf(candidatePos));
        double currentDist = playerPos.distanceTo(WorldUtils.centerOf(currentTarget));
        if (candidateScore >= currentScore * 0.4 && (candidateDist >= 8.0 || currentDist <= 20.0)) {
            return false;
        }
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Switching target: currentCost=" + String.format("%.1f", currentScore)
                + " currentDist=" + String.format("%.1f", currentDist)
                + ", newCost=" + String.format("%.1f", candidateScore)
                + " newDist=" + String.format("%.1f", candidateDist)
        );
        ForagingMacroFeature.INSTANCE.applyIterable(currentCluster.getItemSet());
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.context = new ForagingTreeCluster(candidatePos, candidateSet);
        this.enabled = false;
        this.tickCounter = 0;
        this.applyPhase(Phase.FINDING);
        return true;
    }

    private boolean isHubRestrictedZone(Set clusterSet) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB) {
            return false;
        }
        for (Object item : clusterSet) {
            if (this.bounds.intersects((BlockPos) item)) {
                ForagingMacroFeature.INSTANCE.applyIterablePrimary(clusterSet);
                return true;
            }
        }
        return false;
    }

    private void clearClusterTargetSelection() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster != null) {
            cluster.setBlockPos(null);
            cluster.setPrimaryBlockPos(null);
            cluster.getPrimaryItemSet().clear();
            BlockMiningController.INSTANCE.stopTask();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            this.tickCounter = 0;
        }
    }

    private boolean evictIfPlayerTooClose(ForagingTreeCluster cluster) {
        if (cluster == null || cluster.getItemSet().isEmpty()) {
            return false;
        }
        Vec3 centroid = BlockCentroidUtil.resolveVecForCollection(cluster.getItemSet());
        boolean contested = false;
        for (Object item : ForagingMacroFeature.INSTANCE.getItems()) {
            Player player = (Player) item;
            if (WorldUtils.horizontalDistance(player.position(), centroid) < 5.0) {
                contested = true;
                break;
            }
        }
        if (!contested) {
            return false;
        }
        ForagingMacroFeature.INSTANCE.applyIterablePrimary(cluster.getItemSet());
        clearClusterTargetSelection();
        this.context = null;
        this.enabled = false;
        this.applyPhase(Phase.FINDING);
        return true;
    }

    private void abandonActiveCluster() {
        ForagingTreeCluster cluster = this.getActiveTreeTarget();
        if (cluster != null) {
            ForagingMacroFeature.INSTANCE.applyIterablePrimary(cluster.getItemSet());
            this.context = null;
            this.applyPhase(Phase.FINDING);
            this.enabled = false;
        }
    }

    private void ensureMiningSettingsInitialized() {
        if (this.phase == null) {
            this.phase = ForagingMacroFeature.INSTANCE.computeConsumerCallback(
                () -> processHubParkForagingStrategyPrimary(this),
                () -> processHubParkForagingStrategySecondary(this)
            );
        }
    }

    public static final void processHubParkForagingStrategy(HubParkForagingStrategy strategy) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        strategy.applyPhase(Phase.BREAKING);
    }

    public static final Unit onHubParkForagingStrategy(HubParkForagingStrategy strategy, ForagingTreeCluster cluster, String err) {
        strategy.cache.put(cluster.getPrimaryBlockPos(), Unit.INSTANCE);
        cluster.setPrimaryBlockPos(null);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        return Unit.INSTANCE;
    }

    public static final void processHubParkForagingStrategyPrimary(HubParkForagingStrategy strategy) {
        ForagingTreeCluster cluster = strategy.getActiveTreeTarget();
        if (cluster != null) {
            strategy.enabled = true;
            ForagingMacroFeature.INSTANCE.applyIterablePrimary(cluster.getPrimaryItemSet());
            strategy.clearClusterTargetSelection();
            strategy.applyPhase(Phase.FINDING);
        }
    }

    public static final void processHubParkForagingStrategySecondary(HubParkForagingStrategy strategy) {
        ForagingTreeCluster cluster = strategy.getActiveTreeTarget();
        if (cluster == null) {
            return;
        }
        if (cluster.getBlockPos() != null) {
            ForagingMacroFeature.INSTANCE.getCache().put(cluster.getBlockPos(), Unit.INSTANCE);
        }
        cluster.setBlockPos(null);
        ForagingMacroFeature.INSTANCE.applyLabel("Mining failed");
    }

    public enum Phase {
        FINDING,
        WALKING,
        BREAKING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
