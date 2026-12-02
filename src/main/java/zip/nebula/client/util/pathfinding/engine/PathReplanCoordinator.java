package zip.nebula.client.util.pathfinding.engine;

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
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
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
    @JvmField
    public static final int COMPOSE_STABILITY = 8;

    public PathSearchDiagnostics.PrimaryPositionEntry component;
    public int counter;
    public PathSearchExecutor.SearchHandle activeComponent;
    public int activeCounter;
    public PlanRequest planRequest;
    public PathSearchExecutor.SearchHandle currentComponent;
    public Function0 actionCallback;
    public long lastTimestamp;

    public PathReplanCoordinator() {
        this(null, 1, null);
    }

    public PathReplanCoordinator(PathSearchDiagnostics.PrimaryPositionEntry component) {
        this.component = component;
    }

    public PathReplanCoordinator(
            PathSearchDiagnostics.PrimaryPositionEntry component,
            int mask,
            DefaultConstructorMarker defaultMarker
    ) {
        this((mask & 1) != 0 ? null : component);
    }

    public final void handleTarget(
            PathPlanner.Target target,
            PathfindingEngine.Settings settings,
            String reason,
            boolean retargetGoal,
            Function0 contextSupplier,
            Function1 onComplete
    ) {
        if (this.currentComponent != null && !this.currentComponent.isCancelled()) {
            this.actionCallback = () -> handlePathReplanCoordinator(
                    this,
                    target,
                    settings,
                    reason,
                    retargetGoal,
                    contextSupplier,
                    onComplete
            );
            return;
        }

        this.updateReplanCoordinator();
        int generation = this.activeCounter;
        int planHandle = this.counter;
        long startNanos = System.nanoTime();
        if (planHandle != 0) {
            this.scheduleIncrementalReplan(
                    target,
                    settings,
                    reason,
                    retargetGoal,
                    contextSupplier,
                    onComplete,
                    generation,
                    planHandle,
                    startNanos
            );
            return;
        }
        this.scheduleInitialPlan(target, settings, reason, onComplete, generation, startNanos);
    }

    private void scheduleIncrementalReplan(
            PathPlanner.Target target,
            PathfindingEngine.Settings settings,
            String reason,
            boolean retargetGoal,
            Function0 contextSupplier,
            Function1 onComplete,
            int generation,
            int planHandle,
            long startNanos
    ) {
        ReplanContext replanContext = (ReplanContext) contextSupplier.invoke();
        SearchBudget searchBudget = PathPlanner.INSTANCE.buildSearchBudget(settings);
        Vec3 goalPos = retargetGoal ? PathPlanner.INSTANCE.resolveEffectiveGoal(target) : target.getGoal();
        this.handleTargetAlt(target, goalPos, reason, replanContext);
        String modeLabel = retargetGoal ? "retarget" : "replan";
        LongRef submitLatencyNanos = new LongRef();
        PathSearchExecutor.SearchHandle handle = PathSearchExecutor.resolveSearchHandle(
                PathSearchExecutor.INSTANCE,
                "plan " + modeLabel,
                cancelHandle -> resolvePlan(
                        searchBudget,
                        retargetGoal,
                        planHandle,
                        goalPos,
                        replanContext,
                        KotlinReflectBridge.unboxInt(cancelHandle)
                ),
                null,
                searchBudget.getTimeoutMs(),
                () -> formatText(this, modeLabel, retargetGoal, goalPos, replanContext),
                false,
                plan -> handlePathReplanCoordinator(
                        generation,
                        this,
                        onComplete,
                        submitLatencyNanos,
                        startNanos,
                        (PathPlan) plan
                ),
                36,
                null
        );
        if (!handle.isCancelled()) {
            submitLatencyNanos.element = System.nanoTime() - startNanos;
            this.activeComponent = handle;
        }
    }

    private void scheduleInitialPlan(
            PathPlanner.Target target,
            PathfindingEngine.Settings settings,
            String reason,
            Function1 onComplete,
            int generation,
            long startNanos
    ) {
        PlanRequest request = PathPlanner.buildRequestDefault(
                PathPlanner.INSTANCE,
                target,
                settings,
                this.component,
                null,
                8,
                null
        );
        this.component = null;
        this.planRequest = request;
        this.handleTarget(target, request, reason);
        PathfinderSessionLogger.INSTANCE.applyText("Pathfinder readiness: " + readWalkIndexReadiness());
        this.lastTimestamp = 0L;
        PathSearchExecutor.SearchHandle handle = PathSearchExecutor.resolveSearchHandle(
                PathSearchExecutor.INSTANCE,
                "plan to " + this.formatText(target.getGoal()),
                cancelHandle -> resolvePairValue(request, KotlinReflectBridge.unboxInt(cancelHandle)),
                pair -> handlePairValue((Pair) pair),
                request.getBudget().getTimeoutMs(),
                () -> formatTextAlt(request),
                false,
                pair -> handlePathReplanCoordinator(generation, this, onComplete, startNanos, (Pair) pair),
                32,
                null
        );
        if (!handle.isCancelled()) {
            this.lastTimestamp = System.nanoTime() - startNanos;
            this.activeComponent = handle;
        }
    }

    private static Object readWalkIndexReadiness() {
        Object result;
        try {
            result = KotlinResultUtils.of(NativePathfinderBridge.INSTANCE.getWalkIndexStatus());
        } catch (Throwable throwable) {
            result = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        Object value = KotlinResultUtils.isFailure(result) ? null : result;
        return value != null ? value : "unknown";
    }

    public final void handleTarget(
            PathPlanner.Target target,
            PathfindingEngine.Settings settings,
            Vec3 startOverride,
            Function1 onComplete
    ) {
        this.updateReplanCoordinatorNow();
        int generation = this.activeCounter;
        PlanRequest request = PathPlanner.buildRequestDefault(
                PathPlanner.INSTANCE,
                target,
                settings,
                null,
                startOverride,
                4,
                null
        );
        this.planRequest = request;
        this.handleTarget(target, request, "ahead of time");
        long startNanos = System.nanoTime();
        PathSearchExecutor.SearchHandle handle = PathSearchExecutor.INSTANCE.resolveSearchHandle(
                "plan ahead to " + this.formatText(target.getGoal()),
                cancelHandle -> resolvePairValueNow(request, KotlinReflectBridge.unboxInt(cancelHandle)),
                pair -> handlePairValueNow((Pair) pair),
                request.getBudget().getTimeoutMs(),
                () -> formatTextNow(request),
                true,
                pair -> handlePathReplanCoordinatorAlt(generation, this, target, startNanos, onComplete, (Pair) pair)
        );
        if (!handle.isCancelled()) {
            this.currentComponent = handle;
        }
    }

    private void handleExecutionStage(PathExecutorProfiler.ExecutionStage stage, long elapsedNanos, PathPlan pathPlan) {
        int smoothedPoints = 0;
        int rawPoints = 0;
        for (Object item : pathPlan.getSegments()) {
            if (item instanceof PathSegment.Walk walkSegment) {
                smoothedPoints += walkSegment.getPoints().size();
                rawPoints += walkSegment.getRaw().size();
            }
        }
        PathExecutorProfiler.INSTANCE.handleExecutionStage(
                stage,
                elapsedNanos,
                smoothedPoints,
                rawPoints,
                !pathPlan.isFound()
        );
    }

    public final PathPlan resolvePlan(
            PathPlanner.Target target,
            PathfindingEngine.Settings settings,
            String reason,
            ReplanContext replanContext
    ) {
        int planHandle = this.counter;
        if (planHandle == 0) {
            return null;
        }
        this.handleTargetAlt(target, target.getGoal(), reason, replanContext);
        long startNanos = System.nanoTime();
        SearchBudget searchBudget = PathPlanner.INSTANCE.buildSearchBudget(settings);
        PathPlan plan = (PathPlan) PathSearchExecutor.INSTANCE.dispatchText(
                "plan replan in the air",
                cancelHandle -> resolvePlanAlt(
                        planHandle,
                        replanContext,
                        searchBudget,
                        KotlinReflectBridge.unboxInt(cancelHandle)
                )
        );
        PathSearchStatus stopStatus = plan != null ? plan.getStop() : null;
        List segments = plan != null ? plan.getSegments() : null;
        Integer segmentCount = segments != null ? segments.size() : null;
        String elapsedMs = String.format("%.1f", (double) (System.nanoTime() - startNanos) / 1_000_000.0);
        PathfinderSessionLogger.INSTANCE.applyText(
                "Replan in the air: " + stopStatus + ", " + segmentCount + " segments in " + elapsedMs + "ms"
        );
        return plan;
    }

    private void handleTarget(PathPlanner.Target target, PlanRequest request, String reason) {
        PathTimingProfile timing = request.getTiming();
        WalkCosts walk = request.getWalk();
        String goalText = this.formatText(target.getGoal());
        String startText = this.formatText(request.getStart());
        String flyingTag = request.isStartFlying() ? " flying" : "";
        String walkSpeed = String.format("%.3f", timing.getWalkSpeed());
        String etherwarpTicks = String.format("%.1f", timing.getEtherwarp());
        String aotvTicks = String.format("%.1f", timing.getAotv());
        String parkourTag = walk.isParkour() ? ", parkour" : "";

        PathfinderSessionLogger.INSTANCE.applyText(
                "Plan (" + reason + "): " + target.getModes()
                        + " to " + goalText
                        + " from " + startText + flyingTag
                        + ", walk " + walkSpeed + " b/t"
                        + ", etherwarp " + etherwarpTicks + "t"
                        + ", teleport " + aotvTicks + "t"
                        + ", teleport range " + request.getAotvDistance()
                        + ", jump " + walk.getJumpHeight()
                        + ", leap " + walk.getLeap()
                        + ", water " + walk.getLiquidStep() + "/" + walk.getLiquidTransition()
                        + parkourTag
        );
    }

    private void handleTargetAlt(
            PathPlanner.Target target,
            Vec3 goalPos,
            String reason,
            ReplanContext replanContext
    ) {
        Integer segment = replanContext.getSegment();
        String segmentSuffix = segment != null ? " on segment " + (segment.intValue() + 1) : "";
        PathfinderSessionLogger.INSTANCE.applyText(
                "Plan (" + reason + "): " + target.getModes()
                        + " to " + this.formatText(goalPos)
                        + " from " + this.formatText(replanContext.getFrom())
                        + " " + replanContext.getMotion()
                        + segmentSuffix
        );
    }

    private void updateReplanCoordinator() {
        this.activeCounter++;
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

    public final MovementPathExecutor.WalkPlanContext resolveComponent(
            VecPathTarget target,
            PathSegment.Walk walk,
            PathWalkerBridge walkerBridge,
            MovementInputDriver inputDriver
    ) {
        PathResult result = PathSearchDiagnostics.INSTANCE.resolveWalkSegment(walk.getPathResult());
        return result != null ? new MovementPathExecutor.WalkPlanContext(target, result, walkerBridge, inputDriver) : null;
    }

    public static MovementPathExecutor.WalkPlanContext resolveComponent(
            PathReplanCoordinator coordinator,
            VecPathTarget target,
            PathSegment.Walk walk,
            PathWalkerBridge walkerBridge,
            MovementInputDriver inputDriver,
            int mask,
            Object marker
    ) {
        MovementInputDriver resolvedDriver = (mask & 8) != 0 ? null : inputDriver;
        return coordinator.resolveComponent(target, walk, walkerBridge, resolvedDriver);
    }

    private String formatText(Vec3 vec) {
        return String.format("%.1f, %.1f, %.1f", vec.x, vec.y, vec.z);
    }

    public static final Unit handlePathReplanCoordinator(
            PathReplanCoordinator coordinator,
            PathPlanner.Target target,
            PathfindingEngine.Settings settings,
            String reason,
            boolean retargetGoal,
            Function0 contextSupplier,
            Function1 onComplete
    ) {
        coordinator.handleTarget(target, settings, reason, retargetGoal, contextSupplier, onComplete);
        return Unit.INSTANCE;
    }

    public static final PathPlan resolvePlan(
            SearchBudget searchBudget,
            boolean retargetGoal,
            int planHandle,
            Vec3 goalPos,
            ReplanContext replanContext,
            int cancelHandle
    ) {
        SearchBudget budget = SearchBudget.copyWithDefaults(searchBudget, cancelHandle, 0, 0, 6, null);
        if (retargetGoal) {
            return NativePathfinderBridge.INSTANCE.retargetPlanPosition(
                    planHandle,
                    goalPos,
                    replanContext.getFrom(),
                    replanContext.getMotion(),
                    budget
            );
        }
        return NativePathfinderBridge.INSTANCE.retargetPlanFull(planHandle, replanContext, budget);
    }

    public static final String formatText(
            PathReplanCoordinator coordinator,
            String modeLabel,
            boolean retargetGoal,
            Vec3 goalPos,
            ReplanContext replanContext
    ) {
        String requestSummary = coordinator.planRequest != null
                ? PathPlanner.INSTANCE.describeRequest(coordinator.planRequest)
                : null;
        String goalClause = retargetGoal ? "to " + coordinator.formatText(goalPos) + " " : "";
        return requestSummary + ", " + modeLabel + "ned " + goalClause + replanContext;
    }

    public static final Unit handlePathReplanCoordinator(
            int generation,
            PathReplanCoordinator coordinator,
            Function1 onComplete,
            LongRef submitLatencyNanos,
            long startNanos,
            PathPlan pathPlan
    ) {
        if (generation != coordinator.activeCounter) {
            return Unit.INSTANCE;
        }
        coordinator.activeComponent = null;
        if (pathPlan == null) {
            onComplete.invoke(PathPlanner.INSTANCE.getNOT_READY_PLAN());
            return Unit.INSTANCE;
        }
        long elapsedNanos = submitLatencyNanos.element == 0L
                ? System.nanoTime() - startNanos
                : submitLatencyNanos.element;
        coordinator.handleExecutionStage(PathExecutorProfiler.ExecutionStage.RECALCULATION, elapsedNanos, pathPlan);
        onComplete.invoke(pathPlan);
        return Unit.INSTANCE;
    }

    public static final Pair resolvePairValue(PlanRequest request, int cancelHandle) {
        return computeHybridPlanWithCancelHandle(request, cancelHandle);
    }

    public static final Unit handlePairValue(Pair pair) {
        int planHandle = ((Number) pair.component1()).intValue();
        NativePathfinderBridge.INSTANCE.releasePlan(planHandle);
        return Unit.INSTANCE;
    }

    public static final String formatTextAlt(PlanRequest request) {
        return PathPlanner.INSTANCE.describeRequest(request);
    }

    public static final Unit handlePathReplanCoordinator(
            int generation,
            PathReplanCoordinator coordinator,
            Function1 onComplete,
            long startNanos,
            Pair pair
    ) {
        if (generation != coordinator.activeCounter) {
            if (pair != null) {
                NativePathfinderBridge.INSTANCE.releasePlan(((Number) pair.getFirst()).intValue());
            }
            return Unit.INSTANCE;
        }
        coordinator.activeComponent = null;
        if (pair == null) {
            onComplete.invoke(PathPlanner.INSTANCE.getNOT_READY_PLAN());
            return Unit.INSTANCE;
        }
        coordinator.counter = ((Number) pair.getFirst()).intValue();
        long elapsedNanos = coordinator.lastTimestamp == 0L
                ? System.nanoTime() - startNanos
                : coordinator.lastTimestamp;
        coordinator.handleExecutionStage(
                PathExecutorProfiler.ExecutionStage.START,
                elapsedNanos,
                (PathPlan) pair.getSecond()
        );
        onComplete.invoke(pair.getSecond());
        return Unit.INSTANCE;
    }

    public static final Pair resolvePairValueNow(PlanRequest request, int cancelHandle) {
        return computeHybridPlanWithCancelHandle(request, cancelHandle);
    }

    private static Pair computeHybridPlanWithCancelHandle(PlanRequest request, int cancelHandle) {
        SearchBudget budget = SearchBudget.copyWithDefaults(request.getBudget(), cancelHandle, 0, 0, 6, null);
        PlanRequest updated = PlanRequest.copyWithDefaults(
                request,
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
                budget,
                16777215,
                null
        );
        return NativePathfinderBridge.INSTANCE.computeHybridPlan(updated);
    }

    public static final Unit handlePairValueNow(Pair pair) {
        int planHandle = ((Number) pair.component1()).intValue();
        NativePathfinderBridge.INSTANCE.releasePlan(planHandle);
        return Unit.INSTANCE;
    }

    public static final String formatTextNow(PlanRequest request) {
        return PathPlanner.INSTANCE.describeRequest(request);
    }

    public static final Unit handlePathReplanCoordinatorAlt(
            int generation,
            PathReplanCoordinator coordinator,
            PathPlanner.Target target,
            long startNanos,
            Function1 onComplete,
            Pair pair
    ) {
        if (generation != coordinator.activeCounter) {
            if (pair != null) {
                NativePathfinderBridge.INSTANCE.releasePlan(((Number) pair.getFirst()).intValue());
            }
            return Unit.INSTANCE;
        }
        coordinator.currentComponent = null;
        PathPlan pathPlan = pair != null ? (PathPlan) pair.getSecond() : null;
        if (pair != null && pathPlan.isFound()) {
            coordinator.counter = ((Number) pair.getFirst()).intValue();
        } else if (pair != null) {
            NativePathfinderBridge.INSTANCE.releasePlan(((Number) pair.getFirst()).intValue());
        }

        Object stopSummary = (pathPlan != null && pathPlan.getStop() != null)
                ? pathPlan.getStop()
                : "the search threw";
        String elapsedMs = String.format("%.0f", (double) (System.nanoTime() - startNanos) / 1_000_000.0);
        PathfinderSessionLogger.INSTANCE.applyText(
                "Planned ahead to " + coordinator.formatText(target.getGoal())
                        + ": " + stopSummary
                        + ", " + elapsedMs + " ms after it was asked for"
        );
        onComplete.invoke(pathPlan);

        Function0 pendingCallback = coordinator.actionCallback;
        if (pendingCallback != null) {
            coordinator.actionCallback = null;
            pendingCallback.invoke();
        }
        return Unit.INSTANCE;
    }

    public static final PathPlan resolvePlanAlt(
            int planHandle,
            ReplanContext replanContext,
            SearchBudget searchBudget,
            int timeoutOverrideMs
    ) {
        SearchBudget budget = SearchBudget.copyWithDefaults(searchBudget, 0, 0, timeoutOverrideMs, 3, null);
        return NativePathfinderBridge.INSTANCE.retargetPlanFull(planHandle, replanContext, budget);
    }
}
