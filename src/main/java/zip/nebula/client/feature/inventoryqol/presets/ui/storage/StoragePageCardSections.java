package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.OverlayActionCallbacks;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.feature.inventoryqol.search.InventorySearchMatcher;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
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
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class StoragePageCardSections {

    private StoragePageCardSections() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePageSettingsBody(
            StoragePageKey pageKey,
            StorageSortAction currentSortAction,
            List pageStacks,
            StoragePresetStore presetStore,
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
            MeasurePolicy bodyPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getStart(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, bodyPolicy, bodyMod);

            NebulaUiPrimitives.renderSection("Name", null, composer, 6, 2);
            StorageOverlayView.renderSectionFallback(pageKey, composer, StoragePageKey.COMPOSE_STABILITY);
            NebulaUiPrimitives.renderSection("Icon", null, composer, 6, 2);

            MeasurePolicy iconRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, iconRowPolicy, Modifier.Companion);
            ItemStack iconStack = resolvePageIconStack(pageKey, presetStore, feature);
            Modifier iconBoxMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(32.0F));
            boolean iconChanged = composer.changedInstance(iconStack);
            Object cachedIconProvider = composer.rememberedValue();
            if (iconChanged || cachedIconProvider == Composer.Companion.getEmpty()) {
                cachedIconProvider = (Function0) () -> StorageOverlayCallbacks.identityStack(iconStack);
                composer.updateRememberedValue(cachedIconProvider);
            }
            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(iconBoxMod, false, false, null, (Function0) cachedIconProvider, 7, null), composer, 0);

            boolean pageKeyChanged = composer.changedInstance(pageKey);
            Object cachedPickAction = composer.rememberedValue();
            if (pageKeyChanged || cachedPickAction == Composer.Companion.getEmpty()) {
                cachedPickAction = (Function0) () -> StorageOverlayCallbacks.startPickingPageIcon(feature, pageKey);
                composer.updateRememberedValue(cachedPickAction);
            }
            NebulaUiPrimitives.renderSection("Pick from items", (Function0) cachedPickAction, null, "image", null, false, composer, 3078, 52);

            boolean pageKeyChanged2 = composer.changedInstance(pageKey);
            Object cachedResetIconAction = composer.rememberedValue();
            if (pageKeyChanged2 || cachedResetIconAction == Composer.Companion.getEmpty()) {
                cachedResetIconAction = (Function0) () -> StorageOverlayCallbacks.resetPageIcon(feature, pageKey);
                composer.updateRememberedValue(cachedResetIconAction);
            }
            NebulaUiPrimitives.renderSection(
                    "Hypixel's",
                    (Function0) cachedResetIconAction,
                    null, null, null,
                    presetStore.getPrimaryObservableMap().containsKey(pageKey),
                    composer, 6, 28
            );
            composer.endNode();

            NebulaUiPrimitives.renderSection("Sorter", null, composer, 6, 2);
            MeasurePolicy sorterRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, sorterRowPolicy, Modifier.Companion);
            composer.startReplaceGroup(-1954524104);
            for (StorageSortAction actionOption : StorageSortAction.values()) {
                boolean optionChanged = composer.changedInstance(pageKey) | composer.changed(actionOption.ordinal());
                Object cachedSelectAction = composer.rememberedValue();
                if (optionChanged || cachedSelectAction == Composer.Companion.getEmpty()) {
                    cachedSelectAction = (Function0) () -> StorageOverlayCallbacks.selectPageSortAction(feature, pageKey, actionOption);
                    composer.updateRememberedValue(cachedSelectAction);
                }
                NebulaUiPrimitives.renderSection(
                        actionOption.getLabel(),
                        (Function0) cachedSelectAction,
                        null, null,
                        actionOption == currentSortAction ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
                        actionOption != StorageSortAction.AUTO_SORT || pageStacks != null,
                        composer, 0, 12
                );
            }
            composer.endReplaceGroup();
            composer.endNode();

            String description = resolveSortActionDescription(currentSortAction, pageStacks != null);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    description,
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, TextUnitKt.getSp(15),
                    0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer, 24576, 48, 129002
            );

            if (currentSortAction == StorageSortAction.AUTO_SORT && pageStacks != null) {
                composer.startReplaceGroup(-1829023510);
                NebulaUiPrimitives.renderSection("Layout", null, composer, 6, 2);
                MeasurePolicy layoutRowPolicy = RowKt.rowMeasurePolicy(
                        ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getTop(), composer, 6
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, layoutRowPolicy, Modifier.Companion);
                boolean editKeyChanged = composer.changedInstance(pageKey);
                Object cachedEditAction = composer.rememberedValue();
                if (editKeyChanged || cachedEditAction == Composer.Companion.getEmpty()) {
                    cachedEditAction = (Function0) () -> StorageOverlayCallbacks.beginEditingPageLayout(feature, pageKey);
                    composer.updateRememberedValue(cachedEditAction);
                }
                NebulaUiPrimitives.renderSection("Edit Layout", (Function0) cachedEditAction, null, "pencil", null, false, composer, 3078, 52);

                boolean saveKeyChanged = composer.changedInstance(pageKey);
                Object cachedSaveAction = composer.rememberedValue();
                if (saveKeyChanged || cachedSaveAction == Composer.Companion.getEmpty()) {
                    cachedSaveAction = (Function0) () -> StorageOverlayCallbacks.saveCurrentPageLayout(feature, pageKey);
                    composer.updateRememberedValue(cachedSaveAction);
                }
                NebulaUiPrimitives.renderSection("Save Layout", (Function0) cachedSaveAction, null, "check", null, false, composer, 3078, 52);
                composer.endNode();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1828677550);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static ItemStack resolvePageIconStack(
            StoragePageKey pageKey,
            StoragePresetStore presetStore,
            StoragePresetsFeature feature
    ) {
        ItemStack customIcon = (ItemStack) presetStore.getPrimaryObservableMap().get(pageKey);
        if (customIcon != null) {
            return customIcon;
        }
        ItemStack snapshotIcon = (ItemStack) feature.getUiState().getPrimaryObservableMap().get(pageKey);
        if (snapshotIcon != null) {
            return snapshotIcon;
        }
        return pageKey.getType() == StorageContainerKind.ENDER_CHEST
                ? StorageOverlayView.getItemStack()
                : StorageOverlayView.getItemStackPrimary();
    }

    private static String resolveSortActionDescription(StorageSortAction action, boolean hasCachedStacks) {
        return switch (action) {
            case NONE -> hasCachedStacks
                    ? "The sorter leaves this page alone. Presets still take items from it."
                    : "Open the page once to use Auto Sort.";
            case AUTO_SORT -> "Every item has its slot. Sorting puts reserved items back and moves the rest to the stash.";
            case STASH -> "A general store: stacks merge and items group by type, across all stash pages.";
        };
    }

    @Composable
    public static void renderReadPageSlots(StoragePageKey pageKey, List stacks, String searchQuery, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1906348043);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, pageKey, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= dirtyBit(composer2, stacks, idx, 64, 32, 16);
        }
        if ((idx & 384) == 0) {
            dirty |= composer2.changed(searchQuery) ? 256 : 128;
        }
        if (composer2.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            List<Boolean> dimmedFlags = buildDimmedFlags(stacks, searchQuery);
            int highlightedSlot = resolvePendingClickSlot(pageKey);
            List<Pair<Integer, Long>> pulsePairs = collectPagePulses(pageKey);
            List<PresetItemMatcher> emptySlotMatchers = buildEmptySlotMatchers(pageKey, stacks);
            List<ItemStack> ghostStacks = buildGhostStacks(emptySlotMatchers);
            Collection draggedSlots = resolveDraggedSlots(pageKey);

            boolean keyValueChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changed(pageKey));
            Object cachedDragCallbacks = composer2.rememberedValue();
            if (keyValueChanged || cachedDragCallbacks == Composer.Companion.getEmpty()) {
                cachedDragCallbacks = new OverlayActionCallbacks(
                        (slotObj, rightObj) -> StorageOverlayCallbacks.canStartSlotDrag(
                                StoragePresetsFeature.INSTANCE, pageKey,
                                KotlinReflectBridge.unboxInt(slotObj), ((Boolean) rightObj).booleanValue()
                        ),
                        slotObj -> {
                            StoragePresetsFeature.INSTANCE.applyCountPrimary(KotlinReflectBridge.unboxInt(slotObj));
                            return Unit.INSTANCE;
                        },
                        () -> {
                            StoragePresetsFeature.INSTANCE.updateStateInitial();
                            return Unit.INSTANCE;
                        }
                );
                composer2.updateRememberedValue(cachedDragCallbacks);
            }
            boolean matchersChanged = composer2.changedInstance(emptySlotMatchers);
            Function1 tooltipResolver = (Function1) ComposeStateUtils.remember(
                    composer2,
                    matchersChanged,
                    () -> (Function1) (slotObj -> StorageOverlayHandlers.resolveReservedSlotHint(
                            emptySlotMatchers, StoragePresetsFeature.INSTANCE, KotlinReflectBridge.unboxInt(slotObj)
                    ))
            );
            boolean keyInstChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(pageKey));
            Function1 middleClickCb = (Function1) ComposeStateUtils.remember(
                    composer2,
                    keyInstChanged,
                    () -> (Function1) (slotObj -> StorageOverlayCallbacks.handleSlotMiddleClick(
                            StoragePresetsFeature.INSTANCE, pageKey, KotlinReflectBridge.unboxInt(slotObj)
                    ))
            );
            Function2 clickCb = (Function2) ComposeStateUtils.remember(
                    composer2,
                    keyInstChanged,
                    () -> (Function2) ((slotObj, rightObj) -> StorageOverlayCallbacks.handleSlotClick(
                            StoragePresetsFeature.INSTANCE, pageKey,
                            KotlinReflectBridge.unboxInt(slotObj), ((Boolean) rightObj).booleanValue()
                    ))
            );
            int gridFlags = 48 | (14 & (dirty >> 3)) | (StoragePageKey.COMPOSE_STABILITY << 6) | (896 & (dirty << 6));
            StorageOverlayView.renderSection(
                    stacks, 18, pageKey, highlightedSlot, dimmedFlags, pulsePairs, ghostStacks,
                    tooltipResolver, null, null, null, 0, null,
                    (OverlayActionCallbacks) cachedDragCallbacks, draggedSlots, middleClickCb, clickCb,
                    composer2, gridFlags, 0, 7936
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeReadPageSlots(
                    pageKey, stacks, searchQuery, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static List<Boolean> buildDimmedFlags(List stacks, String searchQuery) {
        if (searchQuery.isEmpty()) {
            return null;
        }
        List<Boolean> flags = new ArrayList<>(stacks.size());
        for (Object item : stacks) {
            flags.add(!InventorySearchMatcher.INSTANCE.canHandleItemStack((ItemStack) item, searchQuery));
        }
        return flags;
    }

    private static int resolvePendingClickSlot(StoragePageKey pageKey) {
        Pair pendingAux = StoragePresetsFeature.INSTANCE.getUiStateAux();
        if (pendingAux != null && Objects.equals(pendingAux.getFirst(), pageKey)) {
            return ((Number) pendingAux.getSecond()).intValue();
        }
        return -1;
    }

    private static List<Pair<Integer, Long>> collectPagePulses(StoragePageKey pageKey) {
        List<Pair<Integer, Long>> pulses = new ArrayList<>();
        for (Object item : StoragePresetsFeature.INSTANCE.getStateList()) {
            StoragePresetsFeature.PageKeyHolderExtra holderExtra = (StoragePresetsFeature.PageKeyHolderExtra) item;
            if (Objects.equals(holderExtra.getPageKey(), pageKey)) {
                pulses.add(TuplesKt.to(holderExtra.getCount(), holderExtra.getTimestamp()));
            }
        }
        return pulses;
    }

    private static List<PresetItemMatcher> buildEmptySlotMatchers(StoragePageKey pageKey, List stacks) {
        if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(pageKey) != StorageSortAction.AUTO_SORT) {
            return null;
        }
        List configured = (List) StoragePresetsFeature.INSTANCE.getUiStatePrimary().getAlternateObservableMap().get(pageKey);
        if (configured == null) {
            return null;
        }
        List<PresetItemMatcher> matchers = new ArrayList<>(stacks.size());
        for (int idx = 0; idx < stacks.size(); idx++) {
            PresetItemMatcher matcher = (PresetItemMatcher) CollectionsKt.getOrNull(configured, idx);
            matchers.add(matcher != null && ((ItemStack) stacks.get(idx)).isEmpty() ? matcher : null);
        }
        return matchers;
    }

    private static List<ItemStack> buildGhostStacks(List<PresetItemMatcher> emptySlotMatchers) {
        if (emptySlotMatchers == null) {
            return null;
        }
        List<ItemStack> ghosts = new ArrayList<>(emptySlotMatchers.size());
        for (PresetItemMatcher matcher : emptySlotMatchers) {
            ghosts.add(matcher != null ? matcher.getPreviewStack() : null);
        }
        return ghosts;
    }

    private static Collection resolveDraggedSlots(StoragePageKey pageKey) {
        StoragePresetsFeature.PageKeyHolderPrimary dragState = StoragePresetsFeature.INSTANCE.getUiStateFormatted();
        if (dragState != null && Objects.equals(dragState.getPageKey(), pageKey) && dragState.getStateList() != null) {
            return dragState.getStateList();
        }
        return CollectionsKt.emptyList();
    }

    @Composable
    public static void renderEditLayoutPageSlots(StoragePageKey pageKey, int slotCount, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(2061361184);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(composer2, pageKey, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer2.changed(slotCount) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            List configured = (List) StoragePresetsFeature.INSTANCE.getUiStatePrimary().getAlternateObservableMap().get(pageKey);
            List nonNullConfigured = configured != null ? configured : CollectionsKt.emptyList();
            Integer pendingSlot = StoragePresetsFeature.INSTANCE.getUiStateCached() != null
                    ? StoragePresetsFeature.INSTANCE.getUiStatePending()
                    : null;
            List<ItemStack> previewStacks = new ArrayList<>(slotCount);
            List<String> modeBadges = new ArrayList<>(slotCount);
            for (int idx = 0; idx < slotCount; idx++) {
                PresetItemMatcher matcher = pendingSlot != null && idx == pendingSlot
                        ? null
                        : (PresetItemMatcher) CollectionsKt.getOrNull(nonNullConfigured, idx);
                ItemStack preview = matcher != null ? matcher.getPreviewStack() : null;
                previewStacks.add(preview != null ? preview : ItemStack.EMPTY);
                ItemIdentifierType mode = matcher != null ? matcher.getMatchMode() : null;
                modeBadges.add(mode != null ? mode.getLabel() : null);
            }
            int openContextSlot = resolveOpenSlotContextMenu(pageKey);
            Pair<String, StoragePageKey> layoutKey = TuplesKt.to("layout", pageKey);

            boolean keyInstChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(pageKey));
            Object cachedMenuCb = composer2.rememberedValue();
            if (keyInstChanged || cachedMenuCb == Composer.Companion.getEmpty()) {
                cachedMenuCb = (Function2) (slotObj, offsetObj) -> StorageOverlayCallbacks.openSlotContextMenu(
                        StoragePresetsFeature.INSTANCE, pageKey, KotlinReflectBridge.unboxInt(slotObj), (Offset) offsetObj
                );
                composer2.updateRememberedValue(cachedMenuCb);
            }
            Object cachedClickCb = composer2.rememberedValue();
            if (keyInstChanged || cachedClickCb == Composer.Companion.getEmpty()) {
                cachedClickCb = (Function2) (slotObj, rightObj) -> StorageOverlayCallbacks.handleEditLayoutSlotClick(
                        StoragePresetsFeature.INSTANCE, pageKey, KotlinReflectBridge.unboxInt(slotObj), ((Boolean) rightObj).booleanValue()
                );
                composer2.updateRememberedValue(cachedClickCb);
            }
            StorageOverlayView.renderSection(
                    previewStacks, 18, layoutKey, openContextSlot,
                    null, null, null, null, modeBadges, null, null, 0,
                    (Function2) cachedMenuCb, null, null, null, (Function2) cachedClickCb,
                    composer2, 24624 | (StoragePageKey.COMPOSE_STABILITY << 6), 0, 61152
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeEditLayoutSlots(
                    pageKey, slotCount, changed, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static int resolveOpenSlotContextMenu(StoragePageKey pageKey) {
        StoragePresetsFeature.PageKeyHolderFallback fallback = StoragePresetsFeature.INSTANCE.getUiStateCurrent();
        if (fallback != null && Objects.equals(fallback.getPageKey(), pageKey)) {
            return fallback.getCount();
        }
        return -1;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPageCard(StoragePageKey pageKey, String searchQuery, int matchCount, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1534930142);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(composer2, pageKey, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer2.changed(searchQuery) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer2.changed(matchCount) ? 256 : 128;
        }
        if (composer2.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            List pageStacks = (List) StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(pageKey);
            boolean collapsed = StoragePresetsFeature.INSTANCE.getUiStatePrimary().getObservableList().contains(pageKey)
                    || (!searchQuery.isEmpty() && matchCount == 0);
            boolean isOpenPage = Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateExtra(), pageKey);
            boolean isEditingLayout = Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateActive(), pageKey);
            boolean highlightedBorder = isOpenPage || isEditingLayout;

            Modifier cardMod = ClipKt.clip(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(168.0F)),
                    StorageOverlayView.CORNER_SHAPE_PRIMARY
            );
            long cardBgColor;
            if (isEditingLayout) {
                composer2.startReplaceGroup(1894100529);
                cardBgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1894101969);
                cardBgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
            }
            cardMod = ComposeGraphics.backgroundDefault(cardMod, cardBgColor, null, 2);
            float borderDp = ComposeUnits.dp(highlightedBorder ? 1.0F : 0.5F);
            long borderColor;
            if (highlightedBorder) {
                composer2.startReplaceGroup(1894105131);
                borderColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1894106117);
                borderColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            cardMod = ComposeGraphics.border(cardMod, borderDp, borderColor, StorageOverlayView.CORNER_SHAPE_PRIMARY);
            Modifier paddedMod = ComposeLayout.paddingAll(cardMod, ComposeUnits.dp(3.0F));

            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, paddedMod);
            composer2.startReplaceGroup(-1614730791);
            int headerFlags = StoragePageKey.COMPOSE_STABILITY | (14 & dirty) | (7168 & (dirty << 3));
            StorageOverlayView.renderSectionAlt(pageKey, isOpenPage, !searchQuery.isEmpty(), matchCount, composer2, headerFlags);
            if (collapsed && !isEditingLayout) {
                composer2.endReplaceGroup();
            } else {
                SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
                Modifier contentBoxMod = ComposeLayout.heightIn(Modifier.Companion, ComposeUnits.dp(90.0F), 0.0F, 2);
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, contentBoxMod);
                int keyFlags = StoragePageKey.COMPOSE_STABILITY | (14 & dirty);
                if (pageStacks == null) {
                    composer2.startReplaceGroup(559330097);
                    StorageOverlayView.renderSectionPrimary(pageKey, composer2, keyFlags);
                    composer2.endReplaceGroup();
                } else if (isEditingLayout) {
                    composer2.startReplaceGroup(559331485);
                    StorageOverlayView.renderSectionAlt(pageKey, pageStacks.size(), composer2, keyFlags);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(559333149);
                    StorageOverlayView.renderSectionAlt(pageKey, pageStacks, searchQuery, composer2, keyFlags | (896 & (dirty << 3)));
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposePageCard(
                    pageKey, searchQuery, matchCount, changed, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }
}
