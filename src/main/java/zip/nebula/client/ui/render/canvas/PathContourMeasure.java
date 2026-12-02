package zip.nebula.client.ui.render.canvas;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import kotlin.Pair;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;

public final class PathContourMeasure {
   public static final PathContourMeasure.Companion COMPANION = new PathContourMeasure.Companion(null);
   public final float[] points;
   public final float[] cumulativeLengths;
   public final int[] segmentPointIndices;
   public final byte[] segmentTypes;
   public final float[] segmentEndTs;
   public final int segmentCount;
   public final float totalLength;
   public final boolean closed;

   public PathContourMeasure(float[] points2, float[] cumulativeLengths2, int[] segmentPointIndices2, byte[] segmentTypes2, float[] segmentEndTs2, int segmentCount2, float totalLength2, boolean closed2) {
      this.points = points2;
      this.cumulativeLengths = cumulativeLengths2;
      this.segmentPointIndices = segmentPointIndices2;
      this.segmentTypes = segmentTypes2;
      this.segmentEndTs = segmentEndTs2;
      this.segmentCount = segmentCount2;
      this.totalLength = totalLength2;
      this.closed = closed2;
   }

   public final float getTotalLength() {
      return this.totalLength;
   }

   public final boolean isClosed() {
      return this.closed;
   }

   private int findSegmentIndex(float floatVal) {
      int idx = 0;
      int index = this.segmentCount - 1;

      while (idx < index) {
         int index2 = idx + index >>> 1;
         if (this.cumulativeLengths[index2] < floatVal) {
            idx = index2 + 1;
         } else {
            index = index2;
         }
      }

      return idx;
   }

   private float interpolateSegmentT(int idx, float floatVal) {
      float amount = 0.0F;
      float amount2 = 0.0F;
      if (idx > 0) {
         amount2 = this.cumulativeLengths[idx - 1];
         if (this.segmentPointIndices[idx - 1] == this.segmentPointIndices[idx]) {
            amount = this.segmentEndTs[idx - 1];
         }
      }

      float amount3 = this.cumulativeLengths[idx] - amount2;
      return amount3 <= 0.0F ? this.segmentEndTs[idx] : amount + (this.segmentEndTs[idx] - amount) * (floatVal - amount2) / amount3;
   }

   public final boolean samplePositionAndTangent(float floatVal, float[] floatVals) {
      if (this.segmentCount == 0) {
         return false;
      } else {
         float amount = RangesKt.coerceIn(floatVal, 0.0F, this.totalLength);
         int idx = this.findSegmentIndex(amount);
         float amount2 = this.interpolateSegmentT(idx, amount);
         this.evaluateSegmentPointAndDerivative(this.segmentPointIndices[idx], this.segmentTypes[idx], amount2, floatVals);
         float amount3 = floatVals[2];
         float amount4 = floatVals[3];
         float amount5 = (float)Math.sqrt((double)(amount3 * amount3 + amount4 * amount4));
         if (amount5 > 0.0F) {
            floatVals[2] = amount3 / amount5;
            floatVals[3] = amount4 / amount5;
         }

         return true;
      }
   }

   public final boolean extractSegment(float floatVal, float floatVal2, NebulaPath nebulaPath, boolean flag) {
      float amount = Math.max(floatVal, 0.0F);
      float amount2 = Math.min(floatVal2, this.totalLength);
      if (amount <= amount2 && this.segmentCount != 0) {
         int idx = this.findSegmentIndex(amount);
         float amount3 = this.interpolateSegmentT(idx, amount);
         int index = this.findSegmentIndex(amount2);
         float amount4 = this.interpolateSegmentT(index, amount2);
         if (flag) {
            float[] floatVals = new float[4];
            this.evaluateSegmentPointAndDerivative(this.segmentPointIndices[idx], this.segmentTypes[idx], amount3, floatVals);
            nebulaPath.moveTo(floatVals[0], floatVals[1]);
         }

         if (this.segmentPointIndices[idx] == this.segmentPointIndices[index]) {
            this.appendTrimmedSegment(this.segmentPointIndices[idx], this.segmentTypes[idx], amount3, amount4, nebulaPath);
         } else {
            do {
               this.appendTrimmedSegment(this.segmentPointIndices[idx], this.segmentTypes[idx], amount3, 1.0F, nebulaPath);
               int index2 = this.segmentPointIndices[idx];

               while (this.segmentPointIndices[idx] == index2) {
                  idx++;
               }

               amount3 = 0.0F;
            } while (this.segmentPointIndices[idx] < this.segmentPointIndices[index]);

            this.appendTrimmedSegment(this.segmentPointIndices[idx], this.segmentTypes[idx], 0.0F, amount4, nebulaPath);
         }

         return true;
      } else {
         return false;
      }
   }

