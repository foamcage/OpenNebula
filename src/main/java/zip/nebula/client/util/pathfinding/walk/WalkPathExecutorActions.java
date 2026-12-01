package zip.nebula.client.util.pathfinding.walk;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

/** Extracted helper routines for {@link WalkPathExecutor}. */
final class WalkPathExecutorActions {
    private WalkPathExecutorActions() {}

    static MovementInputDriver.TickRotation invokeWithDefaults(WalkPathExecutor walkPathExecutor, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2, int nextIndex, Object obj) { return WalkPathExecutorSolver.invokeWithDefaults(walkPathExecutor, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2, nextIndex, obj); }

    static MovementInputDriver.Intent invokeWithDefaultsPrimary(WalkPathExecutor walkPathExecutor, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2, int nextIndex, Object obj) { return WalkPathExecutorSolver.invokeWithDefaultsPrimary(walkPathExecutor, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2, nextIndex, obj); }

    static Vec3 resolvePositionAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, RouteJump routeJump) {
      if (playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary() && !playerPhysicsSimulator.isStateAlternate()) {
         ParkourJump jump = routeJump.getJump();
         if (!self.isPlayerPhysicsSimulator(playerPhysicsSimulator, jump, !self.isStatePrimary(routeJump) && jump.getHops() <= 0 ? 2.0 : 4.5)) {
            return null;
         } else {
            double value = Math.toRadians((double)jump.getYaw());
            double value2 = ((Number)self.computePair(playerPhysicsSimulator, jump).getFirst()).doubleValue() + 1.5;
            return new Vec3(jump.getTakeoff().x - Math.sin(value) * value2, playerPhysicsSimulator.getDistanceAlternate(), jump.getTakeoff().z + Math.cos(value) * value2);
         }
      } else {
         return null;
      }
   }

    static void processObjectRef(ObjectRef objectRef, AlternatePositionEntry alternatePositionEntry, ObjectRef objectRef2, ObjectRef objectRef3, ObjectRef objectRef4, int idx, WalkPathExecutor walkPathExecutor, int index, boolean flag, Vec3 vec, Integer intVal, WalkPathCandidate candidate) { WalkPathExecutorSolver.processObjectRef(objectRef, alternatePositionEntry, objectRef2, objectRef3, objectRef4, idx, walkPathExecutor, index, flag, vec, intVal, candidate); }

    static boolean isPlayerPhysicsSimulatorExtra(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor.Controls controls) {
      if (controls.isSneak() && playerPhysicsSimulator.isStatePrimary() && !playerPhysicsSimulator.isEnabled()) {
         if (MinecraftAccessor.getLevel().noCollision(playerPhysicsSimulator.getBoundingBox().move(0.0, -0.6, 0.0))) {
            return false;
         } else {
            PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
            controls.applyPlayerPhysicsSimulator(positionPrimary);
            self.processPlayerPhysicsSimulator(positionPrimary);
            return positionPrimary.isAlternateEnabled();
         }
      } else {
         return false;
      }
   }

    static RouteJump resolveCountSecondary(WalkPathExecutor self, int idx) {
      RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
      if (routeJump == null) {
         routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
         if (routeJump != null) {
            RouteJump routeJump2 = routeJump;
            routeJump = routeJump2.getLaunch() == idx ? routeJump2 : null;
         } else {
            routeJump = null;
         }
      }

      return routeJump;
   }

    static void processWalkPathExecutor(WalkPathExecutor self, WalkPathExecutor walkPathExecutor) {
      self.count = walkPathExecutor.count;
      self.primaryCount = walkPathExecutor.primaryCount;
      self.secondaryCount = walkPathExecutor.secondaryCount;
      self.alternateCount = walkPathExecutor.alternateCount;
      self.text = walkPathExecutor.text;
      self.distance = walkPathExecutor.distance;
      self.primaryEnabled = walkPathExecutor.primaryEnabled;
      self.secondaryEnabled = walkPathExecutor.secondaryEnabled;
      self.pair = walkPathExecutor.pair;
      self.position = walkPathExecutor.position;
      self.primaryText = walkPathExecutor.primaryText;
   }

    static boolean isPlayerPhysicsSimulatorExtended(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (self.activeCount == idx && playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary() && !playerPhysicsSimulator.isStateAlternate()) {
         ParkourJump parkourJump = self.resolveCountPrimary(idx);
         if (parkourJump == null) {
            return false;
         } else {
            ParkourJump parkourJump2 = parkourJump;
            return self.isPlayerPhysicsSimulatorPrimary(playerPhysicsSimulator, parkourJump2);
         }
      } else {
         return false;
      }
   }

    static MovementInputDriver.TickRotation resolveMovementDriver(WalkPathExecutor self, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2) { return WalkPathExecutorSolver.resolveMovementDriver(self, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2); }

    static boolean isCount(WalkPathExecutor self, int idx) {
      if (idx >= CollectionsKt.getLastIndex(self.walkConfig.getItems())) {
         return false;
      } else {
         RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
         if (routeJump == null) {
            return false;
         } else {
            RouteJump routeJump2 = routeJump;
            return routeJump2.getLaunch() == idx && routeJump2.getJump().getRunway() == 0.0F && routeJump2.getJump().getSpeed() > 0.0F;
         }
      }
   }

    static MovementInputDriver.Intent resolveMovementDriverPrimary(WalkPathExecutor self, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2) { return WalkPathExecutorTasks.resolveMovementDriverPrimary(self, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2); }

    static boolean isState(WalkPathExecutor self, WalkPathExecutor.Controls controls, float floatVal, Vec3 vec) {
      if (controls.getForward() == 0 && controls.getStrafe() == 0) {
         return false;
      } else {
         double horizDist = vec.horizontalDistance();
         if (horizDist <= 0.1) {
            return false;
         } else {
            double value = Math.toRadians((double)floatVal + Math.toDegrees(Math.atan2(-((double)controls.getStrafe()), (double)controls.getForward())));
            return (-Math.sin(value) * vec.x + Math.cos(value) * vec.z) / horizDist < -0.3;
         }
      }
   }

    static int resolveCount(WalkPathExecutor self, int idx) {
      RouteJump routeJump = self.resolveCountSecondary(idx);
      int index;
      if (routeJump != null) {
         RouteJump routeJump2 = routeJump;
         index = self.getCount(routeJump2);
      } else {
         index = 0;
      }

      return index;
   }

    static boolean isStateFallback(WalkPathExecutor self) {
      return !self.walkConfig.isActive()
         && !self.secondaryEnabled
         && self.primaryStateValue == null
         && (
            self.walkConfig.getWalkProgress().getPathIndex() < CollectionsKt.getLastIndex(self.walkConfig.getItems())
               || !self.primaryClientClass.isPlayerPhysicsSimulator(self.walkConfig.getSimPlayerState(), self.walkConfig.getComponent().getThreshold())
         )
         && !self.walkConfig.getSimPlayerState().isStatePrimary()
         && !self.walkConfig.getSimPlayerState().getActiveEnabledComponent()
         && !self.directEnabled;
   }

    static Vec3 resolvePositionPrimary(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
      Vec3 vec;
      if (routeJump != null) {
         RouteJump routeJump2 = routeJump;
         vec = self.resolvePositionAlt(playerPhysicsSimulator, routeJump2);
      } else {
         vec = null;
      }

      return vec;
   }

    static void processTimestampAlt(WalkPathExecutor self, long longVal, boolean flag) {
      if (self.isStatePrimary()) {
         self.timestamp = System.nanoTime() - longVal;
      } else {
         if (!self.isStateAlternate()) {
            self.finalCount = 0;
            self.resetTimestamp(longVal, flag);
         }

         WalkPathExecutor.invokeWithDefaultsExtra(self, false, null, 3, null);
      }
   }

    static WalkPathCandidate resolveTarget(AlternatePositionEntry alternatePositionEntry, boolean flag, Double doubleVal, WalkPathExecutor walkPathExecutor, int idx, int index, ObjectRef objectRef, WalkPathParkour parkour, BooleanRef booleanRef, WalkPathParkour parkour2) { return WalkPathExecutorSolver.resolveTarget(alternatePositionEntry, flag, doubleVal, walkPathExecutor, idx, index, objectRef, parkour, booleanRef, parkour2); }

    static Set resolveItemSet(WalkPathExecutor self) {
      Iterable jumps = self.walkConfig.getWalkRouteComponent().getJumps();
      Collection set = new HashSet();

      for (Object item : jumps) {
         RouteJump routeJump = (RouteJump)item;
         set.add(routeJump.getLanding());
      }

      return (Set)set;
   }

    static RouteJump resolveCountAlternate(WalkPathExecutor self, int idx) {
      RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
      if (routeJump != null) {
         RouteJump routeJump2 = routeJump;
         routeJump = ((KeyNode)self.walkConfig.getItems().get(routeJump2.getLaunch())).isClimbable() ? routeJump2 : null;
      } else {
         routeJump = null;
      }

      return routeJump;
   }

    static WalkSessionContext resolveWalkConfigPrimary(WalkPathExecutor self, WalkSessionContext walkSessionContext) {
      WalkSessionContext walkSessionContext2 = new WalkSessionContext(
         walkSessionContext.getSimPlayerState().getPositionPrimary(),
         walkSessionContext.getComponent(),
         walkSessionContext.getWalkRoute(),
         WalkProgress.copyWithDefaults(walkSessionContext.getWalkProgress(), 0, 0, null, 0L, 15, null),
         walkSessionContext.getPathWalker()
      );
      walkSessionContext2.setTargetPosition(walkSessionContext.getTargetPosition());
      return walkSessionContext2;
   }

    static void processPlayerPhysicsSimulatorPrimary(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (self.activeCount != idx && playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary() && !playerPhysicsSimulator.isStateAlternate()) {
         ParkourJump parkourJump = self.resolveCountPrimary(idx);
         if (parkourJump != null) {
            ParkourJump parkourJump2 = parkourJump;
            if (self.isPlayerPhysicsSimulatorPrimary(playerPhysicsSimulator, parkourJump2) && self.isPlayerPhysicsSimulatorAlternateAlt(playerPhysicsSimulator, parkourJump2)) {
               self.activeCount = idx;
            }
         }
      }
   }

    static void invokeWithDefaultsExtra(WalkPathExecutor walkPathExecutor, boolean flag, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      if ((idx & 2) != 0) {
         playerPhysicsSimulator = walkPathExecutor.walkConfig.getSimPlayerState();
      }

      walkPathExecutor.processEnabled(flag, playerPhysicsSimulator);
   }

    static int resolveCount(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      int index = self.secondaryClientClass.advanceNodeIndex(playerPhysicsSimulator, idx, self.walkConfig.getComponent().getThreshold());
      if (index < CollectionsKt.getLastIndex(self.walkConfig.getItems())
         && self.walkConfig.getWalkRouteComponent().findJumpEndingAt(index) != null
         && self.isPlayerPhysicsSimulatorFallback(playerPhysicsSimulator, index)) {
         return index + 1;
      } else {
         return self.isPlayerPhysicsSimulatorExtended(playerPhysicsSimulator, index) ? index + 1 : index;
      }
   }

    static Float resolveFactor(WalkPathExecutor self, RouteJump routeJump, Vec3 vec) {
      Vec3 vec2 = routeJump.getJump().getLandingFeet().subtract(vec);
      if (vec2.horizontalDistanceSqr() < 1.0) {
         return null;
      } else {
         Float amount = (float)Math.toDegrees(Math.atan2(-vec2.x, vec2.z));
         float amount2 = amount.floatValue();
         return Math.abs(Mth.wrapDegrees(amount2 - routeJump.getJump().getYaw())) <= 30.0F ? amount : null;
      }
   }

    static boolean isPlayerPhysicsSimulatorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (Math.abs(playerPhysicsSimulator.getDistanceSecondary()) <= Double.MAX_VALUE
         && Math.abs(playerPhysicsSimulator.getDistanceAlternate()) <= Double.MAX_VALUE
         && Math.abs(playerPhysicsSimulator.getDistanceInternal()) <= Double.MAX_VALUE) {
         return (self.walkConfig.getComponent().dispatchPosition(playerPhysicsSimulator.getPosition(), self.walkConfig.getSimPlayerState().getPosition())) && (playerPhysicsSimulator.isStatePrimary() || playerPhysicsSimulator.isStateAlternate() || !(playerPhysicsSimulator.getDistanceAlternate() < self.secondaryClientClass.heightAboveSegmentFloor(playerPhysicsSimulator.getPosition(), idx) - 0.75));
      } else {
         return false;
      }
   }

    static void processTimestamp(WalkPathExecutor self, long longVal, long longVal2, int idx, long longVal3) {
      long nowNanos = System.nanoTime();
      self.timestamp = nowNanos - longVal;
      if (idx > 0) {
         self.secondaryDistance = self.secondaryDistance + ((double)RangesKt.coerceAtLeast(nowNanos - longVal2 - longVal3, 0L) - self.secondaryDistance) * 0.25;
         self.alternateDistance = self.alternateDistance + ((double)idx - self.alternateDistance) * 0.25;
         self.primaryDistance = self.secondaryDistance / self.alternateDistance;
      }
   }

    static boolean isPlayerPhysicsSimulatorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, float floatVal) {
      return !playerPhysicsSimulator.isStatePrimary()
         && playerPhysicsSimulator.isEnabled()
         && playerPhysicsSimulator.getSecondaryPosition().horizontalDistanceSqr() < 0.0036
         && !self.walkConfig.getComponent().getWalk().isNoRotations()
         && !self.hasCount(idx)
         && (self.enabled || self.internalCount <= 10)
         && Math.abs(Mth.wrapDegrees(floatVal - playerPhysicsSimulator.getFactorAlt())) > 60.0F;
   }

    static void resetEnabled(WalkPathExecutor self, boolean enabled2) {
      if (self.enabled != enabled2) {
         self.pendingQueue.clear();
         self.primaryStateValue = null;
         WalkPathExecutor.invokeWithDefaultsAlt(self, null, 1, null);
      }

      self.enabled = enabled2;
   }

    static void resetIntent(WalkPathExecutor self, MovementInputDriver.Intent nestedState2) {
      if (!Objects.equals(self.nestedState, nestedState2)) {
         self.pendingQueue.clear();
         self.primaryStateValue = null;
         WalkPathExecutor.invokeWithDefaultsAlt(self, null, 1, null);
      }

      self.nestedState = nestedState2;
   }

    static String resolveLine(WalkPathExecutor self, int idx) {
      return switch (idx) {
         case 1 -> "line";
         case 2 -> "straight";
         case 3 -> "look target";
         default -> "rule";
      };
   }

    static boolean isPlayerPhysicsSimulatorFiltered(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      return idx == CollectionsKt.getLastIndex(self.walkConfig.getItems())
         && (
            self.secondaryClientClass.hasPassedFinalWaypoint(playerPhysicsSimulator.getPosition())
               || playerPhysicsSimulator.getPosition().distanceTo(self.primaryClientClass.getPosition())
                  < Math.max(1.0, Math.max(self.walkConfig.getComponent().getThreshold() * 2.0, playerPhysicsSimulator.getSecondaryPosition().length() * 4.0))
         );
   }

    static boolean isPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) {
      Pair pair2 = self.computePair(playerPhysicsSimulator, parkourJump);
      double value = ((Number)pair2.component1()).doubleValue();
      double value2 = ((Number)pair2.component2()).doubleValue();
      double horizDist = parkourJump.getLandingFeet().subtract(parkourJump.getTakeoff()).horizontalDistance();
      return value > -0.5 && value < horizDist + 0.5 && value2 < 1.0;
   }

    static WalkPathCandidate invokeWithDefaults(WalkPathExecutor walkPathExecutor, AlternatePositionEntry alternatePositionEntry, Double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = null;
      }

      return walkPathExecutor.resolveTarget(alternatePositionEntry, doubleVal);
   }

    static boolean invokeWithDefaults(WalkPathExecutor walkPathExecutor, int idx, String str, Integer intVal, int defaultMask, Object obj) {
      if ((defaultMask & 4) != 0) {
         intVal = null;
      }

      return walkPathExecutor.isCountAlt(idx, str, intVal);
   }

    static Float invokeWithDefaultsAlt(WalkPathExecutor walkPathExecutor, RouteJump routeJump, Vec3 vec, int idx, int defaultMask, Object obj) {
      if ((defaultMask & 4) != 0) {
         idx = 0;
      }

      return walkPathExecutor.resolveFactorAlt(routeJump, vec, idx);
   }

    static boolean invokeWithDefaults(WalkPathExecutor walkPathExecutor, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      return walkPathExecutor.isEnabled(flag);
   }

    static WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulatorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathModels.AlternateStateData alternateStateData, boolean flag) {
      double value = flag
         ? (playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() + 0.2 + 0.98 * playerPhysicsSimulator.getDistanceExtended()) * (double)alternateStateData.getCount() + 1.0
         : Double.POSITIVE_INFINITY;
      Vec3 vec2 = self.secondaryClientClass.sampleLookaheadPoint(idx, flag, value, ((kotlin.jvm.functions.Function1) vec -> WalkPathExecutor.isWalkPathExecutor(self, playerPhysicsSimulator, alternateStateData, (Vec3) vec)));
      return new WalkPathModels.SecondaryPositionEntry(vec2, idx, alternateStateData.getCount(), Objects.equals(vec2, self.secondaryClientClass.waypointAt(CollectionsKt.getLastIndex(self.walkConfig.getItems()))));
   }

    static void invokeWithDefaultsAlt(WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, int idx, Object obj) {
      if ((idx & 2) != 0) {
         movementInputDriver = walkPathExecutor.movementDriver;
      }

      walkPathExecutor.processPlayerPhysicsSimulatorAlt(playerPhysicsSimulator, movementInputDriver);
   }

    static void invokeWithDefaultsAlt(WalkPathExecutor walkPathExecutor, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = null;
      }

      walkPathExecutor.resetText(str);
   }

    static Float invokeWithDefaultsExtra(WalkPathExecutor walkPathExecutor, int idx, int index, int nextIndex, int defaultMask, Object obj) {
      if ((defaultMask & 4) != 0) {
         nextIndex = 0;
      }

      return walkPathExecutor.resolveFactor(idx, index, nextIndex);
   }

    static void invokeWithDefaultsPrimary(WalkPathExecutor walkPathExecutor, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      walkPathExecutor.applyEnabled(flag);
   }

    static boolean isPlayerPhysicsSimulatorInternal(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      return !playerPhysicsSimulator.isEnabled()
         && !playerPhysicsSimulator.isStatePrimary()
         && self.secondaryClientClass.requiresWaterAscent(playerPhysicsSimulator, idx)
         && !self.secondaryClientClass.isWaterClimbTransition(idx)
         && self.secondaryClientClass.waypointAt(idx).subtract(playerPhysicsSimulator.getPosition()).horizontalDistance() >= 0.5;
   }

    static MovementInputDriver.Intent valueWithDefaults(MovementInputDriver.Intent intent, float floatVal, int idx, float factor, int defaultMask, Object obj) {
      if ((defaultMask & 8) != 0) {
         factor = 2.0F;
      }

      return WalkPathExecutor.computeIntent(intent, floatVal, idx, factor);
   }

    static WalkPathModels.PositionEntry computeFactor(float floatVal, WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal) {
      int idx = Math.floorMod((int)Math.floor((Mth.wrapDegrees(doubleVal - (double)floatVal) + 22.5) / 45.0), 8);
      double value = (double)idx * Math.PI / (double)4;
      float amount = floatVal + (float)Mth.wrapDegrees(doubleVal - Math.toDegrees(value) - (double)floatVal);
      WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(MathKt.roundToInt(Math.cos(value)), -MathKt.roundToInt(Math.sin(value)));
      return new WalkPathModels.PositionEntry(amount, controls, walkPathExecutor.resolvePosition(playerPhysicsSimulator, amount, controls));
   }

    static boolean isPlayerPhysicsSimulatorAlternateAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) {
      double value = Math.toRadians((double)parkourJump.getYaw());
      double value2 = RangesKt.coerceAtMost(((Number)self.computePair(playerPhysicsSimulator, parkourJump).getFirst()).doubleValue() + 1.5, 0.0);
      return self.isPosition(
         playerPhysicsSimulator.getPosition(), new Vec3(parkourJump.getTakeoff().x - Math.sin(value) * value2, playerPhysicsSimulator.getDistanceAlternate(), parkourJump.getTakeoff().z + Math.cos(value) * value2)
      );
   }

    static boolean isPlayerPhysicsSimulatorPrimary(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) {
      Pair pair2 = self.computePair(playerPhysicsSimulator, parkourJump);
      double value = ((Number)pair2.component1()).doubleValue();
      double value2 = ((Number)pair2.component2()).doubleValue();
      return value2 < 1.0 && value > -((double)parkourJump.getRunway() + 4.5) && value < 0.0;
   }

    static boolean isPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump, double doubleVal) {
      Pair pair2 = self.computePair(playerPhysicsSimulator, parkourJump);
      double value = ((Number)pair2.component1()).doubleValue();
      double value2 = ((Number)pair2.component2()).doubleValue();
      return value2 < 1.2 && value > -((double)parkourJump.getRunway() + doubleVal) && value < 0.5;
   }

    static boolean isState(WalkPathExecutor self, RouteJump routeJump) {
      return routeJump.getJump().getTurn() == 0.0F
         && routeJump.getJump().getHops() == 0
         && !self.isStatePrimary(routeJump)
         && (routeJump.getJump().getRunway() != 0.0F || !(routeJump.getJump().getSpeed() > 0.0F));
   }

    static Pair computePair(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) {
      double value = Math.toRadians((double)parkourJump.getYaw());
      Vec3 vec = playerPhysicsSimulator.getPosition().subtract(parkourJump.getTakeoff());
      double value2 = -Math.sin(value) * vec.x + Math.cos(value) * vec.z;
      return TuplesKt.to(value2, Math.abs(vec.x * Math.cos(value) + vec.z * Math.sin(value)));
   }

    static boolean isStateInternal(WalkPathExecutor self) {
      return !self.walkConfig.getSimPlayerState().isEnabled()
         && !self.walkConfig.getSimPlayerState().isStatePrimary()
         && !self.walkConfig.getSimPlayerState().isStateAlternate()
         && self.walkConfig.getWalkRouteComponent().findJumpEndingAt(self.walkConfig.getWalkProgress().getPathIndex()) != null;
   }

    static boolean isStateAlt(WalkPathExecutor self, ParkourJump parkourJump, int idx) {
      return self.isStateAlt(parkourJump)
         && !self.isCount(idx)
         && !((KeyNode)self.walkConfig.getItems().get(idx)).isClimbable()
         && !((KeyNode)self.walkConfig.getItems().get(idx)).isLiquidlike();
   }

    static void processPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator) {
      long nowNanos = System.nanoTime();
      playerPhysicsSimulator.processTargetExtended();
      self.fallbackDistance = self.fallbackDistance + ((double)(System.nanoTime() - nowNanos) - self.fallbackDistance) * 0.25;
      int idx = self.count++;
   }
}
