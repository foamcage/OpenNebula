package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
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
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.feature.inventoryqol.search.InventorySearchMatcher;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

public final class StorageMainPanelSection {

    private StorageMainPanelSection() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderMainOverlayPanel(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1935945720);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (StoragePresetsFeature.INSTANCE.isUiStateFallback()) {
                composer2.startReplaceGroup(938169970);
                StorageOverlayView.renderSectionFallback(composer2, 0);
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeMainOverlay(
                            idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            composer2.startReplaceGroup(938193034);
            composer2.endReplaceGroup();

            String searchQuery = InventorySearchMatcher.INSTANCE.transformLabel(StoragePresetsFeature.INSTANCE.getUiStateSecondary());
            StorageSnapshotState uiState = StoragePresetsFeature.INSTANCE.getUiState();
            List pages = uiState.getObservableList().toList();
            Map<StoragePageKey, Integer> matchCountsByPage = computeSearchMatchCounts(pages, uiState, searchQuery);

            String editingPresetId = StoragePresetsFeature.INSTANCE.getUiStateInitial();
            InventoryPreset activePreset = editingPresetId != null
                    ? StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveTextPrimary(editingPresetId)
                    : null;
            int columns = StoragePresetsFeature.INSTANCE.getUiStateMerged().getColumns();

            Object cachedLastPresetArr = composer2.rememberedValue();
            if (cachedLastPresetArr == Composer.Companion.getEmpty()) {
                cachedLastPresetArr = new InventoryPreset[1];
                composer2.updateRememberedValue(cachedLastPresetArr);
            }
            InventoryPreset[] lastPresetHolder = (InventoryPreset[]) cachedLastPresetArr;

            boolean presetSyncChanged = composer2.changedInstance(activePreset) | composer2.changedInstance(lastPresetHolder);
            Object cachedSyncEffect = composer2.rememberedValue();
            if (presetSyncChanged || cachedSyncEffect == Composer.Companion.getEmpty()) {
                cachedSyncEffect = (Function0) () -> StorageOverlayCallbacks.onPreset(activePreset, lastPresetHolder);
                composer2.updateRememberedValue(cachedSyncEffect);
            }
            EffectsKt.SideEffect((Function0) cachedSyncEffect, composer2, 0);

            Object cachedEditorVisibleState = composer2.rememberedValue();
            if (cachedEditorVisibleState == Composer.Companion.getEmpty()) {
                cachedEditorVisibleState = SnapshotStateKt.derivedStateOf(
                        () -> StorageOverlayCallbacks.isEditorPaneVisible(StoragePresetsFeature.INSTANCE)
                );
                composer2.updateRememberedValue(cachedEditorVisibleState);
            }
            State editorVisibleState = (State) cachedEditorVisibleState;

            InventoryPreset displayedEditorPreset = activePreset;
            if (displayedEditorPreset == null && lastPresetHolder[0] != null) {
                displayedEditorPreset = StorageOverlayView.matchesSnakeMessage(editorVisibleState) ? lastPresetHolder[0] : null;
            }

            Object cachedOriginState = composer2.rememberedValue();
            if (cachedOriginState == Composer.Companion.getEmpty()) {
                cachedOriginState = ComposeStateUtils.mutableStateOf(ComposeUnits.offsetBox(ComposeUnits.offsetZero()));
                composer2.updateRememberedValue(cachedOriginState);
            }
            MutableState panelOriginState = (MutableState) cachedOriginState;

            Modifier clippedPanelMod = ClipKt.clip(
                    StorageOverlayView.transformModifier(StorageOverlayView.transformModifier(Modifier.Companion, composer2, 6)),
                    StorageOverlayView.CORNER_SHAPE
            );
            Object cachedPosCb = composer2.rememberedValue();
            if (cachedPosCb == Composer.Companion.getEmpty()) {
                cachedPosCb = (Function1) coords -> StorageOverlayCallbacks.updateRootPosition(panelOriginState, (LayoutCoordinates) coords);
                composer2.updateRememberedValue(cachedPosCb);
            }
            Modifier rootBoxMod = OnGloballyPositionedModifierKt.onGloballyPositioned(clippedPanelMod, (Function1) cachedPosCb);
            MeasurePolicy rootBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, rootBoxPolicy, rootBoxMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier bgMod = InventoryPanelModifiers.inventoryPanelBackground(
                    boxScope.matchParentSize(Modifier.Companion), ComposeUnits.dp(6.0F), composer2, 48
            );
            BoxKt.Box(
                    ComposeGraphics.border(bgMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.CORNER_SHAPE),
                    composer2, 0
            );

            Modifier fullSizeMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Object cachedBgTapHandler = composer2.rememberedValue();
            if (cachedBgTapHandler == Composer.Companion.getEmpty()) {
                cachedBgTapHandler = new StorageOverlayHandlers.PresetsInfoFeatureHolder(StoragePresetsFeature.INSTANCE);
                composer2.updateRememberedValue(cachedBgTapHandler);
            }
            Modifier contentPaddingMod = ComposeLayout.paddingAll(
                    SuspendingPointerInputFilterKt.pointerInput(fullSizeMod, Unit.INSTANCE, (PointerInputEventHandler) cachedBgTapHandler),
                    ComposeUnits.dp(5.0F)
            );

            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy outerColPolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerColPolicy, contentPaddingMod);
            ColumnScope outerColScope = ColumnScopeInstance.INSTANCE;

            Modifier headerBoxMod = StorageOverlayView.updateComposeState(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    activePreset != null ? activePreset.getId() : null,
                    composer2, 6
            );
            MeasurePolicy headerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerBoxPolicy, headerBoxMod);
            if (activePreset != null) {
                composer2.startReplaceGroup(1305495729);
                InventoryPresetsView.renderSectionPrimary(activePreset, composer2, InventoryPreset.COMPOSE_STABILITY);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1305496806);
                StorageOverlayView.renderSection(CollectionsKt.sumOfInt(matchCountsByPage.values()), !searchQuery.isEmpty(), composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);

