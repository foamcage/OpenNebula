package zip.nebula.client.mixins.hud;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zip.nebula.client.event.RenderEvents.BossBarRenderEvent;

@Mixin({BossHealthOverlay.class})
public class MixinBossHealthOverlay {
   @WrapOperation(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/LerpingBossEvent;getName()Lnet/minecraft/network/chat/Component;"
      )}
   )
   private Component resolveDisplayComponent(LerpingBossEvent lerpingBossEvent, Operation operation) {
      BossBarRenderEvent bossBarRenderEvent = new BossBarRenderEvent(lerpingBossEvent, (Component)operation.call(lerpingBossEvent));
      bossBarRenderEvent.postEvent();
      return bossBarRenderEvent.getComponent();
   }
}
