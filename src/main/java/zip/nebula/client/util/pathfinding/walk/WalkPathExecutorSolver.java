package zip.nebula.client.util.pathfinding.walk;

import java.util.List;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.ClosedRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
import zip.nebula.client.util.pathfinding.walk.solver.WalkCandidateWorldSolver;
import zip.nebula.client.util.pathfinding.walk.solver.WalkPhysicsStepSolver;

/** Extracted step, candidate, and planner solver routines for {@link WalkPathExecutor}. */
public final class WalkPathExecutorSolver {
    private WalkPathExecutorSolver() {}

    public static MovementInputDriver.TickRotation invokeWithDefaults(
        WalkPathExecutor executor, MovementInputDriver driver, PlayerPhysicsSimulator sim, int idx,
        PathLookController controller, boolean flag, Float floatVal, boolean enabled, Vec3 vec,
        Float factor, int index, Vec3 vec2, int defaultMask, Object obj
    ) {
        PathLookController look = (defaultMask & 8) != 0 ? executor.alternateClientClass : controller;
        boolean direct = (defaultMask & 16) != 0 ? executor.directEnabled : flag;
        Float pitchOverride = (defaultMask & 32) != 0 ? null : floatVal;
        boolean forceSnap = (defaultMask & 64) != 0 ? false : enabled;
        Vec3 targetOverride = (defaultMask & 128) != 0 ? null : vec;
        Float yawOverride = (defaultMask & 256) != 0 ? null : factor;
        int lookMode = (defaultMask & 512) != 0 ? executor.resolveCount(idx) : index;
        Vec3 lookPos = (defaultMask & 1024) != 0 ? executor.resolvePosition(idx) : vec2;
        return executor.resolveMovementDriver(
            driver, sim, idx, look, direct, pitchOverride, forceSnap, targetOverride, yawOverride, lookMode, lookPos
        );
    }

    public static MovementInputDriver.Intent invokeWithDefaultsPrimary(
        WalkPathExecutor executor, MovementInputDriver driver, PlayerPhysicsSimulator sim, int idx,
        PathLookController controller, boolean flag, Float floatVal, boolean enabled, Vec3 vec,
        Float factor, int index, Vec3 vec2, int defaultMask, Object obj
    ) {
        PathLookController look = (defaultMask & 8) != 0 ? executor.alternateClientClass : controller;
        boolean direct = (defaultMask & 16) != 0 ? executor.directEnabled : flag;
        Float pitchOverride = (defaultMask & 32) != 0 ? null : floatVal;
        boolean forceSnap = (defaultMask & 64) != 0 ? false : enabled;
        Vec3 targetOverride = (defaultMask & 128) != 0 ? null : vec;
        Float yawOverride = (defaultMask & 256) != 0 ? null : factor;
        int lookMode = (defaultMask & 512) != 0 ? executor.resolveCount(idx) : index;
        Vec3 lookPos = (defaultMask & 1024) != 0 ? executor.resolvePosition(idx) : vec2;
        return executor.resolveMovementDriverPrimary(
            driver, sim, idx, look, direct, pitchOverride, forceSnap, targetOverride, yawOverride, lookMode, lookPos
        );
    }

    public static WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulatorAlt(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx,
        WalkPathModels.AlternateStateData arc, boolean flag, boolean enabled
    ) {
        return WalkPhysicsStepSolver.resolveStepChain(self, sim, idx, arc, flag, enabled);
    }

    public static boolean isStateDirect(WalkPathExecutor self) {
        return WalkCandidateWorldSolver.isStateDirect(self);
    }

    public static boolean isCount(WalkPathExecutor self, int idx, int nextIndex, String str) {
        return WalkCandidateWorldSolver.isCount(self, idx, nextIndex, str);
    }

    public static WalkPathModels.PositionEntry resolvePlayerPhysicsSimulator(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, WalkPathModels.PrimaryPositionEntry entry, Vec3 vec
    ) {
        return WalkPhysicsStepSolver.resolveRunUpPosition(self, sim, entry, vec);
    }

    public static WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorAlt(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx, WalkPathParkour parkour,
        Vec3 vec, WalkPathExecutor.Controls controls, float floatVal
    ) {
        return WalkPhysicsStepSolver.resolveTrackControls(self, sim, idx, parkour, vec, controls, floatVal);
    }

    public static boolean isStateCached(WalkPathExecutor self) {
        return WalkCandidateWorldSolver.isStateCached(self);
    }

