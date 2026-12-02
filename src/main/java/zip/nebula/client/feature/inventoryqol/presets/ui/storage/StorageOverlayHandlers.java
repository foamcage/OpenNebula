package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.Easing;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.RenderEffect;
import androidx.compose.ui.graphics.RenderEffectKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerButton;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import java.util.List;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.feature.inventoryqol.custom.PanelFrame;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class StorageOverlayHandlers {

    private StorageOverlayHandlers() {
    }

    public static void drawSlotBorderRect(DrawScope drawScope, long color, long topLeft, long rectSize) {
        float strokePx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F));
        float cornerPx = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(
                StorageOverlayView.CORNER_SHAPE_SECONDARY.getTopStart(), rectSize, drawScope
        );
        float halfStroke = strokePx / 2.0F;
        long halfBits = (long) Float.floatToRawIntBits(halfStroke);
        long insetTopLeft = ComposeUnits.offsetPlus(topLeft, ComposeUnits.offset((halfBits << 32) | (halfBits & 4294967295L)));
        float innerWidth = Float.intBitsToFloat((int) (rectSize >> 32)) - strokePx;
        float innerHeight = Float.intBitsToFloat((int) (rectSize & 4294967295L)) - strokePx;
        long wBits = (long) Float.floatToRawIntBits(innerWidth);
        long hBits = (long) Float.floatToRawIntBits(innerHeight);
        long insetSize = ComposeUnits.sizeRaw((wBits << 32) | (hBits & 4294967295L));
        float adjustedCorner = cornerPx - halfStroke;
        long cornerBits = (long) Float.floatToRawIntBits(adjustedCorner);
        Stroke stroke = KotlinReflectBridge.newSynthetic(
                Stroke.class,
                "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                strokePx, 0.0F, 0, 0, null, 30, null
        );
        ComposeGraphics.drawRoundRect(
                drawScope,
                color,
                insetTopLeft,
                insetSize,
                ComposeUnits.cornerRadius((cornerBits << 32) | (cornerBits & 4294967295L)),
                stroke,
                0.0F,
                null,
                0,
                224
        );
    }

    public static Unit applySlideFadeLayer(Animatable animatable, GraphicsLayerScope layerScope) {
        float alpha = ((Number) animatable.getValue()).floatValue();
        layerScope.setAlpha(alpha);
        RenderEffect effect = null;
        if (alpha < 1.0F) {
            float yOffset = (float) MathKt.roundToInt(
                    (1.0F - alpha) * ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(layerScope, ComposeUnits.dp(4.0F))
            );
            effect = RenderEffectKt.OffsetEffect(0.0F, yOffset);
        }
        layerScope.setRenderEffect(effect);
        return Unit.INSTANCE;
    }

    public static MeasureResult measureOverlayPanelFrame(MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        PanelFrame frame = StoragePresetsFeature.INSTANCE.getUiStateParsed();
        long rawConstraints = ComposeUnits.constraintsUnbox(constraints);
        int targetWidthPx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp(frame.getWidth()));
        int constrainedWidth = ComposeTextUnitReflectBridge.ConstraintsKt_constrainWidth_K40F9xA(rawConstraints, targetWidthPx);
        int targetHeightPx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) frame.getHeight()));
        int constrainedHeight = ComposeTextUnitReflectBridge.ConstraintsKt_constrainHeight_K40F9xA(rawConstraints, targetHeightPx);
        Placeable placeable = ComposeLayout.measure(
                measurable,
                ComposeTextUnitReflectBridge.Constraints$Companion_fixed_JhjzzOo(Constraints.Companion, constrainedWidth, constrainedHeight)
        );
        return ComposeLayout.layout(
                measureScope,
                constrainedWidth,
                constrainedHeight,
                null,
                placementScope -> StorageOverlayView.onPlaceable(placeable, (Placeable.PlacementScope) placementScope),
                4
        );
    }

    public static String resolveReservedSlotHint(List matchers, StoragePresetsFeature feature, int slotIdx) {
        PresetItemMatcher matcher = matchers != null ? (PresetItemMatcher) CollectionsKt.getOrNull(matchers, slotIdx) : null;
        if (matcher == null) {
            return null;
        }
        String location = feature.resolveLabelForContext(matcher);
        return location != null
                ? "Reserved here, now in " + location + ", click to bring it"
                : "Reserved here, not found";
    }

    public static Unit dispatchCellInteraction(
            Function2 rightClickMenuCallback,
            Density density,
            Offset[] gridOrigin,
            Function2 clickCallback,
            int cellSizeDp,
            int slotIdx,
            boolean rightClick
    ) {
        if (rightClick && rightClickMenuCallback != null) {
            float cellPx = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) cellSizeDp));
            long origin = ComposeUnits.offsetUnbox(gridOrigin[0]);
            float dx = (float) (slotIdx % 9) * cellPx;
            float dy = (float) (slotIdx / 9 + 1) * cellPx;
            long dxBits = (long) Float.floatToRawIntBits(dx);
            long dyBits = (long) Float.floatToRawIntBits(dy);
            long anchor = ComposeUnits.offsetPlus(origin, ComposeUnits.offset((dxBits << 32) | (dyBits & 4294967295L)));
            rightClickMenuCallback.invoke(slotIdx, ComposeUnits.offsetBox(anchor));
        } else {
            clickCallback.invoke(slotIdx, rightClick);
        }
        return Unit.INSTANCE;
    }

    public static final class ItemsTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final List items;
        public final MutableLongState mutableLongState;

        public ItemsTask(List items, MutableLongState mutableLongState, Continuation continuation) {
            super(2, continuation);
            this.items = items;
            this.mutableLongState = mutableLongState;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            if (this.label != 0 && this.label != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            Function1 callback;
            do {
                if (!hasActivePulse(this.items)) {
                    return Unit.INSTANCE;
                }
                callback = number -> ItemsTask.onMutableLongState(this.mutableLongState, KotlinReflectBridge.unboxLong(number));
                this.label = 1;
            } while (MonotonicFrameClockKt.withFrameNanos(callback, this) != coroutineSuspended);
            return coroutineSuspended;
        }

        private static boolean hasActivePulse(List items) {
            long nowNanos = System.nanoTime();
            for (Object item : items) {
                Pair pair = (Pair) item;
                if (nowNanos - ((Number) pair.getSecond()).longValue() < 300000000L) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ItemsTask(this.items, this.mutableLongState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ItemsTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit onMutableLongState(MutableLongState mutableLongState, long frameNanos) {
            mutableLongState.setLongValue(System.nanoTime());
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class CloseSlotMenuRef extends FunctionReferenceImpl implements Function0 {

        public CloseSlotMenuRef(Object receiver) {
            super(0, receiver, StoragePresetsFeature.class, "closeSlotMenu", "closeSlotMenu()V", 0);
        }

        public final void dispatchTarget() {
            ((StoragePresetsFeature) this.receiver).updateStateSecondary();
        }

        @Override
        public Object invoke() {
            this.dispatchTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class AnimatableTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Animatable animatable;
        public final int coroutineLabel;
        public final Easing easing;

        public AnimatableTask(Animatable animatable, int coroutineLabel, Easing easing, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable;
            this.coroutineLabel = coroutineLabel;
            this.easing = easing;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    AnimationSpec spec = ComposeInteraction.tween(this.coroutineLabel, 0, this.easing, 2);
                    this.label = 1;
                    if (ComposeInteraction.animateTo(this.animatable, Float.valueOf(1.0F), spec, null, null, 12, this) == coroutineSuspended) {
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
            return new AnimatableTask(this.animatable, this.coroutineLabel, this.easing, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AnimatableTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class PresetsInfoFeatureHolder implements PointerInputEventHandler {

        public final StoragePresetsFeature presetsInfoFeature;

        public PresetsInfoFeatureHolder(StoragePresetsFeature presetsInfoFeature) {
            this.presetsInfoFeature = presetsInfoFeature;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object result = ComposeInteraction.detectTapGestures(
                    pointerInputScope,
                    null,
                    null,
                    null,
                    offset -> PresetsInfoFeatureHolder.onPresetsInfoFeature(this.presetsInfoFeature, (Offset) offset),
                    7,
                    continuation
            );
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }

        public static final Unit onPresetsInfoFeature(StoragePresetsFeature feature, Offset offset) {
            feature.requestFocusRefresh();
            feature.updateState();
            return Unit.INSTANCE;
        }
    }

    public static final class FunctionHolder implements PointerInputEventHandler {

        public final Function1 function;

        public FunctionHolder(Function1 function) {
            this.function = function;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object result = pointerInputScope.awaitPointerEventScope(new FunctionHolder.FunctionTask(this.function, null), continuation);
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }

        public static final class FunctionTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;
            public Object receiver;
            public final Function1 function;

            public FunctionTask(Function1 function, Continuation continuation) {
                super(2, continuation);
                this.function = function;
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
                        awaited = eventScope.awaitPointerEvent(PointerEventPass.Main, this);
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
                    this.handlePressEvent((PointerEvent) awaited);
                    this.receiver = eventScope;
                    this.label = 1;
                    awaited = eventScope.awaitPointerEvent(PointerEventPass.Main, this);
                } while (awaited != coroutineSuspended);
                return coroutineSuspended;
            }

            private void handlePressEvent(PointerEvent pointerEvent) {
                int pressType = ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion);
                if (!ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), pressType)) {
                    return;
                }
                PointerInputChange change = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                PointerButton button = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent);
                if (change == null || button == null) {
                    return;
                }
                int unboxed = ComposeUiReflectBridge.PointerButton_unbox_impl(button);
                if (ComposeInteraction.pointerButtonEquals(unboxed, ComposeUiReflectBridge.PointerButton$Companion_getPrimary_UOkNmuc(PointerButton.Companion))) {
                    this.function.invoke(Boolean.FALSE);
                    change.consume();
                } else if (ComposeInteraction.pointerButtonEquals(unboxed, ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion))) {
                    this.function.invoke(Boolean.TRUE);
                    change.consume();
                }
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                FunctionTask task = new FunctionTask(this.function, continuation);
                task.receiver = obj;
                return task;
            }

            public final Object executeAsync(AwaitPointerEventScope scope, Continuation continuation) {
                return ((FunctionTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class FunctionHolderPrimary implements PointerInputEventHandler {

        public final Function0 function;

        public FunctionHolderPrimary(Function0 function) {
            this.function = function;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object result = pointerInputScope.awaitPointerEventScope(new FunctionHolderPrimary.FunctionTask(this.function, null), continuation);
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }

        public static final class FunctionTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;
            public Object receiver;
            public final Function0 function;

            public FunctionTask(Function0 function, Continuation continuation) {
                super(2, continuation);
                this.function = function;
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
                    this.handleSecondaryPress((PointerEvent) awaited);
                    this.receiver = eventScope;
                    this.label = 1;
                    awaited = eventScope.awaitPointerEvent(PointerEventPass.Initial, this);
                } while (awaited != coroutineSuspended);
                return coroutineSuspended;
            }

            private void handleSecondaryPress(PointerEvent pointerEvent) {
                int pressType = ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion);
                if (!ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), pressType)) {
                    return;
                }
                PointerButton button = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent);
                int secondaryBtn = ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
                if (button == null || !ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(button), secondaryBtn)) {
                    return;
                }
                for (Object item : pointerEvent.getChanges()) {
                    ((PointerInputChange) item).consume();
                }
                this.function.invoke();
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                FunctionTask task = new FunctionTask(this.function, continuation);
                task.receiver = obj;
                return task;
            }

            public final Object executeAsync(AwaitPointerEventScope scope, Continuation continuation) {
                return ((FunctionTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class PresetsInfoFeatureTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final StoragePresetsFeature presetsInfoFeature;
        public final FocusRequester focusRequester;

        public PresetsInfoFeatureTaskPrimary(
                StoragePresetsFeature presetsInfoFeature,
                FocusRequester focusRequester,
                Continuation continuation
        ) {
            super(2, continuation);
            this.presetsInfoFeature = presetsInfoFeature;
            this.focusRequester = focusRequester;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (this.presetsInfoFeature.getCountState() > 0) {
                ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PresetsInfoFeatureTaskPrimary(this.presetsInfoFeature, this.focusRequester, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((PresetsInfoFeatureTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SettingsNameEntry implements DisposableEffectResult {

        public final StoragePresetsFeature presetsInfoFeature;

        public SettingsNameEntry(StoragePresetsFeature presetsInfoFeature) {
            this.presetsInfoFeature = presetsInfoFeature;
        }

        @Override
        public void dispose() {
            this.presetsInfoFeature.unregisterFocusTarget("settings name");
        }
    }
}
