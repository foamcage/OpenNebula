package zip.nebula.client.util.pathfinding.search;

import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpController;
import zip.nebula.client.util.pathfinding.aotv.AotvChainExecutor;
import zip.nebula.client.util.pathfinding.engine.PathReplanCoordinator;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

/** Extracted helper routines for {@link PathPlanExecutor}. */
final class PathPlanExecutorTasks {
    private PathPlanExecutorTasks() {
    }

    static void updatePlanExecutorDirect(PathPlanExecutor self) {
        if (PathPlanExecutor.nextActive) {
            PathPlanExecutor.handlePathPlanExecutor(self, "the goal moved", false, null, false, null, 30, null);
            return;
        }

        List segments = PathPlanExecutor.plan != null ? PathPlanExecutor.plan.getSegments() : null;
        PathSegment currentSegment = segments != null
            ? (PathSegment) CollectionsKt.getOrNull(segments, PathPlanExecutor.counter)
            : null;
        if (currentSegment == null) {
            self.updatePlanExecutor();
            return;
        }

        PathfindingEngine.Settings settings = PathPlanExecutor.activePlanSession;
        if (settings == null) {
            return;
        }

        boolean isLastSegment = isLastPlanSegment();
        if (shouldDeferForPendingEtherwarp(currentSegment)) {
            PathPlanExecutor.pendingActive = true;
            return;
        }

        PathPlanExecutor.latestCounter++;
        int sessionToken = PathPlanExecutor.latestCounter;
        PathPlanExecutor.vecPathTarget = null;
        stopInactiveSegmentExecutors(currentSegment);
        dispatchSegmentExecution(self, currentSegment, settings, isLastSegment, sessionToken);
    }

    private static boolean isLastPlanSegment() {
        if (PathPlanExecutor.plan == null || PathPlanExecutor.plan.getSegments() == null) {
            return false;
        }
        return PathPlanExecutor.counter == CollectionsKt.getLastIndex(PathPlanExecutor.plan.getSegments());
    }

    private static boolean shouldDeferForPendingEtherwarp(PathSegment segment) {
        boolean isTeleportOrFly = segment instanceof PathSegment.Aotv || segment instanceof PathSegment.Fly;
        return isTeleportOrFly && ZeroPingEtherwarpController.INSTANCE.isPendingQueue();
    }

    private static void stopInactiveSegmentExecutors(PathSegment activeSegment) {
        if (!(activeSegment instanceof PathSegment.Walk)) {
            MovementPathExecutor.INSTANCE.stopIfRunning();
        }
        if (!(activeSegment instanceof PathSegment.Fly)) {
            FlightSegmentExecutor.INSTANCE.stopIfRunning();
        }
        if (!(activeSegment instanceof PathSegment.Etherwarp)) {
            EtherwarpExecutorTask.INSTANCE.stopIfRunning();
            ZeroPingEtherwarpExecutor.INSTANCE.stopIfRunning();
        }
        if (!(activeSegment instanceof PathSegment.Aotv)) {
            AotvChainExecutor.INSTANCE.stopIfRunning();
        }
    }

