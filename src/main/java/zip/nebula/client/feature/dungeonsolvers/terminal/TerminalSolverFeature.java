package zip.nebula.client.feature.dungeonsolvers.terminal;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.ContainerClickEvent;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.InventoryEvents.ContainerSlotRenderEvent;
import zip.nebula.client.event.InventoryEvents.ContainerTooltipEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.InputEvents.ScreenMouseClickedEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.RenderEvents.ScreenRenderPreEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TerminalSolverFeature implements FeatureBase {

    public static final TerminalSolverFeature INSTANCE = new TerminalSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(TerminalSolverFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "types", "getTypes()[I", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "display", "getDisplay()I", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "scale", "getScale()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "melodyScale", "getMelodyScale()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "gap", "getGap()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "hideItems", "getHideItems()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "hideCompleted", "getHideCompleted()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "hideTooltips", "getHideTooltips()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "labels", "getLabels()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "solutionColor", "getSolutionColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "nextColor", "getNextColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "thirdColor", "getThirdColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "reverseColor", "getReverseColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "pointerColor", "getPointerColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "targetColor", "getTargetColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "keyboard", "getKeyboard()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "blockWrong", "getBlockWrong()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "middleClicks", "getMiddleClicks()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "leftOnly", "getLeftOnly()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "prediction", "getPrediction()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "timeout", "getTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "firstDelay", "getFirstDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "tickGate", "getTickGate()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "firstTicks", "getFirstTicks()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "auto", "getAuto()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "autoTypes", "getAutoTypes()[I", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "order", "getOrder()I", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "randomDelay", "getRandomDelay()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "clickDelay", "getClickDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "delayRange", "getDelayRange()Lzip/nebula/client/config/setting/MinMaxValue;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "melodyDelay", "getMelodyDelay()Ljava/lang/Number;", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "melodyFirstDelay", "getMelodyFirstDelay()Z", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "melodySkip", "getMelodySkip()I", 0), new PropertyReference1Impl(TerminalSolverFeature.class, "melodySkipFirst", "getMelodySkipFirst()Z", 0) };

    public static final SettingCategory terminalSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Terminal Solver", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Terminal Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TerminalSolverFeature.handleTerminalSolverFast(((java.lang.Boolean) boolVal).booleanValue())), 12, null);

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

    public static Pair pairValue;

    public static List items;

    public static final TerminalAutoClicker terminalAutoClicker;

    public static boolean active;

    public final Number getScale() {
        return (Number) scaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final int getOrder() {
        return ((Number) orderDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27])).intValue();
    }

    @Subscribe
    public final void onContainerKeyEvent(ContainerKeyEvent containerKeyEvent) {
        TerminalStateTracker terminalSession2 = this.getTerminalSession();
        if (terminalSession2 != null) {
            TerminalStateTracker terminalStateTracker = terminalSession2;
            if (!containerKeyEvent.getInput().isEscape() && !MinecraftAccessor.getInstance().options.keyInventory.matches(containerKeyEvent.getInput())) {
                containerKeyEvent.cancel();
                if (this.getKeyboard() && !this.matchesTerminalSession(terminalStateTracker)) {
                    int idx = containerKeyEvent.getInput().key();
                    Integer intVal = idx - 48;
                    int index = intVal.intValue();
                    Integer intVal2 = terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY && ((1 <= index) && (index <= TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(terminalStateTracker.getServerBoard()))) ? intVal : null;
                    int index2;
                    if (intVal2 != null) {
                        index2 = intVal2 * 9 + 7;
                    } else {
                        if (!MinecraftAccessor.getInstance().options.keyDrop.matches(containerKeyEvent.getInput()) && (!(49 <= idx) || (idx >= 58))) {
                            return;
                        }
                        Integer intVal3 = TerminalRenderHelper.INSTANCE.resolveTerminalSession(terminalStateTracker, MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(MinecraftAccessor.getInstance().getWindow()), MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(MinecraftAccessor.getInstance().getWindow()));
                        if (intVal3 == null) {
                            return;
                        }
                        index2 = intVal3;
                    }
                    int index3 = index2;
                    TerminalAutoClicker.handleTerminalAutoClicker(terminalAutoClicker, terminalStateTracker, new TerminalAction(index3, (containerKeyEvent.getInput().modifiers() & 2) != 0 ? 1 : 0), null, 4, null);
                }
            }
        }
    }

    public static final boolean shouldTerminalSolver() {
        return !INSTANCE.getAuto() || !INSTANCE.getRandomDelay();
    }

    public final Number getGap() {
        return (Number) gapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final boolean getTickGate() {
        return (Boolean) tickGateDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
    }

    public static final boolean shouldTerminalSolverNow() {
        return !INSTANCE.getAuto();
    }

    public final MinMaxValue getDelayRange() {
        return (MinMaxValue) delayRangeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
    }

    public final Color getReverseColor() {
        return (Color) reverseColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public static final Unit handleCountArray(int[] idxs) {
        INSTANCE.updateTerminalSolver();
        return Unit.INSTANCE;
    }

    public static final boolean shouldTerminalSolverSafe() {
        return !INSTANCE.getAuto();
    }

    public static final CharSequence formatCharSequence(TerminalBoard terminalBoard, int idx) {
        return ((TerminalCell) terminalBoard.getCells().get(idx * 9 + 7)).getItem();
    }

    @Subscribe
    public final void onScreenMouseClickedEvent(ScreenMouseClickedEvent screenMouseClickedEvent) {
        TerminalStateTracker terminalSession2 = this.getTerminalSession();
        if (terminalSession2 != null) {
            TerminalStateTracker terminalStateTracker = terminalSession2;
            screenMouseClickedEvent.cancel();
            if (!this.matchesTerminalSession(terminalStateTracker)) {
                Integer intVal = TerminalRenderHelper.INSTANCE.resolveTerminalSession(terminalStateTracker, screenMouseClickedEvent.getClick().x(), screenMouseClickedEvent.getClick().y());
                if (intVal != null) {
                    int idx = intVal;
                    TerminalAutoClicker.handleTerminalAutoClicker(terminalAutoClicker, terminalStateTracker, new TerminalAction(idx, screenMouseClickedEvent.getClick().button()), null, 4, null);
                }
            }
        }
    }

    public static final Unit handleTerminalSolver(boolean flag) {
        terminalAutoClicker.resetAutoClicker();
        return Unit.INSTANCE;
    }

    public final boolean getLeftOnly() {
        return (Boolean) leftOnlyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public static final boolean shouldTerminalSolverDirect() {
        return !INSTANCE.getAuto();
    }

    public final Color getPointerColor() {
        return (Color) pointerColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }


    public final TerminalStateTracker getTerminalSession() {
        if (!this.shouldTerminalSolverFallback()) {
            return null;
        } else if (terminalSession == null) {
            return null;
        } else {
            TerminalStateTracker terminalStateTracker = terminalSession;
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (!(screen instanceof AbstractContainerScreen)) {
                return null;
            } else {
                AbstractContainerScreen abstractContainerScreen = (screen instanceof AbstractContainerScreen ? (AbstractContainerScreen) screen : null);
                if (abstractContainerScreen.getMenu().containerId == terminalStateTracker.getContainerId() && Objects.equals(NebulaRuntime.parseTextSecondary(abstractContainerScreen.getTitle().getString()), terminalStateTracker.getServerBoard().getTitle())) {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if ((player != null ? player.containerMenu : null) == abstractContainerScreen.getMenu()) {
                        return true ? terminalStateTracker : null;
                    }
                }
                return false ? terminalStateTracker : null;
            }
        }
    }

    public final int[] getTypes() {
        return (int[]) typesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe
    public final void onContainerClickEvent(ContainerClickEvent containerClickEvent) {
        if (!terminalAutoClicker.isActive()) {
            TerminalStateTracker terminalSession2 = this.getTerminalSession();
            if (terminalSession2 != null) {
                TerminalStateTracker terminalStateTracker = terminalSession2;
                if (containerClickEvent.getContainerId() == terminalStateTracker.getContainerId()) {
                    containerClickEvent.cancel();
                    if (!this.matchesTerminalSession(terminalStateTracker)) {
                        terminalAutoClicker.handleTerminalSession(terminalStateTracker, new TerminalAction(containerClickEvent.getSlot(), containerClickEvent.getButton()), containerClickEvent.getInput());
                    }
                }
            }
        }
    }

    public final Color getSolutionColor() {
        return (Color) solutionColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final Number getClickDelay() {
        return (Number) clickDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[29]);
    }

    public final boolean getBlockWrong() {
        return (Boolean) blockWrongDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    public static final Unit handleTerminalSolverNow(boolean flag) {
        INSTANCE.updateTerminalSolver();
        return Unit.INSTANCE;
    }




    public final boolean matchesTerminalSession(TerminalStateTracker terminalStateTracker) {
        return this.getAuto() && ArraysKt.contains(this.getAutoTypes(), terminalStateTracker.getTerminalType().ordinal());
    }

    public static final Unit handleTerminalSolverAlt(int idx) {
        terminalAutoClicker.resetAutoClicker();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onScreenRenderPreEvent(ScreenRenderPreEvent screenRenderPreEvent) {
        TerminalStateTracker terminalSession2 = this.getTerminalSession();
        if (terminalSession2 != null) {
            TerminalStateTracker terminalStateTracker = terminalSession2;
            if (!active) {
                if (!this.resolveTerminalSolution(terminalStateTracker).isValid()) {
                    TerminalOverlayState.INSTANCE.updateOverlayState();
                } else if (this.getDisplay() == 1) {
                    screenRenderPreEvent.cancel();
                    TerminalOverlayState.INSTANCE.handleTerminalSession(terminalStateTracker, screenRenderPreEvent.getMouseX(), screenRenderPreEvent.getMouseY());
                    TerminalOverlayState.INSTANCE.handleGuiGraphicsExtractor(screenRenderPreEvent.getGraphics(), screenRenderPreEvent.getMouseX(), screenRenderPreEvent.getMouseY(), screenRenderPreEvent.getDelta());
                } else {
                    TerminalOverlayState.INSTANCE.updateOverlayState();
                    TerminalTransform terminalTransform = TerminalRenderHelper.INSTANCE.resolveScreenTransform(terminalStateTracker);
                    if (terminalTransform.getScale() != 1.0F) {
                        screenRenderPreEvent.cancel();
                        active = true;
                        Matrix3x2fStack matrix3x2fStack = screenRenderPreEvent.getGraphics().pose();
                        matrix3x2fStack.pushMatrix();
                        try {
                            matrix3x2fStack.translate(terminalTransform.getX(), terminalTransform.getY()).scale(terminalTransform.getScale());
                            screenRenderPreEvent.getScreen().extractRenderStateWithTooltipAndSubtitles(screenRenderPreEvent.getGraphics(), (int) terminalTransform.toLocalX((double) screenRenderPreEvent.getMouseX()), (int) terminalTransform.toLocalY((double) screenRenderPreEvent.getMouseY()), screenRenderPreEvent.getDelta());
                        } finally {
                            matrix3x2fStack.popMatrix();
                            active = false;
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onRenderScreenEvent(RenderScreenEvent renderScreenEvent) {
        TerminalStateTracker terminalSession2 = this.getTerminalSession();
        if (terminalSession2 != null) {
            TerminalStateTracker terminalStateTracker = terminalSession2;
            if (this.getDisplay() == 0) {
                TerminalSolverFeature.TerminalClickDispatcher.INSTANCE.handleTerminalSession(terminalStateTracker, renderScreenEvent);
            }
        }
    }

    public static final Unit handleTerminalSolverSafe(boolean flag) {
        INSTANCE.updateTerminalSolver();
        return Unit.INSTANCE;
    }

    public final boolean getHideTooltips() {
        return (Boolean) hideTooltipsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public final boolean getAuto() {
        return (Boolean) autoDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        TerminalStateTracker terminalStateTracker = terminalSession;
        if ((terminalStateTracker != null) && (inventoryClosed.getOldInventory().getCount() == terminalStateTracker.getContainerId())) {
            this.updateTerminalSolver();
        }
    }

    public static final boolean isTerminalSolver() {
        return INSTANCE.getMelodySkip() == 0;
    }

    public static final boolean shouldTerminalSolverFast() {
        return !INSTANCE.getTickGate();
    }

    @Subscribe
    public final void onContainerTooltipEvent(ContainerTooltipEvent containerTooltipEvent) {
        if (this.getTerminalSession() != null && this.getHideTooltips()) {
            containerTooltipEvent.cancel();
        }
    }

    public final Color getThirdColor() {
        return (Color) thirdColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public final boolean getPrediction() {
        return (Boolean) predictionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Integer intVal = null;
        if (pairValue != null) {
            Pair pair = pairValue;
            int idx = ((Number) pair.component1()).intValue();
            TerminalBoard terminalBoard = (TerminalBoard) pair.component2();
            pairValue = null;
            if (this.shouldTerminalSolverFallback()) {
                Screen screen = MinecraftAccessor.getInstance().gui.screen();
                if (screen instanceof AbstractContainerScreen) {
                    AbstractContainerScreen abstractContainerScreen = (screen instanceof AbstractContainerScreen ? (AbstractContainerScreen) screen : null);
                    if (abstractContainerScreen.getMenu().containerId == idx) {
                        label82: {
                            Packet packet = post.getPacket();
                            ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket = packet instanceof ClientboundContainerSetSlotPacket ? (ClientboundContainerSetSlotPacket) packet : null;
                            if (packet instanceof ClientboundContainerSetSlotPacket) {
                                ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket2 = clientboundContainerSetSlotPacket;
                                ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket3 = clientboundContainerSetSlotPacket2.getContainerId() == idx ? clientboundContainerSetSlotPacket2 : null;
                                if (clientboundContainerSetSlotPacket3 != null) {
                                    intVal = clientboundContainerSetSlotPacket3.getSlot();
                                    break label82;
                                }
                            }
                            intVal = null;
                        }
                        Integer intVal2 = intVal;
                        TerminalStateTracker terminalStateTracker = terminalSession;
                        if (terminalStateTracker == null || terminalStateTracker.getContainerId() != idx || !terminalStateTracker.applyServerBoard(terminalBoard, intVal2)) {
                            terminalAutoClicker.resetAutoClicker();
                            lastTimestamp++;
                            terminalStateTracker = new TerminalStateTracker(lastTimestamp, idx, terminalBoard, this.getTerminalSolver(), ServerTickTracker.INSTANCE.getTotalServerTicks());
                            terminalSession = terminalStateTracker;
                            FloorSevenTerminalType terminalType = terminalStateTracker.getTerminalType();
                            int count = terminalBoard.getCells().size();
                            long val = lastTimestamp;
                            int index = count;
                            FloorSevenTerminalType floorSevenTerminalType = terminalType;
                            NebulaChatLogger.logText("Terminals", "Opened " + floorSevenTerminalType + " container=" + idx + " slots=" + index + " generation=" + val);
                            if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
                                String str = KotlinStdlib.joinToString(new IntRange(1, terminalBoard.getCells().size() / 9 - 2), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> TerminalSolverFeature.formatCharSequence(terminalBoard, KotlinReflectBridge.unboxInt(number))), 31);
                                NebulaChatLogger.logText("Terminals", "Melody rows=" + TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(terminalBoard) + " buttons=[" + str + "]");
                            }
                            TerminalHudFeature.INSTANCE.setTerminalSession(terminalStateTracker);
                        }
                        TerminalSolution terminalSolution = TerminalPuzzleSolver.INSTANCE.matchesTerminalSolution(terminalStateTracker.getServerBoard(), terminalStateTracker.getLastStatusNote(), this.getLeftOnly());
                        if (terminalStateTracker.getLastStatusNote() == null && terminalSolution.isValid()) {
                            terminalStateTracker.setLastStatusNote(terminalSolution.getTarget());
                        }
                        if (terminalStateTracker.tryMarkCompleted(terminalSolution)) {
                            TerminalHudFeature.INSTANCE.setTerminalSessionNow(terminalStateTracker);
                        }
                        TerminalHudFeature.INSTANCE.handleTerminalSession(terminalStateTracker, terminalSolution);
                        terminalAutoClicker.handleTerminalSession(terminalStateTracker, terminalSolution);
                    }
                }
            }
        }
    }

    public final Number getMelodyScale() {
        return (Number) melodyScaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final boolean getMiddleClicks() {
        return (Boolean) middleClicksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    public static final Unit handleCountArrayNow(int[] idxs) {
        INSTANCE.updateTerminalSolver();
        return Unit.INSTANCE;
    }


    public final boolean getLabels() {
        return (Boolean) labelsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public static final Unit handleTerminalSolverDirect(boolean flag) {
        INSTANCE.updateTerminalSolver();
        return Unit.INSTANCE;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return terminalSolverCategory;
    }


    public static final boolean shouldTerminalSolverCached() {
        return !INSTANCE.getAuto();
    }









    public final Number getTimeout() {
        return (Number) timeoutDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
    }


    public final int getMelodySkip() {
        return ((Number) melodySkipDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[33])).intValue();
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateTerminalSolver();
    }

    public final boolean getHideCompleted() {
        return (Boolean) hideCompletedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    static {
FeatureBase featureBase = INSTANCE;
        int idx = 0;
        int[] idxs = new int[6];
        FeatureBase featureBase2 = featureBase;
        while (idx < 6) {
            idxs[idx] = idx++;
        }
        Iterable entries = FloorSevenTerminalType.getEntries();
        Object obj = null;
        String str = "Terminal Types";
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item : entries) {
            FloorSevenTerminalType floorSevenTerminalType = (FloorSevenTerminalType) item;
            list.add(floorSevenTerminalType.getLabel());
        }
        List list2 = (List) list;
        Collection collection = list2;
        typesDelegate = FeatureBase.multiSelectorSettingWithDefaults(featureBase2, idxs, str, (String) obj, (String[]) collection.toArray(new String[0]), null, null, ((kotlin.jvm.functions.Function1) arg -> TerminalSolverFeature.handleCountArrayNow(((int[]) arg))), 52, null);
        featureBase = INSTANCE;
        String[] strs = new String[] { "Vanilla Overlay", "Compact" };
        displayDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Display", null, strs, null, null, 52, null);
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
        keyboardDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Terminal Keyboard Controls", "The drop key and number keys click the hovered slot. Hold Ctrl to right click. In Melody, the number keys click rows.", null, null, 24, null);
        blockWrongDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Block Incorrect Terminal Clicks", null, null, null, 28, null);
        middleClicksDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Convert Terminal Clicks To Middle", null, null, null, 28, null);
        leftOnlyDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Rubix Left Click Only", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TerminalSolverFeature.handleTerminalSolverSafe(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
        predictionDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Terminal Prediction", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TerminalSolverFeature.handleTerminalSolverNow(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
        timeoutDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 600, "Terminal Prediction Timeout", null, 100, 3000, 0, null, null, null, 484, null);
        firstDelayDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 500, "Terminal First Click Delay", null, 0, 2000, 0, null, null, null, 484, null);
        tickGateDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Wait For Server Ticks", null, null, null, 28, null);
        firstTicksDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 8, "Terminal First Click Ticks", null, 0, 40, 0, null, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverFast), null, 356, null);
        autoDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Terminals", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TerminalSolverFeature.handleTerminalSolverDirect(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
        featureBase = INSTANCE;
        int index = 0;
        idxs = new int[6];
        featureBase2 = featureBase;
        while (index < 6) {
            idxs[index] = index++;
        }
        Iterable entries2 = FloorSevenTerminalType.getEntries();
        obj = null;
        str = "Auto Terminal Types";
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));
        for (Object item2 : entries2) {
            FloorSevenTerminalType floorSevenTerminalType2 = (FloorSevenTerminalType) item2;
            list.add(floorSevenTerminalType2.getLabel());
        }
        list2 = (List) list;
        Collection collection2 = list2;
        autoTypesDelegate = FeatureBase.multiSelectorSettingWithDefaults(featureBase2, idxs, str, (String) obj, (String[]) collection2.toArray(new String[0]), null, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverCached), ((kotlin.jvm.functions.Function1) arg -> TerminalSolverFeature.handleCountArray(((int[]) arg))), 20, null);
        featureBase = INSTANCE;
        String[] strs2 = new String[] { "First", "Nearest", "Furthest", "Random" };
        orderDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Auto Click Order", null, strs2, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverDirect), null, 36, null);
        randomDelayDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Random Terminal Delay", "Uses a random click delay from the range below.", ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverNow), null, 16, null);
        clickDelayDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 150, "Auto Terminal Click Delay", null, 50, 1000, 0, null, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverInternal), null, 356, null);
        delayRangeDelegate = FeatureBase.minMaxSettingWithDefaults(INSTANCE, 120, 150, "Terminal Random Delay", null, 50, 1000, 0, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolver), null, 328, null);
        melodyDelayDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 250, "Auto Melody Click Delay", null, 50, 1000, 0, null, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverActive), null, 356, null);
        melodyFirstDelayDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Melody First Click Delay", null, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverLocal), null, 20, null);
        featureBase = INSTANCE;
        String[] strs3 = new String[] { "Off", "Edges Only", "Any Column" };
        melodySkipDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Melody Skipping", null, strs3, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::shouldTerminalSolverSafe), ((kotlin.jvm.functions.Function1) number -> TerminalSolverFeature.handleTerminalSolverAlt(KotlinReflectBridge.unboxInt(number))), 4, null);
        melodySkipFirstDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Skip From First Melody Row", null, ((kotlin.jvm.functions.Function0) TerminalSolverFeature::isTerminalSolver), ((kotlin.jvm.functions.Function1) boolVal -> TerminalSolverFeature.handleTerminalSolver(((java.lang.Boolean) boolVal).booleanValue())), 4, null);
        items = CollectionsKt.emptyList();
        terminalAutoClicker = new TerminalAutoClicker();
    }

    @Subscribe
    public final void onContainerSlotRenderEvent(ContainerSlotRenderEvent containerSlotRenderEvent) {
        if (this.getHideItems() || this.getHideCompleted()) {
            TerminalStateTracker terminalSession2 = this.getTerminalSession();
            if (terminalSession2 != null) {
                TerminalStateTracker terminalStateTracker = terminalSession2;
                TerminalSolution terminalSolution = this.resolveTerminalSolution(terminalStateTracker);
                if (terminalSolution.getBoardSlots().contains(containerSlotRenderEvent.getSlot().index) && terminalStateTracker.getTerminalType() != FloorSevenTerminalType.MELODY) {
                    if (this.getHideItems() || this.getHideCompleted() && !terminalSolution.getClicks().containsKey(containerSlotRenderEvent.getSlot().index)) {
                        containerSlotRenderEvent.cancel();
                    }
                }
            }
        }
    }

    public final long getTerminalSolver() {
        return System.nanoTime() / (long) 1000000;
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final boolean shouldTerminalSolverActive() {
        return !INSTANCE.getAuto();
    }

    public final int[] getAutoTypes() {
        return (int[]) autoTypesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        TerminalStateTracker terminalSession2 = this.getTerminalSession();
        if (terminalSession2 == null) {
            if (terminalSession != null) {
                this.updateTerminalSolver();
            }
        } else {
            TerminalStateTracker terminalStateTracker = terminalSession2;
            if (terminalStateTracker.expireStalePending(this.getTerminalSolver(), this.getTimeout().longValue())) {
                terminalAutoClicker.resetAutoClicker();
                NebulaChatLogger.logText("Terminals", "Prediction expired for generation=" + terminalStateTracker.getOpenedAtMs() + "; rebuilding from observed items");
            }
            terminalAutoClicker.setTerminalSession(terminalStateTracker);
        }
    }

    public final void updateTerminalSolver() {
        TerminalOverlayState.INSTANCE.updateOverlayState();
        int idx = ((int)(lastTimestamp++));
        terminalSession = null;
        pairValue = null;
        items = CollectionsKt.emptyList();
        terminalAutoClicker.resetAutoClicker();
    }

    public final boolean shouldTerminalSolverNext() {
        if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            byte sizeDp = 7;
            if (secondaryUi != null && secondaryUi == sizeDp) {
                secondaryUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
                sizeDp = 3;
                if (secondaryUi != null && secondaryUi == sizeDp) {
                    return true;
                }
            }
        }
        return false;
    }

    public final boolean shouldTerminalSolverFallback() {
        return this.getEnabled() && this.shouldTerminalSolverNext() && DungeonSolversModule.INSTANCE.isAccessible();
    }

    public final boolean getRandomDelay() {
        return (Boolean) randomDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
    }

    public final TerminalStateTracker getTerminalSessionAlt() {
        return terminalSession;
    }

    public final Number getMelodyDelay() {
        return (Number) melodyDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
    }

    public final Number getFirstDelay() {
        return (Number) firstDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
    }

    public static final Unit handleTerminalSolverFast(boolean flag) {
        INSTANCE.updateTerminalSolver();
        return Unit.INSTANCE;
    }

    public final Color getNextColor() {
        return (Color) nextColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public static final boolean shouldTerminalSolverInternal() {
        return !INSTANCE.getAuto() || INSTANCE.getRandomDelay();
    }

    public final boolean getMelodyFirstDelay() {
        return (Boolean) melodyFirstDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
    }

    public static final boolean shouldTerminalSolverLocal() {
        return !INSTANCE.getAuto();
    }

    public final TerminalSolution resolveTerminalSolution(TerminalStateTracker terminalStateTracker) {
        return TerminalPuzzleSolver.INSTANCE.matchesTerminalSolution(this.getPrediction() ? terminalStateTracker.getPredictedBoard() : terminalStateTracker.getServerBoard(), terminalStateTracker.getLastStatusNote(), this.getLeftOnly());
    }

    public final boolean getKeyboard() {
        return (Boolean) keyboardDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public final int getDisplay() {
        return ((Number) displayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    public final boolean getMelodySkipFirst() {
        return (Boolean) melodySkipFirstDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
    }

    @Subscribe
    public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        if (screenOpenEvent.getScreen() == null) {
            this.updateTerminalSolver();
        }
    }

    public final boolean getHideItems() {
        return (Boolean) hideItemsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final Color getTargetColor() {
        return (Color) targetColorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
        if (this.shouldTerminalSolverFallback()) {
            ScreenSyncTracker.NamedEntry inventory = inventoryUpdated.getInventory();
            FloorSevenTerminalType floorSevenTerminalType = FloorSevenTerminalType.Companion.computeFloorSevenTerminalType(inventory.getText());
            if (floorSevenTerminalType != null) {
                FloorSevenTerminalType floorSevenTerminalType2 = floorSevenTerminalType;
                floorSevenTerminalType = ArraysKt.contains(INSTANCE.getTypes(), floorSevenTerminalType2.ordinal()) ? floorSevenTerminalType2 : null;
                if (floorSevenTerminalType != null) {
                    FloorSevenTerminalType floorSevenTerminalType3 = floorSevenTerminalType;
                    Iterable iterable = RangesKt.until(0, inventory.getPrimaryCount());
                    int idx = 0;
                    boolean flag;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        flag = false;
                    } else {
                        label108: {
                            Iterator it = iterable.iterator();
                            while (it.hasNext()) {
                                int index = ((IntIterator) it).nextInt();
                                if (!inventory.getLookupMap().containsKey(index)) {
                                    flag = true;
                                    break label108;
                                }
                            }
                            flag = false;
                        }
                    }
                    if (flag) {
                        return;
                    }
                    idx = inventory.getPrimaryCount();
                    ArrayList list = new ArrayList(idx);
                    for (int i = 0; i < idx; i++) {
                        list.add(((ItemStack) MapsKt.getValue(inventory.getLookupMap(), Integer.valueOf(i))).copy());
                    }
                    List list2 = list;
                    String text = inventory.getText();
                    Iterable iterable2 = list2;
                    String str = text;
                    Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                    for (Object item : iterable2) {
                        ItemStack stack = (ItemStack) item;
                        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                        boolean matched = floorSevenTerminalType3 == FloorSevenTerminalType.STARTS_WITH && (stack.getItem().components().has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE) || stack.is(Items.GOLDEN_APPLE));
                        boolean matched2 = Objects.equals(stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE), true);
                        list3.add(new TerminalCell(path, NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), stack.getCount(), matched2 && !matched, matched, matched2));
                    }
                    List list4 = (List) list3;
                    TerminalBoard terminalBoard = new TerminalBoard(str, list4);
                    items = list2;
                    pairValue = TuplesKt.to(inventory.getCount(), terminalBoard);
                    return;
                }
            }
        }
    }


    public final Number getFirstTicks() {
        return (Number) firstTicksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
    }

    public final List getItems() {
        return items;
    }

   public final static class TerminalClickDispatcher {
      public static final TerminalSolverFeature.TerminalClickDispatcher INSTANCE = new TerminalSolverFeature.TerminalClickDispatcher();

      public final void handleTerminalSession(TerminalStateTracker terminalStateTracker, RenderScreenEvent renderScreenEvent) {
         TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
         if (terminalSolution.isValid()) {
            Screen screen = renderScreenEvent.getScreen();
            if (screen instanceof AbstractContainerScreen) {
               AbstractContainerScreen abstractContainerScreen = (screen instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen : null);
               GuiGraphicsExtractor drawContext = renderScreenEvent.getDrawContext();
               Iterable boardSlots = terminalSolution.getBoardSlots();

               for (Object item : boardSlots) {
                  int idx = ((Number)item).intValue();
                  Slot orNull = (Slot)CollectionsKt.getOrNull(abstractContainerScreen.getMenu().slots, idx);
                  if (orNull != null) {
                     Slot slot = orNull;
                     int index = renderScreenEvent.getLeftPos() + slot.x;
                     int index2 = renderScreenEvent.getTopPos() + slot.y;
                     Integer intVal = TerminalRenderHelper.INSTANCE.resolveTerminalSessionAlt(terminalStateTracker, terminalSolution, idx);
                     if (intVal != null) {
                        int index3 = intVal.intValue();
                        drawContext.fill(index, index2, index + 16, index2 + 16, index3);
                     }

                     String str = TerminalRenderHelper.INSTANCE.formatText(terminalStateTracker, terminalSolution, idx);
                     if (str != null) {
                        String text = str;
                        drawContext.text(MinecraftAccessor.getInstance().font, text, index + 1, index2 + 4, -1);
                     }
                  }
               }
            }
         }
      }
   }
}
