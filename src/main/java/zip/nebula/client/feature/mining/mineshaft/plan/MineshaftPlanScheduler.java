package zip.nebula.client.feature.mining.mineshaft.plan;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import zip.nebula.client.feature.mining.core.InterruptActivity;
import zip.nebula.client.feature.mining.core.PickInputs;
import zip.nebula.client.feature.mining.core.StepActivity;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftColdEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatRole;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEmergencyReason;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftController;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftExitReason;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepContext;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepOutcome;
import zip.nebula.client.feature.miningqol.core.CorpseShareState;

public final class MineshaftPlanScheduler {

    public static final MineshaftPlanScheduler INSTANCE = new MineshaftPlanScheduler();

    public final MineshaftStepContext resolveMineshaftStep(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        if (mineshaftController.getTRIAGE() == MineshaftRunPhase.ENDED) {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        }
        ShaftFacts entry = mineshaftTriageSnapshot.getEntry();
        if (!entry.isInShaft()) {
            return this.resolveEntry(mineshaftController, this.resolveRope(entry));
        }
        MineshaftMobThreatEvaluator.INSTANCE.recordIncomingMobHit(entry, mineshaftController.getMineshaftTracker());
        boolean combatEligible = this.canHandleEntry(
                mineshaftController.getClientInterface(),
                mineshaftController.getMineshaftTracker());
        MineshaftTriageDecision triageDecision = MineshaftColdEvaluator.INSTANCE.evaluateStayOrLeave(
                entry,
                mineshaftController.getMineshaftTracker(),
                mineshaftController.getMineshaftRoom(),
                mineshaftController.getTRIAGE(),
                combatEligible);
        if (mineshaftTriageSnapshot.isSecondaryEnabled()) {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        }
        if (mineshaftController.getTRIAGE() == MineshaftRunPhase.STOPPED) {
            return triageDecision == MineshaftTriageDecision.STAY
                    ? MineshaftStepContext.IdleSpec.INSTANCE
                    : MineshaftStepContext.AlertSpec.INSTANCE;
        }
        return this.dispatchTriageDecision(mineshaftController, mineshaftTriageSnapshot, triageDecision);
    }

    private MineshaftStepContext dispatchTriageDecision(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot,
            MineshaftTriageDecision triageDecision) {
        return switch (triageDecision) {
            case EMERGENCY -> this.resolveMineshaftStepSecondary(mineshaftController, mineshaftTriageSnapshot);
            case LEAVE -> {
                if (mineshaftController.getTRIAGE() != MineshaftRunPhase.LEAVING) {
                    yield this.resolveMineshaftStepAlt(mineshaftController, mineshaftController.getClientInterface());
                }
                yield this.dispatchStayOrLeavingPhase(mineshaftController, mineshaftTriageSnapshot);
            }
            case STAY -> this.dispatchStayOrLeavingPhase(mineshaftController, mineshaftTriageSnapshot);
        };
    }

    private MineshaftStepContext dispatchStayOrLeavingPhase(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        if (mineshaftController.getTRIAGE() == MineshaftRunPhase.LEAVING) {
            return this.resolveMineshaftStepAltAlt(mineshaftController, mineshaftTriageSnapshot);
        }
        return switch (mineshaftController.getTRIAGE()) {
            case TRIAGE -> this.resolveMineshaftStepFallback(mineshaftController, mineshaftTriageSnapshot);
            case RUNNING -> this.resolveMineshaftStepExtra(mineshaftController, mineshaftTriageSnapshot);
            default -> MineshaftStepContext.IdleSpec.INSTANCE;
        };
    }

    public final MineshaftStepContext.End resolveEntry(
            MineshaftController mineshaftController,
            MineshaftExitReason mineshaftExitReason) {
        mineshaftController.setTRIAGE(MineshaftRunPhase.ENDED);
        mineshaftController.setClientInterface(null);
        mineshaftController.setClientClass(null);
        return new MineshaftStepContext.End(mineshaftExitReason);
    }

