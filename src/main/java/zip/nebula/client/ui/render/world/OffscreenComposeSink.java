package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;

import zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;
public final class OffscreenComposeSink extends BatchRenderAccumulator {
   public final ComposeOffscreenBuffer offscreenBuffer;
   public final float factor;

   @Override
   public void submitDrawBatch(RenderPipeline renderPipeline, TextureBindingContent textureBindingContent, GpuTextureView gpuTextureView, int idx, int index, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      this.offscreenBuffer.getEntries().add(new ComposeOffscreenBuffer.DrawCommand(renderPipeline, textureBindingContent, gpuTextureView, idx, index));
   }

   @Override
   public void renderTextRun(ComposeBlurCommand composeBlurCommand) {
      this.offscreenBuffer.processFloat(composeBlurCommand.getFactorArray(), composeBlurCommand.getFactor(), composeBlurCommand.getPrimaryFactor(), composeBlurCommand.getSecondaryFactor(), composeBlurCommand.getAlternateFactor(), composeBlurCommand.getTransformCallback());
   }

   public OffscreenComposeSink(ComposeOffscreenBuffer offscreenBuffer2) {
      super(offscreenBuffer2.getVertexBatch());
      this.offscreenBuffer = offscreenBuffer2;
      this.factor = 1.0F;
   }

   @Override
   public float getScaleFactor() {
      return this.factor;
   }
}
