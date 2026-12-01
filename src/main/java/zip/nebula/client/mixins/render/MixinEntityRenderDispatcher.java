package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import zip.nebula.client.ui.render.world.OutlineSubmitScope;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;

import zip.nebula.client.mixins.duck.DragonRenderStateAccess;
@Mixin({EntityRenderDispatcher.class})
public abstract class MixinEntityRenderDispatcher {
   @WrapMethod(
      method = {"submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"}
   )
   private void processEntityRenderState(
      EntityRenderState entityRenderState, CameraRenderState cameraRenderState, double doubleVal, double doubleVal2, double doubleVal3, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, Operation operation
   ) {
      if (!((DragonRenderStateAccess)entityRenderState).getNebulaDungeonHidden()) {
         try (OutlineSubmitScope outlineSubmitScope = EntityOutlineRenderer.resolveEntityRenderState(entityRenderState, submitNodeCollector)) {
            operation.call(entityRenderState, cameraRenderState, doubleVal, doubleVal2, doubleVal3, poseStack, outlineSubmitScope.getCollector());
         }
      }
   }
}
