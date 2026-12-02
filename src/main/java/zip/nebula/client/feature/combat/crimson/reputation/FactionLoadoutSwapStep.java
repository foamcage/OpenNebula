package zip.nebula.client.feature.combat.crimson.reputation;

import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FactionLoadoutSwapStep implements CrimsonQuestTask {
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);
    private static final String LOG_TAG = "Faction Loadout";

    private final int counter;
    private final BlockPos targetPos;
    private final String subStatus;
    private final String statusText;
    private TaskStepResult stepResult;
    private final CooldownTimer cooldownTimer;

    public FactionLoadoutSwapStep(int counter, BlockPos targetPos, String subStatus) {
        this.counter = counter;
        this.targetPos = targetPos;
        this.subStatus = subStatus;
        this.statusText = "Swapping to loadout " + counter;
        this.stepResult = TaskStepResult.Running.INSTANCE;
        this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
    }

    public int getCounter() {
        return this.counter;
    }

    @Override
    public BlockPos getTargetPos() {
        return this.targetPos;
    }

    @Override
    public String getSubStatus() {
        return this.subStatus;
    }

    @Override
    public String getStatusText() {
        return this.statusText;
    }

    @Override
    public void startQuest() {
        String location = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        NebulaChatLogger.logText(LOG_TAG, "Swapping to loadout " + this.counter + " for " + this.subStatus + " at " + location);
        this.cooldownTimer.reset();
        LoadoutSwapperTask.LoadoutSettings settings = new LoadoutSwapperTask.LoadoutSettings(
            (Function0) this::onSwapSuccess,
            (Function0) this::onSwapFailure
        );
        LoadoutSwapperTask.INSTANCE.applyCountPrimary(this.counter, settings);
    }

    @Override
    public TaskStepResult tickQuest() {
        boolean timedOut = Objects.equals(this.stepResult, TaskStepResult.Running.INSTANCE)
            && CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null);
        if (timedOut) {
            return new TaskStepResult.Failed("Loadout " + this.counter + " took too long to swap to");
        }
        return this.stepResult;
    }

    @Override
    public void cleanup() {
        LoadoutSwapperTask.INSTANCE.stopIfRunning();
    }

    private Unit onSwapSuccess() {
        String elapsed = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
        NebulaChatLogger.logText(LOG_TAG, "Loadout " + this.counter + " is on after " + elapsed);
        this.stepResult = TaskStepResult.Done.INSTANCE;
        return Unit.INSTANCE;
    }

    private Unit onSwapFailure() {
        String elapsed = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
        NebulaChatLogger.logText(LOG_TAG, "The swap to loadout " + this.counter + " failed after " + elapsed);
        this.stepResult = new TaskStepResult.Failed("Couldn't swap to loadout " + this.counter);
        return Unit.INSTANCE;
    }
}
