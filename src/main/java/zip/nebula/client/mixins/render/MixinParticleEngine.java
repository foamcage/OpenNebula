package zip.nebula.client.mixins.render;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.feature.visuals.overlay.HideParticlesFeature;

@Mixin({ParticleEngine.class})
public class MixinParticleEngine {
   @Inject(
      method = {"add"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopParticle(Particle particle, CallbackInfo callbackInfo) {
      if (HideParticlesFeature.INSTANCE.getEnabled()) {
         callbackInfo.cancel();
      }
   }
}
