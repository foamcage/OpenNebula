package zip.nebula.client.feature.failsafes;

import java.util.Map;
import java.util.concurrent.CancellationException;
import kotlin.ExceptionsKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.random.Random;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;


public final class FailsafeReactionTasks {

    private static final long EXTEND_CHECK_DELAY_MS = 111L;
    private static final float EXTEND_ROTATION_THRESHOLD_DEG = 7.0F;
    private static final long EXTEND_COOLDOWN_MIN_MS = 800L;
    private static final long EXTEND_COOLDOWN_MAX_MS = 1300L;
    private static final long MINOR_RESUME_DELAY_MIN_MS = 400L;
    private static final long MINOR_RESUME_DELAY_MAX_MS = 700L;
    private static final long INITIAL_REACTION_DELAY_MIN_MS = 200L;
    private static final long INITIAL_REACTION_DELAY_MAX_MS = 300L;
    private static final long REEL_FISHING_DELAY_MIN_MS = 300L;
    private static final long REEL_FISHING_DELAY_MAX_MS = 400L;

    private FailsafeReactionTasks() {
    }

    public static final class ReactionAdjustLookTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int count;
        public final Rotation rotation;

        public ReactionAdjustLookTask(Rotation rotation, Continuation continuation) {
            super(2, continuation);
            this.rotation = rotation;
        }

