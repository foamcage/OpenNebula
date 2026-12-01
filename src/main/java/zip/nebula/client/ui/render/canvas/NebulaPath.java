package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.geometry.RoundRect;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Path.Direction;
import androidx.compose.ui.graphics.PathFillType;
import androidx.compose.ui.graphics.PathIterator;
import androidx.compose.ui.graphics.PathIterator.ConicEvaluation;
import java.util.Arrays;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ReplaceWith;
import kotlin.TuplesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PathAdapter;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class NebulaPath extends PathAdapter {
   public static final NebulaPath.CompanionHandler COMPANION = new NebulaPath.CompanionHandler(null);
   public byte[] rect = new byte[16];
   public int counter;
   public float[] scaleArray = new float[32];
   public int activeCounter;
   public long lastTimestamp;
   public NebulaPath.PathOpConstants pathOpConstants;
   public float threshold;
   public float activeThreshold;
   public boolean enabled = true;
   public int currentCounter = ComposeGraphicsReflectBridge.PathFillType$Companion_getNonZero_Rg_k1Os(PathFillType.Companion);
   public PathGeometryKey component;
   public long activeLastTimestamp = -1L;
   public static long currentLastTimestamp = 1L;

   public void translate_k_4lQ0M(long longVal) {
      int idx = 0;

      for (int i = this.activeCounter; idx < i; idx++) {
         float[] scaleArray2 = this.scaleArray;
         int index = idx * 2;
         float amount = scaleArray2[index];
         int index2 = (int)(longVal >> 32);
         scaleArray2[index] = amount + Float.intBitsToFloat(index2);
         scaleArray2 = this.scaleArray;
         index = idx * 2 + 1;
         amount = scaleArray2[index];
         index2 = (int)(longVal & 4294967295L);
         scaleArray2[index] = amount + Float.intBitsToFloat(index2);
      }

      int index3 = (int)(longVal >> 32);
      this.threshold = this.threshold + Float.intBitsToFloat(index3);
      index3 = (int)(longVal & 4294967295L);
      this.activeThreshold = this.activeThreshold + Float.intBitsToFloat(index3);
      NebulaPath.PathOpConstants pathOpConstants2 = this.pathOpConstants;

      this.pathOpConstants = switch ((Object) (pathOpConstants2)) {
         case null -> null;
         case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Rectangle _ -> (NebulaPath.PathOpConstants)(
         new NebulaPath.PathOpConstants.Rectangle(ComposeTextUnitReflectBridge.Rect_translate_k_4lQ0M(((NebulaPath.PathOpConstants.Rectangle)pathOpConstants2).getRect(), longVal))
      );
         case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Rounded _ -> {
            RoundRect roundRect = ((NebulaPath.PathOpConstants.Rounded)pathOpConstants2).getRoundRect();
            float left = roundRect.getLeft();
            int index4 = (int)(longVal >> 32);
            left += Float.intBitsToFloat(index4);
            float top = roundRect.getTop();
            index4 = (int)(longVal & 4294967295L);
            top += Float.intBitsToFloat(index4);
            float right = roundRect.getRight();
            index4 = (int)(longVal >> 32);
            right += Float.intBitsToFloat(index4);
            float bottom = roundRect.getBottom();
            index4 = (int)(longVal & 4294967295L);
            RoundRect roundRect2 = KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", left, top, right, bottom + Float.intBitsToFloat(index4), ComposeUnits.roundRectTopLeftCornerRadius(roundRect), ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect), ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect), ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect), null);
            yield new NebulaPath.PathOpConstants.Rounded(roundRect2);
         }
         case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Oval _ -> (NebulaPath.PathOpConstants)(
         new NebulaPath.PathOpConstants.Oval(ComposeTextUnitReflectBridge.Rect_translate_k_4lQ0M(((NebulaPath.PathOpConstants.Oval)pathOpConstants2).getRect(), longVal))
      );
         default -> throw new NoWhenBranchMatchedException();
      };
      this.updateNebulaPathSafe();
   }

   private void handleByteVal(byte byteVal) {
      if (this.counter == this.rect.length) {
         this.rect = Arrays.copyOf(this.rect, this.rect.length * 2);
      }

      byte[] rect2 = this.rect;
      int idx = this.counter++;
      rect2[idx] = byteVal;
   }

   private void handleNebulaPath(float threshold2, float activeThreshold2) {
      if (this.counter > 0 && this.rect[this.counter - 1] == 0) {
         this.scaleArray[this.activeCounter * 2 - 2] = threshold2;
         this.scaleArray[this.activeCounter * 2 - 1] = activeThreshold2;
      } else {
         this.handleByteVal((byte)0);
         this.handleNebulaPathSafe(threshold2, activeThreshold2);
      }

      this.threshold = threshold2;
      this.activeThreshold = activeThreshold2;
      this.enabled = false;
   }

   public final float[] getScaleArray() {
      return this.scaleArray;
   }

   public final Pair getPairValue() {
      return this.counter != 0 && this.activeCounter != 0 ? TuplesKt.to(this.scaleArray[this.activeCounter * 2 - 2], this.scaleArray[this.activeCounter * 2 - 1]) : null;
   }

   public void addOval(Rect rect2) {
      this.addOval(rect2, Direction.Clockwise);
   }

   @Override
   public void addOval(Rect rect2, Direction direction) {
      boolean flag = this.counter == 0;
      long val = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect2);
      int idx = (int)(val >> 32);
      int index = 0;
      float amount = Float.intBitsToFloat(idx);
      long val2 = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect2);
      index = (int)(val2 & 4294967295L);
      float amount2 = Float.intBitsToFloat(index);
      float amount3 = (rect2.getRight() - rect2.getLeft()) / 2.0F;
      float amount4 = (rect2.getBottom() - rect2.getTop()) / 2.0F;
      this.handleNebulaPath(amount + amount3, amount2);
      this.handleNebulaPath(amount, amount2, amount3, amount4, 0.0, direction == Direction.Clockwise ? Math.PI * 2 : -Math.PI * 2);
      this.updateNebulaPath();
      this.pathOpConstants = flag ? new NebulaPath.PathOpConstants.Oval(rect2) : null;
      this.updateNebulaPathSafe();
   }

   @Override
   public void lineTo(float floatVal, float floatVal2) {
      this.pathOpConstants = null;
      this.updateNebulaPathNow();
      this.handleByteVal((byte)1);
      this.handleNebulaPathSafe(floatVal, floatVal2);
      this.updateNebulaPathSafe();
   }

   public void addRect(Rect rect2) {
      this.addRect(rect2, Direction.Clockwise);
   }

   @Override
   public void addRect(Rect rect2, Direction direction) {
      boolean flag = this.counter == 0;
      this.handleNebulaPath(rect2.getLeft(), rect2.getTop());
      if (direction == Direction.Clockwise) {
         this.handleNebulaPathNow(rect2.getRight(), rect2.getTop());
         this.handleNebulaPathNow(rect2.getRight(), rect2.getBottom());
         this.handleNebulaPathNow(rect2.getLeft(), rect2.getBottom());
      } else {
         this.handleNebulaPathNow(rect2.getLeft(), rect2.getBottom());
         this.handleNebulaPathNow(rect2.getRight(), rect2.getBottom());
         this.handleNebulaPathNow(rect2.getRight(), rect2.getTop());
      }

      this.updateNebulaPath();
      this.pathOpConstants = flag ? new NebulaPath.PathOpConstants.Rectangle(rect2) : null;
      this.updateNebulaPathSafe();
   }

   private float resolveNebulaPath() {
      return this.activeCounter == 0 ? 0.0F : this.scaleArray[this.activeCounter * 2 - 1];
   }

   public final void setNebulaPath(NebulaPath nebulaPath) {
      this.rect = Arrays.copyOf(nebulaPath.rect, Math.max(nebulaPath.counter, 16));
      this.counter = nebulaPath.counter;
      this.scaleArray = Arrays.copyOf(nebulaPath.scaleArray, Math.max(nebulaPath.activeCounter * 2, 32));
      this.activeCounter = nebulaPath.activeCounter;
      this.threshold = nebulaPath.threshold;
      this.activeThreshold = nebulaPath.activeThreshold;
      this.enabled = nebulaPath.enabled;
      this.pathOpConstants = nebulaPath.pathOpConstants;
      this.setFillType_oQ8Xj4U(nebulaPath.getFillType_Rg_k1Os());
      this.updateNebulaPathSafe();
   }

   public boolean op_N5in7k0(Path path, Path path2, int idx) {
      return PathBooleanOps.INSTANCE.performBooleanOp(this, (NebulaPath)path, (NebulaPath)path2, idx);
   }

   public void transform_58bKbWc(float[] floatVals) {
      float[] floatVals2 = floatVals;
      int idx = 0;

      for (int i = this.activeCounter; idx < i; idx++) {
         float amount = this.scaleArray[idx * 2];
         float amount2 = this.scaleArray[idx * 2 + 1];
         float amount3 = floatVals2[3] * amount + floatVals2[7] * amount2 + floatVals2[15];
         float amount4 = amount3 == 0.0F ? 1.0F : 1.0F / amount3;
         this.scaleArray[idx * 2] = (floatVals2[0] * amount + floatVals2[4] * amount2 + floatVals2[12]) * amount4;
         this.scaleArray[idx * 2 + 1] = (floatVals2[1] * amount + floatVals2[5] * amount2 + floatVals2[13]) * amount4;
      }

      this.pathOpConstants = null;
      this.updateNebulaPathSafe();
   }

   private void handleNebulaPath(float floatVal, float floatVal2, float floatVal3, float floatVal4, double doubleVal, double doubleVal2) {
      if (doubleVal2 != 0.0) {
         int idx = RangesKt.coerceAtLeast((int)Math.ceil(Math.abs(doubleVal2) / (Math.PI / 2) - 1.0E-6), 1);
         double value = doubleVal2 / (double)idx;
         double value2 = 1.3333333333333333 * Math.tan(value / (double)4);
         double value3 = doubleVal;

         for (int i = 0; i < idx; i++) {
            double value4 = value3 + value;
            double value5 = Math.cos(value3);
            double value6 = Math.sin(value3);
            double value7 = Math.cos(value4);
            double value8 = Math.sin(value4);
            this.handleByteVal((byte)3);
            this.handleNebulaPathSafe((float)((double)floatVal + (double)floatVal3 * (value5 - value2 * value6)), (float)((double)floatVal2 + (double)floatVal4 * (value6 + value2 * value5)));
            this.handleNebulaPathSafe((float)((double)floatVal + (double)floatVal3 * (value7 + value2 * value8)), (float)((double)floatVal2 + (double)floatVal4 * (value8 - value2 * value7)));
            this.handleNebulaPathSafe((float)((double)floatVal + (double)floatVal3 * value7), (float)((double)floatVal2 + (double)floatVal4 * value8));
            value3 = value4;
         }
      }
   }

   private void updateNebulaPath() {
      this.handleByteVal((byte)4);
      this.enabled = true;
   }

   public final byte[] getRect() {
      return this.rect;
   }

   @Override
   public void addArc(Rect rect2, float floatVal, float floatVal2) {
      if (Math.abs(floatVal2) >= 360.0F) {
         this.addOval(rect2, floatVal2 > 0.0F ? Direction.Clockwise : Direction.CounterClockwise);
      } else {
         this.arcTo(rect2, floatVal, floatVal2, true);
      }
   }

   @Override
   public void cubicTo(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6) {
      this.pathOpConstants = null;
      this.updateNebulaPathNow();
      this.handleByteVal((byte)3);
      this.handleNebulaPathSafe(floatVal, floatVal2);
      this.handleNebulaPathSafe(floatVal3, floatVal4);
      this.handleNebulaPathSafe(floatVal5, floatVal6);
      this.updateNebulaPathSafe();
   }

   @Override
   public void arcToRad(Rect rect2, float floatVal, float floatVal2, boolean flag) {
      super.arcToRad(rect2, floatVal, floatVal2, flag);
   }

   @Override
   public boolean isConvex() {
      return this.pathOpConstants != null;
   }

   @Override
   public void addArcRad(Rect rect2, float floatVal, float floatVal2) {
      this.addArc(rect2, (float)Math.toDegrees((double)floatVal), (float)Math.toDegrees((double)floatVal2));
   }

   @Override
   public void arcTo(Rect rect2, float floatVal, float floatVal2, boolean flag) {
      this.pathOpConstants = null;
      double value = Math.toRadians((double)floatVal);
      long val = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect2);
      int idx = (int)(val >> 32);
      int index = 0;
      float amount = Float.intBitsToFloat(idx);
      long val2 = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect2);
      index = (int)(val2 & 4294967295L);
      float amount2 = Float.intBitsToFloat(index);
      float amount3 = (rect2.getRight() - rect2.getLeft()) / 2.0F;
      float amount4 = (rect2.getBottom() - rect2.getTop()) / 2.0F;
      float amount5 = amount + amount3 * (float)Math.cos(value);
      float amount6 = amount2 + amount4 * (float)Math.sin(value);
      if (flag || this.enabled || this.counter == 0) {
         this.handleNebulaPath(amount5, amount6);
      } else if (amount5 != this.resolveNebulaPathNow() || amount6 != this.resolveNebulaPath()) {
         this.handleByteVal((byte)1);
         this.handleNebulaPathSafe(amount5, amount6);
      }

      this.handleNebulaPath(amount, amount2, amount3, amount4, value, Math.toRadians((double)floatVal2));
      this.updateNebulaPathSafe();
   }

   @Override
   public void quadraticTo(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      this.pathOpConstants = null;
      this.updateNebulaPathNow();
      this.handleByteVal((byte)2);
      this.handleNebulaPathSafe(floatVal, floatVal2);
      this.handleNebulaPathSafe(floatVal3, floatVal4);
      this.updateNebulaPathSafe();
   }

   public int getFillType_Rg_k1Os() {
      return this.currentCounter;
   }

   @Override
   public void relativeMoveTo(float floatVal, float floatVal2) {
      this.moveTo(this.resolveNebulaPathNow() + floatVal, this.resolveNebulaPath() + floatVal2);
   }

   @Deprecated(
      message = "Use quadraticTo() instead",
      replaceWith = @ReplaceWith(
         expression = "quadraticTo(x1, y1, x2, y2)",
         imports = {}
      )
   )
   @Override
   public void quadraticBezierTo(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      this.quadraticTo(floatVal, floatVal2, floatVal3, floatVal4);
   }

   @Deprecated(
      message = "Use relativeQuadraticTo() instead",
      replaceWith = @ReplaceWith(
         expression = "relativeQuadraticTo(dx1, dy1, dx2, dy2)",
         imports = {}
      )
   )
   @Override
   public void relativeQuadraticBezierTo(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      this.relativeQuadraticTo(floatVal, floatVal2, floatVal3, floatVal4);
   }

   @Override
   public void relativeCubicTo(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6) {
      float amount = this.resolveNebulaPathNow();
      float amount2 = this.resolveNebulaPath();
      this.cubicTo(amount + floatVal, amount2 + floatVal2, amount + floatVal3, amount2 + floatVal4, amount + floatVal5, amount2 + floatVal6);
   }

   public void setFillType_oQ8Xj4U(int currentCounter2) {
      this.currentCounter = currentCounter2;
      this.updateNebulaPathSafe();
   }

   @Override
   public void relativeLineTo(float floatVal, float floatVal2) {
      this.lineTo(this.resolveNebulaPathNow() + floatVal, this.resolveNebulaPath() + floatVal2);
   }

   @Override
   public void relativeQuadraticTo(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      float amount = this.resolveNebulaPathNow();
      float amount2 = this.resolveNebulaPath();
      this.quadraticTo(amount + floatVal, amount2 + floatVal2, amount + floatVal3, amount2 + floatVal4);
   }

   public void addPath_Uv8p0NA(Path path, long longVal) {
      NebulaPath nebulaPath = (NebulaPath)path;
      this.pathOpConstants = null;
      int idx = 0;

      for (int i = nebulaPath.counter; idx < i; idx++) {
         this.handleByteVal(nebulaPath.rect[idx]);
      }

      idx = 0;

      for (int j = nebulaPath.activeCounter; idx < j; idx++) {
         float amount = nebulaPath.scaleArray[idx * 2];
         int index = (int)(longVal >> 32);
         amount += Float.intBitsToFloat(index);
         float amount2 = nebulaPath.scaleArray[idx * 2 + 1];
         index = (int)(longVal & 4294967295L);
         this.handleNebulaPathSafe(amount, amount2 + Float.intBitsToFloat(index));
      }

      if (nebulaPath.counter > 0) {
         this.enabled = nebulaPath.enabled;
         int index2 = (int)(longVal >> 32);
         this.threshold = nebulaPath.threshold + Float.intBitsToFloat(index2);
         index2 = (int)(longVal & 4294967295L);
         this.activeThreshold = nebulaPath.activeThreshold + Float.intBitsToFloat(index2);
      }

      this.updateNebulaPathSafe();
   }

   @Override
   public void addRoundRect(RoundRect roundRect, Direction direction) {
      boolean flag = this.counter == 0;
      RoundRect roundRect2 = COMPANION.resolveRoundRect(roundRect);
      long val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect2);
      long val2 = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect2);
      long val3 = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect2);
      long val4 = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect2);
      double value = Math.PI / 2;
      if (direction == Direction.Clockwise) {
         float left = roundRect2.getLeft();
         int idx = (int)(val >> 32);
         this.handleNebulaPath(left + Float.intBitsToFloat(idx), roundRect2.getTop());
         left = roundRect2.getRight();
         idx = (int)(val2 >> 32);
         this.handleNebulaPathNow(left - Float.intBitsToFloat(idx), roundRect2.getTop());
         left = roundRect2.getRight();
         idx = (int)(val2 >> 32);
         left -= Float.intBitsToFloat(idx);
         float top = roundRect2.getTop();
         idx = (int)(val2 & 4294967295L);
         top += Float.intBitsToFloat(idx);
         idx = (int)(val2 >> 32);
         float amount = Float.intBitsToFloat(idx);
         idx = (int)(val2 & 4294967295L);
         this.handleNebulaPath(left, top, amount, Float.intBitsToFloat(idx), -value, value);
         left = roundRect2.getRight();
         top = roundRect2.getBottom();
         idx = (int)(val3 & 4294967295L);
         this.handleNebulaPathNow(left, top - Float.intBitsToFloat(idx));
         left = roundRect2.getRight();
         idx = (int)(val3 >> 32);
         left -= Float.intBitsToFloat(idx);
         top = roundRect2.getBottom();
         idx = (int)(val3 & 4294967295L);
         top -= Float.intBitsToFloat(idx);
         idx = (int)(val3 >> 32);
         amount = Float.intBitsToFloat(idx);
         idx = (int)(val3 & 4294967295L);
         this.handleNebulaPath(left, top, amount, Float.intBitsToFloat(idx), 0.0, value);
         left = roundRect2.getLeft();
         idx = (int)(val4 >> 32);
         this.handleNebulaPathNow(left + Float.intBitsToFloat(idx), roundRect2.getBottom());
         left = roundRect2.getLeft();
         idx = (int)(val4 >> 32);
         left += Float.intBitsToFloat(idx);
         top = roundRect2.getBottom();
         idx = (int)(val4 & 4294967295L);
         top -= Float.intBitsToFloat(idx);
         idx = (int)(val4 >> 32);
         amount = Float.intBitsToFloat(idx);
         idx = (int)(val4 & 4294967295L);
         this.handleNebulaPath(left, top, amount, Float.intBitsToFloat(idx), value, value);
         left = roundRect2.getLeft();
         top = roundRect2.getTop();
         idx = (int)(val & 4294967295L);
         this.handleNebulaPathNow(left, top + Float.intBitsToFloat(idx));
         left = roundRect2.getLeft();
         idx = (int)(val >> 32);
         left += Float.intBitsToFloat(idx);
         top = roundRect2.getTop();
         idx = (int)(val & 4294967295L);
         top += Float.intBitsToFloat(idx);
         idx = (int)(val >> 32);
         amount = Float.intBitsToFloat(idx);
         idx = (int)(val & 4294967295L);
         this.handleNebulaPath(left, top, amount, Float.intBitsToFloat(idx), Math.PI, value);
      } else {
         float left2 = roundRect2.getLeft();
         int index = (int)(val >> 32);
         this.handleNebulaPath(left2 + Float.intBitsToFloat(index), roundRect2.getTop());
         left2 = roundRect2.getLeft();
         index = (int)(val >> 32);
         left2 += Float.intBitsToFloat(index);
         float top2 = roundRect2.getTop();
         index = (int)(val & 4294967295L);
         top2 += Float.intBitsToFloat(index);
         index = (int)(val >> 32);
         float amount2 = Float.intBitsToFloat(index);
         index = (int)(val & 4294967295L);
         this.handleNebulaPath(left2, top2, amount2, Float.intBitsToFloat(index), -value, -value);
         left2 = roundRect2.getLeft();
         top2 = roundRect2.getBottom();
         index = (int)(val4 & 4294967295L);
         this.handleNebulaPathNow(left2, top2 - Float.intBitsToFloat(index));
         left2 = roundRect2.getLeft();
         index = (int)(val4 >> 32);
         left2 += Float.intBitsToFloat(index);
         top2 = roundRect2.getBottom();
         index = (int)(val4 & 4294967295L);
         top2 -= Float.intBitsToFloat(index);
         index = (int)(val4 >> 32);
         amount2 = Float.intBitsToFloat(index);
         index = (int)(val4 & 4294967295L);
         this.handleNebulaPath(left2, top2, amount2, Float.intBitsToFloat(index), Math.PI, -value);
         left2 = roundRect2.getRight();
         index = (int)(val3 >> 32);
         this.handleNebulaPathNow(left2 - Float.intBitsToFloat(index), roundRect2.getBottom());
         left2 = roundRect2.getRight();
         index = (int)(val3 >> 32);
         left2 -= Float.intBitsToFloat(index);
         top2 = roundRect2.getBottom();
         index = (int)(val3 & 4294967295L);
         top2 -= Float.intBitsToFloat(index);
         index = (int)(val3 >> 32);
         amount2 = Float.intBitsToFloat(index);
         index = (int)(val3 & 4294967295L);
         this.handleNebulaPath(left2, top2, amount2, Float.intBitsToFloat(index), value, -value);
         left2 = roundRect2.getRight();
         top2 = roundRect2.getTop();
         index = (int)(val2 & 4294967295L);
         this.handleNebulaPathNow(left2, top2 + Float.intBitsToFloat(index));
         left2 = roundRect2.getRight();
         index = (int)(val2 >> 32);
         left2 -= Float.intBitsToFloat(index);
         top2 = roundRect2.getTop();
         index = (int)(val2 & 4294967295L);
         top2 += Float.intBitsToFloat(index);
         index = (int)(val2 >> 32);
         amount2 = Float.intBitsToFloat(index);
         index = (int)(val2 & 4294967295L);
         this.handleNebulaPath(left2, top2, amount2, Float.intBitsToFloat(index), 0.0, -value);
      }

      this.updateNebulaPath();
      this.pathOpConstants = flag ? new NebulaPath.PathOpConstants.Rounded(roundRect2) : null;
      this.updateNebulaPathSafe();
   }

   public void addRoundRect(RoundRect roundRect) {
      this.addRoundRect(roundRect, Direction.Clockwise);
   }

   @Override
   public void reset() {
      this.counter = 0;
      this.activeCounter = 0;
      this.enabled = true;
      this.threshold = 0.0F;
      this.activeThreshold = 0.0F;
      this.pathOpConstants = null;
      this.setFillType_oQ8Xj4U(ComposeGraphicsReflectBridge.PathFillType$Companion_getNonZero_Rg_k1Os(PathFillType.Companion));
      this.updateNebulaPathSafe();
   }

   @Override
   public boolean isEmpty() {
      return this.counter == 0;
   }

   @Override
   public PathIterator iterator(ConicEvaluation conicEvaluation, float floatVal) {
      return super.iterator(conicEvaluation, floatVal);
   }

   @Override
   public PathIterator iterator() {
      return super.iterator();
   }

   @Override
   public Rect getBounds() {
      if (this.activeCounter == 0) {
         return Rect.Companion.getZero();
      } else {
         float POSITIVE_INFINITY = Float.POSITIVE_INFINITY;
         float POSITIVE_INFINITY2 = Float.POSITIVE_INFINITY;
         float NEGATIVE_INFINITY = Float.NEGATIVE_INFINITY;
         float NEGATIVE_INFINITY2 = Float.NEGATIVE_INFINITY;
         int idx = 0;

         for (int i = this.activeCounter; idx < i; idx++) {
            float amount = this.scaleArray[idx * 2];
            float amount2 = this.scaleArray[idx * 2 + 1];
            if (amount < POSITIVE_INFINITY) {
               POSITIVE_INFINITY = amount;
            }

            if (amount > NEGATIVE_INFINITY) {
               NEGATIVE_INFINITY = amount;
            }

            if (amount2 < POSITIVE_INFINITY2) {
               POSITIVE_INFINITY2 = amount2;
            }

            if (amount2 > NEGATIVE_INFINITY2) {
               NEGATIVE_INFINITY2 = amount2;
            }
         }

         return new Rect(POSITIVE_INFINITY, POSITIVE_INFINITY2, NEGATIVE_INFINITY, NEGATIVE_INFINITY2);
      }
   }

   @Override
   public void close() {
      if (this.counter != 0 && !this.enabled) {
         this.updateNebulaPath();
         this.pathOpConstants = null;
         this.updateNebulaPathSafe();
      }
   }

   @Override
   public void rewind() {
      this.reset();
   }

   @Override
   public Path or(Path path) {
      return super.or(path);
   }

   @Override
   public Path and(Path path) {
      return super.and(path);
   }

   @Override
   public Path xor(Path path) {
      return super.xor(path);
   }

   @Override
   public Path plus(Path path) {
      return super.plus(path);
   }

   @Override
   public Path minus(Path path) {
      return super.minus(path);
   }

   @Override
   public void moveTo(float floatVal, float floatVal2) {
      this.pathOpConstants = null;
      this.handleNebulaPath(floatVal, floatVal2);
      this.updateNebulaPathSafe();
   }

   public final NebulaPath getNebulaPath() {
      NebulaPath nebulaPath = new NebulaPath();
      nebulaPath.setNebulaPath(this);
      return nebulaPath;
   }

   public final PathGeometryKey getComponent() {
      PathGeometryKey component2 = this.component;
      if (component2 != null && this.activeLastTimestamp == this.lastTimestamp) {
         return component2;
      } else {
         PathGeometryKey pathGeometryKey = new PathGeometryKey(Arrays.copyOf(this.rect, this.counter), Arrays.copyOf(this.scaleArray, this.activeCounter * 2));
         this.component = pathGeometryKey;
         this.activeLastTimestamp = this.lastTimestamp;
         return pathGeometryKey;
      }
   }

   private void updateNebulaPathNow() {
      if (this.enabled) {
         this.handleNebulaPath(this.threshold, this.activeThreshold);
      }
   }

   public final int getCounter() {
      return this.counter;
   }

   private void handleNebulaPathNow(float floatVal, float floatVal2) {
      this.handleByteVal((byte)1);
      this.handleNebulaPathSafe(floatVal, floatVal2);
   }

   public final NebulaPath.PathOpConstants getPathOpConstants() {
      return this.pathOpConstants;
   }

   private float resolveNebulaPathNow() {
      return this.activeCounter == 0 ? 0.0F : this.scaleArray[this.activeCounter * 2 - 2];
   }

   private void updateNebulaPathSafe() {
      long val = (long)(currentLastTimestamp++);
      this.lastTimestamp = val;
   }

   private void handleNebulaPathSafe(float floatVal, float floatVal2) {
      if (this.activeCounter * 2 + 2 > this.scaleArray.length) {
         this.scaleArray = Arrays.copyOf(this.scaleArray, this.scaleArray.length * 2);
      }

      this.scaleArray[this.activeCounter * 2] = floatVal;
      this.scaleArray[this.activeCounter * 2 + 1] = floatVal2;
      int idx = this.activeCounter++;
   }

   public static final class CompanionHandler {
      public final RoundRect resolveRoundRect(RoundRect roundRect) {
         double width = (double)roundRect.getWidth();
         double height = (double)roundRect.getHeight();
         DoubleRef doubleRef = new DoubleRef();
         doubleRef.element = 1.0;
         long val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
         int idx = (int)(val >> 32);
         float amount = Float.intBitsToFloat(idx);
         val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
         idx = (int)(val >> 32);
         handleDoubleRef(doubleRef, amount, Float.intBitsToFloat(idx), width);
         val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
         idx = (int)(val & 4294967295L);
         amount = Float.intBitsToFloat(idx);
         val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
         idx = (int)(val & 4294967295L);
         handleDoubleRef(doubleRef, amount, Float.intBitsToFloat(idx), height);
         val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
         idx = (int)(val >> 32);
         amount = Float.intBitsToFloat(idx);
         val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
         idx = (int)(val >> 32);
         handleDoubleRef(doubleRef, amount, Float.intBitsToFloat(idx), width);
         val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
         idx = (int)(val & 4294967295L);
         amount = Float.intBitsToFloat(idx);
         val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
         idx = (int)(val & 4294967295L);
         handleDoubleRef(doubleRef, amount, Float.intBitsToFloat(idx), height);
         if (doubleRef.element >= 1.0) {
            return roundRect;
         } else {
            float element = (float)doubleRef.element;
            return KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", roundRect.getLeft(), roundRect.getTop(), roundRect.getRight(), roundRect.getBottom(), ComposeTextUnitReflectBridge.CornerRadius_times_Bz7bX_o(ComposeUnits.roundRectTopLeftCornerRadius(roundRect), element), ComposeTextUnitReflectBridge.CornerRadius_times_Bz7bX_o(ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect), element), ComposeTextUnitReflectBridge.CornerRadius_times_Bz7bX_o(ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect), element), ComposeTextUnitReflectBridge.CornerRadius_times_Bz7bX_o(ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect), element), null);
         }
      }

      private static final void handleDoubleRef(DoubleRef doubleRef, float floatVal, float floatVal2, double doubleVal) {
         double value = (double)floatVal + (double)floatVal2;
         if (value > doubleVal) {
            doubleRef.element = Math.min(doubleRef.element, doubleVal / value);
         }
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }
   }

   public abstract static class PathOpConstants {

      public PathOpConstants() {
      }

      public PathOpConstants(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public static final class Rectangle extends NebulaPath.PathOpConstants {
         public final Rect rect;

         public final Rect getRect() {
            return this.rect;
         }

         public Rectangle(Rect rect2) {
            super(null);
            this.rect = rect2;
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof NebulaPath.PathOpConstants.Rectangle)) {
               return false;
            } else {
               NebulaPath.PathOpConstants.Rectangle rectangle = (NebulaPath.PathOpConstants.Rectangle)other;
               return Objects.equals(this.rect, rectangle.rect);
            }
         }

         @Override
         public String toString() {
            return "Rectangle(rect=" + this.rect + ")";
         }

         @Override
         public int hashCode() {
            return this.rect.hashCode();
         }
      }

      public static final class Oval extends NebulaPath.PathOpConstants {
         public final Rect rect;

         public Oval(Rect rect2) {
            super(null);
            this.rect = rect2;
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof NebulaPath.PathOpConstants.Oval)) {
               return false;
            } else {
               NebulaPath.PathOpConstants.Oval oval = (NebulaPath.PathOpConstants.Oval)other;
               return Objects.equals(this.rect, oval.rect);
            }
         }

         @Override
         public String toString() {
            return "Oval(rect=" + this.rect + ")";
         }

         @Override
         public int hashCode() {
            return this.rect.hashCode();
         }

         public final Rect getRect() {
            return this.rect;
         }
      }

      public static final class Rounded extends NebulaPath.PathOpConstants {
         public final RoundRect roundRect;

         public Rounded(RoundRect roundRect2) {
            super(null);
            this.roundRect = roundRect2;
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof NebulaPath.PathOpConstants.Rounded)) {
               return false;
            } else {
               NebulaPath.PathOpConstants.Rounded rounded = (NebulaPath.PathOpConstants.Rounded)other;
               return Objects.equals(this.roundRect, rounded.roundRect);
            }
         }

         @Override
         public String toString() {
            return "Rounded(roundRect=" + this.roundRect + ")";
         }

         @Override
         public int hashCode() {
            return this.roundRect.hashCode();
         }

         public final RoundRect getRoundRect() {
            return this.roundRect;
         }
      }
   }
}
