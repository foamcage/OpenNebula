package zip.nebula.client.feature.carnival;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.random.Random;
import kotlin.random.RandomKt;
import kotlin.ranges.RangesKt;

public final class FruitDiggingRolloutEvaluator {
    private final FruitDiggingSession session;
    private final int[] rolloutCandidateBuffer = new int[49];
    private final double[] rolloutScoreBuffer = new double[49];

    public FruitDiggingRolloutEvaluator(FruitDiggingSession session) {
        this.session = session;
    }

    public int selectBestCellByRollout(Integer preferredCell, double hazardWeight) {
        Set<Integer> candidateSet = this.collectRolloutCandidates(preferredCell, hazardWeight);
        int mapCap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(candidateSet.size()), 16);
        Map<Integer, Double> rolloutScores = new LinkedHashMap<>(mapCap);

        for (Integer candidate : candidateSet) {
            double score = this.evaluateCellRolloutValue(candidate) + this.session.computeInformationGainBonus(candidate);
            rolloutScores.put(candidate, score);
        }

        Iterator<Entry<Integer, Double>> iter = rolloutScores.entrySet().iterator();
        if (!iter.hasNext()) {
            throw new NoSuchElementException();
        }

        Entry<Integer, Double> bestEntry = iter.next();
        double bestRollout = bestEntry.getValue();
        while (iter.hasNext()) {
            Entry<Integer, Double> next = iter.next();
            if (Double.compare(bestRollout, next.getValue()) < 0) {
                bestEntry = next;
                bestRollout = next.getValue();
            }
        }

