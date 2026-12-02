package zip.nebula.client.util.pathfinding.walk;

import java.util.Collection;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
import zip.nebula.client.util.pathfinding.walk.solver.WalkForecastStateHelper;
import zip.nebula.client.util.pathfinding.walk.solver.WalkParkourRunUpHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.LookPoint;

/** Extracted helper routines and solver bridges for {@link WalkPathExecutor}. */
public final class WalkPathExecutorHelpers {
    private WalkPathExecutorHelpers() {}

    public static boolean hasCountSecondary(WalkPathExecutor self, int idx) {
        return WalkParkourRunUpHelper.hasCountSecondary(self, idx);
    }

    public static void processPlayerPhysicsSimulator(
        WalkPathExecutor self,
        PlayerPhysicsSimulator playerPhysicsSimulator,
        RouteJump routeJump,
        int idx
    ) {
        WalkParkourRunUpHelper.processRunUp(self, playerPhysicsSimulator, routeJump, idx);
    }

    public static boolean isCountPrimary(WalkPathExecutor self, int idx) {
        return WalkParkourRunUpHelper.isCountPrimary(self, idx);
    }

    public static void processTargetPrimary(WalkPathExecutor self) {
        WalkForecastStateHelper.processTargetPrimary(self);
    }

    public static WalkPathModels.Act resolveTargetAlt(WalkPathExecutor self, WalkPathParkour parkour, int idx) {
        return WalkForecastStateHelper.resolveTargetAlt(self, parkour, idx);
    }

    public static void processTargetSecondary(WalkPathExecutor self) {
        WalkForecastStateHelper.processTargetSecondary(self);
    }

    public static void processPlayerPhysicsSimulator(
        WalkPathExecutor self,
        PlayerPhysicsSimulator playerPhysicsSimulator,
        int idx
    ) {
        WalkParkourRunUpHelper.placeHopRunUp(self, playerPhysicsSimulator, idx);
    }

    public static WalkPathModels.SecondaryMode resolveTargetPrimary(WalkPathExecutor self) {
        return WalkForecastStateHelper.resolveTargetPrimary(self);
    }

    public static Vec3 resolvePositionPrimary(WalkPathExecutor self, int idx) {
        return WalkForecastStateHelper.resolvePositionPrimary(self, idx);
    }

    public static void processTarget(WalkPathExecutor self, WalkPathPlanStep planStep) {
        WalkForecastStateHelper.processTarget(self, planStep);
    }

    public static Float resolveFactor(WalkPathExecutor self, int idx, int index, int nextIndex) {
        return WalkParkourRunUpHelper.resolveFactor(self, idx, index, nextIndex);
    }

    public static boolean hasPlayerPhysicsSimulator(
        WalkPathExecutor self,
        PlayerPhysicsSimulator playerPhysicsSimulator
    ) {
        return WalkForecastStateHelper.hasPlayerPhysicsSimulator(self, playerPhysicsSimulator);
    }

    public static WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorAlt(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx,
        boolean allowContinue
    ) {
        WalkPathExecutor.Controls continued = tryContinuePreviousParkour(self, sim, idx, allowContinue);
        if (continued != null) {
            return continued;
        }
        WalkPathExecutor.Controls climbHold = tryHoldClimbableLaunch(self, sim, idx);
        if (climbHold != null) {
            return climbHold;
        }
        self.primaryText = "coast";
        boolean shouldSneak = (!sim.isStatePrimary()
            && self.isPlayerPhysicsSimulatorSecondary(sim, idx)
            && !self.isPlayerPhysicsSimulatorPrimaryAlt(sim, idx))
            || self.isPlayerPhysicsSimulatorAlternate(sim, idx);
        boolean shouldSprint = !sim.isEnabled() && self.stateValue.isSprint();
        return new WalkPathExecutor.Controls(0, 0, false, shouldSneak, shouldSprint, false, 39, null);
    }

