package zip.nebula.client.duck;

import zip.nebula.client.event.RenderEvents.LivingEntityScaleEvent;

public interface EntityModelScaleAccess {
   LivingEntityScaleEvent.NoneOption nebulaClient$getModelScaleTarget();

   void nebulaClient$setModelScaleTarget(LivingEntityScaleEvent.NoneOption noneOption);
}
