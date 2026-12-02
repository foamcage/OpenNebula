package zip.nebula.client.feature.inventoryqol.presets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;

public final class PresetApplyPlanner {

    public static final PresetApplyPlanner INSTANCE = new PresetApplyPlanner();

    private static final Comparator<StoragePageSpot> STORAGE_SPOT_COMPARATOR = (first, second) -> {
        int keyCompare = ComparisonsKt.compareValues(first.getKey(), second.getKey());
        if (keyCompare != 0) {
            return keyCompare;
        }
        return ComparisonsKt.compareValues(first.getIndex(), second.getIndex());
    };

    public final PresetApplyPlan computePresetApplyPlan(InventoryPreset preset, PresetApplySnapshot snapshot) {
        List primaryItems = snapshot.getItemsPrimary();
        HashMap<StorageOverlayEntry, PresetSlotTarget> targetMap = new HashMap<>();
        HashSet<StorageOverlayEntry> reservedSpots = new HashSet<>();
        HashMap<StoragePageSpot, ItemStack> storageCache = buildStorageSpotCache(snapshot);
        List<Integer> usableSlots = collectUsableInventorySlots();
        List<Integer> sortedItemSlots = collectSortedPresetItemSlots(preset, usableSlots);

        HashSet<Integer> satisfiedSlots = lockMatchingInventorySlots(preset, snapshot, primaryItems, sortedItemSlots, reservedSpots, targetMap);
        List<Integer> pendingSlots = filterUnsatisfiedSlots(sortedItemSlots, satisfiedSlots);
        HashMap<Integer, StorageOverlayEntry> sourceMoves = planInventoryToInventoryMoves(preset, snapshot, primaryItems, usableSlots, pendingSlots, reservedSpots);
        List<PresetItemMatcher> missingMatchers = planStorageToInventoryMoves(preset, pendingSlots, storageCache, reservedSpots, sourceMoves);

        boolean storageRoutingEnabled = shouldEnableStorageRouting(preset, snapshot, primaryItems, usableSlots, sourceMoves);
        applyPlannedMovesToTargets(sourceMoves, storageCache, primaryItems, targetMap);
        List<StoragePageSpot> stashSpots = collectStashSpots(snapshot);

        int displacedCount = evictDisplacedInventoryItems(
                preset, snapshot, primaryItems, usableSlots, stashSpots,
                storageRoutingEnabled, storageCache, sourceMoves, reservedSpots, targetMap
        );
        return new PresetApplyPlan(new PresetDiffPlan(targetMap, false, displacedCount), missingMatchers, displacedCount, storageRoutingEnabled);
    }

    private static HashMap<StoragePageSpot, ItemStack> buildStorageSpotCache(PresetApplySnapshot snapshot) {
        HashMap<StoragePageSpot, ItemStack> storageCache = new HashMap<>();
        for (Pair pair : (Iterable<Pair>) snapshot.getItems()) {
            StoragePageKey pageKey = (StoragePageKey) pair.component1();
            List stacks = (List) pair.component2();
            for (int index = 0; index < stacks.size(); index++) {
                storageCache.put(new StoragePageSpot(pageKey, index), (ItemStack) stacks.get(index));
            }
        }
        return storageCache;
    }

    private static List<Integer> collectUsableInventorySlots() {
        List<Integer> slots = new ArrayList<>(35);
        for (int index = 0; index < 36; index++) {
            if (index != 8) {
                slots.add(index);
            }
        }
        return slots;
    }

    private static List<Integer> collectSortedPresetItemSlots(InventoryPreset preset, List<Integer> usableSlots) {
        List<Integer> itemSlots = new ArrayList<>();
        for (int slot : usableSlots) {
            PresetSlot presetSlot = preset.getSlotOrAny(slot);
            if (presetSlot.getRule() == PresetSlotMatchMode.ITEM && presetSlot.getItem() != null) {
                itemSlots.add(slot);
            }
        }
        return CollectionsKt.sortedWith(itemSlots, (first, second) -> {
            int firstOrd = preset.getSlotOrAny(((Number) first).intValue()).getItem().getMatchMode().ordinal();
            int secondOrd = preset.getSlotOrAny(((Number) second).intValue()).getItem().getMatchMode().ordinal();
            return ComparisonsKt.compareValues(firstOrd, secondOrd);
        });
    }

