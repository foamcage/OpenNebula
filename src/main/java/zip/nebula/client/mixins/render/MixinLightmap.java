package zip.nebula.client.mixins.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.feature.visuals.environment.FullBrightFeature;

@Mixin({Lightmap.class})
public class MixinLightmap {
   @Shadow
   @Final
   private GpuTexture texture;
   @Unique
   private boolean enabled;

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processLightmapRenderState(LightmapRenderState lightmapRenderState, CallbackInfo callbackInfo) {
      if (FullBrightFeature.INSTANCE.getEnabled()) {
         if (!this.enabled) {
            ProfilerFiller profilerFiller = Profiler.get();
            profilerFiller.push("lightmap");
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.texture, new Vector4f(1.0F));
            this.enabled = true;
            profilerFiller.pop();
         }

         callbackInfo.cancel();
      } else if (this.enabled) {
         lightmapRenderState.needsUpdate = true;
         this.enabled = false;
      }
   }
}
