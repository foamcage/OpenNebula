package zip.nebula.client.mixins.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;

@Mixin({KeyboardHandler.class})
public class MixinKeyboardHandler {
   @Inject(
      method = {"keyPress"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopTimestamp(long longVal, int idx, KeyEvent keyEvent, CallbackInfo callbackInfo) {
      if (InputInterceptor.onKeyEvent(longVal, idx, keyEvent)) {
         callbackInfo.cancel();
      } else if (RouteEditorFeature.isCount(keyEvent.key(), idx)) {
         callbackInfo.cancel();
      } else {
         Key key = InputConstants.getKey(keyEvent);
         new RawKeyEvent(key, idx).postEvent();
      }
   }

   @Inject(
      method = {"charTyped"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processTimestamp(long longVal, CharacterEvent characterEvent, CallbackInfo callbackInfo) {
      if (InputInterceptor.onCharTyped(longVal, characterEvent) || ContainerOverlayRegistry.handleCharTyped(characterEvent)) {
         callbackInfo.cancel();
      }
   }
}
