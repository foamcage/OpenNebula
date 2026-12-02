package zip.nebula.client.ui.widget.input;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.SlotListSettingState;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class SliderSettingWidget {

    public static final float FACTOR = ComposeUnits.dp(6.0F);

    private SliderSettingWidget() {
    }

    private static String resolveSlotValueText(Integer slotValue, String emptyLabel) {
        if (slotValue != null) {
            return String.valueOf(slotValue.intValue());
        }
        return emptyLabel != null ? emptyLabel : "";
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(
        SlotListSettingState slotListSettingState,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-510545344);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean stateChanged = (idx & 8) == 0
                ? composer2.changed(slotListSettingState)
                : composer2.changedInstance(slotListSettingState);
            index = idx | (stateChanged ? 4 : 2);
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
            State slotsState = slotListSettingState.observeAsState(
                composer2, SlotListSettingState.STABILITY_FLAGS | 14 & index
            );
            Object cachedActiveIdx = composer2.rememberedValue();
            if (cachedActiveIdx == Composer.Companion.getEmpty()) {
                cachedActiveIdx = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(cachedActiveIdx);
            }
            MutableIntState activeIndexState = (MutableIntState) cachedActiveIdx;

            MutableState expandedState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(false)
            );
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            FocusManager focusManager = (FocusManager) composer2.consume(localFocusManager);

            boolean settingChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changed(slotListSettingState));
            Object cachedUpdater = composer2.rememberedValue();
            if (settingChanged || cachedUpdater == Composer.Companion.getEmpty()) {
                Function2 updater = (slotIdxObj, nextValObj) -> {
                    int targetIdx = KotlinReflectBridge.unboxInt(slotIdxObj);
                    List mutableList = CollectionsKt.toMutableList(
                        (Collection) slotListSettingState.getSetting().getValue()
                    );
                    mutableList.set(targetIdx, (Integer) nextValObj);
                    slotListSettingState.updateValue(mutableList);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(updater);
                cachedUpdater = updater;
            }
            Function2 onUpdateSlot = (Function2) cachedUpdater;

            Modifier outerColMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            MeasurePolicy outerColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerColPolicy, outerColMod);

            SettingRowContainer.renderSection(
                slotListSettingState.getSetting().getName(),
                slotListSettingState.getSetting().getDescription(),
                null,
                slotListSettingState,
                ComposableSingletons.INSTANCE.getEmptySlotLambda(),
                composer2,
                24576 | SlotListSettingState.STABILITY_FLAGS << 9 | 7168 & index << 9,
                4
            );

            Modifier paddedColMod = ComposeLayout.paddingLTRB(
                Modifier.Companion, ComposeUnits.dp(20.0F), 0.0F, ComposeUnits.dp(20.0F), ComposeUnits.dp(14.0F), 2
            );
            MeasurePolicy paddedColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, paddedColPolicy, paddedColMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            MeasurePolicy gridColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(FACTOR), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, gridColPolicy, Modifier.Companion);
            Composer gridComposer = composer2;
            composer2.startReplaceGroup(-1751522999);

            Iterable rowChunks = CollectionsKt.chunked(
                ArraysKt.getIndices(slotListSettingState.getSlotLabels()),
                slotListSettingState.getColumns()
            );
            for (Object rawChunk : rowChunks) {
                List rowIndices = (List) rawChunk;
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(FACTOR), Alignment.Companion.getTop(), gridComposer, 6
                );
                ComposeLayoutHelpers.beginLayoutNode(gridComposer, rowPolicy, Modifier.Companion);
                Composer rowComposer = gridComposer;
                RowScope rowScope = RowScopeInstance.INSTANCE;

                gridComposer.startReplaceGroup(1084897763);
                for (Object rawIdx : rowIndices) {
                    final int slotIdx = ((Number) rawIdx).intValue();
                    String slotLabel = slotListSettingState.getSlotLabels()[slotIdx];
                    Integer slotValue = (Integer) CollectionsKt.getOrNull((List) slotsState.getValue(), slotIdx);
                    String emptyLabel = slotListSettingState.getEmptyLabel();
                    boolean isSelected = (Boolean) expandedState.getValue()
                        && activeIndexState.getIntValue() == slotIdx;
                    boolean idxChanged = rowComposer.changed(slotIdx);
                    Function0 onSelectSlot = (Function0) ComposeStateUtils.remember(
                        rowComposer,
                        idxChanged,
                        () -> (Function0) (() -> {
                            if ((Boolean) expandedState.getValue() && activeIndexState.getIntValue() == slotIdx) {
                                expandedState.setValue(false);
                            } else {
                                activeIndexState.setIntValue(slotIdx);
                                expandedState.setValue(true);
                            }
                            return Unit.INSTANCE;
                        })
                    );
                    renderSlotChip(
                        slotLabel,
                        slotValue,
                        emptyLabel,
                        isSelected,
                        onSelectSlot,
                        ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                        rowComposer,
                        0,
                        0
                    );
                }
                rowComposer.endReplaceGroup();

                rowComposer.startReplaceGroup(1084924726);
                int trailingSpacers = slotListSettingState.getColumns() - rowIndices.size();
                for (int s = 0; s < trailingSpacers; s++) {
                    SpacerKt.Spacer(
                        ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), rowComposer, 0
                    );
                }
                rowComposer.endReplaceGroup();
                gridComposer.endNode();
            }
            gridComposer.endReplaceGroup();
            composer2.endNode();

            AnimatedVisibilityKt.AnimatedVisibility(
                columnScope,
                ((Boolean) expandedState.getValue()).booleanValue(),
                null,
                ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null)
                    .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null)
                    .plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    1816223492,
                    true,
                    (Function3) (scope, composer, number) -> renderActiveSlotEditor(
                        activeIndexState, slotsState, slotListSettingState, onUpdateSlot, focusManager,
                        (AnimatedVisibilityScope) scope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1600518,
                18
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    slotListSettingState, capMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderSlotChip(
        String label,
        Integer slotValue,
        String emptyLabel,
        boolean isSelected,
        Function0 onClick,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1803261841);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(label) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(slotValue) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(emptyLabel) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(isSelected) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(onClick) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(modifier) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 32) != 0) {
                modifier = Modifier.Companion;
            }
            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean isHovered = (Boolean) hoveredState.getValue();

            long bgTarget;
            if (isSelected) {
                composer2.startReplaceGroup(2062821412);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.12F);
                composer2.endReplaceGroup();
            } else if (isHovered) {
                composer2.startReplaceGroup(2062823428);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2062825348);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTarget, null, null, null, composer2, 0, 14
            );

            long borderTarget;
            if (isSelected) {
                composer2.startReplaceGroup(2062829374);
                borderTarget = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (isHovered) {
                composer2.startReplaceGroup(2062831395);
                borderTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2062833016);
                borderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTarget, null, null, null, composer2, 0, 14
            );

            Modifier chipMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.clickable(
                    ComposeInteraction.pointerHoverIcon(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.height(modifier, NebulaUiPrimitives.getFACTOR()),
                                    NebulaUiPrimitives.getCORNER_SHAPE()
                                ),
                                ComposeGraphics.colorUnbox((Color) bgColorState.getValue()),
                                null, 2
                            ),
                            ComposeUnits.dp(1.0F),
                            ComposeGraphics.colorUnbox((Color) borderColorState.getValue()),
                            NebulaUiPrimitives.getCORNER_SHAPE()
                        ),
                        PointerIcon.Companion.getHand(), false, 2
                    ),
                    interactionSource, null, false, null, null, onClick, 28
                ),
                ComposeUnits.dp(10.0F), 0.0F, 2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, chipMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            long labelColor;
            if (!isSelected && !isHovered) {
                composer2.startReplaceGroup(-533487750);
                labelColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-533488680);
                labelColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }

            MarqueeTextWidget.renderSection(
                label,
                isHovered,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                labelColor,
                TextUnitKt.getSp(12),
                null, 0.0F, 0.0F, composer2, 196608 | 14 & index, 448
            );

            String valueText = resolveSlotValueText(slotValue, emptyLabel);
            TextStyle valueStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long valueColor;
            if (slotValue == null) {
                composer2.startReplaceGroup(-533478017);
                valueColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
            } else if (isSelected) {
                composer2.startReplaceGroup(-533476134);
                valueColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-533474536);
                valueColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                valueText, null, valueColor, null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                valueStyle, composer2, 24576, 24576, 114666
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSlotChip(
                    label, slotValue, emptyLabel, isSelected, onClick, capMod,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit renderActiveSlotEditor(
        MutableIntState activeIndexState,
        State slotsState,
        SlotListSettingState slotListSettingState,
        Function2 onUpdateSlot,
        FocusManager focusManager,
        AnimatedVisibilityScope scope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            int activeIdx = activeIndexState.getIntValue();
            composer.startMovableGroup(1634055578, activeIdx);
            final Integer currentVal = (Integer) CollectionsKt.getOrNull((List) slotsState.getValue(), activeIdx);

            Modifier rowMod = ComposeLayout.paddingLTRB(
                Modifier.Companion, 0.0F, ComposeUnits.dp(10.0F), 0.0F, 0.0F, 13
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);

            double sliderVal = (double) (currentVal != null ? currentVal : slotListSettingState.getMinSlotIndex());
            double minVal = (double) slotListSettingState.getMinSlotIndex();
            double maxVal = (double) slotListSettingState.getMaxSlotIndex();

            boolean updaterChanged = composer.changed(onUpdateSlot);
            Object cachedSliderCb = composer.rememberedValue();
            if (updaterChanged || cachedSliderCb == Composer.Companion.getEmpty()) {
                Function1 sliderCb = num -> {
                    onUpdateSlot.invoke(
                        activeIndexState.getIntValue(),
                        MathKt.roundToInt(KotlinReflectBridge.unboxDouble(num))
                    );
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(sliderCb);
                cachedSliderCb = sliderCb;
            }
            NumberInputWidget.renderSection(
                sliderVal, minVal, maxVal, 0, null, (Function1) cachedSliderCb, null, composer, 27648, 64
            );

            String emptyLabel = slotListSettingState.getEmptyLabel();
            if (emptyLabel == null) {
                composer.startReplaceGroup(-1235349940);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1235349939);
                boolean clearDepsChanged = composer.changedInstance(focusManager)
                    | composer.changed(onUpdateSlot)
                    | composer.changed(currentVal)
                    | composer.changedInstance(slotListSettingState);
                Object cachedToggleEmpty = composer.rememberedValue();
                if (clearDepsChanged || cachedToggleEmpty == Composer.Companion.getEmpty()) {
                    Function0 toggleEmptyFn = () -> {
                        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
                        Integer replacement = currentVal == null ? slotListSettingState.getMinSlotIndex() : null;
                        onUpdateSlot.invoke(activeIndexState.getIntValue(), replacement);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(toggleEmptyFn);
                    cachedToggleEmpty = toggleEmptyFn;
                }
                ButtonStyleVariant btnStyle = currentVal == null
                    ? ButtonStyleVariant.Primary
                    : ButtonStyleVariant.Secondary;
                NebulaUiPrimitives.renderSection(
                    emptyLabel, (Function0) cachedToggleEmpty, null, null, btnStyle, false, composer, 0, 44
                );
                composer.endReplaceGroup();
            }
            composer.endNode();
            composer.endMovableGroup();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class ComposableSingletons {

        public static final ComposableSingletons INSTANCE = new ComposableSingletons();
        public static Function2 emptySlotLambda = ComposableLambdaKt.composableLambdaInstance(
            1408678794,
            false,
            (Function2) (composer, number) -> renderEmptySlot((Composer) composer, ((Number) number).intValue())
        );

        public Function2 getEmptySlotLambda() {
            return emptySlotLambda;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static Unit renderEmptySlot(Composer composer, int idx) {
            if (!composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
