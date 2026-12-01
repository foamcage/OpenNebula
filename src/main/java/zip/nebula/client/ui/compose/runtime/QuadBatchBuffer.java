package zip.nebula.client.ui.compose.runtime;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import kotlin.collections.ArraysKt;
import zip.nebula.client.ui.render.world.QuadBatchSnapshot;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;

public final class QuadBatchBuffer {
   public float[] vertexData = new float[16384];
   public int[] texelOffsets = new int[1024];
   public RenderPipeline[] pipelines = new RenderPipeline[1024];
   public TextureBindingContent[] textureBindings = new TextureBindingContent[1024];
   public GpuTextureView[] maskTextures = new GpuTextureView[1024];
   public float[] clipBounds = new float[4096];
   public int quadCount;

   public final void emitQuadsToConsumer(VertexConsumer vertexConsumer, int idx, int offset, float floatVal) {
      float amount = 1.0F / floatVal;

      for (int i = idx; i < offset; i++) {
         int index = this.texelOffsets[i];
         int index2 = index & 32767;
         int index3 = index >>> 15;
         int index4 = i * 16;

         for (int j = 0; j < 4; j++) {
            int index5 = index4 + j * 4;
            vertexConsumer.addVertex(this.vertexData[index5] * amount, this.vertexData[index5 + 1] * amount, 0.0F)
               .setUv(this.vertexData[index5 + 2], this.vertexData[index5 + 3])
               .setUv1(index2, index3);
         }
      }
   }

   public final void reset() {
      this.quadCount = 0;
   }

   public final QuadBatchSnapshot snapshotRange(int idx, int index) {
      return new QuadBatchSnapshot(
         ArraysKt.copyOfRange(this.vertexData, idx * 16, index * 16),
         ArraysKt.copyOfRange(this.texelOffsets, idx, index),
         (RenderPipeline[])ArraysKt.copyOfRange(this.pipelines, idx, index),
         (TextureBindingContent[])ArraysKt.copyOfRange(this.textureBindings, idx, index),
         (GpuTextureView[])ArraysKt.copyOfRange(this.maskTextures, idx, index),
         ArraysKt.copyOfRange(this.clipBounds, idx * 4, index * 4)
      );
   }

   public final int getQuadCount() {
      return this.quadCount;
   }

   private void ensureCapacity() {
      if (this.quadCount >= this.texelOffsets.length) {
         int idx = this.quadCount * 2;
         this.texelOffsets = Arrays.copyOf(this.texelOffsets, idx);
         this.vertexData = Arrays.copyOf(this.vertexData, idx * 16);
         this.pipelines = (RenderPipeline[])Arrays.copyOf((Object[])this.pipelines, idx);
         this.textureBindings = (TextureBindingContent[])Arrays.copyOf((Object[])this.textureBindings, idx);
         this.maskTextures = (GpuTextureView[])Arrays.copyOf((Object[])this.maskTextures, idx);
         this.clipBounds = Arrays.copyOf(this.clipBounds, idx * 4);
      }
   }

   private void writeQuadMetadata(RenderPipeline renderPipeline, TextureBindingContent textureBindingContent, GpuTextureView gpuTextureView, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      this.pipelines[this.quadCount] = renderPipeline;
      this.textureBindings[this.quadCount] = textureBindingContent;
      this.maskTextures[this.quadCount] = gpuTextureView;
      this.clipBounds[this.quadCount * 4] = floatVal;
      this.clipBounds[this.quadCount * 4 + 1] = floatVal2;
      this.clipBounds[this.quadCount * 4 + 2] = floatVal3;
      this.clipBounds[this.quadCount * 4 + 3] = floatVal4;
   }

   public final int appendQuad(
      float[] floatVals,
      float[] floatVals2,
      float[] floatVals3,
      float[] floatVals4,
      int idx,
      RenderPipeline renderPipeline,
      TextureBindingContent textureBindingContent,
      GpuTextureView gpuTextureView,
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4
   ) {
      this.ensureCapacity();
      int index = this.quadCount * 16;

      for (int i = 0; i < 4; i++) {
         this.vertexData[index + i * 4] = floatVals[i];
         this.vertexData[index + i * 4 + 1] = floatVals2[i];
         this.vertexData[index + i * 4 + 2] = floatVals3[i];
         this.vertexData[index + i * 4 + 3] = floatVals4[i];
      }

      this.texelOffsets[this.quadCount] = idx;
      this.writeQuadMetadata(renderPipeline, textureBindingContent, gpuTextureView, floatVal, floatVal2, floatVal3, floatVal4);
      return this.quadCount++;
   }

   public final void copyQuadFromSnapshot(QuadBatchSnapshot quadBatchSnapshot, int idx, int offset) {
      this.ensureCapacity();
      ArraysKt.copyInto(quadBatchSnapshot.getVertices(), this.vertexData, this.quadCount * 16, idx * 16, idx * 16 + 16);
      this.texelOffsets[this.quadCount] = quadBatchSnapshot.getPackedIndices()[idx] + offset;
      int index = idx * 4;
      this.writeQuadMetadata(
         quadBatchSnapshot.getPipelines()[idx],
         quadBatchSnapshot.getClipStates()[idx],
         quadBatchSnapshot.getTextures()[idx],
         quadBatchSnapshot.getBounds()[index],
         quadBatchSnapshot.getBounds()[index + 1],
         quadBatchSnapshot.getBounds()[index + 2],
         quadBatchSnapshot.getBounds()[index + 3]
      );
      int index2 = this.quadCount++;
   }
}
