package zip.nebula.client.feature.inventoryqol.presets.ui.inventory;

import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlot;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotMatchMode;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class InventoryPresetSlotsAndPetsSections {

    private InventoryPresetSlotsAndPetsSections() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPresetSlotsCard(InventoryPreset preset, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1433387529);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, preset, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            StoragePresetsFeature feature = StoragePresetsFeature.INSTANCE;
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            Integer pendingDragSlot = feature.getUiStateCached() != null ? feature.getUiStatePending() : null;
            StoragePresetsFeature.TimestampHolder menuHolder = feature.getUiStateFinal();
            int openMenuSlot = menuHolder != null ? menuHolder.getCount() : -1;
            ItemStack skyBlockMenuStack = resolveHotbarSlot8Stack();

            Modifier cardMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                            ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(190.0F)),
                            StorageOverlayView.getCORNER_SHAPE_PRIMARY()
                    ),
                    ComposeGraphics.colorWithAlpha(primaryColor, 0.06F),
                    null,
                    2
            );
            cardMod = ComposeLayout.paddingAll(
                    ComposeGraphics.border(cardMod, ComposeUnits.dp(1.0F), primaryColor, StorageOverlayView.getCORNER_SHAPE_PRIMARY()),
                    ComposeUnits.dp(5.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardMod);
            composer2.startReplaceGroup(-239673951);

            Pair[] groups = new Pair[]{
                    TuplesKt.to(InventoryPresetsView.items, 4),
                    TuplesKt.to(InventoryPresetsView.itemsPrimary, 0)
            };
            for (Pair group : CollectionsKt.listOf(groups)) {
                List slotIndices = (List) group.component1();
                int spacerAfterDp = ((Number) group.component2()).intValue();
                renderPresetSlotGroup(preset, slotIndices, pendingDragSlot, openMenuSlot, skyBlockMenuStack, feature, composer2);
                if (spacerAfterDp > 0) {
                    composer2.startReplaceGroup(-239648448);
                    SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp((float) spacerAfterDp)), composer2, 0);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1160862497);
                    composer2.endReplaceGroup();
                }
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePresetSlotsCard(
                    preset, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    private static void renderPresetSlotGroup(
            InventoryPreset preset,
            List slotIndices,
            Integer pendingDragSlot,
            int openMenuSlot,
            ItemStack skyBlockMenuStack,
            StoragePresetsFeature feature,
            Composer composer
    ) {
        List<PresetSlot> slots = new ArrayList<>(slotIndices.size());
        List<ItemStack> stacks = new ArrayList<>(slotIndices.size());
        List<String> badges = new ArrayList<>(slotIndices.size());
        List<Boolean> crossFlags = new ArrayList<>(slotIndices.size());
        List<Boolean> blockedFlags = new ArrayList<>(slotIndices.size());

        for (Object slotObj : slotIndices) {
            int slotNum = ((Number) slotObj).intValue();
            PresetSlot slot = pendingDragSlot != null && slotNum == pendingDragSlot
                    ? PresetSlot.COMPANION.getPresetSlot()
                    : preset.getSlotOrAny(slotNum);
            slots.add(slot);

            ItemStack preview;
            if (slotNum == 8) {
                preview = skyBlockMenuStack;
            } else {
                PresetItemMatcher matcher = slot.getItem();
                preview = matcher != null && matcher.getPreviewStack() != null ? matcher.getPreviewStack() : ItemStack.EMPTY;
            }
            stacks.add(preview);

            PresetItemMatcher matcher = slot.getItem();
            ItemIdentifierType mode = matcher != null ? matcher.getMatchMode() : null;
            badges.add(mode != null ? mode.getLabel() : null);
            crossFlags.add(slot.getRule() == PresetSlotMatchMode.EMPTY);
            blockedFlags.add(slotNum == 8);
        }

        Pair<String, Object> gridKey = TuplesKt.to("preset", CollectionsKt.first(slotIndices));
        int highlightedCell = slotIndices.indexOf(openMenuSlot);

        boolean listChanged = composer.changedInstance(slotIndices);
        Object cachedMenuCb = composer.rememberedValue();
        if (listChanged || cachedMenuCb == Composer.Companion.getEmpty()) {
            cachedMenuCb = (Function2) (number, offset) -> InventoryPresetsCallbacks.openPresetSlotContextMenu(
                    feature, slotIndices, KotlinReflectBridge.unboxInt(number), (Offset) offset
            );
            composer.updateRememberedValue(cachedMenuCb);
        }
        boolean listChanged2 = composer.changedInstance(slotIndices);
        Object cachedClickCb = composer.rememberedValue();
        if (listChanged2 || cachedClickCb == Composer.Companion.getEmpty()) {
            cachedClickCb = (Function2) (number, boolVal) -> InventoryPresetsCallbacks.handlePresetSlotClick(
                    feature, slotIndices, KotlinReflectBridge.unboxInt(number), ((Boolean) boolVal).booleanValue()
            );
            composer.updateRememberedValue(cachedClickCb);
        }
        StorageOverlayView.renderSection(
                stacks, 20, gridKey, highlightedCell,
                null, null, null, null,
                badges, crossFlags, blockedFlags, 0,
                (Function2) cachedMenuCb, null, null, null, (Function2) cachedClickCb,
                composer, 24624, 0, 59616
        );
    }

    private static ItemStack resolveHotbarSlot8Stack() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
                ItemStack stack = inventory.getItem(8);
                if (stack != null) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPetSelectorCard(InventoryPreset preset, String searchQuery, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1401073585);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, preset, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(searchQuery) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            SkyBlockPet selectedPet = PetsFeature.INSTANCE.resolveContextForLabel(preset.getPet());
            List<SkyBlockPet> matchingPets = filterPetsBySearch(searchQuery);

            Modifier cardMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            StorageOverlayView.getCORNER_SHAPE_PRIMARY()
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F),
                    null,
                    2
            );
            cardMod = ComposeLayout.paddingAll(
                    ComposeGraphics.border(
                            cardMod,
                            ComposeUnits.dp(0.5F),
                            ThemeColors.INSTANCE.divider(composer2, 6),
                            StorageOverlayView.getCORNER_SHAPE_PRIMARY()
                    ),
                    ComposeUnits.dp(5.0F)
            );
            Vertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(3.0F));
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(spacing, start, composer2, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardMod);
            composer2.startReplaceGroup(-1830843440);

            Modifier headerRowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(12.0F)
            );
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, headerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Pet",
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(34.0F)),
                    ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.getTextStyleSecondary(), composer2, 54, 24576, 114680
            );
            String petLabel;
            if (selectedPet != null && selectedPet.getName() != null) {
                petLabel = selectedPet.getName();
            } else {
                petLabel = preset.getPet() != null ? "Not in the cache" : "None";
            }
            long petColor;
            if (selectedPet != null) {
                composer2.startReplaceGroup(-1620886400);
                petColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1620885470);
                petColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    petLabel,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    petColor,
                    null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    StorageOverlayView.getTextStylePrimary(), composer2, 0, 24960, 110584
            );
            composer2.endNode();

            if (matchingPets.isEmpty()) {
                composer2.startReplaceGroup(-1830287797);
                String emptyMsg = searchQuery.isEmpty()
                        ? "Open your Pets menu once so Nebula knows your pets."
                        : "No pets match.";
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        emptyMsg, null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        StorageOverlayView.getTextStyleSecondary(), composer2, 0, 0, 131066
                );
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1830043703);
                composer2.endReplaceGroup();
                List<ItemStack> petStacks = new ArrayList<>(matchingPets.size());
                int selectedIdx = -1;
                for (int i = 0; i < matchingPets.size(); i++) {
                    SkyBlockPet pet = matchingPets.get(i);
                    petStacks.add(pet.getItemStack());
                    if (selectedIdx < 0 && Objects.equals(pet.getUniqueId(), preset.getPet())) {
                        selectedIdx = i;
                    }
                }
                Pair<String, String> gridKey = TuplesKt.to("pets", preset.getId());
                boolean clickChanged = ((dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(preset)))
                        | composer2.changedInstance(matchingPets);
                Object cachedClick = composer2.rememberedValue();
                if (clickChanged || cachedClick == Composer.Companion.getEmpty()) {
                    cachedClick = (Function2) (number, boolVal) -> InventoryPresetsCallbacks.togglePresetPetSelection(
                            StoragePresetsFeature.INSTANCE, preset, matchingPets,
                            KotlinReflectBridge.unboxInt(number), ((Boolean) boolVal).booleanValue()
                    );
                    composer2.updateRememberedValue(cachedClick);
                }
                StorageOverlayView.renderSection(
                        petStacks, 20, gridKey, -1,
                        null, null, null, null, null, null, null, selectedIdx,
                        null, null, null, null, (Function2) cachedClick,
                        composer2, 27696, 0, 63456
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposePetSelectorCard(
                    preset, searchQuery, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static List<SkyBlockPet> filterPetsBySearch(String query) {
        List<SkyBlockPet> matched = new ArrayList<>();
        for (Object item : PetsFeature.INSTANCE.getItems()) {
            SkyBlockPet pet = (SkyBlockPet) item;
            if (query.isEmpty()
                    || StringsKt.contains(pet.getName(), query, true)
                    || StringsKt.contains(pet.getCategory(), query, true)
                    || StringsKt.contains(KotlinStdlib.replaceChar(pet.getTier(), '_', ' ', false, 4), query, true)) {
                matched.add(pet);
            }
        }
        return matched;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeCategoryPickerBody(
            InventoryPreset preset,
            StoragePresetsFeature feature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            boolean presetChanged = composer.changedInstance(preset);
            Object cachedNone = composer.rememberedValue();
            if (presetChanged || cachedNone == Composer.Companion.getEmpty()) {
                cachedNone = (Function0) () -> InventoryPresetsCallbacks.clearPresetCategory(feature, preset);
                composer.updateRememberedValue(cachedNone);
            }
            StorageOverlayView.renderSection("No category", preset.getCategory() == null, false, (Function0) cachedNone, composer, 6, 4);

            for (PresetCategory category : (Iterable<PresetCategory>) feature.getUiStatePrimary().getSecondaryObservableList()) {
                boolean pairChanged = composer.changedInstance(preset) | composer.changedInstance(category);
                Object cachedSelect = composer.rememberedValue();
                if (pairChanged || cachedSelect == Composer.Companion.getEmpty()) {
                    cachedSelect = (Function0) () -> InventoryPresetsCallbacks.assignPresetCategory(feature, preset, category);
                    composer.updateRememberedValue(cachedSelect);
                }
                StorageOverlayView.renderSection(
                        category.getName(),
                        Objects.equals(preset.getCategory(), category.getId()),
                        false,
                        (Function0) cachedSelect,
                        composer,
                        0,
                        4
                );
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderEditorSettingsCard(InventoryPreset preset, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1732369427);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, preset, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            SnapshotStateList categories = StoragePresetsFeature.INSTANCE.getUiStatePrimary().getSecondaryObservableList();
            Object cachedAnchor = composer2.rememberedValue();
            if (cachedAnchor == Composer.Companion.getEmpty()) {
                cachedAnchor = new Offset[]{ComposeUnits.offsetBox(ComposeUnits.offsetZero())};
                composer2.updateRememberedValue(cachedAnchor);
            }
            Offset[] anchorHolder = (Offset[]) cachedAnchor;

            Modifier cardMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            StorageOverlayView.getCORNER_SHAPE_PRIMARY()
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F),
                    null,
                    2
            );
            cardMod = ComposeLayout.paddingAll(
                    ComposeGraphics.border(
                            cardMod,
                            ComposeUnits.dp(0.5F),
                            ThemeColors.INSTANCE.divider(composer2, 6),
                            StorageOverlayView.getCORNER_SHAPE_PRIMARY()
                    ),
                    ComposeUnits.dp(5.0F)
            );
            Vertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(3.0F));
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(spacing, start, composer2, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardMod);

            InventoryPresetsView.renderSectionExtra(
                    "Name",
                    ComposableLambdaKt.rememberComposableLambda(
                            1973289919,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePresetNameFieldSlot(
                                    preset, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    54
            );
            InventoryPresetsView.renderSectionExtra(
                    "Key",
                    ComposableLambdaKt.rememberComposableLambda(
                            327722024,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePresetKeybindField(
                                    StoragePresetsFeature.INSTANCE, preset, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    54
            );
            InventoryPresetsView.renderSectionExtra(
                    "Type",
                    ComposableLambdaKt.rememberComposableLambda(
                            -423827129,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePresetTypeToggleRow(
                                    preset, StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    54
            );
            InventoryPresetsView.renderSectionExtra(
                    "Category",
                    ComposableLambdaKt.rememberComposableLambda(
                            -1175376282,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePresetCategoryPickerField(
                                    anchorHolder, StoragePresetsFeature.INSTANCE, preset, categories,
                                    (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    54
            );
            InventoryPresetsView.renderSectionExtra(
                    "Pinned",
                    ComposableLambdaKt.rememberComposableLambda(
                            -1926925435,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePresetPinnedSwitchRow(
                                    preset, StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    54
            );
            StorageOverlayView.renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            1506432784,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composePresetDuplicateDeleteRow(
                                    preset, StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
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
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeEditorSettingsCard(
                    preset, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }
}