        @Override
        public Object invokeSuspend(Object param1) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                Object stepResult = this.runAdjustStep(param1, coroutineSuspended);
                if (stepResult == coroutineSuspended) {
                    return coroutineSuspended;
                }
            } catch (CancellationException ignored) {
                FailsafeReactionEngine.setSecondaryActive(false);
                return Unit.INSTANCE;
            } catch (Throwable throwable) {
                FailsafeReactionEngine.setSecondaryActive(false);
                throw throwable;
            }

            invokePendingCallbackIfIdle();
            return Unit.INSTANCE;
        }

        private Object runAdjustStep(Object param1, Object coroutineSuspended) {
            switch (this.count) {
                case 0:
                    ResultKt.throwOnFailure(param1);
                    this.count = 1;
                    if (DelayKt.delay(EXTEND_CHECK_DELAY_MS, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(param1);
                    break;
                case 2:
                    ResultKt.throwOnFailure(param1);
                    recordExtendedPlayback((Boolean) param1);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            if (!shouldExtendPlayback(this.rotation)) {
                FailsafeReactionEngine.setSecondaryActive(false);
                return Unit.INSTANCE;
            }

            Deferred deferred = beginExtendedPlayback();
            this.count = 2;
            Object res = FailsafeReactionEngine.executeAsync(FailsafeReactionEngine.INSTANCE, deferred, this);
            if (res == coroutineSuspended) {
                return coroutineSuspended;
            }
            recordExtendedPlayback((Boolean) res);
            return Unit.INSTANCE;
        }

        private static boolean shouldExtendPlayback(Rotation targetRotation) {
            if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
                return false;
            }
            return Rotation.COMPANION.getRotationSecondary().computeDistance(targetRotation) > EXTEND_ROTATION_THRESHOLD_DEG;
        }

        private static Deferred beginExtendedPlayback() {
            NebulaChatLogger.processTextSecondary("Extending the playback...");
            long nextCooldown = DurationKt.toDuration(
                    Random.Default.nextLong(EXTEND_COOLDOWN_MIN_MS, EXTEND_COOLDOWN_MAX_MS),
                    DurationUnit.MILLISECONDS);
            FailsafeReactionPlayer.INSTANCE.getCooldownTimer().setBaseDuration(nextCooldown);
            if (FailsafeReactionPlayer.INSTANCE.isActive()) {
                FailsafeReactionPlayer.INSTANCE.setState(false);
            }
            FailsafeReactionEngine.setActive(true);
            RotationController.INSTANCE.stopTask();
            return FailsafeReactionEngine.resolvePendingTask(
                    FailsafeReactionEngine.INSTANCE, "universal", FailsafeAlertEvent.Severity.Major, true);
        }

        private static void recordExtendedPlayback(boolean succeeded) {
            if (succeeded) {
                FailsafeReactionEngine.setCount(FailsafeReactionEngine.getCount() + 1);
            }
            FailsafeReactionEngine.setSecondaryActive(false);
        }

        private static void invokePendingCallbackIfIdle() {
            if (!FailsafeReactionPlayer.INSTANCE.isActive() && FailsafeReactionEngine.getSecondaryActiveJob() == null) {
                Function0 cb = FailsafeReactionEngine.getCallback();
                if (cb != null) {
                    cb.invoke();
                }
            }
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ReactionAdjustLookTask(this.rotation, continuation);
        }

        public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ReactionAdjustLookTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ResumingMacroTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final FailsafeAlertEvent.Severity entry;

        public ResumingMacroTask(FailsafeAlertEvent.Severity entry, Continuation continuation) {
            super(2, continuation);
            this.entry = entry;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.entry == FailsafeAlertEvent.Severity.Minor) {
                        long delay = DurationKt.toDuration(
                                Random.Default.nextLong(MINOR_RESUME_DELAY_MIN_MS, MINOR_RESUME_DELAY_MAX_MS),
                                DurationUnit.MILLISECONDS);
                        this.label = 1;
                        if (KotlinStdlib.delayDuration(delay, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            FailsafeReactionEngine.updateFailsafeReaction(FailsafeReactionEngine.INSTANCE);
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
                NebulaChatLogger.processTextSecondary("Resuming the macro " + activeMacro.getMacroName() + "...");
                activeMacro.unpause(MacroInterruptType.REACTION);
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ResumingMacroTask(this.entry, continuation);
        }

        public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ResumingMacroTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class InitialRotationTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object state;
        public int label;
        public Object receiver;
        public final FailsafeAlertEvent entry;
        public final Deferred pendingTask;

        public InitialRotationTask(FailsafeAlertEvent entry, Deferred pendingTask, Continuation continuation) {
            super(2, continuation);
            this.entry = entry;
            this.pendingTask = pendingTask;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                Object stepResult = this.runPreparationSteps(scope, obj, coroutineSuspended);
                if (stepResult == coroutineSuspended) {
                    return coroutineSuspended;
                }
            } catch (CancellationException cancellation) {
                return Unit.INSTANCE;
            } catch (Exception ex) {
                NebulaChatLogger.logText(
                        "Reactions", "Failed to prepare failsafe reaction: " + ExceptionsKt.stackTraceToString(ex));
                FailsafeReactionEngine.updateFailsafeReactionSecondary(FailsafeReactionEngine.INSTANCE);
            }
            return Unit.INSTANCE;
        }

        private Object runPreparationSteps(CoroutineScope scope, Object obj, Object coroutineSuspended) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    long initialDelay = DurationKt.toDuration(
                            Random.Default.nextLong(INITIAL_REACTION_DELAY_MIN_MS, INITIAL_REACTION_DELAY_MAX_MS),
                            DurationUnit.MILLISECONDS);
                    this.receiver = scope;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(initialDelay, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    // fall through
                case 1:
                    if (this.label == 1) {
                        ResultKt.throwOnFailure(obj);
                    }
                    if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
                        return Unit.INSTANCE;
                    }
                    if (MinecraftAccessor.getPlayer().fishing != null) {
                        InputController.INSTANCE.rightClick();
                        long reelDelay = DurationKt.toDuration(
                                Random.Default.nextLong(REEL_FISHING_DELAY_MIN_MS, REEL_FISHING_DELAY_MAX_MS),
                                DurationUnit.MILLISECONDS);
                        this.receiver = scope;
                        this.label = 2;
                        if (KotlinStdlib.delayDuration(reelDelay, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    // fall through
                case 2:
                    if (this.label == 2) {
                        ResultKt.throwOnFailure(obj);
                    }
                    if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
                        return Unit.INSTANCE;
                    }
                    return this.beginPlaybackAwait(scope, coroutineSuspended);
                case 3:
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        private Object beginPlaybackAwait(CoroutineScope scope, Object coroutineSuspended) {
            FailsafeReactionEngine.setSecondaryCount(MinecraftAccessor.getPlayer().getInventory().getSelectedSlot());
            Rotation initialRotation = resolveInitialRotation(this.entry.getPayload());
            FailsafeReactionEngine.setCallback(
                    (Function0) () -> resolveFinishedPlaying(this.entry, initialRotation));
            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
            this.state = SpillingKt.nullOutSpilledVariable(initialRotation);
            this.label = 3;
            Object res = FailsafeReactionEngine.executeAsync(FailsafeReactionEngine.INSTANCE, this.pendingTask, this);
            return res == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
        }

        private static Rotation resolveInitialRotation(Object payload) {
            Object candidate = payload instanceof Map<?, ?> map ? map.get("initialRotation") : null;
            if (candidate instanceof Rotation rotation) {
                return rotation;
            }
            NebulaChatLogger.logText("Cannot find initial rotation!");
            return Rotation.COMPANION.getRotationSecondary();
        }

        public static Unit resolveFinishedPlaying(FailsafeAlertEvent failsafeAlertEvent, Rotation rotation) {
            NebulaChatLogger.processTextInternal("Finished playing failsafe reaction.");
            FailsafeReactionEngine.updateFailsafeReaction(
                    FailsafeReactionEngine.INSTANCE, failsafeAlertEvent.getSeverity(), rotation);
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            InitialRotationTask task = new InitialRotationTask(this.entry, this.pendingTask, continuation);
            task.receiver = obj;
            return task;
        }

        public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((InitialRotationTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AwaitDeferredTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Deferred pendingTask;

        public AwaitDeferredTask(Deferred pendingTask, Continuation continuation) {
            super(2, continuation);
            this.pendingTask = pendingTask;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    Object awaited = this.pendingTask.await(this);
                    return awaited == coroutineSuspended ? coroutineSuspended : awaited;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    return obj;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new AwaitDeferredTask(this.pendingTask, continuation);
        }

        public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AwaitDeferredTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
