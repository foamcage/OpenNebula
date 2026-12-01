package zip.nebula.client.mixins.network;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.BundlePacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.qol.action.MovementQolFeature;

@Mixin({ClientPacketListener.class})
public abstract class MixinClientPacketListener {
   @Unique
   private boolean enabled;

   @Shadow
   public abstract void sendChat(String str);

   @Shadow
   public abstract void sendCommand(String str);

   @Shadow
   public abstract void sendUnattendedCommand(String str, @Nullable Screen screen);

   @Inject(
      method = {"sendChat"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processText(String str, CallbackInfo callbackInfo) {
      if (!this.enabled) {
         ChatEvent.Send send = new ChatEvent.Send(str, false);
         if (send.postEvent()) {
            callbackInfo.cancel();
         } else if (!send.getMessage().equals(str)) {
            callbackInfo.cancel();
            this.enabled = true;
            this.sendChat(send.getMessage());
            this.enabled = false;
         }
      }
   }

   @Inject(
      method = {"sendCommand"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processTextPrimary(String str, CallbackInfo callbackInfo) {
      if (!this.enabled) {
         ChatEvent.Send send = new ChatEvent.Send(str, true);
         if (send.postEvent()) {
            callbackInfo.cancel();
         } else if (!send.getMessage().equals(str)) {
            callbackInfo.cancel();
            this.enabled = true;
            this.sendCommand(send.getMessage());
            this.enabled = false;
         }
      }
   }

   @Inject(
      method = {"sendUnattendedCommand"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processText(String str, Screen screen, CallbackInfo callbackInfo) {
      if (!this.enabled) {
         ChatEvent.Send send = new ChatEvent.Send(str, true);
         if (send.postEvent()) {
            callbackInfo.cancel();
         } else if (!send.getMessage().equals(str)) {
            callbackInfo.cancel();
            this.enabled = true;
            this.sendUnattendedCommand(send.getMessage(), screen);
            this.enabled = false;
         }
      }
   }

   @Inject(
      method = {"handleAddEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;addEntity(Lnet/minecraft/world/entity/Entity;)V",
         shift = Shift.AFTER
      )}
   )
   private void processClientboundAddEntityPacket(ClientboundAddEntityPacket clientboundAddEntityPacket, CallbackInfo callbackInfo, @Local(name = {"entity"}) Entity entity) {
      new EntityTrackEvent(entity).postEvent();
   }

   @WrapOperation(
      method = {"handleBundlePacket"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/Packet;handle(Lnet/minecraft/network/PacketListener;)V"
      )}
   )
   private void processNetworkPacket(Packet packet, PacketListener packetListener, Operation operation) {
      operation.call(packet, packetListener);
      if (!(packet instanceof BundlePacket)) {
         new PacketProcessEvent.Post(packet, (ClientPacketListener)(Object)this).postEvent();
      }
   }

   @WrapOperation(
      method = {"handleSetEntityData"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValues(Ljava/util/List;)V"
      )}
   )
   private void processSynchedEntityData(SynchedEntityData synchedEntityData, List list, Operation operation) {
      operation.call(synchedEntityData, MovementQolFeature.INSTANCE.resolveItems(synchedEntityData, list));
   }

   @Redirect(
      method = {"handleSetEntityPassengersPacket"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;)V"
      )}
   )
   private void processLogger(Logger logger, String str) {
   }
}
