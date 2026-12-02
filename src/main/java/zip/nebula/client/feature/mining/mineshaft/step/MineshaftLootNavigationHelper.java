package zip.nebula.client.feature.mining.mineshaft.step;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.block.ClearStandingSpaceTask;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseLootStrategy;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftWalkPlanner;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunCounters;
import zip.nebula.client.feature.mining.vein.route.TunnelOpeningPlanner;
import zip.nebula.client.feature.miningqol.core.CorpseEntry;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PackedBlockPos;

@SuppressWarnings({"rawtypes", "unchecked"})
final class MineshaftLootNavigationHelper {

    private MineshaftLootNavigationHelper() {
    }

    static MineshaftStepOutcome tickApproachCorpse(MineshaftLootStep step, CorpseEntry corpseEntry, long tick) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        MineshaftRunCounters counters = step.getMineshaftContext().getOrCreateCorpseAttempt(corpseEntry.getGridCell());
        ArmorStand activeStand = resolveActiveArmorStand(corpseEntry);
        AABB bounds = resolveCorpseBounds(step, corpseEntry, activeStand);
        step.amount = activeStand != null ? (double) activeStand.getEyeHeight() : null;
        Vec3 eyePos = player.getEyePosition();
        if (step.secondaryEnabled) {
            if (activeStand != null
                    && MiningPositionHelper.distanceToBox(bounds, eyePos) <= player.entityInteractionRange()) {
                return tickInteractArmorStand(step, activeStand, bounds, counters, tick);
            }
            step.resetInteractionAndNavigation();
            counters.setSecondaryCount(counters.getSecondaryCount() + 1);
        }
        if (canImmediatelyInteractFromGround(step, player, activeStand, bounds, eyePos)) {
            step.enterInteractionReadyState();
            return tickInteractArmorStand(step, activeStand, bounds, counters, tick);
        }
        return tickMoveTowardCorpse(step, corpseEntry, activeStand, bounds, counters, tick);
    }

    private static ArmorStand resolveActiveArmorStand(CorpseEntry corpseEntry) {
        ArmorStand stand = corpseEntry.getArmorStand();
        return stand != null && !stand.isRemoved() ? stand : null;
    }

    private static AABB resolveCorpseBounds(MineshaftLootStep step, CorpseEntry corpseEntry, ArmorStand activeStand) {
        if (activeStand != null) {
            AABB standBox = activeStand.getBoundingBox();
            if (standBox != null) {
                return standBox;
            }
        }
        return step.makeArmorStandBounds(corpseEntry.getPosition());
    }

    private static boolean canImmediatelyInteractFromGround(
            MineshaftLootStep step,
            LocalPlayer player,
            ArmorStand activeStand,
            AABB bounds,
            Vec3 eyePos) {
        return activeStand != null
                && player.onGround()
                && !step.trackedSet.contains(player.blockPosition())
                && MiningPositionHelper.distanceToBox(bounds, eyePos) <= 2.7
                && MiningPositionHelper.isWithinInteractionReachDefault(bounds, eyePos, 0.0, 4, null)
                && canReachBounds(step, bounds);
    }

    private static MineshaftStepOutcome tickMoveTowardCorpse(
            MineshaftLootStep step,
            CorpseEntry corpseEntry,
            ArmorStand activeStand,
            AABB bounds,
            MineshaftRunCounters counters,
            long tick) {
        if (tick < step.extraTimestamp) {
            return MineshaftStepOutcome.RUNNING;
        }
        if (step.position == null && step.blockPos == null && ClearStandingSpaceTask.isReady()) {
            return tickClearWedgedSpace(step, counters, tick);
        }
        step.altTimestamp = null;
        if (step.position == null && step.mineshaftWalkPlanner.isAltEntry() && !step.extraEnabled) {
            return tickTunnelWalkPlan(step, corpseEntry, counters, tick, null);
        }
        step.extraEnabled = false;
        Vec3 standTarget = step.position;
        if (standTarget == null) {
            CorpseLootStrategy strategy = MiningPositionHelper.planApproachToTarget(
                    bounds,
                    step.trackedSet,
                    step.altEntry,
                    resolveAimHeight(step, bounds));
            if (strategy instanceof CorpseLootStrategy.Unreachable unreachable) {
                return tickTunnelWalkPlan(step, corpseEntry, counters, tick, unreachable);
            }
            if (Objects.equals(strategy, CorpseLootStrategy.Helper.INSTANCE)) {
                return step.giveUpCorpse(corpseEntry.getGridCell(), "no cell within reach of it");
            }
            if (!(strategy instanceof CorpseLootStrategy.At atStrategy)) {
                throw new NoWhenBranchMatchedException();
            }
            standTarget = adoptApproachCell(step, atStrategy);
        }
        return advanceNavigationPhaseToCorpse(step, corpseEntry, activeStand, bounds, counters, standTarget, tick);
    }

    private static MineshaftStepOutcome advanceNavigationPhaseToCorpse(
            MineshaftLootStep step,
            CorpseEntry corpseEntry,
            ArmorStand activeStand,
            AABB bounds,
            MineshaftRunCounters counters,
            Vec3 standTarget,
            long tick) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        MineshaftNavigationHelper.Phase navPhase = step.noLeaps.resolvePhaseForVec(
                standTarget,
                0.4,
                bounds.getCenter(),
                tick);
        switch (navPhase) {
            case WALKING -> {
            }
            case FAILED -> recordFailedWalkCell(step, counters, standTarget, step.noLeaps.getLabel(), tick);
            case ARRIVED -> {
                if (activeStand != null) {
                    MineshaftStepOutcome arrivedOutcome = handleArrivedAtCorpseStand(
                            step,
                            player,
                            activeStand,
                            bounds,
                            counters,
                            standTarget,
                            tick);
                    if (arrivedOutcome != null) {
                        return arrivedOutcome;
                    }
                }
            }
        }
        if (activeStand == null) {
            updateMissingStandProximityTimer(step, corpseEntry.getPosition(), counters, tick);
        } else {
            step.fallbackTimestamp = null;
        }
        return MineshaftStepOutcome.RUNNING;
    }

    private static MineshaftStepOutcome handleArrivedAtCorpseStand(
            MineshaftLootStep step,
            LocalPlayer player,
            ArmorStand activeStand,
            AABB bounds,
            MineshaftRunCounters counters,
            Vec3 standTarget,
            long tick) {
        if (MiningPositionHelper.distanceToBox(bounds, player.getEyePosition()) > player.entityInteractionRange()) {
            recordFailedWalkCell(step, counters, standTarget, "it ended out of reach", tick);
            return null;
        }
        step.enterInteractionReadyState();
        boolean reachable = canReachBounds(step, bounds)
                && MiningPositionHelper.isWithinInteractionReach(
                        bounds,
                        player.getEyePosition(),
                        player.entityInteractionRange());
        if (!reachable) {
            MineshaftStepOutcome drillOutcome = tryBreakCorpseObstruction(step, bounds, counters);
            if (drillOutcome != null) {
                return drillOutcome;
            }
        }
        return tickInteractArmorStand(step, activeStand, bounds, counters, tick);
    }

    static Vec3 adoptApproachCell(MineshaftLootStep step, CorpseLootStrategy.At atStrategy) {
        step.mineshaftWalkPlanner.updateActiveJob();
        step.position = atStrategy.getCell();
        BlockPos blocker = atStrategy.getBlocker();
        if (blocker != null) {
            String standStr = BlockPos.containing(atStrategy.getCell()).toShortString();
            String blockName = MinecraftAccessor.getLevel().getBlockState(blocker).getBlock().getName().getString();
            NebulaChatLogger.logText(
                    "Mineshaft",
                    "Loot: standing at " + standStr + " to break " + blockName
                            + " at " + blocker.toShortString() + " in front of the corpse");
        }
        return atStrategy.getCell();
    }

    private static boolean canReachBounds(MineshaftLootStep step, AABB bounds) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return MiningPositionHelper.canReachTargetDefault(
                bounds,
                player.position(),
                0.0,
                resolveAimHeight(step, bounds),
                player.isShiftKeyDown(),
                4,
                null);
    }

    private static double resolveAimHeight(MineshaftLootStep step, AABB bounds) {
        return step.amount != null ? step.amount : MiningPositionHelper.getDefaultAimHeight(bounds);
    }

    private static MineshaftStepOutcome tickTunnelWalkPlan(
            MineshaftLootStep step,
            CorpseEntry corpseEntry,
            MineshaftRunCounters counters,
            long tick,
            CorpseLootStrategy.Unreachable unreachable) {
        if (!step.mineshaftWalkPlanner.isAltEntry()) {
            MineshaftStepOutcome initOutcome = startTunnelWalkPlanIfPossible(step, corpseEntry, counters, unreachable);
            if (initOutcome != null) {
                return initOutcome;
            }
        }
        MineshaftWalkPlanner.Contract contract = step.mineshaftWalkPlanner.resolveExtraEntry(step.auxTimestamp);
        if (Objects.equals(contract, MineshaftWalkPlanner.Contract.WaitSpec.INSTANCE)) {
            return MineshaftStepOutcome.RUNNING;
        }
        if (contract instanceof MineshaftWalkPlanner.Contract.Mine mineContract) {
            step.noLeaps.updateStatePrimary();
            step.secondaryPosition = null;
            return startBlockDrill(step, mineContract.getBlock(), counters, true, null);
        }
        if (contract instanceof MineshaftWalkPlanner.Contract.Walk walkContract) {
            return tickWalkToTunnelWaypoint(step, walkContract.getFeet(), counters, tick);
        }
        if (Objects.equals(contract, MineshaftWalkPlanner.Contract.UsedSpec.INSTANCE)) {
            step.mineshaftWalkPlanner.updateActiveJob();
            return MineshaftStepOutcome.RUNNING;
        }
        if (contract instanceof MineshaftWalkPlanner.Contract.Stop stopContract) {
            return step.giveUpCorpse(corpseEntry.getGridCell(), stopContract.getWhy());
        }
        throw new NoWhenBranchMatchedException();
    }

    private static MineshaftStepOutcome startTunnelWalkPlanIfPossible(
            MineshaftLootStep step,
            CorpseEntry corpseEntry,
            MineshaftRunCounters counters,
            CorpseLootStrategy.Unreachable unreachable) {
        if (unreachable == null || unreachable.getCells() == null) {
            return MineshaftStepOutcome.RUNNING;
        }
        List cells = unreachable.getCells();
        int remainingBudget = 32 - counters.getExtraCount();
        if (remainingBudget <= 0) {
            return step.giveUpCorpse(corpseEntry.getGridCell(), "32 blocks broken and still no way");
        }
        if (counters.getAuxCount() >= 12) {
            return step.giveUpCorpse(corpseEntry.getGridCell(), "12 plans and still no way");
        }
        counters.setAuxCount(counters.getAuxCount() + 1);
        step.mineshaftWalkPlanner.updateBlockPos(
                BlockPos.containing(corpseEntry.getPosition()),
                cells,
                remainingBudget,
                counters.getTrackedSet());
        step.secondaryPosition = null;
        NebulaChatLogger.logText(
                "Mineshaft",
                "Loot: no cell a walk reaches near the corpse at "
                        + step.formatShaftPoint(corpseEntry.getGridCell())
                        + ", planning a way (" + cells.size() + " cells in reach)");
        return null;
    }

    private static MineshaftStepOutcome tickWalkToTunnelWaypoint(
            MineshaftLootStep step,
            Vec3 waypointFeet,
            MineshaftRunCounters counters,
            long tick) {
        switch (step.noLeaps.resolvePhaseForVec(waypointFeet, 0.4, null, tick)) {
            case WALKING -> {
            }
            case FAILED -> {
                step.mineshaftWalkPlanner.updateActiveJob();
                recordFailedWalkCell(step, counters, waypointFeet, step.noLeaps.getLabel(), tick);
            }
            case ARRIVED -> {
                if (Objects.equals(step.secondaryPosition, waypointFeet)) {
                    step.mineshaftWalkPlanner.updateActiveJob();
                    recordFailedWalkCell(
                            step,
                            counters,
                            waypointFeet,
                            "the way's next block is out of reach from its cell",
                            tick);
                } else {
                    step.secondaryPosition = waypointFeet;
                }
            }
        }
        return MineshaftStepOutcome.RUNNING;
    }

    static MineshaftStepOutcome tickClearWedgedSpace(
            MineshaftLootStep step,
            MineshaftRunCounters counters,
            long tick) {
        long startTick = step.altTimestamp != null ? step.altTimestamp : tick;
        step.altTimestamp = startTick;
        if (!ClearStandingSpaceTask.isReadyPrimary() && tick - startTick < 20L) {
            return MineshaftStepOutcome.RUNNING;
        }
        step.altTimestamp = null;
        BlockPos clearTarget = counters.getExtraCount() < 32
                ? ClearStandingSpaceTask.resolveBlockPosForContext(
                        MiningPositionHelper.getWORLD_BLOCK_SAMPLER(),
                        step.altEntry)
                : null;
        if (clearTarget != null) {
            return startBlockDrill(
                    step,
                    clearTarget,
                    counters,
                    true,
                    ClearStandingSpaceTask.transformLabel("Loot", clearTarget));
        }
        BlockPos playerBlock = MinecraftAccessor.getPlayer().blockPosition();
        step.blockPos = playerBlock;
        String detail = counters.getExtraCount() >= 32 ? "32 blocks broken" : "nothing to break";
        NebulaChatLogger.logText(
                "Mineshaft",
                "Loot: wedged at " + playerBlock.toShortString() + ", " + detail + ", walking from here anyway");
        return MineshaftStepOutcome.RUNNING;
    }

    private static MineshaftStepOutcome tickInteractArmorStand(
            MineshaftLootStep step, ArmorStand armorStand, AABB bounds, MineshaftRunCounters counters, long tick) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        AimSettings aimSettings = new AimSettings(
                MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, step.task, null, 44, null);
        RotationHandle handle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE, new EntityAim(armorStand, player.entityInteractionRange()), aimSettings, false, 4, null);
        step.secondaryEntry = handle;
        if (step.secondaryTimestamp != null) {
            return tick - step.secondaryTimestamp >= 10L
                    ? abandonCurrentCellAndReset(step, counters)
                    : MineshaftStepOutcome.RUNNING;
        }
        boolean clearLine = canReachBounds(step, bounds);
        MineshaftStepOutcome drillOutcome = checkAndBreakInteractObstruction(step, player, bounds, counters, clearLine, tick);
        if (drillOutcome != null) {
            return drillOutcome;
        }
        if (handle.isState() && clearLine) {
            Function1 hitCheck = hit -> MineshaftLootStep.canHandleArmorStand(armorStand, (HitResult) hit);
            Function0 onClicked = () -> MineshaftLootStep.resolveSecondaryTimestamp(step, tick);
            step.scheduleWaitCondition(false, hitCheck, onClicked);
        }
        if (InteractionChecks.isNoScreenOpen() && ++step.count >= 80) {
            return abandonCurrentCellAndReset(step, counters);
        }
        return MineshaftStepOutcome.RUNNING;
    }

    private static MineshaftStepOutcome checkAndBreakInteractObstruction(
            MineshaftLootStep step,
            LocalPlayer player,
            AABB bounds,
            MineshaftRunCounters counters,
            boolean clearLine,
            long tick) {
        boolean obstructed = !clearLine
                || step.altEnabled
                || !MiningPositionHelper.isWithinInteractionReach(bounds, player.getEyePosition(), player.entityInteractionRange());
        if (!obstructed) {
            step.timestamp = null;
        } else if (step.timestamp == null) {
            step.timestamp = tick;
        }
        if (step.timestamp != null && (ClearStandingSpaceTask.isReadyPrimary() || tick - step.timestamp >= 20L)) {
            return tryBreakCorpseObstruction(step, bounds, counters);
        }
        return null;
    }

    private static MineshaftStepOutcome tryBreakCorpseObstruction(
            MineshaftLootStep step,
            AABB bounds,
            MineshaftRunCounters counters) {
        if (step.noDrillOn.isReady()) {
            return MineshaftStepOutcome.RUNNING;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        BlockPos obstruction = MiningPositionHelper.findObstructingBlock(
                bounds,
                player.position(),
                player.getEyePosition(),
                resolveAimHeight(step, bounds),
                player.isShiftKeyDown());
        if (obstruction == null) {
            return null;
        }
        boolean safe = MiningPositionHelper.canSafelyBreakObstruction(
                obstruction,
                player.position(),
                player.getBoundingBox(),
                player.isShiftKeyDown(),
                step.altEntry);
        if (!safe) {
            return abandonCurrentCellAndReset(step, counters);
        }
        BlockState state = MinecraftAccessor.getLevel().getBlockState(obstruction);
        Long lastBrokenEncoded = counters.getTimestamp();
        boolean sameAsLast = lastBrokenEncoded != null && obstruction.asLong() == lastBrokenEncoded;
        if (!sameAsLast && counters.getFallbackCount() >= 6) {
            return step.giveUpCorpse(step.entry, "6 blocks uncovered");
        }
        if (!sameAsLast) {
            counters.setFallbackCount(counters.getFallbackCount() + 1);
        }
        String blockName = state.getBlock().getName().getString();
        String logMsg = "Loot: breaking " + blockName + " at " + obstruction.toShortString()
                + " in front of the corpse (uncover " + counters.getFallbackCount() + ")";
        return startBlockDrill(step, obstruction, counters, false, logMsg);
    }

    static MineshaftStepOutcome startBlockDrill(
            MineshaftLootStep step,
            BlockPos pos,
            MineshaftRunCounters counters,
            boolean isTunnelBreak,
            String customLogMessage) {
        if (step.noDrillOn.isReady()) {
            return MineshaftStepOutcome.RUNNING;
        }
        List<PackedBlockPos> standingCells = collectPackedStandingCells();
        boolean unsafeStep = TunnelOpeningPlanner.INSTANCE.isSafeToBreakStep(
                MiningPositionHelper.getWORLD_BLOCK_SAMPLER(),
                step.altEntry,
                new PackedBlockPos(pos.getX(), pos.getY(), pos.getZ()),
                standingCells);
        if (unsafeStep) {
            return isTunnelBreak
                    ? markRepeatedMissedTunnelBlock(step, pos, counters)
                    : abandonCurrentCellAndReset(step, counters);
        }
        Integer preferredMineSlot = step.getMineshaftContext().getPreferredMineSlot();
        if (preferredMineSlot == null) {
            return step.giveUpCorpse(step.entry, "no drill on the hotbar");
        }
        prepareStepForDrilling(step, pos, counters, isTunnelBreak, preferredMineSlot);
        String logMessage = customLogMessage != null
                ? customLogMessage
                : "Loot: breaking " + MinecraftAccessor.getLevel().getBlockState(pos).getBlock().getName().getString()
                        + " at " + pos.toShortString() + " to open the way";
        NebulaChatLogger.logText("Mineshaft", logMessage);
        return tickActiveBlockDrill(step);
    }

    private static List<PackedBlockPos> collectPackedStandingCells() {
        Iterable standing = ClearStandingSpaceTask.resolveItemSetForBounds(null, 1, null);
        List<PackedBlockPos> packed = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(standing, 10));
        for (Object item : standing) {
            BlockPos blockPos = (BlockPos) item;
            packed.add(new PackedBlockPos(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
        }
        return packed;
    }

    private static void prepareStepForDrilling(
            MineshaftLootStep step,
            BlockPos pos,
            MineshaftRunCounters counters,
            boolean isTunnelBreak,
            int drillSlot) {
        step.noLeaps.updateStatePrimary();
        if (step.secondaryEntry != null) {
            step.secondaryEntry.processTarget();
        }
        step.secondaryEntry = null;
        step.cancelWaitCondition();
        Long lastTimestamp = counters.getTimestamp();
        boolean sameBlock = lastTimestamp != null && pos.asLong() == lastTimestamp;
        if (isTunnelBreak && !sameBlock) {
            counters.setExtraCount(counters.getExtraCount() + 1);
        }
        counters.setTimestamp(pos.asLong());
        step.secondaryCount = MinecraftAccessor.getPlayer().getBlockY();
        step.fallbackEnabled = isTunnelBreak;
        step.noDrillOn.applyBlockPos(pos, drillSlot);
    }

    static MineshaftStepOutcome tickActiveBlockDrill(MineshaftLootStep step) {
        BlockPos targetBlock = step.noDrillOn.getBlockPos();
        MineshaftRunCounters counters = step.getMineshaftContext().getOrCreateCorpseAttempt(step.entry);
        return switch (step.noDrillOn.getWorkingOption()) {
            case WORKING -> MineshaftStepOutcome.RUNNING;
            case BROKEN -> {
                counters.setTimestamp(null);
                step.auxTimestamp = null;
                step.count = 0;
                step.timestamp = null;
                step.altEnabled = false;
                if (step.fallbackEnabled) {
                    step.mineshaftWalkPlanner.setMineshaftGrid(targetBlock);
                    step.position = null;
                    step.extraEnabled = true;
                    if (MinecraftAccessor.getPlayer().getBlockY() != step.secondaryCount) {
                        step.mineshaftWalkPlanner.updateActiveJob();
                    }
                }
                yield MineshaftStepOutcome.RUNNING;
            }
            case CAPPED -> {
                counters.getTrackedSet().add(targetBlock.asLong());
                counters.setTimestamp(null);
                step.auxTimestamp = null;
                if (step.fallbackEnabled) {
                    step.mineshaftWalkPlanner.updateActiveJob();
                    yield MineshaftStepOutcome.RUNNING;
                }
                yield abandonCurrentCellAndReset(step, counters);
            }
            case MISSED -> {
                if (step.fallbackEnabled) {
                    yield markRepeatedMissedTunnelBlock(step, targetBlock, counters);
                }
                counters.setSecondaryCount(counters.getSecondaryCount() + 1);
                step.resetInteractionAndNavigation();
                yield MineshaftStepOutcome.RUNNING;
            }
        };
    }

    private static MineshaftStepOutcome markRepeatedMissedTunnelBlock(
            MineshaftLootStep step,
            BlockPos pos,
            MineshaftRunCounters counters) {
        long encoded = pos.asLong();
        if (step.auxTimestamp != null && step.auxTimestamp == encoded) {
            step.auxTimestamp = null;
            counters.setTimestamp(null);
            counters.getTrackedSet().add(encoded);
            step.mineshaftWalkPlanner.updateActiveJob();
        } else {
            step.auxTimestamp = encoded;
        }
        return MineshaftStepOutcome.RUNNING;
    }

    static MineshaftStepOutcome abandonCurrentCellAndReset(
            MineshaftLootStep step,
            MineshaftRunCounters counters) {
        counters.setAltCount(counters.getAltCount() + 1);
        step.trackedSet.add(MinecraftAccessor.getPlayer().blockPosition());
        if (step.position != null) {
            step.trackedSet.add(BlockPos.containing(step.position));
        }
        step.position = null;
        step.resetInteractionAndNavigation();
        return MineshaftStepOutcome.RUNNING;
    }

    static void recordFailedWalkCell(
            MineshaftLootStep step, MineshaftRunCounters counters, Vec3 failedTarget, String reason, long tick) {
        BlockPos wedgedPos = step.blockPos;
        if (wedgedPos != null && MinecraftAccessor.getPlayer().blockPosition().distManhattan(wedgedPos) <= 1) {
            step.noLeaps.updateStatePrimary();
            step.text = "wedged at " + wedgedPos.toShortString()
                    + ", nothing frees me (the walk from there failed, " + reason + ")";
            return;
        }
        counters.setCount(counters.getCount() + 1);
        step.trackedSet.add(BlockPos.containing(failedTarget));
        step.position = null;
        step.noLeaps.updateStatePrimary();
        step.extraTimestamp = tick + 20L;
    }

    private static void updateMissingStandProximityTimer(
            MineshaftLootStep step, Vec3 corpseVec, MineshaftRunCounters counters, long tick) {
        if (MinecraftAccessor.getPlayer().position().distanceTo(corpseVec) > 12.0) {
            step.fallbackTimestamp = null;
            return;
        }
        long startTick = step.fallbackTimestamp != null ? step.fallbackTimestamp : tick;
        step.fallbackTimestamp = startTick;
        if (tick - startTick >= 40L) {
            step.fallbackTimestamp = tick;
            counters.setCount(counters.getCount() + 1);
        }
    }

    static MineshaftStepOutcome tickExploreCandidateSpot(
            MineshaftLootStep step, ShaftPoint candidateSpot, long tick) {
        MineshaftRunCounters counters = step.getMineshaftContext().getOrCreateCorpseAttempt(candidateSpot);
        if (counters.getCount() >= 3) {
            return step.dismissCandidateSpot(candidateSpot, "3 walks failed");
        }
        Vec3 spotVec = MineshaftVectorUtil.toVec3(candidateSpot);
        AABB bounds = step.makeArmorStandBounds(spotVec);
        step.amount = null;
        if (tick >= step.extraTimestamp) {
            MineshaftStepOutcome navOutcome = stepTowardCandidateSpot(step, candidateSpot, spotVec, bounds, counters, tick);
            if (navOutcome != null) {
                return navOutcome;
            }
        }
        if (MinecraftAccessor.getPlayer().position().distanceTo(spotVec) > 12.0) {
            step.fallbackTimestamp = null;
            return MineshaftStepOutcome.RUNNING;
        }
        long nearbySince = step.fallbackTimestamp != null ? step.fallbackTimestamp : tick;
        step.fallbackTimestamp = nearbySince;
        return tick - nearbySince >= 40L
                ? step.dismissCandidateSpot(candidateSpot, "no corpse showed up there")
                : MineshaftStepOutcome.RUNNING;
    }

    private static MineshaftStepOutcome stepTowardCandidateSpot(
            MineshaftLootStep step, ShaftPoint candidateSpot, Vec3 spotVec, AABB bounds, MineshaftRunCounters counters, long tick) {
        if (step.position == null && step.blockPos == null && ClearStandingSpaceTask.isReady()) {
            return tickClearWedgedSpace(step, counters, tick);
        }
        step.altTimestamp = null;
        Vec3 targetVec = step.position;
        if (targetVec == null) {
            targetVec = resolveCandidateApproachTarget(step, spotVec, bounds);
            if (targetVec == null) {
                return step.dismissCandidateSpot(
                        candidateSpot,
                        step.position == null ? "no cell near it a walk reaches" : "no cell to stand on near it");
            }
        }
        if (step.noLeaps.resolvePhaseForVec(targetVec, 0.4, bounds.getCenter(), tick)
                == MineshaftNavigationHelper.Phase.FAILED) {
            recordFailedWalkCell(step, counters, targetVec, step.noLeaps.getLabel(), tick);
        }
        return null;
    }

    private static Vec3 resolveCandidateApproachTarget(MineshaftLootStep step, Vec3 spotVec, AABB bounds) {
        CorpseLootStrategy strategy = MiningPositionHelper.planApproachToTargetDefault(
                bounds, step.trackedSet, step.altEntry, 0.0, 8, null);
        if (strategy instanceof CorpseLootStrategy.At atStrategy) {
            return adoptApproachCell(step, atStrategy);
        }
        if (strategy instanceof CorpseLootStrategy.Unreachable unreachable) {
            Vec3 partialFeet = extractCloseWalkEndpoint(unreachable.getWalk(), spotVec);
            step.position = partialFeet;
            return partialFeet;
        }
        if (Objects.equals(strategy, CorpseLootStrategy.Helper.INSTANCE)) {
            Vec3 standPos = MiningPositionHelper.findBestStandPosition(bounds, false, step.trackedSet);
            if (standPos == null) {
                step.position = Vec3.ZERO;
                return null;
            }
            step.position = standPos;
            return standPos;
        }
        throw new NoWhenBranchMatchedException();
    }

    private static Vec3 extractCloseWalkEndpoint(WalkPath walk, Vec3 spotVec) {
        if (walk == null || walk.getRaw() == null) {
            return null;
        }
        PathPoint lastPoint = (PathPoint) CollectionsKt.lastOrNull(walk.getRaw());
        Vec3 feet = lastPoint != null ? lastPoint.getFeet() : null;
        return feet != null && feet.distanceTo(spotVec) <= 12.0 ? feet : null;
    }
}
