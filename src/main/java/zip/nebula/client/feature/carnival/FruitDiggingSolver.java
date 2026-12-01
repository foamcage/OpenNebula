package zip.nebula.client.feature.carnival;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.random.RandomKt;
import kotlin.ranges.RangesKt;

public final class FruitDiggingSolver {
   public static final FruitDiggingSolver INSTANCE = new FruitDiggingSolver();
   public static final int[][] NEIGHBORS_7X7;

   public final int[][] getNEIGHBORS_7X7() {
      return NEIGHBORS_7X7;
   }

   public final FruitDiggingRecommendation recommendNextDig(List list, int idx, double doubleVal, boolean flag, Integer intVal, Function1 callback) {
      return new FruitDiggingSolver.SolverSession(list, idx, doubleVal, flag, callback).solveBestDig(intVal);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc0cb0} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll}
    * @jniSymbol {@code lIlIIllllllIlIIlIIIlIIlIlllIIllIIlIllllllllllIllIIIIIIIlIlIIIlII}
    */
   private final native int[] computeFruitOrderRanks(int idx, int index);

   public static final int[] accessComputeFruitOrderRanks(FruitDiggingSolver fruitDiggingSolver, int idx, int index) {
      return fruitDiggingSolver.computeFruitOrderRanks(idx, index);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      int idx = 0;

      int[][] idxsArr;
      for (idxsArr = new int[49][]; idx < 49; idx++) {
         int index = idx / 7;
         int offset = idx % 7;
         List listBuilder = CollectionsKt.createListBuilder();
         List list = listBuilder;

         for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
               int step = index + i;
               int cursor = offset + j;
               if ((i != 0 || j != 0) && ((0 <= step) && (step < 7)) && ((0 <= cursor) && (cursor < 7))) {
                  list.add(step * 7 + cursor);
               }
            }
         }

         idxsArr[idx] = CollectionsKt.toIntArray(CollectionsKt.build(listBuilder));
      }

      NEIGHBORS_7X7 = idxsArr;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc0cb0}
    * JNI Export: {@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll}
    */
   private static native void $obliqa();

   public static final class SafeCellConstraint extends FruitDiggingSolver.BoardConstraint {
      public SafeCellConstraint(String str, int idx) {
         int[] idxs = new int[]{idx};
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
         this.constraints = (FruitDiggingSolver.BoardConstraint[])collection.toArray(new FruitDiggingSolver.BoardConstraint[0]);
         collection = list;
         idx = 0;
         this.assignment = (CarnivalFruitType[])collection.toArray(new CarnivalFruitType[0]);
         this.violatedConstraints = new boolean[list2.size()];
         this.affectedConstraints = new int[list2.size()];
         this.affectedStamp = new int[list2.size()];
         int index = 0;
         idx = this.unknownCells.size();

         int[][] idxsArr3;
         for (idxsArr3 = new int[idx][]; index < idx; index++) {
            idxsArr3[index] = new int[CarnivalFruitType.getEntries().size()];
         }

         this.typeCounts = idxsArr3;
         this.sampledBoards = new ArrayList();
         int[] idxs = new int[49];
         for (idx = 0; idx < 49; idx++) {
            idxs[idx] = -1;
         }
         Iterable unknownCells3 = this.unknownCells;
         int index2 = 0;

         for (Object item : unknownCells3) {
            int index3 = index2++;
            if (index3 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            int index4 = ((Number)item).intValue();
            idxs[index4] = index3;
         }

         idx = 0;
         int count = list2.size();

         for (idxsArr = new int[count][]; idx < count; idx++) {
            int[] cellIndices = ((FruitDiggingSolver.BoardConstraint)list2.get(idx)).getCellIndices();
            int[] idxs2 = cellIndices;
            Collection list3 = new ArrayList(cellIndices.length);
            int index5 = 0;

            for (int i = cellIndices.length; index5 < i; index5++) {
               int index6 = idxs2[index5];
               list3.add(idxs[index6]);
            }

            List list4 = (List)list3;
            Iterable iterable = list4;
            list3 = new ArrayList();

            for (Object item2 : iterable) {
               int index7 = ((Number)item2).intValue();
               if (index7 >= 0) {
                  list3.add(item2);
               }
            }

            list4 = (List)list3;
            idxsArr[idx] = CollectionsKt.toIntArray(list4);
         }

         this.constraintLocalCells = idxsArr;
         int index8 = 0;
         index2 = this.unknownCells.size();

         ArrayList[] lists;
         for (lists = new ArrayList[index2]; index8 < index2; index8++) {
            lists[index8] = new ArrayList();
         }

         ArrayList[] lists2 = lists;
         Object[] constraintLocalCells2 = (Object[])this.constraintLocalCells;
         int index9 = 0;
         int index10 = 0;
         int index11 = 0;

         for (int j = constraintLocalCells2.length; index11 < j; index11++) {
            Object obj = constraintLocalCells2[index11];
            int index12 = index10++;
            int[] idxs3 = (int[])obj;
            int index13 = index12;
            int[] idxs4 = idxs3;
            int index14 = 0;

            for (int k = idxs3.length; index14 < k; index14++) {
               int index15 = idxs4[index14];
               lists2[index15].add(index13);
            }
         }

         int index16 = 0;
         index9 = this.unknownCells.size();

         for (idxsArr2 = new int[index9][]; index16 < index9; index16++) {
            idxsArr2[index16] = CollectionsKt.toIntArray(lists2[index16]);
         }

         this.cellToConstraints = idxsArr2;
      }

      public final ArrayList getSampledBoards() {
         return this.sampledBoards;
      }

      public final int getTotalSamples() {
         return this.totalSamples;
      }

      private boolean isConstraintSatisfied(int idx) {
         return this.constraints[idx].matchesBoard(this.assignment, this.constraintLocalCells[idx]);
      }

      private void swapAssignment(int idx, int index) {
         CarnivalFruitType carnivalFruitType = this.assignment[idx];
         this.assignment[idx] = this.assignment[index];
         this.assignment[index] = carnivalFruitType;
      }

      private void collectAffectedConstraints(int idx, int offset) {
         int index = this.stampGeneration++;
         this.affectedCount = 0;
         int[] idxs = this.cellToConstraints[idx];
         int index2 = 0;

         for (int i = idxs.length; index2 < i; index2++) {
            int index3 = idxs[index2];
            this.affectedStamp[index3] = this.stampGeneration;
            int[] affectedConstraints2 = this.affectedConstraints;
            int index4 = this.affectedCount++;
            affectedConstraints2[index4] = index3;
         }

         int[] idxs2 = this.cellToConstraints[offset];
         index2 = 0;

         for (int j = idxs2.length; index2 < j; index2++) {
            int index5 = idxs2[index2];
            if (this.affectedStamp[index5] != this.stampGeneration) {
               int[] affectedConstraints3 = this.affectedConstraints;
               int index6 = this.affectedCount++;
               affectedConstraints3[index6] = index5;
            }
         }
      }

      private boolean findInitialFeasibleBoard() {
         ArraysKt.shuffle(this.assignment, Random.Default);
         int idx = 0;
         int index = 0;

         for (int i = this.constraints.length; index < i; index++) {
            this.violatedConstraints[index] = !this.isConstraintSatisfied(index);
            if (this.violatedConstraints[index]) {
               idx++;
            }
         }

         index = 0;

         while (idx > 0 && index++ < 20000) {
            int index2 = Random.Default.nextInt(this.assignment.length);
            if (Random.Default.nextDouble() < 0.8) {
               int index3 = Random.Default.nextInt(this.constraints.length);

               while (!this.violatedConstraints[index3] || this.constraintLocalCells[index3].length == 0) {
                  index3 = (index3 + 1) % this.constraints.length;
               }

               index2 = this.constraintLocalCells[index3][Random.Default.nextInt(this.constraintLocalCells[index3].length)];
            }

            int index4 = Random.Default.nextInt(this.assignment.length);
            if (this.assignment[index2] != this.assignment[index4]) {
               this.collectAffectedConstraints(index2, index4);
               int index5 = 0;
               int index6 = 0;

               for (int j = this.affectedCount; index6 < j; index6++) {
                  if (this.violatedConstraints[this.affectedConstraints[index6]]) {
                     index5++;
                  }
               }

               this.swapAssignment(index2, index4);
               index6 = 0;
               int index7 = 0;

               for (int k = this.affectedCount; index7 < k; index7++) {
                  if (!this.isConstraintSatisfied(this.affectedConstraints[index7])) {
                     index6++;
                  }
               }

               if (index6 > index5 && !(Random.Default.nextDouble() < 0.02)) {
                  this.swapAssignment(index2, index4);
               } else {
                  index7 = 0;

                  for (int m = this.affectedCount; index7 < m; index7++) {
                     this.violatedConstraints[this.affectedConstraints[index7]] = !this.isConstraintSatisfied(this.affectedConstraints[index7]);
                  }

                  idx += index6 - index5;
               }
            }
         }

         return idx == 0;
      }

      private void runMcmcSteps(int idx, boolean flag) {
         int index = 1;
         for (; index <= idx; index++) {
               int index2 = Random.Default.nextInt(this.assignment.length);
               int index3 = Random.Default.nextInt(this.assignment.length);
               if (this.assignment[index2] != this.assignment[index3]) {
                  this.collectAffectedConstraints(index2, index3);
                  this.swapAssignment(index2, index3);
                  int index4 = 0;

                  for (int i = this.affectedCount; index4 < i; index4++) {
                     if (!this.isConstraintSatisfied(this.affectedConstraints[index4])) {
                        this.swapAssignment(index2, index3);
                        break;
                     }
                  }
               }

               if (flag && index % 15 == 0) {
                  int index5 = 0;

                  for (int j = this.assignment.length; index5 < j; index5++) {
                     int[] idxs = this.typeCounts[index5];
                     int index6 = this.assignment[index5].ordinal();
                     int index7 = idxs[index6]++;
                  }

                  index5 = this.totalSamples++;
                  if (this.totalSamples % 20 == 0) {
                     this.sampledBoards.add(Arrays.copyOf((Object[])this.assignment, this.assignment.length));
                  }
               }

                        }
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1130} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024IlIIllllIlIllllIlllIllllIIIllIIlIllIllllIlIIIlIlllIlIIIIIlIIlIlI__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$IlIIllllIlIllllIlllIllllIIIllIIlIllIllllIlIIIlIlllIlIIIIIlIIlIlI}
       * @jniSymbol {@code IllIlIIIIlIllllIlIIIlIIllIIIlIllIlIllIIIIIIIllllIlIIIlIlIlIIlllI}
    */
      public final native Map sampleCellProbabilities();

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfc1130}
       * JNI Export: {@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024IlIIllllIlIllllIlllIllllIIIllIIlIllIllllIlIIIlIlllIlIIIIIlIIlIlI__00024obliqa}
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$IlIIllllIlIllllIlllIllllIIIllIIlIllIllllIlIIIlIlllIlIIIIIlIIlIlI}
       */
      private static native void $obliqa();
   }

   public static final class NoFruitInAreaConstraint extends FruitDiggingSolver.BoardConstraint {
      public NoFruitInAreaConstraint(String str, int[] idxs) {
         super(str, idxs, null);
      }

      @Override
      public boolean matchesBoard(CarnivalFruitType[] carnivalFruitTypes, int[] idxs) {
         int idx = 0;

         for (int i = idxs.length; idx < i; idx++) {
            int index = idxs[idx];
            if (carnivalFruitTypes[index].isEnabled()) {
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

      public FruitRankBoundConstraint(String str, int[] idxs, CarnivalFruitType targetFruit2, boolean isLowerBound2, boolean satisfiedWithoutMatch2, int idx, int index) {
         super(str, idxs, null);
         this.targetFruit = targetFruit2;
         this.isLowerBound = isLowerBound2;
         this.satisfiedWithoutMatch = satisfiedWithoutMatch2;
         this.fruitRanks = FruitDiggingSolver.accessComputeFruitOrderRanks(FruitDiggingSolver.INSTANCE, idx, index);
      }

      @Override
      public boolean matchesBoard(CarnivalFruitType[] carnivalFruitTypes, int[] idxs) {
         boolean satisfiedWithoutMatch2 = this.satisfiedWithoutMatch;
         int idx = this.fruitRanks[this.targetFruit.ordinal()];
         int index = 0;

         for (int i = idxs.length; index < i; index++) {
            int index2 = idxs[index];
            CarnivalFruitType carnivalFruitType = carnivalFruitTypes[index2];
            if (carnivalFruitType.isEnabled()) {
               if (this.isLowerBound ? this.fruitRanks[carnivalFruitType.ordinal()] < idx : this.fruitRanks[carnivalFruitType.ordinal()] > idx) {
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

      public SolverSession(List boardCells2, int digsUsed2, double scoreMultiplier2, boolean coconutShieldActive2, Function1 progressCallback2) {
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
            carnivalFruitTypes[idx] = ((FruitDiggingSolver.FruitDiggingCell)this.boardCells.get(idx)).getRevealedFruit();
         }

         this.knownTypes = carnivalFruitTypes;
         idx = 0;

         for (flags = new boolean[49]; idx < 49; idx++) {
            flags[idx] = ((FruitDiggingSolver.FruitDiggingCell)this.boardCells.get(idx)).hasRumbleHint();
         }

         this.diggableMask = flags;
         Iterable iterable = RangesKt.until(0, 49);
         Collection list = new ArrayList();

         for (Object item : iterable) {
            int index = ((Number)item).intValue();
            if (this.diggableMask[index]) {
               list.add(item);
            }
         }

         this.diggableCells = (List)list;
         Iterable iterable2 = RangesKt.until(0, 49);
         list = new ArrayList();

         for (Object item2 : iterable2) {
            int index2 = ((Number)item2).intValue();
            if (this.knownTypes[index2] == null) {
               list.add(item2);
            }
         }

         this.unknownCells = (List)list;
         Iterable unknownCells2 = this.unknownCells;
         list = new ArrayList();

         for (Object item3 : unknownCells2) {
            int index3 = ((Number)item3).intValue();
            if (this.diggableMask[index3]) {
               list.add(item3);
            }
         }

         this.diggableUnknownSet = CollectionsKt.toSet((List)list);
         Iterable boardCells3 = this.boardCells;
         int index4;
         if (boardCells3 instanceof Collection && ((Collection)boardCells3).isEmpty()) {
            index4 = 0;
         } else {
            int index5 = 0;

            for (Object item4 : boardCells3) {
               FruitDiggingSolver.FruitDiggingCell fruitDiggingCell = (FruitDiggingSolver.FruitDiggingCell)item4;
               if (fruitDiggingCell.isDug() && fruitDiggingCell.getRevealedFruit() == CarnivalFruitType.APPLE) {
                  if (++index5 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index4 = index5;
         }

         int index6 = index4;
         this.applesCollected = index6;
         Iterable boardCells4 = this.boardCells;
         if (boardCells4 instanceof Collection && ((Collection)boardCells4).isEmpty()) {
            index4 = 0;
         } else {
            int index7 = 0;

            for (Object item5 : boardCells4) {
               FruitDiggingSolver.FruitDiggingCell fruitDiggingCell2 = (FruitDiggingSolver.FruitDiggingCell)item5;
               if (fruitDiggingCell2.isDug() && fruitDiggingCell2.getRevealedFruit() == CarnivalFruitType.CHERRY) {
                  if (++index7 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index4 = index7;
         }

         index6 = index4;
         this.cherriesCollected = index6;
         this.remainingDigs = RangesKt.coerceAtLeast(15 - this.digsUsed, 1);
         this.sampledBoards = CollectionsKt.emptyList();
         idx = 0;

         for (idxs = new int[49]; idx < 49; idx++) {
            idxs[idx] = -1;
         }

         int[] idxs2 = idxs;
         int index8 = 0;
         Iterable unknownCells3 = this.unknownCells;
         int index9 = 0;

         for (Object item6 : unknownCells3) {
            int index10 = index9++;
            if (index10 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            int index11 = ((Number)item6).intValue();
            idxs2[index11] = index10;
         }

         this.cellToUnknownIndex = idxs;
         this.cellProbabilities = this.computeCellProbabilities();
         this.baseDigValue = this.estimateBaseDigValue();
         idx = 0;
         int count = CarnivalFruitType.getEntries().size();

         for (doubleVals = new double[count]; idx < count; idx++) {
            doubleVals[idx] = this.computeBaseFruitValue((CarnivalFruitType)CarnivalFruitType.getEntries().get(idx));
         }

         this.baseFruitValues = doubleVals;
         idx = 0;
         int count2 = CarnivalFruitType.getEntries().size();

         for (doubleVals2 = new double[count2]; idx < count2; idx++) {
            doubleVals2[idx] = this.computeMultiplierFruitBonus((CarnivalFruitType)CarnivalFruitType.getEntries().get(idx));
         }

         this.multiplierFruitBonuses = doubleVals2;
         idx = 0;

         for (doubleValsArr = new double[49][]; idx < 49; idx++) {
            double[] doubleVals5 = new double[CarnivalFruitType.getEntries().size()];
            double[] doubleVals6 = doubleVals5;

            for (Entry entry : ((Iterable<java.util.Map.Entry>)(this.getCellDistribution(idx).entrySet()))) {
               CarnivalFruitType key = (CarnivalFruitType)entry.getKey();
               double value = ((Number)entry.getValue()).doubleValue();
               doubleVals6[key.ordinal()] = value;
            }

            doubleValsArr[idx] = doubleVals5;
         }

         this.probabilityMatrix = doubleValsArr;
         idx = 0;

         for (doubleVals3 = new double[49]; idx < 49; idx++) {
            doubleVals3[idx] = this.probabilityMatrix[idx][CarnivalFruitType.BOMB.ordinal()] + this.probabilityMatrix[idx][CarnivalFruitType.RUM.ordinal()];
         }

         this.hazardProbabilities = doubleVals3;
         idx = 0;

         for (doubleVals4 = new double[49]; idx < 49; idx++) {
            index8 = idx;
            Iterable entries = CarnivalFruitType.getEntries();
            double value2 = 0.0;

            for (Object item7 : entries) {
               CarnivalFruitType carnivalFruitType = (CarnivalFruitType)item7;
               double value3 = carnivalFruitType != CarnivalFruitType.APPLE && carnivalFruitType != CarnivalFruitType.CHERRY ? this.probabilityMatrix[index8][carnivalFruitType.ordinal()] * (double)carnivalFruitType.getCount() : 0.0;
               value2 += value3;
            }

            doubleVals4[idx] = value2;
         }

         this.staticExpectedPoints = doubleVals4;
         this.rolloutCandidateBuffer = new int[49];
         this.rolloutScoreBuffer = new double[49];
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code IlIIIIIIlIIIlIIIIIllIIllllIIllllllIlIIIlIIlIlIIlIllIIIlIIIIlIllI}
    */
      private final native List buildConstraints();

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code lIllllllIlIIIllllIlIllIIlIIIIIIIlIIlllIIlIIIIIlIIlIlllllIlIIIIII}
    */
      private final native List buildRemainingTilePool();

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code IIIlIlIlIlIlllIIlllIIIlllIlllllllllIlIIllIlllIllIIlIllIlIllIlIIl}
    */
      private final native Map computeCellProbabilities();

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code lIIIIllllllllIlllIIIIlIllIllIlIIlllIlIlIIlIIlIIIIllIIIlllIlIIIII}
    */
      private final native double estimateBaseDigValue();

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code lllIlIIllllIIIlllIllIllIIIIIIIlllIllIIIlIlllllIIlllllIlIIllIIIlI}
    */
      private final native double computeBaseFruitValue(CarnivalFruitType carnivalFruitType);

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code IIIlIlIIIIlIIlIlllIlIIlIIIIIIIlIllIlIlIlIIlIIllIlIIlllIlIIllllII}
    */
      private final native double computeMultiplierFruitBonus(CarnivalFruitType carnivalFruitType);

      private double getCellProbability(int idx, CarnivalFruitType carnivalFruitType) {
         if (this.knownTypes[idx] != null) {
            CarnivalFruitType carnivalFruitType2 = (this.knownTypes[idx]);
            return carnivalFruitType2 == carnivalFruitType ? 1.0 : 0.0;
         } else {
            Map map = (Map)this.cellProbabilities.get(idx);
            if (map != null) {
               Double value = (Double)map.get(carnivalFruitType);
               if (value != null) {
                  return value;
               }
            }

            return 0.0;
         }
      }

      private double getBombProbability(int idx) {
         return this.getCellProbability(idx, CarnivalFruitType.BOMB);
      }

      private double getRumProbability(int idx) {
         return this.getCellProbability(idx, CarnivalFruitType.RUM);
      }

      private Map getCellDistribution(int idx) {
         if (this.knownTypes[idx] != null) {
            CarnivalFruitType carnivalFruitType = (this.knownTypes[idx]);
            Map map = MapsKt.mapOf(TuplesKt.to(carnivalFruitType, 1.0));
            if (map != null) {
               return map;
            }
         }

         Map map2 = (Map)this.cellProbabilities.get(idx);
         if (map2 == null) {
            map2 = MapsKt.emptyMap();
         }

         return map2;
      }

      private double computeExpectedImmediateValue(int idx) {
         Iterable entries = this.getCellDistribution(idx).entrySet();
         double value = 0.0;

         for (Object item : entries) {
            Entry entry = (Entry)item;
            CarnivalFruitType key = (CarnivalFruitType)entry.getKey();
            double value2 = ((Number)entry.getValue()).doubleValue();
            double value3 = value2 * this.computeTileValueAtCell(key, idx);
            value += value3;
         }

         return value;
      }

      private double computeTileValueAtCell(CarnivalFruitType carnivalFruitType, int idx) {
         double value = this.baseFruitValues[carnivalFruitType.ordinal()] + (this.scoreMultiplier - 1.0) * this.multiplierFruitBonuses[carnivalFruitType.ordinal()];
         if (carnivalFruitType != CarnivalFruitType.WATERMELON) {
            return value;
         } else {
            Pair pair = this.computeAdjacentFruitStats(idx);
            double value2 = ((Number)pair.getSecond()).doubleValue() > 0.0
               ? ((Number)pair.getFirst()).doubleValue() / ((Number)pair.getSecond()).doubleValue()
               : this.computeGlobalAverageFruitValue();
            return value + 0.5 * value2;
         }
      }

      private Pair computeAdjacentFruitStats(int idx) {
         double value = 0.0;
         double value2 = 0.0;
         int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
         int index = 0;

         for (int i = idxs.length; index < i; index++) {
            int index2 = idxs[index];
            if (this.diggableMask[index2]) {
               for (Entry entry : ((Iterable<java.util.Map.Entry>)(this.getCellDistribution(index2).entrySet()))) {
                  CarnivalFruitType key = (CarnivalFruitType)entry.getKey();
                  double value3 = ((Number)entry.getValue()).doubleValue();
                  if (key.isEnabled()) {
                     value += value3 * this.baseFruitValues[key.ordinal()];
                     value2 += value3;
                  }
               }
            }
         }

         return TuplesKt.to(value, value2);
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code lIllllIIllIIlIlIllIIlIlIIllIIllIlIlIllllIlIlIIIIIlllIIllIllIlIIl}
    */
      private final native double computeGlobalAverageFruitValue();

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code lIIlIIlIIIlllllIllIIIIIlIIlIlIlIIIlllllIIIIllIlIIlIlIIlIlllIIIlI}
    */
      private final native double computeHazardPenaltyWeight();

      private double evaluateCellHeuristic(int idx, double doubleVal) {
         double value = (this.getBombProbability(idx) + this.getRumProbability(idx)) * doubleVal * 1.0;
         if (!this.coconutShieldActive) {
            value += this.getBombProbability(idx) * 0.1 * ((Number)this.computeAdjacentFruitStats(idx).getFirst()).doubleValue();
         }

         double value2 = (this.getCellProbability(idx, CarnivalFruitType.POMEGRANATE) - this.getCellProbability(idx, CarnivalFruitType.DURIAN)) * 0.5 * doubleVal;
         int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
         int index = 0;
         int index2 = 0;

         for (int i = idxs.length; index2 < i; index2++) {
            int index3 = idxs[index2];
            if (this.diggableUnknownSet.contains(index3)) {
               index++;
            }
         }

         double value3 = (double)index * 15.0 * (double)this.remainingDigs / (double)15;
         return this.computeExpectedImmediateValue(idx) - value + value2 + value3;
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code lllIllIIIIlllIlllIIlllllllIIllllIIllIlllIIlIlIlllIIlllIIlIllllII}
    */
      private final native double evaluateCellRolloutValue(int idx);

      private double computeInformationGainBonus(int idx) {
         int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
         int index = 0;
         int index2 = 0;

         for (int i = idxs.length; index2 < i; index2++) {
            int index3 = idxs[index2];
            if (this.diggableUnknownSet.contains(index3)) {
               index++;
            }
         }

         return (double)index * 15.0 * (double)this.remainingDigs / (double)15;
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code lIllIIlIIIlIIIllIIIllIIIIIllllIIllllIIllIllIllllllllIIIIIllIIIlI}
    */
      public final native FruitDiggingRecommendation solveBestDig(Integer intVal);

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc1650} ({@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       * @jniSymbol {@code IlIIIIlllllIlIlIIlIlIIIIlIllIIIIIlIlIIlllIlllIlIlIllIlIIIIIlIIll}
    */
      private final native FruitDiggingTileType selectDowsingMode(int idx);

      private static final double triangularScore(double doubleVal) {
         return 50.0 * doubleVal * (doubleVal + (double)1);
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

      public static final double accessEvaluateCellHeuristic(FruitDiggingSolver.SolverSession solverSession, int idx, double doubleVal) {
         return solverSession.evaluateCellHeuristic(idx, doubleVal);
      }

      public static final double accessComputeExpectedImmediateValue(FruitDiggingSolver.SolverSession solverSession, int idx) {
         return solverSession.computeExpectedImmediateValue(idx);
      }

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfc1650}
       * JNI Export: {@code Java_zip_nebula_client_lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll_00024llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll__00024obliqa}
       * Original Class: {@code zip/nebula/client/lIllIlIIlIlIIlllllIlIIIIlIllIIllIIIIlIIIlIIIIlIIIlIIllllIIIIIlll$llIlIIlllIIIIlllIlIIlIIIIIIIllllIllllIIIIIllIllIlIlIlllIllIllIll}
       */
      private static native void $obliqa();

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
            CarnivalFruitType carnivalFruitType = (CarnivalFruitType)obj;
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

         public RolloutSimulator(FruitDiggingSolver.SolverSession this0, CarnivalFruitType[] sampledAssignment2, int idx) {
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

         private CarnivalFruitType resolveTileType(int idx) {
            CarnivalFruitType carnivalFruitType = FruitDiggingSolver.SolverSession.accessKnownTypes(this.this$0)[idx];
            if (carnivalFruitType == null) {
               carnivalFruitType = this.sampledAssignment[FruitDiggingSolver.SolverSession.accessCellToUnknownIndex(this.this$0)[idx]];
            }

            return carnivalFruitType;
         }

         private double estimateDynamicExpectedPoints(int idx) {
            return FruitDiggingSolver.SolverSession.accessStaticExpectedPoints(this.this$0)[idx]
               + FruitDiggingSolver.SolverSession.accessProbabilityMatrix(this.this$0)[idx][CarnivalFruitType.APPLE.ordinal()] * 100.0 * (double)(this.applesDug + 1)
               + FruitDiggingSolver.SolverSession.accessProbabilityMatrix(this.this$0)[idx][CarnivalFruitType.CHERRY.ordinal()] * (200.0 + 300.0 * (double)this.cherriesDug);
         }

         private void collectFruit(int idx, double doubleVal) {
            CarnivalFruitType carnivalFruitType = this.resolveTileType(idx);
            switch (carnivalFruitType) {
               case APPLE:
                  double totalScore2 = this.totalScore;
                  this.applesDug++;
                  this.totalScore = totalScore2 + 100.0 * (double)this.applesDug * doubleVal;
                  break;
               case CHERRY:
                  double totalScore3 = this.totalScore;
                  int index = this.cherriesDug++;
                  this.totalScore = totalScore3 + (200.0 + 300.0 * (double)index) * doubleVal;
                  break;
               case POMEGRANATE:
                  this.totalScore = this.totalScore + (double)carnivalFruitType.getCount() * doubleVal;
                  this.multiplier *= 1.5;
                  break;
               case DURIAN:
                  this.totalScore = this.totalScore + (double)carnivalFruitType.getCount() * doubleVal;
                  this.multiplier *= 0.5;
                  break;
               case COCONUT:
                  this.totalScore = this.totalScore + (double)carnivalFruitType.getCount() * doubleVal;
                  this.coconutShield = true;
                  break;
               case WATERMELON:
                  this.totalScore = this.totalScore + (double)carnivalFruitType.getCount() * doubleVal;
                  this.triggerWatermelonBonus(idx);
                  break;
               default:
                  this.totalScore = this.totalScore + (double)carnivalFruitType.getCount() * doubleVal;
            }
         }

         private void triggerWatermelonBonus(int idx) {
            int index = -1;
            int index2 = 0;
            int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
            int index3 = 0;

            for (int i = idxs.length; index3 < i; index3++) {
               int index4 = idxs[index3];
               if (this.remainingDiggable[index4] && this.resolveTileType(index4).isEnabled()) {
                  if (this.rng.nextInt(++index2) == 0) {
                     index = index4;
                  }
               }
            }

            if (index < 0) {
               for (int j = 0; j < 49; j++) {
                  if (this.remainingDiggable[j] && this.resolveTileType(j).isEnabled()) {
                     if (this.rng.nextInt(++index2) == 0) {
                        index = j;
                     }
                  }
               }
            }

            if (index >= 0) {
               this.remainingDiggable[index] = false;
               this.collectFruit(index, 0.5);
            }
         }

         private void digCell(int idx) {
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
                     byte sizeDp = 2;

                     for (int i = 0; i < sizeDp; i++) {
                        int index = -1;
                        int index2 = 0;
                        int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
                        int index3 = 0;

                        for (int j = idxs.length; index3 < j; index3++) {
                           int index4 = idxs[index3];
                           if (this.remainingDiggable[index4] && this.resolveTileType(index4) != CarnivalFruitType.BOMB) {
                              if (this.rng.nextInt(++index2) == 0) {
                                 index = index4;
                              }
                           }
                        }

                        if (index >= 0) {
                           this.remainingDiggable[index] = false;
                        }
                     }
                  }
               case RUM:
                  break;
               default:
                  this.collectFruit(idx, multiplier2);
            }
         }

         private int chooseNextCell() {
            int idx = 0;

            for (int i = 0; i < 49; i++) {
               if (this.remainingDiggable[i]) {
                  FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[idx++] = i;
               }
            }

            if (idx == 0) {
               return -1;
            } else {
               int index = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[0];
               if (this.digsLeft != 1 && !(this.multiplier > 1.0)) {
                  if (this.multiplier < 1.0) {
                     int index2 = 1;

                     for (int j = idx; index2 < j; index2++) {
                        if (computePenaltyAdjustedCost(this, this.this$0, FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index2])
                           < computePenaltyAdjustedCost(this, this.this$0, index)) {
                           index = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index2];
                        }
                     }

                     return index;
                  } else {
                     int index3 = 0;

                     for (int k = idx; index3 < k; index3++) {
                        FruitDiggingSolver.SolverSession.accessRolloutScoreBuffer(this.this$0)[FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index3]] = this.estimateDynamicExpectedPoints(
                              FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index3]
                           )
                           - FruitDiggingSolver.SolverSession.accessHazardProbabilities(this.this$0)[FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index3]] * 250.0;
                     }

                     index3 = Math.min(this.digsLeft, idx);

                     for (int m = 0; m < index3; m++) {
                        int index4 = m;
                        int index5 = m + 1;

                        for (int n = idx; index5 < n; index5++) {
                           if (FruitDiggingSolver.SolverSession.accessRolloutScoreBuffer(this.this$0)[FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index5]]
                              > FruitDiggingSolver.SolverSession.accessRolloutScoreBuffer(this.this$0)[FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index4]]) {
                              index4 = index5;
                           }
                        }

                        index5 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[m];
                        FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[m] = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index4];
                        FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index4] = index5;
                     }

                     int index6 = -1;
                     double value = 0.0;

                     for (int i2 = 0; i2 < index3; i2++) {
                        int index7 = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[i2];
                        if (FruitDiggingSolver.SolverSession.accessProbabilityMatrix(this.this$0)[index7][CarnivalFruitType.POMEGRANATE.ordinal()] >= 0.9) {
                           index6 = index7;
                        } else if (FruitDiggingSolver.SolverSession.accessHazardProbabilities(this.this$0)[index7] < 0.1) {
                           value = Math.max(value, this.estimateDynamicExpectedPoints(index7));
                        }
                     }

                     if (index6 >= 0 && value >= 300.0) {
                        return index6;
                     } else {
                        index = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[0];

                        for (int i3 = 1; i3 < index3; i3++) {
                           if (this.estimateDynamicExpectedPoints(FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[i3]) < this.estimateDynamicExpectedPoints(index)) {
                              index = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[i3];
                           }
                        }

                        return index;
                     }
                  }
               } else {
                  int index8 = 1;

                  for (int i4 = idx; index8 < i4; index8++) {
                     if (this.estimateDynamicExpectedPoints(FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index8]) > this.estimateDynamicExpectedPoints(index)) {
                        index = FruitDiggingSolver.SolverSession.accessRolloutCandidateBuffer(this.this$0)[index8];
                     }
                  }

                  return index;
               }
            }
         }

         public final double simulateFromInitialDig(int idx) {
            this.digCell(idx);

            while (this.digsLeft > 0) {
               int index = this.chooseNextCell();
               if (index < 0) {
                  break;
               }

               this.digCell(index);
            }

            return this.totalScore;
         }

         private static final double computePenaltyAdjustedCost(FruitDiggingSolver.SolverSession.RolloutSimulator rolloutSimulator, FruitDiggingSolver.SolverSession solverSession, int idx) {
            return (1.0 - rolloutSimulator.multiplier) * rolloutSimulator.estimateDynamicExpectedPoints(idx) + FruitDiggingSolver.SolverSession.accessHazardProbabilities(solverSession)[idx] * 250.0;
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
         int index = 0;

         for (int i = idxs.length; index < i; index++) {
            int index2 = idxs[index];
            if (carnivalFruitTypes[index2] == CarnivalFruitType.BOMB) {
               idx++;
            }
         }

         return idx == this.expectedBombs;
      }
   }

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

      public FruitDiggingCell(
         CarnivalFruitType revealedFruit2, boolean hasRumbleHint2, boolean isDug2, Integer distanceHint2, CarnivalFruitType primaryHintFruit2, CarnivalFruitType secondaryHintFruit2, boolean isBombWarning2, int[] relatedCellIndices2, int row2, int column2, boolean isClueCell2
      ) {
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
