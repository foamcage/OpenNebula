package zip.nebula.client.feature.combat;

import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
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
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.combat.core.LushlilacItemType;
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
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class LushlilacBuffTask extends SubTaskBase {
    public static final LushlilacBuffTask INSTANCE = new LushlilacBuffTask();
    public static final List<SubTaskBase> ITEMS = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.MINUTES);
    public static final long INTERVAL_DURATION = DurationKt.toDuration(1, DurationUnit.HOURS);
    public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
    public static final Regex ACTIVE_EFFECTS_PATTERN = new Regex("(?:\\(\\d+/\\d+\\) )?Active Effects");
    public static final Regex REMAINING_PATTERN = new Regex("Remaining: ([\\d:]+)");
    public static final Regex YDHMS_PATTERN = new Regex("(.+?): *((?:\\d+[ydhms] *)+)");
    public static final Regex MATCH_PATTERN = new Regex("You can now charm monster Shards for ((?:\\d+[ydhms] *)+)");
    public static final Regex ALT_YDHMS_PATTERN = new Regex("(\\d+)([ydhms])");

    public static LushlilacItemType lushlilacItemType = LushlilacItemType.LUSHLILAC;
    public static StateSnapshot entry;
    public static Instant instant;
    public static Instant secondaryInstant = Instant.Companion.getDISTANT_PAST();
    public static boolean active;
    public static int count;
    public static boolean secondaryActive;
    public static boolean altActive;
    public static int secondaryCount = -1;
    public static ItemStack itemStack;
    public static final CooldownTimer SECONDARY_TIMEOUT_DURATION = new CooldownTimer(
        DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
    public static Direction secondaryEntry = Direction.SUPPLY;

    @Override
    public List<SubTaskBase> getActiveListeners() {
        return ITEMS;
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.executeLushlilacPurchase((LushlilacItemType) obj, (StateSnapshot) obj2);
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        this.setRunning(false);
        entry = null;
        HotbarSlotStack.INSTANCE.applyText("salt");
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        super.stopTask();
    }

    public void executeLushlilacPurchase(LushlilacItemType itemType, StateSnapshot stateSnapshot) {
        lushlilacItemType = itemType;
        entry = stateSnapshot;
        this.setRunning(true);
        active = false;
        List<String> lines = LushlilacEffectsParser.readTabSaltLines();
        if (lines != null) {
            NebulaChatLogger.logText("Auto Salt", "Salts widget: " + KotlinStringUtils.joinToString(lines, " |"));
        } else {
            NebulaChatLogger.logText("Auto Salt", "No Salts widget in the tab list");
        }
        if (itemStack != null) {
            this.transitionDirection(Direction.RESTORE);
        } else if (LushlilacEffectsParser.refreshFromTabList()) {
            this.transitionDirection(Direction.SUPPLY);
        } else {
            this.transitionDirection(Direction.OPEN_EFFECTS);
        }
    }

    public final boolean isItemStack() {
        if (this.isRunning()) {
            return false;
        }
        if (itemStack != null) {
            return true;
        }
        return System.INSTANCE.now().compareTo(secondaryInstant) >= 0
            && !KotlinReflectBridge.Duration_isPositive_impl(this.remainingSaltDuration());
    }

    public long remainingSaltDuration() {
        Instant targetInstant = instant != null ? instant : Instant.Companion.getDISTANT_PAST();
        return KotlinStdlib.instantMinus(targetInstant, System.INSTANCE.now());
    }

    public void transitionDirection(Direction next) {
        if (secondaryEntry != next) {
            NebulaChatLogger.logText("Auto Salt", secondaryEntry + " -> " + next);
        }
        secondaryEntry = next;
        cooldownTimer.reset();
    }

    private boolean isNonChatScreenOpen() {
        return MinecraftAccessor.getInstance().gui.screen() != null
            && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen);
    }

    private void tickSupplyPhase() {
        if (this.isNonChatScreenOpen()) {
            return;
        }
        if (KotlinReflectBridge.Duration_isPositive_impl(this.remainingSaltDuration())) {
            this.finishSuccessfully();
            return;
        }
        if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, lushlilacItemType.getSecondaryText(), false, 2, null) == 0) {
            this.startBazaarPurchase();
            return;
        }
        int hotbarSlot = findSaltInHotbar();
        if (hotbarSlot != -1) {
            this.startConsumingFromHotbar(hotbarSlot);
        } else {
            this.moveSaltIntoHotbar();
        }
    }

    private static int findSaltInHotbar() {
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        for (int slot = 0; slot <= 8; slot++) {
            if (Objects.equals(SkyBlockItemUtils.resolveText(inventory.getItem(slot)), lushlilacItemType.getSecondaryText())) {
                return slot;
            }
        }
        return -1;
    }

    private void moveSaltIntoHotbar() {
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        int targetSlot = -1;
        for (int slot = 0; slot <= 7; slot++) {
            if (inventory.getItem(slot).isEmpty()) {
                targetSlot = slot;
                break;
            }
        }
        if (targetSlot == -1) {
            int selected = inventory.getSelectedSlot();
            targetSlot = !SkyBlockMenuHelper.INSTANCE.canHandleCount(selected) ? selected : 7;
        }
        secondaryCount = targetSlot;
        ItemStack displaced = inventory.getItem(secondaryCount);
        itemStack = !displaced.isEmpty() ? displaced.copy() : null;
        this.transitionDirection(Direction.MOVE);
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry((Function1) stack -> shouldLushlilacItem((ItemStack) stack)),
            secondaryCount,
            0,
            false,
            (Function1) ok -> resolveEnabledSecondary(((Boolean) ok).booleanValue()),
            12,
            null
        );
    }

    private void startBazaarPurchase() {
        String itemName = lushlilacItemType.getText();
        if (active) {
            this.retryLaterWithWarning("No " + itemName + " in the inventory after buying one");
            return;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            this.retryLaterWithWarning("No salt active and no Booster Cookie to buy a " + itemName + " on the Bazaar");
            return;
        }
        BazaarPriceService.Helper priceHelper = BazaarPriceService.INSTANCE.resolveEntry(lushlilacItemType.getSecondaryText());
        Double buyPrice = priceHelper != null ? priceHelper.getBuyPrice() : null;
        if (buyPrice == null || buyPrice <= 0.0) {
            this.retryLaterWithWarning("No Bazaar price for the " + itemName + " yet");
            return;
        }
        double maxPrice = entry.getAmount();
        if (buyPrice > maxPrice) {
            this.retryLaterWithWarning(
                "The " + itemName + " costs " + NebulaRuntime.computeText(buyPrice)
                    + ", above the max price of " + NebulaRuntime.computeText(maxPrice)
            );
            return;
        }
        NebulaChatLogger.logText("Auto Salt", "Buying a " + itemName + " for about " + NebulaRuntime.computeText(buyPrice));
        active = true;
        this.transitionDirection(Direction.BUY);
        BazaarAutomationManager.INSTANCE.start(
            new BazaarTarget(itemName, BazaarOrderSide.BUY, 1),
            new BazaarSettings(
                LushlilacBuffTask::updateBuffTaskSecondary,
                (Function1) reason -> resolveText(itemName, (BazaarFailureReason) reason)
            )
        );
    }

    private void tickConfirmMovePhase() {
        if (this.isNonChatScreenOpen()) {
            return;
        }
        ItemStack slotStack = MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount);
        if (Objects.equals(SkyBlockItemUtils.resolveText(slotStack), lushlilacItemType.getSecondaryText())) {
            this.startConsumingFromHotbar(secondaryCount);
        } else if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
            this.retryLaterWithWarning("The " + lushlilacItemType.getText() + " didn't show up in hotbar slot " + (secondaryCount + 1));
        }
    }

    private void startConsumingFromHotbar(int slot) {
        this.transitionDirection(Direction.CONSUME);
        count = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, lushlilacItemType.getSecondaryText(), false, 2, null);
        secondaryActive = false;
        altActive = false;
        HotbarSlotStack.INSTANCE.processCount(slot, "salt", (Function0) LushlilacBuffTask::resolveSecondaryActive);
    }

    private void tickConsumePhase() {
        int remainingCount = SkyBlockMenuHelper.invokeWithDefaults(
            SkyBlockMenuHelper.INSTANCE, lushlilacItemType.getSecondaryText(), false, 2, null
        );
        if (remainingCount < count) {
            if (!KotlinReflectBridge.Duration_isPositive_impl(this.remainingSaltDuration())) {
                instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), lushlilacItemType.getTimestamp());
            }
            NebulaChatLogger.logText("Auto Salt", "Consumed a " + lushlilacItemType.getText());
            this.restoreOrFinish();
            return;
        }
        if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
            this.retryLaterWithWarning("The " + lushlilacItemType.getText() + " wasn't consumed");
            return;
        }
        if (secondaryActive && !altActive && !this.isNonChatScreenOpen()) {
            HitResult hit = MinecraftAccessor.getInstance().hitResult;
            if ((hit != null ? hit.getType() : null) != HitResult.Type.ENTITY) {
                altActive = true;
                InputController.INSTANCE.leftClick();
            }
        }
    }

    private void startRestoringDisplacedItem() {
        this.transitionDirection(Direction.RESTORING);
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry((Function1) stack -> canHandleLushlilacBuff(this, (ItemStack) stack)),
            secondaryCount,
            0,
            false,
            (Function1) ok -> resolveEnabled(((Boolean) ok).booleanValue()),
            12,
            null
        );
    }

    private void tickConfirmRestorePhase() {
        if (this.matchesDisplacedItem(MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount))) {
            itemStack = null;
            this.finishSuccessfully();
        } else if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
            this.failRestoreSlot();
        }
    }

    public boolean matchesDisplacedItem(ItemStack candidate) {
        if (itemStack == null) {
            return false;
        }
        String uuid = SkyBlockItemUtils.resolveTextSecondary(itemStack);
        if (!uuid.isEmpty()) {
            return Objects.equals(SkyBlockItemUtils.resolveTextSecondary(candidate), uuid);
        }
        return ItemStack.isSameItemSameComponents(candidate, itemStack);
    }

    private void restoreOrFinish() {
        if (itemStack == null) {
            this.finishSuccessfully();
        } else {
            HotbarSlotStack.INSTANCE.applyText("salt");
            this.transitionDirection(Direction.RESTORE);
        }
    }

    private void retryLaterWithWarning(String reason) {
        long retryMinutes = KotlinReflectBridge.Duration_getInWholeMinutes_impl(TIMEOUT_DURATION);
        NebulaChatLogger.processTextPrimary("Auto Salt", reason + ", trying again in " + retryMinutes + " minutes");
        secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMEOUT_DURATION);
        this.restoreOrFinish();
    }

    private void finishSuccessfully() {
        Runnable doneCallback = entry != null ? entry.getTask() : null;
        this.stopTask();
        if (doneCallback != null) {
            doneCallback.run();
        }
    }

    private void failRestoreSlot() {
        String itemLabel = NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString());
        String error = "Couldn't put the " + itemLabel + " back in hotbar slot " + (secondaryCount + 1);
        Function1 failHandler = entry != null ? entry.getHandler() : null;
        this.stopTask();
        if (failHandler != null) {
            failHandler.invoke(error);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String msg = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(msg, "You cleared all of your active effects!")) {
            instant = null;
            return;
        }
        if (this.isRunning() && secondaryEntry == Direction.CONSUME && msg.startsWith("SALT")) {
            NebulaChatLogger.logText("Auto Salt", "Chat: " + msg);
        }
        MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, msg);
        if (match == null) {
            return;
        }
        List<String> groups = match.getGroupValues();
        if (groups != null && groups.size() > 1 && groups.get(1) != null) {
            instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), LushlilacEffectsParser.parseYdhmsDuration(groups.get(1)));
            long mins = KotlinReflectBridge.Duration_getInWholeMinutes_impl(this.remainingSaltDuration());
            NebulaChatLogger.logText("Auto Salt", "Charm Chance for " + mins + " more minutes");
        }
    }

    @Subscribe(priority = 100)
    public final void onFailsafeAlertEvent(FailsafeAlertEvent event) {
        if (!event.isCancelled() && event.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
            this.stopIfRunning();
        }
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent event) {
        if (event.isState()) {
            LushlilacEffectsParser.refreshFromTabList();
        }
    }

    @Subscribe
    public final void onPauseChanged(MacroLifecycleEvent.PauseChanged event) {
        if (event.getPreviousReason() == MacroInterruptType.SALT) {
            this.stopIfRunning();
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened event) {
        if (this.isRunning()
            && secondaryEntry == Direction.OPEN_EFFECTS
            && ACTIVE_EFFECTS_PATTERN.matches(event.getInventory().getText())) {
            this.transitionDirection(Direction.READ_EFFECTS);
            SECONDARY_TIMEOUT_DURATION.reset();
        }
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped event) {
        itemStack = null;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning()) {
            return;
        }
        switch (secondaryEntry) {
            case OPEN_EFFECTS -> {
                if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
                    this.retryLaterWithWarning("/effects didn't open");
                }
            }
            case READ_EFFECTS -> {
                if (CooldownTimer.hasElapsedWithDefaults(SECONDARY_TIMEOUT_DURATION, false, 1, null)) {
                    LushlilacEffectsParser.readOpenEffectsMenu(this);
                }
            }
            case SUPPLY -> this.tickSupplyPhase();
            case CONFIRM_MOVE -> this.tickConfirmMovePhase();
            case CONSUME -> this.tickConsumePhase();
            case RESTORE -> {
                if (!this.isNonChatScreenOpen()) {
                    this.startRestoringDisplacedItem();
                }
            }
            case CONFIRM_RESTORE -> this.tickConfirmRestorePhase();
            case BUY, MOVE, RESTORING -> {
            }
        }
    }

    public static final boolean shouldLushlilacItem(ItemStack stack) {
        return Objects.equals(SkyBlockItemUtils.resolveText(stack), lushlilacItemType.getSecondaryText());
    }

    public static final boolean canHandleLushlilacBuff(LushlilacBuffTask task, ItemStack stack) {
        return task.matchesDisplacedItem(stack);
    }

    public static final void updateBuffTaskSecondary() {
        if (INSTANCE.isRunning()) {
            INSTANCE.transitionDirection(Direction.SUPPLY);
        }
    }

    public static final Unit resolveText(String itemName, BazaarFailureReason reason) {
        if (INSTANCE.isRunning()) {
            String message = reason == BazaarFailureReason.INSUFFICIENT_COINS
                ? "Not enough coins to buy a " + itemName
                : "Couldn't buy a " + itemName + " (" + reason + ")";
            INSTANCE.retryLaterWithWarning(message);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabled(boolean ok) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        }
        if (ok) {
            INSTANCE.transitionDirection(Direction.CONFIRM_RESTORE);
        } else {
            INSTANCE.failRestoreSlot();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabledSecondary(boolean ok) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        }
        if (ok) {
            INSTANCE.transitionDirection(Direction.CONFIRM_MOVE);
        } else {
            INSTANCE.retryLaterWithWarning("Couldn't move the " + lushlilacItemType.getText() + " to the hotbar");
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveSecondaryActive() {
        if (INSTANCE.isRunning()) {
            secondaryActive = true;
        }
        return Unit.INSTANCE;
    }

    public record StateSnapshot(double amount, Runnable task, Function1 handler) {
        public static final int count = 8;

        public double getAmount() {
            return this.amount;
        }

        public Runnable getTask() {
            return this.task;
        }

        public Function1 getHandler() {
            return this.handler;
        }
    }

    public enum Direction {
        OPEN_EFFECTS,
        READ_EFFECTS,
        SUPPLY,
        BUY,
        MOVE,
        CONFIRM_MOVE,
        CONSUME,
        RESTORE,
        RESTORING,
        CONFIRM_RESTORE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
