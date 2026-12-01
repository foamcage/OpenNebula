package zip.nebula.client.mixins.gui;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.RenderEvents.HudRenderEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.ui.compose.runtime.ComposeFrameHooks;

@Mixin({Gui.class})
public class MixinGuiOverlay {
   @Inject(
      method = {"setScreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopParentScreen(@Nullable Screen screen, CallbackInfo callbackInfo) {
      if (new ScreenOpenEvent(screen).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("HEAD")}
   )
   private void processDeltaTracker(DeltaTracker deltaTracker, boolean flag, boolean flag2, CallbackInfo callbackInfo) {
      ComposeFrameHooks.onFrameStart();
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/toasts/ToastManager;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
         shift = Shift.AFTER
      )}
   )
   private void processDeltaTracker(DeltaTracker deltaTracker, boolean flag, boolean flag2, CallbackInfo callbackInfo, @Local GuiGraphicsExtractor graphics) {
      new HudRenderEvent(graphics, deltaTracker.getGameTimeDeltaPartialTick(true)).postEvent();
   }
}
