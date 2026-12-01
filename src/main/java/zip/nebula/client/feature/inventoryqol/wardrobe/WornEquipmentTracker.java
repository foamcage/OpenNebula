package zip.nebula.client.feature.inventoryqol.wardrobe;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.inventoryqol.presets.WardrobePageSnapshot;
public final class WornEquipmentTracker {

    public static final WornEquipmentTracker INSTANCE;

    public static final int[] countArray;

    public static final Regex PATTERN;

    public static final Regex PATTERN_PRIMARY;

    public static final Regex PATTERN_SECONDARY;

    public static final List items;

    public static WornEquipmentTracker.ItemStackHolder itemStackHolder;

    public static CompoundTag compoundTag;

    public static String label;

    public static ItemStack[] itemStackArray;

    public static boolean enabled;

    public static boolean enabledPrimary;


    private void applyItems(List list) {
        this.updateState();
        if (label.length() != 0) {
            for (int i = 0; i < 4; i++) {
                ItemStack stack = (ItemStack) list.get(i);
                ItemStack stack2 = itemStackArray[i];
                if (stack2 == null || !ItemStack.matches(stack2, stack)) {
                    itemStackArray[i] = stack.copy();
                    enabled = true;
                }
            }
        }
    }

    private CompoundTag getCompoundTag() {
        CompoundTag compoundTag2 = compoundTag;
        if (compoundTag2 != null) {
            return compoundTag2;
        } else {
            File file = this.getFile();
            Object obj;
            try {
                obj = this;
                obj = KotlinResultUtils.of(file.exists() ? NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()) : null);
            } catch (Throwable throwable) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
            if (ex != null) {
                obj = ex;
                NebulaClient.INSTANCE.getLOGGER().error("Failed to load the worn equipment", (Throwable) obj);
            }
            CompoundTag compoundTag3 = (CompoundTag) (KotlinResultUtils.isFailure(obj) ? null : obj);
            if (compoundTag3 == null) {
                compoundTag3 = new CompoundTag();
            }
            CompoundTag compoundTag4 = compoundTag3;
            compoundTag = compoundTag4;
            return compoundTag4;
        }
    }



    public final ItemStack resolveItemStackForCount(int idx) {
        this.updateState();
        return itemStackArray[idx];
    }

    public static final Result resolveResultForFile(File file, CompoundTag compoundTag2) {
        Object obj;
        try {
            file.getParentFile().mkdirs();
            NbtIo.writeCompressed(compoundTag2, file.toPath());
            obj = KotlinResultUtils.of(Unit.INSTANCE);
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
        if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to save the worn equipment", (Throwable) obj);
        }
        return KotlinStdlib.resultBox(obj);
    }

    private boolean canHandleItemStack(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().endsWith("glass_pane") && Objects.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), "Empty Equipment Slot");
    }

    public final void applyItems(List list, boolean flag) {
        this.updateState();
        if (label.length() != 0) {
            for (int i = 0; i < 4; i++) {
                ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(list, i);
                if (orNull != null) {
                    ItemStack stack = orNull;
                    ItemStack[] stacks = itemStackArray;
                    ItemStack stack2;
                    if (flag) {
                        if (stack.isEmpty()) {
                            continue;
                        }
                        stack2 = ItemStack.EMPTY;
                    } else {
                        stack2 = stack.isEmpty() ? null : stack.copy();
                    }
                    stacks[i] = stack2;
                }
            }
            enabled = true;
        }
    }

    public static final void processWornEquipmentTracker(WornEquipmentTracker wornEquipmentTracker, boolean flag) {
        wornEquipmentTracker.applyEnabled(flag);
    }

    private void updateState() {
        String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
        if (!Objects.equals(extended_text, label) && MinecraftAccessor.getPlayer() != null) {
            this.applyEnabled(true);
            label = extended_text;
            itemStackArray = new ItemStack[4];
            if (extended_text.length() != 0) {
                ListTag orNull = (ListTag) OptionalsKt.getOrNull(this.getCompoundTag().getList(extended_text));
                if (orNull != null) {
                    ListTag listTag = orNull;
                    RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
                    int idx = 0;
                    for (int i = Math.min(4, listTag.size()); idx < i; idx++) {
                        Tag tag = listTag.get(idx);
                        CompoundTag compoundTag2 = tag instanceof CompoundTag ? (CompoundTag) tag : null;
                        if (tag instanceof CompoundTag) {
                            CompoundTag compoundTag3 = compoundTag2;
                            if (compoundTag3.getBooleanOr("known", false)) {
                                CompoundTag orNull2 = (CompoundTag) OptionalsKt.getOrNull(compoundTag3.getCompound("item"));
                                ItemStack stack;
                                if (orNull2 == null) {
                                    stack = ItemStack.EMPTY;
                                } else {
                                    stack = (ItemStack) OptionalsKt.getOrNull(ItemStack.CODEC.parse(registryOps, orNull2).result());
                                    if (stack == null) {
                                        continue;
                                    }
                                }
                                itemStackArray[idx] = stack;
                            }
                        }
                    }
                }
            }
        }
    }

    private void updateStatePrimary() {
        if (itemStackHolder != null) {
            WornEquipmentTracker.ItemStackHolder itemStackHolder2 = itemStackHolder;
            if (System.currentTimeMillis() - itemStackHolder2.getTimestamp() > 2000L) {
                itemStackHolder = null;
            } else if (itemStackHolder2.isEnabled()) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Inventory inventory = player.getInventory();
                    if (inventory != null) {
                        ItemStack itemStack = inventory.getItem(itemStackHolder2.getCountPrimary());
                        if (itemStack != null) {
                            ItemStack stack = itemStack;
                            if (ItemStack.isSameItemSameComponents(stack, itemStackHolder2.getItemStack())) {
                                return;
                            }
                            itemStackHolder = null;
                            this.updateState();
                            if (label.length() == 0) {
                                return;
                            }
                            itemStackArray[itemStackHolder2.getCount()] = itemStackHolder2.getItemStack();
                            enabled = true;
                            this.applyEnabled(true);
                            return;
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            ItemStack mainHandItem = player2.getMainHandItem();
            if (SkyBlockItemUtils.resolveText(mainHandItem).length() != 0) {
                int idx = this.resolveCountForItemStack(mainHandItem);
                if (idx >= 0) {
                    itemStackHolder = new WornEquipmentTracker.ItemStackHolder(mainHandItem.copy(), idx, player2.getInventory().getSelectedSlot(), System.currentTimeMillis());
                }
            }
        }
    }

    @Subscribe
    public final void onPost(MinecraftTickEvent.Post post) {
        ContainerScreen containerScreen;
        String str;
        label67: {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            containerScreen = screen instanceof ContainerScreen ? (ContainerScreen) screen : null;
            if (containerScreen != null) {
                Component title = containerScreen.getTitle();
                if (title != null) {
                    str = title.getString();
                    if (str != null) {
                        str = NebulaRuntime.parseTextSecondary(str);
                        break label67;
                    }
                }
            }
            str = null;
        }
        String text = str;
        this.updateStatePrimary();
        if (containerScreen != null && text != null && PATTERN_PRIMARY.matches(text)) {
            enabledPrimary = true;
            this.applyContainerScreen(containerScreen);
        } else {
            boolean flag = text != null && (Objects.equals(text, "Stats & Equipment") || PATTERN.matches(text));
            if (!flag) {
                if (enabledPrimary) {
                    this.applyEnabled(true);
                }
                enabledPrimary = false;
            } else {
                enabledPrimary = true;
                this.applyContainerScreenPrimary(containerScreen);
            }
        }
    }

    private void applyContainerScreen(ContainerScreen containerScreen) {
        Object obj = null;
        ChestMenu menu = (ChestMenu) containerScreen.getMenu();
        if (!WardrobeSlotParser.INSTANCE.canHandleChestMenuPrimary(menu)) {
            WardrobePageSnapshot wardrobePageSnapshot = WardrobeSlotParser.INSTANCE.computeWardrobePageSnapshot(menu, 0, 0);
            if (wardrobePageSnapshot != null) {
                List items2 = wardrobePageSnapshot.getItems();
                if (items2 != null) {
                    Iterable iterable = items2;
                    label33: {
                        for (Object item : iterable) {
                            WardrobeSlot wardrobeSlot = (WardrobeSlot) item;
                            if (wardrobeSlot.getStatus() == WardrobeSlotStatus.EQUIPPED) {
                                obj = item;
                                break label33;
                            }
                        }
                        obj = null;
                    }
                    WardrobeSlot wardrobeSlot2 = (WardrobeSlot) obj;
                    if ((WardrobeSlot) obj != null) {
                        WardrobeSlot wardrobeSlot3 = wardrobeSlot2;
                        this.applyItems(wardrobeSlot3.getArmorItems());
                        return;
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (itemStackHolder != null) {
            WornEquipmentTracker.ItemStackHolder itemStackHolder2 = itemStackHolder;
            MatchResult match = KotlinStringUtils.regexFind(PATTERN_SECONDARY, NebulaRuntime.parseTextSecondary(receive.getMessage().getString()));
            if (match != null) {
                List groups = match.getGroupValues();
                if (groups != null) {
                    String str = (String) groups.get(1);
                    if (str != null) {
                        String text = StringsKt.trim(str).toString();
                        if (text != null) {
                            String text2 = text;
                            if (!Objects.equals(text2, StringsKt.trim(NebulaRuntime.parseTextSecondary(itemStackHolder2.getItemStack().getHoverName().getString())).toString())) {
                                return;
                            }
                            itemStackHolder2.setEnabled(true);
                            this.updateStatePrimary();
                            return;
                        }
                    }
                }
            }
        }
    }

    private void applyEnabled(boolean flag) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (enabled && label.length() != 0 && player != null) {
            enabled = false;
            RegistryOps registryOps = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            ListTag listTag = new ListTag();
            ItemStack[] stacks = itemStackArray;
            int idx = 0;
            for (int i = stacks.length; idx < i; idx++) {
                ItemStack stack = stacks[idx];
                CompoundTag compoundTag2 = new CompoundTag();
                compoundTag2.putBoolean("known", stack != null);
                if (stack != null && !stack.isEmpty()) {
                    Tag orNull = (Tag) OptionalsKt.getOrNull(ItemStack.CODEC.encodeStart(registryOps, stack).result());
                    if (orNull != null) {
                        Tag tag = orNull;
                        compoundTag2.put("item", tag);
                    }
                }
                listTag.add(compoundTag2);
            }
            CompoundTag compoundTag3 = this.getCompoundTag();
            compoundTag3.put(label, listTag);
            CompoundTag compoundTag4 = compoundTag3.copy();
            File file = this.getFile();
            Function0 action = () -> WornEquipmentTracker.resolveResultForFile(file, compoundTag4);
            if (flag) {
                CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new WornEquipmentTracker.FunctionTask(action, null));
            } else {
                action.invoke();
            }
        }
    }

    private void applyContainerScreenPrimary(ContainerScreen containerScreen) {
        Container container = ((ChestMenu) containerScreen.getMenu()).getContainer();
        if (container.getContainerSize() > ArraysKt.last(countArray)) {
            ItemStack[] stacks = new ItemStack[4];
            int[] idxs = countArray;
            int idx = 0;
            for (int i = idxs.length; idx < i; idx++) {
                int index = idxs[idx];
                ItemStack itemStack = container.getItem(index);
                ItemStack stack;
                if (SkyBlockItemUtils.resolveText(itemStack).length() > 0) {
                    stack = itemStack;
                } else {
                    if (!this.canHandleItemStack(itemStack)) {
                        return;
                    }
                    stack = ItemStack.EMPTY;
                }
                stacks[idx] = stack;
            }
            ItemStack[] stacks2 = stacks;
            Collection list = new ArrayList(stacks.length);
            int index2 = 0;
            for (int j = stacks.length; index2 < j; index2++) {
                ItemStack stack2 = stacks2[index2];
                list.add(stack2);
            }
            this.applyItems((List) list);
        }
    }

    private File getFile() {
        return FilesKt.resolve(InventoryQolModule.INSTANCE.getConfigManager().getBaseDir(), "worn_equipment.dat");
    }

    private int resolveCountForItemStack(ItemStack stack) {
        Object obj = null;
        int idx = 0;
        ItemLore itemLore = (ItemLore) stack.get(DataComponents.LORE);
        if (itemLore != null) {
            List list = itemLore.lines();
            if (list != null) {
                List list2 = list;
                ListIterator listIterator = list2.listIterator(list2.size());
                while (true) {
                    if (listIterator.hasPrevious()) {
                        Object item = listIterator.previous();
                        Component component = (Component) item;
                        if (StringsKt.isBlank(component.getString())) {
                            continue;
                        }
                        obj = item;
                        break;
                    }
                    obj = null;
                    break;
                }
                Component component2 = (Component) obj;
                if ((Component) obj != null) {
                    String text = component2.getString();
                    if (text != null) {
                        String str = NebulaRuntime.parseTextSecondary(text);
                        if (str != null) {
                            String text2 = str;
                            CharSequence text3 = text2;
                            char[] chs = new char[] { ' ' };
                            List list3 = KotlinReflectBridge.StringsKt_split$default_2(text3, chs, false, 0, 6, null);
                            List list4 = items;
                            int index = 0;
                            Iterator it = list4.iterator();
                            idx = -1;
                            while (it.hasNext()) {
                                Object item2 = it.next();
                                List list5 = (List) item2;
                                Iterable iterable = list5;
                                boolean matched;
                                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                    matched = false;
                                } else {
                                    Iterator it2 = iterable.iterator();
                                    matched = false;
                                    while (it2.hasNext()) {
                                        Object item3 = it2.next();
                                        String text4 = (String) item3;
                                        if (list3.contains(text4)) {
                                            matched = true;
                                            break;
                                        }
                                    }
                                }
                                if (matched) {
                                    idx = index;
                                    break;
                                }
                                index++;
                            }
                            return idx;
                        }
                    }
                }
                return -1;
            }
        }
        return -1;
    }

    static {
        INSTANCE = new WornEquipmentTracker();
        int[] idxs = new int[] { 10, 19, 28, 37 };
        countArray = idxs;
        PATTERN = new Regex("^\\(\\d+/\\d+\\) Loadouts$");
        PATTERN_PRIMARY = new Regex("^\\(\\d+/\\d+\\) Equipment Sets$");
        PATTERN_SECONDARY = new Regex("^You equipped a (.+)!$");
        List[] lists = new List[] { CollectionsKt.listOf("NECKLACE"), CollectionsKt.listOf("CLOAK"), CollectionsKt.listOf("BELT"), null };
        String[] strs = new String[] { "GLOVES", "BRACELET" };
        lists[3] = CollectionsKt.listOf(strs);
        items = CollectionsKt.listOf(lists);
        label = "";
        itemStackArray = new ItemStack[4];
        ShutdownHookManager.INSTANCE.registerCloseHook(new WornEquipmentTracker.AsyncTask(null));
    }

    public static final class ItemStackHolder {

        public final ItemStack itemStack;

        public final int count;

        public final int countPrimary;

        public final long timestamp;

        public boolean enabled;

        public ItemStackHolder(ItemStack itemStack2, int count2, int countPrimary2, long timestamp2) {
            this.itemStack = itemStack2;
            this.count = count2;
            this.countPrimary = countPrimary2;
            this.timestamp = timestamp2;
        }

        public final ItemStack getItemStack() {
            return this.itemStack;
        }

        public final int getCount() {
            return this.count;
        }

        public final int getCountPrimary() {
            return this.countPrimary;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final void setEnabled(boolean enabled2) {
            this.enabled = enabled2;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function1<Object, Object> {

        public int label;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    WornEquipmentTracker.processWornEquipmentTracker(WornEquipmentTracker.INSTANCE, false);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object executeAsync(Continuation continuation) {
            return ((WornEquipmentTracker.AsyncTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj) {
            return this.executeAsync((Continuation) obj);
        }

        public AsyncTask(Continuation continuation) {
            super(1, continuation);
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new WornEquipmentTracker.AsyncTask(continuation);
        }
    }

    public static final class FunctionTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Function0 function;

        public FunctionTask(Function0 function2, Continuation continuation) {
            super(2, continuation);
            this.function = function2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.function.invoke();
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new WornEquipmentTracker.FunctionTask(this.function, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((WornEquipmentTracker.FunctionTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
