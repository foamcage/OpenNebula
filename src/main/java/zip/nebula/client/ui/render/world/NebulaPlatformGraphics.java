package zip.nebula.client.ui.render.world;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathEffect;
import androidx.compose.ui.graphics.PathIterator;
import androidx.compose.ui.graphics.PathIterator.ConicEvaluation;
import androidx.compose.ui.graphics.PathMeasure;
import androidx.compose.ui.graphics.RenderEffect;
import androidx.compose.ui.graphics.Shader;
import androidx.compose.ui.graphics.TileMode;
import androidx.compose.ui.graphics.colorspace.ColorSpace;
import androidx.compose.ui.graphics.platform.PlatformBlurFilter;
import androidx.compose.ui.graphics.platform.PlatformColorFilter;
import androidx.compose.ui.graphics.platform.PlatformGraphics;
import androidx.compose.ui.graphics.platform.PlatformRenderEffect;
import java.util.Arrays;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Reflection;
import zip.nebula.client.ui.compose.adapter.PathMeasureAdapter;
import zip.nebula.client.ui.compose.adapter.PlatformGraphicsAdapter;
import zip.nebula.client.ui.image.NebulaComposeImage;
import zip.nebula.client.ui.shader.ComposeUiPipelines;
import zip.nebula.client.ui.shader.NebulaPlatformShader;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.canvas.CanvasDisplayList;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.canvas.NebulaPath;
import zip.nebula.client.ui.render.canvas.NebulaPathEffect;
import zip.nebula.client.ui.render.canvas.NebulaPathIterator;
import zip.nebula.client.ui.render.canvas.PathContourMeasure;
import zip.nebula.client.ui.render.canvas.RecordingCanvas;
public final class NebulaPlatformGraphics extends PlatformGraphicsAdapter {
   public static final NebulaPlatformGraphics INSTANCE = new NebulaPlatformGraphics();

   public static final Unit handleNebulaComposeImage(NebulaComposeImage nebulaComposeImage) {
      nebulaComposeImage.updateComposeImage();
      return Unit.INSTANCE;
   }

   @Override
   public Canvas createCanvas(ImageBitmap imageBitmap) {
      if (!(imageBitmap instanceof NebulaComposeImage)) {
         throw new IllegalStateException(("Cannot draw into a " + Reflection.getOrCreateKotlinClass(imageBitmap.getClass()).getSimpleName()).toString());
      } else {
         NebulaComposeImage nebulaComposeImage = (imageBitmap instanceof NebulaComposeImage ? (NebulaComposeImage)imageBitmap : null);
         CanvasDisplayList renderTexture = nebulaComposeImage.getRenderTexture();
         return new RecordingCanvas(renderTexture, ((kotlin.jvm.functions.Function0) () -> NebulaPlatformGraphics.handleNebulaComposeImage(nebulaComposeImage)));
      }
   }

   @Override
   public ImageBitmap decodeImageBitmap(byte[] byteVals) {
      return NebulaComposeImage.COMPANION.resolveNebulaComposeImageAlt(byteVals);
   }

   @Override
   public PlatformBlurFilter createBlurFilter(float floatVal) {
      return new NebulaBlurFilter(NebulaRenderEffect.COMPANION.resolveCompanion(floatVal));
   }

   @Override
   public PathEffect createDashPathEffect(float[] floatVals, float floatVal) {
      return new NebulaPathEffect.DashPathEffect(Arrays.copyOf(floatVals, floatVals.length), floatVal);
   }

   public Shader createImageShader_F49vj9s(ImageBitmap imageBitmap, int idx, int index) {
      NebulaComposeImage nebulaComposeImage = imageBitmap instanceof NebulaComposeImage ? (NebulaComposeImage)imageBitmap : null;
      if (!(imageBitmap instanceof NebulaComposeImage)) {
         nebulaComposeImage = NebulaComposeImage.COMPANION.resolveNebulaComposeImage(imageBitmap);
      }

      NebulaComposeImage nebulaComposeImage2 = nebulaComposeImage;
      return new Shader(new NebulaPlatformShader.ImageBitmapShader(nebulaComposeImage2, idx, index, null));
   }

