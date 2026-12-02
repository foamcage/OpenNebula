package zip.nebula.client.feature.autonucleus.temple;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

/**
 * Extracted step orchestration and plan readiness routines for {@link DiggingState}.
 */
final class DiggingStateTasks {
    private static final double ETHERWARP_ORIGIN_TOLERANCE_SQR = 0.16000000000000003;
    private static final int MAX_REPLAN_ATTEMPTS = 240;

    private DiggingStateTasks() {
    }

    static void tickStep(DiggingState self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || self.auxEnabled) {
            return;
        }
        if (self.extraEnabled) {
            if (EtherwarpExecutorTask.INSTANCE.isRunning()) {
                return;
            }
            self.extraEnabled = false;
            self.secondaryPosition = null;
        }

        if (checkAndHandleStuckWalk(self, player)) {
            return;
        }

        Vec3 etherwarpOrigin = self.secondaryPosition;
        BlockPos etherwarpTarget = self.blockPos;
        if (etherwarpOrigin != null && etherwarpTarget != null) {
            tickEtherwarpApproach(self, player, etherwarpOrigin, etherwarpTarget);
            return;
        }
        if (self.items.isEmpty()) {
            self.shouldStateReady();
            return;
        }
        DiggingStepExecutor.tickActivePlan(self, player, etherwarpTarget);
    }

    private static boolean checkAndHandleStuckWalk(DiggingState self, LocalPlayer player) {
        Vec3 moveDelta = self.altPosition != null ? player.position().subtract(self.altPosition) : null;
        boolean walkingWithoutProgress = self.nucleusTravelFallback.getBlockPos() != null
                && moveDelta != null
                && moveDelta.horizontalDistanceSqr() <= 1.0
                && ((!player.onGround() && !player.onClimbable()) || Math.abs(moveDelta.y) <= 1.0);
        if (!walkingWithoutProgress) {
            boolean hasActiveWalk = self.nucleusTravelFallback.getBlockPos() != null;
            self.altPosition = hasActiveWalk ? player.position() : null;
            self.cooldownTimer.reset();
            return false;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(self.cooldownTimer, false, 1, null)) {
            return false;
        }
        handleStuckWalkTimeout(self, player);
        return true;
    }

    @SuppressWarnings("unchecked")
    private static void handleStuckWalkTimeout(DiggingState self, LocalPlayer player) {
        BlockPos currentPos = player.blockPosition();
        self.nucleusTravelFallback.updateBlockPos();
        self.altPosition = null;
        if (self.secondaryPosition != null) {
            NebulaChatLogger.logText(
                    self.getStepName(),
                    "The walk to " + PowderMacroLogger.INSTANCE.resolveText(self.secondaryPosition)
                            + " for the etherwarp got stuck at "
                            + PowderMacroLogger.INSTANCE.resolveVarGetY(currentPos)
                            + ", taking the way"
            );
            self.secondaryPosition = null;
            return;
        }

        self.auxCount++;
        if (self.auxCount > 3) {
            finishRepeatedlyStuckWalk(self, currentPos);
            return;
        }

        BlockPos nextStep = (BlockPos) CollectionsKt.getOrNull(self.items, self.count + 1);
        if (nextStep != null && Objects.equals(self.items.get(self.count), currentPos)) {
            self.secondaryTrackedSet.add(nextStep);
        }
        self.secondaryText = "the walk got stuck at " + PowderMacroLogger.INSTANCE.resolveVarGetY(currentPos);
    }

    private static void finishRepeatedlyStuckWalk(DiggingState self, BlockPos currentPos) {
        BlockPos goalPos = (BlockPos) CollectionsKt.lastOrNull(self.items);
        String goalText = goalPos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(goalPos) : null;
        String currentText = PowderMacroLogger.INSTANCE.resolveVarGetY(currentPos);
        NebulaChatLogger.logText(
                self.getStepName(),
                "The walk to " + goalText + " keeps getting stuck, now at " + currentText
        );
        if (self.enabled) {
            self.completeStep();
        } else {
            self.failStep("Couldn't get to " + self.text + ", the walk there got stuck at " + currentText + ".");
        }
    }

    private static void tickEtherwarpApproach(
            DiggingState self,
            LocalPlayer player,
            Vec3 etherwarpOrigin,
            BlockPos etherwarpTarget
    ) {
        if (self.nucleusTravelFallback.getBlockPos() != null) {
            return;
        }
        if (player.position().distanceToSqr(etherwarpOrigin) > ETHERWARP_ORIGIN_TOLERANCE_SQR) {
            advanceTowardEtherwarpOrigin(self, player, etherwarpOrigin);
            return;
        }
        if (player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() <= 1.0E-4) {
            tryTriggerEtherwarp(self, player, etherwarpTarget);
        }
    }

    private static void advanceTowardEtherwarpOrigin(
            DiggingState self,
            LocalPlayer player,
            Vec3 etherwarpOrigin
    ) {
        self.secondaryCount++;
        if (self.secondaryCount > 3) {
            NebulaChatLogger.logText(
                    self.getStepName(),
                    "The walk to " + PowderMacroLogger.INSTANCE.resolveText(etherwarpOrigin)
                            + " for the etherwarp ends short of it at "
                            + PowderMacroLogger.INSTANCE.resolveText(player.position())
                            + ", taking the way"
            );
            self.secondaryPosition = null;
            return;
        }
        NucleusTravelFallback.invokeWithDefaults(
                self.nucleusTravelFallback,
                BlockPos.containing(etherwarpOrigin).below(),
                0.3,
                null,
                false,
                12,
                null
        );
    }

    private static void tryTriggerEtherwarp(DiggingState self, LocalPlayer player, BlockPos etherwarpTarget) {
        Vec3 eyePos = player.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, null, 1, null), 0.0);
        boolean canAimAtTarget = RaycastUtil.INSTANCE.getEtherwarpRange() != null
                && Rotation.Companion.applyWithDefaults(
                        Rotation.COMPANION, etherwarpTarget, eyePos, false, 0.0, 0.0F, 28, null
                ) != null;
        if (!canAimAtTarget) {
            NebulaChatLogger.logText(
                    self.getStepName(),
                    "No view onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(etherwarpTarget)
                            + " from " + PowderMacroLogger.INSTANCE.resolveText(player.position())
                            + ", taking the way"
            );
            self.secondaryPosition = null;
            return;
        }

        NebulaChatLogger.logText(
                self.getStepName(),
                "Etherwarping onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(etherwarpTarget)
                        + " from " + PowderMacroLogger.INSTANCE.resolveText(player.position())
        );
        self.extraEnabled = true;
        EtherwarpExecutorTask.INSTANCE.handleBlockPos(
                etherwarpTarget,
                new EtherwarpExecutorTask.EtherwarpSettings(
                        () -> DiggingState.updateExtraEnabled(self),
                        () -> DiggingState.updateEtherwarpOnto(self, etherwarpTarget)
                )
        );
    }

    static boolean shouldStateReady(DiggingState self) {
        BlockPos guardianPos = (BlockPos) self.callback.invoke();
        if (guardianPos == null) {
            self.failStep("Where the Kalhuiki Door Guardian stands isn't known.");
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        BlockPos playerPos = player.blockPosition();
        if (playerPos == null) {
            return false;
        }

        if (self.fallbackEnabled) {
            pruneUnreachableFallbackStep(self, player);
        }
        resetPlanningCounters(self);
        if (self.extendedCount > MAX_REPLAN_ATTEMPTS) {
            return handleReplanLimitReached(self);
        }
        if (!validateSkipPreconditions(self)) {
            return false;
        }
        return evaluateBridgedAndUnbridgedPlans(self, playerPos, guardianPos);
    }

    @SuppressWarnings("unchecked")
    private static void pruneUnreachableFallbackStep(DiggingState self, LocalPlayer player) {
        self.fallbackEnabled = false;
        int lastIndex = CollectionsKt.getLastIndex(self.items);
        for (int idx = self.count + 1; idx <= lastIndex; idx++) {
            BlockPos stepPos = (BlockPos) self.items.get(idx);
            if (DiggingState.COMPANION.matchesBlockPos(stepPos.below())) {
                break;
            }
            BlockPos prevPos = (BlockPos) self.items.get(idx - 1);
            if (hasObstructedTransition(prevPos, stepPos)) {
                break;
            }
            boolean canWalk = PathfindingEngine.canPathfindingEngine(
                    PathfindingEngine.INSTANCE,
                    player.position(),
                    Vec3.atBottomCenterOf((Vec3i) stepPos),
                    0,
                    0.0F,
                    false,
                    28,
                    null
            );
            if (!canWalk) {
                NebulaChatLogger.logText(
                        self.getStepName(),
                        "No walk onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(stepPos)
                                + ", the ways from now on leave it out"
                );
                self.secondaryTrackedSet.add(stepPos);
                break;
            }
        }
    }

    private static boolean hasObstructedTransition(BlockPos fromPos, BlockPos toPos) {
        for (Object item : DiggingState.COMPANION.resolveItems(fromPos, toPos)) {
            if (!DiggingState.COMPANION.matchesBlockPos((BlockPos) item)) {
                return true;
            }
        }
        return false;
    }

    private static void resetPlanningCounters(DiggingState self) {
        self.secondaryText = null;
        self.auxCooldownTimer.reset();
        self.altCooldownTimer.reset();
        self.extraCount = 0;
        self.extendedCount++;
    }

    private static boolean handleReplanLimitReached(DiggingState self) {
        if (self.altEnabled) {
            NebulaChatLogger.logText(
                    self.getStepName(),
                    "Opening the etherwarp's view took too many ways, on to " + self.text
            );
            self.altEnabled = false;
            self.extendedCount = 0;
            return self.shouldStateReady();
        }
        if (!self.enabled) {
            self.abortStepWithReset("Couldn't keep a way open to " + self.text + ", the ground kept breaking.");
            return false;
        }
        NebulaChatLogger.logText(
                self.getStepName(),
                "The ground kept breaking on the way to " + self.text + ", going on without it"
        );
        self.completeStep();
        return false;
    }

    private static boolean validateSkipPreconditions(DiggingState self) {
        TempleSkipController.updateTempleSkip(TempleSkipController.INSTANCE, (BlockPos) self.secondaryCallback.invoke());
        BlockPos gapPos = self.fallbackCallback != null ? (BlockPos) self.fallbackCallback.invoke() : null;
        if (gapPos != null
                && !DiggingState.COMPANION.matchesBlockPos(gapPos)
                && TempleSkipController.getTrackedSet().contains(gapPos)) {
            self.abortStepWithReset(
                    "The gap by the temple wall at " + PowderMacroLogger.INSTANCE.resolveVarGetY(gapPos)
                            + " can't be mined."
            );
            return false;
        }

        TempleSkipController.PositionState blockedPlacement = findBlockedSkipPlacement(self);
        if (blockedPlacement != null) {
            self.abortStepWithReset(
                    "Couldn't place a block at "
                            + PowderMacroLogger.INSTANCE.resolveVarGetY(blockedPlacement.getBlockPos())
                            + ", which the temple skip needs."
            );
            return false;
        }
        return true;
    }

    private static TempleSkipController.PositionState findBlockedSkipPlacement(DiggingState self) {
        if (self.extraCallback == null) {
            return null;
        }
        List<?> placements = (List<?>) self.extraCallback.invoke();
        if (placements == null) {
            return null;
        }
        for (Object item : placements) {
            TempleSkipController.PositionState state = (TempleSkipController.PositionState) item;
            if (state.isEnabled()
                    && DiggingState.COMPANION.matchesBlockPos(state.getBlockPos())
                    && TempleSkipController.getTrackedSet().contains(state.getBlockPos())) {
                return state;
            }
        }
        return null;
    }

    private static boolean evaluateBridgedAndUnbridgedPlans(
            DiggingState self,
            BlockPos playerPos,
            BlockPos targetPos
    ) {
        int availableCobble = countInventoryCobblestone();
        int bridgedCobbleNeeded = 0;
        boolean[] bridgeModes = new boolean[]{true, false};
        for (boolean allowBridges : bridgeModes) {
            BlockPos queryTarget = self.altEnabled ? null : targetPos;
            List<?> path = self.resolveItems(playerPos, queryTarget, allowBridges && !self.altEnabled);
            if (path == null) {
                return handleMissingPath(self, playerPos, targetPos, availableCobble, bridgedCobbleNeeded);
            }

            int requiredPlacements = installPlanAndLog(self, path, playerPos, availableCobble);
            if (hasAnyMiningAction(self.resolveCount()) && !hasPickaxeOrDrillInInventory()) {
                self.abortStepWithReset("Put a pickaxe or drill in your inventory to dig to " + self.text + ".");
                return false;
            }
            if (requiredPlacements <= availableCobble) {
                return true;
            }
            if (!allowBridges) {
                self.abortStepWithReset(
                        "Put " + requiredPlacements + " cobblestone in your inventory to build the way to "
                                + self.text + ", there's " + availableCobble + "."
                );
                return false;
            }
            bridgedCobbleNeeded = requiredPlacements;
        }
        return false;
    }

    private static int countInventoryCobblestone() {
        int total = 0;
        for (Object item : SkyBlockMenuHelper.INSTANCE.getItemsFallback()) {
            ItemStack stack = (ItemStack) item;
            if (TempleSkipController.canHandleTempleSkipAltAlt(TempleSkipController.INSTANCE, stack)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static boolean handleMissingPath(
            DiggingState self,
            BlockPos playerPos,
            BlockPos targetPos,
            int availableCobble,
            int bridgedCobbleNeeded
    ) {
        if (self.altEnabled) {
            int remainingViewBlocks = DiggingEtherwarpScanner.countMineableBlocks(self.secondaryEntries);
            NebulaChatLogger.logText(
                    self.getStepName(),
                    "No way to the " + remainingViewBlocks + " blocks left in the etherwarp's view, on to " + self.text
            );
            self.altEnabled = false;
            return self.shouldStateReady();
        }
        if (bridgedCobbleNeeded > 0) {
            self.abortStepWithReset(
                    "Put " + bridgedCobbleNeeded + " cobblestone in your inventory to build the way to "
                            + self.text + ", there's " + availableCobble + "."
            );
            return false;
        }
        if (self.enabled) {
            logOptionalUnreachableTarget(self, playerPos, targetPos);
            self.completeStep();
            return false;
        }
        self.abortStepWithReset(
                "There's no way to dig from " + PowderMacroLogger.INSTANCE.resolveVarGetY(playerPos)
                        + " to " + self.text + " at " + PowderMacroLogger.INSTANCE.resolveVarGetY(targetPos) + "."
        );
        return false;
    }

    private static void logOptionalUnreachableTarget(DiggingState self, BlockPos playerPos, BlockPos targetPos) {
        String fromText = PowderMacroLogger.INSTANCE.resolveVarGetY(playerPos);
        String toText = PowderMacroLogger.INSTANCE.resolveVarGetY(targetPos);
        BlockPos[] column = new BlockPos[]{targetPos.below(), targetPos, targetPos.above()};
        String columnNames = KotlinStdlib.joinToString(
                CollectionsKt.listOf(column),
                null, null, null, 0, null,
                pos -> DiggingState.resolveText((BlockPos) pos),
                31
        );
        NebulaChatLogger.logText(
                self.getStepName(),
                "No way from " + fromText + " to " + toText
                        + ", going on without it. There: " + columnNames + " from the ground up"
        );
    }

    @SuppressWarnings("unchecked")
    private static int installPlanAndLog(
            DiggingState self,
            List<?> path,
            BlockPos playerPos,
            int availableCobble
    ) {
        self.items = path;
        self.count = 0;
        List<DiggingState.SecondaryPositionState> actions = self.resolveCount();
        Set<BlockPos> plannedPlacements = new HashSet<>();
        int requiredPlacements = 0;
        int mineCount = 0;
        for (DiggingState.SecondaryPositionState action : actions) {
            if (!action.isEnabled()) {
                mineCount++;
                continue;
            }
            plannedPlacements.add(action.getBlockPos());
            if (action.isSecondaryEnabled()) {
                requiredPlacements++;
            }
        }
        self.entries = plannedPlacements;

        String fromText = PowderMacroLogger.INSTANCE.resolveVarGetY(playerPos);
        String goalText = PowderMacroLogger.INSTANCE.resolveVarGetY((BlockPos) CollectionsKt.last(self.items));
        String viewSuffix = self.altEnabled ? " in the etherwarp's view" : "";
        int refusedCount = TempleSkipController.getTrackedSet().size() + TempleSkipController.getEntriesMap().size();
        NebulaChatLogger.logText(
                self.getStepName(),
                "Plan " + self.extendedCount + ": " + self.items.size() + " steps from " + fromText
                        + " to " + goalText + viewSuffix + ", " + mineCount + " blocks to mine, "
                        + requiredPlacements + " to place, " + availableCobble + " cobblestone, "
                        + refusedCount + " refused"
        );
        return requiredPlacements;
    }

    private static boolean hasAnyMiningAction(List<?> actions) {
        for (Object item : actions) {
            DiggingState.SecondaryPositionState action = (DiggingState.SecondaryPositionState) item;
            if (!action.isEnabled()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPickaxeOrDrillInInventory() {
        return DiggingBlockInteractor.hasMatchingInventoryItem(
                stack -> TempleSkipController.canHandleTempleSkipAlt(TempleSkipController.INSTANCE, stack)
        );
    }

    static List resolveItems(DiggingState self, BlockPos pos2, BlockPos pos3, boolean flag) {
        return DiggingPathfinder.findDiggingPath(self, pos2, pos3, flag);
    }
}
