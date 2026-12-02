package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.ScreenMouseClickedEvent;
import zip.nebula.client.event.InventoryEvents.ContainerClickEvent;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.InventoryEvents.ContainerSlotRenderEvent;
import zip.nebula.client.event.InventoryEvents.ContainerTooltipEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.RenderEvents.ScreenRenderPreEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.terminal.solver.TerminalGuiSlotHelper;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TerminalSolverFeature implements FeatureBase {
    public static final TerminalSolverFeature INSTANCE = new TerminalSolverFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(TerminalSolverFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "types", "getTypes()[I", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "display", "getDisplay()I", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "scale", "getScale()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "melodyScale", "getMelodyScale()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "gap", "getGap()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "hideItems", "getHideItems()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "hideCompleted", "getHideCompleted()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "hideTooltips", "getHideTooltips()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "labels", "getLabels()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "solutionColor", "getSolutionColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "nextColor", "getNextColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "thirdColor", "getThirdColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "reverseColor", "getReverseColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "pointerColor", "getPointerColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "targetColor", "getTargetColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "keyboard", "getKeyboard()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "blockWrong", "getBlockWrong()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "middleClicks", "getMiddleClicks()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "leftOnly", "getLeftOnly()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "prediction", "getPrediction()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "timeout", "getTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "firstDelay", "getFirstDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "tickGate", "getTickGate()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "firstTicks", "getFirstTicks()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "autoTypes", "getAutoTypes()[I", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "order", "getOrder()I", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "randomDelay", "getRandomDelay()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "clickDelay", "getClickDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "delayRange", "getDelayRange()Lzip/nebula/client/config/setting/MinMaxValue;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "melodyDelay", "getMelodyDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "melodyFirstDelay", "getMelodyFirstDelay()Z", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "melodySkip", "getMelodySkip()I", 0),
        new PropertyReference1Impl(TerminalSolverFeature.class, "melodySkipFirst", "getMelodySkipFirst()Z", 0)
    };
    public static final SettingCategory terminalSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Terminal Solver", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Enable Terminal Solver", null, null, resetSessionCallback(), 12, null
    );
    public static final OrderableMultiSelectSetting typesDelegate;
    public static final DropdownSetting displayDelegate;
    public static final SliderSetting scaleDelegate;
    public static final SliderSetting melodyScaleDelegate;
    public static final SliderSetting gapDelegate;
    public static final ToggleSetting hideItemsDelegate;
    public static final ToggleSetting hideCompletedDelegate;
    public static final ToggleSetting hideTooltipsDelegate;
    public static final ToggleSetting labelsDelegate;
    public static final ColorSetting solutionColorDelegate;
    public static final ColorSetting nextColorDelegate;
    public static final ColorSetting thirdColorDelegate;
    public static final ColorSetting reverseColorDelegate;
    public static final ColorSetting pointerColorDelegate;
    public static final ColorSetting targetColorDelegate;
    public static final ToggleSetting keyboardDelegate;
    public static final ToggleSetting blockWrongDelegate;
    public static final ToggleSetting middleClicksDelegate;
    public static final ToggleSetting leftOnlyDelegate;
    public static final ToggleSetting predictionDelegate;
    public static final SliderSetting timeoutDelegate;
    public static final SliderSetting firstDelayDelegate;
    public static final ToggleSetting tickGateDelegate;
    public static final SliderSetting firstTicksDelegate;
    public static final ToggleSetting autoDelegate;
    public static final OrderableMultiSelectSetting autoTypesDelegate;
    public static final DropdownSetting orderDelegate;
    public static final ToggleSetting randomDelayDelegate;
    public static final SliderSetting clickDelayDelegate;
    public static final RangeSliderSetting delayRangeDelegate;
    public static final SliderSetting melodyDelayDelegate;
    public static final ToggleSetting melodyFirstDelayDelegate;
    public static final DropdownSetting melodySkipDelegate;
    public static final ToggleSetting melodySkipFirstDelegate;
    public static TerminalStateTracker terminalSession;
    public static long lastTimestamp;
    private static TerminalGuiSlotHelper.PendingBoardSnapshot pendingSnapshot;
    public static List<ItemStack> items;
    public static final TerminalAutoClicker terminalAutoClicker;
    public static boolean active;

    static {
        String[] typeLabels = TerminalGuiSlotHelper.buildTerminalTypeLabels();
        typesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
            INSTANCE, TerminalGuiSlotHelper.buildDefaultIndices(6), "Terminal Types", null, typeLabels,
            null, null, resetSessionCallback(), 52, null
        );
        displayDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Display", null, new String[]{"Vanilla Overlay", "Compact"}, null, null, 52, null
        );
        scaleDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Terminal Scale", null, 0.5, 3.0, 2, null, null, null, 452, null);
        melodyScaleDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Melody Scale", null, 0.5, 3.0, 2, null, null, null, 452, null);
        gapDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 3, "Compact Slot Gap", null, 0, 12, 0, null, null, null, 484, null);
        hideItemsDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Terminal Items", null, null, null, 28, null);
        hideCompletedDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Completed Items", null, null, null, 28, null);
        hideTooltipsDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Hide Terminal Tooltips", null, null, null, 28, null);
        labelsDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Solution Labels", null, null, null, 28, null);
        solutionColorDelegate = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(70, 220, 120, 160), "Solution Color", null, null, null, 28, null);
        nextColorDelegate = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(255, 210, 70, 170), "Second Number Color", null, null, null, 28, null);
        thirdColorDelegate = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(100, 160, 255, 160), "Third Number Color", null, null, null, 28, null);
        reverseColorDelegate = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(255, 100, 110, 170), "Rubix Right Click Color", null, null, null, 28, null);
        pointerColorDelegate = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(100, 240, 140, 200), "Melody Pointer Color", null, null, null, 28, null);
        targetColorDelegate = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(220, 90, 240, 190), "Melody Target Color", null, null, null, 28, null);
        keyboardDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, false, "Terminal Keyboard Controls",
            "The drop key and number keys click the hovered slot. Hold Ctrl to right click. In Melody, the number keys click rows.",
            null, null, 24, null
        );
        blockWrongDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Block Incorrect Terminal Clicks", null, null, null, 28, null);
        middleClicksDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Convert Terminal Clicks To Middle", null, null, null, 28, null);
        leftOnlyDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Rubix Left Click Only", null, null, resetSessionCallback(), 12, null);
        predictionDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Terminal Prediction", null, null, resetSessionCallback(), 12, null);
        timeoutDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 600, "Terminal Prediction Timeout", null, 100, 3000, 0, null, null, null, 484, null);
        firstDelayDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 500, "Terminal First Click Delay", null, 0, 2000, 0, null, null, null, 484, null);
        tickGateDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Wait For Server Ticks", null, null, null, 28, null);
        firstTicksDelegate = FeatureBase.numberSettingWithDefaults(
            INSTANCE, 8, "Terminal First Click Ticks", null, 0, 40, 0, null, () -> !INSTANCE.getTickGate(), null, 356, null
        );
        autoDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Terminals", null, null, resetSessionCallback(), 12, null);
        autoTypesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
            INSTANCE, TerminalGuiSlotHelper.buildDefaultIndices(6), "Auto Terminal Types", null, typeLabels,
            null, () -> !INSTANCE.getAuto(), resetSessionCallback(), 20, null
        );
        orderDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Auto Click Order", null, new String[]{"First", "Nearest", "Furthest", "Random"},
            () -> !INSTANCE.getAuto(), null, 36, null
        );
        randomDelayDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, false, "Random Terminal Delay", "Uses a random click delay from the range below.",
            () -> !INSTANCE.getAuto(), null, 16, null
        );
        clickDelayDelegate = FeatureBase.numberSettingWithDefaults(
            INSTANCE, 150, "Auto Terminal Click Delay", null, 50, 1000, 0, null,
            () -> !INSTANCE.getAuto() || INSTANCE.getRandomDelay(), null, 356, null
        );
        delayRangeDelegate = FeatureBase.minMaxSettingWithDefaults(
            INSTANCE, 120, 150, "Terminal Random Delay", null, 50, 1000, 0,
            () -> !INSTANCE.getAuto() || !INSTANCE.getRandomDelay(), null, 328, null
        );
        melodyDelayDelegate = FeatureBase.numberSettingWithDefaults(
            INSTANCE, 250, "Auto Melody Click Delay", null, 50, 1000, 0, null, () -> !INSTANCE.getAuto(), null, 356, null
        );
        melodyFirstDelayDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, true, "Melody First Click Delay", null, () -> !INSTANCE.getAuto(), null, 20, null
        );
        melodySkipDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Melody Skipping", null, new String[]{"Off", "Edges Only", "Any Column"},
            () -> !INSTANCE.getAuto(), resetClickerCallback(), 4, null
        );
        melodySkipFirstDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, false, "Skip From First Melody Row", null, () -> INSTANCE.getMelodySkip() == 0, resetClickerCallback(), 4, null
        );
        items = CollectionsKt.emptyList();
        terminalAutoClicker = new TerminalAutoClicker();
    }

    private static Function1 resetSessionCallback() {
        return ignored -> {
            INSTANCE.updateTerminalSolver();
            return Unit.INSTANCE;
        };
    }

    private static Function1 resetClickerCallback() {
        return ignored -> {
            terminalAutoClicker.resetAutoClicker();
            return Unit.INSTANCE;
        };
    }

    @Subscribe
    public final void onContainerKeyEvent(ContainerKeyEvent event) {
        TerminalStateTracker session = this.getTerminalSession();
        if (session == null) {
            return;
        }
        if (event.getInput().isEscape() || MinecraftAccessor.getInstance().options.keyInventory.matches(event.getInput())) {
            return;
        }
        event.cancel();
        if (!this.getKeyboard() || this.matchesTerminalSession(session)) {
            return;
        }
        Integer slot = TerminalGuiSlotHelper.resolveKeyboardSlot(event, session);
        if (slot != null) {
            int button = (event.getInput().modifiers() & 2) != 0 ? 1 : 0;
            TerminalAutoClicker.handleTerminalAutoClicker(terminalAutoClicker, session, new TerminalAction(slot, button), null, 4, null);
        }
    }

    @Subscribe
    public final void onScreenMouseClickedEvent(ScreenMouseClickedEvent event) {
        TerminalStateTracker session = this.getTerminalSession();
        if (session == null) {
            return;
        }
        event.cancel();
        if (this.matchesTerminalSession(session)) {
            return;
        }
        Integer slot = TerminalRenderHelper.INSTANCE.resolveTerminalSession(session, event.getClick().x(), event.getClick().y());
        if (slot != null) {
            TerminalAutoClicker.handleTerminalAutoClicker(
                terminalAutoClicker, session, new TerminalAction(slot, event.getClick().button()), null, 4, null
            );
        }
    }

    @Subscribe
    public final void onContainerClickEvent(ContainerClickEvent event) {
        if (terminalAutoClicker.isActive()) {
            return;
        }
        TerminalStateTracker session = this.getTerminalSession();
        if (session == null || event.getContainerId() != session.getContainerId()) {
            return;
        }
        event.cancel();
        if (!this.matchesTerminalSession(session)) {
            terminalAutoClicker.handleTerminalSession(session, new TerminalAction(event.getSlot(), event.getButton()), event.getInput());
        }
    }

    @Subscribe
    public final void onScreenRenderPreEvent(ScreenRenderPreEvent event) {
        TerminalStateTracker session = this.getTerminalSession();
        if (session == null || active) {
            return;
        }
        if (!this.resolveTerminalSolution(session).isValid()) {
            TerminalOverlayState.INSTANCE.updateOverlayState();
            return;
        }
        if (this.getDisplay() == 1) {
            event.cancel();
            TerminalOverlayState.INSTANCE.handleTerminalSession(session, event.getMouseX(), event.getMouseY());
            TerminalOverlayState.INSTANCE.handleGuiGraphicsExtractor(
                event.getGraphics(), event.getMouseX(), event.getMouseY(), event.getDelta()
            );
            return;
        }

        TerminalOverlayState.INSTANCE.updateOverlayState();
        TerminalTransform transform = TerminalRenderHelper.INSTANCE.resolveScreenTransform(session);
        if (transform.getScale() != 1.0F) {
            event.cancel();
            active = true;
            try {
                TerminalGuiSlotHelper.renderScaledScreen(event, transform);
            } finally {
                active = false;
            }
        }
    }

    @Subscribe
    public final void onRenderScreenEvent(RenderScreenEvent event) {
        TerminalStateTracker session = this.getTerminalSession();
        if (session != null && this.getDisplay() == 0) {
            TerminalGuiSlotHelper.renderVanillaOverlaySlots(session, this.resolveTerminalSolution(session), event);
        }
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed event) {
        if (terminalSession != null && event.getOldInventory().getCount() == terminalSession.getContainerId()) {
            this.updateTerminalSolver();
        }
    }

    @Subscribe
    public final void onContainerTooltipEvent(ContainerTooltipEvent event) {
        if (this.getTerminalSession() != null && this.getHideTooltips()) {
            event.cancel();
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        TerminalGuiSlotHelper.PendingBoardSnapshot snapshot = pendingSnapshot;
        if (snapshot == null) {
            return;
        }
        pendingSnapshot = null;
        if (!this.shouldTerminalSolverFallback()) {
            return;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (!(screen instanceof AbstractContainerScreen<?> containerScreen)
            || containerScreen.getMenu().containerId != snapshot.containerId()) {
            return;
        }

        Integer changedSlot = TerminalGuiSlotHelper.extractSetSlotIndex(post.getPacket(), snapshot.containerId());
        TerminalStateTracker session = this.syncOrOpenSession(snapshot, changedSlot);
        TerminalSolution solution = TerminalPuzzleSolver.INSTANCE.matchesTerminalSolution(
            session.getServerBoard(), session.getLastStatusNote(), this.getLeftOnly()
        );
        if (session.getLastStatusNote() == null && solution.isValid()) {
            session.setLastStatusNote(solution.getTarget());
        }
        if (session.tryMarkCompleted(solution)) {
            TerminalHudFeature.INSTANCE.setTerminalSessionNow(session);
        }
        TerminalHudFeature.INSTANCE.handleTerminalSession(session, solution);
        terminalAutoClicker.handleTerminalSession(session, solution);
    }

    private TerminalStateTracker syncOrOpenSession(TerminalGuiSlotHelper.PendingBoardSnapshot snapshot, Integer changedSlot) {
        TerminalStateTracker current = terminalSession;
        if (current != null
            && current.getContainerId() == snapshot.containerId()
            && current.applyServerBoard(snapshot.board(), changedSlot)) {
            return current;
        }

        terminalAutoClicker.resetAutoClicker();
        lastTimestamp++;
        TerminalStateTracker opened = new TerminalStateTracker(
            lastTimestamp, snapshot.containerId(), snapshot.board(),
            this.getTerminalSolver(), ServerTickTracker.INSTANCE.getTotalServerTicks()
        );
        terminalSession = opened;
        NebulaChatLogger.logText(
            "Terminals",
            "Opened " + opened.getTerminalType() + " container=" + snapshot.containerId()
                + " slots=" + snapshot.board().getCells().size() + " generation=" + lastTimestamp
        );
        if (opened.getTerminalType() == FloorSevenTerminalType.MELODY) {
            String summary = TerminalGuiSlotHelper.formatMelodyRowSummary(snapshot.board());
            int rows = TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(snapshot.board());
            NebulaChatLogger.logText("Terminals", "Melody rows=" + rows + " buttons=[" + summary + "]");
        }
        TerminalHudFeature.INSTANCE.setTerminalSession(opened);
        return opened;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        this.updateTerminalSolver();
    }

    @Subscribe
    public final void onContainerSlotRenderEvent(ContainerSlotRenderEvent event) {
        if (!this.getHideItems() && !this.getHideCompleted()) {
            return;
        }
        TerminalStateTracker session = this.getTerminalSession();
        if (session == null) {
            return;
        }
        if (TerminalGuiSlotHelper.shouldCancelSlotRender(
            event, session, this.resolveTerminalSolution(session), this.getHideItems(), this.getHideCompleted()
        )) {
            event.cancel();
        }
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        TerminalStateTracker session = this.getTerminalSession();
        if (session == null) {
            if (terminalSession != null) {
                this.updateTerminalSolver();
            }
            return;
        }
        if (session.expireStalePending(this.getTerminalSolver(), this.getTimeout().longValue())) {
            terminalAutoClicker.resetAutoClicker();
            NebulaChatLogger.logText(
                "Terminals",
                "Prediction expired for generation=" + session.getOpenedAtMs() + "; rebuilding from observed items"
            );
        }
        terminalAutoClicker.setTerminalSession(session);
    }

    @Subscribe
    public final void onScreenOpenEvent(ScreenOpenEvent event) {
        if (event.getScreen() == null) {
            this.updateTerminalSolver();
        }
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated event) {
        if (!this.shouldTerminalSolverFallback()) {
            return;
        }
        TerminalGuiSlotHelper.PendingBoardSnapshot snapshot = TerminalGuiSlotHelper.parseInventoryUpdate(event.getInventory(), this.getTypes());
        if (snapshot != null) {
            items = snapshot.items();
            pendingSnapshot = snapshot;
        }
    }

    public final TerminalStateTracker getTerminalSession() {
        if (!this.shouldTerminalSolverFallback() || terminalSession == null) {
            return null;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
            return null;
        }
        if (containerScreen.getMenu().containerId != terminalSession.getContainerId()) {
            return null;
        }
        String screenTitle = NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString());
        if (!Objects.equals(screenTitle, terminalSession.getServerBoard().getTitle())) {
            return null;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return (player != null && player.containerMenu == containerScreen.getMenu()) ? terminalSession : null;
    }

    public final TerminalStateTracker getTerminalSessionAlt() {
        return terminalSession;
    }

    public final boolean matchesTerminalSession(TerminalStateTracker tracker) {
        return this.getAuto() && ArraysKt.contains(this.getAutoTypes(), tracker.getTerminalType().ordinal());
    }

    public final TerminalSolution resolveTerminalSolution(TerminalStateTracker tracker) {
        TerminalBoard board = this.getPrediction() ? tracker.getPredictedBoard() : tracker.getServerBoard();
        return TerminalPuzzleSolver.INSTANCE.matchesTerminalSolution(board, tracker.getLastStatusNote(), this.getLeftOnly());
    }

    public final void updateTerminalSolver() {
        TerminalOverlayState.INSTANCE.updateOverlayState();
        lastTimestamp++;
        terminalSession = null;
        pendingSnapshot = null;
        items = CollectionsKt.emptyList();
        terminalAutoClicker.resetAutoClicker();
    }

    public final boolean shouldTerminalSolverNext() {
        if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            return false;
        }
        Integer floor = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
        Integer phase = DungeonBossPhaseTracker.INSTANCE.getAltUi();
        return floor != null && floor == 7 && phase != null && phase == 3;
    }

    public final boolean shouldTerminalSolverFallback() {
        return this.getEnabled() && this.shouldTerminalSolverNext() && DungeonSolversModule.INSTANCE.isAccessible();
    }

    public final long getTerminalSolver() {
        return System.nanoTime() / 1_000_000L;
    }

    public final List<ItemStack> getItems() {
        return items;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return terminalSolverCategory;
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final int[] getTypes() {
        return (int[]) typesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final int getDisplay() {
        return ((Number) displayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    public final Number getScale() {
        return (Number) scaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final Number getMelodyScale() {
        return (Number) melodyScaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final Number getGap() {
        return (Number) gapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final boolean getHideItems() {
        return (Boolean) hideItemsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final boolean getHideCompleted() {
        return (Boolean) hideCompletedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public final boolean getHideTooltips() {
        return (Boolean) hideTooltipsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public final boolean getLabels() {
        return (Boolean) labelsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public final Color getSolutionColor() {
        return (Color) solutionColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final Color getNextColor() {
        return (Color) nextColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public final Color getThirdColor() {
        return (Color) thirdColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public final Color getReverseColor() {
        return (Color) reverseColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public final Color getPointerColor() {
        return (Color) pointerColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public final Color getTargetColor() {
        return (Color) targetColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    public final boolean getKeyboard() {
        return (Boolean) keyboardDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public final boolean getBlockWrong() {
        return (Boolean) blockWrongDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    public final boolean getMiddleClicks() {
        return (Boolean) middleClicksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    public final boolean getLeftOnly() {
        return (Boolean) leftOnlyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public final boolean getPrediction() {
        return (Boolean) predictionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
    }

    public final Number getTimeout() {
        return (Number) timeoutDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
    }

    public final Number getFirstDelay() {
        return (Number) firstDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
    }

    public final boolean getTickGate() {
        return (Boolean) tickGateDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
    }

    public final Number getFirstTicks() {
        return (Number) firstTicksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
    }

    public final boolean getAuto() {
        return (Boolean) autoDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
    }

    public final int[] getAutoTypes() {
        return (int[]) autoTypesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
    }

    public final int getOrder() {
        return ((Number) orderDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27])).intValue();
    }

    public final boolean getRandomDelay() {
        return (Boolean) randomDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
    }

    public final Number getClickDelay() {
        return (Number) clickDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[29]);
    }

    public final MinMaxValue getDelayRange() {
        return (MinMaxValue) delayRangeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
    }

    public final Number getMelodyDelay() {
        return (Number) melodyDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
    }

    public final boolean getMelodyFirstDelay() {
        return (Boolean) melodyFirstDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
    }

    public final int getMelodySkip() {
        return ((Number) melodySkipDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[33])).intValue();
    }

    public final boolean getMelodySkipFirst() {
        return (Boolean) melodySkipFirstDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
    }
}
