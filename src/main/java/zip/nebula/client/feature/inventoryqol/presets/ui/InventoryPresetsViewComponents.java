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
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntRect;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
final class InventoryPresetsViewComponents {

    private InventoryPresetsViewComponents() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    static Unit composeContentExtra(
            StoragePresetStore storagePresetStore,
            List list,
            List list2,
            StoragePresetsFeature presetsInfoFeature,
            String str,
            Composer composer,
            int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer.changed(str) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            List<InventoryPresetsView.PresetGroupHeader> rows = buildPinnedPanelRows(storagePresetStore, list, list2, str);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, Modifier.Companion);
            if (rows.isEmpty()) {
                composer.startReplaceGroup(-2004501340);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "No presets here yet.",
                        ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(2.0F), 0.0F, 2),
                        ThemeColors.INSTANCE.onSurface(composer, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        StorageOverlayView.getTextStyleSecondary(), composer, 54, 0, 131064
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2009884074);
                composer.endReplaceGroup();
            }
            composer.startReplaceGroup(-2004496498);
            for (InventoryPresetsView.PresetGroupHeader rowHeader : rows) {
                Pair<String, String> rowKey = TuplesKt.to("pinned", rowHeader.getPresetFilterLabel());
                boolean rowChanged = composer.changedInstance(rowHeader);
                Object cachedClick = composer.rememberedValue();
                if (rowChanged || cachedClick == Composer.Companion.getEmpty()) {
                    cachedClick = (Function1) boolVal -> InventoryPresetsCallbacks.handlePinnedGroupRowClick(
                            rowHeader, presetsInfoFeature, ((Boolean) boolVal).booleanValue()
                    );
                    composer.updateRememberedValue(cachedClick);
                }
                Modifier boxMod = StorageOverlayView.transformModifierAlt(Modifier.Companion, rowKey, (Function1) cachedClick);
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, boxMod);
                InventoryPresetsView.renderSection(rowHeader, false, 0.0F, false, true, composer, 24576, 14);
                composer.endNode();
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static List<InventoryPresetsView.PresetGroupHeader> buildPinnedPanelRows(
            StoragePresetStore store,
            List pinnedCategories,
            List allPresets,
            String categoryId
    ) {
        if (categoryId != null) {
            List categoryPresets = store.resolveItems(categoryId);
            List<InventoryPresetsView.PresetGroupHeader> rows = new ArrayList<>(categoryPresets.size());
            for (Object item : categoryPresets) {
                rows.add(new InventoryPresetsView.PresetGroupHeader.PresetHolder((InventoryPreset) item));
            }
            return rows;
        }
        List<InventoryPresetsView.PresetGroupHeader> rows = new ArrayList<>();
        for (Object item : pinnedCategories) {
            rows.add(new InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder((PresetCategory) item));
        }
        for (Object item : allPresets) {
            InventoryPreset preset = (InventoryPreset) item;
            if (preset.isPinned()) {
                rows.add(new InventoryPresetsView.PresetGroupHeader.PresetHolder(preset));
            }
        }
        return rows;
    }

    static void renderSection(
            RowScope rowScope,
            InventoryPreset inventoryPreset,
            boolean flag,
            long longVal,
            boolean flag2,
            Composer composer2,
            int idx
    ) {
        composer2 = composer2.startRestartGroup(629610930);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= dirtyBit(composer2, inventoryPreset, idx, 64, 32, 16);
        }
        if ((idx & 384) == 0) {
            dirty |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer2.changed(longVal) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            if (flag2 && inventoryPreset.isPinned()) {
                composer2.startReplaceGroup(617171733);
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
                composer2.startReplaceGroup(617320688);
                composer2.endReplaceGroup();
            }

            MarqueeTextWidget.renderSection(
                    inventoryPreset.getName(),
                    flag,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    StorageOverlayView.getTextStylePrimary(),
                    longVal,
                    0L, null,
                    ComposeUnits.dp(4.0F),
                    ComposeUnits.dp(24.0F),
                    composer2,
                    113246208 | (112 & (dirty >> 3)) | (57344 & (dirty << 3)),
                    96
            );

            Keybind key = inventoryPreset.getKey();
            if (key == null) {
                composer2.startReplaceGroup(617471192);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(617471193);
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);
                InventoryPresetsView.renderSection(key.getText(), composer2, 0);
                composer2.endReplaceGroup();
            }

            if (flag2) {
                composer2.startReplaceGroup(617577988);
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
                Pair<String, String> editKey = TuplesKt.to("edit", inventoryPreset.getId());
                boolean presetChanged = (dirty & 112) == 32 || ((dirty & 64) != 0 && composer2.changedInstance(inventoryPreset));
                Object cachedEdit = composer2.rememberedValue();
                if (presetChanged || cachedEdit == Composer.Companion.getEmpty()) {
                    cachedEdit = (Function0) () -> InventoryPresetsCallbacks.openPresetEditor(inventoryPreset);
                    composer2.updateRememberedValue(cachedEdit);
                }
                InventoryPresetsView.renderSectionAlt("pencil", "Edit", editKey, (Function0) cachedEdit, composer2, 54);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(617712528);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePresetRowContent(
                    rowScope, inventoryPreset, flag, longVal, flag2, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1235351450);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (StoragePresetsFeature.INSTANCE.isUiStateFallback()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeSidebarPanel(
                            idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            IntRect overlayBounds = StoragePresetsFeature.INSTANCE.getOverlayBounds();
            int availableLeft = overlayBounds.getLeft() - 10;
            if (availableLeft < 84) {
                ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
                if (scopeUpdateScope2 != null) {
                    scopeUpdateScope2.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeSidebarPanel(
                            idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }

            int panelWidth = Math.min(168, availableLeft);
            int panelHeight = overlayBounds.getBottom() - overlayBounds.getTop();
            StoragePresetStore store = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            PresetCategory activeCategory = store.resolveText(store.getTextPrimary());

            Modifier panelMod = ClipKt.clip(
                    ComposeLayout.sizeWH(
                            StorageOverlayView.transformModifier(Modifier.Companion, composer2, 6),
                            ComposeUnits.dp((float) panelWidth),
                            ComposeUnits.dp((float) panelHeight)
                    ),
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
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            Modifier headerRowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(12.0F)
            );
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, headerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            if (activeCategory != null) {
                composer2.startReplaceGroup(-2070705022);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -908590626,
                                true,
                                (Function2) (composer, number) -> InventoryPresetEditorLambdas.composeAllPresetsBackButton(
                                        StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(1.0F)), composer2, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        activeCategory.getName(),
                        ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                        ThemeColors.INSTANCE.onBackground(composer2, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L,
                        ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                        StorageOverlayView.getTextStylePrimary(), composer2, 0, 24960, 110584
                );
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -1566262265,
                                true,
                                (Function2) (composer, number) -> InventoryPresetEditorLambdas.composeCategorySettingsIconButton(
                                        activeCategory, StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2070198730);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Presets",
                        ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                        ThemeColors.INSTANCE.onBackground(composer2, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L,
                        0, false, 1, 0, null,
                        StorageOverlayView.getTextStylePrimary(), composer2, 6, 24576, 114680
                );
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -560731147,
                                true,
                                (Function2) (composer, number) -> InventoryPresetEditorLambdas.composeNewCategoryIconButton(
                                        StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                composer2.endReplaceGroup();
            }

            StorageOverlayView.renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            -266491623,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composeNewPresetIconButton(
                                    StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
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
                    ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2),
                    InventoryPresetsView.PresetEmptyPrompt.INSTANCE.getFunction(),
                    composer2,
                    384
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope3 = composer2.endRestartGroup();
        if (scopeUpdateScope3 != null) {
            scopeUpdateScope3.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeSidebarPanel(
                    idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionAlt(String str, String str2, Object obj, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1356579306);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer2.changedInstance(obj) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            Modifier btnMod = ClipKt.clip(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F)),
                    StorageOverlayView.getCORNER_SHAPE_SECONDARY()
            );
            long hoverBg;
            if (InventoryPresetsView.matchesSnakeMessagePrimary(hoveredState)) {
                composer2.startReplaceGroup(1997355176);
                hoverBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1997356129);
                composer2.endReplaceGroup();
                hoverBg = ComposeGraphics.colorTransparent();
            }
            btnMod = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(btnMod, hoverBg, null, 2), interactionSource, false, 2);

            boolean actionChanged = (dirty & 7168) == 2048;
            Object cachedPress = composer2.rememberedValue();
            if (actionChanged || cachedPress == Composer.Companion.getEmpty()) {
                cachedPress = (Function1) boolVal -> InventoryPresetsCallbacks.invokeOnLeftClick(action, ((Boolean) boolVal).booleanValue());
                composer2.updateRememberedValue(cachedPress);
            }
            btnMod = ComposeInteraction.pointerHoverIcon(
                    StorageOverlayView.transformModifierAlt(btnMod, obj, (Function1) cachedPress),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, btnMod);
            Painter iconPainter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & dirty);
            long iconColor;
            if (InventoryPresetsView.matchesSnakeMessagePrimary(hoveredState)) {
                composer2.startReplaceGroup(-1637674117);
                iconColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1637673187);
                iconColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    iconPainter,
                    str2,
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(6.0F)),
                    iconColor,
                    composer2,
                    384 | Painter.$stable | (112 & dirty),
                    0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeSmallIconButton(
                    str, str2, obj, action, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionEntry(StoragePresetsFeature.TimestampHolder timestampHolder, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1116730823);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, timestampHolder, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(longVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            String presetId = StoragePresetsFeature.INSTANCE.getUiStateInitial();
            InventoryPreset preset = presetId != null
                    ? StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveTextPrimary(presetId)
                    : null;
            if (preset == null) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePresetSlotMenuPopup(
                            timestampHolder, longVal, idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            PresetSlot slot = preset.getSlotOrAny(timestampHolder.getCount());
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            float cellPx = ComposeUnits.densityToPx(density, ComposeUnits.dp(20.0F));
            Object cachedClose = composer2.rememberedValue();
            if (cachedClose == Composer.Companion.getEmpty()) {
                cachedClose = new InventoryPresetsCallbacks.ClosePresetSlotMenuRef(StoragePresetsFeature.INSTANCE);
                composer2.updateRememberedValue(cachedClose);
            }
            InventoryPresetsView.renderSectionAlt(
                    timestampHolder.getTimestamp(),
                    longVal,
                    cellPx,
                    (Function0) cachedClose,
                    ComposableLambdaKt.rememberComposableLambda(
                            237705875,
                            true,
                            (Function3) (columnScope, composer, number) -> InventoryPresetDialogSections.composePresetSlotMenuBody(
                                    slot, timestampHolder, StoragePresetsFeature.INSTANCE,
                                    (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    24576 | (112 & dirty)
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePresetSlotMenuPopup(
                    timestampHolder, longVal, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionSecondary(long longVal, long longVal2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(206020630);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(longVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(longVal2) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            String presetId = StoragePresetsFeature.INSTANCE.getUiStateInitial();
            InventoryPreset preset = presetId != null
                    ? StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveTextPrimary(presetId)
                    : null;
            if (preset == null) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeCategoryPickerPopup(
                            longVal, longVal2, idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            float cellPx = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) InventoryPresetsView.COUNT));
            Object cachedClose = composer2.rememberedValue();
            if (cachedClose == Composer.Companion.getEmpty()) {
                cachedClose = new InventoryPresetsCallbacks.ClosePresetCategoryMenuRef(StoragePresetsFeature.INSTANCE);
                composer2.updateRememberedValue(cachedClose);
            }
            InventoryPresetsView.renderSectionAlt(
                    longVal,
                    longVal2,
                    cellPx,
                    (Function0) cachedClose,
                    ComposableLambdaKt.rememberComposableLambda(
                            826648010,
                            true,
                            (Function3) (columnScope, composer, number) -> composeContentItem(
                                    preset, StoragePresetsFeature.INSTANCE,
                                    (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    24576 | (14 & dirty) | (112 & dirty)
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeCategoryPickerPopup(
                    longVal, longVal2, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionAlt(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1701104861);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, inventoryPreset, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(str) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Modifier rowMod = InventoryPresetsView.transformModifier(Modifier.Companion, 199);
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);

            Modifier scrollColMod = ComposeLayout.verticalScroll(
                    StorageOverlayView.updateComposeState(
                            ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(190.0F)),
                            inventoryPreset.getId(),
                            composer2,
                            6
                    ),
                    ScrollKt.rememberScrollState(0, composer2, 0, 1),
                    false, null, false, 14
            );
            Vertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(3.0F));
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(spacing, start, composer2, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, scrollColMod);

            int presetFlags = InventoryPreset.COMPOSE_STABILITY | (14 & dirty);
            InventoryPresetsView.renderSectionAlt(inventoryPreset, composer2, presetFlags);
            InventoryPresetsView.renderSectionSecondary(inventoryPreset, composer2, presetFlags);
            InventoryPresetsView.renderSectionPrimary(inventoryPreset, str, composer2, presetFlags | (112 & dirty));
            composer2.endNode();

            Modifier dividerBoxMod = ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(9.0F)), 0.0F, 1);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, dividerBoxMod);
            BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                            ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(0.5F)), 0.0F, 1),
                            ThemeColors.INSTANCE.divider(composer2, 6),
                            null,
                            2
                    ),
                    composer2,
                    0
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeEditorPane(
                    inventoryPreset, str, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionPrimary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1793258012);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, inventoryPreset, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Modifier rowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Editing", null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.getTextStylePrimary(), composer2, 6, 24576, 114682
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    inventoryPreset.getName(), null, ThemeColors.INSTANCE.primary(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    StorageOverlayView.getTextStyle(), composer2, 0, 24960, 110586
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer2, 6);
            String kindLabel = inventoryPreset.isHotbarOnly() ? "Hotbar preset" : "Full preset";
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    kindLabel,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    StorageOverlayView.getTextStyleSecondary(), composer2, 0, 24960, 110584
            );
            StorageOverlayView.renderSectionPrimary(composer2, 0);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);
            StorageOverlayView.renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            -1514884711,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composeEditingDoneButton(
                                    StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    6
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeEditingHeader(
                    inventoryPreset, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static Unit composeContentItem(
            InventoryPreset inventoryPreset,
            StoragePresetsFeature presetsInfoFeature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        return InventoryPresetSlotsAndPetsSections.composeCategoryPickerBody(
                inventoryPreset, presetsInfoFeature, columnScope, composer, idx
        );
    }

    static void renderSectionSecondary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetSlotsAndPetsSections.renderEditorSettingsCard(inventoryPreset, composer2, idx);
    }
}
