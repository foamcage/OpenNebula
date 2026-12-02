package zip.nebula.client.ui.widget.input;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.window.PopupProperties;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.CharsKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.picker.ColorPickerDialogUi;
import zip.nebula.client.ui.widget.input.picker.ColorPickerSlidersUi;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ColorPickerWidget {

    public static final RoundedCornerShape CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F));

    private static final Regex HEX_RGB_REGEX = new Regex("#[0-9A-Fa-f]{6}");
    private static final Regex HEX_ARGB_REGEX = new Regex("#[0-9A-Fa-f]{8}");

    private ColorPickerWidget() {
    }

    public static void renderSection(
        ColorSettingDescriptor colorSettingDescriptor,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1621247758);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean descChanged = (idx & 8) == 0
                ? composer2.changed(colorSettingDescriptor)
                : composer2.changedInstance(colorSettingDescriptor);
            index = idx | (descChanged ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            State colorState = colorSettingDescriptor.observeAsState(
                composer2, ColorSettingDescriptor.STABILITY_FLAGS | 14 & index
            );
            Object cachedOpen = composer2.rememberedValue();
            if (cachedOpen == Composer.Companion.getEmpty()) {
                cachedOpen = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(cachedOpen);
            }
            MutableState popupOpenState = (MutableState) cachedOpen;

            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, () -> InteractionSourceKt.MutableInteractionSource()
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long borderTargetColor;
            if ((Boolean) popupOpenState.getValue()) {
                composer2.startReplaceGroup(-1054018341);
                borderTargetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if ((Boolean) hoveredState.getValue()) {
                composer2.startReplaceGroup(-1054016064);
                borderTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1054014443);
                borderTargetColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTargetColor, null, "ColorBorder", null, composer2, 384, 10
            );

            Modifier rowMod = ComposeLayout.width(modifier, ComposeUnits.dp(180.0F));
            Arrangement.Horizontal spaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                spaced, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier swatchBase = ClipKt.clip(
                ComposeLayout.size(Modifier.Companion, NebulaUiPrimitives.getFACTOR()),
                NebulaUiPrimitives.getCORNER_SHAPE()
            );
            boolean stateChanged = composer2.changed(colorState);
            Object cachedDrawSwatch = composer2.rememberedValue();
            if (stateChanged || cachedDrawSwatch == Composer.Companion.getEmpty()) {
                Function1 drawCb = drawScope -> drawSwatchPreview(colorState, (DrawScope) drawScope);
                composer2.updateRememberedValue(drawCb);
                cachedDrawSwatch = drawCb;
            }
            Modifier swatchDrawn = DrawModifierKt.drawBehind(swatchBase, (Function1) cachedDrawSwatch);
            Modifier swatchBordered = ComposeInteraction.pointerHoverIcon(
                ComposeGraphics.border(
                    swatchDrawn,
                    ComposeUnits.dp(1.0F),
                    ComposeGraphics.colorUnbox((Color) borderColorState.getValue()),
                    NebulaUiPrimitives.getCORNER_SHAPE()
                ),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            Object cachedToggleOpen = composer2.rememberedValue();
            if (cachedToggleOpen == Composer.Companion.getEmpty()) {
                Function0 toggleFn = () -> {
                    popupOpenState.setValue(!(Boolean) popupOpenState.getValue());
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(toggleFn);
                cachedToggleOpen = toggleFn;
            }
            Modifier swatchClickable = ComposeInteraction.clickable(
                swatchBordered, interactionSource, null, false, null, null, (Function0) cachedToggleOpen, 28
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, swatchClickable);

            if ((Boolean) popupOpenState.getValue()) {
                composer2.startReplaceGroup(-266659480);
                CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
                Density density = (Density) composer2.consume(localDensity);
                int popupOffsetY = ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(
                    density, ComposeUnits.dp(NebulaUiPrimitives.getFACTOR() + ComposeUnits.dp(6.0F))
                );
                long popupOffset = ComposeUnits.intOffset((long) popupOffsetY & 0xFFFFFFFFL);
                Function0 onDismiss = (Function0) ComposeStateUtils.remember(
                    composer2,
                    () -> (Function0) (() -> {
                        popupOpenState.setValue(false);
                        return Unit.INSTANCE;
                    })
                );
                ComposeUiReflectBridge.Popup_skikoKt_Popup_K5zGePQ(
                    Alignment.Companion.getTopStart(),
                    popupOffset,
                    onDismiss,
                    new PopupProperties(true, true, true, true, false),
                    ComposableLambdaKt.rememberComposableLambda(
                        -652814384,
                        true,
                        (Function2) (composer, number) -> renderPopupDialogContent(
                            colorSettingDescriptor, colorState, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    28038,
                    0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-266011766);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            MutableState hexTextState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(formatHexColor((java.awt.Color) colorState.getValue()))
            );
            MutableState hexFocusedState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(false)
            );
            java.awt.Color currentColor = (java.awt.Color) colorState.getValue();
            boolean colorStateChanged = composer2.changed(colorState);
            Function2 hexColorSync = (Function2) ComposeStateUtils.remember(
                composer2, colorStateChanged, () -> new HexColorSyncEffect(hexTextState, colorState, null)
            );
            EffectsKt.LaunchedEffect(currentColor, hexColorSync, composer2, 0);

            Boolean isHexFocused = (Boolean) hexFocusedState.getValue();
            boolean colorStateChangedFocus = composer2.changed(colorState);
            Function2 hexFocusSync = (Function2) ComposeStateUtils.remember(
                composer2, colorStateChangedFocus, () -> new HexFocusSyncEffect(hexFocusedState, hexTextState, colorState, null)
            );
            EffectsKt.LaunchedEffect(isHexFocused, hexFocusSync, composer2, 0);

            String hexText = (String) hexTextState.getValue();
            boolean descInstanceChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changedInstance(colorSettingDescriptor));
            Function1 onHexChanged = (Function1) ComposeStateUtils.remember(
                composer2, descInstanceChanged, () -> (Function1) (str -> onHexInputChanged(hexTextState, colorSettingDescriptor, (String) str))
            );
            Modifier fieldWeightMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Function1 onFocusChanged = (Function1) ComposeStateUtils.remember(
                composer2,
                () -> (Function1) (focusState -> {
                    hexFocusedState.setValue(((FocusState) focusState).getHasFocus());
                    return Unit.INSTANCE;
                })
            );
            NebulaUiPrimitives.renderSection(
                hexText, onHexChanged, FocusChangedModifierKt.onFocusChanged(fieldWeightMod, onFocusChanged),
                null, null, false, false, null, 0, null, null, null, null, null, composer2, 0, 0, 16376
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    colorSettingDescriptor, capturedMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static void renderSection(java.awt.Color color, Function1 callback, Composer composer, int idx) {
        ColorPickerDialogUi.renderDialog(color, callback, composer, idx);
    }

    public static Unit renderPopupDialogContent(
        ColorSettingDescriptor colorSettingDescriptor,
        State colorState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            java.awt.Color accentColor = (java.awt.Color) colorState.getValue();
            boolean descChanged = composer.changedInstance(colorSettingDescriptor);
            Function1 onColorSelected = (Function1) ComposeStateUtils.remember(
                composer,
                descChanged,
                () -> (Function1) (selected -> {
                    colorSettingDescriptor.updateValue((java.awt.Color) selected);
                    return Unit.INSTANCE;
                })
            );
            renderSection(accentColor, onColorSelected, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit drawSwatchPreview(State colorState, DrawScope drawScope) {
        ColorPickerSlidersUi.drawCheckerboard(drawScope);
        java.awt.Color awtColor = (java.awt.Color) colorState.getValue();
        int argb = awtColor.getAlpha() << 24 | awtColor.getRed() << 16 | awtColor.getGreen() << 8 | awtColor.getBlue();
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
            drawScope, ColorKt.Color(argb), 0L, 0L, 0.0F, null, null, 0, 126, null
        );
        return Unit.INSTANCE;
    }

    private static Unit onHexInputChanged(
        MutableState hexTextState,
        ColorSettingDescriptor colorSettingDescriptor,
        String rawText
    ) {
        hexTextState.setValue(StringsKt.take(rawText, 9));
        java.awt.Color parsed = parseHexColor(rawText);
        if (parsed != null) {
            colorSettingDescriptor.updateValue(parsed);
        }
        return Unit.INSTANCE;
    }

    public static java.awt.Color parseHexColor(String str) {
        if (!HEX_RGB_REGEX.matches(str) && !HEX_ARGB_REGEX.matches(str)) {
            return null;
        }
        String trimmed = StringsKt.removePrefix(str, "#");
        long val = Long.parseLong(trimmed, CharsKt.checkRadix(16));
        if (trimmed.length() == 8) {
            return new java.awt.Color(
                (int) (val >> 16 & 255L),
                (int) (val >> 8 & 255L),
                (int) (val & 255L),
                (int) (val >> 24 & 255L)
            );
        }
        return new java.awt.Color((int) val);
    }

    public static String formatHexColor(java.awt.Color color) {
        if (color.getAlpha() == 255) {
            return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
        }
        return String.format("#%02X%02X%02X%02X", color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue());
    }

    public static final class HexFocusSyncEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final MutableState focusedState;
        public final MutableState hexTextState;
        public final State colorState;

        public HexFocusSyncEffect(
            MutableState focusedState,
            MutableState hexTextState,
            State colorState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.focusedState = focusedState;
            this.hexTextState = hexTextState;
            this.colorState = colorState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            java.awt.Color current = (java.awt.Color) this.colorState.getValue();
            if (!(Boolean) this.focusedState.getValue()
                && !Objects.equals(parseHexColor((String) this.hexTextState.getValue()), current)) {
                this.hexTextState.setValue(formatHexColor(current));
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new HexFocusSyncEffect(this.focusedState, this.hexTextState, this.colorState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((HexFocusSyncEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class HexColorSyncEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final MutableState hexTextState;
        public final State colorState;

        public HexColorSyncEffect(MutableState hexTextState, State colorState, Continuation continuation) {
            super(2, continuation);
            this.hexTextState = hexTextState;
            this.colorState = colorState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            java.awt.Color current = (java.awt.Color) this.colorState.getValue();
            if (!Objects.equals(parseHexColor((String) this.hexTextState.getValue()), current)) {
                this.hexTextState.setValue(formatHexColor(current));
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new HexColorSyncEffect(this.hexTextState, this.colorState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((HexColorSyncEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
