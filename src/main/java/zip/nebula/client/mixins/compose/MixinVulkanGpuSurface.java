package zip.nebula.client.mixins.compose;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vulkan.VulkanGpuSurface;
import org.lwjgl.vulkan.VkImageBlit.Buffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import zip.nebula.client.ui.screen.PictureInPictureManager;

@Mixin({VulkanGpuSurface.class})
public class MixinVulkanGpuSurface {
   @Shadow
   private int swapchainWidth;
   @Shadow
   private int swapchainHeight;

   @ModifyArg(
      method = {"blitFromTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/vulkan/VK12;vkCmdBlitImage(Lorg/lwjgl/vulkan/VkCommandBuffer;JIJILorg/lwjgl/vulkan/VkImageBlit$Buffer;I)V"
      )},
      index = 5
   )
   private Buffer resolveBuffer(Buffer buffer, @Local(argsOnly = true,name = {"textureView"}) GpuTextureView gpuTextureView) {
      if (PictureInPictureManager.INSTANCE.isActive()) {
         buffer.srcOffsets(1).set(gpuTextureView.getWidth(0), gpuTextureView.getHeight(0), 1);
         buffer.dstOffsets(0).set(0, this.swapchainHeight, 0);
         buffer.dstOffsets(1).set(this.swapchainWidth, 0, 1);
      }

      return buffer;
   }
}