    private static WalkPathExecutor.Controls tryContinuePreviousParkour(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx,
        boolean allowContinue
    ) {
        boolean canTry = allowContinue
            && !sim.isStatePrimary()
            && self.secondaryNestedState.getStateValue() != WalkPathModels.PrimaryMode.SWIM
            && self.secondaryNestedState.resolveCount(0) != WalkPathModels.PrimaryMode.BRAKE;
        if (!canTry) {
            return null;
        }
        WalkPathExecutor.Controls base = self.resolvePlayerPhysicsSimulator(
            sim, idx, self.secondaryNestedState, 0, self.stateValue, self.value
        );
        WalkPathExecutor.Controls controls = WalkPathExecutor.Controls
            .copyWithDefaults(base, 0, 0, false, false, false, false, 59, null)
            .resolvePlayerPhysicsSimulatorPrimary(sim);
        if (self.isPlayerPhysicsSimulatorAlt(sim, idx, self.movementDriver.getPrimaryNestedState().getYaw())) {
            controls = WalkPathExecutor.Controls.copyWithDefaults(
                controls, 0, 0, false, false, false, false, 44, null
            );
        }
        PlayerPhysicsSimulator probe = sim.getPositionPrimary();
        controls.applyPlayerPhysicsSimulator(probe);
        self.processPlayerPhysicsSimulator(probe);
        if (!self.isPlayerPhysicsSimulatorAlt(probe, idx)) {
            return null;
        }
        self.primaryText = "continued " + self.secondaryNestedState;
        return controls;
    }

    private static WalkPathExecutor.Controls tryHoldClimbableLaunch(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx
    ) {
        if (!sim.isStateAlternate() || sim.isStatePrimary()) {
            return null;
        }
        RouteJump routeJump = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(idx);
        boolean launchClimbable = routeJump != null
            && ((KeyNode) self.walkConfig.getItems().get(routeJump.getLaunch())).isClimbable();
        if (!launchClimbable) {
            return null;
        }
        self.primaryText = "hang on";
        return self.resolvePlayerPhysicsSimulator(
            sim, idx, createDefaultParkour(), 0, self.stateValue, self.value
        ).resolvePlayerPhysicsSimulatorPrimary(sim);
    }

    public static boolean isEnabled(WalkPathExecutor self, boolean recordSample) {
        self.processTarget();
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        WalkProgress progress = self.walkConfig.getWalkProgress();
        int oldIndex = progress.getPathIndex();
        self.processPlayerPhysicsSimulatorPrimary(sim, oldIndex);
        progress.setPathIndex(self.resolveCount(sim, oldIndex));
        if (progress.getPathIndex() != oldIndex) {
            recordNodeAdvance(self, sim, oldIndex, progress.getPathIndex());
        }
        advanceLookPointsToPathIndex(self, progress);
        if (recordSample) {
            self.primaryPendingQueue.addLast(
                new WalkPathModels.Sample(sim.getPosition(), progress.getPathIndex(), self.walkConfig.getWalkRouteComponent())
            );
            if (self.primaryPendingQueue.size() > 10) {
                self.primaryPendingQueue.removeFirst();
            }
            self.compactCount++;
        }
        return oldIndex != progress.getPathIndex();
    }

    private static void recordNodeAdvance(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int oldIndex,
        int newIndex
    ) {
        KeyNode current = (KeyNode) CollectionsKt.getOrNull(self.walkConfig.getItems(), oldIndex);
        KeyNode next = (KeyNode) CollectionsKt.getOrNull(self.walkConfig.getItems(), oldIndex + 1);
        KeyNode newTarget = (KeyNode) CollectionsKt.getOrNull(self.walkConfig.getItems(), newIndex);
        KeyNode last = (KeyNode) CollectionsKt.lastOrNull(self.walkConfig.getItems());
        self.walkConfig.recordText(
            "NODE_ADVANCE old=" + oldIndex
                + " new=" + newIndex
                + " pos=" + sim.getPosition()
                + " current=" + nodePositionOrNull(current)
                + " next=" + nodePositionOrNull(next)
                + " newTarget=" + nodePositionOrNull(newTarget)
                + " final=" + nodePositionOrNull(last)
                + " inFluid=" + sim.isStatePrimary()
                + " touching=" + sim.getActiveEnabledComponent()
                + " onGround=" + sim.isEnabled()
        );
    }

