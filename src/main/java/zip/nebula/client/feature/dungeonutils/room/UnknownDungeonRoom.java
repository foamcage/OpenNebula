package zip.nebula.client.feature.dungeonutils.room;

import java.awt.Color;

import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
public final class UnknownDungeonRoom implements DungeonGridCell {
   public final int x;
   public final int z;
   public final Color accentColor;
   public DungeonRoomCheckmark gREEN;

   @Override
   public DungeonRoomCheckmark getCheckmark() {
      return this.gREEN;
   }

   @Override
   public void setCheckmark(DungeonRoomCheckmark gREEN2) {
      this.gREEN = gREEN2;
   }

   @Override
   public int getGridZ() {
      return this.z;
   }

   public UnknownDungeonRoom(int x2, int z2) {
      this.x = x2;
      this.z = z2;
      this.accentColor = new Color(0, 0, 0, 0);
      this.gREEN = DungeonRoomCheckmark.UNDISCOVERED;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof UnknownDungeonRoom)) {
         return false;
      } else {
         UnknownDungeonRoom unknownDungeonRoom = (UnknownDungeonRoom)other;
         return !(this.x != unknownDungeonRoom.x) && (this.z == unknownDungeonRoom.z);
      }
   }

   @Override
   public String toString() {
      return "Unknown(x=" + this.x + ", z=" + this.z + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.x);
      return idx * 31 + Integer.hashCode(this.z);
   }

   @Override
   public int getGridX() {
      return this.x;
   }
}
