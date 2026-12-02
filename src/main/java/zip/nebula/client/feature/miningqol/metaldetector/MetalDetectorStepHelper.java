package zip.nebula.client.feature.miningqol.metaldetector;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;

final class MetalDetectorStepHelper {

    private static final int RANDOM_SAMPLE_ATTEMPTS = 8;
    private static final long ARRIVAL_FALLBACK_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
    private static final long STASH_SETTLE_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);

    private MetalDetectorStepHelper() {
    }

    static void tickScanPhase(MetalDetectorMacroTask task) {
        MetalDetectorSolver.TriangulationEstimate estimate = MetalDetectorSolver.INSTANCE.getTriangulationEstimate();
        if (estimate.isTriangulationEstimate()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            task.transitionPhase(MetalDetectorMacroTask.DetectorPhase.TRAVEL);
            return;
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        if (MetalDetectorMacroTask.targetTimeoutTimer.hasElapsed(true) && shouldStashToolsNow()) {
            startToolStash(task);
            return;
        }
        Vec3 scanTarget = resolveScanWalkTarget(task, estimate);
        if (scanTarget == null) {
            return;
        }
        WalkSettings walkSettings = new WalkSettings(
            new PathRotationSettings(
                0.0,
                0.0,
                0.0,
                0.0,
                MetalDetectorMacroTask.settings.getRotationSpeed(),
                0.0,
                false,
                111,
                null
            ),
            false,
            null,
            false,
            false,
            false,
            null,
            null,
            false,
            0.0,
            null,
            2046,
            null
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(scanTarget),
            null,
            new PathfindingEngine.Settings(walkSettings),
            null,
            10,
            null
        );
    }

    private static Vec3 resolveScanWalkTarget(
        MetalDetectorMacroTask task,
        MetalDetectorSolver.TriangulationEstimate estimate
    ) {
        if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mines of Divan")) {
            if (MetalDetectorMacroTask.detectorReading != null) {
                List<?> samplePositions = MetalDetectorMacroTask.detectorReading.getSamplePositions();
                if (samplePositions != null) {
                    Vec3 lastSample = (Vec3) CollectionsKt.last(samplePositions);
                    if (lastSample != null) {
                        return lastSample;
                    }
                }
            }
            return sampleNearbyStandablePoint();
        }
        if (!ensureDetectorReadingsFlowing(task)) {
            return null;
        }
        MetalDetectorSample reading = MetalDetectorSolver.INSTANCE.getDetectorReading();
        if (reading == null) {
            return null;
        }
        Vec3 firstPos = (Vec3) reading.getSamplePositions().get(0);
        if (estimate.getEstimateConfidence() != MetalDetectorSolver.EstimateConfidence.AMBIGUOUS
            || !reading.isSingleSample()
            || firstPos.distanceTo(MinecraftAccessor.getPlayer().position()) > 0.3) {
            return null;
        }
        Vec3 solverSuggested = MetalDetectorSolver.INSTANCE.getTARGET_POSITION();
        return solverSuggested != null ? solverSuggested : sampleNearbyStandablePoint();
    }

    private static boolean ensureDetectorReadingsFlowing(MetalDetectorMacroTask task) {
        if (MetalDetectorMacroTask.active) {
            if (!CooldownTimer.hasElapsedWithDefaults(MetalDetectorMacroTask.secondaryTimeoutTimer, false, 1, null)) {
                return false;
            }
            MetalDetectorMacroTask.active = false;
            HotbarSlotStack.invokeWithDefaults(
                HotbarSlotStack.INSTANCE,
                MetalDetectorMacroTask.selectedIndex,
                "metal-detector-macro",
                null,
                4,
                null
            );
            MetalDetectorMacroTask.pendingTimeoutTimer.reset();
            return false;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(MetalDetectorMacroTask.pendingTimeoutTimer, false, 1, null)) {
            return true;
        }
        int cycleCount = MetalDetectorMacroTask.counter++;
        if (cycleCount >= 3) {
            return task.failWithReason("The Metal Detector isn't giving any readings");
        }
        HotbarSlotStack.invokeWithDefaults(
            HotbarSlotStack.INSTANCE,
            (MetalDetectorMacroTask.selectedIndex + 1) % 8,
            "metal-detector-macro",
            null,
            4,
            null
        );
        MetalDetectorMacroTask.active = true;
        MetalDetectorMacroTask.secondaryTimeoutTimer.reset();
        return false;
    }

    static Vec3 sampleNearbyStandablePoint() {
        Vec3 origin = MinecraftAccessor.getPlayer().position();
        for (int attempt = 0; attempt < RANDOM_SAMPLE_ATTEMPTS; attempt++) {
            double angle = Random.Default.nextDouble(Math.PI * 2.0);
            double radius = Random.Default.nextDouble(4.0, 7.0);
            int targetX = (int) Math.floor(origin.x + Math.cos(angle) * radius);
            int targetY = (int) Math.floor(origin.y);
            int targetZ = (int) Math.floor(origin.z + Math.sin(angle) * radius);
            Vec3 resolved = MetalDetectorSolver.INSTANCE.resolvePosition(targetX, targetY, targetZ);
            if (resolved != null) {
                return resolved;
            }
        }
        return null;
    }

    static void tickTravelPhase(MetalDetectorMacroTask task) {
        BlockPos chestPos = task.resolveEstimatedChestPos();
        if (chestPos == null) {
            task.releaseRotationHandle();
            DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorNow();
            task.transitionPhase(MetalDetectorMacroTask.DetectorPhase.SCAN);
            return;
        }
        boolean blockedFootPos = DivanTreasureNavigator.INSTANCE.getTRACKED_SET().contains(
            MinecraftAccessor.getPlayer().blockPosition()
        );
        if (isReachableChestBlock(chestPos) && !blockedFootPos) {
            DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorNow();
            MetalDetectorMacroTask.activeCounter = 0;
            task.transitionPhase(MetalDetectorMacroTask.DetectorPhase.CLAIM);
            return;
        }
        DivanTreasureNavigator.NavigationOptions navOptions = new DivanTreasureNavigator.NavigationOptions(
            MetalDetectorMacroTask.settings.getTravel(),
            MetalDetectorMacroTask.settings.getRotationSpeed()
        );
        switch (DivanTreasureNavigator.INSTANCE.resolveStepOutcome(chestPos, navOptions)) {
            case MOVING -> {
                task.releaseRotationHandle();
                MetalDetectorMacroTask.activeTimeoutTimer.reset();
            }
            case ARRIVED -> handleNavigatorArrival(chestPos);
            case FAILED -> {
                task.releaseRotationHandle();
                task.failWithReason("Couldn't reach the treasure at " + chestPos.toShortString());
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static void handleNavigatorArrival(BlockPos chestPos) {
        MetalDetectorMacroTask.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(chestPos, MinecraftAccessor.getPlayer().blockInteractionRange()),
            new AimSettings(MetalDetectorMacroTask.settings.getRotationSpeed()),
            false,
            4,
            null
        );
        long arrivedElapsed = MetalDetectorMacroTask.activeTimeoutTimer.getElapsedDuration();
        if (WorldUtils.getBlockStateOrCached(chestPos).getBlock() instanceof ChestBlock
            || KotlinStdlib.durationCompare(arrivedElapsed, ARRIVAL_FALLBACK_DURATION) > 0) {
            DivanTreasureNavigator.INSTANCE.updateTreasureNavigator();
        }
    }

    static void tickClaimPhase(MetalDetectorMacroTask task) {
        BlockPos chestPos = task.resolveEstimatedChestPos();
        if (chestPos == null || !isReachableChestBlock(chestPos)) {
            RotationController.INSTANCE.stopIfRunning();
            task.releaseRotationHandle();
            task.transitionPhase(
                chestPos == null ? MetalDetectorMacroTask.DetectorPhase.SCAN : MetalDetectorMacroTask.DetectorPhase.TRAVEL
            );
            return;
        }
        if (MetalDetectorMacroTask.activeCounter >= 4) {
            task.retryTravelAfterFailedClaims();
            return;
        }
        RotationHandle handle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(chestPos, MinecraftAccessor.getPlayer().blockInteractionRange()),
            new AimSettings(
                MetalDetectorMacroTask.settings.getRotationSpeed(),
                true,
                false,
                null,
                MetalDetectorMacroTask::updateDetectorMacroNow,
                null,
                44,
                null
            ),
            false,
            4,
            null
        );
        MetalDetectorMacroTask.rotationHandle = handle;
        if (handle.isState()) {
            scheduleChestPunchIfReady(task, chestPos);
        }
    }

    private static void scheduleChestPunchIfReady(MetalDetectorMacroTask task, BlockPos chestPos) {
        if (!CooldownTimer.hasElapsedWithDefaults(MetalDetectorMacroTask.currentTimeoutTimer, false, 1, null)
            || !CooldownTimer.hasElapsedWithDefaults(MetalDetectorMacroTask.primaryTimeoutTimer, false, 1, null)) {
            return;
        }
        if (!task.isCurrentlyMovingOrWarping() && task.isHoldingDetectorSlot() && MinecraftAccessor.getPlayer().onGround()) {
            MetalDetectorMacroTask.activeCounter++;
            MetalDetectorMacroTask.currentTimeoutTimer.reset();
            MetalDetectorMacroTask.targetPos = chestPos;
        }
    }

    static boolean isReachableChestBlock(BlockPos pos) {
        if (!(WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof ChestBlock)) {
            return false;
        }
        return Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            pos,
            MinecraftAccessor.getPlayer().blockInteractionRange(),
            null,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2044,
            null
        ) != null;
    }

    static boolean shouldStashToolsNow() {
        List<?> stashSpecs = MetalDetectorMacroTask.settings != null ? MetalDetectorMacroTask.settings.getStash() : null;
        if (stashSpecs == null || stashSpecs.isEmpty()) {
            return false;
        }
        List<?> inventoryStacks = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        for (Object rawPair : stashSpecs) {
            Pair<?, ?> pair = (Pair<?, ?>) rawPair;
            ScavengedToolSpec spec = (ScavengedToolSpec) pair.component1();
            if (!containsMatchingTool(inventoryStacks, spec)) {
                return false;
            }
        }
        return true;
    }

    private static boolean containsMatchingTool(List<?> stacks, ScavengedToolSpec spec) {
        for (Object rawStack : stacks) {
            if (spec.canItemStack((ItemStack) rawStack)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    static void startToolStash(MetalDetectorMacroTask task) {
        DivanTreasureNavigator.INSTANCE.updateTreasureNavigatorNow();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        MetalDetectorMacroTask.currentActive = false;
        MetalDetectorMacroTask.activeLabel = null;
        task.transitionPhase(MetalDetectorMacroTask.DetectorPhase.STASH);
        List<BackpackStorageTask.SecondaryActionEntry> stashActions = new ArrayList<>();
        for (Object rawPair : MetalDetectorMacroTask.settings.getStash()) {
            Pair<?, ?> pair = (Pair<?, ?>) rawPair;
            ScavengedToolSpec spec = (ScavengedToolSpec) pair.component1();
            List<Integer> backpackIndices = (List<Integer>) pair.component2();
            stashActions.add(new BackpackStorageTask.SecondaryActionEntry(
                spec.getActiveLabel(),
                backpackIndices,
                stackObj -> spec.canItemStack((ItemStack) stackObj)
            ));
        }
        BackpackStorageTask.INSTANCE.processItems(
            stashActions,
            new BackpackStorageTask.PrimaryActionEntry(
                MetalDetectorMacroTask::updateDetectorMacro,
                errObj -> MetalDetectorMacroTask.handleTextNow((String) errObj)
            )
        );
    }

    static void tickStashPhase(MetalDetectorMacroTask task) {
        if (MetalDetectorMacroTask.activeLabel != null) {
            task.failWithReason("Couldn't stash tools: " + MetalDetectorMacroTask.activeLabel);
            return;
        }
        long stashElapsed = MetalDetectorMacroTask.activeTimeoutTimer.getElapsedDuration();
        boolean finishedStashing = MetalDetectorMacroTask.currentActive
            || (!BackpackStorageTask.INSTANCE.isRunning()
                && KotlinStdlib.durationCompare(stashElapsed, STASH_SETTLE_DURATION) > 0);
        if (finishedStashing) {
            task.transitionPhase(MetalDetectorMacroTask.DetectorPhase.SCAN);
        }
    }
}
