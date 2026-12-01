package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.ui.shader.CustomWeatherRenderer;

@Mixin({LevelRenderer.class})
public abstract class MixinLevelRendererWeather {
   @Shadow
   @Final
   private GameRenderer gameRenderer;
   @Shadow
   @Final
   private LevelRenderState levelRenderState;
   @Shadow
   @Final
   private LevelTargetBundle targets;

   @WrapOperation(
      method = {"lambda$addMainPass$0"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/blaze3d/textures/GpuSampler;)V"
      )}
   )
   private void processChunkSectionsToRender(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup chunkSectionLayerGroup, GpuSampler gpuSampler, Operation operation) {
      operation.call(chunkSectionsToRender, chunkSectionLayerGroup, gpuSampler);
      if (chunkSectionLayerGroup == ChunkSectionLayerGroup.OPAQUE) {
         CustomWeatherRenderer.renderTarget();
      }
   }

   @Inject(
      method = {"addWeatherPass"},
      at = {@At("HEAD")}
   )
   private void renderFrameGraphBuilder(FrameGraphBuilder frameGraphBuilder, GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
      if (CustomWeatherRenderer.hasState()) {
         FogType fogType = this.levelRenderState.cameraRenderState.fogType;
         if (fogType != FogType.WATER && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
            RenderTarget renderTarget = this.gameRenderer.mainRenderTarget();
            FramePass framePass = frameGraphBuilder.addPass("nebula_weather");
            this.targets.main = framePass.readsAndWrites(this.targets.main);
            if (this.targets.weather != null) {
               this.targets.weather = framePass.readsAndWrites(this.targets.weather);
            }

            ResourceHandle weather = this.targets.weather;
            framePass.executes(((Runnable) () -> MixinLevelRendererWeather.renderGpuBufferSlice(gpuBufferSlice, renderTarget, weather)));
         }
      }
   }

   private static void renderGpuBufferSlice(GpuBufferSlice gpuBufferSlice, RenderTarget renderTarget, ResourceHandle resourceHandle) {
      RenderSystem.setShaderFog(gpuBufferSlice);
      CustomWeatherRenderer.resetRenderTarget(renderTarget, resourceHandle != null ? (RenderTarget)resourceHandle.get() : null);
   }
}
