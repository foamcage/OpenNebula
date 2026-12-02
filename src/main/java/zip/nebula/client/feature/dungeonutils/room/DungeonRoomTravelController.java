package zip.nebula.client.feature.dungeonutils.room;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.dungeonutils.map.DungeonMainPathResolver;
import zip.nebula.client.feature.dungeonutils.route.DungeonNode;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteEditorManager;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteExecutor;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteRecorder;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteStorage;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
import zip.nebula.client.feature.dungeonutils.secret.RoomEtherwarpFeature;
public final class DungeonRoomTravelController {

    public static final DungeonRoomTravelController INSTANCE = new DungeonRoomTravelController();

    public static DungeonRoomTravelController.Phase entry = DungeonRoomTravelController.Phase.IDLE;

    public static DungeonRoomTravelController.VisitedRoomTracker visitedRoomTracker;

    public static boolean active;

    public static Integer count;

    public static Integer secondaryCount;

    public static int altCount;

    public static int fallbackCount;

    public static long timestamp;

    public static final List entriesList = new ArrayList();

    public static boolean secondaryActive;

    public static final Set trackedSet = new LinkedHashSet();

    public final void pruneSecondaryActive(DungeonRoomNameUtil dungeonRoomNameUtil) {
        if (!this.isEntry() && !secondaryActive) {
            trackedSet.remove(DungeonSplitsFeature.INSTANCE.resolveCountAlt(dungeonRoomNameUtil));
        }
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isEntry()) {
            if (this.shouldTravelReady() && this.shouldActive()) {
                this.canHandleEnabled(true);
            } else {
                this.setTimestamp("Room travel is no longer available");
            }
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        if (!screenOpenEvent.isCancelled()) {
            if (screenOpenEvent.getScreen() == DungeonRoomSelectorScreen.INSTANCE) {
                applyWithDefaults(this, null, 1, null);
                RoomEtherwarpFeature.INSTANCE.updateTimestamp();
                secondaryActive = RoomEtherwarpFeature.INSTANCE.isEtherwarpReadySecondary();
                if (secondaryActive) {
                    DungeonRouteExecutor.INSTANCE.updateLatestActive();
                }
            } else if (secondaryActive) {
                entriesList.clear();
                secondaryActive = false;
            }
        }
    }

    public static final boolean canHandleCount(int idx) {
        DungeonRoomNameUtil dungeonRoomNameUtil = DungeonSplitsFeature.INSTANCE.resolveEntry(idx);
        return dungeonRoomNameUtil == null || dungeonRoomNameUtil.getUnknown().startsWith("Unknown") || !DungeonSplitsFeature.INSTANCE.getSkipUncleared() || DungeonSplitsFeature.INSTANCE.resolveGreenAlt(dungeonRoomNameUtil) == DungeonRoomCheckmark.CLEARED;
    }