   private void appendTrimmedSegment(int idx, byte byteVal, float floatVal, float floatVal2, NebulaPath nebulaPath) {
      if (floatVal == floatVal2) {
         Pair pairValue = nebulaPath.getPairValue();
         if (pairValue != null) {
            Pair pair = pairValue;
            float amount = KotlinReflectBridge.unboxFloat(pair.component1());
            float amount2 = KotlinReflectBridge.unboxFloat(pair.component2());
            nebulaPath.lineTo(amount, amount2);
         }
      } else {
         float[] points2 = this.points;
         int index = idx * 2;
         if (byteVal == 1) {
            if (floatVal2 == 1.0F) {
               nebulaPath.lineTo(points2[index + 2], points2[index + 3]);
            } else {
               nebulaPath.lineTo(points2[index] + (points2[index + 2] - points2[index]) * floatVal2, points2[index + 1] + (points2[index + 3] - points2[index + 1]) * floatVal2);
            }
         } else if (byteVal == 2) {
            float amount3 = PathContourMeasure.Companion.accessBlossomQuadratic(COMPANION, points2[index], points2[index + 2], points2[index + 4], floatVal, floatVal2);
            float amount4 = PathContourMeasure.Companion.accessBlossomQuadratic(COMPANION, points2[index + 1], points2[index + 3], points2[index + 5], floatVal, floatVal2);
            float amount5 = floatVal2 == 1.0F
               ? points2[index + 4]
               : PathContourMeasure.Companion.accessBlossomQuadratic(COMPANION, points2[index], points2[index + 2], points2[index + 4], floatVal2, floatVal2);
            float amount6 = floatVal2 == 1.0F
               ? points2[index + 5]
               : PathContourMeasure.Companion.accessBlossomQuadratic(COMPANION, points2[index + 1], points2[index + 3], points2[index + 5], floatVal2, floatVal2);
            nebulaPath.quadraticTo(amount3, amount4, amount5, amount6);
         } else {
            float amount7 = PathContourMeasure.Companion.accessBlossomCubic(
               COMPANION, points2[index], points2[index + 2], points2[index + 4], points2[index + 6], floatVal, floatVal, floatVal2
            );
            float amount8 = PathContourMeasure.Companion.accessBlossomCubic(
               COMPANION, points2[index + 1], points2[index + 3], points2[index + 5], points2[index + 7], floatVal, floatVal, floatVal2
            );
            float amount9 = PathContourMeasure.Companion.accessBlossomCubic(
               COMPANION, points2[index], points2[index + 2], points2[index + 4], points2[index + 6], floatVal, floatVal2, floatVal2
            );
            float amount10 = PathContourMeasure.Companion.accessBlossomCubic(
               COMPANION, points2[index + 1], points2[index + 3], points2[index + 5], points2[index + 7], floatVal, floatVal2, floatVal2
            );
            float amount11 = floatVal2 == 1.0F
               ? points2[index + 6]
               : PathContourMeasure.Companion.accessBlossomCubic(COMPANION, points2[index], points2[index + 2], points2[index + 4], points2[index + 6], floatVal2, floatVal2, floatVal2);
            float amount12 = floatVal2 == 1.0F
               ? points2[index + 7]
               : PathContourMeasure.Companion.accessBlossomCubic(COMPANION, points2[index + 1], points2[index + 3], points2[index + 5], points2[index + 7], floatVal2, floatVal2, floatVal2);
            nebulaPath.cubicTo(amount7, amount8, amount9, amount10, amount11, amount12);
         }
      }
   }