    private static Vec3 nodePositionOrNull(KeyNode node) {
        return node != null ? node.createPosition() : null;
    }

    private static void advanceLookPointsToPathIndex(WalkPathExecutor self, WalkProgress progress) {
        int lastLookIndex = CollectionsKt.getLastIndex(self.walkConfig.getItemsNow());
        while (progress.getLookIndex() < lastLookIndex) {
            LookPoint point = (LookPoint) self.walkConfig.getItemsNow().get(progress.getLookIndex());
            if (point.getKeynodeIndex() >= progress.getPathIndex()) {
                break;
            }
            progress.setLookIndex(progress.getLookIndex() + 1);
        }
    }

    public static void applyEnabled(WalkPathExecutor self, boolean fullReset) {
        self.primaryPosition = null;
        if (fullReset) {
            self.secondaryNestedState = createDefaultParkour();
            self.fallbackEnabled = false;
        }
        self.pendingQueue.clear();
        if (fullReset) {
            self.alternateNestedState = null;
        } else if (self.alternateNestedState != null && self.alternateNestedState.getTakeoff() != null) {
            self.alternateNestedState = null;
        }
        self.primaryStateValue = null;
        self.directEnabled = false;
        self.cachedCount = -1;
        self.resolvedCount = -1;
        self.secondaryStateValue = null;
        self.detailedCount = 0;
        WalkPathExecutor.invokeWithDefaultsAlt(self, null, 1, null);
        if (fullReset) {
            self.alternateClientClass.reset();
            PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
            self.movementDriver.processFactor(sim.getFactorAlt(), sim.getPrimaryFactor());
        }
        self.fallbackCount = 0;
        self.directCount = 0;
        self.extendedDistance = Double.POSITIVE_INFINITY;
        self.items = CollectionsKt.emptyList();
    }

    @SuppressWarnings("unchecked")
    public static void processWalkPathExecutorPrimary(WalkPathExecutor self, WalkPathExecutor source) {
        copyCoreExecutorFields(self, source);
        copyTrackingAndRunUpFields(self, source);
    }

    @SuppressWarnings("unchecked")
    private static void copyCoreExecutorFields(WalkPathExecutor self, WalkPathExecutor source) {
        self.movementDriver = source.movementDriver.getMovementDriver();
        self.stateValue = source.stateValue;
        self.lookupMap = source.lookupMap;
        self.clientClass = source.clientClass;
        self.clientInterface = source.clientInterface;
        self.alternateEnabled = source.alternateEnabled;
        self.primaryClientClass = source.primaryClientClass;
        self.secondaryClientClass = source.secondaryClientClass;
        self.alternateClientClass = PathLookController.copyWithDefaults(
            source.alternateClientClass, null, null, null, null, 15, null
        );
        self.primaryNestedState = source.primaryNestedState;
        self.secondaryNestedState = source.secondaryNestedState;
        self.fallbackEnabled = source.fallbackEnabled;
        self.pendingQueue.clear();
        self.pendingQueue.addAll((Collection<?>) source.pendingQueue);
        self.alternateNestedState = source.alternateNestedState;
        self.items = source.items;
        self.fallbackNestedState = source.fallbackNestedState;
        self.primaryStateValue = source.primaryStateValue;
    }

