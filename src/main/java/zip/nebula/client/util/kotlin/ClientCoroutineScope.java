package zip.nebula.client.util.kotlin;

import java.util.Comparator;
import java.util.PriorityQueue;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CancellableContinuation;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.Delay;
import kotlinx.coroutines.DisposableHandle;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;

public final class ClientCoroutineScope {
   public static final CoroutineScope CLIENT_SCOPE = CoroutineScopeKt.CoroutineScope(ClientTickDispatcher.INSTANCE);

   public static final CoroutineScope getCLIENT_SCOPE() {
      return CLIENT_SCOPE;
   }

    public static final class ClientTickDispatcher extends CoroutineDispatcher implements Delay {
       public static final ClientTickDispatcher INSTANCE;
       public static final ArrayDeque dispatchQueue;
       public static final PriorityQueue delayedContinuations;
       public static long currentTick;


       @Override
       public void scheduleResumeAfterDelay(long longVal, CancellableContinuation cancellableContinuation) {
          long val = RangesKt.coerceAtLeast(longVal / 50L, 1L);
          long val2 = currentTick + val;
          ClientTickDispatcher.DelayedResume delayedResume = new ClientTickDispatcher.DelayedResume(val2, cancellableContinuation);
          delayedContinuations.offer(delayedResume);
          cancellableContinuation.invokeOnCancellation(((kotlin.jvm.functions.Function1) ex -> ClientTickDispatcher.cancelDelayedResume(delayedResume, (java.lang.Throwable) ex)));
       }


       public static boolean isActiveMarker() {
          return true;
       }


       static {
          if (!isActiveMarker()) {
          }

          INSTANCE = new ClientTickDispatcher();
          dispatchQueue = new ArrayDeque(16);
          delayedContinuations = new PriorityQueue(16, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
             ClientTickDispatcher.DelayedResume _c1_delayedResume = (ClientTickDispatcher.DelayedResume)_cmpA1;
             Comparable _c1_wakeTick = _c1_delayedResume.getWakeTick();
             _c1_delayedResume = (ClientTickDispatcher.DelayedResume)_cmpB1;
             Comparable _c1_comparable = _c1_wakeTick;
             return ComparisonsKt.compareValues(_c1_comparable, _c1_delayedResume.getWakeTick());
          }));
       }

       @Override
       public void dispatch(CoroutineContext context, Runnable task) {
          dispatchQueue.add(task);
       }

       @Subscribe(
          priority = 1000
       )
       public final void onPre(MinecraftTickEvent.Pre pre) {
          int idx = ((int)(currentTick++));
          idx = dispatchQueue.size();

          for (int i = 0; i < idx; i++) {
             ((Runnable)dispatchQueue.removeFirst()).run();
          }

          while (!delayedContinuations.isEmpty() && ((ClientTickDispatcher.DelayedResume)delayedContinuations.peek()).getWakeTick() <= currentTick) {
             ClientTickDispatcher.DelayedResume delayedResume = (ClientTickDispatcher.DelayedResume)delayedContinuations.poll();
             if (delayedResume.getContinuation().isActive()) {
                Continuation continuation = delayedResume.getContinuation();
                continuation.resumeWith(KotlinReflectBridge.Result_constructor_impl(Unit.INSTANCE));
             }
          }
       }

       @Override
       public boolean isDispatchNeeded(CoroutineContext context) {
          return true;
       }

       public static final Unit cancelDelayedResume(ClientTickDispatcher.DelayedResume delayedResume, Throwable ex) {
          delayedContinuations.remove(delayedResume);
          return Unit.INSTANCE;
       }

       public static final class DelayedResume {
          public final long wakeTick;
          public final CancellableContinuation continuation;

          public final CancellableContinuation getContinuation() {
             return this.continuation;
          }

          public final long getWakeTick() {
             return this.wakeTick;
          }

          public DelayedResume(long wakeTick2, CancellableContinuation continuation2) {
             this.wakeTick = wakeTick2;
             this.continuation = continuation2;
          }
       }

    }
}
