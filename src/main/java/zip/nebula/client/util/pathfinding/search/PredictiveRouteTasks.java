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

/** Extracted helper routines for {@link PredictiveRoute}. */
final class PredictiveRouteTasks {
    private PredictiveRouteTasks() {}

    static int advanceNodeIndexCore(PredictiveRoute self, Vec3 vec, int idx, double doubleVal, boolean flag, boolean flag2, Vec3 vec2, boolean flag3, double doubleVal2) {
      int index = 0;
      index = RangesKt.coerceIn(idx, CollectionsKt.getIndices(self.waypoints));
      if (((KeyNode)self.nodes.get(index)).isLiquid() && !((KeyNode)self.nodes.get(index)).isClimbable()) {
         PredictiveRoute.WaterProgress waterProgress = PredictiveRoute.projectOntoWaterRouteDefault(self, vec, index, false, 4, null);
         if (waterProgress.getIndex() > index) {
            return waterProgress.getIndex();
         }
      }

      if (index == 0
         && self.startsOnFirstNode
         && flag3
         && !((KeyNode)self.nodes.get(0)).isLiquidlike()
         && !((KeyNode)self.nodes.get(0)).isEdge()
         && !((KeyNode)self.nodes.get(0)).isClimbable()) {
         Vec3 vec3 = vec.subtract((Vec3)self.waypoints.get(0));
         if (Math.abs(vec3.x) < 0.8 && Math.abs(vec3.z) < 0.8 && Math.abs(vec3.y) <= 0.65) {
            index = 1;
         }
      }

      boolean matched = false;
      byte sizeDp = 8;

      for (int i = 0; i < sizeDp; i++) {
         if (index == CollectionsKt.getLastIndex(self.waypoints)) {
            return index;
         }

         KeyNode keyNode = (KeyNode)self.nodes.get(index);
         Vec3 vec4 = (Vec3)self.waypoints.get(index);
         Vec3 vec5 = self.segmentStartAt(index);
         Vec3 vec6 = (Vec3)self.waypoints.get(index + 1);
         boolean matched2 = vec4.y < vec5.y && self.isSteepVerticalDelta(vec5, vec4);
         boolean matched3 = !flag2
            && !flag
            && keyNode.isLiquidlike()
            && (
               matched2 && ((KeyNode)self.nodes.get(index + 1)).isLiquidlike()
                  || keyNode.isLiquid()
                     && !keyNode.isClimbable()
                     && !matched2
                     && !((KeyNode)self.nodes.get(index + 1)).isClimbable()
                     && (!((KeyNode)self.nodes.get(index + 1)).isLiquidlike() || Math.abs(((Vec3)self.waypoints.get(index + 1)).y - vec4.y) <= 0.5)
            );
         boolean matched4 = (flag2 || keyNode.isLiquidlike()) && !matched3 && !flag3;
         if (!flag2 && !flag && keyNode.isLiquid() && !keyNode.isClimbable() && matched2 && !((KeyNode)self.nodes.get(index + 1)).isLiquidlike()) {
            return index;
         }

         double value = matched4 ? 0.5 : 0.65;
         boolean matched5 = matched4
            && !flag2
            && keyNode.isLiquidlike()
            && ((KeyNode)self.nodes.get(index + 1)).isLiquidlike()
            && vec5.y > vec4.y
            && vec.y - vec4.y > value
            && vec.y - vec4.y <= 1.25;
         boolean matched6 = flag2 && keyNode.isLiquid() && !keyNode.isClimbable();
         double value2 = self.hasUpcomingAscent(index) ? 0.8 : 2.5;
         boolean matched7 = flag3 && !matched4 && !keyNode.isClimbable() && !keyNode.isEdge() && !matched2 && vec.y - vec4.y > value && vec.y - vec4.y <= 1.25;
         boolean matched8;
         if (matched5) {
            matched8 = true;
         } else if (flag && self.isWaterVerticalTransition(index)) {
            double value3 = Math.min(vec4.y, vec6.y) - value;
            double value4 = Math.max(vec4.y, vec6.y) + value;
            double y = vec.y;
            matched8 = ((value3 <= y) && (y <= value4));
         } else if (matched6) {
            double value5 = -value2;
            double value6 = vec.y - vec4.y;
            matched8 = ((value5 <= value6) && (value6 <= value));
         } else {
            matched8 = !flag && !matched4 ? vec.y >= vec4.y - 0.1 : Math.abs(vec.y - vec4.y) <= value || matched7;
         }

         boolean matched9 = matched8;
         double value7 = keyNode.isEdge() ? 0.35 : 0.65;
         boolean matched10 = !flag && vec6.y < vec4.y && self.isSteepVerticalDelta(vec4, vec6);
         boolean matched11 = matched2 && !matched4;
         if (matched11 && flag && vec.y > vec4.y + value) {
            return index;
         }

         if (matched11 && !keyNode.isEdge() && Math.abs(vec.y - vec4.y) <= value && self.isWithinSegmentTolerance(vec, index + 1, 1.5)) {
            index++;
         } else {
            Vec3 vec7 = PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, vec4.subtract(vec5));
            boolean matched12 = !flag
               && vec7.lengthSqr() > 1.0E-12
               && PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, vec.subtract(vec4)).dot(vec7) > 1.25 * Math.sqrt(vec7.lengthSqr())
               && vec.y <= vec5.y + PredictiveRoute.Companion.computeStoppingDistanceBridge(PredictiveRoute.COMPANION, doubleVal2);
            boolean matched13 = !matched4 && !keyNode.isClimbable() && self.isFlatHorizontalSegment(index) && !self.isSharpCornerAt(index);
            Double value8;
            if (matched13) {
               value8 = 0.3;
            } else if (!matched11) {
               value8 = null;
            } else if (!self.isFlatHorizontalSegment(index)) {
               value8 = 2.0;
            } else if (self.isSharpCornerAt(index)) {
               value8 = null;
            } else {
               value8 = value;
            }
            if (value8 != null && !matched12 && vec.y > vec4.y + value8) {
               return index;
            }

            boolean matched14 = matched11 && (!keyNode.isEdge() || matched10) && !matched && vec.y <= vec5.y - 1.0;
            double value9 = matched14 ? 1.25 : Math.min(RangesKt.coerceAtLeast(doubleVal, 0.35), value7);
            Vec3 vec8 = PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, vec.subtract(vec4));
            boolean matched15 = matched14 && vec6.y < vec4.y && vec.y < vec4.y;
            if ((matched9 || matched15) && vec8.lengthSqr() <= value9 * value9) {
               if (matched14) {
                  matched = true;
               }

               index++;
            } else {
               boolean matched16 = PredictiveRoute.canCutCornerAtDefault(self, index, false, flag3, 2, null);
               if (self.shouldSkipNode(vec2, vec, index, matched16 ? value9 : value7, value, matched4 && !matched5, !flag && !matched4, matched6 ? value2 : value)) {
                  if (matched14 && matched16) {
                     matched = true;
                  }

                  index++;
               } else {
                  Vec3 vec9 = PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, vec4.subtract(vec5));
                  double count = vec9.length();
                  if (!matched4
                     && count >= 1.0E-6
                     && vec6.y < vec4.y
                     && vec8.dot(vec9) >= 0.0
                     && vec8.lengthSqr() <= 16.0
                     && vec.y < vec4.y - (flag ? value : 0.1)) {
                     index++;
                  } else if (!flag
                     && !flag2
                     && !matched4
                     && matched9
                     && !keyNode.isEdge()
                     && !keyNode.isClimbable()
                     && !matched11
                     && !self.isDryLedgeStep(index + 1)
                     && count >= 1.0E-6
                     && vec8.lengthSqr() <= 16.0
                     && self.isAlignedWithDirection(vec8, vec9.scale(1.0 / count), PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, vec6.subtract(vec4)))) {
                     index++;
                  } else {
                     if (!matched9) {
                        return index;
                     }

                     if (count < 1.0E-6) {
                        return index;
                     }

                     Vec3 vec10 = vec9.scale(1.0 / count);
                     double value10 = vec8.dot(vec10);
                     if (!matched16) {
                        double value11 = RangesKt.coerceAtLeast(vec8.lengthSqr() - value10 * value10, 0.0);
                        if (value10 >= 0.0 && value11 <= value7 * value7) {
                           index++;
                           continue;
                        }
                     }

                     Vec3 vec11 = PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, vec6.subtract(vec4));
                     double count2 = vec11.length();
                     if (count2 < 1.0E-6) {
                        return index;
                     }

