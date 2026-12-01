package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.geometry.RoundRect;
import androidx.compose.ui.geometry.RoundRectKt;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.Outline;
import androidx.compose.ui.graphics.Outline.Generic;
import androidx.compose.ui.graphics.Outline.Rectangle;
import androidx.compose.ui.graphics.Outline.Rounded;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathEffect;
import androidx.compose.ui.graphics.Shader;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.VertexMode;
import androidx.compose.ui.graphics.Vertices;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.ComposePlatformInit;
import zip.nebula.client.ui.font.GlyphRun;
import zip.nebula.client.ui.image.ComposeImageTextureCache;
import zip.nebula.client.ui.image.TextureAtlasAllocator;
import zip.nebula.client.ui.image.TextureAtlasRegion;
import zip.nebula.client.ui.render.world.BatchRenderAccumulator;
import zip.nebula.client.ui.render.canvas.CanvasDisplayList;
import zip.nebula.client.ui.render.gpu.CanvasGlyphRenderer;
import zip.nebula.client.ui.render.canvas.CanvasTransformState;
import zip.nebula.client.ui.render.world.ComposeBlurCommand;
import zip.nebula.client.ui.render.canvas.ComposeClipMask;
import zip.nebula.client.ui.render.canvas.ComposeClipStack;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.world.ComposeGraphicsConversions;
import zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer;
import zip.nebula.client.ui.render.gpu.ComposePaintPipeline;
import zip.nebula.client.ui.render.canvas.ComposePathEffectProcessor;
import zip.nebula.client.ui.render.world.ComposeRenderCoordinator;
import zip.nebula.client.ui.render.world.DeviceBounds;
import zip.nebula.client.ui.render.gpu.GpuTextureResource;
import zip.nebula.client.ui.render.world.GuiGraphicsComposeSink;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.render.world.NebulaGraphicsLayer;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.canvas.NebulaPath;
import zip.nebula.client.ui.render.world.OffscreenComposeSink;
import zip.nebula.client.ui.render.canvas.PathFlattener;
import zip.nebula.client.ui.render.canvas.PathRasterizer;
import zip.nebula.client.ui.render.canvas.PathStrokeTessellator;
import zip.nebula.client.ui.render.world.PolygonContour;
import zip.nebula.client.ui.render.world.ResolvedRenderEffect;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;
import zip.nebula.client.ui.shader.NebulaPlatformShader;
import zip.nebula.client.ui.shader.UiBlurShader;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.bridge.LayerRenderCache;
public final class NebulaComposeCanvas extends NebulaCanvasBase {
   public final CanvasTransformState canvasState;
   public final ComposePaintPipeline primitiveDrawer;
   public final ComposeClipStack clipManager;
   public final CanvasGlyphRenderer layerCompositor;
   public final ArrayList savedStates;
   public NebulaComposeCanvas.OffscreenLayerState activeLayer;
   public final ComposeGpuResources maskPool;