   @Override
   public PathMeasure createPathMeasure() {
      return new NebulaPlatformGraphics.NebulaPathMeasure();
   }

   @Override
   public PathEffect createCornerPathEffect(float floatVal) {
      return new NebulaPathEffect.CornerPathEffect(floatVal);
   }

   @Override
   public Paint createPaint() {
      return new NebulaPaint();
   }

   @Override
   public PathIterator createPathIterator(Path path, ConicEvaluation conicEvaluation, float floatVal) {
      return new NebulaPathIterator(path, conicEvaluation, floatVal);
   }

   public Shader transformShader_EL8BTi8(Shader shader, float[] floatVals) {
      return new Shader(
         new NebulaPlatformShader.TransformedShader(
            ComposeGraphicsConversions.asNebulaShader(shader), ComposeGraphicsReflectBridge.Matrix_constructor_impl(Arrays.copyOf(floatVals, floatVals.length)), null
         )
      );
   }

   public ImageBitmap createImageBitmap_x___hDU(int idx, int index, int offset, boolean flag, ColorSpace colorSpace) {
      return new NebulaComposeImage(idx, index, offset, flag, colorSpace);
   }

   @Override
   public PathEffect createChainPathEffect(PathEffect pathEffect, PathEffect pathEffect2) {
      return new NebulaPathEffect.ChainedPathEffect(pathEffect, pathEffect2);
   }

   @Override
   public void setBlurFilter(Paint paint, PlatformBlurFilter platformBlurFilter) {
      ((NebulaPaint)paint).setStrokeStyle(platformBlurFilter instanceof NebulaBlurFilter ? (NebulaBlurFilter)platformBlurFilter : null);
   }

   public Shader createRadialGradientShader_8uybcMk(long longVal, float floatVal, List list, List list2, int idx) {
      return new Shader(new NebulaPlatformShader.GradientShader(2, longVal, longVal, floatVal, list, list2, idx, null));
   }

   public PlatformColorFilter createColorMatrixColorFilter_jHG_Opc(float[] floatVals) {
      float[] floatVals2 = Arrays.copyOf(floatVals, floatVals.length);
      floatVals2[4] /= 255.0F;
      floatVals2[9] /= 255.0F;
      floatVals2[14] /= 255.0F;
      floatVals2[19] /= 255.0F;
      return new NebulaColorFilter.ColorMatrixFilter(floatVals2, ComposeGraphicsReflectBridge.ColorMatrix_constructor_impl(Arrays.copyOf(floatVals, floatVals.length)), null);
   }

   public PlatformColorFilter createLightingColorFilter__OWjLjI(long longVal, long longVal2) {
      return new NebulaColorFilter.LightingFilter(longVal, longVal2, null);
   }

   public float[] colorMatrixFromFilter_8unuwjk(PlatformColorFilter platformColorFilter) {
      NebulaColorFilter.ColorMatrixFilter colorMatrixFilter = platformColorFilter instanceof NebulaColorFilter.ColorMatrixFilter ? (NebulaColorFilter.ColorMatrixFilter)platformColorFilter : null;
      float[] floatVals;
      if (platformColorFilter instanceof NebulaColorFilter.ColorMatrixFilter) {
         float[] rawMatrix = colorMatrixFilter.getRawMatrix();
         floatVals = ComposeGraphicsReflectBridge.ColorMatrix_constructor_impl(Arrays.copyOf(rawMatrix, rawMatrix.length));
      } else {
         floatVals = ComposeGraphicsReflectBridge.ColorMatrix_constructor_impl$default(null, 1, null);
      }

      return floatVals;
   }

   public boolean isBlendModeSupported_s9anfk8(int idx) {
      return ComposeUiPipelines.INSTANCE.matchesCount(idx);
   }

   public boolean isTileModeSupported_0vamqd0(int idx) {
      return true;
   }

   public PlatformColorFilter createTintColorFilter_xETnrds(long longVal, int idx) {
      return new NebulaColorFilter.TintFilter(longVal, idx, null);
   }

   public PlatformRenderEffect createBlurRenderEffect_8A_3gB4(RenderEffect renderEffect, float floatVal, float floatVal2, int idx) {
      return new NebulaRenderEffect.BlurRenderEffect(
         renderEffect, NebulaRenderEffect.COMPANION.resolveCompanion(floatVal), NebulaRenderEffect.COMPANION.resolveCompanion(floatVal2), idx, null
      );
   }

