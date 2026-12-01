package zip.nebula.client.feature.foraging;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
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
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class FigTreeHarvester extends AbstractTreeChopper {


    public FigTreeHarvester.Mode nestedState = FigTreeHarvester.Mode.APPROACH_ROOTS;

    public BlockPos blockPos;

    public int count;

    public final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder().maximumSize(40L).expireAfterWrite(5L, TimeUnit.MINUTES).build();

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

    public FigTreeHarvester.PrimaryPositionEntry secondaryNestedState;

    public final Set itemSet = new LinkedHashSet();

    public int directCount;

    public BlockPos secondaryBlockPos;

    public BlockPos alternateBlockPos;

    public boolean enabled;

    public int cachedCount;

    public FigTreeHarvester.PrimaryMode alternateNestedState = FigTreeHarvester.PrimaryMode.ETHERWARP;


    public static final Set primaryItemSet;

    @Override
    public boolean needsNewTreeTarget() {
        return this.getActiveTreeTarget() == null || this.nestedState == FigTreeHarvester.Mode.APPROACH_ROOTS;
    }

    @Override
    public boolean shouldUsePathfinder() {
        return this.nestedState == FigTreeHarvester.Mode.APPROACH_ROOTS;
    }

    @Override
    public String getStrategyStatusText() {
        return NebulaRuntime.resolveTextAlt(this.nestedState.name());
    }

    void processFigPhase(FigTreeHarvester.Mode mode) {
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
        if (!this.isBlockedByPlayer()) {
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && this.getTargetClusterLogs().isEmpty()) {
                ForagingMacroFeature.INSTANCE.applyLabel(this.nestedState + ": tree is gone, stopping the walk");
                if (this.nestedState != FigTreeHarvester.Mode.APPROACH_ROOTS) {
                    ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                }
                this.clearActiveTreeLogs();
            } else {
                switch(FigTreeHarvester.StateData.COUNT_ARRAY[this.nestedState.ordinal()]) {
                    case 1:
                        this.processTarget();
                        break;
                    case 2:
                        this.processTargetPrimary();
                        break;
                    case 3:
                        this.processTargetSecondary();
                        break;
                    case 4:
                        this.processTargetAlternate();
                        break;
                    case 5:
                        this.resetState();
                        break;
                    case 6:
                        this.processREPOSITION();
                        break;
                    case 7:
                        this.processTargetFallback();
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
    }

    @Override
    public void onStrategyStop() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            foragingTreeCluster.setBlockPos(null);
            foragingTreeCluster.getPrimaryItemSet().clear();
            BlockMiningController.INSTANCE.stopTask();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            if (this.nestedState == FigTreeHarvester.Mode.FINISH_REMAINING) {
                this.alternateBlockPos = null;
            }
            this.resetStatePrimary();
        }
    }

    @Override
    public void onStrategyStart() {
        this.processFigPhase(FigTreeHarvester.Mode.APPROACH_ROOTS);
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
        this.alternateNestedState = FigTreeHarvester.PrimaryMode.ETHERWARP;
        EtherwarpExecutorTask.INSTANCE.stopIfRunning();
        this.setActiveWalkHandle(null);
        this.getActionTimer().reset();
        this.getBlacklistCache().invalidateAll();
        this.entryCache.invalidateAll();
    }

    @Override
    public void resetTreeState() {
        if (this.nestedState == FigTreeHarvester.Mode.JUMP_MINE || this.nestedState == FigTreeHarvester.Mode.FINISH_REMAINING) {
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
        Color color = new Color(144, 238, 144);
        Iterable keys = this.entryCache.asMap().keySet();
        for (Object item : keys) {
            BlockPos pos = (BlockPos) item;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), color, color, 0.0, false, false, 8, null);
        }
    }

    void processTarget(FigTreeHarvester.Mode mode) {
        switch(FigTreeHarvester.StateData.COUNT_ARRAY[this.nestedState.ordinal()]) {
            case 1:
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.primaryBlockPos = null;
                this.primaryCount = 0;
                this.secondaryCount = 0;
                break;
            case 2:
                BlockMiningController.INSTANCE.stopTask();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
                if (activeTreeTarget != null) {
                    ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                    foragingTreeCluster.setBlockPos(null);
                    foragingTreeCluster.getPrimaryItemSet().clear();
                }
                break;
            case 3:
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.fallbackCount = 0;
                break;
            case 4:
                BlockMiningController.INSTANCE.stopTask();
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                ForagingTreeCluster activeTreeTarget2 = this.getActiveTreeTarget();
                if (activeTreeTarget2 != null) {
                    ForagingTreeCluster foragingTreeCluster2 = activeTreeTarget2;
                    foragingTreeCluster2.setBlockPos(null);
                    foragingTreeCluster2.getPrimaryItemSet().clear();
                }
                break;
            case 5:
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.items = CollectionsKt.emptyList();
                this.primaryNestedState = null;
                this.extendedCount = 0;
                this.lookupMap.clear();
                this.internalCount = 0;
                this.resetStatePrimary();
                break;
            case 6:
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                }
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.secondaryNestedState = null;
                break;
            case 7:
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
                this.alternateNestedState = FigTreeHarvester.PrimaryMode.ETHERWARP;
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        this.processFigPhase(mode);
    }

    void processTarget() {
        Object activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = ((ForagingTreeCluster) activeTreeTarget);
            Iterable itemSet2 = foragingTreeCluster.getItemSet();
            Collection list = new ArrayList();
            int idx = 0;
            for (Object item : itemSet2) {
                BlockPos pos = (BlockPos) item;
                if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && pos.getY() <= this.count + 3) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            this.processTargetInternal();
            if (list2.isEmpty()) {
                this.blockPos = this.findNextReachableLog();
                this.processTarget(FigTreeHarvester.Mode.CENTER_ON_TREE);
            } else {
                BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
                double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
                Iterable iterable = list2;
                idx = 0;
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    label372: {
                        for (Object item2 : iterable) {
                            BlockPos pos2 = (BlockPos) item2;
                            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                                flag = true;
                                break label372;
                            }
                        }
                        flag = false;
                    }
                }
                boolean matched = flag;
                label284: if (!matched) {
                    if (this.alternateCount == 0) {
                        Iterable iterable2 = list2;
                        idx = 0;
                        boolean matched2;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            matched2 = false;
                        } else {
                            label373: {
                                for (Object item3 : iterable2) {
                                    BlockPos pos3 = (BlockPos) item3;
                                    if (WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), WorldUtils.centerOf(pos3)) <= 3.0) {
                                        matched2 = true;
                                        break label373;
                                    }
                                }
                                matched2 = false;
                            }
                        }
                        if (matched2) {
                            break label284;
                        }
                    }
                    if (this.primaryCount > 4) {
                        if (this.alternateCount > 0) {
                            Iterable iterable3 = list2;
                            Collection list3 = new ArrayList();
                            for (Object item4 : iterable3) {
                                BlockPos pos4 = (BlockPos) item4;
                                if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos4, value, null, false, false, false, false, false, false, false, null, 2044, null) == null) {
                                    list3.add(item4);
                                }
                            }
                            List list4 = (List) list3;
                            Iterable iterable4 = list4;
                            for (Object item5 : iterable4) {
                                BlockPos pos5 = (BlockPos) item5;
                                ForagingMacroFeature.INSTANCE.getCachePrimary().put(pos5, Unit.INSTANCE);
                            }
                            ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS -> MINE_ROOTS, attempts exhausted during re-approach #" + this.alternateCount + ", temp-ignored " + list4.size() + " roots");
                            this.processTarget(FigTreeHarvester.Mode.MINE_ROOTS);
                        } else {
                            ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS -> abandoned, approach attempts exhausted");
                            this.skipCurrentTree("it could not find a place to stand near the roots");
                            this.clearActiveTreeLogs();
                        }
                        return;
                    }
                    if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                        int index = this.secondaryCount++;
                        if (this.secondaryCount >= 5) {
                            this.secondaryCount = 0;
                            ForagingMacroFeature.INSTANCE.updateStateAux();
                            ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
                            if (targetCluster != null) {
                                if (this.hasValidStandSpot(targetCluster)) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: tree claimed by another player, abandoning");
                                    this.skipCurrentTree("another player is chopping it");
                                    this.clearActiveTreeLogs();
                                    return;
                                }
                                if (this.alternateCount == 0) {
                                    Iterable blocks = targetCluster.getBlocks();
                                    int index2;
                                    if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                                        index2 = 0;
                                    } else {
                                        int index3 = 0;
                                        for (Object item6 : blocks) {
                                            BlockPos pos6 = (BlockPos) item6;
                                            if (!WorldUtils.getLoadedBlockState(pos6).isAir()) {
                                                if (++index3 < 0) {
                                                    CollectionsKt.throwCountOverflow();
                                                }
                                            }
                                        }
                                        index2 = index3;
                                    }
                                    idx = index2;
                                    if (idx < (int) ((double) targetCluster.getBlocks().size() * 0.85)) {
                                        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: tree depleted (" + idx + "/" + targetCluster.getBlocks().size() + "), abandoning");
                                        this.skipCurrentTree("too much of it is already gone (" + (!targetCluster.getBlocks().isEmpty() ? idx * 100 / targetCluster.getBlocks().size() : 0) + "% of the tree is still there, required at least 85%).");
                                        this.clearActiveTreeLogs();
                                        return;
                                    }
                                }
                            }
                            if (this.hasRemainingFigTargets()) {
                                return;
                            }
                        }
                        return;
                    }
                    this.secondaryCount = 0;
                    Iterable iterable5 = list2;
                    int index4 = 0;
                    Iterator it = iterable5.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        activeTreeTarget = obj;
                    } else {
                        BlockPos pos7 = (BlockPos) obj;
                        double distSq = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos7));
                        do {
                            Object item8 = it.next();
                            BlockPos pos8 = (BlockPos) item8;
                            double distSq2 = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos8));
                            if (Double.compare(distSq, distSq2) > 0) {
                                obj = item8;
                                distSq = distSq2;
                            }
                        } while (it.hasNext());
                        activeTreeTarget = obj;
                    }
                    Object pos9 = (activeTreeTarget);
                    if (this.primaryBlockPos == null) {
                        ForagingTreeScanner.MappedTree targetCluster2 = this.getTargetCluster();
                        if (targetCluster2 != null && !targetCluster2.getGroundPositions().isEmpty()) {
                            Iterable groundPositions = targetCluster2.getGroundPositions();
                            Collection list5 = new ArrayList();
                            for (Object item7 : groundPositions) {
                                BlockPos pos10 = (BlockPos) item7;
                                if (this.primaryCount == 0 || pos10.distSqr(((BlockPos) pos9)) < 4.0) {
                                    list5.add(item7);
                                }
                            }
                            Iterable iterable6 = (List) list5;
                            List list6 = CollectionsKt.sortedWith(iterable6, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable = WorldUtils.centerOf(cmpPos).distanceToSqr(MinecraftAccessor.getPlayer().position());
         cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos).distanceToSqr(MinecraftAccessor.getPlayer().position()));
      }));
                            if (!list6.isEmpty()) {
                                this.primaryBlockPos = (BlockPos) list6.get(RangesKt.coerceAtMost(this.primaryCount, CollectionsKt.getLastIndex(list6)));
                            }
                        }
                        if (this.primaryBlockPos == null) {
                            BlockMiningController.MiningSettings activeWalkHandle2 = this.getActiveWalkHandle();
                            this.primaryBlockPos = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, ((BlockPos) pos9), (activeWalkHandle2 != null ? activeWalkHandle2.getReach() : 4.5) - 1.0, primaryItemSet, ForagingMacroFeature.INSTANCE.getCache().asMap().keySet(), null, 16, null);
                        }
                        if (this.primaryBlockPos == null) {
                            ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: no valid walk position near root " + pos9);
                            index4 = this.primaryCount++;
                            return;
                        }
                    }
                    this.entryCache.put(this.primaryBlockPos, Unit.INSTANCE);
                    SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(this.primaryBlockPos);
                    MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
                    double value2 = this.primaryCount < 2 ? 1.0 : 0.5;
                    long val = DurationKt.toDuration(3, DurationUnit.SECONDS);
                    Vec3 vec = WorldUtils.centerOf(((BlockPos) pos9));
                    Runnable task = () -> FigTreeHarvester.processFigTreeHarvester(this);
                    PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, spatialTarget, travelConfig, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FigTreeHarvester.resolveFigTreeHarvester(this, (java.lang.String) str)), value2, vec, false, val), null, 8, null);
                    return;
                }
                this.processTarget(FigTreeHarvester.Mode.MINE_ROOTS);
            }
        }
    }

    void processTargetPrimary() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            Iterable itemSet2 = foragingTreeCluster.getItemSet();
            int idx = 0;
            Collection list = new ArrayList();
            for (Object item : itemSet2) {
                BlockPos pos = (BlockPos) item;
                if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && pos.getY() <= this.count + 3) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            if (list2.isEmpty()) {
                this.blockPos = this.findNextReachableLog();
                this.processTarget(FigTreeHarvester.Mode.CENTER_ON_TREE);
                ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> CENTER_ON_TREE, all roots mined");
            } else {
                if (foragingTreeCluster.getBlockPos() == null || !ForagingMacroFeature.INSTANCE.canHandleBlockPos(foragingTreeCluster.getBlockPos())) {
                    BlockPos pos2 = this.resolveBlockPos();
                    if (pos2 == null) {
                        if (this.alternateCount >= 3) {
                            this.blockPos = this.findNextReachableLog();
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> CENTER_ON_TREE (gave up re-approaching after " + this.alternateCount + " attempts)");
                            this.processTarget(FigTreeHarvester.Mode.CENTER_ON_TREE);
                        } else {
                            idx = this.alternateCount++;
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> APPROACH_ROOTS (re-approach #" + this.alternateCount + ", " + list2.size() + " invisible roots)");
                            this.processTarget(FigTreeHarvester.Mode.APPROACH_ROOTS);
                        }
                        return;
                    }
                    this.processBlockPos(pos2);
                }
                BlockMiningController.INSTANCE.applyBlockPos(foragingTreeCluster.getBlockPos(), this.getActiveWalkHandle());
            }
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfc9f60} ({@code Java_zip_nebula_client_llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl}
     * @jniSymbol {@code IIlllIlIllllllIIllllIIIIlIIIIIIllllIIlIlIllIlIIlllllIIllIllllllI}
    */
    final native BlockPos findNextReachableLog();

    void processTargetSecondary() {
        if (this.blockPos == null) {
            this.blockPos = this.findNextReachableLog();
        }
        if (this.blockPos == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, no center found");
            this.processTarget(FigTreeHarvester.Mode.MINE_ABOVE_STANDING);
        } else {
            BlockPos blockPos2 = this.blockPos;
            if (!this.matchesTreeArea("CENTER_ON_TREE")) {
                Vec3 vec = WorldUtils.centerOf(blockPos2);
                double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec);
                if (horizDist <= 0.5) {
                    String text = "%.2f";
                    Object[] objs = new Object[] { horizDist };
                    ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, dist=" + String.format(text, objs));
                    this.processTarget(FigTreeHarvester.Mode.MINE_ABOVE_STANDING);
                } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    this.processTargetInternal();
                } else {
                    BlockPos pos = this.resolveStandPosition(blockPos2);
                    if (pos == null) {
                        ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, no walkable block near center");
                        this.processTarget(FigTreeHarvester.Mode.MINE_ABOVE_STANDING);
                    } else {
                        BlockPos pos2 = pos;
                        int idx = this.count + 6;
                        this.entryCache.put(pos2, Unit.INSTANCE);
                        Vec3 vec2 = new Vec3(vec.x, (double) pos2.getY() + 4.0, vec.z);
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos2);
                        PathTravelModes pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
                        long val = DurationKt.toDuration(5, DurationUnit.SECONDS);
                        WalkSettings walkSettings = new WalkSettings(idx);
                        Runnable task = () -> FigTreeHarvester.processFigTreeHarvesterPrimary(this);
                        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, pathTravelModes, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FigTreeHarvester.resolveFigTreeHarvester(this, vec, (java.lang.String) str)), 0.8, vec2, false, val, walkSettings), null, 8, null);
                    }
                }
            }
        }
    }

    void processTargetAlternate() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            if (!this.matchesTreeArea("MINE_ABOVE_STANDING")) {
                if (foragingTreeCluster.getBlockPos() != null && ForagingMacroFeature.INSTANCE.canHandleBlockPos(foragingTreeCluster.getBlockPos())) {
                    BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
                    double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
                    if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, foragingTreeCluster.getBlockPos(), value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                        BlockMiningController.INSTANCE.applyBlockPos(foragingTreeCluster.getBlockPos(), this.getActiveWalkHandle());
                        return;
                    }
                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_ABOVE_STANDING: target " + foragingTreeCluster.getBlockPos() + " no longer visible from ground, clearing");
                    foragingTreeCluster.setBlockPos(null);
                    foragingTreeCluster.getPrimaryItemSet().clear();
                }
                BlockPos pos = this.resolveBlockPosPrimary();
                if (pos != null) {
                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_ABOVE_STANDING: mining " + pos + " (Y=" + pos.getY() + ")");
                    this.processBlockPos(pos);
                    BlockMiningController.INSTANCE.applyBlockPos(pos, this.getActiveWalkHandle());
                } else {
                    Iterable itemSet2 = foragingTreeCluster.getItemSet();
                    int idx;
                    if (itemSet2 instanceof Collection && ((Collection) itemSet2).isEmpty()) {
                        idx = 0;
                    } else {
                        int index = 0;
                        for (Object item : itemSet2) {
                            BlockPos pos2 = (BlockPos) item;
                            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos2) && !WorldUtils.getLoadedBlockState(pos2).isAir()) {
                                if (++index < 0) {
                                    CollectionsKt.throwCountOverflow();
                                }
                            }
                        }
                        idx = index;
                    }
                    int index2 = idx;
                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_ABOVE_STANDING -> JUMP_MINE, no ground-reachable blocks (" + index2 + " blocks remain in tree)");
                    this.processTarget(FigTreeHarvester.Mode.JUMP_MINE);
                }
            }
        }
    }

    void resetState() {
        FigTreeHarvesterTasks.resetState(this);
    }

    void resetStatePrimary() {
        if (this.rotationHandle != null) {
            this.rotationHandle.processTarget();
        }
        this.rotationHandle = null;
    }

    void processText(String str) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        this.resetStatePrimary();
        CollectionsKt.addAll(this.itemSet, MobHeadTextureUtil.resolveItemsForEntity(MinecraftAccessor.getPlayer()));
        FigTreeHarvester.PrimaryPositionEntry primaryPositionEntry = this.directCount < 8 ? this.selectFigStandPosition() : null;
        if (primaryPositionEntry == null) {
            ForagingMacroFeature.INSTANCE.applyLabel(str + " -> FINISH_REMAINING, no other spot reaches the remaining blocks (repositions=" + this.directCount + ")");
            this.processTarget(FigTreeHarvester.Mode.FINISH_REMAINING);
        } else {
            int idx = this.directCount++;
            this.itemSet.add(primaryPositionEntry.getBlockPos());
            this.processTarget(FigTreeHarvester.Mode.REPOSITION);
            this.secondaryNestedState = primaryPositionEntry;
            ForagingMacroFeature.INSTANCE.applyLabel(str + " -> REPOSITION to " + primaryPositionEntry.getBlockPos() + " (" + this.directCount + "/8)");
        }
    }

    void processREPOSITION() {
        if (!this.matchesTreeArea("REPOSITION")) {
            if (this.secondaryNestedState == null) {
                this.processText("REPOSITION: spot not reached");
            } else {
                FigTreeHarvester.PrimaryPositionEntry secondaryNestedState2 = this.secondaryNestedState;
                BlockPos blockPos2 = secondaryNestedState2.getBlockPos();
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    this.processTargetInternal();
                } else {
                    this.entryCache.put(blockPos2, Unit.INSTANCE);
                    SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(blockPos2);
                    PathTravelModes pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
                    long val = DurationKt.toDuration(5, DurationUnit.SECONDS);
                    WalkSettings walkSettings = new WalkSettings(this.count + 6);
                    Vec3 position = secondaryNestedState2.getPosition();
                    Runnable task = () -> FigTreeHarvester.processBlockPos(blockPos2, this);
                    PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, pathTravelModes, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FigTreeHarvester.resolveREPOSITIONPath(blockPos2, this, (java.lang.String) str)), 0.8, position, false, val, walkSettings), null, 8, null);
                }
            }
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfc9f60} ({@code Java_zip_nebula_client_llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl}
     * @jniSymbol {@code llIIIllllIIIIllIIIlIIlllIlIIllIlIIllIIlllIIlIIIIIIIIlllIIIllIIll}
    */
    final native FigTreeHarvester.PrimaryPositionEntry selectFigStandPosition();

    void processTargetFallback() {
        List targetClusterLogs = this.getTargetClusterLogs();
        if (targetClusterLogs.isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: tree complete");
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            this.clearActiveTreeLogs();
        } else if (!this.matchesTreeArea("FINISH_REMAINING")) {
            switch(FigTreeHarvester.StateData.PRIMARY_COUNT_ARRAY[this.alternateNestedState.ordinal()]) {
                case 1:
                    if (!ForagingMacroFeature.INSTANCE.isReady()) {
                        ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: etherwarp disabled, trying axe throw");
                        ForagingAxeManager.INSTANCE.hasState();
                        this.alternateNestedState = FigTreeHarvester.PrimaryMode.AXE_THROW;
                        return;
                    }
                    this.processTargetExtended();
                    break;
                case 2:
                    if (!this.isState()) {
                        int idx;
                        label44: {
                            ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
                            if (targetCluster != null) {
                                List blocks = targetCluster.getBlocks();
                                if (blocks != null) {
                                    idx = blocks.size();
                                    break label44;
                                }
                            }
                            idx = 0;
                        }
                        int index = idx;
                        int index2 = index > 0 ? (int) ((double) (index - targetClusterLogs.size()) / (double) index * (double) 100) : 0;
                        ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: axe throw not allowed (chopped " + index2 + "%, threshold " + ForagingMacroFeature.INSTANCE.getFigAxeThrowThreshold() + "%)");
                        NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Waiting to throw the axe until " + ForagingMacroFeature.INSTANCE.getFigAxeThrowThreshold().intValue() + "% is chopped. This tree is at " + index2 + "%, so the last blocks may be skipped.");
                        this.alternateNestedState = FigTreeHarvester.PrimaryMode.GIVE_UP;
                        return;
                    }
                    this.releaseAttackKeys();
                    break;
                case 3:
                    ForagingMacroFeature.INSTANCE.applyLabel("FINISH_REMAINING: " + targetClusterLogs.size() + " blocks unreachable, abandoning");
                    this.skipCurrentTree("the remaining " + targetClusterLogs.size() + " blocks could not be reached");
                    this.clearActiveTreeLogs();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    void processTargetExtended() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            if (!EtherwarpExecutorTask.INSTANCE.isRunning()) {
                if (!HotbarSwapManager.INSTANCE.isState() && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()) {
                    if (this.enabled && this.secondaryBlockPos != null && MinecraftAccessor.getPlayer().blockPosition().getY() < this.secondaryBlockPos.getY()) {
                        int y = MinecraftAccessor.getPlayer().blockPosition().getY();
                        int y2 = this.secondaryBlockPos.getY();
                        int idx = this.cachedCount + 1;
                        int index = y2;
                        int index2 = y;
                        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: fell after landing (playerY=" + index2 + ", targetY=" + index + "), attempt " + idx + "/5");
                        BlockMiningController.INSTANCE.stopTask();
                        this.enabled = false;
                        this.alternateBlockPos = null;
                        ForagingMacroFeature.INSTANCE.getCache().put(this.secondaryBlockPos, Unit.INSTANCE);
                        this.secondaryBlockPos = null;
                        int index3 = this.cachedCount++;
                        if (this.cachedCount >= 5) {
                            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP -> AXE_THROW, too many failed attempts");
                            NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Could not stay on the etherwarp spot after several tries. Trying axe throw instead.");
                            ForagingAxeManager.INSTANCE.hasState();
                            this.alternateNestedState = FigTreeHarvester.PrimaryMode.AXE_THROW;
                        }
                    } else if (this.enabled && this.alternateBlockPos != null) {
                        if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(this.alternateBlockPos)) {
                            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: mining target " + this.alternateBlockPos + " no longer valid");
                            ForagingMacroFeature.INSTANCE.applyCollection(foragingTreeCluster.getPrimaryItemSet());
                            this.alternateBlockPos = null;
                        } else {
                            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
                            double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
                            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, this.alternateBlockPos, value, null, false, false, false, false, false, false, false, null, 2044, null) == null) {
                                BlockPos alternateBlockPos2 = this.alternateBlockPos;
                                ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: no rotation for " + alternateBlockPos2 + " (reach=" + value + "), skipping");
                                ForagingMacroFeature.INSTANCE.getCache().put(this.alternateBlockPos, Unit.INSTANCE);
                                this.alternateBlockPos = null;
                            } else {
                                BlockMiningController.INSTANCE.applyBlockPos(this.alternateBlockPos, this.getActiveWalkHandle());
                            }
                        }
                    } else {
                        if (this.enabled) {
                            this.alternateBlockPos = this.resolveBlockPosSecondary();
                            if (this.alternateBlockPos != null) {
                                ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: found mining target " + this.alternateBlockPos + " from standing on " + this.secondaryBlockPos);
                                foragingTreeCluster.getPrimaryItemSet().clear();
                                foragingTreeCluster.getPrimaryItemSet().addAll(TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, this.alternateBlockPos, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null));
                                return;
                            }
                            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: no mining targets from " + this.secondaryBlockPos + ", finding next etherwarp spot");
                            this.enabled = false;
                            this.secondaryBlockPos = null;
                        }
                        if (this.secondaryBlockPos == null) {
                            this.secondaryBlockPos = this.findBestRootBreakPos();
                            if (this.secondaryBlockPos == null) {
                                ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP -> AXE_THROW, no viable etherwarp targets remaining");
                                NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Could not find a safe etherwarp spot for this tree. Trying axe throw instead.");
                                ForagingAxeManager.INSTANCE.hasState();
                                this.alternateNestedState = FigTreeHarvester.PrimaryMode.AXE_THROW;
                                return;
                            }
                            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: next target = " + this.secondaryBlockPos);
                        }
                        this.ensureWalkStarted();
                        this.entryCache.put(this.secondaryBlockPos, Unit.INSTANCE);
                        EtherwarpExecutorTask.INSTANCE.handleBlockPosNow(this.secondaryBlockPos, new EtherwarpExecutorTask.EtherwarpSettings(new RotationSettings(ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), false, false, null, null, null, null, 126, null), true, ((Runnable) () -> FigTreeHarvester.processFigTreeHarvesterSecondary(this)), ((Runnable) () -> FigTreeHarvester.processFigTreeHarvesterAlternate(this))));
                    }
                }
            }
        }
    }

    BlockPos resolveBlockPos() {
        Object activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget == null) {
            return null;
        } else {
            ForagingTreeCluster foragingTreeCluster = ((ForagingTreeCluster) activeTreeTarget);
            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
            double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.5;
            Iterable itemSet2 = foragingTreeCluster.getItemSet();
            Collection list = new ArrayList();
            for (Object item : itemSet2) {
                BlockPos pos = (BlockPos) item;
                if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && pos.getY() <= this.count + 3) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            if (list2.isEmpty()) {
                return null;
            } else {
                Iterable iterable = list2;
                Collection list3 = new ArrayList();
                for (Object item2 : iterable) {
                    BlockPos pos2 = (BlockPos) item2;
                    if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                        list3.add(item2);
                    }
                }
                List list4 = (List) list3;
                if (list4.isEmpty()) {
                    return null;
                } else {
                    Iterable iterable2 = list4;
                    Iterator it = iterable2.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        Object obj = it.next();
                        if (!it.hasNext()) {
                            activeTreeTarget = obj;
                        } else {
                            BlockPos pos3 = (BlockPos) obj;
                            double value2 = (double) (Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos3), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary()) + (float) ((pos3.getY() - this.count) * 5)) + WorldUtils.horizontalBlockDistance(pos3, MinecraftAccessor.getPlayer().blockPosition()) * 3.0;
                            do {
                                Object item3 = it.next();
                                BlockPos pos4 = (BlockPos) item3;
                                double value3 = (double) (Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos4), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary()) + (float) ((pos4.getY() - this.count) * 5)) + WorldUtils.horizontalBlockDistance(pos4, MinecraftAccessor.getPlayer().blockPosition()) * 3.0;
                                if (Double.compare(value2, value3) > 0) {
                                    obj = item3;
                                    value2 = value3;
                                }
                            } while (it.hasNext());
                            activeTreeTarget = obj;
                        }
                        return (BlockPos)(activeTreeTarget);
                    }
                }
            }
        }
    }

    BlockPos resolveBlockPosPrimary() {
        Object activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget == null) {
            return null;
        } else {
            ForagingTreeCluster foragingTreeCluster = ((ForagingTreeCluster) activeTreeTarget);
            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
            double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
            Iterable itemSet2 = foragingTreeCluster.getItemSet();
            Collection list = new ArrayList();
            for (Object item : itemSet2) {
                BlockPos pos = (BlockPos) item;
                if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && !WorldUtils.getLoadedBlockState(pos).isAir() && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            if (list2.isEmpty()) {
                return null;
            } else {
                itemSet2 = list2;
                Iterator it = itemSet2.iterator();
                if (!it.hasNext()) {
                    activeTreeTarget = null;
                } else {
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        activeTreeTarget = obj;
                    } else {
                        BlockPos pos2 = (BlockPos) obj;
                        float amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos2), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                        do {
                            Object item2 = it.next();
                            BlockPos pos3 = (BlockPos) item2;
                            float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos3), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                            if (Float.compare(amount, amount2) > 0) {
                                obj = item2;
                                amount = amount2;
                            }
                        } while (it.hasNext());
                        activeTreeTarget = obj;
                    }
                }
                return (BlockPos)(activeTreeTarget);
            }
        }
    }

    List resolveItems() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget == null) {
            return CollectionsKt.emptyList();
        } else {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            Vec3 vec = MinecraftAccessor.getPlayer().position();
            Iterable itemSet2 = foragingTreeCluster.getItemSet();
            Collection list = new ArrayList();
            for (Object item : itemSet2) {
                BlockPos pos = (BlockPos) item;
                if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos) && !WorldUtils.getLoadedBlockState(pos).isAir() && WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), vec) <= 4.0 && ((Number) this.lookupMap.getOrDefault(pos, 0)).intValue() < 4) {
                    list.add(item);
                }
            }
            return (List) list;
        }
    }

    BlockPos resolveBlockPos(List list) {
        if (list.isEmpty()) {
            return null;
        } else {
            if (this.items.isEmpty()) {
                this.items = ForagingAxeManager.INSTANCE.resolveItems(MinecraftAccessor.getPlayer().position(), false);
            }
            ForagingAxeManager.HitPlan hitPlan = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, this.items, list, 0.0, 4, null);
            if (hitPlan != null) {
                return hitPlan.getBlock();
            } else {
                ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: no blocks reachable by simulated jump arc (candidates=" + list.size() + ")");
                return null;
            }
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfc9f60} ({@code Java_zip_nebula_client_llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl}
     * @jniSymbol {@code lIIllIllllllIlIllIIlIlIIIIlIllIllllllIIIIlIlIllIIIIllllIIllIlIll}
    */
    final native BlockPos findBestRootBreakPos();

    BlockPos resolveBlockPosSecondary() {
        Object activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget == null) {
            return null;
        } else {
            ForagingTreeCluster foragingTreeCluster = ((ForagingTreeCluster) activeTreeTarget);
            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
            double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
            if (this.secondaryBlockPos == null) {
                return null;
            } else {
                BlockPos secondaryBlockPos2 = this.secondaryBlockPos;
                Iterable itemSet2 = foragingTreeCluster.getItemSet();
                Collection list = new ArrayList();
                for (Object item : itemSet2) {
                    BlockPos pos = (BlockPos) item;
                    if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)) {
                        list.add(item);
                    }
                }
                itemSet2 = (List) list;
                list = new ArrayList();
                for (Object item2 : itemSet2) {
                    BlockPos pos2 = (BlockPos) item2;
                    if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                        list.add(item2);
                    }
                }
                List list2 = (List) list;
                if (list2.isEmpty()) {
                    return null;
                } else {
                    List list3 = TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, secondaryBlockPos2, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null);
                    Iterable iterable = list2;
                    Iterator it = iterable.iterator();
                    if (!it.hasNext()) {
                        activeTreeTarget = null;
                    } else {
                        Object obj = it.next();
                        if (!it.hasNext()) {
                            activeTreeTarget = obj;
                        } else {
                            BlockPos pos3 = (BlockPos) obj;
                            double value2 = list3.contains(pos3) ? 100.0 : 0.0;
                            float amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos3), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                            double distance2 = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(pos3));
                            double value3 = value2 + (double) amount * 3.0 - distance2 * 1.0;
                            do {
                                Object item3 = it.next();
                                BlockPos pos4 = (BlockPos) item3;
                                double value4 = list3.contains(pos4) ? 100.0 : 0.0;
                                float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos4), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
                                double distance3 = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(pos4));
                                double value5 = value4 + (double) amount2 * 3.0 - distance3 * 1.0;
                                if (Double.compare(value3, value5) > 0) {
                                    obj = item3;
                                    value3 = value5;
                                }
                            } while (it.hasNext());
                            activeTreeTarget = obj;
                        }
                    }
                    return (BlockPos)(activeTreeTarget);
                }
            }
        }
    }

    @Override
    public boolean hasAlternativeTree() {
        ForagingMacroFeature.INSTANCE.updateStateAux();
        List list = this.findCandidateClusters();
        if (list.isEmpty()) {
            return false;
        } else {
            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
            double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
            Vec3 vec = MinecraftAccessor.getPlayer().position();
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            int idx = 0;
            for (Object item : iterable) {
                ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree) item;
                Iterator it = mappedTree.getBlocks().iterator();
                if (!it.hasNext()) {
                    throw new NoSuchElementException();
                }
                BlockPos pos = (BlockPos) it.next();
                int index = 0;
                int y = pos.getY();
                while (it.hasNext()) {
                    BlockPos pos2 = (BlockPos) it.next();
                    index = pos2.getY();
                    if (y > index) {
                        y = index;
                    }
                }
                int index2 = y;
                Iterable blocks = mappedTree.getBlocks();
                Collection list3 = new ArrayList();
                for (Object item2 : blocks) {
                    BlockPos pos3 = (BlockPos) item2;
                    if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos3) && pos3.getY() <= index2 + 3) {
                        list3.add(item2);
                    }
                }
                List list4 = (List) list3;
                boolean flag;
                if (list4.isEmpty()) {
                    flag = false;
                } else if (this.hasValidStandSpot(mappedTree)) {
                    flag = false;
                } else {
                    label324: {
                        Iterable iterable2 = list4;
                        boolean matched;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            matched = false;
                        } else {
                            label322: {
                                for (Object item3 : iterable2) {
                                    BlockPos pos4 = (BlockPos) item3;
                                    if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos4, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                                        matched = true;
                                        break label322;
                                    }
                                }
                                matched = false;
                            }
                        }
                        if (!matched) {
                            Iterable iterable3 = list4;
                            boolean matched2;
                            if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                                matched2 = false;
                            } else {
                                Iterator it2 = iterable3.iterator();
                                matched2 = false;
                                while (it2.hasNext()) {
                                    Object obj = it2.next();
                                    BlockPos pos5 = (BlockPos) obj;
                                    if (WorldUtils.horizontalDistance(vec, WorldUtils.centerOf(pos5)) <= 3.0 && Math.abs((double) pos5.getY() - vec.y) <= 6.0) {
                                        matched2 = true;
                                        break;
                                    }
                                }
                            }
                            if (!matched2) {
                                flag = false;
                                break label324;
                            }
                        }
                        flag = true;
                    }
                }
                if (flag) {
                    list2.add(item);
                }
            }
            List list5 = (List) list2;
            if (list5.isEmpty()) {
                return false;
            } else {
                Iterable iterable4 = list5;
                Iterator it3 = iterable4.iterator();
                if (!it3.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    Object item5 = it3.next();
                    Object item6;
                    if (!it3.hasNext()) {
                        item6 = (ForagingMacroFeature) item5;
                    } else {
                        ForagingTreeScanner.MappedTree mappedTree2 = (ForagingTreeScanner.MappedTree) item5;
                        double value2;
                        if (mappedTree2.getGroundPositions().isEmpty()) {
                            value2 = vec.distanceToSqr(this.computeClusterCenter(mappedTree2));
                        } else {
                            Iterator it4 = mappedTree2.getGroundPositions().iterator();
                            if (!it4.hasNext()) {
                                throw new NoSuchElementException();
                            }
                            BlockPos pos6 = (BlockPos) it4.next();
                            double distSq = vec.distanceToSqr(WorldUtils.centerOf(pos6));
                            while (it4.hasNext()) {
                                BlockPos pos7 = (BlockPos) it4.next();
                                double distSq2 = vec.distanceToSqr(WorldUtils.centerOf(pos7));
                                distSq = Math.min(distSq, distSq2);
                            }
                            value2 = distSq;
                        }
                        double value3 = value2;
                        do {
                            Object item7 = it3.next();
                            ForagingTreeScanner.MappedTree mappedTree3 = (ForagingTreeScanner.MappedTree) item7;
                            double value4;
                            if (mappedTree3.getGroundPositions().isEmpty()) {
                                value4 = vec.distanceToSqr(this.computeClusterCenter(mappedTree3));
                            } else {
                                Iterator it5 = mappedTree3.getGroundPositions().iterator();
                                if (!it5.hasNext()) {
                                    throw new NoSuchElementException();
                                }
                                BlockPos pos8 = (BlockPos) it5.next();
                                double distSq3 = vec.distanceToSqr(WorldUtils.centerOf(pos8));
                                while (it5.hasNext()) {
                                    BlockPos pos9 = (BlockPos) it5.next();
                                    double distSq4 = vec.distanceToSqr(WorldUtils.centerOf(pos9));
                                    distSq3 = Math.min(distSq3, distSq4);
                                }
                                value4 = distSq3;
                            }
                            double value5 = value4;
                            if (Double.compare(value3, value5) > 0) {
                                item5 = item7;
                                value3 = value5;
                            }
                        } while (it3.hasNext());
                        item6 = (ForagingMacroFeature) item5;
                    }
                    ForagingTreeScanner.MappedTree mappedTree4 = (ForagingTreeScanner.MappedTree) item6;
                    ForagingTreeCluster foragingTreeCluster = this.selectTreeFromCluster(mappedTree4);
                    this.ensureWalkStarted();
                    ForagingAxeManager.INSTANCE.hasState();
                    Iterable itemSet2 = foragingTreeCluster.getItemSet();
                    Iterator it6 = itemSet2.iterator();
                    if (!it6.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        BlockPos pos10 = (BlockPos) it6.next();
                        int index3 = 0;
                        idx = pos10.getY();
                        while (it6.hasNext()) {
                            BlockPos pos11 = (BlockPos) it6.next();
                            index3 = pos11.getY();
                            if (idx > index3) {
                                idx = index3;
                            }
                        }
                        this.count = idx;
                        item6 = this.resolveBlockPos();
                        if (item6 == null) {
                            Iterable itemSet3 = foragingTreeCluster.getItemSet();
                            Collection list6 = new ArrayList();
                            int index4 = 0;
                            for (Object item4 : itemSet3) {
                                BlockPos pos12 = (BlockPos) item4;
                                if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos12)) {
                                    list6.add(item4);
                                }
                            }
                            Iterable iterable5 = (List) list6;
                            Iterator it7 = iterable5.iterator();
                            if (!it7.hasNext()) {
                                item6 = null;
                            } else {
                                Object item8 = it7.next();
                                if (!it7.hasNext()) {
                                    item6 = item8;
                                } else {
                                    BlockPos pos13 = (BlockPos) item8;
                                    index4 = pos13.getY();
                                    do {
                                        Object item9 = it7.next();
                                        BlockPos pos14 = (BlockPos) item9;
                                        int y2 = pos14.getY();
                                        if (index4 > y2) {
                                            item8 = item9;
                                            index4 = y2;
                                        }
                                    } while (it7.hasNext());
                                    item6 = item8;
                                }
                            }
                            item6 = (BlockPos) item6;
                        }
                        BlockPos pos15 = (BlockPos) item6;
                        if (pos15 == null) {
                            this.clearActiveTreeLogs();
                            return false;
                        } else {
                            this.processBlockPos(pos15);
                            this.blockPos = this.findNextReachableLog();
                            this.processFigPhase(FigTreeHarvester.Mode.MINE_ROOTS);
                            item6 = ForagingMacroFeature.INSTANCE;
                            String blockName = mappedTree4.getBlockName();
                            int count2 = foragingTreeCluster.getItemSet().size();
                            BlockPos blockPos2 = this.blockPos;
                            int index5 = count2;
                            String str = blockName;
                            ((ForagingMacroFeature)(item6)).applyLabel("Route: found nearby tree " + str + ", blocks=" + index5 + ", center=" + blockPos2 + " -> MINE_ROOTS");
                            return true;
                        }
                    }
                }
            }
        }
    }

    void processBlockPos(BlockPos pos) {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            foragingTreeCluster.setBlockPos(pos);
            foragingTreeCluster.getPrimaryItemSet().clear();
            foragingTreeCluster.getPrimaryItemSet().addAll(TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null));
        }
    }

    void processTargetInternal() {
        BlockPos pos;
        label42: {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (hitResult instanceof BlockHitResult) {
                BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null);
                BlockHitResult blockHitResult2 = blockHitResult.getType() == HitResult.Type.BLOCK ? blockHitResult : null;
                if (blockHitResult2 != null) {
                    pos = blockHitResult2.getBlockPos();
                    break label42;
                }
            }
            pos = null;
        }
        BlockPos pos2 = pos;
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        Set set = activeTreeTarget != null ? activeTreeTarget.getItemSet() : null;
        if (set == null) {
            set = SetsKt.emptySet();
        }
        if (CollectionsKt.contains(set, pos2)) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    boolean isState() {
        int idx = ForagingMacroFeature.INSTANCE.getFigAxeThrowThreshold().intValue();
        if (idx >= 100) {
            return false;
        } else {
            ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
            if (targetCluster == null) {
                return false;
            } else {
                ForagingTreeScanner.MappedTree mappedTree = targetCluster;
                int count2 = mappedTree.getBlocks().size();
                if (count2 == 0) {
                    return false;
                } else {
                    int count3 = this.getTargetClusterLogs().size();
                    int index = (int) ((double) (count2 - count3) / (double) count2 * (double) 100);
                    return index >= idx;
                }
            }
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfc9f60} ({@code Java_zip_nebula_client_llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl}
     * @jniSymbol {@code IlIllllIlIlllIllllllIlIlIIlIllIlllIllIlIlllIllIIIlIlIIlllIlIIIII}
    */
    final native boolean hasRemainingFigTargets();

    static final List resolveItems(List list, double doubleVal, Vec3 vec) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            Vec3 vec2 = WorldUtils.centerOf(pos);
            double value = RangesKt.coerceIn(vec2.y, vec.y + doubleVal, vec.y + doubleVal + 1.25);
            if (vec2.distanceToSqr(vec.x, value, vec.z) <= 24.010000000000005) {
                list2.add(item);
            }
        }
        return (List) list2;
    }

    public static final void processFigTreeHarvester(FigTreeHarvester figTreeHarvester) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        figTreeHarvester.primaryBlockPos = null;
        int idx = figTreeHarvester.primaryCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: arrived at walk target (" + figTreeHarvester.primaryCount + "/4)");
    }

    public static final Unit resolveFigTreeHarvester(FigTreeHarvester figTreeHarvester, String str) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        figTreeHarvester.primaryBlockPos = null;
        int idx = figTreeHarvester.primaryCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: pathfinding failed (" + figTreeHarvester.primaryCount + "/4)");
        return Unit.INSTANCE;
    }

    static final boolean isArmorStand(ArmorStand armorStand) {
        return armorStand.isInvisible();
    }

    static final boolean matchesArmorStand(ArmorStand armorStand) {
        return StringsKt.contains(armorStand.getDisplayName().getString(), ForagingMacroFeature.INSTANCE.getForagingBlock().getText(), true);
    }

    public static final void processFigTreeHarvesterPrimary(FigTreeHarvester figTreeHarvester) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (!figTreeHarvester.matchesTreeArea("CENTER_ON_TREE")) {
            ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING via pathfinding");
            figTreeHarvester.processTarget(FigTreeHarvester.Mode.MINE_ABOVE_STANDING);
        }
    }

    public static final Unit resolveFigTreeHarvester(FigTreeHarvester figTreeHarvester, Vec3 vec, String str) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        int idx = figTreeHarvester.fallbackCount++;
        if (figTreeHarvester.fallbackCount >= 5) {
            double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec);
            if (horizDist > 6.0) {
                ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE: pathfinding failed " + figTreeHarvester.fallbackCount + " times far from center, abandoning");
                figTreeHarvester.skipCurrentTree("it could not walk close enough to the center");
                figTreeHarvester.clearActiveTreeLogs();
            } else {
                ForagingMacroFeature.INSTANCE.applyLabel("CENTER_ON_TREE -> MINE_ABOVE_STANDING, pathfinding failed " + figTreeHarvester.fallbackCount + " times, proceeding");
                figTreeHarvester.processTarget(FigTreeHarvester.Mode.MINE_ABOVE_STANDING);
            }
        }
        return Unit.INSTANCE;
    }

    public static final void processBlockPos(BlockPos pos, FigTreeHarvester figTreeHarvester) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        ForagingMacroFeature.INSTANCE.applyLabel("REPOSITION -> MINE_ABOVE_STANDING, reached " + pos);
        figTreeHarvester.processTarget(FigTreeHarvester.Mode.MINE_ABOVE_STANDING);
    }

    public static final Unit resolveREPOSITIONPath(BlockPos pos, FigTreeHarvester figTreeHarvester, String str) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        ForagingMacroFeature.INSTANCE.applyLabel("REPOSITION: path to " + pos + " failed: " + str);
        figTreeHarvester.secondaryNestedState = null;
        return Unit.INSTANCE;
    }

    public static final void processFigTreeHarvesterSecondary(FigTreeHarvester figTreeHarvester) {
        EtherwarpExecutorTask.INSTANCE.stopTask();
        figTreeHarvester.enabled = true;
        ForagingAxeManager.INSTANCE.hasState();
        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: landed on " + figTreeHarvester.secondaryBlockPos + ", re-equipped axe");
    }

    public static final void processFigTreeHarvesterAlternate(FigTreeHarvester figTreeHarvester) {
        EtherwarpExecutorTask.INSTANCE.stopTask();
        int idx = figTreeHarvester.cachedCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP: failed to reach " + figTreeHarvester.secondaryBlockPos + ", attempt " + figTreeHarvester.cachedCount + "/5");
        if (figTreeHarvester.secondaryBlockPos != null) {
            BlockPos secondaryBlockPos2 = figTreeHarvester.secondaryBlockPos;
            ForagingMacroFeature.INSTANCE.getCache().put(secondaryBlockPos2, Unit.INSTANCE);
        }
        figTreeHarvester.secondaryBlockPos = null;
        figTreeHarvester.enabled = false;
        if (figTreeHarvester.cachedCount >= 5) {
            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP -> AXE_THROW, too many failed attempts");
            NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Could not etherwarp to this tree after several tries. Trying axe throw instead.");
            ForagingAxeManager.INSTANCE.hasState();
            figTreeHarvester.alternateNestedState = FigTreeHarvester.PrimaryMode.AXE_THROW;
        }
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        Set set = SetsKt.createSetBuilder();
        Set set2 = set;
        for (int i = -606; i < -595; i++) {
            for (int j = 106; j < 112; j++) {
                for (int k = 8; k < 18; k++) {
                    set2.add(new BlockPos(i, j, k));
                }
            }
        }
        primaryItemSet = SetsKt.build(set);
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfc9f60}
     * JNI Export: {@code Java_zip_nebula_client_llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl__00024obliqa}
     * Original Class: {@code zip/nebula/client/llIIlllIlllIlIIIIIllIIlIIllIlIIllllllllIlllIlIllIIIlIlIIlIlIllIl}
     */
    private static native void $obliqa();

    public static final class StateData {

        public static final int[] COUNT_ARRAY;

        public static final int[] PRIMARY_COUNT_ARRAY;

        static {
            int[] idxs = new int[FigTreeHarvester.Mode.values().length];
            try {
                idxs[FigTreeHarvester.Mode.APPROACH_ROOTS.ordinal()] = 1;
            } catch (NoSuchFieldError ex) {
            }
            try {
                idxs[FigTreeHarvester.Mode.MINE_ROOTS.ordinal()] = 2;
            } catch (NoSuchFieldError ex2) {
            }
            try {
                idxs[FigTreeHarvester.Mode.CENTER_ON_TREE.ordinal()] = 3;
            } catch (NoSuchFieldError ex3) {
            }
            try {
                idxs[FigTreeHarvester.Mode.MINE_ABOVE_STANDING.ordinal()] = 4;
            } catch (NoSuchFieldError ex4) {
            }
            try {
                idxs[FigTreeHarvester.Mode.JUMP_MINE.ordinal()] = 5;
            } catch (NoSuchFieldError ex5) {
            }
            try {
                idxs[FigTreeHarvester.Mode.REPOSITION.ordinal()] = 6;
            } catch (NoSuchFieldError ex6) {
            }
            try {
                idxs[FigTreeHarvester.Mode.FINISH_REMAINING.ordinal()] = 7;
            } catch (NoSuchFieldError ex7) {
            }
            COUNT_ARRAY = idxs;
            idxs = new int[FigTreeHarvester.PrimaryMode.values().length];
            try {
                idxs[FigTreeHarvester.PrimaryMode.ETHERWARP.ordinal()] = 1;
            } catch (NoSuchFieldError ex8) {
            }
            try {
                idxs[FigTreeHarvester.PrimaryMode.AXE_THROW.ordinal()] = 2;
            } catch (NoSuchFieldError ex9) {
            }
            try {
                idxs[FigTreeHarvester.PrimaryMode.GIVE_UP.ordinal()] = 3;
            } catch (NoSuchFieldError ex10) {
            }
            PRIMARY_COUNT_ARRAY = idxs;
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



    public static final class Holder implements Function1 {

        public static final FigTreeHarvester.Holder INSTANCE = new FigTreeHarvester.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static enum Mode {

        APPROACH_ROOTS,
        MINE_ROOTS,
        CENTER_ON_TREE,
        MINE_ABOVE_STANDING,
        JUMP_MINE,
        REPOSITION,
        FINISH_REMAINING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class PrimaryPositionEntry {

        public final BlockPos blockPos;

        public final int count;

        public final Vec3 position;

        public PrimaryPositionEntry(BlockPos blockPos2, int count2, Vec3 position2) {
            this.blockPos = blockPos2;
            this.count = count2;
            this.position = position2;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final int getCount() {
            return this.count;
        }

        public final Vec3 getPosition() {
            return this.position;
        }
    }

    public static final class SecondaryPositionEntry {

        public final BlockPos blockPos;

        public final Vec3 position;

        public final List items;

        public SecondaryPositionEntry(BlockPos blockPos2, Vec3 position2, List items2) {
            this.blockPos = blockPos2;
            this.position = position2;
            this.items = items2;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final List getItems() {
            return this.items;
        }
    }

    public static enum PrimaryMode {

        ETHERWARP, AXE_THROW, GIVE_UP;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }





}
