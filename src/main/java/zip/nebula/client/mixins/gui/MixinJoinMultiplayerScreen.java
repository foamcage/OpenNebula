package zip.nebula.client.mixins.gui;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.network.proxy.MultiplayerProxyButton;

@Mixin({JoinMultiplayerScreen.class})
public abstract class MixinJoinMultiplayerScreen extends Screen {
   protected MixinJoinMultiplayerScreen(Component component) {
      super(component);
   }

   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void renderCallbackInfo(CallbackInfo callbackInfo) {
      this.addRenderableWidget(MultiplayerProxyButton.createJoinMultiplayerScreen((JoinMultiplayerScreen)(Object)this));
   }
}
