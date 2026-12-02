package zip.nebula.client.ui.render.canvas;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.StrokeJoin;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.render.world.PolygonContour;
public final class PathStrokeTessellator {
   public static final PathStrokeTessellator INSTANCE = new PathStrokeTessellator();

   private PolygonContour buildSegmentQuad(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5) {
      float amount = floatVal3 - floatVal;
      float amount2 = floatVal4 - floatVal2;
      float amount3 = (float)Math.sqrt((double)(amount * amount + amount2 * amount2));
      float amount4 = -amount2 / amount3 * floatVal5;
      float amount5 = amount / amount3 * floatVal5;
      float[] floatVals = new float[]{floatVal + amount4, floatVal3 + amount4, floatVal3 - amount4, floatVal - amount4};
      float[] floatVals2 = new float[]{floatVal2 + amount5, floatVal4 + amount5, floatVal4 - amount5, floatVal2 - amount5};
      return this.createCcwPolygon(floatVals, floatVals2);
   }

   private float computeArcAngleStep(float floatVal, float floatVal2) {
      return (float)RangesKt.coerceAtLeast(2.0 * Math.acos(RangesKt.coerceIn(1.0 - (double)(floatVal2 / floatVal), -1.0, 1.0)), 0.001);
   }

   private PolygonContour buildCirclePolygon(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      int idx = RangesKt.coerceIn((int)Math.ceil((Math.PI * 2) / (double)this.computeArcAngleStep(floatVal3, floatVal4)), 8, 128);
      int index = 0;

      float[] floatVals;
      for (floatVals = new float[idx]; index < idx; index++) {
         floatVals[index] = floatVal + floatVal3 * (float)Math.cos((Math.PI * 2) * (double)index / (double)idx);
      }

      int index2 = 0;

      float[] floatVals2;
      for (floatVals2 = new float[idx]; index2 < idx; index2++) {
         floatVals2[index2] = floatVal2 + floatVal3 * (float)Math.sin((Math.PI * 2) * (double)index2 / (double)idx);
      }

      return this.createCcwPolygon(floatVals, floatVals2);
   }

   public final List tessellateStroke(List list, float floatVal, int idx, int offset, float floatVal2, float floatVal3) {
      float amount = floatVal / 2.0F;
      ArrayList list2 = new ArrayList();
      if (amount <= 0.0F) {
         return list2;
      } else {
         for (PolygonContour polygonContour : ((Iterable<PolygonContour>)(list))) {
            Pair pair = this.deduplicateVertices(polygonContour);
            float[] floatVals = (float[])pair.component1();
            float[] floatVals2 = (float[])pair.component2();
            int length = floatVals.length;
            if (length != 1) {
               boolean isEnabled = polygonContour.isEnabled();
               int index = isEnabled ? length : length - 1;

               for (int i = 0; i < index; i++) {
                  int index2 = (i + 1) % length;
                  list2.add(this.buildSegmentQuad(floatVals[i], floatVals2[i], floatVals[index2], floatVals2[index2], amount));
               }

               IntRange intRange = isEnabled ? RangesKt.until(0, length) : RangesKt.until(1, length - 1);
               int first = intRange.getFirst();
               int last = intRange.getLast();
               for (; first <= last; first++) {
                     int index3 = (first - 1 + length) % length;
                     int index4 = (first + 1) % length;
                     this.appendStrokeJoin(list2, floatVals[index3], floatVals2[index3], floatVals[first], floatVals2[first], floatVals[index4], floatVals2[index4], amount, offset, floatVal2, floatVal3);
               }

               if (!isEnabled) {
                  this.appendStrokeCap(list2, floatVals[1], floatVals2[1], floatVals[0], floatVals2[0], amount, idx, floatVal3);
                  this.appendStrokeCap(list2, floatVals[length - 2], floatVals2[length - 2], floatVals[length - 1], floatVals2[length - 1], amount, idx, floatVal3);
               }
            } else if (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(idx, ComposeGraphics.strokeCapRound())) {
               list2.add(this.buildCirclePolygon(floatVals[0], floatVals2[0], amount, floatVal3));
            } else if (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(idx, ComposeGraphics.strokeCapSquare())) {
               Collection collection = list2;
               float[] floatVals3 = new float[]{floatVals[0] - amount, floatVals[0] + amount, floatVals[0] + amount, floatVals[0] - amount};
               float[] floatVals4 = new float[]{floatVals2[0] - amount, floatVals2[0] - amount, floatVals2[0] + amount, floatVals2[0] + amount};
               collection.add(this.createCcwPolygon(floatVals3, floatVals4));
            }
         }

         return list2;
      }
   }

