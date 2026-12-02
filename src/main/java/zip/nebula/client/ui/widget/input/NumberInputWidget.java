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
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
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
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Locale;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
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
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
public final class NumberInputWidget {

    public static final float FACTOR;

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final Number getNumber(androidx.compose.runtime.State state) {
        return (Number) state.getValue();
    }

    public static final Unit resolveDistance(double doubleVal, int idx, DurationUnit durationUnit, MutableState state, MutableState state2, FocusState focusState) {
        if (focusState.isFocused()) {
            resetUiStateAlt(state, true);
            resetUiState(state2, resolveText(doubleVal, idx, durationUnit, true));
        } else {
            resetUiStateAlt(state, false);
            resetUiState(state2, resolveText(doubleVal, idx, durationUnit, false));
        }
        return Unit.INSTANCE;
    }

    public static final float resolveFactor(float floatVal, float floatVal2, float floatVal3) {
        return floatVal3 + RangesKt.coerceAtLeast(floatVal2 - (float) 2 * floatVal3, 0.0F) * floatVal;
    }

    private static final void renderSection(float floatVal, float floatVal2, float floatVal3, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(148584438);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(floatVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal3) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            float amount = RangesKt.coerceIn((floatVal - floatVal2) / (floatVal3 - floatVal2), 0.0F, 1.0F);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long color2 = ThemeColors.INSTANCE.progressTrack(composer2, 6);
            long color3 = ThemeColors.INSTANCE.onPrimary(composer2, 6);
            byte sizeDp = 0;
            Object obj = composer2.rememberedValue();
            boolean flag = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = AnimateAsStateKt.animateFloatAsState(isStateHolderPrimary(state) ? 1.0F : 0.0F, ComposeInteraction.tween(180, 0, null, 6), 0.0F, null, null, composer2, 48, 28);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 20;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.hoverable(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp)), mutableInteractionSource2, false, 2), PointerIcon.Companion.getHand(), false, 2);
            Object unit = Unit.INSTANCE;
            boolean matched = (index & 112) == 32 | (index & 896) == 256 | (index & 7168) == 2048;
            flag = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item2;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Unit unit2 = ((Unit) unit);
                Modifier modifier = (Modifier) item;
                PointerInputEventHandler primaryPointerInputHandler = new NumberInputWidget.PrimaryPointerInputHandler(floatVal2, floatVal3, callback);
                item = modifier;
                unit = unit2;
                composer2.updateRememberedValue(primaryPointerInputHandler);
                item2 = primaryPointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, unit, (PointerInputEventHandler) item2);
            unit = Unit.INSTANCE;
            boolean matched2 = (index & 112) == 32 | (index & 896) == 256 | (index & 7168) == 2048;
            flag = false;
            cachedValue = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Unit unit3 = ((Unit) unit);
                Modifier modifier2 = (Modifier) item;
                PointerInputEventHandler pointerInputHandler = new NumberInputWidget.PointerInputHandler(floatVal2, floatVal3, callback);
                item = modifier2;
                unit = unit3;
                composer2.updateRememberedValue(pointerInputHandler);
                item2 = pointerInputHandler;
            }
            Modifier modifier3 = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, unit, (PointerInputEventHandler) item2);
            obj = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) obj, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 6;
            boolean matched3 = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            matched3 = composer2.changed(color2) | composer2.changed(color) | composer2.changed(amount) | composer2.changed(color3) | composer2.changed(state2);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
                unit = cachedValue2;
            } else {
                Modifier modifier5 = (Modifier) item;
                Function1 callback2 = drawScope -> NumberInputWidget.resolveTimestamp(color2, color, amount, color3, state2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope);
                item = modifier5;
                Object callback3 = callback2;
                composer2.updateRememberedValue(callback3);
                unit = ((callback3));
            }
            CanvasKt.Canvas((Modifier) item, (kotlin.jvm.functions.Function1)(unit), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NumberInputWidget.renderContent(floatVal, floatVal2, floatVal3, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(double doubleVal, double doubleVal2, double doubleVal3, int idx, DurationUnit durationUnit, Function1 callback, Modifier modifier, int index, int offset, Composer composer, int changed) {
        renderSection(doubleVal, doubleVal2, doubleVal3, idx, durationUnit, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final boolean isUiState(MutableState state) {
        return isUiStatePrimary(state);
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final String resolveText(double doubleVal, int idx, DurationUnit durationUnit, boolean flag) {
        double value = NebulaRuntime.computeDistance(doubleVal, idx);
        return durationUnit != null ? KotlinStdlib.durationToString(DurationKt.toDuration(value, durationUnit)) : (flag ? NebulaRuntime.resolveText(value) : NebulaRuntime.computeText(value));
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void renderSection(DurationSettingDescriptor durationSettingDescriptor, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-103062006);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(durationSettingDescriptor) : composer2.changedInstance(durationSettingDescriptor)) ? 4 : 2);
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
            androidx.compose.runtime.State state = durationSettingDescriptor.observeAsState(composer2, DurationSettingDescriptor.STABILITY_FLAGS | 14 & index);
            double value = getNumber(state).doubleValue();
            double value2 = durationSettingDescriptor.getNumber().doubleValue();
            double value3 = durationSettingDescriptor.getPrimaryNumber().doubleValue();
            int count = durationSettingDescriptor.getCount();
            DurationUnit durationUnit = durationSettingDescriptor.getDurationUnit();
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(durationSettingDescriptor);
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> ((kotlin.jvm.functions.Function1) obj -> { ((DurationSettingDescriptor) durationSettingDescriptor).updateValue(((Number) obj)); return kotlin.Unit.INSTANCE; }));
            renderSection(value, value2, value3, count, durationUnit, (Function1) remembered, modifier, composer2, 3670016 & index << 15, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NumberInputWidget.renderContent(durationSettingDescriptor, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final float resolveFactorPrimary(float floatVal, float floatVal2, float floatVal3) {
        float amount = floatVal2 - (float) 2 * floatVal3;
        return amount <= 0.0F ? 0.0F : RangesKt.coerceIn((floatVal - floatVal3) / amount, 0.0F, 1.0F);
    }

    public static final Unit resolveTimestamp(long longVal, long longVal2, float floatVal, long longVal3, androidx.compose.runtime.State state, DrawScope drawScope) {
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val >> 32);
        int index = 0;
        float amount = Float.intBitsToFloat(idx);
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val2 & 4294967295L);
        float amount2 = Float.intBitsToFloat(index);
        float amount3 = amount2 / 2.0F;
        long val3 = (long) Float.floatToRawIntBits(amount);
        long val4 = (long) Float.floatToRawIntBits(amount2);
        long val5 = ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L);
        long val6 = (long) Float.floatToRawIntBits(amount3);
        val4 = (long) Float.floatToRawIntBits(amount3);
        ComposeGraphics.drawRoundRect(drawScope, longVal, 0L, val5, ComposeUnits.cornerRadius(val6 << 32 | val4 & 4294967295L), null, 0.0F, null, 0, 242);
        float amount4 = resolveFactor(floatVal, amount, ComposeGraphics.drawScopeToPx(drawScope, FACTOR));
        long val7 = (long) Float.floatToRawIntBits(amount4);
        val4 = (long) Float.floatToRawIntBits(amount2);
        val5 = ComposeUnits.sizeRaw(val7 << 32 | val4 & 4294967295L);
        long val8 = (long) Float.floatToRawIntBits(amount3);
        val4 = (long) Float.floatToRawIntBits(amount3);
        ComposeGraphics.drawRoundRect(drawScope, longVal2, 0L, val5, ComposeUnits.cornerRadius(val8 << 32 | val4 & 4294967295L), null, 0.0F, null, 0, 242);
        float amount5 = resolveFactor(floatVal, amount, ComposeGraphics.drawScopeToPx(drawScope, FACTOR));
        float amount6 = amount2 / 2.0F;
        long val9 = (long) Float.floatToRawIntBits(amount5);
        long val10 = (long) Float.floatToRawIntBits(amount6);
        ComposeGraphics.drawCircle(drawScope, longVal3, amount2, ComposeUnits.offset(val9 << 32 | val10 & 4294967295L), 0.0F, null, null, 0, 120);
        if (getFactor(state) > 0.0F) {
            long color = ComposeGraphics.colorWithAlpha(longVal2, 0.4F * getFactor(state));
            float amount7 = amount2 * (1.0F + 0.5F * getFactor(state));
            float amount8 = amount2 / 2.0F;
            val9 = (long) Float.floatToRawIntBits(amount5);
            val10 = (long) Float.floatToRawIntBits(amount8);
            ComposeGraphics.drawCircle(drawScope, color, amount7, ComposeUnits.offset(val9 << 32 | val10 & 4294967295L), 0.0F, null, null, 0, 120);
        }
        return Unit.INSTANCE;
    }

    private static final boolean isUiStatePrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final String resolveTextPrimary(double doubleVal, int idx, DurationUnit durationUnit, boolean flag) {
        return resolveText(doubleVal, idx, durationUnit, flag);
    }

    private static final void resetUiStateAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final void renderSection(double doubleVal, double doubleVal2, double doubleVal3, int idx, DurationUnit durationUnit, Function1 callback, Modifier modifier, Composer composer2, int primaryChanged, int defaultFlags) {
        composer2 = composer2.startRestartGroup(507051581);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer2.changed(doubleVal) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(doubleVal2) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(doubleVal3) ? 256 : 128;
        }
        if ((primaryChanged & 3072) == 0) {
            index |= composer2.changed(idx) ? 2048 : 1024;
        }
        if ((primaryChanged & 24576) == 0) {
            index |= composer2.changed(durationUnit == null ? -1 : durationUnit.ordinal()) ? 16384 : 8192;
        }
        if ((primaryChanged & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((primaryChanged & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            androidx.compose.runtime.State state = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 15);
            Object cachedValue = composer2.rememberedValue();
            short mask = 0;
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(resolveText(doubleVal, idx, durationUnit, false));
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = cachedValue;
            }
            MutableState state3 = (MutableState) item;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state4 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state4);
                item = state4;
            } else {
                item = cachedValue2;
            }
            MutableState state5 = (MutableState) item;
            mask = 0;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            obj = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (isUiStatePrimary(state5)) {
                composer2.startReplaceGroup(1945296938);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder((androidx.compose.runtime.State) obj)) {
                composer2.startReplaceGroup(1945299151);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(1945300584);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            cachedValue = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, "NumberTextBorder", null, composer2, 384, 10);
            item = doubleVal;
            sizeDp = (((index & 14) == 4 | (index & 7168) == 2048 | (index & 57344) == 16384) ? (byte) 1 : (byte) 0);
            Object cachedValue3 = composer2.rememberedValue();
            short mask2 = 0;
            Object item2;
            if (((sizeDp) == 0) && cachedValue3 != Composer.Companion.getEmpty()) {
                item2 = cachedValue3;
            } else {
                Double value = (Double) item;
                item2 = new NumberInputWidget.AsyncTask(doubleVal, idx, durationUnit, state5, state3, null);
                item = value;
                Function2 block = (Function2) item2;
                composer2.updateRememberedValue(block);
                item2 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 14 & index);
            mask = 220;
            sizeDp = 0;
            Modifier modifier2 = ComposeLayout.width(modifier, ComposeUnits.dp((float) mask));
            sizeDp = 10;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask2 = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp2 = 20;
            Modifier modifier4 = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp2));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp3 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            int index2 = 112 & sizeDp3 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            float amount = (float) doubleVal;
            float amount2 = (float) doubleVal2;
            float amount3 = (float) doubleVal3;
            boolean matched2 = (index & 7168) == 2048 | composer2.changed(state) | (index & 57344) == 16384;
            Object cachedValue4 = composer2.rememberedValue();
            Object item3;
            if (!matched2 && cachedValue4 != Composer.Companion.getEmpty()) {
                item3 = cachedValue4;
            } else {
                float amount4 = amount3;
                float amount5 = amount2;
                float amount6 = amount;
                Function1 callback2 = number -> NumberInputWidget.resolveCount(idx, durationUnit, state, state3, KotlinReflectBridge.unboxFloat(number));
                amount = amount6;
                amount2 = amount5;
                amount3 = amount4;
                composer2.updateRememberedValue(callback2);
                item3 = callback2;
            }
            renderSection(amount, amount2, amount3, (Function1) item3, composer2, 0);
            composer2.endNode();
            item = Modifier.Companion;
            float amount7;
            if (durationUnit != null) {
                sizeDp2 = 72;
                amount7 = ComposeUnits.dp((float) sizeDp2);
            } else {
                sizeDp2 = 60;
                amount7 = ComposeUnits.dp((float) sizeDp2);
            }
            item = ComposeLayout.width((Modifier) item, amount7);
            sizeDp2 = 28;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 4;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            sizeDp2 = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            long val2 = resolveTimestamp((androidx.compose.runtime.State) cachedValue);
            sizeDp2 = 4;
            item = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, dpSize, val2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2))), mutableInteractionSource2, false, 2);
            sizeDp2 = 4;
            Modifier modifier6 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            Alignment center2 = Alignment.Companion.getCenter();
            sizeDp3 = 48;
            matched = false;
            measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center2, matched);
            index2 = 112 & sizeDp3 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            boxScope = BoxScopeInstance.INSTANCE;
            String text = resolveText(state3);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, ComposeGraphics.textAlignCenter(), 0, 0L, null, null, null, 0, 0, null, 16744444, null);
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(KeyboardOptions.class, "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, null, ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion), 0, null, null, null, 123, null);
            cachedValue4 = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean changed = composer2.changedInstance(focusManager);
            Object cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item2 = cachedValue5;
            } else {
                Modifier modifier7 = (Modifier) item;
                item2 = new NumberInputWidget.Holder(focusManager);
                item = modifier7;
                Function1 callback3 = (Function1) item2;
                composer2.updateRememberedValue(callback3);
                item2 = callback3;
            }
            item = KeyInputModifierKt.onKeyEvent((Modifier) item, (Function1) item2);
            changed = (index & 14) == 4 | (index & 7168) == 2048 | (index & 57344) == 16384;
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item2 = cachedValue5;
            } else {
                Modifier modifier8 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) focusState -> NumberInputWidget.resolveDistance(doubleVal, idx, durationUnit, state5, state3, (androidx.compose.ui.focus.FocusState) focusState));
                item = modifier8;
                Function1 callback4 = (Function1) item2;
                composer2.updateRememberedValue(callback4);
                item2 = callback4;
            }
            Modifier modifier9 = FocusChangedModifierKt.onFocusChanged((Modifier) item, (Function1) item2);
            item = text;
            changed = (index & 57344) == 16384 | (index & 112) == 32 | (index & 896) == 256 | composer2.changed(state) | (index & 7168) == 2048;
            cachedValue5 = composer2.rememberedValue();
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item2 = cachedValue5;
            } else {
                item2 = ((kotlin.jvm.functions.Function1) str -> NumberInputWidget.resolveDurationUnit(durationUnit, doubleVal2, doubleVal3, idx, state3, state5, state, (java.lang.String) str));
                item = text;
                Function1 callback5 = (Function1) item2;
                composer2.updateRememberedValue(callback5);
                item2 = callback5;
            }
            BasicTextFieldKt.BasicTextField((String) item, (Function1) item2, modifier9, false, false, textStyle, keyboardOptions, null, true, 0, 0, null, null, mutableInteractionSource2, (androidx.compose.ui.graphics.Brush) cachedValue4, null, composer2, 102236160, 3072, 40600);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NumberInputWidget.renderContent(doubleVal, doubleVal2, doubleVal3, idx, durationUnit, callback, captured2, primaryChanged, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveCount(int idx, DurationUnit durationUnit, androidx.compose.runtime.State state, MutableState state2, float floatVal) {
        double value = NebulaRuntime.computeDistance((double) floatVal, idx);
        getTransformCallback(state).invoke(value);
        resetUiState(state2, resolveText(value, idx, durationUnit, false));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(float floatVal, float floatVal2, float floatVal3, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(floatVal, floatVal2, floatVal3, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final Double resolveValue(String str, DurationUnit durationUnit) {
        Double value;
        if (durationUnit == null) {
            value = NebulaRuntime.resolveValue(str);
        } else {
            Duration duration = KotlinReflectBridge.Duration$Companion_parseOrNull_FghU774(Duration.Companion, StringsKt.trim(str).toString().toLowerCase(Locale.ROOT));
            value = duration != null ? KotlinStdlib.durationToDouble(KotlinStdlib.durationUnbox(duration), durationUnit) : StringsKt.toDoubleOrNull(StringsKt.trim(str).toString());
        }
        return value;
    }

    static {
        byte byteVal = 6;
        FACTOR = ComposeUnits.dp((float) byteVal);
    }

    private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiState(state, str);
    }

    private static final Function1 getTransformCallback(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    public static final float getFACTOR() {
        return FACTOR;
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit resolveDurationUnit(DurationUnit durationUnit, double doubleVal, double doubleVal2, int idx, MutableState state, MutableState state2, androidx.compose.runtime.State state3, String str) {
        resetUiState(state, str);
        resetUiStateAlt(state2, true);
        Double value = resolveValue(str, durationUnit);
        if (value != null && value >= doubleVal && value <= doubleVal2) {
            getTransformCallback(state3).invoke(NebulaRuntime.computeDistance(value, idx));
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(DurationSettingDescriptor durationSettingDescriptor, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(durationSettingDescriptor, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final float factor;

        public final float primaryFactor;

        public final Function1 transformCallback;

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> NumberInputWidget.PointerInputHandler.resolvePointerInputScope(pointerInputScope, this.factor, this.primaryFactor, this.transformCallback, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation, 7, null);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public PointerInputHandler(float factor2, float primaryFactor2, Function1 transformCallback2) {
            this.factor = factor2;
            this.primaryFactor = primaryFactor2;
            this.transformCallback = transformCallback2;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, float floatVal, float floatVal2, Function1 callback, PointerInputChange pointerInputChange, Offset offset) {
            long val = ComposeInteraction.pointerPosition(pointerInputChange);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            float amount2 = NumberInputWidget.resolveFactorPrimary(amount, (float) ((int) (val >> 32)), ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, NumberInputWidget.getFACTOR()));
            float amount3 = floatVal + (floatVal2 - floatVal) * amount2;
            callback.invoke(amount3);
            return Unit.INSTANCE;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final double distance;

        public final int count;

        public final DurationUnit durationUnit;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((NumberInputWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!NumberInputWidget.isUiState(this.uiState)) {
                        NumberInputWidget.processUiState(this.primaryUiState, NumberInputWidget.resolveTextPrimary(this.distance, this.count, this.durationUnit, false));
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

        public AsyncTask(double distance2, int count2, DurationUnit durationUnit2, MutableState uiState2, MutableState primaryUiState2, Continuation continuation) {
            super(2, continuation);
            this.distance = distance2;
            this.count = count2;
            this.durationUnit = durationUnit2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new NumberInputWidget.AsyncTask(this.distance, this.count, this.durationUnit, this.uiState, this.primaryUiState, continuation);
        }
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

    public static final class PrimaryPointerInputHandler implements PointerInputEventHandler {

        public final float factor;

        public final float primaryFactor;

        public final Function1 transformCallback;

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> NumberInputWidget.PrimaryPointerInputHandler.resolvePointerInputScope(pointerInputScope, this.factor, this.primaryFactor, this.transformCallback, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public PrimaryPointerInputHandler(float factor2, float primaryFactor2, Function1 transformCallback2) {
            this.factor = factor2;
            this.primaryFactor = primaryFactor2;
            this.transformCallback = transformCallback2;
        }

        public static final Unit resolvePointerInputScope(PointerInputScope pointerInputScope, float floatVal, float floatVal2, Function1 callback, Offset offset) {
            long val = ComposeUnits.offsetUnbox(offset);
            int idx = (int) (val >> 32);
            float amount = Float.intBitsToFloat(idx);
            val = ComposeInteraction.pointerScopeSize(pointerInputScope);
            float amount2 = NumberInputWidget.resolveFactorPrimary(amount, (float) ((int) (val >> 32)), ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, NumberInputWidget.getFACTOR()));
            float amount3 = floatVal + (floatVal2 - floatVal) * amount2;
            callback.invoke(amount3);
            return Unit.INSTANCE;
        }
    }
}