    @SuppressWarnings("unchecked")
    public static void resetState(WalkPathExecutor self, WalkPathCandidate candidate) {
        self.pendingQueue.clear();
        self.pendingQueue.addAll(candidate.getSteps());
        self.detailedCount = Math.max(self.resolveCountAlt(candidate) + 1, Math.min(candidate.getSteps().size(), 4));
        WalkPathParkour policy = candidate.getPolicy();
        self.secondaryNestedState = policy.isFallbackEnabled() && self.walkConfig.getSimPlayerState().isEnabled()
            ? WalkPathParkour.copyWithDefaults(
                policy, null, 0.0F, 0, 0, null, false, false, false, 0, null, false, 0,
                false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67104767, null
            )
            : policy;
        self.fallbackEnabled = false;
        self.directNestedState = candidate.getFlight();
        self.secondaryStateValue = null;
    }

    public static WalkPathModels.Sample resolvePositionAlt(WalkPathExecutor self, Vec3 vec) {
        return WalkCandidateWorldSolver.resolvePositionAlt(self, vec);
    }

    public static WalkPathModels.Route resolveTarget(WalkPathExecutor self) {
        return WalkCandidateWorldSolver.resolveRouteSnapshot(self);
    }

    public static boolean isPlayerPhysicsSimulatorResolved(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        return WalkPhysicsStepSolver.isPlayerAboveNearbyNode(self, sim, idx);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void processObjectRef(
        ObjectRef ref1, AlternatePositionEntry entry, ObjectRef ref2, ObjectRef ref3, ObjectRef ref4,
        int idx, WalkPathExecutor executor, int index, boolean flag, Vec3 vec, Integer intVal, WalkPathCandidate candidate
    ) {
        WalkCandidateWorldSolver.processObjectRef(
            ref1, entry, ref2, ref3, ref4, idx, executor, index, flag, vec, intVal, candidate
        );
    }

    public static boolean isCountAlt(WalkPathExecutor self, int idx, String str, Integer intVal) {
        return WalkCandidateWorldSolver.isCountAlt(self, idx, str, intVal);
    }

    public static boolean isPosition(WalkPathExecutor self, Vec3 vec) {
        return WalkCandidateWorldSolver.isStandableAt(self, vec);
    }

    public static boolean hasPosition(WalkPathExecutor self, Vec3 vec, Vec3 vec2) {
        return WalkCandidateWorldSolver.canWalkLine(self, vec, vec2);
    }

    public static boolean isPosition(WalkPathExecutor self, Vec3 vec, Vec3 vec2) {
        return WalkCandidateWorldSolver.hasClearWalkLine(self, vec, vec2);
    }

    @SuppressWarnings("unchecked")
    public static WalkPathModels.StateData resolveWalkConfig(WalkPathExecutor self, WalkSessionContext context) {
        PlayerPhysicsSimulator simSnapshot = context.getSimPlayerState().getPositionPrimary();
        context.getPathWalker().resetTimestamp(System.nanoTime(), false);
        List<String> rawLogs = context.getItemsAlt();
        List<String> copiedLogs = rawLogs != null ? CollectionsKt.toList(rawLogs) : CollectionsKt.emptyList();
        if (rawLogs != null) {
            rawLogs.clear();
        }
        WalkSessionContext nextContext = self.resolveWalkConfigPrimary(context);
        WalkPathExecutor walker = context.getPathWalker();
        nextContext.getPathWalker().processWalkPathExecutor(walker);
        WalkPathModels.StateData stateData = new WalkPathModels.StateData(simSnapshot, nextContext, copiedLogs);
        stateData.setPrimaryItems(walker.secondaryItems);
        stateData.setStateValue(walker.alternateStateValue);
        stateData.setNestedState(walker.internalNestedState);
        walker.internalNestedState = null;
        stateData.setCount(walker.initialCount);
        return stateData;
    }

    public static double getDistance(WalkPathExecutor self, Vec3 vec, PlayerPhysicsSimulator sim) {
        return WalkCandidateWorldSolver.getCeilingHeight(self, vec, sim);
    }

    public static boolean isPlayerPhysicsSimulatorAlternate(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        return WalkPhysicsStepSolver.needsCoastStop(self, sim, idx);
    }

    public static boolean isPlayerPhysicsSimulatorAlt(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, Vec3 vec, int idx, boolean flag
    ) {
        return WalkPhysicsStepSolver.canReachHorizontally(self, sim, vec, idx, flag);
    }

    public static void processTarget(
        WalkPathExecutor self, PrimaryNamedEntry primaryNamedEntry, WalkSessionContext walkSessionContext
    ) {
        boolean[] cornerMask = walkSessionContext.getWalkRouteComponent().computeCornerCutMask();
        WalkSessionContext initialContext = self.resolveWalkConfigPrimary(walkSessionContext);
        try {
            runPlannerIterations(self, primaryNamedEntry, initialContext, cornerMask);
        } catch (WalkPathModels.Holder ex) {
            NebulaClient.LOGGER.trace("Walk solver holder control signal", ex);
        } catch (Exception ex) {
            primaryNamedEntry.setText(ex.toString());
        } finally {
            primaryNamedEntry.setNone(null);
            primaryNamedEntry.setSecondaryEnabled(true);
        }
    }

    @SuppressWarnings("unchecked")
    private static void runPlannerIterations(
        WalkPathExecutor self,
        PrimaryNamedEntry planner,
        WalkSessionContext startContext,
        boolean[] cornerMask
    ) {
        WalkSessionContext currentContext = startContext;
        List<?> items = CollectionsKt.emptyList();
        List<?> primaryItems = CollectionsKt.emptyList();
        Integer jumpIndex = null;
        while (!planner.isPrimaryEnabled()) {
            planner.applyCount(200);
            if (planner.isPrimaryEnabled()) {
                return;
            }
            WalkPathModels.FallbackStateData state = new WalkPathFirstLine(
                self, planner, currentContext, items, cornerMask, primaryItems, jumpIndex
            ).getState();
            if (state.isEnabled()) {
                return;
            }
            currentContext = self.resolveWalkConfigPrimary(state.getWalkConfig());
            items = state.getItems();
            primaryItems = state.getPrimaryItems();
            jumpIndex = state.getIndex();
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static WalkPathCandidate resolveTarget(
        AlternatePositionEntry entry, boolean flag, Double doubleVal, WalkPathExecutor executor,
        int idx, int index, ObjectRef objectRef, WalkPathParkour parkour, BooleanRef booleanRef, WalkPathParkour parkour2
    ) {
        return WalkCandidateWorldSolver.resolveTarget(
            entry, flag, doubleVal, executor, idx, index, objectRef, parkour, booleanRef, parkour2
        );
    }

    public static int resolveCountAlt(WalkPathExecutor self, WalkPathCandidate candidate) {
        return WalkCandidateWorldSolver.resolveCountAlt(self, candidate);
    }

    public static void processTargetAlternate(WalkPathExecutor self) {
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        int pathIndex = self.walkConfig.getWalkProgress().getPathIndex();
        boolean canShortcut = self.isPlayerPhysicsSimulatorPrimary(sim)
            && pathIndex < CollectionsKt.getLastIndex(self.walkConfig.getItems())
            && !self.walkConfig.getComponent().hasSettingsNow();
        if (!canShortcut) {
            return;
        }
        int maxLookahead = Math.min(CollectionsKt.getLastIndex(self.walkConfig.getItems()), pathIndex + 64);
        if (self.resolvedCount != pathIndex || self.cachedCount <= pathIndex || self.cachedCount > maxLookahead) {
            self.resolvedCount = pathIndex;
            self.cachedCount = maxLookahead;
        }
        IntRef sweepCount = new IntRef();
        BooleanRef timedOut = new BooleanRef();
        long deadline = System.nanoTime() + self.resolveTimestamp() / 4L;
        int endIndex = self.secondaryClientClass.findSprintChainEnd(
            pathIndex,
            true,
            self.primaryClientClass.getSupport() != null,
            self.cachedCount,
            (number, vec) -> WalkPathExecutor.isBooleanRef(
                timedOut, sweepCount, deadline, sim, self, KotlinReflectBridge.unboxInt(number), (Vec3) vec
            )
        );
        if (endIndex != pathIndex) {
            self.secondaryClientClass = PredictiveRoute.withAnchorDefault(
                self.secondaryClientClass, sim.getPosition(), endIndex, null, 4, null
            );
            self.alternateClientClass = PathLookController.copyWithDefaults(
                self.alternateClientClass, self.secondaryClientClass, null, null, null, 14, null
            );
            self.walkConfig.getWalkProgress().setPathIndex(endIndex);
            self.pendingQueue.clear();
            self.primaryStateValue = null;
            self.walkConfig.recordText(
                "SWIM_SHORTCUT from=" + pathIndex + " to=" + endIndex
                    + " position=" + sim.getPosition()
                    + " target=" + self.secondaryClientClass.waypointAt(endIndex)
                    + " sweeps=" + sweepCount.element
            );
        }
    }

    public static String resolveText(
        WalkPathCandidate candidate, AlternatePositionEntry probeEntry, Vec3 vec, Integer intVal, AlternatePositionEntry entry2
    ) {
        return WalkCandidateWorldSolver.resolveText(candidate, probeEntry, vec, intVal, entry2);
    }

    public static boolean isWalkPathExecutorAlt(WalkPathExecutor executor, WalkPathCandidate candidate) {
        return WalkCandidateWorldSolver.isWalkPathExecutorAlt(executor, candidate);
    }

    public static boolean isPosition(WalkPathExecutor self, Vec3 vec, int idx, int nextIndex) {
        return WalkCandidateWorldSolver.isNearDryWaypoint(self, vec, idx, nextIndex);
    }

    public static double getDistancePrimary(WalkPathExecutor self, Vec3 vec, PlayerPhysicsSimulator sim) {
        return WalkCandidateWorldSolver.getClearanceTop(self, vec, sim);
    }

    public static boolean isState(
        AlternatePositionEntry entry, int idx, WalkPathExecutor executor, int nextIndex,
        boolean flag, WalkPathCandidate candidate, WalkPathCandidate candidate2
    ) {
        return WalkCandidateWorldSolver.isBetterCandidate(entry, idx, executor, nextIndex, flag, candidate, candidate2);
    }

    public static WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulator(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx, Vec3 vec, boolean flag
    ) {
        return WalkPhysicsStepSolver.resolveFallLanding(self, sim, idx, vec, flag);
    }

    public static boolean isPlayerPhysicsSimulator(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, Vec3 vec, boolean flag, boolean enabled
    ) {
        return WalkPhysicsStepSolver.isAirborneDropNonSturdy(self, sim, vec, flag, enabled);
    }

    @SuppressWarnings("rawtypes")
    public static Pair computePair(
        WalkPathExecutor self, PlayerPhysicsSimulator sim,
        WalkPathModels.SecondaryPositionEntry landing, boolean flag, int idx, int index
    ) {
        return WalkPhysicsStepSolver.computeMoveImpulsePair(self, sim, landing, flag, idx, index);
    }

    public static WalkPathModels.AlternateStateData resolvePlayerPhysicsSimulatorExtra(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx, double doubleVal, boolean flag
    ) {
        return WalkPhysicsStepSolver.resolveVerticalArc(self, sim, idx, doubleVal, flag);
    }

    @SuppressWarnings("rawtypes")
    public static boolean isItemsPrimary(List list, int idx) {
        for (Object item : list) {
            RouteJump routeJump = (RouteJump) item;
            if (routeJump.getLanding() == idx || routeJump.getLaunch() == idx) {
                return true;
            }
        }
        return false;
    }

    public static RouteJump resolveCountFallback(WalkPathExecutor self, int idx) {
        RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
        if (routeJump == null || routeJump.getLaunch() != idx || !self.isState(routeJump)) {
            return null;
        }
        Vec3 segDir = self.secondaryClientClass.horizontalSegmentDirection(idx);
        double segLen = segDir != null ? segDir.length() : 0.0;
        return segLen < 4.5 ? routeJump : null;
    }

    public static boolean isState(WalkPathExecutor self, WalkPathPlanStep step1, WalkPathPlanStep step2) {
        return WalkCandidateWorldSolver.arePlanStepsEquivalent(self, step1, step2);
    }

    public static boolean isPlayerPhysicsSimulatorFallback(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        return WalkPhysicsStepSolver.isAtWaypoint(self, sim, idx);
    }

    public static void processEnabled(WalkPathExecutor self, boolean delayDeadline, PlayerPhysicsSimulator sim) {
        if (self.resolvedEnabled || self.extendedNestedState != null || !self.isStateFallback()) {
            return;
        }
        WalkSessionContext plannerContext = new WalkSessionContext(
            sim.getPositionPrimary(),
            self.walkConfig.getComponent(),
            self.walkConfig.getWalkRoute(),
            WalkProgress.copyWithDefaults(self.walkConfig.getWalkProgress(), 0, 0, null, 0L, 15, null),
            self
        );
        PrimaryNamedEntry plannerEntry = new PrimaryNamedEntry(
            self.walkConfig.getWalkRouteComponent(),
            self.secondaryClientClass,
            new WalkPathModels.PlanKey(self.walkConfig.getComponent()),
            self.enabled,
            self.nestedState,
            PathfindingMapCache.INSTANCE.getActiveLastTimestamp(),
            delayDeadline ? System.nanoTime() + 400_000_000L : 0L
        );
        self.extendedNestedState = plannerEntry;
        WalkPathExecutor.WalkPlannerExecutor.INSTANCE.resolveFuture(
            () -> WalkPathExecutor.resolveWalkPathExecutor(self, plannerEntry, plannerContext)
        );
    }

    public static ParkourJump resolveCountPrimary(WalkPathExecutor self, int idx) {
        if (idx >= CollectionsKt.getLastIndex(self.walkConfig.getItems())) {
            return null;
        }
        RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx + 1);
        if (routeJump == null || routeJump.getLaunch() != idx) {
            return null;
        }
        ParkourJump jump = routeJump.getJump();
        KeyNode launchNode = (KeyNode) self.walkConfig.getItems().get(idx);
        boolean validRunway = jump.getRunway() >= 0.25
            && !launchNode.isClimbable()
            && (self.isStatePrimary(routeJump) || jump.getHops() > 0);
        return validRunway ? jump : null;
    }

    @SuppressWarnings("unchecked")
    public static Vec3 resolvePosition(WalkPathExecutor self, int idx) {
        Vec3 lookTarget = self.secondaryPosition;
        if (lookTarget == null) {
            return null;
        }
        if (self.lookupMap.isEmpty()) {
            return lookTarget;
        }
        List<?> items = self.walkConfig.getItems();
        int clamped = RangesKt.coerceIn(idx, (ClosedRange<Integer>) (ClosedRange<?>) CollectionsKt.getIndices(items));
        WalkPathModels.Contract key = self.createKeyNode((KeyNode) items.get(clamped));
        return self.lookupMap.get(key) == null ? lookTarget : null;
    }

    public static MovementInputDriver.TickRotation resolveMovementDriver(
        WalkPathExecutor self, MovementInputDriver driver, PlayerPhysicsSimulator sim, int idx,
        PathLookController controller, boolean flag, Float floatVal, boolean enabled, Vec3 vec,
        Float factor, int index, Vec3 vec2
    ) {
        MovementInputDriver.Intent intent = self.resolveMovementDriverPrimary(
            driver, sim, idx, controller, flag, floatVal, enabled, vec, factor, index, vec2
        );
        return driver.resolvePlayerPhysicsSimulator(
            sim, self.walkConfig.getComponent(), self.secondaryClientClass.waypointAt(idx), vec2, self.enabled, intent
        );
    }

    public static boolean isBooleanRef(
        BooleanRef timedOut, IntRef sweepCount, long deadlineNanos,
        PlayerPhysicsSimulator sim, WalkPathExecutor executor, int idx, Vec3 target
    ) {
        if (timedOut.element || sweepCount.element >= 8 || System.nanoTime() >= deadlineNanos) {
            return false;
        }
        boolean walkable = false;
        if (sim.getPosition().distanceToSqr(target) <= 1024.0) {
            sweepCount.element++;
            walkable = NativePathfinderBridge.INSTANCE.hasDirectLineOfWalk(sim.getPosition(), target);
            timedOut.element = System.nanoTime() >= deadlineNanos;
        }
        executor.cachedCount = timedOut.element ? idx : idx - 1;
        return walkable;
    }

    @SuppressWarnings("rawtypes")
    public static List resolveItems(WalkPathExecutor self, PlayerPhysicsSimulator sim, ParkourJump jump) {
        return WalkPhysicsStepSolver.resolveHopTicks(self, sim, jump);
    }

    public static void processTargetAlt(
        WalkPathExecutor self, WalkPathExecutor.CameraState cameraState, boolean applyTargetReset
    ) {
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        boolean eligible = !sim.isStatePrimary()
            && !sim.isPendingEnabled()
            && !self.walkConfig.getComponent().getWalk().isNoRotations()
            && cameraState.getRotation().getSecondaryNestedState().isFactor(
                sim.getFactorAlt(), sim.getPrimaryFactor(), MovementInputDriver.COMPANION.getFactorPrimary()
            );
        if (!eligible) {
            return;
        }
        MovementInputDriver driver = cameraState.getRotation().getMovementDriver();
        driver.processTargetPrimary();
        if (applyTargetReset) {
            driver.processTarget();
        }
        self.movementDriver = driver;
        self.alternateClientClass = PathLookController.copyWithDefaults(
            cameraState.getAttention(), self.secondaryClientClass, self.walkConfig.getItems(), sim, null, 8, null
        );
        self.alternateNestedState = self.alternateClientClass.getActiveFlight();
    }

    public static boolean isPlayerPhysicsSimulatorCached(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        return WalkPhysicsStepSolver.hasDropTargetInRange(self, sim, idx);
    }

    public static boolean isStateSecondary(WalkPathExecutor self, RouteJump routeJump) {
        RouteJump current = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(routeJump.getLaunch());
        for (int depth = 0; depth < 3; depth++) {
            if (current == null) {
                return false;
            }
            if (self.getCount(current) != 0) {
                return self.isCountAlt(current.getLanding(), "no jump across the one after it", 0);
            }
            current = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(current.getLaunch());
        }
        return false;
    }

    public static WalkPathExecutor.Controls valueWithDefaults(
        WalkPathExecutor executor, PlayerPhysicsSimulator sim, int idx, WalkPathParkour parkour,
        Vec3 vec, WalkPathExecutor.Controls controls, float floatVal, int defaultMask, Object obj
    ) {
        Vec3 resolvedTarget = vec;
        if ((defaultMask & 8) != 0) {
            double lookDist = Math.max(2.0, sim.getSecondaryPosition().length() * 8.0);
            resolvedTarget = parkour.isPrimaryEnabled()
                ? executor.secondaryClientClass.waypointAt(idx)
                : executor.secondaryClientClass.computeDirectLookahead(sim.getPosition(), idx, lookDist);
        }
        WalkPathExecutor.Controls prevControls = (defaultMask & 16) != 0 ? executor.stateValue : controls;
        float yaw = (defaultMask & 32) != 0 ? executor.movementDriver.getNestedState().getYaw() : floatVal;
        return executor.resolvePlayerPhysicsSimulatorAlt(sim, idx, parkour, resolvedTarget, prevControls, yaw);
    }

    public static boolean hasCountPrimary(WalkPathExecutor self, int idx) {
        if (self.resolvePosition(idx) == null) {
            return false;
        }
        RouteJump routeJump = self.resolveCountSecondary(idx);
        return routeJump == null || self.getCount(routeJump) == 3;
    }

    public static WalkPathModels.SecondaryPositionEntry resolveLandingStep(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx, WalkPathModels.AlternateStateData arc, boolean sprint
    ) {
        return self.resolvePlayerPhysicsSimulatorAlt(sim, idx, arc, sprint);
    }

    public static WalkPathModels.PositionEntry computeFactor(
        float yaw, WalkPathExecutor self, PlayerPhysicsSimulator sim, double targetAngle
    ) {
        return WalkPathExecutor.computeFactor(yaw, self, sim, targetAngle);
    }

    public static boolean wouldFallOffEdge(
        WalkPathExecutor self, PlayerPhysicsSimulator sim, WalkPathExecutor.Controls controls
    ) {
        return self.isPlayerPhysicsSimulatorExtra(sim, controls);
    }

    public static void stepPhysics(WalkPathExecutor self, PlayerPhysicsSimulator sim) {
        self.processPlayerPhysicsSimulator(sim);
    }

    public static int advanceNodeIndex(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        return self.resolveCount(sim, idx);
    }

    public static boolean isOnTrackAt(WalkPathExecutor self, PlayerPhysicsSimulator sim, int idx) {
        return self.isPlayerPhysicsSimulatorAlt(sim, idx);
    }

    @SuppressWarnings("rawtypes")
    public static Pair computeJumpProgress(WalkPathExecutor self, PlayerPhysicsSimulator sim, ParkourJump jump) {
        return self.computePair(sim, jump);
    }

    public static RouteJump findActiveJumpAt(WalkPathExecutor self, int idx) {
        return self.resolveCountSecondary(idx);
    }

    public static String formatJumpMode(WalkPathExecutor self, int mode) {
        return self.resolveLine(mode);
    }

    public static boolean hasCandidateState(AlternatePositionEntry entry, Vec3 vec, WalkPathCandidate candidate) {
        return WalkPathExecutor.hasState(entry, vec, candidate);
    }

    public static boolean hasCandidateIndex(
        Integer targetIdx, AlternatePositionEntry entry, Vec3 vec, WalkPathCandidate candidate
    ) {
        return WalkPathExecutor.hasIndex(targetIdx, entry, vec, candidate);
    }

    public static WalkPathCandidate evaluateCandidate(
        WalkPathExecutor self, AlternatePositionEntry entry, Double budget
    ) {
        return self.resolveTarget(entry, budget);
    }
}
