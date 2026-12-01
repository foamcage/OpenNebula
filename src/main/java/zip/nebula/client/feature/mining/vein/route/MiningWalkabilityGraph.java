package zip.nebula.client.feature.mining.vein.route;

import java.util.Set;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.PriorityQueue;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.pathfinding.grid.PathNodeGrid;
import zip.nebula.client.util.world.BlockArea;
import zip.nebula.client.util.world.BlockPosCodec;
import zip.nebula.client.util.world.PackedBlockPos;

import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftBounds;
public final class MiningWalkabilityGraph {
   public final PathNodeGrid blockLookup;
   public final BlockArea searchBounds;
   public final HashMap standableHeights;
   public final HashMap outgoingEdgesCache;
   public final Map standableHeightsView;
   public HashMap reverseAdjacency;
   public HashMap pendingReverseAdjacency;
   public long[] reverseBuildNodes;
   public int reverseBuildCursor;
   public static final long[] EMPTY_NEIGHBORS = new long[0];
   public static final int[][] HORIZONTAL_DIRECTIONS;

   public MiningWalkabilityGraph(PathNodeGrid blockLookup2, BlockArea searchBounds2) {
      this.blockLookup = blockLookup2;
      this.searchBounds = searchBounds2;
      this.standableHeights = new HashMap();
      this.outgoingEdgesCache = new HashMap();
      this.standableHeightsView = this.standableHeights;
   }

   public MiningWalkabilityGraph(PathNodeGrid pathNodeGrid, BlockArea blockArea, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         blockArea = MineshaftBounds.INSTANCE.getINNER_AREA();
      }

