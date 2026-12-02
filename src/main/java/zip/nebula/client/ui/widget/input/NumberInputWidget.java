package zip.nebula.client.ui.widget.input;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Locale;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.input.picker.NumberSliderTrackUi;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NumberInputWidget {

    public static final float FACTOR = ComposeUnits.dp(6.0F);

    private NumberInputWidget() {
    }

    public static float getFACTOR() {
        return FACTOR;
    }

    public static float resolveFactor(float fraction, float totalWidth, float edgePadding) {
        return edgePadding + RangesKt.coerceAtLeast(totalWidth - 2.0F * edgePadding, 0.0F) * fraction;
    }

    public static float resolveFactorPrimary(float pointerX, float totalWidth, float edgePadding) {
        float usableWidth = totalWidth - 2.0F * edgePadding;
        return usableWidth <= 0.0F ? 0.0F : RangesKt.coerceIn((pointerX - edgePadding) / usableWidth, 0.0F, 1.0F);
    }

    public static String formatDisplayValue(double value, int decimals, DurationUnit durationUnit, boolean focused) {
        double rounded = NebulaRuntime.computeDistance(value, decimals);
        if (durationUnit != null) {
            return KotlinStdlib.durationToString(DurationKt.toDuration(rounded, durationUnit));
        }
        return focused ? NebulaRuntime.resolveText(rounded) : NebulaRuntime.computeText(rounded);
    }

    private static Double parseInputValue(String text, DurationUnit durationUnit) {
        if (durationUnit == null) {
            return NebulaRuntime.resolveValue(text);
        }
        String normalized = StringsKt.trim(text).toString().toLowerCase(Locale.ROOT);
        Duration duration = KotlinReflectBridge.Duration$Companion_parseOrNull_FghU774(Duration.Companion, normalized);
        if (duration != null) {
            return KotlinStdlib.durationToDouble(KotlinStdlib.durationUnbox(duration), durationUnit);
        }
        return StringsKt.toDoubleOrNull(StringsKt.trim(text).toString());
    }

    public static void renderSection(
        DurationSettingDescriptor durationSettingDescriptor,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-103062006);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean descChanged = (idx & 8) == 0
                ? composer2.changed(durationSettingDescriptor)
                : composer2.changedInstance(durationSettingDescriptor);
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
            State state = durationSettingDescriptor.observeAsState(
                composer2, DurationSettingDescriptor.STABILITY_FLAGS | 14 & index
            );
            double currentValue = ((Number) state.getValue()).doubleValue();
            double minValue = durationSettingDescriptor.getNumber().doubleValue();
            double maxValue = durationSettingDescriptor.getPrimaryNumber().doubleValue();
            int decimals = durationSettingDescriptor.getCount();
            DurationUnit durationUnit = durationSettingDescriptor.getDurationUnit();
            boolean descInstanceChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changedInstance(durationSettingDescriptor));
            Function1 onUpdate = (Function1) ComposeStateUtils.remember(
                composer2,
                descInstanceChanged,
                () -> (Function1) (obj -> {
                    durationSettingDescriptor.updateValue((Number) obj);
                    return Unit.INSTANCE;
                })
            );
            renderSection(
                currentValue, minValue, maxValue, decimals, durationUnit,
                onUpdate, modifier, composer2, 3670016 & index << 15, 0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    durationSettingDescriptor, capturedMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static void renderSection(
        double value,
        double minValue,
        double maxValue,
        int decimals,
        DurationUnit durationUnit,
        Function1 callback,
        Modifier modifier,
        Composer composer2,
        int primaryChanged,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(507051581);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer2.changed(value) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(minValue) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(maxValue) ? 256 : 128;
        }
        if ((primaryChanged & 3072) == 0) {
            index |= composer2.changed(decimals) ? 2048 : 1024;
        }
        if ((primaryChanged & 24576) == 0) {
            int unitOrdinal = durationUnit == null ? -1 : durationUnit.ordinal();
            index |= composer2.changed(unitOrdinal) ? 16384 : 8192;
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
            FocusManager focusManager = (FocusManager) composer2.consume(localFocusManager);
            State callbackState = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 15);

            Object cachedText = composer2.rememberedValue();
            if (cachedText == Composer.Companion.getEmpty()) {
                cachedText = ComposeStateUtils.mutableStateOf(formatDisplayValue(value, decimals, durationUnit, false));
                composer2.updateRememberedValue(cachedText);
            }
            MutableState textState = (MutableState) cachedText;

            Object cachedFocused = composer2.rememberedValue();
            if (cachedFocused == Composer.Companion.getEmpty()) {
                cachedFocused = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(cachedFocused);
            }
            MutableState focusedState = (MutableState) cachedFocused;

            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, () -> InteractionSourceKt.MutableInteractionSource()
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long targetBorderColor;
            if ((Boolean) focusedState.getValue()) {
                composer2.startReplaceGroup(1945296938);
                targetBorderColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if ((Boolean) hoveredState.getValue()) {
                composer2.startReplaceGroup(1945299151);
                targetBorderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1945300584);
                composer2.endReplaceGroup();
                targetBorderColor = ComposeGraphics.colorTransparent();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBorderColor, null, "NumberTextBorder", null, composer2, 384, 10
            );

            boolean syncDepsChanged = (index & 14) == 4 | (index & 7168) == 2048 | (index & 57344) == 16384;
            Object cachedSyncEffect = composer2.rememberedValue();
            if (syncDepsChanged || cachedSyncEffect == Composer.Companion.getEmpty()) {
                cachedSyncEffect = new ValueSyncEffect(value, decimals, durationUnit, focusedState, textState, null);
                composer2.updateRememberedValue(cachedSyncEffect);
            }
            EffectsKt.LaunchedEffect(value, (Function2) cachedSyncEffect, composer2, 14 & index);

            Modifier rowMod = ComposeLayout.width(modifier, ComposeUnits.dp(220.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier sliderBoxMod = ComposeLayout.height(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), ComposeUnits.dp(20.0F)
            );
            MeasurePolicy centerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, centerBoxPolicy, sliderBoxMod);
            boolean sliderCbChanged = (index & 7168) == 2048
                | composer2.changed(callbackState)
                | (index & 57344) == 16384;
            Object cachedSliderCb = composer2.rememberedValue();
            if (sliderCbChanged || cachedSliderCb == Composer.Companion.getEmpty()) {
                Function1 sliderCb = num -> {
                    double nextVal = NebulaRuntime.computeDistance(
                        (double) KotlinReflectBridge.unboxFloat(num), decimals
                    );
                    ((Function1) callbackState.getValue()).invoke(nextVal);
                    textState.setValue(formatDisplayValue(nextVal, decimals, durationUnit, false));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(sliderCb);
                cachedSliderCb = sliderCb;
            }
            NumberSliderTrackUi.renderSliderTrack(
                (float) value, (float) minValue, (float) maxValue, (Function1) cachedSliderCb, composer2, 0
            );
            composer2.endNode();

            float boxWidthDp = durationUnit != null ? ComposeUnits.dp(72.0F) : ComposeUnits.dp(60.0F);
            Modifier textBoxMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.hoverable(
                    ComposeGraphics.border(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.height(ComposeLayout.width(Modifier.Companion, boxWidthDp), ComposeUnits.dp(28.0F)),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))
                            ),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                            null, 2
                        ),
                        ComposeUnits.dp(1.0F),
                        ComposeGraphics.colorUnbox((Color) borderColorState.getValue()),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))
                    ),
                    interactionSource, false, 2
                ),
                ComposeUnits.dp(4.0F), 0.0F, 2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), textBoxMod
            );

            String currentText = (String) textState.getValue();
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                TextUnitKt.getSp(12),
                null, null, null, null, null, 0L, null, null, null, 0L, null, null, null,
                ComposeGraphics.textAlignCenter(),
                0, 0L, null, null, null, 0, 0, null, 16744444, null
            );
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(
                KeyboardOptions.class,
                "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                0, null,
                ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion),
                0, null, null, null, 123, null
            );
            Brush cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ThemeColors.INSTANCE.primary(composer2, 6), null
            );

            Modifier fieldMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean fmChanged = composer2.changedInstance(focusManager);
            Object cachedKeyHandler = composer2.rememberedValue();
            if (fmChanged || cachedKeyHandler == Composer.Companion.getEmpty()) {
                cachedKeyHandler = new EnterClearFocusHandler(focusManager);
                composer2.updateRememberedValue(cachedKeyHandler);
            }
            fieldMod = KeyInputModifierKt.onKeyEvent(fieldMod, (Function1) cachedKeyHandler);

            boolean focusDepsChanged = (index & 14) == 4 | (index & 7168) == 2048 | (index & 57344) == 16384;
            Object cachedFocusCb = composer2.rememberedValue();
            if (focusDepsChanged || cachedFocusCb == Composer.Companion.getEmpty()) {
                Function1 focusCb = focusState -> {
                    boolean focused = ((FocusState) focusState).isFocused();
                    focusedState.setValue(focused);
                    textState.setValue(formatDisplayValue(value, decimals, durationUnit, focused));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(focusCb);
                cachedFocusCb = focusCb;
            }
            Modifier focusedFieldMod = FocusChangedModifierKt.onFocusChanged(fieldMod, (Function1) cachedFocusCb);

            boolean inputDepsChanged = (index & 57344) == 16384
                | (index & 112) == 32
                | (index & 896) == 256
                | composer2.changed(callbackState)
                | (index & 7168) == 2048;
            Object cachedInputCb = composer2.rememberedValue();
            if (inputDepsChanged || cachedInputCb == Composer.Companion.getEmpty()) {
                Function1 inputCb = str -> {
                    String raw = (String) str;
                    textState.setValue(raw);
                    focusedState.setValue(true);
                    Double parsed = parseInputValue(raw, durationUnit);
                    if (parsed != null && parsed >= minValue && parsed <= maxValue) {
                        ((Function1) callbackState.getValue()).invoke(NebulaRuntime.computeDistance(parsed, decimals));
                    }
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(inputCb);
                cachedInputCb = inputCb;
            }
            BasicTextFieldKt.BasicTextField(
                currentText, (Function1) cachedInputCb, focusedFieldMod,
                false, false, textStyle, keyboardOptions, null, true, 0, 0, null, null,
                interactionSource, cursorBrush, null, composer2, 102236160, 3072, 40600
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    value, minValue, maxValue, decimals, durationUnit, callback, capturedMod,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class EnterClearFocusHandler implements Function1 {

        private final FocusManager focusManager;

        public EnterClearFocusHandler(FocusManager focusManager) {
            this.focusManager = focusManager;
        }

        @Override
        public Object invoke(Object obj) {
            Object unboxed = ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj);
            boolean isEnter = ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(unboxed), ComposeKeys.Enter);
            boolean isDown = ComposeUiReflectBridge.KeyEventType_equals_impl0(
                ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(unboxed),
                ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion)
            );
            if (isEnter && isDown) {
                ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }
    }

    public static final class ValueSyncEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final double value;
        public final int decimals;
        public final DurationUnit durationUnit;
        public final MutableState focusedState;
        public final MutableState textState;

        public ValueSyncEffect(
            double value,
            int decimals,
            DurationUnit durationUnit,
            MutableState focusedState,
            MutableState textState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.value = value;
            this.decimals = decimals;
            this.durationUnit = durationUnit;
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
                this.textState.setValue(formatDisplayValue(this.value, this.decimals, this.durationUnit, false));
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ValueSyncEffect(
                this.value, this.decimals, this.durationUnit, this.focusedState, this.textState, continuation
            );
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ValueSyncEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
