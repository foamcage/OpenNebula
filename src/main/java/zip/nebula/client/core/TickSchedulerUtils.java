package zip.nebula.client.core;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TickSchedulerUtils {
   public static final void waitUntil(TickScheduler tickScheduler, Function0 action, long longVal, Function0 action2, Function0 action3) {
      if (KotlinStdlib.durationCompare(longVal, KotlinStdlib.durationZero()) < 0) {
         if (action2 != null) {
            action2.invoke();
         }
      } else {
         tickScheduler.scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> TickSchedulerUtils.pollWaitUntilTick(action, action3, tickScheduler, longVal, action2)));
      }
   }

   public static final void repeatWhile(TickScheduler tickScheduler, Function0 action, Function0 action2) {
      tickScheduler.scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> TickSchedulerUtils.pollRepeatWhileTick(action, action2, tickScheduler)));
   }

   public static final Unit pollWaitUntilTick(Function0 action, Function0 action2, TickScheduler tickScheduler, long longVal, Function0 action3) {
      if ((Boolean)action.invoke()) {
         action2.invoke();
      } else {
         waitUntil(tickScheduler, action, KotlinStdlib.durationMinus(longVal, DurationKt.toDuration(50, DurationUnit.MILLISECONDS)), action3, action2);
      }

      return Unit.INSTANCE;
   }

   public static final Unit pollRepeatWhileTick(Function0 action, Function0 action2, TickScheduler tickScheduler) {
      if ((Boolean)action.invoke()) {
         action2.invoke();
         repeatWhile(tickScheduler, action, action2);
      }

      return Unit.INSTANCE;
   }
}
