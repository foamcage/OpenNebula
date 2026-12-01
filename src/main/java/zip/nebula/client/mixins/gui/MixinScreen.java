package zip.nebula.client.mixins.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.RenderEvents.ScreenRenderPreEvent;
import zip.nebula.client.network.telemetry.PlaytimeStatsTracker;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;

@Mixin({Screen.class})
public class MixinScreen {
   @Inject(
      method = {"extractRenderStateWithTooltipAndSubtitles"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopGuiGraphics(GuiGraphicsExtractor graphics, int idx, int index, float floatVal, CallbackInfo callbackInfo) {
      if (PlaytimeStatsTracker.INSTANCE.shouldText((Screen)(Object)this)) {
         callbackInfo.cancel();
      } else if (new ScreenRenderPreEvent((Screen)(Object)this, graphics, idx, index, floatVal).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"extractPanorama"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopGuiGraphics(GuiGraphicsExtractor graphics, float floatVal, CallbackInfo callbackInfo) {
      NebulaMenuBackground.INSTANCE.applyGuiGraphics(graphics);
      callbackInfo.cancel();
   }

   @Inject(
      method = {"extractRenderState"},
      at = {@At("TAIL")}
   )
   private void processGuiGraphics(GuiGraphicsExtractor graphics, int idx, int index, float floatVal, CallbackInfo callbackInfo) {
      if (!(((Object)this) instanceof AbstractContainerScreen)) {
         new RenderScreenEvent((Screen)(Object)this, graphics, idx, index, floatVal).postEvent();
      }
   }
}
