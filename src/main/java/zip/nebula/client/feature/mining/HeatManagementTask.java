package zip.nebula.client.feature.mining;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class HeatManagementTask extends SubTaskBase {
    public static final HeatManagementTask INSTANCE = new HeatManagementTask();
    public static final Regex HEAT_PATTERN = new Regex("Heat:\\s*(\\d+)");
    public static List items;
    public static int count = -1;
    public static HeatManagementTask.Settings settings;
    public static HeatManagementTask.BuyOption currentBuyOption = HeatManagementTask.BuyOption.BUY;
    public static boolean enabled;
    public static int tickCounter;
    public static int countPrimary = -1;
    public static boolean enabledPrimary;
    public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));
    public static final CooldownTimer contextPrimary = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
    public static final CooldownTimer contextSecondary = new CooldownTimer(
        DurationKt.toDuration(1800, DurationUnit.MILLISECONDS)
    );

    @Override
    public void startTask(Object obj, Object obj2) {
        this.executeNativeUnit((Unit) obj, (HeatManagementTask.Settings) obj2);
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        if (countPrimary != -1) {
            HotbarSlotStack.INSTANCE.processCount(countPrimary, "heatmanagement-waterbottle");
        }
        this.setRunning(false);
        settings = null;
        currentBuyOption = HeatManagementTask.BuyOption.BUY;
        enabled = false;
        tickCounter = 0;
        countPrimary = -1;
        enabledPrimary = false;
        super.stopTask();
    }

    public void executeNativeUnit(Unit unit, HeatManagementTask.Settings taskSettings) {
        if (SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) == 0) {
            this.failHeatManagement("No Abiphone in inventory!");
            return;
        }
        settings = taskSettings;
        this.setRunning(true);
        currentBuyOption = HeatManagementTask.BuyOption.BUY;
        tickCounter = 0;
        countPrimary = -1;
        enabledPrimary = false;
        NebulaChatLogger.processText("Heat Management", "Heat at " + this.getCountPrimary() + "%. Cooling down...");
        NebulaChatLogger.valueWithDefaults("/call alchemist", false, 2, null);
        enabled = true;
        contextPrimary.reset();
    }

    public final boolean canHandleCount(int heatThreshold) {
        if (this.isRunning()) {
            return false;
        }
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS
            && this.getCountPrimary() >= heatThreshold;
    }

    public final int getCountPrimary() {
        List<String> tabLines = TabListStateTracker.INSTANCE.getSecondaryItems();
        if (items == tabLines) {
            return count;
        }
        items = tabLines;
        count = -1;
        for (String line : tabLines) {
            Integer parsedHeat = parseHeatFromTabLine(line);
            if (parsedHeat != null) {
                count = parsedHeat;
                break;
            }
        }
        return count;
    }

    public static final Unit runCallback() {
        context.reset();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning()) {
            return;
        }
        switch (currentBuyOption) {
            case BUY -> this.tickBuyPhase();
            case DRINK -> this.tickDrinkPhase();
            case SELL -> this.tickSellPhase();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!this.isRunning()) {
            return;
        }
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (message.contains("You have not added this Contact to your Abiphone!")) {
            this.failHeatManagement("Alchemist not in Abiphone contacts!");
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (!this.isRunning() || !enabled) {
            return;
        }
        String openedTitle = NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText());
        if (currentBuyOption == HeatManagementTask.BuyOption.SELL && !openedTitle.contains("Trades")) {
            this.failHeatManagement("Wrong GUI opened.");
            return;
        }
        enabled = false;
        context.reset();
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        if (!this.isRunning() || enabled || inventoryClosed.isReopenSameInv()) {
            return;
        }
        switch (currentBuyOption) {
            case BUY -> {
                if (tickCounter < settings.getBottleCount()) {
                    this.failHeatManagement("GUI closed unexpectedly.");
                }
            }
            case DRINK -> {
            }
            case SELL -> this.failHeatManagement("Trades GUI closed unexpectedly.");
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Subscribe(priority = 100)
    public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
        if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
            this.stopIfRunning();
        }
    }

    private static Integer parseHeatFromTabLine(String rawLine) {
        String cleaned = StringsKt.trim(NebulaRuntime.parseTextPrimary(NebulaRuntime.parseTextSecondary(rawLine))).toString();
        MatchResult match = KotlinStringUtils.regexFind(HEAT_PATTERN, cleaned);
        if (match == null) {
            return null;
        }
        return StringsKt.toIntOrNull(match.getGroupValues().get(1));
    }

    private void tickBuyPhase() {
        if (enabled) {
            if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
                this.failHeatManagement("Alchemist GUI did not open.");
            }
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
            return;
        }
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() == null) {
            return;
        }
        if (tickCounter >= settings.getBottleCount()) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            context.reset();
            currentBuyOption = HeatManagementTask.BuyOption.DRINK;
            return;
        }
        Integer bottleSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[]{"Water Bottle"});
        if (bottleSlot == null) {
            this.failHeatManagement("Water Bottle not found in shop!");
            return;
        }
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, bottleSlot, ClickAction.PRIMARY, null, 4, null);
        tickCounter++;
        context.shiftMarkForward(DurationKt.toDuration(700, DurationUnit.MILLISECONDS));
    }

    private void tickDrinkPhase() {
        if (!CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
            return;
        }
        if (enabledPrimary) {
            this.holdUseKeyToDrink();
            return;
        }
        if (this.isHoldingWaterBottle()) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
            contextSecondary.reset();
            enabledPrimary = true;
            return;
        }
        Integer hotbarBottleSlot = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(new String[]{"Water Bottle"});
        if (hotbarBottleSlot != null) {
            countPrimary = hotbarBottleSlot;
            HotbarSlotStack.INSTANCE.processCount(
                hotbarBottleSlot,
                "heatmanagement-waterbottle",
                (Function0) HeatManagementTask::runCallback
            );
            return;
        }
        Integer inventoryBottleSlot = this.findInventoryWaterBottleSlot();
        if (inventoryBottleSlot != null) {
            this.swapBottleFromInventoryToHotbar(inventoryBottleSlot);
            return;
        }
        this.transitionAfterDrinking();
    }

    private void holdUseKeyToDrink() {
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
        if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            enabledPrimary = false;
            context.reset();
        }
    }

    private boolean isHoldingWaterBottle() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack mainHand = player != null ? player.getMainHandItem() : null;
        return mainHand != null && !mainHand.isEmpty() && mainHand.getHoverName().getString().contains("Water Bottle");
    }

    private void swapBottleFromInventoryToHotbar(int inventorySlot) {
        Screen currentScreen = MinecraftAccessor.getInstance().gui.screen();
        if (currentScreen == null) {
            InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyInventory);
            context.reset();
            return;
        }
        if (currentScreen instanceof InventoryScreen) {
            int targetHotbarSlot = this.findTargetHotbarSwapSlot();
            SkyBlockMenuHelper.INSTANCE.updateCount(inventorySlot, targetHotbarSlot, ContainerInput.SWAP);
        }
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        context.reset();
    }

    private void transitionAfterDrinking() {
        if (countPrimary != -1) {
            HotbarSlotStack.INSTANCE.processCount(countPrimary, "heatmanagement-waterbottle");
            countPrimary = -1;
        }
        if (this.hasGlassBottleInInventory()) {
            currentBuyOption = HeatManagementTask.BuyOption.SELL;
            NebulaChatLogger.valueWithDefaults("/trades", false, 2, null);
            enabled = true;
            contextPrimary.reset();
            return;
        }
        this.completeCooling();
    }

    private boolean hasGlassBottleInInventory() {
        Iterable<ItemStack> fallbackItems = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        if (fallbackItems instanceof Collection<?> collection && collection.isEmpty()) {
            return false;
        }
        for (ItemStack stack : fallbackItems) {
            if (!stack.isEmpty() && stack.getHoverName().getString().contains("Glass Bottle")) {
                return true;
            }
        }
        return false;
    }

    private Integer findInventoryWaterBottleSlot() {
        List<ItemStack> fallbackItems = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        for (int slot = 9; slot < 36; slot++) {
            ItemStack stack = CollectionsKt.getOrNull(fallbackItems, slot);
            if (stack != null && !stack.isEmpty() && stack.getHoverName().getString().contains("Water Bottle")) {
                return slot;
            }
        }
        return null;
    }

    private int findTargetHotbarSwapSlot() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return 7;
        }
        for (int slot = 0; slot < 8; slot++) {
            if (player.getInventory().getItem(slot).isEmpty()) {
                return slot;
            }
        }
        for (int slot = 0; slot < 8; slot++) {
            if (player.getInventory().getItem(slot).getHoverName().getString().contains("Glass Bottle")) {
                return slot;
            }
        }
        return 7;
    }

    private void tickSellPhase() {
        if (enabled) {
            if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
                this.failHeatManagement("Trades GUI did not open.");
            }
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(context, false, 1, null) || !this.isTradesMenuOpen()) {
            return;
        }
        Integer glassBottleSlot = this.findGlassBottleSlotInMenu();
        if (glassBottleSlot == null) {
            this.completeCooling();
            return;
        }
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(glassBottleSlot, ClickAction.PRIMARY, ContainerInput.PICKUP);
        context.shiftMarkForward(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));
    }

    private boolean isTradesMenuOpen() {
        String rawTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (rawTitle == null) {
            return false;
        }
        String parsedTitle = NebulaRuntime.parseTextSecondary(rawTitle);
        return parsedTitle != null && parsedTitle.contains("Trades");
    }

    private Integer findGlassBottleSlotInMenu() {
        for (Object item : SkyBlockMenuHelper.INSTANCE.getItemsAlt()) {
            IndexedValue<?> indexed = (IndexedValue<?>) item;
            ItemStack stack = (ItemStack) indexed.getValue();
            String itemName = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
            if (itemName.contains("Glass Bottle")) {
                return indexed.getIndex();
            }
        }
        return null;
    }

    private void completeCooling() {
        Runnable callback = settings != null ? settings.getOnComplete() : null;
        this.stopTask();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        NebulaChatLogger.processText("Heat Management", "Cooling complete.");
        if (callback != null) {
            callback.run();
        }
    }

    private void failHeatManagement(String reason) {
        this.stopTask();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        NebulaChatLogger.processTextSecondary("Heat Management", reason);
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.ERROR);
        }
    }

    public enum BuyOption {
        BUY,
        DRINK,
        SELL;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class Settings {
        public static final int COUNT = 8;
        public final int heatThreshold;
        public final int bottleCount;
        public final Runnable onComplete;

        public Settings(int heatThreshold, int bottleCount, Runnable onComplete) {
            this.heatThreshold = heatThreshold;
            this.bottleCount = bottleCount;
            this.onComplete = onComplete;
        }

        public Settings(
            int heatThreshold,
            int bottleCount,
            Runnable onComplete,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(heatThreshold, bottleCount, (mask & 4) != 0 ? null : onComplete);
        }

        public Settings(int heatThreshold, int bottleCount) {
            this(heatThreshold, bottleCount, null, 4, null);
        }

        public final int getHeatThreshold() {
            return this.heatThreshold;
        }

        public final int getBottleCount() {
            return this.bottleCount;
        }

        public final Runnable getOnComplete() {
            return this.onComplete;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof HeatManagementTask.Settings that)) {
                return false;
            }
            return this.heatThreshold == that.heatThreshold
                && this.bottleCount == that.bottleCount
                && Objects.equals(this.onComplete, that.onComplete);
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(this.heatThreshold);
            result = result * 31 + Integer.hashCode(this.bottleCount);
            return result * 31 + (this.onComplete == null ? 0 : this.onComplete.hashCode());
        }

        @Override
        public String toString() {
            return "Settings(heatThreshold="
                + this.heatThreshold
                + ", bottleCount="
                + this.bottleCount
                + ", onComplete="
                + this.onComplete
                + ")";
        }
    }
}
