package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import zip.nebula.client.event.ClientEvent;

public final class PackedBlockPos {
   public final int blockX;
   public final int blockY;
   public final int blockZ;
   public final long packedCoord;

   public PackedBlockPos(int blockX2, int blockY2, int blockZ2) {
      this.blockX = blockX2;
      this.blockY = blockY2;
      this.blockZ = blockZ2;
      this.packedCoord = BlockPosCodec.INSTANCE.resolveTimestamp(this.blockX, this.blockY, this.blockZ);
   }

   public final int getBlockX() {
      return this.blockX;
   }

   public final int getBlockY() {
      return this.blockY;
   }

   public final int getBlockZ() {
      return this.blockZ;
   }

   public final long getPackedCoord() {
      return this.packedCoord;
   }

   @Override
   public String toString() {
      return this.blockX + "," + this.blockY + "," + this.blockZ;
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.blockX);
      idx = idx * 31 + Integer.hashCode(this.blockY);
      return idx * 31 + Integer.hashCode(this.blockZ);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PackedBlockPos)) {
         return false;
      } else {
         PackedBlockPos packedBlockPos = (PackedBlockPos)other;
         if (this.blockX != packedBlockPos.blockX) {
            return false;
         } else {
            return !(this.blockY != packedBlockPos.blockY) && (this.blockZ == packedBlockPos.blockZ);
         }
      }
   }

   static {
   }


}