    private static void dispatchSegmentExecution(
        PathPlanExecutor self,
        PathSegment segment,
        PathfindingEngine.Settings settings,
        boolean isLastSegment,
        int sessionToken
    ) {
        switch ((Object) segment) {
            case PathSegment.Walk walk -> executeWalkSegment(self, walk, settings, isLastSegment, sessionToken);
            case PathSegment.Fly fly -> executeFlySegment(self, fly, isLastSegment, sessionToken);
            case PathSegment.Etherwarp etherwarp -> executeEtherwarpSegment(self, etherwarp, settings, isLastSegment, sessionToken);
            case PathSegment.Aotv aotv -> executeAotvSegment(self, aotv, settings, sessionToken);
            case null, default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static void executeWalkSegment(
        PathPlanExecutor self,
        PathSegment.Walk walk,
        PathfindingEngine.Settings settings,
        boolean isLastSegment,
        int sessionToken
    ) {
        if (walk.getPoints().isEmpty()) {
            self.updatePlanExecutorCached();
            return;
        }

        if (PathPlanSegmentHelpers.isPlayerFlying()) {
            PathfinderSessionLogger.INSTANCE.applyText(
                "Still flying at walk segment " + (PathPlanExecutor.counter + 1) + ": sinking out of flight first"
            );
            PathPlanExecutor.selectedIndex = sessionToken;
            PathPlanExecutor.targetCounter = 0;
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, true, null, 79, null
            );
            return;
        }

        VecPathTarget walkTarget = self.resolveVecPathTarget(walk, isLastSegment);
        PathPlanExecutor.vecPathTarget = walkTarget;
        PathPlanExecutor.pendingCounter = sessionToken;
        PathPlanExecutor.walkerBridgeImpl.setPathGoal(walkTarget);

        MovementPathExecutor.WalkPlanContext walkContext = PathPlanExecutor.pathReplanCoordinator != null
            ? PathPlanExecutor.pathReplanCoordinator.resolveComponent(
                walkTarget, walk, PathPlanExecutor.walkerBridgeImpl, FlightSegmentExecutor.INSTANCE.getWalkConfig()
            )
            : null;
        if (walkContext == null) {
            self.handleThe(PathPlanExecutor.TravelMode.WALK, "No walk to " + walkTarget.getTargetPosition());
            return;
        }

        MovementPathExecutor.INSTANCE.handleWalkPlanContext(
            walkContext,
            self.resolveActivePlanSession(settings, isLastSegment, self.hasPlanExecutorSafe(), sessionToken)
        );
    }

    private static void executeFlySegment(
        PathPlanExecutor self,
        PathSegment.Fly fly,
        boolean isLastSegment,
        int sessionToken
    ) {
        if (fly.getPoints().size() < 2) {
            self.updatePlanExecutorCached();
            return;
        }
        FlightSegmentExecutor.INSTANCE.handleFly(
            fly,
            self.resolveTravelMode(sessionToken, isLastSegment, MovementPathExecutor.INSTANCE.getWalkConfig(), false)
        );
    }

    private static void executeEtherwarpSegment(
        PathPlanExecutor self,
        PathSegment.Etherwarp etherwarp,
        PathfindingEngine.Settings settings,
        boolean isLastSegment,
        int sessionToken
    ) {
        if (settings.getEtherwarp().isActive()) {
            self.handleEtherwarpNow(etherwarp, settings, isLastSegment, sessionToken);
        } else {
            self.handleEtherwarp(etherwarp, settings, isLastSegment, sessionToken);
        }
    }

    private static void executeAotvSegment(
        PathPlanExecutor self,
        PathSegment.Aotv aotv,
        PathfindingEngine.Settings settings,
        int sessionToken
    ) {
        if (aotv.getTeleports().isEmpty()) {
            self.updatePlanExecutorCached();
            return;
        }
        AotvChainExecutor.INSTANCE.handleItems(
            aotv.getTeleports(),
            self.resolveTravelModeGrouping(aotv, settings, PathPlanExecutor.counter, sessionToken)
        );
    }

    static void handlePlan(PathPlanExecutor self, PathPlan pathPlan, Function1 callback) {
        PathPlanExecutor.active = false;
        boolean wasSecondaryActive = PathPlanExecutor.secondaryActive;
        PathPlanExecutor.secondaryActive = false;
        if (wasSecondaryActive && !pathPlan.isFound() && self.canPlan(pathPlan)) {
            return;
        }

        if (self.isPlan(pathPlan, callback)) {
            return;
        }

        if (!invokePlanLifecycleCallbacks(pathPlan)) {
            return;
        }

        logPlanDetails(self, pathPlan);
        if (pathPlan.isFound()) {
            handleFoundPlan(self, pathPlan, callback);
        } else {
            handleMissingPlan(self, pathPlan);
        }
    }

    private static boolean invokePlanLifecycleCallbacks(PathPlan pathPlan) {
        if (PathPlanExecutor.handlerCallback != null) {
            Function1 oneShotCallback = PathPlanExecutor.handlerCallback;
            PathPlanExecutor.handlerCallback = null;
            oneShotCallback.invoke(pathPlan);
            if (!PathPlanExecutor.INSTANCE.isRunning()) {
                return false;
            }
        }

        Function1 sessionCallback = PathPlanExecutor.activePlanSession != null
            ? PathPlanExecutor.activePlanSession.getActiveHandlerCallback()
            : null;
        if (sessionCallback == null) {
            return true;
        }
        sessionCallback.invoke(pathPlan);
        return PathPlanExecutor.INSTANCE.isRunning();
    }

    private static void logPlanDetails(PathPlanExecutor self, PathPlan pathPlan) {
        String ticksFormatted = String.format("%.0f", pathPlan.getTicks());
        PathfinderSessionLogger.INSTANCE.applyText(
            "Plan " + pathPlan.getStop() + " (" + pathPlan.getStop().getLabel() + "): "
                + pathPlan.getSegments().size() + " segments, " + ticksFormatted + " ticks, "
                + pathPlan.getExpanded() + " expanded"
        );
        PathfinderSessionLogger.INSTANCE.applyText("  mode mix: " + self.formatText(pathPlan));

        int index = 0;
        for (Object item : pathPlan.getSegments()) {
            int segmentIndex = index++;
            if (segmentIndex < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            PathSegment segment = (PathSegment) item;
            PathfinderSessionLogger.INSTANCE.applyText(
                "  segment " + (segmentIndex + 1) + ": " + PathPlanExecutor.INSTANCE.formatTextSecondary(segment)
            );
        }
    }

    private static void handleFoundPlan(PathPlanExecutor self, PathPlan pathPlan, Function1 callback) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && self.canLocalPlayer(player)) {
            PathPlanExecutor.currentActive = false;
        }

        PathPlanExecutor.latestCounter++;
        if (pathPlan.getSegments().isEmpty()) {
            self.updatePlanExecutorFallback();
            return;
        }

        PathPlanExecutor.plan = pathPlan;
        PathPlanExecutor.counter = 0;
        PathPlanExecutor.activeCounter = 0;
        PathfindingEngine.Settings settings = PathPlanExecutor.activePlanSession;
        if (settings == null) {
            return;
        }

        PathSegment firstSegment = (PathSegment) CollectionsKt.first(pathPlan.getSegments());
        if (callback != null && firstSegment instanceof PathSegment.Walk walk && MovementPathExecutor.INSTANCE.isRunning()) {
            continueRunningWalkWithReplan(self, pathPlan, walk, settings, callback);
        } else {
            self.updatePlanExecutorDirect();
        }
    }

