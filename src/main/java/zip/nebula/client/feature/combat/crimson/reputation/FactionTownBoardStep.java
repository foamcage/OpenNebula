package zip.nebula.client.feature.combat.crimson.reputation;

import java.util.Collection;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.feature.combat.core.TownBoardMenuTask;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionQuest;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FactionTownBoardStep implements CrimsonQuestTask {
    private static final String LOG_TAG = "Faction Board";

    private final CrimsonFaction crimsonFaction;
    private final boolean readMode;
    private final String statusText;
    private final BlockPos targetPos;
    private TaskStepResult stepResult;

    public FactionTownBoardStep(CrimsonFaction crimsonFaction, boolean readMode) {
        this.crimsonFaction = crimsonFaction;
        this.readMode = readMode;
        this.statusText = readMode ? "Reading the Town Board" : "Claiming at the Town Board";
        this.targetPos = crimsonFaction.getBlockPos();
        this.stepResult = TaskStepResult.Running.INSTANCE;
    }

    @Override
    public String getStatusText() {
        return this.statusText;
    }

    @Override
    public BlockPos getTargetPos() {
        return this.targetPos;
    }

    @Override
    public void startQuest() {
        String location = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        Collection<?> quests = FactionQuestTracker.INSTANCE.getCacheMap().values();
        NebulaChatLogger.logText(
            LOG_TAG,
            this.statusText + " of the " + this.crimsonFaction.getLabel() + "s from " + location + ", the quests are " + quests
        );
        TownBoardMenuTask.BoardActionCallbacks callbacks = new TownBoardMenuTask.BoardActionCallbacks(
            this.readMode,
            (Function1) quest -> FactionTownBoardStep.canClaimQuest((CrimsonFactionQuest) quest),
            this::onBoardSuccess,
            (Function1) reason -> this.onBoardFailure((String) reason)
        );
        TownBoardMenuTask.INSTANCE.handleCrimsonFaction(this.crimsonFaction, callbacks);
    }

    @Override
    public TaskStepResult tickQuest() {
        return this.stepResult;
    }

    @Override
    public void cleanup() {
        TownBoardMenuTask.INSTANCE.stopIfRunning();
    }

    private static boolean canClaimQuest(CrimsonFactionQuest quest) {
        return quest.getStage().isEnabled();
    }

    private void onBoardSuccess() {
        NebulaChatLogger.logText(LOG_TAG, "The Town Board is done, the quests are " + FactionQuestTracker.INSTANCE.getCacheMap().values());
        this.stepResult = TaskStepResult.Done.INSTANCE;
    }

    private Unit onBoardFailure(String reason) {
        NebulaChatLogger.logText(LOG_TAG, "The Town Board failed: " + reason + ", the quests are " + FactionQuestTracker.INSTANCE.getCacheMap().values());
        this.stepResult = new TaskStepResult.Failed(reason);
        return Unit.INSTANCE;
    }
}
