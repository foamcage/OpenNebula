package zip.nebula.client.mixins.gui;

import java.util.List;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({GuiRenderState.class})
public interface MixinGuiRenderState {
   @Accessor
   List getStrata();
}
