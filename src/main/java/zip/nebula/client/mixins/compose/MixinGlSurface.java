package zip.nebula.client.mixins.compose;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.opengl.GlSurface;
import com.mojang.blaze3d.systems.CommandEncoderBackend;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.spongepowered.asm.mixin.Mixin;
import zip.nebula.client.nativebridge.MacOpenGlContextGuard;

@Mixin({GlSurface.class})
public class MixinGlSurface {
   @WrapMethod(
      method = {"blitFromTexture"}
   )
   private void processCommandEncoderBackend(CommandEncoderBackend commandEncoderBackend, GpuTextureView gpuTextureView, Operation operation) {
      MacOpenGlContextGuard.runWithLockedContext(((Runnable) () -> MixinGlSurface.processOperation(operation, commandEncoderBackend, gpuTextureView)));
   }

   @WrapMethod(
      method = {"present"}
   )
   private void processOperation(Operation operation) {
      MacOpenGlContextGuard.runWithLockedContext(((Runnable) () -> MixinGlSurface.processOperationPrimary(operation)));
   }

   private static void processOperationPrimary(Operation operation) {
      operation.call();
   }

   private static void processOperation(Operation operation, CommandEncoderBackend commandEncoderBackend, GpuTextureView gpuTextureView) {
      operation.call(commandEncoderBackend, gpuTextureView);
   }
}
