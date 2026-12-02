package zip.nebula.client.feature.inventoryqol.presets.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PageKeyHolder;
import zip.nebula.client.feature.inventoryqol.presets.PresetApplyPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetApplyPlanner;
import zip.nebula.client.feature.inventoryqol.presets.PresetApplySnapshot;
import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotTarget;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageSpot;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsTasks;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageAutoSorter;
import zip.nebula.client.feature.inventoryqol.presets.sort.StoragePlanStep;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortContext;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortPlanner;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortSnapshot;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class StoragePlanTaskSteps {

    private StoragePlanTaskSteps() {
    }

    public static List<ItemStack> snapshotPlayerInventory(LocalPlayer player) {
        List<ItemStack> items = new ArrayList<>(36);
        for (int idx = 0; idx < 36; idx++) {
            items.add(player.getInventory().getItem(idx));
        }
        return items;
    }

    public static PresetDiffPlan buildDiffPlanForHolder(
            StoragePresetsFeature feature,
            PageKeyHolder holder,
            List<ItemStack> inventoryStacks,
            boolean storageAccessAllowed
    ) {
        StoragePresetsFeature.DataHolderPrimary dataHolder = holder.getDataHolderPrimary();
        if (dataHolder != null) {
            return new PresetDiffPlan(dataHolder.getCacheMap(), false, 0);
        }
        StoragePresetsFeature.PageSpotHolder pageSpotHolder = holder.getPageSpotHolder();
        if (pageSpotHolder != null) {
            StoragePlanStep step = StorageSortPlanner.INSTANCE.computeStoragePlanStep(
                    new StorageSortSnapshot(
                            collectKnownPagePairs(feature, false),
                            feature.getUiStatePrimary().getSecondaryObservableMap().toMap(),
                            feature.getUiStatePrimary().getAlternateObservableMap().toMap(),
                            inventoryStacks,
                            CollectionsKt.toSet(holder.getSeenSet())
                    ),
                    pageSpotHolder.getPageSpot()
            );
            pageSpotHolder.setCount(step.getCount());
            pageSpotHolder.setEnabled(step.isEnabled());
            return step.getContext();
        }
        StoragePresetsFeature.PresetHolder presetHolder = holder.getPresetHolder();
        if (presetHolder != null) {
            List<Pair<StoragePageKey, List>> pagePairs = storageAccessAllowed
                    ? collectKnownPagePairs(feature, false)
                    : CollectionsKt.emptyList();
            PresetApplyPlan applyPlan = PresetApplyPlanner.INSTANCE.computePresetApplyPlan(
                    presetHolder.getPreset(),
                    new PresetApplySnapshot(
                            pagePairs,
                            feature.getUiStatePrimary().getSecondaryObservableMap().toMap(),
                            feature.getUiStatePrimary().getAlternateObservableMap().toMap(),
                            feature.getUiStatePrimary().getFallbackObservableMap().toMap(),
                            inventoryStacks,
                            CollectionsKt.toSet(holder.getSeenSet())
                    )
            );
            presetHolder.setItems(applyPlan.getItems());
            presetHolder.setCount(applyPlan.getCount());
            presetHolder.setEnabled(applyPlan.isEnabled());
            return applyPlan.getContext();
        }
        if (holder.getPageKey() != null) {
            List pageStacks = (List) feature.getUiState().getObservableMap().get(holder.getPageKey());
            if (pageStacks == null) {
                return null;
            }
            return StorageAutoSorter.INSTANCE.resolveContextForPageKey(
                    holder.getPageKey(),
                    pageStacks,
                    feature.getUiStatePrimary().getNONEEnum(holder.getPageKey()) == StorageSortAction.AUTO_SORT,
                    (List) feature.getUiStatePrimary().getAlternateObservableMap().get(holder.getPageKey())
            );
        }
        List<Pair<StoragePageKey, List>> activePagePairs = collectKnownPagePairs(feature, true);
        Set<StoragePageKey> autoSortPages = collectAutoSortPageSet(feature, activePagePairs);
        return StorageAutoSorter.INSTANCE.computeContext(
                new StorageSortContext(
                        activePagePairs,
                        feature.getUiStatePrimary().getAlternateObservableMap().toMap(),
                        autoSortPages,
                        inventoryStacks,
                        CollectionsKt.toSet(holder.getSeenSet()),
                        true
                )
        );
    }

    private static List<Pair<StoragePageKey, List>> collectKnownPagePairs(
            StoragePresetsFeature feature,
            boolean excludeNoneSortAction
    ) {
        List<Pair<StoragePageKey, List>> pairs = new ArrayList<>();
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            if (excludeNoneSortAction && feature.getUiStatePrimary().getNONEEnum(pageKey) == StorageSortAction.NONE) {
                continue;
            }
            List stacks = (List) feature.getUiState().getObservableMap().get(pageKey);
            if (stacks != null) {
                pairs.add(TuplesKt.to(pageKey, stacks));
            }
        }
        return pairs;
    }

    private static Set<StoragePageKey> collectAutoSortPageSet(
            StoragePresetsFeature feature,
            List<Pair<StoragePageKey, List>> activePagePairs
    ) {
        Set<StoragePageKey> autoSortPages = new HashSet<>();
        for (Pair<StoragePageKey, List> pair : activePagePairs) {
            StoragePageKey pageKey = pair.getFirst();
            if (feature.getUiStatePrimary().getNONEEnum(pageKey) == StorageSortAction.AUTO_SORT) {
                autoSortPages.add(pageKey);
            }
        }
        return autoSortPages;
    }

    public static int populateNeededMapAndCountClears(
            StoragePresetsFeature feature,
            PresetDiffPlan diffPlan,
            StoragePageKey currentPageKey,
            List<ItemStack> inventoryStacks,
            PageKeyHolder holder
    ) {
        HashMap<ItemStackKey, Integer> neededOnOtherPages = new HashMap<>();
        int clearCount = 0;
        for (Entry entry : (Iterable<Entry>) diffPlan.getSlotTargets().entrySet()) {
            StorageOverlayEntry spot = (StorageOverlayEntry) entry.getKey();
            PresetSlotTarget target = (PresetSlotTarget) entry.getValue();
            ItemStack currentStack = resolveSpotStack(feature, inventoryStacks, spot);
            if (diffPlan.shouldClearSlot(spot, currentStack)) {
                clearCount++;
            }
            ItemStackKey targetKey = target.getItemKey();
            if (targetKey != null
                    && spot instanceof StoragePageSpot pageSpot
                    && !Objects.equals(pageSpot.getKey(), currentPageKey)
                    && diffPlan.needsItemAtSlot(spot, currentStack, targetKey)) {
                int delta = !currentStack.isEmpty() && Objects.equals(ItemStackKey.COMPANION.of(currentStack), targetKey)
                        ? target.getDesiredCount() - currentStack.getCount()
                        : target.getDesiredCount();
                neededOnOtherPages.merge(
                        targetKey,
                        delta,
                        (first, second) -> StoragePresetsFeature.resolveIndexForFunctionSecondary(StoragePresetsFeature.PlusRef.INSTANCE, first, second)
                );
            }
        }
        for (Object slotObj : holder.getSeenSet()) {
            int slot = ((Number) slotObj).intValue();
            ItemStack stack = (ItemStack) CollectionsKt.getOrNull(inventoryStacks, slot);
            if (stack != null && !stack.isEmpty()) {
                Function2 deductFn = (keyArg, countArg) -> StoragePresetsFeature.resolveIndexForItemStackPrimary(
                        stack, (ItemStackKey) keyArg, (Integer) countArg
                );
                neededOnOtherPages.computeIfPresent(
                        ItemStackKey.COMPANION.of(stack),
                        (keyArg, countArg) -> StoragePresetsFeature.resolveIndexForFunction(deductFn, keyArg, countArg)
                );
            }
        }
        holder.setCacheMap(neededOnOtherPages);
        return clearCount;
    }

    private static ItemStack resolveSpotStack(
            StoragePresetsFeature feature,
            List<ItemStack> inventoryStacks,
            StorageOverlayEntry spot
    ) {
        return switch ((Object) spot) {
            case StoragePageSpot pageSpot -> {
                List pageStacks = (List) feature.getUiState().getObservableMap().get(pageSpot.getKey());
                ItemStack stack = pageStacks != null ? (ItemStack) CollectionsKt.getOrNull(pageStacks, pageSpot.getIndex()) : null;
                yield stack != null ? stack : ItemStack.EMPTY;
            }
            case InvSpot invSpot -> {
                ItemStack stack = (ItemStack) CollectionsKt.getOrNull(inventoryStacks, invSpot.getSlot());
                yield stack != null ? stack : ItemStack.EMPTY;
            }
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    public static Map<Integer, ItemStack> collectNonEmptySeenInventoryMap(LocalPlayer player, PageKeyHolder holder) {
        if (player == null || player.getInventory() == null) {
            return MapsKt.emptyMap();
        }
        Inventory inventory = player.getInventory();
        List<Pair<Integer, ItemStack>> pairs = new ArrayList<>();
        for (Object item : holder.getSeenSet()) {
            int slot = ((Number) item).intValue();
            ItemStack stack = inventory.getItem(slot);
            if (stack != null && !stack.isEmpty()) {
                pairs.add(TuplesKt.to(slot, stack));
            }
        }
        return MapsKt.toMap(pairs);
    }

    public static void logSortCompletion(
            StoragePresetsFeature feature,
            PageKeyHolder holder,
            LocalPlayer player,
            String stopReason
    ) {
        int remainingSeenItems = sumSeenSlotCounts(player, holder);
        List<String> notes = buildSortNotes(holder, remainingSeenItems);
        String targetName = resolveSortTargetLabel(feature, holder);
        String baseMessage = buildSortBaseMessage(targetName, holder.getCountExtra(), stopReason);
        String fullMessage = appendCapitalizedNotes(baseMessage, notes);
        if (stopReason == null && notes.isEmpty()) {
            NebulaChatLogger.processText("Storage", fullMessage);
        } else {
            NebulaChatLogger.processTextPrimary("Storage", fullMessage);
        }
        NebulaChatLogger.logText("Storage", "Sort ended after " + holder.getCount() + " page visits");
    }

    private static int sumSeenSlotCounts(LocalPlayer player, PageKeyHolder holder) {
        if (player == null || player.getInventory() == null) {
            return 0;
        }
        Inventory inventory = player.getInventory();
        int total = 0;
        for (Object item : holder.getSeenSet()) {
            ItemStack stack = inventory.getItem(((Number) item).intValue());
            if (stack != null && !stack.isEmpty()) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static List<String> buildSortNotes(PageKeyHolder holder, int remainingSeenItems) {
        List<String> builder = CollectionsKt.createListBuilder();
        PresetDiffPlan diffPlan = holder.getContext();
        if (diffPlan != null && diffPlan.getEstimatedMoves() > 0) {
            String moveNote = diffPlan.isComplete()
                    ? "the stash is full, " + diffPlan.getEstimatedMoves() + " items stayed where they were"
                    : diffPlan.getEstimatedMoves() + " items had no free slot";
            builder.add(moveNote);
        }
        if (holder.isEnabledExtra()) {
            builder.add("some items stayed because no main inventory slot was free to carry them");
        }
        if (remainingSeenItems > 0) {
            builder.add(remainingSeenItems + " items are still in your inventory, the next sort puts them back");
        }
        return CollectionsKt.build(builder);
    }

    private static String resolveSortTargetLabel(StoragePresetsFeature feature, PageKeyHolder holder) {
        StoragePageKey pageKey = holder.getPageKey();
        if (pageKey != null) {
            String title = feature.getUiStatePrimary().getText(pageKey);
            if (title != null) {
                return title;
            }
        }
        return "storage";
    }

    private static String buildSortBaseMessage(String targetName, int clicks, String stopReason) {
        if (stopReason == null) {
            return "Sorted " + targetName + ", " + clicks + " clicks";
        }
        if (Objects.equals(stopReason, "stopped")) {
            return "Stopped sorting " + targetName + " after " + clicks + " clicks";
        }
        return "Stopped sorting " + targetName + ": " + stopReason;
    }

    public static String appendCapitalizedNotes(String baseMessage, List<String> notes) {
        if (notes.isEmpty()) {
            return baseMessage + ".";
        }
        String joined = KotlinStringUtils.joinToString(notes, ", ");
        if (joined.isEmpty()) {
            return baseMessage + ". .";
        }
        String capitalized = String.valueOf(joined.charAt(0)).toUpperCase(Locale.ROOT) + joined.substring(1);
        return baseMessage + ". " + capitalized + ".";
    }

    public static boolean needsPetSwap(String petUniqueId) {
        if (petUniqueId == null) {
            return false;
        }
        SkyBlockPet pet = PetsFeature.INSTANCE.resolveContextForLabel(petUniqueId);
        boolean alreadyActive = pet != null && Objects.equals(pet.getUniqueId(), PetsFeature.INSTANCE.getUiState().getUiStateSecondary());
        return !alreadyActive;
    }

    public static void triggerPetSwapIfNeeded(String petUniqueId) {
        if (PetsFeature.INSTANCE.canHandleLabel(petUniqueId)) {
            return;
        }
        SkyBlockPet pet = PetsFeature.INSTANCE.resolveContextForLabel(petUniqueId);
        if (pet != null) {
            PetSwapperTask.INSTANCE.processText(pet.getName(), new PetSwapperTask.PetSettings(null, null, 3, null));
        }
    }

    public static void finishPresetApplication(
            PageKeyHolder holder,
            StoragePresetsFeature.PresetHolder presetHolder,
            LocalPlayer player,
            String stopReason,
            boolean storageAllowed
    ) {
        String petId = stopReason == null ? presetHolder.getPreset().getPet() : null;
        closeOrReopenPresetScreen(presetHolder.getNothingOption(), player, petId);
        if (petId != null) {
            triggerPetSwapIfNeeded(petId);
            if (presetHolder.getNothingOption() == StoragePresetsFeature.NothingOption.INVENTORY) {
                StoragePresetsTasks.extendPetReopenDeadline(5000L);
            }
        }
        List<String> notes = buildPresetCompletionNotes(presetHolder, storageAllowed);
        String baseMessage = buildPresetBaseMessage(presetHolder.getPreset().getName(), stopReason);
        String fullMessage = notes.isEmpty()
                ? baseMessage + "."
                : baseMessage + ", " + KotlinStringUtils.joinToString(notes, ", ") + ".";
        if (stopReason == null && notes.isEmpty()) {
            NebulaChatLogger.processText("Storage", fullMessage);
        } else {
            NebulaChatLogger.processTextPrimary("Storage", fullMessage);
        }
        NebulaChatLogger.logText("Storage", "Preset took " + holder.getCountExtra() + " clicks over " + holder.getCount() + " menus");
    }

    private static void closeOrReopenPresetScreen(
            StoragePresetsFeature.NothingOption screenOption,
            LocalPlayer player,
            String petId
    ) {
        Screen currentScreen = MinecraftAccessor.getInstance().gui.screen();
        switch (screenOption) {
            case NOTHING -> {
                if (currentScreen != null) {
                    player.closeContainer();
                }
            }
            case INVENTORY -> {
                if (!(currentScreen instanceof InventoryScreen)) {
                    if (currentScreen != null) {
                        player.closeContainer();
                    }
                    if (petId == null) {
                        MinecraftAccessor.getInstance().gui.setScreen(new InventoryScreen(player));
                    }
                }
            }
            case STORAGE, OTHER -> {
            }
        }
    }

    private static List<String> buildPresetCompletionNotes(
            StoragePresetsFeature.PresetHolder presetHolder,
            boolean storageAllowed
    ) {
        List<String> builder = CollectionsKt.createListBuilder();
        if (!presetHolder.getItems().isEmpty()) {
            String missingNames = KotlinStringUtils.joinToString(
                    CollectionsKt.take(presetHolder.getItems(), 3),
                    ", ",
                    matcher -> StoragePresetsTasks.resolveTextForMatcher((PresetItemMatcher) matcher)
            );
            String moreSuffix = presetHolder.getItems().size() > 3 ? " and " + (presetHolder.getItems().size() - 3) + " more" : "";
            builder.add("missing " + missingNames + moreSuffix);
        }
        if (presetHolder.getCount() > 0) {
            builder.add(presetHolder.getCount() + " items had nowhere to go");
        }
        if (!storageAllowed && !presetHolder.getItems().isEmpty()) {
            builder.add("storage can't be opened here");
        }
        return CollectionsKt.build(builder);
    }

    private static String buildPresetBaseMessage(String presetName, String stopReason) {
        if (stopReason == null) {
            return "Applied " + presetName;
        }
        if (Objects.equals(stopReason, "stopped")) {
            return "Stopped applying " + presetName;
        }
        return "Stopped applying " + presetName + ": " + stopReason;
    }

    public static Pair<Integer, PresetItemMatcher> findMatchingPresetOrPageSlot(
            StoragePresetsFeature feature,
            String editingPresetId,
            StoragePageKey editingPageKey,
            ItemStack stack
    ) {
        if (editingPresetId != null) {
            InventoryPreset preset = feature.getUiStatePrimary().resolveTextPrimary(editingPresetId);
            if (preset != null) {
                for (int idx = 0; idx < 36; idx++) {
                    PresetItemMatcher matcher = preset.getSlotOrAny(idx).getItem();
                    if (matcher != null && matcher.matches(stack)) {
                        return TuplesKt.to(idx, matcher);
                    }
                }
            }
        }
        if (editingPageKey != null) {
            List matchers = (List) feature.getUiStatePrimary().getAlternateObservableMap().get(editingPageKey);
            if (matchers != null) {
                for (int idx = 0; idx < matchers.size(); idx++) {
                    PresetItemMatcher matcher = (PresetItemMatcher) matchers.get(idx);
                    if (matcher != null && matcher.matches(stack)) {
                        return TuplesKt.to(idx, matcher);
                    }
                }
            }
        }
        return null;
    }

    public static String resolvePageSpotItemName(StoragePresetsFeature feature, StoragePageSpot spot) {
        List matchers = (List) feature.getUiStatePrimary().getAlternateObservableMap().get(spot.getKey());
        if (matchers != null) {
            PresetItemMatcher matcher = (PresetItemMatcher) CollectionsKt.getOrNull(matchers, spot.getIndex());
            if (matcher != null && matcher.getPreviewStack() != null) {
                String cleanName = PresetItemMatcher.COMPANION.extractCleanName(matcher.getPreviewStack());
                if (cleanName != null) {
                    return cleanName;
                }
            }
        }
        return "its item";
    }

    public static boolean hasAnyAutoSortPage(StoragePresetsFeature feature) {
        for (StoragePageKey pageKey : (Iterable<StoragePageKey>) feature.getUiState().getObservableList()) {
            if (feature.getUiStatePrimary().getNONEEnum(pageKey) == StorageSortAction.AUTO_SORT) {
                return true;
            }
        }
        return false;
    }
}
