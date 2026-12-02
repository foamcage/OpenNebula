package zip.nebula.client.feature.inventoryqol.presets.task;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.NamedStorageEntry;
import zip.nebula.client.feature.inventoryqol.presets.PageKeyHolder;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlot;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotTarget;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsTasks;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class StorageHelperRoutines {

    private StorageHelperRoutines() {
    }

    public static Pair<StorageOverlayEntry, Integer> findEmptyFallbackDropTarget(
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey,
            PageKeyHolder holder
    ) {
        List<Pair<StorageOverlayEntry, Integer>> candidates = new ArrayList<>();
        StorageOverlayEntry origin = holder.getContextPrimary();
        if (origin != null) {
            Integer originMenuIndex = resolveOriginMenuSlotIndex(menu, currentPageKey, origin);
            if (originMenuIndex != null) {
                candidates.add(TuplesKt.to(origin, originMenuIndex));
            }
        }
        for (Slot slot : menu.slots) {
            if (slot.container instanceof Inventory) {
                int containerSlot = slot.getContainerSlot();
                if (containerSlot >= 9 && containerSlot < 36) {
                    candidates.add(TuplesKt.to(new InvSpot(containerSlot), slot.index));
                }
            }
        }
        if (currentPageKey != null && menu instanceof ChestMenu chestMenu) {
            int storageSlots = chestMenu.getRowCount() * 9 - 9;
            for (int idx = 0; idx < storageSlots; idx++) {
                candidates.add(TuplesKt.to(new StoragePageSpot(currentPageKey, idx), 9 + idx));
            }
        }
        for (Pair<StorageOverlayEntry, Integer> pair : candidates) {
            int menuIdx = pair.component2();
            if (menuIdx < menu.slots.size() && menu.slots.get(menuIdx).getItem().isEmpty()) {
                return pair;
            }
        }
        return null;
    }

    private static Integer resolveOriginMenuSlotIndex(
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey,
            StorageOverlayEntry origin
    ) {
        return switch ((Object) origin) {
            case StoragePageSpot pageSpot -> Objects.equals(pageSpot.getKey(), currentPageKey) ? 9 + pageSpot.getIndex() : null;
            case InvSpot invSpot -> {
                for (Slot slot : menu.slots) {
                    if (slot.container instanceof Inventory && slot.getContainerSlot() == invSpot.getSlot()) {
                        yield slot.index;
                    }
                }
                yield null;
            }
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    public static InventoryPreset resolvePresetForKeybind(StoragePresetsFeature feature, Key key, int modifiers) {
        PresetCategory matchedCategory = findCategoryByKeybind(feature, key, modifiers);
        if (matchedCategory != null) {
            List categoryPresets = feature.getUiStatePrimary().resolveItems(matchedCategory.getId());
            if (categoryPresets.isEmpty()) {
                return null;
            }
            String lastActiveId = feature.getUiStatePrimary().getText();
            for (int idx = 0; idx < categoryPresets.size(); idx++) {
                InventoryPreset preset = (InventoryPreset) categoryPresets.get(idx);
                if (Objects.equals(preset.getId(), lastActiveId)) {
                    return (InventoryPreset) categoryPresets.get((idx + 1) % categoryPresets.size());
                }
            }
            return (InventoryPreset) CollectionsKt.first(categoryPresets);
        }
        for (Object item : feature.getUiStatePrimary().getPrimaryObservableList()) {
            InventoryPreset preset = (InventoryPreset) item;
            Keybind keybind = preset.getKey();
            if (keybind != null && keybind.isKey(key, modifiers)) {
                return preset;
            }
        }
        return null;
    }

    private static PresetCategory findCategoryByKeybind(StoragePresetsFeature feature, Key key, int modifiers) {
        for (Object item : feature.getUiStatePrimary().getSecondaryObservableList()) {
            PresetCategory category = (PresetCategory) item;
            Keybind keybind = category.getKey();
            if (keybind != null && keybind.isKey(key, modifiers)) {
                return category;
            }
        }
        return null;
    }

    public static String findMatcherLocationLabel(StoragePresetsFeature feature, PresetItemMatcher matcher) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && player.getInventory() != null) {
            Inventory inventory = player.getInventory();
            for (int slot = 0; slot < 36; slot++) {
                if (matcher.matches(inventory.getItem(slot))) {
                    return "your inventory";
                }
            }
        }
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            List stacks = (List) feature.getUiState().getObservableMap().get(pageKey);
            if (stacks != null && containsMatchingStack(stacks, matcher)) {
                return feature.getUiStatePrimary().getText(pageKey);
            }
        }
        return null;
    }

    private static boolean containsMatchingStack(List stacks, PresetItemMatcher matcher) {
        for (Object item : stacks) {
            if (matcher.matches((ItemStack) item)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasAnyConfiguredSortPage(StoragePresetsFeature feature) {
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            if (feature.getUiStatePrimary().getNONEEnum(pageKey) != StorageSortAction.NONE) {
                return true;
            }
        }
        return false;
    }

    public static void logPutAwayCompletion(
            PageKeyHolder holder,
            StoragePresetsFeature.PageSpotHolder pageSpotHolder,
            String stopReason
    ) {
        List<String> builder = CollectionsKt.createListBuilder();
        if (pageSpotHolder.getCount() > 0) {
            builder.add(pageSpotHolder.getCount() + " items had no room in their reserved slots");
        }
        if (holder.isEnabledExtra()) {
            builder.add("some items stayed because no main inventory slot was free to carry them");
        }
        List<String> notes = CollectionsKt.build(builder);

        String baseMessage;
        if (Objects.equals(stopReason, "stopped")) {
            baseMessage = "Stopped putting items away after " + holder.getCountExtra() + " clicks";
        } else if (stopReason != null) {
            baseMessage = "Stopped putting items away: " + stopReason;
        } else if (pageSpotHolder.getPageSpot() != null) {
            if (notes.isEmpty()) {
                return;
            }
            baseMessage = "Couldn't bring the item";
        } else {
            baseMessage = holder.getCountExtra() == 0
                    ? "Nothing to put away"
                    : "Put items away, " + holder.getCountExtra() + " clicks";
        }

        String fullMessage = StoragePlanTaskSteps.appendCapitalizedNotes(baseMessage, notes);
        if (stopReason == null && notes.isEmpty()) {
            NebulaChatLogger.processText("Storage", fullMessage);
        } else {
            NebulaChatLogger.processTextPrimary("Storage", fullMessage);
        }
        NebulaChatLogger.logText("Storage", "Put Away ended after " + holder.getCount() + " page visits");
    }

    public static int computeActivePageBudget(StoragePresetsFeature feature, PageKeyHolder holder) {
        if (holder.getPageKey() != null) {
            return 1;
        }
        int count = 0;
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            if (holder.isEnabled() || feature.getUiStatePrimary().getNONEEnum(pageKey) != StorageSortAction.NONE) {
                count++;
            }
        }
        return Math.max(1, count);
    }

    public static void populateLeftoverInventorySlots(
            StoragePresetsFeature feature,
            LocalPlayer player,
            PageKeyHolder holder
    ) {
        for (Entry entry : (Iterable<Entry>) feature.getUiStatePrimary().getEntryMap().entrySet()) {
            int expectedSlot = ((Number) entry.getKey()).intValue();
            ItemStack expectedStack = (ItemStack) entry.getValue();
            Integer matchedSlot = findLeftoverStackSlot(player, holder, expectedSlot, expectedStack);
            if (matchedSlot != null) {
                holder.getSeenSet().add(matchedSlot);
            }
        }
        if (!holder.getSeenSet().isEmpty()) {
            NebulaChatLogger.logText(
                    "Storage",
                    "Putting back " + holder.getSeenSet().size() + " stacks an earlier run left in the inventory"
            );
        }
        feature.getUiStatePrimary().resetState();
    }

    private static Integer findLeftoverStackSlot(
            LocalPlayer player,
            PageKeyHolder holder,
            int expectedSlot,
            ItemStack expectedStack
    ) {
        if (ItemStack.matches(player.getInventory().getItem(expectedSlot), expectedStack)) {
            return expectedSlot;
        }
        String secondaryKey = SkyBlockItemUtils.resolveTextSecondary(expectedStack);
        if (secondaryKey.isEmpty()) {
            return null;
        }
        for (int slot = 0; slot < 36; slot++) {
            if (slot != 8
                    && !holder.getSeenSet().contains(slot)
                    && Objects.equals(SkyBlockItemUtils.resolveTextSecondary(player.getInventory().getItem(slot)), secondaryKey)) {
                return slot;
            }
        }
        return null;
    }

    public static Integer findEmptyInventoryMenuSlotIndex(ChestMenu chestMenu) {
        List<Slot> emptyInvSlots = new ArrayList<>();
        for (Slot slot : chestMenu.slots) {
            if (slot.container instanceof Inventory) {
                int containerSlot = slot.getContainerSlot();
                if (containerSlot >= 0 && containerSlot < 36 && containerSlot != 8 && !slot.hasItem()) {
                    emptyInvSlots.add(slot);
                }
            }
        }
        for (Slot slot : emptyInvSlots) {
            if (slot.getContainerSlot() >= 9) {
                return slot.index;
            }
        }
        Slot fallback = (Slot) CollectionsKt.firstOrNull(emptyInvSlots);
        return fallback != null ? fallback.index : null;
    }

    public static int findMatchingHotbarKeyIndex(KeyEvent keyEvent) {
        KeyMapping[] hotbarKeys = MinecraftAccessor.getInstance().options.keyHotbarSlots;
        for (int idx = 0; idx < hotbarKeys.length; idx++) {
            if (hotbarKeys[idx].matches(keyEvent)) {
                return idx;
            }
        }
        return -1;
    }

    public static boolean hasPendingDiffChanges(
            StoragePresetsFeature feature,
            PresetDiffPlan diffPlan,
            LocalPlayer player
    ) {
        for (Entry entry : (Iterable<Entry>) diffPlan.getSlotTargets().entrySet()) {
            StorageOverlayEntry spot = (StorageOverlayEntry) entry.getKey();
            PresetSlotTarget target = (PresetSlotTarget) entry.getValue();
            ItemStack current = resolveLiveOrCachedStack(feature, player, spot);
            if (diffPlan.shouldClearSlot(spot, current)) {
                return true;
            }
            ItemStackKey targetKey = target.getItemKey();
            if (targetKey != null && diffPlan.needsItemAtSlot(spot, current, targetKey)) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack resolveLiveOrCachedStack(
            StoragePresetsFeature feature,
            LocalPlayer player,
            StorageOverlayEntry spot
    ) {
        return switch ((Object) spot) {
            case StoragePageSpot pageSpot -> {
                List stacks = (List) feature.getUiState().getObservableMap().get(pageSpot.getKey());
                ItemStack stack = stacks != null ? (ItemStack) CollectionsKt.getOrNull(stacks, pageSpot.getIndex()) : null;
                yield stack != null ? stack : ItemStack.EMPTY;
            }
            case InvSpot invSpot -> player.getInventory().getItem(invSpot.getSlot());
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    public static Pair<StoragePresetsFeature.ContainerScreenHolder, Integer> computeAdjacentPageArrow(
            StoragePresetsFeature.ContainerScreenHolder holder,
            NamedStorageEntry targetEntry,
            AbstractContainerMenu activeSyncedMenu
    ) {
        if (!(holder.getContext() instanceof StoragePageKey currentKey)
                || !(targetEntry instanceof StoragePageKey targetKey)) {
            return null;
        }
        if (currentKey.getType() != targetKey.getType()
                || holder.getChestMenu() != activeSyncedMenu
                || !holder.getChestMenu().getCarried().isEmpty()) {
            return null;
        }
        boolean forward;
        if (targetKey.getNumber() == currentKey.getNumber() + 1) {
            forward = true;
        } else if (targetKey.getNumber() == currentKey.getNumber() - 1) {
            forward = false;
        } else {
            return null;
        }
        Integer arrowSlot = StorageIndexSerializer.INSTANCE.resolveNextPage(holder.getChestMenu(), forward);
        return arrowSlot != null ? TuplesKt.to(holder, arrowSlot) : null;
    }

    public static boolean matchesEntries(
            ArrayList list,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            ItemStack stack
    ) {
        if (stack.isEmpty()) {
            return true;
        }
        ItemStackKey stackKey = ItemStackKey.COMPANION.of(stack);
        List destinations = StoragePresetsTasks.resolveItemsForEntries(list, diffPlan, menu, stackKey);
        for (Object item : destinations) {
            Pair pair = (Pair) item;
            ItemStack destStack = StoragePresetsTasks.computeMenuSlotStack(menu, ((Number) pair.component2()).intValue());
            if (destStack.isEmpty() || Objects.equals(ItemStackKey.COMPANION.of(destStack), stackKey)) {
                return true;
            }
        }
        return false;
    }

    public static InventoryPreset buildMergedInventoryPreset(
            boolean clearMainSlots,
            List inventoryItems,
            InventoryPreset basePreset
    ) {
        InventoryPreset captured = clearMainSlots
                ? null
                : InventoryPreset.COMPANION.captureFromInventory(inventoryItems, false, basePreset.getName());
        List<PresetSlot> mergedSlots = new ArrayList<>(36);
        for (int slotIdx = 0; slotIdx < 36; slotIdx++) {
            if (slotIdx < 9) {
                mergedSlots.add(basePreset.getSlotOrAny(slotIdx));
            } else {
                PresetSlot capturedSlot = captured != null ? captured.getSlotOrAny(slotIdx) : null;
                mergedSlots.add(capturedSlot != null ? capturedSlot : PresetSlot.COMPANION.getPresetSlot());
            }
        }
        return InventoryPreset.copyWithDefaults(basePreset, null, null, mergedSlots, null, null, false, null, 123, null);
    }
}
