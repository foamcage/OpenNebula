package zip.nebula.client.mixins.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;

@Mixin({LivingEntityRenderer.class})
public abstract class MixinLivingEntityRenderer {
   @Shadow
   protected EntityModel model;

   @Shadow
   public abstract Identifier getTextureLocation(LivingEntityRenderState livingEntityRenderState);

   @Inject(
      method = {"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/renderer/rendertype/RenderType;"
      )}
   )
   private void processLivingEntityRenderState(LivingEntityRenderState livingEntityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo callbackInfo) {
      if (livingEntityRenderState.isInvisible && livingEntityRenderState.isInvisibleToPlayer) {
         EntityOutlineRenderer.processModel(
            this.model, livingEntityRenderState, poseStack, this.model.renderType(this.getTextureLocation(livingEntityRenderState)), livingEntityRenderState.lightCoords, OverlayTexture.NO_OVERLAY
         );
      }
   }
}
