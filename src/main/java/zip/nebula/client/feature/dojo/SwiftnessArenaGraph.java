package zip.nebula.client.feature.dojo;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import zip.nebula.client.event.ClientEvent;
public final class SwiftnessArenaGraph {
   public static final SwiftnessArenaGraph INSTANCE = new SwiftnessArenaGraph();
   public static final List items;
   public static final List itemsPrimary;

   public final SwiftnessArenaGraph.Node transformNode(SwiftnessArenaGraph.Node node) {
      return node.getNode();
   }

   public final SwiftnessArenaGraph.Route resolveRouteForNode(SwiftnessArenaGraph.Node node2, SwiftnessArenaGraph.Node node3, Function1 callback, Function1 callback2) {
      if (!matchesFunction(callback, callback2, node2) || !matchesFunction(callback, callback2, node3)) {
         return null;
      } else if (Objects.equals(node2, node3)) {
         return new SwiftnessArenaGraph.Route(CollectionsKt.emptyList());
      } else if (node2.getYValue() != node3.getYValue()) {
         return null;
      } else {
         int idx = node3.getXValue() - node2.getXValue();
         int index = node3.getZValue() - node2.getZValue();
         int index2 = Math.abs(idx);
         int index3 = Math.abs(index);
         if ((index2 != 1 || index3 != 0) && (index2 != 0 || index3 != 1)) {
            if (index2 != 0 && index3 != 0) {
               return this.resolveRouteForNodePrimary(node2, node3, ((kotlin.jvm.functions.Function1) node -> SwiftnessArenaGraph.matchesNode(node2, node3, (SwiftnessArenaGraph.Node) node)), callback2);
            } else {
               int index4 = Math.max(index2, index3);
               int index5 = index4 - 1;
               if (!(1 <= index5) || (index5 >= 4)) {
                  return null;
               } else {
                  int index6 = this.transformCount(idx);
                  int index7 = this.transformCount(index);

                  for (int i = 1; i < index4; i++) {
                     if (!matchesFunction(callback2, node2.resolveNodeForCount(index6 * i, 0, index7 * i))) {
                        return null;
                     }
                  }

                  return new SwiftnessArenaGraph.Route(
                     CollectionsKt.listOf(
                        new SwiftnessArenaGraph.Step(node2, node3, SwiftnessArenaGraph.WalkOption.JUMP, index5)
                     )
                  );
               }
            }
         } else {
            return new SwiftnessArenaGraph.Route(
               CollectionsKt.listOf(new SwiftnessArenaGraph.Step(node2, node3, SwiftnessArenaGraph.WalkOption.WALK))
            );
         }
      }
   }

   public final SwiftnessArenaGraph.Route resolveRouteForNode(SwiftnessArenaGraph.Node node2, SwiftnessArenaGraph.Node node3, Set set, Function1 callback, Function1 callback2) {
      Set set2 = SetsKt.plus(SetsKt.plus(set, node2), node3);
      return this.resolveRouteForNodeAlt(node2, node3, ((kotlin.jvm.functions.Function1) node -> SwiftnessArenaGraph.matchesItemSet(set2, callback, (SwiftnessArenaGraph.Node) node)), callback2, new SwiftnessArenaGraph.PlanConfig(6));
   }

