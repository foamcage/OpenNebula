package zip.nebula.client.feature.inventoryqol.presets.sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotTarget;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemCategoryClassifier;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;

public final class StorageAutoSorter {

    public static final StorageAutoSorter INSTANCE = new StorageAutoSorter();

    public final PresetDiffPlan computeContext(StorageSortContext context) {
        List<StoragePageSpot> sortableSpots = new ArrayList<>();
        for (Pair pair : (Iterable<Pair>) context.getItems()) {
            StoragePageKey pageKey = (StoragePageKey) pair.component1();
            if (context.getItemSet().contains(pageKey)) {
                continue;
            }
            List stacks = (List) pair.component2();
            for (int idx = 0; idx < stacks.size(); idx++) {
                sortableSpots.add(new StoragePageSpot(pageKey, idx));
            }
        }
        return this.computeContext(context, sortableSpots, true);
    }

    public final PresetDiffPlan resolveContextForPageKey(StoragePageKey pageKey, List stacks, boolean useMatchers, List matchers) {
        StorageSortContext context = new StorageSortContext(
                CollectionsKt.listOf(TuplesKt.to(pageKey, stacks)),
                matchers != null ? MapsKt.mapOf(TuplesKt.to(pageKey, matchers)) : MapsKt.emptyMap(),
                useMatchers ? SetsKt.setOf(pageKey) : SetsKt.emptySet(),
                CollectionsKt.emptyList(),
                SetsKt.emptySet(),
                false
        );
        if (!useMatchers) {
            return this.computeContext(context);
        }
        List<StoragePageSpot> unmatchedSpots = new ArrayList<>();
        for (int idx = 0; idx < stacks.size(); idx++) {
            PresetItemMatcher matcher = matchers != null ? (PresetItemMatcher) CollectionsKt.getOrNull(matchers, idx) : null;
            if (matcher == null) {
                unmatchedSpots.add(new StoragePageSpot(pageKey, idx));
            }
        }
        return this.computeContext(context, unmatchedSpots, false);
    }

    private PresetDiffPlan computeContext(StorageSortContext context, List candidateSpots, boolean sortAllIntoCandidates) {
        HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets = new HashMap<>();
        HashMap<StoragePageSpot, ItemStack> pageStackMap = new HashMap<>();
        List<DataHolder> collectedItems = this.collectSortableItems(context, pageStackMap);
        List<StoragePageSpot> availableSpots = this.filterNonGlassSpots(candidateSpots, pageStackMap);
        LinkedHashMap<ItemStackKey, Integer> remainingCounts = sumItemCounts(collectedItems);

        List<PageSpotHolder> sortedMatcherSlots = this.collectSortedMatcherSlots(context);
        HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets = new HashMap<>();
        assignAlreadyMatchingPageSlots(sortedMatcherSlots, pageStackMap, remainingCounts, matchedTargets);
        this.assignRemainingMatcherSlots(context, sortedMatcherSlots, collectedItems, remainingCounts, matchedTargets, planTargets);

        HashSet<StoragePageSpot> availableSpotSet = CollectionsKt.toHashSet(availableSpots);
        List<DataHolderPrimary> fullStacks = splitIntoStackChunks(remainingCounts);
        HashSet<StorageOverlayEntry> overflowSources = new HashSet<>();
        boolean hasOverflow = false;
        int overflowItemCount = 0;

        if (sortAllIntoCandidates && fullStacks.size() <= availableSpots.size()) {
            sortStackChunksByCategory(fullStacks);
            placeChunksIntoSpots(availableSpots, fullStacks, planTargets);
        } else {
            hasOverflow = sortAllIntoCandidates;
            overflowItemCount = distributeWithOverflow(
                    availableSpots, availableSpotSet, pageStackMap, collectedItems,
                    remainingCounts, matchedTargets, planTargets, overflowSources
            );
        }

        this.populatePinnedPageTargets(context, availableSpotSet, overflowSources, matchedTargets, planTargets);
        this.populateInventorySourceClears(context, overflowSources, planTargets);
        return new PresetDiffPlan(planTargets, hasOverflow, overflowItemCount);
    }

