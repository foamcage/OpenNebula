package zip.nebula.client.ui.compose.runtime;

import java.util.concurrent.ConcurrentLinkedQueue;
import kotlin.coroutines.CoroutineContext;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.coroutines.CoroutineDispatcher;

import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
public final class ComposeRenderDispatcher extends CoroutineDispatcher {
   public static final ComposeRenderDispatcher.Companion COMPANION = new ComposeRenderDispatcher.Companion(null);
   public final Thread renderThread;
   public final ConcurrentLinkedQueue taskQueue;

   public final void drainPendingTasks() {
      Thread thread = Thread.currentThread();
      if (thread != this.renderThread) {
         String str = "Compose dispatcher drained from " + thread.getName() + "; expected " + this.renderThread.getName();
         throw new IllegalStateException(str.toString());
      } else {
         while (true) {
            Runnable task = (Runnable)this.taskQueue.poll();
            if (task == null) {
               return;
            }

            Runnable task2 = task;
            task2.run();
         }
      }
   }

   @JvmStatic
   public static final CoroutineDispatcher currentRenderDispatcher() {
      return COMPANION.currentRenderDispatcher();
   }

   public ComposeRenderDispatcher(Thread renderThread2) {
      this.renderThread = renderThread2;
      this.taskQueue = new ConcurrentLinkedQueue();
   }

   @Override
   public void dispatch(CoroutineContext context, Runnable task) {
      this.taskQueue.add(task);
   }

   @Override
   public boolean isDispatchNeeded(CoroutineContext context) {
      return Thread.currentThread() != this.renderThread;
   }

   public static final class Companion {
      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      @JvmStatic
      public final CoroutineDispatcher currentRenderDispatcher() {
         ComposeRenderDispatcher composeRenderDispatcher = (ComposeRenderDispatcher)ComposeSceneManager.getTHREAD_DISPATCHERS().get(Thread.currentThread());
         if (composeRenderDispatcher == null) {
            throw new IllegalStateException("Compose delayed task scheduled outside a registered render thread".toString());
         } else {
            return composeRenderDispatcher;
         }
      }
   }
}
