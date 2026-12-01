package zip.nebula.client.ui.image;

import androidx.compose.ui.unit.IntRect;
import kotlin.ranges.RangesKt;

public final class ImagePixelBlender {
   public static final IntRect clampRect(int idx, int offset, int step, int cursor, int count, int limit) {
      int index = RangesKt.coerceIn(idx, 0, count);
      int index2 = RangesKt.coerceIn(offset, 0, limit);
      return new IntRect(index, index2, RangesKt.coerceIn(step, index, count), RangesKt.coerceIn(cursor, index2, limit));
   }

   public static final int blendArgbOver(int idx, int offset) {
      int index = idx >>> 24;
      if (index == 255) {
         return idx;
      } else if (index == 0) {
         return offset;
      } else {
         int index2 = (offset >>> 24) * (255 - index) / 255;
         int index3 = index + index2;
         return index3 << 24
            | blendChannel(idx, index, offset, index2, index3, 16) << 16
            | blendChannel(idx, index, offset, index2, index3, 8) << 8
            | blendChannel(idx, index, offset, index2, index3, 0);
      }
   }

   private static final int blendChannel(int idx, int index, int offset, int step, int cursor, int count) {
      return ((idx >> count & 0xFF) * index + (offset >> count & 0xFF) * step) / cursor;
   }
}
