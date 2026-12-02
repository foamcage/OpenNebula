package zip.nebula.client.feature.failsafes;

import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function0;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CompletableDeferredKt;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.ExecutorsKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.JobKt;
import kotlinx.coroutines.TimeoutKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.failsafes.detector.FailsafeRotationGuard;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.network.packet.TelemetryPackets.SessionTelemetryPayload;
import zip.nebula.client.network.ws.BackendRpcClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;


public final class FailsafeReactionEngine {

    public static final FailsafeReactionEngine INSTANCE = new FailsafeReactionEngine();
    public static final long timestamp = DurationKt.toDuration(700, DurationUnit.MILLISECONDS);

    private static final float MIN_SIGNIFICANT_ROTATION_DEG = 7.0F;
    private static final double MAX_REACTION_POS_DRIFT = 4.0;
    private static final int MAX_REACTION_EXTENSIONS = 2;
    private static final long EXTENSION_COOLDOWN_MS = 500L;
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final short RPC_REACTION_OPCODE = 7;
    private static final byte RPC_STATUS_OK = 0;
    private static final byte RPC_STATUS_RESET = 2;

    public static volatile boolean active;
    public static Job activeJob;
    public static Job secondaryActiveJob;
    public static Function0 callback;
    public static boolean secondaryActive;
    public static long secondaryTimestamp;
    public static int count;
    public static int secondaryCount = -1;

    private FailsafeReactionEngine() {
    }

    public static void setSecondaryCount(int idx) {
        secondaryCount = idx;
    }

    public boolean isActive() {
        return active && !FailsafeReactionPlayer.INSTANCE.isActive();
    }

    public static void setSecondaryActive(boolean flag) {
        secondaryActive = flag;
    }

    private void updateCriticalReactions() {
        NebulaChatLogger.processTextPrimary("Critical reactions component failed");
        if (FailsafeReactionPlayer.INSTANCE.isActive()) {
            FailsafeReactionPlayer.INSTANCE.setState(false);
        }
        RotationController.INSTANCE.stopTask();
        active = false;
        secondaryActive = false;
        applyWithDefaults(this, FailsafeAlertEvent.Severity.Major, null, 2, null);
    }

    public static void updateFailsafeReaction(FailsafeReactionEngine engine) {
        engine.updateReactionEngine();
    }

