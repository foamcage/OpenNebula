package zip.nebula.client.mixins.compose;

import androidx.compose.ui.node.RootNodeOwner;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(
   value = {RootNodeOwner.class},
   remap = false
)
public abstract class MixinRootNodeOwner {
}
