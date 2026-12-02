package zip.nebula.client.util.pathfinding.engine.cache;

import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.DelayKt;
import kotlinx.coroutines.channels.ChannelIterator;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.text.NebulaChatLogger;

/** Coroutine worker loop, shutdown saver, and continuation state machines for {@link PathfindingMapCache}. */
public final class MapCacheCoroutines {
    private MapCacheCoroutines() {
    }

    static void reportWorkerFailure(Throwable workerFailure) {
        NebulaClient.INSTANCE.getLOGGER().error("World cache worker failed and will restart.", workerFailure);
        try {
            NebulaChatLogger.processTextPrimary("World cache worker failed and is restarting automatically.");
        } catch (RuntimeException chatEx) {
            NebulaClient.INSTANCE.getLOGGER().debug("Could not post world-cache worker restart notice to chat.", chatEx);
        }
    }

    public static final class LoadTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object value;
        public Object activeValue;
        public int counter;
        public Object receiver;

        public LoadTaskCoroutine(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object result) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            ChannelIterator iter = null;
            boolean hasNextResult = false;
            int resumeState = this.counter;

            switch (resumeState) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    break;
                case 1:
                    iter = (ChannelIterator) this.value;
                    try {
                        ResultKt.throwOnFailure(result);
                        hasNextResult = (Boolean) result;
                    } catch (CancellationException cancelEx) {
                        throw cancelEx;
                    } catch (Throwable workerEx) {
                        if (this.scheduleRestartDelay(scope, workerEx, coroutineSuspended)) {
                            return coroutineSuspended;
                        }
                        resumeState = 0;
                    }
                    break;
                case 2:
                    iter = (ChannelIterator) this.value;
                    try {
                        ResultKt.throwOnFailure(result);
                    } catch (CancellationException cancelEx) {
                        throw cancelEx;
                    } catch (Throwable workerEx) {
                        if (this.scheduleRestartDelay(scope, workerEx, coroutineSuspended)) {
                            return coroutineSuspended;
                        }
                        resumeState = 0;
                    }
                    break;
                case 3:
                    ResultKt.throwOnFailure(result);
                    resumeState = 0;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            while (resumeState == 1 || resumeState == 2 || CoroutineScopeKt.isActive(scope)) {
                try {
                    if (resumeState == 0) {
                        iter = PathfindingMapCache.getChannel().iterator();
                    }
                    while (true) {
                        if (resumeState != 1) {
                            resumeState = 0;
                            this.receiver = scope;
                            this.value = iter;
                            this.activeValue = null;
                            this.counter = 1;
                            Object nextObj = iter.hasNext(this);
                            if (nextObj == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            hasNextResult = (Boolean) nextObj;
                        }
                        resumeState = 0;
                        if (!hasNextResult) {
                            break;
                        }
                        iter.next();
                        this.receiver = scope;
                        this.value = iter;
                        this.activeValue = null;
                        this.counter = 2;
                        Object stepResult = PathfindingMapCache.resolvePathfindingMapCacheNow(
                                PathfindingMapCache.INSTANCE,
                                this
                        );
                        if (stepResult == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                } catch (CancellationException cancelEx) {
                    throw cancelEx;
                } catch (Throwable workerEx) {
                    resumeState = 0;
                    if (this.scheduleRestartDelay(scope, workerEx, coroutineSuspended)) {
                        return coroutineSuspended;
                    }
                }
            }
            return Unit.INSTANCE;
        }

        private boolean scheduleRestartDelay(CoroutineScope scope, Throwable workerEx, Object coroutineSuspended) {
            reportWorkerFailure(workerEx);
            this.receiver = scope;
            this.value = null;
            this.activeValue = null;
            this.counter = 3;
            return DelayKt.delay(200L, this) == coroutineSuspended;
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((LoadTaskCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scopeObj, Object continuationObj) {
            return this.resolveCoroutineScope((CoroutineScope) scopeObj, (Continuation) continuationObj);
        }

        @Override
        public final Continuation create(Object receiverObj, Continuation continuation) {
            LoadTaskCoroutine copy = new LoadTaskCoroutine(continuation);
            copy.receiver = receiverObj;
            return copy;
        }
    }

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function1<Object, Object> {
        public int label;

        public AsyncFetchCoroutine(Continuation continuation) {
            super(1, continuation);
        }

        @Override
        public final Object invokeSuspend(Object result) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(result);
            try {
                PathfindingMapCache.INSTANCE.updateMapCache();
                KotlinResultUtils.of(Unit.INSTANCE);
            } catch (Throwable throwable) {
                KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            return Unit.INSTANCE;
        }

        public final Object resolveFetchCoroutine(Continuation continuation) {
            return ((AsyncFetchCoroutine) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object continuationObj) {
            return this.resolveFetchCoroutine((Continuation) continuationObj);
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new AsyncFetchCoroutine(continuation);
        }
    }

    public static final class LoadMapContinuation extends ContinuationImpl {
        public Object value;
        public Object activeValue;
        public Object currentValue;
        public Object result;
        public final PathfindingMapCache this$0;
        public int counter;

        public LoadMapContinuation(PathfindingMapCache owner, Continuation continuation) {
            super(continuation);
            this.this$0 = owner;
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            this.result = resultObj;
            this.counter |= Integer.MIN_VALUE;
            return PathfindingMapCache.resolvePathfindingMapCache(this.this$0, this);
        }
    }

    public static final class SaveMapContinuation extends ContinuationImpl {
        public long lastTimestamp;
        public Object value;
        public Object result;
        public final PathfindingMapCache this$0;
        public int counter;

        public SaveMapContinuation(PathfindingMapCache owner, Continuation continuation) {
            super(continuation);
            this.this$0 = owner;
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            this.result = resultObj;
            this.counter |= Integer.MIN_VALUE;
            return PathfindingMapCache.resolvePathfindingMapCacheNow(this.this$0, this);
        }
    }
}
