package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PointMode;
import androidx.compose.ui.graphics.Vertices;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.ui.compose.adapter.CanvasAdapter;
import zip.nebula.client.ui.font.GlyphRun;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.world.NebulaGraphicsLayer;
public abstract class NebulaCanvasBase extends CanvasAdapter {

   @Override
   public void drawPath(Path path, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawPath(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   @Override
   public void drawArc(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, boolean flag, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawArc(FFFFFFZLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   @Override
   public void drawArc(Rect rect, float floatVal, float floatVal2, boolean flag, Paint paint) {
      super.drawArc(rect, floatVal, floatVal2, flag, paint);
   }

   @Override
   public void drawRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawRect(FFFFLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   @Override
   public void drawRect(Rect rect, Paint paint) {
      super.drawRect(rect, paint);
   }

   @Override
   public void drawOval(float floatVal, float floatVal2, float floatVal3, float floatVal4, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawOval(FFFFLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   @Override
   public void drawOval(Rect rect, Paint paint) {
      super.drawOval(rect, paint);
   }

   public void clipPath_mtrdD_E(Path path, int idx) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.clipPath-mtrdD-E(Landroidx/compose/ui/graphics/Path;I)V is abstract"
      );
   }

   public void drawRawPoints_O7TthRY(int idx, float[] floatVals, Paint paint) {
      int index = floatVals.length / 2;
      if (ComposeGraphicsReflectBridge.PointMode_equals_impl0(idx, ComposeGraphicsReflectBridge.PointMode$Companion_getPoints_r_lszbg(PointMode.Companion))) {
         for (int i = 0; i < index; i++) {
            float amount = floatVals[i * 2];
            float amount2 = floatVals[i * 2 + 1];
            long val = (long)Float.floatToRawIntBits(amount);
            long val2 = (long)Float.floatToRawIntBits(amount2);
            long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
            amount = floatVals[i * 2];
            amount2 = floatVals[i * 2 + 1];
            val = (long)Float.floatToRawIntBits(amount);
            val2 = (long)Float.floatToRawIntBits(amount2);
            this.drawLine_Wko1d7g(val3, ComposeUnits.offset(val << 32 | val2 & 4294967295L), paint);
         }
      } else if (ComposeGraphicsReflectBridge.PointMode_equals_impl0(idx, ComposeGraphicsReflectBridge.PointMode$Companion_getLines_r_lszbg(PointMode.Companion))) {
         int index2 = 0;

         for (int j = index / 2; index2 < j; index2++) {
            float amount3 = floatVals[index2 * 4];
            float amount4 = floatVals[index2 * 4 + 1];
            long val4 = (long)Float.floatToRawIntBits(amount3);
            long val5 = (long)Float.floatToRawIntBits(amount4);
            long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
            amount3 = floatVals[index2 * 4 + 2];
            amount4 = floatVals[index2 * 4 + 3];
            val4 = (long)Float.floatToRawIntBits(amount3);
            val5 = (long)Float.floatToRawIntBits(amount4);
            this.drawLine_Wko1d7g(val6, ComposeUnits.offset(val4 << 32 | val5 & 4294967295L), paint);
         }
      } else {
         int index3 = 0;

         for (int k = index - 1; index3 < k; index3++) {
            float amount5 = floatVals[index3 * 2];
            float amount6 = floatVals[index3 * 2 + 1];
            long val7 = (long)Float.floatToRawIntBits(amount5);
            long val8 = (long)Float.floatToRawIntBits(amount6);
            long val9 = ComposeUnits.offset(val7 << 32 | val8 & 4294967295L);
            amount5 = floatVals[index3 * 2 + 2];
            amount6 = floatVals[index3 * 2 + 3];
            val7 = (long)Float.floatToRawIntBits(amount5);
            val8 = (long)Float.floatToRawIntBits(amount6);
            this.drawLine_Wko1d7g(val9, ComposeUnits.offset(val7 << 32 | val8 & 4294967295L), paint);
         }
      }
   }

   public void drawLine_Wko1d7g(long longVal, long longVal2, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawLine-Wko1d7g(JJLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   public void drawCircle_9KIMszo(long longVal, float floatVal, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawCircle-9KIMszo(JFLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   public void drawImage_d_4ec7I(ImageBitmap imageBitmap, long longVal, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawImage-d-4ec7I(Landroidx/compose/ui/graphics/ImageBitmap;JLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   public void drawImageRect_HPBpro0(ImageBitmap imageBitmap, long longVal, long longVal2, long longVal3, long longVal4, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawImageRect-HPBpro0(Landroidx/compose/ui/graphics/ImageBitmap;JJJJLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   public void drawPoints_O7TthRY(int idx, List list, Paint paint) {
      float[] floatVals = new float[list.size() * 2];
      Iterable iterable = list;
      int index = 0;

      for (Object item : iterable) {
         int index2 = index++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         long val = ComposeUnits.offsetUnbox((Offset)item);
         int index3 = index2 * 2;
         int index4 = (int)(val >> 32);
         floatVals[index3] = Float.intBitsToFloat(index4);
         index3 = index2 * 2 + 1;
         index4 = (int)(val & 4294967295L);
         floatVals[index3] = Float.intBitsToFloat(index4);
      }

      this.drawRawPoints_O7TthRY(idx, floatVals, paint);
   }

   public void concat_58bKbWc(float[] floatVals) {
      throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.concat-58bKbWc([F)V is abstract");
   }

   public void clipRect_mtrdD_E(Rect rect, int idx) {
      KotlinReflectBridge.super_Canvas_clipRect_mtrdD_E(this, rect, idx);
   }

   public void drawVertices_TPEHhCM(Vertices vertices, int idx, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawVertices-TPEHhCM(Landroidx/compose/ui/graphics/Vertices;ILandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   public void clipRect_N_I0leg(float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.clipRect-N_I0leg(FFFFI)V is abstract"
      );
   }

   @Override
   public void drawRoundRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.drawRoundRect(FFFFFFLandroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   public abstract void drawBlurredRect(Rect rect, float floatVal, float floatVal2, float floatVal3);

   public abstract void drawGlyphRun(GlyphRun glyphRun, float floatVal, float floatVal2, Paint paint);

   @Override
   public void translate(float floatVal, float floatVal2) {
      throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.translate(FF)V is abstract");
   }

   public abstract void drawCustomLayer(Rect rect, Function1 callback);

   public abstract void drawGraphicsLayer(NebulaGraphicsLayer nebulaGraphicsLayer);

   @Override
   public void drawArcRad(Rect rect, float floatVal, float floatVal2, boolean flag, Paint paint) {
      super.drawArcRad(rect, floatVal, floatVal2, flag, paint);
   }

   @Override
   public void disableZ() {
   }

   @Override
   public void enableZ() {
   }

   @Override
   public void saveLayer(Rect rect, Paint paint) {
      throw new AbstractMethodError(
         "Method zip/nebula/client/ui/render/NebulaCanvasBase.saveLayer(Landroidx/compose/ui/geometry/Rect;Landroidx/compose/ui/graphics/Paint;)V is abstract"
      );
   }

   @Override
   public void skewRad(float floatVal, float floatVal2) {
      super.skewRad(floatVal, floatVal2);
   }

   @Override
   public void scale(float floatVal, float floatVal2) {
      throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.scale(FF)V is abstract");
   }

   @Override
   public void save() {
      throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.save()V is abstract");
   }

   @Override
   public void rotate(float floatVal) {
      throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.rotate(F)V is abstract");
   }

   @Override
   public void restore() {
      throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.restore()V is abstract");
   }

   @Override
   public void skew(float floatVal, float floatVal2) {
      throw new AbstractMethodError("Method zip/nebula/client/ui/render/NebulaCanvasBase.skew(FF)V is abstract");
   }
}
