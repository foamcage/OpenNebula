package zip.nebula.client.mixins.compose;

import java.nio.LongBuffer;
import org.lwjgl.glfw.GLFWVulkan;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.bootstrap.ClientBootstrap;

@Mixin(
   value = {GLFWVulkan.class},
   remap = false
)
public abstract class MixinGLFWVulkan {
   @Inject(
      method = {"glfwCreateWindowSurface(Lorg/lwjgl/vulkan/VkInstance;JLorg/lwjgl/vulkan/VkAllocationCallbacks;Ljava/nio/LongBuffer;)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processVkInstance(VkInstance vkInstance, long longVal, VkAllocationCallbacks vkAllocationCallbacks, LongBuffer longBuffer, CallbackInfoReturnable callbackInfoReturnable) {
      if (ClientBootstrap.isReadyNext()) {
         callbackInfoReturnable.setReturnValue((Integer)ClientBootstrap.resolvePayloadForCallable(((java.util.concurrent.Callable) () -> MixinGLFWVulkan.resolveIndex(vkInstance, longVal, vkAllocationCallbacks, longBuffer))));
      }
   }

   private static Integer resolveIndex(VkInstance vkInstance, long longVal, VkAllocationCallbacks vkAllocationCallbacks, LongBuffer longBuffer) {
      return GLFWVulkan.glfwCreateWindowSurface(vkInstance, longVal, vkAllocationCallbacks, longBuffer);
   }
}
