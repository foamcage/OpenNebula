package zip.nebula.client.feature.combat.crimson.reputation;

import java.util.Objects;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature;
import zip.nebula.client.feature.dojo.DojoArenaState;
import zip.nebula.client.feature.dojo.DojoKitManager;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;

public final class DojoKitRestoreTask implements CrimsonQuestTask {
    public static final long SESSION_DURATION = DurationKt.toDuration(7, DurationUnit.MINUTES);
    private static final String LOG_TAG = "Faction Dojo Kit";
    private static final String STATUS_TEXT = "Putting the kit back on after the Dojo";

    private DojoKitManager dojoKitManager;
    private final CooldownTimer cooldownTimer = new CooldownTimer(SESSION_DURATION);
    private final StateLogger factionDojoKit = new StateLogger(LOG_TAG);

    @Override
    public String getStatusText() {
        return STATUS_TEXT;
    }

    @Override
    public void startQuest() {
        StashedKit stashedKit = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
        boolean inArena = DojoArenaState.INSTANCE.isEnabled();
        String location = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        NebulaChatLogger.logText(LOG_TAG, "Putting back " + stashedKit + ", in the arena " + inArena + ", at " + location);
        this.cooldownTimer.reset();
    }

    @Override
    public TaskStepResult tickQuest() {
        this.factionDojoKit.log("In the arena " + DojoArenaState.INSTANCE.isEnabled());
        if (DojoArenaState.INSTANCE.isEnabled()) {
            CrimsonReputationMacroFeature.INSTANCE.pause(MacroInterruptType.ARENA);
            if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
                return new TaskStepResult.Failed("Still in the Dojo arena");
            }
            return TaskStepResult.Running.INSTANCE;
        }

        CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
        if (this.dojoKitManager == null) {
            this.dojoKitManager = DojoKitManager.COMPANION.getDojoKitManagerNow();
        }

        TaskStepResult stepResult = this.dojoKitManager.getStepResult();
        if (Objects.equals(stepResult, TaskStepResult.Done.INSTANCE)) {
            StashedKit remaining = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
            NebulaChatLogger.logText(LOG_TAG, "Done putting the kit back, still saved as away: " + remaining);
            if (remaining != null) {
                return new TaskStepResult.Failed("Part of the kit is still away: " + remaining);
            }
        }
        return stepResult;
    }

    @Override
    public void cleanup() {
        if (this.dojoKitManager != null) {
            this.dojoKitManager.updateDojoKit();
        }
        CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
    }

    @Override
    public BlockPos getTargetPos() {
        return null;
    }
}