    private List<DataHolder> collectSortableItems(StorageSortContext context, HashMap<StoragePageSpot, ItemStack> pageStackMap) {
        List<DataHolder> collected = new ArrayList<>();
        for (Pair pair : (Iterable<Pair>) context.getItems()) {
            StoragePageKey pageKey = (StoragePageKey) pair.component1();
            List stacks = (List) pair.component2();
            for (int index = 0; index < stacks.size(); index++) {
                ItemStack stack = (ItemStack) stacks.get(index);
                StoragePageSpot spot = new StoragePageSpot(pageKey, index);
                pageStackMap.put(spot, stack);
                if (!stack.isEmpty() && !this.canHandleItemStack(stack)) {
                    collected.add(new DataHolder(spot, stack, ItemStackKey.COMPANION.of(stack)));
                }
            }
        }
        for (Object slotObj : context.getItemSetPrimary()) {
            int slot = ((Number) slotObj).intValue();
            ItemStack stack = (ItemStack) CollectionsKt.getOrNull(context.getItemsPrimary(), slot);
            if (stack != null && !stack.isEmpty() && !this.canHandleItemStack(stack)) {
                collected.add(new DataHolder(new InvSpot(slot), stack, ItemStackKey.COMPANION.of(stack)));
            }
        }
        return collected;
    }

    private List<StoragePageSpot> filterNonGlassSpots(List candidateSpots, HashMap<StoragePageSpot, ItemStack> pageStackMap) {
        List<StoragePageSpot> result = new ArrayList<>();
        for (Object item : candidateSpots) {
            StoragePageSpot spot = (StoragePageSpot) item;
            if (!this.canHandleItemStack(pageStackMap.get(spot))) {
                result.add(spot);
            }
        }
        return result;
    }

    private static LinkedHashMap<ItemStackKey, Integer> sumItemCounts(List<DataHolder> items) {
        LinkedHashMap<ItemStackKey, Integer> totals = new LinkedHashMap<>();
        for (DataHolder holder : items) {
            totals.merge(holder.getContextPrimary(), holder.getItemStack().getCount(), Integer::sum);
        }
        return totals;
    }

    private List<PageSpotHolder> collectSortedMatcherSlots(StorageSortContext context) {
        List<PageSpotHolder> holders = new ArrayList<>();
        for (Pair pair : (Iterable<Pair>) context.getItems()) {
            StoragePageKey pageKey = (StoragePageKey) pair.component1();
            if (!context.getItemSet().contains(pageKey)) {
                continue;
            }
            List stacks = (List) pair.component2();
            List matchers = (List) context.getLookupMap().get(pageKey);
            if (matchers == null) {
                continue;
            }
            for (int index = 0; index < matchers.size() && index < stacks.size(); index++) {
                PresetItemMatcher matcher = (PresetItemMatcher) matchers.get(index);
                if (matcher != null && !this.canHandleItemStack((ItemStack) stacks.get(index))) {
                    holders.add(new PageSpotHolder(new StoragePageSpot(pageKey, index), matcher));
                }
            }
        }
        return CollectionsKt.sortedWith(holders, (first, second) -> {
            int firstOrd = ((PageSpotHolder) first).getContext().getMatchMode().ordinal();
            int secondOrd = ((PageSpotHolder) second).getContext().getMatchMode().ordinal();
            return ComparisonsKt.compareValues(firstOrd, secondOrd);
        });
    }

    private static void assignAlreadyMatchingPageSlots(
            List<PageSpotHolder> sortedMatcherSlots,
            HashMap<StoragePageSpot, ItemStack> pageStackMap,
            LinkedHashMap<ItemStackKey, Integer> remainingCounts,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets
    ) {
        for (PageSpotHolder holder : sortedMatcherSlots) {
            ItemStack existing = pageStackMap.get(holder.getPageSpot());
            if (existing != null && holder.getContext().matches(existing)) {
                processOrderedMap(remainingCounts, matchedTargets, holder, ItemStackKey.COMPANION.of(existing));
            }
        }
    }

