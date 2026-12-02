package zip.nebula.client.util.pathfinding.engine;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import java.util.List;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.LongRef;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PathPlanner;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PathSearchDiagnostics;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.search.PlanRequest;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.PathWalkerBridge;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
public final class PathReplanCoordinator {
   public PathSearchDiagnostics.PrimaryPositionEntry component;
   public int counter;
   public PathSearchExecutor.SearchHandle activeComponent;
   public int activeCounter;
   public PlanRequest planRequest;
   public PathSearchExecutor.SearchHandle currentComponent;
   public Function0 actionCallback;
   public long lastTimestamp;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public PathReplanCoordinator(PathSearchDiagnostics.PrimaryPositionEntry component2) {
      this.component = component2;
   }

   public PathReplanCoordinator(PathSearchDiagnostics.PrimaryPositionEntry primaryPositionEntry, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         primaryPositionEntry = null;
      }

      this(primaryPositionEntry);
   }

   public final void handleTarget(PathPlanner.Target target, PathfindingEngine.Settings settings, String str, boolean flag, Function0 action, Function1 callback) {
      if ((this.currentComponent != null) && (!this.currentComponent.isCancelled())) {
         this.actionCallback = ((kotlin.jvm.functions.Function0) () -> PathReplanCoordinator.handlePathReplanCoordinator(this, target, settings, str, flag, action, callback));
      } else {
         this.updateReplanCoordinator();
         int activeCounter2 = this.activeCounter;
         int counter2 = this.counter;
         long nowNanos = System.nanoTime();
         if (counter2 != 0) {
            ReplanContext replanContext = (ReplanContext)action.invoke();
            SearchBudget searchBudget = PathPlanner.INSTANCE.buildSearchBudget(settings);
            Vec3 vec = flag ? PathPlanner.INSTANCE.resolveEffectiveGoal(target) : target.getGoal();
            this.handleTargetAlt(target, vec, str, replanContext);
            String text = flag ? "retarget" : "replan";
            LongRef longRef = new LongRef();
            PathSearchExecutor.SearchHandle searchHandle = PathSearchExecutor.resolveSearchHandle(
               PathSearchExecutor.INSTANCE,
               "plan " + text,
               ((kotlin.jvm.functions.Function1) number -> PathReplanCoordinator.resolvePlan(searchBudget, flag, counter2, vec, replanContext, KotlinReflectBridge.unboxInt(number))),
               null,
               searchBudget.getTimeoutMs(),
               ((kotlin.jvm.functions.Function0) () -> PathReplanCoordinator.formatText(this, text, flag, vec, replanContext)),
               false,
               ((kotlin.jvm.functions.Function1) pathPlan -> PathReplanCoordinator.handlePathReplanCoordinator(activeCounter2, this, callback, longRef, nowNanos, (PathPlan) pathPlan)),
               36,
               null
            );
            if (!searchHandle.isCancelled()) {
               longRef.element = System.nanoTime() - nowNanos;
               this.activeComponent = searchHandle;
            }
         } else {
            PlanRequest planRequest2 = PathPlanner.buildRequestDefault(PathPlanner.INSTANCE, target, settings, this.component, null, 8, null);
            this.component = null;
            this.planRequest = planRequest2;
            this.handleTarget(target, planRequest2, str);

            Object obj;
            try {
               obj = this;
               obj = KotlinResultUtils.of(NativePathfinderBridge.INSTANCE.getWalkIndexStatus());
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            Object item = (NativePathfinderBridge.WalkIndexStatus)(KotlinResultUtils.isFailure(obj) ? null : obj);
            if (item == null) {
               item = "unknown";
            }

            PathfinderSessionLogger.INSTANCE.applyText("Pathfinder readiness: " + item);
            this.lastTimestamp = 0L;
            PathSearchExecutor.SearchHandle searchHandle2 = PathSearchExecutor.resolveSearchHandle(
               PathSearchExecutor.INSTANCE,
               "plan to " + this.formatText(target.getGoal()),
               ((kotlin.jvm.functions.Function1) number -> PathReplanCoordinator.resolvePairValue(planRequest2, KotlinReflectBridge.unboxInt(number))),
               ((kotlin.jvm.functions.Function1) pair -> PathReplanCoordinator.handlePairValue((kotlin.Pair) pair)),
               planRequest2.getBudget().getTimeoutMs(),
               ((kotlin.jvm.functions.Function0) () -> PathReplanCoordinator.formatTextAlt(planRequest2)),
               false,
               ((kotlin.jvm.functions.Function1) pair -> PathReplanCoordinator.handlePathReplanCoordinator(activeCounter2, this, callback, nowNanos, (kotlin.Pair) pair)),
               32,
               null
            );
            if (!searchHandle2.isCancelled()) {
               this.lastTimestamp = System.nanoTime() - nowNanos;
               this.activeComponent = searchHandle2;
            }
         }
      }
   }

   public final void handleTarget(PathPlanner.Target target, PathfindingEngine.Settings settings, Vec3 vec, Function1 callback) {
      this.updateReplanCoordinatorNow();
      int activeCounter2 = this.activeCounter;
      PlanRequest planRequest2 = PathPlanner.buildRequestDefault(PathPlanner.INSTANCE, target, settings, null, vec, 4, null);
      this.planRequest = planRequest2;
      this.handleTarget(target, planRequest2, "ahead of time");
      long nowNanos = System.nanoTime();
      PathSearchExecutor.SearchHandle searchHandle = PathSearchExecutor.INSTANCE
         .resolveSearchHandle(
            "plan ahead to " + this.formatText(target.getGoal()),
            ((kotlin.jvm.functions.Function1) number -> PathReplanCoordinator.resolvePairValueNow(planRequest2, KotlinReflectBridge.unboxInt(number))),
            ((kotlin.jvm.functions.Function1) pair -> PathReplanCoordinator.handlePairValueNow((kotlin.Pair) pair)),
            planRequest2.getBudget().getTimeoutMs(),
            ((kotlin.jvm.functions.Function0) () -> PathReplanCoordinator.formatTextNow(planRequest2)),
            true,
            ((kotlin.jvm.functions.Function1) pair -> PathReplanCoordinator.handlePathReplanCoordinatorAlt(activeCounter2, this, target, nowNanos, callback, (kotlin.Pair) pair))
         );
      if (!searchHandle.isCancelled()) {
         this.currentComponent = searchHandle;
      }
   }

   private void handleExecutionStage(PathExecutorProfiler.ExecutionStage executionStage, long longVal, PathPlan pathPlan) {
      Iterable segments = pathPlan.getSegments();
      int idx = 0;

      for (Object item : segments) {
         PathSegment pathSegment = (PathSegment)item;
         int index = pathSegment instanceof PathSegment.Walk ? ((PathSegment.Walk)pathSegment).getPoints().size() : 0;
         idx += index;
      }

      Iterable segments2 = pathPlan.getSegments();
      int index2 = 0;

      for (Object item2 : segments2) {
         PathSegment pathSegment2 = (PathSegment)item2;
         int index3 = pathSegment2 instanceof PathSegment.Walk ? ((PathSegment.Walk)pathSegment2).getRaw().size() : 0;
         index2 += index3;
      }

      PathExecutorProfiler.INSTANCE.handleExecutionStage(executionStage, longVal, idx, index2, !pathPlan.isFound());
   }

   public final PathPlan resolvePlan(PathPlanner.Target target, PathfindingEngine.Settings settings, String str, ReplanContext replanContext) {
      PathPlan pathPlan = null;
      Object obj = null;
      Integer counter2 = this.counter;
      int idx = counter2.intValue();
      if ((idx != 0 ? counter2 : null) != null) {
         long val;
         Integer intVal;
         PathSearchStatus pathSearchStatus;
         label31: {
            int index = (idx != 0 ? counter2 : null);
            this.handleTargetAlt(target, target.getGoal(), str, replanContext);
            val = System.nanoTime();
            SearchBudget searchBudget = PathPlanner.INSTANCE.buildSearchBudget(settings);
            pathPlan = (PathPlan)PathSearchExecutor.INSTANCE.dispatchText("plan replan in the air", ((kotlin.jvm.functions.Function1) number -> PathReplanCoordinator.resolvePlanAlt(index, replanContext, searchBudget, KotlinReflectBridge.unboxInt(number))));
            obj = PathfinderSessionLogger.INSTANCE;
            pathSearchStatus = pathPlan != null ? pathPlan.getStop() : null;
            if (pathPlan != null) {
               List segments = pathPlan.getSegments();
               if (segments != null) {
                  intVal = segments.size();
                  break label31;
               }
            }

            intVal = null;
         }

         String text = "%.1f";
         Object[] objs = new Object[]{(double)(System.nanoTime() - val) / 1000000.0};
         String formatted = String.format(text, objs);
         Integer intVal2 = intVal;
         PathSearchStatus pathSearchStatus2 = pathSearchStatus;
         ((PathfinderSessionLogger)(obj)).applyText("Replan in the air: " + pathSearchStatus2 + ", " + intVal2 + " segments in " + formatted + "ms");
         return pathPlan;
      } else {
         return null;
      }
   }

   private void handleTarget(PathPlanner.Target target, PlanRequest planRequest2, String str) {
      PathTimingProfile timing = planRequest2.getTiming();
      WalkCosts walk = planRequest2.getWalk();
      PathTravelModes modes = target.getModes();
      String text = this.formatText(target.getGoal());
      String text2 = this.formatText(planRequest2.getStart());
      String text3 = planRequest2.isStartFlying() ? " flying" : "";
      String text4 = "%.3f";
      Object[] objs = new Object[]{timing.getWalkSpeed()};
      String formatted = String.format(text4, objs);
      text4 = "%.1f";
      objs = new Object[]{timing.getEtherwarp()};
      String formatted2 = String.format(text4, objs);
      text4 = "%.1f";
      objs = new Object[]{timing.getAotv()};
      String formatted3 = String.format(text4, objs);
      int aotvDistance = planRequest2.getAotvDistance();
      float jumpHeight = walk.getJumpHeight();
      float leap = walk.getLeap();
      float liquidStep = walk.getLiquidStep();
      String text5 = walk.isParkour() ? ", parkour" : "";
      float liquidTransition = walk.getLiquidTransition();
      float amount = liquidStep;
      float amount2 = leap;
      float amount3 = jumpHeight;
      int idx = aotvDistance;
      String text6 = formatted3;
      String text7 = formatted2;
      String text8 = formatted;
      String text9 = text3;
      String text10 = text2;
      String text11 = text;
      PathTravelModes pathTravelModes = modes;
      PathfinderSessionLogger.INSTANCE.applyText(
         "Plan ("
            + str
            + "): "
            + pathTravelModes
            + " to "
            + text11
            + " from "
            + text10
            + text9
            + ", walk "
            + text8
            + " b/t, etherwarp "
            + text7
            + "t, teleport "
            + text6
            + "t, teleport range "
            + idx
            + ", jump "
            + amount3
            + ", leap "
            + amount2
            + ", water "
            + amount
            + "/"
            + liquidTransition
            + text5
      );
   }

   private void handleTargetAlt(PathPlanner.Target target, Vec3 vec, String str, ReplanContext replanContext) {
      String text;
      PathfinderSessionLogger pathfinderSessionLogger;
      String text2;
      PathTravelModes pathTravelModes;
      String text3;
      String text4;
      PlayerPostureState playerPostureState;
      label14: {
         pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
         text2 = str;
         pathTravelModes = target.getModes();
         text3 = this.formatText(vec);
         text4 = this.formatText(replanContext.getFrom());
         playerPostureState = replanContext.getMotion();
         Integer segment = replanContext.getSegment();
         if (segment != null) {
            int idx = segment.intValue();
            PlayerPostureState playerPostureState2 = playerPostureState;
            String text5 = text4;
            String text6 = text3;
            PathTravelModes pathTravelModes2 = pathTravelModes;
            PathfinderSessionLogger pathfinderSessionLogger2 = pathfinderSessionLogger;
            String text7 = " on segment " + (idx + 1);
            pathfinderSessionLogger = pathfinderSessionLogger2;
            text2 = str;
            pathTravelModes = pathTravelModes2;
            text3 = text6;
            text4 = text5;
            playerPostureState = playerPostureState2;
            text = text7;
            if (text7 != null) {
               break label14;
            }
         }

         text = "";
      }

      String text8 = text;
      PlayerPostureState playerPostureState3 = playerPostureState;
      String text9 = text4;
      String text10 = text3;
      PathTravelModes pathTravelModes3 = pathTravelModes;
      String text11 = text2;
      pathfinderSessionLogger.applyText("Plan (" + text11 + "): " + pathTravelModes3 + " to " + text10 + " from " + text9 + " " + playerPostureState3 + text8);
   }

   private void updateReplanCoordinator() {
      int idx = this.activeCounter++;
      if (this.activeComponent != null) {
         this.activeComponent.cancel();
      }

      this.activeComponent = null;
      if (this.currentComponent != null) {
         this.currentComponent.cancel();
      }

      this.currentComponent = null;
      this.actionCallback = null;
   }

   public final void updateReplanCoordinatorNow() {
      this.updateReplanCoordinator();
      this.component = null;
      if (this.counter != 0) {
         NativePathfinderBridge.INSTANCE.releasePlan(this.counter);
      }

      this.counter = 0;
   }

   public final void updateReplanCoordinatorSafe() {
      this.updateReplanCoordinatorNow();
   }

   public final MovementPathExecutor.WalkPlanContext resolveComponent(VecPathTarget vecPathTarget, PathSegment.Walk walk, PathWalkerBridge pathWalkerBridge, MovementInputDriver movementInputDriver) {
      PathResult pathResult = PathSearchDiagnostics.INSTANCE.resolveWalkSegment(walk.getPathResult());
      if (pathResult == null) {
         return null;
      } else {
         PathResult pathResult2 = pathResult;
         return new MovementPathExecutor.WalkPlanContext(vecPathTarget, pathResult2, pathWalkerBridge, movementInputDriver);
      }
   }

   public static MovementPathExecutor.WalkPlanContext resolveComponent(
      PathReplanCoordinator pathReplanCoordinator, VecPathTarget vecPathTarget, PathSegment.Walk walk, PathWalkerBridge pathWalkerBridge, MovementInputDriver movementInputDriver, int idx, Object obj
   ) {
      if ((idx & 8) != 0) {
         movementInputDriver = null;
      }

      return pathReplanCoordinator.resolveComponent(vecPathTarget, walk, pathWalkerBridge, movementInputDriver);
   }

   private String formatText(Vec3 vec) {
      String str = "%.1f, %.1f, %.1f";
      Object[] objs = new Object[]{vec.x, vec.y, vec.z};
      return String.format(str, objs);
   }

   public PathReplanCoordinator() {
      this(null, 1, null);
   }

   public static final Unit handlePathReplanCoordinator(
      PathReplanCoordinator pathReplanCoordinator, PathPlanner.Target target, PathfindingEngine.Settings settings, String str, boolean flag, Function0 action, Function1 callback
   ) {
      pathReplanCoordinator.handleTarget(target, settings, str, flag, action, callback);
      return Unit.INSTANCE;
   }

   public static final PathPlan resolvePlan(SearchBudget searchBudget, boolean flag, int idx, Vec3 vec, ReplanContext replanContext, int index) {
      SearchBudget searchBudget2 = SearchBudget.copyWithDefaults(searchBudget, index, 0, 0, 6, null);
      return flag
         ? NativePathfinderBridge.INSTANCE.retargetPlanPosition(idx, vec, replanContext.getFrom(), replanContext.getMotion(), searchBudget2)
         : NativePathfinderBridge.INSTANCE.retargetPlanFull(idx, replanContext, searchBudget2);
   }

   public static final String formatText(PathReplanCoordinator pathReplanCoordinator, String str, boolean flag, Vec3 vec, ReplanContext replanContext) {
      String text;
      if (pathReplanCoordinator.planRequest != null) {
         PlanRequest planRequest2 = pathReplanCoordinator.planRequest;
         text = PathPlanner.INSTANCE.describeRequest(planRequest2);
      } else {
         text = null;
      }

      String text2 = flag ? "to " + pathReplanCoordinator.formatText(vec) + " " : "";
      return text + ", " + str + "ned " + text2 + replanContext;
   }

   public static final Unit handlePathReplanCoordinator(int idx, PathReplanCoordinator pathReplanCoordinator, Function1 callback, LongRef longRef, long longVal, PathPlan pathPlan) {
      if (idx != pathReplanCoordinator.activeCounter) {
         return Unit.INSTANCE;
      } else {
         pathReplanCoordinator.activeComponent = null;
         if (pathPlan == null) {
            callback.invoke(PathPlanner.INSTANCE.getNOT_READY_PLAN());
            return Unit.INSTANCE;
         } else {
            pathReplanCoordinator.handleExecutionStage(PathExecutorProfiler.ExecutionStage.RECALCULATION, longRef.element == 0L ? System.nanoTime() - longVal : longRef.element, pathPlan);
            callback.invoke(pathPlan);
            return Unit.INSTANCE;
         }
      }
   }

   public static final Pair resolvePairValue(PlanRequest planRequest2, int idx) {
      return NativePathfinderBridge.INSTANCE
         .computeHybridPlan(
            PlanRequest.copyWithDefaults(
               planRequest2,
               null,
               null,
               null,
               false,
               0.0F,
               null,
               null,
               null,
               null,
               0.0,
               0.0,
               false,
               0,
               0,
               0.0,
               null,
               false,
               null,
               0.0,
               0,
               null,
               0.0F,
               null,
               null,
               SearchBudget.copyWithDefaults(planRequest2.getBudget(), idx, 0, 0, 6, null),
               16777215,
               null
            )
         );
   }

   public static final Unit handlePairValue(Pair pair) {
      int idx = ((Number)pair.component1()).intValue();
      NativePathfinderBridge.INSTANCE.releasePlan(idx);
      return Unit.INSTANCE;
   }

   public static final String formatTextAlt(PlanRequest planRequest2) {
      return PathPlanner.INSTANCE.describeRequest(planRequest2);
   }

   public static final Unit handlePathReplanCoordinator(int idx, PathReplanCoordinator pathReplanCoordinator, Function1 callback, long longVal, Pair pair) {
      if (idx != pathReplanCoordinator.activeCounter) {
         if (pair != null) {
            NativePathfinderBridge.INSTANCE.releasePlan(((Number)pair.getFirst()).intValue());
         }

         return Unit.INSTANCE;
      } else {
         pathReplanCoordinator.activeComponent = null;
         if (pair == null) {
            callback.invoke(PathPlanner.INSTANCE.getNOT_READY_PLAN());
            return Unit.INSTANCE;
         } else {
            pathReplanCoordinator.counter = ((Number)pair.getFirst()).intValue();
            pathReplanCoordinator.handleExecutionStage(PathExecutorProfiler.ExecutionStage.START, pathReplanCoordinator.lastTimestamp == 0L ? System.nanoTime() - longVal : pathReplanCoordinator.lastTimestamp, (PathPlan)pair.getSecond());
            callback.invoke(pair.getSecond());
            return Unit.INSTANCE;
         }
      }
   }

   public static final Pair resolvePairValueNow(PlanRequest planRequest2, int idx) {
      return NativePathfinderBridge.INSTANCE
         .computeHybridPlan(
            PlanRequest.copyWithDefaults(
               planRequest2,
               null,
               null,
               null,
               false,
               0.0F,
               null,
               null,
               null,
               null,
               0.0,
               0.0,
               false,
               0,
               0,
               0.0,
               null,
               false,
               null,
               0.0,
               0,
               null,
               0.0F,
               null,
               null,
               SearchBudget.copyWithDefaults(planRequest2.getBudget(), idx, 0, 0, 6, null),
               16777215,
               null
            )
         );
   }

   public static final Unit handlePairValueNow(Pair pair) {
      int idx = ((Number)pair.component1()).intValue();
      NativePathfinderBridge.INSTANCE.releasePlan(idx);
      return Unit.INSTANCE;
   }

   public static final String formatTextNow(PlanRequest planRequest2) {
      return PathPlanner.INSTANCE.describeRequest(planRequest2);
   }

   public static final Unit handlePathReplanCoordinatorAlt(int idx, PathReplanCoordinator pathReplanCoordinator, PathPlanner.Target target, long longVal, Function1 callback, Pair pair) {
      if (idx != pathReplanCoordinator.activeCounter) {
         if (pair != null) {
            NativePathfinderBridge.INSTANCE.releasePlan(((Number)pair.getFirst()).intValue());
         }

         return Unit.INSTANCE;
      } else {
         pathReplanCoordinator.currentComponent = null;
         PathPlan pathPlan = pair != null ? (PathPlan)pair.getSecond() : null;
         if (pair != null && ((PathPlan)pair.getSecond()).isFound()) {
            pathReplanCoordinator.counter = ((Number)pair.getFirst()).intValue();
         } else if (pair != null) {
            NativePathfinderBridge.INSTANCE.releasePlan(((Number)pair.getFirst()).intValue());
         }

         PathfinderSessionLogger pathfinderSessionLogger;
         String str;
         Object obj;
         label45: {
            pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
            str = pathReplanCoordinator.formatText(target.getGoal());
            if (pathPlan != null) {
               obj = pathPlan.getStop();
               if (obj != null) {
                  break label45;
               }
            }

            obj = "the search threw";
         }

         String text = "%.0f";
         Object[] objs = new Object[]{(double)(System.nanoTime() - longVal) / 1000000.0};
         String formatted = String.format(text, objs);
         Object item = obj;
         String text2 = str;
         pathfinderSessionLogger.applyText("Planned ahead to " + text2 + ": " + item + ", " + formatted + " ms after it was asked for");
         callback.invoke(pathPlan);
         if (pathReplanCoordinator.actionCallback == null) {
            return Unit.INSTANCE;
         } else {
            Function0 actionCallback2 = pathReplanCoordinator.actionCallback;
            pathReplanCoordinator.actionCallback = null;
            actionCallback2.invoke();
            return Unit.INSTANCE;
         }
      }
   }

   public static final PathPlan resolvePlanAlt(int idx, ReplanContext replanContext, SearchBudget searchBudget, int index) {
      return NativePathfinderBridge.INSTANCE.retargetPlanFull(idx, replanContext, SearchBudget.copyWithDefaults(searchBudget, 0, 0, index, 3, null));
   }
}
