package zip.nebula.client.feature.mining.vein.solver;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.ActiveBlockAimTarget;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.PlannedBlockBreak;
import zip.nebula.client.feature.mining.core.MiningAimEvaluator;
import zip.nebula.client.feature.mining.core.MiningNavigationGrid;
import zip.nebula.client.feature.mining.core.MiningSessionController;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.OreKind;
import zip.nebula.client.feature.mining.core.OreNode;
import zip.nebula.client.feature.mining.core.PackedMiningPos;
import zip.nebula.client.feature.mining.vein.route.VeinPlanStopReason;
public final class SiteMiningSession implements MiningSessionController {


    public final String label;

    public final MacroTravelSettings macroTravel;

    public final Boolean flag;

    public final long timestamp;

    public final Function2 function;

    public final Function2 functionPrimary;

    public final Function1 functionSecondary;

    public final Function0 functionFallback;

    public final Function1 functionExtra;

    public final Function1 functionAux;

    public final Function0 functionNext;

    public final MiningVeinGraph context;

    public final VeinMapIndex veinMapIndex;

    public final VeinMapPersistence veinMapPersistence;

    public final VeinLineOfSightCache veinLineOfSightCache;

    public final VeinAnchorPlanner veinAnchorPlanner;

    public final SlayerFootworkController footworkTookTheKeys;

    public int tickCounter;

    public int count;

    public Level level;

    public Integer index;

    public SiteMiningSession.DataHolderSecondary dataHolderSecondary;

    public SiteMiningSession.BlockPosHolder blockPosHolder;

    public List items;

    public SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder;

    public MiningNavigationGrid contextPrimary;

    public Vec3 vec;

    public BlockPos blockPos;

    public int countPrimary;

    public List itemsPrimary;

    public VeinBreakSample veinBreakSample;

    public VeinBreakSample veinBreakSamplePrimary;

    public Vec3 vecPrimary;

    public MiningAimEvaluator.VecHolder vecTask;

    public double distance;

    public int countSecondary;

    public double distancePrimary;

    public RotationHandle contextSecondary;

    public Pair pair;

    public int countFallback;

    public boolean enabled;

    public Job activeJob;

    public int tickCounterPrimary;

    public int countExtra;

    public Job activeJobPrimary;

    public Job activeJobSecondary;

    public int tickCounterSecondary;

    public int countAux;

    public SiteMiningSession.DataHolderFallback dataHolderFallback;

    public boolean enabledPrimary;

    public boolean enabledSecondary;

    public boolean enabledFallback;

    public SiteMiningSession.ItemSetHolder itemSetHolder;

    public SiteMiningSession.DataHolderPrimary dataHolderPrimary;

    public boolean enabledExtra;

    public BlockPos blockPosPrimary;

    public Pair pairPrimary;

    public int countNext;

    public Vec3 vecSecondary;

    public Set itemSet;

    public int countAlt;

    public boolean enabledAux;

    public final ArrayList entries;

    public final HashMap cacheMap;

    public final HashMap cacheMapPrimary;

    public final HashSet seenSet;

    public final HashMap cacheMapSecondary;

    public final com.github.benmanes.caffeine.cache.Cache cache;

    public Pair pairSecondary;

    public boolean enabledNext;

    public int tickCounterFallback;

    public boolean enabledAlt;

    public static final int COUNT;

    public static int countActive;

    void applyDataHolderSecondary(SiteMiningSession.DataHolderSecondary dataHolderSecondary2, int idx) {
        SiteMiningSessionHelpers.applyDataHolderSecondary(this, dataHolderSecondary2, idx);
    }

    public static final Unit onCount(int idx, SiteMiningSession siteMiningSession, VeinAnchorPlanner.Contract.DataHolderHolderPrimary dataHolderHolderPrimary, SiteMiningSession.DataHolder dataHolder) {
        return SiteMiningSessionHelpers.onCount(idx, siteMiningSession, dataHolderHolderPrimary, dataHolder);
    }

    public static final void processSiteMiningSession(SiteMiningSession siteMiningSession, BlockPos pos) {
        siteMiningSession.applyBlockPosFallback(pos);
    }

    @Override
    public void advanceMiningCycle() {
        this.updateStateActive();
        this.updateStateFinal();
    }

    void updateState() {
        SiteMiningSessionTasks.updateState(this);
    }

    void updateStatePrimary() {
        SiteMiningSessionHelpers.updateStatePrimary(this);
    }

    @Override
    public boolean hasClearLineOfSight(Vec3 vec2, Vec3 vec3) {
        return SiteMiningSessionHelpers.hasClearLineOfSight(this, vec2, vec3);
    }

    boolean canHandleDataHolderFallback(SiteMiningSession.DataHolderFallback dataHolderFallback2) {
        return SiteMiningSessionHelpers.canHandleDataHolderFallback(this, dataHolderFallback2);
    }

    void applyVeinBreakSample(VeinBreakSample veinBreakSample2, List list) {
        SiteMiningSessionTasks.applyVeinBreakSample(this, veinBreakSample2, list);
    }

    boolean canHandleBlockPos(BlockPos pos, Vec3 vec2, List list, Set set) {
        return SiteMiningSessionTasks.canHandleBlockPos(this, pos, vec2, list, set);
    }

    @Override
    public boolean isActivelyMining() {
        return this.blockPosHolder != null || !this.getQueuedTargets().isEmpty();
    }

    public static final SiteMiningSession.DataHolderSecondary computeDataHolderSecondary(SiteMiningSession siteMiningSession) {
        return siteMiningSession.dataHolderSecondary;
    }

