package zip.nebula.client.util.pathfinding.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpPathConfig;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpWaypoint;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PathPlanExecutor;
import zip.nebula.client.util.pathfinding.search.PathPlanner;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PathSearchDiagnostics;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.search.PlanRequest;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
import zip.nebula.client.util.pathfinding.settings.WarpSettings;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

/** Extracted helper routines for {@link PathfindingEngine}. */
final class PathfindingEngineTasks {
    private PathfindingEngineTasks() {
    }

    static void handlePathOptions(
            PathfindingEngine self,
            SpatialTarget spatialTarget,
            PathTravelModes pathTravelModes,
            PathfindingEngine.Settings settings,
            PathfindingEngine.PrefetchedTrip prefetchedTrip
    ) {
        if (isMatchingActiveTarget(self, spatialTarget, pathTravelModes)) {
            refreshExistingTargetSettings(self, spatialTarget, settings, prefetchedTrip);
            return;
        }
        String failureReason = self.formatNoPlayer(pathTravelModes);
        if (failureReason != null) {
            failNavigationStart(self, settings, prefetchedTrip, failureReason);
            return;
        }
        startNewPathSession(self, spatialTarget, pathTravelModes, settings, prefetchedTrip);
    }

    private static boolean isMatchingActiveTarget(
            PathfindingEngine self,
            SpatialTarget spatialTarget,
            PathTravelModes pathTravelModes
    ) {
        return self.hasPathfindingEngine()
                && Objects.equals(spatialTarget, PathfindingEngine.pathOptions)
                && Objects.equals(pathTravelModes, PathfindingEngine.activeTravelModes);
    }

    private static void refreshExistingTargetSettings(
            PathfindingEngine self,
            SpatialTarget spatialTarget,
            PathfindingEngine.Settings settings,
            PathfindingEngine.PrefetchedTrip prefetchedTrip
    ) {
        if (prefetchedTrip != null) {
            prefetchedTrip.updatePrefetchedTrip();
        }
        PathfindingEngine.pathOptions = spatialTarget;
        PathfindingEngine.settings = settings;
        PathPlanExecutor.INSTANCE.settings(self.resolveSettings());
    }

    private static void failNavigationStart(
            PathfindingEngine self,
            PathfindingEngine.Settings settings,
            PathfindingEngine.PrefetchedTrip prefetchedTrip,
            String failureReason
    ) {
        if (prefetchedTrip != null) {
            prefetchedTrip.updatePrefetchedTrip();
        }
        self.updatePathfindingEngineNow();
        Function1 handlerCallback = settings.getHandlerCallback();
        if (handlerCallback != null) {
            handlerCallback.invoke(failureReason);
        }
    }

    private static void startNewPathSession(
            PathfindingEngine self,
            SpatialTarget spatialTarget,
            PathTravelModes pathTravelModes,
            PathfindingEngine.Settings settings,
            PathfindingEngine.PrefetchedTrip prefetchedTrip
    ) {
        Vec3 targetPosition = spatialTarget.getTargetPosition();
        PathTravelModes resolvedModes = PathfindingEngine.resolveTravelModes(
                self,
                pathTravelModes,
                targetPosition,
                null,
                4,
                null
        );
        float targetRadius = self.resolveSettings(settings);
        PathReplanCoordinator replanCoordinator = prefetchedTrip != null
                ? prefetchedTrip.computePathReplanCoordinator(targetPosition, resolvedModes, targetRadius)
                : null;

        PathfindingEngine.pathOptions = spatialTarget;
        PathfindingEngine.activeTravelModes = pathTravelModes;
        PathfindingEngine.settings = settings;
        PathfindingEngine.targetPosition = targetPosition;
        PathfindingEngine.warpSettings = null;
        PathfindingEngine.counter++;

        PathSearchDiagnostics.PrimaryPositionEntry diagnosticEntry = null;
        if (resolvedModes.isWalkOnly()) {
            diagnosticEntry = prepareWalkOnlyEntry(self, targetPosition, settings, replanCoordinator);
            if (diagnosticEntry == null) {
                return;
            }
        }

        PathPlanner.Target target = new PathPlanner.Target(targetPosition, resolvedModes, targetRadius);
        PathReplanCoordinator coordinator = replanCoordinator != null
                ? replanCoordinator
                : new PathReplanCoordinator(diagnosticEntry);
        PathPlanExecutor.ActivePlanSession session = new PathPlanExecutor.ActivePlanSession(target, coordinator);
        PathPlanExecutor.INSTANCE.handleActivePlanSession(session, self.resolveSettings());
    }

