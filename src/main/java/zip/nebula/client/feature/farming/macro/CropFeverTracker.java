package zip.nebula.client.feature.farming.macro;
import java.util.Objects;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CropFeverTracker {
   public static final CropFeverTracker INSTANCE = new CropFeverTracker();
   public static final CooldownTimer context;

   public final boolean isReady() {
      return !CooldownTimer.hasElapsedWithDefaults(context, false, 1, null);
   }

   static {
      CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(63, DurationUnit.SECONDS));
      cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
      context = cooldownTimer;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      if (Objects.equals(str, "WOAH! You caught a case of the CROP FEVER for 60 seconds!")) {
         context.reset();
      } else if (Objects.equals(str, "GONE! Your CROP FEVER has been cured!")) {
         context.rewindByDuration(KotlinStdlib.durationZero());
      }
   }
}
