package zip.nebula.client.skyblock.menu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.economy.bazaar.NpcSellSettings;
import zip.nebula.client.feature.economy.bazaar.NpcSellTarget;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TradesMenuHelper extends SubTaskBase {

    public static final TradesMenuHelper INSTANCE = new TradesMenuHelper();

    public static NpcSellTarget nPCSellTarget;

    public static NpcSellSettings nPCSellSettings;

    public static List items = new ArrayList();

    public static boolean enabled;

    public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

    public static final CooldownTimer contextPrimary = new CooldownTimer(KotlinStdlib.durationZero());

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            this.setRunning(false);
            nPCSellTarget = null;
            nPCSellSettings = null;
            items.clear();
            enabled = false;
            super.stopTask();
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            if (enabled) {
                if (CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
                    this.applyLabel("Server did not respond.", TradeFailureReason.SERVER_ERROR);
                }
            } else if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
                String str;
                label64: {
                    Screen screen = MinecraftAccessor.getInstance().gui.screen();
                    if (screen != null) {
                        Component title = screen.getTitle();
                        if (title != null) {
                            str = title.getString();
                            if (str != null) {
                                str = NebulaRuntime.parseTextSecondary(str);
                                break label64;
                            }
                        }
                    }
                    str = null;
                }
                if (!Objects.equals(str, "Trades")) {
                    this.applyLabel("Trades screen closed.", TradeFailureReason.DIFFERENT_INVENTORY);
                } else {
                    Integer intVal = (Integer) CollectionsKt.removeFirstOrNull(items);
                    if (intVal != null) {
                        int idx = intVal;
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null && player.containerMenu != null && player.containerMenu.slots != null) {
                            int count = player.containerMenu.slots.size();
                            if (idx >= count) {
                                this.applyLabel("Slot index out of bounds.", TradeFailureReason.SERVER_ERROR);
                            } else if (this.canHandleItemStack(((Slot) MinecraftAccessor.getPlayer().containerMenu.slots.get(idx)).getItem(), nPCSellTarget, nPCSellSettings.getMaxRarity())) {
                                SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
                                this.updateState();
                            }
                        } else {
                            this.applyLabel("No screen handler.", TradeFailureReason.UNKNOWN);
                        }
                    } else {
                        this.applyLabel("Finished selling items.");
                    }
                }
            }
        }
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.applyNPCSellTarget((NpcSellTarget) obj, (NpcSellSettings) obj2);
    }

    private boolean canHandleItemStack(ItemStack stack, NpcSellTarget npcSellTarget, ItemRarity itemRarity) {
        return !stack.isEmpty() && ((Boolean) npcSellTarget.getAlsoSell().invoke(stack) || this.canHandleItemStack(stack, npcSellTarget.getItemNames()) && SkyBlockItemUtils.resolveCommon(stack).compareTo(itemRarity) <= 0);
    }

    private void applyLabel(String str, TradeFailureReason tradeFailureReason) {
        Function1 callback = nPCSellSettings != null ? nPCSellSettings.getFailCallback() : null;
        this.stopTask();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        NebulaChatLogger.processTextSecondary("NPC Sell", str);
        if (callback != null) {
            callback.invoke(tradeFailureReason);
        }
    }

    private List getItems() {
        Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
        Collection list = new ArrayList();
        for (Object item : itemsAlt) {
            IndexedValue indexed = (IndexedValue) item;
            if (INSTANCE.canHandleItemStack((ItemStack) indexed.getValue(), nPCSellTarget, nPCSellSettings.getMaxRarity())) {
                list.add(item);
            }
        }
        itemsAlt = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(itemsAlt, 10));
        for (Object item2 : itemsAlt) {
            IndexedValue indexed2 = (IndexedValue) item2;
            list.add(indexed2.getIndex());
        }
        return CollectionsKt.toMutableList((List) list);
    }

    private void updateState() {
        long val;
        CooldownTimer cooldownTimer;
        label16: {
            cooldownTimer = contextPrimary;
            if (nPCSellSettings != null) {
                Function0 clickDelay = nPCSellSettings.getClickDelay();
                if (clickDelay != null) {
                    val = KotlinStdlib.durationUnbox((Duration) clickDelay.invoke());
                    break label16;
                }
            }
            val = KotlinStdlib.durationZero();
        }
        cooldownTimer.setBaseDuration(val);
        contextPrimary.reset();
    }

    public void applyNPCSellTarget(NpcSellTarget npcSellTarget, NpcSellSettings npcSellSettings) {
        Object obj = null;
        this.stopIfRunning();
        nPCSellSettings = npcSellSettings;
        nPCSellTarget = npcSellTarget;
        this.setRunning(true);
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            this.applyLabel("Booster Cookie is not active.", TradeFailureReason.COOKIE_INACTIVE);
        } else {
            Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
            boolean flag;
            if (itemsFallback instanceof Collection && ((Collection) itemsFallback).isEmpty()) {
                flag = true;
            } else {
                Iterator it = itemsFallback.iterator();
                flag = true;
                while (it.hasNext()) {
                    Object item = it.next();
                    ItemStack stack = (ItemStack) item;
                    if (INSTANCE.canHandleItemStack(stack, npcSellTarget, npcSellSettings.getMaxRarity())) {
                        flag = false;
                        break;
                    }
                }
            }
            if (flag) {
                this.applyLabel("No items to sell.", TradeFailureReason.NO_ITEMS);
            } else {
                label50: {
                    Screen screen = MinecraftAccessor.getInstance().gui.screen();
                    if (screen != null) {
                        Component title = screen.getTitle();
                        if (title != null) {
                            String text = title.getString();
                            if (text != null) {
                                obj = NebulaRuntime.parseTextSecondary(text);
                                break label50;
                            }
                        }
                    }
                    obj = null;
                }
                if (Objects.equals(obj, "Trades")) {
                    items = this.getItems();
                    if (items.isEmpty()) {
                        this.applyLabel("No items to sell.");
                        return;
                    }
                    this.updateState();
                } else {
                    NebulaChatLogger.valueWithDefaults("/trades", false, 2, null);
                    enabled = true;
                    context.reset();
                }
            }
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning() && enabled) {
            enabled = false;
            if (!Objects.equals(NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText()), "Trades")) {
                this.applyLabel("Wrong inventory opened.", TradeFailureReason.DIFFERENT_INVENTORY);
            } else {
                items = this.getItems();
                if (items.isEmpty()) {
                    this.applyLabel("No items to sell.");
                } else {
                    this.updateState();
                }
            }
        }
    }

    public final boolean canHandleItemStack(ItemStack stack, List list) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            for (Object item : iterable) {
                String text = (String) item;
                if (!StringsKt.isBlank(text) && StringsKt.contains(str, StringsKt.trim(text).toString(), true)) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }

    private void applyLabel(String str) {
        Runnable task = nPCSellSettings != null ? nPCSellSettings.getCallback() : null;
        this.stopTask();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        NebulaChatLogger.processTextAlternate("NPC Sell", str);
        if (task != null) {
            task.run();
        }
    }
}
