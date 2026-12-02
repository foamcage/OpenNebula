package zip.nebula.client.feature.carnival;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.random.RandomKt;
import kotlin.ranges.RangesKt;

@StabilityInferred(parameters = 1)
public final class FruitDiggingSolver {
   public static final FruitDiggingSolver INSTANCE = new FruitDiggingSolver();
   public static final int[][] NEIGHBORS_7X7;

   public final int[][] getNEIGHBORS_7X7() {
      return NEIGHBORS_7X7;
   }

   public final FruitDiggingRecommendation recommendNextDig(List list, int idx, double doubleVal, boolean flag,
         Integer intVal, Function1 callback) {
      return new FruitDiggingSolver.SolverSession(list, idx, doubleVal, flag, callback).solveBestDig(intVal);
   }

   private final int[] computeFruitOrderRanks(int idx, int index) {
      int size = CarnivalFruitType.getEntries().size();
      int[] ranks = new int[size];

      for (int i = 0; i < size; i++) {
         CarnivalFruitType fruitType = (CarnivalFruitType) CarnivalFruitType.getEntries().get(i);
         int rankValue;
         switch (fruitType) {
            case APPLE:
               rankValue = RangesKt.coerceAtLeast(idx, 1) * 100;
               break;
            case CHERRY:
               rankValue = index == 0 ? 200 : 500;
               break;
            default:
               rankValue = fruitType.getCount();
               break;
         }

         ranks[i] = rankValue;
      }

      return ranks;
   }

   public static final int[] accessComputeFruitOrderRanks(FruitDiggingSolver fruitDiggingSolver, int idx, int idx2) {
      return fruitDiggingSolver.computeFruitOrderRanks(idx, idx2);
   }

   static {
      int idx = 0;

      int[][] idxsArr;
      for (idxsArr = new int[49][]; idx < 49; idx++) {
         int idx2 = idx / 7;
         int idx3 = idx % 7;
         List listBuilder = CollectionsKt.createListBuilder();
         List list = listBuilder;

         for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
               int idx4 = idx2 + i;
               int idx5 = idx3 + j;
               if ((i != 0 || j != 0) && ((0 <= idx4) && (idx4 < 7)) && ((0 <= idx5) && (idx5 < 7))) {
                  list.add(idx4 * 7 + idx5);
               }
            }
         }

