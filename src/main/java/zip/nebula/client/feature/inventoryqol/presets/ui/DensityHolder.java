package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.unit.Density;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class DensityHolder implements PointerInputEventHandler {

    public final Density density;
    public final CoroutineScope scope;
    public final LazyListState lazyListState;

    public DensityHolder(Density density, CoroutineScope scope, LazyListState lazyListState) {
        this.density = density;
        this.scope = scope;
        this.lazyListState = lazyListState;
    }

    @Override
    public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
        Object result = pointerInputScope.awaitPointerEventScope(
                new DensityHolder.DensityTask(this.density, this.scope, this.lazyListState, null),
                continuation
        );
        return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
    }

    public static final class DensityTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public Object receiver;
        public final Density density;
        public final CoroutineScope scope;
        public final LazyListState lazyListState;

        public DensityTask(Density density, CoroutineScope scope, LazyListState lazyListState, Continuation continuation) {
            super(2, continuation);
            this.density = density;
            this.scope = scope;
            this.lazyListState = lazyListState;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            AwaitPointerEventScope eventScope = (AwaitPointerEventScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object awaited;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.receiver = eventScope;
                    this.label = 1;
                    awaited = eventScope.awaitPointerEvent(PointerEventPass.Initial, this);
                    if (awaited == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    awaited = obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            do {
                this.handlePointerEvent((PointerEvent) awaited);
                this.receiver = eventScope;
                this.label = 1;
                awaited = eventScope.awaitPointerEvent(PointerEventPass.Initial, this);
            } while (awaited != coroutineSuspended);
            return coroutineSuspended;
        }

        private void handlePointerEvent(PointerEvent pointerEvent) {
            int scrollType = ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion);
            if (!ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), scrollType)) {
                return;
            }
            PointerInputChange change = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
            if (change == null) {
                return;
            }
            long scrollDelta = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(change);
            float deltaY = Float.intBitsToFloat((int) (scrollDelta & 4294967295L));
            float deltaX = Float.intBitsToFloat((int) (scrollDelta >> 32));
            float combinedDelta = deltaY + deltaX;
            if (combinedDelta == 0.0F) {
                return;
            }
            change.consume();
            float stepPx = ComposeUnits.densityToPx(this.density, ComposeUnits.dp(50.0F));
            CoroutineUtils.launch(this.scope, new DensityHolder.DensityTask.RatioTask(combinedDelta * stepPx, this.lazyListState, null));
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            DensityHolder.DensityTask densityTask = new DensityHolder.DensityTask(this.density, this.scope, this.lazyListState, continuation);
            densityTask.receiver = obj;
            return densityTask;
        }

        public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
            return ((DensityHolder.DensityTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
        }

        public static final class RatioTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public Object coroutineSlot;
            public int label;
            public final float ratio;
            public final LazyListState lazyListState;

            public RatioTask(float ratio, LazyListState lazyListState, Continuation continuation) {
                super(2, continuation);
                this.ratio = ratio;
                this.lazyListState = lazyListState;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        FloatRef previousRef = new FloatRef();
                        AnimationSpec animationSpec = ComposeInteraction.tween(150, 0, null, 6);
                        Function2 block = (value, velocity) -> DensityHolder.DensityTask.RatioTask.onLazyListState(
                                this.lazyListState,
                                previousRef,
                                KotlinReflectBridge.unboxFloat(value),
                                KotlinReflectBridge.unboxFloat(velocity)
                        );
                        this.coroutineSlot = SpillingKt.nullOutSpilledVariable(previousRef);
                        this.label = 1;
                        Object animated = ComposeUiReflectBridge.SuspendAnimationKt_animate$default(
                                0.0F, this.ratio, 0.0F, animationSpec, block, this, 4, null
                        );
                        if (animated == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        FloatRef ignored = (FloatRef) this.coroutineSlot;
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new DensityHolder.DensityTask.RatioTask(this.ratio, this.lazyListState, continuation);
            }

            public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((DensityHolder.DensityTask.RatioTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            public static final Unit onLazyListState(LazyListState lazyListState, FloatRef floatRef, float currentVal, float velocity) {
                lazyListState.dispatchRawDelta(currentVal - floatRef.element);
                floatRef.element = currentVal;
                return Unit.INSTANCE;
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }
}
