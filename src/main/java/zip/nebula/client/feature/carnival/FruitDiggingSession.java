package zip.nebula.client.feature.carnival;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;

public final class FruitDiggingSession {
    public final List<FruitDiggingSolver.FruitDiggingCell> boardCells;
    public final int digsUsed;
    public final double scoreMultiplier;
    public final boolean coconutShieldActive;
    public final Function1 progressCallback;
    public final CarnivalFruitType[] knownTypes;
    public final boolean[] diggableMask;
    public final List<Integer> diggableCells;
    public final List<Integer> unknownCells;
    public final Set<Integer> diggableUnknownSet;
    public final int applesCollected;
    public final int cherriesCollected;
    public final int remainingDigs;
    public int sampleCount;
    public List<CarnivalFruitType[]> sampledBoards;
    public final int[] cellToUnknownIndex;
    public final Map<Integer, Map<CarnivalFruitType, Double>> cellProbabilities;
    public final double baseDigValue;
    public final double[] baseFruitValues;
    public final double[] multiplierFruitBonuses;
    public final double[][] probabilityMatrix;
    public final double[] hazardProbabilities;
    public final double[] staticExpectedPoints;

    @SuppressWarnings("unchecked")
    public FruitDiggingSession(
        List boardCells,
        int digsUsed,
        double scoreMultiplier,
        boolean coconutShieldActive,
        Function1 progressCallback
    ) {
        this.boardCells = boardCells;
        this.digsUsed = digsUsed;
        this.scoreMultiplier = scoreMultiplier;
        this.coconutShieldActive = coconutShieldActive;
        this.progressCallback = progressCallback;

        this.knownTypes = extractKnownTypes(this.boardCells);
        this.diggableMask = extractDiggableMask(this.boardCells);
        this.diggableCells = collectCellsByFlag(this.diggableMask);
        this.unknownCells = collectUnknownCells(this.knownTypes);
        this.diggableUnknownSet = collectDiggableUnknowns(this.unknownCells, this.diggableMask);
        this.applesCollected = countDugFruit(this.boardCells, CarnivalFruitType.APPLE);
        this.cherriesCollected = countDugFruit(this.boardCells, CarnivalFruitType.CHERRY);
        this.remainingDigs = RangesKt.coerceAtLeast(15 - this.digsUsed, 1);
        this.sampledBoards = CollectionsKt.emptyList();
        this.cellToUnknownIndex = buildCellToUnknownMap(this.unknownCells);
        this.cellProbabilities = this.computeCellProbabilities();
        this.baseDigValue = this.estimateBaseDigValue();
        this.baseFruitValues = this.buildBaseFruitValues();
        this.multiplierFruitBonuses = this.buildMultiplierFruitBonuses();
        this.probabilityMatrix = this.buildProbabilityMatrix();
        this.hazardProbabilities = this.buildHazardProbabilities();
        this.staticExpectedPoints = this.buildStaticExpectedPoints();
    }

    private static CarnivalFruitType[] extractKnownTypes(List<FruitDiggingSolver.FruitDiggingCell> cells) {
        CarnivalFruitType[] known = new CarnivalFruitType[49];
        for (int i = 0; i < 49; i++) {
            known[i] = cells.get(i).getRevealedFruit();
        }
        return known;
    }

    private static boolean[] extractDiggableMask(List<FruitDiggingSolver.FruitDiggingCell> cells) {
        boolean[] mask = new boolean[49];
        for (int i = 0; i < 49; i++) {
            mask[i] = cells.get(i).hasRumbleHint();
        }
        return mask;
    }

