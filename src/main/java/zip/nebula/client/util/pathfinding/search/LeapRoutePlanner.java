package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftPathEvaluator;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftPathScore;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.vein.solver.VeinDistanceGraph;

import zip.nebula.client.util.pathfinding.engine.LeapArcLeg;
import zip.nebula.client.util.pathfinding.engine.LeapSettings;
public final class LeapRoutePlanner {
   public final VeinDistanceGraph distanceField;
   public final MineshaftPathEvaluator simulator;
   public final ShaftPoint startPosition;
   public final ShaftPoint goalPosition;
   public final LeapSettings config;
   public final Function1 landingValidator;
   public final Function1 finalVerifier;
   public LeapRoutePlanner.SearchStage stage;
   public final ArrayDeque pendingJobs;
   public final ArrayList firstHopResults;
   public final ArrayList chainedFirstHops;
   public final ArrayList secondHopResultsByParent;
   public List rankedPlans;
   public int nextPlanIndex;
   public LeapRoutePlanner.RobustnessCheck activeRobustnessCheck;
   public int verifiedAttempts;
   public final double walkSpeed;
   public int simulationCount;
   public int launchPointCount;
   public LeapPlan selectedPlan;
   public LeapPlan fastestPlan;
   public Double baselineWalkSeconds;
   public static final List ROBUST_TICK_OFFSETS;

   public LeapRoutePlanner(
      VeinDistanceGraph distanceField2,
      MineshaftPathEvaluator simulator2,
      ShaftPoint startPosition2,
      ShaftPoint goalPosition2,
      LeapSettings config2,
      Function1 landingValidator2,
      Function1 finalVerifier2,
      Double doubleVal
   ) {
      this.distanceField = distanceField2;
      this.simulator = simulator2;
      this.startPosition = startPosition2;
      this.goalPosition = goalPosition2;
      this.config = config2;
      this.landingValidator = landingValidator2;
      this.finalVerifier = finalVerifier2;
      this.stage = LeapRoutePlanner.SearchStage.CELLS;
      this.pendingJobs = new ArrayDeque();
      this.firstHopResults = new ArrayList();
      this.chainedFirstHops = new ArrayList();
      this.secondHopResultsByParent = new ArrayList();
      this.rankedPlans = CollectionsKt.emptyList();
      this.walkSpeed = RangesKt.coerceAtLeast(this.config.getPace(), 1.0);
      LeapRoutePlanner leapRoutePlanner = this;
      Double value = doubleVal;
      if (doubleVal == null) {
         value = this.distanceField.getMaxReachableDistance();
         if (value != null) {
            double value2 = value.doubleValue();
            value = value2 / this.walkSpeed;
            leapRoutePlanner = this;
         } else {
            value = null;
         }
      }

      leapRoutePlanner.baselineWalkSeconds = value;
   }

   public final int getSimulationCount() {
      return this.simulationCount;
   }

   public final int getLaunchPointCount() {
      return this.launchPointCount;
   }

   public final LeapPlan getSelectedPlan() {
      return this.selectedPlan;
   }

   public final LeapPlan getFastestPlan() {
      return this.fastestPlan;
   }

   public final Double getBaselineWalkSeconds() {
      return this.baselineWalkSeconds;
   }

