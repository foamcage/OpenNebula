package zip.nebula.client.feature.inventoryqol.presets.task;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.PageKeyHolder;
import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotTarget;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsTasks;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;

public final class StoragePhaseTaskSteps {

    private StoragePhaseTaskSteps() {
    }

    public static ArrayList<Pair<StorageOverlayEntry, Integer>> collectMenuSlotEntries(
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey
    ) {
        ArrayList<Pair<StorageOverlayEntry, Integer>> entries = new ArrayList<>();
        if (currentPageKey != null && menu instanceof ChestMenu chestMenu) {
            int storageSlotCount = chestMenu.getRowCount() * 9 - 9;
            for (int idx = 0; idx < storageSlotCount; idx++) {
                entries.add(TuplesKt.to(new StoragePageSpot(currentPageKey, idx), 9 + idx));
            }
        }
        for (Slot slot : menu.slots) {
            if (slot.container instanceof Inventory) {
                int containerSlot = slot.getContainerSlot();
                if (containerSlot >= 0 && containerSlot < 36 && containerSlot != 8) {
                    entries.add(TuplesKt.to(new InvSpot(containerSlot), slot.index));
                }
            }
        }
        return entries;
    }

    public static Pair<StorageOverlayEntry, Integer> findFreeMainInvPair(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            PageKeyHolder holder
    ) {
        if (holder.getPageKey() != null) {
            return null;
        }
        for (Pair<StorageOverlayEntry, Integer> pair : entries) {
            StorageOverlayEntry spot = pair.component1();
            int menuIndex = pair.component2();
            if (spot instanceof InvSpot invSpot
                    && invSpot.getSlot() >= 9
                    && StoragePresetsTasks.computeMenuSlotStack(menu, menuIndex).isEmpty()
                    && diffPlan.getSlotTargets().get(spot) == null) {
                return pair;
            }
        }
        return null;
    }

    public static Pair<StorageOverlayEntry, Integer> findOriginEmptyInvPair(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            AbstractContainerMenu menu,
            PageKeyHolder holder
    ) {
        if (!(holder.getContextPrimary() instanceof InvSpot originSpot)) {
            return null;
        }
        for (Pair<StorageOverlayEntry, Integer> pair : entries) {
            if (Objects.equals(pair.component1(), originSpot)
                    && StoragePresetsTasks.computeMenuSlotStack(menu, pair.component2()).isEmpty()) {
                return pair;
            }
        }
        return null;
    }

    public static Pair<StorageOverlayEntry, Integer> selectCarriedTargetPair(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            ItemStackKey carriedKey,
            Pair<StorageOverlayEntry, Integer> fallbackFreePair
    ) {
        List candidates = StoragePresetsTasks.resolveItemsForEntries(entries, diffPlan, menu, carriedKey);
        for (Object item : candidates) {
            Pair<StorageOverlayEntry, Integer> pair = (Pair<StorageOverlayEntry, Integer>) item;
            ItemStack slotStack = StoragePresetsTasks.computeMenuSlotStack(menu, pair.component2());
            if (!slotStack.isEmpty() && Objects.equals(ItemStackKey.COMPANION.of(slotStack), carriedKey)) {
                return pair;
            }
        }
        for (Object item : candidates) {
            Pair<StorageOverlayEntry, Integer> pair = (Pair<StorageOverlayEntry, Integer>) item;
            if (StoragePresetsTasks.computeMenuSlotStack(menu, pair.component2()).isEmpty()) {
                return pair;
            }
        }
        for (Object item : candidates) {
            Pair<StorageOverlayEntry, Integer> pair = (Pair<StorageOverlayEntry, Integer>) item;
            ItemStack slotStack = StoragePresetsTasks.computeMenuSlotStack(menu, pair.component2());
            if (fallbackFreePair != null || StoragePresetsTasks.matchesEntries(entries, diffPlan, menu, slotStack)) {
                return pair;
            }
        }
        return null;
    }

    public static Pair<Integer, Integer> findHotbarSwapAction(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu
    ) {
        for (Pair<StorageOverlayEntry, Integer> targetPair : entries) {
            if (!(targetPair.component1() instanceof InvSpot targetSpot) || targetSpot.getSlot() >= 9) {
                continue;
            }
            PresetSlotTarget slotTarget = (PresetSlotTarget) diffPlan.getSlotTargets().get(targetSpot);
            ItemStackKey wantedKey = slotTarget != null ? slotTarget.getItemKey() : null;
            if (wantedKey == null) {
                continue;
            }
            ItemStack currentAtTarget = StoragePresetsTasks.computeMenuSlotStack(menu, targetPair.component2());
            if (!diffPlan.needsItemAtSlot(targetSpot, currentAtTarget, wantedKey)) {
                continue;
            }
            Integer sourceMenuSlot = findSwapSourceInventorySlot(entries, diffPlan, menu, targetSpot, wantedKey);
            if (sourceMenuSlot != null) {
                return TuplesKt.to(sourceMenuSlot, targetSpot.getSlot());
            }
        }
        return null;
    }

