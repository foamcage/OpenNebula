package zip.nebula.client.util.pathfinding.walk.solver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PathSearchDiagnostics;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.walk.AlternatePositionEntry;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutorHelpers;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutorSolver;
import zip.nebula.client.util.pathfinding.walk.WalkPathModels;
import zip.nebula.client.util.pathfinding.walk.WalkPathParkour;
import zip.nebula.client.util.pathfinding.walk.WalkPathPlanStep;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.RaycastUtil;

/** Shortcut scanning, forecast validation, coast safety, and look-target helpers for {@link WalkPathExecutor}. */
public final class WalkForecastStateHelper {
    private WalkForecastStateHelper() {}

    public static void processTargetPrimary(WalkPathExecutor self) {
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        int pathIndex = self.walkConfig.getWalkProgress().getPathIndex();
        boolean eligible = sim.isEnabled()
            && !sim.isStatePrimary()
            && !sim.isStateAlternate()
            && pathIndex < CollectionsKt.getLastIndex(self.walkConfig.getItems())
            && self.secondaryStateValue == null;
        if (!eligible) {
            return;
        }
        if (self.checkedCount == pathIndex) {
            self.filteredCount--;
            if (self.filteredCount > 0) {
                return;
            }
        }
        self.checkedCount = pathIndex;
        self.filteredCount = 10;
        SmoothRules smoothRules = PathSearchDiagnostics.INSTANCE.findTarget();
        if (smoothRules.isSlimeGuard()) {
            return;
        }
        List<RouteJump> jumps = self.walkConfig.getWalkRouteComponent().getJumps();
        int runEnd = self.secondaryClientClass.findWalkableRunEnd(
            pathIndex,
            sim.getPosition(),
            16.0,
            number -> WalkPathExecutor.isItemsPrimary(jumps, KotlinReflectBridge.unboxInt(number))
        );
        int step = RangesKt.coerceAtLeast((runEnd - pathIndex + 3) / 4, 1);
        int shortcutIndex = findShortcutIndex(self, sim, smoothRules, pathIndex, runEnd, step);
        if (shortcutIndex < 0) {
            return;
        }
        applyWalkShortcut(self, sim, pathIndex, shortcutIndex);
    }

    private static int findShortcutIndex(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        SmoothRules smoothRules,
        int pathIndex,
        int runEnd,
        int step
    ) {
        int minIndex = pathIndex + 1;
        int negStep = -step;
        int lastElement = ProgressionUtilKt.getProgressionLastElement(runEnd, minIndex, negStep);
        for (int idx = runEnd; idx >= lastElement; idx += negStep) {
            Vec3 target = self.secondaryClientClass.waypointAt(idx);
            if (canTakeShortcutTo(self, sim, smoothRules, pathIndex, idx, target)) {
                return idx;
            }
        }
        return -1;
    }

    private static boolean canTakeShortcutTo(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        SmoothRules smoothRules,
        int pathIndex,
        int targetIndex,
        Vec3 target
    ) {
        Vec3 origin = sim.getPosition();
        for (Object item : smoothRules.getNoShortcut()) {
            AABB noShortcutBox = (AABB) item;
            if (noShortcutBox.inflate(0.5).clip(origin, target).isPresent()) {
                return false;
            }
        }
        if (!WalkPathExecutorSolver.hasPosition(self, origin, target)) {
            return false;
        }
        Vec3 horiz = target.subtract(origin).multiply(1.0, 0.0, 1.0);
        if (horiz.lengthSqr() < 1.0E-6) {
            return false;
        }
        Vec3 sideOffset = new Vec3(-horiz.z, 0.0, horiz.x).normalize().scale(0.5);
        if (WalkPathExecutorSolver.hasPosition(self, origin.add(sideOffset), target.add(sideOffset))
            && WalkPathExecutorSolver.hasPosition(self, origin.subtract(sideOffset), target.subtract(sideOffset))) {
            return true;
        }
        double currentRemaining = self.secondaryClientClass.remainingDistanceFrom(origin, pathIndex);
        double anchoredRemaining = PredictiveRoute
            .withAnchorDefault(self.secondaryClientClass, origin, targetIndex, null, 4, null)
            .remainingDistanceFrom(origin, targetIndex);
        return !(currentRemaining - anchoredRemaining < 1.0);
    }