    private void assignRemainingMatcherSlots(
            StorageSortContext context,
            List<PageSpotHolder> sortedMatcherSlots,
            List<DataHolder> collectedItems,
            LinkedHashMap<ItemStackKey, Integer> remainingCounts,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets,
            HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets
    ) {
        HashSet<Integer> consumedInvSlots = new HashSet<>();
        for (PageSpotHolder holder : sortedMatcherSlots) {
            if (matchedTargets.containsKey(holder.getPageSpot())) {
                continue;
            }
            ItemStackKey matchedKey = findMatchingCollectedKey(holder, collectedItems, remainingCounts);
            if (matchedKey != null) {
                processOrderedMap(remainingCounts, matchedTargets, holder, matchedKey);
            } else if (context.isEnabled()) {
                this.pullMatchingFromInventory(context, holder, consumedInvSlots, matchedTargets, planTargets);
            }
        }
    }

    private static ItemStackKey findMatchingCollectedKey(
            PageSpotHolder holder,
            List<DataHolder> collectedItems,
            LinkedHashMap<ItemStackKey, Integer> remainingCounts
    ) {
        StoragePageKey targetPageKey = holder.getPageSpot().getKey();
        for (DataHolder candidate : collectedItems) {
            if (candidate.getContext() instanceof StoragePageSpot spot && Objects.equals(spot.getKey(), targetPageKey)) {
                if (isAvailableMatch(candidate, holder, remainingCounts)) {
                    return candidate.getContextPrimary();
                }
            }
        }
        for (DataHolder candidate : collectedItems) {
            if (isAvailableMatch(candidate, holder, remainingCounts)) {
                return candidate.getContextPrimary();
            }
        }
        return null;
    }

    private static boolean isAvailableMatch(
            DataHolder candidate,
            PageSpotHolder holder,
            LinkedHashMap<ItemStackKey, Integer> remainingCounts
    ) {
        Integer available = remainingCounts.get(candidate.getContextPrimary());
        return available != null && available > 0 && holder.getContext().matches(candidate.getItemStack());
    }

    private void pullMatchingFromInventory(
            StorageSortContext context,
            PageSpotHolder holder,
            HashSet<Integer> consumedInvSlots,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets,
            HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets
    ) {
        ItemStackKey chosenKey = null;
        int totalPulled = 0;
        List primaryItems = context.getItemsPrimary();
        Set excludedSlots = context.getItemSetPrimary();
        for (int slot = 0; slot < primaryItems.size(); slot++) {
            ItemStack stack = (ItemStack) primaryItems.get(slot);
            if (!this.isEligibleInventoryPull(stack, slot, excludedSlots, consumedInvSlots, holder)) {
                continue;
            }
            ItemStackKey stackKey = ItemStackKey.COMPANION.of(stack);
            if ((chosenKey != null && !Objects.equals(stackKey, chosenKey))
                    || totalPulled + stack.getCount() > stackKey.getMaxStackSize()) {
                continue;
            }
            chosenKey = stackKey;
            totalPulled += stack.getCount();
            consumedInvSlots.add(slot);
            planTargets.put(new InvSpot(slot), new PresetSlotTarget(null, 0));
            if (totalPulled >= stackKey.getMaxStackSize()) {
                break;
            }
        }
        if (chosenKey != null) {
            matchedTargets.put(holder.getPageSpot(), new PresetSlotTarget(chosenKey, totalPulled));
        }
    }

    private boolean isEligibleInventoryPull(
            ItemStack stack,
            int slot,
            Set excludedSlots,
            HashSet<Integer> consumedInvSlots,
            PageSpotHolder holder
    ) {
        return !stack.isEmpty()
                && !this.canHandleItemStack(stack)
                && slot != 8
                && !excludedSlots.contains(slot)
                && !consumedInvSlots.contains(slot)
                && holder.getContext().matches(stack);
    }

