package zip.nebula.client.core;

import kotlin.ranges.RangesKt;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.kotlin.CircularList;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ServerTickTracker {
   public static final ServerTickTracker INSTANCE = new ServerTickTracker();
   public static final CircularList TPS_SAMPLES = new CircularList(60, 20.0F);
   public static long totalServerTicks;
   public static long lastPingNanos = -1L;
   public static Instant lastLagSpikeInstant = Instant.Companion.getDISTANT_PAST();

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.reset();
   }

   public final long getTotalServerTicks() {
      return totalServerTicks;
   }

   public final Instant getLastLagSpikeInstant() {
      return lastLagSpikeInstant;
   }

   public final boolean hasReceivedPing() {
      return lastPingNanos != -1L;
   }

   public final boolean isLaggingOverMs(long longVal) {
      return (double)(System.nanoTime() - lastPingNanos) / 1000000.0 > (double)longVal;
   }

   private void reset() {
      TPS_SAMPLES.clear();
      lastPingNanos = -1L;
      totalServerTicks = 0L;
   }

   @Subscribe
   public final void onReceive(PacketEvent.Receive receive) {
      Packet packet = receive.getPacket();
      if (packet instanceof ClientboundPingPacket) {
         ClientboundPingPacket clientboundPingPacket = (packet instanceof ClientboundPingPacket ? (ClientboundPingPacket)packet : null);
         if (clientboundPingPacket.getId() != 0) {
            if (lastPingNanos != -1L) {
               double value = (double)(System.nanoTime() - lastPingNanos) / 1000000.0;
               TPS_SAMPLES.add((float)RangesKt.coerceIn(1000.0 / value, 0.0, 20.0));
               if (value >= 500.0) {
                  lastLagSpikeInstant = kotlin.time.Clock.System.INSTANCE.now();
               }
            }

            lastPingNanos = System.nanoTime();
         }
      }
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundPingPacket) {
         ClientboundPingPacket clientboundPingPacket = (packet instanceof ClientboundPingPacket ? (ClientboundPingPacket)packet : null);
         if (clientboundPingPacket.getId() != 0) {
            int idx = ((int)(totalServerTicks++));
         }
      }
   }

   public final float getAverageTps() {
      return CircularList.COMPANION.averageOfFloats(TPS_SAMPLES);
   }
}