    private static void applyWalkShortcut(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        int fromIndex,
        int toIndex
    ) {
        Vec3 target = self.secondaryClientClass.waypointAt(toIndex);
        self.walkConfig.recordText(
            "WALK_SHORTCUT from=" + fromIndex + " to=" + toIndex
                + " position=" + sim.getPosition() + " target=" + target
        );
        self.secondaryClientClass = PredictiveRoute.withAnchorDefault(
            self.secondaryClientClass, sim.getPosition(), toIndex, null, 4, null
        );
        self.alternateClientClass = PathLookController.copyWithDefaults(
            self.alternateClientClass, self.secondaryClientClass, null, null, null, 14, null
        );
        self.walkConfig.getWalkProgress().setPathIndex(toIndex);
        self.pendingQueue.clear();
        self.primaryStateValue = null;
        self.checkedCount = toIndex;
    }

    public static WalkPathModels.Act resolveTargetAlt(WalkPathExecutor self, WalkPathParkour parkour, int idx) {
        WalkPathModels.PrimaryMode baseMode = parkour.getStateValue();
        WalkPathModels.PrimaryMode nextMode =
            baseMode != WalkPathModels.PrimaryMode.BRAKE && baseMode != WalkPathModels.PrimaryMode.SWIM
                ? WalkPathModels.PrimaryMode.RUN
                : baseMode;
        float nextFactor = baseMode != WalkPathModels.PrimaryMode.SWIM && parkour.getFallbackCount() < 0
            ? 0.0F
            : parkour.getFactor();
        boolean internalAtPrimary = parkour.isInternalEnabled() && idx == parkour.getPrimaryCount();
        int fallbackIndex = resolveFallbackStepIndex(parkour, idx);
        boolean checkedReached = parkour.isCheckedEnabled()
            && 0 <= parkour.getPrimaryCount()
            && parkour.getPrimaryCount() <= idx;
        int directCount = checkedReached ? parkour.getDirectCount() : 0;
        WalkPathParkour updatedParkour = copyParkourForAct(
            parkour, nextMode, nextFactor, internalAtPrimary, fallbackIndex, directCount
        );
        boolean jumpActive = isJumpTickActive(parkour, idx);
        int ticksSincePrimary = checkedReached ? idx - parkour.getPrimaryCount() : -1;
        return new WalkPathModels.Act(
            updatedParkour,
            parkour.resolveCount(idx),
            jumpActive,
            parkour.resolveFactor(idx),
            ticksSincePrimary,
            parkour.resolveCountPrimary(idx)
        );
    }

    private static int resolveFallbackStepIndex(WalkPathParkour parkour, int idx) {
        if (parkour.getFallbackCount() < 0) {
            return -1;
        }
        return idx < parkour.getFallbackCount() ? 1 : 0;
    }

    private static boolean isJumpTickActive(WalkPathParkour parkour, int idx) {
        if (idx == parkour.getPrimaryCount() || parkour.isCount(idx)) {
            return true;
        }
        return parkour.isFilteredEnabled()
            && idx < parkour.getPrimaryCount()
            && parkour.getCountAlt() <= idx;
    }

