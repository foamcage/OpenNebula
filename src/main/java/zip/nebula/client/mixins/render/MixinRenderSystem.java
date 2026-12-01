package zip.nebula.client.mixins.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({RenderSystem.class})
public class MixinRenderSystem {
   @Inject(
      method = {"isFrozenAtPollEvents"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
   }
}
