package zip.nebula.client.ui.render.canvas;

import java.util.Arrays;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.render.world.BatchRenderAccumulator;
import zip.nebula.client.ui.render.world.DeviceBounds;
public final class CanvasTransformState {
   public static final CanvasTransformState.Companion COMPANION = new CanvasTransformState.Companion(null);
   public BatchRenderAccumulator currentClip;
   public float[] matrix;
   public ComposeClipMask scissorBounds;
   public float alpha;
   public final BatchRenderAccumulator initialClip;
   public final float[] initialMatrix;
   public int savedClipDepth;
   public int savedLayerDepth;
   public static final float[] IDENTITY_MATRIX;

   public final float getMaxScale() {
      return Math.max((float)Math.hypot((double)this.matrix[0], (double)this.matrix[1]), (float)Math.hypot((double)this.matrix[4], (double)this.matrix[5]));
   }

   public final BatchRenderAccumulator getInitialClip() {
      return this.initialClip;
   }

   public static final float[] getIDENTITY_MATRIX() {
      return IDENTITY_MATRIX;
   }

   public final void translate(float floatVal, float floatVal2) {
      for (int i = 0; i < 4; i++) {
         float[] matrix2 = this.matrix;
         int idx = 12 + i;
         matrix2[idx] += this.matrix[i] * floatVal + this.matrix[4 + i] * floatVal2;
      }
   }

   public final boolean isUniformAxisAligned() {
      return this.isAxisAligned() && Math.abs(Math.abs(this.matrix[0]) - Math.abs(this.matrix[5])) < 1.0E-4F;
   }

   public final void skew(float floatVal, float floatVal2) {
      for (int i = 0; i < 4; i++) {
         float amount = this.matrix[i];
         float amount2 = this.matrix[4 + i];
         this.matrix[i] = amount + floatVal2 * amount2;
         this.matrix[4 + i] = floatVal * amount + amount2;
      }
   }

   public final void setSavedClipDepth(int savedClipDepth2) {
      this.savedClipDepth = savedClipDepth2;
   }

   public final float getInverseMinScale() {
      float amount = (float)Math.hypot((double)this.matrix[0], (double)this.matrix[1]);
      float amount2 = (float)Math.hypot((double)this.matrix[4], (double)this.matrix[5]);
      float amount3 = Math.min(amount, amount2);
      return amount3 > 1.0E-6F ? 1.0F / amount3 : 1.0F;
   }

   public final void setCurrentClip(BatchRenderAccumulator currentClip2) {
      this.currentClip = currentClip2;
   }

   public final int getSavedLayerDepth() {
      return this.savedLayerDepth;
   }

   public final void rotateDegrees(float floatVal) {
      double value = Math.toRadians((double)floatVal);
      float amount = (float)Math.cos(value);
      float amount2 = (float)Math.sin(value);

      for (int i = 0; i < 4; i++) {
         float amount3 = this.matrix[i];
         float amount4 = this.matrix[4 + i];
         this.matrix[i] = amount * amount3 + amount2 * amount4;
         this.matrix[4 + i] = -amount2 * amount3 + amount * amount4;
      }
   }

   public final BatchRenderAccumulator getCurrentClip() {
      return this.currentClip;
   }

   public final DeviceBounds mapRectBounds(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      if (this.isAxisAligned()) {
         float amount = this.matrix[0] * floatVal + this.matrix[12];
         float amount2 = this.matrix[0] * floatVal3 + this.matrix[12];
         float amount3 = this.matrix[5] * floatVal2 + this.matrix[13];
         float amount4 = this.matrix[5] * floatVal4 + this.matrix[13];
         return new DeviceBounds(Math.min(amount, amount2), Math.min(amount3, amount4), Math.max(amount, amount2), Math.max(amount3, amount4));
      } else {
         float[] floatVals = new float[]{this.mapX(floatVal, floatVal2), this.mapX(floatVal, floatVal4), this.mapX(floatVal3, floatVal4), this.mapX(floatVal3, floatVal2)};
         float[] floatVals2 = new float[]{this.mapY(floatVal, floatVal2), this.mapY(floatVal, floatVal4), this.mapY(floatVal3, floatVal4), this.mapY(floatVal3, floatVal2)};
         return new DeviceBounds(ArraysKt.minOrThrow(floatVals), ArraysKt.minOrThrow(floatVals2), ArraysKt.maxOrThrow(floatVals), ArraysKt.maxOrThrow(floatVals2));
      }
   }