   private SwiftnessArenaGraph.Route resolveRouteForNodePrimary(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2, Function1 callback, Function1 callback2) {
      if (matchesFunctionPrimary(callback, callback2, node)
         && matchesFunctionPrimary(callback, callback2, node2)
         && !Objects.equals(node, node2)
         && node.getYValue() == node2.getYValue()) {
         int idx = node2.getXValue() - node.getXValue();
         int index = node2.getZValue() - node.getZValue();
         int index2 = Math.abs(idx);
         int index3 = Math.abs(index);
         if (index2 != 0 && index3 != 0) {
            double value = Math.sqrt((double)(idx * idx + index * index));
            int index4 = this.transformCount(index2, index3, value);
            if (!(1 <= index4) || (index4 >= 4)) {
               return null;
            } else {
               double value2 = (double)idx / value;
               double value3 = (double)index / value;

               for (double value4 = 0.45; value4 < value - 0.45; value4 += 0.35) {
                  SwiftnessArenaGraph.Node node3 = new SwiftnessArenaGraph.Node(
                     (int)Math.floor((double)node.getXValue() + 0.5 + value2 * value4),
                     node.getYValue(),
                     (int)Math.floor((double)node.getZValue() + 0.5 + value3 * value4)
                  );
                  if (!Objects.equals(node3, node) && !Objects.equals(node3, node2) && !matchesFunctionPrimary(callback2, node3)) {
                     return null;
                  }
               }

               return new SwiftnessArenaGraph.Route(
                  CollectionsKt.listOf(new SwiftnessArenaGraph.Step(node, node2, SwiftnessArenaGraph.WalkOption.JUMP, index4))
               );
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private int transformCount(int idx, int offset, double doubleVal) {
      int index = Math.max(idx, offset);
      int index2 = Math.min(idx, offset);
      return index == 4 && index2 == 1 ? 3 : Math.max((int)Math.ceil(doubleVal) - 1, 1);
   }

   private SwiftnessArenaGraph.Route resolveRouteForNodeAlt(
      SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2, Function1 callback, Function1 callback2, SwiftnessArenaGraph.PlanConfig planConfig
   ) {
      if (!matchesFunctionSecondary(callback, callback2, node) || !matchesFunctionSecondary(callback, callback2, node2)) {
         return null;
      } else if (Objects.equals(node, node2)) {
         return new SwiftnessArenaGraph.Route(CollectionsKt.emptyList());
      } else {
         int idx = Math.min(node.getXValue(), node2.getXValue()) - planConfig.getSearchMargin();
         int index = Math.max(node.getXValue(), node2.getXValue()) + planConfig.getSearchMargin();
         int index2 = Math.min(node.getYValue(), node2.getYValue()) - planConfig.getYMargin();
         int index3 = Math.max(node.getYValue(), node2.getYValue()) + planConfig.getYMargin();
         int index4 = Math.min(node.getZValue(), node2.getZValue()) - planConfig.getSearchMargin();
         int index5 = Math.max(node.getZValue(), node2.getZValue()) + planConfig.getSearchMargin();
         Comparator blockNodeComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SwiftnessArenaGraph.SearchState cmpSearchState = (SwiftnessArenaGraph.SearchState)_cmpA1;
         Comparable cmpFValue = cmpSearchState.getFValue();
         cmpSearchState = (SwiftnessArenaGraph.SearchState)_cmpB1;
         Comparable cmpComparable = cmpFValue;
         return ComparisonsKt.compareValues(cmpComparable, cmpSearchState.getFValue());
      });
         PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (blockNodeComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            SwiftnessArenaGraph.SearchState cmpSearchState2 = (SwiftnessArenaGraph.SearchState)_cmpA2;
            Comparable cmpGValue = cmpSearchState2.getGValue();
            cmpSearchState2 = (SwiftnessArenaGraph.SearchState)_cmpB2;
            Comparable cmpComparable2 = cmpGValue;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, cmpSearchState2.getGValue());
         }

         return cmpIdx2;
      }));
         Pair[] pairs = new Pair[]{TuplesKt.to(node, 0)};
         HashMap map = MapsKt.hashMapOf(pairs);
         HashMap map2 = new HashMap();
         priorityQueue.add(new SwiftnessArenaGraph.SearchState(node, 0, this.resolveCountForNode(node, node2)));
         int index6 = 0;

