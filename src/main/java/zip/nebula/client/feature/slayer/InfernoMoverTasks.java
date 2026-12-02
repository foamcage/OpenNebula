package zip.nebula.client.feature.slayer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoDodgeController;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardPathfinder;
import zip.nebula.client.feature.slayer.inferno.InfernoMovementSimulator;
import zip.nebula.client.feature.slayer.inferno.InfernoWaitController;

/** Extracted helper routines for {@link InfernoMover}. */
final class InfernoMoverTasks {
    private InfernoMoverTasks() {}

    static void updateTickTelemetry(InfernoMover self) {
      Double value = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player.onGround() && !player.isInLava()) {
         InfernoMover.lastGroundedY = player.getY();
      }

      InfernoMover.cameraTurnSpeed = Float.isNaN(InfernoMover.prevPlayerYaw)
         ? 0.0
         : Math.hypot((double)Mth.wrapDegrees(player.getYRot() - InfernoMover.prevPlayerYaw), (double)(player.getXRot() - InfernoMover.prevPlayerPitch));
      InfernoMover.prevPlayerYaw = player.getYRot();
      InfernoMover.prevPlayerPitch = player.getXRot();
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      if ((secondaryLivingEntity != null ? secondaryLivingEntity.getId() : -1) != InfernoMover.trackedFocusEntityId) {
         InfernoMover.trackedFocusEntityId = secondaryLivingEntity != null ? secondaryLivingEntity.getId() : -1;
         InfernoMover.focusChangedTick = InfernoBossController.INSTANCE.getTimestamp();
         InfernoMover.firstFacedFocusTick = -1L;
         if (InfernoMover.activePlan != null) {
            InfernoMover.MovePlan movePlan = InfernoMover.activePlan;
            InfernoMover.MovePlan movePlan2 = movePlan.getPriority() == InfernoMover.MovePriority.REACH || movePlan.getPriority() == InfernoMover.MovePriority.BACK ? movePlan : null;
            if (movePlan2 != null) {
               InfernoMover.MovePlan movePlan3 = movePlan2;
               InfernoMover.INSTANCE.endPlan(movePlan3, "focus changed");
            }
         }

         InfernoMover.lastFailureLogs.remove(InfernoMover.MovePriority.REACH);
         InfernoMover.modeCooldowns.remove(InfernoMover.MovePriority.REACH);
         InfernoMover.reachStalledSinceTick = -1L;
         InfernoMover.outOfReachTicks = 0;
         InfernoMover.softReachTicks = 0;
         InfernoMover.airborneTargetTicks = 0;
         InfernoMover.tooCloseTicks = 0;
         InfernoMover.recentFocusDistances.clear();
      }

      if (secondaryLivingEntity != null) {
         InfernoMover.recentFocusDistances.addLast(WorldUtils.horizontalDistance(player.position(), secondaryLivingEntity.getRootVehicle().position()));
      }

      if (InfernoMover.recentFocusDistances.size() > 6) {
         InfernoMover.recentFocusDistances.removeFirst();
      }

      if (InfernoMover.tankingCurrentBeam && InfernoMover.activePlan == null && InfernoMover.ticksUntilBeamHitDefault(self, player.getBoundingBox(), 8, false, 4, null) > 8) {
         InfernoMover.tankingCurrentBeam = false;
      }

      if (InfernoSlayerFeature.INSTANCE.getEntry() != null && InfernoMover.activePlan != null) {
         InfernoMover.MovePlan movePlan4 = InfernoMover.activePlan;
         InfernoMover.MovePlan movePlan5 = !movePlan4.getPriority().isUrgent() ? movePlan4 : null;
         if (movePlan5 != null) {
            InfernoMover.MovePlan movePlan6 = movePlan5;
            InfernoMover.INSTANCE.endPlan(movePlan6, "our pillar is up");
         }
      }

      if (InfernoBossController.INSTANCE.getSecondaryEntries() != InfernoMover.lastDemonPositions) {
         InfernoMover.lastDemonPositions = InfernoBossController.INSTANCE.getSecondaryEntries();
         InfernoMover.spotReadyTick = -1L;
         InfernoMover.cachedSpotGoalTick = -1L;
         InfernoMover.lastFailureLogs.remove(InfernoMover.MovePriority.SPOT);
      }

      if (InfernoMover.spotReadyTick < 0L && !InfernoBossController.INSTANCE.getSecondaryEntries().isEmpty() && !InfernoBossController.INSTANCE.getEntries().isEmpty()) {
         InfernoMover.spotReadyTick = InfernoBossController.INSTANCE.getTimestamp() + RangesKt.random(InfernoMover.DEMON_REACTION_TICKS, Random.Default);
      }

      LivingEntity livingEntity;
      if (secondaryLivingEntity != null) {
         livingEntity = secondaryLivingEntity.getVehicle() == null ? secondaryLivingEntity : null;
      } else {
         livingEntity = null;
      }

      LivingEntity livingEntity2 = livingEntity;
      if (InfernoMover.firstFacedFocusTick < 0L && livingEntity2 != null && self.isFacingEntity(livingEntity2)) {
         InfernoMover.firstFacedFocusTick = InfernoBossController.INSTANCE.getTimestamp();
      }

      boolean matched = livingEntity2 != null && self.isTargetInReachFromPlayer(livingEntity2);
      InfernoMover.outOfReachTicks = livingEntity2 != null && !matched ? InfernoMover.outOfReachTicks + 1 : 0;
      InfernoMover.softReachTicks = livingEntity2 != null && matched && !self.canHitInIdealRange(livingEntity2) && !self.isFocusApproaching() ? InfernoMover.softReachTicks + 1 : 0;
      if (livingEntity2 == null || matched) {
         InfernoMover.reachStalledSinceTick = -1L;
      }

