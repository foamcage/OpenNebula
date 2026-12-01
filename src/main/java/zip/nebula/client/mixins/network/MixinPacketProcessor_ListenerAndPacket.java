package zip.nebula.client.mixins.network;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;

@Mixin(
   targets = {"net.minecraft.network.PacketProcessor$ListenerAndPacket"}
)
public class MixinPacketProcessor_ListenerAndPacket {
   @WrapOperation(
      method = {"handle"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/Packet;handle(Lnet/minecraft/network/PacketListener;)V"
      )}
   )
   private void processNetworkPacket(Packet packet, PacketListener packetListener, Operation operation) {
      if (packetListener instanceof ClientCommonPacketListenerImpl) {
         ClientCommonPacketListenerImpl clientCommonPacketListenerImpl = (ClientCommonPacketListenerImpl)packetListener;
         if (new PacketProcessEvent.Pre(packet, clientCommonPacketListenerImpl).postEvent()) {
            return;
         }

         operation.call(packet, packetListener);
         new PacketProcessEvent.Post(packet, clientCommonPacketListenerImpl).postEvent();
      } else {
         operation.call(packet, packetListener);
      }
   }
}
