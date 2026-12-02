package zip.nebula.client.feature.miningqol.forge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.commissions.ForgeState;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class AutoForgeMenuController {

    private static final int FORGE_SLOT_COUNT = 7;
    private static final int FIRST_FORGE_MENU_SLOT = 10;
    private static final int CONFIRM_BUTTON_SLOT = 31;
    private static final int BACK_BUTTON_SLOT = 48;
    private static final int NEXT_PAGE_BUTTON_SLOT = 53;

    private AutoForgeMenuController() {
    }

    static void tickMenuNavigation(AutoForgeFeature self) {
        ScreenSyncTracker.NamedEntry openMenu = AutoForgeFeature.ingredientQuote;
        String menuTitle = openMenu.getText();
        if (MinecraftAccessor.getPlayer().containerMenu.containerId != openMenu.getCount()) {
            self.finishAfterMenuStep(AutoForgeReadinessChecker.formatSessionSummary() + ", " + menuTitle + " isn't the open menu");
            return;
        }
        if (Objects.equals(menuTitle, "The Forge")) {
            handleRootForgeMenu(self, openMenu);
            return;
        }
        ForgeRecipe targetRecipe = AutoForgeFeature.forgeRecipe;
        if (targetRecipe == null || AutoForgeFeature.forgeState == AutoForgeFeature.ForgeState.CONFIRMED) {
            self.handleTextNow("unexpected menu " + menuTitle);
            return;
        }
        if (!isExpectedRecipeSubmenu(self, menuTitle, targetRecipe)) {
            self.handleTextNow("unexpected menu " + menuTitle);
            return;
        }
        dispatchRecipeSubmenuAction(self, openMenu, menuTitle, targetRecipe);
    }

    private static boolean isExpectedRecipeSubmenu(AutoForgeFeature self, String menuTitle, ForgeRecipe recipe) {
        if (Objects.equals(menuTitle, self.formatSelectProcessTitle()) || Objects.equals(menuTitle, "Confirm Process")) {
            return true;
        }
        String normalizedTitle = AutoForgeFeature.FRACTION_REGEX.replace(menuTitle, "");
        return Objects.equals(normalizedTitle, recipe.getForgeCategory().getLabel());
    }

    private static void dispatchRecipeSubmenuAction(
        AutoForgeFeature self,
        ScreenSyncTracker.NamedEntry openMenu,
        String menuTitle,
        ForgeRecipe recipe
    ) {
        if (AutoForgeFeature.forgeState == AutoForgeFeature.ForgeState.BACKING) {
            clickPreviousMenu(self);
        } else if (Objects.equals(menuTitle, self.formatSelectProcessTitle())) {
            ForgeCategory category = recipe.getForgeCategory();
            clickMenuSlot(self, category.getCounter(), "the " + category.getLabel() + " page");
        } else if (Objects.equals(menuTitle, "Confirm Process")) {
            handleConfirmProcessMenu(self, openMenu, recipe);
        } else {
            handleCategoryRecipeMenu(self, openMenu, recipe);
        }
    }

    static void handleRootForgeMenu(AutoForgeFeature self, ScreenSyncTracker.NamedEntry openMenu) {
        ForgeState forgeState = readAndRecordForgeState(self, openMenu, null);
        ForgeRecipe pendingRecipe = AutoForgeFeature.forgeRecipe;
        if (AutoForgeFeature.forgeState == AutoForgeFeature.ForgeState.CONFIRMED && pendingRecipe != null) {
            recordPostConfirmSlotOutcome(self, forgeState, pendingRecipe);
        }
        AutoForgeFeature.forgeState = AutoForgeFeature.ForgeState.MENU;
        AutoForgeFeature.forgeRecipe = null;
        Integer claimableSlot = findClaimableSlot(self, forgeState);
        if (claimableSlot != null) {
            claimFinishedSlot(self, claimableSlot);
            return;
        }
        Integer startableSlot = findStartableSlot(self, forgeState);
        if (startableSlot != null) {
            beginStartingSlot(self, startableSlot);
            return;
        }
        self.handleTextNow(null);
    }

    private static void recordPostConfirmSlotOutcome(AutoForgeFeature self, ForgeState forgeState, ForgeRecipe recipe) {
        int slotIndex = AutoForgeFeature.primaryCounter;
        ForgeSlot slot = (ForgeSlot) forgeState.getSlots().get(slotIndex);
        if (slot.getState() == ForgeSlotState.IDLE) {
            AutoForgeFeature.ACTIVE_ENTRIES_BY_KEY.put(
                slotIndex,
                new AutoForgeFeature.RecipeProfitEntry(recipe, "still idle after confirming", forgeState.getReadAt())
            );
            String retryDelay = KotlinStdlib.durationToString(AutoForgeFeature.CURRENT_SESSION_DURATION);
            NebulaChatLogger.logText(
                "Auto Forge",
                "Slot " + (slotIndex + 1) + " is still idle after confirming " + recipe.getActiveLabel() + ", retried in at least " + retryDelay
            );
            return;
        }
        AutoForgeFeature.ITEMS.add(TuplesKt.to(slotIndex, recipe));
        String slotSummary = AutoForgeReadinessChecker.formatSlotState(self, slot, forgeState.getReadAt());
        NebulaChatLogger.logText("Auto Forge", "Started " + recipe.getActiveLabel() + " in slot " + (slotIndex + 1) + ", " + slotSummary);
    }

    private static void beginStartingSlot(AutoForgeFeature self, int slotIndex) {
        ForgeRecipe recipe = self.resolveForgeRecipe(slotIndex);
        AutoForgeFeature.primaryCounter = slotIndex;
        AutoForgeFeature.currentCounter = slotIndex + 1;
        AutoForgeFeature.forgeRecipe = recipe;
        NebulaChatLogger.logText("Auto Forge", "Starting " + recipe.getActiveLabel() + " in slot " + (slotIndex + 1));
        clickMenuSlot(self, FIRST_FORGE_MENU_SLOT + slotIndex, self.formatSelectProcessTitle());
    }

    static void handleCategoryRecipeMenu(AutoForgeFeature self, ScreenSyncTracker.NamedEntry openMenu, ForgeRecipe recipe) {
        Integer matchingSlot = findRecipeItemSlot(openMenu, recipe.getLabel());
        if (matchingSlot != null) {
            clickMenuSlot(self, matchingSlot, "Confirm Process");
            return;
        }
        String nextPageLabel = readSlotStrippedHoverName(openMenu, NEXT_PAGE_BUTTON_SLOT);
        if (Objects.equals(nextPageLabel, "Next Page")) {
            clickMenuSlot(self, NEXT_PAGE_BUTTON_SLOT, "the next " + recipe.getForgeCategory().getLabel() + " page");
            return;
        }
        skipCurrentSlotRecipe(self, recipe, "not unlocked or not found");
    }

    private static Integer findRecipeItemSlot(ScreenSyncTracker.NamedEntry openMenu, String targetItemId) {
        for (Object rawEntry : openMenu.getLookupMap().entrySet()) {
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) rawEntry;
            String resolvedId = SkyblockItemIdResolver.INSTANCE.resolveItemId((ItemStack) entry.getValue());
            if (Objects.equals(resolvedId, targetItemId)) {
                return (Integer) entry.getKey();
            }
        }
        return null;
    }

    private static String readSlotStrippedHoverName(ScreenSyncTracker.NamedEntry openMenu, int slotIndex) {
        ItemStack stack = (ItemStack) openMenu.getLookupMap().get(slotIndex);
        if (stack == null) {
            return null;
        }
        Component hoverName = stack.getHoverName();
        if (hoverName == null) {
            return null;
        }
        String rawName = hoverName.getString();
        return rawName != null ? NebulaRuntime.parseTextSecondary(rawName) : null;
    }

    static void handleConfirmProcessMenu(AutoForgeFeature self, ScreenSyncTracker.NamedEntry openMenu, ForgeRecipe recipe) {
        ItemStack confirmStack = (ItemStack) openMenu.getLookupMap().get(CONFIRM_BUTTON_SLOT);
        if (confirmStack != null && confirmStack.is(Items.DYED_TERRACOTTA.lime())) {
            clickMenuSlot(self, CONFIRM_BUTTON_SLOT, "The Forge after confirming slot " + (AutoForgeFeature.primaryCounter + 1));
            AutoForgeFeature.forgeState = AutoForgeFeature.ForgeState.CONFIRMED;
            return;
        }
        if (confirmStack != null && confirmStack.is(Items.DYED_TERRACOTTA.red())) {
            skipCurrentSlotRecipe(self, recipe, "missing materials");
            return;
        }
        String shownLabel = confirmStack != null && confirmStack.getHoverName() != null
            ? confirmStack.getHoverName().getString()
            : null;
        self.handleTextNow("Confirm Process shows " + shownLabel + " in slot 31");
    }

    static void verifySlotClaimed(AutoForgeFeature self) {
        long nowMs = System.currentTimeMillis();
        ItemStack slotStack = (ItemStack) AutoForgeFeature.ingredientQuote.getLookupMap().get(FIRST_FORGE_MENU_SLOT + AutoForgeFeature.primaryCounter);
        ForgeSlot slot = AutoForgeTasks.resolveForgeSlot(slotStack, nowMs);
        if (slot.getState() == ForgeSlotState.FINISHED) {
            return;
        }
        AutoForgeFeature.activeCounter++;
        String elapsed = self.formatSecondsTenths(AutoForgeFeature.cooldownTimer.getElapsedDuration());
        String newStateText = AutoForgeReadinessChecker.formatSlotState(self, slot, nowMs);
        NebulaChatLogger.logText(
            "Auto Forge",
            "Claimed slot " + (AutoForgeFeature.primaryCounter + 1) + " after " + elapsed + ", it is now " + newStateText
        );
        self.transitionState(AutoForgeFeature.ForgeState.MENU);
    }

    static Integer findClaimableSlot(AutoForgeFeature self, ForgeState forgeState) {
        if (AutoForgeFeature.currentActive) {
            return null;
        }
        List<ForgeSlot> slots = forgeState.getSlots();
        int finishedIndex = -1;
        for (int idx = 0; idx < slots.size(); idx++) {
            if (slots.get(idx).getState() == ForgeSlotState.FINISHED) {
                finishedIndex = idx;
                break;
            }
        }
        if (finishedIndex < 0) {
            return null;
        }
        if (self.hasFreeInventorySlot()) {
            return finishedIndex;
        }
        String itemName = AutoForgeReadinessChecker.formatRecipeName(slots.get(finishedIndex).getItem());
        stopClaimingFullInventory(self, "no empty inventory slot for " + itemName + " in slot " + (finishedIndex + 1));
        return null;
    }

    static Integer findStartableSlot(AutoForgeFeature self, ForgeState forgeState) {
        long nowMs = System.currentTimeMillis();
        for (int idx = AutoForgeFeature.currentCounter; idx < FORGE_SLOT_COUNT; idx++) {
            ForgeRecipe recipe = self.resolveForgeRecipe(idx);
            if (recipe == null) {
                continue;
            }
            ForgeSlot currentSlot = (ForgeSlot) forgeState.getSlots().get(idx);
            if (currentSlot.getState() != ForgeSlotState.IDLE || self.getSlotRetryTimestamp(idx) > nowMs) {
                continue;
            }
            AutoForgeFeature.RecipeProfitEntry priorSkip = findSkippedRecipeInSession(recipe);
            if (priorSkip == null) {
                return idx;
            }
            recordSkippedSlot(idx, recipe, priorSkip.getLabel());
        }
        return null;
    }

    private static AutoForgeFeature.RecipeProfitEntry findSkippedRecipeInSession(ForgeRecipe recipe) {
        for (Object item : AutoForgeFeature.ACTIVE_ITEMS) {
            Pair<?, ?> pair = (Pair<?, ?>) item;
            AutoForgeFeature.RecipeProfitEntry entry = (AutoForgeFeature.RecipeProfitEntry) pair.getSecond();
            if (entry != null && entry.getForgeRecipe() == recipe) {
                return entry;
            }
        }
        return null;
    }

    static void skipCurrentSlotRecipe(AutoForgeFeature self, ForgeRecipe recipe, String reason) {
        recordSkippedSlot(AutoForgeFeature.primaryCounter, recipe, reason);
        ForgeState cachedState = ForgeStateStorage.INSTANCE.getForgeState();
        if (cachedState == null || (findClaimableSlot(self, cachedState) == null && findStartableSlot(self, cachedState) == null)) {
            String openTitle = AutoForgeFeature.ingredientQuote != null ? AutoForgeFeature.ingredientQuote.getText() : null;
            NebulaChatLogger.logText("Auto Forge", "Nothing else to do in The Forge, closing " + openTitle);
            self.handleTextNow(null);
            return;
        }
        AutoForgeFeature.forgeState = AutoForgeFeature.ForgeState.BACKING;
        clickPreviousMenu(self);
    }

    static void recordSkippedSlot(int slotIndex, ForgeRecipe recipe, String reason) {
        AutoForgeFeature.RecipeProfitEntry entry = new AutoForgeFeature.RecipeProfitEntry(recipe, reason, System.currentTimeMillis());
        AutoForgeFeature.ACTIVE_ENTRIES_BY_KEY.put(slotIndex, entry);
        AutoForgeFeature.ACTIVE_ITEMS.add(TuplesKt.to(slotIndex, entry));
        String retryDelay = KotlinStdlib.durationToString(AutoForgeFeature.CURRENT_SESSION_DURATION);
        NebulaChatLogger.logText(
            "Auto Forge",
            "Skipped slot " + (slotIndex + 1) + " (" + recipe.getActiveLabel() + "): " + reason + ", retried in at least " + retryDelay
        );
    }

    static void stopClaimingFullInventory(AutoForgeFeature self, String detail) {
        NebulaChatLogger.logText("Auto Forge", "Claiming stops: " + detail);
        AutoForgeFeature.currentActive = true;
        self.recordOnceNotification("full", "Your inventory is full, finished forge items stay in the forge.");
    }

    static void claimFinishedSlot(AutoForgeFeature self, int slotIndex) {
        AutoForgeFeature.primaryCounter = slotIndex;
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, FIRST_FORGE_MENU_SLOT + slotIndex, ClickAction.PRIMARY, null, 4, null);
        self.transitionState(AutoForgeFeature.ForgeState.CLAIMING);
    }

    static void clickPreviousMenu(AutoForgeFeature self) {
        clickMenuSlot(self, BACK_BUTTON_SLOT, "the previous menu");
    }

    static void clickMenuSlot(AutoForgeFeature self, int slotIndex, String expectedMenuLabel) {
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, slotIndex, ClickAction.PRIMARY, null, 4, null);
        AutoForgeFeature.ingredientQuote = null;
        AutoForgeFeature.label = expectedMenuLabel;
        AutoForgeFeature.cooldownTimer.reset();
    }

    static ForgeState readAndRecordForgeState(AutoForgeFeature self, ScreenSyncTracker.NamedEntry openMenu, String sourceTag) {
        long nowMs = System.currentTimeMillis();
        List<ForgeSlot> slots = new ArrayList<>(FORGE_SLOT_COUNT);
        for (int idx = 0; idx < FORGE_SLOT_COUNT; idx++) {
            ItemStack stack = (ItemStack) openMenu.getLookupMap().get(FIRST_FORGE_MENU_SLOT + idx);
            slots.add(AutoForgeTasks.resolveForgeSlot(stack, nowMs));
        }
        double quickForge = resolveQuickForgeMultiplier();
        ForgeState forgeState = new ForgeState(slots, nowMs, quickForge);
        ForgeStateStorage.INSTANCE.recordForgeState(forgeState);
        if (sourceTag != null) {
            String formattedSlots = KotlinStdlib.joinToString(
                CollectionsKt.withIndex(forgeState.getSlots()),
                null,
                null,
                null,
                0,
                null,
                indexed -> AutoForgeReadinessChecker.formatIndexedSlot(self, nowMs, (kotlin.collections.IndexedValue<?>) indexed),
                31
            );
            NebulaChatLogger.logText("Auto Forge", "Slots read (" + sourceTag + "): " + formattedSlots);
        }
        return forgeState;
    }

    private static double resolveQuickForgeMultiplier() {
        Double liveScore = MiningStatsFetcher.INSTANCE.getScore();
        if (liveScore != null) {
            return liveScore;
        }
        ForgeState previousState = ForgeStateStorage.INSTANCE.getForgeState();
        if (previousState != null) {
            return previousState.getQuickForge();
        }
        return 0.0;
    }
}
