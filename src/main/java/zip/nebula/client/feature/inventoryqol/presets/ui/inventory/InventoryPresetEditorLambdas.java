package zip.nebula.client.feature.inventoryqol.presets.ui.inventory;

import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class InventoryPresetEditorLambdas {

    private InventoryPresetEditorLambdas() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeAllPresetsBackButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.applyLabelAux(null);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSectionAlt(
                    "chevron-left", "All presets", (Function0) cached, null, false, false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246646, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeCategorySettingsIconButton(PresetCategory category, StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean changed = composer.changedInstance(category);
            Object cached = composer.rememberedValue();
            if (changed || cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.applyLabelPrimary(category.getId());
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSectionAlt(
                    "setting", "Category settings", (Function0) cached, null, false, false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246262, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeNewCategoryIconButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.updateStateActive();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSectionAlt(
                    "folder-open", "New category", (Function0) cached, null, false, false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246262, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeNewPresetIconButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.updateStateTracked();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSectionAlt(
                    "plus", "New preset", (Function0) cached, null, false, false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246262, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static Unit composeAnimatedCategoryContent(
            Function3 content,
            AnimatedContentScope scope,
            String categoryId,
            Composer composer,
            int idx
    ) {
        int dirty = idx;
        if ((idx & 48) == 0) {
            dirty = idx | (composer.changed(categoryId) ? 32 : 16);
        }
        if (composer.shouldExecute((dirty & 145) != 144, dirty & 1)) {
            content.invoke(categoryId, composer, 14 & (dirty >> 3));
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeEditingDoneButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.updateStateScoped();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSection("Done", (Function0) cached, null, "check", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePresetNameFieldSlot(InventoryPreset preset, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            InventoryPresetsView.renderSectionItem(preset.getId(), preset.getName(), composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePresetKeybindField(StoragePresetsFeature feature, InventoryPreset preset, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String label;
            if (feature.isUiStateLocal()) {
                label = "Press a key, Esc clears";
            } else {
                Keybind key = preset.getKey();
                label = key != null && key.getText() != null ? key.getText() : "None";
            }
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.updateStateExtra();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSection(
                    label,
                    (Function0) cached,
                    null,
                    "keyboard",
                    feature.isUiStateLocal() ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
                    false,
                    composer,
                    3072,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePresetTypeToggleRow(InventoryPreset preset, StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, Modifier.Companion);
            composer.startReplaceGroup(-1104457160);
            Pair[] options = new Pair[]{TuplesKt.to(false, "Full inventory"), TuplesKt.to(true, "Hotbar")};
            for (Pair pair : CollectionsKt.listOf(options)) {
                boolean hotbarOption = (Boolean) pair.component1();
                String optionLabel = (String) pair.component2();
                boolean changed = composer.changed(hotbarOption);
                Object cached = composer.rememberedValue();
                if (changed || cached == Composer.Companion.getEmpty()) {
                    cached = (Function0) () -> {
                        feature.applyEnabledPrimary(hotbarOption);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(cached);
                }
                NebulaUiPrimitives.renderSection(
                        optionLabel,
                        (Function0) cached,
                        null,
                        null,
                        preset.isHotbarOnly() == hotbarOption ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
                        false,
                        composer,
                        0,
                        44
                );
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePresetCategoryPickerField(
            Offset[] anchorHolder,
            StoragePresetsFeature feature,
            InventoryPreset preset,
            SnapshotStateList categories,
            Composer composer,
            int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean anchorChanged = composer.changedInstance(anchorHolder);
            Object cachedPosCb = composer.rememberedValue();
            if (anchorChanged || cachedPosCb == Composer.Companion.getEmpty()) {
                cachedPosCb = (Function1) coords -> InventoryPresetsCallbacks.updateButtonBottomLeftAnchor(
                        anchorHolder, (LayoutCoordinates) coords
                );
                composer.updateRememberedValue(cachedPosCb);
            }
            Modifier boxMod = OnGloballyPositionedModifierKt.onGloballyPositioned(Modifier.Companion, (Function1) cachedPosCb);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, boxMod);

            PresetCategory category = feature.getUiStatePrimary().resolveText(preset.getCategory());
            String label = category != null && category.getName() != null ? category.getName() : "None";
            boolean clickChanged = composer.changedInstance(anchorHolder);
            Function0 onClick = (Function0) ComposeStateUtils.remember(
                    composer,
                    clickChanged,
                    () -> (Function0) () -> {
                        feature.applyTimestamp(ComposeUnits.offsetUnbox(anchorHolder[0]));
                        return Unit.INSTANCE;
                    }
            );
            NebulaUiPrimitives.renderSection(label, onClick, null, "folder-open", null, !categories.isEmpty(), composer, 3072, 20);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePresetPinnedSwitchRow(InventoryPreset preset, StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, Modifier.Companion);
            boolean presetChanged = composer.changedInstance(preset);
            Function1 onToggle = (Function1) ComposeStateUtils.remember(
                    composer,
                    presetChanged,
                    () -> (Function1) boolVal -> {
                        feature.applyLabelPending(preset.getId());
                        return Unit.INSTANCE;
                    }
            );
            NebulaUiPrimitives.renderSection(preset.isPinned(), onToggle, null, false, composer, 0, 12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Shown beside your inventory",
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, TextUnitKt.getSp(15),
                    0, false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer, 24582, 24624, 112618
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePresetDuplicateDeleteRow(InventoryPreset preset, StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier rowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getFACTOR()
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            boolean presetChanged = composer.changedInstance(preset);
            Object cachedDup = composer.rememberedValue();
            if (presetChanged || cachedDup == Composer.Companion.getEmpty()) {
                cachedDup = (Function0) () -> {
                    feature.applyLabelActive(preset.getId());
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cachedDup);
            }
            NebulaUiPrimitives.renderSection(
                    "Duplicate",
                    (Function0) cachedDup,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    "copy", null, false, composer, 3078, 48
            );

            boolean presetChanged2 = composer.changedInstance(preset);
            Object cachedDel = composer.rememberedValue();
            if (presetChanged2 || cachedDel == Composer.Companion.getEmpty()) {
                cachedDel = (Function0) () -> {
                    feature.applyLabel(preset.getId());
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cachedDel);
            }
            NebulaUiPrimitives.renderSection(
                    "Delete",
                    (Function0) cachedDel,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    "trash-2", ButtonStyleVariant.Danger, false, composer, 27654, 32
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePinnedPanelBackButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.applyLabelSecondary(null);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSectionAlt(
                    "chevron-left", "All presets", (Function0) cached, null, false, false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246646, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePinnedPanelFoldButton(StoragePresetStore store, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean changed = composer.changedInstance(store);
            Object cached = composer.rememberedValue();
            if (changed || cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    store.processTarget();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSectionAlt(
                    "chevron-left", "Fold", (Function0) cached, null, false, false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246262, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeCategoryDialogFooter(String categoryId, StoragePresetsFeature feature, RowScope rowScope, Composer composer, int idx) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            boolean idChanged = composer.changed(categoryId);
            Object cachedDelete = composer.rememberedValue();
            if (idChanged || cachedDelete == Composer.Companion.getEmpty()) {
                cachedDelete = (Function0) () -> {
                    feature.applyLabelCached(categoryId);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cachedDelete);
            }
            NebulaUiPrimitives.renderSection("Delete", (Function0) cachedDelete, null, "trash-2", ButtonStyleVariant.Danger, false, composer, 27654, 36);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0);

            Object cachedDone = composer.rememberedValue();
            if (cachedDone == Composer.Companion.getEmpty()) {
                cachedDone = (Function0) () -> {
                    feature.updateStateFallback();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cachedDone);
            }
            NebulaUiPrimitives.renderSection("Done", (Function0) cachedDone, null, null, ButtonStyleVariant.Primary, false, composer, 24582, 44);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeCategorySettingsDialog(
            PresetCategory category,
            StoragePresetsFeature feature,
            int presetCount,
            String categoryId,
            Composer composer2,
            int changed
    ) {
        if (composer2.shouldExecute((changed & 3) != 2, changed & 1)) {
            Object cachedClose = composer2.rememberedValue();
            if (cachedClose == Composer.Companion.getEmpty()) {
                cachedClose = (Function0) () -> {
                    feature.updateStateFallback();
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cachedClose);
            }
            String subtitle = presetCount == 1 ? "1 preset" : presetCount + " presets";
            NebulaUiPrimitives.renderSection(
                    category.getName(),
                    (Function0) cachedClose,
                    null,
                    subtitle,
                    ComposeUnits.dp(400.0F),
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                            -380169607,
                            true,
                            (Function3) (rowScope, composer, number) -> composeCategoryDialogFooter(
                                    categoryId, feature, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    ComposableLambdaKt.rememberComposableLambda(
                            -1799964432,
                            true,
                            (Function3) (colScope, composer, number) -> InventoryPresetDialogSections.composeCategorySettingsBody(
                                    categoryId, category, feature,
                                    (ColumnScope) colScope,
                                    (Composer) composer,
                                    ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    14180352,
                    36
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
