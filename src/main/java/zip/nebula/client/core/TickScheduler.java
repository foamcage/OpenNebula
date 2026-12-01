package zip.nebula.client.core;

import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.util.math.CooldownTimer;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TickScheduler {
   public static final TickScheduler.Companion COMPANION = new TickScheduler.Companion(null);
   public final ConcurrentLinkedQueue repeatingTasks = new ConcurrentLinkedQueue();
   public final ConcurrentLinkedDeque delayedTasks = new ConcurrentLinkedDeque();
   public static final TickScheduler INSTANCE = new TickScheduler();
   public static final TickScheduler POST_TICK_SCHEDULER = new TickScheduler();

   public final void scheduleDelayed(int idx, Function0 action) {
      this.delayedTasks.addFirst(new Pair(new AtomicInteger(idx), action));
   }

   public final void tickScheduledTasks() {
      Iterable repeatingTasks2 = this.repeatingTasks;

      for (Object item : repeatingTasks2) {
         Job job = (Job)item;
         KotlinStdlib.cancelJob(job, null, 1);
      }

      this.repeatingTasks.clear();
      this.delayedTasks.clear();
   }

   @Subscribe(
      priority = 100
   )
   public final void onPre(MinecraftTickEvent.Pre pre) {
      final kotlin.jvm.functions.Function1 captured1 = pair -> TickScheduler.decrementAndRunIfReady((kotlin.Pair) pair);
      this.delayedTasks.removeIf(((java.util.function.Predicate) arg -> TickScheduler.testTaskPredicate(captured1, arg)));
   }

   static {
      TickScheduler[] tickSchedulers = new TickScheduler[]{INSTANCE, POST_TICK_SCHEDULER};
      Iterable iterable = CollectionsKt.listOf(tickSchedulers);

      for (Object item : iterable) {
         ClientEventBus.processPayloadPrimary(item);
      }
   }

   public static final TickScheduler getPOST_TICK_SCHEDULER() {
      return POST_TICK_SCHEDULER;
   }

   public static final boolean decrementAndRunIfReady(Pair pair) {
      AtomicInteger atomicInteger = (AtomicInteger)pair.component1();
      Function0 action = (Function0)pair.component2();
      boolean flag;
      if (atomicInteger.decrementAndGet() < 0) {
         action.invoke();
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static final boolean testTaskPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final TickScheduler getINSTANCE() {
      return INSTANCE;
   }

   public static final class Companion {
      public final TickScheduler getPreTickScheduler() {
         return TickScheduler.getPOST_TICK_SCHEDULER();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final TickScheduler getPostTickScheduler() {
         return TickScheduler.getINSTANCE();
      }

      @Subscribe
      public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
         this.getPreTickScheduler().tickScheduledTasks();
      }
   }
}
