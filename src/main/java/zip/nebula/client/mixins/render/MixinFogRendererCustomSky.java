package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zip.nebula.client.ui.shader.CustomSkyRenderer;

@Mixin({FogRenderer.class})
public class MixinFogRendererCustomSky {
   @WrapOperation(
      method = {"computeFogColor"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;getBaseColor(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/Camera;IF)I"
      )}
   )
   private int resolveCount(FogEnvironment fogEnvironment, ClientLevel level, Camera camera, int idx, float floatVal, Operation operation) {
      int index = (Integer)operation.call(fogEnvironment, level, camera, idx, floatVal);
      return fogEnvironment instanceof AtmosphericFogEnvironment ? CustomSkyRenderer.resolveCount(index) : index;
   }
}
