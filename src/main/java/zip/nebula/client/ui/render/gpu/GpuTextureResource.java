package zip.nebula.client.ui.render.gpu;

import com.mojang.blaze3d.textures.GpuTextureView;

public interface GpuTextureResource {
   int getWidth();

   GpuTextureView getTextureView();

   int getHeight();
}