    private static void copyTrackingAndRunUpFields(WalkPathExecutor self, WalkPathExecutor source) {
        self.primaryDistance = source.primaryDistance;
        self.secondaryDistance = source.secondaryDistance;
        self.alternateDistance = source.alternateDistance;
        self.fallbackDistance = source.fallbackDistance;
        self.extendedDistance = source.extendedDistance;
        self.fallbackCount = source.fallbackCount;
        self.extendedCount = source.extendedCount;
        self.internalCount = source.internalCount;
        self.directCount = source.directCount;
        self.extendedEnabled = source.extendedEnabled;
        self.value = source.value;
        self.primaryValue = source.primaryValue;
        self.secondaryValue = source.secondaryValue;
        self.internalEnabled = source.internalEnabled;
        self.directEnabled = source.directEnabled;
        self.secondaryPosition = source.secondaryPosition;
        self.cachedCount = source.cachedCount;
        self.resolvedCount = source.resolvedCount;
        self.checkedCount = source.checkedCount;
        self.filteredCount = source.filteredCount;
        self.triple = source.triple;
        self.cachedEnabled = source.cachedEnabled;
        self.detailedCount = source.detailedCount;
        WalkPathModels.PrimaryPositionEntry runUp = source.secondaryStateValue;
        self.secondaryStateValue = runUp != null
            ? new WalkPathModels.PrimaryPositionEntry(
                runUp.getClientClass(),
                runUp.getCount(),
                runUp.getPosition(),
                runUp.getPrimaryCount(),
                runUp.isEnabled(),
                runUp.getDistance(),
                runUp.isPrimaryEnabled()
            )
            : null;
        self.pendingCount = source.pendingCount;
        self.currentCount = source.currentCount;
        self.activeCount = source.activeCount;
        self.nextCount = source.nextCount;
        self.previousCount = source.previousCount;
    }

    public static void resetText(WalkPathExecutor self, String reason) {
        PrimaryNamedEntry planner = self.extendedNestedState;
        if (planner == null) {
            return;
        }
        self.extendedNestedState = null;
        planner.processTarget();
        self.internalTimestamp += planner.getAlternateTimestamp();
        for (Object item : planner.getItemsPrimary()) {
            self.walkConfig.recordText((String) item);
        }
        if (reason != null) {
            long busyMs = planner.getAlternateTimestamp() / 1_000_000L;
            long totalMs = self.internalTimestamp / 1_000_000L;
            String plannerNote = planner.getText() != null ? ", planner: " + planner.getText() : "";
            self.walkConfig.recordText(
                "PLAN_DROP " + reason + " with " + planner.getCount()
                    + " planned ticks left, planner busy " + busyMs
                    + " ms (" + totalMs + " ms this walk)" + plannerNote
            );
        }
    }

    public static void processTarget(WalkPathExecutor self) {
        SpatialTarget target = self.walkConfig.getPathOptions();
        ClientLevel level = MinecraftAccessor.getLevel();
        BlockPos targetBlock = target instanceof BlockPathTarget blockTarget ? blockTarget.getBlockPos() : null;
        boolean loaded = targetBlock == null || level.isLoaded(targetBlock);
        PredictiveGoal goal = resolvePredictiveGoal(self, target, level, loaded);
        boolean supportCompatible = self.primaryClientClass.getSupport() == null
            || Objects.equals(goal.getSupport(), self.primaryClientClass.getSupport());
        boolean waterCompatible = self.primaryClientClass.getWater() == null
            || Objects.equals(goal.getWater(), self.primaryClientClass.getWater());
        self.alternateEnabled = !loaded
            || !Objects.equals(self.clientInterface, target)
            || (supportCompatible && waterCompatible);
        if (!self.alternateEnabled) {
            self.secondaryEnabled = true;
            return;
        }
        boolean routeChanged = self.clientClass != self.walkConfig.getWalkRouteComponent()
            || !Objects.equals(self.clientInterface, target)
            || !Objects.equals(goal, self.primaryClientClass);
        if (routeChanged) {
            rebuildRouteAndLookController(self, target, goal);
        }
    }

    private static PredictiveGoal resolvePredictiveGoal(
        WalkPathExecutor self,
        SpatialTarget target,
        ClientLevel level,
        boolean loaded
    ) {
        Vec3 lastPos = ((KeyNode) CollectionsKt.last(self.walkConfig.getItems())).createPosition();
        if (loaded) {
            return PredictiveGoal.COMPANION.resolveTarget(target, lastPos, level);
        }
        if (Objects.equals(self.clientInterface, target)) {
            return self.primaryClientClass;
        }
        return new PredictiveGoal(lastPos);
    }

