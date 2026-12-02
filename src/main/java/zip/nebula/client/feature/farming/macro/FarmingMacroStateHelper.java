package zip.nebula.client.feature.farming.macro;

import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
import zip.nebula.client.feature.farming.FarmRouteValidator;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.VisitorServiceTask;
import zip.nebula.client.feature.farming.pest.PestSwapSettings;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FarmingMacroStateHelper {
    private FarmingMacroStateHelper() {
    }

    public static boolean reportErrorAndFalse(FarmingMacroFeature self, String message) {
        HotbarSlotStack.INSTANCE.resetState();
        NebulaChatLogger.processTextSecondary(self.getMacroName(), message);
        return false;
    }

    public static boolean holdSneakWhileFlying() {
        if (!MinecraftAccessor.getPlayer().getAbilities().flying) {
            return false;
        }
        MovementController.OverrideClientInput.INSTANCE.setOverrides(false, false, false, false, false, true, false);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        return true;
    }

    public static void handleFailsafeTrigger(FarmingMacroFeature self, FailsafeTriggerEvent event) {
        if (Objects.equals(event.getDetector(), TeleportFailsafeFeature.INSTANCE)
            || Objects.equals(event.getDetector(), RotationFailsafeFeature.INSTANCE)) {
            FarmingMacroFeature.contextAux.reset();
            self.applyNoneOption(FarmingMacroFeature.NoneOption.SUSPENDED);
        }
    }

    public static Unit onVisitorsServed() {
        NebulaChatLogger.processText(FarmingMacroFeature.INSTANCE.getMacroName(), "Visitors served");
        FarmingMacroFeature.farmingRouteLane = null;
        FarmingMacroFeature.INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
        return Unit.INSTANCE;
    }

    public static Unit onVisitorsFailed() {
        NebulaChatLogger.processTextPrimary(FarmingMacroFeature.INSTANCE.getMacroName(), "Failed to serve visitors");
        FarmingMacroFeature.farmingRouteLane = null;
        FarmingMacroFeature.INSTANCE.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
        return Unit.INSTANCE;
    }

    public static Unit onCompactorFailure(String error) {
        NebulaChatLogger.processTextPrimary(
            FarmingMacroFeature.INSTANCE.getMacroName(),
            "Couldn't turn your personal compactors on: " + error + ". Retrying in a minute."
        );
        FarmingMacroFeature.INSTANCE.applyEnabled(false);
        return Unit.INSTANCE;
    }

    public static void resetTransientState(FarmingMacroFeature self) {
        FarmingMacroFeature.farmingRouteSnapshot = null;
        FarmingMacroFeature.farmingRouteLane = null;
        self.applyNoneOption(FarmingMacroFeature.NoneOption.NONE);
        FarmingMacroFeature.tickCounter = 0;
        FarmingMacroFeature.enabledPrimary = false;
        FarmingMacroFeature.enabled = false;
        FarmingMacroFeature.vec = null;
        self.updateStateAux();
        SqueakyMousematController.INSTANCE.resetState();
    }

    @SuppressWarnings("rawtypes")
    public static void prepareCropTool(FarmingMacroFeature self, SkyblockCropType cropType) {
        self.applyNoneOption(FarmingMacroFeature.NoneOption.PREPARING_TOOL);
        FarmingToolCatalog.INSTANCE.updateWheat(
            cropType,
            (Function1) boolVal -> FarmingMacroController.onToolPrepared(cropType, ((Boolean) boolVal).booleanValue())
        );
    }

    public static void onDisable(FarmingMacroFeature self) {
        VisitorServiceTask.INSTANCE.stopTask();
        PestSwapSettings.INSTANCE.updateState();
        FarmingMacroFeature.processFarmingMacroFeature(self, true, true, false, 4, null);
        self.resetTransientState();
    }

    public static void clearPendingSwitch() {
        if (FarmingMacroFeature.farmSetup != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        FarmingMacroFeature.farmSetup = null;
        FarmingMacroFeature.index = null;
    }

    public static void extendDelayTimer(long duration) {
        if (KotlinStdlib.durationCompare(duration, FarmingMacroFeature.contextExtra.getRemainingDuration()) > 0) {
            FarmingMacroFeature.contextExtra.setBaseDuration(duration);
            FarmingMacroFeature.contextExtra.reset();
        }
    }

    public static boolean isSwappingOrSwitching(FarmingMacroFeature.NoneOption state) {
        return state == FarmingMacroFeature.NoneOption.SWAPPING_SETUP
            || state == FarmingMacroFeature.NoneOption.RESTORING_SETUP
            || state == FarmingMacroFeature.NoneOption.SWITCHING_FARM;
    }

    public static void transitionState(FarmingMacroFeature self, FarmingMacroFeature.NoneOption nextState) {
        NebulaChatLogger.logText(self.getMacroName(), self.getUiState() + " -> " + nextState);
        if (nextState == FarmingMacroFeature.NoneOption.REWARP) {
            FarmingMacroFeature.contextNext.reset();
        }
        self.setUiState(nextState);
    }

    public static void activateFarmSetup(FarmingMacroFeature self, FarmSetup setup) {
        self.updateStateAux();
        FarmingRouteStore.INSTANCE.resolvePayloadForLabel(setup.getName());
        FarmingMacroFeature.farmingRouteSnapshot = FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(setup);
        FarmingMacroFeature.farmingRouteLane = null;
        self.applyNoneOption(FarmingMacroFeature.NoneOption.FIND_LANE);
    }

    public static long randomSwitchDelay(MinMaxValue delay) {
        long minDelay = (long) delay.getMin();
        long maxDelay = RangesKt.coerceAtLeast((long) delay.getMax(), minDelay);
        return DurationKt.toDuration(RangesKt.random(new LongRange(minDelay, maxDelay), Random.Default), DurationUnit.MILLISECONDS);
    }

    public static void failMacroWithError(FarmingMacroFeature self, String message) {
        NebulaChatLogger.processTextSecondary(self.getMacroName(), message);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
    }

    public static long computeLaneTimeout(FarmingRouteLane lane) {
        double laneSeconds = lane.getStart().distanceTo(lane.getEnd()) / 1.5;
        return KotlinStdlib.durationUnbox(
            (Duration) ComparisonsKt.maxOf(
                KotlinStdlib.durationBox(DurationKt.toDuration(20, DurationUnit.SECONDS)),
                KotlinStdlib.durationBox(DurationKt.toDuration(laneSeconds, DurationUnit.SECONDS))
            )
        );
    }

    public static boolean isPlayerOnCurrentRoute() {
        FarmingRouteSnapshot snapshot = FarmingMacroFeature.farmingRouteSnapshot;
        return snapshot == null || FarmRouteValidator.matchesFarmRouteValidator(
            FarmRouteValidator.INSTANCE,
            snapshot,
            MinecraftAccessor.getPlayer().position(),
            0.0,
            4,
            null
        );
    }

    public static void resumeOrRewarp(FarmingMacroFeature self, boolean rewarp) {
        if (!rewarp) {
            self.applyNoneOption(FarmingMacroFeature.NoneOption.ROTATE);
        } else {
            FarmingMacroFeature.farmingRouteLane = null;
            self.applyNoneOption(FarmingMacroFeature.NoneOption.REWARP);
        }
    }

    public static boolean tickCobwebFailsafe(FarmingMacroFeature.CobwebFailsafe detector) {
        if (FarmingMacroFeature.CobwebFailsafe.enabled) {
            if (!CooldownTimer.hasElapsedWithDefaults(FarmingMacroFeature.CobwebFailsafe.context, false, 1, null)) {
                return false;
            }
            FarmingMacroFeature.CobwebFailsafe.enabled = false;
            if (FarmingMacroController.isPlayerInCobweb()) {
                String posText = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
                detector.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("position", posText)));
            }
            return false;
        }
        if (!FarmingMacroController.isPlayerInCobweb()) {
            return false;
        }
        NebulaChatLogger.processText("Cobweb intersection detected!");
        FarmingMacroFeature.CobwebFailsafe.enabled = true;
        FarmingMacroFeature.CobwebFailsafe.context.reset();
        return true;
    }
}
