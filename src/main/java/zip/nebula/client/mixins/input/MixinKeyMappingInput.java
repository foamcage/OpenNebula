package zip.nebula.client.mixins.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.event.InputEvents.KeyPressedEvent;
import zip.nebula.client.event.InputEvents.KeyStateEvent;

@Mixin({KeyMapping.class})
public class MixinKeyMappingInput {
   @Inject(
      method = {"click"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void stopKey(Key key, CallbackInfo callbackInfo) {
      if (new KeyPressedEvent(key).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"set"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void stopKey(Key key, boolean flag, CallbackInfo callbackInfo) {
      if (new KeyStateEvent(key, flag).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"set"},
      at = {@At("RETURN")}
   )
   private static void processKey(Key key, boolean flag, CallbackInfo callbackInfo) {
      InputInterceptor.syncKeyDownState(key);
   }

   @Inject(
      method = {"click"},
      at = {@At("RETURN")}
   )
   private static void processKey(Key key, CallbackInfo callbackInfo) {
      InputInterceptor.onKeyClicked(key);
   }

   @Inject(
      method = {"setDown"},
      at = {@At("HEAD")}
   )
   private void processEnabled(boolean flag, CallbackInfo callbackInfo) {
      InputInterceptor.onVirtualKeyConsumed((KeyMapping)(Object)this);
   }

   @Inject(
      method = {"consumeClick"},
      at = {@At("RETURN")}
   )
   private void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      if ((Boolean)callbackInfoReturnable.getReturnValue()) {
         InputInterceptor.onVirtualKeyPressed((KeyMapping)(Object)this);
      }
   }

   @Inject(
      method = {"release"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      InputInterceptor.onVirtualKeyReleased((KeyMapping)(Object)this);
   }
}
