package zip.nebula.client.feature.inventoryqol.presets;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.task.StoragePhaseTaskSteps;
import zip.nebula.client.feature.inventoryqol.presets.task.StoragePlanTaskSteps;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;

/** Extracted helper routines for {@link StoragePresetsFeature}. */
public final class StoragePresetsTasks {

    private StoragePresetsTasks() {
    }

    public static ItemStack computeMenuSlotStack(AbstractContainerMenu menu, int slotIndex) {
        return StoragePresetsFeature.computeItemStack(menu, slotIndex);
    }

    public static List resolveItemsForEntries(
            ArrayList entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            ItemStackKey stackKey
    ) {
        return StoragePresetsFeature.resolveItemsForEntries(entries, diffPlan, menu, stackKey);
    }

    public static boolean matchesEntries(
            ArrayList entries,
            PresetDiffPlan diffPlan,
            AbstractContainerMenu menu,
            ItemStack stack
    ) {
        return StoragePresetsFeature.matchesEntries(entries, diffPlan, menu, stack);
    }

    public static CharSequence resolveTextForMatcher(PresetItemMatcher matcher) {
        return StoragePresetsFeature.resolveTextForContext(matcher);
    }

    public static void extendPetReopenDeadline(long deltaMs) {
        StoragePresetsFeature.lastTimestampMs = System.currentTimeMillis() + deltaMs;
    }

    static StoragePresetsFeature.Phase computePhase(
            StoragePresetsFeature self,
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey,
            PageKeyHolder holder,
            boolean allowHotbarSwaps,
            boolean dryRun
    ) {
        PresetDiffPlan diffPlan = holder.getContext();
        if (diffPlan == null) {
            return StoragePresetsFeature.Phase.DONE;
        }
        ArrayList<Pair<StorageOverlayEntry, Integer>> entries = StoragePhaseTaskSteps.collectMenuSlotEntries(menu, currentPageKey);
        Pair<StorageOverlayEntry, Integer> freeMainInvPair = StoragePhaseTaskSteps.findFreeMainInvPair(entries, diffPlan, menu, holder);
        ItemStack carried = menu.getCarried();
        if (!carried.isEmpty()) {
            return handleCarriedPhase(self, menu, currentPageKey, holder, diffPlan, entries, carried, freeMainInvPair, dryRun);
        }
        if (allowHotbarSwaps) {
            Pair<Integer, Integer> swapAction = StoragePhaseTaskSteps.findHotbarSwapAction(entries, diffPlan, menu);
            if (swapAction != null) {
                return dryRun
                        ? StoragePresetsFeature.Phase.CLICKED
                        : self.computePhaseAlt(menu, holder, swapAction.getFirst(), swapAction.getSecond());
            }
        }
        Pair<StorageOverlayEntry, Integer> invClear = StoragePhaseTaskSteps.findInventoryClearTarget(entries, diffPlan, menu);
        if (invClear != null) {
            return dryRun
                    ? StoragePresetsFeature.Phase.CLICKED
                    : self.computePhase(menu, holder, invClear.getFirst(), invClear.getSecond());
        }
        Pair<StorageOverlayEntry, Integer> storageClear = StoragePhaseTaskSteps.findStorageClearTarget(
                entries, diffPlan, menu, holder, freeMainInvPair, dryRun
        );
        if (storageClear != null) {
            return dryRun
                    ? StoragePresetsFeature.Phase.CLICKED
                    : self.computePhase(menu, holder, storageClear.getFirst(), storageClear.getSecond());
        }
        return StoragePresetsFeature.Phase.DONE;
    }

