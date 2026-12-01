package zip.nebula.client.mixins.compose;

import com.mojang.blaze3d.systems.GpuSurface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({GpuSurface.class})
public interface MixinGpuSurface {
   @Accessor("hasImageAcquired")
   void setHasImageAcquired(boolean flag);
}
