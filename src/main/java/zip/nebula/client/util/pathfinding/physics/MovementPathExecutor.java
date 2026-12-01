package zip.nebula.client.util.pathfinding.physics;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationSampler;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathExecutorProfiler;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.StaticSpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
import zip.nebula.client.util.pathfinding.walk.PathWalkerBridge;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.pathfinding.walk.WalkProgress;
import zip.nebula.client.util.pathfinding.walk.WalkSessionContext;
public final class MovementPathExecutor extends SubTaskBase {

    public static final MovementPathExecutor INSTANCE = new MovementPathExecutor();

    public static StaticSpatialTarget pathGoal;

    public static PathfindingEngine.Settings component;

    public static Vec3 targetPosition;

    public static boolean active;

    public static PathWalkerBridge pathWalkerBridge;

    public static WalkSessionContext walkSessionContext;

    public static boolean currentActive;

    public static boolean primaryActive;

    public static int counter;

    public static Vec3 activeTargetPosition;

    public static long lastTimestamp;

    public static boolean secondaryActive;

    public static boolean cachedActive;

    public static boolean nextActive;

    public static MovementPathExecutor.AppliedRotation appliedRotation;

    public static MovementPathExecutor.AppliedRotation activeAppliedRotation;

    public static long activeLastTimestamp = -1L;

    public static long currentLastTimestamp;

    public static boolean pendingActive;

    public static MovementInputDriver walkConfig;

    public static long primaryLastTimestamp = -1L;

    public static Double factor;

    public static final RotationSampler activeComponent = MovementPathExecutor::resolveRotationNow;

    public static long secondaryLastTimestamp = -1L;

    public final void setPathExecutor(long longVal) {
        lastTimestamp = System.currentTimeMillis() + NebulaRuntime.resolveTimestamp(longVal);
        RotationController.INSTANCE.resetState(activeComponent);
        handleMovementPathExecutor(this, false, 1, null);
        PathfinderSessionLogger.INSTANCE.applyText("Rotation locked for " + KotlinStdlib.durationInWholeMillis(longVal) + "ms");
    }

