package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public abstract class AbstractTreeChopper implements ForagingTreeStrategy {

    public ForagingTreeCluster activeTreeTask;

    public ForagingTreeScanner.MappedTree activeTreeNode;

    public final CooldownTimer chopTimeoutTimer = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));

    public final CooldownTimer approachTimeoutTimer = new CooldownTimer(DurationKt.toDuration(60, DurationUnit.SECONDS));

    public BlockMiningController.MiningSettings blockBreakerConfig;

    public final CooldownTimer axeThrowCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));

    public final com.github.benmanes.caffeine.cache.Cache axeThrowAttemptCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();

    public boolean approachingTree;

    public final SkyBlockProfileTracker.Stage targetIsland = SkyBlockProfileTracker.Stage.GALATEA;

    public final int maxTreeBlockCount = Integer.MAX_VALUE;

    @JvmField
    public static final int COMPOSE_STABILITY;


    @Override
    public abstract boolean needsNewTreeTarget();

    @Override
    public ForagingTreeCluster getActiveTreeTarget() {
        return this.activeTreeTask;
    }

    public void setActiveTree(ForagingTreeCluster activeTreeTask2) {
        this.activeTreeTask = activeTreeTask2;
    }

    public final ForagingTreeScanner.MappedTree getTargetCluster() {
        return this.activeTreeNode;
    }

    public final BlockMiningController.MiningSettings getActiveWalkHandle() {
        return this.blockBreakerConfig;
    }

    public final void setActiveWalkHandle(BlockMiningController.MiningSettings blockBreakerConfig2) {
        this.blockBreakerConfig = blockBreakerConfig2;
    }

    public final CooldownTimer getActionTimer() {
        return this.axeThrowCooldownTimer;
    }

    public final com.github.benmanes.caffeine.cache.Cache getBlacklistCache() {
        return this.axeThrowAttemptCache;
    }

    public abstract void tickStrategy();

    public abstract void onStrategyStart();

    public abstract void onStrategyStop();

    public abstract void onTreeFinished(ForagingTreeCluster foragingTreeCluster);

    public boolean shouldUsePathfinder() {
        return this.approachingTree;
    }

    public SkyBlockProfileTracker.Stage getCurrentTreeState() {
        return this.targetIsland;
    }

    @Override
    public void tickTreeMovement() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !MovementPathExecutor.INSTANCE.isRunning()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            ForagingTreeScanner.MappedTree activeTreeNode2 = this.activeTreeNode;
            if (activeTreeNode2 != null) {
                ForagingTreeScanner.MappedTree mappedTree = this.isClusterReachable(activeTreeNode2) ? activeTreeNode2 : null;
                if (mappedTree != null) {
                    ForagingMacroFeature.INSTANCE.applyLabel(mappedTree.getBlockName() + " tree has a honey block near its center, skipping");
                    this.clearActiveTreeLogs();
                    return;
                }
            }
            activeTreeNode2 = this.activeTreeNode;
            if (activeTreeNode2 != null) {
                VeinContestTracker.VeinClaim veinClaim = this.findBestStandSpot(activeTreeNode2);
                ForagingTreeScanner.MappedTree mappedTree2 = ((veinClaim != null) && (veinClaim.isConfirmed())) ? activeTreeNode2 : null;
                if (mappedTree2 != null) {
                    ForagingMacroFeature.INSTANCE.applyLabel(mappedTree2.getBlockName() + " tree is claimed by another player, skipping");
                    this.skipCurrentTree("another player is chopping it");
                    this.clearActiveTreeLogs();
                    return;
                }
            }
            if (this.getActiveTreeTarget() != null) {
                if (this.shouldUsePathfinder()) {
                    this.chopTimeoutTimer.reset();
                    this.approachTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestamp());
                    if (CooldownTimer.hasElapsedWithDefaults(this.approachTimeoutTimer, false, 1, null)) {
                        ForagingMacroFeature.INSTANCE.applyLabel("Tree approach timed out after " + KotlinStdlib.durationInWholeSeconds(this.approachTimeoutTimer.getBaseDuration()) + "s, skipping");
                        this.skipCurrentTree("it could not get close enough in time");
                        this.clearActiveTreeLogs();
                        return;
                    }
                } else {
                    this.approachTimeoutTimer.reset();
                    this.chopTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestampPrimary());
                    if (CooldownTimer.hasElapsedWithDefaults(this.chopTimeoutTimer, false, 1, null)) {
                        ForagingMacroFeature.INSTANCE.applyLabel("Tree timed out after " + KotlinStdlib.durationInWholeSeconds(this.chopTimeoutTimer.getBaseDuration()) + "s, skipping");
                        this.skipCurrentTree("it took too long to chop");
                        this.clearActiveTreeLogs();
                        return;
                    }
                }
            }
            if (this.getActiveTreeTarget() == null) {
                if (!ForagingMacroFeature.INSTANCE.isReadyCached()) {
                    this.refreshCandidateTrees();
                }
            } else {
                this.tickStrategy();
            }
        }
    }

    public final void refreshCandidateTrees() {
        ForagingMacroFeature.INSTANCE.updateStateAux();
        List list = this.findCandidateClusters();
        if (list.isEmpty()) {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                this.travelToNearestUnloadedTree();
            }
        } else {
            Vec3 vec = MinecraftAccessor.getPlayer().position();
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item = it.next();
                if (!it.hasNext()) {
                    obj = item;
                } else {
                    ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree) item;
                    double value;
                    if (mappedTree.getGroundPositions().isEmpty()) {
                        value = vec.distanceToSqr(this.computeClusterCenter(mappedTree));
                    } else {
                        Iterator it2 = mappedTree.getGroundPositions().iterator();
                        if (!it2.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        BlockPos pos = (BlockPos) it2.next();
                        double distSq = vec.distanceToSqr(WorldUtils.centerOf(pos));
                        while (it2.hasNext()) {
                            BlockPos pos2 = (BlockPos) it2.next();
                            double distSq2 = vec.distanceToSqr(WorldUtils.centerOf(pos2));
                            distSq = Math.min(distSq, distSq2);
                        }
                        value = distSq;
                    }
                    double value2 = value;
                    do {
                        Object item2 = it.next();
                        ForagingTreeScanner.MappedTree mappedTree2 = (ForagingTreeScanner.MappedTree) item2;
                        double value3;
                        if (mappedTree2.getGroundPositions().isEmpty()) {
                            value3 = vec.distanceToSqr(this.computeClusterCenter(mappedTree2));
                        } else {
                            Iterator it3 = mappedTree2.getGroundPositions().iterator();
                            if (!it3.hasNext()) {
                                throw new NoSuchElementException();
                            }
                            BlockPos pos3 = (BlockPos) it3.next();
                            double distSq3 = vec.distanceToSqr(WorldUtils.centerOf(pos3));
                            while (it3.hasNext()) {
                                BlockPos pos4 = (BlockPos) it3.next();
                                double distSq4 = vec.distanceToSqr(WorldUtils.centerOf(pos4));
                                distSq3 = Math.min(distSq3, distSq4);
                            }
                            value3 = distSq3;
                        }
                        double value4 = value3;
                        if (Double.compare(value2, value4) > 0) {
                            item = item2;
                            value2 = value4;
                        }
                    } while (it.hasNext());
                    obj = item;
                }
            }
            obj = obj;
            if ((ForagingTreeScanner.MappedTree) obj != null) {
                ForagingTreeScanner.MappedTree mappedTree3 = (ForagingTreeScanner.MappedTree) obj;
                if (this.hasValidStandSpot(mappedTree3)) {
                    ForagingMacroFeature.INSTANCE.applyLabel("Tree " + mappedTree3.getBlockName() + " is claimed by another player, skipping");
                    this.skipCurrentTree("another player is chopping it");
                    ForagingMacroFeature.INSTANCE.applyIterablePrimary(mappedTree3.getBlocks());
                } else if (this.isClusterReachable(mappedTree3)) {
                    ForagingMacroFeature.INSTANCE.applyLabel("Tree " + mappedTree3.getBlockName() + " has a honey block near its center, skipping");
                    ForagingMacroFeature.INSTANCE.applyIterablePrimary(mappedTree3.getBlocks());
                } else {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    ForagingTreeCluster foragingTreeCluster = this.selectTreeFromCluster(mappedTree3);
                    this.ensureWalkStarted();
                    this.onTreeFinished(foragingTreeCluster);
                }
            }
        }
    }

    private void travelToNearestUnloadedTree() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        Iterable iterable = ForagingTreeScanner.INSTANCE.resolveItems(ForagingMacroFeature.INSTANCE.getForagingBlock());
        Collection list = new ArrayList();
        for (Object item : iterable) {
            boolean matched;
            label139: {
                ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree) item;
                if (!mappedTree.getGroundPositions().isEmpty() && mappedTree.getBlocks().size() <= this.getMaxSearchRadius() && this.isClusterWithinBound(mappedTree)) {
                    Iterable blocks = mappedTree.getBlocks();
                    if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                        matched = false;
                    } else {
                        label158: {
                            for (Object item2 : blocks) {
                                BlockPos pos = (BlockPos) item2;
                                if (!MinecraftAccessor.getLevel().getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                                    matched = true;
                                    break label158;
                                }
                            }
                            matched = false;
                        }
                    }
                    if (matched) {
                        blocks = mappedTree.getBlocks();
                        if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                            matched = false;
                        } else {
                            label159: {
                                for (Object item3 : blocks) {
                                    BlockPos pos2 = (BlockPos) item3;
                                    if (ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos2) == null) {
                                        matched = true;
                                        break label159;
                                    }
                                }
                                matched = false;
                            }
                        }
                        if (matched) {
                            matched = true;
                            break label139;
                        }
                    }
                }
                matched = false;
            }
            if (matched) {
                list.add(item);
            }
        }
        iterable = (List) list;
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item4 = it.next();
            if (!it.hasNext()) {
                obj = item4;
            } else {
                ForagingTreeScanner.MappedTree mappedTree2 = (ForagingTreeScanner.MappedTree) item4;
                double value = this.computeDistanceToCluster(mappedTree2, vec);
                do {
                    Object item5 = it.next();
                    ForagingTreeScanner.MappedTree mappedTree3 = (ForagingTreeScanner.MappedTree) item5;
                    double value2 = this.computeDistanceToCluster(mappedTree3, vec);
                    if (Double.compare(value, value2) > 0) {
                        item4 = item5;
                        value = value2;
                    }
                } while (it.hasNext());
                obj = item4;
            }
        }
        ForagingTreeScanner.MappedTree mappedTree4 = (ForagingTreeScanner.MappedTree) obj;
        if (mappedTree4 == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("No valid trees in world");
        } else {
            Iterable groundPositions = mappedTree4.getGroundPositions();
            Iterator it2 = groundPositions.iterator();
            if (!it2.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Object item6 = it2.next();
                if (!it2.hasNext()) {
                    obj = item6;
                } else {
                    BlockPos pos3 = (BlockPos) item6;
                    double distSq = vec.distanceToSqr(WorldUtils.centerOf(pos3));
                    do {
                        Object item7 = it2.next();
                        BlockPos pos4 = (BlockPos) item7;
                        double distSq2 = vec.distanceToSqr(WorldUtils.centerOf(pos4));
                        if (Double.compare(distSq, distSq2) > 0) {
                            item6 = item7;
                            distSq = distSq2;
                        }
                    } while (it2.hasNext());
                    obj = item6;
                }
                BlockPos pos5 = (BlockPos) obj;
                ForagingMacroFeature.INSTANCE.applyLabel("No valid tree loaded, travelling toward the unloaded " + mappedTree4.getBlockName() + " tree at " + pos5);
                PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos5), ForagingMacroFeature.INSTANCE.getTravelConfig(), new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> AbstractTreeChopper.onUnloadedTreePathFailed(mappedTree4, pos5, (java.lang.String) str))), null, 8, null);
            }
        }
    }

    public int getMaxSearchRadius() {
        return this.maxTreeBlockCount;
    }

    public List findCandidateClusters() {
        List list = ForagingTreeScanner.INSTANCE.resolveItems(ForagingMacroFeature.INSTANCE.getForagingBlock());
        if (list.isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("No trees found for " + ForagingMacroFeature.INSTANCE.getForagingBlock().getText());
            return CollectionsKt.emptyList();
        } else {
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                boolean flag;
                ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree) item;
                label77: if (!mappedTree.getBlocks().isEmpty() && mappedTree.getBlocks().size() <= this.getMaxSearchRadius() && this.isClusterWithinBound(mappedTree)) {
                    Iterable blocks = mappedTree.getBlocks();
                    Collection list3 = new ArrayList();
                    for (Object item2 : blocks) {
                        BlockPos pos = (BlockPos) item2;
                        if (ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos))) {
                            list3.add(item2);
                        }
                    }
                    List list4 = (List) list3;
                    int count = list4.size();
                    if (count >= (int) ((double) mappedTree.getBlocks().size() * 0.85)) {
                        Iterable iterable2 = list4;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            flag = false;
                        } else {
                            label90: {
                                for (Object item3 : iterable2) {
                                    BlockPos pos2 = (BlockPos) item3;
                                    if (ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos2) == null) {
                                        flag = true;
                                        break label90;
                                    }
                                }
                                flag = false;
                            }
                        }
                        if (flag) {
                            flag = true;
                            break label77;
                        }
                    }
                    flag = false;
                } else {
                    flag = false;
                }
                if (flag) {
                    list2.add(item);
                }
            }
            return (List) list2;
        }
    }

    public final boolean isClusterWithinBound(ForagingTreeScanner.MappedTree mappedTree) {
        WorldCachingHudFeature.ChunkBounds chunkBounds = (WorldCachingHudFeature.ChunkBounds) WorldCachingHudFeature.INSTANCE.getENTRIES_BY_KEY().get(this.getCurrentTreeState());
        if (chunkBounds == null) {
            return true;
        } else {
            WorldCachingHudFeature.ChunkBounds chunkBounds2 = chunkBounds;
            return chunkBounds2.canBlockPos(BlockPos.containing(this.computeClusterCenter(mappedTree)));
        }
    }

    public final VeinContestTracker.VeinClaim findBestStandSpot(ForagingTreeScanner.MappedTree mappedTree) {
        if (!MinecraftAccessor.getPlayer().isInWater() && !mappedTree.getBlocks().isEmpty()) {
            Iterable blocks = mappedTree.getBlocks();
            int idx;
            if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                idx = 0;
            } else {
                int index = 0;
                for (Object item : blocks) {
                    BlockPos pos = (BlockPos) item;
                    if (ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos))) {
                        if (++index < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                idx = index;
            }
            return idx * 10 <= mappedTree.getBlocks().size() ? null : VeinContestTracker.findEarliestClaimOnBlocksDefault(VeinContestTracker.INSTANCE, mappedTree.getBlocks(), null, 2, null);
        } else {
            return null;
        }
    }

    public final boolean hasValidStandSpot(ForagingTreeScanner.MappedTree mappedTree) {
        return this.findBestStandSpot(mappedTree) != null;
    }

    public final boolean isClusterReachable(ForagingTreeScanner.MappedTree mappedTree) {
        if (mappedTree.getBlocks().isEmpty()) {
            return false;
        } else {
            BlockPos pos = BlockPos.containing(this.computeClusterCenter(mappedTree));
            for (BlockPos pos2 : BlockPos.betweenClosed(pos.offset(-4, -4, -4), pos.offset(4, 4, 4))) {
                if (pos2.distSqr(pos) <= 16.0 && (Objects.equals(WorldUtils.getBlockStateOrCached(pos2).getBlock(), Blocks.HONEY_BLOCK) || Objects.equals(WorldUtils.getBlockStateOrCached(pos2).getBlock(), Blocks.HONEYCOMB_BLOCK))) {
                    return true;
                }
            }
            return false;
        }
    }

    public final ForagingTreeCluster selectTreeFromCluster(ForagingTreeScanner.MappedTree activeTreeNode2) {
        this.activeTreeNode = activeTreeNode2;
        Iterable blocks = activeTreeNode2.getBlocks();
        Collection list = new ArrayList();
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos))) {
                list.add(item);
            }
        }
        Set set = CollectionsKt.toMutableSet((List) list);
        ForagingTreeCluster foragingTreeCluster = new ForagingTreeCluster(null, set);
        this.setActiveTree(foragingTreeCluster);
        this.chopTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestampPrimary());
        this.chopTimeoutTimer.reset();
        this.approachTimeoutTimer.setBaseDuration(ForagingMacroFeature.INSTANCE.getTimestamp());
        this.approachTimeoutTimer.reset();
        return foragingTreeCluster;
    }

    public boolean hasAlternativeTree() {
        return false;
    }

    public final BlockPos findNextLogTarget() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            BlockPos fallbackPos = player != null ? player.blockPosition() : BlockPos.ZERO;
            ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + fallbackPos + " via player_fallback (no tree)");
            return fallbackPos;
        }

        List blocks = this.activeTreeNode != null ? this.activeTreeNode.getBlocks() : CollectionsKt.toList(activeTreeTarget.getItemSet());
        Vec3 searchOrigin = blocks.isEmpty() ? MinecraftAccessor.getPlayer().position() : BlockCentroidUtil.resolveVecForCollection(blocks);
        AABB searchBounds = new AABB(
            searchOrigin.x - 16.0,
            searchOrigin.y - 16.0,
            searchOrigin.z - 16.0,
            searchOrigin.x + 16.0,
            searchOrigin.y + 16.0,
            searchOrigin.z + 16.0
        );
        Sequence standSequence = MobHeadTextureUtil.resolveSequenceForBounds(searchBounds);
        standSequence = SequencesKt.filter(standSequence, AbstractTreeChopper.ArmorStandTypeFilter.INSTANCE);
        standSequence = SequencesKt.filter(standSequence, new AbstractTreeChopper.ArmorStandRangeFilter(searchOrigin, 15.0));
        standSequence = SequencesKt.filter(standSequence, ((Function1) entity -> AbstractTreeChopper.isInvisibleArmorStand((ArmorStand) entity)));
        standSequence = SequencesKt.filter(standSequence, ((Function1) entity -> AbstractTreeChopper.matchesSelectedTreeTypeLabel((ArmorStand) entity)));

        ArmorStand bestStand = null;
        double bestStandDistSq = Double.MAX_VALUE;
        Iterator standIt = standSequence.iterator();
        while (standIt.hasNext()) {
            ArmorStand candidateStand = (ArmorStand) standIt.next();
            double distSq = candidateStand.position().distanceToSqr(searchOrigin);
            if (bestStand == null || Double.compare(bestStandDistSq, distSq) > 0) {
                bestStand = candidateStand;
                bestStandDistSq = distSq;
            }
        }

        if (bestStand != null) {
            int baseX = BlockPos.containing(bestStand.getX(), bestStand.getY(), bestStand.getZ()).getX();
            int baseZ = BlockPos.containing(bestStand.getX(), bestStand.getY(), bestStand.getZ()).getZ();
            int minY;
            if (blocks.isEmpty()) {
                minY = BlockPos.containing(bestStand.getX(), bestStand.getY(), bestStand.getZ()).getY();
            } else {
                Iterator blockIt = blocks.iterator();
                minY = ((BlockPos) blockIt.next()).getY();
                while (blockIt.hasNext()) {
                    int y = ((BlockPos) blockIt.next()).getY();
                    if (y < minY) {
                        minY = y;
                    }
                }
            }

            BlockPos bestPos = null;
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    BlockPos columnPos = null;
                    for (int y = minY + 4; y >= minY - 6; y--) {
                        BlockPos candidate = new BlockPos(baseX + dx, y, baseZ + dz);
                        if (PlayerSpatialUtil.isStandableBlock(candidate)) {
                            columnPos = candidate;
                            break;
                        }
                    }
                    if (columnPos != null && (bestPos == null || columnPos.getY() > bestPos.getY())) {
                        bestPos = columnPos;
                    }
                }
            }
            if (bestPos == null) {
                bestPos = new BlockPos(baseX, minY - 1, baseZ);
            }
            ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + bestPos + " via armor_stand");
            return bestPos;
        }

        if (blocks.isEmpty()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            BlockPos fallbackPos = player != null ? player.blockPosition() : BlockPos.ZERO;
            ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + fallbackPos + " via player_fallback (empty tree)");
            return fallbackPos;
        }

        Iterator minIt = blocks.iterator();
        int minY = ((BlockPos) minIt.next()).getY();
        while (minIt.hasNext()) {
            int y = ((BlockPos) minIt.next()).getY();
            if (y < minY) {
                minY = y;
            }
        }

        List<BlockPos> trunkLogs = new ArrayList<>();
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            int y = pos.getY();
            if (minY + 4 <= y && y <= minY + 6) {
                trunkLogs.add(pos);
            }
        }

        List sampleLogs = trunkLogs.isEmpty() ? blocks : trunkLogs;
        List<Integer> xCoords = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sampleLogs, 10));
        for (Object item : sampleLogs) {
            xCoords.add(((BlockPos) item).getX());
        }
        int avgX = (int) CollectionsKt.averageOfInt(xCoords);

        List<Integer> zCoords = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sampleLogs, 10));
        for (Object item : sampleLogs) {
            zCoords.add(((BlockPos) item).getZ());
        }
        int avgZ = (int) CollectionsKt.averageOfInt(zCoords);

        BlockPos centerPos = null;
        for (int y = minY + 4; y >= minY - 6; y--) {
            BlockPos candidate = new BlockPos(avgX, y, avgZ);
            if (PlayerSpatialUtil.isStandableBlock(candidate)) {
                centerPos = candidate;
                break;
            }
        }
        if (centerPos == null) {
            centerPos = new BlockPos(avgX, minY - 1, avgZ);
        }
        ForagingMacroFeature.INSTANCE.applyLabel("Galatea center: " + centerPos + " via trunk_average");
        return centerPos;
    }

    public final Vec3 computeClusterCenter(ForagingTreeScanner.MappedTree mappedTree) {
        Iterable blocks = mappedTree.getBlocks();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(blocks, 10));
        for (Object item : blocks) {
            BlockPos pos = (BlockPos) item;
            list.add(pos.getX());
        }
        double value = CollectionsKt.averageOfInt((List) list) + 0.5;
        blocks = mappedTree.getBlocks();
        double value2 = value;
        Iterator it = blocks.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            BlockPos pos2 = (BlockPos) it.next();
            int y = pos2.getY();
            while (it.hasNext()) {
                BlockPos pos3 = (BlockPos) it.next();
                int y2 = pos3.getY();
                if (y > y2) {
                    y = y2;
                }
            }
            double value3 = (double) y;
            blocks = mappedTree.getBlocks();
            double value4 = value3;
            list = new ArrayList(CollectionsKt.collectionSizeOrDefault(blocks, 10));
            for (Object item2 : blocks) {
                BlockPos pos4 = (BlockPos) item2;
                list.add(pos4.getZ());
            }
            List list2 = (List) list;
            double value5 = CollectionsKt.averageOfInt(list2) + 0.5;
            return new Vec3(value2, value4, value5);
        }
    }

    public final double computeDistanceToCluster(ForagingTreeScanner.MappedTree mappedTree, Vec3 vec) {
        double value;
        if (!mappedTree.getGroundPositions().isEmpty()) {
            Iterator it = mappedTree.getGroundPositions().iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            }
            BlockPos pos = (BlockPos) it.next();
            double distance = vec.distanceTo(WorldUtils.centerOf(pos));
            while (it.hasNext()) {
                BlockPos pos2 = (BlockPos) it.next();
                double distance2 = vec.distanceTo(WorldUtils.centerOf(pos2));
                distance = Math.min(distance, distance2);
            }
            value = distance;
        } else {
            value = vec.distanceTo(this.computeClusterCenter(mappedTree));
        }
        return value;
    }

    public final List getActiveTreeLogs() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            Set itemSet = activeTreeTarget.getItemSet();
            if (itemSet != null) {
                Set set = itemSet;
                List list = this.activeTreeNode != null ? this.activeTreeNode.getGroundPositions() : null;
                if (list == null) {
                    list = CollectionsKt.emptyList();
                }
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos = (BlockPos) item;
                    if (!set.contains(pos) && PlayerSpatialUtil.isStandableBlock(pos)) {
                        list2.add(item);
                    }
                }
                return (List) list2;
            }
        }
        return CollectionsKt.emptyList();
    }

    public final void clearActiveTreeLogs() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            InputController.INSTANCE.releaseAllInputs();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.INSTANCE.stopTask();
            ForagingMacroFeature.INSTANCE.applyIterablePrimary(foragingTreeCluster.getItemSet());
            this.setActiveTree(null);
            this.activeTreeNode = null;
            this.onStrategyStart();
        }
    }

    public final boolean isBlockedByPlayer() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult instanceof EntityHitResult) {
            Entity entity = (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity();
            if (entity != null) {
                Entity entity2 = entity;
                if (BlockMiningController.INSTANCE.isRunning() && !RotationController.INSTANCE.isRunning()) {
                    ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
                    if (activeTreeTarget != null) {
                        BlockPos blockPos = activeTreeTarget.getBlockPos();
                        if (blockPos != null) {
                            BlockPos pos = blockPos;
                            double value = this.blockBreakerConfig != null ? this.blockBreakerConfig.getReach() : 4.2;
                            Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, value, null, false, false, false, false, false, false, false, null, 2044, null);
                            if (rotation != null && !(RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation, value, value, null, false, false, null, 240, null) instanceof EntityHitResult)) {
                                if (entity2 instanceof LivingEntity && HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, (LivingEntity) entity2, null, 1, null)) {
                                    RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos, value), new AimSettings(this.blockBreakerConfig.getRotationDurationModifier()), false, 4, null);
                                    return true;
                                }
                                return false;
                            }
                            ForagingMacroFeature.INSTANCE.applyLabel(entity2.getName().getString() + " blocks mining target " + pos + ", trying another");
                            if (this.blockBreakerConfig != null) {
                                Runnable failCallback = this.blockBreakerConfig.getFailCallback();
                                if (failCallback != null) {
                                    failCallback.run();
                                }
                            }
                            return true;
                        }
                    }
                    return false;
                }
                return false;
            }
        }
        return false;
    }

    public final void skipCurrentTree(String str) {
        NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Skipping this tree because " + str + ".");
    }

    public void ensureWalkStarted() {
        if (this.blockBreakerConfig == null) {
            this.blockBreakerConfig = ForagingMacroFeature.INSTANCE.computeConsumerCallback(((Runnable) () -> AbstractTreeChopper.onTreeBlockBroken(this)), ((Runnable) () -> AbstractTreeChopper.onTreeBlockBreakFailed(this)));
        }
    }

    public final List getTargetClusterLogs() {
        if (this.activeTreeNode == null) {
            return CollectionsKt.emptyList();
        } else {
            ForagingTreeScanner.MappedTree activeTreeNode2 = this.activeTreeNode;
            Iterable blocks = activeTreeNode2.getBlocks();
            Collection list = new ArrayList();
            for (Object item : blocks) {
                BlockPos pos = (BlockPos) item;
                if (ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos)) && ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos) == null && ForagingMacroFeature.INSTANCE.getCachePrimary().getIfPresent(pos) == null && ForagingMacroFeature.INSTANCE.getCacheSecondary().getIfPresent(pos) == null) {
                    list.add(item);
                }
            }
            return (List) list;
        }
    }

    public final void releaseAttackKeys() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        List targetClusterLogs = this.getTargetClusterLogs();
        if (targetClusterLogs.isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("AXE_THROW -> tree complete, no remaining blocks");
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            this.clearActiveTreeLogs();
        } else if (!this.matchesTreeArea("AXE_THROW")) {
            Iterable iterable = targetClusterLogs;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Object obj = it.next();
                Object item;
                if (!it.hasNext()) {
                    item = obj;
                } else {
                    BlockPos pos = (BlockPos) obj;
                    double distSq = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos));
                    do {
                        Object item2 = it.next();
                        BlockPos pos2 = (BlockPos) item2;
                        double distSq2 = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos2));
                        if (Double.compare(distSq, distSq2) > 0) {
                            obj = item2;
                            distSq = distSq2;
                        }
                    } while (it.hasNext());
                    item = obj;
                }
                BlockPos pos3 = (BlockPos) item;
                ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
                if (activeTreeTarget != null) {
                    this.markLogBroken(activeTreeTarget, pos3, ForagingMacroFeature.INSTANCE.getForagingBlock());
                    ForagingAxeManager.Mode mode = ForagingAxeManager.invokeWithDefaultsAlt(ForagingAxeManager.INSTANCE, pos3, this.axeThrowCooldownTimer, this.axeThrowAttemptCache, 2, false, 16, null);
                    if (mode == ForagingAxeManager.Mode.MAX_ATTEMPTS) {
                        ForagingMacroFeature.INSTANCE.applyLabel("AXE_THROW: too many attempts on " + pos3 + ", skipping block");
                        ForagingMacroFeature.INSTANCE.getCache().put(pos3, Unit.INSTANCE);
                        item = this.getActiveTreeTarget();
                        if (item != null) {
                            ((ForagingTreeCluster)(item)).setBlockPos(null);
                        }
                    }
                }
            }
        }
    }

    public final void markLogBroken(ForagingTreeCluster foragingTreeCluster, BlockPos pos, ForagingBlock foragingBlock) {
        foragingTreeCluster.setBlockPos(pos);
        foragingTreeCluster.getPrimaryItemSet().clear();
        foragingTreeCluster.getPrimaryItemSet().addAll(TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, foragingBlock, true, false, null, 24, null));
    }

    public final BlockPos resolveStandPosition(BlockPos pos) {
        BlockPos blockPos = ForagingMacroFeature.INSTANCE.getBlockPos();
        if (blockPos != null) {
            ForagingMacroFeature.INSTANCE.applyLabel("Fig center: " + blockPos + " via foraging_route");
            return blockPos;
        } else if (PlayerSpatialUtil.isStandableBlock(pos) && PathGeometryHelper.INSTANCE.findAdjacentDropOffs(pos).isEmpty()) {
            return pos;
        } else {
            for (int i = 1; i < 4; i++) {
                BlockPos pos2 = null;
                double MAX_VALUE = Double.MAX_VALUE;
                int idx = -i;
                for (; idx <= i; idx++) {
                        int index = -i;
                        for (; index <= i; index++) {
                                if (Math.abs(idx) == i || Math.abs(index) == i) {
                                    for (int j = -1; j < 2; j++) {
                                        BlockPos pos3 = new BlockPos(pos.getX() + idx, pos.getY() + j, pos.getZ() + index);
                                        if (PlayerSpatialUtil.isStandableBlock(pos3) && PathGeometryHelper.INSTANCE.findAdjacentDropOffs(pos3).isEmpty()) {
                                            double distSq = WorldUtils.centerOf(pos3).distanceToSqr(WorldUtils.centerOf(pos));
                                            if (distSq < MAX_VALUE) {
                                                MAX_VALUE = distSq;
                                                pos2 = pos3;
                                            }
                                        }
                                    }
                                }
                                                        }
                                        }
                if (pos2 != null) {
                    return pos2;
                }
            }
            return null;
        }
    }

    public final boolean hasVerticalClearance(BlockPos pos, int idx) {
        int index = 1;
        for (; index <= idx; index++) {
                BlockPos pos2 = pos.below(index);
                if (!WorldUtils.getBlockStateOrCached(pos2).isAir()) {
                    return false;
                }
                        }
        return true;
    }

    public final boolean matchesTreeArea(String str) {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            Set itemSet = activeTreeTarget.getItemSet();
            if (itemSet != null) {
                Iterator it = itemSet.iterator();
                if (!it.hasNext()) {
                    throw new NoSuchElementException();
                }
                BlockPos pos = (BlockPos) it.next();
                int idx = 0;
                int y = pos.getY();
                while (it.hasNext()) {
                    BlockPos pos2 = (BlockPos) it.next();
                    idx = pos2.getY();
                    if (y > idx) {
                        y = idx;
                    }
                }
                if (MinecraftAccessor.getPlayer().blockPosition().getY() > y - 5) {
                    return false;
                }
                ForagingMacroFeature.INSTANCE.applyLabel(str + " -> abandon, player fell below tree (playerY=" + MinecraftAccessor.getPlayer().blockPosition().getY() + ", treeMinY=" + y + ")");
                this.skipCurrentTree("you fell too far below it");
                this.clearActiveTreeLogs();
                return true;
            }
        }
        return false;
    }

    @Override
    public void resetTreeState() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            foragingTreeCluster.setBlockPos(null);
        }
    }

    @Override
    public void tickTreeChopping() {
        Object obj = null;
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            Collection collection;
            label22: {
                ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                obj = ForagingMacroFeature.INSTANCE;
                if (this.activeTreeNode != null) {
                    List blocks = this.activeTreeNode.getBlocks();
                    if (blocks != null) {
                        collection = blocks;
                        break label22;
                    }
                }
                collection = foragingTreeCluster.getItemSet();
            }
            ((ForagingMacroFeature)(obj)).applyIterablePrimary(collection);
            InputController.INSTANCE.releaseAllInputs();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.INSTANCE.stopTask();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            this.setActiveTree(null);
            this.activeTreeNode = null;
            this.onStrategyStart();
        }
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
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockPos blockPos = foragingTreeCluster.getBlockPos();
            if (blockPos != null) {
                BlockPos pos = blockPos;
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), ColorUtil.withAlpha(Color.BLUE, 100), ColorUtil.withAlpha(Color.BLUE, 160), 0.0, false, false, 56, null);
            }
            Iterable itemSet = foragingTreeCluster.getItemSet();
            for (Object item : itemSet) {
                BlockPos pos2 = (BlockPos) item;
                Color color = WorldUtils.getBlockStateOrCached(pos2).isAir() ? ColorUtil.withAlpha(Color.ORANGE, 20) : ColorUtil.withAlpha(Color.ORANGE, 80);
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2), color, ColorUtil.withAlpha(color, color.getAlpha() + 40), 0.0, false, false, 56, null);
            }
        }
    }

    public static final Unit onUnloadedTreePathFailed(ForagingTreeScanner.MappedTree mappedTree, BlockPos pos, String str) {
        ForagingMacroFeature.INSTANCE.applyIterablePrimary(mappedTree.getBlocks());
        ForagingMacroFeature.INSTANCE.applyLabel("Failed to reach the unloaded tree at " + pos + ": " + str);
        return Unit.INSTANCE;
    }

    private static final boolean isInvisibleArmorStand(ArmorStand armorStand) {
        return armorStand.isInvisible();
    }

    private static final boolean matchesSelectedTreeTypeLabel(ArmorStand armorStand) {
        return StringsKt.contains(armorStand.getDisplayName().getString(), ForagingMacroFeature.INSTANCE.getForagingBlock().getText(), true);
    }

    public static final void onTreeBlockBroken(AbstractTreeChopper abstractTreeChopper) {
        ForagingTreeCluster activeTreeTarget = abstractTreeChopper.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            ForagingMacroFeature.INSTANCE.applyCollection(foragingTreeCluster.getPrimaryItemSet());
            abstractTreeChopper.onStrategyStop();
        }
    }

    public static final void onTreeBlockBreakFailed(AbstractTreeChopper abstractTreeChopper) {
        ForagingTreeCluster activeTreeTarget = abstractTreeChopper.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockPos blockPos = foragingTreeCluster.getBlockPos();
            if (blockPos != null) {
                BlockPos pos = blockPos;
                ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
            }
            abstractTreeChopper.onStrategyStop();
            foragingTreeCluster.setPrimaryBlockPos(null);
        }
    }

    static {
        COMPOSE_STABILITY = 8;
    }



public static final class ArmorStandTypeFilter implements Function1 {

        public static final AbstractTreeChopper.ArmorStandTypeFilter INSTANCE = new AbstractTreeChopper.ArmorStandTypeFilter();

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

        public ArmorStandRangeFilter(Vec3 origin2, double maxDistance2) {
            this.origin = origin2;
            this.maxDistance = maxDistance2;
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
