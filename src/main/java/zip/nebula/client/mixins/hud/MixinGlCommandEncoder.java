package zip.nebula.client.mixins.hud;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import zip.nebula.client.ui.screen.PictureInPictureManager;

@Mixin(
   targets = {"com.mojang.blaze3d.opengl.GlCommandEncoder"}
)
public class MixinGlCommandEncoder {
   @ModifyArgs(
      method = {"presentTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/opengl/DirectStateAccess;blitFrameBuffers(IIIIIIIIIIII)V"
      )}
   )
   private void processArgs(
      Args args,
      @Local(argsOnly = true,name = {"textureView"}) GpuTextureView gpuTextureView,
      @Local(argsOnly = true,name = {"swapchainWidth"}) int idx,
      @Local(argsOnly = true,name = {"swapchainHeight"}) int index
   ) {
      if (PictureInPictureManager.INSTANCE.isActive()) {
         args.set(4, gpuTextureView.getWidth(0));
         args.set(5, gpuTextureView.getHeight(0));
         args.set(7, 0);
         args.set(8, idx);
         args.set(9, index);
      }
   }
}
