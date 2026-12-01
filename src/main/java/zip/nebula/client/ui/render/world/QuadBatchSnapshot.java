package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;

import zip.nebula.client.ui.render.gpu.TextureBindingContent;
public final class QuadBatchSnapshot {
   public final float[] vertices;
   public final int[] packedIndices;
   public final RenderPipeline[] pipelines;
   public final TextureBindingContent[] clipStates;
   public final GpuTextureView[] textures;
   public final float[] bounds;
   public final int quadCount;
   public static final int STABLE_MASK = 8;

   public final GpuTextureView[] getTextures() {
      return this.textures;
   }

   public final RenderPipeline[] getPipelines() {
      return this.pipelines;
   }

   public final int getQuadCount() {
      return this.quadCount;
   }

   public final float[] getVertices() {
      return this.vertices;
   }

   public final float[] getBounds() {
      return this.bounds;
   }

   public QuadBatchSnapshot(float[] vertices2, int[] packedIndices2, RenderPipeline[] pipelines2, TextureBindingContent[] clipStates2, GpuTextureView[] textures2, float[] bounds2) {
      this.vertices = vertices2;
      this.packedIndices = packedIndices2;
      this.pipelines = pipelines2;
      this.clipStates = clipStates2;
      this.textures = textures2;
      this.bounds = bounds2;
      this.quadCount = this.packedIndices.length;
   }

   public final int[] getPackedIndices() {
      return this.packedIndices;
   }

   public final TextureBindingContent[] getClipStates() {
      return this.clipStates;
   }
}