    private static WalkPathParkour copyParkourForAct(
        WalkPathParkour parkour,
        WalkPathModels.PrimaryMode nextMode,
        float nextFactor,
        boolean internalAtPrimary,
        int fallbackIndex,
        int directCount
    ) {
        return WalkPathParkour.copyWithDefaults(
            parkour,
            nextMode,
            nextFactor,
            0,
            -1,
            null,
            false,
            false,
            false,
            -1,
            WalkPathModels.PrimaryMode.COAST,
            false,
            0,
            false,
            false,
            internalAtPrimary,
            false,
            false,
            false,
            fallbackIndex,
            false,
            -1,
            0,
            0.0F,
            directCount,
            false,
            0.0F,
            54768884,
            null
        );
    }

    @SuppressWarnings("unchecked")
    public static void processTargetSecondary(WalkPathExecutor self) {
        List<WalkPathModels.SecondaryStateData> previousItems = self.items;
        WalkPathModels.Route previousRoute = self.fallbackNestedState;
        self.items = CollectionsKt.emptyList();
        self.primaryItems = CollectionsKt.emptyList();
        if (previousItems.isEmpty() || previousRoute == null) {
            self.text = "none";
            return;
        }
        String routeMismatch = WalkPathExecutorSolver.resolveTarget(self).resolveText(previousRoute);
        if (routeMismatch != null) {
            self.text = routeMismatch;
            return;
        }
        AABB unionBox = computeForecastUnionBox(previousItems);
        ClientLevel level = MinecraftAccessor.getLevel();
        Entity player = MinecraftAccessor.getPlayer();
        if (!level.getEntityCollisions(player, unionBox).isEmpty()) {
            self.text = "entities";
            return;
        }
        filterMatchingForecasts(self, previousItems, previousRoute);
    }

    private static AABB computeForecastUnionBox(List<WalkPathModels.SecondaryStateData> forecasts) {
        Iterator<WalkPathModels.SecondaryStateData> it = forecasts.iterator();
        if (!it.hasNext()) {
            throw new UnsupportedOperationException("Empty collection can't be reduced.");
        }
        AABB combined = it.next().getBoundingBox();
        while (it.hasNext()) {
            combined = combined.minmax(it.next().getBoundingBox());
        }
        return combined;
    }

    private static void filterMatchingForecasts(
        WalkPathExecutor self,
        List<WalkPathModels.SecondaryStateData> forecasts,
        WalkPathModels.Route previousRoute
    ) {
        List<WalkPathModels.SecondaryStateData> matching = new ArrayList<>();
        String lastReason = "none";
        for (WalkPathModels.SecondaryStateData forecast : forecasts) {
            WalkPathPlanStep firstStep = (WalkPathPlanStep) CollectionsKt.first(forecast.getItems());
            String mismatch = classifyStepMismatch(self, firstStep, previousRoute, forecast);
            if (mismatch == null) {
                matching.add(forecast);
            } else {
                lastReason = mismatch;
            }
        }
        self.primaryItems = matching;
        self.text = !matching.isEmpty() ? matching.size() + "/" + forecasts.size() + " forecasts" : lastReason;
    }

    private static String classifyStepMismatch(
        WalkPathExecutor self,
        WalkPathPlanStep firstStep,
        WalkPathModels.Route previousRoute,
        WalkPathModels.SecondaryStateData forecast
    ) {
        PlayerPhysicsSimulator after = firstStep.getAfter();
        if (after == null) {
            throw new IllegalStateException("Required value was null.");
        }
        String simMismatch = after.resolvePosition(self.walkConfig.getSimPlayerState());
        if (simMismatch != null) {
            return simMismatch;
        }
        if (!Objects.equals(firstStep.getControls(), self.stateValue)) {
            return "keys";
        }
        MovementInputDriver stepRot = firstStep.getRotation();
        MovementInputDriver liveRot = self.movementDriver;
        if (!stepRot.isMovementDriver(liveRot)
            || !Objects.equals(stepRot.getSecondaryNestedState(), liveRot.getSecondaryNestedState())
            || !Objects.equals(stepRot.getPrimaryNestedState(), liveRot.getPrimaryNestedState())) {
            return "view motor";
        }
        if (!firstStep.getAttention().matchesState(self.alternateClientClass)) {
            return "attention";
        }
        if (PathfindingMapCache.INSTANCE.hasBounds(previousRoute.getTimestamp(), forecast.getBoundingBox())) {
            return "world";
        }
        return null;
    }

