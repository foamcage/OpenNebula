package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher.PreparedFrame;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldGeometryBatch;
import zip.nebula.client.util.render.WorldProjectionCache;
import zip.nebula.client.util.render.WorldProjectionMatrices;

import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
@Mixin({LevelRenderer.class})
public class MixinLevelRendererWorldGeometry {
   @Shadow
   @Final
   private LevelTargetBundle targets;
   @Unique
   private Camera worldCamera;
   @Unique
   private DeltaTracker deltaTracker;
   @Unique
   private Frustum viewFrustum;
   @Unique
   private WorldGeometryBatch clientClass;

   @WrapMethod(
      method = {"render"}
   )
   private void renderGraphicsResourceAllocator(
      GraphicsResourceAllocator graphicsResourceAllocator,
      DeltaTracker deltaTracker2,
      boolean flag,
      CameraRenderState cameraRenderState,
      Matrix4fc matrix4fc,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag2,
      Operation operation
   ) {
      this.worldCamera = Minecraft.getInstance().gameRenderer.mainCamera();
      this.deltaTracker = deltaTracker2;
      this.viewFrustum = cameraRenderState.cullFrustum;

      try {
         operation.call(graphicsResourceAllocator, deltaTracker2, flag, cameraRenderState, matrix4fc, gpuBufferSlice, vector4f, flag2);
      } finally {
         if (this.clientClass != null) {
            this.clientClass.resetState();
         }
      }
   }

   @Inject(
      method = {"addAlwaysOnTopPass"},
      at = {@At("HEAD")}
   )
   private void sendNebulaThrough(FrameGraphBuilder frameGraphBuilder, PreparedFrame preparedFrame, GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
      FramePass framePass = frameGraphBuilder.addPass("nebula-3d-through-walls");
      this.targets.main = framePass.readsAndWrites(this.targets.main);
      framePass.executes(((Runnable) () -> (this).applyWorldGeometryFog(gpuBufferSlice)));
   }

   @WrapOperation(
      method = {"lambda$addMainPass$0"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/blaze3d/textures/GpuSampler;)V"
      )}
   )
   private void processChunkSectionsToRender(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup chunkSectionLayerGroup, GpuSampler gpuSampler, Operation operation) {
      operation.call(chunkSectionsToRender, chunkSectionLayerGroup, gpuSampler);
      if (chunkSectionLayerGroup == ChunkSectionLayerGroup.TRANSLUCENT) {
         if (this.clientClass == null) {
            this.clientClass = new WorldGeometryBatch("Nebula world geometry");
         }

         ProfilerFiller profilerFiller = Profiler.get();
         profilerFiller.push("nebula-3d-depth-tested");

         try {
            WorldProjectionCache.INSTANCE.captureFrameState();
            new Render3DEvent(new PoseStack(), this.clientClass, this.deltaTracker.getGameTimeDeltaPartialTick(true), this.worldCamera, this.viewFrustum).postEvent();
            this.clientClass.applyTarget(WorldGeometryBatch.Mode.DEPTH_TESTED);
         } finally {
            profilerFiller.pop();
         }
      }
   }

   @Inject(
      method = {"close"},
      at = {@At("HEAD")}
   )
   private void resetCallbackInfo(CallbackInfo callbackInfo) {
      if (this.clientClass != null) {
         this.clientClass.close();
         this.clientClass = null;
      }
   }

   @Unique
   private void applyWorldGeometryFog(GpuBufferSlice gpuBufferSlice) {
      RenderSystem.setShaderFog(gpuBufferSlice);
      if (this.clientClass != null) {
         this.clientClass.applyTarget(WorldGeometryBatch.Mode.THROUGH_WALLS);
      }
   }
}
