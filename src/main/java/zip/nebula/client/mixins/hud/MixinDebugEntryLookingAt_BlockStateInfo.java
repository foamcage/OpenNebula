package zip.nebula.client.mixins.hud;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAt.BlockStateInfo;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAt.BlockTagInfo;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAt.FluidStateInfo;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAt.FluidTagInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;

import net.minecraft.client.gui.components.debug.DebugEntryLookingAt;
@Mixin({BlockStateInfo.class, BlockTagInfo.class, FluidStateInfo.class, FluidTagInfo.class})
public class MixinDebugEntryLookingAt_BlockStateInfo {
   @Redirect(
      method = {"getHitResult"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;"
      )}
   )
   private HitResult resolveHitResult(Entity entity, double doubleVal, float floatVal, boolean flag) {
      if (!FreeCamFeature.INSTANCE.isENABLED()) {
         return entity.pick(doubleVal, floatVal, flag);
      } else {
         Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
         Vec3 vec = camera.position();
         Vec3 vec2 = vec.add(Vec3.directionFromRotation(camera.xRot(), camera.yRot()).scale(doubleVal));
         return entity.level().clip(new ClipContext(vec, vec2, Block.OUTLINE, flag ? Fluid.ANY : Fluid.NONE, entity));
      }
   }
}