    @Subscribe
    public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
        NebulaRuntime.processCompletionCallbackSecondary(() -> updateActive(failsafeAlertEvent));
    }

    public static void setCount(int idx) {
        count = idx;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateReactionEngine();
    }

    public static int getCount() {
        return count;
    }

    @Subscribe
    public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getPreviousReason() == MacroInterruptType.REACTION) {
            this.updateReactionEngine();
        }
    }

    private void updateReactionEngine() {
        RotationController.INSTANCE.processTargetFallback();
        if (FailsafeReactionPlayer.INSTANCE.isActive()) {
            FailsafeReactionPlayer.INSTANCE.setState(false);
        }
        active = false;
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        if (secondaryActiveJob != null) {
            KotlinStdlib.cancelJob(secondaryActiveJob, null, 1);
        }
        activeJob = null;
        secondaryActiveJob = null;
        callback = null;
        secondaryActive = false;
        secondaryTimestamp = 0L;
        count = 0;
        secondaryCount = -1;
        HotbarSlotStack.INSTANCE.setENABLED(false);
    }

    private static void updateActive(FailsafeAlertEvent event) {
        if (event.isCancelled() || active || FailsafeReactionPlayer.INSTANCE.isActive()) {
            return;
        }
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null || event.getSeverity() == FailsafeAlertEvent.Severity.Griefing) {
            return;
        }

        Deferred deferred = INSTANCE.launchReactionAsync(event.getReason(), event.getSeverity(), false);
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        active = true;
        RotationController.INSTANCE.processTargetPrimary();
        activeMacro.pause(MacroInterruptType.REACTION);

        if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
            return;
        }
        FireVeilController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RouteExecutor.INSTANCE.stopTask();
        RotationController.INSTANCE.stopTask();
        FailsafeRotationGuard.INSTANCE.updateSecondaryRotation();
        HotbarSlotStack.INSTANCE.setENABLED(true);
        activeJob = CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                ExecutorsKt.from(MinecraftAccessor.getInstance()),
                new FailsafeReactionTasks.InitialRotationTask(event, deferred, null));
    }

    public static void applyWithDefaults(
            FailsafeReactionEngine engine,
            FailsafeAlertEvent.Severity severity,
            Rotation rotation,
            int idx,
            Object obj) {
        if ((idx & 2) != 0) {
            rotation = null;
        }
        engine.startReactionPlayback(severity, rotation);
    }

    private void startReactionPlayback(FailsafeAlertEvent.Severity severity, Rotation rotation) {
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null || secondaryActive) {
            return;
        }
        if (secondaryActiveJob != null) {
            KotlinStdlib.cancelJob(secondaryActiveJob, null, 1);
        }
        if (rotation != null) {
            NebulaChatLogger.processTextSecondary(
                    "Restoring rotation: Yaw: " + rotation.getYaw() + ", Pitch: " + rotation.getPitch());
            RotationController.INSTANCE.processTargetPrimary(
                    rotation, new RotationSettings(0.0, false, false, null, null, null, null, 127, null));
        }
        if (secondaryCount >= 0 && secondaryCount < HOTBAR_SLOT_COUNT) {
            NebulaChatLogger.processTextSecondary("Restoring item slot: " + secondaryCount);
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, secondaryCount, false, null, 6, null);
            secondaryCount = -1;
        }
        secondaryActiveJob = CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                ExecutorsKt.from(MinecraftAccessor.getInstance()),
                CoroutineStart.LAZY,
                new FailsafeReactionTasks.ResumingMacroTask(severity, null));
        if (secondaryActiveJob != null) {
            secondaryActiveJob.start();
        }
    }

    public static void updateFailsafeReactionSecondary(FailsafeReactionEngine engine) {
        engine.updateCriticalReactions();
    }

    @Subscribe
    public final void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent playerDeathFailsafeEvent) {
        if (!active && !FailsafeReactionPlayer.INSTANCE.isActive()) {
            return;
        }
        this.updateReactionEngine();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            activeMacro.unpause(MacroInterruptType.REACTION);
        }
        NebulaChatLogger.processTextSecondary("Resuming macro after death...");
    }

    public static Job getSecondaryActiveJob() {
        return secondaryActiveJob;
    }

    public boolean isReactionPathSafe(Rotation rotation, Vec3 vec) {
        if (this.isActive()) {
            return true;
        }
        if (!FailsafeReactionPlayer.INSTANCE.isActive() && secondaryActiveJob == null && !secondaryActive) {
            return false;
        }

        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        Rotation diff = rotation.resolveRotationSecondary(currentRot);
        logRotationPacket(rotation, diff);

        float distance = currentRot.computeDistance(rotation);
        if (distance < MIN_SIGNIFICANT_ROTATION_DEG) {
            logInsignificantRotation(rotation, vec, distance);
            return false;
        }
        if (MinecraftAccessor.getPlayer() != null
                && MinecraftAccessor.getPlayer().position().distanceTo(vec) > MAX_REACTION_POS_DRIFT) {
            return false;
        }

        applyPlayerPlaybackAdjustment(diff);
        scheduleLookExtensionIfEligible(currentRot);
        return true;
    }

    private static void logRotationPacket(Rotation rotation, Rotation diff) {
        NebulaChatLogger.processTextSecondary(
                "Received rotation packet: Yaw: " + rotation.getYaw()
                        + ", Pitch: " + rotation.getPitch()
                        + ", Diff: " + diff.getYaw() + ", " + diff.getPitch());
    }

    private static void logInsignificantRotation(Rotation rotation, Vec3 vec, float distance) {
        NebulaChatLogger.processTextSecondary(
                "Ignoring insignificant rotation packet, Pos: " + NebulaRuntime.resolveTextEntry(vec)
                        + ", Yaw: " + rotation.getYaw()
                        + ", Pitch: " + rotation.getPitch()
                        + ", Distance: " + distance);
    }

    private static void applyPlayerPlaybackAdjustment(Rotation diff) {
        if (!FailsafeReactionPlayer.INSTANCE.isActive()) {
            return;
        }
        FailsafeReactionPlayer.INSTANCE.setFactor(FailsafeReactionPlayer.INSTANCE.getFactor() - diff.getYaw());
        FailsafeReactionPlayer.INSTANCE.setSecondaryFactor(
                FailsafeReactionPlayer.INSTANCE.getSecondaryFactor() - diff.getPitch());
        FailsafeReactionPlayer.INSTANCE.getCooldownTimer().reset();
    }

    private static void scheduleLookExtensionIfEligible(Rotation currentRot) {
        long now = System.currentTimeMillis();
        if (count >= MAX_REACTION_EXTENSIONS || secondaryActive || now - secondaryTimestamp < EXTENSION_COOLDOWN_MS) {
            return;
        }
        secondaryTimestamp = now;
        secondaryActive = true;
        if (secondaryActiveJob != null) {
            KotlinStdlib.cancelJob(secondaryActiveJob, null, 1);
            secondaryActiveJob = null;
        }
        CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                ExecutorsKt.from(MinecraftAccessor.getInstance()),
                new FailsafeReactionTasks.ReactionAdjustLookTask(currentRot, null));
    }

    private Object awaitReactionCompletion(Deferred deferred, Continuation continuation) {
        AsyncContinuation cont = unwrapAsyncContinuation(continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();

        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                FailsafeReactionTasks.AwaitDeferredTask task = new FailsafeReactionTasks.AwaitDeferredTask(deferred, null);
                cont.state = SpillingKt.nullOutSpilledVariable(deferred);
                cont.count = 1;
                result = TimeoutKt.withTimeoutOrNull(NebulaRuntime.resolveTimestamp(timestamp), task, cont);
                if (result == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                ResultKt.throwOnFailure(result);
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        try {
            if (this.tryPlayUnboxedReaction(result)) {
                return Boolean.TRUE;
            }
        } finally {
            if (JobKt.isActive(cont.getContext())) {
                active = false;
            }
        }

        JobKt.ensureActive(cont.getContext());
        this.updateCriticalReactions();
        return Boolean.FALSE;
    }

    private AsyncContinuation unwrapAsyncContinuation(Continuation continuation) {
        if (continuation instanceof AsyncContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            return existing;
        }
        return new AsyncContinuation(this, continuation);
    }

    private boolean tryPlayUnboxedReaction(Object result) {
        if (!(result instanceof kotlin.Result kotlinResult)) {
            NebulaChatLogger.processTextPrimary("An unknown error occurred! Restart the client and try again.");
            return false;
        }
        Object unboxed = KotlinReflectBridge.Result_unbox_impl(kotlinResult);
        Throwable ex = KotlinReflectBridge.Result_exceptionOrNull_impl(unboxed);
        if (ex != null) {
            String msg = ex.getMessage();
            NebulaChatLogger.processTextPrimary(
                    msg != null ? msg : "An unknown error occurred! Restart the client and try again.");
            return false;
        }
        FailsafeReactionDecoder.Recording recording = (FailsafeReactionDecoder.Recording) unboxed;
        RotationController.INSTANCE.processTargetFallback();
        return FailsafeReactionPlayer.INSTANCE.playReactionFrames(recording, callback);
    }

    public static Deferred resolvePendingTask(
            FailsafeReactionEngine engine,
            String reason,
            FailsafeAlertEvent.Severity severity,
            boolean isExtension) {
        return engine.launchReactionAsync(reason, severity, isExtension);
    }

    public static void updateFailsafeReaction(
            FailsafeReactionEngine engine,
            FailsafeAlertEvent.Severity severity,
            Rotation rotation) {
        engine.startReactionPlayback(severity, rotation);
    }

    private Deferred launchReactionAsync(String reason, FailsafeAlertEvent.Severity severity, boolean isExtension) {
        CompletableDeferred deferred = CompletableDeferredKt.CompletableDeferred(null);
        Vec3 pos = MinecraftAccessor.getPlayer().position();
        boolean isMajor = severity == FailsafeAlertEvent.Severity.Major;
        String island = SkyBlockProfileTracker.INSTANCE.getEntry().getSecondaryText();
        SessionTelemetryPayload payload = new SessionTelemetryPayload(reason, isMajor, isExtension, island, pos.x, pos.y, pos.z);
        BackendRpcClient.INSTANCE.sendRpcRequest(
                RPC_REACTION_OPCODE,
                payload.getFlagByte(),
                (statusCode, responseBytes) -> resolveDeferredResult(
                        deferred, ((Number) statusCode).byteValue(), (byte[]) responseBytes));
        return deferred;
    }

    public static void setCallback(Function0 action) {
        callback = action;
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        this.updateReactionEngine();
    }

    private static Unit resolveDeferredResult(CompletableDeferred deferred, byte status, byte[] responseBytes) {
        if (status == RPC_STATUS_RESET) {
            FailsafeGeneralFeature.INSTANCE.resetFailsafeState();
        }
        Object resultObj;
        if (status == RPC_STATUS_OK) {
            try {
                resultObj = KotlinResultUtils.of(FailsafeReactionDecoder.INSTANCE.decodeReactionRecording(responseBytes));
            } catch (Throwable throwable) {
                resultObj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
        } else {
            resultObj = KotlinResultUtils.of(ResultKt.createFailure(
                    new IllegalStateException("An unknown error occurred! Restart the client and try again.")));
        }
        deferred.complete(KotlinStdlib.resultBox(resultObj));
        return Unit.INSTANCE;
    }

    public static Function0 getCallback() {
        return callback;
    }

    public static Object executeAsync(FailsafeReactionEngine engine, Deferred deferred, Continuation continuation) {
        return engine.awaitReactionCompletion(deferred, continuation);
    }

    public static void setActive(boolean flag) {
        active = flag;
    }

    public static final class AsyncContinuation extends ContinuationImpl {

        public Object state;
        public Object result;
        public final FailsafeReactionEngine this$0;
        public int count;

        public AsyncContinuation(FailsafeReactionEngine this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return FailsafeReactionEngine.executeAsync(this.this$0, null, this);
        }
    }
}
