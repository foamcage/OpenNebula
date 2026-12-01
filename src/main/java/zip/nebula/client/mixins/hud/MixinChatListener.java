package zip.nebula.client.mixins.hud;

import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.ChatEvents.ChatEvent;

@Mixin({ChatListener.class})
public abstract class MixinChatListener {
   @Inject(
      method = {"handleSystemMessage"},
      at = {@At("HEAD")},
      cancellable = true,
      order = 900
   )
   private void stopDisplayComponent(Component component, boolean flag, CallbackInfo callbackInfo) {
      if (new ChatEvent.Receive(component).postEvent()) {
         callbackInfo.cancel();
      }
   }
}
