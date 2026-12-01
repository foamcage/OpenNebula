package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import zip.nebula.client.ui.compose.runtime.QuadBatchBuffer;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;
public abstract class BatchRenderAccumulator {
   public final QuadBatchBuffer vertexBuffer;
   public RenderPipeline currentPipeline;
   public TextureBindingContent currentContentTexture;
   public GpuTextureView currentMaskTexture;
   public int batchStartIndex;
   public float batchMinX;
   public float batchMinY;
   public float batchMaxX;
   public float batchMaxY;
   public final ArrayList deferredLayers;

   public final void appendVertices(QuadBatchSnapshot quadBatchSnapshot, int idx, int offset, int step) {
      float[] bounds = quadBatchSnapshot.getBounds();

      for (int i = offset; i < step; i++) {
         int index = i * 4;
         this.flushIfOverlappingDeferred(bounds[index], bounds[index + 1], bounds[index + 2], bounds[index + 3]);
         this.prepareBatchState(
            quadBatchSnapshot.getPipelines()[i], quadBatchSnapshot.getClipStates()[i], quadBatchSnapshot.getTextures()[i], bounds[index], bounds[index + 1], bounds[index + 2], bounds[index + 3]
         );
         this.vertexBuffer.copyQuadFromSnapshot(quadBatchSnapshot, i, idx);
      }
   }

   private void flushIfOverlappingDeferred(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      if (!this.deferredLayers.isEmpty()) {
         for (ComposeBlurCommand composeBlurCommand : ((Iterable<ComposeBlurCommand>)(this.deferredLayers))) {
            if (composeBlurCommand.isFactor(floatVal, floatVal2, floatVal3, floatVal4)) {
               this.flushPendingBatch();
               return;
            }
         }
      }
   }

   public abstract void submitDrawBatch(
      RenderPipeline renderPipeline, TextureBindingContent textureBindingContent, GpuTextureView gpuTextureView, int idx, int index, float floatVal, float floatVal2, float floatVal3, float floatVal4
   );

   public static void addDefault(BatchRenderAccumulator batchRenderAccumulator, QuadBatchSnapshot quadBatchSnapshot, int idx, int index, int offset, int step, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: add");
      } else {
         if ((step & 4) != 0) {
            index = 0;
         }

         if ((step & 8) != 0) {
            offset = quadBatchSnapshot.getQuadCount();
         }

         batchRenderAccumulator.appendVertices(quadBatchSnapshot, idx, index, offset);
      }
   }

   public abstract void renderTextRun(ComposeBlurCommand composeBlurCommand);

   public BatchRenderAccumulator(QuadBatchBuffer vertexBuffer2) {
      this.vertexBuffer = vertexBuffer2;
      this.deferredLayers = new ArrayList();
   }

   public abstract float getScaleFactor();

   public final void flushPendingBatch() {
      RenderPipeline currentPipeline2 = this.currentPipeline;
      if (currentPipeline2 != null) {
         int quadCount = this.vertexBuffer.getQuadCount();
         if (quadCount > this.batchStartIndex) {
            this.submitDrawBatch(currentPipeline2, this.currentContentTexture, this.currentMaskTexture, this.batchStartIndex, quadCount, this.batchMinX, this.batchMinY, this.batchMaxX, this.batchMaxY);
         }

         this.currentPipeline = null;
         this.currentContentTexture = null;
         this.currentMaskTexture = null;
      }

      if (!this.deferredLayers.isEmpty()) {
         Collection deferredLayers2 = this.deferredLayers;
         ComposeBlurCommand[] composeBlurCommands = (ComposeBlurCommand[])deferredLayers2.toArray(new ComposeBlurCommand[0]);
         this.deferredLayers.clear();
         int idx = 0;

         for (int i = composeBlurCommands.length; idx < i; idx++) {
            ComposeBlurCommand composeBlurCommand = composeBlurCommands[idx];
            this.renderTextRun(composeBlurCommand);
         }
      }
   }

   public final void drawTexturedQuadBatch(
      RenderPipeline renderPipeline,
      TextureBindingContent textureBindingContent,
      GpuTextureView gpuTextureView,
      float[] floatVals,
      float[] floatVals2,
      float[] floatVals3,
      float[] floatVals4,
      int idx,
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4
   ) {
      this.flushIfOverlappingDeferred(floatVal, floatVal2, floatVal3, floatVal4);
      this.prepareBatchState(renderPipeline, textureBindingContent, gpuTextureView, floatVal, floatVal2, floatVal3, floatVal4);
      this.vertexBuffer.appendQuad(floatVals, floatVals2, floatVals3, floatVals4, idx, renderPipeline, textureBindingContent, gpuTextureView, floatVal, floatVal2, floatVal3, floatVal4);
   }

   public final QuadBatchBuffer getVertexBuffer() {
      return this.vertexBuffer;
   }

   private void prepareBatchState(RenderPipeline renderPipeline, TextureBindingContent textureBindingContent, GpuTextureView gpuTextureView, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      RenderPipeline currentPipeline2 = this.currentPipeline;
      boolean flag = currentPipeline2 == renderPipeline
         && (textureBindingContent == null || this.currentContentTexture == null || Objects.equals(textureBindingContent, this.currentContentTexture))
         && (gpuTextureView == null || this.currentMaskTexture == null || gpuTextureView == this.currentMaskTexture);
      if (currentPipeline2 != null && !flag) {
         this.flushPendingBatch();
      }

      if (this.currentPipeline == null) {
         this.currentPipeline = renderPipeline;
         this.batchStartIndex = this.vertexBuffer.getQuadCount();
         this.batchMinX = floatVal;
         this.batchMinY = floatVal2;
         this.batchMaxX = floatVal3;
         this.batchMaxY = floatVal4;
      } else {
         this.batchMinX = Math.min(this.batchMinX, floatVal);
         this.batchMinY = Math.min(this.batchMinY, floatVal2);
         this.batchMaxX = Math.max(this.batchMaxX, floatVal3);
         this.batchMaxY = Math.max(this.batchMaxY, floatVal4);
      }

      if (this.currentContentTexture == null) {
         this.currentContentTexture = textureBindingContent;
      }

      if (this.currentMaskTexture == null) {
         this.currentMaskTexture = gpuTextureView;
      }
   }

   public final QuadBatchBuffer acquireVertexBuffer() {
      return this.vertexBuffer;
   }

   public final void queueTextRun(ComposeBlurCommand composeBlurCommand) {
      if (composeBlurCommand.getPrimaryFactorArray() != null) {
         this.deferredLayers.add(composeBlurCommand);
      } else {
         this.flushPendingBatch();
         this.renderTextRun(composeBlurCommand);
      }
   }
}
