package zip.nebula.client.feature.combat.weapons;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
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
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class MeleeMovementPlanner {
   public static final MeleeMovementPlanner.Companion COMPANION = new MeleeMovementPlanner.Companion(null);
   public final Function1 positionAllowedPredicate;
   public final Function0 sneakHoldTicksSupplier;
   public long currentTick;
   public MeleeMovementPlanner.ScheduledCandidate activePlan;
   public final ArrayDeque scheduledPlans;
   public MeleeMovementPlanner.SearchSession pendingSearch;
   public MeleeMovementPlanner.Candidate lastSelectedCandidate;
   public int lastStrafeDirection;
   public long lastStrafeFlipTick;
   public long sneakHoldUntilTick;
   public MeleeMovementPlanner.StepDirection requestedStepDirection;
   public double bestApproachDistance;
   public String lastLoggedPlanSummary;
   public boolean brakeLogged;
   public int stalledTicks;
   public boolean forwardBlocked;
   public static final int STABLE_MASK = 8;
   public static final Map DIRECTION_LABELS;
   public static final List YAW_PERTURBATIONS;
   public static final List PULSE_DURATIONS;
   public static final float YAW_SMOOTH_ALPHA = 1.0F - (float)Math.exp((double)-0.125F);

   private MeleeMovementPlanner.SearchSession startSearchSession(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator playerPhysicsSimulator) {
      Iterable iterable = RangesKt.until(0, 2);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         list.add(this.sampleInputAtTick(this.currentTick + (long)idx, planRequest));
      }

      List list2 = (List)list;
      Vec3 position = planRequest.getTarget().getPosition();
      byte sizeDp = 13;
      ArrayList list3 = new ArrayList(sizeDp);

      for (int i = 0; i < sizeDp; i++) {
         list3.add(planRequest.isPredictTargetMotion() ? planRequest.getTarget().predictPosition((double)i) : position);
      }

      List list4 = list3;
      boolean flag = this.shouldBrakeBeforeTarget(planRequest, playerPhysicsSimulator, list2, list4);
      double value = Math.max(0.0, (double)planRequest.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
      if (WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), (Vec3)list4.get(0)) - value > planRequest.getDistanceBand().getMaxDistance() + 1.5) {
         this.sneakHoldUntilTick = 0L;
      }

      boolean matched = !planRequest.isForceSneak() && (planRequest.isPreferSneak() || this.currentTick < this.sneakHoldUntilTick);
      boolean matched2 = WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), (Vec3)list4.get(0)) - value < planRequest.getDistanceBand().getMinDistance();
      MeleeMovementPlanner.SearchSession searchSession = new MeleeMovementPlanner.SearchSession(planRequest, playerPhysicsSimulator, list2, this.currentTick, list4, flag, matched, this.requestedStepDirection);
      this.requestedStepDirection = null;
      searchSession.getPendingCandidates().addAll(this.generateCandidates(planRequest, flag || this.needsFinePulseControl(planRequest, playerPhysicsSimulator, (Vec3)list4.get(0)), flag, matched, matched2));
      this.pendingSearch = searchSession;
      return searchSession;
   }

   private WalkPathExecutor.Controls sampleInputAtTick(long longVal, MeleeMovementPlanner.PlanRequest planRequest) {
      List scheduledPlans2 = this.scheduledPlans;
      ListIterator listIterator = scheduledPlans2.listIterator(scheduledPlans2.size());

      Object obj;
      while (true) {
         if (listIterator.hasPrevious()) {
            Object item = listIterator.previous();
            MeleeMovementPlanner.ScheduledCandidate scheduledCandidate = (MeleeMovementPlanner.ScheduledCandidate)item;
            if (longVal < scheduledCandidate.getStartTick()) {
               continue;
            }

            obj = (MeleeMovementPlanner.ScheduledCandidate)item;
            break;
         }

         obj = null;
         break;
      }

      if (obj == null) {
         obj = this.activePlan;
      }

      if (obj != null) {
         WalkPathExecutor.Controls controls = ((MeleeMovementPlanner.ScheduledCandidate)(obj)).inputAtAbsoluteTick(longVal);
         if (controls != null) {
            return controls;
         }
      }

      return new WalkPathExecutor.Controls(planRequest.isForceSneak());
   }

   private boolean hasInsufficientDisplacement(MeleeMovementPlanner.SearchSession searchSession, MeleeMovementPlanner.SimulationResult simulationResult) {
      MeleeMovementPlanner.Candidate candidate = simulationResult.getCandidate();
      double horizDist = WorldUtils.horizontalDistance(simulationResult.getFinalPose().getPosition(), searchSession.getStartPose().getPosition());
      double value = candidate.isSneak() ? searchSession.getStartPose().getDistancePrimary() : (candidate.isSprint() ? 1.3 : 1.0);
      int idx = candidate.getPulse() > 0 ? candidate.getPulse() : 10;
      return horizDist < 0.18 * searchSession.getStartPose().getDistance() * 2.16 * value * (double)idx;
   }

   private boolean hasLineOfSight(MeleeMovementPlanner.PlanRequest planRequest, Vec3 vec, AABB bounds) {
      LivingEntity entity = planRequest.getTarget().getEntity();
      Vec3 center = bounds.getCenter();
      return AimPointSampler.canReachAimPointDefault(vec, bounds, center, 30.0, entity, planRequest.getLineOfSightFilter(), null, 64, null)
         || AimPointSampler.canReachAimPointDefault(vec, bounds, new Vec3(center.x, bounds.maxY - 0.1, center.z), 30.0, entity, planRequest.getLineOfSightFilter(), null, 64, null);
   }

   private void advanceSearchBudget(MeleeMovementPlanner.SearchSession searchSession, long longVal) {
      long nowNanos = System.nanoTime();
      int simulatedTickCount = searchSession.getSimulatedTickCount();
      boolean flag = false;

      while (!flag && System.nanoTime() - longVal < 1500000L && searchSession.getSimulatedTickCount() - simulatedTickCount < 300) {
         flag = this.stepSearchOnce(searchSession);
      }

      searchSession.setElapsedNanos(searchSession.getElapsedNanos() + (System.nanoTime() - nowNanos));
      if (flag) {
         this.commitSearchResult(searchSession);
      }
   }

   public static final Map getDIRECTION_LABELS() {
      return DIRECTION_LABELS;
   }

   private void updateStallTracker(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator playerPhysicsSimulator) {
      Vec3 waypointOverride = planRequest.getWaypointOverride();
      double value;
      if (waypointOverride != null) {
         Vec3 vec = waypointOverride;
         value = WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), vec);
      } else {
         value = WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), planRequest.getTarget().getPosition());
      }

      double value2 = value;
      if (planRequest.isSpacingOnly()) {
         this.stalledTicks = 0;
         this.bestApproachDistance = Double.MAX_VALUE;
      } else if (value2 < this.bestApproachDistance - 0.2) {
         this.stalledTicks = 0;
         this.bestApproachDistance = value2;
      } else {
         int idx = this.stalledTicks++;
         if (value2 > this.bestApproachDistance) {
            this.bestApproachDistance = value2;
         }
      }
   }

   public static final CharSequence formatRejectionCount(Entry entry) {
      return entry.getKey() + " " + entry.getValue();
   }

   private void logPlanSummary(MeleeMovementPlanner.SearchSession searchSession, MeleeMovementPlanner.Candidate candidate) {
      MeleeMovementPlanner.ScoredCandidate certifiedCandidate = searchSession.getCertifiedCandidate();
      String str = certifiedCandidate != null ? "CERTIFIED" : (!searchSession.getScoredCandidates().isEmpty() ? "UNSAFE" : "NO SAFE ACTION");
      String text = candidate.getLabel() + " " + str;
      if (!Objects.equals(text, this.lastLoggedPlanSummary)) {
         String text2;
         label67: {
            this.lastLoggedPlanSummary = text;
            if (certifiedCandidate != null) {
               MeleeMovementPlanner.SimulationResult simulation = certifiedCandidate.getSimulation();
               if (simulation != null) {
                  MeleeMovementPlanner.SimulationResult simulationResult = simulation;
                  double value = NebulaRuntime.computeDistance(simulationResult.getSurfaceDistances()[9], 1);
                  String text3 = simulationResult.isPassedThroughTarget() ? " THROUGH" : "";
                  double value2 = value;
                  text2 = " -> " + value2 + text3;
                  if (" -> " + value2 + text3 != null) {
                     break label67;
                  }
               }
            }

            text2 = "";
         }

         String text4;
         String text5;
         label59: {
            text4 = text2;
            Iterable rejectedSimulations = searchSession.getRejectedSimulations();
            String formatted = KotlinStringUtils.joinToString(GroupingKt.eachCount(new MeleeMovementPlanner.RejectionReasonGrouping(rejectedSimulations)).entrySet(), ", ", ((kotlin.jvm.functions.Function1) entry -> MeleeMovementPlanner.formatRejectionCount((java.util.Map.Entry) entry)));
            text5 = formatted.length() == 0 ? "" : " (" + formatted + ")";
            MeleeMovementPlanner.StepDirection stepBias = searchSession.getStepBias();
            if (stepBias != null) {
               MeleeMovementPlanner.StepDirection stepDirection = stepBias;
               text2 = ", step " + stepDirection.name().toLowerCase(Locale.ROOT);
               if (text2 != null) {
                  break label59;
               }
            }

            text2 = "";
         }

         String text6 = text2;
         MeleeMovementPlanner.DistanceBand distanceBand = searchSession.getRequest().getDistanceBand();
         double value3 = NebulaRuntime.computeDistance(distanceBand.getMinDistance(), 1);
         double value4 = NebulaRuntime.computeDistance(distanceBand.getMaxDistance(), 1);
         double value5 = NebulaRuntime.computeDistance(((Vec3)searchSession.getPredictedTargetPositions().get(0)).y - searchSession.getStartPose().getDistanceAlternate(), 1);
         double value6 = NebulaRuntime.computeDistance(searchSession.getStartPose().getSecondaryPosition().horizontalDistance(), 2);
         double value7 = value5;
         double value8 = value4;
         double value9 = value3;
         String text7 = "band " + value9 + "-" + value8 + ", dy " + value7 + ", v " + value6;
         String label = candidate.getLabel();
         double value10 = NebulaRuntime.computeDistance(searchSession.getInitialSurfaceDistance(), 1);
         double value11 = NebulaRuntime.computeDistance(certifiedCandidate != null ? certifiedCandidate.getScore() : Double.NaN, 2);
         int count = searchSession.getScoredCandidates().size();
         int count2 = searchSession.getRejectedSimulations().size();
         int simulatedTickCount = searchSession.getSimulatedTickCount();
         long val = this.currentTick - searchSession.getStartTick() + 1L;
         double value12 = NebulaRuntime.computeDistance((double)searchSession.getElapsedNanos() / 1000000.0, 1);
         long val2 = val;
         int idx = simulatedTickCount;
         int index = count2;
         int index2 = count;
         double value13 = value11;
         double value14 = value10;
         String text8 = label;
         NebulaChatLogger.logText(
            "Melee Combat",
            "Plan "
               + text8
               + " "
               + str
               + " d "
               + value14
               + text4
               + " score "
               + value13
               + ", "
               + index2
               + " ok, "
               + index
               + " rejected"
               + text5
               + ", "
               + text7
               + ", "
               + idx
               + " sims over "
               + val2
               + "t, "
               + value12
               + " ms"
               + text6
         );
      }
   }

   public final boolean isForwardBlocked() {
      return this.forwardBlocked;
   }

   public final int getStalledTicks() {
      return this.stalledTicks;
   }

   private float stepYawTowardTarget(float floatVal, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      float yaw = Rotation.COMPANION.resolveRotationSecondary(vec, this.eyePositionOf(playerPhysicsSimulator)).getYaw();
      return floatVal + RangesKt.coerceIn(Mth.wrapDegrees(yaw - floatVal) * YAW_SMOOTH_ALPHA, -30.0F, 30.0F);
   }

   private double computeGoalError(MeleeMovementPlanner.SearchSession searchSession, Vec3 vec, double doubleVal) {
      MeleeMovementPlanner.PlanRequest request = searchSession.getRequest();
      Vec3 waypointOverride = request.getWaypointOverride();
      if (waypointOverride != null) {
         Vec3 vec2 = waypointOverride;
         waypointOverride = !request.isSpacingOnly() ? vec2 : null;
         if (waypointOverride != null) {
            Vec3 vec3 = waypointOverride;
            return WorldUtils.horizontalDistance(vec, vec3);
         }
      }

      return doubleVal - request.getDistanceBand().getIdealDistance();
   }

   private boolean detectForwardBlockage(MeleeMovementPlanner.SearchSession searchSession) {
      MeleeMovementPlanner.PlanRequest request = searchSession.getRequest();
      if (!request.isSpacingOnly() && request.getWaypointOverride() == null && !(searchSession.getInitialSurfaceDistance() <= request.getDistanceBand().getMaxDistance())) {
         Iterable scoredCandidates = searchSession.getScoredCandidates();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(scoredCandidates, 10));

         for (Object item : scoredCandidates) {
            MeleeMovementPlanner.ScoredCandidate scoredCandidate = (MeleeMovementPlanner.ScoredCandidate)item;
            list.add(scoredCandidate.getSimulation());
         }

         scoredCandidates = (List)list;
         list = new ArrayList();

         for (Object item2 : scoredCandidates) {
            MeleeMovementPlanner.SimulationResult simulationResult = (MeleeMovementPlanner.SimulationResult)item2;
            if (simulationResult.getCandidate().getForward() > 0) {
               list.add(item2);
            }
         }

         List list2 = (List)list;
         if (!list2.isEmpty()) {
            scoredCandidates = list2;
            boolean matched;
            if (scoredCandidates instanceof Collection && ((Collection)scoredCandidates).isEmpty()) {
               matched = true;
            } else {
               Iterator it = scoredCandidates.iterator();

               matched = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  MeleeMovementPlanner.SimulationResult simulationResult2 = (MeleeMovementPlanner.SimulationResult)obj;
                  if (simulationResult2.getWallCollisionTicks() <= 0
                     || !(searchSession.getTargetAxis().projectDelta(searchSession.getStartPose().getPosition(), simulationResult2.getFinalPose().getPosition()) < 0.3)) {
                     matched = false;
                     break;
                  }
               }
            }

            if (matched) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean certifyCandidate(MeleeMovementPlanner.SearchSession searchSession, MeleeMovementPlanner.SimulationResult simulationResult) {
      PlayerPhysicsSimulator positionPrimary = simulationResult.getFinalPose().getPositionPrimary();
      byte sizeDp = 6;

      for (int i = 0; i < sizeDp; i++) {
         new WalkPathExecutor.Controls(simulationResult.getCandidate().isSneak()).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         int simulatedTickCount = searchSession.getSimulatedTickCount();
         searchSession.setSimulatedTickCount(simulatedTickCount + 1);
         if (this.checkSafetyViolation(searchSession, positionPrimary) != null) {
            return false;
         }
      }

      if (searchSession.passedThroughTarget(positionPrimary.getPosition(), (Vec3)CollectionsKt.last(searchSession.getPredictedTargetPositions()))) {
         return false;
      } else {
         Iterator it = YAW_PERTURBATIONS.iterator();

         while (it.hasNext()) {
            float amount = ((Number)it.next()).floatValue();
            MeleeMovementPlanner.SimulationResult simulationResult2 = this.simulateCandidate(searchSession, simulationResult.getCandidate(), amount);
            searchSession.setSimulatedTickCount(searchSession.getSimulatedTickCount() + simulationResult2.getSimulatedTicks());
            if (simulationResult2.getRejectionReason() != null) {
               return false;
            }
         }

         return true;
      }
   }

   private List generateCandidates(MeleeMovementPlanner.PlanRequest planRequest, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      boolean matched = planRequest.isForceSneak() || flag3;
      boolean matched2 = planRequest.getWaypointOverride() != null && !planRequest.isSpacingOnly();
      boolean matched3 = planRequest.isForceSneak() || planRequest.isPreferSneak();
      listBuilder.add(new MeleeMovementPlanner.Candidate(0, 0, false, matched, 0));

      for (Pair pair : ((Iterable<kotlin.Pair>)(SlayerFootworkController.COMPANION.getItems()))) {
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();
         if ((idx >= 0 || planRequest.isAllowBackward()) && (index == 0 || matched2) && (idx <= 0 || !flag4)) {
            boolean matched4 = idx < 0 ? matched3 : matched;
            boolean matched5 = idx > 0 && !matched4;
            list.add(new MeleeMovementPlanner.Candidate(idx, index, matched5, matched4, 0));
            Iterable iterable = PULSE_DURATIONS;

            for (Object item : iterable) {
               int index2 = ((Number)item).intValue();
               list.add(new MeleeMovementPlanner.Candidate(idx, index, matched5, matched4, index2));
            }

            if (matched5) {
               iterable = PULSE_DURATIONS;

               for (Object item2 : iterable) {
                  int index3 = ((Number)item2).intValue();
                  list.add(new MeleeMovementPlanner.Candidate(idx, index, false, false, index3));
               }
            }

            if (flag && idx >= 0) {
               list.add(new MeleeMovementPlanner.Candidate(idx, index, false, matched, 1));
            }
         }
      }

      if (flag3) {
         for (Pair pair2 : ((Iterable<kotlin.Pair>)(SlayerFootworkController.COMPANION.getItems()))) {
            int index4 = ((Number)pair2.component1()).intValue();
            int index5 = ((Number)pair2.component2()).intValue();
            if (index4 >= 0 && (index5 == 0 || matched2) && (index4 <= 0 || !flag4)) {
               list.add(new MeleeMovementPlanner.Candidate(index4, index5, false, false, 0));
               list.add(new MeleeMovementPlanner.Candidate(index4, index5, false, false, 1));
               Iterable iterable2 = PULSE_DURATIONS;

               for (Object item3 : iterable2) {
                  int index6 = ((Number)item3).intValue();
                  list.add(new MeleeMovementPlanner.Candidate(index4, index5, false, false, index6));
               }

               if (index4 > 0) {
                  list.add(new MeleeMovementPlanner.Candidate(index4, index5, true, false, 0));
               }
            }
         }
      }

      if (!matched && flag2 && planRequest.isAllowBrakeSneak()) {
         list.add(new MeleeMovementPlanner.Candidate(0, 0, false, true, 0));

         for (Pair pair3 : ((Iterable<kotlin.Pair>)(SlayerFootworkController.COMPANION.getItems()))) {
            int index7 = ((Number)pair3.component1()).intValue();
            int index8 = ((Number)pair3.component2()).intValue();
            if (index7 >= 0 && (index8 == 0 || matched2) && (index7 <= 0 || !flag4)) {
               list.add(new MeleeMovementPlanner.Candidate(index7, index8, false, true, 0));
               list.add(new MeleeMovementPlanner.Candidate(index7, index8, false, true, 4));
            }
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   public static final MeleeMovementPlanner.Companion getCOMPANION() {
      return COMPANION;
   }

   private String checkSafetyViolation(MeleeMovementPlanner.SearchSession searchSession, PlayerPhysicsSimulator playerPhysicsSimulator) {
      ClientLevel level = MinecraftAccessor.getLevel();
      return !(Math.abs(playerPhysicsSimulator.getDistanceSecondary()) <= Double.MAX_VALUE)
            || !(Math.abs(playerPhysicsSimulator.getDistanceAlternate()) <= Double.MAX_VALUE)
            || !(Math.abs(playerPhysicsSimulator.getDistanceInternal()) <= Double.MAX_VALUE)
         ? "non-finite"
         : (
            !level.isLoaded(BlockPos.containing(playerPhysicsSimulator.getPosition()))
               ? "unloaded"
               : (
                  playerPhysicsSimulator.getDistanceAlternate() < (double)level.getMinY()
                     ? "void"
                     : (
                        searchSession.getReferenceGroundY() - playerPhysicsSimulator.getDistanceAlternate() > searchSession.getMaxAllowedDrop()
                           ? "drop"
                           : (
                              searchSession.isStartedInFluid()
                                    || !playerPhysicsSimulator.isStatePrimary()
                                    || searchSession.getRequest().isAllowShallowWater()
                                       && !playerPhysicsSimulator.isStateSecondary()
                                       && level.getFluidState(BlockPos.containing(playerPhysicsSimulator.getPosition()).below()).isEmpty()
                                 ? (
                                    searchSession.isAvoidHazards() && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, playerPhysicsSimulator.getBoundingBox())
                                       ? "hazard"
                                       : ((!((Boolean)(this.positionAllowedPredicate.invoke(playerPhysicsSimulator.getPosition()))).booleanValue()) ? "blacklisted" : null)
                                 )
                                 : "fluid"
                           )
                     )
               )
         );
   }

   private boolean shouldBrakeBeforeTarget(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator playerPhysicsSimulator, List list, List list2) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      Iterable iterable = list;

      for (Object item : iterable) {
         WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)item;
         controls.applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
      }

      byte sizeDp = 8;

      for (int i = 0; i < sizeDp; i++) {
         new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
      }

      double value = Math.max(0.0, (double)planRequest.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
      double value2 = WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), (Vec3)list2.get(0)) - value;
      double value3 = new MeleeMovementPlanner.TargetAxisFrame(playerPhysicsSimulator.getPosition(), (Vec3)list2.get(0)).signedSeparation(positionPrimary.getPosition(), (Vec3)list2.get(10)) - value;
      double value4 = planRequest.getDistanceBand().getMinDistance() > 0.0 ? planRequest.getDistanceBand().getMinDistance() : planRequest.getDistanceBand().getIdealDistance() - 0.3;
      boolean flag = value3 < value4 && value3 < value2 - 0.3;
      if (flag && !this.brakeLogged) {
         double value5 = NebulaRuntime.computeDistance(value2, 1);
         double value6 = NebulaRuntime.computeDistance(value3, 1);
         double value7 = NebulaRuntime.computeDistance(value4, 1);
         String str = planRequest.isAllowBrakeSneak() ? "" : ", no sneak";
         double value8 = value7;
         double value9 = value6;
         double value10 = value5;
         NebulaChatLogger.logText("Melee Combat", "Brake: a coast from " + value10 + " stops " + value9 + " from the target, under " + value8 + str);
      }

      this.brakeLogged = flag;
      return flag;
   }

   private boolean needsFinePulseControl(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      double value = (double)ActionBarStatsParser.INSTANCE.getCount() / 65.0 * 0.25;
      return value > 0.5 * planRequest.getDistanceBand().getBandWidth()
         && playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() > 0.05
         && WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), vec) <= planRequest.getDistanceBand().getMaxDistance() + value + 1.0;
   }

   private void commitSearchResult(MeleeMovementPlanner.SearchSession searchSession) {
      MeleeMovementPlanner.ScoredCandidate scoredCandidate;
      MeleeMovementPlanner.Candidate candidate;
      label88: {
         scoredCandidate = searchSession.getCertifiedCandidate();
         if (scoredCandidate != null) {
            MeleeMovementPlanner.SimulationResult simulation = scoredCandidate.getSimulation();
            if (simulation != null) {
               candidate = simulation.getCandidate();
               if (candidate != null) {
                  break label88;
               }
            }
         }

         candidate = new MeleeMovementPlanner.Candidate(0, 0, false, searchSession.getRequest().isForceSneak() || this.currentTick < this.sneakHoldUntilTick, 0);
      }

      MeleeMovementPlanner.Candidate candidate2;
      MeleeMovementPlanner.Candidate candidate3;
      label72: {
         candidate2 = candidate;
         if (scoredCandidate != null) {
            MeleeMovementPlanner.SimulationResult simulation2 = scoredCandidate.getSimulation();
            if (simulation2 != null) {
               candidate3 = simulation2.getCandidate();
               break label72;
            }
         }

         candidate3 = null;
      }

      this.lastSelectedCandidate = candidate3;
      this.pendingSearch = null;
      this.forwardBlocked = this.detectForwardBlockage(searchSession);
      if (candidate2.getStrafe() != 0) {
         if (this.lastStrafeDirection != 0 && candidate2.getStrafe() != this.lastStrafeDirection) {
            this.lastStrafeFlipTick = this.currentTick;
         }

         this.lastStrafeDirection = candidate2.getStrafe();
      }

      if (candidate2.getForward() < 0 && !candidate2.isSneak()) {
         this.sneakHoldUntilTick = 0L;
      }

      if (candidate2.isSneak()
         && searchSession.isNeedsBrake()
         && !searchSession.getRequest().isForceSneak()
         && !searchSession.getRequest().isPreferSneak()
         && this.currentTick >= this.sneakHoldUntilTick) {
         this.sneakHoldUntilTick = this.currentTick + KotlinReflectBridge.unboxLong(this.sneakHoldTicksSupplier.invoke());
      }

      this.scheduledPlans.addLast(new MeleeMovementPlanner.ScheduledCandidate(candidate2, searchSession.getCommitTick()));
      this.logPlanSummary(searchSession, candidate2);
   }

   private double evaluateTickCost(MeleeMovementPlanner.PlanRequest planRequest, double doubleVal, double doubleVal2, boolean flag) {
      MeleeMovementPlanner.DistanceBand distanceBand = planRequest.getDistanceBand();
      double value = 0.0;
      if (flag) {
         value += 0.5 * doubleVal2 * doubleVal2;
      } else {
         value += doubleVal < distanceBand.getMinDistance()
            ? 4.0 * (distanceBand.getMinDistance() - doubleVal) * (distanceBand.getMinDistance() - doubleVal)
            : (doubleVal > distanceBand.getMaxDistance() ? 1.0 * (doubleVal - distanceBand.getMaxDistance()) * (doubleVal - distanceBand.getMaxDistance()) : 0.0);
         value += planRequest.getGoalErrorWeight() * doubleVal2 * doubleVal2;
      }

      if (doubleVal < distanceBand.getHardMinDistance()) {
         value += 8.0 * (distanceBand.getHardMinDistance() - doubleVal) * (distanceBand.getHardMinDistance() - doubleVal);
      }

      return value;
   }

   private boolean stepSearchOnce(MeleeMovementPlanner.SearchSession searchSession) {
      MeleeMovementPlanner.Candidate candidate = (MeleeMovementPlanner.Candidate)searchSession.getPendingCandidates().removeFirstOrNull();
      if (candidate != null) {
         MeleeMovementPlanner.SimulationResult simulationResult = this.simulateCandidate(searchSession, candidate, 0.0F);
         searchSession.setSimulatedTickCount(searchSession.getSimulatedTickCount() + simulationResult.getSimulatedTicks());
         if (simulationResult.getRejectionReason() == null) {
            searchSession.getScoredCandidates().add(new MeleeMovementPlanner.ScoredCandidate(simulationResult, this.scoreSimulation(searchSession, simulationResult)));
         } else {
            searchSession.getRejectedSimulations().add(simulationResult);
         }

         return false;
      } else if (searchSession.getScoredCandidates().isEmpty() && !searchSession.isFallbackQueued()) {
         searchSession.setFallbackQueued(true);
         boolean isForceSneak = searchSession.getRequest().isForceSneak();
         if (!isForceSneak) {
            searchSession.getPendingCandidates().add(new MeleeMovementPlanner.Candidate(0, 0, false, true, 0));
         }

         searchSession.getPendingCandidates().add(new MeleeMovementPlanner.Candidate(-1, 0, false, true, 0));
         searchSession.getPendingCandidates().add(new MeleeMovementPlanner.Candidate(-1, 0, false, isForceSneak, 4));
         return false;
      } else {
         MeleeMovementPlanner.ScoredCandidate orNull = (MeleeMovementPlanner.ScoredCandidate)CollectionsKt.getOrNull(searchSession.getSortedCandidates(), searchSession.getCertificationIndex());
         if (orNull != null) {
            MeleeMovementPlanner.ScoredCandidate scoredCandidate = orNull;
            orNull = searchSession.getCertificationIndex() < 3 ? scoredCandidate : null;
            if (orNull != null) {
               MeleeMovementPlanner.ScoredCandidate scoredCandidate2 = orNull;
               int certificationIndex = searchSession.getCertificationIndex();
               searchSession.setCertificationIndex(certificationIndex + 1);
               if (this.certifyCandidate(searchSession, scoredCandidate2.getSimulation())) {
                  searchSession.setCertifiedCandidate(scoredCandidate2);
               }

               return searchSession.getCertifiedCandidate() != null;
            }
         }

         return true;
      }
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private boolean matchesStepBias(MeleeMovementPlanner.Candidate candidate, MeleeMovementPlanner.StepDirection stepDirection) {
      Object var10000_1 = null;
      if (candidate.getPulse() > 0 && !candidate.isSprint()) {
         if (((Boolean)(var10000_1)).booleanValue()) {
            return true;
         }
      }

      return false;
   }

   public MeleeMovementPlanner(Function1 positionAllowedPredicate2, Function0 sneakHoldTicksSupplier2) {
      this.positionAllowedPredicate = positionAllowedPredicate2;
      this.sneakHoldTicksSupplier = sneakHoldTicksSupplier2;
      this.scheduledPlans = new ArrayDeque();
      this.lastStrafeFlipTick = -4611686018427387904L;
      this.bestApproachDistance = Double.MAX_VALUE;
   }

   static {
      Iterable items = SlayerFootworkController.COMPANION.getItems();
      String[] strs = new String[]{"W", "WA", "A", "SA", "S", "SD", "D", "WD"};
      DIRECTION_LABELS = MapsKt.toMap(CollectionsKt.zip(items, CollectionsKt.listOf(strs)));
      Float[] floatVals = new Float[]{7.0F, -7.0F};
      YAW_PERTURBATIONS = CollectionsKt.listOf(floatVals);
      Integer[] intVals = new Integer[]{2, 4};
      PULSE_DURATIONS = CollectionsKt.listOf(intVals);
   }

   public final void reset() {
      this.currentTick = 0L;
      this.activePlan = null;
      this.scheduledPlans.clear();
      this.pendingSearch = null;
      this.lastSelectedCandidate = null;
      this.lastStrafeDirection = 0;
      this.lastStrafeFlipTick = -4611686018427387904L;
      this.sneakHoldUntilTick = 0L;
      this.requestedStepDirection = null;
      this.bestApproachDistance = Double.MAX_VALUE;
      this.stalledTicks = 0;
      this.forwardBlocked = false;
      this.lastLoggedPlanSummary = null;
      this.brakeLogged = false;
   }

   private double scoreSimulation(MeleeMovementPlanner.SearchSession searchSession, MeleeMovementPlanner.SimulationResult simulationResult) {
      MeleeMovementPlanner.PlanRequest request = searchSession.getRequest();
      MeleeMovementPlanner.Candidate candidate = simulationResult.getCandidate();
      boolean flag = request.getWaypointOverride() != null && !request.isSpacingOnly();
      double value = 1.0;
      double value2 = 0.0;
      double value3 = 0.0;

      for (int i = 0; i < 10; i++) {
         value3 += value * this.evaluateTickCost(request, simulationResult.getSurfaceDistances()[i], simulationResult.getGoalErrors()[i], flag);
         value2 += value;
         value *= 0.95;
      }

      value3 += 6.0 * this.evaluateTickCost(request, simulationResult.getSurfaceDistances()[9], simulationResult.getGoalErrors()[9], flag);
      value2 += 6.0;
      double value4 = value3 / value2;
      MeleeMovementPlanner.DistanceBand distanceBand = request.getDistanceBand();
      MeleeMovementPlanner.StepDirection stepBias = searchSession.getStepBias();
      boolean matched;
      if (stepBias != null) {
         MeleeMovementPlanner.StepDirection stepDirection = stepBias;
         matched = this.matchesStepBias(candidate, stepDirection);
      } else {
         matched = false;
      }

      boolean matched2 = matched;
      if (!candidate.isMoving() && !flag && (searchSession.getInitialSurfaceDistance() < distanceBand.getMinDistance() || searchSession.getInitialSurfaceDistance() > distanceBand.getMaxDistance())) {
         value4 += 0.3;
      }

      value4 += 0.6 * (double)simulationResult.getWallCollisionTicks() / (double)10;
      if (simulationResult.isPassedThroughTarget()) {
         value4 += 6.0;
      }

      if (!matched2) {
         value4 += request.getInputPenaltyWeight() * (double)simulationResult.getActiveInputTicks() / (double)10;
      }

      if (!flag) {
         value4 += 2.0 * (double)simulationResult.getOutOfReachTicks() / (double)10;
      }

      if (candidate.isMoving() && this.hasInsufficientDisplacement(searchSession, simulationResult)) {
         value4 += 0.6;
      }

      value4 += 0.4 * (double)simulationResult.getOccludedChecks();
      if (!Objects.equals(candidate, this.lastSelectedCandidate)) {
         value4 += 0.4;
      }

      if (candidate.getStrafe() != 0 && this.lastStrafeDirection != 0 && candidate.getStrafe() != this.lastStrafeDirection && searchSession.getStartTick() - this.lastStrafeFlipTick < 20L) {
         value4++;
      }

      if (searchSession.isNeedsBrake() && candidate.isSneak() && !request.isForceSneak()) {
         value4 -= 0.5;
      }

      if (searchSession.isHoldSneak() && !candidate.isSneak() && candidate.isMoving()) {
         value4 += 0.3;
      }

      if (matched2) {
         value4 -= 0.6;
      }

      return value4;
   }

   private boolean wouldOvershootTarget(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator playerPhysicsSimulator, MeleeMovementPlanner.Candidate candidate) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      int idx = candidate.getPulse() + 8;

      for (int i = 0; i < idx; i++) {
         candidate.inputAtTick(i).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
      }

      double value = Math.max(0.0, (double)planRequest.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
      return new MeleeMovementPlanner.TargetAxisFrame(playerPhysicsSimulator.getPosition(), planRequest.getTarget().getPosition())
               .signedSeparation(positionPrimary.getPosition(), planRequest.getTarget().getPosition())
            - value
         < planRequest.getDistanceBand().getIdealDistance() - 0.3;
   }

   public final WalkPathExecutor.Controls tick(MeleeMovementPlanner.PlanRequest planRequest) {
      long nowNanos = System.nanoTime();
      int idx = ((int)(this.currentTick++));
      PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
      this.updateStallTracker(planRequest, position);
      if (this.activePlan == null && this.scheduledPlans.isEmpty() && this.pendingSearch == null) {
         this.seedInitialApproach(planRequest, position);
      }

      MeleeMovementPlanner.SearchSession searchSession;
      label36: {
         this.promoteDuePlans();
         if (this.pendingSearch != null) {
            MeleeMovementPlanner.SearchSession pendingSearch2 = this.pendingSearch;
            searchSession = this.currentTick <= pendingSearch2.getCommitTick() + (long)2 ? pendingSearch2 : null;
            if (searchSession != null) {
               break label36;
            }
         }

         searchSession = this.startSearchSession(planRequest, position);
      }

      MeleeMovementPlanner.SearchSession searchSession2 = searchSession;
      this.advanceSearchBudget(searchSession2, nowNanos);
      return this.sampleInputAtTick(this.currentTick, planRequest);
   }

   private void promoteDuePlans() {
      while (true) {
         MeleeMovementPlanner.ScheduledCandidate scheduledCandidate = (MeleeMovementPlanner.ScheduledCandidate)this.scheduledPlans.firstOrNull();
         boolean flag;
         if (scheduledCandidate != null) {
            MeleeMovementPlanner.ScheduledCandidate scheduledCandidate2 = scheduledCandidate;
            flag = this.currentTick >= scheduledCandidate2.getStartTick();
         } else {
            flag = false;
         }

         if (!flag) {
            return;
         }

         this.activePlan = (MeleeMovementPlanner.ScheduledCandidate)this.scheduledPlans.removeFirst();
      }
   }

   private Vec3 eyePositionOf(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return playerPhysicsSimulator.getPosition().add(0.0, (double)playerPhysicsSimulator.getFactor(), 0.0);
   }

   private void seedInitialApproach(MeleeMovementPlanner.PlanRequest planRequest, PlayerPhysicsSimulator playerPhysicsSimulator) {
      if (!planRequest.isSpacingOnly() && playerPhysicsSimulator.isEnabled()) {
         Vec3 waypointOverride = planRequest.getWaypointOverride();
         if (waypointOverride == null) {
            waypointOverride = planRequest.getTarget().getPosition();
         }

         Vec3 vec = waypointOverride;
         Pair pair = SlayerFootworkController.COMPANION
            .resolvePair(
               playerPhysicsSimulator.getFactorAlt(), vec.x - playerPhysicsSimulator.getDistanceSecondary(), vec.z - playerPhysicsSimulator.getDistanceInternal(), new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
            );
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();
         if (idx >= 0 || planRequest.isAllowBackward()) {
            MeleeMovementPlanner.Candidate candidate = new MeleeMovementPlanner.Candidate(idx, index, idx > 0 && !planRequest.isForceSneak(), planRequest.isForceSneak(), 4);
            if (!this.wouldOvershootTarget(planRequest, playerPhysicsSimulator, candidate)) {
               this.activePlan = new MeleeMovementPlanner.ScheduledCandidate(candidate, this.currentTick);
            }
         }
      }
   }

   private MeleeMovementPlanner.SimulationResult simulateCandidate(MeleeMovementPlanner.SearchSession searchSession, MeleeMovementPlanner.Candidate candidate, float floatVal) {
      MeleeMovementPlanner.PlanRequest request = searchSession.getRequest();
      LivingEntity entity = request.getTarget().getEntity();
      PlayerPhysicsSimulator positionPrimary = searchSession.getStartPose().getPositionPrimary();
      MeleeMovementPlanner.SimulationResult simulationResult = new MeleeMovementPlanner.SimulationResult(candidate);
      double value = (request.getAttackReach() - 0.1) * (request.getAttackReach() - 0.1);
      float amount = positionPrimary.getFactorAlt() + floatVal;
      int idx = 0;

      for (WalkPathExecutor.Controls controls : ((Iterable<WalkPathExecutor.Controls>)(searchSession.getCommittedInputs()))) {
         positionPrimary.setFactor(amount);
         controls.applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         int simulatedTicks = simulationResult.getSimulatedTicks();
         simulationResult.setSimulatedTicks(simulatedTicks + 1);
         simulationResult.setRejectionReason(this.checkSafetyViolation(searchSession, positionPrimary));
         if (simulationResult.getRejectionReason() != null) {
            return simulationResult;
         }

         amount = this.stepYawTowardTarget(amount, positionPrimary, ((Vec3)searchSession.getPredictedTargetPositions().get(++idx)).add(0.0, (double)entity.getBbHeight() / 2.0, 0.0));
      }

      for (int i = 0; i < 10; i++) {
         positionPrimary.setFactor(amount);
         WalkPathExecutor.Controls controls2 = candidate.inputAtTick(i);
         controls2.applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         int simulatedTicks2 = simulationResult.getSimulatedTicks();
         simulationResult.setSimulatedTicks(simulatedTicks2 + 1);
         simulationResult.setRejectionReason(this.checkSafetyViolation(searchSession, positionPrimary));
         if (simulationResult.getRejectionReason() != null) {
            return simulationResult;
         }

         Vec3 vec = (Vec3)searchSession.getPredictedTargetPositions().get(++idx);
         AABB hitboxAt = request.getTarget().getHitboxAt(vec);
         Vec3 vec2 = this.eyePositionOf(positionPrimary);
         if (positionPrimary.isPrimaryEnabled()) {
            int wallCollisionTicks = simulationResult.getWallCollisionTicks();
            simulationResult.setWallCollisionTicks(wallCollisionTicks + 1);
         }

         if (searchSession.passedThroughTarget(positionPrimary.getPosition(), vec)) {
            simulationResult.setPassedThroughTarget(true);
         }

         if (controls2.getForward() != 0 || controls2.getStrafe() != 0) {
            int activeInputTicks = simulationResult.getActiveInputTicks();
            simulationResult.setActiveInputTicks(activeInputTicks + 1);
         }

         simulationResult.getSurfaceDistances()[i] = WorldUtils.horizontalDistance(positionPrimary.getPosition(), vec) - searchSession.getTargetRadiusOffset();
         simulationResult.getGoalErrors()[i] = this.computeGoalError(searchSession, positionPrimary.getPosition(), simulationResult.getSurfaceDistances()[i]);
         if (hitboxAt.distanceToSqr(vec2) > value) {
            int outOfReachTicks = simulationResult.getOutOfReachTicks();
            simulationResult.setOutOfReachTicks(outOfReachTicks + 1);
         }

         if ((i == 4 || i == 9) && !this.hasLineOfSight(request, vec2, hitboxAt)) {
            int occludedChecks = simulationResult.getOccludedChecks();
            simulationResult.setOccludedChecks(occludedChecks + 1);
         }

         amount = this.stepYawTowardTarget(amount, positionPrimary, vec.add(0.0, (double)entity.getBbHeight() / 2.0, 0.0));
      }

      int index = 0;

      while (!positionPrimary.isEnabled() && !positionPrimary.isStatePrimary() && index < 30) {
         new WalkPathExecutor.Controls(candidate.isSneak()).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         int simulatedTicks3 = simulationResult.getSimulatedTicks();
         simulationResult.setSimulatedTicks(simulatedTicks3 + 1);
         index++;
         simulationResult.setRejectionReason(this.checkSafetyViolation(searchSession, positionPrimary));
         if (simulationResult.getRejectionReason() != null) {
            return simulationResult;
         }
      }

      if (!positionPrimary.isEnabled() && !positionPrimary.isStatePrimary()) {
         simulationResult.setRejectionReason("no landing");
         return simulationResult;
      } else {
         simulationResult.setFinalPose(positionPrimary);
         return simulationResult;
      }
   }

   public static final class TargetAxisFrame {
      public final double initialDistance;
      public final double unitX;
      public final double unitZ;

      public TargetAxisFrame(Vec3 vec, Vec3 vec2) {
         this.initialDistance = WorldUtils.horizontalDistance(vec, vec2);
         this.unitX = this.initialDistance > 0.5 ? (vec2.x - vec.x) / this.initialDistance : 0.0;
         this.unitZ = this.initialDistance > 0.5 ? (vec2.z - vec.z) / this.initialDistance : 0.0;
      }

      public final double signedSeparation(Vec3 vec, Vec3 vec2) {
         return this.initialDistance > 0.5 ? (vec2.x - vec.x) * this.unitX + (vec2.z - vec.z) * this.unitZ : WorldUtils.horizontalDistance(vec, vec2);
      }

      public final boolean isPastTarget(Vec3 vec, Vec3 vec2) {
         return this.signedSeparation(vec, vec2) <= 0.0;
      }

      public final double projectDelta(Vec3 vec, Vec3 vec2) {
         return (vec2.x - vec.x) * this.unitX + (vec2.z - vec.z) * this.unitZ;
      }
   }

   public static final class SimulationResult {
      public final MeleeMovementPlanner.Candidate candidate;
      public final double[] surfaceDistances;
      public final double[] goalErrors;
      public int outOfReachTicks;
      public int wallCollisionTicks;
      public int activeInputTicks;
      public int occludedChecks;
      public boolean passedThroughTarget;
      public int simulatedTicks;
      public String rejectionReason;
      public PlayerPhysicsSimulator finalPose;

      public SimulationResult(MeleeMovementPlanner.Candidate candidate2) {
         this.candidate = candidate2;
         this.surfaceDistances = new double[10];
         this.goalErrors = new double[10];
      }

      public final MeleeMovementPlanner.Candidate getCandidate() {
         return this.candidate;
      }

      public final double[] getSurfaceDistances() {
         return this.surfaceDistances;
      }

      public final double[] getGoalErrors() {
         return this.goalErrors;
      }

      public final int getOutOfReachTicks() {
         return this.outOfReachTicks;
      }

      public final void setOutOfReachTicks(int outOfReachTicks2) {
         this.outOfReachTicks = outOfReachTicks2;
      }

      public final int getWallCollisionTicks() {
         return this.wallCollisionTicks;
      }

      public final void setWallCollisionTicks(int wallCollisionTicks2) {
         this.wallCollisionTicks = wallCollisionTicks2;
      }

      public final int getActiveInputTicks() {
         return this.activeInputTicks;
      }

      public final void setActiveInputTicks(int activeInputTicks2) {
         this.activeInputTicks = activeInputTicks2;
      }

      public final int getOccludedChecks() {
         return this.occludedChecks;
      }

      public final void setOccludedChecks(int occludedChecks2) {
         this.occludedChecks = occludedChecks2;
      }

      public final boolean isPassedThroughTarget() {
         return this.passedThroughTarget;
      }

      public final void setPassedThroughTarget(boolean passedThroughTarget2) {
         this.passedThroughTarget = passedThroughTarget2;
      }

      public final int getSimulatedTicks() {
         return this.simulatedTicks;
      }

      public final void setSimulatedTicks(int simulatedTicks2) {
         this.simulatedTicks = simulatedTicks2;
      }

      public final String getRejectionReason() {
         return this.rejectionReason;
      }

      public final void setRejectionReason(String rejectionReason2) {
         this.rejectionReason = rejectionReason2;
      }

      public final PlayerPhysicsSimulator getFinalPose() {
         return this.finalPose != null ? this.finalPose : null;
      }

      public final void setFinalPose(PlayerPhysicsSimulator finalPose2) {
         this.finalPose = finalPose2;
      }
   }

   public static final class PlanRequest {
      public final MobMotionTracker target;
      public final double attackReach;
      public final MeleeMovementPlanner.DistanceBand distanceBand;
      public final Vec3 waypointOverride;
      public final boolean spacingOnly;
      public final boolean predictTargetMotion;
      public final boolean allowBackward;
      public final boolean allowBrakeSneak;
      public final boolean forceSneak;
      public final boolean preferSneak;
      public final boolean allowShallowWater;
      public final double inputPenaltyWeight;
      public final double goalErrorWeight;
      public final Function1 lineOfSightFilter;
      @JvmField
      public static final int STABLE_MASK = 8;

      public PlanRequest(
         MobMotionTracker target2,
         double attackReach2,
         MeleeMovementPlanner.DistanceBand distanceBand2,
         Vec3 waypointOverride2,
         boolean spacingOnly2,
         boolean predictTargetMotion2,
         boolean allowBackward2,
         boolean allowBrakeSneak2,
         boolean forceSneak2,
         boolean preferSneak2,
         boolean allowShallowWater2,
         double inputPenaltyWeight2,
         double goalErrorWeight2,
         Function1 lineOfSightFilter2
      ) {
         this.target = target2;
         this.attackReach = attackReach2;
         this.distanceBand = distanceBand2;
         this.waypointOverride = waypointOverride2;
         this.spacingOnly = spacingOnly2;
         this.predictTargetMotion = predictTargetMotion2;
         this.allowBackward = allowBackward2;
         this.allowBrakeSneak = allowBrakeSneak2;
         this.forceSneak = forceSneak2;
         this.preferSneak = preferSneak2;
         this.allowShallowWater = allowShallowWater2;
         this.inputPenaltyWeight = inputPenaltyWeight2;
         this.goalErrorWeight = goalErrorWeight2;
         this.lineOfSightFilter = lineOfSightFilter2;
      }

      public final MobMotionTracker getTarget() {
         return this.target;
      }

      public final double getAttackReach() {
         return this.attackReach;
      }

      public final MeleeMovementPlanner.DistanceBand getDistanceBand() {
         return this.distanceBand;
      }

      public final Vec3 getWaypointOverride() {
         return this.waypointOverride;
      }

      public final boolean isSpacingOnly() {
         return this.spacingOnly;
      }

      public final boolean isPredictTargetMotion() {
         return this.predictTargetMotion;
      }

      public final boolean isAllowBackward() {
         return this.allowBackward;
      }

      public final boolean isAllowBrakeSneak() {
         return this.allowBrakeSneak;
      }

      public final boolean isForceSneak() {
         return this.forceSneak;
      }

      public final boolean isPreferSneak() {
         return this.preferSneak;
      }

      public final boolean isAllowShallowWater() {
         return this.allowShallowWater;
      }

      public final double getInputPenaltyWeight() {
         return this.inputPenaltyWeight;
      }

      public final double getGoalErrorWeight() {
         return this.goalErrorWeight;
      }

      public final Function1 getLineOfSightFilter() {
         return this.lineOfSightFilter;
      }
   }

   

   public static final class DistanceBand {
      public final double minDistance;
      public final double maxDistance;
      public final double idealDistance;
      public final double hardMinDistance;
      public final double bandWidth;

      public DistanceBand(double minDistance2, double maxDistance2, double idealDistance2, double hardMinDistance2) {
         this.minDistance = minDistance2;
         this.maxDistance = maxDistance2;
         this.idealDistance = idealDistance2;
         this.hardMinDistance = hardMinDistance2;
         this.bandWidth = this.maxDistance - this.minDistance;
      }

      public final double getMinDistance() {
         return this.minDistance;
      }

      public final double getMaxDistance() {
         return this.maxDistance;
      }

      public final double getIdealDistance() {
         return this.idealDistance;
      }

      public final double getHardMinDistance() {
         return this.hardMinDistance;
      }

      public final double getBandWidth() {
         return this.bandWidth;
      }
   }

   public static final class SearchSession {
      public final MeleeMovementPlanner.PlanRequest request;
      public final PlayerPhysicsSimulator startPose;
      public final List committedInputs;
      public final long startTick;
      public final List predictedTargetPositions;
      public final boolean needsBrake;
      public final boolean holdSneak;
      public final MeleeMovementPlanner.StepDirection stepBias;
      public final long commitTick;
      public final double referenceGroundY;
      public final double maxAllowedDrop;
      public final boolean avoidHazards;
      public final boolean startedInFluid;
      public final double targetRadiusOffset;
      public final double initialSurfaceDistance;
      public final MeleeMovementPlanner.TargetAxisFrame targetAxis;
      public final ArrayDeque pendingCandidates;
      public final ArrayList scoredCandidates;
      public final ArrayList rejectedSimulations;
      public final Lazy sortedCandidatesLazy;
      public int certificationIndex;
      public MeleeMovementPlanner.ScoredCandidate certifiedCandidate;
      public int simulatedTickCount;
      public long elapsedNanos;
      public boolean fallbackQueued;

      public SearchSession(
         MeleeMovementPlanner.PlanRequest request2, PlayerPhysicsSimulator startPose2, List committedInputs2, long startTick2, List predictedTargetPositions2, boolean needsBrake2, boolean holdSneak2, MeleeMovementPlanner.StepDirection stepBias2
      ) {
         this.request = request2;
         this.startPose = startPose2;
         this.committedInputs = committedInputs2;
         this.startTick = startTick2;
         this.predictedTargetPositions = predictedTargetPositions2;
         this.needsBrake = needsBrake2;
         this.holdSneak = holdSneak2;
         this.stepBias = stepBias2;
         this.commitTick = this.startTick + (long)2;
         double value;
         if (this.startPose.isEnabled()) {
            value = this.startPose.getDistanceAlternate();
         } else {
            Vec3 positionAlt = this.startPose.getPositionAlt();
            value = positionAlt != null ? positionAlt.y : this.startPose.getDistanceAlternate();
         }

         this.referenceGroundY = value;
         this.maxAllowedDrop = ((Vec3)this.predictedTargetPositions.get(0)).y < this.referenceGroundY - 1.0 ? 3.0 : 1.5;
         this.avoidHazards = !JumpTrajectorySimulator.INSTANCE.isWorldLevel(MinecraftAccessor.getLevel(), this.startPose.getBoundingBox());
         this.startedInFluid = this.startPose.isStatePrimary();
         this.targetRadiusOffset = Math.max(0.0, (double)this.request.getTarget().getEntity().getBbWidth() / 2.0 - 0.3);
         this.initialSurfaceDistance = WorldUtils.horizontalDistance(this.startPose.getPosition(), (Vec3)this.predictedTargetPositions.get(0)) - this.targetRadiusOffset;
         this.targetAxis = new MeleeMovementPlanner.TargetAxisFrame(this.startPose.getPosition(), (Vec3)this.predictedTargetPositions.get(0));
         this.pendingCandidates = new ArrayDeque();
         this.scoredCandidates = new ArrayList();
         this.rejectedSimulations = new ArrayList();
         this.sortedCandidatesLazy = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> MeleeMovementPlanner.SearchSession.sortScoredCandidates(this)));
      }

      public final MeleeMovementPlanner.PlanRequest getRequest() {
         return this.request;
      }

      public final PlayerPhysicsSimulator getStartPose() {
         return this.startPose;
      }

      public final List getCommittedInputs() {
         return this.committedInputs;
      }

      public final long getStartTick() {
         return this.startTick;
      }

      public final List getPredictedTargetPositions() {
         return this.predictedTargetPositions;
      }

      public final boolean isNeedsBrake() {
         return this.needsBrake;
      }

      public final boolean isHoldSneak() {
         return this.holdSneak;
      }

      public final MeleeMovementPlanner.StepDirection getStepBias() {
         return this.stepBias;
      }

      public final long getCommitTick() {
         return this.commitTick;
      }

      public final double getReferenceGroundY() {
         return this.referenceGroundY;
      }

      public final double getMaxAllowedDrop() {
         return this.maxAllowedDrop;
      }

      public final boolean isAvoidHazards() {
         return this.avoidHazards;
      }

      public final boolean isStartedInFluid() {
         return this.startedInFluid;
      }

      public final double getTargetRadiusOffset() {
         return this.targetRadiusOffset;
      }

      public final double getInitialSurfaceDistance() {
         return this.initialSurfaceDistance;
      }

      public final MeleeMovementPlanner.TargetAxisFrame getTargetAxis() {
         return this.targetAxis;
      }

      public final ArrayDeque getPendingCandidates() {
         return this.pendingCandidates;
      }

      public final ArrayList getScoredCandidates() {
         return this.scoredCandidates;
      }

      public final ArrayList getRejectedSimulations() {
         return this.rejectedSimulations;
      }

      public final List getSortedCandidates() {
         Lazy sortedCandidatesLazy2 = this.sortedCandidatesLazy;
         return (List)sortedCandidatesLazy2.getValue();
      }

      public final int getCertificationIndex() {
         return this.certificationIndex;
      }

      public final void setCertificationIndex(int certificationIndex2) {
         this.certificationIndex = certificationIndex2;
      }

      public final MeleeMovementPlanner.ScoredCandidate getCertifiedCandidate() {
         return this.certifiedCandidate;
      }

      public final void setCertifiedCandidate(MeleeMovementPlanner.ScoredCandidate certifiedCandidate2) {
         this.certifiedCandidate = certifiedCandidate2;
      }

      public final int getSimulatedTickCount() {
         return this.simulatedTickCount;
      }

      public final void setSimulatedTickCount(int simulatedTickCount2) {
         this.simulatedTickCount = simulatedTickCount2;
      }

      public final long getElapsedNanos() {
         return this.elapsedNanos;
      }

      public final void setElapsedNanos(long elapsedNanos2) {
         this.elapsedNanos = elapsedNanos2;
      }

      public final boolean isFallbackQueued() {
         return this.fallbackQueued;
      }

      public final void setFallbackQueued(boolean fallbackQueued2) {
         this.fallbackQueued = fallbackQueued2;
      }

      public final boolean passedThroughTarget(Vec3 vec, Vec3 vec2) {
         return this.targetAxis.isPastTarget(vec, vec2) && this.targetAxis.projectDelta(this.startPose.getPosition(), vec) > 0.3;
      }

      public static final List sortScoredCandidates(MeleeMovementPlanner.SearchSession searchSession) {
         Iterable scoredCandidates2 = searchSession.scoredCandidates;
         return CollectionsKt.sortedWith(scoredCandidates2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MeleeMovementPlanner.ScoredCandidate cmpScoredCandidate = (MeleeMovementPlanner.ScoredCandidate)_cmpA1;
         Comparable cmpScore = cmpScoredCandidate.getScore();
         cmpScoredCandidate = (MeleeMovementPlanner.ScoredCandidate)_cmpB1;
         Comparable cmpComparable = cmpScore;
         return ComparisonsKt.compareValues(cmpComparable, cmpScoredCandidate.getScore());
      }));
      }
   }

   public static final class RejectionReasonGrouping implements Grouping {
      public final Iterable simulations;

      public RejectionReasonGrouping(Iterable simulations2) {
         this.simulations = simulations2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.simulations.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         MeleeMovementPlanner.SimulationResult simulationResult = (MeleeMovementPlanner.SimulationResult)obj;
         return simulationResult.getRejectionReason();
      }
   }

   public static final class Candidate {
      public final int forward;
      public final int strafe;
      public final boolean sprint;
      public final boolean sneak;
      public final int pulse;
      public final boolean moving;
      public final String label;

      public Candidate(int forward2, int strafe2, boolean sprint2, boolean sneak2, int pulse2) {
         super();
         this.forward = forward2;
         this.strafe = strafe2;
         this.sprint = sprint2;
         this.sneak = sneak2;
         this.pulse = pulse2;
         this.moving = this.forward != 0 || this.strafe != 0;
         String str = (String)MeleeMovementPlanner.getCOMPANION().getDirectionLabels().get(TuplesKt.to(this.forward, this.strafe));
         if (str == null) {
            str = ".";
         }

         this.label = str
            + (this.pulse > 0 ? "~" + this.pulse : "")
            + (this.moving && !this.sprint && !this.sneak && this.forward > 0 ? " walk" : "")
            + (this.sneak ? " sneak" : "");
      }

      public final int getForward() {
         return this.forward;
      }

      public final int getStrafe() {
         return this.strafe;
      }

      public final boolean isSprint() {
         return this.sprint;
      }

      public final boolean isSneak() {
         return this.sneak;
      }

      public final int getPulse() {
         return this.pulse;
      }

      public final boolean isMoving() {
         return this.moving;
      }

      public final String getLabel() {
         return this.label;
      }

      public final WalkPathExecutor.Controls inputAtTick(int idx) {
         if (this.moving) {
            int pulse2 = this.pulse;
            if (!(1 <= pulse2) || (pulse2 > idx)) {
               return new WalkPathExecutor.Controls(this.forward, this.strafe, false, this.sneak, this.sprint, false, 36, null);
            }
         }

         return new WalkPathExecutor.Controls(this.sneak);
      }

      @Override
      public String toString() {
         int pulse2 = this.pulse;
         boolean sneak2 = this.sneak;
         boolean sprint2 = this.sprint;
         int strafe2 = this.strafe;
         int forward2 = this.forward;
         return "Candidate(forward=" + forward2 + ", strafe=" + strafe2 + ", sprint=" + sprint2 + ", sneak=" + sneak2 + ", pulse=" + pulse2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.forward);
         idx = idx * 31 + Integer.hashCode(this.strafe);
         idx = idx * 31 + Boolean.hashCode(this.sprint);
         idx = idx * 31 + Boolean.hashCode(this.sneak);
         return idx * 31 + Integer.hashCode(this.pulse);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MeleeMovementPlanner.Candidate)) {
            return false;
         } else {
            MeleeMovementPlanner.Candidate candidate = (MeleeMovementPlanner.Candidate)other;
            if (this.forward != candidate.forward) {
               return false;
            } else if (this.strafe != candidate.strafe) {
               return false;
            } else if (this.sprint != candidate.sprint) {
               return false;
            } else {
               return !(this.sneak != candidate.sneak) && (this.pulse == candidate.pulse);
            }
         }
      }
   }

   public static final class Companion {
      public final Map getDirectionLabels() {
         return MeleeMovementPlanner.getDIRECTION_LABELS();
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static final class ScoredCandidate {
      public final MeleeMovementPlanner.SimulationResult simulation;
      public final double score;

      public ScoredCandidate(MeleeMovementPlanner.SimulationResult simulation2, double score2) {
         this.simulation = simulation2;
         this.score = score2;
      }

      public final MeleeMovementPlanner.SimulationResult getSimulation() {
         return this.simulation;
      }

      public final double getScore() {
         return this.score;
      }
   }

   public static enum StepDirection {
      BACK,
      LEFT,
      RIGHT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ScheduledCandidate {
      public final MeleeMovementPlanner.Candidate candidate;
      public final long startTick;

      public ScheduledCandidate(MeleeMovementPlanner.Candidate candidate2, long startTick2) {
         this.candidate = candidate2;
         this.startTick = startTick2;
      }

      public final long getStartTick() {
         return this.startTick;
      }

      public final WalkPathExecutor.Controls inputAtAbsoluteTick(long longVal) {
         int idx = (int)(longVal - this.startTick);
         return idx >= 10 ? new WalkPathExecutor.Controls(this.candidate.isSneak()) : this.candidate.inputAtTick(idx);
      }
   }

}