    private static void continueRunningWalkWithReplan(
        PathPlanExecutor self,
        PathPlan pathPlan,
        PathSegment.Walk walk,
        PathfindingEngine.Settings settings,
        Function1 callback
    ) {
        boolean isSingleSegment = pathPlan.getSegments().size() == 1;
        VecPathTarget walkTarget = self.resolveVecPathTarget(walk, isSingleSegment);
        MovementPathExecutor.WalkPlanContext walkContext = PathPlanExecutor.pathReplanCoordinator != null
            ? PathReplanCoordinator.resolveComponent(
                PathPlanExecutor.pathReplanCoordinator,
                walkTarget,
                walk,
                PathPlanExecutor.walkerBridgeImpl,
                null,
                8,
                null
            )
            : null;
        if (walkContext == null) {
            self.handleThe(PathPlanExecutor.TravelMode.WALK, "No walk to " + walkTarget.getTargetPosition());
            return;
        }

        PathPlanExecutor.walkerBridgeImpl.setPathGoal(walkTarget);
        PathPlanExecutor.vecPathTarget = walkTarget;
        PathPlanExecutor.pendingCounter = PathPlanExecutor.latestCounter;
        callback.invoke(walkContext.getWalkRoute());
        if (MovementPathExecutor.INSTANCE.isRunning()) {
            MovementPathExecutor.INSTANCE.settingsNow(
                self.resolveActivePlanSession(
                    settings,
                    isSingleSegment,
                    self.hasPlanExecutorSafe(),
                    PathPlanExecutor.latestCounter
                )
            );
        }
        if (PathPlanExecutor.nextActive) {
            PathPlanExecutor.handlePathPlanExecutor(self, "the goal moved", false, null, false, null, 30, null);
        }
    }

    private static void handleMissingPlan(PathPlanExecutor self, PathPlan pathPlan) {
        if (PathPlanExecutor.nextActive) {
            PathPlanExecutor.handlePathPlanExecutor(self, "the goal moved", false, null, false, null, 30, null);
            return;
        }

        if (pathPlan.getStop() == PathSearchStatus.BUDGET
            && pathPlan.getSegments().isEmpty()
            && PathPlanExecutor.cachedCounter < 2) {
            PathPlanExecutor.cachedCounter++;
            PathPlanExecutor.handlePathPlanExecutor(
                self,
                "out of budget, its jumps worked out are kept",
                false,
                null,
                false,
                null,
                30,
                null
            );
            return;
        }

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (PathPlanExecutor.currentActive && player != null && !self.canLocalPlayer(player)) {
            PathfinderSessionLogger.INSTANCE.applyText("No plan from the air: trying again once down");
            PathPlanExecutor.primaryActive = true;
            return;
        }

        maybeLogWalkOnlyNoPathError(self, player);
        self.handleTextNow("No plan: " + pathPlan.getStop().getLabel());
    }

    private static void maybeLogWalkOnlyNoPathError(PathPlanExecutor self, LocalPlayer player) {
        PathPlanner.Target target = PathPlanExecutor.travelModeGrouping;
        boolean showNoPathError = PathPlanExecutor.activePlanSession == null
            || PathPlanExecutor.activePlanSession.isShowNoPathError();
        if (target != null && target.getModes().isWalkOnly() && player != null && showNoPathError) {
            NebulaChatLogger.processTextPrimary(
                "Path is empty! Attempted to pathfind from "
                    + self.formatTextAlt(player.position())
                    + " to "
                    + self.formatTextAlt(target.getGoal())
            );
        }
    }

