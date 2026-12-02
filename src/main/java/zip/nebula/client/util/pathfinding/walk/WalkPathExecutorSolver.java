package zip.nebula.client.util.pathfinding.walk;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlin.ranges.ClosedRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.LookPoint;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

/** Extracted helper routines for {@link WalkPathExecutor}. */
final class WalkPathExecutorSolver {
    private WalkPathExecutorSolver() {}

    static MovementInputDriver.TickRotation invokeWithDefaults(WalkPathExecutor walkPathExecutor, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2, int defaultMask, Object obj) {
      if ((defaultMask & 8) != 0) {
         pathLookController = walkPathExecutor.alternateClientClass;
      }

      if ((defaultMask & 16) != 0) {
         flag = walkPathExecutor.directEnabled;
      }

      if ((defaultMask & 32) != 0) {
         floatVal = null;
      }

      if ((defaultMask & 64) != 0) {
         enabled = false;
      }

      if ((defaultMask & 128) != 0) {
         vec = null;
      }

      if ((defaultMask & 256) != 0) {
         factor = null;
      }

      if ((defaultMask & 512) != 0) {
         index = walkPathExecutor.resolveCount(idx);
      }

      if ((defaultMask & 1024) != 0) {
         vec2 = walkPathExecutor.resolvePosition(idx);
      }

      return walkPathExecutor.resolveMovementDriver(movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2);
   }

    static MovementInputDriver.Intent invokeWithDefaultsPrimary(WalkPathExecutor walkPathExecutor, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2, int defaultMask, Object obj) {
      if ((defaultMask & 8) != 0) {
         pathLookController = walkPathExecutor.alternateClientClass;
      }

      if ((defaultMask & 16) != 0) {
         flag = walkPathExecutor.directEnabled;
      }

      if ((defaultMask & 32) != 0) {
         floatVal = null;
      }

      if ((defaultMask & 64) != 0) {
         enabled = false;
      }

      if ((defaultMask & 128) != 0) {
         vec = null;
      }

      if ((defaultMask & 256) != 0) {
         factor = null;
      }

      if ((defaultMask & 512) != 0) {
         index = walkPathExecutor.resolveCount(idx);
      }

      if ((defaultMask & 1024) != 0) {
         vec2 = walkPathExecutor.resolvePosition(idx);
      }

      return walkPathExecutor.resolveMovementDriverPrimary(movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2);
   }