    private static StoragePresetsFeature.Phase handleCarriedPhase(
            StoragePresetsFeature self,
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey,
            PageKeyHolder holder,
            PresetDiffPlan diffPlan,
            ArrayList<Pair<StorageOverlayEntry, Integer>> entries,
            ItemStack carried,
            Pair<StorageOverlayEntry, Integer> freeMainInvPair,
            boolean dryRun
    ) {
        if (dryRun) {
            return StoragePresetsFeature.Phase.CLICKED;
        }
        ItemStackKey carriedKey = ItemStackKey.COMPANION.of(carried);
        Pair<StorageOverlayEntry, Integer> fallbackPair = freeMainInvPair != null
                ? freeMainInvPair
                : StoragePhaseTaskSteps.findOriginEmptyInvPair(entries, menu, holder);
        Pair<StorageOverlayEntry, Integer> targetPair = StoragePhaseTaskSteps.selectCarriedTargetPair(
                entries, diffPlan, menu, carriedKey, fallbackPair
        );
        if (targetPair != null) {
            return self.computePhase(menu, holder, targetPair.getFirst(), targetPair.getSecond());
        }
        if (fallbackPair != null) {
            if (holder.getContextSecondary() instanceof StoragePageSpot) {
                Function2 deductFn = (keyArg, countArg) -> StoragePresetsFeature.resolveIndexForItemStack(
                        carried, (ItemStackKey) keyArg, (Integer) countArg
                );
                holder.getCacheMap().computeIfPresent(
                        carriedKey,
                        (keyArg, countArg) -> StoragePresetsFeature.resolveIndexForFunctionPrimary(deductFn, keyArg, countArg)
                );
            }
            return self.computePhase(menu, holder, fallbackPair.getFirst(), fallbackPair.getSecond());
        }
        return self.computePhase(menu, currentPageKey, holder);
    }

