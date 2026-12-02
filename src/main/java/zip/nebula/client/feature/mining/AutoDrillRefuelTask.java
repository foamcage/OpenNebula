package zip.nebula.client.feature.mining;

import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoDrillRefuelTask extends SubTaskBase {
    public static final AutoDrillRefuelTask INSTANCE = new AutoDrillRefuelTask();
    public static final List items = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
    public static AutoDrillRefuelTask.Settings settings;
    public static int count = -1;
    public static String label = "";
    public static boolean enabled;
    public static boolean enabledPrimary;
    public static boolean enabledSecondary;
    public static boolean enabledFallback;
    public static boolean enabledExtra;
    public static volatile boolean enabledAux;
    public static long lastTimestampMs;
    public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(700, DurationUnit.MILLISECONDS));
    public static final CooldownTimer contextPrimary = new CooldownTimer(DurationKt.toDuration(7, DurationUnit.SECONDS));
    public static final String[] labelArray = new String[]{"VOLTA", "OIL_BARREL", "GOBLIN_EGG", "BIOFUEL"};
    public static final Regex MATCH_PATTERN = new Regex(
        "(?:\\b0/\\S+\\s+Drill Fuel\\b|^Your .+ is (?:close to )?empty! Refuel it by talking to a Drill Mechanic!$)"
    );

    @Override
    public List getActiveListeners() {
        return items;
    }

    public final String[] getLabelArray() {
        return labelArray;
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.executeNativeUnit((Unit) obj, (AutoDrillRefuelTask.Settings) obj2);
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            enabledAux = false;
            return;
        }
        this.setRunning(false);
        lastTimestampMs = System.currentTimeMillis();
        settings = null;
        count = -1;
        label = "";
        enabled = false;
        enabledPrimary = false;
        enabledSecondary = false;
        enabledFallback = false;
        enabledExtra = false;
        enabledAux = false;
        super.stopTask();
    }

    public void executeNativeUnit(Unit unit, AutoDrillRefuelTask.Settings taskSettings) {
        String fuelId = taskSettings.getFuelId();
        int fuelCount = this.countAvailableFuel(fuelId);
        if (fuelCount <= 0 && !taskSettings.isAutoBuy()) {
            this.failRefuel("No fuel in inventory!");
            return;
        }
        String drillId = this.resolveInventoryDrillId(taskSettings.getDrillSlot());
        if (drillId.isEmpty()) {
            this.failRefuel("Drill not found in inventory!");
            return;
        }
        settings = taskSettings;
        count = taskSettings.getDrillSlot();
        label = drillId;
        this.setRunning(true);
        NebulaChatLogger.processText("Auto Refuel", "Starting refuel...");
        if (fuelCount <= 0) {
            this.startBazaarFuelPurchase(fuelId);
            return;
        }
        this.openJotraelineAbiphoneCall();
        enabled = false;
        enabledPrimary = true;
        contextPrimary.reset();
    }

    public final boolean canHandleLabel(String str) {
        return MATCH_PATTERN.containsMatchIn(str);
    }

    public final boolean canHandleCount(int thresholdPercent) {
        if (this.isRunning()) {
            return false;
        }
        if (enabledAux) {
            return true;
        }
        long extendedTimestamp = ActionBarStatsParser.INSTANCE.getExtendedTimestamp();
        if (extendedTimestamp <= lastTimestampMs || System.currentTimeMillis() - extendedTimestamp > 3000L) {
            return false;
        }
        int maxFuel = ActionBarStatsParser.INSTANCE.getNormalizedCount();
        if (maxFuel <= 0) {
            return false;
        }
        long currentFuel = ActionBarStatsParser.INSTANCE.getFilteredCount();
        return currentFuel * 100L <= (long) maxFuel * (long) thresholdPercent;
    }

    public static final Unit runCallback() {
        InputController.INSTANCE.rightClick();
        return Unit.INSTANCE;
    }

    @Subscribe(priority = 100)
    public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
        if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
            this.stopIfRunning();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!this.isRunning()) {
            return;
        }
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (message.contains("You have not added this Contact to your Abiphone!")) {
            this.failRefuel("Jotraeline not in Abiphone contacts!");
        }
    }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) {
        if (receive.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            String message = NebulaRuntime.parseTextSecondary(chatPacket.content().getString());
            if (this.canHandleLabel(message)) {
                enabledAux = true;
            }
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning() && enabledPrimary) {
            enabledPrimary = false;
            context.reset();
        }
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        if (this.isRunning() && !enabled && !enabledPrimary && !inventoryClosed.isReopenSameInv()) {
            this.failRefuel("GUI closed unexpectedly.");
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning() || enabled) {
            return;
        }
        if (enabledPrimary) {
            if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
                this.failRefuel("GUI did not open in time.");
            }
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
            return;
        }
        String rawTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (rawTitle == null) {
            return;
        }
        String menuTitle = NebulaRuntime.parseTextSecondary(rawTitle);
        if (menuTitle == null) {
            return;
        }
        if (menuTitle.contains("Abiphone")) {
            this.clickJotraelineContact();
        } else if (menuTitle.contains("Drill Anvil")) {
            this.tickDrillAnvilMenu();
        }
    }

    private int countAvailableFuel(String fuelId) {
        if (!fuelId.isEmpty()) {
            return SkyBlockMenuHelper.INSTANCE.resolveCount(fuelId, true);
        }
        int total = 0;
        for (String candidateFuel : labelArray) {
            total += SkyBlockMenuHelper.INSTANCE.resolveCount(candidateFuel, true);
        }
        return total;
    }

    private String resolveInventoryDrillId(int drillSlot) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack drillStack = player != null ? player.getInventory().getItem(drillSlot) : ItemStack.EMPTY;
        return SkyBlockItemUtils.resolveText(drillStack);
    }

    private void startBazaarFuelPurchase(String fuelId) {
        String bazaarFuelName = switch (fuelId) {
            case "VOLTA" -> "Volta";
            case "GOBLIN_EGG" -> "Goblin Egg";
            case "BIOFUEL" -> "Biofuel";
            default -> "Oil Barrel";
        };
        enabled = true;
        BazaarAutomationManager.INSTANCE.start(
            new BazaarTarget(bazaarFuelName, BazaarOrderSide.BUY, 1),
            new BazaarSettings(
                AutoDrillRefuelTask::onBazaarPurchaseComplete,
                (Function1) reason -> AutoDrillRefuelTask.onBazaarPurchaseFailed((BazaarFailureReason) reason)
            )
        );
    }

    private static void onBazaarPurchaseComplete() {
        INSTANCE.openJotraelineAbiphoneCall();
        enabled = false;
        enabledPrimary = true;
        contextPrimary.reset();
    }

    private static Unit onBazaarPurchaseFailed(BazaarFailureReason reason) {
        INSTANCE.failRefuel("Failed to buy fuel from bazaar!");
        return Unit.INSTANCE;
    }

    private void openJotraelineAbiphoneCall() {
        if (SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            if (SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) == 0) {
                this.failRefuel("No Abiphone in inventory!");
                return;
            }
            NebulaChatLogger.valueWithDefaults("/call jotraeline", false, 2, null);
            return;
        }
        Integer hotbarSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"Abiphone"});
        if (hotbarSlot == null) {
            this.failRefuel("Abiphone not in hotbar!");
            return;
        }
        HotbarSwapManager.invokeWithDefaults(
            HotbarSwapManager.INSTANCE,
            hotbarSlot,
            false,
            (Function0) AutoDrillRefuelTask::runCallback,
            2,
            null
        );
    }

    private void clickJotraelineContact() {
        List<ItemStack> menuItems = SkyBlockMenuHelper.INSTANCE.getItems();
        if (menuItems == null) {
            return;
        }
        int jotraelineSlot = -1;
        for (int index = 0; index < menuItems.size(); index++) {
            String itemName = NebulaRuntime.parseTextSecondary(menuItems.get(index).getHoverName().getString());
            if (itemName.contains("Jotraeline")) {
                jotraelineSlot = index;
                break;
            }
        }
        if (jotraelineSlot == -1) {
            this.failRefuel("Jotraeline not in contacts!");
            return;
        }
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, jotraelineSlot, ClickAction.PRIMARY, null, 4, null);
        context.reset();
        enabledPrimary = true;
        contextPrimary.reset();
    }

    private void tickDrillAnvilMenu() {
        if (enabledFallback) {
            this.placeRefueledDrillBack();
            return;
        }
        if (enabledSecondary) {
            this.verifyDrillReturnedToSlot();
            return;
        }
        this.processAnvilRefuelSteps();
    }

    private void verifyDrillReturnedToSlot() {
        Slot drillSlot = this.findPlayerDrillContainerSlot();
        boolean drillPresent = drillSlot != null
            && drillSlot.hasItem()
            && Objects.equals(SkyBlockItemUtils.resolveText(drillSlot.getItem()), label);
        if (drillPresent) {
            this.completeRefuel();
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack carried = player != null && player.containerMenu != null ? player.containerMenu.getCarried() : null;
        enabledFallback = carried != null && !carried.isEmpty();
    }

    private void processAnvilRefuelSteps() {
        ItemStack drillInput = SkyBlockMenuHelper.INSTANCE.resolveItemStack(29);
        ItemStack fuelInput = SkyBlockMenuHelper.INSTANCE.resolveItemStack(33);
        ItemStack resultSlot = SkyBlockMenuHelper.INSTANCE.resolveItemStack(13);

        if (this.isAnvilErrorBarrier(resultSlot)) {
            this.failRefuel("Refuel failed: " + this.extractAnvilErrorReason(resultSlot));
            return;
        }
        boolean hasResultItem = resultSlot != null
            && !resultSlot.isEmpty()
            && !SkyBlockItemUtils.resolveText(resultSlot).isEmpty();
        if (hasResultItem && enabledExtra) {
            this.pickUpRefueledDrill();
            return;
        }
        boolean drillInserted = drillInput != null
            && !drillInput.isEmpty()
            && !label.isEmpty()
            && Objects.equals(SkyBlockItemUtils.resolveText(drillInput), label);
        if (!drillInserted) {
            this.insertDrillIntoAnvil();
            return;
        }
        String configuredFuelId = settings != null && settings.getFuelId() != null ? settings.getFuelId() : "";
        if (!this.matchesConfiguredFuel(fuelInput, configuredFuelId)) {
            this.insertFuelIntoAnvil();
            return;
        }
        if (!enabledExtra) {
            this.clickAnvilRefuelButton();
        }
    }

    private boolean isAnvilErrorBarrier(ItemStack stack) {
        if (stack == null || !Objects.equals(stack.getItem(), Items.BARRIER)) {
            return false;
        }
        return Objects.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), "Error!");
    }

    private String extractAnvilErrorReason(ItemStack barrierStack) {
        String firstLine = (String) CollectionsKt.firstOrNull(SkyBlockItemUtils.resolveItems(barrierStack));
        if (firstLine == null) {
            return "Unknown error";
        }
        String parsed = NebulaRuntime.parseTextSecondary(firstLine);
        return parsed != null ? parsed : "Unknown error";
    }

    private boolean matchesConfiguredFuel(ItemStack stack, String fuelId) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String itemId = SkyBlockItemUtils.resolveText(stack);
        if (fuelId.isEmpty()) {
            return ArraysKt.contains(labelArray, itemId);
        }
        return Objects.equals(itemId, fuelId);
    }

    private void insertDrillIntoAnvil() {
        if (count < 0) {
            this.failRefuel("Drill not found in inventory!");
            return;
        }
        Slot slot = this.findPlayerDrillContainerSlot();
        if (slot == null) {
            this.failRefuel("Drill not found in inventory!");
            return;
        }
        NebulaChatLogger.logText("Auto Refuel", "Inserting drill (slot " + slot.index + ")");
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(slot.index, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
        context.reset();
    }

    private void insertFuelIntoAnvil() {
        String fuelId = settings.getFuelId();
        IndexedValue<?> matchingSlot = null;
        for (Object item : SkyBlockMenuHelper.INSTANCE.getItemsAlt()) {
            IndexedValue<?> indexed = (IndexedValue<?>) item;
            if (this.matchesConfiguredFuel((ItemStack) indexed.getValue(), fuelId)) {
                matchingSlot = indexed;
                break;
            }
        }
        if (matchingSlot == null) {
            this.failRefuel("Fuel not found in inventory!");
            return;
        }
        int slotIndex = matchingSlot.getIndex();
        NebulaChatLogger.logText("Auto Refuel", "Inserting fuel (slot " + slotIndex + ")");
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(slotIndex, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
        context.reset();
    }

    private void clickAnvilRefuelButton() {
        NebulaChatLogger.logText("Auto Refuel", "Clicking refuel button");
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 22, ClickAction.PRIMARY, null, 4, null);
        context.reset();
        enabledExtra = true;
    }

    private void pickUpRefueledDrill() {
        NebulaChatLogger.logText("Auto Refuel", "Picking up refueled drill");
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 13, ClickAction.PRIMARY, null, 4, null);
        context.reset();
        enabledFallback = true;
    }

    private void placeRefueledDrillBack() {
        Slot slot = this.findPlayerDrillContainerSlot();
        if (slot == null) {
            this.failRefuel("Original drill slot not found!");
            return;
        }
        NebulaChatLogger.logText("Auto Refuel", "Placing drill back (slot " + slot.index + ")");
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, slot.index, ClickAction.PRIMARY, null, 4, null);
        context.reset();
        enabledFallback = false;
        enabledSecondary = true;
    }

    private Slot findPlayerDrillContainerSlot() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        AbstractContainerMenu containerMenu = player.containerMenu;
        if (containerMenu == null) {
            return null;
        }
        NonNullList<Slot> slots = containerMenu.slots;
        if (slots == null) {
            return null;
        }
        for (Slot slot : slots) {
            if (Objects.equals(slot.container, player.getInventory()) && slot.getContainerSlot() == count) {
                return slot;
            }
        }
        return null;
    }

    private void completeRefuel() {
        Runnable callback = settings != null ? settings.getOnComplete() : null;
        this.stopTask();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        NebulaChatLogger.processText("Auto Refuel", "Refuel complete.");
        if (callback != null) {
            callback.run();
        }
    }

    private void failRefuel(String reason) {
        this.stopTask();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        NebulaChatLogger.processTextSecondary("Auto Refuel", reason);
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.ERROR);
        }
    }

    public static final class Settings {
        public static final int COUNT = 8;
        public final String fuelId;
        public final boolean autoBuy;
        public final int drillSlot;
        public final Runnable onComplete;

        public Settings(String fuelId, boolean autoBuy, int drillSlot, Runnable onComplete) {
            this.fuelId = fuelId;
            this.autoBuy = autoBuy;
            this.drillSlot = drillSlot;
            this.onComplete = onComplete;
        }

        public Settings(
            String fuelId,
            boolean autoBuy,
            int drillSlot,
            Runnable onComplete,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(fuelId, autoBuy, drillSlot, (mask & 8) != 0 ? null : onComplete);
        }

        public Settings(String fuelId, boolean autoBuy, int drillSlot) {
            this(fuelId, autoBuy, drillSlot, null, 8, null);
        }

        public final String getFuelId() {
            return this.fuelId;
        }

        public final boolean isAutoBuy() {
            return this.autoBuy;
        }

        public final int getDrillSlot() {
            return this.drillSlot;
        }

        public final Runnable getOnComplete() {
            return this.onComplete;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof AutoDrillRefuelTask.Settings that)) {
                return false;
            }
            return Objects.equals(this.fuelId, that.fuelId)
                && this.autoBuy == that.autoBuy
                && this.drillSlot == that.drillSlot
                && Objects.equals(this.onComplete, that.onComplete);
        }

        @Override
        public int hashCode() {
            int result = this.fuelId.hashCode();
            result = result * 31 + Boolean.hashCode(this.autoBuy);
            result = result * 31 + Integer.hashCode(this.drillSlot);
            return result * 31 + (this.onComplete == null ? 0 : this.onComplete.hashCode());
        }

        @Override
        public String toString() {
            return "Settings(fuelId="
                + this.fuelId
                + ", autoBuy="
                + this.autoBuy
                + ", drillSlot="
                + this.drillSlot
                + ", onComplete="
                + this.onComplete
                + ")";
        }
    }
}
