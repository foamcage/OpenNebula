package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.SpringSpec;
import androidx.compose.foundation.ScrollState;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.unit.Density;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ExtendedAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

    public float factor;
    public float primaryFactor;
    public float secondaryFactor;
    public float alternateFactor;
    public float fallbackFactor;
    public int label;
    public Object receiver;

    public final Pair pair;
    public final Animatable animatable;
    public final Animatable primaryAnimatable;
    public final Density density;
    public final ScrollState scrollState;
    public final MutableState uiState;

    public ExtendedAsyncTask(
            Pair pair2,
            Animatable animatable2,
            Animatable primaryAnimatable2,
            Density density2,
            ScrollState scrollState2,
            MutableState uiState2,
            Continuation continuation
    ) {
        super(2, continuation);
        this.pair = pair2;
        this.animatable = animatable2;
        this.primaryAnimatable = primaryAnimatable2;
        this.density = density2;
        this.scrollState = scrollState2;
        this.uiState = uiState2;
    }

    public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
        return ((ExtendedAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override
    public final Object invokeSuspend(Object obj) {
        CoroutineScope scope = (CoroutineScope) this.receiver;
        Object suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        return switch (this.label) {
            case 0 -> handleInitialStep(obj, scope, suspended);
            case 1 -> handleSnapSecondStep(obj, scope, suspended);
            case 2 -> handleAfterSnapStep(obj, scope, suspended);
            case 3, 4 -> {
                ResultKt.throwOnFailure(obj);
                yield Unit.INSTANCE;
            }
            default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        };
    }

    private Object handleInitialStep(Object obj, CoroutineScope scope, Object suspended) {
        ResultKt.throwOnFailure(obj);
        if (this.pair == null) {
            return Unit.INSTANCE;
        }
        float targetOffset = KotlinReflectBridge.unboxFloat(this.pair.component1());
        float targetHeight = KotlinReflectBridge.unboxFloat(this.pair.component2());
        if (ModuleSettingsListUi.isUiStatePrimary(this.uiState)) {
            SpringSpec springSpec = ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.8F, 400.0F, null, 4, null);
            CoroutineUtils.launch(scope, new AsyncTask(this.animatable, targetOffset, springSpec, null));
            CoroutineUtils.launch(scope, new PrimaryAsyncTask(this.primaryAnimatable, targetHeight, springSpec, null));
            return scrollTargetIntoView(scope, targetOffset, targetHeight, suspended);
        }
        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
        this.factor = targetOffset;
        this.primaryFactor = targetHeight;
        this.label = 1;
        if (this.animatable.snapTo(Float.valueOf(targetOffset), this) == suspended) {
            return suspended;
        }
        return snapHeightAndScroll(scope, targetOffset, targetHeight, suspended);
    }

    private Object handleSnapSecondStep(Object obj, CoroutineScope scope, Object suspended) {
        float targetHeight = this.primaryFactor;
        float targetOffset = this.factor;
        ResultKt.throwOnFailure(obj);
        return snapHeightAndScroll(scope, targetOffset, targetHeight, suspended);
    }

    private Object snapHeightAndScroll(
            CoroutineScope scope,
            float targetOffset,
            float targetHeight,
            Object suspended
    ) {
        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
        this.factor = targetOffset;
        this.primaryFactor = targetHeight;
        this.label = 2;
        if (this.primaryAnimatable.snapTo(Float.valueOf(targetHeight), this) == suspended) {
            return suspended;
        }
        ModuleSettingsListUi.processUiStateExtra(this.uiState, true);
        return scrollTargetIntoView(scope, targetOffset, targetHeight, suspended);
    }

    private Object handleAfterSnapStep(Object obj, CoroutineScope scope, Object suspended) {
        float targetHeight = this.primaryFactor;
        float targetOffset = this.factor;
        ResultKt.throwOnFailure(obj);
        ModuleSettingsListUi.processUiStateExtra(this.uiState, true);
        return scrollTargetIntoView(scope, targetOffset, targetHeight, suspended);
    }

    private Object scrollTargetIntoView(
            CoroutineScope scope,
            float targetOffset,
            float targetHeight,
            Object suspended
    ) {
        float marginPx = ComposeUnits.densityToPx(this.density, ComposeUnits.dp(24.0F));
        float currentScroll = (float) this.scrollState.getValue();
        float viewportBottom = currentScroll + (float) this.scrollState.getViewportSize();
        if (targetOffset - marginPx < currentScroll) {
            int scrollTarget = RangesKt.coerceAtLeast(MathKt.roundToInt(targetOffset - marginPx), 0);
            saveScrollSpill(scope, targetOffset, targetHeight, marginPx, currentScroll, viewportBottom, 3);
            Object result = ComposeUiReflectBridge.ScrollState_animateScrollTo$default(
                    this.scrollState, scrollTarget, null, this, 2, null
            );
            if (result == suspended) {
                return suspended;
            }
        } else if (targetOffset + targetHeight + marginPx > viewportBottom) {
            int scrollTarget = MathKt.roundToInt(
                    targetOffset + targetHeight + marginPx - (float) this.scrollState.getViewportSize()
            );
            saveScrollSpill(scope, targetOffset, targetHeight, marginPx, currentScroll, viewportBottom, 4);
            Object result = ComposeUiReflectBridge.ScrollState_animateScrollTo$default(
                    this.scrollState, scrollTarget, null, this, 2, null
            );
            if (result == suspended) {
                return suspended;
            }
        }
        return Unit.INSTANCE;
    }

    private void saveScrollSpill(
            CoroutineScope scope,
            float targetOffset,
            float targetHeight,
            float marginPx,
            float currentScroll,
            float viewportBottom,
            int nextLabel
    ) {
        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
        this.factor = targetOffset;
        this.primaryFactor = targetHeight;
        this.secondaryFactor = marginPx;
        this.alternateFactor = currentScroll;
        this.fallbackFactor = viewportBottom;
        this.label = nextLabel;
    }

    @Override
    public Object invoke(Object obj, Object obj2) {
        return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
    }

    @Override
    public final Continuation create(Object obj, Continuation continuation) {
        ExtendedAsyncTask extendedAsyncTask = new ExtendedAsyncTask(
                this.pair,
                this.animatable,
                this.primaryAnimatable,
                this.density,
                this.scrollState,
                this.uiState,
                continuation
        );
        extendedAsyncTask.receiver = obj;
        return extendedAsyncTask;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Animatable animatable;
        public final float factor;
        public final SpringSpec springSpec;

        public AsyncTask(Animatable animatable2, float factor2, SpringSpec springSpec2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
            this.factor = factor2;
            this.springSpec = springSpec2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    Object animated = ComposeInteraction.animateTo(
                            this.animatable, Float.valueOf(this.factor), this.springSpec, null, null, 12, this
                    );
                    if (animated == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.animatable, this.factor, this.springSpec, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Animatable animatable;
        public final float factor;
        public final SpringSpec springSpec;

        public PrimaryAsyncTask(
                Animatable animatable2,
                float factor2,
                SpringSpec springSpec2,
                Continuation continuation
        ) {
            super(2, continuation);
            this.animatable = animatable2;
            this.factor = factor2;
            this.springSpec = springSpec2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    Object animated = ComposeInteraction.animateTo(
                            this.animatable, Float.valueOf(this.factor), this.springSpec, null, null, 12, this
                    );
                    if (animated == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PrimaryAsyncTask(this.animatable, this.factor, this.springSpec, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
