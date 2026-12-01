package zip.nebula.client.skyblock.menu;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BackpackStorageTask extends SubTaskBase {

    public static final BackpackStorageTask INSTANCE = new BackpackStorageTask();

    public static final Regex MATCH_PATTERN = new Regex("Backpack \\(Slot #(\\d+)\\)$");

    public static List items = CollectionsKt.emptyList();

    public static List primaryItems = CollectionsKt.emptyList();

    public static BackpackStorageTask.PrimaryActionEntry nestedState;

    public static BackpackStorageTask.Mode primaryNestedState = BackpackStorageTask.Mode.CLOSING;

    public static final Set itemSet = new LinkedHashSet();

    public static final Set primaryItemSet = new LinkedHashSet();

    public static final Set secondaryItemSet = new LinkedHashSet();

    public static StoragePageKey storagePage = new StoragePageKey(StorageContainerKind.BACKPACK, -1);

    public static int count;

    public static int primaryCount;

    public static String activeBackpackTitle;

    public static int secondaryCount = -1;

    public static int alternateCount;

    public static boolean enabled;

    public static final CooldownTimer timeoutDuration = new CooldownTimer(DurationKt.toDuration(110, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer primaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(350, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(250, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer secondaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer alternateTimeoutDuration = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer fallbackTimeoutDuration = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

    public static final CooldownTimer extendedTimeoutDuration = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));

    private void processTarget() {
        Iterable iterable = items;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            BackpackStorageTask.SecondaryActionEntry secondaryActionEntry2 = (BackpackStorageTask.SecondaryActionEntry) item;
            if (INSTANCE.isState(secondaryActionEntry2) && INSTANCE.resolveIndex(secondaryActionEntry2) == null) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        if (list2.isEmpty()) {
            Function0 action = nestedState != null ? nestedState.getActionCallback() : null;
            this.stopTask();
            if (action != null) {
                action.invoke();
            }
        } else {
            String str = KotlinStdlib.joinToString(list2, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) secondaryActionEntry -> BackpackStorageTask.resolveCharSequence((BackpackStorageTask.SecondaryActionEntry) secondaryActionEntry)), 31);
            iterable = list2;
            String text2 = str;
            list = new ArrayList();
            for (Object item2 : iterable) {
                BackpackStorageTask.SecondaryActionEntry secondaryActionEntry3 = (BackpackStorageTask.SecondaryActionEntry) item2;
                Iterable items2 = secondaryActionEntry3.getItems();
                CollectionsKt.addAll(list, items2);
            }
            List list3 = (List) list;
            this.processText("No room left for " + text2 + " (backpacks " + KotlinStdlib.joinToString(CollectionsKt.sorted(CollectionsKt.distinct(list3)), null, null, null, 0, null, null, 63) + ")");
        }
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            this.setRunning(false);
            if (activeBackpackTitle != null) {
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }
            nestedState = null;
            primaryItems = CollectionsKt.emptyList();
            activeBackpackTitle = null;
            secondaryCount = -1;
            super.stopTask();
        }
    }

    public final void processItems(List list, List list2, BackpackStorageTask.PrimaryActionEntry primaryActionEntry) {
        this.stopIfRunning();
        items = list;
        primaryItems = list2;
        nestedState = primaryActionEntry;
        secondaryItemSet.clear();
        CollectionsKt.addAll(secondaryItemSet, itemSet);
        CollectionsKt.addAll(secondaryItemSet, primaryItemSet);
        primaryCount = 0;
        primaryNestedState = BackpackStorageTask.Mode.CLOSING;
        alternateTimeoutDuration.rewindByDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
        secondaryTimeoutDuration.rewindByDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
        this.setRunning(true);
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.processItems((List) obj, (BackpackStorageTask.PrimaryActionEntry) obj2);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            switch(primaryNestedState) {
                case CLOSING:
                    this.resetState();
                    break;
                case OPENING:
                    this.processTargetPrimary();
                    break;
                case STORING:
                    this.processTargetSecondary();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    private void openTarget() {
        primaryCount++;
        if (primaryCount > 25) {
            this.processText("Opened 25 backpacks without finishing");
        } else {
            int idx = count++;
            activeBackpackTitle = null;
            primaryNestedState = BackpackStorageTask.Mode.OPENING;
            fallbackTimeoutDuration.reset();
            NebulaChatLogger.valueWithDefaults(storagePage.getType() == StorageContainerKind.BACKPACK ? "/bp " + storagePage.getNumber() : "/" + storagePage.getDisplayTitle(), false, 2, null);
        }
    }

    private Integer resolveIndex(BackpackStorageTask.SecondaryActionEntry secondaryActionEntry) {
        Iterable items2 = secondaryActionEntry.getItems();
        Iterator it = items2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (secondaryItemSet.contains(idx)) {
                    continue;
                }
                obj = item;
                break;
            }
        return (Integer) obj;
    }

    private void processNamedEntry(ScreenSyncTracker.NamedEntry namedEntry) {
        MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, namedEntry.getText());
        if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
                String str = (String) groups.get(1);
                if (str != null) {
                    Integer parsedInt = StringsKt.toIntOrNull(str);
                    if (parsedInt != null) {
                        int idx = parsedInt;
                        primaryItemSet.remove(idx);
                        Iterable iterable = RangesKt.until(9, namedEntry.getPrimaryCount());
                        boolean flag;
                        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                            flag = true;
                        } else {
                            label59: {
                                Iterator it = iterable.iterator();
                                while (it.hasNext()) {
                                    int index = ((IntIterator) it).nextInt();
                                    ItemStack stack = (ItemStack) namedEntry.getLookupMap().get(index);
                                    if (!(stack != null) || (stack.isEmpty())) {
                                        flag = false;
                                        break label59;
                                    }
                                }
                                flag = true;
                            }
                        }
                        if (flag) {
                            itemSet.add(idx);
                        } else {
                            itemSet.remove(idx);
                        }
                        return;
                    }
                }
            }
        }
    }

    private void registerItemSet(Set set) {
        if (storagePage.getType() == StorageContainerKind.BACKPACK) {
            set.add(storagePage.getNumber());
            secondaryItemSet.add(storagePage.getNumber());
        }
        Iterable iterable = primaryItems;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            BackpackStorageTask.ActionEntry actionEntry = (BackpackStorageTask.ActionEntry) item;
            if (!Objects.equals(actionEntry.getStoragePage(), storagePage)) {
                list.add(item);
            }
        }
        primaryItems = (List) list;
        secondaryCount = -1;
        this.processTargetAlternate();
    }

    private void processCount(int idx, ItemStack stack, boolean flag) {
        secondaryCount = idx;
        alternateCount = stack.getCount();
        enabled = flag;
        extendedTimeoutDuration.reset();
        timeoutDuration.reset();
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
    }

    private void resetState() {
        Integer intVal = null;
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            if (CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutDuration, false, 1, null)) {
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                alternateTimeoutDuration.reset();
            }
        } else if (CooldownTimer.hasElapsedWithDefaults(alternateTimeoutDuration, false, 1, null)) {
            StoragePageKey storagePageKey;
            label61: {
                BackpackStorageTask.ActionEntry actionEntry = (BackpackStorageTask.ActionEntry) CollectionsKt.firstOrNull(primaryItems);
                if (actionEntry != null) {
                    storagePageKey = actionEntry.getStoragePage();
                    if (storagePageKey != null) {
                        break label61;
                    }
                }
                Iterable iterable = items;
                int idx = 0;
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    BackpackStorageTask.SecondaryActionEntry secondaryActionEntry = (BackpackStorageTask.SecondaryActionEntry) item;
                    if (this.isState(secondaryActionEntry)) {
                        list.add(item);
                    }
                }
                Iterator it = ((List) list).iterator();
                intVal = null;
                while (it.hasNext()) {
                    BackpackStorageTask.SecondaryActionEntry secondaryActionEntry2 = (BackpackStorageTask.SecondaryActionEntry) it.next();
                    Integer intVal2 = this.resolveIndex(secondaryActionEntry2);
                    if (intVal2 != null) {
                        intVal = intVal2;
                        break;
                    }
                }
                if (intVal == null) {
                    this.processTarget();
                    return;
                }
                idx = intVal.intValue();
                storagePageKey = new StoragePageKey(StorageContainerKind.BACKPACK, idx);
            }
            storagePage = storagePageKey;
            count = 0;
            this.openTarget();
        }
    }

    private void processTargetPrimary() {
        String str = activeBackpackTitle;
        if (str == null) {
            if (CooldownTimer.hasElapsedWithDefaults(fallbackTimeoutDuration, false, 1, null)) {
                if (count < 2) {
                    this.openTarget();
                } else {
                    this.processText(storagePage.getDisplayName() + " didn't open");
                }
            }
        } else {
            if (StringsKt.equals(str, "Storage", true)) {
                this.registerItemSet(primaryItemSet);
            } else if (Objects.equals(StorageIndexSerializer.INSTANCE.resolveContextForLabel(str), storagePage)) {
                primaryNestedState = BackpackStorageTask.Mode.STORING;
                timeoutDuration.reset();
                primaryTimeoutDuration.reset();
            } else {
                this.processText("Expected " + storagePage.getDisplayName() + ", but \"" + str + "\" opened");
            }
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning() && primaryNestedState == BackpackStorageTask.Mode.OPENING) {
            activeBackpackTitle = inventoryOpened.getInventory().getText();
        }
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
        this.processNamedEntry(inventoryUpdated.getInventory());
    }

    private void processTargetSecondary() {
        boolean flag = false;
        boolean matched = false;
        if (CooldownTimer.hasElapsedWithDefaults(timeoutDuration, false, 1, null) && CooldownTimer.hasElapsedWithDefaults(primaryTimeoutDuration, false, 1, null)) {
            Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (!Objects.equals(textAlt != null ? NebulaRuntime.parseTextSecondary(((String) textAlt)) : null, activeBackpackTitle)) {
                this.processText(storagePage.getDisplayName() + " closed unexpectedly");
            } else if (MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
                if (secondaryCount >= 0) {
                    Slot orNull = (Slot) CollectionsKt.getOrNull(MinecraftAccessor.getPlayer().containerMenu.slots, secondaryCount);
                    ItemStack stack = orNull != null ? orNull.getItem() : null;
                    if (stack != null && !stack.isEmpty() && stack.getCount() >= alternateCount) {
                        if (!CooldownTimer.hasElapsedWithDefaults(extendedTimeoutDuration, false, 1, null)) {
                            return;
                        }
                        if (!enabled) {
                            this.registerItemSet(itemSet);
                            return;
                        }
                    }
                    secondaryCount = -1;
                }
                Iterable iterable = primaryItems;
                int idx = 0;
                Iterator it = iterable.iterator();
                textAlt = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        BackpackStorageTask.ActionEntry actionEntry = (BackpackStorageTask.ActionEntry) obj;
                        if (!Objects.equals(actionEntry.getStoragePage(), storagePage)) {
                            continue;
                        }
                        textAlt = obj;
                        break;
                    }
                Object actionEntry2 = (textAlt);
                if (actionEntry2 != null) {
                    BackpackStorageTask.ActionEntry actionEntry3 = ((BackpackStorageTask.ActionEntry) actionEntry2);
                    primaryItems = CollectionsKt.minus(primaryItems, ((BackpackStorageTask.ActionEntry) actionEntry2));
                    List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
                    if (items2 != null) {
                        Iterable iterable2 = CollectionsKt.withIndex(items2);
                        if (iterable2 != null) {
                            List list = CollectionsKt.drop(iterable2, 9);
                            if (list != null) {
                                Iterable iterable3 = list;
                                Iterator it2 = iterable3.iterator();
                                textAlt = null;
                                while (it2.hasNext()) {
                                    Object item2 = it2.next();
                                    IndexedValue indexed = (IndexedValue) item2;
                                    ItemStack stack2 = (ItemStack) indexed.component2();
                                    if (!stack2.isEmpty() && (Boolean) actionEntry3.getTransformCallback().invoke(stack2)) {
                                        textAlt = item2;
                                        break;
                                    }
                                }
                                Object indexed2 = (textAlt);
                                if ((kotlin.collections.IndexedValue)(textAlt) != null) {
                                    IndexedValue indexed3 = ((IndexedValue) indexed2);
                                    int index = indexed3.component1();
                                    ItemStack stack3 = (ItemStack) indexed3.component2();
                                    INSTANCE.processCount(index, stack3, true);
                                    return;
                                }
                            }
                        }
                    }
                } else {
                    iterable = items;
                    idx = 0;
                    Collection list2 = new ArrayList();
                    for (Object item : iterable) {
                        label231: {
                            BackpackStorageTask.SecondaryActionEntry secondaryActionEntry = (BackpackStorageTask.SecondaryActionEntry) item;
                            if (storagePage.getType() == StorageContainerKind.BACKPACK) {
                                Integer intVal = INSTANCE.resolveIndex(secondaryActionEntry);
                                int number = storagePage.getNumber();
                                if (intVal != null && intVal == number) {
                                    flag = true;
                                    break label231;
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            list2.add(item);
                        }
                    }
                    List list3 = (List) list2;
                    Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
                    Iterator it3 = itemsAlt.iterator();
                    textAlt = null;
                    while (it3.hasNext()) {
                        Object item3;
                        label219: {
                            item3 = it3.next();
                            IndexedValue indexed4 = (IndexedValue) item3;
                            ItemStack stack4 = (ItemStack) indexed4.component2();
                            if (!stack4.isEmpty()) {
                                Iterable iterable4 = list3;
                                boolean matched2;
                                if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                                    matched2 = false;
                                } else {
                                    Iterator it4 = iterable4.iterator();
                                    matched2 = false;
                                    while (it4.hasNext()) {
                                        Object item4 = it4.next();
                                        BackpackStorageTask.SecondaryActionEntry secondaryActionEntry2 = (BackpackStorageTask.SecondaryActionEntry) item4;
                                        if ((Boolean) secondaryActionEntry2.getTransformCallback().invoke(stack4)) {
                                            matched2 = true;
                                            break;
                                        }
                                    }
                                }
                                if (matched2) {
                                    matched = true;
                                    break label219;
                                }
                            }
                            matched = false;
                        }
                        if (matched) {
                            textAlt = item3;
                            break;
                        }
                    }
                    Object indexed5 = (textAlt);
                    if ((kotlin.collections.IndexedValue)(textAlt) == null) {
                        this.processTargetAlternate();
                    } else {
                        IndexedValue indexed6 = ((IndexedValue) indexed5);
                        idx = indexed6.component1();
                        ItemStack stack5 = (ItemStack) indexed6.component2();
                        List items3 = SkyBlockMenuHelper.INSTANCE.getItems();
                        List list4 = items3 != null ? CollectionsKt.drop(items3, 9) : null;
                        if (list4 == null) {
                            list4 = CollectionsKt.emptyList();
                        }
                        List list5 = list4;
                        Iterable iterable5 = list5;
                        boolean matched3;
                        if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                            matched3 = true;
                        } else {
                            Iterator it5 = iterable5.iterator();
                            matched3 = true;
                            while (it5.hasNext()) {
                                Object item5 = it5.next();
                                ItemStack stack6 = (ItemStack) item5;
                                if (stack6.isEmpty() || ItemStack.isSameItemSameComponents(stack6, stack5) && stack6.getCount() < stack6.getMaxStackSize()) {
                                    matched3 = false;
                                    break;
                                }
                            }
                        }
                        if (matched3) {
                            this.registerItemSet(itemSet);
                        } else {
                            this.processCount(idx, stack5, false);
                        }
                    }
                }
            }
        }
    }

    private boolean isState(BackpackStorageTask.SecondaryActionEntry secondaryActionEntry) {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        boolean flag;
        if (itemsFallback instanceof Collection && ((Collection) itemsFallback).isEmpty()) {
            flag = false;
        } else {
            Iterator it = itemsFallback.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                ItemStack stack = (ItemStack) obj;
                if (!stack.isEmpty() && (Boolean) secondaryActionEntry.getTransformCallback().invoke(stack)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        this.processNamedEntry(inventoryClosed.getOldInventory());
    }

    public static final CharSequence resolveCharSequence(BackpackStorageTask.SecondaryActionEntry secondaryActionEntry) {
        return secondaryActionEntry.getText();
    }

    private void processTargetAlternate() {
        primaryNestedState = BackpackStorageTask.Mode.CLOSING;
        secondaryTimeoutDuration.reset();
    }

    private void processText(String str) {
        Function1 callback = nestedState != null ? nestedState.getTransformCallback() : null;
        this.stopTask();
        if (callback != null) {
            callback.invoke(str);
        }
    }

    public void processItems(List list, BackpackStorageTask.PrimaryActionEntry primaryActionEntry) {
        this.processItems(list, CollectionsKt.emptyList(), primaryActionEntry);
    }

    public static enum Mode {

        OPENING, STORING, CLOSING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class ActionEntry {

        public final String text;

        public final StoragePageKey storagePage;

        public final Function1 transformCallback;

        @JvmField
        public static final int COUNT = StoragePageKey.COMPOSE_STABILITY;

        public ActionEntry(String text2, StoragePageKey storagePage2, Function1 transformCallback2) {
            this.text = text2;
            this.storagePage = storagePage2;
            this.transformCallback = transformCallback2;
        }

        public final String getText() {
            return this.text;
        }

        public final StoragePageKey getStoragePage() {
            return this.storagePage;
        }

        public final Function1 getTransformCallback() {
            return this.transformCallback;
        }
    }

    public static final class PrimaryActionEntry {

        public final Function0 actionCallback;

        public final Function1 transformCallback;

        public PrimaryActionEntry(Function0 actionCallback2, Function1 transformCallback2) {
            this.actionCallback = actionCallback2;
            this.transformCallback = transformCallback2;
        }

        public final Function1 getTransformCallback() {
            return this.transformCallback;
        }

        public final Function0 getActionCallback() {
            return this.actionCallback;
        }
    }

    public static final class SecondaryActionEntry {

        public final String text;

        public final List items;

        public final Function1 transformCallback;

        public static final int COUNT = 8;

        public final List getItems() {
            return this.items;
        }

        public final Function1 getTransformCallback() {
            return this.transformCallback;
        }

        public final String getText() {
            return this.text;
        }

        public SecondaryActionEntry(String text2, List items2, Function1 transformCallback2) {
            this.text = text2;
            this.items = items2;
            this.transformCallback = transformCallback2;
        }
    }

    
}
