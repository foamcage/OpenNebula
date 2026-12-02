package zip.nebula.client.feature.dungeonutils.room;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.dungeonutils.map.DungeonMainPathResolver;
import zip.nebula.client.feature.dungeonutils.route.DungeonNode;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteEditorManager;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteExecutor;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteRecorder;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteStorage;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
import zip.nebula.client.feature.dungeonutils.secret.RoomEtherwarpFeature;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DungeonRoomTravelController {
    public static final DungeonRoomTravelController INSTANCE = new DungeonRoomTravelController();

    public static Phase entry = Phase.IDLE;
    public static VisitedRoomTracker visitedRoomTracker;
    public static boolean active;
    public static Integer count;
    public static Integer secondaryCount;
    public static int altCount;
    public static int fallbackCount;
    public static long timestamp;
    public static final List<Integer> entriesList = new ArrayList<>();
    public static boolean secondaryActive;
    public static final Set<Integer> trackedSet = new LinkedHashSet<>();

    private static final int MAX_OUTSIDE_ROOM_TICKS = 10;

    private DungeonRoomTravelController() {
    }

    public final void pruneSecondaryActive(DungeonRoomNameUtil roomInfo) {
        if (!this.isEntry() && !secondaryActive) {
            trackedSet.remove(DungeonSplitsFeature.INSTANCE.resolveCountAlt(roomInfo));
        }
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onStart(ClientTickEvent.Start event) {
        if (!this.isEntry()) {
            return;
        }
        if (this.areDependenciesReady() && this.isModeSettingEnabled()) {
            this.validateCurrentRoomLocation(true);
        } else {
            this.setTimestamp("Room travel is no longer available");
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onScreenOpenEvent(ScreenOpenEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (event.getScreen() == DungeonRoomSelectorScreen.INSTANCE) {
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

    public static final boolean canHandleCount(int roomIdx) {
        DungeonRoomNameUtil roomInfo = DungeonSplitsFeature.INSTANCE.resolveEntry(roomIdx);
        return roomInfo == null
            || roomInfo.getUnknown().startsWith("Unknown")
            || !DungeonSplitsFeature.INSTANCE.getSkipUncleared()
            || DungeonSplitsFeature.INSTANCE.resolveGreenAlt(roomInfo) == DungeonRoomCheckmark.CLEARED;
    }

    public final boolean isSecondaryActive() {
        return secondaryActive
            || RoomEtherwarpFeature.INSTANCE.isEntry()
            || (this.isEntry() && (entry != Phase.RUNNING || altCount > 0));
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onPre(HandleKeybindsEvent.Pre event) {
        if (!this.isEntry()) {
            return;
        }
        if (!this.areDependenciesReady() || !this.isModeSettingEnabled()) {
            this.setTimestamp("A required feature was disabled");
            return;
        }
        if (!this.validateCurrentRoomLocation(false)) {
            return;
        }
        switch (entry) {
            case TRAVELLING -> {
                if (!RoomEtherwarpFeature.INSTANCE.isEntry()) {
                    this.setTimestamp("Room travel was interrupted");
                }
            }
            case ARRIVING -> this.handleArrivingPhase();
            case END_DELAY -> this.handleEndDelayPhase();
            case ADVANCING -> {
                if (!DungeonRouteExecutor.INSTANCE.isActive() && MinecraftAccessor.getInstance().gui.screen() == null) {
                    this.advanceToNextQueuedRoom();
                }
            }
            default -> {
            }
        }
    }

    private void handleArrivingPhase() {
        DungeonRoomNameUtil targetRoom = count != null ? DungeonSplitsFeature.INSTANCE.resolveEntry(count) : null;
        if (targetRoom == null
            || targetRoom != DungeonSplitsFeature.INSTANCE.getEntryAlt()
            || !DungeonRouteExecutor.INSTANCE.canHandleEntry(targetRoom)) {
            this.setTimestamp("Didn't reach the route's start node");
            return;
        }
        RoomEtherwarpFeature.INSTANCE.updateEntries();
        entry = Phase.RUNNING;
    }

    private void handleEndDelayPhase() {
        if (DungeonRouteExecutor.INSTANCE.isActive()) {
            return;
        }
        fallbackCount--;
        if (fallbackCount <= 0) {
            DungeonRouteExecutor.INSTANCE.updateLatestActive();
            entry = Phase.ADVANCING;
        }
    }

    public final boolean isEntry() {
        return entry != Phase.IDLE;
    }

    public static final boolean canHandleCountSecondary(int roomIdx) {
        DungeonRoomNameUtil roomInfo = DungeonSplitsFeature.INSTANCE.resolveEntry(roomIdx);
        DungeonRoomCheckmark checkmark = roomInfo != null ? DungeonSplitsFeature.INSTANCE.resolveGreenAlt(roomInfo) : null;
        return checkmark == DungeonRoomCheckmark.GREEN;
    }

    public static final Unit resolveTimestamp(long expectedStamp, String errorMessage) {
        if (timestamp == expectedStamp) {
            INSTANCE.setTimestamp(errorMessage);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTimestamp(long expectedStamp) {
        if (timestamp == expectedStamp && entry == Phase.TRAVELLING) {
            entry = Phase.ARRIVING;
        }
        return Unit.INSTANCE;
    }

    private boolean validateCurrentRoomLocation(boolean countOutsideTick) {
        DungeonRoomNameUtil currentRoom = DungeonSplitsFeature.INSTANCE.getEntryAlt();
        if (currentRoom == null) {
            if (countOutsideTick) {
                altCount++;
                if (altCount > MAX_OUTSIDE_ROOM_TICKS) {
                    this.setTimestamp("You left the mapped dungeon rooms");
                }
            }
            return false;
        }
        altCount = 0;
        DungeonRoomNameUtil expectedRoom = secondaryCount != null ? DungeonSplitsFeature.INSTANCE.resolveEntry(secondaryCount) : null;
        if (currentRoom != expectedRoom) {
            boolean inTransit = entry == Phase.TRAVELLING || entry == Phase.ARRIVING;
            if (!inTransit || !RoomEtherwarpFeature.INSTANCE.isEntries()) {
                this.setTimestamp("You entered a room the queue didn't expect");
                return false;
            }
            secondaryCount = DungeonSplitsFeature.INSTANCE.resolveCountAlt(currentRoom);
        }
        return true;
    }

    public final Integer resolveSecondaryActive(DungeonRoomNameUtil roomInfo) {
        List<?> roomIndices = this.resolveActiveQueueIndices();
        for (int i = 0; i < roomIndices.size(); i++) {
            int roomIdx = ((Number) roomIndices.get(i)).intValue();
            if (DungeonSplitsFeature.INSTANCE.resolveEntry(roomIdx) == roomInfo) {
                return i + 1;
            }
        }
        return null;
    }

    private List<?> resolveActiveQueueIndices() {
        if (secondaryActive) {
            return entriesList;
        }
        if (visitedRoomTracker != null) {
            return visitedRoomTracker.getItems();
        }
        return CollectionsKt.emptyList();
    }

    private String validateRoomRoute(DungeonRoomNameUtil roomInfo) {
        String roomName = roomInfo.getUnknown();
        List<?> nodes = (List<?>) DungeonRouteStorage.INSTANCE.getSecondaryEntriesMap().get(roomName);
        if (nodes == null || nodes.isEmpty()) {
            return "'" + roomName + "' has no saved route. Create or load one before queueing it.";
        }
        boolean hasStart = false;
        boolean hasEnd = false;
        for (Object item : nodes) {
            DungeonNode node = (DungeonNode) item;
            if (node.isStart()) {
                hasStart = true;
            }
            if (node.isEnd()) {
                hasEnd = true;
            }
        }
        if (!hasStart) {
            return "The route for '" + roomName + "' has no start node. Set one with /ndr start true.";
        }
        if (!hasEnd) {
            return "The route for '" + roomName + "' has no end node. Set one with /ndr end true.";
        }
        return null;
    }

    public final void setTimestamp(String stopMessage) {
        ScreenTitleManager.INSTANCE.removeTitle(this);
        boolean wasRunning = this.isEntry();
        timestamp++;
        entry = Phase.IDLE;
        visitedRoomTracker = null;
        count = null;
        secondaryCount = null;
        fallbackCount = 0;
        altCount = 0;
        entriesList.clear();
        secondaryActive = false;
        if (wasRunning) {
            RoomEtherwarpFeature.INSTANCE.updateTimestamp();
            DungeonRouteExecutor.INSTANCE.updateLatestActive();
            DungeonRouteExecutor.INSTANCE.setActive(true);
            if (stopMessage != null) {
                NebulaChatLogger.processTextSecondary("Room Queue", stopMessage);
            }
        }
    }

    public final boolean canHandleDungeonNode(DungeonNode node) {
        if (!node.isEnd() || !this.areDependenciesReady()) {
            return false;
        }
        DungeonRoom room = DungeonRoomCatalog.INSTANCE.resolveEntry(node.getPos());
        DungeonRoomNameUtil roomInfo = room != null ? room.getUnknown() : null;
        if (roomInfo == null) {
            return false;
        }
        int roomIdx = DungeonSplitsFeature.INSTANCE.resolveCountAlt(roomInfo);
        if (this.isEntry()) {
            return this.handleEndNodeWhileRunning(node, roomInfo, roomIdx);
        }
        return this.tryStartAutoSplitsQueue(node, roomInfo, roomIdx);
    }

    private boolean handleEndNodeWhileRunning(DungeonNode node, DungeonRoomNameUtil roomInfo, int roomIdx) {
        if (entry != Phase.RUNNING) {
            return false;
        }
        DungeonRoomNameUtil queuedRoom = count != null ? DungeonSplitsFeature.INSTANCE.resolveEntry(count) : null;
        if (queuedRoom != roomInfo) {
            return false;
        }
        if (DungeonSplitsFeature.INSTANCE.getEntryAlt() != roomInfo) {
            this.setTimestamp("The route left its queued room");
            return true;
        }
        if (visitedRoomTracker != null) {
            visitedRoomTracker.recordItems(count);
        }
        this.transitionToEndDelay(node, roomIdx);
        return true;
    }

    private boolean tryStartAutoSplitsQueue(DungeonNode node, DungeonRoomNameUtil roomInfo, int roomIdx) {
        if (secondaryActive
            || !DungeonSplitsFeature.INSTANCE.getEnabled()
            || !DungeonSplitsFeature.INSTANCE.getAutoRoutes()
            || trackedSet.contains(roomIdx)
            || !DungeonSplitsFeature.INSTANCE.canHandleEntry(roomInfo)
            || DungeonSplitsFeature.INSTANCE.getEntryAlt() != roomInfo) {
            return false;
        }
        DungeonSplitsFeature.INSTANCE.updateDungeonSplits();
        DungeonMainPathResolver.Split split = DungeonSplitsFeature.INSTANCE.getEntry();
        if (split == null) {
            this.reportUnresolvedMainPath(roomIdx);
            return false;
        }
        List<Integer> queueRooms = this.collectRemainingSplitRooms(split, roomIdx);
        visitedRoomTracker = new VisitedRoomTracker(queueRooms);
        active = true;
        secondaryCount = roomIdx;
        timestamp++;
        this.transitionToEndDelay(node, roomIdx);
        return true;
    }

    private void reportUnresolvedMainPath(int roomIdx) {
        DungeonMainPathResolver mainPath = DungeonSplitsFeature.INSTANCE.getDungeonMainPath();
        String message = mainPath != null ? mainPath.getText() : null;
        if (message == null) {
            Set<?> orderedSet = mainPath != null ? mainPath.getOrderedSet() : null;
            if (orderedSet == null) {
                orderedSet = SetsKt.emptySet();
            }
            if (!orderedSet.contains(roomIdx)) {
                message = "The main path near this room is not fully identified yet";
            }
        }
        if (message != null) {
            NebulaChatLogger.processText("Dungeon Splits", message);
        }
    }

    private List<Integer> collectRemainingSplitRooms(DungeonMainPathResolver.Split split, int completedRoomIdx) {
        List<Integer> result = new ArrayList<>();
        for (Object item : split.getOrderedRooms()) {
            int candidateIdx = ((Number) item).intValue();
            if (candidateIdx == completedRoomIdx) {
                continue;
            }
            DungeonRoomNameUtil candidateInfo = DungeonSplitsFeature.INSTANCE.resolveEntry(candidateIdx);
            if (!isEligibleSplitRoom(candidateInfo)) {
                continue;
            }
            DungeonRoomCheckmark checkmark = candidateInfo != null
                ? DungeonSplitsFeature.INSTANCE.resolveGreenAlt(candidateInfo)
                : null;
            if (checkmark != DungeonRoomCheckmark.GREEN) {
                result.add(candidateIdx);
            }
        }
        return result;
    }

    private static boolean isEligibleSplitRoom(DungeonRoomNameUtil candidateInfo) {
        if (candidateInfo == null) {
            return true;
        }
        DungeonRoomCategory type = candidateInfo.getRoom().getData().getType();
        if (type != DungeonRoomCategory.NORMAL && type != DungeonRoomCategory.RARE) {
            return false;
        }
        return candidateInfo.getUnknown().startsWith("Unknown") || DungeonSplitsFeature.INSTANCE.canHandleEntry(candidateInfo);
    }

    private void transitionToEndDelay(DungeonNode node, int roomIdx) {
        trackedSet.add(roomIdx);
        entry = Phase.END_DELAY;
        fallbackCount = RangesKt.coerceAtLeast(RoutesFeature.INSTANCE.getActionDelay().intValue() + node.getNextDelay(), 0) + 1;
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        applyWithDefaults(this, null, 1, null);
        trackedSet.clear();
    }

    @Subscribe
    public final void onRender2DEvent(Render2DEvent event) {
        VisitedRoomTracker tracker = visitedRoomTracker;
        if (tracker == null
            || !this.isEntry()
            || tracker.getItemsAlt() == 0
            || !DungeonBossPhaseTracker.INSTANCE.isActive()
            || !RoomEtherwarpFeature.INSTANCE.getShowQueueProgress()) {
            ScreenTitleManager.INSTANCE.removeTitle(this);
            return;
        }
        String suffix = DungeonRouteExecutor.INSTANCE.isActive() ? " (paused)" : "";
        String title = "Room queue: " + tracker.getOrderedSet() + "/" + tracker.getItemsAlt() + suffix;
        ScreenTitleManager.showTitleDefault(
            ScreenTitleManager.INSTANCE,
            this,
            title,
            ScreenTitleManager.TitlePosition.ABOVE,
            null,
            0.0F,
            Color.WHITE.getRGB(),
            false,
            null,
            216,
            null
        );
    }

    public final void updateSecondaryActive(DungeonRoomNameUtil roomInfo, boolean leftClick) {
        if (!secondaryActive || !RoomEtherwarpFeature.INSTANCE.isEtherwarpReadySecondary()) {
            return;
        }
        int existingIndex = findQueuedRoomIndex(roomInfo);
        if (!leftClick) {
            if (existingIndex >= 0) {
                entriesList.remove(existingIndex);
            }
            return;
        }
        if (existingIndex >= 0) {
            this.launchManualRoomQueue();
            return;
        }
        this.tryAppendRoomToSelection(roomInfo);
    }

    private static int findQueuedRoomIndex(DungeonRoomNameUtil roomInfo) {
        for (int i = 0; i < entriesList.size(); i++) {
            if (DungeonSplitsFeature.INSTANCE.resolveEntry(entriesList.get(i)) == roomInfo) {
                return i;
            }
        }
        return -1;
    }

    private void launchManualRoomQueue() {
        if (!this.areDependenciesReady()) {
            NebulaChatLogger.processTextSecondary(
                "Room Queue", "Needs Routes and Target Start Nodes enabled and route edit mode off during dungeon clear"
            );
            return;
        }
        List<Integer> snapshot = CollectionsKt.toList(entriesList);
        entriesList.clear();
        secondaryActive = false;
        visitedRoomTracker = new VisitedRoomTracker(snapshot);
        active = false;
        DungeonRoomNameUtil currentRoom = DungeonSplitsFeature.INSTANCE.getEntryAlt();
        secondaryCount = currentRoom != null ? DungeonSplitsFeature.INSTANCE.resolveCountAlt(currentRoom) : null;
        entry = Phase.ADVANCING;
        timestamp++;
        DungeonRouteExecutor.INSTANCE.updateLatestActive();
        DungeonRouteExecutor.INSTANCE.setActive(false);
        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
    }

    private void tryAppendRoomToSelection(DungeonRoomNameUtil roomInfo) {
        if (!DungeonSplitsFeature.INSTANCE.canHandleEntry(roomInfo)) {
            NebulaChatLogger.processTextSecondary("Room Queue", "Only known rooms with secrets can be queued");
            return;
        }
        if (DungeonSplitsFeature.INSTANCE.resolveGreenAlt(roomInfo) == DungeonRoomCheckmark.GREEN) {
            NebulaChatLogger.processText("Room Queue", "'" + roomInfo.getUnknown() + "' is already complete");
            return;
        }
        String routeError = this.validateRoomRoute(roomInfo);
        if (routeError != null) {
            NebulaChatLogger.processTextSecondary("Room Queue", routeError);
        } else {
            entriesList.add(DungeonSplitsFeature.INSTANCE.resolveCountAlt(roomInfo));
        }
    }

    private boolean areDependenciesReady() {
        return RoomEtherwarpFeature.INSTANCE.isEtherwarpReady()
            && RoutesFeature.INSTANCE.getEnabled()
            && RoomEtherwarpFeature.INSTANCE.getTargetStartNodes()
            && !DungeonRouteEditorManager.INSTANCE.isActive()
            && !DungeonRouteEditorManager.INSTANCE.isSecondaryActiveAlt()
            && !DungeonRouteEditorManager.INSTANCE.isAltActive()
            && !DungeonRouteRecorder.INSTANCE.isEntry();
    }

    private void advanceToNextQueuedRoom() {
        VisitedRoomTracker tracker = visitedRoomTracker;
        if (tracker == null) {
            return;
        }
        Integer nextRoomIdx = (Integer) tracker.resolveItems(
            n -> canHandleCountSecondary(KotlinReflectBridge.unboxInt(n)),
            n -> canHandleCount(KotlinReflectBridge.unboxInt(n))
        );
        if (nextRoomIdx == null) {
            int remaining = tracker.getItemsSecondary().size();
            String summary = remaining == 0
                ? "Room queue finished"
                : "Stopped: " + remaining + " uncleared room(s) remain";
            applyWithDefaults(this, null, 1, null);
            NebulaChatLogger.processText("Room Queue", summary);
            return;
        }
        DungeonRoomNameUtil nextRoom = DungeonSplitsFeature.INSTANCE.resolveEntry(nextRoomIdx);
        if (nextRoom == null || !DungeonSplitsFeature.INSTANCE.canHandleEntry(nextRoom)) {
            this.setTimestamp("A queued room is unknown or has no secrets");
            return;
        }
        String routeError = this.validateRoomRoute(nextRoom);
        if (routeError != null) {
            this.setTimestamp(routeError);
            return;
        }
        if (nextRoom.getRoomTransform() == null) {
            this.setTimestamp("'" + nextRoom.getUnknown() + "' is not fully loaded or its rotation is unknown");
            return;
        }
        count = nextRoomIdx;
        entry = Phase.TRAVELLING;
        long currentStamp = timestamp;
        DungeonRouteExecutor.INSTANCE.updateLatestActive();
        RoomEtherwarpFeature.INSTANCE.updateEntry(
            nextRoom,
            () -> resolveTimestamp(currentStamp),
            err -> resolveTimestamp(currentStamp, (String) err)
        );
    }

    public static void applyWithDefaults(DungeonRoomTravelController controller, String message, int mask, Object marker) {
        if ((mask & 1) != 0) {
            message = null;
        }
        controller.setTimestamp(message);
    }

    private boolean isModeSettingEnabled() {
        if (active) {
            return DungeonSplitsFeature.INSTANCE.getEnabled() && DungeonSplitsFeature.INSTANCE.getAutoRoutes();
        }
        return RoomEtherwarpFeature.INSTANCE.getRoomsQueue();
    }

    public enum Phase {
        IDLE,
        ADVANCING,
        TRAVELLING,
        ARRIVING,
        RUNNING,
        END_DELAY;

        public static final EnumEntries<Phase> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class VisitedRoomTracker {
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

        public final void recordItems(Object roomObj) {
            if (this.items.contains(roomObj)) {
                this.orderedSet.add(roomObj);
            }
        }

        public final Object resolveItems(Function1 isAlreadyCompleted, Function1 canVisitNow) {
            for (Object item : this.items) {
                if (!this.orderedSet.contains(item) && (Boolean) isAlreadyCompleted.invoke(item)) {
                    this.orderedSet.add(item);
                }
            }
            for (Object item : this.items) {
                if (!this.orderedSet.contains(item) && (Boolean) canVisitNow.invoke(item)) {
                    return item;
                }
            }
            return null;
        }

        public final List getItemsSecondary() {
            List<Object> unvisited = new ArrayList<>();
            for (Object item : this.items) {
                if (!this.orderedSet.contains(item)) {
                    unvisited.add(item);
                }
            }
            return unvisited;
        }
    }
}
