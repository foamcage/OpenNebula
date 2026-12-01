package zip.nebula.client.feature.dungeonutils.map;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;

import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.RoomCandidate;
public final class RoomDoorBoundsHelper {
   public static final RoomDoorBoundsHelper INSTANCE = new RoomDoorBoundsHelper();

   public final List resolveItems(List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         RoomCandidate roomCandidate = (RoomCandidate)item;
         DungeonRoom nextDoorRoom = roomCandidate.getNextDoorRoom();
         EtherwarpTarget etherwarpTarget;
         if (nextDoorRoom == null) {
            etherwarpTarget = null;
         } else {
            DungeonRoom dungeonRoom = nextDoorRoom;
            double value = (double)(roomCandidate.getDoorRoom().getGridX() + dungeonRoom.getGridX()) / 2.0;
            double value2 = (double)(roomCandidate.getDoorRoom().getGridZ() + dungeonRoom.getGridZ()) / 2.0;
            etherwarpTarget = new EtherwarpTarget(
               null, CollectionsKt.listOf(new AABB(value - 3.0, 68.0, value2 - 3.0, value + 4.0, 74.0, value2 + 4.0)), 0.0F, null, 0.0F, 29, null
            );
         }

         if (etherwarpTarget != null) {
            EtherwarpTarget etherwarpTarget2 = etherwarpTarget;
            list2.add(etherwarpTarget2);
         }
      }

      return (List)list2;
   }

   public final AABB resolveBounds(DungeonRoom dungeonRoom) {
      Integer index = dungeonRoom.getIndex();
      int idx;
      if (index != null) {
         idx = index;
      } else {
         Integer intVal = DungeonRoomCatalog.INSTANCE.resolveCountSecondary(dungeonRoom.getGridX(), dungeonRoom.getGridZ());
         if (intVal != null) {
            Integer intVal2 = intVal;
            int index2 = intVal2.intValue();
            intVal = index2 > 0 ? intVal2 : null;
         } else {
            intVal = null;
         }

         if (intVal == null) {
            return null;
         }

         idx = intVal;
      }

      int index3 = idx;
      return new AABB(
         (double)dungeonRoom.getGridX() - 14.0,
         0.0,
         (double)dungeonRoom.getGridZ() - 14.0,
         (double)dungeonRoom.getGridX() + 15.0,
         (double)index3 + 1.0,
         (double)dungeonRoom.getGridZ() + 15.0
      );
   }
}
