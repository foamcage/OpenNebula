package zip.nebula.client.feature.inventoryqol.presets;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.inventoryqol.custom.InvSpot;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.task.StorageHelperRoutines;
import zip.nebula.client.feature.inventoryqol.presets.task.StorageSessionHelpers;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayEntry;
import zip.nebula.client.feature.inventoryqol.search.ItemStackKey;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

/** Extracted helper routines for {@link StoragePresetsFeature}. */
public final class StoragePresetsHelpers {

    private StoragePresetsHelpers() {
    }

    static StoragePresetsFeature.Phase computePhase(
            StoragePresetsFeature self,
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey,
            PageKeyHolder holder
    ) {
        Pair<StorageOverlayEntry, Integer> fallbackTarget = StorageHelperRoutines.findEmptyFallbackDropTarget(menu, currentPageKey, holder);
        if (fallbackTarget == null) {
            return StoragePresetsFeature.Phase.STUCK;
        }
        return self.computePhase(menu, holder, fallbackTarget.getFirst(), fallbackTarget.getSecond());
    }

    static InventoryPreset resolvePresetForKey(StoragePresetsFeature self, Key key, int modifiers) {
        self.updateStateAlt();
        return StorageHelperRoutines.resolvePresetForKeybind(self, key, modifiers);
    }

    static String resolveLabelForContext(StoragePresetsFeature self, PresetItemMatcher matcher) {
        return StorageHelperRoutines.findMatcherLocationLabel(self, matcher);
    }

    static void updateStateTracked(StoragePresetsFeature self) {
        if (self.isUiStateMapped()) {
            return;
        }
        self.updateStateAlt();
        List primaryItems = self.getItemsPrimary();
        if (primaryItems == null) {
            return;
        }
        InventoryPreset created = StorageSessionHelpers.createNextCapturedPreset(
                self,
                primaryItems,
                number -> StoragePresetsFeature.resolveIndexForCountPrimary(KotlinReflectBridge.unboxInt(number)),
                number -> StoragePresetsFeature.resolvePreset(KotlinReflectBridge.unboxInt(number))
        );
        self.applyLabelFallback(created.getId());
    }

    static StoragePresetsFeature.Phase computePhase(
            StoragePresetsFeature self,
            AbstractContainerMenu menu,
            PageKeyHolder holder,
            StorageOverlayEntry spot,
            int menuSlotIdx
    ) {
        boolean cursorWasEmpty = menu.getCarried().isEmpty();
        ItemStack slotStack = menu.slots.get(menuSlotIdx).getItem();
        PresetDiffPlan diffPlan = holder.getContext();
        if (cursorWasEmpty) {
            holder.setContextPrimary(spot);
            if (diffPlan != null && diffPlan.shouldClearSlot(spot, slotStack)) {
                self.setCountStateFallback(StorageSessionHelpers.decrementClearCounter(self.getCountStateFallback()));
            }
            if (holder.getPresetHolder() != null && spot instanceof StoragePageSpot pageSpot) {
                self.getUiStatePrimary().registerText(SkyBlockItemUtils.resolveTextSecondary(slotStack), pageSpot);
            }
        }
        StorageSessionHelpers.updateHolderSeenAndSecondaryContext(menu, holder, diffPlan, spot, slotStack, cursorWasEmpty);
        StorageSessionHelpers.recordCustomInventoryClickPulse(StoragePresetsFeature.stateList, spot, slotStack, cursorWasEmpty);
        self.applyAbstractContainerMenuPrimary(menu, menuSlotIdx, 0, ContainerInput.PICKUP);
        self.applyPageKeyHolder(holder);
        return StoragePresetsFeature.Phase.CLICKED;
    }

