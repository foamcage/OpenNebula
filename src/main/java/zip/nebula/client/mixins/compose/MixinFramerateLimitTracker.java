package zip.nebula.client.mixins.compose;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.FramerateLimitTracker.FramerateThrottleReason;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.misc.general.PerformanceOptimizationFeature;

@Mixin({FramerateLimitTracker.class})
public class MixinFramerateLimitTracker {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(
      method = {"getFramerateLimit"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      if (PerformanceOptimizationFeature.INSTANCE.getOptimizationMode() && MacroLifecycleManager.INSTANCE.hasState()) {
         int returnValue = (Integer)callbackInfoReturnable.getReturnValue();
         callbackInfoReturnable.setReturnValue(Math.min(returnValue, PerformanceOptimizationFeature.INSTANCE.getOptimizationFpsLimit().intValue()));
      }
   }

   @Inject(
      method = {"getThrottleReason"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void processCallbackInfoReturnablePrimary(CallbackInfoReturnable callbackInfoReturnable) {
      if (MacroLifecycleManager.INSTANCE.hasState()) {
         switch ((FramerateThrottleReason)callbackInfoReturnable.getReturnValue()) {
            case SHORT_AFK:
            case LONG_AFK:
            case WINDOW_ICONIFIED:
               callbackInfoReturnable.setReturnValue(
                  this.minecraft.level == null && (this.minecraft.gui.screen() != null || this.minecraft.gui.overlay() != null)
                     ? FramerateThrottleReason.OUT_OF_LEVEL_MENU
                     : FramerateThrottleReason.NONE
               );
            case NONE:
            case OUT_OF_LEVEL_MENU:
         }
      }
   }
}
