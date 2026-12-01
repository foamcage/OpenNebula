package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.internal.StabilityInferred;
import zip.nebula.client.core.NebulaRuntime;

import net.minecraft.core.BlockPos;
public final class RestrictedDungeonRooms {
   public static final RestrictedDungeonRooms INSTANCE = new RestrictedDungeonRooms();

   public final boolean isRestrictedRoom(RoomData roomData) {
      if (roomData.getType() != DungeonRoomCategory.TRAP) {
         String name = roomData.getName();
         String[] strs = new String[]{"Boulder", "Teleport Maze"};
         if (!NebulaRuntime.isPayloadAlt(name, strs)) {
            return false;
         }
      }

      return true;
   }

   public final boolean isInRestrictedRoom(BlockPos pos) {
      DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
      boolean flag;
      if (dungeonRoom != null) {
         DungeonRoom dungeonRoom2 = dungeonRoom;
         flag = INSTANCE.isRestrictedRoom(dungeonRoom2.getData());
      } else {
         flag = false;
      }

      return flag;
   }
}
