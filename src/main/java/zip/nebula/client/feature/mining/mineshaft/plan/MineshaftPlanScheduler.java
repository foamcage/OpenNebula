package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import zip.nebula.client.feature.miningqol.core.CorpseShareState;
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
public final class MineshaftPlanScheduler {

    public static final MineshaftPlanScheduler INSTANCE = new MineshaftPlanScheduler();

    public final MineshaftStepContext resolveMineshaftStep(MineshaftController mineshaftController, MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        if (mineshaftController.getTRIAGE() == MineshaftRunPhase.ENDED) {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        } else {
            ShaftFacts entry = mineshaftTriageSnapshot.getEntry();
            if (!entry.isInShaft()) {
                return this.resolveEntry(mineshaftController, this.resolveRope(entry));
            } else {
                MineshaftMobThreatEvaluator.INSTANCE.recordIncomingMobHit(entry, mineshaftController.getMineshaftTracker());
                MineshaftTriageDecision mineshaftTriageDecision = MineshaftColdEvaluator.INSTANCE.evaluateStayOrLeave(entry, mineshaftController.getMineshaftTracker(), mineshaftController.getMineshaftRoom(), mineshaftController.getTRIAGE(), this.canHandleEntry(mineshaftController.getClientInterface(), mineshaftController.getMineshaftTracker()));
                if (mineshaftTriageSnapshot.isSecondaryEnabled()) {
                    return MineshaftStepContext.IdleSpec.INSTANCE;
                } else if (mineshaftController.getTRIAGE() == MineshaftRunPhase.STOPPED) {
                    return mineshaftTriageDecision == MineshaftTriageDecision.STAY ? MineshaftStepContext.IdleSpec.INSTANCE : MineshaftStepContext.AlertSpec.INSTANCE;
                } else {
                    switch(MineshaftPlanScheduler.Entry.stateIndices[mineshaftTriageDecision.ordinal()]) {
                        case 1:
                            return this.resolveMineshaftStepSecondary(mineshaftController, mineshaftTriageSnapshot);
                        case 2:
                            if (mineshaftController.getTRIAGE() != MineshaftRunPhase.LEAVING) {
                                return this.resolveMineshaftStepAlt(mineshaftController, mineshaftController.getClientInterface());
                            }
                        case 3:
                            if (mineshaftController.getTRIAGE() == MineshaftRunPhase.LEAVING) {
                                return this.resolveMineshaftStepAltAlt(mineshaftController, mineshaftTriageSnapshot);
                            }
                            return switch(MineshaftPlanScheduler.Entry.secondaryStateIndices[mineshaftController.getTRIAGE().ordinal()]) {
                                case 1 ->
                                    this.resolveMineshaftStepFallback(mineshaftController, mineshaftTriageSnapshot);
                                case 2 ->
                                    this.resolveMineshaftStepExtra(mineshaftController, mineshaftTriageSnapshot);
                                default ->
                                    (MineshaftStepContext) MineshaftStepContext.IdleSpec.INSTANCE;
                            };
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
            }
        }
    }

    public final MineshaftStepContext.End resolveEntry(MineshaftController mineshaftController, MineshaftExitReason mineshaftExitReason) {
        mineshaftController.setTRIAGE(MineshaftRunPhase.ENDED);
        mineshaftController.setClientInterface(null);
        mineshaftController.setClientClass(null);
        return new MineshaftStepContext.End(mineshaftExitReason);
    }

    public final MineshaftExitReason resolveRope(ShaftFacts shaftFacts) {
        return shaftFacts.isDiedSeen() ? MineshaftExitReason.DEATH : (shaftFacts.isBonusSeen() ? MineshaftExitReason.ROPE : (shaftFacts.getTransfer() == CorpseShareState.KICKED ? MineshaftExitReason.KICKED : MineshaftExitReason.WARP));
    }

    public final boolean canHandleEntry(MineshaftPlanDecision mineshaftPlanDecision) {
        return mineshaftPlanDecision instanceof StepActivity && ((StepActivity) mineshaftPlanDecision).getStep() instanceof MineshaftStepAction.Leave;
    }

    public final boolean canHandleEntry(MineshaftPlanDecision mineshaftPlanDecision, MineshaftRunState mineshaftRunState) {
        return switch ((Object) (mineshaftPlanDecision)) {
         case null -> false;
         case zip.nebula.client.feature.mining.core.StepActivity _ -> ((StepActivity) mineshaftPlanDecision).getStep() instanceof MineshaftStepAction.Kill || ((StepActivity) mineshaftPlanDecision).getStep() instanceof MineshaftStepAction.Littlefoot && mineshaftRunState.isFossilCombatEngaged() || ((StepActivity) mineshaftPlanDecision).getStep() instanceof MineshaftStepAction.Sweep && mineshaftRunState.isSweepDefendEligible();
         case zip.nebula.client.feature.mining.core.InterruptActivity _ -> ((InterruptActivity) mineshaftPlanDecision).getKind() == MineshaftCombatRole.LITTLEFOOT && mineshaftRunState.isFossilCombatEngaged();
         default -> throw new NoWhenBranchMatchedException();
      };
    }

    private MineshaftStepContext resolveMineshaftStepSecondary(MineshaftController mineshaftController, MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        long tick = mineshaftTriageSnapshot.getEntry().getTick();
        Long leaveStartTick = mineshaftTracker.getLeaveStartTick();
        long val;
        if (leaveStartTick != null) {
            val = leaveStartTick;
        } else {
            mineshaftTracker.setLeaveStartTick(tick);
            val = tick;
        }
        long val2 = val;
        mineshaftController.setTRIAGE(MineshaftRunPhase.LEAVING);
        MineshaftPlanDecision clientInterface = mineshaftController.getClientInterface();
        boolean flag = mineshaftTracker.getExitReason() == MineshaftEmergencyReason.NO_ROPE;
        if (clientInterface == null || this.canHandleEntry(clientInterface) && !flag) {
            Long emergencyLeaveStartTick = mineshaftTracker.getEmergencyLeaveStartTick();
            long val3 = flag ? 0L : 5L;
            if (emergencyLeaveStartTick == null ? tick - val2 >= val3 : tick - emergencyLeaveStartTick >= 60L) {
                mineshaftTracker.setEmergencyLeaveStartTick(tick);
                return MineshaftStepContext.WarpSpec.INSTANCE;
            } else if (clientInterface == null) {
                return MineshaftStepContext.IdleSpec.INSTANCE;
            } else {
                return mineshaftTriageSnapshot.getRunning() != null && mineshaftTriageSnapshot.getRunning() != MineshaftStepOutcome.RUNNING ? MineshaftStepContext.IdleSpec.INSTANCE : MineshaftStepContext.ContinueSpec.INSTANCE;
            }
        } else {
            mineshaftController.setClientInterface(null);
            mineshaftController.setClientClass(null);
            return new MineshaftStepContext.Stop(clientInterface);
        }
    }

    private MineshaftStepContext resolveMineshaftStepAlt(MineshaftController mineshaftController, MineshaftPlanDecision mineshaftPlanDecision) {
        int idx = 0;
        MineshaftRunPlan mineshaftPlan = mineshaftController.getMineshaftPlan();
        if (mineshaftPlan == null) {
            mineshaftPlan = new MineshaftRunPlan("Leave", CollectionsKt.listOf(MineshaftStepAction.Leave.INSTANCE), "left before triage finished");
        }
        MineshaftRunPlan mineshaftRunPlan = mineshaftPlan;
        List steps = mineshaftRunPlan.getSteps();
        int index = 0;
        Iterator it = steps.iterator();
        idx = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            MineshaftStepAction mineshaftStepAction = (MineshaftStepAction) obj;
            if (mineshaftStepAction instanceof MineshaftStepAction.Leave) {
                idx = index;
                break;
            }
            index++;
        }
        int index2 = idx;
        int index3 = index2 >= 0 ? index2 : mineshaftRunPlan.getSteps().size();
        mineshaftController.setMineshaftPlan(index2 >= 0 ? mineshaftRunPlan : MineshaftRunPlan.copyWithDefaults(mineshaftRunPlan, null, CollectionsKt.plus(mineshaftRunPlan.getSteps(), MineshaftStepAction.Leave.INSTANCE), null, 5, null));
        StepActivity stepActivity = new StepActivity(index3, MineshaftStepAction.Leave.INSTANCE);
        mineshaftController.setTRIAGE(MineshaftRunPhase.LEAVING);
        mineshaftController.setCount(index3);
        mineshaftController.setClientInterface(stepActivity);
        mineshaftController.setClientClass(null);
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        int leaveAttempts = mineshaftTracker.getLeaveAttempts();
        mineshaftTracker.setLeaveAttempts(leaveAttempts + 1);
        return mineshaftPlanDecision == null ? new MineshaftStepContext.Start(stepActivity) : new MineshaftStepContext.StopThenStart(mineshaftPlanDecision, stepActivity);
    }

    private MineshaftStepContext resolveMineshaftStepAltAlt(MineshaftController mineshaftController, MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        MineshaftPlanDecision clientInterface = mineshaftController.getClientInterface();
        if (this.canHandleEntry(clientInterface)) {
            if (mineshaftTriageSnapshot.getRunning() != null && mineshaftTriageSnapshot.getRunning() != MineshaftStepOutcome.RUNNING) {
                mineshaftTracker.setLeaveFailed(true);
                mineshaftTracker.setLeaveFailedTick(mineshaftTriageSnapshot.getEntry().getTick());
                mineshaftController.setClientInterface(null);
                return MineshaftStepContext.IdleSpec.INSTANCE;
            } else {
                return MineshaftStepContext.ContinueSpec.INSTANCE;
            }
        } else if (!mineshaftTracker.isLeaveFailed()) {
            return this.resolveMineshaftStepAlt(mineshaftController, clientInterface);
        } else if (mineshaftController.getMineshaftRoom().isEmergencyWarp()) {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        } else {
            return mineshaftTriageSnapshot.getEntry().getTick() - mineshaftTracker.getLeaveFailedTick() < 100L ? MineshaftStepContext.IdleSpec.INSTANCE : this.resolveMineshaftStepAlt(mineshaftController, null);
        }
    }

    private MineshaftStepContext resolveMineshaftStepFallback(MineshaftController mineshaftController, MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        ShaftFacts entry = mineshaftTriageSnapshot.getEntry();
        if (mineshaftTriageSnapshot.isAltEnabled() && (entry.hasActiveThreat() || entry.getAgeTicks() >= 200L)) {
            mineshaftController.setMineshaftPlan(MineshaftPlanSummary.INSTANCE.resolveEntry(entry, mineshaftController.getMineshaftRoom()));
            mineshaftController.setPrimaryClientClass(this.resolvePickInputs(entry));
            mineshaftController.setTRIAGE(MineshaftRunPhase.RUNNING);
            return this.resolveMineshaftStepAlt(mineshaftController, 0, null);
        } else {
            return MineshaftStepContext.IdleSpec.INSTANCE;
        }
    }

    private MineshaftStepContext resolveMineshaftStepExtra(MineshaftController mineshaftController, MineshaftTriageSnapshot mineshaftTriageSnapshot) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        ShaftFacts entry = mineshaftTriageSnapshot.getEntry();
        PickInputs pickInputs = this.resolvePickInputs(entry);
        MineshaftPlanDecision clientInterface = mineshaftController.getClientInterface();
        boolean flag = !mineshaftTriageSnapshot.isEnabled() && !(clientInterface instanceof InterruptActivity);
        if (flag && !mineshaftTracker.isPlanLocked() && !mineshaftTracker.isPlanReevaluated() && !Objects.equals(pickInputs, mineshaftController.getPrimaryClientClass())) {
            mineshaftTracker.setPlanReevaluated(true);
            mineshaftController.setPrimaryClientClass(pickInputs);
            MineshaftRunPlan mineshaftPlan = mineshaftController.getMineshaftPlan();
            MineshaftRunPlan mineshaftRunPlan = MineshaftPlanSummary.INSTANCE.resolveEntry(entry, mineshaftController.getMineshaftRoom());
            mineshaftController.setMineshaftPlan(mineshaftRunPlan);
            if (!Objects.equals(mineshaftRunPlan.getSteps(), mineshaftPlan != null ? mineshaftPlan.getSteps() : null)) {
                mineshaftController.setClientClass(null);
                mineshaftTracker.getStepAttemptCounts().clear();
                return this.resolveMineshaftStepAlt(mineshaftController, 0, clientInterface);
            }
        }
        MineshaftPlanDecision clientInterface2 = mineshaftController.getClientInterface();
        if (clientInterface2 == null) {
            return this.resolveMineshaftStepAlt(mineshaftController, mineshaftController.getCount(), null);
        } else {
            MineshaftPlanDecision mineshaftPlanDecision = clientInterface2;
            MineshaftStepOutcome running = mineshaftTriageSnapshot.getRunning();
            if (running == null) {
                running = MineshaftStepOutcome.RUNNING;
            }
            MineshaftStepOutcome mineshaftStepOutcome = running;
            switch ((Object) (mineshaftPlanDecision)) {
               case zip.nebula.client.feature.mining.core.InterruptActivity _ -> {
      if (mineshaftStepOutcome == MineshaftStepOutcome.RUNNING) {
                        mineshaftController.setPrimaryCount(mineshaftController.getPrimaryCount() + 1);
                        if (mineshaftController.getPrimaryCount() < this.resolveCount(((InterruptActivity) mineshaftPlanDecision).getKind())) {
                            return MineshaftStepContext.ContinueSpec.INSTANCE;
                        }
                        this.recordEntry(mineshaftTracker, ((InterruptActivity) mineshaftPlanDecision).getKind(), MineshaftStepOutcome.DONE);
                        if (((InterruptActivity) mineshaftPlanDecision).getKind() == MineshaftCombatRole.DEFEND) {
                            mineshaftTracker.setDefendCooldownUntilTick(entry.getTick() + 100L);
                            mineshaftTracker.setDefendDamageBaseline(entry.getMobHits());
                        }
                        return this.resolveMineshaftStep(mineshaftController, ((InterruptActivity) mineshaftPlanDecision).getKind(), mineshaftPlanDecision);
                    }
      this.recordEntry(mineshaftTracker, ((InterruptActivity) mineshaftPlanDecision).getKind(), mineshaftStepOutcome);
      return this.resolveMineshaftStep(mineshaftController, ((InterruptActivity) mineshaftPlanDecision).getKind(), null);
               }
               case zip.nebula.client.feature.mining.core.StepActivity _ -> {
      if (mineshaftStepOutcome != MineshaftStepOutcome.RUNNING) {
                        return this.resolveMineshaftStepEntry(mineshaftController, (StepActivity) mineshaftPlanDecision);
                    } else {
                        MineshaftCombatRole mineshaftCombatRole = this.resolveDefend(mineshaftController, mineshaftTriageSnapshot, (StepActivity) mineshaftPlanDecision);
                        if (mineshaftCombatRole == null) {
                            return MineshaftStepContext.ContinueSpec.INSTANCE;
                        }
                        MineshaftCombatRole mineshaftCombatRole2 = mineshaftCombatRole;
                        InterruptActivity interruptActivity = new InterruptActivity(mineshaftCombatRole2);
                        Map phaseRetryCounts = mineshaftTracker.getPhaseRetryCounts();
                        Integer intVal = (Integer) mineshaftTracker.getPhaseRetryCounts().get(mineshaftCombatRole2);
                        Integer intVal2 = (intVal != null ? intVal : 0) + 1;
                        phaseRetryCounts.put(mineshaftCombatRole2, intVal2);
                        mineshaftController.setClientClass((StepActivity) mineshaftPlanDecision);
                        mineshaftController.setClientInterface(interruptActivity);
                        mineshaftController.setPrimaryCount(0);
                        return new MineshaftStepContext.StopThenStart(mineshaftPlanDecision, interruptActivity);
                    }
               }
               case null, default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
        }
    }

    private MineshaftStepContext resolveMineshaftStep(MineshaftController mineshaftController, MineshaftCombatRole mineshaftCombatRole, MineshaftPlanDecision mineshaftPlanDecision) {
        MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
        StepActivity clientClass = mineshaftController.getClientClass();
        mineshaftController.setClientClass(null);
        if (clientClass == null) {
            return this.resolveMineshaftStepAlt(mineshaftController, mineshaftController.getCount(), mineshaftPlanDecision);
        } else {
            if (mineshaftCombatRole != MineshaftCombatRole.DEFEND) {
                Integer intVal = (Integer) mineshaftTracker.getStepAttemptCounts().get(clientClass.getIndex());
                int idx = (intVal != null ? intVal : 0) + 1;
                mineshaftTracker.getStepAttemptCounts().put(clientClass.getIndex(), idx);
                if (idx > 6) {
                    return this.resolveMineshaftStepEntry(mineshaftController, clientClass);
                }
            }
            mineshaftController.setClientInterface(clientClass);
            return mineshaftPlanDecision == null ? new MineshaftStepContext.Start(clientClass) : new MineshaftStepContext.StopThenStart(mineshaftPlanDecision, clientClass);
        }
    }

    private int resolveCount(MineshaftCombatRole mineshaftCombatRole) {
        return mineshaftCombatRole == MineshaftCombatRole.DEFEND ? 400 : Integer.MAX_VALUE;
    }

    public final boolean canHandleEntryAlt(MineshaftRunState mineshaftRunState, ShaftFacts shaftFacts) {
        boolean flag = shaftFacts.getTick() < mineshaftRunState.getDefendCooldownUntilTick() && shaftFacts.getMobHits() <= mineshaftRunState.getDefendDamageBaseline();
        return !flag && MineshaftMobThreatEvaluator.INSTANCE.hasAnyDefendableThreat(shaftFacts, mineshaftRunState);
    }

    private MineshaftStepContext resolveMineshaftStepEntry(MineshaftController mineshaftController, StepActivity stepActivity) {
        if (!(stepActivity.getStep() instanceof MineshaftStepAction.Prepare) && !(stepActivity.getStep() instanceof MineshaftStepAction.Keys)) {
            mineshaftController.getMineshaftTracker().setPlanLocked(true);
        }
        return this.resolveMineshaftStepAlt(mineshaftController, stepActivity.getIndex() + 1, null);
    }

    private MineshaftStepContext resolveMineshaftStepAlt(MineshaftController mineshaftController, int idx, MineshaftPlanDecision mineshaftPlanDecision) {
        MineshaftRunPlan mineshaftPlan = mineshaftController.getMineshaftPlan();
        List list = mineshaftPlan != null ? mineshaftPlan.getSteps() : null;
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        List list2 = list;
        MineshaftStepAction orNull = (MineshaftStepAction) CollectionsKt.getOrNull(list2, idx);
        if (orNull == null) {
            return this.resolveMineshaftStepAlt(mineshaftController, mineshaftPlanDecision);
        } else {
            MineshaftStepAction mineshaftStepAction = orNull;
            mineshaftController.setCount(idx);
            StepActivity stepActivity = new StepActivity(idx, mineshaftStepAction);
            switch ((Object) (mineshaftStepAction)) {
               case zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction.Leave _ -> {
      return this.resolveMineshaftStepAlt(mineshaftController, mineshaftPlanDecision);
               }
               case zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction.Stop _ -> {
      mineshaftController.setTRIAGE(MineshaftRunPhase.STOPPED);
      mineshaftController.setClientInterface(null);
               }
               case null, default -> {
      mineshaftController.setClientInterface(stepActivity);
               }
            }
            return mineshaftPlanDecision == null ? new MineshaftStepContext.Start(stepActivity) : new MineshaftStepContext.StopThenStart(mineshaftPlanDecision, stepActivity);
        }
    }

    private MineshaftCombatRole resolveDefend(MineshaftController mineshaftController, MineshaftTriageSnapshot mineshaftTriageSnapshot, StepActivity stepActivity) {
        boolean flag = false;
        if (mineshaftTriageSnapshot.isEnabled()) {
            return null;
        } else {
            MineshaftRunState mineshaftTracker = mineshaftController.getMineshaftTracker();
            Set set = this.canHandleEntryAlt(mineshaftTracker, mineshaftTriageSnapshot.getEntry()) ? SetsKt.plus(mineshaftTriageSnapshot.getEntries(), MineshaftCombatRole.DEFEND) : mineshaftTriageSnapshot.getEntries();
            Iterable entries = MineshaftCombatRole.getEntries();
            Iterator it = entries.iterator();
            Object obj;
            while (true) {
                if (!it.hasNext()) {
                    obj = null;
                    break;
                }
                Object item;
                label70: {
                    item = it.next();
                    MineshaftCombatRole mineshaftCombatRole = (MineshaftCombatRole) item;
                    label54: if (set.contains(mineshaftCombatRole) && !mineshaftTracker.getCompletedPhases().contains(mineshaftCombatRole)) {
                        if (mineshaftCombatRole != MineshaftCombatRole.DEFEND) {
                            obj = (Integer) mineshaftTracker.getPhaseRetryCounts().get(mineshaftCombatRole);
                            if (((Number)((obj != null ? obj : 0))).intValue() >= 6) {
                                break label54;
                            }
                        }
                        if (mineshaftCombatRole != MineshaftCombatRole.DEFEND || !INSTANCE.canHandleEntry(stepActivity, mineshaftTracker)) {
                            flag = true;
                            break label70;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    obj = item;
                    break;
                }
            }
            return (MineshaftCombatRole) obj;
        }
    }

    private void recordEntry(MineshaftRunState mineshaftRunState, MineshaftCombatRole mineshaftCombatRole, MineshaftStepOutcome mineshaftStepOutcome) {
        if (mineshaftStepOutcome == MineshaftStepOutcome.FAILED) {
            mineshaftRunState.getCompletedPhases().add(mineshaftCombatRole);
        }
    }

    private PickInputs resolvePickInputs(ShaftFacts shaftFacts) {
        Iterable tabCorpses = shaftFacts.getTabCorpses();
        MineshaftCode code = shaftFacts.getCode();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(tabCorpses, 10));
        for (Object item : tabCorpses) {
            TabCorpse tabCorpse = (TabCorpse) item;
            list.add(tabCorpse.getType());
        }
        List list2 = CollectionsKt.sorted((List) list);
        return new PickInputs(code, list2);
    }

    public static final class Entry {

        public static final int[] stateIndices;

        public static final int[] secondaryStateIndices;

        static {
            int[] idxs = new int[MineshaftTriageDecision.values().length];
            try {
                idxs[MineshaftTriageDecision.EMERGENCY.ordinal()] = 1;
            } catch (NoSuchFieldError ex) {
            }
            try {
                idxs[MineshaftTriageDecision.LEAVE.ordinal()] = 2;
            } catch (NoSuchFieldError ex2) {
            }
            try {
                idxs[MineshaftTriageDecision.STAY.ordinal()] = 3;
            } catch (NoSuchFieldError ex3) {
            }
            stateIndices = idxs;
            idxs = new int[MineshaftRunPhase.values().length];
            try {
                idxs[MineshaftRunPhase.TRIAGE.ordinal()] = 1;
            } catch (NoSuchFieldError ex4) {
            }
            try {
                idxs[MineshaftRunPhase.RUNNING.ordinal()] = 2;
            } catch (NoSuchFieldError ex5) {
            }
            secondaryStateIndices = idxs;
        }
    }
}
