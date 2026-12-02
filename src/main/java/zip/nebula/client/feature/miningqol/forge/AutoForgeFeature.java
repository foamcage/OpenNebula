package zip.nebula.client.feature.miningqol.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoForgeFeature implements FeatureBase {

    public static final AutoForgeFeature INSTANCE = new AutoForgeFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[] {
        new PropertyReference1Impl(AutoForgeFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(AutoForgeFeature.class, "setup", "getSetup()Lzip/nebula/client/feature/mining/ForgeSetup;", 0),
        new PropertyReference1Impl(AutoForgeFeature.class, "buyMissing", "getBuyMissing()Z", 0)
    };

    public static final long SESSION_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);
    public static final long ACTIVE_SESSION_DURATION = DurationKt.toDuration(3, DurationUnit.MINUTES);
    public static final long CURRENT_SESSION_DURATION = DurationKt.toDuration(15, DurationUnit.MINUTES);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(8, DurationUnit.SECONDS);
    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
    public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);

    public static final Regex DURATION_SECONDS_REGEX = new Regex("^Moved ([\\d,]+) (.+) from your Sacks to your inventory\\.$");
    public static final Regex MATCH_REGEX = new Regex("^You have no (.+) in your Sacks!$");
    public static final Regex ACTIVE_DURATION_SECONDS_REGEX = new Regex("(\\d+)([dhms])");
    public static final Regex NUMERIC_REGEX = new Regex("^(\\d)\\) .+: Ready!$");
    public static final Regex FRACTION_REGEX = new Regex("^\\(\\d+/\\d+\\) ");

    public static final Set<SkyBlockProfileTracker.Stage> TRACKED_SET;
    public static final String LABEL = "Fred isn't in your Abiphone contacts, add him to use Auto Forge.";
    public static final Map<String, String> ENTRIES_BY_KEY;
    public static final Map<Integer, RecipeProfitEntry> ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final Set<String> ACTIVE_TRACKED_SET = new LinkedHashSet<>();

    public static final SettingCategory autoForgeCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        MiningQolModule.INSTANCE.getConfigManager(),
        "Auto Forge",
        null,
        2,
        null
    );

    public static final Role role = Role.Beta;

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Enable Auto Forge",
        "Claims finished forge items and starts new ones over the Abiphone while a macro runs.",
        null,
        boolVal -> handleDisabled((Boolean) boolVal),
        8,
        null
    );

    public static final ItemFilterSetting setupSetting = FeatureBase.forgeSetupSettingWithDefaults(
        INSTANCE,
        new ForgeSetup(false, null, null, 7, null),
        "Forge Slots",
        "What each forge slot makes.",
        null,
        forgeSetup -> handleForgeSetup((ForgeSetup) forgeSetup),
        8,
        null
    );

    public static final ToggleSetting buyMissingSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Buy Missing Materials",
        "Buys what a slot is short of on the Bazaar when it costs less than the item is worth, then starts it in a second call. Needs a Booster Cookie.",
        null,
        null,
        24,
        null
    );

    public static boolean active;
    public static ForgeState forgeState = ForgeState.CALLING;
    public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(20, DurationUnit.SECONDS));
    public static long lastTimestamp = KotlinStdlib.monotonicMarkNow();
    public static ValueTimeMark valueTimeMark;
    public static int counter;
    public static int activeCounter;
    public static boolean currentActive;
    public static MacroBase statusTracker;
    public static ScreenSyncTracker.NamedEntry ingredientQuote;
    public static String label = "";
    public static int currentCounter;
    public static int primaryCounter;
    public static ForgeRecipe forgeRecipe;
    public static final List<Pair<Integer, ForgeRecipe>> ITEMS = new ArrayList<>();
    public static final List<Pair<Integer, RecipeProfitEntry>> ACTIVE_ITEMS = new ArrayList<>();
    public static boolean primaryActive;
    public static final ArrayDeque<RecipeCraftPlan> queue = new ArrayDeque<>();
    public static RecipeCraftPlan recipeCraftPlan;
    public static final List<Integer> CURRENT_ITEMS = new ArrayList<>();
    public static final Map<String, Integer> CURRENT_ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static double threshold;
    public static boolean secondaryActive;
    public static int secondaryCounter;
    public static BazaarTarget bazaarTarget;
    public static Function0<Unit> actionCallback;
    public static Long timestamp;
    public static boolean cachedActive;
    public static String activeLabel;
    public static long activeLastTimestamp;
    public static long currentLastTimestamp;
    public static Pair<Long, String> pairValue;
    public static String currentLabel;

    static {
        TRACKED_SET = SetsKt.setOf(
            SkyBlockProfileTracker.Stage.THE_RIFT,
            SkyBlockProfileTracker.Stage.DUNGEON,
            SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW
        );
        ENTRIES_BY_KEY = MapsKt.mapOf(
            TuplesKt.to("You must have an Abiphone in your inventory to use this command!", "Auto Forge needs an Abiphone in your inventory."),
            TuplesKt.to("You have not added this Contact to your Abiphone!", LABEL),
            TuplesKt.to("Unknown Abiphone Contact!", LABEL)
        );
    }

    @Override
    public SettingCategory getSettingCategory() {
        return autoForgeCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    public final boolean isActive() {
        return active;
    }

    public final void updateAutoForgeNow() {
        if (active) {
            NebulaChatLogger.processText("Auto Forge", "Already checking the forge.");
            return;
        }
        cachedActive = true;
        activeLabel = null;
        currentLabel = null;
        ACTIVE_TRACKED_SET.clear();
        ACTIVE_ENTRIES_BY_KEY.clear();
        NebulaChatLogger.logText("Auto Forge", "Check forced by command");
        NebulaChatLogger.processText("Auto Forge", "Checking the forge.");
    }

    public static final Unit handleForgeSetup(ForgeSetup forgeSetup) {
        ACTIVE_ENTRIES_BY_KEY.clear();
        return Unit.INSTANCE;
    }

    public static final Unit handleDisabled(boolean enabled) {
        activeLabel = null;
        if (!enabled) {
            INSTANCE.resetActiveSession("disabled", true);
        }
        return Unit.INSTANCE;
    }

    public static final boolean canMissingMaterials(Pair<?, ?> pair) {
        RecipeProfitEntry entry = (RecipeProfitEntry) pair.getSecond();
        return Objects.equals(entry.getLabel(), "missing materials");
    }

    boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    ForgeSetup getSetup() {
        return (ForgeSetup) setupSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    boolean getBuyMissing() {
        return (Boolean) buyMissingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (active) {
            tickActiveSession();
            return;
        }
        if (!getEnabled() && !cachedActive) {
            return;
        }
        if (!cachedActive && AutoForgeReadinessChecker.computeNextCheckMs(this) > System.currentTimeMillis()) {
            return;
        }
        String waitReason = AutoForgeReadinessChecker.evaluateWaitReason();
        if (waitReason == null) {
            beginAutoForgeSession();
            return;
        }
        if (!Objects.equals(waitReason, currentLabel)) {
            currentLabel = waitReason;
            NebulaChatLogger.logText("Auto Forge", "Due, waiting: " + waitReason);
        }
        if (cachedActive || Objects.equals(waitReason, "no Cookie Buff") || Objects.equals(waitReason, "no Abiphone in the inventory")) {
            recordOnceNotification("wait/" + waitReason, "Waiting: " + waitReason + ".");
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
        if (!active) {
            handleLateForgeOpenWhenInactive(inventory);
            return;
        }
        if (forgeState == ForgeState.CALLING || forgeState == ForgeState.REDIAL) {
            if (Objects.equals(inventory.getText(), "The Forge")) {
                long elapsed = KotlinStdlib.valueTimeMarkElapsedNow(KotlinStdlib.valueTimeMarkUnbox(valueTimeMark));
                NebulaChatLogger.logText("Auto Forge", "Call " + counter + " answered after " + formatSecondsTenths(elapsed));
                valueTimeMark = null;
                AutoForgeMenuController.readAndRecordForgeState(this, inventory, "answered call");
                ingredientQuote = inventory;
                currentCounter = 0;
                transitionState(ForgeState.MENU);
            }
            return;
        }
        if (forgeState == ForgeState.CLAIMING) {
            if (Objects.equals(inventory.getText(), "The Forge")) {
                ingredientQuote = inventory;
                AutoForgeMenuController.verifySlotClaimed(this);
            }
            return;
        }
        if (forgeState == ForgeState.MENU || forgeState == ForgeState.CONFIRMED || forgeState == ForgeState.BACKING) {
            ingredientQuote = inventory;
            transitionState(forgeState);
        }
    }

    private void handleLateForgeOpenWhenInactive(ScreenSyncTracker.NamedEntry inventory) {
        if (!Objects.equals(inventory.getText(), "The Forge") || valueTimeMark == null) {
            return;
        }
        long elapsed = KotlinStdlib.valueTimeMarkElapsedNow(KotlinStdlib.valueTimeMarkUnbox(valueTimeMark));
        long maxLateWindow = KotlinReflectBridge.Duration_times_UwyO8pc_2(TIMEOUT_DURATION, 2);
        if (KotlinStdlib.durationCompare(elapsed, maxLateWindow) < 0) {
            AutoForgeMenuController.readAndRecordForgeState(this, inventory, "late answer to a stopped call");
            valueTimeMark = null;
            ingredientQuote = inventory;
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
        if (active && forgeState == ForgeState.CLAIMING && inventoryUpdated.getInventory() == ingredientQuote) {
            AutoForgeMenuController.verifySlotClaimed(this);
        }
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        ScreenSyncTracker.NamedEntry oldInventory = inventoryClosed.getOldInventory();
        if (oldInventory == ingredientQuote) {
            ingredientQuote = null;
            label = oldInventory.getText() + " to reopen";
        } else if (!active && Objects.equals(oldInventory.getText(), "The Forge")) {
            AutoForgeMenuController.readAndRecordForgeState(this, oldInventory, "closed by the player");
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!active) {
            return;
        }
        String rawText = receive.getMessage().getString();
        String stripped = NebulaRuntime.parseTextSecondary(rawText);
        switch (forgeState) {
            case CALLING -> handleCallingChatMessage(rawText, stripped);
            case SACKS -> AutoForgeBazaarBuyer.handleSacksChatMessage(this, stripped);
            case BAZAAR -> handleBazaarChatMessage(stripped);
            case CLAIMING -> {
                if (Objects.equals(stripped, "Your inventory is full!")) {
                    AutoForgeMenuController.stopClaimingFullInventory(this, "inventory full while claiming slot " + (primaryCounter + 1));
                    transitionState(ForgeState.MENU);
                }
            }
            default -> {
            }
        }
    }

    private void handleCallingChatMessage(String rawText, String stripped) {
        String contactError = ENTRIES_BY_KEY.get(stripped);
        if (contactError != null) {
            activeLabel = contactError;
            NebulaChatLogger.processTextSecondary("Auto Forge", contactError);
            finishAfterMenuStep("stopped by \"" + stripped + "\"");
        } else if (stripped.startsWith("[NPC] Fred: \u2706 ") && rawText.contains("\u00a7k")) {
            handleUnansweredCall("scrambled answer after " + formatSecondsTenths(cooldownTimer.getElapsedDuration()));
        }
    }

    private void handleBazaarChatMessage(String stripped) {
        if (bazaarTarget == null) {
            return;
        }
        Triple<?, ?, ?> purchaseInfo = MineshaftStateTracker.INSTANCE.parseTextExtra(stripped);
        if (purchaseInfo != null) {
            timestamp = (Long) purchaseInfo.getThird();
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        activeTimeoutTimer.reset();
        ingredientQuote = null;
        resetActiveSession("world changed", false);
    }

    @Subscribe
    public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getPreviousReason() == MacroInterruptType.AUTO_FORGE) {
            resetActiveSession("pause interrupted by " + pauseChanged.getNewReason().name(), true);
        }
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (stopped.getMacro() == statusTracker) {
            statusTracker = null;
            resetActiveSession(stopped.getMacro().getMacroName() + " stopped", true);
        }
    }

    @Subscribe
    public final void onResumed(MacroLifecycleEvent.Resumed resumed) {
        activeLabel = null;
        ACTIVE_TRACKED_SET.clear();
    }

    private void beginAutoForgeSession() {
        active = true;
        cachedActive = false;
        currentLabel = null;
        counter = 0;
        activeCounter = 0;
        currentActive = false;
        ITEMS.clear();
        ACTIVE_ITEMS.clear();
        primaryActive = false;
        if (getBuyMissing()) {
            SkyBlockItemApiClient.INSTANCE.updateActiveSecondary();
            BazaarPriceService.INSTANCE.updateEntry();
        }
        lastTimestamp = KotlinStdlib.monotonicMarkNow();
        activeLastTimestamp = System.currentTimeMillis();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        statusTracker = activeMacro;
        if (activeMacro != null) {
            activeMacro.pause(MacroInterruptType.AUTO_FORGE);
        }
        String startNote = activeMacro == null ? "Starting without a macro" : "Starting, paused " + activeMacro.getMacroName();
        NebulaChatLogger.logText("Auto Forge", startNote);
        callForgeOverAbiphone();
    }

    private void tickActiveSession() {
        long elapsedDuration = cooldownTimer.getElapsedDuration();
        switch (forgeState) {
            case CALLING -> {
                if (KotlinStdlib.durationCompare(elapsedDuration, TIMEOUT_DURATION) > 0) {
                    handleUnansweredCall("no menu after " + formatSecondsTenths(elapsedDuration));
                }
            }
            case REDIAL -> {
                if (KotlinStdlib.durationCompare(elapsedDuration, DurationKt.toDuration(1, DurationUnit.SECONDS)) > 0) {
                    callForgeOverAbiphone();
                }
            }
            case SACKS -> AutoForgeBazaarBuyer.tickSacksPhase(this, recipeCraftPlan, elapsedDuration);
            case BAZAAR -> AutoForgeBazaarBuyer.tickBazaarPhase(this, recipeCraftPlan, elapsedDuration);
            default -> tickMenuSession(elapsedDuration);
        }
    }

    private void tickMenuSession(long elapsedDuration) {
        if (MinecraftAccessor.getPlayer().containerMenu == MinecraftAccessor.getPlayer().inventoryMenu) {
            String confirmNote = forgeState == ForgeState.CONFIRMED
                ? " after confirming slot " + (primaryCounter + 1) + ", the next call reads it"
                : "";
            finishAfterMenuStep(AutoForgeReadinessChecker.formatSessionSummary() + ", the menu closed" + confirmNote);
            return;
        }
        if (forgeState == ForgeState.CLAIMING) {
            if (KotlinStdlib.durationCompare(elapsedDuration, ACTIVE_TIMEOUT_DURATION) > 0) {
                handleTextNow("claim of slot " + (primaryCounter + 1) + " not confirmed after " + formatSecondsTenths(elapsedDuration));
            }
            return;
        }
        if (ingredientQuote == null) {
            if (KotlinStdlib.durationCompare(elapsedDuration, ACTIVE_TIMEOUT_DURATION) > 0) {
                handleTextNow("timed out after " + formatSecondsTenths(elapsedDuration) + " waiting for " + label);
            }
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            AutoForgeMenuController.tickMenuNavigation(this);
        }
    }

    void callForgeOverAbiphone() {
        counter++;
        valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        NebulaChatLogger.valueWithDefaults("/call forge", false, 2, null);
        transitionState(ForgeState.CALLING);
    }

    private void handleUnansweredCall(String reason) {
        NebulaChatLogger.logText("Auto Forge", "Call " + counter + " not answered: " + reason);
        if (counter < 5) {
            transitionState(ForgeState.REDIAL);
            return;
        }
        currentLastTimestamp = System.currentTimeMillis() + KotlinStdlib.durationInWholeMillis(ACTIVE_SESSION_DURATION);
        String backoffText = KotlinStdlib.durationToString(ACTIVE_SESSION_DURATION);
        finishAfterMenuStep("gave up after " + counter + " unanswered calls, next try in at least " + backoffText);
    }

    void handleTextNow(String detail) {
        if (detail == null && getBuyMissing() && !primaryActive && AutoForgeBazaarBuyer.hasMissingMaterialSkips()) {
            AutoForgeBazaarBuyer.startMissingMaterialPurchaseFlow(this);
            return;
        }
        List<String> parts = CollectionsKt.listOfNotNull(AutoForgeReadinessChecker.formatSessionSummary(), detail);
        AutoForgeTasks.handleTextAlt(this, KotlinStringUtils.joinToString(parts, ", "), true);
    }

    void finishAfterMenuStep(String summary) {
        AutoForgeTasks.handleTextAlt(this, summary, false);
    }

    void resetActiveSession(String reason, boolean closeIfOpen) {
        if (active) {
            boolean shouldClose = closeIfOpen && forgeState != ForgeState.CALLING && forgeState != ForgeState.REDIAL;
            AutoForgeTasks.handleTextAlt(this, "reset, " + reason, shouldClose);
        }
    }

    void transitionState(ForgeState nextState) {
        forgeState = nextState;
        cooldownTimer.reset();
        timeoutTimer.reset();
    }

    void stopActiveBazaarTask() {
        if (ownsBazaarTask()) {
            BazaarAutomationManager.INSTANCE.stopTask();
        }
        bazaarTarget = null;
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
    }

    boolean ownsBazaarTask() {
        return BazaarAutomationManager.INSTANCE.isRunning()
            && BazaarAutomationManager.INSTANCE.getActiveTarget() == bazaarTarget;
    }

    boolean hasFreeInventorySlot() {
        return SkyBlockMenuHelper.INSTANCE.getCountSecondary() > 0;
    }

    int getReservedIngredientCount(String itemId) {
        Integer reserved = CURRENT_ENTRIES_BY_KEY.get(itemId);
        return reserved != null ? reserved : 0;
    }

    long getSlotRetryTimestamp(int slotIndex) {
        RecipeProfitEntry skipped = ACTIVE_ENTRIES_BY_KEY.get(slotIndex);
        if (skipped == null) {
            return 0L;
        }
        return skipped.getLastTimestamp() + KotlinStdlib.durationInWholeMillis(CURRENT_SESSION_DURATION);
    }

    ForgeRecipe resolveForgeRecipe(int slotIndex) {
        ForgeSetup setup = getSetup();
        String recipeId = setup.isSameForAll() ? setup.getAll() : (String) setup.getSlots().get(slotIndex);
        return ForgeRecipeCatalog.INSTANCE.resolveForgeRecipe(recipeId);
    }

    void recordOnceNotification(String key, String message) {
        if (ACTIVE_TRACKED_SET.add(key)) {
            NebulaChatLogger.processTextPrimary("Auto Forge", message);
        }
    }

    String formatSelectProcessTitle() {
        return "Select Process (Slot #" + (primaryCounter + 1) + ")";
    }

    String formatTextAlt(long duration) {
        return KotlinStdlib.durationToString(DurationKt.toDuration(KotlinStdlib.durationInWholeSeconds(duration), DurationUnit.SECONDS));
    }

    String formatSecondsTenths(long duration) {
        return KotlinReflectBridge.Duration_toString_impl_2(duration, DurationUnit.SECONDS, 1);
    }

    public record IngredientQuote(ForgeIngredient forgeIngredient, String label, double threshold, int counter) {

        public IngredientQuote(ForgeIngredient forgeIngredient, String label, double threshold) {
            this(forgeIngredient, label, threshold, 0);
        }

        public IngredientQuote withCounter(int newCounter) {
            return new IngredientQuote(this.forgeIngredient, this.label, this.threshold, newCounter);
        }

        public ForgeIngredient getForgeIngredient() {
            return this.forgeIngredient;
        }

        public String getLabel() {
            return this.label;
        }

        public double getThreshold() {
            return this.threshold;
        }

        public int getCounter() {
            return this.counter;
        }
    }

    public record RecipeProfitEntry(ForgeRecipe forgeRecipe, String label, long lastTimestamp) {

        public ForgeRecipe getForgeRecipe() {
            return this.forgeRecipe;
        }

        public String getLabel() {
            return this.label;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }

    public enum ForgeState {
        CALLING,
        REDIAL,
        MENU,
        CLAIMING,
        CONFIRMED,
        BACKING,
        SACKS,
        BAZAAR;

        public static final EnumEntries<ForgeState> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record RecipeCraftPlan(
        ForgeRecipe forgeRecipe,
        List<Integer> items,
        List<IngredientQuote> activeItems,
        double threshold,
        int counter,
        int activeCounter,
        Pair<String, String> pairValue,
        long lastTimestamp,
        List<String> currentItems
    ) {

        @SuppressWarnings("unchecked")
        public RecipeCraftPlan(ForgeRecipe forgeRecipe, List<?> items, List<IngredientQuote> activeItems, double threshold) {
            this(forgeRecipe, (List<Integer>) items, activeItems, threshold, 0, 0, null, 0L, List.of());
        }

        public RecipeCraftPlan withCounter(int nextCounter) {
            return new RecipeCraftPlan(
                this.forgeRecipe,
                this.items,
                this.activeItems,
                this.threshold,
                nextCounter,
                this.activeCounter,
                this.pairValue,
                this.lastTimestamp,
                this.currentItems
            );
        }

        public RecipeCraftPlan withBazaarSelection(
            List<IngredientQuote> sizedQuotes,
            int selectedSlotCount,
            Pair<String, String> partialRefusal
        ) {
            return new RecipeCraftPlan(
                this.forgeRecipe,
                this.items,
                sizedQuotes,
                this.threshold,
                0,
                selectedSlotCount,
                partialRefusal,
                this.lastTimestamp,
                this.currentItems
            );
        }

        public RecipeCraftPlan afterPurchase(long paidCoins, String purchasedEntry) {
            List<String> nextBought = new ArrayList<>(this.currentItems.size() + 1);
            nextBought.addAll(this.currentItems);
            nextBought.add(purchasedEntry);
            return new RecipeCraftPlan(
                this.forgeRecipe,
                this.items,
                this.activeItems,
                this.threshold,
                this.counter + 1,
                this.activeCounter,
                this.pairValue,
                this.lastTimestamp + paidCoins,
                List.copyOf(nextBought)
            );
        }

        public ForgeRecipe getForgeRecipe() {
            return this.forgeRecipe;
        }

        public List<Integer> getItems() {
            return this.items;
        }

        public List<IngredientQuote> getActiveItems() {
            return this.activeItems;
        }

        public double getThreshold() {
            return this.threshold;
        }

        public int getCounter() {
            return this.counter;
        }

        public int getActiveCounter() {
            return this.activeCounter;
        }

        public Pair<String, String> getPairValue() {
            return this.pairValue;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public List<String> getCurrentItems() {
            return this.currentItems;
        }
    }
}