    static void applyPageKeyHolderAlt(StoragePresetsFeature self, PageKeyHolder holder, StoragePageKey currentPageKey) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        List<ItemStack> inventoryStacks = StoragePlanTaskSteps.snapshotPlayerInventory(player);
        PresetDiffPlan diffPlan = StoragePlanTaskSteps.buildDiffPlanForHolder(self, holder, inventoryStacks, self.isReadyFallback());
        if (diffPlan == null) {
            return;
        }
        holder.setContext(diffPlan);
        int clearCount = StoragePlanTaskSteps.populateNeededMapAndCountClears(self, diffPlan, currentPageKey, inventoryStacks, holder);
        self.setCountStateFallback(clearCount);
    }

    static void applyPageKeyHolder(StoragePresetsFeature self, PageKeyHolder holder, String stopReason) {
        if (StoragePresetsFeature.pageKeyHolder != holder) {
            return;
        }
        StoragePresetsFeature.pageKeyHolder = null;
        self.setUiStateMapped(false);
        self.setUiStateIndexed(null);
        self.setUiStateFiltered(false);
        self.setUiStateSorted(false);
        self.setUiStateGrouped(false);
        self.setCountStateFallback(0);

        LocalPlayer player = MinecraftAccessor.getPlayer();
        Map<Integer, ItemStack> leftoverSeenMap = StoragePlanTaskSteps.collectNonEmptySeenInventoryMap(player, holder);
        if (!leftoverSeenMap.isEmpty()) {
            self.getUiStatePrimary().applyLookupMap(leftoverSeenMap);
        }

        StoragePresetsFeature.PresetHolder presetHolder = holder.getPresetHolder();
        if (presetHolder != null) {
            self.applyPageKeyHolderAlt(holder, presetHolder, stopReason);
            return;
        }
        StoragePresetsFeature.PageSpotHolder pageSpotHolder = holder.getPageSpotHolder();
        if (pageSpotHolder != null) {
            self.applyPageKeyHolder(holder, pageSpotHolder, stopReason);
            return;
        }
        if (holder.getDataHolderPrimary() != null) {
            self.resetState(stopReason);
            return;
        }
        StoragePlanTaskSteps.logSortCompletion(self, holder, player, stopReason);
    }

    static StoragePageKey computePageKey(StoragePresetsFeature self, PageKeyHolder holder, StoragePageKey currentPageKey) {
        PresetDiffPlan diffPlan = holder.getContext();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (diffPlan == null || player == null) {
            return null;
        }
        List<ItemStack> inventoryStacks = StoragePlanTaskSteps.snapshotPlayerInventory(player);
        return StoragePhaseTaskSteps.selectBestNextPage(self, holder, diffPlan, currentPageKey, inventoryStacks);
    }

    static boolean canHandleKeyEventPrimary(StoragePresetsFeature self, KeyEvent keyEvent) {
        if (self.isUiStateMapped()) {
            if (keyEvent.isEscape()) {
                self.updateStateDerived();
            } else if (self.isUiStateSorted()) {
                self.canHandleKeyEventSecondary(keyEvent);
            }
            return true;
        }
        Key key = InputConstants.getKey(keyEvent);
        if (self.isUiStateLocal() || self.isUiStateDeferred()) {
            return handleKeybindCaptureEvent(self, keyEvent, key);
        }
        if (self.canHandleKeyEvent(keyEvent)) {
            return true;
        }
        if (!self.isReady()
                && self.getUiStateResolved() == null
                && self.getUiStateDerived() == null
                && self.getUiStateScoped() == null
                && self.canHandleKeyEventSecondary(keyEvent)) {
            return true;
        }
        if (self.getVanillaKey().isKey(key, keyEvent.modifiers())) {
            toggleVanillaStorageOverlay(self);
            return true;
        }
        if (keyEvent.isEscape() && dismissActiveSubPanelOnEscape(self)) {
            return true;
        }
        if (keyEvent.isEscape() || MinecraftAccessor.getInstance().options.keyInventory.matches(keyEvent)) {
            String pendingTitle = StoragePresetsFeature.labelPrimary;
            if (pendingTitle != null && System.currentTimeMillis() - StoragePresetsFeature.timestampAux < 2000L) {
                StoragePresetsFeature.labelSecondary = pendingTitle;
                StoragePresetsFeature.lastTimestampMsSecondary = System.currentTimeMillis() + 2500L;
            }
        }
        return false;
    }

    private static boolean handleKeybindCaptureEvent(StoragePresetsFeature self, KeyEvent keyEvent, Key key) {
        if (KeybindDisplayFormatter.INSTANCE.resolveCount(key) != 0) {
            return true;
        }
        Keybind keybind = keyEvent.isEscape() ? null : new Keybind(key, keyEvent.modifiers());
        if (self.isUiStateLocal()) {
            String presetId = self.getUiStateInitial();
            if (presetId != null) {
                self.applyLabelPrimary(presetId, keybind);
            }
        } else {
            String categoryId = self.getUiStateScoped();
            if (categoryId != null) {
                self.applyLabel(categoryId, keybind);
            }
        }
        self.setUiStateLocal(false);
        self.setUiStateDeferred(false);
        return true;
    }

    private static void toggleVanillaStorageOverlay(StoragePresetsFeature self) {
        self.setUiStateFallback(!self.isUiStateFallback());
        self.setUiStateResolved(null);
        self.clearFocusState();
        if (self.isUiStateFallback() && MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen containerScreen) {
            ContainerComposeOverlay.COMPANION.centerContainerVertically(containerScreen);
        }
    }

    private static boolean dismissActiveSubPanelOnEscape(StoragePresetsFeature self) {
        if (self.getUiStateResolved() != null) {
            self.setUiStateResolved(null);
            return true;
        }
        if (self.getUiStateDerived() != null) {
            self.updateStateAux();
            return true;
        }
        if (self.getUiStateScoped() != null) {
            self.updateStateFallback();
            return true;
        }
        if (self.getUiStateInitial() != null) {
            dismissPresetEditorStep(self);
            return true;
        }
        if (self.getUiStateActive() != null) {
            dismissPageEditorStep(self);
            return true;
        }
        return false;
    }

    private static void dismissPresetEditorStep(StoragePresetsFeature self) {
        if (self.getUiStateFinal() != null) {
            self.setUiStateFinal(null);
        } else if (self.getUiStateShared() != null) {
            self.setUiStateShared(null);
        } else if (self.getUiStateCached() != null) {
            self.updateState();
        } else {
            self.updateStateScoped();
        }
    }

    private static void dismissPageEditorStep(StoragePresetsFeature self) {
        if (self.getUiStateCurrent() != null) {
            self.setUiStateCurrent(null);
        } else if (self.getUiStateCached() != null) {
            self.updateState();
        } else {
            self.updateStatePrimary();
        }
    }

    static void applyLabelAlt(StoragePresetsFeature self, String presetId) {
        if (!self.isReadyPrimary() || self.isUiStateMapped() || StoragePresetsFeature.timestampHolderPrimary != null) {
            return;
        }
        if (MinecraftAccessor.getPlayer() == null) {
            return;
        }
        self.updateStateAlt();
        InventoryPreset preset = self.getUiStatePrimary().resolveTextPrimary(presetId);
        if (preset == null) {
            return;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        StoragePresetsFeature.NothingOption screenOption = classifyScreenForPreset(self, screen);
        if (screenOption == null) {
            return;
        }
        if (screenOption == StoragePresetsFeature.NothingOption.OTHER) {
            NebulaChatLogger.processTextPrimary("Storage", "Presets can't move items in this menu, close it first.");
            return;
        }
        if (screen instanceof AbstractContainerScreen containerScreen && !containerScreen.getMenu().getCarried().isEmpty()) {
            NebulaChatLogger.processTextPrimary("Storage", "Put the item on your cursor down first.");
            return;
        }
        self.getUiStatePrimary().applyTextPrimary(preset.getId());
        PageKeyHolder holder = new PageKeyHolder(null, new StoragePresetsFeature.PresetHolder(preset, screenOption));
        self.applyPageKeyHolderAlt(holder, null);
        if (self.canHandlePageKeyHolder(holder)) {
            self.applyPageKeyHolderSecondary(holder);
            NebulaChatLogger.logText("Storage", "Applying " + preset.getName());
            self.applyPageKeyHolderExtra(holder, System.currentTimeMillis());
            return;
        }
        handleNoMovePresetApply(preset, holder.getPresetHolder(), screenOption);
    }

    private static StoragePresetsFeature.NothingOption classifyScreenForPreset(StoragePresetsFeature self, Screen screen) {
        if (screen == null) {
            return StoragePresetsFeature.NothingOption.NOTHING;
        }
        if (screen instanceof InventoryScreen) {
            return StoragePresetsFeature.NothingOption.INVENTORY;
        }
        if (screen instanceof ContainerScreen && self.resolveContextForScreen(screen) != null) {
            return StoragePresetsFeature.NothingOption.STORAGE;
        }
        if (screen instanceof AbstractContainerScreen) {
            return StoragePresetsFeature.NothingOption.OTHER;
        }
        return null;
    }

    private static void handleNoMovePresetApply(
            InventoryPreset preset,
            StoragePresetsFeature.PresetHolder presetHolder,
            StoragePresetsFeature.NothingOption screenOption
    ) {
        String missingPreview = KotlinStringUtils.joinToString(
                CollectionsKt.take(presetHolder.getItems(), 3),
                ", ",
                matcher -> StoragePresetsFeature.resolveTextForContextPrimary((PresetItemMatcher) matcher)
        );
        boolean swappingPet = StoragePlanTaskSteps.needsPetSwap(preset.getPet());
        if (swappingPet) {
            StoragePlanTaskSteps.triggerPetSwapIfNeeded(preset.getPet());
            if (screenOption == StoragePresetsFeature.NothingOption.INVENTORY) {
                extendPetReopenDeadline(5000L);
            }
        }
        if (!presetHolder.getItems().isEmpty()) {
            String moreSuffix = presetHolder.getItems().size() > 3 ? " and more" : "";
            NebulaChatLogger.processTextPrimary("Storage", "Nothing to swap for " + preset.getName() + ", missing " + missingPreview + moreSuffix + ".");
        } else if (swappingPet) {
            NebulaChatLogger.processText("Storage", "Applied " + preset.getName() + ".");
        } else {
            NebulaChatLogger.processText("Storage", "Nothing to swap, " + preset.getName() + " is already on.");
        }
    }

    static void applyPageKeyHolderExtra(StoragePresetsFeature self, PageKeyHolder holder, long nowMs) {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        AbstractContainerMenu menu = screen instanceof AbstractContainerScreen containerScreen ? containerScreen.getMenu() : null;
        NamedStorageEntry storageEntry = screen instanceof ContainerScreen containerScreen ? self.resolveContextForScreen(containerScreen) : null;
        StoragePageKey currentPageKey = storageEntry instanceof StoragePageKey key ? key : null;

        if (holder.isEnabledFallback()) {
            if (menu != null && !menu.getCarried().isEmpty()) {
                if (self.canHandleTimestamp(nowMs) && self.computePhase(menu, currentPageKey, holder) == StoragePresetsFeature.Phase.STUCK) {
                    self.applyPageKeyHolder(holder, "nowhere to put the held item");
                }
            } else {
                self.applyPageKeyHolder(holder, "stopped");
            }
            return;
        }
        StoragePresetsFeature.PresetHolder presetHolder = holder.getPresetHolder();
        if (presetHolder != null) {
            self.applyPageKeyHolder(holder, presetHolder, menu, storageEntry, currentPageKey, nowMs);
            return;
        }
        if (menu == null || storageEntry == null) {
            return;
        }
        advanceStorageSortTick(self, holder, menu, currentPageKey, nowMs);
    }

    private static void advanceStorageSortTick(
            StoragePresetsFeature self,
            PageKeyHolder holder,
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey,
            long nowMs
    ) {
        if (holder.isEnabledPrimary() && menu.getCarried().isEmpty()) {
            StoragePageKey uncachedPage = StoragePhaseTaskSteps.findFirstUncachedSortablePage(self);
            if (uncachedPage != null) {
                self.setUiStateGrouped(true);
                if (!Objects.equals(uncachedPage, currentPageKey)) {
                    self.applyContext(uncachedPage, nowMs);
                }
                return;
            }
            self.setUiStateGrouped(false);
        }
        boolean offTargetPage = currentPageKey == null
                || (!holder.isEnabled() && self.getUiStatePrimary().getNONEEnum(currentPageKey) == StorageSortAction.NONE)
                || (holder.getPageKey() != null && !Objects.equals(holder.getPageKey(), currentPageKey));
        if (offTargetPage) {
            handleOffTargetSortPage(self, holder, menu, nowMs);
            return;
        }
        if (self.canHandlePageKeyHolder(holder, menu, currentPageKey, nowMs)
                && self.canHandlePageKeyHolder(holder, menu, currentPageKey, false, nowMs)) {
            if (holder.getPageKey() != null) {
                self.applyPageKeyHolder(holder, null);
                return;
            }
            StoragePageKey nextPage = self.computePageKey(holder, currentPageKey);
            if (nextPage == null) {
                self.applyPageKeyHolder(holder, null);
            } else {
                self.applyContext(nextPage, nowMs);
            }
        }
    }

    private static void handleOffTargetSortPage(
            StoragePresetsFeature self,
            PageKeyHolder holder,
            AbstractContainerMenu menu,
            long nowMs
    ) {
        if (holder.getPageKey() != null) {
            self.applyPageKeyHolder(holder, "the page closed");
            return;
        }
        if (!menu.getCarried().isEmpty()) {
            return;
        }
        if (holder.getContext() == null) {
            self.applyPageKeyHolderAlt(holder, null);
        }
        StoragePageKey nextPage = self.computePageKey(holder, null);
        if (nextPage == null) {
            self.applyPageKeyHolder(holder, null);
        } else {
            self.applyContext(nextPage, nowMs);
        }
    }

    static void applyItemStack(StoragePresetsFeature self, ItemStack stack) {
        self.setUiStateCurrent(null);
        self.setUiStateFinal(null);
        Pair<Integer, PresetItemMatcher> matched = StoragePlanTaskSteps.findMatchingPresetOrPageSlot(
                self, self.getUiStateInitial(), self.getUiStateActive(), stack
        );
        if (matched != null) {
            self.setUiStateCached(matched.getSecond());
            self.setUiStatePending(matched.getFirst());
            return;
        }
        PresetItemMatcher bestMatcher = PresetItemMatcher.COMPANION.fromBestKey(stack);
        if (bestMatcher != null) {
            self.setUiStateCached(bestMatcher);
            self.setUiStatePending(null);
        }
    }

    static void applyPageKeyHolderAlt(
            StoragePresetsFeature self,
            PageKeyHolder holder,
            StoragePresetsFeature.PresetHolder presetHolder,
            String stopReason
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        StoragePlanTaskSteps.finishPresetApplication(holder, presetHolder, player, stopReason, self.isReadyFallback());
    }

    static void applyPageKeyAlt(StoragePresetsFeature self, StoragePageKey pageKey, int slotIdx, boolean rightClick) {
        if (self.isUiStateMapped()) {
            return;
        }
        if (self.isReady()) {
            if (!rightClick && !Objects.equals(pageKey, self.getUiStateActive())) {
                ItemStack stack = getNonEmptyCachedPageStack(self, pageKey, slotIdx);
                if (stack != null) {
                    self.applyItemStack(stack);
                }
            }
            return;
        }
        self.updateStateShared();
        StoragePageKey iconPickTarget = self.getUiStateResolved();
        if (iconPickTarget != null) {
            if (!rightClick) {
                ItemStack stack = getNonEmptyCachedPageStack(self, pageKey, slotIdx);
                if (stack != null) {
                    self.getUiStatePrimary().registerStoragePage(iconPickTarget, stack);
                }
            }
            self.setUiStateResolved(null);
            return;
        }
        if (StoragePresetsFeature.timestampHolderPrimary != null) {
            return;
        }
        StoragePresetsFeature.ContainerScreenHolder screenHolder = self.getContainerScreenHolder();
        if (screenHolder != null) {
            dispatchStorageSlotClick(self, screenHolder, pageKey, slotIdx, rightClick);
        }
    }

    private static ItemStack getNonEmptyCachedPageStack(StoragePresetsFeature self, StoragePageKey pageKey, int slotIdx) {
        List stacks = (List) self.getUiState().getObservableMap().get(pageKey);
        ItemStack stack = stacks != null ? (ItemStack) CollectionsKt.getOrNull(stacks, slotIdx) : null;
        return stack != null && !stack.isEmpty() ? stack : null;
    }

    private static void dispatchStorageSlotClick(
            StoragePresetsFeature self,
            StoragePresetsFeature.ContainerScreenHolder screenHolder,
            StoragePageKey pageKey,
            int slotIdx,
            boolean rightClick
    ) {
        if (!rightClick && screenHolder.getChestMenu().getCarried().isEmpty() && self.canHandlePageKey(pageKey, slotIdx)) {
            self.applyPageSpot(new StoragePageSpot(pageKey, slotIdx));
            return;
        }
        long nowMs = System.currentTimeMillis();
        boolean shiftDown = (KeybindDisplayFormatter.INSTANCE.getCount() & 1) != 0;
        Pair<StoragePageKey, Integer> clickTarget = TuplesKt.to(pageKey, slotIdx);
        ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
        if (!shiftDown
                && !rightClick
                && Objects.equals(StoragePresetsFeature.pair, clickTarget)
                && nowMs - StoragePresetsFeature.timestampNext < 250L
                && !screenHolder.getChestMenu().getCarried().isEmpty()) {
            inputType = ContainerInput.PICKUP_ALL;
        }
        StoragePresetsFeature.pair = clickTarget;
        StoragePresetsFeature.timestampNext = nowMs;
        int button = rightClick ? 1 : 0;
        if (Objects.equals(screenHolder.getContext(), pageKey)
                && screenHolder.getChestMenu() == StoragePresetsFeature.abstractContainerMenu) {
            int menuSlot = 9 + slotIdx;
            if (menuSlot < screenHolder.getChestMenu().getRowCount() * 9) {
                StoragePresetsFeature.abstractContainerMenuHolder = null;
                self.applyPageKey(pageKey, slotIdx, screenHolder.getChestMenu(), menuSlot, button, inputType);
                self.applyContainerScreenHolderPrimary(screenHolder, menuSlot, button, inputType);
                self.updateStateDeferred();
            }
            return;
        }
        ContainerInput deferredInput = inputType == ContainerInput.PICKUP_ALL ? ContainerInput.PICKUP : inputType;
        self.setUiStateAux(clickTarget);
        StoragePresetsFeature.timestampHolderPrimary = new StoragePresetsFeature.PageKeyHolderSecondary(
                pageKey, slotIdx, button, deferredInput, nowMs
        );
        self.updateStateDeferred();
    }

    static void applyPageSpot(StoragePresetsFeature self, StoragePageSpot pageSpot) {
        if (!self.isReadyPrimary() || self.isUiStateMapped() || StoragePresetsFeature.timestampHolderPrimary != null) {
            return;
        }
        StoragePresetsFeature.ContainerScreenHolder screenHolder = self.getContainerScreenHolder();
        if (screenHolder == null) {
            return;
        }
        if (!screenHolder.getChestMenu().getCarried().isEmpty()) {
            NebulaChatLogger.processTextPrimary("Storage", "Put the item on your cursor down first.");
            return;
        }
        if (pageSpot == null && !StoragePlanTaskSteps.hasAnyAutoSortPage(self)) {
            NebulaChatLogger.processTextPrimary("Storage", "Mark pages as Auto Sort and save their layouts first.");
            return;
        }
        PageKeyHolder holder = new PageKeyHolder(null, new StoragePresetsFeature.PageSpotHolder(pageSpot));
        if (pageSpot != null) {
            self.applyPageKeyHolderAlt(holder, null);
            String itemName = StoragePlanTaskSteps.resolvePageSpotItemName(self, pageSpot);
            if (holder.getPageSpotHolder().isEnabled()) {
                NebulaChatLogger.processTextPrimary("Storage", "No " + itemName + " in your inventory or storage.");
                return;
            }
            if (!self.canHandlePageKeyHolder(holder)) {
                NebulaChatLogger.processTextPrimary("Storage", itemName + " can't be moved here.");
                return;
            }
        }
        self.applyPageKeyHolderSecondary(holder);
        String logMsg = pageSpot == null
                ? "Putting items away"
                : "Bringing " + pageSpot.getKey().getDisplayName() + " slot " + pageSpot.getIndex() + " its item";
        NebulaChatLogger.logText("Storage", logMsg);
        self.updateStateDeferred();
    }

    static void applyContainerScreenHolder(
            StoragePresetsFeature self,
            StoragePresetsFeature.ContainerScreenHolder screenHolder,
            long nowMs
    ) {
        if (!self.isReadySecondary()
                || self.isUiStateFallback()
                || !screenHolder.getChestMenu().getCarried().isEmpty()
                || nowMs - StoragePresetsFeature.timestampSecondary < 150L) {
            return;
        }
        NamedStorageEntry nextTarget;
        if (!self.getUiState().isStatePrimary()) {
            nextTarget = StorageIndexProvider.INSTANCE;
        } else {
            StoragePageKey uncachedKey = (StoragePageKey) CollectionsKt.firstOrNull(self.getUiState().getItems());
            if (uncachedKey == null) {
                if (self.isUiStateTracked()) {
                    NebulaChatLogger.logText("Storage", "Read every page");
                }
                self.setUiStateTracked(false);
                return;
            }
            nextTarget = uncachedKey;
        }
        if (!Objects.equals(nextTarget, screenHolder.getContext())) {
            self.applyContext(nextTarget, nowMs);
        }
    }
}
