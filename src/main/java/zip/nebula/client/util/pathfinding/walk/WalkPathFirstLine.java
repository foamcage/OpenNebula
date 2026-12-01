package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

public final class WalkPathFirstLine {
      public final PrimaryNamedEntry nestedState;
      public final WalkSessionContext walkConfig;
      public final List items;
      public final List primaryItems;
      public final PathResult clientClass;
      public final int count;
      public int primaryCount;
      public final int secondaryCount;
      public final boolean enabled;
      public final Double value;
      public final ArrayList entries;
      public WalkPathModels.FailedAfter stateValue;
      public List secondaryItems;
      public int alternateCount;
      public final long timestamp;
      public int fallbackCount;
      public int extendedCount;
      public final HashSet seenSet;
      public final WalkPathExecutor this$0;

      public WalkPathFirstLine(WalkPathExecutor walkPathExecutor, PrimaryNamedEntry primaryNamedEntry, WalkSessionContext walkSessionContext, List list, boolean[] flags, List list2, Integer intVal) {
         int idx;
         WalkPathFirstLine firstLine;
         label53: {
            this.this$0 = walkPathExecutor;
            /* implicit super(); */
            this.nestedState = primaryNamedEntry;
            this.walkConfig = walkSessionContext;
            this.items = list;
            this.primaryItems = list2;
            this.clientClass = this.walkConfig.getWalkRouteComponent();
            this.count = RangesKt.coerceAtMost(this.walkConfig.getWalkProgress().getPathIndex(), CollectionsKt.getLastIndex(this.clientClass.getKeynodes()));
            firstLine = this;
            if (intVal != null) {
               int index = intVal.intValue();
               boolean flag = index >= this.count;
               firstLine = this;
               if ((flag ? intVal : null) != null) {
                  idx = (flag ? intVal : null);
                  break label53;
               }
            }

            idx = this.resolveCount(flags);
         }

         firstLine.primaryCount = idx;
         this.secondaryCount = this.resolveCountAlt(this.primaryCount);
         Iterable intRange = (Iterable)(new IntRange(this.count, this.secondaryCount));
         boolean matched;
         if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
            matched = false;
         } else {
            label62: {
               Iterator it = intRange.iterator();

               while (it.hasNext()) {
                  int index2 = ((IntIterator)it).nextInt();
                  if (this.clientClass.findJumpEndingAt(index2) != null) {
                     matched = true;
                     break label62;
                  }
               }

               matched = false;
            }
         }

