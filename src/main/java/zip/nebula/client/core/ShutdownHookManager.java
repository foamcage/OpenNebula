package zip.nebula.client.core;

import java.util.Collection;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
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
import kotlinx.coroutines.CoroutineScopeKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class ShutdownHookManager {
    public static final ShutdownHookManager INSTANCE = new ShutdownHookManager();
    public static final ConcurrentLinkedQueue closeHooks = new ConcurrentLinkedQueue();
    public static final ConcurrentLinkedQueue crashHooks = new ConcurrentLinkedQueue();
    public static final ConcurrentLinkedQueue finalHooks = new ConcurrentLinkedQueue();
    private static final AtomicBoolean RAN = new AtomicBoolean(false);

    public final void onClientCrash() {
        if (RAN.compareAndSet(false, true)) {
            this.runHooksBlocking(crashHooks);
        }
    }

    private void runHooksBlocking(Collection collection) {
        KotlinReflectBridge.BuildersKt_runBlockingK$default(null, new ShutdownHookManager.RunHooksBlockingJob(collection, null), 1, null);
    }

    private Object invokeHookSafely(Function1 callback, Continuation continuation) {
        ShutdownHookManager.InvokeHookContinuation invokeHookContinuation;
        if (continuation instanceof ShutdownHookManager.InvokeHookContinuation existing
            && (existing.label & Integer.MIN_VALUE) != 0) {
            existing.label -= Integer.MIN_VALUE;
            invokeHookContinuation = existing;
        } else {
            invokeHookContinuation = new ShutdownHookManager.InvokeHookContinuation(this, continuation);
        }

        Object result = invokeHookContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        try {
            switch (invokeHookContinuation.label) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    invokeHookContinuation.hookRef = SpillingKt.nullOutSpilledVariable(callback);
                    invokeHookContinuation.label = 1;
                    Object out = callback.invoke(invokeHookContinuation);
                    if (out == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(result);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to run shutdown hook!", ex);
        }
        return Unit.INSTANCE;
    }

    public final void onClientClose() {
        if (RAN.compareAndSet(false, true)) {
            this.runHooksBlocking(closeHooks);
        }
    }

    public final void registerShutdownHook(Function1 callback) {
        closeHooks.add(callback);
        crashHooks.add(callback);
    }

    public final void registerCloseHook(Function1 callback) {
        closeHooks.add(callback);
    }

    public static final Object invokeHookSafelyBridge(ShutdownHookManager shutdownHookManager, Function1 callback, Continuation continuation) {
        return shutdownHookManager.invokeHookSafely(callback, continuation);
    }

    public static final ConcurrentLinkedQueue getFinalHooks() {
        return finalHooks;
    }

    public final void registerFinalHook(Function1 callback) {
        finalHooks.add(callback);
    }

    public static final class InvokeHookContinuation extends ContinuationImpl {
        public Object hookRef;
        public Object result;
        public final ShutdownHookManager this$0;
        public int label;

        public InvokeHookContinuation(ShutdownHookManager this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return ShutdownHookManager.invokeHookSafelyBridge(this.this$0, null, this);
        }
    }

    public static final class RunHooksBlockingJob extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object finalHookIterator;
        public Object currentHook;
        public Object result;
        public int label;
        public final Collection hooks;

        public RunHooksBlockingJob(Collection hooks2, Continuation continuation) {
            super(2, continuation);
            this.hooks = hooks2;
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Iterator finalIter;
            Throwable failure = null;
            boolean runningFailureFinalizers = false;

            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(param1);
                    try {
                        this.label = 1;
                        Object scopeOut = CoroutineScopeKt.coroutineScope(
                            new ShutdownHookManager.RunHooksBlockingJob.ParallelHooksScope(this.hooks, null),
                            this
                        );
                        if (scopeOut == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    } catch (Throwable t) {
                        failure = t;
                        runningFailureFinalizers = true;
                    }
                    finalIter = ShutdownHookManager.getFinalHooks().iterator();
                    break;
                case 1:
                    try {
                        ResultKt.throwOnFailure(param1);
                    } catch (Throwable t) {
                        failure = t;
                        runningFailureFinalizers = true;
                    }
                    finalIter = ShutdownHookManager.getFinalHooks().iterator();
                    break;
                case 2:
                    finalIter = (Iterator) this.finalHookIterator;
                    ResultKt.throwOnFailure(param1);
                    break;
                case 3:
                    finalIter = (Iterator) this.currentHook;
                    failure = (Throwable) this.finalHookIterator;
                    ResultKt.throwOnFailure(param1);
                    runningFailureFinalizers = true;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            return this.drainFinalHooks(finalIter, failure, runningFailureFinalizers, coroutineSuspended);
        }

        private Object drainFinalHooks(
            Iterator finalIter,
            Throwable failure,
            boolean runningFailureFinalizers,
            Object coroutineSuspended
        ) {
            if (runningFailureFinalizers) {
                while (finalIter.hasNext()) {
                    Function1 hook = (Function1) finalIter.next();
                    this.finalHookIterator = failure;
                    this.currentHook = finalIter;
                    this.result = null;
                    this.label = 3;
                    if (ShutdownHookManager.invokeHookSafelyBridge(ShutdownHookManager.INSTANCE, hook, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                throw KotlinResultUtils.sneakyThrow(failure);
            }

            while (finalIter.hasNext()) {
                Function1 hook = (Function1) finalIter.next();
                this.finalHookIterator = finalIter;
                this.currentHook = null;
                this.label = 2;
                if (ShutdownHookManager.invokeHookSafelyBridge(ShutdownHookManager.INSTANCE, hook, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ShutdownHookManager.RunHooksBlockingJob(this.hooks, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ShutdownHookManager.RunHooksBlockingJob) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class ParallelHooksScope extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;
            public Object receiver;
            public final Collection hooks;

            public ParallelHooksScope(Collection hooks2, Continuation continuation) {
                super(2, continuation);
                this.hooks = hooks2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                if (this.label != 0) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
                CoroutineScope scope = (CoroutineScope) this.receiver;
                Iterator it = this.hooks.iterator();
                while (it.hasNext()) {
                    Function1 callback = (Function1) it.next();
                    CoroutineUtils.launch(scope, new ShutdownHookManager.RunHooksBlockingJob.ParallelHooksScope.SingleHookTask(callback, null));
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                ShutdownHookManager.RunHooksBlockingJob.ParallelHooksScope parallelHooksScope =
                    new ShutdownHookManager.RunHooksBlockingJob.ParallelHooksScope(this.hooks, continuation);
                parallelHooksScope.receiver = obj;
                return parallelHooksScope;
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((ShutdownHookManager.RunHooksBlockingJob.ParallelHooksScope) this.create(scope, continuation))
                    .invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            public static final class SingleHookTask extends SuspendLambda implements Function2<Object, Object, Object> {
                public int label;
                public final Function1 hook;

                public SingleHookTask(Function1 hook2, Continuation continuation) {
                    super(2, continuation);
                    this.hook = hook2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch (this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            this.label = 1;
                            if (ShutdownHookManager.invokeHookSafelyBridge(ShutdownHookManager.INSTANCE, this.hook, this) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return Unit.INSTANCE;
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new ShutdownHookManager.RunHooksBlockingJob.ParallelHooksScope.SingleHookTask(this.hook, continuation);
                }

                public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((ShutdownHookManager.RunHooksBlockingJob.ParallelHooksScope.SingleHookTask) this.create(scope, continuation))
                        .invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }
        }
    }
}
