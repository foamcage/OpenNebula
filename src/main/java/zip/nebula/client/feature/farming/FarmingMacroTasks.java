package zip.nebula.client.feature.farming;

import java.util.Collection;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.enums.EnumEntries;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.farming.macro.CropFeverTracker;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.macro.JacobsContestTracker;
import zip.nebula.client.feature.farming.macro.SqueakyMousematController;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.pest.PestExchangeTask;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;

/** Extracted helper routines for {@link FarmingMacroFeature}. */
final class FarmingMacroTasks {
    private FarmingMacroTasks() {
    }

    private static boolean hasRunningSubTask(Iterable<?> tasks) {
        if (tasks instanceof Collection<?> col && col.isEmpty()) {
            return false;
        }
        for (Object item : tasks) {
            if (((SubTaskBase) item).isRunning()) {
                return true;
            }
        }
        return false;
    }

    static void onStart(FarmingMacroFeature self, ClientTickEvent.Start start) {
        if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)) {
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.isProfileReady()) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "You can't farm in someone else's Garden!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.AUTOMATION);
            return;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            if (self.getNoneOption() != FarmingMacroFeature.NoneOption.WAIT_REWARP) {
                self.updateStateExtra();
            }
            return;
        }
        FarmingMacroFeature.NoneOption state = self.getNoneOption();
        if (hasRunningSubTask(FarmingMacroFeature.itemsSecondary)
            || state == FarmingMacroFeature.NoneOption.SWAPPING_SETUP
            || state == FarmingMacroFeature.NoneOption.RESTORING_SETUP
            || state == FarmingMacroFeature.NoneOption.PREPARING_TOOL) {
            return;
        }
        if (state == FarmingMacroFeature.NoneOption.SWITCHING_FARM) {
            self.updateStateNext();
            return;
        }
        if (state == FarmingMacroFeature.NoneOption.RETURNING) {
            return;
        }
        if ((state == FarmingMacroFeature.NoneOption.MOVING || state == FarmingMacroFeature.NoneOption.ROTATE)
            && !CropFeverTracker.INSTANCE.isReady()
            && self.isReadySecondary()) {
            return;
        }
        if (SqueakyMousematController.INSTANCE.isText(self.getMacroName())) {
            return;
        }
        if (state != FarmingMacroFeature.NoneOption.REWARP
            && state != FarmingMacroFeature.NoneOption.WAIT_REWARP
            && self.isReadyPrimary()) {
            return;
        }
        tickGardenMacroStep(self);
    }

    private static void tickGardenMacroStep(FarmingMacroFeature self) {
        if (MinecraftAccessor.getInstance().gui.screen() != null
            && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
            self.applyTimestamp(
                DurationKt.toDuration(RangesKt.random(new LongRange(300L, 600L), Random.Default), DurationUnit.MILLISECONDS)
            );
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextAux, false, 1, null)) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
            return;
        }
        if (self.getNoneOption() == FarmingMacroFeature.NoneOption.SUSPENDED) {
            FarmingMacroFeature.farmingRouteLane = null;
            self.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
        }
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        if (selectedSlot != FarmingMacroFeature.count) {
            FarmingMacroFeature.count = selectedSlot;
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            self.applyTimestamp(
                DurationKt.toDuration(RangesKt.random(new LongRange(50L, 500L), Random.Default), DurationUnit.MILLISECONDS)
            );
        }
        if (!CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextExtra, false, 1, null)) {
            self.applyEnabled(false, false, false);
            return;
        }
        if (self.getHandleVisitors()
            && self.getNoneOption() != FarmingMacroFeature.NoneOption.REWARP
            && self.getNoneOption() != FarmingMacroFeature.NoneOption.WAIT_REWARP
            && self.isReady()) {
            return;
        }
        if (FarmingMacroFeature.CobwebFailsafe.INSTANCE.isReadyPrimary() || checkOffRouteRecovery()) {
            return;
        }
        dispatchCurrentMacroOption(self);
    }

    private static boolean checkOffRouteRecovery() {
        FarmingRouteSnapshot snapshot = FarmingMacroFeature.farmingRouteSnapshot;
        if (snapshot == null) {
            return false;
        }
        FarmingMacroFeature.NoneOption option = FarmingMacroFeature.INSTANCE.getNoneOption();
        if (option != FarmingMacroFeature.NoneOption.FIND_LANE
            && option != FarmingMacroFeature.NoneOption.ROTATE
            && option != FarmingMacroFeature.NoneOption.MOVING) {
            return false;
        }
        boolean canFlyBack = FarmingMacroFeature.enabledPrimary;
        FarmingMacroFeature.enabledPrimary = false;
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (FarmRouteValidator.matchesFarmRouteValidator(FarmRouteValidator.INSTANCE, snapshot, playerPos, 0.0, 4, null)) {
            return false;
        }
        String distText = NebulaRuntime.formatText(FarmRouteValidator.INSTANCE.computeDistance(snapshot, playerPos));
        NebulaChatLogger.logText(
            FarmingMacroFeature.INSTANCE.getMacroName(),
            "Off route: distance=" + distText
                + " state=" + option
                + " pos=" + NebulaRuntime.resolveTextEntry(playerPos)
                + ", " + (canFlyBack ? "flying back" : "warping")
        );
        if (canFlyBack) {
            FarmingMacroFeature.INSTANCE.applyVec(FarmingMacroRouteSupport.findClosestLaneEndpoint(snapshot), true);
        } else {
            FarmingMacroFeature.INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
        }
        return true;
    }

    private static void dispatchCurrentMacroOption(FarmingMacroFeature self) {
        if ((self.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING
            || self.getNoneOption() == FarmingMacroFeature.NoneOption.DROPDOWN)
            && ServerTickTracker.INSTANCE.isLaggingOverMs(300L)) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
            return;
        }
        switch (self.getNoneOption()) {
            case NONE, PREPARING_TOOL, SWAPPING_SETUP, RESTORING_SETUP, SWITCHING_FARM, RETURNING -> {
            }
            case FIND_LANE -> self.updateStateInitial();
            case ROTATE -> self.updateStateFallback();
            case MOVING -> self.updateStateSecondary();
            case DROPDOWN -> self.updateStateAlt();
            case REWARP -> self.updateStateExtra();
            case WAIT_REWARP -> self.updateStatePrimary();
            case SUSPENDED -> FarmingMacroFeature.processFarmingMacroFeature(self, false, false, false, 4, null);
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    static boolean isReadySecondary(FarmingMacroFeature self) {
        FarmingRouteSnapshot snapshot = FarmingMacroFeature.farmingRouteSnapshot;
        if (snapshot != null) {
            JacobSContestFeature.FarmSwitch farmSwitch =
                JacobSContestFeature.INSTANCE.resolveFarmSwitchForFarmSetup(snapshot.getSetup());
            if (farmSwitch != null) {
                FarmingMacroFeature.INSTANCE.applyNoneOption(farmSwitch, "for Jacob's Contest");
                return true;
            }
        }
        if (self.getHandlePests() && tryHandlePests(self)) {
            return true;
        }
        SubTaskBase buffTask = AutoSprayonatorFeature.INSTANCE.isReadyPrimary()
            ? AutoSprayonatorFeature.INSTANCE
            : null;
        if (buffTask == null && AutoPestRepellentFeature.INSTANCE.isReady()) {
            buffTask = AutoPestRepellentFeature.INSTANCE;
        }
        if (buffTask != null) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
            buffTask.startTask(Unit.INSTANCE, (Function0) FarmingMacroFeature::runCallbackSecondary);
            return true;
        }
        if (PestExchangeTask.INSTANCE.isReadyPrimary()) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
            if (!PestExchangeTask.INSTANCE.isAbiphone()) {
                self.updateStateCurrent();
            }
            PestExchangeTask.INSTANCE.applyUnit(Unit.INSTANCE, (Function0) FarmingMacroFeature::runCallback);
            return true;
        }
        if (CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextCurrent, false, 1, null)
            && !PersonalCompactorManager.INSTANCE.resolveItems(false).isEmpty()) {
            FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
            FarmingMacroFeature.contextCurrent.reset();
            NebulaChatLogger.logText(self.getMacroName(), "Turning personal compactors back on");
            PersonalCompactorManager.INSTANCE.processEnabled(
                true,
                new PersonalCompactorManager.ActionEntry(
                    (Function0) FarmingMacroFeature::runCallbackNext,
                    (Function1) str -> FarmingMacroFeature.onLabelPrimary((String) str)
                )
            );
            return true;
        }
        if (FarmingMacroFeature.enabled
            && CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.contextCached, false, 1, null)) {
            FarmingMacroFeature.enabled = false;
            NebulaChatLogger.processText(self.getMacroName(), "Leaving the restarting server");
            FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
            self.updateStateCurrent();
            SkyblockMacroBase.swapLobbyWithDefaults(self, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
            return true;
        }
        return false;
    }

    private static boolean tryHandlePests(FarmingMacroFeature self) {
        boolean contestActive = JacobsContestTracker.INSTANCE.hasState();
        boolean atBoundary = FarmingRouteStore.INSTANCE.isReadyPrimary()
            || FarmingRouteStore.INSTANCE.isReadyFallback();
        if (contestActive && !JacobsContestTracker.INSTANCE.isCount(self.getContestPestCleanupTiming(), atBoundary)) {
            return false;
        }
        PestVacuumController.Settings settings = new PestVacuumController.Settings(
            self.resolveTaskForFunction((Function0) FarmingMacroFeature::runCallbackPrimary)
        );
        boolean onPath = self.getCleanPestsOnPath()
            && PestVacuumController.INSTANCE.isState(
                PestVacuumController.Settings.copyWithDefaults(
                    settings,
                    (Runnable) FarmingMacroFeature::updateStatePending,
                    false,
                    self.getPathPestFov().doubleValue(),
                    2,
                    null
                )
            );
        boolean overThreshold = (contestActive || self.getPestCleanupTiming() == 1 || atBoundary)
            && PestVacuumController.INSTANCE.isCount(self.getPestThreshold().intValue());
        if (!onPath && !overThreshold) {
            return false;
        }
        FarmingMacroFeature.processFarmingMacroFeature(self, false, true, false, 4, null);
        if (!onPath) {
            self.updateStateCurrent();
            self.applyContext(settings);
        }
        return true;
    }

    static void onReceive(FarmingMacroFeature self, ChatEvent.Receive receive) {
        if (FarmingMacroFeature.enabled) {
            return;
        }
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        for (Object item : FarmingMacroFeature.itemsFallback) {
            if (message.startsWith((String) item)) {
                FarmingMacroFeature.enabled = true;
                FarmingMacroFeature.contextCached.reset();
                NebulaChatLogger.processText(self.getMacroName(), "The server is restarting, swapping lobby.");
                return;
            }
        }
    }

    static boolean isReadyPending(FarmingMacroFeature self) {
        return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)
            && !self.isPaused()
            && self.getNoneOption() == FarmingMacroFeature.NoneOption.MOVING
            && !hasRunningSubTask(FarmingMacroFeature.itemsSecondary);
    }

    static boolean shouldReturnBack(FarmingMacroFeature self) {
        return !hasRunningSubTask(FarmingMacroFeature.itemsSecondary);
    }

    static boolean isReady(FarmingMacroFeature self) {
        if (CropFeverTracker.INSTANCE.isReady()
            || (JacobsContestTracker.INSTANCE.hasState() && !self.getVisitorsDuringContest())) {
            return false;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive() || !VisitorMenuParser.INSTANCE.isEnabled()) {
            return false;
        }
        int required = ((Number) VisitorsMacroFeature.INSTANCE.getMinimumVisitorsRequired().getValue()).intValue();
        if (VisitorMenuParser.INSTANCE.getLookupMap().size() < required) {
            return false;
        }
        NebulaChatLogger.processText(self.getMacroName(), "Found some visitors, serving them now");
        if (self.isReadyCached()) {
            self.updateStateCurrent();
        }
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        VisitorServiceTask.INSTANCE.executeNativeUnit(
            Unit.INSTANCE,
            new VisitorServiceTask.VisitorSettings(
                true,
                (Function0) FarmingMacroFeature::resolveVisitorsServed,
                (Function0) FarmingMacroFeature::runCallbackExtra
            )
        );
        return true;
    }

    static void applyEnabled(FarmingMacroFeature self, boolean clearOverrides, boolean stopRotation, boolean resetAttack) {
        if (clearOverrides) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        } else {
            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        }
        if (resetAttack) {
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyJump);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyShift);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keySprint);
        if (clearOverrides) {
            HotbarSlotStack.INSTANCE.resetState();
        }
        if (stopRotation) {
            RotationController.INSTANCE.stopTask();
        }
    }

    static void applyFarmingInput(FarmingMacroFeature self, FarmingInput farmingInput, boolean allowForwardAssist) {
        if (MinecraftAccessor.getInstance().missTime > 10) {
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Attack cooldown = " + MinecraftAccessor.getInstance().missTime + ", releasing attack"
            );
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            return;
        }
        MovementController.OverrideClientInput.INSTANCE.setOverrides(
            farmingInput.isForward() || (allowForwardAssist && self.canHandleFarmingInput(farmingInput)),
            farmingInput.isBackward(),
            farmingInput.isLeft(),
            farmingInput.isRight(),
            farmingInput.isJump(),
            farmingInput.isSneak(),
            farmingInput.isSprint()
        );
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
    }

    static boolean canHandleFarmingInput(FarmingMacroFeature self, FarmingInput farmingInput) {
        float yRot = MinecraftAccessor.getPlayer().getYRot();
        float yawDelta = Rotation.COMPANION.resolveFactorAlt(yRot - Rotation.COMPANION.resolveFactorSecondary(yRot));
        return farmingInput.isLeft() != farmingInput.isRight()
            && !farmingInput.isForward()
            && !farmingInput.isBackward()
            && !farmingInput.isJump()
            && !farmingInput.isSneak()
            && !farmingInput.isSprint()
            && Math.abs(yawDelta) <= 0.4F
            && PlayerSpatialUtil.isForwardClear(MinecraftAccessor.getPlayer().position(), 0.02, yRot);
    }

    static FarmingMacroFeature.UnknownOption resolveUnknownOptionForCount(FarmingMacroFeature self, int pestType) {
        int index = PestVacuumController.INSTANCE.getItems().indexOf(pestType);
        if (index < 0) {
            return FarmingMacroFeature.UnknownOption.UNKNOWN;
        }
        EnumEntries entries = FarmingMacroFeature.UnknownOption.getEntries();
        Integer rawValue = ArraysKt.getOrNull(FarmingMacroFeature.INSTANCE.getCountArray(), index);
        int clamped = rawValue != null ? RangesKt.coerceIn(rawValue.intValue(), 0, 2) : 0;
        FarmingMacroFeature.UnknownOption option = (FarmingMacroFeature.UnknownOption) entries.get(clamped);
        return option != null ? option : FarmingMacroFeature.UnknownOption.UNKNOWN;
    }

    static void updateStateSecondary(FarmingMacroFeature self) {
        FarmingMacroRouteSupport.updateStateSecondary(self);
    }

    static FarmSetup resolveFarmSetupForVec(FarmingMacroFeature self, Vec3 pos) {
        return FarmingMacroRouteSupport.resolveFarmSetupForVec(self, pos);
    }

    static Vec3 computeVec(FarmingMacroFeature self, FarmingRouteSnapshot snapshot) {
        return FarmingMacroRouteSupport.computeVec(self, snapshot);
    }

    static void updateStatePrimary(FarmingMacroFeature self) {
        FarmingMacroRouteSupport.updateStatePrimary(self);
    }

    static void updateStateActive(FarmingMacroFeature self) {
        FarmingMacroRouteSupport.updateStateActive(self);
    }

    static void updateStateFallback(FarmingMacroFeature self) {
        FarmingMacroRouteSupport.updateStateFallback(self);
    }

    static void applyLabel(FarmingMacroFeature self, String completionReason) {
        FarmingMacroRouteSupport.applyLabel(self, completionReason);
    }

    static Vec3 computeVecPrimary(FarmingMacroFeature self, FarmingRouteSnapshot snapshot) {
        return FarmingMacroRouteSupport.computeVecPrimary(self, snapshot);
    }

    static void applyFarmSetupPrimary(FarmingMacroFeature self, FarmSetup setup) {
        FarmingMacroRouteSupport.applyFarmSetupPrimary(self, setup);
    }

    static void updateStateAlt(FarmingMacroFeature self) {
        FarmingMacroRouteSupport.updateStateAlt(self);
    }

    static String computeLabel(FarmingMacroFeature self, FarmingRouteLane lane) {
        return FarmingMacroRouteSupport.computeLabel(self, lane);
    }

    static void updateStateInitial(FarmingMacroFeature self) {
        FarmingMacroRouteSupport.updateStateInitial(self);
    }

    static String computeLabelPrimary(FarmingMacroFeature self, FarmingRouteLane lane) {
        return FarmingMacroRouteSupport.computeLabelPrimary(lane);
    }

    static Unit onIndex(Integer plotIndex, FarmSetup setup, String reason) {
        return FarmingMacroRouteSupport.onIndex(plotIndex, setup, reason);
    }

    static void applyBlockPos(FarmingMacroFeature self, BlockPos pos) {
        FarmingMacroRouteSupport.applyBlockPos(self, pos);
    }
}
