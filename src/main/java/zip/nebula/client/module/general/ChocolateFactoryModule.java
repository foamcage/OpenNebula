package zip.nebula.client.module.general;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.economy.tracker.ChocolateEggsEspFeature;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class ChocolateFactoryModule extends FeatureModule {

    public static final ChocolateFactoryModule INSTANCE = new ChocolateFactoryModule();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(ChocolateFactoryModule.class, "autoUpgrade", "getAutoUpgrade()Z", 0), new PropertyReference1Impl(ChocolateFactoryModule.class, "autoTower", "getAutoTower()Z", 0), new PropertyReference1Impl(ChocolateFactoryModule.class, "autoClickBunnies", "getAutoClickBunnies()Z", 0) };

    public static final String RABBIT_LABEL = "rabbit";

    public static final long timestamp = ColorKt.Color(4290806871L);

    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getConfigManager(), "General", null, 2, null);

    public static final ToggleSetting autoUpgradeSetting = SettingCategory.invokeWithDefaults(generalCategory, false, "Auto Upgrade Rabbits", null, null, null, 28, null);

    public static final ToggleSetting autoTowerSetting = SettingCategory.invokeWithDefaults(generalCategory, false, "Auto Activate Time Tower", null, null, null, 28, null);

    public static final ToggleSetting autoClickBunniesSetting = SettingCategory.invokeWithDefaults(generalCategory, false, "Auto Click Bonus Bunnies", null, null, null, 28, null);

    public static List items;

    public static final ArrayDeque pendingQueue = new ArrayDeque();

    public static final ArrayDeque secondaryPendingQueue = new ArrayDeque();

    public static int count = -1;

    public static Double amount;

    public static long secondaryTimestamp;

    public static int secondaryCount = -1;

    private boolean getAutoUpgrade() {
        return (Boolean) autoUpgradeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void updateChestMenu(ChestMenu chestMenu, Set set) {
        long nowMs = System.currentTimeMillis();
        int idx = -1;
        Iterator it = set.iterator();
        while (it.hasNext()) {
            int index = ((Number) it.next()).intValue();
            Iterable iterable = CollectionsKt.withIndex(pendingQueue);
            Object obj = null;
            for (Object item : iterable) {
                IndexedValue indexed = (IndexedValue) item;
                if (((ChocolateFactoryModule.SecondaryStateSnapshot) indexed.getValue()).getCount() == index && INSTANCE.canHandleEntry((ChocolateFactoryModule.SecondaryStateSnapshot) indexed.getValue(), chestMenu)) {
                    obj = item;
                }
            }
            if ((IndexedValue) obj != null) {
                IndexedValue indexed2 = ((IndexedValue) obj);
                long amount2 = (long) ((ChocolateFactoryModule.SecondaryStateSnapshot) indexed2.getValue()).getAmount();
                Double value = this.resolveAmountSecondary(chestMenu.getSlot(index).getItem());
                Long val = value != null ? (long) value.doubleValue() : null;
                long val2 = nowMs - ((ChocolateFactoryModule.SecondaryStateSnapshot) indexed2.getValue()).getTimestamp();
                Long val3 = val;
                long val4 = amount2;
                NebulaChatLogger.logText("Chocolate Factory", "Slot " + index + " bought up to " + val4 + " (shows " + val3 + "), " + val2 + " ms after the click");
                idx = Math.max(idx, indexed2.getIndex());
            }
        }
        if (idx >= 0) {
            int tickCount = MinecraftAccessor.getPlayer().tickCount;
            int index2 = idx + 1;
            for (int i = 0; i < index2; i++) {
                ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot = (ChocolateFactoryModule.SecondaryStateSnapshot) pendingQueue.removeFirst();
                if (secondaryCount != tickCount && !secondaryStateSnapshot.isSecondaryEnabled()) {
                    secondaryPendingQueue.addLast(new ChocolateFactoryModule.StateSnapshot(secondaryStateSnapshot.getAmount(), tickCount, nowMs));
                }
            }
            NebulaChatLogger.logText("Chocolate Factory", idx + 1 + " clicks answered, " + pendingQueue.size() + " pending, " + secondaryPendingQueue.size() + " bought waiting for the chocolate refresh");
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!pendingQueue.isEmpty() && Objects.equals(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()), "You don't have enough Chocolate!")) {
            ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot = (ChocolateFactoryModule.SecondaryStateSnapshot) pendingQueue.removeFirst();
            int count2 = secondaryStateSnapshot.getCount();
            long amount2 = (long) secondaryStateSnapshot.getAmount();
            long val = (long) this.findPendingQueue();
            int count3 = pendingQueue.size();
            long val2 = val;
            long val3 = amount2;
            int idx = count2;
            NebulaChatLogger.logText("Chocolate Factory", "Slot " + idx + " refused for " + val3 + " (" + val2 + " still reserved), " + count3 + " pending");
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        boolean flag = false;
        Double value2 = null;
        Double value3 = null;
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && MinecraftAccessor.getInstance().gui.screen() != null && MinecraftAccessor.getInstance().gui.screen() instanceof ContainerScreen) {
            if (Objects.equals(NebulaRuntime.parseTextSecondary(MinecraftAccessor.getInstance().gui.screen().getTitle().getString()), "Chocolate Factory")) {
                ChestMenu containerMenu = (ChestMenu) MinecraftAccessor.getPlayer().containerMenu;
                Slot slot = containerMenu.getSlot(13);
                if (slot.hasItem()) {
                    if (containerMenu.containerId != count) {
                        count = containerMenu.containerId;
                        pendingQueue.clear();
                        secondaryPendingQueue.clear();
                        amount = this.resolveAmountAlt(slot.getItem());
                        secondaryTimestamp = System.currentTimeMillis();
                        secondaryCount = -1;
                    }
                    long nowMs = System.currentTimeMillis();
                    while (true) {
                        Object secondaryStateSnapshot = pendingQueue.firstOrNull();
                        boolean matched;
                        if (secondaryStateSnapshot != null) {
                            ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot2 = ((ChocolateFactoryModule.SecondaryStateSnapshot) secondaryStateSnapshot);
                            matched = nowMs - secondaryStateSnapshot2.getTimestamp() > 1500L;
                        } else {
                            matched = false;
                        }
                        if (!matched) {
                            while (true) {
                                ChocolateFactoryModule.StateSnapshot stateSnapshot = (ChocolateFactoryModule.StateSnapshot) secondaryPendingQueue.firstOrNull();
                                boolean matched2;
                                if (stateSnapshot != null) {
                                    ChocolateFactoryModule.StateSnapshot stateSnapshot2 = stateSnapshot;
                                    matched2 = nowMs - stateSnapshot2.getTimestamp() > 1500L;
                                } else {
                                    matched2 = false;
                                }
                                if (!matched2) {
                                    if (this.getAutoClickBunnies()) {
                                        List list = containerMenu.slots.subList(0, 27);
                                        Iterable iterable = list;
                                        Iterator it = iterable.iterator();
                                        secondaryStateSnapshot = null;
                                        while (it.hasNext()) {
                                            Object obj = it.next();
                                            Slot slot2 = (Slot) obj;
                                            if (slot2.hasItem() && NebulaRuntime.parseTextSecondary(slot2.getItem().getHoverName().getString()).contains("CLICK ME")) {
                                                secondaryStateSnapshot = obj;
                                                break;
                                            }
                                        }
                                        Object slot3 = (secondaryStateSnapshot);
                                        if (slot3 != null) {
                                            SkyBlockMenuHelper.INSTANCE.updateChestMenu(containerMenu, ((Slot) slot3).index, 3, ContainerInput.CLONE);
                                            return;
                                        }
                                    }
                                    if (this.getAutoTower()) {
                                        Slot slot4 = containerMenu.getSlot(38);
                                        if (slot4.hasItem()) {
                                            List list2 = this.resolveItems(slot4.getItem());
                                            String orNull = (String) CollectionsKt.getOrNull(list2, 1);
                                            if ((orNull != null) && (orNull.endsWith("INACTIVE"))) {
                                                label281: {
                                                    String orNull2 = (String) CollectionsKt.getOrNull(list2, 2);
                                                    if (orNull2 != null) {
                                                        String trimmed = StringsKt.removePrefix(orNull2, "Charges: ");
                                                        if (trimmed != null) {
                                                            flag = !trimmed.startsWith("0");
                                                            break label281;
                                                        }
                                                    }
                                                    flag = false;
                                                }
                                                if (flag) {
                                                    SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, containerMenu, slot4.index, 1, null, 4, null);
                                                    return;
                                                }
                                            }
                                        }
                                    }
                                    if (this.getAutoUpgrade()) {
                                        Double value4 = this.resolveAmountAlt(slot.getItem());
                                        if (value4 == null) {
                                            NebulaChatLogger.processTextSecondary("Chocolate Factory", "Failed to parse current chocolate amount!");
                                            return;
                                        }
                                        double value5 = value4 - this.findPendingQueue();
                                        Double value6 = this.resolveAmount(slot.getItem());
                                        if (value6 == null) {
                                            return;
                                        }
                                        double value7 = value6;
                                        List list3 = this.resolveItems(containerMenu.getSlot(45).getItem());
                                        Iterator it2 = list3.iterator();
                                        value2 = null;
                                        while (it2.hasNext()) {
                                            String str = (String) it2.next();
                                            Double parsedDouble = StringsKt.toDoubleOrNull(KotlinStringUtils.substringBefore(StringsKt.substringAfter(str, "Total Multiplier: ", ""), "x"));
                                            if (parsedDouble != null) {
                                                value2 = parsedDouble;
                                                break;
                                            }
                                        }
                                        double value8;
                                        if (value2 != null) {
                                            value8 = value2;
                                        } else {
                                            Iterator it3 = this.resolveItems(containerMenu.getSlot(27).getItem()).iterator();
                                            value3 = null;
                                            while (it3.hasNext()) {
                                                    String text = (String) it3.next();
                                                    Double parsedDouble2 = StringsKt.toDoubleOrNull(KotlinStringUtils.substringBefore(StringsKt.substringAfter(text, "Chocolate Production Multiplier: ", ""), "x"));
                                                    if (parsedDouble2 == null) {
                                                        continue;
                                                    }
                                                    value3 = parsedDouble2;
                                                    break;
                                                }
                                            value8 = value3 != null ? value3 : 1.0;
                                        }
                                        double value9 = value8;
                                        double value10 = value7 * 0.01 / value9;
                                        Slot slot5 = containerMenu.getSlot(41);
                                        double MAX_VALUE = Double.MAX_VALUE;
                                        double MAX_VALUE2 = Double.MAX_VALUE;
                                        String text2 = NebulaRuntime.parseTextSecondary(slot5.getItem().getHoverName().getString());
                                        if (slot5.hasItem() && !Objects.equals(text2, "Coach Jackrabbit") && !text2.endsWith("20") && !text2.endsWith("XX") && !text2.contains("???")) {
                                            Iterable iterable2 = this.resolveItems(slot5.getItem());
                                            Iterator it4 = iterable2.iterator();
                                            secondaryStateSnapshot = null;
                                            while (it4.hasNext()) {
                                                    Object item = it4.next();
                                                    String text3 = (String) item;
                                                    if (!text3.startsWith("Cost ")) {
                                                        continue;
                                                    }
                                                    secondaryStateSnapshot = item;
                                                    break;
                                                }
                                            Object text4 = (secondaryStateSnapshot);
                                            if ((java.lang.String)(secondaryStateSnapshot) == null) {
                                                NebulaChatLogger.processTextSecondary("Chocolate Factory", "Failed to parse coach cost!");
                                                return;
                                            }
                                            String text5 = ((String) text4);
                                            Double parsedDouble3 = StringsKt.toDoubleOrNull((StringsKt.removeSuffix(StringsKt.removePrefix(text5, "Cost "), " Chocolate")).replace(",", ""));
                                            if (parsedDouble3 == null) {
                                                NebulaChatLogger.processTextSecondary("Chocolate Factory", "Failed to parse coach cost!");
                                                return;
                                            }
                                            MAX_VALUE = parsedDouble3;
                                            MAX_VALUE2 = MAX_VALUE / value10;
                                        }
                                        Map map = new LinkedHashMap();
                                        for (Slot slot6 : containerMenu.slots.subList(28, 35)) {
                                            if (!slot6.hasItem()) {
                                                return;
                                            }
                                            Double value11 = this.resolveAmountSecondary(slot6.getItem());
                                            if (value11 != null) {
                                                double value12 = value11.doubleValue();
                                                double value13 = INSTANCE.resolvePendingQueue(slot6.index, value12);
                                                map.put(slot6, new Pair(MathKt.roundToInt(value13 / (((double) slot6.index - 27.0) * value9)), value13));
                                            }
                                        }
                                        if (!map.isEmpty()) {
                                            Iterable entries = map.entrySet();
                                            Iterator it5 = entries.iterator();
                                            if (!it5.hasNext()) {
                                                throw new NoSuchElementException();
                                            }
                                            Object item2 = it5.next();
                                            if (!it5.hasNext()) {
                                                secondaryStateSnapshot = item2;
                                            } else {
                                                Entry entry = (Entry) item2;
                                                int idx = ((Number) ((Pair) entry.getValue()).getFirst()).intValue();
                                                do {
                                                    Object item3 = it5.next();
                                                    Entry entry2 = (Entry) item3;
                                                    int index = ((Number) ((Pair) entry2.getValue()).getFirst()).intValue();
                                                    if (idx > index) {
                                                        item2 = item3;
                                                        idx = index;
                                                    }
                                                } while (it5.hasNext());
                                                secondaryStateSnapshot = item2;
                                            }
                                            Object entry3 = (secondaryStateSnapshot);
                                            Slot key = (Slot) ((Entry) entry3).getKey();
                                            Pair value = (Pair) ((Entry) entry3).getValue();
                                            if (value5 > MAX_VALUE && MAX_VALUE2 < (double) ((Number) value.getFirst()).intValue() && !this.shouldPendingQueue(slot5.index)) {
                                                this.updateChestMenu(containerMenu, slot5.index, MAX_VALUE, value4, nowMs);
                                                return;
                                            }
                                            if (((Number) value.getSecond()).doubleValue() < value5) {
                                                this.updateChestMenu(containerMenu, key.index, ((Number) value.getSecond()).doubleValue(), value4, nowMs);
                                                return;
                                            }
                                        }
                                    }
                                    return;
                                }
                                ChocolateFactoryModule.StateSnapshot stateSnapshot3 = (ChocolateFactoryModule.StateSnapshot) secondaryPendingQueue.removeFirst();
                                NebulaChatLogger.logText("Chocolate Factory", "Chocolate not refreshed 1500 ms after buying for " + (long) stateSnapshot3.getAmount() + ", released");
                            }
                        }
                        ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot3 = (ChocolateFactoryModule.SecondaryStateSnapshot) pendingQueue.removeFirst();
                        NebulaChatLogger.logText("Chocolate Factory", "Slot " + secondaryStateSnapshot3.getCount() + " click unanswered after 1500 ms, dropped");
                    }
                }
            }
        }
    }

    private double findPendingQueue() {
        Iterable iterable = pendingQueue;
        double value = 0.0;
        for (Object item : iterable) {
            ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot = (ChocolateFactoryModule.SecondaryStateSnapshot) item;
            double value2 = secondaryStateSnapshot.isSecondaryEnabled() ? 0.0 : secondaryStateSnapshot.getAmount();
            value += value2;
        }
        iterable = secondaryPendingQueue;
        value = 0.0;
        for (Object item2 : iterable) {
            ChocolateFactoryModule.StateSnapshot stateSnapshot = (ChocolateFactoryModule.StateSnapshot) item2;
            double amount2 = stateSnapshot.getAmount();
            value += amount2;
        }
        return value + value;
    }

    private boolean shouldPendingQueue(int idx) {
        Iterable iterable = pendingQueue;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            for (Object item : iterable) {
                ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot = (ChocolateFactoryModule.SecondaryStateSnapshot) item;
                if (secondaryStateSnapshot.getCount() == idx) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }

    private List resolveItems(ItemStack stack) {
        Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            String str = (String) item;
            list.add(NebulaRuntime.parseTextSecondary(str));
        }
        List list2 = (List) list;
        List list3 = new ArrayList();
        StringBuilder sb = new StringBuilder();
        for (String text : ((Iterable<java.lang.String>)(list2))) {
            if (text.length() == 0) {
                list3.add(StringsKt.trim(sb.toString()).toString());
                sb = new StringBuilder();
            } else {
                sb.append(text).append(" ");
            }
        }
        if (sb.length() > 0) {
            list3.add(StringsKt.trim(sb.toString()).toString());
        }
        return list3;
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        AbstractContainerMenu abstractContainerMenu = player != null ? player.containerMenu : null;
        ChestMenu chestMenu = abstractContainerMenu instanceof ChestMenu ? (ChestMenu) abstractContainerMenu : null;
        if (abstractContainerMenu instanceof ChestMenu) {
            ChestMenu chestMenu2 = chestMenu;
            if (chestMenu2.containerId == count) {
                Packet packet = post.getPacket();
                switch ((Object) (packet)) {
                   case ClientboundContainerSetSlotPacket _ -> {
      if (((ClientboundContainerSetSlotPacket) packet).getContainerId() == count) {
                            if (((ClientboundContainerSetSlotPacket) packet).getSlot() == 13) {
                                this.updateChestMenu(chestMenu2);
                            } else {
                                this.updateChestMenu(chestMenu2, SetsKt.setOf(Integer.valueOf(((ClientboundContainerSetSlotPacket) packet).getSlot())));
                            }
                        }
                   }
                   case ClientboundContainerSetContentPacket _ -> {
      if (((ClientboundContainerSetContentPacket) packet).containerId() == count) {
                            NebulaChatLogger.logText("Chocolate Factory", "Whole menu re-sent");
                            Iterable iterable = pendingQueue;
                            Collection set = new LinkedHashSet();
                            for (Object item : iterable) {
                                ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot = (ChocolateFactoryModule.SecondaryStateSnapshot) item;
                                set.add(secondaryStateSnapshot.getCount());
                            }
                            this.updateChestMenu(chestMenu2, (Set) set);
                            this.updateChestMenu(chestMenu2);
                        }
                   }
                   case null, default -> {}
                }
            }
        }
    }

    private boolean getAutoTower() {
        return (Boolean) autoTowerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Double resolveAmount(ItemStack stack) {
        Iterator it = this.resolveItems(stack).iterator();
        Double value;
        value = null;
        while (it.hasNext()) {
                String str = (String) it.next();
                Double parsedDouble = StringsKt.toDoubleOrNull((StringsKt.trim(StringsKt.removeSuffix(StringsKt.removePrefix(str, "Chocolate Production"), "per second")).toString()).replace(",", ""));
                if (parsedDouble == null) {
                    continue;
                }
                value = parsedDouble;
                break;
            }
        return value;
    }

    private boolean getAutoClickBunnies() {
        return (Boolean) autoClickBunniesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private Double resolveAmountSecondary(ItemStack stack) {
        Iterator it = this.resolveItems(stack).iterator();
        Double value;
        value = null;
        while (it.hasNext()) {
                String str = (String) it.next();
                Double parsedDouble = StringsKt.toDoubleOrNull((StringsKt.removeSuffix(StringsKt.removePrefix(str, "Cost "), " Chocolate")).replace(",", ""));
                if (parsedDouble == null) {
                    continue;
                }
                value = parsedDouble;
                break;
            }
        return value;
    }

    @Override
    public String getIconName() {
        return RABBIT_LABEL;
    }

    private boolean canHandleEntry(ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot, ChestMenu chestMenu) {
        Double value = this.resolveAmountSecondary(chestMenu.getSlot(secondaryStateSnapshot.getCount()).getItem());
        if (value != null) {
            double value2 = value;
            return !secondaryStateSnapshot.isEnabled() ? value2 != secondaryStateSnapshot.getAmount() : value2 >= secondaryStateSnapshot.getAmount() * Math.sqrt(1.05);
        } else {
            return true;
        }
    }

    @Override
    public List getEventListeners() {
        ensureListsInitialized();
        return items;
    }

    @Override
    public Color getAccentColor() {
        return ComposeGraphics.colorBox(this.getTimestamp());
    }

    public ChocolateFactoryModule() {
        super("General", "Chocolate Factory", "Optimal rabbit upgrades, Time Tower and bonus bunny clicking, and Hoppity egg ESP.");
    }

    private static volatile boolean listsInitialized = false;

    private static synchronized void ensureListsInitialized() {
        if (listsInitialized) {
            return;
        }
        Object[] objs = new Object[] { INSTANCE, ChocolateEggsEspFeature.INSTANCE };
        items = CollectionsKt.listOf(objs);
        listsInitialized = true;
    }

    public long getTimestamp() {
        return timestamp;
    }

    private Double resolveAmountAlt(ItemStack stack) {
        return StringsKt.toDoubleOrNull((StringsKt.removeSuffix(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), " Chocolate")).replace(",", ""));
    }

    private void updateChestMenu(ChestMenu chestMenu) {
        ItemStack itemStack = chestMenu.getSlot(13).getItem();
        Double value = this.resolveAmountAlt(itemStack);
        if (value != null) {
            double value2 = value;
            int tickCount = MinecraftAccessor.getPlayer().tickCount;
            long nowMs = System.currentTimeMillis();
            Double value3 = amount;
            long val = secondaryTimestamp;
            amount = value2;
            secondaryTimestamp = nowMs;
            boolean flag = value3 != null && value2 < value3;
            if (flag) {
                secondaryCount = tickCount;
            }
            Iterable iterable = secondaryPendingQueue;
            int idx = 0;
            int index;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                index = 0;
            } else {
                int index2 = 0;
                for (Object item : iterable) {
                    ChocolateFactoryModule.StateSnapshot stateSnapshot = (ChocolateFactoryModule.StateSnapshot) item;
                    if (flag || stateSnapshot.getCount() < tickCount) {
                        if (++index2 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index = index2;
            }
            int index3 = index;
            double value4 = 0.0;
            for (int i = 0; i < index3; i++) {
                value4 += ((ChocolateFactoryModule.StateSnapshot) secondaryPendingQueue.removeFirst()).getAmount();
            }
            idx = 0;
            if (flag) {
                value = this.resolveAmount(itemStack);
                double value5 = value != null ? value : 0.0;
                double value6 = value3 + value5 * (double) (nowMs - val) / 1000.0 - value2;
                double value7 = value6 - value4;
                double value8 = value5 * 0.5;
                for (ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot : ((Iterable<ChocolateFactoryModule.SecondaryStateSnapshot>)(pendingQueue))) {
                    if (!secondaryStateSnapshot.isSecondaryEnabled()) {
                        if (secondaryStateSnapshot.getAmount() > value7 + value8) {
                            break;
                        }
                        secondaryStateSnapshot.setSecondaryEnabled(true);
                        value7 -= secondaryStateSnapshot.getAmount();
                        idx++;
                    }
                }
            }
            if (index3 != 0 || flag || !pendingQueue.isEmpty()) {
                long val2 = (long) value2;
                String str = flag ? " (dropped)" : "";
                int count2 = secondaryPendingQueue.size();
                String text = str;
                long val3 = val2;
                NebulaChatLogger.logText("Chocolate Factory", "Chocolate shown " + val3 + text + ", " + index3 + " bought released, " + idx + " pending counted, " + count2 + " still reserved");
            }
        }
    }

    private double resolvePendingQueue(int idx, double doubleVal) {
        List list = pendingQueue;
        ListIterator listIterator = list.listIterator(list.size());
        Object obj;
        while (true) {
            if (listIterator.hasPrevious()) {
                Object item = listIterator.previous();
                ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot = (ChocolateFactoryModule.SecondaryStateSnapshot) item;
                if (secondaryStateSnapshot.getCount() != idx) {
                    continue;
                }
                obj = item;
                break;
            }
            obj = null;
            break;
        }
        obj = (ChocolateFactoryModule.SecondaryStateSnapshot) obj;
        if ((ChocolateFactoryModule.SecondaryStateSnapshot) obj == null) {
            return doubleVal;
        } else {
            ChocolateFactoryModule.SecondaryStateSnapshot secondaryStateSnapshot2 = (ChocolateFactoryModule.SecondaryStateSnapshot) obj;
            return secondaryStateSnapshot2.getAmount() * 1.05;
        }
    }

    private void updateChestMenu(ChestMenu chestMenu, int idx, double doubleVal, double doubleVal2, long longVal) {
        double value = this.findPendingQueue();
        SkyBlockMenuHelper.INSTANCE.updateChestMenu(chestMenu, idx, 3, ContainerInput.CLONE);
        pendingQueue.addLast(new ChocolateFactoryModule.SecondaryStateSnapshot(idx, doubleVal, this.shouldPendingQueue(idx), longVal));
        long val = (long) doubleVal;
        long val2 = (long) doubleVal2;
        long val3 = (long) value;
        int count2 = pendingQueue.size();
        int stateId = chestMenu.getStateId();
        int index = count2;
        long val4 = val3;
        long val5 = val2;
        long val6 = val;
        NebulaChatLogger.logText("Chocolate Factory", "Upgrading slot " + idx + " for " + val6 + " (chocolate " + val5 + ", " + val4 + " reserved), " + index + " pending, state " + stateId);
    }

    public static final class StateSnapshot {

        public final double amount;

        public final int count;

        public final long timestamp;

        public StateSnapshot(double amount2, int count2, long timestamp2) {
            this.amount = amount2;
            this.count = count2;
            this.timestamp = timestamp2;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }
    }

    public static final class SecondaryStateSnapshot {

        public final int count;

        public final double amount;

        public final boolean enabled;

        public final long timestamp;

        public boolean secondaryEnabled;

        public final void setSecondaryEnabled(boolean secondaryEnabled2) {
            this.secondaryEnabled = secondaryEnabled2;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public SecondaryStateSnapshot(int count2, double amount2, boolean enabled2, long timestamp2) {
            this.count = count2;
            this.amount = amount2;
            this.enabled = enabled2;
            this.timestamp = timestamp2;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }

        public final int getCount() {
            return this.count;
        }
    }
}
