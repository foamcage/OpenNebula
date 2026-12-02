package zip.nebula.client.feature.carnival;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;

@StabilityInferred(parameters = 1)
public final class FruitDiggingSolver {
    public static final FruitDiggingSolver INSTANCE = new FruitDiggingSolver();
    public static final int[][] NEIGHBORS_7X7;

    static {
        int[][] neighbors = new int[49][];
        for (int cell = 0; cell < 49; cell++) {
            int row = cell / 7;
            int col = cell % 7;
            List<Integer> adj = new ArrayList<>(8);
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = row + dr;
                    int nc = col + dc;
                    if ((dr != 0 || dc != 0) && nr >= 0 && nr < 7 && nc >= 0 && nc < 7) {
                        adj.add(nr * 7 + nc);
                    }
                }
            }
            neighbors[cell] = CollectionsKt.toIntArray(adj);
        }
        NEIGHBORS_7X7 = neighbors;
    }

    public final int[][] getNEIGHBORS_7X7() {
        return NEIGHBORS_7X7;
    }

    public final FruitDiggingRecommendation recommendNextDig(
        List cellObservations,
        int digsUsed,
        double scoreMultiplier,
        boolean coconutShieldActive,
        Integer preferredCell,
        Function1 progressCallback
    ) {
        return new FruitDiggingSession(
            cellObservations,
            digsUsed,
            scoreMultiplier,
            coconutShieldActive,
            progressCallback
        ).solveBestDig(preferredCell);
    }

    public final int[] computeFruitOrderRanks(int applesBeforeClue, int cherriesBeforeClue) {
        int size = CarnivalFruitType.getEntries().size();
        int[] ranks = new int[size];
        for (int i = 0; i < size; i++) {
            CarnivalFruitType fruitType = (CarnivalFruitType) CarnivalFruitType.getEntries().get(i);
            ranks[i] = switch (fruitType) {
                case APPLE -> RangesKt.coerceAtLeast(applesBeforeClue, 1) * 100;
                case CHERRY -> cherriesBeforeClue == 0 ? 200 : 500;
                default -> fruitType.getCount();
            };
        }
        return ranks;
    }

    public static final int[] accessComputeFruitOrderRanks(
        FruitDiggingSolver solver, int applesBeforeClue, int cherriesBeforeClue
    ) {
        return solver.computeFruitOrderRanks(applesBeforeClue, cherriesBeforeClue);
    }

    public interface BoardConstraint {
        String getRuleName();

        int[] getCellIndices();

        boolean matchesBoard(CarnivalFruitType[] assignment, int[] localCellIndices);
    }

    public record SafeCellConstraint(String label, int[] cells) implements BoardConstraint {
        public SafeCellConstraint(String label, int cellIndex) {
            this(label, new int[]{cellIndex});
        }

        @Override
        public String getRuleName() {
            return this.label;
        }

        @Override
        public int[] getCellIndices() {
            return this.cells;
        }

        @Override
        public boolean matchesBoard(CarnivalFruitType[] assignment, int[] localCellIndices) {
            return assignment[localCellIndices[0]] != CarnivalFruitType.BOMB;
        }
    }

    public record NoFruitInAreaConstraint(String label, int[] cells) implements BoardConstraint {
        @Override
        public String getRuleName() {
            return this.label;
        }

        @Override
        public int[] getCellIndices() {
            return this.cells;
        }

        @Override
        public boolean matchesBoard(CarnivalFruitType[] assignment, int[] localCellIndices) {
            for (int localIdx : localCellIndices) {
                if (assignment[localIdx].isEnabled()) {
                    return false;
                }
            }
            return true;
        }
    }

    public record FruitRankBoundConstraint(
        String label,
        int[] cells,
        CarnivalFruitType targetFruit,
        boolean isLowerBound,
        boolean satisfiedWithoutMatch,
        int[] fruitRanks
    ) implements BoardConstraint {
        public FruitRankBoundConstraint(
            String label,
            int[] cells,
            CarnivalFruitType targetFruit,
            boolean isLowerBound,
            boolean satisfiedWithoutMatch,
            int applesBeforeClue,
            int cherriesBeforeClue
        ) {
            this(
                label,
                cells,
                targetFruit,
                isLowerBound,
                satisfiedWithoutMatch,
                INSTANCE.computeFruitOrderRanks(applesBeforeClue, cherriesBeforeClue)
            );
        }

        @Override
        public String getRuleName() {
            return this.label;
        }

        @Override
        public int[] getCellIndices() {
            return this.cells;
        }

        public CarnivalFruitType getTargetFruit() {
            return this.targetFruit;
        }

        public boolean getSatisfiedWithoutMatch() {
            return this.satisfiedWithoutMatch;
        }

        public int[] getFruitRanks() {
            return this.fruitRanks;
        }

        @Override
        public boolean matchesBoard(CarnivalFruitType[] assignment, int[] localCellIndices) {
            boolean matchedTarget = this.satisfiedWithoutMatch;
            int boundRank = this.fruitRanks[this.targetFruit.ordinal()];
            for (int localIdx : localCellIndices) {
                CarnivalFruitType fruit = assignment[localIdx];
                if (!fruit.isEnabled()) {
                    continue;
                }
                int rank = this.fruitRanks[fruit.ordinal()];
                if (this.isLowerBound && rank < boundRank) {
                    return false;
                }
                if (!this.isLowerBound && rank > boundRank) {
                    return false;
                }
                if (fruit == this.targetFruit) {
                    matchedTarget = true;
                }
            }
            return matchedTarget;
        }
    }

    public record BombCountConstraint(String label, int[] cells, int expectedBombs) implements BoardConstraint {
        @Override
        public String getRuleName() {
            return this.label;
        }

        @Override
        public int[] getCellIndices() {
            return this.cells;
        }

        public int getExpectedBombs() {
            return this.expectedBombs;
        }

        @Override
        public boolean matchesBoard(CarnivalFruitType[] assignment, int[] localCellIndices) {
            int count = 0;
            for (int localIdx : localCellIndices) {
                if (assignment[localIdx] == CarnivalFruitType.BOMB) {
                    count++;
                }
            }
            return count == this.expectedBombs;
        }
    }

    public static final class BoardSampler {
        public final List<Integer> unknownCells;
        public final BoardConstraint[] constraints;
        public final CarnivalFruitType[] assignment;
        public final int[][] constraintLocalCells;
        public final int[][] cellToConstraints;
        public final boolean[] violatedConstraints;
        public final int[] affectedConstraints;
        public final int[] affectedStamp;
        public int affectedCount;
        public int stampGeneration;
        public final int[][] typeCounts;
        public final ArrayList<CarnivalFruitType[]> sampledBoards;
        public int totalSamples;

        public BoardSampler(List<Integer> unknownCells, List<CarnivalFruitType> remainingPool, List<BoardConstraint> constraintList) {
            this.unknownCells = unknownCells;
            this.constraints = constraintList.toArray(new BoardConstraint[0]);
            this.assignment = remainingPool.toArray(new CarnivalFruitType[0]);
            this.violatedConstraints = new boolean[constraintList.size()];
            this.affectedConstraints = new int[constraintList.size()];
            this.affectedStamp = new int[constraintList.size()];

            int unknownCount = unknownCells.size();
            int fruitTypeCount = CarnivalFruitType.getEntries().size();
            this.typeCounts = new int[unknownCount][fruitTypeCount];
            this.sampledBoards = new ArrayList<>();
            this.constraintLocalCells = buildConstraintLocalCells(unknownCells, constraintList);
            this.cellToConstraints = buildCellToConstraints(unknownCount, this.constraintLocalCells);
        }

        private static int[][] buildConstraintLocalCells(List<Integer> unknownCells, List<BoardConstraint> constraintList) {
            int[] boardToLocal = new int[49];
            Arrays.fill(boardToLocal, -1);
            for (int localIdx = 0; localIdx < unknownCells.size(); localIdx++) {
                boardToLocal[unknownCells.get(localIdx)] = localIdx;
            }

            int[][] localCells = new int[constraintList.size()][];
            for (int cIdx = 0; cIdx < constraintList.size(); cIdx++) {
                int[] rawCells = constraintList.get(cIdx).getCellIndices();
                List<Integer> mapped = new ArrayList<>(rawCells.length);
                for (int boardCell : rawCells) {
                    int local = boardToLocal[boardCell];
                    if (local >= 0) {
                        mapped.add(local);
                    }
                }
                localCells[cIdx] = CollectionsKt.toIntArray(mapped);
            }
            return localCells;
        }

        private static int[][] buildCellToConstraints(int unknownCount, int[][] constraintLocalCells) {
            List<List<Integer>> lists = new ArrayList<>(unknownCount);
            for (int i = 0; i < unknownCount; i++) {
                lists.add(new ArrayList<>());
            }
            for (int cIdx = 0; cIdx < constraintLocalCells.length; cIdx++) {
                for (int localCell : constraintLocalCells[cIdx]) {
                    lists.get(localCell).add(cIdx);
                }
            }
            int[][] result = new int[unknownCount][];
            for (int i = 0; i < unknownCount; i++) {
                result[i] = CollectionsKt.toIntArray(lists.get(i));
            }
            return result;
        }

        public final ArrayList<CarnivalFruitType[]> getSampledBoards() {
            return this.sampledBoards;
        }

        public final int getTotalSamples() {
            return this.totalSamples;
        }

        private boolean isConstraintSatisfied(int constraintIdx) {
            return this.constraints[constraintIdx].matchesBoard(this.assignment, this.constraintLocalCells[constraintIdx]);
        }

        private void swapAssignment(int firstIdx, int secondIdx) {
            CarnivalFruitType temp = this.assignment[firstIdx];
            this.assignment[firstIdx] = this.assignment[secondIdx];
            this.assignment[secondIdx] = temp;
        }

        private void collectAffectedConstraints(int firstCell, int secondCell) {
            this.stampGeneration++;
            this.affectedCount = 0;
            for (int cIdx : this.cellToConstraints[firstCell]) {
                this.affectedStamp[cIdx] = this.stampGeneration;
                this.affectedConstraints[this.affectedCount++] = cIdx;
            }
            for (int cIdx : this.cellToConstraints[secondCell]) {
                if (this.affectedStamp[cIdx] != this.stampGeneration) {
                    this.affectedConstraints[this.affectedCount++] = cIdx;
                }
            }
        }

        private boolean findInitialFeasibleBoard() {
            ArraysKt.shuffle(this.assignment, Random.Default);
            int violationCount = 0;
            for (int cIdx = 0; cIdx < this.constraints.length; cIdx++) {
                boolean violated = !this.isConstraintSatisfied(cIdx);
                this.violatedConstraints[cIdx] = violated;
                if (violated) {
                    violationCount++;
                }
            }

            int attempts = 0;
            while (violationCount > 0 && attempts++ < 20000) {
                int firstCell = this.pickCandidateSwapCell();
                int secondCell = Random.Default.nextInt(this.assignment.length);
                if (this.assignment[firstCell] != this.assignment[secondCell]) {
                    violationCount += this.tryRepairSwap(firstCell, secondCell);
                }
            }
            return violationCount == 0;
        }

        private int pickCandidateSwapCell() {
            if (Random.Default.nextDouble() < 0.8) {
                int cIdx = Random.Default.nextInt(this.constraints.length);
                while (!this.violatedConstraints[cIdx] || this.constraintLocalCells[cIdx].length == 0) {
                    cIdx = (cIdx + 1) % this.constraints.length;
                }
                int[] cells = this.constraintLocalCells[cIdx];
                return cells[Random.Default.nextInt(cells.length)];
            }
            return Random.Default.nextInt(this.assignment.length);
        }

        private int tryRepairSwap(int firstCell, int secondCell) {
            this.collectAffectedConstraints(firstCell, secondCell);
            int beforeViolations = 0;
            for (int i = 0; i < this.affectedCount; i++) {
                if (this.violatedConstraints[this.affectedConstraints[i]]) {
                    beforeViolations++;
                }
            }

            this.swapAssignment(firstCell, secondCell);
            int afterViolations = 0;
            for (int i = 0; i < this.affectedCount; i++) {
                if (!this.isConstraintSatisfied(this.affectedConstraints[i])) {
                    afterViolations++;
                }
            }

            if (afterViolations > beforeViolations && Random.Default.nextDouble() >= 0.02) {
                this.swapAssignment(firstCell, secondCell);
                return 0;
            }
            for (int i = 0; i < this.affectedCount; i++) {
                int cIdx = this.affectedConstraints[i];
                this.violatedConstraints[cIdx] = !this.isConstraintSatisfied(cIdx);
            }
            return afterViolations - beforeViolations;
        }

        private void runMcmcSteps(int steps, boolean recordSamples) {
            for (int step = 1; step <= steps; step++) {
                int firstCell = Random.Default.nextInt(this.assignment.length);
                int secondCell = Random.Default.nextInt(this.assignment.length);
                if (this.assignment[firstCell] != this.assignment[secondCell]) {
                    this.tryValidMcmcSwap(firstCell, secondCell);
                }
                if (recordSamples && step % 15 == 0) {
                    this.recordCurrentAssignmentSample();
                }
            }
        }

        private void tryValidMcmcSwap(int firstCell, int secondCell) {
            this.collectAffectedConstraints(firstCell, secondCell);
            this.swapAssignment(firstCell, secondCell);
            for (int i = 0; i < this.affectedCount; i++) {
                if (!this.isConstraintSatisfied(this.affectedConstraints[i])) {
                    this.swapAssignment(firstCell, secondCell);
                    return;
                }
            }
        }

        private void recordCurrentAssignmentSample() {
            for (int i = 0; i < this.assignment.length; i++) {
                this.typeCounts[i][this.assignment[i].ordinal()]++;
            }
            this.totalSamples++;
            if (this.totalSamples % 20 == 0) {
                this.sampledBoards.add(Arrays.copyOf(this.assignment, this.assignment.length));
            }
        }

        public final Map<Integer, Map<CarnivalFruitType, Double>> sampleCellProbabilities() {
            for (int run = 1; run < 25; run++) {
                if (this.findInitialFeasibleBoard()) {
                    this.runMcmcSteps(1500, false);
                    this.runMcmcSteps(1500, true);
                } else if (run > 2 && this.totalSamples == 0) {
                    return null;
                }
            }
            if (this.totalSamples == 0) {
                return null;
            }

            int mapCap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(this.unknownCells.size()), 16);
            Map<Integer, Map<CarnivalFruitType, Double>> result = new LinkedHashMap<>(mapCap);
            for (Object item : CollectionsKt.withIndex(this.unknownCells)) {
                IndexedValue indexed = (IndexedValue) item;
                int localIdx = indexed.component1();
                int cellIdx = ((Number) indexed.component2()).intValue();
                result.put(cellIdx, this.buildCellDistribution(localIdx));
            }
            return result;
        }

        private Map<CarnivalFruitType, Double> buildCellDistribution(int localIdx) {
            List<CarnivalFruitType> present = new ArrayList<>();
            for (Object entryObj : CarnivalFruitType.getEntries()) {
                CarnivalFruitType fruitType = (CarnivalFruitType) entryObj;
                if (this.typeCounts[localIdx][fruitType.ordinal()] > 0) {
                    present.add(fruitType);
                }
            }
            int distCap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(present.size()), 16);
            Map<CarnivalFruitType, Double> distribution = new LinkedHashMap<>(distCap);
            for (CarnivalFruitType fruitType : present) {
                double prob = (double) this.typeCounts[localIdx][fruitType.ordinal()] / (double) this.totalSamples;
                distribution.put(fruitType, prob);
            }
            return distribution;
        }
    }

    @StabilityInferred(parameters = 0)
    public record FruitDiggingCell(
        CarnivalFruitType revealedFruit,
        boolean hasRumbleHint,
        boolean isDug,
        Integer distanceHint,
        CarnivalFruitType primaryHintFruit,
        CarnivalFruitType secondaryHintFruit,
        boolean isBombWarning,
        int[] relatedCellIndices,
        int row,
        int column,
        boolean isClueCell
    ) {
        @JvmField
        public static final int COMPOSE_STABILITY = 8;

        public CarnivalFruitType getRevealedFruit() {
            return this.revealedFruit;
        }

        public Integer getDistanceHint() {
            return this.distanceHint;
        }

        public CarnivalFruitType getPrimaryHintFruit() {
            return this.primaryHintFruit;
        }

        public CarnivalFruitType getSecondaryHintFruit() {
            return this.secondaryHintFruit;
        }

        public boolean isBombWarning() {
            return this.isBombWarning;
        }

        public int[] getRelatedCellIndices() {
            return this.relatedCellIndices;
        }

        public int getRow() {
            return this.row;
        }

        public int getColumn() {
            return this.column;
        }

        public boolean isClueCell() {
            return this.isClueCell;
        }
    }
}
