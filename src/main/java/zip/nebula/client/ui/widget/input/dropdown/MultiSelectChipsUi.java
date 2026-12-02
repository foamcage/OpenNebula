package zip.nebula.client.ui.widget.input.dropdown;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.AssetImageLoader;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.input.MultiSelectDropdownWidget;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class MultiSelectChipsUi {

    private MultiSelectChipsUi() {
    }

    public static void renderInlineFlowChips(
        String[] optionLabels,
        Set selectedSet,
        List optionMetadata,
        Function1 onToggleIndex,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(-1757569458);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(optionLabels) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            boolean setChanged = (idx & 64) == 0
                ? composer2.changed(selectedSet)
                : composer2.changedInstance(selectedSet);
            index |= setChanged ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            boolean metaChanged = (idx & 512) == 0
                ? composer2.changed(optionMetadata)
                : composer2.changedInstance(optionMetadata);
            index |= metaChanged ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onToggleIndex) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            FlowLayoutKt.FlowRow(
                ComposeLayout.widthIn(Modifier.Companion, 0.0F, MultiSelectDropdownWidget.FACTOR, 1),
                ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(
                    Arrangement.INSTANCE, MultiSelectDropdownWidget.ALTERNATE_FACTOR, Alignment.Companion.getEnd()
                ),
                ComposeLayout.spacedBy(MultiSelectDropdownWidget.ALTERNATE_FACTOR),
                null,
                0,
                0,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    661283443,
                    true,
                    (Function3) (flowRowScope, composer, number) -> renderFlowChipsBody(
                        optionLabels, selectedSet, optionMetadata, onToggleIndex,
                        (FlowRowScope) flowRowScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1573302,
                56
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderInlineFlowChips(
                    optionLabels, selectedSet, optionMetadata, onToggleIndex,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit renderFlowChipsBody(
        String[] optionLabels,
        Set selectedSet,
        List optionMetadata,
        Function1 onToggleIndex,
        FlowRowScope flowRowScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            for (int i = 0; i < optionLabels.length; i++) {
                final int optionIndex = i;
                String rawLabel = optionLabels[i];
                boolean isSelected = selectedSet.contains(optionIndex);
                boolean depsChanged = composer.changed(onToggleIndex) | composer.changed(optionIndex);
                Object cachedToggle = composer.rememberedValue();
                if (depsChanged || cachedToggle == Composer.Companion.getEmpty()) {
                    Function0 toggleFn = () -> {
                        onToggleIndex.invoke(optionIndex);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(toggleFn);
                    cachedToggle = toggleFn;
                }
                renderOptionChip(rawLabel, isSelected, optionMetadata, (Function0) cachedToggle, false, composer, 0, 16);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderOptionChip(
        String rawOption,
        boolean isSelected,
        List optionMetadata,
        Function0 onClick,
        boolean fillWidth,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1418241966);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(rawOption) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(isSelected) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            boolean metaChanged = (idx & 512) == 0
                ? composer2.changed(optionMetadata)
                : composer2.changedInstance(optionMetadata);
            index |= metaChanged ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onClick) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(fillWidth) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                fillWidth = false;
            }
            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean isHovered = (Boolean) hoveredState.getValue();

            boolean labelChanged = (index & 14) == 4;
            Object cachedDisplayLabel = composer2.rememberedValue();
            if (labelChanged || cachedDisplayLabel == Composer.Companion.getEmpty()) {
                cachedDisplayLabel = MultiSelectDropdownWidget.formatOptionLabel(rawOption);
                composer2.updateRememberedValue(cachedDisplayLabel);
            }
            String displayLabel = (String) cachedDisplayLabel;

            Painter iconPainter;
            if (optionMetadata.isEmpty()) {
                composer2.startReplaceGroup(-1252721429);
                composer2.endReplaceGroup();
                iconPainter = null;
            } else {
                composer2.startReplaceGroup(-1425883244);
                Object cachedEntityClass = composer2.rememberedValue();
                if (labelChanged || cachedEntityClass == Composer.Companion.getEmpty()) {
                    HypixelEntityData preset = (HypixelEntityData) HypixelEntityData.COMPANION
                        .getPresetsById().get(rawOption);
                    Class entityCls = preset != null ? preset.getEntity() : null;
                    composer2.updateRememberedValue(entityCls);
                    cachedEntityClass = entityCls;
                }
                iconPainter = AssetImageLoader.renderPanel(
                    rawOption, optionMetadata, (Class) cachedEntityClass,
                    0, composer2, 14 & index | 112 & index >> 3, 8
                );
                composer2.endReplaceGroup();
            }

            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            long bgTarget;
            if (isSelected) {
                composer2.startReplaceGroup(-1425874747);
                composer2.endReplaceGroup();
                bgTarget = ComposeGraphics.colorWithAlpha(primaryColor, 0.12F);
            } else if (isHovered) {
                composer2.startReplaceGroup(-1425872667);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1425870747);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F);
                composer2.endReplaceGroup();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTarget, null, null, null, composer2, 0, 14
            );

            long borderTarget;
            if (isSelected) {
                composer2.startReplaceGroup(-1425866716);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorWithAlpha(primaryColor, 0.5F);
            } else if (isHovered) {
                composer2.startReplaceGroup(-1425865084);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorWithAlpha(primaryColor, 0.3F);
            } else {
                composer2.startReplaceGroup(-1425863463);
                borderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTarget, null, null, null, composer2, 0, 14
            );

            long textTarget;
            if (isSelected) {
                composer2.startReplaceGroup(-1425860104);
                composer2.endReplaceGroup();
                textTarget = primaryColor;
            } else if (isHovered) {
                composer2.startReplaceGroup(-1425858691);
                textTarget = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1425857281);
                textTarget = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State textColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                textTarget, null, null, null, composer2, 0, 14
            );
            State checkProgressState = AnimateAsStateKt.animateFloatAsState(
                isSelected ? 1.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30
            );

            Modifier widthAddition = fillWidth ? ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1) : Modifier.Companion;
            Modifier chipMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.height(
                                        Modifier.Companion.then(widthAddition),
                                        MultiSelectDropdownWidget.PRIMARY_FACTOR
                                    ),
                                    MultiSelectDropdownWidget.CORNER_SHAPE
                                ),
                                ComposeGraphics.colorUnbox((Color) bgColorState.getValue()),
                                null, 2
                            ),
                            ComposeUnits.dp(1.0F),
                            ComposeGraphics.colorUnbox((Color) borderColorState.getValue()),
                            MultiSelectDropdownWidget.CORNER_SHAPE
                        ),
                        interactionSource, null, false, null, null, onClick, 28
                    ),
                    PointerIcon.Companion.getHand(), false, 2
                ),
                ComposeUnits.dp(10.0F), 0.0F, 2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(7.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, chipMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            if (iconPainter != null) {
                composer2.startReplaceGroup(-924825067);
                Modifier imgMod = ClipKt.clip(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F))
                );
                ImageKt.Image(
                    iconPainter, null, imgMod, null, null, 0.0F, null, composer2, 48 | Painter.$stable, 120
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-924587700);
                composer2.endReplaceGroup();
            }

            long resolvedTextColor = ComposeGraphics.colorUnbox((Color) textColorState.getValue());
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            if (fillWidth) {
                composer2.startReplaceGroup(-924540673);
                Modifier marqueeMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                MarqueeTextWidget.renderSection(
                    displayLabel, isHovered, marqueeMod, bodyStyle,
                    resolvedTextColor, TextUnitKt.getSp(12), null, 0.0F, 0.0F, composer2, 196608, 448
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-924246142);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    displayLabel, null, resolvedTextColor, null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    bodyStyle, composer2, 24576, 24576, 114666
                );
                composer2.endReplaceGroup();
            }

            Painter checkPainter = ComposeImageResources.rememberIconPainter("check", composer2, 6);
            String checkDesc = isSelected ? "Selected" : null;
            Modifier checkSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F));
            boolean checkStateChanged = composer2.changed(checkProgressState);
            Function1 layerFn = (Function1) ComposeStateUtils.remember(
                composer2,
                checkStateChanged,
                () -> (Function1) (layerScope -> {
                    GraphicsLayerScope scope = (GraphicsLayerScope) layerScope;
                    float progress = KotlinReflectBridge.unboxFloat(checkProgressState.getValue());
                    scope.setAlpha(progress);
                    scope.setScaleX(0.6F + 0.4F * progress);
                    scope.setScaleY(0.6F + 0.4F * progress);
                    return Unit.INSTANCE;
                })
            );
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                checkPainter, checkDesc, GraphicsLayerModifierKt.graphicsLayer(checkSizeMod, layerFn),
                primaryColor, composer2, Painter.$stable, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean capturedFill = fillWidth;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderOptionChip(
                    rawOption, isSelected, optionMetadata, onClick, capturedFill,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static void renderAdaptiveGrid(
        Modifier modifier,
        float minColumnWidth,
        Function2 content,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1095522278);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(minColumnWidth) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(content) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 2) != 0) {
                minColumnWidth = MultiSelectDropdownWidget.SECONDARY_FACTOR;
            }
            boolean widthChanged = (index & 112) == 32;
            final float resolvedWidth = minColumnWidth;
            MeasurePolicy policy = (MeasurePolicy) ComposeStateUtils.remember(
                composer2, widthChanged, () -> new AdaptiveGridMeasurePolicy(resolvedWidth)
            );
            int contentFlags = 14 & index >> 6 | 112 & index << 3;
            int shiftedFlags = 896 & contentFlags << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, policy, modifier);
            content.invoke(composer2, 14 & shiftedFlags >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            final float capturedWidth = minColumnWidth;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderAdaptiveGrid(
                    capturedMod, capturedWidth, content,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class AdaptiveGridMeasurePolicy extends MeasurePolicyAdapter {

        private final float minColumnWidth;

        public AdaptiveGridMeasurePolicy(float minColumnWidth) {
            this.minColumnWidth = minColumnWidth;
        }

        @Override
        public MeasureResult measure_3p2s80s(MeasureScope measureScope, List measurables, long constraints) {
            int spacingPx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(
                measureScope, MultiSelectDropdownWidget.getALTERNATE_FACTOR()
            );
            int minColPx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, this.minColumnWidth);
            int maxWidth = ComposeUnits.constraintsMaxWidth(constraints);
            int columns = RangesKt.coerceAtLeast((maxWidth + spacingPx) / (minColPx + spacingPx), 1);
            int columnWidth = (maxWidth - (columns - 1) * spacingPx) / columns;

            List<Placeable> placeables = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(measurables, 10));
            long childConstraints = ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(
                constraints, columnWidth, columnWidth, 0, 0, 8, null
            );
            int maxChildHeight = 0;
            for (Object item : measurables) {
                Placeable placeable = ComposeLayout.measure((Measurable) item, childConstraints);
                if (placeable.getHeight() > maxChildHeight) {
                    maxChildHeight = placeable.getHeight();
                }
                placeables.add(placeable);
            }

            int rowCount = (int) Math.ceil((double) placeables.size() / (double) columns);
            int totalHeight = rowCount == 0 ? 0 : rowCount * maxChildHeight + (rowCount - 1) * spacingPx;
            final int rowHeight = maxChildHeight;
            Function1 placementBlock = placementScope -> placeGridChildren(
                placeables, columns, columnWidth, spacingPx, rowHeight, (PlacementScope) placementScope
            );
            return ComposeLayout.layout(measureScope, maxWidth, totalHeight, null, placementBlock, 4);
        }

        private static Unit placeGridChildren(
            List<Placeable> placeables,
            int columns,
            int columnWidth,
            int spacingPx,
            int rowHeight,
            PlacementScope placementScope
        ) {
            for (int i = 0; i < placeables.size(); i++) {
                int x = (i % columns) * (columnWidth + spacingPx);
                int y = (i / columns) * (rowHeight + spacingPx);
                ComposeUiReflectBridge.Placeable$PlacementScope_placeRelative$default(
                    placementScope, placeables.get(i), x, y, 0.0F, 4, null
                );
            }
            return Unit.INSTANCE;
        }
    }
}
