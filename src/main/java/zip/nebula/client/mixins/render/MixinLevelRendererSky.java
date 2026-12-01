package zip.nebula.client.mixins.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.world.level.material.FogType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.ui.shader.CustomSkyRenderer;

@Mixin({LevelRenderer.class})
public abstract class MixinLevelRendererSky {
   @Shadow
   @Final
   private GameRenderer gameRenderer;
   @Shadow
   @Final
   private TextureManager textureManager;
   @Shadow
   @Final
   private AtlasManager atlasManager;
   @Shadow
   @Final
   private LevelRenderState levelRenderState;
   @Shadow
   @Nullable
   private SkyRenderer skyRenderer;
   @Shadow
   @Final
   private LevelTargetBundle targets;

   @Inject(
      method = {"addSkyPass"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderFrameGraphBuilder(FrameGraphBuilder frameGraphBuilder, CameraRenderState cameraRenderState, GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
      SkyRenderState skyRenderState = this.levelRenderState.skyRenderState;
      if (CustomSkyRenderer.hasSkybox(skyRenderState.skybox)) {
         callbackInfo.cancel();
         FogType fogType = cameraRenderState.fogType;
         if (fogType != FogType.POWDER_SNOW && fogType != FogType.LAVA && !cameraRenderState.entityRenderState.doesMobEffectBlockSky) {
            if (this.levelRenderState.shouldResetSkyRenderer || this.skyRenderer == null) {
               if (this.skyRenderer != null) {
                  this.skyRenderer.close();
               }

               this.skyRenderer = new SkyRenderer(this.textureManager, this.atlasManager, this.gameRenderer.mainRenderTarget());
            }

            SkyRenderer skyRenderer2 = this.skyRenderer;
            RenderTarget renderTarget = this.gameRenderer.mainRenderTarget();
            FramePass framePass = frameGraphBuilder.addPass("nebula_sky");
            this.targets.main = framePass.readsAndWrites(this.targets.main);
            framePass.executes(((Runnable) () -> MixinLevelRendererSky.renderGpuBufferSlice(gpuBufferSlice, renderTarget, skyRenderState, skyRenderer2)));
         }
      }
   }

   @Inject(
      method = {"addCloudsPass"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopCallbackInfo(CallbackInfo callbackInfo) {
      if (CustomSkyRenderer.hasState()) {
         callbackInfo.cancel();
      }
   }

   private static void renderGpuBufferSlice(GpuBufferSlice gpuBufferSlice, RenderTarget renderTarget, SkyRenderState skyRenderState, SkyRenderer skyRenderer2) {
      RenderSystem.setShaderFog(gpuBufferSlice);
      CustomSkyRenderer.processRenderTarget(renderTarget, skyRenderState, skyRenderer2);
   }
}
