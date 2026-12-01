package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

/** Extracted evaluation stage for {@link WalkPathExecutor}. */
final class WalkPathCandidateEvaluator {
    private WalkPathCandidateEvaluator() {}

    static void evaluateAndCommit(WalkPathExecutor self, boolean enabled, boolean nextEnabled, java.lang.Integer count, java.util.LinkedHashSet set, zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator simPlayerState, zip.nebula.client.util.pathfinding.walk.WalkPathParkour parkour2, zip.nebula.client.util.pathfinding.walk.AlternatePositionEntry alternatePositionEntry, zip.nebula.client.util.pathfinding.walk.WalkPathCandidate candidate2, boolean altEnabled, zip.nebula.client.feature.routes.waypoint.RouteJump routeJump4, boolean prevEnabled, java.lang.Integer nextCount, java.lang.Integer altCount, zip.nebula.client.util.pathfinding.walk.AlternatePositionEntry alternatePositionEntry3, java.lang.Double metric, int nextIndex, int altIndex, net.minecraft.world.phys.Vec3 vec9, java.lang.Integer prevCount, java.lang.Integer targetCount, zip.nebula.client.feature.routes.waypoint.RouteJump routeJump, boolean targetEnabled, boolean currentEnabled, net.minecraft.world.phys.Vec3 vec, long longVal, long longVal3, int count3, java.lang.Integer currentCount, boolean fallbackEnabled, boolean extraEnabled) {
if (enabled && !nextEnabled && count != null) {
               int[] idxs10 = WalkPathExecutor.COUNT_ARRAY;
               int index = 0;

               for (int i10 = idxs10.length; index < i10; index++) {
                  int index2 = idxs10[index];
                  int index3 = count - index2;
                  if (index3 > 0) {
                     set.add(
                        new WalkPathParkour(
                           null,
                           0.0F,
                           0,
                           0,
                           null,
                           false,
                           false,
                           false,
                           index3,
                           null,
                           false,
                           0,
                           false,
                           false,
                           false,
                           false,
                           false,
                           false,
                           0,
                           false,
                           0,
                           0,
                           0.0F,
                           0,
                           false,
                           0.0F,
                           67108607,
                           null
                        )
                     );
                     set.add(
                        new WalkPathParkour(index3, WalkPathModels.PrimaryMode.WALK)
                     );
                  }
               }
            }

            ObjectRef objectRef = new ObjectRef();
            ObjectRef objectRef2 = new ObjectRef();
            ObjectRef objectRef3 = new ObjectRef();
            ObjectRef objectRef4 = new ObjectRef();
            ObjectRef objectRef5 = new ObjectRef();
            boolean matched = !simPlayerState.isEnabled() && !simPlayerState.isStatePrimary() && !simPlayerState.isStateAlternate();
            BooleanRef booleanRef = new BooleanRef();
            booleanRef.element = parkour2 == null
               || Objects.equals(
                     parkour2,
                     new WalkPathParkour(
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67108863,
                        null
                     )
                  )
                  && alternatePositionEntry != null
                  && candidate2 == null
                  && !alternatePositionEntry.isCachedEnabled();
            WalkPathParkour parkour4;
            if (parkour2 != null) {
               parkour4 = !Objects.equals(
                        parkour2,
                        new WalkPathParkour(
                           null,
                           0.0F,
                           0,
                           0,
                           null,
                           false,
                           false,
                           false,
                           0,
                           null,
                           false,
                           0,
                           false,
                           false,
                           false,
                           false,
                           false,
                           false,
                           0,
                           false,
                           0,
                           0,
                           0.0F,
                           0,
                           false,
                           0.0F,
                           67108863,
                           null
                        )
                     )
                     || alternatePositionEntry == null
                  ? parkour2
                  : null;
            } else {
               parkour4 = null;
            }

            WalkPathParkour parkour5 = parkour4;
            HashMap map = new HashMap();
            boolean matched2 = altEnabled || routeJump4 != null || prevEnabled && (nextCount != null || altCount != null && altCount <= 4);
            if (matched2 && !simPlayerState.isStatePrimary()) {
               Iterable iterable = set;

               for (WalkPathParkour parkour6 : ((Iterable<WalkPathParkour>)(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         WalkPathParkour cmpParkour = (WalkPathParkour)_cmpA1;
         Comparable cmpComparable = cmpParkour.getSecondaryCount() >= 0 || cmpParkour.getStateValue() != WalkPathModels.PrimaryMode.RUN;
         cmpParkour = (WalkPathParkour)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpParkour.getSecondaryCount() >= 0 || cmpParkour.getStateValue() != WalkPathModels.PrimaryMode.RUN);
      }))))) {
                  if (parkour6.getPrimaryCount() >= 0 || parkour6.isDirectEnabled() || parkour6.getFallbackCount() >= 0) {
                     if (self.isStateSecondary()) {
                        break;
                     }

                     map.put(parkour6, WalkPathExecutor.resolveTarget(alternatePositionEntry3, enabled, metric, self, nextIndex, altIndex, objectRef5, parkour2, booleanRef, parkour6));
                  }
               }
            }

            if (parkour5 != null && !self.isStateSecondary()) {
               WalkPathCandidate candidate3 = WalkPathExecutor.resolveTarget(alternatePositionEntry3, enabled, metric, self, nextIndex, altIndex, objectRef5, parkour2, booleanRef, parkour5);
               if (candidate3 != null) {
                  WalkPathExecutor.processObjectRef(objectRef4, alternatePositionEntry3, objectRef3, objectRef2, objectRef, nextIndex, self, altIndex, matched, vec9, prevCount, candidate3);
               } else {
               }
            }

            if (candidate2 != null) {
               WalkPathExecutor.processObjectRef(objectRef4, alternatePositionEntry3, objectRef3, objectRef2, objectRef, nextIndex, self, altIndex, matched, vec9, prevCount, candidate2);
            } else {
            }

            label2338: {
               if (alternatePositionEntry != null) {
                  Integer internalIndex = alternatePositionEntry.getInternalIndex();
                  if (internalIndex != null) {
                     int index4 = internalIndex.intValue();
                     targetCount = index4 <= 4 && !self.directEnabled && !prevEnabled ? internalIndex : null;
                     break label2338;
                  }
               }

               targetCount = null;
            }

            Integer fallbackCount = targetCount;
            Integer extraCount;
            if (fallbackCount != null) {
               int index5 = fallbackCount.intValue();
               extraCount = self.secondaryClientClass.findNextWaterExitIndex(nextIndex);
            } else {
               extraCount = null;
            }

            Integer outerCount = extraCount;
            WalkPathCandidate candidate4 = null;
            Double value = null;
            if (fallbackCount != null && outerCount != null) {
               Object intVals = new Integer[]{fallbackCount, fallbackCount - 1, self.secondaryNestedState.getPrimaryCount()};
               Iterator it6 = SetsKt.linkedSetOf(((Integer[]) intVals)).iterator();
               Iterator it7 = it6;

               while (it7.hasNext()) {
                  intVals = it7.next();
                  int index6 = ((java.lang.Number)(intVals)).intValue();
                  if (index6 >= 0 && !self.isStateSecondary()) {
                     AlternatePositionEntry alternatePositionEntry5 = new AlternatePositionEntry(
                        self,
                        new WalkPathParkour(index6),
                        nextIndex,
                        altIndex,
                        0,
                        8,
                        null
                     );
                     WalkPathCandidate candidate5 = WalkPathExecutor.invokeWithDefaults(self, alternatePositionEntry5, null, 2, null);
                     if (candidate5 != null && !candidate5.isBlocked() && candidate5.getEndIndex() > outerCount && !alternatePositionEntry5.getPosition().isStatePrimary()) {
                        if (candidate4 == null || candidate5.getScore() > candidate4.getScore()) {
                           candidate4 = candidate5;
                        }
                     }
                  }
               }

               if (candidate4 == null) {
               } else {
                  AlternatePositionEntry alternatePositionEntry6 = new AlternatePositionEntry(
                     self,
                     new WalkPathParkour(
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67108863,
                        null
                     ),
                     nextIndex,
                     candidate4.getSteps().size(),
                     0,
                     8,
                     null
                  );
                  if (self.isStateSecondary()) {
                     candidate4 = null;
                  } else {
                     WalkPathExecutor.invokeWithDefaults(self, alternatePositionEntry6, null, 2, null);
                     value = alternatePositionEntry6.getValue();
                     double value2 = self.secondaryNestedState.getPrimaryCount() >= 0 ? 0.0 : 1.0;
                     if (value == null || candidate4.getProgress() <= value + value2) {
                        candidate4 = null;
                     }
                  }
               }
            }

            Iterable iterable2 = set;
            int index7 = 0;
            Collection list2 = new ArrayList();
            int index8 = 0;

            for (Object item : iterable2) {
               WalkPathParkour parkour7 = (WalkPathParkour)item;
               if ((
                     alternatePositionEntry == null
                        || !Objects.equals(
                           parkour7,
                           new WalkPathParkour(
                              null,
                              0.0F,
                              0,
                              0,
                              null,
                              false,
                              false,
                              false,
                              0,
                              null,
                              false,
                              0,
                              false,
                              false,
                              false,
                              false,
                              false,
                              false,
                              0,
                              false,
                              0,
                              0,
                              0.0F,
                              0,
                              false,
                              0.0F,
                              67108863,
                              null
                           )
                        )
                  )
                  && !Objects.equals(parkour7, parkour5)
                  && (parkour7.getPrimaryCount() < 0 || prevEnabled)) { list2.add(item); }
            }

            for (WalkPathParkour parkour8 : ((Iterable<WalkPathParkour>)((List)list2))) {
               if (map.containsKey(parkour8)) {
                  WalkPathCandidate candidate6 = (WalkPathCandidate)map.get(parkour8);
                  if (candidate6 != null) {
                     WalkPathExecutor.processObjectRef(objectRef4, alternatePositionEntry3, objectRef3, objectRef2, objectRef, nextIndex, self, altIndex, matched, vec9, prevCount, candidate6);
                  } else {
                  }
               } else if (!self.isStateSecondary()) {
                  WalkPathCandidate candidate7 = WalkPathExecutor.resolveTarget(alternatePositionEntry3, enabled, metric, self, nextIndex, altIndex, objectRef5, parkour2, booleanRef, parkour8);
                  if (candidate7 != null) {
                     WalkPathExecutor.processObjectRef(objectRef4, alternatePositionEntry3, objectRef3, objectRef2, objectRef, nextIndex, self, altIndex, matched, vec9, prevCount, candidate7);
                  } else {
                  }
               }
            }

            if (nextCount != null && routeJump.getJump().isTight() && objectRef3.element == null) {
               boolean matched3 = routeJump.getJump().getTurnAt() >= 0;
               index7 = 0;

               label2265:
               for (int i11 = Math.min(nextCount, 10); index7 < i11; index7++) {
                  int[] idxs11 = WalkPathExecutor.ALTERNATE_COUNT_ARRAY;
                  index8 = 0;

                  for (int i12 = idxs11.length; index8 < i12; index8++) {
                     int index9 = idxs11[index8];

                     for (int i13 = 0; i13 < 3; i13++) {
                        if (self.isStateSecondary()) {
                           break label2265;
                        }

                        WalkPathCandidate candidate8 = WalkPathExecutor.resolveTarget(
                           alternatePositionEntry3,
                           enabled,
                           metric,
                           self,
                           nextIndex,
                           altIndex,
                           objectRef5,
                           parkour2,
                           booleanRef,
                           new WalkPathParkour(nextCount + i13, true, matched3, index7, index9)
                        );
                        if (candidate8 != null) {
                           WalkPathExecutor.processObjectRef(objectRef4, alternatePositionEntry3, objectRef3, objectRef2, objectRef, nextIndex, self, altIndex, matched, vec9, prevCount, candidate8);
                        } else {
                        }
                     }
                  }
               }
            }

            Object element = objectRef2.element;
            WalkPathCandidate candidate9 = (WalkPathCandidate)element;
            WalkPathCandidate candidate10 = (WalkPathCandidate)(enabled ? element : null);
            WalkPathCandidate element2 = (WalkPathCandidate)objectRef3.element;
            candidate9 = candidate10 == null || element2 != null && WalkPathExecutor.isState(alternatePositionEntry3, nextIndex, self, altIndex, matched, element2, candidate10) ? element2 : candidate10;
            if (candidate9 != null) {
               objectRef.element = candidate9;
            }

            WalkPathCandidate element3 = (WalkPathCandidate)objectRef4.element;
            if (element3 != null) {
               objectRef.element = element3;
            } else {
            }

            if (candidate4 != null) {
               objectRef.element = candidate4;
            } else {
            }

            WalkPathCandidate element4 = (WalkPathCandidate)objectRef.element;
            boolean matched4;
            if (element4 != null) {
               boolean matched5 = element4.isBlocked() && element4.getProgress() <= 0.025
                  || self.secondaryNestedState.isAlternateEnabled()
                     && (element4.getPolicy().resolveCount(0) == WalkPathModels.PrimaryMode.COAST || element4.getPolicy().getStateValue() == WalkPathModels.PrimaryMode.BRAKE);
               matched4 = matched5;
            } else {
               matched4 = true;
            }

            boolean matched6 = matched4;
            boolean matched7 = false;
            if (objectRef.element == null && simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < 4.0E-4 && self.isStateSecondary()) {
               self.alternateTimestamp = Math.max(self.alternateTimestamp, System.nanoTime() + (long)(self.primaryDistance * (double)(altIndex + 2)));
            }

            label2218:
            if (!simPlayerState.isStatePrimary() && !targetEnabled && simPlayerState.isEnabled() && matched6 && !self.isStateSecondary()) {
               matched7 = true;
               WalkPathCandidate candidate11 = WalkPathExecutor.resolveTarget(
                  alternatePositionEntry3,
                  enabled,
                  metric,
                  self,
                  nextIndex,
                  altIndex,
                  objectRef5,
                  parkour2,
                  booleanRef,
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.WALK,
                     0.0F,
                     0,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     true,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67107838,
                     null
                  )
               );
               if (candidate11 != null) {
                  WalkPathCandidate candidate12 = candidate11.getProgress() > 0.025 ? candidate11 : null;
                  if (candidate12 != null) {
                     objectRef.element = candidate12;
                     break label2218;
                  }
               }

            }

            label2206:
            if (!matched7 && self.isPlayerPhysicsSimulatorChecked(simPlayerState, nextIndex) && !self.isStateSecondary()) {
               if (!self.secondaryNestedState.isAlternateEnabled()) {
                  WalkPathCandidate element5 = (WalkPathCandidate)objectRef.element;
                  boolean matched8;
                  if (element5 != null) {
                     matched8 = WalkPathExecutor.isWalkPathExecutorAlt(self, element5);
                  } else {
                     matched8 = false;
                  }

                  if (matched8) {
                     break label2206;
                  }
               }

               matched7 = true;
               WalkPathCandidate candidate13 = WalkPathExecutor.resolveTarget(
                  alternatePositionEntry3,
                  enabled,
                  metric,
                  self,
                  nextIndex,
                  altIndex,
                  objectRef5,
                  parkour2,
                  booleanRef,
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.WALK,
                     0.0F,
                     0,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     true,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67107838,
                     null
                  )
               );
               if (candidate13 != null) {
                  WalkPathCandidate candidate14 = WalkPathExecutor.isWalkPathExecutorAlt(self, candidate13) ? candidate13 : null;
                  if (candidate14 != null) {
                     objectRef.element = candidate14;
                     break label2206;
                  }
               }

            }

            label2191: {
               if (routeJump != null && objectRef3.element == null && objectRef2.element == null) {
                  Iterable entries3 = self.entries;
                  boolean matched9;
                  if (entries3 instanceof Collection && ((Collection)entries3).isEmpty()) {
                     matched9 = false;
                  } else {
                     Iterator it8 = entries3.iterator();

                     matched9 = false;
                     while (it8.hasNext()) {
                        AlternatePositionEntry alternatePositionEntry7 = (AlternatePositionEntry)it8.next();
                        if (alternatePositionEntry7.getNestedState().getPrimaryCount() >= 0 && !alternatePositionEntry7.isCachedEnabled()) {
                           matched9 = true;
                           break;
                        }
                     }
                  }

                  if (matched9) {
                     currentEnabled = true;
                     break label2191;
                  }
               }

               currentEnabled = false;
            }

            boolean matched10 = currentEnabled;
            boolean matched11 = simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < 4.0E-4;
            boolean matched12 = routeJump != null && (simPlayerState.isPrimaryEnabled() || self.computeDistance(simPlayerState, routeJump.getJump()) < 0.05);
            boolean matched13 = false;
            if (routeJump != null && matched10 && (matched11 || matched12)) {
               matched13 = self.resolveCount(nextIndex) != 0 ? WalkPathExecutor.invokeWithDefaults(self, nextIndex, "at rest with no jump across", null, 4, null) : self.isStateSecondary(routeJump);
               if (!matched13) { self.processPlayerPhysicsSimulator(simPlayerState, routeJump, nextIndex); }
            }

            WalkPathCandidate element6 = (WalkPathCandidate)objectRef.element;
            boolean matched14;
            if (element6 != null) {
               boolean matched15 = element6.isBlocked() && element6.getProgress() <= 0.025;
               matched14 = matched15;
            } else {
               matched14 = true;
            }

            boolean matched16 = matched14;
            if (!matched13 && self.secondaryStateValue == null && matched16 && matched11 && simPlayerState.isEnabled() && !simPlayerState.isStatePrimary()) {
               Iterable entries4 = self.entries;
               int index10 = 0;
               boolean matched17;
               if (entries4 instanceof Collection && ((Collection)entries4).isEmpty()) {
                  matched17 = false;
               } else {
                  Iterator it9 = entries4.iterator();

                  matched17 = false;
                  while (it9.hasNext()) {
                     AlternatePositionEntry alternatePositionEntry8 = (AlternatePositionEntry)it9.next();
                     if (alternatePositionEntry8.getNestedState().isState() && !alternatePositionEntry8.isCachedEnabled()) {
                        matched17 = true;
                        break;
                     }
                  }
               }

               if (matched17) {
                  index10 = nextIndex + 1;
                  Iterable entries5 = self.entries;
                  Iterator it10 = entries5.iterator();
                  if (!it10.hasNext()) {
                     throw new NoSuchElementException();
                  }

                  AlternatePositionEntry alternatePositionEntry9 = (AlternatePositionEntry)it10.next();
                  int index11 = 0;
                  int fallbackCount2 = alternatePositionEntry9.getFallbackCount();

                  while (it10.hasNext()) {
                     AlternatePositionEntry alternatePositionEntry10 = (AlternatePositionEntry)it10.next();
                     index11 = alternatePositionEntry10.getFallbackCount();
                     if (fallbackCount2 < index11) {
                        fallbackCount2 = index11;
                     }
                  }

                  int index12 = RangesKt.coerceAtMost(Math.max(index10, fallbackCount2), CollectionsKt.getLastIndex(self.walkConfig.getItems()));
                  self.isCount(nextIndex, index12, "at rest with no way on");
               }
            }

            Object item7 = null;
            if (objectRef.element != null) {
               if (objectRef.element == null) {
                  String text = "Required value was null.";
                  throw new IllegalStateException(text.toString());
               }

               WalkPathCandidate element7 = (WalkPathCandidate)objectRef.element;
               WalkPathParkour policy = element7.getPolicy();
               double score = element7.getScore();
               String text2 = simPlayerState.isStatePrimary()
                  ? ""
                  : " blocked=" + element7.isBlocked() + " end=" + ((WalkPathPlanStep)CollectionsKt.last(element7.getSteps())).getEnd();
               double progress = element7.getProgress();
               double value3 = score;
               self.primaryText = policy + " score=" + value3 + " progress=" + progress + text2;
               if (element7 == candidate4) {
                  self.primaryText = self.primaryText + " bankLeap wetRunEnd=" + outerCount + " wade=" + value;
               }

               if (element7.getPolicy().getPrimaryCount() >= 0) {
                  label2107: {
                     if (alternatePositionEntry3 != null) {
                        PlayerPhysicsSimulator position6 = alternatePositionEntry3.getPosition();
                        if (position6 != null) {
                           vec = position6.getPosition();
                           break label2107;
                        }
                     }

                     vec = null;
                  }

                  Integer innerCount;
                  Vec3 vec12;
                  label2101: {
                     innerCount = alternatePositionEntry3 != null ? alternatePositionEntry3.getFallbackCount() : null;
                     AlternatePositionEntry element8 = (AlternatePositionEntry)objectRef5.element;
                     if (element8 != null) {
                        PlayerPhysicsSimulator position7 = element8.getPosition();
                        if (position7 != null) {
                           vec12 = position7.getPosition();
                           break label2101;
                        }
                     }

                     vec12 = null;
                  }

                  AlternatePositionEntry element9 = (AlternatePositionEntry)objectRef5.element;
                  Integer firstCount = element9 != null ? element9.getFallbackCount() : null;
                  element9 = (AlternatePositionEntry)objectRef5.element;
                  Integer secondCount = element9 != null ? element9.getExtendedCount() : null;
                  element9 = (AlternatePositionEntry)objectRef5.element;
                  Boolean boolVal = element9 != null ? element9.isResolvedEnabled() : null;
                  Integer thirdCount = secondCount;
                  Integer fourthCount = firstCount;
                  Vec3 vec13 = vec12;
                  Integer fifthCount = innerCount;
                  Vec3 vec14 = vec;
                  self.primaryText = self.primaryText
                     + " obstacle="
                     + vec14
                     + " obstacleIndex="
                     + fifthCount
                     + " normal="
                     + vec9
                     + " walkEnd="
                     + vec13
                     + " walkIndex="
                     + fourthCount
                     + " walkTicks="
                     + thirdCount
                     + " walkBlocked="
                     + boolVal;
               }

               item7 = CollectionsKt.first(element7.getSteps());
               self.alternateStateValue = element7;
               if (matched10 && simPlayerState.isEnabled()) {
                  WalkPathModels.PrimaryMode primaryMode = element7.getPolicy().resolveCount(0);
                  if (primaryMode == WalkPathModels.PrimaryMode.COAST || primaryMode == WalkPathModels.PrimaryMode.BRAKE) {
                     WalkPathExecutor.invokeWithDefaults(self, nextIndex, "let go with no jump across", null, 4, null);
                  }
               }

               Iterable entries6 = self.entries;
               Collection list3 = new ArrayList();

               for (Object item2 : entries6) {
                  AlternatePositionEntry alternatePositionEntry11 = (AlternatePositionEntry)item2;
                  WalkPathCandidate secondaryStateValue2 = alternatePositionEntry11.getSecondaryStateValue();
                  if (secondaryStateValue2 != null) {
                     WalkPathCandidate candidate15 = secondaryStateValue2;
                     list3.add(candidate15);
                  }
               }

               entries6 = (List)list3;
               HashSet set2 = new HashSet();
               ArrayList list4 = new ArrayList();

               for (Object item3 : entries6) {
                  WalkPathCandidate candidate16 = (WalkPathCandidate)item3;
                  WalkPathParkour policy2 = candidate16.getPolicy();
                  if (set2.add(policy2)) { list4.add(item3); }
               }

               List list5 = list4;
               if (self.resolvedEnabled && (simPlayerState.isEnabled() || simPlayerState.isStateAlternate()) && !simPlayerState.isStatePrimary() && list5.size() >= 2) {
                  entries6 = list5;
                  boolean matched18;
                  if (entries6 instanceof Collection && ((Collection)entries6).isEmpty()) {
                     matched18 = false;
                  } else {
                     Iterator it11 = entries6.iterator();

                     matched18 = false;
                     while (it11.hasNext()) {
                        WalkPathCandidate candidate17 = (WalkPathCandidate)it11.next();
                        if (candidate17.getPolicy().isState()) {
                           matched18 = true;
                           break;
                        }
                     }
                  }

                  if (matched18) {
                     entries6 = list5;
                     self.secondaryItems = CollectionsKt.sortedWith(entries6, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         WalkPathCandidate cmpCandidate = (WalkPathCandidate)_cmpB2;
         Comparable cmpScore = cmpCandidate.getScore();
         cmpCandidate = (WalkPathCandidate)_cmpA2;
         Comparable cmpComparable3 = cmpScore;
         return ComparisonsKt.compareValues(cmpComparable3, cmpCandidate.getScore());
      }));
                  }
               }

               self.processTarget((WalkPathPlanStep)item7);
               self.alternateNestedState = element7.getFlight();
               self.pendingQueue.clear();
               int index13 = 1;

               for (int i14 = element7.getSteps().size(); index13 < i14; index13++) {
                  self.pendingQueue.addLast(element7.getSteps().get(index13));
               }

               self.detailedCount = self.resolveCountAlt(element7);
               WalkPathParkour state = element7.getPolicy().getState();
               WalkPathParkour parkour9 = state.isFallbackEnabled() && simPlayerState.isEnabled()
                  ? WalkPathParkour.copyWithDefaults(
                     state,
                     null,
                     0.0F,
                     0,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67104767,
                     null
                  )
                  : state;
               self.secondaryNestedState = parkour9;
            } else {
               WalkPathPlanStep planStep2 = (WalkPathPlanStep)self.pendingQueue.removeFirstOrNull();
               WalkPathPlanStep planStep3;
               if (planStep2 == null) {
                  planStep3 = null;
               } else {
                  boolean matched19 = planStep2.getStart().distanceToSqr(simPlayerState.getPosition()) < 1.0E-6
                     && planStep2.getVelocity().distanceToSqr(simPlayerState.getSecondaryPosition()) < 1.0E-6
                     && (!planStep2.getControls().isSprint() || self.internalEnabled)
                     && (!targetEnabled || planStep2.getControls().isSprint());
                  planStep3 = matched19 ? planStep2 : null;
               }

               item7 = planStep3;
               if (item7 == null) {
               } else {
                  PlayerPhysicsSimulator positionPrimary = simPlayerState.getPositionPrimary();
                  ((WalkPathPlanStep)item7).getControls().applyPlayerPhysicsSimulator(positionPrimary);
                  self.processPlayerPhysicsSimulator(positionPrimary);
                  if (!self.isPlayerPhysicsSimulatorAlt(positionPrimary, nextIndex)
                     || positionPrimary.getPosition().distanceToSqr(((WalkPathPlanStep)item7).getEnd()) > 1.0E-8
                     || positionPrimary.getSecondaryPosition().distanceToSqr(((WalkPathPlanStep)item7).getEndVelocity()) > 1.0E-8) {
                     item7 = null;
                  }
               }

               if (item7 == null) {
                  self.pendingQueue.clear();
               } else {
                  self.primaryText = "validated continuation";
               }
            }

            WalkPathPlanStep planStep4 = (WalkPathPlanStep)item7;
            if (planStep4 != null) {
               self.stateValue = planStep4.getControls();
               self.movementDriver = planStep4.getRotation().getMovementDriver();
               self.alternateClientClass = PathLookController.copyWithDefaults(planStep4.getAttention(), null, null, null, null, 15, null);
            } else {
               WalkPathExecutor.invokeWithDefaults(
                  self,
                  self.movementDriver,
                  simPlayerState,
                  nextIndex,
                  null,
                  false,
                  targetEnabled && self.secondaryNestedState.isEnabled() ? self.movementDriver.getNestedState().getPitch() : null,
                  targetEnabled && self.secondaryNestedState.isPrimaryEnabled(),
                  null,
                  null,
                  0,
                  null,
                  1944,
                  null
               );
               WalkPathExecutor.Controls controls;
               if (targetEnabled) {
                  WalkPathParkour parkour10 = self.secondaryNestedState.getStateValue() == WalkPathModels.PrimaryMode.SWIM
                     ? self.secondaryNestedState
                     : new WalkPathParkour(WalkPathModels.PrimaryMode.SWIM);
                  controls = WalkPathExecutor.valueWithDefaults(
                     self,
                     simPlayerState,
                     nextIndex,
                     parkour10.getPrimaryStateValue() == WalkPathModels.Mode.BRAKE
                        ? WalkPathParkour.copyWithDefaults(
                           parkour10,
                           null,
                           0.0F,
                           0,
                           0,
                           WalkPathModels.Mode.COAST,
                           false,
                           false,
                           false,
                           0,
                           null,
                           false,
                           0,
                           false,
                           false,
                           false,
                           false,
                           false,
                           false,
                           0,
                           false,
                           0,
                           0,
                           0.0F,
                           0,
                           false,
                           0.0F,
                           67108847,
                           null
                        )
                        : parkour10,
                     null,
                     null,
                     0.0F,
                     56,
                     null
                  );
               } else {
                  controls = self.resolvePlayerPhysicsSimulatorAlt(simPlayerState, nextIndex, self.secondaryNestedState.isAlternateEnabled() ? !matched7 : !booleanRef.element && !self.fallbackEnabled);
               }

               self.stateValue = controls;
               self.stateValue = self.stateValue.resolvePlayerPhysicsSimulatorPrimary(simPlayerState).resolvePlayerPhysicsSimulator(simPlayerState);
            }

            self.fallbackEnabled = objectRef.element == null && (self.fallbackEnabled || parkour2 != null && booleanRef.element);
            if (objectRef.element == null) {
               self.secondaryNestedState = self.secondaryNestedState.getState();
            }

            boolean matched20 = simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < 4.0E-4;
            boolean matched21 = self.primaryEnabled && !matched20;
            boolean matched22 = simPlayerState.isEnabled() && (!simPlayerState.isStatePrimary() || matched20 && !targetEnabled);
            self.extendedCount = planStep4 == null && !matched21 && matched22 ? self.extendedCount + 1 : 0;
            if (self.extendedCount >= (matched20 ? 3 : 20)) {
               self.secondaryEnabled = true;
               self.extendedCount = 0;
            }

            self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
            self.position = simPlayerState.getActiveEnabledComponent()
               ? self.secondaryClientClass.computeDirectLookahead(simPlayerState.getPosition(), nextIndex, Math.max(2.0, simPlayerState.getSecondaryPosition().length() * 8.0))
               : null;
            self.processPlayerPhysicsSimulator(simPlayerState);
            WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
            if (planStep4 != null
               && (simPlayerState.getPosition().distanceToSqr(planStep4.getEnd()) > 1.0E-8 || simPlayerState.getSecondaryPosition().distanceToSqr(planStep4.getEndVelocity()) > 1.0E-8)) {
               self.pendingQueue.clear();
            }

            self.primaryPosition = simPlayerState.getPosition();
            self.processTimestamp(longVal, longVal3, self.count - count3, self.primaryTimestamp);
            if (!simPlayerState.isStatePrimary() && (planStep4 == null || self.stateValue.isJump() || metric != null)) {
               WalkSessionContext walkConfig3 = self.walkConfig;
               double value4 = self.secondaryClientClass.segmentFloorY(nextIndex);
               int count4 = self.walkConfig.getWalkRouteComponent().getPath().size();
               WalkPathCandidate element10 = (WalkPathCandidate)objectRef2.element;
               double value5;
               if (element10 != null) {
                  double progress2 = element10.getProgress();
                  value5 = progress2;
               } else {
                  value5 = 0.0;
               }

               Vec3 vec15;
               boolean matched23;
               label1934: {
                  matched23 = self.stateValue.isJump();
                  if (alternatePositionEntry3 != null) {
                     PlayerPhysicsSimulator position8 = alternatePositionEntry3.getPosition();
                     if (position8 != null) {
                        vec15 = position8.getPosition();
                        break label1934;
                     }
                  }

                  vec15 = null;
               }

               Vec3 primaryPosition3 = simPlayerState.getPrimaryPosition();
               Vec3 position9 = simPlayerState.getPosition();
               String primaryText2 = self.primaryText;
               boolean primaryEnabled2 = self.primaryEnabled;
               Vec3 vec16 = position9;
               Vec3 vec17 = primaryPosition3;
               Vec3 vec18 = vec15;
               boolean matched24 = matched23;
               double value6 = value5;
               int index14 = count4;
               double value7 = value4;
               walkConfig3.recordText(
                  "PREDICTIVE_GROUND index="
                     + nextIndex
                     + " floor="
                     + value7
                     + " rawPoints="
                     + index14
                     + " walkingProgress="
                     + value6
                     + " blockedProgress="
                     + metric
                     + " hazardTick="
                     + currentCount
                     + " horizon="
                     + altIndex
                     + " preferWalking="
                     + enabled
                     + " jump="
                     + matched24
                     + " hopsPay="
                     + fallbackEnabled
                     + " obstacle="
                     + vec18
                     + " direction="
                     + vec9
                     + " from="
                     + vec17
                     + " expected="
                     + vec16
                     + " budget="
                     + primaryEnabled2
                     + " decision="
                     + primaryText2
               );
            }

            if (prevEnabled
               || routeJump4 != null
               || set.contains(
                  new WalkPathParkour(
                     null,
                     0.0F,
                     0,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     true,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67076095,
                     null
                  )
               )) {
               WalkPathCandidate element11 = (WalkPathCandidate)objectRef.element;
               Iterable entries7 = self.entries;
               Collection list6 = new ArrayList();

               for (Object item4 : entries7) {
                  AlternatePositionEntry alternatePositionEntry12 = (AlternatePositionEntry)item4;
                  if (alternatePositionEntry12.getNestedState().getPrimaryCount() >= 0
                     || alternatePositionEntry12.getNestedState().isFallbackEnabled()
                     || alternatePositionEntry12.getNestedState().isDirectEnabled()
                     || alternatePositionEntry12.getNestedState().getFallbackCount() >= 0) { list6.add(item4); }
               }

               List list7 = CollectionsKt.distinct((List)list6);
               WalkSessionContext walkConfig4 = self.walkConfig;
               boolean primaryEnabled3 = self.primaryEnabled;
               int index15 = self.count - count3;
               int alternateCount2 = self.alternateCount;
               WalkPathExecutor.Controls stateValue2 = self.stateValue;
               String primaryText3 = self.primaryText;
               final WalkPathCandidate describeCandidate = element11;
               final AlternatePositionEntry describeEntry = alternatePositionEntry3;
               final Vec3 describePos = vec9;
               final Integer describeGate = prevCount;
               String formatted = KotlinStringUtils.joinToString(list7, " | ", (Function1) entryObj -> WalkPathExecutor.resolveTextPrimary(describeCandidate, describeEntry, describePos, describeGate, (AlternatePositionEntry) entryObj));
               String text3 = primaryText3;
               WalkPathExecutor.Controls controls2 = stateValue2;
               int index16 = alternateCount2;
               int index17 = index15;
               boolean matched25 = primaryEnabled3;
               walkConfig4.recordText(
                  "PREDICTIVE_JUMPS gate="
                     + prevCount
                     + " contact="
                     + altCount
                     + " frontal="
                     + extraEnabled
                     + " budget="
                     + matched25
                     + " work="
                     + index17
                     + " pinned="
                     + index16
                     + " input="
                     + controls2
                     + " decision="
                     + text3
                     + " | "
                     + formatted
               );
            }
    }
}