   public PathEffect createStampedPathEffect_7aD1DOk(Path path, float floatVal, float floatVal2, int idx) {
      return new NebulaPathEffect.StampedPathEffect(path, floatVal, floatVal2, idx, null);
   }

   public Shader createLinearGradientShader_VjE6UOU(long longVal, long longVal2, List list, List list2, int idx) {
      return new Shader(new NebulaPlatformShader.GradientShader(1, longVal, longVal2, 0.0F, list, list2, idx, null));
   }

   public Shader createSweepGradientShader_9KIMszo(long longVal, List list, List list2) {
      return new Shader(
         new NebulaPlatformShader.GradientShader(3, longVal, longVal, 0.0F, list, list2, ComposeGraphicsReflectBridge.TileMode$Companion_getClamp_3opZhB0(TileMode.Companion), null)
      );
   }

   public Shader createCompositeShader_7EN7VTw(Shader shader, Shader shader2, int idx) {
      return new Shader(new NebulaPlatformShader.CompositeShader(ComposeGraphicsConversions.asNebulaShader(shader), ComposeGraphicsConversions.asNebulaShader(shader2), idx, null));
   }

   public PlatformRenderEffect createOffsetRenderEffect_Uv8p0NA(RenderEffect renderEffect, long longVal) {
      return new NebulaRenderEffect.OffsetRenderEffect(renderEffect, longVal, null);
   }

   @Override
   public Path createPath() {
      return new NebulaPath();
   }

   public final static class NebulaPathMeasure extends PathMeasureAdapter {
      public PathContourMeasure pathGeometry;
      public final float[] scaleArray = new float[4];

      @Override
      public float getLength() {
         return this.pathGeometry != null ? this.pathGeometry.getTotalLength() : 0.0F;
      }

      @Override
      public void setPath(Path path, boolean flag) {
         NebulaPath nebulaPath = path instanceof NebulaPath ? (NebulaPath)path : null;
         NebulaPlatformGraphics.NebulaPathMeasure nebulaPathMeasure = this;
         PathContourMeasure pathContourMeasure;
         if (nebulaPath != null) {
            pathContourMeasure = new PathContourMeasure.ContourBuilder(nebulaPath, flag).nextContour();
            nebulaPathMeasure = this;
         } else {
            pathContourMeasure = null;
         }

         nebulaPathMeasure.pathGeometry = pathContourMeasure;
      }

      public long getPosition_tuRUvjQ(float floatVal) {
         if (this.pathGeometry == null) {
            return ComposeUnits.offsetUnspecified();
         } else {
            PathContourMeasure pathGeometry2 = this.pathGeometry;
            if (!pathGeometry2.samplePositionAndTangent(floatVal, this.scaleArray)) {
               return ComposeUnits.offsetUnspecified();
            } else {
               float amount = this.scaleArray[0];
               float amount2 = this.scaleArray[1];
               long val = (long)Float.floatToRawIntBits(amount);
               long val2 = (long)Float.floatToRawIntBits(amount2);
               return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
            }
         }
      }

      public long getTangent_tuRUvjQ(float floatVal) {
         if (this.pathGeometry == null) {
            return ComposeUnits.offsetUnspecified();
         } else {
            PathContourMeasure pathGeometry2 = this.pathGeometry;
            if (!pathGeometry2.samplePositionAndTangent(floatVal, this.scaleArray)) {
               return ComposeUnits.offsetUnspecified();
            } else {
               float amount = this.scaleArray[2];
               float amount2 = this.scaleArray[3];
               long val = (long)Float.floatToRawIntBits(amount);
               long val2 = (long)Float.floatToRawIntBits(amount2);
               return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
            }
         }
      }

      @Override
      public boolean getSegment(float floatVal, float floatVal2, Path path, boolean flag) {
         if (this.pathGeometry == null) {
            return false;
         } else {
            PathContourMeasure pathGeometry2 = this.pathGeometry;
            return pathGeometry2.extractSegment(floatVal, floatVal2, (NebulaPath)path, flag);
         }
      }
   }
}