         while (!priorityQueue.isEmpty() && index6 < planConfig.getMaxVisitedNodes()) {
            SwiftnessArenaGraph.SearchState searchState = (SwiftnessArenaGraph.SearchState)priorityQueue.remove();
            Integer intVal = (Integer)map.get(searchState.getNode());
            if (intVal != null) {
               int index7 = intVal;
               if (searchState.getGValue() == index7) {
                  index6++;
                  if (Objects.equals(searchState.getNode(), node2)) {
                     return this.resolveRouteForNode(node, node2, map2);
                  }

                  for (Pair pair : ((Iterable<kotlin.Pair>)(this.resolveItemsForNode(
                     searchState.getNode(),
                     new SwiftnessArenaGraph.InBoundsRef(idx, index, index2, index3, index4, index5),
                     new SwiftnessArenaGraph.StandableRef(callback, callback2),
                     callback2,
                     new SwiftnessArenaGraph.BodyClearRef(callback2),
                     planConfig
                  )))) {
                     SwiftnessArenaGraph.Step step = (SwiftnessArenaGraph.Step)pair.component1();
                     int index8 = ((Number)pair.component2()).intValue();
                     int index9 = searchState.getGValue() + index8;
                     Integer intVal2 = (Integer)map.get(step.getTo());
                     if (intVal2 == null || index9 < intVal2) {
                        map.put(step.getTo(), index9);
                        map2.put(step.getTo(), step);
                        priorityQueue.add(new SwiftnessArenaGraph.SearchState(step.getTo(), index9, index9 + this.resolveCountForNode(step.getTo(), node2)));
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   private List resolveItemsForNode(SwiftnessArenaGraph.Node node, Function1 callback, Function1 callback2, Function1 callback3, Function1 callback4, SwiftnessArenaGraph.PlanConfig planConfig) {
      ArrayList list = new ArrayList(16);

      for (SwiftnessArenaGraph.Direction direction : ((Iterable<SwiftnessArenaGraph.Direction>)(items))) {
         this.applyNode(node, direction, callback, callback2, list);
         this.applyNode(node, direction, callback, callback2, callback3, callback4, planConfig, list);
      }

      for (SwiftnessArenaGraph.Direction direction2 : ((Iterable<SwiftnessArenaGraph.Direction>)(itemsPrimary))) {
         this.applyNodePrimary(node, direction2, callback, callback2, list);
      }

      return list;
   }

   private void applyNode(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Direction direction, Function1 callback, Function1 callback2, List list) {

      for (int i = -1; i < 2; i++) {
         SwiftnessArenaGraph.Node node2 = node.resolveNodeForCount(direction.getDx(), i, direction.getDz());
         if ((Boolean)callback.invoke(node2) && (Boolean)callback2.invoke(node2)) {
            list.add(
               TuplesKt.to(
                  new SwiftnessArenaGraph.Step(node, node2, SwiftnessArenaGraph.WalkOption.WALK),
                  10 + Math.abs(i) * 3
               )
            );
         }
      }
   }

   private void applyNodePrimary(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Direction direction, Function1 callback, Function1 callback2, List list) {

      for (int i = -1; i < 2; i++) {
         SwiftnessArenaGraph.Node node2 = node.resolveNodeForCount(direction.getDx(), i, direction.getDz());
         SwiftnessArenaGraph.Node node3 = node.resolveNodeForCount(direction.getDx(), i, 0);
         SwiftnessArenaGraph.Node node4 = node.resolveNodeForCount(0, i, direction.getDz());
         if ((Boolean)callback.invoke(node2) && (Boolean)callback2.invoke(node2) && (Boolean)callback2.invoke(node3) && (Boolean)callback2.invoke(node4)) {
            list.add(
               TuplesKt.to(
                  new SwiftnessArenaGraph.Step(node, node2, SwiftnessArenaGraph.WalkOption.WALK),
                  14 + Math.abs(i) * 4
               )
            );
         }
      }
   }

   private void applyNode(
      SwiftnessArenaGraph.Node node,
      SwiftnessArenaGraph.Direction direction,
      Function1 callback,
      Function1 callback2,
      Function1 callback3,
      Function1 callback4,
      SwiftnessArenaGraph.PlanConfig planConfig,
      List list
   ) {
      int idx = 1;
      int index = Math.min(planConfig.getMaxGapBlocks(), 3);
      for (; idx <= index; idx++) {
            SwiftnessArenaGraph.Node node2 = node.resolveNodeForCount(direction.getDx() * (idx + 1), 0, direction.getDz() * (idx + 1));
            if ((Boolean)callback.invoke(node2) && (Boolean)callback2.invoke(node2)) {
               boolean flag = true;
               int index2 = 1;
               for (; index2 <= idx; index2++) {
                     SwiftnessArenaGraph.Node node3 = node.resolveNodeForCount(direction.getDx() * index2, 0, direction.getDz() * index2);
                     if (!(Boolean)callback4.invoke(node3) || (Boolean)callback2.invoke(node3) || !(Boolean)callback3.invoke(node3.resolveNodeForCount(0, -1, 0))) {
                        flag = false;
                        break;
                     }

                                    }

               if (flag) {
                  list.add(
                     TuplesKt.to(
                        new SwiftnessArenaGraph.Step(node, node2, SwiftnessArenaGraph.WalkOption.JUMP, idx),
                        32 + idx * 8
                     )
                  );
               }
            }

      }
   }

   private SwiftnessArenaGraph.Route resolveRouteForNode(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2, Map map) {
      ArrayList list = new ArrayList();
      SwiftnessArenaGraph.Node node3 = node2;

      while (!Objects.equals(node3, node)) {
         SwiftnessArenaGraph.Step step = (SwiftnessArenaGraph.Step)map.get(node3);
         if (step == null) {
            return null;
         }

         SwiftnessArenaGraph.Step step2 = step;
         list.add(step2);
         node3 = step2.getFrom();
      }

      CollectionsKt.reverse(list);
      return new SwiftnessArenaGraph.Route(list);
   }

   private int resolveCountForNode(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2) {
      return (
            Math.abs(node.getXValue() - node2.getXValue())
               + Math.abs(node.getYValue() - node2.getYValue())
               + Math.abs(node.getZValue() - node2.getZValue())
         )
         * 10;
   }

   private int transformCount(int idx) {
      return idx > 0 ? 1 : (idx < 0 ? -1 : 0);
   }

   private static final boolean matchesFunction(Function1 callback, SwiftnessArenaGraph.Node node) {
      return (Boolean)callback.invoke(node) && (Boolean)callback.invoke(node.getNode());
   }

   private static final boolean matchesFunction(Function1 callback, Function1 callback2, SwiftnessArenaGraph.Node node) {
      return matchesFunction(callback2, node) && (Boolean)callback.invoke(node);
   }

   private static final boolean matchesFunctionPrimary(Function1 callback, SwiftnessArenaGraph.Node node) {
      return (Boolean)callback.invoke(node) && (Boolean)callback.invoke(node.getNode());
   }

   private static final boolean matchesFunctionPrimary(Function1 callback, Function1 callback2, SwiftnessArenaGraph.Node node) {
      return matchesFunctionPrimary(callback2, node) && (Boolean)callback.invoke(node);
   }

   private static final boolean matchesFunctionSecondary(Function1 callback, SwiftnessArenaGraph.Node node) {
      return (Boolean)callback.invoke(node) && (Boolean)callback.invoke(node.getNode());
   }

   private static final boolean matchesFunctionSecondary(Function1 callback, Function1 callback2, SwiftnessArenaGraph.Node node) {
      return matchesFunctionSecondary(callback2, node) && (Boolean)callback.invoke(node);
   }

   private static final boolean matchesCount(int idx, int index, int offset, int step, int cursor, int count, SwiftnessArenaGraph.Node node) {
      int xValue = node.getXValue();
      if ((idx <= xValue) && (xValue <= index)) {
         xValue = node.getYValue();
         if ((offset <= xValue) && (xValue <= step)) {
            xValue = node.getZValue();
            if ((cursor <= xValue) && (xValue <= count)) {
               return true;
            }
         }
      }

      return false;
   }

   public static final boolean matchesNode(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2, SwiftnessArenaGraph.Node node3) {
      return Objects.equals(node3, node) || Objects.equals(node3, node2);
   }

   public static final boolean matchesItemSet(Set set, Function1 callback, SwiftnessArenaGraph.Node node) {
      return set.contains(node) && (Boolean)callback.invoke(node);
   }

   public static final boolean matchesCountPrimary(int idx, int index, int offset, int step, int cursor, int count, SwiftnessArenaGraph.Node node) {
      return matchesCount(idx, index, offset, step, cursor, count, node);
   }

   public static final boolean matchesFunctionFallback(Function1 callback, Function1 callback2, SwiftnessArenaGraph.Node node) {
      return matchesFunctionSecondary(callback, callback2, node);
   }

   public static final boolean matchesFunctionFallback(Function1 callback, SwiftnessArenaGraph.Node node) {
      return matchesFunctionSecondary(callback, node);
   }

   static {
      SwiftnessArenaGraph.Direction[] directions = new SwiftnessArenaGraph.Direction[]{
         new SwiftnessArenaGraph.Direction(1, 0), new SwiftnessArenaGraph.Direction(-1, 0), new SwiftnessArenaGraph.Direction(0, 1), new SwiftnessArenaGraph.Direction(0, -1)
      };
      items = CollectionsKt.listOf(directions);
      directions = new SwiftnessArenaGraph.Direction[]{
         new SwiftnessArenaGraph.Direction(1, 1), new SwiftnessArenaGraph.Direction(1, -1), new SwiftnessArenaGraph.Direction(-1, 1), new SwiftnessArenaGraph.Direction(-1, -1)
      };
      itemsPrimary = CollectionsKt.listOf(directions);
   }



   public static final class SupportArea {
      public static final SwiftnessArenaGraph.SupportArea.Companion COMPANION = new SwiftnessArenaGraph.SupportArea.Companion(null);
      public final int minX;
      public final int maxX;
      public final int feetY;
      public final int minZ;
      public final int maxZ;

      public SupportArea(int minX2, int maxX2, int feetY2, int minZ2, int maxZ2) {
         super();
         this.minX = minX2;
         this.maxX = maxX2;
         this.feetY = feetY2;
         this.minZ = minZ2;
         this.maxZ = maxZ2;
         if (this.minX > this.maxX || this.minZ > this.maxZ) {
            String str = "Failed requirement.";
            throw new IllegalArgumentException(str.toString());
         }
      }

      public final int getMinX() {
         return this.minX;
      }

      public final int getMaxX() {
         return this.maxX;
      }

      public final int getFeetY() {
         return this.feetY;
      }

      public final int getMinZ() {
         return this.minZ;
      }

      public final int getMaxZ() {
         return this.maxZ;
      }

      public final double getDistance() {
         return (double)(this.minX + this.maxX + 1) / 2.0;
      }

      public final double getDistancePrimary() {
         return (double)(this.minZ + this.maxZ + 1) / 2.0;
      }

      @Override
      public String toString() {
         int maxZ2 = this.maxZ;
         int minZ2 = this.minZ;
         int feetY2 = this.feetY;
         int maxX2 = this.maxX;
         int minX2 = this.minX;
         return "SupportArea(minX=" + minX2 + ", maxX=" + maxX2 + ", feetY=" + feetY2 + ", minZ=" + minZ2 + ", maxZ=" + maxZ2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.minX);
         idx = idx * 31 + Integer.hashCode(this.maxX);
         idx = idx * 31 + Integer.hashCode(this.feetY);
         idx = idx * 31 + Integer.hashCode(this.minZ);
         return idx * 31 + Integer.hashCode(this.maxZ);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessArenaGraph.SupportArea)) {
            return false;
         } else {
            SwiftnessArenaGraph.SupportArea supportArea = (SwiftnessArenaGraph.SupportArea)other;
            if (this.minX != supportArea.minX) {
               return false;
            } else if (this.maxX != supportArea.maxX) {
               return false;
            } else if (this.feetY != supportArea.feetY) {
               return false;
            } else {
               return !(this.minZ != supportArea.minZ) && (this.maxZ == supportArea.maxZ);
            }
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final SwiftnessArenaGraph.SupportArea resolveSupportAreaForNode(SwiftnessArenaGraph.Node node) {
            return new SwiftnessArenaGraph.SupportArea(node.getXValue(), node.getXValue(), node.getYValue(), node.getZValue(), node.getZValue());
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public static final class Route {
      public final List steps;
      public static final int COUNT = 8;

      public Route(List steps2) {
         this.steps = steps2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessArenaGraph.Route)) {
            return false;
         } else {
            SwiftnessArenaGraph.Route route = (SwiftnessArenaGraph.Route)other;
            return Objects.equals(this.steps, route.steps);
         }
      }

      @Override
      public String toString() {
         return "Route(steps=" + this.steps + ")";
      }

      @Override
      public int hashCode() {
         return this.steps.hashCode();
      }

      public final List getSteps() {
         return this.steps;
      }
   }

   public static final class SearchState {
      public final SwiftnessArenaGraph.Node node;
      public final int gValue;
      public final int fValue;

      public SearchState(SwiftnessArenaGraph.Node node2, int gValue2, int fValue2) {
         this.node = node2;
         this.gValue = gValue2;
         this.fValue = fValue2;
      }

      public final SwiftnessArenaGraph.Node getNode() {
         return this.node;
      }

      public final int getGValue() {
         return this.gValue;
      }

      public final int getFValue() {
         return this.fValue;
      }

      @Override
      public String toString() {
         int fValue2 = this.fValue;
         int gValue2 = this.gValue;
         SwiftnessArenaGraph.Node node2 = this.node;
         return "SearchState(node=" + node2 + ", g=" + gValue2 + ", f=" + fValue2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.node.hashCode();
         idx = idx * 31 + Integer.hashCode(this.gValue);
         return idx * 31 + Integer.hashCode(this.fValue);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessArenaGraph.SearchState)) {
            return false;
         } else {
            SwiftnessArenaGraph.SearchState searchState = (SwiftnessArenaGraph.SearchState)other;
            if (!Objects.equals(this.node, searchState.node)) {
               return false;
            } else {
               return !(this.gValue != searchState.gValue) && (this.fValue == searchState.fValue);
            }
         }
      }
   }

   public static final class InBoundsRef extends FunctionReferenceImpl implements Function1 {
      public final int count;
      public final int countPrimary;
      public final int countSecondary;
      public final int countFallback;
      public final int countExtra;
      public final int countAux;

      public InBoundsRef(int count2, int countPrimary2, int countSecondary2, int countFallback2, int countExtra2, int countAux2) {
         super(
            1,
            Kotlin.class,
            "inBounds",
            "planRoute$inBounds(IIIIIILzip/nebula/client/feature/dojo/SwiftnessArenaGraph$Node;)Z",
            0
         );
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.countSecondary = countSecondary2;
         this.countFallback = countFallback2;
         this.countExtra = countExtra2;
         this.countAux = countAux2;
      }

      public final Boolean resolveFlagForNode(SwiftnessArenaGraph.Node node) {
         return SwiftnessArenaGraph.matchesCountPrimary(this.count, this.countPrimary, this.countSecondary, this.countFallback, this.countExtra, this.countAux, node);
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForNode((SwiftnessArenaGraph.Node)obj);
      }
   }

   public static final class Node {
      public final int xValue;
      public final int yValue;
      public final int zValue;

      public final SwiftnessArenaGraph.Node getNode() {
         return this.resolveNodeForCount(0, 1, 0);
      }

      public final int getYValue() {
         return this.yValue;
      }

      public final int getZValue() {
         return this.zValue;
      }

      public final SwiftnessArenaGraph.Node resolveNodeForCount(int idx, int index, int offset) {
         return new SwiftnessArenaGraph.Node(this.xValue + idx, this.yValue + index, this.zValue + offset);
      }

      public Node(int xValue2, int yValue2, int zValue2) {
         this.xValue = xValue2;
         this.yValue = yValue2;
         this.zValue = zValue2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessArenaGraph.Node)) {
            return false;
         } else {
            SwiftnessArenaGraph.Node node = (SwiftnessArenaGraph.Node)other;
            if (this.xValue != node.xValue) {
               return false;
            } else {
               return !(this.yValue != node.yValue) && (this.zValue == node.zValue);
            }
         }
      }

      @Override
      public String toString() {
         int zValue2 = this.zValue;
         int yValue2 = this.yValue;
         int xValue2 = this.xValue;
         return "Node(x=" + xValue2 + ", y=" + yValue2 + ", z=" + zValue2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.xValue);
         idx = idx * 31 + Integer.hashCode(this.yValue);
         return idx * 31 + Integer.hashCode(this.zValue);
      }