   public final boolean stepBudgeted(long longVal) {
      long nowNanos = System.nanoTime();

      while (this.stage != LeapRoutePlanner.SearchStage.DONE) {
         if (System.nanoTime() - nowNanos >= longVal) {
            return false;
         }

         LeapRoutePlanner.TrajectoryJob trajectoryJob = (LeapRoutePlanner.TrajectoryJob)this.pendingJobs.removeFirstOrNull();
         if (trajectoryJob != null) {
            this.simulateTrajectoryJob(trajectoryJob);
         } else {
            switch (LeapRoutePlanner.StageMappings.STAGE_ORDINAL_MAP[this.stage.ordinal()]) {
               case 1:
                  this.seedLaunchJobs();
                  return false;
               case 2:
                  this.expandSecondHopCandidates();
                  break;
               case 3:
                  this.rankCandidatePlans();
                  break;
               case 4:
                  this.stepRobustnessCheck();
               case 5:
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }

      return true;
   }

   private void seedLaunchJobs() {

      for (LeapRoutePlanner.LaunchPoint launchPoint : ((Iterable<LeapRoutePlanner.LaunchPoint>)(this.collectLaunchPoints()))) {
         this.enqueueAngleSweep(launchPoint.getPosition(), launchPoint.getWalkDistance(), -1, launchPoint.getPitchAngles(), launchPoint.isAllowNonJumpVariant());
      }

      Iterable pendingJobs2 = this.pendingJobs;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(pendingJobs2, 10));

      for (Object item : pendingJobs2) {
         LeapRoutePlanner.TrajectoryJob trajectoryJob = (LeapRoutePlanner.TrajectoryJob)item;
         list.add(trajectoryJob.getLaunchPos());
      }

      this.launchPointCount = CollectionsKt.distinct((List)list).size();
      this.stage = LeapRoutePlanner.SearchStage.FIRST;
   }

   private List collectLaunchPoints() {
      ArrayList list = new ArrayList();
      if (this.config.getMinAhead() <= 0.0) {
         list.add(new LeapRoutePlanner.LaunchPoint(this.startPosition, 0.0, this.config.getNearVerticals(), this.config.isNearStanding()));
      }

      List candidateNodes = this.distanceField.getCandidateNodes();
      if (!candidateNodes.isEmpty()) {
         double value = ((Number)((Pair)CollectionsKt.last(candidateNodes)).getSecond()).doubleValue();
         ArrayList list2 = new ArrayList();

         for (double value2 = 4.0; value2 <= Math.floor(0.75 * value); value2 += 4.0) {
            if (value2 >= this.config.getMinAhead()) {
               list2.add(value2);
            }
         }

         Object list3;
         if (list2.size() <= this.config.getPathCells()) {
            list3 = list2;
         } else {
            int pathCells = this.config.getPathCells();
            ArrayList list4 = new ArrayList(pathCells);

            for (int i = 0; i < pathCells; i++) {
               list4.add((Double)list2.get(i * list2.size() / this.config.getPathCells()));
            }

            list3 = list4;
         }

         List list5 = ((List) list3);
         Iterator it = list5.iterator();

         while (it.hasNext()) {
            double value3 = ((Number)it.next()).doubleValue();
            Iterable iterable = candidateNodes;
            Iterator it2 = iterable.iterator();
            if (!it2.hasNext()) {
               throw new NoSuchElementException();
            }

            Object obj = it2.next();
            if (!it2.hasNext()) {
               list3 = obj;
            } else {
               Pair pair = (Pair)obj;
               double value4 = Math.abs(((Number)pair.getSecond()).doubleValue() - value3);

               do {
                  Object item2 = it2.next();
                  Pair pair2 = (Pair)item2;
                  double value5 = Math.abs(((Number)pair2.getSecond()).doubleValue() - value3);
                  if (Double.compare(value4, value5) > 0) {
                     obj = item2;
                     value4 = value5;
                  }
               } while (it2.hasNext());

               list3 = obj;
            }

            Object pair3 = (list3);
            obj = (ShaftPoint)((Pair) pair3).component1();
            double value6 = ((Number)((Pair) pair3).component2()).doubleValue();
            list.add(new LeapRoutePlanner.LaunchPoint((ShaftPoint)obj, value6, this.config.getVerticals(), false));
         }
      }

      if (this.config.getNear() > 0) {
         for (Pair pair4 : ((Iterable<kotlin.Pair>)(CollectionsKt.take(this.distanceField.getNearestNodes(8), this.config.getNear())))) {
            ShaftPoint shaftPoint = (ShaftPoint)pair4.component1();
            double value7 = ((Number)pair4.component2()).doubleValue();
            Iterable iterable2 = list;
            boolean flag;
            if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
               flag = true;
            } else {
               label138: {
                  for (Object item : iterable2) {
                     LeapRoutePlanner.LaunchPoint launchPoint = (LeapRoutePlanner.LaunchPoint)item;
                     if (!(launchPoint.getPosition().distanceTo(shaftPoint) > 2.0)) {
                        flag = false;
                        break label138;
                     }
                  }

                  flag = true;
               }
            }

            if (flag) {
               list.add(new LeapRoutePlanner.LaunchPoint(shaftPoint, value7, this.config.getNearVerticals(), this.config.isNearStanding()));
            }
         }
      }

      return list;
   }