                     double value12 = vec8.dot(vec11.scale(1.0 / count2));
                     double value13 = RangesKt.coerceAtLeast(vec8.lengthSqr() - value12 * value12, 0.0);
                     double value14 = Objects.equals(self.evaluatedTurns.get(index), true) ? Math.max(value7, 1.0) : value7;
                     if (value12 < -0.05 || value12 > count2 || value13 > value14 * value14) {
                        return index;
                     }

                     if (value10 < 0.0) {
                        if (keyNode.isEdge() || matched4) {
                           return index;
                        }

                        double value15 = value10 >= -count
                           ? Math.sqrt(RangesKt.coerceAtLeast(vec8.lengthSqr() - value10 * value10, 0.0))
                           : PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, vec.subtract(vec5)).length();
                        if (Math.sqrt(value13) >= value15) {
                           return index;
                        }
                     }

                     index++;
                  }
               }
            }
         }
      }

      return index;
   }

    static Vec3 pointAtDistance(PredictiveRoute self, double doubleVal, Double doubleVal2) {
      int idx = RangesKt.coerceAtLeast(self.anchorIndex, 0);
      double value = self.getCumulativeDistances()[idx];
      if (doubleVal < value) {
         Iterator it = (new IntRange(idx, CollectionsKt.getLastIndex(self.waypoints))).iterator();

         Vec3 vec;
         while (true) {
            if (it.hasNext()) {
               int index = ((IntIterator)it).nextInt();
               Vec3 vec2 = PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, ((Vec3)self.waypoints.get(index)).subtract(self.segmentStartAt(index)));
               vec = vec2.lengthSqr() > 1.0E-12 ? vec2 : null;
               Vec3 vec3 = vec != null ? vec.normalize() : null;
               if (vec3 == null) {
                  continue;
               }

               vec = vec3;
               break;
            }

            vec = null;
            break;
         }

         if (vec == null) {
            return self.segmentStartWithFloorOverride(idx, doubleVal2);
         } else {
            Vec3 vec4 = vec;
            return self.segmentStartWithFloorOverride(idx, doubleVal2).add(vec4.scale(doubleVal - value));
         }
      } else {
         if (doubleVal <= ArraysKt.last(self.getCumulativeDistances())) {
            int index2 = self.findSegmentIndexForDistance(doubleVal);
            if (index2 <= CollectionsKt.getLastIndex(self.waypoints)) {
               double value2 = self.getCumulativeDistances()[index2 + 1] - self.getCumulativeDistances()[index2];
               return self.segmentStartWithFloorOverride(index2, doubleVal2).lerp((Vec3)self.waypoints.get(index2), RangesKt.coerceIn((doubleVal - self.getCumulativeDistances()[index2]) / value2, 0.0, 1.0));
            }
         }

         Iterator it2 = RangesKt.downTo(CollectionsKt.getLastIndex(self.waypoints), idx).iterator();

         Vec3 vec5;
         while (true) {
            if (it2.hasNext()) {
               int index3 = ((IntIterator)it2).nextInt();
               Vec3 vec6 = PredictiveRoute.Companion.flattenHorizontalBridge(PredictiveRoute.COMPANION, ((Vec3)self.waypoints.get(index3)).subtract(self.segmentStartAt(index3)));
               vec5 = vec6.lengthSqr() > 1.0E-12 ? vec6 : null;
               Vec3 vec7 = vec5 != null ? vec5.normalize() : null;
               if (vec7 == null) {
                  continue;
               }

               vec5 = vec7;
               break;
            }

            vec5 = null;
            break;
         }

         if (vec5 == null) {
            return (Vec3)CollectionsKt.last(self.waypoints);
         } else {
            Vec3 vec8 = vec5;
            return ((Vec3)CollectionsKt.last(self.waypoints)).add(vec8.scale(doubleVal - ArraysKt.last(self.getCumulativeDistances())));
         }
      }
   }

    static Integer findBestRecoveryNode(PredictiveRoute self, Vec3 vec, int idx, Function2 block) {
      Iterable intRange = new IntRange(RangesKt.coerceIn(idx, CollectionsKt.getIndices(self.waypoints)), CollectionsKt.getLastIndex(self.waypoints));
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         Vec3 vec2 = self.segmentStartAt(index);
         Vec3 vec3 = ((Vec3)self.waypoints.get(index)).subtract(vec2);
         double value = vec3.lengthSqr() < 1.0E-12 ? 1.0 : RangesKt.coerceIn(vec.subtract(vec2).dot(vec3) / vec3.lengthSqr(), 0.0, 1.0);
         list.add(TuplesKt.to(index, vec.distanceToSqr(vec2.add(vec3.scale(value)))));
      }

      intRange = (List)list;
      list = new ArrayList();

      for (Object item : intRange) {
         Pair pair = (Pair)item;
         if (((Number)pair.getSecond()).doubleValue() <= 16.0) {
            list.add(item);
         }
      }

      Object iterable = list;
      Comparator pairSecondComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpSecond = (Comparable)cmpPair.getSecond();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getSecond());
      });
      intRange = CollectionsKt.take(CollectionsKt.sortedWith(((Iterable) iterable), ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (pairSecondComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            Pair cmpPair2 = (Pair)_cmpB2;
            Comparable cmpFirst = (Comparable)cmpPair2.getFirst();
            cmpPair2 = (Pair)_cmpA2;
            Comparable cmpComparable2 = cmpFirst;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, (Comparable)cmpPair2.getFirst());
         }

         return cmpIdx2;
      })), 8);
      Iterator it2 = intRange.iterator();

      iterable = null;
      while (it2.hasNext()) {
            Object obj = it2.next();
            Pair pair2 = (Pair)obj;
            int index2 = ((Number)pair2.component1()).intValue();
            if (!(Boolean)block.invoke(index2, self.waypoints.get(index2))) {
               continue;
            }

            iterable = obj;
            break;
         }

      Object pair3 = (iterable);
      return pair3 != null ? (Integer)((Pair) pair3).getFirst() : null;
   }
}