   private void appendStrokeJoin(
      List list, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, int idx, float floatVal8, float floatVal9
   ) {
      float amount = floatVal3 - floatVal;
      float amount2 = floatVal4 - floatVal2;
      float amount3 = floatVal5 - floatVal3;
      float amount4 = floatVal6 - floatVal4;
      float amount5 = (float)Math.sqrt((double)(amount * amount + amount2 * amount2));
      float amount6 = (float)Math.sqrt((double)(amount3 * amount3 + amount4 * amount4));
      if (amount5 != 0.0F && amount6 != 0.0F) {
         float amount7 = amount * amount4 - amount2 * amount3;
         if (!(Math.abs(amount7) <= 1.0E-6F * amount5 * amount6) || !(amount * amount3 + amount2 * amount4 > 0.0F)) {
            float amount8 = amount7 > 0.0F ? -1.0F : 1.0F;
            float amount9 = -amount2 / amount5 * floatVal7 * amount8;
            float amount10 = amount / amount5 * floatVal7 * amount8;
            float amount11 = -amount4 / amount6 * floatVal7 * amount8;
            float amount12 = amount3 / amount6 * floatVal7 * amount8;
            if (!ComposeGraphicsReflectBridge.StrokeJoin_equals_impl0(idx, ComposeGraphics.strokeJoinRound())) {
               if (ComposeGraphicsReflectBridge.StrokeJoin_equals_impl0(idx, ComposeGraphicsReflectBridge.StrokeJoin$Companion_getMiter_LxFBmk8(StrokeJoin.Companion))) {
                  float amount13 = amount9 + amount11;
                  float amount14 = amount10 + amount12;
                  float amount15 = (float)Math.sqrt((double)(amount13 * amount13 + amount14 * amount14));
                  if (amount15 > 0.0F) {
                     float amount16 = amount15 / (2.0F * floatVal7);
                     if (amount16 > 0.0F && 1.0F / amount16 <= floatVal8) {
                        float amount17 = floatVal7 / amount16 / amount15;
                        Collection collection = list;
                        float[] floatVals = new float[]{floatVal3, floatVal3 + amount9, floatVal3 + amount13 * amount17, floatVal3 + amount11};
                        float[] floatVals2 = new float[]{floatVal4, floatVal4 + amount10, floatVal4 + amount14 * amount17, floatVal4 + amount12};
                        collection.add(this.createCcwPolygon(floatVals, floatVals2));
                        return;
                     }
                  }
               }

               Collection collection2 = list;
               float[] floatVals3 = new float[]{floatVal3, floatVal3 + amount9, floatVal3 + amount11};
               float[] floatVals4 = new float[]{floatVal4, floatVal4 + amount10, floatVal4 + amount12};
               collection2.add(this.createCcwPolygon(floatVals3, floatVals4));
            } else {
               float amount18 = (float)Math.atan2((double)amount10, (double)amount9);
               float amount19 = (float)Math.atan2((double)amount12, (double)amount11) - amount18;
               if ((double)amount19 > Math.PI) {
                  amount19 -= (float) (Math.PI * 2);
               }

               if ((double)amount19 < -Math.PI) {
                  amount19 += (float) (Math.PI * 2);
               }

               int index = RangesKt.coerceIn((int)((float)Math.ceil((double)(Math.abs(amount19) / this.computeArcAngleStep(floatVal7, floatVal9)))), 1, 64);
               float[] floatVals5 = new float[index + 2];
               float[] floatVals6 = new float[index + 2];
               floatVals5[0] = floatVal3;
               floatVals6[0] = floatVal4;
               int index2 = 0;
               for (; index2 <= index; index2++) {
                     float amount20 = amount18 + amount19 * (float)index2 / (float)index;
                     floatVals5[index2 + 1] = floatVal3 + floatVal7 * (float)Math.cos((double)amount20);
                     floatVals6[index2 + 1] = floatVal4 + floatVal7 * (float)Math.sin((double)amount20);
                                    }

               list.add(this.createCcwPolygon(floatVals5, floatVals6));
            }
         }
      }
   }

