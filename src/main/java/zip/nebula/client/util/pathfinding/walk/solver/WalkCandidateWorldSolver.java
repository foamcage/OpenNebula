package zip.nebula.client.util.pathfinding.walk.solver;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.walk.AlternatePositionEntry;
import zip.nebula.client.util.pathfinding.walk.WalkPathCandidate;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutorHelpers;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutorSolver;
import zip.nebula.client.util.pathfinding.walk.WalkPathModels;
import zip.nebula.client.util.pathfinding.walk.WalkPathParkour;
import zip.nebula.client.util.pathfinding.walk.WalkPathPlanStep;
import zip.nebula.client.util.pathfinding.walk.WalkProgress;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.LookPoint;

/** Candidate scoring, world clearance/collision checks, and route recovery helpers for {@link WalkPathExecutor}. */
public final class WalkCandidateWorldSolver {
    private WalkCandidateWorldSolver() {}

    public static boolean isStateDirect(WalkPathExecutor self) {
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        WalkPathModels.Sample sample = resolvePositionAlt(self, sim.getPosition());
        if (sample == null) {
            return false;
        }
        WalkProgress progress = self.walkConfig.getWalkProgress();
        if (self.compactCount > 40 || progress.getPathIndex() > self.boundedCount) {
            self.normalizedCount = 0;
        }
        self.normalizedCount++;
        if (self.normalizedCount > 3) {
            self.normalizedCount = 0;
            return false;
        }
        self.boundedCount = progress.getPathIndex();
        self.compactCount = 0;
        progress.setPathIndex(Math.min(progress.getPathIndex(), sample.getIndex()));
        progress.setLookIndex(findLookIndexFromNode(self.walkConfig.getItemsNow(), progress.getPathIndex()));
        sim.setPrimaryPosition(sim.getPosition());
        self.applyEnabled(false);
        self.primaryText = "resynced after a server correction at " + progress.getPathIndex();
        return true;
    }

    @SuppressWarnings("unchecked")
    public static boolean isStateCached(WalkPathExecutor self) {
        WalkPathExecutorHelpers.processTarget(self);
        PlayerPhysicsSimulator sim = self.walkConfig.getSimPlayerState();
        Vec3 pos = sim.getPosition();
        WalkProgress progress = self.walkConfig.getWalkProgress();
        ObjectRef<Double> anchorOffset = new ObjectRef<>();
        Integer recoveryIndex = self.secondaryClientClass.findBestRecoveryNode(
            pos,
            progress.getPathIndex(),
            (number, vec) -> WalkPathExecutor.isPosition(
                pos, self, anchorOffset, KotlinReflectBridge.unboxInt(number), (Vec3) vec
            )
        );
        if (recoveryIndex == null) {
            return false;
        }
        int index = recoveryIndex;
        progress.setPathIndex(index);
        self.secondaryClientClass = self.secondaryClientClass.withAnchor(pos, index, anchorOffset.element);
        self.alternateClientClass = PathLookController.copyWithDefaults(
            self.alternateClientClass, self.secondaryClientClass, null, null, null, 14, null
        );
        progress.setLookIndex(findLookIndexFromNode(self.walkConfig.getItemsNow(), index));
        sim.setPrimaryPosition(pos);
        WalkPathExecutor.invokeWithDefaultsPrimary(self, false, 1, null);
        self.primaryText = "rejoined route at " + index;
        return true;
    }

    private static int findLookIndexFromNode(List<?> lookPoints, int targetNodeIndex) {
        for (int i = 0; i < lookPoints.size(); i++) {
            LookPoint point = (LookPoint) lookPoints.get(i);
            if (point.getKeynodeIndex() >= targetNodeIndex) {
                return i;
            }
        }
        return 0;
    }

    public static WalkPathModels.Sample resolvePositionAlt(WalkPathExecutor self, Vec3 vec) {
        WalkPathModels.Sample closest = null;
        double closestDistSq = Double.POSITIVE_INFINITY;
        for (Object item : self.primaryPendingQueue) {
            WalkPathModels.Sample sample = (WalkPathModels.Sample) item;
            if (sample.getSource() != self.walkConfig.getWalkRouteComponent()) {
                continue;
            }
            double distSq = sample.getPosition().distanceToSqr(vec);
            if (distSq <= 0.010000000000000002 && (closest == null || Double.compare(closestDistSq, distSq) > 0)) {
                closest = sample;
                closestDistSq = distSq;
            }
        }
        return closest;
    }

