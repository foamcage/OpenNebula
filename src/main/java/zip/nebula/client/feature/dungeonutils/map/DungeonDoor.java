package zip.nebula.client.feature.dungeonutils.map;



import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
public final class DungeonDoor implements DungeonGridCell {
   public final int x;
   public final int z;
   public DungeonDoorType type;
   public boolean opened;
   public DungeonRoomCheckmark state;

   public final void setType(DungeonDoorType type2) {
      this.type = type2;
   }

   @Override
   public DungeonRoomCheckmark getCheckmark() {
      return this.state;
   }

   @Override
   public void setCheckmark(DungeonRoomCheckmark state2) {
      this.state = state2;
   }

   public final boolean isOpened() {
      return this.opened;
   }

   @Override
   public int getGridZ() {
      return this.z;
   }

   public final void setOpened(boolean opened2) {
      this.opened = opened2;
   }

   public final DungeonDoorType getType() {
      return this.type;
   }

   public DungeonDoor(int x2, int z2, DungeonDoorType type2) {
      this.x = x2;
      this.z = z2;
      this.type = type2;
      this.state = DungeonRoomCheckmark.UNDISCOVERED;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DungeonDoor)) {
         return false;
      } else {
         DungeonDoor dungeonDoor = (DungeonDoor)other;
         if (this.x != dungeonDoor.x) {
            return false;
         } else {
            return !(this.z != dungeonDoor.z) && (this.type == dungeonDoor.type);
         }
      }
   }

   @Override
   public String toString() {
      DungeonDoorType type2 = this.type;
      int z2 = this.z;
      int x2 = this.x;
      return "Door(x=" + x2 + ", z=" + z2 + ", type=" + type2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.x);
      idx = idx * 31 + Integer.hashCode(this.z);
      return idx * 31 + this.type.hashCode();
   }

   @Override
   public int getGridX() {
      return this.x;
   }
}
