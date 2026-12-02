package zip.nebula.client.util.pathfinding.walk;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

/** Extracted helper routines for {@link WalkPathExecutor}. */
final class WalkPathExecutorTasks {
    private WalkPathExecutorTasks() {}

    static WalkPathCandidate resolveTarget(WalkPathExecutor self, AlternatePositionEntry alternatePositionEntry, Double doubleVal) {
      boolean flag = false;
      AlternatePositionEntry alternatePositionEntry2 = alternatePositionEntry;
      boolean matched = alternatePositionEntry.getNestedState().resolveCount(0) == WalkPathModels.PrimaryMode.COAST
         || alternatePositionEntry.getNestedState().getStateValue() == WalkPathModels.PrimaryMode.BRAKE
         || alternatePositionEntry.getNestedState().getStateValue() == WalkPathModels.PrimaryMode.SWIM && alternatePositionEntry.getNestedState().getPrimaryStateValue() == WalkPathModels.Mode.COAST;
      boolean matched2 = self.resolveCount(alternatePositionEntry.getPosition(), alternatePositionEntry.getCount()) == alternatePositionEntry.getCount();
      boolean matched3 = matched && alternatePositionEntry.getPosition().getSecondaryPosition().horizontalDistanceSqr() < 4.0E-4 && matched2;
      if (!matched3 || !alternatePositionEntry.getPosition().isEnabled() && !alternatePositionEntry.getPosition().isStatePrimary()) {
         boolean matched4 = matched3 && !alternatePositionEntry.getPosition().isEnabled() && !alternatePositionEntry.getPosition().isStatePrimary() && alternatePositionEntry.getPosition().isStateAlternate();
         boolean matched5 = (alternatePositionEntry.getNestedState().getPrimaryCount() >= 0 || alternatePositionEntry.isFallbackEnabled()) && !self.extendedEnabled;
         byte sizeDp = 80;
         boolean matched6 = Objects.equals(
               alternatePositionEntry.getNestedState(),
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
            && alternatePositionEntry.isPrimaryEnabled()
            && !self.walkConfig.getSimPlayerState().isStatePrimary();
         long val = 0L;

         while (alternatePositionEntry2.getExtendedCount() < sizeDp) {
            if (val != 0L) {
               self.primaryTimestamp = self.primaryTimestamp + (System.nanoTime() - val);
               val = 0L;
            }

            if (self.isStateSecondary()) {
               return self.resolveTarget(alternatePositionEntry2);
            }

            WalkPathModels.StepInputs stepInputs;
            double value;
            WalkPathPlanStep planStep;
            label1362: {
               stepInputs = new WalkPathModels.StepInputs(
                  self.resolveTargetAlt(alternatePositionEntry2.getNestedState(), alternatePositionEntry2.getExtendedCount()),
                  alternatePositionEntry2.getFallbackCount(),
                  alternatePositionEntry2.getPrimaryValue(),
                  alternatePositionEntry2.isCheckedEnabled(),
                  alternatePositionEntry2.isFilteredEnabled(),
                  alternatePositionEntry2.getNestedState().isEnabled() ? alternatePositionEntry2.getPrimaryFactor() : null,
                  self.resolveCount(alternatePositionEntry2.getFallbackCount())
               );
               value = alternatePositionEntry2.getPrimaryDistance();
               List items2 = alternatePositionEntry2.getItems();
               if (items2 != null) {
                  planStep = (WalkPathPlanStep)CollectionsKt.getOrNull(items2, alternatePositionEntry2.getAlternateCount());
                  if (planStep != null) {
                     WalkPathPlanStep planStep2 = planStep;
                     planStep = Objects.equals(planStep2.getInputs(), stepInputs) ? planStep2 : null;
                     break label1362;
                  }
               }

               planStep = null;
            }

            WalkPathPlanStep planStep3 = planStep;
            if (planStep3 == null) {
               alternatePositionEntry2.processTarget();
            }

            float factorAlt = alternatePositionEntry2.getPosition().getFactorAlt();
            float primaryFactor = alternatePositionEntry2.getPosition().getPrimaryFactor();
            boolean isInternalEnabled = alternatePositionEntry2.getPosition().isInternalEnabled();
            Vec3 secondaryPosition2 = alternatePositionEntry2.getPosition().getSecondaryPosition();
            boolean isEnabled = alternatePositionEntry2.getPosition().isEnabled();
            boolean isStatePrimary = alternatePositionEntry2.getPosition().isStatePrimary();
            boolean matched7 = isEnabled || isStatePrimary || alternatePositionEntry2.getPosition().isStateAlternate();
            Vec3 position2 = alternatePositionEntry2.getPosition().getPosition();
            boolean matched8 = false;
            WalkPathExecutor.Controls controls = null;
            if (planStep3 != null) {
               val = System.nanoTime();
               int alternateCount2 = alternatePositionEntry2.getAlternateCount();
               alternatePositionEntry2.setAlternateCount(alternateCount2 + 1);
               WalkPathModels.ExtendedStateData stateValue2 = alternatePositionEntry2.getStateValue();
               if ((stateValue2 != null) && (stateValue2.isEnabled())) {
                  alternateCount2 = self.secondaryCount++;
               } else {
                  alternateCount2 = self.primaryCount++;
               }

               alternatePositionEntry2.setFallbackCount(planStep3.getIndex());
               alternatePositionEntry2.setFilteredEnabled(planStep3.isSwimCapture());
               matched8 = alternatePositionEntry2.getNestedState().getStateValue() == WalkPathModels.PrimaryMode.SWIM && self.isPlayerPhysicsSimulatorPrimary(alternatePositionEntry2.getPosition()) && !alternatePositionEntry2.isFilteredEnabled();
               controls = planStep3.getControls();
               PlayerPhysicsSimulator after = planStep3.getAfter();
               if (after == null) {
                  String str = "Required value was null.";
                  throw new IllegalStateException(str.toString());
               }

               alternatePositionEntry2.setPosition(after);
               alternatePositionEntry2.setMovementDriver(planStep3.getRotation());
               alternatePositionEntry2.setClientClass(planStep3.getAttention());
               alternatePositionEntry2.setEnabled(true);
            } else {
               alternatePositionEntry2.setFallbackCount(self.resolveCount(alternatePositionEntry2.getPosition(), alternatePositionEntry2.getFallbackCount()));
               if (alternatePositionEntry2.getPosition().getActiveEnabledComponent() && self.isPlayerPhysicsSimulatorFiltered(alternatePositionEntry2.getPosition(), alternatePositionEntry2.getFallbackCount())) {
                  alternatePositionEntry2.setFilteredEnabled(true);
               }

               Vec3 vec;
               MovementInputDriver movementInputDriver;
               PlayerPhysicsSimulator playerPhysicsSimulator;
               int idx;
               PathLookController pathLookController;
               boolean matched9;
               Float amount;
               boolean matched10;
               Float amount2;
               matched8 = alternatePositionEntry2.getNestedState().getStateValue() == WalkPathModels.PrimaryMode.SWIM && self.isPlayerPhysicsSimulatorPrimary(alternatePositionEntry2.getPosition()) && !alternatePositionEntry2.isFilteredEnabled();
               vec = !alternatePositionEntry2.getPosition().isStatePrimary() && !matched8
                  ? null
                  : (
                     alternatePositionEntry2.getNestedState().isPrimaryEnabled()
                        ? self.secondaryClientClass.waypointAt(alternatePositionEntry2.getFallbackCount())
                        : self.secondaryClientClass
                           .computeDirectLookahead(
                              alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getFallbackCount(), Math.max(2.0, alternatePositionEntry2.getPosition().getSecondaryPosition().length() * 8.0)
                           )
                  );
               movementInputDriver = alternatePositionEntry2.getMovementDriver();
               playerPhysicsSimulator = alternatePositionEntry2.getPosition();
               idx = alternatePositionEntry2.getFallbackCount();
               pathLookController = alternatePositionEntry2.getClientClass();
               matched9 = alternatePositionEntry2.isFilteredEnabled();
               amount = stepInputs.getHeldSwimPitch();
               matched10 = alternatePositionEntry2.getNestedState().isPrimaryEnabled();
               label1335:
               if (alternatePositionEntry2.getNestedState().isFilteredEnabled()) {
                  RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(alternatePositionEntry2.getFallbackCount());
                  if (routeJump != null) {
                     ParkourJump jump = routeJump.getJump();
                     if (jump != null) {
                        amount2 = jump.getYaw() + alternatePositionEntry2.getNestedState().getSecondaryFactor();
                        break label1335;
                     }
                  }

                  amount2 = null;
               } else {
                  amount2 = null;
               }

               WalkPathExecutor.invokeWithDefaults(self, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, matched9, amount, matched10, vec, amount2, 0, null, 1536, null);
               WalkPathParkour parkour = alternatePositionEntry2.getNestedState().isFallbackEnabled() && alternatePositionEntry2.isCheckedEnabled()
                  ? WalkPathParkour.copyWithDefaults(
                     alternatePositionEntry2.getNestedState(),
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
                  : alternatePositionEntry2.getNestedState();
               WalkPathExecutor.Controls controls2;
               if (matched8) {
                  PlayerPhysicsSimulator position3 = alternatePositionEntry2.getPosition();
                  int fallbackCount2 = alternatePositionEntry2.getFallbackCount();
                  WalkPathParkour nestedState2 = alternatePositionEntry2.getNestedState();
                  if (vec == null) {
                     String text = "Required value was null.";
                     throw new IllegalStateException(text.toString());
                  }

                  controls2 = self.resolvePlayerPhysicsSimulatorAlt(position3, fallbackCount2, nestedState2, vec, alternatePositionEntry2.getPrimaryStateValue(), alternatePositionEntry2.getMovementDriver().getNestedState().getYaw());
               } else {
                  controls2 = self.resolvePlayerPhysicsSimulator(
                     alternatePositionEntry2.getPosition(),
                     alternatePositionEntry2.getFallbackCount(),
                     parkour.getStateValue() == WalkPathModels.PrimaryMode.SWIM
                        ? WalkPathParkour.copyWithDefaults(
                           parkour,
                           alternatePositionEntry2.getPosition().getActiveEnabledComponent() ? WalkPathModels.PrimaryMode.WALK : WalkPathModels.PrimaryMode.RUN,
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
                           67108862,
                           null
                        )
                        : parkour,
                     alternatePositionEntry2.getExtendedCount(),
                     alternatePositionEntry2.getPrimaryStateValue(),
                     alternatePositionEntry2.getPrimaryValue()
                  );
               }

               controls = controls2;
               if (self.isPlayerPhysicsSimulatorAlt(alternatePositionEntry2.getPosition(), alternatePositionEntry2.getFallbackCount(), alternatePositionEntry2.getMovementDriver().getPrimaryNestedState().getYaw())) {
                  controls = WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, false, false, false, 40, null);
               }

               controls = controls.resolvePlayerPhysicsSimulatorPrimary(alternatePositionEntry2.getPosition()).resolvePlayerPhysicsSimulator(alternatePositionEntry2.getPosition());
               if ((alternatePositionEntry2.getNestedState().getStateValue() == WalkPathModels.PrimaryMode.BRAKE || matched8 && alternatePositionEntry2.getNestedState().getPrimaryStateValue() == WalkPathModels.Mode.BRAKE)
                  && secondaryPosition2.horizontalDistanceSqr() > 1.0E-8
                  && (controls.getForward() != 0 || controls.getStrafe() != 0)) {
                  PlayerPhysicsSimulator positionPrimary = alternatePositionEntry2.getPosition().getPositionPrimary();
                  controls.applyPlayerPhysicsSimulator(positionPrimary);
                  self.processPlayerPhysicsSimulator(positionPrimary);
                  double value3 = positionPrimary.getSecondaryPosition().x * secondaryPosition2.x + positionPrimary.getSecondaryPosition().z * secondaryPosition2.z;
                  if (value3 >= 0.0 && positionPrimary.getSecondaryPosition().horizontalDistanceSqr() < secondaryPosition2.horizontalDistanceSqr()) {
                     alternatePositionEntry2.setPosition(positionPrimary);
                  } else {
                     if (self.isStateSecondary()) {
                        return self.resolveTarget(alternatePositionEntry2);
                     }

                     WalkPathExecutor.Controls controls3;
                     if (matched8) {
                        PlayerPhysicsSimulator position4 = alternatePositionEntry2.getPosition();
                        int fallbackCount3 = alternatePositionEntry2.getFallbackCount();
                        WalkPathParkour parkour2 = WalkPathParkour.copyWithDefaults(
                           alternatePositionEntry2.getNestedState(),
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
                        );
                        if (vec == null) {
                           String text2 = "Required value was null.";
                           throw new IllegalStateException(text2.toString());
                        }

                        controls3 = self.resolvePlayerPhysicsSimulatorAlt(position4, fallbackCount3, parkour2, vec, alternatePositionEntry2.getPrimaryStateValue(), alternatePositionEntry2.getMovementDriver().getNestedState().getYaw());
                     } else {
                        controls3 = WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, false, false, false, 44, null);
                     }

                     WalkPathExecutor.Controls controls4 = controls3;
                     controls = controls4.resolvePlayerPhysicsSimulatorPrimary(alternatePositionEntry2.getPosition()).resolvePlayerPhysicsSimulator(alternatePositionEntry2.getPosition());
                     controls.applyPlayerPhysicsSimulator(alternatePositionEntry2.getPosition());
                     self.processPlayerPhysicsSimulator(alternatePositionEntry2.getPosition());
                  }
               } else {
                  controls.applyPlayerPhysicsSimulator(alternatePositionEntry2.getPosition());
                  self.processPlayerPhysicsSimulator(alternatePositionEntry2.getPosition());
               }

               self.processPlayerPhysicsSimulatorAlt(alternatePositionEntry2.getPosition(), alternatePositionEntry2.getMovementDriver());
            }

            if (alternatePositionEntry2.getExtendedCount() != alternatePositionEntry2.getNestedState().getPrimaryCount() || controls.isJump() && alternatePositionEntry2.getPosition().createTarget().getJumpingCooldown() == 10) {
               alternatePositionEntry2.setDirectEnabled(alternatePositionEntry2.isDirectEnabled() || controls.isJump() && !isStatePrimary);
               if (alternatePositionEntry2.isDirectEnabled()
                  && isEnabled
                  && !alternatePositionEntry2.getPosition().isEnabled()
                  && (alternatePositionEntry2.getPosition().getSecondaryPosition().y > 0.0 || alternatePositionEntry2.getPosition().getDistanceAlternate() > position2.y)
                  && (!alternatePositionEntry2.getNestedState().isFilteredEnabled() || alternatePositionEntry2.getExtendedCount() >= alternatePositionEntry2.getNestedState().getPrimaryCount())) {
                  alternatePositionEntry2.setFallbackEnabled(true);
               }

               if (alternatePositionEntry2.getNestedState().isFallbackEnabled()
                  && controls.isJump()
                  && isEnabled
                  && !isStatePrimary
                  && !alternatePositionEntry2.getPosition().isEnabled()
                  && alternatePositionEntry2.getPosition().getSecondaryPosition().y > 0.0) {
                  alternatePositionEntry2.setCheckedEnabled(true);
               }

               if (alternatePositionEntry2.getPrimaryIndex() == null && isInternalEnabled && isEnabled && !isStatePrimary && controls.getForward() <= 0) {
                  alternatePositionEntry2.setPrimaryIndex(alternatePositionEntry2.getExtendedCount());
               }

               if (isEnabled && !isStatePrimary) {
                  alternatePositionEntry2.setExtendedIndex(alternatePositionEntry2.getExtendedCount());
               }

               if (alternatePositionEntry2.getInternalIndex() == null && !isStatePrimary && alternatePositionEntry2.getPosition().isStatePrimary()) {
                  alternatePositionEntry2.setInternalIndex(alternatePositionEntry2.getExtendedIndex());
               }

               if (alternatePositionEntry2.getAlternateIndex() == null
                  && isEnabled
                  && !isStatePrimary
                  && !alternatePositionEntry2.getPosition().isEnabled()
                  && !alternatePositionEntry2.getPosition().isStatePrimary()
                  && !alternatePositionEntry2.getPosition().isStateAlternate()) {
                  alternatePositionEntry2.setAlternateIndex(alternatePositionEntry2.getExtendedCount());
               }

               if (alternatePositionEntry2.getSecondaryIndex() == null
                  && isEnabled
                  && !isStatePrimary
                  && !alternatePositionEntry2.getPosition().isEnabled()
                  && !alternatePositionEntry2.getPosition().isStatePrimary()
                  && !alternatePositionEntry2.getPosition().isStateAlternate()
                  && self.secondaryClientClass.heightAboveSegmentFloor(position2, alternatePositionEntry2.getFallbackCount()) < position2.y - 0.6) {
                  alternatePositionEntry2.setSecondaryIndex(alternatePositionEntry2.getExtendedCount());
               }

               boolean matched11 = alternatePositionEntry2.getPrimaryValue() != null
                  && !alternatePositionEntry2.getPosition().isEnabled()
                  && !alternatePositionEntry2.getPosition().isStatePrimary()
                  && alternatePositionEntry2.getPosition().isStateAlternate()
                  && !self.secondaryClientClass.isWithinRouteCorridor(alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getCachedCount(), alternatePositionEntry2.getFallbackCount(), true);
               boolean matched12 = alternatePositionEntry2.getPosition().isEnabled() || alternatePositionEntry2.getPosition().isStatePrimary() || alternatePositionEntry2.getPosition().isStateAlternate() && !matched11;
               boolean matched13 = alternatePositionEntry2.getNestedState().getPrimaryCount() < 0
                  && !alternatePositionEntry2.getNestedState().isFallbackEnabled()
                  && isEnabled
                  && !isStatePrimary
                  && (
                     alternatePositionEntry2.getPosition().isPrimaryEnabled()
                           && alternatePositionEntry2.getPosition()
                                 .getAlternatePosition()
                                 .dot(self.secondaryClientClass.waypointAt(alternatePositionEntry2.getFallbackCount()).subtract(position2).multiply(1.0, 0.0, 1.0).normalize())
                              > 1.0E-8
                        || alternatePositionEntry2.getNestedState().isAlternateEnabled() && alternatePositionEntry2.getPosition().isAlternateEnabled()
                  );
               if (matched13 && !alternatePositionEntry2.isResolvedEnabled()) {
                  alternatePositionEntry2.setInternalCount(alternatePositionEntry2.getExtendedCount());
               }

               alternatePositionEntry2.setResolvedEnabled(matched13);
               if (alternatePositionEntry2.getFallbackIndex() == null
                  && (matched13 || !isEnabled && !isStatePrimary && alternatePositionEntry2.getPosition().isPrimaryEnabled() && (controls.getForward() != 0 || controls.getStrafe() != 0))) {
                  alternatePositionEntry2.setFallbackIndex(alternatePositionEntry2.getExtendedCount());
               }

               if (isEnabled) {
                  alternatePositionEntry2.setDirectIndex(null);
               }

               if (matched7 && !matched12 && alternatePositionEntry2.getDirectIndex() == null) {
                  alternatePositionEntry2.setDirectIndex(alternatePositionEntry2.getExtendedCount());
               }

               if (!matched12 && !self.extendedEnabled) {
                  matched5 = true;
               }

               alternatePositionEntry2.setInternalEnabled(
                  matched12 && (alternatePositionEntry2.getNestedState().isFallbackEnabled() ? alternatePositionEntry2.isCheckedEnabled() : alternatePositionEntry2.getNestedState().getPrimaryCount() < 0 || alternatePositionEntry2.isFallbackEnabled())
               );
               boolean matched14 = alternatePositionEntry2.getPosition().isStateAlternate() && !alternatePositionEntry2.getPosition().isEnabled() && !alternatePositionEntry2.getPosition().isStatePrimary() && !matched11;
               alternatePositionEntry2.setDirectCount(!matched14 ? -1 : (alternatePositionEntry2.getDirectCount() >= 0 ? alternatePositionEntry2.getDirectCount() + 1 : (!matched7 ? 0 : -1)));
               if (alternatePositionEntry2.isInternalEnabled()) {
                  int directCount2 = alternatePositionEntry2.getDirectCount();
                  if (((0 <= directCount2) && (directCount2 < 8)) && alternatePositionEntry2.getPosition().getSecondaryPosition().horizontalDistanceSqr() > 9.0E-4) {
                     alternatePositionEntry2.setInternalEnabled(false);
                  }
               }

               boolean matched15 = alternatePositionEntry2.getPosition().isEnabled()
                  || alternatePositionEntry2.getPosition().isStateAlternate() && !matched11
                  || alternatePositionEntry2.getPosition().isStatePrimary() && alternatePositionEntry2.getPosition().getSecondaryPosition().y > -0.3;
               if (alternatePositionEntry2.getFallbackPosition() == null) {
                  if (alternatePositionEntry2.getAlternatePosition() == null && !alternatePositionEntry2.isExtendedEnabled()) {
                     if (matched7 && !matched12) {
                        alternatePositionEntry2.setAlternatePosition(position2);
                        alternatePositionEntry2.setSecondaryDistance(alternatePositionEntry2.getPosition().getSecondaryPosition().y);
                     }
                  } else if (matched15) {
                     alternatePositionEntry2.setFallbackPosition(alternatePositionEntry2.getPosition().getPosition());
                  }
               }

               if (alternatePositionEntry2.getPrimaryValue() == null && matched7 && !matched12) {
                  alternatePositionEntry2.setPrimaryValue(position2.y);
                  alternatePositionEntry2.setCachedCount(alternatePositionEntry2.getFallbackCount());
                  alternatePositionEntry2.setCachedIndex(alternatePositionEntry2.getExtendedCount());
                  alternatePositionEntry2.setSecondaryValue(position2.y);
               }

               if (!matched12) {
                  Double secondaryValue2 = alternatePositionEntry2.getSecondaryValue();
                  double value4 = secondaryValue2 != null ? secondaryValue2 : alternatePositionEntry2.getPosition().getDistanceAlternate();
                  double distanceAlternate = alternatePositionEntry2.getPosition().getDistanceAlternate();
                  alternatePositionEntry2.setSecondaryValue(Math.max(value4, distanceAlternate));
               }

               Double primaryValue2 = alternatePositionEntry2.getPrimaryValue();
               if (primaryValue2 != null) {
                  double value5 = primaryValue2.doubleValue();
                  if (matched15) {
                     if (alternatePositionEntry2.getNestedState().isFilteredEnabled() && alternatePositionEntry2.getExtendedCount() < alternatePositionEntry2.getNestedState().getPrimaryCount()) {
                        alternatePositionEntry2.setPrimaryValue(null);
                        alternatePositionEntry2.setSecondaryValue(null);
                     } else {
                        boolean matched16;
                        double value6;
                        label1161: {
                           KeyNode orNull = (KeyNode)CollectionsKt.getOrNull(self.walkConfig.getItems(), alternatePositionEntry2.getFallbackCount());
                           matched16 = ((orNull != null) && (orNull.isLiquid()));
                           Double secondaryValue3 = alternatePositionEntry2.getSecondaryValue();
                           value6 = Math.max(secondaryValue3 != null ? secondaryValue3 : value5, value5) - Math.min(value5, alternatePositionEntry2.getPosition().getDistanceAlternate());
                           if (!matched16 && alternatePositionEntry2.getPosition().getDistanceAlternate() - value5 > 0.5) {
                              boolean matched17 = false;
                              for (int index2 = alternatePositionEntry2.getCachedCount(); index2 <= alternatePositionEntry2.getFallbackCount() + 1; index2++) {
                                 if (self.secondaryClientClass.isDryLedgeStep(index2)) {
                                    matched17 = true;
                                    break;
                                 }
                              }

                              if (matched17) {
                                 flag = true;
                                 break label1161;
                              }
                           }

                           flag = false;
                        }

                        boolean matched18 = flag;
                        if (!alternatePositionEntry2.getPosition().isStatePrimary()
                           && (
                              matched16
                                    && value5 - alternatePositionEntry2.getPosition().getDistanceAlternate() > 3.0
                                    && !self.isPosition(alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getCachedCount(), alternatePositionEntry2.getFallbackCount())
                                 || !matched16
                                    && (value6 > 1.25 || matched18)
                                    && !self.secondaryClientClass
                                       .isWithinRouteCorridor(
                                          alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getCachedCount(), alternatePositionEntry2.getFallbackCount(), alternatePositionEntry2.getPosition().isStateAlternate()
                                       )
                           )) {
                           if (matched6) {
                              alternatePositionEntry2.setResolvedEnabled(true);
                              Integer cachedIndex = alternatePositionEntry2.getCachedIndex();
                              alternatePositionEntry2.setInternalCount(cachedIndex != null ? cachedIndex : alternatePositionEntry2.getExtendedCount());
                           }

                           int extendedCount2 = alternatePositionEntry2.getExtendedCount();
                           Vec3 position5 = alternatePositionEntry2.getPosition().getPosition();
                           int fallbackCount4 = alternatePositionEntry2.getFallbackCount();
                           int cachedCount2 = alternatePositionEntry2.getCachedCount();
                           Vec3 vec2 = position5;
                           int index3 = extendedCount2;
                           alternatePositionEntry2.setText(
                              "landing not on the route at tick "
                                 + index3
                                 + ": "
                                 + vec2
                                 + " (drop "
                                 + value6
                                 + " from the node "
                                 + cachedCount2
                                 + " to "
                                 + fallbackCount4
                                 + ")"
                           );
                           return null;
                        }

                        alternatePositionEntry2.setPrimaryValue(null);
                        alternatePositionEntry2.setSecondaryValue(null);
                     }
                  }
               } else {
                  planStep = null;
               }

               if (!self.isPlayerPhysicsSimulatorAlt(alternatePositionEntry2.getPosition(), alternatePositionEntry2.getFallbackCount())) {
                  if (matched6 && alternatePositionEntry2.getPosition().getDistanceAlternate() < self.secondaryClientClass.heightAboveSegmentFloor(alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getFallbackCount()) - 0.75) {
                     alternatePositionEntry2.setResolvedEnabled(!self.secondaryClientClass.isBeyondSegmentEnd(alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getFallbackCount()));
                     Integer directIndex = alternatePositionEntry2.getDirectIndex();
                     alternatePositionEntry2.setInternalCount(directIndex != null ? directIndex : alternatePositionEntry2.getExtendedCount());
                  }

                  int extendedCount3 = alternatePositionEntry2.getExtendedCount();
                  Vec3 position6 = alternatePositionEntry2.getPosition().getPosition();
                  int fallbackCount5 = alternatePositionEntry2.getFallbackCount();
                  double value7 = self.secondaryClientClass.heightAboveSegmentFloor(alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getFallbackCount());
                  boolean matched19 = self.walkConfig.getComponent().dispatchPosition(alternatePositionEntry2.getPosition().getPosition(), self.walkConfig.getSimPlayerState().getPosition());
                  double value8 = value7;
                  int index4 = fallbackCount5;
                  Vec3 vec3 = position6;
                  int index5 = extendedCount3;
                  alternatePositionEntry2.setText(
                     "invalid position at tick " + index5 + ": " + vec3 + " (node " + index4 + ", floor " + value8 + ", allowed " + matched19 + ")"
                  );
                  return null;
               }

               Collection entries2 = alternatePositionEntry2.getEntries();
               WalkPathPlanStep planStep4 = planStep3;
               if (planStep3 == null) {
                  planStep4 = new WalkPathPlanStep(
                     controls,
                     alternatePositionEntry2.getMovementDriver().getMovementDriver(),
                     PathLookController.copyWithDefaults(alternatePositionEntry2.getClientClass(), null, null, null, null, 15, null),
                     position2,
                     secondaryPosition2,
                     alternatePositionEntry2.getPosition().getPosition(),
                     alternatePositionEntry2.getPosition().getSecondaryPosition(),
                     alternatePositionEntry2.getPosition().getPositionPrimary(),
                     stepInputs,
                     alternatePositionEntry2.getFallbackCount(),
                     alternatePositionEntry2.isFilteredEnabled()
                  );
               }

               entries2.add(planStep4);
               if (alternatePositionEntry2.getIndex() == null
                  && alternatePositionEntry2.getFallbackCount() == CollectionsKt.getLastIndex(self.walkConfig.getItems())
                  && matched12
                  && self.primaryClientClass.isPlayerPhysicsSimulator(alternatePositionEntry2.getPosition(), self.walkConfig.getComponent().getThreshold())
                  && (
                     alternatePositionEntry2.getPosition().isStatePrimary()
                        || !alternatePositionEntry2.getPosition().isEnabled()
                        || alternatePositionEntry2.getPosition().getPosition().distanceTo(self.primaryClientClass.getPosition())
                              + alternatePositionEntry2.getPosition().getSecondaryPosition().horizontalDistance() * 2.2
                           < self.walkConfig.getComponent().getThreshold()
                  )) {
                  alternatePositionEntry2.setIndex(alternatePositionEntry2.getExtendedCount() + 1);
               }

               if (controls.isJump()
                  && !alternatePositionEntry2.getNestedState().isDirectEnabled()
                  && !alternatePositionEntry2.getNestedState().isFilteredEnabled()
                  && isEnabled
                  && (!isStatePrimary || alternatePositionEntry2.getPosition().getSecondaryPosition().y > 0.35)) {
                  alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.65);
               }

               if (alternatePositionEntry2.getExtendedCount() < alternatePositionEntry2.getPrimaryCount()) {
                  if (!isStatePrimary && self.isState(controls, factorAlt, secondaryPosition2)) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.04);
                  }

                  if (isEnabled && !isStatePrimary && alternatePositionEntry2.getPosition().isPrimaryEnabled()) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.03 + alternatePositionEntry2.getPosition().getAlternatePosition().horizontalDistance());
                  }

