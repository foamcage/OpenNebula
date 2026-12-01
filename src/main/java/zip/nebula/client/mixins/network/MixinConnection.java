package zip.nebula.client.mixins.network;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.local.LocalChannel;
import java.util.Iterator;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpController;
import zip.nebula.client.network.proxy.ProxyEntry;
import zip.nebula.client.network.proxy.ProxyStore;

@Mixin({Connection.class})
public class MixinConnection {
   @Inject(
      method = {"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/Connection;genericsFtw(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;)V"
      )},
      cancellable = true
   )
   private void processChannelHandlerContext(ChannelHandlerContext channelHandlerContext, Packet packet, CallbackInfo callbackInfo) {
      if (packet instanceof ClientboundBundlePacket) {
         ClientboundBundlePacket clientboundBundlePacket = (ClientboundBundlePacket)packet;
         Iterator it = clientboundBundlePacket.subPackets().iterator();

         while (it.hasNext()) {
            if (new PacketEvent.Receive((Packet)it.next(), (Connection)(Object)this).postEvent()) {
               it.remove();
            }
         }
      } else if (new PacketEvent.Receive(packet, (Connection)(Object)this).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V"},
      cancellable = true
   )
   private void stopNetworkPacket(Packet packet, @Nullable ChannelFutureListener channelFutureListener, CallbackInfo callbackInfo) {
      if (ZeroPingEtherwarpController.INSTANCE.shouldPacket((Connection)(Object)this, packet)) {
         callbackInfo.cancel();
      } else {
         if (new PacketEvent.Send(packet, (Connection)(Object)this).postEvent()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(
      method = {"configurePacketHandler"},
      at = {@At("HEAD")}
   )
   private void processChannelPipeline(ChannelPipeline channelPipeline, CallbackInfo callbackInfo) {
      if (!(channelPipeline.channel() instanceof LocalChannel)) {
         ProxyEntry proxyEntry = ProxyStore.INSTANCE.getProxyEntry();
         if (proxyEntry != null) {
            if (proxyEntry.getPort() >= 1 && proxyEntry.getPort() <= 65535) {
               channelPipeline.addFirst("nebula-proxy", proxyEntry.getProxyHandler());
            }
         }
      }
   }
}
