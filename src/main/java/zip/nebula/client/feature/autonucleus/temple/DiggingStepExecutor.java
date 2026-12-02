package zip.nebula.client.feature.autonucleus.temple;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

/**
 * Active path step execution, action dispatch, and goal/bridge movement routines for {@link DiggingStateTasks}.
 */
final class DiggingStepExecutor {
    private DiggingStepExecutor() {
    }

    @SuppressWarnings("unchecked")
    static void tickActivePlan(DiggingState state, LocalPlayer player, BlockPos etherwarpTarget) {
        BlockPos goalPos = (BlockPos) CollectionsKt.last(state.items);
        checkMiningFailureOrTimeout(state);
        state.extendedEnabled = false;
        advancePathIndex(state, player);

        List<DiggingState.SecondaryPositionState> actions = state.resolveCount();
        detectBrokenSupportGround(state, actions);
        if (state.secondaryText != null) {
            handlePendingReplan(state, player);
            return;
        }

        DiggingState.SecondaryPositionState requiredAction = findFirstRequiredAction(actions);
        boolean skipOpportunisticWork = requiredAction == null
                && !Objects.equals(player.blockPosition(), goalPos)
                && !state.altEnabled;
        boolean hasStableFooting = isPlayerSupported(player);
        if (!skipOpportunisticWork && (hasStableFooting || state.extraBlockPos != null)) {
            if (tryExecuteReachableAction(state, actions)) {
                return;
            }
        }

        state.updateExtraBlock();
        if (requiredAction == null) {
            handleGoalOrEtherwarpProgress(state, player, goalPos, etherwarpTarget, hasStableFooting);
        } else {
            handleRequiredActionMovement(state, player, requiredAction);
        }
    }

    @SuppressWarnings("unchecked")
    private static void checkMiningFailureOrTimeout(DiggingState state) {
        if (state.extraBlockPos == null) {
            return;
        }
        boolean timedOut = CooldownTimer.hasElapsedWithDefaults(state.fallbackCooldownTimer, false, 1, null);
        if (!state.extendedEnabled && !timedOut) {
            return;
        }

        BlockPos miningPos = state.extraBlockPos;
        Block block = DiggingState.COMPANION.resolveBlockState(miningPos).getBlock();
        if (!state.extendedEnabled && TempleSkipController.getEntries().contains(block)) {
            NebulaChatLogger.logText(
                    state.getStepName(),
                    block.getName().getString() + " doesn't break, the ways from now on leave it alone"
            );
            TempleSkipController.getSecondaryTrackedSet().add(block);
            state.secondaryText = "couldn't break " + PowderMacroLogger.INSTANCE.resolveVarGetY(miningPos);
            return;
        }
        String reason = state.extendedEnabled ? "Hypixel refused" : "couldn't break";
        state.recordSecondaryText(miningPos, reason, state.extendedEnabled);
    }

