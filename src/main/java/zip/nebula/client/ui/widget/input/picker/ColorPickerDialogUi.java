package zip.nebula.client.ui.widget.input.picker;

import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.ColorPickerWidget;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ColorPickerDialogUi {

    private ColorPickerDialogUi() {
    }

    public static Unit formatChannelInput(MutableState textState, Function1 callback, String rawInput) {
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < rawInput.length(); i++) {
            char ch = rawInput.charAt(i);
            if (Character.isDigit(ch)) {
                digits.append(ch);
            }
        }
        String trimmed = StringsKt.take(digits.toString(), 3);
        Integer parsed = StringsKt.toIntOrNull(trimmed);
        textState.setValue(parsed != null && parsed > 255 ? "255" : trimmed);
        if (parsed != null) {
            callback.invoke(RangesKt.coerceIn(parsed.intValue(), 0, 255));
        }
        return Unit.INSTANCE;
    }

    public static void renderDialog(java.awt.Color color, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-394133078);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(color) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            State callbackState = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 3);
            Object cachedHsb = composer2.rememberedValue();
            if (cachedHsb == Composer.Companion.getEmpty()) {
                cachedHsb = java.awt.Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
                composer2.updateRememberedValue(cachedHsb);
            }
            float[] initialHsb = (float[]) cachedHsb;

            Object cachedHue = composer2.rememberedValue();
            if (cachedHue == Composer.Companion.getEmpty()) {
                cachedHue = PrimitiveSnapshotStateKt.mutableFloatStateOf(initialHsb[0]);
                composer2.updateRememberedValue(cachedHue);
            }
            MutableFloatState hueState = (MutableFloatState) cachedHue;

            Object cachedSat = composer2.rememberedValue();
            if (cachedSat == Composer.Companion.getEmpty()) {
                cachedSat = PrimitiveSnapshotStateKt.mutableFloatStateOf(initialHsb[1]);
                composer2.updateRememberedValue(cachedSat);
            }
            MutableFloatState satState = (MutableFloatState) cachedSat;

            MutableFloatState briState = (MutableFloatState) ComposeStateUtils.remember(
                composer2, () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(initialHsb[2])
            );

            Object cachedAlpha = composer2.rememberedValue();
            if (cachedAlpha == Composer.Companion.getEmpty()) {
                cachedAlpha = PrimitiveSnapshotStateKt.mutableFloatStateOf((float) color.getAlpha() / 255.0F);
                composer2.updateRememberedValue(cachedAlpha);
            }
            MutableFloatState alphaState = (MutableFloatState) cachedAlpha;

            boolean colorChanged = composer2.changedInstance(color);
            Object cachedSyncEffect = composer2.rememberedValue();
            if (colorChanged || cachedSyncEffect == Composer.Companion.getEmpty()) {
                cachedSyncEffect = new HsbSyncEffect(color, hueState, satState, briState, alphaState, null);
                composer2.updateRememberedValue(cachedSyncEffect);
            }
            EffectsKt.LaunchedEffect(color, (Function2) cachedSyncEffect, composer2, 14 & index);

            Modifier cardMod = buildDialogCardModifier(composer2);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getStart(),
                composer2,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardMod);

            // Saturation-Brightness box
            Modifier satBriBoxMod = ComposeGraphics.border(
                ClipKt.clip(
                    ComposeUiReflectBridge.AspectRatioKt_aspectRatio$default(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.5F, false, 2, null
                    ),
                    NebulaUiPrimitives.getCORNER_SHAPE()
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                NebulaUiPrimitives.getCORNER_SHAPE()
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, satBriBoxMod);
            Modifier satBriInputMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean cbChanged = composer2.changed(callbackState);
            Object cachedSatDrag = composer2.rememberedValue();
            if (cbChanged || cachedSatDrag == Composer.Companion.getEmpty()) {
                cachedSatDrag = new ColorPickerSlidersUi.SatBriDragHandler(
                    satState, briState, hueState, alphaState, callbackState
                );
                composer2.updateRememberedValue(cachedSatDrag);
            }
            satBriInputMod = SuspendingPointerInputFilterKt.pointerInput(
                satBriInputMod, Unit.INSTANCE, (PointerInputEventHandler) cachedSatDrag
            );
            Object cachedSatTap = composer2.rememberedValue();
            if (cbChanged || cachedSatTap == Composer.Companion.getEmpty()) {
                cachedSatTap = new ColorPickerSlidersUi.SatBriTapHandler(
                    satState, briState, hueState, alphaState, callbackState
                );
                composer2.updateRememberedValue(cachedSatTap);
            }
            satBriInputMod = SuspendingPointerInputFilterKt.pointerInput(
                satBriInputMod, Unit.INSTANCE, (PointerInputEventHandler) cachedSatTap
            );
            Object cachedSatDraw = composer2.rememberedValue();
            if (cachedSatDraw == Composer.Companion.getEmpty()) {
                Function1 drawFn = drawScope -> ColorPickerSlidersUi.drawSaturationBrightnessBox(
                    hueState, satState, briState, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(drawFn);
                cachedSatDraw = drawFn;
            }
            CanvasKt.Canvas(satBriInputMod, (Function1) cachedSatDraw, composer2, 48);
            composer2.endNode();

            // Hue slider bar
            Modifier hueBoxMod = ComposeGraphics.border(
                ClipKt.clip(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F)),
                    ColorPickerWidget.CORNER_SHAPE
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                ColorPickerWidget.CORNER_SHAPE
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false), hueBoxMod
            );
            Modifier hueInputMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Object cachedHueDrag = composer2.rememberedValue();
            if (cbChanged || cachedHueDrag == Composer.Companion.getEmpty()) {
                cachedHueDrag = new ColorPickerSlidersUi.HorizontalBarDragHandler(
                    hueState, hueState, satState, briState, alphaState, callbackState
                );
                composer2.updateRememberedValue(cachedHueDrag);
            }
            hueInputMod = SuspendingPointerInputFilterKt.pointerInput(
                hueInputMod, Unit.INSTANCE, (PointerInputEventHandler) cachedHueDrag
            );
            Object cachedHueTap = composer2.rememberedValue();
            if (cbChanged || cachedHueTap == Composer.Companion.getEmpty()) {
                cachedHueTap = new ColorPickerSlidersUi.HorizontalBarTapHandler(
                    hueState, hueState, satState, briState, alphaState, callbackState
                );
                composer2.updateRememberedValue(cachedHueTap);
            }
            hueInputMod = SuspendingPointerInputFilterKt.pointerInput(
                hueInputMod, Unit.INSTANCE, (PointerInputEventHandler) cachedHueTap
            );
            Object cachedHueDraw = composer2.rememberedValue();
            if (cachedHueDraw == Composer.Companion.getEmpty()) {
                Function1 drawFn = drawScope -> ColorPickerSlidersUi.drawHueBar(hueState, (DrawScope) drawScope);
                composer2.updateRememberedValue(drawFn);
                cachedHueDraw = drawFn;
            }
            CanvasKt.Canvas(hueInputMod, (Function1) cachedHueDraw, composer2, 48);
            composer2.endNode();

            // Alpha slider bar
            Modifier alphaBoxMod = ComposeGraphics.border(
                ClipKt.clip(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F)),
                    ColorPickerWidget.CORNER_SHAPE
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                ColorPickerWidget.CORNER_SHAPE
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false), alphaBoxMod
            );
            Modifier alphaInputMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Object cachedAlphaDrag = composer2.rememberedValue();
            if (cbChanged || cachedAlphaDrag == Composer.Companion.getEmpty()) {
                cachedAlphaDrag = new ColorPickerSlidersUi.HorizontalBarDragHandler(
                    alphaState, hueState, satState, briState, alphaState, callbackState
                );
                composer2.updateRememberedValue(cachedAlphaDrag);
            }
            alphaInputMod = SuspendingPointerInputFilterKt.pointerInput(
                alphaInputMod, Unit.INSTANCE, (PointerInputEventHandler) cachedAlphaDrag
            );
            Object cachedAlphaTap = composer2.rememberedValue();
            if (cbChanged || cachedAlphaTap == Composer.Companion.getEmpty()) {
                cachedAlphaTap = new ColorPickerSlidersUi.HorizontalBarTapHandler(
                    alphaState, hueState, satState, briState, alphaState, callbackState
                );
                composer2.updateRememberedValue(cachedAlphaTap);
            }
            alphaInputMod = SuspendingPointerInputFilterKt.pointerInput(
                alphaInputMod, Unit.INSTANCE, (PointerInputEventHandler) cachedAlphaTap
            );
            Object cachedAlphaDraw = composer2.rememberedValue();
            if (cachedAlphaDraw == Composer.Companion.getEmpty()) {
                Function1 drawFn = drawScope -> ColorPickerSlidersUi.drawAlphaBar(
                    hueState, satState, briState, alphaState, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(drawFn);
                cachedAlphaDraw = drawFn;
            }
            CanvasKt.Canvas(alphaInputMod, (Function1) cachedAlphaDraw, composer2, 48);
            composer2.endNode();

            // RGBA channel row
            Modifier rowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                Alignment.Companion.getTop(),
                composer2,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            boolean chanDepsChanged = ((index & 112) == 32) | composer2.changedInstance(color);

            Object cachedRedCb = composer2.rememberedValue();
            if (chanDepsChanged || cachedRedCb == Composer.Companion.getEmpty()) {
                Function1 cb = num -> {
                    int r = KotlinReflectBridge.unboxInt(num);
                    callback.invoke(new java.awt.Color(r, color.getGreen(), color.getBlue(), color.getAlpha()));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cb);
                cachedRedCb = cb;
            }
            renderChannelField(
                "R", color.getRed(), (Function1) cachedRedCb,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0
            );

            Object cachedGreenCb = composer2.rememberedValue();
            if (chanDepsChanged || cachedGreenCb == Composer.Companion.getEmpty()) {
                Function1 cb = num -> {
                    int g = KotlinReflectBridge.unboxInt(num);
                    callback.invoke(new java.awt.Color(color.getRed(), g, color.getBlue(), color.getAlpha()));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cb);
                cachedGreenCb = cb;
            }
            renderChannelField(
                "G", color.getGreen(), (Function1) cachedGreenCb,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0
            );

            Object cachedBlueCb = composer2.rememberedValue();
            if (chanDepsChanged || cachedBlueCb == Composer.Companion.getEmpty()) {
                Function1 cb = num -> {
                    int b = KotlinReflectBridge.unboxInt(num);
                    callback.invoke(new java.awt.Color(color.getRed(), color.getGreen(), b, color.getAlpha()));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cb);
                cachedBlueCb = cb;
            }
            renderChannelField(
                "B", color.getBlue(), (Function1) cachedBlueCb,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0
            );

            Object cachedAlphaCb = composer2.rememberedValue();
            if (chanDepsChanged || cachedAlphaCb == Composer.Companion.getEmpty()) {
                Function1 cb = num -> {
                    int a = KotlinReflectBridge.unboxInt(num);
                    callback.invoke(new java.awt.Color(color.getRed(), color.getGreen(), color.getBlue(), a));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cb);
                cachedAlphaCb = cb;
            }
            renderChannelField(
                "A", color.getAlpha(), (Function1) cachedAlphaCb,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0
            );

            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderDialog(color, callback, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                return Unit.INSTANCE;
            });
        }
    }

    private static Modifier buildDialogCardModifier(Composer composer) {
        Modifier widthMod = ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(240.0F));
        Shape cornerShape = NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE();
        long zeroDpBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
        long dpOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(zeroDpBits << 32 | zeroDpBits & 0xFFFFFFFFL);
        Shadow shadow = KotlinReflectBridge.newSynthetic(
            Shadow.class,
            "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            ComposeUnits.dp(23.0F),
            ThemeColors.INSTANCE.scrim(composer, 6),
            ComposeUnits.dp(6.0F),
            dpOffset,
            0.35F,
            0,
            32,
            null
        );
        Modifier cardBg = ComposeGraphics.backgroundDefault(
            ClipKt.clip(ShadowKt.dropShadow(widthMod, cornerShape, shadow), cornerShape),
            ThemeColors.INSTANCE.background(composer, 6),
            null,
            2
        );
        Modifier bordered = ComposeGraphics.border(
            cardBg, ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.divider(composer, 6), cornerShape
        );
        return ComposeLayout.paddingAll(bordered, ComposeUnits.dp(12.0F));
    }

    public static void renderChannelField(
        String label,
        int channelValue,
        Function1 callback,
        Modifier modifier,
        Composer composer2,
        int changed,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-542813369);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(channelValue) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((changed & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            MutableState focusedState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(false)
            );
            MutableState textState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(String.valueOf(channelValue))
            );
            boolean valChanged = (index & 112) == 32;
            Function2 valueSync = (Function2) ComposeStateUtils.remember(
                composer2, valChanged, () -> new ChannelValueSyncEffect(channelValue, textState, null)
            );
            EffectsKt.LaunchedEffect(channelValue, valueSync, composer2, 14 & index >> 3);

            Boolean isFocused = (Boolean) focusedState.getValue();
            Function2 focusSync = (Function2) ComposeStateUtils.remember(
                composer2, valChanged, () -> new ChannelFocusSyncEffect(channelValue, focusedState, textState, null)
            );
            EffectsKt.LaunchedEffect(isFocused, focusSync, composer2, 0);

            Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            int colFlags = 432 | 14 & index >> 9;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                vertical, Alignment.Companion.getCenterHorizontally(), composer2, 14 & colFlags >> 3 | 112 & colFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, modifier);

            String currentText = (String) textState.getValue();
            int centerAlign = ComposeGraphics.textAlignCenter();
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(
                KeyboardOptions.class,
                "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                0, null,
                ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion),
                0, null, null, null, 123, null
            );
            Modifier widthMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Object cachedFocusCb = composer2.rememberedValue();
            if (cachedFocusCb == Composer.Companion.getEmpty()) {
                Function1 focusCb = focusState -> {
                    focusedState.setValue(((FocusState) focusState).getHasFocus());
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(focusCb);
                cachedFocusCb = focusCb;
            }
            Modifier inputMod = FocusChangedModifierKt.onFocusChanged(widthMod, (Function1) cachedFocusCb);
            boolean cbChanged = (index & 896) == 256;
            Object cachedInputCb = composer2.rememberedValue();
            if (cbChanged || cachedInputCb == Composer.Companion.getEmpty()) {
                Function1 inputCb = str -> formatChannelInput(textState, callback, (String) str);
                composer2.updateRememberedValue(inputCb);
                cachedInputCb = inputCb;
            }
            NebulaUiPrimitives.renderSection(
                currentText, (Function1) cachedInputCb, inputMod,
                null, null, false, false, null, centerAlign, keyboardOptions,
                null, null, null, null, composer2, 805306368, 0, 15608
            );
            TextStyle bodyMedium = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long labelColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label, null, labelColor, null, TextUnitKt.getSp(11), null, null, null, 0L, null, null,
                TextUnitKt.getSp(14), 0, false, 0, 0, null, bodyMedium, composer2, 24576 | 14 & index, 48, 129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderChannelField(
                    label, channelValue, callback, capturedMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(changed | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class HsbSyncEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final java.awt.Color accentColor;
        public final MutableFloatState hueState;
        public final MutableFloatState satState;
        public final MutableFloatState briState;
        public final MutableFloatState alphaState;

        public HsbSyncEffect(
            java.awt.Color accentColor,
            MutableFloatState hueState,
            MutableFloatState satState,
            MutableFloatState briState,
            MutableFloatState alphaState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.accentColor = accentColor;
            this.hueState = hueState;
            this.satState = satState;
            this.briState = briState;
            this.alphaState = alphaState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            int currentRgb = java.awt.Color.HSBtoRGB(
                this.hueState.getFloatValue(), this.satState.getFloatValue(), this.briState.getFloatValue()
            );
            if ((currentRgb & 0xFFFFFF) != (this.accentColor.getRGB() & 0xFFFFFF)) {
                float[] hsb = java.awt.Color.RGBtoHSB(
                    this.accentColor.getRed(), this.accentColor.getGreen(), this.accentColor.getBlue(), null
                );
                this.hueState.setFloatValue(hsb[0]);
                this.satState.setFloatValue(hsb[1]);
                this.briState.setFloatValue(hsb[2]);
            }
            float targetAlpha = (float) this.accentColor.getAlpha() / 255.0F;
            if (Math.abs(this.alphaState.getFloatValue() - targetAlpha) > 0.01F) {
                this.alphaState.setFloatValue(targetAlpha);
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new HsbSyncEffect(
                this.accentColor, this.hueState, this.satState, this.briState, this.alphaState, continuation
            );
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((HsbSyncEffect) this.create((CoroutineScope) obj, (Continuation) obj2)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class ChannelValueSyncEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final int count;
        public final MutableState textState;

        public ChannelValueSyncEffect(int count, MutableState textState, Continuation continuation) {
            super(2, continuation);
            this.count = count;
            this.textState = textState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            Integer parsed = StringsKt.toIntOrNull((String) this.textState.getValue());
            if (parsed == null || parsed != this.count) {
                this.textState.setValue(String.valueOf(this.count));
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ChannelValueSyncEffect(this.count, this.textState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ChannelValueSyncEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class ChannelFocusSyncEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final int count;
        public final MutableState focusedState;
        public final MutableState textState;

        public ChannelFocusSyncEffect(
            int count,
            MutableState focusedState,
            MutableState textState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.count = count;
            this.focusedState = focusedState;
            this.textState = textState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (!(Boolean) this.focusedState.getValue()) {
                Integer parsed = StringsKt.toIntOrNull((String) this.textState.getValue());
                if (parsed == null || parsed != this.count) {
                    this.textState.setValue(String.valueOf(this.count));
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ChannelFocusSyncEffect(this.count, this.focusedState, this.textState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ChannelFocusSyncEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
