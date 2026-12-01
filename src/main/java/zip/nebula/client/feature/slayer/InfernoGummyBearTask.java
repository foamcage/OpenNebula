package zip.nebula.client.feature.slayer;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.IntRange;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class InfernoGummyBearTask extends SubTaskBase {

    public static final InfernoGummyBearTask INSTANCE = new InfernoGummyBearTask();

    public static final List ITEMS = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);

    public static final long INTERVAL_DURATION = DurationKt.toDuration(1, DurationUnit.HOURS);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.MINUTES);

    public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);

    public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final Regex ACTIVE_EFFECTS_PATTERN = new Regex("(?:\\(\\d+/\\d+\\) )?Active Effects");

    public static final Regex REMAINING_PATTERN = new Regex("Remaining: ([\\d:]+)");

    public static final Regex MATCH_PATTERN = new Regex("You have (\\d+) (?:active|non-god) effects?.*");

    public static InfernoGummyBearTask.StateSnapshot entry;

    public static Instant instant;

    public static Integer count;

    public static Instant secondaryInstant = Instant.Companion.getDISTANT_PAST();

    public static boolean active;

    public static int secondaryCount = -1;

    public static ItemStack itemStack;

    public static final CooldownTimer FALLBACK_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

    public static InfernoGummyBearTask.Direction secondaryEntry = InfernoGummyBearTask.Direction.SUPPLY;

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(str, "You ate a Re-heated Gummy Polar Bear!")) {
            Instant instant2 = System.INSTANCE.now();
            Instant instant3 = instant;
            if (instant == null) {
                instant3 = instant2;
            }
            instant = KotlinStdlib.instantPlus((Instant) ComparisonsKt.maxOf(instant3, instant2), INTERVAL_DURATION);
            NebulaChatLogger.logText("Gummy Bear", "Smoldering Polarization for " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(this.resolveInstant()) + " more minutes");
            if (this.isRunning() && secondaryEntry == InfernoGummyBearTask.Direction.EAT) {
                this.updateGummyBear();
            }
        } else if (Objects.equals(str, "You cleared all of your active effects!")) {
            instant = Instant.Companion.getDISTANT_PAST();
        }
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            this.setRunning(false);
            entry = null;
            HotbarSlotStack.INSTANCE.applyText("gummy-bear");
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            super.stopTask();
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8c630} ({@code Java_zip_nebula_client_IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII}
     * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
    @Override
    public native void startTask(Object obj, Object obj2);

    @Override
    public List getActiveListeners() {
        return ITEMS;
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        } else {
            if (flag) {
                INSTANCE.updateGummyBearAlt(InfernoGummyBearTask.Direction.CONFIRM_MOVE);
            } else {
                INSTANCE.updateGummyBearExtra("Couldn't move the Re-heated Gummy Polar Bear to the hotbar");
            }
            return Unit.INSTANCE;
        }
    }

    private void updateBearTask() {
        if (!this.shouldTaskReady()) {
            if (Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount)), "REHEATED_GUMMY_POLAR_BEAR")) {
                this.updateGummyBear(secondaryCount);
            } else {
                if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
                    this.updateGummyBearExtra("The Re-heated Gummy Polar Bear didn't show up in hotbar slot " + (secondaryCount + 1));
                }
            }
        }
    }

    private void updateGummyBear() {
        if (itemStack == null) {
            this.updateEntry();
        } else {
            HotbarSlotStack.INSTANCE.applyText("gummy-bear");
            this.updateGummyBearAlt(InfernoGummyBearTask.Direction.RESTORE);
        }
    }

    @Subscribe
    private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning() && secondaryEntry == InfernoGummyBearTask.Direction.OPEN_EFFECTS && ACTIVE_EFFECTS_PATTERN.matches(inventoryOpened.getInventory().getText())) {
            this.updateGummyBearAlt(InfernoGummyBearTask.Direction.READ_EFFECTS);
            FALLBACK_TIMEOUT_DURATION.reset();
        }
    }

    private void updateBearTaskSecondary() {
        if (!this.shouldTaskReady()) {
            if (KotlinStdlib.durationCompare(this.resolveInstant(), TIMEOUT_DURATION) > 0) {
                this.updateEntry();
            } else if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "REHEATED_GUMMY_POLAR_BEAR", false, 2, null) == 0) {
                this.consumeGummyBear();
            } else {
                String[] strs = new String[] { "REHEATED_GUMMY_POLAR_BEAR" };
                Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                if (intVal != null) {
                    int idx = intVal;
                    this.updateGummyBear(idx);
                } else {
                    this.updateBearTaskAlt();
                }
            }
        }
    }

    private static final CharSequence resolveText(String str) {
        return NebulaRuntime.parseTextSecondary(str);
    }

    private static final Unit resolveInsufficientcoins(BazaarFailureReason bazaarFailureReason) {
        if (bazaarFailureReason == BazaarFailureReason.INSUFFICIENT_COINS) {
            INSTANCE.updateText("Not enough coins to buy a Re-heated Gummy Polar Bear");
        } else {
            INSTANCE.updateGummyBearExtra("Couldn't buy a Re-heated Gummy Polar Bear (" + bazaarFailureReason + ")");
        }
        return Unit.INSTANCE;
    }

    private long resolveTimestamp(String str) {
        CharSequence text = str;
        String[] strs = new String[] { ":" };
        Iterable iterable = KotlinStdlib.splitStrings(text, strs, false, 0, 6);
        long val = 0L;
        long val2 = val;
        for (Object item : iterable) {
            String text2 = (String) item;
            val2 = val2 * (long) 60 + Long.parseLong(text2);
        }
        return DurationKt.toDuration(val2, DurationUnit.SECONDS);
    }

    private void updateEntry(String str) {
        Function1 callback = entry != null ? entry.getHandler() : null;
        this.stopTask();
        if (callback != null) {
            callback.invoke(str);
        }
    }

    private void updateText(String str) {
        if (KotlinReflectBridge.Duration_isPositive_impl(this.resolveInstant())) {
            this.updateGummyBearExtra(str);
        } else {
            this.updateEntry(str);
        }
    }

    private void updateGummyBear(int idx) {
        this.updateGummyBearAlt(InfernoGummyBearTask.Direction.EAT);
        HotbarSlotStack.INSTANCE.processCount(idx, "gummy-bear", ((kotlin.jvm.functions.Function0) InfernoGummyBearTask::resolveBearTask));
    }

    private void updateEntry() {
        Runnable task = entry != null ? entry.getTask() : null;
        this.stopTask();
        if (task != null) {
            task.run();
        }
    }

    private long resolveInstant() {
        Instant instant2 = instant;
        if (instant == null) {
            instant2 = Instant.Companion.getDISTANT_PAST();
        }
        return KotlinStdlib.instantMinus(instant2, System.INSTANCE.now());
    }

    private void updateBearTaskAlt() {
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        Iterable intRange = new IntRange(0, 7);
        Iterator it = intRange.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (!inventory.getItem(idx).isEmpty()) {
                    continue;
                }
                obj = (Integer) item;
                break;
            }
        int index;
        if (obj != null) {
            index = ((Number)(obj)).intValue();
        } else {
            Integer selectedSlot = inventory.getSelectedSlot();
            int index2 = selectedSlot.intValue();
            Integer intVal = !SkyBlockMenuHelper.INSTANCE.canHandleCount(index2) ? selectedSlot : null;
            index = intVal != null ? intVal : 7;
        }
        secondaryCount = index;
        ItemStack itemStack2 = inventory.getItem(secondaryCount);
        ItemStack stack = !itemStack2.isEmpty() ? itemStack2 : null;
        itemStack = stack != null ? stack.copy() : null;
        this.updateGummyBearAlt(InfernoGummyBearTask.Direction.MOVE);
        String[] strs = new String[] { "REHEATED_GUMMY_POLAR_BEAR" };
        InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ById(strs), secondaryCount, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> InfernoGummyBearTask.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
    }

    private static final CharSequence resolveTextAlt(ItemStack stack) {
        return NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
    }

    public final boolean isItemStack() {
        return !this.isRunning() && (itemStack != null || System.INSTANCE.now().compareTo(secondaryInstant) >= 0 && (instant == null || KotlinStdlib.durationCompare(this.resolveInstant(), TIMEOUT_DURATION) <= 0));
    }

    @Subscribe(priority = 100)
    private void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
        if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
            this.stopIfRunning();
        }
    }

    private boolean shouldItemStack(ItemStack stack) {
        if (itemStack == null) {
            return false;
        } else {
            ItemStack stack2 = itemStack;
            String str = SkyBlockItemUtils.resolveTextSecondary(stack2);
            return str.length() > 0 ? Objects.equals(SkyBlockItemUtils.resolveTextSecondary(stack), str) : ItemStack.isSameItemSameComponents(stack, stack2);
        }
    }

    private void updateGummyBearAlt(InfernoGummyBearTask.Direction direction) {
        if (secondaryEntry != direction) {
            NebulaChatLogger.logText("Gummy Bear", secondaryEntry + " -> " + direction);
        }
        secondaryEntry = direction;
        cooldownTimer.reset();
    }

    public static final Unit resolveEnabledSecondary(boolean flag) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        } else {
            if (flag) {
                INSTANCE.updateGummyBearAlt(InfernoGummyBearTask.Direction.CONFIRM_RESTORE);
            } else {
                INSTANCE.updateCouldnPut();
            }
            return Unit.INSTANCE;
        }
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            switch(secondaryEntry) {
                case OPEN_EFFECTS:
                    if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
                        this.updateGummyBearExtra("/effects didn't open");
                    }
                    break;
                case READ_EFFECTS:
                    if (CooldownTimer.hasElapsedWithDefaults(FALLBACK_TIMEOUT_DURATION, false, 1, null)) {
                        this.refreshGummyBearState();
                    }
                    break;
                case SUPPLY:
                    this.updateBearTaskSecondary();
                    break;
                case CONFIRM_MOVE:
                    this.updateBearTask();
                    break;
                case EAT:
                    if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
                        this.updateGummyBearExtra("The Re-heated Gummy Polar Bear wasn't eaten");
                    }
                    break;
                case RESTORE:
                    if (!this.shouldTaskReady()) {
                        this.updateBearTaskExtra();
                    }
                    break;
                case CONFIRM_RESTORE:
                    this.updateSecondaryCount();
                case BUY:
                case MOVE:
                case RESTORING:
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    @Subscribe
    private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getPreviousReason() == MacroInterruptType.GUMMY_BEAR) {
            this.stopIfRunning();
        }
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
    }

    private boolean shouldTaskReady() {
        return MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen);
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xf8c630}
     * JNI Export: {@code Java_zip_nebula_client_IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII__00024obliqa}
     * Original Class: {@code zip/nebula/client/IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII}
     */
    private static native void $obliqa();

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8c630} ({@code Java_zip_nebula_client_IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII}
     * @jniSymbol {@code IIlIIIIIllIllIlllllIlIIllllIIIIIllllIlllIIllllIIlIlIIIlIIlIIllll}
    */
    public native void executeGummyBearStep(Unit unit, InfernoGummyBearTask.StateSnapshot stateSnapshot);

    public static final boolean canHandleInfernoGummy(InfernoGummyBearTask infernoGummyBearTask, ItemStack stack) {
        return infernoGummyBearTask.shouldItemStack(stack);
    }

    private static final void updateBearTaskFallback() {
        if (INSTANCE.isRunning()) {
            INSTANCE.updateGummyBearAlt(InfernoGummyBearTask.Direction.SUPPLY);
        }
    }

    public static final Unit resolveBearTask() {
        if (INSTANCE.isRunning()) {
            InputController.INSTANCE.rightClick();
        }
        return Unit.INSTANCE;
    }

    private void updateBearTaskExtra() {
        this.updateGummyBearAlt(InfernoGummyBearTask.Direction.RESTORING);
        InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) (_a0) -> InfernoGummyBearTask.canHandleInfernoGummy((InfernoGummyBearTask) (this), ((ItemStack) _a0)))), secondaryCount, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> InfernoGummyBearTask.resolveEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8c630} ({@code Java_zip_nebula_client_IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII}
     * @jniSymbol {@code IIlIlIIlllIIllIIIllIllIlIIIIIlllIllIlIIIIlllllIIlIIlIIlIIllllIlI}
    */
    private final native void refreshGummyBearState();

    @Subscribe
    private void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        Integer intVal = null;
        Integer intVal2 = null;
        if (tabListUpdateEvent.isSecondaryEnabled()) {
            Component primaryDisplayComponent = tabListUpdateEvent.getPrimaryDisplayComponent();
            if (primaryDisplayComponent != null) {
                String text = primaryDisplayComponent.getString();
                if (text != null) {
                    List list = StringsKt.lines(text);
                    if (list != null) {
                        Iterator it = list.iterator();
                        intVal = null;
                        while (it.hasNext()) {
                            label59: {
                                String str = (String) it.next();
                                MatchResult match = MATCH_PATTERN.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
                                if (match != null) {
                                    List groups = match.getGroupValues();
                                    if (groups != null) {
                                        String text2 = (String) groups.get(1);
                                        if (text2 != null) {
                                            intVal2 = Integer.parseInt(text2);
                                            break label59;
                                        }
                                    }
                                }
                                intVal2 = null;
                            }
                            Integer intVal3 = intVal2;
                            if (intVal3 != null) {
                                intVal = intVal3;
                                break;
                            }
                        }
                        if (intVal != null) {
                            int idx = intVal;
                            Integer intVal4 = count;
                            count = idx;
                            if (idx == 0) {
                                instant = Instant.Companion.getDISTANT_PAST();
                            } else if (intVal4 != null && idx < intVal4 && KotlinReflectBridge.Duration_isPositive_impl(this.resolveInstant())) {
                                instant = null;
                            }
                            return;
                        }
                    }
                }
            }
        }
    }

    private void updateGummyBearExtra(String str) {
        NebulaChatLogger.processTextPrimary("Gummy Bear", str + ", trying again in " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(ALT_TIMEOUT_DURATION) + " minutes");
        secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), ALT_TIMEOUT_DURATION);
        this.updateGummyBear();
    }

    @Subscribe
    private void onStopped(MacroLifecycleEvent.Stopped stopped) {
        itemStack = null;
    }

    private void updateCouldnPut() {
        this.updateEntry("Couldn't put the " + NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString()) + " back in hotbar slot " + (secondaryCount + 1));
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8c630} ({@code Java_zip_nebula_client_IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIIllllIIIIIlIIIllIIIlIIllIlIlllIIIIllIlIIlIIIllIIIIlIlIIIllllII}
     * @jniSymbol {@code IIIIlIIIlIIlIIlIIlIIllIllllIIlIIIllIIlIllIIlIIlIlIlIlIllllIIIIIl}
    */
    private final native void consumeGummyBear();

    private void updateSecondaryCount() {
        if (this.shouldItemStack(MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount))) {
            itemStack = null;
            this.updateEntry();
        } else {
            if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
                this.updateCouldnPut();
            }
        }
    }

    public static enum Direction {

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

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }


    public static final class StateSnapshot {

        public final double amount;

        public final Runnable task;

        public final Function1 handler;


        public final Function1 getHandler() {
            return this.handler;
        }

        public final double getAmount() {
            return this.amount;
        }

        public StateSnapshot(double amount2, Runnable task2, Function1 handler2) {
            this.amount = amount2;
            this.task = task2;
            this.handler = handler2;
        }

        public final Runnable getTask() {
            return this.task;
        }
    }

    
}
