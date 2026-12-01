package zip.nebula.client.core;

import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ClientLifecycleEvents.ClientUpdateEvent;
import zip.nebula.client.feature.visuals.hud.StatusHudFeature;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class UpdateNotificationBanner {
   public static final UpdateNotificationBanner INSTANCE = new UpdateNotificationBanner();

   @Subscribe
   public final void onClientUpdateEvent(ClientUpdateEvent clientUpdateEvent) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> UpdateNotificationBanner.handleUpdate(clientUpdateEvent)));
   }

   public static final void handleUpdate(ClientUpdateEvent clientUpdateEvent) {
      StatusHudFeature.INSTANCE.setUiStateCached(true);
      NebulaChatLogger.processTextInternal(
         "Update v" + clientUpdateEvent.getPacket().getVersion() + " is available! Restart the game to enjoy the latest features and bug fixes."
      );
      ToastNotificationManager.showToastWithDefaults(
         ToastNotificationManager.INSTANCE, "Update Available", "Restart the game to enjoy the latest features and bug fixes.", null, 5000L, null, 20, null
      );
   }
}
