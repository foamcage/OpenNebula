package zip.nebula.client.feature.combat.crimson.reputation;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionQuest;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.feature.combat.crimson.FactionItemBuyer;
import zip.nebula.client.feature.combat.crimson.FactionQuestStatus;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FactionFetchTask implements CrimsonQuestTask {
    private static final String LOG_TAG = "Faction Fetch";

    private final CrimsonFactionQuest questEntry;
    private final double threshold;
    private final String statusText;
    private final String subStatus;
    private final FactionItemBuyer factionItemBuyer;

    public FactionFetchTask(CrimsonFactionQuest questEntry, double threshold) {
        this.questEntry = questEntry;
        this.threshold = threshold;
        this.statusText = "Getting " + questEntry.getAmount() + "x " + questEntry.getName();
        this.subStatus = questEntry.getText();
        this.factionItemBuyer = new FactionItemBuyer(questEntry.getName(), questEntry.getAmount(), threshold);
    }

    @Override
    public String getStatusText() {
        return this.statusText;
    }

    @Override
    public String getSubStatus() {
        return this.subStatus;
    }

    @Override
    public void startQuest() {
        NebulaChatLogger.logText(LOG_TAG, "Getting the items of " + this.questEntry + ", at most " + this.threshold + " coins");
    }

    @Override
    public TaskStepResult tickQuest() {
        TaskStepResult stepResult = this.factionItemBuyer.getStepResult();
        if (Objects.equals(stepResult, TaskStepResult.Done.INSTANCE)) {
            NebulaChatLogger.logText(LOG_TAG, "The items of " + this.questEntry.getName() + " are in the inventory, the quest is deliverable");
            FactionQuestTracker.INSTANCE.handleCrimsonQuestCategory(this.questEntry.getCategory(), FactionQuestStatus.DELIVERABLE);
        }
        return stepResult;
    }

    @Override
    public void cleanup() {
        this.factionItemBuyer.updateItemBuyer();
    }

    @Override
    public BlockPos getTargetPos() {
        return null;
    }
}
