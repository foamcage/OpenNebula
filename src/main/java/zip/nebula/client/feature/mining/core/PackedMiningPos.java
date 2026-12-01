package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;

import net.minecraft.core.BlockPos;
public final class PackedMiningPos {
   public static final PackedMiningPos INSTANCE = new PackedMiningPos();

   public final long packCoords(int idx, int index, int offset) {
      return ((long)idx & 67108863L) << 38 | ((long)offset & 67108863L) << 12 | (long)index & 4095L;
   }

   public final long packBlockPos(BlockPos pos) {
      return this.packCoords(pos.getX(), pos.getY(), pos.getZ());
   }

   public final int unpackX(long longVal) {
      return (int)(longVal >> 38);
   }

   public final int unpackY(long longVal) {
      return (int)(longVal << 52 >> 52);
   }

   public final int unpackZ(long longVal) {
      return (int)(longVal << 26 >> 38);
   }

   public final BlockPos toBlockPos(long longVal) {
      return new BlockPos(this.unpackX(longVal), this.unpackY(longVal), this.unpackZ(longVal));
   }

   public final long offset(long longVal, int idx, int index, int offset) {
      return this.packCoords(this.unpackX(longVal) + idx, this.unpackY(longVal) + index, this.unpackZ(longVal) + offset);
   }

   public final long toChunkKey(long longVal) {
      return this.packChunkCoords(this.unpackX(longVal) >> 4, this.unpackZ(longVal) >> 4);
   }

   public final long packChunkCoords(int idx, int index) {
      return (long)idx & 4294967295L | ((long)index & 4294967295L) << 32;
   }

   public final int unpackChunkX(long longVal) {
      return (int)longVal;
   }

   public final int unpackChunkZ(long longVal) {
      return (int)(longVal >> 32);
   }
}