        int selectedCell = bestEntry.getKey();
        if (preferredCell != null && rolloutScores.containsKey(preferredCell)) {
            double stickyRollout = rolloutScores.get(preferredCell);
            if (bestRollout - stickyRollout < 60.0) {
                selectedCell = preferredCell;
            }
        }
        return selectedCell;
    }

    private Set<Integer> collectRolloutCandidates(Integer preferredCell, double hazardWeight) {
        Set<Integer> candidates = new HashSet<>();
        candidates.addAll(
            CollectionsKt.take(
                CollectionsKt.sortedWith(this.session.diggableCells, new HeuristicScoreDescendingComparator(this.session, hazardWeight)),
                10
            )
        );
        for (Integer cell : this.session.diggableCells) {
            if (this.session.knownTypes[cell] != null) {
                candidates.add(cell);
            }
        }
        if (this.session.scoreMultiplier < 1.0) {
            candidates.addAll(
                CollectionsKt.take(
                    CollectionsKt.sortedWith(this.session.diggableCells, new ExpectedValueHazardComparator(this.session)),
                    4
                )
            );
        }
        if (preferredCell != null && this.session.diggableCells.contains(preferredCell)) {
            candidates.add(preferredCell);
        }
        return candidates;
    }

    private double evaluateCellRolloutValue(int initialCell) {
        double totalScore = 0.0;
        int boardIndex = 0;
        for (CarnivalFruitType[] assignment : this.session.sampledBoards) {
            totalScore += new RolloutSimulator(assignment, boardIndex).simulateFromInitialDig(initialCell);
            boardIndex++;
        }
        return totalScore / (double) this.session.sampledBoards.size();
    }

    public static final class HeuristicScoreDescendingComparator implements Comparator<Integer> {
        public final FruitDiggingSession session;
        public final double hazardWeight;

        public HeuristicScoreDescendingComparator(FruitDiggingSession session, double hazardWeight) {
            this.session = session;
            this.hazardWeight = hazardWeight;
        }

        @Override
        public int compare(Integer a, Integer b) {
            double scoreB = this.session.evaluateCellHeuristic(b, this.hazardWeight);
            double scoreA = this.session.evaluateCellHeuristic(a, this.hazardWeight);
            return ComparisonsKt.compareValues(scoreB, scoreA);
        }
    }

    public static final class ExpectedValueHazardComparator implements Comparator<Integer> {
        public final FruitDiggingSession session;

        public ExpectedValueHazardComparator(FruitDiggingSession session) {
            this.session = session;
        }

        @Override
        public int compare(Integer a, Integer b) {
            double costA = this.session.computeExpectedImmediateValue(a) + this.session.hazardProbabilities[a] * 250.0;
            double costB = this.session.computeExpectedImmediateValue(b) + this.session.hazardProbabilities[b] * 250.0;
            return ComparisonsKt.compareValues(costA, costB);
        }
    }

    private final class RolloutSimulator {
        private final CarnivalFruitType[] sampledAssignment;
        private final Random rng;
        private final boolean[] remainingDiggable;
        private int applesDug;
        private int cherriesDug;
        private double multiplier;
        private boolean coconutShield;
        private int digsLeft;
        private double totalScore;

        RolloutSimulator(CarnivalFruitType[] sampledAssignment, int seed) {
            this.sampledAssignment = sampledAssignment;
            this.rng = RandomKt.Random(seed);
            this.remainingDiggable = Arrays.copyOf(session.diggableMask, session.diggableMask.length);
            this.applesDug = session.applesCollected;
            this.cherriesDug = session.cherriesCollected;
            this.multiplier = session.scoreMultiplier;
            this.coconutShield = session.coconutShieldActive;
            this.digsLeft = session.remainingDigs;
        }

        double simulateFromInitialDig(int initialCell) {
            this.digCell(initialCell);
            while (this.digsLeft > 0) {
                int nextCell = this.chooseNextCell();
                if (nextCell < 0) {
                    break;
                }
                this.digCell(nextCell);
            }
            return this.totalScore;
        }

        private CarnivalFruitType resolveTileType(int cell) {
            CarnivalFruitType known = session.knownTypes[cell];
            return known != null ? known : this.sampledAssignment[session.cellToUnknownIndex[cell]];
        }

        private double estimateDynamicExpectedPoints(int cell) {
            double appleProb = session.probabilityMatrix[cell][CarnivalFruitType.APPLE.ordinal()];
            double cherryProb = session.probabilityMatrix[cell][CarnivalFruitType.CHERRY.ordinal()];
            return session.staticExpectedPoints[cell]
                + appleProb * 100.0 * (this.applesDug + 1)
                + cherryProb * (200.0 + 300.0 * this.cherriesDug);
        }

        private void digCell(int cell) {
            this.remainingDiggable[cell] = false;
            this.digsLeft--;
            double activeMultiplier = this.multiplier;
            boolean hadShield = this.coconutShield;
            this.multiplier = 1.0;
            this.coconutShield = false;

            switch (this.resolveTileType(cell)) {
                case BOMB -> {
                    if (!hadShield) {
                        this.applyBombBlast(cell);
                    }
                }
                case RUM -> {
                }
                default -> this.collectFruit(cell, activeMultiplier);
            }
        }

        private void applyBombBlast(int bombCell) {
            int[] neighbors = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[bombCell];
            for (int blast = 0; blast < 2; blast++) {
                int chosen = -1;
                int seen = 0;
                for (int neighbor : neighbors) {
                    if (this.remainingDiggable[neighbor] && this.resolveTileType(neighbor) != CarnivalFruitType.BOMB) {
                        if (this.rng.nextInt(++seen) == 0) {
                            chosen = neighbor;
                        }
                    }
                }
                if (chosen >= 0) {
                    this.remainingDiggable[chosen] = false;
                }
            }
        }

        private void collectFruit(int cell, double activeMultiplier) {
            CarnivalFruitType fruit = this.resolveTileType(cell);
            switch (fruit) {
                case APPLE -> {
                    this.applesDug++;
                    this.totalScore += 100.0 * this.applesDug * activeMultiplier;
                }
                case CHERRY -> {
                    int priorCherries = this.cherriesDug++;
                    this.totalScore += (200.0 + 300.0 * priorCherries) * activeMultiplier;
                }
                case POMEGRANATE -> {
                    this.totalScore += fruit.getCount() * activeMultiplier;
                    this.multiplier *= 1.5;
                }
                case DURIAN -> {
                    this.totalScore += fruit.getCount() * activeMultiplier;
                    this.multiplier *= 0.5;
                }
                case COCONUT -> {
                    this.totalScore += fruit.getCount() * activeMultiplier;
                    this.coconutShield = true;
                }
                case WATERMELON -> {
                    this.totalScore += fruit.getCount() * activeMultiplier;
                    this.triggerWatermelonBonus(cell);
                }
                default -> this.totalScore += fruit.getCount() * activeMultiplier;
            }
        }

        private void triggerWatermelonBonus(int watermelonCell) {
            int chosen = -1;
            int seen = 0;
            for (int neighbor : FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[watermelonCell]) {
                if (this.remainingDiggable[neighbor] && this.resolveTileType(neighbor).isEnabled()) {
                    if (this.rng.nextInt(++seen) == 0) {
                        chosen = neighbor;
                    }
                }
            }
            if (chosen < 0) {
                for (int cell = 0; cell < 49; cell++) {
                    if (this.remainingDiggable[cell] && this.resolveTileType(cell).isEnabled()) {
                        if (this.rng.nextInt(++seen) == 0) {
                            chosen = cell;
                        }
                    }
                }
            }
            if (chosen >= 0) {
                this.remainingDiggable[chosen] = false;
                this.collectFruit(chosen, 0.5);
            }
        }

        private int chooseNextCell() {
            int candidateCount = 0;
            for (int i = 0; i < 49; i++) {
                if (this.remainingDiggable[i]) {
                    rolloutCandidateBuffer[candidateCount++] = i;
                }
            }
            if (candidateCount == 0) {
                return -1;
            }
            if (this.digsLeft == 1 || this.multiplier > 1.0) {
                return this.chooseHighestDynamicCell(candidateCount);
            }
            if (this.multiplier < 1.0) {
                return this.chooseLowestPenaltyCell(candidateCount);
            }
            return this.chooseNormalMultiplierCell(candidateCount);
        }

        private int chooseHighestDynamicCell(int candidateCount) {
            int best = rolloutCandidateBuffer[0];
            for (int i = 1; i < candidateCount; i++) {
                int candidate = rolloutCandidateBuffer[i];
                if (this.estimateDynamicExpectedPoints(candidate) > this.estimateDynamicExpectedPoints(best)) {
                    best = candidate;
                }
            }
            return best;
        }

        private int chooseLowestPenaltyCell(int candidateCount) {
            int best = rolloutCandidateBuffer[0];
            for (int i = 1; i < candidateCount; i++) {
                int candidate = rolloutCandidateBuffer[i];
                if (this.computePenaltyAdjustedCost(candidate) < this.computePenaltyAdjustedCost(best)) {
                    best = candidate;
                }
            }
            return best;
        }

        private double computePenaltyAdjustedCost(int cell) {
            return (1.0 - this.multiplier) * this.estimateDynamicExpectedPoints(cell)
                + session.hazardProbabilities[cell] * 250.0;
        }

        private int chooseNormalMultiplierCell(int candidateCount) {
            for (int i = 0; i < candidateCount; i++) {
                int cell = rolloutCandidateBuffer[i];
                rolloutScoreBuffer[cell] = this.estimateDynamicExpectedPoints(cell) - session.hazardProbabilities[cell] * 250.0;
            }

            int windowSize = Math.min(this.digsLeft, candidateCount);
            partialSortTopCandidates(candidateCount, windowSize);

            int confidentPomCell = -1;
            double maxSafeFollowupPoints = 0.0;
            int pomOrd = CarnivalFruitType.POMEGRANATE.ordinal();
            for (int i = 0; i < windowSize; i++) {
                int cell = rolloutCandidateBuffer[i];
                if (session.probabilityMatrix[cell][pomOrd] >= 0.9) {
                    confidentPomCell = cell;
                } else if (session.hazardProbabilities[cell] < 0.1) {
                    maxSafeFollowupPoints = Math.max(maxSafeFollowupPoints, this.estimateDynamicExpectedPoints(cell));
                }
            }
            if (confidentPomCell >= 0 && maxSafeFollowupPoints >= 300.0) {
                return confidentPomCell;
            }

            int minDynamicCell = rolloutCandidateBuffer[0];
            for (int i = 1; i < windowSize; i++) {
                int cell = rolloutCandidateBuffer[i];
                if (this.estimateDynamicExpectedPoints(cell) < this.estimateDynamicExpectedPoints(minDynamicCell)) {
                    minDynamicCell = cell;
                }
            }
            return minDynamicCell;
        }

        private void partialSortTopCandidates(int candidateCount, int windowSize) {
            for (int m = 0; m < windowSize; m++) {
                int bestIdx = m;
                for (int n = m + 1; n < candidateCount; n++) {
                    if (rolloutScoreBuffer[rolloutCandidateBuffer[n]] > rolloutScoreBuffer[rolloutCandidateBuffer[bestIdx]]) {
                        bestIdx = n;
                    }
                }
                int temp = rolloutCandidateBuffer[m];
                rolloutCandidateBuffer[m] = rolloutCandidateBuffer[bestIdx];
                rolloutCandidateBuffer[bestIdx] = temp;
            }
        }
    }
}
