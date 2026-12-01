package zip.nebula.client.mixins.compose;

import org.lwjgl.glfw.Callbacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.ui.compose.bridge.GlfwCallbackRegistry;

@Mixin({Callbacks.class})
public abstract class MixinCallbacks {
   @Inject(
      method = {"glfwFreeCallbacks(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestamp(long longVal, CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyAlt()) {
         GlfwCallbackRegistry.removeTimestamp(longVal);
      } else if (ClientBootstrap.isReadyNext()) {
         ClientBootstrap.processTaskPrimary(((Runnable) () -> MixinCallbacks.processTimestamp(longVal)));
         callbackInfo.cancel();
      }
   }

   private static void processTimestamp(long longVal) {
      Callbacks.glfwFreeCallbacks(longVal);
   }
}