    private void handleWalkPathExecutor(WalkPathExecutor walkPathExecutor) {
        MovementInputDriver.TickRotation secondaryNestedState = walkPathExecutor.getMovementDriver().getSecondaryNestedState();
        if (secondaryNestedState.isActive() && this.hasWalkPathExecutor(walkPathExecutor) && !(MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen)) {
            secondaryLastTimestamp = currentLastTimestamp;
            RotationController.INSTANCE.processTargetAlt(new Rotation(secondaryNestedState.getFactor(), secondaryNestedState.getFactorPrimary()), new RotationSettings(activeComponent));
        }
    }

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        if (post.getPacket() instanceof ClientboundPlayerPositionPacket) {
            if (this.isRunning() && walkSessionContext != null) {
                if (cachedActive) {
                    nextActive = true;
                } else {
                    secondaryActive = true;
                }
            }
            cachedActive = false;
        }
    }

    public final void handlePathGoal(StaticSpatialTarget staticSpatialTarget, PathfindingEngine.Settings settings) {
        MovementPathExecutor.AppliedRotation appliedRotation2 = resolveAppliedRotation(this, settings, 0L, 2, null);
        this.stopIfRunning();
        activeAppliedRotation = appliedRotation2;
        activeLastTimestamp = PathSearchExecutor.INSTANCE.getLastTimestamp();
        pathGoal = staticSpatialTarget;
        component = settings;
        currentActive = true;
        this.setRunning(true);
        this.updatePathExecutorNow();
    }

    public final void settings(PathfindingEngine.Settings settings) {
        PathfinderSessionLogger.INSTANCE.applyText("Player already within reach distance, finishing immediately");
        this.stopIfRunning();
        Runnable callback = settings.getCallback();
        if (callback != null) {
            callback.run();
        }
    }

    @Override
    public void stopTask() {
        if (walkSessionContext != null) {
            WalkPathExecutor pathWalker = walkSessionContext.getPathWalker();
            if (pathWalker != null) {
                WalkPathExecutor walkPathExecutor = pathWalker;
                pathWalker = INSTANCE.isRunning() && INSTANCE.hasWalkPathExecutor(walkPathExecutor) ? walkPathExecutor : null;
                if (pathWalker != null) {
                    MovementInputDriver movementDriver = pathWalker.getMovementDriver();
                    if (movementDriver != null) {
                        MovementInputDriver movementInputDriver = movementDriver;
                        MovementInputDriver movementInputDriver2;
                        if (secondaryLastTimestamp >= currentLastTimestamp - 1L) {
                            movementInputDriver2 = movementInputDriver;
                        } else {
                            MovementInputDriver movementDriver2 = movementInputDriver.getMovementDriver();
                            movementDriver2.processTarget();
                            movementInputDriver2 = movementDriver2;
                        }
                        walkConfig = movementInputDriver2;
                        primaryLastTimestamp = PathSearchExecutor.INSTANCE.getLastTimestamp();
                    }
                }
            }
        }
        appliedRotation = null;
        activeAppliedRotation = null;
        RotationController.INSTANCE.resetState(activeComponent);
        pendingActive = false;
        pathGoal = null;
        if (pathWalkerBridge != null) {
            pathWalkerBridge.cancelPath();
        }
        pathWalkerBridge = null;
        walkSessionContext = null;
        currentActive = false;
        primaryActive = false;
        int idx = counter++;
        activeTargetPosition = null;
        active = false;
        PathfinderSessionLogger.INSTANCE.processTargetPrimary();
        secondaryActive = false;
        nextActive = false;
        cachedActive = false;
        targetPosition = null;
        if (this.isRunning()) {
            boolean flag;
            label58: {
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                if (component != null) {
                    WalkSettings walk = component.getWalk();
                    if (walk != null) {
                        flag = walk.isContinueSneakWhenDone();
                        break label58;
                    }
                }
                flag = false;
            }
            if (flag) {
                MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
            }
            PathExecutorProfiler.INSTANCE.updateExecutorProfilerSafe();
        }
        this.setRunning(false);
        component = null;
        super.stopTask();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.handleWalkPlanContext((MovementPathExecutor.WalkPlanContext) obj, (PathfindingEngine.Settings) obj2);
    }

    private void handleItems(List list) {
        if (pathWalkerBridge == null) {
            this.handleText("No walk from where the player is");
        } else {
            PathWalkerBridge pathWalkerBridge2 = pathWalkerBridge;
            MovementPathExecutor.AppliedRotation appliedRotation2;
            if (component != null) {
                PathfindingEngine.Settings settings = component;
                appliedRotation2 = INSTANCE.resolveAppliedRotation(settings, currentLastTimestamp - 1L);
            } else {
                appliedRotation2 = null;
            }
            MovementPathExecutor.AppliedRotation appliedRotation3 = appliedRotation2;
            long lastTimestamp2 = PathSearchExecutor.INSTANCE.getLastTimestamp();
            counter++;
            int idx = counter;
            primaryActive = true;
            pathWalkerBridge2.followPath(list, ((kotlin.jvm.functions.Function1) pathResult -> MovementPathExecutor.handlePathWalkerBridge(idx, pathWalkerBridge2, appliedRotation3, lastTimestamp2, (PathResult) pathResult)));
        }
    }

    public final PathfindingEngine.Settings getComponent() {
        return component;
    }

    public final MovementInputDriver getWalkConfig() {
        MovementInputDriver movementInputDriver = walkConfig;
        movementInputDriver = primaryLastTimestamp == PathSearchExecutor.INSTANCE.getLastTimestamp() ? movementInputDriver : null;
        walkConfig = null;
        return movementInputDriver;
    }

    public static void handleMovementPathExecutor(MovementPathExecutor movementPathExecutor, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = true;
        }
        movementPathExecutor.handlePathExecutor(flag);
    }

    private PathResult resolveWalkRoute(PathResult pathResult, Vec3 vec, StaticSpatialTarget staticSpatialTarget) {
        PathResult pathResult2 = PathGeometryHelper.INSTANCE.trimPassedStartNode(pathResult, vec);
        if (staticSpatialTarget instanceof VecPathTarget && !pathResult2.getKeynodes().isEmpty()) {
            Vec3 targetPosition2 = ((VecPathTarget) staticSpatialTarget).getTargetPosition();
            if (PathGeometryHelper.INSTANCE.isStandingOnSurface(targetPosition2) && PathGeometryHelper.INSTANCE.hasStandingClearance(targetPosition2)) {
                KeyNode keyNode = (KeyNode) CollectionsKt.last(pathResult2.getKeynodes());
                return keyNode.getX() == targetPosition2.x && keyNode.getY() == targetPosition2.y && keyNode.getZ() == targetPosition2.z ? pathResult2 : PathResult.copyWithDefaults(pathResult2, null, CollectionsKt.plus(CollectionsKt.dropLast(pathResult2.getKeynodes(), 1), keyNode.resolvePosition(targetPosition2)), null, null, null, 29, null);
            } else {
                return pathResult2;
            }
        } else {
            return pathResult2;
        }
    }

    public final boolean hasPathExecutor() {
        if (this.isRunning()) {
            boolean flag;
            label25: {
                if (walkSessionContext != null) {
                    WalkPathExecutor pathWalker = walkSessionContext.getPathWalker();
                    if (pathWalker != null) {
                        flag = pathWalker.isState();
                        break label25;
                    }
                }
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public final int getPathExecutor() {
        if (walkSessionContext != null) {
            WalkProgress walkProgress = walkSessionContext.getWalkProgress();
            if (walkProgress != null) {
                return walkProgress.getLookIndex();
            }
        }
        return 0;
    }

    private void handlePathExecutor(boolean flag) {
        if (walkSessionContext != null) {
            WalkPathExecutor pathWalker = walkSessionContext.getPathWalker();
            if (pathWalker != null) {
                WalkPathExecutor walkPathExecutor = pathWalker;
                appliedRotation = null;
                if (flag) {
                    RotationController.INSTANCE.resetState(activeComponent);
                }
                this.updatePathExecutorNow();
                walkPathExecutor.applyEnabled(flag);
                return;
            }
        }
    }

    public static void handleMovementPathExecutorAlt(MovementPathExecutor movementPathExecutor, List list, int idx, Object obj) {
        if ((idx & 1) != 0) {
            list = CollectionsKt.emptyList();
        }
        movementPathExecutor.handleItems(list);
    }

    public final Vec3 getTargetPosition() {
        return targetPosition;
    }

    private void updatePathExecutor() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (player2.onGround() || player2.isInLiquid() || player2.onClimbable() || player2.getAbilities().flying || player2.isPassenger()) {
                factor = player2.getY();
            }
        }
    }

    @Subscribe(priority = -20)
    private void onStart(ClientTickEvent.Start start) {
        int idx = ((int)(currentLastTimestamp++));
        this.updatePathExecutor();
        WalkSessionContext walkSessionContext2 = walkSessionContext;
        if (this.isRunning() && pathGoal != null && walkSessionContext2 != null && !walkSessionContext2.getItems().isEmpty()) {
            if (primaryActive) {
                RotationController.INSTANCE.resetState(activeComponent);
                this.updatePathExecutorNow();
            } else {
                long nowNanos = System.nanoTime();
                PathExecutorProfiler.INSTANCE.updateExecutorProfiler();
                try {
                    this.handleWalkSessionContext(walkSessionContext2);
                } finally {
                    if (secondaryLastTimestamp != currentLastTimestamp) {
                        RotationController.INSTANCE.resetState(activeComponent);
                    }
                    walkSessionContext2.getPathWalker().applyTimestamp(nowNanos);
                    PathExecutorProfiler.INSTANCE.handleWalkPathExecutor(nowNanos, walkSessionContext2.getPathWalker());
                }
            }
        }
    }

    private void updatePathExecutorNow() {
        if (!PathfindingEngine.INSTANCE.shouldPathfindingEngineCached()) {
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
        }
    }

    private boolean hasWalkPathExecutor(WalkPathExecutor walkPathExecutor) {
        if (walkPathExecutor.isEnabled() && this.shouldPathExecutor()) {
            boolean flag;
            label28: {
                if (component != null) {
                    WalkSettings walk = component.getWalk();
                    if (walk != null) {
                        flag = walk.isNoRotations();
                        break label28;
                    }
                }
                flag = false;
            }
            if (!flag) {
                return true;
            }
        }
        return false;
    }

    public final StaticSpatialTarget getPathGoal() {
        return pathGoal;
    }

    private void handleLocalPlayer(LocalPlayer player, PathResult pathResult, MovementPathExecutor.AppliedRotation appliedRotation2, boolean flag) {
        currentActive = false;
        activeAppliedRotation = null;
        PathGeometryHelper.INSTANCE.refreshFootPos();
        PathResult pathResult2 = this.resolveWalkRoute(pathResult, PathGeometryHelper.INSTANCE.resolveStartPos(PathGeometryHelper.INSTANCE.getLastFootPos()), pathGoal);
        MovementPathExecutor.RouteNodeWatcher.INSTANCE.updateNodeWatcher();
        PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(player.level(), player);
        playerPhysicsSimulator.applyPlayer(player);
        PathfindingEngine.Settings settings = component;
        WalkProgress walkProgress = new WalkProgress(pathGoal);
        Object obj = null;
        byte sizeDp = 16;
        Object item = null;
        WalkProgress walkProgress2 = walkProgress;
        PathfindingEngine.Settings settings2 = settings;
        WalkSessionContext walkSessionContext2 = new WalkSessionContext(playerPhysicsSimulator, settings2, pathResult2, walkProgress2, (WalkPathExecutor) item, sizeDp, (DefaultConstructorMarker) obj);
        walkSessionContext = walkSessionContext2;
        walkSessionContext2.getPathWalker().applyValue(factor);
        if (appliedRotation2 != null) {
            walkSessionContext2.getPathWalker().processTargetAlt(appliedRotation2.getCamera(), flag);
        }
        appliedRotation = appliedRotation2;
        if (appliedRotation2 != null && !flag) {
            this.handleWalkPathExecutor(walkSessionContext2.getPathWalker());
        }
    }

    public final boolean isPathGoal(StaticSpatialTarget staticSpatialTarget, PathfindingEngine.Settings settings) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            boolean flag = settings.getTargetPosition() != null && settings.isActive() && !settings.getWalk().isNoRotations();
            return !flag && player2.onGround() && player2.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4 && player2.position().distanceTo(staticSpatialTarget.getTargetPosition()) < settings.getThreshold();
        }
    }

    private Rotation resolveRotation(float floatVal) {
        if (walkSessionContext != null) {
            WalkPathExecutor pathWalker = walkSessionContext.getPathWalker();
            if (pathWalker != null) {
                WalkPathExecutor walkPathExecutor = pathWalker;
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player == null) {
                    return null;
                }
                LocalPlayer player2 = player;
                if (this.isRunning() && secondaryLastTimestamp == currentLastTimestamp) {
                    MovementInputDriver.TickRotation secondaryNestedState = walkPathExecutor.getMovementDriver().getSecondaryNestedState();
                    if (!secondaryNestedState.isActive()) {
                        return null;
                    }
                    if (!secondaryNestedState.isFactor(player2.getYRot(), player2.getXRot(), MovementInputDriver.COMPANION.getFactorPrimary())) {
                        return null;
                    }
                    MovementInputDriver.Angles angles = secondaryNestedState.resolveFactor(floatVal);
                    float amount = player2.getYRot() - (secondaryNestedState.getStartYaw() + Mth.wrapDegrees(player2.getYRot() - secondaryNestedState.getStartYaw()));
                    return new Rotation(angles.getYaw() + amount, angles.getPitch());
                }
                return null;
            }
        }
        return null;
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        factor = null;
        if (this.isRunning()) {
            this.stopTask();
        }
    }

    public static final Rotation resolveRotationNow(float floatVal) {
        PathExecutorProfiler.ExecutionStage CAMERA = PathExecutorProfiler.ExecutionStage.CAMERA;
        long executorProfiler = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
        Rotation rotation;
        if (executorProfiler == Long.MIN_VALUE) {
            rotation = INSTANCE.resolveRotation(floatVal);
        } else {
            Rotation rotation2;
            try {
                rotation2 = INSTANCE.resolveRotation(floatVal);
            } finally {
                PathExecutorProfiler.INSTANCE.handleExecutionStage(CAMERA, executorProfiler);
            }
            rotation = rotation2;
        }
        return rotation;
    }

    private boolean shouldPathExecutor() {
        return !RotationController.INSTANCE.hasState() && !RotationController.INSTANCE.isStateSecondary() && System.currentTimeMillis() >= lastTimestamp;
    }

    public static MovementPathExecutor.AppliedRotation resolveAppliedRotation(MovementPathExecutor movementPathExecutor, PathfindingEngine.Settings settings, long longVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            longVal = currentLastTimestamp;
        }
        return movementPathExecutor.resolveAppliedRotation(settings, longVal);
    }

    @Subscribe
    private void onPre(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        if (packet instanceof ClientboundPlayerPositionPacket) {
            ClientboundPlayerPositionPacket clientboundPlayerPositionPacket = (packet instanceof ClientboundPlayerPositionPacket ? (ClientboundPlayerPositionPacket) packet : null);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                PositionMoveRotation positionMoveRotation = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(player2), clientboundPlayerPositionPacket.change(), clientboundPlayerPositionPacket.relatives());
                factor = positionMoveRotation.position().y;
                if (walkSessionContext != null) {
                    WalkSessionContext walkSessionContext2 = walkSessionContext;
                    WalkSessionContext walkSessionContext3 = INSTANCE.isRunning() ? walkSessionContext2 : null;
                    if (walkSessionContext3 != null) {
                        WalkPathExecutor pathWalker = walkSessionContext3.getPathWalker();
                        if (pathWalker != null) {
                            WalkPathExecutor walkPathExecutor = pathWalker;
                            pendingActive = true;
                            cachedActive = Math.abs(Mth.wrapDegrees(positionMoveRotation.yRot() - player2.getYRot())) < 0.01F && Math.abs(positionMoveRotation.xRot() - player2.getXRot()) < 0.01F && walkPathExecutor.hasPosition(positionMoveRotation.position());
                            this.handlePathExecutor(!cachedActive);
                            return;
                        }
                    }
                }
            }
        }
    }

    public final boolean hasPathExecutorNow() {
        if (this.isRunning()) {
            boolean flag;
            label25: {
                if (walkSessionContext != null) {
                    WalkPathExecutor pathWalker = walkSessionContext.getPathWalker();
                    if (pathWalker != null) {
                        flag = pathWalker.isStateInternal();
                        break label25;
                    }
                }
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public final void settingsNow(PathfindingEngine.Settings settings) {
        if (this.isRunning()) {
            component = settings;
            if (walkSessionContext != null) {
                walkSessionContext.setComponent(settings);
            }
        }
    }

    public final PathResult getWalkRoute() {
        return walkSessionContext != null ? walkSessionContext.getWalkRoute() : null;
    }

    public void handleWalkPlanContext(MovementPathExecutor.WalkPlanContext walkPlanContext, PathfindingEngine.Settings settings) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            this.stopIfRunning();
        } else {
            LocalPlayer player2 = player;
            if (this.isPathGoal(walkPlanContext.getPathGoal(), settings)) {
                if (walkPlanContext.getPathWalkerBridge() != pathWalkerBridge) {
                    walkPlanContext.getPathWalkerBridge().cancelPath();
                }
                this.settings(settings);
            } else {
                MovementPathExecutor.AppliedRotation appliedRotation2;
                if (currentActive) {
                    if (activeAppliedRotation != null) {
                        MovementPathExecutor.AppliedRotation appliedRotation3 = activeAppliedRotation;
                        appliedRotation2 = activeLastTimestamp == PathSearchExecutor.INSTANCE.getLastTimestamp() ? appliedRotation3 : null;
                    } else {
                        appliedRotation2 = null;
                    }
                } else {
                    appliedRotation2 = resolveAppliedRotation(this, settings, 0L, 2, null);
                }
                MovementPathExecutor.AppliedRotation appliedRotation4 = appliedRotation2;
                PathWalkerBridge pathWalkerBridge2 = pathWalkerBridge;
                PathWalkerBridge pathWalkerBridge3 = INSTANCE.isRunning() ? pathWalkerBridge2 : null;
                pathWalkerBridge = null;
                this.stopIfRunning();
                if (pathWalkerBridge3 != walkPlanContext.getPathWalkerBridge()) {
                    if (pathWalkerBridge3 != null) {
                        pathWalkerBridge3.cancelPath();
                    }
                }
                pathGoal = walkPlanContext.getPathGoal();
                component = settings;
                pathWalkerBridge = walkPlanContext.getPathWalkerBridge();
                PathfinderSessionLogger.INSTANCE.applyText("Walking " + walkPlanContext.getWalkRoute().getKeynodes().size() + " nodes to " + walkPlanContext.getPathGoal().getTargetPosition());
                this.handleLocalPlayer(player2, walkPlanContext.getWalkRoute(), appliedRotation4, false);
                if (appliedRotation4 == null) {
                    MovementInputDriver walkConfig2 = walkPlanContext.getWalkConfig();
                    if (walkConfig2 != null) {
                        MovementInputDriver movementInputDriver = walkConfig2;
                        if (walkSessionContext != null) {
                            WalkPathExecutor pathWalker = walkSessionContext.getPathWalker();
                            if (pathWalker != null) {
                                pathWalker.applyMovementDriver(movementInputDriver);
                            }
                        }
                    }
                }
                this.updatePathExecutorNow();
                active = true;
                this.setRunning(true);
            }
        }
    }

    private void handleWalkSessionContext(WalkSessionContext walkSessionContext2, LocalPlayer player) {
        targetPosition = walkSessionContext2.getTargetPosition();
        WalkPathExecutor pathWalker = walkSessionContext2.getPathWalker();
        PathfinderSessionLogger pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
        Vec3 vec = player.position();
        Vec3 position = walkSessionContext2.getSimPlayerState().getPosition();
        int pathIndex = walkSessionContext2.getWalkProgress().getPathIndex();
        Vec3 targetPosition2 = walkSessionContext2.getTargetPosition();
        Vec3 position2 = pathWalker.getPosition();
        WalkPathExecutor.Controls stateValue = pathWalker.getStateValue();
        float fallbackFactor = pathWalker.getMovementDriver().getFallbackFactor();
        float extendedFactor = pathWalker.getMovementDriver().getExtendedFactor();
        boolean isPendingEnabled = walkSessionContext2.getSimPlayerState().isPendingEnabled();
        int count = pathWalker.getCount();
        int primaryCount = pathWalker.getPrimaryCount();
        String text = pathWalker.getText();
        int secondaryCount = pathWalker.getSecondaryCount();
        int alternateCount = pathWalker.getAlternateCount();
        boolean isPrimaryEnabled = pathWalker.isPrimaryEnabled();
        int finalCount = pathWalker.getFinalCount();
        long val = pathWalker.getExtendedTimestamp() / (long) 1000;
        MovementInputDriver.SecondaryMode state = pathWalker.getMovementDriver().getState();
        MovementInputDriver.Intent nestedState = pathWalker.getMovementDriver().getNestedState();
        float filteredFactor = pathWalker.getMovementDriver().getFilteredFactor();
        String primaryText = pathWalker.getPrimaryText();
        boolean isDirectEnabled = pathWalker.isDirectEnabled();
        float amount = filteredFactor;
        MovementInputDriver.Intent intent = nestedState;
        MovementInputDriver.SecondaryMode secondaryMode = state;
        long val2 = val;
        int idx = finalCount;
        boolean flag = isPrimaryEnabled;
        int index = alternateCount;
        int index2 = secondaryCount;
        String str = text;
        int index3 = primaryCount;
        int index4 = count;
        boolean matched = isPendingEnabled;
        float amount2 = extendedFactor;
        float amount3 = fallbackFactor;
        WalkPathExecutor.Controls controls = stateValue;
        Vec3 vec2 = position2;
        Vec3 vec3 = targetPosition2;
        int index5 = pathIndex;
        Vec3 vec4 = position;
        Vec3 vec5 = vec;
        pathfinderSessionLogger.applyText("Predictive: actual=" + vec5 + ", expected=" + vec4 + ", index=" + index5 + ", target=" + vec3 + ", pursuit=" + vec2 + ", input=" + controls + ", yaw=" + amount3 + ", pitch=" + amount2 + ", swimming=" + matched + ", work=" + index4 + ", replayed=" + index3 + " (" + str + "), shared=" + index2 + ", pinned=" + index + ", budget=" + flag + ", planLead=" + idx + ", planWait=" + val2 + "us, view=" + secondaryMode + ", intent=" + intent + ", acquisitionTicks=" + amount + ", capture=" + isDirectEnabled + ", decision=" + primaryText);
        if (walkSessionContext2.getSimPlayerState().getActiveEnabledComponent() || walkSessionContext2.getSimPlayerState().isStatePrimary() || pathWalker.isDirectEnabled()) {
            KeyNode orNull = (KeyNode) CollectionsKt.getOrNull(walkSessionContext2.getItems(), walkSessionContext2.getWalkProgress().getPathIndex());
            Vec3 vec6 = orNull != null ? orNull.createPosition() : null;
            KeyNode orNull2 = (KeyNode) CollectionsKt.getOrNull(walkSessionContext2.getItems(), walkSessionContext2.getWalkProgress().getPathIndex() + 1);
            Vec3 vec7 = orNull2 != null ? orNull2.createPosition() : null;
            KeyNode keyNode = (KeyNode) CollectionsKt.lastOrNull(walkSessionContext2.getItems());
            Vec3 vec8 = keyNode != null ? keyNode.createPosition() : null;
            pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
            targetPosition2 = walkSessionContext2.getTargetPosition();
            position2 = player.position();
            Vec3 deltaMovement = player.getDeltaMovement();
            Vec3 position3 = walkSessionContext2.getSimPlayerState().getPosition();
            Vec3 secondaryPosition = walkSessionContext2.getSimPlayerState().getSecondaryPosition();
            float fallbackFactor2 = pathWalker.getMovementDriver().getFallbackFactor();
            float extendedFactor2 = pathWalker.getMovementDriver().getExtendedFactor();
            MovementInputDriver.Intent nestedState2 = pathWalker.getMovementDriver().getNestedState();
            WalkPathExecutor.Controls stateValue2 = pathWalker.getStateValue();
            boolean isDirectEnabled2 = pathWalker.isDirectEnabled();
            String primaryText2 = pathWalker.getPrimaryText();
            WalkPathExecutor.Controls controls2 = stateValue2;
            MovementInputDriver.Intent intent2 = nestedState2;
            float amount4 = extendedFactor2;
            float amount5 = fallbackFactor2;
            Vec3 vec9 = secondaryPosition;
            Vec3 vec10 = position3;
            Vec3 vec11 = deltaMovement;
            Vec3 vec12 = position2;
            Vec3 vec13 = targetPosition2;
            pathfinderSessionLogger.applyText("SWIM_DECISION current=" + vec6 + " next=" + vec7 + " nodeFinal=" + vec8 + " target=" + vec13 + " actual=" + vec12 + " velocity=" + vec11 + " expected=" + vec10 + " expectedVelocity=" + vec9 + " yaw=" + amount5 + " pitch=" + amount4 + " intent=" + intent2 + " input=" + controls2 + " decision=" + primaryText2 + " capture=" + isDirectEnabled2);
        }
        pathWalker.getStateValue().processTarget();
    }

    private void handleWalkSessionContext(WalkSessionContext walkSessionContext2) {
        boolean flag = false;
        boolean matched = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (PathfindingEngine.INSTANCE.shouldPathfindingEngineActive()) {
                handleMovementPathExecutor(this, false, 1, null);
                MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
                if (walkSessionContext2.getPathWalker().isStateInternal()) {
                    this.handleText("Movement was locked during a parkour jump");
                } else {
                    PathfinderSessionLogger.INSTANCE.applyText("LOCKED MOVEMENT!!!");
                }
            } else if (PathfindingEngine.INSTANCE.shouldPathfindingEngineCached()) {
                MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, null, null, 111, null);
                handleMovementPathExecutor(this, false, 1, null);
            } else if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) {
                if (walkSessionContext2.getPathWalker().isStateInternal()) {
                    this.handleText("A container opened during a parkour jump");
                } else {
                    MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
                }
            } else {
                PathfinderSessionLogger.INSTANCE.processTarget();
                PathExecutorProfiler.ExecutionStage GROUND = PathExecutorProfiler.ExecutionStage.GROUND;
                boolean matched2 = false;
                long executorProfiler = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                if (executorProfiler == Long.MIN_VALUE) {
                    PathGeometryHelper.INSTANCE.refreshFootPos();
                } else {
                    try {
                        Vec3 vec = PathGeometryHelper.INSTANCE.refreshFootPos();
                    } finally {
                        PathExecutorProfiler.INSTANCE.handleExecutionStage(GROUND, executorProfiler);
                    }
                }
                Vec3 lastFootPos = PathGeometryHelper.INSTANCE.getLastFootPos();
                float xRot = player2.getXRot();
                float yRot = player2.getYRot();
                Vec3 vec2 = lastFootPos;
                PathfinderSessionLogger.INSTANCE.applyText("groundPos: " + vec2 + ", yaw " + yRot + ", pitch " + xRot);
                walkSessionContext2.getSimPlayerState().applyPlayer(player2);
                if (pendingActive) {
                    walkSessionContext2.getSimPlayerState().setPrimaryPosition(walkSessionContext2.getSimPlayerState().getPosition());
                    pendingActive = false;
                }
                WalkPathExecutor pathWalker = walkSessionContext2.getPathWalker();
                if (!player2.isPassenger() && !player2.getAbilities().flying && !player2.isFallFlying()) {
                    if (nextActive) {
                        nextActive = false;
                        PathExecutorProfiler.ExecutionStage REJOIN = PathExecutorProfiler.ExecutionStage.REJOIN;
                        long executorProfiler2 = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                        boolean matched3;
                        if (executorProfiler2 == Long.MIN_VALUE) {
                            matched3 = pathWalker.isStateDirect();
                        } else {
                            boolean matched4;
                            try {
                                matched4 = false;
                                matched4 = pathWalker.isStateDirect();
                            } finally {
                                PathExecutorProfiler.INSTANCE.handleExecutionStage(REJOIN, executorProfiler2);
                            }
                            matched3 = matched4;
                        }
                        if (matched3) {
                            PathfinderSessionLogger.INSTANCE.applyText("Predictive resync after a server correction at " + walkSessionContext2.getSimPlayerState().getPosition() + " (index " + walkSessionContext2.getWalkProgress().getPathIndex() + ")");
                        } else {
                            secondaryActive = true;
                        }
                    }
                    if (secondaryActive) {
                        secondaryActive = false;
                        int pathIndex = walkSessionContext2.getWalkProgress().getPathIndex();
                        PathExecutorProfiler.ExecutionStage REJOIN2 = PathExecutorProfiler.ExecutionStage.REJOIN;
                        long executorProfiler3 = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                        boolean matched5;
                        if (executorProfiler3 == Long.MIN_VALUE) {
                            matched5 = pathWalker.isStateCached();
                        } else {
                            boolean matched6;
                            try {
                                matched6 = false;
                                matched6 = pathWalker.isStateCached();
                            } finally {
                                PathExecutorProfiler.INSTANCE.handleExecutionStage(REJOIN2, executorProfiler3);
                            }
                            matched5 = matched6;
                        }
                        if (!matched5) {
                            PathfinderSessionLogger.INSTANCE.applyText("No clear route connection after teleport to " + walkSessionContext2.getSimPlayerState().getPosition() + ", rerouting");
                            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
                            handleMovementPathExecutorAlt(this, null, 1, null);
                            return;
                        }
                        Vec3 position = walkSessionContext2.getSimPlayerState().getPosition();
                        int pathIndex2 = walkSessionContext2.getWalkProgress().getPathIndex();
                        PathfinderSessionLogger.INSTANCE.applyText("Predictive teleport rejoin: " + pathIndex + " -> " + pathIndex2 + " at " + position);
                    }
                    PathExecutorProfiler.ExecutionStage ADVANCE = PathExecutorProfiler.ExecutionStage.ADVANCE;
                    long executorProfiler4 = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                    if (executorProfiler4 == Long.MIN_VALUE) {
                        WalkPathExecutor.invokeWithDefaults(pathWalker, false, 1, null);
                    } else {
                        try {
                            boolean matched7 = false;
                            matched7 = WalkPathExecutor.invokeWithDefaults(pathWalker, false, 1, null);
                        } finally {
                            PathExecutorProfiler.INSTANCE.handleExecutionStage(ADVANCE, executorProfiler4);
                        }
                    }
                    KeyNode orNull = (KeyNode) CollectionsKt.getOrNull(walkSessionContext2.getItems(), walkSessionContext2.getWalkProgress().getPathIndex());
                    PathExecutorProfiler.ExecutionStage NODE_CHECK = PathExecutorProfiler.ExecutionStage.NODE_CHECK;
                    long executorProfiler5 = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                    label854: if (executorProfiler5 == Long.MIN_VALUE) {
                        if (orNull != null) {
                            List key = orNull.getKey();
                            if (key != null) {
                                List list = key;
                                flag = MovementPathExecutor.RouteNodeWatcher.INSTANCE.canItems(list);
                                break label854;
                            }
                        }
                        flag = false;
                    } else {
                        boolean matched8;
                        try {
                            label846: {
                                matched8 = false;
                                if (orNull != null) {
                                    List key2 = orNull.getKey();
                                    if (key2 != null) {
                                        List list2 = key2;
                                        matched = MovementPathExecutor.RouteNodeWatcher.INSTANCE.canItems(list2);
                                        break label846;
                                    }
                                }
                                matched = false;
                            }
                            matched8 = matched;
                        } finally {
                            PathExecutorProfiler.INSTANCE.handleExecutionStage(NODE_CHECK, executorProfiler5);
                        }
                        flag = matched8;
                    }
                    matched2 = flag;
                    if (matched2) {
                        NebulaChatLogger.processTextInternal("Recalculating path because it changed");
                        handleMovementPathExecutorAlt(this, null, 1, null);
                    } else {
                        pathWalker.resetEnabled(this.shouldPathExecutor());
                        PathExecutorProfiler.ExecutionStage PLANNING = PathExecutorProfiler.ExecutionStage.PLANNING;
                        executorProfiler5 = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                        if (executorProfiler5 == Long.MIN_VALUE) {
                            walkSessionContext2.handleSessionContext(System.nanoTime(), true);
                        } else {
                            try {
                                walkSessionContext2.handleSessionContext(System.nanoTime(), true);
                            } finally {
                                PathExecutorProfiler.INSTANCE.handleExecutionStage(PLANNING, executorProfiler5);
                            }
                        }
                        if (pathWalker.isSecondaryEnabled()) {
                            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
                            Pair pair = pathWalker.getPair();
                            if (pair != null) {
                                activeTargetPosition = player2.position();
                                NebulaChatLogger.processTextInternal("Recalculating path without a jump it couldn't make");
                                this.handleItems(CollectionsKt.listOf(pair));
                            } else {
                                boolean matched9;
                                if (activeTargetPosition != null) {
                                    Vec3 vec3 = activeTargetPosition;
                                    matched9 = vec3.distanceTo(player2.position()) < 0.1;
                                } else {
                                    matched9 = false;
                                }
                                if (matched9) {
                                    this.handleText("No progress since the last reroute");
                                } else {
                                    activeTargetPosition = player2.position();
                                    handleMovementPathExecutorAlt(this, null, 1, null);
                                }
                            }
                        } else if (walkSessionContext2.isActive()) {
                            Runnable callback = component.getCallback();
                            this.stopTask();
                            if (callback != null) {
                                callback.run();
                            }
                        } else {
                            PathExecutorProfiler.ExecutionStage OUTPUT = PathExecutorProfiler.ExecutionStage.OUTPUT;
                            executorProfiler5 = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
                            if (executorProfiler5 == Long.MIN_VALUE) {
                                INSTANCE.handleWalkSessionContext(walkSessionContext2, player2);
                            } else {
                                try {
                                    INSTANCE.handleWalkSessionContext(walkSessionContext2, player2);
                                } finally {
                                    PathExecutorProfiler.INSTANCE.handleExecutionStage(OUTPUT, executorProfiler5);
                                }
                            }
                            WalkPathExecutor walkPathExecutor = this.hasWalkPathExecutor(pathWalker) ? pathWalker : null;
                            MovementPathExecutor.AppliedRotation appliedRotation2;
                            if (walkPathExecutor != null) {
                                WalkPathExecutor walkPathExecutor2 = walkPathExecutor;
                                appliedRotation2 = new MovementPathExecutor.AppliedRotation(walkPathExecutor2.createTarget(), player2.position(), walkSessionContext2.getSimPlayerState().getPosition(), currentLastTimestamp);
                            } else {
                                appliedRotation2 = null;
                            }
                            appliedRotation = appliedRotation2;
                            this.handleWalkPathExecutor(pathWalker);
                        }
                    }
                } else {
                    MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
                    WalkPathExecutor.invokeWithDefaultsPrimary(pathWalker, false, 1, null);
                }
            }
        }
    }

    private void handleText(String str) {
        Function1 callback = component != null ? component.getHandlerCallback() : null;
        this.stopTask();
        if (callback != null) {
            callback.invoke(str);
        }
    }

    public final boolean isActive() {
        return active;
    }

    public static final Unit handlePathWalkerBridge(int idx, PathWalkerBridge pathWalkerBridge2, MovementPathExecutor.AppliedRotation appliedRotation2, long longVal, PathResult pathResult) {
        if (idx == counter && INSTANCE.isRunning()) {
            primaryActive = false;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (pathResult != null && player != null) {
                pathGoal = pathWalkerBridge2.getGoal();
                boolean flag = PathSearchExecutor.INSTANCE.getLastTimestamp() == longVal;
                INSTANCE.handleLocalPlayer(player, pathResult, flag ? appliedRotation2 : null, true);
                PathfinderSessionLogger.INSTANCE.applyText("Rerouted the walk");
                return Unit.INSTANCE;
            } else {
                PathfinderSessionLogger.INSTANCE.applyText("Failed to reroute the walk");
                INSTANCE.handleText("No walk from where the player is");
                return Unit.INSTANCE;
            }
        } else {
            return Unit.INSTANCE;
        }
    }

    private MovementPathExecutor.AppliedRotation resolveAppliedRotation(PathfindingEngine.Settings settings, long longVal) {
        if (walkSessionContext == null) {
            return null;
        } else {
            WalkSessionContext walkSessionContext2 = walkSessionContext;
            WalkPathExecutor pathWalker = walkSessionContext2.getPathWalker();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return null;
            } else {
                LocalPlayer player2 = player;
                if (appliedRotation == null) {
                    return null;
                } else {
                    MovementPathExecutor.AppliedRotation appliedRotation2 = appliedRotation;
                    return this.isRunning() && !PathfindingEngine.INSTANCE.shouldPathfindingEngineActive() && !(MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) && !settings.getWalk().isNoRotations() && this.hasWalkPathExecutor(pathWalker) && !secondaryActive && !nextActive && !pendingActive && !player2.isInLiquid() && !walkSessionContext2.getSimPlayerState().isStatePrimary() && !player2.isSwimming() && appliedRotation2.getCamera().getRotation().getNestedState().getContext() != MovementInputDriver.Mode.SWIM && appliedRotation2.getTick() == longVal && appliedRotation2.getCamera().getRotation().getSecondaryNestedState().isFactor(player2.getYRot(), player2.getXRot(), MovementInputDriver.COMPANION.getFactorPrimary()) && (!(player2.position().distanceToSqr(appliedRotation2.getStart()) > 0.0025) || !(player2.position().distanceToSqr(appliedRotation2.getEnd()) > 0.0025)) ? appliedRotation2 : null;
                }
            }
        }
    }

    public final int getPathExecutorNow() {
        if (walkSessionContext != null) {
            WalkProgress walkProgress = walkSessionContext.getWalkProgress();
            if (walkProgress != null) {
                return walkProgress.getPathIndex();
            }
        }
        return 0;
    }

    public static final class AppliedRotation {

        public final WalkPathExecutor.CameraState camera;

        public final Vec3 start;

        public final Vec3 end;

        public final long tick;

        public final WalkPathExecutor.CameraState getCamera() {
            return this.camera;
        }

        public final Vec3 getEnd() {
            return this.end;
        }

        public AppliedRotation(WalkPathExecutor.CameraState camera2, Vec3 start2, Vec3 end2, long tick2) {
            this.camera = camera2;
            this.start = start2;
            this.end = end2;
            this.tick = tick2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof MovementPathExecutor.AppliedRotation)) {
                return false;
            } else {
                MovementPathExecutor.AppliedRotation appliedRotation2 = (MovementPathExecutor.AppliedRotation) other;
                if (!Objects.equals(this.camera, appliedRotation2.camera)) {
                    return false;
                } else if (!Objects.equals(this.start, appliedRotation2.start)) {
                    return false;
                } else {
                    return (Objects.equals(this.end, appliedRotation2.end)) && (this.tick == appliedRotation2.tick);
                }
            }
        }

        @Override
        public String toString() {
            long tick2 = this.tick;
            Vec3 end2 = this.end;
            Vec3 start2 = this.start;
            WalkPathExecutor.CameraState camera2 = this.camera;
            return "AppliedRotation(camera=" + camera2 + ", start=" + start2 + ", end=" + end2 + ", tick=" + tick2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.camera.hashCode();
            idx = idx * 31 + this.start.hashCode();
            idx = idx * 31 + this.end.hashCode();
            return idx * 31 + Long.hashCode(this.tick);
        }

        public final long getTick() {
            return this.tick;
        }

        public final Vec3 getStart() {
            return this.start;
        }
    }

    public static final class WalkPlanContext {

        public final StaticSpatialTarget pathGoal;

        public final PathResult walkRoute;

        public final PathWalkerBridge pathWalkerBridge;

        public final MovementInputDriver walkConfig;

        public static final int COUNTER = MovementInputDriver.COUNT | PathResult.COMPOSE_STABILITY;

        public final MovementInputDriver getWalkConfig() {
            return this.walkConfig;
        }

        public final PathResult getWalkRoute() {
            return this.walkRoute;
        }

        public final PathWalkerBridge getPathWalkerBridge() {
            return this.pathWalkerBridge;
        }

        public WalkPlanContext(StaticSpatialTarget pathGoal2, PathResult walkRoute2, PathWalkerBridge pathWalkerBridge2, MovementInputDriver walkConfig2) {
            this.pathGoal = pathGoal2;
            this.walkRoute = walkRoute2;
            this.pathWalkerBridge = pathWalkerBridge2;
            this.walkConfig = walkConfig2;
        }

        public final StaticSpatialTarget getPathGoal() {
            return this.pathGoal;
        }
    }

   public final static class RouteNodeWatcher {
      public static final MovementPathExecutor.RouteNodeWatcher INSTANCE = new MovementPathExecutor.RouteNodeWatcher();
      public static final ExecutorService executor = Executors.newSingleThreadExecutor(((java.util.concurrent.ThreadFactory) MovementPathExecutor.RouteNodeWatcher::resolveNebulaRoute));
      public static volatile MovementPathExecutor.RouteNodeWatcher.WatchedNodeSnapshot watchedNodeSnapshot;
      public static volatile boolean active;

      public final void updateNodeWatcher() {
         watchedNodeSnapshot = null;
      }

      public final boolean canItems(List list) {
         MovementPathExecutor.RouteNodeWatcher.WatchedNodeSnapshot watchedNodeSnapshot2 = watchedNodeSnapshot;
         if (!active) {
            active = true;
            executor.execute(((Runnable) () -> MovementPathExecutor.RouteNodeWatcher.handleItems(list)));
         }

         return watchedNodeSnapshot2 != null && Objects.equals(watchedNodeSnapshot2.getItems(), list) && !watchedNodeSnapshot2.isActive();
      }

      public static final Thread resolveNebulaRoute(Runnable task) {
         Thread thread = new Thread(task, "Nebula route node watch");
         thread.setDaemon(true);
         return thread;
      }

      static {
      }

      public static final void handleItems(List list) {
         try {

            Object obj;
            try {
               obj = KotlinResultUtils.of(NativePathfinderBridge.INSTANCE
                        .querySurfaceAtBlock(
                           new BlockPos(((Number)list.get(0)).intValue(), ((Number)list.get(1)).intValue(), ((Number)list.get(2)).intValue())
                        )
                     != null);
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            Boolean boolVal = true;
            boolean flag = (Boolean)(KotlinResultUtils.isFailure(obj) ? boolVal : obj);
            watchedNodeSnapshot = new MovementPathExecutor.RouteNodeWatcher.WatchedNodeSnapshot(list, flag);
         } finally {
            active = false;
         }
      }



      public static final class WatchedNodeSnapshot {
         public final List items;
         public final boolean active;

         public WatchedNodeSnapshot(List items2, boolean active2) {
            this.items = items2;
            this.active = active2;
         }

         public final List getItems() {
            return this.items;
         }

         public final boolean isActive() {
            return this.active;
         }
      }
   }
}
