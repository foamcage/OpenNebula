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

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final Object runGuarded(Function0 action, Function1 callback, Continuation continuation) {
      SuspendEditGuard.RunGuardedContinuation runGuardedContinuation;
      label154: {
         if (continuation instanceof SuspendEditGuard.RunGuardedContinuation) {
            runGuardedContinuation = (SuspendEditGuard.RunGuardedContinuation)continuation;
            if ((runGuardedContinuation.label & -2147483648) != 0) {
               runGuardedContinuation.label -= Integer.MIN_VALUE;
               break label154;
            }
         }

         runGuardedContinuation = new SuspendEditGuard.RunGuardedContinuation(this, continuation);
      }

      Throwable ex;
      label158: {
         Object result = runGuardedContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (runGuardedContinuation.label) {
            case 0:
               ResultKt.throwOnFailure(result);
               int idx = this.activeDepth++;

               try {
                  runGuardedContinuation.snapshotProvider = action;
                  runGuardedContinuation.block = SpillingKt.nullOutSpilledVariable(callback);
                  runGuardedContinuation.label = 1;
                  ex = (Throwable)callback.invoke(runGuardedContinuation);
               } catch (Throwable throwable) {
                  ex = throwable;
                  break label158;
               }

               if (ex == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               callback = (Function1)runGuardedContinuation.block;
               action = (Function0)runGuardedContinuation.snapshotProvider;

               try {
                  ResultKt.throwOnFailure(result);
                  break;
               } catch (Throwable throwable2) {
                  ex = throwable2;
                  break label158;
               }
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         try {
            ;
         } catch (Throwable throwable3) {
            ex = throwable3;
            break label158;
         }

         int activeDepth2 = this.activeDepth;
         this.activeDepth = activeDepth2 + -1;
         if (this.activeDepth == 0) {
            this.lastSnapshot = action.invoke();
         }

         return Unit.INSTANCE;
      }

      Throwable ex2 = ex;
      int activeDepth3 = this.activeDepth;
      this.activeDepth = activeDepth3 + -1;
      if (this.activeDepth == 0) {
         this.lastSnapshot = action.invoke();
      }

      throw KotlinResultUtils.sneakyThrow(ex2);
   }

   public final boolean consumeExternalChange(Object obj) {
      if (this.activeDepth <= 0 && !Objects.equals(obj, this.lastSnapshot)) {
         this.lastSnapshot = null;
         return true;
      } else {
         return false;
      }
   }

   public static final class RunGuardedContinuation extends ContinuationImpl {
      public Object snapshotProvider;
      public Object block;
      public Object result;
      public final SuspendEditGuard this$0;
      public int label;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.label |= Integer.MIN_VALUE;
         return this.this$0.runGuarded(null, null, this);
      }

      public RunGuardedContinuation(SuspendEditGuard this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }
}
