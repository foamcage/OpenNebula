package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.IntRect;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.OverlayActionCallbacks;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexProvider;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageMainPanelSection;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageOverlayCallbacks;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StoragePageCardSections;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageSlotGridSection;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

/** Extracted helper routines for {@link StorageOverlayView}. */
final class StorageOverlayViewSections {

    private StorageOverlayViewSections() {
    }

    static void renderSectionSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1605450753);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (StoragePresetsFeature.INSTANCE.isUiStateFallback()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSecondaryIndexOverlay(
                            idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            IntRect overlayBounds = StoragePresetsFeature.INSTANCE.getOverlayBounds();
            long containerSize = StoragePresetsFeature.INSTANCE.getContainerSize();
            int rightMargin = (int) (containerSize >> 32) - overlayBounds.getRight() - 16;
            int cellSizeDp;
            if (rightMargin >= 162) {
                cellSizeDp = 18;
            } else if (rightMargin >= 144) {
                cellSizeDp = 16;
            } else {
                ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
                if (scopeUpdateScope2 != null) {
                    scopeUpdateScope2.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSecondaryIndexOverlay(
                            idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }

            List indexItems = StoragePresetsFeature.INSTANCE.getUiState().getItemsPrimary();
            boolean isOpenIndex = StoragePresetsFeature.INSTANCE.isUiStateNext();
            Float pulseAlpha = StorageOverlayView.resolveFactorForEnabled(
                    Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateAlt(), StorageIndexProvider.INSTANCE), composer2, 0
            );
            Modifier panelMod = ComposeLayout.width(
                    StorageOverlayView.transformModifier(Modifier.Companion, composer2, 6),
                    ComposeUnits.dp((float) (9 * cellSizeDp + 6))
            );
            panelMod = InventoryPanelModifiers.inventoryPanelBackground(panelMod, ComposeUnits.dp(4.0F), composer2, 48);
            float borderDp = ComposeUnits.dp(isOpenIndex ? 1.0F : 0.5F);
            long borderColor;
            if (isOpenIndex) {
                composer2.startReplaceGroup(944936206);
                borderColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(944937192);
                borderColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            panelMod = ComposeLayout.paddingAll(
                    ComposeGraphics.border(panelMod, borderDp, borderColor, StorageOverlayView.CORNER_SHAPE_PRIMARY),
                    ComposeUnits.dp(3.0F)
            );

            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, panelMod);
            composer2.startReplaceGroup(172431113);

            Modifier headerRowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(12.0F)
            );
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, headerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier titleWeightMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object cachedHeaderPress = composer2.rememberedValue();
            if (cachedHeaderPress == Composer.Companion.getEmpty()) {
                cachedHeaderPress = (Function1) boolVal -> StorageOverlayCallbacks.openStorageIndexOnLeftClick(
                        StoragePresetsFeature.INSTANCE, ((Boolean) boolVal).booleanValue()
                );
                composer2.updateRememberedValue(cachedHeaderPress);
            }
            Modifier titleMod = ComposeInteraction.pointerHoverIcon(
                    StorageOverlayView.transformModifierAlt(titleWeightMod, "index", (Function1) cachedHeaderPress),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            long titleColor;
            if (pulseAlpha != null) {
                composer2.startReplaceGroup(2060627676);
                titleColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), pulseAlpha.floatValue());
                composer2.endReplaceGroup();
            } else if (isOpenIndex) {
                composer2.startReplaceGroup(2060629652);
                titleColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2060631378);
                titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Storage", titleMod, titleColor, null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    StorageOverlayView.textStylePrimary, composer2, 6, 12607872, 110584
            );

            composer2.startReplaceGroup(2060636439);
            for (Pair pair : (Iterable<Pair>) StorageIndexSerializer.INSTANCE.transformItems(indexItems)) {
                int buttonSlot = ((Number) pair.component1()).intValue();
                ItemStack buttonStack = (ItemStack) pair.component2();
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);

                Modifier btnSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F));
                Pair<String, Integer> btnKey = TuplesKt.to("button", buttonSlot);
                boolean slotChanged = composer2.changed(buttonSlot);
                Object cachedBtnPress = composer2.rememberedValue();
                if (slotChanged || cachedBtnPress == Composer.Companion.getEmpty()) {
                    cachedBtnPress = (Function1) boolVal -> StorageOverlayCallbacks.clickStorageIndexButton(
                            StoragePresetsFeature.INSTANCE, buttonSlot, ((Boolean) boolVal).booleanValue()
                    );
                    composer2.updateRememberedValue(cachedBtnPress);
                }
                Modifier btnClickMod = ComposeInteraction.pointerHoverIcon(
                        StorageOverlayView.transformModifierAlt(btnSizeMod, btnKey, (Function1) cachedBtnPress),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                );
                boolean stackChanged = composer2.changedInstance(buttonStack);
                Object cachedTooltipStack = composer2.rememberedValue();
                if (stackChanged || cachedTooltipStack == Composer.Companion.getEmpty()) {
                    cachedTooltipStack = (Function0) () -> StorageOverlayCallbacks.identityStack(buttonStack);
                    composer2.updateRememberedValue(cachedTooltipStack);
                }
                Modifier btnOuterMod = ComposeGuiBridge.resolveModifierPrimary(btnClickMod, (Function0) cachedTooltipStack);
                MeasurePolicy btnBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, btnBoxPolicy, btnOuterMod);

                Modifier iconSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F));
                boolean iconStackChanged = composer2.changedInstance(buttonStack);
                Object cachedIconStack = composer2.rememberedValue();
                if (iconStackChanged || cachedIconStack == Composer.Companion.getEmpty()) {
                    cachedIconStack = (Function0) () -> StorageOverlayCallbacks.identityStack(buttonStack);
                    composer2.updateRememberedValue(cachedIconStack);
                }
                BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(iconSizeMod, false, false, null, (Function0) cachedIconStack, 7, null), composer2, 0);
                composer2.endNode();
            }
            composer2.endReplaceGroup();
            composer2.endNode();

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
            if (indexItems.size() < StorageIndexSerializer.INSTANCE.transformCount(26) + 1) {
                composer2.startReplaceGroup(173748519);
                Modifier unreadMod = ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp((float) cellSizeDp)),
                                StorageOverlayView.CORNER_SHAPE_SECONDARY
                        ),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                        null,
                        2
                );
                Object cachedUnreadPress = composer2.rememberedValue();
                if (cachedUnreadPress == Composer.Companion.getEmpty()) {
                    cachedUnreadPress = (Function1) boolVal -> StorageOverlayCallbacks.openStorageIndexOnLeftClick(
                            StoragePresetsFeature.INSTANCE, ((Boolean) boolVal).booleanValue()
                    );
                    composer2.updateRememberedValue(cachedUnreadPress);
                }
                Modifier unreadClickMod = ComposeInteraction.pointerHoverIcon(
                        StorageOverlayView.transformModifierAlt(unreadMod, "index unread", (Function1) cachedUnreadPress),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                );
                MeasurePolicy unreadBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, unreadBoxPolicy, unreadClickMod);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Not read yet, click to open", null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        StorageOverlayView.textStyleSecondary, composer2, 6, 12607488, 114682
                );
                composer2.endNode();
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(174286679);
                composer2.endReplaceGroup();
                List<ItemStack> gridStacks = new ArrayList<>(27);
                for (int i = 0; i < 27; i++) {
                    gridStacks.add((ItemStack) indexItems.get(StorageIndexSerializer.INSTANCE.transformCount(i)));
                }
                Object cachedCellClick = composer2.rememberedValue();
                if (cachedCellClick == Composer.Companion.getEmpty()) {
                    cachedCellClick = (Function2) (number, boolVal) -> StorageOverlayCallbacks.clickStorageIndexCell(
                            StoragePresetsFeature.INSTANCE, KotlinReflectBridge.unboxInt(number), ((Boolean) boolVal).booleanValue()
                    );
                    composer2.updateRememberedValue(cachedCellClick);
                }
                StorageOverlayView.renderSection(
                        gridStacks, cellSizeDp, "index cells", -1,
                        null, null, null, null, null, null, null, 0,
                        null, null, null, null, (Function2) cachedCellClick,
                        composer2, 28032, 1572864, 65504
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope3 = composer2.endRestartGroup();
        if (scopeUpdateScope3 != null) {
            scopeUpdateScope3.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSecondaryIndexOverlay(
                    idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSection(Composer composer2, int idx) {
        StorageMainPanelSection.renderMainOverlayPanel(composer2, idx);
    }

    static void renderSection(
            List list,
            int idx,
            Object obj,
            int offset,
            List list2,
            List list3,
            List list4,
            Function1 callback,
            List list5,
            List list6,
            List list7,
            int step,
            Function2 block,
            OverlayActionCallbacks overlayActionCallbacks,
            Collection collection,
            Function1 callback2,
            Function2 block2,
            Composer composer2,
            int cursor,
            int primaryChanged,
            int defaultFlags
    ) {
        StorageSlotGridSection.renderSlotGrid(
                list, idx, obj, offset, list2, list3, list4, callback,
                list5, list6, list7, step, block, overlayActionCallbacks,
                collection, callback2, block2, composer2, cursor, primaryChanged, defaultFlags
        );
    }

    static Unit composeContentAlt(
            StoragePageKey storagePageKey,
            StorageSortAction storageSortAction,
            List list,
            StoragePresetStore storagePresetStore,
            StoragePresetsFeature presetsInfoFeature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        return StoragePageCardSections.composePageSettingsBody(
                storagePageKey, storageSortAction, list, storagePresetStore, presetsInfoFeature, columnScope, composer, idx
        );
    }

    static void renderSectionAlt(StoragePageKey storagePageKey, List list, String str, Composer composer2, int idx) {
        StoragePageCardSections.renderReadPageSlots(storagePageKey, list, str, composer2, idx);
    }

    static void renderSectionAlt(StoragePageKey storagePageKey, int idx, Composer composer2, int changed) {
        StoragePageCardSections.renderEditLayoutPageSlots(storagePageKey, idx, composer2, changed);
    }

    static void renderSection(StoragePageKey storagePageKey, String str, int idx, Composer composer2, int changed) {
        StoragePageCardSections.renderPageCard(storagePageKey, str, idx, composer2, changed);
    }
}
