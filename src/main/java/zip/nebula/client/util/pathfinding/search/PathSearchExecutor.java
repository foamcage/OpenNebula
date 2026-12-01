package zip.nebula.client.util.pathfinding.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
public final class PathSearchExecutor {

    public static final PathSearchExecutor INSTANCE = new PathSearchExecutor();

    public static final ExecutorService executor = Executors.newSingleThreadExecutor(((java.util.concurrent.ThreadFactory) PathSearchExecutor::resolveNebulaPath));

    public static final ExecutorService activeExecutor = Executors.newSingleThreadExecutor(((java.util.concurrent.ThreadFactory) PathSearchExecutor::resolveNebulaPathNow));

    public static volatile PathSearchExecutor.ActiveSearchHandle activeSearchHandle;

    public static PathSearchExecutor.ActiveSearchHandle currentActiveSearchHandle;

    public static long lastTimestamp;

    public static long activeLastTimestamp;

    public static long currentLastTimestamp = -1L;

    public static long primaryLastTimestamp;

    public static final ArrayList entries = new ArrayList();

    public static final ArrayList getEntries() {
        return entries;
    }

    private void updateSearchExecutor() {
        Object obj = null;
        if (currentActiveSearchHandle != null) {
            PathSearchExecutor.ActiveSearchHandle activeSearchHandle2 = currentActiveSearchHandle;
            if (activeSearchHandle2.getSecondaryLastTimestamp() != 0L) {
                currentActiveSearchHandle = null;
                long val = activeSearchHandle2.getSecondaryLastTimestamp() / 1000000L;
                String label = activeSearchHandle2.getLabel();
                long val2 = val - (long) activeSearchHandle2.getActiveCounter();
                String str = activeSearchHandle2.getAtomicFlag().get() ? " (cancelled)" : "";
                int activeCounter = activeSearchHandle2.getActiveCounter();
                long val3 = val2;
                String text = label;
                PathfinderSessionLogger.INSTANCE.applyText("Search " + text + " ended after " + val + " ms, " + val3 + " ms past its " + activeCounter + " ms timeout" + str);
            }
        }
        if (activeSearchHandle != null) {
            PathSearchExecutor.ActiveSearchHandle activeSearchHandle3 = activeSearchHandle;
            if (activeSearchHandle3.getActiveCounter() > 0 && activeSearchHandle3.getSecondaryLastTimestamp() == 0L) {
                long nowNanos = System.nanoTime();
                long val4 = (nowNanos - activeSearchHandle3.getPrimaryLastTimestamp()) / 1000000L;
                long val5 = val4 - (long) activeSearchHandle3.getActiveCounter();
                if (val5 >= 100L) {
                    if (activeSearchHandle3.getCachedLastTimestamp() == 0L || nowNanos - activeSearchHandle3.getCachedLastTimestamp() >= 5000000000L) {
                        activeSearchHandle3.setCachedLastTimestamp(nowNanos);
                        currentActiveSearchHandle = activeSearchHandle3;
                        Iterable iterable = entries;
                        int idx;
                        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                            idx = 0;
                        } else {
                            int index = 0;
                            for (Object item : iterable) {
                                PathSearchExecutor.ActiveSearchHandle activeSearchHandle4 = (PathSearchExecutor.ActiveSearchHandle) item;
                                if (activeSearchHandle4 != activeSearchHandle3 && !activeSearchHandle4.isActive() && activeSearchHandle4.getPrimaryLastTimestamp() == 0L) {
                                    if (++index < 0) {
                                        CollectionsKt.throwCountOverflow();
                                    }
                                }
                            }
                            idx = index;
                        }
                        int index2 = idx;
                        Object item2;
                        try {
                            item2 = this;
                            item2 = KotlinResultUtils.of(NativePathfinderBridge.INSTANCE.pollSearchProgress(activeSearchHandle3.getCounter()));
                        } catch (Throwable throwable) {
                            item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                        }
                        String text2;
                        int index3;
                        long val6;
                        String text3;
                        Object item3;
                        String text4;
                        label92: {
                            Pair pair = (Pair) (KotlinResultUtils.isFailure(item2) ? null : item2);
                            obj = PathfinderSessionLogger.INSTANCE;
                            text2 = activeSearchHandle3.getLabel();
                            index3 = activeSearchHandle3.getActiveCounter();
                            val6 = lastTimestamp - activeSearchHandle3.getLastTimestamp();
                            text3 = activeSearchHandle3.getAtomicFlag().get() ? ", cancelled" : "";
                            item3 = activeSearchHandle3.getActionCallback().invoke();
                            if (pair != null) {
                                text4 = (String) pair.getSecond();
                                if (text4 != null) {
                                    break label92;
                                }
                            }
                            text4 = "no plan runs under its request id";
                        }
                        String text5 = text4;
                        Object item4 = item3;
                        String text6 = text3;
                        long val7 = val6;
                        int index4 = index3;
                        String text7 = text2;
                        ((PathfinderSessionLogger)(obj)).applyText("Search " + text7 + " still running after " + val4 + " ms, " + val5 + " ms past its " + index4 + " ms timeout (asked " + val7 + " ticks ago, " + index2 + " queued behind it" + text6 + "). Request: " + item4 + ". Hyperlane: " + text5);
                    }
                }
            }
        }
    }

    @Subscribe(priority = 1500)
    public final void onStart(ClientTickEvent.Start start) {
        int idx = ((int)(lastTimestamp++));
        activeLastTimestamp = 0L;
        boolean flag = System.nanoTime() - primaryLastTimestamp >= 10000000L;
        for (PathSearchExecutor.ActiveSearchHandle activeSearchHandle2 : ((Iterable<PathSearchExecutor.ActiveSearchHandle>)(CollectionsKt.toList(entries)))) {
            this.handleActiveSearchHandle(activeSearchHandle2, flag && !activeSearchHandle2.isActive());
        }
        this.updateSearchExecutor();
    }

    public final long getLastTimestamp() {
        return lastTimestamp;
    }

    private Void resolvePathSearch(PathSearchExecutor.ActiveSearchHandle activeSearchHandle2, Throwable ex) {
        NebulaRuntime.resetText("Path search " + activeSearchHandle2.getLabel() + " failed", ex);
        PathfinderSessionLogger.INSTANCE.applyText("Search " + activeSearchHandle2.getLabel() + " failed: " + ex);
        return null;
    }

    public static final Thread resolveNebulaPath(Runnable task) {
        Thread thread = new Thread(task, "Nebula path search");
        thread.setDaemon(true);
        return thread;
    }

    public static PathSearchExecutor.SearchHandle resolveSearchHandle(PathSearchExecutor pathSearchExecutor, String str, Function1 callback, Function1 callback2, int idx, Function0 action, boolean flag, Function1 callback3, int index, Object obj) {
        if ((index & 4) != 0) {
            callback2 = ((kotlin.jvm.functions.Function1) PathSearchExecutor::handleSearchExecutorAlt);
        }
        if ((index & 8) != 0) {
            idx = 0;
        }
        if ((index & 16) != 0) {
            action = ((kotlin.jvm.functions.Function0) PathSearchExecutor::formatText);
        }
        if ((index & 32) != 0) {
            flag = false;
        }
        return pathSearchExecutor.resolveSearchHandle(str, callback, callback2, idx, action, flag, callback3);
    }

    public final Object dispatchText(String str, Function1 callback) {
        long nowNanos = System.nanoTime();
        Object obj;
        try {
            obj = callback.invoke(this.resolveSearchExecutor());
        } catch (Exception ex) {
            NebulaRuntime.resetText("Path search " + str + " failed", ex);
            PathfinderSessionLogger.INSTANCE.applyText("Search " + str + " failed: " + ex);
            obj = null;
        } finally {
            this.handleSearchExecutor(System.nanoTime() - nowNanos);
        }
        return obj;
    }

    public static final Thread resolveNebulaPathNow(Runnable task) {
        Thread thread = new Thread(task, "Nebula path search ahead");
        thread.setDaemon(true);
        thread.setPriority(1);
        return thread;
    }

    public final PathSearchExecutor.SearchHandle resolveSearchHandle(String str, Function1 callback, Function1 callback2, int idx, Function0 action, boolean flag, Function1 callback3) {
        int index = NativePathfinderBridge.INSTANCE.allocateSearchId();
        PathSearchExecutor.ActiveSearchHandle activeSearchHandle2 = new PathSearchExecutor.ActiveSearchHandle(str, index, callback2, callback3, lastTimestamp, System.nanoTime(), idx, action, flag);
        activeSearchHandle2.setFuture(CompletableFuture.supplyAsync(((java.util.function.Supplier) () -> PathSearchExecutor.resolveActiveSearchHandle(activeSearchHandle2, flag, callback, index)), flag ? activeExecutor : executor));
        entries.add(activeSearchHandle2);
        if (MinecraftAccessor.getInstance().isSameThread() && !flag) {
            handlePathSearchExecutor(this, activeSearchHandle2, false, 2, null);
        }
        return activeSearchHandle2;
    }

    @Subscribe(priority = -1500)
    public final void onEnd(ClientTickEvent.End end) {
        primaryLastTimestamp = System.nanoTime();
    }

    public static final String formatText() {
        return "";
    }

    private void handleSearchExecutor(long longVal) {
        activeLastTimestamp += longVal;
        if (activeLastTimestamp >= 35000000L && currentLastTimestamp != lastTimestamp) {
            currentLastTimestamp = lastTimestamp;
            PathfinderSessionLogger.INSTANCE.applyText("Searches took this tick's whole 35 ms on the main thread, " + entries.size() + " still pending");
        }
    }

    public static final Object resolveActiveSearchHandle(PathSearchExecutor.ActiveSearchHandle activeSearchHandle2, boolean flag, Function1 callback, int idx) {
        if (activeSearchHandle2.getAtomicFlag().get()) {
            return null;
        } else {
            long nowNanos = System.nanoTime();
            activeSearchHandle2.setPrimaryLastTimestamp(nowNanos);
            if (!flag) {
                activeSearchHandle = activeSearchHandle2;
            }
            Object obj;
            try {
                obj = callback.invoke(idx);
            } finally {
                activeSearchHandle2.setSecondaryLastTimestamp(System.nanoTime() - nowNanos);
                if (!flag) {
                    activeSearchHandle = null;
                }
            }
            return obj;
        }
    }

    public static void handlePathSearchExecutor(PathSearchExecutor pathSearchExecutor, PathSearchExecutor.ActiveSearchHandle activeSearchHandle2, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        pathSearchExecutor.handleActiveSearchHandle(activeSearchHandle2, flag);
    }

    private int resolveSearchExecutor() {
        return RangesKt.coerceAtLeast((int) ((35000000L - activeLastTimestamp) / 1000000L), 1);
    }

    private void handleActiveSearchHandle(PathSearchExecutor.ActiveSearchHandle activeSearchHandle2, boolean flag) {
      try {
        if (!activeSearchHandle2.isCancelled()) {
            long val = flag ? 35000000L - activeLastTimestamp : 0L;
            long nowNanos = System.nanoTime();
            Object obj;
            try {
                Object item;
                if (val > 0L) {
                    item = activeSearchHandle2.getFuture().get(val, TimeUnit.NANOSECONDS);
                } else {
                    obj = activeSearchHandle2.getFuture().getNow(null);
                    if (!activeSearchHandle2.getFuture().isDone()) {
                        return;
                    }
                    item = obj;
                }
                obj = item;
            } catch (TimeoutException ex) {
                return;
            } catch (ExecutionException ex2) {
                obj = this.resolvePathSearch(activeSearchHandle2, ex2.getCause());
            } catch (CompletionException ex3) {
                obj = this.resolvePathSearch(activeSearchHandle2, ex3.getCause());
            } finally {
                long val2 = System.nanoTime() - nowNanos;
                this.handleSearchExecutor(val2);
                activeSearchHandle2.setCurrentLastTimestamp(activeSearchHandle2.getCurrentLastTimestamp() + val2);
            }
            if (!activeSearchHandle2.getAtomicFlag().get()) {
                activeSearchHandle2.setCurrentActive(true);
                entries.remove(activeSearchHandle2);
                if (lastTimestamp != activeSearchHandle2.getLastTimestamp()) {
                    double value = (double) activeSearchHandle2.getSecondaryLastTimestamp() / 1000000.0;
                    String str;
                    if (activeSearchHandle2.getActiveCounter() > 0 && value > (double) activeSearchHandle2.getActiveCounter()) {
                        String text = "%.0f";
                        Object[] objs = new Object[] { value - (double) activeSearchHandle2.getActiveCounter() };
                        str = ", " + String.format(text, objs) + " ms past its " + activeSearchHandle2.getActiveCounter() + " ms timeout";
                    } else {
                        str = "";
                    }
                    String text2 = str;
                    String label = activeSearchHandle2.getLabel();
                    long val3 = lastTimestamp - activeSearchHandle2.getLastTimestamp();
                    String text3 = "%.1f";
                    Object[] objs2 = new Object[] { (double) (System.nanoTime() - activeSearchHandle2.getActiveLastTimestamp()) / 1000000.0 };
                    String formatted = String.format(text3, objs2);
                    text3 = "%.1f";
                    objs2 = new Object[] { value };
                    String formatted2 = String.format(text3, objs2);
                    text3 = "%.1f";
                    objs2 = new Object[] { (double) activeSearchHandle2.getCurrentLastTimestamp() / 1000000.0 };
                    String formatted3 = String.format(text3, objs2);
                    String text4 = formatted2;
                    String text5 = formatted;
                    long val4 = val3;
                    String text6 = label;
                    PathfinderSessionLogger.INSTANCE.applyText("Search " + text6 + " installed " + val4 + " ticks (" + text5 + " ms) after it was asked for: ran " + text4 + " ms" + text2 + ", main thread waited " + formatted3 + " ms");
                }
                activeSearchHandle2.getActiveHandlerCallback().invoke(obj);
            }
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final Unit handleSearchExecutorAlt(Object obj) {
        return Unit.INSTANCE;
    }

    public static final class ActiveSearchHandle implements PathSearchExecutor.SearchHandle {

        public final String label;

        public final int counter;

        public final Function1 handlerCallback;

        public final Function1 activeHandlerCallback;

        public final long lastTimestamp;

        public final long activeLastTimestamp;

        public final int activeCounter;

        public final Function0 actionCallback;

        public final boolean active;

        public CompletableFuture future;

        public final AtomicBoolean atomicFlag;

        public boolean currentActive;

        public long currentLastTimestamp;

        public volatile long primaryLastTimestamp;

        public volatile long secondaryLastTimestamp;

        public long cachedLastTimestamp;

        public final void setSecondaryLastTimestamp(long secondaryLastTimestamp2) {
            this.secondaryLastTimestamp = secondaryLastTimestamp2;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final void setPrimaryLastTimestamp(long primaryLastTimestamp2) {
            this.primaryLastTimestamp = primaryLastTimestamp2;
        }

        public final long getSecondaryLastTimestamp() {
            return this.secondaryLastTimestamp;
        }

        public final void setCachedLastTimestamp(long cachedLastTimestamp2) {
            this.cachedLastTimestamp = cachedLastTimestamp2;
        }

        public final long getPrimaryLastTimestamp() {
            return this.primaryLastTimestamp;
        }

        public final void setFuture(CompletableFuture future2) {
            this.future = future2;
        }

        public final void setCurrentLastTimestamp(long currentLastTimestamp2) {
            this.currentLastTimestamp = currentLastTimestamp2;
        }

        public final Function1 getActiveHandlerCallback() {
            return this.activeHandlerCallback;
        }

        public final Function0 getActionCallback() {
            return this.actionCallback;
        }

        public static final Unit dispatchActiveSearchHandle(PathSearchExecutor.ActiveSearchHandle activeSearchHandle2, Object obj) {
            if (obj != null) {
                activeSearchHandle2.handlerCallback.invoke(obj);
            }
            return Unit.INSTANCE;
        }

        public final AtomicBoolean getAtomicFlag() {
            return this.atomicFlag;
        }

        @Override
        public void cancel() {
            if (!this.currentActive && this.atomicFlag.compareAndSet(false, true)) {
                PathSearchExecutor.getEntries().remove(this);
                if (this.counter != 0) {
                    try {
                        Object activeSearchHandle2 = this;
                        NativePathfinderBridge.INSTANCE.cancelSearch(((PathSearchExecutor.ActiveSearchHandle) activeSearchHandle2).counter);
                        activeSearchHandle2 = KotlinResultUtils.of(Unit.INSTANCE);
                    } catch (Throwable throwable) {
                        Object obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                }
                final kotlin.jvm.functions.Function1 captured1 = obj2 -> PathSearchExecutor.ActiveSearchHandle.dispatchActiveSearchHandle(this, obj2);
                this.getFuture().thenAccept(((java.util.function.Consumer) arg -> PathSearchExecutor.ActiveSearchHandle.dispatchHandlerCallback(captured1, arg)));
            }
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public ActiveSearchHandle(String label2, int counter2, Function1 handlerCallback2, Function1 activeHandlerCallback2, long lastTimestamp2, long activeLastTimestamp2, int activeCounter2, Function0 actionCallback2, boolean active2) {
            this.label = label2;
            this.counter = counter2;
            this.handlerCallback = handlerCallback2;
            this.activeHandlerCallback = activeHandlerCallback2;
            this.lastTimestamp = lastTimestamp2;
            this.activeLastTimestamp = activeLastTimestamp2;
            this.activeCounter = activeCounter2;
            this.actionCallback = actionCallback2;
            this.active = active2;
            this.atomicFlag = new AtomicBoolean(false);
        }

        public final long getCachedLastTimestamp() {
            return this.cachedLastTimestamp;
        }

        public static final void dispatchHandlerCallback(Function1 callback, Object obj) {
            callback.invoke(obj);
        }

        public final long getActiveLastTimestamp() {
            return this.activeLastTimestamp;
        }

        public final void setCurrentActive(boolean currentActive2) {
            this.currentActive = currentActive2;
        }

        public final String getLabel() {
            return this.label;
        }

        public final boolean isActive() {
            return this.active;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final CompletableFuture getFuture() {
            return this.future != null ? this.future : null;
        }

        public final long getCurrentLastTimestamp() {
            return this.currentLastTimestamp;
        }

        @Override
        public boolean isCancelled() {
            return this.currentActive || this.atomicFlag.get();
        }
    }

    public interface SearchHandle {

        void cancel();

        boolean isCancelled();
    }
}
