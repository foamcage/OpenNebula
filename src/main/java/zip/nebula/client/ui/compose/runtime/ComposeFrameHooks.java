package zip.nebula.client.ui.compose.runtime;

import kotlin.jvm.JvmStatic;
import zip.nebula.client.ui.image.NebulaComposeImage;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;

import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
public final class ComposeFrameHooks {
   public static final ComposeFrameHooks INSTANCE = new ComposeFrameHooks();

   @JvmStatic
   public static final void onFrameStart() {
      ComposeGpuResources.INSTANCE.processTargetAlternate();
      OffscreenGuiRendererPool.INSTANCE.beginFrame();
      ComposeSceneCache.INSTANCE.evictStaleScenes();
      NebulaComposeImage.COMPANION.updateCompanion();
      GuiWarmupCoordinator.INSTANCE.processTargetPrimary();
   }
}
