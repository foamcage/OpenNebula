package zip.nebula.client.mixins.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryPosition;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;

@Mixin({DebugEntryPosition.class})
public class MixinDebugEntryPosition {
   @Redirect(
      method = {"display"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getX()D"
      )}
   )
   private double resolveDistance(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED() ? Minecraft.getInstance().gameRenderer.mainCamera().position().x : entity.getX();
   }

   @Redirect(
      method = {"display"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getY()D"
      )}
   )
   private double resolveDistancePrimary(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED() ? Minecraft.getInstance().gameRenderer.mainCamera().position().y : entity.getY();
   }

   @Redirect(
      method = {"display"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getZ()D"
      )}
   )
   private double resolveDistanceSecondary(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED() ? Minecraft.getInstance().gameRenderer.mainCamera().position().z : entity.getZ();
   }

   @Redirect(
      method = {"display"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getYRot()F"
      )}
   )
   private float resolveFactor(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED() ? Minecraft.getInstance().gameRenderer.mainCamera().yRot() : entity.getYRot();
   }

   @Redirect(
      method = {"display"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getXRot()F"
      )}
   )
   private float resolveFactorPrimary(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED() ? Minecraft.getInstance().gameRenderer.mainCamera().xRot() : entity.getXRot();
   }

   @Redirect(
      method = {"display"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getDirection()Lnet/minecraft/core/Direction;"
      )}
   )
   private Direction resolveFacingDirection(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED()
         ? Direction.fromYRot((double)Minecraft.getInstance().gameRenderer.mainCamera().yRot())
         : entity.getDirection();
   }
}