    private static PathSearchDiagnostics.PrimaryPositionEntry prepareWalkOnlyEntry(
            PathfindingEngine self,
            Vec3 targetPosition,
            PathfindingEngine.Settings rawSettings,
            PathReplanCoordinator replanCoordinator
    ) {
        PathfindingEngine.Settings activeSettings = self.resolveSettings();
        PathSearchDiagnostics.PrimaryPositionEntry entry = PathSearchDiagnostics.INSTANCE.resolvePosition(targetPosition);
        Integer maxY = rawSettings.getWalk().getMaxY();
        if (maxY != null && !(entry.getSecondaryPosition().y <= (double) maxY.intValue())) {
            int limitY = maxY.intValue();
            PathfinderSessionLogger.INSTANCE.applyText(
                    "Destination " + entry.getSecondaryPosition() + " is above maxY " + limitY + ", failing"
            );
            cancelCoordinatorAndExecutor(replanCoordinator);
            PathfindingEngine.INSTANCE.handleTextNow(PathfindingEngine.counter, "The destination is above y " + limitY);
            return null;
        }
        if (MovementPathExecutor.INSTANCE.isPathGoal(new VecPathTarget(targetPosition), activeSettings)) {
            cancelCoordinatorAndExecutor(replanCoordinator);
            MovementPathExecutor.INSTANCE.settings(activeSettings);
            return null;
        }
        return entry;
    }

    private static void cancelCoordinatorAndExecutor(PathReplanCoordinator replanCoordinator) {
        if (replanCoordinator != null) {
            replanCoordinator.updateReplanCoordinatorSafe();
        }
        PathPlanExecutor.INSTANCE.stopIfRunning();
    }

    static EtherwarpPlanResult resolveComponent(PathfindingEngine self, PathPlan pathPlan) {
        List<EtherwarpWaypoint> waypoints = extractEtherwarpWaypoints(pathPlan);
        if (pathPlan.isFound()) {
            return new EtherwarpPlanResult.Success(waypoints);
        }
        if (pathPlan.getStop() == PathSearchStatus.NOT_READY) {
            return new EtherwarpPlanResult.Failed("The pathfinder has no world yet");
        }
        if (!waypoints.isEmpty()) {
            return new EtherwarpPlanResult.Partial(waypoints, pathPlan.getStop().getLabel());
        }
        return new EtherwarpPlanResult.Failed("No warps: " + pathPlan.getStop().getLabel());
    }

    private static List<EtherwarpWaypoint> extractEtherwarpWaypoints(PathPlan pathPlan) {
        List<EtherwarpTeleport> teleports = new ArrayList<>();
        for (Object segment : pathPlan.getSegments()) {
            if (segment instanceof PathSegment.Etherwarp etherwarp) {
                CollectionsKt.addAll(teleports, etherwarp.getTeleports());
            }
        }
        List<EtherwarpWaypoint> waypoints = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(teleports, 10));
        int index = 0;
        for (EtherwarpTeleport teleport : teleports) {
            int currentIndex = index++;
            if (currentIndex < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            waypoints.add(new EtherwarpWaypoint(
                    teleport.getTarget(),
                    teleport.getRotation().getYaw(),
                    teleport.getRotation().getPitch(),
                    currentIndex
            ));
        }
        return waypoints;
    }

    static void handleComponent(
            PathfindingEngine self,
            DungeonRouteSegmentProvider primaryProvider,
            EtherwarpPathConfig pathConfig,
            WarpSettings warpSettings,
            DungeonRouteSegmentProvider fallbackProvider,
            EtherwarpPlanResult priorResult
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        if (!primaryProvider.isPathAvailable()) {
            handleUnavailableRouteProvider(self, pathConfig, warpSettings, fallbackProvider, priorResult);
            return;
        }
        if (PathfindingEngine.ACTIVE) {
            self.handleWarpSettings(
                    warpSettings,
                    new EtherwarpPlanResult.Failed("Not enough Soulflow"),
                    priorResult,
                    "Not enough Soulflow"
            );
            return;
        }
        String travelError = self.formatNoPlayer(PathfindingEngine.travelModes);
        if (travelError != null) {
            PathfindingEngine.INSTANCE.handleWarpSettings(
                    warpSettings,
                    new EtherwarpPlanResult.Failed(travelError),
                    priorResult,
                    travelError
            );
            return;
        }
        launchDungeonEtherwarpSession(
                self,
                player,
                primaryProvider,
                pathConfig,
                warpSettings,
                fallbackProvider,
                priorResult
        );
    }

