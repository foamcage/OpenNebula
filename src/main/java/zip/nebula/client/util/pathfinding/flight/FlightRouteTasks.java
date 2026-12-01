package zip.nebula.client.util.pathfinding.flight;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;

/** Extracted helper routines for {@link FlightRouteController}. */
final class FlightRouteTasks {
    private FlightRouteTasks() {}

    static void processPlayerPhysicsSimulator(FlightRouteController self, PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, boolean flag) {
      long nowNanos = System.nanoTime();
      long val = nowNanos + (long)(RangesKt.coerceIn(doubleVal, 0.5, 5.0) * (double)1000000);
      self.count = 0;
      self.alternateEnabled = false;
      self.text = null;
      self.flightConfig.resetObstructionChecker();
      self.distance = self.primaryPosition != null ? self.primaryPosition.distanceTo(playerPhysicsSimulator.getPosition()) : 0.0;
      if (flag) {
         self.movementDriver.computeFactor(playerPhysicsSimulator.getFactorAlt(), playerPhysicsSimulator.getPrimaryFactor());
      } else {
         self.movementDriver.processFactor(playerPhysicsSimulator.getFactorAlt(), playerPhysicsSimulator.getPrimaryFactor());
      }

      double horizDist = playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
      FlightSplineRoute.Projection projection = self.flightState.resolveProjectionNow(playerPhysicsSimulator.getPosition(), FlightRouteController.COMPANION.createPosition(playerPhysicsSimulator), horizDist, self.primaryStateValue.getSegment());
      boolean matched = projection.getSegment() > self.primaryStateValue.getSegment();
      self.primaryStateValue = FlightRouteLaw.copyWithDefaults(
         self.primaryStateValue, projection.getSegment(), projection.getDistance(), null, null, null, 0, 0.0, 0, null, 0L, false, false, false, 8188, null
      );
      self.primaryDistance = playerPhysicsSimulator.getPosition().subtract(projection.getPoint()).horizontalDistance();
      self.secondaryDistance = self.computeDistance(self.primaryStateValue.getDistance(), self.nestedState);
      self.primaryNestedState = self.resolvePlayerPhysicsSimulator(playerPhysicsSimulator);
      self.secondaryNestedState = self.resolvePlayerPhysicsSimulatorPrimary(playerPhysicsSimulator);
      if (self.isPlayerPhysicsSimulator(playerPhysicsSimulator)) {
         self.alternateEnabled = true;
         self.stateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         if (flag) {
            MovementInputDriver.invokeWithDefaults(self.movementDriver, self.movementDriver.getNestedState(), 0.0F, 2, null);
         }

         self.primaryPosition = null;
         self.primaryText = "arrived";
         self.timestamp = System.nanoTime() - nowNanos;
      } else {
         self.processPlayerPhysicsSimulator(playerPhysicsSimulator);
         if (self.primaryStateValue.getMode() == FlightRouteController.PrimaryMode.TAKEOFF && self.primaryStateValue.getTakeoffTick() >= 20) {
            self.text = "takeoff did not start flight at " + playerPhysicsSimulator.getPosition();
            self.primaryStateValue = FlightRouteLaw.copyWithDefaults(self.primaryStateValue, 0, 0.0, null, null, null, 0, 0.0, -1, null, 0L, false, false, false, 8063, null);
         }

         int idx;
         FlightRouteController.PositionEntry positionEntry2;
         ArrayList list;
         idx = RangesKt.coerceIn((int)((doubleVal * (double)1000000 / self.extendedDistance - (double)18) / 2.5), 10, 24);
         positionEntry2 = null;
         list = new ArrayList(4);
         FlightRouteVariant variant = new FlightRouteVariant(0, 0.0, null, 0.0, 0.0, false, false, false, 255, null);
         label190:
         if (!Objects.equals(self.nestedState, variant) && !self.fallbackEnabled) {
            if (!matched) {
               self.primaryCount++;
               if (self.primaryCount < 20 || self.primaryCount % 5 != 0) {
                  break label190;
               }
            }

            FlightRouteController.PositionEntry positionEntry3 = FlightRouteController.resolveFlightRouteController(self, playerPhysicsSimulator, idx, flag, list, variant);
            if (positionEntry3 != null) {
               FlightRouteController.PositionEntry positionEntry4 = positionEntry3;
               self.nestedState = positionEntry4.getNestedState();
               self.primaryCount = 0;
               positionEntry3 = positionEntry4;
            } else {
               positionEntry3 = null;
            }

            positionEntry2 = positionEntry3;
         }

         if (positionEntry2 == null) {
            positionEntry2 = FlightRouteController.resolveFlightRouteController(self, playerPhysicsSimulator, idx, flag, list, self.nestedState);
         }

         if (positionEntry2 == null && !self.fallbackEnabled) {
            for (FlightRouteVariant variant2 : ((Iterable<FlightRouteVariant>)(self.resolveItems((FlightRouteController.PositionEntry)CollectionsKt.last(list), self.nestedState)))) {
               if (Objects.equals(variant2, FlightRouteController.alternateNestedState) || list.size() < 2 || System.nanoTime() <= val) {
                  FlightRouteController.PositionEntry positionEntry5 = FlightRouteController.resolveFlightRouteController(self, playerPhysicsSimulator, idx, flag, list, variant2);
                  if (positionEntry5 != null) {
                     positionEntry2 = positionEntry5;
                     if (!Objects.equals(variant2, FlightRouteController.alternateNestedState) && !Objects.equals(variant2, self.nestedState)) {
                        self.nestedState = variant2;
                        self.primaryCount = 0;
                     }
                     break;
                  }
               }
            }
         }

         FlightRouteController.PositionEntry positionEntry6 = positionEntry2;
         if (positionEntry2 == null) {
            FlightRouteController.PositionEntry positionEntry7 = FlightRouteController.invokeWithDefaults(self, playerPhysicsSimulator, FlightRouteController.alternateNestedState, 1, flag, null, 16, null);
            self.text = "no safe flight: "
               + KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) positionEntry -> FlightRouteController.resolveVarGetValPrimary((FlightRouteController.PositionEntry) positionEntry)), 31);
            positionEntry6 = positionEntry7;
         }

         FlightRouteController.PositionEntry positionEntry8 = positionEntry6;
         self.processTarget(positionEntry8);
         long val2 = System.nanoTime() - nowNanos;
         if (!self.fallbackEnabled && Objects.equals(positionEntry8.getNestedState(), FlightRouteController.alternateNestedState)) {
            self.fallbackCount++;
            if (self.fallbackCount == 1 || horizDist < 0.05 && self.fallbackCount % 10 == 0) {
               String text2 = self.text;
               if (self.text == null) {
                  text2 = "route law failed: "
                     + KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) positionEntry -> FlightRouteController.resolveVarGetVal((FlightRouteController.PositionEntry) positionEntry)), 31);
               }

               self.text = text2;
            }
         } else {
            self.fallbackCount = 0;
         }

         if (self.primaryStateValue.getMode() == FlightRouteController.PrimaryMode.STOP) {
            Vec3 vec = self.resolvePosition(self.primaryStateValue);
            Vec3 vec2 = FlightRouteController.COMPANION.createPosition(playerPhysicsSimulator);
            double value = vec2.subtract(vec).horizontalDistance() + Math.abs(vec2.y - vec.y);
            if (!Objects.equals(vec, self.alternatePosition)) {
               self.alternatePosition = vec;
               self.fallbackDistance = Double.POSITIVE_INFINITY;
            }

            if (value < self.fallbackDistance - 0.1) {
               self.fallbackDistance = value;
               self.alternateCount = 0;
            } else {
               self.alternateCount++;
               if (self.alternateCount >= 40) {
                  String text3 = self.text;
                  if (self.text == null) {
                     text3 = "stop stalled at " + playerPhysicsSimulator.getPosition();
                  }

                  self.text = text3;
                  self.alternateCount = 0;
                  self.fallbackDistance = value;
               }
            }
         } else {
            self.alternateCount = 0;
            self.fallbackDistance = Double.POSITIVE_INFINITY;
            self.alternatePosition = null;
         }

         self.primaryText = (positionEntry2 != null ? "flight " + FlightRouteController.FlightPlanVariant.resolveTextPrimary(positionEntry8.getNestedState()) : "emergency brake")
            + " tried="
            + list.size()
            + " failures="
            + KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) positionEntry -> FlightRouteController.resolveCharSequence((FlightRouteController.PositionEntry) positionEntry)), 31);
         if (self.count > 0) {
            double value2 = RangesKt.coerceAtMost((double)val2 / (double)self.count, self.extendedDistance * 3.0);
            self.extendedDistance = self.extendedDistance * 0.9 + value2 * 0.1;
         }

         self.timestamp = val2;
      }
   }

    static FlightRouteController.PositionEntry resolvePlayerPhysicsSimulatorAlt(FlightRouteController self, PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteVariant variant, int idx, boolean flag, Triple triple) {
      MovementInputDriver movementInputDriver = null;
      FlightRouteLaw law = null;
      FlightRouteController.PositionEntry positionEntry;
      PlayerPhysicsSimulator playerPhysicsSimulator2;
      label140: {
         positionEntry = new FlightRouteController.PositionEntry(variant);
         if (triple != null) {
            playerPhysicsSimulator2 = (PlayerPhysicsSimulator)triple.getFirst();
            if (playerPhysicsSimulator2 != null) {
               break label140;
            }
         }

         playerPhysicsSimulator2 = playerPhysicsSimulator;
      }

      PlayerPhysicsSimulator playerPhysicsSimulator3;
      boolean matched;
      double value;
      double value2;
      label134: {
         playerPhysicsSimulator3 = playerPhysicsSimulator2.getPositionPrimary();
         matched = playerPhysicsSimulator3.isInitialEnabled();
         value = playerPhysicsSimulator3.getDistanceAlternate();
         value2 = FlightRouteController.isFlightRouteController(self, playerPhysicsSimulator3, variant.getMargin()) ? variant.getMargin() : (FlightRouteController.isFlightRouteController(self, playerPhysicsSimulator3, 0.02) ? 0.02 : 0.0);
         if (triple != null) {
            movementInputDriver = (MovementInputDriver)triple.getSecond();
            if (movementInputDriver != null) {
               break label134;
            }
         }

         movementInputDriver = self.movementDriver;
      }

      MovementInputDriver movementInputDriver2;
      label129: {
         movementInputDriver2 = movementInputDriver.getMovementDriver();
         if (triple != null) {
            law = (FlightRouteLaw)triple.getThird();
            if (law != null) {
               break label129;
            }
         }

         law = self.primaryStateValue;
      }

      FlightRouteLaw law2 = law;

      for (int i = 0; i < idx; i++) {
         FlightRouteController.Decision decision = self.resolvePlayerPhysicsSimulator(playerPhysicsSimulator3, movementInputDriver2, law2, variant, flag);
         decision.getControls().applyPlayerPhysicsSimulator(playerPhysicsSimulator3);
         double value3 = (double)playerPhysicsSimulator3.getCompactFactor() * 3.0;
         double value4 = playerPhysicsSimulator3.isInitialEnabled()
            ? playerPhysicsSimulator3.getSecondaryPosition().y + (decision.getControls().isJump() ? value3 : 0.0) - (decision.getControls().isSneak() ? value3 : 0.0)
            : playerPhysicsSimulator3.getSecondaryPosition().y;
         AABB boundingBox = playerPhysicsSimulator3.getBoundingBox();
         Vec3 position2 = playerPhysicsSimulator3.getPosition();
         playerPhysicsSimulator3.processTargetExtended();
         playerPhysicsSimulator3.setFactor(movementInputDriver2.getFallbackFactor());
         playerPhysicsSimulator3.setPrimaryFactor(movementInputDriver2.getExtendedFactor());
         int index = self.count++;
         if (i == 0 && triple == null) {
            positionEntry.setSecondaryNestedState(decision);
            positionEntry.setMovementDriver(movementInputDriver2.getMovementDriver());
            positionEntry.setPosition(playerPhysicsSimulator3.getPosition());
         }

         FlightRouteController.Mode mode = self.resolvePlayerPhysicsSimulator(playerPhysicsSimulator3, boundingBox, position2, decision.getNext(), value2, matched, value, value4, i);
         if (mode != null) {
            positionEntry.setPrimaryNestedState(mode);
            positionEntry.setCount(i);
            positionEntry.setDistance(decision.getNext().getDistance());
            break;
         }

         law2 = decision.getNext();
         if (i == 0 && triple == null) {
            positionEntry.setPrimaryPosition(playerPhysicsSimulator3.getPositionPrimary());
            positionEntry.setPrimaryMovementDriver(movementInputDriver2.getMovementDriver());
            positionEntry.setStateValue(law2);
         }

         if (variant.isHold() && playerPhysicsSimulator3.getSecondaryPosition().horizontalDistanceSqr() < 0.0025000000000000005 && Math.abs(playerPhysicsSimulator3.getSecondaryPosition().y) < 0.02) {
            break;
         }
      }

      FlightRouteController.Decision secondaryNestedState2 = positionEntry.getSecondaryNestedState();
      FlightRouteLaw law3 = secondaryNestedState2 != null ? secondaryNestedState2.getNext() : null;
      if (positionEntry.isState()
         && triple == null
         && !variant.isHold()
         && law3 != null
         && law3.getMode() == FlightRouteController.PrimaryMode.CRUISE
         && !law3.isTurning()
         && law2.getMode() == FlightRouteController.PrimaryMode.CRUISE
         && law2.getDistance() - self.primaryStateValue.getDistance() < 0.25) {
         positionEntry.setPrimaryNestedState(FlightRouteController.Mode.STALL);
         positionEntry.setCount(idx);
      }

      return positionEntry;
   }

    static FlightRouteController.Decision resolvePlayerPhysicsSimulatorPrimary(FlightRouteController self, PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, FlightRouteVariant variant, boolean flag) {
      FlightSplineRoute.Stop stop = self.flightState.resolveStop(law.getSegment());
      Vec3 vec = self.resolvePosition(law);
      Vec3 vec2 = vec.subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
      Vec3 vec3 = playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0);
      Vec3 vec4 = FlightRouteController.COMPANION.createPosition(playerPhysicsSimulator).subtract(vec).multiply(1.0, 0.0, 1.0);
      double value = vec2.lengthSqr() > 1.0E-8 ? -vec4.dot(vec2.normalize()) : 0.0;
      boolean matched = playerPhysicsSimulator.isInitialEnabled() && value > 1.0 && vec3.dot(vec2) > 0.0;
      Float amount;
      if (matched) {
         amount = null;
      } else {
         amount = law.getFrozenYaw();
         if (amount == null) {
            amount = vec2.horizontalDistance() < 3.0 ? movementInputDriver.getFallbackFactor() : null;
         }
      }

      Float amount2 = amount;
      float amount3 = amount2 != null ? amount2 : (vec2.lengthSqr() > 1.0E-6 ? FlightRouteController.COMPANION.computeFactor(vec2) : movementInputDriver.getFallbackFactor());
      long val = FlightRouteController.invokeWithDefaults(self, movementInputDriver, playerPhysicsSimulator, amount3, movementInputDriver.getNestedState().getPitch(), flag, 5.0F, law.getManeuver(), 0.0F, 128, null);
      boolean matched2 = stop.getShaft() != null || self.flightState.resolveSlopeProfile(law.getSegment()) == FlightSplineRoute.SlopeProfile.VERTICAL;
      WalkPathExecutor.Controls controls;
      if (!playerPhysicsSimulator.isInitialEnabled()) {
         controls = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      } else if (matched) {
         float factorAlt = playerPhysicsSimulator.getFactorAlt();
         List list = FlightRouteController.primaryItems;
         WalkPathExecutor.Controls held = law.getHeld();
         boolean matched3 = self.flightState.isSplineRoute(law.getSegment(), self.resolveCount(variant, law.getDistance())) && value > 3.0;
         Object obj = null;
         Vec3 vec5 = playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0);
         double compactFactor = (double)playerPhysicsSimulator.getCompactFactor();
         boolean isEnabled = playerPhysicsSimulator.isEnabled(matched3);
         boolean matched4 = !matched3 && !playerPhysicsSimulator.isInternalEnabled() && isEnabled;
         WalkPathExecutor.Controls controls2 = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

         for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
            int idx = ((Number)pair.component1()).intValue();
            int index = ((Number)pair.component2()).intValue();
            if (idx <= 0 || !matched4) {
               Vec3 vec6 = vec5.add(FlightRouteController.COMPANION.resolvePosition(idx, index, factorAlt, idx > 0 && isEnabled, compactFactor)).scale(0.91);
               boolean matched5 = idx != held.getForward() || index != held.getStrafe();
               boolean matched6 = matched5 && obj != null && idx == ((WalkPathExecutor.Controls)obj).getForward() && index == ((WalkPathExecutor.Controls)obj).getStrafe();
               double value2 = (matched5 ? 6.0E-4 : 0.0) + (matched6 ? 0.005 : 0.0);
               double value3 = vec6.distanceToSqr(vec2.normalize().scale(self.computeDistance(law.getDistance(), variant))) + value2;
               if (value3 < POSITIVE_INFINITY) {
                  POSITIVE_INFINITY = value3;
                  controls2 = new WalkPathExecutor.Controls(idx, index, matched3 && idx > 0);
               }
            }
         }

         controls = controls2;
      } else if (matched2) {
         controls = self.resolvePlayerPhysicsSimulatorExtra(playerPhysicsSimulator, playerPhysicsSimulator.getFactorAlt(), vec, 0.12, law.getVertical() == 0 ? 3 : 2);
      } else {
         double value4 = (double)playerPhysicsSimulator.getCompactFactor() * 0.98 * 11.11111111111111 * 0.5;
         if (vec4.horizontalDistance() <= value4) {
            controls = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         } else {
            float factorAlt2 = playerPhysicsSimulator.getFactorAlt();
            List list2 = FlightRouteController.secondaryItems;
            WalkPathExecutor.Controls held2 = law.getHeld();
            boolean matched7 = false;
            Object item = null;
            Vec3 vec7 = playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0);
            double compactFactor2 = (double)playerPhysicsSimulator.getCompactFactor();
            boolean isEnabled2 = playerPhysicsSimulator.isEnabled(matched7);
            boolean matched8 = !playerPhysicsSimulator.isInternalEnabled() && isEnabled2;
            WalkPathExecutor.Controls controls3 = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
            double POSITIVE_INFINITY2 = Double.POSITIVE_INFINITY;

            for (Pair pair2 : ((Iterable<kotlin.Pair>)(list2))) {
               int index2 = ((Number)pair2.component1()).intValue();
               int index3 = ((Number)pair2.component2()).intValue();
               if (index2 <= 0 || !matched8) {
                  Vec3 vec8 = vec7.add(FlightRouteController.COMPANION.resolvePosition(index2, index3, factorAlt2, index2 > 0 && isEnabled2, compactFactor2)).scale(0.91);
                  boolean matched9 = index2 != held2.getForward() || index3 != held2.getStrafe();
                  boolean matched10 = matched9
                     && item != null
                     && index2 == ((WalkPathExecutor.Controls)item).getForward()
                     && index3 == ((WalkPathExecutor.Controls)item).getStrafe();
                  double value5 = (matched9 ? 6.0E-4 : 0.0) + (matched10 ? 0.005 : 0.0);
                  double value6 = playerPhysicsSimulator.getPosition().add(vec8.scale(12.21001221001221)).subtract(vec).horizontalDistanceSqr() + value5;
                  if (value6 < POSITIVE_INFINITY2) {
                     POSITIVE_INFINITY2 = value6;
                     controls3 = new WalkPathExecutor.Controls(index2, index3, false);
                  }
               }
            }

            controls = controls3;
         }
      }

      WalkPathExecutor.Controls controls4 = controls;
      int index4 = self.resolveCount(playerPhysicsSimulator, law, stop, vec4.horizontalDistance());
      WalkPathExecutor.Controls controls5 = self.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, controls4, index4);
      return new FlightRouteController.Decision(
         controls5,
         FlightRouteLaw.copyWithDefaults(law, 0, 0.0, null, controls5, null, self.resolveCount(controls5), 0.0, 0, amount2, val, false, false, false, 7383, null),
         vec
      );
   }
}
