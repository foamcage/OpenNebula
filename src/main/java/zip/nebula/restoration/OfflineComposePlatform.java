package zip.nebula.restoration;

import zip.nebula.client.ui.ComposePlatformInit;

public final class OfflineComposePlatform {
   public static synchronized void initialize() {
      ComposePlatformInit.INSTANCE.drawPlatformInit();
      System.err.println("NEBULA_LOCAL_COMPOSE: original-graphics-and-text-platforms-registered");
   }
}
