package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.OffsetKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.ZIndexModifierKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntRect;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlot;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.InventoryPresetDialogSections;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.InventoryPresetEditorLambdas;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.InventoryPresetSlotsAndPetsSections;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.InventoryPresetsCallbacks;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

/** Extracted helper routines for {@link InventoryPresetsView}. */
final class InventoryPresetsViewSections {

    private InventoryPresetsViewSections() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    static void renderSectionAlt(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetSlotsAndPetsSections.renderPresetSlotsCard(inventoryPreset, composer2, idx);
    }

    static void renderSectionPrimary(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        InventoryPresetSlotsAndPetsSections.renderPetSelectorCard(inventoryPreset, str, composer2, idx);
    }

    static void renderSection(
            InventoryPresetsView.PresetGroupHeader presetGroupHeader,
            boolean flag,
            float floatVal,
            boolean flag2,
            boolean flag3,
            Composer composer2,
            int idx,
            int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-148563040);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, presetGroupHeader, idx, 8, 4, 2);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((idx & 48) == 0) {
            dirty |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((idx & 384) == 0) {
            dirty |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((idx & 3072) == 0) {
            dirty |= composer2.changed(flag2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((idx & 24576) == 0) {
            dirty |= composer2.changed(flag3) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = false;
            }
            if ((defaultFlags & 4) != 0) {
                floatVal = 0.0F;
            }
            if ((defaultFlags & 8) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 16) != 0) {
                flag3 = false;
            }
            Object rememberedSource = composer2.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            boolean isEditingThisPreset = presetGroupHeader instanceof InventoryPresetsView.PresetGroupHeader.PresetHolder
                    && Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateInitial(), presetGroupHeader.getPresetFilterLabel());

            Modifier rowMod = ZIndexModifierKt.zIndex(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(12.0F)),
                    flag ? 1.0F : 0.0F
            );
            boolean offsetChanged = (dirty & 896) == 256;
            Object cachedOffsetCb = composer2.rememberedValue();
            if (offsetChanged || cachedOffsetCb == Composer.Companion.getEmpty()) {
                final float capturedOffset = floatVal;
                cachedOffsetCb = (Function1) density -> InventoryPresetsCallbacks.verticalDragOffset(capturedOffset, (Density) density);
                composer2.updateRememberedValue(cachedOffsetCb);
            }
            rowMod = ClipKt.clip(
                    OffsetKt.offset(rowMod, (Function1) cachedOffsetCb),
                    StorageOverlayView.getCORNER_SHAPE_SECONDARY()
            );

            long bgColor;
            if (flag) {
                composer2.startReplaceGroup(-1035138738);
                bgColor = ThemeColors.INSTANCE.surface(composer2, 6);
                composer2.endReplaceGroup();
            } else if (flag2) {
                composer2.startReplaceGroup(-1035136941);
                composer2.endReplaceGroup();
                bgColor = ComposeGraphics.colorWithAlpha(primaryColor, 0.22F);
            } else if (isEditingThisPreset) {
                composer2.startReplaceGroup(-1035135085);
                composer2.endReplaceGroup();
                bgColor = ComposeGraphics.colorWithAlpha(primaryColor, 0.14F);
            } else if (InventoryPresetsView.matchesSnakeMessage(hoveredState)) {
                composer2.startReplaceGroup(-1035132813);
                bgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1035131093);
                composer2.endReplaceGroup();
                bgColor = ComposeGraphics.colorTransparent();
            }
            rowMod = ComposeGraphics.backgroundDefault(rowMod, bgColor, null, 2);
            Modifier borderMod = !flag && !flag2
                    ? Modifier.Companion
                    : ComposeGraphics.border(Modifier.Companion, ComposeUnits.dp(0.5F), primaryColor, StorageOverlayView.getCORNER_SHAPE_SECONDARY());
            rowMod = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.hoverable(rowMod.then(borderMod), interactionSource, false, 2),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            Modifier paddedMod = ComposeLayout.paddingHVDefault(rowMod, ComposeUnits.dp(2.0F), 0.0F, 2);

            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, paddedMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            switch ((Object) presetGroupHeader) {
                case InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder categoryHolder -> {
                    composer2.startReplaceGroup(689969608);
                    InventoryPresetsView.renderSection(
                            rowScope,
                            categoryHolder.getPresetCategory(),
                            InventoryPresetsView.matchesSnakeMessage(hoveredState),
                            !flag3,
                            composer2,
                            6 | (PresetCategory.COMPOSE_STABILITY << 3)
                    );
                    composer2.endReplaceGroup();
                }
                case InventoryPresetsView.PresetGroupHeader.PresetHolder presetHolder -> {
                    composer2.startReplaceGroup(-85669355);
                    Float pulseAlpha = StorageOverlayView.resolveFactorForEnabled(
                            Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateIndexed(), presetGroupHeader.getPresetFilterLabel()),
                            composer2,
                            0
                    );
                    boolean isHovered = InventoryPresetsView.matchesSnakeMessage(hoveredState);
                    long textColor;
                    if (pulseAlpha != null) {
                        composer2.startReplaceGroup(689978426);
                        composer2.endReplaceGroup();
                        textColor = ComposeGraphics.colorWithAlpha(primaryColor, pulseAlpha.floatValue());
                    } else if (isEditingThisPreset) {
                        composer2.startReplaceGroup(689979722);
                        composer2.endReplaceGroup();
                        textColor = primaryColor;
                    } else {
                        composer2.startReplaceGroup(689980495);
                        textColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                        composer2.endReplaceGroup();
                    }
                    InventoryPresetsView.renderSection(
                            rowScope,
                            presetHolder.getPreset(),
                            isHovered,
                            textColor,
                            !flag3,
                            composer2,
                            6 | (InventoryPreset.COMPOSE_STABILITY << 3)
                    );
                    composer2.endReplaceGroup();
                }
                case null, default -> {
                    composer2.startReplaceGroup(689968431);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean fDragging = flag;
            final float fOffset = floatVal;
            final boolean fDrop = flag2;
            final boolean fCompact = flag3;
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePresetGroupRow(
                    presetGroupHeader, fDragging, fOffset, fDrop, fCompact, idx, defaultFlags,
                    (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1536841062);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            StoragePresetStore store = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            List allPresets = StoragePresetsFeature.INSTANCE.getItems();
            List<PresetCategory> pinnedCategories = new ArrayList<>();
            for (Object item : store.getSecondaryObservableList()) {
                PresetCategory category = (PresetCategory) item;
                if (category.isPinned()) {
                    pinnedCategories.add(category);
                }
            }
            boolean noPinnedPresets = !hasAnyPinnedPreset(allPresets);
            if (noPinnedPresets && pinnedCategories.isEmpty()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePinnedOverlayPanel(
                            idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }

            IntRect overlayBounds = PresetOverlayWindow.INSTANCE.getOverlayBounds();
            int windowHeight = overlayBounds.getBottom() - overlayBounds.getTop();
            if (store.isState()) {
                composer2.startReplaceGroup(319664205);
                Modifier tabMod = ClipKt.clip(
                        ComposeLayout.sizeWH(
                                Modifier.Companion,
                                ComposeUnits.dp(10.0F),
                                ComposeUnits.dp((float) Math.min(windowHeight, 44))
                        ),
                        StorageOverlayView.getCORNER_SHAPE_PRIMARY()
                );
                tabMod = InventoryPanelModifiers.inventoryPanelBackground(tabMod, ComposeUnits.dp(4.0F), composer2, 48);
                tabMod = ComposeGraphics.border(
                        tabMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.getCORNER_SHAPE_PRIMARY()
                );
                boolean storeChanged = composer2.changedInstance(store);
                Object cachedPress = composer2.rememberedValue();
                if (storeChanged || cachedPress == Composer.Companion.getEmpty()) {
                    cachedPress = (Function1) boolVal -> InventoryPresetsCallbacks.unfoldPinnedTabOnLeftClick(
                            store, ((Boolean) boolVal).booleanValue()
                    );
                    composer2.updateRememberedValue(cachedPress);
                }
                tabMod = ComposeInteraction.pointerHoverIcon(
                        StorageOverlayView.transformModifierAlt(tabMod, "pinned tab", (Function1) cachedPress),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                );
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, tabMod);
                Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        painter,
                        "Show presets",
                        ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(6.0F)),
                        ThemeColors.INSTANCE.onSurface(composer2, 6),
                        composer2,
                        432 | Painter.$stable,
                        0
                );
                composer2.endNode();
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
                if (scopeUpdateScope2 != null) {
                    scopeUpdateScope2.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePinnedOverlayPanel(
                            idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }

            composer2.startReplaceGroup(320182184);
            composer2.endReplaceGroup();
            PresetCategory activeCategory = store.resolveText(store.getTextAlt());
            Modifier panelMod = ClipKt.clip(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(100.0F)),
                    StorageOverlayView.getCORNER_SHAPE()
            );
            panelMod = InventoryPanelModifiers.inventoryPanelBackground(panelMod, ComposeUnits.dp(6.0F), composer2, 48);
            panelMod = ComposeLayout.paddingAll(
                    ComposeGraphics.border(panelMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.getCORNER_SHAPE()),
                    ComposeUnits.dp(4.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, panelMod);

            Modifier headerRowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(12.0F)
            );
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, headerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (activeCategory != null) {
                composer2.startReplaceGroup(-1232138112);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                333662166,
                                true,
                                (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePinnedPanelBackButton(
                                        StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(1.0F)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1231940146);
                composer2.endReplaceGroup();
            }
            String headerTitle = activeCategory != null && activeCategory.getName() != null ? activeCategory.getName() : "Presets";
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    headerTitle,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ThemeColors.INSTANCE.onBackground(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    StorageOverlayView.getTextStylePrimary(), composer2, 0, 24960, 110584
            );
            StorageOverlayView.renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            -1862382277,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePinnedPanelFoldButton(
                                    store, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    6
            );
            composer2.endNode();

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
            InventoryPresetsView.renderSection(
                    activeCategory != null ? activeCategory.getId() : null,
                    Modifier.Companion,
                    ComposableLambdaKt.rememberComposableLambda(
                            -2113608254,
                            true,
                            (Function3) (str, composer, number) -> InventoryPresetsViewComponents.composeContentExtra(
                                    store, pinnedCategories, allPresets, StoragePresetsFeature.INSTANCE,
                                    (String) str, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    432
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope3 = composer2.endRestartGroup();
        if (scopeUpdateScope3 != null) {
            scopeUpdateScope3.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePinnedOverlayPanel(
                    idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static boolean hasAnyPinnedPreset(List presets) {
        if (presets instanceof Collection && presets.isEmpty()) {
            return false;
        }
        for (Object item : presets) {
            if (((InventoryPreset) item).isPinned()) {
                return true;
            }
        }
        return false;
    }

    static void renderSection(List list, Modifier modifier, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-715350692);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, list, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            MutableState dragState = (MutableState) ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            List<String> keys = new ArrayList<>(list.size());
            for (Object item : list) {
                keys.add(((InventoryPresetsView.PresetGroupHeader) item).getPresetFilterLabel());
            }

            Modifier scrollMod = ComposeLayout.verticalScroll(
                    modifier, ScrollKt.rememberScrollState(0, composer2, 0, 1), false, null, false, 14
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, scrollMod);

            Modifier fullWidthMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean listChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(list));
            Object cachedDragHandler = composer2.rememberedValue();
            if (listChanged || cachedDragHandler == Composer.Companion.getEmpty()) {
                cachedDragHandler = new ItemsHolder(list, dragState, StoragePresetsFeature.INSTANCE);
                composer2.updateRememberedValue(cachedDragHandler);
            }
            Modifier inputMod = SuspendingPointerInputFilterKt.pointerInput(fullWidthMod, keys, (PointerInputEventHandler) cachedDragHandler);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, inputMod);

            InventoryPresetsView.PresetScrollMetrics metrics = (InventoryPresetsView.PresetScrollMetrics) dragState.getValue();
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            float rowHeightPx = ComposeUnits.densityToPx(density, ComposeUnits.dp(12.0F));
            boolean isDroppingIntoCategory = isPresetDroppingIntoCategory(list, metrics);
            Integer clampedTargetIdx = metrics != null && !isDroppingIntoCategory
                    ? InventoryPresetsView.transformCount(metrics.getCount(), metrics.getRatio(), rowHeightPx, list.size())
                    : null;

            composer2.startReplaceGroup(1727089552);
            for (int rowIdx = 0; rowIdx < list.size(); rowIdx++) {
                InventoryPresetsView.PresetGroupHeader header = (InventoryPresetsView.PresetGroupHeader) list.get(rowIdx);
                float rowOffsetPx = computeDraggedRowOffset(metrics, clampedTargetIdx, rowIdx, rowHeightPx);
                boolean isDraggingRow = metrics != null && rowIdx == metrics.getCount();
                boolean isCategoryDropTarget = isDroppingIntoCategory
                        && metrics.getIndex() != null
                        && rowIdx == metrics.getIndex();
                InventoryPresetsView.renderSection(header, isDraggingRow, rowOffsetPx, isCategoryDropTarget, false, composer2, 0, 16);
            }
            composer2.endReplaceGroup();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeDraggablePresetList(
                    list, modifier, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static boolean isPresetDroppingIntoCategory(List list, InventoryPresetsView.PresetScrollMetrics metrics) {
        if (metrics == null || metrics.getIndex() == null) {
            return false;
        }
        int hoverIdx = metrics.getIndex();
        int dragIdx = metrics.getCount();
        return hoverIdx != dragIdx
                && list.get(dragIdx) instanceof InventoryPresetsView.PresetGroupHeader.PresetHolder
                && CollectionsKt.getOrNull(list, hoverIdx) instanceof InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder;
    }

    private static float computeDraggedRowOffset(
            InventoryPresetsView.PresetScrollMetrics metrics,
            Integer targetIdx,
            int rowIdx,
            float rowHeightPx
    ) {
        if (metrics == null) {
            return 0.0F;
        }
        if (rowIdx == metrics.getCount()) {
            return metrics.getRatio();
        }
        if (targetIdx == null) {
            return 0.0F;
        }
        if (rowIdx >= metrics.getCount() + 1 && rowIdx <= targetIdx) {
            return -rowHeightPx;
        }
        if (rowIdx >= targetIdx && rowIdx < metrics.getCount()) {
            return rowHeightPx;
        }
        return 0.0F;
    }

    static void renderSectionAlt(
            long longVal,
            long longVal2,
            float floatVal,
            Function0 action,
            Function3 content,
            Composer composer2,
            int idx
    ) {
        InventoryPresetDialogSections.renderAnchoredPopup(longVal, longVal2, floatVal, action, content, composer2, idx);
    }

    static void renderSection(
            RowScope rowScope,
            PresetCategory presetCategory,
            boolean flag,
            boolean flag2,
            Composer composer2,
            int idx
    ) {
        composer2 = composer2.startRestartGroup(1286499498);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= dirtyBit(composer2, presetCategory, idx, 64, 32, 16);
        }
        if ((idx & 384) == 0) {
            dirty |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer2.changed(flag2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            if (flag2 && presetCategory.isPinned()) {
                composer2.startReplaceGroup(2113500445);
                Painter pinPainter = ComposeImageResources.rememberIconPainter("pin", composer2, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        pinPainter,
                        "Pinned",
                        ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(6.0F)),
                        ThemeColors.INSTANCE.onSurface(composer2, 6),
                        composer2,
                        432 | Painter.$stable,
                        0
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2113649400);
                composer2.endReplaceGroup();
            }

            MarqueeTextWidget.renderSection(
                    presetCategory.getName(),
                    flag,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    StorageOverlayView.getTextStylePrimary(),
                    ThemeColors.INSTANCE.onBackground(composer2, 6),
                    0L, null,
                    ComposeUnits.dp(4.0F),
                    ComposeUnits.dp(24.0F),
                    composer2,
                    113246208 | (112 & (dirty >> 3)),
                    96
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);

            String countStr = String.valueOf(
                    StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveItems(presetCategory.getId()).size()
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    countStr, null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.getTextStyleSecondary(), composer2, 0, 24576, 114682
            );

            Keybind key = presetCategory.getKey();
            if (key == null) {
                composer2.startReplaceGroup(2113979456);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2113979457);
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);
                InventoryPresetsView.renderSection(key.getText(), composer2, 0);
                composer2.endReplaceGroup();
            }

            if (!flag2) {
                composer2.startReplaceGroup(2114247576);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2114087089);
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
                Pair<String, String> settingsKey = TuplesKt.to("settings", presetCategory.getId());
                boolean catChanged = (dirty & 112) == 32 || ((dirty & 64) != 0 && composer2.changedInstance(presetCategory));
                Object cachedSettingsAction = composer2.rememberedValue();
                if (catChanged || cachedSettingsAction == Composer.Companion.getEmpty()) {
                    cachedSettingsAction = (Function0) () -> InventoryPresetsCallbacks.openCategorySettings(presetCategory);
                    composer2.updateRememberedValue(cachedSettingsAction);
                }
                InventoryPresetsView.renderSectionAlt(
                        "setting", "Category settings", settingsKey, (Function0) cachedSettingsAction, composer2, 54
                );
                composer2.endReplaceGroup();
            }

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
            Painter chevronPainter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    chevronPainter,
                    null,
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(6.0F)),
                    ThemeColors.INSTANCE.onSurface(composer2, 6),
                    composer2,
                    432 | Painter.$stable,
                    0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeCategoryRowContent(
                    rowScope, presetCategory, flag, flag2, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionItem(String str2, String str3, Composer composer2, int idx) {
        InventoryPresetDialogSections.renderPresetNameField(str2, str3, composer2, idx);
    }

    static void renderSectionPrimaryAlt(String str2, String str3, Composer composer2, int idx) {
        InventoryPresetDialogSections.renderCategoryNameField(str2, str3, composer2, idx);
    }

    static Unit composeContentExtra(
            PresetSlot presetSlot,
            StoragePresetsFeature.TimestampHolder timestampHolder,
            StoragePresetsFeature presetsInfoFeature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        return InventoryPresetDialogSections.composePresetSlotMenuBody(
                presetSlot, timestampHolder, presetsInfoFeature, columnScope, composer, idx
        );
    }

    static Unit composeContentSecondary(
            String str,
            PresetCategory presetCategory,
            StoragePresetsFeature presetsInfoFeature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        return InventoryPresetDialogSections.composeCategorySettingsBody(
                str, presetCategory, presetsInfoFeature, columnScope, composer, idx
        );
    }
}