   private void evaluateSegmentPointAndDerivative(int idx, byte byteVal, float floatVal, float[] floatVals) {
      float[] points2 = this.points;
      int index = idx * 2;
      if (byteVal == 1) {
         floatVals[0] = points2[index] + (points2[index + 2] - points2[index]) * floatVal;
         floatVals[1] = points2[index + 1] + (points2[index + 3] - points2[index + 1]) * floatVal;
         floatVals[2] = points2[index + 2] - points2[index];
         floatVals[3] = points2[index + 3] - points2[index + 1];
      } else if (byteVal == 2) {
         float amount = (float)1 - floatVal;
         floatVals[0] = amount * amount * points2[index] + (float)2 * amount * floatVal * points2[index + 2] + floatVal * floatVal * points2[index + 4];
         floatVals[1] = amount * amount * points2[index + 1] + (float)2 * amount * floatVal * points2[index + 3] + floatVal * floatVal * points2[index + 5];
         float amount2 = amount * (points2[index + 2] - points2[index]) + floatVal * (points2[index + 4] - points2[index + 2]);
         float amount3 = amount * (points2[index + 3] - points2[index + 1]) + floatVal * (points2[index + 5] - points2[index + 3]);
         if (amount2 == 0.0F && amount3 == 0.0F) {
            amount2 = points2[index + 4] - points2[index];
            amount3 = points2[index + 5] - points2[index + 1];
         }

         floatVals[2] = amount2;
         floatVals[3] = amount3;
      } else {
         float amount4 = (float)1 - floatVal;
         float amount5 = amount4 * amount4 * amount4;
         float amount6 = (float)3 * amount4 * amount4 * floatVal;
         float amount7 = (float)3 * amount4 * floatVal * floatVal;
         float amount8 = floatVal * floatVal * floatVal;
         floatVals[0] = amount5 * points2[index] + amount6 * points2[index + 2] + amount7 * points2[index + 4] + amount8 * points2[index + 6];
         floatVals[1] = amount5 * points2[index + 1] + amount6 * points2[index + 3] + amount7 * points2[index + 5] + amount8 * points2[index + 7];
         float amount9 = amount4 * amount4 * (points2[index + 2] - points2[index])
            + (float)2 * amount4 * floatVal * (points2[index + 4] - points2[index + 2])
            + floatVal * floatVal * (points2[index + 6] - points2[index + 4]);
         float amount10 = amount4 * amount4 * (points2[index + 3] - points2[index + 1])
            + (float)2 * amount4 * floatVal * (points2[index + 5] - points2[index + 3])
            + floatVal * floatVal * (points2[index + 7] - points2[index + 5]);
         if (amount9 == 0.0F && amount10 == 0.0F) {
            if (floatVal < 0.5F) {
               amount9 = points2[index + 4] - points2[index];
               amount10 = points2[index + 5] - points2[index + 1];
            } else {
               amount9 = points2[index + 6] - points2[index + 2];
               amount10 = points2[index + 7] - points2[index + 3];
            }

            if (amount9 == 0.0F && amount10 == 0.0F) {
               amount9 = points2[index + 6] - points2[index];
               amount10 = points2[index + 7] - points2[index + 1];
            }
         }

         floatVals[2] = amount9;
         floatVals[3] = amount10;
      }
   }

   public PathContourMeasure(float[] floatVals, float[] floatVals2, int[] idxs, byte[] byteVals, float[] floatVals3, int idx, float floatVal, boolean flag, DefaultConstructorMarker defaultMarker) {
      this(floatVals, floatVals2, idxs, byteVals, floatVals3, idx, floatVal, flag);
   }

   public static final class ContourBuilder {
      public final NebulaPath sourcePath;
      public final boolean forceClosed;
      public final double flatnessTolerance;
      public int verbCursor;
      public int pointCursor;
      public float[] pointBuffer;
      public int pointCount;
      public float[] lengthBuffer;
      public int[] segmentPointIndexBuffer;
      public byte[] segmentTypeBuffer;
      public float[] segmentEndTBuffer;
      public int segmentCount;
      public double accumulatedLength;

      public ContourBuilder(NebulaPath sourcePath2, boolean forceClosed2, float floatVal) {
         this.sourcePath = sourcePath2;
         this.forceClosed = forceClosed2;
         this.flatnessTolerance = (double)floatVal;
         this.pointBuffer = new float[32];
         this.lengthBuffer = new float[16];
         this.segmentPointIndexBuffer = new int[16];
         this.segmentTypeBuffer = new byte[16];
         this.segmentEndTBuffer = new float[16];
      }

      public ContourBuilder(NebulaPath nebulaPath, boolean flag, float floatVal, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            floatVal = 0.05F;
         }

