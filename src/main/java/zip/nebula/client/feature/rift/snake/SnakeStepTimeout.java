package zip.nebula.client.feature.rift.snake;

import kotlin.comparisons.ComparisonsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SnakeStepTimeout {
   public static final long MIN_TIMEOUT = DurationKt.toDuration(250, DurationUnit.MILLISECONDS);

   public static final long computeStepTimeout(LivingMetalSnake livingMetalSnake) {
      Duration medianStepInterval = livingMetalSnake.getMedianStepInterval();
      long val;
      if (medianStepInterval != null) {
         long val2 = KotlinStdlib.durationUnbox(medianStepInterval);
         val = KotlinStdlib.durationUnbox((Duration)ComparisonsKt.maxOf(
               KotlinStdlib.durationBox(MIN_TIMEOUT), KotlinStdlib.durationBox(KotlinReflectBridge.Duration_times_UwyO8pc(val2, 1.3))
            ));
      } else {
         val = MIN_TIMEOUT;
      }

      return val;
   }
}
