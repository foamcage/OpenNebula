package zip.nebula.client.feature.inventoryqol.presets.task;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PageKeyHolder;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotTarget;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class StorageSessionHelpers {

    private StorageSessionHelpers() {
    }

    public static InventoryPreset createNextCapturedPreset(
            StoragePresetsFeature feature,
            List primaryItems,
            Function1 nextIndexFn,
            Function1 nameFormatFn
    ) {
        Set<String> existingNames = new HashSet<>();
        for (Object item : feature.getUiStatePrimary().getPrimaryObservableList()) {
            existingNames.add(((InventoryPreset) item).getName());
        }
        Sequence sequence = SequencesKt.map(SequencesKt.generateSequence(Integer.valueOf(1), nextIndexFn), nameFormatFn);
        for (Object nameObj : KotlinResultUtils.iterable(sequence)) {
            String candidateName = (String) nameObj;
            if (existingNames.contains(candidateName)) {
                continue;
            }
            InventoryPreset captured = InventoryPreset.COMPANION.captureFromInventory(primaryItems, false, candidateName);
            String currentCategoryId = feature.getUiStatePrimary().getTextPrimary();
            String assignedCategory = currentCategoryId != null && feature.getUiStatePrimary().resolveText(currentCategoryId) != null
                    ? currentCategoryId
                    : null;
            InventoryPreset created = InventoryPreset.copyWithDefaults(
                    captured, null, null, null, null, null, false, assignedCategory, 63, null
            );
            StoragePresetStore.invokeWithDefaults(feature.getUiStatePrimary(), created, null, 2, null);
            return created;
        }
        throw new NoSuchElementException("Sequence contains no element matching the predicate.");
    }

    public static PresetCategory createNextCategory(
            StoragePresetsFeature feature,
            Function1 nextIndexFn,
            Function1 nameFormatFn
    ) {
        Set<String> existingNames = new HashSet<>();
        for (Object item : feature.getUiStatePrimary().getSecondaryObservableList()) {
            existingNames.add(((PresetCategory) item).getName());
        }
        Sequence sequence = SequencesKt.map(SequencesKt.generateSequence(Integer.valueOf(1), nextIndexFn), nameFormatFn);
        for (Object nameObj : KotlinResultUtils.iterable(sequence)) {
            String candidateName = (String) nameObj;
            if (!existingNames.contains(candidateName)) {
                PresetCategory created = PresetCategory.COMPANION.create(candidateName);
                feature.getUiStatePrimary().registerTarget(created);
                return created;
            }
        }
        throw new NoSuchElementException("Sequence contains no element matching the predicate.");
    }

    public static void updateHolderSeenAndSecondaryContext(
            AbstractContainerMenu menu,
            PageKeyHolder holder,
            PresetDiffPlan diffPlan,
            StorageOverlayEntry spot,
            ItemStack slotStack,
            boolean cursorWasEmpty
    ) {
        boolean fromStorageOrSeenInv = spot instanceof StoragePageSpot
                || (spot instanceof InvSpot invSpot && holder.getSeenSet().contains(invSpot.getSlot()));
        if (spot instanceof InvSpot invSpot) {
            if (cursorWasEmpty) {
                holder.getSeenSet().remove(invSpot.getSlot());
            } else if (slotStack.isEmpty()) {
                PresetSlotTarget target = diffPlan != null && diffPlan.getSlotTargets() != null
                        ? (PresetSlotTarget) diffPlan.getSlotTargets().get(spot)
                        : null;
                boolean markTemporarySeen = target == null
                        || (holder.isEnabledSecondary()
                                && (diffPlan == null || !diffPlan.needsItemAtSlot(spot, slotStack, ItemStackKey.COMPANION.of(menu.getCarried()))));
                if (markTemporarySeen) {
                    holder.getSeenSet().add(invSpot.getSlot());
                }
            }
        }
        if (!slotStack.isEmpty()) {
            holder.setContextSecondary(spot);
            holder.setEnabledSecondary(fromStorageOrSeenInv);
        }
    }

    public static void recordCustomInventoryClickPulse(
            List pulseStateList,
            StorageOverlayEntry spot,
            ItemStack slotStack,
            boolean cursorWasEmpty
    ) {
        if (!(spot instanceof StoragePageSpot pageSpot) || !CustomInventoryFeature.INSTANCE.isReady()) {
            return;
        }
        if (!CustomInventoryFeature.INSTANCE.canHandleContainerInput(ContainerInput.PICKUP, 0, !slotStack.isEmpty(), !cursorWasEmpty)) {
            return;
        }
        long nowNanos = System.nanoTime();
        CollectionsKt.removeAll(
                pulseStateList,
                extra -> StoragePresetsFeature.matchesTimestamp(nowNanos, (StoragePresetsFeature.PageKeyHolderExtra) extra)
        );
        pulseStateList.add(new StoragePresetsFeature.PageKeyHolderExtra(pageSpot.getKey(), pageSpot.getIndex(), nowNanos));
    }

    public static StorageOverlayEntry resolveHoveredStorageEntry(
            StoragePageKey activePageKey,
            boolean vanillaMode,
            StoragePageSpot overlayHoveredSpot
    ) {
        Screen currentScreen = MinecraftAccessor.getInstance().gui.screen();
        if (!(currentScreen instanceof ContainerScreen containerScreen)) {
            return null;
        }
        Slot hoveredSlot = ((AbstractContainerScreenAccessor) containerScreen).nebulaClient$getHoveredSlot();
        if (hoveredSlot != null && hoveredSlot.container instanceof Inventory) {
            if (activePageKey == null) {
                return null;
            }
            int slotIdx = hoveredSlot.getContainerSlot();
            return slotIdx >= 0 && slotIdx < 36 ? new InvSpot(slotIdx) : null;
        }
        if (!vanillaMode) {
            return overlayHoveredSpot;
        }
        if (activePageKey == null || hoveredSlot == null) {
            return null;
        }
        int storageIndex = hoveredSlot.index - 9;
        return storageIndex >= 0 && hoveredSlot.index < ((ChestMenu) containerScreen.getMenu()).getRowCount() * 9
                ? new StoragePageSpot(activePageKey, storageIndex)
                : null;
    }

    public static void syncStorageIndexMenu(StoragePresetsFeature feature, ChestMenu chestMenu) {
        Map indexMap = StorageIndexSerializer.INSTANCE.resolveLookupMapForChestMenu(chestMenu);
        if (indexMap == null) {
            return;
        }
        feature.getUiState().applyLookupMap(indexMap);
        Container container = chestMenu.getContainer();
        int size = container.getContainerSize();
        List<ItemStack> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            items.add(container.getItem(i));
        }
        feature.getUiState().applyItems(items);
    }

    public static List<ItemStack> snapshotMenuSlots(AbstractContainerMenu menu) {
        List<ItemStack> copies = new ArrayList<>(menu.slots.size());
        for (Slot slot : menu.slots) {
            copies.add(slot.getItem().copy());
        }
        return copies;
    }

    public static void recordMenuDiffIntoHolder(
            AbstractContainerMenu menu,
            List<ItemStack> beforeStacks,
            StoragePresetsFeature.AbstractContainerMenuHolder menuHolder
    ) {
        for (int index = 0; index < beforeStacks.size(); index++) {
            ItemStack after = menu.slots.get(index).getItem();
            if (!ItemStack.matches(after, beforeStacks.get(index))) {
                menuHolder.getCacheMap().put(index, after.copy());
            }
        }
        menuHolder.setItemStack(menu.getCarried().copy());
        menuHolder.setTimestamp(System.currentTimeMillis() + 1500L);
    }

    public static StoragePageKey findPageMatchingPredicate(StoragePresetsFeature feature, Function1 predicate) {
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            List stacks = (List) feature.getUiState().getObservableMap().get(pageKey);
            if (stacks == null) {
                continue;
            }
            for (Object item : stacks) {
                ItemStack stack = (ItemStack) item;
                if (!stack.isEmpty() && (Boolean) predicate.invoke(stack)) {
                    return pageKey;
                }
            }
        }
        return null;
    }

    public static int decrementClearCounter(int currentCount) {
        return RangesKt.coerceAtLeast(currentCount - 1, 0);
    }

    public static void openInventoryScreenIfPlayerPresent() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            MinecraftAccessor.getInstance().gui.setScreen(new InventoryScreen(player));
        }
    }

    public static int unboxInt(Object number) {
        return KotlinReflectBridge.unboxInt(number);
    }
}
