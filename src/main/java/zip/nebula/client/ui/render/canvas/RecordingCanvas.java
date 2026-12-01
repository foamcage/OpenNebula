package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Vertices;
import java.util.Arrays;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.font.GlyphRun;

import zip.nebula.client.ui.render.world.ComposeGraphicsConversions;
import zip.nebula.client.ui.render.world.NebulaGraphicsLayer;
public final class RecordingCanvas extends NebulaCanvasBase {
   public final CanvasDisplayList displayList;
   public final Function0 onRecordCallback;

   @Override
   public void drawPath(Path path, Paint paint) {
      NebulaPath nebulaPath = ((NebulaPath)path).getNebulaPath();
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawPath(nebulaPath, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawArc(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, boolean flag, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawArc(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, flag, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawRect(floatVal, floatVal2, floatVal3, floatVal4, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawOval(float floatVal, float floatVal2, float floatVal3, float floatVal4, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawOval(floatVal, floatVal2, floatVal3, floatVal4, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void clipPath_mtrdD_E(Path path, int idx) {
      NebulaPath nebulaPath = ((NebulaPath)path).getNebulaPath();
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayClipPath(nebulaPath, idx, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawLine_Wko1d7g(long longVal, long longVal2, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawLine(longVal, longVal2, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawCircle_9KIMszo(long longVal, float floatVal, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawCircle(longVal, floatVal, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawImage_d_4ec7I(ImageBitmap imageBitmap, long longVal, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawImage(imageBitmap, longVal, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawImageRect_HPBpro0(ImageBitmap imageBitmap, long longVal, long longVal2, long longVal3, long longVal4, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawImageRect(imageBitmap, longVal, longVal2, longVal3, longVal4, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void concat_58bKbWc(float[] floatVals) {
      float[] floatVals2 = ComposeGraphicsReflectBridge.Matrix_constructor_impl(Arrays.copyOf(floatVals, floatVals.length));
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayConcatMatrix(floatVals2, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawVertices_TPEHhCM(Vertices vertices, int idx, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawVertices(vertices, idx, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void clipRect_N_I0leg(float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx) {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayClipRect(floatVal, floatVal2, floatVal3, floatVal4, idx, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawRoundRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawRoundRect(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   public static final Unit replayDrawText(GlyphRun glyphRun, float floatVal, float floatVal2, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawGlyphRun(glyphRun, floatVal, floatVal2, nebulaPaint);
      return Unit.INSTANCE;
   }

   @Override
   public void drawBlurredRect(Rect rect, float floatVal, float floatVal2, float floatVal3) {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayBackdropBlur(rect, floatVal, floatVal2, floatVal3, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   public static final Unit replayDrawRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawRect(floatVal, floatVal2, floatVal3, floatVal4, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replayClipPath(NebulaPath nebulaPath, int idx, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.clipPath_mtrdD_E(nebulaPath, idx);
      return Unit.INSTANCE;
   }

   public static final Unit replaySaveLayer(Rect rect, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.saveLayer(rect, nebulaPaint);
      return Unit.INSTANCE;
   }

   @Override
   public void drawGlyphRun(GlyphRun glyphRun, float floatVal, float floatVal2, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawText(glyphRun, floatVal, floatVal2, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void translate(float floatVal, float floatVal2) {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayTranslate(floatVal, floatVal2, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   public static final Unit replayDrawCircle(long longVal, float floatVal, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawCircle_9KIMszo(longVal, floatVal, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawOval(float floatVal, float floatVal2, float floatVal3, float floatVal4, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawOval(floatVal, floatVal2, floatVal3, floatVal4, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replayCustomLayer(Rect rect, Function1 callback, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawCustomLayer(rect, callback);
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawPath(NebulaPath nebulaPath, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawPath(nebulaPath, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit noopCallback() {
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawImageRect(ImageBitmap imageBitmap, long longVal, long longVal2, long longVal3, long longVal4, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawImageRect_HPBpro0(imageBitmap, longVal, longVal2, longVal3, longVal4, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawLine(long longVal, long longVal2, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawLine_Wko1d7g(longVal, longVal2, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replaySave(NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.save();
      return Unit.INSTANCE;
   }

   private void recordCommand(Function1 callback) {
      this.displayList.addCommand(callback);
      this.onRecordCallback.invoke();
   }

   public static final Unit replayDrawArc(
      float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, boolean flag, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase
   ) {
      nebulaCanvasBase.drawArc(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, flag, nebulaPaint);
      return Unit.INSTANCE;
   }

   @Override
   public void drawCustomLayer(Rect rect, Function1 callback) {
      this.displayList.markRequiresOffscreen();
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayCustomLayer(rect, callback, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void drawGraphicsLayer(NebulaGraphicsLayer nebulaGraphicsLayer) {
      this.displayList.addChildLayer(nebulaGraphicsLayer);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayDrawChildLayer(nebulaGraphicsLayer, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void saveLayer(Rect rect, Paint paint) {
      NebulaPaint nebulaPaint = this.snapshotPaint(paint);
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replaySaveLayer(rect, nebulaPaint, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   public static final Unit replayBackdropBlur(Rect rect, float floatVal, float floatVal2, float floatVal3, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawBlurredRect(rect, floatVal, floatVal2, floatVal3);
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawRoundRect(
      float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase
   ) {
      nebulaCanvasBase.drawRoundRect(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replayRotate(float floatVal, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.rotate(floatVal);
      return Unit.INSTANCE;
   }

   public RecordingCanvas(CanvasDisplayList displayList2, Function0 onRecordCallback2) {
      this.displayList = displayList2;
      this.onRecordCallback = onRecordCallback2;
   }

   public RecordingCanvas(CanvasDisplayList canvasDisplayList, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         action = ((kotlin.jvm.functions.Function0) RecordingCanvas::noopCallback);
      }

      this(canvasDisplayList, action);
   }

   @Override
   public void scale(float floatVal, float floatVal2) {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayScale(floatVal, floatVal2, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void save() {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replaySave((NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void rotate(float floatVal) {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayRotate(floatVal, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void restore() {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replayRestore((NebulaCanvasBase) nebulaCanvasBase)));
   }

   @Override
   public void skew(float floatVal, float floatVal2) {
      this.recordCommand(((kotlin.jvm.functions.Function1) nebulaCanvasBase -> RecordingCanvas.replaySkew(floatVal, floatVal2, (NebulaCanvasBase) nebulaCanvasBase)));
   }

   public static final Unit replayRestore(NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.restore();
      return Unit.INSTANCE;
   }

   public static final Unit replaySkew(float floatVal, float floatVal2, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.skew(floatVal, floatVal2);
      return Unit.INSTANCE;
   }

   private NebulaPaint snapshotPaint(Paint paint) {
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint).getNebulaPaint();
      this.displayList.recordBlendMode(nebulaPaint.getBlendMode_0nO6VwU());
      return nebulaPaint;
   }

   public static final Unit replayScale(float floatVal, float floatVal2, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.scale(floatVal, floatVal2);
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawChildLayer(NebulaGraphicsLayer nebulaGraphicsLayer, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawGraphicsLayer(nebulaGraphicsLayer);
      return Unit.INSTANCE;
   }

   public static final Unit replayTranslate(float floatVal, float floatVal2, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.translate(floatVal, floatVal2);
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawVertices(Vertices vertices, int idx, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawVertices_TPEHhCM(vertices, idx, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replayDrawImage(ImageBitmap imageBitmap, long longVal, NebulaPaint nebulaPaint, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.drawImage_d_4ec7I(imageBitmap, longVal, nebulaPaint);
      return Unit.INSTANCE;
   }

   public static final Unit replayClipRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.clipRect_N_I0leg(floatVal, floatVal2, floatVal3, floatVal4, idx);
      return Unit.INSTANCE;
   }

   public static final Unit replayConcatMatrix(float[] floatVals, NebulaCanvasBase nebulaCanvasBase) {
      nebulaCanvasBase.concat_58bKbWc(floatVals);
      return Unit.INSTANCE;
   }

   public RecordingCanvas(CanvasDisplayList canvasDisplayList) {
      this(canvasDisplayList, (kotlin.jvm.functions.Function0) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