    static WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulatorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathModels.AlternateStateData alternateStateData, boolean flag, boolean enabled) {
      int index = idx;
      WalkPathModels.AlternateStateData alternateStateData2 = alternateStateData;
      Vec3 vec = self.secondaryClientClass.horizontalSegmentDirection(idx);
      Vec3 vec2 = vec != null ? vec.normalize() : null;
      if (vec2 != null) {
         int index2 = idx + 1;
         int lastIndex = CollectionsKt.getLastIndex(self.walkConfig.getItems());
         for (; index2 <= lastIndex; index2++) {
               KeyNode keyNode = (KeyNode)self.walkConfig.getItems().get(index2);
               double y = self.secondaryClientClass.waypointAt(index2).y;
               if (keyNode.isLiquidlike() || keyNode.isClimbable() || y < self.secondaryClientClass.waypointAt(index2 - 1).y - 0.5) {
                  break;
               }

               vec = self.secondaryClientClass.horizontalSegmentDirection(index2);
               if (vec == null) {
                  break;
               }

               vec = vec.normalize();
               if (vec == null) {
                  break;
               }

               Vec3 vec3 = vec;
               if (vec3.dot(vec2) < 0.5) {
                  break;
               }

               WalkPathModels.AlternateStateData alternateStateData3 = self.resolvePlayerPhysicsSimulatorExtra(playerPhysicsSimulator, index2, y, flag);
               if (alternateStateData3 == null) {
                  break;
               }

               WalkPathModels.AlternateStateData alternateStateData4 = alternateStateData3;
               if (!self.isPlayerPhysicsSimulatorAlt(playerPhysicsSimulator, self.secondaryClientClass.waypointAt(index2), alternateStateData4.getCount(), flag)) {
                  break;
               }

               if (y > self.secondaryClientClass.waypointAt(index).y + 0.5) {
                  index = index2;
                  alternateStateData2 = alternateStateData4;
               }

         }
      }

      return self.resolvePlayerPhysicsSimulatorAlt(playerPhysicsSimulator, index, alternateStateData2, enabled);
   }

    static boolean isStateDirect(WalkPathExecutor self) {
      int idx = 0;
      WalkPathModels.Sample sample = self.resolvePositionAlt(self.walkConfig.getSimPlayerState().getPosition());
      if (sample == null) {
         return false;
      } else {
         WalkPathModels.Sample sample2 = sample;
         if (self.compactCount > 40 || self.walkConfig.getWalkProgress().getPathIndex() > self.boundedCount) {
            self.normalizedCount = 0;
         }

         self.normalizedCount++;
         if (self.normalizedCount > 3) {
            self.normalizedCount = 0;
            return false;
         } else {
            self.boundedCount = self.walkConfig.getWalkProgress().getPathIndex();
            self.compactCount = 0;
            self.walkConfig.getWalkProgress().setPathIndex(Math.min(self.walkConfig.getWalkProgress().getPathIndex(), sample2.getIndex()));
            List itemsNow = self.walkConfig.getItemsNow();
            WalkProgress walkProgress = self.walkConfig.getWalkProgress();
            int index = 0;
            Iterator it = itemsNow.iterator();

            idx = -1;
            while (it.hasNext()) {
               Object obj = it.next();
               LookPoint lookPoint = (LookPoint)obj;
               if (lookPoint.getKeynodeIndex() >= self.walkConfig.getWalkProgress().getPathIndex()) {
                  idx = index;
                  break;
               }

               index++;
            }

            int index2 = idx;
            walkProgress.setLookIndex(RangesKt.coerceAtLeast(index2, 0));
            self.walkConfig.getSimPlayerState().setPrimaryPosition(self.walkConfig.getSimPlayerState().getPosition());
            self.applyEnabled(false);
            self.primaryText = "resynced after a server correction at " + self.walkConfig.getWalkProgress().getPathIndex();
            return true;
         }
      }
   }

    static boolean isCount(WalkPathExecutor self, int idx, int nextIndex, String str) {
      if (!self.filteredEnabled) {
         return false;
      } else {
         Iterable intRange = (Iterable)(new IntRange(idx, nextIndex));
         Collection list = new ArrayList();

         for (Object item : intRange) {
            int index = ((Number)item).intValue();
            if (self.resolvePosition(index) != null) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         if (list2.isEmpty()) {
            return false;
         } else {
            Iterable iterable = list2;
            int index2 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
            Map map = new LinkedHashMap(index2);

            for (Object item2 : iterable) {
               int index3 = ((Number)item2).intValue();
               Pair pair2 = TuplesKt.to(self.createKeyNode((KeyNode)self.walkConfig.getItems().get(index3)), 0);
               map.put(pair2.getFirst(), pair2.getSecond());
            }

            String text = "the walk to keynodes "
               + KotlinStdlib.joinToString(list2, null, null, null, 0, null, null, 63)
               + " off the look target ("
               + str
               + ")";
            if (self.resolvedEnabled) {
               if (self.internalNestedState == null) {
                  self.internalNestedState = new WalkPathModels.NamedEntry(idx, map, text);
               }

               return false;
            } else {
               self.lookupMap = MapsKt.plus(self.lookupMap, map);
               self.pendingQueue.clear();
               self.walkConfig.recordText("VIEW_YIELD " + text);
               return true;
            }
         }
      }
   }

    static WalkPathModels.PositionEntry resolvePlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathModels.PrimaryPositionEntry primaryPositionEntry, Vec3 vec) {
      double distance2 = primaryPositionEntry.getDistance();
      double horizDist = vec.horizontalDistance();
      if (!(distance2 > 1.0E-4)) {
         return null;
      } else {
         double value = Math.toDegrees(Math.atan2(-vec.x, vec.z));
         double value2 = !(horizDist > (double)2 * distance2) && !(Math.abs(horizDist - distance2) < 0.005) ? Math.toDegrees(Math.acos(horizDist / ((double)2 * distance2))) : 0.0;
         float yaw = primaryPositionEntry.getClientClass().getJump().getYaw();
         Object list;
         if (value2 == 0.0) {
            list = CollectionsKt.listOf(WalkPathExecutor.computeFactor(yaw, self, playerPhysicsSimulator, value));
         } else {
            WalkPathModels.PositionEntry[] positionEntrys = new WalkPathModels.PositionEntry[]{
               WalkPathExecutor.computeFactor(yaw, self, playerPhysicsSimulator, value + value2), WalkPathExecutor.computeFactor(yaw, self, playerPhysicsSimulator, value - value2)
            };
            list = CollectionsKt.listOf(positionEntrys);
         }

         List list2 = ((List) list);
         Iterable iterable = list2;
         Iterator it = iterable.iterator();

         list = null;
         while (it.hasNext()) {
            Object obj = it.next();
            WalkPathModels.PositionEntry positionEntry = (WalkPathModels.PositionEntry)obj;
            if (self.isPosition(playerPhysicsSimulator.getPosition().add(positionEntry.getPosition()))) {
               list = obj;
               break;
            }
         }

         Object positionEntry2 = (list);
         if ((WalkPathModels.PositionEntry)(list) == null) {
            positionEntry2 = CollectionsKt.first(list2);
         }

         return ((WalkPathModels.PositionEntry) positionEntry2);
      }
   }

    static WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathParkour parkour, Vec3 vec, WalkPathExecutor.Controls controls, float floatVal) {
      boolean flag = playerPhysicsSimulator.isPendingEnabled() || playerPhysicsSimulator.isInternalEnabled() && playerPhysicsSimulator.isStateInternal();
      Vec3 vec2 = vec.subtract(playerPhysicsSimulator.getPosition());
      double horizDist = vec2.horizontalDistance();
      Vec3 vec3 = parkour.getPrimaryStateValue() == WalkPathModels.Mode.BRAKE ? playerPhysicsSimulator.getSecondaryPosition().scale(-1.0) : vec2;
      float amount = vec3.horizontalDistanceSqr() < 1.0E-8 ? playerPhysicsSimulator.getFactorAlt() : (float)Math.toDegrees(Math.atan2(-vec3.x, vec3.z));
      float amount2 = Mth.wrapDegrees(amount + parkour.getFactor() - playerPhysicsSimulator.getFactorAlt());
      double value = Math.abs(amount2) < 30.0F ? 0.0 : (double)((float)Math.floor((double)((amount2 + 22.5F) / 45.0F))) * Math.PI / 4.0;
      int index = RangesKt.coerceIn(MathKt.roundToInt(Math.cos(value)), -1, 1);
      int index2 = -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(value)), -1, 1);
      double value2 = vec.y - playerPhysicsSimulator.getDistanceAlternate() - playerPhysicsSimulator.getSecondaryPosition().y * 4.0;

      int index3 = switch (parkour.getCount()) {
         case -1 -> value2 < -0.05 ? -1 : 0;
         case 0 -> 0;
         case 1 -> value2 > 0.05 ? 1 : 0;
         default -> value2 > 0.2 ? 1 : (value2 < -0.2 ? -1 : 0);
      };
      if (parkour.getPrimaryStateValue() == WalkPathModels.Mode.TRACK && self.enabled && !self.walkConfig.getComponent().getWalk().isNoRotations()) {
         boolean matched = flag && horizDist < 0.3;
         boolean matched2 = flag && index3 > 0 && vec2.y > 2.0 * horizDist;
         index = !matched2 && (!(Math.abs(amount2) <= 70.0F) || matched) ? 0 : 1;
         int index4 = amount2 > 0.0F ? -1 : 1;
         index2 = index != 1
               || matched
               || !(Math.abs(amount2) >= 30.0F) && (controls.getForward() != 1 || controls.getStrafe() != index4 || !(Math.abs(amount2) >= 20.0F))
            ? 0
            : index4;
      }

      if (parkour.getPrimaryStateValue() == WalkPathModels.Mode.COAST || parkour.getPrimaryStateValue() == WalkPathModels.Mode.BRAKE && vec3.horizontalDistanceSqr() < 1.0E-8) {
         index = 0;
         index2 = 0;
      }

      if (parkour.getPrimaryStateValue() == WalkPathModels.Mode.TRACK && !flag && horizDist < 0.2) {
         index = 1;
      }

      boolean matched3 = flag && index <= 0 && !playerPhysicsSimulator.isEnabled();
      boolean matched4 = index3 < 0 && !playerPhysicsSimulator.isEnabled() || matched3;
      boolean matched5 = matched4 && !self.isPlayerPhysicsSimulatorExtra(playerPhysicsSimulator, new WalkPathExecutor.Controls(index, index2, false, true, false, false, 52, null));
      boolean matched6 = index3 > 0 || matched3 && matched5 && index3 >= 0;
      boolean matched7 = self.internalEnabled && (index > 0 || flag && (playerPhysicsSimulator.isEnabled() || matched5));
      return new WalkPathExecutor.Controls(index, index2, matched6, matched5, matched7);
   }

    static boolean isStateCached(WalkPathExecutor self) {
      int idx = 0;
      self.processTarget();
      Vec3 position2 = self.walkConfig.getSimPlayerState().getPosition();
      ObjectRef objectRef = new ObjectRef();
      Integer intVal = self.secondaryClientClass.findBestRecoveryNode(position2, self.walkConfig.getWalkProgress().getPathIndex(), ((kotlin.jvm.functions.Function2) (number, vec) -> WalkPathExecutor.isPosition(position2, self, objectRef, KotlinReflectBridge.unboxInt(number), (Vec3) vec)));
      if (intVal == null) {
         return false;
      } else {
         int index = intVal;
         self.walkConfig.getWalkProgress().setPathIndex(index);
         self.secondaryClientClass = self.secondaryClientClass.withAnchor(position2, index, (Double)objectRef.element);
         self.alternateClientClass = PathLookController.copyWithDefaults(self.alternateClientClass, self.secondaryClientClass, null, null, null, 14, null);
         List itemsNow = self.walkConfig.getItemsNow();
         WalkProgress walkProgress = self.walkConfig.getWalkProgress();
         int index2 = 0;
         Iterator it = itemsNow.iterator();

         idx = -1;
         while (it.hasNext()) {
            Object obj = it.next();
            LookPoint lookPoint = (LookPoint)obj;
            if (lookPoint.getKeynodeIndex() >= index) {
               idx = index2;
               break;
            }

            index2++;
         }

         int index3 = idx;
         walkProgress.setLookIndex(RangesKt.coerceAtLeast(index3, 0));
         self.walkConfig.getSimPlayerState().setPrimaryPosition(position2);
         WalkPathExecutor.invokeWithDefaultsPrimary(self, false, 1, null);
         self.primaryText = "rejoined route at " + index;
         return true;
      }
   }

    static void resetState(WalkPathExecutor self, WalkPathCandidate candidate) {
      self.pendingQueue.clear();
      self.pendingQueue.addAll(candidate.getSteps());
      self.detailedCount = Math.max(self.resolveCountAlt(candidate) + 1, Math.min(candidate.getSteps().size(), 4));
      self.secondaryNestedState = candidate.getPolicy().isFallbackEnabled() && self.walkConfig.getSimPlayerState().isEnabled()
         ? WalkPathParkour.copyWithDefaults(
            candidate.getPolicy(),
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
         : candidate.getPolicy();
      self.fallbackEnabled = false;
      self.directNestedState = candidate.getFlight();
      self.secondaryStateValue = null;
   }

    static WalkPathModels.Sample resolvePositionAlt(WalkPathExecutor self, Vec3 vec) {
      Iterable primaryPendingQueue2 = (Iterable)self.primaryPendingQueue;
      Collection list = new ArrayList();

      for (Object item : primaryPendingQueue2) {
         WalkPathModels.Sample sample = (WalkPathModels.Sample)item;
         if (sample.getSource() == self.walkConfig.getWalkRouteComponent() && sample.getPosition().distanceToSqr(vec) <= 0.010000000000000002) {
            list.add(item);
         }
      }

      primaryPendingQueue2 = (List)list;
      Iterator it = primaryPendingQueue2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            WalkPathModels.Sample sample2 = (WalkPathModels.Sample)item2;
            double distSq = sample2.getPosition().distanceToSqr(vec);

            do {
               Object item3 = it.next();
               WalkPathModels.Sample sample3 = (WalkPathModels.Sample)item3;
               double distSq2 = sample3.getPosition().distanceToSqr(vec);
               if (Double.compare(distSq, distSq2) > 0) {
                  item2 = item3;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      return (WalkPathModels.Sample)obj;
   }

    static WalkPathModels.Route resolveTarget(WalkPathExecutor self) {
      PathResult walkRouteComponent = self.walkConfig.getWalkRouteComponent();
      PredictiveRoute secondaryClientClass2 = self.secondaryClientClass;
      int evaluatedTurnCount = self.secondaryClientClass.getEvaluatedTurnCount();
      PredictiveGoal primaryClientClass2 = self.primaryClientClass;
      WalkPathModels.PlanKey planKey = new WalkPathModels.PlanKey(self.walkConfig.getComponent());
      PathRotationSettings rotationSettings = self.walkConfig.getComponent().getWalk().getRotationSettings();
      Vec3 secondaryPosition2 = self.secondaryPosition;
      Map lookupMap2 = self.lookupMap;
      MovementInputDriver.Intent nestedState2 = self.nestedState;
      boolean enabled2 = self.enabled;
      boolean flag = self.enabled || self.internalCount <= 10;
      boolean internalEnabled2 = self.internalEnabled;
      Iterable activeEffects = MinecraftAccessor.getPlayer().getActiveEffects();
      Collection set = new HashSet();
      boolean matched = internalEnabled2;
      boolean matched2 = flag;
      boolean matched3 = enabled2;
      MovementInputDriver.Intent intent = nestedState2;
      Map map = lookupMap2;
      Vec3 vec = secondaryPosition2;
      Object rotationSettings2 = rotationSettings;
      WalkPathModels.PlanKey planKey2 = planKey;
      PredictiveGoal predictiveGoal = primaryClientClass2;
      int idx = evaluatedTurnCount;
      PredictiveRoute predictiveRoute = secondaryClientClass2;
      PathResult pathResult = walkRouteComponent;

      for (Object item : activeEffects) {
         MobEffectInstance mobEffectInstance = (MobEffectInstance)item;
         set.add(TuplesKt.to(mobEffectInstance.getEffect(), mobEffectInstance.getAmplifier()));
      }

      Set set2 = (Set)set;
      long activeLastTimestamp = PathfindingMapCache.INSTANCE.getActiveLastTimestamp();
      Set set3 = set2;
      return new WalkPathModels.Route(pathResult, predictiveRoute, idx, predictiveGoal, planKey2, rotationSettings2, vec, map, intent, matched3, matched2, matched, set3, activeLastTimestamp);
   }

    static boolean isPlayerPhysicsSimulatorResolved(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (!playerPhysicsSimulator.isEnabled()) {
         return false;
      } else {
         List items2 = self.walkConfig.getItems();
         boolean flag = false;
         for (int index = idx - 1; index <= idx + 1; index++) {
            KeyNode keyNode = (KeyNode)CollectionsKt.getOrNull(items2, index);
            if (keyNode != null
               && playerPhysicsSimulator.getDistanceAlternate() - keyNode.getY() > 0.6
               && keyNode.createPosition().subtract(playerPhysicsSimulator.getPosition()).horizontalDistance() < 1.5) {
               flag = true;
               break;
            }
         }

         return flag;
      }
   }

    static void processObjectRef(ObjectRef objectRef, AlternatePositionEntry alternatePositionEntry, ObjectRef objectRef2, ObjectRef objectRef3, ObjectRef objectRef4, int idx, WalkPathExecutor walkPathExecutor, int index, boolean flag, Vec3 vec, Integer intVal, WalkPathCandidate candidate) {
      if (candidate.getPolicy().getFallbackCount() >= 0
         && candidate.getProgress() > 0.025
         && WalkPathExecutor.isState(alternatePositionEntry, idx, walkPathExecutor, index, flag, candidate, (WalkPathCandidate)objectRef.element)) {
         objectRef.element = candidate;
      }

      if (alternatePositionEntry == null || candidate.getPolicy().getPrimaryCount() < 0 || WalkPathExecutor.hasState(alternatePositionEntry, vec, candidate)) {
         if (WalkPathExecutor.hasIndex(intVal, alternatePositionEntry, vec, candidate)) {
            if (candidate.getPolicy().getPrimaryCount() < 0 && !candidate.getPolicy().isFallbackEnabled()) {
               if (WalkPathExecutor.isState(alternatePositionEntry, idx, walkPathExecutor, index, flag, candidate, (WalkPathCandidate)objectRef3.element)) {
                  objectRef3.element = candidate;
               }
            } else if (WalkPathExecutor.isState(alternatePositionEntry, idx, walkPathExecutor, index, flag, candidate, (WalkPathCandidate)objectRef2.element)) {
               objectRef2.element = candidate;
            }
         }

         if (WalkPathExecutor.isState(alternatePositionEntry, idx, walkPathExecutor, index, flag, candidate, (WalkPathCandidate)objectRef4.element)) {
            objectRef4.element = candidate;
         }
      }
   }

    static boolean isCountAlt(WalkPathExecutor self, int idx, String str, Integer intVal) {
      if (!self.filteredEnabled) {
         return false;
      } else {
         RouteJump routeJump = self.resolveCountSecondary(idx);
         if (routeJump == null) {
            return false;
         } else {
            RouteJump routeJump2 = routeJump;
            int count2 = self.getCount(routeJump2);
            int index = intVal != null ? intVal : count2 - 1;
            if (index >= 0 && index < count2) {
               int landing = routeJump2.getLanding();
               String text = self.resolveLine(count2);
               String text2 = self.resolveLine(index);
               String text3 = text;
               int index2 = landing;
               String text4 = "the jump onto keynode " + index2 + " from " + text3 + " to " + text2 + " (" + str + ")";
               if (self.resolvedEnabled) {
                  if (self.internalNestedState == null) {
                     self.internalNestedState = new WalkPathModels.NamedEntry(routeJump2.getLaunch() - 1, MapsKt.mapOf(TuplesKt.to(self.createTarget(routeJump2.getJump()), index)), text4);
                  }

                  return false;
               } else {
                  self.lookupMap = MapsKt.plus(self.lookupMap, TuplesKt.to(self.createTarget(routeJump2.getJump()), index));
                  self.pendingQueue.clear();
                  self.walkConfig.recordText("VIEW_YIELD " + text4);
                  return true;
               }
            } else {
               return false;
            }
         }
      }
   }

    static boolean isPosition(WalkPathExecutor self, Vec3 vec) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         BlockPos pos = BlockPos.containing(vec.x, vec.y - 0.01, vec.z);
         VoxelShape collisionShape = level2.getBlockState(pos).getCollisionShape(level2, pos);
         if (!collisionShape.isEmpty() && !(Math.abs((double)pos.getY() + collisionShape.max(Axis.Y) - vec.y) > 0.02)) {
            boolean flag = true;
            for (int idx = 1; idx <= 2; idx++) {
               if (!level2.getBlockState(pos.above(idx)).getCollisionShape(level2, pos.above(idx)).isEmpty()) {
                  flag = false;
                  break;
               }
            }

            return flag;
         } else {
            return false;
         }
      }
   }

    static boolean hasPosition(WalkPathExecutor self, Vec3 vec, Vec3 vec2) {
      if (NativePathfinderBridge.INSTANCE.measureLineWalkCost(vec, vec2) != null) {
         if (!self.walkConfig.getComponent().hasSettingsNow()) {
            return true;
         }

         boolean flag = true;
         for (int idx = 0; idx <= 8; idx++) {
            if (!PathfindingEngine.Settings.canSettings(self.walkConfig.getComponent(), vec.lerp(vec2, (double)idx / (double)8), null, 2, null)) {
               flag = false;
               break;
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

    static boolean isPosition(WalkPathExecutor self, Vec3 vec, Vec3 vec2) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         int idx = RangesKt.coerceAtLeast((int)Math.ceil(vec.distanceTo(vec2) / 0.2), 1);
         boolean flag = true;
         for (int index = 0; index <= idx; index++) {
            Vec3 vec3 = vec.lerp(vec2, (double)index / (double)idx);
            AABB bounds = new AABB(vec3.x - 0.29, vec3.y + 0.1, vec3.z - 0.29, vec3.x + 0.29, vec3.y + 1.8, vec3.z + 0.29);
            AABB bounds2 = new AABB(vec3.x - 0.29, vec3.y - 0.1, vec3.z - 0.29, vec3.x + 0.29, vec3.y, vec3.z + 0.29);
            if (level2.getBlockCollisions(null, bounds).iterator().hasNext() || !level2.getBlockCollisions(null, bounds2).iterator().hasNext()) {
               flag = false;
               break;
            }
         }

         return flag;
      }
   }

    static WalkPathModels.StateData resolveWalkConfig(WalkPathExecutor self, WalkSessionContext walkSessionContext) {
      PlayerPhysicsSimulator playerPhysicsSimulator;
      List list;
      label21: {
         playerPhysicsSimulator = walkSessionContext.getSimPlayerState().getPositionPrimary();
         walkSessionContext.getPathWalker().resetTimestamp(System.nanoTime(), false);
         list = walkSessionContext.getItemsAlt();
         if (list != null) {
            list = CollectionsKt.toList(list);
            if (list != null) {
               break label21;
            }
         }

         list = CollectionsKt.emptyList();
      }

      List list2 = list;
      list = walkSessionContext.getItemsAlt();
      if (list != null) {
         list.clear();
      }

      WalkSessionContext walkSessionContext2 = self.resolveWalkConfigPrimary(walkSessionContext);
      walkSessionContext2.getPathWalker().processWalkPathExecutor(walkSessionContext.getPathWalker());
      WalkPathModels.StateData stateData = new WalkPathModels.StateData(playerPhysicsSimulator, walkSessionContext2, list2);
      stateData.setPrimaryItems(walkSessionContext.getPathWalker().secondaryItems);
      stateData.setStateValue(walkSessionContext.getPathWalker().alternateStateValue);
      stateData.setNestedState(walkSessionContext.getPathWalker().internalNestedState);
      walkSessionContext.getPathWalker().internalNestedState = null;
      stateData.setCount(walkSessionContext.getPathWalker().initialCount);
      return stateData;
   }

    static double getDistance(WalkPathExecutor self, Vec3 vec, PlayerPhysicsSimulator playerPhysicsSimulator) {
      Map primaryEntryMap2 = self.primaryEntryMap;
      Object obj = primaryEntryMap2.get(vec);
      Object item;
      if (obj == null) {
         AABB boundingBox = playerPhysicsSimulator.getBoundingBox();
         double value = vec.y + 0.5;
         AABB bounds = new AABB(
            vec.x - boundingBox.getXsize() / (double)2,
            value,
            vec.z - boundingBox.getZsize() / (double)2,
            vec.x + boundingBox.getXsize() / (double)2,
            vec.y + 7.0,
            vec.z + boundingBox.getZsize() / (double)2
         );
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

         for (VoxelShape getBlockCollision : MinecraftAccessor.getLevel().getBlockCollisions(null, bounds)) {
            double value2 = getBlockCollision.max(Axis.Y);
            if (value2 > value) {
               POSITIVE_INFINITY = Math.min(POSITIVE_INFINITY, value2);
            }
         }

         Double value3 = POSITIVE_INFINITY;
         primaryEntryMap2.put(vec, value3);
         item = value3;
      } else {
         item = obj;
      }

      return ((Number)item).doubleValue();
   }

    static boolean isPlayerPhysicsSimulatorAlternate(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary()) {
         PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
         new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(positionPrimary);
         int index = 0;
         index = idx;
         byte sizeDp = 12;

         for (int i = 0; i < sizeDp; i++) {
            if (positionPrimary.getSecondaryPosition().horizontalDistanceSqr() < 1.0E-6) {
               return false;
            }

            self.processPlayerPhysicsSimulator(positionPrimary);
            index = self.resolveCount(positionPrimary, index);
            if (!self.isPlayerPhysicsSimulatorAlt(positionPrimary, index)) {
               return true;
            }

            if (!positionPrimary.isEnabled()
               && !positionPrimary.isStateAlternate()
               && !positionPrimary.isStatePrimary()
               && positionPrimary.getDistanceAlternate() < playerPhysicsSimulator.getDistanceAlternate() - 0.6
               && self.secondaryClientClass.waypointAt(index).y > positionPrimary.getDistanceAlternate() + 0.5) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

    static boolean isPlayerPhysicsSimulatorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, int idx, boolean flag) {
      Vec3 vec2 = vec.subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
      double horizDist = vec2.horizontalDistance();
      if (horizDist < 1.0E-6) {
         return true;
      } else {
         Vec3 vec3 = vec2.scale(1.0 / horizDist);
         boolean isInternalEnabled = playerPhysicsSimulator.isInternalEnabled();
         double value = 0.0;
         value = playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0).dot(vec3)
            + 0.98 * (flag ? (isInternalEnabled ? playerPhysicsSimulator.getDistanceExtended() : playerPhysicsSimulator.getDistance()) : (isInternalEnabled ? 0.026 : 0.02));
         if (flag && isInternalEnabled) {
            value += 0.2;
         }

         double value2 = 0.98 * (isInternalEnabled ? 0.026 : 0.02);
         double value3 = 0.0;
         value3 = flag ? 0.546 : 0.91;
         double value4 = 0.0;

         for (int i = 0; i < idx; i++) {
            value4 += value;
            if (value4 >= horizDist) {
               return true;
            }

            value = value * value3 + value2;
            value3 = 0.91;
         }

         return false;
      }
   }

    static void processTarget(WalkPathExecutor self, PrimaryNamedEntry primaryNamedEntry, WalkSessionContext walkSessionContext) {
      boolean[] flags = walkSessionContext.getWalkRouteComponent().computeCornerCutMask();
      WalkSessionContext walkSessionContext2 = self.resolveWalkConfigPrimary(walkSessionContext);
      List list = CollectionsKt.emptyList();
      List list2 = CollectionsKt.emptyList();
      Integer intVal = null;

      try {
         while (!primaryNamedEntry.isPrimaryEnabled()) {
            primaryNamedEntry.applyCount(200);
            if (primaryNamedEntry.isPrimaryEnabled()) {
               break;
            }

            WalkPathModels.FallbackStateData state = new WalkPathFirstLine(self, primaryNamedEntry, walkSessionContext2, list, flags, list2, intVal).getState();
            if (state.isEnabled()) {
               break;
            }

            walkSessionContext2 = self.resolveWalkConfigPrimary(state.getWalkConfig());
            list = state.getItems();
            list2 = state.getPrimaryItems();
            intVal = state.getIndex();
         }
      } catch (WalkPathModels.Holder ex) {
      } catch (Exception ex2) {
         primaryNamedEntry.setText(ex2.toString());
      } finally {
         primaryNamedEntry.setNone(null);
         primaryNamedEntry.setSecondaryEnabled(true);
      }
   }

    static WalkPathCandidate resolveTarget(AlternatePositionEntry alternatePositionEntry, boolean flag, Double doubleVal, WalkPathExecutor walkPathExecutor, int idx, int index, ObjectRef objectRef, WalkPathParkour parkour, BooleanRef booleanRef, WalkPathParkour parkour2) {
      Double value = alternatePositionEntry != null
            && flag
            && Objects.equals(
               parkour2,
               new WalkPathParkour(WalkPathModels.PrimaryMode.WALK)
            )
         ? doubleVal
         : null;
      AlternatePositionEntry alternatePositionEntry2 = new AlternatePositionEntry(walkPathExecutor, parkour2, idx, parkour2.isDirectEnabled() ? Math.max(index, 20) : index, index);
      if (value != null) {
         objectRef.element = alternatePositionEntry2;
      }

      WalkPathCandidate candidate = walkPathExecutor.resolveTarget(alternatePositionEntry2, value);
      if (Objects.equals(parkour2, parkour)) {
         booleanRef.element = candidate == null && !alternatePositionEntry2.isCachedEnabled();
      }

      return candidate;
   }

    static int resolveCountAlt(WalkPathExecutor self, WalkPathCandidate candidate) {
      WalkPathParkour policy = candidate.getPolicy();
      if ((!policy.isResolvedEnabled() || policy.getPrimaryCount() < 0) && policy.getFallbackCount() < 0) {
         return 0;
      } else {
         boolean flag = false;
         Iterator it = candidate.getSteps().iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            WalkPathPlanStep planStep = (WalkPathPlanStep)it.next();
            PlayerPhysicsSimulator after = planStep.getAfter();
            if (after == null) {
               return 0;
            }

            PlayerPhysicsSimulator playerPhysicsSimulator = after;
            if (!policy.isFilteredEnabled() || index >= policy.getPrimaryCount()) {
               boolean matched = playerPhysicsSimulator.isEnabled() || playerPhysicsSimulator.isStatePrimary() || playerPhysicsSimulator.isStateAlternate();
               if (!matched) {
                  flag = true;
               } else if (flag) {
                  return playerPhysicsSimulator.isStatePrimary() ? 0 : index;
               }
            }
         }

         return 0;
      }
   }

    static void processTargetAlternate(WalkPathExecutor self) {
      PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
      int pathIndex = self.walkConfig.getWalkProgress().getPathIndex();
      if (self.isPlayerPhysicsSimulatorPrimary(simPlayerState) && pathIndex < CollectionsKt.getLastIndex(self.walkConfig.getItems()) && !self.walkConfig.getComponent().hasSettingsNow()) {
         int idx = Math.min(CollectionsKt.getLastIndex(self.walkConfig.getItems()), pathIndex + 64);
         if (self.resolvedCount != pathIndex || self.cachedCount <= pathIndex || self.cachedCount > idx) {
            self.resolvedCount = pathIndex;
            self.cachedCount = idx;
         }

         IntRef intRef = new IntRef();
         BooleanRef booleanRef = new BooleanRef();
         long val = System.nanoTime() + self.resolveTimestamp() / (long)4;
         int index = self.secondaryClientClass
            .findSprintChainEnd(pathIndex, true, self.primaryClientClass.getSupport() != null, self.cachedCount, ((kotlin.jvm.functions.Function2) (number, vec) -> WalkPathExecutor.isBooleanRef(booleanRef, intRef, val, simPlayerState, self, KotlinReflectBridge.unboxInt(number), (Vec3) vec)));
         if (index != pathIndex) {
            self.secondaryClientClass = PredictiveRoute.withAnchorDefault(self.secondaryClientClass, simPlayerState.getPosition(), index, null, 4, null);
            self.alternateClientClass = PathLookController.copyWithDefaults(self.alternateClientClass, self.secondaryClientClass, null, null, null, 14, null);
            self.walkConfig.getWalkProgress().setPathIndex(index);
            self.pendingQueue.clear();
            self.primaryStateValue = null;
            WalkSessionContext walkConfig2 = self.walkConfig;
            Vec3 position2 = simPlayerState.getPosition();
            Vec3 vec2 = self.secondaryClientClass.waypointAt(index);
            int element = intRef.element;
            Vec3 vec3 = vec2;
            Vec3 vec4 = position2;
            walkConfig2.recordText("SWIM_SHORTCUT from=" + pathIndex + " to=" + index + " position=" + vec4 + " target=" + vec3 + " sweeps=" + element);
         }
      }
   }

    static String resolveText(WalkPathCandidate candidate, AlternatePositionEntry alternatePositionEntry, Vec3 vec, Integer intVal, AlternatePositionEntry alternatePositionEntry2) {
      WalkPathCandidate secondaryStateValue2 = alternatePositionEntry2.getSecondaryStateValue();
      String str;
      if (alternatePositionEntry2.isCachedEnabled()) {
         str = "starved at tick " + alternatePositionEntry2.getExtendedCount();
      } else if (secondaryStateValue2 == null) {
         str = alternatePositionEntry2.getText();
         if (str == null) {
            str = "unknown";
         }

         str = "failed: " + str;
      } else {
         double score = secondaryStateValue2.getScore();
         double progress = secondaryStateValue2.getProgress();
         Vec3 end = ((WalkPathPlanStep)CollectionsKt.last(secondaryStateValue2.getSteps())).getEnd();
         boolean hasState = WalkPathExecutor.hasState(alternatePositionEntry, vec, secondaryStateValue2);
         boolean hasIndex = WalkPathExecutor.hasIndex(intVal, alternatePositionEntry, vec, secondaryStateValue2);
         String text = secondaryStateValue2 == candidate ? " chosen" : "";
         boolean flag = hasIndex;
         boolean matched = hasState;
         Vec3 vec2 = end;
         double value = progress;
         double value2 = score;
         str = "score=" + value2 + " progress=" + value + " end=" + vec2 + " crosses=" + matched + " completes=" + flag + text;
      }

      String text2 = str;
      return alternatePositionEntry2.getNestedState().formatText() + ": " + text2;
   }

    static boolean isWalkPathExecutorAlt(WalkPathExecutor walkPathExecutor, WalkPathCandidate candidate) {
      if (candidate.getEndIndex() == CollectionsKt.getLastIndex(walkPathExecutor.walkConfig.getItems())) {
         boolean flag;
         label32: {
            WalkPathPlanStep planStep = (WalkPathPlanStep)CollectionsKt.last(candidate.getSteps());
            if (planStep.getEndVelocity().horizontalDistanceSqr() < 4.0E-4) {
               PlayerPhysicsSimulator after = planStep.getAfter();
               if (after != null) {
                  PlayerPhysicsSimulator playerPhysicsSimulator = after;
                  flag = walkPathExecutor.primaryClientClass.isPlayerPhysicsSimulator(playerPhysicsSimulator, walkPathExecutor.walkConfig.getComponent().getThreshold());
               } else {
                  flag = false;
               }

               if (flag) {
                  flag = true;
                  break label32;
               }
            }

            flag = false;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

    static boolean isPosition(WalkPathExecutor self, Vec3 vec, int idx, int nextIndex) {
      Iterable intRange = (Iterable)(
         new IntRange(RangesKt.coerceAtLeast(idx, 0), RangesKt.coerceAtMost(nextIndex, CollectionsKt.getLastIndex(self.walkConfig.getItems())))
      );
      boolean flag = false;
      Iterator it = intRange.iterator();
      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         Vec3 vec2 = self.secondaryClientClass.waypointAt(index);
         if (!((KeyNode)self.walkConfig.getItems().get(index)).isLiquid()
            && Math.abs(vec2.y - vec.y) <= 0.65
            && vec2.subtract(vec).horizontalDistanceSqr() <= 1.5625) {
            flag = true;
            break;
         }
      }

      return flag;
   }

    static double getDistancePrimary(WalkPathExecutor self, Vec3 vec, PlayerPhysicsSimulator playerPhysicsSimulator) {
      Map entryMap2 = self.entryMap;
      Object obj = entryMap2.get(vec);
      Object item;
      if (obj == null) {
         AABB boundingBox = playerPhysicsSimulator.getBoundingBox();
         AABB bounds = new AABB(
            vec.x - boundingBox.getXsize() / (double)2,
            vec.y + 0.001,
            vec.z - boundingBox.getZsize() / (double)2,
            vec.x + boundingBox.getXsize() / (double)2,
            vec.y + boundingBox.getYsize() + 7.0,
            vec.z + boundingBox.getZsize() / (double)2
         );
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

         for (VoxelShape getBlockCollision : MinecraftAccessor.getLevel().getBlockCollisions(null, bounds)) {
            POSITIVE_INFINITY = Math.min(POSITIVE_INFINITY, getBlockCollision.min(Axis.Y));
         }

         Double value = POSITIVE_INFINITY - boundingBox.getYsize();
         entryMap2.put(vec, value);
         item = value;
      } else {
         item = obj;
      }

      return ((Number)item).doubleValue();
   }

    static boolean isState(AlternatePositionEntry alternatePositionEntry, int idx, WalkPathExecutor walkPathExecutor, int nextIndex, boolean flag, WalkPathCandidate candidate, WalkPathCandidate candidate2) {
      if (candidate2 == null) {
         return true;
      } else {
         double value;
         int index;
         label52: {
            value = Math.max(0.04, Math.abs(candidate2.getScore()) * 0.02);
            if (alternatePositionEntry == null && idx < CollectionsKt.getLastIndex(walkPathExecutor.walkConfig.getItems()) && !candidate2.isBlocked() && !candidate.getPolicy().isSecondaryEnabled()) {
               Integer releaseTick = candidate.getReleaseTick();
               index = releaseTick != null ? releaseTick : Integer.MAX_VALUE;
               Integer releaseTick2 = candidate2.getReleaseTick();
               if (index < (releaseTick2 != null ? releaseTick2 : Integer.MAX_VALUE)) {
                  index = 1;
                  break label52;
               }
            }

            index = 0;
         }

         boolean matched = (boolean)((index) != 0);
         double value2 = matched ? Math.max(value, Math.abs(candidate2.getScore()) / (double)nextIndex) : (flag ? Math.min(value, 0.1) : value);
         return candidate.getScore() > candidate2.getScore() + value2;
      }
   }

    static WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, Vec3 vec, boolean flag) {
      double distanceAlternate = playerPhysicsSimulator.getDistanceAlternate();
      double value = flag ? playerPhysicsSimulator.getDistanceFallback() : playerPhysicsSimulator.getSecondaryPosition().y;
      boolean matched = distanceAlternate >= vec.y;

      for (int i = 1; i < 81; i++) {
         distanceAlternate += value;
         if (distanceAlternate >= vec.y) {
            matched = true;
         } else if (value < 0.0) {
            return !matched && flag
               ? null
               : new WalkPathModels.SecondaryPositionEntry(
                  vec,
                  idx,
                  i,
                  idx == CollectionsKt.getLastIndex(self.walkConfig.getItems()),
                  ((KeyNode)self.walkConfig.getItems().get(idx)).isClimbable()
                     ? 10.111111111111114
                     : (idx == CollectionsKt.getLastIndex(self.walkConfig.getItems()) ? 2.2 : 0.0)
               );
         }

         value = (value - 0.08) * 0.98;
      }

      return null;
   }

    static boolean isPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, boolean flag, boolean enabled) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level.getBlockState(BlockPos.containing(playerPhysicsSimulator.getPosition())).is(Blocks.SCAFFOLDING)) {
         return vec.y < -0.25;
      } else if (!playerPhysicsSimulator.isEnabled() && !(playerPhysicsSimulator.getSecondaryPosition().y >= 0.0)) {
         if (vec.horizontalDistance() < 0.5) {
            if (flag && !(vec.y < -0.15)) {
               BlockPos pos = BlockPos.containing(
                  playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceAlternate() + vec.y - 0.5, playerPhysicsSimulator.getDistanceInternal()
               );
               return !level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP);
            } else {
               return false;
            }
         } else if (!enabled && !(Math.abs(vec.y) > 0.3)) {
            BlockPos pos2 = BlockPos.containing(
               playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceAlternate() + vec.y - 0.5, playerPhysicsSimulator.getDistanceInternal()
            );
            return !level.getBlockState(pos2).isFaceSturdy(level, pos2, Direction.UP);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

    static Pair computePair(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathModels.SecondaryPositionEntry secondaryPositionEntry, boolean flag, int idx, int index) {
      if (idx == 0 && index == 0) {
         return TuplesKt.to(0, 0);
      } else {
         double value = Math.toRadians((double)playerPhysicsSimulator.getFactorAlt());
         double value2 = flag ? 0.546 : 0.91;
         double value3 = Math.pow(0.91, (double)(secondaryPositionEntry.getPrimaryCount() - 1));
         double value4 = 1.0 + value2 * (1.0 - value3) / 0.08999999999999997 + value2 * value3 * secondaryPositionEntry.getDistance();
         boolean matched = playerPhysicsSimulator.isInternalEnabled() && idx > 0;
         double value5 = 0.98 * (flag ? (matched ? playerPhysicsSimulator.getDistanceExtended() : playerPhysicsSimulator.getDistance()) : (matched ? 0.026 : 0.02));
         double value6 = Math.hypot((double)idx, (double)index);
         Vec3 vec = playerPhysicsSimulator.getSecondaryPosition()
            .multiply(1.0, 0.0, 1.0)
            .add(
               ((double)index * Math.cos(value) - (double)idx * Math.sin(value)) / value6 * value5,
               0.0,
               ((double)idx * Math.cos(value) + (double)index * Math.sin(value)) / value6 * value5
            );
         if (flag && matched) {
            vec = vec.add(-Math.sin(value) * 0.2, 0.0, Math.cos(value) * 0.2);
         }

         Vec3 vec2 = secondaryPositionEntry.getPosition().subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
         return vec.scale(value4).subtract(vec2).dot(vec2) <= 0.0 && vec2.lengthSqr() > 1.0E-4 ? TuplesKt.to(idx, index) : TuplesKt.to(0, 0);
      }
   }

    static WalkPathModels.AlternateStateData resolvePlayerPhysicsSimulatorExtra(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, double doubleVal, boolean flag) {
      double distancePrimary = self.getDistancePrimary(self.secondaryClientClass.waypointAt(idx), playerPhysicsSimulator);
      double distanceAlternate = playerPhysicsSimulator.getDistanceAlternate();
      double value = flag ? playerPhysicsSimulator.getDistanceFallback() : playerPhysicsSimulator.getSecondaryPosition().y;
      boolean matched = distanceAlternate >= doubleVal;
      double value2 = distanceAlternate;

      for (int i = 1; i < 81; i++) {
         distanceAlternate += value;
         if (distanceAlternate > distancePrimary) {
            distanceAlternate = distancePrimary;
            value = 0.0;
         }

         value2 = Math.max(value2, distanceAlternate);
         if (distanceAlternate >= doubleVal) {
            matched = true;
         } else if (value < 0.0) {
            return matched ? new WalkPathModels.AlternateStateData(i, value2) : null;
         }

         value = (value - 0.08) * 0.98;
      }

      return null;
   }

    static boolean isItemsPrimary(List list, int idx) {
      boolean flag = false;
      for (Object obj : list) {
         RouteJump routeJump = (RouteJump)obj;
         if (routeJump.getLanding() == idx || routeJump.getLaunch() == idx) {
            flag = true;
            break;
         }
      }

      return flag;
   }

    static RouteJump resolveCountFallback(WalkPathExecutor self, int idx) {
      boolean flag = false;
      RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
      if (routeJump != null) {
         RouteJump routeJump2;
         label30: {
            routeJump2 = routeJump;
            if (routeJump2.getLaunch() == idx && self.isState(routeJump2)) {
               Vec3 vec = self.secondaryClientClass.horizontalSegmentDirection(idx);
               if ((vec != null ? vec.length() : 0.0) < 4.5) {
                  flag = true;
                  break label30;
               }
            }

            flag = false;
         }

         routeJump = flag ? routeJump2 : null;
      } else {
         routeJump = null;
      }

      return routeJump;
   }

    static boolean isState(WalkPathExecutor self, WalkPathPlanStep planStep, WalkPathPlanStep planStep2) {
      PlayerPhysicsSimulator after = planStep.getAfter();
      if (after == null) {
         return false;
      } else {
         PlayerPhysicsSimulator playerPhysicsSimulator = after;
         after = planStep2.getAfter();
         if (after == null) {
            return false;
         } else {
            PlayerPhysicsSimulator playerPhysicsSimulator2 = after;
            return playerPhysicsSimulator2.isEnabled()
               && !playerPhysicsSimulator2.isStatePrimary()
               && playerPhysicsSimulator2.isPrimaryEnabled()
               && Objects.equals(planStep2.getControls(), planStep.getControls())
               && Objects.equals(planStep2.getInputs(), planStep.getInputs())
               && playerPhysicsSimulator2.resolvePosition(playerPhysicsSimulator) == null
               && planStep2.getRotation().isMovementDriver(planStep.getRotation())
               && Objects.equals(planStep2.getRotation().getSecondaryNestedState(), planStep.getRotation().getSecondaryNestedState())
               && Objects.equals(planStep2.getRotation().getPrimaryNestedState(), planStep.getRotation().getPrimaryNestedState())
               && planStep2.getAttention().matchesState(planStep.getAttention());
         }
      }
   }

    static boolean isPlayerPhysicsSimulatorFallback(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      KeyNode keyNode = (KeyNode)self.walkConfig.getItems().get(idx);
      if ((playerPhysicsSimulator.isEnabled() || keyNode.isClimbable() && playerPhysicsSimulator.isStateAlternate()) && !playerPhysicsSimulator.isStatePrimary()) {
         Vec3 vec = self.secondaryClientClass.waypointAt(idx);
         if (keyNode.isClimbable() && playerPhysicsSimulator.isStateAlternate() && !playerPhysicsSimulator.isEnabled()) {
            double value = 0.5 + playerPhysicsSimulator.getBoundingBox().getXsize() / 2.0;
            return Math.abs(playerPhysicsSimulator.getDistanceSecondary() - vec.x) < value
               && Math.abs(playerPhysicsSimulator.getDistanceInternal() - vec.z) < value
               && Math.abs(playerPhysicsSimulator.getDistanceAlternate() - vec.y) <= 1.5;
         } else {
            BlockPos blockPos = playerPhysicsSimulator.getBlockPos();
            Integer orNull = (Integer)CollectionsKt.getOrNull(keyNode.getKey(), 0);
            int index = orNull != null ? orNull : (int)Math.floor(vec.x);
            orNull = (Integer)CollectionsKt.getOrNull(keyNode.getKey(), 2);
            int index2 = orNull != null ? orNull : (int)Math.floor(vec.z);
            boolean flag = blockPos != null
               ? blockPos.getX() == index && blockPos.getZ() == index2
               : (int)Math.floor(playerPhysicsSimulator.getDistanceSecondary()) == index && (int)Math.floor(playerPhysicsSimulator.getDistanceInternal()) == index2;
            return flag && Math.abs(playerPhysicsSimulator.getDistanceAlternate() - vec.y) <= 0.3;
         }
      } else {
         return false;
      }
   }

    static void processEnabled(WalkPathExecutor self, boolean flag, PlayerPhysicsSimulator playerPhysicsSimulator) {
      if (!self.resolvedEnabled && self.extendedNestedState == null && self.isStateFallback()) {
         WalkSessionContext walkSessionContext = new WalkSessionContext(
            playerPhysicsSimulator.getPositionPrimary(),
            self.walkConfig.getComponent(),
            self.walkConfig.getWalkRoute(),
            WalkProgress.copyWithDefaults(self.walkConfig.getWalkProgress(), 0, 0, null, 0L, 15, null),
            self
         );
         PrimaryNamedEntry primaryNamedEntry = new PrimaryNamedEntry(
            self.walkConfig.getWalkRouteComponent(),
            self.secondaryClientClass,
            new WalkPathModels.PlanKey(self.walkConfig.getComponent()),
            self.enabled,
            self.nestedState,
            PathfindingMapCache.INSTANCE.getActiveLastTimestamp(),
            flag ? System.nanoTime() + 400000000L : 0L
         );
         self.extendedNestedState = primaryNamedEntry;
         WalkPathExecutor.WalkPlannerExecutor.INSTANCE.resolveFuture(((kotlin.jvm.functions.Function0) () -> WalkPathExecutor.resolveWalkPathExecutor(self, primaryNamedEntry, walkSessionContext)));
      }
   }

    static ParkourJump resolveCountPrimary(WalkPathExecutor self, int idx) {
      if (idx >= CollectionsKt.getLastIndex(self.walkConfig.getItems())) {
         return null;
      } else {
         RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
         if (routeJump != null) {
            RouteJump routeJump2 = routeJump;
            routeJump = routeJump2.getLaunch() == idx ? routeJump2 : null;
            if (routeJump != null) {
               RouteJump routeJump3 = routeJump;
               ParkourJump jump = routeJump3.getJump();
               return (double)jump.getRunway() >= 0.25
                     && !((KeyNode)self.walkConfig.getItems().get(idx)).isClimbable()
                     && (self.isStatePrimary(routeJump3) || jump.getHops() > 0)
                  ? jump
                  : null;
            }
         }

         return null;
      }
   }

    static Vec3 resolvePosition(WalkPathExecutor self, int idx) {
      if (self.secondaryPosition == null) {
         return null;
      } else {
         Vec3 secondaryPosition2 = self.secondaryPosition;
         if (self.lookupMap.isEmpty()) {
            return secondaryPosition2;
         } else {
            return self.lookupMap
                     .get(
                        self.createKeyNode(
                           (KeyNode)self.walkConfig
                              .getItems()
                              .get(RangesKt.coerceIn((int)(idx), (kotlin.ranges.ClosedRange<Integer>)((ClosedRange)CollectionsKt.getIndices(self.walkConfig.getItems()))))
                        )
                     )
                  == null
               ? secondaryPosition2
               : null;
         }
      }
   }

    static MovementInputDriver.TickRotation resolveMovementDriver(WalkPathExecutor self, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2) {
      return movementInputDriver.resolvePlayerPhysicsSimulator(
         playerPhysicsSimulator,
         self.walkConfig.getComponent(),
         self.secondaryClientClass.waypointAt(idx),
         vec2,
         self.enabled,
         self.resolveMovementDriverPrimary(movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2)
      );
   }

    static boolean isBooleanRef(BooleanRef booleanRef, IntRef intRef, long longVal, PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor walkPathExecutor, int idx, Vec3 vec) {
      boolean flag;
      if (!booleanRef.element && intRef.element < 8 && System.nanoTime() < longVal) {
         if (playerPhysicsSimulator.getPosition().distanceToSqr(vec) > 1024.0) {
            flag = false;
         } else {
            int index = intRef.element++;
            boolean hasDirectLineOfWalk = NativePathfinderBridge.INSTANCE.hasDirectLineOfWalk(playerPhysicsSimulator.getPosition(), vec);
            booleanRef.element = System.nanoTime() >= longVal;
            flag = hasDirectLineOfWalk;
         }

         boolean matched = flag;
         walkPathExecutor.cachedCount = booleanRef.element ? idx : idx - 1;
         flag = matched;
      } else {
         flag = false;
      }

      return flag;
   }

    static List resolveItems(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      ArrayList list = new ArrayList();

      for (int i = 0; i < 130; i++) {
         boolean isEnabled = positionPrimary.isEnabled();
         new WalkPathExecutor.Controls(1, isEnabled, self.internalEnabled).applyPlayerPhysicsSimulator(positionPrimary);
         self.processPlayerPhysicsSimulator(positionPrimary);
         if (isEnabled && !positionPrimary.isEnabled()) {
            list.add(i);
         }

         if (positionPrimary.getDistanceAlternate() < playerPhysicsSimulator.getDistanceAlternate() - 0.6 || ((Number)self.computePair(positionPrimary, parkourJump).getFirst()).doubleValue() > 1.0) {
            break;
         }
      }

      Integer[] intVals = new Integer[]{(Integer)CollectionsKt.getOrNull(list, parkourJump.getHops()), (Integer)CollectionsKt.lastOrNull(list)};
      return CollectionsKt.distinct(CollectionsKt.listOfNotNull(intVals));
   }

    static void processTargetAlt(WalkPathExecutor self, WalkPathExecutor.CameraState cameraState, boolean flag) {
      if (!self.walkConfig.getSimPlayerState().isStatePrimary()
         && !self.walkConfig.getSimPlayerState().isPendingEnabled()
         && !self.walkConfig.getComponent().getWalk().isNoRotations()
         && cameraState.getRotation()
            .getSecondaryNestedState()
            .isFactor(self.walkConfig.getSimPlayerState().getFactorAlt(), self.walkConfig.getSimPlayerState().getPrimaryFactor(), MovementInputDriver.COMPANION.getFactorPrimary())) {
         MovementInputDriver movementDriver2 = cameraState.getRotation().getMovementDriver();
         movementDriver2.processTargetPrimary();
         if (flag) {
            movementDriver2.processTarget();
         }

         self.movementDriver = movementDriver2;
         self.alternateClientClass = PathLookController.copyWithDefaults(
            cameraState.getAttention(), self.secondaryClientClass, self.walkConfig.getItems(), self.walkConfig.getSimPlayerState(), null, 8, null
         );
         self.alternateNestedState = self.alternateClientClass.getActiveFlight();
      }
   }

    static boolean isPlayerPhysicsSimulatorCached(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary()) {
         Vec3 vec = self.secondaryClientClass.computeDropTarget(playerPhysicsSimulator.getPosition(), idx);
         boolean flag;
         if (vec == null) {
            flag = false;
         } else {
            Vec3 vec2 = vec;
            flag = playerPhysicsSimulator.getDistanceAlternate() > vec2.y + 1.25
               && vec2.subtract(playerPhysicsSimulator.getPosition()).horizontalDistance() <= Math.max(3.0, PredictiveRoute.COMPANION.estimateMoveSpeed(playerPhysicsSimulator) * 4.0);
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

    static boolean isStateSecondary(WalkPathExecutor self, RouteJump routeJump) {
      Object obj = null;
      obj = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(routeJump.getLaunch());
      byte sizeDp = 3;

      for (int i = 0; i < sizeDp; i++) {
         if (obj == null) {
            return false;
         }

         if (self.getCount((RouteJump)obj) != 0) {
            return self.isCountAlt(((RouteJump)(obj)).getLanding(), "no jump across the one after it", 0);
         }

         obj = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(((RouteJump)(obj)).getLaunch());
      }

      return false;
   }

    static WalkPathExecutor.Controls valueWithDefaults(WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathParkour parkour, Vec3 vec, WalkPathExecutor.Controls controls, float floatVal, int defaultMask, Object obj) {
      if ((defaultMask & 8) != 0) {
         vec = parkour.isPrimaryEnabled()
            ? walkPathExecutor.secondaryClientClass.waypointAt(idx)
            : walkPathExecutor.secondaryClientClass.computeDirectLookahead(playerPhysicsSimulator.getPosition(), idx, Math.max(2.0, playerPhysicsSimulator.getSecondaryPosition().length() * 8.0));
      }

      if ((defaultMask & 16) != 0) {
         controls = walkPathExecutor.stateValue;
      }

      if ((defaultMask & 32) != 0) {
         floatVal = walkPathExecutor.movementDriver.getNestedState().getYaw();
      }

      return walkPathExecutor.resolvePlayerPhysicsSimulatorAlt(playerPhysicsSimulator, idx, parkour, vec, controls, floatVal);
   }

    static boolean hasCountPrimary(WalkPathExecutor self, int idx) {
      if (self.resolvePosition(idx) != null) {
         RouteJump routeJump = self.resolveCountSecondary(idx);
         boolean flag;
         if (routeJump != null) {
            RouteJump routeJump2 = routeJump;
            flag = self.getCount(routeJump2) != 3;
         } else {
            flag = false;
         }

         if (!flag) {
            return true;
         }
      }

      return false;
   }
}
