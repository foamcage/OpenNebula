package zip.nebula.client.ui.shader;

import androidx.compose.ui.graphics.BlendMode;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.io.Closeable;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Charsets;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class ShaderProgramRegistry {
   public static final ShaderProgramRegistry.Companion COMPANION = new ShaderProgramRegistry.Companion(null);
   public final String label;
   public final String labelPrimary;
   public final ConcurrentHashMap concurrentMap;
   public static final int COUNT = 8;
   public static final ConcurrentHashMap concurrentMapPrimary = new ConcurrentHashMap();

   @JvmStatic
   public static final String transformLabel(String str, Function0 action) {
      return COMPANION.transformLabel(str, action);
   }

   public final RenderPipeline resolveRenderPipelineForCount(int idx) {
      ConcurrentMap concurrentMap2 = this.concurrentMap;
      BlendMode blendMode = ComposeGraphics.blendModeBox(idx);
      Object obj = concurrentMap2.get(blendMode);
      if (obj == null) {
         RenderPipeline renderPipeline = ComposeUiPipelines.INSTANCE.resolveUi(this.label, idx);
         obj = concurrentMap2.putIfAbsent(blendMode, renderPipeline);
         if (obj == null) {
            obj = renderPipeline;
         }
      }

      return (RenderPipeline)obj;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public ShaderProgramRegistry(String label2, String labelPrimary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.concurrentMap = new ConcurrentHashMap();
      CharSequence label3 = this.label;
      if (!new Regex("[a-z0-9_]+").matches(label3)) {
         String str = "Shader program names are lowercase identifiers: " + this.label;
         throw new IllegalArgumentException(str.toString());
      } else if (concurrentMapPrimary.putIfAbsent(this.label, this) != null) {
         String text = "Shader program " + this.label + " exists already";
         throw new IllegalStateException(text.toString());
      }
   }

   public static final ConcurrentHashMap getConcurrentMapPrimary() {
      return concurrentMapPrimary;
   }

   public static final class Companion {
      @JvmStatic
      public final String transformLabel(String str, Function0 action) {
         if (!str.startsWith("compose/ui_program/")) {
            return null;
         } else {
            ShaderProgramRegistry shaderProgramRegistry = (ShaderProgramRegistry)ShaderProgramRegistry.getConcurrentMapPrimary().get(StringsKt.removePrefix(str, "compose/ui_program/"));
            if (shaderProgramRegistry == null) {
               return null;
            } else {
               ShaderProgramRegistry shaderProgramRegistry2 = shaderProgramRegistry;
               String text = (String)action.invoke();
               if (text == null) {
                  return null;
               } else {
                  String text2 = text;
                  int idx = KotlinReflectBridge.StringsKt_indexOf$default_2(text2, "// BEGIN BRUSH PROGRAM", 0, false, 6, null);
                  int index = KotlinReflectBridge.StringsKt_indexOf$default_2(text2, "// END BRUSH PROGRAM", 0, false, 6, null);
                  if (idx < 0 || index <= idx) {
                     String text3 = "compose/ui.fsh lost its brush program block";
                     throw new IllegalStateException(text3.toString());
                  } else {
                     return text2.substring(0, idx) + shaderProgramRegistry2.getLabelPrimary() + "\n" + text2.substring(index + 20);
                  }
               }
            }
         }
      }

      // $VF: Could not create synchronized statement, marking monitor enters and exits
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      public final ShaderProgramRegistry computeShaderProgramRegistry(String str) {
         ShaderProgramRegistry shaderProgramRegistry = (ShaderProgramRegistry)ShaderProgramRegistry.getConcurrentMapPrimary().get(str);
         if (shaderProgramRegistry == null) {
            ConcurrentHashMap concurrentMapPrimary2 = ShaderProgramRegistry.getConcurrentMapPrimary();
            ShaderProgramRegistry shaderProgramRegistry2;
            synchronized (concurrentMapPrimary2) {
               shaderProgramRegistry = (ShaderProgramRegistry)ShaderProgramRegistry.getConcurrentMapPrimary().get(str);
               if (shaderProgramRegistry == null) {
                  String text = "/assets/nebula/shaders/compose/brush/" + str + ".glsl";
                  InputStream resourceAsStream = ShaderProgramRegistry.class.getResourceAsStream(text);
                  if (resourceAsStream == null) {
                     throw new IllegalStateException(("Shader program " + text + " not found").toString());
                  }

                  Closeable closeable = resourceAsStream;
                  Throwable ex = null;

                  String text2;
                  try {
                     InputStream inputStream = (InputStream)closeable;
                     byte[] byteVals = inputStream.readAllBytes();
                     Charset UTF_8 = Charsets.UTF_8;
                     text2 = new String(byteVals, UTF_8);
                  } catch (Throwable throwable) {
                     ex = throwable;
                     throw KotlinResultUtils.sneakyThrow(throwable);
                  } finally {
                     CloseableKt.closeFinally(closeable, ex);
                  }

                  shaderProgramRegistry = new ShaderProgramRegistry(str, text2);
               }

               shaderProgramRegistry2 = shaderProgramRegistry;
            }

            // $VF: monitorexit
            shaderProgramRegistry = shaderProgramRegistry2;
         }

         return shaderProgramRegistry;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
