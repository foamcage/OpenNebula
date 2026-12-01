package zip.nebula.client.mixins.gui;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.feature.visuals.overlay.AntiDebuffFeature;

@Mixin({ScreenEffectRenderer.class})
public class MixinScreenEffectRenderer {
   @Inject(
      method = {"submitBlockSprite"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void stopCallbackInfo(CallbackInfo callbackInfo) {
      if (AntiDebuffFeature.INSTANCE.getEnabled() && AntiDebuffFeature.INSTANCE.getHideOverlays()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"submitWater"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void stopCallbackInfoPrimary(CallbackInfo callbackInfo) {
      if (AntiDebuffFeature.INSTANCE.getEnabled() && AntiDebuffFeature.INSTANCE.getHideOverlays()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"submitFire"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void stopCallbackInfoSecondary(CallbackInfo callbackInfo) {
      if (AntiDebuffFeature.INSTANCE.getEnabled() && AntiDebuffFeature.INSTANCE.getHideOverlays()) {
         callbackInfo.cancel();
      }
   }
}
