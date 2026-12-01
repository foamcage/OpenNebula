package zip.nebula.client.mixins.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zip.nebula.client.event.RenderEvents.LivingEntityScaleEvent;

import zip.nebula.client.mixins.duck.EntityModelScaleAccess;
@Mixin({LivingEntityRenderState.class})
public class MixinLivingEntityRenderState implements EntityModelScaleAccess {
   @Unique
   private LivingEntityScaleEvent.NoneOption nestedState = LivingEntityScaleEvent.NoneOption.NONE;

   @Override
   public LivingEntityScaleEvent.NoneOption nebulaClient$getModelScaleTarget() {
      return this.nestedState;
   }

   @Override
   public void nebulaClient$setModelScaleTarget(LivingEntityScaleEvent.NoneOption nestedState2) {
      this.nestedState = nestedState2;
   }
}
