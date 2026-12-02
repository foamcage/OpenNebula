package zip.nebula.client.feature.rift.bacte.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.GroupingKt;
import kotlin.comparisons.ComparisonsKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.rift.bacte.BacteClearance;
import zip.nebula.client.feature.rift.bacte.BacteFloorClearanceCache;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteMove;
import zip.nebula.client.feature.rift.bacte.BacteMoveSimulator;
import zip.nebula.client.feature.rift.bacte.BacteMovementPlanner;
import zip.nebula.client.feature.rift.bacte.BacteSafetyScorer;
import zip.nebula.client.feature.rift.bacte.BacteTickClock;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BactePlanEvaluator {

    private BactePlanEvaluator() {
    }

    public static List buildCandidateMoves(BacteMove preferredMove) {
        List builder = CollectionsKt.createListBuilder();
        builder.add(BacteMove.COMPANION.getBacteMove());
        for (Object item : BacteMove.COMPANION.getItems()) {
            Pair pair = (Pair) item;
            builder.add(new BacteMove(((Number) pair.component1()).intValue(), ((Number) pair.component2()).intValue()));
        }
        for (Object item : BacteMove.COMPANION.getItems()) {
            Pair pair = (Pair) item;
            builder.add(new BacteMove(((Number) pair.component1()).intValue(), ((Number) pair.component2()).intValue(), 3));
        }
        List allMoves = CollectionsKt.build(builder);
        List filtered = new ArrayList(allMoves.size());
        if (preferredMove != null) {
            filtered.add(preferredMove);
        }
        for (Object item : allMoves) {
            BacteMove move = (BacteMove) item;
            if (!Objects.equals(move, preferredMove)) {
                filtered.add(move);
            }
        }
        return filtered;
    }

    public static List sortScoredCandidates(BacteMovementPlanner.PrimaryStateData state) {
        List cached = state.getItems();
        if (cached != null) {
            return cached;
        }
        List sorted = CollectionsKt.sortedWith(
            state.getEntries(),
            (Comparator) (left, right) -> ComparisonsKt.compareValues(
                effectiveCandidateScore((BacteMovementPlanner.StateData) left),
                effectiveCandidateScore((BacteMovementPlanner.StateData) right)
            )
        );
        state.setItems(sorted);
        return sorted;
    }

    private static double effectiveCandidateScore(BacteMovementPlanner.StateData candidate) {
        double base = candidate.getStateValue().getFallbackDistance();
        double continuityBonus = candidate.isEnabled() ? Math.max(0.05, 0.1 * Math.abs(base)) : 0.0;
        return base - continuityBonus;
    }

    public static boolean certifyCandidateRollout(
        BacteMovementPlanner.PrimaryStateData state,
        BacteMoveSimulator.MoveRollout rollout,
        List yawJitterOffsets
    ) {
        if (!BacteMoveSimulator.INSTANCE.hasSimulationSnapshot(state.getNestedState(), rollout)) {
            return false;
        }
        for (Object item : yawJitterOffsets) {
            float offset = ((Number) item).floatValue();
            BacteMoveSimulator.MoveRollout jitterRollout = BacteMoveSimulator.INSTANCE.resolveMoveRollout(
                state.getNestedState(), rollout.getBacteMove(), 7, offset
            );
            state.setSecondaryCount(state.getSecondaryCount() + jitterRollout.getCurrentCounter());
            if (jitterRollout.getLabel() != null) {
                return false;
            }
        }
        return true;
    }

    public static BacteMovementPlanner.SecondaryStateData scoreMoveRollout(
        BacteMovementPlanner.PrimaryStateData state,
        BacteMoveSimulator.MoveRollout rollout
    ) {
        List scorers = state.getClientClass().getItems();
        double discount = 1.0;
        double weightSum = 0.0;
        double weightedBand = 0.0;
        double weightedHazard = 0.0;
        double terminalBand = 0.0;
        for (int i = 0; i < 20; i++) {
            Vec3 pos = rollout.getPositionArray()[i];
            Vec3 samplePos = new Vec3(pos.x, rollout.getFactorArray()[i], pos.z);
            double stepBand = 0.0;
            for (Object item : scorers) {
                BacteSafetyScorer scorer = (BacteSafetyScorer) item;
                stepBand += scorer.resolveSafetyScorer(scorer.resolvePosition(samplePos));
            }
            terminalBand = stepBand;
            double clearanceDeficit = Math.max(0.0, 1.0 - rollout.getActiveFactorArray()[i]);
            weightedBand += discount * stepBand;
            weightedHazard += discount * clearanceDeficit * clearanceDeficit;
            weightSum += discount;
            discount *= 0.97;
        }
        PlayerPhysicsSimulator endSim = rollout.getSimPlayerStateAlt();
        double endY = resolveEffectiveSimY(endSim);
        double bandCost = (weightedBand + 10.0 * terminalBand) / (weightSum + 10.0);
        double hazardCost = 4.0 * weightedHazard / weightSum;
        double effortCost = 0.15 * rollout.getThreshold() / 6.050000000000001
            + 0.1 * (double) rollout.getActiveCounter()
            + 0.08 * rollout.getActiveThreshold() / 20.0;
        double terrainCost = BacteFloorClearanceCache.INSTANCE.resolveClearanceCache(
            endSim.getDistanceSecondary(), endSim.getDistanceInternal(), endY
        );
        return new BacteMovementPlanner.SecondaryStateData(bandCost, hazardCost, effortCost, terrainCost);
    }

    private static double resolveEffectiveSimY(PlayerPhysicsSimulator sim) {
        if (sim.isEnabled()) {
            return sim.getDistanceAlternate();
        }
        Vec3 altPos = sim.getPositionAlt();
        return altPos != null ? altPos.y : sim.getDistanceAlternate();
    }

    public static BacteMovementPlanner.AlternateStateData buildFinalizedPlan(BacteMovementPlanner.PrimaryStateData state) {
        BacteMovementPlanner.StateData certified = state.getStateValue();
        BacteMovementPlanner.StateData topUncertified = (BacteMovementPlanner.StateData) CollectionsKt.firstOrNull(sortScoredCandidates(state));
        BacteMoveSimulator.MoveRollout emergencyRollout = selectBestEmergencyRollout(state);
        BacteMovementPlanner.Mode mode;
        BacteMoveSimulator.MoveRollout chosenRollout;
        BacteMovementPlanner.SecondaryStateData chosenScore;
        if (certified != null) {
            mode = BacteMovementPlanner.Mode.CERTIFIED;
            chosenRollout = certified.getNestedState();
            chosenScore = certified.getStateValue();
        } else if (topUncertified != null) {
            mode = BacteMovementPlanner.Mode.UNCERTIFIED;
            chosenRollout = topUncertified.getNestedState();
            chosenScore = topUncertified.getStateValue();
        } else if (emergencyRollout != null) {
            mode = BacteMovementPlanner.Mode.EMERGENCY;
            chosenRollout = emergencyRollout;
            chosenScore = null;
        } else {
            mode = BacteMovementPlanner.Mode.STUCK;
            chosenRollout = null;
            chosenScore = null;
        }
        BacteSafetyScorer primaryScorer = (BacteSafetyScorer) CollectionsKt.firstOrNull(state.getClientClass().getItems());
        Double startDist = evaluateScorerDistance(primaryScorer, state.getNestedState().getSimPlayerState());
        PlayerPhysicsSimulator endSim = chosenRollout != null && chosenRollout.getLabel() == null
            ? chosenRollout.getSimPlayerStateAlt()
            : null;
        Double endDist = evaluateScorerDistance(primaryScorer, endSim);
        BacteMove chosenMove = chosenRollout != null && chosenRollout.getBacteMove() != null
            ? chosenRollout.getBacteMove()
            : BacteMove.COMPANION.getBacteMove();
        return new BacteMovementPlanner.AlternateStateData(
            chosenMove,
            mode,
            state.getTimestamp() + 3L,
            chosenRollout,
            chosenScore,
            startDist,
            endDist
        );
    }

    private static Double evaluateScorerDistance(BacteSafetyScorer scorer, PlayerPhysicsSimulator sim) {
        if (scorer == null || sim == null) {
            return null;
        }
        return scorer.resolvePosition(sim.getPosition().add(0.0, (double) sim.getFactor(), 0.0));
    }

    private static BacteMoveSimulator.MoveRollout selectBestEmergencyRollout(BacteMovementPlanner.PrimaryStateData state) {
        Collection hazardRollouts = new ArrayList();
        for (Object item : state.getPrimaryEntries()) {
            BacteMoveSimulator.MoveRollout rollout = (BacteMoveSimulator.MoveRollout) item;
            if (Objects.equals(rollout.getLabel(), "hazard")) {
                hazardRollouts.add(rollout);
            }
        }
        Comparator comparator = (leftObj, rightObj) -> compareEmergencyRollouts(
            state.getStill(),
            (BacteMoveSimulator.MoveRollout) leftObj,
            (BacteMoveSimulator.MoveRollout) rightObj
        );
        return (BacteMoveSimulator.MoveRollout) CollectionsKt.firstOrNull(CollectionsKt.sortedWith(hazardRollouts, comparator));
    }

    private static int compareEmergencyRollouts(
        BacteMove previousMove,
        BacteMoveSimulator.MoveRollout left,
        BacteMoveSimulator.MoveRollout right
    ) {
        int byExposure = ComparisonsKt.compareValues(left.getSecondaryCounter(), right.getSecondaryCounter());
        if (byExposure != 0) {
            return byExposure;
        }
        int byFirstHitTick = ComparisonsKt.compareValues(right.getPrimaryCounter(), left.getPrimaryCounter());
        if (byFirstHitTick != 0) {
            return byFirstHitTick;
        }
        int byWeight = ComparisonsKt.compareValues(
            BacteHazardEvaluator.INSTANCE.getHazardPenaltyWeight(left.getBacteClearance().getKind()),
            BacteHazardEvaluator.INSTANCE.getHazardPenaltyWeight(right.getBacteClearance().getKind())
        );
        if (byWeight != 0) {
            return byWeight;
        }
        return ComparisonsKt.compareValues(matchesMoveDirection(previousMove, left), matchesMoveDirection(previousMove, right));
    }

    private static int matchesMoveDirection(BacteMove previousMove, BacteMoveSimulator.MoveRollout rollout) {
        if (previousMove == null) {
            return 1;
        }
        boolean same = previousMove.getForward() == rollout.getBacteMove().getForward()
            && previousMove.getStrafe() == rollout.getBacteMove().getStrafe();
        return same ? 0 : 1;
    }

    public static void logPlanDecision(
        BacteMovementPlanner.PrimaryStateData state,
        BacteMovementPlanner.AlternateStateData finalizedPlan
    ) {
        String planKey = finalizedPlan.getStill().getLabel() + " " + finalizedPlan.getNestedState();
        if (Objects.equals(planKey, BacteMovementPlanner.lastLoggedPlanKey)) {
            return;
        }
        BacteMovementPlanner.lastLoggedPlanKey = planKey;
        BacteMoveSimulator.MoveRollout rollout = finalizedPlan.getPrimaryNestedState();
        String distText = formatDistanceSegment(finalizedPlan);
        String clearText = formatClearanceSegment(rollout);
        String hazardText = formatHazardSegment(finalizedPlan, rollout);
        String scoreText = formatScoreBreakdown(finalizedPlan.getStateValue());
        String rejects = KotlinStringUtils.joinToString(
            GroupingKt.eachCount(new BacteMovementPlanner.Holder(state.getPrimaryEntries())).entrySet(),
            ", ",
            entry -> BacteMovementPlanner.getCharSequence((Entry) entry)
        );
        String rejectSuffix = rejects.isEmpty() ? "" : " (" + rejects + ")";
        long ticksElapsed = BacteTickClock.INSTANCE.getClientTickCount() - state.getTimestamp() + 1L;
        double elapsedMs = NebulaRuntime.computeDistance((double) state.getSecondaryTimestamp() / 1000000.0, 1);
        NebulaChatLogger.logText(
            "Bacte Planner",
            "Plan " + planKey + distText + clearText + hazardText + scoreText
                + ", " + state.getEntries().size() + " ok, " + state.getPrimaryEntries().size() + " rejected" + rejectSuffix
                + ", " + state.getSecondaryCount() + " sims over " + ticksElapsed + "t, " + elapsedMs + " ms"
        );
    }

    private static String formatDistanceSegment(BacteMovementPlanner.AlternateStateData plan) {
        Double startVal = plan.getValue();
        if (startVal == null) {
            return "";
        }
        double roundedStart = NebulaRuntime.computeDistance(startVal, 1);
        Double endVal = plan.getPrimaryValue();
        String arrow = endVal != null ? " -> " + NebulaRuntime.computeDistance(endVal, 1) : "";
        return " d " + roundedStart + arrow;
    }

    private static String formatClearanceSegment(BacteMoveSimulator.MoveRollout rollout) {
        if (rollout == null) {
            return "";
        }
        double clearance = rollout.getCurrentThreshold();
        if (Math.abs(clearance) > Double.MAX_VALUE) {
            return "";
        }
        return " clear " + NebulaRuntime.computeDistance(clearance, 2);
    }

    private static String formatHazardSegment(
        BacteMovementPlanner.AlternateStateData plan,
        BacteMoveSimulator.MoveRollout rollout
    ) {
        if (rollout == null || rollout.getBacteClearance() == null) {
            return "";
        }
        boolean emergency = plan.getNestedState() == BacteMovementPlanner.Mode.EMERGENCY;
        if (!emergency && rollout.getPrimaryCounter() <= 10) {
            return "";
        }
        BacteClearance clearance = rollout.getBacteClearance();
        String durationSuffix = emergency ? " for " + rollout.getSecondaryCounter() + "t" : "";
        return " " + clearance.getKind() + " at +" + rollout.getPrimaryCounter() + "t" + durationSuffix;
    }

    private static String formatScoreBreakdown(BacteMovementPlanner.SecondaryStateData score) {
        if (score == null) {
            return "";
        }
        double band = NebulaRuntime.computeDistance(score.getDistance(), 2);
        double hazard = NebulaRuntime.computeDistance(score.getPrimaryDistance(), 2);
        double effort = NebulaRuntime.computeDistance(score.getSecondaryDistance(), 2);
        double terrain = NebulaRuntime.computeDistance(score.getAlternateDistance(), 2);
        return " (band " + band + " hazard " + hazard + " effort " + effort + " terrain " + terrain + ")";
    }

    public static void logResidualWindowIfReady(BacteMovementPlanner.Residual residual, double cpuMs, long tick) {
        if (residual.secondaryTimestamp < 0L) {
            residual.secondaryTimestamp = tick;
        }
        residual.primaryEntries.add(cpuMs);
        if (tick - residual.secondaryTimestamp < 200L) {
            return;
        }
        List sortedCpu = CollectionsKt.sorted(residual.primaryEntries);
        int decisions = CollectionsKt.sumOfInt(residual.primaryEntryMap.values());
        String residualSegment = formatResidualPercentiles(residual.entries);
        int sampleCount = residual.primaryEntries.size();
        double p50 = NebulaRuntime.computeDistance(((Number) sortedCpu.get(sortedCpu.size() / 2)).doubleValue(), 2);
        double p95 = NebulaRuntime.computeDistance(((Number) sortedCpu.get(sortedCpu.size() * 95 / 100)).doubleValue(), 2);
        double maxCpu = NebulaRuntime.computeDistance(((Number) CollectionsKt.last(sortedCpu)).doubleValue(), 2);
        double usPerSim = residual.timestamp > 0L
            ? NebulaRuntime.computeDistance((double) residual.primaryTimestamp / 1000.0 / (double) residual.timestamp, 1)
            : 0.0;
        double keysPerSec = NebulaRuntime.computeDistance((double) residual.count * 20.0 / (double) sampleCount, 2);
        NebulaChatLogger.logText(
            "Bacte Planner",
            "Planner summary: " + decisions + " decisions over " + sampleCount + "t, cpu/tick p50 " + p50 + " p95 " + p95
                + " max " + maxCpu + " ms, " + usPerSim + " us/sim," + residualSegment + " keys " + keysPerSec
                + "/s, outcomes " + residual.primaryEntryMap + ", restarts " + residual.entryMap + ", rejects " + residual.secondaryEntryMap
        );
        residual.resetState();
    }

    private static String formatResidualPercentiles(List rawResiduals) {
        List sorted = CollectionsKt.sorted(rawResiduals);
        if (sorted.isEmpty()) {
            return "";
        }
        double p50 = NebulaRuntime.computeDistance(((Number) sorted.get(sorted.size() / 2)).doubleValue(), 2);
        double p95 = NebulaRuntime.computeDistance(((Number) sorted.get(sorted.size() * 95 / 100)).doubleValue(), 2);
        double max = NebulaRuntime.computeDistance(((Number) CollectionsKt.last(sorted)).doubleValue(), 2);
        return " residual p50 " + p50 + " p95 " + p95 + " max " + max + ",";
    }
}
