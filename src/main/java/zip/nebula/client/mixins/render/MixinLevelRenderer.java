package zip.nebula.client.mixins.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;

@Mixin({LevelRenderer.class})
public abstract class MixinLevelRenderer {
   @Inject(
      method = {"lambda$addMainPass$0"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeSolid()V"
      )}
   )
   private void renderCallbackInfo(CallbackInfo callbackInfo) {
      EntityOutlineRenderer.processRenderTargetPrimary(Minecraft.getInstance().gameRenderer.mainRenderTarget());
   }

   @Inject(
      method = {"lambda$addMainPass$0"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeTranslucentAfterTerrain()V",
         shift = Shift.AFTER
      )}
   )
   private void renderCallbackInfoPrimary(CallbackInfo callbackInfo) {
      EntityOutlineRenderer.processRenderTarget(Minecraft.getInstance().gameRenderer.mainRenderTarget());
   }

   @Inject(
      method = {"close"},
      at = {@At("TAIL")}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      EntityOutlineRenderer.resetStatePrimary();
   }
}
