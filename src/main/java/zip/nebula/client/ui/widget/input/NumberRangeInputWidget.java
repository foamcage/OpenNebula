package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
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
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.NumberRangeSettingDescriptor;
public final class NumberRangeInputWidget {

    public static final Unit resolveDistance(double doubleVal, int idx, MutableState state, MutableState state2, FocusState focusState) {
        resetUiStateExtra(state, focusState.isFocused());
        resetUiState(state2, focusState.isFocused() ? NebulaRuntime.resolveText(NebulaRuntime.computeDistance(doubleVal, idx)) : NebulaRuntime.computeText(NebulaRuntime.computeDistance(doubleVal, idx)));
        return Unit.INSTANCE;
    }

    public static final Unit resolveFactor(float floatVal, MinMaxValue minMaxValue, double doubleVal, double doubleVal2, MutableIntState intState, MutableState state, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        long val = ComposeInteraction.pointerPosition((PointerInputChange) CollectionsKt.first(pointerEvent.getChanges()));
        int idx = (int) (val >> 32);
        resetUiStateAlt(state, isFactorPrimary(Float.intBitsToFloat(idx), resolveCount(intState), floatVal, minMaxValue, doubleVal, doubleVal2));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        resetUiStateAlt(state, null);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(double doubleVal, int idx, ClosedFloatingPointRange closedFloatingPointRange, Function1 callback, int index, Composer composer, int changed) {
        renderSection(doubleVal, idx, closedFloatingPointRange, callback, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveNumberRangeSettingDescriptor(NumberRangeSettingDescriptor numberRangeSettingDescriptor, androidx.compose.runtime.State state, double doubleVal) {
        numberRangeSettingDescriptor.updateValue(MinMaxValue.copyWithDefaults(getStateHolderPrimary(state), doubleVal, 0.0, 2, null));
        return Unit.INSTANCE;
    }

    private static final double resolveDistanceAlt(float floatVal, int idx, float floatVal2, double doubleVal, double doubleVal2) {
        return idx != 0 && doubleVal != doubleVal2 ? doubleVal + (doubleVal2 - doubleVal) * (double) NumberInputWidget.resolveFactorPrimary(floatVal, (float) idx, floatVal2) : doubleVal;
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Function1 resolveTransformCallback(androidx.compose.runtime.State state) {
        return getTransformCallback(state);
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    private static final void resetUiStateAlt(MutableState state, Boolean boolVal) {
        state.setValue(boolVal);
    }

    public static final MinMaxValue resolveStateHolder(androidx.compose.runtime.State state) {
        return getStateHolder(state);
    }

    private static final void resetCounterState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    private static final int resolveCount(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
    }

    public static final Unit renderContentAlt(MinMaxValue minMaxValue, double doubleVal, double doubleVal2, Function1 callback, int idx, Composer composer, int changed) {
        renderSectionAlt(minMaxValue, doubleVal, doubleVal2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final void renderSection(double doubleVal, int idx, ClosedFloatingPointRange closedFloatingPointRange, Function1 callback, Composer composer2, int primaryChanged) {
        composer2 = composer2.startRestartGroup(-611543554);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer2.changed(doubleVal) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(closedFloatingPointRange) ? 256 : 128;
        }
        if ((primaryChanged & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(NebulaRuntime.computeText(NebulaRuntime.computeDistance(doubleVal, idx)));
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state3 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state3);
                item = state3;
            } else {
                item = cachedValue;
            }
            MutableState state4 = (MutableState) item;
            sizeDp = 0;
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched2 = false;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = cachedValue2;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state5 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (isUiState(state4)) {
                composer2.startReplaceGroup(717182603);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state5)) {
                composer2.startReplaceGroup(717184688);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(717186121);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, "MinMaxTextBorder", null, composer2, 384, 10);
            item = doubleVal;
            matched = (index & 14) == 4 | (index & 112) == 32;
            matched2 = false;
            Object cachedValue3 = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item2;
            if (!matched && cachedValue3 != Composer.Companion.getEmpty()) {
                item2 = cachedValue3;
            } else {
                Double value = (Double) item;
                item2 = new NumberRangeInputWidget.AsyncTask(doubleVal, idx, state4, state2, null);
                item = value;
                Function2 block = (Function2) item2;
                composer2.updateRememberedValue(block);
                item2 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 14 & index);
            item = Modifier.Companion;
            sizeDp = 60;
            matched = false;
            item = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 28;
            matched = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 4;
            matched = false;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            sizeDp = 1;
            matched = false;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long val2 = resolveTimestamp((androidx.compose.runtime.State) obj);
            sizeDp = 4;
            matched = false;
            item = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, dpSize, val2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), mutableInteractionSource2, false, 2);
            sizeDp = 4;
            matched = false;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            String text = resolveText(state2);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, ComposeGraphics.textAlignCenter(), 0, 0L, null, null, null, 0, 0, null, 16744444, null);
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(KeyboardOptions.class, "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, null, ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion), 0, null, null, null, 123, null);
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean changed = composer2.changedInstance(focusManager);
            Object cachedValue4 = composer2.rememberedValue();
            if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                Modifier modifier3 = (Modifier) item;
                item2 = new NumberRangeInputWidget.Holder(focusManager);
                item = modifier3;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            item = KeyInputModifierKt.onKeyEvent((Modifier) item, (Function1) item2);
            changed = (index & 14) == 4 | (index & 112) == 32;
            cachedValue4 = composer2.rememberedValue();
            if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                Modifier modifier4 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) focusState -> NumberRangeInputWidget.resolveDistance(doubleVal, idx, state4, state2, (androidx.compose.ui.focus.FocusState) focusState));
                item = modifier4;
                Function1 callback3 = (Function1) item2;
                composer2.updateRememberedValue(callback3);
                item2 = callback3;
            }
            Modifier modifier5 = FocusChangedModifierKt.onFocusChanged((Modifier) item, (Function1) item2);
            item = text;
            changed = (index & 896) == 256 | (index & 7168) == 2048 | (index & 112) == 32;
            cachedValue4 = composer2.rememberedValue();
            if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                item2 = ((kotlin.jvm.functions.Function1) str -> NumberRangeInputWidget.resolveValueRange(closedFloatingPointRange, state2, callback, idx, (java.lang.String) str));
                item = text;
                Function1 callback4 = (Function1) item2;
                composer2.updateRememberedValue(callback4);
                item2 = callback4;
            }
            BasicTextFieldKt.BasicTextField((String) item, (Function1) item2, modifier5, false, false, textStyle, keyboardOptions, null, true, 0, 0, null, null, mutableInteractionSource2, solidColor, null, composer2, 102236160, 3072, 40600);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NumberRangeInputWidget.renderContent(doubleVal, idx, closedFloatingPointRange, callback, primaryChanged, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveFactorPrimary(float floatVal, MinMaxValue minMaxValue, double doubleVal, double doubleVal2, MutableIntState intState, MutableState state, AwaitPointerEventScope awaitPointerEventScope, PointerEvent pointerEvent) {
        long val = ComposeInteraction.pointerPosition((PointerInputChange) CollectionsKt.first(pointerEvent.getChanges()));
        int idx = (int) (val >> 32);
        resetUiStateAlt(state, isFactorPrimary(Float.intBitsToFloat(idx), resolveCount(intState), floatVal, minMaxValue, doubleVal, doubleVal2));
        return Unit.INSTANCE;
    }

    public static final boolean isFactor(float floatVal, int idx, float floatVal2, MinMaxValue minMaxValue, double doubleVal, double doubleVal2) {
        return isFactorPrimary(floatVal, idx, floatVal2, minMaxValue, doubleVal, doubleVal2);
    }

    private static final void renderSectionAlt(MinMaxValue minMaxValue, double doubleVal, double doubleVal2, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2134749873);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(minMaxValue) : composer2.changedInstance(minMaxValue)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(doubleVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(doubleVal2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            androidx.compose.runtime.State state = SnapshotStateKt.rememberUpdatedState(minMaxValue, composer2, MinMaxValue.COMPOSE_STABILITY | 14 & index);
            androidx.compose.runtime.State state2 = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 9);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long color2 = ThemeColors.INSTANCE.progressTrack(composer2, 6);
            long color3 = ThemeColors.INSTANCE.onPrimary(composer2, 6);
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableIntState intState = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(intState);
                item = intState;
            } else {
                item = obj;
            }
            MutableIntState intState2 = (MutableIntState) item;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object item2 = composer2.consume(localDensity);
            Density density = (Density) item2;
            float pxValue = ComposeUnits.densityToPx(density, NumberInputWidget.getFACTOR());
            item2 = composer2.rememberedValue();
            boolean matched = false;
            if (item2 == Composer.Companion.getEmpty()) {
                MutableState state3 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state3);
                item = state3;
            } else {
                item = item2;
            }
            MutableState state4 = (MutableState) item;
            flag = resolveFactor(minMaxValue.getMin(), doubleVal, doubleVal2) == resolveFactor(minMaxValue.getMax(), doubleVal, doubleVal2);
            obj = AnimateAsStateKt.animateFloatAsState(!Objects.equals(resolveActive(state4), true) && (resolveActive(state4) == null || !flag) ? 0.0F : 1.0F, ComposeInteraction.tween(180, 0, null, 6), 0.0F, null, null, composer2, 48, 28);
            androidx.compose.runtime.State state5 = AnimateAsStateKt.animateFloatAsState(Objects.equals(resolveActive(state4), false) && !flag ? 1.0F : 0.0F, ComposeInteraction.tween(180, 0, null, 6), 0.0F, null, null, composer2, 48, 28);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 20;
            matched = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            matched = false;
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item3;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Modifier modifier = (Modifier) item;
                item3 = ((kotlin.jvm.functions.Function1) intSize -> NumberRangeInputWidget.resolveCounterState(intState2, (androidx.compose.ui.unit.IntSize) intSize));
                item = modifier;
                Function1 callback2 = (Function1) item3;
                composer2.updateRememberedValue(callback2);
                item3 = callback2;
            } else {
                item3 = cachedValue;
            }
            item = OnRemeasuredModifierKt.onSizeChanged((Modifier) item, (Function1) item3);
            int index2 = ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion);
            Object item4 = null;
            matched = composer2.changed(pxValue) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(minMaxValue)) | (index & 112) == 32 | (index & 896) == 256;
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            Object item5;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Object item6 = null;
                int index3 = index2;
                Modifier modifier2 = (Modifier) item;
                Function2 block = (awaitPointerEventScope, pointerEvent) -> NumberRangeInputWidget.resolveFactor(pxValue, minMaxValue, doubleVal, doubleVal2, intState2, state4, (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                item = modifier2;
                index2 = index3;
                item4 = item6;
                composer2.updateRememberedValue(block);
                item5 = block;
            }
            item = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default((Modifier) item, index2, (PointerEventPass) item4, (Function2) item5, 2, null);
            int index4 = ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion);
            item4 = null;
            matched = composer2.changed(pxValue) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(minMaxValue)) | (index & 112) == 32 | (index & 896) == 256;
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Object item7 = null;
                int index5 = index4;
                Modifier modifier3 = (Modifier) item;
                Function2 block2 = (awaitPointerEventScope, pointerEvent) -> NumberRangeInputWidget.resolveFactorPrimary(pxValue, minMaxValue, doubleVal, doubleVal2, intState2, state4, (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                item = modifier3;
                index4 = index5;
                item4 = item7;
                composer2.updateRememberedValue(block2);
                item5 = block2;
            }
            item = ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default((Modifier) item, index4, (PointerEventPass) item4, (Function2) item5, 2, null);
            int index6 = ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion);
            item4 = null;
            matched = false;
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item8 = null;
                int index7 = index6;
                Modifier modifier4 = (Modifier) item;
                Function2 block3 = (awaitPointerEventScope, pointerEvent) -> NumberRangeInputWidget.resolveUiState(state4, (androidx.compose.ui.input.pointer.AwaitPointerEventScope) awaitPointerEventScope, (androidx.compose.ui.input.pointer.PointerEvent) pointerEvent);
                item = modifier4;
                index6 = index7;
                item4 = item8;
                composer2.updateRememberedValue(block3);
                item5 = block3;
            } else {
                item5 = cachedValue;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeUiReflectBridge.SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default((Modifier) item, index6, (PointerEventPass) item4, (Function2) item5, 2, null), PointerIcon.Companion.getHand(), false, 2);
            item3 = doubleVal;
            item4 = doubleVal2;
            matched = composer2.changed(state) | (index & 112) == 32 | (index & 896) == 256 | composer2.changed(state2);
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Double value = (Double) item4;
                Double value2 = (Double) item3;
                Modifier modifier5 = (Modifier) item;
                PointerInputEventHandler primaryPointerInputHandler = new NumberRangeInputWidget.PrimaryPointerInputHandler(doubleVal, doubleVal2, state, state2);
                item = modifier5;
                item3 = value2;
                item4 = value;
                composer2.updateRememberedValue(primaryPointerInputHandler);
                item5 = primaryPointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item3, item4, (PointerInputEventHandler) item5);
            item3 = doubleVal;
            item4 = doubleVal2;
            matched = composer2.changed(state) | (index & 112) == 32 | (index & 896) == 256 | composer2.changed(state2);
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Double value3 = (Double) item4;
                Double value4 = (Double) item3;
                Modifier modifier6 = (Modifier) item;
                PointerInputEventHandler pointerInputHandler = new NumberRangeInputWidget.PointerInputHandler(doubleVal, doubleVal2, state, state2);
                item = modifier6;
                item3 = value4;
                item4 = value3;
                composer2.updateRememberedValue(pointerInputHandler);
                item5 = pointerInputHandler;
            }
            item2 = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item3, item4, (PointerInputEventHandler) item5);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) item2);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 6;
            boolean matched3 = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            matched3 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(minMaxValue)) | (index & 112) == 32 | (index & 896) == 256 | composer2.changed(color2) | composer2.changed(color) | composer2.changed(color3) | composer2.changed(obj) | composer2.changed(state5);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
                item3 = cachedValue2;
            } else {
                Modifier modifier8 = (Modifier) item;
                final androidx.compose.runtime.State captured1 = (androidx.compose.runtime.State) obj;
                item3 = ((kotlin.jvm.functions.Function1) drawScope -> NumberRangeInputWidget.resolveTarget(minMaxValue, doubleVal, doubleVal2, color2, color, color3, captured1, state5, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item = modifier8;
                Function1 callback3 = (Function1) item3;
                composer2.updateRememberedValue(callback3);
                item3 = callback3;
            }
            CanvasKt.Canvas((Modifier) item, (Function1) item3, composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NumberRangeInputWidget.renderContentAlt(minMaxValue, doubleVal, doubleVal2, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final Function1 getTransformCallback(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    public static final Unit resolveTarget(MinMaxValue minMaxValue, double doubleVal, double doubleVal2, long longVal, long longVal2, long longVal3, androidx.compose.runtime.State state, androidx.compose.runtime.State state2, DrawScope drawScope) {
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, NumberInputWidget.getFACTOR());
        float amount = resolveFactor(minMaxValue.getMin(), doubleVal, doubleVal2);
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val >> 32);
        int index = 0;
        float amount2 = NumberInputWidget.resolveFactor(amount, Float.intBitsToFloat(idx), pxValue);
        amount = resolveFactor(minMaxValue.getMax(), doubleVal, doubleVal2);
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val2 >> 32);
        int index2 = 0;
        float amount3 = NumberInputWidget.resolveFactor(amount, Float.intBitsToFloat(index), pxValue);
        long val3 = ComposeGraphics.drawScopeSize(drawScope);
        index2 = (int) (val3 & 4294967295L);
        int index3 = 0;
        float amount4 = Float.intBitsToFloat(index2) / 2.0F;
        long val4 = ComposeGraphics.drawScopeSize(drawScope);
        long val5 = (long) Float.floatToRawIntBits(amount4);
        long val6 = (long) Float.floatToRawIntBits(amount4);
        ComposeGraphics.drawRoundRect(drawScope, longVal, 0L, val4, ComposeUnits.cornerRadius(val5 << 32 | val6 & 4294967295L), null, 0.0F, null, 0, 242);
        float amount5 = 0.0F;
        long val7 = (long) Float.floatToRawIntBits(amount2);
        val6 = (long) Float.floatToRawIntBits(amount5);
        long val8 = ComposeUnits.offset(val7 << 32 | val6 & 4294967295L);
        float amount6 = amount3 - amount2;
        long val9 = ComposeGraphics.drawScopeSize(drawScope);
        int index4 = 0;
        index3 = (int) (val9 & 4294967295L);
        float amount7 = Float.intBitsToFloat(index3);
        long val10 = (long) Float.floatToRawIntBits(amount6);
        val6 = (long) Float.floatToRawIntBits(amount7);
        val4 = ComposeUnits.sizeRaw(val10 << 32 | val6 & 4294967295L);
        long val11 = (long) Float.floatToRawIntBits(amount4);
        val6 = (long) Float.floatToRawIntBits(amount4);
        ComposeGraphics.drawRoundRect(drawScope, longVal2, val8, val4, ComposeUnits.cornerRadius(val11 << 32 | val6 & 4294967295L), null, 0.0F, null, 0, 240);
        long val12 = ComposeGraphics.drawScopeSize(drawScope);
        index4 = (int) (val12 & 4294967295L);
        int index5 = 0;
        float amount8 = Float.intBitsToFloat(index4);
        long val13 = ComposeGraphics.drawScopeSize(drawScope);
        int index6 = 0;
        index5 = (int) (val13 & 4294967295L);
        float amount9 = Float.intBitsToFloat(index5) / 2.0F;
        long val14 = (long) Float.floatToRawIntBits(amount2);
        val6 = (long) Float.floatToRawIntBits(amount9);
        ComposeGraphics.drawCircle(drawScope, longVal3, amount8, ComposeUnits.offset(val14 << 32 | val6 & 4294967295L), 0.0F, null, null, 0, 120);
        if (getFactor(state) > 0.0F) {
            long color = ComposeGraphics.colorWithAlpha(longVal2, 0.4F * getFactor(state));
            long val15 = ComposeGraphics.drawScopeSize(drawScope);
            index6 = (int) (val15 & 4294967295L);
            int index7 = 0;
            float amount10 = Float.intBitsToFloat(index6) * (1.0F + 0.5F * getFactor(state));
            long val16 = ComposeGraphics.drawScopeSize(drawScope);
            index7 = (int) (val16 & 4294967295L);
            float amount11 = Float.intBitsToFloat(index7) / 2.0F;
            long val17 = (long) Float.floatToRawIntBits(amount2);
            val6 = (long) Float.floatToRawIntBits(amount11);
            ComposeGraphics.drawCircle(drawScope, color, amount10, ComposeUnits.offset(val17 << 32 | val6 & 4294967295L), 0.0F, null, null, 0, 120);
        }
        if (amount2 != amount3) {
            long val18 = ComposeGraphics.drawScopeSize(drawScope);
            index6 = (int) (val18 & 4294967295L);
            int index8 = 0;
            float amount12 = Float.intBitsToFloat(index6);
            long val19 = ComposeGraphics.drawScopeSize(drawScope);
            int index9 = 0;
            index8 = (int) (val19 & 4294967295L);
            float amount13 = Float.intBitsToFloat(index8) / 2.0F;
            long val20 = (long) Float.floatToRawIntBits(amount3);
            val6 = (long) Float.floatToRawIntBits(amount13);
            ComposeGraphics.drawCircle(drawScope, longVal3, amount12, ComposeUnits.offset(val20 << 32 | val6 & 4294967295L), 0.0F, null, null, 0, 120);
            if (getFactorPrimary(state2) > 0.0F) {
                long color2 = ComposeGraphics.colorWithAlpha(longVal2, 0.4F * getFactorPrimary(state2));
                long val21 = ComposeGraphics.drawScopeSize(drawScope);
                index9 = (int) (val21 & 4294967295L);
                int index10 = 0;
                float amount14 = Float.intBitsToFloat(index9) * (1.0F + 0.5F * getFactorPrimary(state2));
                long val22 = ComposeGraphics.drawScopeSize(drawScope);
                index10 = (int) (val22 & 4294967295L);
                float amount15 = Float.intBitsToFloat(index10) / 2.0F;
                long val23 = (long) Float.floatToRawIntBits(amount3);
                val6 = (long) Float.floatToRawIntBits(amount15);
                ComposeGraphics.drawCircle(drawScope, color2, amount14, ComposeUnits.offset(val23 << 32 | val6 & 4294967295L), 0.0F, null, null, 0, 120);
            }
        }
        return Unit.INSTANCE;
    }

    public static final double resolveDistancePrimary(float floatVal, int idx, float floatVal2, double doubleVal, double doubleVal2) {
        return resolveDistanceAlt(floatVal, idx, floatVal2, doubleVal, doubleVal2);
    }

    private static final float resolveFactor(double doubleVal, double doubleVal2, double doubleVal3) {
        return doubleVal2 == doubleVal3 ? 0.0F : RangesKt.coerceIn((float) ((doubleVal - doubleVal2) / (doubleVal3 - doubleVal2)), 0.0F, 1.0F);
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final boolean isFactorPrimary(float floatVal, int idx, float floatVal2, MinMaxValue minMaxValue, double doubleVal, double doubleVal2) {
        float amount = NumberInputWidget.resolveFactor(resolveFactor(minMaxValue.getMin(), doubleVal, doubleVal2), (float) idx, floatVal2);
        float amount2 = NumberInputWidget.resolveFactor(resolveFactor(minMaxValue.getMax(), doubleVal, doubleVal2), (float) idx, floatVal2);
        return amount == amount2 ? floatVal <= amount : Math.abs(floatVal - amount) <= Math.abs(floatVal - amount2);
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiState(state, str);
    }

    private static final MinMaxValue getStateHolder(androidx.compose.runtime.State state) {
        return (MinMaxValue) state.getValue();
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final Boolean resolveActive(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final void renderSection(NumberRangeSettingDescriptor numberRangeSettingDescriptor, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(339800865);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(numberRangeSettingDescriptor) : composer2.changedInstance(numberRangeSettingDescriptor)) ? 4 : 2);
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
            androidx.compose.runtime.State state = numberRangeSettingDescriptor.observeAsState(composer2, NumberRangeSettingDescriptor.STABILITY_FLAGS | 14 & index);
            double value = numberRangeSettingDescriptor.getNumber().doubleValue();
            double value2 = numberRangeSettingDescriptor.getPrimaryNumber().doubleValue();
            short mask = 310;
            byte sizeDp = 0;
            Modifier modifier2 = ComposeLayout.width(modifier, ComposeUnits.dp((float) mask));
            sizeDp = 10;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask2 = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            double min = getStateHolderPrimary(state).getMin();
            int count = numberRangeSettingDescriptor.getCount();
            ClosedFloatingPointRange closedFloatingPointRange = RangesKt.rangeTo(value, getStateHolderPrimary(state).getMax());
            boolean flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(numberRangeSettingDescriptor)) | composer2.changed(state);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                ClosedFloatingPointRange closedFloatingPointRange2 = closedFloatingPointRange;
                int index2 = count;
                double value3 = min;
                Function1 callback = number -> NumberRangeInputWidget.resolveNumberRangeSettingDescriptor(numberRangeSettingDescriptor, state, KotlinReflectBridge.unboxDouble(number));
                min = value3;
                count = index2;
                closedFloatingPointRange = closedFloatingPointRange2;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            renderSection(min, count, closedFloatingPointRange, (Function1) item, composer2, 0);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 20;
            flag = false;
            Modifier modifier5 = ComposeLayout.height(modifier4, ComposeUnits.dp((float) sizeDp3));
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            MinMaxValue stateHolderPrimary = getStateHolderPrimary(state);
            double value4 = value;
            double value5 = value2;
            boolean matched2 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(numberRangeSettingDescriptor);
            Object cachedValue = composer2.rememberedValue();
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                MinMaxValue minMaxValue = stateHolderPrimary;
                kotlin.jvm.functions.Function1 updateValueRef = ((kotlin.jvm.functions.Function1) objVal -> { ((NumberRangeSettingDescriptor) numberRangeSettingDescriptor).updateValue(((MinMaxValue) objVal)); return kotlin.Unit.INSTANCE; });
                stateHolderPrimary = minMaxValue;
                value4 = value;
                value5 = value2;
                composer2.updateRememberedValue(updateValueRef);
                item = updateValueRef;
            }
            renderSectionAlt(stateHolderPrimary, value4, value5, (Function1) item, composer2, MinMaxValue.COMPOSE_STABILITY);
            composer2.endNode();
            min = getStateHolderPrimary(state).getMax();
            count = numberRangeSettingDescriptor.getCount();
            closedFloatingPointRange = RangesKt.rangeTo(getStateHolderPrimary(state).getMin(), value2);
            flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(numberRangeSettingDescriptor)) | composer2.changed(state);
            matched = false;
            item = ComposeStateUtils.remember(composer2, flag, () -> (Function1) (number -> NumberRangeInputWidget.resolveNumberRangeSettingDescriptorPrimary(numberRangeSettingDescriptor, state, KotlinReflectBridge.unboxDouble(number))));
            renderSection(min, count, closedFloatingPointRange, (Function1) item, composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NumberRangeInputWidget.renderContent(numberRangeSettingDescriptor, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveCounterState(MutableIntState intState, IntSize intSize) {
        long val = ComposeUnits.intSizeUnbox(intSize);
        resetCounterState(intState, (int) (val >> 32));
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContent(NumberRangeSettingDescriptor numberRangeSettingDescriptor, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(numberRangeSettingDescriptor, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveValueRange(ClosedFloatingPointRange closedFloatingPointRange, MutableState state, Function1 callback, int idx, String str) {
        resetUiState(state, str);
        Double value = NebulaRuntime.resolveValue(str);
        if (value != null) {
            Double value2 = value;
            double value3 = value2.doubleValue();
            value = closedFloatingPointRange.contains(value3) ? value2 : null;
            if (value != null) {
                value3 = value.doubleValue();
                callback.invoke(NebulaRuntime.computeDistance(value3, idx));
            }
        }
        return Unit.INSTANCE;
    }

    private static final void resetUiStateExtra(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit resolveNumberRangeSettingDescriptorPrimary(NumberRangeSettingDescriptor numberRangeSettingDescriptor, androidx.compose.runtime.State state, double doubleVal) {
        numberRangeSettingDescriptor.updateValue(MinMaxValue.copyWithDefaults(getStateHolderPrimary(state), 0.0, doubleVal, 1, null));
        return Unit.INSTANCE;
    }

    private static final MinMaxValue getStateHolderPrimary(androidx.compose.runtime.State state) {
        return (MinMaxValue) state.getValue();
    }

    private static final float getFactorPrimary(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final class Holder implements Function1 {

        public final FocusManager focusManager;

        public final Boolean resolveActive(Object obj) {
            boolean flag;
            if (ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.Enter) && ComposeUiReflectBridge.KeyEventType_equals_impl0(ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj), ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion))) {
                ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
                flag = true;
            } else {
                flag = false;
            }
            return flag;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }

        public Holder(FocusManager focusManager2) {
            this.focusManager = focusManager2;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final double distance;

        public final int count;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!NumberRangeInputWidget.isUiStatePrimary(this.uiState)) {
                        NumberRangeInputWidget.processUiState(this.primaryUiState, NebulaRuntime.computeText(NebulaRuntime.computeDistance(this.distance, this.count)));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((NumberRangeInputWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(double distance2, int count2, MutableState uiState2, MutableState primaryUiState2, Continuation continuation) {
            super(2, continuation);
            this.distance = distance2;
            this.count = count2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new NumberRangeInputWidget.AsyncTask(this.distance, this.count, this.uiState, this.primaryUiState, continuation);
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final double distance;

        public final double primaryDistance;

        public final androidx.compose.runtime.State stateHolder;

        public final androidx.compose.runtime.State primaryStateHolder;

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            BooleanRef booleanRef = new BooleanRef();
            booleanRef.element = true;
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(pointerInputScope, ((kotlin.jvm.functions.Function1) offset -> NumberRangeInputWidget.PointerInputHandler.resolveBooleanRef(booleanRef, pointerInputScope, this.distance, this.primaryDistance, this.stateHolder, (androidx.compose.ui.geometry.Offset) offset)), null, null, ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> NumberRangeInputWidget.PointerInputHandler.resolvePointerInputScope(pointerInputScope, this.distance, this.primaryDistance, booleanRef, this.primaryStateHolder, this.stateHolder, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation, 6, null);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public PointerInputHandler(double distance2, double primaryDistance2, androidx.compose.runtime.State stateHolder2, androidx.compose.runtime.State primaryStateHolder2) {
            this.distance = distance2;
            this.primaryDistance = primaryDistance2;
            this.stateHolder = stateHolder2;
            this.primaryStateHolder = primaryStateHolder2;
        }

        public static final Unit resolveBooleanRef(BooleanRef booleanRef, PointerInputScope pointerInputScope, double doubleVal, double doubleVal2, androidx.compose.runtime.State state, Offset offset) {
            long val = ComposeUnits.offsetUnbox(offset);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            booleanRef.element = NumberRangeInputWidget.isFactor(amount, (int) (val >> 32), ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, NumberInputWidget.getFACTOR()), NumberRangeInputWidget.resolveStateHolder(state), doubleVal, doubleVal2);
            return Unit.INSTANCE;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, double doubleVal, double doubleVal2, BooleanRef booleanRef, androidx.compose.runtime.State state, androidx.compose.runtime.State state2, PointerInputChange pointerInputChange, Offset offset) {
            long val = ComposeInteraction.pointerPosition(pointerInputChange);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            double value = NumberRangeInputWidget.resolveDistancePrimary(amount, (int) (val >> 32), ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, NumberInputWidget.getFACTOR()), doubleVal, doubleVal2);
            NumberRangeInputWidget.resolveTransformCallback(state).invoke(booleanRef.element ? MinMaxValue.copyWithDefaults(NumberRangeInputWidget.resolveStateHolder(state2), RangesKt.coerceAtMost(value, NumberRangeInputWidget.resolveStateHolder(state2).getMax()), 0.0, 2, null) : MinMaxValue.copyWithDefaults(NumberRangeInputWidget.resolveStateHolder(state2), 0.0, RangesKt.coerceAtLeast(value, NumberRangeInputWidget.resolveStateHolder(state2).getMin()), 1, null));
            return Unit.INSTANCE;
        }
    }


    public static final class PrimaryPointerInputHandler implements PointerInputEventHandler {

        public final double distance;

        public final double primaryDistance;

        public final androidx.compose.runtime.State stateHolder;

        public final androidx.compose.runtime.State primaryStateHolder;

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, double doubleVal, double doubleVal2, androidx.compose.runtime.State state, androidx.compose.runtime.State state2, Offset offset) {
            float amount = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, NumberInputWidget.getFACTOR());
            long val = ComposeUnits.offsetUnbox(offset);
            int idx = (int) (val >> 32);
            float amount2 = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            boolean isFactor = NumberRangeInputWidget.isFactor(amount2, (int) (val >> 32), amount, NumberRangeInputWidget.resolveStateHolder(state), doubleVal, doubleVal2);
            long val2 = ComposeUnits.offsetUnbox(offset);
            int index = (int) (val2 >> 32);
            amount2 = Float.intBitsToFloat(index);
            long val3 = ComposeInteraction.pointerScopeSize(pointerInputScope);
            double value = NumberRangeInputWidget.resolveDistancePrimary(amount2, (int) (val3 >> 32), amount, doubleVal, doubleVal2);
            NumberRangeInputWidget.resolveTransformCallback(state2).invoke(isFactor ? MinMaxValue.copyWithDefaults(NumberRangeInputWidget.resolveStateHolder(state), RangesKt.coerceAtMost(value, NumberRangeInputWidget.resolveStateHolder(state).getMax()), 0.0, 2, null) : MinMaxValue.copyWithDefaults(NumberRangeInputWidget.resolveStateHolder(state), 0.0, RangesKt.coerceAtLeast(value, NumberRangeInputWidget.resolveStateHolder(state).getMin()), 1, null));
            return Unit.INSTANCE;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> NumberRangeInputWidget.PrimaryPointerInputHandler.resolvePointerInputScope(pointerInputScope, this.distance, this.primaryDistance, this.stateHolder, this.primaryStateHolder, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public PrimaryPointerInputHandler(double distance2, double primaryDistance2, androidx.compose.runtime.State stateHolder2, androidx.compose.runtime.State primaryStateHolder2) {
            this.distance = distance2;
            this.primaryDistance = primaryDistance2;
            this.stateHolder = stateHolder2;
            this.primaryStateHolder = primaryStateHolder2;
        }
    }
}
