package zip.nebula.client.core;

import java.util.List;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.api.StoppableTask;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;

public abstract class SubTaskBase implements StoppableTask {
   public final List eventListeners = CollectionsKt.emptyList();
   public boolean running;
   public static final int STABILITY_FLAGS;

   @Override
   public void stopTask() {
      Iterable activeListeners = this.getActiveListeners();

      for (Object item : activeListeners) {
         StoppableTask stoppableTask = (StoppableTask)item;
         stoppableTask.stopTask();
      }
   }


   @Subscribe
   public final void onSubTaskBaseStopped(MacroLifecycleEvent.Stopped stopped) {
      this.stopTask();
   }

   public List getActiveListeners() {
      return this.eventListeners;
   }


   public final boolean isRunning() {
      return this.running;
   }

   public final void setRunning(boolean running2) {
      this.running = running2;
   }

   public void stopIfRunning() {
      if (this.running) {
         this.stopTask();
      }
   }

   static {

      STABILITY_FLAGS = 8;
   }
}
