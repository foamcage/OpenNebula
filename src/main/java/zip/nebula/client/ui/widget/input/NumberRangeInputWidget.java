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
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NumberRangeSettingDescriptor;
import zip.nebula.client.ui.widget.input.picker.NumberRangePopupUi;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NumberRangeInputWidget {

    private NumberRangeInputWidget() {
    }

    public static void renderSection(
        NumberRangeSettingDescriptor numberRangeSettingDescriptor,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(339800865);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean descChanged = (idx & 8) == 0
                ? composer2.changed(numberRangeSettingDescriptor)
                : composer2.changedInstance(numberRangeSettingDescriptor);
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
            State rangeState = numberRangeSettingDescriptor.observeAsState(
                composer2, NumberRangeSettingDescriptor.STABILITY_FLAGS | 14 & index
            );
            double minBound = numberRangeSettingDescriptor.getNumber().doubleValue();
            double maxBound = numberRangeSettingDescriptor.getPrimaryNumber().doubleValue();

            Modifier rowMod = ComposeLayout.width(modifier, ComposeUnits.dp(310.0F));
            Arrangement.Horizontal spaced = ComposeLayout.spacedBy(ComposeUnits.dp(10.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                spaced, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            MinMaxValue currentRange = (MinMaxValue) rangeState.getValue();
            int decimals = numberRangeSettingDescriptor.getCount();
            ClosedFloatingPointRange minAllowedRange = RangesKt.rangeTo(minBound, currentRange.getMax());
            boolean descChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changedInstance(numberRangeSettingDescriptor));
            boolean boundCbDepsChanged = descChanged | composer2.changed(rangeState);

            Object cachedMinCb = composer2.rememberedValue();
            if (boundCbDepsChanged || cachedMinCb == Composer.Companion.getEmpty()) {
                Function1 minCb = num -> {
                    double nextMin = KotlinReflectBridge.unboxDouble(num);
                    numberRangeSettingDescriptor.updateValue(
                        MinMaxValue.copyWithDefaults((MinMaxValue) rangeState.getValue(), nextMin, 0.0, 2, null)
                    );
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(minCb);
                cachedMinCb = minCb;
            }
            renderRangeNumberField(currentRange.getMin(), decimals, minAllowedRange, (Function1) cachedMinCb, composer2, 0);

            Modifier trackBoxMod = ComposeLayout.height(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), ComposeUnits.dp(20.0F)
            );
            MeasurePolicy centerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, centerBoxPolicy, trackBoxMod);

            Object cachedRangeUpdateCb = composer2.rememberedValue();
            if (descChanged || cachedRangeUpdateCb == Composer.Companion.getEmpty()) {
                Function1 rangeUpdateCb = objVal -> {
                    numberRangeSettingDescriptor.updateValue((MinMaxValue) objVal);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(rangeUpdateCb);
                cachedRangeUpdateCb = rangeUpdateCb;
            }
            NumberRangePopupUi.renderRangeTrack(
                (MinMaxValue) rangeState.getValue(),
                minBound,
                maxBound,
                (Function1) cachedRangeUpdateCb,
                composer2,
                MinMaxValue.COMPOSE_STABILITY
            );
            composer2.endNode();

            MinMaxValue postTrackRange = (MinMaxValue) rangeState.getValue();
            ClosedFloatingPointRange maxAllowedRange = RangesKt.rangeTo(postTrackRange.getMin(), maxBound);
            Function1 maxCb = (Function1) ComposeStateUtils.remember(
                composer2,
                boundCbDepsChanged,
                () -> (Function1) (num -> {
                    double nextMax = KotlinReflectBridge.unboxDouble(num);
                    numberRangeSettingDescriptor.updateValue(
                        MinMaxValue.copyWithDefaults((MinMaxValue) rangeState.getValue(), 0.0, nextMax, 1, null)
                    );
                    return Unit.INSTANCE;
                })
            );
            renderRangeNumberField(
                postTrackRange.getMax(), numberRangeSettingDescriptor.getCount(), maxAllowedRange, maxCb, composer2, 0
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
                    numberRangeSettingDescriptor, capturedMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static void renderRangeNumberField(
        double value,
        int decimals,
        ClosedFloatingPointRange allowedRange,
        Function1 callback,
        Composer composer2,
        int primaryChanged
    ) {
        composer2 = composer2.startRestartGroup(-611543554);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer2.changed(value) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(decimals) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(allowedRange) ? 256 : 128;
        }
        if ((primaryChanged & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            FocusManager focusManager = (FocusManager) composer2.consume(localFocusManager);

            Object cachedText = composer2.rememberedValue();
            if (cachedText == Composer.Companion.getEmpty()) {
                cachedText = ComposeStateUtils.mutableStateOf(
                    NebulaRuntime.computeText(NebulaRuntime.computeDistance(value, decimals))
                );
                composer2.updateRememberedValue(cachedText);
            }
            MutableState textState = (MutableState) cachedText;

            Object cachedFocused = composer2.rememberedValue();
            if (cachedFocused == Composer.Companion.getEmpty()) {
                cachedFocused = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(cachedFocused);
            }
            MutableState focusedState = (MutableState) cachedFocused;

            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);

            long borderTargetColor;
            if ((Boolean) focusedState.getValue()) {
                composer2.startReplaceGroup(717182603);
                borderTargetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if ((Boolean) hoveredState.getValue()) {
                composer2.startReplaceGroup(717184688);
                borderTargetColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(717186121);
                composer2.endReplaceGroup();
                borderTargetColor = ComposeGraphics.colorTransparent();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTargetColor, null, "MinMaxTextBorder", null, composer2, 384, 10
            );

            boolean syncDepsChanged = (index & 14) == 4 | (index & 112) == 32;
            Object cachedSyncEffect = composer2.rememberedValue();
            if (syncDepsChanged || cachedSyncEffect == Composer.Companion.getEmpty()) {
                cachedSyncEffect = new RangeValueSyncEffect(value, decimals, focusedState, textState, null);
                composer2.updateRememberedValue(cachedSyncEffect);
            }
            EffectsKt.LaunchedEffect(value, (Function2) cachedSyncEffect, composer2, 14 & index);

            Modifier boxMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.hoverable(
                    ComposeGraphics.border(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.height(
                                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(60.0F)),
                                    ComposeUnits.dp(28.0F)
                                ),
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
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, boxMod);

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
            SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ThemeColors.INSTANCE.primary(composer2, 6), null
            );

            Modifier fieldMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean fmChanged = composer2.changedInstance(focusManager);
            Object cachedKeyHandler = composer2.rememberedValue();
            if (fmChanged || cachedKeyHandler == Composer.Companion.getEmpty()) {
                cachedKeyHandler = new NumberInputWidget.EnterClearFocusHandler(focusManager);
                composer2.updateRememberedValue(cachedKeyHandler);
            }
            fieldMod = KeyInputModifierKt.onKeyEvent(fieldMod, (Function1) cachedKeyHandler);

            Object cachedFocusCb = composer2.rememberedValue();
            if (syncDepsChanged || cachedFocusCb == Composer.Companion.getEmpty()) {
                Function1 focusCb = focusState -> {
                    boolean focused = ((FocusState) focusState).isFocused();
                    focusedState.setValue(focused);
                    double rounded = NebulaRuntime.computeDistance(value, decimals);
                    textState.setValue(
                        focused ? NebulaRuntime.resolveText(rounded) : NebulaRuntime.computeText(rounded)
                    );
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(focusCb);
                cachedFocusCb = focusCb;
            }
            Modifier focusedFieldMod = FocusChangedModifierKt.onFocusChanged(fieldMod, (Function1) cachedFocusCb);

            boolean inputDepsChanged = (index & 896) == 256 | (index & 7168) == 2048 | (index & 112) == 32;
            Object cachedInputCb = composer2.rememberedValue();
            if (inputDepsChanged || cachedInputCb == Composer.Companion.getEmpty()) {
                Function1 inputCb = str -> {
                    String raw = (String) str;
                    textState.setValue(raw);
                    Double parsed = NebulaRuntime.resolveValue(raw);
                    if (parsed != null && allowedRange.contains(parsed)) {
                        callback.invoke(NebulaRuntime.computeDistance(parsed, decimals));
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
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderRangeNumberField(
                    value, decimals, allowedRange, callback,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class RangeValueSyncEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final double distance;
        public final int count;
        public final MutableState focusedState;
        public final MutableState textState;

        public RangeValueSyncEffect(
            double distance,
            int count,
            MutableState focusedState,
            MutableState textState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.distance = distance;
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
                this.textState.setValue(
                    NebulaRuntime.computeText(NebulaRuntime.computeDistance(this.distance, this.count))
                );
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new RangeValueSyncEffect(
                this.distance, this.count, this.focusedState, this.textState, continuation
            );
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((RangeValueSyncEffect) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
