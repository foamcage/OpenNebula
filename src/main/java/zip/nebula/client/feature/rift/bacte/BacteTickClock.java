package zip.nebula.client.feature.rift.bacte;

import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;

public final class BacteTickClock {
   public static final BacteTickClock INSTANCE = new BacteTickClock();
   public static long clientTickCount;

   @Subscribe(
      priority = 5000
   )
   public final void onStart(ClientTickEvent.Start start) {
      int idx = ((int)(clientTickCount++));
   }

   public final double getEstimatedPingTicks() {
      Double distancePrimary = ServerPingTracker.INSTANCE.getDistancePrimary();
      double value = distancePrimary.doubleValue();
      return ((value > 0.0 ? distancePrimary : null) != null ? value > 0.0 ? distancePrimary : null : 170.0) / 50.0;
   }

   public final long getClientTickCount() {
      return clientTickCount;
   }
}
