package zip.nebula.client.mixins.compose;

import androidx.compose.ui.Actuals_desktopKt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.ui.compose.runtime.ComposeRenderDispatcher;

@Mixin(
   value = {Actuals_desktopKt.class},
   remap = false
)
public abstract class MixinActuals_desktopKt {
   @Inject(
      method = {"getPostDelayedDispatcher()Lkotlin/coroutines/CoroutineContext;"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private static void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(ComposeRenderDispatcher.currentRenderDispatcher());
   }
}