    private static List<DataHolderPrimary> splitIntoStackChunks(LinkedHashMap<ItemStackKey, Integer> counts) {
        List<DataHolderPrimary> chunks = new ArrayList<>();
        for (Entry<ItemStackKey, Integer> entry : counts.entrySet()) {
            ItemStackKey key = entry.getKey();
            int remaining = entry.getValue();
            while (remaining > 0) {
                int chunkSize = Math.min(key.getMaxStackSize(), remaining);
                chunks.add(new DataHolderPrimary(key, chunkSize));
                remaining -= chunkSize;
            }
        }
        return chunks;
    }

    private static void sortStackChunksByCategory(List<DataHolderPrimary> chunks) {
        Comparator comparator = ItemCategoryClassifier.INSTANCE.getComparatorPrimary();
        CollectionsKt.sortWith(chunks, (first, second) -> {
            ItemStack firstStack = ((DataHolderPrimary) first).getContext().getTemplateStack();
            ItemStack secondStack = ((DataHolderPrimary) second).getContext().getTemplateStack();
            return comparator.compare(firstStack, secondStack);
        });
    }

    private static void placeChunksIntoSpots(
            List<StoragePageSpot> spots,
            List<DataHolderPrimary> chunks,
            HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets
    ) {
        for (int index = 0; index < spots.size(); index++) {
            DataHolderPrimary chunk = (DataHolderPrimary) CollectionsKt.getOrNull(chunks, index);
            PresetSlotTarget target = chunk != null
                    ? new PresetSlotTarget(chunk.getContext(), chunk.getCount())
                    : new PresetSlotTarget(null, 0);
            planTargets.put(spots.get(index), target);
        }
    }

    private static int distributeWithOverflow(
            List<StoragePageSpot> availableSpots,
            HashSet<StoragePageSpot> availableSpotSet,
            HashMap<StoragePageSpot, ItemStack> pageStackMap,
            List<DataHolder> collectedItems,
            LinkedHashMap<ItemStackKey, Integer> remainingCounts,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets,
            HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets,
            HashSet<StorageOverlayEntry> overflowSources
    ) {
        HashMap<ItemStackKey, Integer> inPlaceCounts = sumInPlaceCounts(collectedItems, availableSpotSet);
        HashMap<ItemStackKey, Integer> surplusInPlace = computeSurplusCounts(inPlaceCounts, remainingCounts);
        List<StoragePageSpot> reusableSpots = retainInPlaceAndCollectFreeSpots(availableSpots, pageStackMap, surplusInPlace, planTargets);

        List<DataHolderPrimary> incomingChunks = buildIncomingChunks(remainingCounts, inPlaceCounts);
        sortStackChunksByCategory(incomingChunks);
        placeChunksIntoSpots(reusableSpots, incomingChunks, planTargets);

        HashMap<ItemStackKey, Integer> unplacedCounts = sumOverflowChunks(incomingChunks, reusableSpots.size());
        return markOverflowSources(collectedItems, availableSpotSet, matchedTargets, unplacedCounts, overflowSources);
    }

    private static HashMap<ItemStackKey, Integer> sumInPlaceCounts(
            List<DataHolder> collectedItems,
            HashSet<StoragePageSpot> availableSpotSet
    ) {
        HashMap<ItemStackKey, Integer> counts = new HashMap<>();
        for (DataHolder holder : collectedItems) {
            if (CollectionsKt.contains(availableSpotSet, holder.getContext())) {
                counts.merge(holder.getContextPrimary(), holder.getItemStack().getCount(), Integer::sum);
            }
        }
        return counts;
    }

    private static HashMap<ItemStackKey, Integer> computeSurplusCounts(
            HashMap<ItemStackKey, Integer> inPlaceCounts,
            LinkedHashMap<ItemStackKey, Integer> remainingCounts
    ) {
        HashMap<ItemStackKey, Integer> surplus = new HashMap<>();
        for (Entry<ItemStackKey, Integer> entry : inPlaceCounts.entrySet()) {
            int needed = remainingCounts.getOrDefault(entry.getKey(), 0);
            int diff = entry.getValue() - needed;
            if (diff > 0) {
                surplus.put(entry.getKey(), diff);
            }
        }
        return surplus;
    }