    private static void handleUnavailableRouteProvider(
            PathfindingEngine self,
            EtherwarpPathConfig pathConfig,
            WarpSettings warpSettings,
            DungeonRouteSegmentProvider fallbackProvider,
            EtherwarpPlanResult priorResult
    ) {
        if (fallbackProvider != null) {
            self.handleComponent(fallbackProvider, pathConfig, warpSettings, null, EtherwarpPlanResult.Impossible.INSTANCE);
            return;
        }
        self.handleWarpSettings(warpSettings, EtherwarpPlanResult.Impossible.INSTANCE, priorResult, "Goal is impossible");
    }

    private static void launchDungeonEtherwarpSession(
            PathfindingEngine self,
            LocalPlayer player,
            DungeonRouteSegmentProvider primaryProvider,
            EtherwarpPathConfig pathConfig,
            WarpSettings warpSettings,
            DungeonRouteSegmentProvider fallbackProvider,
            EtherwarpPlanResult priorResult
    ) {
        List segments = primaryProvider.buildPathSegments();
        Vec3 goalPos = self.resolvePosition(segments);
        if (goalPos == null) {
            goalPos = player.position();
        }
        PathPlanner.Target target = new PathPlanner.Target(
                goalPos,
                PathfindingEngine.travelModes,
                0.0F,
                segments,
                PathPlanner.INSTANCE.getDungeonNoTeleportZones()
        );
        PathfindingEngine.pathOptions = null;
        PathfindingEngine.warpSettings = warpSettings;
        int sessionId = ++PathfindingEngine.counter;
        BooleanRef foundFlag = new BooleanRef();
        long timeoutDuration = DurationKt.toDuration(pathConfig.getTimeout(), DurationUnit.SECONDS);
        EtherwarpSettings etherwarpSettings = new EtherwarpSettings(
                warpSettings.isPrimaryActive(),
                warpSettings.getRotationSettings().getDurationModifier(),
                warpSettings.getLastTimestamp(),
                warpSettings.isPredict(),
                warpSettings.isActive(),
                warpSettings.isCurrentActive(),
                null
        );
        Runnable onSuccess = () -> PathfindingEngine.handleWarpSettings(sessionId, warpSettings);
        Function1 onFailure = err -> PathfindingEngine.handleBooleanRef(
                sessionId,
                foundFlag,
                fallbackProvider,
                pathConfig,
                warpSettings,
                (String) err
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
                onSuccess,
                onFailure,
                timeoutDuration,
                etherwarpSettings
        );
        PathfindingEngine.component = null;
        Function1 onPlanReady = plan -> PathfindingEngine.handleBooleanRef(
                foundFlag,
                fallbackProvider,
                priorResult,
                warpSettings,
                (PathPlan) plan
        );
        PathPlanExecutor.ActivePlanSession session = new PathPlanExecutor.ActivePlanSession(
                target,
                new PathReplanCoordinator(null, 1, null),
                onPlanReady
        );
        PathPlanExecutor.INSTANCE.handleActivePlanSession(session, settings);
    }

    static PathTravelModes resolveTravelModes(
            PathfindingEngine self,
            PathTravelModes requestedModes,
            Vec3 goalPos,
            Vec3 explicitStartPos
    ) {
        PathTravelModes normalized = self.resolveTravelModesNow(requestedModes);
        Vec3 startPos = explicitStartPos != null ? explicitStartPos : currentPlayerPosition();
        boolean closeGoal = (startPos != null ? startPos.distanceTo(goalPos) : 0.0) < 16.0;

        boolean disableShortWalkAotv = normalized.isWalk()
                && normalized.isAotv()
                && !normalized.isFly()
                && !normalized.isEtherwarp()
                && closeGoal;
        if (disableShortWalkAotv) {
            return PathTravelModes.copyWithDefaults(normalized, false, false, false, false, false, false, 55, null);
        }

        boolean fastLocalFlight = explicitStartPos == null && isPlayerFlyingFast();
        if (normalized.isFly() && normalized.isAotv() && closeGoal && fastLocalFlight) {
            return PathTravelModes.copyWithDefaults(normalized, false, false, false, false, false, false, 55, null);
        }
        return normalized;
    }