    private static Integer findSwapSourceInventorySlot(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            InvSpot targetSpot,
            ItemStackKey wantedKey
    ) {
        for (Pair<StorageOverlayEntry, Integer> candidate : entries) {
            StorageOverlayEntry spot = candidate.component1();
            if (!(spot instanceof InvSpot) || Objects.equals(spot, targetSpot)) {
                continue;
            }
            ItemStack stack = StoragePresetsTasks.computeMenuSlotStack(menu, candidate.component2());
            if (!stack.isEmpty()
                    && Objects.equals(ItemStackKey.COMPANION.of(stack), wantedKey)
                    && diffPlan.shouldClearSlot(spot, stack)) {
                return candidate.component2();
            }
        }
        return null;
    }

    public static Pair<StorageOverlayEntry, Integer> findInventoryClearTarget(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu
    ) {
        for (Pair<StorageOverlayEntry, Integer> pair : entries) {
            StorageOverlayEntry spot = pair.component1();
            if (!(spot instanceof InvSpot)) {
                continue;
            }
            ItemStack stack = StoragePresetsTasks.computeMenuSlotStack(menu, pair.component2());
            if (!diffPlan.shouldClearSlot(spot, stack)) {
                continue;
            }
            List destinations = StoragePresetsTasks.resolveItemsForEntries(entries, diffPlan, menu, ItemStackKey.COMPANION.of(stack));
            if (hasDestinationOtherThan(destinations, spot)) {
                return pair;
            }
        }
        return null;
    }

    private static boolean hasDestinationOtherThan(List destinations, StorageOverlayEntry excludedSpot) {
        for (Object item : destinations) {
            Pair pair = (Pair) item;
            if (!Objects.equals(pair.getFirst(), excludedSpot)) {
                return true;
            }
        }
        return false;
    }

    public static Pair<StorageOverlayEntry, Integer> findStorageClearTarget(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            PageKeyHolder holder,
            Pair<StorageOverlayEntry, Integer> freeMainInvPair,
            boolean dryRun
    ) {
        for (Pair<StorageOverlayEntry, Integer> pair : entries) {
            StorageOverlayEntry spot = pair.component1();
            if (!(spot instanceof StoragePageSpot)) {
                continue;
            }
            ItemStack stack = StoragePresetsTasks.computeMenuSlotStack(menu, pair.component2());
            if (!diffPlan.shouldClearSlot(spot, stack)) {
                continue;
            }
            ItemStackKey stackKey = ItemStackKey.COMPANION.of(stack);
            Pair otherDest = findFirstDestinationOtherThan(
                    StoragePresetsTasks.resolveItemsForEntries(entries, diffPlan, menu, stackKey), spot
            );
            if (canMoveClearedStorageItem(entries, diffPlan, menu, holder, stackKey, otherDest, freeMainInvPair, dryRun)) {
                return pair;
            }
        }
        return null;
    }

    private static Pair findFirstDestinationOtherThan(List destinations, StorageOverlayEntry excludedSpot) {
        for (Object item : destinations) {
            Pair pair = (Pair) item;
            if (!Objects.equals(pair.getFirst(), excludedSpot)) {
                return pair;
            }
        }
        return null;
    }

    private static boolean canMoveClearedStorageItem(
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            PageKeyHolder holder,
            ItemStackKey stackKey,
            Pair otherDest,
            Pair<StorageOverlayEntry, Integer> freeMainInvPair,
            boolean dryRun
    ) {
        if (otherDest != null) {
            int destMenuSlot = ((Number) otherDest.getSecond()).intValue();
            ItemStack destStack = StoragePresetsTasks.computeMenuSlotStack(menu, destMenuSlot);
            return destStack.isEmpty()
                    || Objects.equals(ItemStackKey.COMPANION.of(destStack), stackKey)
                    || freeMainInvPair != null
                    || StoragePresetsTasks.matchesEntries(entries, diffPlan, menu, destStack);
        }
        Integer neededElsewhere = (Integer) holder.getCacheMap().get(stackKey);
        if (neededElsewhere != null && neededElsewhere > 0) {
            if (freeMainInvPair == null && !dryRun) {
                holder.setEnabledExtra(true);
            }
            return freeMainInvPair != null;
        }
        return false;
    }