    private static void rebuildRouteAndLookController(
        WalkPathExecutor self,
        SpatialTarget target,
        PredictiveGoal goal
    ) {
        boolean sameTarget = Objects.equals(self.clientInterface, target);
        self.clientClass = self.walkConfig.getWalkRouteComponent();
        self.clientInterface = target;
        self.primaryClientClass = goal;
        PredictiveRoute spliced = sameTarget
            ? self.secondaryClientClass.splicePrefixWith(
                self.walkConfig.getItems(),
                self.primaryClientClass.getPosition(),
                self.walkConfig.getWalkRouteComponent().getPath(),
                self.walkConfig.getWalkProgress().getPathIndex()
            )
            : null;
        self.secondaryClientClass = spliced != null
            ? spliced
            : new PredictiveRoute(
                self.walkConfig.getItems(),
                self.resolvePosition(),
                self.primaryClientClass.getPosition(),
                self.walkConfig.getWalkRouteComponent().getPath()
            );
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        self.walkConfig.recordText(
            "ROUTE_REBUILD index=" + self.walkConfig.getWalkProgress().getPathIndex()
                + "/" + CollectionsKt.getLastIndex(self.walkConfig.getItems())
                + " keptOrigin=" + (spliced != null)
                + " pos=" + sim.getPosition()
        );
        self.alternateClientClass = sim.isStatePrimary()
            ? new PathLookController(self.walkConfig.getItems(), self.secondaryClientClass, self.resolveItemSet())
            : self.alternateClientClass.transferToPath(
                self.secondaryClientClass, self.walkConfig.getItems(), sim, self.resolveItemSet()
            );
        self.applyEnabled(false);
    }

    public static boolean isStatePrimary(WalkPathExecutor self) {
        if (self.resolvedEnabled || self.normalizedEnabled) {
            return false;
        }
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        PrimaryNamedEntry planner = self.extendedNestedState;
        if (planner == null) {
            if (!startInitialWalkAheadPlanner(self, sim)) {
                return false;
            }
        } else if (isPlannerReadyToRelease(self, planner)) {
            self.normalizedEnabled = true;
            return false;
        }
        self.targetCount--;
        self.primaryText = "planning the walk ahead";
        self.finalCount = 0;
        self.stateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        self.stateValue.applyPlayerPhysicsSimulator(sim);
        self.processPlayerPhysicsSimulator(sim);
        WalkPathExecutor.invokeWithDefaultsAlt(self, sim, null, 2, null);
        self.primaryPosition = sim.getPosition();
        return true;
    }

    private static boolean startInitialWalkAheadPlanner(WalkPathExecutor self, PlayerPhysicsSimulator sim) {
        if (self.normalizedEnabled || self.boundedEnabled) {
            return false;
        }
        self.normalizedEnabled = true;
        self.boundedEnabled = true;
        boolean stillOnGround = sim.isEnabled()
            && !sim.isStatePrimary()
            && !sim.isStateAlternate()
            && sim.getSecondaryPosition().horizontalDistanceSqr() < 1.0E-8;
        boolean canPlan = stillOnGround
            && !self.walkConfig.getWalkRouteComponent().getJumps().isEmpty()
            && self.nestedState == null
            && (self.enabled || self.walkConfig.getComponent().getWalk().isNoRotations());
        if (!canPlan) {
            return false;
        }
        PlayerPhysicsSimulator probe = sim.getPositionPrimary();
        WalkPathExecutor.Controls idle = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        idle.applyPlayerPhysicsSimulator(probe);
        self.targetCount = 0;
        while (!probe.isStateDirect() && self.targetCount < 20) {
            idle.applyPlayerPhysicsSimulator(probe);
            probe.processTargetExtended();
            self.targetCount++;
        }
        self.processEnabled(true, probe);
        if (self.extendedNestedState == null) {
            return false;
        }
        self.normalizedEnabled = false;
        return true;
    }

