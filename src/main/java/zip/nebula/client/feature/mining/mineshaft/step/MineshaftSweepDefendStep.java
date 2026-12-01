package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.miningqol.core.CorpseEntry;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatGuard;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatRole;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseFilter;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftStopWalker;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTargetPlanner;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTourStop;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftObjectiveKind;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanScheduler;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftSweepDefendStep extends AbstractMineshaftStep {


    public final Set entries;

    public final Integer count;

    public final boolean enabled;

    public final MineshaftTargetPlanner mineshaftTargetPlanner;

    public final MineshaftLootStep mineshaftLootStep;

    public final MineshaftKillStep mineshaftKillStep;

    public final MineshaftDefendStep mineshaftDefendStep;

    public final MineshaftStopWalker mineshaftStopWalker;

    public AbstractMineshaftStep entry;

    public boolean secondaryEnabled;

    public int secondaryCount;

    public final HashSet trackedSet;


    public MineshaftSweepDefendStep(MineshaftRunState mineshaftRunState, Set entries2, Integer count2, boolean enabled2) {
        super(mineshaftRunState);
        this.entries = entries2;
        this.count = count2;
        this.enabled = enabled2;
        this.mineshaftTargetPlanner = MineshaftTargetPlanner.COMPANION.resolveMineshaftTarget(mineshaftRunState);
        this.mineshaftLootStep = new MineshaftLootStep(mineshaftRunState, this.entries, this.enabled, ((kotlin.jvm.functions.Function0) () -> MineshaftSweepDefendStep.resolveMineshaftTargetAlt(this)));
        this.mineshaftKillStep = new MineshaftKillStep(mineshaftRunState, this.count, ((kotlin.jvm.functions.Function1) list -> MineshaftSweepDefendStep.resolveMineshaftTarget(this, (java.util.List) list)));
        this.mineshaftDefendStep = new MineshaftDefendStep(mineshaftRunState, "Sweep Defend");
        this.mineshaftStopWalker = new MineshaftStopWalker(this, "Sweep");
        this.trackedSet = new HashSet();
    }

    public final String getDefend() {
        String str;
        if (this.entry == this.mineshaftDefendStep) {
            str = "Defend " + this.mineshaftDefendStep.getSecondaryText();
        } else if (this.entry == this.mineshaftKillStep && this.mineshaftKillStep.isSecondaryCount()) {
            label23: {
                MineshaftTourStop entry2 = this.mineshaftTargetPlanner.getEntry();
                if (entry2 != null) {
                    MineshaftTourStop mineshaftTourStop = entry2;
                    MineshaftTargetPlanner mineshaftTargetPlanner2 = this.mineshaftTargetPlanner;
                    str = mineshaftTargetPlanner2.resolveFossils(mineshaftTourStop);
                    if (str != null) {
                        break label23;
                    }
                }
                str = "";
            }
            str = "Kill " + str;
        } else {
            str = "";
        }
        return str;
    }

    @Override
    public Boolean canClickHitResult(HitResult hitResult) {
        if (this.entry != null) {
            Boolean boolVal = this.entry.canClickHitResult(hitResult);
            if (boolVal != null) {
                return boolVal;
            }
        }
        return this.mineshaftStopWalker.resolveNoDrill(hitResult);
    }

    @Override
    public void onChatMessage(String str) {
        if (this.entry != null) {
            this.entry.onChatMessage(str);
        }
    }

    @Override
    public void clearPendingWait() {
        super.clearPendingWait();
        if (this.entry != null) {
            this.entry.clearPendingWait();
        }
    }

    @Override
    public void resetTask() {
        this.entry = null;
        this.getMineshaftContext().setSweepDefendEligible(this.getMineshaftContext().getSweepDefendBlockReason() == null);
    }

    @Override
    public void stopTask() {
        if (this.entry != null) {
            this.entry.stopTask();
        }
        this.entry = null;
        this.mineshaftStopWalker.updateNoLeaps();
        this.secondaryEnabled = false;
        this.getMineshaftContext().setSweepDefendEligible(false);
        this.getMineshaftContext().setSweepDefendActive(false);
    }

    @Override
    public MineshaftStepOutcome tickTask() {
        MineshaftStepOutcome mineshaftStepOutcome = this.resolveRunning(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt());
        this.getMineshaftContext().setSweepDefendActive(mineshaftStepOutcome == MineshaftStepOutcome.RUNNING && this.getMineshaftContext().isSweepDefendEligible() && this.entry == this.mineshaftKillStep && this.mineshaftKillStep.isSecondaryCount());
        return mineshaftStepOutcome;
    }

    private MineshaftStepOutcome resolveRunning(ShaftFacts shaftFacts) {
        Object obj = null;
        if (this.getMineshaftContext().getSweepDefendBlockReason() == null) {
            String str = MineshaftCombatGuard.INSTANCE.resolveText(shaftFacts, this.getMineshaftContext(), EnterMineshaftsFeature.INSTANCE.getCount(), this.count);
            if (str != null) {
                String text = str;
                this.updateEntry(text);
            }
        }
        if (this.getMineshaftContext().getSweepDefendBlockReason() == null) {
            MineshaftStepOutcome mineshaftStepOutcome = this.resolveEntry(shaftFacts);
            if (mineshaftStepOutcome != null) {
                MineshaftStepOutcome mineshaftStepOutcome2 = mineshaftStepOutcome;
                return mineshaftStepOutcome2;
            }
        } else if (this.resolveSweep(shaftFacts) != null) {
            MineshaftStepOutcome mineshaftStepOutcome3 = this.resolveMineshaftTarget(shaftFacts);
            if (mineshaftStepOutcome3 != null) {
                MineshaftStepOutcome mineshaftStepOutcome4 = mineshaftStepOutcome3;
                return mineshaftStepOutcome4;
            }
        }
        this.updateMineshaftStop(this.mineshaftLootStep);
        MineshaftStepOutcome mineshaftStepOutcome5 = this.mineshaftLootStep.tickTask();
        MineshaftStepOutcome mineshaftStepOutcome6;
        switch(MineshaftSweepDefendStep.Entry.stateIndices[mineshaftStepOutcome5.ordinal()]) {
            case 1:
                mineshaftStepOutcome6 = MineshaftStepOutcome.RUNNING;
                break;
            case 2:
                if (this.getMineshaftContext().getSweepDefendBlockReason() == null && this.resolveSweep(shaftFacts) != null) {
                    return MineshaftStepOutcome.RUNNING;
                }
                String text2;
                label52: {
                    obj = this;
                    text2 = this.getMineshaftContext().getSweepDefendBlockReason();
                    if (text2 != null) {
                        String text3 = text2;
                        text2 = ", the kills ended: " + text3;
                        obj = this;
                        if (text2 != null) {
                            break label52;
                        }
                    }
                    text2 = "";
                }
                ((AbstractMineshaftStep)(obj)).setStatusReason("corpses done" + text2);
                mineshaftStepOutcome6 = MineshaftStepOutcome.DONE;
                break;
            default:
                this.setStatusReason(this.mineshaftLootStep.getStatusReason());
                mineshaftStepOutcome6 = mineshaftStepOutcome5;
        }
        return mineshaftStepOutcome6;
    }

    private MineshaftStepOutcome resolveEntry(ShaftFacts shaftFacts) {
        String str = null;
        String text = null;
        String text2 = null;
        boolean flag = this.entry == this.mineshaftKillStep && this.mineshaftKillStep.isSecondaryCount();
        MineshaftMobFact mineshaftMobFact;
        if (flag && this.getMineshaftContext().getActiveKillTargetEntityId() == null) {
            Iterable mobs = shaftFacts.getMobs();
            Iterator it = mobs.iterator();
            mineshaftMobFact = null;
            while (it.hasNext()) {
                Object obj = it.next();
                MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) obj;
                int id = mineshaftMobFact2.getId();
                Integer secondaryCount2 = this.mineshaftKillStep.getSecondaryCount();
                if ((secondaryCount2 == null || id != secondaryCount2) && MineshaftMobThreatEvaluator.INSTANCE.hasRecentHitOrRecordedAggro(mineshaftMobFact2, this.getMineshaftContext(), shaftFacts.getTick()) && MineshaftMobThreatEvaluator.INSTANCE.shouldDefendAgainstMob(mineshaftMobFact2, this.getMineshaftContext(), shaftFacts.getTick())) {
                    mineshaftMobFact = (MineshaftMobFact) obj;
                    break;
                }
            }
        } else {
            mineshaftMobFact = null;
        }
        MineshaftMobFact mineshaftMobFact3 = mineshaftMobFact;
        if (this.secondaryEnabled || (!flag || mineshaftMobFact3 != null) && !this.getMineshaftContext().getCompletedPhases().contains(MineshaftCombatRole.DEFEND) && MineshaftPlanScheduler.INSTANCE.canHandleEntryAlt(this.getMineshaftContext(), shaftFacts)) {
            if (!this.secondaryEnabled) {
                this.secondaryEnabled = true;
                this.secondaryCount = 0;
                MineshaftRunState mineshaftContext = this.getMineshaftContext();
                int sweepDefendCount = mineshaftContext.getSweepDefendCount();
                mineshaftContext.setSweepDefendCount(sweepDefendCount + 1);
                mineshaftMobFact = mineshaftMobFact3;
                if (mineshaftMobFact3 == null) {
                    Iterable mobs2 = shaftFacts.getMobs();
                    Collection list = new ArrayList();
                    for (Object item : mobs2) {
                        MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact) item;
                        if (MineshaftMobThreatEvaluator.INSTANCE.shouldDefendAgainstMob(mineshaftMobFact4, this.getMineshaftContext(), shaftFacts.getTick())) {
                            list.add(item);
                        }
                    }
                    Iterable iterable = (List) list;
                    Iterator it2 = iterable.iterator();
                    if (!it2.hasNext()) {
                        mineshaftMobFact = null;
                    } else {
                        Object item2 = it2.next();
                        if (!it2.hasNext()) {
                            mineshaftMobFact = (MineshaftMobFact) item2;
                        } else {
                            MineshaftMobFact mineshaftMobFact5 = (MineshaftMobFact) item2;
                            double reach = mineshaftMobFact5.getReach();
                            do {
                                Object item3 = it2.next();
                                MineshaftMobFact mineshaftMobFact6 = (MineshaftMobFact) item3;
                                double reach2 = mineshaftMobFact6.getReach();
                                if (Double.compare(reach, reach2) > 0) {
                                    item2 = item3;
                                    reach = reach2;
                                }
                            } while (it2.hasNext());
                            mineshaftMobFact = (MineshaftMobFact) item2;
                        }
                    }
                }
                MineshaftMobFact mineshaftMobFact7 = mineshaftMobFact;
                String text3;
                if (flag) {
                    label153: {
                        MineshaftTourStop entry2 = this.mineshaftTargetPlanner.getEntry();
                        if (entry2 != null) {
                            MineshaftTourStop mineshaftTourStop = entry2;
                            MineshaftTargetPlanner mineshaftTargetPlanner2 = this.mineshaftTargetPlanner;
                            str = mineshaftTargetPlanner2.resolveFossils(mineshaftTourStop);
                            if (str != null) {
                                break label153;
                            }
                        }
                        str = "its target";
                    }
                    text3 = "Kill's walk to " + str + " waits";
                } else {
                    text3 = "the walk stops";
                }
                String text4;
                label148: {
                    text = text3;
                    text2 = "Mineshaft";
                    if (mineshaftMobFact7 != null) {
                        String text5 = "Mineshaft";
                        text4 = mineshaftMobFact7.getText() + " at " + NebulaRuntime.computeDistance(mineshaftMobFact7.getReach(), 1);
                        text2 = text5;
                        if (text4 != null) {
                            break label148;
                        }
                    }
                    text4 = "";
                }
                int sweepDefendCount2 = this.getMineshaftContext().getSweepDefendCount();
                String text6 = text4;
                NebulaChatLogger.logText(text2, "Sweep: Defend " + text6 + ", " + text + " (switch " + sweepDefendCount2 + ")");
            }
            this.updateMineshaftStop(this.mineshaftDefendStep);
            MineshaftStepOutcome mineshaftStepOutcome = this.mineshaftDefendStep.tickTask();
            if (mineshaftStepOutcome == MineshaftStepOutcome.RUNNING) {
                this.secondaryCount++;
                if (this.secondaryCount < 400) {
                    return MineshaftStepOutcome.RUNNING;
                }
            }
            if (mineshaftStepOutcome == MineshaftStepOutcome.RUNNING) {
                this.getMineshaftContext().setDefendCooldownUntilTick(shaftFacts.getTick() + 100L);
                this.getMineshaftContext().setDefendDamageBaseline(shaftFacts.getMobHits());
                NebulaChatLogger.logText("Mineshaft", "Sweep: Defend capped after 20 s");
            }
            if (mineshaftStepOutcome == MineshaftStepOutcome.FAILED) {
                this.getMineshaftContext().getCompletedPhases().add(MineshaftCombatRole.DEFEND);
                NebulaChatLogger.logText("Mineshaft", "Sweep: Defend given up, " + this.mineshaftDefendStep.getStatusReason());
            }
            this.secondaryEnabled = false;
            this.mineshaftDefendStep.stopTask();
            this.entry = null;
        }
        MineshaftTourStop mineshaftTourStop2 = this.resolveSweep(shaftFacts);
        if (mineshaftTourStop2 == null) {
            return null;
        } else {
            MineshaftTourStop mineshaftTourStop3 = mineshaftTourStop2;
            MineshaftStepOutcome mineshaftStepOutcome2 = this.resolveMineshaftTarget(shaftFacts);
            if (mineshaftStepOutcome2 != null) {
                return mineshaftStepOutcome2;
            } else if (mineshaftTourStop3.getKind() != MineshaftObjectiveKind.MOBS) {
                return null;
            } else if (!this.mineshaftTargetPlanner.isEnabled()) {
                this.updateTrackedSet(mineshaftTourStop3, "no walk reaches it");
                return null;
            } else {
                this.updateMineshaftStop(this.mineshaftKillStep);
                mineshaftStepOutcome2 = this.mineshaftKillStep.tickTask();
                if (mineshaftStepOutcome2 != MineshaftStepOutcome.RUNNING) {
                    MineshaftSweepDefendStep mineshaftSweepDefendStep = this;
                    CharSequence statusReason = this.mineshaftKillStep.getStatusReason();
                    Object item4;
                    if (statusReason.length() == 0) {
                        item4 = mineshaftStepOutcome2.name().toLowerCase(Locale.ROOT);
                        mineshaftSweepDefendStep = this;
                    } else {
                        item4 = statusReason;
                    }
                    mineshaftSweepDefendStep.updateEntry((String) item4);
                    return null;
                } else if (this.mineshaftKillStep.isSecondaryCount()) {
                    return MineshaftStepOutcome.RUNNING;
                } else {
                    this.updateTrackedSet(mineshaftTourStop3, "Kill takes nothing from here");
                    return null;
                }
            }
        }
    }

    private MineshaftTourStop resolveSweep(ShaftFacts shaftFacts) {
        return this.mineshaftTargetPlanner.resolveSecondaryEntries(this.resolveEntries(shaftFacts), "Sweep");
    }

    private MineshaftStepOutcome resolveMineshaftTarget(ShaftFacts shaftFacts) {
        if (!this.mineshaftTargetPlanner.isEnabled() && !this.mineshaftStopWalker.isAltPosition()) {
            if (this.entry != null) {
                this.entry.stopTask();
            }
            this.entry = null;
            MineshaftStopWalker mineshaftStopWalker2 = this.mineshaftStopWalker;
            Iterable iterable = this.resolveEntries(shaftFacts);
            MineshaftStopWalker mineshaftStopWalker3 = mineshaftStopWalker2;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                MineshaftTourStop mineshaftTourStop = (MineshaftTourStop) item;
                list.add(mineshaftTourStop.getSpot());
            }
            return switch(MineshaftSweepDefendStep.Entry.secondaryStateIndices[mineshaftStopWalker3.resolveEntry((List) list).ordinal()]) {
                case 1 ->
                    MineshaftStepOutcome.RUNNING;
                case 2 ->
                    {
                        this.mineshaftTargetPlanner.updateEntry();
                        yield MineshaftStepOutcome.RUNNING;
                    }
                case 3 ->
                    null;
                default ->
                    throw new NoWhenBranchMatchedException();
            };
        } else {
            return null;
        }
    }

    private void updateTrackedSet(MineshaftTourStop mineshaftTourStop, String str) {
        Collection trackedSet2 = this.trackedSet;
        Iterable mobs = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getMobs();
        Collection list = new ArrayList();
        for (Object item : mobs) {
            MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
            if (this.mineshaftTargetPlanner.shouldMobs(mineshaftMobFact, mineshaftTourStop)) {
                list.add(item);
            }
        }
        mobs = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(mobs, 10));
        for (Object item2 : mobs) {
            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) item2;
            list.add(mineshaftMobFact2.getId());
        }
        mobs = (List) list;
        CollectionsKt.addAll(trackedSet2, mobs);
        MineshaftTourStop entry2 = this.mineshaftTargetPlanner.getEntry();
        if (Objects.equals(entry2 != null ? entry2.getId() : null, mineshaftTourStop.getId())) {
            this.mineshaftTargetPlanner.setEntry(null);
        }
        NebulaChatLogger.logText("Mineshaft", "Sweep: " + str + ", leaving " + this.mineshaftTargetPlanner.resolveFossils(mineshaftTourStop) + " to the Kill step");
    }

    private List resolveEntries(ShaftFacts shaftFacts) {
        Iterable iterable = MineshaftCorpseFilter.resolveItems(this.entries, this.getMineshaftContext(), shaftFacts);
        MineshaftTargetPlanner mineshaftTargetPlanner2 = this.mineshaftTargetPlanner;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            CorpseEntry corpseEntry = (CorpseEntry) item;
            list.add(mineshaftTargetPlanner2.resolveCorpse(corpseEntry));
        }
        List list2 = CollectionsKt.plus((List) list, this.enabled ? this.mineshaftTargetPlanner.getItems() : CollectionsKt.emptyList());
        if (this.getMineshaftContext().getSweepDefendBlockReason() != null) {
            return list2;
        } else {
            Iterable mobs = shaftFacts.getMobs();
            list = new ArrayList();
            for (Object item2 : mobs) {
                MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item2;
                if (MineshaftCombatGuard.INSTANCE.canHandleEntry(mineshaftMobFact, shaftFacts, this.getMineshaftContext()) && MineshaftMobThreatEvaluator.INSTANCE.isEligibleToEngage(mineshaftMobFact, this.getMineshaftContext(), shaftFacts.getTick()) && !MineshaftCombatGuard.INSTANCE.canHandleEntrySecondary(mineshaftMobFact, shaftFacts, this.getMineshaftContext()) && !this.trackedSet.contains(mineshaftMobFact.getId())) {
                    list.add(item2);
                }
            }
            List list3 = (List) list;
            return CollectionsKt.plus(list2, this.mineshaftTargetPlanner.collectItems(list3));
        }
    }

    private void updateEntry(String str) {
        this.getMineshaftContext().setSweepDefendBlockReason(str);
        if (this.entry == this.mineshaftKillStep || this.entry == this.mineshaftDefendStep) {
            if (this.entry != null) {
                this.entry.stopTask();
            }
            this.entry = null;
        }
        this.secondaryEnabled = false;
        this.getMineshaftContext().setSweepDefendEligible(false);
        MineshaftTourStop entry2 = this.mineshaftTargetPlanner.getEntry();
        if ((entry2 != null ? entry2.getKind() : null) == MineshaftObjectiveKind.MOBS) {
            this.mineshaftTargetPlanner.setEntry(null);
        }
        NebulaChatLogger.logText("Mineshaft", "Sweep: the kills end, " + str + ", looting the rest");
    }

    private void updateMineshaftStop(AbstractMineshaftStep abstractMineshaftStep) {
        if (this.mineshaftStopWalker.isAltEntry()) {
            this.mineshaftStopWalker.updateNoLeaps();
        }
        if (this.entry != abstractMineshaftStep) {
            if (this.entry != null) {
                this.entry.stopTask();
            }
            abstractMineshaftStep.resetTask();
            this.entry = abstractMineshaftStep;
        }
    }

    public static final MineshaftTourStop resolveMineshaftTargetAlt(MineshaftSweepDefendStep mineshaftSweepDefendStep) {
        return mineshaftSweepDefendStep.mineshaftTargetPlanner.getEntry();
    }

    public static final MineshaftMobFact resolveMineshaftTarget(MineshaftSweepDefendStep mineshaftSweepDefendStep, List list) {
        Object entry2 = mineshaftSweepDefendStep.mineshaftTargetPlanner.getEntry();
        if (entry2 != null) {
            MineshaftTourStop mineshaftTourStop = ((MineshaftTourStop) entry2);
            entry2 = mineshaftTourStop.getKind() == MineshaftObjectiveKind.MOBS ? mineshaftTourStop : null;
            if (entry2 != null) {
                MineshaftTourStop mineshaftTourStop2 = ((MineshaftTourStop) entry2);
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
                    if (mineshaftSweepDefendStep.mineshaftTargetPlanner.shouldMobs(mineshaftMobFact, mineshaftTourStop2)) {
                        list2.add(item);
                    }
                }
                iterable = (List) list2;
                Iterator it = iterable.iterator();
                if (!it.hasNext()) {
                    entry2 = null;
                } else {
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        entry2 = obj;
                    } else {
                        MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) obj;
                        double distance = mineshaftMobFact2.getSpot().distanceTo(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getPlayer());
                        do {
                            Object item2 = it.next();
                            MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact) item2;
                            double distance2 = mineshaftMobFact3.getSpot().distanceTo(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getPlayer());
                            if (Double.compare(distance, distance2) > 0) {
                                obj = item2;
                                distance = distance2;
                            }
                        } while (it.hasNext());
                        entry2 = obj;
                    }
                }
                return (MineshaftMobFact)(entry2);
            }
        }
        return null;
    }

    public static final class Entry {

        public static final int[] stateIndices;

        public static final int[] secondaryStateIndices;

        static {
            int[] idxs = new int[MineshaftStepOutcome.values().length];
            try {
                idxs[MineshaftStepOutcome.RUNNING.ordinal()] = 1;
            } catch (NoSuchFieldError ex) {
            }
            try {
                idxs[MineshaftStepOutcome.DONE.ordinal()] = 2;
            } catch (NoSuchFieldError ex2) {
            }
            stateIndices = idxs;
            idxs = new int[MineshaftStopWalker.Outcome.values().length];
            try {
                idxs[MineshaftStopWalker.Outcome.WORKING.ordinal()] = 1;
            } catch (NoSuchFieldError ex3) {
            }
            try {
                idxs[MineshaftStopWalker.Outcome.OUT.ordinal()] = 2;
            } catch (NoSuchFieldError ex4) {
            }
            try {
                idxs[MineshaftStopWalker.Outcome.FAILED.ordinal()] = 3;
            } catch (NoSuchFieldError ex5) {
            }
            secondaryStateIndices = idxs;
        }
    }

}