    public static WalkPathModels.Route resolveRouteSnapshot(WalkPathExecutor self) {
        PathRotationSettings rotationSettings = self.walkConfig.getComponent().getWalk().getRotationSettings();
        boolean recentInternal = self.enabled || self.internalCount <= 10;
        Set<Pair<Object, Integer>> effectSnapshot = new HashSet<>();
        for (MobEffectInstance effect : MinecraftAccessor.getPlayer().getActiveEffects()) {
            effectSnapshot.add(TuplesKt.to(effect.getEffect(), effect.getAmplifier()));
        }
        return new WalkPathModels.Route(
            self.walkConfig.getWalkRouteComponent(),
            self.secondaryClientClass,
            self.secondaryClientClass.getEvaluatedTurnCount(),
            self.primaryClientClass,
            new WalkPathModels.PlanKey(self.walkConfig.getComponent()),
            rotationSettings,
            self.secondaryPosition,
            self.lookupMap,
            self.nestedState,
            self.enabled,
            recentInternal,
            self.internalEnabled,
            effectSnapshot,
            PathfindingMapCache.INSTANCE.getActiveLastTimestamp()
        );
    }

    @SuppressWarnings("unchecked")
    public static boolean isCount(WalkPathExecutor self, int startIdx, int endIdx, String reason) {
        if (!self.filteredEnabled) {
            return false;
        }
        List<Integer> matchingIndices = new ArrayList<>();
        for (int index = startIdx; index <= endIdx; index++) {
            if (WalkPathExecutorSolver.resolvePosition(self, index) != null) {
                matchingIndices.add(index);
            }
        }
        if (matchingIndices.isEmpty()) {
            return false;
        }
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(matchingIndices.size()), 16);
        Map<WalkPathModels.Contract, Integer> overrides = new LinkedHashMap<>(capacity);
        for (int index : matchingIndices) {
            KeyNode node = (KeyNode) self.walkConfig.getItems().get(index);
            Pair<WalkPathModels.Contract, Integer> pair = TuplesKt.to(
                WalkPathExecutor.resolveWalkPathExecutor(self, node), 0
            );
            overrides.put(pair.getFirst(), pair.getSecond());
        }
        String description = "the walk to keynodes "
            + KotlinStdlib.joinToString(matchingIndices, null, null, null, 0, null, null, 63)
            + " off the look target (" + reason + ")";
        if (self.resolvedEnabled) {
            if (self.internalNestedState == null) {
                self.internalNestedState = new WalkPathModels.NamedEntry(startIdx, overrides, description);
            }
            return false;
        }
        self.lookupMap = MapsKt.plus(self.lookupMap, overrides);
        self.pendingQueue.clear();
        self.walkConfig.recordText("VIEW_YIELD " + description);
        return true;
    }

    @SuppressWarnings("unchecked")
    public static boolean isCountAlt(WalkPathExecutor self, int idx, String reason, Integer requestedMode) {
        if (!self.filteredEnabled) {
            return false;
        }
        RouteJump routeJump = WalkPathExecutorSolver.findActiveJumpAt(self, idx);
        if (routeJump == null) {
            return false;
        }
        int currentMode = WalkPathExecutor.resolveCountAlt(self, routeJump);
        int nextMode = requestedMode != null ? requestedMode : currentMode - 1;
        if (nextMode < 0 || nextMode >= currentMode) {
            return false;
        }
        String fromLabel = WalkPathExecutorSolver.formatJumpMode(self, currentMode);
        String toLabel = WalkPathExecutorSolver.formatJumpMode(self, nextMode);
        String description = "the jump onto keynode " + routeJump.getLanding()
            + " from " + fromLabel + " to " + toLabel + " (" + reason + ")";
        WalkPathModels.Contract jumpKey = WalkPathExecutor.resolveWalkPathExecutorExtra(self, routeJump.getJump());
        if (self.resolvedEnabled) {
            if (self.internalNestedState == null) {
                self.internalNestedState = new WalkPathModels.NamedEntry(
                    routeJump.getLaunch() - 1, MapsKt.mapOf(TuplesKt.to(jumpKey, nextMode)), description
                );
            }
            return false;
        }
        self.lookupMap = MapsKt.plus(self.lookupMap, TuplesKt.to(jumpKey, nextMode));
        self.pendingQueue.clear();
        self.walkConfig.recordText("VIEW_YIELD " + description);
        return true;
    }

    public static void processObjectRef(
        ObjectRef<WalkPathCandidate> fallbackBest,
        AlternatePositionEntry probeEntry,
        ObjectRef<WalkPathCandidate> jumpCompleteBest,
        ObjectRef<WalkPathCandidate> walkCompleteBest,
        ObjectRef<WalkPathCandidate> overallBest,
        int idx,
        WalkPathExecutor executor,
        int horizon,
        boolean tightMargin,
        Vec3 targetVec,
        Integer targetIndex,
        WalkPathCandidate candidate
    ) {
        if (candidate.getPolicy().getFallbackCount() >= 0
            && candidate.getProgress() > 0.025
            && isBetterCandidate(probeEntry, idx, executor, horizon, tightMargin, candidate, fallbackBest.element)) {
            fallbackBest.element = candidate;
        }
        boolean crossesGate = probeEntry == null
            || candidate.getPolicy().getPrimaryCount() < 0
            || WalkPathExecutorSolver.hasCandidateState(probeEntry, targetVec, candidate);
        if (!crossesGate) {
            return;
        }
        if (WalkPathExecutorSolver.hasCandidateIndex(targetIndex, probeEntry, targetVec, candidate)) {
            ObjectRef<WalkPathCandidate> targetSlot =
                candidate.getPolicy().getPrimaryCount() < 0 && !candidate.getPolicy().isFallbackEnabled()
                    ? walkCompleteBest
                    : jumpCompleteBest;
            if (isBetterCandidate(probeEntry, idx, executor, horizon, tightMargin, candidate, targetSlot.element)) {
                targetSlot.element = candidate;
            }
        }
        if (isBetterCandidate(probeEntry, idx, executor, horizon, tightMargin, candidate, overallBest.element)) {
            overallBest.element = candidate;
        }
    }

    public static WalkPathCandidate resolveTarget(
        AlternatePositionEntry baseEntry,
        boolean allowBudget,
        Double budgetScore,
        WalkPathExecutor executor,
        int idx,
        int horizon,
        ObjectRef<AlternatePositionEntry> walkEntryRef,
        WalkPathParkour referenceParkour,
        BooleanRef failedWithoutStarve,
        WalkPathParkour candidateParkour
    ) {
        boolean isPlainWalk = baseEntry != null
            && allowBudget
            && Objects.equals(candidateParkour, new WalkPathParkour(WalkPathModels.PrimaryMode.WALK));
        Double effectiveBudget = isPlainWalk ? budgetScore : null;
        int maxTicks = candidateParkour.isDirectEnabled() ? Math.max(horizon, 20) : horizon;
        AlternatePositionEntry entry = new AlternatePositionEntry(executor, candidateParkour, idx, maxTicks, horizon);
        if (effectiveBudget != null) {
            walkEntryRef.element = entry;
        }
        WalkPathCandidate candidate = WalkPathExecutorSolver.evaluateCandidate(executor, entry, effectiveBudget);
        if (Objects.equals(candidateParkour, referenceParkour)) {
            failedWithoutStarve.element = candidate == null && !entry.isCachedEnabled();
        }
        return candidate;
    }

    public static int resolveCountAlt(WalkPathExecutor self, WalkPathCandidate candidate) {
        WalkPathParkour policy = candidate.getPolicy();
        if ((!policy.isResolvedEnabled() || policy.getPrimaryCount() < 0) && policy.getFallbackCount() < 0) {
            return 0;
        }
        boolean becameAirborne = false;
        int index = 0;
        for (Object rawStep : candidate.getSteps()) {
            int current = index++;
            WalkPathPlanStep step = (WalkPathPlanStep) rawStep;
            PlayerPhysicsSimulator after = step.getAfter();
            if (after == null) {
                return 0;
            }
            if (policy.isFilteredEnabled() && current < policy.getPrimaryCount()) {
                continue;
            }
            boolean supported = after.isEnabled() || after.isStatePrimary() || after.isStateAlternate();
            if (!supported) {
                becameAirborne = true;
            } else if (becameAirborne) {
                return after.isStatePrimary() ? 0 : current;
            }
        }
        return 0;
    }

    public static String resolveText(
        WalkPathCandidate chosen,
        AlternatePositionEntry probeEntry,
        Vec3 targetVec,
        Integer targetIndex,
        AlternatePositionEntry evaluatedEntry
    ) {
        WalkPathCandidate result = evaluatedEntry.getSecondaryStateValue();
        String detail;
        if (evaluatedEntry.isCachedEnabled()) {
            detail = "starved at tick " + evaluatedEntry.getExtendedCount();
        } else if (result == null) {
            String reason = evaluatedEntry.getText();
            detail = "failed: " + (reason != null ? reason : "unknown");
        } else {
            Vec3 end = ((WalkPathPlanStep) CollectionsKt.last(result.getSteps())).getEnd();
            boolean crosses = WalkPathExecutorSolver.hasCandidateState(probeEntry, targetVec, result);
            boolean completes = WalkPathExecutorSolver.hasCandidateIndex(targetIndex, probeEntry, targetVec, result);
            String chosenSuffix = result == chosen ? " chosen" : "";
            detail = "score=" + result.getScore()
                + " progress=" + result.getProgress()
                + " end=" + end
                + " crosses=" + crosses
                + " completes=" + completes
                + chosenSuffix;
        }
        return evaluatedEntry.getNestedState().formatText() + ": " + detail;
    }

    public static boolean isWalkPathExecutorAlt(WalkPathExecutor executor, WalkPathCandidate candidate) {
        if (candidate.getEndIndex() != CollectionsKt.getLastIndex(executor.walkConfig.getItems())) {
            return false;
        }
        WalkPathPlanStep lastStep = (WalkPathPlanStep) CollectionsKt.last(candidate.getSteps());
        if (!(lastStep.getEndVelocity().horizontalDistanceSqr() < 4.0E-4)) {
            return false;
        }
        PlayerPhysicsSimulator after = lastStep.getAfter();
        return after != null
            && executor.primaryClientClass.isPlayerPhysicsSimulator(after, executor.walkConfig.getComponent().getThreshold());
    }

    public static boolean isBetterCandidate(
        AlternatePositionEntry probeEntry,
        int idx,
        WalkPathExecutor executor,
        int horizon,
        boolean capMargin,
        WalkPathCandidate candidate,
        WalkPathCandidate incumbent
    ) {
        if (incumbent == null) {
            return true;
        }
        double baseMargin = Math.max(0.04, Math.abs(incumbent.getScore()) * 0.02);
        boolean releasesEarlier = hasEarlierReleaseTick(probeEntry, idx, executor, candidate, incumbent);
        double requiredMargin = computeScoreMargin(baseMargin, incumbent.getScore(), horizon, releasesEarlier, capMargin);
        return candidate.getScore() > incumbent.getScore() + requiredMargin;
    }

    private static boolean hasEarlierReleaseTick(
        AlternatePositionEntry probeEntry,
        int idx,
        WalkPathExecutor executor,
        WalkPathCandidate candidate,
        WalkPathCandidate incumbent
    ) {
        if (probeEntry != null
            || idx >= CollectionsKt.getLastIndex(executor.walkConfig.getItems())
            || incumbent.isBlocked()
            || candidate.getPolicy().isSecondaryEnabled()) {
            return false;
        }
        int candRelease = candidate.getReleaseTick() != null ? candidate.getReleaseTick() : Integer.MAX_VALUE;
        int incRelease = incumbent.getReleaseTick() != null ? incumbent.getReleaseTick() : Integer.MAX_VALUE;
        return candRelease < incRelease;
    }

    private static double computeScoreMargin(
        double baseMargin,
        double incumbentScore,
        int horizon,
        boolean releasesEarlier,
        boolean capMargin
    ) {
        if (releasesEarlier) {
            return Math.max(baseMargin, Math.abs(incumbentScore) / horizon);
        }
        return capMargin ? Math.min(baseMargin, 0.1) : baseMargin;
    }

    public static boolean arePlanStepsEquivalent(
        WalkPathExecutor self,
        WalkPathPlanStep first,
        WalkPathPlanStep second
    ) {
        PlayerPhysicsSimulator firstAfter = first.getAfter();
        PlayerPhysicsSimulator secondAfter = second.getAfter();
        if (firstAfter == null || secondAfter == null) {
            return false;
        }
        return secondAfter.isEnabled()
            && !secondAfter.isStatePrimary()
            && secondAfter.isPrimaryEnabled()
            && Objects.equals(second.getControls(), first.getControls())
            && Objects.equals(second.getInputs(), first.getInputs())
            && secondAfter.resolvePosition(firstAfter) == null
            && second.getRotation().isMovementDriver(first.getRotation())
            && Objects.equals(second.getRotation().getSecondaryNestedState(), first.getRotation().getSecondaryNestedState())
            && Objects.equals(second.getRotation().getPrimaryNestedState(), first.getRotation().getPrimaryNestedState())
            && second.getAttention().matchesState(first.getAttention());
    }

    public static boolean isStandableAt(WalkPathExecutor self, Vec3 pos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        BlockPos below = BlockPos.containing(pos.x, pos.y - 0.01, pos.z);
        VoxelShape groundShape = level.getBlockState(below).getCollisionShape(level, below);
        if (groundShape.isEmpty() || Math.abs(below.getY() + groundShape.max(Axis.Y) - pos.y) > 0.02) {
            return false;
        }
        for (int dy = 1; dy <= 2; dy++) {
            BlockPos headPos = below.above(dy);
            if (!level.getBlockState(headPos).getCollisionShape(level, headPos).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static boolean canWalkLine(WalkPathExecutor self, Vec3 from, Vec3 to) {
        if (NativePathfinderBridge.INSTANCE.measureLineWalkCost(from, to) == null) {
            return false;
        }
        if (!self.walkConfig.getComponent().hasSettingsNow()) {
            return true;
        }
        for (int step = 0; step <= 8; step++) {
            Vec3 point = from.lerp(to, step / 8.0);
            if (!PathfindingEngine.Settings.canSettings(self.walkConfig.getComponent(), point, null, 2, null)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasClearWalkLine(WalkPathExecutor self, Vec3 from, Vec3 to) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        int steps = RangesKt.coerceAtLeast((int) Math.ceil(from.distanceTo(to) / 0.2), 1);
        for (int step = 0; step <= steps; step++) {
            Vec3 sample = from.lerp(to, (double) step / steps);
            AABB bodyBox = new AABB(
                sample.x - 0.29, sample.y + 0.1, sample.z - 0.29,
                sample.x + 0.29, sample.y + 1.8, sample.z + 0.29
            );
            AABB floorBox = new AABB(
                sample.x - 0.29, sample.y - 0.1, sample.z - 0.29,
                sample.x + 0.29, sample.y, sample.z + 0.29
            );
            if (level.getBlockCollisions(null, bodyBox).iterator().hasNext()
                || !level.getBlockCollisions(null, floorBox).iterator().hasNext()) {
                return false;
            }
        }
        return true;
    }

    public static boolean isNearDryWaypoint(WalkPathExecutor self, Vec3 pos, int minIdx, int maxIdx) {
        int start = RangesKt.coerceAtLeast(minIdx, 0);
        int end = RangesKt.coerceAtMost(maxIdx, CollectionsKt.getLastIndex(self.walkConfig.getItems()));
        for (int index = start; index <= end; index++) {
            Vec3 waypoint = self.secondaryClientClass.waypointAt(index);
            KeyNode node = (KeyNode) self.walkConfig.getItems().get(index);
            if (!node.isLiquid()
                && Math.abs(waypoint.y - pos.y) <= 0.65
                && waypoint.subtract(pos).horizontalDistanceSqr() <= 1.5625) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public static double getCeilingHeight(WalkPathExecutor self, Vec3 pos, PlayerPhysicsSimulator sim) {
        Map<Vec3, Double> cache = self.primaryEntryMap;
        Object cached = cache.get(pos);
        if (cached != null) {
            return ((Number) cached).doubleValue();
        }
        AABB playerBox = sim.getBoundingBox();
        double minY = pos.y + 0.5;
        AABB column = new AABB(
            pos.x - playerBox.getXsize() / 2.0,
            minY,
            pos.z - playerBox.getZsize() / 2.0,
            pos.x + playerBox.getXsize() / 2.0,
            pos.y + 7.0,
            pos.z + playerBox.getZsize() / 2.0
        );
        double minTop = Double.POSITIVE_INFINITY;
        for (VoxelShape shape : MinecraftAccessor.getLevel().getBlockCollisions(null, column)) {
            double shapeTop = shape.max(Axis.Y);
            if (shapeTop > minY) {
                minTop = Math.min(minTop, shapeTop);
            }
        }
        cache.put(pos, minTop);
        return minTop;
    }

    @SuppressWarnings("unchecked")
    public static double getClearanceTop(WalkPathExecutor self, Vec3 pos, PlayerPhysicsSimulator sim) {
        Map<Vec3, Double> cache = self.entryMap;
        Object cached = cache.get(pos);
        if (cached != null) {
            return ((Number) cached).doubleValue();
        }
        AABB playerBox = sim.getBoundingBox();
        AABB column = new AABB(
            pos.x - playerBox.getXsize() / 2.0,
            pos.y + 0.001,
            pos.z - playerBox.getZsize() / 2.0,
            pos.x + playerBox.getXsize() / 2.0,
            pos.y + playerBox.getYsize() + 7.0,
            pos.z + playerBox.getZsize() / 2.0
        );
        double minBottom = Double.POSITIVE_INFINITY;
        for (VoxelShape shape : MinecraftAccessor.getLevel().getBlockCollisions(null, column)) {
            minBottom = Math.min(minBottom, shape.min(Axis.Y));
        }
        double clearanceFeetY = minBottom - playerBox.getYsize();
        cache.put(pos, clearanceFeetY);
        return clearanceFeetY;
    }
}
