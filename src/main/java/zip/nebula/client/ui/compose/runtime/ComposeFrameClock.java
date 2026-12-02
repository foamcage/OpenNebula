package zip.nebula.client.ui.compose.runtime;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class ComposeFrameClock {
   @Composable
   public static final androidx.compose.runtime.State rememberFrameTimeNanos(Composer composer, int idx) {
      Object remembered = ComposeStateUtils.remember(composer, () -> SnapshotLongStateKt.mutableLongStateOf(0L));

      MutableLongState mutableLongState2 = (MutableLongState)remembered;
      remembered = Unit.INSTANCE;
      Object remembered2 = ComposeStateUtils.remember(composer, () -> new ComposeFrameClock.FrameClockEffect(mutableLongState2, null));

      EffectsKt.LaunchedEffect(remembered, (Function2)remembered2, composer, 6);
      return mutableLongState2;
   }

   @Composable
   public static final Object rememberFrameSampledValue(boolean flag, Function0 action, Composer composer, int idx, int defaultFlags) {
      if ((defaultFlags & 1) != 0) {
         flag = true;
      }

      androidx.compose.runtime.State state = SnapshotStateKt.rememberUpdatedState(action, composer, 14 & idx >> 3);
      boolean matched = false;
      Object remembered = ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(action.invoke()));

      MutableState state3 = (MutableState)remembered;
      remembered = flag;
      matched = composer.changed(state) | ((idx & 14 ^ 6) > 4 && composer.changed(flag) || (idx & 6) == 4);
      final boolean capturedFlag = flag;
      Object remembered2 = ComposeStateUtils.remember(composer, matched, () -> new ComposeFrameClock.FrameSampleEffect(state3, state, capturedFlag, null));

      EffectsKt.LaunchedEffect(remembered, (Function2)remembered2, composer, 14 & idx);
      return state3.getValue();
   }

   public static final class FrameSampleEffect extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final MutableState sampledState;
      public final androidx.compose.runtime.State providerState;
      public final boolean active;

      public FrameSampleEffect(MutableState sampledState2, androidx.compose.runtime.State providerState2, boolean active2, Continuation continuation) {
         super(2, continuation);
         this.sampledState = sampledState2;
         this.providerState = providerState2;
         this.active = active2;
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               this.sampledState.setValue(((Function0)this.providerState.getValue()).invoke());
               if (!this.active) {
                  return Unit.INSTANCE;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Function1 callback;
         Continuation continuation;
         do {
            callback = ((kotlin.jvm.functions.Function1) number -> ComposeFrameClock.FrameSampleEffect.sampleOnFrame(this.sampledState, this.providerState, KotlinReflectBridge.unboxLong(number)));
            continuation = this;
            this.label = 1;
         } while (MonotonicFrameClockKt.withFrameNanos(callback, continuation) != coroutineSuspended);

         return coroutineSuspended;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ComposeFrameClock.FrameSampleEffect(this.sampledState, this.providerState, this.active, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((ComposeFrameClock.FrameSampleEffect)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final Unit sampleOnFrame(MutableState state, androidx.compose.runtime.State state2, long longVal) {
         state.setValue(((Function0)state2.getValue()).invoke());
         return Unit.INSTANCE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class FrameClockEffect extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final MutableLongState frameTimeNanos;

      public FrameClockEffect(MutableLongState frameTimeNanos2, Continuation continuation) {
         super(2, continuation);
         this.frameTimeNanos = frameTimeNanos2;
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         Function1 callback;
         Continuation continuation;
         do {
            callback = ((kotlin.jvm.functions.Function1) number -> ComposeFrameClock.FrameClockEffect.updateFrameNanos(this.frameTimeNanos, KotlinReflectBridge.unboxLong(number)));
            continuation = this;
            this.label = 1;
         } while (MonotonicFrameClockKt.withFrameNanos(callback, continuation) != coroutineSuspended);

         return coroutineSuspended;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ComposeFrameClock.FrameClockEffect(this.frameTimeNanos, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((ComposeFrameClock.FrameClockEffect)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final Unit updateFrameNanos(MutableLongState mutableLongState, long longVal) {
         mutableLongState.setLongValue(longVal);
         return Unit.INSTANCE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