    private static List<StoragePageSpot> retainInPlaceAndCollectFreeSpots(
            List<StoragePageSpot> availableSpots,
            HashMap<StoragePageSpot, ItemStack> pageStackMap,
            HashMap<ItemStackKey, Integer> surplusInPlace,
            HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets
    ) {
        List<StoragePageSpot> reusableSpots = new ArrayList<>();
        for (StoragePageSpot spot : availableSpots) {
            ItemStack existing = pageStackMap.getOrDefault(spot, ItemStack.EMPTY);
            if (existing.isEmpty()) {
                reusableSpots.add(spot);
                continue;
            }
            ItemStackKey key = ItemStackKey.COMPANION.of(existing);
            int surplus = surplusInPlace.getOrDefault(key, 0);
            if (surplus >= existing.getCount()) {
                surplusInPlace.put(key, surplus - existing.getCount());
                planTargets.put(spot, new PresetSlotTarget(null, 0));
                reusableSpots.add(spot);
            } else {
                planTargets.put(spot, new PresetSlotTarget(key, existing.getCount()));
            }
        }
        return reusableSpots;
    }

    private static List<DataHolderPrimary> buildIncomingChunks(
            LinkedHashMap<ItemStackKey, Integer> remainingCounts,
            HashMap<ItemStackKey, Integer> inPlaceCounts
    ) {
        List<DataHolderPrimary> chunks = new ArrayList<>();
        for (Entry<ItemStackKey, Integer> entry : remainingCounts.entrySet()) {
            ItemStackKey key = entry.getKey();
            int deficit = entry.getValue() - inPlaceCounts.getOrDefault(key, 0);
            while (deficit > 0) {
                int chunkSize = Math.min(key.getMaxStackSize(), deficit);
                chunks.add(new DataHolderPrimary(key, chunkSize));
                deficit -= chunkSize;
            }
        }
        return chunks;
    }

    private static HashMap<ItemStackKey, Integer> sumOverflowChunks(List<DataHolderPrimary> chunks, int placedCount) {
        HashMap<ItemStackKey, Integer> overflow = new HashMap<>();
        for (DataHolderPrimary chunk : CollectionsKt.drop(chunks, placedCount)) {
            overflow.merge(chunk.getContext(), chunk.getCount(), Integer::sum);
        }
        return overflow;
    }

    private static int markOverflowSources(
            List<DataHolder> collectedItems,
            HashSet<StoragePageSpot> availableSpotSet,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets,
            HashMap<ItemStackKey, Integer> unplacedCounts,
            HashSet<StorageOverlayEntry> overflowSources
    ) {
        List<DataHolder> externalItems = new ArrayList<>();
        for (DataHolder holder : collectedItems) {
            if (!CollectionsKt.contains(availableSpotSet, holder.getContext())) {
                externalItems.add(holder);
            }
        }
        List<DataHolder> ordered = CollectionsKt.sortedWith(externalItems, (first, second) -> {
            int firstPinned = isMatchedStorageSpot(((DataHolder) first).getContext(), matchedTargets) ? 1 : 0;
            int secondPinned = isMatchedStorageSpot(((DataHolder) second).getContext(), matchedTargets) ? 1 : 0;
            return ComparisonsKt.compareValues(firstPinned, secondPinned);
        });
        int overflowTotal = 0;
        for (DataHolder holder : ordered) {
            int unplaced = unplacedCounts.getOrDefault(holder.getContextPrimary(), 0);
            if (unplaced > 0) {
                overflowSources.add(holder.getContext());
                overflowTotal += holder.getItemStack().getCount();
                unplacedCounts.put(holder.getContextPrimary(), unplaced - holder.getItemStack().getCount());
            }
        }
        return overflowTotal;
    }

