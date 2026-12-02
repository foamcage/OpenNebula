package zip.nebula.client.feature.rift.bacte;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.rift.bacte.model.BactePlanEvaluator;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class BacteMovementPlanner {

    public static final BacteMovementPlanner INSTANCE;

    public static final List items;

    public static final ArrayDeque pendingQueue;

    public static BacteMovementPlanner.PrimaryStateData stateValue;

    public static BacteMovementPlanner.AlternateStateData nestedState;

    public static WalkPathExecutor.Controls primaryStateValue;

    public static String lastLoggedPlanKey;

    public static final BacteMovementPlanner.Residual secondaryStateValue;

    static {
        INSTANCE = new BacteMovementPlanner();
        items = CollectionsKt.listOf(new Float[] { 7.0F, -7.0F });
        pendingQueue = new ArrayDeque();
        primaryStateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        secondaryStateValue = new BacteMovementPlanner.Residual();
    }

    public static final boolean isTimestamp(long tick, BacteMovementPlanner.AlternateStateData plan) {
        return plan.getTimestamp() > tick;
    }

    public static final Integer resolveIndex(Function2 block, Object left, Object right) {
        return (Integer) block.invoke(left, right);
    }

    public static final Integer resolveIndexPrimary(Function2 block, Object left, Object right) {
        return (Integer) block.invoke(left, right);
    }

    public static final CharSequence getCharSequence(Entry entry) {
        return entry.getKey() + " " + entry.getValue();
    }

    public final WalkPathExecutor.Controls resolveTarget(BacteMoveCandidate moveCandidate) {
        long startNano = System.nanoTime();
        long tick = BacteTickClock.INSTANCE.getClientTickCount();
        this.recordPredictionResidual(tick);
        this.recheckCertifiedPlan(moveCandidate, tick);
        BacteMovementPlanner.PrimaryStateData activeSearch;
        if (stateValue != null && this.isSearchStillValid(stateValue, moveCandidate)) {
            activeSearch = stateValue;
        } else {
            long deadline = stateValue != null ? stateValue.getPrimaryTimestamp() : tick + 5L;
            activeSearch = this.createSearchState(moveCandidate, tick, deadline);
        }
        long simBudget = (tick - activeSearch.getTimestamp() + 1L) * 384L;
        boolean finished = false;
        while (!finished && System.nanoTime() - startNano < 2000000L && (long) activeSearch.getSecondaryCount() < simBudget) {
            finished = this.stepSearchIteration(activeSearch);
        }
        activeSearch.setSecondaryTimestamp(activeSearch.getSecondaryTimestamp() + (System.nanoTime() - startNano));
        if (finished || tick >= activeSearch.getPrimaryTimestamp()) {
            this.commitSearchPlan(activeSearch);
        }
        double elapsedMs = (double) (System.nanoTime() - startNano) / 1000000.0;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        WalkPathExecutor.Controls rawControls = this.resolveControlsAtTick(tick);
        WalkPathExecutor.Controls finalControls = player.onGround()
            && BacteMoveSimulator.INSTANCE.canControls(rawControls)
            && BacteHazardEvaluator.INSTANCE.willStepOnSlimeBlock(player.position(), player.getDeltaMovement())
            ? WalkPathExecutor.Controls.copyWithDefaults(rawControls, 0, 0, true, false, false, false, 59, null)
            : rawControls;
        secondaryStateValue.processControls(finalControls, primaryStateValue);
        primaryStateValue = finalControls;
        secondaryStateValue.registerDistance(elapsedMs, tick);
        return finalControls;
    }

    public final void resetState() {
        pendingQueue.clear();
        stateValue = null;
        nestedState = null;
    }

    public final void processTarget() {
        this.resetState();
        lastLoggedPlanKey = null;
        secondaryStateValue.resetState();
    }

    private BacteMovementPlanner.AlternateStateData findActivePlanAtTick(long tick) {
        ListIterator it = pendingQueue.listIterator(pendingQueue.size());
        while (it.hasPrevious()) {
            BacteMovementPlanner.AlternateStateData plan = (BacteMovementPlanner.AlternateStateData) it.previous();
            if (plan.getTimestamp() <= tick) {
                return plan;
            }
        }
        return null;
    }

    private void recordPredictionResidual(long tick) {
        BacteMovementPlanner.AlternateStateData activePlan = this.findActivePlanAtTick(tick);
        if (activePlan == null || activePlan.getPrimaryNestedState() == null) {
            return;
        }
        Vec3[] positions = activePlan.getPrimaryNestedState().getPositionArray();
        if (positions == null) {
            return;
        }
        Vec3 expected = (Vec3) ArraysKt.getOrNull(positions, (int) (tick - activePlan.getTimestamp() - 1L));
        if (expected != null) {
            secondaryStateValue.getEntries().add(WorldUtils.horizontalDistance(expected, MinecraftAccessor.getPlayer().position()));
        }
    }

    private void recheckCertifiedPlan(BacteMoveCandidate moveCandidate, long tick) {
        BacteMovementPlanner.AlternateStateData activePlan = this.findActivePlanAtTick(tick);
        if (activePlan == null || activePlan == nestedState || activePlan.getNestedState() != BacteMovementPlanner.Mode.CERTIFIED) {
            return;
        }
        BacteMoveSimulator.SimulationSnapshot snapshot = new BacteMoveSimulator.SimulationSnapshot(
            SlayerFootworkController.COMPANION.getPosition(),
            tick,
            CollectionsKt.emptyList(),
            moveCandidate.getTargetPosition()
        );
        BacteMove remainingMove = activePlan.getStill().resolveBacteMove((int) (tick - activePlan.getTimestamp()));
        BacteMoveSimulator.MoveRollout recheck = BacteMoveSimulator.resolveMoveRollout(
            BacteMoveSimulator.INSTANCE, snapshot, remainingMove, 7, 0.0F, 8, null
        );
        if (recheck.getLabel() == null) {
            return;
        }
        nestedState = activePlan;
        CollectionsKt.removeAll(pendingQueue, plan -> BacteMovementPlanner.isTimestamp(tick, (BacteMovementPlanner.AlternateStateData) plan));
        stateValue = null;
        secondaryStateValue.getEntryMap().merge(
            "recertify",
            1,
            (left, right) -> BacteMovementPlanner.resolveIndex(
                (a, b) -> KotlinReflectBridge.unboxInt(a) + KotlinReflectBridge.unboxInt(b), left, right
            )
        );
        BacteClearance clearance = recheck.getBacteClearance();
        String clearanceDetail = clearance != null ? " " + clearance.getKind() + " at +" + recheck.getPrimaryCounter() + "t" : "";
        NebulaChatLogger.logText(
            "Bacte Planner",
            "Plan " + activePlan.getStill().getLabel() + " failed its recheck (" + recheck.getLabel() + clearanceDetail + "), replanning"
        );
    }

    private boolean isSearchStillValid(BacteMovementPlanner.PrimaryStateData state, BacteMoveCandidate moveCandidate) {
        String invalidReason;
        if (!Objects.equals(state.getClientClass().getLabel(), moveCandidate.getLabel())) {
            invalidReason = "goal";
        } else if (state.getCount() == BacteHazardEvaluator.INSTANCE.getHazardVersion()) {
            return true;
        } else {
            invalidReason = "hazards";
        }
        secondaryStateValue.getEntryMap().merge(
            invalidReason,
            1,
            (left, right) -> BacteMovementPlanner.resolveIndexPrimary(
                (a, b) -> KotlinReflectBridge.unboxInt(a) + KotlinReflectBridge.unboxInt(b), left, right
            )
        );
        return false;
    }

    private BacteMovementPlanner.PrimaryStateData createSearchState(
        BacteMoveCandidate moveCandidate,
        long tick,
        long deadlineTick
    ) {
        ArrayList prefixControls = new ArrayList(3);
        for (int i = 0; i < 3; i++) {
            prefixControls.add(this.resolveControlsAtTick(tick + (long) i));
        }
        BacteMovementPlanner.AlternateStateData futurePlan = this.findActivePlanAtTick(tick + 3L);
        BacteMove continuingMove = futurePlan != null
            ? futurePlan.getStill().resolveBacteMove((int) (tick + 3L - futurePlan.getTimestamp()))
            : null;
        BacteMoveSimulator.SimulationSnapshot snapshot = new BacteMoveSimulator.SimulationSnapshot(
            SlayerFootworkController.COMPANION.getPosition(),
            tick,
            prefixControls,
            moveCandidate.getTargetPosition()
        );
        BacteMovementPlanner.PrimaryStateData searchState = new BacteMovementPlanner.PrimaryStateData(
            snapshot,
            moveCandidate,
            BacteHazardEvaluator.INSTANCE.getHazardVersion(),
            tick,
            deadlineTick,
            continuingMove
        );
        searchState.getPendingQueue().addAll(BactePlanEvaluator.buildCandidateMoves(continuingMove));
        stateValue = searchState;
        return searchState;
    }

    private boolean stepSearchIteration(BacteMovementPlanner.PrimaryStateData state) {
        BacteMove nextMove = (BacteMove) state.getPendingQueue().removeFirstOrNull();
        if (nextMove != null) {
            BacteMoveSimulator.MoveRollout rollout = BacteMoveSimulator.resolveMoveRollout(
                BacteMoveSimulator.INSTANCE, state.getNestedState(), nextMove, 20, 0.0F, 8, null
            );
            state.setSecondaryCount(state.getSecondaryCount() + rollout.getCurrentCounter());
            if (rollout.getLabel() != null) {
                state.getPrimaryEntries().add(rollout);
            } else {
                state.getEntries().add(new BacteMovementPlanner.StateData(
                    rollout,
                    BactePlanEvaluator.scoreMoveRollout(state, rollout),
                    Objects.equals(nextMove, state.getStill())
                ));
            }
            return false;
        }
        List sorted = BactePlanEvaluator.sortScoredCandidates(state);
        if (state.getStateValue() == null && state.getPrimaryCount() < Math.min(3, sorted.size())) {
            int index = state.getPrimaryCount();
            state.setPrimaryCount(index + 1);
            BacteMovementPlanner.StateData candidate = (BacteMovementPlanner.StateData) sorted.get(index);
            if (BactePlanEvaluator.certifyCandidateRollout(state, candidate.getNestedState(), items)) {
                state.setStateValue(candidate);
            }
            return state.getStateValue() != null;
        }
        return true;
    }

    private void commitSearchPlan(BacteMovementPlanner.PrimaryStateData state) {
        BacteMovementPlanner.AlternateStateData finalized = BactePlanEvaluator.buildFinalizedPlan(state);
        pendingQueue.addLast(finalized);
        while (pendingQueue.size() > 2 && ((BacteMovementPlanner.AlternateStateData) pendingQueue.get(1)).getTimestamp() <= BacteTickClock.INSTANCE.getClientTickCount()) {
            pendingQueue.removeFirst();
        }
        stateValue = null;
        secondaryStateValue.processTarget(state, finalized);
        BactePlanEvaluator.logPlanDecision(state, finalized);
    }

    private WalkPathExecutor.Controls resolveControlsAtTick(long tick) {
        BacteMovementPlanner.AlternateStateData activePlan = this.findActivePlanAtTick(tick);
        if (activePlan == null) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        }
        int stepOffset = (int) (tick - activePlan.getTimestamp());
        if (stepOffset >= 20) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        }
        return activePlan.getStill().resolveComponent(stepOffset);
    }

    public record StateData(
        BacteMoveSimulator.MoveRollout nestedState,
        BacteMovementPlanner.SecondaryStateData stateValue,
        boolean enabled
    ) {
        public BacteMoveSimulator.MoveRollout getNestedState() {
            return this.nestedState;
        }

        public BacteMovementPlanner.SecondaryStateData getStateValue() {
            return this.stateValue;
        }

        public boolean isEnabled() {
            return this.enabled;
        }
    }

    public static final class Residual {

        public final HashMap entryMap = new HashMap();
        public final ArrayList entries = new ArrayList();
        public int count;
        public final ArrayList primaryEntries = new ArrayList();
        public final HashMap primaryEntryMap = new HashMap();
        public final HashMap secondaryEntryMap = new HashMap();
        public long timestamp;
        public long primaryTimestamp;
        public long secondaryTimestamp = -1L;

        public static final Integer resolveIndex(Function2 block, Object left, Object right) {
            return (Integer) block.invoke(left, right);
        }

        public static final Integer resolveIndexPrimary(Function2 block, Object left, Object right) {
            return (Integer) block.invoke(left, right);
        }

        public final HashMap getEntryMap() {
            return this.entryMap;
        }

        public final ArrayList getEntries() {
            return this.entries;
        }

        public final void registerDistance(double cpuMs, long tick) {
            BactePlanEvaluator.logResidualWindowIfReady(this, cpuMs, tick);
        }

        public final void processControls(WalkPathExecutor.Controls current, WalkPathExecutor.Controls previous) {
            if (current.getForward() != previous.getForward() || current.getStrafe() != previous.getStrafe()) {
                this.count++;
            }
        }

        public final void processTarget(
            BacteMovementPlanner.PrimaryStateData state,
            BacteMovementPlanner.AlternateStateData finalized
        ) {
            this.primaryEntryMap.merge(
                finalized.getNestedState(),
                1,
                (left, right) -> BacteMovementPlanner.Residual.resolveIndex(
                    (a, b) -> KotlinReflectBridge.unboxInt(a) + KotlinReflectBridge.unboxInt(b), left, right
                )
            );
            for (Object item : state.getPrimaryEntries()) {
                BacteMoveSimulator.MoveRollout rejected = (BacteMoveSimulator.MoveRollout) item;
                this.secondaryEntryMap.merge(
                    rejected.getLabel(),
                    1,
                    (left, right) -> BacteMovementPlanner.Residual.resolveIndexPrimary(
                        (a, b) -> KotlinReflectBridge.unboxInt(a) + KotlinReflectBridge.unboxInt(b), left, right
                    )
                );
            }
            this.timestamp += (long) state.getSecondaryCount();
            this.primaryTimestamp += state.getSecondaryTimestamp();
        }

        public final void resetState() {
            this.entryMap.clear();
            this.entries.clear();
            this.count = 0;
            this.primaryEntries.clear();
            this.primaryEntryMap.clear();
            this.secondaryEntryMap.clear();
            this.timestamp = 0L;
            this.primaryTimestamp = 0L;
            this.secondaryTimestamp = -1L;
        }
    }

    public static final class PrimaryStateData {

        public final BacteMoveSimulator.SimulationSnapshot nestedState;
        public final BacteMoveCandidate clientClass;
        public final int count;
        public final long timestamp;
        public final long primaryTimestamp;
        public final BacteMove still;
        public final ArrayDeque pendingQueue = new ArrayDeque();
        public final ArrayList entries = new ArrayList();
        public final ArrayList primaryEntries = new ArrayList();
        public List items;
        public int primaryCount;
        public BacteMovementPlanner.StateData stateValue;
        public int secondaryCount;
        public long secondaryTimestamp;

        public PrimaryStateData(
            BacteMoveSimulator.SimulationSnapshot nestedState,
            BacteMoveCandidate clientClass,
            int count,
            long timestamp,
            long primaryTimestamp,
            BacteMove still
        ) {
            this.nestedState = nestedState;
            this.clientClass = clientClass;
            this.count = count;
            this.timestamp = timestamp;
            this.primaryTimestamp = primaryTimestamp;
            this.still = still;
        }

        public final BacteMoveSimulator.SimulationSnapshot getNestedState() {
            return this.nestedState;
        }

        public final BacteMoveCandidate getClientClass() {
            return this.clientClass;
        }

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final long getPrimaryTimestamp() {
            return this.primaryTimestamp;
        }

        public final BacteMove getStill() {
            return this.still;
        }

        public final ArrayDeque getPendingQueue() {
            return this.pendingQueue;
        }

        public final ArrayList getEntries() {
            return this.entries;
        }

        public final ArrayList getPrimaryEntries() {
            return this.primaryEntries;
        }

        public final List getItems() {
            return this.items;
        }

        public final void setItems(List items) {
            this.items = items;
        }

        public final int getPrimaryCount() {
            return this.primaryCount;
        }

        public final void setPrimaryCount(int primaryCount) {
            this.primaryCount = primaryCount;
        }

        public final BacteMovementPlanner.StateData getStateValue() {
            return this.stateValue;
        }

        public final void setStateValue(BacteMovementPlanner.StateData stateValue) {
            this.stateValue = stateValue;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }

        public final void setSecondaryCount(int secondaryCount) {
            this.secondaryCount = secondaryCount;
        }

        public final long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final void setSecondaryTimestamp(long secondaryTimestamp) {
            this.secondaryTimestamp = secondaryTimestamp;
        }
    }

    public static final class SecondaryStateData {

        public final double distance;
        public final double primaryDistance;
        public final double secondaryDistance;
        public final double alternateDistance;
        public final double fallbackDistance;

        public SecondaryStateData(
            double distance,
            double primaryDistance,
            double secondaryDistance,
            double alternateDistance
        ) {
            this.distance = distance;
            this.primaryDistance = primaryDistance;
            this.secondaryDistance = secondaryDistance;
            this.alternateDistance = alternateDistance;
            this.fallbackDistance = distance + primaryDistance + secondaryDistance + alternateDistance;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final double getPrimaryDistance() {
            return this.primaryDistance;
        }

        public final double getSecondaryDistance() {
            return this.secondaryDistance;
        }

        public final double getAlternateDistance() {
            return this.alternateDistance;
        }

        public final double getFallbackDistance() {
            return this.fallbackDistance;
        }
    }

    public record AlternateStateData(
        BacteMove still,
        BacteMovementPlanner.Mode nestedState,
        long timestamp,
        BacteMoveSimulator.MoveRollout primaryNestedState,
        BacteMovementPlanner.SecondaryStateData stateValue,
        Double value,
        Double primaryValue
    ) {
        public BacteMove getStill() {
            return this.still;
        }

        public BacteMovementPlanner.Mode getNestedState() {
            return this.nestedState;
        }

        public long getTimestamp() {
            return this.timestamp;
        }

        public BacteMoveSimulator.MoveRollout getPrimaryNestedState() {
            return this.primaryNestedState;
        }

        public BacteMovementPlanner.SecondaryStateData getStateValue() {
            return this.stateValue;
        }

        public Double getValue() {
            return this.value;
        }

        public Double getPrimaryValue() {
            return this.primaryValue;
        }
    }

    public record Holder(Iterable iterable) implements Grouping {
        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            return ((BacteMoveSimulator.MoveRollout) obj).getLabel();
        }
    }

    public enum Mode {
        CERTIFIED,
        UNCERTIFIED,
        EMERGENCY,
        STUCK;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