         boolean matched2 = matched;
         this.enabled = matched2;
         this.value = this.clientClass.getSegmentDuration(this.count, this.secondaryCount);
         this.entries = new ArrayList();
         this.secondaryItems = this.items;
         this.timestamp = System.nanoTime();
         Map[] maps = new Map[]{WalkPathExecutor.accessLookupMap(this.walkConfig.getPathWalker())};
         this.seenSet = SetsKt.hashSetOf(maps);
      }

      private int resolveCount(boolean[] flags) {
         List keynodes = this.clientClass.getKeynodes();
         boolean flag = false;
         double value2 = 0.0;
         int count2 = this.count;
         int lastIndex = CollectionsKt.getLastIndex(keynodes);
         for (; count2 <= lastIndex; count2++) {
               if (count2 > this.count) {
                  value2 += ((KeyNode)keynodes.get(count2 - 1)).createPosition().distanceTo(((KeyNode)keynodes.get(count2)).createPosition());
               }

               if (this.clientClass.findJumpEndingAt(count2) != null) {
                  flag = true;
               }

               if (count2 > this.count && flags[count2] && (flag || value2 >= 16.0) || value2 >= 48.0) {
                  return count2;
               }

         }

         return CollectionsKt.getLastIndex(keynodes);
      }

      private int resolveCountAlt(int idx) {
         List keynodes = this.clientClass.getKeynodes();
         double value2 = 0.0;
         int index = idx + 1;
         int lastIndex = CollectionsKt.getLastIndex(keynodes);
         for (; index <= lastIndex; index++) {
               value2 += ((KeyNode)keynodes.get(index - 1)).createPosition().distanceTo(((KeyNode)keynodes.get(index)).createPosition());
               if (this.clientClass.findJumpEndingAt(index) != null || value2 >= 6.0) {
                  return index;
               }

         }

         return CollectionsKt.getLastIndex(keynodes);
      }

      private boolean isWalkConfig(WalkSessionContext walkSessionContext, int idx) {
         return walkSessionContext.getWalkProgress().getPathIndex() > idx
            || walkSessionContext.getWalkProgress().getPathIndex() >= CollectionsKt.getLastIndex(walkSessionContext.getItems())
               && !walkSessionContext.getPathWalker().isSecondaryEnabled()
               && !WalkPathExecutor.isWalkPathExecutor(walkSessionContext.getPathWalker());
      }

      private WalkPathModels.FailedAfter resolveItems(List list, boolean flag) {
         Iterator it = list.iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            WalkPathModels.StateData stateData = (WalkPathModels.StateData)it.next();
            WalkSessionContext walkConfig2 = stateData.getWalkConfig();
            if (walkConfig2.getPathWalker().isSecondaryEnabled()) {
               return new WalkPathModels.FailedAfter(list, null, true, Double.POSITIVE_INFINITY, false);
            }

            if (this.isWalkConfig(walkConfig2, this.secondaryCount)) {
               return new WalkPathModels.FailedAfter(list, index + 1, false, (double)(index + 1), flag);
            }
         }

         WalkSessionContext walkSessionContext;
         label21: {
            WalkPathModels.StateData stateData2 = (WalkPathModels.StateData)CollectionsKt.lastOrNull(list);
            if (stateData2 != null) {
               walkSessionContext = stateData2.getWalkConfig();
               if (walkSessionContext != null) {
                  break label21;
               }
            }

            walkSessionContext = this.walkConfig;
         }

         WalkSessionContext walkSessionContext2 = walkSessionContext;
         PredictiveRoute predictiveRoute = WalkPathExecutor.accessSecondaryClientClass(walkSessionContext2.getPathWalker());
         double value2 = predictiveRoute.remainingDistanceFrom(((KeyNode)this.clientClass.getKeynodes().get(this.secondaryCount)).createPosition(), this.secondaryCount);
         double value3 = RangesKt.coerceAtLeast(predictiveRoute.remainingDistanceFrom(walkSessionContext2.getSimPlayerState().getPosition(), walkSessionContext2.getWalkProgress().getPathIndex()) - value2, 0.0);
         return new WalkPathModels.FailedAfter(list, null, false, (double)list.size() + value3 / 0.28 + 20.0, flag);
      }

      private int resolveCountExtra(List list) {
         Iterator it = list.iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            WalkPathModels.StateData stateData = (WalkPathModels.StateData)it.next();
            if (this.isWalkConfig(stateData.getWalkConfig(), this.primaryCount) || stateData.getWalkConfig().getPathWalker().isSecondaryEnabled()) {
               return index + 1;
            }
         }

         return list.size();
      }

      private Map resolveLookupMap(WalkPathModels.FailedAfter failedAfter) {
         HashMap map = new HashMap();
         int count2 = this.count;
         Iterator it = failedAfter.getItems().iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            WalkPathModels.StateData stateData = (WalkPathModels.StateData)it.next();
            int pathIndex = stateData.getWalkConfig().getWalkProgress().getPathIndex();

            for (int i = count2; i < pathIndex; i++) {
               if (this.clientClass.findJumpEndingAt(i) != null) {
                  map.putIfAbsent(i, index + 1);
               }
            }

            count2 = Math.max(count2, pathIndex);
         }

         return map;
      }

      public final WalkPathModels.FallbackStateData getState() {
      PrimaryNamedEntry primaryNamedEntry = null;
         WalkPathModels.FailedAfter failedAfter = invokeWithDefaults(this, this.items, null, false, 4, null);
         if (failedAfter == null) {
            throw new IllegalStateException("the first line is never cut short".toString());
         } else {
            WalkPathModels.FailedAfter failedAfter2 = failedAfter;
            this.stateValue = failedAfter2;
            this.entries.add(failedAfter2);
            if (!this.primaryItems.isEmpty()) {
               failedAfter = invokeWithDefaults(this, this.primaryItems, null, false, 4, null);
               if (failedAfter != null) {
                  WalkPathModels.FailedAfter failedAfter3 = failedAfter;
                  this.entries.add(failedAfter3);
                  if (failedAfter3.isFailedAfter(failedAfter2)) {
                     this.stateValue = failedAfter3;
                  }
               }
            }

            String str = "converged";
            boolean isEmpty = this.items.isEmpty();

            while (!this.nestedState.isPrimaryEnabled()) {
               this.processTargetPrimary();
               if (this.stateValue == null) {
                  String text = "Required value was null.";
                  throw new IllegalStateException(text.toString());
               }

               WalkPathModels.FailedAfter stateValue2 = this.stateValue;
               if (this.alternateCount >= this.resolveCountExtra(stateValue2.getItems())) {
                  str = "taken";
               } else if (!this.enabled) {
                  boolean flag = stateValue2.getIndex() == null && System.nanoTime() - this.timestamp <= 1500000000L;
                  Pair pair2 = flag ? this.resolvePair() : null;
                  if (pair2 != null) {
                     WalkPathModels.StateData stateData = (WalkPathModels.StateData)((WalkPathModels.FailedAfter)pair2.getFirst()).getItems().get(((Number)pair2.getSecond()).intValue());
                     WalkPathModels.FailedAfter first = (WalkPathModels.FailedAfter)pair2.getFirst();
                     int idx = ((Number)pair2.getSecond()).intValue();
                     Map map = WalkPathExecutor.accessLookupMap(stateData.getWalkConfig().getPathWalker());
                     WalkPathModels.NamedEntry nestedState2 = stateData.getNestedState();
                     if (nestedState2 == null) {
                        String text2 = "Required value was null.";
                        throw new IllegalStateException(text2.toString());
                     }

                     WalkPathModels.FallbackStateData fallbackStateData = this.resolveTarget(first, idx, map, nestedState2);
                     if (fallbackStateData != null) {
                        return fallbackStateData;
                     }
                     continue;
                  }

                  WalkPathModels.NamedEntry namedEntry = flag ? this.resolveTarget() : null;
                  if (namedEntry != null) {
                     WalkPathModels.FallbackStateData fallbackStateData2 = this.resolveTarget(stateValue2, stateValue2.getItems().size(), WalkPathExecutor.accessLookupMap(this.walkConfig.getPathWalker()), namedEntry);
                     if (fallbackStateData2 != null) {
                        return fallbackStateData2;
                     }
                     continue;
                  }

                  str = "no jumps";
               } else if (this.value != null && stateValue2.getIndex() != null && stateValue2.getDistance() <= this.value + 2.0) {
                  String text3 = "%.1f";
                  Object[] objs = new Object[]{stateValue2.getDistance() - this.value};
                  str = "within " + String.format(text3, objs) + " ticks of the guide";
               } else if (this.extendedCount >= 6 && stateValue2.getIndex() != null && !stateValue2.isState()) {
                  str = "stalled";
               } else if (System.nanoTime() - this.timestamp > 1500000000L) {
                  str = "out of time";
               } else {
                  Pair pair3 = this.resolvePair();
                  if (pair3 != null) {
                     WalkPathModels.StateData stateData2 = (WalkPathModels.StateData)((WalkPathModels.FailedAfter)pair3.getFirst()).getItems().get(((Number)pair3.getSecond()).intValue());
                     WalkPathModels.FailedAfter first2 = (WalkPathModels.FailedAfter)pair3.getFirst();
                     int index = ((Number)pair3.getSecond()).intValue();
                     Map map2 = WalkPathExecutor.accessLookupMap(stateData2.getWalkConfig().getPathWalker());
                     WalkPathModels.NamedEntry nestedState3 = stateData2.getNestedState();
                     if (nestedState3 == null) {
                        String text4 = "Required value was null.";
                        throw new IllegalStateException(text4.toString());
                     }

                     WalkPathModels.FallbackStateData fallbackStateData3 = this.resolveTarget(first2, index, map2, nestedState3);
                     if (fallbackStateData3 != null) {
                        return fallbackStateData3;
                     }
                     continue;
                  }

                  Pair pair4 = this.resolvePairPrimary();
                  if (pair4 != null) {
                     this.processTarget((WalkPathModels.FailedAfter)pair4.getFirst(), ((Number)pair4.getSecond()).intValue());
                     continue;
                  }

                  if (stateValue2.getIndex() == null) {
                     if (!isEmpty) {
                        isEmpty = true;
                        ArrayList list = new ArrayList(stateValue2.getItems().subList(0, this.alternateCount));
                        this.entries.clear();
                        this.stateValue = null;
                        this.secondaryItems = list;
                        failedAfter = invokeWithDefaults(this, list, null, false, 4, null);
                        if (failedAfter == null) {
                           throw new IllegalStateException("the first line is never cut short".toString());
                        }

                        WalkPathModels.FailedAfter failedAfter4 = failedAfter;
                        this.stateValue = failedAfter4;
                        this.entries.add(failedAfter4);
                        continue;
                     }

                     WalkPathModels.NamedEntry namedEntry2 = this.resolveTarget();
                     if (namedEntry2 != null) {
                        WalkPathModels.NamedEntry namedEntry3 = namedEntry2;
                        WalkPathModels.FallbackStateData fallbackStateData4 = this.resolveTarget(stateValue2, stateValue2.getItems().size(), WalkPathExecutor.accessLookupMap(this.walkConfig.getPathWalker()), namedEntry3);
                        if (fallbackStateData4 != null) {
                           return fallbackStateData4;
                        }
                        continue;
                     }
                  }
               }

               if (this.stateValue == null) {
                  String text5 = "Required value was null.";
                  throw new IllegalStateException(text5.toString());
               }

               int index2;
               int index3;
               int index4;
               int index5;
               WalkPathModels.FailedAfter failedAfter5;
               String text6;
               label172: {
                  stateValue2 = this.stateValue;
                  index2 = this.resolveCountExtra(stateValue2.getItems());
                  this.processItems(stateValue2.getItems(), index2);
                  primaryNamedEntry = this.nestedState;
                  index3 = this.count;
                  index4 = this.primaryCount;
                  index5 = this.secondaryCount;
                  failedAfter5 = stateValue2;
                  if (this.value != null) {
                     double value2 = this.value.doubleValue();
                     int index6 = index5;
                     int index7 = index4;
                     int index8 = index3;
                     PrimaryNamedEntry primaryNamedEntry2 = primaryNamedEntry;
                     String text7 = "%.1f";
                     Object[] objs2 = new Object[]{value2};
                     String formatted = String.format(text7, objs2);
                     primaryNamedEntry = primaryNamedEntry2;
                     index3 = index8;
                     index4 = index7;
                     index5 = index6;
                     failedAfter5 = stateValue2;
                     text6 = formatted;
                     if (formatted != null) {
                        break label172;
                     }
                  }

                  text6 = "none";
               }

               double distance2 = failedAfter2.getDistance();
               String text8 = text6;
               WalkPathModels.FailedAfter failedAfter6 = failedAfter5;
               int index9 = index5;
               int index10 = index4;
               int index11 = index3;
               PrimaryNamedEntry primaryNamedEntry3 = primaryNamedEntry;
               String text9 = "%.1f";
               Object[] objs3 = new Object[]{distance2};
               String formatted2 = String.format(text9, objs3);
               int fallbackCount2 = this.fallbackCount;
               long val = (System.nanoTime() - this.timestamp) / (long)1000000;
               int index12 = fallbackCount2;
               primaryNamedEntry3.applyText(
                  "PLAN_SEGMENT nodes "
                     + index11
                     + ".."
                     + index10
                     + " (milestone "
                     + index9
                     + "): "
                     + failedAfter6
                     + ", guide "
                     + text8
                     + ", first line "
                     + formatted2
                     + ", "
                     + index12
                     + " forks, stopped: "
                     + str
                     + ", "
                     + val
                     + " ms"
               );
               List list2 = stateValue2.getItems().subList(index2, stateValue2.getItems().size());
               WalkSessionContext walkSessionContext = index2 > 0 ? ((WalkPathModels.StateData)stateValue2.getItems().get(index2 - 1)).getWalkConfig() : this.walkConfig;
               return new WalkPathModels.FallbackStateData(walkSessionContext, list2, index2 == 0 || list2.isEmpty() && !stateValue2.isPrimaryEnabled());
            }

            throw new WalkPathModels.Holder();
         }
      }

      private WalkPathModels.NamedEntry resolveTarget() {
         WalkPathExecutor pathWalker = this.walkConfig.getPathWalker();
         Iterable jumps = this.clientClass.getJumps();
         Collection list = new ArrayList();

         for (Object item : jumps) {
            RouteJump routeJump2 = (RouteJump)item;
            int count2 = this.count;
            int secondaryCount2 = this.secondaryCount;
            int landing = routeJump2.getLanding();
            if (((count2 <= landing) && (landing <= secondaryCount2)) && WalkPathExecutor.resolveCountAlt(pathWalker, routeJump2) != 0) {
               list.add(item);
            }
         }

         List list2;
         boolean matched;
         label176: {
            list2 = (List)list;
            if (WalkPathExecutor.accessSecondaryPosition(pathWalker) == null) {
               if (this.stateValue == null) {
                  String str = "Required value was null.";
                  throw new IllegalStateException(str.toString());
               }

               Iterable items2 = this.stateValue.getItems();
               if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
                  matched = false;
               } else {
                  label209: {
                     for (Object item2 : items2) {
                        WalkPathModels.StateData stateData = (WalkPathModels.StateData)item2;
                        if (WalkPathExecutor.accessSecondaryPosition(stateData.getWalkConfig().getPathWalker()) != null) {
                           matched = true;
                           break label209;
                        }
                     }

                     matched = false;
                  }
               }

               if (!matched) {
                  matched = ((0) != 0);
                  break label176;
               }
            }

            matched = ((1) != 0);
         }

         boolean matched2 = (boolean)matched;
         List list3;
         if (!matched2) {
            list3 = CollectionsKt.emptyList();
         } else {
            Iterable intRange = (Iterable)(new IntRange(this.count, this.secondaryCount));
            WalkPathExecutor this0 = this.this$0;
            Collection list4 = new ArrayList();

            for (Object item3 : intRange) {
               int idx = ((Number)item3).intValue();
               if (WalkPathExecutor.accessLookupMap(pathWalker).get(WalkPathExecutor.resolveWalkPathExecutor(this0, (KeyNode)this.clientClass.getKeynodes().get(idx))) == null) {
                  list4.add(item3);
               }
            }

            list3 = (List)list4;
         }

         List list5 = list3;
         if (list2.isEmpty() && list5.isEmpty()) {
            return null;
         } else {
            Iterable iterable = list2;
            WalkPathExecutor this02 = this.this$0;
            int index = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
            Map map = new LinkedHashMap(index);

            for (Object item4 : iterable) {
               RouteJump routeJump3 = (RouteJump)item4;
               Pair pair2 = TuplesKt.to(WalkPathExecutor.resolveWalkPathExecutorExtra(this02, routeJump3.getJump()), 0);
               map.put(pair2.getFirst(), pair2.getSecond());
            }

            Iterable iterable2 = list5;
            WalkPathExecutor this03 = this.this$0;
            index = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16);
            map = new LinkedHashMap(index);

            for (Object item5 : iterable2) {
               int index2 = ((Number)item5).intValue();
               Pair pair3 = TuplesKt.to(WalkPathExecutor.resolveWalkPathExecutor(this03, (KeyNode)this.clientClass.getKeynodes().get(index2)), 0);
               map.put(pair3.getFirst(), pair3.getSecond());
            }

            Map map2 = MapsKt.plus(map, map);
            String[] strs = new String[2];
            byte sizeDp = 0;
            boolean matched3 = !list2.isEmpty();
            String[] strs2 = strs;
            byte sizeDp2 = sizeDp;
            List list6 = matched3 ? list2 : null;
            String text;
            if ((matched3 ? list2 : null) != null) {
               List list7 = list6;
               String text2 = "the jumps onto keynodes "
                  + KotlinStdlib.joinToString(list7, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) routeJump -> WalkPathFirstLine.resolveCharSequence((RouteJump) routeJump)), 31)
                  + " to rule";
               strs2 = strs;
               sizeDp2 = sizeDp;
               text = text2;
            } else {
               text = null;
            }

            strs2[sizeDp2] = text;
            sizeDp = 1;
            matched3 = !list5.isEmpty();
            String[] strs3 = strs;
            sizeDp2 = sizeDp;
            list6 = matched3 ? list5 : null;
            String text3;
            if ((matched3 ? list5 : null) != null) {
               List list8 = list6;
               String text4 = "the walk to keynodes "
                  + KotlinStdlib.joinToString(list8, null, null, null, 0, null, null, 63)
                  + " off the look target";
               strs3 = strs;
               sizeDp2 = sizeDp;
               text3 = text4;
            } else {
               text3 = null;
            }

            strs3[sizeDp2] = text3;
            List list9 = CollectionsKt.listOfNotNull(strs);
            Integer[] intVals = new Integer[2];
            Iterable iterable3 = list2;
            byte sizeDp3 = 0;
            Iterator it = iterable3.iterator();
            Comparable comparable;
            if (!it.hasNext()) {
               comparable = null;
            } else {
               RouteJump routeJump4 = (RouteJump)it.next();
               Comparable comparable2 = routeJump4.getLaunch() - 1;

               while (it.hasNext()) {
                  RouteJump routeJump5 = (RouteJump)it.next();
                  Comparable comparable3 = routeJump5.getLaunch() - 1;
                  if (comparable2.compareTo(comparable3) > 0) {
                     comparable2 = comparable3;
                  }
               }

               comparable = comparable2;
            }

            Object comparable4 = comparable;
            intVals[sizeDp3] = ((java.lang.Integer)(comparable4));
            intVals[1] = (Integer)CollectionsKt.firstOrNull(list5);
            matched = ((((Number)CollectionsKt.minOrThrow(CollectionsKt.listOfNotNull(intVals))).intValue()) != 0);
            String text5 = KotlinStringUtils.joinToString(list9, " and ")
               + " (no plan gets to the milestone)";
            int index3 = ((matched) ? 1 : 0);
            WalkPathModels.NamedEntry namedEntry = new WalkPathModels.NamedEntry(index3, map2, text5);
            return !this.seenSet.contains(MapsKt.plus(WalkPathExecutor.accessLookupMap(pathWalker), namedEntry.getLookupMap())) ? namedEntry : null;
         }
      }

      private Pair resolvePair() {
         Iterable entries2 = this.entries;
         int idx = 0;

         for (WalkPathModels.FailedAfter failedAfter : ((Iterable<WalkPathModels.FailedAfter>)(CollectionsKt.sortedWith(entries2, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            WalkPathModels.FailedAfter cmpFailedAfter = (WalkPathModels.FailedAfter)_cmpA3;
            Comparable cmpDistance2 = cmpFailedAfter.getDistance();
            cmpFailedAfter = (WalkPathModels.FailedAfter)_cmpB3;
            Comparable cmpComparable = cmpDistance2;
            return ComparisonsKt.compareValues(cmpComparable, cmpFailedAfter.getDistance());
         }))))) {
            for (idx = Math.max(failedAfter.getPrimaryCount(), this.alternateCount); idx < failedAfter.getItems().size(); idx++) {
               WalkPathModels.StateData stateData = (WalkPathModels.StateData)failedAfter.getItems().get(idx);
               WalkPathModels.NamedEntry nestedState2 = stateData.getNestedState();
               if (nestedState2 != null && !this.seenSet.contains(MapsKt.plus(WalkPathExecutor.accessLookupMap(stateData.getWalkConfig().getPathWalker()), nestedState2.getLookupMap()))) {
                  failedAfter.setPrimaryCount(idx + 1);
                  return TuplesKt.to(failedAfter, idx);
               }
            }

            failedAfter.setPrimaryCount(idx);
         }

         return null;
      }

      private WalkPathModels.FallbackStateData resolveTarget(WalkPathModels.FailedAfter failedAfter, int idx, Map map, WalkPathModels.NamedEntry namedEntry) {
         if (idx < this.alternateCount) {
            return null;
         } else {
            Map map2 = MapsKt.plus(map, namedEntry.getLookupMap());
            this.seenSet.add(map2);
            if (this.walkConfig.getWalkProgress().getPathIndex() >= namedEntry.getCount()) {
               WalkPathModels.FallbackStateData fallbackStateData = this.resolveLookupMap(map2, namedEntry);
               if (fallbackStateData != null) {
                  return fallbackStateData;
               }
            }

            List items2 = failedAfter.getItems();
            int index = 0;
            int index2 = 0;
            Iterator it = items2.iterator();

            int index3 = -1;
            while (it.hasNext()) {
               Object obj = it.next();
               WalkPathModels.StateData stateData = (WalkPathModels.StateData)obj;
               if (stateData.getWalkConfig().getWalkProgress().getPathIndex() >= namedEntry.getCount()) {
                  index3 = index2;
                  break;
               }

               index2++;
            }

            index = index3;
            int index4 = index < 0 ? idx : Math.min(index, idx);
            int index5 = RangesKt.coerceAtMost(Math.max(index4, this.alternateCount), failedAfter.getItems().size());
            WalkSessionContext walkSessionContext = index5 == 0 ? this.walkConfig : ((WalkPathModels.StateData)failedAfter.getItems().get(index5 - 1)).getWalkConfig();
            WalkSessionContext walkSessionContext2 = WalkPathExecutor.resolveWalkConfig(this.this$0, walkSessionContext);
            WalkPathExecutor.assignLookupMap(walkSessionContext2.getPathWalker(), map2);
            WalkPathModels.FailedAfter failedAfter2 = this.resolveItems(failedAfter.getItems().subList(0, index5), walkSessionContext2, true);
            boolean flag = false;
            if (failedAfter2 != null) {
               failedAfter2.setCount(index5);
               failedAfter2.setPrimaryCount(index5);
               this.entries.add(failedAfter2);
               if (this.stateValue == null) {
                  String str = "Required value was null.";
                  throw new IllegalStateException(str.toString());
               }

               if (failedAfter2.isFailedAfter(this.stateValue)) {
                  this.stateValue = failedAfter2;
                  flag = true;
               }
            }

            this.processTarget();
            int index6 = this.fallbackCount++;
            this.extendedCount = flag ? 0 : this.extendedCount + 1;
            PrimaryNamedEntry nestedState2 = this.nestedState;
            String text2 = namedEntry.getText();
            int pathIndex = walkSessionContext.getWalkProgress().getPathIndex();
            Object item = failedAfter2;
            if (failedAfter2 == null) {
               item = "cut";
            }

            String text = flag ? " -> took it" : "";
            Object item2 = item;
            int secondaryCount2 = this.secondaryCount;
            int primaryCount2 = this.primaryCount;
            int index7 = pathIndex;
            String text3 = text2;
            nestedState2.applyText(
               "PLAN_VIEW " + text3 + ", from node " + index7 + " (stretch to " + primaryCount2 + ", milestone " + secondaryCount2 + "): " + failedAfter + " | " + item2 + text
            );
            return null;
         }
      }

      private WalkPathModels.FallbackStateData resolveLookupMap(Map map, WalkPathModels.NamedEntry namedEntry) {
         if (this.stateValue == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         } else {
            WalkPathModels.FailedAfter stateValue2 = this.stateValue;
            List items2 = this.nestedState.getItems();
            if (items2.size() <= this.alternateCount) {
               return null;
            } else {
               List list = items2.subList(0, items2.size() - this.alternateCount);
               int idx = 0;
               Iterator it = list.iterator();

               int index = -1;
               while (it.hasNext()) {
                  Object obj = it.next();
                  WalkPathModels.StateData stateData = (WalkPathModels.StateData)obj;
                  if (stateData.getWalkConfig().getWalkProgress().getPathIndex() >= namedEntry.getCount()) {
                     index = idx;
                     break;
                  }

                  idx++;
               }

               int index2 = index;
               if (index2 < 10) {
                  return null;
               } else {
                  WalkSessionContext walkSessionContext = WalkPathExecutor.resolveWalkConfig(this.this$0, ((WalkPathModels.StateData)list.get(index2 - 1)).getWalkConfig());
                  WalkPathExecutor.assignLookupMap(walkSessionContext.getPathWalker(), map);
                  if (!this.nestedState.isStateData((WalkPathModels.StateData)list.get(index2))) {
                     return null;
                  } else {
                     PrimaryNamedEntry nestedState2 = this.nestedState;
                     String text2 = namedEntry.getText();
                     int pathIndex = walkSessionContext.getWalkProgress().getPathIndex();
                     int index3 = list.size() - index2;
                     int secondaryCount2 = this.secondaryCount;
                     int primaryCount2 = this.primaryCount;
                     int index4 = index3;
                     int index5 = pathIndex;
                     String text = text2;
                     nestedState2.applyText(
                        "PLAN_VIEW "
                           + text
                           + ": planned again from node "
                           + index5
                           + ", "
                           + index4
                           + " ticks before the stretch (to "
                           + primaryCount2
                           + ", milestone "
                           + secondaryCount2
                           + "), against "
                           + stateValue2
                     );
                     return new WalkPathModels.FallbackStateData(
                        walkSessionContext, CollectionsKt.emptyList(), false, CollectionsKt.plus(list.subList(index2, list.size()), stateValue2.getItems()), this.primaryCount
                     );
                  }
               }
            }
         }
      }

      private void processTarget() {
         List entries2 = this.entries;
         if (entries2.size() > 1) {
            CollectionsKt.sortWith(entries2, ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
            WalkPathModels.FailedAfter cmpFailedAfter = (WalkPathModels.FailedAfter)_cmpA4;
            Comparable cmpDistance2 = cmpFailedAfter.getDistance();
            cmpFailedAfter = (WalkPathModels.FailedAfter)_cmpB4;
            Comparable cmpComparable = cmpDistance2;
            return ComparisonsKt.compareValues(cmpComparable, cmpFailedAfter.getDistance());
         }));
         }

         while (this.entries.size() > 3) {
            this.entries.remove(CollectionsKt.getLastIndex(this.entries));
         }

         if (this.stateValue == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         } else {
            WalkPathModels.FailedAfter stateValue2 = this.stateValue;
            Iterable entries3 = this.entries;
            boolean flag;
            if (entries3 instanceof Collection && ((Collection)entries3).isEmpty()) {
               flag = true;
            } else {
               label61: {
                  for (Object item : entries3) {
                     WalkPathModels.FailedAfter failedAfter = (WalkPathModels.FailedAfter)item;
                     if (failedAfter == stateValue2) {
                        flag = false;
                        break label61;
                     }
                  }

                  flag = true;
               }
            }

            if (flag) {
               this.entries.add(0, stateValue2);
            }
         }
      }

      private WalkPathModels.FailedAfter resolveItems(List list, WalkSessionContext walkSessionContext, boolean flag) {
      Object obj = null;
      Map map = null;
         ArrayList list2 = new ArrayList(list);
         if (walkSessionContext == null && !list.isEmpty()) {
            WalkSessionContext walkConfig2 = ((WalkPathModels.StateData)CollectionsKt.last(list)).getWalkConfig();
            if (walkConfig2.getPathWalker().isSecondaryEnabled() || this.isWalkConfig(walkConfig2, this.secondaryCount)) {
               return this.resolveItems(list2, true);
            }
         }

         WalkSessionContext walkSessionContext2 = walkSessionContext;
         if (walkSessionContext == null) {
            WalkSessionContext walkSessionContext3;
            label125: {
               obj = this.this$0;
               WalkPathModels.StateData stateData = (WalkPathModels.StateData)CollectionsKt.lastOrNull(list);
               if (stateData != null) {
                  walkSessionContext3 = stateData.getWalkConfig();
                  if (walkSessionContext3 != null) {
                     break label125;
                  }
               }

               walkSessionContext3 = this.walkConfig;
            }

            walkSessionContext2 = WalkPathExecutor.resolveWalkConfig(((WalkPathExecutor)(obj)), walkSessionContext3);
         }

         WalkPathModels.FailedAfter failedAfter;
         WalkSessionContext walkSessionContext4;
         label120: {
            walkSessionContext4 = walkSessionContext2;
            failedAfter = this.stateValue;
            WalkPathExecutor.assignFilteredEnabled(walkSessionContext4.getPathWalker(), flag);
            if (failedAfter != null) {
               WalkPathModels.FailedAfter failedAfter2 = failedAfter.getIndex() != null ? failedAfter : null;
               if (failedAfter2 != null) {
                  WalkPathModels.FailedAfter failedAfter3 = failedAfter2;
                  map = this.resolveLookupMap(failedAfter3);
                  break label120;
               }
            }

            map = null;
         }

         Map map2 = map;
         int pathIndex = walkSessionContext4.getWalkProgress().getPathIndex();

         while (list2.size() < 400) {
            if (this.nestedState.isPrimaryEnabled()) {
               throw new WalkPathModels.Holder();
            }

            if (!WalkPathExecutor.isWalkPathExecutor(walkSessionContext4.getPathWalker())) {
               return this.resolveItems(list2, false);
            }

            if (failedAfter == null) {
               this.secondaryItems = list2;
            }

            this.processTargetPrimary();
            if (failedAfter != null && !this.hasItems(list2)) {
               return null;
            }

            WalkPathExecutor.assignInternalDistance(walkSessionContext4.getPathWalker(), WalkPathExecutor.resolveDistance(this.this$0, this.nestedState.getCount()));
            this.nestedState.setNone(walkSessionContext4.getPathWalker());
            long nowNanos = System.nanoTime();
            WalkPathModels.StateData stateData2 = WalkPathExecutor.resolveWalkPathExecutorAlt(this.this$0, walkSessionContext4);
            PrimaryNamedEntry nestedState2 = this.nestedState;
            nestedState2.setAlternateTimestamp(nestedState2.getAlternateTimestamp() + (System.nanoTime() - nowNanos));
            this.nestedState.setNone(null);
            list2.add(stateData2);
            WalkSessionContext walkConfig3 = stateData2.getWalkConfig();
            if (walkConfig3.getPathWalker().isSecondaryEnabled() || this.isWalkConfig(walkConfig3, this.secondaryCount)) {
               return this.resolveItems(list2, true);
            }

            if (failedAfter != null) {
               if ((double)(list2.size() + 1) > failedAfter.getDistance()) {
                  return null;
               }

               int pathIndex2 = walkConfig3.getWalkProgress().getPathIndex();

               for (int i = pathIndex; i < pathIndex2; i++) {
                  if (map2 != null) {
                     Integer intVal = (Integer)map2.get(i);
                     if (intVal != null) {
                        int idx = intVal;
                        if (list2.size() > idx + 3) {
                           return null;
                        }
                     }
                  }
               }

               pathIndex = Math.max(pathIndex, pathIndex2);
            }
         }

         return this.resolveItems(list2, WalkPathExecutor.isWalkPathExecutor(walkSessionContext4.getPathWalker()));
      }

      public static WalkPathModels.FailedAfter invokeWithDefaults(WalkPathFirstLine firstLine, List list, WalkSessionContext walkSessionContext, boolean flag, int idx, Object obj) {
         if ((idx & 4) != 0) {
            flag = walkSessionContext == null;
         }

         return firstLine.resolveItems(list, walkSessionContext, flag);
      }

      private boolean hasItems(List list) {
         if (this.stateValue != null) {
            List items2 = this.stateValue.getItems();
            if (items2 != null) {
               List list2 = items2;
               if (list.size() < this.alternateCount) {
                  return false;
               }

               int idx = 0;

               for (int i = this.alternateCount; idx < i; idx++) {
                  if (list.get(idx) != list2.get(idx)) {
                     return false;
                  }
               }

               return true;
            }
         }

         return true;
      }

      private void processTargetPrimary() {
         int count2 = this.nestedState.getCount();
         int idx = this.nestedState.isState() ? (this.enabled && System.nanoTime() < this.nestedState.getPrimaryTimestamp() ? 0 : 20) : (count2 < 10 ? 20 - count2 : 0);
         if (idx > 0) {
            List list;
            label33: {
               if (this.stateValue != null) {
                  list = this.stateValue.getItems();
                  if (list != null) {
                     break label33;
                  }
               }

               list = this.secondaryItems;
            }

            List list2 = list;
            this.processItems(list2, Math.min(this.alternateCount + idx, this.resolveCountExtra(list2)));
         }
      }

      private void processItems(List list, int idx) {
         if (idx > this.alternateCount) {
            for (int i = this.alternateCount; i < idx; i++) {
               this.nestedState.applyStateData((WalkPathModels.StateData)list.get(i));
            }

            this.alternateCount = idx;
            if (this.stateValue != null) {
               CollectionsKt.removeAll(this.entries, ((kotlin.jvm.functions.Function1) failedAfter -> WalkPathFirstLine.isFirstLine(this, (WalkPathModels.FailedAfter) failedAfter)));

               for (WalkPathModels.FailedAfter failedAfter2 : ((Iterable<WalkPathModels.FailedAfter>)(this.entries))) {
                  failedAfter2.setCount(Math.max(failedAfter2.getCount(), this.alternateCount));
               }
            }
         }
      }

      private Pair resolvePairPrimary() {
         Iterable entries2 = this.entries;
         int idx = 0;

         for (WalkPathModels.FailedAfter failedAfter : ((Iterable<WalkPathModels.FailedAfter>)(CollectionsKt.sortedWith(entries2, ((java.util.Comparator) (_cmpA5, _cmpB5) -> {
            WalkPathModels.FailedAfter cmpFailedAfter = (WalkPathModels.FailedAfter)_cmpA5;
            Comparable cmpDistance2 = cmpFailedAfter.getDistance();
            cmpFailedAfter = (WalkPathModels.FailedAfter)_cmpB5;
            Comparable cmpComparable = cmpDistance2;
            return ComparisonsKt.compareValues(cmpComparable, cmpFailedAfter.getDistance());
         }))))) {
            for (idx = Math.max(failedAfter.getCount(), this.alternateCount); idx < failedAfter.getItems().size(); idx++) {
               WalkPathModels.StateData stateData = (WalkPathModels.StateData)failedAfter.getItems().get(idx);
               if (!stateData.getPrimaryItems().isEmpty() && stateData.getStateValue() != null) {
                  failedAfter.setCount(idx + 1);
                  return TuplesKt.to(failedAfter, idx);
               }
            }

            failedAfter.setCount(idx);
         }

         return null;
      }

      private void processTarget(WalkPathModels.FailedAfter failedAfter, int idx) {
         WalkPathModels.StateData stateData = (WalkPathModels.StateData)failedAfter.getItems().get(idx);
         WalkPathCandidate stateValue2 = stateData.getStateValue();
         if (stateValue2 == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         } else {
            WalkPathCandidate candidate2 = stateValue2;
            WalkSessionContext walkSessionContext = idx == 0 ? this.walkConfig : ((WalkPathModels.StateData)failedAfter.getItems().get(idx - 1)).getWalkConfig();
            int index = 3 + RangesKt.coerceIn(3 * (this.nestedState.getCount() - 8) / 22, 0, 3);
            Function1 callback = candidate -> WalkPathFirstLine.resolveItems((WalkPathCandidate) candidate);
            List[] lists = new List[]{(List)callback.invoke(candidate2)};
            ArrayList list = CollectionsKt.arrayListOf(lists);
            ArrayList list2 = new ArrayList();

            for (WalkPathCandidate candidate3 : ((Iterable<WalkPathCandidate>)(stateData.getPrimaryItems()))) {
               if (list2.size() >= index) {
                  break;
               }

               if (!Objects.equals(candidate3.getPolicy(), candidate2.getPolicy())) {
                  List list3 = (List)callback.invoke(candidate3);
                  if (!list.contains(list3)) {
                     list.add(list3);
                     list2.add(candidate3);
                  }
               }
            }

            boolean flag = false;
            ArrayList list4 = new ArrayList();
            List list5 = failedAfter.getItems().subList(0, idx);

            for (WalkPathCandidate candidate4 : ((Iterable<WalkPathCandidate>)(list2))) {
               if (idx < this.alternateCount) {
                  break;
               }

               WalkSessionContext walkSessionContext2 = WalkPathExecutor.resolveWalkConfig(this.this$0, walkSessionContext);
               WalkPathExecutor.processWalkPathExecutor(walkSessionContext2.getPathWalker(), candidate4);
               WalkPathModels.FailedAfter failedAfter2 = invokeWithDefaults(this, list5, walkSessionContext2, false, 4, null);
               Collection collection = list4;
               String text = candidate4.getPolicy().formatText();
               Object obj = failedAfter2;
               if (failedAfter2 == null) {
                  obj = "cut";
               }

               collection.add(text + ": " + obj);
               if (failedAfter2 != null) {
                  failedAfter2.setCount(idx + 1);
                  this.entries.add(failedAfter2);
                  if (this.stateValue == null) {
                     String text2 = "Required value was null.";
                     throw new IllegalStateException(text2.toString());
                  }

                  if (failedAfter2.isFailedAfter(this.stateValue)) {
                     this.stateValue = failedAfter2;
                     flag = true;
                  }
               }
            }

            this.processTarget();
            int index2 = this.fallbackCount++;
            this.extendedCount = flag ? 0 : this.extendedCount + 1;
            PrimaryNamedEntry nestedState2 = this.nestedState;
            int pathIndex = walkSessionContext.getWalkProgress().getPathIndex();
            int primaryCount2 = this.primaryCount;
            int secondaryCount2 = this.secondaryCount;
            String text3 = candidate2.getPolicy().formatText();
            String formatted = KotlinStringUtils.joinToString(list4, " | ");
            String text4 = flag ? " -> took it" : "";
            String text5 = formatted;
            String text6 = text3;
            int index3 = secondaryCount2;
            int index4 = primaryCount2;
            int index5 = pathIndex;
            nestedState2.applyText(
               "PLAN_FORK at node " + index5 + " (stretch to " + index4 + ", milestone " + index3 + "): " + text6 + ": " + failedAfter + " | " + text5 + text4
            );
         }
      }

      public static final CharSequence resolveCharSequence(RouteJump routeJump) {
         return String.valueOf(routeJump.getLanding());
      }

      public static final boolean isFirstLine(WalkPathFirstLine firstLine, WalkPathModels.FailedAfter failedAfter) {
         return !firstLine.hasItems(failedAfter.getItems());
      }

      public static final List resolveItems(WalkPathCandidate candidate) {
         Iterable iterable = CollectionsKt.take(candidate.getSteps(), 4);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            WalkPathPlanStep planStep = (WalkPathPlanStep)item;
            list.add(planStep.getControls());
         }

         return (List)list;
      }




   }
