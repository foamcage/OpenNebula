package zip.nebula.client.feature.pelthunter;

import kotlin.Unit;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class PeltWarpController {
    public static final PeltWarpController INSTANCE = new PeltWarpController();
    public static boolean active;

    public final boolean isActive() {
        return active;
    }

    public final void updatePeltWarp() {
        active = false;
    }

    public final void executePeltWarpNative() {
        PeltHunterFeature.INSTANCE.executePeltHunterNativeSafe();
        PeltEspFeature.INSTANCE.updatePeltEsp();
        active = true;
        PeltHunterFeature.INSTANCE.setPrimaryActive(true);
        NebulaChatLogger.processText(PeltHunterFeature.INSTANCE.getMacroName(), "Swapping lobby...");
        PeltHunterFeature.INSTANCE.pause(MacroInterruptType.LOBBY_SWAP);
        NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            PeltWarpController::isPeltWarp,
            DurationKt.toDuration(10, DurationUnit.SECONDS),
            PeltWarpController::updatePeltWarpCached,
            PeltWarpController::updatePeltWarpActive
        );
    }

    private void sendCommandPeltWarp(int attempt) {
        if (!active) {
            return;
        }

        String command = resolveReturnWarpCommand();
        if (command == null) {
            this.handleText("No warp unlocked to return, disabling macro.");
            return;
        }

        int delayTicks = attempt == 0 ? 80 : 60;
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(
            delayTicks,
            () -> PeltWarpController.handleText(command, attempt)
        );
    }

    private String resolveReturnWarpCommand() {
        if (PeltHunterFeature.INSTANCE.getTrapperWarpUnlocked()) {
            return "/warp trapper";
        }
        if (PeltHunterFeature.INSTANCE.getGlowingMushroomCaveWarpUnlocked()) {
            return "/warp glowing";
        }
        if (PeltHunterFeature.INSTANCE.getDesertWarpUnlocked()) {
            return "/warp desert";
        }
        return null;
    }

    public static void handlePeltWarpController(PeltWarpController controller, int attempt, int mask, Object marker) {
        int resolvedAttempt = (mask & 1) != 0 ? 0 : attempt;
        controller.sendCommandPeltWarp(resolvedAttempt);
    }

    private void updatePeltWarpNow() {
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            PeltWarpController::shouldPeltWarp,
            DurationKt.toDuration(15, DurationUnit.SECONDS),
            PeltWarpController::updatePeltWarpFallback,
            PeltWarpController::updatePeltWarpInternal
        );
    }

    private void handleText(String errorMessage) {
        PeltHunterFeature.INSTANCE.setPrimaryActive(false);
        active = false;
        NebulaChatLogger.processTextSecondary(PeltHunterFeature.INSTANCE.getMacroName(), errorMessage);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(PeltHunterFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    private static boolean isPeltWarp() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.PRIVATE_ISLAND;
    }

    public static boolean isPeltWarpNow() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.PRIVATE_ISLAND;
    }

    public static Unit updatePeltWarpSafe() {
        INSTANCE.handleText("Failed to swap lobby, disabling macro.");
        return Unit.INSTANCE;
    }

    public static Unit updatePeltWarpDirect() {
        handlePeltWarpController(INSTANCE, 0, 1, null);
        return Unit.INSTANCE;
    }

    public static Unit updatePeltWarpFast() {
        if (!active) {
            return Unit.INSTANCE;
        }

        NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            PeltWarpController::isPeltWarpNow,
            DurationKt.toDuration(10, DurationUnit.SECONDS),
            PeltWarpController::updatePeltWarpSafe,
            PeltWarpController::updatePeltWarpDirect
        );
        return Unit.INSTANCE;
    }

    private static Unit updatePeltWarpCached() {
        if (!active) {
            return Unit.INSTANCE;
        }

        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(40, PeltWarpController::updatePeltWarpFast);
        return Unit.INSTANCE;
    }

    private static Unit updatePeltWarpActive() {
        handlePeltWarpController(INSTANCE, 0, 1, null);
        return Unit.INSTANCE;
    }

    public static boolean isPeltWarpSafe() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND;
    }

    public static Unit handlePeltWarp(int attempt) {
        if (attempt < 4) {
            NebulaChatLogger.processTextPrimary(
                PeltHunterFeature.INSTANCE.getMacroName(),
                "Warp back failed or is on cooldown, retrying..."
            );
            INSTANCE.sendCommandPeltWarp(attempt + 1);
        } else {
            INSTANCE.handleText("Failed to warp back to Farming Island, disabling macro.");
        }
        return Unit.INSTANCE;
    }

    public static Unit updatePeltWarpNext() {
        INSTANCE.updatePeltWarpNow();
        return Unit.INSTANCE;
    }

    public static Unit handleText(String command, int attempt) {
        if (!active) {
            return Unit.INSTANCE;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
            INSTANCE.updatePeltWarpNow();
            return Unit.INSTANCE;
        }

        NebulaChatLogger.processTextAlt(command, true);
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            PeltWarpController::isPeltWarpSafe,
            DurationKt.toDuration(8, DurationUnit.SECONDS),
            () -> PeltWarpController.handlePeltWarp(attempt),
            PeltWarpController::updatePeltWarpNext
        );
        return Unit.INSTANCE;
    }

    public static boolean shouldPeltWarp() {
        return !active || PathfindingMapCache.INSTANCE.isActive();
    }

    public static Unit updatePeltWarpFallback() {
        INSTANCE.handleText("The Farming Island map never loaded, disabling macro.");
        return Unit.INSTANCE;
    }

    public static Unit updatePeltWarpInternal() {
        if (!active) {
            return Unit.INSTANCE;
        }

        PeltHunterFeature.INSTANCE.setPrimaryActive(false);
        active = false;
        PeltHunterFeature.INSTANCE.setLastTimestamp(0L);
        PeltHunterFeature.INSTANCE.unpause(MacroInterruptType.LOBBY_SWAP);
        return Unit.INSTANCE;
    }
}
