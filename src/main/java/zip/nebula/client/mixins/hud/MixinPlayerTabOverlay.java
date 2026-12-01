package zip.nebula.client.mixins.hud;

import androidx.annotation.Nullable;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({PlayerTabOverlay.class})
public interface MixinPlayerTabOverlay {
   @Accessor
   @Nullable
   Component getHeader();

   @Accessor
   @Nullable
   Component getFooter();
}
