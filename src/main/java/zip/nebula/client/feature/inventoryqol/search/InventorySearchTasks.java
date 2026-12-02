package zip.nebula.client.feature.inventoryqol.search;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.AnimationSpecKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.ui.focus.FocusRequester;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Job;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class InventorySearchTasks {

    private InventorySearchTasks() {
    }

    public static final class FocusRequesterTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final FocusRequester focusRequester;

        public FocusRequesterTask(FocusRequester focusRequester, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Function1 callback = number -> InventorySearchTasks.FocusRequesterTask.onTimestamp(KotlinReflectBridge.unboxLong(number));
                    this.label = 1;
                    if (MonotonicFrameClockKt.withFrameNanos(callback, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new InventorySearchTasks.FocusRequesterTask(this.focusRequester, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((InventorySearchTasks.FocusRequesterTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit onTimestamp(long frameNanos) {
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AnimatableTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Animatable animatable;
        public final Animatable animatablePrimary;

        public AnimatableTask(Animatable animatable, Animatable animatablePrimary, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable;
            this.animatablePrimary = animatablePrimary;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Function2 scopeBlock = new InventorySearchTasks.AnimatableTask.AnimatableTaskPrimary(
                            this.animatable, this.animatablePrimary, null
                    );
                    this.label = 1;
                    if (CoroutineScopeKt.coroutineScope(scopeBlock, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            if (!InventorySearchFeature.matchesInventorySearchFeature(InventorySearchFeature.INSTANCE)) {
                InventorySearchFeature.processInventorySearchFeature(InventorySearchFeature.INSTANCE, false);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new InventorySearchTasks.AnimatableTask(this.animatable, this.animatablePrimary, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((InventorySearchTasks.AnimatableTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class AnimatableTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

            public int label;
            public Object receiver;
            public final Animatable animatable;
            public final Animatable animatablePrimary;

            public AnimatableTaskPrimary(Animatable animatable, Animatable animatablePrimary, Continuation continuation) {
                super(2, continuation);
                this.animatable = animatable;
                this.animatablePrimary = animatablePrimary;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope scope = (CoroutineScope) this.receiver;
                if (this.label != 0) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
                Job job;
                if (InventorySearchFeature.matchesInventorySearchFeature(InventorySearchFeature.INSTANCE)) {
                    CoroutineUtils.launch(scope, new TweenStepTask(this.animatable, 1.0F, ComposeInteraction.tween(110, 0, EasingKt.getFastOutSlowInEasing(), 2), null));
                    job = CoroutineUtils.launch(scope, new TweenStepTask(this.animatablePrimary, 1.0F, AnimationSpecKt.tween(170, 60, EasingKt.getFastOutSlowInEasing()), null));
                } else {
                    CoroutineUtils.launch(scope, new TweenStepTask(this.animatablePrimary, 0.0F, ComposeInteraction.tween(120, 0, EasingKt.getFastOutSlowInEasing(), 2), null));
                    job = CoroutineUtils.launch(scope, new TweenStepTask(this.animatable, 0.0F, AnimationSpecKt.tween(110, 70, EasingKt.getFastOutSlowInEasing()), null));
                }
                return job;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                InventorySearchTasks.AnimatableTask.AnimatableTaskPrimary task = new InventorySearchTasks.AnimatableTask.AnimatableTaskPrimary(
                        this.animatable, this.animatablePrimary, continuation
                );
                task.receiver = obj;
                return task;
            }

            public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((InventorySearchTasks.AnimatableTask.AnimatableTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }

        public static final class TweenStepTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public int label;
            public final Animatable animatable;
            public final float targetValue;
            public final AnimationSpec animationSpec;

            public TweenStepTask(Animatable animatable, float targetValue, AnimationSpec animationSpec, Continuation continuation) {
                super(2, continuation);
                this.animatable = animatable;
                this.targetValue = targetValue;
                this.animationSpec = animationSpec;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        this.label = 1;
                        Object animated = ComposeInteraction.animateTo(
                                this.animatable, Float.valueOf(this.targetValue), this.animationSpec, null, null, 12, this
                        );
                        if (animated == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new TweenStepTask(this.animatable, this.targetValue, this.animationSpec, continuation);
            }

            public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((TweenStepTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }
}