    private static Vec3 currentPlayerPosition() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player != null ? player.position() : null;
    }

    private static boolean isPlayerFlyingFast() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        return player.getAbilities().flying && player.getDeltaMovement().horizontalDistance() > 0.3;
    }

    static PathPlan resolvePlan(PlanRequest planRequest, DoubleRef elapsedMsOut, int cancelHandle) {
        long startNanos = System.nanoTime();
        SearchBudget budget = SearchBudget.copyWithDefaults(planRequest.getBudget(), cancelHandle, 0, 0, 6, null);
        PlanRequest request = PlanRequest.copyWithDefaults(
                planRequest, null, null, null, false, 0.0F, null, null, null, null,
                0.0, 0.0, false, 0, 0, 0.0, null, false, null, 0.0, 0, null, 0.0F, null, null,
                budget, 16777215, null
        );
        PathPlan plan = PathPlanner.INSTANCE.computePlan(request);
        elapsedMsOut.element = (double) (System.nanoTime() - startNanos) / 1_000_000.0;
        return plan;
    }

    static void dispatchNoPlayer(
            PathfindingEngine self,
            SpatialTarget spatialTarget,
            PathTravelModes pathTravelModes,
            PathfindingEngine.Settings settings,
            Function1 onError,
            Function1 onPreview
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            onError.invoke("No player");
            return;
        }
        String travelError = self.formatNoPlayer(pathTravelModes);
        if (travelError != null) {
            onError.invoke(travelError);
            return;
        }
        Vec3 targetPos = spatialTarget.getTargetPosition();
        Vec3 playerPos = player.position();
        PathTravelModes resolvedModes = PathfindingEngine.resolveTravelModes(
                self,
                pathTravelModes,
                targetPos,
                null,
                4,
                null
        );
        PathPlanner.Target plannerTarget = new PathPlanner.Target(targetPos, resolvedModes, self.resolveSettings(settings));
        PlanRequest planRequest = PathPlanner.buildRequestDefault(
                PathPlanner.INSTANCE,
                plannerTarget,
                settings,
                null,
                null,
                12,
                null
        );
        DoubleRef elapsedMsRef = new DoubleRef();
        PathSearchExecutor.resolveSearchHandle(
                PathSearchExecutor.INSTANCE,
                "plan preview",
                cancelHandle -> PathfindingEngine.resolvePlan(
                        planRequest,
                        elapsedMsRef,
                        KotlinReflectBridge.unboxInt(cancelHandle)
                ),
                null,
                planRequest.getBudget().getTimeoutMs(),
                () -> PathfindingEngine.formatText(planRequest),
                false,
                plan -> PathfindingEngine.dispatchHandlerCallback(
                        onError,
                        onPreview,
                        playerPos,
                        elapsedMsRef,
                        (PathPlan) plan
                ),
                36,
                null
        );
    }

    static PathfindingEngine.Settings resolveSettings(PathfindingEngine self) {
        int sessionId = PathfindingEngine.counter;
        return PathfindingEngine.Settings.copyWithDefaults(
                PathfindingEngine.settings,
                () -> PathfindingEngine.handlePathfindingEngineNow(sessionId),
                err -> PathfindingEngine.handleText(sessionId, (String) err),
                null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false,
                131068, null
        );
    }

    static PathResult resolveWalkRoute(
            PathfindingEngine engine,
            Vec3 start,
            Vec3 goal,
            long timeout,
            Vec3 initialVelocity,
            Vec3 lookDirection,
            boolean smooth,
            boolean parkour,
            int mask,
            Object marker
    ) {
        long resolvedTimeout = (mask & 4) != 0 ? DurationKt.toDuration(3, DurationUnit.SECONDS) : timeout;
        Vec3 resolvedVelocity = (mask & 8) != 0 ? null : initialVelocity;
        Vec3 resolvedLook = (mask & 16) != 0 ? null : lookDirection;
        boolean resolvedSmooth = (mask & 32) != 0 ? PathfindingSettingsFeature.INSTANCE.getPathSmoothing() : smooth;
        boolean resolvedParkour = (mask & 64) != 0 ? false : parkour;
        return engine.resolveWalkRoute(
                start,
                goal,
                resolvedTimeout,
                resolvedVelocity,
                resolvedLook,
                resolvedSmooth,
                resolvedParkour
        );
    }

    static void handlePathOptionsAlt(
            PathfindingEngine self,
            SpatialTarget spatialTarget,
            PathTravelModes pathTravelModes,
            PathfindingEngine.Settings settings
    ) {
        PathPlanner.Target activeGrouping = PathPlanExecutor.INSTANCE.getTravelModeGrouping();
        Vec3 targetPosition = spatialTarget.getTargetPosition();
        PathTravelModes resolvedModes = PathfindingEngine.resolveTravelModes(
                self,
                pathTravelModes,
                targetPosition,
                null,
                4,
                null
        );
        boolean requiresFreshWalkCheck = resolvedModes.isWalkOnly()
                && (settings.getWalk().getMaxY() != null
                || MovementPathExecutor.INSTANCE.isPathGoal(new VecPathTarget(targetPosition), settings));

        boolean canUpdateInPlace = self.hasPathfindingEngine()
                && PathfindingEngine.warpSettings == null
                && !Objects.equals(spatialTarget, PathfindingEngine.pathOptions)
                && Objects.equals(pathTravelModes, PathfindingEngine.activeTravelModes)
                && activeGrouping != null
                && activeGrouping.getStages().isEmpty()
                && Objects.equals(PathPlanExecutor.INSTANCE.getTravelModes(), resolvedModes)
                && activeGrouping.getRadius() == self.resolveSettings(settings)
                && !requiresFreshWalkCheck;

        if (canUpdateInPlace) {
            PathfindingEngine.pathOptions = spatialTarget;
            PathfindingEngine.settings = settings;
            PathfindingEngine.targetPosition = targetPosition;
            PathPlanExecutor.INSTANCE.settings(self.resolveSettings());
            PathPlanExecutor.INSTANCE.setPosition(targetPosition);
            return;
        }
        PathfindingEngine.handlePathfindingEngineAlt(self, spatialTarget, pathTravelModes, settings, null, 8, null);
    }

    static Unit handleBooleanRef(
            BooleanRef foundFlag,
            DungeonRouteSegmentProvider fallbackProvider,
            EtherwarpPlanResult priorResult,
            WarpSettings warpSettings,
            PathPlan pathPlan
    ) {
        EtherwarpPlanResult planResult = PathfindingEngine.INSTANCE.resolveComponent(pathPlan);
        PathfindingEngine.component = planResult;
        foundFlag.element = pathPlan.isFound();
        if (!pathPlan.isFound() && fallbackProvider != null) {
            return Unit.INSTANCE;
        }
        if (priorResult != null) {
            Function1 onFallback = warpSettings.getOnFallback();
            if (onFallback != null) {
                onFallback.invoke(priorResult);
            }
        }
        Function1 activeCallback = warpSettings.getActiveHandlerCallback();
        if (activeCallback != null) {
            activeCallback.invoke(planResult);
        }
        return Unit.INSTANCE;
    }

    static Unit dispatchHandlerCallback(
            Function1 onError,
            Function1 onPreview,
            Vec3 playerPos,
            DoubleRef elapsedMsRef,
            PathPlan pathPlan
    ) {
        if (pathPlan == null) {
            onError.invoke("The plan search failed: it threw");
            return Unit.INSTANCE;
        }
        Float rawTicks = pathPlan.getTicks();
        Float validTicks = rawTicks.floatValue() >= 0.0F ? rawTicks : null;
        PathfindingEngine.Preview preview = new PathfindingEngine.Preview(
                playerPos,
                pathPlan.getSegments(),
                pathPlan.getStop(),
                validTicks,
                pathPlan.getExpanded(),
                elapsedMsRef.element
        );
        onPreview.invoke(preview);
        return Unit.INSTANCE;
    }

    static WalkPath resolveWalkPath(
            PathfindingEngine engine,
            Vec3 start,
            List points,
            float targetRadius,
            int maxNodes,
            boolean parkour,
            boolean smooth,
            int mask,
            Object marker
    ) {
        float resolvedRadius = (mask & 4) != 0 ? 0.0F : targetRadius;
        int resolvedMaxNodes = (mask & 8) != 0 ? 0 : maxNodes;
        boolean resolvedParkour = (mask & 16) != 0 ? PathfindingSettingsFeature.INSTANCE.getParkour() : parkour;
        boolean resolvedSmooth = (mask & 32) != 0 ? false : smooth;
        return engine.resolveWalkPath(
                start,
                points,
                resolvedRadius,
                resolvedMaxNodes,
                resolvedParkour,
                resolvedSmooth
        );
    }

    static void handleWarpSettings(
            PathfindingEngine self,
            WarpSettings warpSettings,
            EtherwarpPlanResult primaryResult,
            EtherwarpPlanResult fallbackResult,
            String errorMessage
    ) {
        if (fallbackResult != null) {
            Function1 onFallback = warpSettings.getOnFallback();
            if (onFallback != null) {
                onFallback.invoke(fallbackResult);
            }
        }
        Function1 activeCallback = warpSettings.getActiveHandlerCallback();
        if (activeCallback != null) {
            activeCallback.invoke(primaryResult);
        }
        NebulaChatLogger.processTextPrimary("Etherwarp path failed: " + errorMessage);
        Function1 errorCallback = warpSettings.getHandlerCallback();
        if (errorCallback != null) {
            errorCallback.invoke(errorMessage);
        }
    }

    static String formatNoPlayer(PathfindingEngine self, PathTravelModes modes) {
        if (MinecraftAccessor.getPlayer() == null) {
            return "No player";
        }
        if (!modes.isWalk() && !modes.isFly() && !modes.isEtherwarp() && !modes.isAotv()) {
            return "No way to travel: walking, flying and teleports are all off";
        }
        if (modes.isFly() && !self.hasPathfindingEngineSafe()) {
            return "Can't fly here";
        }
        if ((modes.isEtherwarp() || modes.isWarpAtEnd()) && !self.hasPathfindingEngineDirect()) {
            return "No Aspect of the Void with Etherwarp Conduit in the hotbar";
        }
        if (modes.isAotv() && !self.shouldPathfindingEngineNow()) {
            return "No Aspect of the Void or End in the hotbar";
        }
        return null;
    }

    static void handlePathfindingEngineAlt(
            PathfindingEngine engine,
            SpatialTarget target,
            PathTravelModes modes,
            PathfindingEngine.Settings settings,
            PathfindingEngine.PrefetchedTrip prefetchedTrip,
            int mask,
            Object marker
    ) {
        PathTravelModes resolvedModes = (mask & 2) != 0
                ? new PathTravelModes(false, false, false, false, false, false, 63, null)
                : modes;
        PathfindingEngine.Settings resolvedSettings = (mask & 4) != 0
                ? new PathfindingEngine.Settings(
                        null, null, null, 0.0, null, null, 0.0, false, 0L,
                        null, null, null, null, null, null, null, false, 131071, null
                )
                : settings;
        PathfindingEngine.PrefetchedTrip resolvedTrip = (mask & 8) != 0 ? null : prefetchedTrip;
        engine.handlePathOptions(target, resolvedModes, resolvedSettings, resolvedTrip);
    }

    static Vec3 resolvePosition(PathfindingEngine self, List targets) {
        EtherwarpTarget lastTarget = (EtherwarpTarget) CollectionsKt.lastOrNull(targets);
        if (lastTarget == null) {
            return null;
        }
        BlockPos firstBlock = (BlockPos) CollectionsKt.firstOrNull(lastTarget.getBlocks());
        if (firstBlock != null) {
            return WorldUtils.topCenterOf(firstBlock);
        }
        AABB firstRegion = (AABB) CollectionsKt.firstOrNull(lastTarget.getRegions());
        return firstRegion != null ? firstRegion.getCenter() : null;
    }

    static Unit handleBooleanRef(
            int sessionId,
            BooleanRef foundFlag,
            DungeonRouteSegmentProvider fallbackProvider,
            EtherwarpPathConfig pathConfig,
            WarpSettings warpSettings,
            String errorMessage
    ) {
        if (sessionId != PathfindingEngine.counter) {
            return Unit.INSTANCE;
        }
        PathfindingEngine.warpSettings = null;
        if (!foundFlag.element && fallbackProvider != null) {
            PathfindingEngine.INSTANCE.handleComponent(
                    fallbackProvider,
                    pathConfig,
                    warpSettings,
                    null,
                    PathfindingEngine.component
            );
            return Unit.INSTANCE;
        }
        NebulaChatLogger.processTextPrimary("Etherwarp path failed: " + errorMessage);
        Function1 errorCallback = warpSettings.getHandlerCallback();
        if (errorCallback != null) {
            errorCallback.invoke(errorMessage);
        }
        return Unit.INSTANCE;
    }

    static boolean canPathfindingEngine(
            PathfindingEngine engine,
            Vec3 start,
            Vec3 goal,
            int maxNodes,
            float radius,
            boolean parkour,
            int mask,
            Object marker
    ) {
        int resolvedMaxNodes = (mask & 4) != 0 ? 32000 : maxNodes;
        float resolvedRadius = (mask & 8) != 0 ? 0.0F : radius;
        boolean resolvedParkour = (mask & 16) != 0 ? false : parkour;
        return engine.canPosition(start, goal, resolvedMaxNodes, resolvedRadius, resolvedParkour);
    }
}