    public static WalkPathModels.SecondaryMode resolveTargetPrimary(WalkPathExecutor self) {
        if (isGoalRotationUnaligned(self) || isWaitingForPlayerStop(self)) {
            self.primaryStateValue = null;
            return WalkPathModels.SecondaryMode.UNSAFE;
        }
        WalkPathExecutor.Controls controls = WalkPathExecutorHelpers.createDoneControls(self);
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        WalkPathModels.PrimaryStateData existing = self.primaryStateValue != null
            && self.primaryStateValue.getStateValue().isPlayerPhysicsSimulator(sim)
            ? self.primaryStateValue
            : null;
        WalkPathModels.PrimaryStateData stateData = existing;
        if (stateData == null) {
            stateData = new WalkPathModels.PrimaryStateData(sim);
            self.primaryStateValue = stateData;
        }
        if (existing != null && !stateData.getPendingQueue().isEmpty()) {
            if (!verifyFirstCoastStep(self, sim, controls, stateData)) {
                self.primaryStateValue = null;
                return WalkPathModels.SecondaryMode.UNSAFE;
            }
        }
        return fillCoastSafetyQueue(self, controls, stateData);
    }

    private static boolean isGoalRotationUnaligned(WalkPathExecutor self) {
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        boolean checkRotation = self.walkConfig.getComponent().isActive()
            || sim.isStatePrimary()
            || sim.getActiveEnabledComponent();
        if (!checkRotation || !self.enabled || self.walkConfig.getComponent().getWalk().isNoRotations()) {
            return false;
        }
        MovementInputDriver.Intent intent = WalkPathExecutor.invokeWithDefaultsPrimary(
            self,
            self.movementDriver,
            sim,
            self.walkConfig.getWalkProgress().getPathIndex(),
            null,
            false,
            null,
            false,
            null,
            null,
            0,
            null,
            2040,
            null
        );
        return !self.movementDriver.isState()
            || Math.abs(Mth.wrapDegrees(intent.getYaw() - sim.getFactorAlt())) > intent.getYawTolerance()
            || Math.abs(intent.getPitch() - sim.getPrimaryFactor()) > intent.getPitchTolerance();
    }

    private static boolean isWaitingForPlayerStop(WalkPathExecutor self) {
        if (!self.walkConfig.getComponent().getWalk().isWaitForPlayerToStop()) {
            return false;
        }
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        if (sim.getSecondaryPosition().horizontalDistanceSqr() > 4.0E-4) {
            return true;
        }
        return !sim.isEnabled()
            && !WalkPathExecutorHelpers.requiresWaterAscent(self, sim)
            && Math.abs(sim.getSecondaryPosition().y) > 0.02;
    }

    private static boolean verifyFirstCoastStep(
        WalkPathExecutor self,
        PlayerPhysicsSimulator sim,
        WalkPathExecutor.Controls controls,
        WalkPathModels.PrimaryStateData stateData
    ) {
        PlayerPhysicsSimulator probe = sim.getPositionPrimary();
        controls.applyPlayerPhysicsSimulator(probe);
        WalkPathExecutorHelpers.stepPhysics(self, probe);
        WalkPathModels.CoastState firstCoast = (WalkPathModels.CoastState) stateData.getPendingQueue().first();
        return firstCoast.isPlayerPhysicsSimulator(probe) && WalkPathExecutorHelpers.isAtGoalSafe(self, probe);
    }

