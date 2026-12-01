package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestCategory;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionQuest;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
public final class TownBoardMenuTask extends SubTaskBase {

    public static final TownBoardMenuTask INSTANCE = new TownBoardMenuTask();

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);

    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);

    public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);

    public static CrimsonFaction crimsonFaction;

    public static TownBoardMenuTask.BoardActionCallbacks boardActionCallbacks;

    public static List items = CollectionsKt.emptyList();

    public static int counter;

    public static final ArrayDeque queue = new ArrayDeque();

    public static final HashSet visitedSet = new HashSet();

    public static BlockPos targetPos;

    public static RotationHandle rotationHandle;

    public static boolean active;

    public static int activeCounter;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

    public static TownBoardMenuTask.MenuState menuState = TownBoardMenuTask.MenuState.FIND;

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning()) {
            String text = inventoryOpened.getInventory().getText();
            TownBoardMenuTask.MenuState menuState2 = menuState;
            String str = KotlinStdlib.durationToString(cooldownTimer.getElapsedDuration());
            TownBoardMenuTask.MenuState menuState3 = menuState2;
            String text2 = text;
            NebulaChatLogger.logText("Town Board", "The menu '" + text2 + "' opened in " + menuState3 + ", " + str + " into it");
            switch(menuState) {
                case OPENING:
                    this.updateBoardMenuDirect();
                    timeoutTimer.reset();
                    this.handleTownBoard(TownBoardMenuTask.MenuState.READ);
                case READ:
                default:
                    break;
                case PAYING:
                    this.updateBoardMenuCached();
            }
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            switch(menuState) {
                case FIND:
                    this.updateBoardMenuNow();
                    break;
                case AIM:
                    this.updateBoardMenuSafe();
                    break;
                case OPENING:
                    if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), CURRENT_TIMEOUT_DURATION) > 0) {
                        this.handleTownBoardAlt("The frame's menu didn't open");
                    }
                    break;
                case READ:
                    if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                        this.updateBoardMenuActive();
                    }
                    break;
                case PAYING:
                    if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), PRIMARY_TIMEOUT_DURATION) > 0) {
                        NebulaChatLogger.logText("Town Board", "No menu came back " + KotlinStdlib.durationToString(PRIMARY_TIMEOUT_DURATION) + " after the click, the menu up is '" + SkyBlockMenuHelper.INSTANCE.getTextAlt() + "'");
                        this.updateBoardMenuCached();
                    }
                    break;
                case CLOSING:
                    if (MinecraftAccessor.getInstance().gui.screen() == null && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                        this.updateBoardMenuFast();
                    }
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            this.setRunning(false);
            boardActionCallbacks = null;
            crimsonFaction = null;
            items = CollectionsKt.emptyList();
            queue.clear();
            visitedSet.clear();
            targetPos = null;
            this.updateBoardMenuDirect();
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            super.stopTask();
        }
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.handleCrimsonFaction((CrimsonFaction) obj, (TownBoardMenuTask.BoardActionCallbacks) obj2);
    }

    public static final void updateBoardMenu() {
        active = true;
    }

    private void updateBoardMenuNow() {
        List list = this.collectItemsAlt(crimsonFaction);
        if (list.isEmpty()) {
            if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), TIMEOUT_DURATION) > 0) {
                AABB bounds = crimsonFaction.getBounds();
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                List list2 = SequencesKt.toList(SequencesKt.filter(sequence, TownBoardMenuTask.ItemFrameFilter.INSTANCE));
                int count = list2.size();
                Iterable iterable = list2;
                int idx = count;
                String str = "Town Board";
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    ItemFrame itemFrame = (ItemFrame) item;
                    list3.add(itemFrame.blockPosition().toShortString() + " " + itemFrame.getItem().getHoverName().getString());
                }
                List list4 = (List) list3;
                NebulaChatLogger.logText(str, "The " + idx + " frames in the board's box: " + list4);
                this.handleText("No Town Board frames around");
            }
        } else if (list.size() != counter) {
            counter = list.size();
        } else {
            items = list;
            List list5 = boardActionCallbacks.isActive() ? list : this.collectItems(list);
            Iterable iterable2 = list5;
            String text = "Town Board";
            Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item2 : iterable2) {
                ItemFrame itemFrame2 = (ItemFrame) item2;
                list6.add(itemFrame2.blockPosition().toShortString());
            }
            List list7 = (List) list6;
            int count2 = list.size();
            iterable2 = list;
            int index = count2;
            List list8 = list7;
            list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item3 : iterable2) {
                ItemFrame itemFrame3 = (ItemFrame) item3;
                list6.add(itemFrame3.blockPosition().toShortString());
            }
            List list9 = (List) list6;
            String text2 = KotlinStdlib.durationToString(cooldownTimer.getElapsedDuration());
            NebulaChatLogger.logText(text, "Opening " + list8 + " of the " + index + " frames at " + list9 + ", found after " + text2);
            queue.addAll(list5);
            this.updateBoardMenuFast();
        }
    }

    private List collectItems(List list) {
        Object obj = null;
        Map entriesByKey = FactionQuestTracker.INSTANCE.getEntriesByKey();
        Iterable values = FactionQuestTracker.INSTANCE.getCacheMap().values();
        Function1 handlerCallback = boardActionCallbacks.getHandlerCallback();
        Collection list2 = new ArrayList();
        for (Object item : values) {
            if ((Boolean) handlerCallback.invoke(item)) {
                list2.add(item);
            }
        }
        values = (List) list2;
        Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));
        for (Object item2 : values) {
            CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) item2;
            list3.add(crimsonFactionQuest.getCategory());
        }
        List list4 = (List) list3;
        Iterable iterable = list4;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            Iterator it = iterable.iterator();
            while (true) {
                if (!it.hasNext()) {
                    matched = false;
                    break;
                }
                Object item4 = it.next();
                CrimsonQuestCategory crimsonQuestCategory = (CrimsonQuestCategory) item4;
                Iterable iterable2 = list;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    matched = true;
                } else {
                    Iterator it2 = iterable2.iterator();
                    matched = true;
                    while (it2.hasNext()) {
                        Object item5 = it2.next();
                        ItemFrame itemFrame = (ItemFrame) item5;
                        if (Objects.equals(itemFrame.blockPosition(), entriesByKey.get(crimsonQuestCategory))) {
                            matched = false;
                            break;
                        }
                    }
                }
                if (matched) {
                    matched = true;
                    break;
                }
            }
        }
        boolean matched2 = matched;
        NebulaChatLogger.logText("Town Board", "Wanted " + list4 + ", their frames " + entriesByKey + ", one of them has no frame yet " + matched2);
        Iterable iterable3 = list;
        list2 = new ArrayList();
        for (Object item3 : iterable3) {
            ItemFrame itemFrame2 = (ItemFrame) item3;
            Iterable entries = entriesByKey.entrySet();
            Iterator it3 = entries.iterator();
            obj = null;
            while (it3.hasNext()) {
                Object item6 = it3.next();
                Entry entry = (Entry) item6;
                if (Objects.equals(entry.getValue(), itemFrame2.blockPosition())) {
                    obj = item6;
                    break;
                }
            }
            CrimsonQuestCategory crimsonQuestCategory2 = (Entry) obj != null ? (CrimsonQuestCategory) ((Entry) obj).getKey() : null;
            if (crimsonQuestCategory2 == null ? matched2 : list4.contains(crimsonQuestCategory2)) {
                list2.add(item3);
            }
        }
        return (List) list2;
    }

    private void updateBoardMenuSafe() {
        ItemFrame itemFrame = (ItemFrame) queue.first();
        if (!active && KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ACTIVE_TIMEOUT_DURATION) <= 0) {
            RotationHandle rotationHandle2 = rotationHandle;
            if (rotationHandle == null) {
                RotationHandle rotationHandle3 = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(itemFrame.getBoundingBox().getCenter(), 0.15), new AimSettings(true, ((Runnable) TownBoardMenuTask::updateBoardMenu)), false, 4, null);
                rotationHandle = rotationHandle3;
                rotationHandle2 = rotationHandle3;
            }
            RotationHandle rotationHandle4 = rotationHandle2;
            if (rotationHandle4.isState() && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                ItemFrame itemFrame2 = this.resolveItemFrame();
                if (itemFrame2 != null && items.contains(itemFrame2)) {
                    String str;
                    Object hitResult;
                    label38: {
                        InputController.INSTANCE.rightClick();
                        targetPos = itemFrame2.blockPosition();
                        str = itemFrame.blockPosition().toShortString();
                        if (targetPos != null) {
                            hitResult = ((targetPos.toShortString()));
                            if (hitResult != null) {
                                break label38;
                            }
                        }
                        hitResult = MinecraftAccessor.getInstance().hitResult;
                        hitResult = hitResult != null ? ((((HitResult) hitResult).getType())) : null;
                    }
                    boolean isState = rotationHandle4.isState();
                    int count = queue.size();
                    String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
                    int idx = count;
                    boolean flag = isState;
                    Object obj = hitResult;
                    String text = str;
                    NebulaChatLogger.logText("Town Board", "Clicked for the frame at " + text + " with the crosshair on " + obj + ", the aim settled " + flag + ", " + idx + " frames left, from " + noPlayer);
                    this.handleTownBoard(TownBoardMenuTask.MenuState.OPENING);
                }
            }
        } else {
            this.handleTownBoardAlt("Couldn't aim at the frame at " + itemFrame.blockPosition().toShortString());
        }
    }

    private void recordCrimsonQuestCategory(CrimsonQuestCategory crimsonQuestCategory, BlockPos pos) {
        visitedSet.add(pos);
        Iterable entries = FactionQuestTracker.INSTANCE.getEntriesByKey().entrySet();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item2 = it.next();
                Entry entry = (Entry) item2;
                if (!Objects.equals(entry.getValue(), pos)) {
                    continue;
                }
                obj = item2;
                break;
            }
        CrimsonQuestCategory crimsonQuestCategory2 = (Entry) obj != null ? (CrimsonQuestCategory) ((Entry) obj).getKey() : null;
        FactionQuestTracker.INSTANCE.handleCrimsonQuestCategoryAlt(crimsonQuestCategory, pos);
        if (crimsonQuestCategory2 != null && crimsonQuestCategory2 != crimsonQuestCategory) {
            NebulaChatLogger.logText("Town Board", pos.toShortString() + " shows " + crimsonQuestCategory + ", not " + crimsonQuestCategory2 + ", opening every frame");
            Iterable iterable = items;
            ArrayDeque arrayDeque = queue;
            Collection list = new ArrayList();
            for (Object item : iterable) {
                ItemFrame itemFrame = (ItemFrame) item;
                if (!visitedSet.contains(itemFrame.blockPosition()) && !queue.contains(itemFrame)) {
                    list.add(item);
                }
            }
            arrayDeque.addAll((List) list);
        }
    }

    private void handleTownBoard(TownBoardMenuTask.MenuState menuState2) {
        if (menuState != menuState2) {
            NebulaChatLogger.logText("Town Board", menuState + " -> " + menuState2);
        }
        menuState = menuState2;
        cooldownTimer.reset();
    }

    private void handleTownBoardAlt(String str) {
        NebulaChatLogger.logText("Town Board", str + " (try " + (activeCounter + 1) + ")");
        this.updateBoardMenuDirect();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        activeCounter++;
        if (activeCounter >= 3) {
            this.handleText(str);
        } else {
            timeoutTimer.reset();
            this.handleTownBoard(TownBoardMenuTask.MenuState.AIM);
        }
    }

    private void updateBoardMenuDirect() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        active = false;
    }

    private List collectItemsAlt(CrimsonFaction crimsonFaction2) {
        AABB bounds = crimsonFaction2.getBounds();
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        List list = SequencesKt.toList(SequencesKt.filter(sequence, TownBoardMenuTask.ActiveItemFrameFilter.INSTANCE));
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            ItemFrame itemFrame = (ItemFrame) item;
            if (itemFrame.getItem().has(DataComponents.MAP_ID)) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        Iterable iterable2 = list3;
        Map map = new LinkedHashMap();
        int idx = 0;
        for (Object item2 : iterable2) {
            ItemFrame itemFrame2 = (ItemFrame) item2;
            MapId mapId = (MapId) itemFrame2.getItem().get(DataComponents.MAP_ID);
            Object obj = map.get(mapId);
            Object item5;
            if (obj == null) {
                List list4 = new ArrayList();
                map.put(mapId, list4);
                item5 = list4;
            } else {
                item5 = obj;
            }
            List list5 = (List) item5;
            list5.add(item2);
        }
        Iterable values = map.values();
        Iterator it = values.iterator();
        Object item6;
        if (!it.hasNext()) {
            item6 = null;
        } else {
            Object item7 = it.next();
            if (!it.hasNext()) {
                item6 = (List) item7;
            } else {
                List list6 = (List) item7;
                idx = list6.size();
                do {
                    Object item8 = it.next();
                    List list7 = (List) item8;
                    int count = list7.size();
                    if (idx < count) {
                        item7 = item8;
                        idx = count;
                    }
                } while (it.hasNext());
                item6 = (List) item7;
            }
        }
        if (item6 != null) {
            List list8 = (List) item6;
            item6 = list8.size() > 1 ? list8 : null;
        } else {
            item6 = null;
        }
        List list9 = (List) item6;
        item6 = list9;
        if (list9 == null) {
            Iterable iterable3 = list3;
            HashSet set = new HashSet();
            ArrayList list10 = new ArrayList();
            for (Object item3 : iterable3) {
                ItemFrame itemFrame3 = (ItemFrame) item3;
                BlockPos pos = itemFrame3.blockPosition();
                if (set.add(pos)) {
                    list10.add(item3);
                }
            }
            Iterable iterable4 = list10;
            Collection list11 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable4, 10));
            for (Object item4 : iterable4) {
                ItemFrame itemFrame4 = (ItemFrame) item4;
                Iterable iterable5 = list;
                Iterator it2 = iterable5.iterator();
                item6 = null;
                while (it2.hasNext()) {
                    Object item9 = it2.next();
                    ItemFrame itemFrame5 = (ItemFrame) item9;
                    if (Objects.equals(itemFrame5.blockPosition(), itemFrame4.blockPosition()) && itemFrame5.getItem().isEmpty()) {
                        item6 = item9;
                        break;
                    }
                }
                item6 = (ItemFrame) item6;
                if ((ItemFrame) item6 == null) {
                    item6 = itemFrame4;
                }
                list11.add(item6);
            }
            List list12 = (List) list11;
            item6 = list12.size() > 1 ? list12 : null;
        }
        List list13 = (List) item6;
        if (list13 != null) {
            Iterable iterable6 = list13;
            item6 = CollectionsKt.sortedWith(iterable6, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         ItemFrame cmpItemFrame = (ItemFrame)_cmpA1;
         Comparable cmpZ = cmpItemFrame.blockPosition().getZ();
         cmpItemFrame = (ItemFrame)_cmpB1;
         Comparable cmpComparable = cmpZ;
         return ComparisonsKt.compareValues(cmpComparable, cmpItemFrame.blockPosition().getZ());
      }));
        } else {
            item6 = null;
        }
        if (item6 == null) {
            item6 = CollectionsKt.emptyList();
        }
        return ((java.util.List)(item6));
    }

    private void updateBoardMenuFast() {
        activeCounter = 0;
        if (queue.isEmpty()) {
            this.updateTownBoard();
        } else {
            this.handleTownBoard(TownBoardMenuTask.MenuState.AIM);
        }
    }

    public void handleCrimsonFaction(CrimsonFaction crimsonFaction2, TownBoardMenuTask.BoardActionCallbacks boardActionCallbacks2) {
        this.stopIfRunning();
        crimsonFaction = crimsonFaction2;
        boardActionCallbacks = boardActionCallbacks2;
        this.setRunning(true);
        items = CollectionsKt.emptyList();
        counter = 0;
        queue.clear();
        visitedSet.clear();
        String label = crimsonFaction2.getLabel();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        boolean isActive = boardActionCallbacks2.isActive();
        Map entriesByKey = FactionQuestTracker.INSTANCE.getEntriesByKey();
        boolean flag = isActive;
        String str = noPlayer;
        String text = label;
        NebulaChatLogger.logText("Town Board", "Started for the " + text + "s at " + str + ", reading every frame " + flag + ", the frames known are " + entriesByKey);
        this.handleTownBoard(TownBoardMenuTask.MenuState.FIND);
    }

    private void updateTownBoard() {
        Iterable iterable = visitedSet;
        String str = "Town Board";
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            list.add(pos.toShortString());
        }
        NebulaChatLogger.logText(str, "Done, opened " + (List) list + ", the quests are " + FactionQuestTracker.INSTANCE.getCacheMap().values());
        Runnable task = boardActionCallbacks != null ? boardActionCallbacks.getCallback() : null;
        this.stopTask();
        if (task != null) {
            task.run();
        }
    }

    private void handleText(String str) {
        TownBoardMenuTask.MenuState menuState2 = menuState;
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        TownBoardMenuTask.MenuState menuState3 = menuState2;
        NebulaChatLogger.logText("Town Board", "Failed in " + menuState3 + " at " + noPlayer + ": " + str);
        Function1 callback = boardActionCallbacks != null ? boardActionCallbacks.getActiveHandlerCallback() : null;
        this.stopTask();
        if (callback != null) {
            callback.invoke(str);
        }
    }

    private ItemFrame resolveItemFrame() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        Entity entity = hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null;
        return entity instanceof ItemFrame ? (ItemFrame) entity : null;
    }

    private void updateBoardMenuCached() {
        queue.removeFirstOrNull();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        timeoutTimer.reset();
        this.handleTownBoard(TownBoardMenuTask.MenuState.CLOSING);
    }

    private void updateBoardMenuActive() {
        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (textAlt != null) {
            textAlt = NebulaRuntime.parseTextSecondary(textAlt);
            if (textAlt != null) {
                textAlt = StringsKt.trim(textAlt).toString();
                if (textAlt != null) {
                    String str = textAlt;
                    CrimsonQuestCategory crimsonQuestCategory = CrimsonQuestCategory.Companion.saveData(str);
                    BlockPos pos = targetPos;
                    if (crimsonQuestCategory != null && pos != null) {
                        this.recordCrimsonQuestCategory(crimsonQuestCategory, pos);
                    }
                    CrimsonFactionQuest crimsonFactionQuest;
                    if (crimsonQuestCategory != null) {
                        Map cacheMap = FactionQuestTracker.INSTANCE.getCacheMap();
                        crimsonFactionQuest = (CrimsonFactionQuest) cacheMap.get(crimsonQuestCategory);
                    } else {
                        crimsonFactionQuest = null;
                    }
                    CrimsonFactionQuest crimsonFactionQuest2 = crimsonFactionQuest;
                    String text = pos != null ? pos.toShortString() : null;
                    NebulaChatLogger.logText("Town Board", "Read '" + str + "' as " + crimsonQuestCategory + " at " + text + ": " + crimsonFactionQuest2);
                    if (crimsonFactionQuest2 == null) {
                        NebulaChatLogger.logText("Town Board", "Nothing to read in '" + str + "'");
                        this.updateBoardMenuCached();
                        return;
                    }
                    if (!(Boolean) boardActionCallbacks.getHandlerCallback().invoke(crimsonFactionQuest2)) {
                        this.updateBoardMenuCached();
                        return;
                    }
                    NebulaChatLogger.logText("Town Board", "Clicking " + crimsonFactionQuest2);
                    SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 22, ClickAction.PRIMARY, null, 4, null);
                    this.handleTownBoard(TownBoardMenuTask.MenuState.PAYING);
                    return;
                }
            }
        }
        this.handleTownBoardAlt("The menu closed before it was read");
    }

    public static final class ItemFrameFilter implements Function1 {

        public static final TownBoardMenuTask.ItemFrameFilter INSTANCE = new TownBoardMenuTask.ItemFrameFilter();

        public final Boolean canFrameFilter(Object obj) {
            return obj instanceof ItemFrame;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canFrameFilter(obj);
        }
    }

    public static final class ActiveItemFrameFilter implements Function1 {

        public static final TownBoardMenuTask.ActiveItemFrameFilter INSTANCE = new TownBoardMenuTask.ActiveItemFrameFilter();

        public final Boolean canFrameFilter(Object obj) {
            return obj instanceof ItemFrame;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canFrameFilter(obj);
        }
    }

    public static enum MenuState {

        FIND,
        AIM,
        OPENING,
        READ,
        PAYING,
        CLOSING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class BoardActionCallbacks {

        public final boolean active;

        public final Function1 handlerCallback;

        public final Runnable callback;

        public final Function1 activeHandlerCallback;


        public BoardActionCallbacks(boolean active2, Function1 handlerCallback2, Runnable callback2, Function1 activeHandlerCallback2) {
            this.active = active2;
            this.handlerCallback = handlerCallback2;
            this.callback = callback2;
            this.activeHandlerCallback = activeHandlerCallback2;
        }

        public final boolean isActive() {
            return this.active;
        }

        public final Function1 getHandlerCallback() {
            return this.handlerCallback;
        }

        public final Runnable getCallback() {
            return this.callback;
        }

        public final Function1 getActiveHandlerCallback() {
            return this.activeHandlerCallback;
        }
    }

    

}