    public final MineshaftExitReason resolveRope(ShaftFacts shaftFacts) {
        if (shaftFacts.isDiedSeen()) {
            return MineshaftExitReason.DEATH;
        }
        if (shaftFacts.isBonusSeen()) {
            return MineshaftExitReason.ROPE;
        }
        if (shaftFacts.getTransfer() == CorpseShareState.KICKED) {
            return MineshaftExitReason.KICKED;
        }
        return MineshaftExitReason.WARP;
    }

    public final boolean canHandleEntry(MineshaftPlanDecision mineshaftPlanDecision) {
        return mineshaftPlanDecision instanceof StepActivity stepActivity
                && stepActivity.getStep() instanceof MineshaftStepAction.Leave;
    }

    public final boolean canHandleEntry(
            MineshaftPlanDecision mineshaftPlanDecision,
            MineshaftRunState mineshaftRunState) {
        return switch (mineshaftPlanDecision) {
            case null -> false;
            case StepActivity stepActivity -> isCombatStepEngaged(stepActivity.getStep(), mineshaftRunState);
            case InterruptActivity interruptActivity -> interruptActivity.getKind() == MineshaftCombatRole.LITTLEFOOT
                    && mineshaftRunState.isFossilCombatEngaged();
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    private boolean isCombatStepEngaged(MineshaftStepAction step, MineshaftRunState mineshaftRunState) {
        if (step instanceof MineshaftStepAction.Kill) {
            return true;
        }
        if (step instanceof MineshaftStepAction.Littlefoot && mineshaftRunState.isFossilCombatEngaged()) {
            return true;
        }
        return step instanceof MineshaftStepAction.Sweep && mineshaftRunState.isSweepDefendEligible();
    }

    private MineshaftStepContext resolveMineshaftStepSecondary(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        long tick = mineshaftTriageSnapshot.getEntry().getTick();
        Long leaveStartTick = mineshaftTracker.getLeaveStartTick();
        long effectiveLeaveStart;
        if (leaveStartTick != null) {
            effectiveLeaveStart = leaveStartTick;
        } else {
            mineshaftTracker.setLeaveStartTick(tick);
            effectiveLeaveStart = tick;
        }
        mineshaftController.setTRIAGE(MineshaftRunPhase.LEAVING);
        MineshaftPlanDecision activeDecision = mineshaftController.getClientInterface();
        boolean noRope = mineshaftTracker.getExitReason() == MineshaftEmergencyReason.NO_ROPE;
        if (activeDecision != null && (!this.canHandleEntry(activeDecision) || noRope)) {
            mineshaftController.setClientInterface(null);
            mineshaftController.setClientClass(null);
            return new MineshaftStepContext.Stop(activeDecision);
        }
        return this.resolveEmergencyWarpOrContinue(
                mineshaftTracker,
                mineshaftTriageSnapshot,
                activeDecision,
                tick,
                effectiveLeaveStart,
                noRope);
    }

    private MineshaftStepContext resolveEmergencyWarpOrContinue(
            MineshaftRunState mineshaftTracker,
            MineshaftTriageSnapshot mineshaftTriageSnapshot,
            MineshaftPlanDecision activeDecision,
            long tick,
            long effectiveLeaveStart,
            boolean noRope) {
        Long emergencyLeaveStartTick = mineshaftTracker.getEmergencyLeaveStartTick();
        long initialDelay = noRope ? 0L : 5L;
        boolean readyToWarp = emergencyLeaveStartTick == null
                ? tick - effectiveLeaveStart >= initialDelay
                : tick - emergencyLeaveStartTick >= 60L;
        if (readyToWarp) {
            mineshaftTracker.setEmergencyLeaveStartTick(tick);
            return MineshaftStepContext.WarpSpec.INSTANCE;
        }
        if (activeDecision == null) {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        }
        MineshaftStepOutcome running = mineshaftTriageSnapshot.getRunning();
        return running != null && running != MineshaftStepOutcome.RUNNING
                ? MineshaftStepContext.IdleSpec.INSTANCE
                : MineshaftStepContext.ContinueSpec.INSTANCE;
    }

    private MineshaftStepContext resolveMineshaftStepAlt(
            MineshaftController mineshaftController,
            MineshaftPlanDecision mineshaftPlanDecision) {
        MineshaftRunPlan currentPlan = mineshaftController.getMineshaftPlan();
        if (currentPlan == null) {
            currentPlan = new MineshaftRunPlan(
                    "Leave",
                    CollectionsKt.listOf(MineshaftStepAction.Leave.INSTANCE),
                    "left before triage finished");
        }
        int existingLeaveIdx = findLeaveStepIndex(currentPlan.getSteps());
        int targetIndex = existingLeaveIdx >= 0 ? existingLeaveIdx : currentPlan.getSteps().size();
        MineshaftRunPlan updatedPlan = existingLeaveIdx >= 0
                ? currentPlan
                : MineshaftRunPlan.copyWithDefaults(
                        currentPlan,
                        null,
                        CollectionsKt.plus(currentPlan.getSteps(), MineshaftStepAction.Leave.INSTANCE),
                        null,
                        5,
                        null);
        mineshaftController.setMineshaftPlan(updatedPlan);
        StepActivity stepActivity = new StepActivity(targetIndex, MineshaftStepAction.Leave.INSTANCE);
        mineshaftController.setTRIAGE(MineshaftRunPhase.LEAVING);
        mineshaftController.setCount(targetIndex);
        mineshaftController.setClientInterface(stepActivity);
        mineshaftController.setClientClass(null);
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        mineshaftTracker.setLeaveAttempts(mineshaftTracker.getLeaveAttempts() + 1);
        return mineshaftPlanDecision == null
                ? new MineshaftStepContext.Start(stepActivity)
                : new MineshaftStepContext.StopThenStart(mineshaftPlanDecision, stepActivity);
    }

    private int findLeaveStepIndex(List<?> steps) {
        int index = 0;
        for (Object stepObj : steps) {
            if (stepObj instanceof MineshaftStepAction.Leave) {
                return index;
            }
            index++;
        }
        return -1;
    }

    private MineshaftStepContext resolveMineshaftStepAltAlt(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        MineshaftPlanDecision clientInterface = mineshaftController.getClientInterface();
        if (this.canHandleEntry(clientInterface)) {
            if (mineshaftTriageSnapshot.getRunning() != null
                    && mineshaftTriageSnapshot.getRunning() != MineshaftStepOutcome.RUNNING) {
                mineshaftTracker.setLeaveFailed(true);
                mineshaftTracker.setLeaveFailedTick(mineshaftTriageSnapshot.getEntry().getTick());
                mineshaftController.setClientInterface(null);
                return MineshaftStepContext.IdleSpec.INSTANCE;
            }
            return MineshaftStepContext.ContinueSpec.INSTANCE;
        }
        if (!mineshaftTracker.isLeaveFailed()) {
            return this.resolveMineshaftStepAlt(mineshaftController, clientInterface);
        }
        if (mineshaftController.getMineshaftRoom().isEmergencyWarp()) {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        }
        long elapsedSinceFail = mineshaftTriageSnapshot.getEntry().getTick() - mineshaftTracker.getLeaveFailedTick();
        return elapsedSinceFail < 100L
                ? MineshaftStepContext.IdleSpec.INSTANCE
                : this.resolveMineshaftStepAlt(mineshaftController, null);
    }

    private MineshaftStepContext resolveMineshaftStepFallback(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        ShaftFacts entry = mineshaftTriageSnapshot.getEntry();
        if (!mineshaftTriageSnapshot.isAltEnabled() || (!entry.hasActiveThreat() && entry.getAgeTicks() < 200L)) {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        }
        mineshaftController.setMineshaftPlan(
                MineshaftPlanSummary.INSTANCE.resolveEntry(entry, mineshaftController.getMineshaftRoom()));
        mineshaftController.setPrimaryClientClass(this.resolvePickInputs(entry));
        mineshaftController.setTRIAGE(MineshaftRunPhase.RUNNING);
        return this.resolveMineshaftStepAlt(mineshaftController, 0, null);
    }

    private MineshaftStepContext resolveMineshaftStepExtra(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        MineshaftStepContext reevaluated = this.tryReevaluateRunningPlan(mineshaftController, mineshaftTriageSnapshot);
        if (reevaluated != null) {
            return reevaluated;
        }
        MineshaftPlanDecision activeDecision = mineshaftController.getClientInterface();
        if (activeDecision == null) {
            return this.resolveMineshaftStepAlt(mineshaftController, mineshaftController.getCount(), null);
        }
        MineshaftStepOutcome outcome = mineshaftTriageSnapshot.getRunning();
        if (outcome == null) {
            outcome = MineshaftStepOutcome.RUNNING;
        }
        return switch (activeDecision) {
            case InterruptActivity interruptActivity -> this.handleActiveInterrupt(
                    mineshaftController,
                    mineshaftTriageSnapshot.getEntry(),
                    interruptActivity,
                    outcome);
            case StepActivity stepActivity -> this.handleActiveStep(
                    mineshaftController,
                    mineshaftTriageSnapshot,
                    stepActivity,
                    outcome);
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    private MineshaftStepContext tryReevaluateRunningPlan(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        ShaftFacts entry = mineshaftTriageSnapshot.getEntry();
        PickInputs pickInputs = this.resolvePickInputs(entry);
        MineshaftPlanDecision clientInterface = mineshaftController.getClientInterface();
        boolean eligible = !mineshaftTriageSnapshot.isEnabled()
                && !(clientInterface instanceof InterruptActivity)
                && !mineshaftTracker.isPlanLocked()
                && !mineshaftTracker.isPlanReevaluated()
                && !Objects.equals(pickInputs, mineshaftController.getPrimaryClientClass());
        if (!eligible) {
            return null;
        }
        mineshaftTracker.setPlanReevaluated(true);
        mineshaftController.setPrimaryClientClass(pickInputs);
        MineshaftRunPlan previousPlan = mineshaftController.getMineshaftPlan();
        MineshaftRunPlan updatedPlan = MineshaftPlanSummary.INSTANCE.resolveEntry(
                entry,
                mineshaftController.getMineshaftRoom());
        mineshaftController.setMineshaftPlan(updatedPlan);
        List<?> previousSteps = previousPlan != null ? previousPlan.getSteps() : null;
        if (Objects.equals(updatedPlan.getSteps(), previousSteps)) {
            return null;
        }
        mineshaftController.setClientClass(null);
        mineshaftTracker.getStepAttemptCounts().clear();
        return this.resolveMineshaftStepAlt(mineshaftController, 0, clientInterface);
    }

    private MineshaftStepContext handleActiveInterrupt(
            MineshaftController mineshaftController,
            ShaftFacts entry,
            InterruptActivity interruptActivity,
            MineshaftStepOutcome outcome) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        MineshaftCombatRole role = interruptActivity.getKind();
        if (outcome != MineshaftStepOutcome.RUNNING) {
            this.recordEntry(mineshaftTracker, role, outcome);
            return this.resolveMineshaftStep(mineshaftController, role, null);
        }
        mineshaftController.setPrimaryCount(mineshaftController.getPrimaryCount() + 1);
        if (mineshaftController.getPrimaryCount() < this.resolveCount(role)) {
            return MineshaftStepContext.ContinueSpec.INSTANCE;
        }
        this.recordEntry(mineshaftTracker, role, MineshaftStepOutcome.DONE);
        if (role == MineshaftCombatRole.DEFEND) {
            mineshaftTracker.setDefendCooldownUntilTick(entry.getTick() + 100L);
            mineshaftTracker.setDefendDamageBaseline(entry.getMobHits());
        }
        return this.resolveMineshaftStep(mineshaftController, role, interruptActivity);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private MineshaftStepContext handleActiveStep(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot,
            StepActivity stepActivity,
            MineshaftStepOutcome outcome) {
        if (outcome != MineshaftStepOutcome.RUNNING) {
            return this.resolveMineshaftStepEntry(mineshaftController, stepActivity);
        }
        MineshaftCombatRole role = this.resolveDefend(mineshaftController, mineshaftTriageSnapshot, stepActivity);
        if (role == null) {
            return MineshaftStepContext.ContinueSpec.INSTANCE;
        }
        InterruptActivity interruptActivity = new InterruptActivity(role);
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        Map phaseRetryCounts = mineshaftTracker.getPhaseRetryCounts();
        Integer currentRetries = (Integer) phaseRetryCounts.get(role);
        phaseRetryCounts.put(role, (currentRetries != null ? currentRetries : 0) + 1);
        mineshaftController.setClientClass(stepActivity);
        mineshaftController.setClientInterface(interruptActivity);
        mineshaftController.setPrimaryCount(0);
        return new MineshaftStepContext.StopThenStart(stepActivity, interruptActivity);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private MineshaftStepContext resolveMineshaftStep(
            MineshaftController mineshaftController,
            MineshaftCombatRole mineshaftCombatRole,
            MineshaftPlanDecision mineshaftPlanDecision) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        StepActivity clientClass = mineshaftController.getClientClass();
        mineshaftController.setClientClass(null);
        if (clientClass == null) {
            return this.resolveMineshaftStepAlt(
                    mineshaftController,
                    mineshaftController.getCount(),
                    mineshaftPlanDecision);
        }
        if (mineshaftCombatRole != MineshaftCombatRole.DEFEND) {
            Map stepAttemptCounts = mineshaftTracker.getStepAttemptCounts();
            Integer previousAttempts = (Integer) stepAttemptCounts.get(clientClass.getIndex());
            int attempts = (previousAttempts != null ? previousAttempts : 0) + 1;
            stepAttemptCounts.put(clientClass.getIndex(), attempts);
            if (attempts > 6) {
                return this.resolveMineshaftStepEntry(mineshaftController, clientClass);
            }
        }
        mineshaftController.setClientInterface(clientClass);
        return mineshaftPlanDecision == null
                ? new MineshaftStepContext.Start(clientClass)
                : new MineshaftStepContext.StopThenStart(mineshaftPlanDecision, clientClass);
    }

    private int resolveCount(MineshaftCombatRole mineshaftCombatRole) {
        return mineshaftCombatRole == MineshaftCombatRole.DEFEND ? 400 : Integer.MAX_VALUE;
    }

    public final boolean canHandleEntryAlt(MineshaftRunState mineshaftRunState, ShaftFacts shaftFacts) {
        boolean onCooldown = shaftFacts.getTick() < mineshaftRunState.getDefendCooldownUntilTick()
                && shaftFacts.getMobHits() <= mineshaftRunState.getDefendDamageBaseline();
        return !onCooldown && MineshaftMobThreatEvaluator.INSTANCE.hasAnyDefendableThreat(shaftFacts, mineshaftRunState);
    }

    private MineshaftStepContext resolveMineshaftStepEntry(
            MineshaftController mineshaftController,
            StepActivity stepActivity) {
        if (!(stepActivity.getStep() instanceof MineshaftStepAction.Prepare)
                && !(stepActivity.getStep() instanceof MineshaftStepAction.Keys)) {
            mineshaftController.getMineshaftTracker().setPlanLocked(true);
        }
        return this.resolveMineshaftStepAlt(mineshaftController, stepActivity.getIndex() + 1, null);
    }

    private MineshaftStepContext resolveMineshaftStepAlt(
            MineshaftController mineshaftController,
            int idx,
            MineshaftPlanDecision mineshaftPlanDecision) {
        MineshaftRunPlan mineshaftPlan = mineshaftController.getMineshaftPlan();
        List<?> steps = mineshaftPlan != null ? mineshaftPlan.getSteps() : null;
        if (steps == null) {
            steps = CollectionsKt.emptyList();
        }
        MineshaftStepAction nextStep = (MineshaftStepAction) CollectionsKt.getOrNull(steps, idx);
        if (nextStep == null || nextStep instanceof MineshaftStepAction.Leave) {
            return this.resolveMineshaftStepAlt(mineshaftController, mineshaftPlanDecision);
        }
        mineshaftController.setCount(idx);
        StepActivity stepActivity = new StepActivity(idx, nextStep);
        if (nextStep instanceof MineshaftStepAction.Stop) {
            mineshaftController.setTRIAGE(MineshaftRunPhase.STOPPED);
            mineshaftController.setClientInterface(null);
        } else {
            mineshaftController.setClientInterface(stepActivity);
        }
        return mineshaftPlanDecision == null
                ? new MineshaftStepContext.Start(stepActivity)
                : new MineshaftStepContext.StopThenStart(mineshaftPlanDecision, stepActivity);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private MineshaftCombatRole resolveDefend(
            MineshaftController mineshaftController,
            MineshaftTriageSnapshot mineshaftTriageSnapshot,
            StepActivity stepActivity) {
        if (mineshaftTriageSnapshot.isEnabled()) {
            return null;
        }
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        Set activeRoles = this.canHandleEntryAlt(mineshaftTracker, mineshaftTriageSnapshot.getEntry())
                ? SetsKt.plus(mineshaftTriageSnapshot.getEntries(), MineshaftCombatRole.DEFEND)
                : mineshaftTriageSnapshot.getEntries();
        for (Object item : MineshaftCombatRole.getEntries()) {
            MineshaftCombatRole role = (MineshaftCombatRole) item;
            if (this.isRoleEligibleForInterrupt(role, activeRoles, mineshaftTracker, stepActivity)) {
                return role;
            }
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    private boolean isRoleEligibleForInterrupt(
            MineshaftCombatRole role,
            Set activeRoles,
            MineshaftRunState mineshaftTracker,
            StepActivity stepActivity) {
        if (!activeRoles.contains(role) || mineshaftTracker.getCompletedPhases().contains(role)) {
            return false;
        }
        if (role != MineshaftCombatRole.DEFEND) {
            Object rawRetries = mineshaftTracker.getPhaseRetryCounts().get(role);
            int retries = rawRetries != null ? ((Number) rawRetries).intValue() : 0;
            if (retries >= 6) {
                return false;
            }
        }
        return role != MineshaftCombatRole.DEFEND || !INSTANCE.canHandleEntry(stepActivity, mineshaftTracker);
    }

    @SuppressWarnings("unchecked")
    private void recordEntry(
            MineshaftRunState mineshaftRunState,
            MineshaftCombatRole mineshaftCombatRole,
            MineshaftStepOutcome mineshaftStepOutcome) {
        if (mineshaftStepOutcome == MineshaftStepOutcome.FAILED) {
            mineshaftRunState.getCompletedPhases().add(mineshaftCombatRole);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private PickInputs resolvePickInputs(ShaftFacts shaftFacts) {
        Iterable tabCorpses = shaftFacts.getTabCorpses();
        MineshaftCode code = shaftFacts.getCode();
        List types = new ArrayList(CollectionsKt.collectionSizeOrDefault(tabCorpses, 10));
        for (Object item : tabCorpses) {
            TabCorpse tabCorpse = (TabCorpse) item;
            types.add(tabCorpse.getType());
        }
        return new PickInputs(code, CollectionsKt.sorted(types));
    }
}
