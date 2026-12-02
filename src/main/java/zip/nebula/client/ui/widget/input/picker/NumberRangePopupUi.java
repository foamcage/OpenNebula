package zip.nebula.client.ui.widget.input.picker;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.ranges.RangesKt;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NumberRangePopupUi {

    private NumberRangePopupUi() {
    }

    public static float normalizeFraction(double value, double minBound, double maxBound) {
        if (minBound == maxBound) {
            return 0.0F;
        }
        return RangesKt.coerceIn((float) ((value - minBound) / (maxBound - minBound)), 0.0F, 1.0F);
    }

    public static boolean isClosestToMinThumb(
        float pointerX,
        int trackWidth,
        float edgePadding,
        MinMaxValue minMaxValue,
        double minBound,
        double maxBound
    ) {
        float minThumbX = NumberInputWidget.resolveFactor(
            normalizeFraction(minMaxValue.getMin(), minBound, maxBound), (float) trackWidth, edgePadding
        );
        float maxThumbX = NumberInputWidget.resolveFactor(
            normalizeFraction(minMaxValue.getMax(), minBound, maxBound), (float) trackWidth, edgePadding
        );
        if (minThumbX == maxThumbX) {
            return pointerX <= minThumbX;
        }
        return Math.abs(pointerX - minThumbX) <= Math.abs(pointerX - maxThumbX);
    }

    public static double computeValueAtPointer(
        float pointerX,
        int trackWidth,
        float edgePadding,
        double minBound,
        double maxBound
    ) {
        if (trackWidth == 0 || minBound == maxBound) {
            return minBound;
        }
        float fraction = NumberInputWidget.resolveFactorPrimary(pointerX, (float) trackWidth, edgePadding);
        return minBound + (maxBound - minBound) * (double) fraction;
    }

    public static void renderRangeTrack(
        MinMaxValue minMaxValue,
        double minBound,
        double maxBound,
        Function1 callback,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(2134749873);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean valChanged = (idx & 8) == 0
                ? composer2.changed(minMaxValue)
                : composer2.changedInstance(minMaxValue);
            index = idx | (valChanged ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(minBound) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(maxBound) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            State minMaxState = SnapshotStateKt.rememberUpdatedState(
                minMaxValue, composer2, MinMaxValue.COMPOSE_STABILITY | 14 & index
            );
            State callbackState = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 9);
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            long trackColor = ThemeColors.INSTANCE.progressTrack(composer2, 6);
            long thumbColor = ThemeColors.INSTANCE.onPrimary(composer2, 6);

            Object cachedTrackWidth = composer2.rememberedValue();
            if (cachedTrackWidth == Composer.Companion.getEmpty()) {
                cachedTrackWidth = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(cachedTrackWidth);
            }
            MutableIntState trackWidthState = (MutableIntState) cachedTrackWidth;

            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            float padPx = ComposeUnits.densityToPx(density, NumberInputWidget.getFACTOR());

            Object cachedHoveredMin = composer2.rememberedValue();
            if (cachedHoveredMin == Composer.Companion.getEmpty()) {
                cachedHoveredMin = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(cachedHoveredMin);
            }
            MutableState hoveredMinThumbState = (MutableState) cachedHoveredMin;

            boolean thumbsCoincident = normalizeFraction(minMaxValue.getMin(), minBound, maxBound)
                == normalizeFraction(minMaxValue.getMax(), minBound, maxBound);
            Boolean hoveredMinFlag = (Boolean) hoveredMinThumbState.getValue();
            boolean minGlowActive = Objects.equals(hoveredMinFlag, Boolean.TRUE)
                || (hoveredMinFlag != null && thumbsCoincident);
            boolean maxGlowActive = Objects.equals(hoveredMinFlag, Boolean.FALSE) && !thumbsCoincident;

            State minGlowState = AnimateAsStateKt.animateFloatAsState(
                minGlowActive ? 1.0F : 0.0F, ComposeInteraction.tween(180, 0, null, 6), 0.0F, null, null, composer2, 48, 28
            );
            State maxGlowState = AnimateAsStateKt.animateFloatAsState(
                maxGlowActive ? 1.0F : 0.0F, ComposeInteraction.tween(180, 0, null, 6), 0.0F, null, null, composer2, 48, 28
            );

            Modifier trackHitMod = ComposeLayout.height(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(20.0F)
            );
            Object cachedSizeCb = composer2.rememberedValue();
            if (cachedSizeCb == Composer.Companion.getEmpty()) {
                Function1 sizeCb = intSize -> {
                    long raw = ComposeUnits.intSizeUnbox((IntSize) intSize);
                    trackWidthState.setIntValue((int) (raw >> 32));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(sizeCb);
                cachedSizeCb = sizeCb;
            }
            trackHitMod = OnRemeasuredModifierKt.onSizeChanged(trackHitMod, (Function1) cachedSizeCb);

            boolean minMaxChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changedInstance(minMaxValue));
            boolean hoverDepsChanged = composer2.changed(padPx)
                | minMaxChanged
                | (index & 112) == 32
                | (index & 896) == 256;

            int enterType = ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion);
            Object cachedEnterCb = composer2.rememberedValue();
            if (hoverDepsChanged || cachedEnterCb == Composer.Companion.getEmpty()) {
                Function2 enterCb = (scope, event) -> updateHoveredThumb(
                    padPx, minMaxValue, minBound, maxBound, trackWidthState, hoveredMinThumbState, (PointerEvent) event
                );
                composer2.updateRememberedValue(enterCb);
                cachedEnterCb = enterCb;
            }
            trackHitMod = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(
                trackHitMod, enterType, null, (Function2) cachedEnterCb, 2, null
            );

            int moveType = ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion);
            Object cachedMoveCb = composer2.rememberedValue();
            if (hoverDepsChanged || cachedMoveCb == Composer.Companion.getEmpty()) {
                Function2 moveCb = (scope, event) -> updateHoveredThumb(
                    padPx, minMaxValue, minBound, maxBound, trackWidthState, hoveredMinThumbState, (PointerEvent) event
                );
                composer2.updateRememberedValue(moveCb);
                cachedMoveCb = moveCb;
            }
            trackHitMod = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(
                trackHitMod, moveType, null, (Function2) cachedMoveCb, 2, null
            );

            int exitType = ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion);
            Object cachedExitCb = composer2.rememberedValue();
            if (cachedExitCb == Composer.Companion.getEmpty()) {
                Function2 exitCb = (scope, event) -> {
                    hoveredMinThumbState.setValue(null);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(exitCb);
                cachedExitCb = exitCb;
            }
            trackHitMod = ComposeInteraction.pointerHoverIcon(
                ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(
                    trackHitMod, exitType, null, (Function2) cachedExitCb, 2, null
                ),
                PointerIcon.Companion.getHand(), false, 2
            );

            boolean gestureDepsChanged = composer2.changed(minMaxState)
                | (index & 112) == 32
                | (index & 896) == 256
                | composer2.changed(callbackState);
            Object cachedTapHandler = composer2.rememberedValue();
            if (gestureDepsChanged || cachedTapHandler == Composer.Companion.getEmpty()) {
                cachedTapHandler = new RangeTapHandler(minBound, maxBound, minMaxState, callbackState);
                composer2.updateRememberedValue(cachedTapHandler);
            }
            trackHitMod = SuspendingPointerInputFilterKt.pointerInput(
                trackHitMod, minBound, maxBound, (PointerInputEventHandler) cachedTapHandler
            );

            Object cachedDragHandler = composer2.rememberedValue();
            if (gestureDepsChanged || cachedDragHandler == Composer.Companion.getEmpty()) {
                cachedDragHandler = new RangeDragHandler(minBound, maxBound, minMaxState, callbackState);
                composer2.updateRememberedValue(cachedDragHandler);
            }
            Modifier containerMod = SuspendingPointerInputFilterKt.pointerInput(
                trackHitMod, minBound, maxBound, (PointerInputEventHandler) cachedDragHandler
            );

            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, containerMod);

            Modifier canvasMod = ComposeLayout.height(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(6.0F)
            );
            boolean drawDepsChanged = minMaxChanged
                | (index & 112) == 32
                | (index & 896) == 256
                | composer2.changed(trackColor)
                | composer2.changed(primaryColor)
                | composer2.changed(thumbColor)
                | composer2.changed(minGlowState)
                | composer2.changed(maxGlowState);
            Object cachedDrawCb = composer2.rememberedValue();
            if (drawDepsChanged || cachedDrawCb == Composer.Companion.getEmpty()) {
                Function1 drawCb = drawScope -> drawRangeTrack(
                    minMaxValue, minBound, maxBound, trackColor, primaryColor, thumbColor,
                    minGlowState, maxGlowState, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(drawCb);
                cachedDrawCb = drawCb;
            }
            CanvasKt.Canvas(canvasMod, (Function1) cachedDrawCb, composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderRangeTrack(
                    minMaxValue, minBound, maxBound, callback,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static Unit updateHoveredThumb(
        float padPx,
        MinMaxValue minMaxValue,
        double minBound,
        double maxBound,
        MutableIntState trackWidthState,
        MutableState hoveredMinThumbState,
        PointerEvent pointerEvent
    ) {
        long rawPos = ComposeInteraction.pointerPosition(
            (PointerInputChange) CollectionsKt.first(pointerEvent.getChanges())
        );
        float pxX = Float.intBitsToFloat((int) (rawPos >> 32));
        hoveredMinThumbState.setValue(
            isClosestToMinThumb(pxX, trackWidthState.getIntValue(), padPx, minMaxValue, minBound, maxBound)
        );
        return Unit.INSTANCE;
    }

    public static Unit drawRangeTrack(
        MinMaxValue minMaxValue,
        double minBound,
        double maxBound,
        long trackColor,
        long fillColor,
        long thumbColor,
        State minGlowState,
        State maxGlowState,
        DrawScope drawScope
    ) {
        float padPx = ComposeGraphics.drawScopeToPx(drawScope, NumberInputWidget.getFACTOR());
        long rawSize = ComposeGraphics.drawScopeSize(drawScope);
        float width = Float.intBitsToFloat((int) (rawSize >> 32));
        float height = Float.intBitsToFloat((int) (rawSize & 0xFFFFFFFFL));
        float minThumbX = NumberInputWidget.resolveFactor(
            normalizeFraction(minMaxValue.getMin(), minBound, maxBound), width, padPx
        );
        float maxThumbX = NumberInputWidget.resolveFactor(
            normalizeFraction(minMaxValue.getMax(), minBound, maxBound), width, padPx
        );
        float halfHeight = height / 2.0F;
        long halfHeightBits = (long) Float.floatToRawIntBits(halfHeight);
        long cornerRadius = ComposeUnits.cornerRadius(halfHeightBits << 32 | halfHeightBits & 0xFFFFFFFFL);

        ComposeGraphics.drawRoundRect(drawScope, trackColor, 0L, rawSize, cornerRadius, null, 0.0F, null, 0, 242);

        long fillOffset = ComposeUnits.offset(
            ((long) Float.floatToRawIntBits(minThumbX)) << 32 | ((long) Float.floatToRawIntBits(0.0F)) & 0xFFFFFFFFL
        );
        long fillSize = ComposeUnits.sizeRaw(
            ((long) Float.floatToRawIntBits(maxThumbX - minThumbX)) << 32
                | ((long) Float.floatToRawIntBits(height)) & 0xFFFFFFFFL
        );
        ComposeGraphics.drawRoundRect(drawScope, fillColor, fillOffset, fillSize, cornerRadius, null, 0.0F, null, 0, 240);

        drawThumbWithGlow(drawScope, minThumbX, height, thumbColor, fillColor, minGlowState);
        if (minThumbX != maxThumbX) {
            drawThumbWithGlow(drawScope, maxThumbX, height, thumbColor, fillColor, maxGlowState);
        }
        return Unit.INSTANCE;
    }

    private static void drawThumbWithGlow(
        DrawScope drawScope,
        float thumbX,
        float height,
        long thumbColor,
        long fillColor,
        State glowState
    ) {
        long halfHeightBits = (long) Float.floatToRawIntBits(height / 2.0F);
        long center = ComposeUnits.offset(((long) Float.floatToRawIntBits(thumbX)) << 32 | halfHeightBits & 0xFFFFFFFFL);
        ComposeGraphics.drawCircle(drawScope, thumbColor, height, center, 0.0F, null, null, 0, 120);
        float glow = KotlinReflectBridge.unboxFloat(glowState.getValue());
        if (glow > 0.0F) {
            long glowColor = ComposeGraphics.colorWithAlpha(fillColor, 0.4F * glow);
            float glowRadius = height * (1.0F + 0.5F * glow);
            ComposeGraphics.drawCircle(drawScope, glowColor, glowRadius, center, 0.0F, null, null, 0, 120);
        }
    }

    private static MinMaxValue applyThumbMove(MinMaxValue current, double targetValue, boolean moveMinThumb) {
        if (moveMinThumb) {
            return MinMaxValue.copyWithDefaults(current, RangesKt.coerceAtMost(targetValue, current.getMax()), 0.0, 2, null);
        }
        return MinMaxValue.copyWithDefaults(current, 0.0, RangesKt.coerceAtLeast(targetValue, current.getMin()), 1, null);
    }

    public static final class RangeDragHandler implements PointerInputEventHandler {

        private final double minBound;
        private final double maxBound;
        private final State minMaxState;
        private final State callbackState;

        public RangeDragHandler(double minBound, double maxBound, State minMaxState, State callbackState) {
            this.minBound = minBound;
            this.maxBound = maxBound;
            this.minMaxState = minMaxState;
            this.callbackState = callbackState;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            BooleanRef moveMinRef = new BooleanRef();
            moveMinRef.element = true;
            Function1 onDragStart = offset -> {
                long raw = ComposeUnits.offsetUnbox((Offset) offset);
                float pxX = Float.intBitsToFloat((int) (raw >> 32));
                int width = (int) (ComposeInteraction.pointerScopeSize(pointerInputScope) >> 32);
                float padPx = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(
                    pointerInputScope, NumberInputWidget.getFACTOR()
                );
                moveMinRef.element = isClosestToMinThumb(
                    pxX, width, padPx, (MinMaxValue) this.minMaxState.getValue(), this.minBound, this.maxBound
                );
                return Unit.INSTANCE;
            };
            Function2 onDrag = (change, offset) -> {
                long raw = ComposeInteraction.pointerPosition((PointerInputChange) change);
                float pxX = Float.intBitsToFloat((int) (raw >> 32));
                int width = (int) (ComposeInteraction.pointerScopeSize(pointerInputScope) >> 32);
                float padPx = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(
                    pointerInputScope, NumberInputWidget.getFACTOR()
                );
                double nextValue = computeValueAtPointer(pxX, width, padPx, this.minBound, this.maxBound);
                MinMaxValue current = (MinMaxValue) this.minMaxState.getValue();
                ((Function1) this.callbackState.getValue()).invoke(
                    applyThumbMove(current, nextValue, moveMinRef.element)
                );
                return Unit.INSTANCE;
            };
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(
                pointerInputScope, onDragStart, null, null, onDrag, continuation, 6, null
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }

    public static final class RangeTapHandler implements PointerInputEventHandler {

        private final double minBound;
        private final double maxBound;
        private final State minMaxState;
        private final State callbackState;

        public RangeTapHandler(double minBound, double maxBound, State minMaxState, State callbackState) {
            this.minBound = minBound;
            this.maxBound = maxBound;
            this.minMaxState = minMaxState;
            this.callbackState = callbackState;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Function1 onTap = offset -> {
                float padPx = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(
                    pointerInputScope, NumberInputWidget.getFACTOR()
                );
                long raw = ComposeUnits.offsetUnbox((Offset) offset);
                float pxX = Float.intBitsToFloat((int) (raw >> 32));
                int width = (int) (ComposeInteraction.pointerScopeSize(pointerInputScope) >> 32);
                MinMaxValue current = (MinMaxValue) this.minMaxState.getValue();
                boolean moveMin = isClosestToMinThumb(pxX, width, padPx, current, this.minBound, this.maxBound);
                double nextValue = computeValueAtPointer(pxX, width, padPx, this.minBound, this.maxBound);
                ((Function1) this.callbackState.getValue()).invoke(applyThumbMove(current, nextValue, moveMin));
                return Unit.INSTANCE;
            };
            Object obj = ComposeInteraction.detectTapGestures(
                pointerInputScope, null, null, null, onTap, 7, continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }
}
