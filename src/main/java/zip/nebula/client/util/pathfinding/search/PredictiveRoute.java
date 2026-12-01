package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathNode;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
public final class PredictiveRoute {
   public static final PredictiveRoute.Companion COMPANION = new PredictiveRoute.Companion(null);
   public final List nodes;
   public final Vec3 origin;
   public final List waypoints;
   public final int anchorIndex;
   public final Vec3 anchorPosition;
   public final double[] segmentFloorYs;
   public final Double anchorFloorY;
   public final double[] remainingDistances;
   public final boolean startsOnFirstNode;
   public final Lazy cumulativeDistancesLazy;
   public final ConcurrentHashMap evaluatedTurns;

   public PredictiveRoute(List nodes2, Vec3 origin2, List waypoints2, int anchorIndex2, Vec3 anchorPosition2, double[] segmentFloorYs2, Double anchorFloorY2, double[] remainingDistances2, boolean startsOnFirstNode2) {
      this.nodes = nodes2;
      this.origin = origin2;
      this.waypoints = waypoints2;
      this.anchorIndex = anchorIndex2;
      this.anchorPosition = anchorPosition2;
      this.segmentFloorYs = segmentFloorYs2;
      this.anchorFloorY = anchorFloorY2;
      this.remainingDistances = remainingDistances2;
      this.startsOnFirstNode = startsOnFirstNode2;
      this.cumulativeDistancesLazy = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> PredictiveRoute.buildCumulativeDistances(this)));
      this.evaluatedTurns = new ConcurrentHashMap();
      if (this.nodes.isEmpty()) {
         String str = "A predictive route needs at least one node";
         throw new IllegalArgumentException(str.toString());
      }
   }

   public PredictiveRoute(
      List list, Vec3 vec, List list2, int idx, Vec3 vec2, double[] doubleVals, Double doubleVal, double[] doubleVals2, boolean flag, int index, DefaultConstructorMarker defaultMarker
   ) {
      if ((index & 64) != 0) {
         doubleVal = null;
      }

      if ((index & 128) != 0) {
         double[] doubleVals3 = new double[list2.size()];
         double[] doubleVals4 = doubleVals3;

         for (int i = CollectionsKt.getLastIndex(list2) - 1; -1 < i; i--) {
            doubleVals4[i] = doubleVals4[i + 1] + ((Vec3)list2.get(i)).distanceTo((Vec3)list2.get(i + 1));
         }

         doubleVals2 = doubleVals3;
      }

      if ((index & 256) != 0) {
         flag = false;
      }

      this(list, vec, list2, idx, vec2, doubleVals, doubleVal, doubleVals2, flag);
   }

   public PredictiveRoute(List list, Vec3 vec, Vec3 vec2, List list2) {
      Iterable iterable = list;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int idx = 0;

      for (Object item : iterable) {
         int index2 = idx++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         KeyNode keyNode = (KeyNode)item;
         list3.add(index2 == CollectionsKt.getLastIndex(list) ? vec2 : keyNode.createPosition());
      }

      List list4;
      boolean flag;
      double[] doubleVals;
      label29: {
         list4 = (List)list3;
         doubleVals = PredictiveRoute.Companion.computeSegmentFloorYsBridge(COMPANION, list, list2, vec);
         if (list.size() > 1) {
            PathNode pathNode = (PathNode)CollectionsKt.firstOrNull(list2);
            if (Objects.equals(pathNode != null ? pathNode.getKey() : null, ((KeyNode)list.get(0)).getKey())) {
               flag = true;
               break label29;
            }
         }

         flag = false;
      }

      this(list, vec, list4, -1, vec, doubleVals, null, null, flag, 192, null);
   }

   double[] getCumulativeDistances() {
      Lazy cumulativeDistancesLazy2 = this.cumulativeDistancesLazy;
      return (double[])cumulativeDistancesLazy2.getValue();
   }

   public final Vec3 waypointAt(int idx) {
      return (Vec3)this.waypoints.get(RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints)));
   }

   public final Vec3 projectPointAlongSegment(Vec3 vec, int idx, double doubleVal) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      Vec3 vec2 = (Vec3)this.waypoints.get(index2);
      Vec3 vec3 = this.segmentStartAt(index2);
      Vec3 vec4 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec2.subtract(vec3));
      double count = vec4.length();
      if (count < 1.0E-6) {
         return vec2;
      } else {
         double value = RangesKt.coerceIn(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec3)).dot(vec4) / count, 0.0, count);
         double value2 = value + Math.max(1.5, doubleVal * 3.0);
         if (value2 < count) {
            return vec3.lerp(vec2, value2 / count);
         } else if (!Objects.equals(this.evaluatedTurns.get(index2), true)) {
            return vec2;
         } else {
            Vec3 vec5 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index2 + 1)).subtract(vec2));
            double count2 = vec5.length();
            return vec2.add(vec5.scale(Math.min(Math.min(value2 - count, 1.0), count2) / count2));
         }
      }
   }

   public final int getEvaluatedTurnCount() {
      return this.evaluatedTurns.size();
   }

   public final void evaluateTurnCorner(int idx, Function2 block) {
      if (idx >= 0 && idx < CollectionsKt.getLastIndex(this.waypoints) && !this.evaluatedTurns.containsKey(idx)) {
         KeyNode keyNode = (KeyNode)this.nodes.get(idx);
         Vec3 vec = (Vec3)this.waypoints.get(idx);
         Vec3 vec2 = this.segmentStartAt(idx);
         Vec3 vec3 = (Vec3)this.waypoints.get(idx + 1);
         Vec3 vec4 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2));
         Vec3 vec5 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec3.subtract(vec));
         double count = vec4.length();
         double count2 = vec5.length();
         boolean flag = !keyNode.isLiquidlike()
            && !keyNode.isEdge()
            && !keyNode.isClimbable()
            && !((KeyNode)this.nodes.get(idx + 1)).isLiquidlike()
            && !((KeyNode)this.nodes.get(idx + 1)).isClimbable()
            && count > 1.0E-6
            && count2 > 1.0E-6
            && !this.isSteepVerticalDelta(vec2, vec)
            && !this.isSteepVerticalDelta(vec, vec3)
            && vec4.dot(vec5) >= -0.5 * count * count2;
         Map evaluatedTurns2 = this.evaluatedTurns;
         Integer intVal = idx;
         Boolean boolVal = flag
            && (Boolean)block.invoke(vec.subtract(vec4.scale(Math.min(count, 4.5) / count)), vec.add(vec5.scale(Math.min(1.0, count2) / count2)));
         evaluatedTurns2.put(intVal, boolVal);
      }
   }

   public final Vec3 findUpcomingStepTarget(Vec3 vec, int idx, double doubleVal) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      int index3;
      if (isDryGroundNode(this, index2)) {
         index3 = index2;
      } else {
         if (index2 >= CollectionsKt.getLastIndex(this.waypoints)
            || !isDryGroundNode(this, index2 + 1)
            || !(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract((Vec3)this.waypoints.get(index2))).length() <= 0.65)) {
            return null;
         }

         index3 = index2 + 1;
      }

      int index4 = index3;
      return index4 < CollectionsKt.getLastIndex(this.waypoints) && !((KeyNode)this.nodes.get(index4 + 1)).isLiquidlike()
         ? this.projectPointAlongSegment(vec, index4 + 1, doubleVal)
         : null;
   }

   public final PredictiveRoute splicePrefixWith(List list, Vec3 vec, List list2, int idx) {
      if (idx >= 0 && idx < CollectionsKt.getLastIndex(list) && idx < CollectionsKt.getLastIndex(this.nodes)) {
         if (Objects.equals(((KeyNode)list.get(idx)).getKey(), ((KeyNode)this.nodes.get(idx)).getKey())
            && (
               idx <= 0
                  || Objects.equals(((KeyNode)list.get(idx - 1)).getKey(), ((KeyNode)this.nodes.get(idx - 1)).getKey())
            )) {
            PredictiveRoute predictiveRoute = new PredictiveRoute(list, this.origin, vec, list2);
            return idx == this.anchorIndex ? predictiveRoute.withAnchor(this.anchorPosition, idx, this.anchorFloorY) : predictiveRoute;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public final PredictiveRoute withAnchor(Vec3 vec, int idx, Double doubleVal) {
      return new PredictiveRoute(
         this.nodes,
         this.origin,
         this.waypoints,
         RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints)),
         vec,
         this.segmentFloorYs,
         doubleVal,
         this.remainingDistances,
         this.startsOnFirstNode
      );
   }

   public static PredictiveRoute withAnchorDefault(PredictiveRoute predictiveRoute, Vec3 vec, int idx, Double doubleVal, int index, Object obj) {
      if ((index & 4) != 0) {
         doubleVal = null;
      }

      return predictiveRoute.withAnchor(vec, idx, doubleVal);
   }

   public final int findWalkableRunEnd(int idx, Vec3 vec, double doubleVal, Function1 callback) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      if (matchesWalkablePredicate(this, callback, index2) && !this.isSteepVerticalDelta(this.segmentStartAt(index2), (Vec3)this.waypoints.get(index2))) {
         int index3 = index2;
         for (int index4 = index2 + 1, lastIndex = CollectionsKt.getLastIndex(this.waypoints);
            index4 <= lastIndex
               && matchesWalkablePredicate(this, callback, index4)
               && !this.isSteepVerticalDelta((Vec3)this.waypoints.get(index4 - 1), (Vec3)this.waypoints.get(index4))
               && !(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index4)).subtract(vec)).length() > doubleVal);
            index4++
         ) {
            index3 = index4;
         }

         return index3;
      } else {
         return index2;
      }
   }

   public final int findSprintChainEnd(int idx, boolean flag, boolean flag2, int index, Function2 block) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      if (flag && ((KeyNode)this.nodes.get(index2)).isLiquid() && !((KeyNode)this.nodes.get(index2)).isClimbable()) {
         int index3 = index2;
         int index4 = index2 + 1;
         int index5 = RangesKt.coerceAtMost(index, CollectionsKt.getLastIndex(this.waypoints));
         for (; index4 <= index5; index4++) {
               KeyNode keyNode = (KeyNode)this.nodes.get(index4);
               if (keyNode.isClimbable()) {
                  break;
               }

               if (!keyNode.isLiquid()) {
                  if (index4 == CollectionsKt.getLastIndex(this.waypoints) && flag2) {
                     index3 = index4;
                  }
                  break;
               }

               index3 = index4;
                        }

         index4 = index3;
         index5 = index2 + 1;
         for (; index4 >= index5; index4--) {
               if ((Boolean)block.invoke(index4, this.waypoints.get(index4))) {
                  return index4;
               }

                        }

         return index2;
      } else {
         return index2;
      }
   }

   public final double segmentFloorY(int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      double value = Math.min(this.segmentStartAt(index2).y, this.waypointAt(index2).y);
      double value2 = index2 == this.anchorIndex ? (this.anchorFloorY != null ? this.anchorFloorY : value) : this.segmentFloorYs[index2];
      return Math.min(value, value2);
   }

   public final double heightAboveSegmentFloor(Vec3 vec, int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      double value = this.segmentFloorY(index2);
      return index2 < CollectionsKt.getLastIndex(this.waypoints) && this.isBeyondSegmentEnd(vec, index2) ? Math.min(value, this.segmentFloorY(index2 + 1)) : value;
   }

   public final boolean isBeyondSegmentEnd(Vec3 vec, int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      Vec3 orNull = (Vec3)CollectionsKt.getOrNull(this.waypoints, index2 + 1);
      if (orNull == null) {
         return false;
      } else {
         Vec3 vec2 = orNull;
         if (!((KeyNode)this.nodes.get(index2)).isLiquidlike()
            && !((KeyNode)this.nodes.get(index2 + 1)).isLiquidlike()
            && !((KeyNode)this.nodes.get(index2)).isClimbable()
            && !((KeyNode)this.nodes.get(index2 + 1)).isClimbable()) {
            Vec3 vec3 = (Vec3)this.waypoints.get(index2);
            return vec2.y < vec3.y
               && PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec3))
                     .dot(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec3.subtract(this.segmentStartAt(index2))))
                  > 0.0;
         } else {
            return false;
         }
      }
   }

   public final PredictiveRoute.GroundProjection projectOntoGroundRoute(Vec3 vec, int idx, PredictiveRoute.GroundProjection groundProjection, Double doubleVal) {
      int index2 = RangesKt.coerceAtLeast(this.anchorIndex, 0);
      PredictiveRoute.GroundProjection groundProjection2;
      if (groundProjection != null) {
         groundProjection2 = groundProjection.getIndex() >= idx - 1
               && PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(groundProjection.getPoint())).lengthSqr() <= 4.0
            ? groundProjection
            : null;
      } else {
         groundProjection2 = null;
      }

      PredictiveRoute.GroundProjection groundProjection3 = groundProjection2;
      int index3 = RangesKt.coerceIn(groundProjection3 != null ? groundProjection3.getIndex() : idx - 1, index2, CollectionsKt.getLastIndex(this.waypoints));

      PredictiveRoute.GroundProjection groundProjection4;
      for (groundProjection4 = projectOntoGroundSegment(this, doubleVal, vec, index3); index3 < CollectionsKt.getLastIndex(this.waypoints); index3++) {
         PredictiveRoute.GroundProjection groundProjection5 = projectOntoGroundSegment(this, doubleVal, vec, index3 + 1);
         double value = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(groundProjection4.getPoint())).lengthSqr();
         double value2 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(groundProjection5.getPoint())).lengthSqr();
         if (value2 > value + 1.0E-8
            || groundProjection4.getDistance() < this.getCumulativeDistances()[index3 + 1] && (value2 >= value - 1.0E-8 || groundProjection5.getDistance() <= this.getCumulativeDistances()[index3 + 1])) {
            break;
         }

         groundProjection4 = groundProjection5;
      }

      if (groundProjection != null) {
         groundProjection2 = groundProjection.getIndex() >= idx - 1 ? groundProjection : null;
      } else {
         groundProjection2 = null;
      }

      PredictiveRoute.GroundProjection groundProjection6 = groundProjection2;
      return groundProjection6 != null && groundProjection4.getDistance() < groundProjection6.getDistance() ? groundProjection6 : groundProjection4;
   }

   public final Vec3 sampleLookaheadPoint(int idx, boolean flag, double doubleVal, Function1 callback) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      double y = ((Vec3)this.waypoints.get(index2)).y;
      double value = 0.0;

      while (index2 < CollectionsKt.getLastIndex(this.waypoints)) {
         int index3 = index2 + 1;
         if (((KeyNode)this.nodes.get(index3)).isLiquidlike()
            || ((KeyNode)this.nodes.get(index3)).isClimbable()
            || !flag && Math.abs(((Vec3)this.waypoints.get(index3)).y - y) > 0.65) {
            break;
         }

         Vec3 vec = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index2)).subtract(this.segmentStartAt(index2)));
         Vec3 vec2 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index3)).subtract((Vec3)this.waypoints.get(index2)));
         if (!flag && vec.lengthSqr() > 1.0E-12 && vec2.lengthSqr() > 1.0E-12 && vec.normalize().dot(vec2.normalize()) < 0.866) {
            break;
         }

         double count = vec2.length();
         int index4 = (int)Math.ceil(count / 0.25);
         int index5 = 1;
         for (; index5 <= index4; index5++) {
               Vec3 vec3 = ((Vec3)this.waypoints.get(index2)).lerp((Vec3)this.waypoints.get(index3), (double)index5 / (double)index4);
               if (!(Boolean)callback.invoke(vec3)) {
                  return ((Vec3)this.waypoints.get(index2)).lerp((Vec3)this.waypoints.get(index3), (double)(index5 - 1) / (double)index4);
               }

               if (value + count * (double)index5 / (double)index4 >= doubleVal) {
                  return vec3;
               }

                        }

         value += count;
         index2 = index3;
      }

      return (Vec3)this.waypoints.get(index2);
   }

   public static Vec3 sampleLookaheadPointDefault(PredictiveRoute predictiveRoute, int idx, boolean flag, double doubleVal, Function1 callback, int index, Object obj) {
      if ((index & 2) != 0) {
         flag = false;
      }

      if ((index & 4) != 0) {
         doubleVal = Double.POSITIVE_INFINITY;
      }

      if ((index & 8) != 0) {
         callback = ((kotlin.jvm.functions.Function1) vec -> PredictiveRoute.acceptAllPoints((Vec3) vec));
      }

      return predictiveRoute.sampleLookaheadPoint(idx, flag, doubleVal, callback);
   }

   public final Vec3 horizontalSegmentDirection(int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      Vec3 vec = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index2)).subtract(this.segmentStartAt(index2)));
      return vec.lengthSqr() < 1.0E-12 ? null : vec;
   }

   public final double lateralDeviationAt(Vec3 vec, int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      Vec3 vec2 = this.horizontalSegmentDirection(index2);
      if (vec2 == null) {
         return 0.0;
      } else {
         Vec3 vec3 = vec2;
         return PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index2)).subtract(vec)).dot(vec3) / vec3.length();
      }
   }

   public final boolean isWithinRouteCorridor(Vec3 vec, int idx, int index, boolean flag) {
      int index2 = RangesKt.coerceAtLeast(idx - 1, 0);
      int index3 = RangesKt.coerceAtMost(index + 1, CollectionsKt.getLastIndex(this.waypoints));
      for (; index2 <= index3; index2++) {
            boolean isClimbable = ((KeyNode)this.nodes.get(index2)).isClimbable();
            if ((!isClimbable || flag) && (isClimbable || !((KeyNode)this.nodes.get(index2)).isLiquidlike())) {
               Vec3 vec2 = this.segmentStartAt(index2);
               Vec3 vec3 = (Vec3)this.waypoints.get(index2);
               Vec3 vec4 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec3.subtract(vec2));
               double value = vec4.lengthSqr();
               double value2 = value < 1.0E-12
                  ? 1.0
                  : RangesKt.coerceIn(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2)).dot(vec4) / value, 0.0, 1.0);
               if (!(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2.lerp(vec3, value2))).lengthSqr() > 2.25)) {
                  double value3 = index2 == this.anchorIndex ? Double.POSITIVE_INFINITY : this.segmentFloorYs[index2];
                  boolean matched = this.isSteepVerticalDelta(vec2, vec3) && !isClimbable
                     ? Math.abs(vec.y - vec2.y) <= 0.3 || Math.abs(vec.y - ((KeyNode)this.nodes.get(index2)).getY()) <= 0.3
                     : vec.y >= Math.min(Math.min(vec2.y, vec3.y), value3) - 0.65 && vec.y <= Math.max(vec2.y, vec3.y) + 0.65;
                  if (matched) {
                     return true;
                  }
               }
            }

      }

      return false;
   }

   public final Vec3 pointAtDistance(double doubleVal, Double doubleVal2) {
        return PredictiveRouteTasks.pointAtDistance(this, doubleVal, doubleVal2);
    }

   public static Vec3 pointAtDistanceDefault(PredictiveRoute predictiveRoute, double doubleVal, Double doubleVal2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal2 = null;
      }

      return predictiveRoute.pointAtDistance(doubleVal, doubleVal2);
   }

   Vec3 segmentStartWithFloorOverride(int idx, Double doubleVal) {
      Vec3 vec = this.segmentStartAt(idx);
      return doubleVal != null && idx == RangesKt.coerceAtLeast(this.anchorIndex, 0) ? new Vec3(vec.x, doubleVal, vec.z) : vec;
   }

   int findSegmentIndexForDistance(double doubleVal) {
      int idx = RangesKt.coerceAtLeast(this.anchorIndex, 0) + 1;
      int lastIndex = ArraysKt.getLastIndex(this.getCumulativeDistances());

      while (idx < lastIndex) {
         int index2 = idx + lastIndex >>> 1;
         if (this.getCumulativeDistances()[index2] < doubleVal) {
            idx = index2 + 1;
         } else {
            lastIndex = index2;
         }
      }

      int index3 = idx - 1;

      while (index3 <= CollectionsKt.getLastIndex(this.waypoints) && this.getCumulativeDistances()[index3 + 1] - this.getCumulativeDistances()[index3] <= 1.0E-12) {
         index3++;
      }

      return index3;
   }

   public final Vec3 computeGroundSteeringTarget(Vec3 vec, PredictiveRoute.GroundProjection groundProjection, double doubleVal, Float floatVal) {
      double distance = groundProjection.getDistance();
      double value = groundProjection.getDistance() + RangesKt.coerceAtLeast(doubleVal, 0.0);
      int idx = this.findSegmentIndexForDistance(RangesKt.coerceAtMost(distance, ArraysKt.last(this.getCumulativeDistances())));
      double value2 = 0.0;
      value2 = Double.NaN;
      double value3 = 0.0;

      double value4;
      for (value4 = 0.0; idx <= CollectionsKt.getLastIndex(this.waypoints) && distance < value; idx++) {
         if (PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(idx)).subtract(this.segmentStartAt(idx))).lengthSqr() > 1.0E-12) {
            Vec3 vec2 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(idx)).subtract(this.segmentStartAt(idx)));
            double value5 = Math.atan2(-vec2.x, vec2.z);
            if (Double.isNaN(value2)) {
               value2 = value5;
            } else {
               double value6 = Math.atan2(Math.sin(value5 - value2), Math.cos(value5 - value2));
               if (Math.abs(Math.abs(value6) - Math.PI) < 1.0E-8) {
                  double value7;
                  if (floatVal != null) {
                     float amount = floatVal.floatValue();
                     value7 = Math.sin(Math.toRadians((double)amount) - value2);
                  } else {
                     value7 = 0.0;
                  }

                  double value8 = value7;
                  value6 = value8 < -1.0E-8 ? -Math.PI : Math.PI;
               }

               value2 += value6;
            }

            double value9 = RangesKt.coerceAtLeast(Math.min(value, this.getCumulativeDistances()[idx + 1]), distance);
            double value10 = value9 - distance;
            value3 += value2 * value10;
            value4 += value10;
            distance = value9;
         }
      }

      if (Double.isNaN(value2)) {
         return Vec3.ZERO;
      } else {
         value3 += value2 * (value - distance);
         value4 += value - distance;
         if (value4 < 1.0E-8) {
            return Vec3.ZERO;
         } else {
            Vec3 vec3 = new Vec3(-Math.sin(value3 / value4), 0.0, Math.cos(value3 / value4));
            Vec3 vec4 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, groundProjection.getPoint().subtract(vec));
            Vec3 vec5 = vec4.length() > doubleVal * 0.25 ? vec4.normalize().scale(doubleVal * 0.25) : vec4;
            return vec3.scale(RangesKt.coerceAtLeast(doubleVal, 1.0)).add(vec5);
         }
      }
   }

   public final PredictiveRoute.GroundFocus computeGroundFocus(PredictiveRoute.GroundProjection groundProjection, double doubleVal, Double doubleVal2) {
      double value = Math.min(groundProjection.getDistance() + doubleVal, ArraysKt.last(this.getCumulativeDistances()));
      int index = groundProjection.getIndex();
      int lastIndex = CollectionsKt.getLastIndex(this.waypoints);
      for (; index <= lastIndex; index++) {
            double value2 = this.getCumulativeDistances()[index + 1];
            if (value2 > value) {
               break;
            }

            if (((KeyNode)this.nodes.get(index)).isEdge() && value2 > groundProjection.getDistance() + 1.0E-6) {
               value = value2;
               break;
            }

      }

      return new PredictiveRoute.GroundFocus(value, this.pointAtDistance(value, doubleVal2));
   }

   boolean isSteepVerticalDelta(Vec3 vec, Vec3 vec2) {
      double value = Math.abs(vec2.y - vec.y);
      return value > 1.25 && value > PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec2.subtract(vec)).length() * 1.0;
   }

   public final double measureCurvatureAhead(PredictiveRoute.GroundProjection groundProjection, double doubleVal, Double doubleVal2) {
      double value = groundProjection.getDistance() + doubleVal;
      double value2 = 0.0;
      int index = groundProjection.getIndex();

      for (double distance = groundProjection.getDistance(); index <= CollectionsKt.getLastIndex(this.waypoints) && distance < value; index++) {
         double value3 = this.getCumulativeDistances()[index + 1] - this.getCumulativeDistances()[index];
         double value4 = Math.min(value, this.getCumulativeDistances()[index + 1]);
         Vec3 vec = this.segmentStartWithFloorOverride(index, doubleVal2);
         if (value3 > 1.0E-9 && value4 > distance && !this.isSteepVerticalDelta(vec, (Vec3)this.waypoints.get(index))) {
            value2 += (((Vec3)this.waypoints.get(index)).y - vec.y) * (value4 - distance) / value3;
         }

         distance = Math.max(distance, value4);
      }

      return value2;
   }

   public final void forEachSampledSegment(PredictiveRoute.GroundProjection groundProjection, double doubleVal, double doubleVal2, Set set, Double doubleVal3, Function3 content) {
      int idx = RangesKt.coerceAtLeast(this.anchorIndex, 0);
      int index2 = RangesKt.coerceIn(groundProjection.getIndex(), idx, CollectionsKt.getLastIndex(this.waypoints));

      while (index2 > idx && this.getCumulativeDistances()[index2] >= doubleVal - 1.0E-6) {
         index2--;
      }

      for (; index2 <= CollectionsKt.getLastIndex(this.waypoints) && this.getCumulativeDistances()[index2] <= groundProjection.getDistance() + doubleVal2; index2++) {
         if (this.getCumulativeDistances()[index2 + 1] >= doubleVal - 1.0E-6) {
            Vec3 vec = this.segmentStartWithFloorOverride(index2, doubleVal3);
            double value;
            if (set.contains(index2)) {
               value = 1.0;
            } else {
               label79: {
                  if (!((KeyNode)this.nodes.get(index2)).isClimbable() && !((KeyNode)this.nodes.get(index2)).isLiquidlike()) {
                     KeyNode orNull = (KeyNode)CollectionsKt.getOrNull(this.nodes, index2 - 1);
                     if (!(orNull != null) || (!orNull.isClimbable())) {
                        value = this.isSteepVerticalDelta(vec, (Vec3)this.waypoints.get(index2))
                           ? this.smoothStep((Math.abs(((Vec3)this.waypoints.get(index2)).y - vec.y) - 1.0) / 2.0)
                           : 0.0;
                        break label79;
                     }
                  }

                  value = 0.0;
               }
            }

            double value2 = value;
            if (value2 > 0.0) {
               content.invoke(this.getCumulativeDistances()[index2] - groundProjection.getDistance(), this.waypoints.get(index2), value2);
            }
         }
      }
   }

   double smoothStep(double doubleVal) {
      double value = RangesKt.coerceIn(doubleVal, 0.0, 1.0);
      return value * value * (3.0 - 2.0 * value);
   }

   public final Integer findBestRecoveryNode(Vec3 vec, int idx, Function2 block) {
        return PredictiveRouteTasks.findBestRecoveryNode(this, vec, idx, block);
    }

   public final boolean requiresWaterAscent(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (!playerPhysicsSimulator.isStateAlternate()) {
         return false;
      } else {
         int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
         return !(!((KeyNode)this.nodes.get(index2)).isClimbable() && (index2 <= 0 || !((KeyNode)this.nodes.get(index2 - 1)).isClimbable())) || (((Vec3)this.waypoints.get(index2)).y > playerPhysicsSimulator.getDistanceAlternate() + 0.1 && !this.isFlatHorizontalSegment(index2));
      }
   }

   public final boolean isWaterClimbTransition(int idx) {
      return !((!(0 <= idx) || (idx >= CollectionsKt.getLastIndex(this.waypoints)))) && (((KeyNode)this.nodes.get(idx)).isClimbable()
            && ((KeyNode)this.nodes.get(idx + 1)).isClimbable()
            && ((Vec3)this.waypoints.get(idx + 1)).y > ((Vec3)this.waypoints.get(idx)).y + 0.1);
   }

   public final boolean isWaterVerticalTransition(int idx) {
      return !((!(0 <= idx) || (idx >= CollectionsKt.getLastIndex(this.waypoints)))) && (((KeyNode)this.nodes.get(idx)).isClimbable()
            && ((KeyNode)this.nodes.get(idx + 1)).isClimbable()
            && Math.abs(((Vec3)this.waypoints.get(idx + 1)).y - ((Vec3)this.waypoints.get(idx)).y) > 0.1);
   }

   public final boolean areNodesUniformlyWalkable(int idx, int index) {
      if (idx >= 0 && idx + index <= CollectionsKt.getLastIndex(this.waypoints)) {
         Iterable intRange = new IntRange(idx, idx + index);
         boolean flag;
         if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
            flag = true;
         } else {
            Iterator it = intRange.iterator();

            flag = true;
            while (it.hasNext()) {

               int index2 = ((IntIterator)it).nextInt();
               if (!((KeyNode)this.nodes.get(index2)).isClimbable()) {
                  flag = false;
                  break;
               }
            }
         }

         return flag;
      } else {
         return false;
      }
   }

   public final Integer findIndexWithinRemainingDistance(Vec3 vec, int idx, double doubleVal) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      double value = this.remainingDistanceFrom(vec, index2);
      int index3 = index2;

      for (int i = CollectionsKt.getLastIndex(this.waypoints); index3 < i; index3++) {
         if (value - this.remainingDistances[index3] > doubleVal) {
            return null;
         }

         if (this.isWaterClimbTransition(index3)) {
            return index3;
         }
      }

      return null;
   }

   public final boolean isStepUpTransition(int idx) {
      if (!(1 <= idx) || (idx > CollectionsKt.getLastIndex(this.waypoints))) {
         return false;
      } else {
         KeyNode keyNode = (KeyNode)this.nodes.get(idx - 1);
         KeyNode keyNode2 = (KeyNode)this.nodes.get(idx);
         return keyNode.isLiquid()
            && !keyNode.isClimbable()
            && !keyNode2.isLiquidlike()
            && ((Number)keyNode2.getKey().get(1)).intValue() > ((Number)keyNode.getKey().get(1)).intValue();
      }
   }

   boolean hasUpcomingAscent(int idx) {
      return this.isStepUpTransition(idx + 1)
         || ((Vec3)this.waypoints.get(idx)).y > this.segmentStartAt(idx).y && this.isSteepVerticalDelta(this.segmentStartAt(idx), (Vec3)this.waypoints.get(idx));
   }

   public final boolean isDryLedgeStep(int idx) {
      if (!(1 <= idx) || (idx > CollectionsKt.getLastIndex(this.waypoints))) {
         return false;
      } else {
         KeyNode keyNode = (KeyNode)this.nodes.get(idx);
         KeyNode keyNode2 = (KeyNode)this.nodes.get(idx - 1);
         return !keyNode.isClimbable()
            && !keyNode.isLiquidlike()
            && !keyNode2.isClimbable()
            && !keyNode2.isLiquidlike()
            && ((Vec3)this.waypoints.get(idx)).y > this.segmentStartAt(idx).y
            && this.isSteepVerticalDelta(this.segmentStartAt(idx), (Vec3)this.waypoints.get(idx));
      }
   }

   public final Vec3 computeLedgeApproachPoint(Vec3 vec, int idx) {
      if (this.isDryLedgeStep(idx) && !(vec.y >= ((Vec3)this.waypoints.get(idx)).y)) {
         Vec3 vec2 = (Vec3)this.waypoints.get(idx - 1);
         if (PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2)).lengthSqr() > 1.0) {
            return null;
         } else {
            Vec3 vec3 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(idx)).subtract(vec2));
            return vec3.lengthSqr() < 1.0E-12 ? vec2 : vec2.add(vec3.normalize().scale(0.15));
         }
      } else {
         return null;
      }
   }

   public final boolean hasPassedFinalWaypoint(Vec3 vec) {
      return vec.subtract((Vec3)CollectionsKt.last(this.waypoints))
            .dot(((Vec3)CollectionsKt.last(this.waypoints)).subtract(this.segmentStartAt(CollectionsKt.getLastIndex(this.waypoints))))
         > 0.0;
   }

   public final double remainingDistanceFrom(Vec3 vec, int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      if (index2 == CollectionsKt.getLastIndex(this.waypoints)) {
         return vec.distanceTo((Vec3)CollectionsKt.last(this.waypoints));
      } else if (((KeyNode)this.nodes.get(index2)).isLiquid()) {
         PredictiveRoute.WaterProgress waterProgress = this.projectOntoWaterRoute(vec, index2, false);
         return waterProgress.getPoint().distanceTo((Vec3)this.waypoints.get(waterProgress.getIndex())) + this.remainingDistances[waterProgress.getIndex()] + waterProgress.getCrossTrack();
      } else {
         return vec.distanceTo((Vec3)this.waypoints.get(index2)) + this.remainingDistances[index2];
      }
   }

   public final int advanceNodeIndex(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, double doubleVal) {
      boolean flag = this.requiresWaterAscent(playerPhysicsSimulator, idx);
      return this.advanceNodeIndexCore(
         playerPhysicsSimulator.getPosition(),
         idx,
         doubleVal,
         playerPhysicsSimulator.isEnabled() || flag,
         playerPhysicsSimulator.isStatePrimary(),
         playerPhysicsSimulator.getPrimaryPosition(),
         playerPhysicsSimulator.isEnabled() && !flag && !playerPhysicsSimulator.isStatePrimary(),
         (double)playerPhysicsSimulator.getFactorPrimary()
      );
   }

   int advanceNodeIndexCore(Vec3 vec, int idx, double doubleVal, boolean flag, boolean flag2, Vec3 vec2, boolean flag3, double doubleVal2) {
        return PredictiveRouteTasks.advanceNodeIndexCore(this, vec, idx, doubleVal, flag, flag2, vec2, flag3, doubleVal2);
    }

   boolean isWithinSegmentTolerance(Vec3 vec, int idx, double doubleVal) {
      if (!(0 <= idx) || (idx >= this.waypoints.size())) {
         return false;
      } else {
         Vec3 vec2 = this.segmentStartAt(idx);
         Vec3 vec3 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(idx)).subtract(vec2));
         double value = vec3.lengthSqr();
         if (value < 1.0E-12) {
            return false;
         } else {
            double value2 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2)).dot(vec3) / value;
            return (!(value2 < 0.0) && !(value2 > 1.0)) && (PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2.add(vec3.scale(value2)))).lengthSqr() <= doubleVal * doubleVal);
         }
      }
   }

   boolean isAlignedWithDirection(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      if (vec.dot(vec2) >= 0.0) {
         return true;
      } else {
         double count = vec3.length();
         if (count < 1.0E-6) {
            return false;
         } else {
            Vec3 vec4 = vec3.scale(1.0 / count);
            return vec2.dot(vec4) >= 0.0 && vec.dot(vec2.add(vec4)) >= 0.0;
         }
      }
   }

   boolean shouldSkipNode(Vec3 vec, Vec3 vec2, int idx, double doubleVal, double doubleVal2, boolean flag, boolean flag2, double doubleVal3) {
      Vec3 vec3 = (Vec3)this.waypoints.get(idx);
      Vec3 vec4 = vec3.subtract(this.segmentStartAt(idx));
      if (vec4.lengthSqr() < 1.0E-12) {
         vec4 = ((Vec3)this.waypoints.get(idx + 1)).subtract(vec3);
      }

      if (!flag) {
         vec4 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec4);
      }

      if (vec4.lengthSqr() < 1.0E-12) {
         return false;
      } else {
         double value = vec.subtract(vec3).dot(vec4);
         double value2 = vec2.subtract(vec3).dot(vec4);
         if (!(value > 0.0) && !(value2 < 0.0) && !(value2 <= value)) {
            Vec3 vec5 = vec2.subtract(vec);
            Vec3 vec6 = flag ? vec5 : PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec5);
            double value3 = vec6.lengthSqr();
            if (value3 < 1.0E-12) {
               return false;
            } else {
               double value4 = RangesKt.coerceIn(vec3.subtract(vec).dot(vec6) / value3, 0.0, 1.0);
               Vec3 vec7 = vec.add(vec5.scale(value4));
               boolean matched;
               if (flag) {
                  double value5 = -doubleVal3;
                  double value6 = vec7.y - vec3.y;
                  matched = ((value5 <= value6) && (value6 <= doubleVal2));
               } else {
                  matched = vec7.y >= vec3.y - (flag2 ? 0.1 : doubleVal2);
               }

               return matched && PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec7.subtract(vec3)).lengthSqr() <= doubleVal * doubleVal;
            }
         } else {
            return false;
         }
      }
   }

   public final double horizontalDistanceToNode(Vec3 vec, int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      if (((KeyNode)this.nodes.get(index2)).isLiquid()) {
         return this.projectOntoWaterRoute(vec, index2, false).getCrossTrack();
      } else {
         return index2 < CollectionsKt.getLastIndex(this.waypoints)
               && !((KeyNode)this.nodes.get(index2 + 1)).isLiquid()
               && ((Vec3)this.waypoints.get(index2)).y < this.segmentStartAt(index2).y
               && this.isSteepVerticalDelta(this.segmentStartAt(index2), (Vec3)this.waypoints.get(index2))
            ? Math.min(this.nodeArrivalRadius(vec, index2), this.nodeArrivalRadius(vec, index2 + 1))
            : this.nodeArrivalRadius(vec, index2);
      }
   }

   double nodeArrivalRadius(Vec3 vec, int idx) {
      boolean flag;
      label40: {
         if (!((KeyNode)this.nodes.get(idx)).isLiquidlike()) {
            KeyNode orNull = (KeyNode)CollectionsKt.getOrNull(this.nodes, idx - 1);
            if (!(orNull != null) || (!orNull.isLiquidlike())) {
               flag = false;
               break label40;
            }
         }

         flag = true;
      }

      boolean matched = flag;
      Vec3 vec2 = this.segmentStartAt(idx);
      Vec3 vec3 = (Vec3)this.waypoints.get(idx);
      Vec3 vec4 = matched ? vec3.subtract(vec2) : PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec3.subtract(vec2));
      Vec3 vec5 = matched ? vec.subtract(vec2) : PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2));
      double value = vec4.lengthSqr();
      double value2 = value < 1.0E-12 ? 0.0 : RangesKt.coerceIn(vec5.dot(vec4) / value, 0.0, 1.0);
      return vec5.subtract(vec4.scale(value2)).length();
   }

   public final Vec3 computeAirControlTarget(Vec3 vec, int idx, double doubleVal) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      if (index2 != CollectionsKt.getLastIndex(this.waypoints)
         && ((KeyNode)this.nodes.get(index2)).isLiquid()
         && !((KeyNode)this.nodes.get(index2)).isClimbable()) {
         return ((Vec3)this.waypoints.get(index2)).y < this.segmentStartAt(index2).y && this.isSteepVerticalDelta(this.segmentStartAt(index2), (Vec3)this.waypoints.get(index2))
            ? null
            : this.computeDirectLookahead(vec, index2, Math.max(1.5, doubleVal * 3.0));
      } else {
         return null;
      }
   }

   public final Vec3 computeDirectLookahead(Vec3 vec, int idx, double doubleVal) {
      if (idx >= CollectionsKt.getLastIndex(this.waypoints)) {
         return (Vec3)CollectionsKt.last(this.waypoints);
      } else {
         PredictiveRoute.WaterProgress waterProgress = projectOntoWaterRouteDefault(this, vec, RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints)), false, 4, null);
         int index2 = 0;
         index2 = waterProgress.getIndex();
         Object obj = null;
         obj = waterProgress.getPoint();
         Object item = null;
         item = this.waypoints.get(index2);
         double value = 0.0;
         value = RangesKt.coerceAtLeast(doubleVal, 0.0);
         byte sizeDp = 32;

         for (int i = 0; i < sizeDp; i++) {
            double distance2 = ((Vec3)obj).distanceTo((Vec3)item);
            if (distance2 > 1.0E-6 && value <= distance2) {
               return ((Vec3)obj).add(((Vec3)item).subtract((Vec3)obj).scale(value / distance2));
            }

            value -= distance2;
            if (index2 == CollectionsKt.getLastIndex(this.waypoints)
               || !((KeyNode)this.nodes.get(index2)).isLiquid()
               || ((KeyNode)this.nodes.get(index2)).isClimbable()) {
               return (Vec3)item;
            }

            if (this.hasUpcomingAscent(index2) && vec.y < ((Vec3)item).y - 0.8) {
               return (Vec3)item;
            }

            if (canCutCornerAtDefault(this, index2, true, false, 4, null)) {
               value = Math.min(value, 0.35);
            }

            obj = item;
            item = this.waypoints.get(++index2);
         }

         return (Vec3)item;
      }
   }

   public final Vec3 computeWaterSteeringTarget(Vec3 vec, int idx, double doubleVal) {
      PredictiveRoute.WaterProgress waterProgress = this.projectOntoWaterRoute(vec, RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints)), false);
      int index = waterProgress.getIndex();
      Vec3 point = waterProgress.getPoint();
      double value = Math.max(3.0, doubleVal);
      double NaN = Double.NaN;
      double value2 = 0.0;
      double value3 = 0.0;

      for (int i = 0; i < 16 && !(value <= 1.0E-6); i++) {
         Vec3 vec2 = (Vec3)this.waypoints.get(index);
         Vec3 vec3 = vec2.subtract(point);
         double count = vec3.length();
         if (count > 1.0E-6) {
            double value4 = Math.min(value, count);
            double count2 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec3).length();
            if (count2 >= Math.abs(vec3.y) && count2 > 0.001) {
               double value5 = Math.atan2(-vec3.x, vec3.z);
               NaN = Double.isNaN(NaN) ? value5 : NaN + Math.atan2(Math.sin(value5 - NaN), Math.cos(value5 - NaN));
               double value6 = value4 * count2 / count;
               value2 += NaN * value6;
               value3 += value6;
            }

            value -= value4;
         }

         if (index == CollectionsKt.getLastIndex(this.waypoints)
            || !((KeyNode)this.nodes.get(index)).isLiquid()
            || ((KeyNode)this.nodes.get(index)).isClimbable()) {
            break;
         }

         point = vec2;
         index++;
      }

      if (value3 < 1.0E-6) {
         return Vec3.ZERO;
      } else {
         double value7 = value2 / value3;
         double value8 = RangesKt.coerceAtLeast(doubleVal, 2.0);
         Vec3 vec4 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(waterProgress.getPoint()));
         Vec3 vec5 = vec4.length() > value8 * 0.5 ? vec4.normalize().scale(value8 * 0.5) : vec4;
         return new Vec3(-Math.sin(value7), 0.0, Math.cos(value7)).scale(value8).subtract(vec5);
      }
   }

   public final Integer findNextWaterExitIndex(int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      Iterable intRange = new IntRange(index2, Math.min(index2 + 3, CollectionsKt.getLastIndex(this.waypoints)));
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         int index3 = ((Number)item).intValue();
         if (((KeyNode)this.nodes.get(index3)).isLiquid() && !((KeyNode)this.nodes.get(index3)).isClimbable()) {
            obj = (Integer)item;
            break;
         }
      }

      if (obj == null) {
         return null;
      } else {
         int index4 = ((Number)(obj)).intValue();
         int index5 = index4;

         while (
            index5 < CollectionsKt.getLastIndex(this.waypoints)
               && ((KeyNode)this.nodes.get(index5 + 1)).isLiquid()
               && !((KeyNode)this.nodes.get(index5 + 1)).isClimbable()
         ) {
            index5++;
         }

         return index5 == CollectionsKt.getLastIndex(this.waypoints) ? null : index5;
      }
   }

   PredictiveRoute.WaterProgress projectOntoWaterRoute(Vec3 vec, int idx, boolean flag) {
      int index2 = 0;
      index2 = idx;
      PredictiveRoute.WaterProgress waterProgress = null;
      waterProgress = projectOntoWaterSegment(this, vec, idx);
      byte sizeDp = 8;

      for (int i = 0; i < sizeDp; i++) {
         if (index2 == CollectionsKt.getLastIndex(this.waypoints)
            || !((KeyNode)this.nodes.get(index2)).isLiquid()
            || !((KeyNode)this.nodes.get(index2 + 1)).isLiquid()
            || ((KeyNode)this.nodes.get(index2)).isClimbable()
            || ((KeyNode)this.nodes.get(index2 + 1)).isClimbable()) {
            return waterProgress;
         }

         Vec3 vec2 = ((Vec3)this.waypoints.get(index2)).subtract(this.segmentStartAt(index2));
         if (vec2.lengthSqr() > 1.0E-12 && vec.subtract((Vec3)this.waypoints.get(index2)).dot(vec2) < 0.0) {
            return waterProgress;
         }

         PredictiveRoute.WaterProgress waterProgress2 = projectOntoWaterSegment(this, vec, ++index2);
         double value = canCutCornerAtDefault(this, index2 - 1, true, false, 4, null)
            ? waterProjectionError(vec, waterProgress) + 0.05
            : Math.max(waterProjectionError(vec, waterProgress) + 0.35, 0.6);
         if (waterProjectionError(vec, waterProgress2) <= (flag ? Math.min(value, 0.65) : value) && waterProgress2.getPoint().y - vec.y <= 2.5) {
            waterProgress = waterProgress2;
         }
      }

      return waterProgress;
   }

   public static PredictiveRoute.WaterProgress projectOntoWaterRouteDefault(PredictiveRoute predictiveRoute, Vec3 vec, int idx, boolean flag, int index, Object obj) {
      if ((index & 4) != 0) {
         flag = true;
      }

      return predictiveRoute.projectOntoWaterRoute(vec, idx, flag);
   }

   public final Vec3 computeLookaheadTarget(Vec3 vec, int idx, double doubleVal, boolean flag, boolean flag2) {
      int index2 = 0;
      index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      Vec3 vec2 = null;
      vec2 = this.segmentStartAt(index2);
      Object obj = null;
      obj = this.waypoints.get(index2);
      Vec3 vec3 = null;
      vec3 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)obj).subtract(vec2));
      double value = vec3.lengthSqr() < 1.0E-12
         ? 0.0
         : RangesKt.coerceIn(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2)).dot(vec3) / vec3.lengthSqr(), 0.0, 1.0);
      vec2 = vec2.add(((Vec3)obj).subtract(vec2).scale(value));
      double value2 = 0.0;
      value2 = RangesKt.coerceAtLeast(doubleVal, 0.0);
      byte sizeDp = 32;

      for (int i = 0; i < sizeDp; i++) {
         Vec3 vec4 = ((Vec3)obj).subtract(vec2);
         double horizDist = vec4.horizontalDistance();
         if (horizDist > 1.0E-6) {
            vec3 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec4);
            if (value2 <= horizDist) {
               return vec2.add(vec4.scale(value2 / horizDist));
            }
         }

         value2 -= horizDist;
         if (index2 == CollectionsKt.getLastIndex(this.waypoints)) {
            if (!flag2) {
               return (Vec3)obj;
            }

            if (vec3.lengthSqr() < 1.0E-12) {
               return (Vec3)obj;
            }

            Vec3 vec5 = vec3.normalize();
            double value3 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract((Vec3)obj)).dot(vec5);
            return ((Vec3)obj).add(vec5.scale(RangesKt.coerceAtLeast(value2, value3 + doubleVal)));
         }

         if (flag
            && canCutCornerAtDefault(this, index2, false, false, 6, null)
            && PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)obj).subtract(vec)).dot(vec3) > 0.0) {
            return (Vec3)obj;
         }

         vec2 = (Vec3)obj;
         obj = this.waypoints.get(++index2);
      }

      return (Vec3)obj;
   }

   public static Vec3 computeLookaheadTargetDefault(PredictiveRoute predictiveRoute, Vec3 vec, int idx, double doubleVal, boolean flag, boolean flag2, int index, Object obj) {
      if ((index & 8) != 0) {
         flag = true;
      }

      if ((index & 16) != 0) {
         flag2 = true;
      }

      return predictiveRoute.computeLookaheadTarget(vec, idx, doubleVal, flag, flag2);
   }

   Vec3 segmentStartAt(int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      Vec3 vec;
      if (index2 == this.anchorIndex) {
         vec = this.anchorPosition;
      } else {
         vec = (Vec3)CollectionsKt.getOrNull(this.waypoints, index2 - 1);
         if (vec == null) {
            vec = this.origin;
         }
      }

      return vec;
   }

   public final Vec3 computeDropTarget(Vec3 vec, int idx) {
      int index2 = RangesKt.coerceIn(idx, CollectionsKt.getIndices(this.waypoints));
      if (isDryDropSegment(this, index2)) {
         return ((KeyNode)this.nodes.get(index2)).createPosition();
      } else {
         int index3 = index2 + 1;
         if (index3 <= CollectionsKt.getLastIndex(this.waypoints) && isDryDropSegment(this, index3)) {
            Vec3 vec2 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index3)).subtract((Vec3)this.waypoints.get(index2)));
            Vec3 vec3 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)this.waypoints.get(index2)).subtract(this.segmentStartAt(index2)));
            boolean flag = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract((Vec3)this.waypoints.get(index2))).lengthSqr() <= 0.25;
            boolean matched = flag || vec2.lengthSqr() < 1.0E-6 || vec3.lengthSqr() < 1.0E-6 || vec2.dot(vec3) >= 0.866 * vec2.length() * vec3.length();
            return matched && vec2.length() <= 1.5 ? ((KeyNode)this.nodes.get(index3)).createPosition() : null;
         } else {
            return null;
         }
      }
   }

   boolean isFlatHorizontalSegment(int idx) {
      Vec3 vec = (Vec3)this.waypoints.get(idx);
      Vec3 orNull = (Vec3)CollectionsKt.getOrNull(this.waypoints, idx + 1);
      if (orNull == null) {
         return false;
      } else {
         Vec3 vec2 = orNull;
         if (vec2.y < vec.y && this.isSteepVerticalDelta(vec, vec2)) {
            return true;
         } else {
            orNull = (Vec3)CollectionsKt.getOrNull(this.waypoints, idx + 2);
            if (orNull == null) {
               return false;
            } else {
               Vec3 vec3 = orNull;
               return Math.abs(vec2.y - vec.y) <= 1.25
                  && PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec2.subtract(vec)).length() <= 1.5
                  && vec3.y < vec2.y
                  && this.isSteepVerticalDelta(vec2, vec3);
            }
         }
      }
   }

   boolean isSharpCornerAt(int idx) {
      Vec3 vec = (Vec3)this.waypoints.get(idx);
      Vec3 vec2 = (Vec3)this.waypoints.get(idx + 1);
      Vec3 vec3;
      if (vec2.y < vec.y && this.isSteepVerticalDelta(vec, vec2)) {
         vec3 = vec2;
      } else {
         vec3 = (Vec3)CollectionsKt.getOrNull(this.waypoints, idx + 2);
         if (vec3 == null) {
            vec3 = vec2;
         }
      }

      Vec3 vec4 = vec3;
      Vec3 vec5 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(this.segmentStartAt(idx)));
      Vec3 vec6 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec4.subtract(vec));
      return vec5.lengthSqr() < 1.0E-12 || vec6.lengthSqr() < 1.0E-12 || vec5.dot(vec6) >= 0.0;
   }

   boolean canCutCornerAt(int idx, boolean flag, boolean flag2) {
      Vec3 orNull = (Vec3)CollectionsKt.getOrNull(this.waypoints, idx + 1);
      if (orNull == null) {
         return false;
      } else {
         Vec3 vec = orNull;
         boolean matched = flag
            || !flag2 && (((KeyNode)this.nodes.get(idx)).isLiquidlike() || ((KeyNode)this.nodes.get(idx + 1)).isLiquidlike());
         Vec3 vec2 = ((Vec3)this.waypoints.get(idx)).subtract(this.segmentStartAt(idx));
         Vec3 vec3 = matched ? vec2 : PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec2);
         Vec3 vec4 = vec.subtract((Vec3)this.waypoints.get(idx));
         Vec3 vec5 = matched ? vec4 : PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec4);
         double value = vec3.lengthSqr() * vec5.lengthSqr();
         return value > 1.0E-12 && vec3.dot(vec5) < 0.5 * Math.sqrt(value);
      }
   }

   public static boolean canCutCornerAtDefault(PredictiveRoute predictiveRoute, int idx, boolean flag, boolean flag2, int index, Object obj) {
      if ((index & 2) != 0) {
         flag = false;
      }

      if ((index & 4) != 0) {
         flag2 = false;
      }

      return predictiveRoute.canCutCornerAt(idx, flag, flag2);
   }

   static final boolean isDryGroundNode(PredictiveRoute predictiveRoute, int idx) {
      return !((KeyNode)predictiveRoute.nodes.get(idx)).isClimbable()
         && !((KeyNode)predictiveRoute.nodes.get(idx)).isLiquidlike()
         && ((Vec3)predictiveRoute.waypoints.get(idx)).y < predictiveRoute.segmentStartAt(idx).y
         && predictiveRoute.isSteepVerticalDelta(predictiveRoute.segmentStartAt(idx), (Vec3)predictiveRoute.waypoints.get(idx));
   }

   static final boolean matchesWalkablePredicate(PredictiveRoute predictiveRoute, Function1 callback, int idx) {
      return !((KeyNode)predictiveRoute.nodes.get(idx)).isClimbable()
         && !((KeyNode)predictiveRoute.nodes.get(idx)).isLiquidlike()
         && !((KeyNode)predictiveRoute.nodes.get(idx)).isSneak()
         && !((KeyNode)predictiveRoute.nodes.get(idx)).isEdge()
         && !(Boolean)callback.invoke(idx);
   }

   static final PredictiveRoute.GroundProjection projectOntoGroundSegment(PredictiveRoute predictiveRoute, Double doubleVal, Vec3 vec, int idx) {
      Vec3 vec2 = predictiveRoute.segmentStartWithFloorOverride(idx, doubleVal);
      Vec3 vec3 = PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, ((Vec3)predictiveRoute.waypoints.get(idx)).subtract(vec2));
      double value = vec3.lengthSqr() < 1.0E-12
         ? 1.0
         : RangesKt.coerceIn(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec.subtract(vec2)).dot(vec3) / vec3.lengthSqr(), 0.0, 1.0);
      return new PredictiveRoute.GroundProjection(idx, predictiveRoute.getCumulativeDistances()[idx] + vec3.length() * value, vec2.lerp((Vec3)predictiveRoute.waypoints.get(idx), value));
   }

   static final PredictiveRoute.WaterProgress projectOntoWaterSegment(PredictiveRoute predictiveRoute, Vec3 vec, int idx) {
      Vec3 vec2 = predictiveRoute.segmentStartAt(idx);
      Vec3 vec3 = ((Vec3)predictiveRoute.waypoints.get(idx)).subtract(vec2);
      double value = vec3.lengthSqr();
      double value2 = value < 1.0E-12 ? 0.0 : RangesKt.coerceIn(vec.subtract(vec2).dot(vec3) / value, 0.0, 1.0);
      Vec3 vec4 = vec2.add(vec3.scale(value2));
      return new PredictiveRoute.WaterProgress(idx, vec4, vec.distanceTo(vec4));
   }

   static final double waterProjectionError(Vec3 vec, PredictiveRoute.WaterProgress waterProgress) {
      Vec3 vec2 = vec.subtract(waterProgress.getPoint());
      return Math.hypot(PredictiveRoute.Companion.flattenHorizontalBridge(COMPANION, vec2).length(), Math.max(0.0, vec2.y));
   }

   static final boolean isDryDropSegment(PredictiveRoute predictiveRoute, int idx) {
      return !((KeyNode)predictiveRoute.nodes.get(idx)).isClimbable()
         && ((Vec3)predictiveRoute.waypoints.get(idx)).y < predictiveRoute.segmentStartAt(idx).y
         && predictiveRoute.isSteepVerticalDelta(predictiveRoute.segmentStartAt(idx), (Vec3)predictiveRoute.waypoints.get(idx));
   }

   public static final double[] buildCumulativeDistances(PredictiveRoute predictiveRoute) {
      double[] doubleVals = new double[predictiveRoute.nodes.size() + 1];
      double[] doubleVals2 = doubleVals;
      int idx = 0;

      for (int i = predictiveRoute.waypoints.size(); idx < i; idx++) {
         doubleVals2[idx + 1] = doubleVals2[idx] + ((Vec3)predictiveRoute.waypoints.get(idx)).subtract(predictiveRoute.segmentStartAt(idx)).horizontalDistance();
      }

      return doubleVals;
   }

   public static final boolean acceptAllPoints(Vec3 vec) {
      return true;
   }

   public static final class GroundFocus {
      public final double distance;
      public final Vec3 point;

      public GroundFocus(double distance2, Vec3 point2) {
         this.distance = distance2;
         this.point = point2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final Vec3 getPoint() {
         return this.point;
      }

      @Override
      public String toString() {
         Vec3 point2 = this.point;
         double distance2 = this.distance;
         return "GroundFocus(distance=" + distance2 + ", point=" + point2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.distance);
         return idx * 31 + this.point.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PredictiveRoute.GroundFocus)) {
            return false;
         } else {
            PredictiveRoute.GroundFocus groundFocus = (PredictiveRoute.GroundFocus)other;
            return !(Double.compare(this.distance, groundFocus.distance) != 0) && (Objects.equals(this.point, groundFocus.point));
         }
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final double estimateMoveSpeed(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() / (playerPhysicsSimulator.isEnabled() ? 0.546 : 0.91);
      }

      private double computeStoppingDistance(double doubleVal) {
         double value = doubleVal;

         double value2;
         for (value2 = 0.0; value > 0.0; value = (value - 0.08) * 0.98) {
            value2 += value;
         }

         return value2;
      }

      private Vec3 flattenHorizontal(Vec3 vec) {
         return new Vec3(vec.x, 0.0, vec.z);
      }

      private double[] computeSegmentFloorYs(List list, List list2, Vec3 vec) {
         int idx = 0;
         int count = list.size();

         double[] doubleVals;
         for (doubleVals = new double[count]; idx < count; idx++) {
            doubleVals[idx] = Double.POSITIVE_INFINITY;
         }

         double[] doubleVals2 = doubleVals;
         idx = 0;
         Iterator it = list.iterator();
         int index2 = 0;

         while (it.hasNext()) {
            int index3 = index2++;
            KeyNode keyNode = (KeyNode)it.next();
            int index4 = idx;

            while (index4 < list2.size() && !Objects.equals(((PathNode)list2.get(index4)).getKey(), keyNode.getKey())) {
               index4++;
            }

            if (index4 == list2.size()) {
               break;
            }

            Integer intVal;
            if (index3 == 0) {
               Iterable intRange = new IntRange(idx, index4);
               Object obj = null;
               boolean flag = false;
               Iterator it2 = intRange.iterator();

               while (true) {
                  if (!it2.hasNext()) {
                     intVal = (Integer)(!flag ? null : obj);
                     break;
                  }

                  Object item = it2.next();
                  int index5 = ((Number)item).intValue();
                  PathNode pathNode = (PathNode)list2.get(index5);
                  if (((Number)pathNode.getKey().get(0)).intValue() == (int)Math.floor(vec.x)
                     && ((Number)pathNode.getKey().get(2)).intValue() == (int)Math.floor(vec.z)) {
                     if (flag) {
                        intVal = null;
                        break;
                     }

                     obj = item;
                     flag = true;
                  }
               }

            } else {
               intVal = idx;
            }

            Integer intVal2 = intVal;
            if (intVal2 != null && !keyNode.isLiquidlike() && !keyNode.isClimbable()) {
               KeyNode orNull = (KeyNode)CollectionsKt.getOrNull(list, index3 - 1);
               if (!(orNull != null) || (!orNull.isLiquidlike())) {
                  double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
                  int index6 = intVal2;
                  int index7 = index4;
                  for (; index6 <= index7; index6++) {
                        PathNode pathNode2 = (PathNode)list2.get(index6);
                        if (pathNode2.isLiquid() || pathNode2.isClimbable()) {
                           POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
                           break;
                        }

                        POSITIVE_INFINITY = Math.min(POSITIVE_INFINITY, pathNode2.getTopBound());
                                          }

                  doubleVals2[index3] = POSITIVE_INFINITY;
               }
            }

            idx = index4;
         }

         return doubleVals2;
      }

      public static final double[] computeSegmentFloorYsBridge(PredictiveRoute.Companion companion, List list, List list2, Vec3 vec) {
         return companion.computeSegmentFloorYs(list, list2, vec);
      }

      public static final Vec3 flattenHorizontalBridge(PredictiveRoute.Companion companion, Vec3 vec) {
         return companion.flattenHorizontal(vec);
      }

      public static final double computeStoppingDistanceBridge(PredictiveRoute.Companion companion, double doubleVal) {
         return companion.computeStoppingDistance(doubleVal);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static final class GroundProjection {
      public final int index;
      public final double distance;
      public final Vec3 point;

      public GroundProjection(int index2, double distance2, Vec3 point2) {
         this.index = index2;
         this.distance = distance2;
         this.point = point2;
      }

      public final int getIndex() {
         return this.index;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final Vec3 getPoint() {
         return this.point;
      }

      @Override
      public String toString() {
         Vec3 point2 = this.point;
         double distance2 = this.distance;
         int index2 = this.index;
         return "GroundProjection(index=" + index2 + ", distance=" + distance2 + ", point=" + point2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.index);
         idx = idx * 31 + Double.hashCode(this.distance);
         return idx * 31 + this.point.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PredictiveRoute.GroundProjection)) {
            return false;
         } else {
            PredictiveRoute.GroundProjection groundProjection = (PredictiveRoute.GroundProjection)other;
            if (this.index != groundProjection.index) {
               return false;
            } else {
               return !(Double.compare(this.distance, groundProjection.distance) != 0) && (Objects.equals(this.point, groundProjection.point));
            }
         }
      }
   }


   public static final class WaterProgress {
      public final int index;
      public final Vec3 point;
      public final double crossTrack;

      public WaterProgress(int index2, Vec3 point2, double crossTrack2) {
         this.index = index2;
         this.point = point2;
         this.crossTrack = crossTrack2;
      }

      public final int getIndex() {
         return this.index;
      }

      public final Vec3 getPoint() {
         return this.point;
      }

      public final double getCrossTrack() {
         return this.crossTrack;
      }

      @Override
      public String toString() {
         double crossTrack2 = this.crossTrack;
         Vec3 point2 = this.point;
         int index2 = this.index;
         return "WaterProgress(index=" + index2 + ", point=" + point2 + ", crossTrack=" + crossTrack2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.index);
         idx = idx * 31 + this.point.hashCode();
         return idx * 31 + Double.hashCode(this.crossTrack);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PredictiveRoute.WaterProgress)) {
            return false;
         } else {
            PredictiveRoute.WaterProgress waterProgress = (PredictiveRoute.WaterProgress)other;
            if (this.index != waterProgress.index) {
               return false;
            } else {
               return (Objects.equals(this.point, waterProgress.point)) && (Double.compare(this.crossTrack, waterProgress.crossTrack) == 0);
            }
         }
      }
   }

}
