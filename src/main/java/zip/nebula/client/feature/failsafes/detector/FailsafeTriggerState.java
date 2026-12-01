package zip.nebula.client.feature.failsafes.detector;

import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;

public final class FailsafeTriggerState {
   public static final FailsafeTriggerState INSTANCE = new FailsafeTriggerState();
   public static int count;
   public static int secondaryCount;

   public final int getCount() {
      return count;
   }

   public final void setCount(int idx) {
      count = idx;
   }

   @Subscribe
   public final void onPre(MinecraftTickEvent.Pre pre) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null && !MacroLifecycleManager.INSTANCE.getActiveMacro().isPaused() && count > 0) {
         int idx = secondaryCount++;
         if (idx >= 40) {
            secondaryCount = 0;
            idx = count;
            count = idx + -1;
         }
      }
   }
}