    private static HashSet<Integer> lockMatchingInventorySlots(
            InventoryPreset preset,
            PresetApplySnapshot snapshot,
            List primaryItems,
            List<Integer> sortedItemSlots,
            HashSet<StorageOverlayEntry> reservedSpots,
            HashMap<StorageOverlayEntry, PresetSlotTarget> targetMap
    ) {
        HashSet<Integer> satisfied = new HashSet<>();
        for (int slot : sortedItemSlots) {
            ItemStack stack = (ItemStack) CollectionsKt.getOrNull(primaryItems, slot);
            if (stack == null || snapshot.getItemSet().contains(slot)) {
                continue;
            }
            if (preset.getSlotOrAny(slot).getItem().matches(stack)) {
                satisfied.add(slot);
                InvSpot invSpot = new InvSpot(slot);
                reservedSpots.add(invSpot);
                targetMap.put(invSpot, new PresetSlotTarget(ItemStackKey.COMPANION.of(stack), stack.getCount()));
            }
        }
        return satisfied;
    }

    private static List<Integer> filterUnsatisfiedSlots(List<Integer> sortedItemSlots, HashSet<Integer> satisfiedSlots) {
        List<Integer> pending = new ArrayList<>();
        for (int slot : sortedItemSlots) {
            if (!satisfiedSlots.contains(slot)) {
                pending.add(slot);
            }
        }
        return pending;
    }

    private static HashMap<Integer, StorageOverlayEntry> planInventoryToInventoryMoves(
            InventoryPreset preset,
            PresetApplySnapshot snapshot,
            List primaryItems,
            List<Integer> usableSlots,
            List<Integer> pendingSlots,
            HashSet<StorageOverlayEntry> reservedSpots
    ) {
        HashMap<Integer, StorageOverlayEntry> moves = new HashMap<>();
        for (int targetSlot : pendingSlots) {
            PresetItemMatcher matcher = preset.getSlotOrAny(targetSlot).getItem();
            Integer bestSource = findBestInventorySourceSlot(preset, snapshot, primaryItems, usableSlots, targetSlot, matcher, reservedSpots);
            if (bestSource != null) {
                InvSpot sourceSpot = new InvSpot(bestSource);
                moves.put(targetSlot, sourceSpot);
                reservedSpots.add(sourceSpot);
            }
        }
        return moves;
    }

    private static Integer findBestInventorySourceSlot(
            InventoryPreset preset,
            PresetApplySnapshot snapshot,
            List primaryItems,
            List<Integer> usableSlots,
            int targetSlot,
            PresetItemMatcher matcher,
            HashSet<StorageOverlayEntry> reservedSpots
    ) {
        Integer bestSlot = null;
        int bestPriority = Integer.MAX_VALUE;
        for (int candidate : usableSlots) {
            if (candidate == targetSlot || reservedSpots.contains(new InvSpot(candidate))) {
                continue;
            }
            ItemStack stack = (ItemStack) CollectionsKt.getOrNull(primaryItems, candidate);
            ItemStack nonNullStack = stack != null ? stack : ItemStack.EMPTY;
            if (!matcher.matches(nonNullStack)) {
                continue;
            }
            int priority = computeSourceSlotPriority(preset, snapshot, candidate);
            if (bestSlot == null || priority < bestPriority) {
                bestSlot = candidate;
                bestPriority = priority;
            }
        }
        return bestSlot;
    }

