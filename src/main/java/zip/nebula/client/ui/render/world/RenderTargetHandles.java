package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;

public final class RenderTargetHandles {
   public static final RenderTarget MAIN_RENDER_TARGET;
   public static final long WINDOW_HANDLE;

   public static final RenderTarget getMAIN_RENDER_TARGET() {
      return MAIN_RENDER_TARGET;
   }

   static {
      MAIN_RENDER_TARGET = Minecraft.getInstance().gameRenderer.mainRenderTarget();
      WINDOW_HANDLE = Minecraft.getInstance().getWindow().handle();
   }

   public static final long getWINDOW_HANDLE() {
      return WINDOW_HANDLE;
   }
}
