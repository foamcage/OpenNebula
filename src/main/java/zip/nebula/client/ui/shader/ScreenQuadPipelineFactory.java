package zip.nebula.client.ui.shader;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BindGroupLayout.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.core.NebulaRuntime;

public final class ScreenQuadPipelineFactory {
   public static final TextureTarget createRenderTarget(TextureTarget textureTarget, String str, int idx, int index, GpuFormat gpuFormat, boolean flag) {
      if (textureTarget == null) {
         return new TextureTarget(str, idx, index, flag, gpuFormat);
      } else {
         if (textureTarget.width != idx || textureTarget.height != index) {
            textureTarget.resize(idx, index);
         }

         return textureTarget;
      }
   }

   public static final void renderText(String str, GpuTextureView gpuTextureView, RenderPipeline renderPipeline, GpuTextureView gpuTextureView2, Function1 callback) {
      AutoCloseable autoCloseable = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(((java.util.function.Supplier) () -> ScreenQuadPipelineFactory.resolveTextPrimary(str)), gpuTextureView, Optional.empty(), gpuTextureView2, OptionalDouble.empty());
      Throwable ex = null;

      try {
         RenderPass renderPass = (RenderPass)autoCloseable;
         renderPass.setPipeline(renderPipeline);
         callback.invoke(renderPass);
         renderPass.draw(3, 1, 0, 0);
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         AutoCloseableKt.closeFinally(autoCloseable, ex);
      }
   }

   public static final Std140Builder resolveStd140Builder(Std140Builder std140Builder, int idx, float floatVal) {
      return std140Builder.putVec4((float)(idx >> 16 & 0xFF) / 255.0F, (float)(idx >> 8 & 0xFF) / 255.0F, (float)(idx & 0xFF) / 255.0F, floatVal);
   }

   public static final GpuBuffer resolveGpuBuffer(String str, int idx) {
      return RenderSystem.getDevice().createBuffer(((java.util.function.Supplier) () -> ScreenQuadPipelineFactory.resolveText(str)), 136, (long)idx);
   }

   public static BindGroupLayout valueWithDefaults(String[] strs, List list, int idx, Object obj) {
      if ((idx & 2) != 0) {
         list = CollectionsKt.emptyList();
      }

      return resolveBindGroupLayout(strs, list);
   }

   public static final GpuSampler resolveGpuSampler() {
      return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
   }

   public static Std140Builder valueWithDefaults(Std140Builder std140Builder, int idx, float floatVal, int index, Object obj) {
      if ((index & 2) != 0) {
         floatVal = 1.0F;
      }

      return resolveStd140Builder(std140Builder, idx, floatVal);
   }

   public static final BindGroupLayout resolveBindGroupLayout(String[] strs, List list) {
      Builder builder = BindGroupLayout.builder();
      int idx = 0;

      for (int i = strs.length; idx < i; idx++) {
         String str = strs[idx];
         builder.withSampler(str);
      }

      for (String text : ((Iterable<java.lang.String>)(list))) {
         builder.withUniform(text, UniformType.UNIFORM_BUFFER);
      }

      return builder.build();
   }

   public static TextureTarget valueWithDefaults(TextureTarget textureTarget, String str, int idx, int index, GpuFormat gpuFormat, boolean flag, int offset, Object obj) {
      if ((offset & 16) != 0) {
         flag = false;
      }

      return createRenderTarget(textureTarget, str, idx, index, gpuFormat, flag);
   }

   public static final RenderPipeline resolveRenderPipeline(String str, String str2, String str3, Function1 callback) {
      com.mojang.blaze3d.pipeline.RenderPipeline.Builder builder = RenderPipeline.builder().withLocation(NebulaRuntime.resolveNebula("pipeline/" + str));
      if (str3 == null) {
         builder.withVertexShader("core/screenquad");
      } else {
         builder.withVertexShader(NebulaRuntime.resolveNebula(str3));
      }

      builder = builder.withFragmentShader(NebulaRuntime.resolveNebula(str2)).withPrimitiveTopology(PrimitiveTopology.TRIANGLES);
      callback.invoke(builder);
      return builder.build();
   }

   public static void valueWithDefaults(String str, GpuTextureView gpuTextureView, RenderPipeline renderPipeline, GpuTextureView gpuTextureView2, Function1 callback, int idx, Object obj) {
      if ((idx & 8) != 0) {
         gpuTextureView2 = null;
      }

      renderText(str, gpuTextureView, renderPipeline, gpuTextureView2, callback);
   }

   public static final String resolveText(String str) {
      return str;
   }

   public static final GpuSampler resolveGpuSamplerPrimary() {
      return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
   }

   public static final void renderRenderTarget(RenderTarget renderTarget, RenderTarget renderTarget2) {
      RenderSystem.getDevice()
         .createCommandEncoder()
         .copyTextureToTexture(renderTarget.getColorTexture(), renderTarget2.getColorTexture(), 0, 0, 0, 0, 0, renderTarget.width, renderTarget.height);
   }

   public static final String resolveTextPrimary(String str) {
      return str;
   }

   public static RenderPipeline valueWithDefaults(String str, String str2, String str3, Function1 callback, int idx, Object obj) {
      if ((idx & 4) != 0) {
         str3 = null;
      }

      return resolveRenderPipeline(str, str2, str3, callback);
   }
}