   public final void setSavedLayerDepth(int savedLayerDepth2) {
      this.savedLayerDepth = savedLayerDepth2;
   }

   public final void concatMatrix(float[] floatVals) {
      float[] matrix2 = this.matrix;
      float[] floatVals2 = floatVals;
      float[] floatVals3 = new float[16];

      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 4; j++) {
            float amount = 0.0F;

            for (int k = 0; k < 4; k++) {
               amount += matrix2[k * 4 + j] * floatVals2[i * 4 + k];
            }

            floatVals3[i * 4 + j] = amount;
         }
      }

      this.matrix = floatVals3;
   }

   public CanvasTransformState(BatchRenderAccumulator batchRenderAccumulator, int idx, int index, float[] floatVals, ComposeClipMask composeClipMask) {
      CanvasTransformState canvasTransformState;
      float[] floatVals2;
      label15: {
         /* implicit super(); */
         this.currentClip = batchRenderAccumulator;
         canvasTransformState = this;
         if (floatVals != null) {
            floatVals2 = Arrays.copyOf(floatVals, floatVals.length);
            if (floatVals2 != null) {
               break label15;
            }
         }

         float[] floatVals3 = new float[16];
         COMPANION.setIdentity(floatVals3);
         canvasTransformState = this;
         floatVals2 = floatVals3;
      }

      canvasTransformState.matrix = floatVals2;
      ComposeClipMask composeClipMask2 = composeClipMask;
      if (composeClipMask == null) {
         composeClipMask2 = ComposeClipMask.COMPANION.createFactor((float)idx, (float)index);
      }

      this.scissorBounds = composeClipMask2;
      this.alpha = 1.0F;
      this.initialClip = this.currentClip;
      this.initialMatrix = Arrays.copyOf(this.matrix, this.matrix.length);
   }

   static {
      float[] floatVals = new float[16];
      COMPANION.setIdentity(floatVals);
      IDENTITY_MATRIX = floatVals;
   }

   public final void setMatrix(float[] matrix2) {
      this.matrix = matrix2;
   }

   public final void scale(float floatVal, float floatVal2) {
      for (int i = 0; i < 4; i++) {
         float[] matrix2 = this.matrix;
         matrix2[i] *= floatVal;
         matrix2 = this.matrix;
         int idx = 4 + i;
         matrix2[idx] *= floatVal2;
      }
   }

   public final float mapX(float floatVal, float floatVal2) {
      float amount = this.matrix[3] * floatVal + this.matrix[7] * floatVal2 + this.matrix[15];
      return (this.matrix[0] * floatVal + this.matrix[4] * floatVal2 + this.matrix[12]) / amount;
   }

   public final ComposeClipMask getScissorBounds() {
      return this.scissorBounds;
   }

   public final float[] getInitialMatrix() {
      return this.initialMatrix;
   }

   public final void setScissorBounds(ComposeClipMask scissorBounds2) {
      this.scissorBounds = scissorBounds2;
   }

   public final float getAlpha() {
      return this.alpha;
   }

   public final boolean isAxisAligned() {
      return this.matrix[1] == 0.0F && this.matrix[4] == 0.0F && this.matrix[3] == 0.0F && this.matrix[7] == 0.0F && this.matrix[15] == 1.0F;
   }

   public final float mapY(float floatVal, float floatVal2) {
      float amount = this.matrix[3] * floatVal + this.matrix[7] * floatVal2 + this.matrix[15];
      return (this.matrix[1] * floatVal + this.matrix[5] * floatVal2 + this.matrix[13]) / amount;
   }

   public final int getSavedClipDepth() {
      return this.savedClipDepth;
   }

   public final float[] getMatrix() {
      return this.matrix;
   }

   public final void setAlpha(float alpha2) {
      this.alpha = alpha2;
   }

   public static final class Companion {
      public final void setIdentity(float[] floatVals) {
         KotlinReflectBridge.ArraysKt_fill$default_7(floatVals, 0.0F, 0, 0, 6, null);
         floatVals[0] = 1.0F;
         floatVals[5] = 1.0F;
         floatVals[10] = 1.0F;
         floatVals[15] = 1.0F;
      }

      public final float[] getIdentityMatrix() {
         return CanvasTransformState.getIDENTITY_MATRIX();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