   private void appendStrokeCap(List list, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, int idx, float floatVal6) {
      if (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(idx, ComposeGraphics.strokeCapRound())) {
         list.add(this.buildCirclePolygon(floatVal3, floatVal4, floatVal5, floatVal6));
      } else if (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(idx, ComposeGraphics.strokeCapSquare())) {
         float amount = floatVal3 - floatVal;
         float amount2 = floatVal4 - floatVal2;
         float amount3 = (float)Math.sqrt((double)(amount * amount + amount2 * amount2));
         if (amount3 == 0.0F) {
            return;
         }

         float amount4 = amount / amount3 * floatVal5;
         float amount5 = amount2 / amount3 * floatVal5;
         Collection collection = list;
         float[] floatVals = new float[]{floatVal3 - amount5, floatVal3 - amount5 + amount4, floatVal3 + amount5 + amount4, floatVal3 + amount5};
         float[] floatVals2 = new float[]{floatVal4 + amount4, floatVal4 + amount4 + amount5, floatVal4 - amount4 + amount5, floatVal4 - amount4};
         collection.add(this.createCcwPolygon(floatVals, floatVals2));
      }
   }

   private Pair deduplicateVertices(PolygonContour polygonContour) {
      ArrayList list = new ArrayList(polygonContour.getCount());
      ArrayList list2 = new ArrayList(polygonContour.getCount());
      int idx = 0;

      for (int i = polygonContour.getCount(); idx < i; idx++) {
         float amount = polygonContour.getFactorArray()[idx];
         float amount2 = polygonContour.getPrimaryFactorArray()[idx];
         if (list.isEmpty() || KotlinReflectBridge.unboxFloat(CollectionsKt.last(list)) != amount || KotlinReflectBridge.unboxFloat(CollectionsKt.last(list2)) != amount2) {
            list.add(amount);
            list2.add(amount2);
         }
      }

      if (polygonContour.isEnabled()
         && list.size() > 1
         && KotlinReflectBridge.unboxFloat(CollectionsKt.first(list)) == KotlinReflectBridge.unboxFloat(CollectionsKt.last(list))
         && KotlinReflectBridge.unboxFloat(CollectionsKt.first(list2)) == KotlinReflectBridge.unboxFloat(CollectionsKt.last(list2))) {
         list.remove(list.size() - 1);
         list2.remove(list2.size() - 1);
      }

      return TuplesKt.to(CollectionsKt.toFloatArray(list), CollectionsKt.toFloatArray(list2));
   }

   private PolygonContour createCcwPolygon(float[] floatVals, float[] floatVals2) {
      float amount = 0.0F;
      int idx = 0;

      for (int i = floatVals.length; idx < i; idx++) {
         int index = (idx + 1) % floatVals.length;
         amount += floatVals[idx] * floatVals2[index] - floatVals[index] * floatVals2[idx];
      }

      if (amount < 0.0F) {
         ArraysKt.reverse(floatVals);
         ArraysKt.reverse(floatVals2);
      }

      return new PolygonContour(floatVals, floatVals2, floatVals.length, true);
   }
}
