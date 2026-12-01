package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zip.nebula.client.feature.visuals.environment.CustomWeatherFeature;

@Mixin({WeatherEffectRenderer.class})
public class MixinWeatherEffectRenderer {
   @WrapOperation(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"
      )}
   )
   private float resolveFactor(ClientLevel level, float floatVal, Operation operation) {
      return CustomWeatherFeature.INSTANCE.isReadyPrimary() ? 0.0F : (Float)operation.call(level, floatVal);
   }
}
