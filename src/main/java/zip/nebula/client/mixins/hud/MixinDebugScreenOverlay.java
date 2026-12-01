package zip.nebula.client.mixins.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;

@Mixin({DebugScreenOverlay.class})
public class MixinDebugScreenOverlay {
   @Redirect(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"
      )}
   )
   private BlockPos resolveBlockPos(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED() ? Minecraft.getInstance().gameRenderer.mainCamera().blockPosition() : entity.blockPosition();
   }

   @Redirect(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"
      )}
   )
   private ChunkPos resolveChunkPos(LocalPlayer player) {
      return FreeCamFeature.INSTANCE.isENABLED()
         ? ChunkPos.containing(Minecraft.getInstance().gameRenderer.mainCamera().blockPosition())
         : player.chunkPosition();
   }
}
