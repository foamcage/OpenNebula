package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;

public final class BlockPosCodec {
   public static final BlockPosCodec INSTANCE = new BlockPosCodec();

   public final long resolveTimestamp(int idx, int index, int offset) {
      return ((long)idx & 67108863L) << 38 | ((long)offset & 67108863L) << 12 | (long)index & 4095L;
   }

   public final int resolveCount(long longVal) {
      return (int)(longVal >> 38);
   }

   public final int resolveCountPrimary(long longVal) {
      return (int)(longVal << 52 >> 52);
   }

   public final int resolveCountSecondary(long longVal) {
      return (int)(longVal << 26 >> 38);
   }

   public final PackedBlockPos createTimestamp(long longVal) {
      return new PackedBlockPos(this.resolveCount(longVal), this.resolveCountPrimary(longVal), this.resolveCountSecondary(longVal));
   }
}