         idxsArr[idx] = CollectionsKt.toIntArray(CollectionsKt.build(listBuilder));
      }

      NEIGHBORS_7X7 = idxsArr;
   }

   public static final class SafeCellConstraint extends FruitDiggingSolver.BoardConstraint {
      public SafeCellConstraint(String str, int idx) {
         int[] idxs = new int[] { idx };
         super(str, idxs, null);
      }

      @Override
      public boolean matchesBoard(CarnivalFruitType[] carnivalFruitTypes, int[] idxs) {
         return carnivalFruitTypes[idxs[0]] != CarnivalFruitType.BOMB;
      }
   }

   public static final class BoardSampler {
      public final List unknownCells;
      public final FruitDiggingSolver.BoardConstraint[] constraints;
      public final CarnivalFruitType[] assignment;
      public final int[][] constraintLocalCells;
      public final int[][] cellToConstraints;
      public final boolean[] violatedConstraints;
      public final int[] affectedConstraints;
      public final int[] affectedStamp;
      public int affectedCount;
      public int stampGeneration;
      public final int[][] typeCounts;
      public final ArrayList sampledBoards;
      public int totalSamples;

      public BoardSampler(List unknownCells2, List list, List list2) {
         int[][] idxsArr = null;
         int[][] idxsArr2 = null;
         this.unknownCells = unknownCells2;
         
         Collection collection = list2;
         int idx = 0;
         this.constraints = (FruitDiggingSolver.BoardConstraint[]) collection
               .toArray(new FruitDiggingSolver.BoardConstraint[0]);
         collection = list;
         idx = 0;
         this.assignment = (CarnivalFruitType[]) collection.toArray(new CarnivalFruitType[0]);
         this.violatedConstraints = new boolean[list2.size()];
         this.affectedConstraints = new int[list2.size()];
         this.affectedStamp = new int[list2.size()];
         int idx2 = 0;
         idx = this.unknownCells.size();

         int[][] idxsArr3;
         for (idxsArr3 = new int[idx][]; idx2 < idx; idx2++) {
            idxsArr3[idx2] = new int[CarnivalFruitType.getEntries().size()];
         }

         this.typeCounts = idxsArr3;
         this.sampledBoards = new ArrayList();
         int[] idxs = new int[49];
         for (idx = 0; idx < 49; idx++) {
            idxs[idx] = -1;
         }
         Iterable unknownCells3 = this.unknownCells;
         int idx3 = 0;

         for (Object item : unknownCells3) {
            int idx4 = idx3++;
            if (idx4 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            int idx5 = ((Number) item).intValue();
            idxs[idx5] = idx4;
         }

         idx = 0;
         int count = list2.size();

         for (idxsArr = new int[count][]; idx < count; idx++) {
            int[] cellIndices = ((FruitDiggingSolver.BoardConstraint) list2.get(idx)).getCellIndices();
            boolean flag = false;
            int[] idxs2 = cellIndices;
            Collection list3 = new ArrayList(cellIndices.length);
            boolean flag2 = false;
            int idx6 = 0;

            for (int i = cellIndices.length; idx6 < i; idx6++) {
               int idx7 = idxs2[idx6];
               list3.add(idxs[idx7]);
            }

            List list4 = (List) list3;
            Iterable iterable = list4;
            flag = false;
            list3 = new ArrayList();
            flag2 = false;

            for (Object item2 : iterable) {
               int idx8 = ((Number) item2).intValue();
               if (idx8 >= 0) {
                  list3.add(item2);
               }
            }

            list4 = (List) list3;
            idxsArr[idx] = CollectionsKt.toIntArray(list4);
         }

         this.constraintLocalCells = idxsArr;
         int idx9 = 0;
         idx3 = this.unknownCells.size();

         ArrayList[] lists;
         for (lists = new ArrayList[idx3]; idx9 < idx3; idx9++) {
            lists[idx9] = new ArrayList();
         }

         ArrayList[] lists2 = lists;
         Object[] constraintLocalCells2 = (Object[]) this.constraintLocalCells;
         int idx10 = 0;
         int idx11 = 0;
         int idx12 = 0;

         for (int j = constraintLocalCells2.length; idx12 < j; idx12++) {
            Object obj = constraintLocalCells2[idx12];
            int idx13 = idx11++;
            int[] idxs3 = (int[]) obj;
            int idx14 = idx13;
            int[] idxs4 = idxs3;
            int idx15 = 0;

            for (int k = idxs3.length; idx15 < k; idx15++) {
               int idx16 = idxs4[idx15];
               lists2[idx16].add(idx14);
            }
         }

         int idx17 = 0;
         idx10 = this.unknownCells.size();

         for (idxsArr2 = new int[idx10][]; idx17 < idx10; idx17++) {
            idxsArr2[idx17] = CollectionsKt.toIntArray(lists2[idx17]);
         }

         this.cellToConstraints = idxsArr2;
      }

      public final ArrayList getSampledBoards() {
         return this.sampledBoards;
      }

      public final int getTotalSamples() {
         return this.totalSamples;
      }

      private final boolean isConstraintSatisfied(int idx) {
         return this.constraints[idx].matchesBoard(this.assignment, this.constraintLocalCells[idx]);
      }

      private final void swapAssignment(int idx, int idx2) {
         CarnivalFruitType carnivalFruitType = this.assignment[idx];
         this.assignment[idx] = this.assignment[idx2];
         this.assignment[idx2] = carnivalFruitType;
      }

      private final void collectAffectedConstraints(int idx, int idx2) {
         
         int idx3 = this.stampGeneration++;
         this.affectedCount = 0;
         int[] idxs = this.cellToConstraints[idx];
         int idx4 = 0;

         for (int i = idxs.length; idx4 < i; idx4++) {
            int idx5 = idxs[idx4];
            this.affectedStamp[idx5] = this.stampGeneration;
            int[] affectedConstraints2 = this.affectedConstraints;
            int idx6 = this.affectedCount++;
            affectedConstraints2[idx6] = idx5;
         }

         int[] idxs2 = this.cellToConstraints[idx2];
         idx4 = 0;

         for (int j = idxs2.length; idx4 < j; idx4++) {
            int idx7 = idxs2[idx4];
            if (this.affectedStamp[idx7] != this.stampGeneration) {
               int[] affectedConstraints3 = this.affectedConstraints;
               int idx8 = this.affectedCount++;
               affectedConstraints3[idx8] = idx7;
            }
         }
      }

      private final boolean findInitialFeasibleBoard() {
         ArraysKt.shuffle(this.assignment, Random.Default);
         int idx = 0;
         int idx2 = 0;
         

         for (int i = this.constraints.length; idx2 < i; idx2++) {
            this.violatedConstraints[idx2] = !this.isConstraintSatisfied(idx2);
            if (this.violatedConstraints[idx2]) {
               idx++;
            }
         }

         idx2 = 0;

         while (idx > 0 && idx2++ < 20000) {
            int idx3 = Random.Default.nextInt(this.assignment.length);
            if (Random.Default.nextDouble() < 0.8) {
               int idx4 = Random.Default.nextInt(this.constraints.length);

               while (!this.violatedConstraints[idx4] || this.constraintLocalCells[idx4].length == 0) {
                  idx4 = (idx4 + 1) % this.constraints.length;
               }

               idx3 = this.constraintLocalCells[idx4][Random.Default.nextInt(this.constraintLocalCells[idx4].length)];
            }

            int idx5 = Random.Default.nextInt(this.assignment.length);
            if (this.assignment[idx3] != this.assignment[idx5]) {
               this.collectAffectedConstraints(idx3, idx5);
               int idx6 = 0;
               int idx7 = 0;

               for (int j = this.affectedCount; idx7 < j; idx7++) {
                  if (this.violatedConstraints[this.affectedConstraints[idx7]]) {
                     idx6++;
                  }
               }

               this.swapAssignment(idx3, idx5);
               idx7 = 0;
               int idx8 = 0;

               for (int k = this.affectedCount; idx8 < k; idx8++) {
                  if (!this.isConstraintSatisfied(this.affectedConstraints[idx8])) {
                     idx7++;
                  }
               }

               if (idx7 > idx6 && !(Random.Default.nextDouble() < 0.02)) {
                  this.swapAssignment(idx3, idx5);
               } else {
                  idx8 = 0;

                  for (int m = this.affectedCount; idx8 < m; idx8++) {
                     this.violatedConstraints[this.affectedConstraints[idx8]] = !this
                           .isConstraintSatisfied(this.affectedConstraints[idx8]);
                  }

                  idx += idx7 - idx6;
               }
            }
         }

         return idx == 0;
      }

      private final void runMcmcSteps(int idx, boolean flag) {
         
         int idx2 = 1;
         if (idx2 <= idx) {
            while (true) {
               int idx3 = Random.Default.nextInt(this.assignment.length);
               int idx4 = Random.Default.nextInt(this.assignment.length);
               if (this.assignment[idx3] != this.assignment[idx4]) {
                  this.collectAffectedConstraints(idx3, idx4);
                  this.swapAssignment(idx3, idx4);
                  int idx5 = 0;

                  for (int i = this.affectedCount; idx5 < i; idx5++) {
                     if (!this.isConstraintSatisfied(this.affectedConstraints[idx5])) {
                        this.swapAssignment(idx3, idx4);
                        break;
                     }
                  }
               }

               if (flag && idx2 % 15 == 0) {
                  int idx6 = 0;

                  for (int j = this.assignment.length; idx6 < j; idx6++) {
                     int[] idxs = this.typeCounts[idx6];
                     int idx7 = this.assignment[idx6].ordinal();
                     int idx8 = idxs[idx7]++;
                  }

                  idx6 = this.totalSamples++;
                  if (this.totalSamples % 20 == 0) {
                     this.sampledBoards.add(Arrays.copyOf((Object[]) this.assignment, this.assignment.length));
                  }
               }

               if (idx2 == idx) {
                  break;
               }

               idx2++;
            }
         }
      }

      public final Map sampleCellProbabilities() {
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

         Iterable indexedUnknowns = CollectionsKt.withIndex(this.unknownCells);
         int mapCap = RangesKt
               .coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(indexedUnknowns, 10)), 16);
         Map<Integer, Map<CarnivalFruitType, Double>> result = new LinkedHashMap<>(mapCap);

         for (Object item : indexedUnknowns) {
            IndexedValue indexed = (IndexedValue) item;
            int localIndex = indexed.component1();
            int cellIndex = ((Number) indexed.component2()).intValue();
            List<CarnivalFruitType> presentTypes = new ArrayList<>();

            for (Object entryObj : CarnivalFruitType.getEntries()) {
               CarnivalFruitType fruitType = (CarnivalFruitType) entryObj;
               if (this.typeCounts[localIndex][fruitType.ordinal()] > 0) {
                  presentTypes.add(fruitType);
               }
            }

            int distCap = RangesKt
                  .coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(presentTypes, 10)), 16);
            Map<CarnivalFruitType, Double> distribution = new LinkedHashMap<>(distCap);

            for (CarnivalFruitType fruitType : presentTypes) {
               double probability = (double) this.typeCounts[localIndex][fruitType.ordinal()]
                     / (double) this.totalSamples;
               distribution.put(fruitType, probability);
            }

            Pair<Integer, Map<CarnivalFruitType, Double>> pair = TuplesKt.to(cellIndex, distribution);
            result.put(pair.getFirst(), pair.getSecond());
         }

         return result;
      }
   }

   public static final class NoFruitInAreaConstraint extends FruitDiggingSolver.BoardConstraint {
      public NoFruitInAreaConstraint(String str, int[] idxs) {
         super(str, idxs, null);
      }

      @Override
      public boolean matchesBoard(CarnivalFruitType[] carnivalFruitTypes, int[] idxs) {
         
         int idx = 0;

         for (int i = idxs.length; idx < i; idx++) {
            int idx2 = idxs[idx];
            if (carnivalFruitTypes[idx2].isEnabled()) {
               return false;
            }
         }

         return true;
      }
   }

   public static final class FruitRankBoundConstraint extends FruitDiggingSolver.BoardConstraint {
      public final CarnivalFruitType targetFruit;
      public final boolean isLowerBound;
      public final boolean satisfiedWithoutMatch;
      public final int[] fruitRanks;

      public FruitRankBoundConstraint(String str, int[] idxs, CarnivalFruitType targetFruit2, boolean isLowerBound2,
            boolean satisfiedWithoutMatch2, int idx, int idx2) {
         super(str, idxs, null);
         this.targetFruit = targetFruit2;
         this.isLowerBound = isLowerBound2;
         this.satisfiedWithoutMatch = satisfiedWithoutMatch2;
         this.fruitRanks = FruitDiggingSolver.accessComputeFruitOrderRanks(FruitDiggingSolver.INSTANCE, idx, idx2);
      }

      @Override
      public boolean matchesBoard(CarnivalFruitType[] carnivalFruitTypes, int[] idxs) {
         
         boolean satisfiedWithoutMatch2 = this.satisfiedWithoutMatch;
         int idx = this.fruitRanks[this.targetFruit.ordinal()];
         int idx2 = 0;

         for (int i = idxs.length; idx2 < i; idx2++) {
            int idx3 = idxs[idx2];
            CarnivalFruitType carnivalFruitType = carnivalFruitTypes[idx3];
            if (carnivalFruitType.isEnabled()) {
               if (this.isLowerBound ? this.fruitRanks[carnivalFruitType.ordinal()] < idx
                     : this.fruitRanks[carnivalFruitType.ordinal()] > idx) {
                  return false;
               }

               if (carnivalFruitType == this.targetFruit) {
                  satisfiedWithoutMatch2 = true;
               }
            }
         }

         return satisfiedWithoutMatch2;
      }
   }

   public abstract static class BoardConstraint {
      public final String label;
      public final int[] cells;

      public BoardConstraint(String label2, int[] cells2) {
         this.label = label2;
         this.cells = cells2;
      }

      public final String getRuleName() {
         return this.label;
      }

      public final int[] getCellIndices() {
         return this.cells;
      }

      public abstract boolean matchesBoard(CarnivalFruitType[] carnivalFruitTypes, int[] idxs);

      public BoardConstraint(String str, int[] idxs, DefaultConstructorMarker defaultMarker) {
         this(str, idxs);
      }
   }

   public static final class SolverSession {
      public final List boardCells;
      public final int digsUsed;
      public final double scoreMultiplier;
      public final boolean coconutShieldActive;
      public final Function1 progressCallback;
      public final CarnivalFruitType[] knownTypes;
      public final boolean[] diggableMask;
      public final List diggableCells;
      public final List unknownCells;
      public final Set diggableUnknownSet;
      public final int applesCollected;
      public final int cherriesCollected;
      public final int remainingDigs;
      public int sampleCount;
      public List sampledBoards;
      public final int[] cellToUnknownIndex;
      public final Map cellProbabilities;
      public final double baseDigValue;
      public final double[] baseFruitValues;
      public final double[] multiplierFruitBonuses;
      public final double[][] probabilityMatrix;
      public final double[] hazardProbabilities;
      public final double[] staticExpectedPoints;
      public final int[] rolloutCandidateBuffer;
      public final double[] rolloutScoreBuffer;

      public SolverSession(List boardCells2, int digsUsed2, double scoreMultiplier2, boolean coconutShieldActive2,
            Function1 progressCallback2) {
         boolean[] flags = null;
         int[] idxs = null;
         double[] doubleVals = null;
         double[] doubleVals2 = null;
         double[][] doubleValsArr = null;
         double[] doubleVals3 = null;
         double[] doubleVals4 = null;
         
         super();
         this.boardCells = boardCells2;
         this.digsUsed = digsUsed2;
         this.scoreMultiplier = scoreMultiplier2;
         this.coconutShieldActive = coconutShieldActive2;
         this.progressCallback = progressCallback2;
         int idx = 0;

         CarnivalFruitType[] carnivalFruitTypes;
         for (carnivalFruitTypes = new CarnivalFruitType[49]; idx < 49; idx++) {
            carnivalFruitTypes[idx] = ((FruitDiggingSolver.FruitDiggingCell) this.boardCells.get(idx))
                  .getRevealedFruit();
         }

         this.knownTypes = carnivalFruitTypes;
         idx = 0;

         for (flags = new boolean[49]; idx < 49; idx++) {
            flags[idx] = ((FruitDiggingSolver.FruitDiggingCell) this.boardCells.get(idx)).hasRumbleHint();
         }

         this.diggableMask = flags;
         Iterable iterable = RangesKt.until(0, 49);
         Collection list = new ArrayList();
         boolean flag = false;

         for (Object item : iterable) {
            int idx2 = ((Number) item).intValue();
            if (this.diggableMask[idx2]) {
               list.add(item);
            }
         }

         this.diggableCells = (List) list;
         Iterable iterable2 = RangesKt.until(0, 49);
         list = new ArrayList();
         flag = false;

         for (Object item2 : iterable2) {
            int idx3 = ((Number) item2).intValue();
            if (this.knownTypes[idx3] == null) {
               list.add(item2);
            }
         }

         this.unknownCells = (List) list;
         Iterable unknownCells2 = this.unknownCells;
         list = new ArrayList();
         flag = false;

         for (Object item3 : unknownCells2) {
            int idx4 = ((Number) item3).intValue();
            if (this.diggableMask[idx4]) {
               list.add(item3);
            }
         }

         this.diggableUnknownSet = CollectionsKt.toSet((List) list);
         Iterable boardCells3 = this.boardCells;
         int idx5;
         if (boardCells3 instanceof Collection && ((Collection) boardCells3).isEmpty()) {
            idx5 = 0;
         } else {
            int idx6 = 0;

            for (Object item4 : boardCells3) {
               FruitDiggingSolver.FruitDiggingCell fruitDiggingCell = (FruitDiggingSolver.FruitDiggingCell) item4;
               if (fruitDiggingCell.isDug() && fruitDiggingCell.getRevealedFruit() == CarnivalFruitType.APPLE) {
                  if (++idx6 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            idx5 = idx6;
         }

         int idx7 = idx5;
         this.applesCollected = idx7;
         Iterable boardCells4 = this.boardCells;
         if (boardCells4 instanceof Collection && ((Collection) boardCells4).isEmpty()) {
            idx5 = 0;
         } else {
            int idx8 = 0;

            for (Object item5 : boardCells4) {
               FruitDiggingSolver.FruitDiggingCell fruitDiggingCell2 = (FruitDiggingSolver.FruitDiggingCell) item5;
               if (fruitDiggingCell2.isDug() && fruitDiggingCell2.getRevealedFruit() == CarnivalFruitType.CHERRY) {
                  if (++idx8 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            idx5 = idx8;
         }

         idx7 = idx5;
         this.cherriesCollected = idx7;
         this.remainingDigs = RangesKt.coerceAtLeast(15 - this.digsUsed, 1);
         this.sampledBoards = CollectionsKt.emptyList();
         idx = 0;

         for (idxs = new int[49]; idx < 49; idx++) {
            idxs[idx] = -1;
         }

         int[] idxs2 = idxs;
         int idx9 = 0;
         Iterable unknownCells3 = this.unknownCells;
         flag = false;
         int idx10 = 0;

         for (Object item6 : unknownCells3) {
            int idx11 = idx10++;
            if (idx11 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            int idx12 = ((Number) item6).intValue();
            idxs2[idx12] = idx11;
         }

         this.cellToUnknownIndex = idxs;
         this.cellProbabilities = this.computeCellProbabilities();
         this.baseDigValue = this.estimateBaseDigValue();
         idx = 0;
         int count = CarnivalFruitType.getEntries().size();

         for (doubleVals = new double[count]; idx < count; idx++) {
            doubleVals[idx] = this.computeBaseFruitValue((CarnivalFruitType) CarnivalFruitType.getEntries().get(idx));
         }

         this.baseFruitValues = doubleVals;
         idx = 0;
         int count2 = CarnivalFruitType.getEntries().size();

         for (doubleVals2 = new double[count2]; idx < count2; idx++) {
            doubleVals2[idx] = this
                  .computeMultiplierFruitBonus((CarnivalFruitType) CarnivalFruitType.getEntries().get(idx));
         }

         this.multiplierFruitBonuses = doubleVals2;
         idx = 0;

         for (doubleValsArr = new double[49][]; idx < 49; idx++) {
            double[] doubleVals5 = new double[CarnivalFruitType.getEntries().size()];
            double[] doubleVals6 = doubleVals5;

            for (Entry entry : ((Iterable<java.util.Map.Entry>) (this.getCellDistribution(idx).entrySet()))) {
               CarnivalFruitType key = (CarnivalFruitType) entry.getKey();
               double doubleVal = ((Number) entry.getValue()).doubleValue();
               doubleVals6[key.ordinal()] = doubleVal;
            }

            doubleValsArr[idx] = doubleVals5;
         }

         this.probabilityMatrix = doubleValsArr;
         idx = 0;

         for (doubleVals3 = new double[49]; idx < 49; idx++) {
            doubleVals3[idx] = this.probabilityMatrix[idx][CarnivalFruitType.BOMB.ordinal()]
                  + this.probabilityMatrix[idx][CarnivalFruitType.RUM.ordinal()];
         }

         this.hazardProbabilities = doubleVals3;
         idx = 0;

         for (doubleVals4 = new double[49]; idx < 49; idx++) {
            idx9 = idx;
            Iterable entries = CarnivalFruitType.getEntries();
            double doubleVal2 = 0.0;

            for (Object item7 : entries) {
               CarnivalFruitType carnivalFruitType = (CarnivalFruitType) item7;
               double doubleVal3 = carnivalFruitType != CarnivalFruitType.APPLE
                     && carnivalFruitType != CarnivalFruitType.CHERRY
                           ? this.probabilityMatrix[idx9][carnivalFruitType.ordinal()]
                                 * (double) carnivalFruitType.getCount()
                           : 0.0;
               doubleVal2 += doubleVal3;
            }

            doubleVals4[idx] = doubleVal2;
         }

         this.staticExpectedPoints = doubleVals4;
         this.rolloutCandidateBuffer = new int[49];
         this.rolloutScoreBuffer = new double[49];
      }

      private final List buildConstraints() {
         List builder = CollectionsKt.createListBuilder();

         for (Object entryObj : CarnivalFruitType.getEntries()) {
            CarnivalFruitType fruitType = (CarnivalFruitType) entryObj;
            int knownCount = 0;

            for (int i = 0; i < this.knownTypes.length; i++) {
               if (this.knownTypes[i] == fruitType) {
                  knownCount++;
               }
            }

            int remaining = RangesKt.coerceAtLeast(fruitType.getCountPrimary() - knownCount, 0);
            for (int i = 0; i < remaining; i++) {
               builder.add(fruitType);
            }
         }

         return CollectionsKt.build(builder);
      }

      private final List buildRemainingTilePool() {
         List builder = CollectionsKt.createListBuilder();

         for (int cellIdx = 0; cellIdx < 49; cellIdx++) {
            FruitDiggingSolver.FruitDiggingCell cell = (FruitDiggingSolver.FruitDiggingCell) this.boardCells
                  .get(cellIdx);
            int[] area = cell.getRelatedCellIndices();
            if (area == null) {
               area = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[cellIdx];
            }

            List<Integer> unknownAreaList = new ArrayList<>();
            for (int i = 0; i < area.length; i++) {
               int neighbor = area[i];
               if (this.knownTypes[neighbor] == null) {
                  unknownAreaList.add(neighbor);
               }
            }

            int[] unknownArea = CollectionsKt.toIntArray(unknownAreaList);
            String cellTag = "r" + (cellIdx / 7) + "c" + (cellIdx % 7);

            Integer nearbyBombs = cell.getDistanceHint();
            if (nearbyBombs != null) {
               int bombHint = nearbyBombs.intValue();
               int knownBombs = 0;
               for (int i = 0; i < area.length; i++) {
                  if (this.knownTypes[area[i]] == CarnivalFruitType.BOMB) {
                     knownBombs++;
                  }
               }

               builder.add(new FruitDiggingSolver.BombCountConstraint(bombHint + " Bombs round " + cellTag, unknownArea,
                     bombHint - knownBombs));
            }

            if (cell.isBombWarning()) {
               builder.add(new FruitDiggingSolver.NoFruitInAreaConstraint("no fruit round " + cellTag, unknownArea));
            }

            CarnivalFruitType highestFruit = cell.getPrimaryHintFruit();
            if (highestFruit != null) {
               boolean alreadyKnown = false;
               for (int i = 0; i < area.length; i++) {
                  if (this.knownTypes[area[i]] == highestFruit) {
                     alreadyKnown = true;
                  }
               }

               builder.add(
                     new FruitDiggingSolver.FruitRankBoundConstraint(
                           "highest " + highestFruit.getLabel() + " round " + cellTag,
                           unknownArea,
                           highestFruit,
                           false,
                           alreadyKnown,
                           cell.getRow(),
                           cell.getColumn()));
            }

            CarnivalFruitType lowestFruit = cell.getSecondaryHintFruit();
            if (lowestFruit != null) {
               boolean alreadyKnown = false;
               for (int i = 0; i < area.length; i++) {
                  if (this.knownTypes[area[i]] == lowestFruit) {
                     alreadyKnown = true;
                  }
               }

               builder.add(
                     new FruitDiggingSolver.FruitRankBoundConstraint(
                           "lowest " + lowestFruit.getLabel() + " round " + cellTag,
                           unknownArea,
                           lowestFruit,
                           true,
                           alreadyKnown,
                           cell.getRow(),
                           cell.getColumn()));
            }

            if (cell.isClueCell() && this.knownTypes[cellIdx] == null) {
               builder.add(new FruitDiggingSolver.SafeCellConstraint("blast took " + cellTag, cellIdx));
            }
         }

         return CollectionsKt.build(builder);
      }

      private final Map computeCellProbabilities() {
         if (this.unknownCells.isEmpty()) {
            return MapsKt.emptyMap();
         }

         List remainingPool = this.buildConstraints();
         Map typeCounts = GroupingKt.eachCount(new FruitDiggingSolver.SolverSession.TileTypeGrouping(remainingPool));
         Map<CarnivalFruitType, Double> baseRates = new LinkedHashMap<>(MapsKt.mapCapacity(typeCounts.size()));

         for (Object entryObj : typeCounts.entrySet()) {
            Entry entry = (Entry) entryObj;
            CarnivalFruitType fruitType = (CarnivalFruitType) entry.getKey();
            int count = ((Number) entry.getValue()).intValue();
            baseRates.put(fruitType, (double) count / (double) remainingPool.size());
         }

         if (remainingPool.size() != this.unknownCells.size()) {
            if (this.progressCallback != null) {
               this.progressCallback.invoke(this.unknownCells.size() + " unknown cells but " + remainingPool.size()
                     + " fruits left, using base rates");
            }

            int cap = RangesKt
                  .coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(this.unknownCells, 10)), 16);
            Map<Integer, Map<CarnivalFruitType, Double>> fallback = new LinkedHashMap<>(cap);
            for (Object cellObj : this.unknownCells) {
               fallback.put(((Number) cellObj).intValue(), baseRates);
            }
            return fallback;
         }

         List constraints = this.buildRemainingTilePool();
         FruitDiggingSolver.BoardSampler sampler = new FruitDiggingSolver.BoardSampler(this.unknownCells, remainingPool,
               constraints);
         Map sampledProbs = sampler.sampleCellProbabilities();

         if (sampledProbs == null && !constraints.isEmpty()) {
            for (int dropIndex = constraints.size() - 1; dropIndex >= 0; dropIndex--) {
               List<FruitDiggingSolver.BoardConstraint> reducedConstraints = new ArrayList<>();
               int idx = 0;
               for (Object constraintObj : constraints) {
                  if (idx < 0) {
                     CollectionsKt.throwIndexOverflow();
                  }
                  FruitDiggingSolver.BoardConstraint constraint = (FruitDiggingSolver.BoardConstraint) constraintObj;
                  if (idx != dropIndex) {
                     reducedConstraints.add(constraint);
                  }
                  idx++;
               }

               sampler = new FruitDiggingSolver.BoardSampler(this.unknownCells, remainingPool, reducedConstraints);
               sampledProbs = sampler.sampleCellProbabilities();
               if (sampledProbs != null) {
                  if (this.progressCallback != null) {
                     String droppedRule = ((FruitDiggingSolver.BoardConstraint) constraints.get(dropIndex))
                           .getRuleName();
                     this.progressCallback.invoke(
                           "No board fits the " + constraints.size() + " clues, left out \"" + droppedRule + "\"");
                  }
                  break;
               }
            }
         }

         if (sampledProbs != null) {
            this.sampleCount = sampler.getTotalSamples();
            this.sampledBoards = sampler.getSampledBoards();
            return sampledProbs;
         }

         if (this.progressCallback != null) {
            this.progressCallback.invoke("No board fits the " + constraints.size() + " clues, using base rates");
         }

         int cap = RangesKt
               .coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(this.unknownCells, 10)), 16);
         Map<Integer, Map<CarnivalFruitType, Double>> fallback = new LinkedHashMap<>(cap);
         for (Object cellObj : this.unknownCells) {
            fallback.put(((Number) cellObj).intValue(), baseRates);
         }
         return fallback;
      }

      private final double estimateBaseDigValue() {
         double confidentApples = 0.0;
         for (Object cellObj : this.diggableCells) {
            int cell = ((Number) cellObj).intValue();
            double appleProb = this.getCellProbability(cell, CarnivalFruitType.APPLE);
            if (appleProb >= 0.5) {
               confidentApples += appleProb;
            }
         }

         int remainingApples = CarnivalFruitType.APPLE.getCountPrimary() - this.applesCollected;
         double baselineApples = Math.max(confidentApples,
               Math.min((double) this.remainingDigs * 0.3, (double) remainingApples));
         double expectedNewApples = RangesKt.coerceIn(baselineApples, 1.0, (double) this.remainingDigs);
         return (triangularScore((double) this.applesCollected + expectedNewApples)
               - triangularScore((double) this.applesCollected)) / expectedNewApples;
      }

      private final double computeBaseFruitValue(CarnivalFruitType carnivalFruitType) {
         switch (carnivalFruitType) {
            case APPLE:
               return this.baseDigValue;
            case CHERRY:
               return 200.0 + 300.0 * (double) this.cherriesCollected;
            default:
               return (double) carnivalFruitType.getCount();
         }
      }

      private final double computeMultiplierFruitBonus(CarnivalFruitType carnivalFruitType) {
         switch (carnivalFruitType) {
            case APPLE:
               return 100.0 * (double) (this.applesCollected + 1);
            case CHERRY:
               return 200.0 + 300.0 * (double) this.cherriesCollected;
            default:
               return (double) carnivalFruitType.getCount();
         }
      }

      private final double getCellProbability(int idx, CarnivalFruitType carnivalFruitType) {
         if (this.knownTypes[idx] != null) {
            CarnivalFruitType carnivalFruitType2 = (this.knownTypes[idx]);
            return carnivalFruitType2 == carnivalFruitType ? 1.0 : 0.0;
         } else {
            Map map = (Map) this.cellProbabilities.get(idx);
            if (map != null) {
               Double doubleVal = (Double) map.get(carnivalFruitType);
               if (doubleVal != null) {
                  return doubleVal;
               }
            }

            return 0.0;
         }
      }

      private final double getBombProbability(int idx) {
         return this.getCellProbability(idx, CarnivalFruitType.BOMB);
      }

      private final double getRumProbability(int idx) {
         return this.getCellProbability(idx, CarnivalFruitType.RUM);
      }

      private final Map getCellDistribution(int idx) {
         if (this.knownTypes[idx] != null) {
            CarnivalFruitType carnivalFruitType = (this.knownTypes[idx]);
            Map map = MapsKt.mapOf(TuplesKt.to(carnivalFruitType, 1.0));
            if (map != null) {
               return map;
            }
         }

         Map map2 = (Map) this.cellProbabilities.get(idx);
         if (map2 == null) {
            map2 = MapsKt.emptyMap();
         }

         return map2;
      }

      private final double computeExpectedImmediateValue(int idx) {
         
         Iterable entries = this.getCellDistribution(idx).entrySet();
         double doubleVal = 0.0;

         for (Object item : entries) {
            Entry entry = (Entry) item;
            CarnivalFruitType key = (CarnivalFruitType) entry.getKey();
            double doubleVal2 = ((Number) entry.getValue()).doubleValue();
            double doubleVal3 = doubleVal2 * this.computeTileValueAtCell(key, idx);
            doubleVal += doubleVal3;
         }

         return doubleVal;
      }

      private final double computeTileValueAtCell(CarnivalFruitType carnivalFruitType, int idx) {
         
         double doubleVal = this.baseFruitValues[carnivalFruitType.ordinal()]
               + (this.scoreMultiplier - 1.0) * this.multiplierFruitBonuses[carnivalFruitType.ordinal()];
         if (carnivalFruitType != CarnivalFruitType.WATERMELON) {
            return doubleVal;
         } else {
            Pair pair = this.computeAdjacentFruitStats(idx);
            double doubleVal2 = ((Number) pair.getSecond()).doubleValue() > 0.0
                  ? ((Number) pair.getFirst()).doubleValue() / ((Number) pair.getSecond()).doubleValue()
                  : this.computeGlobalAverageFruitValue();
            return doubleVal + 0.5 * doubleVal2;
         }
      }

      private final Pair computeAdjacentFruitStats(int idx) {
         double doubleVal = 0.0;
         double doubleVal2 = 0.0;
         
         int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
         int idx2 = 0;

         for (int i = idxs.length; idx2 < i; idx2++) {
            int idx3 = idxs[idx2];
            if (this.diggableMask[idx3]) {
               for (Entry entry : ((Iterable<java.util.Map.Entry>) (this.getCellDistribution(idx3).entrySet()))) {
                  CarnivalFruitType key = (CarnivalFruitType) entry.getKey();
                  double doubleVal3 = ((Number) entry.getValue()).doubleValue();
                  if (key.isEnabled()) {
                     doubleVal += doubleVal3 * this.baseFruitValues[key.ordinal()];
                     doubleVal2 += doubleVal3;
                  }
               }
            }
         }

         return TuplesKt.to(doubleVal, doubleVal2);
      }

      private final double computeGlobalAverageFruitValue() {
         int totalRemaining = 0;
         double weightedSum = 0.0;

         for (Object entryObj : CarnivalFruitType.getEntries()) {
            CarnivalFruitType fruitType = (CarnivalFruitType) entryObj;
            if (fruitType.isEnabled()) {
               int knownCount = 0;
               for (int i = 0; i < this.knownTypes.length; i++) {
                  if (this.knownTypes[i] == fruitType) {
                     knownCount++;
                  }
               }

               int remaining = fruitType.getCountPrimary() - knownCount;
               totalRemaining += remaining;
               weightedSum += this.computeBaseFruitValue(fruitType) * (double) remaining;
            }
         }

         return totalRemaining < 1 ? 0.0 : weightedSum / (double) totalRemaining;
      }

      private final double computeHazardPenaltyWeight() {
         List<Integer> safeCells = new ArrayList<>();
         for (Object cellObj : this.diggableCells) {
            int cell = ((Number) cellObj).intValue();
            if (this.getBombProbability(cell) < 0.05 && this.getRumProbability(cell) < 0.05) {
               safeCells.add(cell);
            }
         }

         Iterator<Integer> iterator = safeCells.iterator();
         double maxSafeExpected;
         if (!iterator.hasNext()) {
            maxSafeExpected = 0.0;
         } else {
            maxSafeExpected = this.computeExpectedImmediateValue(iterator.next().intValue());
            while (iterator.hasNext()) {
               maxSafeExpected = Math.max(maxSafeExpected,
                     this.computeExpectedImmediateValue(iterator.next().intValue()));
            }
         }

         if (maxSafeExpected <= 0.0 || Double.isNaN(maxSafeExpected)) {
            return this.computeGlobalAverageFruitValue();
         }
         return maxSafeExpected;
      }

      private final double evaluateCellHeuristic(int idx, double doubleVal) {
         
         double doubleVal2 = (this.getBombProbability(idx) + this.getRumProbability(idx)) * doubleVal * 1.0;
         if (!this.coconutShieldActive) {
            doubleVal2 += this.getBombProbability(idx) * 0.1
                  * ((Number) this.computeAdjacentFruitStats(idx).getFirst()).doubleValue();
         }

         double doubleVal3 = (this.getCellProbability(idx, CarnivalFruitType.POMEGRANATE)
               - this.getCellProbability(idx, CarnivalFruitType.DURIAN)) * 0.5 * doubleVal;
         int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
         int idx2 = 0;
         int idx3 = 0;

         for (int i = idxs.length; idx3 < i; idx3++) {
            int idx4 = idxs[idx3];
            if (this.diggableUnknownSet.contains(idx4)) {
               idx2++;
            }
         }

         double doubleVal4 = (double) idx2 * 15.0 * (double) this.remainingDigs / (double) 15;
         return this.computeExpectedImmediateValue(idx) - doubleVal2 + doubleVal3 + doubleVal4;
      }

      private final double evaluateCellRolloutValue(int idx) {
         double totalScore = 0.0;
         int boardIndex = 0;

         for (Object boardObj : this.sampledBoards) {
            if (boardIndex < 0) {
               CollectionsKt.throwIndexOverflow();
            }
            CarnivalFruitType[] assignment = (CarnivalFruitType[]) boardObj;
            totalScore += new FruitDiggingSolver.SolverSession.RolloutSimulator(this, assignment, boardIndex)
                  .simulateFromInitialDig(idx);
            boardIndex++;
         }

         return totalScore / (double) this.sampledBoards.size();
      }

      private final double computeInformationGainBonus(int idx) {
         
         int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
         int idx2 = 0;
         int idx3 = 0;

         for (int i = idxs.length; idx3 < i; idx3++) {
            int idx4 = idxs[idx3];
            if (this.diggableUnknownSet.contains(idx4)) {
               idx2++;
            }
         }

         return (double) idx2 * 15.0 * (double) this.remainingDigs / (double) 15;
      }

      public final FruitDiggingRecommendation solveBestDig(Integer intVal) {
         if (this.diggableCells.isEmpty()) {
            return null;
         }

         double hazardWeight = this.computeHazardPenaltyWeight();
         Iterator cellIterator = this.diggableCells.iterator();
         if (!cellIterator.hasNext()) {
            throw new NoSuchElementException();
         }

         Object bestHeuristicElem = cellIterator.next();
         if (cellIterator.hasNext()) {
            double bestHeuristicScore = this.evaluateCellHeuristic(((Number) bestHeuristicElem).intValue(),
                  hazardWeight);
            do {
               Object candidateElem = cellIterator.next();
               double candidateScore = this.evaluateCellHeuristic(((Number) candidateElem).intValue(), hazardWeight);
               if (Double.compare(bestHeuristicScore, candidateScore) < 0) {
                  bestHeuristicElem = candidateElem;
                  bestHeuristicScore = candidateScore;
               }
            } while (cellIterator.hasNext());
         }

         int selectedCell = ((Number) bestHeuristicElem).intValue();
         if (this.sampledBoards.isEmpty()) {
            if (intVal != null && this.diggableCells.contains(intVal)) {
               double bestScore = this.evaluateCellHeuristic(selectedCell, hazardWeight);
               double stickyScore = this.evaluateCellHeuristic(intVal.intValue(), hazardWeight);
               if (bestScore - stickyScore < 60.0) {
                  selectedCell = intVal.intValue();
               }
            }

            if (this.scoreMultiplier < 1.0 && this.remainingDigs >= 2) {
               List<Integer> lowHazardCells = new ArrayList<>();
               for (Object cellObj : this.diggableCells) {
                  int cell = ((Number) cellObj).intValue();
                  if (this.getBombProbability(cell) < 0.15 && this.getRumProbability(cell) < 0.15) {
                     lowHazardCells.add(cell);
                  }
               }

               Iterator<Integer> lowHazardIter = lowHazardCells.iterator();
               if (lowHazardIter.hasNext()) {
                  Integer minElem = lowHazardIter.next();
                  if (lowHazardIter.hasNext()) {
                     double minEv = this.computeExpectedImmediateValue(minElem.intValue());
                     do {
                        Integer nextElem = lowHazardIter.next();
                        double nextEv = this.computeExpectedImmediateValue(nextElem.intValue());
                        if (Double.compare(minEv, nextEv) > 0) {
                           minElem = nextElem;
                           minEv = nextEv;
                        }
                     } while (lowHazardIter.hasNext());
                  }
                  selectedCell = minElem.intValue();
               }
            }
         } else {
            HashSet<Integer> candidateSet = new HashSet<>();
            candidateSet.addAll(
                  CollectionsKt.take(
                        CollectionsKt.sortedWith(this.diggableCells,
                              new FruitDiggingSolver.SolverSession.HeuristicScoreDescendingComparator(this,
                                    hazardWeight)),
                        10));

            List<Integer> revealedDiggable = new ArrayList<>();
            for (Object cellObj : this.diggableCells) {
               int cell = ((Number) cellObj).intValue();
               if (this.knownTypes[cell] != null) {
                  revealedDiggable.add(cell);
               }
            }
            candidateSet.addAll(revealedDiggable);

            if (this.scoreMultiplier < 1.0) {
               candidateSet.addAll(
                     CollectionsKt.take(
                           CollectionsKt.sortedWith(this.diggableCells,
                                 new FruitDiggingSolver.SolverSession.ExpectedValueHazardComparator(this)),
                           4));
            }

            if (intVal != null && this.diggableCells.contains(intVal)) {
               candidateSet.add(intVal);
            }

            int scoreMapCap = RangesKt
                  .coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(candidateSet, 10)), 16);
            Map<Integer, Double> rolloutScores = new LinkedHashMap<>(scoreMapCap);
            for (Integer candidate : candidateSet) {
               int cell = candidate.intValue();
               double score = this.evaluateCellRolloutValue(cell) + this.computeInformationGainBonus(cell);
               rolloutScores.put(candidate, score);
            }

            Iterator<Entry<Integer, Double>> entryIter = rolloutScores.entrySet().iterator();
            if (!entryIter.hasNext()) {
               throw new NoSuchElementException();
            }

            Entry<Integer, Double> bestEntry = entryIter.next();
            if (entryIter.hasNext()) {
               double bestRollout = bestEntry.getValue().doubleValue();
               do {
                  Entry<Integer, Double> nextEntry = entryIter.next();
                  double nextRollout = nextEntry.getValue().doubleValue();
                  if (Double.compare(bestRollout, nextRollout) < 0) {
                     bestEntry = nextEntry;
                     bestRollout = nextRollout;
                  }
               } while (entryIter.hasNext());
            }

            selectedCell = bestEntry.getKey().intValue();
            if (intVal != null && rolloutScores.containsKey(intVal)) {
               double bestRollout = ((Number) MapsKt.getValue(rolloutScores, selectedCell)).doubleValue();
               double stickyRollout = ((Number) MapsKt.getValue(rolloutScores, intVal)).doubleValue();
               if (bestRollout - stickyRollout < 60.0) {
                  selectedCell = intVal.intValue();
               }
            }
         }

         return new FruitDiggingRecommendation(
               selectedCell / 7,
               selectedCell % 7,
               this.selectDowsingMode(selectedCell),
               this.getBombProbability(selectedCell),
               this.getRumProbability(selectedCell),
               this.computeExpectedImmediateValue(selectedCell),
               this.sampleCount);
      }

      private final FruitDiggingTileType selectDowsingMode(int idx) {
         int[] neighbors = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
         List<Integer> unknownNeighbors = new ArrayList<>();
         for (int i = 0; i < neighbors.length; i++) {
            int neighbor = neighbors[i];
            if (this.diggableUnknownSet.contains(neighbor)) {
               unknownNeighbors.add(neighbor);
            }
         }

         double highValueExpected = 0.0;
         for (Integer neighborObj : unknownNeighbors) {
            int neighbor = neighborObj.intValue();
            double dragonProb = this.getCellProbability(neighbor, CarnivalFruitType.DRAGONFRUIT);
            int dragonScore = CarnivalFruitType.DRAGONFRUIT.getCount();
            double durianProb = this.getCellProbability(neighbor, CarnivalFruitType.DURIAN);
            int durianScore = CarnivalFruitType.DURIAN.getCount();
            highValueExpected += durianProb * (double) durianScore + dragonProb * (double) dragonScore;
         }

         if (highValueExpected >= 100.0) {
            return FruitDiggingTileType.TREASURE;
         }

         double adjacentFruitProbSum = ((Number) this.computeAdjacentFruitStats(idx).getSecond()).doubleValue();
         if (adjacentFruitProbSum >= 0.25) {
            return FruitDiggingTileType.ANCHOR;
         }

         return FruitDiggingTileType.MINES;
      }

      private static final double triangularScore(double doubleVal) {
         return 50.0 * doubleVal * (doubleVal + (double) 1);
      }

      public static final boolean[] accessDiggableMask(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.diggableMask;
      }

      public static final int accessApplesCollected(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.applesCollected;
      }

      public static final int accessCherriesCollected(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.cherriesCollected;
      }

      public static final double accessScoreMultiplier(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.scoreMultiplier;
      }

      public static final boolean accessCoconutShieldActive(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.coconutShieldActive;
      }

      public static final int accessRemainingDigs(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.remainingDigs;
      }

      public static final CarnivalFruitType[] accessKnownTypes(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.knownTypes;
      }

      public static final int[] accessCellToUnknownIndex(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.cellToUnknownIndex;
      }

      public static final double[] accessStaticExpectedPoints(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.staticExpectedPoints;
      }

      public static final double[][] accessProbabilityMatrix(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.probabilityMatrix;
      }

      public static final int[] accessRolloutCandidateBuffer(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.rolloutCandidateBuffer;
      }

      public static final double[] accessRolloutScoreBuffer(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.rolloutScoreBuffer;
      }

      public static final double[] accessHazardProbabilities(FruitDiggingSolver.SolverSession solverSession) {
         return solverSession.hazardProbabilities;
      }

      public static final double accessEvaluateCellHeuristic(FruitDiggingSolver.SolverSession solverSession, int idx,
            double doubleVal) {
         return solverSession.evaluateCellHeuristic(idx, doubleVal);
      }

      public static final double accessComputeExpectedImmediateValue(FruitDiggingSolver.SolverSession solverSession,
            int idx) {
         return solverSession.computeExpectedImmediateValue(idx);
      }

      public static final class TileTypeGrouping implements Grouping {
         public final Iterable source;

         public TileTypeGrouping(Iterable source2) {
            this.source = source2;
         }

         @Override
         public Iterator sourceIterator() {
            return this.source.iterator();
         }

         @Override
         public Object keyOf(Object obj) {
            CarnivalFruitType carnivalFruitType = (CarnivalFruitType) obj;
            return carnivalFruitType;
         }
      }

      public final class RolloutSimulator {
         public final CarnivalFruitType[] sampledAssignment;
         public final Random rng;
         public final boolean[] remainingDiggable;
         public int applesDug;
         public int cherriesDug;
         public double multiplier;
         public boolean coconutShield;
         public int digsLeft;
         public double totalScore;
         public final FruitDiggingSolver.SolverSession this$0;

         public RolloutSimulator(FruitDiggingSolver.SolverSession this0, CarnivalFruitType[] sampledAssignment2,
               int idx) {
            this.this$0 = this0;
            this.sampledAssignment = sampledAssignment2;
            this.rng = RandomKt.Random(idx);
            boolean[] flags = FruitDiggingSolver.SolverSession.accessDiggableMask(this.this$0);
            this.remainingDiggable = Arrays.copyOf(flags, flags.length);
            this.applesDug = FruitDiggingSolver.SolverSession.accessApplesCollected(this.this$0);
            this.cherriesDug = FruitDiggingSolver.SolverSession.accessCherriesCollected(this.this$0);
            this.multiplier = FruitDiggingSolver.SolverSession.accessScoreMultiplier(this.this$0);
            this.coconutShield = FruitDiggingSolver.SolverSession.accessCoconutShieldActive(this.this$0);
            this.digsLeft = FruitDiggingSolver.SolverSession.accessRemainingDigs(this.this$0);
         }

         private final CarnivalFruitType resolveTileType(int idx) {
            CarnivalFruitType carnivalFruitType = FruitDiggingSolver.SolverSession.accessKnownTypes(this.this$0)[idx];
            if (carnivalFruitType == null) {
               carnivalFruitType = this.sampledAssignment[FruitDiggingSolver.SolverSession
                     .accessCellToUnknownIndex(this.this$0)[idx]];
            }

            return carnivalFruitType;
         }

         private final double estimateDynamicExpectedPoints(int idx) {
            return FruitDiggingSolver.SolverSession.accessStaticExpectedPoints(this.this$0)[idx]
                  + FruitDiggingSolver.SolverSession.accessProbabilityMatrix(this.this$0)[idx][CarnivalFruitType.APPLE
                        .ordinal()] * 100.0 * (double) (this.applesDug + 1)
                  + FruitDiggingSolver.SolverSession.accessProbabilityMatrix(this.this$0)[idx][CarnivalFruitType.CHERRY
                        .ordinal()] * (200.0 + 300.0 * (double) this.cherriesDug);
         }

         private final void collectFruit(int idx, double doubleVal) {
            
            CarnivalFruitType carnivalFruitType = this.resolveTileType(idx);
            switch (carnivalFruitType) {
               case APPLE:
                  double totalScore2 = this.totalScore;
                  this.applesDug++;
                  this.totalScore = totalScore2 + 100.0 * (double) this.applesDug * doubleVal;
                  break;
               case CHERRY:
                  double totalScore3 = this.totalScore;
                  int idx2 = this.cherriesDug++;
                  this.totalScore = totalScore3 + (200.0 + 300.0 * (double) idx2) * doubleVal;
                  break;
               case POMEGRANATE:
                  this.totalScore = this.totalScore + (double) carnivalFruitType.getCount() * doubleVal;
                  this.multiplier *= 1.5;
                  break;
               case DURIAN:
                  this.totalScore = this.totalScore + (double) carnivalFruitType.getCount() * doubleVal;
                  this.multiplier *= 0.5;
                  break;
               case COCONUT:
                  this.totalScore = this.totalScore + (double) carnivalFruitType.getCount() * doubleVal;
                  this.coconutShield = true;
                  break;
               case WATERMELON:
                  this.totalScore = this.totalScore + (double) carnivalFruitType.getCount() * doubleVal;
                  this.triggerWatermelonBonus(idx);
                  break;
               default:
                  this.totalScore = this.totalScore + (double) carnivalFruitType.getCount() * doubleVal;
            }
         }

         private final void triggerWatermelonBonus(int idx) {
            int idx2 = -1;
            int idx3 = 0;
            
            int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
            int idx4 = 0;

            for (int i = idxs.length; idx4 < i; idx4++) {
               int idx5 = idxs[idx4];
               if (this.remainingDiggable[idx5] && this.resolveTileType(idx5).isEnabled()) {
                  if (this.rng.nextInt(++idx3) == 0) {
                     idx2 = idx5;
                  }
               }
            }

            if (idx2 < 0) {
               for (int j = 0; j < 49; j++) {
                  if (this.remainingDiggable[j] && this.resolveTileType(j).isEnabled()) {
                     if (this.rng.nextInt(++idx3) == 0) {
                        idx2 = j;
                     }
                  }
               }
            }

            if (idx2 >= 0) {
               this.remainingDiggable[idx2] = false;
               this.collectFruit(idx2, 0.5);
            }
         }

         private final void digCell(int idx) {
            
            this.remainingDiggable[idx] = false;
            int digsLeft2 = this.digsLeft;
            this.digsLeft = digsLeft2 + -1;
            double multiplier2 = this.multiplier;
            boolean coconutShield2 = this.coconutShield;
            this.multiplier = 1.0;
            this.coconutShield = false;
            switch (this.resolveTileType(idx)) {
               case BOMB:
                  if (!coconutShield2) {
                     byte byteVal = 2;

                     for (int i = 0; i < byteVal; i++) {
                        int idx2 = -1;
                        int idx3 = 0;
                        int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
                        int idx4 = 0;

                        for (int j = idxs.length; idx4 < j; idx4++) {
                           int idx5 = idxs[idx4];
                           if (this.remainingDiggable[idx5] && this.resolveTileType(idx5) != CarnivalFruitType.BOMB) {
                              if (this.rng.nextInt(++idx3) == 0) {
                                 idx2 = idx5;
                              }
                           }
                        }

                        if (idx2 >= 0) {
                           this.remainingDiggable[idx2] = false;
                        }
                     }
                  }
               case RUM:
                  break;
               default:
                  this.collectFruit(idx, multiplier2);
            }
         }

         private final int chooseNextCell() {
            
            int idx = 0;

            for (int i = 0; i < 49; i++) {
               if (this.remainingDiggable[i]) {
                  FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[idx++] = i;
               }
            }

            if (idx == 0) {
               return -1;
            } else {
               int idx2 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[0];
               if (this.digsLeft != 1 && !(this.multiplier > 1.0)) {
                  if (this.multiplier < 1.0) {
                     int idx3 = 1;

                     for (int j = idx; idx3 < j; idx3++) {
                        if (computePenaltyAdjustedCost(this, this.this$0, FruitDiggingSolver.SolverSession
                              .accessRolloutCandidateBuffer(this.this$0)[idx3]) < computePenaltyAdjustedCost(this,
                                    this.this$0, idx2)) {
                           idx2 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[idx3];
                        }
                     }

                     return idx2;
                  } else {
                     int idx4 = 0;

                     for (int k = idx; idx4 < k; idx4++) {
                        FruitDiggingSolver.SolverSession.accessRolloutScoreBuffer(
                              this.this$0)[FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(
                                    this.this$0)[idx4]] = this.estimateDynamicExpectedPoints(
                                          FruitDiggingSolver.SolverSession
                                                .accessRolloutCandidateBuffer(this.this$0)[idx4])
                                          - FruitDiggingSolver.SolverSession
                                                .accessHazardProbabilities(this.this$0)[FruitDiggingSolver.SolverSession
                                                      .accessRolloutCandidateBuffer(this.this$0)[idx4]]
                                                * 250.0;
                     }

                     idx4 = Math.min(this.digsLeft, idx);

                     for (int m = 0; m < idx4; m++) {
                        int idx5 = m;
                        int idx6 = m + 1;

                        for (int n = idx; idx6 < n; idx6++) {
                           if (FruitDiggingSolver.SolverSession.accessRolloutScoreBuffer(
                                 this.this$0)[FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(
                                       this.this$0)[idx6]] > FruitDiggingSolver.SolverSession
                                             .accessRolloutScoreBuffer(this.this$0)[FruitDiggingSolver.SolverSession
                                                   .accessRolloutCandidateBuffer(this.this$0)[idx5]]) {
                              idx5 = idx6;
                           }
                        }

                        idx6 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[m];
                        FruitDiggingSolver.SolverSession
                              .accessRolloutCandidateBuffer(this.this$0)[m] = FruitDiggingSolver.SolverSession
                                    .accessRolloutCandidateBuffer(this.this$0)[idx5];
                        FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[idx5] = idx6;
                     }

                     int idx7 = -1;
                     double doubleVal = 0.0;

                     for (int i2 = 0; i2 < idx4; i2++) {
                        int idx8 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[i2];
                        if (FruitDiggingSolver.SolverSession.accessProbabilityMatrix(
                              this.this$0)[idx8][CarnivalFruitType.POMEGRANATE.ordinal()] >= 0.9) {
                           idx7 = idx8;
                        } else if (FruitDiggingSolver.SolverSession
                              .accessHazardProbabilities(this.this$0)[idx8] < 0.1) {
                           doubleVal = Math.max(doubleVal, this.estimateDynamicExpectedPoints(idx8));
                        }
                     }

                     if (idx7 >= 0 && doubleVal >= 300.0) {
                        return idx7;
                     } else {
                        idx2 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[0];

                        for (int i3 = 1; i3 < idx4; i3++) {
                           if (this.estimateDynamicExpectedPoints(
                                 FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[i3]) < this
                                       .estimateDynamicExpectedPoints(idx2)) {
                              idx2 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[i3];
                           }
                        }

                        return idx2;
                     }
                  }
               } else {
                  int idx9 = 1;

                  for (int i4 = idx; idx9 < i4; idx9++) {
                     if (this.estimateDynamicExpectedPoints(
                           FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[idx9]) > this
                                 .estimateDynamicExpectedPoints(idx2)) {
                        idx2 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[idx9];
                     }
                  }

                  return idx2;
               }
            }
         }

         public final double simulateFromInitialDig(int idx) {
            
            this.digCell(idx);

            while (this.digsLeft > 0) {
               int idx2 = this.chooseNextCell();
               if (idx2 < 0) {
                  break;
               }

               this.digCell(idx2);
            }

            return this.totalScore;
         }

         private static final double computePenaltyAdjustedCost(
               FruitDiggingSolver.SolverSession.RolloutSimulator rolloutSimulator,
               FruitDiggingSolver.SolverSession solverSession, int idx) {
            return (1.0 - rolloutSimulator.multiplier) * rolloutSimulator.estimateDynamicExpectedPoints(idx)
                  + FruitDiggingSolver.SolverSession.accessHazardProbabilities(solverSession)[idx] * 250.0;
         }
      }

      public static final class HeuristicScoreDescendingComparator implements Comparator<Integer> {
         public final FruitDiggingSolver.SolverSession session;
         public final double hazardWeight;

         public HeuristicScoreDescendingComparator(FruitDiggingSolver.SolverSession session, double hazardWeight) {
            this.session = session;
            this.hazardWeight = hazardWeight;
         }

         @Override
         public int compare(Integer a, Integer b) {
            double scoreB = FruitDiggingSolver.SolverSession.accessEvaluateCellHeuristic(this.session, b.intValue(),
                  this.hazardWeight);
            double scoreA = FruitDiggingSolver.SolverSession.accessEvaluateCellHeuristic(this.session, a.intValue(),
                  this.hazardWeight);
            return ComparisonsKt.compareValues(scoreB, scoreA);
         }
      }

      public static final class ExpectedValueHazardComparator implements Comparator<Integer> {
         public final FruitDiggingSolver.SolverSession session;

         public ExpectedValueHazardComparator(FruitDiggingSolver.SolverSession session) {
            this.session = session;
         }

         @Override
         public int compare(Integer a, Integer b) {
            int cellA = a.intValue();
            int cellB = b.intValue();
            double costA = FruitDiggingSolver.SolverSession.accessComputeExpectedImmediateValue(this.session, cellA)
               + FruitDiggingSolver.SolverSession.accessHazardProbabilities(this.session)[cellA] * 250.0;
            double costB = FruitDiggingSolver.SolverSession.accessComputeExpectedImmediateValue(this.session, cellB)
               + FruitDiggingSolver.SolverSession.accessHazardProbabilities(this.session)[cellB] * 250.0;
            return ComparisonsKt.compareValues(costA, costB);
         }
      }
   }

   public static final class BombCountConstraint extends FruitDiggingSolver.BoardConstraint {
      public final int expectedBombs;

      public BombCountConstraint(String str, int[] idxs, int expectedBombs2) {
         super(str, idxs, null);
         this.expectedBombs = expectedBombs2;
      }

      @Override
      public boolean matchesBoard(CarnivalFruitType[] carnivalFruitTypes, int[] idxs) {
         int idx = 0;
         int idx2 = 0;

         for (int i = idxs.length; idx2 < i; idx2++) {
            int idx3 = idxs[idx2];
            if (carnivalFruitTypes[idx3] == CarnivalFruitType.BOMB) {
               idx++;
            }
         }

         return idx == this.expectedBombs;
      }
   }

   @StabilityInferred(parameters = 0)
   public final static class FruitDiggingCell {
      public final CarnivalFruitType revealedFruit;
      public final boolean hasRumbleHint;
      public final boolean isDug;
      public final Integer distanceHint;
      public final CarnivalFruitType primaryHintFruit;
      public final CarnivalFruitType secondaryHintFruit;
      public final boolean isBombWarning;
      public final int[] relatedCellIndices;
      public final int row;
      public final int column;
      public final boolean isClueCell;
      @JvmField
      public static final int COMPOSE_STABILITY = 8;

      public FruitDiggingCell(
            CarnivalFruitType revealedFruit2, boolean hasRumbleHint2, boolean isDug2, Integer distanceHint2,
            CarnivalFruitType primaryHintFruit2, CarnivalFruitType secondaryHintFruit2, boolean isBombWarning2,
            int[] relatedCellIndices2, int row2, int column2, boolean isClueCell2) {
         this.revealedFruit = revealedFruit2;
         this.hasRumbleHint = hasRumbleHint2;
         this.isDug = isDug2;
         this.distanceHint = distanceHint2;
         this.primaryHintFruit = primaryHintFruit2;
         this.secondaryHintFruit = secondaryHintFruit2;
         this.isBombWarning = isBombWarning2;
         this.relatedCellIndices = relatedCellIndices2;
         this.row = row2;
         this.column = column2;
         this.isClueCell = isClueCell2;
      }

      public final CarnivalFruitType getRevealedFruit() {
         return this.revealedFruit;
      }

      public final boolean hasRumbleHint() {
         return this.hasRumbleHint;
      }

      public final boolean isDug() {
         return this.isDug;
      }

      public final Integer getDistanceHint() {
         return this.distanceHint;
      }

      public final CarnivalFruitType getPrimaryHintFruit() {
         return this.primaryHintFruit;
      }

      public final CarnivalFruitType getSecondaryHintFruit() {
         return this.secondaryHintFruit;
      }

      public final boolean isBombWarning() {
         return this.isBombWarning;
      }

      public final int[] getRelatedCellIndices() {
         return this.relatedCellIndices;
      }

      public final int getRow() {
         return this.row;
      }

      public final int getColumn() {
         return this.column;
      }

      public final boolean isClueCell() {
         return this.isClueCell;
      }
   }
}