      this(pathNodeGrid, blockArea);
   }

   public final BlockArea getSearchBounds() {
      return this.searchBounds;
   }

   public final Map getStandableHeightsView() {
      return this.standableHeightsView;
   }

   public final void rebuildAllSlices() {
      this.clear();
      int minX = this.searchBounds.getMinX();
      int maxX = this.searchBounds.getMaxX();
      for (; minX <= maxX; minX++) {
            this.scanSliceX(minX);
      }
   }

   public final void clear() {
      this.standableHeights.clear();
      this.outgoingEdgesCache.clear();
      this.resetReverseGraph();
   }

   public final void scanSliceX(int idx) {
      int minY = this.searchBounds.getMinY();
      int maxY = this.searchBounds.getMaxY();
      for (; minY <= maxY; minY++) {
            int minZ = this.searchBounds.getMinZ();
            int maxZ = this.searchBounds.getMaxZ();
            for (; minZ <= maxZ; minZ++) {
                  Double value = this.computeStandableHeight(idx, minY, minZ);
                  if (value != null) {
                     double value2 = value.doubleValue();
                     this.standableHeights.put(BlockPosCodec.INSTANCE.resolveTimestamp(idx, minY, minZ), value2);
                  }

            }

      }
   }

   public final Double getStandableHeight(long longVal) {
      return (Double)this.standableHeights.get(longVal);
   }

   public final Double computeStandableHeight(int idx, int index, int offset) {
      PathBlockInfo nodeState = this.blockLookup.getNodeState(idx, index, offset);
      double value;
      if (nodeState.isClimbable()) {
         PathBlockInfo nodeState2 = this.blockLookup.getNodeState(idx, index - 1, offset);
         if (nodeState2.isClimbable() || nodeState2.getMinY() < 0.999999) {
            return null;
         }

         value = (double)(index - 1) + nodeState2.getMinY();
      } else {
         double minY = nodeState.getMinY();
         if (nodeState.getMaxY() > 1.0E-6 || minY >= 0.999999 || minY <= 1.0E-6) {
            return null;
         }

         value = (double)index + minY;
      }

      double value2 = value;
      return this.measureHeadroomCeiling(idx, index, offset, value2) >= 1.7999990000000001 ? value2 : null;
   }

   private double measureHeadroomCeiling(int idx, int offset, int step, double doubleVal) {
      int index = offset + 1;

      while (true) {
         PathBlockInfo nodeState = this.blockLookup.getNodeState(idx, index, step);
         if (!nodeState.isClimbable()) {
            return (double)index + nodeState.getMaxY() - doubleVal;
         }

         if ((double)(index + 1) - doubleVal >= 1.8) {
            return (double)(index + 1) - doubleVal;
         }

         index++;
      }
   }

   public final boolean isPassable(int idx, int index, int offset) {
      return this.blockLookup.getNodeState(idx, index, offset).isClimbable();
   }

   public final void invalidateColumn(int idx, int offset, int step) {
      int index = offset - 3;
      int index2 = offset + 1;
      for (; index <= index2; index++) {
            if (this.searchBounds.contains(idx, index, step)) {
               long val = BlockPosCodec.INSTANCE.resolveTimestamp(idx, index, step);
               Double value = this.computeStandableHeight(idx, index, step);
               if (value == null) {
                  this.standableHeights.remove(val);
               } else {
                  this.standableHeights.put(val, value);
               }
            }

      }

      for (int i = -1; i < 2; i++) {
         for (int j = -1; j < 2; j++) {
            int index3 = offset - 13;
            int index4 = this.searchBounds.getMaxY() + 1;
            for (; index3 <= index4; index3++) {
                  this.outgoingEdgesCache.remove(BlockPosCodec.INSTANCE.resolveTimestamp(idx + i, index3, step + j));
            }
         }
      }

      this.resetReverseGraph();
   }

   private void resetReverseGraph() {
      this.reverseAdjacency = null;
      this.pendingReverseAdjacency = null;
      this.reverseBuildNodes = null;
   }

   public final boolean stepBuildReverseGraph(long longVal) {
      if (this.reverseAdjacency != null) {
         return true;
      } else {
         long nowNanos = System.nanoTime();
         Object reverseBuildNodes2 = this.reverseBuildNodes;
         if (this.reverseBuildNodes == null) {
            long[] longVals = CollectionsKt.toLongArray(this.standableHeights.keySet());
            this.reverseBuildNodes = longVals;
            this.pendingReverseAdjacency = new HashMap();
            this.reverseBuildCursor = 0;
            reverseBuildNodes2 = longVals;
         }

         long[] longVals2 = ((long[]) reverseBuildNodes2);
         HashMap pendingReverseAdjacency2 = this.pendingReverseAdjacency;

         while (this.reverseBuildCursor < longVals2.length) {
            int idx = this.reverseBuildCursor++;
            long val = longVals2[idx];
            long[] neighbors = this.getNeighbors(val);
            int index = 0;

            for (int i = neighbors.length; index < i; index++) {
               long val2 = neighbors[index];
               Map map = pendingReverseAdjacency2;
               Long val3 = val2;
               Object obj = map.get(val3);
               if (obj == null) {
                  Object list = new ArrayList(4);
                  map.put(val3, ((ArrayList) list));
                  reverseBuildNodes2 = (list);
               } else {
                  reverseBuildNodes2 = obj;
               }

               Object collection = (reverseBuildNodes2);
               val3 = val;
               ((Collection) collection).add(val3);
            }

            if (this.reverseBuildCursor % 256 == 0 && System.nanoTime() - nowNanos >= longVal) {
               return false;
            }
         }

         HashMap map2 = new HashMap(pendingReverseAdjacency2.size() * 2);
         HashMap map3 = map2;
         Map map4 = pendingReverseAdjacency2;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map4.entrySet()))) {
            long val4 = ((Number)entry.getKey()).longValue();
            ArrayList value = (ArrayList)entry.getValue();
            map3.put(val4, CollectionsKt.toLongArray(value));
         }

         this.reverseAdjacency = map2;
         this.pendingReverseAdjacency = null;
         this.reverseBuildNodes = null;
         return true;
      }
   }

   public final Map computeReverseDistances(Collection collection) {
      while (!this.stepBuildReverseGraph(Long.MAX_VALUE)) {
      }

      HashMap reverseAdjacency2 = this.reverseAdjacency;
      HashMap map = new HashMap();
      PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpFirst = (Comparable)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getFirst());
      }));
      Iterator it = collection.iterator();

      while (it.hasNext()) {
         long val = ((Number)it.next()).longValue();
         if (this.standableHeights.containsKey(val)) {
            map.put(val, 0.0);
            priorityQueue.add(TuplesKt.to(0.0, val));
         }
      }

      while (!priorityQueue.isEmpty()) {
         Pair pair = (Pair)priorityQueue.poll();
         double value = ((Number)pair.component1()).doubleValue();
         long val2 = ((Number)pair.component2()).longValue();
         Double value2 = (Double)map.get(val2);
         if (value2 != null && !(value > value2)) {
            long[] longVals = (long[])reverseAdjacency2.get(val2);
            if (longVals != null) {
               long[] longVals2 = longVals;
               int idx = 0;

               for (int i = longVals2.length; idx < i; idx++) {
                  long val3 = longVals2[idx];
                  double value3 = value + this.edgeDistance(val3, val2);
                  value2 = (Double)map.get(val3);
                  if (value3 < (value2 != null ? value2 : Double.MAX_VALUE)) {
                     map.put(val3, value3);
                     priorityQueue.add(TuplesKt.to(value3, val3));
                  }
               }
            }
         }
      }

      return map;
   }

   public final Map computeForwardDistances(long longVal) {
      HashMap map = new HashMap();
      if (!this.standableHeights.containsKey(longVal)) {
         return map;
      } else {
         PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Pair cmpPair = (Pair)_cmpA2;
         Comparable cmpFirst = (Comparable)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB2;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getFirst());
      }));
         map.put(longVal, 0.0);
         priorityQueue.add(TuplesKt.to(0.0, longVal));

         while (!priorityQueue.isEmpty()) {
            Pair pair = (Pair)priorityQueue.poll();
            double value = ((Number)pair.component1()).doubleValue();
            long val = ((Number)pair.component2()).longValue();
            Double value2 = (Double)map.get(val);
            if (value2 != null && !(value > value2)) {
               long[] neighbors = this.getNeighbors(val);
               int idx = 0;

               for (int i = neighbors.length; idx < i; idx++) {
                  long val2 = neighbors[idx];
                  double value3 = value + this.edgeDistance(val, val2);
                  value2 = (Double)map.get(val2);
                  if (value3 < (value2 != null ? value2 : Double.MAX_VALUE)) {
                     map.put(val2, value3);
                     priorityQueue.add(TuplesKt.to(value3, val2));
                  }
               }
            }
         }

         return map;
      }
   }

   public final double edgeDistance(long longVal, long longVal2) {
      double value = (double)(BlockPosCodec.INSTANCE.resolveCount(longVal2) - BlockPosCodec.INSTANCE.resolveCount(longVal));
      double value2 = ((Number)MapsKt.getValue(this.standableHeights, Long.valueOf(longVal2))).doubleValue()
         - ((Number)MapsKt.getValue(this.standableHeights, Long.valueOf(longVal))).doubleValue();
      double value3 = (double)(BlockPosCodec.INSTANCE.resolveCountSecondary(longVal2) - BlockPosCodec.INSTANCE.resolveCountSecondary(longVal));
      return Math.sqrt(value * value + value2 * value2 + value3 * value3);
   }

   public final boolean hasVerticalClearance(long longVal, double doubleVal) {
      Double value = (Double)this.standableHeights.get(longVal);
      if (value == null) {
         return false;
      } else {
         double value2 = value;
         int idx = BlockPosCodec.INSTANCE.resolveCount(longVal);
         int index = BlockPosCodec.INSTANCE.resolveCountSecondary(longVal);
         int index2 = (int)Math.floor(value2);
         int index3 = (int)Math.floor(value2 + doubleVal - 1.0E-6);
         for (; index2 <= index3; index2++) {
               PathBlockInfo nodeState = this.blockLookup.getNodeState(idx, index2, index);
               if (!nodeState.isClimbable() && nodeState.getMinY() > value2 - (double)index2 + 1.0E-6) {
                  return false;
               }

         }

         return true;
      }
   }

   public final long[] getNeighbors(long longVal) {
      Map outgoingEdgesCache2 = this.outgoingEdgesCache;
      Long val = longVal;
      Object obj = outgoingEdgesCache2.get(val);
      Object item;
      if (obj == null) {
         long[] longVals = this.computeNeighbors(longVal);
         outgoingEdgesCache2.put(val, longVals);
         item = longVals;
      } else {
         item = obj;
      }

      return (long[])item;
   }

   private long[] computeNeighbors(long longVal) {
      Double value = (Double)this.standableHeights.get(longVal);
      if (value == null) {
         return EMPTY_NEIGHBORS;
      } else {
         double value2 = value;
         int idx = BlockPosCodec.INSTANCE.resolveCount(longVal);
         int index = BlockPosCodec.INSTANCE.resolveCountPrimary(longVal);
         int index2 = BlockPosCodec.INSTANCE.resolveCountSecondary(longVal);
         LinkedHashSet set = new LinkedHashSet();
         boolean flag = this.isPassable(idx, index + 2, index2) && (value2 - (double)index < 0.2 || this.isPassable(idx, index + 3, index2));
         int[][] idxsArr = HORIZONTAL_DIRECTIONS;
         int index3 = 0;

         for (int i = ((Object[])idxsArr).length; index3 < i; index3++) {
            int[] idxs = idxsArr[index3];
            int index4 = idxs[0];
            int index5 = idxs[1];
            int index6 = idx + index4;
            int index7 = index2 + index5;
            if (index4 == 0
               || index5 == 0
               || this.isPassable(index6, index + 1, index2)
                  && this.isPassable(idx, index + 1, index7)
                  && this.isDiagonalCornerClear(index6, index, index2, value2 - (double)index)
                  && this.isDiagonalCornerClear(idx, index, index7, value2 - (double)index)) {
               int index8 = index - 1;
               int index9 = index + 1;
               for (; index8 <= index9; index8++) {
                     long val = BlockPosCodec.INSTANCE.resolveTimestamp(index6, index8, index7);
                     value = (Double)this.standableHeights.get(val);
                     if (value != null) {
                        double value3 = value;
                        double value4 = value3 - value2;
                        if (!(value4 > 1.25) && !(value4 < -0.6) && (!(value4 > 0.6) || flag)) {
                           set.add(val);
                        }
                     }

               }

               if (this.isPassable(index6, index, index7) && this.isPassable(index6, index + 1, index7)) {
                  for (int j = index - 1; j >= this.searchBounds.getMinY() - 1; j--) {
                     long val2 = BlockPosCodec.INSTANCE.resolveTimestamp(index6, j, index7);
                     if (this.standableHeights.containsKey(val2)) {
                        set.add(val2);
                        break;
                     }

                     if (!this.isPassable(index6, j, index7)) {
                        break;
                     }
                  }
               }
            }
         }

         set.remove(Long.valueOf(longVal));
         return CollectionsKt.toLongArray(set);
      }
   }

   private boolean isDiagonalCornerClear(int idx, int index, int offset, double doubleVal) {
      PathBlockInfo nodeState = this.blockLookup.getNodeState(idx, index, offset);
      return nodeState.isClimbable() || nodeState.getMinY() <= doubleVal + 0.6;
   }

   public final Long findNearestStandableNode(double doubleVal, double doubleVal2, double doubleVal3) {
      int idx = (int)Math.floor(doubleVal);
      int index = (int)Math.floor(doubleVal2 + 0.001);
      int index2 = (int)Math.floor(doubleVal3);

      for (int i = 0; i < 41; i++) {
         int index3 = index - i;
         if (index3 < this.searchBounds.getMinY()) {
            break;
         }

         long val = BlockPosCodec.INSTANCE.resolveTimestamp(idx, index3, index2);
         if (this.standableHeights.containsKey(val)) {
            return val;
         }

         if (i > 0 && !this.isPassable(idx, index3, index2)) {
            break;
         }
      }

      Long val2 = null;
      double MAX_VALUE = Double.MAX_VALUE;

      for (int j = -2; j < 3; j++) {
         for (int k = -2; k < 3; k++) {
            for (int m = -2; m < 3; m++) {
               long val3 = BlockPosCodec.INSTANCE.resolveTimestamp(idx + j, index + k, index2 + m);
               Double value = (Double)this.standableHeights.get(val3);
               if (value != null) {
                  double value2 = value;
                  double value3 = (double)(idx + j) + 0.5 - doubleVal;
                  double value4 = value2 - doubleVal2;
                  double value5 = (double)(index2 + m) + 0.5 - doubleVal3;
                  double value6 = value3 * value3 + value4 * value4 + value5 * value5;
                  if (value6 < MAX_VALUE) {
                     MAX_VALUE = value6;
                     val2 = val3;
                  }
               }
            }
         }
      }

      return val2;
   }

   public final WalkabilityAnalysis analyzeReachability(long longVal) {
      int[] idxs = null;
      double[] doubleVals = null;
      if (!this.standableHeights.containsKey(longVal)) {
         return new WalkabilityAnalysis(
            longVal, SetsKt.emptySet(), MapsKt.emptyMap(), MapsKt.emptyMap(), SetsKt.emptySet(), CollectionsKt.emptyList(), MapsKt.emptyMap()
         );
      } else {
         HashMap map = new HashMap();
         ArrayList list = new ArrayList();
         ArrayList list2 = new ArrayList();
         map.put(longVal, 0);
         list.add(longVal);

         for (int i = 0; i < list.size(); i++) {
            long[] neighbors = this.getNeighbors(((Number)list.get(i)).longValue());
            list2.add(neighbors);
            int idx = 0;

            for (int j = neighbors.length; idx < j; idx++) {
               long val = neighbors[idx];
               if (!map.containsKey(val)) {
                  map.put(val, list.size());
                  list.add(val);
               }
            }
         }

         Iterable iterable = list2;
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         int index = 0;

         for (Object item : iterable) {
            long[] longVals = (long[])item;
            int index2 = 0;
            int length = longVals.length;

            int[] idxs2;
            for (idxs2 = new int[length]; index2 < length; index2++) {
               idxs2[index2] = ((Number)MapsKt.getValue(map, Long.valueOf(longVals[index2]))).intValue();
            }

            list3.add(idxs2);
         }

         List list4 = (List)list3;
         int count = list.size();
         int[] idxs3 = new int[count + 1];

         for (int[] idxs4 : ((Iterable<int[]>)(list4))) {
            index = 0;

            for (int k = idxs4.length; index < k; index++) {
               int index3 = idxs4[index];
               int index4 = index3 + 1;
               int index5 = idxs3[index4]++;
            }
         }

         int index6 = 1;
         for (; index6 <= count; index6++) {
               idxs3[index6] += idxs3[index6 - 1];
                        }

         int[] idxs5 = Arrays.copyOf(idxs3, idxs3.length);
         int[] idxs6 = new int[idxs3[count]];

         for (int m = 0; m < count; m++) {
            int[] idxs7 = (int[])list4.get(m);
            int index7 = 0;

            for (int n = idxs7.length; index7 < n; index7++) {
               int index8 = idxs7[index7];
               int index9 = idxs5[index8]++;
               idxs6[index9] = m;
            }
         }

         int[] idxs8 = this.computeStronglyConnectedComponents(list4);
         int[] idxs9 = new int[ArraysKt.maxOrThrow(idxs8) + 1];
         int index10 = 0;

         for (int i2 = idxs8.length; index10 < i2; index10++) {
            int index11 = idxs8[index10];
            int index12 = idxs9[index11]++;
         }

         Iterable indices = ArraysKt.getIndices(idxs9);
         indices = CollectionsKt.sortedWith(indices, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         int cmpIdx = ((Number)_cmpB3).intValue();
         Comparable cmpComparable = (idxs9)[cmpIdx];
         cmpIdx = ((Number)_cmpA3).intValue();
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, (idxs9)[cmpIdx]);
      }));
         Collection list5 = new ArrayList();
         int index13 = 0;
         int index14 = 0;

         for (Object item2 : indices) {
            int index15 = index14++;
            if (index15 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            int index16 = ((Number)item2).intValue();
            if (index15 == 0 || idxs9[index16] >= 64) {
               list5.add(item2);
            }
         }

         List list6 = (List)list5;
         int[] idxs10 = new int[]{idxs8[0]};
         boolean[] flags = this.findReverseReachable(idxs8, idxs10, idxs3, idxs6);
         int index17 = 0;

         for (idxs = new int[count]; index17 < count; index17++) {
            idxs[index17] = -1;
         }

         int[] idxs11 = idxs;
         Iterator it = list6.iterator();
         int index18 = 0;

         while (it.hasNext()) {
            index13 = index18++;
            int index19 = ((Number)it.next()).intValue();
            int[] idxs12 = new int[]{index19};
            boolean[] flags2 = this.findReverseReachable(idxs8, idxs12, idxs3, idxs6);

            for (int i3 = 0; i3 < count; i3++) {
               if (flags2[i3] && idxs11[i3] == -1) {
                  idxs11[i3] = index13;
               }
            }
         }

         int index20 = 0;

         for (doubleVals = new double[count]; index20 < count; index20++) {
            doubleVals[index20] = Double.MAX_VALUE;
         }

         double[] doubleVals2 = doubleVals;
         doubleVals[0] = 0.0;
         PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         Pair cmpPair = (Pair)_cmpA4;
         Comparable cmpFirst = (Comparable)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB4;
         Comparable cmpComparable3 = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable3, (Comparable)cmpPair.getFirst());
      }));
         priorityQueue.add(TuplesKt.to(0.0, 0));

         while (!priorityQueue.isEmpty()) {
            Pair pair = (Pair)priorityQueue.poll();
            double value = ((Number)pair.component1()).doubleValue();
            index14 = ((Number)pair.component2()).intValue();
            if (!(value > doubleVals2[index14])) {
               long val2 = ((Number)list.get(index14)).longValue();
               double value2 = ((Number)MapsKt.getValue(this.standableHeights, Long.valueOf(val2))).doubleValue();
               int[] idxs13 = (int[])list4.get(index14);
               int index21 = 0;

               for (int i4 = idxs13.length; index21 < i4; index21++) {
                  int index22 = idxs13[index21];
                  if (flags[index22] || idxs11[index22] != -1) {
                     long val3 = ((Number)list.get(index22)).longValue();
                     double value3 = (double)(BlockPosCodec.INSTANCE.resolveCount(val3) - BlockPosCodec.INSTANCE.resolveCount(val2));
                     double value4 = ((Number)MapsKt.getValue(this.standableHeights, Long.valueOf(val3))).doubleValue() - value2;
                     double value5 = (double)(BlockPosCodec.INSTANCE.resolveCountSecondary(val3) - BlockPosCodec.INSTANCE.resolveCountSecondary(val2));
                     double value6 = value + Math.sqrt(value3 * value3 + value4 * value4 + value5 * value5);
                     if (value6 < doubleVals2[index22]) {
                        doubleVals2[index22] = value6;
                        priorityQueue.add(TuplesKt.to(value6, index22));
                     }
                  }
               }
            }
         }

         HashMap map2 = new HashMap();
         HashMap map3 = new HashMap();
         HashSet set = new HashSet();
         HashMap map4 = new HashMap();
         Iterable iterable2 = list6;
         Collection list7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item3 : iterable2) {
            int index23 = ((Number)item3).intValue();
            list7.add(new ArrayList());
         }

         List list8 = (List)list7;

         for (int i5 = 0; i5 < count; i5++) {
            long val4 = ((Number)list.get(i5)).longValue();
            if (doubleVals2[i5] < Double.MAX_VALUE) {
               if (flags[i5] || idxs11[i5] == 0) {
                  map2.put(val4, doubleVals2[i5]);
               }

               if (flags[i5] || idxs11[i5] >= 0) {
                  map3.put(val4, doubleVals2[i5]);
               }
            }

            if (flags[i5]) {
               set.add(val4);
            }

            if (idxs11[i5] >= 0) {
               map4.put(val4, idxs11[i5]);
            }

            int index24 = list6.indexOf(idxs8[i5]);
            if (index24 >= 0) {
               ((Collection)list8.get(index24)).add(val4);
            }
         }

         return new WalkabilityAnalysis(longVal, map.keySet(), map2, map3, set, list8, map4);
      }
   }

   private boolean[] findReverseReachable(int[] idxs, int[] idxs2, int[] idxs3, int[] idxs4) {
      boolean[] flags = new boolean[idxs.length];
      ArrayDeque arrayDeque = new ArrayDeque();
      int idx = 0;

      for (int i = idxs.length; idx < i; idx++) {
         if (ArraysKt.contains(idxs2, idxs[idx])) {
            flags[idx] = true;
            arrayDeque.addLast(idx);
         }
      }

      while (!arrayDeque.isEmpty()) {
         idx = ((Number)arrayDeque.removeFirst()).intValue();
         int index = idxs3[idx];

         for (int j = idxs3[idx + 1]; index < j; index++) {
            int index2 = idxs4[index];
            if (!flags[index2]) {
               flags[index2] = true;
               arrayDeque.addLast(index2);
            }
         }
      }

      return flags;
   }

   private int[] computeStronglyConnectedComponents(List list) {
      int count = list.size();
      int idx = 0;

      int[] idxs;
      for (idxs = new int[count]; idx < count; idx++) {
         idxs[idx] = -1;
      }

      int[] idxs2 = idxs;
      int[] idxs3 = new int[count];
      boolean[] flags = new boolean[count];
      int[] idxs4 = new int[count];
      int index = 0;
      int index2 = 0;

      int[] idxs5;
      for (idxs5 = new int[count]; index2 < count; index2++) {
         idxs5[index2] = -1;
      }

      int[] idxs6 = idxs5;
      index2 = 0;
      int index3 = 0;
      int[] idxs7 = new int[count];
      int[] idxs8 = new int[count];
      int index4 = 0;

      for (int i = 0; i < count; i++) {
         if (idxs2[i] == -1) {
            idxs2[i] = index2;
            idxs3[i] = index2++;
            idxs4[index++] = i;
            flags[i] = true;
            idxs7[0] = i;
            idxs8[0] = 0;
            index4 = 1;

            while (index4 > 0) {
               int index5 = idxs7[index4 - 1];
               int[] idxs9 = (int[])list.get(index5);
               if (idxs8[index4 - 1] < idxs9.length) {
                  int index6 = index4 - 1;
                  int index7 = idxs8[index6]++;
                  int index8 = idxs9[index7];
                  if (idxs2[index8] == -1) {
                     idxs2[index8] = index2;
                     idxs3[index8] = index2++;
                     idxs4[index++] = index8;
                     flags[index8] = true;
                     idxs7[index4] = index8;
                     idxs8[index4] = 0;
                     index4++;
                  } else if (flags[index8]) {
                     idxs3[index5] = Math.min(idxs3[index5], idxs2[index8]);
                  }
               } else {
                  if (idxs3[index5] == idxs2[index5]) {
                     int index9;
                     do {
                        index9 = idxs4[--index];
                        flags[index9] = false;
                        idxs6[index9] = index3;
                     } while (index9 != index5);

                     index3++;
                  }

                  if (--index4 > 0) {
                     idxs3[idxs7[index4 - 1]] = Math.min(idxs3[idxs7[index4 - 1]], idxs3[index5]);
                  }
               }
            }
         }
      }

      return idxs6;
   }

   static {
      int[][] idxsArr = new int[8][];
      int[] idxs = new int[]{1, 0};
      idxsArr[0] = idxs;
      idxs = new int[]{-1, 0};
      idxsArr[1] = idxs;
      idxs = new int[]{0, 1};
      idxsArr[2] = idxs;
      idxs = new int[]{0, -1};
      idxsArr[3] = idxs;
      idxs = new int[]{1, 1};
      idxsArr[4] = idxs;
      idxs = new int[]{1, -1};
      idxsArr[5] = idxs;
      idxs = new int[]{-1, 1};
      idxsArr[6] = idxs;
      idxs = new int[]{-1, -1};
      idxsArr[7] = idxs;
      HORIZONTAL_DIRECTIONS = idxsArr;
   }






   public MiningWalkabilityGraph(PathNodeGrid pathNodeGrid) {
      this(pathNodeGrid, (BlockArea) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

    public static final class WalkabilityAnalysis {
       public final long startNode;
       public final Set reachableNodes;
       public final Map primaryDistances;
       public final Map allSafeDistances;
       public final Set returnableToStart;
       public final List majorComponents;
       public final Map componentByNode;

       public WalkabilityAnalysis(long startNode2, Set reachableNodes2, Map primaryDistances2, Map allSafeDistances2, Set returnableToStart2, List majorComponents2, Map componentByNode2) {
          this.startNode = startNode2;
          this.reachableNodes = reachableNodes2;
          this.primaryDistances = primaryDistances2;
          this.allSafeDistances = allSafeDistances2;
          this.returnableToStart = returnableToStart2;
          this.majorComponents = majorComponents2;
          this.componentByNode = componentByNode2;
       }

       public final Set getReachableNodes() {
          return this.reachableNodes;
       }
    }
}
