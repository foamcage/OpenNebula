package zip.nebula.client.mixins.accessor;

import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({RenderSystem.class})
public interface RenderSystemAccessor {
   @Accessor("renderThread")
   static void setRenderThread(Thread thread) {
      throw new AssertionError();
   }
}
