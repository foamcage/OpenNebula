package zip.nebula.client.mixins.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.feature.visuals.hud.HideStatusEffectsFeature;

@Mixin({Hud.class})
public class MixinHudPotionEffects {
   @Inject(
      method = {"extractEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopGuiGraphics(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
      if (HideStatusEffectsFeature.INSTANCE.getHidePotionEffects()) {
         callbackInfo.cancel();
      }
   }
}
