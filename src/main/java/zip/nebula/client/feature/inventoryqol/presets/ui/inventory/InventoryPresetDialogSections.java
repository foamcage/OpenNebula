package zip.nebula.client.feature.inventoryqol.presets.ui.inventory;

import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlot;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotMatchMode;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class InventoryPresetDialogSections {

    private InventoryPresetDialogSections() {
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderAnchoredPopup(
            long anchorOffset,
            long panelOrigin,
            float cellHeightPx,
            Function0 onClose,
            Function3 content,
            Composer composer2,
            int idx
    ) {
        composer2 = composer2.startRestartGroup(44759491);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(anchorOffset) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(panelOrigin) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer2.changed(cellHeightPx) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer2.changedInstance(onClose) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer2.changedInstance(content) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            RoundedCornerShape popupShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F));
            Animatable animatable = StorageOverlayView.resolveAnimatableForPayload(
                    ComposeUnits.offsetBox(anchorOffset), 140, 0.0F, null, composer2, 48 | (14 & dirty), 12
            );
            Object cachedFlipArr = composer2.rememberedValue();
            if (cachedFlipArr == Composer.Companion.getEmpty()) {
                cachedFlipArr = new boolean[]{false};
                composer2.updateRememberedValue(cachedFlipArr);
            }
            boolean[] flippedUpFlag = (boolean[]) cachedFlipArr;

            Modifier backdropMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Offset anchorBoxed = ComposeUnits.offsetBox(anchorOffset);
            boolean closeChanged = (dirty & 7168) == 2048;
            Object cachedDismissHandler = composer2.rememberedValue();
            if (closeChanged || cachedDismissHandler == Composer.Companion.getEmpty()) {
                cachedDismissHandler = new InventoryPresetsCallbacks.DismissBackdropTapHandler(onClose);
                composer2.updateRememberedValue(cachedDismissHandler);
            }
            backdropMod = SuspendingPointerInputFilterKt.pointerInput(
                    backdropMod, anchorBoxed, (PointerInputEventHandler) cachedDismissHandler
            );
            MeasurePolicy backdropPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, backdropPolicy, backdropMod);

            boolean layoutChanged = ((dirty & 14) == 4)
                    | ((dirty & 112) == 32)
                    | composer2.changedInstance(flippedUpFlag)
                    | ((dirty & 896) == 256);
            Object cachedMeasure = composer2.rememberedValue();
            if (layoutChanged || cachedMeasure == Composer.Companion.getEmpty()) {
                cachedMeasure = (Function3) (measureScope, measurable, constraints) -> InventoryPresetsCallbacks.measureAnchoredPopup(
                        anchorOffset,
                        panelOrigin,
                        flippedUpFlag,
                        cellHeightPx,
                        (MeasureScope) measureScope,
                        (Measurable) measurable,
                        (Constraints) constraints
                );
                composer2.updateRememberedValue(cachedMeasure);
            }
            Modifier popupMod = LayoutModifierKt.layout(Modifier.Companion, (Function3) cachedMeasure);

            boolean layerChanged = composer2.changedInstance(animatable) | composer2.changedInstance(flippedUpFlag);
            Object cachedLayer = composer2.rememberedValue();
            if (layerChanged || cachedLayer == Composer.Companion.getEmpty()) {
                cachedLayer = (Function1) layerScope -> InventoryPresetsCallbacks.applyPopupScaleLayer(
                        animatable, flippedUpFlag, (GraphicsLayerScope) layerScope
                );
                composer2.updateRememberedValue(cachedLayer);
            }
            popupMod = GraphicsLayerModifierKt.graphicsLayer(popupMod, (Function1) cachedLayer);
            popupMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.width(popupMod, ComposeUnits.dp(74.0F)), popupShape),
                    ThemeColors.INSTANCE.surface(composer2, 6),
                    null,
                    2
            );
            popupMod = ComposeGraphics.border(popupMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), popupShape);

            Object cachedSwallow = composer2.rememberedValue();
            if (cachedSwallow == Composer.Companion.getEmpty()) {
                cachedSwallow = InventoryPresetsCallbacks.SwallowTapHandler.INSTANCE;
                composer2.updateRememberedValue(cachedSwallow);
            }
            popupMod = ComposeLayout.paddingHVDefault(
                    SuspendingPointerInputFilterKt.pointerInput(popupMod, Unit.INSTANCE, (PointerInputEventHandler) cachedSwallow),
                    0.0F,
                    ComposeUnits.dp(2.0F),
                    1
            );

            int colFlags = 7168 & (dirty >> 3);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getStart(),
                    composer2,
                    (14 & (colFlags >> 3)) | (112 & (colFlags >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, popupMod);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | (112 & (colFlags >> 6)));
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeAnchoredPopup(
                    anchorOffset, panelOrigin, cellHeightPx, onClose, content, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPresetNameField(String presetId, String currentName, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1009111902);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(presetId) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(currentName) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Object cachedDispose = composer2.rememberedValue();
            if (cachedDispose == Composer.Companion.getEmpty()) {
                cachedDispose = (Function1) scope -> InventoryPresetsCallbacks.createPresetNameDisposeEffect(
                        StoragePresetsFeature.INSTANCE, (DisposableEffectScope) scope
                );
                composer2.updateRememberedValue(cachedDispose);
            }
            EffectsKt.DisposableEffect(Unit.INSTANCE, (Function1) cachedDispose, composer2, 54);

            boolean idChanged = (dirty & 14) == 4;
            Object cachedOnChange = composer2.rememberedValue();
            if (idChanged || cachedOnChange == Composer.Companion.getEmpty()) {
                cachedOnChange = (Function1) str -> InventoryPresetsCallbacks.updatePresetName(
                        StoragePresetsFeature.INSTANCE, presetId, (String) str
                );
                composer2.updateRememberedValue(cachedOnChange);
            }
            Modifier focusMod = StoragePresetsFeature.INSTANCE.trackFocusModifier(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "preset name"
            );
            Object cachedOnDone = composer2.rememberedValue();
            if (cachedOnDone == Composer.Companion.getEmpty()) {
                cachedOnDone = (Function0) () -> InventoryPresetsCallbacks.refreshFocus(StoragePresetsFeature.INSTANCE);
                composer2.updateRememberedValue(cachedOnDone);
            }
            NebulaUiPrimitives.renderSection(
                    currentName, (Function1) cachedOnChange, focusMod, "Preset",
                    null, false, false, null, 0, null, null, null, null, (Function0) cachedOnDone,
                    composer2, 3072 | (14 & (dirty >> 3)), 3072, 8176
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePresetNameField(
                    presetId, currentName, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderCategoryNameField(String categoryId, String currentName, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1121133507);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(categoryId) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(currentName) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Object cachedDispose = composer2.rememberedValue();
            if (cachedDispose == Composer.Companion.getEmpty()) {
                cachedDispose = (Function1) scope -> InventoryPresetsCallbacks.createCategoryNameDisposeEffect(
                        StoragePresetsFeature.INSTANCE, (DisposableEffectScope) scope
                );
                composer2.updateRememberedValue(cachedDispose);
            }
            EffectsKt.DisposableEffect(Unit.INSTANCE, (Function1) cachedDispose, composer2, 54);

            boolean idChanged = (dirty & 14) == 4;
            Object cachedOnChange = composer2.rememberedValue();
            if (idChanged || cachedOnChange == Composer.Companion.getEmpty()) {
                cachedOnChange = (Function1) str -> InventoryPresetsCallbacks.updateCategoryName(
                        StoragePresetsFeature.INSTANCE, categoryId, (String) str
                );
                composer2.updateRememberedValue(cachedOnChange);
            }
            Modifier focusMod = StoragePresetsFeature.INSTANCE.trackFocusModifier(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "category name"
            );
            Object cachedOnDone = composer2.rememberedValue();
            if (cachedOnDone == Composer.Companion.getEmpty()) {
                cachedOnDone = (Function0) () -> InventoryPresetsCallbacks.refreshFocus(StoragePresetsFeature.INSTANCE);
                composer2.updateRememberedValue(cachedOnDone);
            }
            NebulaUiPrimitives.renderSection(
                    currentName, (Function1) cachedOnChange, focusMod, "Category",
                    null, false, false, null, 0, null, null, null, null, (Function0) cachedOnDone,
                    composer2, 3072 | (14 & (dirty >> 3)), 3072, 8176
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeCategoryNameField(
                    categoryId, currentName, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePresetSlotMenuBody(
            PresetSlot presetSlot,
            StoragePresetsFeature.TimestampHolder holder,
            StoragePresetsFeature feature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            PresetItemMatcher matcher = presetSlot.getItem();
            if (presetSlot.getRule() == PresetSlotMatchMode.ITEM && matcher != null) {
                composer.startReplaceGroup(-905247111);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Match by",
                        ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 2),
                        ThemeColors.INSTANCE.onSurface(composer, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        StorageOverlayView.getTextStyleSecondary(), composer, 54, 24576, 114680
                );
                composer.startReplaceGroup(802086969);
                for (ItemIdentifierType mode : ItemIdentifierType.values()) {
                    composer.startReplaceGroup(-905076983);
                    if (PresetItemMatcher.COMPANION.fromMode(matcher.getPreviewStack(), mode) != null) {
                        boolean selected = matcher.getMatchMode() == mode;
                        boolean modeChanged = composer.changedInstance(holder) | composer.changed(mode.ordinal());
                        Object cachedSelect = composer.rememberedValue();
                        if (modeChanged || cachedSelect == Composer.Companion.getEmpty()) {
                            cachedSelect = (Function0) () -> InventoryPresetsCallbacks.selectPresetSlotMatchMode(feature, holder, mode);
                            composer.updateRememberedValue(cachedSelect);
                        }
                        StorageOverlayView.renderSection(mode.getLabelPrimary(), selected, false, (Function0) cachedSelect, composer, 0, 4);
                    }
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
                Modifier divMod = ComposeLayout.fillMaxWidth(
                        ComposeLayout.paddingHVDefault(Modifier.Companion, 0.0F, ComposeUnits.dp(2.0F), 1), 0.0F, 1
                );
                BoxKt.Box(
                        ComposeGraphics.backgroundDefault(
                                ComposeLayout.height(divMod, ComposeUnits.dp(0.5F)),
                                ThemeColors.INSTANCE.divider(composer, 6),
                                null,
                                2
                        ),
                        composer,
                        0
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-904764689);
                composer.endReplaceGroup();
            }

            boolean holderChanged = composer.changedInstance(holder);
            Object cachedAny = composer.rememberedValue();
            if (holderChanged || cachedAny == Composer.Companion.getEmpty()) {
                cachedAny = (Function0) () -> InventoryPresetsCallbacks.setPresetSlotRuleAny(feature, holder);
                composer.updateRememberedValue(cachedAny);
            }
            StorageOverlayView.renderSection(
                    "Any, left as it is",
                    presetSlot.getRule() == PresetSlotMatchMode.ANY,
                    false,
                    (Function0) cachedAny,
                    composer,
                    6,
                    4
            );

            boolean holderChanged2 = composer.changedInstance(holder);
            Object cachedEmpty = composer.rememberedValue();
            if (holderChanged2 || cachedEmpty == Composer.Companion.getEmpty()) {
                cachedEmpty = (Function0) () -> InventoryPresetsCallbacks.setPresetSlotRuleEmpty(feature, holder);
                composer.updateRememberedValue(cachedEmpty);
            }
            StorageOverlayView.renderSection(
                    "Must be empty",
                    presetSlot.getRule() == PresetSlotMatchMode.EMPTY,
                    false,
                    (Function0) cachedEmpty,
                    composer,
                    6,
                    4
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeCategorySettingsBody(
            String categoryId,
            PresetCategory category,
            StoragePresetsFeature feature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer.changed(columnScope) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Modifier scrollMod = ComposeLayout.verticalScroll(
                    columnScope.weight(Modifier.Companion, 1.0F, false),
                    ScrollKt.rememberScrollState(0, composer, 0, 1),
                    false, null, false, 14
            );
            scrollMod = ComposeLayout.paddingHVDefault(scrollMod, ComposeUnits.dp(20.0F), 0.0F, 2);
            Modifier bodyMod = ComposeLayout.paddingLTRB(scrollMod, 0.0F, 0.0F, 0.0F, ComposeUnits.dp(8.0F), 7);
            Vertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy bodyPolicy = ColumnKt.columnMeasurePolicy(spacing, start, composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, bodyPolicy, bodyMod);

            NebulaUiPrimitives.renderSection("Name", null, composer, 6, 2);
            InventoryPresetsView.renderSectionPrimaryAlt(categoryId, category.getName(), composer, 0);
            NebulaUiPrimitives.renderSection("Key", null, composer, 6, 2);

            MeasurePolicy keyRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, keyRowPolicy, Modifier.Companion);
            String keyLabel;
            if (feature.isUiStateDeferred()) {
                keyLabel = "Press a key, Esc clears";
            } else {
                Keybind key = category.getKey();
                keyLabel = key != null && key.getText() != null ? key.getText() : "None";
            }
            Object cachedKeyBtn = composer.rememberedValue();
            if (cachedKeyBtn == Composer.Companion.getEmpty()) {
                cachedKeyBtn = (Function0) () -> {
                    feature.updateStatePending();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cachedKeyBtn);
            }
            NebulaUiPrimitives.renderSection(
                    keyLabel,
                    (Function0) cachedKeyBtn,
                    null,
                    "keyboard",
                    feature.isUiStateDeferred() ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
                    false,
                    composer,
                    3072,
                    36
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Each press applies the next preset in it.",
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, TextUnitKt.getSp(15),
                    0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer, 24582, 48, 129002
            );
            composer.endNode();

            Modifier pinRowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy pinRowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, pinRowPolicy, pinRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier pinColMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy pinColPolicy = ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer, pinColPolicy, pinColMod);
            NebulaUiPrimitives.renderSection("Pin to inventory", null, composer, 6, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Shows it beside your inventory, a click opens it.",
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, TextUnitKt.getSp(15),
                    0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer, 24582, 48, 129002
            );
            composer.endNode();

            boolean idChanged = composer.changed(categoryId);
            Function1 onTogglePin = (Function1) ComposeStateUtils.remember(
                    composer,
                    idChanged,
                    () -> (Function1) boolVal -> InventoryPresetsCallbacks.toggleCategoryPinned(
                            feature, categoryId, ((Boolean) boolVal).booleanValue()
                    )
            );
            NebulaUiPrimitives.renderSection(category.isPinned(), onTogglePin, null, false, composer, 0, 12);
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