    public final boolean isSecondaryActive() {
        return secondaryActive || RoomEtherwarpFeature.INSTANCE.isEntry() || this.isEntry() && (entry != DungeonRoomTravelController.Phase.RUNNING || altCount > 0);
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.isEntry()) {
            if (!this.shouldTravelReady() || !this.shouldActive()) {
                this.setTimestamp("A required feature was disabled");
            } else if (this.canHandleEnabled(false)) {
                switch(entry) {
                    case TRAVELLING:
                        if (!RoomEtherwarpFeature.INSTANCE.isEntry()) {
                            this.setTimestamp("Room travel was interrupted");
                        }
                        break;
                    case ARRIVING:
                        DungeonRoomNameUtil dungeonRoomNameUtil;
                        if (count != null) {
                            Integer intVal = count;
                            int idx = intVal.intValue();
                            dungeonRoomNameUtil = DungeonSplitsFeature.INSTANCE.resolveEntry(idx);
                        } else {
                            dungeonRoomNameUtil = null;
                        }
                        DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonRoomNameUtil;
                        if (dungeonRoomNameUtil2 == null || dungeonRoomNameUtil2 != DungeonSplitsFeature.INSTANCE.getEntryAlt() || !DungeonRouteExecutor.INSTANCE.canHandleEntry(dungeonRoomNameUtil2)) {
                            this.setTimestamp("Didn't reach the route's start node");
                            return;
                        }
                        RoomEtherwarpFeature.INSTANCE.updateEntries();
                        entry = DungeonRoomTravelController.Phase.RUNNING;
                        break;
                    case END_DELAY:
                        if (DungeonRouteExecutor.INSTANCE.isActive()) {
                            return;
                        }
                        fallbackCount += -1;
                        if (fallbackCount <= 0) {
                            DungeonRouteExecutor.INSTANCE.updateLatestActive();
                            entry = DungeonRoomTravelController.Phase.ADVANCING;
                        }
                        break;
                    case ADVANCING:
                        if (!DungeonRouteExecutor.INSTANCE.isActive() && MinecraftAccessor.getInstance().gui.screen() == null) {
                            this.updateVisitedRoom();
                        }
                }
            }
        }
    }

    public final boolean isEntry() {
        return entry != DungeonRoomTravelController.Phase.IDLE;
    }

    public static final boolean canHandleCountSecondary(int idx) {
        DungeonRoomNameUtil dungeonRoomNameUtil = DungeonSplitsFeature.INSTANCE.resolveEntry(idx);
        DungeonRoomCheckmark dungeonRoomCheckmark;
        if (dungeonRoomNameUtil != null) {
            DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonRoomNameUtil;
            dungeonRoomCheckmark = DungeonSplitsFeature.INSTANCE.resolveGreenAlt(dungeonRoomNameUtil2);
        } else {
            dungeonRoomCheckmark = null;
        }
        return dungeonRoomCheckmark == DungeonRoomCheckmark.GREEN;
    }

    public static final Unit resolveTimestamp(long longVal, String str) {
        if (timestamp == longVal) {
            INSTANCE.setTimestamp(str);
        }
        return Unit.INSTANCE;
    }

    private boolean canHandleEnabled(boolean flag) {
        DungeonRoomNameUtil entryAlt = DungeonSplitsFeature.INSTANCE.getEntryAlt();
        if (entryAlt == null) {
            if (flag) {
                altCount++;
                if (altCount > 10) {
                    this.setTimestamp("You left the mapped dungeon rooms");
                }
            }
            return false;
        } else {
            altCount = 0;
            DungeonRoomNameUtil dungeonRoomNameUtil;
            if (secondaryCount != null) {
                Integer intVal = secondaryCount;
                int idx = intVal.intValue();
                dungeonRoomNameUtil = DungeonSplitsFeature.INSTANCE.resolveEntry(idx);
            } else {
                dungeonRoomNameUtil = null;
            }
            DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonRoomNameUtil;
            if (entryAlt != dungeonRoomNameUtil2) {
                boolean matched = entry == DungeonRoomTravelController.Phase.TRAVELLING || entry == DungeonRoomTravelController.Phase.ARRIVING;
                if (!matched || !RoomEtherwarpFeature.INSTANCE.isEntries()) {
                    this.setTimestamp("You entered a room the queue didn't expect");
                    return false;
                }
                secondaryCount = DungeonSplitsFeature.INSTANCE.resolveCountAlt(entryAlt);
            }
            return true;
        }
    }

    public final Integer resolveSecondaryActive(DungeonRoomNameUtil dungeonRoomNameUtil) {
        Integer intVal = null;
        List list;
        if (secondaryActive) {
            list = entriesList;
        } else {
            list = visitedRoomTracker != null ? visitedRoomTracker.getItems() : null;
            if (list == null) {
                list = CollectionsKt.emptyList();
            }
        }
        List list2 = list;
        int idx = 0;
        int index = 0;
        Iterator it = list2.iterator();
        intVal = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            int index2 = ((Number) obj).intValue();
            if (DungeonSplitsFeature.INSTANCE.resolveEntry(index2) == dungeonRoomNameUtil) {
                intVal = index;
                break;
            }
            index++;
        }
        Integer intVal2 = intVal;
        idx = intVal2.intValue();
        return idx >= 0 ? intVal2 + 1 : null;
    }

    private String resolveText(DungeonRoomNameUtil dungeonRoomNameUtil) {
        List list = (List) DungeonRouteStorage.INSTANCE.getSecondaryEntriesMap().get(dungeonRoomNameUtil.getUnknown());
        if (list == null) {
            list = CollectionsKt.emptyList();
        }
        List list2 = list;
        String str;
        if (list2.isEmpty()) {
            str = "'" + dungeonRoomNameUtil.getUnknown() + "' has no saved route. Create or load one before queueing it.";
        } else {
            Iterable iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = true;
            } else {
                Iterator it = iterable.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    DungeonNode dungeonNode = (DungeonNode) obj;
                    if (dungeonNode.isStart()) {
                        matched = false;
                        break;
                    }
                }
            }
            if (matched) {
                str = "The route for '" + dungeonRoomNameUtil.getUnknown() + "' has no start node. Set one with /ndr start true.";
            } else {
                iterable = list2;
                boolean matched2;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched2 = true;
                } else {
                    Iterator it2 = iterable.iterator();
                    matched2 = true;
                    while (it2.hasNext()) {
                        Object item = it2.next();
                        DungeonNode dungeonNode2 = (DungeonNode) item;
                        if (dungeonNode2.isEnd()) {
                            matched2 = false;
                            break;
                        }
                    }
                }
                str = matched2 ? "The route for '" + dungeonRoomNameUtil.getUnknown() + "' has no end node. Set one with /ndr end true." : null;
            }
        }
        return str;
    }

    public static final Unit resolveTimestamp(long longVal) {
        if (timestamp == longVal && entry == DungeonRoomTravelController.Phase.TRAVELLING) {
            entry = DungeonRoomTravelController.Phase.ARRIVING;
        }
        return Unit.INSTANCE;
    }

    public final void setTimestamp(String str) {
        ScreenTitleManager.INSTANCE.removeTitle(this);
        boolean isEntry = this.isEntry();
        long val = timestamp;
        timestamp = val + 1L;
        entry = DungeonRoomTravelController.Phase.IDLE;
        visitedRoomTracker = null;
        count = null;
        secondaryCount = null;
        fallbackCount = 0;
        altCount = 0;
        entriesList.clear();
        secondaryActive = false;
        if (isEntry) {
            RoomEtherwarpFeature.INSTANCE.updateTimestamp();
            DungeonRouteExecutor.INSTANCE.updateLatestActive();
            DungeonRouteExecutor.INSTANCE.setActive(true);
            if (str != null) {
                NebulaChatLogger.processTextSecondary("Room Queue", str);
            }
        }
    }

    public final boolean canHandleDungeonNode(DungeonNode dungeonNode) {
        String str = null;
        boolean flag = false;
        if (dungeonNode.isEnd() && this.shouldTravelReady()) {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(dungeonNode.getPos());
            if (dungeonRoom != null) {
                DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                if (unknown != null) {
                    DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
                    int idx = DungeonSplitsFeature.INSTANCE.resolveCountAlt(dungeonRoomNameUtil);
                    if (this.isEntry()) {
                        if (entry != DungeonRoomTravelController.Phase.RUNNING) {
                            return false;
                        }
                        DungeonRoomNameUtil dungeonRoomNameUtil2;
                        if (count != null) {
                            Integer intVal = count;
                            int index = intVal.intValue();
                            dungeonRoomNameUtil2 = DungeonSplitsFeature.INSTANCE.resolveEntry(index);
                        } else {
                            dungeonRoomNameUtil2 = null;
                        }
                        if (dungeonRoomNameUtil2 != dungeonRoomNameUtil) {
                            return false;
                        }
                        if (DungeonSplitsFeature.INSTANCE.getEntryAlt() != dungeonRoomNameUtil) {
                            this.setTimestamp("The route left its queued room");
                            return true;
                        }
                        if (visitedRoomTracker != null) {
                            visitedRoomTracker.recordItems(count);
                        }
                    } else {
                        if (secondaryActive || !DungeonSplitsFeature.INSTANCE.getEnabled() || !DungeonSplitsFeature.INSTANCE.getAutoRoutes() || trackedSet.contains(idx) || !DungeonSplitsFeature.INSTANCE.canHandleEntry(dungeonRoomNameUtil) || DungeonSplitsFeature.INSTANCE.getEntryAlt() != dungeonRoomNameUtil) {
                            return false;
                        }
                        DungeonSplitsFeature.INSTANCE.updateDungeonSplits();
                        DungeonMainPathResolver.Split entry2 = DungeonSplitsFeature.INSTANCE.getEntry();
                        if (entry2 == null) {
                            label201: {
                                DungeonMainPathResolver dungeonMainPath = DungeonSplitsFeature.INSTANCE.getDungeonMainPath();
                                if (dungeonMainPath != null) {
                                    str = dungeonMainPath.getText();
                                    if (str != null) {
                                        break label201;
                                    }
                                }
                                String text = "The main path near this room is not fully identified yet";
                                Set set = dungeonMainPath != null ? dungeonMainPath.getOrderedSet() : null;
                                if (set == null) {
                                    set = SetsKt.emptySet();
                                }
                                str = !set.contains(idx) ? text : null;
                            }
                            String text2 = str;
                            if (text2 != null) {
                                NebulaChatLogger.processText("Dungeon Splits", text2);
                            }
                            return false;
                        }
                        Iterable orderedRooms = entry2.getOrderedRooms();
                        Collection list = new ArrayList();
                        for (Object item : orderedRooms) {
                            int index2 = ((Number) item).intValue();
                            DungeonRoomNameUtil dungeonRoomNameUtil3 = DungeonSplitsFeature.INSTANCE.resolveEntry(index2);
                            if (dungeonRoomNameUtil3 == null || (dungeonRoomNameUtil3.getRoom().getData().getType() == DungeonRoomCategory.NORMAL || dungeonRoomNameUtil3.getRoom().getData().getType() == DungeonRoomCategory.RARE) && (dungeonRoomNameUtil3.getUnknown().startsWith("Unknown") || DungeonSplitsFeature.INSTANCE.canHandleEntry(dungeonRoomNameUtil3))) {
                                list.add(item);
                            }
                        }
                        orderedRooms = (List) list;
                        list = new ArrayList();
                        for (Object item2 : orderedRooms) {
                            label139: {
                                int index3 = ((Number) item2).intValue();
                                if (index3 != idx) {
                                    DungeonRoomNameUtil dungeonRoomNameUtil4 = DungeonSplitsFeature.INSTANCE.resolveEntry(index3);
                                    DungeonRoomCheckmark dungeonRoomCheckmark;
                                    if (dungeonRoomNameUtil4 != null) {
                                        DungeonRoomNameUtil dungeonRoomNameUtil5 = dungeonRoomNameUtil4;
                                        dungeonRoomCheckmark = DungeonSplitsFeature.INSTANCE.resolveGreenAlt(dungeonRoomNameUtil5);
                                    } else {
                                        dungeonRoomCheckmark = null;
                                    }
                                    if (dungeonRoomCheckmark != DungeonRoomCheckmark.GREEN) {
                                        flag = true;
                                        break label139;
                                    }
                                }
                                flag = false;
                            }
                            if (flag) {
                                list.add(item2);
                            }
                        }
                        List list2 = (List) list;
                        visitedRoomTracker = new DungeonRoomTravelController.VisitedRoomTracker(list2);
                        active = true;
                        secondaryCount = idx;
                        int index4 = ((int)(timestamp++));
                    }
                    trackedSet.add(idx);
                    entry = DungeonRoomTravelController.Phase.END_DELAY;
                    fallbackCount = RangesKt.coerceAtLeast(RoutesFeature.INSTANCE.getActionDelay().intValue() + dungeonNode.getNextDelay(), 0) + 1;
                    return true;
                }
            }
            return false;
        } else {
            return false;
        }
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        applyWithDefaults(this, null, 1, null);
        trackedSet.clear();
    }

    @Subscribe
    public final void onRender2DEvent(Render2DEvent render2DEvent) {
        if (visitedRoomTracker == null) {
            ScreenTitleManager.INSTANCE.removeTitle(this);
        } else {
            DungeonRoomTravelController.VisitedRoomTracker visitedRoomTracker2 = visitedRoomTracker;
            if (this.isEntry() && visitedRoomTracker2.getItemsAlt() != 0 && DungeonBossPhaseTracker.INSTANCE.isActive() && RoomEtherwarpFeature.INSTANCE.getShowQueueProgress()) {
                String str = DungeonRouteExecutor.INSTANCE.isActive() ? " (paused)" : "";
                int itemsAlt = visitedRoomTracker2.getItemsAlt();
                int orderedSet = visitedRoomTracker2.getOrderedSet();
                ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, this, "Room queue: " + orderedSet + "/" + itemsAlt + str, ScreenTitleManager.TitlePosition.ABOVE, null, 0.0F, Color.WHITE.getRGB(), false, null, 216, null);
            } else {
                ScreenTitleManager.INSTANCE.removeTitle(this);
            }
        }
    }

    public final void updateSecondaryActive(DungeonRoomNameUtil dungeonRoomNameUtil, boolean flag) {
        if (secondaryActive && RoomEtherwarpFeature.INSTANCE.isEtherwarpReadySecondary()) {
            List list = entriesList;
            int idx = 0;
            int index = 0;
            Iterator it = list.iterator();
            int index2;
            index2 = -1;
            while (it.hasNext()) {
                Object obj = it.next();
                int index3 = ((Number) obj).intValue();
                if (DungeonSplitsFeature.INSTANCE.resolveEntry(index3) == dungeonRoomNameUtil) {
                    index2 = index;
                    break;
                }
                index++;
            }
            int index4 = index2;
            if (!flag) {
                if (index4 >= 0) {
                    entriesList.remove(index4);
                }
            } else if (index4 >= 0) {
                if (!this.shouldTravelReady()) {
                    NebulaChatLogger.processTextSecondary("Room Queue", "Needs Routes and Target Start Nodes enabled and route edit mode off during dungeon clear");
                } else {
                    list = CollectionsKt.toList(entriesList);
                    entriesList.clear();
                    secondaryActive = false;
                    visitedRoomTracker = new DungeonRoomTravelController.VisitedRoomTracker(list);
                    active = false;
                    DungeonRoomNameUtil entryAlt = DungeonSplitsFeature.INSTANCE.getEntryAlt();
                    Integer intVal;
                    if (entryAlt != null) {
                        DungeonRoomNameUtil dungeonRoomNameUtil2 = entryAlt;
                        intVal = DungeonSplitsFeature.INSTANCE.resolveCountAlt(dungeonRoomNameUtil2);
                    } else {
                        intVal = null;
                    }
                    secondaryCount = intVal;
                    entry = DungeonRoomTravelController.Phase.ADVANCING;
                    idx = ((int)(timestamp++));
                    DungeonRouteExecutor.INSTANCE.updateLatestActive();
                    DungeonRouteExecutor.INSTANCE.setActive(false);
                    NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
                }
            } else if (!DungeonSplitsFeature.INSTANCE.canHandleEntry(dungeonRoomNameUtil)) {
                NebulaChatLogger.processTextSecondary("Room Queue", "Only known rooms with secrets can be queued");
            } else if (DungeonSplitsFeature.INSTANCE.resolveGreenAlt(dungeonRoomNameUtil) == DungeonRoomCheckmark.GREEN) {
                NebulaChatLogger.processText("Room Queue", "'" + dungeonRoomNameUtil.getUnknown() + "' is already complete");
            } else {
                String str = this.resolveText(dungeonRoomNameUtil);
                if (str != null) {
                    NebulaChatLogger.processTextSecondary("Room Queue", str);
                } else {
                    entriesList.add(DungeonSplitsFeature.INSTANCE.resolveCountAlt(dungeonRoomNameUtil));
                }
            }
        }
    }

    private boolean shouldTravelReady() {
        return RoomEtherwarpFeature.INSTANCE.isEtherwarpReady() && RoutesFeature.INSTANCE.getEnabled() && RoomEtherwarpFeature.INSTANCE.getTargetStartNodes() && !DungeonRouteEditorManager.INSTANCE.isActive() && !DungeonRouteEditorManager.INSTANCE.isSecondaryActiveAlt() && !DungeonRouteEditorManager.INSTANCE.isAltActive() && !DungeonRouteRecorder.INSTANCE.isEntry();
    }

    private void updateVisitedRoom() {
        if (visitedRoomTracker != null) {
            DungeonRoomTravelController.VisitedRoomTracker visitedRoomTracker2 = visitedRoomTracker;
            Integer intVal = (Integer) visitedRoomTracker2.resolveItems(((kotlin.jvm.functions.Function1) number -> DungeonRoomTravelController.canHandleCountSecondary(KotlinReflectBridge.unboxInt(number))), ((kotlin.jvm.functions.Function1) number -> DungeonRoomTravelController.canHandleCount(KotlinReflectBridge.unboxInt(number))));
            if (intVal == null) {
                int count2 = visitedRoomTracker2.getItemsSecondary().size();
                String text = count2 == 0 ? "Room queue finished" : "Stopped: " + count2 + " uncleared room(s) remain";
                applyWithDefaults(this, null, 1, null);
                NebulaChatLogger.processText("Room Queue", text);
            } else {
                DungeonRoomNameUtil dungeonRoomNameUtil = DungeonSplitsFeature.INSTANCE.resolveEntry(intVal);
                if (dungeonRoomNameUtil != null && DungeonSplitsFeature.INSTANCE.canHandleEntry(dungeonRoomNameUtil)) {
                    String text2 = this.resolveText(dungeonRoomNameUtil);
                    if (text2 != null) {
                        INSTANCE.setTimestamp(text2);
                    } else if (dungeonRoomNameUtil.getRoomTransform() == null) {
                        this.setTimestamp("'" + dungeonRoomNameUtil.getUnknown() + "' is not fully loaded or its rotation is unknown");
                    } else {
                        count = intVal;
                        entry = DungeonRoomTravelController.Phase.TRAVELLING;
                        long val = timestamp;
                        DungeonRouteExecutor.INSTANCE.updateLatestActive();
                        RoomEtherwarpFeature.INSTANCE.updateEntry(dungeonRoomNameUtil, ((kotlin.jvm.functions.Function0) () -> DungeonRoomTravelController.resolveTimestamp(val)), ((kotlin.jvm.functions.Function1) str -> DungeonRoomTravelController.resolveTimestamp(val, (java.lang.String) str)));
                    }
                } else {
                    this.setTimestamp("A queued room is unknown or has no secrets");
                }
            }
        }
    }

    public static void applyWithDefaults(DungeonRoomTravelController dungeonRoomTravelController, String str, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = null;
        }
        dungeonRoomTravelController.setTimestamp(str);
    }

    private boolean shouldActive() {
        return active ? DungeonSplitsFeature.INSTANCE.getEnabled() && DungeonSplitsFeature.INSTANCE.getAutoRoutes() : RoomEtherwarpFeature.INSTANCE.getRoomsQueue();
    }

    

    public static enum Phase {

        IDLE,
        ADVANCING,
        TRAVELLING,
        ARRIVING,
        RUNNING,
        END_DELAY;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

   public final static class VisitedRoomTracker {
      public final List items;
      public final LinkedHashSet orderedSet;

      public VisitedRoomTracker(List list) {
         this.items = CollectionsKt.distinct(list);
         this.orderedSet = new LinkedHashSet();
      }

      public final List getItems() {
         return this.items;
      }

      public final int getItemsAlt() {
         return this.items.size();
      }

      public final int getOrderedSet() {
         return RangesKt.coerceAtMost(this.orderedSet.size() + 1, this.getItemsAlt());
      }

      public final void recordItems(Object obj) {
         if (this.items.contains(obj)) {
            this.orderedSet.add(obj);
         }
      }

      public final Object resolveItems(Function1 callback, Function1 callback2) {
         Iterable items2 = this.items;
         Collection list = new ArrayList();

         for (Object item : items2) {
            if (!this.orderedSet.contains(item) && (Boolean)callback.invoke(item)) {
               list.add(item);
            }
         }

         items2 = (List)list;
         LinkedHashSet orderedSet2 = this.orderedSet;

         for (Object item2 : items2) {
            orderedSet2.add(item2);
         }

         items2 = this.items;
         Iterator it = items2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item3 = it.next();
            if (!this.orderedSet.contains(item3) && (Boolean)callback2.invoke(item3)) {
               obj = item3;
               break;
            }
         }

         return obj;
      }

      public final List getItemsSecondary() {
         Iterable items2 = this.items;
         Collection list = new ArrayList();

         for (Object item : items2) {
            if (!this.orderedSet.contains(item)) {
               list.add(item);
            }
         }

         return (List)list;
      }
   }
}
