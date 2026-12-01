package zip.nebula.client.ui.render.canvas;

import androidx.compose.ui.graphics.PathIterator.ConicEvaluation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;

import zip.nebula.client.ui.render.world.PolygonContour;
public final class PathFlattener {
   public static final PathFlattener INSTANCE = new PathFlattener();

   private static final void appendPoint(IntRef intRef, ObjectRef objectRef, ObjectRef objectRef2, float floatVal, float floatVal2) {
      if (intRef.element == ((float[])objectRef.element).length) {
         objectRef.element = Arrays.copyOf((float[])objectRef.element, intRef.element * 2);
         objectRef2.element = Arrays.copyOf((float[])objectRef2.element, intRef.element * 2);
      }

      ((float[])objectRef.element)[intRef.element] = floatVal;
      ((float[])objectRef2.element)[intRef.element] = floatVal2;
      int idx = intRef.element++;
   }

   public static List flattenWithDefaults(PathFlattener pathFlattener, NebulaPath nebulaPath, float floatVal, Function1 callback, int idx, Object obj) {
      if ((idx & 4) != 0) {
         callback = null;
      }

      return pathFlattener.flatten(nebulaPath, floatVal, callback);
   }

   private int computeSubdivisions(float floatVal, float floatVal2) {
      return floatVal <= floatVal2 ? 1 : RangesKt.coerceIn((int)((float)Math.ceil((double)((float)Math.sqrt((double)(floatVal / floatVal2))))), 1, 256);
   }

   public final List flatten(NebulaPath nebulaPath, float floatVal, Function1 callback) {
      ArrayList list = new ArrayList();
      ObjectRef objectRef = new ObjectRef();
      objectRef.element = new float[64];
      ObjectRef objectRef2 = new ObjectRef();
      objectRef2.element = new float[64];
      IntRef intRef = new IntRef();
      float[] floatVals = new float[8];
      NebulaPathIterator nebulaPathIterator = new NebulaPathIterator(nebulaPath, ConicEvaluation.AsQuadratics, floatVal);

      label53:
      while (nebulaPathIterator.hasNext()) {
         androidx.compose.ui.graphics.PathSegment.Type type = nebulaPathIterator.next(floatVals, 0);
         if (callback != null) {
            callback.invoke(floatVals);
         }

         switch (type) {
            case Move:
               flushContour(intRef, list, objectRef, objectRef2, false);
               appendPoint(intRef, objectRef, objectRef2, floatVals[0], floatVals[1]);
               break;
            case Line:
               if (intRef.element == 0) {
                  appendPoint(intRef, objectRef, objectRef2, floatVals[0], floatVals[1]);
               }

               appendPoint(intRef, objectRef, objectRef2, floatVals[2], floatVals[3]);
               break;
            case Quadratic:
               if (intRef.element == 0) {
                  appendPoint(intRef, objectRef, objectRef2, floatVals[0], floatVals[1]);
               }

               float amount = floatVals[0] - (float)2 * floatVals[2] + floatVals[4];
               float amount2 = floatVals[1] - (float)2 * floatVals[3] + floatVals[5];
               int idx = this.computeSubdivisions((float)Math.sqrt((double)(amount * amount + amount2 * amount2)) * 0.25F, floatVal);
               int index = 1;
               if (index > idx) {
                  break;
               }

               while (true) {
                  float amount3 = (float)index / (float)idx;
                  float amount4 = (float)1 - amount3;
                  appendPoint(
                     intRef,
                     objectRef,
                     objectRef2,
                     amount4 * amount4 * floatVals[0] + (float)2 * amount4 * amount3 * floatVals[2] + amount3 * amount3 * floatVals[4],
                     amount4 * amount4 * floatVals[1] + (float)2 * amount4 * amount3 * floatVals[3] + amount3 * amount3 * floatVals[5]
                  );
                  if (index == idx) {
                     continue label53;
                  }

                  index++;
               }
            case Cubic:
               if (intRef.element == 0) {
                  appendPoint(intRef, objectRef, objectRef2, floatVals[0], floatVals[1]);
               }

               float amount5 = floatVals[0] - (float)2 * floatVals[2] + floatVals[4];
               float amount6 = floatVals[1] - (float)2 * floatVals[3] + floatVals[5];
               float amount7 = floatVals[2] - (float)2 * floatVals[4] + floatVals[6];
               float amount8 = floatVals[3] - (float)2 * floatVals[5] + floatVals[7];
               float amount9 = Math.max((float)Math.sqrt((double)(amount5 * amount5 + amount6 * amount6)), (float)Math.sqrt((double)(amount7 * amount7 + amount8 * amount8)))
                  * 0.75F;
               int index2 = this.computeSubdivisions(amount9, floatVal);
               int index3 = 1;
               if (index3 > index2) {
                  break;
               }

               while (true) {
                  float amount10 = (float)index3 / (float)index2;
                  float amount11 = (float)1 - amount10;
                  float amount12 = amount11 * amount11 * amount11;
                  float amount13 = (float)3 * amount11 * amount11 * amount10;
                  float amount14 = (float)3 * amount11 * amount10 * amount10;
                  float amount15 = amount10 * amount10 * amount10;
                  appendPoint(
                     intRef,
                     objectRef,
                     objectRef2,
                     amount12 * floatVals[0] + amount13 * floatVals[2] + amount14 * floatVals[4] + amount15 * floatVals[6],
                     amount12 * floatVals[1] + amount13 * floatVals[3] + amount14 * floatVals[5] + amount15 * floatVals[7]
                  );
                  if (index3 == index2) {
                     continue label53;
                  }

                  index3++;
               }
            case Close:
               flushContour(intRef, list, objectRef, objectRef2, true);
         }
      }

      flushContour(intRef, list, objectRef, objectRef2, false);
      return list;
   }

   private static final void flushContour(IntRef intRef, ArrayList list, ObjectRef objectRef, ObjectRef objectRef2, boolean flag) {
      if (intRef.element > 1 || intRef.element == 1 && flag) {
         list.add(
            new PolygonContour(Arrays.copyOf((float[])objectRef.element, intRef.element), Arrays.copyOf((float[])objectRef2.element, intRef.element), intRef.element, flag)
         );
      }

      intRef.element = 0;
   }

   
}
