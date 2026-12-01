package zip.nebula.client.feature.economy.bazaar;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.misc.general.AutoSellSource;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BazaarInstantSeller extends SubTaskBase {

    public static final BazaarInstantSeller INSTANCE = new BazaarInstantSeller();

    public static BazaarInstantSellSettings activeSettings;

    public static final ArrayDeque pendingSources = new ArrayDeque();

    public static final Map sourceClickCounts = new LinkedHashMap();

    public static AutoSellSource currentSource;

    public static int openAttempts;

    public static boolean needsReopen;

    public static boolean ignoringSelfClose;

    public static Integer activeContainerId;

    public static final CooldownTimer clickDelayTimer = new CooldownTimer(KotlinStdlib.durationZero());

    public static final CooldownTimer menuOpenTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

    private void resetMenuWait() {
        activeContainerId = null;
        menuOpenTimer.reset();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.isRunning()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (!str.startsWith("[Bazaar] No items could be matched to buyers") && !str.startsWith("[Bazaar] You don't have enough of an item in your inventories")) {
                if (str.startsWith("You can't use this when the server") || str.startsWith("This server is too laggy") || str.startsWith("You need SkyBlock Level 7")) {
                    this.failSell("Server error: " + str, BazaarFailureReason.SERVER_ERROR);
                } else if (str.startsWith("You need the Cookie Buff to use this feature!")) {
                    this.failSell("Booster Cookie is not active.", BazaarFailureReason.COOKIE_INACTIVE);
                }
            } else {
                NebulaChatLogger.logText("Bazaar", "Nothing sellable from " + (currentSource != null ? this.formatSourceName(currentSource) : null) + ": " + str);
                if (currentSource != null) {
                    AutoSellSource autoSellSource = currentSource;
                    ArrayDeque arrayDeque = pendingSources;
                    arrayDeque.remove(autoSellSource);
                }
                Integer openContainerId = this.getOpenContainerId();
                if (activeContainerId == null && !needsReopen && openContainerId != null) {
                    this.trackOpenedMenu(openContainerId);
                }
            }
        }
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            this.setRunning(false);
            activeSettings = null;
            pendingSources.clear();
            sourceClickCounts.clear();
            currentSource = null;
            openAttempts = 0;
            needsReopen = false;
            ignoringSelfClose = false;
            activeContainerId = null;
            super.stopTask();
        }
    }

    private void trackOpenedMenu(int idx) {
        long val;
        CooldownTimer cooldownTimer;
        label16: {
            activeContainerId = idx;
            cooldownTimer = clickDelayTimer;
            if (activeSettings != null) {
                Function0 clickDelay = activeSettings.getClickDelay();
                if (clickDelay != null) {
                    val = KotlinStdlib.durationUnbox((Duration) clickDelay.invoke());
                    break label16;
                }
            }
            val = KotlinStdlib.durationZero();
        }
        cooldownTimer.setBaseDuration(val);
        clickDelayTimer.reset();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.startInstantSell((Set) obj, (BazaarInstantSellSettings) obj2);
    }

    public void startInstantSell(Set set, BazaarInstantSellSettings bazaarInstantSellSettings) {
        boolean flag = false;
        this.stopIfRunning();
        activeSettings = bazaarInstantSellSettings;
        this.setRunning(true);
        ArrayDeque arrayDeque = pendingSources;
        Iterable entries = AutoSellSource.getEntries();
        ArrayDeque arrayDeque2 = arrayDeque;
        Collection list = new ArrayList();
        for (Object item : entries) {
            AutoSellSource autoSellSource = (AutoSellSource) item;
            if (set.contains(autoSellSource)) {
                list.add(item);
            }
        }
        arrayDeque2.addAll((List) list);
        NebulaChatLogger.logText("Bazaar", "Instant selling " + KotlinStdlib.joinToString(pendingSources, null, null, null, 0, null, null, 63));
        if (pendingSources.isEmpty()) {
            this.completeSell();
        } else if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            this.failSell("Booster Cookie is not active.", BazaarFailureReason.COOKIE_INACTIVE);
        } else {
            Integer openContainerId = this.getOpenContainerId();
            if (openContainerId != null) {
                label39: {
                    String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                    if (textAlt != null) {
                        String str = NebulaRuntime.parseTextSecondary(textAlt);
                        if (str != null) {
                            flag = str.startsWith("Bazaar \u279c");
                            break label39;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    this.trackOpenedMenu(openContainerId);
                    return;
                }
            }
            needsReopen = true;
        }
    }

    private Integer getOpenContainerId() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Integer intVal;
        if (player != null && player.containerMenu != null) {
            Integer containerId = player.containerMenu.containerId;
            int idx = containerId.intValue();
            intVal = idx != 0 && MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen ? containerId : null;
        } else {
            intVal = null;
        }
        return intVal;
    }

    private String formatSourceName(AutoSellSource autoSellSource) {
        return autoSellSource.name().toLowerCase(Locale.ROOT);
    }

    private void completeSell() {
        Runnable task = activeSettings != null ? activeSettings.getCallback() : null;
        this.closeCurrentMenu();
        this.stopTask();
        if (task != null) {
            task.run();
        }
    }

    private void clickConfirmButton() {
        String[] strs = new String[] { "Selling whole", "Confirm" };
        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
        if (intVal == null) {
            NebulaChatLogger.logText("Bazaar", "No confirm button, reopening the Bazaar");
            needsReopen = true;
        } else {
            NebulaChatLogger.logText("Bazaar", "Confirming at slot " + intVal);
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal, ClickAction.PRIMARY, ContainerInput.PICKUP);
            if (currentSource != null) {
                AutoSellSource autoSellSource = currentSource;
                ArrayDeque arrayDeque = pendingSources;
                arrayDeque.remove(autoSellSource);
            }
            this.resetMenuWait();
        }
    }

    private void failSell(String str, BazaarFailureReason bazaarFailureReason) {
        Function1 callback = activeSettings != null ? activeSettings.getFailCallback() : null;
        this.closeCurrentMenu();
        this.stopTask();
        NebulaChatLogger.processTextSecondary("Bazaar", str);
        if (callback != null) {
            callback.invoke(bazaarFailureReason);
        }
    }

    @Subscribe
    public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        if (this.isRunning() && screenOpenEvent.getScreen() == null && MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) {
            if (ignoringSelfClose) {
                ignoringSelfClose = false;
            } else {
                if (activeContainerId == null) {
                    needsReopen = true;
                } else {
                    this.failSell("The Bazaar menu was closed.", BazaarFailureReason.CLOSED);
                }
            }
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            if (needsReopen) {
                needsReopen = false;
                if (pendingSources.isEmpty()) {
                    this.completeSell();
                } else {
                    openAttempts++;
                    if (openAttempts > 3) {
                        this.failSell("The Bazaar didn't open.", BazaarFailureReason.SERVER_ERROR);
                    } else {
                        NebulaChatLogger.logText("Bazaar", "Opening the Bazaar (attempt " + openAttempts + ")");
                        this.closeCurrentMenu();
                        NebulaChatLogger.valueWithDefaults("/bz", false, 2, null);
                        this.resetMenuWait();
                    }
                }
            } else {
                Integer intVal = activeContainerId;
                if (intVal == null) {
                    if (CooldownTimer.hasElapsedWithDefaults(menuOpenTimer, false, 1, null)) {
                        Integer openContainerId = this.getOpenContainerId();
                        if (openContainerId != null) {
                            NebulaChatLogger.logText("Bazaar", "No new menu, reading the open one");
                            this.trackOpenedMenu(openContainerId);
                        } else {
                            needsReopen = true;
                        }
                    }
                } else if (CooldownTimer.hasElapsedWithDefaults(clickDelayTimer, false, 1, null)) {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (!(player != null && player.containerMenu != null) || (player.containerMenu.containerId != intVal)) {
                        this.resetMenuWait();
                    } else {
                        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                        if (textAlt != null) {
                            String str = NebulaRuntime.parseTextSecondary(textAlt);
                            if (str != null) {
                                String text = str;
                                if (text.startsWith("Bazaar \u279c")) {
                                    this.clickNextSellSource();
                                } else if (text.startsWith("Are you sure?")) {
                                    this.clickConfirmButton();
                                } else {
                                    NebulaChatLogger.logText("Bazaar", "Not a Bazaar menu: " + text);
                                    needsReopen = true;
                                }
                                return;
                            }
                        }
                        this.resetMenuWait();
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning() && !needsReopen) {
            this.trackOpenedMenu(inventoryOpened.getInventory().getCount());
        }
    }

    private void closeCurrentMenu() {
        if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) {
            ignoringSelfClose = true;
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
    }

    private void clickNextSellSource() {
        List list = null;
        while (true) {
            AutoSellSource autoSellSource = (AutoSellSource) pendingSources.firstOrNull();
            if (autoSellSource == null) {
                this.completeSell();
                return;
            }
            AutoSellSource autoSellSource2 = autoSellSource;
            String str;
            Integer intVal;
            str = switch(autoSellSource2) {
                case INVENTORY ->
                    "Sell Inventory Now";
                case SACKS ->
                    "Sell Sacks Now";
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            String[] strs = new String[] { str };
            intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            label74: if (intVal != null) {
                int idx = intVal.intValue();
                List items = SkyBlockMenuHelper.INSTANCE.getItems();
                if (items != null) {
                    ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(items, idx);
                    if (orNull != null) {
                        list = SkyBlockItemUtils.resolveItems(orNull);
                        break label74;
                    }
                }
                list = null;
            } else {
                list = null;
            }
            List list2 = list;
            Integer intVal2 = (Integer) sourceClickCounts.get(autoSellSource2);
            int index = intVal2 != null ? intVal2 : 0;
            if (intVal != null && list2 != null) {
                Iterable iterable = list2;
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = iterable.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        String text = (String) obj;
                        if (Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(text)).toString(), "You don't have anything to sell!")) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (!flag && index < 2) {
                    NebulaChatLogger.logText("Bazaar", "Clicking " + str + " at slot " + intVal);
                    SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal, ClickAction.PRIMARY, ContainerInput.PICKUP);
                    sourceClickCounts.put(autoSellSource2, index + 1);
                    currentSource = autoSellSource2;
                    this.resetMenuWait();
                    return;
                }
            }
            String text2 = this.formatSourceName(autoSellSource2);
            boolean matched = intVal != null;
            String text3 = text2;
            NebulaChatLogger.logText("Bazaar", "Nothing more to sell from " + text3 + " (button=" + matched + ", clicks=" + index + ")");
            pendingSources.removeFirst();
        }
    }

    
}
