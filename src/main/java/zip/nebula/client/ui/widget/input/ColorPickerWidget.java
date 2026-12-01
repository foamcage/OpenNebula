package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.window.PopupProperties;
import java.util.Arrays;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
public final class ColorPickerWidget {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final float resolveFactor(MutableFloatState floatState) {
        return resolveFactorSecondary(floatState);
    }

    public static final Unit formatUiState(MutableState state, Function1 callback, String str) {
      try {
        CharSequence text = str;
        Appendable sb = new StringBuilder();
        int idx = 0;
        for (int i = text.length(); idx < i; idx++) {
            char ch = text.charAt(idx);
            if (Character.isDigit(ch)) {
                sb.append(ch);
            }
        }
        String text2 = StringsKt.take(((StringBuilder) sb).toString(), 3);
        Integer parsedInt = StringsKt.toIntOrNull(text2);
        resetUiState(state, parsedInt != null && parsedInt > 255 ? "255" : text2);
        if (parsedInt != null) {
            int index = parsedInt.intValue();
            callback.invoke(RangesKt.coerceIn(index, 0, 255));
        }
        return Unit.INSTANCE;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveProgressState(MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, MutableFloatState floatState4, DrawScope drawScope) {
        renderDrawScope(drawScope);
        java.awt.Color color = new java.awt.Color(java.awt.Color.HSBtoRGB(resolveFactorSecondary(floatState), resolveFactorAlternate(floatState2), resolveFactorInternal(floatState3)));
        Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
        Color[] colors = new Color[] { ComposeGraphics.colorBox(ColorKt.Color(color.getRed(), color.getGreen(), color.getBlue(), 0)), ComposeGraphics.colorBox(ColorKt.Color(color.getRed(), color.getGreen(), color.getBlue(), 255)) };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope, ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(Companion, CollectionsKt.listOf(colors), 0.0F, 0.0F, 0, 14, null), 0L, 0L, 0.0F, null, null, 0, 126, null);
        long val = ComposeGraphics.colorWhite();
        byte sizeDp = 8;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp));
        float amount = resolveFactorFallback(floatState4);
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val2 >> 32);
        int index = 0;
        float amount2 = amount * Float.intBitsToFloat(idx);
        long val3 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val3 & 4294967295L);
        float amount3 = Float.intBitsToFloat(index) / (float) 2;
        long val4 = (long) Float.floatToRawIntBits(amount2);
        long val5 = (long) Float.floatToRawIntBits(amount3);
        long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
        byte sizeDp2 = 2;
        ComposeGraphics.drawCircle(drawScope, val, pxValue, val6, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2)), 0.0F, 0, 0, null, 30, null), null, 0, 104);
        return Unit.INSTANCE;
    }

    public static final void processProgressState(MutableFloatState floatState, float floatVal) {
        resetProgressStateSecondary(floatState, floatVal);
    }

    private static final void resetProgressState(MutableFloatState floatState, float floatVal) {
        floatState.setFloatValue(floatVal);
    }

    private static final int resolveCount(java.awt.Color color) {
        return color.getAlpha() << 24 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
    }

    private static final void resetProgressStatePrimary(MutableFloatState floatState, float floatVal) {
        floatState.setFloatValue(floatVal);
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final String resolveTextPrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final float resolveFactorPrimary(MutableFloatState floatState) {
        return resolveFactorInternal(floatState);
    }

    public static final Unit resolveTransformCallback(Function1 callback, java.awt.Color color, int idx) {
        callback.invoke(new java.awt.Color(color.getRed(), color.getGreen(), idx, color.getAlpha()));
        return Unit.INSTANCE;
    }

    private static final java.awt.Color getAccentColor(androidx.compose.runtime.State state) {
        return (java.awt.Color) state.getValue();
    }

    public static final void processProgressStatePrimary(MutableFloatState floatState, float floatVal) {
        resetProgressStateAlternate(floatState, floatVal);
    }

    public static final String resolveTextSecondary(MutableState state) {
        return resolveTextPrimary(state);
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    public static final void renderSection(ColorSettingDescriptor colorSettingDescriptor, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1621247758);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(colorSettingDescriptor) : composer2.changedInstance(colorSettingDescriptor)) ? 4 : 2);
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
            androidx.compose.runtime.State state = colorSettingDescriptor.observeAsState(composer2, ColorSettingDescriptor.STABILITY_FLAGS | 14 & index);
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = obj;
            }
            MutableState state3 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state4 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (isUiStateSecondary(state3)) {
                composer2.startReplaceGroup(-1054018341);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state4)) {
                composer2.startReplaceGroup(-1054016064);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-1054014443);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state5 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, "ColorBorder", null, composer2, 384, 10);
            short mask = 180;
            sizeDp = 0;
            obj = ComposeLayout.width(modifier, ComposeUnits.dp((float) mask));
            sizeDp = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask2 = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = ClipKt.clip(ComposeLayout.size(Modifier.Companion, NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE());
            boolean changed = composer2.changed(state);
            boolean matched = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item2;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier3 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) drawScope -> ColorPickerWidget.resolveStateHolder(state, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item = modifier3;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            item = DrawModifierKt.drawBehind((Modifier) item, (Function1) item2);
            byte sizeDp3 = 1;
            changed = false;
            item = ComposeInteraction.pointerHoverIcon(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp3), resolveTimestamp(state5), NebulaUiPrimitives.getCORNER_SHAPE()), PointerIcon.Companion.getHand(), false, 2);
            item2 = mutableInteractionSource2;
            Object item3 = null;
            boolean matched2 = false;
            Object item4 = null;
            Object item5 = null;
            changed = false;
            matched = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            Object item6;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item7 = null;
                Object item8 = null;
                boolean matched3 = false;
                Object item9 = null;
                Modifier modifier4 = (Modifier) item;
                Function0 action = () -> ColorPickerWidget.resolveUiState(state3);
                item = modifier4;
                item2 = mutableInteractionSource2;
                item3 = item9;
                matched2 = matched3;
                item4 = item8;
                item5 = item7;
                composer2.updateRememberedValue(action);
                item6 = action;
            } else {
                item6 = cachedValue;
            }
            Modifier modifier5 = ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item2, (Indication) item3, matched2, (String) item4, (Role) item5, (Function0) item6, 28);
            sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            if (isUiStateSecondary(state3)) {
                composer2.startReplaceGroup(-266659480);
                CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
                Object item10 = composer2.consume(localDensity);
                Density density = (Density) item10;
                float factor = NebulaUiPrimitives.getFACTOR();
                byte sizeDp4 = 6;
                float dpSize = ComposeUnits.dp((float) sizeDp4);
                int index2 = ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(density, ComposeUnits.dp(factor + dpSize + 0.0F));
                item = Alignment.Companion.getTopStart();
                byte sizeDp5 = 0;
                long val2 = ComposeUnits.intOffset((long) sizeDp5 << 32 | (long) index2 & 4294967295L);
                item3 = ComposeStateUtils.remember(composer2, () -> (Function0) (() -> ColorPickerWidget.resolveUiStatePrimary(state3)));
                ComposeUiReflectBridge.Popup_skikoKt_Popup_K5zGePQ((Alignment) item, val2, (Function0) item3, new PopupProperties(true, false, false, false, false, ((30) != 0), ((Boolean)(null)).booleanValue()), ComposableLambdaKt.rememberComposableLambda(-652814384, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ColorPickerWidget.renderContent(colorSettingDescriptor, state, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 28038, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-266011766);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            matched = false;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(resolveTextAlt(getAccentColor(state))));
            MutableState state7 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state9 = (MutableState) item;
            item = getAccentColor(state);
            boolean changed2 = composer2.changed(state);
            item2 = ComposeStateUtils.remember(composer2, changed2, () -> new ColorPickerWidget.FallbackAsyncTask(state7, state, null));
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 0);
            item = isUiStateFallback(state9);
            boolean changed3 = composer2.changed(state);
            item2 = ComposeStateUtils.remember(composer2, changed3, () -> new ColorPickerWidget.AsyncTask(state9, state7, state, null));
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 0);
            item = resolveText(state7);
            boolean matched4 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(colorSettingDescriptor);
            item2 = ComposeStateUtils.remember(composer2, matched4, () -> ((kotlin.jvm.functions.Function1) str -> ColorPickerWidget.resolveUiState(state7, colorSettingDescriptor, (java.lang.String) str)));
            item2 = (Function1) item2;
            item3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (focusState -> ColorPickerWidget.resolveUiState(state9, (androidx.compose.ui.focus.FocusState) focusState)));
            NebulaUiPrimitives.renderSection((String) item, (Function1) item2, FocusChangedModifierKt.onFocusChanged((Modifier) item3, (Function1) remembered), null, null, false, false, null, 0, null, null, null, null, null, composer2, 0, 0, 16376);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ColorPickerWidget.renderContent(colorSettingDescriptor, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final float resolveFactorSecondary(MutableFloatState floatState) {
        FloatState floatState2 = floatState;
        return floatState2.getFloatValue();
    }

    private static final Function1 getTransformCallback(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    private static final java.awt.Color parseFa(String str) {
        CharSequence text = str;
        if (!new Regex("#[0-9A-Fa-f]{6}").matches(text)) {
            text = str;
            if (!new Regex("#[0-9A-Fa-f]{8}").matches(text)) {
                return null;
            }
        }
        String trimmed = StringsKt.removePrefix(str, "#");
        long val = Long.parseLong(trimmed, CharsKt.checkRadix(16));
        return trimmed.length() == 8 ? new java.awt.Color((int) (val >> 16 & 255L), (int) (val >> 8 & 255L), (int) (val & 255L), (int) (val >> 24 & 255L)) : new java.awt.Color((int) val);
    }

    public static final Unit resolveTransformCallbackPrimary(Function1 callback, java.awt.Color color, int idx) {
        callback.invoke(new java.awt.Color(color.getRed(), color.getGreen(), color.getBlue(), idx));
        return Unit.INSTANCE;
    }

    private static final float resolveFactorAlternate(MutableFloatState floatState) {
        FloatState floatState2 = floatState;
        return floatState2.getFloatValue();
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    public static final Unit resolveProgressState(MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, DrawScope drawScope) {
        Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
        Color[] colors = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorWhite()), ComposeGraphics.colorBox(ColorKt.Color(java.awt.Color.HSBtoRGB(resolveFactorSecondary(floatState), 1.0F, 1.0F))) };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope, ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(Companion, CollectionsKt.listOf(colors), 0.0F, 0.0F, 0, 14, null), 0L, 0L, 0.0F, null, null, 0, 126, null);
        Companion = androidx.compose.ui.graphics.Brush.Companion;
        colors = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorTransparent()), ComposeGraphics.colorBox(ComposeGraphics.colorBlack()) };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope, ComposeGraphicsReflectBridge.Brush$Companion_verticalGradient_8A_3gB4$default(Companion, CollectionsKt.listOf(colors), 0.0F, 0.0F, 0, 14, null), 0L, 0L, 0.0F, null, null, 0, 126, null);
        float amount = resolveFactorAlternate(floatState2);
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val >> 32);
        int index = 0;
        float amount2 = amount * Float.intBitsToFloat(idx);
        amount = 1.0F - resolveFactorInternal(floatState3);
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val2 & 4294967295L);
        float amount3 = amount * Float.intBitsToFloat(index);
        long val3 = resolveFactorInternal(floatState3) > 0.5F && resolveFactorAlternate(floatState2) < 0.5F ? ComposeGraphics.colorBlack() : ComposeGraphics.colorWhite();
        byte sizeDp = 6;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp));
        long val4 = (long) Float.floatToRawIntBits(amount2);
        long val5 = (long) Float.floatToRawIntBits(amount3);
        long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
        byte sizeDp2 = 2;
        ComposeGraphics.drawCircle(drawScope, val3, pxValue, val6, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2)), 0.0F, 0, 0, null, 30, null), null, 0, 104);
        return Unit.INSTANCE;
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiStatePrimary(state, str);
    }

    public static final void processProgressStateSecondary(MutableFloatState floatState, float floatVal) {
        resetProgressStatePrimary(floatState, floatVal);
    }

    public static final Unit renderContent(ColorSettingDescriptor colorSettingDescriptor, androidx.compose.runtime.State state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            java.awt.Color accentColor = getAccentColor(state);
            boolean flag = composer.changedInstance(colorSettingDescriptor);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) color -> ColorPickerWidget.resolveColorSettingDescriptor(colorSettingDescriptor, (java.awt.Color) color)));
            renderSection(accentColor, (Function1) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(java.awt.Color color, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(color, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final java.awt.Color resolveAccentColor(String str) {
        return parseFa(str);
    }

    public static final Unit resolveUiState(MutableState state, ColorSettingDescriptor colorSettingDescriptor, String str) {
        resetUiStatePrimary(state, StringsKt.take(str, 9));
        java.awt.Color color = parseFa(str);
        if (color != null) {
            java.awt.Color color2 = color;
            colorSettingDescriptor.updateValue(color2);
        }
        return Unit.INSTANCE;
    }

    public static final java.awt.Color resolveAccentColorAlt(androidx.compose.runtime.State state) {
        return getAccentColor(state);
    }

    private static final void resetUiStatePrimary(MutableState state, String str) {
        state.setValue(str);
    }

    private static final void renderDrawScope(DrawScope drawScope) {
        int idx = 4;
        int index = 0;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) idx));
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int index2 = (int) (val & 4294967295L);
        int index3 = 0;
        idx = (int) (Float.intBitsToFloat(index2) / pxValue) + 1;
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        index3 = (int) (val2 >> 32);
        index = (int) (Float.intBitsToFloat(index3) / pxValue) + 1;
        for (int i = 0; i < idx; i++) {
            for (int j = 0; j < index; j++) {
                long val3 = (i + j) % 2 == 0 ? ComposeGraphics.colorWhite() : ComposeGraphicsReflectBridge.Color$Companion_getLightGray_0d7_KjU(Color.Companion);
                float amount = (float) j * pxValue;
                float amount2 = (float) i * pxValue;
                long val4 = (long) Float.floatToRawIntBits(amount);
                long val5 = (long) Float.floatToRawIntBits(amount2);
                long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
                val4 = (long) Float.floatToRawIntBits(pxValue);
                val5 = (long) Float.floatToRawIntBits(pxValue);
                ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, val3, val6, ComposeUnits.sizeRaw(val4 << 32 | val5 & 4294967295L), 0.0F, null, null, 0, 120, null);
            }
        }
    }

    private static final float resolveFactorFallback(MutableFloatState floatState) {
        FloatState floatState2 = floatState;
        return floatState2.getFloatValue();
    }

    public static final float resolveFactorExtended(MutableFloatState floatState) {
        return resolveFactorFallback(floatState);
    }

    private static final boolean isUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final void processStateHolder(androidx.compose.runtime.State state, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
        processStateHolderPrimary(state, floatVal, floatVal2, floatVal3, floatVal4);
    }

    private static final String resolveTextAlt(java.awt.Color color) {
        String str;
        if (color.getAlpha() == 255) {
            String text = "#%02X%02X%02X";
            Object[] objs = new Object[] { color.getRed(), color.getGreen(), color.getBlue() };
            str = String.format(text, objs);
        } else {
            String text2 = "#%02X%02X%02X%02X";
            Object[] objs2 = new Object[] { color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue() };
            str = String.format(text2, objs2);
        }
        return str;
    }

    public static final boolean isUiStateAlternate(MutableState state) {
        return isUiStateFallback(state);
    }

    private static final void resetProgressStateSecondary(MutableFloatState floatState, float floatVal) {
        floatState.setFloatValue(floatVal);
    }

    private static final void resetUiStateAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static {
        byte byteVal = 4;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final String resolveTextAlternate(MutableState state) {
        return resolveText(state);
    }

    private static final void resetUiStatePrimaryAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiStateSecondary(state, !isUiStateSecondary(state));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, int idx, Function1 callback, Modifier modifier, int index, int offset, Composer composer, int changed) {
        renderSection(str, idx, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        resetUiStateSecondary(state, false);
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final void resetProgressStateAlternate(MutableFloatState floatState, float floatVal) {
        floatState.setFloatValue(floatVal);
    }

    public static final Unit resolveTransformCallbackSecondary(Function1 callback, java.awt.Color color, int idx) {
        callback.invoke(new java.awt.Color(idx, color.getGreen(), color.getBlue(), color.getAlpha()));
        return Unit.INSTANCE;
    }

    private static final float resolveFactorInternal(MutableFloatState floatState) {
        FloatState floatState2 = floatState;
        return floatState2.getFloatValue();
    }

    public static final void processProgressStateAlternate(MutableFloatState floatState, float floatVal) {
        resetProgressState(floatState, floatVal);
    }

    public static final void processUiStatePrimary(MutableState state, String str) {
        resetUiState(state, str);
    }

    private static final void processStateHolderPrimary(androidx.compose.runtime.State state, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
        int idx = java.awt.Color.HSBtoRGB(floatVal, floatVal2, floatVal3);
        java.awt.Color color = new java.awt.Color(idx);
        getTransformCallback(state).invoke(new java.awt.Color(color.getRed(), color.getGreen(), color.getBlue(), RangesKt.coerceIn(MathKt.roundToInt(floatVal4 * (float) 255), 0, 255)));
    }

    private static final void renderSection(String str2, int idx, Function1 callback, Modifier modifier, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-542813369);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(str2) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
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
            boolean flag = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state2 = (MutableState) remembered;
            flag = false;
            remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(String.valueOf(idx)));
            MutableState state4 = (MutableState) remembered;
            remembered = idx;
            flag = (index & 112) == 32;
            Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> new ColorPickerWidget.PrimaryAsyncTask(idx, state4, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 14 & index >> 3);
            remembered = isUiState(state2);
            flag = (index & 112) == 32;
            remembered2 = ComposeStateUtils.remember(composer2, flag, () -> new ColorPickerWidget.AlternateAsyncTask(idx, state2, state4, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 0);
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            byte sizeDp = 4;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = horizontalOrVertical;
            int index2 = 432 | 14 & index >> 9;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            String text = resolveTextPrimary(state4);
            int index3 = ComposeGraphics.textAlignCenter();
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(KeyboardOptions.class, "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, null, ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion), 0, null, null, null, 123, null);
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean matched = false;
            Object cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                Modifier modifier3 = (Modifier) remembered;
                remembered2 = ((kotlin.jvm.functions.Function1) focusState -> ColorPickerWidget.resolveUiStatePrimary(state2, (androidx.compose.ui.focus.FocusState) focusState));
                remembered = modifier3;
                Function1 callback2 = (Function1) remembered2;
                composer2.updateRememberedValue(callback2);
                remembered2 = callback2;
            } else {
                remembered2 = cachedValue;
            }
            Modifier modifier4 = FocusChangedModifierKt.onFocusChanged((Modifier) remembered, (Function1) remembered2);
            remembered = text;
            matched = (index & 896) == 256;
            cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                remembered2 = cachedValue;
            } else {
                remembered2 = ((kotlin.jvm.functions.Function1) str -> ColorPickerWidget.formatUiState(state4, callback, (java.lang.String) str));
                remembered = text;
                Function1 callback3 = (Function1) remembered2;
                composer2.updateRememberedValue(callback3);
                remembered2 = callback3;
            }
            NebulaUiPrimitives.renderSection((String) remembered, (Function1) remembered2, modifier4, null, null, false, false, null, index3, keyboardOptions, null, null, null, null, composer2, 805306368, 0, 15608);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ColorPickerWidget.renderContent(str2, idx, callback, captured2, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(ColorSettingDescriptor colorSettingDescriptor, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(colorSettingDescriptor, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, FocusState focusState) {
        resetUiStatePrimaryAlt(state, focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    public static final void renderSection(java.awt.Color color, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-394133078);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(color) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            androidx.compose.runtime.State state = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 3);
            Object obj = composer2.rememberedValue();
            short mask = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                float[] floatVals = java.awt.Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
                composer2.updateRememberedValue(floatVals);
                item = floatVals;
            } else {
                item = obj;
            }
            float[] floatVals2 = (float[]) item;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableFloatState floatState = PrimitiveSnapshotStateKt.mutableFloatStateOf(floatVals2[0]);
                composer2.updateRememberedValue(floatState);
                item = floatState;
            } else {
                item = cachedValue;
            }
            MutableFloatState floatState2 = (MutableFloatState) item;
            mask = 0;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp2 = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableFloatState floatState3 = PrimitiveSnapshotStateKt.mutableFloatStateOf(floatVals2[1]);
                composer2.updateRememberedValue(floatState3);
                item = floatState3;
            } else {
                item = cachedValue2;
            }
            MutableFloatState floatState4 = (MutableFloatState) item;
            mask = 0;
            sizeDp = 0;
            item = ComposeStateUtils.remember(composer2, () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(floatVals2[2]));
            MutableFloatState floatState6 = (MutableFloatState) item;
            sizeDp = 0;
            sizeDp2 = 0;
            Object cachedValue3 = composer2.rememberedValue();
            byte sizeDp3 = 0;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                MutableFloatState floatState7 = PrimitiveSnapshotStateKt.mutableFloatStateOf((float) color.getAlpha() / 255.0F);
                composer2.updateRememberedValue(floatState7);
                item = floatState7;
            } else {
                item = cachedValue3;
            }
            obj = (MutableFloatState) item;
            item = color;
            sizeDp = ((composer2.changedInstance(color)) ? (byte) 1 : (byte) 0);
            sizeDp2 = 0;
            Object cachedValue4 = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item2;
            if (((sizeDp) == 0) && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                Function2 secondaryAsyncTask = new ColorPickerWidget.SecondaryAsyncTask(color, floatState2, floatState4, floatState6, (MutableFloatState) obj, null);
                item = color;
                composer2.updateRememberedValue(secondaryAsyncTask);
                item2 = secondaryAsyncTask;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 14 & index);
            item = Modifier.Companion;
            mask = 240;
            sizeDp = 0;
            item = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) mask));
            item2 = NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE();
            sizeDp = 23;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp2 = 6;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            long color2 = ThemeColors.INSTANCE.scrim(composer2, 6);
            byte sizeDp4 = 0;
            byte sizeDp5 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp4);
            sizeDp5 = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp5);
            long val = (long) Float.floatToRawIntBits(dpSize3);
            long val2 = (long) Float.floatToRawIntBits(dpSize4);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ShadowKt.dropShadow((Modifier) item, (Shape) item2, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize, color2, dpSize2, val3, 0.35F, 0, 32, null)), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp6 = 1;
            byte sizeDp7 = 0;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp6), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            sizeDp6 = 12;
            sizeDp7 = 0;
            Modifier modifier = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp6));
            sizeDp7 = 12;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            sizeDp3 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            item = ClipKt.clip(ComposeUiReflectBridge.AspectRatioKt_aspectRatio$default(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.5F, false, 2, null), NebulaUiPrimitives.getCORNER_SHAPE());
            byte sizeDp8 = 1;
            byte sizeDp9 = 0;
            Modifier modifier3 = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp8), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.getCORNER_SHAPE());
            byte sizeDp10 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            int index2 = 112 & sizeDp10 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            item2 = Unit.INSTANCE;
            boolean changed = composer2.changed(state);
            Object cachedValue5 = composer2.rememberedValue();
            Object item3;
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit = (Unit) item2;
                Modifier modifier5 = (Modifier) item;
                PointerInputEventHandler secondaryPointerInputHandler = new ColorPickerWidget.SecondaryPointerInputHandler(floatState4, floatState6, floatState2, (MutableFloatState) obj, state);
                item = modifier5;
                item2 = unit;
                composer2.updateRememberedValue(secondaryPointerInputHandler);
                item3 = secondaryPointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3);
            item2 = Unit.INSTANCE;
            changed = composer2.changed(state);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit2 = (Unit) item2;
                Modifier modifier6 = (Modifier) item;
                PointerInputEventHandler alternatePointerInputHandler = new ColorPickerWidget.AlternatePointerInputHandler(floatState4, floatState6, floatState2, (MutableFloatState) obj, state);
                item = modifier6;
                item2 = unit2;
                composer2.updateRememberedValue(alternatePointerInputHandler);
                item3 = alternatePointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3);
            changed = false;
            cachedValue5 = composer2.rememberedValue();
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                Modifier modifier7 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) drawScope -> ColorPickerWidget.resolveProgressState(floatState2, floatState4, floatState6, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item = modifier7;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            } else {
                item2 = cachedValue5;
            }
            CanvasKt.Canvas((Modifier) item, (Function1) item2, composer2, 48);
            composer2.endNode();
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp8 = 16;
            sizeDp9 = 0;
            item = ClipKt.clip(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp8)), CORNER_SHAPE);
            sizeDp8 = 1;
            sizeDp9 = 0;
            Modifier modifier8 = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp8), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            sizeDp10 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            matched = false;
            measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched);
            index2 = 112 & sizeDp10 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier8);
            boxScope = BoxScopeInstance.INSTANCE;
            item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            item2 = Unit.INSTANCE;
            changed = composer2.changed(state);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit3 = (Unit) item2;
                Modifier modifier9 = (Modifier) item;
                PointerInputEventHandler fallbackPointerInputHandler = new ColorPickerWidget.FallbackPointerInputHandler(floatState2, floatState4, floatState6, (MutableFloatState) obj, state);
                item = modifier9;
                item2 = unit3;
                composer2.updateRememberedValue(fallbackPointerInputHandler);
                item3 = fallbackPointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3);
            item2 = Unit.INSTANCE;
            changed = composer2.changed(state);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit4 = (Unit) item2;
                Modifier modifier10 = (Modifier) item;
                PointerInputEventHandler extendedPointerInputHandler = new ColorPickerWidget.ExtendedPointerInputHandler(floatState2, floatState4, floatState6, (MutableFloatState) obj, state);
                item = modifier10;
                item2 = unit4;
                composer2.updateRememberedValue(extendedPointerInputHandler);
                item3 = extendedPointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3);
            changed = false;
            cachedValue5 = composer2.rememberedValue();
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                Modifier modifier11 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) drawScope -> ColorPickerWidget.resolveProgressState(floatState2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item = modifier11;
                Function1 callback3 = (Function1) item2;
                composer2.updateRememberedValue(callback3);
                item2 = callback3;
            } else {
                item2 = cachedValue5;
            }
            CanvasKt.Canvas((Modifier) item, (Function1) item2, composer2, 48);
            composer2.endNode();
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp8 = 16;
            sizeDp9 = 0;
            item = ClipKt.clip(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp8)), CORNER_SHAPE);
            sizeDp8 = 1;
            sizeDp9 = 0;
            Modifier modifier12 = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp8), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            sizeDp10 = 0;
            Alignment topStart3 = Alignment.Companion.getTopStart();
            matched = false;
            measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart3, matched);
            index2 = 112 & sizeDp10 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier12);
            boxScope = BoxScopeInstance.INSTANCE;
            item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            item2 = Unit.INSTANCE;
            changed = composer2.changed(state);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit5 = (Unit) item2;
                Modifier modifier13 = (Modifier) item;
                PointerInputEventHandler pointerInputHandler = new ColorPickerWidget.PointerInputHandler((MutableFloatState) obj, floatState2, floatState4, floatState6, state);
                item = modifier13;
                item2 = unit5;
                composer2.updateRememberedValue(pointerInputHandler);
                item3 = pointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3);
            item2 = Unit.INSTANCE;
            changed = composer2.changed(state);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit6 = (Unit) item2;
                Modifier modifier14 = (Modifier) item;
                PointerInputEventHandler primaryPointerInputHandler = new ColorPickerWidget.PrimaryPointerInputHandler((MutableFloatState) obj, floatState2, floatState4, floatState6, state);
                item = modifier14;
                item2 = unit6;
                composer2.updateRememberedValue(primaryPointerInputHandler);
                item3 = primaryPointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3);
            changed = false;
            cachedValue5 = composer2.rememberedValue();
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                Modifier modifier15 = (Modifier) item;
                final androidx.compose.runtime.MutableFloatState captured3 = (MutableFloatState) obj;
                item2 = ((kotlin.jvm.functions.Function1) drawScope -> ColorPickerWidget.resolveProgressState(floatState2, floatState4, floatState6, captured3, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item = modifier15;
                Function1 callback4 = (Function1) item2;
                composer2.updateRememberedValue(callback4);
                item2 = callback4;
            } else {
                item2 = cachedValue5;
            }
            CanvasKt.Canvas((Modifier) item, (Function1) item2, composer2, 48);
            composer2.endNode();
            Modifier modifier16 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp9 = 6;
            matched = false;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
            sizeDp10 = 54;
            Vertical top = Alignment.Companion.getTop();
            measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
            index2 = 112 & sizeDp10 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier16);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = "R";
            int red = color.getRed();
            changed = (index & 112) == 32 | composer2.changedInstance(color);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                int index4 = red;
                String str = "R";
                Function1 callback5 = number -> ColorPickerWidget.resolveTransformCallbackSecondary(callback, color, ((java.lang.Number) number).intValue());
                item = str;
                red = index4;
                composer2.updateRememberedValue(callback5);
                item3 = callback5;
            }
            renderSection((String) item, red, (Function1) item3, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0);
            item = "G";
            int green = color.getGreen();
            changed = (index & 112) == 32 | composer2.changedInstance(color);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                int index5 = green;
                String text = "G";
                Function1 callback6 = number -> ColorPickerWidget.resolveTransformCallbackAlternate(callback, color, ((java.lang.Number) number).intValue());
                item = text;
                green = index5;
                composer2.updateRememberedValue(callback6);
                item3 = callback6;
            }
            renderSection((String) item, green, (Function1) item3, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0);
            item = "B";
            int blue = color.getBlue();
            changed = (index & 112) == 32 | composer2.changedInstance(color);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                int index6 = blue;
                String text2 = "B";
                Function1 callback7 = number -> ColorPickerWidget.resolveTransformCallback(callback, color, ((java.lang.Number) number).intValue());
                item = text2;
                blue = index6;
                composer2.updateRememberedValue(callback7);
                item3 = callback7;
            }
            renderSection((String) item, blue, (Function1) item3, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0);
            item = "A";
            int alpha = color.getAlpha();
            changed = (index & 112) == 32 | composer2.changedInstance(color);
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                int index7 = alpha;
                String text3 = "A";
                Function1 callback8 = number -> ColorPickerWidget.resolveTransformCallbackPrimary(callback, color, ((java.lang.Number) number).intValue());
                item = text3;
                alpha = index7;
                composer2.updateRememberedValue(callback8);
                item3 = callback8;
            }
            renderSection((String) item, alpha, (Function1) item3, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 6, 0);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ColorPickerWidget.renderContent(color, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveColorSettingDescriptor(ColorSettingDescriptor colorSettingDescriptor, java.awt.Color color) {
        colorSettingDescriptor.updateValue(color);
        return Unit.INSTANCE;
    }

    public static final float resolveFactorDirect(MutableFloatState floatState) {
        return resolveFactorAlternate(floatState);
    }

    public static final String resolveTextPrimaryAlt(java.awt.Color color) {
        return resolveTextAlt(color);
    }

    private static final void resetUiStateSecondary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, DrawScope drawScope) {
        renderDrawScope(drawScope);
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, ColorKt.Color(resolveCount(getAccentColor(state))), 0L, 0L, 0.0F, null, null, 0, 126, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state, FocusState focusState) {
        resetUiStateAlt(state, focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    public static final Unit resolveProgressState(MutableFloatState floatState, DrawScope drawScope) {
        Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
        Color[] colors = new Color[] { ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getRed_0d7_KjU(Color.Companion)), ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getYellow_0d7_KjU(Color.Companion)), ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getGreen_0d7_KjU(Color.Companion)), ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getCyan_0d7_KjU(Color.Companion)), ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getBlue_0d7_KjU(Color.Companion)), ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getMagenta_0d7_KjU(Color.Companion)), ComposeGraphics.colorBox(ComposeGraphicsReflectBridge.Color$Companion_getRed_0d7_KjU(Color.Companion)) };
        ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope, ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(Companion, CollectionsKt.listOf(colors), 0.0F, 0.0F, 0, 14, null), 0L, 0L, 0.0F, null, null, 0, 126, null);
        long val = ComposeGraphics.colorWhite();
        byte sizeDp = 8;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp));
        float amount = resolveFactorSecondary(floatState);
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val2 >> 32);
        int index = 0;
        float amount2 = amount * Float.intBitsToFloat(idx);
        long val3 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val3 & 4294967295L);
        float amount3 = Float.intBitsToFloat(index) / (float) 2;
        long val4 = (long) Float.floatToRawIntBits(amount2);
        long val5 = (long) Float.floatToRawIntBits(amount3);
        long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
        byte sizeDp2 = 2;
        ComposeGraphics.drawCircle(drawScope, val, pxValue, val6, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2)), 0.0F, 0, 0, null, 30, null), null, 0, 104);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackAlternate(Function1 callback, java.awt.Color color, int idx) {
        callback.invoke(new java.awt.Color(color.getRed(), idx, color.getBlue(), color.getAlpha()));
        return Unit.INSTANCE;
    }

    private static final boolean isUiStateFallback(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        public final androidx.compose.runtime.State stateHolder;

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ColorPickerWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!ColorPickerWidget.isUiStateAlternate(this.uiState) && !Objects.equals(ColorPickerWidget.resolveAccentColor(ColorPickerWidget.resolveTextAlternate(this.primaryUiState)), ColorPickerWidget.resolveAccentColorAlt(this.stateHolder))) {
                        ColorPickerWidget.processUiState(this.primaryUiState, ColorPickerWidget.resolveTextPrimaryAlt(ColorPickerWidget.resolveAccentColorAlt(this.stateHolder)));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(MutableState uiState2, MutableState primaryUiState2, androidx.compose.runtime.State stateHolder2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ColorPickerWidget.AsyncTask(this.uiState, this.primaryUiState, this.stateHolder, continuation);
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final MutableFloatState progressState;

        public final MutableFloatState primaryProgressState;

        public final MutableFloatState secondaryProgressState;

        public final MutableFloatState alternateProgressState;

        public final androidx.compose.runtime.State stateHolder;

        public PointerInputHandler(MutableFloatState progressState2, MutableFloatState primaryProgressState2, MutableFloatState secondaryProgressState2, MutableFloatState alternateProgressState2, androidx.compose.runtime.State stateHolder2) {
            this.progressState = progressState2;
            this.primaryProgressState = primaryProgressState2;
            this.secondaryProgressState = secondaryProgressState2;
            this.alternateProgressState = alternateProgressState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> ColorPickerWidget.PointerInputHandler.resolvePointerInputScope(pointerInputScope, this.progressState, this.primaryProgressState, this.secondaryProgressState, this.alternateProgressState, this.stateHolder, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation, 7, null);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, MutableFloatState floatState4, androidx.compose.runtime.State state, PointerInputChange pointerInputChange, Offset offset) {
            pointerInputChange.consume();
            long val = ComposeInteraction.pointerPosition(pointerInputChange);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressStateSecondary(floatState, RangesKt.coerceIn(amount / (float) ((int) (val >> 32)), 0.0F, 1.0F));
            ColorPickerWidget.processStateHolder(state, ColorPickerWidget.resolveFactor(floatState2), ColorPickerWidget.resolveFactorDirect(floatState3), ColorPickerWidget.resolveFactorPrimary(floatState4), ColorPickerWidget.resolveFactorExtended(floatState));
            return Unit.INSTANCE;
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final int count;

        public final MutableState uiState;

        public PrimaryAsyncTask(int count2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.count = count2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Integer parsedInt = StringsKt.toIntOrNull(ColorPickerWidget.resolveTextSecondary(this.uiState));
                    int count2 = this.count;
                    if (parsedInt == null || parsedInt != count2) {
                        ColorPickerWidget.processUiStatePrimary(this.uiState, String.valueOf(this.count));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ColorPickerWidget.PrimaryAsyncTask(this.count, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ColorPickerWidget.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class PrimaryPointerInputHandler implements PointerInputEventHandler {

        public final MutableFloatState progressState;

        public final MutableFloatState primaryProgressState;

        public final MutableFloatState secondaryProgressState;

        public final MutableFloatState alternateProgressState;

        public final androidx.compose.runtime.State stateHolder;

        public PrimaryPointerInputHandler(MutableFloatState progressState2, MutableFloatState primaryProgressState2, MutableFloatState secondaryProgressState2, MutableFloatState alternateProgressState2, androidx.compose.runtime.State stateHolder2) {
            this.progressState = progressState2;
            this.primaryProgressState = primaryProgressState2;
            this.secondaryProgressState = secondaryProgressState2;
            this.alternateProgressState = alternateProgressState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> ColorPickerWidget.PrimaryPointerInputHandler.resolvePointerInputScope(pointerInputScope, this.progressState, this.primaryProgressState, this.secondaryProgressState, this.alternateProgressState, this.stateHolder, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, MutableFloatState floatState4, androidx.compose.runtime.State state, Offset offset) {
            long val = ComposeUnits.offsetUnbox(offset);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressStateSecondary(floatState, RangesKt.coerceIn(amount / (float) ((int) (val >> 32)), 0.0F, 1.0F));
            ColorPickerWidget.processStateHolder(state, ColorPickerWidget.resolveFactor(floatState2), ColorPickerWidget.resolveFactorDirect(floatState3), ColorPickerWidget.resolveFactorPrimary(floatState4), ColorPickerWidget.resolveFactorExtended(floatState));
            return Unit.INSTANCE;
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final java.awt.Color accentColor;

        public final MutableFloatState progressState;

        public final MutableFloatState primaryProgressState;

        public final MutableFloatState secondaryProgressState;

        public final MutableFloatState alternateProgressState;

        public SecondaryAsyncTask(java.awt.Color accentColor2, MutableFloatState progressState2, MutableFloatState primaryProgressState2, MutableFloatState secondaryProgressState2, MutableFloatState alternateProgressState2, Continuation continuation) {
            super(2, continuation);
            this.accentColor = accentColor2;
            this.progressState = progressState2;
            this.primaryProgressState = primaryProgressState2;
            this.secondaryProgressState = secondaryProgressState2;
            this.alternateProgressState = alternateProgressState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    int idx = java.awt.Color.HSBtoRGB(ColorPickerWidget.resolveFactor(this.progressState), ColorPickerWidget.resolveFactorDirect(this.primaryProgressState), ColorPickerWidget.resolveFactorPrimary(this.secondaryProgressState));
                    int index = this.accentColor.getRGB() & 16777215;
                    int index2 = idx & 16777215;
                    if (index2 != index) {
                        float[] floatVals = java.awt.Color.RGBtoHSB(this.accentColor.getRed(), this.accentColor.getGreen(), this.accentColor.getBlue(), null);
                        ColorPickerWidget.processProgressStatePrimary(this.progressState, floatVals[0]);
                        ColorPickerWidget.processProgressState(this.primaryProgressState, floatVals[1]);
                        ColorPickerWidget.processProgressStateAlternate(this.secondaryProgressState, floatVals[2]);
                    }
                    float amount = (float) this.accentColor.getAlpha() / 255.0F;
                    if (Math.abs(ColorPickerWidget.resolveFactorExtended(this.alternateProgressState) - amount) > 0.01F) {
                        ColorPickerWidget.processProgressStateSecondary(this.alternateProgressState, amount);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ColorPickerWidget.SecondaryAsyncTask(this.accentColor, this.progressState, this.primaryProgressState, this.secondaryProgressState, this.alternateProgressState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ColorPickerWidget.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AlternateAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final int count;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        public AlternateAsyncTask(int count2, MutableState uiState2, MutableState primaryUiState2, Continuation continuation) {
            super(2, continuation);
            this.count = count2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!ColorPickerWidget.isUiStatePrimary(this.uiState)) {
                        Integer parsedInt = StringsKt.toIntOrNull(ColorPickerWidget.resolveTextSecondary(this.primaryUiState));
                        int count2 = this.count;
                        if (parsedInt == null || parsedInt != count2) {
                            ColorPickerWidget.processUiStatePrimary(this.primaryUiState, String.valueOf(this.count));
                        }
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ColorPickerWidget.AlternateAsyncTask(this.count, this.uiState, this.primaryUiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ColorPickerWidget.AlternateAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SecondaryPointerInputHandler implements PointerInputEventHandler {

        public final MutableFloatState progressState;

        public final MutableFloatState primaryProgressState;

        public final MutableFloatState secondaryProgressState;

        public final MutableFloatState alternateProgressState;

        public final androidx.compose.runtime.State stateHolder;

        public SecondaryPointerInputHandler(MutableFloatState progressState2, MutableFloatState primaryProgressState2, MutableFloatState secondaryProgressState2, MutableFloatState alternateProgressState2, androidx.compose.runtime.State stateHolder2) {
            this.progressState = progressState2;
            this.primaryProgressState = primaryProgressState2;
            this.secondaryProgressState = secondaryProgressState2;
            this.alternateProgressState = alternateProgressState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> ColorPickerWidget.SecondaryPointerInputHandler.resolvePointerInputScope(pointerInputScope, this.progressState, this.primaryProgressState, this.secondaryProgressState, this.alternateProgressState, this.stateHolder, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation, 7, null);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, MutableFloatState floatState4, androidx.compose.runtime.State state, PointerInputChange pointerInputChange, Offset offset) {
            pointerInputChange.consume();
            long val = ComposeInteraction.pointerPosition(pointerInputChange);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressState(floatState, RangesKt.coerceIn(amount / (float) ((int) (val >> 32)), 0.0F, 1.0F));
            val = ComposeInteraction.pointerPosition(pointerInputChange);
            idx = (int) (val & 4294967295L);
            float amount2 = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressStateAlternate(floatState2, 1.0F - RangesKt.coerceIn(amount2 / (float) ((int) (val & 4294967295L)), 0.0F, 1.0F));
            ColorPickerWidget.processStateHolder(state, ColorPickerWidget.resolveFactor(floatState3), ColorPickerWidget.resolveFactorDirect(floatState), ColorPickerWidget.resolveFactorPrimary(floatState2), ColorPickerWidget.resolveFactorExtended(floatState4));
            return Unit.INSTANCE;
        }
    }

    public static final class AlternatePointerInputHandler implements PointerInputEventHandler {

        public final MutableFloatState progressState;

        public final MutableFloatState primaryProgressState;

        public final MutableFloatState secondaryProgressState;

        public final MutableFloatState alternateProgressState;

        public final androidx.compose.runtime.State stateHolder;

        public AlternatePointerInputHandler(MutableFloatState progressState2, MutableFloatState primaryProgressState2, MutableFloatState secondaryProgressState2, MutableFloatState alternateProgressState2, androidx.compose.runtime.State stateHolder2) {
            this.progressState = progressState2;
            this.primaryProgressState = primaryProgressState2;
            this.secondaryProgressState = secondaryProgressState2;
            this.alternateProgressState = alternateProgressState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> ColorPickerWidget.AlternatePointerInputHandler.resolvePointerInputScope(pointerInputScope, this.progressState, this.primaryProgressState, this.secondaryProgressState, this.alternateProgressState, this.stateHolder, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, MutableFloatState floatState4, androidx.compose.runtime.State state, Offset offset) {
            long val = ComposeUnits.offsetUnbox(offset);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressState(floatState, RangesKt.coerceIn(amount / (float) ((int) (val >> 32)), 0.0F, 1.0F));
            val = ComposeUnits.offsetUnbox(offset);
            idx = (int) (val & 4294967295L);
            float amount2 = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressStateAlternate(floatState2, 1.0F - RangesKt.coerceIn(amount2 / (float) ((int) (val & 4294967295L)), 0.0F, 1.0F));
            ColorPickerWidget.processStateHolder(state, ColorPickerWidget.resolveFactor(floatState3), ColorPickerWidget.resolveFactorDirect(floatState), ColorPickerWidget.resolveFactorPrimary(floatState2), ColorPickerWidget.resolveFactorExtended(floatState4));
            return Unit.INSTANCE;
        }
    }

    public static final class FallbackAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        public final androidx.compose.runtime.State stateHolder;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!Objects.equals(ColorPickerWidget.resolveAccentColor(ColorPickerWidget.resolveTextAlternate(this.uiState)), ColorPickerWidget.resolveAccentColorAlt(this.stateHolder))) {
                        ColorPickerWidget.processUiState(this.uiState, ColorPickerWidget.resolveTextPrimaryAlt(ColorPickerWidget.resolveAccentColorAlt(this.stateHolder)));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ColorPickerWidget.FallbackAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public FallbackAsyncTask(MutableState uiState2, androidx.compose.runtime.State stateHolder2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ColorPickerWidget.FallbackAsyncTask(this.uiState, this.stateHolder, continuation);
        }
    }

    public static final class FallbackPointerInputHandler implements PointerInputEventHandler {

        public final MutableFloatState progressState;

        public final MutableFloatState primaryProgressState;

        public final MutableFloatState secondaryProgressState;

        public final MutableFloatState alternateProgressState;

        public final androidx.compose.runtime.State stateHolder;

        public FallbackPointerInputHandler(MutableFloatState progressState2, MutableFloatState primaryProgressState2, MutableFloatState secondaryProgressState2, MutableFloatState alternateProgressState2, androidx.compose.runtime.State stateHolder2) {
            this.progressState = progressState2;
            this.primaryProgressState = primaryProgressState2;
            this.secondaryProgressState = secondaryProgressState2;
            this.alternateProgressState = alternateProgressState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> ColorPickerWidget.FallbackPointerInputHandler.resolvePointerInputScope(pointerInputScope, this.progressState, this.primaryProgressState, this.secondaryProgressState, this.alternateProgressState, this.stateHolder, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation, 7, null);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, MutableFloatState floatState4, androidx.compose.runtime.State state, PointerInputChange pointerInputChange, Offset offset) {
            pointerInputChange.consume();
            long val = ComposeInteraction.pointerPosition(pointerInputChange);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressStatePrimary(floatState, RangesKt.coerceIn(amount / (float) ((int) (val >> 32)), 0.0F, 1.0F));
            ColorPickerWidget.processStateHolder(state, ColorPickerWidget.resolveFactor(floatState), ColorPickerWidget.resolveFactorDirect(floatState2), ColorPickerWidget.resolveFactorPrimary(floatState3), ColorPickerWidget.resolveFactorExtended(floatState4));
            return Unit.INSTANCE;
        }
    }

    public static final class ExtendedPointerInputHandler implements PointerInputEventHandler {

        public final MutableFloatState progressState;

        public final MutableFloatState primaryProgressState;

        public final MutableFloatState secondaryProgressState;

        public final MutableFloatState alternateProgressState;

        public final androidx.compose.runtime.State stateHolder;

        public ExtendedPointerInputHandler(MutableFloatState progressState2, MutableFloatState primaryProgressState2, MutableFloatState secondaryProgressState2, MutableFloatState alternateProgressState2, androidx.compose.runtime.State stateHolder2) {
            this.progressState = progressState2;
            this.primaryProgressState = primaryProgressState2;
            this.secondaryProgressState = secondaryProgressState2;
            this.alternateProgressState = alternateProgressState2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> ColorPickerWidget.ExtendedPointerInputHandler.resolvePointerInputScope(pointerInputScope, this.progressState, this.primaryProgressState, this.secondaryProgressState, this.alternateProgressState, this.stateHolder, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, MutableFloatState floatState, MutableFloatState floatState2, MutableFloatState floatState3, MutableFloatState floatState4, androidx.compose.runtime.State state, Offset offset) {
            long val = ComposeUnits.offsetUnbox(offset);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            ColorPickerWidget.processProgressStatePrimary(floatState, RangesKt.coerceIn(amount / (float) ((int) (val >> 32)), 0.0F, 1.0F));
            ColorPickerWidget.processStateHolder(state, ColorPickerWidget.resolveFactor(floatState), ColorPickerWidget.resolveFactorDirect(floatState2), ColorPickerWidget.resolveFactorPrimary(floatState3), ColorPickerWidget.resolveFactorExtended(floatState4));
            return Unit.INSTANCE;
        }
    }
}
