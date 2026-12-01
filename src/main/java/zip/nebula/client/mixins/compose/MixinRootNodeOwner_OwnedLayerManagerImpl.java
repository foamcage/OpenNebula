package zip.nebula.client.mixins.compose;

import androidx.compose.ui.graphics.GraphicsContext;
import androidx.compose.ui.graphics.layer.GraphicsLayer;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import zip.nebula.client.ui.ComposePlatformInit;

@Mixin(
   targets = {"androidx.compose.ui.node.RootNodeOwner$OwnedLayerManagerImpl"},
   remap = false
)
public abstract class MixinRootNodeOwner_OwnedLayerManagerImpl {
   @ModifyArg(
      method = {"createLayer*"},
      at = {@At(
         value = "INVOKE",
         target = "Landroidx/compose/ui/node/GraphicsLayerOwnerLayer;<init>(Landroidx/compose/ui/graphics/layer/GraphicsLayer;Landroidx/compose/ui/graphics/GraphicsContext;Landroidx/compose/ui/node/OwnedLayerManager;Lkotlin/jvm/functions/Function2;Lkotlin/jvm/functions/Function0;)V"
      )},
      index = 1
   )
   private GraphicsContext resolveGraphicsContext(GraphicsContext graphicsContext, @Local(argsOnly = true,name = {"explicitLayer"}) GraphicsLayer graphicsLayer) {
      return graphicsLayer == null ? ComposePlatformInit.getLayerSurface() : null;
   }
}
