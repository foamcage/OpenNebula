package zip.nebula.client.feature.foraging;

import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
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
        Comparator extendedEntryComparator = ((java.util.Comparator) (obj, obj2) -> { BlockPos pos = (BlockPos) obj;
            Comparable comparable = !HelixTreeHarvester.accessItemSet(this).contains(pos);
            pos = (BlockPos) obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, !HelixTreeHarvester.accessItemSet(this).contains(pos)); });
        this.entryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            int cmpIdx = (extendedEntryComparator).compare(_cmpA1, _cmpB1);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                BlockPos cmpPos = (BlockPos) _cmpA1;
                Comparable cmpY = cmpPos.getY();
                cmpPos = (BlockPos) _cmpB1;
                Comparable cmpComparable = cmpY;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable, cmpPos.getY());
            }
            return cmpIdx2;
        });
    }

    @Override
    public boolean needsNewTreeTarget() {
        return this.getActiveTreeTarget() == null || this.secondaryEnabled && PathfindingEngine.INSTANCE.hasPathfindingEngine();
    }

    @Override
    public boolean shouldUsePathfinder() {
        return this.secondaryEnabled;
    }

    @Override
    public String getStrategyStatusText() {
        return this.getActiveTreeTarget() == null ? "Finding" : (PathfindingEngine.INSTANCE.hasPathfindingEngine() ? "Walking" : (this.blockPos != null ? "Jumping" : "Breaking"));
    }

    @Override
    public SkyBlockProfileTracker.Stage getCurrentTreeState() {
        return this.nestedState;
    }

    private ForagingBlock resolveForagingBlock() {
        return this.enabled ? ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_BIRCH() : ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE();
    }

    @Override
    public void onTreeFinished(ForagingTreeCluster foragingTreeCluster) {
        ForagingAxeManager.INSTANCE.hasState();
        foragingTreeCluster.setBlockPos(null);
        this.enabled = true;
        this.primaryEnabled = false;
        this.secondaryEnabled = true;
        this.alternateEnabled = false;
        Iterable itemSet2 = foragingTreeCluster.getItemSet();
        Collection set = new LinkedHashSet();
        for (Object item : itemSet2) {
            BlockPos pos = (BlockPos) item;
            if (ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_BIRCH().matchesState(WorldUtils.getLoadedBlockState(pos))) {
                set.add(item);
            }
        }
        this.itemSet = (Set) set;
        itemSet2 = foragingTreeCluster.getItemSet();
        set = new LinkedHashSet();
        for (Object item2 : itemSet2) {
            BlockPos pos2 = (BlockPos) item2;
            if (ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE().matchesState(WorldUtils.getLoadedBlockState(pos2))) {
                set.add(item2);
            }
        }
        this.primaryItemSet = (Set) set;
        this.secondaryItemSet.clear();
        this.alternateItemSet.clear();
        this.fallbackItemSet.clear();
        this.extendedItemSet.clear();
        ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix tree " + (targetCluster != null ? targetCluster.getBlockName() : null) + " found, blocks=" + foragingTreeCluster.getItemSet().size());
    }

    @Override
    public int getMaxSearchRadius() {
        return ForagingMacroFeature.INSTANCE.getCount();
    }

    @Override
    public List findCandidateClusters() {
        Iterable iterable = super.findCandidateClusters();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree) item;
            if (!mappedTree.getGroundPositions().isEmpty()) {
                list.add(item);
            }
        }
        return (List) list;
    }

    @Override
    public void tickStrategy() {
        boolean flag = false;
        label325: {
            if (BlockMiningController.INSTANCE.isRunning()) {
                Vec3 vec = MinecraftAccessor.getPlayer().position();
                double value = 0.5;
                AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                if (SequencesKt.any(SequencesKt.filter(SequencesKt.filter(sequence, HelixTreeHarvester.Holder.INSTANCE), new HelixTreeHarvester.PositionEntry(vec, value)))) {
                    break label325;
                }
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) instanceof Creaking) {
                    break label325;
                }
            }
            if (this.isBlockedByPlayer()) {
                return;
            }
            if (!this.secondaryEnabled && this.matchesTreeArea("HELIX")) {
                return;
            }
            if (!this.secondaryEnabled) {
                Iterable iterable = SetsKt.plus(this.itemSet, this.primaryItemSet);
                boolean matched;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched = true;
                } else {
                    Iterator it = iterable.iterator();
                    matched = true;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        BlockPos pos = (BlockPos) obj;
                        if (this.resolveForagingBlock(pos).matchesState(WorldUtils.getLoadedBlockState(pos)) && ForagingMacroFeature.INSTANCE.getCacheSecondary().getIfPresent(pos) == null) {
                            matched = false;
                            break;
                        }
                    }
                }
                if (matched) {
                    ForagingMacroFeature.INSTANCE.applyLabel("Helix: tree complete, nothing left standing");
                    ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                    this.clearActiveTreeLogs();
                    return;
                }
            }
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine() && this.isState()) {
                MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
            }
            if (EtherwarpExecutorTask.INSTANCE.isRunning()) {
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                return;
            }
            if (this.blockPos != null) {
                this.processTarget();
                return;
            }
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && this.resolveItems().isEmpty()) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                this.processHelix();
                return;
            }
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                if (this.primaryEnabled) {
                    this.processTargetSecondary();
                    return;
                }
                ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
                if (activeTreeTarget == null) {
                    return;
                }
                ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                List list = this.resolveItems();
                if (list.isEmpty()) {
                    this.processHelix();
                    return;
                }
                BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                boolean matched2;
                if (blockPos2 != null) {
                    BlockPos pos2 = blockPos2;
                    matched2 = !list.contains(pos2);
                } else {
                    matched2 = false;
                }
                if (matched2) {
                    this.onStrategyStop();
                }
                if (!this.isItems(list)) {
                    this.processHelix();
                }
                return;
            }
            ForagingTreeCluster activeTreeTarget2 = this.getActiveTreeTarget();
            if (activeTreeTarget2 != null) {
                BlockPos primaryBlockPos2 = activeTreeTarget2.getPrimaryBlockPos();
                if (primaryBlockPos2 != null) {
                    BlockPos pos3 = primaryBlockPos2;
                    BlockPos pos4 = !this.resolveForagingBlock(pos3).matchesState(WorldUtils.getLoadedBlockState(pos3)) ? pos3 : null;
                    if (pos4 != null) {
                        BlockPos pos5 = pos4;
                        activeTreeTarget2 = this.getActiveTreeTarget();
                        if (activeTreeTarget2 != null) {
                            Iterable iterable2 = this.resolveItems();
                            ForagingTreeCluster foragingTreeCluster2 = activeTreeTarget2;
                            Iterator it2 = iterable2.iterator();
                            Object item;
                            if (!it2.hasNext()) {
                                item = null;
                            } else {
                                Object item2 = it2.next();
                                if (!it2.hasNext()) {
                                    item = item2;
                                } else {
                                    Vec3i vec3i = (Vec3i) item2;
                                    double distSq = pos5.distSqr(vec3i);
                                    do {
                                        Object item3 = it2.next();
                                        Vec3i vec3i2 = (Vec3i) item3;
                                        double distSq2 = pos5.distSqr(vec3i2);
                                        if (Double.compare(distSq, distSq2) > 0) {
                                            item2 = item3;
                                            distSq = distSq2;
                                        }
                                    } while (it2.hasNext());
                                    item = item2;
                                }
                            }
                            foragingTreeCluster2.setPrimaryBlockPos((BlockPos) item);
                        }
                        PathfindingEngine.Settings component = MovementPathExecutor.INSTANCE.getComponent();
                        if (component != null) {
                            Vec3 vec2;
                            label231: {
                                ForagingTreeCluster activeTreeTarget3 = this.getActiveTreeTarget();
                                if (activeTreeTarget3 != null) {
                                    BlockPos primaryBlockPos3 = activeTreeTarget3.getPrimaryBlockPos();
                                    if (primaryBlockPos3 != null) {
                                        vec2 = WorldUtils.centerOf(primaryBlockPos3);
                                        if (vec2 != null) {
                                            break label231;
                                        }
                                    }
                                }
                                ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
                                if (targetCluster != null) {
                                    ForagingTreeScanner.MappedTree mappedTree = targetCluster;
                                    PathfindingEngine.Settings settings = component;
                                    vec2 = this.computeClusterCenter(mappedTree);
                                    component = settings;
                                } else {
                                    vec2 = null;
                                }
                            }
                            component.setTargetPosition(vec2);
                        }
                        ForagingTreeCluster activeTreeTarget4 = this.getActiveTreeTarget();
                        ForagingMacroFeature.INSTANCE.applyLabel("Helix: path look target disappeared, updated to " + (activeTreeTarget4 != null ? activeTreeTarget4.getPrimaryBlockPos() : null));
                    }
                }
            }
            activeTreeTarget2 = this.getActiveTreeTarget();
            if ((activeTreeTarget2 != null ? activeTreeTarget2.getPrimaryBlockPos() : null) == null) {
                PathfindingEngine.Settings component2 = MovementPathExecutor.INSTANCE.getComponent();
                if (component2 != null) {
                    ForagingTreeScanner.MappedTree targetCluster2 = this.getTargetCluster();
                    Vec3 vec3;
                    if (targetCluster2 != null) {
                        ForagingTreeScanner.MappedTree mappedTree2 = targetCluster2;
                        PathfindingEngine.Settings settings2 = component2;
                        vec3 = this.computeClusterCenter(mappedTree2);
                        component2 = settings2;
                    } else {
                        vec3 = null;
                    }
                    component2.setTargetPosition(vec3);
                }
            }
            if (!this.primaryEnabled) {
                label218: {
                    HitResult hitResult2 = MinecraftAccessor.getInstance().hitResult;
                    BlockHitResult blockHitResult = hitResult2 instanceof BlockHitResult ? (BlockHitResult) hitResult2 : null;
                    if (hitResult2 instanceof BlockHitResult) {
                        BlockPos blockPos3 = blockHitResult.getBlockPos();
                        if (blockPos3 != null) {
                            BlockPos pos6 = blockPos3;
                            flag = this.matchesBlockPos(pos6);
                            break label218;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
                    return;
                }
            }
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            return;
        }
        ForagingMacroFeature.INSTANCE.applyLabel("Helix: Creaking blocked the player, skipping");
        this.skipCurrentTree("a Creaking is blocking you");
        this.clearActiveTreeLogs();
    }

    private List resolveItems() {
        Iterable itemSet2 = this.itemSet;
        Collection list = new ArrayList();
        for (Object item : itemSet2) {
            BlockPos pos = (BlockPos) item;
            if (this.isBlockPos(pos)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        List list3;
        if (this.enabled) {
            list3 = list2;
        } else {
            Collection collection = list2;
            itemSet2 = this.primaryItemSet;
            Collection collection2 = collection;
            list = new ArrayList();
            for (Object item2 : itemSet2) {
                BlockPos pos2 = (BlockPos) item2;
                if (this.isBlockPos(pos2)) {
                    list.add(item2);
                }
            }
            list3 = CollectionsKt.plus(collection2, (List) list);
        }
        return list3;
    }

    private boolean isBlockPos(BlockPos pos) {
        return this.resolveForagingBlock(pos).matchesState(WorldUtils.getLoadedBlockState(pos)) && ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos);
    }

    private boolean matchesBlockPos(BlockPos pos) {
        return (this.itemSet.contains(pos) || !this.enabled && this.primaryItemSet.contains(pos)) && this.isBlockPos(pos);
    }

    private ForagingBlock resolveForagingBlock(BlockPos pos) {
        return this.itemSet.contains(pos) ? ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_BIRCH() : ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE();
    }

    private List resolveItems(List list) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            if (this.itemSet.contains(pos)) {
                list2.add(item);
            }
        }
        Collection collection = (List) list2;
        Object obj;
        if (collection.isEmpty()) {
            obj = list;
        } else {
            obj = collection;
        }
        return (List) obj;
    }

    private boolean isItems(List list) {
        if (BlockMiningController.INSTANCE.isRunning()) {
            return true;
        } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return true;
        } else {
            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
            double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
            if (!this.enabled && this.alternateEnabled && this.isState()) {
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos = (BlockPos) item;
                    if (!this.fallbackItemSet.contains(pos) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                        list2.add(item);
                    }
                }
                Iterable iterable2 = this.resolveItems((List) list2);
                Comparator logDistanceComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         BlockPos cmpPos = (BlockPos)_cmpA2;
         Comparable cmpComparable = WorldUtils.centerOf(cmpPos).distanceToSqr(MinecraftAccessor.getPlayer().position());
         cmpPos = (BlockPos)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos).distanceToSqr(MinecraftAccessor.getPlayer().position()));
      });
                BlockPos pos2 = (BlockPos) CollectionsKt.maxWithOrNull(iterable2, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            int cmpIdx = (logDistanceComparator).compare(_cmpA3, _cmpB3);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                BlockPos cmpPos2 = (BlockPos) _cmpA3;
                Comparable cmpY = cmpPos2.getY();
                cmpPos2 = (BlockPos) _cmpB3;
                Comparable cmpComparable3 = cmpY;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable3, cmpPos2.getY());
            }
            return cmpIdx2;
        }));
                if (pos2 != null) {
                    this.processBlockPos(pos2);
                    return true;
                } else if (!MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() > 0.05) {
                    return true;
                } else if (this.evaluateHelixApproach(list, null)) {
                    return true;
                } else {
                    iterable = list;
                    list2 = new ArrayList();
                    for (Object item2 : iterable) {
                        BlockPos pos3 = (BlockPos) item2;
                        if (!this.extendedItemSet.contains(pos3) && valueWithDefaults(this, pos3, null, 2, null)) {
                            list2.add(item2);
                        }
                    }
                    Iterable iterable3 = this.resolveItems((List) list2);
                    Comparator standPosDistanceComparator = ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         BlockPos cmpPos3 = (BlockPos)_cmpA4;
         Comparable cmpComparable4 = WorldUtils.centerOf(cmpPos3).distanceToSqr(MinecraftAccessor.getPlayer().position());
         cmpPos3 = (BlockPos)_cmpB4;
         Comparable cmpComparable22 = cmpComparable4;
         return ComparisonsKt.compareValues(cmpComparable22, WorldUtils.centerOf(cmpPos3).distanceToSqr(MinecraftAccessor.getPlayer().position()));
      });
                    pos2 = (BlockPos) CollectionsKt.maxWithOrNull(iterable3, ((java.util.Comparator) (_cmpA5, _cmpB5) -> {
            int cmpIdx3 = (standPosDistanceComparator).compare(_cmpA5, _cmpB5);
            int cmpIdx22;
            if (cmpIdx3 != 0) {
                cmpIdx22 = cmpIdx3;
            } else {
                BlockPos cmpPos4 = (BlockPos) _cmpA5;
                Comparable cmpY2 = cmpPos4.getY();
                cmpPos4 = (BlockPos) _cmpB5;
                Comparable cmpComparable5 = cmpY2;
                cmpIdx22 = ComparisonsKt.compareValues(cmpComparable5, cmpPos4.getY());
            }
            return cmpIdx22;
        }));
                    if (pos2 != null) {
                        this.processBlockPosPrimary(pos2);
                        return true;
                    } else {
                        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
                        return true;
                    }
                }
            } else {
                Iterable iterable4 = list;
                int idx = 0;
                Collection list3 = new ArrayList();
                for (Object item3 : iterable4) {
                    BlockPos pos4 = (BlockPos) item3;
                    if (!this.fallbackItemSet.contains(pos4)) {
                        list3.add(item3);
                    }
                }
                BlockPos pos5 = this.resolveBlockPos((List) list3);
                if (pos5 != null) {
                    this.processBlockPos(pos5);
                    return true;
                } else {
                    Pair pair = this.resolvePair(list);
                    if (this.secondaryEnabled) {
                        if (pair == null) {
                            return false;
                        } else {
                            this.secondaryEnabled = this.enabled;
                            this.processPair(pair);
                            return true;
                        }
                    } else if ((MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().isInWater()) && !(MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() > 0.05)) {
                        Pair pair2;
                        if (!this.enabled) {
                            pair2 = null;
                        } else {
                            label260: {
                                int index;
                                if (pair == null) {
                                    index = 0;
                                } else {
                                    BlockPos pos6 = (BlockPos) pair.component1();
                                    Vec3 vec = WorldUtils.topCenterOf(pos6).add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(MinecraftAccessor.getPlayer()), 0.0);
                                    Iterable iterable5 = list;
                                    if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                                        index = 0;
                                    } else {
                                        int index2 = 0;
                                        for (Object item4 : iterable5) {
                                            BlockPos pos7 = (BlockPos) item4;
                                            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos7, value, vec, false, false, false, false, false, false, false, null, 2040, null) != null) {
                                                if (++index2 < 0) {
                                                    CollectionsKt.throwCountOverflow();
                                                }
                                            }
                                        }
                                        index = index2;
                                    }
                                }
                                idx = index;
                                Pair pair3 = this.selectOptimalHelixTarget(list);
                                if (pair3 != null) {
                                    Pair pair4 = pair3;
                                    Pair pair5 = ((Number) pair4.getSecond()).intValue() > idx ? pair4 : null;
                                    if (pair5 != null) {
                                        Pair pair6 = pair5;
                                        Object second = pair6.getSecond();
                                        Object first = pair6.getFirst();
                                        ForagingMacroFeature.INSTANCE.applyLabel("Helix birch: branch " + first + " reaches " + second + " white, the next ground spot " + idx);
                                        pair2 = pair6;
                                        break label260;
                                    }
                                }
                                pair2 = null;
                            }
                        }
                        Pair pair7 = pair2;
                        Integer intVal = pair7 != null ? 25 : (pair != null ? this.resolveCount((BlockPos) pair.getFirst()) : null);
                        if (intVal != null && this.evaluateHelixApproach(list, intVal)) {
                            return true;
                        } else if (pair7 != null) {
                            this.processPairPrimary(pair7);
                            return true;
                        } else if (pair != null) {
                            this.processPair(pair);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return true;
                    }
                }
            }
        }
    }

    private int resolveCount(BlockPos pos) {
        return (int) (MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(pos)) / 0.25) + 5;
    }

    private void processPair(Pair pair) {
        this.onStrategyStop();
        RotationController.INSTANCE.stopIfRunning();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
        this.secondaryItemSet.add(pair.getFirst());
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            activeTreeTarget.setPrimaryBlockPos((BlockPos) pair.getSecond());
        }
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos((BlockPos) pair.getFirst());
        MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
        WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, this.primaryEnabled ? 60.0 : 12.0, false, 95, null));
        long val = DurationKt.toDuration(4, DurationUnit.SECONDS);
        Vec3 vec = WorldUtils.centerOf((BlockPos) pair.getSecond());
        Runnable task = () -> HelixTreeHarvester.processHelixTreeHarvester(this);
        PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, spatialTarget, travelConfig, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> HelixTreeHarvester.resolveHelixTreeHarvester(this, pair, (java.lang.String) str)), 0.8, vec, false, val, walkSettings), null, 8, null);
    }

    private BlockPos resolveBlockPos(List list) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            Rotation.Companion COMPANION2 = Rotation.COMPANION;
            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
            if (Rotation.Companion.applyWithDefaults(COMPANION2, pos, activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                list2.add(item);
            }
        }
        List list3 = this.resolveItems((List) list2);
        Iterator it = list3.iterator();
        Comparable comparable;
        if (!it.hasNext()) {
            comparable = null;
        } else {
            BlockPos pos2 = (BlockPos) it.next();
            Comparable y = pos2.getY();
            while (it.hasNext()) {
                BlockPos pos3 = (BlockPos) it.next();
                Comparable y2 = pos3.getY();
                if (y.compareTo(y2) > 0) {
                    y = y2;
                }
            }
            comparable = y;
        }
        Integer intVal = (Integer) comparable;
        if ((Integer) comparable == null) {
            return null;
        } else {
            int idx = intVal;
            Iterable iterable2 = list3;
            Iterator it2 = iterable2.iterator();
            if (!it2.hasNext()) {
                comparable = null;
            } else {
                Object obj = it2.next();
                if (!it2.hasNext()) {
                    comparable = (Comparable) obj;
                } else {
                    BlockPos pos4 = (BlockPos) obj;
                    Comparable comparable2 = (float) (pos4.getY() - idx) * 30.0F + Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos4), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                    do {
                        Object item2 = it2.next();
                        BlockPos pos5 = (BlockPos) item2;
                        Comparable comparable3 = (float) (pos5.getY() - idx) * 30.0F + Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos5), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                        if (comparable2.compareTo(comparable3) > 0) {
                            obj = item2;
                            comparable2 = comparable3;
                        }
                    } while (it2.hasNext());
                    comparable = (Comparable) obj;
                }
            }
            return (BlockPos) comparable;
        }
    }

    private boolean isBlockPos(BlockPos pos, Vec3 vec) {
        ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
        if (targetCluster == null) {
            return false;
        } else if (WorldUtils.horizontalDistance(vec, this.computeClusterCenter(targetCluster)) > 5.0) {
            return false;
        } else if (vec.distanceTo(WorldUtils.centerOf(pos)) > 60.0) {
            return false;
        } else {
            Vec3 vec2 = WorldUtils.centerOf(pos);
            double horizDist = WorldUtils.horizontalDistance(vec, WorldUtils.centerOf(pos));
            double value = 0.0025;
            double value2 = 0.0;
            Vec3 vec3 = vec2;
            double value3 = horizDist * horizDist;
            Vec3 vec4 = vec3.add(value2, value * value3, 0.0);
            BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, Rotation.COMPANION.resolveRotationSecondary(vec4, vec), vec.distanceTo(WorldUtils.centerOf(pos)) + 2.0, false, false, false, false, null, 224, null);
            return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
        }
    }

    public static boolean valueWithDefaults(HelixTreeHarvester helixTreeHarvester, BlockPos pos, Vec3 vec, int idx, Object obj) {
        if ((idx & 2) != 0) {
            vec = MinecraftAccessor.getPlayer().getEyePosition();
        }
        return helixTreeHarvester.isBlockPos(pos, vec);
    }

    private Pair resolvePair(List list) {
        double value = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y - MinecraftAccessor.getPlayer().getY();
        List list2 = this.resolveItemsPrimary();
        for (BlockPos pos : ((Iterable<BlockPos>)(CollectionsKt.sortedWith(list, this.entryComparator)))) {
            for (BlockPos pos2 : ((Iterable<BlockPos>)(list2))) {
                Rotation.Companion COMPANION2 = Rotation.COMPANION;
                BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
                if (Rotation.Companion.applyWithDefaults(COMPANION2, pos, activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2, WorldUtils.topCenterOf(pos2).add(0.0, value, 0.0), false, false, false, false, false, false, false, null, 2040, null) != null) {
                    return TuplesKt.to(pos2, pos);
                }
            }
        }
        return null;
    }

    private Pair resolvePairPrimary(List list) {
        double value = MinecraftAccessor.getPlayer().getEyePosition().y - MinecraftAccessor.getPlayer().getY();
        List list2 = this.resolveItemsPrimary();
        Iterable iterable = list;
        Comparator entryComparator2 = this.entryComparator;
        for (BlockPos pos : ((Iterable<BlockPos>)(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA6, _cmpB6) -> {
            int cmpIdx = (entryComparator2).compare(_cmpA6, _cmpB6);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                BlockPos cmpPos = (BlockPos) _cmpA6;
                Comparable cmpComparable = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(cmpPos), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                cmpPos = (BlockPos) _cmpB6;
                Comparable cmpComparable2 = cmpComparable;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(cmpPos), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary()));
            }
            return cmpIdx2;
        }))))) {
            for (BlockPos pos2 : ((Iterable<BlockPos>)(list2))) {
                if (this.isBlockPos(pos, WorldUtils.topCenterOf(pos2).add(0.0, value, 0.0))) {
                    return TuplesKt.to(pos2, pos);
                }
            }
        }
        return null;
    }

    private List resolveItemsPrimary() {
        Iterable activeTreeLogs = this.getActiveTreeLogs();
        Collection list = new ArrayList();
        for (Object item : activeTreeLogs) {
            BlockPos pos = (BlockPos) item;
            if (!this.secondaryItemSet.contains(pos)) {
                list.add(item);
            }
        }
        activeTreeLogs = (List) list;
        return CollectionsKt.sortedWith(activeTreeLogs, ((java.util.Comparator) (_cmpA7, _cmpB7) -> {
         BlockPos cmpPos = (BlockPos)_cmpA7;
         Comparable cmpComparable = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(cmpPos));
         cmpPos = (BlockPos)_cmpB7;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(cmpPos)));
      }));
    }

    private boolean isState() {
        int y = MinecraftAccessor.getPlayer().blockPosition().getY();
        Iterable groundPositions = this.getTargetCluster().getGroundPositions();
        int idx = y;
        Iterator it = groundPositions.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            BlockPos pos = (BlockPos) it.next();
            int index = 0;
            int y2 = pos.getY();
            while (it.hasNext()) {
                BlockPos pos2 = (BlockPos) it.next();
                index = pos2.getY();
                if (y2 < index) {
                    y2 = index;
                }
            }
            return idx > y2 + 1;
        }
    }

    private final Pair selectOptimalHelixTarget(List list) {
        BlockMiningController.MiningSettings settings = this.getActiveWalkHandle();
        double reach = settings != null ? settings.getReach() : 4.2;
        Sequence sequence = CollectionsKt.asSequence(this.primaryItemSet);
        sequence = SequencesKt.filter(sequence, ((Function1) pos -> HelixTreeHarvester.isHelixTreeHarvester(this, list, (BlockPos) pos)));
        sequence = SequencesKt.map(sequence, ((Function1) pos -> HelixTreeHarvester.resolvePair(list, reach, (BlockPos) pos)));
        sequence = SequencesKt.filter(sequence, ((Function1) pair -> HelixTreeHarvester.isPair((Pair) pair)));
        Iterator it = sequence.iterator();
        if (!it.hasNext()) {
            return null;
        }
        Pair best = (Pair) it.next();
        int bestCount = ((Number) best.getSecond()).intValue();
        while (it.hasNext()) {
            Pair next = (Pair) it.next();
            int nextCount = ((Number) next.getSecond()).intValue();
            if (nextCount > bestCount) {
                best = next;
                bestCount = nextCount;
            }
        }
        return best;
    }

    private void processPairPrimary(Pair pair) {
        this.onStrategyStop();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        ForagingMacroFeature.INSTANCE.applyLabel("Helix birch: etherwarping to red branch " + pair.getFirst() + ", reachable white=" + pair.getSecond());
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos((BlockPos) pair.getFirst());
        PathTravelModes pathTravelModes = new PathTravelModes(false, true);
        EtherwarpSettings etherwarpSettings = new EtherwarpSettings(ForagingMacroFeature.INSTANCE.getEtherwarpRotationDurationMultiplier().doubleValue());
        Runnable task = () -> HelixTreeHarvester.resetHelixTreeHarvester(this, pair);
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, pathTravelModes, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> HelixTreeHarvester.resolveHelixTreeHarvesterPrimary(this, pair, (java.lang.String) str)), etherwarpSettings), null, 8, null);
    }

    private final boolean evaluateHelixApproach(List list, Integer intVal) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || !player.onGround() || player.getDeltaMovement().horizontalDistance() > 0.05) {
            return false;
        }

        BlockPos playerBlockPos = player.blockPosition();
        if (!Objects.equals(this.primaryBlockPos, playerBlockPos)) {
            this.primaryBlockPos = playerBlockPos;
            this.lookupMap.clear();
        }

        Vec3 playerPos = player.position();
        List<BlockPos> candidates = new ArrayList<>();
        for (Object item : list) {
            BlockPos pos = (BlockPos) item;
            int misses = ((Number) this.lookupMap.getOrDefault(pos, 0)).intValue();
            if (misses < 2 && WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), playerPos) <= 4.0) {
                candidates.add(pos);
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }

        List trajectory = ForagingAxeManager.valueWithDefaults(ForagingAxeManager.INSTANCE, null, false, 3, null);
        List hitPlans = ForagingAxeManager.INSTANCE.resolveItems(trajectory, candidates, 4.4);
        List<BlockPos> arcLogs = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(hitPlans, 10));
        for (Object item : hitPlans) {
            arcLogs.add(((ForagingAxeManager.HitPlan) item).getBlock());
        }

        List<ForagingAxeManager.HitPlan> whiteHitPlans = new ArrayList<>();
        for (Object item : hitPlans) {
            ForagingAxeManager.HitPlan plan = (ForagingAxeManager.HitPlan) item;
            if (this.itemSet.contains(plan.getBlock())) {
                whiteHitPlans.add(plan);
            }
        }

        List preferredPlans = whiteHitPlans.isEmpty() ? hitPlans : whiteHitPlans;
        ForagingAxeManager.HitPlan bestPlan = (ForagingAxeManager.HitPlan) CollectionsKt.minWithOrNull(
            preferredPlans, ForagingAxeManager.INSTANCE.getENTRY_COMPARATOR()
        );
        if (bestPlan == null) {
            return false;
        }

        BlockPos targetPos = bestPlan.getBlock();
        int sweepSize = TreeLogClusterScanner.INSTANCE.resolveCountForForagingBlock(this.resolveForagingBlock(targetPos), false);
        int jumpsNeeded = (arcLogs.size() + sweepSize - 1) / sweepSize;
        int estimatedTicks = jumpsNeeded * (trajectory.size() + 2);
        if (intVal != null && estimatedTicks >= intVal.intValue()) {
            ForagingMacroFeature.INSTANCE.applyLabel(
                "Helix: " + jumpsNeeded + " jumps for " + arcLogs.size() + " logs take ~" + estimatedTicks + " ticks, the other move ~" + intVal
            );
            return false;
        }

        String vsPart = intVal != null ? " vs ~" + intVal : "";
        ForagingMacroFeature.INSTANCE.applyLabel(
            "Helix: jumping at "
                + targetPos
                + " (in sight "
                + bestPlan.getVisibleTicks()
                + " ticks from tick "
                + bestPlan.getFirstTick()
                + "), "
                + arcLogs.size()
                + " logs on the arc, ~"
                + estimatedTicks
                + " ticks"
                + vsPart
        );
        this.processTarget(bestPlan);
        return true;
    }

    private void processTarget(ForagingAxeManager.HitPlan hitPlan) {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockPos block = hitPlan.getBlock();
            this.secondaryEnabled = false;
            this.onStrategyStop();
            foragingTreeCluster.setBlockPos(block);
            foragingTreeCluster.getPrimaryItemSet().addAll(TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, block, this.resolveForagingBlock(block), false, false, null, 24, null));
            this.blockPos = block;
            this.position = hitPlan.getPoint();
            this.fallbackEnabled = false;
            this.count = 0;
        }
    }

    private void processTarget() {
        if (this.blockPos != null) {
            BlockPos blockPos2 = this.blockPos;
            if (!this.isBlockPos(blockPos2)) {
                ForagingMacroFeature.INSTANCE.applyLabel("Helix: jump broke " + blockPos2);
                if (!this.resolveForagingBlock(blockPos2).matchesState(WorldUtils.getLoadedBlockState(blockPos2))) {
                    ForagingMacroFeature.INSTANCE.getCache().put(blockPos2, Unit.INSTANCE);
                    ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
                    if (activeTreeTarget != null) {
                        ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                        ForagingMacroFeature.INSTANCE.applyCollection(foragingTreeCluster.getPrimaryItemSet());
                    }
                }
                this.processTargetPrimary();
            } else {
                label94: {
                    if (MinecraftAccessor.getPlayer().onGround()) {
                        if (this.fallbackEnabled) {
                            break label94;
                        }
                        this.count++;
                        if (this.count > 5) {
                            break label94;
                        }
                    }
                    if (MinecraftAccessor.getPlayer().onGround()) {
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                    } else {
                        this.fallbackEnabled = true;
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                    }
                    BlockPos pos;
                    label79: {
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        if (hitResult instanceof BlockHitResult) {
                            pos = (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null).getBlockPos();
                            if (pos != null) {
                                BlockPos pos2 = pos;
                                pos = !MinecraftAccessor.getPlayer().onGround() && this.matchesBlockPos(pos2) ? pos2 : null;
                                break label79;
                            }
                        }
                        pos = null;
                    }
                    BlockPos pos3 = pos;
                    if (pos3 != null) {
                        ForagingTreeCluster activeTreeTarget2 = this.getActiveTreeTarget();
                        if (activeTreeTarget2 != null) {
                            activeTreeTarget2.processBlockPos(pos3, this.resolveForagingBlock(pos3));
                        }
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                    }
                    this.rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(blockPos2, this.position), new AimSettings(ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                    return;
                }
                this.lookupMap.put(blockPos2, ((Number) this.lookupMap.getOrDefault(blockPos2, 0)).intValue() + 1);
                ForagingMacroFeature.INSTANCE.applyLabel("Helix: jump missed " + blockPos2 + " (" + this.lookupMap.get(blockPos2) + "/2)");
                this.processTargetPrimary();
            }
        }
    }

    private void processTargetPrimary() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        if (this.rotationHandle != null) {
            this.rotationHandle.processTarget();
        }
        this.rotationHandle = null;
        this.blockPos = null;
        this.position = null;
        this.fallbackEnabled = false;
        this.count = 0;
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            activeTreeTarget.setBlockPos(null);
        }
    }

    private void processBlockPos(BlockPos pos) {
        if (!HotbarSwapManager.INSTANCE.isState() && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()) {
            ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
            if (activeTreeTarget != null) {
                ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                this.secondaryEnabled = false;
                foragingTreeCluster.setPrimaryBlockPos(null);
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                foragingTreeCluster.setBlockPos(pos);
                foragingTreeCluster.getPrimaryItemSet().clear();
                foragingTreeCluster.getPrimaryItemSet().addAll(TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, this.resolveForagingBlock(pos), false, false, null, 24, null));
                BlockMiningController.INSTANCE.applyBlockPos(pos, BlockMiningController.MiningSettings.copyWithDefaults(this.getActiveWalkHandle(), false, 0.0, false, this.isState(), false, 0.0F, false, false, 0.0, null, null, false, null, null, 16375, null));
            }
        }
    }

    private void processBlockPosPrimary(BlockPos pos) {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            this.secondaryEnabled = false;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            BlockMiningController.INSTANCE.stopTask();
            this.markLogBroken(foragingTreeCluster, pos, this.resolveForagingBlock(pos));
            switch(ForagingAxeManager.INSTANCE.resolveBlockPosAlt(pos, this.getActionTimer(), this.getBlacklistCache(), 2, false)) {
                case OBSTRUCTED:
                    this.extendedItemSet.add(pos);
                    foragingTreeCluster.setBlockPos(null);
                    break;
                case MAX_ATTEMPTS:
                    ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
                    foragingTreeCluster.setBlockPos(null);
            }
        }
    }

    private void processHelix() {
        if (!this.primaryEnabled) {
            this.primaryEnabled = true;
            ForagingMacroFeature.INSTANCE.applyLabel("Helix: " + this.resolveForagingBlock().getText() + " reachable blocks exhausted -> " + (this.enabled ? "branch etherwarp" : "axe throw"));
        } else {
            if (!this.enabled) {
                Iterable iterable = SetsKt.plus(this.itemSet, this.primaryItemSet);
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = true;
                } else {
                    Iterator it = iterable.iterator();
                    flag = true;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        BlockPos pos = (BlockPos) obj;
                        if (this.resolveForagingBlock(pos).matchesState(WorldUtils.getLoadedBlockState(pos)) && ForagingMacroFeature.INSTANCE.getCacheSecondary().getIfPresent(pos) == null) {
                            flag = false;
                            break;
                        }
                    }
                }
                if (flag) {
                    ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                } else {
                    this.skipCurrentTree("the remaining blocks could not be reached or thrown at");
                }
                this.clearActiveTreeLogs();
                return;
            }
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

    private void processTargetSecondary() {
        if (!BlockMiningController.INSTANCE.isRunning() && !RotationController.INSTANCE.isRunning()) {
            List list = this.resolveItems();
            if (list.isEmpty()) {
                this.processHelix();
            } else {
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos = (BlockPos) item;
                    if (this.itemSet.contains(pos) && !this.fallbackItemSet.contains(pos)) {
                        list2.add(item);
                    }
                }
                BlockPos pos2 = this.resolveBlockPos((List) list2);
                if (pos2 != null) {
                    this.processBlockPos(pos2);
                } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine() && MinecraftAccessor.getPlayer().onGround() && !(MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistance() > 0.05)) {
                    Pair pair = this.enabled ? this.selectOptimalHelixTarget(list) : null;
                    if (!this.evaluateHelixApproach(list, pair != null ? 25 : null)) {
                        if (pair != null) {
                            this.processPairPrimary(pair);
                        } else {
                            ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
                            if (activeTreeTarget != null) {
                                BlockPos blockPos2 = activeTreeTarget.getBlockPos();
                                if (blockPos2 != null) {
                                    BlockPos pos3 = !BlockMiningController.INSTANCE.isRunning() && list.contains(blockPos2) && !this.extendedItemSet.contains(blockPos2) && valueWithDefaults(this, blockPos2, null, 2, null) ? blockPos2 : null;
                                    if (pos3 != null) {
                                        this.processBlockPosPrimary(pos3);
                                        return;
                                    }
                                }
                            }
                            if (!this.isItemsPrimary(list)) {
                                if (this.enabled) {
                                    this.processHelix();
                                } else {
                                    this.skipCurrentTree("the remaining blocks could not be reached or thrown at");
                                    this.clearActiveTreeLogs();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isItemsPrimary(List list) {
        BlockPos pos;
        label103: {
            ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
            if (activeTreeTarget != null) {
                pos = activeTreeTarget.getBlockPos();
                if (pos != null) {
                    BlockPos pos2 = pos;
                    pos = list.contains(pos2) && !this.extendedItemSet.contains(pos2) && valueWithDefaults(this, pos2, null, 2, null) ? pos2 : null;
                    if (pos != null) {
                        break label103;
                    }
                }
            }
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                BlockPos pos3 = (BlockPos) item;
                if (!this.extendedItemSet.contains(pos3)) {
                    list2.add(item);
                }
            }
            Iterable iterable2 = (List) list2;
            Comparator entryComparator2 = this.entryComparator;
            iterable = CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA8, _cmpB8) -> {
            int cmpIdx = (entryComparator2).compare(_cmpA8, _cmpB8);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                BlockPos cmpPos = (BlockPos) _cmpA8;
                Comparable cmpComparable = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(cmpPos), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                cmpPos = (BlockPos) _cmpB8;
                Comparable cmpComparable2 = cmpComparable;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(cmpPos), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary()));
            }
            return cmpIdx2;
        }));
            Iterator it = iterable.iterator();
            pos = null;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos4 = (BlockPos) obj;
                if (valueWithDefaults(this, pos4, null, 2, null)) {
                    pos = (BlockPos) obj;
                    break;
                }
            }
        }
        BlockPos pos5 = pos;
        Pair pair = this.enabled && this.isState() ? null : this.resolvePairPrimary(list);
        if (pos5 == null || pair != null && this.entryComparator.compare(pos5, pair.getSecond()) > 0) {
            if (pair != null) {
                this.extendedItemSet.remove(pair.getSecond());
                this.processPair(pair);
                return true;
            } else {
                return false;
            }
        } else {
            this.processBlockPosPrimary(pos5);
            return true;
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
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            activeTreeTarget.setBlockPos(null);
        }
        activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            Set primaryItemSet2 = activeTreeTarget.getPrimaryItemSet();
            if (primaryItemSet2 != null) {
                primaryItemSet2.clear();
            }
        }
        BlockMiningController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
    }

    @Override
    public void ensureWalkStarted() {
        if (this.getActiveWalkHandle() == null) {
            this.setActiveWalkHandle(ForagingMacroFeature.INSTANCE.computeConsumerCallback(((Runnable) () -> HelixTreeHarvester.processHelixTreeHarvesterPrimary(this)), ((Runnable) () -> HelixTreeHarvester.processHelixTreeHarvesterSecondary(this))));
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
        this.processTargetPrimary();
        this.lookupMap.clear();
        this.primaryBlockPos = null;
        this.setActiveWalkHandle(null);
        this.getActionTimer().reset();
        this.getBlacklistCache().invalidateAll();
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
    }

    @Override
    public boolean hasAlternativeTree() {
        ForagingTreeScanner.MappedTree mappedTree = null;
        ForagingMacroFeature.INSTANCE.updateStateAux();
        BlockPos blockPos2 = ForagingMacroFeature.INSTANCE.getBlockPos();
        Iterable iterable = this.findCandidateClusters();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            ForagingTreeScanner.MappedTree mappedTree2 = (ForagingTreeScanner.MappedTree) item;
            boolean matched;
            if (this.hasValidStandSpot(mappedTree2)) {
                matched = false;
            } else if (this.isClusterReachable(mappedTree2)) {
                ForagingMacroFeature.INSTANCE.applyIterablePrimary(mappedTree2.getBlocks());
                matched = false;
            } else {
                matched = blockPos2 == null || WorldUtils.horizontalDistance(this.computeClusterCenter(mappedTree2), WorldUtils.centerOf(blockPos2)) < 8.0;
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
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                Vec3 vec;
                label65: {
                    mappedTree = (ForagingTreeScanner.MappedTree) item2;
                    if (blockPos2 != null) {
                        vec = WorldUtils.centerOf(blockPos2);
                        if (vec != null) {
                            break label65;
                        }
                    }
                    vec = MinecraftAccessor.getPlayer().position();
                }
                double value = this.computeDistanceToCluster(mappedTree, vec);
                do {
                    Object item3;
                    ForagingTreeScanner.MappedTree mappedTree3;
                    label57: {
                        item3 = it.next();
                        mappedTree3 = (ForagingTreeScanner.MappedTree) item3;
                        if (blockPos2 != null) {
                            vec = WorldUtils.centerOf(blockPos2);
                            if (vec != null) {
                                break label57;
                            }
                        }
                        vec = MinecraftAccessor.getPlayer().position();
                    }
                    double value2 = this.computeDistanceToCluster(mappedTree3, vec);
                    if (Double.compare(value, value2) > 0) {
                        item2 = item3;
                        value = value2;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        obj = obj;
        if ((ForagingTreeScanner.MappedTree) obj == null) {
            return false;
        } else {
            ForagingTreeScanner.MappedTree mappedTree4 = (ForagingTreeScanner.MappedTree) obj;
            this.onTreeFinished(this.selectTreeFromCluster(mappedTree4));
            this.ensureWalkStarted();
            return true;
        }
    }

    public static final void processHelixTreeHarvester(HelixTreeHarvester helixTreeHarvester) {
        ForagingTreeCluster activeTreeTarget = helixTreeHarvester.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            activeTreeTarget.setPrimaryBlockPos(null);
        }
        helixTreeHarvester.fallbackItemSet.clear();
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix: reached a position with a reachable " + helixTreeHarvester.resolveForagingBlock().getText() + " target");
    }

    public static final Unit resolveHelixTreeHarvester(HelixTreeHarvester helixTreeHarvester, Pair pair, String str) {
        ForagingTreeCluster activeTreeTarget = helixTreeHarvester.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            activeTreeTarget.setPrimaryBlockPos(null);
        }
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix: failed to reach approach position " + pair.getFirst() + ": " + str);
        return Unit.INSTANCE;
    }

    private static final boolean isHelixTreeHarvester(HelixTreeHarvester helixTreeHarvester, List list, BlockPos pos) {
        int y = pos.getY();
        Iterable groundPositions = helixTreeHarvester.getTargetCluster().getGroundPositions();
        int idx = y;
        Iterator it = groundPositions.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            BlockPos pos2 = (BlockPos) it.next();
            int index = 0;
            int y2 = pos2.getY();
            while (it.hasNext()) {
                BlockPos pos3 = (BlockPos) it.next();
                index = pos3.getY();
                if (y2 < index) {
                    y2 = index;
                }
            }
            if (idx > y2 + 4 && !helixTreeHarvester.alternateItemSet.contains(pos) && ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX_MANGROVE().matchesState(WorldUtils.getLoadedBlockState(pos)) && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos)) {
                groundPositions = Plane.HORIZONTAL;
                boolean flag;
                if (groundPositions instanceof Collection && ((Collection) groundPositions).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it2 = groundPositions.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            flag = false;
                            break;
                        }
                        Object obj = it2.next();
                        Direction direction = (Direction) obj;
                        Iterable intRange = new IntRange(1, 2);
                        if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                            flag = true;
                        } else {
                            Iterator it3 = intRange.iterator();
                            flag = true;
                            while (it3.hasNext()) {
                                int index2 = ((IntIterator) it3).nextInt();
                                BlockPos pos4 = pos.relative(direction).above(index2);
                                if (!WorldUtils.getLoadedBlockState(pos4).isAir() && !list.contains(pos4)) {
                                    flag = false;
                                    break;
                                }
                            }
                        }
                        if (flag) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (flag && (!helixTreeHarvester.isState() || WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), MinecraftAccessor.getPlayer().position()) > 1.5) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, null, false, 0.0, 0.0F, 30, null) != null) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final Pair resolvePair(List list, double doubleVal, BlockPos pos) {
        Iterable iterable = list;
        int idx;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : iterable) {
                BlockPos pos2 = (BlockPos) item;
                if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, doubleVal, WorldUtils.topCenterOf(pos).add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(MinecraftAccessor.getPlayer()), 0.0), false, false, false, false, false, false, false, null, 2040, null) != null) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        int index2 = idx;
        return TuplesKt.to(pos, index2);
    }

    private static final boolean isPair(Pair pair) {
        return ((Number) pair.getSecond()).intValue() > 0;
    }

    public static final void resetHelixTreeHarvester(HelixTreeHarvester helixTreeHarvester, Pair pair) {
        helixTreeHarvester.alternateEnabled = true;
        helixTreeHarvester.alternateItemSet.add(pair.getFirst());
        helixTreeHarvester.fallbackItemSet.clear();
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix birch: landed on red branch " + pair.getFirst());
    }

    public static final Unit resolveHelixTreeHarvesterPrimary(HelixTreeHarvester helixTreeHarvester, Pair pair, String str) {
        helixTreeHarvester.alternateItemSet.add(pair.getFirst());
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("Helix birch: failed to etherwarp to red branch " + pair.getFirst());
        return Unit.INSTANCE;
    }

    public static final void processHelixTreeHarvesterPrimary(HelixTreeHarvester helixTreeHarvester) {
        ForagingTreeCluster activeTreeTarget = helixTreeHarvester.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
            if (blockPos2 != null) {
                BlockPos pos = blockPos2;
                ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
            }
            ForagingMacroFeature.INSTANCE.applyCollection(foragingTreeCluster.getPrimaryItemSet());
            helixTreeHarvester.secondaryItemSet.clear();
            helixTreeHarvester.fallbackItemSet.clear();
            helixTreeHarvester.extendedItemSet.clear();
            helixTreeHarvester.onStrategyStop();
        }
    }

    public static final void processHelixTreeHarvesterSecondary(HelixTreeHarvester helixTreeHarvester) {
        ForagingTreeCluster activeTreeTarget = helixTreeHarvester.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
            if (blockPos2 != null) {
                BlockPos pos = blockPos2;
                helixTreeHarvester.fallbackItemSet.add(pos);
            }
            helixTreeHarvester.onStrategyStop();
            foragingTreeCluster.setPrimaryBlockPos(null);
        }
    }

    public static final Set accessItemSet(HelixTreeHarvester helixTreeHarvester) {
        return helixTreeHarvester.itemSet;
    }

public static final class Holder implements Function1 {

        public static final HelixTreeHarvester.Holder INSTANCE = new HelixTreeHarvester.Holder();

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

        public PositionEntry(Vec3 position2, double distance2) {
            this.position = position2;
            this.distance = distance2;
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
