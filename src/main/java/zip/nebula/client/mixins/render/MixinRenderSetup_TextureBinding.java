package zip.nebula.client.mixins.render;

import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   targets = {"net.minecraft.client.renderer.rendertype.RenderSetup$TextureBinding"}
)
public interface MixinRenderSetup_TextureBinding {
   @Accessor("location")
   Identifier nebulaClient$getLocation();
}
