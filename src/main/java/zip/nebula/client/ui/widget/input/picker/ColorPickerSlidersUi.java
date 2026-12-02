package zip.nebula.client.ui.widget.input.picker;

import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.State;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ColorPickerSlidersUi {

    private ColorPickerSlidersUi() {
    }

    public static void drawCheckerboard(DrawScope drawScope) {
        float tilePx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(4.0F));
        long canvasSize = ComposeGraphics.drawScopeSize(drawScope);
        int rows = (int) (Float.intBitsToFloat((int) (canvasSize & 0xFFFFFFFFL)) / tilePx) + 1;
        int cols = (int) (Float.intBitsToFloat((int) (canvasSize >> 32)) / tilePx) + 1;
        long tileRawBits = (long) Float.floatToRawIntBits(tilePx);
        long tileSize = ComposeUnits.sizeRaw(tileRawBits << 32 | tileRawBits & 0xFFFFFFFFL);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                long cellColor = (row + col) % 2 == 0
                    ? ComposeGraphics.colorWhite()
                    : ComposeGraphicsReflectBridge.Color$Companion_getLightGray_0d7_KjU(Color.Companion);
                long xBits = (long) Float.floatToRawIntBits((float) col * tilePx);
                long yBits = (long) Float.floatToRawIntBits((float) row * tilePx);
                long cellOffset = ComposeUnits.offset(xBits << 32 | yBits & 0xFFFFFFFFL);
                ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                    drawScope, cellColor, cellOffset, tileSize, 0.0F, null, null, 0, 120, null
                );
            }
        }
    }

    public static Unit drawSaturationBrightnessBox(
        MutableFloatState hueState,
        MutableFloatState satState,
        MutableFloatState briState,
        DrawScope drawScope
    ) {
        Color[] satColors = new Color[] {
            ComposeGraphics.colorBox(ComposeGraphics.colorWhite()),
            ComposeGraphics.colorBox(ColorKt.Color(java.awt.Color.HSBtoRGB(hueState.getFloatValue(), 1.0F, 1.0F)))
        };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
            drawScope,
            ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(
                Brush.Companion, CollectionsKt.listOf(satColors), 0.0F, 0.0F, 0, 14, null
            ),
            0L, 0L, 0.0F, null, null, 0, 126, null
        );
        Color[] briColors = new Color[] {
            ComposeGraphics.colorBox(ComposeGraphics.colorTransparent()),
            ComposeGraphics.colorBox(ComposeGraphics.colorBlack())
        };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
            drawScope,
            ComposeGraphicsReflectBridge.Brush$Companion_verticalGradient_8A_3gB4$default(
                Brush.Companion, CollectionsKt.listOf(briColors), 0.0F, 0.0F, 0, 14, null
            ),
            0L, 0L, 0.0F, null, null, 0, 126, null
        );
        long size = ComposeGraphics.drawScopeSize(drawScope);
        float sat = satState.getFloatValue();
        float bri = briState.getFloatValue();
        float x = sat * Float.intBitsToFloat((int) (size >> 32));
        float y = (1.0F - bri) * Float.intBitsToFloat((int) (size & 0xFFFFFFFFL));
        long ringColor = bri > 0.5F && sat < 0.5F ? ComposeGraphics.colorBlack() : ComposeGraphics.colorWhite();
        drawIndicatorRing(drawScope, ringColor, 6.0F, x, y);
        return Unit.INSTANCE;
    }

    public static Unit drawHueBar(MutableFloatState hueState, DrawScope drawScope) {
        Color[] hueStops = new Color[] {
            ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getRed_0d7_KjU(Color.Companion)),
            ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getYellow_0d7_KjU(Color.Companion)),
            ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getGreen_0d7_KjU(Color.Companion)),
            ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getCyan_0d7_KjU(Color.Companion)),
            ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getBlue_0d7_KjU(Color.Companion)),
            ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getMagenta_0d7_KjU(Color.Companion)),
            ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getRed_0d7_KjU(Color.Companion))
        };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
            drawScope,
            ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(
                Brush.Companion, CollectionsKt.listOf(hueStops), 0.0F, 0.0F, 0, 14, null
            ),
            0L, 0L, 0.0F, null, null, 0, 126, null
        );
        long size = ComposeGraphics.drawScopeSize(drawScope);
        float x = hueState.getFloatValue() * Float.intBitsToFloat((int) (size >> 32));
        float y = Float.intBitsToFloat((int) (size & 0xFFFFFFFFL)) / 2.0F;
        drawIndicatorRing(drawScope, ComposeGraphics.colorWhite(), 8.0F, x, y);
        return Unit.INSTANCE;
    }

    public static Unit drawAlphaBar(
        MutableFloatState hueState,
        MutableFloatState satState,
        MutableFloatState briState,
        MutableFloatState alphaState,
        DrawScope drawScope
    ) {
        drawCheckerboard(drawScope);
        java.awt.Color base = new java.awt.Color(
            java.awt.Color.HSBtoRGB(hueState.getFloatValue(), satState.getFloatValue(), briState.getFloatValue())
        );
        Color[] alphaStops = new Color[] {
            ComposeGraphics.colorBox(ColorKt.Color(base.getRed(), base.getGreen(), base.getBlue(), 0)),
            ComposeGraphics.colorBox(ColorKt.Color(base.getRed(), base.getGreen(), base.getBlue(), 255))
        };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
            drawScope,
            ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(
                Brush.Companion, CollectionsKt.listOf(alphaStops), 0.0F, 0.0F, 0, 14, null
            ),
            0L, 0L, 0.0F, null, null, 0, 126, null
        );
        long size = ComposeGraphics.drawScopeSize(drawScope);
        float x = alphaState.getFloatValue() * Float.intBitsToFloat((int) (size >> 32));
        float y = Float.intBitsToFloat((int) (size & 0xFFFFFFFFL)) / 2.0F;
        drawIndicatorRing(drawScope, ComposeGraphics.colorWhite(), 8.0F, x, y);
        return Unit.INSTANCE;
    }

    private static void drawIndicatorRing(DrawScope drawScope, long color, float radiusDp, float x, float y) {
        float radiusPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(radiusDp));
        long xBits = (long) Float.floatToRawIntBits(x);
        long yBits = (long) Float.floatToRawIntBits(y);
        long center = ComposeUnits.offset(xBits << 32 | yBits & 0xFFFFFFFFL);
        Stroke stroke = KotlinReflectBridge.newSynthetic(
            Stroke.class,
            "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(2.0F)),
            0.0F, 0, 0, null, 30, null
        );
        ComposeGraphics.drawCircle(drawScope, color, radiusPx, center, 0.0F, stroke, null, 0, 104);
    }

    public static void notifyHsbAlphaChanged(
        State callbackState,
        float hue,
        float saturation,
        float brightness,
        float alpha
    ) {
        java.awt.Color rgb = new java.awt.Color(java.awt.Color.HSBtoRGB(hue, saturation, brightness));
        int clampedAlpha = RangesKt.coerceIn(MathKt.roundToInt(alpha * 255.0F), 0, 255);
        ((Function1) callbackState.getValue()).invoke(
            new java.awt.Color(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), clampedAlpha)
        );
    }

    private static void updateSatBriFromPoint(
        PointerInputScope scope,
        long rawPoint,
        MutableFloatState satState,
        MutableFloatState briState,
        MutableFloatState hueState,
        MutableFloatState alphaState,
        State callbackState
    ) {
        long scopeSize = ComposeInteraction.pointerScopeSize(scope);
        float pxX = Float.intBitsToFloat((int) (rawPoint >> 32));
        float pxY = Float.intBitsToFloat((int) (rawPoint & 0xFFFFFFFFL));
        satState.setFloatValue(RangesKt.coerceIn(pxX / (float) ((int) (scopeSize >> 32)), 0.0F, 1.0F));
        briState.setFloatValue(1.0F - RangesKt.coerceIn(pxY / (float) ((int) (scopeSize & 0xFFFFFFFFL)), 0.0F, 1.0F));
        notifyHsbAlphaChanged(
            callbackState,
            hueState.getFloatValue(),
            satState.getFloatValue(),
            briState.getFloatValue(),
            alphaState.getFloatValue()
        );
    }

    private static void updateHorizontalSlider(
        PointerInputScope scope,
        long rawPoint,
        MutableFloatState targetState,
        MutableFloatState hueState,
        MutableFloatState satState,
        MutableFloatState briState,
        MutableFloatState alphaState,
        State callbackState
    ) {
        long scopeSize = ComposeInteraction.pointerScopeSize(scope);
        float pxX = Float.intBitsToFloat((int) (rawPoint >> 32));
        targetState.setFloatValue(RangesKt.coerceIn(pxX / (float) ((int) (scopeSize >> 32)), 0.0F, 1.0F));
        notifyHsbAlphaChanged(
            callbackState,
            hueState.getFloatValue(),
            satState.getFloatValue(),
            briState.getFloatValue(),
            alphaState.getFloatValue()
        );
    }

    public static final class SatBriDragHandler implements PointerInputEventHandler {

        private final MutableFloatState satState;
        private final MutableFloatState briState;
        private final MutableFloatState hueState;
        private final MutableFloatState alphaState;
        private final State callbackState;

        public SatBriDragHandler(
            MutableFloatState satState,
            MutableFloatState briState,
            MutableFloatState hueState,
            MutableFloatState alphaState,
            State callbackState
        ) {
            this.satState = satState;
            this.briState = briState;
            this.hueState = hueState;
            this.alphaState = alphaState;
            this.callbackState = callbackState;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Function2 onDrag = (change, offset) -> {
                PointerInputChange inputChange = (PointerInputChange) change;
                inputChange.consume();
                updateSatBriFromPoint(
                    pointerInputScope,
                    ComposeInteraction.pointerPosition(inputChange),
                    this.satState, this.briState, this.hueState, this.alphaState, this.callbackState
                );
                return Unit.INSTANCE;
            };
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(
                pointerInputScope, null, null, null, onDrag, continuation, 7, null
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }

    public static final class SatBriTapHandler implements PointerInputEventHandler {

        private final MutableFloatState satState;
        private final MutableFloatState briState;
        private final MutableFloatState hueState;
        private final MutableFloatState alphaState;
        private final State callbackState;

        public SatBriTapHandler(
            MutableFloatState satState,
            MutableFloatState briState,
            MutableFloatState hueState,
            MutableFloatState alphaState,
            State callbackState
        ) {
            this.satState = satState;
            this.briState = briState;
            this.hueState = hueState;
            this.alphaState = alphaState;
            this.callbackState = callbackState;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Function1 onTap = offset -> {
                updateSatBriFromPoint(
                    pointerInputScope,
                    ComposeUnits.offsetUnbox((Offset) offset),
                    this.satState, this.briState, this.hueState, this.alphaState, this.callbackState
                );
                return Unit.INSTANCE;
            };
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, onTap, 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }

    public static final class HorizontalBarDragHandler implements PointerInputEventHandler {

        private final MutableFloatState targetState;
        private final MutableFloatState hueState;
        private final MutableFloatState satState;
        private final MutableFloatState briState;
        private final MutableFloatState alphaState;
        private final State callbackState;

        public HorizontalBarDragHandler(
            MutableFloatState targetState,
            MutableFloatState hueState,
            MutableFloatState satState,
            MutableFloatState briState,
            MutableFloatState alphaState,
            State callbackState
        ) {
            this.targetState = targetState;
            this.hueState = hueState;
            this.satState = satState;
            this.briState = briState;
            this.alphaState = alphaState;
            this.callbackState = callbackState;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Function2 onDrag = (change, offset) -> {
                PointerInputChange inputChange = (PointerInputChange) change;
                inputChange.consume();
                updateHorizontalSlider(
                    pointerInputScope,
                    ComposeInteraction.pointerPosition(inputChange),
                    this.targetState, this.hueState, this.satState, this.briState, this.alphaState, this.callbackState
                );
                return Unit.INSTANCE;
            };
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(
                pointerInputScope, null, null, null, onDrag, continuation, 7, null
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }

    public static final class HorizontalBarTapHandler implements PointerInputEventHandler {

        private final MutableFloatState targetState;
        private final MutableFloatState hueState;
        private final MutableFloatState satState;
        private final MutableFloatState briState;
        private final MutableFloatState alphaState;
        private final State callbackState;

        public HorizontalBarTapHandler(
            MutableFloatState targetState,
            MutableFloatState hueState,
            MutableFloatState satState,
            MutableFloatState briState,
            MutableFloatState alphaState,
            State callbackState
        ) {
            this.targetState = targetState;
            this.hueState = hueState;
            this.satState = satState;
            this.briState = briState;
            this.alphaState = alphaState;
            this.callbackState = callbackState;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Function1 onTap = offset -> {
                updateHorizontalSlider(
                    pointerInputScope,
                    ComposeUnits.offsetUnbox((Offset) offset),
                    this.targetState, this.hueState, this.satState, this.briState, this.alphaState, this.callbackState
                );
                return Unit.INSTANCE;
            };
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, onTap, 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }
}