   private void enqueueAngleSweep(ShaftPoint shaftPoint, double doubleVal, int idx, List list, boolean flag) {
      double value = MineshaftGeometryHelper.INSTANCE.computeDistance(shaftPoint, this.goalPosition);
      boolean matched = this.config.isJumpFirst() && this.distanceField.isReachable(shaftPoint);
      List list2;
      if (matched && flag) {
         Boolean[] boolVals = new Boolean[]{true, false};
         list2 = CollectionsKt.listOf(boolVals);
      } else {
         list2 = CollectionsKt.listOf(Boolean.valueOf(matched));
      }

      List list3 = list2;
      int index = (int)(this.config.getYawSpread() / this.config.getYawStep());
      IntRange intRange = this.config.getYawSpread() >= 180.0 ? RangesKt.until(0, (int)(360.0 / this.config.getYawStep())) : new IntRange(-index, index);
      int first = intRange.getFirst();
      int last = intRange.getLast();
      for (; first <= last; first++) {
            Iterator it = list.iterator();

            while (it.hasNext()) {
               double value2 = ((Number)it.next()).doubleValue();

               for (Object var22Obj : list3) {
                  boolean matched2 = ((Boolean)var22Obj).booleanValue();
                  this.pendingJobs.add(new LeapRoutePlanner.TrajectoryJob(shaftPoint, doubleVal, value + (double)first * this.config.getYawStep(), value2, matched2, idx));
               }
            }

      }
   }

   public static void enqueueAngleSweepDefault(LeapRoutePlanner leapRoutePlanner, ShaftPoint shaftPoint, double doubleVal, int idx, List list, boolean flag, int index, Object obj) {
      if ((index & 8) != 0) {
         list = leapRoutePlanner.config.getVerticals();
      }

      if ((index & 16) != 0) {
         flag = false;
      }

      leapRoutePlanner.enqueueAngleSweep(shaftPoint, doubleVal, idx, list, flag);
   }

   private void simulateTrajectoryJob(LeapRoutePlanner.TrajectoryJob trajectoryJob) {
      int idx = this.simulationCount++;
      MineshaftPathScore mineshaftPathScore = this.simulator.evaluatePath(trajectoryJob.getLaunchPos(), trajectoryJob.getYawDegrees(), trajectoryJob.getPitchDegrees(), trajectoryJob.isJumpBeforeLeap(), 3);
      if (mineshaftPathScore != null) {
         MineshaftPathScore mineshaftPathScore2 = mineshaftPathScore;
         mineshaftPathScore = mineshaftPathScore2.getTotalDistance() <= this.config.getMaxFall() && ((Boolean)(this.landingValidator.invoke(mineshaftPathScore2.getTargetPoint()))).booleanValue() ? mineshaftPathScore2 : null;
      } else {
         mineshaftPathScore = null;
      }

      MineshaftPathScore mineshaftPathScore3 = mineshaftPathScore;
      LeapRoutePlanner.SimulatedHop simulatedHop = new LeapRoutePlanner.SimulatedHop(
         trajectoryJob.getLaunchPos(), trajectoryJob.getApproachDistance(), trajectoryJob.getYawDegrees(), trajectoryJob.getPitchDegrees(), trajectoryJob.isJumpBeforeLeap(), mineshaftPathScore3
      );
      if (trajectoryJob.getParentHopIndex() < 0) {
         this.firstHopResults.add(simulatedHop);
      } else {
         ((Collection)this.secondHopResultsByParent.get(trajectoryJob.getParentHopIndex())).add(simulatedHop);
      }
   }

   private boolean usesApproachMomentum(LeapRoutePlanner.SimulatedHop simulatedHop) {
      return this.config.isWalking() || simulatedHop.getApproachDistance() > 0.0;
   }

   private double estimateSingleHopSeconds(LeapRoutePlanner.SimulatedHop simulatedHop, double doubleVal, double doubleVal2) {
      return simulatedHop.getApproachDistance() / doubleVal2
         + (double)MineshaftGeometryHelper.INSTANCE.resolveCount(simulatedHop.getSimulationResult(), simulatedHop.isJumpBeforeLeap(), this.usesApproachMomentum(simulatedHop), true) / 20.0
         + doubleVal / doubleVal2;
   }

   public static double estimateSingleHopSecondsDefault(LeapRoutePlanner leapRoutePlanner, LeapRoutePlanner.SimulatedHop simulatedHop, double doubleVal, double doubleVal2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal2 = leapRoutePlanner.walkSpeed;
      }

