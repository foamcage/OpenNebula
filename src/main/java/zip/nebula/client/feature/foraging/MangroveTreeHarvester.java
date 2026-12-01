package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class MangroveTreeHarvester extends AbstractTreeChopper {

    public MangroveTreeHarvester.Mode nestedState = MangroveTreeHarvester.Mode.APPROACHING;

    public BlockPos blockPos;

    public BlockPos primaryBlockPos;

    public int count;

    public final Set itemSet = new LinkedHashSet();

    public int primaryCount;

    public BlockPos secondaryBlockPos;

    public BlockPos alternateBlockPos;

    public BlockPos fallbackBlockPos;

    public Integer index;

    public BlockPos extendedBlockPos;

    public int secondaryCount;

    public boolean enabled;


    @Override
    public boolean needsNewTreeTarget() {
        return this.getActiveTreeTarget() == null || this.nestedState == MangroveTreeHarvester.Mode.APPROACHING;
    }

    @Override
    public boolean shouldUsePathfinder() {
        return this.nestedState == MangroveTreeHarvester.Mode.APPROACHING || this.nestedState == MangroveTreeHarvester.Mode.APPROACH_ROOTS;
    }

    @Override
    public String getStrategyStatusText() {
        return NebulaRuntime.resolveTextAlt(this.nestedState.name());
    }

    boolean isState() {
        return MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().isInWater();
    }

    @Override
    public void onTreeFinished(ForagingTreeCluster foragingTreeCluster) {
        String str;
        Integer intVal;
        ForagingMacroFeature foragingMacroFeature;
        int idx;
        label20: {
            this.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
            this.blockPos = null;
            this.primaryBlockPos = null;
            this.count = 0;
            this.itemSet.clear();
            foragingMacroFeature = ForagingMacroFeature.INSTANCE;
            ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
            str = targetCluster != null ? targetCluster.getBlockName() : null;
            idx = foragingTreeCluster.getItemSet().size();
            ForagingTreeScanner.MappedTree targetCluster2 = this.getTargetCluster();
            if (targetCluster2 != null) {
                List groundPositions = targetCluster2.getGroundPositions();
                if (groundPositions != null) {
                    intVal = groundPositions.size();
                    break label20;
                }
            }
            intVal = null;
        }
        Integer intVal2 = intVal;
        int index2 = idx;
        String text = str;
        foragingMacroFeature.applyLabel("Found " + text + " tree -> APPROACHING, blocks: " + index2 + ", groundPositions: " + intVal2);
    }

    @Override
    public void tickStrategy() {
        this.processTarget();
        if (!this.isBlockedByPlayer()) {
            if (this.nestedState != MangroveTreeHarvester.Mode.APPROACHING && this.nestedState != MangroveTreeHarvester.Mode.ETHERWARP_TO_TOP && this.hasState()) {
                ForagingMacroFeature.INSTANCE.applyLabel(this.nestedState + ": tree complete, nothing left standing");
                ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                this.clearActiveTreeLogs();
            } else {
                switch(this.nestedState) {
                    case APPROACHING:
                        this.processTargetPrimary();
                        break;
                    case ETHERWARP_TO_TOP:
                        this.processTargetSecondary();
                        break;
                    case TOP_REACHABLE:
                        this.processTargetAlternate();
                        break;
                    case TOP_AXE_THROW:
                        this.processTargetFallback();
                        break;
                    case MINE_DOWN_REACHABLE:
                        this.processTargetExtended();
                        break;
                    case MINE_SUPPORT:
                        this.processTargetInternal();
                        break;
                    case APPROACH_ROOTS:
                        this.processTargetDirect();
                        break;
                    case MINE_ROOTS:
                        this.processTargetCached();
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
    }

    @Override
    public void onStrategyStop() {
        this.secondaryBlockPos = null;
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            foragingTreeCluster.setBlockPos(null);
            foragingTreeCluster.getPrimaryItemSet().clear();
            BlockMiningController.INSTANCE.applyEnabled(this.nestedState != MangroveTreeHarvester.Mode.TOP_REACHABLE && this.nestedState != MangroveTreeHarvester.Mode.MINE_DOWN_REACHABLE);
            BlockMiningController.INSTANCE.stopTask();
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        }
    }

    @Override
    public void onStrategyStart() {
        this.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
        this.blockPos = null;
        this.primaryBlockPos = null;
        this.count = 0;
        this.itemSet.clear();
        this.primaryCount = 0;
        this.secondaryBlockPos = null;
        this.alternateBlockPos = null;
        this.fallbackBlockPos = null;
        this.index = null;
        this.extendedBlockPos = null;
        this.secondaryCount = 0;
        this.enabled = false;
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        EtherwarpExecutorTask.INSTANCE.stopIfRunning();
        this.setActiveWalkHandle(null);
        this.getActionTimer().reset();
        this.getBlacklistCache().invalidateAll();
    }

    boolean hasState() {
        ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
        List list = targetCluster != null ? targetCluster.getBlocks() : null;
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            Iterator it = iterable.iterator();
            flag = true;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                if (ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos)) && ForagingMacroFeature.INSTANCE.getCacheSecondary().getIfPresent(pos) == null) {
                    flag = false;
                    break;
                }
            }
        }
        return flag;
    }

    void processTarget() {
        if (this.nestedState != MangroveTreeHarvester.Mode.ETHERWARP_TO_TOP) {
            Integer intVal;
            if (this.nestedState == MangroveTreeHarvester.Mode.APPROACHING) {
                String[] strs = new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" };
                intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            } else {
                intVal = ForagingAxeManager.INSTANCE.getIndex();
            }
            if (intVal != null) {
                int idx = intVal;
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "foraging-mangrove-axe", null, 4, null);
            }
        }
    }

    @Override
    public void renderTreeOverlay(Render3DEvent render3DEvent) {
        super.renderTreeOverlay(render3DEvent);
        if (this.blockPos != null) {
            BlockPos blockPos2 = this.blockPos;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(blockPos2), ColorUtil.withAlpha(Color.CYAN, 80), ColorUtil.withAlpha(Color.CYAN, 140), 0.0, false, false, 56, null);
        }
    }

    @Override
    public List findCandidateClusters() {
        List list = ForagingTreeScanner.INSTANCE.resolveItems(ForagingMacroFeature.INSTANCE.getForagingBlock());
        if (list.isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("No trees found for " + ForagingMacroFeature.INSTANCE.getForagingBlock().getText());
            return CollectionsKt.emptyList();
        } else {
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree) item;
                boolean flag;
                if (!mappedTree.getBlocks().isEmpty() && !mappedTree.getGroundPositions().isEmpty() && this.isClusterWithinBound(mappedTree)) {
                    Iterable blocks = mappedTree.getBlocks();
                    Collection list3 = new ArrayList();
                    for (Object item2 : blocks) {
                        BlockPos pos = (BlockPos) item2;
                        if (ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos))) {
                            list3.add(item2);
                        }
                    }
                    List list4 = (List) list3;
                    blocks = list4;
                    if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                        flag = false;
                    } else {
                        label101: {
                            for (Object item3 : blocks) {
                                BlockPos pos2 = (BlockPos) item3;
                                if (ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos2) == null) {
                                    flag = true;
                                    break label101;
                                }
                            }
                            flag = false;
                        }
                    }
                    flag = flag && (list4.size() >= (int) ((double) mappedTree.getBlocks().size() * 0.85) || this.isMappedTree(mappedTree));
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

    @Override
    public void ensureWalkStarted() {
        if (this.getActiveWalkHandle() == null) {
            this.setActiveWalkHandle(ForagingMacroFeature.INSTANCE.computeConsumerCallback(((Runnable) () -> MangroveTreeHarvester.processMangroveTreeHarvester(this)), ((Runnable) () -> MangroveTreeHarvester.processMangroveTreeHarvesterPrimary(this))));
        }
    }

    void processTargetPrimary() {
        MangroveTreeHarvesterTasks.processTargetPrimary(this);
    }

    boolean isBlockPos(BlockPos pos) {
        return !MinecraftAccessor.getPlayer().isUnderWater() && !this.matchesBlockPos(pos) && (MinecraftAccessor.getPlayer().onGround() || MinecraftAccessor.getPlayer().blockPosition().distManhattan(this.blockPos) < 10) && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, null, false, 0.0, 0.0F, 30, null) != null;
    }

    boolean matchesBlockPos(BlockPos pos) {
        return MobHeadTextureUtil.resolveItemsForEntity(MinecraftAccessor.getPlayer()).contains(pos);
    }

    void processBlockPos(BlockPos alternateBlockPos2, String str) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.primaryBlockPos = null;
        this.alternateBlockPos = alternateBlockPos2;
        this.index = alternateBlockPos2.getY();
        this.secondaryBlockPos = null;
        this.fallbackBlockPos = this.findNextLogTarget();
        this.nestedState = MangroveTreeHarvester.Mode.TOP_REACHABLE;
        ForagingMacroFeature.INSTANCE.applyLabel(str + " -> TOP_REACHABLE, target=" + alternateBlockPos2 + ", center=" + this.fallbackBlockPos);
    }

    BlockPos resolveBlockPos(ForagingTreeScanner.MappedTree mappedTree, BlockPos pos) {
        BlockPos pos2 = BlockPos.containing(this.computeClusterCenter(mappedTree));
        HashSet set = CollectionsKt.toHashSet(mappedTree.getGroundPositions());
        for (int i = 0; i < 4; i++) {
            BlockPos pos3 = null;
            double value = 0.0;
            value = Double.MAX_VALUE;
            int idx = pos2.getX() - 8;
            int index2 = pos2.getY() - 8;
            int index3 = pos2.getZ() - 8;
            int index4 = pos2.getX() + 7;
            int index5 = pos2.getY() + 7;
            int index6 = pos2.getZ() + 7;
            CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
            final double[] doubleValBox = new double[]{ value };
            final BlockPos[] pos3Box = new BlockPos[]{ pos3 };
            final int iFinal = i;
            BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, idx, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                boolean flag;
                label93: {
                    BlockState blockState = mutableBlockEntry.state;

                    BlockPos pos4 = mutableBlockEntry.pos;
                    if (!this.itemSet.contains(pos4)) {
                        if (switch(iFinal) {
                            case 0 ->
                                Objects.equals(blockState.getBlock(), Blocks.GRASS_BLOCK);
                            case 1 ->
                                Objects.equals(blockState.getBlock(), Blocks.DYED_TERRACOTTA.green());
                            case 2 ->
                                Objects.equals(blockState.getBlock(), Blocks.MUD);
                            default ->
                                Objects.equals(blockState.getBlock(), Blocks.WATER);
                        } && !set.contains(pos4)) {
                            flag = true;
                            break label93;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    BlockPos pos5 = mutableBlockEntry.toImmutablePos();
                    if (this.isBlockPos(pos5, Objects.equals(mutableBlockEntry.state.getBlock(), Blocks.WATER))) {
                        double value2 = WorldUtils.centerOf(pos5).distanceToSqr(MinecraftAccessor.getPlayer().position()) + WorldUtils.centerOf(pos5).distanceToSqr(WorldUtils.centerOf(pos)) * 0.05;
                        if (value2 < doubleValBox[0]) {
                            doubleValBox[0] = value2;
                            pos3Box[0] = pos5;
                        }
                    }
                }
            });
            value = doubleValBox[0];
            pos3 = pos3Box[0];
            if (pos3 != null) {
                return pos3;
            }
        }
        return null;
    }

    boolean isBlockPos(BlockPos pos, boolean flag) {
        return flag ? PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.centerOf(pos)) && (PathGeometryHelper.INSTANCE.isDirectlyOverSurface(WorldUtils.centerOf(pos)) || PathGeometryHelper.INSTANCE.isDirectlyOverSurface(WorldUtils.topCenterOf(pos))) : PlayerSpatialUtil.isStandableBlock(pos) && PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.topCenterOf(pos)) && PathGeometryHelper.INSTANCE.isDirectlyOverSurface(WorldUtils.topCenterOf(pos)) && PathGeometryHelper.INSTANCE.findAdjacentDropOffs(pos).isEmpty();
    }

    void processTargetSecondary() {
        if (this.getTargetClusterLogs().isEmpty()) {
            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP_TO_TOP: no remaining blocks, abandoning tree");
            this.skipCurrentTree("it has already been chopped");
            this.clearActiveTreeLogs();
        } else if (this.blockPos == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP_TO_TOP: no target, going back to APPROACHING");
            this.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
        } else {
            BlockPos blockPos2 = this.blockPos;
            if (this.matchesBlockPos(blockPos2)) {
                EtherwarpExecutorTask.INSTANCE.stopIfRunning();
                this.processBlockPos(blockPos2, "ETHERWARP_TO_TOP: already standing on target");
            } else if (MinecraftAccessor.getPlayer().isUnderWater() && !EtherwarpExecutorTask.INSTANCE.isPendingActive()) {
                EtherwarpExecutorTask.INSTANCE.stopIfRunning();
                InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                this.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
            } else if (EtherwarpExecutorTask.INSTANCE.isRunning()) {
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
            } else {
                if (MinecraftAccessor.getPlayer().isInWater()) {
                    InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                }
                if (this.primaryCount >= 3) {
                    ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP_TO_TOP: too many attempts, trying next position");
                    NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Could not etherwarp to this spot after several tries. Trying another spot.");
                    ForagingMacroFeature.INSTANCE.getCache().put(blockPos2, Unit.INSTANCE);
                    this.blockPos = null;
                    this.primaryCount = 0;
                    this.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
                } else {
                    this.ensureWalkStarted();
                    Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, blockPos2, null, false, 0.0, 0.0F, 30, null);
                    if (rotation == null) {
                        rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, blockPos2, null, 0.0F, 6, null);
                    }
                    Rotation rotation2 = rotation;
                    if (rotation2 == null) {
                        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP_TO_TOP: no usable rotation for " + blockPos2 + ", trying next position");
                        NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Could not aim at this etherwarp spot. Trying another spot.");
                        ForagingMacroFeature.INSTANCE.getCache().put(blockPos2, Unit.INSTANCE);
                        this.blockPos = null;
                        this.primaryCount = 0;
                        this.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
                    } else {
                        RotationSettings rotationSettings = new RotationSettings(ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue());
                        Runnable task = () -> MangroveTreeHarvester.processMangroveTreeHarvesterPrimary(this, blockPos2);
                        Runnable task2 = () -> MangroveTreeHarvester.processMangroveTreeHarvesterSecondary(this, blockPos2);
                        EtherwarpExecutorTask.INSTANCE.handleBlockPosNow(blockPos2, new EtherwarpExecutorTask.EtherwarpSettings(rotationSettings, true, rotation2, task, task2));
                    }
                }
            }
        }
    }

    void processTargetAlternate() {
        MangroveTreeHarvesterTasks.processTargetAlternate(this);
    }

    void processTargetFallback() {
        MangroveTreeHarvesterTasks.processTargetFallback(this);
    }

    void processTargetExtended() {
        MangroveTreeHarvesterTasks.processTargetExtended(this);
    }

    void processTargetInternal() {
        MangroveTreeHarvesterTasks.processTargetInternal(this);
    }

    BlockMiningController.MiningSettings resolveTarget() {
        return BlockMiningController.MiningSettings.copyWithDefaults(this.getActiveWalkHandle(), false, 4.5, true, true, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16369, null);
    }

    boolean isText(String str) {
        if (this.enabled) {
            return false;
        } else if (this.alternateBlockPos == null) {
            return false;
        } else {
            BlockPos alternateBlockPos2 = this.alternateBlockPos;
            if (this.isState() && MinecraftAccessor.getPlayer().blockPosition().getY() <= alternateBlockPos2.getY() - 1) {
                boolean flag = ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(MinecraftAccessor.getPlayer().blockPosition().below()));
                ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
                if (flag) {
                    ForagingMacroFeature.INSTANCE.applyLabel(str + ": landed on branch below, continuing descent cleanup");
                    this.alternateBlockPos = MinecraftAccessor.getPlayer().blockPosition();
                    if (activeTreeTarget != null) {
                        invokeWithDefaults(this, activeTreeTarget, false, 2, null);
                    }
                    this.nestedState = MangroveTreeHarvester.Mode.MINE_DOWN_REACHABLE;
                    return true;
                } else {
                    ForagingMacroFeature.INSTANCE.applyLabel(str + ": fell to ground/water -> APPROACH_ROOTS");
                    if (activeTreeTarget != null) {
                        invokeWithDefaults(this, activeTreeTarget, false, 2, null);
                    }
                    this.alternateBlockPos = null;
                    this.processTargetResolved();
                    return true;
                }
            } else {
                return !this.isState() && MinecraftAccessor.getPlayer().blockPosition().getY() < alternateBlockPos2.getY();
            }
        }
    }

    void processText(String str) {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            this.resetForagingTreeCluster(foragingTreeCluster, false);
        }
        this.processEnabled(false);
        this.nestedState = MangroveTreeHarvester.Mode.TOP_AXE_THROW;
        int count2 = this.resolveItemsFallback().size();
        int count3 = this.resolveItems().size();
        int count4 = this.resolveItemsSecondary().size();
        int idx = count2;
        ForagingMacroFeature.INSTANCE.applyLabel(str + " -> TOP_AXE_THROW (throwRemaining=" + idx + ", upper=" + count4 + ", aboveFeet=" + count3 + ")");
    }

    void processTextPrimary(String str) {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            this.resetForagingTreeCluster(foragingTreeCluster, false);
        }
        this.processEnabled(false);
        this.nestedState = MangroveTreeHarvester.Mode.MINE_DOWN_REACHABLE;
        ForagingMacroFeature.INSTANCE.applyLabel(str + " -> MINE_DOWN_REACHABLE (below=" + this.resolveItemsPrimary().size() + ", support=" + this.resolveBlockPosSecondary() + ")");
    }

    void processTextSecondary(String str) {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            invokeWithDefaults(this, foragingTreeCluster, false, 2, null);
        }
        invokeWithDefaults(this, false, 1, null);
        this.nestedState = MangroveTreeHarvester.Mode.MINE_SUPPORT;
        ForagingMacroFeature.INSTANCE.applyLabel(str + " -> MINE_SUPPORT (support=" + this.resolveBlockPosSecondary() + ")");
    }

    void processEnabled(boolean flag) {
        if (!MinecraftAccessor.getPlayer().isInWater()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        }
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        BlockMiningController.INSTANCE.applyEnabled(flag);
    }

    public static void invokeWithDefaults(MangroveTreeHarvester mangroveTreeHarvester, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = true;
        }
        mangroveTreeHarvester.processEnabled(flag);
    }

    void resetForagingTreeCluster(ForagingTreeCluster foragingTreeCluster, boolean flag) {
        foragingTreeCluster.setBlockPos(null);
        foragingTreeCluster.getPrimaryItemSet().clear();
        this.secondaryBlockPos = null;
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.applyEnabled(flag);
        BlockMiningController.INSTANCE.stopTask();
    }

    public static void invokeWithDefaults(MangroveTreeHarvester mangroveTreeHarvester, ForagingTreeCluster foragingTreeCluster, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        mangroveTreeHarvester.resetForagingTreeCluster(foragingTreeCluster, flag);
    }

    void processForagingTreeCluster(ForagingTreeCluster foragingTreeCluster, BlockPos secondaryBlockPos2) {
        MangroveTreeHarvester.Mode nestedState2 = this.nestedState;
        int y = secondaryBlockPos2.getY();
        double y2 = WorldUtils.centerOf(secondaryBlockPos2).y;
        int y3 = MinecraftAccessor.getPlayer().blockPosition().getY();
        double y4 = MinecraftAccessor.getPlayer().getEyePosition().y;
        double value = this.resolveDistance();
        int idx = this.resolveCount();
        boolean isBlockPosPrimary = this.isBlockPosPrimary(secondaryBlockPos2);
        int index2 = idx;
        double value2 = value;
        double value3 = y4;
        int index3 = y3;
        double value4 = y2;
        int index4 = y;
        MangroveTreeHarvester.Mode mode = nestedState2;
        ForagingMacroFeature.INSTANCE.applyLabel("Target selected in " + mode + ": " + secondaryBlockPos2 + " (targetY=" + index4 + ", centerY=" + value4 + ", playerY=" + index3 + ", eyeY=" + value3 + ", upperCutoffY=" + value2 + ", upperMinY=" + index2 + ", upper=" + isBlockPosPrimary + ")");
        foragingTreeCluster.setBlockPos(secondaryBlockPos2);
        this.secondaryBlockPos = secondaryBlockPos2;
        foragingTreeCluster.getPrimaryItemSet().clear();
        foragingTreeCluster.getPrimaryItemSet().addAll(TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, secondaryBlockPos2, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null));
    }

    void processTargetDirect() {
        MangroveTreeHarvesterTasks.processTargetDirect(this);
    }

    double resolveDistance(BlockPos pos, BlockPos pos2) {
        return WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), WorldUtils.centerOf(pos2)) * 3.0 + WorldUtils.horizontalDistance(WorldUtils.centerOf(pos), MinecraftAccessor.getPlayer().position()) * 2.0;
    }

    void processTargetCached() {
        MangroveTreeHarvesterTasks.processTargetCached(this);
    }

    void stopText(String str) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            ForagingMacroFeature.INSTANCE.applyLabel(str + ": stopping path executor before mining");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    void processTargetResolved() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        if (!MinecraftAccessor.getPlayer().isInWater()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
        }
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            activeTreeTarget.setBlockPos(null);
        }
        activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            Set primaryItemSet = activeTreeTarget.getPrimaryItemSet();
            if (primaryItemSet != null) {
                primaryItemSet.clear();
            }
        }
        ForagingMacroFeature.INSTANCE.getCachePrimary().invalidateAll();
        this.secondaryBlockPos = null;
        this.extendedBlockPos = null;
        this.secondaryCount = 0;
        this.alternateBlockPos = null;
        this.enabled = true;
        this.nestedState = MangroveTreeHarvester.Mode.APPROACH_ROOTS;
    }

    BlockPos resolveBlockPos() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget == null) {
            return null;
        } else {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            double value = 4.5;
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
                if (this.isBlockPosSecondary(pos2)) {
                    list.add(item2);
                }
            }
            List list2 = (List) list;
            Iterable iterable = list2;
            Collection list3 = new ArrayList();
            for (Object item3 : iterable) {
                BlockPos pos3 = (BlockPos) item3;
                if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos3, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                    list3.add(item3);
                }
            }
            List list4 = (List) list3;
            int count2 = list2.size();
            int count3 = list4.size();
            int y = MinecraftAccessor.getPlayer().blockPosition().getY();
            double value2 = this.resolveDistance();
            int idx = this.resolveCount();
            int index2 = y;
            int index3 = count3;
            int index4 = count2;
            ForagingMacroFeature.INSTANCE.applyLabel("findNextTopReachableTarget: candidates=" + index4 + ", reachable=" + index3 + ", playerY=" + index2 + ", upperMinY=" + idx + ", upperCutoffY=" + value2);
            return list4.isEmpty() ? null : (BlockPos) CollectionsKt.minWithOrNull(list4, this.resolveEntryComparator());
        }
    }

    BlockPos resolveBlockPosPrimary() {
        ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
        if (activeTreeTarget == null) {
            return null;
        } else {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockMiningController.MiningSettings activeWalkHandle = this.getActiveWalkHandle();
            double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
            BlockPos pos = this.resolveBlockPosSecondary();
            Iterable itemSet2 = foragingTreeCluster.getItemSet();
            Collection list = new ArrayList();
            for (Object item : itemSet2) {
                BlockPos pos2 = (BlockPos) item;
                if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos2)) {
                    list.add(item);
                }
            }
            itemSet2 = (List) list;
            list = new ArrayList();
            for (Object item2 : itemSet2) {
                BlockPos pos3 = (BlockPos) item2;
                if (pos3.getY() < MinecraftAccessor.getPlayer().blockPosition().getY()) {
                    list.add(item2);
                }
            }
            itemSet2 = (List) list;
            list = new ArrayList();
            for (Object item3 : itemSet2) {
                BlockPos pos4 = (BlockPos) item3;
                if (!Objects.equals(pos4, pos)) {
                    list.add(item3);
                }
            }
            List list2 = (List) list;
            Iterable iterable = list2;
            Collection list3 = new ArrayList();
            for (Object item4 : iterable) {
                BlockPos pos5 = (BlockPos) item4;
                if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos5, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                    list3.add(item4);
                }
            }
            List list4 = (List) list3;
            int count2 = list2.size();
            int count3 = list4.size();
            int y = MinecraftAccessor.getPlayer().blockPosition().getY();
            int idx = count3;
            int index2 = count2;
            ForagingMacroFeature.INSTANCE.applyLabel("findNextBelowFeetReachableTarget: candidates=" + index2 + ", reachable=" + idx + ", support=" + pos + ", playerY=" + y);
            return list4.isEmpty() ? null : (BlockPos) CollectionsKt.minWithOrNull(list4, this.resolveEntryComparatorSecondary());
        }
    }

    Comparator resolveEntryComparator() {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        Comparator normalizedEntryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            BlockPos cmpPos = (BlockPos) _cmpA1;
            Comparable cmpComparable = WorldUtils.centerOf(cmpPos).distanceToSqr((eyePosition));
            cmpPos = (BlockPos) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos).distanceToSqr((eyePosition)));
        });
        normalizedEntryComparator = new MangroveTreeHarvester.BoundedEntryComparator(normalizedEntryComparator);
        normalizedEntryComparator = new MangroveTreeHarvester.CachedEntryComparator(normalizedEntryComparator);
        return new MangroveTreeHarvester.ResolvedEntryComparator(normalizedEntryComparator);
    }

    Comparator resolveEntryComparatorPrimary() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        Comparator detailedEntryComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            BlockPos cmpPos = (BlockPos) _cmpB2;
            Comparable cmpComparable = WorldUtils.centerOf(cmpPos).distanceToSqr((vec));
            cmpPos = (BlockPos) _cmpA2;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos).distanceToSqr((vec)));
        });
        detailedEntryComparator = new MangroveTreeHarvester.EntryComparator(detailedEntryComparator);
        detailedEntryComparator = new MangroveTreeHarvester.CompactEntryComparator(detailedEntryComparator);
        return new MangroveTreeHarvester.ExtendedEntryComparator(detailedEntryComparator);
    }

    Comparator resolveEntryComparatorSecondary() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        Comparator alternateEntryComparator = ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            BlockPos cmpPos = (BlockPos) _cmpA3;
            Comparable cmpComparable = WorldUtils.horizontalDistance(WorldUtils.centerOf(cmpPos), (vec));
            cmpPos = (BlockPos) _cmpB3;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.horizontalDistance(WorldUtils.centerOf(cmpPos), (vec)));
        });
        alternateEntryComparator = new MangroveTreeHarvester.FilteredEntryComparator(alternateEntryComparator);
        alternateEntryComparator = new MangroveTreeHarvester.DirectEntryComparator(alternateEntryComparator);
        return new MangroveTreeHarvester.CheckedEntryComparator(alternateEntryComparator);
    }

    Comparator resolveEntryComparatorAlternate() {
        Vec3 vec;
        label14: {
            if (this.fallbackBlockPos != null) {
                vec = WorldUtils.centerOf(this.fallbackBlockPos);
                if (vec != null) {
                    break label14;
                }
            }
            vec = MinecraftAccessor.getPlayer().position();
        }
        Vec3 vec2 = vec;
        Comparator treeBlockDistanceComparator = ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         BlockPos cmpPos = (BlockPos)_cmpA4;
         Comparable cmpComparable = WorldUtils.horizontalDistance(WorldUtils.centerOf(cmpPos), MinecraftAccessor.getPlayer().position());
         cmpPos = (BlockPos)_cmpB4;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2, WorldUtils.horizontalDistance(WorldUtils.centerOf(cmpPos), MinecraftAccessor.getPlayer().position())
         );
      });
        treeBlockDistanceComparator = new MangroveTreeHarvester.ActiveEntryComparator(treeBlockDistanceComparator);
        treeBlockDistanceComparator = new MangroveTreeHarvester.PrimaryEntryComparator(treeBlockDistanceComparator, vec2);
        treeBlockDistanceComparator = new MangroveTreeHarvester.FallbackEntryComparator(treeBlockDistanceComparator);
        return new MangroveTreeHarvester.InternalEntryComparator(treeBlockDistanceComparator);
    }

    List resolveItems() {
        Iterable targetClusterLogs = this.getTargetClusterLogs();
        Collection list = new ArrayList();
        for (Object item : targetClusterLogs) {
            BlockPos pos = (BlockPos) item;
            if (this.isBlockPosSecondary(pos)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    List resolveItemsPrimary() {
        Iterable targetClusterLogs = this.getTargetClusterLogs();
        Collection list = new ArrayList();
        for (Object item : targetClusterLogs) {
            BlockPos pos = (BlockPos) item;
            if (pos.getY() < MinecraftAccessor.getPlayer().blockPosition().getY()) {
                list.add(item);
            }
        }
        return (List) list;
    }

    List resolveItemsSecondary() {
        Iterable targetClusterLogs = this.getTargetClusterLogs();
        Collection list = new ArrayList();
        for (Object item : targetClusterLogs) {
            BlockPos pos = (BlockPos) item;
            if (this.isBlockPosPrimary(pos)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    List resolveItemsAlternate() {
        Iterable targetClusterLogs = this.getTargetClusterLogs();
        Collection list = new ArrayList();
        for (Object item : targetClusterLogs) {
            BlockPos pos = (BlockPos) item;
            if (!this.isBlockPosPrimary(pos)) {
                list.add(item);
            }
        }
        return (List) list;
    }

    List resolveItemsFallback() {
        Iterable iterable = this.resolveItemsSecondary();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            if (this.isBlockPosSecondary(pos)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        iterable = !list2.isEmpty() ? list2 : (!this.enabled && !this.hasStatePrimary() ? this.resolveItems() : CollectionsKt.emptyList());
        list = new ArrayList();
        for (Object item2 : iterable) {
            BlockPos pos2 = (BlockPos) item2;
            BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, ForagingAxeManager.INSTANCE.resolvePosition(pos2), null, 2, null), MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(pos2)) + 2.0, false, false, false, false, null, 224, null);
            if (blockHitResult.getType() != HitResult.Type.BLOCK || Objects.equals(blockHitResult.getBlockPos(), pos2)) {
                list.add(item2);
            }
        }
        return (List) list;
    }

    boolean isBlockPosPrimary(BlockPos pos) {
        return pos.getY() >= this.resolveCount() && WorldUtils.centerOf(pos).y > this.resolveDistance();
    }

    boolean isBlockPosSecondary(BlockPos pos) {
        return pos.getY() > MinecraftAccessor.getPlayer().blockPosition().getY();
    }

    double resolveDistance() {
        return MinecraftAccessor.getPlayer().getEyePosition().y - 1.0;
    }

    BlockPos resolveBlockPosSecondary() {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        Collection collection = MobHeadTextureUtil.resolveItemsForEntity(MinecraftAccessor.getPlayer());
        BlockPos[] posArr = new BlockPos[] { pos.below(), pos };
        Iterable iterable = CollectionsKt.distinct(CollectionsKt.plus(collection, CollectionsKt.listOf(posArr)));
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                BlockPos pos2 = (BlockPos) item;
                if (!ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos2))) {
                    continue;
                }
                obj = item;
                break;
            }
        return (BlockPos) obj;
    }

    boolean hasStatePrimary() {
        Integer intVal = null;
        int idx;
        if (this.fallbackBlockPos != null) {
            idx = this.fallbackBlockPos.getY();
        } else {
            label50: {
                ForagingTreeScanner.MappedTree targetCluster = this.getTargetCluster();
                if (targetCluster != null) {
                    List groundPositions = targetCluster.getGroundPositions();
                    if (groundPositions != null) {
                        Iterator it = groundPositions.iterator();
                        Comparable comparable;
                        if (!it.hasNext()) {
                            comparable = null;
                        } else {
                            BlockPos pos = (BlockPos) it.next();
                            Comparable y = pos.getY();
                            while (it.hasNext()) {
                                BlockPos pos2 = (BlockPos) it.next();
                                Comparable y2 = pos2.getY();
                                if (y.compareTo(y2) > 0) {
                                    y = y2;
                                }
                            }
                            comparable = y;
                        }
                        intVal = (Integer) comparable;
                        break label50;
                    }
                }
                intVal = null;
            }
            idx = intVal != null ? intVal : this.resolveCount();
        }
        int index2 = idx;
        return MinecraftAccessor.getPlayer().blockPosition().getY() <= index2 + 2;
    }

    String resolveText(BlockPos pos, Rotation rotation, double doubleVal) {
        Object obj = null;
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation, doubleVal, false, false, false, false, null, 240, null);
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        String str;
        if (hitResult instanceof BlockHitResult) {
            BlockPos blockPos2 = ((BlockHitResult) hitResult).getBlockPos();
            Direction direction = ((BlockHitResult) hitResult).getDirection();
            String text = NebulaRuntime.resolveTextEntry(((BlockHitResult) hitResult).getLocation());
            boolean flag = Objects.equals(((BlockHitResult) hitResult).getBlockPos(), pos);
            String text2 = text;
            Direction direction2 = direction;
            BlockPos pos2 = blockPos2;
            str = "BLOCK block=" + pos2 + " side=" + direction2 + " pos=" + text2 + " targetMatch=" + flag;
        } else {
            String text3;
            label33: {
                obj = hitResult != null ? hitResult.getType() : null;
                if (hitResult != null) {
                    Vec3 location = hitResult.getLocation();
                    if (location != null) {
                        text3 = NebulaRuntime.resolveTextEntry(location);
                        break label33;
                    }
                }
                text3 = null;
            }
            str = obj + " pos=" + text3;
        }
        String text4 = str;
        Block block = WorldUtils.getBlockStateOrCached(pos).getBlock();
        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
        String text5 = NebulaRuntime.resolveTextEntry(WorldUtils.centerOf(pos));
        String text6 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().getEyePosition());
        String text7 = NebulaRuntime.formatText(MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(pos)));
        HitResult.Type type = blockHitResult.getType();
        BlockPos blockPos3 = blockHitResult.getBlockPos();
        Direction direction3 = blockHitResult.getDirection();
        String text8 = NebulaRuntime.resolveTextEntry(blockHitResult.getLocation());
        boolean matched = blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
        String text9 = NebulaRuntime.formatTextAlt(Rotation.COMPANION.getRotationSecondary().computeDistance(rotation));
        String text10 = NebulaRuntime.formatTextAlt(Rotation.COMPANION.getRotationAlt().computeDistance(rotation));
        boolean isRunning = RotationController.INSTANCE.isRunning();
        boolean isDown = MinecraftAccessor.getInstance().options.keyAttack.isDown();
        BlockPos blockPos4 = BlockMiningController.INSTANCE.getBlockPos();
        boolean isRunning2 = BlockMiningController.INSTANCE.isRunning();
        boolean matched2 = isDown;
        boolean matched3 = isRunning;
        String text11 = text10;
        String text12 = text9;
        boolean matched4 = matched;
        String text13 = text8;
        Direction direction4 = direction3;
        BlockPos pos3 = blockPos3;
        HitResult.Type type2 = type;
        String text14 = text7;
        String text15 = text6;
        String text16 = text5;
        BlockState blockState = blockStateOrCached;
        Block block2 = block;
        return "target=" + pos + " block=" + block2 + " state=" + blockState + " center=" + text16 + " eye=" + text15 + " dist=" + text14 + " reach=" + doubleVal + " rayType=" + type2 + " rayBlock=" + pos3 + " raySide=" + direction4 + " rayPos=" + text13 + " rayTarget=" + matched4 + " crosshair=" + text4 + " currentDelta=" + text12 + " serverDelta=" + text11 + " rotating=" + matched3 + " attackPressed=" + matched2 + " miningRunning=" + isRunning2 + " miningTarget=" + blockPos4;
    }

    int resolveCount() {
        int idx;
        if (this.index != null) {
            idx = this.index;
        } else {
            Integer intVal = this.alternateBlockPos != null ? this.alternateBlockPos.getY() : null;
            idx = intVal != null ? intVal : MinecraftAccessor.getPlayer().blockPosition().getY();
        }
        return idx;
    }

    boolean isMappedTree(ForagingTreeScanner.MappedTree mappedTree) {
        Vec3 vec = BlockCentroidUtil.resolveVecForCollection(mappedTree.getBlocks());
        Iterator it = mappedTree.getBlocks().iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            Object pos = it.next();
            double distance2 = WorldUtils.centerOf(((BlockPos) pos)).distanceTo(vec);
            while (it.hasNext()) {
                BlockPos pos2 = (BlockPos) it.next();
                double distance3 = WorldUtils.centerOf(pos2).distanceTo(vec);
                distance2 = Math.max(distance2, distance3);
            }
            double value = distance2 + 10.0;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, MangroveTreeHarvester.Holder.INSTANCE), new MangroveTreeHarvester.PositionEntry(vec, value));
            it = sequence2.iterator();
            boolean matched;
            while (true) {
                if (!it.hasNext()) {
                    matched = false;
                    break;
                }
                label63: {
                    pos = it.next();
                    Object armorStand = (pos);
                    String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(((ArmorStand) armorStand).getName().getString())).toString();
                    if (str.startsWith("by ") && MobHeadTextureUtil.matchesPlayerPrimary(MinecraftAccessor.getPlayer(), StringsKt.removePrefix(str, "by "))) {
                        Iterable blocks = mappedTree.getBlocks();
                        if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                            matched = false;
                        } else {
                            label86: {
                                for (Object item : blocks) {
                                    BlockPos pos3 = (BlockPos) item;
                                    if (WorldUtils.centerOf(pos3).distanceTo(((ArmorStand) armorStand).position()) <= 10.0) {
                                        matched = true;
                                        break label86;
                                    }
                                }
                                matched = false;
                            }
                        }
                        if (matched) {
                            matched = true;
                            break label63;
                        }
                    }
                    matched = false;
                }
                if (matched) {
                    matched = true;
                    break;
                }
            }
            return matched;
        }
    }

    @Override
    public boolean hasAlternativeTree() {
        return MangroveTreeHarvesterTasks.hasAlternativeTree(this);
    }

    public static final void processMangroveTreeHarvester(MangroveTreeHarvester mangroveTreeHarvester) {
        ForagingTreeCluster activeTreeTarget = mangroveTreeHarvester.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
            if (blockPos2 != null) {
                BlockPos pos = blockPos2;
                ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
            }
            ForagingMacroFeature.INSTANCE.applyCollection(foragingTreeCluster.getPrimaryItemSet());
            mangroveTreeHarvester.onStrategyStop();
        }
    }

    public static final void processMangroveTreeHarvesterPrimary(MangroveTreeHarvester mangroveTreeHarvester) {
        ForagingTreeCluster activeTreeTarget = mangroveTreeHarvester.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
            if (blockPos2 != null) {
                BlockPos pos = blockPos2;
                ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
            }
            mangroveTreeHarvester.onStrategyStop();
            foragingTreeCluster.setPrimaryBlockPos(null);
        }
    }

    public static final void processMangroveTreeHarvester(MangroveTreeHarvester mangroveTreeHarvester, BlockPos pos) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockPos primaryBlockPos2 = mangroveTreeHarvester.primaryBlockPos;
        mangroveTreeHarvester.primaryBlockPos = null;
        if (mangroveTreeHarvester.matchesBlockPos(pos)) {
            mangroveTreeHarvester.processBlockPos(pos, "APPROACHING: reached etherwarp target by walking");
        } else if (mangroveTreeHarvester.isBlockPos(pos)) {
            mangroveTreeHarvester.nestedState = MangroveTreeHarvester.Mode.ETHERWARP_TO_TOP;
            ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING -> ETHERWARP_TO_TOP after reaching approach position for " + pos);
        } else {
            if (primaryBlockPos2 != null) {
                mangroveTreeHarvester.itemSet.add(primaryBlockPos2);
            }
            int idx = mangroveTreeHarvester.count++;
            ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: reached approach position but " + pos + " is not etherwarpable (attempt " + mangroveTreeHarvester.count + "/3)");
            if (mangroveTreeHarvester.count > 3) {
                ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
                mangroveTreeHarvester.blockPos = null;
                mangroveTreeHarvester.skipCurrentTree("it still could not etherwarp after walking closer");
                mangroveTreeHarvester.clearActiveTreeLogs();
            }
        }
    }

    public static final Unit resolveMangroveTreeHarvester(MangroveTreeHarvester mangroveTreeHarvester, BlockPos pos, String str) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (mangroveTreeHarvester.primaryBlockPos != null) {
            BlockPos primaryBlockPos2 = mangroveTreeHarvester.primaryBlockPos;
            mangroveTreeHarvester.itemSet.add(primaryBlockPos2);
        }
        mangroveTreeHarvester.primaryBlockPos = null;
        int idx = mangroveTreeHarvester.count++;
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: walk to approach position for " + pos + " failed (attempt " + mangroveTreeHarvester.count + "/3)");
        if (mangroveTreeHarvester.count > 3) {
            ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
            mangroveTreeHarvester.blockPos = null;
            mangroveTreeHarvester.skipCurrentTree("it could not walk close enough to etherwarp");
            mangroveTreeHarvester.clearActiveTreeLogs();
        }
        return Unit.INSTANCE;
    }

    public static final void processMangroveTreeHarvesterPrimary(MangroveTreeHarvester mangroveTreeHarvester, BlockPos pos) {
        EtherwarpExecutorTask.INSTANCE.stopTask();
        mangroveTreeHarvester.alternateBlockPos = pos;
        mangroveTreeHarvester.index = pos.getY();
        mangroveTreeHarvester.secondaryBlockPos = null;
        mangroveTreeHarvester.fallbackBlockPos = mangroveTreeHarvester.findNextLogTarget();
        mangroveTreeHarvester.nestedState = MangroveTreeHarvester.Mode.TOP_REACHABLE;
        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP_TO_TOP: landed on " + pos + " -> TOP_REACHABLE, center=" + mangroveTreeHarvester.fallbackBlockPos);
    }

    public static final void processMangroveTreeHarvesterSecondary(MangroveTreeHarvester mangroveTreeHarvester, BlockPos pos) {
        EtherwarpExecutorTask.INSTANCE.stopTask();
        int idx = mangroveTreeHarvester.primaryCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("ETHERWARP_TO_TOP: failed (attempt " + mangroveTreeHarvester.primaryCount + "/3)");
        if (mangroveTreeHarvester.primaryCount >= 3) {
            NebulaChatLogger.processTextPrimary(ForagingMacroFeature.INSTANCE.getMacroName(), "Could not etherwarp to this spot after several tries. Trying another spot.");
            ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
            mangroveTreeHarvester.blockPos = null;
            mangroveTreeHarvester.primaryCount = 0;
            mangroveTreeHarvester.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
        }
    }

    public static final double resolveDistance(MangroveTreeHarvester mangroveTreeHarvester, BlockPos pos, BlockPos pos2) {
        return mangroveTreeHarvester.resolveDistance(pos2, pos);
    }

    public static final void processMangroveTreeHarvesterAlt(MangroveTreeHarvester mangroveTreeHarvester, double doubleVal) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        mangroveTreeHarvester.extendedBlockPos = null;
        Iterable iterable = mangroveTreeHarvester.resolveItemsAlternate();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, doubleVal, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                list.add(item);
            }
        }
        BlockPos pos2 = (BlockPos) CollectionsKt.minWithOrNull((List) list, mangroveTreeHarvester.resolveEntryComparatorAlternate());
        if (pos2 != null) {
            mangroveTreeHarvester.secondaryCount = 0;
            mangroveTreeHarvester.nestedState = MangroveTreeHarvester.Mode.MINE_ROOTS;
            ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS -> MINE_ROOTS via pathfinding, reachable=" + pos2);
        } else {
            int idx = mangroveTreeHarvester.secondaryCount++;
            ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: arrived but no lower roots reachable (" + mangroveTreeHarvester.secondaryCount + "/3)");
        }
    }

    public static final Unit resolveMangroveTreeHarvester(MangroveTreeHarvester mangroveTreeHarvester, String str) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        mangroveTreeHarvester.extendedBlockPos = null;
        int idx = mangroveTreeHarvester.secondaryCount++;
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: path failed (" + mangroveTreeHarvester.secondaryCount + "/3)");
        return Unit.INSTANCE;
    }

    public static final double resolveDistancePrimary(MangroveTreeHarvester mangroveTreeHarvester, BlockPos pos, BlockPos pos2) {
        return mangroveTreeHarvester.resolveDistance(pos, pos2);
    }

    public static final class EntryComparator implements Comparator {

        public final Comparator entryComparator;

        public EntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj2;
                Comparable y = pos.getY();
                pos = (BlockPos) obj;
                Comparable comparable = y;
                index2 = ComparisonsKt.compareValues(comparable, pos.getY());
            }
            return index2;
        }
    }

    public static final class PrimaryEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public final Vec3 position;

        public PrimaryEntryComparator(Comparator entryComparator2, Vec3 position2) {
            this.entryComparator = entryComparator2;
            this.position = position2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable comparable = WorldUtils.centerOf(pos).distanceToSqr(this.position);
                pos = (BlockPos) obj2;
                Comparable comparable2 = comparable;
                index2 = ComparisonsKt.compareValues(comparable2, WorldUtils.centerOf(pos).distanceToSqr(this.position));
            }
            return index2;
        }
    }

   public static int compareSecondaryEntryEntries(MangroveTreeHarvester capTarget, BlockPos capExtra, Object obj, Object obj2) {
      BlockPos pos = (BlockPos) obj;
            Comparable comparable = MangroveTreeHarvester.resolveDistancePrimary(capTarget, pos, capExtra);
            pos = (BlockPos) obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, MangroveTreeHarvester.resolveDistancePrimary(capTarget, pos, capExtra));
   }


    public static final class FallbackEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public FallbackEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable x = pos.getX();
                pos = (BlockPos) obj2;
                Comparable comparable = x;
                index2 = ComparisonsKt.compareValues(comparable, pos.getX());
            }
            return index2;
        }
    }

    

    public static final class ExtendedEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public ExtendedEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable z = pos.getZ();
                pos = (BlockPos) obj2;
                Comparable comparable = z;
                index2 = ComparisonsKt.compareValues(comparable, pos.getZ());
            }
            return index2;
        }
    }

    public static final class InternalEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public InternalEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable z = pos.getZ();
                pos = (BlockPos) obj2;
                Comparable comparable = z;
                index2 = ComparisonsKt.compareValues(comparable, pos.getZ());
            }
            return index2;
        }
    }

    public static final class DirectEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public DirectEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable x = pos.getX();
                pos = (BlockPos) obj2;
                Comparable comparable = x;
                index2 = ComparisonsKt.compareValues(comparable, pos.getX());
            }
            return index2;
        }
    }

    public static final class CachedEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public CachedEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable x = pos.getX();
                pos = (BlockPos) obj2;
                Comparable comparable = x;
                index2 = ComparisonsKt.compareValues(comparable, pos.getX());
            }
            return index2;
        }
    }

    public static enum Mode {

        APPROACHING,
        ETHERWARP_TO_TOP,
        TOP_REACHABLE,
        TOP_AXE_THROW,
        MINE_DOWN_REACHABLE,
        MINE_SUPPORT,
        APPROACH_ROOTS,
        MINE_ROOTS;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class ResolvedEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public ResolvedEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable z = pos.getZ();
                pos = (BlockPos) obj2;
                Comparable comparable = z;
                index2 = ComparisonsKt.compareValues(comparable, pos.getZ());
            }
            return index2;
        }
    }

    public static final class CheckedEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public CheckedEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable z = pos.getZ();
                pos = (BlockPos) obj2;
                Comparable comparable = z;
                index2 = ComparisonsKt.compareValues(comparable, pos.getZ());
            }
            return index2;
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

    public static final class FilteredEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public FilteredEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj2;
                Comparable y = pos.getY();
                pos = (BlockPos) obj;
                Comparable comparable = y;
                index2 = ComparisonsKt.compareValues(comparable, pos.getY());
            }
            return index2;
        }
    }


    public static final class BoundedEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public BoundedEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable y = pos.getY();
                pos = (BlockPos) obj2;
                Comparable comparable = y;
                index2 = ComparisonsKt.compareValues(comparable, pos.getY());
            }
            return index2;
        }
    }

    public static final class Holder implements Function1 {

        public static final MangroveTreeHarvester.Holder INSTANCE = new MangroveTreeHarvester.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class CompactEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public CompactEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable x = pos.getX();
                pos = (BlockPos) obj2;
                Comparable comparable = x;
                index2 = ComparisonsKt.compareValues(comparable, pos.getX());
            }
            return index2;
        }
    }


    public static final class ActiveEntryComparator implements Comparator {

        public final Comparator entryComparator;

        public ActiveEntryComparator(Comparator entryComparator2) {
            this.entryComparator = entryComparator2;
        }

        @Override
        public final int compare(Object obj, Object obj2) {
            int idx = this.entryComparator.compare(obj, obj2);
            int index2;
            if (idx != 0) {
                index2 = idx;
            } else {
                BlockPos pos = (BlockPos) obj;
                Comparable y = pos.getY();
                pos = (BlockPos) obj2;
                Comparable comparable = y;
                index2 = ComparisonsKt.compareValues(comparable, pos.getY());
            }
            return index2;
        }
    }

}