         this(nebulaPath, flag, floatVal);
      }

      public final PathContourMeasure nextContour() {
         while (this.verbCursor < this.sourcePath.getCounter()) {
            PathContourMeasure pathContourMeasure = this.buildCurrentContour();
            if (pathContourMeasure != null) {
               return pathContourMeasure;
            }
         }

         return null;
      }

      private PathContourMeasure buildCurrentContour() {
         this.pointCount = 0;
         this.segmentCount = 0;
         this.accumulatedLength = 0.0;
         boolean forceClosed2 = this.forceClosed;
         boolean flag = false;
         byte[] rect = this.sourcePath.getRect();
         float[] scaleArray = this.sourcePath.getScaleArray();
         float amount = 0.0F;
         float amount2 = 0.0F;
         int idx = -1;

         while (this.verbCursor < this.sourcePath.getCounter()) {
            byte sizeDp = rect[this.verbCursor];
            if (sizeDp == 0 && flag) {
               break;
            }

            int index = this.verbCursor++;
            if (sizeDp == 0) {
               amount = scaleArray[this.pointCursor * 2];
               amount2 = scaleArray[this.pointCursor * 2 + 1];
               int index2 = this.pointCursor++;
               this.appendPoint(amount, amount2);
               idx = 0;
               flag = true;
            } else if (sizeDp == 1) {
               float amount3 = scaleArray[this.pointCursor * 2];
               float amount4 = scaleArray[this.pointCursor * 2 + 1];
               int index3 = this.pointCursor++;
               double accumulatedLength2 = this.accumulatedLength;
               this.measureLineSegment(amount, amount2, amount3, amount4, idx);
               if (this.accumulatedLength > accumulatedLength2) {
                  this.appendPoint(amount3, amount4);
                  idx++;
               }

               amount = amount3;
               amount2 = amount4;
            } else if (sizeDp == 2) {
               double[] doubleVals = new double[]{
                  (double)amount,
                  (double)amount2,
                  (double)scaleArray[this.pointCursor * 2],
                  (double)scaleArray[this.pointCursor * 2 + 1],
                  (double)scaleArray[this.pointCursor * 2 + 2],
                  (double)scaleArray[this.pointCursor * 2 + 3]
               };
               double accumulatedLength3 = this.accumulatedLength;
               this.subdivideQuadratic(doubleVals, 0.0, 1.0, idx);
               if (this.accumulatedLength > accumulatedLength3) {
                  this.appendPoint(scaleArray[this.pointCursor * 2], scaleArray[this.pointCursor * 2 + 1]);
                  this.appendPoint(scaleArray[this.pointCursor * 2 + 2], scaleArray[this.pointCursor * 2 + 3]);
                  idx += 2;
               }

               amount = scaleArray[this.pointCursor * 2 + 2];
               amount2 = scaleArray[this.pointCursor * 2 + 3];
               this.pointCursor += 2;
            } else if (sizeDp != 3) {
               forceClosed2 = true;
            } else {
               double[] doubleVals2 = new double[]{
                  (double)amount,
                  (double)amount2,
                  (double)scaleArray[this.pointCursor * 2],
                  (double)scaleArray[this.pointCursor * 2 + 1],
                  (double)scaleArray[this.pointCursor * 2 + 2],
                  (double)scaleArray[this.pointCursor * 2 + 3],
                  (double)scaleArray[this.pointCursor * 2 + 4],
                  (double)scaleArray[this.pointCursor * 2 + 5]
               };
               double accumulatedLength4 = this.accumulatedLength;
               this.subdivideCubic(doubleVals2, 0.0, 1.0, idx);
               if (this.accumulatedLength > accumulatedLength4) {
                  for (int i = 0; i < 3; i++) {
                     this.appendPoint(scaleArray[(this.pointCursor + i) * 2], scaleArray[(this.pointCursor + i) * 2 + 1]);
                  }

                  idx += 3;
               }

               amount = scaleArray[this.pointCursor * 2 + 4];
               amount2 = scaleArray[this.pointCursor * 2 + 5];
               this.pointCursor += 3;
            }
         }

         if (this.segmentCount == 0) {
            return null;
         } else {
            if (forceClosed2) {
               double accumulatedLength5 = this.accumulatedLength;
               float amount5 = this.pointBuffer[0];
               float amount6 = this.pointBuffer[1];
               this.measureLineSegment(this.pointBuffer[idx * 2], this.pointBuffer[idx * 2 + 1], amount5, amount6, idx);
               if (this.accumulatedLength > accumulatedLength5) {
                  this.appendPoint(amount5, amount6);
               }
            }

            return new PathContourMeasure(
               Arrays.copyOf(this.pointBuffer, this.pointCount * 2),
               Arrays.copyOf(this.lengthBuffer, this.segmentCount),
               Arrays.copyOf(this.segmentPointIndexBuffer, this.segmentCount),
               Arrays.copyOf(this.segmentTypeBuffer, this.segmentCount),
               Arrays.copyOf(this.segmentEndTBuffer, this.segmentCount),
               this.segmentCount,
               (float)this.accumulatedLength,
               forceClosed2,
               null
            );
         }
      }

