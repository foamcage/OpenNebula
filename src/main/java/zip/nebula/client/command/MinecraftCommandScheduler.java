package zip.nebula.client.command;

import dev.rollczi.litecommands.scheduler.AbstractMainThreadBasedScheduler;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;

public abstract class MinecraftCommandScheduler extends AbstractMainThreadBasedScheduler {
   public final ScheduledExecutorService delayScheduler = Executors.newSingleThreadScheduledExecutor();
   public final ExecutorService asyncExecutor = Executors.newFixedThreadPool(Math.max(1, Runtime.getRuntime().availableProcessors() / 2));

   @Override
   public void runSynchronous(Runnable task, Duration duration) {
      if (duration.isZero()) {
         this.getEventLoop().submit(task);
      } else {
         this.delayScheduler.schedule(((java.util.concurrent.Callable) () -> (this).scheduleSyncTask(task)), duration.toMillis(), TimeUnit.MILLISECONDS);
      }
   }

   public CompletableFuture scheduleSyncTask(Runnable task) {
      return this.getEventLoop().submit(task);
   }

   @Override
   public void runAsynchronous(Runnable task, Duration duration) {
      if (duration.isZero()) {
         this.asyncExecutor.submit(task);
      } else {
         this.delayScheduler.schedule(((java.util.concurrent.Callable) () -> (this).submitAsyncTask(task)), duration.toMillis(), TimeUnit.MILLISECONDS);
      }
   }

   public Future submitAsyncTask(Runnable task) {
      return this.asyncExecutor.submit(task);
   }

   @Override
   public void shutdown() {
      this.delayScheduler.shutdown();
      this.asyncExecutor.shutdown();
   }

   public abstract ReentrantBlockableEventLoop getEventLoop();
}