    private static int computeSourceSlotPriority(InventoryPreset preset, PresetApplySnapshot snapshot, int slot) {
        if (snapshot.getItemSet().contains(slot)) {
            return 0;
        }
        PresetSlotMatchMode rule = preset.getSlotOrAny(slot).getRule();
        if (rule == PresetSlotMatchMode.EMPTY) {
            return 0;
        }
        return rule == PresetSlotMatchMode.ANY ? 1 : 2;
    }

    private static List<PresetItemMatcher> planStorageToInventoryMoves(
            InventoryPreset preset,
            List<Integer> pendingSlots,
            HashMap<StoragePageSpot, ItemStack> storageCache,
            HashSet<StorageOverlayEntry> reservedSpots,
            HashMap<Integer, StorageOverlayEntry> sourceMoves
    ) {
        List<PresetItemMatcher> missingMatchers = new ArrayList<>();
        List<StoragePageSpot> sortedSpots = null;
        for (int targetSlot : pendingSlots) {
            if (sourceMoves.containsKey(targetSlot)) {
                continue;
            }
            if (sortedSpots == null) {
                sortedSpots = CollectionsKt.sortedWith(storageCache.keySet(), STORAGE_SPOT_COMPARATOR);
            }
            PresetItemMatcher matcher = preset.getSlotOrAny(targetSlot).getItem();
            StoragePageSpot found = findMatchingStorageSpot(sortedSpots, storageCache, reservedSpots, matcher);
            if (found == null) {
                missingMatchers.add(matcher);
            } else {
                sourceMoves.put(targetSlot, found);
                reservedSpots.add(found);
            }
        }
        return missingMatchers;
    }

    private static StoragePageSpot findMatchingStorageSpot(
            List<StoragePageSpot> sortedSpots,
            HashMap<StoragePageSpot, ItemStack> storageCache,
            HashSet<StorageOverlayEntry> reservedSpots,
            PresetItemMatcher matcher
    ) {
        for (StoragePageSpot spot : sortedSpots) {
            if (!reservedSpots.contains(spot) && matcher.matches(storageCache.get(spot))) {
                return spot;
            }
        }
        return null;
    }