      label217: {
         if (livingEntity2 != null) {
            Double value2 = InfernoMovementSimulator.INSTANCE.findStandableFloorY(livingEntity2.getX(), livingEntity2.getZ(), livingEntity2.getY(), 8.0);
            Double value3;
            if (value2 != null) {
               double value4 = value2.doubleValue();
               value3 = livingEntity2.getY() - value4;
            } else {
               value3 = null;
            }

            if (value3 != null) {
               value = value3;
               break label217;
            }
         }

         value = 0.0;
      }

      double value5 = value;
      InfernoMover.targetHeightAboveFloor = value5;
      boolean matched2 = livingEntity2 != null && value5 <= 1.0 && WorldUtils.horizontalDistance(player.position(), livingEntity2.position()) < 1.4;
      InfernoMover.tooCloseTicks = matched2 ? InfernoMover.tooCloseTicks + 1 : 0;
      InfernoMover.airborneTargetTicks = value5 > 1.0 ? InfernoMover.airborneTargetTicks + 1 : 0;
      int idx = InfernoMover.airborneTargetTicks;
      InfernoMover.targetHoverOffset = ((1 <= idx) && (idx < 16)) ? value5 : 0.0;
   }

    static WalkPathExecutor.Controls stepTapPlan(InfernoMover self, InfernoMover.MovePlan movePlan, InfernoMover.TimedInput timedInput) {
      if (movePlan.getReleasedAtTick() < 0L) {
         String str = self.checkTapInterruption(movePlan, timedInput);
         if (str == null) {
            int elapsedTicks = movePlan.getElapsedTicks();
            movePlan.setElapsedTicks(elapsedTicks + 1);
            if (movePlan.getElapsedTicks() >= timedInput.getTicks() && movePlan.getGuard() == null) {
               movePlan.setReleasedAtTick(InfernoBossController.INSTANCE.getTimestamp());
            }

            InfernoMover.lastOutputInput = timedInput.getInput();
            return InfernoMover.lastOutputInput;
         }

         if (str.length() > 0) {
            String text;
            String text2;
            InfernoMover.MovePriority movePriority;
            String text3;
            label68: {
               text2 = "Inferno Mover";
               movePriority = movePlan.getPriority();
               text3 = str;
               LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
               if (secondaryLivingEntity != null) {
                  LivingEntity livingEntity = secondaryLivingEntity;
                  InfernoMover.MovePriority movePriority2 = movePriority;
                  String text4 = "Inferno Mover";
                  String text5 = ", " + InfernoMover.INSTANCE.formatTargetTelemetry(livingEntity);
                  text2 = text4;
                  movePriority = movePriority2;
                  text3 = str;
                  text = text5;
                  if (text5 != null) {
                     break label68;
                  }
               }

               text = "";
            }

            String text6 = text;
            String text7 = text3;
            NebulaChatLogger.logText(text2, movePriority + " tap cut: " + text7 + text6);
         }

         movePlan.setReleasedAtTick(InfernoBossController.INSTANCE.getTimestamp());
      }

      LocalPlayer player = MinecraftAccessor.getPlayer();
      boolean flag = Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z) >= 0.03
         && InfernoBossController.INSTANCE.getTimestamp() - movePlan.getReleasedAtTick() < 8L;
      if (player.onGround() && !flag) {
         self.endPlan(movePlan, "settled");
         if (movePlan.getPriority() == InfernoMover.MovePriority.SPOT || movePlan.getPriority() == InfernoMover.MovePriority.REACH) {
            long val = RangesKt.random(InfernoMover.SETTLE_COOLDOWN_TICKS, Random.Default);
            InfernoMover.modeCooldowns.put(InfernoMover.MovePriority.SPOT, InfernoBossController.INSTANCE.getTimestamp() + val);
            InfernoMover.modeCooldowns.put(InfernoMover.MovePriority.REACH, InfernoBossController.INSTANCE.getTimestamp() + val);
         }

         return self.computeIdleInput();
      } else {
         return self.computeIdleInput();
      }
   }

    static boolean planWalkToBestSpot(InfernoMover self, InfernoMover.MovePriority movePriority, List list) {
      Vec3 lookAnchorPosition = self.getLookAnchorPosition();
      boolean flag = self.shouldSprint();
      ArrayList list2 = new ArrayList();

      for (Vec3 vec : ((Iterable<Vec3>)(list))) {
         InfernoMovementSimulator.SimulationOutcome simulationOutcome = InfernoMovementSimulator.INSTANCE.simulateWalkTo(vec, lookAnchorPosition, InfernoMover.lastOutputInput, flag, movePriority.isAllowEdge(), self.allowsBeamTanking(movePriority));
         if (simulationOutcome.isSafe() && !simulationOutcome.isCrossedBeam()) {
            return self.activatePlan(
               new InfernoMover.MovePlan(movePriority, vec), vec, list2.size() + 1 + " of " + list.size() + ", " + simulationOutcome.getTicks() + "t"
            );
         }

         list2.add(TuplesKt.to(vec, simulationOutcome));
      }

      Iterable iterable = list2;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         Pair pair = (Pair)item;
         if (((InfernoMovementSimulator.SimulationOutcome)pair.getSecond()).isSafe() || InfernoMover.INSTANCE.canTankOutcome(movePriority, (InfernoMovementSimulator.SimulationOutcome)pair.getSecond())) {
            obj = item;
            break;
         }
      }

      Pair pair2 = (Pair)obj;
      if (pair2 == null) {
         InfernoMover.modeCooldowns.put(movePriority, InfernoBossController.INSTANCE.getTimestamp() + self.getModeCooldownTicks(movePriority));
         String str;
         if (list2.isEmpty()) {
            str = "no spots";
         } else {
            Iterable iterable2 = list2;
            str = KotlinStdlib.joinToString(GroupingKt.eachCount(new InfernoMover.WalkOutcomeGrouping(iterable2)).entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> InfernoMover.formatWalkFailureCount((java.util.Map.Entry) entry)), 31);
         }

         self.logUniqueFailure(movePriority, "walk", str);
         return false;
      } else {
         Vec3 vec2 = (Vec3)pair2.component1();
         InfernoMovementSimulator.SimulationOutcome simulationOutcome2 = (InfernoMovementSimulator.SimulationOutcome)pair2.component2();
         if (simulationOutcome2.isCrossedBeam() || Objects.equals(simulationOutcome2.getFailureReason(), "beam")) {
            InfernoMover.INSTANCE.markTankingBeam();
         }

         obj = InfernoMover.INSTANCE;
         InfernoMover.MovePlan movePlan = new InfernoMover.MovePlan(movePriority, vec2);
         String failureReason = simulationOutcome2.getFailureReason();
         if (failureReason == null) {
            failureReason = "beam";
         }

         return ((InfernoMover)obj).activatePlan(movePlan, vec2, "through the " + failureReason);
      }
   }

    static boolean planReachMove(InfernoMover self) {
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      if (secondaryLivingEntity == null) {
         return false;
      } else {
         LivingEntity livingEntity = secondaryLivingEntity;
         if (self.isFacingEntity(livingEntity) && !(InfernoMover.cameraTurnSpeed >= 6.0)) {
            double value = !self.isTargetInReachFromPlayer(livingEntity) && self.isFocusApproaching() ? 4.5 : 3.0;
            double value2 = livingEntity == InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII) ? 2.5 : 1.5;
            Function0 action = () -> InfernoMover.getAdjustedTargetBox(livingEntity);
            Function1 callback = vec -> InfernoMover.eyeDistanceToBox(action, (Vec3) vec);
            double value3 = ((Number)callback.invoke(MinecraftAccessor.getPlayer().position())).doubleValue();
            if (InfernoMover.targetHoverOffset > 0.0 && value3 <= value && self.hasMeleeSightToBox(MinecraftAccessor.getPlayer().getEyePosition(), (AABB)action.invoke())) {
               return false;
            } else {
               Function1 callback2 = vec -> InfernoMover.meetsMinimumSpacing(livingEntity, value2, (Vec3) vec);
               Function1 callback3 = vec -> InfernoMover.isIdealReachSpot(callback2, callback, value, action, (Vec3) vec);
               Function1 callback4 = tapCandidate -> InfernoMover.formatReachLog(callback, livingEntity, (InfernoMover.TapCandidate) tapCandidate);
               Function1 callback5 = tapCandidate -> InfernoMover.createReachGuard(callback3, callback2, livingEntity, (InfernoMover.TapCandidate) tapCandidate);
               InfernoMover.TapBatch tapBatch = self.evaluateTapBatch(InfernoMover.MovePriority.REACH, InfernoMover.buildTimedInputsDefault(self, self.getForwardTapInputs(), InfernoMover.REACH_TAP_TICKS, false, 4, null));
               InfernoMover.TapCandidate tapCandidate2 = InfernoMover.selectBestCandidateDefault(self, tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.candidateMatchesReachGoal(callback3, (InfernoMover.TapCandidate) tapCandidate)), null, null, 6, null);
               if (tapCandidate2 != null) {
                  return InfernoMover.INSTANCE.commitTapPlan(InfernoMover.MovePriority.REACH, tapCandidate2, (String)callback4.invoke(tapCandidate2), (InfernoMover.TapGuard)callback5.invoke(tapCandidate2));
               } else if (self.isTargetAirborneLong() && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity.position()) <= 3.0) {
                  return self.planSneakUnderAirborne(livingEntity, value);
               } else {
                  tapCandidate2 = self.planAroundObstacle(callback3, callback2, ((kotlin.jvm.functions.Function0) () -> InfernoMover.appendLateralReachBatch(tapBatch)));
                  if (tapCandidate2 != null) {
                     return InfernoMover.INSTANCE.commitTapPlan(InfernoMover.MovePriority.REACH, tapCandidate2, "around, " + callback4.invoke(tapCandidate2), (InfernoMover.TapGuard)callback5.invoke(tapCandidate2));
                  } else {
                     Function1 callback6 = tapCandidate -> InfernoMover.isCloserReachCandidate(callback2, callback, value3, (InfernoMover.TapCandidate) tapCandidate);
                     InfernoMover.TapCandidate tapCandidate3 = InfernoMover.selectBestCandidateDefault(
                        self, tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.isStraightCloserCandidate(callback6, (InfernoMover.TapCandidate) tapCandidate)), null, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.scoreStraightReachCandidate(callback, (InfernoMover.TapCandidate) tapCandidate)), 2, null
                     );
                     if (tapCandidate3 == null) {
                        tapCandidate3 = InfernoMover.selectBestCandidateDefault(self, tapBatch, callback6, null, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.scoreFallbackReachCandidate(callback, (InfernoMover.TapCandidate) tapCandidate)), 2, null);
                        if (tapCandidate3 == null) {
                           return self.recordTapFailure(InfernoMover.MovePriority.REACH, tapBatch);
                        }
                     }

                     InfernoMover.TapCandidate tapCandidate4 = tapCandidate3;
                     Long val = InfernoMover.reachStalledSinceTick;
                     long val2 = val.longValue();
                     long val3 = (val2 >= 0L ? val : null) != null ? val2 >= 0L ? val : null : InfernoBossController.INSTANCE.getTimestamp();
                     self.commitTapPlan(InfernoMover.MovePriority.REACH, tapCandidate4, "closer, " + callback4.invoke(tapCandidate4), (InfernoMover.TapGuard)callback5.invoke(tapCandidate4));
                     if (!self.isTargetAirborneLong()) {
                        InfernoMover.reachStalledSinceTick = val3;
                     }

                     return true;
                  }
               }
            }
         } else {
            return false;
         }
      }
   }

    static WalkPathExecutor.Controls stepActivePlan(InfernoMover self) {
      if (InfernoMover.activePlan == null) {
         return self.computeIdleInput();
      } else {
         InfernoMover.MovePlan movePlan = InfernoMover.activePlan;
         if (movePlan.getPriority() == InfernoMover.MovePriority.HOP) {
            return self.stepHopPlan(movePlan);
         } else {
            InfernoMover.TimedInput timedInput = movePlan.getTimedInput();
            if (timedInput != null) {
               return InfernoMover.INSTANCE.stepTapPlan(movePlan, timedInput);
            } else {
               Vec3 walkTarget = movePlan.getWalkTarget();
               if (walkTarget == null) {
                  WalkPathExecutor.Controls controls = self.computeIdleInput();
                  InfernoMover.INSTANCE.dropPlanWithCooldown(movePlan, "no spot");
                  return controls;
               } else {
                  Vec3 vec = walkTarget;
                  LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
                  if (MinecraftAccessor.getPlayer().isSprinting() && secondaryLivingEntity != null && InfernoMover.distanceToEntityBoxDefault(self, secondaryLivingEntity, null, 2, null) <= 6.0) {
                     InfernoMover.lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, true, 31, null);
                     return InfernoMover.lastOutputInput;
                  } else {
                     InfernoMovementSimulator.SimulationOutcome simulationOutcome = InfernoMovementSimulator.INSTANCE
                        .simulateWalkTo(
                           vec,
                           self.getLookAnchorPosition(),
                           InfernoMover.lastOutputInput,
                           self.shouldSprint(),
                           movePlan.getPriority().isAllowEdge(),
                           self.allowsBeamTanking(movePlan.getPriority())
                        );
                     boolean flag = movePlan.getPriority().isAllowEdge() && Objects.equals(simulationOutcome.getFailureReason(), "red") && self.isStandingInFireOrLava();
                     if (!simulationOutcome.isSafe() && !flag && !self.canTankOutcome(movePlan.getPriority(), simulationOutcome)) {
                        self.dropPlanWithCooldown(movePlan, simulationOutcome.getFailureReason() + " at " + simulationOutcome.getTicks() + "t");
                        return self.computeIdleInput();
                     } else {
                        if (simulationOutcome.isCrossedBeam() || Objects.equals(simulationOutcome.getFailureReason(), "beam")) {
                           self.markTankingBeam();
                        }

                        PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
                        if (position.isEnabled() && WorldUtils.horizontalDistance(position.getPosition(), vec) <= 0.6) {
                           self.endPlan(movePlan, "arrived");
                           return self.computeIdleInput();
                        } else {
                           InfernoMover.lastOutputInput = InfernoMovementSimulator.INSTANCE.steerToward(position, vec, InfernoMover.lastOutputInput, self.shouldSprint());
                           return InfernoMover.lastOutputInput;
                        }
                     }
                  }
               }
            }
         }
      }
   }

    static Vec3 resolveSpotAt(InfernoMover self, double doubleVal, double doubleVal2, double doubleVal3) {
      double referenceGroundY = self.getReferenceGroundY();
      int idx = (int)Math.ceil(Math.hypot(doubleVal - MinecraftAccessor.getPlayer().getX(), doubleVal2 - MinecraftAccessor.getPlayer().getZ()));
      Iterable intRange = new IntRange(0, idx);
      Collection list = new ArrayList();
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         Double[] doubleVals = new Double[]{referenceGroundY + (double)index, referenceGroundY - (double)index};
         Iterable iterable = CollectionsKt.listOf(doubleVals);
         CollectionsKt.addAll(list, iterable);
      }

      Iterator it2 = ((List)list).iterator();

      Vec3 vec;
      while (true) {
         if (!it2.hasNext()) {
            vec = null;
            break;
         }

         label40: {
            double value = ((Number)it2.next()).doubleValue();
            Double value2 = InfernoMovementSimulator.findStandableFloorYDefault(InfernoMovementSimulator.INSTANCE, doubleVal, doubleVal2, value + doubleVal3, 0.0, 8, null);
            if (value2 != null) {
               Double value3 = value2;
               double value4 = value3.doubleValue();
               double value5 = doubleVal3 + 0.6;
               double value6 = value4 - value;
               Double value7 = ((-0.6 <= value6) && (value6 <= value5)) ? value3 : null;
               if ((((-0.6 <= value6) && (value6 <= value5)) ? value3 : null) != null) {
                  value4 = value7.doubleValue();
                  vec = new Vec3(doubleVal, value4, doubleVal2);
                  break label40;
               }
            }

            vec = null;
         }

         Vec3 vec2 = vec;
         if (vec2 != null) {
            vec = vec2;
            break;
         }
      }

      return vec;
   }

    static List buildTimedInputs(InfernoMover self, List list, IntRange intRange, boolean flag) {
      List list2;
      if (flag) {
         Iterable iterable = intRange;
         Collection list3 = new ArrayList();
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            int index = idx;
            Iterable iterable2 = list;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item : iterable2) {
               WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)item;
               list4.add(new InfernoMover.TimedInput(controls, index));
            }

            Iterable iterable3 = (List)list4;
            CollectionsKt.addAll(list3, iterable3);
         }

         list2 = (List)list3;
      } else {
         Iterable iterable4 = list;
         Collection list5 = new ArrayList();

         for (Object item2 : iterable4) {
            WalkPathExecutor.Controls controls2 = (WalkPathExecutor.Controls)item2;
            Iterable iterable5 = intRange;
            Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));
            Iterator it2 = iterable5.iterator();

            while (it2.hasNext()) {
               int index2 = ((IntIterator)it2).nextInt();
               list6.add(new InfernoMover.TimedInput(controls2, index2));
            }

            Iterable iterable6 = (List)list6;
            CollectionsKt.addAll(list5, iterable6);
         }

         list2 = (List)list5;
      }

      return list2;
   }

    static boolean planBackoffMove(InfernoMover self) {
      LivingEntity livingEntity = self.findTooCloseEntity();
      if (livingEntity == null) {
         return false;
      } else {
         LivingEntity livingEntity2 = livingEntity;
         boolean flag = livingEntity2 == InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII)
            && InfernoSlayerFeature.INSTANCE.getDodgeBeam();
         double value = flag ? 2.6 : 2.2;
         double value2 = flag ? 1.6 : 1.4;
         Function1 callback = vec -> InfernoMover.distanceFromBackoffEntity(livingEntity2, (Vec3) vec);
         List list;
         if (PowerOrbAreaTracker.INSTANCE.resolveDistance(MinecraftAccessor.getPlayer().position()) > 0.0) {
            list = InfernoMover.RETREAT_INPUTS;
         } else if (flag) {
            WalkPathExecutor.Controls[] controlsArr = new WalkPathExecutor.Controls[]{InfernoMover.INPUT_BACK, InfernoMover.INPUT_LEFT, InfernoMover.INPUT_RIGHT};
            list = CollectionsKt.listOf(controlsArr);
         } else {
            list = CollectionsKt.listOf(InfernoMover.INPUT_BACK);
         }

         List list2 = list;
         InfernoMover.TapBatch tapBatch = self.evaluateTapBatch(InfernoMover.MovePriority.BACK, InfernoMover.buildTimedInputsDefault(self, list2, InfernoMover.DODGE_TAP_TICKS, false, 4, null));
         InfernoMover.TapCandidate tapCandidate2 = self.selectBestCandidate(tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.meetsFallbackBackoffDistance(callback, value, (InfernoMover.TapCandidate) tapCandidate)), ((kotlin.jvm.functions.Function1) (_a0) -> InfernoMover.keepsTargetBridge((InfernoMover)(self), ((zip.nebula.client.feature.slayer.InfernoMover.TapCandidate) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> InfernoMover.outsideBridge((InfernoMover)(self), ((zip.nebula.client.feature.slayer.InfernoMover.TapCandidate) _a0))));
         if (tapCandidate2 == null) {
            tapCandidate2 = InfernoMover.selectBestCandidateDefault(self, tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.meetsPrimaryBackoffDistance(callback, value2, (InfernoMover.TapCandidate) tapCandidate)), null, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.negatedBackoffDistance(callback, (InfernoMover.TapCandidate) tapCandidate)), 2, null);
            if (tapCandidate2 == null) {
               return self.recordTapFailure(InfernoMover.MovePriority.BACK, tapBatch);
            }
         }

         InfernoMover.TapCandidate tapCandidate3 = tapCandidate2;
         return InfernoMover.commitTapPlanDefault(
            self,
            InfernoMover.MovePriority.BACK,
            tapCandidate3,
            NebulaRuntime.computeDistance(((Number)callback.invoke(tapCandidate3.getEndPosition())).doubleValue(), 1) + " from #" + livingEntity2.getId(),
            null,
            8,
            null
         );
      }
   }

    static InfernoMover.TapCandidate selectBestCandidate(InfernoMover self, InfernoMover.TapBatch tapBatch, Function1 callback, Function1 callback2, Function1 callback3) {
      Iterable candidates = tapBatch.getCandidates();
      Collection list = new ArrayList();

      for (Object item : candidates) {
         if ((Boolean)callback.invoke(item)) {
            list.add(item);
         }
      }

      Iterable iterable = (List)list;
      Comparator beamExposureComparator = ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         InfernoMover.TapCandidate cmpTapCandidate = (InfernoMover.TapCandidate)_cmpA3;
         Comparable cmpIsCrossedBeam = cmpTapCandidate.isCrossedBeam();
         cmpTapCandidate = (InfernoMover.TapCandidate)_cmpB3;
         Comparable cmpComparable = cmpIsCrossedBeam;
         return ComparisonsKt.compareValues(cmpComparable, cmpTapCandidate.isCrossedBeam());
      });
      Comparator primaryScoreComparator = ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         int cmpIdx = (beamExposureComparator).compare(_cmpA4, _cmpB4);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            Function1 cmpScoreSelector2 = (callback2);
            cmpIdx2 = ComparisonsKt.compareValues((Comparable)cmpScoreSelector2.invoke(_cmpA4), (Comparable)cmpScoreSelector2.invoke(_cmpB4));
         }

         return cmpIdx2;
      });
      return (InfernoMover.TapCandidate)CollectionsKt.minWithOrNull(iterable, ((java.util.Comparator) (_cmpA5, _cmpB5) -> {
         int cmpIdx3 = (primaryScoreComparator).compare(_cmpA5, _cmpB5);
         int cmpIdx22;
         if (cmpIdx3 != 0) {
            cmpIdx22 = cmpIdx3;
         } else {
            Function1 cmpScoreSelector22 = (callback3);
            cmpIdx22 = ComparisonsKt.compareValues((Comparable)cmpScoreSelector22.invoke(_cmpA5), (Comparable)cmpScoreSelector22.invoke(_cmpB5));
         }

         return cmpIdx22;
      }));
   }

    static Vec3 findSafeMeleeStandSpot(InfernoMover self, LivingEntity livingEntity) {
      if (!self.isEntityInHazard(livingEntity)) {
         return livingEntity.position();
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         double timestamp = (double)InfernoBossController.INSTANCE.getTimestamp();
         Sequence sequence = SequencesKt.mapNotNull(
            SequencesKt.flatMap(CollectionsKt.asSequence(new IntRange(-4, 4)), ((kotlin.jvm.functions.Function1) number -> InfernoMover.expandGridRow(livingEntity, KotlinReflectBridge.unboxInt(number)))),
            ((kotlin.jvm.functions.Function1) pair -> InfernoMover.projectGridPointToFloor(livingEntity, (kotlin.Pair) pair))
         );
         sequence = SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Vec3 cmpVec = (Vec3)_cmpA2;
         Comparable cmpComparable = cmpVec.distanceToSqr((player).position());
         cmpVec = (Vec3)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpVec.distanceToSqr((player).position()));
      }));
         Iterator it = sequence.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            Vec3 vec = (Vec3)item;
            AABB bounds = player.getBoundingBox().move(vec.subtract(player.position()));
            Vec3 vec2 = vec.add(0.0, 1.62, 0.0);
            if (!InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds, bounds, timestamp, timestamp + (double)100, null, 16, null)
               && InfernoMover.INSTANCE.distanceToEntityBox(livingEntity, vec2) <= 3.0
               && InfernoMover.INSTANCE.hasLineOfSightToEntity(vec2, livingEntity)) {
               obj = item;
               break;
            }
         }

         return (Vec3)obj;
      }
   }

    static boolean shouldJumpAttackAirborne(InfernoMover self) {
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      if (secondaryLivingEntity != null) {
         LivingEntity livingEntity = secondaryLivingEntity;
         secondaryLivingEntity = livingEntity.getVehicle() == null ? livingEntity : null;
         if (secondaryLivingEntity != null) {
            LivingEntity livingEntity2 = secondaryLivingEntity;
            if (self.isTargetAirborneLong()
               && !BlazeSlayerInfernoSkipper.INSTANCE.hasVecHolder()
               && InfernoBossController.INSTANCE.getTimestamp() >= InfernoMover.nextJumpAttackTick
               && InfernoSlayerFeature.INSTANCE.getEntry() == null
               && MinecraftAccessor.getPlayer().onGround()
               && !self.isTargetInReachFromPlayer(livingEntity2)
               && !self.hasUrgentHazard()) {
               PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
               InfernoMover.INPUT_JUMP.applyPlayerPhysicsSimulator(position);
               position.processTargetExtended();

               for (int i = 1; i < 13 && !position.isEnabled(); i++) {
                  if (self.isInReachWithSight(livingEntity2, position.getPosition())) {
                     InfernoMover.nextJumpAttackTick = InfernoBossController.INSTANCE.getTimestamp() + 10L;
                     double value = NebulaRuntime.computeDistance(livingEntity2.getY() - MinecraftAccessor.getPlayer().getY(), 1);
                     int id = livingEntity2.getId();
                     NebulaChatLogger.logText("Inferno Mover", "Jumping at #" + id + ", " + value + " up, in reach " + i + "t into the jump");
                     return true;
                  }

                  new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(position);
                  position.processTargetExtended();
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

    static boolean planSpotPositioning(InfernoMover self) {
      if (InfernoMover.cameraTurnSpeed >= 6.0) {
         return false;
      } else {
         InfernoMover.SpotGoal cachedSpotGoal2 = self.getCachedSpotGoal();
         if (cachedSpotGoal2 == null) {
            return false;
         } else {
            InfernoMover.SpotGoal spotGoal = cachedSpotGoal2;
            double value = ((Number)spotGoal.getErrorDistance().invoke(MinecraftAccessor.getPlayer().position())).doubleValue();
            InfernoMover.TapBatch tapBatch = self.evaluateTapBatch(
               InfernoMover.MovePriority.SPOT, InfernoMover.buildTimedInputsDefault(self, CollectionsKt.plus(self.getForwardTapInputs(), InfernoMover.LATERAL_AND_BACK_INPUTS), InfernoMover.REACH_TAP_TICKS, false, 4, null)
            );
            InfernoMover.TapCandidate tapCandidate2 = InfernoMover.selectBestCandidateDefault(self, tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.candidateSatisfiesSpot(spotGoal, (InfernoMover.TapCandidate) tapCandidate)), ((kotlin.jvm.functions.Function1) (_a0) -> InfernoMover.outsideBridge((InfernoMover)(self), ((zip.nebula.client.feature.slayer.InfernoMover.TapCandidate) _a0))), null, 4, null);
            if (tapCandidate2 != null) {
               return InfernoMover.commitTapPlanDefault(InfernoMover.INSTANCE, InfernoMover.MovePriority.SPOT, tapCandidate2, spotGoal.getLabel(), null, 8, null);
            } else {
               tapCandidate2 = self.planAroundObstacle(((kotlin.jvm.functions.Function1) (_a0) -> ((InfernoMover.SpotGoal)(spotGoal)).holds(((Vec3) _a0))), spotGoal.getSafetyPredicate(), ((kotlin.jvm.functions.Function0) () -> InfernoMover.returnExistingBatch(tapBatch)));
               if (tapCandidate2 != null) {
                  return InfernoMover.commitTapPlanDefault(InfernoMover.INSTANCE, InfernoMover.MovePriority.SPOT, tapCandidate2, "around, " + spotGoal.getLabel(), null, 8, null);
               } else {
                  InfernoMover.TapCandidate tapCandidate3 = InfernoMover.selectBestCandidateDefault(
                     self, tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.improvesSpotGoal(spotGoal, value, (InfernoMover.TapCandidate) tapCandidate)), null, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.scoreSpotCandidate(spotGoal, (InfernoMover.TapCandidate) tapCandidate)), 2, null
                  );
                  if (tapCandidate3 == null) {
                     return self.recordTapFailure(InfernoMover.MovePriority.SPOT, tapBatch);
                  } else {
                     tapCandidate2 = tapCandidate3;
                     return InfernoMover.commitTapPlanDefault(self, InfernoMover.MovePriority.SPOT, tapCandidate2, spotGoal.getLabel(), null, 8, null);
                  }
               }
            }
         }
      }
   }

    static boolean checkDemonSpotSafety(InfernoMover self, Vec3 vec, AABB bounds, Vec3 vec2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      AABB bounds2 = player.getBoundingBox().move(vec.subtract(player.position()));
      double timestamp = (double)InfernoBossController.INSTANCE.getTimestamp();
      if (!InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds2, bounds2, timestamp, timestamp + (double)60, null, 16, null)
         && self.hasExtendedSightToBox(vec.add(0.0, 1.62, 0.0), bounds)) {
         Iterable altEntries = InfernoBossController.INSTANCE.getAltEntries();
         boolean flag;
         if (altEntries instanceof Collection && ((Collection)altEntries).isEmpty()) {
            flag = false;
         } else {
            for (Object item : altEntries) {
               InfernoBossController.QuaziiKind quaziiKind = (InfernoBossController.QuaziiKind)item;
               Vec3 vec3 = (Vec3)InfernoBossController.INSTANCE.getSecondaryEntries().get(quaziiKind);
               if (vec3 != null) {
                  Vec3 vec4 = vec3;
                  flag = WorldUtils.horizontalDistance(vec, vec4) < ((Number)InfernoMover.DEMON_RING_RANGE.getStart()).doubleValue();
               } else {
                  flag = false;
               }

               if (flag) {
                  return !(true) && (!InfernoSlayerFeature.INSTANCE.getDodgeBeam()
                        || WorldUtils.horizontalDistance(vec, vec2) >= 2.2 && !self.isDiagonalBlockAlignment(vec, vec2));
               }
            }

            flag = false;
         }

         return !(flag) && (!InfernoSlayerFeature.INSTANCE.getDodgeBeam() || WorldUtils.horizontalDistance(vec, vec2) >= 2.2 && !self.isDiagonalBlockAlignment(vec, vec2));
      } else {
         return false;
      }
   }

    static boolean planSneakUnderAirborne(InfernoMover self, LivingEntity livingEntity, double doubleVal) {
      Function1 callback = vec -> InfernoMover.horizontalDistanceToEntity(livingEntity, (Vec3) vec);
      Function1 callback2 = vec -> InfernoMover.isWithinReachAndSight(livingEntity, doubleVal, (Vec3) vec);
      double value = ((Number)callback.invoke(MinecraftAccessor.getPlayer().position())).doubleValue();
      if ((Boolean)callback2.invoke(MinecraftAccessor.getPlayer().position())) {
         return false;
      } else {
         InfernoMover.TapBatch tapBatch = self.evaluateTapBatch(InfernoMover.MovePriority.REACH, InfernoMover.buildTimedInputsDefault(self, InfernoMover.SNEAK_APPROACH_INPUTS, InfernoMover.REACH_TAP_TICKS, false, 4, null));
         InfernoMover.TapCandidate tapCandidate2 = InfernoMover.selectBestCandidateDefault(self, tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.matchesReachPredicate(callback2, (InfernoMover.TapCandidate) tapCandidate)), null, null, 6, null);
         if (tapCandidate2 == null) {
            tapCandidate2 = InfernoMover.selectBestCandidateDefault(self, tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.improvesSneakReach(callback, value, (InfernoMover.TapCandidate) tapCandidate)), null, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.scoreSneakCandidate(callback, (InfernoMover.TapCandidate) tapCandidate)), 2, null);
         }

         InfernoMover.TapCandidate tapCandidate3 = tapCandidate2;
         if (tapCandidate3 == null) {
            InfernoMover.modeCooldowns.put(InfernoMover.MovePriority.REACH, InfernoBossController.INSTANCE.getTimestamp() + 4L);
            return false;
         } else {
            InfernoMover.MovePriority REACH = InfernoMover.MovePriority.REACH;
            double value2 = NebulaRuntime.computeDistance(self.distanceToEntityBox(livingEntity, tapCandidate3.getEndPosition().add(0.0, 1.62, 0.0)), 1);
            int id = livingEntity.getId();
            String str = self.formatTargetTelemetry(livingEntity);
            int idx = id;
            double value3 = value2;
            return self.commitTapPlan(
               REACH,
               tapCandidate3,
               "under, " + value3 + " from #" + idx + ", " + str,
               new InfernoMover.TapGuard(callback2, ((kotlin.jvm.functions.Function1) vec -> InfernoMover.alwaysTrueSpacing((Vec3) vec)), ((kotlin.jvm.functions.Function0) InfernoMover::alwaysFalseHold))
            );
         }
      }
   }

    static String checkTapInterruption(InfernoMover self, InfernoMover.MovePlan movePlan, InfernoMover.TimedInput timedInput) {
      InfernoMover.TapGuard guard = movePlan.getGuard();
      int idx = timedInput.getTicks() - movePlan.getElapsedTicks();
      if (guard != null && movePlan.getElapsedTicks() > 0) {
         InfernoMovementSimulator.TapSimulationResult tapSimulationResult = InfernoMovementSimulator.INSTANCE.simulateInputTap(timedInput.getInput(), 0, movePlan.getPriority().isAllowEdge(), self.allowsBeamTanking(movePlan.getPriority()));
         if (tapSimulationResult.getOutcome().isSafe() && (Boolean)guard.getArrivedPredicate().invoke(tapSimulationResult.getEndPosition())) {
            return idx == 0 ? "" : "there after " + movePlan.getElapsedTicks() + "t of " + timedInput.getTicks() + "t";
         }

         if (idx <= 0 && (movePlan.getElapsedTicks() >= 40 || !(Boolean)guard.getShouldHoldSupplier().invoke())) {
            return idx == 0 ? "" : "held " + movePlan.getElapsedTicks() + "t";
         }
      }

      InfernoMovementSimulator.TapSimulationResult tapSimulationResult2 = InfernoMovementSimulator.INSTANCE
         .simulateInputTap(timedInput.getInput(), Math.max(idx, 1), movePlan.getPriority().isAllowEdge(), self.allowsBeamTanking(movePlan.getPriority()));
      if (!tapSimulationResult2.getOutcome().isSafe()) {
         return tapSimulationResult2.getOutcome().getFailureReason()
            + " at "
            + tapSimulationResult2.getOutcome().getTicks()
            + "t"
            + (idx < 0 ? ", held " + movePlan.getElapsedTicks() + "t" : "");
      } else if (guard != null && !(Boolean)guard.getSafetyPredicate().invoke(tapSimulationResult2.getEndPosition())) {
         return "too close after " + movePlan.getElapsedTicks() + "t of " + timedInput.getTicks() + "t";
      } else {
         if (tapSimulationResult2.getOutcome().isCrossedBeam()) {
            self.markTankingBeam();
         }

         return null;
      }
   }

    static LivingEntity findTooCloseEntity(InfernoMover self) {
      LivingEntity livingEntity;
      if (BlazeSlayerInfernoSkipper.INSTANCE.getEntity() != null) {
         livingEntity = null;
      } else {
         livingEntity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII);
         if (livingEntity != null) {
            LivingEntity livingEntity2 = livingEntity;
            livingEntity = InfernoSlayerFeature.INSTANCE.getDodgeBeam()
                  && livingEntity2.getVehicle() == null
                  && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity2.position()) < 1.6
               ? livingEntity2
               : null;
            if (livingEntity != null) {
               return livingEntity;
            }
         }

         livingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
         if (livingEntity != null) {
            LivingEntity livingEntity3 = livingEntity;
            livingEntity = InfernoBossController.INSTANCE.getEntries().containsValue(livingEntity3) && InfernoMover.tooCloseTicks >= 5 ? livingEntity3 : null;
         } else {
            livingEntity = null;
         }
      }

      return livingEntity;
   }

    static WalkPathExecutor.Controls tickAndComputeInput(InfernoMover self) {
      self.updateTickTelemetry();
      if (self.isAirborneOutsideLiquid()) {
         return (InfernoMover.activePlan != null ? InfernoMover.activePlan.getPriority() : null) != InfernoMover.MovePriority.HOP
               && (InfernoMover.activePlan != null ? InfernoMover.activePlan.getTimedInput() : null) == null
            ? InfernoMover.lastOutputInput
            : self.stepActivePlan();
      } else {
         InfernoMover.MovePlan movePlan = InfernoMover.activePlan;

         for (InfernoMover.MovePriority movePriority : ((Iterable<InfernoMover.MovePriority>)(InfernoMover.MovePriority.getEntries()))) {
            if (movePlan != null && movePriority.compareTo(movePlan.getPriority()) >= 0
               || (movePriority != InfernoMover.MovePriority.PIT || movePlan == null || self.isPitImminent())
                  && self.isModeOffCooldown(movePriority)
                  && self.shouldTriggerPriority(movePriority)
                  && self.executePriorityPlanner(movePriority)) {
               break;
            }
         }

         if (InfernoMover.activePlan == null && self.shouldJumpAttackAirborne()) {
            InfernoMover.lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
            return InfernoMover.INPUT_JUMP;
         } else {
            return self.stepActivePlan();
         }
      }
   }
}