    private static WalkPathModels.SecondaryMode fillCoastSafetyQueue(
        WalkPathExecutor self,
        WalkPathExecutor.Controls controls,
        WalkPathModels.PrimaryStateData stateData
    ) {
        controls.applyPlayerPhysicsSimulator(stateData.getPosition());
        while (stateData.getPendingQueue().size() < 12) {
            if (!stateData.getPendingQueue().isEmpty() && WalkPathExecutorHelpers.isStateSecondary(self)) {
                return WalkPathModels.SecondaryMode.PENDING;
            }
            WalkPathExecutorHelpers.stepPhysics(self, stateData.getPosition());
            if (!WalkPathExecutorHelpers.isAtGoalSafe(self, stateData.getPosition())) {
                self.primaryStateValue = null;
                return WalkPathModels.SecondaryMode.UNSAFE;
            }
            stateData.getPendingQueue().addLast(new WalkPathModels.CoastState(stateData.getPosition()));
        }
        return WalkPathModels.SecondaryMode.SAFE;
    }

    public static Vec3 resolvePositionPrimary(WalkPathExecutor self, int idx) {
        Vec3 activeLook = resolveActiveTargetLook(self);
        if (activeLook != null) {
            return activeLook;
        }
        Vec3 targetPos = self.walkConfig.getComponent().getTargetPosition();
        if (targetPos == null) {
            return null;
        }
        return resolveConfiguredTargetLook(self, idx, targetPos);
    }

    private static Vec3 resolveActiveTargetLook(WalkPathExecutor self) {
        Vec3 activeTarget = self.walkConfig.getComponent().getActiveTargetPosition();
        if (activeTarget == null) {
            return null;
        }
        boolean alreadyLooking = self.secondaryPosition != null
            && self.secondaryPosition.distanceToSqr(activeTarget) <= 1.0;
        double threshold = self.walkConfig.getComponent().getActiveThreshold() + (alreadyLooking ? 2.0 : 0.0);
        KeyNode lastNode = (KeyNode) CollectionsKt.lastOrNull(self.walkConfig.getItems());
        Vec3 lastPos = lastNode != null ? lastNode.createPosition() : null;
        if (lastPos != null && self.walkConfig.getSimPlayerState().getPosition().distanceTo(lastPos) <= threshold) {
            return activeTarget;
        }
        return null;
    }

