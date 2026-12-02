package zip.nebula.client.ui.compose.runtime;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ComposeFrameClock {
    private ComposeFrameClock() {
    }

    @Composable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static State<Long> rememberFrameTimeNanos(Composer composer, int changed) {
        MutableLongState frameTimeState = (MutableLongState) ComposeStateUtils.remember(
            composer,
            () -> SnapshotLongStateKt.mutableLongStateOf(0L)
        );
        Function2 effect = (Function2) ComposeStateUtils.remember(
            composer,
            () -> new FrameClockEffect(frameTimeState, null)
        );
        EffectsKt.LaunchedEffect(Unit.INSTANCE, effect, composer, 6);
        return frameTimeState;
    }

    @Composable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object rememberFrameSampledValue(
        boolean active,
        Function0 provider,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        if ((defaultFlags & 1) != 0) {
            active = true;
        }

        State providerState = SnapshotStateKt.rememberUpdatedState(provider, composer, (changed >> 3) & 14);
        MutableState sampledState = (MutableState) ComposeStateUtils.remember(
            composer,
            () -> ComposeStateUtils.mutableStateOf(provider.invoke())
        );

        boolean activeChanged = ((changed & 14 ^ 6) > 4 && composer.changed(active)) || (changed & 6) == 4;
        boolean invalidated = composer.changed(providerState) | activeChanged;
        boolean capturedActive = active;
        Function2 effect = (Function2) ComposeStateUtils.remember(
            composer,
            invalidated,
            () -> new FrameSampleEffect(sampledState, providerState, capturedActive, null)
        );

        EffectsKt.LaunchedEffect(active, effect, composer, changed & 14);
        return sampledState.getValue();
    }

    @SuppressWarnings("rawtypes")
    public static final class FrameSampleEffect extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableState sampledState;
        public final State providerState;
        public final boolean active;

        @SuppressWarnings("unchecked")
        public FrameSampleEffect(
            MutableState sampledState,
            State providerState,
            boolean active,
            Continuation<?> continuation
        ) {
            super(2, (Continuation<Object>) continuation);
            this.sampledState = sampledState;
            this.providerState = providerState;
            this.active = active;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    this.sampledState.setValue(((Function0) this.providerState.getValue()).invoke());
                    if (!this.active) {
                        return Unit.INSTANCE;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(result);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Function1 callback;
            do {
                callback = frameNanos -> sampleOnFrame(
                    this.sampledState,
                    this.providerState,
                    KotlinReflectBridge.unboxLong(frameNanos)
                );
                this.label = 1;
            } while (MonotonicFrameClockKt.withFrameNanos(callback, this) != coroutineSuspended);

            return coroutineSuspended;
        }

        @Override
        public Continuation create(Object value, Continuation continuation) {
            return new FrameSampleEffect(this.sampledState, this.providerState, this.active, continuation);
        }

        public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((FrameSampleEffect) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @SuppressWarnings("unchecked")
        public static Unit sampleOnFrame(MutableState sampledState, State providerState, long frameNanos) {
            sampledState.setValue(((Function0) providerState.getValue()).invoke());
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeCoroutine((CoroutineScope) scope, (Continuation<?>) continuation);
        }
    }

    public static final class FrameClockEffect extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableLongState frameTimeNanos;

        @SuppressWarnings("unchecked")
        public FrameClockEffect(MutableLongState frameTimeNanos, Continuation<?> continuation) {
            super(2, (Continuation<Object>) continuation);
            this.frameTimeNanos = frameTimeNanos;
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public Object invokeSuspend(Object result) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                case 1:
                    ResultKt.throwOnFailure(result);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Function1 callback;
            do {
                callback = frameNanos -> updateFrameNanos(this.frameTimeNanos, KotlinReflectBridge.unboxLong(frameNanos));
                this.label = 1;
            } while (MonotonicFrameClockKt.withFrameNanos(callback, this) != coroutineSuspended);

            return coroutineSuspended;
        }

        @Override
        @SuppressWarnings("rawtypes")
        public Continuation create(Object value, Continuation continuation) {
            return new FrameClockEffect(this.frameTimeNanos, continuation);
        }

        @SuppressWarnings("rawtypes")
        public Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((FrameClockEffect) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static Unit updateFrameNanos(MutableLongState frameTimeNanos, long nanos) {
            frameTimeNanos.setLongValue(nanos);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeCoroutine((CoroutineScope) scope, (Continuation<?>) continuation);
        }
    }
}
