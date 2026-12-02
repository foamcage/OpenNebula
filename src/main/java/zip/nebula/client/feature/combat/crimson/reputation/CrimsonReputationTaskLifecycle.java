package zip.nebula.client.feature.combat.crimson.reputation;

import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature;
import zip.nebula.client.feature.combat.crimson.FactionBossTask;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
import zip.nebula.client.feature.combat.crimson.FactionTrophyFishTask;
import zip.nebula.client.feature.combat.crimson.VolcanoStateTracker;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class CrimsonReputationTaskLifecycle {
    private CrimsonReputationTaskLifecycle() {
    }

    public static boolean isVolcanoSensitiveFishing(CrimsonQuestTask task) {
        if (task instanceof FactionTrophyFishTask fishTask) {
            TrophyFishType fishType = fishTask.getTrophyFishType();
            return fishType != null && fishType.isEnabled();
        }
        return false;
    }

    public static void tickTravelState(CrimsonReputationMacroFeature macro) {
        CrimsonQuestTask task = CrimsonReputationMacroFeature.factionTask;
        if (task == null) {
            transitionTo(macro, CrimsonReputationMacroFeature.MacroState.SELECT);
            return;
        }
        CrimsonReputationMacroFeature.factionTravelHelper.updateFactionTravelNow();
        String craterError = CrimsonReputationMacroFeature.factionTravelHelper.getLabel();
        if (craterError != null) {
            stopWithError(macro, "Couldn't get out of the Blazing Volcano's crater: " + craterError);
            return;
        }
        if (CrimsonReputationMacroFeature.label != null) {
            CrimsonReputationStateRunner.onQuestFailed(macro, task, "Couldn't walk there: " + CrimsonReputationMacroFeature.label);
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(CrimsonReputationMacroFeature.cooldownTimer, false, 1, null)) {
            CrimsonReputationStateRunner.onQuestFailed(macro, task, "The walk took too long");
            return;
        }
        if (CrimsonReputationMacroFeature.currentActive && MinecraftAccessor.getPlayer().onGround()) {
            beginQuestExecution(macro, task);
        }
    }

    public static void tickWorkingState(CrimsonReputationMacroFeature macro) {
        CrimsonQuestTask task = CrimsonReputationMacroFeature.factionTask;
        if (task == null) {
            transitionTo(macro, CrimsonReputationMacroFeature.MacroState.SELECT);
            return;
        }
        if (isVolcanoSensitiveFishing(task) && macro.isVolcanoErupting()) {
            NebulaChatLogger.logText(
                macro.getMacroName(),
                "The volcano erupts while fishing: tab says " + VolcanoStateTracker.INSTANCE.getLabel()
                    + ", burned " + CrimsonReputationMacroFeature.secondaryActive
            );
            CrimsonReputationStateRunner.swapLobbyForVolcano(macro);
            return;
        }
        TaskStepResult result = task.tickQuest();
        if (Objects.equals(result, TaskStepResult.Running.INSTANCE)) {
            return;
        }
        if (Objects.equals(result, TaskStepResult.Done.INSTANCE)) {
            CrimsonReputationStateRunner.onQuestCompleted(macro, task);
            return;
        }
        if (result instanceof TaskStepResult.Failed failed) {
            CrimsonReputationStateRunner.onQuestFailed(macro, task, failed.getReason());
            return;
        }
        throw new NoWhenBranchMatchedException();
    }

    public static void trackReputationGain(CrimsonReputationMacroFeature macro) {
        Integer latestCount = FactionQuestTracker.INSTANCE.getCount();
        if (latestCount == null) {
            return;
        }
        int newRep = latestCount;
        if (CrimsonReputationMacroFeature.count != null) {
            int previous = CrimsonReputationMacroFeature.count;
            if (newRep != previous) {
                String taskLabel = CrimsonReputationStateRunner.currentTaskLabel();
                NebulaChatLogger.logText(
                    macro.getMacroName(),
                    "Reputation " + previous + " -> " + newRep + ", " + taskLabel + " in " + CrimsonReputationMacroFeature.macroState
                );
            }
            if (newRep > previous) {
                CrimsonReputationMacroFeature.reputationStat.applyDistance((double) (newRep - previous));
            }
        }
        CrimsonReputationMacroFeature.count = newRep;
    }

    public static void startQuestTask(CrimsonReputationMacroFeature macro, CrimsonQuestTask task) {
        CrimsonReputationMacroFeature.factionStatus.reset();
        CrimsonReputationMacroFeature.factionTask = task;
        CrimsonReputationMacroFeature.crimsonBoss = task instanceof FactionBossTask bossTask ? bossTask.getCrimsonBoss() : null;
        CrimsonReputationMacroFeature.primaryActive = isVolcanoSensitiveFishing(task);
        BlockPos targetPos = task.getTargetPos();
        String spotInfo = targetPos != null
            ? String.format(
                "%.1f from its spot %s",
                MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(targetPos)),
                targetPos.toShortString()
            )
            : "it has no spot";
        NebulaChatLogger.logText(
            macro.getMacroName(),
            task.getStatusText() + ": " + spotInfo
                + ", at " + PlayerLocationFormatter.INSTANCE.getNoPlayer()
                + ", it blocks " + task.getSubStatus()
        );
        boolean outsideSpot = targetPos != null
            && MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.topCenterOf(targetPos)) > 0.8;
        if (outsideSpot) {
            startTravelTo(macro, targetPos);
        } else {
            beginQuestExecution(macro, task);
        }
    }

    private static void startTravelTo(CrimsonReputationMacroFeature macro, BlockPos pos) {
        transitionTo(macro, CrimsonReputationMacroFeature.MacroState.GOING);
        CrimsonReputationMacroFeature.currentActive = false;
        CrimsonReputationMacroFeature.label = null;
        CrimsonReputationMacroFeature.cooldownTimer.reset();
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            () -> CrimsonReputationMacroFeature.handleTheTrip(pos),
            (Function1) err -> CrimsonReputationMacroFeature.handleBlockPos(pos, (String) err),
            CrimsonReputationMacroFeature.TIMEOUT_DURATION
        );
        CrimsonReputationMacroFeature.factionTravelHelper.handleBlockPos(pos, settings);
    }

    public static void beginQuestExecution(CrimsonReputationMacroFeature macro, CrimsonQuestTask task) {
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Beginning " + task.getStatusText() + " at " + PlayerLocationFormatter.INSTANCE.getNoPlayer()
        );
        CrimsonReputationMacroFeature.factionTravelHelper.updateFactionTravel();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        transitionTo(macro, CrimsonReputationMacroFeature.MacroState.WORKING);
        if (isVolcanoSensitiveFishing(task)) {
            CrimsonReputationMacroFeature.currentCounter = 0;
        }
        task.startQuest();
    }

    public static void dropCurrentTask(CrimsonReputationMacroFeature macro, String reason) {
        String taskLabel = CrimsonReputationStateRunner.currentTaskLabel();
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Dropping " + taskLabel + " in " + CrimsonReputationMacroFeature.macroState
                + " (" + reason + ") at " + PlayerLocationFormatter.INSTANCE.getNoPlayer()
        );
        CrimsonReputationMacroFeature.factionStatus.reset();
        if (CrimsonReputationMacroFeature.factionTask != null) {
            CrimsonReputationMacroFeature.factionTask.cleanup();
        }
        CrimsonReputationMacroFeature.factionTask = null;
        CrimsonReputationMacroFeature.factionTravelHelper.updateFactionTravel();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        transitionTo(macro, CrimsonReputationMacroFeature.MacroState.SELECT);
    }

    public static void skipForToday(CrimsonReputationMacroFeature macro, String key, String reason) {
        NebulaChatLogger.logText(macro.getMacroName(), "Skipping " + key + " for today: " + reason);
        NebulaChatLogger.processTextPrimary(macro.getMacroName(), "Skipping " + key + " for today: " + reason);
        CrimsonReputationMacroFeature.currentCacheMap.put(key, reason);
    }

    public static void stopWithError(CrimsonReputationMacroFeature macro, String reason) {
        NebulaChatLogger.logText(macro.getMacroName(), "Stopping: " + reason);
        NebulaChatLogger.processTextSecondary(macro.getMacroName(), reason);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.AUTOMATION);
    }

    public static void transitionTo(CrimsonReputationMacroFeature macro, CrimsonReputationMacroFeature.MacroState nextState) {
        if (CrimsonReputationMacroFeature.macroState != nextState) {
            NebulaChatLogger.logText(macro.getMacroName(), CrimsonReputationMacroFeature.macroState + " -> " + nextState);
        }
        CrimsonReputationMacroFeature.macroState = nextState;
    }

    public static void resetForNewDay(CrimsonReputationMacroFeature macro) {
        CrimsonReputationMacroFeature.activeCounter = FactionQuestTracker.INSTANCE.getCounter();
        NebulaChatLogger.logText(macro.getMacroName(), "New day, starting over");
        dropCurrentTask(macro, "a new day");
        resetSessionState();
    }

    public static void resetSessionState() {
        CrimsonReputationMacroFeature.active = false;
        CrimsonReputationMacroFeature.counter = 0;
        CrimsonReputationMacroFeature.currentCacheMap.clear();
        CrimsonReputationMacroFeature.primaryCacheMap.clear();
        CrimsonReputationMacroFeature.cacheMap.clear();
        CrimsonReputationMacroFeature.crimsonBoss = null;
        CrimsonReputationMacroFeature.activeCrimsonBoss = null;
        CrimsonReputationMacroFeature.activeCacheMap.clear();
        CrimsonReputationMacroFeature.primaryActive = false;
        CrimsonReputationMacroFeature.secondaryActive = false;
        CrimsonReputationMacroFeature.currentCounter = 0;
    }
}