    private static Vec3 resolveConfiguredTargetLook(WalkPathExecutor self, int idx, Vec3 targetPos) {
        PathRotationSettings settings = self.walkConfig.getComponent().getWalk().getRotationSettings();
        if (settings == null) {
            settings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null);
        }
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        boolean atFinalGoal = idx == CollectionsKt.getLastIndex(self.walkConfig.getItems())
            && self.primaryClientClass.isPlayerPhysicsSimulator(sim, self.walkConfig.getComponent().getThreshold());
        boolean alreadyLooking = self.secondaryPosition != null
            && self.secondaryPosition.distanceToSqr(targetPos) <= 1.0;
        double maxDist = settings.getDistanceToLooking() + (alreadyLooking ? 2.0 : 0.0);
        if (!atFinalGoal && sim.getPosition().distanceTo(targetPos) > maxDist) {
            return null;
        }
        if (settings.isRequireVisibleLookingAt()) {
            Vec3 eyePos = sim.getPosition().add(0.0, sim.getFactor(), 0.0);
            BlockHitResult hit = RaycastUtil.raycastBlockDefault(
                RaycastUtil.INSTANCE, eyePos, targetPos, true, false, false, false, null, 120, null
            );
            if (!RaycastUtil.INSTANCE.isMiss(hit) && !Objects.equals(hit.getBlockPos(), BlockPos.containing(targetPos))) {
                return null;
            }
        }
        return targetPos;
    }

    @SuppressWarnings("unchecked")
    public static void processTarget(WalkPathExecutor self, WalkPathPlanStep planStep) {
        Collection<WalkPathModels.SecondaryStateData> collected = new ArrayList<>();
        for (Object item : self.entries) {
            AlternatePositionEntry entry = (AlternatePositionEntry) item;
            WalkPathModels.SecondaryStateData stateData = buildForecastStateData(entry, planStep.getControls());
            if (stateData != null) {
                collected.add(stateData);
            }
        }
        self.items = (List<WalkPathModels.SecondaryStateData>) collected;
        self.fallbackNestedState = WalkPathExecutorSolver.resolveTarget(self);
    }

    private static WalkPathModels.SecondaryStateData buildForecastStateData(
        AlternatePositionEntry entry,
        WalkPathExecutor.Controls targetControls
    ) {
        ArrayList<WalkPathPlanStep> steps = entry.getEntries();
        if (steps.size() < 2 || !Objects.equals(CollectionsKt.first(steps).getControls(), targetControls)) {
            return null;
        }
        for (WalkPathPlanStep step : steps) {
            if (step.getAfter() == null) {
                return null;
            }
        }
        PlayerPhysicsSimulator firstAfter = CollectionsKt.first(steps).getAfter();
        if (firstAfter == null) {
            throw new IllegalStateException("Required value was null.");
        }
        AABB bounds = firstAfter.getBoundingBox();
        for (int i = 1; i < steps.size(); i++) {
            PlayerPhysicsSimulator after = steps.get(i).getAfter();
            if (after == null) {
                throw new IllegalStateException("Required value was null.");
            }
            bounds = bounds.minmax(after.getBoundingBox());
        }
        return new WalkPathModels.SecondaryStateData(entry.getNestedState(), CollectionsKt.toList(steps), bounds.inflate(1.0));
    }

    public static boolean hasPlayerPhysicsSimulator(WalkPathExecutor self, PlayerPhysicsSimulator sim) {
        float friction = resolveGroundFriction(sim);
        Triple<Double, Double, Float> cacheKey = new Triple<>(
            sim.getDistanceExtended(), sim.getDistanceFallback(), friction
        );
        if (Objects.equals(cacheKey, self.triple)) {
            return self.cachedEnabled;
        }
        self.triple = cacheKey;
        self.cachedEnabled = false;
        if (sim.getDistanceFallback() <= 0.0) {
            return false;
        }
        self.cachedEnabled = isBunnyHopFasterThanGround(sim, friction);
        return self.cachedEnabled;
    }

    private static float resolveGroundFriction(PlayerPhysicsSimulator sim) {
        BlockPos blockPos = sim.getBlockPos();
        if (blockPos != null && sim.isEnabled()) {
            return MinecraftAccessor.getLevel().getBlockState(blockPos).getBlock().getFriction();
        }
        return 0.6F;
    }

    private static boolean isBunnyHopFasterThanGround(PlayerPhysicsSimulator sim, float friction) {
        double groundDrag = friction * 0.91;
        double slipperinessFactor = friction > 0.6F ? 0.21600002 / Math.pow(friction, 3.0) : 1.0;
        double groundAccel = 0.98 * sim.getDistanceExtended() * slipperinessFactor;
        int airTicks = countJumpArcTicks(sim.getDistanceFallback());
        double velocity = 0.0;
        double hopDistance = 0.0;
        for (int hop = 0; hop < 10; hop++) {
            velocity += 0.2 + groundAccel;
            hopDistance = velocity;
            velocity *= groundDrag;
            for (int tick = 0; tick < airTicks - 1; tick++) {
                velocity += 0.02548;
                hopDistance += velocity;
                velocity *= 0.91;
            }
        }
        double steadyGroundSpeed = groundAccel / (1.0 - groundDrag);
        return hopDistance / airTicks > steadyGroundSpeed * 1.05;
    }

    private static int countJumpArcTicks(double initialUpwardVelocity) {
        int ticks = 0;
        double height = 0.0;
        double verticalVel = initialUpwardVelocity;
        do {
            height += verticalVel;
            verticalVel = (verticalVel - 0.08) * 0.98;
        } while (height > 0.0 && ++ticks < 80);
        return ticks;
    }
}