   @Override
   public void drawPath(Path path, Paint paint) {
      NebulaPath nebulaPath = (NebulaPath)path;
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint);
      PathEffect pathEffect = nebulaPaint.getPathEffect();
      if (pathEffect != null) {
         ComposePathEffectProcessor.StateData stateData = ComposePathEffectProcessor.INSTANCE
            .resolvePathEffect(
               pathEffect,
               nebulaPath,
               ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(
                  nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
               ),
               this.canvasState.getMaxScale()
            );
         NebulaPaint nebulaPaint2 = nebulaPaint.getNebulaPaint();
         nebulaPaint2.setPathEffect(null);
         if ((stateData != null) && (stateData.isEnabled())) {
            nebulaPaint2.setStyle_k9PVt8s(ComposeGraphicsReflectBridge.PaintingStyle$Companion_getFill_TiuSbCo(PaintingStyle.Companion));
         }

         NebulaPath nebulaPath2;
         label47: {
            if (stateData != null) {
               nebulaPath2 = stateData.getComposePath();
               if (nebulaPath2 != null) {
                  break label47;
               }
            }

            nebulaPath2 = nebulaPath;
         }

         this.drawPath(nebulaPath2, nebulaPaint2);
      } else {
         if (nebulaPath.getPathOpConstants() == null) {
            boolean flag;
            label62: {
               Shader shader = nebulaPaint.getShader();
               if (shader != null) {
                  NebulaPlatformShader nebulaPlatformShader = ComposeGraphicsConversions.asNebulaShader(shader);
                  if (nebulaPlatformShader != null) {
                     NebulaPlatformShader nebulaPlatformShader2 = nebulaPlatformShader;
                     flag = this.shaderRequiresPathClip(nebulaPlatformShader2);
                     break label62;
                  }
               }

               flag = false;
            }

            if (flag) {
               this.drawShaderClippedPath(nebulaPath, nebulaPaint);
               return;
            }
         }

         if (nebulaPaint.getStrokeStyle() == null
            || nebulaPath.getPathOpConstants() != null
               && !ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(
                  nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
               )) {
            NebulaPath.PathOpConstants pathOpConstants = nebulaPath.getPathOpConstants();
            switch ((Object) (pathOpConstants)) {
               case null -> {
      PathRasterizer.INSTANCE.drawRasterizedPath(this, nebulaPath, nebulaPaint);
               }
               case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Rectangle _ -> {
      this.drawRect(
                     ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getLeft(),
                     ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getTop(),
                     ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getRight(),
                     ((NebulaPath.PathOpConstants.Rectangle)pathOpConstants).getRect().getBottom(),
                     nebulaPaint
                  );
               }
               case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Rounded _ -> {
      RoundRect roundRect = ((NebulaPath.PathOpConstants.Rounded)pathOpConstants).getRoundRect();
      float left = roundRect.getLeft();
      float top = roundRect.getTop();
      float right = roundRect.getRight();
      float bottom = roundRect.getBottom();
      long val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
      boolean matched = false;
      boolean matched2 = false;
      int idx = (int)(val >> 32);
      boolean matched3 = false;
      float amount = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
      matched = false;
      matched2 = false;
      idx = (int)(val >> 32);
      matched3 = false;
      float amount2 = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
      matched = false;
      matched2 = false;
      idx = (int)(val >> 32);
      matched3 = false;
      float amount3 = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
      matched = false;
      matched2 = false;
      idx = (int)(val >> 32);
      matched3 = false;
      float amount4 = Float.intBitsToFloat(idx);
      val = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
      matched = false;
      matched2 = false;
      idx = (int)(val & 4294967295L);
      matched3 = false;
      float amount5 = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
      matched = false;
      matched2 = false;
      idx = (int)(val & 4294967295L);
      matched3 = false;
      float amount6 = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
      matched = false;
      matched2 = false;
      idx = (int)(val & 4294967295L);
      matched3 = false;
      float amount7 = Float.intBitsToFloat(idx);
      val = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);
      matched = false;
      matched2 = false;
      idx = (int)(val & 4294967295L);
      matched3 = false;
      this.drawRoundRectCorners(
                     left,
                     top,
                     right,
                     bottom,
                     amount,
                     amount2,
                     amount3,
                     amount4,
                     amount5,
                     amount6,
                     amount7,
                     Float.intBitsToFloat(idx),
                     nebulaPaint
                  );
               }
               case zip.nebula.client.ui.render.canvas.NebulaPath.PathOpConstants.Oval _ -> {
      this.drawOval(
                     ((NebulaPath.PathOpConstants.Oval)pathOpConstants).getRect().getLeft(),
                     ((NebulaPath.PathOpConstants.Oval)pathOpConstants).getRect().getTop(),
                     ((NebulaPath.PathOpConstants.Oval)pathOpConstants).getRect().getRight(),
                     ((NebulaPath.PathOpConstants.Oval)pathOpConstants).getRect().getBottom(),
                     nebulaPaint
                  );
               }
               default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
         } else {
            PathRasterizer.INSTANCE.drawRasterizedPath(this, nebulaPath, nebulaPaint);
         }
      }
   }

   @Override
   public void drawArc(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, boolean flag, Paint paint) {
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint);
      if (floatVal6 != 0.0F) {
         float amount = floatVal3 - floatVal;
         float amount2 = floatVal4 - floatVal2;
         if (Math.abs(amount - amount2) > 0.01F
            || ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(
                  nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
               )
               && flag
            || nebulaPaint.getPathEffect() != null
            || nebulaPaint.getStrokeStyle() != null) {
            NebulaPath nebulaPath = new NebulaPath();
            if (flag) {
               nebulaPath.moveTo(floatVal + amount / 2.0F, floatVal2 + amount2 / 2.0F);
            }

            nebulaPath.arcTo(new Rect(floatVal, floatVal2, floatVal3, floatVal4), floatVal5, floatVal6, !flag);
            if (flag) {
               nebulaPath.close();
            }

            this.drawPath(nebulaPath, nebulaPaint);
         } else if (this.primitiveDrawer.isComposePaint(nebulaPaint)) {
            float amount3 = amount / 2.0F;
            boolean matched = ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(
               nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
            );
            float amount4 = matched ? nebulaPaint.getStrokeWidth() * 0.5F : 0.0F;
            int strokeCap_KaPHkGw = nebulaPaint.getStrokeCap_KaPHkGw();
            int idx = ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap_KaPHkGw, ComposeGraphics.strokeCapRound())
               ? 1
               : (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap_KaPHkGw, ComposeGraphics.strokeCapSquare()) ? 2 : 0);
            strokeCap_KaPHkGw = (matched ? 1 : 0) | (flag ? 2 : 0);
            this.primitiveDrawer
               .processCount(
                  1,
                  strokeCap_KaPHkGw,
                  floatVal,
                  floatVal2,
                  floatVal3,
                  floatVal4,
                  amount4,
                  amount3,
                  0.0F,
                  (float)Math.toRadians((double)floatVal5),
                  (float)Math.toRadians((double)floatVal6),
                  (float)idx,
                  0.0F,
                  0.0F,
                  0.0F,
                  amount4,
                  null
               );
         }
      }
   }

   @Override
   public void drawRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, Paint paint) {
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint);
      float amount = Math.min(floatVal, floatVal3);
      float amount2 = Math.max(floatVal, floatVal3);
      float amount3 = Math.min(floatVal2, floatVal4);
      float amount4 = Math.max(floatVal2, floatVal4);
      boolean flag;
      if (nebulaPaint.getPathEffect() == null) {
         flag = false;
      } else {
         NebulaPath nebulaPath = new NebulaPath();
         nebulaPath.addRect(new Rect(amount, amount3, amount2, amount4));
         this.drawPath(nebulaPath, nebulaPaint);
         flag = true;
      }

      if (!flag) {
         this.drawRoundRectCorners(amount, amount3, amount2, amount4, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, nebulaPaint);
      }
   }

   @Override
   public void drawOval(float floatVal, float floatVal2, float floatVal3, float floatVal4, Paint paint) {
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint);
      float amount = Math.min(floatVal, floatVal3);
      float amount2 = Math.min(floatVal2, floatVal4);
      float amount3 = Math.max(floatVal, floatVal3);
      float amount4 = Math.max(floatVal2, floatVal4);
      boolean flag;
      if (nebulaPaint.getPathEffect() == null) {
         flag = false;
      } else {
         NebulaPath nebulaPath = new NebulaPath();
         nebulaPath.addOval(new Rect(amount, amount2, amount3, amount4));
         this.drawPath(nebulaPath, nebulaPaint);
         flag = true;
      }

      if (!flag) {
         float amount5 = (amount3 - amount) / 2.0F;
         float amount6 = (amount4 - amount2) / 2.0F;
         this.drawRoundRectCorners(amount, amount2, amount3, amount4, amount5, amount5, amount5, amount5, amount6, amount6, amount6, amount6, nebulaPaint);
      }
   }

   public final long mapPointToTarget(float floatVal, float floatVal2) {
      float[] initialMatrix = this.canvasState.getInitialMatrix();
      float amount = initialMatrix[0] * floatVal + initialMatrix[4] * floatVal2 + initialMatrix[12] - (float)this.canvasState.getSavedClipDepth();
      float amount2 = initialMatrix[1] * floatVal + initialMatrix[5] * floatVal2 + initialMatrix[13] - (float)this.canvasState.getSavedLayerDepth();
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
   }

   @Override
   public void clipPath_mtrdD_E(Path path, int idx) {
      this.clipManager.processPath(path, idx);
   }

   @Override
   public void drawLine_Wko1d7g(long longVal, long longVal2, Paint paint) {
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint);
      boolean matched;
      if (nebulaPaint.getPathEffect() == null) {
         matched = false;
      } else {
         NebulaPath nebulaPath = new NebulaPath();
         int idx = (int)(longVal >> 32);
         float amount = Float.intBitsToFloat(idx);
         idx = (int)(longVal & 4294967295L);
         nebulaPath.moveTo(amount, Float.intBitsToFloat(idx));
         idx = (int)(longVal2 >> 32);
         amount = Float.intBitsToFloat(idx);
         idx = (int)(longVal2 & 4294967295L);
         nebulaPath.lineTo(amount, Float.intBitsToFloat(idx));
         this.drawPath(nebulaPath, nebulaPaint);
         matched = true;
      }

      boolean matched2 = matched;
      if (!matched2) {
         if (nebulaPaint.getStrokeStyle() != null) {
            NebulaPath nebulaPath2 = new NebulaPath();
            int index = (int)(longVal >> 32);
            float amount2 = Float.intBitsToFloat(index);
            index = (int)(longVal & 4294967295L);
            nebulaPath2.moveTo(amount2, Float.intBitsToFloat(index));
            index = (int)(longVal2 >> 32);
            amount2 = Float.intBitsToFloat(index);
            index = (int)(longVal2 & 4294967295L);
            nebulaPath2.lineTo(amount2, Float.intBitsToFloat(index));
            this.drawPath(nebulaPath2, nebulaPaint);
         } else if (this.primitiveDrawer.isComposePaint(nebulaPaint)) {
            int index2 = (int)(longVal2 >> 32);
            int index3 = 0;
            float amount3 = Float.intBitsToFloat(index2);
            index2 = (int)(longVal >> 32);
            index3 = 0;
            float amount4 = amount3 - Float.intBitsToFloat(index2);
            int index4 = 0;
            index3 = (int)(longVal2 & 4294967295L);
            float amount5 = Float.intBitsToFloat(index3);
            index4 = 0;
            index3 = (int)(longVal & 4294967295L);
            float amount6 = amount5 - Float.intBitsToFloat(index3);
            float amount7 = (float)Math.hypot((double)amount4, (double)amount6);
            float amount8 = nebulaPaint.getStrokeWidth() * 0.5F;
            int strokeCap_KaPHkGw = nebulaPaint.getStrokeCap_KaPHkGw();
            index4 = ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap_KaPHkGw, ComposeGraphics.strokeCapRound())
               ? 1
               : (ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(strokeCap_KaPHkGw, ComposeGraphics.strokeCapSquare()) ? 2 : 0);
            if (amount7 != 0.0F || index4 != 0) {
               this.save();
               int index5 = (int)(longVal >> 32);
               float amount9 = Float.intBitsToFloat(index5);
               index5 = (int)(longVal2 >> 32);
               amount9 = (amount9 + Float.intBitsToFloat(index5)) / 2.0F;
               index5 = (int)(longVal & 4294967295L);
               float amount10 = Float.intBitsToFloat(index5);
               index5 = (int)(longVal2 & 4294967295L);
               this.translate(amount9, (amount10 + Float.intBitsToFloat(index5)) / 2.0F);
               if (amount7 > 0.0F) {
                  this.rotate((float)Math.toDegrees((double)((float)Math.atan2((double)amount6, (double)amount4))));
               }

               float amount11 = amount7 / 2.0F;
               float amount12 = index4 == 0 ? 0.0F : amount8;
               float amount13 = Math.max(amount8, 0.0F);
               this.primitiveDrawer
                  .processCount(2, 0, -amount11 - amount12, -amount13, amount11 + amount12, amount13, 0.0F, amount11, amount8, (float)index4, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, null);
               this.restore();
            }
         }
      }
   }

   @Override
   public void drawCircle_9KIMszo(long longVal, float floatVal, Paint paint) {
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint);
      float amount = Math.abs(floatVal);
      boolean matched;
      if (nebulaPaint.getPathEffect() == null) {
         matched = false;
      } else {
         NebulaPath nebulaPath = new NebulaPath();
         int idx = (int)(longVal >> 32);
         float amount2 = Float.intBitsToFloat(idx) - amount;
         idx = (int)(longVal & 4294967295L);
         float amount3 = Float.intBitsToFloat(idx) - amount;
         idx = (int)(longVal >> 32);
         float amount4 = Float.intBitsToFloat(idx) + amount;
         idx = (int)(longVal & 4294967295L);
         nebulaPath.addOval(new Rect(amount2, amount3, amount4, Float.intBitsToFloat(idx) + amount));
         this.drawPath(nebulaPath, nebulaPaint);
         matched = true;
      }

      if (!matched) {
         int index = (int)(longVal >> 32);
         float amount5 = Float.intBitsToFloat(index) - amount;
         index = (int)(longVal & 4294967295L);
         float amount6 = Float.intBitsToFloat(index) - amount;
         index = (int)(longVal >> 32);
         float amount7 = Float.intBitsToFloat(index) + amount;
         index = (int)(longVal & 4294967295L);
         this.drawRoundRectCorners(amount5, amount6, amount7, Float.intBitsToFloat(index) + amount, amount, amount, amount, amount, amount, amount, amount, amount, nebulaPaint);
      }
   }

   @Override
   public void drawImage_d_4ec7I(ImageBitmap imageBitmap, long longVal, Paint paint) {
      float width = (float)imageBitmap.getWidth();
      float height = (float)imageBitmap.getHeight();
      int idx = (int)(longVal >> 32);
      float amount = Float.intBitsToFloat(idx);
      idx = (int)(longVal & 4294967295L);
      float amount2 = Float.intBitsToFloat(idx);
      idx = (int)(longVal >> 32);
      float amount3 = Float.intBitsToFloat(idx) + (float)imageBitmap.getWidth();
      idx = (int)(longVal & 4294967295L);
      this.drawImageSubrect(imageBitmap, 0.0F, 0.0F, width, height, amount, amount2, amount3, Float.intBitsToFloat(idx) + (float)imageBitmap.getHeight(), paint);
   }

   @Override
   public void drawImageRect_HPBpro0(ImageBitmap imageBitmap, long longVal, long longVal2, long longVal3, long longVal4, Paint paint) {
      float amount = (float)ComposeTextUnitReflectBridge.IntOffset_getX_impl(longVal);
      float amount2 = (float)ComposeTextUnitReflectBridge.IntOffset_getY_impl(longVal);
      int idx = ComposeTextUnitReflectBridge.IntOffset_getX_impl(longVal);
      float amount3 = (float)(idx + (int)(longVal2 >> 32));
      int index = ComposeTextUnitReflectBridge.IntOffset_getY_impl(longVal);
      float amount4 = (float)(index + (int)(longVal2 & 4294967295L));
      float amount5 = (float)ComposeTextUnitReflectBridge.IntOffset_getX_impl(longVal3);
      float amount6 = (float)ComposeTextUnitReflectBridge.IntOffset_getY_impl(longVal3);
      int index2 = ComposeTextUnitReflectBridge.IntOffset_getX_impl(longVal3);
      float amount7 = (float)(index2 + (int)(longVal4 >> 32));
      int index3 = ComposeTextUnitReflectBridge.IntOffset_getY_impl(longVal3);
      this.drawImageSubrect(imageBitmap, amount, amount2, amount3, amount4, amount5, amount6, amount7, (float)(index3 + (int)(longVal4 & 4294967295L)), paint);
   }

   @Override
   public void concat_58bKbWc(float[] floatVals) {
      this.canvasState.concatMatrix(floatVals);
   }

   @Override
   public void drawVertices_TPEHhCM(Vertices vertices, int idx, Paint paint) {
      NebulaPath nebulaPath = new NebulaPath();
      float[] positions = vertices.getPositions();
      short[] indices = vertices.getIndices();
      int index = indices.length != 0 ? indices.length : positions.length / 2;

      for (int i = 0;
         i + 2 < index;
         i += ComposeGraphicsReflectBridge.VertexMode_equals_impl0(
               ComposeGraphicsReflectBridge.Vertices_getVertexMode_c2xauaI(vertices), ComposeGraphicsReflectBridge.VertexMode$Companion_getTriangles_c2xauaI(VertexMode.Companion)
            )
            ? 3
            : 1
      ) {
         long val = packVertexPoint(positions, resolveVertexIndex(indices, i));
         long val2 = packVertexPoint(positions, resolveVertexIndex(indices, i + 1));
         long val3 = packVertexPoint(positions, resolveVertexIndex(indices, i + 2));
         int index2 = (int)(val >> 32);
         float amount = Float.intBitsToFloat(index2);
         index2 = (int)(val & 4294967295L);
         nebulaPath.moveTo(amount, Float.intBitsToFloat(index2));
         index2 = (int)(val2 >> 32);
         amount = Float.intBitsToFloat(index2);
         index2 = (int)(val2 & 4294967295L);
         nebulaPath.lineTo(amount, Float.intBitsToFloat(index2));
         index2 = (int)(val3 >> 32);
         amount = Float.intBitsToFloat(index2);
         index2 = (int)(val3 & 4294967295L);
         nebulaPath.lineTo(amount, Float.intBitsToFloat(index2));
         nebulaPath.close();
      }

      this.drawPath(nebulaPath, paint);
   }

   @Override
   public void clipRect_N_I0leg(float floatVal, float floatVal2, float floatVal3, float floatVal4, int idx) {
      this.clipManager.processFactor(floatVal, floatVal2, floatVal3, floatVal4, idx);
   }

   @Override
   public void drawRoundRect(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, Paint paint) {
      float amount = Math.min(floatVal, floatVal3);
      float amount2 = Math.max(floatVal, floatVal3);
      float amount3 = Math.min(floatVal2, floatVal4);
      float amount4 = Math.max(floatVal2, floatVal4);
      float amount5 = RangesKt.coerceIn(floatVal5, 0.0F, (amount2 - amount) / 2.0F);
      float amount6 = RangesKt.coerceIn(floatVal6, 0.0F, (amount4 - amount3) / 2.0F);
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint);
      boolean flag;
      if (nebulaPaint.getPathEffect() == null) {
         flag = false;
      } else {
         NebulaPath nebulaPath = new NebulaPath();
         nebulaPath.addRoundRect(RoundRectKt.RoundRect(amount, amount3, amount2, amount4, amount5, amount6));
         this.drawPath(nebulaPath, nebulaPaint);
         flag = true;
      }

      if (!flag) {
         this.drawRoundRectCorners(amount, amount3, amount2, amount4, amount5, amount5, amount5, amount5, amount6, amount6, amount6, amount6, nebulaPaint);
      }
   }

   public final float[] transformBounds(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      DeviceBounds deviceBounds = this.canvasState.mapRectBounds(floatVal, floatVal2, floatVal3, floatVal4);
      float left = deviceBounds.getLeft();
      float top = deviceBounds.getTop();
      float right = deviceBounds.getRight();
      float bottom = deviceBounds.getBottom();
      return new float[]{left, top, right, bottom};
   }

   public final float[] copyTransformMatrix() {
      float[] matrix = this.canvasState.getMatrix();
      return Arrays.copyOf(matrix, matrix.length);
   }

   private GpuTextureView compositeOffscreenLayer(NebulaComposeCanvas.OffscreenLayerState offscreenLayerState, Function1 callback) {
      GpuTextureResource clientInterface = offscreenLayerState.getRenderTarget().getClientInterface();
      int idx = 0;
      idx = offscreenLayerState.getRenderTarget().getCount();
      int index = 0;
      index = offscreenLayerState.getRenderTarget().getPrimaryCount();
      float amount = 0.0F;
      amount = (float)offscreenLayerState.getOffsetX();
      float amount2 = 0.0F;
      amount2 = (float)offscreenLayerState.getOffsetY();
      int index2 = 0;
      index2 = 1;
      ResolvedRenderEffect blurEffect = offscreenLayerState.getBlurEffect();
      if (blurEffect != null) {
         amount += blurEffect.getOffsetX();
         amount2 += blurEffect.getOffsetY();
         if (blurEffect.getBlurRadiusX() > 0.0F || blurEffect.getBlurRadiusY() > 0.0F) {
            UiBlurShader.DataHolder dataHolder = UiBlurShader.computeDataHolder(
               UiBlurShader.INSTANCE, clientInterface, idx, index, blurEffect.getBlurRadiusX(), blurEffect.getBlurRadiusY(), blurEffect.isUseDecalTileMode(), null, null, false, callback, 448, null
            );
            clientInterface = dataHolder.getContext();
            idx = dataHolder.getCount();
            index = dataHolder.getCountPrimary();
            index2 = dataHolder.getCountSecondary();
            amount -= (float)dataHolder.getCountFallback();
            amount2 -= (float)dataHolder.getCountFallback();
         }
      }

      TextureBindingContent textureBindingContent = new TextureBindingContent(clientInterface.getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary());
      float amount3 = (float)idx / (float)clientInterface.getWidth();
      float amount4 = 1.0F - (float)index / (float)clientInterface.getHeight();
      CanvasTransformState canvasState2 = this.canvasState;
      float[] matrix = canvasState2.getMatrix();
      float[] floatVals = new float[16];
      CanvasTransformState.COMPANION.setIdentity(floatVals);
      canvasState2.setMatrix(floatVals);

      try {
         this.primitiveDrawer
            .processTextureBinding(textureBindingContent, 0.0F, 1.0F, amount3, amount4, amount, amount2, amount + (float)(idx * index2), amount2 + (float)(index * index2), offscreenLayerState.getLayerPaint(), 0, 0.0F);
      } finally {
         canvasState2.setMatrix(matrix);
      }

      return clientInterface.getTextureView();
   }

   @Override
   public void drawBlurredRect(Rect rect, float floatVal, float floatVal2, float floatVal3) {
      BatchRenderAccumulator initialClip = this.canvasState.getInitialClip();
      if (initialClip instanceof GuiGraphicsComposeSink) {
         GuiGraphicsComposeSink guiGraphicsComposeSink = (initialClip instanceof GuiGraphicsComposeSink ? (GuiGraphicsComposeSink)initialClip : null);
         LayerRenderCache.INSTANCE.invalidateCurrentRecording();
         ComposeClipMask scissorBounds = this.canvasState.getScissorBounds();
         if (!scissorBounds.isState() && !(floatVal3 <= 0.0F)) {
            DeviceBounds deviceBounds = this.canvasState.mapRectBounds(rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom());
            float left = deviceBounds.getLeft();
            float top = deviceBounds.getTop();
            float right = deviceBounds.getRight();
            float bottom = deviceBounds.getBottom();
            int savedClipDepth = this.canvasState.getSavedClipDepth();
            int savedLayerDepth = this.canvasState.getSavedLayerDepth();
            UiBlurShader.DataHolder dataHolder = ComposeRenderCoordinator.INSTANCE
               .resolveCount(
                  guiGraphicsComposeSink.getCount(),
                  floatVal3,
                  Math.max(left, scissorBounds.getFactor()) + (float)savedClipDepth,
                  Math.max(top, scissorBounds.getPrimaryFactor()) + (float)savedLayerDepth,
                  Math.min(right, scissorBounds.getSecondaryFactor()) + (float)savedClipDepth,
                  Math.min(bottom, scissorBounds.getAlternateFactor()) + (float)savedLayerDepth
               );
            if (this.canvasState.getCurrentClip() != this.canvasState.getInitialClip()) {
               if (this.activeLayer != null) {
                  this.activeLayer.setDeferredBackdrop(true);
               }

               for (NebulaComposeCanvas.SavedCanvasState savedCanvasState : ((Iterable<NebulaComposeCanvas.SavedCanvasState>)(this.savedStates))) {
                  NebulaComposeCanvas.OffscreenLayerState parentLayer = savedCanvasState.getParentLayer();
                  if (parentLayer != null) {
                     parentLayer.setDeferredBackdrop(true);
                  }
               }
            }

            this.canvasState.getCurrentClip().flushPendingBatch();
            this.save();
            float left2 = rect.getLeft();
            float top2 = rect.getTop();
            float right2 = rect.getRight();
            float bottom2 = rect.getBottom();
            float[] floatVals = new float[]{floatVal, floatVal, floatVal, floatVal};
            float[] floatVals2 = new float[]{floatVal2, floatVal2, floatVal2, floatVal2};
            this.applyRoundedClip(left2, top2, right2, bottom2, floatVals, floatVals2);
            GpuTextureResource context = dataHolder.getContext();
            float countSecondary = (float)dataHolder.getCountSecondary();
            NebulaPaint nebulaPaint = new NebulaPaint();
            float amount = left + (float)savedClipDepth;
            float amount2 = top + (float)savedLayerDepth;
            float amount3 = right + (float)savedClipDepth;
            float amount4 = bottom + (float)savedLayerDepth;
            CanvasTransformState canvasState2 = this.canvasState;
            float[] matrix = canvasState2.getMatrix();
            float[] floatVals3 = new float[16];
            CanvasTransformState.COMPANION.setIdentity(floatVals3);
            canvasState2.setMatrix(floatVals3);

            try {
               this.primitiveDrawer
                  .processTextureBinding(
                     new TextureBindingContent(context.getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary()),
                     amount / countSecondary / (float)context.getWidth(),
                     1.0F - amount2 / countSecondary / (float)context.getHeight(),
                     amount3 / countSecondary / (float)context.getWidth(),
                     1.0F - amount4 / countSecondary / (float)context.getHeight(),
                     left,
                     top,
                     right,
                     bottom,
                     nebulaPaint,
                     0,
                     0.0F
                  );
            } finally {
               canvasState2.setMatrix(matrix);
            }

            this.restore();
         }
      }
   }

   public final void drawCustomPipelineQuad(RenderPipeline renderPipeline, TextureBindingContent textureBindingContent, Rect rect, float[] floatVals, float[] floatVals2, float[] floatVals3) {
      ComposePaintPipeline.DrawCommand nestedState = this.primitiveDrawer.getNestedState();
      nestedState.setRenderPipeline(renderPipeline);
      nestedState.setFactor(floatVals[0]);
      nestedState.setPrimaryFactor(floatVals[1]);
      nestedState.setSecondaryFactor(floatVals[2]);
      nestedState.setAlternateFactor(floatVals[3]);
      nestedState.setCount(-1);
      nestedState.setPrimaryCount(-1);
      nestedState.setTextureBinding(null);
      nestedState.setSecondaryCount(0);
      this.primitiveDrawer
         .processCount(
            -1,
            4,
            rect.getLeft(),
            rect.getTop(),
            rect.getRight(),
            rect.getBottom(),
            0.0F,
            floatVals2[0],
            floatVals2[1],
            floatVals2[2],
            floatVals2[3],
            floatVals3[0],
            floatVals3[1],
            floatVals3[2],
            floatVals3[3],
            0.0F,
            textureBindingContent
         );
   }

   private static final int resolveVertexIndex(short[] shortVals, int idx) {
      return shortVals.length != 0 ? shortVals[idx] : idx;
   }

   @Override
   public void drawGlyphRun(GlyphRun glyphRun, float floatVal, float floatVal2, Paint paint) {
      this.layerCompositor.drawGlyphRun(glyphRun, floatVal, floatVal2, ComposeGraphicsConversions.asNebulaPaint(paint));
   }

   private static final long packVertexPoint(float[] floatVals, int idx) {
      float amount = floatVals[idx * 2];
      float amount2 = floatVals[idx * 2 + 1];
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
   }

   private void drawImageSubrect(ImageBitmap imageBitmap, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, float floatVal8, Paint paint) {
      NebulaPaint nebulaPaint2 = ComposeGraphicsConversions.asNebulaPaint(paint);
      boolean flag = this.drawWithBlurFilter(
         nebulaPaint2, new Rect(floatVal5, floatVal6, floatVal7, floatVal8), ((kotlin.jvm.functions.Function1) nebulaPaint -> NebulaComposeCanvas.drawBlurredImageSubrect(this, imageBitmap, floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7, floatVal8, (NebulaPaint) nebulaPaint))
      );
      if (!flag) {
         TextureAtlasRegion textureAtlasRegion = ComposeImageTextureCache.INSTANCE.resolveImageBitmap(imageBitmap, ComposeGraphicsReflectBridge.Paint_getFilterQuality_f_v9h1I(paint));
         if (textureAtlasRegion != null) {
            TextureAtlasRegion textureAtlasRegion2 = textureAtlasRegion;
            float amount = (textureAtlasRegion2.getSecondaryFactor() - textureAtlasRegion2.getFactor()) / (float)imageBitmap.getWidth();
            float amount2 = (textureAtlasRegion2.getAlternateFactor() - textureAtlasRegion2.getPrimaryFactor()) / (float)imageBitmap.getHeight();
            this.primitiveDrawer
               .processTextureBinding(
                  textureAtlasRegion2.getTextureBinding(),
                  textureAtlasRegion2.getFactor() + floatVal * amount,
                  textureAtlasRegion2.getPrimaryFactor() + floatVal2 * amount2,
                  textureAtlasRegion2.getFactor() + floatVal3 * amount,
                  textureAtlasRegion2.getPrimaryFactor() + floatVal4 * amount2,
                  floatVal5,
                  floatVal6,
                  floatVal7,
                  floatVal8,
                  nebulaPaint2,
                  0,
                  0.0F
               );
         }
      }
   }

   @Override
   public void translate(float floatVal, float floatVal2) {
      this.canvasState.translate(floatVal, floatVal2);
   }

   private void drawRoundRectCorners(
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      float floatVal5,
      float floatVal6,
      float floatVal7,
      float floatVal8,
      float floatVal9,
      float floatVal10,
      float floatVal11,
      float floatVal12,
      NebulaPaint nebulaPaint
   ) {
      NebulaBlurFilter strokeStyle = nebulaPaint.getStrokeStyle();
      if (strokeStyle != null) {
         if (ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(
            nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
         )) {
            NebulaPath nebulaPath = new NebulaPath();
            long val = (long)Float.floatToRawIntBits(floatVal5);
            long val2 = (long)Float.floatToRawIntBits(floatVal9);
            long val3 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
            val = (long)Float.floatToRawIntBits(floatVal6);
            val2 = (long)Float.floatToRawIntBits(floatVal10);
            long val4 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
            val = (long)Float.floatToRawIntBits(floatVal7);
            val2 = (long)Float.floatToRawIntBits(floatVal11);
            long val5 = ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L);
            val = (long)Float.floatToRawIntBits(floatVal8);
            val2 = (long)Float.floatToRawIntBits(floatVal12);
            nebulaPath.addRoundRect(
               KotlinReflectBridge.newSynthetic(RoundRect.class, "(FFFFJJJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", floatVal, floatVal2, floatVal3, floatVal4, val3, val4, val5, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), null)
            );
            this.drawPath(nebulaPath, nebulaPaint);
         } else if (this.primitiveDrawer.isComposePaint(nebulaPaint)) {
            float radius = strokeStyle.getRadius();
            this.primitiveDrawer
               .processCount(
                  4,
                  0,
                  floatVal,
                  floatVal2,
                  floatVal3,
                  floatVal4,
                  3.0F * radius,
                  (floatVal5 + floatVal9) * 0.5F,
                  (floatVal6 + floatVal10) * 0.5F,
                  (floatVal7 + floatVal11) * 0.5F,
                  (floatVal8 + floatVal12) * 0.5F,
                  0.0F,
                  radius,
                  0.0F,
                  0.0F,
                  0.0F,
                  null
               );
         }
      } else if (this.primitiveDrawer.isComposePaint(nebulaPaint)) {
         if (ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(
            nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
         )) {
            float amount = nebulaPaint.getStrokeWidth() * 0.5F;
            this.primitiveDrawer.processCount(0, 1, floatVal, floatVal2, floatVal3, floatVal4, amount, floatVal5, floatVal6, floatVal7, floatVal8, floatVal9, floatVal10, floatVal11, floatVal12, amount, null);
         } else {
            this.primitiveDrawer.processCount(0, 0, floatVal, floatVal2, floatVal3, floatVal4, 0.0F, floatVal5, floatVal6, floatVal7, floatVal8, floatVal9, floatVal10, floatVal11, floatVal12, 0.0F, null);
         }
      }
   }

   private ResolvedRenderEffect transformBlurEffect(ResolvedRenderEffect resolvedRenderEffect) {
      float[] matrix = this.canvasState.getMatrix();
      float amount = (float)Math.hypot((double)matrix[0], (double)matrix[1]);
      float amount2 = (float)Math.hypot((double)matrix[4], (double)matrix[5]);
      float amount3 = matrix[0] * resolvedRenderEffect.getOffsetX() + matrix[4] * resolvedRenderEffect.getOffsetY();
      float amount4 = matrix[1] * resolvedRenderEffect.getOffsetX() + matrix[5] * resolvedRenderEffect.getOffsetY();
      return new ResolvedRenderEffect(resolvedRenderEffect.getBlurRadiusX() * amount, resolvedRenderEffect.getBlurRadiusY() * amount2, resolvedRenderEffect.isUseDecalTileMode(), amount3, amount4);
   }

   public final void applyRoundedClip(float floatVal, float floatVal2, float floatVal3, float floatVal4, float[] floatVals, float[] floatVals2) {
      this.clipManager.processFactor(floatVal, floatVal2, floatVal3, floatVal4, floatVals, floatVals2);
   }

   public final float getCurrentScale() {
      return this.canvasState.getMaxScale();
   }

   public final float[] getClipBounds() {
      ComposeClipMask scissorBounds = this.canvasState.getScissorBounds();
      return new float[]{scissorBounds.getFactor(), scissorBounds.getPrimaryFactor(), scissorBounds.getSecondaryFactor(), scissorBounds.getAlternateFactor()};
   }

   public final void withIdentityMatrix(Function0 action) {
      CanvasTransformState canvasState2 = this.canvasState;
      float[] matrix = canvasState2.getMatrix();
      float[] floatVals = new float[16];
      CanvasTransformState.COMPANION.setIdentity(floatVals);
      canvasState2.setMatrix(floatVals);

      try {
         action.invoke();
      } finally {
         canvasState2.setMatrix(matrix);
      }
   }

   @Override
   public void drawCustomLayer(Rect rect, Function1 callback) {
      ComposeClipMask scissorBounds = this.canvasState.getScissorBounds();
      if (!scissorBounds.isState()) {
         float[] floatVals;
         if (rect != null) {
            DeviceBounds deviceBounds = this.canvasState.mapRectBounds(rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom());
            float left = deviceBounds.getLeft();
            float top = deviceBounds.getTop();
            float right = deviceBounds.getRight();
            float bottom = deviceBounds.getBottom();
            float[] floatVals2 = new float[]{
               Math.max(left, scissorBounds.getFactor()),
               Math.max(top, scissorBounds.getPrimaryFactor()),
               Math.min(right, scissorBounds.getSecondaryFactor()),
               Math.min(bottom, scissorBounds.getAlternateFactor())
            };
            if (floatVals2[2] <= floatVals2[0] || floatVals2[3] <= floatVals2[1]) {
               return;
            }

            floatVals = floatVals2;
         } else {
            floatVals = null;
         }

         float[] floatVals3 = floatVals;
         float[] matrix = this.canvasState.getMatrix();
         LayerRenderCache.INSTANCE.submitDrawCommand(
            this.canvasState.getCurrentClip(),
            new ComposeBlurCommand(
               Arrays.copyOf(matrix, matrix.length), scissorBounds.getFactor(), scissorBounds.getPrimaryFactor(), scissorBounds.getSecondaryFactor(), scissorBounds.getAlternateFactor(), floatVals3, callback
            )
         );
      }
   }

   public static final Unit invokeLayerContent(CanvasDisplayList canvasDisplayList, NebulaComposeCanvas nebulaComposeCanvas) {
      canvasDisplayList.replay(nebulaComposeCanvas);
      return Unit.INSTANCE;
   }

   @Override
   public void drawGraphicsLayer(NebulaGraphicsLayer nebulaGraphicsLayer) {
      CanvasDisplayList renderTexture = nebulaGraphicsLayer.getRenderTexture();
      if (renderTexture != null) {
         CanvasDisplayList canvasDisplayList = renderTexture;
         this.save();
         this.concat_58bKbWc(nebulaGraphicsLayer.getScaleArray());
         if (nebulaGraphicsLayer.getShadowElevation() > 0.0F) {
            NebulaComposeCanvas.ElevationShadowRenderer.INSTANCE.drawElevationShadow(this, nebulaGraphicsLayer);
         }

         nebulaGraphicsLayer.setImmediateCanvas(this);
         if (nebulaGraphicsLayer.isGraphicsLayerNow()) {
            this.saveLayerWithEffect(nebulaGraphicsLayer.getRect(), nebulaGraphicsLayer.getPaint(), nebulaGraphicsLayer.getComponent());
            canvasDisplayList.replay(this);
            this.restore();
         } else {
            CanvasTransformState canvasState2 = this.canvasState;
            canvasState2.setAlpha(canvasState2.getAlpha() * nebulaGraphicsLayer.getAlpha());
            LayerRenderCache.INSTANCE.drawOrReplayLayer(nebulaGraphicsLayer, canvasDisplayList, this.canvasState, ((kotlin.jvm.functions.Function0) () -> NebulaComposeCanvas.invokeLayerContent(canvasDisplayList, this)));
         }

         this.restore();
      }
   }

   public static final Unit drawBlurredImageSubrect(
      NebulaComposeCanvas nebulaComposeCanvas,
      ImageBitmap imageBitmap,
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      float floatVal5,
      float floatVal6,
      float floatVal7,
      float floatVal8,
      NebulaPaint nebulaPaint
   ) {
      nebulaComposeCanvas.drawImageSubrect(imageBitmap, floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7, floatVal8, nebulaPaint);
      return Unit.INSTANCE;
   }

   @Override
   public void saveLayer(Rect rect, Paint paint) {
      this.saveLayerWithEffect(rect, paint, null);
   }

   public final void flushAndRestoreAll() {
      while (!this.savedStates.isEmpty()) {
         this.restore();
      }

      this.canvasState.getCurrentClip().flushPendingBatch();
   }

   public final float getScreenScale() {
      return (float)Math.hypot((double)this.canvasState.getInitialMatrix()[0], (double)this.canvasState.getInitialMatrix()[1]);
   }

   public final boolean isClipEmpty() {
      return this.canvasState.isUniformAxisAligned();
   }

   private void drawShaderClippedPath(NebulaPath nebulaPath, NebulaPaint nebulaPaint) {
      float amount = RangesKt.coerceAtLeast(this.canvasState.getMaxScale(), 0.001F);
      NebulaPath nebulaPath2;
      if (ComposeGraphicsReflectBridge.PaintingStyle_equals_impl0(
         nebulaPaint.getStyle_TiuSbCo(), ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
      )) {
         NebulaPath nebulaPath3 = new NebulaPath();
         float amount2 = 0.2F / amount;
         float amount3 = nebulaPaint.getStrokeWidth() > 0.0F ? nebulaPaint.getStrokeWidth() : 1.0F / amount;

         for (PolygonContour polygonContour : ((Iterable<PolygonContour>)(PathStrokeTessellator.INSTANCE
            .tessellateStroke(
               PathFlattener.flattenWithDefaults(PathFlattener.INSTANCE, nebulaPath, amount2, null, 4, null),
               amount3,
               nebulaPaint.getStrokeCap_KaPHkGw(),
               nebulaPaint.getStrokeJoin_LxFBmk8(),
               nebulaPaint.getStrokeMiterLimit(),
               amount2
            )))) {
            nebulaPath3.moveTo(polygonContour.getFactorArray()[0], polygonContour.getPrimaryFactorArray()[0]);
            int idx = 1;

            for (int i = polygonContour.getCount(); idx < i; idx++) {
               nebulaPath3.lineTo(polygonContour.getFactorArray()[idx], polygonContour.getPrimaryFactorArray()[idx]);
            }

            nebulaPath3.close();
         }

         nebulaPath2 = nebulaPath3;
      } else {
         nebulaPath2 = nebulaPath;
      }

      NebulaPath nebulaPath4 = nebulaPath2;
      Rect bounds = nebulaPath4.getBounds();
      NebulaPaint nebulaPaint2 = nebulaPaint.getNebulaPaint();
      nebulaPaint2.setStyle_k9PVt8s(ComposeGraphicsReflectBridge.PaintingStyle$Companion_getFill_TiuSbCo(PaintingStyle.Companion));
      nebulaPaint2.setStrokeStyle(null);
      this.save();
      this.clipPath_mtrdD_E(nebulaPath4, ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion));
      this.drawRect(bounds.getLeft(), bounds.getTop(), bounds.getRight(), bounds.getBottom(), nebulaPaint2);
      this.restore();
   }

   public final void drawTransientMask(TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder, float floatVal, float floatVal2, float floatVal3, float floatVal4, NebulaPaint nebulaPaint) {
      if (this.primitiveDrawer.isComposePaint(nebulaPaint)) {
         this.primitiveDrawer
            .processCount(
               3,
               4,
               floatVal,
               floatVal2,
               floatVal3,
               floatVal4,
               0.0F,
               gpuTextureHolderHolder.getRatio(),
               gpuTextureHolderHolder.getRatioPrimary(),
               gpuTextureHolderHolder.getRatioSecondary(),
               gpuTextureHolderHolder.getRatioFallback(),
               1.0F,
               0.0F,
               0.0F,
               0.0F,
               0.0F,
               new TextureBindingContent(gpuTextureHolderHolder.getGpuTextureHolder().getTextureView(), ComposeGpuResources.INSTANCE.getGpuSamplerPrimary())
            );
      }
   }

   public NebulaComposeCanvas(BatchRenderAccumulator batchRenderAccumulator, int idx, int index, float[] floatVals, ComposeClipMask composeClipMask, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 8) != 0) {
         floatVals = null;
      }

      if ((offset & 16) != 0) {
         composeClipMask = null;
      }

      this(batchRenderAccumulator, idx, index, floatVals, composeClipMask);
   }

   public NebulaComposeCanvas(BatchRenderAccumulator batchRenderAccumulator, int idx, int index, float[] floatVals, ComposeClipMask composeClipMask) {
      super();
      this.canvasState = new CanvasTransformState(batchRenderAccumulator, idx, index, floatVals, composeClipMask);
      this.primitiveDrawer = new ComposePaintPipeline(this.canvasState);
      this.clipManager = new ComposeClipStack(this.canvasState);
      this.layerCompositor = new CanvasGlyphRenderer(this, this.canvasState, this.primitiveDrawer);
      this.savedStates = new ArrayList();
      this.maskPool = ComposeGpuResources.INSTANCE;
   }

   @Override
   public void scale(float floatVal, float floatVal2) {
      this.canvasState.scale(floatVal, floatVal2);
   }

   @Override
   public void save() {
      Collection savedStates2 = this.savedStates;
      float[] matrix = this.canvasState.getMatrix();
      savedStates2.add(
         new NebulaComposeCanvas.SavedCanvasState(
            Arrays.copyOf(matrix, matrix.length),
            this.canvasState.getScissorBounds(),
            this.canvasState.getAlpha(),
            this.canvasState.getCurrentClip(),
            this.activeLayer,
            this.canvasState.getSavedClipDepth(),
            this.canvasState.getSavedLayerDepth()
         )
      );
      this.activeLayer = null;
   }

   @Override
   public void rotate(float floatVal) {
      this.canvasState.rotateDegrees(floatVal);
   }

   @Override
   public void restore() {
      NebulaComposeCanvas.SavedCanvasState savedCanvasState = (NebulaComposeCanvas.SavedCanvasState)CollectionsKt.removeLastOrNull(this.savedStates);
      if (savedCanvasState != null) {
         NebulaComposeCanvas.SavedCanvasState savedCanvasState2 = savedCanvasState;
         NebulaComposeCanvas.OffscreenLayerState activeLayer2 = this.activeLayer;
         if (activeLayer2 != null) {
            this.canvasState.getCurrentClip().flushPendingBatch();
         }

         this.canvasState.setMatrix(savedCanvasState2.getTransformMatrix());
         this.canvasState.setScissorBounds(savedCanvasState2.getClipState());
         this.canvasState.setAlpha(savedCanvasState2.getAlpha());
         this.canvasState.setCurrentClip(savedCanvasState2.getDrawTarget());
         this.activeLayer = savedCanvasState2.getParentLayer();
         this.canvasState.setSavedClipDepth(savedCanvasState2.getOriginX());
         this.canvasState.setSavedLayerDepth(savedCanvasState2.getOriginY());
         if (activeLayer2 != null) {
            this.maskPool.registerOffscreenBuffer(activeLayer2.getRenderTarget());
            BatchRenderAccumulator initialClip = this.canvasState.getInitialClip();
            GuiGraphicsComposeSink guiGraphicsComposeSink = initialClip instanceof GuiGraphicsComposeSink ? (GuiGraphicsComposeSink)initialClip : null;
            if (activeLayer2.isDeferredBackdrop() && (!(this.activeLayer != null) || (!this.activeLayer.isDeferredBackdrop())) && guiGraphicsComposeSink != null) {
               ArrayList list = new ArrayList(this.maskPool.resolveItems(activeLayer2.getPoolMark()));
               this.canvasState.getCurrentClip().flushPendingBatch();
               GpuTextureView gpuTextureView = this.compositeOffscreenLayer(activeLayer2, ((kotlin.jvm.functions.Function1) composeOffscreenBuffer -> NebulaComposeCanvas.collectDeferredTarget(list, (ComposeOffscreenBuffer) composeOffscreenBuffer)));
               ComposeRenderCoordinator.INSTANCE.registerCount(guiGraphicsComposeSink.getCount(), gpuTextureView, list);
            } else {
               compositeOffscreenLayerWithDefault(this, activeLayer2, null, 2, null);
            }
         }
      }
   }

   @Override
   public void skew(float floatVal, float floatVal2) {
      this.canvasState.skew(floatVal, floatVal2);
   }

   public static GpuTextureView compositeOffscreenLayerWithDefault(NebulaComposeCanvas nebulaComposeCanvas, NebulaComposeCanvas.OffscreenLayerState offscreenLayerState, Function1 callback, int idx, Object obj) {
      if ((idx & 2) != 0) {
         callback = ((kotlin.jvm.functions.Function1) (_a0) -> { ((ComposeGpuResources)(ComposeGpuResources.INSTANCE)).registerOffscreenBuffer(((zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer) _a0)); return kotlin.Unit.INSTANCE; });
      }

      return nebulaComposeCanvas.compositeOffscreenLayer(offscreenLayerState, callback);
   }

   public final boolean drawWithBlurFilter(NebulaPaint nebulaPaint, Rect rect, Function1 callback) {
      NebulaBlurFilter strokeStyle = nebulaPaint.getStrokeStyle();
      if (strokeStyle == null) {
         return false;
      } else {
         NebulaBlurFilter nebulaBlurFilter = strokeStyle;
         NebulaPaint nebulaPaint2 = nebulaPaint.getNebulaPaint();
         nebulaPaint2.setStrokeStyle(null);
         nebulaPaint2.setBlendMode_s9anfk8(ComposeGraphics.blendModeSrcOver());
         NebulaPaint nebulaPaint3 = new NebulaPaint();
         nebulaPaint3.setBlendMode_s9anfk8(nebulaPaint.getBlendMode_0nO6VwU());
         float amount = 3.0F * nebulaBlurFilter.getRadius();
         this.saveLayerWithEffect(rect.inflate(amount), nebulaPaint3, new ResolvedRenderEffect(nebulaBlurFilter.getRadius(), nebulaBlurFilter.getRadius(), true, 0.0F, 0.0F));
         callback.invoke(nebulaPaint2);
         this.restore();
         return true;
      }
   }

   public final void saveLayerWithEffect(Rect rect, Paint paint, ResolvedRenderEffect resolvedRenderEffect) {
      LayerRenderCache.INSTANCE.invalidateCurrentRecording();
      this.save();
      NebulaPaint nebulaPaint = ComposeGraphicsConversions.asNebulaPaint(paint).getNebulaPaint();
      ComposeClipMask scissorBounds = this.canvasState.getScissorBounds();
      DeviceBounds deviceBounds = this.canvasState.mapRectBounds(rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom());
      float left = deviceBounds.getLeft();
      float top = deviceBounds.getTop();
      float right = deviceBounds.getRight();
      float bottom = deviceBounds.getBottom();
      int idx = (int)((float)Math.floor((double)Math.max(left, scissorBounds.getFactor())));
      int index = (int)((float)Math.floor((double)Math.max(top, scissorBounds.getPrimaryFactor())));
      int index2 = (int)((float)Math.ceil((double)Math.min(right, scissorBounds.getSecondaryFactor())));
      int index3 = (int)((float)Math.ceil((double)Math.min(bottom, scissorBounds.getAlternateFactor())));
      if (index2 > idx && index3 > index) {
         int index4 = Math.min(index2 - idx, 8192);
         int index5 = Math.min(index3 - index, 8192);
         ComposeOffscreenBuffer composeOffscreenBuffer = this.maskPool.createOffscreenBuffer(index4, index5);
         this.activeLayer = new NebulaComposeCanvas.OffscreenLayerState(composeOffscreenBuffer, idx, index, nebulaPaint, resolvedRenderEffect != null ? this.transformBlurEffect(resolvedRenderEffect) : null, this.maskPool.getCount());
         this.canvasState.setCurrentClip(new OffscreenComposeSink(composeOffscreenBuffer));
         CanvasTransformState canvasState2 = this.canvasState;
         canvasState2.setSavedClipDepth(canvasState2.getSavedClipDepth() + idx);
         canvasState2 = this.canvasState;
         canvasState2.setSavedLayerDepth(canvasState2.getSavedLayerDepth() + index);
         float[] matrix = this.canvasState.getMatrix();

         for (int i = 0; i < 4; i++) {
            float amount = matrix[i * 4 + 3];
            int index6 = i * 4;
            matrix[index6] -= (float)idx * amount;
            index6 = i * 4 + 1;
            matrix[index6] -= (float)index * amount;
         }

         this.canvasState.setScissorBounds(scissorBounds.createCount(-idx, -index).createFactor(0.0F, 0.0F, (float)index4, (float)index5));
         this.canvasState.setAlpha(1.0F);
      } else {
         this.canvasState.setScissorBounds(ComposeClipStack.COMPANION.getState());
      }
   }

   public final void drawScreenSpaceShadow(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, long longVal) {
      NebulaPaint nebulaPaint = new NebulaPaint();
      nebulaPaint.setColor_8_81llA(longVal);
      CanvasTransformState canvasState2 = this.canvasState;
      float[] matrix = canvasState2.getMatrix();
      float[] floatVals = new float[16];
      CanvasTransformState.COMPANION.setIdentity(floatVals);
      canvasState2.setMatrix(floatVals);

      try {
         if (this.primitiveDrawer.isComposePaint(nebulaPaint)) {
            this.primitiveDrawer.processCount(4, 0, floatVal, floatVal2, floatVal3, floatVal4, 0.0F, floatVal5, floatVal5, floatVal5, floatVal5, 1.0F, floatVal6, floatVal7, 0.0F, 0.0F, null);
         }
      } finally {
         canvasState2.setMatrix(matrix);
      }
   }

   private boolean shaderRequiresPathClip(NebulaPlatformShader nebulaPlatformShader) {
      return switch ((Object) (nebulaPlatformShader)) {
         case zip.nebula.client.ui.shader.NebulaPlatformShader.ImageBitmapShader _ -> true;
         case zip.nebula.client.ui.shader.NebulaPlatformShader.TransformedShader _ -> this.shaderRequiresPathClip(((NebulaPlatformShader.TransformedShader)nebulaPlatformShader).getNebulaPlatformShader());
         case zip.nebula.client.ui.shader.NebulaPlatformShader.CompositeShader _ -> this.shaderRequiresPathClip(((NebulaPlatformShader.CompositeShader)nebulaPlatformShader).getActiveNebulaPlatformShader());
         case null, default -> false;
      };
   }

   public static final Unit collectDeferredTarget(ArrayList list, ComposeOffscreenBuffer composeOffscreenBuffer) {
      list.add(composeOffscreenBuffer);
      return Unit.INSTANCE;
   }


   public static final class SavedCanvasState {
      public final float[] transformMatrix;
      public final ComposeClipMask clipState;
      public final float alpha;
      public final BatchRenderAccumulator drawTarget;
      public final NebulaComposeCanvas.OffscreenLayerState parentLayer;
      public final int originX;
      public final int originY;

      public final int getOriginY() {
         return this.originY;
      }

      public final ComposeClipMask getClipState() {
         return this.clipState;
      }

      public final NebulaComposeCanvas.OffscreenLayerState getParentLayer() {
         return this.parentLayer;
      }

      public final float[] getTransformMatrix() {
         return this.transformMatrix;
      }

      public final float getAlpha() {
         return this.alpha;
      }

      public SavedCanvasState(float[] transformMatrix2, ComposeClipMask clipState2, float alpha2, BatchRenderAccumulator drawTarget2, NebulaComposeCanvas.OffscreenLayerState parentLayer2, int originX2, int originY2) {
         this.transformMatrix = transformMatrix2;
         this.clipState = clipState2;
         this.alpha = alpha2;
         this.drawTarget = drawTarget2;
         this.parentLayer = parentLayer2;
         this.originX = originX2;
         this.originY = originY2;
      }

      public final int getOriginX() {
         return this.originX;
      }

      public final BatchRenderAccumulator getDrawTarget() {
         return this.drawTarget;
      }
   }

   public static final class OffscreenLayerState {
      public final ComposeOffscreenBuffer renderTarget;
      public final int offsetX;
      public final int offsetY;
      public final NebulaPaint layerPaint;
      public final ResolvedRenderEffect blurEffect;
      public final int poolMark;
      public boolean deferredBackdrop;

      public final ComposeOffscreenBuffer getRenderTarget() {
         return this.renderTarget;
      }

      public final boolean isDeferredBackdrop() {
         return this.deferredBackdrop;
      }

      public final ResolvedRenderEffect getBlurEffect() {
         return this.blurEffect;
      }

      public OffscreenLayerState(ComposeOffscreenBuffer renderTarget2, int offsetX2, int offsetY2, NebulaPaint layerPaint2, ResolvedRenderEffect blurEffect2, int poolMark2) {
         this.renderTarget = renderTarget2;
         this.offsetX = offsetX2;
         this.offsetY = offsetY2;
         this.layerPaint = layerPaint2;
         this.blurEffect = blurEffect2;
         this.poolMark = poolMark2;
      }

      public final int getOffsetY() {
         return this.offsetY;
      }

      public final int getPoolMark() {
         return this.poolMark;
      }

      public final void setDeferredBackdrop(boolean deferredBackdrop2) {
         this.deferredBackdrop = deferredBackdrop2;
      }

      public final NebulaPaint getLayerPaint() {
         return this.layerPaint;
      }

      public final int getOffsetX() {
         return this.offsetX;
      }
   }


   public final static class ElevationShadowRenderer {
      public static final NebulaComposeCanvas.ElevationShadowRenderer INSTANCE = new NebulaComposeCanvas.ElevationShadowRenderer();

      public final void drawElevationShadow(NebulaComposeCanvas nebulaComposeCanvas, NebulaGraphicsLayer nebulaGraphicsLayer) {
         LayerRenderCache.INSTANCE.recordLightingDependency();
         Outline outline = nebulaGraphicsLayer.getOutline();
         if (outline != null) {
            Outline outline2 = outline;
            NebulaGraphicsContext layerSurface = ComposePlatformInit.getLayerSurface();
            float alpha = nebulaGraphicsLayer.getAlpha();
            long ambientShadowColor_0d7_KjU = nebulaGraphicsLayer.getAmbientShadowColor_0d7_KjU();
            long color = ComposeGraphics.colorWithAlpha(ambientShadowColor_0d7_KjU, ComposeGraphics.colorAlpha(ambientShadowColor_0d7_KjU) * layerSurface.getAmbientShadowAlpha() * alpha);
            long spotShadowColor_0d7_KjU = nebulaGraphicsLayer.getSpotShadowColor_0d7_KjU();
            long color2 = ComposeGraphics.colorWithAlpha(spotShadowColor_0d7_KjU, ComposeGraphics.colorAlpha(spotShadowColor_0d7_KjU) * layerSurface.getSpotShadowAlpha() * alpha);
            if (!(ComposeGraphics.colorAlpha(color) <= 0.0F) || !(ComposeGraphics.colorAlpha(color2) <= 0.0F)) {
               float amount = nebulaGraphicsLayer.getShadowElevation() * nebulaComposeCanvas.getCurrentScale();
               long val = nebulaComposeCanvas.mapPointToTarget(layerSurface.getLightCenterX(), layerSurface.getLightCenterY());
               float amount2 = layerSurface.getLightCenterZ() * nebulaComposeCanvas.getScreenScale();
               float amount3 = layerSurface.getLightRadius() * nebulaComposeCanvas.getScreenScale();
               boolean flag = alpha < 1.0F;
               float amount4 = RangesKt.coerceIn(amount / (amount2 - amount), 0.0F, 0.95F);
               float amount5 = amount3 * amount4;
               float amount6 = RangesKt.coerceIn(amount2 / (amount2 - amount), 1.0F, 1.95F);
               int idx = (int)(val >> 32);
               int index = 0;
               float amount7 = -amount4 * Float.intBitsToFloat(idx);
               index = (int)(val & 4294967295L);
               float amount8 = -amount4 * Float.intBitsToFloat(index);
               float amount9 = Math.min(amount * 0.0078125F * 64.0F, 150.0F);
               float amount10 = amount9 * (1.0F + Math.max(amount * 0.0078125F, 0.0F));
               float[] floatVals = switch ((Object) (outline2)) {
         case androidx.compose.ui.graphics.Outline.Rectangle _ -> {
                     Rect rect = ((Rectangle)outline2).getRect();
                     float[] floatVals2 = new float[]{rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom(), 0.0F};
                     yield floatVals2;
                  }
         case androidx.compose.ui.graphics.Outline.Rounded _ -> {
                     RoundRect roundRect = ((Rounded)outline2).getRoundRect();
                     long val2 = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
                     float[] floatVals3 = new float[]{roundRect.getLeft(), roundRect.getTop(), roundRect.getRight(), roundRect.getBottom(), 0.0F};
                     int index2 = (int)(val2 >> 32);
                     float amount11 = Float.intBitsToFloat(index2);
                     index2 = (int)(val2 & 4294967295L);
                     floatVals3[4] = (amount11 + Float.intBitsToFloat(index2)) * 0.5F;
                     yield floatVals3;
                  }
         case androidx.compose.ui.graphics.Outline.Generic _ -> null;
         case null, default -> throw new NoWhenBranchMatchedException();
      };
               if (floatVals != null && nebulaComposeCanvas.isClipEmpty()) {
                  float[] floatVals4 = nebulaComposeCanvas.transformBounds(floatVals[0], floatVals[1], floatVals[2], floatVals[3]);
                  float amount12 = floatVals4[0];
                  float amount13 = floatVals4[1];
                  float amount14 = floatVals4[2];
                  float amount15 = floatVals4[3];
                  float amount16 = floatVals[4] * nebulaComposeCanvas.getCurrentScale();
                  if (ComposeGraphics.colorAlpha(color) > 0.0F) {
                     nebulaComposeCanvas.drawScreenSpaceShadow(
                        amount12 - amount9, amount13 - amount9, amount14 + amount9, amount15 + amount9, amount16 + amount9, amount10, flag ? amount14 - amount12 + (float)2 * amount9 : amount9, color
                     );
                  }

                  if (ComposeGraphics.colorAlpha(color2) > 0.0F) {
                     float amount17 = amount12 * amount6 + amount7;
                     float amount18 = amount13 * amount6 + amount8;
                     float amount19 = amount14 * amount6 + amount7;
                     float amount20 = amount15 * amount6 + amount8;
                     float amount21 = amount16 * amount6;
                     float amount22;
                     if (amount16 == 0.0F) {
                        amount22 = Math.max(Math.max(Math.abs(amount17 - amount12), Math.abs(amount18 - amount13)), Math.max(Math.abs(amount19 - amount14), Math.abs(amount20 - amount15)));
                     } else {
                        float amount23 = amount21 - amount16;
                        float amount24 = amount17 - amount12 + amount23;
                        float amount25 = amount18 - amount13 + amount23;
                        float amount26 = amount19 - amount14 - amount23;
                        float amount27 = amount20 - amount15 - amount23;
                        amount22 = (float)Math.sqrt((double)Math.max(amount24 * amount24 + amount25 * amount25, amount26 * amount26 + amount27 * amount27)) + amount23;
                     }

                     float amount28 = amount22;
                     float amount29 = amount5 + (flag ? amount19 - amount17 : Math.max(amount5, amount28));
                     nebulaComposeCanvas.drawScreenSpaceShadow(amount17 - amount5, amount18 - amount5, amount19 + amount5, amount20 + amount5, amount21 + amount5, 2.0F * amount5, amount29, color2);
                  }
               } else {
                  this.drawPathShadowFallback(nebulaComposeCanvas, outline2, color, amount10 * 0.5F, color2, amount5, amount6, amount7, amount8);
               }
            }
         }
      }

      private void drawPathShadowFallback(NebulaComposeCanvas nebulaComposeCanvas, Outline outline, long longVal, float floatVal, long longVal2, float floatVal2, float floatVal3, float floatVal4, float floatVal5) {
         NebulaPath nebulaPath = new NebulaPath();
         switch ((Object) (outline)) {
            case androidx.compose.ui.graphics.Outline.Rectangle _ -> {
      nebulaPath.addRect(((Rectangle)outline).getRect());
            }
            case androidx.compose.ui.graphics.Outline.Rounded _ -> {
      nebulaPath.addRoundRect(((Rounded)outline).getRoundRect());
            }
            case androidx.compose.ui.graphics.Outline.Generic _ -> {
      ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(nebulaPath, ((Generic)outline).getPath(), 0L, 2, null);
            }
            case null, default -> {
      throw new NoWhenBranchMatchedException();
            }
         }

         nebulaPath.transform_58bKbWc(ComposeGraphicsReflectBridge.Matrix_constructor_impl(nebulaComposeCanvas.copyTransformMatrix()));
         NebulaPaint nebulaPaint = new NebulaPaint();
         nebulaComposeCanvas.withIdentityMatrix(((kotlin.jvm.functions.Function0) () -> NebulaComposeCanvas.ElevationShadowRenderer.drawBlurredShadowLayers(longVal, nebulaPaint, floatVal, nebulaComposeCanvas, nebulaPath, longVal2, floatVal2, floatVal3, floatVal4, floatVal5)));
      }

      public static final Unit drawBlurredShadowLayers(
         long longVal, NebulaPaint nebulaPaint, float floatVal, NebulaComposeCanvas nebulaComposeCanvas, NebulaPath nebulaPath, long longVal2, float floatVal2, float floatVal3, float floatVal4, float floatVal5
      ) {
         if (ComposeGraphics.colorAlpha(longVal) > 0.0F) {
            nebulaPaint.setColor_8_81llA(longVal);
            nebulaPaint.setStrokeStyle(new NebulaBlurFilter(floatVal));
            nebulaComposeCanvas.drawPath(nebulaPath, nebulaPaint);
         }

         if (ComposeGraphics.colorAlpha(longVal2) > 0.0F) {
            NebulaPath nebulaPath2 = nebulaPath.getNebulaPath();
            float[] floatVals = ComposeGraphicsReflectBridge.Matrix_constructor_impl$default(null, 1, null);
            ComposeGraphicsReflectBridge.Matrix_scale_impl$default(floatVals, floatVal3, floatVal3, 0.0F, 4, null);
            floatVals[12] = floatVal4;
            floatVals[13] = floatVal5;
            nebulaPath2.transform_58bKbWc(floatVals);
            nebulaPaint.setColor_8_81llA(longVal2);
            nebulaPaint.setStrokeStyle(new NebulaBlurFilter(floatVal2));
            nebulaComposeCanvas.drawPath(nebulaPath2, nebulaPaint);
         }

         return Unit.INSTANCE;
      }
   }

   public NebulaComposeCanvas(BatchRenderAccumulator batchRenderAccumulator, int idx, int index) {
      this(batchRenderAccumulator, idx, index, (float[]) null, (ComposeClipMask) null, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
