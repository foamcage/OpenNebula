package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

/** Extracted helper routines for {@link WalkPathExecutor}. */
final class WalkPathExecutorSteps {
    private WalkPathExecutorSteps() {}

    static boolean isPosition(Vec3 vec, WalkPathExecutor walkPathExecutor, ObjectRef objectRef, int idx, Vec3 vec2) {
      if (vec.distanceToSqr(vec2) <= 1024.0) {
         boolean flag;
         if (((KeyNode)walkPathExecutor.walkConfig.getItems().get(idx)).isLiquid()) {
            flag = NativePathfinderBridge.INSTANCE.hasDirectLineOfWalk(vec, vec2);
         } else {
            objectRef.element = NativePathfinderBridge.INSTANCE.measureLineWalkCost(vec, vec2);
            flag = objectRef.element != null;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

    static Float resolveFactorAlt(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, RouteJump routeJump) {
      Vec3 vec = self.resolvePositionAlt(playerPhysicsSimulator, routeJump);
      if (vec != null) {
         vec = vec.subtract(playerPhysicsSimulator.getPosition());
         if (vec != null) {
            Vec3 vec2 = vec;
            ParkourJump jump = routeJump.getJump();
            if (jump.getRunway() == 0.0F && jump.getSpeed() > 0.0F) {
               return jump.getYaw();
            }

            return (float)Math.toDegrees(Math.atan2(-vec2.x, vec2.z));
         }
      }

      return null;
   }

    static String resolveText(WalkPathExecutor self, PrimaryNamedEntry primaryNamedEntry) {
      long activeLastTimestamp = PathfindingMapCache.INSTANCE.getActiveLastTimestamp();
      if (activeLastTimestamp == primaryNamedEntry.getTimestamp()) {
         return null;
      } else {
         for (WalkPathModels.StateData stateData : ((Iterable<WalkPathModels.StateData>)(primaryNamedEntry.getItems()))) {
            AABB bounds = stateData.getPosition().getBoundingBox().minmax(stateData.getWalkConfig().getSimPlayerState().getBoundingBox()).inflate(1.0);
            String str = PathfindingMapCache.INSTANCE.formatForgotten(primaryNamedEntry.getTimestamp(), bounds);
            if (str != null) {
               return str;
            }
         }

         primaryNamedEntry.setTimestamp(activeLastTimestamp);
         return null;
      }
   }

    static boolean isPlayerPhysicsSimulatorExtra(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, int idx) {
      double value = 0.0;
      value = playerPhysicsSimulator.getDistanceAlternate();
      double value2 = 0.0;
      value2 = playerPhysicsSimulator.getSecondaryPosition().y;

      for (int i = 0; i < idx; i++) {
         value += value2;
         if (value <= doubleVal) {
            return true;
         }

         value2 = (value2 - 0.08) * 0.98;
      }

      return false;
   }

    static boolean isPlayerPhysicsSimulatorChecked(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (idx == CollectionsKt.getLastIndex(self.walkConfig.getItems())
         && playerPhysicsSimulator.isEnabled()
         && !playerPhysicsSimulator.isStatePrimary()
         && !self.secondaryClientClass.requiresWaterAscent(playerPhysicsSimulator, idx)) {
         double value = 2.156 * playerPhysicsSimulator.getDistance();
         double threshold = self.walkConfig.getComponent().getThreshold();
         if (value <= threshold) {
            return false;
         } else {
            Vec3 vec = self.secondaryClientClass.waypointAt(idx).subtract(playerPhysicsSimulator.getPosition()).subtract(playerPhysicsSimulator.getSecondaryPosition().scale(2.2));
            return vec.horizontalDistance() < value + threshold;
         }
      } else {
         return false;
      }
   }

    static boolean isPlayerPhysicsSimulatorSecondary(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (self.isPlayerPhysicsSimulatorDirect(playerPhysicsSimulator, idx)) {
         return true;
      } else {
         double horizDist = self.secondaryClientClass.waypointAt(idx).subtract(playerPhysicsSimulator.getPosition()).horizontalDistance();

         boolean flag = switch (self.walkConfig.getComponent().getWalk().getSneakPolicy()) {
            case ALWAYS -> true;
            case NEAR_END -> idx == CollectionsKt.getLastIndex(self.walkConfig.getItems())
            && horizDist < Math.max(2.0, self.walkConfig.getComponent().getWalk().getNearEndSneakDistance());
            case NEAR_KEY_NODES -> horizDist < 2.0;
            default -> false;
         };
         return flag && !self.isPlayerPhysicsSimulatorResolved(playerPhysicsSimulator, idx);
      }
   }

    static Float resolveFactorAlt(WalkPathExecutor self, RouteJump routeJump, Vec3 vec, int idx) {
      double horizDist = routeJump.getJump().getLandingFeet().subtract(routeJump.getJump().getTakeoff()).horizontalDistance();
      if (horizDist < 1.75 && idx < 2) {
         Float amount = self.resolveFactor(routeJump.getLanding(), self.resolveCount(routeJump.getLanding() + 1), idx + 1);
         if (amount != null) {
            float amount2 = amount.floatValue();
            Float amount3 = Math.abs(Mth.wrapDegrees(amount2 - routeJump.getJump().getYaw())) <= 60.0F ? amount : null;
            if (amount3 != null) {
               amount2 = amount3.floatValue();
               return amount2;
            }
         }
      }

      return self.resolveFactor(routeJump, vec);
   }

    static boolean hasState(AlternatePositionEntry alternatePositionEntry, Vec3 vec, WalkPathCandidate candidate) {
      if (alternatePositionEntry != null && candidate.getEndIndex() <= alternatePositionEntry.getFallbackCount()) {
         Vec3 end = ((WalkPathPlanStep)CollectionsKt.last(candidate.getSteps())).getEnd();
         Vec3 vec2 = end.subtract(alternatePositionEntry.getPosition().getPosition());
         if (vec == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         }

         if (!(vec2.dot(vec) > 0.025) && (!candidate.isClimbing() || !(end.y > alternatePositionEntry.getPosition().getDistanceAlternate() + 0.5))) {
            return false;
         }
      }

      return true;
   }

    static void applyMovementDriver(WalkPathExecutor self, MovementInputDriver movementInputDriver) {
      if (!self.walkConfig.getComponent().getWalk().isNoRotations()) {
         MovementInputDriver movementDriver2 = movementInputDriver.getMovementDriver();
         movementDriver2.processTargetPrimary();
         boolean flag = Math.abs(Mth.wrapDegrees(self.walkConfig.getSimPlayerState().getFactorAlt() - movementDriver2.getFallbackFactor())) <= 0.01F
            && Math.abs(self.walkConfig.getSimPlayerState().getPrimaryFactor() - movementDriver2.getExtendedFactor()) <= 0.01F;
         boolean matched = movementDriver2.getSecondaryNestedState().isActive()
            && movementDriver2.getSecondaryNestedState()
               .isFactor(self.walkConfig.getSimPlayerState().getFactorAlt(), self.walkConfig.getSimPlayerState().getPrimaryFactor(), MovementInputDriver.COMPANION.getFactorPrimary());
         if (!flag && !matched) {
            movementDriver2.processFactor(self.walkConfig.getSimPlayerState().getFactorAlt(), self.walkConfig.getSimPlayerState().getPrimaryFactor());
         }

         self.movementDriver = movementDriver2;
      }
   }

    static boolean isPlayerPhysicsSimulatorDirect(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      List items2 = self.walkConfig.getItems();
      if (WalkPathExecutor.isItems(items2, idx)) {
         return true;
      } else {
         KeyNode orNull = (KeyNode)CollectionsKt.getOrNull(items2, idx);
         if (orNull == null) {
            return false;
         } else {
            KeyNode keyNode = orNull;
            return WalkPathExecutor.isItems(items2, idx + 1)
               && keyNode.createPosition().subtract(playerPhysicsSimulator.getPosition()).horizontalDistance() < 1.2
               && playerPhysicsSimulator.getDistanceAlternate() - keyNode.getY() <= 0.6;
         }
      }
   }

    static Vec3 resolvePosition(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, float floatVal, WalkPathExecutor.Controls controls) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      positionPrimary.setSecondaryPosition(new Vec3(0.0, positionPrimary.getSecondaryPosition().y, 0.0));
      positionPrimary.setFactor(floatVal);
      WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, true, false, false, 55, null).applyPlayerPhysicsSimulator(positionPrimary);
      self.processPlayerPhysicsSimulator(positionPrimary);
      WalkPathExecutor.Controls controls2 = new WalkPathExecutor.Controls(true);

      for (int i = 0; i < 30 && !(positionPrimary.getSecondaryPosition().horizontalDistanceSqr() <= 1.0E-6); i++) {
         controls2.applyPlayerPhysicsSimulator(positionPrimary);
         self.processPlayerPhysicsSimulator(positionPrimary);
      }

      return positionPrimary.getPosition().subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
   }

    static Vec3 resolvePosition(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      if (playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary() && !playerPhysicsSimulator.isStateAlternate() && self.secondaryStateValue == null) {
         RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
         if (routeJump == null) {
            return null;
         } else {
            RouteJump routeJump2 = routeJump;
            return self.isState(routeJump2) && WalkPathExecutor.invokeWithDefaultsAlt(self, routeJump2, playerPhysicsSimulator.getPosition(), 0, 4, null) != null
               ? new Vec3(routeJump2.getJump().getLandingFeet().x, playerPhysicsSimulator.getDistanceAlternate(), routeJump2.getJump().getLandingFeet().z)
               : null;
         }
      } else {
         return null;
      }
   }

    static void invokeWithDefaults(WalkPathExecutor walkPathExecutor, long longVal, long longVal2, int idx, long longVal3, int defaultMask, Object obj) {
      if ((defaultMask & 2) != 0) {
         longVal2 = longVal;
      }

      if ((defaultMask & 4) != 0) {
         idx = walkPathExecutor.count;
      }

      if ((defaultMask & 8) != 0) {
         longVal3 = 0L;
      }

      walkPathExecutor.processTimestamp(longVal, longVal2, idx, longVal3);
   }

    static Vec3 resolvePosition(WalkPathExecutor self) {
      PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
      PathNode pathNode = (PathNode)CollectionsKt.firstOrNull(self.walkConfig.getWalkRouteComponent().getPath());
      return !simPlayerState.isEnabled()
            && !simPlayerState.isStatePrimary()
            && !simPlayerState.isStateAlternate()
            && pathNode != null
            && !pathNode.isLiquid()
            && !pathNode.isClimbable()
            && !(pathNode.getTopBound() > simPlayerState.getDistanceAlternate())
            && ((Number)pathNode.getKey().get(0)).intValue() == (int)Math.floor(simPlayerState.getDistanceSecondary())
            && ((Number)pathNode.getKey().get(2)).intValue() == (int)Math.floor(simPlayerState.getDistanceInternal())
         ? new Vec3(simPlayerState.getDistanceSecondary(), pathNode.getTopBound(), simPlayerState.getDistanceInternal())
         : simPlayerState.getPosition();
   }

    static void processIntRef(IntRef intRef, ObjectRef objectRef, ArrayList list, WalkPathExecutor walkPathExecutor, WalkPathParkour parkour, List list2, boolean flag) {

      int idx;
      for (idx = 0; idx < list2.size(); idx++) {
         WalkPathModels.StepInputs inputs = ((WalkPathPlanStep)list2.get(idx)).getInputs();
         if (!Objects.equals(inputs != null ? inputs.getAct() : null, WalkPathExecutor.resolveEntries(list, walkPathExecutor, parkour, idx))) {
            break;
         }
      }

      if (idx > intRef.element) {
         objectRef.element = new WalkPathModels.ExtendedStateData(list2, flag);
         intRef.element = idx;
      }
   }

    static WalkPathModels.ExtendedStateData resolveTargetAlt(WalkPathExecutor self, WalkPathParkour parkour) {
      ObjectRef objectRef = new ObjectRef();
      IntRef intRef = new IntRef();
      ArrayList list = new ArrayList();

      for (AlternatePositionEntry alternatePositionEntry : ((Iterable<AlternatePositionEntry>)(self.entries))) {
         WalkPathExecutor.processIntRef(intRef, objectRef, list, self, parkour, alternatePositionEntry.getEntries(), true);
      }

      for (WalkPathModels.SecondaryStateData secondaryStateData : ((Iterable<WalkPathModels.SecondaryStateData>)(self.primaryItems))) {
         WalkPathExecutor.processIntRef(intRef, objectRef, list, self, parkour, secondaryStateData.getItems().subList(1, secondaryStateData.getItems().size()), false);
      }

      return (WalkPathModels.ExtendedStateData)objectRef.element;
   }
}
