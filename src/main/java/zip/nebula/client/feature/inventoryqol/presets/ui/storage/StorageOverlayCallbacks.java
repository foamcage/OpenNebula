package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.unit.Density;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.OverlayActionCallbacks;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexProvider;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;

public final class StorageOverlayCallbacks {

    private StorageOverlayCallbacks() {
    }

    public static Unit onPreset(InventoryPreset preset, InventoryPreset[] holder) {
        if (preset != null) {
            holder[0] = preset;
        }
        return Unit.INSTANCE;
    }

    public static boolean isEditorPaneVisible(StoragePresetsFeature feature) {
        return feature.getUiStateParsed().getEditor() > 0.0F;
    }

    public static Unit updateRootPosition(MutableState state, LayoutCoordinates coords) {
        state.setValue(ComposeUnits.offsetBox(LayoutCoordinatesKt.positionInRoot(coords)));
        return Unit.INSTANCE;
    }

    public static Unit putAwayItems(StoragePresetsFeature feature) {
        StoragePresetsFeature.processPresetsInfoFeature(feature, null, 1, null);
        return Unit.INSTANCE;
    }

    public static Unit sortAllPages(StoragePresetsFeature feature) {
        feature.applyEnabled(true);
        return Unit.INSTANCE;
    }

    public static Unit sortCurrentPage(StoragePresetsFeature feature) {
        feature.applyEnabled(false);
        return Unit.INSTANCE;
    }

    public static Unit updateSearchQuery(StoragePresetsFeature feature, String query) {
        feature.setUiStateSecondary(query);
        return Unit.INSTANCE;
    }

    public static Unit openSlotContextMenu(StoragePresetsFeature feature, StoragePageKey pageKey, int slotIdx, Offset offset) {
        feature.applyPageKeyExtra(pageKey, slotIdx, ComposeUnits.offsetUnbox(offset));
        return Unit.INSTANCE;
    }

    public static Unit handleEditLayoutSlotClick(StoragePresetsFeature feature, StoragePageKey pageKey, int slotIdx, boolean rightClick) {
        if (!rightClick) {
            feature.applyPageKeySecondary(pageKey, slotIdx);
        }
        return Unit.INSTANCE;
    }

    public static Unit selectSlotMatchMode(
            StoragePresetsFeature feature,
            StoragePresetsFeature.PageKeyHolderFallback menuContext,
            ItemIdentifierType mode
    ) {
        feature.applyPageKey(menuContext.getPageKey(), menuContext.getCount(), mode);
        return Unit.INSTANCE;
    }

    public static Unit reserveCurrentItemInSlot(
            StoragePresetsFeature feature,
            StoragePresetsFeature.PageKeyHolderFallback menuContext
    ) {
        feature.applyPageKeyPrimary(menuContext.getPageKey(), menuContext.getCount());
        return Unit.INSTANCE;
    }

    public static Unit clearReservedSlot(
            StoragePresetsFeature feature,
            StoragePresetsFeature.PageKeyHolderFallback menuContext
    ) {
        feature.applyPageKeyFallback(menuContext.getPageKey(), menuContext.getCount());
        return Unit.INSTANCE;
    }

