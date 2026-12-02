package zip.nebula.client.util.pathfinding.walk;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.LookPoint;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PathSearchDiagnostics;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

/** Extracted helper routines for {@link WalkPathExecutor}. */
final class WalkPathExecutorHelpers {
    private WalkPathExecutorHelpers() {}

    static boolean hasCountSecondary(WalkPathExecutor self, int idx) {
      RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
      if (routeJump != null) {
         RouteJump routeJump2 = routeJump;
         int index = 0;
         routeJump = routeJump2.getJump().getHops() > 0 ? routeJump2 : null;
         if (routeJump != null) {
            RouteJump routeJump3 = routeJump;
            PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
            if (self.pendingCount == idx && simPlayerState.isEnabled() && !simPlayerState.isStatePrimary() && !(simPlayerState.getSecondaryPosition().horizontalDistanceSqr() >= 4.0E-4)) {
               int[] idxs;
               if (routeJump3.getJump().getTurnAt() >= 0) {
                  int[] idxs2 = new int[]{0};
                  idxs = ArraysKt.plus(idxs2, WalkPathExecutor.EXTENDED_COUNT_ARRAY);
               } else {
                  int[] idxs3 = new int[]{0};
                  idxs = idxs3;
               }

               int[] idxs4 = idxs;
               List list = self.resolveItems(simPlayerState, routeJump3.getJump());
               float[] floatVals = WalkPathExecutor.SECONDARY_FACTOR_ARRAY;
               float[] floatVals2 = floatVals;
               Collection list2 = new ArrayList();
               int index2 = 0;

               for (int i = floatVals.length; index2 < i; index2++) {
                  float amount = floatVals2[index2];
                  float amount2 = amount;
                  Iterable iterable = list;
                  Collection list3 = new ArrayList();

                  for (Object item : iterable) {
                     int index3 = ((Number)item).intValue();
                     int[] idxs5 = idxs4;
                     Collection list4 = new ArrayList(idxs4.length);
                     int index4 = 0;

                     for (int j = idxs4.length; index4 < j; index4++) {
                        int index5 = idxs5[index4];
                        WalkPathParkour parkour = new WalkPathParkour(true, true, index5, true, amount2);
                        list4.add(
                           WalkPathParkour.copyWithDefaults(
                              parkour,
                              null,
                              0.0F,
                              0,
                              index3 + parkour.getCountAlt(),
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
                              67108855,
                              null
                           )
                        );
                     }

                     Iterable iterable2 = (List)list4;
                     CollectionsKt.addAll(list3, iterable2);
                  }

                  Iterable iterable3 = (List)list3;
                  CollectionsKt.addAll(list2, iterable3);
               }

               List list5 = (List)list2;
               index = 0;

               while (self.currentCount < list5.size() && (index == 0 || !self.isStateSecondary())) {
                  int index6 = self.currentCount++;
                  WalkPathParkour parkour2 = (WalkPathParkour)list5.get(index6);
                  index++;
                  WalkPathCandidate candidate = WalkPathExecutor.invokeWithDefaults(self, new AlternatePositionEntry(self, parkour2, idx, parkour2.getPrimaryCount() + 1, 0, 8, null), null, 2, null);
                  if (candidate != null) {
                     WalkPathCandidate candidate2 = candidate;
                     if (!candidate2.isBlocked() && candidate2.getEndIndex() > idx) {
                        WalkSessionContext walkConfig2 = self.walkConfig;
                        String str = parkour2.formatText();
                        Vec3 end = ((WalkPathPlanStep)CollectionsKt.last(candidate2.getSteps())).getEnd();
                        int index7 = self.currentCount - 1;
                        Vec3 vec = end;
                        String text = str;
                        walkConfig2.recordText("PARKOUR_HOP_RUN " + text + " lands at " + vec + ", " + index7 + " forecast before it");
                        self.currentCount = 0;
                        self.resetState(candidate2);
                        return self.isStateExtended();
                     }
                  }
               }

               if (self.currentCount >= list5.size()) {
                  WalkSessionContext walkConfig3 = self.walkConfig;
                  int count2 = list5.size();
                  float factorAlt = simPlayerState.getFactorAlt();
                  Vec3 position2 = simPlayerState.getPosition();
                  int index8 = count2;
                  walkConfig3.recordText("PARKOUR_HOP_RUN none of " + index8 + " run-ups from " + position2 + " (view " + factorAlt + ") makes the jump");
                  self.currentCount = 0;
                  self.pendingCount = -1;
                  return false;
               }

               self.primaryText = "hop run search (" + self.currentCount + " of " + list5.size() + ")";
               WalkPathExecutor.invokeWithDefaults(self, self.movementDriver, simPlayerState, idx, null, false, null, false, null, routeJump3.getJump().getYaw(), 0, null, 1784, null);
               self.stateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
               self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
               self.processPlayerPhysicsSimulator(simPlayerState);
               WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
               self.primaryPosition = simPlayerState.getPosition();
               self.fallbackCount = 0;
               self.directCount = 0;
               self.extendedCount = 0;
               return true;
            }

            return false;
         }
      }

      return false;
   }

