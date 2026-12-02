package zip.nebula.client.feature.mining.block;

import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.BlockPosTask;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.MiningVeinRouteSolver;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class MiningMacroTargetEvaluator {

    private MiningMacroTargetEvaluator() {
    }

    public static void startDynamicSpotWalk(MiningMacroFeature owner) {
        BlockPos standPos = MiningMacroFeature.BLOCK_POS;
        BlockPos targetBlockPos = MiningMacroFeature.BLOCK_POS_PRIMARY;
        if (standPos == null || targetBlockPos == null) {
            return;
        }
        Vec3 targetCenter = WorldUtils.centerOf(targetBlockPos);
        WalkSettings walkSettings = new WalkSettings(MiningMacroCoordinator.resolveSneakPolicy(owner, owner.getSneak()));
        Runnable onArrived = () -> handleDynamicSpotArrived(owner, standPos, targetBlockPos);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            onArrived,
            reason -> handleDynamicSpotWalkFailed(standPos, targetBlockPos),
            1.0,
            targetCenter,
            walkSettings
        );
        PathfindingEngine.INSTANCE.handlePathOptions(
            SpatialTargetFactory.fromBlockPos(standPos),
            owner.getTravelConfig(),
            settings
        );
    }

    public static void handleDynamicSpotArrived(MiningMacroFeature owner, BlockPos standPos, BlockPos targetBlockPos) {
        if (!Objects.equals(MiningMacroFeature.BLOCK_POS, standPos)
                || !Objects.equals(MiningMacroFeature.BLOCK_POS_PRIMARY, targetBlockPos)) {
            return;
        }
        if (MiningMacroFeature.contextCached.getBlockSelector().selectBestTarget() == null) {
            NebulaChatLogger.logText(owner.getMacroName(), "Nothing to mine from dynamic spot " + standPos + ", ignoring it");
            MiningMacroFeature.seenSet.add(standPos);
        }
        MiningMacroFeature.ENABLED_SECONDARY = false;
        MiningMacroFeature.BLOCK_POS = null;
        MiningMacroFeature.BLOCK_POS_PRIMARY = null;
    }

    public static Unit handleDynamicSpotWalkFailed(BlockPos standPos, BlockPos targetBlockPos) {
        if (Objects.equals(MiningMacroFeature.BLOCK_POS, standPos)
                && Objects.equals(MiningMacroFeature.BLOCK_POS_PRIMARY, targetBlockPos)) {
            MiningMacroFeature.seenSet.add(standPos);
            MiningMacroFeature.BLOCK_POS = null;
            MiningMacroFeature.BLOCK_POS_PRIMARY = null;
        }
        return Unit.INSTANCE;
    }

    public static void pollMidWalkDynamicScan() {
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()
                || !MovementPathExecutor.INSTANCE.isRunning()
                || MiningMacroFeature.activeJob != null) {
            return;
        }
        BlockPos standPos = MiningMacroFeature.BLOCK_POS;
        BlockPos targetBlockPos = MiningMacroFeature.BLOCK_POS_PRIMARY;
        if (standPos == null || targetBlockPos == null) {
            return;
        }
        if (WorldUtils.distanceToBlockCenter(MinecraftAccessor.getPlayer().getEyePosition(), targetBlockPos) >= 7.0) {
            MiningMacroFeature.activeJob = CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                new BlockPosTask(targetBlockPos, standPos, null)
            );
        }
    }

    public static void stopDynamicWalk(MiningMacroFeature owner) {
        NebulaChatLogger.logText(owner.getMacroName(), "Mining target found, stopping dynamic walk");
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (MiningMacroFeature.activeJob != null) {
            KotlinStdlib.cancelJob(MiningMacroFeature.activeJob, null, 1);
        }
        MiningMacroFeature.activeJob = null;
        MiningMacroFeature.BLOCK_POS = null;
        MiningMacroFeature.BLOCK_POS_PRIMARY = null;
        MiningMacroFeature.ENABLED_SECONDARY = false;
    }

    public static boolean canWalkToBlockPos(BlockPos pos) {
        BlockPathTarget blockPathTarget = SpatialTargetFactory.fromBlockPos(pos);
        var snapped = PathGeometryHelper.INSTANCE.snapToWalkableSurface(blockPathTarget.getTargetPosition());
        Vec3 snappedPos = (Vec3) snapped.component1();
        Vec3 supportNormal = (Vec3) snapped.component2();
        PathResult pathResult = PathfindingEngine.resolveWalkRoute(
            PathfindingEngine.INSTANCE,
            PathGeometryHelper.INSTANCE.getSnappedStartPos(),
            snappedPos,
            DurationKt.toDuration(50, DurationUnit.MILLISECONDS),
            null,
            supportNormal,
            false,
            false,
            72,
            null
        );
        return pathResult != null;
    }

    public static Object solvePrimaryVeinRoute(MiningMacroFeature owner, Continuation<?> continuation) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        return MiningVeinRouteSolver.solveVeinRouteAsync(
            eyePos,
            MiningVeinRouteSolver.getItems(),
            MiningMacroFeature.contextSecondary,
            (pos, state) -> owner.canHandleBlockPosSecondary((BlockPos) pos),
            (pos, state) -> WorldUtils.distanceFromBlockCenter((BlockPos) pos, eyePos)
                + Math.abs((double) ((BlockPos) pos).getY() - eyePos.y) * 2.0,
            (pos, vec, tracker) -> owner.transformBlockPos((BlockPos) pos, (Vec3) vec, (BrokenBlockTracker) tracker),
            continuation
        );
    }

    public static Object solveCloserVeinRoute(MiningMacroFeature owner, BlockPos targetPos, Continuation<?> continuation) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        double maxDistance = WorldUtils.distanceFromBlockCenter(targetPos, eyePos) - 6.0;
        return MiningVeinRouteSolver.solveVeinRouteAsync(
            eyePos,
            CollectionsKt.listOf(12.0),
            MiningMacroFeature.contextSecondary,
            (pos, state) -> isCloserCandidate(owner, targetPos, eyePos, maxDistance, (BlockPos) pos),
            (pos, state) -> WorldUtils.distanceFromBlockCenter((BlockPos) pos, eyePos),
            (pos, vec, tracker) -> owner.transformBlockPos((BlockPos) pos, (Vec3) vec, (BrokenBlockTracker) tracker),
            continuation
        );
    }

    private static boolean isCloserCandidate(
        MiningMacroFeature owner,
        BlockPos excludedPos,
        Vec3 eyePos,
        double maxDistance,
        BlockPos candidatePos
    ) {
        return !Objects.equals(candidatePos, excludedPos)
            && WorldUtils.distanceFromBlockCenter(candidatePos, eyePos) < maxDistance
            && owner.canHandleBlockPosSecondary(candidatePos)
            && canAimWithinTwelveBlocks(candidatePos, eyePos);
    }

    public static boolean canAimWithinTwelveBlocks(BlockPos pos, Vec3 eyePos) {
        return WorldUtils.distanceFromBlockCenter(pos, eyePos) <= 12.0
            && Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, pos, 12.0, eyePos,
                false, false, false, false, true, false, false, null, 1912, null
            ) != null;
    }

    public static boolean matchesVeinBlockCandidate(MiningMacroFeature owner, BlockPos pos, BlockState state) {
        if (!MiningMacroFeature.contextSecondary.matchesBlockState(state) || !owner.canHandleBlockPosSecondary(pos)) {
            return false;
        }
        return owner.getMiningTarget() != 6
            || !MiningMacroFeature.SETTINGS.getMsbOnTopaz(owner)
            || MiningStatsFetcher.INSTANCE.isEnabledAux()
            || !MiningBlockPresets.Ruby.INSTANCE.getPureEmeraldPreset().matchesState(state);
    }

    public static boolean matchesCurrentTargetState(BlockState state) {
        return MiningMacroFeature.contextSecondary != null && MiningMacroFeature.contextSecondary.matchesBlockState(state);
    }

    public static boolean isBlockCandidateValid(MiningMacroFeature owner, BlockPos pos, BlockState state) {
        if (MiningMacroFeature.cache.getIfPresent(pos) != null) {
            return false;
        }
        double verticalDelta = (double) pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
        if (verticalDelta < -4.0 || verticalDelta > 3.0) {
            return false;
        }
        double reach = MiningMacroFeature.SETTINGS.getReach(owner).doubleValue();
        boolean anchorWhitelist = owner.getRouteMode() && owner.getAnchorBlocksMode() == 2;
        if (!anchorWhitelist && Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, pos, reach, null,
                false, false, false, false, false, false, false, null, 2044, null) == null) {
            return false;
        }
        if (owner.getRouteMode() && owner.getAnchorBlocksMode() == 1 && MiningMacroFeature.itemSet.contains(pos)) {
            return false;
        }
        return isBlockReachableIfMoving(owner, pos, reach)
            && owner.canHandleBlockPos(pos)
            && !MiningMacroFeature.itemSetPrimary.contains(pos);
    }

    public static boolean isBlockReachableIfMoving(MiningMacroFeature owner, BlockPos pos, double maxReach) {
        if (!owner.getMovement()) {
            return true;
        }
        boolean anchorWhitelist = owner.getRouteMode() && owner.getAnchorBlocksMode() == 2;
        return MiningBlockScorer.isBlockReachableCached(pos, anchorWhitelist ? null : maxReach, MiningMacroFeature.cachePrimary);
    }

    public static boolean isDynamicBlockAllowed(MiningMacroFeature owner, BlockPos pos) {
        int target = owner.getMiningTarget();
        if (MiningMacroSettingsInit.isGlaciteTargetRange(target)
                && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES
                && pos.getZ() <= 250
                && pos.getX() >= -32) {
            return false;
        }
        if (target == 7 && MiningTargetProfiles.INSTANCE.isInDwarvenBaseCampExclusion(pos)) {
            return false;
        }
        if (MiningMacroFeature.cache.getIfPresent(pos) != null || !owner.canHandleBlockPos(pos)) {
            return false;
        }
        Double lockedY = MiningMacroFeature.scorePrimary;
        if (lockedY != null && pos.getY() > owner.resolveCountForDistance(lockedY) + 4) {
            return false;
        }
        return !MiningMacroFeature.itemSetPrimary.contains(pos);
    }

    public static boolean canAimFromStandPos(BlockPos targetPos, BlockPos standPos, BlockState standState) {
        double standTopY = standState.getCollisionShape(MinecraftAccessor.getLevel(), standPos).max(Axis.Y);
        double playerEyeOffset = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y
            - MinecraftAccessor.getPlayer().getY();
        Vec3 eyeFromStand = WorldUtils.offsetFromCorner(standPos, 0.5, standTopY + playerEyeOffset, 0.5);
        BlockMiningController.MiningSettings settings = MiningMacroFeature.contextFallback;
        double effectiveReach = settings.isMovement() ? Math.min(settings.getReach(), 4.5) : settings.getReach();
        double verticalDelta = (double) targetPos.getY() - eyeFromStand.y;
        if (verticalDelta < -4.0 || verticalDelta > 3.0) {
            return false;
        }
        return Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, targetPos, effectiveReach, eyeFromStand,
            false, false, false, false, true, false, false, null, 1912, null
        ) != null;
    }

    public static boolean canBlockMatchSameY(BlockPos pos, BlockState state) {
        if (MiningMacroFeature.scorePrimary == null) {
            return true;
        }
        VoxelShape shape = state.getCollisionShape(MinecraftAccessor.getLevel(), pos);
        double topOffset = shape.isEmpty() ? 0.0 : shape.max(Axis.Y);
        return Math.abs((double) pos.getY() + topOffset - MiningMacroFeature.scorePrimary) < 0.5;
    }

    public static Integer findMiningToolHotbarSlot() {
        String heldName = NebulaRuntime.parseTextSecondary(
            MinecraftAccessor.getPlayer().getInventory().getSelectedItem().getHoverName().getString()
        );
        if (NebulaRuntime.valueWithDefaultsAlt(heldName, MiningMacroFeature.itemsSecondary, false, 2, null)) {
            return MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        }
        return SkyBlockMenuHelper.INSTANCE.findCountSecondary(MiningMacroFeature.itemsSecondary);
    }

    public static boolean acquireNextTarget(MiningMacroFeature owner) {
        List<?> whitelist = owner.getRouteMode() && owner.getAnchorBlocksMode() == 2
            ? MiningMacroFeature.miningRoute.resolveItems(RouteExecutor.INSTANCE.getPrimaryCount())
            : null;
        boolean preselect = MiningMacroFeature.SETTINGS.getPreselectNextTarget(owner);
        if (MiningMacroFeature.contextCached.acquireTarget(preselect, whitelist) != null) {
            return true;
        }
        NebulaChatLogger.logText(owner.getMacroName(), "No block target found");
        return false;
    }

    public static boolean isDynamicVeinModeActive(MiningMacroFeature owner) {
        if (owner.getRouteMode() || !owner.getDynamicMode()) {
            return false;
        }
        int target = owner.getMiningTarget();
        if (target >= 1 && target < 5) {
            return true;
        }
        if (target >= 7 && target < 14) {
            return true;
        }
        return target == 6 && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES;
    }
}
