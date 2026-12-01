package zip.nebula.client.feature.dungeonutils.secret;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.player.MinecraftAccessor;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoorType;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.map.RoomDoorBoundsHelper;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomPathfinder;
import zip.nebula.client.feature.dungeonutils.room.RestrictedDungeonRooms;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
public final class BloodRoomEtherwarpGoal implements DungeonRouteSegmentProvider {

    public static final BloodRoomEtherwarpGoal.Companion COMPANION = new BloodRoomEtherwarpGoal.Companion(null);

    public final List items;


    public static final List secondaryItems;

    public BloodRoomEtherwarpGoal(List items2) {
        this.items = items2;
    }

    @Override
    public List buildPathSegments() {
        Iterable items2 = this.items;
        Iterator it = items2.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            Object obj = it.next();
            Object item;
            if (!it.hasNext()) {
                item = obj;
            } else {
                BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot = (BloodRoomEtherwarpGoal.StateSnapshot) obj;
                int count = stateSnapshot.getItems().size();
                do {
                    Object item2 = it.next();
                    BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot2 = (BloodRoomEtherwarpGoal.StateSnapshot) item2;
                    int count2 = stateSnapshot2.getItems().size();
                    if (count > count2) {
                        obj = item2;
                        count = count2;
                    }
                } while (it.hasNext());
                item = obj;
            }
            BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot3 = (BloodRoomEtherwarpGoal.StateSnapshot) item;
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();
            for (BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot4 : ((Iterable<BloodRoomEtherwarpGoal.StateSnapshot>)(this.items))) {
                DungeonDoor entry = stateSnapshot4.getEntry();
                if (stateSnapshot4.isEnabled()) {
                    double value = (double) entry.getGridX() + 0.5 + (double) stateSnapshot4.getCount() * 3.0;
                    double value2 = (double) entry.getGridZ() + 0.5 + (double) stateSnapshot4.getSecondaryCount() * 3.0;
                    list2.add(new AABB(value - 3.0, 64.0, value2 - 3.0, value + 3.0, 74.0, value2 + 3.0));
                } else {
                    for (int i = -1; i < 2; i++) {
                        for (int j = -1; j < 2; j++) {
                            list.add(new BlockPos(entry.getGridX() + i, 68, entry.getGridZ() + j));
                        }
                    }
                }
            }
            return CollectionsKt.plus(RoomDoorBoundsHelper.INSTANCE.resolveItems(stateSnapshot3.getItems()), new EtherwarpTarget(list, list2));
        }
    }

    @Override
    public boolean isPathAvailable() {
        return !this.items.isEmpty();
    }

    public static final List getSecondaryItems() {
        return secondaryItems;
    }

    public BloodRoomEtherwarpGoal(List list, DefaultConstructorMarker defaultMarker) {
        this(list);
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to(0, 1), TuplesKt.to(1, 0), TuplesKt.to(0, -1), TuplesKt.to(-1, 0) };
        secondaryItems = CollectionsKt.listOf(pairs);
    }

    public static final class StateSnapshot {

        public final DungeonDoor entry;

        public final int count;

        public final int secondaryCount;

        public final List items;

        public final boolean enabled;

        public StateSnapshot(DungeonDoor entry2, int count2, int secondaryCount2, List items2, boolean enabled2) {
            this.entry = entry2;
            this.count = count2;
            this.secondaryCount = secondaryCount2;
            this.items = items2;
            this.enabled = enabled2;
        }

        public final DungeonDoor getEntry() {
            return this.entry;
        }

        public final int getCount() {
            return this.count;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }

        public final List getItems() {
            return this.items;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }
    }

    public static final class Companion {

        public Companion() {
        }

        public final BloodRoomEtherwarpGoal resolveBloodRoom(DungeonDoor dungeonDoor) {
            int idx = 0;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                BlockPos pos = player.blockPosition();
                if (pos != null) {
                    BlockPos pos2 = pos;
                    DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos2);
                    if (dungeonRoom != null) {
                        DungeonRoom dungeonRoom2 = dungeonRoom;
                        DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
                        DungeonGridCell[] dungeonGridCells = clientInterfaceArray;
                        int index = 0;
                        int length = clientInterfaceArray.length;
                        idx = -1;
                        for (; index < length; index++) {
                            DungeonGridCell dungeonGridCell = dungeonGridCells[index];
                            if (dungeonGridCell == dungeonDoor) {
                                idx = index;
                                break;
                            }
                            }
                        int index2 = idx;
                        if (index2 < 0) {
                            return null;
                        }
                        int index3 = index2 % 11;
                        int index4 = index2 / 11;
                        Iterable secondaryItems2 = BloodRoomEtherwarpGoal.getSecondaryItems();
                        Collection list = new ArrayList();
                        for (Object item : secondaryItems2) {
                            Pair pair = (Pair) item;
                            int index5 = ((Number) pair.component1()).intValue();
                            int index6 = ((Number) pair.component2()).intValue();
                            int index7 = index3 + index5;
                            int index8 = index4 + index6;
                            BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot;
                            if (((0 <= index7) && (index7 < 11)) && ((0 <= index8) && (index8 < 11)) && index7 % 2 == 0 && index8 % 2 == 0) {
                                Object orNull = ArraysKt.getOrNull(clientInterfaceArray, index7 + index8 * 11);
                                DungeonRoom dungeonRoom3 = orNull instanceof DungeonRoom ? (DungeonRoom) orNull : null;
                                if (!(orNull instanceof DungeonRoom)) {
                                    stateSnapshot = null;
                                } else {
                                    DungeonRoom dungeonRoom4 = dungeonRoom3;
                                    stateSnapshot = BloodRoomEtherwarpGoal.COMPANION.resolveEntry(dungeonRoom2, dungeonDoor, dungeonRoom4, index5, index6);
                                }
                            } else {
                                stateSnapshot = null;
                            }
                            if (stateSnapshot != null) {
                                BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot2 = stateSnapshot;
                                list.add(stateSnapshot2);
                            }
                        }
                        List list2 = (List) list;
                        List list3 = !list2.isEmpty() ? list2 : null;
                        BloodRoomEtherwarpGoal bloodRoomEtherwarpGoal;
                        if (list3 != null) {
                            List list4 = list3;
                            bloodRoomEtherwarpGoal = new BloodRoomEtherwarpGoal(list4, null);
                        } else {
                            bloodRoomEtherwarpGoal = null;
                        }
                        return bloodRoomEtherwarpGoal;
                    }
                }
            }
            return null;
        }

        public final BloodRoomEtherwarpGoal resolveBloodRoom(DungeonRoomNameUtil dungeonRoomNameUtil, boolean flag) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                BlockPos pos = player.blockPosition();
                if (pos != null) {
                    BlockPos pos2 = pos;
                    DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos2);
                    if (dungeonRoom != null) {
                        DungeonRoom dungeonRoom2 = dungeonRoom;
                        if (RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoom2.getData())) {
                            return null;
                        }
                        DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
                        List list = new ArrayList();
                        Iterator it = dungeonRoomNameUtil.getItems().iterator();
                        while (it.hasNext()) {
                            Pair pair = (Pair) ((Pair) it.next()).component2();
                            if (((Number) pair.getFirst()).intValue() % 2 == 0 && ((Number) pair.getSecond()).intValue() % 2 == 0) {
                                for (Pair pair2 : ((Iterable<kotlin.Pair>)(BloodRoomEtherwarpGoal.getSecondaryItems()))) {
                                    int idx = ((Number) pair2.component1()).intValue();
                                    int index = ((Number) pair2.component2()).intValue();
                                    int index2 = ((Number) pair.getFirst()).intValue() + idx * 2;
                                    int index3 = ((Number) pair.getSecond()).intValue() + index * 2;
                                    if (((0 <= index2) && (index2 < 11)) && ((0 <= index3) && (index3 < 11))) {
                                        int index4 = ((Number) pair.getFirst()).intValue() + idx + (((Number) pair.getSecond()).intValue() + index) * 11;
                                        Object orNull = ArraysKt.getOrNull(clientInterfaceArray, index4);
                                        DungeonDoor dungeonDoor = orNull instanceof DungeonDoor ? (DungeonDoor) orNull : null;
                                        if (orNull instanceof DungeonDoor) {
                                            DungeonDoor dungeonDoor2 = dungeonDoor;
                                            if (!flag || !dungeonDoor2.isOpened() && (dungeonDoor2.getType() == DungeonDoorType.WITHER || dungeonDoor2.getType() == DungeonDoorType.BLOOD)) {
                                                Object orNull2 = ArraysKt.getOrNull(clientInterfaceArray, index2 + index3 * 11);
                                                DungeonRoom dungeonRoom3 = orNull2 instanceof DungeonRoom ? (DungeonRoom) orNull2 : null;
                                                if (orNull2 instanceof DungeonRoom) {
                                                    DungeonRoom dungeonRoom4 = dungeonRoom3;
                                                    if (dungeonRoom4.getUnknown() != null && dungeonRoom4.getUnknown() != dungeonRoomNameUtil && !RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoom4.getData())) {
                                                        BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot = this.resolveEntry(dungeonRoom2, dungeonDoor2, dungeonRoom4, idx, index);
                                                        if (stateSnapshot != null) {
                                                            BloodRoomEtherwarpGoal.StateSnapshot stateSnapshot2 = stateSnapshot;
                                                            list.add(stateSnapshot2);
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        List list2 = !list.isEmpty() ? list : null;
                        BloodRoomEtherwarpGoal bloodRoomEtherwarpGoal;
                        if (list2 != null) {
                            List list3 = list2;
                            bloodRoomEtherwarpGoal = new BloodRoomEtherwarpGoal(list3, null);
                        } else {
                            bloodRoomEtherwarpGoal = null;
                        }
                        return bloodRoomEtherwarpGoal;
                    }
                }
            }
            return null;
        }

        public static BloodRoomEtherwarpGoal invokeWithDefaults(BloodRoomEtherwarpGoal.Companion companion, DungeonRoomNameUtil dungeonRoomNameUtil, boolean flag, int idx, Object obj) {
            if ((idx & 2) != 0) {
                flag = false;
            }
            return companion.resolveBloodRoom(dungeonRoomNameUtil, flag);
        }

        private BloodRoomEtherwarpGoal.StateSnapshot resolveEntry(DungeonRoom dungeonRoom, DungeonDoor dungeonDoor, DungeonRoom dungeonRoom2, int idx, int index) {
            if (dungeonRoom2.getUnknown() != null && !RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoom2.getData())) {
                List list = DungeonRoomPathfinder.INSTANCE.resolveItems(dungeonRoom, dungeonRoom2);
                if (list.isEmpty()) {
                    return null;
                } else {
                    boolean flag;
                    label51: {
                        DungeonRoom dungeonRoom3 = DungeonRoomCatalog.INSTANCE.resolveEntry(new BlockPos(dungeonDoor.getGridX() * 2 - dungeonRoom2.getGridX(), 68, dungeonDoor.getGridZ() * 2 - dungeonRoom2.getGridZ()));
                        if (dungeonDoor.isOpened() || dungeonDoor.getType() != DungeonDoorType.WITHER && dungeonDoor.getType() != DungeonDoorType.BLOOD) {
                            if (dungeonRoom3 != null) {
                                flag = RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoom3.getData());
                            } else {
                                flag = false;
                            }
                            if (!flag) {
                                flag = false;
                                break label51;
                            }
                        }
                        flag = true;
                    }
                    boolean matched = flag;
                    return new BloodRoomEtherwarpGoal.StateSnapshot(dungeonDoor, idx, index, list, matched);
                }
            } else {
                return null;
            }
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }
    }
}
