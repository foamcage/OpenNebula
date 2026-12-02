package zip.nebula.client.ui.widget.core;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.gestures.ScrollScope;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.CompositingStrategy;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ScrollFadeModifiers {

    public static final Modifier applyEdgeScrollFade(
        Modifier modifier, LazyListState lazyListState, float fadeWidthDp, Composer composer, int idx
    ) {
        State topAlphaState = AnimateAsStateKt.animateFloatAsState(
            lazyListState.getCanScrollBackward() ? 1.0F : 0.0F,
            ComposeInteraction.tween(200, 0, null, 6), 0.0F, null, null, composer, 48, 28
        );
        State bottomAlphaState = AnimateAsStateKt.animateFloatAsState(
            lazyListState.getCanScrollForward() ? 1.0F : 0.0F,
            ComposeInteraction.tween(200, 0, null, 6), 0.0F, null, null, composer, 48, 28
        );
        Object cachedLayer = composer.rememberedValue();
        if (cachedLayer == Composer.Companion.getEmpty()) {
            cachedLayer = (Function1) scope -> enableOffscreenCompositing((GraphicsLayerScope) scope);
            composer.updateRememberedValue(cachedLayer);
        }
        Modifier offscreenMod = GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) cachedLayer);
        boolean widthDirty = ((idx & 896 ^ 384) > 256 && composer.changed(fadeWidthDp)) || (idx & 384) == 256;
        boolean maskDirty = widthDirty | composer.changed(topAlphaState) | composer.changed(bottomAlphaState);
        Function1 drawCallback = (Function1) ComposeStateUtils.remember(
            composer, maskDirty,
            () -> (Function1) scope ->
                drawScrollFadeMasks(fadeWidthDp, topAlphaState, bottomAlphaState, (ContentDrawScope) scope)
        );
        return DrawModifierKt.drawWithContent(offscreenMod, drawCallback);
    }

    private static float readFloatState(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit drawScrollFadeMasks(
        float fadeWidthDp, State topAlphaState, State bottomAlphaState, ContentDrawScope contentDrawScope
    ) {
        contentDrawScope.drawContent();
        long scopeSize = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        float scopeW = Float.intBitsToFloat((int) (scopeSize >> 32));
        float scopeH = Float.intBitsToFloat((int) (scopeSize & 0xFFFFFFFFL));
        float requestedFadePx = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(
            contentDrawScope, fadeWidthDp
        );
        float fadePx = RangesKt.coerceAtMost(requestedFadePx, scopeW / 2.0F);
        long rawW = (long) Float.floatToRawIntBits(fadePx);
        long rawH = (long) Float.floatToRawIntBits(scopeH);
        long maskSize = ComposeUnits.sizeRaw(rawW << 32 | rawH & 0xFFFFFFFFL);
        float topAlpha = readFloatState(topAlphaState);
        if (topAlpha > 0.0F) {
            List<Color> startColors = CollectionsKt.listOf(
                ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - topAlpha)),
                ComposeGraphics.colorBox(ComposeGraphics.colorBlack())
            );
            Brush startBrush = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(
                Brush.Companion, startColors, 0.0F, fadePx, 0, 8, null
            );
            ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
                contentDrawScope, startBrush, 0L, maskSize, 0.0F, null, null,
                ComposeGraphics.blendModeDstIn(), 58, null
            );
        }
        float bottomAlpha = readFloatState(bottomAlphaState);
        if (bottomAlpha > 0.0F) {
            List<Color> endColors = CollectionsKt.listOf(
                ComposeGraphics.colorBox(ComposeGraphics.colorBlack()),
                ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - bottomAlpha))
            );
            float rightStart = scopeW - fadePx;
            Brush endBrush = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(
                Brush.Companion, endColors, rightStart, scopeW, 0, 8, null
            );
            long rawX = (long) Float.floatToRawIntBits(rightStart);
            long rawY = (long) Float.floatToRawIntBits(0.0F);
            long rightTopLeft = ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
                contentDrawScope, endBrush, rightTopLeft, maskSize, 0.0F, null, null,
                ComposeGraphics.blendModeDstIn(), 56, null
            );
        }
        return Unit.INSTANCE;
    }

    public static final Unit enableOffscreenCompositing(GraphicsLayerScope graphicsLayerScope) {
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setCompositingStrategy_aDBOjCE(
            graphicsLayerScope,
            ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getOffscreen__NrFUSI(
                CompositingStrategy.Companion
            )
        );
        return Unit.INSTANCE;
    }

    public static final Modifier applySmoothWheelScroll(
        Modifier modifier, LazyListState lazyListState, Composer composer, int idx
    ) {
        final Composer scopeComposer = composer;
        CoroutineScope coroutineScope = (CoroutineScope) ComposeStateUtils.remember(
            composer, () -> EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, scopeComposer)
        );
        boolean listChanged = ((idx & 112 ^ 48) > 32 && composer.changed(lazyListState)) || (idx & 48) == 32;
        boolean controllerDirty = listChanged | composer.changed(coroutineScope);
        SmoothScrollController controller = (SmoothScrollController) ComposeStateUtils.remember(
            composer, controllerDirty, () -> new SmoothScrollController(lazyListState, coroutineScope)
        );
        boolean handlerDirty = composer.changedInstance(controller);
        Object cachedHandler = composer.rememberedValue();
        PointerInputEventHandler handler;
        if (!handlerDirty && cachedHandler != Composer.Companion.getEmpty()) {
            handler = (PointerInputEventHandler) cachedHandler;
        } else {
            handler = new WheelScrollPointerHandler(controller);
            composer.updateRememberedValue(handler);
        }
        return SuspendingPointerInputFilterKt.pointerInput(modifier, controller, handler);
    }

    public static final class WheelScrollPointerHandler implements PointerInputEventHandler {

        public final SmoothScrollController smoothScroller;

        public WheelScrollPointerHandler(SmoothScrollController smoothScroller2) {
            this.smoothScroller = smoothScroller2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            float stepPx = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(
                pointerInputScope, ComposeUnits.dp(96.0F)
            );
            Object obj = pointerInputScope.awaitPointerEventScope(
                new WheelScrollLoop(this.smoothScroller, stepPx, null), continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class WheelScrollLoop extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final SmoothScrollController smoothScroller;

            public final float scrollStepPx;

            public WheelScrollLoop(
                SmoothScrollController smoothScroller2, float scrollStepPx2, Continuation continuation
            ) {
                super(2, continuation);
                this.smoothScroller = smoothScroller2;
                this.scrollStepPx = scrollStepPx2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope pointerScope = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object awaitedEvent;
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        this.receiver = pointerScope;
                        this.label = 1;
                        awaitedEvent = pointerScope.awaitPointerEvent(PointerEventPass.Initial, this);
                        if (awaitedEvent == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        awaitedEvent = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    this.tryConsumeVerticalScroll((PointerEvent) awaitedEvent);
                    this.receiver = pointerScope;
                    this.label = 1;
                    awaitedEvent = pointerScope.awaitPointerEvent(PointerEventPass.Initial, this);
                } while (awaitedEvent != coroutineSuspended);
                return coroutineSuspended;
            }

            private void tryConsumeVerticalScroll(PointerEvent pointerEvent) {
                int scrollType = ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(
                    PointerEventType.Companion
                );
                if (!ComposeInteraction.pointerEventTypeEquals(
                    ComposeInteraction.pointerEventType(pointerEvent), scrollType
                )) {
                    return;
                }
                PointerInputChange change = CollectionsKt.firstOrNull(pointerEvent.getChanges());
                if (change == null) {
                    return;
                }
                long delta = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(change);
                float dx = Float.intBitsToFloat((int) (delta >> 32));
                float dy = Float.intBitsToFloat((int) (delta & 0xFFFFFFFFL));
                if (Math.abs(dy) > Math.abs(dx)) {
                    change.consume();
                    this.smoothScroller.stopFactor(dy * this.scrollStepPx);
                }
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                WheelScrollLoop loop = new WheelScrollLoop(this.smoothScroller, this.scrollStepPx, continuation);
                loop.receiver = obj;
                return loop;
            }

            public final Object invokePointerScope(
                AwaitPointerEventScope awaitPointerEventScope, Continuation continuation
            ) {
                return ((WheelScrollLoop) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokePointerScope((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class SmoothScrollController {

        public final ScrollableState scrollableState;

        public final CoroutineScope coroutineScope;

        public float pendingScrollDelta;

        public Job scrollJob;

        public SmoothScrollController(ScrollableState scrollableState2, CoroutineScope coroutineScope2) {
            this.scrollableState = scrollableState2;
            this.coroutineScope = coroutineScope2;
        }

        public final void stopFactor(float deltaPx) {
            this.pendingScrollDelta += deltaPx;
            if (this.scrollJob != null) {
                KotlinStdlib.cancelJob(this.scrollJob, null, 1);
            }
            this.scrollJob = CoroutineUtils.launch(this.coroutineScope, new AsyncTask(this, null));
        }

        public static final ScrollableState accessScrollableState(SmoothScrollController controller) {
            return controller.scrollableState;
        }

        public static final void assignPendingScrollDelta(SmoothScrollController controller, float delta) {
            controller.pendingScrollDelta = delta;
        }

        public static final float accessPendingScrollDelta(SmoothScrollController controller) {
            return controller.pendingScrollDelta;
        }

        public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public float factor;

            public Object payload;

            public int label;

            public final SmoothScrollController this$0;

            public AsyncTask(SmoothScrollController this0, Continuation continuation) {
                super(2, continuation);
                this.this$0 = this0;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        float amount = SmoothScrollController.accessPendingScrollDelta(this.this$0);
                        FloatRef floatRef = new FloatRef();
                        ScrollableState scrollable = SmoothScrollController.accessScrollableState(this.this$0);
                        Function2 animTask = new ScrollAnimationTask(amount, floatRef, this.this$0, null);
                        this.payload = SpillingKt.nullOutSpilledVariable(floatRef);
                        this.factor = amount;
                        this.label = 1;
                        if (ComposeUiReflectBridge.ScrollableState_scroll$default(
                            scrollable, null, animTask, this, 1, null
                        ) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                SmoothScrollController.assignPendingScrollDelta(this.this$0, 0.0F);
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new AsyncTask(this.this$0, continuation);
            }

            public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
                return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
            }

            public static final class ScrollAnimationTask extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public Object receiver;

                public final float factor;

                public final FloatRef floatRef;

                public final SmoothScrollController this$0;

                public ScrollAnimationTask(
                    float factor2, FloatRef floatRef2, SmoothScrollController this0, Continuation continuation
                ) {
                    super(2, continuation);
                    this.factor = factor2;
                    this.floatRef = floatRef2;
                    this.this$0 = this0;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    ScrollScope scrollScope = (ScrollScope) this.receiver;
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch (this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            AnimationSpec spec = ComposeInteraction.tween(
                                240, 0, EasingKt.getLinearOutSlowInEasing(), 2
                            );
                            Function2 stepFn = (valObj, velObj) -> resolveFloatRef(
                                this.floatRef, this.this$0, scrollScope,
                                KotlinReflectBridge.unboxFloat(valObj),
                                KotlinReflectBridge.unboxFloat(velObj)
                            );
                            this.receiver = SpillingKt.nullOutSpilledVariable(scrollScope);
                            this.label = 1;
                            if (ComposeUiReflectBridge.SuspendAnimationKt_animate$default(
                                0.0F, this.factor, 0.0F, spec, stepFn, this, 4, null
                            ) == coroutineSuspended) {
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
                    ScrollAnimationTask task = new ScrollAnimationTask(
                        this.factor, this.floatRef, this.this$0, continuation
                    );
                    task.receiver = obj;
                    return task;
                }

                public final Object invokeSuspendBody(ScrollScope scrollScope, Continuation continuation) {
                    return ((ScrollAnimationTask) this.create(scrollScope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                public static final Unit resolveFloatRef(
                    FloatRef floatRef2,
                    SmoothScrollController controller,
                    ScrollScope scrollScope,
                    float currentVal,
                    float velocity
                ) {
                    float step = currentVal - floatRef2.element;
                    floatRef2.element = currentVal;
                    SmoothScrollController.assignPendingScrollDelta(
                        controller, SmoothScrollController.accessPendingScrollDelta(controller) - step
                    );
                    scrollScope.scrollBy(step);
                    return Unit.INSTANCE;
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.invokeSuspendBody((ScrollScope) obj, (Continuation) obj2);
                }
            }
        }
    }
}
