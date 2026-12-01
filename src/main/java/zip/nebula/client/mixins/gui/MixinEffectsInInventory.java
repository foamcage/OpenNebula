package zip.nebula.client.mixins.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.feature.visuals.hud.HideStatusEffectsFeature;

@Mixin({EffectsInInventory.class})
public class MixinEffectsInInventory {
   @Inject(
      method = {"canSeeEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      if (HideStatusEffectsFeature.INSTANCE.getHideInventoryPotionEffects()) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopGuiGraphics(GuiGraphicsExtractor graphics, int idx, int index, CallbackInfo callbackInfo) {
      if (HideStatusEffectsFeature.INSTANCE.getHideInventoryPotionEffects()) {
         callbackInfo.cancel();
      }
   }
}
