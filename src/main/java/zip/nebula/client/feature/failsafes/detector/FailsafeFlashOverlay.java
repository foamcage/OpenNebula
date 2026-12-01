package zip.nebula.client.feature.failsafes.detector;

import androidx.compose.runtime.internal.StabilityInferred;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
public final class FailsafeFlashOverlay {
   public static final FailsafeFlashOverlay INSTANCE = new FailsafeFlashOverlay();
   public static boolean isFlashing;
   public static long flashStartMillis;

   @Subscribe
   public final void onRender2DEvent(Render2DEvent render2DEvent) {
      if (isFlashing && MinecraftAccessor.getPlayer() != null) {
         long nowMs = System.currentTimeMillis();
         if (nowMs - flashStartMillis >= FailsafeAlertsFeature.INSTANCE.getFlashWhenAlertedDuration().longValue() * 1000L) {
            this.stopFlash();
         } else {
            boolean flag = (nowMs - flashStartMillis) / (long)500 % (long)2 == 0L;
            int idx = flag ? 2147418112 : 2147483392;
            render2DEvent.getDrawContext().fill(0, 0, render2DEvent.getScreenWidth(), render2DEvent.getScreenHeight(), idx);
         }
      }
   }

   public final void startFlash() {
      if (!isFlashing) {
         isFlashing = true;
         flashStartMillis = System.currentTimeMillis();
         ClientEventBus.processPayloadPrimary(this);
      }
   }

   public final void stopFlash() {
      if (isFlashing) {
         isFlashing = false;
         ClientEventBus.processPayload(this);
      }
   }
}