    private static boolean isMatchedStorageSpot(
            StorageOverlayEntry entry,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets
    ) {
        return entry instanceof StoragePageSpot && matchedTargets.containsKey(entry);
    }

    private void populatePinnedPageTargets(
            StorageSortContext context,
            HashSet<StoragePageSpot> availableSpotSet,
            HashSet<StorageOverlayEntry> overflowSources,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets,
            HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets
    ) {
        for (Pair pair : (Iterable<Pair>) context.getItems()) {
            StoragePageKey pageKey = (StoragePageKey) pair.component1();
            if (!context.getItemSet().contains(pageKey)) {
                continue;
            }
            List stacks = (List) pair.component2();
            for (int idx = 0; idx < stacks.size(); idx++) {
                StoragePageSpot spot = new StoragePageSpot(pageKey, idx);
                if (availableSpotSet.contains(spot) || this.canHandleItemStack((ItemStack) stacks.get(idx))) {
                    continue;
                }
                if (overflowSources.contains(spot)) {
                    planTargets.remove(spot);
                } else {
                    PresetSlotTarget target = matchedTargets.get(spot);
                    planTargets.put(spot, target != null ? target : new PresetSlotTarget(null, 0));
                }
            }
        }
    }

    private void populateInventorySourceClears(
            StorageSortContext context,
            HashSet<StorageOverlayEntry> overflowSources,
            HashMap<StorageOverlayEntry, PresetSlotTarget> planTargets
    ) {
        Iterator iterator = context.getItemSetPrimary().iterator();
        while (iterator.hasNext()) {
            int slot = ((Number) iterator.next()).intValue();
            if (this.canHandleItemStack((ItemStack) CollectionsKt.getOrNull(context.getItemsPrimary(), slot))) {
                continue;
            }
            InvSpot invSpot = new InvSpot(slot);
            if (overflowSources.contains(invSpot)) {
                planTargets.remove(invSpot);
            } else {
                planTargets.put(invSpot, new PresetSlotTarget(null, 0));
            }
        }
    }

    public final boolean canHandleItemStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.endsWith("_stained_glass") || path.endsWith("_stained_glass_pane");
    }

    private static void processOrderedMap(
            LinkedHashMap<ItemStackKey, Integer> remainingCounts,
            HashMap<StoragePageSpot, PresetSlotTarget> matchedTargets,
            PageSpotHolder holder,
            ItemStackKey key
    ) {
        int available = remainingCounts.getOrDefault(key, 0);
        int assigned = Math.min(key.getMaxStackSize(), available);
        if (assigned > 0) {
            matchedTargets.put(holder.getPageSpot(), new PresetSlotTarget(key, assigned));
            remainingCounts.put(key, available - assigned);
        }
    }

    public static final Integer resolveIndexForFunction(Function2 block, Object first, Object second) {
        return (Integer) block.invoke(first, second);
    }

    public static final Integer resolveIndexForFunctionPrimary(Function2 block, Object first, Object second) {
        return (Integer) block.invoke(first, second);
    }

    public static final Integer resolveIndexForFunctionSecondary(Function2 block, Object first, Object second) {
        return (Integer) block.invoke(first, second);
    }

    public record DataHolder(StorageOverlayEntry context, ItemStack itemStack, ItemStackKey contextPrimary) {
        public StorageOverlayEntry getContext() {
            return this.context;
        }

        public ItemStack getItemStack() {
            return this.itemStack;
        }

        public ItemStackKey getContextPrimary() {
            return this.contextPrimary;
        }
    }

    public record PageSpotHolder(StoragePageSpot pageSpot, PresetItemMatcher context) {
        public StoragePageSpot getPageSpot() {
            return this.pageSpot;
        }

        public PresetItemMatcher getContext() {
            return this.context;
        }
    }

    public record DataHolderPrimary(ItemStackKey context, int count) {
        public ItemStackKey getContext() {
            return this.context;
        }

        public int getCount() {
            return this.count;
        }
    }
}
