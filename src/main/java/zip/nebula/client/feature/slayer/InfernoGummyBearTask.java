package zip.nebula.client.feature.slayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class InfernoGummyBearTask extends SubTaskBase {

    public static final InfernoGummyBearTask INSTANCE = new InfernoGummyBearTask();
    public static final List<?> ITEMS = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
    public static final long INTERVAL_DURATION = DurationKt.toDuration(1, DurationUnit.HOURS);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.MINUTES);
    public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);
    public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final Regex ACTIVE_EFFECTS_PATTERN = new Regex("(?:\\(\\d+/\\d+\\) )?Active Effects");
    public static final Regex REMAINING_PATTERN = new Regex("Remaining: ([\\d:]+)");
    public static final Regex MATCH_PATTERN = new Regex("You have (\\d+) (?:active|non-god) effects?.*");

    public static StateSnapshot entry;
    public static Instant instant;
    public static Integer count;
    public static Instant secondaryInstant = Instant.Companion.getDISTANT_PAST();
    public static boolean active;
    public static int secondaryCount = -1;
    public static ItemStack itemStack;

    public static final CooldownTimer FALLBACK_TIMEOUT_DURATION = new CooldownTimer(
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
    public static Direction secondaryEntry = Direction.SUPPLY;

    @Override
    public List<?> getActiveListeners() {
        return ITEMS;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void startTask(Object unitArg, Object snapshotArg) {
        this.executeGummyBearStep((Unit) unitArg, (StateSnapshot) snapshotArg);
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        this.setRunning(false);
        entry = null;
        HotbarSlotStack.INSTANCE.applyText("gummy-bear");
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        super.stopTask();
    }

    public void executeGummyBearStep(Unit unit, StateSnapshot stateSnapshot) {
        entry = stateSnapshot;
        this.setRunning(true);
        active = false;
        if (itemStack != null) {
            this.transitionTo(Direction.RESTORE);
        } else if (instant != null) {
            this.transitionTo(Direction.SUPPLY);
        } else {
            this.transitionTo(Direction.OPEN_EFFECTS);
            NebulaChatLogger.valueWithDefaults("/effects", false, 2, null);
        }
    }

    public final boolean isItemStack() {
        if (this.isRunning()) {
            return false;
        }
        if (itemStack != null) {
            return true;
        }
        if (System.INSTANCE.now().compareTo(secondaryInstant) < 0) {
            return false;
        }
        return instant == null || KotlinStdlib.durationCompare(this.remainingPolarizationDuration(), TIMEOUT_DURATION) <= 0;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(message, "You ate a Re-heated Gummy Polar Bear!")) {
            Instant now = System.INSTANCE.now();
            Instant base = instant != null ? instant : now;
            instant = KotlinStdlib.instantPlus(ComparisonsKt.maxOf(base, now), INTERVAL_DURATION);
            long mins = KotlinReflectBridge.Duration_getInWholeMinutes_impl(this.remainingPolarizationDuration());
            NebulaChatLogger.logText("Gummy Bear", "Smoldering Polarization for " + mins + " more minutes");
            if (this.isRunning() && secondaryEntry == Direction.EAT) {
                this.finishOrRestoreHotbar();
            }
        } else if (Objects.equals(message, "You cleared all of your active effects!")) {
            instant = Instant.Companion.getDISTANT_PAST();
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning()
            && secondaryEntry == Direction.OPEN_EFFECTS
            && ACTIVE_EFFECTS_PATTERN.matches(inventoryOpened.getInventory().getText())) {
            this.transitionTo(Direction.READ_EFFECTS);
            FALLBACK_TIMEOUT_DURATION.reset();
        }
    }

    @Subscribe(priority = 100)
    public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
        if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
            this.stopIfRunning();
        }
    }

    @Subscribe
    public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getPreviousReason() == MacroInterruptType.GUMMY_BEAR) {
            this.stopIfRunning();
        }
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        itemStack = null;
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (!tabListUpdateEvent.isSecondaryEnabled()) {
            return;
        }
        Component component = tabListUpdateEvent.getPrimaryDisplayComponent();
        if (component == null) {
            return;
        }
        Integer parsedEffects = parseActiveEffectCount(component.getString());
        if (parsedEffects == null) {
            return;
        }
        Integer previous = count;
        count = parsedEffects;
        if (parsedEffects == 0) {
            instant = Instant.Companion.getDISTANT_PAST();
        } else if (previous != null
            && parsedEffects < previous
            && KotlinReflectBridge.Duration_isPositive_impl(this.remainingPolarizationDuration())) {
            instant = null;
        }
    }

    private static Integer parseActiveEffectCount(String tabText) {
        if (tabText == null) {
            return null;
        }
        for (String line : StringsKt.lines(tabText)) {
            String clean = StringsKt.trim(NebulaRuntime.parseTextSecondary(line)).toString();
            MatchResult match = MATCH_PATTERN.matchEntire(clean);
            if (match != null && match.getGroupValues().size() > 1) {
                return Integer.parseInt(match.getGroupValues().get(1));
            }
        }
        return null;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning()) {
            return;
        }
        switch (secondaryEntry) {
            case OPEN_EFFECTS -> {
                if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
                    this.retryLater("/effects didn't open");
                }
            }
            case READ_EFFECTS -> {
                if (CooldownTimer.hasElapsedWithDefaults(FALLBACK_TIMEOUT_DURATION, false, 1, null)) {
                    this.readEffectsMenu();
                }
            }
            case SUPPLY -> this.stepSupplyGummyBear();
            case CONFIRM_MOVE -> this.confirmMovedToHotbar();
            case EAT -> {
                if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
                    this.retryLater("The Re-heated Gummy Polar Bear wasn't eaten");
                }
            }
            case RESTORE -> {
                if (!this.isNonChatScreenOpen()) {
                    this.startRestoringDisplacedItem();
                }
            }
            case CONFIRM_RESTORE -> this.confirmDisplacedItemRestored();
            case BUY, MOVE, RESTORING -> {
            }
        }
    }

    private void readEffectsMenu() {
        String rawTitle = SkyBlockMenuHelper.INSTANCE.getText();
        String title = rawTitle != null ? NebulaRuntime.parseTextSecondary(rawTitle) : null;
        if (title == null) {
            this.retryLater("/effects closed before it was read");
            return;
        }
        List<ItemStack> nonEmpty = new ArrayList<>();
        for (Object rawItem : SkyBlockMenuHelper.INSTANCE.getItems()) {
            ItemStack stack = (ItemStack) rawItem;
            if (!stack.isEmpty()) {
                nonEmpty.add(stack);
            }
        }
        String joined = CollectionsKt.joinToString(
            nonEmpty,
            ", ",
            "",
            "",
            -1,
            "...",
            stack -> NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())
        );
        NebulaChatLogger.logText("Gummy Bear", title + ": " + joined);

        ItemStack polarItem = findPolarizationItem(nonEmpty);
        if (polarItem != null) {
            this.parsePolarizationItem(polarItem);
        } else {
            this.advanceEffectsPageOrFinish();
        }
    }

    private static ItemStack findPolarizationItem(List<ItemStack> items) {
        for (ItemStack stack : items) {
            String name = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
            if (StringsKt.contains(name, "Smoldering Polarization", false)) {
                return stack;
            }
        }
        return null;
    }

    private void parsePolarizationItem(ItemStack polarItem) {
        List<String> lore = SkyBlockItemUtils.resolveItems(polarItem);
        MatchResult match = null;
        for (String rawLine : lore) {
            match = REMAINING_PATTERN.find(NebulaRuntime.parseTextSecondary(rawLine), 0);
            if (match != null) {
                break;
            }
        }
        if (match == null) {
            String loreSummary = CollectionsKt.joinToString(
                lore, " | ", "", "", -1, "...", NebulaRuntime::parseTextSecondary
            );
            this.retryLater("Couldn't read how long Smoldering Polarization has left (" + loreSummary + ")");
            return;
        }
        long remaining = parseColonDuration(match.getGroupValues().get(1));
        instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), remaining);
        long mins = KotlinReflectBridge.Duration_getInWholeMinutes_impl(remaining);
        NebulaChatLogger.logText("Gummy Bear", "Smoldering Polarization for " + mins + " more minutes");
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        this.transitionTo(Direction.SUPPLY);
    }

    private void advanceEffectsPageOrFinish() {
        Integer nextSlot = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(new String[]{"Next Page"});
        if (nextSlot != null) {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, nextSlot, ClickAction.PRIMARY, null, 4, null);
            this.transitionTo(Direction.OPEN_EFFECTS);
            return;
        }
        NebulaChatLogger.logText("Gummy Bear", "No Smoldering Polarization active");
        instant = Instant.Companion.getDISTANT_PAST();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        this.transitionTo(Direction.SUPPLY);
    }

    private void stepSupplyGummyBear() {
        if (this.isNonChatScreenOpen()) {
            return;
        }
        if (KotlinStdlib.durationCompare(this.remainingPolarizationDuration(), TIMEOUT_DURATION) > 0) {
            this.completeSuccessfully();
            return;
        }
        if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "REHEATED_GUMMY_POLAR_BEAR", false, 2, null) == 0) {
            this.buyGummyBearFromBazaar();
            return;
        }
        Integer hotbarSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"REHEATED_GUMMY_POLAR_BEAR"});
        if (hotbarSlot != null) {
            this.eatFromHotbarSlot(hotbarSlot);
        } else {
            this.moveGummyBearToHotbar();
        }
    }

    private void buyGummyBearFromBazaar() {
        if (active) {
            this.retryLater("No Re-heated Gummy Polar Bear in the inventory after buying one");
            return;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            this.failOrRetry("No Smoldering Polarization active and no Booster Cookie to buy a Re-heated Gummy Polar Bear on the Bazaar");
            return;
        }
        BazaarPriceService.Helper priceEntry = BazaarPriceService.INSTANCE.resolveEntry("REHEATED_GUMMY_POLAR_BEAR");
        if (priceEntry == null) {
            this.retryLater("No Bazaar price for the Re-heated Gummy Polar Bear yet");
            return;
        }
        double buyPrice = priceEntry.getBuyPrice();
        double maxPrice = entry != null ? entry.getAmount() : 0.0;
        if (buyPrice > maxPrice) {
            this.retryLater(
                "The Re-heated Gummy Polar Bear costs " + NebulaRuntime.computeText(buyPrice)
                    + ", above the max price of " + NebulaRuntime.computeText(maxPrice)
            );
            return;
        }
        NebulaChatLogger.logText("Gummy Bear", "Buying a Re-heated Gummy Polar Bear for about " + NebulaRuntime.computeText(buyPrice));
        active = true;
        this.transitionTo(Direction.BUY);
        BazaarAutomationManager.INSTANCE.startTask(
            new BazaarTarget("Re-heated Gummy Polar Bear", BazaarOrderSide.BUY, 1),
            new BazaarSettings(
                null,
                InfernoGummyBearTask::onBazaarPurchaseSucceeded,
                reason -> onBazaarPurchaseFailed((BazaarFailureReason) reason),
                null,
                9,
                null
            )
        );
    }

    private void moveGummyBearToHotbar() {
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        int chosenSlot = chooseTargetHotbarSlot(inventory);
        secondaryCount = chosenSlot;
        ItemStack existing = inventory.getItem(chosenSlot);
        itemStack = !existing.isEmpty() ? existing.copy() : null;
        this.transitionTo(Direction.MOVE);
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ById(new String[]{"REHEATED_GUMMY_POLAR_BEAR"}),
            secondaryCount,
            0,
            false,
            success -> resolveEnabled(Boolean.TRUE.equals(success)),
            12,
            null
        );
    }

    private static int chooseTargetHotbarSlot(Inventory inventory) {
        for (int slot = 0; slot <= 7; slot++) {
            if (inventory.getItem(slot).isEmpty()) {
                return slot;
            }
        }
        int selected = inventory.getSelectedSlot();
        return !SkyBlockMenuHelper.INSTANCE.canHandleCount(selected) ? selected : 7;
    }

    private void confirmMovedToHotbar() {
        if (this.isNonChatScreenOpen()) {
            return;
        }
        ItemStack inSlot = MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount);
        if (Objects.equals(SkyBlockItemUtils.resolveText(inSlot), "REHEATED_GUMMY_POLAR_BEAR")) {
            this.eatFromHotbarSlot(secondaryCount);
        } else if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
            this.retryLater("The Re-heated Gummy Polar Bear didn't show up in hotbar slot " + (secondaryCount + 1));
        }
    }

    private void eatFromHotbarSlot(int slot) {
        this.transitionTo(Direction.EAT);
        HotbarSlotStack.INSTANCE.processCount(slot, "gummy-bear", InfernoGummyBearTask::resolveBearTask);
    }

    private void finishOrRestoreHotbar() {
        if (itemStack == null) {
            this.completeSuccessfully();
        } else {
            HotbarSlotStack.INSTANCE.applyText("gummy-bear");
            this.transitionTo(Direction.RESTORE);
        }
    }

    private void startRestoringDisplacedItem() {
        this.transitionTo(Direction.RESTORING);
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry(stack -> canHandleInfernoGummy(this, (ItemStack) stack)),
            secondaryCount,
            0,
            false,
            success -> resolveEnabledSecondary(Boolean.TRUE.equals(success)),
            12,
            null
        );
    }

    private void confirmDisplacedItemRestored() {
        if (this.matchesDisplacedItem(MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount))) {
            itemStack = null;
            this.completeSuccessfully();
        } else if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
            this.failRestoreDisplacedItem();
        }
    }

    private boolean matchesDisplacedItem(ItemStack candidate) {
        ItemStack saved = itemStack;
        if (saved == null) {
            return false;
        }
        String savedUuid = SkyBlockItemUtils.resolveTextSecondary(saved);
        return !savedUuid.isEmpty()
            ? Objects.equals(SkyBlockItemUtils.resolveTextSecondary(candidate), savedUuid)
            : ItemStack.isSameItemSameComponents(candidate, saved);
    }

    private boolean isNonChatScreenOpen() {
        return MinecraftAccessor.getInstance().gui.screen() != null
            && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen);
    }

    private long remainingPolarizationDuration() {
        Instant target = instant != null ? instant : Instant.Companion.getDISTANT_PAST();
        return KotlinStdlib.instantMinus(target, System.INSTANCE.now());
    }

    private static long parseColonDuration(String colonTime) {
        long seconds = 0L;
        for (String part : KotlinStdlib.splitStrings(colonTime, new String[]{":"}, false, 0, 6)) {
            seconds = seconds * 60L + Long.parseLong(part);
        }
        return DurationKt.toDuration(seconds, DurationUnit.SECONDS);
    }

    private void transitionTo(Direction next) {
        if (secondaryEntry != next) {
            NebulaChatLogger.logText("Gummy Bear", secondaryEntry + " -> " + next);
        }
        secondaryEntry = next;
        cooldownTimer.reset();
    }

    private void retryLater(String reason) {
        long retryMins = KotlinReflectBridge.Duration_getInWholeMinutes_impl(ALT_TIMEOUT_DURATION);
        NebulaChatLogger.processTextPrimary("Gummy Bear", reason + ", trying again in " + retryMins + " minutes");
        secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), ALT_TIMEOUT_DURATION);
        this.finishOrRestoreHotbar();
    }

    private void failOrRetry(String reason) {
        if (KotlinReflectBridge.Duration_isPositive_impl(this.remainingPolarizationDuration())) {
            this.retryLater(reason);
        } else {
            this.abortWithError(reason);
        }
    }

    private void failRestoreDisplacedItem() {
        String itemName = NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString());
        this.abortWithError("Couldn't put the " + itemName + " back in hotbar slot " + (secondaryCount + 1));
    }

    private void completeSuccessfully() {
        Runnable onDone = entry != null ? entry.getTask() : null;
        this.stopTask();
        if (onDone != null) {
            onDone.run();
        }
    }

    private void abortWithError(String error) {
        Function1<String, Unit> onError = entry != null ? entry.getHandler() : null;
        this.stopTask();
        if (onError != null) {
            onError.invoke(error);
        }
    }

    private static void onBazaarPurchaseSucceeded() {
        if (INSTANCE.isRunning()) {
            INSTANCE.transitionTo(Direction.SUPPLY);
        }
    }

    private static Unit onBazaarPurchaseFailed(BazaarFailureReason reason) {
        if (reason == BazaarFailureReason.INSUFFICIENT_COINS) {
            INSTANCE.failOrRetry("Not enough coins to buy a Re-heated Gummy Polar Bear");
        } else {
            INSTANCE.retryLater("Couldn't buy a Re-heated Gummy Polar Bear (" + reason + ")");
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabled(boolean moved) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        }
        if (moved) {
            INSTANCE.transitionTo(Direction.CONFIRM_MOVE);
        } else {
            INSTANCE.retryLater("Couldn't move the Re-heated Gummy Polar Bear to the hotbar");
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabledSecondary(boolean restored) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        }
        if (restored) {
            INSTANCE.transitionTo(Direction.CONFIRM_RESTORE);
        } else {
            INSTANCE.failRestoreDisplacedItem();
        }
        return Unit.INSTANCE;
    }

    public static final boolean canHandleInfernoGummy(InfernoGummyBearTask task, ItemStack stack) {
        return task.matchesDisplacedItem(stack);
    }

    public static final Unit resolveBearTask() {
        if (INSTANCE.isRunning()) {
            InputController.INSTANCE.rightClick();
        }
        return Unit.INSTANCE;
    }

    public enum Direction {
        OPEN_EFFECTS,
        READ_EFFECTS,
        SUPPLY,
        BUY,
        MOVE,
        CONFIRM_MOVE,
        EAT,
        RESTORE,
        RESTORING,
        CONFIRM_RESTORE;

        public static final EnumEntries<Direction> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record StateSnapshot(double amount, Runnable task, Function1<String, Unit> handler) {

        public double getAmount() {
            return this.amount;
        }

        public Runnable getTask() {
            return this.task;
        }

        public Function1<String, Unit> getHandler() {
            return this.handler;
        }
    }
}
