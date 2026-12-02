package zip.nebula.client.network.http;

import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.CoroutineUtils;

public final class StateSnapshot {
    private static final long REFRESH_COOLDOWN_MS = 60_000L;

    public final String text;
    public final Function1 handler;
    public volatile Object state;
    public long timestamp;
    public Deferred pendingTask;

    public StateSnapshot(String text2, Function1 handler2) {
        this.text = text2;
        this.handler = handler2;
    }

    public final Object getState() {
        this.resolvePendingTask();
        return this.state;
    }

    public final Object executeAsync(Continuation continuation) {
        AsyncContinuation cont = unwrapContinuation(continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch (cont.count) {
            case 0:
                ResultKt.throwOnFailure(result);
                Deferred deferred = this.resolvePendingTask();
                if (this.state == null && deferred != null) {
                    cont.state = SpillingKt.nullOutSpilledVariable(deferred);
                    cont.count = 1;
                    if (deferred.await(cont) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                break;
            case 1:
                ResultKt.throwOnFailure(result);
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        return this.state;
    }

    private AsyncContinuation unwrapContinuation(Continuation continuation) {
        if (continuation instanceof AsyncContinuation existing && (existing.count & Integer.MIN_VALUE) != 0) {
            existing.count -= Integer.MIN_VALUE;
            return existing;
        }
        return new AsyncContinuation(this, continuation);
    }

    private synchronized Deferred resolvePendingTask() {
        Deferred active = this.pendingTask;
        if (active != null && active.isActive()) {
            return active;
        }

        long nowMs = System.currentTimeMillis();
        if (nowMs - this.timestamp < REFRESH_COOLDOWN_MS) {
            return null;
        }
        this.timestamp = nowMs;
        Deferred created = CoroutineUtils.async(NebulaRuntime.getCLIENT_SCOPE(), new FailedFetchTask(this, null));
        this.pendingTask = created;
        return created;
    }

    public static final void updateState(StateSnapshot stateSnapshot, Object obj) {
        stateSnapshot.state = obj;
    }

    public static final Function1 resolveHandler(StateSnapshot stateSnapshot) {
        return stateSnapshot.handler;
    }

    public static final String resolveText(StateSnapshot stateSnapshot) {
        return stateSnapshot.text;
    }

    public static final class AsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object result;
        public final StateSnapshot this$0;
        public int count;

        public AsyncContinuation(StateSnapshot this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return this.this$0.executeAsync(this);
        }
    }

    public static final class FailedFetchTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public int label;
        public final StateSnapshot this$0;

        public FailedFetchTask(StateSnapshot this0, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
        }

        @Override
        @SuppressWarnings("unchecked")
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                StateSnapshot stateSnapshot;
                Object fetched;
                switch (this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        stateSnapshot = this.this$0;
                        Function1 callback = StateSnapshot.resolveHandler(this.this$0);
                        this.state = stateSnapshot;
                        this.label = 1;
                        fetched = callback.invoke(this);
                        if (fetched == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        stateSnapshot = (StateSnapshot) this.state;
                        ResultKt.throwOnFailure(obj);
                        fetched = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                StateSnapshot.updateState(stateSnapshot, fetched);
            } catch (CancellationException ex) {
                throw ex;
            } catch (Exception ex) {
                NebulaClient.INSTANCE.getLOGGER().warn(
                    "Failed to fetch " + StateSnapshot.resolveText(this.this$0) + " prices: " + ex.getMessage()
                );
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new FailedFetchTask(this.this$0, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((FailedFetchTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
