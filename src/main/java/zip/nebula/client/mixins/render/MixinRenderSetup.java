package zip.nebula.client.mixins.render;

import java.util.Map;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({RenderSetup.class})
public interface MixinRenderSetup {
   @Accessor("textures")
   Map nebulaClient$getTextureBindings();
}
