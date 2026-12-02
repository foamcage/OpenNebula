package zip.nebula.client.ui.widget.input.picker;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NumberSliderTrackUi {

    private NumberSliderTrackUi() {
    }

    public static void renderSliderTrack(
        float value,
        float minValue,
        float maxValue,
        Function1 onValueChange,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(148584438);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(value) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(minValue) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(maxValue) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onValueChange) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            float fraction = RangesKt.coerceIn((value - minValue) / (maxValue - minValue), 0.0F, 1.0F);
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            long trackColor = ThemeColors.INSTANCE.progressTrack(composer2, 6);
            long thumbColor = ThemeColors.INSTANCE.onPrimary(composer2, 6);

            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            State glowProgressState = AnimateAsStateKt.animateFloatAsState(
                (Boolean) hoveredState.getValue() ? 1.0F : 0.0F,
                ComposeInteraction.tween(180, 0, null, 6),
                0.0F, null, null, composer2, 48, 28
            );

            Modifier hitBoxMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.hoverable(
                    ComposeLayout.height(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(20.0F)
                    ),
                    interactionSource, false, 2
                ),
                PointerIcon.Companion.getHand(), false, 2
            );
            boolean rangeDepsChanged = (index & 112) == 32 | (index & 896) == 256 | (index & 7168) == 2048;
            Object cachedTap = composer2.rememberedValue();
            if (rangeDepsChanged || cachedTap == Composer.Companion.getEmpty()) {
                cachedTap = new SliderTapHandler(minValue, maxValue, onValueChange);
                composer2.updateRememberedValue(cachedTap);
            }
            hitBoxMod = SuspendingPointerInputFilterKt.pointerInput(
                hitBoxMod, Unit.INSTANCE, (PointerInputEventHandler) cachedTap
            );
            Object cachedDrag = composer2.rememberedValue();
            if (rangeDepsChanged || cachedDrag == Composer.Companion.getEmpty()) {
                cachedDrag = new SliderDragHandler(minValue, maxValue, onValueChange);
                composer2.updateRememberedValue(cachedDrag);
            }
            Modifier trackBoxMod = SuspendingPointerInputFilterKt.pointerInput(
                hitBoxMod, Unit.INSTANCE, (PointerInputEventHandler) cachedDrag
            );

            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, trackBoxMod);

            Modifier canvasMod = ComposeLayout.height(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(6.0F)
            );
            boolean drawDepsChanged = composer2.changed(trackColor)
                | composer2.changed(primaryColor)
                | composer2.changed(fraction)
                | composer2.changed(thumbColor)
                | composer2.changed(glowProgressState);
            Object cachedDraw = composer2.rememberedValue();
            if (drawDepsChanged || cachedDraw == Composer.Companion.getEmpty()) {
                Function1 drawFn = drawScope -> drawSliderTrack(
                    trackColor, primaryColor, fraction, thumbColor, glowProgressState, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(drawFn);
                cachedDraw = drawFn;
            }
            CanvasKt.Canvas(canvasMod, (Function1) cachedDraw, composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSliderTrack(
                    value, minValue, maxValue, onValueChange, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit drawSliderTrack(
        long trackColor,
        long fillColor,
        float fraction,
        long thumbColor,
        State glowProgressState,
        DrawScope drawScope
    ) {
        long rawSize = ComposeGraphics.drawScopeSize(drawScope);
        float width = Float.intBitsToFloat((int) (rawSize >> 32));
        float height = Float.intBitsToFloat((int) (rawSize & 0xFFFFFFFFL));
        float halfHeight = height / 2.0F;
        long halfHeightBits = (long) Float.floatToRawIntBits(halfHeight);
        long cornerRadius = ComposeUnits.cornerRadius(halfHeightBits << 32 | halfHeightBits & 0xFFFFFFFFL);
        long heightBits = (long) Float.floatToRawIntBits(height);

        long fullSize = ComposeUnits.sizeRaw(((long) Float.floatToRawIntBits(width)) << 32 | heightBits & 0xFFFFFFFFL);
        ComposeGraphics.drawRoundRect(drawScope, trackColor, 0L, fullSize, cornerRadius, null, 0.0F, null, 0, 242);

        float thumbX = NumberInputWidget.resolveFactor(
            fraction, width, ComposeGraphics.drawScopeToPx(drawScope, NumberInputWidget.FACTOR)
        );
        long fillSize = ComposeUnits.sizeRaw(((long) Float.floatToRawIntBits(thumbX)) << 32 | heightBits & 0xFFFFFFFFL);
        ComposeGraphics.drawRoundRect(drawScope, fillColor, 0L, fillSize, cornerRadius, null, 0.0F, null, 0, 242);

        long centerOffset = ComposeUnits.offset(
            ((long) Float.floatToRawIntBits(thumbX)) << 32 | halfHeightBits & 0xFFFFFFFFL
        );
        ComposeGraphics.drawCircle(drawScope, thumbColor, height, centerOffset, 0.0F, null, null, 0, 120);

        float glowProgress = KotlinReflectBridge.unboxFloat(glowProgressState.getValue());
        if (glowProgress > 0.0F) {
            long glowColor = ComposeGraphics.colorWithAlpha(fillColor, 0.4F * glowProgress);
            float glowRadius = height * (1.0F + 0.5F * glowProgress);
            ComposeGraphics.drawCircle(drawScope, glowColor, glowRadius, centerOffset, 0.0F, null, null, 0, 120);
        }
        return Unit.INSTANCE;
    }

    private static void dispatchPointerFraction(
        PointerInputScope scope,
        long rawPoint,
        float minValue,
        float maxValue,
        Function1 callback
    ) {
        float pxX = Float.intBitsToFloat((int) (rawPoint >> 32));
        long scopeSize = ComposeInteraction.pointerScopeSize(scope);
        float padPx = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(scope, NumberInputWidget.getFACTOR());
        float fraction = NumberInputWidget.resolveFactorPrimary(pxX, (float) ((int) (scopeSize >> 32)), padPx);
        callback.invoke(minValue + (maxValue - minValue) * fraction);
    }

    public static final class SliderDragHandler implements PointerInputEventHandler {

        private final float minValue;
        private final float maxValue;
        private final Function1 callback;

        public SliderDragHandler(float minValue, float maxValue, Function1 callback) {
            this.minValue = minValue;
            this.maxValue = maxValue;
            this.callback = callback;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Function2 onDrag = (change, offset) -> {
                dispatchPointerFraction(
                    pointerInputScope,
                    ComposeInteraction.pointerPosition((PointerInputChange) change),
                    this.minValue, this.maxValue, this.callback
                );
                return Unit.INSTANCE;
            };
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(
                pointerInputScope, null, null, null, onDrag, continuation, 7, null
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }

    public static final class SliderTapHandler implements PointerInputEventHandler {

        private final float minValue;
        private final float maxValue;
        private final Function1 callback;

        public SliderTapHandler(float minValue, float maxValue, Function1 callback) {
            this.minValue = minValue;
            this.maxValue = maxValue;
            this.callback = callback;
        }

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Function1 onTap = offset -> {
                dispatchPointerFraction(
                    pointerInputScope,
                    ComposeUnits.offsetUnbox((Offset) offset),
                    this.minValue, this.maxValue, this.callback
                );
                return Unit.INSTANCE;
            };
            Object obj = ComposeInteraction.detectTapGestures(
                pointerInputScope, null, null, null, onTap, 7, continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }
    }
}