    static void processPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, RouteJump routeJump, int idx) {
      double runway = (double)routeJump.getJump().getRunway();
      if (!(runway < 0.25)) {
         double value = Math.toRadians((double)routeJump.getJump().getYaw());
         Vec3 vec = new Vec3(-Math.sin(value), 0.0, Math.cos(value));
         Vec3 vec2 = routeJump.getJump().getTakeoff().subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
         double value2 = vec2.dot(vec);
         double value3 = Math.abs(vec2.x * vec.z - vec2.z * vec.x);
         Vec3 vec3 = routeJump.getJump().getTakeoff().subtract(vec.scale(runway));
         Vec3 vec4 = new Vec3(vec3.x, playerPhysicsSimulator.getDistanceAlternate(), vec3.z);
         Sequence sequence = SequencesKt.takeWhile(SequencesKt.generateSequence(0.5, ((kotlin.jvm.functions.Function1) number -> WalkPathExecutor.resolveValue(KotlinReflectBridge.unboxDouble(number)))), ((kotlin.jvm.functions.Function1) number -> WalkPathExecutor.isDistance(KotlinReflectBridge.unboxDouble(number))));
         Iterator it = sequence.iterator();

         Object obj = null;
         while (it.hasNext()) {
            Object item = it.next();
            double value4 = ((Number)item).doubleValue();
            boolean flag = true;
            for (int index = 0; index <= 4; index++) {
               if (!self.isPosition(vec4.subtract(vec.scale(value4 * (double)index / (double)4)))) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               obj = item;
               break;
            }
         }

         double value5 = (Double)obj != null ? (Double)obj : 0.0;
         Vec3 vec5 = vec4.subtract(vec.scale(value5));
         boolean matched = value3 > 1.0;
         if (matched || !(value2 > runway + 1.0) && !(runway - value2 < 0.25)) {
            if ((matched || value2 < -1.0) && !self.isPosition(playerPhysicsSimulator.getPosition(), vec5)) {
               obj = self.walkConfig;
               Vec3 position2 = playerPhysicsSimulator.getPosition();
               ((WalkSessionContext)(obj)).recordText(
                  "PARKOUR_RUN_UP none: no straight walk to " + vec5 + " from=" + position2 + " ahead=" + value2 + " lateral=" + value3 + " runway=" + runway
               );
            } else {
               self.previousCount = self.nextCount == idx ? self.previousCount + 1 : 1;
               self.nextCount = idx;
               if (self.previousCount > 2) {
                  self.pair = TuplesKt.to(
                     self.createBlockPos((KeyNode)self.walkConfig.getItems().get(routeJump.getLaunch())),
                     self.createBlockPos((KeyNode)self.walkConfig.getItems().get(idx))
                  );
                  self.secondaryEnabled = true;
                  self.walkConfig.recordText("PARKOUR_RUN_UP refused " + self.pair + " after 2 back-ups at " + playerPhysicsSimulator.getPosition());
               } else {
                  self.secondaryStateValue = new WalkPathModels.PrimaryPositionEntry(routeJump, idx, vec5, 0, false, 0.0, matched, 56, null);
                  self.pendingQueue.clear();
                  self.secondaryNestedState = new WalkPathParkour(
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
                  );
                  obj = self.walkConfig;
                  Vec3 position3 = playerPhysicsSimulator.getPosition();
                  float yaw = routeJump.getJump().getYaw();
                  Vec3 vec6 = position3;
                  ((WalkSessionContext)(obj)).recordText(
                     "PARKOUR_RUN_UP start=" + vec5 + " from=" + vec6 + " ahead=" + value2 + " runway=" + runway + " lateral=" + value3 + " yaw=" + yaw
                  );
               }
            }
         }
      }
   }

    static boolean isCountPrimary(WalkPathExecutor self, int idx) {
      if (self.secondaryStateValue == null) {
         return false;
      } else {
         WalkPathModels.PrimaryPositionEntry secondaryStateValue2 = self.secondaryStateValue;
         PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
         Vec3 vec = secondaryStateValue2.getPosition().subtract(simPlayerState.getPosition()).multiply(1.0, 0.0, 1.0);
         Vec3 vec2 = vec.subtract(simPlayerState.getSecondaryPosition().multiply(1.0, 0.0, 1.0).scale(2.2));
         boolean flag;
         if (secondaryStateValue2.isEnabled()) {
            flag = vec2.horizontalDistance() < 0.045;
         } else {
            double value = Math.toRadians((double)secondaryStateValue2.getClientClass().getJump().getYaw());
            flag = vec2.x * -Math.sin(value) + vec2.z * Math.cos(value) >= -0.12
               && (!secondaryStateValue2.isPrimaryEnabled() || Math.abs(vec2.x * Math.cos(value) + vec2.z * Math.sin(value)) < 0.3);
         }

         boolean matched = flag;
         boolean matched2 = simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < (secondaryStateValue2.isEnabled() ? 1.0E-8 : 4.0E-4);
         boolean matched3 = !secondaryStateValue2.isEnabled() || Math.abs(Mth.wrapDegrees(simPlayerState.getFactorAlt() - secondaryStateValue2.getClientClass().getJump().getYaw())) <= 0.25F;
         if (idx == secondaryStateValue2.getCount()
            && simPlayerState.isEnabled()
            && !simPlayerState.isStatePrimary()
            && secondaryStateValue2.getPrimaryCount() < (secondaryStateValue2.isEnabled() ? 200 : 40)
            && (!matched || !matched2 || !matched3)) {
            int primaryCount2 = secondaryStateValue2.getPrimaryCount();
            secondaryStateValue2.setPrimaryCount(primaryCount2 + 1);
            self.primaryText = "run-up to " + secondaryStateValue2.getPosition();
            if (secondaryStateValue2.isEnabled() && Double.isNaN(secondaryStateValue2.getDistance())) {
               secondaryStateValue2.setDistance(
                  self.resolvePosition(simPlayerState, secondaryStateValue2.getClientClass().getJump().getYaw(), new WalkPathExecutor.Controls(1))
                     .horizontalDistance()
               );
            }

            double value2 = secondaryStateValue2.isEnabled() ? Math.max(0.25, (double)2 * secondaryStateValue2.getDistance() + 0.045) : 0.0;
            boolean matched4 = simPlayerState.getSecondaryPosition().horizontalDistanceSqr() <= 1.0E-6;
            WalkPathModels.PositionEntry positionEntry = secondaryStateValue2.isEnabled() && !matched && matched4 && vec.horizontalDistance() < value2 ? self.resolvePlayerPhysicsSimulator(simPlayerState, secondaryStateValue2, vec) : null;
            WalkPathExecutor.invokeWithDefaults(self, self.movementDriver, simPlayerState, idx, null, false, null, false, null, positionEntry != null ? positionEntry.getFactor() : null, 0, null, 1784, null);
            WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
            if (positionEntry != null) {
               if (self.resolvePosition(simPlayerState, simPlayerState.getFactorAlt(), positionEntry.getStateValue()).distanceTo(positionEntry.getPosition()) <= 0.015) {
                  controls = WalkPathExecutor.Controls.copyWithDefaults(positionEntry.getStateValue(), 0, 0, false, true, false, false, 55, null);
               } else {
                  controls = new WalkPathExecutor.Controls(true);
               }
            } else if (!matched) {
               float amount = Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(-vec2.x, vec2.z)) - simPlayerState.getFactorAlt());
               double value3 = (double)((int)((float)Math.floor((double)((amount + 22.5F) / 45.0F)))) * Math.PI / (double)4;
               controls = new WalkPathExecutor.Controls(RangesKt.coerceIn(MathKt.roundToInt(Math.cos(value3)), -1, 1), -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(value3)), -1, 1));
               PlayerPhysicsSimulator positionPrimary = simPlayerState.getPositionPrimary();
               controls.applyPlayerPhysicsSimulator(positionPrimary);
               self.processPlayerPhysicsSimulator(positionPrimary);
               if (!positionPrimary.isEnabled() || secondaryStateValue2.isEnabled() && vec.horizontalDistance() < Math.max(0.6, (double)2 * value2)) {
                  controls = WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, true, false, false, 55, null);
               }

               if (secondaryStateValue2.isEnabled() && vec.horizontalDistance() < value2 && !matched4) {
                  controls = new WalkPathExecutor.Controls(true);
               }
            }

            self.stateValue = controls.resolvePlayerPhysicsSimulatorPrimary(simPlayerState).resolvePlayerPhysicsSimulator(simPlayerState);
            self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
            self.processPlayerPhysicsSimulator(simPlayerState);
            WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
            self.primaryPosition = simPlayerState.getPosition();
            self.fallbackCount = 0;
            self.directCount = 0;
            self.extendedCount = 0;
            return true;
         } else {
            WalkSessionContext walkConfig2 = self.walkConfig;
            Vec3 position2 = simPlayerState.getPosition();
            int primaryCount3 = secondaryStateValue2.getPrimaryCount();
            int count2 = secondaryStateValue2.getCount();
            boolean isEnabled = simPlayerState.isEnabled();
            String str;
            if (secondaryStateValue2.isEnabled()) {
               double horizDist = vec.horizontalDistance();
               float amount2 = Mth.wrapDegrees(simPlayerState.getFactorAlt() - secondaryStateValue2.getClientClass().getJump().getYaw());
               double value4 = horizDist;
               str = " exact, " + value4 + " off, view " + amount2 + " off";
            } else {
               str = "";
            }

            String text = str;
            boolean matched5 = isEnabled;
            int index = count2;
            int index2 = primaryCount3;
            Vec3 vec3 = position2;
            walkConfig2.recordText(
               "PARKOUR_RUN_UP end at=" + vec3 + " ticks=" + index2 + " there=" + matched + " index=" + idx + "/" + index + " onGround=" + matched5 + text
            );
            if (secondaryStateValue2.isEnabled() && idx == secondaryStateValue2.getCount() && matched && matched2 && matched3) {
               self.pendingCount = idx;
            }

            self.secondaryStateValue = null;
            return false;
         }
      }
   }

    static void processTargetPrimary(WalkPathExecutor self) {
      PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
      int pathIndex = self.walkConfig.getWalkProgress().getPathIndex();
      if (simPlayerState.isEnabled()
         && !simPlayerState.isStatePrimary()
         && !simPlayerState.isStateAlternate()
         && pathIndex < CollectionsKt.getLastIndex(self.walkConfig.getItems())
         && self.secondaryStateValue == null) {
         if (self.checkedCount == pathIndex) {
            self.filteredCount += -1;
            if (self.filteredCount > 0) {
               return;
            }
         }

         self.checkedCount = pathIndex;
         self.filteredCount = 10;
         SmoothRules smoothRules = PathSearchDiagnostics.INSTANCE.findTarget();
         if (!smoothRules.isSlimeGuard()) {
            List jumps = self.walkConfig.getWalkRouteComponent().getJumps();
            int idx = self.secondaryClientClass.findWalkableRunEnd(pathIndex, simPlayerState.getPosition(), 16.0, ((kotlin.jvm.functions.Function1) number -> WalkPathExecutor.isItemsPrimary(jumps, KotlinReflectBridge.unboxInt(number))));
            int index = RangesKt.coerceAtLeast((idx - pathIndex + 4 - 1) / 4, 1);
            int index2 = pathIndex + 1;
            if (index <= 0) {
               throw new IllegalArgumentException("Step must be positive, was: " + index + ".");
            } else {
               int index3;
               Vec3 vec;
               label105: {
                  int index4 = -index;
                  int progressionLastElement = ProgressionUtilKt.getProgressionLastElement(idx, index2, index4);
                  for (index3 = idx; index3 >= progressionLastElement; index3 += index4) {
                     vec = self.secondaryClientClass.waypointAt(index3);
                     Iterable noShortcut = smoothRules.getNoShortcut();
                     boolean flag = false;
                     for (Object obj : noShortcut) {
                        AABB bounds = (AABB)obj;
                        if (bounds.inflate(0.5).clip(simPlayerState.getPosition(), vec).isPresent()) {
                           flag = true;
                           break;
                        }
                     }

                     if (!flag && self.hasPosition(simPlayerState.getPosition(), vec)) {
                        Vec3 vec2 = vec.subtract(simPlayerState.getPosition()).multiply(1.0, 0.0, 1.0);
                        if (!(vec2.lengthSqr() < 1.0E-6)) {
                           Vec3 vec3 = new Vec3(-vec2.z, 0.0, vec2.x).normalize().scale(0.5);
                           if (self.hasPosition(simPlayerState.getPosition().add(vec3), vec.add(vec3))
                              && self.hasPosition(simPlayerState.getPosition().subtract(vec3), vec.subtract(vec3))) {
                              break label105;
                           }

                           double value = self.secondaryClientClass.remainingDistanceFrom(simPlayerState.getPosition(), pathIndex)
                              - PredictiveRoute.withAnchorDefault(self.secondaryClientClass, simPlayerState.getPosition(), index3, null, 4, null)
                                 .remainingDistanceFrom(simPlayerState.getPosition(), index3);
                           if (!(value < 1.0)) {
                              break label105;
                           }
                        }
                     }
                  }

                  return;
               }

               WalkSessionContext walkConfig2 = self.walkConfig;
               Vec3 position2 = simPlayerState.getPosition();
               walkConfig2.recordText("WALK_SHORTCUT from=" + pathIndex + " to=" + index3 + " position=" + position2 + " target=" + vec);
               self.secondaryClientClass = PredictiveRoute.withAnchorDefault(self.secondaryClientClass, simPlayerState.getPosition(), index3, null, 4, null);
               self.alternateClientClass = PathLookController.copyWithDefaults(self.alternateClientClass, self.secondaryClientClass, null, null, null, 14, null);
               self.walkConfig.getWalkProgress().setPathIndex(index3);
               self.pendingQueue.clear();
               self.primaryStateValue = null;
               self.checkedCount = index3;
            }
         }
      }
   }

    static WalkPathModels.Act resolveTargetAlt(WalkPathExecutor self, WalkPathParkour parkour, int idx) {
      boolean flag = false;
      WalkPathModels.Act act;
      WalkPathModels.PrimaryMode primaryMode;
      float amount;
      WalkPathModels.PrimaryMode primaryMode2;
      boolean matched;
      int index;
      int index2;
      label82: {
         primaryMode = parkour.getStateValue() != WalkPathModels.PrimaryMode.BRAKE && parkour.getStateValue() != WalkPathModels.PrimaryMode.SWIM ? WalkPathModels.PrimaryMode.RUN : parkour.getStateValue();
         amount = parkour.getStateValue() != WalkPathModels.PrimaryMode.SWIM && parkour.getFallbackCount() < 0 ? 0.0F : parkour.getFactor();
         primaryMode2 = WalkPathModels.PrimaryMode.COAST;
         matched = parkour.isInternalEnabled() && idx == parkour.getPrimaryCount();
         index = parkour.getFallbackCount() < 0 ? -1 : (idx < parkour.getFallbackCount() ? 1 : 0);
         if (parkour.isCheckedEnabled()) {
            int primaryCount2 = parkour.getPrimaryCount();
            if ((0 <= primaryCount2) && (primaryCount2 <= idx)) {
               index2 = parkour.getDirectCount();
               break label82;
            }
         }

         index2 = 0;
      }

      WalkPathParkour parkour2;
      label108: {
         parkour2 = WalkPathParkour.copyWithDefaults(
            parkour,
            primaryMode,
            amount,
            0,
            -1,
            null,
            false,
            false,
            false,
            -1,
            primaryMode2,
            false,
            0,
            false,
            false,
            matched,
            false,
            false,
            false,
            index,
            false,
            -1,
            0,
            0.0F,
            index2,
            false,
            0.0F,
            54768884,
            null
         );
         primaryMode = parkour.resolveCount(idx);
         label74:
         if (idx != parkour.getPrimaryCount() && !parkour.isCount(idx)) {
            if (parkour.isFilteredEnabled()) {
               int countAlt = parkour.getCountAlt();
               if ((idx < parkour.getPrimaryCount()) && (countAlt <= idx)) {
                  break label74;
               }
            }

            flag = false;
            break label108;
         }

         flag = true;
      }

      float amount2;
      int index3;
      label64: {
         amount2 = parkour.resolveFactor(idx);
         if (parkour.isCheckedEnabled()) {
            int primaryCount3 = parkour.getPrimaryCount();
            if ((0 <= primaryCount3) && (primaryCount3 <= idx)) {
               index3 = idx - parkour.getPrimaryCount();
               break label64;
            }
         }

         index3 = -1;
      }

      act = new WalkPathModels.Act(parkour2, primaryMode, flag, amount2, index3, parkour.resolveCountPrimary(idx));
      return act;
   }

    static void processTargetSecondary(WalkPathExecutor self) {
      List items2 = self.items;
      WalkPathModels.Route fallbackNestedState2 = self.fallbackNestedState;
      self.items = CollectionsKt.emptyList();
      self.primaryItems = CollectionsKt.emptyList();
      if (!items2.isEmpty() && fallbackNestedState2 != null) {
         String str = self.resolveTarget().resolveText(fallbackNestedState2);
         if (str != null) {
            self.text = str;
         } else {
            ClientLevel level = MinecraftAccessor.getLevel();
            Entity player = MinecraftAccessor.getPlayer();
            Iterable iterable = items2;
            Entity entity = player;
            ClientLevel level2 = level;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               WalkPathModels.SecondaryStateData secondaryStateData = (WalkPathModels.SecondaryStateData)item;
               list.add(secondaryStateData.getBoundingBox());
            }

            List list2 = (List)list;
            iterable = list2;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
               throw new UnsupportedOperationException("Empty collection can't be reduced.");
            } else {
               Object planStep = it.next();

               while (it.hasNext()) {
                  AABB bounds = (AABB)it.next();
                  Object bounds2 = (planStep);
                  planStep = ((((AABB) bounds2).minmax(bounds)));
               }

               if (!level2.getEntityCollisions(entity, (AABB)(planStep)).isEmpty()) {
                  self.text = "entities";
               } else {
                  ArrayList list3 = new ArrayList();
                  String text = "none";

                  for (WalkPathModels.SecondaryStateData secondaryStateData2 : ((Iterable<WalkPathModels.SecondaryStateData>)(items2))) {
                     planStep = CollectionsKt.first(secondaryStateData2.getItems());
                     PlayerPhysicsSimulator after = ((WalkPathPlanStep) planStep).getAfter();
                     if (after == null) {
                        String text2 = "Required value was null.";
                        throw new IllegalStateException(text2.toString());
                     }

                     String text3 = after.resolvePosition(self.walkConfig.getSimPlayerState());
                     if (text3 == null) {
                        text3 = !Objects.equals(((WalkPathPlanStep) planStep).getControls(), self.stateValue)
                           ? "keys"
                           : (
                              !((WalkPathPlanStep) planStep).getRotation().isMovementDriver(self.movementDriver)
                                    || !Objects.equals(((WalkPathPlanStep) planStep).getRotation().getSecondaryNestedState(), self.movementDriver.getSecondaryNestedState())
                                    || !Objects.equals(((WalkPathPlanStep) planStep).getRotation().getPrimaryNestedState(), self.movementDriver.getPrimaryNestedState())
                                 ? "view motor"
                                 : (
                                    !((WalkPathPlanStep) planStep).getAttention().matchesState(self.alternateClientClass)
                                       ? "attention"
                                       : (PathfindingMapCache.INSTANCE.hasBounds(fallbackNestedState2.getTimestamp(), secondaryStateData2.getBoundingBox()) ? "world" : null)
                                 )
                           );
                     }

                     String text4 = text3;
                     if (text4 == null) {
                        list3.add(secondaryStateData2);
                     } else {
                        text = text4;
                     }
                  }

                  self.primaryItems = list3;
                  self.text = !list3.isEmpty() ? list3.size() + "/" + items2.size() + " forecasts" : text;
               }
            }
         }
      } else {
         self.text = "none";
      }
   }

    static WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag) {
      if (flag && !playerPhysicsSimulator.isStatePrimary() && self.secondaryNestedState.getStateValue() != WalkPathModels.PrimaryMode.SWIM && self.secondaryNestedState.resolveCount(0) != WalkPathModels.PrimaryMode.BRAKE) {
         WalkPathExecutor.Controls controls = WalkPathExecutor.Controls.copyWithDefaults(
               self.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, idx, self.secondaryNestedState, 0, self.stateValue, self.value), 0, 0, false, false, false, false, 59, null
            )
            .resolvePlayerPhysicsSimulatorPrimary(playerPhysicsSimulator);
         if (self.isPlayerPhysicsSimulatorAlt(playerPhysicsSimulator, idx, self.movementDriver.getPrimaryNestedState().getYaw())) {
            controls = WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, false, false, false, 44, null);
         }

         PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
         controls.applyPlayerPhysicsSimulator(positionPrimary);
         self.processPlayerPhysicsSimulator(positionPrimary);
         if (self.isPlayerPhysicsSimulatorAlt(positionPrimary, idx)) {
            self.primaryText = "continued " + self.secondaryNestedState;
            return controls;
         }
      }

      if (playerPhysicsSimulator.isStateAlternate() && !playerPhysicsSimulator.isStatePrimary()) {
         RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
         boolean matched;
         if (routeJump != null) {
            RouteJump routeJump2 = routeJump;
            matched = ((KeyNode)self.walkConfig.getItems().get(routeJump2.getLaunch())).isClimbable();
         } else {
            matched = false;
         }

         if (matched) {
            self.primaryText = "hang on";
            return self.resolvePlayerPhysicsSimulator(
                  playerPhysicsSimulator,
                  idx,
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
                  0,
                  self.stateValue,
                  self.value
               )
               .resolvePlayerPhysicsSimulatorPrimary(playerPhysicsSimulator);
         }
      }

      self.primaryText = "coast";
      return new WalkPathExecutor.Controls(
         0,
         0,
         false,
         !playerPhysicsSimulator.isStatePrimary() && self.isPlayerPhysicsSimulatorSecondary(playerPhysicsSimulator, idx) && !self.isPlayerPhysicsSimulatorPrimaryAlt(playerPhysicsSimulator, idx) || self.isPlayerPhysicsSimulatorAlternate(playerPhysicsSimulator, idx),
         !playerPhysicsSimulator.isEnabled() && self.stateValue.isSprint(),
         false,
         39,
         null
      );
   }

    static void processPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
      if (routeJump != null) {
         RouteJump routeJump2 = routeJump;
         routeJump = routeJump2.getJump().getHops() > 0 ? routeJump2 : null;
         if (routeJump != null) {
            RouteJump routeJump3 = routeJump;
            if (self.secondaryStateValue == null && self.pendingCount != idx && self.detailedCount <= 0 && playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary()) {
               if (!self.isPlayerPhysicsSimulator(playerPhysicsSimulator, routeJump3.getJump(), 4.5)) {
                  return;
               }

               self.previousCount = self.nextCount == idx ? self.previousCount + 1 : 1;
               self.nextCount = idx;
               if (self.previousCount > 2) {
                  self.pair = TuplesKt.to(
                     self.createBlockPos((KeyNode)self.walkConfig.getItems().get(routeJump3.getLaunch())),
                     self.createBlockPos((KeyNode)self.walkConfig.getItems().get(idx))
                  );
                  self.secondaryEnabled = true;
                  self.walkConfig.recordText("PARKOUR_RUN_UP refused " + self.pair + " after 2 placements at " + playerPhysicsSimulator.getPosition());
                  return;
               }

               double value = Math.toRadians((double)routeJump3.getJump().getYaw());
               double runway = (double)routeJump3.getJump().getRunway();
               Vec3 vec = new Vec3(
                  routeJump3.getJump().getTakeoff().x + Math.sin(value) * runway,
                  playerPhysicsSimulator.getDistanceAlternate(),
                  routeJump3.getJump().getTakeoff().z - Math.cos(value) * runway
               );
               self.secondaryStateValue = new WalkPathModels.PrimaryPositionEntry(routeJump3, idx, vec, true);
               self.pendingQueue.clear();
               self.secondaryNestedState = new WalkPathParkour(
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
               );
               WalkSessionContext walkConfig2 = self.walkConfig;
               Vec3 position2 = playerPhysicsSimulator.getPosition();
               float yaw = routeJump3.getJump().getYaw();
               int hops = routeJump3.getJump().getHops();
               Vec3 vec2 = position2;
               walkConfig2.recordText("PARKOUR_RUN_UP place start=" + vec + " from=" + vec2 + " runway=" + runway + " hops=" + hops + " yaw=" + yaw);
               return;
            }

            return;
         }
      }
   }

    static boolean isEnabled(WalkPathExecutor self, boolean flag) {
      self.processTarget();
      int pathIndex = self.walkConfig.getWalkProgress().getPathIndex();
      self.processPlayerPhysicsSimulatorPrimary(self.walkConfig.getSimPlayerState(), pathIndex);
      self.walkConfig.getWalkProgress().setPathIndex(self.resolveCount(self.walkConfig.getSimPlayerState(), pathIndex));
      if (self.walkConfig.getWalkProgress().getPathIndex() != pathIndex) {
         WalkSessionContext walkConfig2 = self.walkConfig;
         int pathIndex2 = self.walkConfig.getWalkProgress().getPathIndex();
         Vec3 position2 = self.walkConfig.getSimPlayerState().getPosition();
         KeyNode orNull = (KeyNode)CollectionsKt.getOrNull(self.walkConfig.getItems(), pathIndex);
         Vec3 vec = orNull != null ? orNull.createPosition() : null;
         KeyNode orNull2 = (KeyNode)CollectionsKt.getOrNull(self.walkConfig.getItems(), pathIndex + 1);
         Vec3 vec2 = orNull2 != null ? orNull2.createPosition() : null;
         KeyNode orNull3 = (KeyNode)CollectionsKt.getOrNull(self.walkConfig.getItems(), self.walkConfig.getWalkProgress().getPathIndex());
         Vec3 vec3 = orNull3 != null ? orNull3.createPosition() : null;
         KeyNode keyNode = (KeyNode)CollectionsKt.lastOrNull(self.walkConfig.getItems());
         Vec3 vec4 = keyNode != null ? keyNode.createPosition() : null;
         boolean isStatePrimary = self.walkConfig.getSimPlayerState().isStatePrimary();
         boolean isEnabled = self.walkConfig.getSimPlayerState().isEnabled();
         boolean activeEnabledComponent = self.walkConfig.getSimPlayerState().getActiveEnabledComponent();
         boolean matched = isStatePrimary;
         Vec3 vec5 = vec4;
         Vec3 vec6 = vec3;
         Vec3 vec7 = vec2;
         Vec3 vec8 = vec;
         Vec3 vec9 = position2;
         int idx = pathIndex2;
         walkConfig2.recordText(
            "NODE_ADVANCE old="
               + pathIndex
               + " new="
               + idx
               + " pos="
               + vec9
               + " current="
               + vec8
               + " next="
               + vec7
               + " newTarget="
               + vec6
               + " final="
               + vec5
               + " inFluid="
               + matched
               + " touching="
               + activeEnabledComponent
               + " onGround="
               + isEnabled
         );
      }

      while (
         self.walkConfig.getWalkProgress().getLookIndex() < CollectionsKt.getLastIndex(self.walkConfig.getItemsNow())
            && ((LookPoint)self.walkConfig.getItemsNow().get(self.walkConfig.getWalkProgress().getLookIndex())).getKeynodeIndex()
               < self.walkConfig.getWalkProgress().getPathIndex()
      ) {
         WalkProgress walkProgress = self.walkConfig.getWalkProgress();
         int lookIndex = walkProgress.getLookIndex();
         walkProgress.setLookIndex(lookIndex + 1);
      }

      if (flag) {
         self.primaryPendingQueue
            .addLast(new WalkPathModels.Sample(self.walkConfig.getSimPlayerState().getPosition(), self.walkConfig.getWalkProgress().getPathIndex(), self.walkConfig.getWalkRouteComponent()));
         if (self.primaryPendingQueue.size() > 10) {
            self.primaryPendingQueue.removeFirst();
         }

         int index = self.compactCount++;
      }

      return pathIndex != self.walkConfig.getWalkProgress().getPathIndex();
   }

    static WalkPathModels.SecondaryMode resolveTargetPrimary(WalkPathExecutor self) {
      boolean flag = self.walkConfig.getComponent().isActive() || self.walkConfig.getSimPlayerState().isStatePrimary() || self.walkConfig.getSimPlayerState().getActiveEnabledComponent();
      if (flag && self.enabled && !self.walkConfig.getComponent().getWalk().isNoRotations()) {
         MovementInputDriver.Intent intent = WalkPathExecutor.invokeWithDefaultsPrimary(
            self, self.movementDriver, self.walkConfig.getSimPlayerState(), self.walkConfig.getWalkProgress().getPathIndex(), null, false, null, false, null, null, 0, null, 2040, null
         );
         if (!self.movementDriver.isState()
            || Math.abs(Mth.wrapDegrees(intent.getYaw() - self.walkConfig.getSimPlayerState().getFactorAlt())) > intent.getYawTolerance()
            || Math.abs(intent.getPitch() - self.walkConfig.getSimPlayerState().getPrimaryFactor()) > intent.getPitchTolerance()) {
            self.primaryStateValue = null;
            return WalkPathModels.SecondaryMode.UNSAFE;
         }
      }

      if (!self.walkConfig.getComponent().getWalk().isWaitForPlayerToStop()
         || !(self.walkConfig.getSimPlayerState().getSecondaryPosition().horizontalDistanceSqr() > 4.0E-4)
            && (
               self.walkConfig.getSimPlayerState().isEnabled()
                  || self.isPlayerPhysicsSimulator(self.walkConfig.getSimPlayerState())
                  || !(Math.abs(self.walkConfig.getSimPlayerState().getSecondaryPosition().y) > 0.02)
            )) {
         WalkPathExecutor.Controls controls = self.createTargetPrimary();
         WalkPathModels.PrimaryStateData primaryStateData;
         if (self.primaryStateValue != null) {
            WalkPathModels.PrimaryStateData primaryStateValue2 = self.primaryStateValue;
            primaryStateData = primaryStateValue2.getStateValue().isPlayerPhysicsSimulator(self.walkConfig.getSimPlayerState()) ? primaryStateValue2 : null;
         } else {
            primaryStateData = null;
         }

         WalkPathModels.PrimaryStateData primaryStateData2 = primaryStateData;
         primaryStateData = primaryStateData2;
         if (primaryStateData2 == null) {
            WalkPathModels.PrimaryStateData primaryStateData3 = new WalkPathModels.PrimaryStateData(self.walkConfig.getSimPlayerState());
            self.primaryStateValue = primaryStateData3;
            primaryStateData = primaryStateData3;
         }

         WalkPathModels.PrimaryStateData primaryStateData4 = primaryStateData;
         if (primaryStateData2 != null && !((Collection)primaryStateData4.getPendingQueue()).isEmpty()) {
            PlayerPhysicsSimulator positionPrimary = self.walkConfig.getSimPlayerState().getPositionPrimary();
            controls.applyPlayerPhysicsSimulator(positionPrimary);
            self.processPlayerPhysicsSimulator(positionPrimary);
            if (!((WalkPathModels.CoastState)primaryStateData4.getPendingQueue().first()).isPlayerPhysicsSimulator(positionPrimary) || !WalkPathExecutor.isWalkPathExecutor(self, positionPrimary)) {
               self.primaryStateValue = null;
               return WalkPathModels.SecondaryMode.UNSAFE;
            }
         }

         controls.applyPlayerPhysicsSimulator(primaryStateData4.getPosition());

         while (primaryStateData4.getPendingQueue().size() < 12) {
            if (!((Collection)primaryStateData4.getPendingQueue()).isEmpty() && self.isStateSecondary()) {
               return WalkPathModels.SecondaryMode.PENDING;
            }

            self.processPlayerPhysicsSimulator(primaryStateData4.getPosition());
            if (!WalkPathExecutor.isWalkPathExecutor(self, primaryStateData4.getPosition())) {
               self.primaryStateValue = null;
               return WalkPathModels.SecondaryMode.UNSAFE;
            }

            primaryStateData4.getPendingQueue().addLast(new WalkPathModels.CoastState(primaryStateData4.getPosition()));
         }

         return WalkPathModels.SecondaryMode.SAFE;
      } else {
         self.primaryStateValue = null;
         return WalkPathModels.SecondaryMode.UNSAFE;
      }
   }

    static Vec3 resolvePositionPrimary(WalkPathExecutor self, int idx) {
      Vec3 activeTargetPosition = self.walkConfig.getComponent().getActiveTargetPosition();
      if (activeTargetPosition != null) {
         Vec3 vec = activeTargetPosition;
         boolean flag;
         if (self.secondaryPosition != null) {
            Vec3 secondaryPosition2 = self.secondaryPosition;
            flag = secondaryPosition2.distanceToSqr(vec) <= 1.0;
         } else {
            flag = false;
         }

         boolean matched = flag;
         double value = self.walkConfig.getComponent().getActiveThreshold() + (matched ? 2.0 : 0.0);
         KeyNode keyNode = (KeyNode)CollectionsKt.lastOrNull(self.walkConfig.getItems());
         Vec3 vec2 = keyNode != null ? keyNode.createPosition() : null;
         if (vec2 != null && self.walkConfig.getSimPlayerState().getPosition().distanceTo(vec2) <= value) {
            return vec;
         }
      }

      activeTargetPosition = self.walkConfig.getComponent().getTargetPosition();
      if (activeTargetPosition == null) {
         return null;
      } else {
         Vec3 vec3 = activeTargetPosition;
         PathRotationSettings rotationSettings = self.walkConfig.getComponent().getWalk().getRotationSettings();
         if (rotationSettings == null) {
            rotationSettings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null);
         }

         PathRotationSettings rotationSettings2 = rotationSettings;
         boolean matched2 = idx == CollectionsKt.getLastIndex(self.walkConfig.getItems())
            && self.primaryClientClass.isPlayerPhysicsSimulator(self.walkConfig.getSimPlayerState(), self.walkConfig.getComponent().getThreshold());
         boolean matched3;
         if (self.secondaryPosition != null) {
            Vec3 secondaryPosition3 = self.secondaryPosition;
            matched3 = secondaryPosition3.distanceToSqr(vec3) <= 1.0;
         } else {
            matched3 = false;
         }

         boolean matched4 = matched3;
         double value2 = rotationSettings2.getDistanceToLooking() + (matched4 ? 2.0 : 0.0);
         if (!matched2 && self.walkConfig.getSimPlayerState().getPosition().distanceTo(vec3) > value2) {
            return null;
         } else {
            if (rotationSettings2.isRequireVisibleLookingAt()) {
               BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
                  RaycastUtil.INSTANCE,
                  self.walkConfig.getSimPlayerState().getPosition().add(0.0, (double)self.walkConfig.getSimPlayerState().getFactor(), 0.0),
                  vec3,
                  true,
                  false,
                  false,
                  false,
                  null,
                  120,
                  null
               );
               if (!RaycastUtil.INSTANCE.isMiss(blockHitResult) && !Objects.equals(blockHitResult.getBlockPos(), BlockPos.containing(vec3))) {
                  return null;
               }
            }

            return vec3;
         }
      }
   }

    static void applyEnabled(WalkPathExecutor self, boolean flag) {
      self.primaryPosition = null;
      if (flag) {
         self.secondaryNestedState = new WalkPathParkour(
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
         );
         self.fallbackEnabled = false;
      }

      self.pendingQueue.clear();
      WalkPathExecutor walkPathExecutor = self;
      PathLookController.Flight flight;
      if (flag) {
         flight = null;
      } else if (self.alternateNestedState != null) {
         PathLookController.Flight alternateNestedState2 = self.alternateNestedState;
         boolean matched = alternateNestedState2.getTakeoff() == null;
         walkPathExecutor = self;
         flight = matched ? alternateNestedState2 : null;
      } else {
         flight = null;
      }

      walkPathExecutor.alternateNestedState = flight;
      self.primaryStateValue = null;
      self.directEnabled = false;
      self.cachedCount = -1;
      self.resolvedCount = -1;
      self.secondaryStateValue = null;
      self.detailedCount = 0;
      WalkPathExecutor.invokeWithDefaultsAlt(self, null, 1, null);
      if (flag) {
         self.alternateClientClass.reset();
         self.movementDriver.processFactor(self.walkConfig.getSimPlayerState().getFactorAlt(), self.walkConfig.getSimPlayerState().getPrimaryFactor());
      }

      self.fallbackCount = 0;
      self.directCount = 0;
      self.extendedDistance = Double.POSITIVE_INFINITY;
      self.items = CollectionsKt.emptyList();
   }

    static void processTarget(WalkPathExecutor self, WalkPathPlanStep planStep) {
      Iterable entries2 = self.entries;
      Collection list = new ArrayList();

      for (Object item : entries2) {
         WalkPathModels.SecondaryStateData secondaryStateData;
         label72: {
            AlternatePositionEntry alternatePositionEntry = (AlternatePositionEntry)item;
            ArrayList entries3 = alternatePositionEntry.getEntries();
            if (entries3.size() >= 2 && Objects.equals(((WalkPathPlanStep)CollectionsKt.first(entries3)).getControls(), planStep.getControls())) {
               Iterable iterable = entries3;
               int idx = 0;
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  label83: {
                     for (Object item2 : iterable) {
                        WalkPathPlanStep planStep2 = (WalkPathPlanStep)item2;
                        if (planStep2.getAfter() == null) {
                           flag = true;
                           break label83;
                        }
                     }

                     flag = false;
                  }
               }

               if (!flag) {
                  PlayerPhysicsSimulator after = ((WalkPathPlanStep)CollectionsKt.first(entries3)).getAfter();
                  if (after == null) {
                     String str = "Required value was null.";
                     throw new IllegalStateException(str.toString());
                  }

                  AABB boundingBox = after.getBoundingBox();
                  idx = 1;

                  for (int i = entries3.size(); idx < i; idx++) {
                     PlayerPhysicsSimulator after2 = ((WalkPathPlanStep)entries3.get(idx)).getAfter();
                     if (after2 == null) {
                        String text = "Required value was null.";
                        throw new IllegalStateException(text.toString());
                     }

                     boundingBox = boundingBox.minmax(after2.getBoundingBox());
                  }

                  secondaryStateData = new WalkPathModels.SecondaryStateData(alternatePositionEntry.getNestedState(), CollectionsKt.toList(entries3), boundingBox.inflate(1.0));
                  break label72;
               }
            }

            secondaryStateData = null;
         }

         if (secondaryStateData != null) {
            WalkPathModels.SecondaryStateData secondaryStateData2 = secondaryStateData;
            list.add(secondaryStateData2);
         }
      }

      self.items = (List)list;
      self.fallbackNestedState = self.resolveTarget();
   }

    static Float resolveFactor(WalkPathExecutor self, int idx, int index, int nextIndex) {
      if (idx >= CollectionsKt.getLastIndex(self.walkConfig.getItems())) {
         return null;
      } else {
         Vec3 vec;
         label94: {
            RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
            if (routeJump != null) {
               ParkourJump jump = routeJump.getJump();
               if (jump != null) {
                  vec = jump.getLandingFeet();
                  if (vec != null) {
                     break label94;
                  }
               }
            }

            vec = self.secondaryClientClass.waypointAt(idx);
         }

         Vec3 vec2 = vec;
         RouteJump routeJump2 = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
         if (routeJump2 != null) {
            RouteJump routeJump3 = routeJump2.getLaunch() == idx ? routeJump2 : null;
            if (routeJump3 != null) {
               if (index != 2) {
                  return routeJump3.getJump().getYaw();
               }

               Float amount = self.resolveFactorAlt(routeJump3, vec2, nextIndex);
               if (amount != null) {
                  float amount2 = amount.floatValue();
                  return amount2;
               }

               Vec3 vec3 = routeJump3.getJump().getTakeoff().subtract(vec2);
               return vec3.horizontalDistance() < 1.5 ? routeJump3.getJump().getYaw() : (float)Math.toDegrees(Math.atan2(-vec3.x, vec3.z));
            }
         }

         vec = self.secondaryClientClass.horizontalSegmentDirection(idx + 1);
         if (vec == null) {
            return null;
         } else {
            Vec3 vec4 = vec;
            float amount3 = (float)Math.toDegrees(Math.atan2(-vec4.x, vec4.z));
            RouteJump routeJump4 = self.resolveCountFallback(idx + 1);
            if (routeJump4 != null) {
               if (index == 2) {
                  Float amount4 = self.resolveFactorAlt(routeJump4, self.secondaryClientClass.waypointAt(idx + 1), nextIndex);
                  if (amount4 != null) {
                     float amount5 = amount4.floatValue();
                     return amount5;
                  }
               }

               float amount6 = self.isStateAlt(routeJump4.getJump()) ? 12.0F : 180.0F;
               return routeJump4.getJump().getYaw() + RangesKt.coerceIn(Mth.wrapDegrees(amount3 - routeJump4.getJump().getYaw()), -amount6, amount6);
            } else {
               Float amount7 = amount3;
               float amount8 = amount7.floatValue();
               return vec4.length() >= 1.5 ? amount7 : null;
            }
         }
      }
   }

    static boolean hasPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator) {
      float amount;
      label67: {
         BlockPos blockPos = playerPhysicsSimulator.getBlockPos();
         if (blockPos != null) {
            BlockPos pos = blockPos;
            BlockPos pos2 = playerPhysicsSimulator.isEnabled() ? pos : null;
            if (pos2 != null) {
               BlockPos pos3 = pos2;
               amount = MinecraftAccessor.getLevel().getBlockState(pos3).getBlock().getFriction();
               break label67;
            }
         }

         amount = 0.6F;
      }

      float amount2 = amount;
      Triple triple2 = new Triple(playerPhysicsSimulator.getDistanceExtended(), playerPhysicsSimulator.getDistanceFallback(), amount2);
      if (Objects.equals(triple2, self.triple)) {
         return self.cachedEnabled;
      } else {
         self.triple = triple2;
         self.cachedEnabled = false;
         if (playerPhysicsSimulator.getDistanceFallback() <= 0.0) {
            return false;
         } else {
            double value = (double)amount2 * 0.91;
            double value2 = 0.98 * playerPhysicsSimulator.getDistanceExtended() * (amount2 > 0.6F ? 0.21600002 / Math.pow((double)amount2, (double)3) : 1.0);
            int idx = 0;
            double value3 = 0.0;
            double distanceFallback = playerPhysicsSimulator.getDistanceFallback();

            do {
               value3 += distanceFallback;
               distanceFallback = (distanceFallback - 0.08) * 0.98;
            } while (value3 > 0.0 && ++idx < 80);

            double value4 = 0.0;
            double value5 = 0.0;
            byte sizeDp = 10;

            for (int i = 0; i < sizeDp; i++) {
               value4 += 0.2 + value2;
               value5 = value4;
               value4 *= value;
               int index = idx - 1;

               for (int j = 0; j < index; j++) {
                  value4 += 0.02548;
                  value5 += value4;
                  value4 *= 0.91;
               }
            }

            double value6 = value2 / (1.0 - value);
            self.cachedEnabled = value5 / (double)idx > value6 * 1.05;
            return self.cachedEnabled;
         }
      }
   }

    static void processWalkPathExecutorPrimary(WalkPathExecutor self, WalkPathExecutor walkPathExecutor) {
      self.movementDriver = walkPathExecutor.movementDriver.getMovementDriver();
      self.stateValue = walkPathExecutor.stateValue;
      self.lookupMap = walkPathExecutor.lookupMap;
      self.clientClass = walkPathExecutor.clientClass;
      self.clientInterface = walkPathExecutor.clientInterface;
      self.alternateEnabled = walkPathExecutor.alternateEnabled;
      self.primaryClientClass = walkPathExecutor.primaryClientClass;
      self.secondaryClientClass = walkPathExecutor.secondaryClientClass;
      self.alternateClientClass = PathLookController.copyWithDefaults(walkPathExecutor.alternateClientClass, null, null, null, null, 15, null);
      self.primaryNestedState = walkPathExecutor.primaryNestedState;
      self.secondaryNestedState = walkPathExecutor.secondaryNestedState;
      self.fallbackEnabled = walkPathExecutor.fallbackEnabled;
      self.pendingQueue.clear();
      self.pendingQueue.addAll((Collection)walkPathExecutor.pendingQueue);
      self.alternateNestedState = walkPathExecutor.alternateNestedState;
      self.items = walkPathExecutor.items;
      self.fallbackNestedState = walkPathExecutor.fallbackNestedState;
      self.primaryStateValue = walkPathExecutor.primaryStateValue;
      self.primaryDistance = walkPathExecutor.primaryDistance;
      self.secondaryDistance = walkPathExecutor.secondaryDistance;
      self.alternateDistance = walkPathExecutor.alternateDistance;
      self.fallbackDistance = walkPathExecutor.fallbackDistance;
      self.extendedDistance = walkPathExecutor.extendedDistance;
      self.fallbackCount = walkPathExecutor.fallbackCount;
      self.extendedCount = walkPathExecutor.extendedCount;
      self.internalCount = walkPathExecutor.internalCount;
      self.directCount = walkPathExecutor.directCount;
      self.extendedEnabled = walkPathExecutor.extendedEnabled;
      self.value = walkPathExecutor.value;
      self.primaryValue = walkPathExecutor.primaryValue;
      self.secondaryValue = walkPathExecutor.secondaryValue;
      self.internalEnabled = walkPathExecutor.internalEnabled;
      self.directEnabled = walkPathExecutor.directEnabled;
      self.secondaryPosition = walkPathExecutor.secondaryPosition;
      self.cachedCount = walkPathExecutor.cachedCount;
      self.resolvedCount = walkPathExecutor.resolvedCount;
      self.checkedCount = walkPathExecutor.checkedCount;
      self.filteredCount = walkPathExecutor.filteredCount;
      self.triple = walkPathExecutor.triple;
      self.cachedEnabled = walkPathExecutor.cachedEnabled;
      self.detailedCount = walkPathExecutor.detailedCount;
      WalkPathExecutor walkPathExecutor2 = self;
      WalkPathModels.PrimaryPositionEntry primaryPositionEntry;
      if (walkPathExecutor.secondaryStateValue != null) {
         WalkPathModels.PrimaryPositionEntry secondaryStateValue2 = walkPathExecutor.secondaryStateValue;
         primaryPositionEntry = new WalkPathModels.PrimaryPositionEntry(
            secondaryStateValue2.getClientClass(), secondaryStateValue2.getCount(), secondaryStateValue2.getPosition(), secondaryStateValue2.getPrimaryCount(), secondaryStateValue2.isEnabled(), secondaryStateValue2.getDistance(), secondaryStateValue2.isPrimaryEnabled()
         );
         walkPathExecutor2 = self;
      } else {
         primaryPositionEntry = null;
      }

      walkPathExecutor2.secondaryStateValue = primaryPositionEntry;
      self.pendingCount = walkPathExecutor.pendingCount;
      self.currentCount = walkPathExecutor.currentCount;
      self.activeCount = walkPathExecutor.activeCount;
      self.nextCount = walkPathExecutor.nextCount;
      self.previousCount = walkPathExecutor.previousCount;
   }

    static void resetText(WalkPathExecutor self, String str) {
      if (self.extendedNestedState != null) {
         PrimaryNamedEntry extendedNestedState2 = self.extendedNestedState;
         self.extendedNestedState = null;
         extendedNestedState2.processTarget();
         self.internalTimestamp = self.internalTimestamp + extendedNestedState2.getAlternateTimestamp();
         Iterable itemsPrimary = extendedNestedState2.getItemsPrimary();
         WalkSessionContext walkConfig2 = self.walkConfig;

         for (Object item : itemsPrimary) {
            String text = (String)item;
            walkConfig2.recordText(text);
         }

         if (str != null) {
            String text2;
            WalkSessionContext walkSessionContext;
            String text3;
            int idx;
            long val;
            long stamp;
            label26: {
               walkSessionContext = self.walkConfig;
               text3 = str;
               idx = extendedNestedState2.getCount();
               val = extendedNestedState2.getAlternateTimestamp() / (long)1000000;
               stamp = self.internalTimestamp / (long)1000000;
               text2 = extendedNestedState2.getText();
               if (text2 != null) {
                  String text4 = text2;
                  long value = stamp;
                  long nextValue = val;
                  int index = idx;
                  WalkSessionContext walkSessionContext2 = walkSessionContext;
                  String text5 = ", planner: " + text4;
                  walkSessionContext = walkSessionContext2;
                  text3 = str;
                  idx = index;
                  val = nextValue;
                  stamp = value;
                  text2 = text5;
                  if (text5 != null) {
                     break label26;
                  }
               }

               text2 = "";
            }

            String text6 = text2;
            long nextStamp = stamp;
            long altStamp = val;
            int index2 = idx;
            String text7 = text3;
            walkSessionContext.recordText(
               "PLAN_DROP " + text7 + " with " + index2 + " planned ticks left, planner busy " + altStamp + " ms (" + nextStamp + " ms this walk)" + text6
            );
         }
      }
   }

    static void processTarget(WalkPathExecutor self) {
      SpatialTarget pathOptions = self.walkConfig.getPathOptions();
      ClientLevel level = MinecraftAccessor.getLevel();
      BlockPos pos = pathOptions instanceof BlockPathTarget
         ? (pathOptions instanceof BlockPathTarget ? (BlockPathTarget)pathOptions : null).getBlockPos()
         : null;
      boolean flag = pos == null || level.isLoaded(pos);
      PredictiveGoal predictiveGoal = flag
         ? PredictiveGoal.COMPANION.resolveTarget(pathOptions, ((KeyNode)CollectionsKt.last(self.walkConfig.getItems())).createPosition(), level)
         : (
            Objects.equals(self.clientInterface, pathOptions)
               ? self.primaryClientClass
               : new PredictiveGoal(((KeyNode)CollectionsKt.last(self.walkConfig.getItems())).createPosition())
         );
      self.alternateEnabled = !flag
         || !Objects.equals(self.clientInterface, pathOptions)
         || (self.primaryClientClass.getSupport() == null || Objects.equals(predictiveGoal.getSupport(), self.primaryClientClass.getSupport()))
            && (self.primaryClientClass.getWater() == null || Objects.equals(predictiveGoal.getWater(), self.primaryClientClass.getWater()));
      if (!self.alternateEnabled) {
         self.secondaryEnabled = true;
      } else {
         if (self.clientClass != self.walkConfig.getWalkRouteComponent() || !Objects.equals(self.clientInterface, pathOptions) || !Objects.equals(predictiveGoal, self.primaryClientClass)) {
            boolean matched = Objects.equals(self.clientInterface, pathOptions);
            self.clientClass = self.walkConfig.getWalkRouteComponent();
            self.clientInterface = pathOptions;
            self.primaryClientClass = predictiveGoal;
            PredictiveRoute predictiveRoute = matched
               ? self.secondaryClientClass
                  .splicePrefixWith(
                     self.walkConfig.getItems(),
                     self.primaryClientClass.getPosition(),
                     self.walkConfig.getWalkRouteComponent().getPath(),
                     self.walkConfig.getWalkProgress().getPathIndex()
                  )
               : null;
            PredictiveRoute predictiveRoute2 = predictiveRoute;
            if (predictiveRoute == null) {
               predictiveRoute2 = new PredictiveRoute(
                  self.walkConfig.getItems(), self.resolvePosition(), self.primaryClientClass.getPosition(), self.walkConfig.getWalkRouteComponent().getPath()
               );
            }

            self.secondaryClientClass = predictiveRoute2;
            WalkSessionContext walkConfig2 = self.walkConfig;
            int pathIndex = self.walkConfig.getWalkProgress().getPathIndex();
            int lastIndex = CollectionsKt.getLastIndex(self.walkConfig.getItems());
            boolean matched2 = predictiveRoute != null;
            Vec3 position2 = self.walkConfig.getSimPlayerState().getPosition();
            boolean matched3 = matched2;
            int idx = lastIndex;
            int index = pathIndex;
            walkConfig2.recordText("ROUTE_REBUILD index=" + index + "/" + idx + " keptOrigin=" + matched3 + " pos=" + position2);
            self.alternateClientClass = self.walkConfig.getSimPlayerState().isStatePrimary()
               ? new PathLookController(self.walkConfig.getItems(), self.secondaryClientClass, self.resolveItemSet())
               : self.alternateClientClass.transferToPath(self.secondaryClientClass, self.walkConfig.getItems(), self.walkConfig.getSimPlayerState(), self.resolveItemSet());
            self.applyEnabled(false);
         }
      }
   }

    static boolean isStatePrimary(WalkPathExecutor self) {
      if (!self.resolvedEnabled && !self.normalizedEnabled) {
         PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
         PrimaryNamedEntry extendedNestedState2 = self.extendedNestedState;
         if (extendedNestedState2 == null) {
            if (self.normalizedEnabled || self.boundedEnabled) {
               return false;
            }

            self.normalizedEnabled = true;
            self.boundedEnabled = true;
            boolean flag = simPlayerState.isEnabled() && !simPlayerState.isStatePrimary() && !simPlayerState.isStateAlternate() && simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < 1.0E-8;
            if (!flag
               || self.walkConfig.getWalkRouteComponent().getJumps().isEmpty()
               || self.nestedState != null
               || !self.enabled && !self.walkConfig.getComponent().getWalk().isNoRotations()) {
               return false;
            }

            PlayerPhysicsSimulator positionPrimary = simPlayerState.getPositionPrimary();
            new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(positionPrimary);
            self.targetCount = 0;

            while (!positionPrimary.isStateDirect() && self.targetCount < 20) {
               new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(positionPrimary);
               positionPrimary.processTargetExtended();
               int idx = self.targetCount++;
            }

            self.processEnabled(true, positionPrimary);
            if (self.extendedNestedState == null) {
               return false;
            }

            self.normalizedEnabled = false;
         } else if (self.targetCount <= 0
            && (extendedNestedState2.getCount() > 0 || extendedNestedState2.isSecondaryEnabled() || extendedNestedState2.isPrimaryEnabled() || System.nanoTime() > extendedNestedState2.getPrimaryTimestamp() + 150000000L)) {
            self.normalizedEnabled = true;
            return false;
         }

         int targetCount2 = self.targetCount;
         self.targetCount = targetCount2 + -1;
         self.primaryText = "planning the walk ahead";
         self.finalCount = 0;
         self.stateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
         self.processPlayerPhysicsSimulator(simPlayerState);
         WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
         self.primaryPosition = simPlayerState.getPosition();
         return true;
      } else {
         return false;
      }
   }

    static WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag, Double doubleVal, boolean enabled) {
      double value;
      if (flag) {
         value = playerPhysicsSimulator.getDistanceAlternate();
      } else {
         if (doubleVal == null) {
            return null;
         }

         value = doubleVal;
      }

      double value2 = value;
      int lastIndex = CollectionsKt.getLastIndex(self.walkConfig.getItems());
      int index = RangesKt.coerceAtMost(idx, lastIndex);
      int index2 = self.secondaryClientClass.waypointAt(index).y <= value2 + 0.5 && index < lastIndex && self.secondaryClientClass.waypointAt(index + 1).y > value2 + 0.5 ? index + 1 : index;
      int index3 = index2;
      int index4 = Math.max(index - 1, 0);
      for (; index3 >= index4; index3--) {
            KeyNode keyNode = (KeyNode)self.walkConfig.getItems().get(index3);
            double y = self.secondaryClientClass.waypointAt(index3).y;
            if (keyNode.isLiquidlike() || keyNode.isClimbable() || y < value2 - 0.5) {
               return null;
            }

            WalkPathModels.AlternateStateData alternateStateData = self.resolvePlayerPhysicsSimulatorExtra(playerPhysicsSimulator, index3, y, flag);
            if (alternateStateData != null) {
               WalkPathModels.AlternateStateData alternateStateData2 = alternateStateData;
               return index3 == index2 ? self.resolvePlayerPhysicsSimulatorAlt(playerPhysicsSimulator, index3, alternateStateData2, flag, enabled) : self.resolvePlayerPhysicsSimulatorAlt(playerPhysicsSimulator, index3, alternateStateData2, enabled);
            }

                  }

      return null;
   }
}
