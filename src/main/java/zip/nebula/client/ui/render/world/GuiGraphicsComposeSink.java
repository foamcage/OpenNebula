package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import zip.nebula.client.mixins.gui.MixinGuiRenderState;
import zip.nebula.client.ui.compose.runtime.QuadBatchBuffer;

import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;
public final class GuiGraphicsComposeSink extends BatchRenderAccumulator {
   public final GuiGraphicsExtractor guiGraphics;
   public final int count;
   public final float factor;
   public final GuiRenderState guiRenderState;

   @Override
   public void submitDrawBatch(RenderPipeline renderPipeline, TextureBindingContent textureBindingContent, GpuTextureView gpuTextureView, int idx, int offset, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      int index = (int)((float)Math.floor((double)(floatVal / (float)this.count)));
      int index2 = (int)((float)Math.floor((double)(floatVal2 / (float)this.count)));
      int index3 = Math.max(index + 1, (int)((float)Math.ceil((double)(floatVal3 / (float)this.count))));
      int index4 = Math.max(index2 + 1, (int)((float)Math.ceil((double)(floatVal4 / (float)this.count))));
      this.guiRenderState
         .addGuiElement(
            new GuiGraphicsComposeSink.ComposeQuadRenderState(
               renderPipeline, textureBindingContent, gpuTextureView, new ScreenRectangle(index, index2, index3 - index, index4 - index2), this.getVertexBuffer(), idx, offset, this.getScaleFactor()
            )
         );
   }

   @Override
   public void renderTextRun(ComposeBlurCommand composeBlurCommand) {
      ScissorMatrixScope.drawClippedWithMatrix(
         this.guiGraphics,
         this.getScaleFactor(),
         composeBlurCommand.getFactorArray(),
         composeBlurCommand.getFactor(),
         composeBlurCommand.getPrimaryFactor(),
         composeBlurCommand.getSecondaryFactor(),
         composeBlurCommand.getAlternateFactor(),
         composeBlurCommand.getTransformCallback()
      );
   }

   public GuiGraphicsComposeSink(QuadBatchBuffer quadBatchBuffer, GuiGraphicsExtractor guiGraphics2, int count2) {
      super(quadBatchBuffer);
      this.guiGraphics = guiGraphics2;
      this.count = count2;
      this.factor = (float)this.count;
      this.guiRenderState = this.guiGraphics.guiRenderState;
   }

   @Override
   public float getScaleFactor() {
      return this.factor;
   }

   public final int getCount() {
      return ((MixinGuiRenderState)this.guiRenderState).getStrata().size();
   }

   public final static class ComposeQuadRenderState implements GuiElementRenderState {
      public final RenderPipeline pipeline;
      public final TextureBindingContent textureSource;
      public final GpuTextureView maskTextureView;
      public final ScreenRectangle bounds;
      public final QuadBatchBuffer quadBatch;
      public final int startIndex;
      public final int elementCount;
      public final float zDepth;

      @Override
      public TextureSetup textureSetup() {
         return ComposeGpuResources.INSTANCE.resolveTextureSetup(this.textureSource, this.maskTextureView);
      }

      @Override
      public void buildVertices(VertexConsumer vertexConsumer) {
         this.quadBatch.emitQuadsToConsumer(vertexConsumer, this.startIndex, this.elementCount, this.zDepth);
      }

      @Override
      public ScreenRectangle scissorArea() {
         return null;
      }

      public ComposeQuadRenderState(
         RenderPipeline pipeline2, TextureBindingContent textureSource2, GpuTextureView maskTextureView2, ScreenRectangle bounds2, QuadBatchBuffer quadBatch2, int startIndex2, int elementCount2, float zDepth2
      ) {
         this.pipeline = pipeline2;
         this.textureSource = textureSource2;
         this.maskTextureView = maskTextureView2;
         this.bounds = bounds2;
         this.quadBatch = quadBatch2;
         this.startIndex = startIndex2;
         this.elementCount = elementCount2;
         this.zDepth = zDepth2;
      }

      @Override
      public ScreenRectangle bounds() {
         return this.bounds;
      }

      @Override
      public RenderPipeline pipeline() {
         return this.pipeline;
      }
   }
}
