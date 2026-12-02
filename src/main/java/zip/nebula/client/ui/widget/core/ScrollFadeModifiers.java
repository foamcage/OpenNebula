package zip.nebula.client.ui.widget.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.gestures.ScrollScope;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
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
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ScrollFadeModifiers {

    public static final Modifier applyEdgeScrollFade(Modifier modifier, LazyListState lazyListState, float floatVal, Composer composer, int idx) {
        androidx.compose.runtime.State state = AnimateAsStateKt.animateFloatAsState(lazyListState.getCanScrollBackward() ? 1.0F : 0.0F, ComposeInteraction.tween(200, 0, null, 6), 0.0F, null, null, composer, 48, 28);
        androidx.compose.runtime.State state2 = AnimateAsStateKt.animateFloatAsState(lazyListState.getCanScrollForward() ? 1.0F : 0.0F, ComposeInteraction.tween(200, 0, null, 6), 0.0F, null, null, composer, 48, 28);
        Modifier modifier2 = modifier;
        boolean flag = false;
        Object obj = composer.rememberedValue();
        Object item;
        if (obj == Composer.Companion.getEmpty()) {
            item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> ScrollFadeModifiers.enableOffscreenCompositing((androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
            modifier2 = modifier;
            Function1 callback = (Function1) item;
            composer.updateRememberedValue(callback);
            item = callback;
        } else {
            item = obj;
        }
        modifier2 = GraphicsLayerModifierKt.graphicsLayer(modifier2, (Function1) item);
        flag = ((idx & 896 ^ 384) > 256 && composer.changed(floatVal) || (idx & 384) == 256) | composer.changed(state) | composer.changed(state2);
        item = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) contentDrawScope -> ScrollFadeModifiers.drawScrollFadeMasks(floatVal, state, state2, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope)));
        return DrawModifierKt.drawWithContent(modifier2, (Function1) item);
    }

    private static final float readTopFadeAlpha(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit drawScrollFadeMasks(float floatVal, androidx.compose.runtime.State state, androidx.compose.runtime.State state2, ContentDrawScope contentDrawScope) {
        contentDrawScope.drawContent();
        float amount = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, floatVal);
        long val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        int idx = (int) (val >> 32);
        int index = 0;
        float amount2 = RangesKt.coerceAtMost(amount, Float.intBitsToFloat(idx) / 2.0F);
        if (readTopFadeAlpha(state) > 0.0F) {
            DrawScope drawScope = contentDrawScope;
            Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
            Color[] colors = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - readTopFadeAlpha(state))), ComposeGraphics.colorBox(ComposeGraphics.colorBlack()) };
            androidx.compose.ui.graphics.Brush brush = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(Companion, CollectionsKt.listOf(colors), 0.0F, amount2, 0, 8, null);
            long val2 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            index = (int) (val2 & 4294967295L);
            float amount3 = Float.intBitsToFloat(index);
            long val3 = (long) Float.floatToRawIntBits(amount2);
            long val4 = (long) Float.floatToRawIntBits(amount3);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope, brush, 0L, ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L), 0.0F, null, null, ComposeGraphics.blendModeDstIn(), 58, null);
        }
        if (readBottomFadeAlpha(state2) > 0.0F) {
            DrawScope drawScope2 = contentDrawScope;
            Companion Companion2 = androidx.compose.ui.graphics.Brush.Companion;
            Color[] colors2 = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorBlack()), ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - readBottomFadeAlpha(state2))) };
            List list = CollectionsKt.listOf(colors2);
            val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            idx = (int) (val >> 32);
            int index2 = 0;
            float amount4 = Float.intBitsToFloat(idx) - amount2;
            val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            idx = (int) (val >> 32);
            index2 = 0;
            androidx.compose.ui.graphics.Brush brush2 = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(Companion2, list, amount4, Float.intBitsToFloat(idx), 0, 8, null);
            val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            idx = (int) (val >> 32);
            index2 = 0;
            float amount5 = Float.intBitsToFloat(idx) - amount2;
            float amount6 = 0.0F;
            long val5 = (long) Float.floatToRawIntBits(amount5);
            long val6 = (long) Float.floatToRawIntBits(amount6);
            long val7 = ComposeUnits.offset(val5 << 32 | val6 & 4294967295L);
            long val8 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            index2 = (int) (val8 & 4294967295L);
            amount6 = Float.intBitsToFloat(index2);
            long val9 = (long) Float.floatToRawIntBits(amount2);
            val6 = (long) Float.floatToRawIntBits(amount6);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope2, brush2, val7, ComposeUnits.sizeRaw(val9 << 32 | val6 & 4294967295L), 0.0F, null, null, ComposeGraphics.blendModeDstIn(), 56, null);
        }
        return Unit.INSTANCE;
    }

    private static final float readBottomFadeAlpha(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit enableOffscreenCompositing(GraphicsLayerScope graphicsLayerScope) {
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setCompositingStrategy_aDBOjCE(graphicsLayerScope, ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getOffscreen__NrFUSI(androidx.compose.ui.graphics.CompositingStrategy.Companion));
        return Unit.INSTANCE;
    }

    public static final Modifier applySmoothWheelScroll(Modifier modifier, LazyListState lazyListState, Composer composer, int idx) {
        boolean flag = false;
        boolean matched = false;
        final Composer _scopeComposer = composer;
        Object remembered = ComposeStateUtils.remember(composer, () -> EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, _scopeComposer));
        CoroutineScope scope2 = (CoroutineScope) remembered;
        flag = ((idx & 112 ^ 48) > 32 && composer.changed(lazyListState) || (idx & 48) == 32) | composer.changed(scope2);
        matched = false;
        remembered = ComposeStateUtils.remember(composer, flag, () -> new ScrollFadeModifiers.SmoothScrollController(lazyListState, scope2));
        ScrollFadeModifiers.SmoothScrollController smoothScrollController2 = (ScrollFadeModifiers.SmoothScrollController) remembered;
        remembered = modifier;
        ScrollFadeModifiers.SmoothScrollController smoothScrollController3 = smoothScrollController2;
        matched = composer.changedInstance(smoothScrollController2);
        Object cachedValue = composer.rememberedValue();
        Object item;
        if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
        } else {
            PointerInputEventHandler wheelScrollPointerHandler = new ScrollFadeModifiers.WheelScrollPointerHandler(smoothScrollController2);
            remembered = modifier;
            smoothScrollController3 = smoothScrollController2;
            composer.updateRememberedValue(wheelScrollPointerHandler);
            item = wheelScrollPointerHandler;
        }
        return SuspendingPointerInputFilterKt.pointerInput((Modifier) remembered, smoothScrollController3, (PointerInputEventHandler) item);
    }

    public static final class WheelScrollPointerHandler implements PointerInputEventHandler {

        public final ScrollFadeModifiers.SmoothScrollController smoothScroller;

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            byte sizeDp = 96;
            float amount = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, ComposeUnits.dp((float) sizeDp));
            Object obj = pointerInputScope.awaitPointerEventScope(new ScrollFadeModifiers.WheelScrollPointerHandler.WheelScrollLoop(this.smoothScroller, amount, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public WheelScrollPointerHandler(ScrollFadeModifiers.SmoothScrollController smoothScroller2) {
            this.smoothScroller = smoothScroller2;
        }

        public static final class WheelScrollLoop extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final ScrollFadeModifiers.SmoothScrollController smoothScroller;

            public final float scrollStepPx;

            public WheelScrollLoop(ScrollFadeModifiers.SmoothScrollController smoothScroller2, float scrollStepPx2, Continuation continuation) {
                super(2, continuation);
                this.smoothScroller = smoothScroller2;
                this.scrollStepPx = scrollStepPx2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Initial = PointerEventPass.Initial;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item = receiver2.awaitPointerEvent(Initial, continuation);
                        if (item == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion))) {
                        item = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                        if (item != null) {
                            PointerInputChange pointerInputChange = (PointerInputChange) item;
                            long val = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0(pointerInputChange);
                            int idx = (int) (val & 4294967295L);
                            float amount = Math.abs(Float.intBitsToFloat(idx));
                            idx = (int) (val >> 32);
                            if (!(amount <= Math.abs(Float.intBitsToFloat(idx)))) {
                                pointerInputChange.consume();
                                idx = (int) (val & 4294967295L);
                                this.smoothScroller.stopFactor(Float.intBitsToFloat(idx) * this.scrollStepPx);
                            }
                        }
                    }
                    PointerEventPass Initial2 = PointerEventPass.Initial;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item = receiver2.awaitPointerEvent(Initial2, continuation2);
                } while (item != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                ScrollFadeModifiers.WheelScrollPointerHandler.WheelScrollLoop wheelScrollLoop = new ScrollFadeModifiers.WheelScrollPointerHandler.WheelScrollLoop(this.smoothScroller, this.scrollStepPx, continuation);
                wheelScrollLoop.receiver = obj;
                return wheelScrollLoop;
            }

            public final Object invokePointerScope(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((ScrollFadeModifiers.WheelScrollPointerHandler.WheelScrollLoop) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokePointerScope((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

   public final static class SmoothScrollController {
      public final ScrollableState scrollableState;
      public final CoroutineScope coroutineScope;
      public float pendingScrollDelta;
      public Job scrollJob;

      public final void stopFactor(float floatVal) {
         this.pendingScrollDelta += floatVal;
         if (this.scrollJob != null) {
            KotlinStdlib.cancelJob(this.scrollJob, null, 1);
         }

         this.scrollJob = CoroutineUtils.launch(this.coroutineScope, new ScrollFadeModifiers.SmoothScrollController.AsyncTask(this, null));
      }

      public static final ScrollableState accessScrollableState(ScrollFadeModifiers.SmoothScrollController smoothScrollController) {
         return smoothScrollController.scrollableState;
      }

      public SmoothScrollController(ScrollableState scrollableState2, CoroutineScope coroutineScope2) {
         this.scrollableState = scrollableState2;
         this.coroutineScope = coroutineScope2;
      }

      public static final void assignPendingScrollDelta(ScrollFadeModifiers.SmoothScrollController smoothScrollController, float floatVal) {
         smoothScrollController.pendingScrollDelta = floatVal;
      }

      public static final float accessPendingScrollDelta(ScrollFadeModifiers.SmoothScrollController smoothScrollController) {
         return smoothScrollController.pendingScrollDelta;
      }

      public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public float factor;
         public Object payload;
         public int label;
         public final ScrollFadeModifiers.SmoothScrollController this$0;

         public AsyncTask(ScrollFadeModifiers.SmoothScrollController this0, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  float amount = ScrollFadeModifiers.SmoothScrollController.accessPendingScrollDelta(this.this$0);
                  FloatRef floatRef = new FloatRef();
                  ScrollableState scrollableState2 = ScrollFadeModifiers.SmoothScrollController.accessScrollableState(this.this$0);
                  Function2 scrollAnimationTask = new ScrollFadeModifiers.SmoothScrollController.AsyncTask.ScrollAnimationTask(amount, floatRef, this.this$0, null);
                  Continuation continuation = this;
                  this.payload = SpillingKt.nullOutSpilledVariable(floatRef);
                  this.factor = amount;
                  this.label = 1;
                  if (ComposeUiReflectBridge.ScrollableState_scroll$default(scrollableState2, null, scrollAnimationTask, continuation, 1, null) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  float factor2 = this.factor;
                  FloatRef payload2 = (FloatRef)this.payload;
                  ResultKt.throwOnFailure(obj);
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            ScrollFadeModifiers.SmoothScrollController.assignPendingScrollDelta(this.this$0, 0.0F);
            return Unit.INSTANCE;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new ScrollFadeModifiers.SmoothScrollController.AsyncTask(this.this$0, continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ScrollFadeModifiers.SmoothScrollController.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }

         public static final class ScrollAnimationTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public Object receiver;
            public final float factor;
            public final FloatRef floatRef;
            public final ScrollFadeModifiers.SmoothScrollController this$0;

            public ScrollAnimationTask(float factor2, FloatRef floatRef2, ScrollFadeModifiers.SmoothScrollController this0, Continuation continuation) {
               super(2, continuation);
               this.factor = factor2;
               this.floatRef = floatRef2;
               this.this$0 = this0;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
               ScrollScope receiver2 = (ScrollScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     float factor2 = this.factor;
                     AnimationSpec animationSpec = ComposeInteraction.tween(240, 0, EasingKt.getLinearOutSlowInEasing(), 2);
                     Function2 block = (number, number2) -> ScrollFadeModifiers.SmoothScrollController.AsyncTask.ScrollAnimationTask.resolveFloatRef(this.floatRef, this.this$0, receiver2, KotlinReflectBridge.unboxFloat(number), KotlinReflectBridge.unboxFloat(number2));
                     Continuation continuation = this;
                     this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                     this.label = 1;
                     if (ComposeUiReflectBridge.SuspendAnimationKt_animate$default(0.0F, factor2, 0.0F, animationSpec, block, continuation, 4, null) == coroutineSuspended) {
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
               ScrollFadeModifiers.SmoothScrollController.AsyncTask.ScrollAnimationTask scrollAnimationTask = new ScrollFadeModifiers.SmoothScrollController.AsyncTask.ScrollAnimationTask(this.factor, this.floatRef, this.this$0, continuation);
               scrollAnimationTask.receiver = obj;
               return scrollAnimationTask;
            }

            public final Object invokeSuspendBody(ScrollScope scrollScope, Continuation continuation) {
               return ((ScrollFadeModifiers.SmoothScrollController.AsyncTask.ScrollAnimationTask)this.create(scrollScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            public static final Unit resolveFloatRef(FloatRef floatRef2, ScrollFadeModifiers.SmoothScrollController smoothScrollController, ScrollScope scrollScope, float floatVal, float floatVal2) {
               float amount = floatVal - floatRef2.element;
               floatRef2.element = floatVal;
               ScrollFadeModifiers.SmoothScrollController.assignPendingScrollDelta(smoothScrollController, ScrollFadeModifiers.SmoothScrollController.accessPendingScrollDelta(smoothScrollController) - amount);
               scrollScope.scrollBy(amount);
               return Unit.INSTANCE;
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
               return this.invokeSuspendBody((ScrollScope)obj, (Continuation)obj2);
            }
         }
      }
   }
}
