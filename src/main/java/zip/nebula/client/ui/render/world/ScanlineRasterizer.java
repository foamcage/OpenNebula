package zip.nebula.client.ui.render.world;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ScanlineRasterizer {
   public static final ScanlineRasterizer INSTANCE = new ScanlineRasterizer();

   private void processFloat(float[] floatVals, float[] floatVals2, int idx) {
      for (int i = 1; i < idx; i++) {
         float amount = floatVals[i];
         float amount2 = floatVals2[i];

         int index;
         for (index = i - 1; index >= 0 && floatVals[index] > amount; index--) {
            floatVals[index + 1] = floatVals[index];
            floatVals2[index + 1] = floatVals2[index];
         }

         floatVals[index + 1] = amount;
         floatVals2[index + 1] = amount2;
      }
   }

   private void processFloat(float[] floatVals, float[] floatVals2, float floatVal, float floatVal2, float floatVal3) {
      int idx = (int)((float)Math.floor((double)floatVal));
      int index = (int)((float)Math.floor((double)floatVal2));
      if (idx == index) {
         floatVals[idx] += (floatVal2 - floatVal) * floatVal3;
      } else {
         floatVals[idx] += ((float)(idx + 1) - floatVal) * floatVal3;
         if (index > idx + 1) {
            int index2 = idx + 1;
            floatVals2[index2] += floatVal3;
            floatVals2[index] -= floatVal3;
         }

         floatVals[index] += (floatVal2 - (float)index) * floatVal3;
      }
   }

   public final byte[] resolveFlagByte(List list, int idx, int offset, float floatVal, float floatVal2, boolean flag) {
      int index = 0;
      ObjectRef objectRef = new ObjectRef();
      objectRef.element = new float[320];

      for (PolygonContour polygonContour : ((Iterable<PolygonContour>)(list))) {
         int count = polygonContour.getCount();

         for (int i = 0; i < count; i++) {
            int index2 = (i + 1) % count;
            if (count == 1) {
               break;
            }

            float amount = polygonContour.getFactorArray()[i] - floatVal;
            float amount2 = polygonContour.getPrimaryFactorArray()[i] - floatVal2;
            float amount3 = polygonContour.getFactorArray()[index2] - floatVal;
            float amount4 = polygonContour.getPrimaryFactorArray()[index2] - floatVal2;
            if (amount2 != amount4) {
               float amount5 = 1.0F;
               if (amount2 > amount4) {
                  float amount6 = amount;
                  amount = amount3;
                  amount3 = amount6;
                  amount6 = amount2;
                  amount2 = amount4;
                  amount4 = amount6;
                  amount5 = -1.0F;
               }

               if (index * 5 + 5 > ((float[])objectRef.element).length) {
                  objectRef.element = Arrays.copyOf((float[])objectRef.element, ((float[])objectRef.element).length * 2);
               }

               int index3 = index * 5;
               ((float[])objectRef.element)[index3] = amount;
               ((float[])objectRef.element)[index3 + 1] = amount2;
               ((float[])objectRef.element)[index3 + 2] = amount3;
               ((float[])objectRef.element)[index3 + 3] = amount4;
               ((float[])objectRef.element)[index3 + 4] = amount5;
               index++;
            }
         }
      }

      Iterable iterable = RangesKt.until(0, index);
      int[] idxs = CollectionsKt.toIntArray(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         int cmpIdx = ((Number)_cmpA1).intValue();
         Comparable cmpComparable = ((float[])(objectRef).element)[cmpIdx * 5 + 1];
         cmpIdx = ((Number)_cmpB1).intValue();
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, ((float[])(objectRef).element)[cmpIdx * 5 + 1]);
      })));
      byte[] byteVals = new byte[idx * offset];
      float[] floatVals = new float[idx + 1];
      float[] floatVals2 = new float[idx + 2];
      float[] floatVals3 = new float[Math.max(index, 1)];
      float[] floatVals4 = new float[Math.max(index, 1)];
      int[] idxs2 = new int[Math.max(index, 1)];
      int index4 = 0;
      int index5 = 0;
      float amount7 = 0.0625F;

      for (int j = 0; j < offset; j++) {
         KotlinReflectBridge.ArraysKt_fill$default_7(floatVals, 0.0F, 0, 0, 6, null);
         KotlinReflectBridge.ArraysKt_fill$default_7(floatVals2, 0.0F, 0, 0, 6, null);
         boolean matched = false;

         for (int k = 0; k < 16; k++) {
            float amount8 = (float)j + ((float)k + 0.5F) / (float)16;

            while (index4 < index && ((float[])objectRef.element)[idxs[index4] * 5 + 1] <= amount8) {
               idxs2[index5++] = idxs[index4++];
            }

            int index6 = 0;
            int index7 = 0;
            int index8 = 0;

            for (int m = index5; index8 < m; index8++) {
               int index9 = idxs2[index8];
               int index10 = index9 * 5;
               if (!(((float[])objectRef.element)[index10 + 3] <= amount8)) {
                  idxs2[index6++] = index9;
                  float amount9 = (amount8 - ((float[])objectRef.element)[index10 + 1]) / (((float[])objectRef.element)[index10 + 3] - ((float[])objectRef.element)[index10 + 1]);
                  floatVals3[index7] = ((float[])objectRef.element)[index10] + (((float[])objectRef.element)[index10 + 2] - ((float[])objectRef.element)[index10]) * amount9;
                  floatVals4[index7] = ((float[])objectRef.element)[index10 + 4];
                  index7++;
               }
            }

            index5 = index6;
            if (index7 >= 2) {
               this.processFloat(floatVals3, floatVals4, index7);
               float amount10 = 0.0F;
               int index11 = 0;

               for (int n = index7 - 1; index11 < n; index11++) {
                  amount10 += floatVals4[index11];
                  boolean matched2 = flag ? ((int)amount10 & 1) != 0 : amount10 != 0.0F;
                  if (matched2) {
                     float amount11 = Math.max(floatVals3[index11], 0.0F);
                     float amount12 = Math.min(floatVals3[index11 + 1], (float)idx);
                     if (!(amount12 <= amount11)) {
                        this.processFloat(floatVals, floatVals2, amount11, amount12, amount7);
                        matched = true;
                     }
                  }
               }
            }
         }

         if (matched) {
            float amount13 = 0.0F;

            for (int i2 = 0; i2 < idx; i2++) {
               amount13 += floatVals2[i2];
               float amount14 = RangesKt.coerceIn(floatVals[i2] + amount13, 0.0F, 1.0F);
               byteVals[j * idx + i2] = (byte)((int)(amount14 * 255.0F + 0.5F));
            }
         }
      }

      return byteVals;
   }

}