    static boolean isPlan(PathPlanExecutor self, PathPlan pathPlan, Function1 callback) {
        return PathPlanSegmentHelpers.isPlan(self, pathPlan, callback);
    }

    static AotvChainExecutor.Settings resolveTravelModeGrouping(
        PathPlanExecutor self,
        PathSegment.Aotv aotv,
        PathfindingEngine.Settings settings,
        int idx,
        int offset
    ) {
        return PathPlanSegmentHelpers.resolveTravelModeGrouping(self, aotv, settings, idx, offset);
    }

    static boolean hasPlanExecutorNow(PathPlanExecutor self) {
        return PathPlanSegmentHelpers.hasPlanExecutorNow(self);
    }

    static String formatTextSecondary(PathPlanExecutor self, PathSegment pathSegment) {
        return PathPlanSegmentHelpers.formatTextSecondary(self, pathSegment);
    }

    static List collectItems(PathPlanExecutor self, Vec3 vec, String str, boolean flag) {
        return PathPlanSegmentHelpers.collectItems(self, vec, str, flag);
    }

    static void onStart(PathPlanExecutor self, ClientTickEvent.Start start) {
        if (!self.isRunning()) {
            return;
        }

        if (PathPlanExecutor.activeTargetPos != null) {
            BlockPos landedPos = PathPlanExecutor.activeTargetPos;
            PathPlanExecutor.activeTargetPos = null;
            PathPlanExecutor.INSTANCE.handleItLanded(landedPos);
        }

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }

        if ((AotvChainExecutor.INSTANCE.isRunning() || PathPlanExecutor.active) && self.hasPlanExecutor()) {
            PathfinderSessionLogger.INSTANCE.applyText(
                "On the goal at " + self.formatTextAlt(player.position()) + " while the plan went on: done"
            );
            self.updatePlanExecutorFallback();
            return;
        }

        ZeroPingEtherwarpController.Outcome failedOutcome = PathPlanExecutor.currentActivePlanSession;
        if (failedOutcome != null) {
            handleFailedZeroPingPrediction(player, failedOutcome);
            return;
        }

        tickActivePlanExecution(self, player);
    }

    private static void handleFailedZeroPingPrediction(
        LocalPlayer player,
        ZeroPingEtherwarpController.Outcome outcome
    ) {
        if (ZeroPingEtherwarpController.INSTANCE.checkTimestamp()) {
            return;
        }

        PathPlanExecutor.currentActivePlanSession = null;
        PathfinderSessionLogger.INSTANCE.applyText(
            "Going on from " + PathPlanExecutor.INSTANCE.formatTextAlt(player.position()) + " after the failed prediction"
        );
        if (outcome == ZeroPingEtherwarpController.Outcome.NO_MANA) {
            PathPlanExecutor.INSTANCE.updatePlanExecutorSafe();
        } else {
            PathPlanExecutor.INSTANCE.handleThe(
                PathPlanExecutor.TravelMode.ETHERWARP,
                "a predicted warp failed: " + outcome.getText()
            );
        }
    }

    private static void tickActivePlanExecution(PathPlanExecutor self, LocalPlayer player) {
        if (PathPlanExecutor.pendingActive && !ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
            PathPlanExecutor.pendingActive = false;
            self.updatePlanExecutorDirect();
        }

        if (PathPlanExecutor.targetActive && !ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
            PathPlanExecutor.targetActive = false;
            self.updatePlanExecutor();
        }

        if (!self.isRunning()) {
            return;
        }

        if (PathPlanExecutor.selectedIndex >= 0) {
            self.handleLocalPlayer(player);
        }

        if (PathPlanExecutor.lastTimestamp != 0L) {
            self.updatePlanExecutorNow();
        }

        if (self.isRunning() && PathPlanExecutor.primaryActive && self.canLocalPlayer(player)) {
            PathPlanExecutor.primaryActive = false;
            PathPlanExecutor.handlePathPlanExecutor(self, "down after running out of mana", false, null, false, null, 30, null);
        }

        if (self.isRunning()
            && MovementPathExecutor.INSTANCE.isRunning()
            && PathPlanExecutor.vecPathTarget != null
            && !PathPlanExecutor.active) {
            self.handleLocalPlayerNow(player);
        }
    }

    static Vec3 resolvePosition(PathPlanExecutor self) {
        return PathPlanSegmentHelpers.resolvePosition(self);
    }

    static String formatText(PathPlanExecutor self, PathPlan pathPlan) {
        return PathPlanSegmentHelpers.formatText(self, pathPlan);
    }
}
