package zip.nebula.client.ui.compose.runtime;

import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class SuspendEditGuard {
    public int activeDepth;
    public Object lastSnapshot;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Object runGuarded(Function0 snapshotProvider, Function1 block, Continuation continuation) {
        RunGuardedContinuation state;
        if (continuation instanceof RunGuardedContinuation existing && (existing.label & Integer.MIN_VALUE) != 0) {
            existing.label -= Integer.MIN_VALUE;
            state = existing;
        } else {
            state = new RunGuardedContinuation(this, continuation);
        }

        Object result = state.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();

        try {
            switch (state.label) {
                case 0:
                    ResultKt.throwOnFailure(result);
                    this.activeDepth++;
                    state.snapshotProvider = snapshotProvider;
                    state.block = SpillingKt.nullOutSpilledVariable(block);
                    state.label = 1;
                    Object outcome = block.invoke(state);
                    if (outcome == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    snapshotProvider = (Function0) state.snapshotProvider;
                    ResultKt.throwOnFailure(result);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        } catch (Throwable ex) {
            this.finishEditScope(snapshotProvider);
            throw KotlinResultUtils.sneakyThrow(ex);
        }

        this.finishEditScope(snapshotProvider);
        return Unit.INSTANCE;
    }

    @SuppressWarnings("rawtypes")
    private void finishEditScope(Function0 snapshotProvider) {
        this.activeDepth--;
        if (this.activeDepth == 0) {
            this.lastSnapshot = snapshotProvider.invoke();
        }
    }

    public boolean consumeExternalChange(Object currentValue) {
        if (this.activeDepth <= 0 && !Objects.equals(currentValue, this.lastSnapshot)) {
            this.lastSnapshot = null;
            return true;
        }
        return false;
    }

    public static final class RunGuardedContinuation extends ContinuationImpl {
        public Object snapshotProvider;
        public Object block;
        public Object result;
        public final SuspendEditGuard this$0;
        public int label;

        @SuppressWarnings("unchecked")
        public RunGuardedContinuation(SuspendEditGuard owner, Continuation<?> continuation) {
            super((Continuation<Object>) continuation);
            this.this$0 = owner;
        }

        @Override
        public Object invokeSuspend(Object result) {
            this.result = result;
            this.label |= Integer.MIN_VALUE;
            return this.this$0.runGuarded(null, null, this);
        }
    }
}
