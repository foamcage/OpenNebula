package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import zip.nebula.client.mixins.duck.DragonRenderStateAccess;
@Mixin({EnderDragonRenderer.class})
public abstract class MixinEnderDragonRenderer {
   @WrapOperation(
      method = {"submit(Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
      )}
   )
   private void processSubmitNodeCollector(
      SubmitNodeCollector submitNodeCollector, Model model, Object obj, PoseStack poseStack, Identifier identifier, int idx, int index, int offset, CrumblingOverlay crumblingOverlay, Operation operation
   ) {
      int nebulaDragonTint = ((DragonRenderStateAccess)obj).getNebulaDragonTint();
      if (nebulaDragonTint == -1) {
         operation.call(submitNodeCollector, model, obj, poseStack, identifier, idx, index, offset, crumblingOverlay);
      } else {
         submitNodeCollector.submitModel(model, obj, poseStack, model.renderType(identifier), idx, index, nebulaDragonTint, null, offset, crumblingOverlay);
      }
   }
}
