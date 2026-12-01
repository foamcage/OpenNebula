package zip.nebula.client.mixins.render;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;

import zip.nebula.client.mixins.duck.DragonRenderStateAccess;
@Mixin({EntityRenderer.class})
public abstract class MixinEntityRenderer {
   @Inject(
      method = {"createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"},
      at = {@At("RETURN")}
   )
   private void renderEntity(Entity entity, float floatVal, CallbackInfoReturnable callbackInfoReturnable) {
      EntityOutlineRenderer.processEntityRenderState((EntityRenderState)callbackInfoReturnable.getReturnValue());
      DragonRenderStateAccess returnValue = (DragonRenderStateAccess)callbackInfoReturnable.getReturnValue();
      returnValue.setNebulaDungeonHidden(false);
      returnValue.setNebulaDragonTint(-1);
      new EntityRenderStateEvent(entity, (EntityRenderState)callbackInfoReturnable.getReturnValue()).postEvent();
   }
}