    private static void advancePathIndex(DiggingState state, LocalPlayer player) {
        int currentIndex = state.items.indexOf(player.blockPosition());
        if (currentIndex > state.count) {
            state.count = currentIndex;
        }
        if (Objects.equals(state.altBlockPos, player.blockPosition())) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            state.altBlockPos = null;
        }
    }

    private static void detectBrokenSupportGround(
            DiggingState state,
            List<DiggingState.SecondaryPositionState> actions
    ) {
        if (state.secondaryText != null) {
            return;
        }
        for (DiggingState.SecondaryPositionState action : actions) {
            if (action.isEnabled() && !state.entries.contains(action.getBlockPos())) {
                state.secondaryText = "the ground at "
                        + PowderMacroLogger.INSTANCE.resolveVarGetY(action.getBlockPos())
                        + " broke";
                return;
            }
        }
    }

    private static void handlePendingReplan(DiggingState state, LocalPlayer player) {
        state.updateDiggingState();
        state.nucleusTravelFallback.updateBlockPos();
        if (isPlayerSupported(player)
                && CooldownTimer.hasElapsedWithDefaults(state.auxCooldownTimer, false, 1, null)) {
            NebulaChatLogger.logText(
                    state.getStepName(),
                    "Planning again at " + PowderMacroLogger.INSTANCE.resolveVarGetY(player.blockPosition())
                            + ": " + state.secondaryText
            );
            state.shouldStateReady();
        }
    }

    static boolean isPlayerSupported(LocalPlayer player) {
        return player.onGround() || player.isInWater() || player.isInLava();
    }

    private static DiggingState.SecondaryPositionState findFirstRequiredAction(
            List<DiggingState.SecondaryPositionState> actions
    ) {
        for (DiggingState.SecondaryPositionState action : actions) {
            if (action.isSecondaryEnabled()) {
                return action;
            }
        }
        return null;
    }

    private static boolean tryExecuteReachableAction(
            DiggingState state,
            List<DiggingState.SecondaryPositionState> actions
    ) {
        int totalActions = actions.size();
        for (DiggingState.SecondaryPositionState action : actions) {
            if (tryExecuteSingleAction(state, action, totalActions)) {
                return true;
            }
        }
        return false;
    }

    private static boolean tryExecuteSingleAction(
            DiggingState state,
            DiggingState.SecondaryPositionState action,
            int totalActions
    ) {
        if (!action.isEnabled()) {
            Rotation mineAim = Rotation.Companion.applyWithDefaults(
                    Rotation.COMPANION,
                    action.getBlockPos(),
                    4.5,
                    null,
                    false, false, false, false, false, false, false,
                    null,
                    2044,
                    null
            );
            if (mineAim != null) {
                state.updateNucleusTravel(action, totalActions);
                return true;
            }
            return false;
        }
        DiggingState.PositionState placeFace = state.resolveEntry(action.getBlockPos());
        if (placeFace != null) {
            state.updateNucleusTravelAlt(action, placeFace);
            return true;
        }
        return false;
    }

    private static void handleGoalOrEtherwarpProgress(
            DiggingState state,
            LocalPlayer player,
            BlockPos goalPos,
            BlockPos etherwarpTarget,
            boolean hasStableFooting
    ) {
        state.updateDiggingState();
        if (!Objects.equals(player.blockPosition(), goalPos)) {
            if (state.nucleusTravelFallback.getBlockPos() != null) {
                startGoalWalk(state, goalPos);
                return;
            }
            state.extraCount++;
            if (state.extraCount <= 3) {
                startGoalWalk(state, goalPos);
                return;
            }
            logShortWalk(state, player, goalPos);
            if (!state.altEnabled) {
                finishShortWalk(state, goalPos);
                return;
            }
        }

        if (state.altEnabled) {
            if (state.nucleusTravelFallback.getBlockPos() == null && hasStableFooting) {
                advanceEtherwarpViewClearing(state, goalPos);
            }
            return;
        }

        logFinalEtherwarpStatus(state, etherwarpTarget);
        state.completeStep();
    }

    private static void startGoalWalk(DiggingState state, BlockPos goalPos) {
        NucleusTravelFallback.invokeWithDefaults(
                state.nucleusTravelFallback, goalPos.below(), 0.5, null, false, 12, null
        );
    }

    private static void logShortWalk(DiggingState state, LocalPlayer player, BlockPos goalPos) {
        String goalText = PowderMacroLogger.INSTANCE.resolveVarGetY(goalPos);
        String playerText = PowderMacroLogger.INSTANCE.resolveVarGetY(player.blockPosition());
        BlockPos[] column = new BlockPos[]{goalPos.below(), goalPos, goalPos.above()};
        String blocksText = KotlinStdlib.joinToString(
                CollectionsKt.listOf(column),
                null, null, null, 0, null,
                pos -> DiggingState.resolveTextSecondary((BlockPos) pos),
                31
        );
        String surfaceText = resolveSurfaceBlockText(goalPos);
        NebulaChatLogger.logText(
                state.getStepName(),
                "The way to " + goalText + " ends short of it at " + playerText
                        + ". There: " + blocksText + " from the ground up, the pathfinder stands on " + surfaceText
        );
    }

    private static String resolveSurfaceBlockText(BlockPos goalPos) {
        SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(Vec3.atBottomCenterOf(goalPos));
        if (surfaceInfo == null || surfaceInfo.getBlock() == null) {
            return null;
        }
        return PowderMacroLogger.INSTANCE.resolveVarGetY(surfaceInfo.getBlock());
    }

    private static void finishShortWalk(DiggingState state, BlockPos goalPos) {
        if (state.enabled) {
            state.completeStep();
            return;
        }
        state.failStep(
                "Couldn't get onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(goalPos)
                        + ", the way there ends a block short of it."
        );
    }

    @SuppressWarnings("unchecked")
    private static void advanceEtherwarpViewClearing(DiggingState state, BlockPos goalPos) {
        List<BlockPos> clearedCandidates = new ArrayList<>();
        for (Object item : DiggingState.COMPANION.resolveItems(goalPos)) {
            BlockPos candidate = (BlockPos) item;
            if (state.secondaryEntries.contains(candidate) && DiggingState.COMPANION.matchesBlockPosAlt(candidate)) {
                clearedCandidates.add(candidate);
            }
        }
        TempleSkipController.getTrackedSet().addAll(clearedCandidates);
        state.altCount++;
        if (state.altCount > 60) {
            state.altEnabled = false;
        }
        state.secondaryText = "on along the etherwarp's view";
    }

    private static void logFinalEtherwarpStatus(DiggingState state, BlockPos etherwarpTarget) {
        Vec3 rayOrigin = state.position;
        if (rayOrigin == null || etherwarpTarget == null) {
            return;
        }
        boolean viewOpen = Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, etherwarpTarget, rayOrigin, false, 0.0, 0.0F, 28, null
        ) != null;
        String statusText = viewOpen ? "open" : formatBlockedEtherwarpStatus(state);
        String targetText = PowderMacroLogger.INSTANCE.resolveVarGetY(etherwarpTarget);
        String originText = PowderMacroLogger.INSTANCE.resolveText(rayOrigin);
        NebulaChatLogger.logText(
                state.getStepName(),
                "Etherwarp onto " + targetText + " from " + originText + ": " + statusText
        );
    }

    private static String formatBlockedEtherwarpStatus(DiggingState state) {
        int remainingMineable = DiggingEtherwarpScanner.countMineableBlocks(state.secondaryEntries);
        int unbreakable = 0;
        for (Object item : state.secondaryEntries) {
            BlockPos pos = (BlockPos) item;
            if (!DiggingState.COMPANION.matchesBlockPos(pos) && !DiggingState.COMPANION.matchesBlockPosAlt(pos)) {
                unbreakable++;
            }
        }
        return "blocked, " + remainingMineable + " blocks in its way left to mine and "
                + unbreakable + " that can't be";
    }

    private static void handleRequiredActionMovement(
            DiggingState state,
            LocalPlayer player,
            DiggingState.SecondaryPositionState requiredAction
    ) {
        BlockPos standPos = requiredAction.getSecondaryBlockPos();
        BlockPos actionPos = requiredAction.getBlockPos();
        boolean needsApproach = !Objects.equals(player.blockPosition(), standPos)
                && !Objects.equals(state.secondaryBlockPos, actionPos);
        if (needsApproach) {
            walkTowardActionOrigin(state, player, standPos);
        } else {
            handleAtActionOrigin(state, player, requiredAction);
        }
    }

    @SuppressWarnings("unchecked")
    private static void walkTowardActionOrigin(DiggingState state, LocalPlayer player, BlockPos standPos) {
        if (!Objects.equals(state.altBlockPos, standPos)) {
            state.updateDiggingState();
        }
        state.altCooldownTimer.reset();
        if (!Objects.equals(state.fallbackBlockPos, standPos)) {
            state.fallbackBlockPos = standPos;
            state.secondaryCooldownTimer.reset();
        }

        int stepSpan = RangesKt.coerceAtLeast(state.items.indexOf(standPos) - state.count, 1);
        long allowedDuration = KotlinStdlib.durationPlus(
                DiggingState.extraTimestamp,
                KotlinReflectBridge.Duration_times_UwyO8pc_2(DiggingState.auxTimestamp, stepSpan)
        );
        if (KotlinStdlib.durationCompare(state.secondaryCooldownTimer.getElapsedDuration(), allowedDuration) > 0) {
            state.fallbackBlockPos = null;
            int timeouts = ((Number) state.secondaryLookupMap.merge(
                    standPos,
                    1,
                    (arg, obj) -> DiggingState.resolveCountSecondary(DiggingState.PlusRef3.INSTANCE, arg, obj)
            )).intValue();
            if (timeouts > 3) {
                state.secondaryTrackedSet.add(standPos);
            }
            state.secondaryText = "the walk to "
                    + PowderMacroLogger.INSTANCE.resolveVarGetY(standPos)
                    + " took too long";
            return;
        }

        stepOntoActionOrigin(state, player, standPos);
    }

    private static void stepOntoActionOrigin(DiggingState state, LocalPlayer player, BlockPos standPos) {
        Vec3 standBottom = Vec3.atBottomCenterOf(standPos);
        if (state.altBlockPos == null) {
            NucleusTravelFallback.invokeWithDefaults(
                    state.nucleusTravelFallback, standPos.below(), 0.5, null, false, 12, null
            );
            if (state.nucleusTravelFallback.getBlockPos() != null
                    || Math.abs(player.getY() - standBottom.y) > 0.6
                    || player.position().subtract(standBottom).horizontalDistanceSqr() > 2.25) {
                return;
            }
            NebulaChatLogger.logText(
                    state.getStepName(),
                    "The walk onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(standPos)
                            + " ended at " + PowderMacroLogger.INSTANCE.resolveText(player.position())
                            + ", stepping onto it"
            );
            state.altBlockPos = standPos;
        }

        float targetYaw = Rotation.COMPANION.resolveRotationSecondary(standBottom, player.getEyePosition()).getYaw();
        state.entry = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new ExactAim(new Rotation(targetYaw, player.getXRot())),
                TempleSkipController.getEntry(),
                false,
                4,
                null
        );
        MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                true, null, null, null, null, true, null, 94, null
        );
    }

    @SuppressWarnings("unchecked")
    private static void handleAtActionOrigin(
            DiggingState state,
            LocalPlayer player,
            DiggingState.SecondaryPositionState requiredAction
    ) {
        BlockPos actionPos = requiredAction.getBlockPos();
        state.nucleusTravelFallback.updateBlockPos();
        if (requiredAction.isEnabled()) {
            state.secondaryBlockPos = actionPos;
            float yaw = Rotation.COMPANION
                    .resolveRotationSecondary(Vec3.atCenterOf(actionPos), player.getEyePosition())
                    .getYaw();
            state.entry = RotationController.invokeWithDefaults(
                    RotationController.INSTANCE,
                    new ExactAim(new Rotation(yaw, 70.0F)),
                    TempleSkipController.getEntry(),
                    false,
                    4,
                    null
            );
            MovementController.OverrideClientInput.setOverridesDefault(
                    MovementController.OverrideClientInput.INSTANCE,
                    true, null, null, null, null, true, null, 94, null
            );
        }

        if (!CooldownTimer.hasElapsedWithDefaults(state.altCooldownTimer, false, 1, null)) {
            return;
        }
        state.altCooldownTimer.reset();
        if (!requiredAction.isAltEnabled()) {
            DiggingState.invokeWithDefaults(state, actionPos, "can't get at", false, 4, null);
        } else {
            NebulaChatLogger.logText(
                    state.getStepName(),
                    "Left out " + PowderMacroLogger.INSTANCE.resolveVarGetY(actionPos)
                            + ", nothing to place it against"
            );
            state.trackedSet.add(actionPos);
        }
    }
}
