package zip.nebula.client.feature.mining;

import java.util.Map;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.hotm.HotmPerkAction;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderBalances;
import zip.nebula.client.feature.mining.hotm.HotmSnapshot;
import zip.nebula.client.feature.mining.hotm.upgrader.HotmPageScanner;
import zip.nebula.client.feature.mining.hotm.upgrader.HotmUpgradeStepHandler;
import zip.nebula.client.feature.mining.powder.PowderSessionTracker;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoHotmUpgrader extends SubTaskBase {
    public static final AutoHotmUpgrader INSTANCE = new AutoHotmUpgrader();
    public static final CooldownTimer timeoutDuration = new CooldownTimer(
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(150, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer primaryTimeoutDuration = new CooldownTimer(
        DurationKt.toDuration(12, DurationUnit.SECONDS),
        DurationKt.toDuration(1, DurationUnit.SECONDS),
        DurationKt.toDuration(3, DurationUnit.SECONDS),
        null
    );
    public static final CooldownTimer secondaryTimeoutDuration = new CooldownTimer(
        DurationKt.toDuration(5, DurationUnit.SECONDS)
    );
    public static final CooldownTimer alternateTimeoutDuration = new CooldownTimer(
        DurationKt.toDuration(10, DurationUnit.SECONDS)
    );
    public static AutoHotmUpgrader.Mode nestedState = AutoHotmUpgrader.Mode.OPEN_MENU;
    public static AutoHotmUpgrader.ActionEntry primaryNestedState;
    public static AutoHotmUpgrader.PageView secondaryNestedState;
    public static HotmSnapshot clientClass = new HotmSnapshot(0, 0, null, null, null, null, false, false, null, 511, null);
    public static boolean enabled;
    public static final Set<HotmPerkId> itemSet = SetsKt.setOf(
        HotmPerkId.CORE_OF_THE_MOUNTAIN,
        HotmPerkId.MINING_SPEED,
        HotmPerkId.EFFICIENT_MINER,
        HotmPerkId.SPEEDY_MINEMAN
    );

    @Override
    public void startTask(Object obj, Object obj2) {
        this.beginHotmUpgradeSession((HotmPlan) obj, (Function0) obj2);
    }

    @Override
    public void stopTask() {
        boolean shouldCloseMenu = this.isActiveHotmMenuOpen();
        primaryNestedState = null;
        this.setRunning(false);
        nestedState = AutoHotmUpgrader.Mode.OPEN_MENU;
        secondaryNestedState = null;
        if (shouldCloseMenu) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        super.stopTask();
    }

    public final void processTargetSecondary() {
        this.stopTask();
        enabled = false;
    }

    public final boolean isUnknown(HotmPlan hotmPlan, int minUpgrades) {
        if (this.isRunning() || enabled) {
            return false;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(alternateTimeoutDuration, false, 1, null)) {
            return false;
        }
        HotmPlan normalizedPlan = hotmPlan.getHotmPlan();
        HotmPowderBalances balances = this.resolvePowderBalances(normalizedPlan);
        if (balances == null) {
            return true;
        }
        return HotmUpgradeExecutor.INSTANCE.executeHotmUpgradeBatch(normalizedPlan, clientClass, balances, minUpgrades);
    }

    public void beginHotmUpgradeSession(HotmPlan hotmPlan, Function0 action) {
        if (this.isRunning() || enabled || !CooldownTimer.hasElapsedWithDefaults(alternateTimeoutDuration, false, 1, null)) {
            action.invoke();
            return;
        }
        HotmPlan normalizedPlan = hotmPlan.getHotmPlan();
        HotmPowderBalances balances = this.resolvePowderBalances(normalizedPlan);
        if (balances == null) {
            this.disableSessionWithCallback(
                "Powder balances are unknown. Enable the Powder widget in Player List Info.",
                action
            );
            return;
        }
        if (!HotmUpgradeExecutor.invokeWithDefaults(HotmUpgradeExecutor.INSTANCE, normalizedPlan, clientClass, balances, 0, 8, null)) {
            action.invoke();
            return;
        }
        primaryNestedState = new AutoHotmUpgrader.ActionEntry(normalizedPlan, action, balances, null, null, null, false, 120, null);
        this.setRunning(true);
        nestedState = AutoHotmUpgrader.Mode.OPEN_MENU;
        secondaryNestedState = null;
        timeoutDuration.reset();
        secondaryTimeoutDuration.reset();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning() || nestedState == AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutDuration, false, 1, null)) {
            this.failSession("Timed out while reading the HOTM menu.");
            return;
        }
        if (!this.isStepReadyToAdvance()) {
            return;
        }
        this.dispatchCurrentMode();
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        this.handleHotmInventory(inventoryOpened.getInventory());
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
        this.handleHotmInventory(inventoryUpdated.getInventory());
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        if (!HotmPageScanner.isHotmTitle(inventoryClosed.getOldInventory().getText())) {
            return;
        }
        secondaryNestedState = null;
        if (this.isRunning()
            && !inventoryClosed.isReopenSameInv()
            && nestedState != AutoHotmUpgrader.Mode.OPEN_MENU
            && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
            this.failSession("The HOTM menu closed before the upgrade pass finished.");
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        Integer parsedTier = HotmMenuParser.INSTANCE.parseText(message);
        if (parsedTier != null) {
            clientClass = HotmSnapshot.copyWithDefaults(
                clientClass.clearScannedTiers(),
                parsedTier,
                0,
                null,
                null,
                null,
                null,
                true,
                false,
                null,
                446,
                null
            );
        }
        if (!this.isRunning() || nestedState == AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
            return;
        }
        if (HotmMenuParser.INSTANCE.canHandleLabel(message)) {
            nestedState = AutoHotmUpgrader.Mode.THROTTLED;
            primaryTimeoutDuration.reset();
            secondaryTimeoutDuration.reset();
            secondaryTimeoutDuration.shiftMarkForward(primaryTimeoutDuration.getEffectiveDuration());
            return;
        }
        if (StringsKt.startsWith(message, "Unknown command", true)
            || StringsKt.startsWith(message, "Unknown or incomplete command", true)) {
            this.failSession("The server rejected /hotm.");
        }
    }

    public static void invokeWithDefaults(AutoHotmUpgrader autoHotmUpgrader, boolean flag, int mask, Object obj) {
        boolean afterThrottle = (mask & 1) == 0 && flag;
        HotmUpgradeStepHandler.verifyPendingAction(autoHotmUpgrader, afterThrottle);
    }

    public static void invokeWithDefaults(
        AutoHotmUpgrader autoHotmUpgrader,
        AutoHotmUpgrader.ActionEntry actionEntry,
        boolean flag,
        int mask,
        Object obj
    ) {
        boolean closeMenu = (mask & 2) == 0 && flag;
        autoHotmUpgrader.completeSession(actionEntry, closeMenu);
    }

    public static final void processTarget(AutoHotmUpgrader.ActionEntry actionEntry) {
        invokeWithDefaults(INSTANCE, actionEntry, false, 2, null);
    }

    public final void failSession(String reason) {
        if (!this.isRunning()) {
            return;
        }
        enabled = true;
        NebulaChatLogger.processTextPrimary(
            "Auto HOTM Upgrader",
            reason + " Auto HOTM has been disabled for this macro session; mining will continue."
        );
        this.finishUpgradePass();
    }

    public final void markActionVerified() {
        if (primaryNestedState != null) {
            primaryNestedState = primaryNestedState.withClientInterface(null);
        }
        nestedState = AutoHotmUpgrader.Mode.READY;
        secondaryTimeoutDuration.reset();
    }

    public final void finishUpgradePass() {
        if (primaryNestedState == null) {
            return;
        }
        boolean shouldCloseMenu = this.isActiveHotmMenuOpen();
        AutoHotmUpgrader.ActionEntry completedEntry = primaryNestedState
            .withClientInterface(null)
            .withIndex(null)
            .withPrimaryIndex(null);
        primaryNestedState = completedEntry;
        secondaryNestedState = null;

        if (!completedEntry.isEnabled()) {
            this.completeSession(completedEntry, shouldCloseMenu);
            return;
        }
        nestedState = AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS;
        if (shouldCloseMenu) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        MiningStatsFetcher.INSTANCE.applyTaskPrimary(() -> AutoHotmUpgrader.processTarget(completedEntry));
    }

    private boolean isStepReadyToAdvance() {
        if (nestedState == AutoHotmUpgrader.Mode.THROTTLED) {
            return CooldownTimer.hasElapsedWithDefaults(primaryTimeoutDuration, false, 1, null);
        }
        return timeoutDuration.hasElapsed(true);
    }

    private void dispatchCurrentMode() {
        switch (nestedState) {
            case OPEN_MENU -> this.tryOpenHotmMenu();
            case WAITING_FOR_PAGE -> this.handleWaitingForPage();
            case READY -> HotmUpgradeStepHandler.handleReadyTick(this);
            case WAITING_FOR_UPDATE -> HotmUpgradeStepHandler.verifyPendingAction(this, false);
            case THROTTLED -> this.handleThrottledRefresh();
            case REFRESHING_PAGE -> this.handleRefreshingPage();
            case RETURNING_AFTER_THROTTLE -> this.handleReturningAfterThrottle();
            case REFRESHING_MINING_STATS -> {
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tryOpenHotmMenu() {
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            || !SkyBlockProfileTracker.INSTANCE.isAltActive()
            || !SkyBlockProfileTracker.INSTANCE.isFallbackActive()
            || MinecraftAccessor.getInstance().gui.screen() != null) {
            return;
        }
        nestedState = AutoHotmUpgrader.Mode.WAITING_FOR_PAGE;
        secondaryNestedState = null;
        secondaryTimeoutDuration.reset();
        NebulaChatLogger.valueWithDefaults("/hotm", false, 2, null);
    }

    private void handleWaitingForPage() {
        AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
        if (actionEntry == null) {
            this.stopTask();
            return;
        }
        AutoHotmUpgrader.PageView pageView = secondaryNestedState;
        if (pageView == null) {
            return;
        }
        Integer desiredTier = actionEntry.getIndex();
        if (desiredTier != null && !HotmUpgradeStepHandler.isTierInRange(desiredTier, pageView.getTiers())) {
            HotmUpgradeStepHandler.navigateToTier(this, desiredTier, AutoHotmUpgrader.Mode.WAITING_FOR_PAGE, pageView);
            return;
        }
        primaryNestedState = actionEntry.withIndex(null);
        nestedState = AutoHotmUpgrader.Mode.READY;
        secondaryTimeoutDuration.reset();
    }

    private void handleThrottledRefresh() {
        AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
        if (actionEntry == null) {
            this.stopTask();
            return;
        }
        AutoHotmUpgrader.PageView pageView = secondaryNestedState != null
            ? secondaryNestedState
            : HotmPageScanner.resolveCurrentMenuPage();
        if (pageView == null) {
            return;
        }
        int bounceTier;
        if (pageView.canScrollUp()) {
            primaryNestedState = actionEntry.withPrimaryIndex(pageView.getTiers().getFirst());
            bounceTier = pageView.getTiers().getLast() + 1;
        } else if (pageView.canScrollDown()) {
            primaryNestedState = actionEntry.withPrimaryIndex(pageView.getTiers().getLast());
            bounceTier = pageView.getTiers().getFirst() - 1;
        } else {
            this.failSession("The HOTM page cannot be refreshed after throttling.");
            return;
        }
        HotmUpgradeStepHandler.navigateToTier(this, bounceTier, AutoHotmUpgrader.Mode.REFRESHING_PAGE, pageView);
    }

    private void handleRefreshingPage() {
        if (primaryNestedState == null) {
            this.stopTask();
            return;
        }
        AutoHotmUpgrader.PageView pageView = this.consumeArrivedTargetPage();
        if (pageView == null) {
            return;
        }
        Integer returnTier = primaryNestedState.getPrimaryIndex();
        if (returnTier == null) {
            this.failSession("Lost the HOTM throttle refresh state.");
            return;
        }
        HotmUpgradeStepHandler.navigateToTier(this, returnTier, AutoHotmUpgrader.Mode.RETURNING_AFTER_THROTTLE, pageView);
    }

    private void handleReturningAfterThrottle() {
        if (primaryNestedState == null) {
            this.stopTask();
            return;
        }
        if (this.consumeArrivedTargetPage() == null) {
            return;
        }
        primaryNestedState = primaryNestedState.withPrimaryIndex(null);
        if (primaryNestedState.getClientInterface() == null) {
            nestedState = AutoHotmUpgrader.Mode.READY;
            secondaryTimeoutDuration.reset();
        } else {
            HotmUpgradeStepHandler.verifyPendingAction(this, true);
        }
    }

    private AutoHotmUpgrader.PageView consumeArrivedTargetPage() {
        AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
        AutoHotmUpgrader.PageView pageView = secondaryNestedState;
        if (actionEntry == null || pageView == null) {
            return null;
        }
        Integer targetTier = actionEntry.getIndex();
        if (targetTier != null && !HotmUpgradeStepHandler.isTierInRange(targetTier, pageView.getTiers())) {
            return null;
        }
        primaryNestedState = actionEntry.withIndex(null);
        return pageView;
    }

    private void handleHotmInventory(ScreenSyncTracker.NamedEntry namedEntry) {
        AutoHotmUpgrader.PageView pageView = HotmPageScanner.parseNamedInventory(namedEntry);
        if (pageView == null) {
            return;
        }
        clientClass = HotmPageScanner.mergePageIntoSnapshot(clientClass, pageView);
        if (this.isRunning()
            && nestedState != AutoHotmUpgrader.Mode.OPEN_MENU
            && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
            secondaryNestedState = pageView;
            timeoutDuration.reset();
        }
    }

    private boolean isActiveHotmMenuOpen() {
        return this.isRunning()
            && nestedState != AutoHotmUpgrader.Mode.OPEN_MENU
            && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS
            && HotmPageScanner.isHotmTitle(SkyBlockMenuHelper.INSTANCE.getTextAlt());
    }

    private void completeSession(AutoHotmUpgrader.ActionEntry actionEntry, boolean shouldCloseMenu) {
        if (primaryNestedState != actionEntry) {
            return;
        }
        primaryNestedState = null;
        this.setRunning(false);
        nestedState = AutoHotmUpgrader.Mode.OPEN_MENU;
        secondaryNestedState = null;
        if (shouldCloseMenu) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        super.stopTask();
        actionEntry.getActionCallback().invoke();
    }

    private void disableSessionWithCallback(String reason, Function0 action) {
        enabled = true;
        NebulaChatLogger.processTextPrimary(
            "Auto HOTM Upgrader",
            reason + " Auto HOTM has been disabled for this macro session; mining will continue."
        );
        action.invoke();
    }

    private HotmPowderBalances resolvePowderBalances(HotmPlan hotmPlan) {
        return AutoHotmUpgrader.HotmPowderCheck.INSTANCE.resolveLookupMap(
            PowderSessionTracker.INSTANCE.getEnumMap(),
            hotmPlan
        );
    }

    public enum Mode {
        OPEN_MENU,
        WAITING_FOR_PAGE,
        READY,
        WAITING_FOR_UPDATE,
        THROTTLED,
        REFRESHING_PAGE,
        RETURNING_AFTER_THROTTLE,
        REFRESHING_MINING_STATS;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record ActionEntry(
        HotmPlan unknown,
        Function0 actionCallback,
        HotmPowderBalances clientClass,
        HotmPerkAction clientInterface,
        Integer index,
        Integer primaryIndex,
        boolean enabled
    ) {
        public ActionEntry(
            HotmPlan hotmPlan,
            Function0 action,
            HotmPowderBalances hotmPowderBalances,
            HotmPerkAction hotmPerkAction,
            Integer intVal,
            Integer intVal2,
            boolean flag,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            HotmPerkAction resolvedAction = (mask & 8) != 0 ? null : hotmPerkAction;
            Integer resolvedIndex = (mask & 16) != 0 ? null : intVal;
            Integer resolvedPrimaryIndex = (mask & 32) != 0 ? null : intVal2;
            boolean resolvedEnabled = (mask & 64) == 0 && flag;
            this(
                hotmPlan,
                action,
                hotmPowderBalances,
                resolvedAction,
                resolvedIndex,
                resolvedPrimaryIndex,
                resolvedEnabled
            );
        }

        public HotmPlan getUnknown() {
            return this.unknown;
        }

        public Function0 getActionCallback() {
            return this.actionCallback;
        }

        public HotmPowderBalances getClientClass() {
            return this.clientClass;
        }

        public HotmPerkAction getClientInterface() {
            return this.clientInterface;
        }

        public Integer getIndex() {
            return this.index;
        }

        public Integer getPrimaryIndex() {
            return this.primaryIndex;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public ActionEntry withClientClass(HotmPowderBalances updatedBalances) {
            return new ActionEntry(
                this.unknown,
                this.actionCallback,
                updatedBalances,
                this.clientInterface,
                this.index,
                this.primaryIndex,
                this.enabled
            );
        }

        public ActionEntry withClientInterface(HotmPerkAction updatedAction) {
            return new ActionEntry(
                this.unknown,
                this.actionCallback,
                this.clientClass,
                updatedAction,
                this.index,
                this.primaryIndex,
                this.enabled
            );
        }

        public ActionEntry withIndex(Integer updatedIndex) {
            return new ActionEntry(
                this.unknown,
                this.actionCallback,
                this.clientClass,
                this.clientInterface,
                updatedIndex,
                this.primaryIndex,
                this.enabled
            );
        }

        public ActionEntry withPrimaryIndex(Integer updatedPrimaryIndex) {
            return new ActionEntry(
                this.unknown,
                this.actionCallback,
                this.clientClass,
                this.clientInterface,
                this.index,
                updatedPrimaryIndex,
                this.enabled
            );
        }

        public ActionEntry withEnabled(boolean updatedEnabled) {
            return new ActionEntry(
                this.unknown,
                this.actionCallback,
                this.clientClass,
                this.clientInterface,
                this.index,
                this.primaryIndex,
                updatedEnabled
            );
        }
    }

    public record PageView(
        IntRange tiers,
        Map nodes,
        Integer tier,
        Integer tokens,
        boolean canScrollUp,
        boolean canScrollDown
    ) {
        public IntRange getTiers() {
            return this.tiers;
        }

        public Map getNodes() {
            return this.nodes;
        }

        public Integer getTier() {
            return this.tier;
        }

        public Integer getTokens() {
            return this.tokens;
        }
    }

    public static final class HotmPowderCheck {
        public static final AutoHotmUpgrader.HotmPowderCheck INSTANCE = new AutoHotmUpgrader.HotmPowderCheck();

        public final HotmPowderBalances resolveLookupMap(Map map, HotmPlan hotmPlan) {
            return HotmPageScanner.resolvePowderBalances(map, hotmPlan);
        }
    }
}