      private void appendPoint(float floatVal, float floatVal2) {
         if (this.pointCount * 2 + 2 > this.pointBuffer.length) {
            this.pointBuffer = Arrays.copyOf(this.pointBuffer, this.pointBuffer.length * 2);
         }

         this.pointBuffer[this.pointCount * 2] = floatVal;
         this.pointBuffer[this.pointCount * 2 + 1] = floatVal2;
         int idx = this.pointCount++;
      }

      private void recordSegment(int idx, byte byteVal, double doubleVal) {
         if (this.segmentCount == this.lengthBuffer.length) {
            this.lengthBuffer = Arrays.copyOf(this.lengthBuffer, this.segmentCount * 2);
            this.segmentPointIndexBuffer = Arrays.copyOf(this.segmentPointIndexBuffer, this.segmentCount * 2);
            this.segmentTypeBuffer = Arrays.copyOf(this.segmentTypeBuffer, this.segmentCount * 2);
            this.segmentEndTBuffer = Arrays.copyOf(this.segmentEndTBuffer, this.segmentCount * 2);
         }

         this.lengthBuffer[this.segmentCount] = (float)this.accumulatedLength;
         this.segmentPointIndexBuffer[this.segmentCount] = idx;
         this.segmentTypeBuffer[this.segmentCount] = byteVal;
         this.segmentEndTBuffer[this.segmentCount] = (float)doubleVal;
         int index = this.segmentCount++;
      }

      private void measureLineSegment(float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx) {
         double value = (double)(floatVal3 - floatVal);
         double value2 = (double)(floatVal4 - floatVal2);
         double accumulatedLength2 = this.accumulatedLength;
         this.accumulatedLength = this.accumulatedLength + Math.sqrt(value * value + value2 * value2);
         if (this.accumulatedLength > accumulatedLength2) {
            this.recordSegment(idx, (byte)1, 1.0);
         }
      }

      private void subdivideQuadratic(double[] doubleVals, double doubleVal, double doubleVal2, int idx) {
         double value = doubleVals[2] / (double)2 - (doubleVals[0] + doubleVals[4]) / (double)4;
         double value2 = doubleVals[3] / (double)2 - (doubleVals[1] + doubleVals[5]) / (double)4;
         if (doubleVal2 - doubleVal > 9.536743E-7F && Math.max(Math.abs(value), Math.abs(value2)) > this.flatnessTolerance) {
            double value3 = (doubleVal + doubleVal2) / (double)2;
            double value4 = (doubleVals[0] + doubleVals[2]) / (double)2;
            double value5 = (doubleVals[1] + doubleVals[3]) / (double)2;
            double value6 = (doubleVals[2] + doubleVals[4]) / (double)2;
            double value7 = (doubleVals[3] + doubleVals[5]) / (double)2;
            double value8 = (value4 + value6) / (double)2;
            double value9 = (value5 + value7) / (double)2;
            double[] doubleVals2 = new double[]{doubleVals[0], doubleVals[1], value4, value5, value8, value9};
            this.subdivideQuadratic(doubleVals2, doubleVal, value3, idx);
            doubleVals2 = new double[]{value8, value9, value6, value7, doubleVals[4], doubleVals[5]};
            this.subdivideQuadratic(doubleVals2, value3, doubleVal2, idx);
         } else {
            double accumulatedLength2 = this.accumulatedLength;
            this.accumulatedLength = this.accumulatedLength + this.hypotLength(doubleVals[4] - doubleVals[0], doubleVals[5] - doubleVals[1]);
            if (this.accumulatedLength > accumulatedLength2) {
               this.recordSegment(idx, (byte)2, doubleVal2);
            }
         }
      }

