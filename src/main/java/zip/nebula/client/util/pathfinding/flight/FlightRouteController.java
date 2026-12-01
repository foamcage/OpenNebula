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
public final class FlightRouteController {
   public static final FlightRouteController.Companion COMPANION;
   public final FlightObstructionChecker flightConfig;
   public FlightSplineRoute flightState;
   public Vec3 position;
   public boolean enabled;
   public MovementInputDriver movementDriver;
   public boolean primaryEnabled;
   public boolean secondaryEnabled;
   public WalkPathExecutor.Controls stateValue;
   public Vec3 primaryPosition;
   public boolean alternateEnabled;
   public String text;
   public Vec3 secondaryPosition;
   public String primaryText;
   public int count;
   public long timestamp;
   public double distance;
   public double primaryDistance;
   public double secondaryDistance;
   public FlightRouteLaw primaryStateValue;
   public FlightRouteVariant nestedState;
   public int primaryCount;
   public boolean fallbackEnabled;
   public double alternateDistance;
   public int secondaryCount;
   public int alternateCount;
   public double fallbackDistance;
   public Vec3 alternatePosition;
   public int fallbackCount;
   public double extendedDistance;
   public FlightRouteController.StateData primaryNestedState;
   public FlightSplineRoute.Stop secondaryNestedState;
   public static final int COUNT;
   public static final FlightRouteVariant alternateNestedState;
   public static final List items;
   public static final List primaryItems;
   public static final List secondaryItems;

   static final boolean isFlightRouteController(FlightRouteController flightRouteController, PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal) {
      return !flightRouteController.flightConfig.canBounds(playerPhysicsSimulator.getBoundingBox().inflate(doubleVal, -0.001, doubleVal));
   }