      public final int getXValue() {
         return this.xValue;
      }
   }

   public static final class PlanConfig {
      public final int searchMargin;
      public final int yMargin;
      public final int maxVisitedNodes;
      public final int maxGapBlocks;

      public PlanConfig(int searchMargin2, int yMargin2, int maxVisitedNodes2, int maxGapBlocks2) {
         this.searchMargin = searchMargin2;
         this.yMargin = yMargin2;
         this.maxVisitedNodes = maxVisitedNodes2;
         this.maxGapBlocks = maxGapBlocks2;
      }

      public PlanConfig(int idx, int index, int offset, int step, int cursor, DefaultConstructorMarker defaultMarker) {
         if ((cursor & 1) != 0) {
            idx = 12;
         }

         if ((cursor & 2) != 0) {
            index = 2;
         }

         if ((cursor & 4) != 0) {
            offset = 12000;
         }

         if ((cursor & 8) != 0) {
            step = 3;
         }

         this(idx, index, offset, step);
      }

      public final int getSearchMargin() {
         return this.searchMargin;
      }

      public final int getYMargin() {
         return this.yMargin;
      }

      public final int getMaxVisitedNodes() {
         return this.maxVisitedNodes;
      }

      public final int getMaxGapBlocks() {
         return this.maxGapBlocks;
      }

      @Override
      public String toString() {
         int maxGapBlocks2 = this.maxGapBlocks;
         int maxVisitedNodes2 = this.maxVisitedNodes;
         int yMargin2 = this.yMargin;
         int searchMargin2 = this.searchMargin;
         return "PlanConfig(searchMargin=" + searchMargin2 + ", yMargin=" + yMargin2 + ", maxVisitedNodes=" + maxVisitedNodes2 + ", maxGapBlocks=" + maxGapBlocks2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.searchMargin);
         idx = idx * 31 + Integer.hashCode(this.yMargin);
         idx = idx * 31 + Integer.hashCode(this.maxVisitedNodes);
         return idx * 31 + Integer.hashCode(this.maxGapBlocks);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessArenaGraph.PlanConfig)) {
            return false;
         } else {
            SwiftnessArenaGraph.PlanConfig planConfig = (SwiftnessArenaGraph.PlanConfig)other;
            if (this.searchMargin != planConfig.searchMargin) {
               return false;
            } else if (this.yMargin != planConfig.yMargin) {
               return false;
            } else {
               return !(this.maxVisitedNodes != planConfig.maxVisitedNodes) && (this.maxGapBlocks == planConfig.maxGapBlocks);
            }
         }
      }

      public PlanConfig() {
         this(0, 0, 0, 0, 15, null);
      }
   
      public PlanConfig(int idx) {
         this(idx, 0, 0, 0, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class BodyClearRef extends FunctionReferenceImpl implements Function1 {
      public final Function1 function;

      public BodyClearRef(Function1 function2) {
         super(
            1,
            Kotlin.class,
            "bodyClear",
            "planRoute$bodyClear(Lkotlin/jvm/functions/Function1;Lzip/nebula/client/feature/dojo/SwiftnessArenaGraph$Node;)Z",
            0
         );
         this.function = function2;
      }

      public final Boolean resolveFlagForNode(SwiftnessArenaGraph.Node node) {
         return SwiftnessArenaGraph.matchesFunctionFallback(this.function, node);
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForNode((SwiftnessArenaGraph.Node)obj);
      }
   }

   public static enum WalkOption {
      WALK,
      JUMP;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Direction {
      public final int dx;
      public final int dz;

      public Direction(int dx2, int dz2) {
         this.dx = dx2;
         this.dz = dz2;
      }

      public final int getDx() {
         return this.dx;
      }

      public final int getDz() {
         return this.dz;
      }

      @Override
      public String toString() {
         return "Direction(dx=" + this.dx + ", dz=" + this.dz + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.dx);
         return idx * 31 + Integer.hashCode(this.dz);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessArenaGraph.Direction)) {
            return false;
         } else {
            SwiftnessArenaGraph.Direction direction = (SwiftnessArenaGraph.Direction)other;
            return !(this.dx != direction.dx) && (this.dz == direction.dz);
         }
      }
   }

   public static final class Step {
      public final SwiftnessArenaGraph.Node from;
      public final SwiftnessArenaGraph.Node to;
      public final SwiftnessArenaGraph.WalkOption moveType;
      public final int gapBlocks;
      public final SwiftnessArenaGraph.SupportArea sourceSupport;
      public final SwiftnessArenaGraph.SupportArea targetSupport;
      public final boolean rotateBeforeStep;
      public final boolean allowRollingHandoff;
      public final double rotationDurationModifier;

      public final SwiftnessArenaGraph.Node getTo() {
         return this.to;
      }

      public final SwiftnessArenaGraph.Step resolveStepForNode(
         SwiftnessArenaGraph.Node node,
         SwiftnessArenaGraph.Node node2,
         SwiftnessArenaGraph.WalkOption walkOption,
         int idx,
         SwiftnessArenaGraph.SupportArea supportArea,
         SwiftnessArenaGraph.SupportArea supportArea2,
         boolean flag,
         boolean flag2,
         double doubleVal
      ) {
         return new SwiftnessArenaGraph.Step(node, node2, walkOption, idx, supportArea, supportArea2, flag, flag2, doubleVal);
      }

      public final double getRotationDurationModifier() {
         return this.rotationDurationModifier;
      }

      public final SwiftnessArenaGraph.SupportArea getTargetSupport() {
         return this.targetSupport;
      }

      public final boolean isAllowRollingHandoff() {
         return this.allowRollingHandoff;
      }

      public final SwiftnessArenaGraph.WalkOption getMoveType() {
         return this.moveType;
      }

      public Step(
         SwiftnessArenaGraph.Node from2,
         SwiftnessArenaGraph.Node to2,
         SwiftnessArenaGraph.WalkOption moveType2,
         int gapBlocks2,
         SwiftnessArenaGraph.SupportArea sourceSupport2,
         SwiftnessArenaGraph.SupportArea targetSupport2,
         boolean rotateBeforeStep2,
         boolean allowRollingHandoff2,
         double rotationDurationModifier2
      ) {
         this.from = from2;
         this.to = to2;
         this.moveType = moveType2;
         this.gapBlocks = gapBlocks2;
         this.sourceSupport = sourceSupport2;
         this.targetSupport = targetSupport2;
         this.rotateBeforeStep = rotateBeforeStep2;
         this.allowRollingHandoff = allowRollingHandoff2;
         this.rotationDurationModifier = rotationDurationModifier2;
         if (!(Math.abs(this.rotationDurationModifier) <= Double.MAX_VALUE) || !(this.rotationDurationModifier >= 0.0)) {
            String str = "Failed requirement.";
            throw new IllegalArgumentException(str.toString());
         }
      }

      public Step(
         SwiftnessArenaGraph.Node node,
         SwiftnessArenaGraph.Node node2,
         SwiftnessArenaGraph.WalkOption walkOption,
         int idx,
         SwiftnessArenaGraph.SupportArea supportArea,
         SwiftnessArenaGraph.SupportArea supportArea2,
         boolean flag,
         boolean flag2,
         double doubleVal,
         int index,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((index & 8) != 0) {
            idx = 0;
         }

         if ((index & 16) != 0) {
            supportArea = SwiftnessArenaGraph.SupportArea.COMPANION.resolveSupportAreaForNode(node);
         }

         if ((index & 32) != 0) {
            supportArea2 = SwiftnessArenaGraph.SupportArea.COMPANION.resolveSupportAreaForNode(node2);
         }

         if ((index & 64) != 0) {
            flag = false;
         }

         if ((index & 128) != 0) {
            flag2 = false;
         }

         if ((index & 256) != 0) {
            doubleVal = 0.0;
         }

         this(node, node2, walkOption, idx, supportArea, supportArea2, flag, flag2, doubleVal);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessArenaGraph.Step)) {
            return false;
         } else {
            SwiftnessArenaGraph.Step step = (SwiftnessArenaGraph.Step)other;
            if (!Objects.equals(this.from, step.from)) {
               return false;
            } else if (!Objects.equals(this.to, step.to)) {
               return false;
            } else if (this.moveType != step.moveType) {
               return false;
            } else if (this.gapBlocks != step.gapBlocks) {
               return false;
            } else if (!Objects.equals(this.sourceSupport, step.sourceSupport)) {
               return false;
            } else if (!Objects.equals(this.targetSupport, step.targetSupport)) {
               return false;
            } else if (this.rotateBeforeStep != step.rotateBeforeStep) {
               return false;
            } else {
               return !(this.allowRollingHandoff != step.allowRollingHandoff) && (Double.compare(this.rotationDurationModifier, step.rotationDurationModifier) == 0);
            }
         }
      }

      @Override
      public String toString() {
         double rotationDurationModifier2 = this.rotationDurationModifier;
         boolean allowRollingHandoff2 = this.allowRollingHandoff;
         boolean rotateBeforeStep2 = this.rotateBeforeStep;
         SwiftnessArenaGraph.SupportArea targetSupport2 = this.targetSupport;
         SwiftnessArenaGraph.SupportArea sourceSupport2 = this.sourceSupport;
         int gapBlocks2 = this.gapBlocks;
         SwiftnessArenaGraph.WalkOption moveType2 = this.moveType;
         SwiftnessArenaGraph.Node to2 = this.to;
         SwiftnessArenaGraph.Node from2 = this.from;
         return "Step(from="
            + from2
            + ", to="
            + to2
            + ", moveType="
            + moveType2
            + ", gapBlocks="
            + gapBlocks2
            + ", sourceSupport="
            + sourceSupport2
            + ", targetSupport="
            + targetSupport2
            + ", rotateBeforeStep="
            + rotateBeforeStep2
            + ", allowRollingHandoff="
            + allowRollingHandoff2
            + ", rotationDurationModifier="
            + rotationDurationModifier2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.from.hashCode();
         idx = idx * 31 + this.to.hashCode();
         idx = idx * 31 + this.moveType.hashCode();
         idx = idx * 31 + Integer.hashCode(this.gapBlocks);
         idx = idx * 31 + this.sourceSupport.hashCode();
         idx = idx * 31 + this.targetSupport.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.rotateBeforeStep);
         idx = idx * 31 + Boolean.hashCode(this.allowRollingHandoff);
         return idx * 31 + Double.hashCode(this.rotationDurationModifier);
      }

      public final boolean isRotateBeforeStep() {
         return this.rotateBeforeStep;
      }

      public final SwiftnessArenaGraph.SupportArea getSourceSupport() {
         return this.sourceSupport;
      }

      public final SwiftnessArenaGraph.Node getFrom() {
         return this.from;
      }

      public final int getGapBlocks() {
         return this.gapBlocks;
      }

      public static SwiftnessArenaGraph.Step copyWithDefaults(
         SwiftnessArenaGraph.Step step,
         SwiftnessArenaGraph.Node node,
         SwiftnessArenaGraph.Node node2,
         SwiftnessArenaGraph.WalkOption walkOption,
         int idx,
         SwiftnessArenaGraph.SupportArea supportArea,
         SwiftnessArenaGraph.SupportArea supportArea2,
         boolean flag,
         boolean flag2,
         double doubleVal,
         int index,
         Object obj
      ) {
         if ((index & 1) != 0) {
            node = step.from;
         }

         if ((index & 2) != 0) {
            node2 = step.to;
         }

         if ((index & 4) != 0) {
            walkOption = step.moveType;
         }

         if ((index & 8) != 0) {
            idx = step.gapBlocks;
         }

         if ((index & 16) != 0) {
            supportArea = step.sourceSupport;
         }

         if ((index & 32) != 0) {
            supportArea2 = step.targetSupport;
         }

         if ((index & 64) != 0) {
            flag = step.rotateBeforeStep;
         }

         if ((index & 128) != 0) {
            flag2 = step.allowRollingHandoff;
         }

         if ((index & 256) != 0) {
            doubleVal = step.rotationDurationModifier;
         }

         return step.resolveStepForNode(node, node2, walkOption, idx, supportArea, supportArea2, flag, flag2, doubleVal);
      }
   
      public Step(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2, SwiftnessArenaGraph.WalkOption walkOption, int idx) {
         this(node, node2, walkOption, idx, (SwiftnessArenaGraph.SupportArea) null, (SwiftnessArenaGraph.SupportArea) null, false, false, 0.0, 496, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Step(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2, SwiftnessArenaGraph.WalkOption walkOption) {
         this(node, node2, walkOption, 0, (SwiftnessArenaGraph.SupportArea) null, (SwiftnessArenaGraph.SupportArea) null, false, false, 0.0, 504, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   public static final class StandableRef extends FunctionReferenceImpl implements Function1 {
      public final Function1 function;
      public final Function1 functionPrimary;

      public StandableRef(Function1 function2, Function1 functionPrimary2) {
         super(
            1,
            Kotlin.class,
            "standable",
            "planRoute$standable(Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lzip/nebula/client/feature/dojo/SwiftnessArenaGraph$Node;)Z",
            0
         );
         this.function = function2;
         this.functionPrimary = functionPrimary2;
      }

      public final Boolean resolveFlagForNode(SwiftnessArenaGraph.Node node) {
         return SwiftnessArenaGraph.matchesFunctionFallback(this.function, this.functionPrimary, node);
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForNode((SwiftnessArenaGraph.Node)obj);
      }
   }

}