    void applyBlockPos(BlockPos pos) {
        this.updateStateDeferred();
        this.blockPosHolder = new SiteMiningSession.BlockPosHolder(pos, WorldUtils.centerOf(pos), null, false);
        WalkSettings walkSettings = new WalkSettings(this.flag);
        Runnable task = () -> SiteMiningSession.processSiteMiningSessionFallback(this, pos);
        this.applyBlockPos(pos, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> SiteMiningSession.onSiteMiningSession(this, pos, (java.lang.String) str)), 10.0, walkSettings));
    }

    List resolveItemsForContext(MiningSite miningSite, boolean flag2) {
        return SiteMiningSessionHelpers.resolveItemsForContext(this, miningSite, flag2);
    }

    double getDistance() {
        return (double) MiningStatsFetcher.INSTANCE.getCountSecondary() / 100.0;
    }

    Job resolveActiveJobForVec(Vec3 vec2, List list, Vec3 vec3, BlockPos pos2, BlockPos pos3, boolean flag2, Vec3 vec4, boolean flag3, boolean flag4, Function1 callback) {
        return SiteMiningSessionTasks.resolveActiveJobForVec(this, vec2, list, vec3, pos2, pos3, flag2, vec4, flag3, flag4, callback);
    }

    boolean isReady() {
        return ((BlockMiningController.MiningSettings) this.functionFallback.invoke()).isSneak();
    }

    public static final BlockPos computeBlockPos(SiteMiningSession siteMiningSession) {
        return siteMiningSession.getBlockPos();
    }

    @Override
    public void setPaused(boolean enabledAux2) {
        if (enabledAux2 && !this.enabledAux) {
            this.enabled = true;
            this.enabledNext = false;
            this.pairSecondary = null;
        }
        this.enabledAux = enabledAux2;
    }

    public static final boolean matchesSiteMiningSession(SiteMiningSession siteMiningSession, SiteMiningSession.ItemSetHolderHolder itemSetHolderHolder) {
        return itemSetHolderHolder.getCount() <= siteMiningSession.tickCounter;
    }

    boolean canHandleBlockPos(BlockPos pos) {
        return this.context.isBlockActiveAt(pos, (long) this.tickCounter) && (Boolean) this.function.invoke(pos, WorldUtils.getBlockStateOrCached(pos)) && this.cache.getIfPresent(pos) == null;
    }

    public static final AABB resolveBoundsForFunction(Function2 block, Object obj, Object obj2) {
        return (AABB) block.invoke(obj, obj2);
    }

    void updateStateSecondary() {
        SiteMiningSessionHelpers.updateStateSecondary(this);
    }

    public static int getCountActive() {
        return countActive;
    }

    public static final VeinLineOfSightCache computeVeinLineOfSightCache(SiteMiningSession siteMiningSession) {
        return siteMiningSession.veinLineOfSightCache;
    }

    public final void updateStateFallback() {
        if (!this.itemSet.isEmpty()) {
            this.context.flushFlaggedBlocks();
            this.itemSet = SetsKt.emptySet();
            this.countAlt = Integer.MIN_VALUE;
            this.enabled = true;
            NebulaChatLogger.logText(this.label, "The ability did not go off, blast mark released");
        }
    }

    @Override
    public BlockPos getCurrentTargetBlock() {
        if (this.veinBreakSampleHolder != null) {
            VeinBreakSample veinBreakSample2 = this.veinBreakSampleHolder.getVeinBreakSample();
            if (veinBreakSample2 != null) {
                return veinBreakSample2.getBlockPos();
            }
        }
        return null;
    }

    @Override
    public ActiveBlockAimTarget getActiveBlockTarget() {
        if (this.blockPosHolder != null) {
            SiteMiningSession.DataHolderFallback dataHolderFallback2 = this.blockPosHolder.getDataHolderFallback();
            if (dataHolderFallback2 != null) {
                SiteMiningSession.DataHolderFallback dataHolderFallback3 = dataHolderFallback2;
                return new ActiveBlockAimTarget(((VeinBreakSample) CollectionsKt.first(dataHolderFallback3.getItems())).getBlockPosPrimary(), ((VeinBreakSample) CollectionsKt.first(dataHolderFallback3.getItems())).getVecPrimary(), ((VeinBreakSample) CollectionsKt.first(dataHolderFallback3.getItems())).getVecSecondary(), dataHolderFallback3.getContext().getDataHolder().getItems(), dataHolderFallback3.getContext().getDistance(), dataHolderFallback3.getContext().getDistance());
            }
        }
        return null;
    }

    @Override
    public boolean isAimedAtTarget(Rotation rotation) {
        return SiteMiningSessionHelpers.isAimedAtTarget(this, rotation);
    }

    double getDistancePrimary() {
        return Math.min(((BlockMiningController.MiningSettings) this.functionFallback.invoke()).getReach(), 4.5);
    }

    public static final boolean matchesDataHolderPrimary(SiteMiningSession.DataHolderPrimary dataHolderPrimary2, SiteMiningSession siteMiningSession, double doubleVal, MiningSite miningSite) {
        return dataHolderPrimary2 == null && siteMiningSession.canHandleContext(miningSite, doubleVal);
    }

    @Override
    public PlannedBlockBreak getNextPlannedBlock() {
        VeinBreakSample veinBreakSample2 = (VeinBreakSample) CollectionsKt.firstOrNull(this.items);
        if (veinBreakSample2 != null) {
            VeinBreakSample veinBreakSample3 = veinBreakSample2;
            veinBreakSample2 = this.vecPrimary == null ? veinBreakSample3 : null;
            if ((this.vecPrimary == null ? veinBreakSample3 : null) != null) {
                VeinBreakSample veinBreakSample4 = veinBreakSample2;
                return new PlannedBlockBreak(veinBreakSample4.getBlockPos(), veinBreakSample4.getVec(), false, veinBreakSample4.getBlockPosPrimary(), veinBreakSample4.getVecPrimary(), veinBreakSample4.getVecSecondary(), veinBreakSample4.getTimestamp(), veinBreakSample4.getTimestampPrimary(), veinBreakSample4.getItems(), this.items.size(), false);
            }
        }
        return null;
    }

    public static final VeinMapIndex computeVeinMapIndex(SiteMiningSession siteMiningSession) {
        return siteMiningSession.veinMapIndex;
    }

    SiteMiningSession.ItemSetHolder computeItemSetHolder(MiningSite miningSite) {
        Iterable anchors = miningSite.getAnchors();
        Collection set = new HashSet();
        for (Object item : anchors) {
            VeinStandSpot veinStandSpot = (VeinStandSpot) item;
            set.add(veinStandSpot.getBlockPos());
        }
        Set set2 = (Set) set;
        Set set3 = CollectionsKt.toHashSet(miningSite.getBlockPositions());
        Set set4 = set2;
        return new SiteMiningSession.ItemSetHolder(set4, set3);
    }

    void updateStateExtra() {
        SiteMiningSessionTasks.updateStateExtra(this);
    }

    public static final Function1 computeFunction(SiteMiningSession siteMiningSession) {
        return siteMiningSession.functionSecondary;
    }

    void updateStateAux() {
        SiteMiningSessionTasks.updateStateAux(this);
    }

    public static final Unit onSiteMiningSession(SiteMiningSession siteMiningSession, List list) {
        for (MiningSite miningSite : ((Iterable<MiningSite>)(list))) {
            siteMiningSession.applyContext(miningSite, "no walk reaches it", true);
        }
        return Unit.INSTANCE;
    }

    void handleMoved(Double doubleVal) {
        if (doubleVal != null && doubleVal > 1.0) {
            NebulaChatLogger.logText(this.label, "Moved " + NebulaRuntime.computeDistance(doubleVal, 1) + " blocks, planning again from here");
        }
        this.resetStatePrimary();
        this.veinBreakSamplePrimary = null;
        this.pairPrimary = null;
        this.countSecondary = this.tickCounter;
        this.distancePrimary = Double.MAX_VALUE;
        this.enabledExtra = true;
        this.enabled = true;
    }

    public static final Sequence resolveSequenceForContext(VeinCluster veinCluster) {
        return CollectionsKt.asSequence(veinCluster.getNodes());
    }

    void resetState() {
        this.seenSet.clear();
        for (MiningBlock miningBlock : ((Iterable<MiningBlock>)(SetsKt.plus(MiningBlockPresets.Glacite.INSTANCE.getPureDiamondPreset(), MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset())))) {
            for (Block block : ((Iterable<Block>)(miningBlock.getBlocks()))) {
                for (BlockState getPossibleState : block.getStateDefinition().getPossibleStates()) {
                    this.resolveOreKindForBlockState(getPossibleState);
                }
            }
        }
        this.veinMapPersistence.resetState(((kotlin.jvm.functions.Function1) (_a0) -> SiteMiningSession.computeOreKind((SiteMiningSession) (this), ((BlockState) _a0))));
        this.dataHolderPrimary = null;
        this.index = this.tickCounter;
    }

    public static final void processSiteMiningSessionPrimary(SiteMiningSession siteMiningSession, BlockPos pos) {
        siteMiningSession.applyBlockPosSecondary(pos);
    }

    @Override
    public void blacklistBrokenBlocks(VeinBreakBatch veinBreakBatch) {
        this.context.markBlocksFlagged(veinBreakBatch.getBrokenPositions(), (long) (this.tickCounter + 60));
        this.itemSet = SetsKt.plus(this.itemSet, veinBreakBatch.getBrokenPositions());
        this.countAlt = this.tickCounter + 60;
        this.enabled = true;
        NebulaChatLogger.logText(this.label, "Blast mark on " + veinBreakBatch.getBrokenPositions().size() + " blocks around " + veinBreakBatch.getAnchorPos().toShortString() + " for 3 s");
    }

    void updateStateNext() {
        SiteMiningSessionTasks.updateStateNext(this);
    }

    public static final void processSiteMiningSessionAlt(SiteMiningSession siteMiningSession, VeinBreakSample veinBreakSample2) {
        siteMiningSession.applyBlockPosSecondary(veinBreakSample2.getBlockPosPrimary());
    }

    BlockPos getBlockPos() {
        return SiteMiningSessionTasks.getBlockPos(this);
    }

    HashSet getSeenSet() {
        return SiteMiningSessionHelpers.getSeenSet(this);
    }

    public static final Unit onCountAlt(int idx, SiteMiningSession siteMiningSession, ClientLevel level2, VeinAnchorPlanner.Contract contract) {
        if (idx == siteMiningSession.tickCounterSecondary && MinecraftAccessor.getLevel() == level2) {
            siteMiningSession.applyAsideOption(contract, idx);
        }
        return Unit.INSTANCE;
    }

    void applyBlockPosPrimary(BlockPos pos) {
        SiteMiningSessionHelpers.applyBlockPosPrimary(this, pos);
    }

    public static final boolean matchesDataHolderPrimaryAlt(SiteMiningSession.DataHolderPrimary dataHolderPrimary2, SiteMiningSession siteMiningSession, SiteMiningSession.ItemSetHolder itemSetHolder2, MiningSite miningSite) {
        boolean matched;
        if (dataHolderPrimary2 != null) {
            matched = !siteMiningSession.canHandleContextAlt(miningSite, dataHolderPrimary2.getItemSetHolder());
        } else if (itemSetHolder2 != null) {
            matched = siteMiningSession.canHandleContextAlt(miningSite, itemSetHolder2);
        } else {
            matched = false;
        }
        return matched || siteMiningSession.canHandleContext(miningSite);
    }

    void applyAsideOption(VeinAnchorPlanner.Contract contract, int idx) {
        SiteMiningSessionTasks.applyAsideOption(this, contract, idx);
    }

    public static final Pair computePair(SiteMiningSession siteMiningSession, PlayerPhysicsSimulator playerPhysicsSimulator, MiningAimEvaluator.VecHolder vecHolder) {
        if (vecHolder != null) {
            MiningAimEvaluator.VecHolder vecHolder2 = siteMiningSession.tickCounter < vecHolder.getCount() ? vecHolder : null;
            if (vecHolder2 != null) {
                MiningAimEvaluator.VecHolder vecHolder3 = vecHolder2;
                return MiningAimEvaluator.INSTANCE.resolvePairForPosition(playerPhysicsSimulator, vecHolder3.getVec(), siteMiningSession.distance, vecHolder3.isEnabled());
            }
        }
        return null;
    }

    double getDistanceSecondary() {
        return (double) MinecraftAccessor.getPlayer().getEyeHeight(this.isReady() ? Pose.CROUCHING : Pose.STANDING);
    }

    void applyDataHolderSecondary(SiteMiningSession.DataHolderSecondary dataHolderSecondary2, String str, SiteMiningSession.AsideOption asideOption) {
        SiteMiningSessionTasks.applyDataHolderSecondary(this, dataHolderSecondary2, str, asideOption);
    }

    OreKind resolveOreKindForBlockState(BlockState blockState) {
        if (!(Boolean) this.functionExtra.invoke(blockState)) {
            return null;
        } else {
            OreKind oreKind = MiningVeinSiteEvaluator.INSTANCE.classifyOreBlock(blockState);
            if (oreKind != null) {
                OreKind oreKind2 = oreKind;
                oreKind = oreKind2.isLeavesBedrock() ? oreKind2 : null;
                if (oreKind != null) {
                    OreKind oreKind3 = oreKind;
                    this.seenSet.add(oreKind3.getFamily());
                    return oreKind3;
                }
            }
            return null;
        }
    }

    public static final boolean matchesSiteMiningSession(SiteMiningSession siteMiningSession, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, SiteMiningSession.ItemSetHolderHolder itemSetHolderHolder) {
        return siteMiningSession.canHandleContextAlt(dataHolderSecondary2.getContext(), itemSetHolderHolder.getItemSetHolder());
    }

    public static final boolean matchesFunction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    Vec3 transformVec(Vec3 vec2, List list) {
        return SiteMiningSessionTasks.transformVec(this, vec2, list);
    }

    void updateStateAlt() {
        if (!this.itemSet.isEmpty() && this.tickCounter >= this.countAlt) {
            this.context.flushFlaggedBlocks();
            this.itemSet = SetsKt.emptySet();
            this.enabled = true;
            NebulaChatLogger.logText(this.label, "Blast mark expired");
        }
        final kotlin.jvm.functions.Function1 captured3 = itemSetHolderHolder -> SiteMiningSession.matchesSiteMiningSession(this, (SiteMiningSession.ItemSetHolderHolder) itemSetHolderHolder);
        this.cacheMap.values().removeIf(((java.util.function.Predicate) arg -> SiteMiningSession.matchesFunctionFallback(captured3, arg)));
        final kotlin.jvm.functions.Function1 captured4 = itemSetHolderHolderPrimary -> SiteMiningSession.matchesSiteMiningSessionAlt(this, (SiteMiningSession.ItemSetHolderHolderPrimary) itemSetHolderHolderPrimary);
        this.entries.removeIf(((java.util.function.Predicate) arg -> SiteMiningSession.matchesFunctionSecondary(captured4, arg)));
    }

    void updateStateActive() {
        SiteMiningSessionTasks.updateStateActive(this);
    }

    @Override
    public void cancelActiveRotation() {
        if (this.contextSecondary != null) {
            this.contextSecondary.processTarget();
        }
        this.contextSecondary = null;
        this.pair = null;
    }

    @Override
    public Pair getPendingRecoveryPair() {
        return this.pairSecondary;
    }

    void applyDataHolderPrimary(SiteMiningSession.DataHolderPrimary dataHolderPrimary2, String str) {
        this.dataHolderPrimary = null;
        this.applyContext(dataHolderPrimary2.getContext(), "no pick left (" + str + ")", false);
    }

    @Override
    public SlayerFootworkController getMovementState() {
        return this.footworkTookTheKeys;
    }

    @Override
    public List getPlannedBlockPositions() {
        Collection collection = CollectionsKt.listOfNotNull(this.getCurrentTargetBlock());
        Iterable items2 = this.items;
        Collection collection2 = collection;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
        for (Object item : items2) {
            VeinBreakSample veinBreakSample2 = (VeinBreakSample) item;
            list.add(veinBreakSample2.getBlockPos());
        }
        return CollectionsKt.plus(collection2, (List) list);
    }

    boolean canHandleContext(MiningSite miningSite, double doubleVal) {
        int idx = 0;
        int index2 = 0;
        for (BlockPos pos : ((Iterable<BlockPos>)(miningSite.getBlockPositions()))) {
            OreNode block = this.context.getBlock(pos);
            VeinBlockState veinBlockState = block != null ? block.getState() : null;
            if (veinBlockState == VeinBlockState.GONE) {
                idx++;
            }
            if (veinBlockState == VeinBlockState.GONE || veinBlockState == VeinBlockState.LIVE) {
                index2++;
            }
        }
        return index2 > 0 && (double) idx * 100.0 > doubleVal * (double) index2;
    }

    public static final void processSiteMiningSessionExtra(SiteMiningSession siteMiningSession, Collection collection) {
        siteMiningSession.applyCollection(collection);
    }

    public static final boolean matchesContext(BrokenBlockTracker brokenBlockTracker, SiteMiningSession siteMiningSession, BlockPos pos, BlockState blockState) {
        return !brokenBlockTracker.isBroken(pos) && (Boolean) siteMiningSession.functionPrimary.invoke(pos, blockState);
    }

    public static final boolean matchesSiteMiningSessionAlt(SiteMiningSession siteMiningSession, BrokenBlockTracker brokenBlockTracker, OreNode oreNode) {
        return oreNode.getState() == VeinBlockState.UNKNOWN && siteMiningSession.seenSet.contains(oreNode.getOreKind().getFamily()) && !brokenBlockTracker.isBroken(oreNode.getBlockPos()) && (Boolean) siteMiningSession.functionAux.invoke(oreNode.getBlockPos());
    }

    public static void setCountActive(int idx) {
        countActive = idx;
    }

    void applyContext(VeinAnchorPlanner.Contract.DataHolderHolderPrimary dataHolderHolderPrimary, int idx) {
        SiteMiningSessionHelpers.applyContext(this, dataHolderHolderPrimary, idx);
    }

    public static final AABB transformBounds(AABB bounds, AABB bounds2) {
        return bounds2.setMinY(Math.min(bounds.minY, bounds2.minY)).setMaxY(Math.max(bounds.maxY, bounds2.maxY));
    }

    public static final boolean matchesFunctionPrimary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    boolean canHandleDataHolderSecondary(SiteMiningSession.DataHolderSecondary dataHolderSecondary2, BlockPos pos) {
        return !dataHolderSecondary2.getSeenSet().contains(pos) && this.canHandleBlockPos(pos);
    }

    public static void processSiteMiningSession(SiteMiningSession siteMiningSession, VeinBreakSample veinBreakSample2, List list, int idx, Object obj) {
        if ((idx & 2) != 0) {
            list = null;
        }
        siteMiningSession.applyVeinBreakSample(veinBreakSample2, list);
    }

    public static final boolean matchesFunctionSecondary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    List resolveItemsForContextPrimary(MiningSite miningSite, boolean flag2) {
        return SiteMiningSessionHelpers.resolveItemsForContextPrimary(this, miningSite, flag2);
    }

    double resolveDistanceForVec(Vec3 vec2, List list) {
        return SiteMiningSessionTasks.resolveDistanceForVec(this, vec2, list);
    }

    public static final void processSiteMiningSessionSecondary(SiteMiningSession siteMiningSession, Job job) {
        siteMiningSession.activeJobPrimary = job;
    }

    void applyDataHolderSecondaryAlt(SiteMiningSession.DataHolderSecondary dataHolderSecondary2, SiteMiningSession.DataHolder dataHolder) {
        SiteMiningSessionTasks.applyDataHolderSecondaryAlt(this, dataHolderSecondary2, dataHolder);
    }

    boolean isReadyPrimary() {
        return this.isReady() && (this.veinBreakSampleHolder != null || this.enabledSecondary && !this.enabledFallback);
    }

    void updateStateCached() {
        SiteMiningSessionHelpers.updateStateCached(this);
    }

    void updateStatePending() {
        SiteMiningSessionTasks.updateStatePending(this);
    }

    public static final boolean matchesFunctionFallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final void processSiteMiningSessionSecondaryAlt(SiteMiningSession siteMiningSession, BlockPos pos) {
        siteMiningSession.applyBlockPosPrimary(pos);
    }

    public final void updateStateCurrent() {
        this.onBlockBrokenTick();
        this.veinMapPersistence.updateStateExtra();
    }

    void updateStateInitial() {
        SiteMiningSessionTasks.updateStateInitial(this);
    }

    void updateStateFinal() {
        boolean matched = this.countFallback != this.tickCounter && this.blockPosHolder == null && this.vecPrimary == null && this.getQueuedTargets().isEmpty() && this.veinBreakSamplePrimary != null && this.veinBreakSamplePrimary == CollectionsKt.firstOrNull(this.items);
        if (this.veinBreakSampleHolder == null && !matched && !BlockMiningController.INSTANCE.isRunning()) {
            BlockMiningController.INSTANCE.updateState();
        }
    }

    BlockPos resolveBlockPosForVec(Vec3 vec2) {
        return BlockPos.containing(vec2.x, vec2.y - 0.01, vec2.z);
    }

    Set resolveItemSetForContext(MiningSite miningSite) {
        Iterable entries2 = this.cacheMap.entrySet();
        Collection list = new ArrayList();
        for (Object item : entries2) {
            Entry entry = (Entry) item;
            SiteMiningSession.ItemSetHolderHolder value = (SiteMiningSession.ItemSetHolderHolder) entry.getValue();
            if (this.canHandleContextAlt(miningSite, value.getItemSetHolder())) {
                list.add(item);
            }
        }
        entries2 = (List) list;
        Collection set = new HashSet();
        for (Object item2 : entries2) {
            Entry entry2 = (Entry) item2;
            set.add((BlockPos) entry2.getKey());
        }
        return (Set) set;
    }

    public static final CharSequence resolveTextForDataHolder(VeinAnchorPlanner.DataHolder dataHolder) {
        return dataHolder.getItems().size() + " at " + MathKt.roundToInt(dataHolder.getDistance());
    }

    @Override
    public void returnToAnchor(BlockPos pos) {
        this.getMovementState().processTarget();
        this.updateStateCached();
        this.dataHolderPrimary = null;
        NebulaChatLogger.logText(this.label, "Going back to " + pos.toShortString() + ", where it was mining");
        this.blockPosHolder = new SiteMiningSession.BlockPosHolder(pos, WorldUtils.topCenterOf(pos), null, true);
        WalkSettings walkSettings = new WalkSettings(this.flag);
        Runnable task = () -> SiteMiningSession.processSiteMiningSessionPrimary(this, pos);
        this.applyBlockPos(pos, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> SiteMiningSession.onSiteMiningSessionPrimary(this, pos, (java.lang.String) str)), 2.0, walkSettings));
    }

    @Override
    public Vec3 getCurrentAimPoint() {
        if (this.blockPosHolder != null) {
            SiteMiningSession.BlockPosHolder blockPosHolder2 = this.blockPosHolder;
            SiteMiningSession.BlockPosHolder blockPosHolder3 = blockPosHolder2.getDataHolderFallback() != null ? blockPosHolder2 : null;
            if (blockPosHolder3 != null) {
                SiteMiningSession.BlockPosHolder blockPosHolder4 = blockPosHolder3;
                Vec3 vec2 = MinecraftAccessor.getPlayer().position();
                double distance2 = vec2.distanceTo(blockPosHolder4.getVec());
                if (!(3.0 <= distance2) || (!(distance2 <= 8.0))) {
                    return null;
                }
                Vec3 vec3 = new Vec3(blockPosHolder4.getVec().x - vec2.x, 0.0, blockPosHolder4.getVec().z - vec2.z);
                return vec3.length() < 0.5 ? null : vec3.normalize();
            }
        }
        return null;
    }

    List resolveItemsForVec(Vec3 vec2, double doubleVal) {
        AABB bounds = new AABB(vec2, vec2).inflate(doubleVal);
        Iterable values = this.cacheMapSecondary.values();
        Collection list = new ArrayList();
        for (Object item : values) {
            AABB bounds2 = (AABB) item;
            if (bounds2.intersects(bounds)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    @Override
    public void tickMining() {
        this.updateStateScoped();
        this.updateState();
        if (!this.veinMapPersistence.isEnabledPrimary()) {
            this.resetState();
        }
        this.countFallback = this.tickCounter;
        this.pair = null;
        this.updateStateFinal();
        if (this.blockPosHolder == null) {
            this.vecTask = null;
            this.countSecondary = this.tickCounter;
            this.getMovementState().setStateValue(new WalkPathExecutor.Controls(this.isReadyPrimary()));
        }
    }

    public static final OreKind computeOreKind(SiteMiningSession siteMiningSession, BlockState blockState) {
        return siteMiningSession.resolveOreKindForBlockState(blockState);
    }

    void updateStateLocal() {
        SiteMiningSessionTasks.updateStateLocal(this);
    }

    void updateStateShared() {
        if (this.veinBreakSampleHolder != null) {
            SiteMiningSession.VeinBreakSampleHolder veinBreakSampleHolder2 = this.veinBreakSampleHolder;
            this.veinBreakSampleHolder = null;
            if (Objects.equals(BlockMiningController.INSTANCE.getBlockPos(), veinBreakSampleHolder2.getVeinBreakSample().getBlockPos())) {
                BlockMiningController.INSTANCE.updateState();
                BlockMiningController.INSTANCE.stopTask();
            }
        }
    }

    double resolveDistanceForVec(Vec3 vec2, Vec3 vec3, Vec3 vec4) {
        Vec3 vec5 = vec4.subtract(vec3);
        double value = RangesKt.coerceIn(vec2.subtract(vec3).dot(vec5) / RangesKt.coerceAtLeast(vec5.lengthSqr(), 1.0E-9), 0.0, 1.0);
        return vec2.distanceTo(vec3.add(vec5.scale(value)));
    }

    public SiteMiningSession(String str, MacroTravelSettings macroTravelSettings, Boolean boolVal, long longVal, Function2 block, Function2 block2, Function1 callback, Function0 action, Function1 callback2, Function1 callback3, Function0 action2, DefaultConstructorMarker defaultMarker) {
        this(str, macroTravelSettings, boolVal, longVal, block, block2, callback, action, callback2, callback3, action2);
    }

    public SiteMiningSession(String label2, MacroTravelSettings macroTravel2, Boolean flag2, long timestamp2, Function2 function2, Function2 functionPrimary2, Function1 functionSecondary2, Function0 functionFallback2, Function1 functionExtra2, Function1 functionAux2, Function0 functionNext2) {
        this.label = label2;
        this.macroTravel = macroTravel2;
        this.flag = flag2;
        this.timestamp = timestamp2;
        this.function = function2;
        this.functionPrimary = functionPrimary2;
        this.functionSecondary = functionSecondary2;
        this.functionFallback = functionFallback2;
        this.functionExtra = functionExtra2;
        this.functionAux = functionAux2;
        this.functionNext = functionNext2;
        this.context = new MiningVeinGraph();
        this.veinMapIndex = new VeinMapIndex(this.context);
        this.veinMapPersistence = new VeinMapPersistence(this.context, this.veinMapIndex);
        this.veinLineOfSightCache = new VeinLineOfSightCache();
        this.veinAnchorPlanner = new VeinAnchorPlanner(this.context, this.veinMapIndex);
        this.footworkTookTheKeys = new SlayerFootworkController(this.label);
        this.count = Integer.MIN_VALUE;
        this.items = CollectionsKt.emptyList();
        this.countPrimary = Integer.MIN_VALUE;
        this.itemsPrimary = CollectionsKt.emptyList();
        this.countFallback = Integer.MIN_VALUE;
        this.itemSet = SetsKt.emptySet();
        this.countAlt = Integer.MIN_VALUE;
        this.entries = new ArrayList();
        this.cacheMap = new HashMap();
        this.cacheMapPrimary = new HashMap();
        this.seenSet = new HashSet();
        this.cacheMapSecondary = new HashMap();
        this.cache = Caffeine.newBuilder().expireAfterWrite(KotlinStdlib.durationInWholeMillis(this.timestamp), TimeUnit.MILLISECONDS).build();
        this.veinMapPersistence.setFunctionPrimary(((kotlin.jvm.functions.Function1) pos -> SiteMiningSession.onSiteMiningSessionAlt(this, (BlockPos) pos)));
    }

    static {
        if (getCountActive() != 0) {
            setCountActive(17);
        }
        COUNT = 8;
    }

    boolean canHandleContext(MiningSite miningSite) {
        return SiteMiningSessionTasks.canHandleContext(this, miningSite);
    }

    boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor.Controls controls) {
        PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
        controls.applyPlayerPhysicsSimulator(positionPrimary);
        positionPrimary.processTargetExtended();
        PlayerPhysicsSimulator playerPhysicsSimulator2 = MiningAimEvaluator.INSTANCE.transformPosition(positionPrimary, false, false, 4, 0.7);
        return playerPhysicsSimulator2.isEnabled() && playerPhysicsSimulator2.getDistanceAlternate() >= playerPhysicsSimulator.getDistanceAlternate() - 0.7;
    }

    void applyDataHolderSecondary(SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        SiteMiningSessionTasks.applyDataHolderSecondary(this, dataHolderSecondary2);
    }

    public static final Unit onSiteMiningSessionAlt(SiteMiningSession siteMiningSession, BlockPos pos) {
        boolean matched;
        label23: {
            siteMiningSession.veinLineOfSightCache.applyBlockPos(pos);
            if (siteMiningSession.dataHolderSecondary != null) {
                MiningSite context2 = siteMiningSession.dataHolderSecondary.getContext();
                if (context2 != null) {
                    matched = context2.isNearSite(pos);
                    break label23;
                }
            }
            matched = false;
        }
        if (matched) {
            siteMiningSession.enabled = true;
        }
        return Unit.INSTANCE;
    }

    public static final Function2 computeFunctionPrimary(SiteMiningSession siteMiningSession) {
        return siteMiningSession.function;
    }

    boolean canHandleDataHolderSecondary(SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        Iterable itemSet2 = this.itemSet;
        boolean matched;
        if (itemSet2 instanceof Collection && ((Collection) itemSet2).isEmpty()) {
            matched = false;
        } else {
            for (Object item : itemSet2) {
                BlockPos pos = (BlockPos) item;
                OreNode block = this.context.getBlock(pos);
                if ((block != null ? block.getState() : null) == VeinBlockState.LIVE && dataHolderSecondary2.getContext().getBlockPositions().contains(pos)) {
                    return true;
                }
            }
            matched = false;
        }
        return matched;
    }

    public static final boolean matchesSiteMiningSessionExtra(SiteMiningSession siteMiningSession, MiningSite miningSite, SiteMiningSession.ItemSetHolderHolderPrimary itemSetHolderHolderPrimary) {
        return siteMiningSession.canHandleContextAlt(miningSite, itemSetHolderHolderPrimary.getItemSetHolder());
    }

    void resetStatePrimary() {
        this.vecTask = null;
        this.distance = 0.0;
        this.itemsPrimary = CollectionsKt.emptyList();
        this.veinBreakSample = null;
        this.enabledFallback = false;
    }

    public static final boolean matchesSiteMiningSessionAlt(SiteMiningSession siteMiningSession, SiteMiningSession.ItemSetHolderHolderPrimary itemSetHolderHolderPrimary) {
        return itemSetHolderHolderPrimary.getIndex() == null && siteMiningSession.tickCounter - itemSetHolderHolderPrimary.getCount() >= 1200;
    }

    void applyDataHolderSecondaryPrimary(SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        SiteMiningSessionTasks.applyDataHolderSecondaryPrimary(this, dataHolderSecondary2);
    }

    MiningAimEvaluator.VecHolder resolveVecTaskForPosition(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec2, List list) {
        return SiteMiningSessionTasks.resolveVecTaskForPosition(this, playerPhysicsSimulator, vec2, list);
    }

    public static final Unit onCountExtra(int idx, SiteMiningSession siteMiningSession, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, SiteMiningSession.DataHolder dataHolder) {
        if (idx != siteMiningSession.tickCounterPrimary) {
            return Unit.INSTANCE;
        } else {
            siteMiningSession.activeJob = null;
            if (dataHolder == null) {
                siteMiningSession.applyDataHolderSecondary(dataHolderSecondary2, "the plan failed", SiteMiningSession.AsideOption.ASIDE);
                return Unit.INSTANCE;
            } else {
                siteMiningSession.applyDataHolderSecondaryAlt(dataHolderSecondary2, dataHolder);
                return Unit.INSTANCE;
            }
        }
    }

    void applyContext(MiningSite miningSite, String str, boolean flag2) {
        final kotlin.jvm.functions.Function1 captured8 = itemSetHolderHolderPrimary -> SiteMiningSession.matchesSiteMiningSessionExtra(this, miningSite, (SiteMiningSession.ItemSetHolderHolderPrimary) itemSetHolderHolderPrimary);
        this.entries.removeIf(((java.util.function.Predicate) arg -> SiteMiningSession.matchesFunctionPrimary(captured8, arg)));
        Integer intVal = flag2 ? null : this.resolveItemsForContextPrimary(miningSite, false).size();
        this.entries.add(new SiteMiningSession.ItemSetHolderHolderPrimary(this.computeItemSetHolder(miningSite), this.tickCounter, intVal));
        String text = flag2 ? "for 60 s" : "until it has more than " + intVal + " anchors and 20 s passed";
        String label2 = this.label;
        String text2 = ((VeinStandSpot) CollectionsKt.first(miningSite.getAnchors())).getBlockPos().toShortString();
        NebulaChatLogger.logText(label2, "Set aside the site at " + text2 + " " + text + ": " + str);
    }

    void applyBlockPosSecondary(BlockPos pos) {
        SiteMiningSessionTasks.applyBlockPosSecondary(this, pos);
    }

    void applyVeinBreakSample(VeinBreakSample veinBreakSample2) {
        SiteMiningSessionTasks.applyVeinBreakSample(this, veinBreakSample2);
    }

    void applyDataHolderSecondarySecondary(SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        SiteMiningSessionTasks.applyDataHolderSecondarySecondary(this, dataHolderSecondary2);
    }

    void applyCollection(Collection collection) {
        SiteMiningSessionHelpers.applyCollection(this, collection);
    }

    public static final Unit onSiteMiningSession(SiteMiningSession siteMiningSession, BlockPos pos, String str) {
        siteMiningSession.applyBlockPosAlt(pos, str);
        return Unit.INSTANCE;
    }

    @Override
    public List getQueuedTargets() {
        return this.itemsPrimary;
    }

    boolean canHandleContextAlt(MiningSite miningSite, SiteMiningSession.ItemSetHolder itemSetHolder2) {
        return SiteMiningSessionTasks.canHandleContextAlt(this, miningSite, itemSetHolder2);
    }

    public static final void processSiteMiningSession(SiteMiningSession siteMiningSession, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, List list) {
        siteMiningSession.applyDataHolderSecondaryExtra(dataHolderSecondary2, list);
    }

    public static final MiningAimEvaluator.VecHolder computeVecTask(SiteMiningSession siteMiningSession, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec2) {
        MiningAimEvaluator.VecHolder vecHolder = siteMiningSession.resolveVecTaskForPosition(playerPhysicsSimulator, vec2, siteMiningSession.getQueuedTargets());
        if (vecHolder == null) {
            Object obj = CollectionsKt.first(siteMiningSession.getQueuedTargets());
            Vec3 vec3 = (Vec3) obj;
            Vec3 vec4 = (Vec3) (!Objects.equals(vec3, vec2) ? obj : null);
            if (vec4 != null) {
                vec3 = vec4;
                vecHolder = siteMiningSession.resolveVecTaskForPosition(playerPhysicsSimulator, vec3, siteMiningSession.getQueuedTargets());
            } else {
                vecHolder = null;
            }
        }
        return vecHolder;
    }

    void applyVec(Vec3 vec2) {
        SiteMiningSessionTasks.applyVec(this, vec2);
    }

    List computeItems(VeinBreakSample veinBreakSample2) {
        return SiteMiningSessionHelpers.computeItems(this, veinBreakSample2);
    }

    void applyBlockPosFallback(BlockPos pos) {
        SiteMiningSessionTasks.applyBlockPosFallback(this, pos);
    }

    public static final boolean matchesSeenSet(HashSet set, BlockPos pos, SiteMiningSession siteMiningSession, HashSet set2, BlockPos pos2, BlockState blockState) {
        return !set.contains(pos2) && !Objects.equals(pos2, pos) && (Boolean) siteMiningSession.function.invoke(pos2, blockState) && !set2.contains(pos2);
    }

    Vec3 transformVec(Vec3 vec2) {
        return SiteMiningSessionHelpers.transformVec(this, vec2);
    }

    public static final Unit onSiteMiningSessionAlt(SiteMiningSession siteMiningSession, VeinBreakSample veinBreakSample2, String str) {
        siteMiningSession.applyBlockPosAlt(veinBreakSample2.getBlockPosPrimary(), str);
        return Unit.INSTANCE;
    }

    void updateStateScoped() {
        int tickCount = MinecraftAccessor.getPlayer().tickCount;
        if (tickCount != this.count) {
            if (this.count != Integer.MIN_VALUE && (tickCount - this.count > 1 || tickCount < this.count)) {
                this.enabledSecondary = false;
                this.pair = null;
            }
            this.count = tickCount;
            int idx = this.tickCounter++;
        }
    }

    public static final Unit onSiteMiningSessionPrimary(SiteMiningSession siteMiningSession, BlockPos pos, String str) {
        siteMiningSession.applyBlockPosAlt(pos, str);
        return Unit.INSTANCE;
    }

    void updateStateDeferred() {
        this.getMovementState().processTarget();
        this.cancelActiveRotation();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.updateState();
        this.updateStateShared();
        this.enabledSecondary = false;
        this.resetStatePrimary();
    }

    public static final List computeItems(SiteMiningSession siteMiningSession, MiningSite miningSite, boolean flag2) {
        return siteMiningSession.resolveItemsForContext(miningSite, flag2);
    }

    void applyDataHolderSecondaryFallback(SiteMiningSession.DataHolderSecondary dataHolderSecondary2) {
        if (!dataHolderSecondary2.isEnabledFallback() && dataHolderSecondary2.isEnabledPrimary() && this.items.size() <= 2 && this.activeJobSecondary == null && this.dataHolderFallback == null) {
            dataHolderSecondary2.setEnabledFallback(true);
            this.updateStatePending();
        }
    }

    void applyDataHolderSecondaryExtra(SiteMiningSession.DataHolderSecondary dataHolderSecondary2, List list) {
        SiteMiningSessionTasks.applyDataHolderSecondaryExtra(this, dataHolderSecondary2, list);
    }

    void applyBlockPos(BlockPos pos, PathfindingEngine.Settings settings) {
        if (this.macroTravel == null) {
            PathfindingEngine.handlePathfindingEngine(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), null, settings, 2, null);
        } else {
            PathfindingEngine.INSTANCE.handlePathOptions(SpatialTargetFactory.fromBlockPos(pos), this.macroTravel, settings);
        }
    }


    @Override
    public boolean isWaitingForRecovery() {
        return this.enabledNext;
    }

    void applyDataHolderFallback(SiteMiningSession.DataHolderFallback dataHolderFallback2) {
        SiteMiningSessionTasks.applyDataHolderFallback(this, dataHolderFallback2);
    }

    public static final void processSiteMiningSessionFallback(SiteMiningSession siteMiningSession, BlockPos pos) {
        siteMiningSession.applyBlockPosSecondary(pos);
    }

    void updateStateDerived() {
        SiteMiningSessionTasks.updateStateDerived(this);
    }

    void applyBlockPosAlt(BlockPos pos, String str) {
        SiteMiningSessionTasks.applyBlockPosAlt(this, pos, str);
    }

    boolean canHandleVeinBreakSample(VeinBreakSample veinBreakSample2) {
        return MinecraftAccessor.getPlayer().position().subtract(veinBreakSample2.getVecPrimary()).horizontalDistance() <= 0.3;
    }

    @Override
    public void onBlockBrokenTick() {
        SiteMiningSessionTasks.onBlockBrokenTick(this);
    }

    void applyDistance(double doubleVal) {
        SiteMiningSessionTasks.applyDistance(this, doubleVal);
    }

    void applyVecPrimary(Vec3 vec2) {
        this.updateStateInitial();
        if (this.getQueuedTargets().isEmpty()) {
            this.vecPrimary = null;
            this.enabled = true;
        } else {
            this.contextSecondary = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(this.transformVec(vec2)), new AimSettings(((BlockMiningController.MiningSettings) this.functionFallback.invoke()).getRotationDurationModifier()), false, 4, null);
            this.pair = null;
        }
    }

    boolean canHandleVec(Vec3 vec2) {
        return SiteMiningSessionHelpers.canHandleVec(this, vec2);
    }



    public static final class ItemSetHolder {

        public final Set itemSet;

        public final Set itemSetPrimary;

        public ItemSetHolder(Set itemSet2, Set itemSetPrimary2) {
            this.itemSet = itemSet2;
            this.itemSetPrimary = itemSetPrimary2;
        }

        public final Set getItemSet() {
            return this.itemSet;
        }

        public final Set getItemSetPrimary() {
            return this.itemSetPrimary;
        }
    }

    public static final class VeinBreakSampleHolder {

        public final VeinBreakSample veinBreakSample;

        public final BlockState blockState;

        public final Integer index;

        public final int count;

        public VeinBreakSampleHolder(VeinBreakSample veinBreakSample2, BlockState blockState2, Integer index2, int count2) {
            this.veinBreakSample = veinBreakSample2;
            this.blockState = blockState2;
            this.index = index2;
            this.count = count2;
        }

        public final VeinBreakSample getVeinBreakSample() {
            return this.veinBreakSample;
        }

        public final BlockState getBlockState() {
            return this.blockState;
        }

        public final Integer getIndex() {
            return this.index;
        }

        public final int getCount() {
            return this.count;
        }
    }

    public static enum AsideOption {

        ASIDE, TIMED, KEEP;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class DataHolder {

        public final MiningNavigationGrid context;

        public final VeinTargetPlan veinTargetPlan;

        public final boolean enabled;

        public final Pair pair;

        public final int count;

        public final Double score;

        public DataHolder(MiningNavigationGrid context2, VeinTargetPlan veinTargetPlan2, boolean enabled2, Pair pair2, int count2, Double score2) {
            this.context = context2;
            this.veinTargetPlan = veinTargetPlan2;
            this.enabled = enabled2;
            this.pair = pair2;
            this.count = count2;
            this.score = score2;
        }

        public final MiningNavigationGrid getContext() {
            return this.context;
        }

        public final VeinTargetPlan getVeinTargetPlan() {
            return this.veinTargetPlan;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final Pair getPair() {
            return this.pair;
        }

        public final int getCount() {
            return this.count;
        }

        public final Double getScore() {
            return this.score;
        }
    }


    public static final class ItemSetHolderHolder {

        public final SiteMiningSession.ItemSetHolder itemSetHolder;

        public final int count;

        public ItemSetHolderHolder(SiteMiningSession.ItemSetHolder itemSetHolder2, int count2) {
            this.itemSetHolder = itemSetHolder2;
            this.count = count2;
        }

        public final SiteMiningSession.ItemSetHolder getItemSetHolder() {
            return this.itemSetHolder;
        }

        public final int getCount() {
            return this.count;
        }
    }

    public static final class VeinAnchorClusterTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public Object receiver;

        public final VeinAnchorCluster veinAnchorCluster;

        public final SiteMiningSession this$0;

        public final SiteMiningSession.DataHolderSecondary dataHolderSecondary;

        public VeinAnchorClusterTask(VeinAnchorCluster veinAnchorCluster2, SiteMiningSession this0, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, Continuation continuation) {
            super(2, continuation);
            this.veinAnchorCluster = veinAnchorCluster2;
            this.this$0 = this0;
            this.dataHolderSecondary = dataHolderSecondary2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    VeinAnchorCluster veinAnchorCluster2 = this.veinAnchorCluster;
                    Object item;
                    try {
                        item = KotlinResultUtils.of(veinAnchorCluster2.getItems());
                    } catch (Throwable throwable) {
                        item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    Throwable ex = KotlinResultUtils.exceptionOrNull(item);
                    if (ex != null) {
                        Throwable ex2 = ex;
                        ex2.printStackTrace();
                    }
                    List list = (List) (KotlinResultUtils.isFailure(item) ? null : item);
                    NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> SiteMiningSession.VeinAnchorClusterTask.processSiteMiningSession(this.this$0, this.dataHolderSecondary, list, this.veinAnchorCluster)));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            SiteMiningSession.VeinAnchorClusterTask veinAnchorClusterTask = new SiteMiningSession.VeinAnchorClusterTask(this.veinAnchorCluster, this.this$0, this.dataHolderSecondary, continuation);
            veinAnchorClusterTask.receiver = obj;
            return veinAnchorClusterTask;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SiteMiningSession.VeinAnchorClusterTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final void processSiteMiningSession(SiteMiningSession siteMiningSession, SiteMiningSession.DataHolderSecondary dataHolderSecondary2, List list, VeinAnchorCluster veinAnchorCluster2) {
            if (SiteMiningSession.computeDataHolderSecondary(siteMiningSession) == dataHolderSecondary2) {
                SiteMiningSession.processSiteMiningSessionSecondary(siteMiningSession, null);
                if (list != null) {
                    SiteMiningSession.computeVeinMapIndex(siteMiningSession).canHandleVeinAnchorCluster(veinAnchorCluster2, list);
                    SiteMiningSession.processSiteMiningSession(siteMiningSession, dataHolderSecondary2, list);
                }
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }


    

    public static final class DataHolderPrimary {

        public final MiningSite context;

        public final SiteMiningSession.ItemSetHolder itemSetHolder;

        public final Set itemSet;

        public DataHolderPrimary(MiningSite context2, SiteMiningSession.ItemSetHolder itemSetHolder2, Set itemSet2) {
            this.context = context2;
            this.itemSetHolder = itemSetHolder2;
            this.itemSet = itemSet2;
        }

        public final MiningSite getContext() {
            return this.context;
        }

        public final SiteMiningSession.ItemSetHolder getItemSetHolder() {
            return this.itemSetHolder;
        }

        public final Set getItemSet() {
            return this.itemSet;
        }
    }


    public static final class ItemSetHolderHolderPrimary {

        public final SiteMiningSession.ItemSetHolder itemSetHolder;

        public final int count;

        public final Integer index;

        public ItemSetHolderHolderPrimary(SiteMiningSession.ItemSetHolder itemSetHolder2, int count2, Integer index2) {
            this.itemSetHolder = itemSetHolder2;
            this.count = count2;
            this.index = index2;
        }

        public final SiteMiningSession.ItemSetHolder getItemSetHolder() {
            return this.itemSetHolder;
        }

        public final int getCount() {
            return this.count;
        }

        public final Integer getIndex() {
            return this.index;
        }
    }

    public static final class BlockPosHolder {

        public final BlockPos blockPos;

        public final Vec3 vec;

        public final SiteMiningSession.DataHolderFallback dataHolderFallback;

        public final boolean enabled;

        public BlockPosHolder(BlockPos blockPos2, Vec3 vec2, SiteMiningSession.DataHolderFallback dataHolderFallback2, boolean enabled2) {
            this.blockPos = blockPos2;
            this.vec = vec2;
            this.dataHolderFallback = dataHolderFallback2;
            this.enabled = enabled2;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final Vec3 getVec() {
            return this.vec;
        }

        public final SiteMiningSession.DataHolderFallback getDataHolderFallback() {
            return this.dataHolderFallback;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }
    }


    public static final class DataHolderSecondary {

        public MiningSite context;

        public SiteMiningSession.ItemSetHolder itemSetHolder;

        public final BlockPos blockPos;

        public final int count;

        public final boolean enabled;

        public boolean enabledPrimary;

        public int countPrimary;

        public boolean enabledSecondary;

        public boolean enabledFallback;

        public int countSecondary;

        public int countFallback;

        public final HashSet seenSet;

        public DataHolderSecondary(MiningSite context2, SiteMiningSession.ItemSetHolder itemSetHolder2, BlockPos blockPos2, int count2, boolean enabled2, boolean enabledPrimary2) {
            this.context = context2;
            this.itemSetHolder = itemSetHolder2;
            this.blockPos = blockPos2;
            this.count = count2;
            this.enabled = enabled2;
            this.enabledPrimary = enabledPrimary2;
            this.seenSet = new HashSet();
        }

        public final MiningSite getContext() {
            return this.context;
        }

        public final void setContext(MiningSite context2) {
            this.context = context2;
        }

        public final SiteMiningSession.ItemSetHolder getItemSetHolder() {
            return this.itemSetHolder;
        }

        public final void setItemSetHolder(SiteMiningSession.ItemSetHolder itemSetHolder2) {
            this.itemSetHolder = itemSetHolder2;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final int getCount() {
            return this.count;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final boolean isEnabledPrimary() {
            return this.enabledPrimary;
        }

        public final void setEnabledPrimary(boolean enabledPrimary2) {
            this.enabledPrimary = enabledPrimary2;
        }

        public final int getCountPrimary() {
            return this.countPrimary;
        }

        public final void setCountPrimary(int countPrimary2) {
            this.countPrimary = countPrimary2;
        }

        public final boolean isEnabledSecondary() {
            return this.enabledSecondary;
        }

        public final void setEnabledSecondary(boolean enabledSecondary2) {
            this.enabledSecondary = enabledSecondary2;
        }

        public final boolean isEnabledFallback() {
            return this.enabledFallback;
        }

        public final void setEnabledFallback(boolean enabledFallback2) {
            this.enabledFallback = enabledFallback2;
        }

        public final int getCountSecondary() {
            return this.countSecondary;
        }

        public final void setCountSecondary(int countSecondary2) {
            this.countSecondary = countSecondary2;
        }

        public final int getCountFallback() {
            return this.countFallback;
        }

        public final void setCountFallback(int countFallback2) {
            this.countFallback = countFallback2;
        }

        public final HashSet getSeenSet() {
            return this.seenSet;
        }
    }

    public static final class DataHolderFallback {

        public final VeinAnchorPlanner.Contract.DataHolderHolderPrimary context;

        public final SiteMiningSession.DataHolder dataHolder;

        public final double distance;

        public List items;

        public DataHolderFallback(VeinAnchorPlanner.Contract.DataHolderHolderPrimary context2, SiteMiningSession.DataHolder dataHolder2, double distance2) {
            this.context = context2;
            this.dataHolder = dataHolder2;
            this.distance = distance2;
            this.items = this.dataHolder.getVeinTargetPlan().getItems();
        }

        public final VeinAnchorPlanner.Contract.DataHolderHolderPrimary getContext() {
            return this.context;
        }

        public final SiteMiningSession.DataHolder getDataHolder() {
            return this.dataHolder;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final List getItems() {
            return this.items;
        }

        public final void setItems(List items2) {
            this.items = items2;
        }
    }
}