            Modifier bodyRowMod = ComposeLayout.columnWeight(outerColScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy bodyRowPolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer2, bodyRowPolicy, bodyRowMod);
            RowScope bodyRowScope = RowScopeInstance.INSTANCE;

            if (displayedEditorPreset == null) {
                composer2.startReplaceGroup(-1434839930);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1434839929);
                InventoryPresetsView.renderSectionAlt(displayedEditorPreset, searchQuery, composer2, InventoryPreset.COMPOSE_STABILITY);
                composer2.endReplaceGroup();
            }

            Modifier pagesColMod = ComposeLayout.rowWeight(bodyRowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy pagesColPolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer2, pagesColPolicy, pagesColMod);
            ColumnScope pagesColScope = ColumnScopeInstance.INSTANCE;
            if (pages.isEmpty()) {
                composer2.startReplaceGroup(354968673);
                StorageOverlayView.renderSectionAlt(ComposeLayout.columnWeight(pagesColScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(354973285);
                StorageOverlayView.renderSection(
                        new StorageOverlayView.MasonryLayout(pages, columns),
                        searchQuery,
                        matchCountsByPage,
                        StorageOverlayView.updateComposeState(
                                ComposeLayout.columnWeight(pagesColScope, Modifier.Companion, 1.0F, false, 2),
                                columns, composer2, 0
                        ),
                        composer2, 0
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();

            renderActivePopupsAndDialogs(panelOriginState, composer2);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeMainOverlay(
                    idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    private static void renderActivePopupsAndDialogs(MutableState panelOriginState, Composer composer2) {
        StoragePresetsFeature.PageKeyHolderFallback slotMenu = StoragePresetsFeature.INSTANCE.getUiStateCurrent();
        if (slotMenu == null) {
            composer2.startReplaceGroup(-992269368);
            composer2.endReplaceGroup();
        } else {
            composer2.startReplaceGroup(-992269367);
            StorageOverlayView.renderSectionExtra(
                    slotMenu,
                    ComposeUnits.offsetUnbox((Offset) panelOriginState.getValue()),
                    composer2,
                    StoragePresetsFeature.PageKeyHolderFallback.COUNT
            );
            composer2.endReplaceGroup();
        }

        StoragePresetsFeature.TimestampHolder presetSlotMenu = StoragePresetsFeature.INSTANCE.getUiStateFinal();
        if (presetSlotMenu == null) {
            composer2.startReplaceGroup(-992197758);
            composer2.endReplaceGroup();
        } else {
            composer2.startReplaceGroup(-992197757);
            InventoryPresetsView.renderSectionEntry(
                    presetSlotMenu,
                    ComposeUnits.offsetUnbox((Offset) panelOriginState.getValue()),
                    composer2,
                    StoragePresetsFeature.TimestampHolder.COUNT
            );
            composer2.endReplaceGroup();
        }

        Offset categoryMenuAnchor = StoragePresetsFeature.INSTANCE.getUiStateShared();
        if (categoryMenuAnchor == null) {
            composer2.startReplaceGroup(-992116445);
            composer2.endReplaceGroup();
        } else {
            composer2.startReplaceGroup(-992116444);
            InventoryPresetsView.renderSectionSecondary(
                    ComposeUnits.offsetUnbox(categoryMenuAnchor),
                    ComposeUnits.offsetUnbox((Offset) panelOriginState.getValue()),
                    composer2,
                    0
            );
            composer2.endReplaceGroup();
        }

        StoragePageKey settingsDialogPage = StoragePresetsFeature.INSTANCE.getUiStateDerived();
        if (settingsDialogPage == null) {
            composer2.startReplaceGroup(-992042355);
            composer2.endReplaceGroup();
        } else {
            composer2.startReplaceGroup(-992042354);
            StorageOverlayView.renderSectionSecondaryAlt(settingsDialogPage, composer2, StoragePageKey.COMPOSE_STABILITY);
            composer2.endReplaceGroup();
        }

        String categoryDialogId = StoragePresetsFeature.INSTANCE.getUiStateScoped();
        if (categoryDialogId == null) {
            composer2.startReplaceGroup(-991973721);
            composer2.endReplaceGroup();
        } else {
            composer2.startReplaceGroup(-991973720);
            InventoryPresetsView.renderSectionPrimaryAlt(categoryDialogId, composer2, 0);
            composer2.endReplaceGroup();
        }
    }

    private static Map<StoragePageKey, Integer> computeSearchMatchCounts(
            List pages,
            StorageSnapshotState uiState,
            String searchQuery
    ) {
        if (searchQuery.isEmpty()) {
            return MapsKt.emptyMap();
        }
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(pages, 10)), 16);
        Map<StoragePageKey, Integer> counts = new LinkedHashMap<>(capacity);
        for (Object item : pages) {
            StoragePageKey pageKey = (StoragePageKey) item;
            List stacks = (List) uiState.getObservableMap().get(pageKey);
            counts.put(pageKey, countPageMatches(stacks, searchQuery));
        }
        return counts;
    }

    private static int countPageMatches(List stacks, String searchQuery) {
        if (stacks == null || (stacks instanceof Collection && stacks.isEmpty())) {
            return 0;
        }
        int matches = 0;
        for (Object stackObj : stacks) {
            if (InventorySearchMatcher.INSTANCE.canHandleItemStack((ItemStack) stackObj, searchQuery)) {
                if (++matches < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return matches;
    }
}
