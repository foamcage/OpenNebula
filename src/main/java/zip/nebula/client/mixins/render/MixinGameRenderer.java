package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.feature.misc.general.PerformanceOptimizationFeature;
import zip.nebula.client.feature.visuals.overlay.CustomBlockHighlightFeature;
import zip.nebula.client.ui.render.world.CapeRuntimeManager;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.shader.CustomSkyRenderer;
import zip.nebula.client.ui.shader.CustomWeatherRenderer;
import zip.nebula.client.ui.shader.HandChamsRenderer;
import zip.nebula.client.ui.shader.MotionBlurRenderer;
import zip.nebula.client.util.render.WorldProjectionMatrices;

@Mixin({GameRenderer.class})
public class MixinGameRenderer {
   @Shadow
   @Final
   private Projection hudProjection;

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void processDeltaTracker(DeltaTracker deltaTracker, boolean flag, CallbackInfo callbackInfo) {
      CapeRuntimeManager.INSTANCE.applyEnabled(flag);
   }

   @Inject(
      method = {"shouldRenderBlockOutline"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      if (CustomBlockHighlightFeature.INSTANCE.isReady()) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Redirect(
      method = {"extract"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;extract(Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/Camera;F)V"
      )}
   )
   private void processLevelExtractor(LevelExtractor levelExtractor, DeltaTracker deltaTracker, Camera camera, float floatVal) {
      if (this.isState()) {
         levelExtractor.extract(deltaTracker, camera, floatVal);
      } else {
         ClientPacketListener connection = Minecraft.getInstance().getConnection();
         if (connection != null) {
            Runnable playerCompiledSectionCallback = connection.getPlayerCompiledSectionCallback();
            if (playerCompiledSectionCallback != null) {
               playerCompiledSectionCallback.run();
            }
         }
      }
   }

   @Redirect(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"
      )}
   )
   private void processLevelRenderer(
      LevelRenderer levelRenderer,
      GraphicsResourceAllocator graphicsResourceAllocator,
      DeltaTracker deltaTracker,
      boolean flag,
      CameraRenderState cameraRenderState,
      Matrix4fc matrix4fc,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag2,
      @Local(name = {"projectionMatrix"}) Matrix4f matrix4f
   ) {
      if (this.isState()) {
         WorldProjectionMatrices.INSTANCE.handleMatrix(matrix4f, new Matrix4f(matrix4fc));
         CustomSkyRenderer.processMatrix4fc(matrix4f, matrix4fc);
         CustomWeatherRenderer.processMatrix4fc(matrix4f, matrix4fc);
         CustomWeatherRenderer.processRenderTarget(((GameRenderer)(Object)this).mainRenderTarget());
         levelRenderer.render(graphicsResourceAllocator, deltaTracker, flag, cameraRenderState, matrix4fc, gpuBufferSlice, vector4f, flag2);
         MotionBlurRenderer.processRenderTarget(((GameRenderer)(Object)this).mainRenderTarget(), cameraRenderState, matrix4f, matrix4fc);
      }
   }

   @Inject(
      method = {"renderItemInHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V"
      )}
   )
   private void renderCallbackInfo(CallbackInfo callbackInfo) {
      HandChamsRenderer.processRenderTarget(((GameRenderer)(Object)this).mainRenderTarget());
   }

   @Inject(
      method = {"renderItemInHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures(Lnet/minecraft/client/renderer/SubmitNodeStorage;)V",
         shift = Shift.AFTER
      )}
   )
   private void renderCallbackInfoPrimary(CallbackInfo callbackInfo) {
      HandChamsRenderer.resetRenderTarget(((GameRenderer)(Object)this).mainRenderTarget(), this.hudProjection.getMatrix(new Matrix4f()));
   }

   @Inject(
      method = {"close"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      CapeRuntimeManager.INSTANCE.processTarget();
      HandChamsRenderer.processTarget();
      MotionBlurRenderer.processTarget();
      CustomSkyRenderer.resetState();
      CustomWeatherRenderer.resetState();
      ComposeGpuResources.INSTANCE.closeTarget();
      RecordingFeature.INSTANCE.renderFailsafeVideo();
   }

   @Unique
   private boolean isState() {
      return !PerformanceOptimizationFeature.INSTANCE.getOptimizationMode() || !MacroLifecycleManager.INSTANCE.hasState() || !PerformanceOptimizationFeature.INSTANCE.getStopRenderingWorld();
   }
}
