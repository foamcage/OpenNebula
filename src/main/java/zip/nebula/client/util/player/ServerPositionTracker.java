package zip.nebula.client.util.player;

import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpController;
import zip.nebula.client.mixins.world.MixinLocalPlayer;

public final class ServerPositionTracker {
   public static final ServerPositionTracker INSTANCE = new ServerPositionTracker();
   public static Vec3 lastSentPosition;

   private Vec3 getClientLastPosition(LocalPlayer player) {
      MixinLocalPlayer mixinLocalPlayer = (MixinLocalPlayer)player;
      return new Vec3(mixinLocalPlayer.getXLast(), mixinLocalPlayer.getYLast(), mixinLocalPlayer.getZLast());
   }

   public final Vec3 getServerPosition(LocalPlayer player) {
      Vec3 vec = lastSentPosition;
      if (lastSentPosition == null) {
         vec = this.getClientLastPosition(player);
      }

      return vec;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      lastSentPosition = null;
   }

   public final Vec3 getEffectivePosition(LocalPlayer player) {
      return ZeroPingEtherwarpController.INSTANCE.isPendingQueue() ? this.getClientLastPosition(player) : this.getServerPosition(player);
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onSend(PacketEvent.Send send) {
      if (!send.isCancelled()) {
         Packet packet = send.getPacket();
         if (packet instanceof ServerboundMovePlayerPacket) {
            ServerboundMovePlayerPacket serverboundMovePlayerPacket = (packet instanceof ServerboundMovePlayerPacket ? (ServerboundMovePlayerPacket)packet : null);
            if (serverboundMovePlayerPacket.hasPosition()) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  LocalPlayer player2 = player;
                  lastSentPosition = new Vec3(serverboundMovePlayerPacket.getX(player2.getX()), serverboundMovePlayerPacket.getY(player2.getY()), serverboundMovePlayerPacket.getZ(player2.getZ()));
               }
            }
         }
      }
   }
}
