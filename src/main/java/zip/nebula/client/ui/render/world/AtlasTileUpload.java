package zip.nebula.client.ui.render.world;

import zip.nebula.client.ui.image.TextureAtlasAllocator;


import zip.nebula.client.ui.render.canvas.PathRasterizer;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
public final class AtlasTileUpload {
   public final Object payload;
   public final byte[] flagByteArray;
   public final int count;
   public final int primaryCount;
   public final int secondaryCount;
   public final int alternateCount;
   public final boolean enabled;
   public final boolean primaryEnabled;

   public final int getCount() {
      return this.count + this.secondaryCount;
   }

   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final int getCountPrimary() {
      return this.primaryCount + this.alternateCount;
   }

   public final int getCountAlt() {
      return this.count;
   }

   public final AtlasTileUpload createAtlasUpload(int idx, int index) {
      return new AtlasTileUpload(this.payload, this.flagByteArray, this.count + idx, this.primaryCount + index, this.secondaryCount, this.alternateCount, this.enabled, this.primaryEnabled);
   }

   public final TextureAtlasAllocator.GpuTextureHolderHolder getState() {
      TextureAtlasAllocator transientItem = ComposeGpuResources.INSTANCE.getTransientItem();
      TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = transientItem.computeGpuTextureHolderHolder(this.payload);
      if (gpuTextureHolderHolder == null) {
         gpuTextureHolderHolder = this.primaryEnabled
            ? transientItem.computeGpuTextureHolderHolderPrimary(this.payload, this.secondaryCount, this.alternateCount, PathRasterizer.INSTANCE.expandAlphaToRgbaBuffer(this.flagByteArray))
            : transientItem.computeGpuTextureHolderHolder(this.payload, this.secondaryCount, this.alternateCount, PathRasterizer.INSTANCE.expandAlphaToRgbaBuffer(this.flagByteArray));
      }

      return gpuTextureHolderHolder;
   }

   public AtlasTileUpload(Object payload2, byte[] flagByteArray2, int count2, int primaryCount2, int secondaryCount2, int alternateCount2, boolean enabled2, boolean primaryEnabled2) {
      this.payload = payload2;
      this.flagByteArray = flagByteArray2;
      this.count = count2;
      this.primaryCount = primaryCount2;
      this.secondaryCount = secondaryCount2;
      this.alternateCount = alternateCount2;
      this.enabled = enabled2;
      this.primaryEnabled = primaryEnabled2;
   }

   public final Object getPayload() {
      return this.payload;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final int resolveCount(int idx, int offset) {
      int index;
      label32: {
         int count2 = this.count;
         if ((idx < this.getCount()) && (count2 <= idx)) {
            count2 = this.primaryCount;
            if ((offset < this.getCountPrimary()) && (count2 <= offset)) {
               index = this.flagByteArray[(offset - this.primaryCount) * this.secondaryCount + idx - this.count] & 255;
               break label32;
            }
         }

         index = 0;
      }

      int index2 = index;
      return this.enabled ? 255 - index2 : index2;
   }
}
