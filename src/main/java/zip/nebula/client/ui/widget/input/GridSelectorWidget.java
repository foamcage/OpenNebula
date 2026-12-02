package zip.nebula.client.ui.widget.input;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.interaction.PressInteractionKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ScaleKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.GridSettingDescriptor;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class GridSelectorWidget {

    public static final float FACTOR = ComposeUnits.dp(48.0F);
    public static final long TIMESTAMP = ColorKt.Color(0xFF22C55EL);

    private GridSelectorWidget() {
    }

    private static float resolveCellScale(boolean isPressed, boolean isHovered) {
        if (isPressed) {
            return 0.97F;
        }
        return isHovered ? 1.03F : 1.0F;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(
        GridSettingDescriptor gridSettingDescriptor,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1526300787);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean descChanged = (idx & 8) == 0
                ? composer2.changed(gridSettingDescriptor)
                : composer2.changedInstance(gridSettingDescriptor);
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
            State valuesState = gridSettingDescriptor.observeAsState(
                composer2, GridSettingDescriptor.STABILITY_FLAGS | 14 & index
            );
            int colFlags = 48 | 14 & index >> 3;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                Alignment.Companion.getStart(),
                composer2,
                14 & colFlags >> 3 | 112 & colFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, modifier);
            Composer rowComposer = composer2;
            composer2.startReplaceGroup(901780369);

            int rows = gridSettingDescriptor.getPrimaryCount();
            int cols = gridSettingDescriptor.getCount();
            for (int r = 0; r < rows; r++) {
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), rowComposer, 6
                );
                ComposeLayoutHelpers.beginLayoutNode(rowComposer, rowPolicy, Modifier.Companion);
                Composer cellComposer = rowComposer;
                rowComposer.startReplaceGroup(-1340274693);

                for (int c = 0; c < cols; c++) {
                    cellComposer.startReplaceGroup(1401193997);
                    final int cellIndex = r * cols + c;
                    if (gridSettingDescriptor.getItemSet().contains(cellIndex)) {
                        cellComposer.startReplaceGroup(1401295677);
                        SpacerKt.Spacer(ComposeLayout.size(Modifier.Companion, FACTOR), cellComposer, 6);
                        cellComposer.endReplaceGroup();
                        cellComposer.endReplaceGroup();
                    } else {
                        cellComposer.startReplaceGroup(1401407153);
                        cellComposer.endReplaceGroup();

                        String cellLabel = (String) ArraysKt.getOrNull(gridSettingDescriptor.getTextArray(), cellIndex);
                        if (cellLabel == null) {
                            cellLabel = "?";
                        }
                        Integer rawCellState = ArraysKt.getOrNull((int[]) valuesState.getValue(), cellIndex);
                        int cellState = rawCellState != null ? rawCellState : 0;

                        boolean descInstanceChanged = (index & 14) == 4
                            || ((index & 8) != 0 && composer2.changedInstance(gridSettingDescriptor));
                        boolean clickDepsChanged = descInstanceChanged | composer2.changed(cellIndex);
                        Function0 onCycleCell = (Function0) ComposeStateUtils.remember(
                            cellComposer,
                            clickDepsChanged,
                            () -> (Function0) (() -> {
                                ((GridIntArraySetting) gridSettingDescriptor.getSetting()).cycleCellState(cellIndex);
                                return Unit.INSTANCE;
                            })
                        );
                        renderGridCell(cellLabel, cellState, onCycleCell, cellComposer, 0);
                        cellComposer.endReplaceGroup();
                    }
                }
                cellComposer.endReplaceGroup();
                rowComposer.endNode();
            }
            rowComposer.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    gridSettingDescriptor, capMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderGridCell(
        String label,
        int cellState,
        Function0 onClick,
        Composer composer2,
        int changed
    ) {
        composer2 = composer2.startRestartGroup(570455050);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(cellState) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changedInstance(onClick) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            State pressedState = PressInteractionKt.collectIsPressedAsState(interactionSource, composer2, 6);
            boolean isHovered = (Boolean) hoveredState.getValue();
            boolean isPressed = (Boolean) pressedState.getValue();

            Color stateAccent = switch (cellState) {
                case 1 -> {
                    composer2.startReplaceGroup(-1548501804);
                    composer2.endReplaceGroup();
                    yield ComposeGraphics.colorBox(TIMESTAMP);
                }
                case 2 -> {
                    composer2.startReplaceGroup(-1548500656);
                    long errColor = ThemeColors.INSTANCE.error(composer2, 6);
                    composer2.endReplaceGroup();
                    yield ComposeGraphics.colorBox(errColor);
                }
                default -> {
                    composer2.startReplaceGroup(-758857325);
                    composer2.endReplaceGroup();
                    yield null;
                }
            };

            State scaleState = AnimateAsStateKt.animateFloatAsState(
                resolveCellScale(isPressed, isHovered),
                ComposeInteraction.tween(90, 0, null, 6),
                0.0F, "GridCellScale", null, composer2, 3120, 20
            );

            float activeBgAlpha = isHovered ? 0.24F : 0.16F;
            Color tintedBgBox = stateAccent != null
                ? ComposeGraphics.colorBox(
                    ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(stateAccent), activeBgAlpha)
                )
                : null;

            long bgTarget;
            if (tintedBgBox == null) {
                composer2.startReplaceGroup(-1548487275);
                float idleAlpha = isHovered ? 0.08F : 0.05F;
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), idleAlpha);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1548489910);
                composer2.endReplaceGroup();
                bgTarget = ComposeGraphics.colorUnbox(tintedBgBox);
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTarget, ComposeInteraction.tween(150, 0, null, 6), "GridCellBg", null, composer2, 432, 8
            );

            long borderTarget;
            if (stateAccent == null) {
                if (!isHovered && !isPressed) {
                    composer2.startReplaceGroup(-1548475119);
                    borderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1548476740);
                    borderTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                    composer2.endReplaceGroup();
                }
            } else {
                composer2.startReplaceGroup(-1548480322);
                composer2.endReplaceGroup();
                float borderAlpha = !isHovered && !isPressed ? 0.6F : 0.9F;
                borderTarget = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(stateAccent), borderAlpha);
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTarget, ComposeInteraction.tween(150, 0, null, 6), "GridCellBorder", null, composer2, 432, 8
            );

            Modifier cellMod = ComposeInteraction.clickable(
                ComposeInteraction.pointerHoverIcon(
                    ComposeGraphics.border(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ScaleKt.scale(
                                    ComposeLayout.size(Modifier.Companion, FACTOR),
                                    KotlinReflectBridge.unboxFloat(scaleState.getValue())
                                ),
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
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), cellMod
            );
            TextStyle bodyMedium = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long textColor;
            if (stateAccent != null) {
                composer2.startReplaceGroup(-1059968613);
                textColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1059967683);
                textColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label,
                null,
                textColor,
                null,
                TextUnitKt.getSp(11),
                null, null, null, 0L, null,
                ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()),
                TextUnitKt.getSp(14), 0, false, 0, 0, null,
                bodyMedium, composer2, 24576 | 14 & index, 48, 127978
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderGridCell(
                    label, cellState, onClick,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }
}
