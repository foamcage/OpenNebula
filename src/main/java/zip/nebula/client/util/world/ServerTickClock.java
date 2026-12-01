package zip.nebula.client.util.world;

import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ServerTickClock {
   public static final ServerTickClock INSTANCE = new ServerTickClock();
   public static long timestamp;

   public final double getDistance() {
      Double distancePrimary = ServerPingTracker.INSTANCE.getDistancePrimary();
      double value = distancePrimary.doubleValue();
      return ((value > 0.0 ? distancePrimary : null) != null ? value > 0.0 ? distancePrimary : null : 170.0) / 50.0;
   }

   public final long getTimestamp() {
      ClientLevel level = MinecraftAccessor.getLevel();
      return level != null ? level.getGameTime() : 0L;
   }

   public final long getTimestampAlt() {
      return timestamp;
   }

   @Subscribe(
      priority = 5000
   )
   public final void onStart(ClientTickEvent.Start start) {
      int idx = ((int)(timestamp++));
   }
}