      private void subdivideCubic(double[] doubleVals, double doubleVal, double doubleVal2, int idx) {
         if (doubleVal2 - doubleVal > 9.536743E-7F && this.isCubicExceedingTolerance(doubleVals)) {
            double value = (doubleVal + doubleVal2) / (double)2;
            double value2 = (doubleVals[0] + doubleVals[2]) / (double)2;
            double value3 = (doubleVals[1] + doubleVals[3]) / (double)2;
            double value4 = (doubleVals[2] + doubleVals[4]) / (double)2;
            double value5 = (doubleVals[3] + doubleVals[5]) / (double)2;
            double value6 = (doubleVals[4] + doubleVals[6]) / (double)2;
            double value7 = (doubleVals[5] + doubleVals[7]) / (double)2;
            double value8 = (value2 + value4) / (double)2;
            double value9 = (value3 + value5) / (double)2;
            double value10 = (value4 + value6) / (double)2;
            double value11 = (value5 + value7) / (double)2;
            double value12 = (value8 + value10) / (double)2;
            double value13 = (value9 + value11) / (double)2;
            double[] doubleVals2 = new double[]{doubleVals[0], doubleVals[1], value2, value3, value8, value9, value12, value13};
            this.subdivideCubic(doubleVals2, doubleVal, value, idx);
            doubleVals2 = new double[]{value12, value13, value10, value11, value6, value7, doubleVals[6], doubleVals[7]};
            this.subdivideCubic(doubleVals2, value, doubleVal2, idx);
         } else {
            double accumulatedLength2 = this.accumulatedLength;
            this.accumulatedLength = this.accumulatedLength + this.hypotLength(doubleVals[6] - doubleVals[0], doubleVals[7] - doubleVals[1]);
            if (this.accumulatedLength > accumulatedLength2) {
               this.recordSegment(idx, (byte)3, doubleVal2);
            }
         }
      }

      private boolean isCubicExceedingTolerance(double[] doubleVals) {
         double value = doubleVals[0] + (doubleVals[6] - doubleVals[0]) / (double)3;
         double value2 = doubleVals[1] + (doubleVals[7] - doubleVals[1]) / (double)3;
         double value3 = doubleVals[0] + (doubleVals[6] - doubleVals[0]) * (double)2 / (double)3;
         double value4 = doubleVals[1] + (doubleVals[7] - doubleVals[1]) * (double)2 / (double)3;
         return Math.max(Math.abs(doubleVals[2] - value), Math.abs(doubleVals[3] - value2)) > this.flatnessTolerance
            || Math.max(Math.abs(doubleVals[4] - value3), Math.abs(doubleVals[5] - value4)) > this.flatnessTolerance;
      }

      private double hypotLength(double doubleVal, double doubleVal2) {
         return Math.sqrt(doubleVal * doubleVal + doubleVal2 * doubleVal2);
      }
   
      public ContourBuilder(NebulaPath nebulaPath, boolean flag) {
         this(nebulaPath, flag, 0.0F, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Companion {
      public Companion() {
      }

      private float blossomQuadratic(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5) {
         float amount = floatVal + (floatVal2 - floatVal) * floatVal4;
         float amount2 = floatVal2 + (floatVal3 - floatVal2) * floatVal4;
         return amount + (amount2 - amount) * floatVal5;
      }

      private float blossomCubic(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7) {
         float amount = floatVal + (floatVal2 - floatVal) * floatVal5;
         float amount2 = floatVal2 + (floatVal3 - floatVal2) * floatVal5;
         float amount3 = floatVal3 + (floatVal4 - floatVal3) * floatVal5;
         float amount4 = amount + (amount2 - amount) * floatVal6;
         float amount5 = amount2 + (amount3 - amount2) * floatVal6;
         return amount4 + (amount5 - amount4) * floatVal7;
      }

      public static final float accessBlossomQuadratic(PathContourMeasure.Companion companion, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5) {
         return companion.blossomQuadratic(floatVal, floatVal2, floatVal3, floatVal4, floatVal5);
      }

      public static final float accessBlossomCubic(
         PathContourMeasure.Companion companion, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7
      ) {
         return companion.blossomCubic(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