    private static boolean shouldEnableStorageRouting(
            InventoryPreset preset,
            PresetApplySnapshot snapshot,
            List primaryItems,
            List<Integer> usableSlots,
            HashMap<Integer, StorageOverlayEntry> sourceMoves
    ) {
        if (snapshot.getItems().isEmpty()) {
            return false;
        }
        if (!snapshot.getItemSet().isEmpty() || hasOccupiedEmptyRuleSlot(preset, primaryItems, usableSlots)) {
            return true;
        }
        for (StorageOverlayEntry entry : sourceMoves.values()) {
            if (entry instanceof StoragePageSpot) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasOccupiedEmptyRuleSlot(InventoryPreset preset, List primaryItems, List<Integer> usableSlots) {
        for (int slot : usableSlots) {
            if (preset.getSlotOrAny(slot).getRule() != PresetSlotMatchMode.EMPTY) {
                continue;
            }
            ItemStack stack = (ItemStack) CollectionsKt.getOrNull(primaryItems, slot);
            if (stack != null && !stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void applyPlannedMovesToTargets(
            HashMap<Integer, StorageOverlayEntry> sourceMoves,
            HashMap<StoragePageSpot, ItemStack> storageCache,
            List primaryItems,
            HashMap<StorageOverlayEntry, PresetSlotTarget> targetMap
    ) {
        for (Entry<Integer, StorageOverlayEntry> entry : sourceMoves.entrySet()) {
            StorageOverlayEntry source = entry.getValue();
            ItemStack stack = resolveItemStackForCacheMap(storageCache, primaryItems, source);
            targetMap.put(new InvSpot(entry.getKey()), new PresetSlotTarget(ItemStackKey.COMPANION.of(stack), stack.getCount()));
            targetMap.putIfAbsent(source, new PresetSlotTarget(null, 0));
        }
    }

    private static List<StoragePageSpot> collectStashSpots(PresetApplySnapshot snapshot) {
        List<StoragePageSpot> stashSpots = new ArrayList<>();
        for (Pair pair : (Iterable<Pair>) snapshot.getItems()) {
            StoragePageKey pageKey = (StoragePageKey) pair.component1();
            if (snapshot.getLookupMap().get(pageKey) != StorageSortAction.STASH) {
                continue;
            }
            List stacks = (List) pair.component2();
            for (int index = 0; index < stacks.size(); index++) {
                stashSpots.add(new StoragePageSpot(pageKey, index));
            }
        }
        return stashSpots;
    }

    private static int evictDisplacedInventoryItems(
            InventoryPreset preset,
            PresetApplySnapshot snapshot,
            List primaryItems,
            List<Integer> usableSlots,
            List<StoragePageSpot> stashSpots,
            boolean storageRoutingEnabled,
            HashMap<StoragePageSpot, ItemStack> storageCache,
            HashMap<Integer, StorageOverlayEntry> sourceMoves,
            HashSet<StorageOverlayEntry> reservedSpots,
            HashMap<StorageOverlayEntry, PresetSlotTarget> targetMap
    ) {
        int displacedCount = 0;
        for (int slot : usableSlots) {
            ItemStack stack = (ItemStack) CollectionsKt.getOrNull(primaryItems, slot);
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            InvSpot invSpot = new InvSpot(slot);
            PresetSlotMatchMode rule = preset.getSlotOrAny(slot).getRule();
            boolean replacedByItemMove = rule == PresetSlotMatchMode.ITEM && sourceMoves.containsKey(slot);
            boolean markedForEviction = snapshot.getItemSet().contains(slot);
            if ((!replacedByItemMove && !markedForEviction && rule != PresetSlotMatchMode.EMPTY) || sourceMoves.values().contains(invSpot)) {
                continue;
            }
            StorageOverlayEntry destination = chooseDisplacedDestination(
                    preset, snapshot, primaryItems, usableSlots, stashSpots,
                    storageRoutingEnabled, storageCache, sourceMoves, reservedSpots, targetMap,
                    slot, stack, replacedByItemMove
            );
            if (destination == null) {
                displacedCount += stack.getCount();
                if (!replacedByItemMove) {
                    targetMap.remove(invSpot);
                }
                continue;
            }
            reservedSpots.add(destination);
            ItemStack destExisting = resolveItemStackForCacheMap(storageCache, primaryItems, destination);
            ItemStackKey stackKey = ItemStackKey.COMPANION.of(stack);
            int mergedCount = !destExisting.isEmpty() && Objects.equals(ItemStackKey.COMPANION.of(destExisting), stackKey)
                    ? destExisting.getCount() + stack.getCount()
                    : stack.getCount();
            targetMap.put(destination, new PresetSlotTarget(stackKey, mergedCount));
            if (!replacedByItemMove) {
                targetMap.put(invSpot, new PresetSlotTarget(null, 0));
            }
        }
        return displacedCount;
    }

    private static StorageOverlayEntry chooseDisplacedDestination(
            InventoryPreset preset,
            PresetApplySnapshot snapshot,
            List primaryItems,
            List<Integer> usableSlots,
            List<StoragePageSpot> stashSpots,
            boolean storageRoutingEnabled,
            HashMap<StoragePageSpot, ItemStack> storageCache,
            HashMap<Integer, StorageOverlayEntry> sourceMoves,
            HashSet<StorageOverlayEntry> reservedSpots,
            HashMap<StorageOverlayEntry, PresetSlotTarget> targetMap,
            int slot,
            ItemStack stack,
            boolean replacedByItemMove
    ) {
        if (replacedByItemMove) {
            StorageOverlayEntry chainEnd = resolveContextForCacheMap(sourceMoves, slot);
            if (!storageRoutingEnabled) {
                InvSpot freeInv = resolveInvSpotForPreset(preset, snapshot, usableSlots, reservedSpots, primaryItems, chainEnd);
                return freeInv != null ? freeInv : chainEnd;
            }
            StoragePageSpot autoSortSpot = resolvePageSpotForEnabled(true, snapshot, reservedSpots, targetMap, stack);
            if (autoSortSpot != null) {
                return autoSortSpot;
            }
            InvSpot freeInv = resolveInvSpotForPreset(preset, snapshot, usableSlots, reservedSpots, primaryItems, chainEnd);
            if (freeInv != null) {
                return freeInv;
            }
            StoragePageSpot stashSpot = resolvePageSpotForEnabled(true, stashSpots, reservedSpots, storageCache, primaryItems, targetMap, stack);
            return stashSpot != null ? stashSpot : chainEnd;
        }
        StoragePageSpot autoSortSpot = resolvePageSpotForEnabled(storageRoutingEnabled, snapshot, reservedSpots, targetMap, stack);
        if (autoSortSpot != null) {
            return autoSortSpot;
        }
        StoragePageSpot secondarySpot = findSecondaryLookupSpot(storageRoutingEnabled, snapshot, reservedSpots, storageCache, primaryItems, stack);
        if (secondarySpot != null) {
            return secondarySpot;
        }
        return resolvePageSpotForEnabled(storageRoutingEnabled, stashSpots, reservedSpots, storageCache, primaryItems, targetMap, stack);
    }

    private static StoragePageSpot findSecondaryLookupSpot(
            boolean storageRoutingEnabled,
            PresetApplySnapshot snapshot,
            HashSet<StorageOverlayEntry> reservedSpots,
            HashMap<StoragePageSpot, ItemStack> storageCache,
            List primaryItems,
            ItemStack stack
    ) {
        if (!storageRoutingEnabled) {
            return null;
        }
        String secondaryKey = SkyBlockItemUtils.resolveTextSecondary(stack);
        if (secondaryKey.isEmpty()) {
            return null;
        }
        StoragePageSpot candidate = (StoragePageSpot) snapshot.getLookupMapSecondary().get(secondaryKey);
        if (candidate == null || reservedSpots.contains(candidate)) {
            return null;
        }
        return resolveItemStackForCacheMap(storageCache, primaryItems, candidate).isEmpty() ? candidate : null;
    }

    private static ItemStack resolveItemStackForCacheMap(HashMap map, List list, StorageOverlayEntry entry) {
        return switch ((Object) entry) {
            case StoragePageSpot _ -> {
                ItemStack stack = (ItemStack) map.get(entry);
                yield stack != null ? stack : ItemStack.EMPTY;
            }
            case InvSpot invSpot -> {
                ItemStack stack = (ItemStack) CollectionsKt.getOrNull(list, invSpot.getSlot());
                yield stack != null ? stack : ItemStack.EMPTY;
            }
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    private static StoragePageSpot resolvePageSpotForEnabled(
            boolean enabled,
            PresetApplySnapshot snapshot,
            HashSet reservedSpots,
            HashMap targetMap,
            ItemStack stack
    ) {
        if (!enabled) {
            return null;
        }
        for (Pair pair : (Iterable<Pair>) snapshot.getItems()) {
            StoragePageKey pageKey = (StoragePageKey) pair.component1();
            if (snapshot.getLookupMap().get(pageKey) != StorageSortAction.AUTO_SORT) {
                continue;
            }
            List matchers = (List) snapshot.getLookupMapPrimary().get(pageKey);
            if (matchers == null) {
                continue;
            }
            StoragePageSpot found = findMatchingAutoSortPageSpot(pageKey, (List) pair.component2(), matchers, reservedSpots, targetMap, stack);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static StoragePageSpot findMatchingAutoSortPageSpot(
            StoragePageKey pageKey,
            List pageStacks,
            List matchers,
            HashSet reservedSpots,
            HashMap targetMap,
            ItemStack stack
    ) {
        for (int idx = 0; idx < pageStacks.size(); idx++) {
            StoragePageSpot spot = new StoragePageSpot(pageKey, idx);
            if (reservedSpots.contains(spot)) {
                continue;
            }
            PresetItemMatcher matcher = (PresetItemMatcher) CollectionsKt.getOrNull(matchers, idx);
            if (matcher == null || !matcher.matches(stack)) {
                continue;
            }
            if (((ItemStack) pageStacks.get(idx)).isEmpty() || isClearedTargetSlot(targetMap, spot)) {
                return spot;
            }
        }
        return null;
    }

    private static StoragePageSpot resolvePageSpotForEnabled(
            boolean enabled,
            List stashSpots,
            HashSet reservedSpots,
            HashMap storageCache,
            List primaryItems,
            HashMap targetMap,
            ItemStack stack
    ) {
        if (!enabled) {
            return null;
        }
        ItemStackKey stackKey = ItemStackKey.COMPANION.of(stack);
        for (Object item : stashSpots) {
            StoragePageSpot spot = (StoragePageSpot) item;
            if (reservedSpots.contains(spot)) {
                continue;
            }
            ItemStack existing = resolveItemStackForCacheMap(storageCache, primaryItems, spot);
            if (!existing.isEmpty()
                    && Objects.equals(ItemStackKey.COMPANION.of(existing), stackKey)
                    && existing.getCount() + stack.getCount() <= stackKey.getMaxStackSize()) {
                return spot;
            }
        }
        for (Object item : stashSpots) {
            StoragePageSpot spot = (StoragePageSpot) item;
            if (reservedSpots.contains(spot)) {
                continue;
            }
            if (resolveItemStackForCacheMap(storageCache, primaryItems, spot).isEmpty() || isClearedTargetSlot(targetMap, spot)) {
                return spot;
            }
        }
        return null;
    }

    private static boolean isClearedTargetSlot(HashMap targetMap, StoragePageSpot spot) {
        if (!targetMap.containsKey(spot)) {
            return false;
        }
        PresetSlotTarget target = (PresetSlotTarget) targetMap.get(spot);
        return target == null || target.getItemKey() == null;
    }

    private static InvSpot resolveInvSpotForPreset(
            InventoryPreset preset,
            PresetApplySnapshot snapshot,
            List usableSlots,
            HashSet reservedSpots,
            List primaryItems,
            StorageOverlayEntry fallbackEntry
    ) {
        if (fallbackEntry instanceof InvSpot invFallback
                && preset.getSlotOrAny(invFallback.getSlot()).getRule() == PresetSlotMatchMode.ANY
                && !snapshot.getItemSet().contains(invFallback.getSlot())) {
            return invFallback;
        }
        List<Integer> mainFirstOrder = buildMainThenHotbarOrder(usableSlots);
        for (int slot : mainFirstOrder) {
            if (snapshot.getItemSet().contains(slot)
                    || preset.getSlotOrAny(slot).getRule() != PresetSlotMatchMode.ANY
                    || reservedSpots.contains(new InvSpot(slot))) {
                continue;
            }
            ItemStack existing = (ItemStack) CollectionsKt.getOrNull(primaryItems, slot);
            if (existing == null || existing.isEmpty()) {
                return new InvSpot(slot);
            }
        }
        return null;
    }

    private static List<Integer> buildMainThenHotbarOrder(List usableSlots) {
        List<Integer> mainSlots = new ArrayList<>();
        List<Integer> hotbarSlots = new ArrayList<>();
        for (Object item : usableSlots) {
            int slot = ((Number) item).intValue();
            if (slot >= 9) {
                mainSlots.add(slot);
            } else {
                hotbarSlots.add(slot);
            }
        }
        mainSlots.addAll(hotbarSlots);
        return mainSlots;
    }

    private static StorageOverlayEntry resolveContextForCacheMap(HashMap map, int startSlot) {
        StorageOverlayEntry current = (StorageOverlayEntry) map.get(startSlot);
        while (current instanceof InvSpot invSpot) {
            StorageOverlayEntry next = (StorageOverlayEntry) map.get(invSpot.getSlot());
            if (next == null) {
                break;
            }
            current = next;
        }
        return current;
    }
}
