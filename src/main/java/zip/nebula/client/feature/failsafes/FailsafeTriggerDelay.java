package zip.nebula.client.feature.failsafes;

import dev.obliqa.ObliqaBootstrapGuard;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Job;
import zip.nebula.client.core.MacroLifecycleManager;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
public final class FailsafeTriggerDelay {
   public final Function0 onCancelled;
   public volatile Job pendingJob;
   public Instant scheduledAt;
   public int priority;
   public Function0 onTriggered;
   public static final long CANCEL_WINDOW = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);

   public static final Unit noopOnCancelled() {
      return Unit.INSTANCE;
   }

   public static final Function0 getOnTriggered(FailsafeTriggerDelay failsafeTriggerDelay) {
      return failsafeTriggerDelay.onTriggered;
   }

   public static void scheduleDefault(FailsafeTriggerDelay failsafeTriggerDelay, int idx, long longVal, Function0 action, int index, Object obj) {
      if ((index & 2) != 0) {
         longVal = KotlinStdlib.durationZero();
      }

      failsafeTriggerDelay.schedule(idx, longVal, action);
   }

   public final void cancel() {
      if (this.isPending()) {
         if (this.pendingJob != null) {
            KotlinStdlib.cancelJob(this.pendingJob, null, 1);
         }

         this.pendingJob = null;
         this.onCancelled.invoke();
      }
   }

   public static final void setPendingJob(FailsafeTriggerDelay failsafeTriggerDelay, Job job) {
      failsafeTriggerDelay.pendingJob = job;
   }

   public static final Function0 getOnCancelled(FailsafeTriggerDelay failsafeTriggerDelay) {
      return failsafeTriggerDelay.onCancelled;
   }

   public FailsafeTriggerDelay(Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         action = ((kotlin.jvm.functions.Function0) FailsafeTriggerDelay::noopOnTriggered);
      }

      this(action);
   }

   public FailsafeTriggerDelay() {
      this(null, 1, null);
   }

   public FailsafeTriggerDelay(Function0 onCancelled2) {
      super();
      this.onCancelled = onCancelled2;
      this.scheduledAt = Instant.Companion.getDISTANT_PAST();
      this.onTriggered = ((kotlin.jvm.functions.Function0) FailsafeTriggerDelay::noopOnCancelled);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc5cb0}
    * JNI Export: {@code Java_zip_nebula_client_lIllllIIllIlllIIllIIIlIlIIlllIlllIllllIlIIIIIlIIlllIlIllIIlllllI__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIllllIIllIlllIIllIIIlIlIIlllIlllIllllIlIIIIIlIIlllIlIllIIlllllI}
    */
   private static native void $obliqa();

   public final boolean isPending() {
      return (this.pendingJob != null) && (this.pendingJob.isActive());
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc5cb0} ({@code Java_zip_nebula_client_lIllllIIllIlllIIllIIIlIlIIlllIlllIllllIlIIIIIlIIlllIlIllIIlllllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllllIIllIlllIIllIIIlIlIIlllIlllIllllIlIIIIIlIIlllIlIllIIlllllI}
    * @jniSymbol {@code lllllIlIlIIIlIIIlIlIIllIllIIlIIIllIIlIlllllIllllIIIlIIIIIIllllII}
    */
   public final native void schedule(int idx, long longVal, Function0 action);

   public static final Unit noopOnTriggered() {
      return Unit.INSTANCE;
   }

   public final void cancelIfWithinGraceWindow() {
      if (this.isPending()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), this.scheduledAt), CANCEL_WINDOW) <= 0) {
         this.cancel();
      }
   }


   public static final class DelayCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final long extraDelay;
      public final FailsafeTriggerDelay this$0;

      public DelayCoroutine(long extraDelay2, FailsafeTriggerDelay this0, Continuation continuation) {
         super(2, continuation);
         this.extraDelay = extraDelay2;
         this.this$0 = this0;
      }

      // $VF: Could not create synchronized statement, marking monitor enters and exits
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = KotlinStdlib.durationPlus(DurationKt.toDuration(Random.Default.nextLong(280L, 520L), DurationUnit.MILLISECONDS), this.extraDelay);
               Continuation continuation = this;
               this.receiver = receiver2;
               this.label = 1;
               if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         FailsafeTriggerDelay this0 = this.this$0;
         synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

         Unit unit;
         try {
            if (CoroutineScopeKt.isActive(receiver2)) {
               FailsafeTriggerDelay.setPendingJob(this0, null);
               if (!FailsafeWarpDetector.INSTANCE.isCooldownTimer() && MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
                  FailsafeTriggerDelay.getOnTriggered(this0).invoke();
               } else {
                  FailsafeTriggerDelay.getOnCancelled(this0).invoke();
               }

               return Unit.INSTANCE;
            }

            unit = Unit.INSTANCE;
         } finally {
            // $VF: monitorexit
         }

         return unit;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         FailsafeTriggerDelay.DelayCoroutine delayCoroutine = new FailsafeTriggerDelay.DelayCoroutine(this.extraDelay, this.this$0, continuation);
         delayCoroutine.receiver = obj;
         return delayCoroutine;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FailsafeTriggerDelay.DelayCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
