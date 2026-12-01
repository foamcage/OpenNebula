package zip.nebula.client.mixins.world;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zip.nebula.client.event.WorldEvents.PlayerVelocityDirectionEvent;

@Mixin({Entity.class})
public class MixinEntityVelocityDirection {
   @Redirect(
      method = {"moveRelative"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getYRot()F"
      )}
   )
   private float resolveFactor(Entity entity) {
      if (entity instanceof LocalPlayer) {
         PlayerVelocityDirectionEvent playerVelocityDirectionEvent = new PlayerVelocityDirectionEvent(entity.getYRot());
         playerVelocityDirectionEvent.postEvent();
         return playerVelocityDirectionEvent.getYaw();
      } else {
         return entity.getYRot();
      }
   }
}
