package zip.nebula.client.ui.render.canvas;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.geometry.RoundRect;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Path;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.world.AtlasTileUpload;
import zip.nebula.client.ui.render.world.DeviceBounds;
public final class ComposeClipStack {
   public static final ComposeClipStack.Companion COMPANION = new ComposeClipStack.Companion(null);
   public final CanvasTransformState canvasState;
   public static final ComposeClipMask clientClass = new ComposeClipMask(0.0F, 0.0F, 0.0F, 0.0F);

   public final void processPath(Path path, int idx) {
      NebulaPath nebulaPath = (NebulaPath)path;
      if (ComposeGraphicsReflectBridge.ClipOp_equals_impl0(idx, ComposeGraphicsReflectBridge.ClipOp$Companion_getDifference_rtfAjoo(ClipOp.Companion))) {
         invokeWithDefaults(this, nebulaPath, true, false, 4, null);
      } else {
         NebulaPath.PathOpConstants pathOpConstants = nebulaPath.getPathOpConstants();
         switch ((Object) (pathOpConstants)) {
            case null -> {
      invokeWithDefaults(this, nebulaPath, false, false, 4, null);
            }
            case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Rectangle _ -> {
      this.processFactor(
                  ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getLeft(),
                  ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getTop(),
                  ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getRight(),
                  ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getBottom(),
                  idx
               );
            }
            case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Rounded _ -> {
      RoundRect roundRect = ((NebulaPath.PathOpConstants.Rounded)pathOpConstants).getRoundRect();
      float left = roundRect.getLeft();
      float top = roundRect.getTop();
      float right = roundRect.getRight();
      float bottom = roundRect.getBottom();
      float[] floatVals = new float[4];
      long val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
      boolean flag = false;
      boolean matched = false;
      int index = (int)(val >> 32);
      boolean matched2 = false;
      floatVals[0] = Float.intBitsToFloat(index);
      val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
      flag = false;
      matched = false;
      index = (int)(val >> 32);
      matched2 = false;
      floatVals[1] = Float.intBitsToFloat(index);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
      flag = false;
      matched = false;
      index = (int)(val >> 32);
      matched2 = false;
      floatVals[2] = Float.intBitsToFloat(index);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
      flag = false;
      matched = false;
      index = (int)(val >> 32);
      matched2 = false;
      floatVals[3] = Float.intBitsToFloat(index);
      float[] floatVals2 = new float[4];
      val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
      flag = false;
      matched = false;
      index = (int)(val & 4294967295L);
      matched2 = false;
      floatVals2[0] = Float.intBitsToFloat(index);
      val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
      flag = false;
      matched = false;
      index = (int)(val & 4294967295L);
      matched2 = false;
      floatVals2[1] = Float.intBitsToFloat(index);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
      flag = false;
      matched = false;
      index = (int)(val & 4294967295L);
      matched2 = false;
      floatVals2[2] = Float.intBitsToFloat(index);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
      flag = false;
      matched = false;
      index = (int)(val & 4294967295L);
      matched2 = false;
      floatVals2[3] = Float.intBitsToFloat(index);
      this.processFactor(left, top, right, bottom, floatVals, floatVals2);
            }
            case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Oval _ -> {
      Rect rect = ((NebulaPath.PathOpConstants.Oval)pathOpConstants).getRect();
      boolean matched3 = false;
      float amount = (rect.getRight() - rect.getLeft()) / 2.0F;
      boolean matched4 = false;
      float amount2 = (rect.getBottom() - rect.getTop()) / 2.0F;
      float left2 = rect.getLeft();
      float top2 = rect.getTop();
      float right2 = rect.getRight();
      float bottom2 = rect.getBottom();
      float[] floatVals3 = new float[]{amount, amount, amount, amount};
      float[] floatVals4 = new float[]{amount2, amount2, amount2, amount2};
      this.processFactor(left2, top2, right2, bottom2, floatVals3, floatVals4);
            }
            default -> {
      throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   public static final ComposeClipMask getClientClass() {
      return clientClass;
   }

   public static void invokeWithDefaults(ComposeClipStack composeClipStack, NebulaPath nebulaPath, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag2 = false;
      }

      composeClipStack.processComposePath(nebulaPath, flag, flag2);
   }

   private static final int resolveCount(boolean flag, boolean flag2, int idx) {
      int index = idx;
      if (flag) {
         int[] idxs = new int[]{1, 0, 3, 2};
         index = idxs[idx];
      }

      if (flag2) {
         int[] idxs2 = new int[]{3, 2, 1, 0};
         index = idxs2[index];
      }

      return index;
   }

   public final void processComposePath(NebulaPath nebulaPath, boolean flag, boolean flag2) {
      ComposeClipMask scissorBounds = this.canvasState.getScissorBounds();
      if (!scissorBounds.isState() && !nebulaPath.isEmpty()) {
         float[] floatVals = flag2 ? CanvasTransformState.COMPANION.getIdentityMatrix() : this.canvasState.getMatrix();
         Rect bounds = nebulaPath.getBounds();
         DeviceBounds deviceBounds = flag2
            ? new DeviceBounds(bounds.getLeft(), bounds.getTop(), bounds.getRight(), bounds.getBottom())
            : this.canvasState.mapRectBounds(bounds.getLeft(), bounds.getTop(), bounds.getRight(), bounds.getBottom());
         float left = deviceBounds.getLeft();
         float top = deviceBounds.getTop();
         float right = deviceBounds.getRight();
         float bottom = deviceBounds.getBottom();
         if (!(right <= scissorBounds.getFactor()) && !(left >= scissorBounds.getSecondaryFactor()) && !(bottom <= scissorBounds.getPrimaryFactor()) && !(top >= scissorBounds.getAlternateFactor())) {
            AtlasTileUpload atlasTileUpload = PathRasterizer.INSTANCE.rasterizeClipMask(nebulaPath, floatVals, scissorBounds, flag);
            if (atlasTileUpload == null) {
               if (!flag) {
                  this.canvasState.setScissorBounds(scissorBounds.createFactor(left, top, right, bottom));
               }
            } else {
               ComposeClipMask composeClipMask = flag
                  ? scissorBounds
                  : scissorBounds.createFactor((float)atlasTileUpload.getCountAlt(), (float)atlasTileUpload.getPrimaryCount(), (float)atlasTileUpload.getCount(), (float)atlasTileUpload.getCountPrimary());
               AtlasTileUpload atlasUpload = composeClipMask.getAtlasUpload();
               AtlasTileUpload atlasTileUpload2 = atlasUpload == null ? atlasTileUpload : PathRasterizer.INSTANCE.combineClipMasks(atlasUpload, atlasTileUpload, composeClipMask);
               this.canvasState.setScissorBounds(atlasTileUpload2 != null && !composeClipMask.isState() ? composeClipMask.createAtlasUpload(atlasTileUpload2) : clientClass);
            }
         } else {
            if (!flag) {
               this.canvasState.setScissorBounds(clientClass);
            }
         }
      } else {
         if (!flag) {
            this.canvasState.setScissorBounds(clientClass);
         }
      }
   }

   public ComposeClipStack(CanvasTransformState canvasState2) {
      this.canvasState = canvasState2;
   }

   public final void processFactor(float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx) {
      if (!ComposeGraphicsReflectBridge.ClipOp_equals_impl0(idx, ComposeGraphicsReflectBridge.ClipOp$Companion_getDifference_rtfAjoo(ClipOp.Companion))
         && this.canvasState.isAxisAligned()) {
         DeviceBounds deviceBounds = this.canvasState.mapRectBounds(floatVal, floatVal2, floatVal3, floatVal4);
         float left = deviceBounds.getLeft();
         float top = deviceBounds.getTop();
         float right = deviceBounds.getRight();
         float bottom = deviceBounds.getBottom();
         this.canvasState.setScissorBounds(this.canvasState.getScissorBounds().createFactor(left, top, right, bottom));
      } else {
         NebulaPath nebulaPath = new NebulaPath();
         nebulaPath.addRect(new Rect(floatVal, floatVal2, floatVal3, floatVal4));
         invokeWithDefaults(
            this,
            nebulaPath,
            ComposeGraphicsReflectBridge.ClipOp_equals_impl0(idx, ComposeGraphicsReflectBridge.ClipOp$Companion_getDifference_rtfAjoo(ClipOp.Companion)),
            false,
            4,
            null
         );
      }
   }

   public final void processFactor(float floatVal, float floatVal2, float floatVal3, float floatVal4, float[] floatVals, float[] floatVals2) {
      if (!this.canvasState.isAxisAligned()) {
         NebulaPath nebulaPath = new NebulaPath();
         float amount = floatVals[0];
         float amount2 = floatVals2[0];
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
         long val3 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
         amount = floatVals[1];
         amount2 = floatVals2[1];
         val = (long)Float.floatToRawIntBits(amount);
         val2 = (long)Float.floatToRawIntBits(amount2);
         long val4 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
         amount = floatVals[2];
         amount2 = floatVals2[2];
         val = (long)Float.floatToRawIntBits(amount);
         val2 = (long)Float.floatToRawIntBits(amount2);
         long val5 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
         amount = floatVals[3];
         amount2 = floatVals2[3];
         val = (long)Float.floatToRawIntBits(amount);
         val2 = (long)Float.floatToRawIntBits(amount2);
         nebulaPath.addRoundRect(
            KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", floatVal, floatVal2, floatVal3, floatVal4, val3, val4, val5, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), null)
         );
         invokeWithDefaults(this, nebulaPath, false, false, 4, null);
      } else {
         float[] matrix = this.canvasState.getMatrix();
         DeviceBounds deviceBounds = this.canvasState.mapRectBounds(floatVal, floatVal2, floatVal3, floatVal4);
         float left = deviceBounds.getLeft();
         float top = deviceBounds.getTop();
         float right = deviceBounds.getRight();
         float bottom = deviceBounds.getBottom();
         float amount3 = Math.abs(matrix[0]);
         float amount4 = Math.abs(matrix[5]);
         boolean matched = matrix[0] < 0.0F;
         boolean matched2 = matrix[5] < 0.0F;
         int idx = 0;

         float[] floatVals3;
         for (floatVals3 = new float[4]; idx < 4; idx++) {
            floatVals3[idx] = floatVals[resolveCount(matched, matched2, idx)] * amount3;
         }

         int index = 0;

         float[] floatVals4;
         for (floatVals4 = new float[4]; index < 4; index++) {
            floatVals4[index] = floatVals2[resolveCount(matched, matched2, index)] * amount4;
         }

         float[] floatVals5 = floatVals3;
         int index2 = 0;
         int length = floatVals3.length;

         boolean matched3;
         matched3 = true;
         for (; index2 < length; index2++) {

            float amount5 = floatVals5[index2];
            if (!(amount5 <= 0.0F)) {
               matched3 = false;
               break;
            }

            }

         if (!matched3) {
            floatVals3 = floatVals4;
            index2 = 0;

            label71: {
               for (int i = floatVals4.length; index2 < i; index2++) {
                  float amount6 = floatVals3[index2];
                  if (!(amount6 <= 0.0F)) {
                     matched3 = false;
                     break label71;
                  }
               }

               matched3 = true;
            }

            if (!matched3) {
               RoundedRectClipBounds roundedRectClipBounds = new RoundedRectClipBounds(left, top, right, bottom, floatVals3, floatVals4);
               RoundedRectClipBounds clipLayer = this.canvasState.getScissorBounds().getClipLayer();
               if (clipLayer != null && this.canvasState.getScissorBounds().isClipLayer(roundedRectClipBounds)) {
                  RoundedRectClipBounds primaryClipLayer = this.canvasState.getScissorBounds().getPrimaryClipLayer();
                  if (primaryClipLayer != null && !primaryClipLayer.fullyContains(roundedRectClipBounds)) {
                     this.canvasState.setScissorBounds(this.canvasState.getScissorBounds().createClipLayer(null));
                     NebulaPath nebulaPath2 = new NebulaPath();
                     float left2 = primaryClipLayer.getLeft();
                     float top2 = primaryClipLayer.getTop();
                     float right2 = primaryClipLayer.getRight();
                     float bottom2 = primaryClipLayer.getBottom();
                     float amount7 = primaryClipLayer.getCornerRadiiX()[0];
                     float amount8 = primaryClipLayer.getCornerRadiiY()[0];
                     long val6 = (long)Float.floatToRawIntBits(amount7);
                     long val7 = (long)Float.floatToRawIntBits(amount8);
                     long val8 = ComposeUnits.cornerRadius(val6 << 32 | val7 & 4294967295L);
                     amount7 = primaryClipLayer.getCornerRadiiX()[1];
                     amount8 = primaryClipLayer.getCornerRadiiY()[1];
                     val6 = (long)Float.floatToRawIntBits(amount7);
                     val7 = (long)Float.floatToRawIntBits(amount8);
                     long val9 = ComposeUnits.cornerRadius(val6 << 32 | val7 & 4294967295L);
                     amount7 = primaryClipLayer.getCornerRadiiX()[2];
                     amount8 = primaryClipLayer.getCornerRadiiY()[2];
                     val6 = (long)Float.floatToRawIntBits(amount7);
                     val7 = (long)Float.floatToRawIntBits(amount8);
                     long val10 = ComposeUnits.cornerRadius(val6 << 32 | val7 & 4294967295L);
                     amount7 = primaryClipLayer.getCornerRadiiX()[3];
                     amount8 = primaryClipLayer.getCornerRadiiY()[3];
                     val6 = (long)Float.floatToRawIntBits(amount7);
                     val7 = (long)Float.floatToRawIntBits(amount8);
                     nebulaPath2.addRoundRect(
                        KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", left2, top2, right2, bottom2, val8, val9, val10, ComposeUnits.cornerRadius(val6 << 32 | val7 & 4294967295L), null)
                     );
                     this.processComposePath(nebulaPath2, false, true);
                     if (this.canvasState.getScissorBounds().isState()) {
                        return;
                     }
                  }

                  this.canvasState.setScissorBounds(this.canvasState.getScissorBounds().createFactor(left, top, right, bottom).createClipLayer(roundedRectClipBounds, clipLayer));
                  return;
               }

               this.canvasState.setScissorBounds(this.canvasState.getScissorBounds().resolveClipLayer(roundedRectClipBounds));
               return;
            }
         }

         this.canvasState.setScissorBounds(this.canvasState.getScissorBounds().createFactor(left, top, right, bottom));
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final ComposeClipMask getState() {
         return ComposeClipStack.getClientClass();
      }
   }
}