      return leapRoutePlanner.estimateSingleHopSeconds(simulatedHop, doubleVal, doubleVal2);
   }

   private void expandSecondHopCandidates() {
      this.stage = LeapRoutePlanner.SearchStage.SECOND;
      if (this.config.isSecond()) {
         Iterable firstHopResults2 = this.firstHopResults;
         Collection list = new ArrayList();

         for (Object item : firstHopResults2) {
            LeapRoutePlanner.SimulatedHop simulatedHop = (LeapRoutePlanner.SimulatedHop)item;
            if (simulatedHop.getSimulationResult() != null) {
               list.add(item);
            }
         }

         firstHopResults2 = (List)list;
         list = new ArrayList();

         for (Object item2 : firstHopResults2) {
            LeapRoutePlanner.SimulatedHop simulatedHop2 = (LeapRoutePlanner.SimulatedHop)item2;
            Double distanceTo = this.distanceField.getDistanceTo(simulatedHop2.getSimulationResult().getTargetPoint());
            Pair pair;
            if (distanceTo != null) {
               double value = distanceTo.doubleValue();
               pair = TuplesKt.to(simulatedHop2, value);
            } else {
               pair = null;
            }

            if (pair != null) {
               Pair pair2 = pair;
               list.add(pair2);
            }
         }

         List list2 = (List)list;
         ArrayList list3 = new ArrayList();
         Collection seedPaces = this.config.getSeedPaces();
         Object obj;
         if (seedPaces.isEmpty()) {
            obj = CollectionsKt.listOf(Double.valueOf(this.walkSpeed));
         } else {
            obj = seedPaces;
         }

         Iterator it = ((List)obj).iterator();

         while (it.hasNext()) {
            double value2 = ((Number)it.next()).doubleValue();
            Collection collection = list3;
            Iterable iterable = list2;
            iterable = CollectionsKt.take(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (first, second) -> LeapRoutePlanner.compareSpeedCostEntries(this, value2, first, second))), 3);
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item3 : iterable) {
               Pair pair3 = (Pair)item3;
               list4.add((LeapRoutePlanner.SimulatedHop)pair3.getFirst());
            }

            iterable = (List)list4;
            CollectionsKt.addAll(collection, iterable);
         }

         Collection collection2 = list3;
         Iterable firstHopResults3 = this.firstHopResults;
         Collection list5 = new ArrayList();

         for (Object item4 : firstHopResults3) {
            LeapRoutePlanner.SimulatedHop simulatedHop3 = (LeapRoutePlanner.SimulatedHop)item4;
            if (simulatedHop3.getSimulationResult() != null && this.distanceField.getDistanceTo(simulatedHop3.getSimulationResult().getTargetPoint()) == null) {
               list5.add(item4);
            }
         }

         Iterable iterable2 = (List)list5;
         CollectionsKt.addAll(collection2, CollectionsKt.take(CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (first, second) -> LeapRoutePlanner.compareGoalProximityEntries(this, first, second))), 3));

         for (LeapRoutePlanner.SimulatedHop simulatedHop4 : ((Iterable<LeapRoutePlanner.SimulatedHop>)(list3))) {
            Iterable chainedFirstHops2 = this.chainedFirstHops;
            boolean matched;
            if (chainedFirstHops2 instanceof Collection && ((Collection)chainedFirstHops2).isEmpty()) {
               matched = false;
            } else {
               label137: {
                  for (Object item5 : chainedFirstHops2) {
                     LeapRoutePlanner.SimulatedHop simulatedHop5 = (LeapRoutePlanner.SimulatedHop)item5;
                     if (simulatedHop5.getSimulationResult().getTargetPoint().distanceTo(simulatedHop4.getSimulationResult().getTargetPoint()) <= 1.0) {
                        matched = true;
                        break label137;
                     }
                  }

                  matched = false;
               }
            }

            if (!matched) {
               this.chainedFirstHops.add(simulatedHop4);
               this.secondHopResultsByParent.add(new ArrayList());
               enqueueAngleSweepDefault(this, simulatedHop4.getSimulationResult().getTargetPoint(), 0.0, this.chainedFirstHops.size() - 1, null, false, 24, null);
            }
         }
      }
   }

   private void rankCandidatePlans() {
      ArrayList list = new ArrayList();

      for (LeapRoutePlanner.SimulatedHop simulatedHop : ((Iterable<LeapRoutePlanner.SimulatedHop>)(this.firstHopResults))) {
         MineshaftPathScore simulationResult = simulatedHop.getSimulationResult();
         if (simulationResult != null) {
            MineshaftPathScore mineshaftPathScore = simulationResult;
            Double distanceTo = this.distanceField.getDistanceTo(mineshaftPathScore.getTargetPoint());
            if (distanceTo != null) {
               double value = distanceTo;
               list.add(
                  new LeapPlan(CollectionsKt.listOf(this.toPlannedHop(simulatedHop, value)), estimateSingleHopSecondsDefault(this, simulatedHop, value, 0.0, 4, null), this.baselineWalkSeconds)
               );
            }
         }
      }

      Iterator it = this.chainedFirstHops.iterator();
      int idx = 0;

      while (it.hasNext()) {
         int index = idx++;
         LeapRoutePlanner.SimulatedHop simulatedHop2 = (LeapRoutePlanner.SimulatedHop)it.next();
         double value2 = simulatedHop2.getApproachDistance() / this.walkSpeed
            + (double)MineshaftGeometryHelper.INSTANCE.resolveCount(simulatedHop2.getSimulationResult(), simulatedHop2.isJumpBeforeLeap(), this.usesApproachMomentum(simulatedHop2), false) / 20.0;
         Double distanceTo2 = this.distanceField.getDistanceTo(simulatedHop2.getSimulationResult().getTargetPoint());

         for (LeapRoutePlanner.SimulatedHop simulatedHop3 : ((Iterable<LeapRoutePlanner.SimulatedHop>)((ArrayList)this.secondHopResultsByParent.get(index)))) {
            MineshaftPathScore simulationResult2 = simulatedHop3.getSimulationResult();
            if (simulationResult2 != null) {
               MineshaftPathScore mineshaftPathScore2 = simulationResult2;
               Double distanceTo3 = this.distanceField.getDistanceTo(mineshaftPathScore2.getTargetPoint());
               if (distanceTo3 != null) {
                  double value3 = distanceTo3;
                  double value4 = (double)Math.max(
                        0L, this.config.getCooldownTicks() - (long)MineshaftGeometryHelper.INSTANCE.resolveCount(simulatedHop2.getSimulationResult().getFallbackTicks(), simulatedHop3.isJumpBeforeLeap())
                     )
                     / 20.0;
                  double value5 = value2
                     + value4
                     + (double)MineshaftGeometryHelper.INSTANCE.resolveCount(mineshaftPathScore2, simulatedHop3.isJumpBeforeLeap(), false, true) / 20.0
                     + value3 / this.walkSpeed;
                  Collection collection = list;
                  LeapArcLeg[] leapArcLegs = new LeapArcLeg[]{this.toPlannedHop(simulatedHop2, distanceTo2), this.toPlannedHop(simulatedHop3, value3)};
                  collection.add(new LeapPlan(CollectionsKt.listOf(leapArcLegs), value5, this.baselineWalkSeconds));
               }
            }
         }
      }

      Iterable iterable = list;
      this.rankedPlans = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LeapPlan cmpLeapPlan = (LeapPlan)_cmpA1;
         Comparable cmpTotalSeconds = cmpLeapPlan.getTotalSeconds();
         cmpLeapPlan = (LeapPlan)_cmpB1;
         Comparable cmpComparable = cmpTotalSeconds;
         return ComparisonsKt.compareValues(cmpComparable, cmpLeapPlan.getTotalSeconds());
      }));
      this.fastestPlan = (LeapPlan)CollectionsKt.firstOrNull(this.rankedPlans);
      this.stage = this.config.isRobust() ? LeapRoutePlanner.SearchStage.ROBUST : LeapRoutePlanner.SearchStage.DONE;
      if (!this.config.isRobust()) {
         LeapRoutePlanner leapRoutePlanner = this;
         LeapPlan leapPlan;
         if (this.fastestPlan != null) {
            LeapPlan fastestPlan2 = this.fastestPlan;
            boolean flag = this.meetsSavingsThreshold(fastestPlan2);
            leapRoutePlanner = this;
            leapPlan = flag ? fastestPlan2 : null;
         } else {
            leapPlan = null;
         }

         leapRoutePlanner.selectedPlan = leapPlan;
      }
   }

   private LeapArcLeg toPlannedHop(LeapRoutePlanner.SimulatedHop simulatedHop, Double doubleVal) {
      return new LeapArcLeg(
         simulatedHop.getLaunchPos(), simulatedHop.getApproachDistance(), simulatedHop.getYawDegrees(), simulatedHop.getPitchDegrees(), simulatedHop.isJumpBeforeLeap(), simulatedHop.getSimulationResult(), doubleVal
      );
   }

   private boolean meetsSavingsThreshold(LeapPlan leapPlan) {
      if (this.baselineWalkSeconds != null) {
         double baselineWalkSeconds2 = this.baselineWalkSeconds;
         return leapPlan.getTotalSeconds() <= baselineWalkSeconds2 - Math.max(this.config.getMinSaving(), this.config.getMinShare() * baselineWalkSeconds2);
      } else {
         return true;
      }
   }

   private void startNextRobustnessCheck() {
      List rankedPlans2 = this.rankedPlans;
      int idx = this.nextPlanIndex++;
      LeapPlan orNull = (LeapPlan)CollectionsKt.getOrNull(rankedPlans2, idx);
      if (orNull != null && this.meetsSavingsThreshold(orNull) && this.nextPlanIndex <= this.config.getRobustTries()) {
         ArrayDeque arrayDeque = new ArrayDeque();
         Iterator it = orNull.getHops().iterator();
         int index = 0;

         while (it.hasNext()) {
            int index2 = index++;
            LeapArcLeg leapArcLeg = (LeapArcLeg)it.next();
            if (leapArcLeg.isJumpBeforeLeap()) {
               Iterator it2 = ROBUST_TICK_OFFSETS.iterator();

               while (it2.hasNext()) {
                  int index3 = ((Number)it2.next()).intValue();
                  arrayDeque.add(new LeapRoutePlanner.PerturbationProbe(index2, index3));
               }
            }
         }

         this.activeRobustnessCheck = new LeapRoutePlanner.RobustnessCheck(orNull, arrayDeque);
      } else {
         this.stage = LeapRoutePlanner.SearchStage.DONE;
      }
   }

   private void stepRobustnessCheck() {
      if (this.activeRobustnessCheck == null) {
         this.startNextRobustnessCheck();
      } else {
         LeapRoutePlanner.RobustnessCheck activeRobustnessCheck2 = this.activeRobustnessCheck;
         LeapRoutePlanner.PerturbationProbe perturbationProbe = (LeapRoutePlanner.PerturbationProbe)activeRobustnessCheck2.getPendingProbes().removeFirstOrNull();
         if (perturbationProbe != null) {
            switch (LeapRoutePlanner.StageMappings.OUTCOME_ORDINAL_MAP[this.evaluatePerturbation(
                  (LeapArcLeg)activeRobustnessCheck2.getPlan().getHops().get(perturbationProbe.getHopIndex()),
                  perturbationProbe.getHopIndex() == CollectionsKt.getLastIndex(activeRobustnessCheck2.getPlan().getHops()),
                  perturbationProbe.getTickOffset()
               )
               .ordinal()]) {
               case 1:
                  break;
               case 2:
                  activeRobustnessCheck2.setOffTargetCount(activeRobustnessCheck2.getOffTargetCount() + 1);
                  if (activeRobustnessCheck2.getOffTargetCount() > this.maxAllowedOffProbes(activeRobustnessCheck2.getPlan())) {
                     this.activeRobustnessCheck = null;
                  }
                  break;
               case 3:
                  this.activeRobustnessCheck = null;
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         } else {
            this.activeRobustnessCheck = null;
            if (this.verifiedAttempts >= 3) {
               this.stage = LeapRoutePlanner.SearchStage.DONE;
            } else {
               int idx = this.verifiedAttempts++;
               if ((Boolean)this.finalVerifier.invoke(((LeapArcLeg)CollectionsKt.last(activeRobustnessCheck2.getPlan().getHops())).getSimulatedArc().getTargetPoint())) {
                  this.selectedPlan = activeRobustnessCheck2.getPlan();
                  this.stage = LeapRoutePlanner.SearchStage.DONE;
               }
            }
         }
      }
   }

   private int maxAllowedOffProbes(LeapPlan leapPlan) {
      return leapPlan.getBaselineWalkSeconds() == null ? this.config.getLeapOnlyMisses() : this.config.getShortcutMisses();
   }

   private LeapRoutePlanner.RobustnessOutcome evaluatePerturbation(LeapArcLeg leapArcLeg, boolean flag, int idx) {
      int index = this.simulationCount++;
      MineshaftPathScore mineshaftPathScore = this.simulator.evaluatePath(leapArcLeg.getLaunchPos(), leapArcLeg.getYaw(), leapArcLeg.getLaunchVerticalVelocity(), leapArcLeg.isJumpBeforeLeap(), 3 + idx);
      if (mineshaftPathScore == null) {
         return LeapRoutePlanner.RobustnessOutcome.HAZARD;
      } else {
         MineshaftPathScore mineshaftPathScore2 = mineshaftPathScore;
         if (mineshaftPathScore2.getTotalDistance() > this.config.getMaxFall() || !(Boolean)this.landingValidator.invoke(mineshaftPathScore2.getTargetPoint())) {
            return LeapRoutePlanner.RobustnessOutcome.HAZARD;
         } else if (flag) {
            Double distanceTo = this.distanceField.getDistanceTo(mineshaftPathScore2.getTargetPoint());
            if (distanceTo != null) {
               double value = distanceTo;
               double value2 = (double)(mineshaftPathScore2.getEffectiveTicks() - leapArcLeg.getSimulatedArc().getEffectiveTicks()) / 20.0;
               Double remainingWalkDistance = leapArcLeg.getRemainingWalkDistance();
               return value2 + (value - (remainingWalkDistance != null ? remainingWalkDistance : value)) / this.walkSpeed <= 1.0
                  ? LeapRoutePlanner.RobustnessOutcome.HOLDS
                  : LeapRoutePlanner.RobustnessOutcome.OFF;
            } else {
               return LeapRoutePlanner.RobustnessOutcome.OFF;
            }
         } else {
            return mineshaftPathScore2.getTargetPoint().horizontalDistanceTo(leapArcLeg.getSimulatedArc().getTargetPoint()) <= 1.0
                  && Math.abs(mineshaftPathScore2.getTargetPoint().getY() - leapArcLeg.getSimulatedArc().getTargetPoint().getY()) <= 0.6
               ? LeapRoutePlanner.RobustnessOutcome.HOLDS
               : LeapRoutePlanner.RobustnessOutcome.OFF;
         }
      }
   }

   public static final double accessEstimateSingleHopSeconds(LeapRoutePlanner leapRoutePlanner, LeapRoutePlanner.SimulatedHop simulatedHop, double doubleVal, double doubleVal2) {
      return leapRoutePlanner.estimateSingleHopSeconds(simulatedHop, doubleVal, doubleVal2);
   }

   public static final ShaftPoint accessGoalPosition(LeapRoutePlanner leapRoutePlanner) {
      return leapRoutePlanner.goalPosition;
   }

   static {
      Integer[] intVals = new Integer[]{-1, 2};
      ROBUST_TICK_OFFSETS = CollectionsKt.listOf(intVals);
   }


   public static enum RobustnessOutcome {
      HOLDS,
      OFF,
      HAZARD;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class StageMappings {
      public static final int[] STAGE_ORDINAL_MAP;
      public static final int[] OUTCOME_ORDINAL_MAP;

      static {
         int[] idxs = new int[LeapRoutePlanner.SearchStage.values().length];

         try {
            idxs[LeapRoutePlanner.SearchStage.CELLS.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[LeapRoutePlanner.SearchStage.FIRST.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[LeapRoutePlanner.SearchStage.SECOND.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[LeapRoutePlanner.SearchStage.ROBUST.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[LeapRoutePlanner.SearchStage.DONE.ordinal()] = 5;
         } catch (NoSuchFieldError ex5) {
         }

         STAGE_ORDINAL_MAP = idxs;
         idxs = new int[LeapRoutePlanner.RobustnessOutcome.values().length];

         try {
            idxs[LeapRoutePlanner.RobustnessOutcome.HOLDS.ordinal()] = 1;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[LeapRoutePlanner.RobustnessOutcome.OFF.ordinal()] = 2;
         } catch (NoSuchFieldError ex7) {
         }

         try {
            idxs[LeapRoutePlanner.RobustnessOutcome.HAZARD.ordinal()] = 3;
         } catch (NoSuchFieldError ex8) {
         }

         OUTCOME_ORDINAL_MAP = idxs;
      }
   }

   public static int compareGoalProximityEntries(LeapRoutePlanner capTarget, Object obj, Object obj2) {
      LeapRoutePlanner.SimulatedHop simulatedHop = (LeapRoutePlanner.SimulatedHop)obj;
         Comparable comparable = simulatedHop.getSimulationResult().getTargetPoint().distanceTo(LeapRoutePlanner.accessGoalPosition(capTarget));
         simulatedHop = (LeapRoutePlanner.SimulatedHop)obj2;
         Comparable comparable2 = comparable;
         return ComparisonsKt.compareValues(comparable2, simulatedHop.getSimulationResult().getTargetPoint().distanceTo(LeapRoutePlanner.accessGoalPosition(capTarget)));
   }

   public static final class TrajectoryJob {
      public final ShaftPoint launchPos;
      public final double approachDistance;
      public final double yawDegrees;
      public final double pitchDegrees;
      public final boolean jumpBeforeLeap;
      public final int parentHopIndex;

      public TrajectoryJob(ShaftPoint launchPos2, double approachDistance2, double yawDegrees2, double pitchDegrees2, boolean jumpBeforeLeap2, int parentHopIndex2) {
         this.launchPos = launchPos2;
         this.approachDistance = approachDistance2;
         this.yawDegrees = yawDegrees2;
         this.pitchDegrees = pitchDegrees2;
         this.jumpBeforeLeap = jumpBeforeLeap2;
         this.parentHopIndex = parentHopIndex2;
      }

      public final ShaftPoint getLaunchPos() {
         return this.launchPos;
      }

      public final double getApproachDistance() {
         return this.approachDistance;
      }

      public final double getYawDegrees() {
         return this.yawDegrees;
      }

      public final double getPitchDegrees() {
         return this.pitchDegrees;
      }

      public final boolean isJumpBeforeLeap() {
         return this.jumpBeforeLeap;
      }

      public final int getParentHopIndex() {
         return this.parentHopIndex;
      }
   }

   public static int compareSpeedCostEntries(LeapRoutePlanner capTarget, double capExtra, Object obj, Object obj2) {
      Pair pair = (Pair)obj;
         LeapRoutePlanner.SimulatedHop simulatedHop = (LeapRoutePlanner.SimulatedHop)pair.component1();
         double value = ((Number)pair.component2()).doubleValue();
         Comparable comparable = LeapRoutePlanner.accessEstimateSingleHopSeconds(capTarget, simulatedHop, value, capExtra);
         pair = (Pair)obj2;
         Comparable comparable2 = comparable;
         simulatedHop = (LeapRoutePlanner.SimulatedHop)pair.component1();
         value = ((Number)pair.component2()).doubleValue();
         return ComparisonsKt.compareValues(comparable2, LeapRoutePlanner.accessEstimateSingleHopSeconds(capTarget, simulatedHop, value, capExtra));
   }

   public static final class RobustnessCheck {
      public final LeapPlan plan;
      public final ArrayDeque pendingProbes;
      public int offTargetCount;

      public RobustnessCheck(LeapPlan plan2, ArrayDeque pendingProbes2) {
         this.plan = plan2;
         this.pendingProbes = pendingProbes2;
      }

      public final LeapPlan getPlan() {
         return this.plan;
      }

      public final ArrayDeque getPendingProbes() {
         return this.pendingProbes;
      }

      public final int getOffTargetCount() {
         return this.offTargetCount;
      }

      public final void setOffTargetCount(int offTargetCount2) {
         this.offTargetCount = offTargetCount2;
      }
   }

   public static enum SearchStage {
      CELLS,
      FIRST,
      SECOND,
      ROBUST,
      DONE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class LaunchPoint {
      public final ShaftPoint position;
      public final double walkDistance;
      public final List pitchAngles;
      public final boolean allowNonJumpVariant;

      public LaunchPoint(ShaftPoint position2, double walkDistance2, List pitchAngles2, boolean allowNonJumpVariant2) {
         this.position = position2;
         this.walkDistance = walkDistance2;
         this.pitchAngles = pitchAngles2;
         this.allowNonJumpVariant = allowNonJumpVariant2;
      }

      public final ShaftPoint getPosition() {
         return this.position;
      }

      public final double getWalkDistance() {
         return this.walkDistance;
      }

      public final List getPitchAngles() {
         return this.pitchAngles;
      }

      public final boolean isAllowNonJumpVariant() {
         return this.allowNonJumpVariant;
      }
   }

   public static final class SimulatedHop {
      public final ShaftPoint launchPos;
      public final double approachDistance;
      public final double yawDegrees;
      public final double pitchDegrees;
      public final boolean jumpBeforeLeap;
      public final MineshaftPathScore simulationResult;

      public SimulatedHop(ShaftPoint launchPos2, double approachDistance2, double yawDegrees2, double pitchDegrees2, boolean jumpBeforeLeap2, MineshaftPathScore simulationResult2) {
         this.launchPos = launchPos2;
         this.approachDistance = approachDistance2;
         this.yawDegrees = yawDegrees2;
         this.pitchDegrees = pitchDegrees2;
         this.jumpBeforeLeap = jumpBeforeLeap2;
         this.simulationResult = simulationResult2;
      }

      public final ShaftPoint getLaunchPos() {
         return this.launchPos;
      }

      public final double getApproachDistance() {
         return this.approachDistance;
      }

      public final double getYawDegrees() {
         return this.yawDegrees;
      }

      public final double getPitchDegrees() {
         return this.pitchDegrees;
      }

      public final boolean isJumpBeforeLeap() {
         return this.jumpBeforeLeap;
      }

      public final MineshaftPathScore getSimulationResult() {
         return this.simulationResult;
      }
   }

   public static final class PerturbationProbe {
      public final int hopIndex;
      public final int tickOffset;

      public PerturbationProbe(int hopIndex2, int tickOffset2) {
         this.hopIndex = hopIndex2;
         this.tickOffset = tickOffset2;
      }

      public final int getHopIndex() {
         return this.hopIndex;
      }

      public final int getTickOffset() {
         return this.tickOffset;
      }
   }

}
