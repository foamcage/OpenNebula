package zip.nebula.client.ui.image;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Size;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import zip.nebula.client.ui.compose.adapter.PainterAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.painter.BitmapPainter;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.vector.ImageVector;
import androidx.compose.ui.graphics.vector.VectorPainterKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import java.io.InputStream;
import java.util.Base64;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function1;
import org.jetbrains.compose.resources.ImageDecodersKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class ComposeImageResources {
   public static final Painter rememberResourcePainter(String str, int idx, Composer composer, int changed, int defaultFlags) {
      if ((defaultFlags & 2) != 0) {
         idx = ComposeGraphicsReflectBridge.FilterQuality$Companion_getLow_f_v9h1I(FilterQuality.Companion);
      }

      String text = KotlinStringUtils.substringAfterLast(str, ".");
      Painter painter;
      if (Objects.equals(text, "svg")) {
         composer.startReplaceGroup(-1345458752);
         Painter painter2 = rememberSvgPainter(str, composer, 14 & changed);
         composer.endReplaceGroup();
         painter = painter2;
      } else if (Objects.equals(text, "xml")) {
         composer.startReplaceGroup(-1345457242);
         Painter painter3 = rememberXmlVectorPainter(str, composer, 14 & changed);
         composer.endReplaceGroup();
         painter = painter3;
      } else {
         composer.startReplaceGroup(-1345455566);
         Painter painter4 = rememberBitmapPainter(str, idx, composer, 14 & changed | 112 & changed, 0);
         composer.endReplaceGroup();
         painter = painter4;
      }

      return painter;
   }

   public static final Painter rememberSvgPainter(String str, Composer composer, int idx) {
      CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
      boolean flag = false;
      Object obj = composer.consume(localDensity);
      Density density = (Density)obj;
      flag = composer.changed(density) | ((idx & 14 ^ 6) > 4 && composer.changed(str) || (idx & 6) == 4);
      Object remembered = ComposeStateUtils.remember(composer, flag, () -> new VectorSvgPainter(ComposeImageResources.ImageResourceCache.INSTANCE.getOrLoadSvg(str), density));

      return (VectorSvgPainter)remembered;
   }

   public static final Painter rememberXmlVectorPainter(String str, Composer composer, int idx) {
      CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
      boolean flag = false;
      Object obj = composer.consume(localDensity);
      Density density = (Density)obj;
      flag = composer.changed(density) | ((idx & 14 ^ 6) > 4 && composer.changed(str) || (idx & 6) == 4);
      Object remembered = ComposeStateUtils.remember(composer, flag, () -> ComposeImageResources.ImageResourceCache.INSTANCE.getOrLoadVector(str, density));

      ImageVector imageVector = (ImageVector)remembered;
      return VectorPainterKt.rememberVectorPainter(imageVector, composer, 0);
   }

   public static final byte[] readResourceBytes(String str) {
      return loadResourceBytes(str);
   }

   public static final Painter rememberIconPainter(String str, Composer composer, int idx) {
      String text = "assets/nebula/images/icons/" + str + ".svg";
      return rememberSvgPainter(text, composer, 0);
   }

   public static final Painter rememberImagePainter(String str, int idx, Composer composer, int changed, int defaultFlags) {
      if ((defaultFlags & 2) != 0) {
         idx = ComposeGraphicsReflectBridge.FilterQuality$Companion_getLow_f_v9h1I(FilterQuality.Companion);
      }

      String text = "assets/nebula/images/" + str;
      return rememberResourcePainter(text, idx, composer, 112 & changed, 0);
   }

   public static final Painter rememberBase64BitmapPainter(String str, int idx, Composer composer, int changed, int defaultFlags) {
      if ((defaultFlags & 2) != 0) {
         idx = ComposeGraphicsReflectBridge.FilterQuality$Companion_getLow_f_v9h1I(FilterQuality.Companion);
      }

      boolean flag = ((changed & 14 ^ 6) > 4 && composer.changed(str) || (changed & 6) == 4) | ((changed & 112 ^ 48) > 32 && composer.changed(idx) || (changed & 48) == 32);
      Object obj = composer.rememberedValue();
      Object item;
      if (!flag && obj != Composer.Companion.getEmpty()) {
         item = obj;
      } else {

         BitmapPainter bitmapPainter;
         try {
            byte[] byteVals = Base64.getDecoder().decode(str);
            bitmapPainter = ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(
               NebulaComposeImage.COMPANION.resolveNebulaComposeImageAlt(byteVals), 0L, 0L, idx, 6, null
            );
         } catch (Exception ex) {
            bitmapPainter = null;
         }

         composer.updateRememberedValue(bitmapPainter);
         item = bitmapPainter;
      }

      return (BitmapPainter)item;
   }

   public static final Painter rememberBitmapPainter(String str, int idx, Composer composer, int changed, int defaultFlags) {
      if ((defaultFlags & 2) != 0) {
         idx = ComposeGraphicsReflectBridge.FilterQuality$Companion_getLow_f_v9h1I(FilterQuality.Companion);
      }

      boolean flag = ((changed & 14 ^ 6) > 4 && composer.changed(str) || (changed & 6) == 4) | ((changed & 112 ^ 48) > 32 && composer.changed(idx) || (changed & 48) == 32);
      final int filterQuality = idx;
      Object remembered = ComposeStateUtils.remember(composer, flag, () -> ComposeGraphicsReflectBridge.BitmapPainterKt_BitmapPainter_QZhYCtY$default(
            ComposeImageResources.ImageResourceCache.INSTANCE.getOrLoadBitmap(str), 0L, 0L, filterQuality, 6, null
         ));

      return (BitmapPainter)remembered;
   }

   private static final byte[] loadResourceBytes(String str) {
      try {
      InputStream resourceAsStream = NebulaClient.INSTANCE.getClass().getClassLoader().getResourceAsStream(str);
      if (resourceAsStream != null) {
         byte[] byteVals = resourceAsStream.readAllBytes();
         if (byteVals != null) {
            return byteVals;
         }
      }

      throw new IllegalArgumentException("Resource not found: " + str);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public final static class ImageResourceCache {
      public static final ComposeImageResources.ImageResourceCache INSTANCE = new ComposeImageResources.ImageResourceCache();
      public static final ConcurrentHashMap SVG_CACHE = new ConcurrentHashMap();
      public static final ConcurrentHashMap BITMAP_CACHE = new ConcurrentHashMap();
      public static final ConcurrentHashMap VECTOR_CACHE = new ConcurrentHashMap();

      public static final SvgBitmapCache decodeSvgCache(String str) {
         return new SvgBitmapCache(SvgDocument.COMPANION.parse(ComposeImageResources.readResourceBytes(str)));
      }

      public static final ImageVector invokeVectorLoader(Function1 callback, Object obj) {
         return (ImageVector)callback.invoke(obj);
      }

      public static final ImageBitmap decodeImageBitmap(String str) {
         return NebulaComposeImage.COMPANION.resolveNebulaComposeImageAlt(ComposeImageResources.readResourceBytes(str));
      }

      public static final ImageBitmap invokeBitmapLoader(Function1 callback, Object obj) {
         return (ImageBitmap)callback.invoke(obj);
      }

      public final ImageVector getOrLoadVector(String str, Density density) {
         final kotlin.jvm.functions.Function1 captured1 = pair -> ComposeImageResources.ImageResourceCache.decodeImageVector(str, density, (kotlin.Pair) pair);
         return (ImageVector)VECTOR_CACHE.computeIfAbsent(
            TuplesKt.to(str, density), ((java.util.function.Function) arg -> ComposeImageResources.ImageResourceCache.invokeVectorLoader(captured1, arg))
         );
      }

      public final ImageBitmap getOrLoadBitmap(String str2) {
         final kotlin.jvm.functions.Function1 captured2 = str -> ComposeImageResources.ImageResourceCache.decodeImageBitmap((java.lang.String) str);
         return (ImageBitmap)BITMAP_CACHE.computeIfAbsent(str2, ((java.util.function.Function) arg -> ComposeImageResources.ImageResourceCache.invokeBitmapLoader(captured2, arg)));
      }

      public static final ImageVector decodeImageVector(String str, Density density, Pair pair) {
         return ImageDecodersKt.decodeToImageVector(ComposeImageResources.readResourceBytes(str), density);
      }

      public static final SvgBitmapCache invokeSvgLoader(Function1 callback, Object obj) {
         return (SvgBitmapCache)callback.invoke(obj);
      }

      public final SvgBitmapCache getOrLoadSvg(String str2) {
         final kotlin.jvm.functions.Function1 captured3 = str -> ComposeImageResources.ImageResourceCache.decodeSvgCache((java.lang.String) str);
         return (SvgBitmapCache)SVG_CACHE.computeIfAbsent(str2, ((java.util.function.Function) arg -> ComposeImageResources.ImageResourceCache.invokeSvgLoader(captured3, arg)));
      }
   }

    public static final class VectorSvgPainter extends PainterAdapter {
       public final SvgBitmapCache svgDocument;
       public final Density density;
       public float threshold;
       public ColorFilter colorFilter;

       @Override
       public boolean applyAlpha(float threshold2) {
          this.threshold = threshold2;
          return true;
       }

       @Override
       public void onDraw(DrawScope drawScope) {
          long val = ComposeGraphics.drawScopeSize(drawScope);
          int idx = (int)(val >> 32);
          int index = 0;
          int index2 = (int)((float)Math.ceil((double)Float.intBitsToFloat(idx)));
          long val2 = ComposeGraphics.drawScopeSize(drawScope);
          index = (int)(val2 & 4294967295L);
          int index3 = (int)((float)Math.ceil((double)Float.intBitsToFloat(index)));
          long val3 = ComposeUnits.intSize((long)index2 << 32 | (long)index3 & 4294967295L);
          if ((int)(val3 >> 32) > 0) {
             if ((int)(val3 & 4294967295L) > 0) {
                ComposeGraphicsReflectBridge.DrawScope_drawImage_AZ2fEMs$default(
                   drawScope, this.svgDocument.getOrRenderBitmap(val3), 0L, val3, 0L, val3, this.threshold, null, this.colorFilter, 0, 0, 842, null
                );
                return;
             }
          }
       }

       public long getIntrinsicSize_NH_jbRc() {
          long intrinsicSize = this.svgDocument.getIntrinsicSize();
          return intrinsicSize != 9205357640488583168L
             ? ComposeTextUnitReflectBridge.Size_times_7Ah8Wj8(this.svgDocument.getIntrinsicSize(), this.density.getDensity())
             : ComposeUnits.sizeUnspecified();
       }

       @Override
       public boolean applyColorFilter(ColorFilter colorFilter2) {
          this.colorFilter = colorFilter2;
          return true;
       }

       public VectorSvgPainter(SvgBitmapCache svgDocument2, Density density2) {
          this.svgDocument = svgDocument2;
          this.density = density2;
          this.threshold = 1.0F;
       }
    }
}