    public static Unit invokeOnLeftClick(Function0 action, boolean rightClick) {
        if (!rightClick) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    public static Unit openStoragePageOnLeftClick(StoragePresetsFeature feature, StoragePageKey pageKey, boolean rightClick) {
        if (!rightClick) {
            feature.applyContext(pageKey);
        }
        return Unit.INSTANCE;
    }

    public static Unit openPageSettings(StoragePresetsFeature feature, StoragePageKey pageKey) {
        feature.applyPageKeyExtra(pageKey);
        return Unit.INSTANCE;
    }

    public static Unit togglePageCollapsed(StoragePresetsFeature feature, StoragePageKey pageKey) {
        feature.applyPageKeySecondary(pageKey);
        return Unit.INSTANCE;
    }

    public static Unit drawPulseBorderOverlay(Float pulseAlpha, long color, ContentDrawScope drawScope) {
        drawScope.drawContent();
        if (pulseAlpha != null) {
            StorageOverlayView.processDrawScope(
                    drawScope,
                    ComposeGraphics.colorWithAlpha(color, pulseAlpha.floatValue()),
                    ComposeUnits.offsetZero(),
                    ComposeGraphics.contentDrawScopeSize(drawScope)
            );
        }
        return Unit.INSTANCE;
    }

    public static ItemStack identityStack(ItemStack stack) {
        return stack;
    }

    public static boolean canStartSlotDrag(StoragePresetsFeature feature, StoragePageKey pageKey, int slotIdx, boolean rightClick) {
        return feature.canHandlePageKey(pageKey, slotIdx, rightClick);
    }

    public static Unit handleSlotMiddleClick(StoragePresetsFeature feature, StoragePageKey pageKey, int slotIdx) {
        feature.applyPageKeyAlt(pageKey, slotIdx);
        return Unit.INSTANCE;
    }

    public static Unit handleSlotClick(StoragePresetsFeature feature, StoragePageKey pageKey, int slotIdx, boolean rightClick) {
        feature.applyPageKeyAlt(pageKey, slotIdx, rightClick);
        return Unit.INSTANCE;
    }

    public static String nullTooltipResolver(int slotIdx) {
        return null;
    }

    public static Unit updateGridOrigin(Offset[] originHolder, LayoutCoordinates coords) {
        originHolder[0] = ComposeUnits.offsetBox(LayoutCoordinatesKt.positionInRoot(coords));
        return Unit.INSTANCE;
    }

    public static Unit openStorageIndexOnLeftClick(StoragePresetsFeature feature, boolean rightClick) {
        if (!rightClick) {
            feature.applyContext(StorageIndexProvider.INSTANCE);
        }
        return Unit.INSTANCE;
    }

    public static Unit clickStorageIndexButton(StoragePresetsFeature feature, int slotIdx, boolean rightClick) {
        feature.applyCount(slotIdx, rightClick);
        return Unit.INSTANCE;
    }

    public static Unit clickStorageIndexCell(StoragePresetsFeature feature, int cellIdx, boolean rightClick) {
        feature.applyCount(StorageIndexSerializer.INSTANCE.transformCount(cellIdx), rightClick);
        return Unit.INSTANCE;
    }

    public static Unit startPickingPageIcon(StoragePresetsFeature feature, StoragePageKey pageKey) {
        feature.applyPageKeyFallback(pageKey);
        return Unit.INSTANCE;
    }

    public static Unit resetPageIcon(StoragePresetsFeature feature, StoragePageKey pageKey) {
        feature.applyPageKeyPrimary(pageKey);
        return Unit.INSTANCE;
    }

    public static Unit selectPageSortAction(StoragePresetsFeature feature, StoragePageKey pageKey, StorageSortAction action) {
        feature.applyPageKeyExtra(pageKey, action);
        return Unit.INSTANCE;
    }

    public static Unit beginEditingPageLayout(StoragePresetsFeature feature, StoragePageKey pageKey) {
        feature.applyPageKeyNext(pageKey);
        return Unit.INSTANCE;
    }

    public static Unit saveCurrentPageLayout(StoragePresetsFeature feature, StoragePageKey pageKey) {
        feature.applyPageKeyAux(pageKey);
        return Unit.INSTANCE;
    }

    public static DisposableEffectResult createSettingsNameDisposeEffect(
            StoragePresetsFeature feature,
            DisposableEffectScope scope
    ) {
        return new StorageOverlayHandlers.SettingsNameEntry(feature);
    }

    public static Unit updateCustomPageName(StoragePresetsFeature feature, StoragePageKey pageKey, String name) {
        feature.applyPageKey(pageKey, name);
        return Unit.INSTANCE;
    }

    public static Unit refreshOverlayFocus(StoragePresetsFeature feature) {
        feature.requestFocusRefresh();
        return Unit.INSTANCE;
    }

    public static Unit recomposeMainOverlay(int idx, Composer composer, int changed) {
        StorageOverlayView.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeHeaderRow(int idx, boolean flag, int changed, Composer composer, int recomposeChanged) {
        StorageOverlayView.renderSection(idx, flag, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeSearchBar(int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeEmptyMessage(Modifier modifier, int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionAlt(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeMasonry(
            StorageOverlayView.MasonryLayout masonryLayout,
            String searchQuery,
            Map matchCounts,
            Modifier modifier,
            int idx,
            Composer composer,
            int changed
    ) {
        StorageOverlayView.renderSection(
                masonryLayout, searchQuery, matchCounts, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposePageCard(
            StoragePageKey pageKey,
            String searchQuery,
            int matchCount,
            int changed,
            Composer composer,
            int recomposeChanged
    ) {
        StorageOverlayView.renderSection(pageKey, searchQuery, matchCount, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeEditLayoutSlots(
            StoragePageKey pageKey,
            int slotCount,
            int changed,
            Composer composer,
            int recomposeChanged
    ) {
        StorageOverlayView.renderSectionAlt(pageKey, slotCount, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeSlotContextMenuPopup(
            StoragePresetsFeature.PageKeyHolderFallback menuContext,
            long panelOrigin,
            int idx,
            Composer composer,
            int changed
    ) {
        StorageOverlayView.renderSectionExtra(menuContext, panelOrigin, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeMenuOptionRow(
            String label,
            boolean isChecked,
            boolean isDestructive,
            Function0 onClick,
            int idx,
            int defaultFlags,
            Composer composer,
            int changed
    ) {
        StorageOverlayView.renderSection(
                label, isChecked, isDestructive, onClick, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposePageHeader(
            StoragePageKey pageKey,
            boolean isOpenPage,
            boolean hasSearchQuery,
            int matchCount,
            int changed,
            Composer composer,
            int recomposeChanged
    ) {
        StorageOverlayView.renderSectionAlt(
                pageKey, isOpenPage, hasSearchQuery, matchCount, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1)
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposeSortActionBadge(StorageSortAction action, int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionExtra(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePageHeaderIcon(StoragePageKey pageKey, int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionSecondary(pageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeUnreadPlaceholder(StoragePageKey pageKey, int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionPrimary(pageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeReadPageSlots(
            StoragePageKey pageKey,
            List stacks,
            String searchQuery,
            int idx,
            Composer composer,
            int changed
    ) {
        StorageOverlayView.renderSectionAlt(pageKey, stacks, searchQuery, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeSlotGrid(
            List items,
            int cellSizeDp,
            Object gridKey,
            int highlightedSlot,
            List dimmedFlags,
            List pulsePairs,
            List ghostStacks,
            Function1 ghostTooltipResolver,
            List badgeLabels,
            List crossFlags,
            List blockedFlags,
            int selectedSlot,
            Function2 rightClickMenuCallback,
            OverlayActionCallbacks dragCallbacks,
            Collection draggedSlots,
            Function1 middleClickCallback,
            Function2 clickCallback,
            int cursor,
            int primaryChanged,
            int defaultFlags,
            Composer composer,
            int changed
    ) {
        StorageOverlayView.renderSection(
                items, cellSizeDp, gridKey, highlightedSlot, dimmedFlags,
                pulsePairs, ghostStacks, ghostTooltipResolver, badgeLabels, crossFlags, blockedFlags, selectedSlot,
                rightClickMenuCallback, dragCallbacks, draggedSlots, middleClickCallback, clickCallback,
                composer,
                RecomposeScopeImplKt.updateChangedFlags(cursor | 1),
                RecomposeScopeImplKt.updateChangedFlags(primaryChanged),
                defaultFlags
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposeSecondaryIndexOverlay(int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePageNameField(StoragePageKey pageKey, int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionFallback(pageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeFallbackPill(int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionFallback(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeSettingsDialogHost(StoragePageKey pageKey, int idx, Composer composer, int changed) {
        StorageOverlayView.renderSectionSecondaryAlt(pageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
}
