package zip.nebula.client.mixins.hud;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAtEntity;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAtEntityTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;

@Mixin({DebugEntryLookingAtEntity.class, DebugEntryLookingAtEntityTags.class})
public class MixinDebugEntryLookingAtEntity {
   @Redirect(
      method = {"display"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/Minecraft;crosshairPickEntity:Lnet/minecraft/world/entity/Entity;",
         opcode = 180
      )}
   )
   private Entity resolveEntity(Minecraft mc) {
      if (!FreeCamFeature.INSTANCE.isENABLED()) {
         return mc.crosshairPickEntity;
      } else {
         Entity cameraEntity = mc.getCameraEntity();
         if (cameraEntity != null && mc.player != null) {
            Camera camera = mc.gameRenderer.mainCamera();
            Vec3 vec = camera.position();
            double value2 = mc.player.entityInteractionRange();
            Vec3 vec2 = vec.add(Vec3.directionFromRotation(camera.xRot(), camera.yRot()).scale(value2));
            BlockHitResult blockHitResult = cameraEntity.level().clip(new ClipContext(vec, vec2, Block.OUTLINE, Fluid.NONE, cameraEntity));
            double distSq = vec.distanceToSqr(blockHitResult.getLocation());
            EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(cameraEntity, vec, vec2, new AABB(vec, vec2).inflate(1.0), EntitySelector.CAN_BE_PICKED, distSq);
            return entityHitResult == null ? null : entityHitResult.getEntity();
         } else {
            return null;
         }
      }
   }
}
