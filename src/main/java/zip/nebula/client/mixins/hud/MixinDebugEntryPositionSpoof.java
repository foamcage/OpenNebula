package zip.nebula.client.mixins.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryBiome;
import net.minecraft.client.gui.components.debug.DebugEntryChunkGeneration;
import net.minecraft.client.gui.components.debug.DebugEntryHeightmap;
import net.minecraft.client.gui.components.debug.DebugEntryLight;
import net.minecraft.client.gui.components.debug.DebugEntryLocalDifficulty;
import net.minecraft.client.gui.components.debug.DebugEntryPosition;
import net.minecraft.client.gui.components.debug.DebugEntrySectionPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;

@Mixin({DebugEntryPosition.class, DebugEntrySectionPosition.class, DebugEntryBiome.class, DebugEntryLight.class, DebugEntryHeightmap.class, DebugEntryLocalDifficulty.class, DebugEntryChunkGeneration.class})
public class MixinDebugEntryPositionSpoof {
   @Redirect(
      method = {"display"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"
      )}
   )
   private BlockPos resolveBlockPos(Entity entity) {
      return FreeCamFeature.INSTANCE.isENABLED() ? Minecraft.getInstance().gameRenderer.mainCamera().blockPosition() : entity.blockPosition();
   }
}
