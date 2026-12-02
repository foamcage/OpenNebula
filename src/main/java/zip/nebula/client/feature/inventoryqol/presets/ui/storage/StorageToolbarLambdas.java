package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.Collection;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.feature.inventoryqol.custom.RecacheButtonWidget;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class StorageToolbarLambdas {

    private StorageToolbarLambdas() {
    }

    public static String resolveHeaderStatusText(int matchCount, boolean hasSearchQuery, StorageSnapshotState uiState, StoragePageKey iconTargetPage) {
        StoragePresetsFeature feature = StoragePresetsFeature.INSTANCE;
        if (feature.isUiStateMapped() && feature.isUiStateGrouped()) {
            return "Reading pages to sort...";
        }
        if (feature.getUiStateIndexed() != null) {
            InventoryPreset preset = feature.getUiStatePrimary().resolveTextPrimary(feature.getUiStateIndexed());
            String presetName = preset != null && preset.getName() != null ? preset.getName() : "preset";
            return "Applying " + presetName + ", " + feature.getCountStateFallback() + " left, Esc stops";
        }
        if (feature.isUiStateFiltered()) {
            return "Putting away, " + feature.getCountStateFallback() + " left, Esc stops";
        }
        if (feature.isUiStateSorted()) {
            return "";
        }
        if (feature.isUiStateMapped()) {
            return "Sorting, " + feature.getCountStateFallback() + " left, Esc stops";
        }
        if (iconTargetPage != null) {
            return "Click an item for " + feature.getUiStatePrimary().getText(iconTargetPage) + "'s icon, Esc cancels";
        }
        if (feature.isReadySecondary() && !uiState.getObservableList().isEmpty()) {
            int readCount = countReadPages(uiState);
            return "Reading " + readCount + "/" + uiState.getObservableList().size();
        }
        if (feature.isReadySecondary()) {
            return "Reading...";
        }
        if (!hasSearchQuery) {
            return "";
        }
        return matchCount == 1 ? "1 item" : matchCount + " items";
    }

    private static int countReadPages(StorageSnapshotState uiState) {
        Iterable observableList = uiState.getObservableList();
        if (observableList instanceof Collection && ((Collection) observableList).isEmpty()) {
            return 0;
        }
        int count = 0;
        for (Object item : observableList) {
            StoragePageKey pageKey = (StoragePageKey) item;
            if (uiState.getPrimaryObservableList().contains(pageKey)) {
                if (++count < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return count;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeStopButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.updateStateDerived();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSection("Stop", (Function0) cached, null, "x", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePutAwayButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> StorageOverlayCallbacks.putAwayItems(feature);
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSection("Put Away", (Function0) cached, null, "download", null, false, composer, 3126, 52);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeSortButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> StorageOverlayCallbacks.sortCurrentPage(feature);
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSection("Sort", (Function0) cached, null, "list-ordered", null, false, composer, 3126, 52);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeRecacheButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean enabled = feature.isInactivePrimary();
            boolean busy = feature.isReadySecondary() || (feature.isUiStateMapped() && !feature.isUiStateSorted());
            Object remembered = ComposeStateUtils.remember(
                    composer,
                    () -> (Function0) () -> {
                        feature.updateStateNext();
                        return Unit.INSTANCE;
                    }
            );
            RecacheButtonWidget.renderSection(enabled, busy, (Function0) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeSearchField(StoragePresetsFeature feature, FocusRequester focusRequester, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String query = feature.getUiStateSecondary();
            Function1 onQueryChange = (Function1) ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) str -> StorageOverlayCallbacks.updateSearchQuery(feature, (String) str)
            );
            Modifier modifier = feature.trackFocusModifier(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(120.0F)), "search"
            );
            NebulaUiPrimitives.renderSection(
                    query, onQueryChange, modifier, "Search storage", "search",
                    false, false, null, 0, null, null, focusRequester, null, null,
                    composer, 27696, 48, 14304
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeEditLayoutDoneButton(StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.updateStatePrimary();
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
    public static Unit composePageCollapseChevron(boolean collapsed, StoragePageKey pageKey, StoragePresetsFeature feature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String icon = collapsed ? "chevron-right" : "chevron-down";
            String tooltip = collapsed ? "Expand" : "Collapse";
            boolean keyChanged = composer.changedInstance(pageKey);
            Function0 onClick = (Function0) ComposeStateUtils.remember(
                    composer,
                    keyChanged,
                    () -> (Function0) () -> StorageOverlayCallbacks.togglePageCollapsed(feature, pageKey)
            );
            NebulaUiPrimitives.renderSectionAlt(
                    icon, tooltip, onClick, null, false, false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246208, 120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePageSettingsDoneButton(StoragePresetsFeature feature, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object cached = composer.rememberedValue();
            if (cached == Composer.Companion.getEmpty()) {
                cached = (Function0) () -> {
                    feature.updateStateAux();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cached);
            }
            NebulaUiPrimitives.renderSection("Done", (Function0) cached, null, null, ButtonStyleVariant.Primary, false, composer, 24582, 44);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderEmptyStorageMessage(Modifier modifier, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(138863772);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            String message = StoragePresetsFeature.INSTANCE.isReadySecondary()
                    ? "Reading your storage..."
                    : "No pages yet, open the Storage menu once.";
            Modifier fullMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, fullMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    message, null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 2, 0, null,
                    StorageOverlayView.textStyleSecondary, composer2, 0, 12607488, 114682
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeEmptyMessage(
                    modifier, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }
}
