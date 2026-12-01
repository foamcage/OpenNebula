package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.mining.vein.route.MiningWalkabilityGraph;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.vein.solver.VeinDistanceGraph;
import zip.nebula.client.util.world.BlockPosCodec;

public final class NavDistanceField implements VeinDistanceGraph {
   public static final NavDistanceField.Companion COMPANION = new NavDistanceField.Companion(null);
   public final MiningWalkabilityGraph navGraph;
   public final ShaftPoint goalPosition;
   public final Map goalDistances;
   public final Long startNodeKey;
   public final Lazy reachableFromStartLazy;
   public Double startGoalDistance;
   public final Lazy greedyPathLazy;

   public NavDistanceField(MiningWalkabilityGraph navGraph2, ShaftPoint shaftPoint, ShaftPoint goalPosition2, Map goalDistances2) {
      super();
      this.navGraph = navGraph2;
      this.goalPosition = goalPosition2;
      this.goalDistances = goalDistances2;
      this.startNodeKey = this.navGraph.findNearestStandableNode(shaftPoint.getX(), shaftPoint.getY(), shaftPoint.getZ());
      this.reachableFromStartLazy = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> NavDistanceField.computeReachableFromStart(this)));
      NavDistanceField navDistanceField = this;
      Double value;
      if (this.startNodeKey != null) {
         long val = this.startNodeKey.longValue();
         value = (Double)this.goalDistances.get(val);
         navDistanceField = this;
      } else {
         value = null;
      }

      navDistanceField.startGoalDistance = value;
      this.greedyPathLazy = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> NavDistanceField.computeGreedyPath(this)));
   }

   public NavDistanceField(MiningWalkabilityGraph miningWalkabilityGraph, ShaftPoint shaftPoint, ShaftPoint shaftPoint2, double doubleVal) {
      this(miningWalkabilityGraph, shaftPoint, shaftPoint2, miningWalkabilityGraph.computeReverseDistances(COMPANION.collectGoalNodes(miningWalkabilityGraph, shaftPoint2, doubleVal)));
   }

   private Map getReachableFromStart() {
      Lazy reachableFromStartLazy2 = this.reachableFromStartLazy;
      return (Map)reachableFromStartLazy2.getValue();
   }

   @Override
   public Double getMaxReachableDistance() {
      return this.startGoalDistance;
   }

   @Override
   public List getCandidateNodes() {
      Lazy greedyPathLazy2 = this.greedyPathLazy;
      return (List)greedyPathLazy2.getValue();
   }

   @Override
   public Double getDistanceTo(ShaftPoint shaftPoint) {
      Long val = this.navGraph.findNearestStandableNode(shaftPoint.getX(), shaftPoint.getY(), shaftPoint.getZ());
      Double value;
      if (val != null) {
         long val2 = val.longValue();
         value = (Double)this.goalDistances.get(val2);
      } else {
         value = null;
      }

      return value;
   }

   @Override
   public List getNearestNodes(int idx) {
      Iterable entries = this.getReachableFromStart().entrySet();
      entries = CollectionsKt.take(CollectionsKt.sortedWith(entries, ((java.util.Comparator) (first, second) -> NavDistanceField.compareGoalDistanceEntries(this, first, second))), idx);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         Entry entry = (Entry)item;
         list.add(TuplesKt.to(this.nodeKeyToWorldPos(((Number)entry.getKey()).longValue()), entry.getValue()));
      }

      return (List)list;
   }

   @Override
   public boolean isReachable(ShaftPoint shaftPoint) {
      Long val = this.navGraph.findNearestStandableNode(shaftPoint.getX(), shaftPoint.getY(), shaftPoint.getZ());
      boolean flag;
      if (val != null) {
         long val2 = val.longValue();
         flag = this.navGraph.hasVerticalClearance(val2, 3.05);
      } else {
         flag = false;
      }

      return flag;
   }

   private ShaftPoint nodeKeyToWorldPos(long longVal) {
      return new ShaftPoint(
         (double)BlockPosCodec.INSTANCE.resolveCount(longVal) + 0.5, this.navGraph.getStandableHeight(longVal), (double)BlockPosCodec.INSTANCE.resolveCountSecondary(longVal) + 0.5
      );
   }

   public final NavDistanceField withStartPosition(ShaftPoint shaftPoint) {
      return new NavDistanceField(this.navGraph, shaftPoint, this.goalPosition, this.goalDistances);
   }

   private List reconstructGreedyPath() {
      if (this.startNodeKey == null) {
         return CollectionsKt.emptyList();
      } else {
         long startNodeKey2 = this.startNodeKey;
         Double value = (Double)this.goalDistances.get(startNodeKey2);
         if (value == null) {
            return CollectionsKt.emptyList();
         } else {
            double value2 = value;
            double value3 = 0.0;
            Pair[] pairs = new Pair[]{TuplesKt.to(this.nodeKeyToWorldPos(startNodeKey2), 0.0)};
            ArrayList list = CollectionsKt.arrayListOf(pairs);
            int idx = 0;

            while (value2 > 1.0E-6 && idx++ < 4000) {
               Long val = null;
               double MAX_VALUE = Double.MAX_VALUE;
               long[] neighbors = this.navGraph.getNeighbors(startNodeKey2);
               int index = 0;

               for (int i = neighbors.length; index < i; index++) {
                  long val2 = neighbors[index];
                  value = (Double)this.goalDistances.get(val2);
                  if (value != null) {
                     double value4 = value;
                     double value5 = this.navGraph.edgeDistance(startNodeKey2, val2) + value4;
                     if (value5 < MAX_VALUE) {
                        MAX_VALUE = value5;
                        val = val2;
                     }
                  }
               }

               if (val == null) {
                  break;
               }

               long val3 = val;
               value3 += this.navGraph.edgeDistance(startNodeKey2, val3);
               startNodeKey2 = val3;
               value2 = ((Number)this.goalDistances.get(val3)).doubleValue();
               list.add(TuplesKt.to(this.nodeKeyToWorldPos(val3), value3));
            }

            return list;
         }
      }
   }

   public static final Map computeReachableFromStart(NavDistanceField navDistanceField) {
      if (navDistanceField.startNodeKey != null) {
         Long startNodeKey2 = navDistanceField.startNodeKey;
         MiningWalkabilityGraph navGraph2 = navDistanceField.navGraph;
         long val = startNodeKey2.longValue();
         Map map = navGraph2.computeForwardDistances(val);
         if (map != null) {
            return map;
         }
      }

      return MapsKt.emptyMap();
   }

   public static final List computeGreedyPath(NavDistanceField navDistanceField) {
      return navDistanceField.reconstructGreedyPath();
   }

   public static final ShaftPoint accessNodeKeyToWorldPos(NavDistanceField navDistanceField, long longVal) {
      return navDistanceField.nodeKeyToWorldPos(longVal);
   }

   public static final ShaftPoint accessGoalPosition(NavDistanceField navDistanceField) {
      return navDistanceField.goalPosition;
   }

   public static int compareGoalDistanceEntries(NavDistanceField capTarget, Object obj, Object obj2) {
      Entry entry = (Entry)obj;
         Comparable comparable = NavDistanceField.accessNodeKeyToWorldPos(capTarget, ((Number)entry.getKey()).longValue())
            .distanceTo(NavDistanceField.accessGoalPosition(capTarget));
         entry = (Entry)obj2;
         Comparable comparable2 = comparable;
         return ComparisonsKt.compareValues(
            comparable2,
            NavDistanceField.accessNodeKeyToWorldPos(capTarget, ((Number)entry.getKey()).longValue()).distanceTo(NavDistanceField.accessGoalPosition(capTarget))
         );
   }

   public static final class Companion {
      public Companion() {
      }

      public final List collectGoalNodes(MiningWalkabilityGraph miningWalkabilityGraph, ShaftPoint shaftPoint, double doubleVal) {
         ArrayList list = new ArrayList();
         int idx = (int)Math.ceil(doubleVal) + 1;
         int index = (int)Math.floor(shaftPoint.getX());
         int index2 = (int)Math.floor(shaftPoint.getY());
         int index3 = (int)Math.floor(shaftPoint.getZ());
         int index4 = index - idx;
         int index5 = index + idx;
         for (; index4 <= index5; index4++) {
               int index6 = index2 - idx - 1;
               int index7 = index2 + idx;
               for (; index6 <= index7; index6++) {
                     int index8 = index3 - idx;
                     int index9 = index3 + idx;
                     for (; index8 <= index9; index8++) {
                           long val = BlockPosCodec.INSTANCE.resolveTimestamp(index4, index6, index8);
                           Double standableHeight = miningWalkabilityGraph.getStandableHeight(val);
                           if (standableHeight != null) {
                              double value = standableHeight;
                              if (new ShaftPoint((double)index4 + 0.5, value, (double)index8 + 0.5).distanceTo(shaftPoint) <= doubleVal) {
                                 list.add(val);
                              }
                           }

                     }

               }

         }

         if (list.isEmpty()) {
            Long val2 = miningWalkabilityGraph.findNearestStandableNode(shaftPoint.getX(), shaftPoint.getY(), shaftPoint.getZ());
            if (val2 != null) {
               long val3 = val2.longValue();
               list.add(val3);
            }
         }

         return list;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
