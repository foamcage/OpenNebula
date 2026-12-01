package zip.nebula.client.feature.failsafes.detector;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
public final class FailsafeAudioChannel {
   public static final FailsafeAudioChannel INSTANCE = new FailsafeAudioChannel();
   public static boolean active;
   public static int count;
   public static Float factor;

   public final boolean isActive() {
      return active;
   }

   public final void updateActive() {
      if (!active) {
         count = 0;
         active = true;
         float finalSoundSourceVolume = MinecraftAccessor.getInstance().options.getFinalSoundSourceVolume(SoundSource.MASTER);
         if (finalSoundSourceVolume <= 0.0F) {
            factor = finalSoundSourceVolume;
            double value = RangesKt.coerceIn(FailsafeAlertsFeature.INSTANCE.getSoundVolume().doubleValue() / 100.0, 0.0, 1.0);
            MinecraftAccessor.getInstance().options.getSoundSourceOptionInstance(SoundSource.MASTER).set(value);
         }

         ClientEventBus.processPayloadPrimary(this);
      }
   }

   public final void updateActiveSecondary() {
      if (active) {
         active = false;
         ClientEventBus.processPayload(this);
         if (factor != null) {
            float amount = factor.floatValue();
            MinecraftAccessor.getInstance().options.getSoundSourceOptionInstance(SoundSource.MASTER).set((double)amount);
            factor = null;
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (active) {
         count++;
         if (count <= 60) {
            if (count % 2 == 0) {
               MinecraftAccessor.getPlayer().playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
            }

            return;
         }
      }

      this.updateActiveSecondary();
   }
}