    static void onPost(StoragePresetsFeature self, MinecraftTickEvent.Post post) {
        StoragePresetsFeature.tickCounterPrimary++;
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (self.isReadyPrimary() && screen != null && self.resolveContextForScreen(screen) != null) {
            StoragePresetsFeature.countPrimary = StoragePresetsFeature.tickCounterPrimary;
            if (!StoragePresetsFeature.enabled) {
                self.updateStateResolved();
            }
            self.updateStateDeferred();
        } else if (StoragePresetsFeature.enabled && StoragePresetsFeature.tickCounterPrimary - StoragePresetsFeature.countPrimary > 3) {
            self.resetState();
        }
        StoragePresetsFeature.TimestampHolderPrimary pendingOpen = StoragePresetsFeature.timestampHolderPrimary;
        if (pendingOpen != null && self.transformTimestamp(pendingOpen.getPresetTimestamp(), System.currentTimeMillis()) > 6000L) {
            self.applyLabelNext("the page didn't open");
        }
        if (StoragePresetsFeature.enabled) {
            self.updateStateFinal();
        }
        PageKeyHolder activeHolder = StoragePresetsFeature.pageKeyHolder;
        if (activeHolder != null && activeHolder.getPresetHolder() != null && self.getContainerScreenHolder() == null) {
            self.applyPageKeyHolderExtra(activeHolder, System.currentTimeMillis());
        }
        handleDeferredInventoryReopen(System.currentTimeMillis());
    }

    private static void handleDeferredInventoryReopen(long nowMs) {
        if (StoragePresetsFeature.lastTimestampMs > 0L && !PetsFeature.INSTANCE.isReadySecondary()) {
            Screen currentScreen = MinecraftAccessor.getInstance().gui.screen();
            if (currentScreen == null) {
                StorageSessionHelpers.openInventoryScreenIfPlayerPresent();
                StoragePresetsFeature.timestamp = nowMs + 1500L;
            }
            if (currentScreen == null || currentScreen instanceof InventoryScreen || nowMs > StoragePresetsFeature.lastTimestampMs) {
                StoragePresetsFeature.lastTimestampMs = 0L;
            }
        }
        if (StoragePresetsFeature.timestamp > nowMs && MinecraftAccessor.getInstance().gui.screen() == null) {
            StorageSessionHelpers.openInventoryScreenIfPlayerPresent();
            StoragePresetsFeature.timestamp = 0L;
        }
    }

    static void applyEnabled(StoragePresetsFeature self, boolean currentPageOnly) {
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
        StoragePageKey targetPageKey = null;
        if (currentPageOnly) {
            StoragePageKey openPageKey = screenHolder.getContext() instanceof StoragePageKey key ? key : null;
            if (openPageKey == null || self.getUiStatePrimary().getNONEEnum(openPageKey) == StorageSortAction.NONE) {
                NebulaChatLogger.processTextPrimary("Storage", "Open an Auto Sort or Stash page to sort it alone.");
                return;
            }
            targetPageKey = openPageKey;
        } else if (!StorageHelperRoutines.hasAnyConfiguredSortPage(self)) {
            NebulaChatLogger.processTextPrimary("Storage", "Mark pages as Auto Sort or Stash in their settings first.");
            return;
        }
        PageKeyHolder holder = new PageKeyHolder(targetPageKey);
        if (targetPageKey == null) {
            self.applyPageKeyHolderPrimary(holder);
        }
        self.applyPageKeyHolderSecondary(holder);
        NebulaChatLogger.logText("Storage", targetPageKey == null ? "Sorting storage" : "Sorting " + targetPageKey.getDisplayName());
        self.updateStateDeferred();
    }

    static void applyPageKeyHolder(
            StoragePresetsFeature self,
            PageKeyHolder holder,
            StoragePresetsFeature.PageSpotHolder pageSpotHolder,
            String stopReason
    ) {
        StorageHelperRoutines.logPutAwayCompletion(holder, pageSpotHolder, stopReason);
    }

