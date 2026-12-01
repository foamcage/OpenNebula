package zip.nebula.client.ui.compose.runtime;

import java.util.ArrayList;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import zip.nebula.client.ui.render.gpu.GpuTextureResource;

public final class OffscreenGuiRendererPool {
   public static final OffscreenGuiRendererPool INSTANCE = new OffscreenGuiRendererPool();
   public static GpuTextureResource activeTarget;
   public static final ArrayList RENDERER_POOL = new ArrayList();
   public static int nextSlotIndex;

   public final void beginFrame() {
      nextSlotIndex = 0;
   }

   public static final GpuTextureResource getActiveTarget() {
      return activeTarget;
   }

   public final OffscreenGuiRendererPool.PooledGuiRenderer acquireRenderer() {
      if (nextSlotIndex == RENDERER_POOL.size()) {
         RENDERER_POOL.add(new OffscreenGuiRendererPool.PooledGuiRenderer());
      }

      ArrayList list = RENDERER_POOL;
      int idx = nextSlotIndex++;
      return (OffscreenGuiRendererPool.PooledGuiRenderer)list.get(idx);
   }

   public final void renderToTarget(OffscreenGuiRendererPool.PooledGuiRenderer pooledGuiRenderer, GpuTextureResource gpuTextureResource) {
      activeTarget = gpuTextureResource;

      try {
         pooledGuiRenderer.getGuiRenderer().render();
         pooledGuiRenderer.getGuiRenderer().endFrame();
      } finally {
         activeTarget = null;
      }
   }

   public final void disposeAll() {
      Iterable iterable = RENDERER_POOL;

      for (Object item : iterable) {
         OffscreenGuiRendererPool.PooledGuiRenderer pooledGuiRenderer = (OffscreenGuiRendererPool.PooledGuiRenderer)item;
         pooledGuiRenderer.close();
      }

      RENDERER_POOL.clear();
   }

   public final int getGuiScale() {
      return Minecraft.getInstance().getWindow().getGuiScale();
   }

   public static final class PooledGuiRenderer implements AutoCloseable {
      public final GuiRenderState renderState = new GuiRenderState();
      public final GuiRenderer guiRenderer = new GuiRenderer(
         this.renderState, Minecraft.getInstance().gameRenderer.featureRenderDispatcher(), CollectionsKt.emptyList()
      );

      public final GuiRenderState getRenderState() {
         return this.renderState;
      }

      @Override
      public void close() {
         this.guiRenderer.close();
      }

      public final GuiRenderer getGuiRenderer() {
         return this.guiRenderer;
      }
   }
}
