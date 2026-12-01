package zip.nebula.client.ui.render.gpu;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

public final class ComposeGpuLayer implements GpuTextureResource, AutoCloseable {
   public final int count;
   public final int primaryCount;
   public final GpuTexture gpuTexture;
   public final GpuTextureView gpuTextureView;
   public int secondaryCount;

   public final void setSecondaryCount(int secondaryCount2) {
      this.secondaryCount = secondaryCount2;
   }

   @Override
   public int getWidth() {
      return this.count;
   }

   @Override
   public GpuTextureView getTextureView() {
      return this.gpuTextureView;
   }

   @Override
   public int getHeight() {
      return this.primaryCount;
   }

   public final int getSecondaryCount() {
      return this.secondaryCount;
   }

   public ComposeGpuLayer(int count2, int primaryCount2) {
      this.count = count2;
      this.primaryCount = primaryCount2;
      this.gpuTexture = RenderSystem.getDevice()
         .createTexture(
            "Nebula compose layer " + this.getWidth() + "x" + this.getHeight(), 15, GpuFormat.RGBA8_UNORM, this.getWidth(), this.getHeight(), 1, 1
         );
      this.gpuTextureView = RenderSystem.getDevice().createTextureView(this.gpuTexture);
   }

   @Override
   public void close() {
      this.getTextureView().close();
      this.gpuTexture.close();
   }
}
