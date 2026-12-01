package zip.nebula.client.feature.economy.bazaar;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SignInputHelper;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class BazaarAutomationManager extends SubTaskBase {

    public static final BazaarAutomationManager INSTANCE;

    public static final Regex AMOUNT_LORE_REGEX;

    public static final Regex PRICE_LORE_REGEX;

    public static int maxPriceUnits;

    public static BazaarTarget activeTarget;

    public static BazaarSettings activeSettings;

    public static BazaarTaskPhase state;

    public static final CooldownTimer ACTION_COOLDOWN;

    public static int retryCount;

    public static Function0 afterCloseCallback;

    public static final CooldownTimer CONFIRMATION_TIMEOUT;

    public static boolean waitingCompactorBack;

    public static int compactorBaselineCount;


    public void startOrUpdate(BazaarTarget bazaarTarget, BazaarSettings bazaarSettings) {
        if (!this.isRunning()) {
            this.start(bazaarTarget, bazaarSettings);
        } else {
            NebulaChatLogger.logText("Bazaar", "Already running, updating settings for " + bazaarTarget.getItemName());
            activeSettings = bazaarSettings;
        }
    }

    public final void retryAction(String str) {
        NebulaChatLogger.logText("Bazaar", "Retrying (attempt " + retryCount + "): " + str);
        this.transitionState(BazaarTaskPhase.NONE);
        int idx = retryCount++;
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        NebulaChatLogger.processTextSecondary("Bazaar", str);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(ACTION_COOLDOWN, false, 1, null) && activeTarget != null) {
            if (retryCount >= 3) {
                failActionDefault(this, "Failed to complete Bazaar action for " + activeTarget.getItemName() + " after multiple attempts.", null, false, 6, null);
            } else {
                switch(state) {
                    case NONE:
                        NebulaChatLogger.logText("Bazaar", "Starting");
                        this.transitionState(BazaarTaskPhase.OPEN_BZ);
                        break;
                    case OPEN_BZ:
                        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                        if ((textAlt != null) && (textAlt.startsWith("Bazaar \u279c"))) {
                            NebulaChatLogger.logText("Bazaar", "Bazaar container detected");
                            this.transitionState(BazaarTaskPhase.ACTION);
                        } else if (MinecraftAccessor.getInstance().gui.screen() instanceof ContainerScreen) {
                            NebulaChatLogger.logText("Bazaar", "Closing non-Bazaar container: " + SkyBlockMenuHelper.INSTANCE.getTextAlt());
                            this.transitionState(BazaarTaskPhase.NONE);
                            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        } else {
                            NebulaChatLogger.logText("Bazaar", "Opening bazaar for " + activeTarget.getItemName());
                            NebulaChatLogger.valueWithDefaults("/bz " + activeTarget.getItemName(), false, 2, null);
                            ACTION_COOLDOWN.reset();
                        }
                        break;
                    case ACTION:
                        NebulaChatLogger.logText("Bazaar", "Performing action: " + activeTarget.getType());
                        this.stepActiveMenu();
                        break;
                    case WAITING_CONFIRMATION:
                        if (this.handleConfirmMenu()) {
                            return;
                        }
                        if (CooldownTimer.hasElapsedWithDefaults(CONFIRMATION_TIMEOUT, false, 1, null)) {
                            NebulaChatLogger.logText("Bazaar", "Confirmation timeout elapsed");
                            this.retryAction("Bazaar confirmation not received, retrying.");
                        }
                        break;
                    case CLOSE_BZ:
                        NebulaChatLogger.logText("Bazaar", "Closing bazaar container");
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        Function0 action = afterCloseCallback;
                        afterCloseCallback = null;
                        if (action != null) {
                            action.invoke();
                        }
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
    }

    private boolean clickSlotMatchingAny(String... strs) {
        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallbackAlt(ArraysKt.toList(strs));
        if (intVal != null) {
            int idx = intVal;
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            String str;
            label18: {
                if (activeTarget != null) {
                    str = activeTarget.getItemName();
                    if (str != null) {
                        break label18;
                    }
                }
                str = "nothing";
            }
            NebulaChatLogger.logText("Bazaar", "Resetting (was targeting " + str + ")");
            this.setRunning(false);
            activeTarget = null;
            activeSettings = null;
            this.transitionState(BazaarTaskPhase.NONE);
            retryCount = 0;
            afterCloseCallback = null;
            waitingCompactorBack = false;
            compactorBaselineCount = 0;
            super.stopTask();
        }
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.start((BazaarTarget) obj, (BazaarSettings) obj2);
    }

    private boolean hasInstantActionButton() {
        String[] strs = new String[] { (activeTarget != null ? activeTarget.getType() : null) == BazaarOrderSide.BUY ? "Buy Instantly" : "Sell Instantly" };
        return SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs) != null;
    }

    private void handleCompactorBuy(String str) {
        if (activeSettings != null) {
            BazaarCompactorMode compactorMode = activeSettings.getCompactorMode();
            if (compactorMode != null) {
                BazaarCompactorMode bazaarCompactorMode = compactorMode;
                int idx = this.countInventoryItems(bazaarCompactorMode.getTargetItemName(), bazaarCompactorMode.getTargetItemId());
                if (idx >= bazaarCompactorMode.getTargetAmount()) {
                    completeActionDefault(this, "Compactor mode bought enough " + bazaarCompactorMode.getTargetItemName() + ".", false, 2, null);
                    return;
                }
                if (!Objects.equals(str, "Confirm") && !Objects.equals(str, "Confirm Instant Buy")) {
                    if (!waitingCompactorBack) {
                        String sourceItemName = bazaarCompactorMode.getSourceItemName();
                        if (sourceItemName == null) {
                            sourceItemName = activeTarget.getItemName();
                        }
                        int index = this.computeFreeCapacityForItem(sourceItemName, bazaarCompactorMode.getSourceItemId());
                        if (index < bazaarCompactorMode.getSourceItemsPerTarget()) {
                            if (idx > 0) {
                                completeActionDefault(this, "Compactor mode bought partial " + bazaarCompactorMode.getTargetItemName() + ".", false, 2, null);
                            } else {
                                failActionDefault(this, "Not enough inventory space for compactor mode.", BazaarFailureReason.INSUFFICIENT_SPACE, false, 4, null);
                            }
                            return;
                        }
                        String[] strs = new String[] { "Fill my inventory!" };
                        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
                        if (intVal != null) {
                            boolean flag = SkyBlockMenuHelper.INSTANCE.getCountSecondary() < 3;
                            if (flag) {
                                String[] strs2 = new String[] { "Buy a stack!" };
                                if (!this.clickSlotMatchingAny(strs2)) {
                                    this.retryAction("Buy a stack button not found, retrying compactor buy.");
                                    return;
                                }
                            } else {
                                SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal, ClickAction.PRIMARY, ContainerInput.PICKUP);
                                compactorBaselineCount = idx;
                                waitingCompactorBack = true;
                            }
                            ACTION_COOLDOWN.reset();
                            return;
                        }
                        strs = new String[] { "Buy Instantly" };
                        if (this.clickSlotMatchingAny(strs)) {
                            ACTION_COOLDOWN.reset();
                            return;
                        }
                        if (str.startsWith("Bazaar \u279c")) {
                            String[] strs3 = new String[] { activeTarget.getItemName() };
                            Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs3);
                            if (intVal2 != null) {
                                int index2 = intVal2;
                                NebulaChatLogger.logText("Bazaar", "Clicking item " + activeTarget.getItemName() + " at slot " + index2);
                                SkyBlockMenuHelper.INSTANCE.updateCountAlt(index2, ClickAction.PRIMARY, ContainerInput.PICKUP);
                                ACTION_COOLDOWN.reset();
                                return;
                            }
                            this.retryAction("Item not found, retrying compactor buy.");
                            return;
                        }
                        if (this.hasInstantActionButton()) {
                            this.clickInstantActionButton();
                            return;
                        }
                        this.retryAction("Compactor buy controls not found, retrying.");
                        return;
                    }
                    String sourceItemName2 = bazaarCompactorMode.getSourceItemName();
                    if (sourceItemName2 == null) {
                        sourceItemName2 = activeTarget.getItemName();
                    }
                    int index3 = this.computeFreeCapacityForItem(sourceItemName2, bazaarCompactorMode.getSourceItemId());
                    if (index3 >= bazaarCompactorMode.getSourceItemsPerTarget()) {
                        String[] strs4 = new String[] { "Go Back" };
                        if (this.clickSlotMatchingAny(strs4)) {
                            waitingCompactorBack = false;
                            ACTION_COOLDOWN.reset();
                        }
                        return;
                    }
                    if (idx > 0 && idx > compactorBaselineCount) {
                        completeActionDefault(this, "Compactor mode bought partial " + bazaarCompactorMode.getTargetItemName() + ".", false, 2, null);
                    } else {
                        failActionDefault(this, "Compactor mode could not create " + bazaarCompactorMode.getTargetItemName() + ".", BazaarFailureReason.INSUFFICIENT_SPACE, false, 4, null);
                    }
                    return;
                }
                String[] strs5 = new String[] { "Confirm", "Custom Amount" };
                if (!this.clickSlotMatchingAny(strs5)) {
                    this.retryAction("Confirm button not found, retrying compactor buy.");
                    return;
                }
                ACTION_COOLDOWN.reset();
                return;
            }
        }
    }

    public static boolean getDefaultGuardState() {
        return true;
    }

    private boolean handleConfirmMenu() {
        if (!Objects.equals(SkyBlockMenuHelper.INSTANCE.getTextAlt(), "Confirm")) {
            return false;
        } else {
            Object items = SkyBlockMenuHelper.INSTANCE.getItems();
            if (items == null) {
                this.retryAction("Bazaar confirmation inventory not detected, retrying.");
                return true;
            } else {
                List list = ((List) items);
                Iterable iterable = CollectionsKt.withIndex(list);
                Iterator it = iterable.iterator();
                items = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        IndexedValue indexed = (IndexedValue) obj;
                        ItemStack stack = (ItemStack) indexed.component2();
                        if (!StringsKt.contains(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), "Confirm", true)) {
                            continue;
                        }
                        items = obj;
                        break;
                    }
                Object indexed2 = (items);
                Integer intVal = indexed2 != null ? ((IndexedValue) indexed2).getIndex() : null;
                if (intVal == null) {
                    NebulaChatLogger.logText("Bazaar", "Confirmation warning still on cooldown");
                    ACTION_COOLDOWN.reset();
                    return true;
                } else {
                    NebulaChatLogger.logText("Bazaar", "Clicking confirmation at slot " + intVal);
                    SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal, ClickAction.PRIMARY, ContainerInput.PICKUP);
                    CONFIRMATION_TIMEOUT.reset();
                    ACTION_COOLDOWN.reset();
                    return true;
                }
            }
        }
    }

    public static final Unit finishAfterCloseSuccess(String str, Runnable task) {
        INSTANCE.stopTask();
        NebulaChatLogger.processTextAlternate("Bazaar", str);
        if (task != null) {
            task.run();
        }
        return Unit.INSTANCE;
    }

    public final void failAction(String str, BazaarFailureReason bazaarFailureReason, boolean flag) {
        NebulaChatLogger.logText("Bazaar", "Failing: " + str + " (reason=" + bazaarFailureReason + ", closeInventory=" + flag + ")");
        Function1 callback = activeSettings != null ? activeSettings.getFailCallback() : null;
        if (!flag) {
            this.stopTask();
            NebulaChatLogger.processTextSecondary("Bazaar", str);
            if (callback != null) {
                callback.invoke(bazaarFailureReason);
            }
        } else {
            afterCloseCallback = ((kotlin.jvm.functions.Function0) () -> BazaarAutomationManager.finishAfterCloseFailure(str, callback, bazaarFailureReason));
            this.transitionState(BazaarTaskPhase.CLOSE_BZ);
        }
    }


    public final void completeAction(String str, boolean flag) {
        NebulaChatLogger.logText("Bazaar", "Completing: " + str + " (closeInventory=" + flag + ")");
        Runnable task = activeSettings != null ? activeSettings.getCallback() : null;
        if (!flag) {
            this.stopTask();
            NebulaChatLogger.processTextAlternate("Bazaar", str);
            if (task != null) {
                task.run();
            }
        } else {
            afterCloseCallback = ((kotlin.jvm.functions.Function0) () -> BazaarAutomationManager.finishAfterCloseSuccess(str, task));
            this.transitionState(BazaarTaskPhase.CLOSE_BZ);
        }
    }


    private void clickInstantActionButton() {
        String str = activeTarget.getType() == BazaarOrderSide.BUY ? "Buy Instantly" : "Sell Instantly";
        String[] strs = new String[] { str };
        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
        if (intVal != null) {
            int idx = intVal;
            NebulaChatLogger.logText("Bazaar", "Clicking " + str + " at slot " + idx);
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
            ACTION_COOLDOWN.reset();
        } else {
            this.retryAction(str + " button not found, retrying.");
        }
    }

    public static void failActionDefault(BazaarAutomationManager bazaarAutomationManager, String str, BazaarFailureReason bazaarFailureReason, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            bazaarFailureReason = BazaarFailureReason.UNKNOWN;
        }
        if ((idx & 4) != 0) {
            flag = true;
        }
        bazaarAutomationManager.failAction(str, bazaarFailureReason, flag);
    }

    private void transitionState(BazaarTaskPhase bazaarTaskPhase) {
        state = bazaarTaskPhase;
        ACTION_COOLDOWN.reset();
    }

    private int countInventoryItems(String str, String str2) {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        int idx = 0;
        for (Object item : itemsFallback) {
            ItemStack stack = (ItemStack) item;
            int index = INSTANCE.matchesItem(stack, str, str2) ? stack.getCount() : 0;
            idx += index;
        }
        return idx;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.isRunning()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            NebulaChatLogger.logText("Bazaar", "Chat received: " + str);
            if (str.startsWith("[Bazaar] Bought") && (activeTarget != null ? activeTarget.getType() : null) == BazaarOrderSide.BUY && (activeSettings != null ? activeSettings.getCompactorMode() : null) == null) {
                completeActionDefault(this, "Successfully bought " + (activeTarget != null ? activeTarget.getAmount() : null) + "x " + (activeTarget != null ? activeTarget.getItemName() : null), false, 2, null);
            } else if (str.startsWith("[Bazaar] Bought") && (activeTarget != null ? activeTarget.getType() : null) == BazaarOrderSide.BUY && (activeSettings != null ? activeSettings.getCompactorMode() : null) != null) {
                ACTION_COOLDOWN.reset();
            } else if (str.startsWith("[Bazaar] Sold") && (activeTarget != null ? activeTarget.getType() : null) == BazaarOrderSide.SELL) {
                completeActionDefault(this, "Successfully sold " + (activeTarget != null ? activeTarget.getAmount() : null) + "x " + (activeTarget != null ? activeTarget.getItemName() : null), false, 2, null);
            } else if (StringsKt.startsWith(str, "[Bazaar] There are no Sell Offers", true)) {
                String text;
                label172: {
                    if (activeTarget != null) {
                        text = activeTarget.getItemName();
                        if (text != null) {
                            break label172;
                        }
                    }
                    text = "unknown item";
                }
                failActionDefault(this, "No sell offers available for " + text, BazaarFailureReason.NO_SELL_OFFERS, false, 4, null);
            } else if (!Objects.equals(str, "[Bazaar] You cannot afford this!") && !str.startsWith("You don't have enough")) {
                if (str.startsWith("[Bazaar] You don't have enough inventory space")) {
                    BazaarCompactorMode bazaarCompactorMode = activeSettings != null ? activeSettings.getCompactorMode() : null;
                    if (bazaarCompactorMode != null && this.countInventoryItems(bazaarCompactorMode.getTargetItemName(), bazaarCompactorMode.getTargetItemId()) > 0) {
                        completeActionDefault(this, "Compactor mode bought partial " + bazaarCompactorMode.getTargetItemName() + ".", false, 2, null);
                    } else {
                        String text2;
                        label152: {
                            if (activeTarget != null) {
                                text2 = activeTarget.getItemName();
                                if (text2 != null) {
                                    break label152;
                                }
                            }
                            text2 = "unknown item";
                        }
                        failActionDefault(this, "Not enough inventory space to buy " + text2, BazaarFailureReason.INSUFFICIENT_SPACE, false, 4, null);
                    }
                } else if (str.startsWith("You can't use this when the server") || str.startsWith("This server is too laggy") || str.startsWith("You need SkyBlock Level 7") || str.startsWith("[Bazaar] No items could be matched to buyers") || str.startsWith("[Bazaar] You don't have enough of an item in your inventories")) {
                    failActionDefault(this, "Server error", BazaarFailureReason.SERVER_ERROR, false, 4, null);
                } else if (str.startsWith("You need the Cookie Buff to use this feature!")) {
                    failActionDefault(this, "Booster Cookie is not active.", BazaarFailureReason.COOKIE_INACTIVE, false, 4, null);
                }
            } else {
                String text3;
                label163: {
                    if (activeTarget != null) {
                        text3 = activeTarget.getItemName();
                        if (text3 != null) {
                            break label163;
                        }
                    }
                    text3 = "unknown item";
                }
                failActionDefault(this, "Insufficient coins to buy " + text3, BazaarFailureReason.INSUFFICIENT_COINS, false, 4, null);
            }
        }
    }

    public final BazaarTarget getActiveTarget() {
        return activeTarget;
    }

    public static void completeActionDefault(BazaarAutomationManager bazaarAutomationManager, String str, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        bazaarAutomationManager.completeAction(str, flag);
    }

    private boolean validatePriceFromLore(ItemStack stack) {
        Object obj = null;
        Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
        String str = "Bazaar";
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            String text = (String) item;
            list.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(text)).toString());
        }
        NebulaChatLogger.logText(str, "Price checking item lore: " + (List) list);
        iterable = SkyBlockItemUtils.resolveItems(stack);
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            Iterator it = iterable.iterator();
            matched = false;
            while (it.hasNext()) {
                Object item2 = it.next();
                String text2 = (String) item2;
                if (Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(text2)).toString(), "You don't have enough Coins!")) {
                    matched = true;
                    break;
                }
            }
        }
        if (matched) {
            String text3;
            label75: {
                if (activeTarget != null) {
                    text3 = activeTarget.getItemName();
                    if (text3 != null) {
                        break label75;
                    }
                }
                text3 = "unknown item";
            }
            failActionDefault(this, "Insufficient coins to buy " + text3, BazaarFailureReason.INSUFFICIENT_COINS, false, 4, null);
            return false;
        } else {
            Iterable iterable2 = SkyBlockItemUtils.resolveItems(stack);
            Iterator it2 = iterable2.iterator();
            obj = null;
            while (it2.hasNext()) {
                    Object item3 = it2.next();
                    String text4 = (String) item3;
                    if (!StringsKt.trim(NebulaRuntime.parseTextSecondary(text4)).toString().startsWith("Price:")) {
                        continue;
                    }
                    obj = item3;
                    break;
                }
            String text5 = (String) obj;
            if (text5 == null) {
                NebulaChatLogger.logText("Bazaar", "No price line found in lore");
                this.retryAction("Could not determine price per item, retrying auto buy.");
                return false;
            } else {
                String text6 = StringsKt.trim(NebulaRuntime.parseTextSecondary(text5)).toString();
                MatchResult match = KotlinStringUtils.regexFind(PRICE_LORE_REGEX, text6);
                if (match != null) {
                    List groups = match.getGroupValues();
                    if (groups != null) {
                        String text7 = (String) groups.get(1);
                        if (text7 != null) {
                            String text8 = text7.replace(",", "");
                            if (text8 != null) {
                                double value = Double.parseDouble(text8);
                                Object item4 = maxPriceUnits > 0 ? maxPriceUnits * 100000 : "none";
                                NebulaChatLogger.logText("Bazaar", "Price per item: " + value + ", maxPrice limit: " + item4);
                                if (maxPriceUnits > 0 && value > (double) (maxPriceUnits * 100000)) {
                                    int idx = maxPriceUnits * 100000;
                                    failActionDefault(this, "Total price (" + value + ") exceeds limit of " + idx + ".", BazaarFailureReason.PRICE_LIMIT, false, 4, null);
                                    return false;
                                }
                                return true;
                            }
                        }
                    }
                }
                NebulaChatLogger.logText("Bazaar", "Price regex did not match: " + text6);
                this.retryAction("Could not determine price per item, retrying auto buy.");
                return false;
            }
        }
    }

    static {
        if (!getDefaultGuardState()) {
        }
        INSTANCE = new BazaarAutomationManager();
        AMOUNT_LORE_REGEX = new Regex("Amount: ([\\d,]+)x");
        PRICE_LORE_REGEX = new Regex("^Price:\\s(\\d{1,3}(?:,\\d{3})*(?:\\.\\d+)?)\\scoins$");
        state = BazaarTaskPhase.NONE;
        ACTION_COOLDOWN = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);
        CONFIRMATION_TIMEOUT = new CooldownTimer(DurationKt.toDuration(3500, DurationUnit.MILLISECONDS));
    }

    private void selectBuyAmount() {
        Pair pair = null;
        NebulaChatLogger.logText("Bazaar", "Amount selector - looking for amount " + activeTarget.getAmount());
        Object items = SkyBlockMenuHelper.INSTANCE.getItems();
        if (items == null) {
            this.retryAction("Bazaar inventory not detected, retrying auto buy.");
        } else {
            List list = ((List) items);
            Iterable iterable = CollectionsKt.withIndex(list);
            int idx = 0;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                IndexedValue indexed = (IndexedValue) item;
                int index = indexed.component1();
                ItemStack stack = (ItemStack) indexed.component2();
                Iterable iterable2 = SkyBlockItemUtils.resolveItems(stack);
                Iterator it = iterable2.iterator();
                items = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String str = (String) obj;
                    if (StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString().startsWith("Amount:")) {
                        items = obj;
                        break;
                    }
                }
                Object text = (items);
                label131: if ((java.lang.String)(items) != null) {
                    String text2 = ((String) text);
                    String text3 = StringsKt.trim(NebulaRuntime.parseTextSecondary(text2)).toString();
                    MatchResult match = KotlinStringUtils.regexFind(AMOUNT_LORE_REGEX, text3);
                    if (match != null) {
                        items = match.getGroupValues();
                        if (items != null) {
                            String text4 = (String) ((List) items).get(1);
                            if (text4 != null) {
                                String text5 = text4.replace(",", "");
                                if (text5 != null) {
                                    Integer parsedInt = StringsKt.toIntOrNull(text5);
                                    if (parsedInt != null) {
                                        int index2 = parsedInt.intValue();
                                        pair = TuplesKt.to(index, index2);
                                        break label131;
                                    }
                                }
                            }
                        }
                    }
                    pair = null;
                } else {
                    pair = null;
                }
                if (pair != null) {
                    Pair pair2 = pair;
                    list2.add(pair2);
                }
            }
            Map map = MapsKt.toMap((List) list2);
            NebulaChatLogger.logText("Bazaar", "Available amounts: " + map);
            String[] strs = new String[] { "Custom Amount" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            Iterable entries = map.entrySet();
            Iterator it2 = entries.iterator();
            items = null;
            while (it2.hasNext()) {
                Object item2 = it2.next();
                Entry entry = (Entry) item2;
                int index3 = ((Number) entry.getValue()).intValue();
                Integer amount = activeTarget.getAmount();
                if (amount != null && index3 == amount) {
                    items = item2;
                    break;
                }
            }
            Entry entry2 = (Entry) items;
            int index4;
            if ((Entry) items != null) {
                index4 = ((Number) entry2.getKey()).intValue();
            } else {
                if (intVal == null) {
                    this.retryAction("Custom Amount button not found, retrying auto buy.");
                    return;
                }
                index4 = intVal;
            }
            idx = index4;
            NebulaChatLogger.logText("Bazaar", "Selected slot " + idx + " (custom=" + (intVal != null && idx == intVal) + ")");
            if (intVal != null && idx == intVal || this.validatePriceFromLore((ItemStack) list.get(idx))) {
                SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
                if (intVal != null && idx == intVal) {
                    ACTION_COOLDOWN.reset();
                } else {
                    this.transitionState(BazaarTaskPhase.WAITING_CONFIRMATION);
                    CONFIRMATION_TIMEOUT.reset();
                }
            }
        }
    }

    public static final Unit finishAfterCloseFailure(String str, Function1 callback, BazaarFailureReason bazaarFailureReason) {
        INSTANCE.stopTask();
        NebulaChatLogger.processTextSecondary("Bazaar", str);
        if (callback != null) {
            callback.invoke(bazaarFailureReason);
        }
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        if (this.isRunning() && state != BazaarTaskPhase.NONE && state != BazaarTaskPhase.CLOSE_BZ && state != BazaarTaskPhase.WAITING_CONFIRMATION && screenOpenEvent.getScreen() == null && !(MinecraftAccessor.getInstance().gui.screen() instanceof AbstractSignEditScreen) && MinecraftAccessor.getInstance().gui.screen() != null) {
            String str;
            BazaarTaskPhase bazaarTaskPhase;
            label33: {
                bazaarTaskPhase = state;
                Screen screen = MinecraftAccessor.getInstance().gui.screen();
                if (screen != null) {
                    Class classVal = screen.getClass();
                    if (classVal != null) {
                        str = classVal.getSimpleName();
                        break label33;
                    }
                }
                str = null;
            }
            NebulaChatLogger.logText("Bazaar", "Screen closed unexpectedly (state=" + bazaarTaskPhase + ", screen=" + str + ")");
            NebulaChatLogger.processText("Bazaar forcefully closed");
            this.stopTask();
        }
    }

    public void start(BazaarTarget bazaarTarget, BazaarSettings bazaarSettings) {
        String itemName = bazaarTarget.getItemName();
        BazaarOrderSide type = bazaarTarget.getType();
        Integer amount = bazaarTarget.getAmount();
        String str = itemName;
        NebulaChatLogger.logText("Bazaar", "Starting: " + str + " x" + amount + " (" + type + ")");
        this.stopIfRunning();
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            failActionDefault(this, "Booster Cookie is not active.", BazaarFailureReason.COOKIE_INACTIVE, false, 4, null);
        } else {
            activeSettings = bazaarSettings;
            activeTarget = bazaarTarget;
            this.setRunning(true);
            NebulaChatLogger.logText("Bazaar", "Started successfully");
        }
    }

    private void confirmCustomBuy() {
        NebulaChatLogger.logText("Bazaar", "Confirm buy screen");
        String[] strs = new String[] { "Custom Amount" };
        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
        if (intVal != null) {
            int idx = intVal;
            List items = SkyBlockMenuHelper.INSTANCE.getItems();
            if (this.validatePriceFromLore((ItemStack) items.get(idx))) {
                NebulaChatLogger.logText("Bazaar", "Clicking Custom Amount at slot " + idx);
                SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
                this.transitionState(BazaarTaskPhase.WAITING_CONFIRMATION);
                CONFIRMATION_TIMEOUT.reset();
            }
        } else {
            this.retryAction("Confirm Buy button not found, retrying auto buy.");
        }
    }

    private int computeFreeCapacityForItem(String str, String str2) {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        int idx = 0;
        for (Object item : itemsFallback) {
            ItemStack stack = (ItemStack) item;
            int index = stack.isEmpty() ? 64 : (INSTANCE.matchesItem(stack, str, str2) ? 64 - stack.getCount() : 0);
            idx += index;
        }
        return idx;
    }

    private boolean matchesItem(ItemStack stack, String str, String str2) {
        return str2 != null && StringsKt.equals(SkyBlockItemUtils.resolveText(stack), str2, true) || StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true);
    }

    private void stepActiveMenu() {
        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (textAlt == null) {
            this.retryAction("Bazaar inventory not detected, retrying.");
        } else {
            String str = textAlt;
            CharSequence text = str;
            Regex regex = new Regex("[^\\x00-\\x7F\u279c] ");
            String text2 = "";
            str = regex.replace(text, text2);
            NebulaChatLogger.logText("Bazaar", "Specific item - inventory: " + str + ", target: " + activeTarget.getItemName());
            if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractSignEditScreen) {
                NebulaChatLogger.logText("Bazaar", "Writing amount " + activeTarget.getAmount() + " to sign");
                String[] strs = new String[] { String.valueOf(activeTarget.getAmount()) };
                SignInputHelper.INSTANCE.setTextArray(strs);
                MinecraftAccessor.getInstance().gui.screen().onClose();
                ACTION_COOLDOWN.reset();
            } else if ((activeSettings != null ? activeSettings.getCompactorMode() : null) != null) {
                this.handleCompactorBuy(str);
            } else {
                if (this.hasInstantActionButton()) {
                    this.clickInstantActionButton();
                } else if (str.startsWith("Bazaar \u279c")) {
                    String[] strs2 = new String[] { activeTarget.getItemName() };
                    Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs2);
                    if (intVal == null) {
                        this.retryAction("Item not found, retrying.");
                        return;
                    }
                    int idx = intVal;
                    NebulaChatLogger.logText("Bazaar", "Clicking item " + activeTarget.getItemName() + " at slot " + idx);
                    SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
                    ACTION_COOLDOWN.reset();
                } else if (Objects.equals(str, "Confirm Instant Buy")) {
                    this.confirmCustomBuy();
                } else {
                    String[] strs3 = new String[] { "Custom Amount" };
                    if (SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs3) != null) {
                        this.selectBuyAmount();
                    }
                }
            }
        }
    }

    public static enum BazaarTaskPhase {
       NONE,
       OPEN_BZ,
       ACTION,
       WAITING_CONFIRMATION,
       CLOSE_BZ;

       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