    private static boolean isPlannerReadyToRelease(WalkPathExecutor self, PrimaryNamedEntry planner) {
        if (self.targetCount > 0) {
            return false;
        }
        return planner.getCount() > 0
            || planner.isSecondaryEnabled()
            || planner.isPrimaryEnabled()
            || System.nanoTime() > planner.getPrimaryTimestamp() + 150_000_000L;
    }

    public static WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulator(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int idx,
        boolean jumping,
        Double minBaseY,
        boolean sprintAllowed
    ) {
        double baseY;
        if (jumping) {
            baseY = sim.getDistanceAlternate();
        } else if (minBaseY != null) {
            baseY = minBaseY;
        } else {
            return null;
        }
        int lastIndex = CollectionsKt.getLastIndex(self.walkConfig.getItems());
        int clamped = RangesKt.coerceAtMost(idx, lastIndex);
        boolean stepUpNext = self.secondaryClientClass.waypointAt(clamped).y <= baseY + 0.5
            && clamped < lastIndex
            && self.secondaryClientClass.waypointAt(clamped + 1).y > baseY + 0.5;
        int startIndex = stepUpNext ? clamped + 1 : clamped;
        int minIndex = Math.max(clamped - 1, 0);
        for (int candidate = startIndex; candidate >= minIndex; candidate--) {
            KeyNode node = (KeyNode) self.walkConfig.getItems().get(candidate);
            double waypointY = self.secondaryClientClass.waypointAt(candidate).y;
            if (node.isLiquidlike() || node.isClimbable() || waypointY < baseY - 0.5) {
                return null;
            }
            WalkPathModels.AlternateStateData arc = self.resolvePlayerPhysicsSimulatorExtra(
                sim, candidate, waypointY, jumping
            );
            if (arc != null) {
                return candidate == startIndex
                    ? self.resolvePlayerPhysicsSimulatorAlt(sim, candidate, arc, jumping, sprintAllowed)
                    : self.resolvePlayerPhysicsSimulatorAlt(sim, candidate, arc, sprintAllowed);
            }
        }
        return null;
    }

    public static WalkPathParkour createDefaultParkour() {
        return new WalkPathParkour(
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
        );
    }

    public static boolean isStateSecondary(WalkPathExecutor self) {
        return self.isStateSecondary();
    }

    public static boolean isStateExtended(WalkPathExecutor self) {
        return self.isStateExtended();
    }

    public static void stepPhysics(WalkPathExecutor self, PlayerPhysicsSimulator sim) {
        self.processPlayerPhysicsSimulator(sim);
    }

    public static BlockPos createBlockPos(WalkPathExecutor self, KeyNode keyNode) {
        return self.createBlockPos(keyNode);
    }

    public static Vec3 resolveStepDisplacement(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        float yaw,
        WalkPathExecutor.Controls controls
    ) {
        return self.resolvePosition(sim, yaw, controls);
    }

    public static boolean canPlaceRunUp(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        ParkourJump jump,
        double maxDist
    ) {
        return self.isPlayerPhysicsSimulator(sim, jump, maxDist);
    }

    public static Float resolveJumpLookYaw(
        WalkPathExecutor self,
        RouteJump routeJump,
        Vec3 anchor,
        int nextIndex
    ) {
        return self.resolveFactorAlt(routeJump, anchor, nextIndex);
    }

    public static boolean isSimpleJump(WalkPathExecutor self, ParkourJump jump) {
        return self.isStateAlt(jump);
    }

    public static WalkPathExecutor.Controls createDoneControls(WalkPathExecutor self) {
        return self.createTargetPrimary();
    }

    public static boolean requiresWaterAscent(WalkPathExecutor self, PlayerPhysicsSimulator sim) {
        return self.isPlayerPhysicsSimulator(sim);
    }

    public static boolean isAtGoalSafe(WalkPathExecutor self, PlayerPhysicsSimulator sim) {
        return WalkPathExecutor.isWalkPathExecutor(self, sim);
    }
}
