package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class RoomCandidate {
   public final DungeonRoomNameUtil uniqueRoom;
   public final DungeonRoom doorRoom;
   public final DungeonRoom nextDoorRoom;
   public final int depth;
   public final double amount;
   public final String text;
   @JvmField
   public static final int count = DungeonRoom.COUNT | DungeonRoom.COUNT | DungeonRoomNameUtil.COUNT;

   public RoomCandidate(DungeonRoomNameUtil uniqueRoom2, DungeonRoom doorRoom2, DungeonRoom nextDoorRoom2, int depth2) {
      super();
      this.uniqueRoom = uniqueRoom2;
      this.doorRoom = doorRoom2;
      this.nextDoorRoom = nextDoorRoom2;
      this.depth = depth2;
      this.amount = (double)this.depth * 100000.0;
      this.text = this.uniqueRoom.getUnknown();
   }

   public final DungeonRoom getDoorRoom() {
      return this.doorRoom;
   }

   public final DungeonRoom getNextDoorRoom() {
      return this.nextDoorRoom;
   }

   @Override
   public String toString() {
      int depth2 = this.depth;
      DungeonRoom nextDoorRoom2 = this.nextDoorRoom;
      DungeonRoom doorRoom2 = this.doorRoom;
      DungeonRoomNameUtil uniqueRoom2 = this.uniqueRoom;
      return "RoomCandidate(uniqueRoom=" + uniqueRoom2 + ", doorRoom=" + doorRoom2 + ", nextDoorRoom=" + nextDoorRoom2 + ", depth=" + depth2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.uniqueRoom.hashCode();
      idx = idx * 31 + this.doorRoom.hashCode();
      idx = idx * 31 + (this.nextDoorRoom == null ? 0 : this.nextDoorRoom.hashCode());
      return idx * 31 + Integer.hashCode(this.depth);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RoomCandidate)) {
         return false;
      } else {
         RoomCandidate roomCandidate = (RoomCandidate)other;
         if (!Objects.equals(this.uniqueRoom, roomCandidate.uniqueRoom)) {
            return false;
         } else if (!Objects.equals(this.doorRoom, roomCandidate.doorRoom)) {
            return false;
         } else {
            return (Objects.equals(this.nextDoorRoom, roomCandidate.nextDoorRoom)) && (this.depth == roomCandidate.depth);
         }
      }
   }

}