    private static List<Integer> collectCellsByFlag(boolean[] mask) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 49; i++) {
            if (mask[i]) {
                list.add(i);
            }
        }
        return list;
    }

    private static List<Integer> collectUnknownCells(CarnivalFruitType[] known) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 49; i++) {
            if (known[i] == null) {
                list.add(i);
            }
        }
        return list;
    }

    private static Set<Integer> collectDiggableUnknowns(List<Integer> unknowns, boolean[] mask) {
        List<Integer> filtered = new ArrayList<>();
        for (Integer cell : unknowns) {
            if (mask[cell]) {
                filtered.add(cell);
            }
        }
        return CollectionsKt.toSet(filtered);
    }

    private static int countDugFruit(List<FruitDiggingSolver.FruitDiggingCell> cells, CarnivalFruitType target) {
        int count = 0;
        for (FruitDiggingSolver.FruitDiggingCell cell : cells) {
            if (cell.isDug() && cell.getRevealedFruit() == target) {
                count++;
            }
        }
        return count;
    }

    private static int[] buildCellToUnknownMap(List<Integer> unknownCells) {
        int[] map = new int[49];
        Arrays.fill(map, -1);
        for (int idx = 0; idx < unknownCells.size(); idx++) {
            map[unknownCells.get(idx)] = idx;
        }
        return map;
    }

    private double[] buildBaseFruitValues() {
        int count = CarnivalFruitType.getEntries().size();
        double[] values = new double[count];
        for (int i = 0; i < count; i++) {
            values[i] = this.computeBaseFruitValue((CarnivalFruitType) CarnivalFruitType.getEntries().get(i));
        }
        return values;
    }

    private double[] buildMultiplierFruitBonuses() {
        int count = CarnivalFruitType.getEntries().size();
        double[] bonuses = new double[count];
        for (int i = 0; i < count; i++) {
            bonuses[i] = this.computeMultiplierFruitBonus((CarnivalFruitType) CarnivalFruitType.getEntries().get(i));
        }
        return bonuses;
    }

    private double[][] buildProbabilityMatrix() {
        int typeCount = CarnivalFruitType.getEntries().size();
        double[][] matrix = new double[49][typeCount];
        for (int cell = 0; cell < 49; cell++) {
            for (Entry<CarnivalFruitType, Double> entry : this.getCellDistribution(cell).entrySet()) {
                matrix[cell][entry.getKey().ordinal()] = entry.getValue();
            }
        }
        return matrix;
    }

    private double[] buildHazardProbabilities() {
        double[] hazards = new double[49];
        int bombOrd = CarnivalFruitType.BOMB.ordinal();
        int rumOrd = CarnivalFruitType.RUM.ordinal();
        for (int cell = 0; cell < 49; cell++) {
            hazards[cell] = this.probabilityMatrix[cell][bombOrd] + this.probabilityMatrix[cell][rumOrd];
        }
        return hazards;
    }

    private double[] buildStaticExpectedPoints() {
        double[] points = new double[49];
        for (int cell = 0; cell < 49; cell++) {
            double sum = 0.0;
            for (Object entryObj : CarnivalFruitType.getEntries()) {
                CarnivalFruitType fruit = (CarnivalFruitType) entryObj;
                if (fruit != CarnivalFruitType.APPLE && fruit != CarnivalFruitType.CHERRY) {
                    sum += this.probabilityMatrix[cell][fruit.ordinal()] * fruit.getCount();
                }
            }
            points[cell] = sum;
        }
        return points;
    }

    private List<CarnivalFruitType> buildRemainingFruitPool() {
        List<CarnivalFruitType> pool = new ArrayList<>();
        for (Object entryObj : CarnivalFruitType.getEntries()) {
            CarnivalFruitType fruitType = (CarnivalFruitType) entryObj;
            int knownCount = this.countKnownOccurrences(fruitType);
            int remaining = RangesKt.coerceAtLeast(fruitType.getCountPrimary() - knownCount, 0);
            for (int i = 0; i < remaining; i++) {
                pool.add(fruitType);
            }
        }
        return pool;
    }

    private int countKnownOccurrences(CarnivalFruitType target) {
        int count = 0;
        for (CarnivalFruitType known : this.knownTypes) {
            if (known == target) {
                count++;
            }
        }
        return count;
    }

    private List<FruitDiggingSolver.BoardConstraint> buildBoardConstraints() {
        List<FruitDiggingSolver.BoardConstraint> constraints = new ArrayList<>();
        for (int cellIdx = 0; cellIdx < 49; cellIdx++) {
            this.appendConstraintsForCell(cellIdx, constraints);
        }
        return constraints;
    }

    private void appendConstraintsForCell(int cellIdx, List<FruitDiggingSolver.BoardConstraint> constraints) {
        FruitDiggingSolver.FruitDiggingCell cell = this.boardCells.get(cellIdx);
        int[] area = cell.getRelatedCellIndices() != null
            ? cell.getRelatedCellIndices()
            : FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[cellIdx];

        List<Integer> unknownAreaList = new ArrayList<>(area.length);
        for (int neighbor : area) {
            if (this.knownTypes[neighbor] == null) {
                unknownAreaList.add(neighbor);
            }
        }
        int[] unknownArea = CollectionsKt.toIntArray(unknownAreaList);
        String cellTag = "r" + (cellIdx / 7) + "c" + (cellIdx % 7);

        if (cell.getDistanceHint() != null) {
            int bombHint = cell.getDistanceHint();
            int knownBombs = this.countKnownInArea(area, CarnivalFruitType.BOMB);
            constraints.add(new FruitDiggingSolver.BombCountConstraint(bombHint + " Bombs round " + cellTag, unknownArea, bombHint - knownBombs));
        }
        if (cell.isBombWarning()) {
            constraints.add(new FruitDiggingSolver.NoFruitInAreaConstraint("no fruit round " + cellTag, unknownArea));
        }
        if (cell.getPrimaryHintFruit() != null) {
            CarnivalFruitType high = cell.getPrimaryHintFruit();
            boolean seen = this.countKnownInArea(area, high) > 0;
            constraints.add(new FruitDiggingSolver.FruitRankBoundConstraint(
                "highest " + high.getLabel() + " round " + cellTag, unknownArea, high, false, seen, cell.getRow(), cell.getColumn()
            ));
        }
        if (cell.getSecondaryHintFruit() != null) {
            CarnivalFruitType low = cell.getSecondaryHintFruit();
            boolean seen = this.countKnownInArea(area, low) > 0;
            constraints.add(new FruitDiggingSolver.FruitRankBoundConstraint(
                "lowest " + low.getLabel() + " round " + cellTag, unknownArea, low, true, seen, cell.getRow(), cell.getColumn()
            ));
        }
        if (cell.isClueCell() && this.knownTypes[cellIdx] == null) {
            constraints.add(new FruitDiggingSolver.SafeCellConstraint("blast took " + cellTag, cellIdx));
        }
    }

    private int countKnownInArea(int[] area, CarnivalFruitType target) {
        int count = 0;
        for (int cell : area) {
            if (this.knownTypes[cell] == target) {
                count++;
            }
        }
        return count;
    }

    private Map<Integer, Map<CarnivalFruitType, Double>> computeCellProbabilities() {
        if (this.unknownCells.isEmpty()) {
            return MapsKt.emptyMap();
        }

        List<CarnivalFruitType> remainingPool = this.buildRemainingFruitPool();
        Map<CarnivalFruitType, Double> baseRates = computeBaseRates(remainingPool);

        if (remainingPool.size() != this.unknownCells.size()) {
            if (this.progressCallback != null) {
                this.progressCallback.invoke(
                    this.unknownCells.size() + " unknown cells but " + remainingPool.size() + " fruits left, using base rates"
                );
            }
            return this.createUniformFallbackMap(baseRates);
        }

        List<FruitDiggingSolver.BoardConstraint> constraints = this.buildBoardConstraints();
        FruitDiggingSolver.BoardSampler sampler = new FruitDiggingSolver.BoardSampler(this.unknownCells, remainingPool, constraints);
        Map<Integer, Map<CarnivalFruitType, Double>> sampledProbs = sampler.sampleCellProbabilities();
        if (sampledProbs != null) {
            this.sampleCount = sampler.getTotalSamples();
            this.sampledBoards = sampler.getSampledBoards();
            return sampledProbs;
        }

        Map<Integer, Map<CarnivalFruitType, Double>> relaxedProbs = this.sampleDroppingOneConstraint(remainingPool, constraints);
        if (relaxedProbs != null) {
            return relaxedProbs;
        }

        if (this.progressCallback != null) {
            this.progressCallback.invoke("No board fits the " + constraints.size() + " clues, using base rates");
        }
        return this.createUniformFallbackMap(baseRates);
    }

    private static Map<CarnivalFruitType, Double> computeBaseRates(List<CarnivalFruitType> remainingPool) {
        Map<CarnivalFruitType, Integer> typeCounts = GroupingKt.eachCount(new TileTypeGrouping(remainingPool));
        Map<CarnivalFruitType, Double> baseRates = new LinkedHashMap<>(MapsKt.mapCapacity(typeCounts.size()));
        for (Entry<CarnivalFruitType, Integer> entry : typeCounts.entrySet()) {
            baseRates.put(entry.getKey(), (double) entry.getValue() / (double) remainingPool.size());
        }
        return baseRates;
    }

    private Map<Integer, Map<CarnivalFruitType, Double>> sampleDroppingOneConstraint(
        List<CarnivalFruitType> remainingPool,
        List<FruitDiggingSolver.BoardConstraint> constraints
    ) {
        for (int dropIndex = constraints.size() - 1; dropIndex >= 0; dropIndex--) {
            List<FruitDiggingSolver.BoardConstraint> reduced = new ArrayList<>(constraints.size() - 1);
            for (int idx = 0; idx < constraints.size(); idx++) {
                if (idx != dropIndex) {
                    reduced.add(constraints.get(idx));
                }
            }
            FruitDiggingSolver.BoardSampler sampler = new FruitDiggingSolver.BoardSampler(this.unknownCells, remainingPool, reduced);
            Map<Integer, Map<CarnivalFruitType, Double>> probs = sampler.sampleCellProbabilities();
            if (probs != null) {
                if (this.progressCallback != null) {
                    String droppedRule = constraints.get(dropIndex).getRuleName();
                    this.progressCallback.invoke("No board fits the " + constraints.size() + " clues, left out \"" + droppedRule + "\"");
                }
                this.sampleCount = sampler.getTotalSamples();
                this.sampledBoards = sampler.getSampledBoards();
                return probs;
            }
        }
        return null;
    }

    private Map<Integer, Map<CarnivalFruitType, Double>> createUniformFallbackMap(Map<CarnivalFruitType, Double> baseRates) {
        int cap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(this.unknownCells.size()), 16);
        Map<Integer, Map<CarnivalFruitType, Double>> fallback = new LinkedHashMap<>(cap);
        for (Integer cell : this.unknownCells) {
            fallback.put(cell, baseRates);
        }
        return fallback;
    }

    private double estimateBaseDigValue() {
        double confidentApples = 0.0;
        for (Integer cell : this.diggableCells) {
            double appleProb = this.getCellProbability(cell, CarnivalFruitType.APPLE);
            if (appleProb >= 0.5) {
                confidentApples += appleProb;
            }
        }
        int remainingApples = CarnivalFruitType.APPLE.getCountPrimary() - this.applesCollected;
        double baselineApples = Math.max(confidentApples, Math.min(this.remainingDigs * 0.3, remainingApples));
        double expectedNewApples = RangesKt.coerceIn(baselineApples, 1.0, (double) this.remainingDigs);
        return (triangularScore(this.applesCollected + expectedNewApples) - triangularScore(this.applesCollected)) / expectedNewApples;
    }

    private static double triangularScore(double count) {
        return 50.0 * count * (count + 1.0);
    }

    private double computeBaseFruitValue(CarnivalFruitType fruitType) {
        return switch (fruitType) {
            case APPLE -> this.baseDigValue;
            case CHERRY -> 200.0 + 300.0 * this.cherriesCollected;
            default -> fruitType.getCount();
        };
    }

    private double computeMultiplierFruitBonus(CarnivalFruitType fruitType) {
        return switch (fruitType) {
            case APPLE -> 100.0 * (this.applesCollected + 1);
            case CHERRY -> 200.0 + 300.0 * this.cherriesCollected;
            default -> fruitType.getCount();
        };
    }

    public double getCellProbability(int cell, CarnivalFruitType fruitType) {
        if (this.knownTypes[cell] != null) {
            return this.knownTypes[cell] == fruitType ? 1.0 : 0.0;
        }
        Map<CarnivalFruitType, Double> dist = this.cellProbabilities.get(cell);
        Double prob = dist != null ? dist.get(fruitType) : null;
        return prob != null ? prob : 0.0;
    }

    public double getBombProbability(int cell) {
        return this.getCellProbability(cell, CarnivalFruitType.BOMB);
    }

    public double getRumProbability(int cell) {
        return this.getCellProbability(cell, CarnivalFruitType.RUM);
    }

    public Map<CarnivalFruitType, Double> getCellDistribution(int cell) {
        if (this.knownTypes[cell] != null) {
            return MapsKt.mapOf(TuplesKt.to(this.knownTypes[cell], 1.0));
        }
        Map<CarnivalFruitType, Double> dist = this.cellProbabilities.get(cell);
        return dist != null ? dist : MapsKt.emptyMap();
    }

    public double computeExpectedImmediateValue(int cell) {
        double sum = 0.0;
        for (Entry<CarnivalFruitType, Double> entry : this.getCellDistribution(cell).entrySet()) {
            sum += entry.getValue() * this.computeTileValueAtCell(entry.getKey(), cell);
        }
        return sum;
    }

    private double computeTileValueAtCell(CarnivalFruitType fruitType, int cell) {
        int ord = fruitType.ordinal();
        double value = this.baseFruitValues[ord] + (this.scoreMultiplier - 1.0) * this.multiplierFruitBonuses[ord];
        if (fruitType != CarnivalFruitType.WATERMELON) {
            return value;
        }
        Pair<Double, Double> adjStats = this.computeAdjacentFruitStats(cell);
        double avgAdjValue = adjStats.getSecond() > 0.0
            ? adjStats.getFirst() / adjStats.getSecond()
            : this.computeGlobalAverageFruitValue();
        return value + 0.5 * avgAdjValue;
    }

    public Pair<Double, Double> computeAdjacentFruitStats(int cell) {
        double weightedValue = 0.0;
        double fruitProbSum = 0.0;
        for (int neighbor : FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[cell]) {
            if (!this.diggableMask[neighbor]) {
                continue;
            }
            for (Entry<CarnivalFruitType, Double> entry : this.getCellDistribution(neighbor).entrySet()) {
                CarnivalFruitType key = entry.getKey();
                if (key.isEnabled()) {
                    double prob = entry.getValue();
                    weightedValue += prob * this.baseFruitValues[key.ordinal()];
                    fruitProbSum += prob;
                }
            }
        }
        return TuplesKt.to(weightedValue, fruitProbSum);
    }

    private double computeGlobalAverageFruitValue() {
        int totalRemaining = 0;
        double weightedSum = 0.0;
        for (Object entryObj : CarnivalFruitType.getEntries()) {
            CarnivalFruitType fruitType = (CarnivalFruitType) entryObj;
            if (fruitType.isEnabled()) {
                int remaining = fruitType.getCountPrimary() - this.countKnownOccurrences(fruitType);
                totalRemaining += remaining;
                weightedSum += this.computeBaseFruitValue(fruitType) * remaining;
            }
        }
        return totalRemaining < 1 ? 0.0 : weightedSum / totalRemaining;
    }

    public double computeHazardPenaltyWeight() {
        double maxSafeExpected = 0.0;
        for (Integer cell : this.diggableCells) {
            if (this.getBombProbability(cell) < 0.05 && this.getRumProbability(cell) < 0.05) {
                maxSafeExpected = Math.max(maxSafeExpected, this.computeExpectedImmediateValue(cell));
            }
        }
        if (maxSafeExpected <= 0.0 || Double.isNaN(maxSafeExpected)) {
            return this.computeGlobalAverageFruitValue();
        }
        return maxSafeExpected;
    }

    public double evaluateCellHeuristic(int cell, double hazardWeight) {
        double hazardPenalty = (this.getBombProbability(cell) + this.getRumProbability(cell)) * hazardWeight;
        if (!this.coconutShieldActive) {
            hazardPenalty += this.getBombProbability(cell) * 0.1 * this.computeAdjacentFruitStats(cell).getFirst();
        }
        double multiplierBonus = (this.getCellProbability(cell, CarnivalFruitType.POMEGRANATE)
            - this.getCellProbability(cell, CarnivalFruitType.DURIAN)) * 0.5 * hazardWeight;
        return this.computeExpectedImmediateValue(cell)
            - hazardPenalty
            + multiplierBonus
            + this.computeInformationGainBonus(cell);
    }

    public double computeInformationGainBonus(int cell) {
        int unknownNeighborCount = 0;
        for (int neighbor : FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[cell]) {
            if (this.diggableUnknownSet.contains(neighbor)) {
                unknownNeighborCount++;
            }
        }
        return (double) unknownNeighborCount * 15.0 * (double) this.remainingDigs / 15.0;
    }

    public FruitDiggingRecommendation solveBestDig(Integer preferredCell) {
        if (this.diggableCells.isEmpty()) {
            return null;
        }
        double hazardWeight = this.computeHazardPenaltyWeight();
        int selectedCell = this.sampledBoards.isEmpty()
            ? this.selectHeuristicFallbackCell(preferredCell, hazardWeight)
            : new FruitDiggingRolloutEvaluator(this).selectBestCellByRollout(preferredCell, hazardWeight);

        return new FruitDiggingRecommendation(
            selectedCell / 7,
            selectedCell % 7,
            this.selectDowsingMode(selectedCell),
            this.getBombProbability(selectedCell),
            this.getRumProbability(selectedCell),
            this.computeExpectedImmediateValue(selectedCell),
            this.sampleCount
        );
    }

    private int selectHeuristicFallbackCell(Integer preferredCell, double hazardWeight) {
        int selectedCell = this.diggableCells.get(0);
        double bestScore = this.evaluateCellHeuristic(selectedCell, hazardWeight);
        for (int i = 1; i < this.diggableCells.size(); i++) {
            int candidate = this.diggableCells.get(i);
            double score = this.evaluateCellHeuristic(candidate, hazardWeight);
            if (Double.compare(bestScore, score) < 0) {
                selectedCell = candidate;
                bestScore = score;
            }
        }

        if (preferredCell != null && this.diggableCells.contains(preferredCell)) {
            double stickyScore = this.evaluateCellHeuristic(preferredCell, hazardWeight);
            if (bestScore - stickyScore < 60.0) {
                selectedCell = preferredCell;
            }
        }

        if (this.scoreMultiplier < 1.0 && this.remainingDigs >= 2) {
            Integer lowHazardMin = this.findLowestEvLowHazardCell();
            if (lowHazardMin != null) {
                selectedCell = lowHazardMin;
            }
        }
        return selectedCell;
    }

    private Integer findLowestEvLowHazardCell() {
        Integer bestCell = null;
        double minEv = Double.POSITIVE_INFINITY;
        for (Integer cell : this.diggableCells) {
            if (this.getBombProbability(cell) < 0.15 && this.getRumProbability(cell) < 0.15) {
                double ev = this.computeExpectedImmediateValue(cell);
                if (bestCell == null || Double.compare(minEv, ev) > 0) {
                    bestCell = cell;
                    minEv = ev;
                }
            }
        }
        return bestCell;
    }

    private FruitDiggingTileType selectDowsingMode(int cell) {
        double highValueExpected = 0.0;
        for (int neighbor : FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[cell]) {
            if (this.diggableUnknownSet.contains(neighbor)) {
                double dragonScore = this.getCellProbability(neighbor, CarnivalFruitType.DRAGONFRUIT)
                    * CarnivalFruitType.DRAGONFRUIT.getCount();
                double durianScore = this.getCellProbability(neighbor, CarnivalFruitType.DURIAN)
                    * CarnivalFruitType.DURIAN.getCount();
                highValueExpected += durianScore + dragonScore;
            }
        }
        if (highValueExpected >= 100.0) {
            return FruitDiggingTileType.TREASURE;
        }
        if (this.computeAdjacentFruitStats(cell).getSecond() >= 0.25) {
            return FruitDiggingTileType.ANCHOR;
        }
        return FruitDiggingTileType.MINES;
    }

    public record TileTypeGrouping(Iterable<CarnivalFruitType> source) implements Grouping<CarnivalFruitType, CarnivalFruitType> {
        public Iterable<CarnivalFruitType> getSource() {
            return this.source;
        }

        @Override
        public Iterator<CarnivalFruitType> sourceIterator() {
            return this.source.iterator();
        }

        @Override
        public CarnivalFruitType keyOf(CarnivalFruitType element) {
            return element;
        }
    }
}