   public final void applyPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
      FlightSplineRoute.Projection projection = this.flightState
         .resolveProjection(playerPhysicsSimulator.getPosition(), COMPANION.createPosition(playerPhysicsSimulator), playerPhysicsSimulator.getSecondaryPosition().horizontalDistance(), this.primaryStateValue.getSegment());
      this.primaryStateValue = FlightRouteLaw.copyWithDefaults(
         this.primaryStateValue,
         projection.getSegment(),
         projection.getDistance(),
         this.primaryStateValue.getMode() != FlightRouteController.PrimaryMode.TAKEOFF && this.primaryStateValue.getMode() != FlightRouteController.PrimaryMode.HOLD
            ? FlightRouteController.PrimaryMode.CRUISE
            : this.primaryStateValue.getMode(),
         null,
         null,
         0,
         0.0,
         0,
         null,
         0L,
         false,
         false,
         false,
         7928,
         null
      );
      this.primaryPosition = null;
      this.alternateDistance = Double.NEGATIVE_INFINITY;
      this.secondaryCount = 0;
   }

   public final double getDistance() {
      return this.primaryStateValue.getDistance();
   }

   public final FlightSplineRoute getFlightState() {
      return this.flightState;
   }

   public static final CharSequence resolveVarGetVal(FlightRouteController.PositionEntry positionEntry) {
      return FlightRouteController.FlightPlanVariant.resolveTextPrimary(positionEntry.getNestedState()) + "=" + positionEntry.getPrimaryNestedState() + "@" + positionEntry.getCount();
   }

   long resolveTimestamp(MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, float floatVal, float floatVal2, boolean flag, float floatVal3, long longVal, float floatVal4) {
      if (!flag) {
         movementInputDriver.processFactor(playerPhysicsSimulator.getFactorAlt(), playerPhysicsSimulator.getPrimaryFactor());
         return longVal;
      } else {
         long val = Math.abs(Mth.wrapDegrees(floatVal - movementInputDriver.getNestedState().getYaw())) > 35.0F ? longVal + 1L : longVal;
         MovementInputDriver.invokeWithDefaults(
            movementInputDriver, new MovementInputDriver.Intent(floatVal, floatVal2, floatVal3, 6.0F, floatVal4, MovementInputDriver.Mode.AIRBORNE, val, true), 0.0F, 2, null
         );
         return val;
      }
   }

   Vec3 resolvePosition(Vec3 vec, double doubleVal, double doubleVal2) {
      if (doubleVal2 == 0.0) {
         return vec;
      } else {
         Vec3 vec2 = this.flightState.resolvePositionNow(doubleVal).multiply(1.0, 0.0, 1.0);
         if (vec2.lengthSqr() < 1.0E-8) {
            return vec;
         } else {
            Vec3 vec3 = vec2.normalize();
            return vec.add(-vec3.z * doubleVal2, 0.0, vec3.x * doubleVal2);
         }
      }
   }

   void processTarget(FlightRouteController.PositionEntry positionEntry) {
      FlightRouteController.Decision secondaryNestedState2 = positionEntry.getSecondaryNestedState();
      if (secondaryNestedState2 == null) {
         String str = "Required value was null.";
         throw new IllegalStateException(str.toString());
      } else {
         FlightRouteController.Decision decision = secondaryNestedState2;
         this.stateValue = decision.getControls();
         MovementInputDriver movementDriver2 = positionEntry.getMovementDriver();
         if (movementDriver2 == null) {
            String text2 = "Required value was null.";
            throw new IllegalStateException(text2.toString());
         } else {
            this.movementDriver = movementDriver2;
            this.secondaryPosition = decision.getPursuit();
            this.primaryStateValue = decision.getNext();
            this.primaryPosition = positionEntry.getPosition();
         }
      }
   }

   public final double getPrimaryDistance() {
      return this.primaryDistance;
   }

   static final FlightRouteController.PositionEntry resolveFlightRouteController(FlightRouteController flightRouteController, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag, ArrayList list, FlightRouteVariant variant) {
      FlightRouteController.PositionEntry positionEntry = invokeWithDefaults(flightRouteController, playerPhysicsSimulator, variant, idx, flag, null, 16, null);
      list.add(positionEntry);
      if (positionEntry.isState() && flightRouteController.isState(positionEntry, flag)) {
         return positionEntry;
      } else {
         if (positionEntry.isState()) {
            positionEntry.setPrimaryNestedState(FlightRouteController.Mode.STOP);
         }

         return null;
      }
   }

   boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law, double doubleVal) {
      FlightSplineRoute.Stop stop = this.flightState.resolveStop(law.getSegment());
      double value = stop.getDistance() - law.getDistance();
      if (value > COMPANION.resolveDistancePrimary(doubleVal, (double)playerPhysicsSimulator.getCompactFactor()) + doubleVal + 1.0) {
         return false;
      } else {
         double horizDist = stop.getPoint().subtract(playerPhysicsSimulator.getPosition()).horizontalDistance();
         return (value < 2.5 && Objects.equals(stop, this.secondaryNestedState)) || (value <= horizDist * 1.03 + Math.abs(stop.getPoint().y - playerPhysicsSimulator.getDistanceAlternate()));
      }
   }

   public final void processTarget() {
      this.nestedState = alternateNestedState;
      this.primaryCount = 0;
      this.fallbackEnabled = true;
   }

   Float resolveFactor(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, FlightRouteVariant variant) {
      if (playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() >= 0.15) {
         return null;
      } else {
         Vec3 vec = this.resolvePosition(playerPhysicsSimulator, law);
         if (vec == null) {
            vec = this.computePosition(playerPhysicsSimulator, law, variant);
         }

         Vec3 vec2 = vec.subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
         if (vec2.lengthSqr() < 1.0E-8) {
            return null;
         } else {
            float amount = COMPANION.computeFactor(vec2);
            Float amount2 = amount;
            float amount3 = amount2.floatValue();
            return law.isTurning()
                  || Math.abs(Mth.wrapDegrees(amount3 - movementInputDriver.getNestedState().getYaw())) > 100.0F
                  || Math.abs(Mth.wrapDegrees(amount3 - movementInputDriver.getFallbackFactor())) > 100.0F
               ? amount2
               : null;
         }
      }
   }

   FlightRouteController.Mode resolvePlayerPhysicsSimulator(
      PlayerPhysicsSimulator playerPhysicsSimulator, AABB bounds, Vec3 vec, FlightRouteLaw law, double doubleVal, boolean flag, double doubleVal2, double doubleVal3, int idx
   ) {
      if (playerPhysicsSimulator.isPrimaryEnabled() && !this.isPlayerPhysicsSimulatorSecondary(playerPhysicsSimulator, vec, doubleVal)) {
         return FlightRouteController.Mode.WALL;
      } else if (law.getMode() == FlightRouteController.PrimaryMode.HOLD && !flag && !playerPhysicsSimulator.isInitialEnabled() && (this.secondaryEnabled ? idx >= 4 : playerPhysicsSimulator.getDistanceAlternate() < doubleVal2 - 0.6)) {
         return FlightRouteController.Mode.FLOOR;
      } else {
         if (playerPhysicsSimulator.isSecondaryEnabled() && !this.isPlayerPhysicsSimulatorExtra(playerPhysicsSimulator, law, flag)) {
            boolean matched = !playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.isInitialEnabled() && doubleVal3 > 0.0 && doubleVal3 <= 0.1;
            if (!matched && (!law.isRising() || playerPhysicsSimulator.isEnabled())) {
               return FlightRouteController.Mode.FLOOR;
            }
         }

         if (!this.flightConfig.canPositionNow(playerPhysicsSimulator.getPosition())) {
            return FlightRouteController.Mode.UNLOADED;
         } else {
            Vec3 vec2 = playerPhysicsSimulator.getPosition().subtract(vec);
            if (!FlightObstructionChecker.canFlightObstructionChecker(this.flightConfig, bounds.inflate(doubleVal, 0.0, doubleVal), vec2, false, null, 8, null)) {
               return FlightRouteController.Mode.MEDIUM;
            } else {
               return this.flightConfig.canBounds(playerPhysicsSimulator.getBoundingBox().inflate(doubleVal, -0.001, doubleVal)) ? FlightRouteController.Mode.CLEARANCE : null;
            }
         }
      }
   }

   FlightRouteController.Decision resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, FlightRouteVariant variant, boolean flag) {
      double horizDist = playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
      FlightSplineRoute.Projection projection = this.flightState.resolveProjectionNow(playerPhysicsSimulator.getPosition(), COMPANION.createPosition(playerPhysicsSimulator), horizDist, law.getSegment());
      FlightRouteLaw law2 = FlightRouteLaw.copyWithDefaults(
         law, projection.getSegment(), projection.getDistance(), null, null, null, 0, 0.0, 0, null, 0L, false, false, false, 8188, null
      );
      boolean matched = law2.getSegment() == this.flightState.getSplineRouteNow() && this.flightState.resolveSlopeProfile(law2.getSegment()) == FlightSplineRoute.SlopeProfile.VERTICAL;
      FlightRouteController.PrimaryMode primaryMode = variant.isHold()
         ? FlightRouteController.PrimaryMode.HOLD
         : (
            playerPhysicsSimulator.isInitialEnabled() || this.enabled && playerPhysicsSimulator.isEnabled() && law.getMode() == FlightRouteController.PrimaryMode.STOP
               ? (
                  law.getMode() == FlightRouteController.PrimaryMode.TAKEOFF
                     ? FlightRouteController.PrimaryMode.CRUISE
                     : (
                        matched
                           ? FlightRouteController.PrimaryMode.STOP
                           : (
                              this.flightState.resolveSlopeProfile(law2.getSegment()) == FlightSplineRoute.SlopeProfile.VERTICAL
                                 ? FlightRouteController.PrimaryMode.SHAFT
                                 : (
                                    law.getMode() == FlightRouteController.PrimaryMode.STOP
                                       ? FlightRouteController.PrimaryMode.STOP
                                       : (this.isPlayerPhysicsSimulator(playerPhysicsSimulator, law2, horizDist) ? FlightRouteController.PrimaryMode.STOP : FlightRouteController.PrimaryMode.CRUISE)
                                 )
                           )
                     )
               )
               : FlightRouteController.PrimaryMode.TAKEOFF
         );
      Float amount = primaryMode == FlightRouteController.PrimaryMode.STOP && law.getMode() != FlightRouteController.PrimaryMode.STOP ? null : law2.getFrozenYaw();
      int idx = primaryMode == FlightRouteController.PrimaryMode.TAKEOFF && law.getMode() != FlightRouteController.PrimaryMode.TAKEOFF ? -1 : law2.getTakeoffTick();
      boolean matched2 = primaryMode == FlightRouteController.PrimaryMode.TAKEOFF || law.isRising() && playerPhysicsSimulator.getSecondaryPosition().y > 0.0;
      law2 = FlightRouteLaw.copyWithDefaults(law2, 0, 0.0, primaryMode, null, null, 0, 0.0, idx, amount, 0L, false, false, matched2, 3707, null);

      FlightRouteController.Decision decision = switch (FlightRouteController.PrimaryStateData.PRIMARY_COUNT_ARRAY[primaryMode.ordinal()]) {
         case 1 -> this.resolvePlayerPhysicsSimulatorAlternate(playerPhysicsSimulator, movementInputDriver, law2, variant, flag);
         case 2 -> this.resolvePlayerPhysicsSimulatorSecondary(playerPhysicsSimulator, movementInputDriver, law2, variant, flag);
         case 3 -> this.resolvePlayerPhysicsSimulatorPrimary(playerPhysicsSimulator, movementInputDriver, law2, variant, flag);
         case 4 -> this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, movementInputDriver, law2, flag);
         case 5 -> this.resolvePlayerPhysicsSimulatorPrimary(playerPhysicsSimulator, movementInputDriver, law2, flag);
         default -> throw new NoWhenBranchMatchedException();
      };
      return FlightRouteController.Decision.copyWithDefaults(
         decision,
         null,
         FlightRouteLaw.copyWithDefaults(decision.getNext(), 0, 0.0, null, null, law.getHeld(), 0, 0.0, 0, null, 0L, false, false, false, 8175, null),
         null,
         5,
         null
      );
   }

   public final Vec3 getPrimaryPosition() {
      return this.primaryPosition;
   }

   FlightRouteController.PositionEntry resolvePlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteVariant variant, int idx, boolean flag, Triple triple) {
        return FlightRouteTasks.resolvePlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, variant, idx, flag, triple);
    }

   FlightRouteController.Decision resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, boolean flag) {
      int idx = this.flightState.resolveSplineRoute(law.getSegment());
      double y = ((Vec3)this.flightState.getDistance().get(law.getSegment())).y;
      double y2 = ((Vec3)this.flightState.getDistance().get(idx + 1)).y;
      boolean matched = y2 >= y;
      Vec3 vec = this.flightState.resolvePosition(law.getSegment());
      Vec3 vec2 = this.flightState.resolvePosition(playerPhysicsSimulator.getPosition(), this.flightState.resolveSplineRouteNowAlt(idx + 1) + 1.0, 1.5);
      float amount;
      if (vec2 != null) {
         amount = COMPANION.computeFactor(vec2.subtract(playerPhysicsSimulator.getPosition()));
      } else {
         Float frozenYaw = law.getFrozenYaw();
         amount = frozenYaw != null ? frozenYaw : movementInputDriver.getNestedState().getYaw();
      }

      float amount2 = amount;
      long val = this.resolveTimestamp(movementInputDriver, playerPhysicsSimulator, amount2, matched ? -12.0F : 12.0F, flag, 5.0F, law.getManeuver(), 0.6F);
      WalkPathExecutor.Controls controls = this.resolvePlayerPhysicsSimulatorExtra(playerPhysicsSimulator, playerPhysicsSimulator.getFactorAlt(), vec, 0.12, law.getVertical() == 0 ? 3 : 2);
      double value = COMPANION.resolveDistancePrimary(playerPhysicsSimulator);
      int index = law.getVertical() == 0
            && !this.flightState.computePosition(law.getSegment(), playerPhysicsSimulator.getPosition(), COMPANION.createPosition(playerPhysicsSimulator), playerPhysicsSimulator.getSecondaryPosition().horizontalDistance())
         ? 0
         : (matched ? (value < y2 + 0.01 ? 1 : 0) : (value - COMPANION.resolveDistance(playerPhysicsSimulator) >= y2 + 0.01 ? -1 : 0));
      WalkPathExecutor.Controls controls2 = this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, controls, index);
      return new FlightRouteController.Decision(
         controls2,
         FlightRouteLaw.copyWithDefaults(law, 0, 0.0, null, controls2, null, this.resolveCount(controls2), 0.0, 0, amount2, val, false, false, false, 7383, null),
         (Vec3)this.flightState.getDistance().get(law.getSegment() + 1)
      );
   }

   int resolveCount(WalkPathExecutor.Controls controls) {
      return controls.isJump() ? 1 : (controls.isSneak() ? -1 : 0);
   }

   public final int getCount() {
      return this.primaryStateValue.getVertical();
   }

   public final FlightRouteController.PrimaryMode getState() {
      return this.primaryStateValue.getMode();
   }

   FlightRouteController.Decision resolvePlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, FlightRouteVariant variant, boolean flag) {
        return FlightRouteTasks.resolvePlayerPhysicsSimulatorPrimary(this, playerPhysicsSimulator, movementInputDriver, law, variant, flag);
    }

   Vec3 resolvePosition(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law) {
      double value = RangesKt.coerceIn(2.0 + 4.0 * playerPhysicsSimulator.getSecondaryPosition().horizontalDistance(), 2.0, 8.0);
      Vec3 vec = this.flightState.resolvePosition(playerPhysicsSimulator.getPosition(), law.getDistance() + value, 1.5);
      if (vec == null) {
         return null;
      } else {
         Vec3 vec2 = vec;
         float amount = COMPANION.computeFactor(vec2.subtract(playerPhysicsSimulator.getPosition()));

         for (double value2 = 12.0; value2 > value; value2 -= 2.0) {
            Vec3 vec3 = this.flightState.resolvePosition(playerPhysicsSimulator.getPosition(), law.getDistance() + value2, 1.5);
            if (vec3 != null && Math.abs(Mth.wrapDegrees(COMPANION.computeFactor(vec3.subtract(playerPhysicsSimulator.getPosition())) - amount)) <= 30.0F) {
               return vec3;
            }
         }

         return vec2;
      }
   }

   Vec3 resolvePosition(FlightRouteLaw law) {
      return this.flightState.resolveSlopeProfile(law.getSegment()) == FlightSplineRoute.SlopeProfile.VERTICAL
         ? this.flightState.getPosition()
         : this.flightState.resolveStop(law.getSegment()).getPoint();
   }

   public final String getText() {
      return this.text;
   }

   Pair resolvePair(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law, FlightRouteVariant variant) {
      double value;
      double value2;
      double value3;
      double value4;
      Double value5;
      label178: {
         value = COMPANION.resolveDistancePrimary(playerPhysicsSimulator);
         value2 = COMPANION.resolveDistance(playerPhysicsSimulator);
         value3 = playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
         value4 = Math.max(2.0, 4.0 * value3);
         Integer shaft = this.flightState.resolveStop(law.getSegment()).getShaft();
         if (shaft != null) {
            int idx = shaft.intValue();
            Integer intVal = this.flightState.resolveSplineRouteNowAlt(idx) - law.getDistance() < value4 + 1.0 ? shaft : null;
            if (intVal != null) {
               idx = intVal.intValue();
               value5 = ((Vec3)this.flightState.getDistance().get(idx)).y;
               break label178;
            }
         }

         value5 = null;
      }

      Double value6 = value5;
      double value7 = this.flightState.resolveSlopeProfile(law.getSegment()) == FlightSplineRoute.SlopeProfile.STEEP
         ? this.flightState.resolvePositionNow(playerPhysicsSimulator.getPosition(), law.getSegment())
         : law.getDistance();
      double value8 = value6 != null ? value6 : this.flightState.resolveSplineRouteNow(value7);
      double value9 = value6 != null
         ? value6
         : (
            FlightRouteController.PrimaryStateData.SECONDARY_COUNT_ARRAY[variant.getVertical().ordinal()] == 1
               ? this.flightState.resolveSplineRouteAlt(value7, value7 + 25.0 * value3 + 4.0)
               : this.flightState.resolveSplineRouteNow(value7 + value4)
         );
      double value10 = value6 != null ? value6 : this.flightState.resolveSplineRouteAlt(value7, value7 + value4);
      double value11 = variant.getVertical() == FlightRouteController.SecondaryMode.STANDARD ? 0.75 : 0.0;
      double value12 = variant.getVertical() == FlightRouteController.SecondaryMode.TIGHT ? 0.01 : 0.4;
      boolean matched = this.flightState.resolveSlopeProfile(law.getSegment()) == FlightSplineRoute.SlopeProfile.STEEP
         && ((Vec3)this.flightState.getDistance().get(law.getSegment() + 1)).y < ((Vec3)this.flightState.getDistance().get(law.getSegment())).y;
      double value13 = variant.getVertical() == FlightRouteController.SecondaryMode.STANDARD ? 1.1 : value2;
      FlightRouteController.StateData primaryNestedState2 = this.primaryNestedState;
      if (primaryNestedState2 != null) {
         FlightRouteController.StateData stateData = primaryNestedState2.getCount() == law.getSegment()
               && value6 == null
               && variant.getVertical() == FlightRouteController.SecondaryMode.STANDARD
               && law.getVertical() <= 0
            ? primaryNestedState2
            : null;
         if (stateData != null) {
            return value - value2 / (double)2 >= stateData.getDistance() ? TuplesKt.to(-1, stateData.getDistance()) : TuplesKt.to(0, value);
         }
      }

      if (matched && variant.getVertical() != FlightRouteController.SecondaryMode.LEVEL && law.getVertical() <= 0) {
         double value14 = this.flightState.resolveSplineRouteNow(value7 + (variant.getVertical() == FlightRouteController.SecondaryMode.TIGHT ? value3 : value4)) + value12;
         return value - value2 / (double)2 >= value14 ? TuplesKt.to(-1, value14) : TuplesKt.to(0, value);
      } else {
         Pair pair;
         if (variant.getVertical() == FlightRouteController.SecondaryMode.LEVEL) {
            pair = value < value8 - 0.01 ? TuplesKt.to(1, value8 + 0.01) : TuplesKt.to(0, value);
         } else if (law.getVertical() > 0) {
            double value15 = Math.max(law.getVerticalTarget(), value9 + 0.01);
            pair = value < value15 ? TuplesKt.to(1, value15) : TuplesKt.to(0, value);
         } else {
            pair = law.getVertical() < 0
               ? (value - value2 >= value10 + value12 ? TuplesKt.to(-1, value10 + value12) : TuplesKt.to(0, value))
               : (
                  value < value9 - value11
                     ? TuplesKt.to(1, value9 + 0.01)
                     : (
                        value < value8 - value2 / (double)2
                           ? TuplesKt.to(1, Math.max(value9, value8 + value2) + 0.01)
                           : (value > value10 + value12 + value13 ? TuplesKt.to(-1, value10 + value12) : TuplesKt.to(0, value))
                     )
               );
         }

         return pair;
      }
   }

   public final String getPrimaryText() {
      return this.primaryText;
   }

   public final WalkPathExecutor.Controls getStateValue() {
      return this.stateValue;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final void applyMovementDriver(MovementInputDriver movementInputDriver) {
      MovementInputDriver movementDriver2 = movementInputDriver.getMovementDriver();
      movementDriver2.processTargetPrimary();
      this.movementDriver = movementDriver2;
   }

   boolean isPlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law, float floatVal) {
      Vec3 vec = this.resolvePosition(playerPhysicsSimulator, law);
      if (vec == null) {
         return false;
      } else {
         Vec3 vec2 = vec;
         return Math.abs(Mth.wrapDegrees(COMPANION.computeFactor(vec2.subtract(playerPhysicsSimulator.getPosition())) - floatVal)) <= 100.0F;
      }
   }

   boolean isPlayerPhysicsSimulatorExtra(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law, boolean flag) {
      if (law.getMode() == FlightRouteController.PrimaryMode.TAKEOFF && playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.getSecondaryPosition().y <= 0.0) {
         return true;
      } else {
         return (law.getMode() == FlightRouteController.PrimaryMode.HOLD && !flag && !playerPhysicsSimulator.isInitialEnabled() && playerPhysicsSimulator.isEnabled()) || (this.enabled
               && playerPhysicsSimulator.isEnabled()
               && (law.getMode() == FlightRouteController.PrimaryMode.STOP || law.getMode() == FlightRouteController.PrimaryMode.HOLD)
               && playerPhysicsSimulator.getPosition().subtract(this.position).horizontalDistance() < 0.6
               && Math.abs(playerPhysicsSimulator.getDistanceAlternate() - this.position.y) < 0.1);
      }
   }

   double computeDistance(double doubleVal, FlightRouteVariant variant) {
      double value = this.flightState.resolveSplineRoute(Math.max(doubleVal, variant.getFrom()), variant.getCaution());
      return doubleVal >= variant.getFrom()
         ? value
         : Math.min(FlightSplineRoute.resolveFlightSplineRoute(this.flightState, doubleVal, 0, 2, null), value + 0.09 * (variant.getFrom() - doubleVal));
   }

   boolean isPlayerPhysicsSimulatorSecondary(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, double doubleVal) {
      if (doubleVal > 0.0) {
         return false;
      } else {
         Vec3 vec2 = playerPhysicsSimulator.getPosition().subtract(vec).multiply(1.0, 0.0, 1.0);
         double horizDist = vec2.add(playerPhysicsSimulator.getAlternatePosition()).horizontalDistance();
         return horizDist > 0.0 && vec2.horizontalDistance() >= horizDist * 0.4;
      }
   }

   WalkPathExecutor.Controls resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, float floatVal, FlightRouteLaw law, FlightRouteVariant variant, boolean flag, boolean flag2) {
      double horizDist = playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
      double compactFactor = (double)playerPhysicsSimulator.getCompactFactor();
      FlightSplineRoute.Stop stop = this.flightState.resolveStop(law.getSegment());
      double value = COMPANION.resolveDistance(stop.getDistance() - law.getDistance() - 1.0, compactFactor);
      double value2 = Math.min(this.computeDistance(law.getDistance(), variant), value);
      double value3 = Math.min(value2, this.computeDistance(law.getDistance() + horizDist, variant));
      if (this.flightState.resolveSlopeProfile(law.getSegment()) == FlightSplineRoute.SlopeProfile.STEEP) {
         double value4 = this.flightState.resolvePositionAlt(playerPhysicsSimulator.getPosition(), law.getSegment());
         double value5 = COMPANION.resolveDistancePrimary(playerPhysicsSimulator);
         boolean matched = ((Vec3)this.flightState.getDistance().get(law.getSegment() + 1)).y >= ((Vec3)this.flightState.getDistance().get(law.getSegment())).y;
         double value6 = matched ? value4 - value5 : value5 - (value4 + 0.4);
         boolean matched2 = law.getHeld().getForward() == 0 && law.getHeld().getStrafe() == 0;
         boolean matched3 = law.getVertical() != 0 || Math.abs(playerPhysicsSimulator.getSecondaryPosition().y) > 0.02;
         if (value6 > 0.5 || matched2 && matched3 && value6 > 0.15) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         }
      }

      Vec3 vec = this.computePosition(playerPhysicsSimulator, law, variant).subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
      double value7 = value3;
      boolean matched4 = this.computeDistance(law.getDistance() + 1.0 + 1.0 + 0.1, variant) < 0.45;
      double value8 = horizDist > 0.001 && vec.lengthSqr() > 1.0E-8
         ? Math.toDegrees(Math.acos(RangesKt.coerceIn(playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0).dot(vec) / (horizDist * vec.length()), -1.0, 1.0)))
         : 0.0;
      boolean matched5 = value8 > 15.0 && value8 <= 90.0;
      if (value3 < 0.45 && matched4 && !matched5 && horizDist <= value2 + 0.08) {
         boolean matched6 = law.getHeld().getForward() != 0 || law.getHeld().getStrafe() != 0;
         if (matched6 ? horizDist >= value3 + 0.05 : horizDist >= Math.max(value3 - 0.05, 0.05)) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         }

         value7 = 0.55;
      }

      Vec3 vec2 = vec.lengthSqr() < 1.0E-8 ? Vec3.ZERO : vec.normalize().scale(value7);
      Vec3 vec3 = vec2;
      float amount = vec2.lengthSqr() < 1.0E-8 ? floatVal : COMPANION.computeFactor(vec2);
      List list = horizDist < 0.15
         ? (
            !flag2
               ? secondaryItems
               : (
                  Math.abs(Mth.wrapDegrees(amount - floatVal)) <= 100.0F
                     ? primaryItems
                     : (this.isPlayerPhysicsSimulatorAlt(playerPhysicsSimulator, law, floatVal) ? secondaryItems : CollectionsKt.listOf(TuplesKt.to(0, 0)))
               )
         )
         : (horizDist > value2 + 0.08 && horizDist > 0.05 ? secondaryItems : (playerPhysicsSimulator.isInternalEnabled() ? items : primaryItems));
      boolean matched7 = flag && (playerPhysicsSimulator.isInternalEnabled() || value3 - horizDist > 0.12) && Math.abs(Mth.wrapDegrees(amount - floatVal)) < 30.0F;
      float amount2 = floatVal;
      WalkPathExecutor.Controls held = law.getHeld();
      boolean matched8 = matched7;
      WalkPathExecutor.Controls before = law.getBefore();
      Vec3 vec4 = playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0);
      double compactFactor2 = (double)playerPhysicsSimulator.getCompactFactor();
      boolean isEnabled = playerPhysicsSimulator.isEnabled(matched7);
      boolean matched9 = !matched7 && !playerPhysicsSimulator.isInternalEnabled() && isEnabled;
      WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

      for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();
         if (idx <= 0 || !matched9) {
            Vec3 vec5 = vec4.add(COMPANION.resolvePosition(idx, index, amount2, idx > 0 && isEnabled, compactFactor2)).scale(0.91);
            boolean matched10 = idx != held.getForward() || index != held.getStrafe();
            boolean matched11 = matched10 && before != null && idx == before.getForward() && index == before.getStrafe();
            double value9 = (matched10 ? 6.0E-4 : 0.0) + (matched11 ? 0.005 : 0.0);
            double value10 = vec5.distanceToSqr(vec3) + value9;
            if (value10 < POSITIVE_INFINITY) {
               POSITIVE_INFINITY = value10;
               controls = new WalkPathExecutor.Controls(idx, index, matched8 && idx > 0);
            }
         }
      }

      return controls;
   }


   List resolveItems(FlightRouteController.PositionEntry positionEntry, FlightRouteVariant variant) {
      FlightRouteController.Mode primaryNestedState2 = positionEntry.getPrimaryNestedState();
      double value = Double.isNaN(positionEntry.getDistance()) ? this.primaryStateValue.getDistance() : positionEntry.getDistance() - 4.0;
      double value2 = variant.getCaution() > 0 ? Math.min(variant.getFrom(), value) : value;
      FlightRouteVariant variant2 = FlightRouteVariant.copyWithDefaults(variant, 0, value2, null, 0.0, 0.0, false, false, false, 125, null);
      boolean flag = this.flightState.resolveSlopeProfile(this.primaryStateValue.getSegment()) == FlightSplineRoute.SlopeProfile.STEEP
         || this.flightState.resolveSlopeProfile(this.primaryStateValue.getSegment() + 1) == FlightSplineRoute.SlopeProfile.STEEP;
      List list = this.primaryEnabled && this.primaryStateValue.getMode() == FlightRouteController.PrimaryMode.TAKEOFF && !variant.isStillTakeoff()
         ? CollectionsKt.listOf(FlightRouteVariant.copyWithDefaults(variant2, 0, 0.0, null, 0.0, 0.0, false, true, false, 191, null))
         : CollectionsKt.emptyList();

      List list2 = CollectionsKt.plus(
         list,
         switch (primaryNestedState2 == null ? -1 : FlightRouteController.PrimaryStateData.COUNT_ARRAY[primaryNestedState2.ordinal()]) {
            case -1, 5, 6, 7 -> {
               FlightRouteVariant[] variants = new FlightRouteVariant[]{
                  FlightRouteVariant.copyWithDefaults(variant2, 1, 0.0, null, 0.0, 0.0, false, false, false, 254, null),
                  FlightRouteVariant.copyWithDefaults(variant2, 2, 0.0, null, 0.0, 0.02, false, false, false, 238, null),
                  FlightRouteVariant.copyWithDefaults(variant2, 2, 0.0, null, 0.0, 0.02, true, false, false, 198, null)
               };
               yield CollectionsKt.listOf(variants);
            }
            default -> throw new NoWhenBranchMatchedException();
            case 1 -> {
               FlightRouteVariant[] variants2 = new FlightRouteVariant[]{
                  FlightRouteVariant.copyWithDefaults(variant2, 0, 0.0, FlightRouteController.SecondaryMode.TIGHT, 0.0, 0.0, false, false, false, 251, null),
                  FlightRouteVariant.copyWithDefaults(variant2, 0, 0.0, FlightRouteController.SecondaryMode.EARLY, 0.0, 0.0, false, false, false, 251, null),
                  FlightRouteVariant.copyWithDefaults(variant2, 0, 0.0, FlightRouteController.SecondaryMode.LEVEL, 0.0, 0.0, false, false, false, 251, null),
                  FlightRouteVariant.copyWithDefaults(variant2, 1, 0.0, FlightRouteController.SecondaryMode.TIGHT, 0.0, 0.0, false, false, false, 250, null)
               };
               yield CollectionsKt.listOf(variants2);
            }
            case 2, 3, 4 -> {
               Collection collection = flag
                  ? CollectionsKt.listOf(FlightRouteVariant.copyWithDefaults(variant2, 0, 0.0, FlightRouteController.SecondaryMode.EARLY, 0.0, 0.0, false, false, false, 251, null))
                  : CollectionsKt.emptyList();
               FlightRouteVariant[] variants3 = new FlightRouteVariant[8];
               variants3[0] = FlightRouteVariant.copyWithDefaults(variant2, 1, 0.0, null, 0.0, 0.0, false, false, false, 254, null);
               variants3[1] = FlightRouteVariant.copyWithDefaults(variant2, 1, 0.0, null, 0.5, 0.0, false, false, false, 246, null);
               variants3[2] = FlightRouteVariant.copyWithDefaults(variant2, 1, 0.0, null, -0.5, 0.0, false, false, false, 246, null);
               variants3[3] = FlightRouteVariant.copyWithDefaults(variant2, 1, 0.0, null, 0.0, 0.02, true, false, false, 198, null);
               variants3[4] = FlightRouteVariant.copyWithDefaults(variant2, 2, 0.0, null, 0.0, 0.02, false, false, false, 238, null);
               FlightRouteController.SecondaryMode TIGHT = FlightRouteController.SecondaryMode.TIGHT;
               variants3[5] = FlightRouteVariant.copyWithDefaults(variant2, 2, 0.0, TIGHT, 0.0, 0.02, false, false, false, 234, null);
               variants3[6] = FlightRouteVariant.copyWithDefaults(variant2, 2, 0.0, null, 0.0, 0.02, true, false, false, 198, null);
               TIGHT = FlightRouteController.SecondaryMode.TIGHT;
               variants3[7] = FlightRouteVariant.copyWithDefaults(variant2, 2, 0.0, TIGHT, 0.0, 0.02, true, false, false, 194, null);
               yield CollectionsKt.plus(
                  CollectionsKt.plus(collection, CollectionsKt.listOf(variants3)),
                  primaryNestedState2 == FlightRouteController.Mode.MEDIUM
                     ? CollectionsKt.emptyList()
                     : CollectionsKt.listOf(FlightRouteVariant.copyWithDefaults(variant2, 2, 0.0, null, 0.0, 0.0, true, false, false, 198, null))
               );
            }
         }
      );
      Iterable iterable = CollectionsKt.plus(list2, alternateNestedState);
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         FlightRouteVariant variant3 = (FlightRouteVariant)item;
         list3.add(variant3.getCaution() == 0 ? FlightRouteVariant.copyWithDefaults(variant3, 0, 0.0, null, 0.0, 0.0, false, false, false, 253, null) : variant3);
      }

      iterable = CollectionsKt.distinct((List)list3);
      list3 = new ArrayList();

      for (Object item2 : iterable) {
         FlightRouteVariant variant4 = (FlightRouteVariant)item2;
         if (!Objects.equals(variant4, variant)) {
            list3.add(item2);
         }
      }

      return (List)list3;
   }

   public final Vec3 getSecondaryPosition() {
      return this.secondaryPosition;
   }

   int resolveCount(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law, FlightSplineRoute.Stop stop, double doubleVal) {
      double value = COMPANION.resolveDistancePrimary(playerPhysicsSimulator);
      double value2 = COMPANION.resolveDistance(playerPhysicsSimulator);
      boolean flag = this.flightState.resolveSlopeProfile(law.getSegment()) == FlightSplineRoute.SlopeProfile.VERTICAL;
      double value3 = flag ? this.flightState.getPosition().y : stop.getPoint().y;
      if (this.enabled && stop.getShaft() == null && playerPhysicsSimulator.getPosition().subtract(this.position).horizontalDistance() < 0.5) {
         return !(playerPhysicsSimulator.getDistanceAlternate() > this.position.y + 0.01) && (!playerPhysicsSimulator.isInitialEnabled() || playerPhysicsSimulator.isEnabled()) ? 0 : -1;
      } else if (flag
         && law.getVertical() == 0
         && !this.flightState.computePosition(law.getSegment(), playerPhysicsSimulator.getPosition(), COMPANION.createPosition(playerPhysicsSimulator), playerPhysicsSimulator.getSecondaryPosition().horizontalDistance())) {
         return 0;
      } else {
         boolean matched = value < playerPhysicsSimulator.getDistanceAlternate()
            && this.flightConfig
               .canBounds(
                  new AABB(playerPhysicsSimulator.getBoundingBox().minX, value, playerPhysicsSimulator.getBoundingBox().minZ, playerPhysicsSimulator.getBoundingBox().maxX, playerPhysicsSimulator.getDistanceAlternate() - 0.001, playerPhysicsSimulator.getBoundingBox().maxZ)
               );
         if (value > playerPhysicsSimulator.getDistanceAlternate() && this.flightConfig.canBounds(playerPhysicsSimulator.getBoundingBox().move(0.0, value - playerPhysicsSimulator.getDistanceAlternate(), 0.0).inflate(0.0, -0.001, 0.0))) {
            return 0;
         } else {
            boolean matched2 = stop.getShaft() == null && !this.enabled;
            double value4 = matched2 ? value3 - 0.1 + 0.01 : value3 + 0.01;
            boolean matched3 = value < (matched2 ? value4 : value3 - 0.01) || matched;
            return law.getVertical() > 0
               ? (!(value < value4) && !matched ? 0 : 1)
               : (law.getVertical() < 0 ? (value - value2 >= value4 ? -1 : 0) : (matched3 ? 1 : (value - value2 >= value4 ? -1 : 0)));
         }
      }
   }

   public static long invokeWithDefaults(
      FlightRouteController flightRouteController, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, float floatVal, float floatVal2, boolean flag, float floatVal3, long longVal, float floatVal4, int idx, Object obj
   ) {
      if ((idx & 128) != 0) {
         floatVal4 = 1.0F;
      }

      return flightRouteController.resolveTimestamp(movementInputDriver, playerPhysicsSimulator, floatVal, floatVal2, flag, floatVal3, longVal, floatVal4);
   }

   public FlightRouteController(FlightSplineRoute flightState2, Vec3 position2, boolean enabled2, FlightObstructionChecker flightConfig2, MovementInputDriver movementDriver2, boolean secondaryEnabled2) {
      this.flightConfig = flightConfig2;
      this.flightState = flightState2;
      this.position = position2;
      this.enabled = enabled2;
      this.movementDriver = movementDriver2;
      this.secondaryEnabled = secondaryEnabled2;
      this.stateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      this.primaryText = "idle";
      this.primaryStateValue = new FlightRouteLaw(0, 0.0, null, null, null, 0, 0.0, 0, null, 0L, false, false, false, 8191, null);
      this.nestedState = new FlightRouteVariant(0, 0.0, null, 0.0, 0.0, false, false, false, 255, null);
      this.alternateDistance = Double.NEGATIVE_INFINITY;
      this.fallbackDistance = Double.POSITIVE_INFINITY;
      this.extendedDistance = 15000.0;
   }

   static {

      COMPANION = new FlightRouteController.Companion(null);
      COUNT = 8;
      alternateNestedState = new FlightRouteVariant(0.02, true);
      Pair[] pairs = new Pair[]{TuplesKt.to(0, 0), TuplesKt.to(1, 0), TuplesKt.to(1, 1), TuplesKt.to(1, -1)};
      items = CollectionsKt.listOf(pairs);
      Collection collection = items;
      pairs = new Pair[]{TuplesKt.to(0, 1), TuplesKt.to(0, -1)};
      primaryItems = CollectionsKt.plus(collection, CollectionsKt.listOf(pairs));
      collection = primaryItems;
      pairs = new Pair[]{TuplesKt.to(-1, 0), TuplesKt.to(-1, 1), TuplesKt.to(-1, -1)};
      secondaryItems = CollectionsKt.plus(collection, CollectionsKt.listOf(pairs));
   }

   boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law) {
      double value = playerPhysicsSimulator.isEnabled() ? Math.max((double)playerPhysicsSimulator.getFactorPrimary(), 0.0) : playerPhysicsSimulator.getSecondaryPosition().y;
      double value2 = playerPhysicsSimulator.getDistanceAlternate() + (value + (double)playerPhysicsSimulator.getCompactFactor() * 3.0) * 2.5;
      double value3 = Math.max(law.getVerticalTarget(), this.flightState.resolveSplineRouteAlt(law.getDistance(), law.getDistance() + 2.0));
      return value2 > value3 + COMPANION.resolveDistance(playerPhysicsSimulator);
   }

   public static FlightRouteController.PositionEntry invokeWithDefaults(FlightRouteController flightRouteController, PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteVariant variant, int idx, boolean flag, Triple triple, int index, Object obj) {
      if ((index & 16) != 0) {
         triple = null;
      }

      return flightRouteController.resolvePlayerPhysicsSimulatorAlt(playerPhysicsSimulator, variant, idx, flag, triple);
   }

   public final double getDistanceAlt() {
      return this.distance;
   }

   FlightRouteController.StateData resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
      if (playerPhysicsSimulator.isInitialEnabled()
         && this.primaryStateValue.getMode() == FlightRouteController.PrimaryMode.CRUISE
         && this.flightState.resolveSlopeProfile(this.primaryStateValue.getSegment()) != FlightSplineRoute.SlopeProfile.VERTICAL) {
         Vec3 orNull = (Vec3)CollectionsKt.getOrNull(this.flightState.getDistance(), this.primaryStateValue.getSegment() + 1);
         if (orNull == null) {
            return null;
         } else {
            Vec3 vec = orNull;
            double value = vec.y + 0.4;
            if (COMPANION.resolveDistancePrimary(playerPhysicsSimulator) < value - COMPANION.resolveDistance(playerPhysicsSimulator) / (double)2) {
               return null;
            } else {
               Vec3 vec2 = new Vec3(playerPhysicsSimulator.getDistanceSecondary(), value, playerPhysicsSimulator.getDistanceInternal());
               return FlightObstructionChecker.canFlightObstructionCheckerAlt(this.flightConfig, playerPhysicsSimulator.getPosition(), vec2, false, false, 8, null)
                     && FlightObstructionChecker.canFlightObstructionCheckerAlt(this.flightConfig, vec2, new Vec3(vec.x, value, vec.z), false, false, 8, null)
                  ? new FlightRouteController.StateData(this.primaryStateValue.getSegment(), value)
                  : null;
            }
         }
      } else {
         return null;
      }
   }

   FlightRouteController.Decision resolvePlayerPhysicsSimulatorSecondary(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, FlightRouteVariant variant, boolean flag) {
      Float amount = this.resolveFactor(playerPhysicsSimulator, movementInputDriver, law, variant);
      Pair pair = this.resolvePair(playerPhysicsSimulator, movementInputDriver, law, flag, amount);
      Vec3 vec = (Vec3)pair.component1();
      long val = ((Number)pair.component2()).longValue();
      boolean isSplineRoute = this.flightState.isSplineRoute(law.getSegment(), this.resolveCount(variant, law.getDistance()));
      WalkPathExecutor.Controls controls = this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, playerPhysicsSimulator.getFactorAlt(), law, variant, isSplineRoute, flag);
      Pair pair2 = law.isSettle() ? TuplesKt.to(-1, COMPANION.resolveDistancePrimary(playerPhysicsSimulator)) : this.resolvePair(playerPhysicsSimulator, law, variant);
      int idx = ((Number)pair2.component1()).intValue();
      double value = ((Number)pair2.component2()).doubleValue();
      WalkPathExecutor.Controls controls2 = this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, controls, idx);
      return new FlightRouteController.Decision(
         controls2,
         FlightRouteLaw.copyWithDefaults(
            law,
            0,
            0.0,
            null,
            controls2,
            null,
            this.resolveCount(controls2),
            value,
            0,
            null,
            val,
            amount != null,
            false,
            law.isRising() && this.resolveCount(controls2) <= 0,
            151,
            null
         ),
         vec
      );
   }

   public final MovementInputDriver getMovementDriver() {
      return this.movementDriver;
   }

   public final void processPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, boolean flag) {
        FlightRouteTasks.processPlayerPhysicsSimulator(this, playerPhysicsSimulator, doubleVal, flag);
    }

   public final boolean isAlternateEnabled() {
      return this.alternateEnabled;
   }

   void processPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
      if (this.primaryStateValue.getDistance() > this.alternateDistance + 0.25) {
         this.alternateDistance = this.primaryStateValue.getDistance();
         this.secondaryCount = 0;
      } else if (this.primaryStateValue.getMode() != FlightRouteController.PrimaryMode.STOP && this.primaryStateValue.getMode() != FlightRouteController.PrimaryMode.TAKEOFF) {
         this.secondaryCount++;
         if (this.secondaryCount >= 60) {
            this.text = "no route progress at " + playerPhysicsSimulator.getPosition();
            this.secondaryCount = 0;
            this.alternateDistance = this.primaryStateValue.getDistance();
         }
      }
   }

   Pair resolvePair(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, boolean flag, Float floatVal) {
      Vec3 vec = this.resolvePosition(playerPhysicsSimulator, law);
      float amount;
      if (floatVal != null) {
         amount = floatVal;
      } else {
         Float amount2;
         if (vec != null) {
            amount2 = COMPANION.computeFactor(vec.subtract(playerPhysicsSimulator.getPosition()));
         } else {
            amount2 = null;
         }

         amount = amount2 != null ? amount2 : movementInputDriver.getNestedState().getYaw();
      }

      float amount3 = amount;
      double value = this.flightState.resolveSplineRouteNow(law.getDistance() + 8.0) - this.flightState.resolveSplineRouteNow(law.getDistance());
      float amount4 = Math.abs(value) < 0.6 ? 0.0F : RangesKt.coerceIn((float)(-Math.toDegrees(Math.atan2(value, 8.0)) * 0.5), -20.0F, 20.0F);
      return TuplesKt.to(vec, invokeWithDefaults(this, movementInputDriver, playerPhysicsSimulator, amount3, amount4, flag, 3.0F, law.getManeuver(), 0.0F, 128, null));
   }

   public static void invokeWithDefaultsAlt(FlightRouteController flightRouteController, FlightSplineRoute flightSplineRoute, Vec3 vec, boolean flag, PlayerPhysicsSimulator playerPhysicsSimulator, boolean flag2, int idx, Object obj) {
      if ((idx & 16) != 0) {
         flag2 = false;
      }

      flightRouteController.processFlightState(flightSplineRoute, vec, flag, playerPhysicsSimulator, flag2);
   }

   Vec3 computePosition(PlayerPhysicsSimulator playerPhysicsSimulator, FlightRouteLaw law, FlightRouteVariant variant) {
      double value = this.flightState.resolveSlopeProfile(law.getSegment()) == FlightSplineRoute.SlopeProfile.STEEP
         ? Math.max(law.getDistance(), this.flightState.resolvePositionNow(playerPhysicsSimulator.getPosition(), law.getSegment()))
         : law.getDistance();
      double value2 = variant.isPrecise() ? 0.5 + 1.0 * playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() : 1.0 + 2.0 * playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
      return this.resolvePosition(this.flightState.resolvePositionAlt(value + value2), law.getDistance(), variant.getLane());
   }

   public static final CharSequence resolveVarGetValPrimary(FlightRouteController.PositionEntry positionEntry) {
      return FlightRouteController.FlightPlanVariant.resolveTextPrimary(positionEntry.getNestedState()) + "=" + positionEntry.getPrimaryNestedState() + "@" + positionEntry.getCount();
   }

   WalkPathExecutor.Controls resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor.Controls controls, int idx) {
      return WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, idx > 0, idx < 0, false, false, 51, null).resolvePlayerPhysicsSimulatorPrimary(playerPhysicsSimulator);
   }

   FlightRouteController.Decision resolvePlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, boolean flag) {
      float amount;
      if (flag) {
         Float frozenYaw = law.getFrozenYaw();
         amount = frozenYaw != null ? frozenYaw : movementInputDriver.getNestedState().getYaw();
      } else {
         amount = playerPhysicsSimulator.getFactorAlt();
      }

      float amount2 = amount;
      long val = invokeWithDefaults(this, movementInputDriver, playerPhysicsSimulator, amount2, movementInputDriver.getNestedState().getPitch(), flag, 5.0F, law.getManeuver(), 0.0F, 128, null);
      Vec3 vec = playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0);
      WalkPathExecutor.Controls controls;
      if (vec.length() < 0.05) {
         controls = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      } else {
         float factorAlt = playerPhysicsSimulator.getFactorAlt();
         List list = secondaryItems;
         WalkPathExecutor.Controls held = law.getHeld();
         boolean matched = false;
         Object obj = null;
         Vec3 vec2 = playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0);
         double compactFactor = (double)playerPhysicsSimulator.getCompactFactor();
         boolean isEnabled = playerPhysicsSimulator.isEnabled(matched);
         boolean matched2 = !playerPhysicsSimulator.isInternalEnabled() && isEnabled;
         WalkPathExecutor.Controls controls2 = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

         for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
            int idx = ((Number)pair.component1()).intValue();
            int index = ((Number)pair.component2()).intValue();
            if (idx <= 0 || !matched2) {
               Vec3 vec3 = vec2.add(COMPANION.resolvePosition(idx, index, factorAlt, idx > 0 && isEnabled, compactFactor)).scale(0.91);
               boolean matched3 = idx != held.getForward() || index != held.getStrafe();
               boolean matched4 = matched3 && obj != null && idx == ((WalkPathExecutor.Controls)obj).getForward() && index == ((WalkPathExecutor.Controls)obj).getStrafe();
               double value = (matched3 ? 6.0E-4 : 0.0) + (matched4 ? 0.005 : 0.0);
               double value2 = (vec3.dot(vec) < 0.0 ? Double.POSITIVE_INFINITY : vec3.lengthSqr()) + value;
               if (value2 < POSITIVE_INFINITY) {
                  POSITIVE_INFINITY = value2;
                  controls2 = new WalkPathExecutor.Controls(idx, index, false);
               }
            }
         }

         controls = controls2;
      }

      WalkPathExecutor.Controls controls3 = controls;
      boolean matched5 = !playerPhysicsSimulator.isInitialEnabled() && !playerPhysicsSimulator.isEnabled() && (playerPhysicsSimulator.isStateFallback() || this.secondaryEnabled && !playerPhysicsSimulator.isFilteredEnabled());
      WalkPathExecutor.Controls controls4 = WalkPathExecutor.Controls.copyWithDefaults(controls3, 0, 0, matched5, false, false, false, 51, null);
      return new FlightRouteController.Decision(
         controls4,
         FlightRouteLaw.copyWithDefaults(law, 0, 0.0, null, controls4, null, 0, 0.0, 0, flag ? amount2 : null, val, false, false, false, 7383, null),
         playerPhysicsSimulator.getPosition()
      );
   }

   WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorExtra(PlayerPhysicsSimulator playerPhysicsSimulator, float floatVal, Vec3 vec, double doubleVal, int idx) {
      Vec3 vec2 = COMPANION.createPosition(playerPhysicsSimulator).subtract(vec).multiply(1.0, 0.0, 1.0);
      if (vec2.horizontalDistance() <= doubleVal) {
         return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      } else {
         double compactFactor = (double)playerPhysicsSimulator.getCompactFactor();
         boolean isEnabled = playerPhysicsSimulator.isEnabled(false);
         double[] doubleVals = new double[secondaryItems.size()];
         double[] doubleVals2 = new double[secondaryItems.size()];
         double[] doubleVals3 = new double[secondaryItems.size()];
         double[] doubleVals4 = new double[secondaryItems.size()];
         int index = 0;

         for (int i = secondaryItems.size(); index < i; index++) {
            Pair pair = (Pair)secondaryItems.get(index);
            int index2 = ((Number)pair.component1()).intValue();
            int index3 = ((Number)pair.component2()).intValue();
            Vec3 vec3 = COMPANION.resolvePosition(index2, index3, floatVal, false, compactFactor).scale(11.11111111111111);
            doubleVals[index] = vec3.x;
            doubleVals2[index] = vec3.z;
            Vec3 vec4 = index2 > 0 && isEnabled ? COMPANION.resolvePosition(index2, index3, floatVal, true, compactFactor).scale(11.11111111111111) : vec3;
            doubleVals3[index] = vec4.x;
            doubleVals4[index] = vec4.z;
         }

         index = 0;
         double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
         int index4 = idx >= 3 ? secondaryItems.size() : 1;
         int index5 = 0;

         for (int j = secondaryItems.size(); index5 < j; index5++) {
            int index6 = 0;

            for (int k = secondaryItems.size(); index6 < k; index6++) {
               for (int m = 0; m < index4; m++) {
                  double value = vec2.x + doubleVals3[index5] + doubleVals[index6] + doubleVals[m];
                  double value2 = vec2.z + doubleVals4[index5] + doubleVals2[index6] + doubleVals2[m];
                  double value3 = vec2.x + doubleVals3[index5];
                  double value4 = vec2.z + doubleVals4[index5];
                  double value5 = value * value
                     + value2 * value2
                     + (index5 != 0 ? 0.003 : 0.0)
                     + (index6 != 0 ? 0.0036 : 0.0)
                     + (m != 0 ? 0.0042 : 0.0)
                     + 1.0E-6 * (value3 * value3 + value4 * value4);
                  if (value5 < POSITIVE_INFINITY) {
                     POSITIVE_INFINITY = value5;
                     index = index5;
                  }
               }
            }
         }

         Pair pair2 = (Pair)secondaryItems.get(index);
         int index7 = ((Number)pair2.component1()).intValue();
         int index8 = ((Number)pair2.component2()).intValue();
         return new WalkPathExecutor.Controls(index7, index8);
      }
   }

   public final void processFlightState(FlightSplineRoute flightState2, Vec3 position2, boolean enabled2, PlayerPhysicsSimulator playerPhysicsSimulator, boolean primaryEnabled2) {
      this.flightState = flightState2;
      this.position = position2;
      this.enabled = enabled2;
      this.primaryEnabled = primaryEnabled2;
      this.secondaryEnabled = !primaryEnabled2 && !playerPhysicsSimulator.isInitialEnabled() && !playerPhysicsSimulator.isEnabled();
      double horizDist = playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
      FlightSplineRoute.Projection projection = flightState2.resolveProjection(playerPhysicsSimulator.getPosition(), COMPANION.createPosition(playerPhysicsSimulator), horizDist, 0);
      Vec3 vec = flightState2.resolvePosition(playerPhysicsSimulator.getPosition(), projection.getDistance() + 2.0, 1.5);
      boolean flag = vec != null
         && Math.abs(Mth.wrapDegrees(COMPANION.computeFactor(vec.subtract(playerPhysicsSimulator.getPosition())) - this.movementDriver.getNestedState().getYaw())) > 35.0F;
      boolean matched = this.primaryStateValue.getMode() == FlightRouteController.PrimaryMode.STOP
         && flightState2.resolveStop(projection.getSegment()).getShaft() == null
         && position2.subtract(playerPhysicsSimulator.getPosition()).horizontalDistance() <= 8.0;
      FlightRouteController.PrimaryMode primaryMode = this.primaryStateValue.getMode() == FlightRouteController.PrimaryMode.TAKEOFF ? FlightRouteController.PrimaryMode.TAKEOFF : (matched ? FlightRouteController.PrimaryMode.STOP : FlightRouteController.PrimaryMode.CRUISE);
      FlightRouteLaw primaryStateValue2 = this.primaryStateValue;
      int segment = projection.getSegment();
      double distance2 = projection.getDistance();
      double value = COMPANION.resolveDistancePrimary(playerPhysicsSimulator);
      long val = this.primaryStateValue.getManeuver() + (long)(flag ? 1 : 0);
      this.primaryStateValue = FlightRouteLaw.copyWithDefaults(primaryStateValue2, segment, distance2, primaryMode, null, null, 0, value, 0, null, val, false, false, false, 7352, null);
      this.nestedState = new FlightRouteVariant(0, 0.0, null, 0.0, 0.0, false, false, false, 255, null);
      this.primaryCount = 0;
      this.fallbackEnabled = false;
      this.alternateDistance = Double.NEGATIVE_INFINITY;
      this.secondaryCount = 0;
      this.alternateCount = 0;
      this.fallbackDistance = Double.POSITIVE_INFINITY;
      this.alternatePosition = null;
   }

   public final int getCountAlt() {
      return this.count;
   }

   public final int getCountPrimary() {
      return this.primaryStateValue.getSegment();
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   FlightSplineRoute.Stop resolvePlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator) {
      FlightSplineRoute.Stop stop = this.flightState.resolveStop(this.primaryStateValue.getSegment());
      if (stop.getDistance() - this.primaryStateValue.getDistance() >= 5.0) {
         return null;
      } else {
         return FlightObstructionChecker.canFlightObstructionCheckerAlt(this.flightConfig, playerPhysicsSimulator.getPosition(), stop.getPoint(), false, false, 8, null) ? stop : null;
      }
   }

   boolean isState(FlightRouteController.PositionEntry positionEntry, boolean flag) {
      if (positionEntry.getNestedState().isHold()) {
         return true;
      } else {
         PlayerPhysicsSimulator primaryPosition2 = positionEntry.getPrimaryPosition();
         if (primaryPosition2 == null) {
            return false;
         } else {
            PlayerPhysicsSimulator playerPhysicsSimulator = primaryPosition2;
            if (playerPhysicsSimulator.getSecondaryPosition().horizontalDistanceSqr() < 0.0025000000000000005 && Math.abs(playerPhysicsSimulator.getSecondaryPosition().y) < 0.02) {
               return true;
            } else {
               FlightRouteVariant variant = alternateNestedState;
               Triple triple = null;
               MovementInputDriver primaryMovementDriver = positionEntry.getPrimaryMovementDriver();
               if (primaryMovementDriver == null) {
                  String str = "Required value was null.";
                  throw new IllegalStateException(str.toString());
               } else {
                  FlightRouteLaw stateValue2 = positionEntry.getStateValue();
                  if (stateValue2 == null) {
                     String text2 = "Required value was null.";
                     throw new IllegalStateException(text2.toString());
                  } else {
                     triple = new Triple(
                        playerPhysicsSimulator,
                        primaryMovementDriver,
                        FlightRouteLaw.copyWithDefaults(stateValue2, 0, 0.0, null, null, null, 0, 0.0, 0, null, 0L, false, false, false, 7935, null)
                     );
                     return this.resolvePlayerPhysicsSimulatorAlt(playerPhysicsSimulator, variant, 18, flag, triple).isState();
                  }
               }
            }
         }
      }
   }

   int resolveCount(FlightRouteVariant variant, double doubleVal) {
      return doubleVal >= variant.getFrom() ? variant.getCaution() : 0;
   }

   boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
      double horizDist = playerPhysicsSimulator.getPosition().subtract(this.position).horizontalDistance();
      if (this.enabled) {
         return playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isInitialEnabled() && horizDist <= 0.6 && Math.abs(playerPhysicsSimulator.getDistanceAlternate() - this.position.y) <= 0.1;
      } else if (this.primaryStateValue.getMode() == FlightRouteController.PrimaryMode.STOP
         && playerPhysicsSimulator.isInitialEnabled()
         && this.primaryStateValue.getVertical() == 0
         && !(Math.abs(playerPhysicsSimulator.getSecondaryPosition().y) > 0.02)) {
         double horizDist2 = playerPhysicsSimulator.getSecondaryPosition().horizontalDistance();
         Vec3 vec = COMPANION.createPosition(playerPhysicsSimulator);
         return horizDist2 < 0.15 && vec.subtract(this.position).horizontalDistance() <= 0.35 && vec.y >= this.position.y - 0.1 && vec.y <= this.position.y + 0.45;
      } else {
         return false;
      }
   }

   public final double getSecondaryDistance() {
      return this.secondaryDistance;
   }


   FlightRouteController.Decision resolvePlayerPhysicsSimulatorAlternate(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, FlightRouteLaw law, FlightRouteVariant variant, boolean flag) {
      Float amount = this.resolveFactor(playerPhysicsSimulator, movementInputDriver, law, variant);
      Pair pair = this.resolvePair(playerPhysicsSimulator, movementInputDriver, law, flag, amount);
      Vec3 vec = (Vec3)pair.component1();
      long val = ((Number)pair.component2()).longValue();
      boolean matched = this.primaryEnabled && !variant.isStillTakeoff() && playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() >= 0.05;
      WalkPathExecutor.Controls controls = playerPhysicsSimulator.isEnabled() && !matched
         ? new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
         : this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, playerPhysicsSimulator.getFactorAlt(), law, variant, matched, flag);
      boolean matched2 = playerPhysicsSimulator.isStateFallback() || !playerPhysicsSimulator.isFilteredEnabled();
      boolean matched3 = matched2 && playerPhysicsSimulator.isStateFallback() && (variant.getVertical() == FlightRouteController.SecondaryMode.TIGHT || this.isPlayerPhysicsSimulator(playerPhysicsSimulator, law));
      WalkPathExecutor.Controls controls2 = WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, matched2, matched3, false, false, 51, null);
      double value = law.getTakeoffTick() < 0 ? playerPhysicsSimulator.getDistanceAlternate() + (playerPhysicsSimulator.isEnabled() ? 1.1 : 0.0) : law.getVerticalTarget();
      int idx = matched3 ? -1 : (matched2 ? 1 : 0);
      int index = law.getTakeoffTick() + 1;
      FlightRouteController.PrimaryMode TAKEOFF = FlightRouteController.PrimaryMode.TAKEOFF;
      boolean matched4 = amount != null;
      return new FlightRouteController.Decision(
         controls2, FlightRouteLaw.copyWithDefaults(law, 0, 0.0, TAKEOFF, controls2, null, idx, value, index, null, val, matched4, matched3, false, 4371, null), vec
      );
   }

   public final Vec3 getPosition() {
      return this.position;
   }

   public static final CharSequence resolveCharSequence(FlightRouteController.PositionEntry positionEntry) {
      return positionEntry.getPrimaryNestedState() + "@" + positionEntry.getCount();
   }

   public static enum Mode {
      WALL,
      FLOOR,
      UNLOADED,
      MEDIUM,
      CLEARANCE,
      STOP,
      STALL;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static enum PrimaryMode {
      TAKEOFF,
      CRUISE,
      STOP,
      SHAFT,
      HOLD;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum SecondaryMode {
      STANDARD,
      TIGHT,
      EARLY,
      LEVEL;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class PositionEntry {
      public final FlightRouteVariant nestedState;
      public FlightRouteController.Mode primaryNestedState;
      public int count;
      public double distance;
      public FlightRouteController.Decision secondaryNestedState;
      public MovementInputDriver movementDriver;
      public Vec3 position;
      public PlayerPhysicsSimulator primaryPosition;
      public MovementInputDriver primaryMovementDriver;
      public FlightRouteLaw stateValue;

      public PositionEntry(FlightRouteVariant nestedState2) {
         this.nestedState = nestedState2;
         this.count = -1;
         this.distance = Double.NaN;
      }

      public final FlightRouteVariant getNestedState() {
         return this.nestedState;
      }

      public final FlightRouteController.Mode getPrimaryNestedState() {
         return this.primaryNestedState;
      }

      public final void setPrimaryNestedState(FlightRouteController.Mode primaryNestedState2) {
         this.primaryNestedState = primaryNestedState2;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final void setDistance(double distance2) {
         this.distance = distance2;
      }

      public final FlightRouteController.Decision getSecondaryNestedState() {
         return this.secondaryNestedState;
      }

      public final void setSecondaryNestedState(FlightRouteController.Decision secondaryNestedState2) {
         this.secondaryNestedState = secondaryNestedState2;
      }

      public final MovementInputDriver getMovementDriver() {
         return this.movementDriver;
      }

      public final void setMovementDriver(MovementInputDriver movementDriver2) {
         this.movementDriver = movementDriver2;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final void setPosition(Vec3 position2) {
         this.position = position2;
      }

      public final PlayerPhysicsSimulator getPrimaryPosition() {
         return this.primaryPosition;
      }

      public final void setPrimaryPosition(PlayerPhysicsSimulator primaryPosition2) {
         this.primaryPosition = primaryPosition2;
      }

      public final MovementInputDriver getPrimaryMovementDriver() {
         return this.primaryMovementDriver;
      }

      public final void setPrimaryMovementDriver(MovementInputDriver primaryMovementDriver2) {
         this.primaryMovementDriver = primaryMovementDriver2;
      }

      public final FlightRouteLaw getStateValue() {
         return this.stateValue;
      }

      public final void setStateValue(FlightRouteLaw stateValue2) {
         this.stateValue = stateValue2;
      }

      public final boolean isState() {
         return this.primaryNestedState == null;
      }
   }

   public static final class StateData {
      public final int count;
      public final double distance;

      public StateData(int count2, double distance2) {
         this.count = count2;
         this.distance = distance2;
      }

      public final int getCount() {
         return this.count;
      }

      public final double getDistance() {
         return this.distance;
      }
   }

   public static final class Decision {
      public final WalkPathExecutor.Controls controls;
      public final FlightRouteLaw next;
      public final Vec3 pursuit;

      public Decision(WalkPathExecutor.Controls controls2, FlightRouteLaw next2, Vec3 pursuit2) {
         this.controls = controls2;
         this.next = next2;
         this.pursuit = pursuit2;
      }

      public final WalkPathExecutor.Controls getControls() {
         return this.controls;
      }

      public final FlightRouteLaw getNext() {
         return this.next;
      }

      public final Vec3 getPursuit() {
         return this.pursuit;
      }

      public final FlightRouteController.Decision createTarget(WalkPathExecutor.Controls controls2, FlightRouteLaw law, Vec3 vec) {
         return new FlightRouteController.Decision(controls2, law, vec);
      }

      public static FlightRouteController.Decision copyWithDefaults(FlightRouteController.Decision decision, WalkPathExecutor.Controls controls2, FlightRouteLaw law, Vec3 vec, int idx, Object obj) {
         if ((idx & 1) != 0) {
            controls2 = decision.controls;
         }

         if ((idx & 2) != 0) {
            law = decision.next;
         }

         if ((idx & 4) != 0) {
            vec = decision.pursuit;
         }

         return decision.createTarget(controls2, law, vec);
      }

      @Override
      public String toString() {
         Vec3 pursuit2 = this.pursuit;
         FlightRouteLaw next2 = this.next;
         WalkPathExecutor.Controls controls2 = this.controls;
         return "Decision(controls=" + controls2 + ", next=" + next2 + ", pursuit=" + pursuit2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.controls.hashCode();
         idx = idx * 31 + this.next.hashCode();
         return idx * 31 + (this.pursuit == null ? 0 : this.pursuit.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightRouteController.Decision)) {
            return false;
         } else {
            FlightRouteController.Decision decision = (FlightRouteController.Decision)other;
            if (!Objects.equals(this.controls, decision.controls)) {
               return false;
            } else {
               return (Objects.equals(this.next, decision.next)) && (Objects.equals(this.pursuit, decision.pursuit));
            }
         }
      }
   }


   public static final class PrimaryStateData {
      public static final int[] COUNT_ARRAY;
      public static final int[] PRIMARY_COUNT_ARRAY;
      public static final int[] SECONDARY_COUNT_ARRAY;

      static {
         int[] idxs = new int[FlightRouteController.Mode.values().length];

         try {
            idxs[FlightRouteController.Mode.FLOOR.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[FlightRouteController.Mode.WALL.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[FlightRouteController.Mode.CLEARANCE.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[FlightRouteController.Mode.MEDIUM.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[FlightRouteController.Mode.UNLOADED.ordinal()] = 5;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[FlightRouteController.Mode.STOP.ordinal()] = 6;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[FlightRouteController.Mode.STALL.ordinal()] = 7;
         } catch (NoSuchFieldError ex7) {
         }

         COUNT_ARRAY = idxs;
         idxs = new int[FlightRouteController.PrimaryMode.values().length];

         try {
            idxs[FlightRouteController.PrimaryMode.TAKEOFF.ordinal()] = 1;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[FlightRouteController.PrimaryMode.CRUISE.ordinal()] = 2;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[FlightRouteController.PrimaryMode.STOP.ordinal()] = 3;
         } catch (NoSuchFieldError ex10) {
         }

         try {
            idxs[FlightRouteController.PrimaryMode.SHAFT.ordinal()] = 4;
         } catch (NoSuchFieldError ex11) {
         }

         try {
            idxs[FlightRouteController.PrimaryMode.HOLD.ordinal()] = 5;
         } catch (NoSuchFieldError ex12) {
         }

         PRIMARY_COUNT_ARRAY = idxs;
         idxs = new int[FlightRouteController.SecondaryMode.values().length];

         try {
            idxs[FlightRouteController.SecondaryMode.EARLY.ordinal()] = 1;
         } catch (NoSuchFieldError ex13) {
         }

         SECONDARY_COUNT_ARRAY = idxs;
      }
   }

   public static final class Companion {
      public final double resolveDistance(double doubleVal, double doubleVal2) {
         if (doubleVal <= 0.0) {
            return 0.0;
         } else {
            double value = 0.0;
            double value2 = 0.0;
            value2 = 1.09;
            if (this.resolveDistancePrimary(value2, doubleVal2) + value2 <= doubleVal) {
               return value2;
            } else {
               byte sizeDp = 14;

               for (int i = 0; i < sizeDp; i++) {
                  double value3 = (value + value2) * 0.5;
                  if (FlightRouteController.COMPANION.resolveDistancePrimary(value3, doubleVal2) + value3 <= doubleVal) {
                     value = value3;
                  } else {
                     value2 = value3;
                  }
               }

               return value;
            }
         }
      }

      public final double computeDistance(PlayerPhysicsSimulator playerPhysicsSimulator) {
         double value = Math.max((double)playerPhysicsSimulator.getFactorPrimary(), 0.0);
         double value2 = 0.0;
         value2 = value;
         double value3 = 0.0;
         byte sizeDp = 2;

         for (int i = 0; i < sizeDp; i++) {
            value3 += value2;
            value2 = (value2 - 0.08) * 0.98;
            if (value3 <= 0.0) {
               value3 = 0.0;
               value2 = 0.0;
            }
         }

         if (value3 <= 0.0) {
            value2 = value;
         }

         return value3 + (value2 + (double)playerPhysicsSimulator.getCompactFactor() * 3.0) * 2.5;
      }

      public final float computeFactor(Vec3 vec) {
         return (float)Math.toDegrees(Math.atan2(-vec.x, vec.z));
      }

      public final double resolveDistance(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return (double)playerPhysicsSimulator.getCompactFactor() * 3.0 * 2.5;
      }

      public final double resolveDistancePrimary(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return playerPhysicsSimulator.isInitialEnabled() ? playerPhysicsSimulator.getDistanceAlternate() + playerPhysicsSimulator.getSecondaryPosition().y * 2.5 : playerPhysicsSimulator.getDistanceAlternate();
      }

      public final double resolveDistanceAlt(LocalPlayer player) {
         PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(player.level(), player);
         playerPhysicsSimulator.applyPlayer(player);
         playerPhysicsSimulator.setCachedEnabled(true);
         return RangesKt.coerceIn(this.computeDistance(playerPhysicsSimulator), 0.5, 8.0);
      }

      public final Vec3 resolvePosition(int idx, int index, float floatVal, boolean flag, double doubleVal) {
         if (idx == 0 && index == 0) {
            return Vec3.ZERO;
         } else {
            boolean matched = idx != 0 && index != 0;
            double value = (matched ? 1.0 : 0.98) * doubleVal * (flag ? 2.0 : 1.0);
            double value2 = Math.hypot((double)index, (double)idx);
            double value3 = (double)index / value2 * value;
            double value4 = (double)idx / value2 * value;
            double value5 = Math.toRadians((double)floatVal);
            double value6 = Math.sin(value5);
            double value7 = Math.cos(value5);
            return new Vec3(value3 * value7 - value4 * value6, 0.0, value4 * value7 + value3 * value6);
         }
      }

      public final double resolveDistancePrimary(double doubleVal, double doubleVal2) {
         double value = 0.0;
         value = doubleVal;
         double value2 = 0.0;
         double value3 = doubleVal2 * 0.98;
         byte sizeDp = 40;

         for (int i = 0; i < sizeDp; i++) {
            if (value <= value3) {
               return value2 + value * 0.5;
            }

            value2 += value - value3;
            value = (value - value3) * 0.91;
         }

         return value2;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final Vec3 createPosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return new Vec3(
            playerPhysicsSimulator.getDistanceSecondary() + playerPhysicsSimulator.getSecondaryPosition().x * 11.11111111111111,
            this.resolveDistancePrimary(playerPhysicsSimulator),
            playerPhysicsSimulator.getDistanceInternal() + playerPhysicsSimulator.getSecondaryPosition().z * 11.11111111111111
         );
      }
   }

   public final static class FlightPlanVariant {
      private static final String resolveText(Object obj) {
         String str = (KotlinReflectBridge.StringsKt_replace$default(
               KotlinStdlib.replaceString(KotlinStdlib.replaceString(KotlinStdlib.replaceString(KotlinStdlib.replaceString(KotlinStdlib.replaceString(KotlinStdlib.replaceString(StringsKt.removePrefix(obj.toString(), "Variant("), "caution=0, ", "", false, 4), "from=0.0, ", "", false, 4), "vertical=STANDARD, ", "", false, 4), "lane=0.0, ", "", false, 4), "margin=0.12, ", "", false, 4), "precise=false, ", "", false, 4),
               "stillTakeoff=false, ",
               "",
               false,
               4,
               null
            )).replace("hold=false", "");
         char[] chs = new char[]{',', ' ', ')'};
         CharSequence text2 = StringsKt.trimEnd(str, chs);
         Object item;
         if (text2.length() == 0) {
            item = "default";
         } else {
            item = text2;
         }

         return (String)item;
      }

      public static final String resolveTextPrimary(Object obj) {
         return resolveText(obj);
      }
   }
}