    public static StoragePageKey selectBestNextPage(
            StoragePresetsFeature feature,
            PageKeyHolder holder,
            PresetDiffPlan diffPlan,
            StoragePageKey currentPageKey,
            List<ItemStack> inventoryStacks
    ) {
        HashSet<ItemStackKey> carriedInvKeys = collectClearableInventoryKeys(holder, diffPlan, inventoryStacks);
        int freeMainSlots = countFreeMainInventorySlots(diffPlan, inventoryStacks);
        boolean canPullFromStorage = holder.getPresetHolder() != null || holder.getDataHolderPrimary() != null || freeMainSlots > 0;

        StoragePageKey bestPage = null;
        int bestScore = 0;
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            if (Objects.equals(pageKey, currentPageKey)) {
                continue;
            }
            if (!holder.isEnabled() && feature.getUiStatePrimary().getNONEEnum(pageKey) == StorageSortAction.NONE) {
                continue;
            }
            List pageStacks = (List) feature.getUiState().getObservableMap().get(pageKey);
            if (pageStacks == null) {
                continue;
            }
            int score = scorePageMoves(pageKey, pageStacks, diffPlan, carriedInvKeys, canPullFromStorage);
            if (score > bestScore) {
                bestPage = pageKey;
                bestScore = score;
            }
        }
        if (bestPage == null && holder.getPresetHolder() == null && freeMainSlots == 0 && holder.getSeenSet().isEmpty()) {
            if (hasAnyClearableSortableSlot(feature, holder, diffPlan)) {
                holder.setEnabledExtra(true);
            }
        }
        return bestPage;
    }

    private static HashSet<ItemStackKey> collectClearableInventoryKeys(
            PageKeyHolder holder,
            PresetDiffPlan diffPlan,
            List<ItemStack> inventoryStacks
    ) {
        HashSet<ItemStackKey> keys = new HashSet<>();
        for (int index = 0; index < inventoryStacks.size(); index++) {
            ItemStack stack = inventoryStacks.get(index);
            if (!stack.isEmpty() && (holder.getSeenSet().contains(index) || diffPlan.shouldClearSlot(new InvSpot(index), stack))) {
                keys.add(ItemStackKey.COMPANION.of(stack));
            }
        }
        return keys;
    }

    private static int countFreeMainInventorySlots(PresetDiffPlan diffPlan, List<ItemStack> inventoryStacks) {
        int freeCount = 0;
        for (int slot = 9; slot < 36; slot++) {
            if (inventoryStacks.get(slot).isEmpty() && diffPlan.getSlotTargets().get(new InvSpot(slot)) == null) {
                freeCount++;
            }
        }
        return freeCount;
    }

    private static int scorePageMoves(
            StoragePageKey pageKey,
            List pageStacks,
            PresetDiffPlan diffPlan,
            HashSet<ItemStackKey> carriedInvKeys,
            boolean canPullFromStorage
    ) {
        int score = 0;
        for (int idx = 0; idx < pageStacks.size(); idx++) {
            ItemStack stack = (ItemStack) pageStacks.get(idx);
            StoragePageSpot spot = new StoragePageSpot(pageKey, idx);
            PresetSlotTarget target = (PresetSlotTarget) diffPlan.getSlotTargets().get(spot);
            ItemStackKey targetKey = target != null ? target.getItemKey() : null;
            if (targetKey != null && carriedInvKeys.contains(targetKey) && diffPlan.needsItemAtSlot(spot, stack, targetKey)) {
                score += 3;
            } else if (canPullFromStorage && diffPlan.shouldClearSlot(spot, stack)) {
                score++;
            }
        }
        return score;
    }

    private static boolean hasAnyClearableSortableSlot(
            StoragePresetsFeature feature,
            PageKeyHolder holder,
            PresetDiffPlan diffPlan
    ) {
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            if (!holder.isEnabled() && feature.getUiStatePrimary().getNONEEnum(pageKey) == StorageSortAction.NONE) {
                continue;
            }
            List pageStacks = (List) feature.getUiState().getObservableMap().get(pageKey);
            if (pageStacks == null) {
                continue;
            }
            for (int idx = 0; idx < pageStacks.size(); idx++) {
                if (diffPlan.shouldClearSlot(new StoragePageSpot(pageKey, idx), (ItemStack) pageStacks.get(idx))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static StoragePageKey findFirstUncachedSortablePage(StoragePresetsFeature feature) {
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            if (feature.getUiStatePrimary().getNONEEnum(pageKey) == StorageSortAction.NONE) {
                continue;
            }
            if (!feature.getUiState().getPrimaryObservableList().contains(pageKey)
                    || feature.getUiState().getObservableMap().get(pageKey) == null) {
                return pageKey;
            }
        }
        return null;
    }
}
