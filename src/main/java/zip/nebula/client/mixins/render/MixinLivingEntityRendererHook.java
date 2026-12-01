package zip.nebula.client.mixins.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.RenderEvents.LivingEntityScaleEvent;

import zip.nebula.client.mixins.duck.EntityModelScaleAccess;
@Mixin({LivingEntityRenderer.class})
public abstract class MixinLivingEntityRendererHook {
   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void processTargetEntity(LivingEntity livingEntity, LivingEntityRenderState livingEntityRenderState, float floatVal, CallbackInfo callbackInfo) {
      ((EntityModelScaleAccess)livingEntityRenderState).nebulaClient$setModelScaleTarget(LivingEntityScaleEvent.resolveNoneOptionForEntity(livingEntity));
   }

   @Inject(
      method = {"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;scale(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V",
         shift = Shift.AFTER
      )}
   )
   private void processLivingEntityRenderState(LivingEntityRenderState livingEntityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo callbackInfo) {
      LivingEntityScaleEvent.NoneOption noneOption = ((EntityModelScaleAccess)livingEntityRenderState).nebulaClient$getModelScaleTarget();
      if (noneOption != null && noneOption != LivingEntityScaleEvent.NoneOption.NONE) {
         LivingEntityScaleEvent livingEntityScaleEvent = new LivingEntityScaleEvent(noneOption);
         ClientEventBus.postEvent(livingEntityScaleEvent);
         livingEntityScaleEvent.applyPoseStack(poseStack);
      }
   }
}