                  if (!isEnabled && !isStatePrimary && controls.getForward() == 0 && controls.getStrafe() != 0) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.02);
                  }

                  if (!isEnabled && !isStatePrimary && alternatePositionEntry2.getPosition().isPrimaryEnabled() && (controls.getForward() != 0 || controls.getStrafe() != 0)) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.03);
                  }

                  if (self.enabled && !self.walkConfig.getComponent().getWalk().isNoRotations() && !self.hasCount(alternatePositionEntry2.getFallbackCount())) {
                     Vec3 vec4 = alternatePositionEntry2.getPosition().getPosition().subtract(position2);
                     if (vec4.horizontalDistanceSqr() > 1.0E-6) {
                        float amount3 = (float)Math.toDegrees(Math.atan2(-vec4.x, vec4.z));
                        float amount4 = Math.abs(Mth.wrapDegrees(alternatePositionEntry2.getMovementDriver().getNestedState().getYaw() - alternatePositionEntry2.getPosition().getFactorAlt()));
                        float amount5 = Math.abs(Mth.wrapDegrees(alternatePositionEntry2.getMovementDriver().getNestedState().getYaw() - amount3));
                        alternatePositionEntry2.setPrimaryDistance(
                           alternatePositionEntry2.getPrimaryDistance() + vec4.horizontalDistance() * (double)RangesKt.coerceIn((amount4 - amount5 - 35.0F) / 45.0F, 0.0F, 2.0F)
                        );
                     }
                  }

                  if (isStatePrimary) {
                     alternatePositionEntry2.setPrimaryDistance(
                        alternatePositionEntry2.getPrimaryDistance()
                           + Math.hypot((double)Mth.wrapDegrees(alternatePositionEntry2.getPosition().getFactorAlt() - factorAlt), (double)(alternatePositionEntry2.getPosition().getPrimaryFactor() - primaryFactor))
                              * 0.003
                     );
                  }

                  alternatePositionEntry2.setPrimaryDistance(
                     alternatePositionEntry2.getPrimaryDistance()
                        + Math.pow(RangesKt.coerceAtMost(self.secondaryClientClass.horizontalDistanceToNode(alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getFallbackCount()), 4.0), (double)2)
                           * (self.extendedEnabled && !matched12 ? 0.25 : 0.025)
                  );
                  if (controls.getForward() != alternatePositionEntry2.getPrimaryStateValue().getForward() || controls.getStrafe() != alternatePositionEntry2.getPrimaryStateValue().getStrafe()) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + (isStatePrimary ? 0.08 : 0.035));
                  }

                  if (alternatePositionEntry2.getPosition().isInternalEnabled() != isInternalEnabled && (!isStatePrimary || !matched8)) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.15);
                  }

                  if (controls.isSneak() != alternatePositionEntry2.getPrimaryStateValue().isSneak()) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + (isStatePrimary ? 0.02 : 0.1));
                  }

                  if (controls.isJump() != alternatePositionEntry2.getPrimaryStateValue().isJump()) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.02);
                  }

                  if (alternatePositionEntry2.getPosition().isStateSecondary()) {
                     alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + 0.05);
                  }
               }

               alternatePositionEntry2.setPrimaryStateValue(controls);
               int extendedCount4 = alternatePositionEntry2.getExtendedCount();
               alternatePositionEntry2.setExtendedCount(extendedCount4 + 1);
               if (alternatePositionEntry2.isResolvedEnabled()
                  && alternatePositionEntry2.getExtendedCount() < alternatePositionEntry2.getPrimaryCount()
                  && alternatePositionEntry2.getEntries().size() >= 2
                  && self.isState(
                     (WalkPathPlanStep)alternatePositionEntry2.getEntries().get(CollectionsKt.getLastIndex(alternatePositionEntry2.getEntries()) - 1),
                     (WalkPathPlanStep)CollectionsKt.last(alternatePositionEntry2.getEntries())
                  )) {
                  boolean matched20 = true;
                  for (int index6 = alternatePositionEntry2.getExtendedCount(); index6 < alternatePositionEntry2.getPrimaryCount(); index6++) {
                     if (!Objects.equals(self.resolveTargetAlt(alternatePositionEntry2.getNestedState(), index6), stepInputs.getAct())) {
                        matched20 = false;
                        break;
                     }
                  }

                  if (matched20) {
                     WalkPathPlanStep planStep5 = (WalkPathPlanStep)CollectionsKt.last(alternatePositionEntry2.getEntries());
                     double value9 = alternatePositionEntry2.getPrimaryDistance() - value;

                     while (alternatePositionEntry2.getExtendedCount() < alternatePositionEntry2.getPrimaryCount()) {
                        alternatePositionEntry2.getEntries().add(planStep5);
                        alternatePositionEntry2.setPrimaryDistance(alternatePositionEntry2.getPrimaryDistance() + value9);
                        alternatePositionEntry2.setExtendedIndex(alternatePositionEntry2.getExtendedCount());
                        int extendedCount5 = alternatePositionEntry2.getExtendedCount();
                        alternatePositionEntry2.setExtendedCount(extendedCount5 + 1);
                        extendedCount5 = self.alternateCount++;
                     }
                  }
               }

               if (alternatePositionEntry2.getExtendedCount() == alternatePositionEntry2.getPrimaryCount()) {
                  alternatePositionEntry2.setValue(
                     alternatePositionEntry2.getDistance()
                        - self.secondaryClientClass.remainingDistanceFrom(alternatePositionEntry2.getPosition().getPosition(), self.resolveCount(alternatePositionEntry2.getPosition(), alternatePositionEntry2.getFallbackCount()))
                  );
               }

               if (alternatePositionEntry2.getExtendedCount() < alternatePositionEntry2.getPrimaryCount() || matched5 && !alternatePositionEntry2.isInternalEnabled()) {
                  continue;
               }

               extendedCount4 = self.resolveCount(alternatePositionEntry2.getPosition(), alternatePositionEntry2.getFallbackCount());
               if (doubleVal != null
                  && !alternatePositionEntry2.isResolvedEnabled()
                  && alternatePositionEntry2.getExtendedCount() < sizeDp
                  && alternatePositionEntry2.getDistance() - self.secondaryClientClass.remainingDistanceFrom(alternatePositionEntry2.getPosition().getPosition(), extendedCount4) <= doubleVal + 0.025) {
                  continue;
               }

               alternatePositionEntry2.setFallbackCount(extendedCount4);
               double value10 = alternatePositionEntry2.getDistance() - self.secondaryClientClass.remainingDistanceFrom(alternatePositionEntry2.getPosition().getPosition(), alternatePositionEntry2.getFallbackCount());
               if (matched4 && value10 <= 0.025) {
                  alternatePositionEntry2.setText("hanging at rest");
                  return null;
               }

               boolean matched21 = alternatePositionEntry2.isPrimaryEnabled()
                  && !self.walkConfig.getSimPlayerState().isStatePrimary()
                  && alternatePositionEntry2.getNestedState().getPrimaryCount() < 0
                  && !alternatePositionEntry2.getNestedState().isFallbackEnabled()
                  && !alternatePositionEntry2.getNestedState().isDirectEnabled();
               double value11 = 0.0;
               double value12;
               if (matched21) {
                  Double value2 = alternatePositionEntry2.getValue();
                  value12 = Math.min(value2 != null ? value2 : value10, value10) - alternatePositionEntry2.getPrimaryDistance();
               } else {
                  value12 = (value10 - alternatePositionEntry2.getPrimaryDistance()) * (double)alternatePositionEntry2.getSecondaryCount() / (double)alternatePositionEntry2.getExtendedCount();
               }

               value11 = value12;
               if (alternatePositionEntry2.getFallbackCount() == CollectionsKt.getLastIndex(self.walkConfig.getItems())) {
                  double distance = alternatePositionEntry2.getPosition().getPosition().distanceTo(self.secondaryClientClass.waypointAt(alternatePositionEntry2.getFallbackCount()));
                  double value13 = alternatePositionEntry2.getPosition().isEnabled()
                     ? alternatePositionEntry2.getPosition().getSecondaryPosition().horizontalDistance()
                     : alternatePositionEntry2.getPosition().getSecondaryPosition().length();
                  double value14 = alternatePositionEntry2.getPosition().isEnabled() ? value13 * 2.2 : 0.0;
                  double value15 = RangesKt.coerceAtLeast(
                     Math.max(self.walkConfig.getComponent().getThreshold() * 2.0, value14 + self.walkConfig.getComponent().getThreshold()), 0.1
                  );
                  double value16 = RangesKt.coerceIn(1.0 - distance / value15, 0.0, 1.0);
                  value11 -= value13 * value16;
                  if (self.primaryClientClass.isPlayerPhysicsSimulator(alternatePositionEntry2.getPosition(), self.walkConfig.getComponent().getThreshold())) {
                     Integer index = alternatePositionEntry2.getIndex();
                     if (index == null) {
                        planStep = null;
                     } else {
                        int index7 = index.intValue();
                        if (!alternatePositionEntry2.getPosition().isStatePrimary() && value10 > alternatePositionEntry2.getPrimaryDistance()) {
                           value11 = (value10 - alternatePositionEntry2.getPrimaryDistance()) * (double)alternatePositionEntry2.getSecondaryCount() / (double)index7 - value13 * value16;
                        } else {
                           value11 += (double)(alternatePositionEntry2.getExtendedCount() - index7) / (double)alternatePositionEntry2.getExtendedCount();
                        }
                     }
                  }
               }

               WalkPathParkour nestedState3 = alternatePositionEntry2.getNestedState();
               List entries3 = alternatePositionEntry2.getEntries();
               double value17 = value11;
               double value18 = value10;
               boolean isResolvedEnabled = alternatePositionEntry2.isResolvedEnabled();
               Vec3 fallbackPosition = alternatePositionEntry2.getFallbackPosition();
               PathLookController.Flight flight;
               if (fallbackPosition != null) {
                  Vec3 vec5 = fallbackPosition;
                  boolean matched22 = isResolvedEnabled;
                  List list = entries3;
                  WalkPathParkour parkour3 = nestedState3;
                  PathLookController.Flight flight2 = new PathLookController.Flight(alternatePositionEntry2.getAlternatePosition(), vec5, alternatePositionEntry2.getSecondaryDistance());
                  nestedState3 = parkour3;
                  entries3 = list;
                  value17 = value11;
                  value18 = value10;
                  isResolvedEnabled = matched22;
                  flight = flight2;
               } else {
                  flight = null;
               }

               int fallbackCount6 = alternatePositionEntry2.getFallbackCount();
               boolean isStateAlternate = alternatePositionEntry2.getPosition().isStateAlternate();
               Integer primaryIndex = alternatePositionEntry2.getPrimaryIndex();
               int index8 = fallbackCount6;
               PathLookController.Flight flight3 = flight;
               boolean matched23 = isResolvedEnabled;
               double value19 = value18;
               double value20 = value17;
               List list2 = entries3;
               WalkPathParkour parkour4 = nestedState3;
               WalkPathCandidate candidate = new WalkPathCandidate(parkour4, list2, value20, value19, matched23, flight3, index8, primaryIndex, isStateAlternate);
               alternatePositionEntry2.setSecondaryStateValue(candidate);
               return candidate;
            }

            int extendedCount6 = alternatePositionEntry2.getExtendedCount();
            boolean isJump = controls.isJump();
            int jumpingCooldown = alternatePositionEntry2.getPosition().createTarget().getJumpingCooldown();
            boolean matched24 = isJump;
            int index9 = extendedCount6;
            alternatePositionEntry2.setText("no takeoff at tick " + index9 + " (jump key " + matched24 + ", cooldown " + jumpingCooldown + ", ground before " + isEnabled + ")");
            return null;
         }

         if (matched6) {
            alternatePositionEntry2.setResolvedEnabled(true);
            Integer directIndex2 = alternatePositionEntry2.getDirectIndex();
            alternatePositionEntry2.setInternalCount(directIndex2 != null ? directIndex2 : alternatePositionEntry2.getExtendedCount());
         }

         alternatePositionEntry2.setText("no landing within " + sizeDp + " ticks: " + alternatePositionEntry2.getPosition().getPosition());
         return null;
      } else {
         alternatePositionEntry.setText("holding at rest");
         return null;
      }
   }

    static WalkPathExecutor.Controls resolvePlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathParkour parkour, int nextIndex, WalkPathExecutor.Controls controls, Double doubleVal) {
      Vec3 vec = self.secondaryClientClass.waypointAt(idx);
      Vec3 vec2 = vec.subtract(playerPhysicsSimulator.getPosition());
      double horizDist = vec2.horizontalDistance();
      boolean flag = idx == CollectionsKt.getLastIndex(self.walkConfig.getItems());
      boolean isStatePrimary = playerPhysicsSimulator.isStatePrimary();
      boolean matched = self.secondaryClientClass.requiresWaterAscent(playerPhysicsSimulator, idx);
      boolean matched2 = matched && self.secondaryClientClass.isWaterClimbTransition(idx);
      double value = matched && self.secondaryClientClass.isWaterVerticalTransition(idx) ? self.secondaryClientClass.waypointAt(idx + 1).y - playerPhysicsSimulator.getDistanceAlternate() : vec2.y;
      boolean matched3 = !playerPhysicsSimulator.isEnabled() && !isStatePrimary && !matched;
      WalkPathModels.PrimaryMode primaryMode = parkour.resolveCount(nextIndex);
      boolean matched4 = (isStatePrimary ? vec2.length() : horizDist) < Math.max(0.6, playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() * (double)5);
      RouteJump routeJump;
      if (!isStatePrimary && playerPhysicsSimulator.isStateAlternate()) {
         routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
         if (routeJump != null) {
            RouteJump routeJump2 = routeJump;
            routeJump = ((KeyNode)self.walkConfig.getItems().get(routeJump2.getLaunch())).isClimbable() ? routeJump2 : null;
         } else {
            routeJump = null;
         }
      } else {
         routeJump = null;
      }

      RouteJump routeJump3 = routeJump;
      if (routeJump3 != null) {
         if (parkour.getFallbackCount() >= 0) {
            float amount = Mth.wrapDegrees(routeJump3.getJump().getYaw() + parkour.getFactor() - playerPhysicsSimulator.getFactorAlt());
            double value2 = (double)((int)((float)Math.floor((double)((amount + 22.5F) / 45.0F)))) * Math.PI / (double)4;
            return new WalkPathExecutor.Controls(RangesKt.coerceIn(MathKt.roundToInt(Math.cos(value2)), -1, 1), -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(value2)), -1, 1), nextIndex < parkour.getFallbackCount(), self.internalEnabled);
         } else {
            boolean matched5 = routeJump3.getJump().getTakeoff().y - playerPhysicsSimulator.getDistanceAlternate() > 0.02;
            Vec3 vec3 = routeJump3.getJump()
               .getTakeoff()
               .subtract(playerPhysicsSimulator.getPosition())
               .multiply(1.0, 0.0, 1.0)
               .subtract(playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0).scale(2.0));
            if (vec3.horizontalDistance() < 0.1) {
               return new WalkPathExecutor.Controls(matched5, true);
            } else {
               float amount2 = Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(-vec3.x, vec3.z)) - playerPhysicsSimulator.getFactorAlt());
               double value3 = (double)((int)((float)Math.floor((double)((amount2 + 22.5F) / 45.0F)))) * Math.PI / (double)4;
               return new WalkPathExecutor.Controls(
                  RangesKt.coerceIn(MathKt.roundToInt(Math.cos(value3)), -1, 1),
                  -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(value3)), -1, 1),
                  playerPhysicsSimulator.getDistanceAlternate() < routeJump3.getJump().getTakeoff().y + 0.25,
                  false,
                  false,
                  false,
                  56,
                  null
               );
            }
         }
      } else if (parkour.isFilteredEnabled() && nextIndex < parkour.getPrimaryCount() && !isStatePrimary && !matched) {
         return nextIndex < parkour.getCountAlt()
            ? new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
            : new WalkPathExecutor.Controls(1, playerPhysicsSimulator.isEnabled(), self.internalEnabled);
      } else {
         double value4 = vec.y - playerPhysicsSimulator.getDistanceAlternate() - playerPhysicsSimulator.getSecondaryPosition().y * 4.0;
         double value5 = flag ? Math.min(0.2, self.walkConfig.getComponent().getThreshold() * 0.5) : 0.2;
         boolean matched6 = isStatePrimary && !((KeyNode)self.walkConfig.getItems().get(idx)).isLiquid() && vec.y > playerPhysicsSimulator.getDistanceAlternate();
         boolean matched7 = isStatePrimary && parkour.getCount() == 1 && playerPhysicsSimulator.isPrimaryEnabled();
         int index;
         if ((!matched6 || parkour.getCount() <= 0) && !matched7) {
            switch (parkour.getCount()) {
               case -1:
                  index = value4 < -0.05 ? -1 : 0;
                  break;
               case 0:
               default:
                  index = 0;
                  break;
               case 1:
                  index = value4 > 0.05 ? 1 : 0;
                  break;
               case 2:
                  index = value4 > value5 ? 1 : (value4 < -value5 ? -1 : 0);
            }
         } else {
            index = 1;
         }

         int index2 = index;
         boolean matched8 = isStatePrimary
            ? index2 < 0
               && !playerPhysicsSimulator.isEnabled()
               && ((KeyNode)self.walkConfig.getItems().get(idx)).isLiquid()
               && vec.y < playerPhysicsSimulator.getDistanceAlternate() - 0.3
               && playerPhysicsSimulator.getSecondaryPosition().y >= -0.3
               && !self.isPlayerPhysicsSimulatorExtra(playerPhysicsSimulator, new WalkPathExecutor.Controls(true))
            : (self.isPlayerPhysicsSimulatorSecondary(playerPhysicsSimulator, idx) || parkour.isAlternateEnabled()) && !self.isPlayerPhysicsSimulatorPrimaryAlt(playerPhysicsSimulator, idx)
               || matched && !matched2 && self.isPlayerPhysicsSimulator(playerPhysicsSimulator, vec2, flag, parkour.isCachedEnabled());
         boolean matched9 = isStatePrimary
            ? index2 > 0 && (!playerPhysicsSimulator.isEnabled() || !(value4 <= 0.6) || playerPhysicsSimulator.isState())
            : (
               matched && flag && horizDist < 0.5
                  ? vec2.y > 0.15
                  : (
                     matched
                        ? value > 0.3 && value - playerPhysicsSimulator.getSecondaryPosition().y * 4.0 > 0.1
                        : (nextIndex == parkour.getPrimaryCount() || parkour.isFallbackEnabled() || parkour.isCount(nextIndex)) && playerPhysicsSimulator.isEnabled()
                  )
            );
         boolean matched10 = isStatePrimary && !playerPhysicsSimulator.isPendingEnabled() && !playerPhysicsSimulator.isStateInternal();
         boolean matched11 = self.internalEnabled
            && (
               !matched3 && !matched10
                  ? (!matched8 || playerPhysicsSimulator.isPendingEnabled() || playerPhysicsSimulator.isStateInternal()) && !matched && primaryMode == WalkPathModels.PrimaryMode.RUN && (!flag || !matched4)
                  : controls.isSprint()
            );
         double value6 = flag ? self.walkConfig.getComponent().getThreshold() : 0.35;
         boolean matched12 = flag && !isStatePrimary && (playerPhysicsSimulator.isEnabled() ? vec2.length() < value6 : horizDist < value6 && playerPhysicsSimulator.getDistanceAlternate() >= vec.y);
         if (primaryMode != WalkPathModels.PrimaryMode.BRAKE && matched12) {
            return new WalkPathExecutor.Controls(matched9, matched8, matched11);
         } else if (primaryMode != WalkPathModels.PrimaryMode.COAST
            && (!matched3 || primaryMode != WalkPathModels.PrimaryMode.BRAKE)
            && (!isStatePrimary || !flag || !(horizDist < Math.min(0.15, value6 * 0.5)) || primaryMode == WalkPathModels.PrimaryMode.BRAKE)) {
            if (!matched || playerPhysicsSimulator.isEnabled() || !(horizDist < 0.5) || !(vec2.y < -0.25) && !flag) {
               Vec3 vec4 = null;
               if (flag && playerPhysicsSimulator.isEnabled() && !isStatePrimary && !matched && primaryMode != WalkPathModels.PrimaryMode.BRAKE && !parkour.isSecondaryEnabled()) {
                  Vec3 vec5 = vec2.multiply(1.0, 0.0, 1.0);
                  Vec3 vec6 = vec5.subtract(playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0).scale(2.2));
                  if (vec6.lengthSqr() + vec2.y * vec2.y < value6 * value6 || vec6.dot(vec5) <= 0.0) {
                     return new WalkPathExecutor.Controls(matched9, matched8, matched11);
                  }

                  vec4 = vec6;
               }

               Vec3 vec7 = parkour.isExtendedEnabled() && !isStatePrimary && !matched
                  ? self.secondaryClientClass.findUpcomingStepTarget(playerPhysicsSimulator.getPosition(), idx, PredictiveRoute.COMPANION.estimateMoveSpeed(playerPhysicsSimulator))
                  : null;
               boolean matched13 = matched9 && playerPhysicsSimulator.isEnabled() && !isStatePrimary && !matched;
               RouteJump routeJump4 = !matched3 && !matched13 ? null : self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
               if (routeJump4 != null && parkour.isCheckedEnabled()) {
                  int primaryCount2 = parkour.getPrimaryCount();
                  if ((0 <= primaryCount2) && (primaryCount2 <= nextIndex)) {
                     ParkourJump jump = routeJump4.getJump();
                     int index3 = nextIndex - parkour.getPrimaryCount();
                     WalkPathExecutor.Controls controls2;
                     if (index3 >= jump.getHold()) {
                        controls2 = new WalkPathExecutor.Controls(matched9, matched8, matched11);
                     } else if (jump.getTurnAt() >= 0 && index3 >= RangesKt.coerceAtLeast(jump.getTurnAt() + parkour.getDirectCount(), 1)) {
                        double value7 = Math.toRadians((double)jump.getTurn());
                        controls2 = new WalkPathExecutor.Controls(RangesKt.coerceIn(MathKt.roundToInt(Math.cos(value7)), -1, 1), -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(value7)), -1, 1), matched9, matched8, matched11);
                     } else if (matched3 && self.isStateAlt(jump, idx)) {
                        float amount3 = playerPhysicsSimulator.getSecondaryPosition().horizontalDistanceSqr() > 0.0025
                           ? (float)Math.toDegrees(Math.atan2(-playerPhysicsSimulator.getSecondaryPosition().x, playerPhysicsSimulator.getSecondaryPosition().z))
                           : jump.getYaw();
                        double value8 = (double)Math.round(Mth.wrapDegrees(amount3 - playerPhysicsSimulator.getFactorAlt()) / 45.0F) * Math.PI / (double)4;
                        controls2 = new WalkPathExecutor.Controls(RangesKt.coerceIn(MathKt.roundToInt(Math.cos(value8)), -1, 1), -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(value8)), -1, 1), matched9, matched8, matched11);
                     } else {
                        controls2 = new WalkPathExecutor.Controls(1, matched9, matched8, matched11);
                     }

                     return controls2;
                  }
               }

               boolean matched14 = routeJump4 != null && self.isCount(idx);
               Vec3 vec8;
               if (routeJump4 != null) {
                  if (matched14) {
                     vec8 = routeJump4.getJump().getLandingFeet();
                  } else {
                     Vec3 vec9 = self.secondaryClientClass.waypointAt(idx);
                     vec8 = new Vec3(vec9.x, routeJump4.getJump().getLandingFeet().y, vec9.z);
                  }
               } else {
                  vec8 = null;
               }

               Vec3 vec10 = vec8;
               boolean matched15 = matched14 && routeJump4.getJump().getHold() == Integer.MAX_VALUE;
               WalkPathModels.SecondaryPositionEntry secondaryPositionEntry = matched15
                  ? null
                  : (
                     vec10 != null
                        ? self.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, idx, vec10, matched13)
                        : (!matched3 && (!matched13 || parkour.isInternalEnabled()) ? null : self.resolvePlayerPhysicsSimulator(playerPhysicsSimulator, idx, matched13, doubleVal, parkour.isDirectEnabled()))
                  );
               Object obj = null;
               Vec3 vec11;
               if (primaryMode == WalkPathModels.PrimaryMode.BRAKE) {
                  vec11 = playerPhysicsSimulator.getSecondaryPosition().scale(-1.0);
               } else if (matched15 && vec4 == null) {
                  double value9 = Math.toRadians((double)playerPhysicsSimulator.getFactorAlt());
                  vec11 = new Vec3(-Math.sin(value9), 0.0, Math.cos(value9));
               } else if (vec10 != null && vec4 == null) {
                  vec11 = vec10.subtract(playerPhysicsSimulator.getPosition());
               } else {
                  vec11 = vec4;
                  if (vec4 == null) {
                     if (vec7 != null) {
                        vec11 = vec7.subtract(playerPhysicsSimulator.getPosition());
                     } else {
                        label797:
                        if (isStatePrimary && !flag && !parkour.isPrimaryEnabled()) {
                           Vec3 vec12 = self.secondaryClientClass.computeAirControlTarget(playerPhysicsSimulator.getPosition(), idx, PredictiveRoute.COMPANION.estimateMoveSpeed(playerPhysicsSimulator));
                           if (vec12 != null) {
                              vec11 = vec12.subtract(playerPhysicsSimulator.getPosition());
                              if (vec11 != null) {
                                 break label797;
                              }
                           }

                           vec11 = vec2;
                        } else if (!isStatePrimary && !matched && !flag) {
                           if (secondaryPositionEntry != null && secondaryPositionEntry.getCount() < idx && !parkour.isDirectEnabled()) {
                              vec11 = secondaryPositionEntry.getPosition().subtract(playerPhysicsSimulator.getPosition());
                           } else {
                              Vec3 vec13 = self.resolveCount(idx) >= 2 ? self.resolvePosition(playerPhysicsSimulator, idx) : null;
                              if (vec13 == null) {
                                 vec13 = self.resolvePositionPrimary(playerPhysicsSimulator, idx);
                                 if (vec13 == null) {
                                    vec13 = self.secondaryClientClass.computeLedgeApproachPoint(playerPhysicsSimulator.getPosition(), idx);
                                    if (vec13 == null) {
                                       vec13 = self.secondaryClientClass.projectPointAlongSegment(playerPhysicsSimulator.getPosition(), idx, PredictiveRoute.COMPANION.estimateMoveSpeed(playerPhysicsSimulator));
                                    }
                                 }
                              }

                              vec11 = vec13.subtract(playerPhysicsSimulator.getPosition());
                           }
                        } else {
                           vec11 = vec2;
                        }
                     }
                  }
               }

               Vec3 vec14 = vec11;
               obj = vec14;
               if (vec7 == null
                  && matched3
                  && playerPhysicsSimulator.getSecondaryPosition().y < 0.0
                  && ((KeyNode)self.walkConfig.getItems().get(idx)).isLiquid()
                  && vec14.horizontalDistance() < 0.75
                  && doubleVal != null
                  && doubleVal - vec.y > 3.0) {
                  obj = vec14.subtract(playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0).scale(5.4));
                  if (((Vec3)(obj)).horizontalDistance() < 0.08) {
                     return new WalkPathExecutor.Controls(matched9, matched8, matched11);
                  }
               }

               if (parkour.isSecondaryEnabled() && playerPhysicsSimulator.isEnabled() && !isStatePrimary && !matched) {
                  Vec3 vec15 = self.secondaryClientClass.computeDropTarget(playerPhysicsSimulator.getPosition(), idx);
                  if (vec15 != null) {
                     Vec3 vec16 = vec15;
                     Vec3 vec17 = vec16.subtract(playerPhysicsSimulator.getPosition()).multiply(1.0, 0.0, 1.0);
                     Vec3 vec18 = vec17.subtract(playerPhysicsSimulator.getSecondaryPosition().multiply(1.0, 0.0, 1.0).scale(2.2));
                     double value10 = 2.156 * playerPhysicsSimulator.getDistance();
                     boolean matched16 = playerPhysicsSimulator.getSecondaryPosition().horizontalDistanceSqr() < 4.0E-4;
                     if (!matched16 && vec18.horizontalDistance() < value10 * 0.5 || vec18.dot(vec17) <= 0.0) {
                        return new WalkPathExecutor.Controls(matched9, matched8, matched11);
                     }

                     obj = vec18;
                  } else {
                     routeJump = null;
                  }
               }

               if (((Vec3)(obj)).horizontalDistanceSqr() < 4.0E-4) {
                  return new WalkPathExecutor.Controls(matched9, matched8, matched11);
               } else {
                  float amount4 = (float)Math.toDegrees(Math.atan2(-((Vec3)obj).x, ((Vec3)obj).z))
                     + (
                        !matched3
                           ? parkour.resolveFactor(nextIndex)
                           : (
                              routeJump4 != null && ((KeyNode)self.walkConfig.getItems().get(routeJump4.getLaunch())).isClimbable()
                                 ? parkour.getPrimaryFactor()
                                 : 0.0F
                           )
                     );
                  float amount5 = Mth.wrapDegrees(amount4 - playerPhysicsSimulator.getFactorAlt());
                  int index4 = (int)((float)Math.floor((double)((amount5 + 22.5F) / 45.0F)));
                  if (controls.getForward() != 0 || controls.getStrafe() != 0) {
                     int index5 = (int)Math.round(Math.toDegrees(Math.atan2(-((double)controls.getStrafe()), (double)controls.getForward())) / 45.0);
                     float amount6 = isStatePrimary ? 3.0F : 10.0F;
                     if (Math.abs(Mth.wrapDegrees(amount5 - (float)index5 * 45.0F)) <= 22.5F + amount6) {
                        index4 = index5;
                     }
                  }

                  double value11 = (double)index4 * Math.PI / (double)4;
                  int index6 = 0;
                  index6 = RangesKt.coerceIn(MathKt.roundToInt(Math.cos(value11)), -1, 1);
                  int index7 = 0;
                  index7 = -RangesKt.coerceIn(MathKt.roundToInt(Math.sin(value11)), -1, 1);
                  if (matched3) {
                     if (index6 != 0
                        && self.isState(new WalkPathExecutor.Controls(index6), playerPhysicsSimulator.getFactorAlt(), playerPhysicsSimulator.getSecondaryPosition())) {
                        index6 = 0;
                     }

                     if (index7 != 0
                        && self.isState(new WalkPathExecutor.Controls(0, index7, false, false, false, false, 61, null), playerPhysicsSimulator.getFactorAlt(), playerPhysicsSimulator.getSecondaryPosition())) {
                        index7 = 0;
                     }
                  }

                  if (secondaryPositionEntry != null) {
                     Pair pair2 = self.computePair(playerPhysicsSimulator, secondaryPositionEntry, matched13, index6, index7);
                     index6 = ((Number)pair2.getFirst()).intValue();
                     index7 = ((Number)pair2.getSecond()).intValue();
                  }

                  Integer intVal = parkour.resolveCountPrimary(nextIndex);
                  int index8 = intVal.intValue();
                  Integer count = index8 != 0 && index6 > 0 && playerPhysicsSimulator.isEnabled() && !isStatePrimary && !matched ? intVal : null;
                  if (count != null) {
                     index8 = count.intValue();
                     index7 = index8;
                  } else {
                     routeJump = null;
                  }

                  if (!matched11 && primaryMode != WalkPathModels.PrimaryMode.RUN && index6 > 0 && playerPhysicsSimulator.isEnabled() && !isStatePrimary && !matched && !matched8 && playerPhysicsSimulator.isCachedEnabled()) {
                     if (playerPhysicsSimulator.isInternalEnabled() && !matched9) {
                        return new WalkPathExecutor.Controls(matched8);
                     }

                     if (controls.getForward() <= 0 && !controls.isSneak() && playerPhysicsSimulator.getPrimaryCount() > 1) {
                        return new WalkPathExecutor.Controls(matched9, matched8);
                     }
                  }

                  return new WalkPathExecutor.Controls(index6, index7, matched9, matched8, matched11);
               }
            } else {
               return new WalkPathExecutor.Controls(matched9, matched8, matched11);
            }
         } else {
            return new WalkPathExecutor.Controls(matched9, matched8, matched11);
         }
      }
   }

    static boolean isStateAlternate(WalkPathExecutor self) {
      if (self.extendedNestedState == null) {
         return false;
      } else {
         PrimaryNamedEntry extendedNestedState2 = self.extendedNestedState;
         self.extendedTimestamp = 0L;
         String str;
         if (extendedNestedState2.getClientClass() == self.walkConfig.getWalkRouteComponent() && extendedNestedState2.getPrimaryClientClass() == self.secondaryClientClass) {
            if (Objects.equals(extendedNestedState2.getNestedState(), new WalkPathModels.PlanKey(self.walkConfig.getComponent()))
               && extendedNestedState2.isEnabled() == self.enabled
               && Objects.equals(extendedNestedState2.getPrimaryNestedState(), self.nestedState)) {
               str = self.resolveText(extendedNestedState2);
               if (str != null) {
                  String text = str;
                  str = "world: " + text;
               } else {
                  str = null;
               }
            } else {
               str = "settings";
            }
         } else {
            str = "route";
         }

         String text2 = str;
         if (text2 != null) {
            self.resetText(text2);
            return false;
         } else {
            long nowNanos = System.nanoTime();
            WalkPathModels.StateData stateData = extendedNestedState2.resolveTimestamp(2000000L);
            self.extendedTimestamp = System.nanoTime() - nowNanos;
            if (stateData == null) {
               self.resetText(extendedNestedState2.isSecondaryEnabled() ? "ended" : "not ready");
               return false;
            } else {
               PlayerPhysicsSimulator position2 = stateData.getPosition();
               WalkPathExecutor pathWalker = stateData.getWalkConfig().getPathWalker();
               PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
               if (stateData.getCount() != self.walkConfig.getWalkProgress().getPathIndex()) {
                  str = "node " + self.walkConfig.getWalkProgress().getPathIndex() + " for " + stateData.getCount();
               } else if (Math.abs(Mth.wrapDegrees(simPlayerState.getFactorAlt() - position2.getFactorAlt())) > 0.01F
                  || Math.abs(simPlayerState.getPrimaryFactor() - position2.getPrimaryFactor()) > 0.01F) {
                  str = "view";
               } else if (simPlayerState.getPosition().distanceToSqr(position2.getPosition()) > 1.0E-6) {
                  str = "position " + simPlayerState.getPosition().distanceTo(position2.getPosition());
               } else {
                  PlayerPhysicsSimulator positionPrimary = simPlayerState.getPositionPrimary();
                  positionPrimary.setFactor(position2.getFactorAlt());
                  positionPrimary.setPrimaryFactor(position2.getPrimaryFactor());
                  positionPrimary.applyPosition(position2.getPosition());
                  positionPrimary.setSecondaryPosition(position2.getSecondaryPosition());
                  str = positionPrimary.resolvePosition(position2);
               }

               String text3 = str;
               if (text3 != null) {
                  self.resetText(text3);
                  return false;
               } else {
                  if (self.enabled && !self.walkConfig.getComponent().getWalk().isNoRotations()) {
                     float amount = Math.abs(position2.getFactorAlt() - simPlayerState.getFactorAlt()) <= 180.0F
                        ? position2.getFactorAlt()
                        : simPlayerState.getFactorAlt() + Mth.wrapDegrees(position2.getFactorAlt() - simPlayerState.getFactorAlt());
                     LocalPlayer player = MinecraftAccessor.getPlayer();
                     if (player != null) {
                        LocalPlayer player2 = player;
                        player2.setYRot(amount);
                        player2.setXRot(position2.getPrimaryFactor());
                     }

                     simPlayerState.setFactor(amount);
                     simPlayerState.setPrimaryFactor(position2.getPrimaryFactor());
                  }

                  Iterable itemsPrimary = extendedNestedState2.getItemsPrimary();
                  WalkSessionContext walkConfig2 = self.walkConfig;

                  for (Object item : itemsPrimary) {
                     String text4 = (String)item;
                     walkConfig2.recordText(text4);
                  }

                  itemsPrimary = stateData.getItems();
                  walkConfig2 = self.walkConfig;

                  for (Object item2 : itemsPrimary) {
                     String text5 = (String)item2;
                     walkConfig2.recordText(text5);
                  }

                  self.processWalkPathExecutorPrimary(pathWalker);
                  self.processWalkPathExecutor(pathWalker);
                  extendedNestedState2.setPrimaryClientClass(self.secondaryClientClass);
                  self.primaryText = pathWalker.primaryText + " [planned ahead]";
                  self.finalCount = extendedNestedState2.getCount();
                  self.walkConfig.getWalkProgress().setPathIndex(stateData.getWalkConfig().getWalkProgress().getPathIndex());
                  self.walkConfig.getWalkProgress().setLookIndex(stateData.getWalkConfig().getWalkProgress().getLookIndex());
                  self.walkConfig.setTargetPosition(stateData.getWalkConfig().getTargetPosition());
                  Vec3 position3 = simPlayerState.getPosition();
                  Vec3 secondaryPosition2 = simPlayerState.getSecondaryPosition();
                  self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
                  self.processPlayerPhysicsSimulator(simPlayerState);
                  WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
                  PlayerPhysicsSimulator simPlayerState2 = stateData.getWalkConfig().getSimPlayerState();
                  if (simPlayerState.getPosition().distanceToSqr(simPlayerState2.getPosition()) > 1.0E-6
                     || simPlayerState.getSecondaryPosition().distanceToSqr(simPlayerState2.getSecondaryPosition()) > 1.0E-6
                     || simPlayerState.isEnabled() != simPlayerState2.isEnabled()) {
                     WalkSessionContext walkConfig3 = self.walkConfig;
                     String text6 = simPlayerState.resolvePosition(simPlayerState2);
                     double distance = simPlayerState.getPosition().distanceTo(simPlayerState2.getPosition());
                     Vec3 secondaryPosition3 = simPlayerState.getSecondaryPosition();
                     Vec3 secondaryPosition4 = simPlayerState2.getSecondaryPosition();
                     double distance2 = position3.distanceTo(position2.getPosition());
                     Vec3 secondaryPosition5 = position2.getSecondaryPosition();
                     double value = distance2;
                     Vec3 vec = secondaryPosition4;
                     Vec3 vec2 = secondaryPosition3;
                     double value2 = distance;
                     String text7 = text6;
                     walkConfig3.recordText(
                        "PLAN_STEP differs: "
                           + text7
                           + " by "
                           + value2
                           + " (velocity "
                           + vec2
                           + " for "
                           + vec
                           + ") from a start "
                           + value
                           + " off the plan's (velocity "
                           + secondaryPosition2
                           + " for "
                           + secondaryPosition5
                           + ")"
                     );
                     if (simPlayerState.getPosition().distanceToSqr(simPlayerState2.getPosition()) > 1.0E-4 || simPlayerState.isEnabled() != simPlayerState2.isEnabled()) {
                        self.pendingQueue.clear();
                        self.detailedCount = 0;
                     }

                     self.resetText("step");
                  }

                  self.primaryPosition = simPlayerState.getPosition();
                  return true;
               }
            }
         }
      }
   }

    static MovementInputDriver.Intent resolveMovementDriverPrimary(WalkPathExecutor self, MovementInputDriver movementInputDriver, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, PathLookController pathLookController, boolean flag, Float floatVal, boolean enabled, Vec3 vec, Float factor, int index, Vec3 vec2) {
      boolean matched = idx == CollectionsKt.getLastIndex(self.walkConfig.getItems())
         && playerPhysicsSimulator.getPosition().distanceTo(self.secondaryClientClass.waypointAt(idx)) < self.walkConfig.getComponent().getThreshold();
      boolean matched2 = vec2 == null && matched;
      boolean matched3 = playerPhysicsSimulator.isStatePrimary() || playerPhysicsSimulator.getActiveEnabledComponent();
      if (matched2 && matched3) {
         return movementInputDriver.getNestedState();
      } else if (matched && matched3 && vec2 != null && movementInputDriver.getNestedState().getContext() == MovementInputDriver.Mode.EXPLICIT) {
         return movementInputDriver.getNestedState();
      } else {
         Vec3 vec3 = vec;
         if (vec == null) {
            vec3 = enabled ? self.secondaryClientClass.waypointAt(idx) : null;
         }

         MovementInputDriver.Intent intent = pathLookController.computeLookTarget(playerPhysicsSimulator, idx, vec2, flag, floatVal, vec3, enabled);
         MovementInputDriver.Intent nestedState2 = self.nestedState;
         if (nestedState2 != null) {
            return nestedState2;
         } else {
            if (index != 3 && !matched3) {
               RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
               if (routeJump == null) {
                  RouteJump routeJump2 = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
                  if (routeJump2 != null) {
                     RouteJump routeJump3 = routeJump2;
                     routeJump2 = routeJump3.getLaunch() == idx && !playerPhysicsSimulator.isStateAlternate() ? routeJump3 : null;
                     if (routeJump2 != null) {
                        RouteJump routeJump4 = routeJump2;
                        if (index == 2) {
                           if (!playerPhysicsSimulator.isEnabled() && self.isPlayerPhysicsSimulatorSecondaryAlt(playerPhysicsSimulator, routeJump4.getJump())) {
                              Float lockedYawForNode = pathLookController.getLockedYawForNode(idx + 1);
                              return WalkPathExecutor.valueWithDefaults(intent, lockedYawForNode != null ? lockedYawForNode : routeJump4.getJump().getYaw(), idx + 1, 0.0F, 8, null);
                           }

                           if (self.resolveCountFallback(idx) != null || self.resolvePositionAlt(playerPhysicsSimulator, routeJump4) != null) {
                              Float amount = WalkPathExecutor.invokeWithDefaultsAlt(self, routeJump4, self.secondaryClientClass.waypointAt(idx), 0, 4, null);
                              if (amount != null) {
                                 float amount2 = amount.floatValue();
                                 pathLookController.lockYawForNode(idx + 1, amount2);
                                 return WalkPathExecutor.valueWithDefaults(intent, amount2, idx + 1, 0.0F, 8, null);
                              }
                           }
                        }

                        if (routeJump4.getJump().getHops() == 0) {
                           Float amount3 = self.resolveFactorAlt(playerPhysicsSimulator, routeJump4);
                           if (amount3 != null) {
                              float amount4 = amount3.floatValue();
                              return WalkPathExecutor.valueWithDefaults(intent, amount4, idx + 1, 0.0F, 8, null);
                           }
                        }

                        if (index == 1 && self.isPlayerPhysicsSimulatorSecondaryAlt(playerPhysicsSimulator, routeJump4.getJump())) {
                           return WalkPathExecutor.valueWithDefaults(intent, routeJump4.getJump().getYaw(), idx + 1, 0.0F, 8, null);
                        }
                     }
                  }
               } else {
                  ParkourJump jump = routeJump.getJump();
                  boolean matched4 = playerPhysicsSimulator.isStateAlternate() && ((KeyNode)self.walkConfig.getItems().get(routeJump.getLaunch())).isClimbable();
                  boolean matched5 = !playerPhysicsSimulator.isEnabled() && !matched4;
                  boolean matched6 = matched5 && self.isPlayerPhysicsSimulator(playerPhysicsSimulator, jump);
                  if (matched5 && matched6 && playerPhysicsSimulator.getSecondaryPosition().y < 0.0) {
                     if (playerPhysicsSimulator.getDistanceAlternate() - jump.getLandingFeet().y < 0.8
                        && self.isCount(idx)
                        && WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), jump.getLandingFeet()) < 1.0) {
                        return WalkPathExecutor.valueWithDefaults(
                           intent, self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1).getJump().getYaw(), idx + 1, 0.0F, 8, null
                        );
                     }

                     if (self.isStateAlt(jump, idx)
                        && WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), jump.getLandingFeet()) < 2.0
                        && WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), jump.getLandingFeet())
                           < WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), jump.getTakeoff())
                        && self.isPlayerPhysicsSimulatorExtra(playerPhysicsSimulator, jump.getLandingFeet().y, 6)) {
                        Float lockedYawForNode2 = pathLookController.getLockedYawForNode(idx);
                        float amount5 = lockedYawForNode2 != null ? lockedYawForNode2 : jump.getYaw();
                        Float amount6;
                        if (self.hasCountPrimary(idx + 1)) {
                           amount6 = intent.getYaw();
                        } else {
                           amount6 = WalkPathExecutor.invokeWithDefaultsExtra(self, idx, self.resolveCount(idx + 1), 0, 4, null);
                        }
                        if (amount6 != null) {
                           float amount7 = amount6.floatValue();
                           Float amount8 = Math.abs(Mth.wrapDegrees(amount7 - amount5)) >= 10.0F ? amount6 : null;
                           if (amount8 != null) {
                              amount7 = amount8.floatValue();
                              return WalkPathExecutor.valueWithDefaults(intent, amount7, idx + 1, 0.0F, 8, null);
                           }
                        }
                     }
                  }

                  if (((self.secondaryStateValue != null) && (self.secondaryStateValue.isEnabled())) || factor != null) {
                     return WalkPathExecutor.computeIntent(intent, factor != null ? factor : jump.getYaw(), idx, factor != null ? 0.08F : 0.25F);
                  }

                  if (index == 2 && self.secondaryStateValue == null && !matched4) {
                     if (matched5) {
                        Float lockedYawForNode3 = pathLookController.getLockedYawForNode(idx);
                        if (lockedYawForNode3 != null) {
                           float amount9 = lockedYawForNode3.floatValue();
                           return WalkPathExecutor.valueWithDefaults(intent, amount9, idx, 0.0F, 8, null);
                        }
                     } else {
                        Float amount10 = WalkPathExecutor.invokeWithDefaultsAlt(self, routeJump, playerPhysicsSimulator.getPosition(), 0, 4, null);
                        if (amount10 != null) {
                           float amount11 = amount10.floatValue();
                           pathLookController.lockYawForNode(idx, amount11);
                           return WalkPathExecutor.valueWithDefaults(intent, amount11, idx, 0.0F, 8, null);
                        }
                     }
                  }

                  if (matched6 || self.secondaryStateValue != null) {
                     return WalkPathExecutor.valueWithDefaults(intent, jump.getYaw(), idx, 0.0F, 8, null);
                  }

                  Float amount12 = self.resolveFactorAlt(playerPhysicsSimulator, routeJump);
                  if (amount12 != null) {
                     float amount13 = amount12.floatValue();
                     return WalkPathExecutor.valueWithDefaults(intent, amount13, idx, 0.0F, 8, null);
                  }

                  if (index == 1 && playerPhysicsSimulator.isEnabled() && self.isPlayerPhysicsSimulatorSecondaryAlt(playerPhysicsSimulator, jump)) {
                     return WalkPathExecutor.valueWithDefaults(intent, jump.getYaw(), idx, 0.0F, 8, null);
                  }
               }
            }

            return matched2
               ? MovementInputDriver.Intent.copyWithDefaults(intent, movementInputDriver.getNestedState().getYaw(), 0.0F, 0.0F, 0.0F, 0.0F, null, 0.0F, 0L, false, 510, null)
               : intent;
         }
      }
   }

    static boolean isStateExtended(WalkPathExecutor self) {
      if (self.detailedCount <= 0) {
         return false;
      } else {
         PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
         WalkPathPlanStep planStep = (WalkPathPlanStep)self.pendingQueue.firstOrNull();
         if (planStep != null
            && self.nestedState == null
            && (self.enabled || self.walkConfig.getComponent().getWalk().isNoRotations())
            && !(planStep.getStart().distanceToSqr(simPlayerState.getPosition()) > 1.0E-4)
            && !(planStep.getVelocity().distanceToSqr(simPlayerState.getSecondaryPosition()) > 1.0E-4)
            && (!planStep.getControls().isSprint() || self.internalEnabled)) {
            self.pendingQueue.removeFirst();
            int detailedCount2 = self.detailedCount;
            self.detailedCount = detailedCount2 + -1;
            self.primaryText = "committed jump (" + self.detailedCount + " more)";
            if (self.directNestedState != null) {
               PathLookController.Flight directNestedState2 = self.directNestedState;
               self.alternateNestedState = directNestedState2;
               self.directNestedState = null;
            }

            self.stateValue = planStep.getControls();
            self.movementDriver = planStep.getRotation().getMovementDriver();
            self.alternateClientClass = PathLookController.copyWithDefaults(planStep.getAttention(), null, null, null, null, 15, null);
            self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
            self.processPlayerPhysicsSimulator(simPlayerState);
            WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
            if (simPlayerState.getPosition().distanceToSqr(planStep.getEnd()) > 1.0E-4 || simPlayerState.getSecondaryPosition().distanceToSqr(planStep.getEndVelocity()) > 1.0E-4) {
               self.pendingQueue.clear();
               self.detailedCount = 0;
            }

            self.secondaryNestedState = self.secondaryNestedState.getState();
            self.primaryPosition = simPlayerState.getPosition();
            self.fallbackCount = 0;
            self.extendedCount = 0;
            return true;
         } else {
            self.detailedCount = 0;
            return false;
         }
      }
   }
}
