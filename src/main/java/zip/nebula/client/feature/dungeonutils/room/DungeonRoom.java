package zip.nebula.client.feature.dungeonutils.room;
import java.util.Objects;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
public final class DungeonRoom implements DungeonGridCell {
   public final int x;
   public final int z;
   public RoomData data;
   public int count;
   public Integer index;
   public DungeonRoomNameUtil unknown;
   public boolean enabled;
   public DungeonRoomCheckmark gREEN;
   public static final int COUNT;

   public final DungeonRoomNameUtil getUnknown() {
      return this.unknown;
   }

   public final void setUnknown(DungeonRoomNameUtil unknown2) {
      this.unknown = unknown2;
   }

   @Override
   public DungeonRoomCheckmark getCheckmark() {
      return this.gREEN;
   }


   @Override
   public void setCheckmark(DungeonRoomCheckmark gREEN2) {
      this.gREEN = gREEN2;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }


   @Override
   public int getGridZ() {
      return this.z;
   }

   public DungeonRoom(int x2, int z2, RoomData data2) {
      this.x = x2;
      this.z = z2;
      this.data = data2;
      this.gREEN = DungeonRoomCheckmark.UNDISCOVERED;
   }

   static {

      COUNT = 8;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DungeonRoom)) {
         return false;
      } else {
         DungeonRoom dungeonRoom = (DungeonRoom)other;
         if (this.x != dungeonRoom.x) {
            return false;
         } else {
            return !(this.z != dungeonRoom.z) && (Objects.equals(this.data, dungeonRoom.data));
         }
      }
   }

   @Override
   public String toString() {
      RoomData data2 = this.data;
      int z2 = this.z;
      int x2 = this.x;
      return "Room(x=" + x2 + ", z=" + z2 + ", data=" + data2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.x);
      idx = idx * 31 + Integer.hashCode(this.z);
      return idx * 31 + this.data.hashCode();
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   public final int getCount() {
      return this.count;
   }

   public final void setIndex(Integer index2) {
      this.index = index2;
   }

   public final RoomData getData() {
      return this.data;
   }

   public final void setData(RoomData data2) {
      this.data = data2;
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   @Override
   public int getGridX() {
      return this.x;
   }

   public final Integer getIndex() {
      return this.index;
   }
}