    static void applyPageKeyHolder(
            StoragePresetsFeature self,
            PageKeyHolder holder,
            StoragePresetsFeature.PresetHolder presetHolder,
            AbstractContainerMenu menu,
            NamedStorageEntry storageEntry,
            StoragePageKey currentPageKey,
            long nowMs
    ) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            self.applyPageKeyHolder(holder, "no player");
            return;
        }
        if (menu == null) {
            if (holder.getContext() == null) {
                self.applyPageKeyHolderAlt(holder, null);
            }
            StoragePageKey nextPage = presetHolder.isEnabled() ? self.computePageKey(holder, null) : null;
            if (nextPage != null) {
                self.applyContext(nextPage, nowMs);
            } else {
                MinecraftAccessor.getInstance().gui.setScreen(new InventoryScreen(player));
            }
            return;
        }
        if (currentPageKey == null && !(menu instanceof InventoryMenu)) {
            if (storageEntry == null) {
                self.applyPageKeyHolder(holder, "a menu opened");
                return;
            }
            if (holder.getContext() == null) {
                self.applyPageKeyHolderAlt(holder, null);
            }
            if (menu.getCarried().isEmpty()) {
                StoragePageKey nextPage = self.computePageKey(holder, null);
                if (nextPage == null) {
                    nextPage = (StoragePageKey) CollectionsKt.firstOrNull(self.getUiState().getObservableList());
                    if (nextPage == null) {
                        nextPage = new StoragePageKey(StorageContainerKind.ENDER_CHEST, 1);
                    }
                }
                self.applyContext(nextPage, nowMs);
            }
            return;
        }
        if (self.canHandlePageKeyHolder(holder, menu, currentPageKey, nowMs)
                && self.canHandlePageKeyHolder(holder, menu, currentPageKey, storageEntry == null, nowMs)) {
            StoragePageKey nextPage = presetHolder.isEnabled() ? self.computePageKey(holder, currentPageKey) : null;
            if (nextPage != null) {
                self.applyContext(nextPage, nowMs);
            } else {
                self.applyPageKeyHolder(holder, null);
            }
        }
    }

    static void applyDataHolderPrimary(StoragePresetsFeature self, StoragePresetsFeature.DataHolderPrimary swapRequest) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        StoragePresetsFeature.ContainerScreenHolder screenHolder = self.getContainerScreenHolder();
        if (player == null || screenHolder == null || !screenHolder.getChestMenu().getCarried().isEmpty()) {
            return;
        }
        ItemStack sourceStack = resolveSwapSourceStack(self, player, swapRequest.getContext());
        if (sourceStack == null) {
            return;
        }
        ItemStack hotbarStack = player.getInventory().getItem(swapRequest.getCount());
        if (sourceStack.isEmpty() && hotbarStack.isEmpty()) {
            return;
        }
        if (!sourceStack.isEmpty()
                && !hotbarStack.isEmpty()
                && Objects.equals(ItemStackKey.COMPANION.of(sourceStack), ItemStackKey.COMPANION.of(hotbarStack))) {
            return;
        }
        swapRequest.getCacheMap().put(
                new InvSpot(swapRequest.getCount()),
                sourceStack.isEmpty()
                        ? new PresetSlotTarget(null, 0)
                        : new PresetSlotTarget(ItemStackKey.COMPANION.of(sourceStack), sourceStack.getCount())
        );
        swapRequest.getCacheMap().put(
                swapRequest.getContext(),
                hotbarStack.isEmpty()
                        ? new PresetSlotTarget(null, 0)
                        : new PresetSlotTarget(ItemStackKey.COMPANION.of(hotbarStack), hotbarStack.getCount())
        );
        self.applyPageKeyHolderSecondary(new PageKeyHolder(null, swapRequest));
        self.updateStateDeferred();
    }

    private static ItemStack resolveSwapSourceStack(
            StoragePresetsFeature self,
            LocalPlayer player,
            StorageOverlayEntry sourceEntry
    ) {
        return switch ((Object) sourceEntry) {
            case StoragePageSpot pageSpot -> {
                List stacks = (List) self.getUiState().getObservableMap().get(pageSpot.getKey());
                yield stacks != null ? (ItemStack) CollectionsKt.getOrNull(stacks, pageSpot.getIndex()) : null;
            }
            case InvSpot invSpot -> player.getInventory().getItem(invSpot.getSlot());
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    static StoragePageKey resolvePageKeyForFunction(StoragePresetsFeature self, Function1 predicate) {
        if (self.hasRequiredRole()) {
            return null;
        }
        self.updateStateAlt();
        return StorageSessionHelpers.findPageMatchingPredicate(self, predicate);
    }

    static boolean canHandlePageKeyHolder(
            StoragePresetsFeature self,
            PageKeyHolder holder,
            AbstractContainerMenu menu,
            StoragePageKey currentPageKey,
            long nowMs
    ) {
        if (holder.getAbstractContainerMenu() == menu) {
            return true;
        }
        if (currentPageKey != null && nowMs - StoragePresetsFeature.timestampSecondary < 100L) {
            return false;
        }
        holder.setAbstractContainerMenu(menu);
        holder.setCount(holder.getCount() + 1);
        holder.setCountFallback(0);
        self.applyPageKeyHolderAlt(holder, currentPageKey);
        if (self.getCountStateFallback() < holder.getCountPrimary()) {
            holder.setCountPrimary(self.getCountStateFallback());
            holder.setCountSecondary(0);
            return true;
        }
        int pageBudget = StorageHelperRoutines.computeActivePageBudget(self, holder);
        holder.setCountSecondary(holder.getCountSecondary() + 1);
        if (holder.getCountSecondary() > pageBudget * 2 + 2) {
            self.applyPageKeyHolder(holder, "it kept going back and forth between pages");
            return false;
        }
        return true;
    }

    static void applyPageKeyHolderPrimary(StoragePresetsFeature self, PageKeyHolder holder) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            StorageHelperRoutines.populateLeftoverInventorySlots(self, player, holder);
        }
    }

    static Integer resolveIndexForChestMenu(StoragePresetsFeature self, ChestMenu chestMenu) {
        return StorageHelperRoutines.findEmptyInventoryMenuSlotIndex(chestMenu);
    }

    static boolean canHandleKeyEventSecondary(StoragePresetsFeature self, KeyEvent keyEvent) {
        int hotbarIndex = StorageHelperRoutines.findMatchingHotbarKeyIndex(keyEvent);
        if (hotbarIndex < 0 || self.hasActiveFocus()) {
            return false;
        }
        StorageOverlayEntry hoveredEntry = self.getContext();
        if (hoveredEntry == null) {
            return false;
        }
        if (hotbarIndex == 8 || Objects.equals(hoveredEntry, new InvSpot(8)) || Objects.equals(hoveredEntry, new InvSpot(hotbarIndex))) {
            return true;
        }
        StoragePresetsFeature.DataHolderPrimary swapRequest = new StoragePresetsFeature.DataHolderPrimary(hoveredEntry, hotbarIndex);
        if (!self.isUiStateMapped() && StoragePresetsFeature.timestampHolderPrimary == null) {
            self.applyDataHolderPrimary(swapRequest);
        } else if (self.isUiStateSorted() || StoragePresetsFeature.timestampHolderPrimary != null) {
            StoragePresetsFeature.queue.add(swapRequest);
        }
        return true;
    }

    static boolean canHandlePageKeyHolder(StoragePresetsFeature self, PageKeyHolder holder) {
        PresetDiffPlan diffPlan = holder.getContext();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return diffPlan != null && player != null && StorageHelperRoutines.hasPendingDiffChanges(self, diffPlan, player);
    }

    static void onScreenOpenEvent(StoragePresetsFeature self, ScreenOpenEvent event) {
        Screen newScreen = event.getScreen();
        StoragePresetsFeature.ContainerScreenHolder prevHolder = self.getContainerScreenHolder();
        if (prevHolder != null
                && prevHolder.getContext() instanceof StoragePageKey prevPageKey
                && prevHolder.getContainerScreen() != newScreen
                && prevHolder.getChestMenu() == StoragePresetsFeature.abstractContainerMenu) {
            self.getUiState().processStoragePage(
                    prevPageKey, StorageIndexSerializer.INSTANCE.resolveItemsForChestMenu(prevHolder.getChestMenu())
            );
        }
        if (suppressLatePageOpenIfNeeded(self, event, newScreen)) {
            return;
        }
        if (newScreen != null) {
            if (self.resolveContextForScreen(newScreen) == null) {
                self.resetState();
            } else if (self.isReadyPrimary() && !StoragePresetsFeature.enabled) {
                self.updateStateResolved();
            }
        }
        self.clearFocusState();
    }

    private static boolean suppressLatePageOpenIfNeeded(StoragePresetsFeature self, ScreenOpenEvent event, Screen newScreen) {
        String suppressedTitle = StoragePresetsFeature.labelSecondary;
        if (newScreen == null || suppressedTitle == null) {
            return false;
        }
        StoragePresetsFeature.labelSecondary = null;
        if (System.currentTimeMillis() >= StoragePresetsFeature.lastTimestampMsSecondary) {
            return false;
        }
        NamedStorageEntry entry = self.resolveContextForScreen(newScreen);
        if (!Objects.equals(entry != null ? entry.getDisplayTitle() : null, suppressedTitle)) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return true;
        }
        ChestMenu menu = (ChestMenu) ((ContainerScreen) newScreen).getMenu();
        event.cancel();
        player.connection.send(new ServerboundContainerClosePacket(menu.containerId));
        player.containerMenu = player.inventoryMenu;
        NebulaChatLogger.logText("Storage", "Kept " + suppressedTitle + " from opening after the close");
        return true;
    }

    static void updateStateDeferred(StoragePresetsFeature self) {
        StoragePresetsFeature.ContainerScreenHolder screenHolder = self.getContainerScreenHolder();
        if (screenHolder == null) {
            return;
        }
        NamedStorageEntry context = screenHolder.getContext();
        self.setUiStateExtra(context instanceof StoragePageKey key ? key : null);
        self.setUiStateNext(Objects.equals(context, StorageIndexProvider.INSTANCE));
        self.setCountStateSecondary(((AbstractContainerScreenAccessor) screenHolder.getContainerScreen()).nebulaClient$getTopPos());
        if (screenHolder.getChestMenu() != StoragePresetsFeature.abstractContainerMenu) {
            return;
        }
        self.updateStateAlt();
        if (Objects.equals(StoragePresetsFeature.labelPrimary, context.getDisplayTitle())) {
            StoragePresetsFeature.labelPrimary = null;
        }
        if (Objects.equals(context, StorageIndexProvider.INSTANCE)) {
            StorageSessionHelpers.syncStorageIndexMenu(self, screenHolder.getChestMenu());
        } else if (context instanceof StoragePageKey pageKey) {
            self.getUiState().processStoragePage(pageKey, StorageIndexSerializer.INSTANCE.resolveItemsForChestMenu(screenHolder.getChestMenu()));
        } else {
            throw new NoWhenBranchMatchedException();
        }
        self.applyContainerScreenHolder(screenHolder);
    }

    static void applyContext(StoragePresetsFeature self, NamedStorageEntry targetEntry, long nowMs) {
        if (Objects.equals(StoragePresetsFeature.labelPrimary, targetEntry.getDisplayTitle())
                && self.transformTimestamp(StoragePresetsFeature.timestampAux, nowMs) < 2000L) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        String suffix = StoragePresetsFeature.timestampHolderPrimary == null ? " (reading pages)" : "";
        StoragePresetsFeature.ContainerScreenHolder screenHolder = self.getContainerScreenHolder();
        Pair arrowPair = screenHolder != null ? self.computePair(screenHolder, targetEntry) : null;
        if (arrowPair != null) {
            self.applyContainerScreenHolder(
                    (StoragePresetsFeature.ContainerScreenHolder) arrowPair.getFirst(),
                    ((Number) arrowPair.getSecond()).intValue(),
                    0,
                    ContainerInput.PICKUP
            );
            NebulaChatLogger.logText("Storage", "Arrow to " + ((StoragePageKey) targetEntry).getDisplayName() + suffix);
        } else {
            if (StoragePresetsFeature.pageKeyHolder != null) {
                long cooldownMs = self.transformTimestamp(nowMs);
                if (cooldownMs > 0L) {
                    if (!StoragePresetsFeature.enabledPrimary) {
                        NebulaChatLogger.logText("Storage", "/" + targetEntry.getDisplayTitle() + " waits " + cooldownMs + "ms, 8 commands went out in 10s");
                    }
                    StoragePresetsFeature.enabledPrimary = true;
                    return;
                }
            }
            StoragePresetsFeature.enabledPrimary = false;
            player.connection.sendCommand(targetEntry.getDisplayTitle());
            NebulaChatLogger.logText("Storage", "/" + targetEntry.getDisplayTitle() + suffix);
        }
        StoragePresetsFeature.labelPrimary = targetEntry.getDisplayTitle();
        StoragePresetsFeature.timestampAux = nowMs;
    }

    static void onPostAlt(StoragePresetsFeature self, PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        long nowMs = System.currentTimeMillis();
        if (nowMs - StoragePresetsFeature.timestampFallback > 500L) {
            StoragePresetsFeature.timestampExtra = nowMs;
        }
        StoragePresetsFeature.timestampFallback = nowMs;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || player.containerMenu == null) {
            return;
        }
        AbstractContainerMenu containerMenu = player.containerMenu;
        switch ((Object) packet) {
            case ClientboundContainerSetContentPacket contentPkt -> {
                if (containerMenu.containerId != contentPkt.containerId()) {
                    return;
                }
                StoragePresetsFeature.abstractContainerMenu = containerMenu;
                StoragePresetsFeature.timestampPrimary = nowMs;
            }
            case ClientboundContainerSetSlotPacket slotPkt -> {
                if (containerMenu.containerId != slotPkt.getContainerId()) {
                    return;
                }
            }
            case ClientboundSetCursorItemPacket _ -> {
            }
            case null, default -> {
                return;
            }
        }
        StoragePresetsFeature.timestampSecondary = nowMs;
        self.applyAbstractContainerMenu(containerMenu, nowMs);
        if (StoragePresetsFeature.enabled) {
            self.updateStateDeferred();
        } else if (StoragePresetsFeature.pageKeyHolder != null) {
            self.applyPageKeyHolderExtra(StoragePresetsFeature.pageKeyHolder, nowMs);
        }
    }

    static StorageOverlayEntry getContext(StoragePresetsFeature self) {
        return StorageSessionHelpers.resolveHoveredStorageEntry(
                self.getUiStateExtra(), self.isUiStateFallback(), StoragePresetsFeature.pageSpot
        );
    }

    static void applyAbstractContainerMenuPrimary(
            StoragePresetsFeature self,
            AbstractContainerMenu menu,
            int slotIdx,
            int button,
            ContainerInput inputType
    ) {
        List<ItemStack> beforeStacks = StorageSessionHelpers.snapshotMenuSlots(menu);
        self.applyAbstractContainerMenu(menu, slotIdx, button, inputType);
        StoragePresetsFeature.AbstractContainerMenuHolder menuHolder = StoragePresetsFeature.abstractContainerMenuHolder;
        if (menuHolder == null || menuHolder.getAbstractContainerMenu() != menu) {
            menuHolder = new StoragePresetsFeature.AbstractContainerMenuHolder(menu);
            StoragePresetsFeature.abstractContainerMenuHolder = menuHolder;
        }
        StorageSessionHelpers.recordMenuDiffIntoHolder(menu, beforeStacks, menuHolder);
    }

    static void applyContainerScreenHolder(
            StoragePresetsFeature self,
            StoragePresetsFeature.ContainerScreenHolder screenHolder,
            StoragePresetsFeature.PageKeyHolderSecondary pendingClick,
            long nowMs
    ) {
        if (StoragePresetsFeature.countSecondary == StoragePresetsFeature.tickCounterPrimary) {
            return;
        }
        ChestMenu chestMenu = screenHolder.getChestMenu();
        if (!Objects.equals(screenHolder.getContext(), pendingClick.getPageKey())) {
            if (chestMenu.getCarried().isEmpty()) {
                self.applyContext(pendingClick.getPageKey(), nowMs);
            } else if (pendingClick.getCountSecondary() < 0) {
                Integer emptyMenuSlot = self.resolveIndexForChestMenu(chestMenu);
                if (emptyMenuSlot != null) {
                    pendingClick.setCountSecondary(chestMenu.slots.get(emptyMenuSlot).getContainerSlot());
                    self.applyContainerScreenHolderSecondary(screenHolder, emptyMenuSlot, 0, ContainerInput.PICKUP);
                } else {
                    self.applyLabelNext("no free inventory slot holds the item while the page opens");
                }
            }
            return;
        }
        if (nowMs - StoragePresetsFeature.timestampSecondary < 100L) {
            return;
        }
        if (pendingClick.getCountSecondary() >= 0 && !pendingClick.isEnabled()) {
            Integer parkedSlot = self.resolveIndexForChestMenu(chestMenu, pendingClick.getCountSecondary());
            if (parkedSlot != null) {
                self.applyContainerScreenHolderSecondary(screenHolder, parkedSlot, 0, ContainerInput.PICKUP);
                pendingClick.setEnabled(true);
            } else {
                self.applyLabelNext("the held item's inventory slot is gone");
            }
            return;
        }
        int targetMenuSlot = 9 + pendingClick.getCount();
        if (targetMenuSlot >= chestMenu.getRowCount() * 9) {
            self.applyLabelNext(pendingClick.getPageKey().getDisplayName() + " has no such slot anymore");
            return;
        }
        self.applyPageKey(
                pendingClick.getPageKey(),
                pendingClick.getCount(),
                chestMenu,
                targetMenuSlot,
                pendingClick.getCountPrimary(),
                pendingClick.getContainerInput()
        );
        self.applyContainerScreenHolderSecondary(
                screenHolder, targetMenuSlot, pendingClick.getCountPrimary(), pendingClick.getContainerInput()
        );
        self.updateStateCurrent();
    }

    static Pair computePair(
            StoragePresetsFeature self,
            StoragePresetsFeature.ContainerScreenHolder screenHolder,
            NamedStorageEntry targetEntry
    ) {
        return StorageHelperRoutines.computeAdjacentPageArrow(screenHolder, targetEntry, StoragePresetsFeature.abstractContainerMenu);
    }

    static void applyCount(StoragePresetsFeature self, int slotIdx) {
        String presetId = self.getUiStateInitial();
        if (presetId == null || slotIdx == 8) {
            return;
        }
        InventoryPreset preset = self.getUiStatePrimary().resolveTextPrimary(presetId);
        if (preset == null) {
            return;
        }
        self.setUiStateFinal(null);
        PresetItemMatcher heldMatcher = self.getUiStateCached();
        PresetSlot targetSlot = preset.getSlotOrAny(slotIdx);
        if (heldMatcher == null) {
            if (targetSlot.getRule() == PresetSlotMatchMode.ITEM) {
                self.setUiStateCached(targetSlot.getItem());
                self.setUiStatePending(slotIdx);
            }
            return;
        }
        Integer pendingSlot = self.getUiStatePending();
        if (pendingSlot != null && pendingSlot == slotIdx) {
            self.updateState();
        } else if (pendingSlot != null) {
            self.getUiStatePrimary().processText(
                    presetId, p -> StoragePresetsFeature.resolvePresetForIndex(pendingSlot, targetSlot, slotIdx, (InventoryPreset) p)
            );
            self.updateState();
        } else {
            self.getUiStatePrimary().processText(
                    presetId, p -> StoragePresetsFeature.resolvePresetForCount(slotIdx, heldMatcher, (InventoryPreset) p)
            );
            self.setUiStateCached(targetSlot.getRule() == PresetSlotMatchMode.ITEM ? targetSlot.getItem() : null);
        }
    }

    static void applyPageKeySecondary(StoragePresetsFeature self, StoragePageKey pageKey, int slotIdx) {
        if (!Objects.equals(self.getUiStateActive(), pageKey)) {
            return;
        }
        self.setUiStateCurrent(null);
        List matchers = (List) self.getUiStatePrimary().getAlternateObservableMap().get(pageKey);
        if (matchers == null) {
            return;
        }
        PresetItemMatcher heldMatcher = self.getUiStateCached();
        PresetItemMatcher clickedMatcher = (PresetItemMatcher) CollectionsKt.getOrNull(matchers, slotIdx);
        if (heldMatcher == null) {
            if (clickedMatcher != null) {
                self.setUiStateCached(clickedMatcher);
                self.setUiStatePending(slotIdx);
            }
            return;
        }
        Integer pendingSlot = self.getUiStatePending();
        if (pendingSlot != null && pendingSlot == slotIdx) {
            self.updateState();
        } else if (pendingSlot != null) {
            self.getUiStatePrimary().processStoragePage(pageKey, pendingSlot, slotIdx);
            self.updateState();
        } else {
            self.getUiStatePrimary().processStoragePageAlt(pageKey, slotIdx, heldMatcher);
            self.setUiStateCached(clickedMatcher);
        }
    }

    static void updateStateInitial(StoragePresetsFeature self) {
        StoragePresetsFeature.PageKeyHolderPrimary dragState = self.getUiStateFormatted();
        if (dragState == null) {
            return;
        }
        self.setUiStateFormatted(null);
        if (dragState.getStateList().isEmpty()) {
            self.applyPageKeyAlt(dragState.getPageKey(), dragState.getCount(), dragState.isEnabled());
            return;
        }
        StoragePresetsFeature.ContainerScreenHolder screenHolder = self.getContainerScreenHolder();
        if (screenHolder == null || !Objects.equals(screenHolder.getContext(), dragState.getPageKey())) {
            return;
        }
        ChestMenu chestMenu = screenHolder.getChestMenu();
        int button = dragState.isEnabled() ? 1 : 0;
        StoragePresetsFeature.abstractContainerMenuHolder = null;
        self.applyAbstractContainerMenu(chestMenu, -999, AbstractContainerMenu.getQuickcraftMask(0, button), ContainerInput.QUICK_CRAFT);
        for (Object slotObj : dragState.getStateList()) {
            int storageSlot = ((Number) slotObj).intValue();
            int menuSlot = 9 + storageSlot;
            self.applyPageKey(dragState.getPageKey(), storageSlot, chestMenu, menuSlot, button, ContainerInput.QUICK_CRAFT);
            self.applyAbstractContainerMenu(chestMenu, menuSlot, AbstractContainerMenu.getQuickcraftMask(1, button), ContainerInput.QUICK_CRAFT);
        }
        self.applyAbstractContainerMenu(chestMenu, -999, AbstractContainerMenu.getQuickcraftMask(2, button), ContainerInput.QUICK_CRAFT);
        self.updateStateDeferred();
    }

    static boolean matchesEntries(ArrayList list, PresetDiffPlan diffPlan, AbstractContainerMenu menu, ItemStack stack) {
        return StorageHelperRoutines.matchesEntries(list, diffPlan, menu, stack);
    }

    static void updateStateActive(StoragePresetsFeature self) {
        if (self.isUiStateMapped()) {
            return;
        }
        self.updateStateAlt();
        PresetCategory created = StorageSessionHelpers.createNextCategory(
                self,
                number -> StoragePresetsFeature.resolveIndexForCount(KotlinReflectBridge.unboxInt(number)),
                number -> StoragePresetsFeature.resolveCategory(KotlinReflectBridge.unboxInt(number))
        );
        self.applyLabelPrimary(created.getId());
    }

    static InventoryPreset resolvePresetForEnabled(boolean clearMainSlots, List inventoryItems, InventoryPreset basePreset) {
        return StorageHelperRoutines.buildMergedInventoryPreset(clearMainSlots, inventoryItems, basePreset);
    }

    static void applyPageKeyHolderSecondary(StoragePresetsFeature self, PageKeyHolder holder) {
        self.updateStateShared();
        self.setUiStateResolved(null);
        self.setUiStateDerived(null);
        self.updateStatePrimary();
        self.updateStateScoped();
        self.requestFocusRefresh();
        StoragePresetsFeature.pageKeyHolder = holder;
        self.setUiStateMapped(true);
        StoragePresetsFeature.PresetHolder presetHolder = holder.getPresetHolder();
        InventoryPreset preset = presetHolder != null ? presetHolder.getPreset() : null;
        self.setUiStateIndexed(preset != null ? preset.getId() : null);
        self.setUiStateFiltered(holder.getPageSpotHolder() != null);
        self.setUiStateSorted(holder.getDataHolderPrimary() != null);
        self.setCountStateFallback(0);
        self.setUiStateGrouped(false);
    }

    static void resetState(StoragePresetsFeature self) {
        if (!StoragePresetsFeature.enabled) {
            return;
        }
        StoragePresetsFeature.enabled = false;
        StoragePresetsFeature.queue.clear();
        StoragePresetsFeature.pageSpot = null;
        if (StoragePresetsFeature.pageKeyHolder != null) {
            self.applyPageKeyHolder(StoragePresetsFeature.pageKeyHolder, "storage closed");
        }
        self.setUiStateFallback(false);
        StoragePresetsFeature.timestampHolderPrimary = null;
        self.setUiStateAux(null);
        self.setUiStateAlt(null);
        self.setUiStateTracked(false);
        self.setUiStateResolved(null);
        self.setUiStateDerived(null);
        self.updateStatePrimary();
        self.updateStateScoped();
        self.updateStateFallback();
        self.setUiStateFormatted(null);
        self.setUiStateExtra(null);
        self.setUiStateNext(false);
        StoragePresetsFeature.abstractContainerMenuHolder = null;
        StoragePresetsFeature.stateList.clear();
        self.clearFocusState();
        self.updateStateLocal();
    }
}
