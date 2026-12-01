package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NpcDialogueWaiter {
   public static final NpcDialogueWaiter INSTANCE = new NpcDialogueWaiter();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
   public static TimeMark lastMarkedAt;

   public final long getTIMEOUT_DURATION() {
      return TIMEOUT_DURATION;
   }

   public final boolean hasDialogueWaiter() {
      boolean flag;
      if (lastMarkedAt != null) {
         TimeMark timeMark = lastMarkedAt;
         flag = KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) < 0;
      } else {
         flag = false;
      }

      return flag;
   }

   public final void setText(String str) {
      if (str.startsWith("[NPC] ")) {
         lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
      }
   }
}
