package zip.nebula.client.network.telemetry;

import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.kotlin.CircularList;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ServerPingTracker {
   public static final ServerPingTracker INSTANCE = new ServerPingTracker();
   public static final CircularList pingSamples = new CircularList(10);
   public static double distance;
   public static long timestamp = -1L;
   public static boolean enabled;
   public static int count;

   public final double getDistance() {
      if (pingSamples.size() < 2) {
         return 0.0;
      } else {
         double value = CollectionsKt.averageOfDouble(pingSamples);
         Iterable iterable = pingSamples;
         double value2 = 0.0;

         for (Object item : iterable) {
            double value3 = ((Number)item).doubleValue();
            double value4 = Math.abs(value3 - value);
            value2 += value4;
         }

         return value2 / (double)pingSamples.size();
      }
   }

   public final double getDistancePrimary() {
      return pingSamples.isEmpty() ? 0.0 : CollectionsKt.averageOfDouble(pingSamples);
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onReceive(PacketEvent.Receive receive) {
      if (enabled && timestamp > 0L && receive.getPacket() instanceof ClientboundAwardStatsPacket) {
         distance = (double)Math.abs(System.nanoTime() - timestamp) / 1000000.0;
         pingSamples.add(distance);
         timestamp = -1L;
         enabled = false;
      }
   }

   public final double getDistanceAlt() {
      return distance;
   }

   private void processTarget() {
      timestamp = -1L;
      enabled = false;
      count = 0;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.processTarget();
   }

   public static final void processTargetPrimary() {
      timestamp = System.nanoTime();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!enabled) {
         count++;
         if (count >= 20) {
            count = 0;
            enabled = true;
            ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
            if (connection != null) {
               Connection connection2 = connection.getConnection();
               if (connection2 != null) {
                  connection2.send(new ServerboundClientCommandPacket(Action.REQUEST_STATS), PacketSendListener.thenRun(((Runnable) ServerPingTracker::processTargetPrimary)));
               }
            }
         }
      }
   }

   public final long getTimestamp() {
      return timestamp;
   }
}
