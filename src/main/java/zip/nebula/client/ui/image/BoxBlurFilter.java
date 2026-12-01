package zip.nebula.client.ui.image;

import kotlin.ranges.RangesKt;

public final class BoxBlurFilter {
   public static final BoxBlurFilter INSTANCE = new BoxBlurFilter();

   public final void blurInPlace(byte[] byteVals, int idx, int offset, float floatVal) {
      if (!(floatVal <= 0.0F) && byteVals.length != 0) {
         byte sizeDp = 3;
         double value = Math.sqrt(12.0 * (double)floatVal * (double)floatVal / (double)sizeDp + 1.0);
         int index = (int)Math.floor(value);
         if (index % 2 == 0) {
            index--;
         }

         int index2 = index + 2;
         int index3 = (int)Math.round(
            (12.0 * (double)floatVal * (double)floatVal - (double)(sizeDp * index * index) - 4.0 * (double)sizeDp * (double)index - 3.0 * (double)sizeDp)
               / (-4.0 * (double)index - 4.0)
         );
         int index4 = 0;
         int length = byteVals.length;

         int[] idxs;
         for (idxs = new int[length]; index4 < length; index4++) {
            idxs[index4] = byteVals[index4] & 255;
         }

         int[] idxs2 = idxs;
         int[] idxs3 = new int[byteVals.length];

         for (int i = 0; i < sizeDp; i++) {
            int index5 = ((i < index3 ? index : index2) - 1) / 2;
            if (index5 > 0) {
               this.boxBlurPass(idxs2, idxs3, idx, offset, index5, true);
               this.boxBlurPass(idxs3, idxs2, idx, offset, index5, false);
            }
         }

         length = 0;

         for (int j = byteVals.length; length < j; length++) {
            byteVals[length] = (byte)RangesKt.coerceIn(idxs2[length], 0, 255);
         }
      }
   }

   private void boxBlurPass(int[] idxs, int[] idxs2, int idx, int offset, int step, boolean flag) {
      int index = flag ? offset : idx;
      int index2 = flag ? idx : offset;
      int index3 = flag ? 1 : idx;
      int index4 = 2 * step + 1;

      for (int i = 0; i < index; i++) {
         int index5 = flag ? i * idx : i;
         int index6 = 0;
         int index7 = 0;
         int index8 = Math.min(step, index2 - 1);
         for (; index7 <= index8; index7++) {
               index6 += idxs[index5 + index7 * index3];
         }

         for (int j = 0; j < index2; j++) {
            idxs2[index5 + j * index3] = (index6 + index4 / 2) / index4;
            index8 = j + step + 1;
            int index9 = j - step;
            if (index8 < index2) {
               index6 += idxs[index5 + index8 * index3];
            }

            if (index9 >= 0) {
               index6 -= idxs[index5 + index9 * index3];
            }
         }
      }
   }
}
